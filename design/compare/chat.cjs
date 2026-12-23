'use strict';
// ChatShotsTest.kt and ChatScreenShotsTest.kt, with the conversations of ChatSamples.kt.

const AT = Date.UTC(2024, 2, 5, 10);
const DAY = 86_400_000;

const said = (id, text, translation, more) => ({ id, mine: false, at: AT, text, translation, ...more });
/** time: what the tests' clock says of a message with a check in History. */
const wrote = (id, raw, check, changes = [], text = raw, time = [80, 35]) => ({ id, mine: true, at: AT, raw, text, check, changes, time });
const fix = (from, to, why) => ({ kind: 'fix', from, to, why });
const reword = (from, to, why) => ({ kind: 'natural', from, to, why });

const opener = said('p1', 'Hola! Què tal el dia?', "Hi! How's your day going?");
const clean = wrote('w1', 'Molt bé, gràcies!', 'looks_good');
const reply = said('p2', "Me n'alegro. Què fem dissabte? Podríem anar a la platja si fa bo.", "I'm glad. What shall we do on Saturday? We could go to the beach if the weather's nice.");
const corrected = wrote('w2', 'Com estas?', 'corrected', [fix('estas', 'estàs', 'Accent marks the verb.')], 'Com estàs?');
const lastReply = said('p3', 'Molt bé! Et passo a buscar a les deu?', 'Very well! Shall I pick you up at ten?');
const messages = [opener, clean, reply, corrected];

const MANY = 'ahir anarem a el cine amb la meva amiga i despres vam menjar un pizza molt bo  a casa seva';
const manyChanges = Object.entries({ ahir: 'Ahir', anarem: 'vam anar', 'a el': 'al', cine: 'cinema', 'la meva amiga': 'una amiga', despres: 'després', un: 'una', bo: 'bona', '  ': ' ', seva: 'seva.' })
  .map(([from, to]) => ({ ...(from === 'la meva amiga' ? reword : fix)(from, to, `Why ${from}`), start: MANY.indexOf(from) }));
const many = { ...wrote('w5', MANY, 'corrected', manyChanges, 'Ahir vam anar al cinema amb una amiga i després vam menjar una pizza molt bona a casa seva.', null), session: 's5' };
/** Its writing is an estimate, and its review wasn't timed. */
const MANY_TIME = "LZ.data.saved.push({ id: 's5', time: [80, null], measured: false });";
const overlapping = wrote('w6', 'yo estas bien', 'corrected', [reword('yo estas', 'estoy', 'Why estoy'), { ...fix('estas', 'estás', 'Why estás'), start: 3 }], 'estoy bien', null);
const reworded = wrote('w7', 'Vull anar al cine', 'corrected', [reword('cine', 'cinema')], 'Vull anar al cinema', null);

const conversation = (id, title, language, days, last, more) =>
  ({ id, title, language, persona: null, createdAt: AT - days * DAY, next: [], messages: last ? [{ id: `${id}1`, mine: false, text: last, at: AT - days * DAY }] : [], ...more });
const list = [
  conversation('a', 'Plans for Saturday', 'ca', 0, 'Vens dissabte?'),
  conversation('b', 'My landlord', 'es', 1, null, { persona: 'Jordi, my landlord, formal', messages: [{ id: 'b1', mine: true, text: 'Le llamo mañana sobre el contrato.', at: AT - DAY, changes: [] }] }),
  conversation('c', '', 'fr', 2),
  conversation('d', "My kid's teacher, about the school trip in May", 'de', 30, 'Die Kinder brauchen eine Regenjacke und feste Schuhe für den Ausflug.', { persona: "My kid's teacher, about the school trip in May" }),
  conversation('e', '週末の予定', 'ja', 90, '土曜日は空いていますか。'),
];

/** [conversations] in place of the samples; more: what else to run. */
const having = (conversations, more = '') => `(LZ) => {
  LZ.data.conversations = ${JSON.stringify(conversations)};
  LZ.chat.open = {};
  LZ.chat.all = () => LZ.store.get('conversations', LZ.data.conversations);
  ${more}
}`;
const inList = (app, more, setup, conversations = list) => ({ app, board: 'ChatListScreen', data: having(conversations, setup), ...more });

/** One conversation, the one the board shows, left as [open] says. */
const thread = (app, said, open = {}, { setup = '', ...more } = {}) => ({
  app: `chat-thread${app}`, board: 'ChatThreadScreen', bars: true, css: '.app-tabs { display: none !important; }',
  data: having([{ ...conversation('platja', 'Plans for Saturday', 'ca', 0), messages: said, ...more.conversation }], `LZ.chat.open = ${JSON.stringify({ id: 'platja', ...open })}; ${setup}`), ...more,
});

