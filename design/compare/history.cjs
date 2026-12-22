'use strict';
// HistoryShotsTest.kt, NotesShotsTest.kt and the Phrasebook in LibraryShotsTest.kt.

/** Runs [fill] in the page with [values], which its source text can't see otherwise. */
const data = (fill, values = {}) => `(LZ) => (${fill})(LZ, ${JSON.stringify(values)})`;

/** 3 March 2024, 12:00. */
const NOON = 1_709_467_200_000;
const DAY = 86_400_000;

// ---- History ----

const whatsApp = { origin: 'app', app: 'WhatsApp' };
const gmail = { origin: 'app', app: 'Gmail' };
const row = (minutesBefore, text, source, { language = 'ca', fixes = 0, rewordings = 0, taken = 0, ...rest } = {}) =>
  ({ id: `row${minutesBefore}`, at: NOON - minutesBefore * 60_000, text, ...source, language, fixes, rewordings, taken, changes: [], ...rest });
const messages = [
  row(0, 'Ens veiem demà a les nou?', whatsApp, { fixes: 2, rewordings: 1, taken: 2 }),
  row(35, 'Me puedes mandar el informe cuando lo tienes?', gmail, { id: 'informe', language: 'es', fixes: 1, outcome: 'copied' }),
  row(90, 'Ayer yo fui al cine con mis amigo', { origin: 'chat', chat: { id: 'c1', title: 'Weekend plans' } }, { language: 'es', fixes: 2, taken: 1 }),
  row(1_500, 'Bon dia! Com estàs amb la pluja?', whatsApp, { detected: true }),
  row(1_560, 'Could you look at this before the meeting tomorrow? It should not take more than ten minutes, I think.', gmail,
    { language: 'en', detected: true, rewordings: 1 }),
  row(1_600, 'asdf qwer', whatsApp, { language: null, status: 'unclear' }),
  row(1_640, 'Bonjour tout le monde', { origin: 'app' }, { status: 'wrong_language' }),
  row(2_900, 'Una frase sense connexió', whatsApp, { outcome: 'failed', status: null }),
  row(2_950, 'Una frase a mitges', gmail, { outcome: 'abandoned', status: null }),
  row(2_990, 'Sense resultat', { origin: 'chat' }, { status: null }),
];

const more = [...messages, { ...messages.at(-1), id: 'next' }];

/** kept: how many checks the phone keeps, one a day, for the card at the end. */
const list = (app, { shown = messages, kept = 0, language = null, ...rest } = {}) => ({
  app: `history-${app}`, board: 'HistoryScreen', ...rest,
  data: data((LZ, values) => {
    LZ.data.saved = values.kept;
    LZ.saved.all = () => values.shown;
    LZ.store.set({ language: values.language });
  }, { shown, language, kept: Array.from({ length: kept }, (_, days) => ({ id: `kept${days}`, at: NOON - days * DAY })) }),
});
/** A dialog is as wide as the screen in the app's pictures; see .scrim in kit.css. */
const DIALOG = '.scrim { padding: 0 !important; } .dialog { max-width: none !important; }';
/** The tabs, which a snackbar stands over, aren't in these pictures. */
const SNACKBAR = '.snackbar { bottom: 12px !important; }';
const press = (...names) => async (page) => { for (const name of names) await page.getByRole('button', { name }).or(page.getByRole('option', { name })).first().click(); };

// ---- A saved check ----

