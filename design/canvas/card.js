// The check card's rules, as plain functions on plain data: which changes are on offer, what accepting one does to the
// others, the order the card walks them in, and how a change is written into the text. The parts (CheckCard, CardText,
// CardExplanation and the rest) only draw what these return. Mirrors core/Revision.kt, ui/card/ReviewQueue.kt,
// ui/card/ChangeMarkers.kt and ui/card/TypeToAccept.kt. Sample checks: data-card.js. How to use a card: CHECK_CARD.md.
(() => {
  const LZ = (window.LZ ??= {});

  /* ---- A change's place in the text ---- */

  /** Two spans overlap when they share a character, or an insertion lands strictly inside the other. */
  const overlaps = (a, b) => {
    const insertsA = a.start === a.end;
    const insertsB = b.start === b.end;
    if (!insertsA && !insertsB) return a.start < b.end && b.start < a.end;
    if (insertsA && !insertsB) return b.start < a.start && a.start < b.end;
    if (!insertsA && insertsB) return a.start < b.start && b.start < a.end;
    return false;
  };
  const touches = (a, b) => overlaps(a, b) || (a.includes ?? []).includes(b.id) || (b.includes ?? []).includes(a.id);
  const inTextOrder = (a, b) => a.start - b.start || Number(a.end > a.start) - Number(b.end > b.start) || a.id - b.id;

  /** The text with changes applied, and where each one's new words are: { text, ranges: { id: [start, end] } }. */
  const render = (original, edits) => {
    let text = '';
    let at = 0;
    const ranges = {};
    for (const edit of [...edits].sort(inTextOrder)) {
      if (edit.start < at) continue;
      text += original.slice(at, edit.start);
      ranges[edit.id] = [text.length, text.length + edit.to.length];
      text += edit.to;
      at = edit.end;
    }
    return { text: text + original.slice(at), ranges };
  };

  /** A rewording already includes every fix it touches, so of the two only the rewording shows. */
  const shown = (edits) => edits.filter((edit) => edit.kind !== 'fix' || !edits.some((it) => it.kind === 'natural' && touches(it, edit)));

  /* ---- Revision: the writer's text, every suggestion, and what they accepted (steps: one list of ids per tap) ---- */

  class Revision {
    constructor(original, edits, steps = []) {
      this.original = original;
      this.edits = edits;
      this.steps = steps;
      this.accepted = new Set(steps.flat());
    }
    with(steps) { return new Revision(this.original, this.edits, steps); }
    of(kind) { return this.edits.filter((edit) => edit.kind === kind); }
    /** A fix that an accepted rewording already includes. */
    isRetired(edit) { return edit.kind === 'fix' && this.edits.some((it) => it.kind === 'natural' && this.accepted.has(it.id) && touches(it, edit)); }
    remaining(kind) { return this.of(kind).filter((edit) => !this.accepted.has(edit.id) && !this.isRetired(edit)); }
    get acceptedEdits() { return this.edits.filter((edit) => this.accepted.has(edit.id)); }
    get acceptedCount() { return shown(this.acceptedEdits).length; }
    get canUndo() { return this.steps.length > 0; }
    /** What goes back to the app: the original with the accepted changes. */
    get workingText() { return render(this.original, shown(this.acceptedEdits)).text; }
    accept(id) {
      const edit = this.edits.find((it) => it.id === id);
      return !edit || this.accepted.has(id) || this.isRetired(edit) ? this : this.with([...this.steps, [id]]);
    }
    acceptAll(kind) {
      const ids = this.remaining(kind).map((edit) => edit.id);
      return ids.length ? this.with([...this.steps, ids]) : this;
    }
    undo() { return this.with(this.steps.slice(0, -1)); }
    /** After checking again, what was accepted stays accepted wherever the new suggestions are the same. */
    acceptMatching(previous) {
      const same = (a, b) => a.kind === b.kind && a.start === b.start && a.end === b.end && a.to === b.to;
      const ids = this.edits.filter((edit) => previous.some((it) => same(it, edit))).map((edit) => edit.id);
      return ids.length ? this.with([...this.steps, ids]) : this;
    }
    /** What the card shows for a kind: fixes on the text so far; rewordings on the corrected text. */
    preview(kind, skipped = []) {
      const under = kind === 'fix' ? [] : this.remaining('fix').filter((edit) => !skipped.includes(edit.id));
      return render(this.original, shown([...this.acceptedEdits, ...under, ...this.remaining(kind)]));
    }
  }

  /* ---- The walk: one change is open at a time, rewordings first, then the fixes still on offer ---- */

  const KINDS = ['natural', 'fix'];
  const walkOrder = (kinds) => KINDS.filter((kind) => kinds.includes(kind));
  const reviewOrder = (revision, kinds) => walkOrder(kinds).flatMap((kind) => revision.of(kind).sort(inTextOrder));
  const reviewQueue = (revision, kinds) => reviewOrder(revision, kinds).filter((edit) => revision.remaining(edit.kind).includes(edit));
  const nextAfter = (id, revision, kinds, skipped) => {
    const order = reviewOrder(revision, kinds).map((edit) => edit.id);
    const open = reviewQueue(revision, kinds).filter((edit) => edit.id !== id && !skipped.includes(edit.id));
    return (open.find((edit) => order.indexOf(edit.id) > order.indexOf(id)) ?? open[0])?.id ?? null;
  };
  /** Focus is { selected: the open change's id or null, skipped: [ids] }. */
  const walk = {
    start: (revision, kinds) => ({ selected: reviewQueue(revision, kinds)[0]?.id ?? null, skipped: [] }),
    skip: (focus, revision, kinds) => {
      if (focus.selected === null) return focus;
      const skipped = [...new Set([...focus.skipped, focus.selected])];
      return { selected: nextAfter(focus.selected, revision, kinds, skipped), skipped };
    },
    /** After an accept, the next change; after an undo, the change it brought back. */
    follow: (focus, before, after, kinds) => {
      if (after.steps.length < before.steps.length) {
        const undone = before.steps.slice(after.steps.length).flat();
        const back = reviewQueue(after, kinds).find((edit) => undone.includes(edit.id));
        return back ? { selected: back.id, skipped: focus.skipped.filter((id) => !undone.includes(id)) } : focus;
      }
      if (focus.selected === null || reviewQueue(after, kinds).some((edit) => edit.id === focus.selected)) return focus;
      return { ...focus, selected: nextAfter(focus.selected, after, kinds, focus.skipped) };
    },
    isDone: (focus, revision, kinds) => focus.selected === null && reviewQueue(revision, kinds).every((edit) => focus.skipped.includes(edit.id)),
    /** [2, 5] for "Change 2 of 5", or null. */
    position: (focus, revision, kinds) => {
      const all = reviewOrder(revision, kinds).filter((edit) => !revision.isRetired(edit));
      const at = all.findIndex((edit) => edit.id === focus.selected);
      return at < 0 ? null : [at + 1, all.length];
    },
  };

  /* ---- One change view: each change written in place, its old words struck through, then the new ones ---- */

  const isSpacing = (text) => text.trim() === '';
  const isWordly = (character) => character !== undefined && /[\p{L}\p{N}]/u.test(character);

  /**
   * The text as the card draws it, in pieces: { text } is plain; a change is { id, parts: [{ role, text }], quiet }, its
   * roles 'struck' (old words), 'new' (or a ‸ or ¶ for spacing), 'gap' (the space between them) and 'mark' (a skipped ‸ or ¶).
   * changes: [{ id, range: [start, end], from }], in the text with every change applied. skipped: drawn as written.
   */
  const markChanges = (text, changes, skipped = []) => {
    const pieces = [];
    let drawn = '';
    let at = 0;
    const plain = (value) => {
      if (!value) return;
      drawn += value;
      const last = pieces.at(-1);
      if (last && last.id === undefined) last.text += value;
      else pieces.push({ text: value });
    };
    const mark = (id, parts, quiet = false) => {
      drawn += parts.map((part) => part.text).join('');
      pieces.push({ id, parts, quiet });
    };
    /** A word that would run into its neighbour gets a space beside it. */
    const word = (id, role, value, after, quiet) => {
      if (drawn && !/\s$/.test(drawn) && isWordly(value[0])) plain(' ');
      mark(id, [{ role, text: value }], quiet);
      if (isWordly(after)) plain(' ');
    };
    const ordered = [...changes].sort((a, b) => a.range[0] - b.range[0] || a.range[1] - b.range[1]);
    for (const { id, range, from } of ordered) {
      const start = Math.max(range[0], at);
      const end = Math.max(range[1], start);
      plain(text.slice(at, start));
      at = end;
      const replacement = text.slice(start, end);
      const removed = from.trim();
      const isSkipped = skipped.includes(id);
      const lineBreaks = from.includes('\n');
      if (isSpacing(replacement)) {
        if (isSkipped) {
          if (removed) word(id, 'kept', removed, text[at], true);
          else { mark(id, [{ role: 'mark', text: lineBreaks ? '¶' : '‸' }], true); plain(from); }
        } else {
          if (removed) word(id, 'struck', removed, text[start]);
          else if (lineBreaks) mark(id, [{ role: 'struck', text: '¶' }]);
          else mark(id, [{ role: 'new', text: replacement.includes('\n') ? '¶' : '‸' }]);
          plain(replacement);
        }
        continue;
      }
      const core = replacement.trim();
      const lead = replacement.length - replacement.trimStart().length;
      plain(replacement.slice(0, lead));
      if (isSkipped) mark(id, [removed ? { role: 'kept', text: removed } : { role: 'mark', text: '‸' }], true);
      else {
        const gap = removed && (isWordly(removed.at(-1)) || isWordly(core[0]));
        mark(id, [removed && { role: 'struck', text: removed }, gap && { role: 'gap', text: ' ' }, { role: 'new', text: core }].filter(Boolean));
      }
      plain(replacement.slice(lead + core.length));
    }
    plain(text.slice(at));
    return pieces;
  };

  /** A value named in an explanation: the words, or "space", "line break", "spacing". */
  const visibleValue = (value) => {
    if (value === '') return '';
    if (!isSpacing(value)) return value.trim();
    if (value.includes('\n')) return LZ.s('change_line_break');
    return value === ' ' ? LZ.s('change_space') : LZ.s('change_spacing');
  };

  /** For a change with nothing visible to show: the words around it. */
  const contextOf = (text, [start, end]) => {
    const before = text.slice(0, start).match(/\S+\s*$/)?.[0] ?? '';
    const after = text.slice(end).match(/^\s*\S+/)?.[0] ?? '';
    return before + text.slice(start, end) + after;
  };

  /* ---- Type to accept: the change is accepted by typing it exactly ---- */

  const typing = {
    /** What to type for a change; null for a deletion or a spacing change, which keep their Accept button. */
    target: (to) => to.replace(/\s*[\r\n]+\s*/g, ' ').trim() || null,
    /** 'empty', 'on' (so far so good), 'off' or 'match'. Case, accents and punctuation count; the three apostrophes are one. */
    progress: (typed, target) => {
      const comparable = (value) => value.trim().replace(/\s+/g, ' ').normalize('NFD').replace(/[’ʼ]/g, "'");
      const have = comparable(typed);
      const want = comparable(target);
      if (have === '') return 'empty';
      if (have === want) return 'match';
      return want.startsWith(have) ? 'on' : 'off';
    },
  };

  /* ---- Checks: samples, and an answer for whatever is typed ---- */

  /**
   * Places changes written as { kind, from, to, why, … } in a text. from is found in order, per kind; an insertion
   * (from: '') says what it goes after: { after: 'words before it' }.
   */
  const place = (text, changes) => {
    const cursor = { fix: 0, natural: 0 };
    return changes.map(({ after, ...change }, id) => {
      const words = change.from || after || '';
      const found = text.indexOf(words, cursor[change.kind]);
      if (found < 0) throw new Error(`"${words}" isn't in "${text}"`);
      const start = change.from ? found : found + words.length;
      const end = start + change.from.length;
      cursor[change.kind] = end;
      return { id, start, end, why: '', assumes: [], ...change };
    });
  };

  /** A check, filled in from what a sample leaves out. */
  const make = ({ id, text, changes = [], ...rest }) => ({
    id: id ?? `typed:${text}`, kind: 'reviewed', language: 'ca', kinds: ['fix', 'natural'], withheld: [], assumptions: [],
    meaning: '', landing: null, ...rest, text, edits: place(text, changes),
  });

  /**
   * The check for any text: a sample when the text is one, else a new check made from LZ.data.slips (common mistakes),
   * so whatever is typed gets a believable card. language: the one asked for, or null to detect it.
   */
  const checkOf = (text, language = null) => {
    const trimmed = text.trim();
    const sample = Object.values(LZ.data.checks).find((check) => check.text === trimmed && !check.hidden);
    const found = sample?.language ?? LZ.card.detect(trimmed);
    if (language && language !== found) return make({ text: trimmed, kind: 'wrong_language', language, found, id: `wrong:${language}:${trimmed}` });
    if (sample) return sample;
    const spans = [];
    for (const slip of LZ.data.slips.filter((it) => it.language === found)) {
      const pattern = new RegExp(`(?<![\\p{L}\\p{N}])${slip.from.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}(?![\\p{L}\\p{N}])`, 'giu');
      for (const match of trimmed.matchAll(pattern)) {
        const [start, end] = [match.index, match.index + match[0].length];
        if (spans.some((it) => it.start < end && start < it.end)) continue;
        const capital = match[0][0] !== match[0][0].toLowerCase();
        spans.push({ ...slip, kind: 'fix', from: match[0], to: capital ? slip.to[0].toUpperCase() + slip.to.slice(1) : slip.to, start, end });
      }
    }
    const changes = spans.sort(inTextOrder).map(({ start, end, language: _, ...change }) => change);
    return make({ text: trimmed, language: found, changes });
  };

  /** An unclear text once the writer explained it: nothing to change, and what they said is its meaning. */
  const understood = (check, meaning = '') => check.kind === 'unclear' ? make({ text: check.text, language: check.language, id: check.id, meaning }) : check;

  /** A rough guess for typed text: a few words only one of the writer's languages has. */
  const detect = (text) => {
    const words = text.toLowerCase().match(/[\p{L}·]+/gu) ?? [];
    const score = (list) => words.filter((word) => list.includes(word)).length;
    const spanish = score(LZ.data.languageWords.es) + (/[ñ¿¡]/.test(text) ? 2 : 0);
    const catalan = score(LZ.data.languageWords.ca) + (/[çà·]|l'|d'/.test(text) ? 1 : 0);
    return spanish > catalan ? 'es' : 'ca';
  };

  /* ---- What the parts share ---- */

  /** Scrolls the nearest scrolling box just far enough to show a node, as bringIntoView does. */
  const intoView = (node) => {
    let scroller = node?.parentElement;
    while (scroller && !(scroller.scrollHeight > scroller.clientHeight + 1 && /auto|scroll/.test(getComputedStyle(scroller).overflowY))) scroller = scroller.parentElement;
    if (!scroller || scroller === document.scrollingElement || scroller === document.body) return;
    const [box, view] = [node.getBoundingClientRect(), scroller.getBoundingClientRect()];
    const scale = view.height / scroller.offsetHeight || 1;
    const below = (box.bottom - view.bottom) / scale;
    const above = (box.top - view.top) / scale;
    if (above < 0) scroller.scrollBy({ top: above, behavior: 'smooth' });
    else if (below > 0) scroller.scrollBy({ top: Math.min(below, above), behavior: 'smooth' });
  };

  /** What a disclosure just opened scrolls into view once it has unfolded (Disclosure.kt). */
  const showOpened = (node) => setTimeout(() => intoView(node), LZ.motion.EXPAND_MILLIS);

  /** Puts a menu under what opened it, or above when it doesn't fit below, and always on the screen (MenuHost.kt). */
  const putMenu = (menu, anchor) => {
    const screen = menu?.offsetParent;
    if (!screen || !anchor) return;
    const [view, from] = [screen.getBoundingClientRect(), anchor.getBoundingClientRect()];
    const scale = view.width / screen.offsetWidth || 1;
    const [left, top, bottom] = [from.left - view.left, from.top - view.top, from.bottom - view.top].map((at) => at / scale);
    const [width, height] = [screen.clientWidth, screen.clientHeight];
    const GAP = 4;
    const [above, below] = [top - GAP, height - bottom - GAP];
    menu.style.maxHeight = `${Math.max(above, below)}px`;
    const y = menu.offsetHeight <= below ? bottom + GAP : top - GAP - menu.offsetHeight;
    menu.style.left = `${Math.max(0, Math.min(left, width - menu.offsetWidth))}px`;
    menu.style.top = `${Math.max(0, Math.min(y, height - menu.offsetHeight))}px`;
  };
  /** The same as a ref's callback: placed again as its rows are drawn, and as the card under it grows. */
  const placeMenu = (menu, anchor) => {
    placeMenu.observer?.disconnect();
    if (!menu) return;
    placeMenu.observer = new ResizeObserver(() => putMenu(menu, anchor));
    [menu, anchor?.closest('.popup__column')].filter(Boolean).forEach((node) => placeMenu.observer.observe(node));
  };

  /** Copies like the app does: onto the phone's clipboard, which Paste and Understand read here. */
  const copy = (text) => {
    LZ.store.set({ clipboard: text });
    navigator.clipboard?.writeText(text).catch(() => {});
  };

  /** Android's own short message at the bottom of the screen, which PhoneToast draws. */
  const toast = (text) => {
    clearTimeout(toast.timer);
    LZ.store.set({ toast: text });
    toast.timer = setTimeout(() => LZ.store.set({ toast: null }), 3500);
  };

  /** What Understand says of a text: the sample's own reading, or its meaning when the writer copied their own words. */
  const reading = (text) => {
    const asked = text.trim();
    const own = Object.values(LZ.data.checks).find((check) => check.meaning && [check.text, check.landing?.text].includes(asked));
    return LZ.data.readings[asked] ?? { translation: own?.meaning ?? 'What this says, in English. The prototype only translates its own sample messages.', notes: [] };
  };

  /** The settings a card reads (data-settings.js keeps them), with their defaults when that isn't loaded. */
  const settings = () => ({
    typeToAccept: false, vibrate: true, sound: false, suggest: 'both', historyEnabled: true, hasKey: true, position: 'bottom', menu: ['auto', 'ca'],
    ...LZ.store.get('settings', {}),
  });
  const kindsOf = (suggest) => ({ fix: ['fix'], naturalize: ['natural'] })[suggest] ?? ['fix', 'natural'];

  /** The sentence a change sits in, for its lesson. */
  const sentenceAround = (text, start, end) => {
    const from = Math.max(...['. ', '? ', '! ', '\n'].map((mark) => { const at = text.lastIndexOf(mark, start - 1); return at < 0 ? 0 : at + mark.length; }));
    const to = Math.min(...['. ', '? ', '! ', '\n'].map((mark) => { const at = text.indexOf(mark, Math.max(start, end - 1)); return at < 0 ? text.length : at + 1; }));
    return text.slice(from, to).trim();
  };

  /** What to do about a failed check or lesson; none for an answer that couldn't be used. */
  const failureHint = (reason) => reason === 'bad_response' ? null : LZ.s({ timeout: 'hint_wait_moment', server: 'hint_wait_moment' }[reason] ?? `hint_${reason}`);

  /** The lesson behind Teach me: the sample's own, or a short one made from the change and its reason. */
  const lesson = ({ from, to, why, lesson: id, sentence }) => LZ.data.lessons[id] ?? {
    rule: why,
    yours: from.trim() ? `You wrote “${from.trim()}”. Here it’s “${to.trim()}”.` : `“${to.trim()}” was missing.`,
    examples: [{ sentence: sentence ?? to, translation: 'Your own sentence, corrected.' }],
    trap: 'Reading your own text aloud often catches this one.',
    quiz: [{ question: 'Which one fits this sentence?', options: [from.trim() || 'Nothing', to.trim() || 'Nothing'], correct: 1, feedback: why }],
  };

  /** The phrase a change offers the Phrasebook: null for a deletion, spacing, punctuation, or with no Phrasebook here. */
  const phraseOf = ({ from = '', to = '', why, kind, check }, { language, app = null }) => {
    const phrase = to.trim();
    if (!LZ.phrases || !/\p{L}/u.test(phrase) || phrase.length > 300) return null;
    return { phrase, replaced: /[\p{L}\p{N}]/u.test(from) ? from.trim() : null, meaning: why?.trim() || null, language, source: kind === 'natural' ? 'rewording' : 'fix', app, check: check ?? null };
  };

  /** What an assumption can be answered with: the reading itself, then the others. */
  const choicesOf = ({ assumed, alternatives = [] }) => [...new Set([assumed, ...alternatives])].filter((it) => it?.trim());

  /** Typed correctly: the vibration and sound chosen in Settings. The sound is two soft notes, as the app's own is. */
  const correctFeedback = () => {
    const { vibrate, sound } = settings();
    if (vibrate) navigator.vibrate?.(20);
    if (!sound || !window.AudioContext) return;
    const audio = new AudioContext();
    [[659, 0], [988, 0.09]].forEach(([pitch, wait]) => {
      const [note, volume] = [audio.createOscillator(), audio.createGain()];
      note.frequency.value = pitch;
      volume.gain.setValueAtTime(0.12, audio.currentTime + wait);
      volume.gain.exponentialRampToValueAtTime(0.001, audio.currentTime + wait + 0.18);
      note.connect(volume).connect(audio.destination);
      note.start(audio.currentTime + wait);
      note.stop(audio.currentTime + wait + 0.2);
    });
    setTimeout(() => audio.close(), 600);
  };

  /* ---- A past check, read only (ui/card/ChangeRecord.kt) ---- */

  /**
   * One text with every change in place, or, where changes overlap, the fixes and then the rewordings on the corrected
   * text: [{ kind, text, changes }]. changes: [{ kind, from, to, why, … }] in text order, or with their start.
   */
  const recordPassages = (text, changes) => {
    const placed = place(text, changes.map((change) => ({ ...change }))).map((edit, index) => {
      const start = changes[index].start;
      return start === undefined ? edit : { ...edit, start, end: start + edit.from.length };
    });
    if (!placed.length) return [{ kind: null, text, changes: [] }];
    const passage = (kind, own, { text: shownText, ranges }) => ({ kind, text: shownText, changes: own.map((edit) => ({ ...edit, range: ranges[edit.id] })).filter((edit) => edit.range) });
    if (!placed.some((a) => placed.some((b) => a.id < b.id && overlaps(a, b)))) return [passage(null, placed, render(text, placed))];
    const revision = new Revision(text, placed);
    return ['fix', 'natural'].filter((kind) => revision.of(kind).length).map((kind) => passage(kind, revision.of(kind), revision.preview(kind)));
  };

  /**
   * Keeps a finished check in History, as CheckHistory does: nothing with History off. outcome: what onApply or onLeave
   * gave the host. from: { app } or { chat: { id, title } }, and time: [seconds writing, seconds reviewing]. Its id, or null.
   */
  let kept = 0;
  const save = (outcome, { app = null, chat = null, time = [18, 12], asWritten = false } = {}) => {
    if (!settings().historyEnabled || !LZ.saved) return null;
    const id = `kept-${(kept += 1)}`;
    const { original: text, language, detected, changes, meaning, assumptions, landing } = outcome;
    LZ.saved.add({ id, at: LZ.now + kept, origin: chat ? 'chat' : 'app', app, ...(chat ? { chat, measured: true } : {}), language, detected, time, text, changes, meaning, assumptions,
      ...(landing ? { landing } : {}), ...(asWritten ? { outcome: 'as_written' } : {}) });
    return id;
  };

  LZ.card = {
    save, intoView, showOpened, placeMenu, copy, toast, reading, settings, kindsOf, sentenceAround, failureHint, lesson, phraseOf, choicesOf, correctFeedback, recordPassages,
    Revision, render, touches, walk, walkOrder, reviewQueue, markChanges, visibleValue, isSpacing, contextOf, typing,
    place, make, check: checkOf, detect, understood,
    /** How long a sample check, reading or lesson takes to arrive. The app's own waits for the model; there's no set time. */
    ANSWER_MILLIS: 1100,
    /** Checker.MAX_CHARS: the longest text or clarification a check takes. */
    MAX_CHARS: 3000,
    /** Cards kept while their host is off screen (props.session): the app over a popup, a note left and reopened. */
    sessions: {},
    /** Forgets a kept card, so the next one with this session starts afresh. */
    forget: (session) => { delete LZ.card.sessions[session]; },
  };
})();
