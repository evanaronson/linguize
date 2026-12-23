// What the new Progress and Words show that today's don't: how much is fixed over time, the words of every language
// together, and a Words page that starts on the words used, newest first. Counted from the same samples as today's (data-progress.js, data-conjugations.js).
(() => {
  const LZ = (window.LZ ??= {});
  LZ.home = 'AfterMain.dc.html';
  const SORT = { used: 'newest', tried: 'most_misused', not_yet: 'rank', all: 'rank' };
  // Whole words, where today's list has room only for "prep" and "interj".
  const KINDS = { adj: 'adjective', adv: 'adverb', art: 'article', conj: 'conjunction', interj: 'interjection', num: 'number', prep: 'preposition', pron: 'pronoun', det: 'determiner' };
  const DAY = 86_400_000;
  const START = { filter: 'used', sort: null, query: '', level: 'x', deck: null, page: 0, more: false };

  const month = (at) => new Date(at).toLocaleDateString('en-US', { month: 'long' });

  LZ.after = {
    /** Fixes, not rewordings, for each 100 words written, in this language or in all: the last six times four weeks, oldest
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
    /** The words used by the end of each day something was new, over these languages together: [{ day, words }]. */
    growth(languages) {
      const each = languages.map((language) => LZ.words.shown({ language, level: 'x' }).growth);
      return [...new Set(each.flatMap((points) => points.map((point) => point.day)))].sort((a, b) => a - b)
        .map((day) => ({ day, words: each.reduce((sum, points) => sum + (points.findLast((point) => point.day <= day)?.words ?? 0), 0) }));
    },
    month,
    /** "down from 8 in June", or null with nothing to compare. */
    change: ({ now, before, since }) => (now === null || before === null ? null : now === before ? `the same as in ${since}` : `${now < before ? 'down' : 'up'} from ${before} in ${since}`),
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
        "Writing in other apps can't be timed, so it's estimated from your speed in the chat. Speed over time leaves estimates out.",
        "Typical means the middle one, so one slow message doesn't change it.",
        'Only messages you sent or put back count, while History is on. Deleting one takes its time away.'],
      translations: ['A reply needed its translation if you looked at it for 2.5 seconds or more.',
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
        'Linguize groups the fixes itself, so treat the groups as hints. Different kinds of text can change the numbers too.',
        'Your 400 newest checks count. A text checked again counts once.',
        'Deleting a check takes its fixes away, and any explanation that used it.'],
    },
    used(language) {
      const { distinct, fresh } = LZ.words.index(language);
      const words = distinct.x || distinct.f;
      return { words, fresh, text: `${words === 1 ? 'word' : 'words'} used${fresh ? `, ${fresh} new this month` : ''}` };
    },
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
