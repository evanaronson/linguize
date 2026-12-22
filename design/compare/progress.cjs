'use strict';
// ProgressShotsTest.kt and TimeShotsTest.kt.
const { writing, CHECKS, SHORT_DATE, spinner } = require('./data/writing.cjs');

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
const translations = (app, needed, { each = 10, query = 'language=es' } = {}) => ({ app: `translations-${app}`, board: 'TranslationsScreen', query, data: `(LZ) => { ${NOW}
  LZ.reliance.reads = () => ${JSON.stringify(needed)}.flatMap((count, week) => Array.from({ length: ${each} }, (_, n) => ({ language: 'es', at: LZ.now - week * WEEK - n * 60_000, needed: n < count }))); }` });

/** Progress on nothing at all, then on [more]. */
const progress = (app, { language = 'es', state = 'written', more = '' } = {}) => ({ app: `progress-${app}`, board: 'ProgressScreen', query: `state=${state}`, data: `(LZ) => {
  ${NOW} Object.assign(LZ.data, { writing: [], saved: [], savedForms: {}, phrases: [], languages: ['es', 'ca', 'fr'], varieties: { es: 'es-ES' } });
  LZ.time.records = () => []; LZ.reliance.reads = () => []; LZ.store.set({ language: ${JSON.stringify(language)} }); ${more} }` });
