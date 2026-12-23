'use strict';
// SettingsShotsTest.kt, LibraryShotsTest.kt and HomeShotsTest.kt.

/** What the app starts with: no key, no rules, no notes, every choice as Settings has it. */
const FIRST = `LZ.settings.set({ hasKey: false, keys: {}, menu: ['auto'], profiles: {} });
  LZ.store.set({ appVoice: {}, memory: { enabled: true, facts: [] } });
  LZ.settings.services.gemini.models = ['gemini-3.5-flash', 'gemini-3.5-pro'];`;
const KEY = `LZ.settings.set({ hasKey: true, keys: { gemini: 'a1b2' }, models: { gemini: 'loaded' } });`;
const start = (more = '') => `(LZ) => { ${FIRST} ${more} }`;

/** Draws the first card of the page once for each of [states], one under another. */
const cards = (states) => async (page) => {
  const drawn = [];
  for (const state of states) {
    await page.evaluate(`LZ.settings.set(${JSON.stringify(state)})`);
    await page.waitForTimeout(50);
    drawn.push(await page.evaluate(() => {
      const card = document.querySelector('.section-card').cloneNode(true);
      for (const input of card.querySelectorAll('input')) input.setAttribute('value', document.querySelector('.key-entry__input').value);
      return card.outerHTML;
    }));
  }
  await page.evaluate((all) => { document.querySelector('.screen-column').innerHTML = all.map((card) => `${card}<div style="height:16px;flex:none"></div>`).join(''); }, drawn);
};

/** A part on the app's ground, in each of [states], laid out as [css] says. A state is tweaks of the part, or { store }. */
const part = (states, css) => async (page) => {
  const drawn = [];
  await page.setViewportSize({ width: 360, height: page.viewportSize().height });
  for (const { store, ...props } of states) {
    await page.evaluate(([values, tweaks]) => {
      document.body.className = 'phone';
      document.body.dataset.theme = LZ.theme({ props: {} });
      if (values) LZ.store.set(values);
      __dcSetProps(__dcRootName(), tweaks);
    }, [store, props]);
    await page.waitForTimeout(50);
    drawn.push(await page.evaluate(() => document.querySelector('#dc-root').innerHTML));
  }
  if (states.length > 1) await page.evaluate((all) => { document.querySelector('#dc-root').innerHTML = all.join(''); }, drawn);
  await page.addStyleTag({ content: `#dc-root, #dc-root > * { display: contents } body.phone { ${css} }` });
};

const NO_KEY = { hasKey: false, keys: {}, keyProblem: null, drafts: {}, service: 'gemini' };
const choice = (page, app = page, more = '', query = '') => ({
  app: `settings-page-${app}`, board: 'SettingsChoiceScreen', query: `page=${page}${query}`, data: start(`LZ.settings.set({ menu: ['auto', 'ca'] }); ${more}`),
});

/** The picture has a menu's own window, cut at its edge, so its shadow isn't in it. */
const MENU = '.menu { box-shadow: none !important; }';

/** Names in letters Roboto doesn't have are drawn in the computer's own fonts. Android also gives Arabic’s and Bengali’s a taller line. */
const languages = (app, mine, written = [], search, others = []) => ({
  app, board: 'LanguagesScreen', data: `(LZ) => LZ.store.set({ languages: ${JSON.stringify(mine)}, varieties: { es: 'Mexican' }, saved: ${JSON.stringify(written.map((language) => ({ language })))} })`,
  ignore: others.map((box) => ({ box, why: 'a name in letters Roboto has not' })), after: search && (async (page) => { await page.fill('input', search); await page.locator('input').blur(); }),
});

/** A dialog is as wide as its text in the app's pictures; see .scrim in kit.css. */
const DIALOG = '.scrim { padding: 0 !important; } .dialog { width: fit-content !important; min-width: 280px; max-width: none !important; }';

/** Per-app voice with [rules], and what History and the phone have. */
const RULE = `{ language: 'ca', register: 'casual', judgments: 'fix' }`;
const RULES = `'com.whatsapp': ${RULE}, 'com.google.android.gm': { register: 'formal' }`;
const voice = (app, rules, recent = ['com.example.notes', 'com.unknown'], messaging = ['org.telegram.messenger'], query) => ({
  app, board: query ? 'AppVoiceRuleScreen' : 'AppVoiceListScreen', query,
  data: `(LZ) => { Object.assign(LZ.appVoice, { recent: ${JSON.stringify(recent)}, messaging: ${JSON.stringify(messaging)} });
    LZ.appVoice.names['com.example.notes'] = 'Notepad'; LZ.store.set({ appVoice: { ${rules} } }); LZ.appVoice.arrange(); }`,
});

