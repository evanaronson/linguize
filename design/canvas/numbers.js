// What Progress, Words and the other pages of numbers count beyond data-progress.js, data-conjugations.js and data-history.js:
// a language's week, its line and colour, fixes per 100 words, and a Words page as it was left.
(() => {
  const LZ = (window.LZ ??= {});
  const SORT = { used: 'newest', tried: 'most_misused', not_yet: 'rank', all: 'rank' };
  const DAY = 86_400_000;
  /** How long a word took, for messages with the time their writing took: half of all the words took this long or less. */
  const middle = (records) => {
    const sorted = records.map(({ writing, words }) => [writing / words, words]).sort((a, b) => a[0] - b[0]);
    let left = sorted.reduce((sum, [, words]) => sum + words, 0) / 2;
    return sorted.find(([, words]) => (left -= words) < 0)[0];
  };
  const START = { filter: null, sort: null, query: '', level: 'x', deck: null, page: 0, more: false };

  const month = (at) => new Date(at).toLocaleDateString('en-US', { month: 'long' });

  const monday = (at) => { const day = new Date(at); return new Date(day.getFullYear(), day.getMonth(), day.getDate() - ((day.getDay() + 6) % 7)).getTime(); };
  const later = (at, days) => { const day = new Date(at); return new Date(day.getFullYear(), day.getMonth(), day.getDate() + days).getTime(); };
  /** What half of the words were written at or under, in milliseconds a word (core/time/Median.kt). */
  const typical = (records) => {
    const rates = records.map(({ writing, words }) => [writing / words, words]).sort((a, b) => a[0] - b[0]);
    const half = rates.reduce((sum, [, words]) => sum + words, 0) / 2;
    let passed = 0;
    for (const [at, [rate, words]] of rates.entries()) {
      passed += words;
      if (passed > half) return Math.round(rate);
      if (passed === half) return Math.round((rate + (rates[at + 1]?.[0] ?? rate)) / 2);
    }
    return 4000;
  };
  /** Every message with how long it took in all, estimated as Time spent does (core/time/WritingEstimator.kt). */
  const timed = () => {
    const records = LZ.time.records();
    const usable = records.filter(({ writing, words }) => writing !== null && words >= 3).sort((a, b) => a.at - b.at || (a.id < b.id ? -1 : 1));
    const enough = (of) => of.length >= 5 && of.reduce((sum, { words }) => sum + words, 0) >= 30;
    return records.map(({ at, language, writing, estimate, review, words }) => {
      const mine = usable.filter((other) => other.language === language);
      const near = () => [...(enough(mine) ? mine : enough(usable) ? usable : [])].sort((a, b) => Math.abs(a.at - at) - Math.abs(b.at - at) || a.at - b.at).slice(0, 20);
      return { at, language, ms: (writing ?? (estimate || typical(near()) * words)) + (review ?? 0) };
    });
  };

  LZ.numbers = {
    /** Every day from the Monday of the first message to the end of this week: { start, ms, messages, week }, week counting from 0. */
    days(language = null) {
      const messages = timed().filter((message) => !language || message.language === language);
      if (!messages.length) return [];
      const first = monday(Math.min(...messages.map(({ at }) => at)));
      const byDay = Map.groupBy(messages, ({ at }) => new Date(at).setHours(0, 0, 0, 0));
      const days = [];
      for (let start = first; start < later(monday(LZ.now), 7); start = later(start, 1)) {
        const of = byDay.get(start) ?? [];
        days.push({ start, ms: of.reduce((sum, { ms }) => sum + ms, 0), messages: of.length, week: Math.floor(days.length / 7) });
      }
      return days;
    },
    /** Fixes, not rewordings, for each 100 words written in this language (or in all): the last six times four weeks, oldest
        first, with null where under 50 words were written. now is the last of them and before the first. */
    fixes(language) {
      const checks = LZ.messages.all().filter((check) => !language || check.language === language);
      const periods = Array.from({ length: 6 }, (_, at) => {
        const start = LZ.now - (6 - at) * 28 * DAY;
        const mine = checks.filter((check) => check.at > start && check.at <= start + 28 * DAY);
        const words = mine.reduce((sum, check) => sum + check.words, 0);
        const fixes = mine.reduce((sum, check) => sum + check.changes.filter((change) => change.kind === 'fix').length, 0);
        return { start, rate: words < 50 ? null : Math.round((fixes / words) * 100) };
      });
      const first = periods.findIndex(({ rate }) => rate !== null);
      return { rates: periods.map(({ rate }) => rate), now: periods[5].rate, before: first < 5 && first >= 0 ? periods[first].rate : null, since: first >= 0 ? month(periods[first].start) : null, start: periods[0].start };
    },
    /** Heights from 0 to 1 for ProgressBars, with null for a time that can't be told. */
    bars(values) {
      const most = Math.max(1, ...values);
      return values.map((value) => (value === null ? null : value / most));
    },
    /** How it's counted, for each page of numbers: at most five short lines. */
    how: Object.fromEntries(Object.entries({
      words: 'words_yours words_wrong words_two words_delete words_source',
      time: 'time_writing time_review time_estimate_speed time_typical time_limits',
      timeAll: 'time_writing time_review time_estimate time_limits',
      translations: 'translations_learning translations_needed translations_once translations_enough translations_delete',
      conjugations: 'conjugations_yours conjugations_compound conjugations_two conjugations_misread conjugations_phone',
      patterns: 'patterns_fixes patterns_twice patterns_guess patterns_newest patterns_delete',
    }).map(([page, lines]) => [page, lines.split(' ').map((line) => LZ.s(`progress_how_${line}`, 400))])),
    /** The languages with words of the writer's, or that something else is in: the ones chosen in Settings first, in their order. */
    languages(others = []) {
      const [mine, found] = [LZ.store.get('languages', LZ.data.languages), [...new Set([...LZ.messages.found(), ...others])].filter(Boolean)];
      return [...mine.filter((code) => found.includes(code)), ...found.filter((code) => !mine.includes(code)).sort()];
    },
    /** The colour of a language's line, the same on every page: by its place among the languages in use. */
    series(language) {
      const all = ['series-measured', 'series-review', 'series-estimated', 'series-none'];
      return all[Math.max(0, LZ.numbers.languages().indexOf(language)) % all.length];
    },
    /** The class that gives a page's charts its language's colour, where they are drawn in the first one. */
    tone: (language) => `tone-${LZ.numbers.series(language).slice(7)}`,
    /** What one message took, as Stats: in its saved check and in the chat. */
    messageTime(check) {
      if (!check?.time) return null;
      const [writing, reviewing] = check.time;
      return [{ value: LZ.dates.duration(writing), label: check.measured ? LZ.s('progress_writing') : LZ.s('progress_writing_estimated') }, reviewing !== null && { value: LZ.dates.duration(reviewing), label: LZ.s('progress_reviewing') }];
    },
    /** The name of a verb form, with its whole pronoun: vos. is short for vosotros in the table, but vos is another word. */
    formTitle(cell, language) {
      const kit = LZ.conjugations;
      const [tense, person] = cell.split(':');
      return person ? `${kit.tense(tense, language)}, ${kit.pronouns(person, language).split(/[,/ ]/)[0]}` : kit.title(cell, language);
    },
    /** The words the writer has used, one row for each the total counts. A deck's rows don't add up to it: two of its words
        can match one of the writer's, and one of its words two. */
    usedRows({ words, cover, level }) {
      return words[{ f: 'words', x: 'lexemes', l: 'lemmas' }[level]].filter(({ right }) => right > 0).map((entry) => {
        const kinds = new Set((entry.level === 'x' ? [entry] : entry.lexemes).map(({ pos }) => pos));
        const ranks = (entry.forms ?? [entry.key]).map((form) => cover?.formRows.get(form)?.[0].rank).filter(Boolean);
        return { key: `w:${entry.key}`, label: entry.label, pos: kinds.size === 1 ? [...kinds][0] : null, rank: ranks.length ? Math.min(...ranks) : null, gloss: null, counts: entry, notInList: false };
      });
    },
    /** A language's top stats, on its card and on its own page, all of this week (Monday to now), which the heading says once.
        A word's time needs one timed chat message of 3 words or more. */
    top(language) {
      return Object.values(LZ.numbers.week(language)).filter(Boolean);
    },
    /** The same numbers by name, for the page that has more on each: time, words, speed, forms. */
    week(language) {
      const { week, weeks } = LZ.time.report(language);
      const from = weeks.at(-1).start;
      const lately = ({ at }) => at >= from && at <= LZ.now;
      const { points } = LZ.numbers.line(language);
      const words = (points.at(-1)?.count ?? 0) - (points.findLast(({ day }) => day < from)?.count ?? 0);
      const forms = new Set(LZ.writing.all().filter((check) => check.language === language && lately(check))
        .flatMap(({ units }) => units.filter((unit) => !unit.corrected).flatMap(({ readings }) => readings.map(({ cell }) => cell))).filter((cell) => cell.includes(':')));
      const timed = LZ.time.records().filter((record) => record.language === language && lately(record) && record.writing !== null && record.words >= 3);
      return {
        time: { value: LZ.time.duration(LZ.time.whole(week)), label: LZ.s('progress_time_spent') },
        words: { value: words.toLocaleString('en-US'), label: LZ.s('progress_new_words') },
        speed: { value: timed.length ? LZ.time.perWord(middle(timed)) : LZ.s('progress_not_yet'), label: LZ.s('progress_time_to_type') },
        forms: LZ.conjugations.covers(language) && { value: forms.size.toLocaleString('en-US'), label: LZ.s('progress_verb_forms') },
      };
    },
    /** The words used in a language, by day, as one line for NumberChart. */
    line(language, series = 'series-measured', name = null) {
      return { series, name, points: LZ.words.shown({ language, level: 'x' }).growth.map(({ day, words }) => ({ day, count: words })) };
    },
    /** Fixes per 100 words, and how many more or fewer that is than at the start. */
    fixFields(language) {
      const { now, before, since } = LZ.numbers.fixes(language);
      if (now === null) return [{ value: LZ.s('progress_not_yet'), label: LZ.s('progress_fixes') }];
      const moved = before === null ? null : now - before;
      return [{ value: String(now), label: LZ.s('progress_fixes') }, moved !== null && { value: moved === 0 ? LZ.s('progress_same') : LZ.numbers.signed(moved), label: LZ.s('progress_since', since) }].filter(Boolean);
    },
    /** How many replies in the chat needed their translation: a share once there are enough, and lately when that can be told. */
    replyFields({ replies, needed, percent, trend }) {
      if (!replies) return [{ value: LZ.s('progress_not_yet'), label: LZ.s('progress_replies') }];
      return [{ value: percent === null ? LZ.s('progress_of', needed, replies) : LZ.s('progress_percent', percent), label: LZ.s('progress_replies') }, trend && { value: LZ.s('progress_percent', trend.now), label: LZ.s('progress_last_4_weeks') }].filter(Boolean);
    },
    tenses: (verb, language) => verb.tenses.map((tense) => LZ.conjugations.tense(tense, language)).join(', '),
    signed: (count) => LZ.s(count > 0 ? 'progress_up' : 'progress_down', Math.abs(count)),
    /** The Words page of a language, as it was left. */
    page(language, unwritten = !LZ.messages.found().includes(language)) {
      const kept = { ...START, ...LZ.store.get('wordsPages', {})[language] };
      return { ...kept, filter: kept.filter ?? (unwritten ? 'all' : 'used') };
    },
    set(language, values) {
      const kept = LZ.store.get('wordsPages', {});
      LZ.store.set({ wordsPages: { ...kept, [language]: { ...LZ.numbers.page(language), page: 0, ...values } } });
    },
    sort: ({ filter, sort }) => sort ?? SORT[filter],
  };
})();
