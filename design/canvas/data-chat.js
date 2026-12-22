// Chat's conversations, and what the partner answers. Built like core/chat/ChatModel.kt; the wording of the partner and
// the writer is sample content, the composer's placeholders and the greetings are the app's own (KeyboardLanguage.kt,
// ChatStart.kt).
//
//   LZ.chat.all()                every conversation, newest first (LZ.store 'conversations' once something changed)
//   LZ.chat.get(id)              one of them
//   LZ.chat.create(who)          starts one in the app's language, and returns its id
//   LZ.chat.current(language)    the one the app opens to, or null
//   LZ.data.chatDraft            what the composer holds in the conversation the writer left last
(() => {
  const LZ = (window.LZ ??= {});
  LZ.data ??= {};
  LZ.now ??= new Date(2026, 10, 17, 14, 20).getTime();
  const at = (month, day, hour, minute) => new Date(2026, month - 1, day, hour, minute).getTime();

  /** The partner's. older: saved without a translation, so the first tap asks for one. */
  const said = (time, text, translation, older = null) => ({ mine: false, at: time, text, translation: older ? null : translation, older: older && { translation, notes: older } });
  /** The writer's. raw: as typed; changes: the ones accepted; time: seconds [writing, reviewing]; session: its check in History. */
  const wrote = (time, raw, { check = 'looks_good', changes = [], text = raw, ...rest } = {}) =>
    ({ mine: true, at: time, raw, text, changes, check: changes.length ? 'corrected' : check, ...rest });
  const fix = (from, to, why) => ({ kind: 'fix', from, to, why });
  const reword = (from, to, why) => ({ kind: 'natural', from, to, why });

  const conversations = [
    { id: 'platja', title: 'Platja diumenge', language: 'ca', persona: null, messages: [
      said(at(11, 15, 10, 58), 'Bon diumenge! Tens plans per a la setmana que ve?', 'Happy Sunday! Do you have plans for next week?'),
      wrote(at(11, 15, 11, 2), 'Vull anar a la playa amb la meva germana', { text: 'Vull anar a la platja amb la meva germana',
        changes: [fix('playa', 'platja', 'Playa is the Spanish word.')], time: [19, 14], session: 'germana' }),
      said(at(11, 15, 11, 3), 'A la platja al novembre? Quina valentia! Quin dia hi aneu?', 'To the beach in November? How brave! What day are you going?'),
      wrote(at(11, 15, 11, 5), 'Diumenge que ve, si fa sol.', { time: [9, 1] }),
      said(at(11, 15, 11, 6), 'Ha estat un novembre molt suau. I què hi fareu, caminar o menjar-hi?', "It's been a very mild November. And what will you do there, walk or eat?"),
      wrote(at(11, 15, 11, 9), 'Les dues coses! Primer caminar i després fer un pícnic.', { time: [16, 1] }),
      said(at(11, 15, 11, 10), "Un pícnic a la sorra, m'encanta! Què hi portareu?", 'A picnic on the sand, I love it! What will you bring?'),
      wrote(at(11, 16, 12, 20), 'He anat a comprar pa i formatge per el pícnic', { text: 'He anat a comprar pa i formatge per al pícnic',
        changes: [fix('per el', 'per al', 'What something is for takes per a, and a + el is al.')], time: [29, 12], session: 'picnic' }),
      said(at(11, 16, 12, 21), 'Pa i formatge, un clàssic. I per beure?', 'Bread and cheese, a classic. And to drink?'),
      wrote(at(11, 16, 12, 24), 'La meva germana porta vi. Jo porto aigua i suc.', { time: [15, 1] }),
      said(at(11, 16, 12, 25), 'Perfecte. Vigileu amb el vent, que a la tardor en fa molt.', "Perfect. Watch out for the wind, there's a lot of it in autumn."),
      wrote(at(11, 17, 13, 38), 'Tens raó. Portaré una manta per no tenir molt fred.', { text: 'Tens raó. Portaré una manta per no passar fred.',
        changes: [reword('no tenir molt fred', 'no passar fred', "The usual way to say you don't want to be cold.")], time: [26, 18] }),
      said(at(11, 17, 13, 39), 'Bona idea! I com hi aneu, en tren o en cotxe?', 'Good idea! And how are you getting there, by train or by car?'),
      wrote(at(11, 17, 13, 44), 'En tren. El cotxe de la meva germana és al taller.', { check: 'as_written', time: [17, 9] }),
      said(at(11, 17, 13, 46), 'Millor, així no cal buscar aparcament! A quina hora sortiu?', 'Even better, no need to look for parking! What time are you leaving?'),
    ], next: [
      ["Quin son! Però val la pena, a primera hora no hi ha ningú. I a quina hora torneu?", "So early! But it's worth it, there's nobody there first thing. And what time are you coming back?"],
      ["Que bé. Fes una foto del mar i me l'ensenyes!", 'Lovely. Take a photo of the sea and show me!'],
      ["Jo a la tardor prefereixo la muntanya. Tu ets més de mar o de muntanya?", 'In autumn I prefer the mountains. Are you more of a sea or a mountain person?'],
      ["T'entenc. I quin és el lloc de Catalunya que més t'agrada?", 'I get it. And which place in Catalonia do you like best?'],
    ] },
    { id: 'weekend', title: 'Weekend plans', language: 'es', persona: null, messages: [
      said(at(11, 17, 9, 41), '¡Buenos días! ¿Qué hiciste ayer?', 'Good morning! What did you do yesterday?'),
      wrote(at(11, 17, 9, 48), 'Ayer yo fui al cine con mis amigo', { text: 'Ayer yo fui al cine con mis amigos',
        changes: [fix('amigo', 'amigos', 'Plural, to agree with mis.')], time: [41, 35], session: 'cine' }),
      said(at(11, 17, 9, 49), '¡Qué padre! ¿Qué película vieron?', 'How cool! What movie did you see?'),
      wrote(at(11, 17, 9, 52), 'Una comedia mexicana. Me reí mucho.', { time: [12, 1] }),
      said(at(11, 17, 9, 53), '¡Eso está muy bien! ¿Y el fin de semana qué vas a hacer?', "That's great! And what are you doing this weekend?"),
    ], next: [
      ['Suena muy bien. ¿Vas con alguien o vas por tu cuenta?', 'Sounds great. Are you going with someone or on your own?'],
      ['¡Órale! Yo creo que me quedo en casa a cocinar.', "Nice! I think I'll stay home and cook."],
      ['Unos chilaquiles, seguro. ¿Tú qué sabes cocinar?', 'Chilaquiles, for sure. What can you cook?'],
    ] },
    { id: 'caldera', title: 'La caldera', language: 'ca', persona: 'Jordi, my landlord', messages: [
      said(at(11, 13, 10, 5), "Bon dia. M'han dit que té un problema amb la caldera. Què passa exactament?", 'Good morning. I hear you have a problem with the boiler. What exactly is wrong?'),
      wrote(at(11, 13, 10, 9), 'Bon dia, Jordi. No hi ha aigua calenta des de ahir.', { text: "Bon dia, Jordi. No hi ha aigua calenta des d'ahir.",
        changes: [fix('de ahir', "d'ahir", 'De becomes d’ before a vowel.')], time: [33, 11] }),
      said(at(11, 13, 10, 10), 'Ho sento molt. Pot mirar si el llum de la caldera està encès?', "I'm very sorry. Could you check whether the light on the boiler is on?"),
      wrote(at(11, 13, 10, 14), 'Sí, però és vermell. Vol que li enviï una foto?', { time: [21, 1] }),
      said(at(11, 13, 10, 15), 'Sí, si us plau. Dilluns al matí li envio un tècnic. Li va bé a les nou?', "Yes, please. I'll send a technician on Monday morning. Does nine work for you?"),
      wrote(at(11, 13, 10, 17), 'Perfecte, moltes gràcies. A les nou seré a casa.', { time: [18, 1] }),
      said(at(11, 13, 10, 18), "D'acord. Que vagi bé!", 'All right. Take care!'),
    ], next: [
      ["Gràcies per avisar-me. Ho parlo amb el tècnic i li dic alguna cosa.", "Thanks for letting me know. I'll talk to the technician and get back to you."],
      ["Cap problema. Necessita res més?", 'No problem. Do you need anything else?'],
      ["Entesos. Truqui'm quan vulgui.", 'Understood. Call me whenever you like.'],
    ] },
    { id: 'jefa', title: 'Daniela, my manager', language: 'es', persona: 'Daniela, my manager', messages: [
      said(at(11, 12, 9, 30), 'Buenos días. ¿Ya está lista la presentación del jueves?', "Good morning. Is Thursday's presentation ready?"),
      wrote(at(11, 12, 9, 36), 'Casi. Me falta revisar los números y te mando.', { text: 'Casi. Me falta revisar los números y te la mando.',
        changes: [fix('te mando', 'te la mando', 'Say what you’re sending: la, for la presentación.')], time: [24, 13] }),
      said(at(11, 12, 9, 37), 'Perfecto. ¿Puede ser hoy antes de las seis?', 'Perfect. Could it be today before six?'),
      wrote(at(11, 12, 9, 40), 'Sí, claro. A las cinco la tienes.', { time: [11, 1] }),
      said(at(11, 12, 9, 41), 'Gracias. Avísame si necesitas que invite a alguien más a la junta.', 'Thanks. Let me know if you need me to invite anyone else to the meeting.'),
    ], next: [
      ['Muy bien. Lo vemos mañana en la oficina.', "Very good. We'll look at it tomorrow at the office."],
      ['De acuerdo. ¿Necesitas algo más de mi parte?', 'Agreed. Do you need anything else from me?'],
      ['Gracias por avisarme. Quedo al pendiente.', "Thanks for letting me know. I'll wait to hear from you."],
    ] },
    { id: 'sopar', title: 'Quedar per sopar', language: 'ca', persona: null, messages: [
      said(at(10, 30, 19, 24), 'Ei! Com va? Has llegit alguna cosa bona últimament?', "Hey! How's it going? Have you read anything good lately?", []),
      wrote(at(10, 30, 19, 30), "M'agrada molt els llibres que em vas deixar", { text: "M'agraden molt els llibres que em vas deixar",
        changes: [fix("M'agrada", "M'agraden", 'The books are what pleases you, so the verb is plural.')], time: [23, 12], session: 'llibres' }),
      said(at(10, 30, 19, 31), "Me n'alegro! Quan els acabis, quedem per sopar i m'ho expliques.", "I'm glad! When you finish them, let's meet for dinner and you can tell me all about it.",
        ["Me n'alegro: I'm glad about it. En stands for what you were told."]),
      wrote(at(10, 30, 19, 34), 'Perfecte! Podem anar a un restaurant o cuinem a casa.', { time: [20, 1] }),
      said(at(10, 30, 19, 35), 'Tu què prefereixes? Jo aquest mes no tinc gaires diners, ha, ha.', "Which do you prefer? I don't have much money this month, ha ha.", []),
      wrote(at(11, 11, 13, 5), 'Prefereixo sopar a casa perquè demà treballo', { time: [18, 5], session: 'sopar' }),
      said(at(11, 11, 13, 6), "Cap problema. Fem alguna cosa senzilla i acabem d'hora.", "No problem. We'll make something simple and finish early.",
        ["d'hora: early. The opposite is tard."]),
    ], next: [
      ["Molt bé! Porto postres. T'agrada la crema catalana?", 'Great! I’ll bring dessert. Do you like crema catalana?'],
      ["D'acord, doncs a les nou a casa teva.", 'All right, then nine at your place.'],
      ["Fins aviat! Si necessites res, em dius.", 'See you soon! If you need anything, tell me.'],
    ] },
    { id: 'coche', title: 'El coche nuevo', language: 'es', persona: null, messages: [
      said(at(11, 5, 8, 48), '¡Hola! ¿Ya compraste el coche?', 'Hi! Did you buy the car yet?'),
      wrote(at(11, 5, 8, 50), 'Todavía no. Primero necesito la licencia.', { time: [14, 1] }),
      said(at(11, 5, 8, 51), '¡Claro! ¿Y cómo vas con eso?', "Of course! And how's that going?"),
      wrote(at(11, 5, 8, 55), 'Tengo que estudiar para el examen de manejar', { text: 'Tengo que estudiar para el examen de manejo',
        changes: [fix('de manejar', 'de manejo', 'The driving test is el examen de manejo.')], time: [21, 10], session: 'manejo' }),
    ], next: [
      ['¡Mucha suerte! ¿Cuándo es el examen?', 'Good luck! When is the test?'],
      ['Ya casi. Yo lo pasé a la segunda, así que no te preocupes.', "Almost there. I passed on my second try, so don't worry."],
      ['¿Y qué coche te gusta?', 'And what car do you like?'],
    ] },
  ];
  LZ.data.conversations = conversations.map((conversation) => ({ next: [], ...conversation,
    messages: conversation.messages.map((message, index) => ({ id: `${conversation.id}-${index + 1}`, ...message })) }));

  /** In the conversation the writer left last: what they were typing. The app keeps it until another one opens. */
  LZ.data.chatDraft = { id: 'platja', text: 'Agafem el tren a las nou. Tinc que llevar-me molt aviat!' };

  /** Its check, as the samples in data-card.js. */
  const DRAFT_CHECK = {
    id: 'ca-tren', language: 'ca', text: LZ.data.chatDraft.text,
    changes: [
      { kind: 'fix', from: 'las', to: 'les', why: '“Las” is the Spanish article. In Catalan it’s “les”.', confidence: 10, impact: 5, lesson: 'ca-articles' },
      { kind: 'fix', from: 'Tinc que', to: 'He de', why: 'Obligation is “haver de” in Catalan.', confidence: 10, impact: 8, lesson: 'ca-haver-de' },
      { kind: 'natural', from: 'llevar-me molt aviat', to: 'matinar molt', why: 'Catalan has a verb for getting up early.', confidence: 8, impact: 3 }],
    meaning: 'We’re catching the train at nine. I have to get up really early!',
    landing: {
      text: 'Agafem el tren a les nou. He de llevar-me molt aviat!',
      overall: 'lands_well', summary: 'friendly, lively', warmth: 4, directness: 3, formality: 1, drivers: ['molt aviat!'], notes: [],
    },
  };
  /** Everyday words Catalan has, those it shares with Spanish among them, so a message in it is taken for what it is. */
  const CATALAN = ['el', 'la', 'al', 'del', 'que', 'en', 'me', 'te', 'es', 'nos', 'lo', 'no', 'si', 'sí', 'per', 'però', 'més', 'meva', 'meu', 'aquest',
    'aquesta', 'jo', 'a', 'de', 'd', 'l', 'm', 't', 's', 'n', 'fem', 'anem', 'és', 'són', 'està', 'estic', 'vull', 'puc', 'clar', 'vaig', 'cap', 'tot', 'nit',
    'tarda', 'matí', 'ja', 'on', 'quan', 'com', 'qui', 'estem', 'tinc', 'tenim', 'agrada', 'també', 'fins', 'sempre', 'tren', 'agafem', 'nou', 'hola', 'gràcies'];

  /** For a conversation with no answers of its own left: [answer, its translation]. */
  const ANSWERS = {
    ca: [
      ["Que bé! Explica-me'n més.", 'Great! Tell me more.'],
      ['Ah, sí? I com va anar?', 'Oh, really? How did it go?'],
      ["M'agrada la idea. Ho fas sovint?", 'I like the idea. Do you do it often?'],
      ["Ja t'entenc. I què faràs ara?", 'I get it. And what will you do now?'],
      ['Clar! Jo faria el mateix. I demà tens gaire feina?', "Of course! I'd do the same. And do you have much work tomorrow?"],
      ['Ha, ha, molt bo! I el cap de setmana, descanses una mica?', 'Ha ha, very good! And do you get some rest at the weekend?'],
    ],
    es: [
      ['¡Qué padre! Cuéntame más.', 'How cool! Tell me more.'],
      ['¿En serio? ¿Y cómo te fue?', 'Really? And how did it go?'],
      ['Me gusta la idea. ¿Lo haces seguido?', 'I like the idea. Do you do it often?'],
      ['Te entiendo. ¿Y ahora qué vas a hacer?', 'I get it. And what are you going to do now?'],
      ['¡Claro! Yo haría lo mismo. Oye, ¿y mañana tienes mucho trabajo?', "Of course! I'd do the same. Hey, do you have a lot of work tomorrow?"],
      ['Jaja, ¡muy bueno! ¿Y el fin de semana descansas un poco?', 'Ha ha, very good! And do you get some rest at the weekend?'],
    ],
    other: [["That's great! Tell me more.", null], ['Really? How did it go?', null], ['I get it. And what will you do now?', null]],
  };
  /** The partner writes first. The first of each is the app's own greeting (ChatStart.fallbackOpener). */
  const OPENERS = {
    ca: [['Hola! Què tal el dia?', "Hi! How's your day?"], ['Ei! Feia dies que no parlàvem. Com estàs?', "Hey! We hadn't talked in days. How are you?"]],
    es: [['¡Hola! ¿Qué tal tu día?', "Hi! How's your day?"], ['¡Hola! Hace días que no platicamos. ¿Cómo estás?', "Hi! We haven't talked in days. How are you?"]],
  };
  const GREETINGS = {
    en: 'Hello! How is your day going?', fr: 'Bonjour ! Comment se passe ta journée ?', de: 'Hallo! Wie läuft dein Tag?',
    it: 'Ciao! Come va la giornata?', pt: 'Olá! Como está a correr o teu dia?', nl: 'Hoi! Hoe gaat je dag?',
    gl: 'Ola! Que tal o día?', eu: 'Kaixo! Zer moduz eguna?',
  };

  /** KeyboardLanguage.composerPlaceholder: "Write a message" in the conversation's language. */
  const PLACEHOLDERS = {
    af: "Skryf 'n boodskap", ar: 'اكتب رسالة', bg: 'Напиши съобщение', bn: 'বার্তা লেখো', bs: 'Napiši poruku', ca: 'Escriu un missatge',
    cs: 'Napiš zprávu', cy: 'Ysgrifenna neges', da: 'Skriv en besked', de: 'Schreib eine Nachricht', el: 'Γράψε ένα μήνυμα',
    en: 'Write a message', eo: 'Skribu mesaĝon', es: 'Escribe un mensaje', et: 'Kirjuta sõnum', eu: 'Idatzi mezu bat', fa: 'یک پیام بنویس',
    fi: 'Kirjoita viesti', fr: 'Écris un message', ga: 'Scríobh teachtaireacht', gl: 'Escribe unha mensaxe', he: 'כתיבת הודעה',
    hi: 'संदेश लिखो', hr: 'Napiši poruku', hu: 'Írj egy üzenetet', id: 'Tulis pesan', is: 'Skrifaðu skilaboð', it: 'Scrivi un messaggio',
    ja: 'メッセージを入力', ko: '메시지 입력', lt: 'Parašyk žinutę', lv: 'Uzraksti ziņu', mk: 'Напиши порака', ms: 'Tulis mesej',
    nb: 'Skriv en melding', nl: 'Schrijf een bericht', no: 'Skriv en melding', pl: 'Napisz wiadomość', pt: 'Escreve uma mensagem',
    ro: 'Scrie un mesaj', ru: 'Напиши сообщение', sk: 'Napíš správu', sl: 'Napiši sporočilo', sq: 'Shkruaj një mesazh', sr: 'Напиши поруку',
    sv: 'Skriv ett meddelande', sw: 'Andika ujumbe', th: 'พิมพ์ข้อความ', tl: 'Magsulat ng mensahe', tr: 'Bir mesaj yaz',
    uk: 'Напиши повідомлення', ur: 'پیغام لکھو', vi: 'Viết tin nhắn', zh: '输入消息',
  };

  const RESUME_WITHIN = 6 * 60 * 60 * 1000;
  const updatedAt = (conversation) => conversation.messages.at(-1)?.at ?? conversation.createdAt;
  const spoken = (conversation) => conversation.messages.some((message) => message.mine);
  const save = (conversations) => LZ.store.set({ conversations });
  let made = 0;
  /** The app's clock starts at LZ.now and runs. */
  const clock = () => LZ.now + performance.now();

  const chat = (LZ.chat = {
    updatedAt, clock,
    /**
     * The conversation opened last, and how it was left: { id, text, kept }. It stays in the list before the writer has said
     * anything; others without a word of theirs don't.
     */
    open: LZ.data.chatDraft,
    /** The list showing stops an answer on its way: "No reply yet" when the writer returns. */
    stopAnswer() { if (chat.open.kept) chat.open.kept.replying = false; },
    all: () => LZ.store.get('conversations', LZ.data.conversations)
      .filter((it) => spoken(it) || it.id === chat.open.id).sort((a, b) => updatedAt(b) - updatedAt(a)),
    get: (id) => LZ.store.get('conversations', LZ.data.conversations).find((it) => it.id === id) ?? null,
    update(id, values) {
      save(LZ.store.get('conversations', LZ.data.conversations).map((it) => (it.id === id ? { ...it, ...values } : it)));
    },
    /** who: who the partner plays, or empty for the usual partner. In the app's language, else the one used last. */
    create(who = '') {
      const persona = who.trim().replace(/\s+/g, ' ') || null;
      const id = `new-${++made}`;
      const language = LZ.store.get('language', null) ?? chat.get(chat.open.id)?.language ?? chat.all()[0]?.language ?? 'es';
      const others = LZ.store.get('conversations', LZ.data.conversations).filter(spoken);
      save([{ id, title: persona ? chat.titleFrom(persona) : '', language, persona, createdAt: clock(), messages: [], next: [] }, ...others]);
      return id;
    },
    /** Its messages, and their checks in History. */
    remove(id) {
      const gone = chat.get(id);
      if (!gone) return;
      chat.forgetChecks(gone.messages);
      save(LZ.store.get('conversations', LZ.data.conversations).filter((it) => it.id !== id));
    },
    forgetChecks: (messages) => messages.forEach((message) => { if (message.session) LZ.saved?.remove(message.session); }),
    /** What the app opens to: the latest while it's still going, else none. */
    current(language) {
      const latest = chat.all().find((it) => !language || it.language === language);
      return latest && (!spoken(latest) || LZ.now - updatedAt(latest) < RESUME_WITHIN) ? latest.id : null;
    },
    /** deriveTitle: the first line, cut at a word near 40. */
    titleFrom(text, max = 40) {
      const line = text.split('\n').map((it) => it.trim()).find(Boolean) ?? '';
      if (line.length <= max) return line;
      const cut = line.slice(0, max);
      const space = cut.lastIndexOf(' ');
      return `${(space >= max / 2 ? cut.slice(0, space) : cut).replace(/[ ,;:]+$/, '')}…`;
    },
    opener(conversation, turn = 0) {
      const own = OPENERS[conversation.language];
      return own ? own[turn % own.length] : [GREETINGS[conversation.language] ?? GREETINGS.en, null];
    },
    /** The partner's next answer: the conversation's own while there are some, then one for any message. */
    answer(conversation) {
      const answered = conversation.answered ?? 0;
      const own = conversation.next[answered];
      const any = ANSWERS[conversation.language] ?? ANSWERS.other;
      return own ?? any[(answered - conversation.next.length) % any.length];
    },
    placeholder: (language) => PLACEHOLDERS[language] ?? LZ.s('lab_chat_composer_placeholder'),
    /**
     * The check of a message, for CheckCard: null in Catalan and Spanish, which it checks itself from the samples; in any
     * other language, one with nothing to change.
     */
    check(text, language) {
      const { checks, languageWords } = LZ.data;
      checks[DRAFT_CHECK.id] ??= LZ.card.make(DRAFT_CHECK);
      languageWords.ca = [...new Set([...languageWords.ca, ...CATALAN])];
      return ['ca', 'es'].includes(language) ? null : LZ.card.make({ text, language });
    },
    /** How long the partner's answer, or a translation, takes. The app waits for the model; there's no set time. */
    ANSWER_MILLIS: 1600,

    /** Puts an open menu where Material does: under what was pressed, starting at its edge; the other way where there's no room. */
    placeMenu(node, anchor) {
      const phone = node.closest('.phone').getBoundingClientRect();
      const [width, height] = [node.offsetWidth, node.offsetHeight];
      const [start, end] = [anchor.left - phone.left, anchor.right - phone.left];
      const [top, bottom] = [anchor.top - phone.top, anchor.bottom - phone.top];
      const left = start + width <= phone.width ? start : Math.max(0, end - width);
      const below = bottom + height <= phone.height - 48;
      node.style.left = `${left}px`;
      node.style.top = `${below ? bottom : Math.max(48, top - height)}px`;
    },
  });
})();