const firstThree = messages.slice(0, 3);
/** What the tests' checker says of QUESTION: one fix, without a reason. */
const QUESTION = 'Com estas?';
const checked = (check = { changes: [fix('estas', 'estàs')] }) => `LZ.data.checks.question = LZ.card.make(${JSON.stringify({ id: 'question', text: QUESTION, ...check })});`;
const reviewing = (app, state, { check, ...more } = {}) => thread(app, firstThree, { review: { text: QUESTION, state } }, { setup: checked(check), ...more });

const press = (...names) => async (page) => {
  for (const name of names) {
    await page.getByRole('button', { name, exact: true }).or(page.getByRole('menuitem', { name, exact: true })).last().click();
    await page.waitForTimeout(400);
  }
};
const bubble = (page, text) => page.locator('.bubble', { hasText: text });
/** A finger held on a bubble's edge. */
const hold = (text) => (page) => bubble(page, text).click({ button: 'right', position: { x: 4, y: 12 } });
const steps = (...all) => async (page) => { for (const step of all) { await step(page); await page.waitForTimeout(400); } };

/** Messages alone, from the top. */
const ALONE = '.composer, .chat-failure, .typing-bubble { display: none !important; } .chat-messages { flex-direction: column !important; }';
const loose = (app, said, open, { css = '', ...more } = {}) => thread('', said, open, { app: `chat-${app}`, bars: false, css: ALONE + css, ...more });
const setHint = 'LZ.store.set({ translateHintSeen: false });';

/** Loose, a change has no lesson; chat-thread-corrections shows it with one. */
const NO_LESSON = '.col.fill:has(> .card__edge) { display: none !important; }';
/** A dialog is as wide as the screen in the app's pictures; see .scrim in kit.css. */
const DIALOG = '.scrim:not(.scrim--sheet) { padding: 0 !important; } .dialog { max-width: none !important; }';
/** A sheet of parts, each copied from the screen once it's as [set] says: [set, selector]. */
const parts = (list, gap = 0) => async (page) => {
  await page.evaluate(() => { window.parts = []; });
  for (const [set, selector] of list) {
    await page.evaluate(set);
    // The parts of a part come one after another.
    await page.waitForTimeout(300);
    await page.evaluate((from) => {
      const node = document.querySelector(from);
      const copy = node.cloneNode(true);
      copy.querySelectorAll('textarea').forEach((field, index) => { field.textContent = node.querySelectorAll('textarea')[index].value; });
      window.parts.push(copy);
    }, selector);
  }
  await page.evaluate((space) => {
    const phone = document.querySelector('.phone');
    phone.style.gap = `${space}px`;
    phone.replaceChildren(...window.parts);
  }, gap);
};
const put = (values) => `LZ.chat.put(${JSON.stringify({ failure: null, problem: null, replying: false, review: null, draft: '', ...values })})`;
const setChat = (values) => `LZ.chat.update('platja', ${JSON.stringify(values)})`;

const BAR = (y, x = 0, width = 360) => ({ box: [x, y, width, 4], why: 'the progress bar, caught at another moment' });
const shadow = (x, y, width) => [{ box: [x, y, width, 4], why: "the menu's shadow: the app's pictures cut a window over the screen off at its edge" }];
const JAPANESE = "Japanese is in the device's own font";
const ARABIC = "Arabic is in the device's own font, whose lines are 3 dp higher here";

const IGNORED_LIST = [{ box: [24, 330, 165, 45], why: JAPANESE }, { box: [196, 330, 21, 21], why: 'the date after it is a pixel wider on Android' }];
const listed = (app, more) => inList(app, { ignore: IGNORED_LIST, ...more });
const MORE = 'Rename or delete Plans for Saturday';
const SCHOOL = "My kid's teacher, about the school trip in May";
const tab = (app, more) => inList(app, more, '', [{ ...conversation('platja', 'Plans for Saturday', 'ca', 0), messages }]);

/** Edits a message while something typed isn't sent. */
const overADraft = steps((page) => page.locator('textarea').fill('Em sembla molt bé, quedem a les cinc'), hold(corrected.text), press('Edit message'));