/** The patterns come from checks of their own, apart from the writing. */
const EVERYTHING = `${writing()} { ${RECORDS} LZ.time.records = () => [...records, ...older]; }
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
const speeds = (app, trends) => ({ app: `time-${app}`, board: 'TimeSpentScreen', after: sheet(-2, trends.map(([title, records, language = 'es']) => [title, `${NOW}
  const week = (weeksAgo, perWord, { language = 'es', count = 5, offered = 2, rules = 2 } = {}) => Array.from({ length: count }, () => message(language, weeksAgo, 10, perWord * 10, 12_000, offered, rules));
  const other = message('fr', 0, 1, null, null, 0);
  LZ.time.records = () => [other, ${records}]; LZ.store.set({ language: ${JSON.stringify(language)} });`])) });
/** Each as this week's total, with its own words for "This week". */
const totals = (app, periods) => ({ app: `time-${app}`, board: 'TimeSpentScreen', after: sheet(0, periods.map(([title, total]) => [null, `
  const say = LZ.said ??= LZ.s;
  LZ.s = (name, ...args) => (name === 'lab_ia_progress_stat_this_week' ? '${title}' : say(name, ...args));
  LZ.time.reported ??= LZ.time.report(null);
  LZ.time.report = () => ({ ...LZ.time.reported, week: { messages: 0, measured: 0, estimated: 0, review: 0, untimed: 0, ...${JSON.stringify(total)} } });`])) });

/** The parts of ProgressShotsTest's pieces(), as the pages write them. */
const PIECES = () => {
  const header = (text) => `<h2 class="section-header t-label-large"><span>${text}</span></h2>`;
  const card = (...of) => `<div class="section-card text-card">${of.join('')}</div>`;
  const quiet = (text) => `<p class="quiet">${text}</p>`;
  const tile = ([value, label]) => `<div class="stat-tile"><span class="t-headline-small stat-value">${value}</span><span class="quiet">${label}</span></div>`;
  const legend = (series, text) => `<div class="chart-legend"><i class="chart-legend__dot series-${series}"></i><span class="quiet">${text}</span></div>`;
  document.querySelector('.screen-column').innerHTML = [
    header('Spanish'), card(`<div class="stat-row">${[['312', 'words'], ['1,204', 'dictionary words'], ['18', 'a label long enough to wrap']].map(tile).join('')}</div>`,
      tile(['7', 'days']), legend('measured', 'All your words: 312'), legend('review', 'Of the top 1,000: 118')),
    header('Auto-detect'), '<div style="height: 8px"></div>', card('<p class="t-title-small">Nothing yet</p>', '<p class="quiet" style="padding-top: 2px">How it fills.</p>'),
    '<div style="height: 8px"></div>', card('<p class="t-title-small">Not for this language</p>'),
    '<div class="page-loading"><span class="spinner"></span><span class="quiet">Reading your writing…</span></div>',
    header("How it's counted"), card(quiet('One short paragraph.'), '<div style="height: 8px"></div>', quiet('And another, long enough that it takes up more than one line of the card.')),
  ].join('');
};

module.exports = [
  progress('empty'),
  progress('empty-french', { language: 'fr' }),
  progress('empty-all-languages', { language: null }),
  progress('loading', { state: 'loading' }),
  progress('spanish', { more: EVERYTHING }),
  progress('all-languages', { language: null, more: EVERYTHING }),
  progress('new-words', { more: `LZ.now = Date.now(); ${writing(['es'], { start: Date.now(), step: 0 })}` }),
  progress('failed', { state: 'failed' }),
  progress('failed-kept', { state: 'failed, kept', more: writing() }),
  progress('phrasebook-unread', { state: 'phrasebook unread' }),
  { ...time('loading', '[]', 'state=loading'), after: spinner(1250) },
  { app: 'progress-pieces', board: 'TimeSpentScreen', after: async (page) => { await page.evaluate(PIECES); await spinner(1250)(page); } },
  time('empty', '[]'),
  { ...time('history-off', '[]'), data: `(LZ) => { LZ.time.records = () => []; LZ.settings.set({ historyEnabled: false }); }` },
  time('all-languages', '[...records, ...older]'),
  time('one-language', '[...records, ...older]', 'language=es'),
  time('one-message', `[elsewhere('fr', 0)]`),
  time('older-only', '[...records.map((record) => ({ ...record, words: 1, writing: null, review: null })), ...older]'),
  totals('totals', [
    ['Nothing', {}], ['Measured', { messages: 3, measured: 95_000, review: 40_000 }], ['Estimated', { messages: 1, estimated: 25_000, review: 5_000 }],
    ['Both, with untimed reviews', { messages: 8, measured: 60_000, estimated: 120_000, review: 30_000, untimed: 3 }],
    ['', { messages: 412, measured: 9_000_000, review: 3_900_000 }],
  ]),
  speeds('speed', [
    ['Faster', '...week(7, 4000), ...week(5, 3900), ...week(4, 3700), ...week(2, 3500), ...week(1, 3300), ...week(0, 3200)'],
    ['Slower', '...week(4, 4000), ...week(0, 5000)'],
    ['The same, the most written', `...week(4, 4000), ...week(0, 4200), ...week(0, 4000, { language: 'ca', count: 1 })`, null],
    ['One week', '...week(0, 4000)'],
  ]),
  speeds('speed-thin', [
    ['Nothing', '', null],
    ['Older rules only', '...week(3, 4000, { rules: 1 })'],
    ['Older rules left out', '...week(3, 4000, { rules: 1 }), ...week(1, 4000), ...week(0, 3900)'],
    ['Two weeks a point', '...[0, 1, 2, 3, 4, 5, 6, 7].flatMap((it) => week(it, 3000 + it * 100, { count: 3 }))'],
    ['No reviews', '...week(2, 4000, { offered: 0 }), ...week(0, 3000, { offered: 0 })'],
  ]),
  { app: 'time-message-lines', board: 'SessionScreen', after: (page) => page.evaluate(() => {
    const lines = [{ measured: true, time: [80, 35] }, { time: [40, 35] }, { measured: true, time: [80, null] }, { time: [40, null] }];
    document.querySelector('.screen-column').innerHTML = lines.map((check) => `<p class="card-note t-body-medium">${LZ.saved.timeLine(check)}</p>`).join('');
  }) },
  { ...translations('loading', [], { query: 'state=loading&language=es' }), after: spinner(1250) },
  translations('empty', []),
  translations('few', [1, 1], { each: 3 }),
  translations('weeks', [0, 4, 0, 10]),
  translations('down', [1, 2, 2, 3, 5, 6, 6, 7]),
  translations('up', [8, 7, 6, 6, 3, 2, 2, 1]),
  translations('same', [4, 4, 5, 4, 4, 5, 4, 4], { query: '' }),
];
