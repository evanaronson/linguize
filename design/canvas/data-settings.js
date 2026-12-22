// What Settings and the pages under it keep in LZ.store, with the writer's own choices as the starting values.
// Every screen may read these; Settings and its pages are what change them.
//
//   'settings'   service 'gemini' | 'openai'
//                hasKey          a key is saved for the chosen service (true)
//                historyEnabled  Save applied changes in History (true)
//                model           null is the recommended one
//                suggest         'both' | 'fix' | 'naturalize'
//                typeToAccept (false), vibrate (true), sound (false)
//                writing         the language whose profile Register and Punctuation show
//                profiles        { ca: { register, punctuation }, … }
//                menu            what the selection menu shows: 'auto', 'ca', 'es'
//                position        'bottom' | 'middle' | 'top'
//                start           'chat' | 'notes' | 'progress' | 'history' (kept, without effect)
//   'languages'  the writer's languages in the selector's order; LanguageSwitch reads it too
//   'appVoice'   { 'com.whatsapp': { language, register, judgments }, … }, null or absent as Settings says
//   'memory'     { enabled, facts: [{ id, text, category, sources, createdAt, updatedAt, byWriter }] }
//
//   LZ.settings.get()              all of 'settings', with what is missing filled in
//   LZ.settings.set({ model })     changes some of it
(() => {
  const LZ = (window.LZ ??= {});

  const defaults = {
    service: 'gemini', hasKey: true, historyEnabled: true, model: null, suggest: 'both',
    typeToAccept: false, vibrate: true, sound: false,
    writing: 'ca', profiles: { ca: { register: 'everyday', punctuation: 'moderate' }, es: { register: 'casual', punctuation: 'casual' } },
    menu: ['auto', 'ca'], position: 'bottom', start: 'chat',
    /** The model last chosen for each service. */
    chosen: {},
    /** The last four characters of each service's saved key. */
    keys: { gemini: '1234' },
    /** 'unreadable' or 'failed' while the key field says so. */
    keyProblem: null,
    /** null, 'testing', { seconds } or { failed, message, detail }: the reason, the app's words and the service's own. */
    test: null,
    /** Each service's models, once asked for: 'loading', 'loaded' or 'failed'. */
    models: {},
    /** What the phone's own settings say about the accessibility button. */
    accessibility: { on: false, shortcut: false, restrictedAllowed: false },
    /** What is typed in the key field, by service; gone once saved. */
    drafts: {},
  };

  const get = () => ({ ...defaults, ...LZ.store.get('settings', {}) });
  const set = (values) => LZ.store.set({ settings: { ...get(), ...values } });

  LZ.settings = {
    defaults, get, set,
    /** MenuEntry in data/SelectionMenu.kt. */
    menuEntries: [{ id: 'auto', label: 'menu_auto' }, { id: 'ca', label: 'menu_catalan', language: 'ca' }, { id: 'es', label: 'menu_castilian', language: 'es' }],
    /** StartTab in data/chat/StartTab.kt. */
    startTabs: [{ id: 'chat', label: 'lab_chat_title' }, { id: 'notes', label: 'lab_consistency_notes' },
      { id: 'progress', label: 'lab_home_ia_progress' }, { id: 'history', label: 'history' }],
    services: {
      gemini: { name: 'provider_gemini', description: 'provider_gemini_description', recommended: 'gemini-3.5-flash-lite',
        keyUrl: 'https://aistudio.google.com/apikey', models: ['gemini-3.5-flash', 'gemini-3-pro', 'gemini-2.5-flash', 'gemini-2.5-flash-lite', 'gemini-2.5-pro'] },
      openai: { name: 'provider_openai', description: 'provider_openai_description', recommended: 'gpt-6.1-sol',
        keyUrl: 'https://platform.openai.com/api-keys', models: ['gpt-6-astra', 'gpt-6-luna', 'gpt-5.2'] },
    },
    /** The profile Register and Punctuation show, and its language. */
    profile() {
      const { writing, profiles } = get();
      const mine = LZ.languagesOf();
      const language = mine.includes(writing) ? writing : mine[0];
      return { language, register: 'everyday', punctuation: 'moderate', ...profiles[language] };
    },
    setProfile(values) {
      const { language, ...profile } = LZ.settings.profile();
      set({ profiles: { ...get().profiles, [language]: { ...profile, ...values } } });
    },
    chooseService(service) {
      if (service === get().service) return;
      clearTimeout(LZ.settings.testing);
      set({ service, model: get().chosen[service] ?? null, hasKey: service in get().keys, keyProblem: null, test: null });
      LZ.settings.loadModels();
    },
    /** Saves what is typed; a saved key is tested straight away. */
    saveKey() {
      const { service, keys, drafts } = get();
      const typed = drafts[service].trim();
      set({ keys: { ...keys, [service]: typed.slice(-4) }, drafts: { ...drafts, [service]: '' }, hasKey: true, keyProblem: null });
      LZ.settings.loadModels();
      LZ.settings.testModel();
    },
    removeKey() {
      const { [get().service]: _, ...keys } = get().keys;
      clearTimeout(LZ.settings.testing);
      set({ keys, hasKey: false, keyProblem: null, test: null });
    },
    chooseModel(model) {
      set({ model, chosen: { ...get().chosen, [get().service]: model } });
      if (get().hasKey) LZ.settings.testModel();
    },
    /** A short check with the chosen model: a small one answers sooner. */
    testModel() {
      const { model, service } = get();
      const seconds = (model ?? 'lite').includes('lite') || service === 'openai' ? 1.2 : 1.9;
      clearTimeout(LZ.settings.testing);
      set({ test: 'testing' });
      LZ.settings.testing = setTimeout(() => set({ test: { seconds } }), seconds * 1000);
    },
    /** Settings asks for the list once; Refresh asks again. */
    showModels() { if (!get().models[get().service]) LZ.settings.loadModels(); },
    loadModels() {
      const { service, hasKey } = get();
      if (!hasKey) return;
      set({ models: { ...get().models, [service]: 'loading' } });
      clearTimeout(LZ.settings.loading);
      LZ.settings.loading = setTimeout(() => set({ models: { ...get().models, [service]: 'loaded' } }), 900);
    },
  };

  /** The writer's languages, by code, in the selector's order. */
  LZ.languagesOf = () => LZ.store.get('languages', LZ.data?.languages ?? ['ca', 'es']);

  LZ.appVoice = {
    /** Apps the page can list: those in recent checks, newest first, then messaging apps on the phone. */
    recent: ['com.whatsapp', 'com.google.android.gm', 'org.telegram.messenger'],
    messaging: ['com.google.android.apps.messaging', 'com.Slack', 'com.linkedin.android'],
    names: {
      'com.whatsapp': 'WhatsApp', 'com.google.android.gm': 'Gmail', 'org.telegram.messenger': 'Telegram',
      'com.google.android.apps.messaging': 'Messages', 'com.Slack': 'Slack', 'com.linkedin.android': 'LinkedIn',
    },
    rules: () => LZ.store.get('appVoice', {}),
    rule: (app) => LZ.appVoice.rules()[app] ?? null,
    name: (app) => LZ.appVoice.names[app] ?? app,
    /** A rule that changes nothing is no rule. The page keeps its order while a rule changes, as the app does. */
    set(app, values) {
      const next = { ...LZ.appVoice.rule(app), ...values };
      const { [app]: _, ...others } = LZ.appVoice.rules();
      const isEmpty = !next.language && !next.register && !next.judgments;
      LZ.store.set({ appVoice: isEmpty ? others : { ...others, [app]: next } });
    },
    reset: (app) => LZ.appVoice.set(app, { language: null, register: null, judgments: null }),
    resetAll() {
      LZ.store.set({ appVoice: {} });
      LZ.appVoice.arrange();
    },
    /** Which app is under which header: with a rule (by name), then recent, then messaging, each once. */
    arrange() {
      const { recent, messaging, name, rules } = LZ.appVoice;
      const ruled = Object.keys(rules()).sort((a, b) => name(a).localeCompare(name(b)));
      const used = recent.filter((app) => !ruled.includes(app));
      LZ.appVoice.sections = { ruled, recent: used, messaging: messaging.filter((app) => ![...ruled, ...used].includes(app)) };
    },
  };

  const day = (month, date) => Date.UTC(2026, month - 1, date, 12);
  LZ.memory = {
    MAX_FACTS: 40,
    MAX_CHARS: 140,
    CATEGORIES: ['about', 'people', 'goals', 'preferences'],
    /** The day of each chat, and of each check ('check:…'), something was learned from. */
    chats: { pis: day(10, 12), feina: day(10, 27), sopar: day(11, 3), entrevista: day(11, 12) },
    facts: [
      { id: 'n1', category: 'about', text: 'Lives in Gràcia, Barcelona', sources: ['pis'], createdAt: day(10, 12) },
      { id: 'n2', category: 'about', text: 'Works at a small design studio', sources: ['feina', 'sopar', 'entrevista'], createdAt: day(10, 27) },
      { id: 'n3', category: 'people', text: 'Writes to Marta, a colleague, in Catalan', sources: ['feina'], createdAt: day(10, 27) },
      { id: 'n4', category: 'people', text: 'Talks with Diego in Mexico City, in informal Spanish', sources: ['sopar'], createdAt: day(11, 3), updatedAt: day(11, 4), byWriter: true },
      { id: 'n5', category: 'goals', text: 'Has a job interview in Catalan on 26 November', sources: ['entrevista'], createdAt: day(11, 12) },
      { id: 'n6', category: 'preferences', text: 'Prefers short explanations', sources: [], createdAt: day(11, 5), byWriter: true },
    ],
    get: () => LZ.store.get('memory', { enabled: true, facts: LZ.memory.facts }),
    set: (values) => LZ.store.set({ memory: { ...LZ.memory.get(), ...values } }),
  };

  LZ.store.set({
    settings: defaults,
    appVoice: { 'com.google.android.gm': { register: 'formal', judgments: 'fix' }, 'com.whatsapp': { register: 'casual' } },
    memory: LZ.memory.get(),
  });
  LZ.appVoice.arrange();
})();