module.exports = [
  listed('chat-list'),
  inList('chat-list-one-language', {}, "LZ.store.set({ language: 'ca' });", list.slice(0, 1)),
  inList('chat-list-empty', {}, '', []),
  inList('chat-list-empty-language', {}, "LZ.store.set({ language: 'ca' });", []),
  inList('chat-list-no-key', {}, 'LZ.settings.set({ hasKey: false });', list.slice(0, 2)),
  listed('chat-list-menu', { after: press(MORE), ignore: [...IGNORED_LIST, ...shadow(236, 177, 112)] }),
  listed('chat-list-rename', { after: press(MORE, 'Rename'), css: DIALOG }),
  listed('chat-list-delete', { after: press(MORE, 'Delete'), css: DIALOG }),
  inList('chat-new', { after: press('New conversation'), ignore: IGNORED_LIST }, 'LZ.memory.set({ facts: [] });'),
  inList('chat-new-people', { after: press('New conversation', 'Jordi, my landlord'), ignore: IGNORED_LIST }, `LZ.store.set({ language: 'ca' });
    LZ.memory.set({ facts: ${JSON.stringify(['Jordi, my landlord', 'Marta', "My kid's teacher", 'The neighbours upstairs'].map((text) => ({ id: text, text, category: 'people', sources: [] })))} });`,
  list.map((it) => ({ ...it, language: 'ca' }))),
  tab('chat-tab'),
  tab('chat-tab-not-loaded', { query: 'state=not-loaded' }),
  tab('chat-tab-not-deleted', { query: 'state=not-deleted' }),

  loose('messages', [opener, clean, reply, corrected, wrote('w3', 'Doncs vale', 'as_written'), reworded, wrote('w4', 'Fins ara', null), many, said('p4', 'Sí!', opener.translation)], {}, { setup: setHint }),
  loose('translations', [reply, ...[2, 3, 4, 5].map((id) => ({ ...reply, id, translation: null }))], {}, { setup: `
    LZ.chat.flipped = new Set(['p2', 2, 3, 4, 5]);
    LZ.chat.fetched = { 2: { translation: 'Is that all right?', notes: ['Et va bé: a light way to propose something.', 'Oi que sí: seeks a yes.'] }, 3: { loading: true }, 4: { failed: 'offline' }, 5: { failed: 'rate_limited' } };` }),
  loose('corrections', [corrected, many, overlapping, reworded], {}, { setup: MANY_TIME, after: parts([corrected, many, overlapping, reworded].map(({ id }) => [put({ opened: id }), `[data-message="${id}"]`])), css: '.phone { padding: 12px 16px; }' }),
  loose('corrections-reason', [corrected], {}, { css: NO_LESSON, after: steps((page) => bubble(page, corrected.text).click(), (page) => page.getByText('estas').click()) }),
  loose('corrections-many-reason', [many], { opened: 'w5' }, { css: '.message { padding: 0 !important; } .bubble { display: none !important; }' + NO_LESSON, after: (page) => page.getByText('la meva amiga').click() }),
  loose('menu-mine', [opener, clean], {}, { after: hold(clean.text), ignore: shadow(83, 312, 262) }),
  loose('menu-mid-turn', [opener, clean], { replying: true }, { after: hold(clean.text), ignore: shadow(83, 312, 262) }),
  loose('menu-theirs', [opener, clean], {}, { after: hold(opener.text), ignore: shadow(16, 123, 119) }),
  loose('menu-translated', [opener, clean], {}, { after: steps((page) => bubble(page, opener.text).click(), hold(opener.translation)), ignore: shadow(16, 171, 130) }),
  loose('edit-confirm', [opener, clean, { ...clean, id: 'w8' }, { ...clean, id: 'w9' }], {}, { css: `[data-message="w8"], [data-message="w9"] { display: none !important; } ${DIALOG}`,
    after: steps((page) => page.locator('.bubble--mine').first().click({ button: 'right', position: { x: 4, y: 12 } }), press('Edit message')) }),
  loose('reply-missing', messages, {}, { css: '.typing-bubble, .chat-failure { display: flex !important; } .typing-bubble { display: block !important; } .phone { padding: 12px 16px; }', after: parts([
    [put({ replying: true }), '.message:has(.typing-bubble)'],
    ...[null, { reason: 'offline' }, { reason: 'no_key' }, { reason: 'too_long' }, { reason: 'bad_key', message: 'invalid_key' }].map((failure) => [put({ failure }), '.chat-failure']),
    [put({ problem: 'message', review: { text: 'x' } }), '.review-panel .chat-failure'],
    [put({ problem: 'reply' }), '.chat-failure'],
    // The list's own two are the same block with other words; chat-tab-not-deleted shows one there.
    ...['create', 'rename', 'delete', 'load', 'edit'].map((problem) => [`${put({ problem: 'create' })}; document.querySelector('.chat-failure p').textContent = LZ.s('lab_chat_${problem}_failed');`, '.chat-failure']),
  ]) }),
  loose('bars', [opener], {}, { bars: true, setup: 'LZ.settings.set({ hasKey: false });', css: '.back-to-draft { align-self: flex-start; } .app-tabs { display: none !important; }', after: parts([
    [setChat({ title: 'Plans for Saturday' }), '.app-bar'],
    [setChat({ title: '' }), '.app-bar'],
    [setChat({ title: 'The contract', persona: 'Jordi, my landlord, formal' }), '.app-bar'],
    [setChat({ title: SCHOOL, persona: `${SCHOOL} and what to bring` }), '.app-bar'],
    ['', '.no-key-strip'],
    [put({ review: { text: QUESTION, state: 'loading' } }), '.back-to-draft'],
  ], 16) }),
  loose('composer', [opener], {}, { css: '.composer { display: flex !important; } .composer:nth-child(5) label, .composer:last-child label { height: 51px; }', ignore: [{ box: [26, 230, 134, 20], why: JAPANESE }, { box: [208, 300, 82, 24], why: ARABIC }, { box: [26, 750, 126, 24], why: ARABIC }], after: parts([
    ...['en', 'ca', 'es', 'ja', 'ar'].map((language) => [setChat({ language }), '.composer']),
    ...['Em sembla bé', 'Primera línia\nsegona línia\ntercera línia', Array.from({ length: 14 }, (_, index) => `Línia ${index + 1}`).join('\n'), 'مرحبا، كيف حالك؟'].map((draft) => [put({ draft }), '.composer']),
  ], 8) }),
  loose('composer-typed', [opener], {}, { css: '.composer { display: flex !important; } .chat-messages { display: none !important; }', after: (page) => page.locator('textarea').fill('Em sembla bé') }),

  thread('', [...messages, lastReply]),
  thread('-no-reply', messages),
  thread('-long', [0, 1, 2, 3, 4, 5].flatMap((turn) => messages.map((it) => ({ ...it, id: it.id + turn }))), {}, { conversation: { title: 'The contract', persona: 'Jordi, my landlord, formal' } }),
  thread('-hint', [opener], {}, { setup: 'LZ.store.set({ translateHintSeen: false });' }),
  thread('-starting', [], { replying: true }),
  thread('-started', [said('p1', 'Genial, quedem a les cinc.', "Great, let's meet at five.")]),
  thread('-flipped', messages, {}, { after: (page) => bubble(page, opener.text).click() }),
  thread('-corrections', messages, {}, { after: steps((page) => bubble(page, corrected.text).click(), (page) => page.getByText('estas').click()) }),
  thread('-no-key', firstThree, {}, { setup: 'LZ.settings.set({ hasKey: false });' }),
  thread('-waiting', messages, { replying: true }),
  thread('-reply-failed', messages, { failure: { reason: 'timeout' } }),
  thread('-reply-not-saved', messages, { problem: 'reply' }),
  thread('-editing', messages, {}, { after: steps(hold(corrected.text), press('Edit message')) }),
  thread('-editing-kept', messages, {}, { after: overADraft }),
  thread('-editing-cleared', messages, {}, { after: steps(overADraft, (page) => page.locator('textarea').fill('')) }),
  thread('-edit-confirm', messages, {}, { after: steps(hold(clean.text), press('Edit message')), css: `.app-tabs { display: none !important; } ${DIALOG}` }),
  thread('-edit-failed', messages, { problem: 'edit' }),
  thread('-draft', messages, {}, { after: (page) => page.locator('textarea').fill('Em sembla molt bé, quedem a les cinc') }),
  reviewing('-checking', 'loading', { ignore: [BAR(772, 33, 294)] }),
  reviewing('-review', 'done'),
  reviewing('-review-accepted', 'done', { after: press('Accept') }),
  reviewing('-review-failed', 'offline'),
  thread('-review-typing', firstThree, { review: { text: QUESTION, state: 'done', typeToAccept: true } }, { setup: checked(),
    css: '.app-tabs { display: none !important; } .phone { padding-bottom: 280px; }', after: (page) => page.locator('.explanation__typing textarea').fill('est') }),
  reviewing('-review-unclear', 'done', { check: { kind: 'unclear' } }),
  thread('-sent', firstThree, {}, { setup: checked(), conversation: { next: [['Genial, quedem a les cinc.', "Great, let's meet at five."]] }, after: async (page) => {
    await page.locator('textarea').fill(QUESTION);
    await press('Check and send message')(page);
    await page.getByRole('button', { name: 'Accept', exact: true }).waitFor();
    await press('Accept', 'Send')(page);
    await page.waitForTimeout(1800);
  } }),
  thread('-saving', firstThree, { busy: 'message' }, { ignore: [BAR(790, 12, 336)] }),
  thread('-not-saved', firstThree, { problem: 'message', review: { text: QUESTION }, outcome: {} }),
  thread('-making', [], { busy: 'create' }, { conversation: { title: "My kid's teacher", persona: "My kid's teacher" }, ignore: [BAR(64)] }),
  thread('-not-made', [], { problem: 'create' }, { conversation: { title: "My kid's teacher", persona: "My kid's teacher" } }),
  thread('-not-loaded', messages, { problem: 'load' }),
];
