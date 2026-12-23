'use strict';
// ProgressShotsTest.kt and TimeShotsTest.kt.
const { writing, LEXICON, CHECKS, SHORT_DATE, spinner } = require('./data/writing.cjs');

/** TimeModels.kt's Thursday. */
const NOW = `LZ.now = Date.UTC(2025, 10, 20, 12); ${SHORT_DATE}
  const WEEK = 7 * 86_400_000; let ids = 0;
  const message = (language, weeksAgo, words, writing, review, offered, rules = 2) => ({ id: 'm' + ids++, at: LZ.now - weeksAgo * WEEK, language, words, writing, review, offered, rules });`;
/** TimeModels.kt: eight weeks of Spanish, some Catalan and a French message. */
const RECORDS = `${NOW}
  const chat = (language, weeksAgo, perWord) => message(language, weeksAgo, 12, perWord * 12, 14_000, 3);
  const elsewhere = (language, weeksAgo) => message(language, weeksAgo, 15, null, 21_000, 2);
  const records = [0, 1, 2, 3, 4, 5, 6, 7].flatMap((week) => [...Array.from({ length: 5 + (week % 3) }, () => chat('es', week, 3000 + week * 150)), elsewhere('es', week)])
    .concat(chat('ca', 0, 4200), chat('ca', 2, 4200), elsewhere('ca', 1), elsewhere('fr', 3));
  const older = [5, 6, 7].map((week) => message('es', week, 7, null, null, 0));`;
const time = (app, records, query = '') => ({ app: `time-${app}`, board: 'TimeSpentScreen', query, data: `(LZ) => { ${RECORDS} LZ.time.records = () => ${records}; }` });

/** Replies by week, newest week first: how many of [each] needed their translation. */
const translations = (app, needed, { each = 10, query = 'language=es' } = {}) => ({ app: `translations-${app}`, board: 'TranslationsScreen', query, data: `(LZ) => { ${NOW} LZ.numbers.languages = () => ['es', 'ca', 'fr'];
  LZ.reliance.reads = () => ${JSON.stringify(needed)}.flatMap((count, week) => Array.from({ length: ${each} }, (_, n) => ({ language: 'es', at: LZ.now - week * WEEK - n * 60_000, needed: n < count }))); }` });

/** Progress on nothing at all, then on [more]. */
const progress = (app, { language = 'es', state = 'written', more = '', query = '', ignore } = {}) => ({ app: `progress-${app}`, ignore, board: 'ProgressScreen', query: `state=${state}${query}`, data: `(LZ) => {
  ${NOW} Object.assign(LZ.data, { writing: [], saved: [], savedForms: {}, phrases: [], languages: ['es', 'ca', 'fr'], varieties: { es: 'es-ES' } });
  LZ.time.records = () => []; LZ.reliance.reads = () => []; LZ.store.set({ language: ${JSON.stringify(language)} }); ${more} }` });
/** The patterns come from checks of their own, apart from the writing. */
const LEXEMES = `for (const [language, forms] of Object.entries(${JSON.stringify(LEXICON)})) LZ.data.lexicon[language] += ';' + forms;`;
const EVERYTHING = `${writing()} ${LEXEMES} { ${RECORDS} LZ.time.records = () => [...records, ...older]; }
  const reads = (language, each, needed) => needed.flatMap((count, week) => Array.from({ length: each }, (_, n) => ({ language, at: LZ.now - week * WEEK - n * 60_000, needed: n < count })));
  LZ.reliance.reads = () => [...reads('es', 10, [1, 2, 2, 3, 5, 6, 6, 7]), ...reads('ca', 4, [2])];
  LZ.data.phrases = ['es', 'es', 'ca'].map((language, id) => ({ id, language }));
  const { report } = LZ.patterns;
  LZ.patterns.report = (language) => { const mine = LZ.data.writing; LZ.data.writing = ${JSON.stringify(CHECKS)}; try { return report(language); } finally { LZ.data.writing = mine; } };`;

/** Draws a card of the page once for each of the test's states, one under another: [title or null, script]. */
const sheet = (which, states) => async (page) => {
  const drawn = [];
  for (const [title, script] of states) {
    await page.evaluate(`(() => { ${script} LZ.store.set({}); })()`);
    await page.waitForTimeout(50);
    const card = await page.evaluate((at) => document.querySelectorAll('.section-card')[at < 0 ? document.querySelectorAll('.section-card').length + at : at].outerHTML, which);
    drawn.push(title ? `<h2 class="section-header t-label-large"><span>${title}</span></h2>${card}` : card);
  }
  await page.evaluate((all) => { document.querySelector('.screen-column').innerHTML = all.join(''); }, drawn);
};
const speeds = (app, trends) => ({ app: `time-${app}`, board: 'TimeSpentScreen', query: 'language=es', after: sheet(-1, trends.map(([title, records]) => [title, `${NOW}
  const week = (weeksAgo, perWord, { language = 'es', count = 5, offered = 2, rules = 2 } = {}) => Array.from({ length: count }, () => message(language, weeksAgo, 10, perWord * 10, 12_000, offered, rules));
  const other = message('es', 0, 1, null, null, 0);
  LZ.time.records = () => [other, ${records}]; `])) });
/** Each as this week's total, under its own title. */
const totals = (app, periods) => ({ app: `time-${app}`, board: 'TimeSpentScreen', after: sheet(0, periods.map(([title, total]) => [title, `
  LZ.time.reported ??= LZ.time.report(null);
  LZ.time.report = () => ({ ...LZ.time.reported, week: { messages: 0, measured: 0, estimated: 0, review: 0, untimed: 0, ...${JSON.stringify(total)} } });`])) });

