'use strict';
// What the tests of Progress and the pages it opens have the writer write (ProgressFixtures.kt), with the verbs the app finds
// in it (as in data-conjugations.js: [form|lemma tense:person], * for one that a fix changed).
const LINES = {
  es: [
    'Ayer [fui|ir preterite:1s, ser preterite:1s] al mercado con mi hermana y [compramos|comprar present:1p, comprar preterite:1p] pan, queso y fruta.',
    'Hoy [trabajo|trabajar present:1s] en casa porque [está|estar present:3s, estar imperative:2s] [lloviendo|llover gerund] mucho.',
    'Me [gusta|gustar present:3s, gustar imperative:2s] la casa de mis abuelos, [es|ser present:3s] muy grande y [tiene|tener present:3s] un jardín.',
    '¿[Vienes|venir present:2s] a [cenar|cenar infinitive] con nosotros el viernes? [Cocinamos|cocinar present:1p, cocinar preterite:1p] pasta.',
    '[Quiero|querer present:1s] [aprender|aprender infinitive] a [cocinar|cocinar infinitive], pero nunca [tengo|tener present:1s] tiempo.',
    'Ayer [hablé|hablar preterite:1s] con Marta en Barcelona y me [dijo|decir preterite:3s] que [vendrá|venir future:3s] en verano.',
    ['No sabo la respuesta, pero [puedo|poder present:1s] [preguntar|preguntar infinitive] a mi jefe.', 'sabo'],
    '[Estoy|estar present:1s] feliz porque mañana [vamos|ir present:1p, ir imperative:1p] a la playa.',
    'El problema [es|ser present:3s] que la gente no [escucha|escuchar present:3s, escuchar imperative:2s].',
    'Si [tuviera|tener imperfect_subjunctive:1s, tener imperfect_subjunctive:3s] más dinero, [viajaría|viajar conditional:1s, viajar conditional:3s] por todo el mundo.',
    'Cuando [era|ser imperfect:1s, ser imperfect:3s] niño, [vivíamos|vivir imperfect:1p] cerca del mar y [jugábamos|jugar imperfect:1p] en la calle.',
    ['[Espero|esperar present:1s] que [puedas|poder present_subjunctive:2s] [venir|venir infinitive], [será|ser future:3s] [una|unir present_subjunctive:1s, unir present_subjunctive:3s] fiesta muy [*divertido|divertir participle].', 'divertido'],
    '[He comido|comer perfect:1s] demasiado, [necesito|necesitar present:1s] [caminar|caminar infinitive] un poco.',
    'Mi hermana [ha comprado|comprar perfect:3s] [una|unir present_subjunctive:1s, unir present_subjunctive:3s] casa nueva en el centro.',
    '¿Qué [piensas|pensar present:2s] [hacer|hacer infinitive] este fin de semana? Yo [quiero|querer present:1s] [dormir|dormir infinitive].',
    ['Ponió la mesa y se [fue|ir preterite:3s, ser preterite:3s] sin [decir|decir infinitive] nada.', 'Ponió'],
    '[Dime|decir imperative:2s] la verdad: ¿te [gusta|gustar present:3s, gustar imperative:2s] la ciudad?',
    '[Estaba|estar imperfect:1s, estar imperfect:3s] [leyendo|leer gerund] un libro cuando me [llamaste|llamar preterite:2s].',
  ],
  ca: [
    'Avui [treballo|treballar present:1s] a casa perquè plou molt.',
    'Ahir [vaig anar|anar periphrastic_past:1s] al mercat amb la meva germana.',
    "M'[agrada|agradar present:3s, agradar imperative:2s] molt la platja.",
    '[Vols|voler present:2s] [venir|venir infinitive] a [sopar|sopar infinitive] amb nosaltres?',
    'No [sé|saber present:1s] què [fer|fer infinitive] aquest cap de setmana.',
    'Quan [era|ser imperfect:1s, ser imperfect:3s] petit [vivíem|viure imperfect:1p] a prop del mar.',
    '[Espero|esperar present:1s] que [puguis|poder present_subjunctive:2s] [venir|venir infinitive] demà.',
    ["[Tinc|tenir present:1s] que [marxar|marxar infinitive] d'hora.", 'que'],
  ],
  fr: ["Je voudrais un café, s'il vous plaît.", 'Nous allons au marché demain matin.'],
};
const START = Date.UTC(2025, 0, 6, 10);

