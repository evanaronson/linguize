'use strict';
// WordsShotsTest.kt, over the writing of ProgressFixtures.kt.
const fs = require('node:fs');
const path = require('node:path');

const MINUTE = 60_000;
const DAY = 86_400_000;
const START = Date.UTC(2025, 0, 6, 10);
/** After today: written on one day, which draws no chart of words over time, or on several for the pictures of the chart. */
const LATER = Date.UTC(2050, 2, 1, 10);

/** A message, and the part of it a check corrected. */
const said = (id, language, text, at, wrong, source) => ({ id, language, text, at, source, changes: wrong ? [{ kind: 'fix', from: wrong, to: '' }] : [] });
const messages = (language, texts) => (start = START, step = 14 * DAY) => texts.map(([text, wrong], at) => said(`${language}-${at}`, language, text, start + at * step, wrong));
const spanish = messages('es', [
  ['Ayer fui al mercado con mi hermana y compramos pan, queso y fruta.'],
  ['Hoy trabajo en casa porque está lloviendo mucho.'],
  ['Me gusta la casa de mis abuelos, es muy grande y tiene un jardín.'],
  ['¿Vienes a cenar con nosotros el viernes? Cocinamos pasta.'],
  ['Quiero aprender a cocinar, pero nunca tengo tiempo.'],
  ['Ayer hablé con Marta en Barcelona y me dijo que vendrá en verano.'],
  ['No sabo la respuesta, pero puedo preguntar a mi jefe.', 'sabo'],
  ['Estoy feliz porque mañana vamos a la playa.'],
  ['El problema es que la gente no escucha.'],
  ['Si tuviera más dinero, viajaría por todo el mundo.'],
  ['Cuando era niño, vivíamos cerca del mar y jugábamos en la calle.'],
  ['Espero que puedas venir, será una fiesta muy divertido.', 'divertido'],
  ['He comido demasiado, necesito caminar un poco.'],
  ['Mi hermana ha comprado una casa nueva en el centro.'],
  ['¿Qué piensas hacer este fin de semana? Yo quiero dormir.'],
  ['Ponió la mesa y se fue sin decir nada.', 'Ponió'],
  ['Dime la verdad: ¿te gusta la ciudad?'],
  ['Estaba leyendo un libro cuando me llamaste.'],
]);
const catalan = messages('ca', [
  ['Avui treballo a casa perquè plou molt.'],
  ['Ahir vaig anar al mercat amb la meva germana.'],
  ["M'agrada molt la platja."],
  ['Vols venir a sopar amb nosaltres?'],
  ['No sé què fer aquest cap de setmana.'],
  ['Quan era petit vivíem a prop del mar.'],
  ['Espero que puguis venir demà.'],
  ["Tinc que marxar d'hora.", 'que'],
]);
const french = messages('fr', [["Je voudrais un café, s'il vous plaît."], ['Nous allons au marché demain matin.']]);

// What the app's morphology says of the words the samples of the prototype don't have.
const LEXICON = {
  ca: 'cap cap/det+cap/prep',
  es: 'porque porque/conj;una un/art+unir/v;verdad =verdad/n;abuelos abuelo/n;aprender aprender/v;caminar caminar/v;cena cenar/v+cena/n;centro =centro/n;cocinamos cocinar/v;cocinar cocinar/v;comido comer/v;comprado comprar/v;compramos comprar/v;decir decir/v;demasiado demasiado/adv;dinero =dinero/n;divertido divertir/v+divertido/adj;dormir dormir/v;durante durante/prep;escucha escuchar/v;feliz feliz/adj;fin fin/n;fruta =fruta/n;fue ser/v+ir/v;grande grande/adj;ha haber/v;hablando hablar/v;hablé hablar/v;hacer hacer/v;jardín =jardín/n;jugábamos jugar/v;leyendo leer/v;llamaste llamar/v;luego luego/adv;mar =mar/n;mensaje =mensaje/n;menudo =menudo/n;mil mil/num;muchas mucho/det+mucho/adj;mundo =mundo/n;nada nada/pron;nosotros nosotros/pron;nueva nuevo/adj;pan =pan/n;pasta =pasta/n;pasó pasar/v;piensas pensar/v;poco poco/det+poco/adj=poco/adv;ponió =~poner/v;preguntar preguntar/v;problema =problema/n;queso =queso/n;respuesta respuesta/n;sabo =~saber/v;se se/pron;seguimos seguir/v;será ser/v;tiene tener/v;verano =verano/n;viajaría viajar/v;vivíamos vivir/v',
};
/** Used and unused words of every part of speech. The deck itself counts hermana as a word of its own. */
const DECK = 'ser,v,to be;casa,n,house;y,conj,and;hermana,n,sister;trabajar,v,to work;ventana,n,window;olvidar,v,to forget;rápido,adj,fast;además,adv,besides;grande,adj,big;a menudo,,often;ojalá,interj,hopefully;llave,n,key;cerrar,v,to close';
/** A word of a bundled deck of the test's that only its spelling matches. */
const SPELLED = "LZ.data.lexicon.es += ';hermana';";
const bundled = (rows, more = "LZ.data.lexicon.es += ';hermana =hermana/n';") => `LZ.data.decks = { es: { rows: '${rows}' } }; ${more}`;
const NO_DECKS = 'LZ.data.decks = {};';
const IMPORTED = `LZ.data.importedDecks = [{ id: 'travel', name: 'Travel phrases', language: 'es', rows: 'mercado,n;playa,n;maleta,n' }, { id: 'cuina', name: 'Mots de cuina', language: 'ca', rows: 'forn,n' }];`;

