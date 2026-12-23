'use strict';
// ConjugationsShotsTest.kt and PatternsShotsTest.kt.
const { writing, check, CHECKS, FIX, SHORT_DATE, spinner } = require('./data/writing.cjs');

/** A page drawn by itself has its language's colour as if it were the first. */
const ONE_COLOUR = "LZ.numbers.series = () => 'series-measured';";
const conjugations = (app, board, query, data = writing(['es', 'ca'])) => ({ app: `conjugations${app && `-${app}`}`, board, query, data: `(LZ) => { ${SHORT_DATE} ${ONE_COLOUR} ${data} }` });
const page = (app, { language = 'es', state = 'page', data } = {}) => conjugations(app, 'ConjugationsScreen', `state=${state}&language=${language}`, data);
const cell = (app, form, state = 'page') => conjugations(`cell-${app}`, 'ConjugationCellScreen', `route=conjugation:${form}&state=${state}`);
const verbs = (app, query = '', form = '') => conjugations(`verbs${app && `-${app}`}`, 'ConjugationVerbsScreen', `route=conjugation_verbs:es:${form}${query}`);

const NOTHING = writing([]);
const history = (checks) => `Object.assign(LZ.data, { writing: ${JSON.stringify(checks)}, saved: [], savedForms: {} });`;
const patterns = (app, state = 'page', { checks = CHECKS, language = 'es', data = '' } = {}) => ({ app: `patterns-${app}`, board: 'PatternsScreen', query: `state=${state}&language=${language}`,
  data: `(LZ) => { ${SHORT_DATE} LZ.now = Date.UTC(2025, 10, 20, 12); ${history(checks)} LZ.settings.set({ hasKey: true, service: 'gemini' });
    LZ.data.explanations.es = { summary: 'You often leave out written accents, and mix up ser and estar for feelings.', tips: [['accents', 'Read también, está and más aloud: the stressed vowel carries the accent.'], ['ser_estar', 'Use estar for how someone feels right now: está cansado.']] }; ${data} }` });
const pattern = (app, kind, { checks = CHECKS, state = 'page' } = {}) => ({ app: `pattern-${app}`, board: 'PatternDetailScreen',
  // The app's arrow comes from a font with a taller line, which puts the text around it half a dp lower.
  css: '.list-row__text:has(> :only-child) { position: relative; top: 0.6px; }', query: `route=pattern:${kind}&language=es&state=${state}`,
  data: `(LZ) => { ${SHORT_DATE} ${history(checks)} }` });

const MORE = (page) => page.click('.more-stats__toggle');
const SHADOW = "the menu's shadow: the app's pictures cut a window over the screen off at its edge";

module.exports = [
  { ...page('loading', { state: 'loading', data: NOTHING }), after: spinner(1250) },
  page('failed', { state: 'failed', data: NOTHING }),
  page('failed-kept', { state: 'failed-kept' }),
  page('empty', { data: NOTHING }),
  page('unavailable', { language: 'fr' }),
  page('spanish'),
  page('catalan', { language: 'ca' }),
  { ...page('more-stats', { data: `LZ.now = Date.now(); ${writing(['es', 'ca'])}` }), after: MORE },
  page('one-message', { data: writing(['es'], { few: 1 }) }),
  cell('used', 'es:present:1s'),
  cell('shared', 'es:present:1p'),
  cell('two-verbs', 'es:preterite:1s'),
  cell('unused', 'es:conditional:2p'),
  cell('infinitive', 'es:infinitive'),
  cell('catalan', 'ca:present:1s'),
  { ...cell('loading', 'es:present:1s', 'loading'), after: spinner(1250) },
  cell('failed', 'es:present:1s', 'failed'),
  verbs(''),
  verbs('cell', '', 'present:1s'),
  { ...verbs('loading', '&state=loading'), after: spinner(1250) },
  verbs('failed', '&state=failed'),
  { ...verbs('menu', '&state=menu'), ignore: [{ box: [143, 136, 3, 163], why: SHADOW }, { box: [16, 296, 130, 3], why: SHADOW }] },
  verbs('az', '&sort=az'),
  verbs('forms', '&sort=forms'),
  verbs('search', '&query=com'),
  verbs('no-match', '&query=xyz'),
  { app: 'conjugations-titles', skip: 'five titles of the bar one under another; the bar of conjugations-cell-* and -verbs-* says them' },
  { ...patterns('loading', 'loading'), after: spinner(1250) },
  patterns('failed', 'failed'),
  patterns('failed-kept', 'failed-kept'),
  patterns('empty', 'page', { checks: [] }),
  patterns('history-off', 'page', { checks: [], data: 'LZ.settings.set({ historyEnabled: false });' }),
  patterns('none-recurring', 'page', { checks: [check(20_300, 'a', [FIX.COGER]), check(20_310, 'b', [FIX.ESTA])] }),
  patterns('ask'),
  { app: 'patterns-all-languages', skip: 'nothing in the app opens Patterns for every language' },
  { ...patterns('more-stats'), after: MORE },
  patterns('fixes', 'page', { checks: Array.from({ length: 33 }, (_, at) => check(20_250 + at * 5, `Hoy esta lloviendo mucho y no quiero salir de casa ${at}`, Array(at < 16 ? 2 : 1).fill(FIX.ESTA))) }),
  patterns('exact-only', 'page', { checks: [0, 1, 2].map((day) => check(20_300 + day, `a${day}`, [FIX.ESTA])) }),
  patterns('no-key', 'page', { data: 'LZ.settings.set({ hasKey: false });' }),
  { ...patterns('explaining', 'explaining'), after: spinner(750) },
  patterns('explained', 'explained'),
  patterns('explained-outdated', 'page', { data: `LZ.store.set({ patternExplanation: LZ.patterns.answer('es') });
    LZ.data.writing = [...LZ.data.writing, ${JSON.stringify(check(20_420, 'Mensaje nuevo', [['mas', 'más', '', 'accents exact']]))}];` }),
  patterns('explain-failed', 'explain-failed'),
  patterns('explain-failed-reason', 'explain-reason'),
  pattern('exact', 'accents'),
  pattern('inferred', 'ser_estar'),
  pattern('several-bases', 'gender'),
  pattern('from-reason', 'subjunctive'),
  pattern('deleted-text', 'punctuation'),
  pattern('other', 'other'),
  pattern('other-empty', 'other', { checks: [] }),
  pattern('missing', 'elision'),
  { ...pattern('loading', 'accents', { state: 'loading' }), after: spinner(1250) },
  pattern('failed', 'accents', { state: 'failed' }),
];
