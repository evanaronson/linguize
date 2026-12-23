// What the new Progress and Words show that today's don't: how much is fixed over time, and a Words page that starts on the words used, newest first. Counted from the same samples as today's (data-progress.js, data-conjugations.js).
(() => {
  const LZ = (window.LZ ??= {});
  LZ.home = 'AfterMain.dc.html';
  const SORT = { used: 'newest', tried: 'most_misused', not_yet: 'rank', all: 'rank' };
  // Whole words, where today's list has room only for "prep" and "interj".
  const KINDS = { adj: 'adjective', adv: 'adverb', art: 'article', conj: 'conjunction', interj: 'interjection', num: 'number', prep: 'preposition', pron: 'pronoun', det: 'determiner' };
  const DAY = 86_400_000;
  /** How long a word took, for messages with the time their writing took: half of all the words took this long or less. */
  const middle = (records) => {
    const sorted = records.map(({ writing, words }) => [writing / words, words]).sort((a, b) => a[0] - b[0]);
    let left = sorted.reduce((sum, [, words]) => sum + words, 0) / 2;
    return sorted.find(([, words]) => (left -= words) < 0)[0];
  };
  const START = { filter: 'used', sort: null, query: '', level: 'x', deck: null, page: 0, more: false };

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

  LZ.after = {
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
    /** Fixes, not rewordings, for each 100 words written in this language (or, for round 2, in all): the last six times four weeks, oldest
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
    /** Heights from 0 to 1 for ProgressBars, with null for a time with nothing. */
    bars(values) {
      const most = Math.max(1, ...values);
      return values.map((value) => (value ? value / most : null));
    },
    /** How it's counted, for each page of numbers: at most five short lines. */
    how: {
      words: ["Only words you typed yourself count. Words Linguize suggested don't.",
        "A word counts as wrong when Linguize suggests a fix for it, even if you don't accept the fix. A rewording doesn't count against you.",
        'If a word could be two words, both count.',
        'Deleting a check takes its words away.',
        'The most common words come from film subtitles, so they are everyday speech. Adapted from hermitdave/FrequencyWords and doozan/spanish_data, CC BY-SA 4.0.'],
      time: ['Writing in the chat is timed from your first letter to Send. A pause counts for up to 30 seconds.',
        'Reviewing is timed while a result is on screen, for up to 2 minutes if you leave it.',
        "Writing in other apps can't be timed, so it's estimated from your speed in the chat. Speed over time leaves estimates out, and has no point for a week with too few messages.",
        "Typical means the middle one, so one slow message doesn't change it.",
        'Only messages you sent or put back count, while History is on. Deleting one takes its time away.'],
      timeAll: ['Writing in the chat is timed from your first letter to Send. A pause counts for up to 30 seconds.',
        'Reviewing is timed while a result is on screen, for up to 2 minutes if you leave it.',
        "Writing in other apps can't be timed, so it's estimated from your speed in the chat.",
        'Only messages you sent or put back count, while History is on. Deleting one takes its time away.'],
      translations: ['Needing a translation is part of learning. A new topic or a new partner can raise it for a while.',
        'A reply needed its translation if you looked at it for 2.5 seconds or more.',
        'Each reply you answered counts once. Replies from before Linguize measured this are left out.',
        'A week needs 5 replies for a bar. A change needs 20 replies in the last 4 weeks and 20 in the 4 before.',
        'Deleting a chat takes its replies away.'],
      conjugations: ["Only verbs you typed yourself count. Forms Linguize flagged as wrong don't.",
        'He comido and vaig menjar count once, as their own tense.',
        'A form that could be two things, like cante, counts half for each.',
        "Linguize can misread a verb, most of all one it doesn't know.",
        'This is worked out on your phone. Nothing is sent anywhere.'],
      patterns: ["Fixes per 100 words counts every fix Linguize suggested, even if you didn't accept it. Rewordings don't count.",
        'A pattern is the same kind of fix in 2 checks or more. Only fixes you accepted and put back count here.',
        'Linguize groups the fixes itself, so treat the groups as hints. Only checks you saved count, and different kinds of text can change the numbers too.',
        'Your 400 newest checks count. A text checked again counts once.',
        'Deleting a check takes its fixes away, and any explanation that used it.'],
    },
    /** The numbers that mean the same in every language, for one language or for all (null). */
    practice(language) {
      const { all, week } = LZ.time.report(language);
      const { duration, whole } = LZ.time;
      const messages = (count) => (count === 1 ? 'Message' : 'Messages');
      return [{ value: duration(whole(week)), label: 'Time this week' }, { value: String(week.messages), label: `${messages(week.messages)} this week` },
        { value: duration(whole(all)), label: 'Time in all' }, { value: String(all.messages), label: `${messages(all.messages)} in all` }];
    },
    /** The languages with words of the writer's: the ones chosen in Settings first, in their order. */
    languages() {
      const [mine, found] = [LZ.store.get('languages', LZ.data.languages), LZ.messages.found()];
      return [...mine.filter((code) => found.includes(code)), ...found.filter((code) => !mine.includes(code)).sort()];
    },
    /** The colour of a language's line, the same on every page: by its place among the languages in use. */
    series(language) {
      const all = ['series-measured', 'series-review', 'series-estimated', 'series-none'];
      return all[Math.max(0, LZ.after.languages().indexOf(language)) % all.length];
    },
    /** The class that gives a page's charts its language's colour, where they are drawn in the first one. */
    tone: (language) => `tone-${LZ.after.series(language).slice(7)}`,
    /** What one message took, as Stats: in its saved check and in the chat. */
    messageTime(check) {
      if (!check?.time) return null;
      const [writing, reviewing] = check.time;
      return [{ value: LZ.dates.duration(writing), label: check.measured ? 'Writing' : 'Writing, estimated' }, reviewing !== null && { value: LZ.dates.duration(reviewing), label: 'Reviewing' }];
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
    /** Rounds 4 and 5: words, fixes per 100 words and time this week. */
    topBefore(language) {
      const time = LZ.after.practice(language);
      if (!language) return time;
      return [...LZ.after.wordFields(language), LZ.after.fixFields(language)[0], time[0]];
    },
    /** A language's top stats, on its card and on its own page, all of this week (Monday to now), which the heading says once.
        A word's time needs one timed chat message of 3 words or more. */
    top(language) {
      return Object.values(LZ.after.week(language)).filter(Boolean);
    },
    /** The same numbers by name, for the page that has more on each: time, words, speed, forms. */
    week(language) {
      const { week, weeks } = LZ.time.report(language);
      const from = weeks.at(-1).start;
      const lately = ({ at }) => at >= from && at <= LZ.now;
      const { points } = LZ.after.line(language);
      const words = (points.at(-1)?.count ?? 0) - (points.findLast(({ day }) => day < from)?.count ?? 0);
      const forms = new Set(LZ.writing.all().filter((check) => check.language === language && lately(check))
        .flatMap(({ units }) => units.filter((unit) => !unit.corrected).flatMap(({ readings }) => readings.map(({ cell }) => cell))).filter((cell) => cell.includes(':')));
      const timed = LZ.time.records().filter((record) => record.language === language && lately(record) && record.writing !== null && record.words >= 3);
      return {
        time: { value: LZ.time.duration(LZ.time.whole(week)), label: 'Time spent' },
        words: { value: String(words), label: 'New words' },
        speed: { value: timed.length ? LZ.time.perWord(middle(timed)) : 'Not yet', label: 'Time to type a word' },
        forms: LZ.conjugations.covers(language) && { value: String(forms.size), label: 'Verb forms used' },
      };
    },
    /** The words used in a language, by day, as one line for NumberChart. */
    line(language, series = 'series-measured', name = null) {
      return { series, name, points: LZ.words.shown({ language, level: 'x' }).growth.map(({ day, words }) => ({ day, count: words })) };
    },
    /** Fixes per 100 words, and how many more or fewer that is than at the start. */
    fixFields(language) {
      const { now, before, since } = LZ.after.fixes(language);
      if (now === null) return [{ value: 'Not yet', label: 'Fixes per 100 words' }];
      const moved = before === null ? null : now - before;
      return [{ value: String(now), label: 'Fixes per 100 words' }, moved !== null && { value: moved === 0 ? 'Same' : LZ.after.signed(moved), label: `Since ${since}` }].filter(Boolean);
    },
    wordFields(language) {
      const { distinct, fresh } = LZ.words.index(language);
      const words = distinct.x || distinct.f;
      return [{ value: String(words), label: 'Total unique words' }, { value: String(fresh ?? 0), label: 'New this month' }];
    },
    /** How many replies in the chat needed their translation: a share once there are enough, and lately when that can be told. */
    replyFields({ replies, needed, percent, trend }) {
      if (!replies) return [{ value: 'Not yet', label: 'Replies translated' }];
      return [{ value: percent === null ? `${needed} of ${replies}` : `${percent}%`, label: 'Replies translated' }, trend && { value: `${trend.now}%`, label: 'Last 4 weeks' }].filter(Boolean);
    },
    tenses: (verb, language) => verb.tenses.map((tense) => LZ.conjugations.tense(tense, language)).join(', '),
    signed: (count) => (count > 0 ? `+${count}` : `−${Math.abs(count)}`),
    kind(pos) {
      const label = LZ.words.posLabel(pos);
      return KINDS[label] ?? label;
    },
    /** The Words page of a language, as it was left. */
    page: (language) => ({ ...START, ...LZ.store.get('afterWords', {})[language] }),
    set(language, values) {
      const kept = LZ.store.get('afterWords', {});
      LZ.store.set({ afterWords: { ...kept, [language]: { ...LZ.after.page(language), page: 0, ...values } } });
    },
    sort: ({ filter, sort }) => sort ?? SORT[filter],
  };
})();
