// What only round 1 of the new Progress shows: mistakes to work on, and words to try.
(() => {
  const LZ = (window.LZ ??= {});
  // What is growing comes first and what is fading last; within each, what came up in the most checks.
  const ORDER = { more: 0, steady: 1, unknown: 2, fewer: 3 };
  const LATELY = { more: ', more often lately', steady: ', still coming up', fewer: ', less often lately', unknown: '' };
  const SHORT = 18;

  LZ.round1 = {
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
  };
})();