const MARCH_3 = 1709467200000;
const DAY = 86400000;
const fact = (id, text, category, sources = [], later = 0, edited = false) => ({
  id, text, category, sources, createdAt: MARCH_3 + later, updatedAt: edited ? MARCH_3 + DAY : MARCH_3 + later, byWriter: edited || !sources.length,
});
const FACTS = [
  fact('typed', 'Moved to Barcelona for work last year', 'about'),
  fact('edited', 'Has a dog called Trufa', 'about', [], 1, true),
  fact('chat', 'Writes to Marta, a neighbour, about the building', 'people', ['chat:1']),
  fact('chat-edited', 'The landlord is Mr. Puig', 'people', ['chat:1'], 1, true),
  fact('chats', 'Taking the B2 Catalan exam in June', 'goals', ['chat:1', 'chat:2']),
  fact('chats-edited', 'Wants to sound less formal', 'goals', ['chat:1', 'chat:2'], 1, true),
  fact('chat-2', 'Prefers short sentences', 'preferences', ['chat:2']),
  fact('chat-2-edited', 'Signs with first name only', 'preferences', ['chat:2'], 1, true),
];
const memory = (app, facts = FACTS, { more = '', ...rest } = {}) => ({
  app, board: 'MemoryScreen', ...rest,
  data: `(LZ) => { LZ.memory.chats = { 'chat:1': ${MARCH_3}, 'chat:2': ${MARCH_3 + DAY} }; LZ.memory.set({ facts: ${JSON.stringify(facts)} }); ${more} }`,
});
const open = (page) => page.click('text=Has a dog');
const add = (page) => page.click('text=Add note');
const write = async (page) => { await page.fill('textarea', 'Learning to cook'); await page.locator('textarea').blur(); };
const remove = async (page) => { await page.click('text=Moved to Barcelona'); await page.click('.fact__row button:text-is("Delete")'); };

/** The tabs, which a snackbar stands over, aren't in these pictures. */
const SNACKBAR = '.snackbar { bottom: 12px !important; }';