const CINEMA = {
  id: 'check', at: NOON, ...whatsApp, language: 'es', text: 'Ayer yo fui al cine con mis amigo', outcome: 'applied',
  changes: [
    { kind: 'fix', from: 'yo fui', to: 'fui', why: 'Spanish leaves the subject out when the verb already says it.', confidence: 9, impact: 4, decision: 'accepted' },
    { kind: 'natural', from: 'al cine', to: 'a ver una película', why: 'It says what you did there.', confidence: 6, impact: 3, decision: 'ignored' },
    { kind: 'fix', from: 'amigo', to: 'amigos', why: 'Plural, to agree with mis.', confidence: 10, impact: 7, decision: 'ignored' },
  ],
  meaning: 'You went to the cinema with your friends yesterday.',
  assumptions: [{ about: 'When', assumed: 'Yesterday' }, { about: 'Who', assumed: 'Several friends' }],
  landing: { overall: 'could_land_differently', summary: 'Friendly and plain.', warmth: 4, directness: 3, formality: 2, drivers: ['mis amigo'], notes: ['Nothing says how it was.'] },
};
const decided = (...decisions) => ({ changes: CINEMA.changes.map((change, index) => ({ ...change, decision: decisions[index] })) });
/** A check with nothing found in it. */
const bare = (text, more) => ({ id: 'check', at: NOON, ...whatsApp, text, outcome: 'none', changes: [], ...more });
const [yo, , amigos] = CINEMA.changes;
/** Changes whose places no longer fit the text. */
const damaged = { final: 'Ayer fui al cine con mis amigo', changes: [
  { ...yo, from: 'yo', to: '', start: -20 },
  { ...amigos, from: '', start: -20 },
  { ...CINEMA.changes[1], start: -20, decision: 'retired' },
  { ...yo, from: 'yo', to: '', why: null, start: -20, decision: 'copied' },
] };

const check = (app, saved = {}, { board = 'SessionScreen', query = '', ...rest } = {}) => ({
  app: `history-check-${app}`, board, query: `session=check${query}`, ...rest,
  data: data((LZ, values) => { LZ.data.saved = [values.saved]; }, { saved: { ...CINEMA, ...saved } }),
});
const change = (index) => async (page) => { await page.locator('.change').nth(index).click(); };

// ---- Notes ----

const pluja = { id: 'pluja', at: NOON, text: 'Bon dia! Com estàs amb la pluja?' };
const notes = [
  pluja,
  { id: '2', at: NOON - DAY, title: 'To the school', text: 'Benvolguda senyora Puig,\n\nLi escric per la reunió.' },
  { id: '3', at: NOON - 9 * DAY, text: 'Could you look at this before the meeting tomorrow? It should not take more than ten minutes.' },
  { id: '4', at: NOON - 40 * DAY, text: '\n\nHola\nQue tal?' },
];
const setNotes = (shown) => data((LZ, values) => {
  LZ.data.notes = values.shown;
  LZ.data.checks.question = LZ.card.make({ text: 'Com estas?', changes: [{ kind: 'fix', from: 'estas', to: 'estàs', why: null }] });
}, { shown });
const noteList = (app, { shown = notes, ...rest } = {}) => ({ app: `notes-${app}`, board: 'NotesScreen', data: setNotes(shown), ...rest });
const note = (app, { shown = notes, query = 'note=pluja', ...rest } = {}) => ({ app: `note-${app}`, board: 'NoteScreen', data: setNotes(shown), query, ...rest });
const deleteNote = (nth) => async (page) => { await page.getByRole('button', { name: 'Delete note' }).nth(nth).click(); };
/** The test checks another text than the note's. */
const QUESTION = {
  shown: [{ ...pluja, text: 'Com estas?' }],
  ignore: [{ box: [48, 72, 252, 18], why: 'The test checks "Com estas?" beside a note that says something else, which no one can do; note-saved has the note.' }],
};

const SHADOW = "the menu's shadow: the app's pictures cut a window over the screen off at its edge";
const spinner = (top, height = 40) => ({ box: [160, top, 40, height], why: 'the spinner turns; it is caught at another moment' });

// ---- Phrasebook ----

const phrase = (day, phrase, more) => ({ id: `phrase${day}`, phrase, replaced: null, meaning: null, language: null, source: 'manual', app: null, check: null, at: NOON + (day - 1) * DAY, ...more });
const PHRASES = [
  phrase(5, 'estàs', { replaced: 'estas', meaning: 'The verb takes an accent.', language: 'ca', source: 'fix', check: 'check' }),
  phrase(4, 'me va bien', { replaced: 'está bien para mí', meaning: 'That works for me: how a plan is accepted', language: 'es', source: 'rewording', app: 'WhatsApp', check: 'check' }),
  phrase(3, 'a hunch'),
  phrase(2, 'ça marche', { replaced: 'ça va bien', language: 'fr', source: 'rewording' }),
  phrase(1, 'fins ara', { language: 'ca', meaning: 'See you soon' }),
];
const phrasebook = (app, { phrases = PHRASES, query = '', ...rest } = {}) => ({ app: `phrasebook-${app}`, board: 'PhrasebookScreen', query,
  data: data((LZ, values) => { LZ.data.phrases = values; LZ.store.set({ languages: ['ca', 'es'], language: null }); }, phrases), ...rest });
