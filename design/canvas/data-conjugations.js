// What the writer has written, for Your conjugations and Your patterns: real sentences with the verb forms and the
// groups of fixes marked as the app itself marks them (core/conjugations, history/patterns). Every number on those pages
// is counted from here with the app's own rules, so the totals always agree, and a deleted check leaves them.
//
//   LZ.writing.all()                    every check, oldest first: the sentences below and History's own (LZ.saved)
//   LZ.conjugations.language()          the language Your conjugations shows
//   LZ.conjugations.report(language)    ConjugationMap.kt: { cells, verbs, tried, trend, used, of }
//   LZ.patterns.report(language)        PatternAnalyser.kt: { patterns, unpatterned, counted, since }; null is every language
//   LZ.patterns.explain(language)       asks the model; LZ.patterns.explanation(language) is what it said
(() => {
  const LZ = (window.LZ ??= {});
  LZ.data ??= {};

  // [when, language, 'chat' or the app, the text, ...[from, to, why, kind and how it was recognised]]
  // In the text, [form|lemma tense:person] is a verb form; * is one a fix changed; two readings count half each.
  LZ.data.writing = [
    ['2026-06-03 09:12', 'ca', 'chat', '[Visc|viure present:1s] a Gracia des de fa dos anys.',
      ['Gracia', 'Gràcia', 'The neighbourhood is written Gràcia.', 'accents exact']],
    ['2026-06-03 18:40', 'ca', 'WhatsApp', '[Vols|voler present:2s] [venir|venir infinitive] a [sopar|sopar infinitive] dissabte?'],
    ['2026-06-03 21:08', 'es', 'chat', '[Vivo|vivir present:1s] en Barcelona, pero mi mejor amiga [es|ser present:3s] de Puebla.'],
    ['2026-06-05 12:25', 'es', 'WhatsApp', '[Quieres|querer present:2s] [ir|ir infinitive] al cine el viernes?',
      ['Quieres', '¿Quieres', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-06-06 20:05', 'ca', 'chat', 'Ahir [vaig anar|anar periphrastic_past:1s] al mercat i [vaig comprar|comprar periphrastic_past:1s] tomaquets.',
      ['tomaquets', 'tomàquets', 'The stress is on the second syllable, so it takes an accent.', 'accents exact']],
    ['2026-06-08 11:20', 'ca', 'WhatsApp', '[*Tinc|tenir present:1s] que [comprar|comprar infinitive] pa abans de [sopar|sopar infinitive].',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-06-09 20:40', 'es', 'chat', 'Ayer [fui|ser preterite:1s, ir preterite:1s] al mercado y [compré|comprar preterite:1s] aguacates para el guacamole.'],
    ['2026-06-09 21:15', 'ca', 'chat', "[M'agrada|agradar present:3s, agradar imperative:2s] molt la platja, pero no [m'agrada|agradar present:3s, agradar imperative:2s] la sorra.",
      ['pero', 'però', 'Però has an accent.', 'accents exact']],
    ['2026-06-10 13:02', 'ca', 'WhatsApp', 'Gracies per tot, ens [veiem|veure present:1p] dilluns!',
      ['Gracies', 'Gràcies', 'Gràcies has an accent.', 'accents exact']],
    ['2026-06-11 21:17', 'es', 'chat', 'Me [gusta|gustar present:3s, gustar imperative:2s] mucho el mole de tu mamá.'],
    ['2026-06-12 16:42', 'es', 'WhatsApp', '[Puedes|poder present:2s] [hablar|hablar infinitive] ahora?',
      ['Puedes', '¿Puedes', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-06-13 19:30', 'ca', 'chat', 'Quan [era|ser imperfect:1s, ser imperfect:3s] petit, [vivíem|viure imperfect:1p] a prop del mar.'],
    ['2026-06-14 10:12', 'es', 'WhatsApp', 'Yo tambien [quiero|querer present:1s] [ir|ir infinitive] a la playa.',
      ['tambien', 'también', 'También has an accent.', 'accents exact']],
    ['2026-06-15 10:44', 'ca', 'WhatsApp', 'El amic de la Laia [ve|venir present:3s] amb nosaltres.',
      ['El amic', "L'amic", "El becomes l' before a vowel.", 'elision words']],
    ['2026-06-16 09:18', 'ca', 'WhatsApp', 'Avui no [puc|poder present:1s] [quedar|quedar infinitive] perque [tinc|tenir present:1s] molta feina.',
      ['perque', 'perquè', 'Perquè has an accent.', 'accents exact']],
    ['2026-06-17 13:30', 'es', 'WhatsApp', '[Estoy|estar present:1s] en el café de la esquina, te [espero|esperar present:1s] aquí.'],
    ['2026-06-19 09:05', 'es', 'WhatsApp', '[Tienes|tener present:2s] tiempo mañana?',
      ['Tienes', '¿Tienes', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-06-22 17:36', 'ca', 'WhatsApp', 'Dema [treballaré|treballar future:1s] des de casa.',
      ['Dema', 'Demà', 'Demà has an accent.', 'accents exact']],
    ['2026-06-22 22:01', 'es', 'chat', 'Cuando [era|ser imperfect:1s, ser imperfect:3s] niño, [jugaba|jugar imperfect:1s, jugar imperfect:3s] futbol en la calle con mis primos.'],
    ['2026-06-24 11:08', 'es', 'WhatsApp', '[Vas|ir present:2s] al gimnasio hoy?',
      ['Vas', '¿Vas', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-06-24 12:51', 'ca', 'chat', 'Per Sant Joan [vam anar|anar periphrastic_past:1p] a la platja i [vam veure|veure periphrastic_past:1p] els focs.'],
    ['2026-06-25 20:22', 'ca', 'chat', 'El meu pis es petit, però [té|tenir present:3s] molta llum.',
      ['es', 'és', 'És, from ser, has an accent.', 'accents exact']],
    ['2026-06-26 11:55', 'es', 'WhatsApp', '[*Soy|ser present:1s] muy [cansado|cansar participle] hoy.',
      ['Soy', 'Estoy', 'Use estar for how someone feels now.', 'ser_estar words']],
    ['2026-06-28 09:47', 'es', 'WhatsApp', 'Hoy no [puedo|poder present:1s] [salir|salir infinitive], [tengo|tener present:1s] mucho trabajo.'],
    ['2026-06-28 11:09', 'ca', 'chat', '[Estic|estar present:1s] [aprenent|aprendre gerund] català perquè [vull|voler present:1s] [parlar|parlar infinitive] amb els meus veïns.'],
    ['2026-06-29 14:27', 'ca', 'WhatsApp', 'Hi [ha|haver present:3s] molt gent al metro.',
      ['molt', 'molta', 'Gent is feminine.', 'gender words']],
    ['2026-06-30 19:50', 'es', 'WhatsApp', 'Nos [vemos|ver present:1p] a las ocho?',
      ['Nos', '¿Nos', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-07-01 19:48', 'ca', 'chat', 'La meva germana [treballa|treballar present:3s, treballar imperative:2s] a Londres i em [truca|trucar present:3s, trucar imperative:2s] cada diumenge.'],
    ['2026-07-01 21:24', 'es', 'chat', 'Mis amigos [llegaron|llegar preterite:3p] anoche y [preparamos|preparar present:1p, preparar preterite:1p] tacos.'],
    ['2026-07-03 16:05', 'ca', 'Gmail', '[*Tinc|tenir present:1s] que [parlar|parlar infinitive] amb el propietari aquesta setmana.',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-07-04 18:33', 'es', 'chat', 'Que buena idea!',
      ['Que', '¡Qué', 'An exclamation has an accent and opens with ¡.', 'accents exact']],
    ['2026-07-05 21:33', 'ca', 'chat', 'Dissabte [vaig pujar|pujar periphrastic_past:1s] a Montserrat amb uns amics.'],
    ['2026-07-07 08:55', 'ca', 'WhatsApp', 'Aixo es molt lluny per [anar|anar infinitive] a peu.',
      ['Aixo es', 'Això és', 'Això and és both have accents.', 'accents exact']],
    ['2026-07-08 19:33', 'es', 'chat', 'El próximo año [voy|ir present:1s] a [viajar|viajar infinitive] a Oaxaca.'],
    ['2026-07-10 20:10', 'ca', 'chat', 'Els dilluns [anem|anar present:1p, anar present_subjunctive:1p] a [córrer|córrer infinitive] pel parc de la Ciutadella.'],
    ['2026-07-11 12:16', 'ca', 'WhatsApp', "[*Tinc|tenir present:1s] que [marxar|marxar infinitive] d'hora, ho [sento|sentir present:1s].",
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-07-11 15:20', 'es', 'WhatsApp', '[Vienes|venir present:2s] a la fiesta?',
      ['Vienes', '¿Vienes', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-07-14 18:29', 'ca', 'chat', "A l'estiu la meva família [vindrà|venir future:3s] a [veure'm|veure infinitive]."],
    ['2026-07-16 20:52', 'es', 'chat', 'Mi hermano [trabaja|trabajar present:3s, trabajar imperative:2s] en un hospital y casi nunca [descansa|descansar present:3s, descansar imperative:2s].'],
    ['2026-07-16 22:07', 'ca', 'chat', '[Estic|estar present:1s] en casa, [vols|voler present:2s] [passar|passar infinitive] mes tard?',
      ['en', 'a', 'Casa takes a, not en.', 'prepositions words'],
      ['mes', 'més', 'Més, meaning more, has an accent.', 'accents exact']],
    ['2026-07-19 21:47', 'ca', 'chat', 'Els meus cosins [van arribar|arribar periphrastic_past:3p] ahir i els [vaig ensenyar|ensenyar periphrastic_past:1s] el barri.'],
    ['2026-07-20 10:46', 'es', 'Gmail', 'La oficina [*es|ser present:3s] cerca del metro.',
      ['es', 'está', 'Use estar for where something is.', 'ser_estar words']],
    ['2026-07-22 12:31', 'es', 'WhatsApp', 'Ya [llegaste|llegar preterite:2s]?',
      ['Ya', '¿Ya', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-07-22 22:13', 'ca', 'chat', '[Vam sopar|sopar periphrastic_past:1p] a la terrassa i [vam parlar|parlar periphrastic_past:1p] fins molt tard.'],
    ['2026-07-24 10:31', 'ca', 'WhatsApp', '[Espero|esperar present:1s] que [puguis|poder present_subjunctive:2s] [venir|venir infinitive] a la festa.'],
    ['2026-07-25 21:36', 'es', 'chat', '[Fuimos|ser preterite:1p, ir preterite:1p] a la playa y [nadamos|nadar present:1p, nadar preterite:1p] toda la mañana.'],
    ['2026-07-27 19:04', 'ca', 'chat', "[M'agradaria|agradar conditional:1s, agradar conditional:3s] [conèixer|conèixer infinitive] millor els Pirineus."],
    ['2026-07-29 09:42', 'ca', 'chat', 'Cada matí [prenc|prendre present:1s] un cafe i [llegeixo|llegir present:1s] el diari.',
      ['cafe', 'cafè', 'Cafè has an accent.', 'accents exact']],
    ['2026-07-29 18:14', 'es', 'WhatsApp', '[Avísame|avisar imperative:2s] cuando [llegues|llegar present_subjunctive:2s] a la casa.'],
    ['2026-07-31 09:20', 'es', 'WhatsApp', 'Me [puedes|poder present:2s] [mandar|mandar infinitive] la direccion?',
      ['Me puedes', '¿Me puedes', 'Spanish questions open with ¿.', 'inverted_marks exact'],
      ['direccion', 'dirección', 'Words in -ción have an accent.', 'accents exact']],
    ['2026-08-01 15:58', 'ca', 'WhatsApp', '[He perdut|perdre perfect:1s] les claus i no [puc|poder present:1s] [*entrar|entrar infinitive] en casa.',
      ['en', 'a', 'Casa takes a, not en.', 'prepositions words']],
    ['2026-08-02 22:09', 'es', 'chat', '[He leído|leer perfect:1s] un libro muy bueno sobre México.'],
    ['2026-08-04 23:01', 'ca', 'chat', 'Els veïns [fan|fer present:3p] massa soroll i no [dormo|dormir present:1s] bé.'],
    ['2026-08-06 11:37', 'ca', 'WhatsApp', '[Estic|estar present:1s] de acord amb tu.',
      ['de acord', "d'acord", "De becomes d' before a vowel.", 'elision words']],
    ['2026-08-07 20:47', 'es', 'chat', 'Mis tíos [vienen|venir present:3p] en septiembre y [quiero|querer present:1s] enseñarles la ciudad.'],
    ['2026-08-09 18:20', 'ca', 'chat', '[*Tinc|tenir present:1s] que [estudiar|estudiar infinitive] els verbs cada dia.',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-08-10 12:03', 'es', 'WhatsApp', '[Compré|comprar preterite:1s] este regalo por ti.',
      ['por', 'para', 'Para says who something is for.', 'por_para words']],
    ['2026-08-11 20:26', 'ca', 'chat', 'Avui [he començat|començar perfect:1s] un curs de català nou.'],
    ['2026-08-14 13:49', 'ca', 'WhatsApp', '[Vull|voler present:1s] [quedar-me|quedar infinitive] en Barcelona.',
      ['en', 'a', 'Places take a in Catalan.', 'prepositions words']],
    ['2026-08-14 14:39', 'es', 'WhatsApp', 'Ahorita [estoy|estar present:1s] [comiendo|comer gerund], te [llamo|llamar present:1s] en media hora.'],
    ['2026-08-17 13:15', 'es', 'WhatsApp', '[Vamos|ir present:1p, ir imperative:1p] juntos al concierto?',
      ['Vamos', '¿Vamos', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-08-17 21:12', 'ca', 'chat', "La professora [parla|parlar present:3s, parlar imperative:2s] molt a poc a poc i [l'entenc|entendre present:1s] bé."],
    ['2026-08-19 09:49', 'ca', 'WhatsApp', 'Si [tinc|tenir present:1s] temps, [passaré|passar future:1s] per la fleca i [compraré|comprar future:1s] pa.'],
    ['2026-08-20 21:58', 'es', 'chat', 'Si [tuviera|tener imperfect_subjunctive:1s, tener imperfect_subjunctive:3s] más tiempo, [estudiaría|estudiar conditional:1s, estudiar conditional:3s] todos los días.'],
    ['2026-08-22 17:22', 'ca', 'WhatsApp', "[Digues-me|dir imperative:2s] quan [arribes|arribar present:2s] i [t'espero|esperar present:1s] a l'estació."],
    ['2026-08-23 10:27', 'es', 'WhatsApp', '[Espero|esperar present:1s] que [tengas|tener present_subjunctive:2s] buen viaje.'],
    ['2026-08-24 20:51', 'ca', 'chat', '[He viscut|viure perfect:1s] dos setmanes amb una família catalana.',
      ['dos', 'dues', 'Dues is the feminine of dos.', 'gender reason']],
    ['2026-08-26 16:44', 'es', 'WhatsApp', 'Mi hermana [es|ser present:3s] muy alto.',
      ['alto', 'alta', 'Hermana is feminine.', 'gender words']],
    ['2026-08-29 20:44', 'ca', 'chat', "Abans [treballava|treballar imperfect:1s, treballar imperfect:3s] en un banc, però no [m'agradava|agradar imperfect:1s, agradar imperfect:3s] gens."],
    ['2026-08-30 20:19', 'es', 'chat', 'Antes [vivía|vivir imperfect:1s, vivir imperfect:3s] con tres compañeros y [compartíamos|compartir imperfect:1p] todo.'],
    ['2026-08-31 13:08', 'ca', 'Gmail', '[*Tinc|tenir present:1s] que [enviar|enviar infinitive] el paquet abans de les cinc.',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-09-02 08:30', 'ca', 'WhatsApp', '[Necessito|necessitar present:1s] un taula al costat de la finestra.',
      ['un taula', 'una taula', 'Taula is feminine.', 'gender words']],
    ['2026-09-04 09:36', 'es', 'WhatsApp', '¿Donde [dejaste|dejar preterite:2s] las llaves?',
      ['Donde', 'Dónde', 'A question word has an accent.', 'accents exact']],
    ['2026-09-04 19:15', 'ca', 'chat', '[He llegit|llegir perfect:1s] dos llibres en català aquest estiu.'],
    ['2026-09-07 21:03', 'es', 'chat', '[Aprendo|aprender present:1s] mucho cuando [hablo|hablar present:1s] con la gente.'],
    ['2026-09-11 12:20', 'ca', 'WhatsApp', 'Ja [has parlat|parlar perfect:2s] amb la Laia? Ella [sap|saber present:3s] on [és|ser present:3s] la clau.'],
    ['2026-09-11 13:11', 'es', 'WhatsApp', '[Mándame|mandar imperative:2s] la foto cuando [puedas|poder present_subjunctive:2s], por favor.'],
    ['2026-09-11 22:35', 'ca', 'chat', 'Per la Diada [vam caminar|caminar periphrastic_past:1p] pel centre i [vam fer|fer periphrastic_past:1p] moltes fotos.'],
    ['2026-09-12 18:57', 'ca', 'chat', 'Quan [visitava|visitar imperfect:1s, visitar imperfect:3s] els meus avis, sempre [menjàvem|menjar imperfect:1p] arròs.'],
    ['2026-09-14 09:26', 'ca', 'WhatsApp', '[Espero|esperar present:1s] que [*vens|venir present:2s, vendre present:2s] a la festa de dissabte.',
      ['vens', 'vinguis', 'After espero que, Catalan uses the subjunctive.', 'subjunctive reason']],
    ['2026-09-15 20:28', 'es', 'chat', 'Me [dijo|decir preterite:3s] que [vendrá|venir future:3s] en diciembre.'],
    ['2026-09-16 20:31', 'ca', 'chat', "[Vull|voler present:1s] que [m'expliquis|explicar present_subjunctive:2s] com [funciona|funcionar present:3s, funcionar imperative:2s] aquest bicicleta.",
      ['aquest', 'aquesta', 'Bicicleta is feminine.', 'gender words']],
    ['2026-09-16 22:41', 'es', 'chat', 'Ayer [celebramos|celebrar present:1p, celebrar preterite:1p] la Independencia y [comimos|comer preterite:1p] pozole.'],
    ['2026-09-17 19:52', 'ca', 'chat', '[He arribat|arribar perfect:1s] tard perquè el metro no [funcionava|funcionar imperfect:1s, funcionar imperfect:3s].'],
    ['2026-09-17 21:49', 'es', 'chat', '[Estaba|estar imperfect:1s, estar imperfect:3s] [lloviendo|llover gerund] y no [teníamos|tener imperfect:1p] paraguas.'],
    ['2026-09-19 21:06', 'ca', 'chat', 'Si [tingués|tenir imperfect_subjunctive:1s, tenir imperfect_subjunctive:3s] més temps, [aprendria|aprendre conditional:1s, aprendre conditional:3s] a [cuinar|cuinar infinitive].'],
    ['2026-09-21 08:41', 'ca', 'WhatsApp', 'Vosaltres [aneu|anar present:2p, anar present_subjunctive:2p, anar imperative:2p] en cotxe o [agafeu|agafar present:2p, agafar present_subjunctive:2p, agafar imperative:2p] el tren?'],
    ['2026-09-21 10:03', 'ca', 'WhatsApp', 'Per la Mercè [anirem|anar future:1p] a [veure|veure infinitive] els castellers.'],
    ['2026-09-21 12:56', 'es', 'WhatsApp', '¿Ustedes [van|ir present:3p] a la fiesta de Diego?'],
    ['2026-09-23 20:35', 'es', 'chat', 'Nunca [he ido|ir perfect:1s] a Guadalajara, pero me [encantaría|encantar conditional:1s, encantar conditional:3s] [conocerla|conocer infinitive].'],
    ['2026-09-23 22:18', 'ca', 'chat', '[Vam llogar|llogar periphrastic_past:1p] un cotxe i [vam visitar|visitar periphrastic_past:1p] Girona.'],
    ['2026-09-24 14:33', 'ca', 'WhatsApp', 'Hi [havia|haver imperfect:1s, haver imperfect:3s] molt cua al supermercat.',
      ['molt', 'molta', 'Cua is feminine.', 'gender words']],
    ['2026-09-25 11:18', 'es', 'Gmail', 'Mañana te [mando|mandar present:1s] el archivo y lo [vemos|ver present:1p] juntos.'],
    ['2026-09-25 21:39', 'ca', 'chat', 'Els castellers [van fer|fer periphrastic_past:3p] una torre molt alta i tothom [cridava|cridar imperfect:1s, cridar imperfect:3s].'],
    ['2026-09-26 20:49', 'ca', 'chat', '[Estem|estar present:1p] [buscant|buscar gerund] un pis mes gran perquè [necessitem|necessitar present:1p, necessitar present_subjunctive:1p] un despatx.',
      ['mes', 'més', 'Més, meaning more, has an accent.', 'accents exact']],
    ['2026-09-27 19:10', 'es', 'chat', 'Mi primo [*está|estar present:3s, estar imperative:2s] médico.',
      ['está', 'es', 'Use ser for what someone does.', 'ser_estar words']],
    ['2026-09-28 11:25', 'ca', 'Gmail', '[*Tinc|tenir present:1s] que [acabar|acabar infinitive] la presentació avui.',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-09-29 21:28', 'ca', 'chat', 'Quan [vaig arribar|arribar periphrastic_past:1s], ja [havien sopat|sopar pluperfect:3p].'],
    ['2026-09-29 21:32', 'es', 'chat', 'Anoche [hice|hacer preterite:1s] mole por primera vez y [quedó|quedar preterite:3s] delicioso.'],
    ['2026-09-30 14:07', 'es', 'WhatsApp', '[Estudio|estudiar present:1s] español por [hablar|hablar infinitive] con mis amigos.',
      ['por', 'para', 'Para says what something is for.', 'por_para words']],
    ['2026-10-01 13:14', 'ca', 'WhatsApp', 'Aquest regal [és|ser present:3s] [*para|parar present:3s, parar imperative:2s] tu.',
      ['para', 'per a', 'Per a says who something is for.', 'prepositions words']],
    ['2026-10-01 18:05', 'es', 'WhatsApp', 'Ya [comiste|comer preterite:2s]? Yo [llevo|llevar present:1s] el postre.',
      ['Ya comiste', '¿Ya comiste', 'Spanish questions open with ¿.', 'inverted_marks exact']],
    ['2026-10-02 08:58', 'es', 'Gmail', '[Necesito|necesitar present:1s] el reporte por el lunes.',
      ['por', 'para', 'Para gives a deadline.', 'por_para words']],
    ['2026-10-02 19:27', 'es', 'WhatsApp', '[Traigo|traer present:1s] tacos por todos.',
      ['por todos', 'para todos', 'Para says who something is for.', 'por_para words']],
    ['2026-10-03 19:21', 'ca', 'chat', 'No [sé|saber present:1s] què [farem|fer future:1p] per Nadal, però segurament [viatjarem|viatjar future:1p] a Londres.'],
    ['2026-10-03 22:26', 'es', 'chat', 'Mis vecinos [tocan|tocar present:3p] la guitarra y [cantan|cantar present:3p] toda la noche.'],
    ['2026-10-05 10:57', 'ca', 'WhatsApp', '[Heu vist|veure perfect:2p] la meva bufanda? [Crec|creure present:1s] que la [vaig deixar|deixar periphrastic_past:1s] al bar.'],
    ['2026-10-06 09:58', 'es', 'WhatsApp', 'Perdón, me [equivoqué|equivocar preterite:1s] de día.'],
    ['2026-10-06 17:40', 'ca', 'WhatsApp', '[Vull|voler present:1s] que [*vens|venir present:2s, vendre present:2s] amb nosaltres al concert.',
      ['vens', 'vinguis', 'After vull que, Catalan uses the subjunctive.', 'subjunctive reason']],
    ['2026-10-06 17:42', 'es', 'Gmail', '[Salgo|salir present:1s] por la oficina en diez minutos.',
      ['por', 'para', 'Para says where you are going.', 'por_para words']],
    ['2026-10-08 20:08', 'ca', 'chat', '[He cuinat|cuinar perfect:1s] un sopa de carbassa.',
      ['un sopa', 'una sopa', 'Sopa is feminine.', 'gender words']],
    ['2026-10-08 21:10', 'es', 'chat', 'Cuando [llegué|llegar preterite:1s], ya [habían cerrado|cerrar pluperfect:3p] el restaurante.'],
    ['2026-10-09 13:36', 'es', 'WhatsApp', 'Ya [tengo|tener present:1s] los boletos por el concierto.',
      ['por el', 'para el', 'Para says what something is for.', 'por_para words']],
    ['2026-10-10 12:14', 'es', 'WhatsApp', '[Tengo|tener present:1s] un regalo por tu hermana.',
      ['por tu', 'para tu', 'Para says who something is for.', 'por_para words']],
    ['2026-10-10 19:44', 'es', 'chat', 'En noviembre [vamos|ir present:1p, ir imperative:1p] a [poner|poner infinitive] un altar para mi abuelo.'],
    ['2026-10-11 20:16', 'ca', 'chat', "Per l'aniversari d'en Pol [vam menjar|menjar periphrastic_past:1p] pastís i [vam beure|beure periphrastic_past:1p] cava."],
    ['2026-10-11 21:53', 'es', 'chat', '[Pusimos|poner preterite:1p] la mesa afuera y mi amiga [hizo|hacer preterite:3s] enchiladas.'],
    ['2026-10-12 09:05', 'ca', 'WhatsApp', "[Passa'm|passar imperative:2s] el número d'en Jordi, sisplau."],
    ['2026-10-12 10:21', 'es', 'Gmail', '¿[Podrías|poder conditional:2s] [ayudarme|ayudar infinitive] con la presentación?'],
    ['2026-10-13 21:55', 'ca', 'chat', 'Tu [cuines|cuinar present:2s] molt bé, jo només [sé|saber present:1s] [fer|fer infinitive] truites.'],
    ['2026-10-14 16:30', 'es', 'Gmail', 'El café [es|ser present:3s] por mi jefe.',
      ['por', 'para', 'Para says who something is for.', 'por_para words']],
    ['2026-10-14 18:10', 'ca', 'chat', "[Estava|estar imperfect:1s, estar imperfect:3s] [dormint|dormir gerund] quan [m'has trucat|trucar perfect:2s]."],
    ['2026-10-15 12:42', 'ca', 'Gmail', 'Els companys [han organitzat|organitzar perfect:3p] un [dinar|dinar infinitive] i hi [anirem|anar future:1p] tots.'],
    ['2026-10-15 20:57', 'es', 'chat', 'Extraño a mi familia, pero me [gusta|gustar present:3s, gustar imperative:2s] [vivir|vivir infinitive] aquí.'],
    ['2026-10-16 17:29', 'es', 'WhatsApp', '[Llegaré|llegar future:1s] en veinte minutos, [empiecen|empezar present_subjunctive:3p] sin mí.'],
    ['2026-10-16 20:03', 'ca', 'chat', "[M'he comprat|comprar perfect:1s] una jaqueta nou i [m'encanta|encantar present:3s, encantar imperative:2s].",
      ['nou', 'nova', 'Jaqueta is feminine, so it is nova.', 'gender reason']],
    ['2026-10-17 11:12', 'ca', 'WhatsApp', 'Demà [anem|anar present:1p, anar present_subjunctive:1p] en la muntanya.',
      ['en', 'a', 'Places take a after anar.', 'prepositions words']],
    ['2026-10-17 12:18', 'es', 'WhatsApp', '[Compré|comprar preterite:1s] flores por mi abuela.',
      ['por mi', 'para mi', 'Para says who something is for.', 'por_para words']],
    ['2026-10-18 09:33', 'ca', 'WhatsApp', '[Vaig anar|anar periphrastic_past:1s] a la playa amb la Marta.',
      ['playa', 'platja', 'Playa is Spanish; Catalan says platja.', 'spelling words']],
    ['2026-10-18 12:34', 'es', 'WhatsApp', '[Espero|esperar present:1s] que [*vienes|venir present:2s] a [cenar|cenar infinitive].',
      ['vienes', 'vengas', 'After espero que, Spanish uses the subjunctive.', 'subjunctive reason']],
    ['2026-10-19 11:48', 'ca', 'WhatsApp', '[Podríem|poder conditional:1p] [quedar|quedar infinitive] dijous després de la feina.'],
    ['2026-10-19 21:16', 'es', 'chat', 'Ojalá [pudiéramos|poder imperfect_subjunctive:1p] [vernos|ver infinitive] cada semana.'],
    ['2026-10-20 13:45', 'es', 'WhatsApp', '¿Qué [haces|hacer present:2s] el sábado? [Podemos|poder present:1p] [ir|ir infinitive] al parque.'],
    ['2026-10-20 21:20', 'ca', 'chat', 'Abans no [entenia|entendre imperfect:1s, entendre imperfect:3s] res, però ara [entenc|entendre present:1s] gairebé tot.'],
    ['2026-10-21 17:07', 'ca', 'Gmail', 'Et [trucaré|trucar future:1s] quan [acabi|acabar present_subjunctive:1s, acabar present_subjunctive:3s] la reunió.'],
    ['2026-10-21 20:08', 'es', 'chat', 'Ayer [conocí|conocer preterite:1s] a tu primo, [es|ser present:3s] muy simpático.'],
    ['2026-10-22 10:26', 'ca', 'Gmail', '[*Tinc|tenir present:1s] que [tornar|tornar infinitive] els llibres a la biblioteca.',
      ['Tinc que', 'He de', 'Catalan uses haver de for obligation.', 'tenir_que words']],
    ['2026-10-22 11:02', 'es', 'WhatsApp', '[Dime|decir imperative:2s] qué [necesitas|necesitar present:2s] y lo [traigo|traer present:1s].'],
    ['2026-10-23 09:15', 'ca', 'Gmail', 'Avui [treballo|treballar present:1s] des de casa perquè [espero|esperar present:1s] un paquet.'],
    ['2026-10-23 10:39', 'es', 'Gmail', '[*Soy|ser present:1s] enfermo, hoy no [voy|ir present:1s] a la oficina.',
      ['Soy', 'Estoy', 'Use estar for how someone feels now.', 'ser_estar words']],
    ['2026-10-23 19:37', 'ca', 'chat', 'Avui [hem caminat|caminar perfect:1p] per Collserola i [hem dinat|dinar perfect:1p] al bosc.'],
    ['2026-10-23 19:51', 'es', 'chat', 'Hoy [desayuné|desayunar preterite:1s] chilaquiles y [caminé|caminar preterite:1s] por el barrio.'],
    ['2026-10-24 08:52', 'ca', 'WhatsApp', 'La meva amic [arriba|arribar present:3s, arribar imperative:2s] demà al matí.',
      ['La meva', 'El meu', 'Amic is masculine.', 'gender words']],
    ['2026-10-24 18:23', 'es', 'WhatsApp', '[Voy|ir present:1s] a [*coger|coger infinitive] el camión de las ocho.',
      ['coger', 'tomar', 'Tomar is safer in Latin America.', 'other words']],
    ['2026-10-24 21:44', 'ca', 'chat', 'Ahir [vaig anar|anar periphrastic_past:1s] al cine i [vaig sopar|sopar periphrastic_past:1s] amb en Pol.'],
    ['2026-10-25 10:11', 'es', 'chat', '[Quiero|querer present:1s] que [vengas|venir present_subjunctive:2s] a [cenar|cenar infinitive] el viernes.'],
    ['2026-10-25 12:38', 'ca', 'WhatsApp', "Vindre a les vuit, d'acord?",
      ['Vindre', 'Vindré', 'The future takes an accent: vindré.', 'accents exact']],
  ];

  /** The verb forms in History's checks (data-history.js), by id. */
  LZ.data.savedForms = {
    platja: 'Ens [veiem|veure present:1p] demà a las nou en la platja?',
    informe: 'Hola Diego, ¿me [puedes|poder present:2s] [mandar|mandar infinitive] el informe cuando lo [*tienes|tener present:2s]?',
    cine: 'Ayer yo [fui|ser preterite:1s, ir preterite:1s] al cine con mis amigo',
    pressupost: "Et adjunto el pressupost que em [vas demanar|demanar periphrastic_past:2s]. Digue'm si [tens|tenir present:2s] alguna [pregunta|preguntar present:3s, preguntar imperative:2s].",
    picnic: '[He anat|anar perfect:1s] a [comprar|comprar infinitive] pa i formatge per el pícnic',
    pluja: 'Bon dia! Com [estàs|estar present:2s] amb la pluja?',
    departamento: '[Estoy|estar present:1s] [buscando|buscar gerund] a un departamento cerca del metro',
    germana: '[Vull|voler present:1s] [anar|anar infinitive] a la playa amb la meva germana',
    reunion: 'Gracias por la reunión de ayer. [Espero|esperar present:1s] [escuchar|escuchar infinitive] de ustedes pronto.',
    tard: '[Perdona|perdonar present:3s, perdonar imperative:2s], [*vaig|anar present:1s] a [*arribar|arribar infinitive] [deu|deure present:3s] minuts tard',
    trucar: "[Truca'm|trucar imperative:2s] quan [*pots|poder present:2s]",
    pagar: 'No te [preocupes|preocupar present_subjunctive:2s], yo [pago|pagar present:1s] esta tiempo',
    sopar: '[Prefereixo|preferir present:1s] [sopar|sopar infinitive] a casa perquè demà [treballo|treballar present:1s]',
    greu: 'Em [sap|saber present:3s] greu però no [puc|poder present:1s] [venir|venir infinitive] a la reunió del dimarts.',
    puerta: '[*Estoy|estar present:1s] [*llegando|llegar gerund] en cinco minutos, me [esperas|esperar present:2s] en la puerta?',
    manejo: '[Tengo|tener present:1s] que [estudiar|estudiar infinitive] para el examen de [*manejar|manejar infinitive]',
    fotos: 'Le adjunto las fotos que me [pidió|pedir preterite:3s] la semana [pasada|pasar participle].',
    pis: 'Gràcies per la teva ajuda amb el pis nou!',
    llibres: "[*M'agrada|agradar present:3s, agradar imperative:2s] molt els llibres que em [vas deixar|deixar periphrastic_past:2s]",
    pelicula: 'A qué hora [empieza|empezar present:3s, empezar imperative:2s] la pelicula?',
    projecte: '[Quedem|quedar present:1p, quedar present_subjunctive:1p] dijous per [parlar|parlar infinitive] del projecte? [Tinc|tenir present:1s] lliure la [tarda|tardar present:3s, tardar imperative:2s].',
  };

  /** What kind of mistake each of History's fixes is, by the change itself. */
  LZ.data.savedKinds = {
    'las→les': 'articles words',
    'en la→a la': 'prepositions words',
    'lo tienes→lo tengas': 'subjunctive reason',
    'yo fui→fui': 'other words',
    'amigo→amigos': 'number words',
    "Et adjunto→T'adjunto": 'elision words',
    'per el→per al': 'articles words',
    'a un departamento→un departamento': 'prepositions words',
    'playa→platja': 'spelling words',
    'vaig a arribar→arribaré': 'other words',
    'pots→puguis': 'subjunctive reason',
    'esta tiempo→esta vez': 'other words',
    'greu però→greu, però': 'punctuation exact',
    'del dimarts→de dimarts': 'prepositions words',
    'Estoy llegando→Llego': 'other words',
    'me esperas→¿me esperas': 'inverted_marks exact',
    'de manejar→de manejo': 'spelling words',
    "M'agrada→M'agraden": 'spelling words',
    'A qué→¿A qué': 'inverted_marks exact',
    'pelicula→película': 'accents exact',
  };

  // ---- LZ.writing ----

  const parse = (marked) => {
    const units = [];
    let text = '';
    let from = 0;
    for (const match of marked.matchAll(/\[(\*?)([^|\]]*)\|([^\]]*)\]/g)) {
      text += marked.slice(from, match.index);
      const readings = match[3].split(', ').map((reading) => {
        const [lemma, cell] = reading.split(' ');
        return { lemma, cell };
      });
      units.push({ start: text.length, form: match[2], corrected: match[1] === '*', readings });
      text += match[2];
      from = match.index + match[0].length;
    }
    return { text: text + marked.slice(from), units };
  };

  let rows = null;
  let samples = [];
  /** The sentences above as saved checks: c1, c2, … */
  const own = () => {
    if (rows !== LZ.data.writing) {
      rows = LZ.data.writing;
      samples = rows.map(([when, language, place, marked, ...changes], at) => ({
        id: `c${at + 1}`, at: new Date(when.replace(' ', 'T')).getTime(), language, ...(place === 'chat' ? { origin: 'chat', app: null, chat: { id: null, title: null } } : { origin: 'app', app: place }),
        ...parse(marked), changes: changes.map(([from, to, why, group]) => ({ kind: 'fix', from, to, why, group, impact: 7, confidence: 9, decision: 'accepted' })),
      }));
    }
    const deleted = LZ.store.get('writingDeleted', []);
    return samples.filter((check) => !deleted.includes(check.id));
  };

  const fromHistory = (check) => {
    const marked = LZ.data.savedForms[check.id];
    const parsed = marked && parse(marked);
    return { ...check, units: parsed?.text === check.text ? parsed.units : [],
      changes: check.changes.map((change) => ({ ...change, group: LZ.data.savedKinds[`${change.from}→${change.to}`] ?? (change.kind === 'fix' ? 'other words' : null) })) };
  };

  LZ.writing = {
    all: () => [...own(), ...(LZ.saved?.all() ?? []).filter((check) => check.text && !samples.includes(check)).map(fromHistory)].sort((a, b) => a.at - b.at),
  };

  // A check from the sentences above opens, and can be deleted, like the ones History lists.
  const join = () => {
    const { get, find, remove, add } = LZ.saved;
    const mine = (id) => own().find((check) => check.id === id) ?? null;
    const isMine = (id) => samples.some((check) => check.id === id);
    Object.assign(LZ.saved, {
      get(id) { return get.call(this, id) ?? mine(id); },
      find(id) { return isMine(id) ? mine(id) : find.call(this, id); },
      remove(id) {
        if (!mine(id)) return remove.call(this, id);
        const removed = mine(id);
        LZ.store.set({ writingDeleted: [...LZ.store.get('writingDeleted', []), id] });
        return removed;
      },
      add(check) {
        if (isMine(check.id)) LZ.store.set({ writingDeleted: LZ.store.get('writingDeleted', []).filter((id) => id !== check.id) });
        else add.call(this, check);
      },
    });
  };
  if (LZ.saved) join();
  else document.addEventListener('DOMContentLoaded', () => LZ.saved && join());

  const count = (items, key) => items.reduce((map, item) => map.set(key(item), (map.get(key(item)) ?? 0) + 1), new Map());
  const selected = () => LZ.store.get('language', null) ?? LZ.nav.block ?? null;
  const byCode = (a, b) => (a < b ? -1 : a > b ? 1 : 0);

  // ---- LZ.conjugations ----

  const PERSONS = ['1s', '2s', '3s', '1p', '2p', '3p'];
  const NON_FINITE = ['infinitive', 'gerund', 'participle'];
  const COMMON = ['imperfect', 'future', 'conditional', 'present_subjunctive', 'imperfect_subjunctive', 'imperative', 'perfect',
    'pluperfect', 'future_perfect', 'conditional_perfect', 'perfect_subjunctive', 'pluperfect_subjunctive'];
  const TENSES = { es: ['present', 'preterite', ...COMMON], ca: ['present', 'periphrastic_past', ...COMMON, 'preterite'] };
  const PRONOUNS = {
    ca: { short: ['jo', 'tu', 'ell', 'nos.', 'vos.', 'ells'], full: ['jo', 'tu', 'ell, ella, vostè', 'nosaltres', 'vosaltres', 'ells, elles, vostès'] },
    es: { short: ['yo', 'tú', 'él', 'nos.', 'vos.', 'ellos'], full: ['yo', 'tú', 'él, ella, usted', 'nosotros', 'vosotros', 'ellos, ellas, ustedes'] },
  };

  const sentence = (text, start) => {
    let from = 0;
    for (const [part] of text.matchAll(/[^.!?…]+[.!?…]*\s*/g)) {
      if (start < from + part.length) return part.trim();
      from += part.length;
    }
    return text.trim();
  };

  const conjugationReport = (language) => {
    const cells = new Map();
    const verbs = new Map();
    const tried = [];
    const months = new Map();
    const checks = LZ.writing.all().filter((check) => check.language === language);
    for (const check of checks) {
      for (const unit of check.units) {
        const example = { check: check.id, at: check.at, form: unit.form, sentence: sentence(check.text, unit.start) };
        if (unit.corrected) {
          tried.push(example);
          continue;
        }
        const share = 1 / unit.readings.length;
        const used = [...new Set(unit.readings.map((reading) => reading.cell))];
        const date = new Date(check.at);
        const month = date.getFullYear() * 12 + date.getMonth();
        for (const { lemma, cell } of unit.readings) {
          const stats = cells.get(cell) ?? { weight: 0, sure: 0, verbs: new Map(), examples: [] };
          cells.set(cell, Object.assign(stats, { weight: stats.weight + share, last: check.at }));
          stats.verbs.set(lemma, (stats.verbs.get(lemma) ?? 0) + share);
          const verb = verbs.get(lemma) ?? { lemma, weight: 0, cells: new Set() };
          verbs.set(lemma, Object.assign(verb, { weight: verb.weight + share, last: check.at }));
          verb.cells.add(cell);
          if (cell.includes(':')) months.set(month, (months.get(month) ?? new Set()).add(cell));
        }
        for (const cell of used) {
          const stats = cells.get(cell);
          if (used.length === 1) stats.sure += 1;
          if (!stats.examples.some((other) => other.sentence === example.sentence)) stats.examples = [example, ...stats.examples].slice(0, 3);
        }
      }
    }
    const trend = [];
    const seen = new Set();
    const known = [...months.keys()].sort((a, b) => a - b);
    for (let month = known[0]; month <= known.at(-1); month += 1) {
      const used = months.get(month) ?? new Set();
      used.forEach((cell) => seen.add(cell));
      trend.push({ month: new Date(Math.floor(month / 12), month % 12, 1), cells: used.size, total: seen.size });
    }
    const grid = (TENSES[language] ?? []).flatMap((tense) => PERSONS.map((person) => `${tense}:${person}`)).filter((cell) => cell !== 'imperative:1s');
    tried.sort((a, b) => b.at - a.at);
    return { language, checks: checks.length, cells, verbs: [...verbs.values()], tried, trend, of: grid.length, used: grid.filter((cell) => cells.has(cell)).length };
  };

  /** Words hold their accents apart: "é" is "e" and a mark. */
  const fold = (text) => text.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
  const byUse = (a, b) => b.weight - a.weight || b.last - a.last || byCode(a.lemma, b.lemma);

  LZ.conjugations = {
    PERSONS, NON_FINITE, TENSES,
    covers: (language) => language in TENSES,
    language() {
      const [most] = [...count(LZ.writing.all().filter((check) => check.language in TENSES), (check) => check.language)].sort((a, b) => b[1] - a[1]);
      return selected() ?? most?.[0] ?? 'es';
    },
    report: conjugationReport,
    tense: (tense, language) => LZ.s(tense === 'preterite' && language === 'ca' ? 'lab_conjugations_tense_simple_past' : `lab_conjugations_tense_${tense}`),
    person: (person) => LZ.s(`lab_conjugations_person_${person}`),
    pronoun: (person, language) => PRONOUNS[language].short[PERSONS.indexOf(person)],
    pronouns: (person, language) => PRONOUNS[language].full[PERSONS.indexOf(person)],
    /** "Present, yo", or "Infinitive". */
    title(cell, language) {
      const [tense, person] = cell.split(':');
      const name = this.tense(tense, language);
      return person ? LZ.s('lab_conjugations_cell_summary', name, this.pronoun(person, language).replace('.', '')) : name;
    },
    /** 2.5, or 3. */
    number: (weight) => String(Math.round(weight * 10) / 10),
    uses(weight) {
      const tenths = Math.round(weight * 10);
      return LZ.plural('lab_conjugations_uses', tenths === 10 ? 1 : Math.max(2, Math.floor(tenths / 10)), this.number(weight));
    },
    /** VerbList.kt: every verb of the report, or those of one cell with their uses there. */
    verbs(report, cell = null) {
      const order = [...TENSES[report.language], ...NON_FINITE];
      const inCell = cell && (report.cells.get(cell)?.verbs ?? new Map());
      return report.verbs.filter((verb) => !cell || inCell.has(verb.lemma)).map((verb) => ({
        ...verb, weight: cell ? inCell.get(verb.lemma) : verb.weight, cells: verb.cells.size,
        tenses: [...new Set([...verb.cells].map((it) => it.split(':')[0]))].sort((a, b) => order.indexOf(a) - order.indexOf(b)),
      })).sort(byUse);
    },
    sorts: (cell) => cell ? ['used', 'az'] : ['used', 'forms', 'az'],
    arrange(verbs, sort, query, language) {
      const needle = fold(query.trim());
      const matching = verbs.filter((verb) => fold(verb.lemma).includes(needle));
      if (sort === 'forms') return matching.sort((a, b) => b.cells - a.cells || byUse(a, b));
      if (sort === 'az') return matching.sort((a, b) => a.lemma.localeCompare(b.lemma, language));
      return matching.sort(byUse);
    },
    /** What a verb's row says under it. */
    summary(verb, report, cell) {
      return cell ? this.uses(verb.weight)
        : LZ.plural('lab_conjugations_page_verb_forms', verb.cells, verb.cells, verb.tenses.map((tense) => this.tense(tense, report.language)).join(LZ.s('status_separator')));
    },
    openVerb: (lemma, language) => LZ.nav.open(`word:x:${language}:${lemma}/v`),
  };

  // ---- LZ.patterns ----

  const KINDS = ['accents', 'inverted_marks', 'capitals', 'punctuation', 'elision', 'tenir_que', 'ser_estar', 'por_para', 'gender',
    'number', 'agreement', 'articles', 'prepositions', 'subjunctive', 'verb_forms', 'spelling', 'other'];
  const BUCKETS = 6;
  const newest = (a, b) => b.at - a.at;

  const trendOf = (examples, times) => {
    const seen = [...new Map(examples.map((example) => [example.check, example.at])).values()];
    if (times.length < 8 || seen.length < 3) return 'unknown';
    const sorted = [...times].sort((a, b) => a - b);
    const split = sorted[Math.floor(sorted.length / 2)];
    const older = sorted.filter((at) => at < split).length;
    const newer = sorted.length - older;
    if (!older || !newer) return 'unknown';
    const change = seen.filter((at) => at >= split).length / newer - seen.filter((at) => at < split).length / older;
    return change <= -0.15 ? 'fewer' : change >= 0.15 ? 'more' : 'steady';
  };

  const patternReport = (language) => {
    const texts = new Set();
    // The same text checked again counts once: its newest check.
    const checks = LZ.writing.all().filter((check) => !language || check.language === language).sort(newest)
      .filter((check) => !texts.has(check.text) && texts.add(check.text));
    const examples = checks.flatMap((check) => check.changes.filter((change) => change.decision === 'accepted' && change.group).map((change) => {
      const [kind, basis] = change.group.split(' ');
      return { check: check.id, at: check.at, chat: check.origin === 'chat', from: change.from, to: change.to, why: change.why, kind, basis };
    }));
    const times = checks.map((check) => check.at);
    const first = Math.min(...times);
    const last = Math.max(...times);
    const patterns = KINDS.filter((kind) => kind !== 'other').map((kind) => {
      const list = examples.filter((example) => example.kind === kind);
      const buckets = Array(BUCKETS).fill(0);
      for (const { at } of list) buckets[Math.min(BUCKETS - 1, Math.floor(((at - first) / Math.max(1, last - first)) * BUCKETS))] += 1;
      const tidy = (text) => text.trim().replace(/\s+/g, ' ').toLowerCase();
      const pairs = [...count(list, (example) => JSON.stringify([tidy(example.from), tidy(example.to)]))]
        .map(([key, times]) => { const [from, to] = JSON.parse(key); return { from, to, count: times }; })
        .sort((a, b) => b.count - a.count || byCode(a.from, b.from) || byCode(a.to, b.to));
      return { kind, examples: list, checks: new Set(list.map((example) => example.check)).size, trend: trendOf(list, times), buckets, pairs,
        bases: [...new Set(list.map((example) => example.basis))] };
    }).filter((pattern) => pattern.checks > 1).sort((a, b) => b.checks - a.checks || b.examples.length - a.examples.length);
    const grouped = new Set(patterns.map((pattern) => pattern.kind));
    return { patterns, unpatterned: examples.filter((example) => !grouped.has(example.kind)), counted: checks.length,
      since: checks.length ? first : null, until: checks.length ? last : null, ids: checks.map((check) => check.id) };
  };

  /** What the model answers, by the language it is asked about. */
  LZ.data.explanations = {
    ca: {
      summary: 'You leave out fewer accents than you used to. Tenir que for obligation keeps coming back, and so does the gender of everyday nouns.',
      tips: [['tenir_que', 'Say he de before the verb: he de comprar pa, has de venir.'],
        ['gender', 'Learn each noun with its article: la taula, la sopa, la bicicleta.'],
        ['accents', 'Però, també and perquè always carry one.']],
    },
    es: {
      summary: 'Questions still lose their opening ¿, though less than in June. Por turns up where para belongs, and ser where estar does.',
      tips: [['por_para', 'Use para for who something is for, and for deadlines: para ti, para el lunes.'],
        ['ser_estar', 'Use estar for places and for how someone is right now: estoy cansado.'],
        ['inverted_marks', 'Open a question with ¿ even when it is short: ¿Vienes?']],
    },
    all: {
      summary: 'Each language lends its habits to the other: tenir que in Catalan, and por where Spanish wants para.',
      tips: [['tenir_que', 'In Catalan, say he de before the verb: he de comprar pa.'],
        ['por_para', 'In Spanish, use para for who something is for: para ti.'],
        ['accents', 'Però, també and también always carry one.']],
    },
  };

  LZ.patterns = {
    KINDS,
    language: selected,
    report: patternReport,
    kind: (kind) => LZ.s(`lab_patterns_kind_${kind}`),
    about: (kind) => LZ.s(`lab_patterns_about_${kind}`),
    trend: (trend) => LZ.s(`lab_patterns_trend_${trend}`),
    basis: (basis) => LZ.s(`lab_patterns_basis_${basis}`),
    times: (pattern) => LZ.plural('lab_patterns_times_in_checks', pattern.checks, pattern.examples.length, pattern.checks),
    change: ({ from, to }, name = 'lab_patterns_change') => LZ.s(name, from.trim() ? from : LZ.s('lab_patterns_deleted_text'), to.trim() ? to : LZ.s('lab_patterns_deleted_text')),
    /** A bar's height in per cent of the busiest one; none is the short grey line. */
    bars(buckets) {
      const most = Math.max(1, ...buckets);
      return buckets.map((times, key) => ({ key, look: times ? '' : 'is-none', height: times ? `${(times / most) * 100}%` : '2px' }));
    },
    /** One explanation is kept at a time. It goes when a check it used is deleted. */
    explanation(language) {
      const saved = LZ.store.get('patternExplanation', null);
      if (!saved || saved.language !== language) return null;
      const { ids } = patternReport(language);
      return saved.ids.every((id) => ids.includes(id)) ? { ...saved, outdated: ids.length > saved.ids.length } : null;
    },
    get explaining() { return LZ.store.get('patternExplaining', false); },
    explain(language) {
      LZ.store.set({ patternExplaining: true });
      setTimeout(() => LZ.store.set({ patternExplaining: false, patternExplanation: this.answer(language) }), 1800);
    },
    answer(language) {
      const { ids, patterns } = patternReport(language);
      const { summary, tips } = LZ.data.explanations[language ?? 'all'] ?? LZ.data.explanations.all;
      const present = patterns.map((pattern) => pattern.kind);
      return { language, ids, at: LZ.now, service: LZ.settings?.get().service ?? 'gemini', summary, tips: tips.filter(([kind]) => present.includes(kind)) };
    },
    forget: () => LZ.store.set({ patternExplanation: null }),
  };
})();
