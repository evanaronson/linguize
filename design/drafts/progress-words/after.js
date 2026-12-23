// What the new Progress and Words show that today's don't: what to work on, words to try, and a Words page that starts on
// the words used, newest first. Counted from the same samples as today's (data-progress.js, data-conjugations.js).
(() => {
  const LZ = (window.LZ ??= {});
  LZ.home = 'AfterMain.dc.html';
  // What is growing comes first and what is fading last; within each, what came up in the most checks.
  const ORDER = { more: 0, steady: 1, unknown: 2, fewer: 3 };
  const LATELY = { more: ', more often lately', steady: ', still coming up', fewer: ', less often lately', unknown: '' };
  const SORT = { used: 'newest', tried: 'most_misused', not_yet: 'rank', all: 'rank' };
  const SHORT = 18;
  // Whole words, where today's list has room only for "prep" and "interj".
  const KINDS = { adj: 'adjective', adv: 'adverb', art: 'article', conj: 'conjunction', interj: 'interjection', num: 'number', prep: 'preposition', pron: 'pronoun', det: 'determiner' };
  const START = { filter: 'used', sort: null, query: '', level: 'x', deck: null, page: 1 };

  LZ.after = {
    /** The recurring fixes to work on first, in these languages: each with the change made most, or the newest that fits a line. */
    mistakes(languages, most = 3) {
      return languages.flatMap((language) => LZ.patterns.report(language).patterns.map((pattern) => ({ language, pattern })))
        .sort((a, b) => ORDER[a.pattern.trend] - ORDER[b.pattern.trend] || b.pattern.checks - a.pattern.checks).slice(0, most)
        .map(({ language, pattern }) => {
          const [pair] = pattern.pairs;
          const short = pattern.examples.find((example) => example.from.length + example.to.length <= SHORT);
          const { from, to } = pair.count > 1 ? pair : short ?? pattern.examples[0];
          const times = pattern.examples.length;
          const busiest = Math.max(1, ...pattern.buckets);
          return { language, kind: pattern.kind, name: LZ.patterns.kind(pattern.kind), from: from.toLowerCase(), to: to.toLowerCase(),
            often: `${times} times${LATELY[pattern.trend]}`, bars: pattern.buckets.map((count) => (count ? count / busiest : null)) };
        });
    },
    /** Five common words not used yet, or null without a list of common words in that language. */
    next(language) {
      const { cover } = LZ.words.shown({ language, level: 'x' });
      const words = cover?.deck.bundled ? LZ.words.tryNext(cover).targets : [];
      return words.length ? words : null;
    },
    used(language) {
      const { distinct, fresh } = LZ.words.index(language);
      const words = distinct.x || distinct.f;
      return { words, text: `${words === 1 ? 'word' : 'words'} used${fresh ? `, ${fresh} new this month` : ''}` };
    },
    kind(pos) {
      const label = LZ.words.posLabel(pos);
      return KINDS[label] ?? label;
    },
    /** The Words page of a language, as it was left. */
    page: (language) => ({ ...START, ...LZ.store.get('afterWords', {})[language] }),
    set(language, values) {
      const kept = LZ.store.get('afterWords', {});
      LZ.store.set({ afterWords: { ...kept, [language]: { ...LZ.after.page(language), page: 1, ...values } } });
    },
    sort: ({ filter, sort }) => sort ?? SORT[filter],
  };
})();