/** The page's data: the writing, no decks imported, and [more]. */
const over = (writing, more = '') => `(LZ) => {
  LZ.writing.all = () => ${JSON.stringify(writing)};
  LZ.data.importedDecks = [];
  for (const [language, forms] of Object.entries(${JSON.stringify(LEXICON)})) LZ.data.lexicon[language] += ';' + forms;
  ${more}
}`;
const words = (app, query = '', { writing = spanish(LATER, MINUTE), more, ...rest } = {}) => (
  { app: `words-${app}`, board: 'WordsScreen', query: /language=|state=nothing/.test(query) ? query : `language=es&${query}`, data: over(writing, more), ...rest });
const word = (app, key, { writing = spanish(), more = NO_DECKS, language = 'es', ...rest } = {}) => (
  { app: `word-${app}`, board: 'WordDetailScreen', query: `word=${encodeURIComponent(`${key.slice(0, 2)}${language}:${key.slice(2)}`)}`, data: over(writing, more), ...rest });
/** The picture of a dialog is its window alone, as wide as the phone. */
const dialog = (it) => ({ ...it, css: '.scrim { padding: 0 !important; background: #000 !important; } .dialog { max-width: none !important; }' });

const long = 'y luego seguimos hablando de todo lo que pasó durante el viaje '.repeat(3);

/** The app's test drawing leaves a menu's shadow out. */
const SHADOWLESS = '.menu { box-shadow: none !important; }';
const SQUEEZED = 'a word squeezed to a few letters a line, which breaks a letter apart';
const TODAY = "today's date, which the app's test covers up";