/** Replaces the samples' writing with the test's in [languages], a message every [step] days from [start]. */
exports.writing = (languages = ['es', 'ca', 'fr'], { start = START, step = 14, few } = {}) => {
  const rows = languages.flatMap((language) => LINES[language].slice(0, few).map((line, at) => {
    const [text, wrong] = [line].flat();
    return [new Date(start + at * step * 86_400_000).toISOString().slice(0, 16), language, 'chat', text, ...(wrong ? [[wrong, 'otra cosa', '']] : [])];
  }));
  return `Object.assign(LZ.data, { writing: ${JSON.stringify(rows)}, saved: [], savedForms: {} });`;
};

/** [from, to, why, the group the app puts it in and what it goes by], and the messages it is in. */
const FIXES = [
  [['tambien', 'también', '', 'accents exact'], (n) => n < 6],
  [['esta', 'está', 'The verb takes an accent; esta without one means this.', 'accents exact'], (n) => n < 4],
  [['es cansado', 'está cansado', 'Use estar for how someone feels now.', 'ser_estar words'], (n) => n >= 6],
  [['por ti', 'para ti', 'Para says who something is for.', 'por_para words'], (n) => n % 2 === 0],
  [['bonito', 'bonita', '', 'gender words'], (n) => n === 3],
  [['un ciudad grande', 'aquella ciudad', 'Ciudad is feminine.', 'gender reason'], (n) => n === 8],
  [['vienes', 'vengas', 'After espero que, Spanish uses the subjunctive.', 'subjunctive reason'], (n) => n === 2 || n === 9],
  [[',', '', '', 'punctuation exact'], (n) => n === 1 || n === 10],
  [['coger el bus', 'tomar el bus', 'Tomar is safer in Latin America.', 'other words'], (n) => n === 5],
  [['madrid', 'Madrid', '', 'capitals exact'], (n) => n === 7],
];
const [TAMBIEN, ESTA, , , , , , , COGER] = FIXES.map(([fix]) => fix);

/** A saved check on [day] (days since 1970) with [fixes]. */
const check = (day, text, fixes, place = 'Gmail') => [new Date(day * 86_400_000).toISOString().slice(0, 16), 'es', place, text, ...fixes];
exports.check = check;
exports.FIX = { TAMBIEN, ESTA, COGER };
/** What History holds for the patterns: twelve Spanish checks, ten days apart. */
exports.CHECKS = Array.from({ length: 12 }, (_, n) => check(20_300 + n * 10, `Mensaje ${n}`, FIXES.filter(([, has]) => has(n)).map(([fix]) => fix), n % 3 ? 'Gmail' : 'chat'));

/** The app says a date's year unless it is the phone's own year, which is past the tests'. */
exports.SHORT_DATE = `LZ.dates.shortDate = (at) => new Intl.DateTimeFormat('en-US', { dateStyle: 'medium' }).format(at);`;

/** Stops the spinner where the pictures caught it. */
exports.spinner = (at) => (page) => page.evaluate((ms) => document.getAnimations().forEach((it) => { it.pause(); it.currentTime = ms; }), at);

// What the app's morphology says of the words the samples of the prototype don't have.
const LEXICON = {
  ca: 'cap cap/det+cap/prep',
  es: 'porque porque/conj;una un/art+unir/v;verdad =verdad/n;abuelos abuelo/n;aprender aprender/v;caminar caminar/v;cena cenar/v+cena/n;centro =centro/n;cocinamos cocinar/v;cocinar cocinar/v;comido comer/v;comprado comprar/v;compramos comprar/v;decir decir/v;demasiado demasiado/adv;dinero =dinero/n;divertido divertir/v+divertido/adj;dormir dormir/v;durante durante/prep;escucha escuchar/v;feliz feliz/adj;fin fin/n;fruta =fruta/n;fue ser/v+ir/v;grande grande/adj;ha haber/v;hablando hablar/v;hablé hablar/v;hacer hacer/v;jardín =jardín/n;jugábamos jugar/v;leyendo leer/v;llamaste llamar/v;luego luego/adv;mar =mar/n;mensaje =mensaje/n;menudo =menudo/n;mil mil/num;muchas mucho/det+mucho/adj;mundo =mundo/n;nada nada/pron;nosotros nosotros/pron;nueva nuevo/adj;pan =pan/n;pasta =pasta/n;pasó pasar/v;piensas pensar/v;poco poco/det+poco/adj=poco/adv;ponió =~poner/v;preguntar preguntar/v;problema =problema/n;queso =queso/n;respuesta respuesta/n;sabo =~saber/v;se se/pron;seguimos seguir/v;será ser/v;tiene tener/v;verano =verano/n;viajaría viajar/v;vivíamos vivir/v',
};
exports.LEXICON = LEXICON;
