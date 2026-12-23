// The writer's saved checks, notes and phrases, for History, a saved check, Notes and the Phrasebook.
//
//   LZ.saved.all()        every saved check, newest first (LZ.store 'saved' once something changed)
//   LZ.saved.find(id)     one of them; an id nobody knows gets a sample, so a link from another screen always opens
//   LZ.saved.add(check)   a message sent in Chat, or put back in another app
//   LZ.notes, LZ.phrases   the same for notes and phrases; LZ.phrases.toggle(phrase) is the star on a change
(() => {
  const LZ = (window.LZ ??= {});
  LZ.data ??= {};

  /** Tuesday 17 November 2026, 14:20: today, on every screen. */
  LZ.now ??= new Date(2026, 10, 17, 14, 20).getTime();

  const at = (month, day, hour, minute) => new Date(2026, month - 1, day, hour, minute).getTime();
  const whatsApp = { origin: 'app', app: 'WhatsApp' };
  const gmail = { origin: 'app', app: 'Gmail' };
  const chat = (id, title) => ({ origin: 'chat', app: null, chat: { id, title } });

  /** A change: where it sits follows from the words it replaces. confidence and impact are 0 to 10. */
  const change = (kind) => (from, to, why, { impact = 7, confidence = 9, taken = true } = {}) =>
    ({ kind, from, to, why, impact, confidence, decision: taken ? 'accepted' : 'ignored' });
  const fix = change('fix');
  const reword = change('natural');

  const landing = (overall, summary, warmth, directness, formality, drivers, notes = []) =>
    ({ overall, summary, warmth, directness, formality, drivers, notes });

  /** outcome: applied, as_written; and in older records copied, none, failed, abandoned. time: seconds [writing, reviewing]. */
  LZ.data.saved = [
    { id: 'platja', at: at(11, 17, 13, 42), ...whatsApp, language: 'ca', time: [24, 31],
      text: 'Ens veiem demà a las nou en la platja?',
      changes: [
        reword('Ens veiem', 'Quedem', 'For making plans, quedar is what people say.', { impact: 3, confidence: 7, taken: false }),
        fix('las', 'les', 'Las is Spanish. In Catalan the plural is les.'),
        fix('en la', 'a la', 'To be or meet somewhere, Catalan uses a before la.', { impact: 6 }),
      ],
      meaning: "You're asking if you'll meet at the beach at nine tomorrow.",
      assumptions: [{ about: 'When', assumed: 'Nine in the morning' }],
      landing: landing('lands_well', 'Friendly and clear.', 4, 3, 2, ['Ens veiem'], ['A question keeps it easy to say no.']) },
    { id: 'informe', at: at(11, 17, 11, 25), ...gmail, language: 'es', time: [38, 22],
      text: 'Hola Diego, ¿me puedes mandar el informe cuando lo tienes?',
      changes: [
        fix('lo tienes', 'lo tengas', 'After cuando, something still to come takes the subjunctive.'),
      ],
      meaning: "You're asking Diego to send you the report once he has it.",
      assumptions: [{ about: 'Informe', assumed: 'A work report' }],
      landing: landing('lands_well', 'Polite and direct.', 3, 4, 3, ['me puedes mandar']) },
    { id: 'cine', at: at(11, 17, 9, 48), ...chat('weekend', 'Weekend plans'), language: 'es', time: [41, 35], measured: true,
      text: 'Ayer yo fui al cine con mis amigo',
      changes: [
        fix('yo fui', 'fui', 'Spanish leaves the subject out when the verb already says it.', { impact: 4, taken: false }),
        reword('al cine', 'a ver una película', 'It says what you did there.', { impact: 3, confidence: 6, taken: false }),
        fix('amigo', 'amigos', 'Plural, to agree with mis.', { confidence: 10 }),
      ],
      meaning: 'You went to the cinema with your friends yesterday.',
      assumptions: [{ about: 'When', assumed: 'Yesterday' }, { about: 'Who', assumed: 'Several friends' }],
      landing: landing('could_land_differently', 'Friendly and plain.', 4, 3, 2, ['mis amigo'], ['Nothing says how it was.']) },
    { id: 'pressupost', at: at(11, 16, 17, 12), ...gmail, language: 'ca', time: [66, 40],
      text: "Et adjunto el pressupost que em vas demanar. Digue'm si tens alguna pregunta.",
      changes: [
        fix('Et adjunto', "T'adjunto", 'Et becomes t’ before a vowel.', { impact: 5, confidence: 10 }),
        reword('tens alguna pregunta', 'tens cap dubte', 'The usual way to close a work email. Cap is natural after si.', { impact: 4, confidence: 8 }),
      ],
      meaning: "You're sending the quote they asked for and offering to answer questions.",
      assumptions: [{ about: 'Pressupost', assumed: 'A quote, not a budget' }],
      landing: landing('lands_well', 'Professional and warm.', 4, 3, 4, ["Digue'm"]) },
    { id: 'picnic', at: at(11, 16, 12, 20), ...chat('platja', 'Platja diumenge'), language: 'ca', time: [29, 12], measured: true,
      text: 'He anat a comprar pa i formatge per el pícnic',
      changes: [fix('per el', 'per al', 'What something is for takes per a, and a + el is al.', { impact: 5 })],
      meaning: 'You bought bread and cheese for the picnic.' },
    { id: 'pluja', at: at(11, 16, 8, 40), ...whatsApp, language: 'ca', detected: true, time: [10, 6], outcome: 'as_written',
      text: 'Bon dia! Com estàs amb la pluja?', changes: [], meaning: "You're saying good morning and asking how they are in the rain." },
    { id: 'departamento', at: at(11, 15, 18, 32), ...whatsApp, language: 'es', time: [22, 17],
      text: 'Estoy buscando a un departamento cerca del metro',
      changes: [fix('a un departamento', 'un departamento', 'The personal a is only for people.')],
      meaning: "You're looking for a flat near the metro." },
    { id: 'germana', at: at(11, 15, 11, 2), ...chat('platja', 'Platja diumenge'), language: 'ca', time: [19, 14], measured: true,
      text: 'Vull anar a la playa amb la meva germana',
      changes: [fix('playa', 'platja', 'Playa is the Spanish word.', { impact: 8, confidence: 10 })],
      meaning: 'You want to go to the beach with your sister.' },
    { id: 'reunion', at: at(11, 13, 16, 45), ...gmail, language: 'es', time: [44, 28],
      text: 'Gracias por la reunión de ayer. Espero escuchar de ustedes pronto.',
      changes: [reword('Espero escuchar de ustedes pronto', 'Quedo al pendiente', 'The usual way to close a work email in Mexico.', { impact: 6, confidence: 8 })],
      meaning: "You're thanking them for the meeting and waiting for their answer.",
      assumptions: [{ about: 'Ustedes', assumed: 'A client' }],
      landing: landing('lands_well', 'Courteous and brief.', 3, 2, 4, ['Gracias']) },
    { id: 'tard', at: at(11, 13, 9, 15), ...whatsApp, language: 'ca', time: [16, 15],
      text: 'Perdona, vaig a arribar deu minuts tard',
      changes: [fix('vaig a arribar', 'arribaré', 'Vaig a is Spanish voy a. Catalan has a future of its own.', { impact: 8 })],
      meaning: "You're apologising because you'll be ten minutes late." },
    { id: 'trucar', at: at(11, 12, 19, 8), ...whatsApp, language: 'ca', time: [12, 11],
      text: "Truca'm quan pots",
      changes: [fix('pots', 'puguis', 'After quan, something still to come takes the subjunctive.')],
      meaning: "You're asking them to call you when they can.",
      landing: landing('lands_well', 'Relaxed and direct.', 3, 4, 2, ["Truca'm"]) },
    { id: 'pagar', at: at(11, 11, 20, 40), ...whatsApp, language: 'es', time: [15, 9],
      text: 'No te preocupes, yo pago esta tiempo',
      changes: [fix('esta tiempo', 'esta vez', 'A time that something happens is vez.', { impact: 8 })],
      meaning: "You're offering to pay this time." },
    { id: 'sopar', at: at(11, 11, 13, 5), ...chat('sopar', 'Quedar per sopar'), language: 'ca', time: [18, 5], measured: true,
      text: 'Prefereixo sopar a casa perquè demà treballo', changes: [],
      meaning: "You'd rather have dinner at home because you work tomorrow." },
    { id: 'greu', at: at(11, 9, 10, 10), ...gmail, language: 'ca', time: [35, 19],
      text: 'Em sap greu però no puc venir a la reunió del dimarts.',
      changes: [
        fix('greu però', 'greu, però', 'A comma goes before però.', { impact: 2 }),
        fix('del dimarts', 'de dimarts', 'The coming Tuesday has no article.', { impact: 5, confidence: 7 }),
      ],
      meaning: "You're sorry you can't come to the meeting on Tuesday.",
      assumptions: [{ about: 'Dimarts', assumed: 'This coming Tuesday' }],
      landing: landing('lands_well', 'Apologetic and clear.', 3, 3, 3, ['Em sap greu'], ['Offering another day would soften it.']) },
    { id: 'puerta', at: at(11, 6, 21, 18), ...whatsApp, language: 'es', time: [14, 21],
      text: 'Estoy llegando en cinco minutos, me esperas en la puerta?',
      changes: [
        fix('Estoy llegando', 'Llego', 'For something about to happen, Spanish uses the plain present.', { impact: 6, confidence: 8 }),
        fix('me esperas', '¿me esperas', 'A question opens with ¿.', { impact: 3, confidence: 10 }),
      ],
      meaning: "You'll be there in five minutes and want them to wait at the door." },
    { id: 'manejo', at: at(11, 5, 8, 55), ...chat('coche', 'El coche nuevo'), language: 'es', time: [21, 10], measured: true,
      text: 'Tengo que estudiar para el examen de manejar',
      changes: [fix('de manejar', 'de manejo', 'The driving test is el examen de manejo.', { impact: 4, confidence: 8 })],
      meaning: 'You have to study for your driving test.' },
    { id: 'fotos', at: at(11, 3, 12, 0), ...gmail, language: 'es', time: [27, 7], outcome: 'as_written',
      text: 'Le adjunto las fotos que me pidió la semana pasada.', changes: [],
      meaning: "You're sending the photos they asked for last week." },
    { id: 'pis', at: at(11, 3, 9, 20), ...whatsApp, language: 'ca', time: [17, 13],
      text: 'Gràcies per la teva ajuda amb el pis nou!',
      changes: [reword('per la teva ajuda', 'per ajudar-me', 'Shorter, and how a friend would say it.', { impact: 3, confidence: 7 })],
      meaning: "You're thanking a friend for helping with your new flat." },
    { id: 'llibres', at: at(10, 30, 19, 30), ...chat('sopar', 'Quedar per sopar'), language: 'ca', time: [23, 12], measured: true,
      text: "M'agrada molt els llibres que em vas deixar",
      changes: [fix("M'agrada", "M'agraden", 'The books are what pleases you, so the verb is plural.', { impact: 7, confidence: 10 })],
      meaning: 'You like the books they lent you very much.' },
    { id: 'pelicula', at: at(10, 30, 17, 4), ...whatsApp, language: 'es', time: [9, 16],
      text: 'A qué hora empieza la pelicula?',
      changes: [
        fix('A qué', '¿A qué', 'A question opens with ¿.', { impact: 3, confidence: 10 }),
        fix('pelicula', 'película', 'Stress on the third syllable from the end is always written.', { impact: 4, confidence: 10 }),
      ],
      meaning: "You're asking what time the film starts." },
    { id: 'projecte', at: at(10, 26, 10, 35), ...gmail, language: 'ca', time: [31, 15],
      text: 'Quedem dijous per parlar del projecte? Tinc lliure la tarda.',
      changes: [reword('Tinc lliure la tarda', 'Tinc la tarda lliure', 'The more common order.', { impact: 2, confidence: 7 })],
      meaning: "You're suggesting Thursday to talk about the project." },
  ];

  /** Notes, newest first. Checks made in a note aren't saved in History. */
  LZ.data.notes = [
    { id: 'pis', at: at(11, 17, 12, 5), text: "Hola Marta! He trobat un pis que m'agrada molt, però es una mica car. Vols venir a veure'l dissabte a la matí?" },
    { id: 'visita', at: at(11, 16, 18, 10), text: 'Buenas tardes, quería preguntar si el departamento todavía está disponible. ¿Puedo verlo en la fin de semana?' },
    { id: 'sopar', at: at(11, 14, 10, 40), text: 'Per al sopar de dissabte\nDues barres de pa\nTomàquets\nFormatge de cabra\nVi negre' },
    { id: 'cumple', at: at(11, 10, 8, 15), text: '¡Feliz cumpleaños, Diego! Espero que la pasas muy bien hoy.' },
    { id: 'hora', at: at(11, 5, 9, 30), text: 'Bon dia, voldria demanar hora per a la setmana que ve. Qualsevol tarda em va bé.' },
    { id: 'casero', at: at(10, 28, 20, 20), text: 'Preguntas para el casero\n¿El internet está incluido?\n¿Puedo pintar la sala?\n¿Cuándo se paga la renta?' },
  ];

  /** What a check of those notes, and of the first start's sample, says. A note without an entry is clean. */
  const noteChecks = {
    sample: { language: 'ca', text: 'Bon dia! Com estas amb la pluja?',
      changes: [fix('estas', 'estàs', 'Estàs has its accent when it comes from estar.', { impact: 4, confidence: 10 })],
      meaning: "You're saying good morning and asking how they are in the rain." },
    pis: { language: 'ca', text: LZ.data.notes[0].text,
      changes: [
        fix('es', 'és', 'The verb és has an accent. Without it, es is a pronoun.', { impact: 5, confidence: 10 }),
        fix('a la', 'al', 'Matí is masculine, and a + el is al.', { impact: 6, confidence: 10 }),
        reword('Vols venir', "M'acompanyes", 'How a friend would ask you to come along to see a flat.', { impact: 3, confidence: 7 }),
      ],
      meaning: "You've found a flat you like a lot, though it's a bit expensive, and you're asking Marta to come and see it on Saturday morning.",
      assumptions: [{ about: 'When', assumed: 'This coming Saturday', words: 'dissabte', alternatives: ['Another Saturday'] }],
      landing: landing('lands_well', 'Warm and excited.', 5, 3, 2, ['Hola Marta!'], ['Suggesting a time makes it easier to answer.']) },
    visita: { language: 'es', text: LZ.data.notes[1].text,
      changes: [fix('en la', 'el', 'Fin de semana is masculine, and a day or a weekend takes no en.', { impact: 6 })],
      meaning: "You're asking if the flat is still available and if you can see it this weekend.",
      landing: landing('lands_well', 'Polite and clear.', 3, 3, 4, ['quería preguntar']) },
    cumple: { language: 'es', text: LZ.data.notes[3].text,
      changes: [fix('pasas', 'pases', 'After espero que, the verb goes in the subjunctive.', { impact: 7, confidence: 10 })],
      meaning: "You're wishing Diego a happy birthday." },
    hora: { language: 'ca', text: LZ.data.notes[4].text, meaning: "You're asking for an appointment next week, any afternoon.",
      landing: landing('lands_well', 'Polite and flexible.', 3, 3, 4, ['voldria demanar hora']) },
    sopar: { language: 'ca', text: LZ.data.notes[2].text, meaning: 'A shopping list for dinner on Saturday.' },
    casero: { language: 'es', text: LZ.data.notes[5].text, meaning: 'Three questions for your landlord: internet, painting and the rent.' },
  };

  /** Phrases saved with the star on a change, or typed in. */
  LZ.data.phrases = [
    { id: 'tengas', phrase: 'tengas', replaced: 'tienes', meaning: 'After cuando, something still to come takes the subjunctive.', language: 'es', source: 'fix', app: 'Gmail', check: 'informe', at: at(11, 17, 11, 26) },
    { id: 'dubte', phrase: 'cap dubte', replaced: 'alguna pregunta', meaning: 'The usual way to close a work email. Cap is natural after si.', language: 'ca', source: 'rewording', app: 'Gmail', check: 'pressupost', at: at(11, 16, 17, 13) },
    { id: 'pendiente', phrase: 'Quedo al pendiente', replaced: 'Espero escuchar de ustedes pronto', meaning: 'The usual way to close a work email in Mexico.', language: 'es', source: 'rewording', app: 'Gmail', check: 'reunion', at: at(11, 13, 16, 46) },
    { id: 'puguis', phrase: 'puguis', replaced: 'pots', meaning: 'After quan, something still to come takes the subjunctive.', language: 'ca', source: 'fix', app: 'WhatsApp', check: 'trucar', at: at(11, 12, 19, 9) },
    { id: 'vez', phrase: 'vez', replaced: 'tiempo', meaning: 'A time that something happens is vez.', language: 'es', source: 'fix', app: 'WhatsApp', check: 'pagar', at: at(11, 11, 20, 41) },
    { id: 'fatard', phrase: "Se'm fa tard", replaced: null, meaning: "It's getting late for me. A soft way to leave.", language: 'ca', source: 'manual', app: null, check: null, at: at(11, 8, 22, 15) },
    { id: 'padre', phrase: '¡Qué padre!', replaced: null, meaning: 'How cool! Between friends.', language: 'es', source: 'manual', app: null, check: null, at: at(11, 4, 13, 50) },
    { id: 'agraden', phrase: "M'agraden", replaced: "M'agrada", meaning: 'The books are what pleases you, so the verb is plural.', language: 'ca', source: 'fix', app: null, check: 'llibres', at: at(10, 30, 19, 31) },
  ];

  // ---- What the app's own formatters say (ui/components/Dates.kt, ui/history/HistoryLabels.kt, AppLabels.kt) ----

  const part = (options) => new Intl.DateTimeFormat('en-US', options);
  const dayOf = (time) => new Date(time).setHours(0, 0, 0, 0);
  const daysAgo = (time) => Math.round((dayOf(LZ.now) - dayOf(time)) / 86_400_000);
  const time = (when) => part({ hour: 'numeric', minute: '2-digit' }).format(when).replace(/\s/g, ' ');
  const shortDate = (when) => part({ month: 'short', day: 'numeric',
    ...(new Date(when).getFullYear() === new Date(LZ.now).getFullYear() ? {} : { year: 'numeric' }) }).format(when);

  LZ.dates = {
    time, shortDate,
    /** "Today", "Yesterday", "Nov 3": a day's header in History. */
    day: (when) => ({ 0: LZ.s('lab_history_flat_today'), 1: LZ.s('lab_history_flat_yesterday') })[daysAgo(when)] ?? shortDate(when),
    /** "Today, 1:42 PM", "Nov 3, 12:00 PM": the header of a saved check. */
    relative: (when) => ({ 0: LZ.s('date_today', time(when)), 1: LZ.s('date_yesterday', time(when)) })[daysAgo(when)]
      ?? LZ.s('date_and_time', shortDate(when), time(when)),
    /** "24 s", "1 min 6 s". */
    duration: (seconds) => seconds < 60 ? LZ.s('lab_time_spent_seconds', seconds)
      : seconds % 60 === 0 ? LZ.s('lab_time_spent_minutes', seconds / 60)
      : LZ.s('lab_time_spent_minutes_seconds', Math.floor(seconds / 60), seconds % 60),
  };

  const join = (parts) => parts.filter(Boolean).join(LZ.s('status_separator'));
  const count = (check, kind) => check.changes.filter((change) => change.kind === kind).length;

  /** A change without the words both sides share at its ends, as the app keeps it: "en la" to "a la" is en to a. */
  const narrow = (change) => {
    const words = (text) => text.match(/[\p{L}\p{M}\p{N}'’·-]+|\s+|./gu) ?? [];
    const [from, to] = [words(change.from), words(change.to)];
    let lead = 0;
    while (lead < from.length && lead < to.length && from[lead] === to[lead]) lead++;
    let tail = 0;
    while (tail < from.length - lead && tail < to.length - lead && from.at(-1 - tail) === to.at(-1 - tail)) tail++;
    const middle = (tokens) => tokens.slice(lead, tokens.length - tail).join('');
    return { ...change, from: middle(from), to: middle(to), start: change.start + from.slice(0, lead).join('').length };
  };
  /** The changes with their place in the text. */
  const place = (check) => {
    let after = 0;
    return check.changes.map((change) => {
      const start = change.start ?? check.text.indexOf(change.from, after);
      after = start + change.from.length;
      const placed = narrow({ ...change, start });
      return { ...placed, end: placed.start + placed.from.length };
    });
  };
  /** What was put back: as saved, or the text with what the writer accepted in it. */
  const finalText = (check) => check.final ?? place(check).filter((change) => change.decision === 'accepted').reverse()
    .reduce((text, { start, end, to }) => text.slice(0, start) + to + text.slice(end), check.text);

  // ---- The three stores ----

  const known = new Set(LZ.data.saved.map((check) => check.id));
  const store = (key) => ({
    all: () => LZ.store.get(key, LZ.data[key]),
    get: (id) => LZ.store.get(key, LZ.data[key]).find((item) => item.id === id) ?? null,
    add(item) { known.add(item.id); LZ.store.set({ [key]: [item, ...this.all().filter((other) => other.id !== item.id)].sort((a, b) => b.at - a.at) }); },
    remove(id) {
      const removed = this.get(id);
      if (removed) LZ.store.set({ [key]: this.all().filter((item) => item.id !== id) });
      return removed;
    },
  });

  LZ.saved = Object.assign(store('saved'), {
    place, finalText,
    /** History's source filter, kept while a check opened from the list is on screen: 'all', 'chat' or an app's name. */
    filter: 'all',
    /** How many checks a page of History holds. */
    PAGE: 25,
    find(id) {
      const found = this.get(id);
      if (found || known.has(id)) return found;
      // A link from another area's own samples: always the same check for the same id.
      const withChanges = this.all().filter((check) => check.changes.length > 1);
      const pick = [...String(id)].reduce((sum, letter) => sum + letter.charCodeAt(0), 0);
      return withChanges[pick % withChanges.length] ?? this.all()[0] ?? null;
    },
    sourceLabel: (check) => check.origin !== 'chat' ? check.app
      : check.chat?.title ? LZ.s('lab_history_flat_chat_source', check.chat.title) : LZ.s('lab_chat_origin_chat'),
    languageLabel(check) {
      if (!check.language) return LZ.s('language_unknown');
      const name = LZ.language(check.language).english;
      return check.detected ? LZ.s('language_auto_detected', name) : name;
    },
    statusLine(check) {
      const fixes = check.fixes ?? count(check, 'fix');
      const rewordings = check.rewordings ?? count(check, 'natural');
      const taken = check.taken ?? check.changes.filter((change) => change.decision === 'accepted').length;
      if (check.status === 'unclear') return LZ.s('meaning_unclear');
      if (check.status === 'wrong_language') return LZ.s('wrong_language_status');
      if (fixes + rewordings === 0) return LZ.s(check.status === null ? 'no_result' : 'no_changes');
      return join([
        fixes && LZ.plural('fix_count', fixes), rewordings && LZ.plural('rewording_count', rewordings),
        taken && LZ.plural('accepted_count', taken),
      ]);
    },
    timeLine(check) {
      if (!check.time) return null;
      const [writing, reviewing] = check.time.map((seconds) => seconds !== null && LZ.dates.duration(seconds));
      return LZ.s(!reviewing ? 'lab_time_spent_message_estimated_untimed' : check.measured ? 'lab_time_spent_message' : 'lab_time_spent_message_estimated', writing, reviewing);
    },
    join,
  });

  LZ.notes = Object.assign(store('notes'), {
    SAMPLE: noteChecks.sample.text,
    newId: () => `note-${(LZ.notes.made = (LZ.notes.made ?? 0) + 1)}`,
    /** The note the app opens to: the one opened last, else the newest; null with no notes. */
    current: () => LZ.notes.get(LZ.store.get('noteOpen', null))?.id ?? LZ.notes.all()[0]?.id ?? null,
    /** Gives the check card its answers to these notes, once card.js and data-card.js are there. */
    prepareChecks() {
      if (LZ.data.checks['note-pis']) return;
      const own = Object.entries(noteChecks).map(([id, { changes = [], ...check }]) =>
        [`note-${id}`, LZ.card.make({ id: `note-${id}`, ...check, changes: changes.map(({ decision, ...change }) => change) })]);
      Object.assign(LZ.data.checks, Object.fromEntries(own));
      const slips = Object.values(noteChecks).flatMap(({ language, changes = [] }) => changes.filter(({ kind, from }) => kind === 'fix' && !['es', 'a la'].includes(from))
        .map(({ from, to, why, impact, confidence }) => ({ language, from, to, why, impact, confidence, lesson: null })));
      LZ.data.slips.push(...slips, { ...slips[0], from: 'es una', to: 'és una', why: noteChecks.pis.changes[0].why }, { ...slips[0], from: 'a la matí', to: 'al matí', why: noteChecks.pis.changes[1].why });
    },
    /** The first line with something on it, or the title of a note from the old Writing pad, cut at 60. */
    label(note) {
      const line = note.title || (note.text.split('\n').map((it) => it.trim()).find(Boolean) ?? '');
      return line.length <= 60 ? line : `${line.slice(0, 60).trimEnd()}…`;
    },
  });

  const same = (a, b) => a.phrase === b.phrase && (a.replaced ?? '') === (b.replaced ?? '') && a.language === b.language;
  let unstarred = [];
  LZ.phrases = Object.assign(store('phrases'), {
    has(phrase) { return this.all().some((other) => same(other, phrase)); },
    /** The star on a change: saves it, or takes it out again. Tapped once more, the same phrase is back, as it was. */
    toggle(phrase) {
      const saved = this.all().find((other) => same(other, phrase));
      if (saved) {
        this.remove(saved.id);
        unstarred = [...unstarred.filter((other) => !same(other, phrase)), saved];
      } else this.add(unstarred.find((other) => same(other, phrase)) ?? { id: `phrase-${this.all().length}-${phrase.phrase}`, at: LZ.now, ...phrase });
    },
  });

  // ---- Swipe a row toward the start to delete it (SwipeToDelete in ui/history/RecentSection.kt) ----

  const THRESHOLD = 56;
  /** Handlers for the row's own element. A tap still opens the row. */
  LZ.swipe = (onDelete) => {
    let start = null;
    let moved = 0;
    let dragging = false;
    const settle = (row, to, then) => {
      row.style.transition = 'transform var(--m-expand) var(--ease)';
      row.style.transform = to;
      setTimeout(() => { row.style.transition = ''; row.style.transform = ''; then?.(); }, LZ.motion.EXPAND_MILLIS);
    };
    const release = (event) => {
      if (start === null) return;
      start = null;
      if (!dragging) return;
      const row = event.currentTarget;
      if (event.type === 'pointerup' && -moved > THRESHOLD) settle(row, 'translateX(-100%)', onDelete);
      else settle(row, 'translateX(0)');
    };
    return {
      down(event) { start = { x: event.clientX, y: event.clientY }; moved = 0; dragging = false; },
      move(event) {
        if (start === null) return;
        const x = event.clientX - start.x;
        if (!dragging && (x > -8 || Math.abs(event.clientY - start.y) > -x)) return;
        if (!dragging) event.currentTarget.setPointerCapture(event.pointerId);
        dragging = true;
        moved = Math.min(0, x);
        event.currentTarget.style.transform = `translateX(${moved}px)`;
      },
      release,
      /** A drag isn't a tap. */
      click(event) { if (dragging) { event.preventDefault(); event.stopPropagation(); dragging = false; } },
      key(event) { if (event.key === 'Delete') onDelete(); },
    };
  };
})();
