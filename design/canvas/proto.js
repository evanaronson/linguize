// The prototype's shared state, for every screen: where the app is (LZ.nav, the rules of ui/home/Navigation.kt) and what
// the writer has changed (LZ.store). A route is the same token the app saves: "notes", "settings:model",
// "word:f:ca:platja", "scoped:ca:words".
//
//   LZ.nav.open('words')   LZ.nav.back()   LZ.nav.route
//   LZ.store.get('language')   LZ.store.set({ language: 'ca' })
//   this.off = LZ.watch(this)      in componentDidMount: redraw when either changes; call this.off() on unmount
//
// Inside Main.dc.html the whole app shares this. A screen opened on its own has no app around it, so a tap that leaves
// it opens the app (Main.dc.html) at that route.
(() => {
  const LZ = (window.LZ ??= {});
  const TABS = ['lab_chat', 'notes', 'progress', 'history'];
  const HANDOFF = 'linguize-prototype-route';
  const watchers = new Set();
  const changed = () => [...watchers].forEach((watcher) => watcher());

  const isThread = (route) => route.startsWith('lab_chat_thread');
  const isNote = (route) => route.startsWith('lab_notes_note') || route.startsWith('lab_notes_current');

  const state = { stack: ['lab_chat'], app: false, store: {}, scroll: {} };

  /** startNavigation in ui/home/ChatStart.kt: "Start on", and in Chat or Notes what was open there; tab goes above it. */
  const start = (tab) => {
    const first = { notes: 'notes', progress: 'progress', history: 'history' }[LZ.settings?.get().start] ?? 'lab_chat';
    const root = tab && TABS.includes(tab) && tab !== first ? [first, tab] : [first];
    if (root.at(-1) === 'notes') return [...root, 'lab_notes_current'];
    const current = root.length === 1 && !tab && first === 'lab_chat' && LZ.chat?.current(state.store.language ?? null);
    return [...root, ...(current ? [`lab_chat_thread:${current}`] : []), ...(tab === 'settings' ? [tab] : [])];
  };

  const go = (stack) => {
    if (!state.app) {
      try {
        sessionStorage.setItem(HANDOFF, JSON.stringify({ stack, at: Date.now() }));
      } catch {
        // No storage: the app opens at its start.
      }
      const link = document.createElement('a');
      // A draft's screens open its own app (design/drafts).
      link.href = LZ.home ?? 'Main.dc.html';
      document.body.append(link);
      link.click();
      link.remove();
      return;
    }
    LZ.nav.remember?.();
    if (stack[0].startsWith('phone:') && !state.stack[0].startsWith('phone:')) state.left = state.stack;
    state.stack = stack;
    changed();
  };

  LZ.nav = {
    TABS,
    get stack() { return state.stack; },
    get route() { return state.stack.at(-1); },
    /** The current page without its language block ("scoped:ca:words" is "words"). */
    get page() { return LZ.nav.route.startsWith('scoped:') ? LZ.nav.route.split(':').slice(2).join(':') : LZ.nav.route; },
    get block() { return LZ.nav.route.startsWith('scoped:') ? LZ.nav.route.split(':')[1] : null; },
    get parent() { return state.stack.at(-2) ?? null; },
    get tab() { return state.stack.findLast((route) => TABS.includes(route)) ?? state.stack[0]; },
    open(route) {
      const { stack } = state;
      const start = stack[0];
      if (TABS.includes(route)) return go(route === start ? [start] : [start, route]);
      if (route === LZ.nav.route && state.app) return undefined;
      const replaces = (isThread(route) && isThread(LZ.nav.route)) || (isNote(route) && isNote(LZ.nav.route));
      return go(replaces ? [...stack.slice(0, -1), route] : [...stack, route]);
    },
    back() {
      if (state.stack.length > 1) go(state.stack.slice(0, -1));
      else if (state.app) go(['phone:home']);
      else go(['lab_chat']);
    },
    replace(route) { go([...state.stack.slice(0, -1), route]); },
    /** Leaves for another app. */
    leave(route) { go([route]); },
    /** From the launcher: where the app was left, or its start. */
    launch() { go(state.left ?? start()); },
    /** From a launcher shortcut or a popup: the app starts again, with a tab or Settings on top. */
    restart(route) { go(start(route)); },
    /** Main.dc.html calls this once: from here on, routes open inside it. */
    startApp() {
      state.app = true;
      let stack = start();
      try {
        const handoff = JSON.parse(sessionStorage.getItem(HANDOFF));
        sessionStorage.removeItem(HANDOFF);
        if (handoff && Date.now() - handoff.at < 20_000) stack = handoff.stack;
      } catch {
        // Nothing handed over.
      }
      const asked = new URLSearchParams(location.search).get('route');
      if (asked) stack = TABS.includes(asked) || asked.startsWith('phone:') ? [asked] : ['lab_chat', asked];
      state.stack = stack;
    },
    scroll: state.scroll,
  };

  LZ.store = {
    get(name, fallback) { return name in state.store ? state.store[name] : fallback; },
    set(values) { Object.assign(state.store, values); changed(); },
  };

  LZ.watch = (component) => {
    const watcher = () => component.forceUpdate();
    watchers.add(watcher);
    return () => watchers.delete(watcher);
  };

  /** Undo and other notices: one snackbar at a time, drawn by Main.dc.html. */
  LZ.notify = (text, action, onAction) => {
    clearTimeout(LZ.notify.timer);
    LZ.store.set({ snackbar: { text, action, onAction } });
    LZ.notify.timer = setTimeout(() => LZ.store.set({ snackbar: null }), 4000);
  };
})();

/** 'dark' or 'light' for a screen's data-theme: its Dark tweak, the app's (LZ.store 'dark'), or ?dark in the address. */
window.LZ.theme = (component) => {
  const own = component.props.dark;
  const asked = new URLSearchParams(location.search).has('dark');
  return own === true || own === 'true' || asked || LZ.store.get('dark', false) ? 'dark' : 'light';
};
