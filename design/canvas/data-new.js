// LZ.newUser(): the app as someone finds it the first time: no key, nothing written, nothing saved. FirstRun.dc.html
// asks for it. The languages are the app's own first two (LanguageScope.DEFAULT_LANGUAGES).
(() => {
  const LZ = (window.LZ ??= {});
  LZ.newUser = () => {
    Object.assign(LZ.data, { conversations: [], chatDraft: {}, saved: [], notes: [], phrases: [], writing: [], importedDecks: [], replies: {} });
    LZ.chat.open = {};
    LZ.store.set({
      settings: { hasKey: false, keys: {}, profiles: {}, menu: ['auto', 'ca', 'es'] },
      memory: { enabled: true, facts: [] },
      appVoice: {},
    });
  };
})();
