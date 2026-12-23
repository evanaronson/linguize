// Sample checks for the check card, by id. The shape is in CHECK_CARD.md; LZ.card.make fills in what a sample leaves
// out and finds each change's place in the text. Other areas add their own: Object.assign(LZ.data.checks, { … }).
(() => {
  const LZ = window.LZ;
  const { make } = LZ.card;

  /* ---- Lessons (Teach me), shared by the changes that teach the same thing ---- */
  LZ.data.lessons = {
    'ca-platja': {
      rule: 'Many Catalan words look close to Spanish but have their own form. “Beach” is “platja” in Catalan and “playa” in Spanish.',
      yours: '“Playa” is the Spanish word. A Catalan reader understands it, but it stands out in a Catalan sentence.',
      examples: [
        { sentence: 'La platja de la Barceloneta és molt llarga.', translation: 'Barceloneta beach is very long.' },
        { sentence: 'Prefereixo la platja a la muntanya.', translation: 'I prefer the beach to the mountains.' },
        { sentence: 'Avui la platja és buida.', translation: 'The beach is empty today.' }],
      trap: 'The sound pulls you to Spanish. When a word ends in -tja in Catalan, Spanish often has a different consonant.',
      quiz: [
        { question: 'Which one is Catalan?', options: ['Anem a la playa.', 'Anem a la platja.'], correct: 1, feedback: '“Platja” is the Catalan word.' },
        { question: 'How do you say “the beach is near”?', options: ['La platja és a prop.', 'El platja és a prop.', 'La playa és a prop.'], correct: 0, feedback: '“Platja” is feminine, so it takes “la”.' }],
    },
    'ca-molta': {
      rule: '“Molt” agrees with the noun after it: molt, molta, molts, moltes. “Gent” is feminine and singular.',
      yours: '“Molt gent” leaves “molt” in the masculine. With “gent” it has to be “molta”.',
      examples: [
        { sentence: 'Hi havia molta gent a la plaça.', translation: 'There were a lot of people in the square.' },
        { sentence: 'Tinc molta feina avui.', translation: 'I have a lot of work today.' },
        { sentence: 'Fa molt fred.', translation: 'It’s very cold.' }],
      trap: 'Before an adjective “molt” never changes: “molt bona”, not “molta bona”.',
      quiz: [
        { question: 'Fill the gap: “Hi ha ___ gent.”', options: ['molt', 'molta', 'moltes'], correct: 1, feedback: '“Gent” is feminine and singular.' },
        { question: 'Which one is right?', options: ['La sopa és molta bona.', 'La sopa és molt bona.'], correct: 1, feedback: 'Before an adjective, “molt” stays the same.' }],
    },
    'ca-futur': {
      rule: 'Catalan says what will happen with the future tense: “tornaré”, “farem”. “Anar a” plus a verb means going somewhere to do it.',
      yours: '“Vaig a tornar-hi” copies Spanish “voy a volver” and English “I’m going to”. For a plan, use “hi tornaré”.',
      examples: [
        { sentence: 'Demà et trucaré.', translation: 'I’ll call you tomorrow.' },
        { sentence: 'Hi anirem dissabte.', translation: 'We’ll go on Saturday.' },
        { sentence: 'Vaig a comprar pa.', translation: 'I’m going out to buy bread.' }],
      trap: '“Vaig tornar” without “a” is the past: “I went back”. One small word changes the time.',
      quiz: [
        { question: 'How do you say “I’ll call you tomorrow”?', options: ['Vaig a trucar-te demà.', 'Demà et trucaré.', 'Vaig trucar-te demà.'], correct: 1, feedback: 'A plan takes the future tense.' },
        { question: 'What does “vaig tornar” mean?', options: ['I went back', 'I’m going to go back'], correct: 0, feedback: '“Vaig” plus a verb, with no “a”, is the past.' }],
    },
    'ca-apuntar-se': {
      rule: '“Apuntar-se a” something means joining in. As a question to friends, “t’hi apuntes?” is the usual “are you in?”.',
      yours: '“Vols venir?” is correct. “T’hi apuntes?” sounds more like a friend inviting a friend.',
      examples: [
        { sentence: 'Anem al cinema, t’hi apuntes?', translation: 'We’re going to the cinema, are you in?' },
        { sentence: 'M’hi apunto!', translation: 'I’m in!' },
        { sentence: 'S’han apuntat a l’excursió.', translation: 'They’ve joined the trip.' }],
      trap: 'Keep “hi”: it stands for the plan. “T’apuntes?” alone sounds unfinished to many speakers.',
      quiz: [
        { question: 'How do you say “I’m in”?', options: ['M’hi apunto.', 'Apunto.', 'Estic dins.'], correct: 0, feedback: '“M’hi apunto” joins the plan.' },
        { question: 'What does “hi” stand for in “t’hi apuntes?”', options: ['The person', 'The plan'], correct: 1, feedback: 'It points back to what you’re inviting them to.' }],
    },
    'ca-subjuntiu': {
      rule: 'When you tell someone to do something, the verb after “que” goes in the subjunctive: “li he dit que vingui”.',
      yours: '“Li he dit que ve” reports a fact: you told them that somebody is coming.',
      examples: [
        { sentence: 'Digue-li que truqui.', translation: 'Tell her to call.' },
        { sentence: 'Els he demanat que esperin.', translation: 'I’ve asked them to wait.' },
        { sentence: 'M’ha dit que ve en tren.', translation: 'She told me she’s coming by train.' }],
      trap: 'Both forms are correct Catalan, so nothing looks wrong. Only the meaning changes.',
      quiz: [
        { question: 'You want him to wait. What did you tell him?', options: ['Li he dit que esperi.', 'Li he dit que espera.'], correct: 0, feedback: 'An order takes the subjunctive, “esperi”.' },
        { question: '“Em diu que plou” means…', options: ['She tells me it’s raining', 'She tells me to rain'], correct: 0, feedback: '“Plou” is a fact, so it isn’t an order.' }],
    },
    'ca-articles': {
      rule: 'Catalan articles are el, la, els, les. The time takes “les”: “a les cinc”.',
      yours: '“Las” is the Spanish article.',
      examples: [
        { sentence: 'Quedem a les vuit.', translation: 'Let’s meet at eight.' },
        { sentence: 'Tanquen a les nou.', translation: 'They close at nine.' },
        { sentence: 'És la una.', translation: 'It’s one o’clock.' }],
      trap: 'One o’clock is singular: “a la una”.',
      quiz: [
        { question: 'How do you say “at six”?', options: ['a las sis', 'a les sis', 'als sis'], correct: 1, feedback: 'Hours are feminine: “les”.' },
        { question: 'And “at one”?', options: ['a les una', 'a la una'], correct: 1, feedback: 'One is singular.' }],
    },
    'ca-accents': {
      rule: 'A written accent marks the stressed vowel and how open it is: “però”, “també”, “gràcies”.',
      yours: 'Without the accent the word is misspelled, even though readers will understand it.',
      examples: [
        { sentence: 'Hi vull anar, però no puc.', translation: 'I want to go, but I can’t.' },
        { sentence: 'Jo també.', translation: 'Me too.' },
        { sentence: 'Moltes gràcies per tot.', translation: 'Thank you so much for everything.' }],
      trap: 'Spanish leans the same accent the other way or leaves it out: “pero”, “gracias”.',
      quiz: [
        { question: 'Which one is Catalan?', options: ['pero', 'però', 'peró'], correct: 1, feedback: 'The open o takes a grave accent.' },
        { question: 'And “thanks”?', options: ['gràcies', 'grácies'], correct: 0, feedback: 'In Catalan, an accent on a is always grave.' }],
    },
    'ca-haver-de': {
      rule: 'Obligation is “haver de” plus a verb: “he de marxar”.',
      yours: '“Tinc que” copies Spanish “tengo que”.',
      examples: [
        { sentence: 'He de treballar.', translation: 'I have to work.' },
        { sentence: 'Hem d’agafar el tren.', translation: 'We have to catch the train.' },
        { sentence: 'Tinc una reunió.', translation: 'I have a meeting.' }],
      trap: '“Tenir” is still right for having things: “tinc temps”.',
      quiz: [
        { question: 'How do you say “I have to go”?', options: ['Tinc que marxar.', 'He de marxar.'], correct: 1, feedback: 'Obligation takes “haver de”.' },
        { question: 'And “we have to eat”?', options: ['Hem de menjar.', 'Tenim que menjar.'], correct: 0, feedback: '“Hem de” is “we have to”.' }],
    },
    'es-contrato': {
      rule: 'English words with “ct” often have a single “t” in Spanish: contract, contrato; object, objeto.',
      yours: '“Contracto” keeps the English spelling.',
      examples: [
        { sentence: 'Ya firmé el contrato.', translation: 'I’ve signed the contract.' },
        { sentence: 'Es un objeto antiguo.', translation: 'It’s an old object.' },
        { sentence: 'El producto llegó ayer.', translation: 'The product arrived yesterday.' }],
      trap: 'Some keep it: “producto”, “contacto”, “perfecto”.',
      quiz: [
        { question: 'How do you spell “contract”?', options: ['contracto', 'contrato'], correct: 1, feedback: 'One “t”, no “c”.' },
        { question: 'And “contact”?', options: ['contato', 'contacto'], correct: 1, feedback: '“Contacto” keeps the “c”.' }],
    },
    'es-esperar': {
      rule: '“Esperar” already means “wait for”, so what you wait for follows it directly.',
      yours: '“Esperando por” copies the “for” in “waiting for”.',
      examples: [
        { sentence: 'Espero tu llamada.', translation: 'I’m waiting for your call.' },
        { sentence: 'Estamos esperando el camión.', translation: 'We’re waiting for the bus.' },
        { sentence: 'Espero a mi hermana.', translation: 'I’m waiting for my sister.' }],
      trap: 'A person takes “a”: “espero a Luis”.',
      quiz: [
        { question: 'How do you say “I’m waiting for the bus”?', options: ['Espero por el camión.', 'Espero el camión.'], correct: 1, feedback: 'No “por” is needed.' },
        { question: 'And “I’m waiting for Ana”?', options: ['Espero a Ana.', 'Espero Ana.'], correct: 0, feedback: 'People take “a”.' }],
    },
    'es-devolver': {
      rule: '“Call back” is “devolver la llamada”. Spanish doesn’t add a word like “back” to the verb.',
      yours: '“Llamar para atrás” translates “call back” word for word.',
      examples: [
        { sentence: 'Te devuelvo la llamada en un rato.', translation: 'I’ll call you back in a while.' },
        { sentence: 'Luego te marco.', translation: 'I’ll call you later.' },
        { sentence: 'No me devolvió la llamada.', translation: 'She didn’t call me back.' }],
      trap: 'The same happens with “give back”: it’s “devolver”, not “dar para atrás”.',
      quiz: [
        { question: 'How do you say “I’ll call you back”?', options: ['Te llamo para atrás.', 'Te devuelvo la llamada.'], correct: 1, feedback: '“Devolver la llamada” is the set phrase.' },
        { question: 'And “give it back to me”?', options: ['Devuélvemelo.', 'Dámelo para atrás.'], correct: 0, feedback: '“Devolver” covers “give back”.' }],
    },
    'es-pendiente': {
      rule: '“Quedo al pendiente de” closes a work message in Mexico: you’re waiting, politely.',
      yours: '“Estoy esperando tu respuesta” can sound impatient in an email.',
      examples: [
        { sentence: 'Quedo al pendiente de tus comentarios.', translation: 'I look forward to your comments.' },
        { sentence: 'Quedo al pendiente. Saludos.', translation: 'I’ll wait to hear from you. Regards.' },
        { sentence: 'Quedo atenta a tu respuesta.', translation: 'I look forward to your reply.' }],
      trap: 'It belongs in work messages. With friends, “me avisas” is enough.',
      quiz: [
        { question: 'Which closes a work email best?', options: ['Estoy esperando.', 'Quedo al pendiente de tu respuesta.'], correct: 1, feedback: 'It’s polite and doesn’t rush the reader.' },
        { question: 'Texting a friend, you’d write…', options: ['Me avisas.', 'Quedo al pendiente.'], correct: 0, feedback: 'The other one sounds like an email.' }],
    },
    'es-pasar-por': {
      rule: 'In Mexico, “pasar por” someone is to pick them up: “paso por ti a las ocho”.',
      yours: 'You left this one in English. “¿Puedes pasar por mí?” asks for a lift.',
      examples: [
        { sentence: '¿Pasas por mí?', translation: 'Will you pick me up?' },
        { sentence: 'Paso por los niños a las dos.', translation: 'I pick up the kids at two.' },
        { sentence: 'Luego paso por el paquete.', translation: 'I’ll pick up the package later.' }],
      trap: '“Recoger” works too, and it’s the usual word in Spain.',
      quiz: [
        { question: 'How do you offer to pick someone up?', options: ['Paso por ti.', 'Paso para ti.'], correct: 0, feedback: '“Pasar por” takes “por”.' },
        { question: '“Paso por el pan” means…', options: ['I’m made of bread', 'I’ll pick up the bread'], correct: 1, feedback: 'It works for things as well as people.' }],
    },
    'es-dejar': {
      rule: '“Dejar” is to leave or drop something off.',
      yours: 'You left “drop off” in English.',
      examples: [
        { sentence: 'Dejé las llaves en la mesa.', translation: 'I left the keys on the table.' },
        { sentence: '¿Me dejas en el metro?', translation: 'Can you drop me at the metro?' },
        { sentence: 'Dejo a los niños y voy.', translation: 'I’ll drop off the kids and come.' }],
      trap: '“Dejar de” plus a verb means to stop doing it.',
      quiz: [
        { question: 'How do you say “I dropped off the keys”?', options: ['Dejé las llaves.', 'Dejé de las llaves.'], correct: 0, feedback: 'With things, “dejar” needs no “de”.' },
        { question: '“Dejé de fumar” means…', options: ['I left a cigarette', 'I stopped smoking'], correct: 1, feedback: '“Dejar de” is to stop.' }],
    },
    'es-acentos': {
      rule: 'A written accent, or the tilde on ñ, can change the word: “año” is a year.',
      yours: 'Without it the word is misspelled.',
      examples: [
        { sentence: 'Yo también voy.', translation: 'I’m going too.' },
        { sentence: 'Nos vemos mañana.', translation: 'See you tomorrow.' },
        { sentence: 'Hace dos años.', translation: 'Two years ago.' }],
      trap: 'Spanish has only one accent direction: á, é, í, ó, ú.',
      quiz: [
        { question: 'How do you spell “also”?', options: ['tambien', 'también', 'tambièn'], correct: 1, feedback: 'Words ending in -ién take the accent.' },
        { question: 'And “tomorrow”?', options: ['mañana', 'manana'], correct: 0, feedback: '“Ñ” is its own letter.' }],
    },
    'es-genero': {
      rule: 'A few common nouns don’t have the gender their ending suggests: el problema, la mano, el día.',
      yours: 'The article has to match the noun’s own gender, not its last letter.',
      examples: [
        { sentence: 'El problema es el tiempo.', translation: 'The problem is time.' },
        { sentence: 'Me duele la mano.', translation: 'My hand hurts.' },
        { sentence: 'Es un buen tema.', translation: 'It’s a good topic.' }],
      trap: 'Nouns in -ma from Greek are usually masculine: el sistema, el idioma.',
      quiz: [
        { question: 'Which one is right?', options: ['la problema', 'el problema'], correct: 1, feedback: '“Problema” is masculine.' },
        { question: 'And “language”?', options: ['el idioma', 'la idioma'], correct: 0, feedback: 'Another -ma noun.' }],
    },
    'es-gustar': {
      rule: 'With “gustar”, the thing you like is the subject, so the verb agrees with it: “me gustan los perros”.',
      yours: 'The verb didn’t match what you like.',
      examples: [
        { sentence: 'Me gusta el café.', translation: 'I like coffee.' },
        { sentence: 'Me gustan las novelas.', translation: 'I like novels.' },
        { sentence: '¿Te gustó la película?', translation: 'Did you like the film?' }],
      trap: 'With a verb it stays singular: “me gusta leer y cocinar”.',
      quiz: [
        { question: 'How do you say “I like dogs”?', options: ['Me gusta los perros.', 'Me gustan los perros.'], correct: 1, feedback: '“Los perros” is plural.' },
        { question: 'And “I like to read”?', options: ['Me gusta leer.', 'Me gustan leer.'], correct: 0, feedback: 'A verb counts as singular.' }],
    },
  };

  /* ---- Checks ---- */
  LZ.data.checks = Object.fromEntries([
    // Three fixes and a rewording, with what the text says and how it lands. The draft in Messages.
    make({
      id: 'ca-platja', language: 'ca',
      text: 'Diumenge vam anar a la playa i hi havia molt gent. Vaig a tornar-hi dissabte amb la Marta, vols venir?',
      changes: [
        { kind: 'fix', from: 'playa', to: 'platja', why: '“Playa” is Spanish. In Catalan it’s “platja”.', confidence: 10, impact: 8, lesson: 'ca-platja' },
        { kind: 'fix', from: 'molt gent', to: 'molta gent', why: '“Gent” is feminine, so “molt” becomes “molta”.', confidence: 10, impact: 6, lesson: 'ca-molta' },
        { kind: 'fix', from: 'Vaig a tornar-hi', to: 'Hi tornaré', why: 'Catalan uses the future tense for a plan. “Vaig a” means going somewhere to do something.', confidence: 9, impact: 7, lesson: 'ca-futur' },
        { kind: 'natural', from: 'vols venir?', to: 't’hi apuntes?', why: 'A friendlier way to invite someone to a plan, like “are you in?”.', confidence: 7, impact: 4, lesson: 'ca-apuntar-se' }],
      meaning: 'On Sunday we went to the beach and there were a lot of people. I’m going back on Saturday with Marta. Do you want to come?',
      landing: {
        text: 'Diumenge vam anar a la platja i hi havia molta gent. Hi tornaré dissabte amb la Marta, vols venir?',
        overall: 'lands_well', summary: 'friendly, easygoing', warmth: 4, directness: 3, formality: 1,
        drivers: ['vols venir?'], notes: ['Asking at the end leaves room to say no, so it doesn’t feel like pressure.'],
      },
    }),
    // Nothing to fix.
    make({
      id: 'es-boletos', language: 'es',
      text: '¿Nos vemos a las siete en la entrada del cine? Yo llevo los boletos.',
      meaning: 'Shall we meet at seven at the cinema entrance? I’ll bring the tickets.',
      landing: {
        text: '¿Nos vemos a las siete en la entrada del cine? Yo llevo los boletos.',
        overall: 'lands_well', summary: 'friendly, clear', warmth: 4, directness: 3, formality: 2,
        drivers: ['¿Nos vemos'], notes: ['“Boletos” is the word in Mexico. In Spain it would be “entradas”.'],
      },
    }),
    // A fix that rests on a reading of the text, which the writer can clarify.
    make({
      id: 'ca-claus', language: 'ca',
      text: 'Ja li he dit que ve demà a buscar les claus. Et va bé a las cinc?',
      changes: [
        { kind: 'fix', from: 've', to: 'vingui', why: 'You asked them to come, so the verb goes in the subjunctive.', confidence: 6, impact: 7, assumes: [0], lesson: 'ca-subjuntiu' },
        { kind: 'fix', from: 'las', to: 'les', why: '“Las” is the Spanish article. In Catalan it’s “les”.', confidence: 10, impact: 5, lesson: 'ca-articles' }],
      assumptions: [{ about: 'Who’s coming tomorrow?', assumed: 'The person you spoke to: you asked them to come', words: 'que ve demà', alternatives: ['Someone else: you told them about it'] }],
      meaning: 'I’ve already told them to come tomorrow to pick up the keys. Does five work for you?',
      landing: {
        text: 'Ja li he dit que vingui demà a buscar les claus. Et va bé a les cinc?',
        overall: 'lands_well', summary: 'helpful, practical', warmth: 3, directness: 3, formality: 2, drivers: ['Et va bé'], notes: [],
      },
      next: { 'Someone else: you told them about it': 'ca-claus-algu' },
    }),
    // The same text once the writer said someone else is coming: the first fix is gone.
    make({
      id: 'ca-claus-algu', language: 'ca', hidden: true,
      text: 'Ja li he dit que ve demà a buscar les claus. Et va bé a las cinc?',
      changes: [
        { kind: 'fix', from: 'las', to: 'les', why: '“Las” is the Spanish article. In Catalan it’s “les”.', confidence: 10, impact: 5, lesson: 'ca-articles' }],
      assumptions: [{ about: 'Who’s coming tomorrow?', assumed: 'Someone else: you told them about it', words: 'que ve demà', alternatives: ['The person you spoke to: you asked them to come'] }],
      meaning: 'I’ve already told them that he’s coming tomorrow to pick up the keys. Does five work for you?',
      next: { 'The person you spoke to: you asked them to come': 'ca-claus' },
    }),
    // Linguize can't tell what it means, until the writer says so or adds the message they're answering.
    make({
      id: 'ca-assaig', kind: 'unclear', language: 'ca',
      text: 'Demà sí però sense el d’ahir',
      next: { meaning: 'ca-assaig-clar', reply: 'ca-assaig-clar' },
    }),
    make({
      id: 'ca-assaig-clar', language: 'ca', hidden: true,
      text: 'Demà sí però sense el d’ahir',
      changes: [
        { kind: 'fix', from: '', after: 'sí', to: ',', why: 'A comma goes before “però”.', confidence: 9, impact: 2 },
        { kind: 'natural', from: 'el d’ahir', to: 'el noi d’ahir', why: 'Says who you mean, so nobody has to guess.', confidence: 7, impact: 6 }],
      meaning: 'Tomorrow works, but without the guy from yesterday.',
      landing: {
        text: 'Demà sí, però sense el d’ahir', overall: 'could_land_differently', summary: 'direct, a bit cold',
        warmth: 2, directness: 5, formality: 1, drivers: ['sense el d’ahir'], notes: ['Leaving someone out without a reason can sound harsh in a group.'],
      },
    }),
    // Words left in brackets or in English come back filled in.
    make({
      id: 'es-llaves', language: 'es',
      text: '¿Puedes [pick me up] a las ocho? Antes tengo que drop off las llaves.',
      changes: [
        { kind: 'fix', from: '[pick me up]', to: 'pasar por mí', why: 'Filled gap. In Mexico, “pasar por” someone is to pick them up.', confidence: 9, impact: 9, lesson: 'es-pasar-por' },
        { kind: 'fix', from: 'drop off', to: 'dejar', why: 'Written in English. “Dejar” is to drop something off.', confidence: 9, impact: 9, lesson: 'es-dejar' }],
      meaning: 'Can you pick me up at eight? I have to drop off the keys first.',
      landing: {
        text: '¿Puedes pasar por mí a las ocho? Antes tengo que dejar las llaves.',
        overall: 'lands_well', summary: 'friendly, to the point', warmth: 3, directness: 4, formality: 2, drivers: ['¿Puedes'], notes: [],
      },
    }),
    // A longer message: a deletion, and a rewording that already includes one of the fixes.
    make({
      id: 'es-contrato', language: 'es',
      text: 'Buenos días, Ana. Te mando el contracto firmado. Estoy esperando por tu respuesta y te llamo para atrás mañana.',
      changes: [
        { kind: 'fix', from: 'contracto', to: 'contrato', why: 'Spelling: “contrato” has no “c” before the “t”.', confidence: 10, impact: 6, lesson: 'es-contrato' },
        { kind: 'fix', from: ' por', to: '', why: '“Esperar” already means “wait for”.', confidence: 9, impact: 5, lesson: 'es-esperar' },
        { kind: 'fix', from: 'llamo para atrás', to: 'devuelvo la llamada', why: '“Para atrás” is a word-for-word “back”. The phrase is “devolver la llamada”.', confidence: 9, impact: 8, lesson: 'es-devolver' },
        { kind: 'natural', from: 'Estoy esperando por tu respuesta', to: 'Quedo al pendiente de tu respuesta', why: 'The usual closing in a work message. It’s polite and doesn’t rush her.', confidence: 8, impact: 5, lesson: 'es-pendiente' }],
      meaning: 'Good morning, Ana. I’m sending you the signed contract. I’m waiting for your reply and I’ll call you back tomorrow.',
      landing: {
        text: 'Buenos días, Ana. Te mando el contrato firmado. Estoy esperando tu respuesta y te devuelvo la llamada mañana.',
        overall: 'could_land_differently', summary: 'polite, a bit pressing', warmth: 3, directness: 4, formality: 3,
        drivers: ['Estoy esperando tu respuesta'], notes: ['“Estoy esperando” in a work message can sound like a reminder.'],
      },
    }),
    // Some suggestions couldn't be placed safely, so the card says so and offers another check.
    make({
      id: 'es-problema', language: 'es', withheld: ['natural'],
      text: 'Creo que la problema es el horario.',
      changes: [
        { kind: 'fix', from: 'la problema', to: 'el problema', why: '“Problema” is masculine, although it ends in -a.', confidence: 10, impact: 6, lesson: 'es-genero' }],
      meaning: 'I think the problem is the schedule.',
      next: { retry: 'es-problema-otra' },
    }),
    make({
      id: 'es-problema-otra', language: 'es', hidden: true,
      text: 'Creo que la problema es el horario.',
      changes: [
        { kind: 'fix', from: 'la problema', to: 'el problema', why: '“Problema” is masculine, although it ends in -a.', confidence: 10, impact: 6, lesson: 'es-genero' }],
      meaning: 'I think the problem is the schedule.',
    }),
  ].map((check) => [check.id, check]));

  /* ---- What typed text is checked against (LZ.card.check): mistakes a learner makes ---- */
  LZ.data.slips = [
    ['ca', 'playa', 'platja', '“Playa” is Spanish. In Catalan it’s “platja”.', 'ca-platja'],
    ['ca', 'molt gent', 'molta gent', '“Gent” is feminine, so “molt” becomes “molta”.', 'ca-molta'],
    ['ca', 'molt calor', 'molta calor', '“Calor” is feminine, so “molt” becomes “molta”.', 'ca-molta'],
    ['ca', 'a las', 'a les', '“Las” is the Spanish article. In Catalan it’s “les”.', 'ca-articles'],
    ['ca', 'tinc que', 'he de', 'Obligation is “haver de” in Catalan.', 'ca-haver-de'],
    ['ca', 'tenim que', 'hem de', 'Obligation is “haver de” in Catalan.', 'ca-haver-de'],
    ['ca', 'pero', 'però', '“Però” takes an accent.', 'ca-accents'],
    ['ca', 'tambe', 'també', '“També” takes an accent.', 'ca-accents'],
    ['ca', 'aixo', 'això', '“Això” takes an accent.', 'ca-accents'],
    ['ca', 'gracies', 'gràcies', '“Gràcies” takes an accent.', 'ca-accents'],
    ['ca', 'entonces', 'llavors', '“Entonces” is Spanish. In Catalan it’s “llavors”.', 'ca-platja'],
    ['ca', 'me agrada', 'm’agrada', '“Em” becomes “m’” before a vowel.', null],
    ['ca', '[market]', 'mercat', 'Filled gap.', null],
    ['ca', '[keys]', 'claus', 'Filled gap.', null],
    ['es', 'contracto', 'contrato', 'Spelling: “contrato” has no “c” before the “t”.', 'es-contrato'],
    ['es', 'esperando por', 'esperando', '“Esperar” already means “wait for”.', 'es-esperar'],
    ['es', 'llamo para atrás', 'devuelvo la llamada', '“Para atrás” is a word-for-word “back”.', 'es-devolver'],
    ['es', 'tambien', 'también', '“También” takes an accent.', 'es-acentos'],
    ['es', 'manana', 'mañana', '“Mañana” is written with ñ.', 'es-acentos'],
    ['es', 'dias', 'días', '“Días” takes an accent.', 'es-acentos'],
    ['es', 'la problema', 'el problema', '“Problema” is masculine, although it ends in -a.', 'es-genero'],
    ['es', 'el mano', 'la mano', '“Mano” is feminine, although it ends in -o.', 'es-genero'],
    ['es', 'soy de acuerdo', 'estoy de acuerdo', 'Agreeing is “estar de acuerdo”.', null],
    ['es', 'me gusta los', 'me gustan los', 'The verb agrees with what you like.', 'es-gustar'],
    ['es', '[market]', 'mercado', 'Filled gap.', null],
    ['es', '[keys]', 'llaves', 'Filled gap.', null],
    ['es', '[pick me up]', 'pasar por mí', 'Filled gap. In Mexico, “pasar por” someone is to pick them up.', 'es-pasar-por'],
  ].map(([language, from, to, why, lesson]) => ({ language, from, to, why, lesson, confidence: 9, impact: 6 }));

  /** Words that tell the writer's two languages apart, for LZ.card.detect. */
  LZ.data.languageWords = {
    ca: ['amb', 'i', 'és', 'vam', 'vaig', 'hi', 'ha', 'ho', 'però', 'demà', 'avui', 'ahir', 'gent', 'molt', 'molta', 'els', 'les', 'dels', 'als', 'jo', 'tu', 'què', 'això', 'bé', 'sóc', 'soc', 'tinc', 'vols', 'dissabte', 'diumenge', 'dilluns', 'tinc', 'em', 'et', 'ens', 'aquí', 'platja', 'nosaltres', 'gràcies', 'bon', 'dia', 'un', 'una', 'he', 'hem'],
    es: ['con', 'y', 'es', 'el', 'los', 'las', 'yo', 'voy', 'pero', 'mañana', 'hoy', 'ayer', 'gente', 'mucho', 'mucha', 'del', 'al', 'qué', 'eso', 'bien', 'soy', 'tengo', 'quieres', 'sábado', 'domingo', 'lunes', 'me', 'te', 'nos', 'por', 'para', 'una', 'un', 'gracias', 'buenos', 'días', 'que', 'en', 'estoy', 'creo', 'lo', 'está', 'muy'],
  };

  /** Understanding a received message (UnderstandCard), by its text. */
  /* ---- The other app: conversations with a draft each, for the card to open over (PhoneMessages) ---- */

  LZ.data.threads = [
    { id: 'julia', name: 'Júlia', time: '14:12', draft: LZ.data.checks['ca-platja'].text, messages: [
      { text: 'Ei! Què tal el cap de setmana?' },
      { text: 'Nosaltres vam anar a buscar bolets, però no en vam trobar ni un. Quina ràbia!' }] },
    { id: 'diego', name: 'Diego', time: '13:40', draft: LZ.data.checks['es-boletos'].text, messages: [
      { text: '¡Qué onda! ¿Siempre sí vamos al cine el viernes?' },
      { text: '¡Sí! Hay una función a las siete y cuarto.', mine: true },
      { text: 'Va. ¿Dónde nos vemos?' }] },
    { id: 'ana', name: 'Ana', time: '9:05', draft: LZ.data.checks['es-contrato'].text, messages: [
      { text: 'Hola, buenos días. ¿Ya tienes el contrato? Lo necesito hoy.' }] },
    { id: 'pau', name: 'Pau', time: 'Mon', draft: LZ.data.checks['ca-claus'].text, messages: [
      { text: 'Hola! Has parlat amb el de l’agència?' }] },
    { id: 'nil', name: 'Nil', time: 'Mon', locked: true, draft: LZ.data.checks['ca-assaig'].text, messages: [
      { text: 'Demà quedem per assajar?' },
      { text: 'Vindrà en Martí, com ahir?' }] },
    { id: 'sofia', name: 'Sofía', time: 'Sun', draft: LZ.data.checks['es-llaves'].text, messages: [
      { text: 'La fiesta empieza a las nueve. ¿Te llevo?' }] },
  ];

  /**
   * What the writer did on the phone outside Linguize, kept while they are in it (LZ.store 'phone'): the open
   * conversation, drafts and sent messages by conversation, and the card open over each of the two screens, with what
   * FloatingCard needs. LZ.store 'clipboard' is what was copied last, anywhere: at first, a message from Júlia, so the
   * Quick Settings tile has something to read.
   */
  if (LZ.store.get('clipboard', null) === null) LZ.store.set({ clipboard: LZ.data.threads[0].messages[1].text });
  LZ.phone = {
    get: () => ({ thread: 'julia', listed: false, drafts: {}, sent: {}, homeCard: null, messagesCard: null, ...LZ.store.get('phone', {}) }),
    set: (values) => LZ.store.set({ phone: { ...LZ.phone.get(), ...values } }),
  };

  /** What Understand says of a message someone else wrote. */
  LZ.data.readings = {
    'Nosaltres vam anar a buscar bolets, però no en vam trobar ni un. Quina ràbia!': {
      translation: 'We went mushroom picking, but we didn’t find a single one. So annoying!',
      notes: [
        { quote: 'buscar bolets', explanation: 'Picking wild mushrooms, a common autumn weekend outing in Catalonia.' },
        { quote: 'Quina ràbia!', explanation: 'Literally “what rage”. It’s a mild way to say something is annoying.' }],
    },
    'Ei! Què tal el cap de setmana?': {
      translation: 'Hey! How was your weekend?',
      notes: [{ quote: 'Ei!', explanation: 'An informal hello, for friends.' }],
    },
    '¡Qué onda! ¿Siempre sí vamos al cine el viernes?': {
      translation: 'Hey! Are we still going to the cinema on Friday?',
      notes: [
        { quote: '¡Qué onda!', explanation: 'An informal hello in Mexico, for friends.' },
        { quote: 'Siempre sí', explanation: 'In Mexico, asks whether a plan is still on. It doesn’t mean “always yes”.' }],
    },
    'Va. ¿Dónde nos vemos?': {
      translation: 'OK. Where shall we meet?',
      notes: [{ quote: 'Va.', explanation: 'A short, informal way to agree.' }],
    },
    'Hola, buenos días. ¿Ya tienes el contrato? Lo necesito hoy.': {
      translation: 'Hello, good morning. Do you have the contract yet? I need it today.',
      notes: [{ quote: '¿Ya tienes…?', explanation: 'In a question, “ya” asks whether something has happened yet.' }],
    },
    'Hola! Has parlat amb el de l’agència?': {
      translation: 'Hi! Have you talked to the guy from the agency?',
      notes: [{ quote: 'el de l’agència', explanation: 'Literally “the one from the agency”. You’re both expected to know who.' }],
    },
    'Demà quedem per assajar?': {
      translation: 'Shall we get together tomorrow to rehearse?',
      notes: [{ quote: 'quedem', explanation: '“Quedar” is to arrange to meet.' }],
    },
    'Vindrà en Martí, com ahir?': {
      translation: 'Is Martí coming, like yesterday?',
      notes: [{ quote: 'en Martí', explanation: 'Catalan puts “en” or “el” before a man’s first name. It adds no meaning.' }],
    },
    'La fiesta empieza a las nueve. ¿Te llevo?': {
      translation: 'The party starts at nine. Shall I give you a lift?',
      notes: [{ quote: '¿Te llevo?', explanation: '“Llevar” is to take someone somewhere, here by car.' }],
    },
  };
})();