module.exports = [
  words('loading', 'state=loading', { ignore: [{ box: [98, 23, 22, 22], why: 'the spinner, caught at another moment' }] }),
  words('failed', 'state=failed', { more: 'LZ.settings.set({ historyEnabled: false });' }),
  words('empty', 'state=nothing yet'),
  words('empty-deck', '', { writing: [] }),
  words('empty-french', 'language=fr&state=history off', { writing: [] }),
  words('lexemes'),
  words('forms', 'level=f'),
  words('lemmas', 'level=l'),
  words('catalan', 'language=ca', { writing: catalan(LATER, MINUTE) }),
  words('forms-only', 'language=ca', { writing: catalan(LATER, MINUTE),
    more: `LZ.data.lexicon.ca = ''; LZ.data.decks.ca = { rows: '${fs.readFileSync(path.join(__dirname, '../../app/src/main/assets/lab_vocab_ca.csv'), 'utf8').split('\n').slice(1, 5001).map((line) => line.split(',')[1]).join(';').replaceAll("'", "\\'")}' };` }),
  words('french', 'language=fr', { writing: french(LATER, MINUTE) }),
  words('language-unknown', 'language=', { writing: [said('a', null, 'Bon dia, how are you?', LATER)], more: NO_DECKS }),
  words('history-off', 'language=fr&state=history off', { writing: french(LATER, MINUTE) }),
  words('failed-kept', 'state=failed, kept'),
  words('new-this-month', 'query=xyz', { writing: spanish(Date.UTC(2026, 10, 17, 14, 20), 0), ignore: [{ box: [70, 1498, 20, 2], why: 'a line cut by the edge of the picture' }] }),
  words('short-deck', '', { writing: spanish(LATER, MINUTE).slice(0, 4), more: bundled(DECK), ignore: [{ box: [110, 3973, 24, 38], why: SQUEEZED }] }),
  words('used', 'filter=used'),
  words('not-yet', 'filter=not_yet'),
  words('not-yet-short', 'filter=not_yet', { writing: spanish(LATER, MINUTE).slice(0, 4), more: bundled(DECK) }),
  words('all-used', 'filter=not_yet', { more: bundled('casa,n;hermana,n;ser,v', SPELLED) }),
  words('used-wrong', 'filter=tried'),
  words('search', 'query=herman'),
  words('sort-most-used', 'sort=most_used'),
  words('sort-most-misused', 'sort=most_misused'),
  words('sort-newest', 'sort=newest'),
  words('sort-az', 'sort=az'),
  words('menu-show', 'menu=show', { css: SHADOWLESS }),
  words('menu-sort', 'menu=sort', { css: SHADOWLESS }),
  words('menu-count-by', 'menu=count by', { css: SHADOWLESS }),
  words('storage-notices', '', { board: 'WordsStorageNotices', query: '', data: null }),
  words('import-results', '', { board: 'WordsImportResults', query: '', data: null }),
  words('milestones', '', { board: 'WordsMilestones', query: '', data: null }),
  words('chart', '', { writing: spanish(LATER), ignore: [{ box: [223, 768, 102, 20], why: TODAY }, { box: [110, 1269, 24, 32], why: SQUEEZED }] }),
  words('chart-no-deck', '', { writing: spanish(LATER), more: NO_DECKS, ignore: [{ box: [223, 371, 102, 20], why: TODAY }] }),
  words('imported-decks', 'filter=tried', { more: IMPORTED }),
  words('menu-deck', 'filter=tried&menu=deck', { more: IMPORTED, css: SHADOWLESS }),
  words('imported-chosen', 'deck=travel', { more: IMPORTED }),
  words('deck-failed', 'language=fr&state=deck unread', { writing: french(LATER, MINUTE), more: "LZ.data.importedDecks = [{ id: 'cuisine', name: 'Mots de cuisine', language: 'fr', rows: 'four,n' }];" }),
  words('decks-unreadable', 'state=decks unread', { ignore: [{ box: [55, 1024, 80, 38], why: SQUEEZED }] }),
  dialog(words('import', 'dialog=import', { more: "LZ.data.deckFile = { name: 'My deck', rows: 'mercado' };" })),
  dialog(words('import-saving', 'dialog=import saving', { more: "LZ.data.deckFile = { name: 'A deck with quite a long name of its own', rows: 'mercado' }; LZ.store.set({ languages: ['es', 'ca', 'fr'] });" })),
  dialog(words('import-failed', 'dialog=import failed', { more: "LZ.data.deckFile = { name: 'A deck with quite a long name of its own', rows: 'mercado' }; LZ.store.set({ languages: ['es', 'ca', 'fr'] });" })),
  dialog(words('delete-deck', 'dialog=delete', { more: IMPORTED })),
  dialog(words('delete-deck-alone', 'dialog=delete', { more: IMPORTED })),
  word('deck', 'x:casa/n', { more: bundled(DECK) }),
  word('deck-unused', 'x:ventana/n', { more: bundled(DECK) }),
  word('by-spelling', 'x:hermana/n', { more: bundled('casa,n;hermana,n', SPELLED) }),
  word('form', 'f:hermana'),
  word('form-ambiguous', 'f:la'),
  word('tried', 'f:sabo'),
  word('lexeme', 'x:casa/n'),
  word('lexeme-ambiguous', 'x:ir/v'),
  word('lemma', 'l:ser'),
  word('contexts', 'f:gracias', { writing: [
    said('a', 'es', 'Gracias por la cena de ayer.', START),
    said('b', 'es', 'Muchas gracias por ayudarme con la mudanza.', START + DAY, null, 'chat'),
    said('c', 'es', 'Mil gracias, de verdad.', START + 2 * DAY, 'gracias', 'notes'),
    said('d', 'es', `${long}gracias ${long}`, START + 3 * DAY),
  ] }),
  word('many-contexts', 'f:gracias', { writing: Array.from({ length: 35 }, (_, at) => said(`${at}`, 'es', `Gracias por el mensaje ${at}.`, START + at * DAY)) }),
  word('gone', 'x:maleta/n'),
  { ...word('failed', 'x:casa/n'), query: 'state=failed' },
];