const DELETED = `LZ.notify(LZ.s('lab_phrasebook_deleted'), LZ.s('undo'), () => {})`;
// The app numbers and dates them after leaving out the one from WhatsApp.
const byHand = PHRASES.filter((it) => !it.app).map((it) => (it.phrase === 'estàs' ? { ...it, at: it.at - DAY } : it));
/** Writes [texts] into the fields of the page in turn. */
const write = (...texts) => async (page) => {
  const fields = page.locator('.add-phrase textarea');
  for (const [index, text] of texts.entries()) await fields.nth(index).fill(text);
  await page.evaluate(() => document.activeElement.blur());
};
const search = (text) => async (page) => { await page.fill('input[type=search]', text); await page.evaluate(() => document.activeElement.blur()); };
const add = (page) => page.click('text=Add phrase');

module.exports = [
  list('empty', { shown: [] }),
  list('empty-off', { shown: [], query: 'state=off' }),
  list('loading', { query: 'state=loading', ignore: [spinner(16)] }),
  list('load-failed', { query: 'state=failed', kept: 2 }),
  list('list', { kept: 12 }),
  list('list-off', { query: 'state=off' }),
  list('list-language', { language: 'es' }),
  list('list-language-empty', { language: 'fr', kept: 1 }),
  list('source-menu', { after: press('All sources'), ignore: [{ box: [147, 64, 3, 203], why: SHADOW }, { box: [16, 264, 134, 3], why: SHADOW }] }),
  list('source-app', { after: press('All sources', 'Gmail') }),
  list('source-chat', { after: press('All sources', 'Chat') }),
  list('source-empty', { after: async (page) => {
    await press('All sources', 'WhatsApp')(page);
    await page.evaluate(() => LZ.store.set({ language: 'es' }));
  } }),
  list('swipe', { query: 'state=swipe' }),
  list('more', { shown: more, query: 'state=more&page=10' }),
  list('more-loading', { shown: more, query: 'state=more-loading&page=10', ignore: [spinner(1087, 41)] }),
  list('more-failed', { shown: more, query: 'state=more-failed&page=10' }),
  list('deleted', { query: 'state=deleted', css: SNACKBAR }),
  list('delete-incomplete', { query: 'state=delete-incomplete', css: SNACKBAR }),
  list('delete-all-dialog', { shown: messages.slice(0, 3), kept: 3, after: press('Delete all'), css: DIALOG }),
  list('exporting', { shown: messages.slice(0, 3), kept: 3, query: 'state=exporting' }),

  noteList('empty', { shown: [] }),
  noteList('list'),
  noteList('deleted', { after: deleteNote(1) }),
  noteList('deleted-last', { shown: [pluja], after: deleteNote(0) }),
  noteList('delete-failed', { query: 'state=delete-failed' }),
  noteList('restore-failed', { shown: [notes[1], pluja, notes[2], notes[3]], query: 'state=restore-failed' }),
  noteList('read-failed', { query: 'state=read-failed' }),

  note('saved'),
  note('new', { query: 'state=new' }),
  note('long', { shown: [{ id: 'pluja', at: NOON, text: Array(12).fill("Una frase llarga que ocupa més d'una línia a la pantalla.").join('\n') }] }),
  note('sample', { shown: [], query: 'state=sample' }),
  note('nothing-to-check', { query: 'state=new', after: press('Check') }),
  note('needs-key', { query: 'note=pluja&state=no-key' }),
  note('open-failed', { query: 'state=open-failed' }),
  note('save-failed', { shown: [{ ...pluja, text: 'Hola, què tal?' }], query: 'note=pluja&state=save-failed' }),
  note('checking', { query: 'note=pluja&state=checking', ...QUESTION, ignore: [...QUESTION.ignore, { box: [36, 318, 288, 4], why: 'the bar moves' }] }),
  note('checked', { query: 'note=pluja&state=checked', ...QUESTION }),
  note('check-failed', { query: 'note=pluja&state=check-failed' }),

  check('loading', {}, { query: '&state=loading', ignore: [spinner(16)] }),
  check('missing', {}, { query: '&state=missing' }),
  check('failed', {}, { query: '&state=failed' }),
  check('accepted', { time: [80, 35], measured: true }),
  check('fix-open', {}, { after: change(2) }),
  check('rewording-open', {}, { after: change(1) }),
  check('meaning-open', { settled: [{ about: 'When', answer: 'Yesterday evening' }, { about: '', answer: 'We watched a film together.' }] },
    { after: press('Meaning') }),
  check('copied', { outcome: 'copied', ...decided('copied', 'ignored', 'copied') }),
  check('nothing-accepted', { outcome: 'none', ...decided('ignored', 'ignored', 'ignored') }),
  check('as-written', { ...bare('Bon dia a tothom', { language: 'ca', outcome: 'as_written' }), meaning: null, assumptions: [], landing: null }),
  check('abandoned', { outcome: 'abandoned' }),
  check('attempt-failed', { ...bare('Una frase', { app: null, language: null, failure: 'offline', outcome: 'failed' }), meaning: null, assumptions: [], landing: null }),
  check('unclear', { ...bare('asdf qwer', { language: null, status: 'unclear' }), meaning: null, assumptions: [], landing: null }),
  check('wrong-language', { ...bare('Bonjour tout le monde', { language: 'ca', found: 'fr', status: 'wrong_language' }), meaning: null, assumptions: [], landing: null }),
  check('chat', { origin: 'chat', app: null, chat: { id: 'c1', title: 'Weekend plans' }, time: [40, 35] }),
  check('chat-gone', { origin: 'chat', app: null, detected: true }),
  check('listed', damaged),
  check('listed-open', damaged, { after: press('Remove yo') }),
  check('delete-dialog', {}, { after: press('Delete this check'), css: DIALOG }),
  check('deleting', {}, { query: '&state=deleting' }),
  check('delete-failed', {}, { query: '&state=delete-failed' }),

  // The star of an explanation, before and after it is pressed.
  { app: 'phrasebook-save-buttons', board: 'CardExplanation', after: async (page) => {
    const star = page.locator('.star').first();
    const look = () => star.evaluate((it) => it.outerHTML);
    const plain = await look();
    await star.click();
    await page.waitForTimeout(200);
    await page.evaluate((stars) => {
      document.body.dataset.theme = LZ.theme({ props: {} });
      document.querySelector('#dc-root').innerHTML = `<div class="screen-column"><h2 class="section-header t-label-large"><span>Not saved, saved</span></h2><div class="section-card"><div style="display: flex">${stars}</div></div></div>`;
    }, plain + await look());
  } },
  phrasebook('empty', { phrases: [] }),
  phrasebook('list'),
  phrasebook('language', { query: 'language=ca' }),
  phrasebook('open', { after: (page) => page.click('text=me va bien') }),
  phrasebook('open-manual', { after: (page) => page.click('text=fins ara') }),
  phrasebook('search', { phrases: byHand, after: search('esta') }),
  phrasebook('search-none', { phrases: byHand, after: search('zzz') }),
  phrasebook('adding', { phrases: [], after: add }),
  phrasebook('adding-filled', { after: async (page) => { await add(page); await write('ens veiem', 'fins després', 'See you')(page); await page.click('[role=radio]:has-text("Spanish")'); } }),
  phrasebook('save-failed', { phrases: [], query: 'state=save-failed', after: write('ens veiem') }),
  phrasebook('delete-failed', { query: 'state=delete-failed' }),
  phrasebook('restore-failed', { phrases: PHRASES.filter((it) => it.phrase !== 'ça marche'), query: 'state=restore-failed',
    after: (page) => page.evaluate(DELETED) }),
  phrasebook('deleted', { after: (page) => page.evaluate(() => { LZ.phrases.remove('phrase2'); LZ.notify(LZ.s('lab_phrasebook_deleted'), LZ.s('undo'), () => {}); }) }),
  phrasebook('load-failed', { query: 'state=load-failed' }),
];