/** The parts of ProgressShotsTest's pieces(), as the pages write them. */
const PIECES = () => {
  const scope = (text, flag = '') => `<h2 class="scope-heading ${flag ? '' : 'scope-heading--first'}">${flag}<span class="t-title-large grow">${text}</span></h2>`;
  const empty = (title, hint) => `<div class="section-card text-card" style="margin-top: 8px"><p class="t-title-small">${title}</p>${hint ? `<p class="quiet" style="padding-top: 2px">${hint}</p>` : ''}</div>`;
  const flag = document.querySelector('.scope-heading > :not(span)').outerHTML;
  document.querySelector('.screen-column').innerHTML = [
    scope('Progress of every language'), empty('Nothing yet', 'How it fills.'), empty('Not for this language'), scope('French', flag),
    '<div class="places"><button class="place"><span class="place__top"><i class="ic ic-progress-words"></i><span class="chevron"></span></span><span class="t-title-medium">One place</span><span class="t-body-medium muted">A line about it that takes up more than the width it has</span></button></div>',
    '<div class="page-loading"><span class="spinner"></span><span class="quiet">Reading your writing…</span></div>',
  ].join('');
};

module.exports = [
  progress('empty'),
  progress('empty-french', { language: 'fr' }),
  progress('empty-all-languages', { language: null }),
  { ...progress('loading', { state: 'loading' }), after: spinner(1250) },
  progress('spanish', { more: EVERYTHING }),
  progress('all-languages', { language: null, more: EVERYTHING }),
  progress('catalan-page', { more: `${EVERYTHING} LZ.reliance.reads = () => [];`, query: '&route=scoped:ca:progress' }),
  progress('only-phrases', { language: null, more: "LZ.data.phrases = [{ id: 1, language: 'fr' }];" }),
  progress('new-words', { more: `LZ.now = Date.now(); ${writing(['es'], { start: Date.now(), step: 0 })} ${LEXEMES}` , ignore: [{ box: [32, 640, 296, 130], why: 'the test counts words by the real date and time by its own' }] }),
  progress('failed', { state: 'failed' }),
  progress('failed-kept', { state: 'failed, kept', more: writing() + LEXEMES }),
  progress('phrasebook-unread', {}),
  { ...time('loading', '[]', 'state=loading'), after: spinner(1250) },
  { app: 'progress-pieces', board: 'ProgressScreen', query: 'language=fr', data: "(LZ) => { LZ.data.phrases = [{ id: 1, language: 'fr' }]; }", after: async (page) => { await page.evaluate(PIECES); await spinner(1250)(page); } },
  time('empty', '[]'),
  { ...time('history-off', '[]'), data: `(LZ) => { LZ.time.records = () => []; LZ.settings.set({ historyEnabled: false }); }` },
  time('all-languages', '[...records, ...older]'),
  time('one-language', '[...records, ...older]', 'language=es'),
  time('one-message', `[elsewhere('fr', 0)]`),
  time('older-only', '[...records.map((record) => ({ ...record, words: 1, writing: null, review: null })), ...older]'),
  totals('totals', [
    ['Nothing', {}], ['Measured', { messages: 3, measured: 95_000, review: 40_000 }], ['Estimated', { messages: 1, estimated: 25_000, review: 5_000 }],
    ['Hours of both', { messages: 1412, measured: 9_000_000, estimated: 1_200_000, review: 3_900_000 }],
  ]),
  speeds('speed', [
    ['Faster', '...week(7, 4000), ...week(5, 3900), ...week(4, 3700), ...week(2, 3500), ...week(1, 3300), ...week(0, 3200)'],
    ['Slower', '...week(4, 4000), ...week(0, 5000)'],
    ['The same', '...week(4, 4000), ...week(0, 4200)'],
    ['One week', '...week(0, 4000)'],
  ]),
  speeds('speed-thin', [
    ['Nothing', ''],
    ['Older rules only', '...week(3, 4000, { rules: 1 })'],
    ['Older rules left out', '...week(3, 4000, { rules: 1 }), ...week(1, 4000), ...week(0, 3900)'],
    ['Two weeks a point', '...[0, 1, 2, 3, 4, 5, 6, 7].flatMap((it) => week(it, 3000 + it * 100, { count: 3 }))'],
    ['No reviews', '...week(2, 4000, { offered: 0 }), ...week(0, 3000, { offered: 0 })'],
  ]),
  { app: 'time-message-lines', board: 'SessionScreen', after: (page) => page.evaluate(() => {
    const lines = [{ measured: true, time: [80, 35] }, { time: [40, 35] }, { time: [40, null] }];
    document.querySelector('.screen-column').innerHTML = lines.map((check) => `<div class="section-card"><div class="stats" style="padding-block: 14px">${LZ.numbers.messageTime(check).filter(Boolean)
      .map(({ value, label }) => `<div><span class="stat-value t-headline-small">${value}</span><span class="t-body-medium muted">${label}</span></div>`).join('')}</div></div>`).join('');
  }) },
  { ...translations('loading', [], { query: 'state=loading&language=es' }), after: spinner(1250) },
  translations('empty', []),
  translations('few', [1, 1], { each: 3 }),
  translations('weeks', [0, 4, 0, 10]),
  translations('down', [1, 2, 2, 3, 5, 6, 6, 7]),
  translations('up', [8, 7, 6, 6, 3, 2, 2, 1]),
  translations('same', [4, 4, 5, 4, 4, 5, 4, 4]),
];