module.exports = [
  { app: 'settings-first-run', board: 'SettingsScreen', data: start() },
  { app: 'settings-set-up', board: 'SettingsScreen', data: start(`${KEY}
    LZ.settings.set({ typeToAccept: true, menu: ['auto', 'ca', 'es'] });
    LZ.store.set({ appVoice: { 'com.whatsapp': { register: 'casual' }, 'com.google.android.gm': { register: 'formal' } } });
    LZ.memory.set({ facts: LZ.memory.facts.slice(0, 2) });`) },
  { app: 'settings-things-off', board: 'SettingsScreen', data: start(`
    LZ.settings.set({ historyEnabled: false, typeToAccept: true, vibrate: false, sound: true }); LZ.memory.set({ enabled: false });`) },
  { app: 'settings-key', board: 'SettingsScreen', data: start(), after: cards([NO_KEY, { ...NO_KEY, service: 'openai' },
    { ...NO_KEY, keyProblem: 'failed', drafts: { gemini: 'a-draft-key' } }, { ...NO_KEY, keyProblem: 'unreadable' }]) },
  { app: 'settings-connection', board: 'SettingsScreen', data: start(`${KEY} LZ.settings.set({ model: 'gemini-3.5-flash' });`),
    after: cards([null, 'testing', { seconds: 1.34 }, { failed: 'failure_offline' },
      { failed: 'failure_bad_key', message: 'message_invalid_key', detail: 'API key not valid. Please pass a valid API key.' }].map((test) => ({ test }))) },
  { app: 'settings-delete-key', board: 'SettingsScreen', data: start(KEY), css: DIALOG, after: (page) => page.getByRole('button', { name: 'Delete key' }).click() },
  { app: 'settings-notices', board: 'NoticesScreen' },
  ...['service', 'menu', 'suggest', 'writing', 'register', 'punctuation', 'position', 'start'].map((page) => choice(page)),
  choice('model', 'model-no-key', '', '&models=no key'),
  choice('model', 'model-loading', '', '&models=loading'),
  choice('model', 'model-failed', '', '&models=failed'),
  choice('model', 'model-loaded', `LZ.settings.set({ model: 'gemini-3.5-flash' });`),

  { app: 'home-accessibility-setup', board: 'AccessibilitySetupScreen' },
  { app: 'home-tabs', board: 'AppTabs', bars: true, after: part(['lab_chat', 'notes', 'progress', 'history'].map((tab) => ({ tab })), 'gap: 16px') },
  { app: 'home-top-bars', board: 'AppBar', bars: true, after: part([
    { store: { language: 'ca' } }, { title: 'Settings' }, { title: 'Note', selector: true }, { title: 'Weekend plans', subtitle: 'Spanish, with Marta' },
    { title: 'A title much too long to fit on one line of a phone', subtitle: 'And a subtitle that is every bit as long as the title is', selector: true },
  ].map((bar) => ({ root: !bar.title, ...bar })), 'gap: 8px') },
  { app: 'language-switch', board: 'LanguageSwitch', after: part([null, 'ca', 'es', 'fr', 'cr', 'sr'].map((language) => ({ store: { language } })), 'flex-direction: row; padding: 16px') },
  ...[['language-switch-menu', null], ['language-switch-menu-chosen', 'es']].map(([app, language]) => ({
    app, board: 'LanguageSwitch', css: MENU, after: async (page) => {
      await part([{ store: { language, languages: ['ca', 'es', 'fr'] } }], 'flex-direction: row; align-items: flex-start; padding-left: 200px')(page);
      await page.click('.dropdown__closed');
    },
  })),
  languages('languages', ['ca', 'es', 'fr'], ['es', 'de', 'pt'], null, [[141, 976, 41, 16], [80, 1016, 90, 44], [150, 1171, 65, 19], [80, 1233, 126, 20]]),
  languages('languages-one', ['ca'], [], null, [[141, 641, 41, 16], [80, 681, 90, 44]]),
  languages('languages-search', ['ca', 'es'], [], 'an', [[150, 494, 65, 19], [80, 753, 90, 19]]),
  languages('languages-search-none', ['ca', 'es'], [], 'qqq'),

  voice('app-voice-empty', '', [], []),
  voice('app-voice-list', RULES),
  { ...voice('app-voice-reset-dialog', RULES), css: DIALOG, after: (page) => page.click('.settings-reset') },
  voice('app-voice-page', '', ['com.whatsapp'], [], 'app=com.whatsapp'),
  voice('app-voice-page-rule', `'com.whatsapp': ${RULE}`, [], [], 'app=com.whatsapp'),
  { ...voice('app-voice-page-reset', `'com.whatsapp': ${RULE}`, [], [], 'app=com.whatsapp'), css: SNACKBAR, after: async (page) => {
    await page.getByRole('button', { name: 'Reset rule' }).click();
    await page.evaluate(() => document.querySelectorAll('.phone *').forEach((it) => { it.scrollTop = 0; }));
  } },

  memory('memory-empty', []),
  memory('memory-off', FACTS.slice(0, 3), { more: 'LZ.memory.set({ enabled: false });' }),
  memory('memory-list'),
  memory('memory-open', FACTS.slice(0, 3), { after: open }),
  memory('memory-editing', FACTS.slice(0, 3), { after: async (page) => { await open(page); await page.click('button:text-is("Edit")'); } }),
  memory('memory-adding', [], { after: add }),
  memory('memory-adding-filled', FACTS.slice(0, 3), { after: async (page) => { await add(page); await write(page); await page.click('[role=radio]:has-text("Preferences")'); } }),
  memory('memory-editor-failed', [], { query: 'state=note not saved', after: write }),
  memory('memory-save-failed', FACTS.slice(0, 3), { query: 'state=not saved' }),
  memory('memory-restore-failed', FACTS.slice(1, 3), { query: 'state=not restored', after: (page) => page.evaluate(() => LZ.notify(LZ.s('lab_memory_deleted'), LZ.s('undo'))) }),
  memory('memory-deleted', FACTS.slice(0, 3), { after: remove }),
  memory('memory-forget-dialog', FACTS.slice(0, 3), { css: DIALOG, after: (page) => page.click('text=Forget everything') }),
  { app: 'memory-load-failed', board: 'MemoryScreen', query: 'state=load failed' },
  { app: 'settings-history-data-none', skip: 'the app never shows this: History leaves the card out while nothing is saved, and history-* has the card' },
];
