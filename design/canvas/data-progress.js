// What Progress shows, counted the way the app counts it, from everything the writer has written: History's checks
// (data-history.js), the older ones in data-conjugations.js and the chat messages below. Delete one in History, or send a
// message in Chat, and every number follows. Load it after those two.
//
//   LZ.messages.all(language)       every one, oldest first, with its time; LZ.messages.found() is the languages written in
//   LZ.words.index(language)        core/words/WordIndex.kt: forms, lexemes, lemmas and totals
//   LZ.words.shown(view)            a Words page's rows, coverage and chart for LZ.words.view(language, level)
//   LZ.words.context(use)           the sentence around one use
//   LZ.time.report(language)        core/time/TimeReport.kt and SpeedTrend.kt
//   LZ.reliance.report(language)    core/chat/TranslationReliance.kt
(() => {
  const LZ = (window.LZ ??= {});
  LZ.data ??= {};
  /** Tuesday 17 November 2026, 14:20: today, on every screen. */
  LZ.now ??= new Date(2026, 10, 17, 14, 20).getTime();
  const DAY = 86_400_000;

  // ---- Sample content ----

  // Chat messages, so every recent week has a few to time: month and day, time, text. Written like data-conjugations.js:
  // [form|its verb and cell], and {wrong>right>why>kind} is a fix. They join its sentences, and History from 26 October on.
  const messages = {
    ca: `0928 1902 Hola! Avui [he treballat|treballar perfect:1s] tot el dia i [estic|estar present:1s] [cansat|cansar participle].
0929 2011 No [sé|saber present:1s] [cuinar|cuinar infinitive] gaire bé, però [m'agrada|agradar present:3s, agradar imperative:2s] [provar|provar infinitive] receptes noves.
1001 1940 El meu plat [preferit|preferir participle] [és|ser present:3s] l'arròs amb verdures.
1005 1912 Diumenge [vam caminar|caminar periphrastic_past:1p] quatre hores i [vam dinar|dinar periphrastic_past:1p] en un poble petit.
1005 1915 El camí [era|ser imperfect:1s, ser imperfect:3s] bonic, però al final em [feien|fer imperfect:3p] mal els peus.
1008 2110 [M'agradaria|agradar conditional:1s, agradar conditional:3s] [tornar-hi|tornar infinitive] a la primavera.
1013 2026 Aquesta setmana [tinc|tenir present:1s] molta feina i poc temps.
1015 2104 Demà [he|haver present:1s] de [presentar|presentar infinitive] el projecte davant de tot l'equip.
1019 1920 La presentació [va anar|anar periphrastic_past:3s] bé, tothom [va fer|fer periphrastic_past:3s] [preguntes|preguntar present:2s].
1021 2052 [Estic|estar present:1s] [llegint|llegir gerund] un llibre sobre la història de la ciutat.
1026 1858 Ja em [trobo|trobar present:1s] millor, gràcies per [preguntar|preguntar infinitive].
1027 1924 Ella [parla|parlar present:3s, parlar imperative:2s] molt ràpid i de vegades em [perdo|perdre present:1s].
1028 2036 Li [vaig demanar|demanar periphrastic_past:1s] que [parlés|parlar imperfect_subjunctive:1s, parlar imperfect_subjunctive:3s] més a poc a poc.
1029 2112 [Vam parlar|parlar periphrastic_past:1p] de la feina, de la família i de la ciutat.
1103 2003 [Estic|estar present:1s] [buscant|buscar gerund] un pis més gran amb un balcó.
1103 2006 El lloguer [és|ser present:3s] molt car al centre.
1104 2125 Demà [vaig|anar present:1s] a [veure|veure infinitive] un pis al barri de Gràcia.
1105 2048 El pis [era|ser imperfect:1s, ser imperfect:3s] lluminós, però la [cuina|cuinar present:3s, cuinar imperative:2s] [era|ser imperfect:1s, ser imperfect:3s] massa petita.
1106 1937 [Crec|creure present:1s] que [buscaré|buscar future:1s] una mica més.
1109 1944 [He trobat|trobar perfect:1s] un pis que [m'agrada|agradar present:3s, agradar imperative:2s] molt, prop {de el>del>De and el join as del.>other words} mar.
1111 2101 El propietari [és|ser present:3s] amable i [respon|respondre present:3s, respondre imperative:2s] molt ràpid.
1113 1908 [Necessitaré|necessitar future:1s] [ajuda|ajudar present:3s, ajudar imperative:2s] per [moure|moure infinitive] el sofà i la taula.`,
    es: `1026 2027 El domingo [corrí|correr preterite:1s] diez kilómetros en el parque.
1029 1949 Me [*{duelen>duele>One leg, so the verb is singular.>spelling words}|doler present:3p] la pierna, pero [estoy|estar present:1s] contento.
1105 2120 [Entendí|entender preterite:1s] casi todo sin subtítulos.
1107 2058 La historia [era|ser imperfect:1s, ser imperfect:3s] triste, pero el final me [gustó|gustar preterite:3s].
1110 2111 [Espero|esperar present:1s] que [*{vienes>vengas>After espero que, Spanish uses the subjunctive.>subjunctive reason}|venir present:2s] a mi fiesta el sábado.
1112 2035 [Voy|ir present:1s] a [preparar|preparar infinitive] tacos y agua de jamaica.
1114 2312 [Vinieron|venir preterite:3p] veinte personas y [bailamos|bailar present:1p, bailar preterite:1p] hasta [tarde|tardar present_subjunctive:1s, tardar present_subjunctive:3s].
1115 1210 La fiesta [estuvo|estar preterite:3s] padrísima, gracias por [venir|venir infinitive].`,
  };

  // Written forms and what the app's morphology says they are: "vaig anar/v", "la el/art+ella/pron". A word alone is its
  // own dictionary form, part of speech unknown. After = are the deck's rows, when they aren't the same (~ marks a match by
  // spelling only), and after another = its lemmas.
  LZ.data.lexicon = {
    ca: 'la el/art+ella/pron;a a/prep;i i/conj;de de/prep;el el/art+ell/pron;que que/pron;un un/art+un/num;amb amb/prep;els el/art+ell/pron;per per/prep;molt molt/det+molt/adv+molt/adj;vam anar/v;al a/prep+el/art;en en/pron+en/prep;vaig anar/v;he haver/v;tinc tenir/v;no no/adv;però però/conj;anar anar/v;em jo/pron;quan quan/conj;avui avui/adv;demà demà/adv;estic estar/v;agrada agradar/v;bé bé/adv;casa casa/n;meva meu/det;parlar parlar/v;perquè perquè/conj;poc poc/det+poc/adj;sopar sopar/v+sopar/n;vull voler/v;és ser/v;abans abans/adv;era ser/v;espero esperar/v;fer fer/v;hi hi/pron;més més/adv;nou nou/num+nou/adj;tard tard/adv;tot tot/det+tot/adj;una un/art;veure veure/v;ahir ahir/adv;aquest aquest/det;arribar arribar/v;cada cada/det;català català/adj;comprar comprar/v;del de/prep+el/art;des des/prep;dos dos/num;ja ja/adv;les el/art+ella/pron;llibres llibre/n=llibre+llibre/n;meus meu/det;molta molt/det+molt/adj;petit petit/adj;puc poder/v;quedar quedar/v;si si/conj;sé saber/v;tu tu/pron;venir venir/v;agradaria agradar/v;ajuda ajudar/v+ajuda/n;anem anar/v;anirem anar/v;aquesta aquest/det;buscant buscar/v;caminar caminar/v;castellers casteller/n;com com/conj;crec creure/v;cuinar cuinar/v;deixar deixar/v;demanar demanar/v;dinar dinar/v+dinar/n;ella ella/pron;ens nosaltres/pron;entenc entendre/v;es es/pron;et tu/pron;gran gran/adj;gràcies gràcies/interj;has haver/v;hem haver/v;massa massa/adv;matí matar/v;me jo/pron;meu meu/det;millor millor/adj;nosaltres nosaltres/pron;parla parlar/v;pel per/prep+el/art;prop prop/adv;ràpid ràpid/adj;sap saber/v;tornar tornar/v;tothom tothom/pron;treballo treballar/v;truca trucar/v;va anar/v;van anar/v;vas anar/v;veiem veure/v;vens venir/v+vendre/v;veïns veïn/n;vols voler/v;acabar acabar/v;acabi acabar/v;agafeu agafar/v;agradava agradar/v;alguna algun/det;alta alt/adj;amable amable/adj;amics amic/n=amic+amic/n;anat anar/v;aneu anar/v;anys any/n=any/n+any;aprendria aprendre/v;aprenent aprendre/v;ara ara/adv;arriba arribar/v;arribat arribar/v;arribes arribar/v;avis avi/n=avi+avi/n;beure beure/v;bicicleta ==bicicleta;bon bo/adj;bonic bonic/adj;buscaré buscar/v;cafe =~cafè;caminat caminar/v;cansat cansar/v+cansat/adj;car car/adj;catalana català/adj;cava =~cavar;cinc cinc/num;claus clau/n=clau+clau/n;començat començar/v;companys company/n=company+company/n;compraré comprar/v;comprat comprar/v;conèixer conèixer/v;cosins cosí/n;costat costar/v;cridava cridar/v;cuina cuinar/v;cuinat cuinar/v;cuines cuinar/v;curs cur/n;córrer córrer/v;davant davant/prep;dema =~demà/adv;després després/adv;deu deu/num+deure/v;digues dir/v;dinat dinar/v;dormint dormir/v;dormo dormir/v;encanta encantar/v;ensenyar ensenyar/v;entenia entendre/v;entrar entrar/v;enviar enviar/v;estava estar/v;estem estar/v;estudiar estudiar/v;estàs estar/v;expliquis explicar/v;fa fer/v;fan fer/v;farem fer/v;feien fer/v;fins fins/prep;focs foc/n=foc+foc/n;fotos foto/n;funciona funcionar/v;funcionava funcionar/v;gaire gaire/adv;gairebé gairebé/adv;gens gen/n;gracies gracia/n;ha haver/v;han haver/v;havia haver/v;havien haver/v;heu haver/v;ho ho/pron;hola hola/interj;hora hora/n;hores hora/n;jo jo/pron;li ell/pron;llegeixo llegir/v;llegint llegir/v;llegit llegir/v;lliure lliure/adj;llogar llogar/v;lluny lluny/adv;mal mal/adv;marxar marxar/v;menjar menjar/v;menjàvem menjar/v;minuts minut/n=minut/n+minut;moltes molt/det+molt/adj;moure moure/v;necessitaré necessitar/v;necessitem necessitar/v;necessito necessitar/v;només només/adv;noves nou/adj;o o/conj;on on/adv;organitzat organitzar/v;para parar/v;parlat parlar/v;parlés parlar/v;passa passar/v;passar passar/v;passaré passar/v;perdo perdre/v;perdona perdonar/v;perdut perdre/v;petita petit/adj;peus peu/n=peu/n+peu;podríem poder/v;pots poder/v;prefereixo preferir/v;preferit preferir/v;pregunta preguntar/v+pregunta/n;preguntar preguntar/v;preguntes preguntar/v;prenc prendre/v;presentar presentar/v;provar provar/v;puguis poder/v;pujar pujar/v;quatre quatre/num;quedem quedar/v;què què/pron;receptes recepta/n;regal regal/n;res res/pron;respon respondre/v;segurament segurament/adv;sempre sempre/adv;sento sentir/v;setmanes setmana/n=setmana+setmana/n;sisplau sisplau/interj;sobre sobre/prep;sopa sopar/v;sopat sopar/v;tarda tardar/v;tens tenir/v;teva teu/det;tingués tenir/v;tomaquets tomaquet/n;tots tot/det+tot/adj;treballa treballar/v;treballaré treballar/v;treballat treballar/v;treballava treballar/v;trobat trobar/v;trobo trobar/v;trucaré trucar/v;trucat trucar/v;truites truita/n;té tenir/v;uns un/art;ve venir/v;vegades vegada/n=vegada+vegada/n;verbs verb/n;verdures verdura/n==verdura;viatjarem viatjar/v;vindrà venir/v;visc viure/v;viscut viure/v;visitar visitar/v;visitava visitar/v;vist veure/v;vivíem viure/v;vosaltres vosaltres/pron;vuit vuit/num',
    es: 'la el/art+ella/pron;el el/art;a a/prep=a/other;y y/conj;por por/prep;en en/prep;me yo/pron;de de/prep;mi mío/det;que que/pron;al a/prep+el/art=el/art+al=el+a+al;con con/prep;cuando cuando/conj;mis mío/det=mío/det+mi/n;ayer ayer/adv;es ser/v;espero esperar/v;estoy estar/v;hoy hoy/adv;pero pero/conj;un un/art+uno/num;fiesta =fiesta/n;las el/art+ella/pron;muy mucho/adv+muy/adv;no no/adv;te tú/pron;tengo tener/v;voy ir/v;ya ya/adv;yo yo/pron;compré comprar/v;ir ir/v;lo el/art+él/pron;mañana mañana/adv=mañana/n;minutos minuto/n;mucho mucho/det+mucho/adv+mucho/adj;oficina =oficina/n;para para/prep;puedes poder/v;quiero querer/v;qué qué/pron;tacos taco/n;tiempo =tiempo/n;tu tuyo/det;vienes venir/v;amiga =amigo/n;amigos amigo/n;anoche =anoche/adv;aquí aquí/adv;café =café/n;casi casi/adv;cenar cenar/v;cerca cerca/adv;cine =cine/n;concierto =concierto/n;del de/prep+el/art=de/prep+el/art+del;diez diez/num;era ser/v;fui ser/v+ir/v;gracias gracias/interj=gracias/n;gusta gustar/v;hablar hablar/v;he haber/v;hermana =hermano/n;hora hora/n;juntos junto/n=junto/adj;los el/art+él/pron;mandar mandar/v;metro =metro/n;nunca nunca/adv;ocho ocho/num;parque =parque/n;playa =playa/n;primo =primo/n;regalo regalar/v+regalo/n;semana =semana/n;sin sin/prep;soy ser/v;sábado =sábado/n;tienes tener/v;toda todo/det+todo/adj;todo todo/det+todo/adj;todos todo/det+todo/adj;traigo traer/v;ustedes usted/pron;vamos ir/v;veinte =veinte/num;vemos ver/v;viernes =viernes/n;abuela =abuelo/n;abuelo =abuelo/n;afuera =aforar/v;agua =agua/n;aguacates aguacate/n;ahora ahora/adv;altar =altar/n;alto alto/adj;amigo =amigo/n;antes antes/adv;aprendo aprender/v;archivo =archivo/n;avísame avisar/v;ayudarme ayudar/v;año =año/n;bailamos bailar/v;barrio =barrio/n;boletos boleto/n;buen =~bueno/interj;buena bueno/adj=buena/n=bueno+buena;bueno bueno/interj+bueno/adj;buscando buscar/v;cada cada/det;calle =calle/n;caminé caminar/v;camión =camión/n;cansado cansar/v+cansado/adj;cantan cantar/v;casa casa/n;celebramos celebrar/v;cerrado cerrar/v+cerrado/adj;chilaquiles chilaquil/n;cinco cinco/num;ciudad =ciudad/n;coger coger/v;comiendo comer/v;comimos comer/v;comiste comer/v;compartíamos compartir/v;compañeros compañero/n;conocerla conocer/v;conocí conocer/v;contento contento/adj;corrí correr/v;dejaste dejar/v;delicioso =delicioso/adj;departamento =departamento/n;desayuné desayunar/v;descansa descansar/v;diciembre =diciembre/n;dijo decir/v;dime decir/v;direccion =~dirección/n;domingo =~domingo/n;donde donde/pron;duelen doler/v;día =día/n;días día/n;empiecen empezar/v;empieza empezar/v;encantaría encantar/v;enchiladas enchilada/n;enfermo enfermo/adj=enfermo/n;enseñarles enseñarl/n=enseñar/v;entendí entender/v;equivoqué equivocar/v;escuchar escuchar/v;español español/adj;esperas esperar/v;esquina =esquina/n;esta este/det;estaba estar/v;este este/det;estudiar estudiar/v;estudiaría estudiar/v;estudio estudiar/v=estudio/n+estudiar/v;estuvo estar/v;está estar/v;examen =examen/n;extraño extraño/adj;familia =familia/n;favor =favor/n;final =final/n;flores flor/n;foto =foto/n;fotos foto/n;fuimos ser/v+ir/v;futbol =fútbol/n;gente =gente/n;gimnasio =gimnasio/n;guitarra =guitarra/n;gustó gustar/v;hablo hablar/v;habían haber/v;haces hacer/v;hasta hasta/prep;hermano =hermano/n;hice hacer/v;historia =historia/n;hizo hacer/v;hola hola/interj;hospital =hospital/n;idea =idea/n;ido ir/v;informe =informe/n;jefe =jefe/n;jugaba jugar/v;kilómetros kilómetro/n;le él/pron;leído leer/v;libro =libro/n;llamo llamar/v;llaves llave/n;llegando llegar/v;llegaron llegar/v;llegaré llegar/v;llegaste llegar/v;llegues llegar/v;llegué llegar/v;llevo llevar/v;lloviendo llover/v;lunes =lunes/n;mamá =papá/n;mando mandar/v=mandar/v+mando/n;manejar manejar/v;media medio/adj=medio/n;mejor mejor/adj;mercado =mercado/n;mesa =mesa/n;mándame mandar/v;más más/adv;médico =médico/n;mí mí/pron;nadamos nadar/v;necesitas necesitar/v;necesito necesitar/v;niño =niño/n;noche =noche/n;nos nosotros/pron;noviembre =noviembre/n;ojalá ojalá/interj=ojalá/adv;pago pagar/v+pago/n;pasada pasar/v;pelicula =~película/n;perdón =perdón/n;personas persona/n;pidió pedir/v;pierna =pierna/n;podemos poder/v;podrías poder/v;poner poner/v;postre =postre/n;preocupes preocupar/v;preparamos preparar/v;preparar preparar/v;presentación =presentación/n;primera primero/adj;primos primo/n;pronto pronto/adv;próximo próximo/adj;pudiéramos poder/v;puedas poder/v;puedo poder/v;puerta =puerta/n;pusimos poner/v;quedó quedar/v;quieres querer/v;reporte =reporte/n;restaurante =restaurante/n;reunión =reunión/n;salgo salir/v;salir salir/v;septiembre =septiembre/n;si si/conj;simpático simpático/adj;sobre sobre/prep;subtítulos subtítulo/n;tambien =también/adv;tarde tarde/adv+tardar/v;tengas tener/v;teníamos tener/v;ti tú/pron;tocan tocar/v;trabaja trabajar/v;trabajo trabajar/v+trabajo/n;tres tres/num;triste triste/adj;tuviera tener/v;tíos tío/n;van ir/v;vas ir/v;vecinos vecino/n;vendrá venir/v;vengas venir/v;venir venir/v;vernos ver/v;vez =vez/n;viajar viajar/v;viaje viajar/v+viaje/n;vienen venir/v;vinieron venir/v;vivir vivir/v;vivo vivir/v=vivir/v+vivo/adj;vivía vivir/v',
  };

  // The bundled decks: the most frequent words of assets/lab_vocab_<language>.csv as the app groups them, by lexeme and
  // by lemma. The top of each, then "word:rank" for the ones below it that the writer has used. The app shows 5,000.
  // Spanish has no list of lemmas: its top ones are the lexemes in the same order.
  LZ.data.decks = {
    ca: { size: 5000, lexemes: 'el/art;ell/pron;de/prep;ella/pron;ser/v;que/pron;no/adv;a/prep;un/art;haver/v;anar/v;i/conj;jo/pron;en/pron;per/prep;un/num;tu/pron;estar/v;en/prep;fer/v;què/pron;tenir/v;poder/v;ho/pron;es/pron;amb/prep;dir/v;aquest/det;saber/v;meu/det;això/pron;tot/det;tot/adj;si/conj;com/conj;voler/v;bé/adv;hi/pron;però/conj;sí/adv;seu/det;veure/v;aquí/adv;més/adv;molt/det;molt/adj;teu/det;nosaltres/pron;molt/adv;cosa/n;ja/adv;ara/adv;passar/v;seure/v;donar/v;creure/v;quan/conj;cap/det;cap/prep;res/pron;només/adv;on/adv;vosaltres/pron;sentir/v;pensar/v;bo/adj;tornar/v;deixar/v;algun/det;parlar/v;altre/det;altre/adj;qui/pron;venir/v;morir/v;així/adv;o/conj;portar/v;trobar/v;perquè/conj;acord;nostre/det;esperar/v;mai/adv;mirar/v;gràcies/interj;dos/num;necessitar/v;matar/v;senyor;casa/n;home;tan/adv;semblar/v;temps;mateix/adj;potser/adv;acabar/v;pare;fins/prep;encara/adv;quin/det;agradar/v;també/adv;hola/interj;dia;sortir/v;nit;sobre/prep;ni/conj;vida;déu;gent;sempre/adv;després/adv;millor/adj;algú/pron;nou/adj;quedar/v;posar/v;arribar/v;sol/adj;gran/adj;any/n;conèixer/v;entendre/v;abans/adv;ajudar/v;vostè/pron;mare;sense/prep;aquell/det;primer/adj;segur/adj;escoltar/v;tant/adv;viure/v;llavors/adv;allà/adv;ningú/pron;dona/n;veritat;mica;estimar/v;lloc;començar/v;fora/adv;doncs/conj;plaure/v;perdre/v;seguir/v;fill;vinga/interj;oi/interj;oh/interj;vostre/det;deure/v;vegada;moment;hora/n;quant/det;clar/adj;partir/v;importar/v;entrar/v;trucar/v;prendre/v;des/prep;prou/adv;agafar/v;recordar/v;demanar/v;treure/v;preguntar/v;merda;buscar/v;massa/adv;home/n;marxar/v;ei/interj;manera;cop;volar/v;intentar/v;porta/n;món;menjar/v;treballar/v;parar/v;tres/num;petit/adj;durar/v;suposar/v;feina;únic/adj;nou/num;nom;cada/det;rei;diner/n;raó;germà;amic;qualsevol/adj;mal/adv;caldre/v;aconseguir/v;avui/adv;família;dí/n;costar/v;policia;últim/adj;segon/adj;amor;noi;enviar/v;durant/prep;noia;greu;debò;tothom/pron;terra;canviar/v;explicar/v;punt;idea;cotxe;problema;robar/v;lluitar/v;fondre/v;deu/num;obrir/v;servir/v;entre/prep;guerra;provar/v;ciutat;perdonar/v;valer/v;colló/n;sang;car/adj;poc/det;poc/adj;fotre/v;amic/n;dormir/v;dia/n;contra/prep;noi/n;tractar/v;demà/adv;vell/adj;vegada/n;pagar/v;pas/n;ajuda/n;córrer/v;eh/interj;cas;tard/adv:270;beure/v:273;vendre/v:281;camí:296;davant/prep:298;història:299;cinc/num:303;mes:305;respondre/v:312;gaire/adv:314;comprar/v:321;moure/v:327;funcionar/v:328;bonic/adj:332;ràpid/adj:333;encantar/v:339;minut/n:341;cridar/v:342;any:343;ensenyar/v:352;llegir/v:355;quatre/num:357;setmana:365;lliure/adj:367;final:377;pujar/v:379;sopar/v:384;poble:385;germana:386;foc:390;prop/adv:392;ahir/adv:394;alt/adj:401;llum:415;pregunta/n:420;lluny/adv:425;gairebé/adv:426;sopar/n:427;festa:466;equip:476;número:491;presentar/v:497;sisplau/interj:499;caminar/v:512;setmana/n:519;aprendre/v:521;preferir/v:535;visitar/v:536;llibre:549;mar:589;tardar/v:590;regal/n:612;amable/adj:655;taula:657;clau:660;cafè:662;minut:673;reunió:680;company:681;digue:682;gen/n:683;cansar/v:699;peu/n:706;vuit/num:724;cansat/adj:733;cuinar/v:740;tren:753;centre:769;banc:771;peu:807;bosc:822;foto/n:825;segurament/adv:890;pis:893;finestra:899;avi:909;viatjar/v:917;estudiar/v:928;bar:943;diari:953;aniversari:988;clau/n:1051;pa:1077;company/n:1083;dinar/n:1098;estiu:1115;dinar/v:1139;llibre/n:1148;pastís:1149;muntanya:1150;gracia/n:1196;soroll:1261;torre:1264;despatx:1274;organitzar/v:1365;cua:1371;mercat:1386;projecte:1391;concert:1427;pero:1472;estació:1488;platja:1536;dissabte:1578;formatge:1625;diumenge:1626;parc:1637;pluja:1672;jaqueta:1679;paquet:1721;dilluns:1724;propietari:1738;dijous:1740;cur/n:1755;las:2029;barri:2053;vindre:2072;dimarts:2089;veïn/n:2231;llogar/v:2245;perque:2298;plat:2305;biblioteca:2344;sorra:2394;sofà:2617;lloguer:2632;primavera:3087;cine:3614;metro:3838;professora:3871;aixo:3949;supermercat:4253;recepta:4310;foc/n:4344;presentació:4548;cavar:4590;pressupost:4684;avi/n:4722', lemmas: 'el;ell;de;un;ella;ser;que;no;a;en;haver;anar;i;jo;per;tu;estar;tot;molt;fer;què;poder;tenir;ho;es;amb;dir;aquest;saber;meu;això;si;com;voler;bé;hi;però;sí;seu;cap;veure;aquí;altre;més;teu;nosaltres;cosa;ja;ara;passar;seure;donar;creure;quan;res;només;on;vosaltres;sentir;pensar;bo;tornar;deixar;algun;parlar;qui;venir;morir;així;home;o;portar;trobar;perquè;acord;nostre;esperar;mai;mirar;gràcies;nou;senyor;dia;dos;necessitar;matar;casa;tan;semblar;temps;mateix;potser;acabar;déu;pare;fins;encara;quin;any;agradar;nit;també;vida;hola;sortir;vegada;sobre;ni;gent;fill;sempre;després;millor;algú;quedar;posar;arribar;sol;gran;conèixer;mare;entendre;abans;ajudar;vostè;tant;sense;aquell;primer;segur;escoltar;lloc;viure;llavors;allà;amic;ningú;dona;mica;veritat;estimar;deure;noi;començar;fora;doncs;moment;plaure;perdre;seguir;poc;vinga;oi;oh;vostre;hora;quant;clar;partir;importar;manera;entrar;cop;trucar;prendre;des;prou;agafar;recordar;demanar;merda;massa;treure;preguntar;problema;buscar;marxar;ei;nom;noia;volar;feina;intentar;porta;món;menjar;persona;treballar;parar;dur;tres;petit;durar;suposar;rei;nen;únic;raó;diner;cada;família;mal;policia;germà;terra;qualsevol;caldre;aconseguir;cotxe;avui;punt;idea;dí;costar;greu;últim;amor;segon;enviar;durant;debò;tothom;canviar;explicar;ciutat;guerra;robar;ull;lluitar;cas;fondre;deu;obrir;servir;entre;sopar;senyora;provar;perdonar;valer;colló;sang;car;baix;filla;fotre;dormir;contra;setmana;tractar;demà:251;història:255;ajuda:256;córrer:258;minut:264;tard:267;beure:269;camí:275;vendre:279;davant:295;cinc:299;mes:302;respondre:308;gaire:311;comprar:317;moure:321;funcionar:322;bonic:327;ràpid:328;encantar:334;cridar:336;ensenyar:346;germana:347;llegir:350;quatre:351;llum:353;final:357;lliure:360;foc:367;pujar:372;poble:377;prop:387;ahir:389;alt:395;número:402;festa:408;pregunta:412;lluny:418;gairebé:419;llibre:431;peu:438;equip:440;clau:471;company:486;presentar:499;sisplau:502;caminar:515;aprendre:531;preferir:547;visitar:549;mar:577;reunió:582;tardar:602;taula:617;regal:621;dinar:631;diari:662;amable:674;cafè:685;tren:694;banc:695;digue:704;gen:706;cansar:722;finestra:734;vuit:753;centre:756;cansat:759;cuinar:763;muntanya:837;bosc:850;foto:851;pis:856;avi:859;bar:911;segurament:924;viatjar:945;estudiar:957;aniversari:1009;torre:1071;pa:1090;estiu:1120;soroll:1149;pastís:1164;gracia:1211;estació:1234;concert:1262;despatx:1287;mercat:1303;organitzar:1370;cua:1381;projecte:1402;paquet:1414;pero:1476;plat:1501;pluja:1509;propietari:1510;platja:1544;dissabte:1573;formatge:1618;diumenge:1619;parc:1632;jaqueta:1670;dilluns:1737;dijous:1755;cur:1767;las:2012;barri:2039;vindre:2057;dimarts:2075;veïn:2199;llogar:2209;perque:2262;biblioteca:2313;sorra:2359;sofà:2569;lloguer:2579;primavera:3011;recepta:3414;cine:3459;metro:3665;professora:3692;aixo:3758;supermercat:4017;bicicleta:4222;presentació:4270;cavar:4300;pressupost:4387;verdura:4807' },
    es: { size: 5000, lexemes: 'de/prep;ella/pron;que/pron;el/art;ser/v;a/other;y/conj;en/prep;él/pron;estar/v;uno/num;haber/v;yo/pron;por/prep;tener/v;se/pron;tú/pron;ir/v;con/prep;qué/pron;suyo/det;hacer/v;poder/v;para/prep;del;decir/v;este/det;todo/det;mío/det;pero/conj;si/conj;querer/v;al;sí/pron;como/conj;ése/pron;bien/adv;más/adv;ver/v;tuyo/det;saber/v;ese/det;aquí/adv;éste/pron;nosotros/pron;creer/v;ya/adv;o/conj;dar/v;deber/v;mucho/adv;otro/det;así/adv;ahora/adv;vez/n;cuando/conj;algo/pron;dejar/v;hablar/v;bueno/interj;pasar/v;nada/pron;cómo/adv;solo/adv;sentir/v;pensar/v;porque/conj;esperar/v;usted/pron;día/n;año/n;padre/n;venir/v;nuestro/det;gracias/n;cosa/n;dos/num;sin/prep;sobre/prep;alguno/det;señor/n;mirar/v;hombre/n;tiempo/n;también/adv;mismo/adj;necesitar/v;casa/n;llevar/v;tan/adv;entonces/adv;encontrar/v;volver/v;llamar/v;parecer/v;nuevo/adj;mejor/adj;primero/adj;verdad/n;hasta/prep;quién/pron;vida/n;nunca/adv;tomar/v;quedar/v;grande/adj;llegar/v;hola/interj;chico/n;poner/v;oír/v;noche/n;mí/pron;hijo/n;dónde/adv;ni/conj;salir/v;favor/n;gustar/v;seguir/v;amigo/n;oh/interj;siempre/adv;hecho/n;papá/n;antes/adv;desde/prep;conocer/v;poco/adv;ahí/adv;alguien/pron;trabajo/n;mujer/n;entre/prep;después/adv;parte/n;mi/n;acuerdo/n;escuchar/v;momento/n;matar/v;donde/pron;seguro/adj;mundo/n;gente/n;niño/n;hora/n;buscar/v;problema/n;lugar/n;nadie/pron;tal/pron;ayudar/v;perder/v;ustedes/pron;persona/n;tipo/n;claro/adj;entender/v;menos/adv;fuera/adv;acabar/v;tratar/v;tres/num;último/adj;trabajar/v;morir/v;cada/det;dinero/n;mañana/n;hermano/n;quien/pron;vivir/v;valer/v;allí/adv;hoy/adv;luego/adv;mano/n;tanto/adv;quizá/adv;caso/n;nombre/n;entrar/v;forma/n;empezar/v;conseguir/v;pedir/v;intentar/v;ninguno/det;traer/v;pequeño/adj;buena/n;importar/v;aún/adv;cuenta/n;razón/n;preguntar/v;terminar/v;idea/n;único/adj;mal/adv;suponer/v;muerto/adj;durante/prep;pasado/n;recordar/v;semana/n;cierto/adj;contra/prep;tarde/adv;segundo/adj;cambiar/v;familia/n;usar/v;policía/n;comer/v;conmigo/adv;sacar/v;mientras/conj;mantener/v;realmente/adv;serio/adj;país/n;contar/v;minuto/n;mierda/n;olvidar/v;propio/adj;pues/conj;e/conj;aunque/conj;historia/n;amor/n;lado/n;junto/adj;hacia/prep;manera/n;cabeza/n;punto/n;mayor/adj;todavía/adv;cualquiera/det;casi/adv;mes/n;ciudad/n;importante/adj;demasiado/adv;preocupar/v;ganar/v;cuánto/det;tío/n;puerta/n;palabra/n;ojo/n;agua/n;medio/n;dentro/adv;abrir/v;jugar/v;llamado/adj;loco/n;ocurrir/v;alto/adj;pagar/v:267;leer/v:272;jefe/n:288;comprar/v:291;final/n:303;cinco/num:314;pronto/adv:315;tocar/v:321;ayer/adv:336;libro/n:337;correr/v:338;vivo/adj:341;cerca/adv:351;próximo/adj:354;calle/n:385;fiesta/n:393;coger/v:395;extraño/adj:412;enseñar/v:431;película/n:436;español/adj:441;encantar/v:447;aprender/v:452;foto/n:466;cerrar/v:472;médico/n:483;preparar/v:485;abuelo/n:508;viaje/n:510;oficina/n:519;diez/num:533;hospital/n:549;estudio/n:556;compañero/n:564;mandar/v:575;dirección/n:577;café/n:592;reunión/n:601;cantar/v:612;caminar/v:624;anoche/adv:629;mesa/n:630;perdón/n:645;aforar/v:685;bailar/v:693;estudiar/v:727;mercado/n:729;llave/n:751;informe/n:768;pierna/n:770;ocho/num:774;metro/n:788;regalo/n:790;flor/n:824;manejar/v:840;departamento/n:861;cerrado/adj:869;compartir/v:887;viajar/v:904;triste/adj:931;cansado/adj:940;cine/n:946;doler/v:947;enfermo/n:956;celebrar/v:973;cenar/v:986;descansar/v:1008;equivocar/v:1105;avisar/v:1130;tardar/v:1199;vecino/n:1201;fútbol/n:1275;parque/n:1303;camión/n:1317;restaurante/n:1324;pago/n:1326;kilómetro/n:1341;viernes/n:1344;archivo/n:1346;sábado/n:1375;playa/n:1383;barrio/n:1411;ojalá/adv:1436;examen/n:1457;mando/n:1465;lunes/n:1522;contento/adj:1544;veinte/num:1636;primo/n:1690;esquina/n:1761;septiembre/n:1780;concierto/n:1816;diciembre/n:1831;presentación/n:1983;regalar/v:2007;noviembre/n:2030;delicioso/adj:2128;nadar/v:2189;llover/v:2317;cansar/v:2683;guitarra/n:3005;subtítulo/n:3028;boleto/n:3097;desayunar/v:3135;postre/n:3136;reporte/n:3262;simpático/adj:3283;gimnasio/n:3326;domingo/n:4553;altar/n:4576;taco/n:4693', lemmas: ':pagar:267;leer:272;jefe:288;comprar:291;final:303;cinco:314;pronto:315;tocar:321;ayer:336;libro:337;correr:338;vivo:341;cerca:351;próximo:354;calle:385;fiesta:393;coger:395;extraño:412;enseñar:431;película:436;español:441;encantar:447;aprender:452;foto:466;cerrar:472;médico:483;preparar:485;abuelo:508;viaje:510;oficina:519;diez:533;hospital:549;estudio:556;compañero:564;mandar:575;dirección:577;café:592;reunión:601;cantar:612;caminar:624;anoche:629;mesa:630;perdón:645;aforar:685;bailar:693;estudiar:727;mercado:729;llave:751;informe:768;pierna:770;ocho:774;metro:788;regalo:790;flor:824;manejar:840;departamento:861;cerrado:869;compartir:887;viajar:904;triste:931;cansado:940;cine:946;doler:947;enfermo:956;celebrar:973;cenar:986;descansar:1008;equivocar:1105;avisar:1130;tardar:1199;vecino:1201;fútbol:1275;parque:1303;camión:1317;restaurante:1324;pago:1326;kilómetro:1341;viernes:1344;archivo:1346;sábado:1375;playa:1383;barrio:1411;ojalá:1436;examen:1457;mando:1465;lunes:1522;contento:1544;veinte:1636;primo:1690;esquina:1761;septiembre:1780;concierto:1816;diciembre:1831;presentación:1983;regalar:2007;noviembre:2030;delicioso:2128;nadar:2189;llover:2317;cansar:2683;guitarra:3005;subtítulo:3028;boleto:3097;desayunar:3135;postre:3136;reporte:3262;simpático:3283;gimnasio:3326;domingo:4553;altar:4576;taco:4693' },
  };

  /** Decks the writer imported (LZ.store 'decks'), and the file "Import a deck" finds on this phone. Rows: word,part of speech,meaning. */
  LZ.data.importedDecks = [{ id: 'user-cuina', name: 'Menjar i cuina', language: 'ca',
    rows: 'pa,n,bread;formatge,n,cheese;ou,n,egg;llet,n,milk;aigua,n,water;vi,n,wine;cafè,n,coffee;arròs,n,rice;patata,n,potato;tomàquet,n,tomato;ceba,n,onion;verdura,n,vegetable;fruita,n,fruit;peix,n,fish;carn,n,meat;oli,n,oil;sal,n,salt;truita,n,omelette;amanida,n,salad;plat,n,dish;ganivet,n,knife;menjar,v,to eat;beure,v,to drink;cuinar,v,to cook;tallar,v,to cut;tastar,v,to taste' }];
  LZ.data.deckFile = { name: 'Viajes', rows: 'viaje,n,trip;avión,n,plane;tren,n,train;boleto,n,ticket;maleta,n,suitcase;hotel,n,hotel;playa,n,beach;ciudad,n,city;museo,n,museum;mercado,n,market;foto,n,photo;viajar,v,to travel;llegar,v,to arrive;salir,v,to leave;reservar,v,to book;caminar,v,to walk;lejos,adv,far;cerca,adv,near' };

  // Chat replies whose translation can be measured, by week from 28 September: how many, and how many needed it.
  LZ.data.replies = {
    ca: [[8, 5], [8, 5], [4, 2], [7, 4], [8, 3], [8, 3], [8, 2], [5, 1]],
    es: [[4, 2], [3, 1], [5, 2], [4, 2], [3, 1], [4, 1], [5, 1], [3, 1]],
  };

  const CHATS = { ca: { id: 'sopar', title: 'Quedar per sopar' }, es: { id: 'weekend', title: 'Weekend plans' } };
  const plain = (marked) => marked.replace(/\[\*?([^|\]]*)\|[^\]]*\]/g, '$1');
  for (const [language, source] of Object.entries(messages)) {
    for (const line of source.split('\n')) {
      const [, month, day, hour, minute, noted] = line.match(/^(..)(..) (..)(..) (.*)$/);
      const changes = [];
      const marked = noted.replace(/\{([^>]*)>([^>]*)>([^>]*)>([^}]*)\}/g, (_, from, ...rest) => { changes.push([plain(from), ...rest]); return from; });
      if (month + day < '1026') {
        LZ.data.writing = [...(LZ.data.writing ?? []), [`2026-${month}-${day} ${hour}:${minute}`, language, 'chat', marked, ...changes]];
        continue;
      }
      const check = { id: `${language}${month}${day}${hour}${minute}`, at: new Date(2026, month - 1, day, hour, minute).getTime(), origin: 'chat', app: null,
        chat: CHATS[language], language, measured: true, text: plain(marked),
        changes: changes.map(([from, to, why]) => ({ kind: 'fix', from, to, why, impact: 7, confidence: 9, decision: 'accepted' })) };
      LZ.data.saved = [...(LZ.data.saved ?? []), check].sort((a, b) => b.at - a.at);
      Object.assign((LZ.data.savedForms ??= {}), { [check.id]: marked });
      Object.assign((LZ.data.savedKinds ??= {}), Object.fromEntries(changes.map(([from, to, , kind]) => [`${from}→${to}`, kind])));
    }
  }

  // ---- Every message ----

  /** Keeps [work]'s result while what it read stays the same. */
  const remembered = (work) => {
    let last = null;
    return (...read) => {
      if (!last || last.read.some((it, index) => it !== read[index])) last = { read, result: work(...read) };
      return last.result;
    };
  };

  /** Between 0 and 1, and always the same for the same message. */
  const wobble = (check, seed) => ((Math.floor(check.at / 60_000) * 37 + seed * 11) % 29) / 28;
  /** Time spent began on 28 September: a check older than that has no reviewing time, and only Chat's writing is measured. */
  const TIMED = new Date(2026, 8, 28).getTime();
  const clocked = (check) => {
    const week = (check.at - TIMED) / (7 * DAY);
    const words = tokens(check.text).length;
    const offered = check.time ? check.changes.length : check.changes.length + (wobble(check, 3) < 0.7 ? 1 : 0) + (wobble(check, 7) < 0.3 ? 1 : 0);
    const perWord = week < 0 ? 3.4 : (check.language === 'ca' ? 3.9 - 0.17 * week : 3.4 - 0.09 * week) * (0.88 + 0.24 * wobble(check, 1));
    const review = week < 0 ? null : Math.round(3 + offered * (9.8 - 0.4 * week) * (0.85 + 0.3 * wobble(check, 5)));
    return { ...check, words, offered, measured: check.origin === 'chat' && week >= 0, time: check.time ?? [Math.max(2, Math.round(perWord * words)), review] };
  };

  const written = remembered(() => LZ.writing.all().filter((check) => check.text.trim() && check.outcome !== 'failed').map(clocked));
  LZ.messages = {
    all: (language = null) => written(LZ.saved.all(), LZ.store.get('writingDeleted'), LZ.data.writing).filter((check) => language === null || check.language === language),
    /** Languages with words of the writer's, most written first. */
    found: () => [...new Set(LZ.messages.all().map((check) => check.language).filter(Boolean))]
      .sort((a, b) => LZ.words.index(b).total - LZ.words.index(a).total),
  };

  // ---- Words in a text (core/words/WordTokenizer.kt) ----

  const ELIDED = new Set(['l', 'd', 'm', 't', 's', 'n', 'qu']);
  const CLITICS = new Set("me te se nos vos os los les las li lo la le ho hi en ne us ens m' t' s' n' l' 'm 't 's 'n 'l 'ls 'ns 'hi 'ho 'us".split(' '));
  const LAUGHTER = /^((j[aeiou]){2,}j?|(h[aeiou]){2,}h?|jaj|xd+|lol)$/;
  const LINK = /:\/\/|^[@#]|^www\.|^[^@\s]+@[^@\s]+\.|\.(com|es|cat|org|net|eu|io|app)(\/|$)/i;
  const RUN = /[\p{L}\p{M}\p{N}]+(?:(?:['’‘-]|(?<=l)[·.•](?=l))[\p{L}\p{M}\p{N}]+)*/giu;
  const normal = (word) => word.normalize('NFC').toLowerCase().replace(/[’‘]/g, "'").replace(/ŀ/g, 'l·').replace(/(?<=l)[.•]/g, '·');

  function tokens(text) {
    const found = [];
    for (const chunk of text.matchAll(/\S+/g)) {
      if (LINK.test(chunk[0].replace(/^[^\p{L}\p{N}@#]+|[^\p{L}\p{N}/]+$/gu, ''))) continue;
      for (const run of chunk[0].matchAll(RUN)) {
        if (/\p{N}/u.test(run[0])) continue;
        const start = chunk.index + run.index;
        const opens = /(^|[.!?…:;¿¡“«\n]|[\p{So}•*–—-])[\s"'”‘’»([{]*$/u.test(text.slice(0, start));
        pieces(run[0]).forEach(([from, to], index) => {
          const written = run[0].slice(from, to);
          const form = normal(written);
          if (!form || LAUGHTER.test(form)) return;
          const capital = /^\P{L}*\p{Lu}/u.test(written);
          const first = index === 0 && opens;
          found.push({ form, start: start + from, end: start + to, written,
            name: capital && !first && !(form.endsWith("'") && ELIDED.has(form.slice(0, -1))), opening: capital && first });
        });
      }
    }
    return found;
  }

  /** l'home is l' and home, porta'l is porta and 'l, digues-li is digues and li; porta-avions stays whole. */
  function pieces(run) {
    const segments = [];
    for (const part of run.matchAll(/[^-]+/g)) {
      const cut = [];
      let from = 0;
      for (let at = 0; at < part[0].length; at++) {
        if (!/['’‘]/.test(part[0][at])) continue;
        const elided = ELIDED.has(part[0].slice(from, at).toLowerCase());
        const to = elided ? at + 1 : at;
        if (to > from) cut.push([part.index + from, part.index + to]);
        from = to;
      }
      if (part[0].length > from) cut.push([part.index + from, part.index + part[0].length]);
      segments.push(cut);
    }
    const [first, ...rest] = segments;
    if (rest.every((cut) => cut.every(([from, to]) => CLITICS.has(normal(run.slice(from, to)))))) return [...first, ...rest.flat()];
    return [...first.slice(0, -1), [first.at(-1)[0], run.length]];
  }

  /** The words a fix changed: a word it keeps was right (history/corpus/CheckCorpusSource.kt). */
  const wrongSpans = (check) => {
    const spans = [];
    let after = 0;
    for (const change of check.changes ?? []) {
      const start = change.start ?? check.text.indexOf(change.from, after);
      if (start < 0) continue;
      after = start + change.from.length;
      if (change.kind !== 'fix') continue;
      const words = (text) => [...text.matchAll(/[\p{L}\p{M}\p{N}]+(?:[·.-][\p{L}\p{M}\p{N}]+)*['’]?/gu)];
      const kept = words(change.to).map((word) => word[0]);
      const changed = words(change.from).filter((word) => {
        const at = kept.indexOf(word[0]);
        if (at >= 0) kept.splice(0, at + 1);
        return at < 0;
      });
      if (changed.length === words(change.from).length) spans.push([start, after]);
      else changed.forEach((word) => spans.push([start + word.index, start + word.index + word[0].length]));
    }
    return spans;
  };

  // ---- The word index (core/words/WordIndex.kt) ----

  const POS = { n: 'noun', v: 'verb', adj: 'adjective', adv: 'adverb', pron: 'pronoun', det: 'determiner', art: 'article',
    prep: 'preposition', conj: 'conjunction', num: 'numeral', interj: 'interjection', other: 'other' };
  const posLabel = (pos) => LZ.s(`lab_words_pos_${POS[pos] ?? 'unknown'}`);
  const split = (key) => { const at = key.lastIndexOf('/'); return at < 0 ? { key, lemma: key, pos: null } : { key, lemma: key.slice(0, at), pos: key.slice(at + 1) }; };

  const lexicon = Object.fromEntries(['ca', 'es'].map((language) => [language, remembered((source) => new Map(source.split(';').filter(Boolean).map((entry) => {
    const [form, rest = form] = entry.split(' ');
    const [lexemes, rows, lemmas = rows] = rest.split('=');
    const list = (keys) => keys?.split('+').filter(Boolean);
    return [form, { lexemes: (lexemes || form).split('+').map(split), x: list(rows), l: list(lemmas) }];
  })))]));
  const known = (form, language) => lexicon[language]?.(LZ.data.lexicon[language]).get(form) ?? { lexemes: [split(form)] };

  const percent = (right, wrong) => {
    const share = Math.round((right * 100) / (right + wrong));
    return wrong > 0 && share >= 100 ? 99 : right > 0 && share <= 0 ? 1 : share;
  };
  const counted = (uses) => {
    const right = uses.filter((use) => !use.wrong);
    return { right: right.length, wrong: uses.length - right.length, uses: uses.length, accuracy: percent(right.length, uses.length - right.length),
      firstAt: Math.min(...uses.map((use) => use.at)), lastAt: Math.max(...uses.map((use) => use.at)),
      firstRightAt: right.length ? Math.min(...right.map((use) => use.at)) : null,
      messages: new Set(uses.map((use) => use.check.id)).size,
      recent: [...uses].sort((a, b) => b.at - a.at || a.start - b.start).slice(0, 30) };
  };
  const mostUsed = (a, b) => b.uses - a.uses || (a.key < b.key ? -1 : 1);

  const build = (language, checks) => {
    const said = checks.flatMap((check) => {
      const wrong = wrongSpans(check);
      return tokens(check.text).map((token) => ({ ...token, check, at: check.at, wrong: wrong.some(([from, to]) => from < token.end && token.start < to) }));
    });
    const lowercase = new Set(said.filter((it) => !it.name && !it.opening).map((it) => it.form));
    const nameForms = new Set(said.filter((it) => it.name && !lowercase.has(it.form)).map((it) => it.form));
    const isName = (it) => it.name || (it.opening && nameForms.has(it.form));
    const byForm = Map.groupBy(said.filter((it) => !isName(it)), (it) => it.form);
    const words = [...byForm].map(([form, uses]) => ({ level: 'f', key: form, label: form, lexemes: known(form, language).lexemes, ...counted(uses) })).sort(mostUsed);
    const grouped = (keysOf) => {
      const groups = new Map();
      for (const word of words) for (const key of new Set(keysOf(word))) groups.set(key, [...(groups.get(key) ?? []), word]);
      return [...groups].map(([key, of]) => ({ key, of, forms: of.map((it) => it.label), ...counted(of.flatMap((it) => byForm.get(it.key))) }));
    };
    const lexemes = grouped((word) => word.lexemes.map((it) => it.key))
      .map((it) => ({ ...it, ...split(it.key), level: 'x', label: split(it.key).lemma, ambiguous: it.of.filter((word) => word.lexemes.length > 1).map((word) => word.key) }))
      .map((it) => ({ ...it, key: it.pos ? it.key : `${it.key}/unknown` })).sort(mostUsed);
    const lemmas = grouped((word) => word.lexemes.map((it) => it.lemma))
      .map((it) => ({ ...it, level: 'l', label: it.key, lexemes: lexemes.filter((other) => other.lemma === it.key) })).sort(mostUsed);
    const month = new Date(LZ.now).getMonth();
    const thisMonth = (at) => new Date(at).getMonth() === month && new Date(at).getFullYear() === new Date(LZ.now).getFullYear();
    const right = (list) => list.filter((it) => it.right > 0).length;
    return {
      language, words, lexemes, lemmas, byForm,
      names: [...Map.groupBy(said.filter(isName), (it) => it.form)].map(([, uses]) => ({ written: uses[0].written, count: uses.length }))
        .sort((a, b) => b.count - a.count || (a.written < b.written ? -1 : 1)),
      total: said.filter((it) => !isName(it)).length, month: said.filter((it) => !isName(it) && thisMonth(it.at)).length,
      fresh: words.filter((it) => it.firstRightAt && thisMonth(it.firstRightAt)).length,
      distinct: { f: right(words), x: right(lexemes), l: right(lemmas) },
      morphology: words.some((word) => word.lexemes.some((it) => it.pos)), ambiguous: words.filter((word) => word.lexemes.length > 1).length,
    };
  };
  const indexes = {};
  const index = (language) => (indexes[language] ??= remembered((checks) => build(language, checks.filter((check) => check.language === language))))(LZ.messages.all());

  // ---- Decks and coverage (core/words/DeckCoverage.kt, core/vocab) ----

  const ranked = (source) => source.split(';').map((entry, at) => { const [key, rank] = entry.split(':'); return { ...split(key), rank: Number(rank ?? at + 1) }; });
  const lemmasOf = (rows) => [...new Set(rows.filter((row, at) => row.rank === at + 1).map((row) => row.lemma))].map((lemma, at) => ({ key: lemma, lemma, pos: null, rank: at + 1 }));
  const imported = () => LZ.store.get('decks', LZ.data.importedDecks);
  const rowsOf = remembered((source) => source.split(';').map((row, at) => {
    const [lemma, pos, gloss] = row.split(',');
    return { key: `${lemma}/${pos}`, lemma, pos, gloss, rank: at + 1 };
  }));
  const bundledRows = {};
  /** The bundled deck first, then the writer's own in that language. */
  const decks = (language) => [
    ...(LZ.data.decks[language] ? [{ id: `bundled-${language}`, bundled: true, language, size: LZ.data.decks[language].size }] : []),
    ...imported().filter((deck) => deck.language === language).map((deck) => ({ ...deck, bundled: false, size: deck.rows.split(';').length })),
  ];
  const entries = (deck, level) => {
    if (deck.bundled) {
      const { lexemes, lemmas } = LZ.data.decks[deck.language];
      if (level !== 'l') return (bundledRows[deck.language] ??= ranked(lexemes));
      return (bundledRows[`${deck.language}-l`] ??= lemmas.startsWith(':') ? [...lemmasOf(ranked(lexemes)), ...ranked(lemmas.slice(1))] : ranked(lemmas));
    }
    const rows = rowsOf(deck.rows);
    if (level !== 'l') return rows;
    return [...Map.groupBy(rows, (row) => row.lemma)].map(([lemma, of], at) => ({ key: lemma, lemma, pos: null, gloss: of.map((it) => it.gloss).join('; '), rank: at + 1 }));
  };

  const coverage = (words, deck, level) => {
    const rows = entries(deck, level);
    const byKey = new Map(rows.map((row) => [row.key, row]));
    const byLemma = Map.groupBy(rows, (row) => row.lemma);
    const uses = new Map();
    const formRows = new Map();
    let bySpelling = 0;
    for (const word of words.words) {
      const { lexemes, [level === 'l' ? 'l' : 'x']: listed } = known(word.key, words.language);
      const row = (key) => byKey.get(level === 'l' ? split(key).lemma : key) ?? (byLemma.get(split(key).lemma) ?? []).filter((it) => !it.pos);
      let spelled = false;
      let reached;
      if (deck.bundled && listed) {
        reached = listed.flatMap((key) => row(key.replace('~', '')));
        spelled = level !== 'l' && listed.some((key) => key.startsWith('~'));
      } else {
        reached = lexemes.flatMap((it) => row(it.key));
        if (!reached.length) {
          reached = [...lexemes.map((it) => it.lemma), word.key].flatMap((lemma) => byLemma.get(lemma) ?? []);
          spelled = reached.length > 0 && level !== 'l';
        }
      }
      reached = [...new Set(reached)];
      if (!reached.length) continue;
      formRows.set(word.key, reached.sort((a, b) => a.rank - b.rank));
      if (spelled) bySpelling++;
      for (const row of reached) {
        const use = uses.get(row.key) ?? { row, forms: [], uses: [], spelled: false };
        use.forms.push(word.key);
        use.uses.push(...words.byForm.get(word.key));
        use.spelled ||= spelled;
        uses.set(row.key, use);
      }
    }
    for (const [key, use] of uses) uses.set(key, { level: 'd', key, label: use.row.lemma, row: use.row, forms: use.forms, bySpelling: use.spelled, ...counted(use.uses) });
    const isUsed = (row) => (uses.get(row.key)?.right ?? 0) > 0;
    const milestones = [...[100, 500, 1000, 2000, 5000].filter((top) => top < deck.size), deck.size]
      .map((top) => ({ top, used: rows.filter((row) => row.rank <= top && isUsed(row)).length }));
    return { deck, rows, uses, formRows, bySpelling, isUsed, milestones, hidden: deck.size - rows.length, trendTop: Math.min(1000, deck.size),
      headline: milestones.findLast((it) => it.used * 2 >= it.top) ?? milestones[0] };
  };

  // ---- One list of the deck's words and the writer's (core/words/WordList.kt) ----

  const LEVELS = { f: 'words', x: 'lexemes', l: 'lemmas' };
  const listRows = (words, cover, level) => {
    const own = (entry, rank, notInList) => {
      const kinds = new Set((entry.level === 'x' ? [entry] : entry.lexemes).map((it) => it.pos));
      return { key: `w:${entry.key}`, label: entry.label, pos: kinds.size === 1 ? [...kinds][0] : null, rank, gloss: null, counts: entry, notInList };
    };
    if (!cover) return words[LEVELS[level]].map((entry) => own(entry, null, false));
    const deckRows = cover.rows.map((row) => ({ key: `d:${row.key}`, label: row.lemma, pos: row.pos, rank: row.rank, gloss: row.gloss ?? null,
      counts: cover.uses.get(row.key) ?? null, notInList: false, inDeck: true }));
    if (level === 'f') {
      return [...words.words.map((word) => own(word, cover.formRows.get(word.key)?.[0].rank ?? null, !cover.formRows.has(word.key))), ...deckRows.filter((row) => !row.counts)];
    }
    return [...deckRows, ...words[LEVELS[level]].filter((entry) => !entry.forms.some((form) => cover.formRows.has(form))).map((entry) => own(entry, null, true))];
  };
  const matches = {
    all: () => true,
    used: (row) => (row.counts?.right ?? 0) > 0,
    not_yet: (row) => row.inDeck && !(row.counts?.right > 0),
    tried: (row) => (row.counts?.wrong ?? 0) > 0,
  };
  const fold = (text) => normal(text).normalize('NFD').replace(/\p{Mn}/gu, '');
  const last = Number.MAX_SAFE_INTEGER;
  const by = (...keys) => (a, b) => { for (const key of keys) { const x = key(a); const y = key(b); if (x !== y) return x < y ? -1 : 1; } return 0; };
  const label = (row) => row.label;
  const rank = (row) => row.rank ?? last;
  const sorts = {
    rank: by(rank, (row) => -(row.counts?.uses ?? 0), label),
    most_used: by((row) => -(row.counts?.uses ?? 0), (row) => -(row.counts?.lastAt ?? -last), rank, label),
    most_misused: by((row) => -(row.counts?.wrong ?? 0), (row) => row.counts?.accuracy ?? last, (row) => -(row.counts?.lastAt ?? -last), rank, label),
    newest: by((row) => -(row.counts?.firstAt ?? -last), rank, label),
  };

  const growth = (list, cover) => {
    const day = (at) => new Date(at).setHours(0, 0, 0, 0);
    const days = new Map();
    const add = (at, which) => { if (at) { const point = days.get(day(at)) ?? { words: 0, top: 0 }; point[which]++; days.set(day(at), point); } };
    list.forEach((entry) => add(entry.firstRightAt, 'words'));
    cover?.uses.forEach((use) => { if (use.row.rank <= cover.trendTop) add(use.firstRightAt, 'top'); });
    let words = 0;
    let top = 0;
    return [...days].sort(([a], [b]) => a - b).map(([at, more]) => ({ day: at, words: (words += more.words), top: (top += more.top) }));
  };

  /** The highest-ranked words not yet used, by part of speech (core/vocab/VocabSuggestions.kt). */
  const tryNext = ({ rows, isUsed }) => {
    const unused = rows.filter((row) => !isUsed(row));
    const main = ['v', 'n', 'adj', 'adv'];
    const first = (of) => of.slice(0, 5).map((row) => row.lemma);
    const groups = !rows.some((row) => row.pos) ? [['all', unused.slice(0, 10).map((row) => row.lemma)]]
      : [...main.map((pos) => [pos, first(unused.filter((row) => row.pos === pos))]), ['other', first(unused.filter((row) => !main.includes(row.pos)))]];
    const lemmas = unused.filter((row, at) => !row.lemma.includes(' ') && unused.findIndex((other) => other.lemma === row.lemma) === at);
    const content = lemmas.filter((row) => main.includes(row.pos));
    const kinds = [...Map.groupBy(content.length ? content : lemmas, (row) => row.pos).values()];
    const targets = [];
    for (let turn = 0; targets.length < 5 && kinds.some((kind) => kind[turn]); turn++) for (const kind of kinds) if (kind[turn] && targets.length < 5) targets.push(kind[turn]);
    return { groups: groups.filter(([, words]) => words.length), targets: targets.sort(by(rank)).map((row) => row.lemma) };
  };

  const START = { language: null, deck: null, filter: 'all', query: '', sort: null, level: null, page: 1 };
  LZ.words = {
    index, decks, imported, posLabel, tryNext, split,
    lexemeTitle: ({ lemma, pos }) => (pos ? LZ.s('lab_words_lexeme', lemma, posLabel(pos)) : lemma),
    /** What the page shows: kept while the app is open, and started again when another language opens (WordsViewModel). */
    view(language, level = null) {
      const kept = { ...START, ...LZ.store.get('words', {}) };
      const next = language && language !== kept.language ? { ...kept, language, deck: null, filter: 'all', query: '', page: 1 } : kept;
      return level ? { ...next, level } : next;
    },
    set: (view, values) => LZ.store.set({ words: { ...view, ...values } }),
    /** deckFailed, noDecks, unwritten: a deck that can't be read, no list of decks, a language with nothing written in it. */
    shown(view, { deckFailed = false, noDecks = false, unwritten = false } = {}) {
      const language = view.language ?? LZ.messages.found()[0] ?? 'ca';
      const words = unwritten ? build(language, []) : index(language);
      const level = words.morphology ? view.level ?? 'x' : 'f';
      const choices = noDecks ? [] : decks(language);
      const deck = choices.find((it) => it.id === view.deck) ?? choices[0] ?? null;
      const cover = deck && !deckFailed ? coverage(words, deck, level) : null;
      const rows = listRows(words, cover, level);
      const sort = view.sort && (cover || view.sort !== 'rank') ? view.sort : cover ? 'rank' : 'most_used';
      const counts = Object.fromEntries(Object.entries(matches).map(([name, test]) => [name, rows.filter(test).length]));
      if (cover) { counts.all += cover.hidden; counts.not_yet += cover.hidden; }
      return { language, words, level, decks: choices, deck, cover, rows, sort, counts, growth: growth(words[LEVELS[level]], cover) };
    },
    /** The rows under a filter, a search and a sort. */
    arrange(shown, { filter, query }) {
      const needle = fold(query.trim());
      const { compare } = new Intl.Collator(shown.language, { sensitivity: 'accent' });
      return shown.rows.filter((row) => matches[filter](row) && (!needle || fold(row.label).includes(needle)))
        .sort(shown.sort === 'az' ? (a, b) => compare(a.label, b.label) || (a.key < b.key ? -1 : 1) : sorts[shown.sort]);
    },
    /** One use's sentence, cut around the word when it is long (core/words/WordViews.kt). */
    context({ check: { text }, start, end }) {
      let from = 0;
      let to = text.length;
      for (const cut of text.matchAll(/(?:[.!?…]+["'”’»)\]}]*\s+|\n\s*\n\s*)/g)) {
        const at = cut.index + cut[0].length;
        if (at <= start) from = at;
        else if (at >= end) { to = at; break; }
      }
      const [before, after] = to - from > 200 ? [start - 80 > from, end + 80 < to] : [false, false];
      if (before) from = text.indexOf(' ', start - 80) + 1;
      if (after) to = text.lastIndexOf(' ', end + 80);
      return { before: (before ? '… ' : '') + text.slice(from, start).trimStart(), word: text.slice(start, end), after: text.slice(end, to).trimEnd() + (after ? ' …' : '') };
    },
    addDeck(name, language, rows) {
      const deck = { id: `user-${imported().length}-${name}`, name, language, rows };
      LZ.store.set({ decks: [...imported(), deck] });
      return deck;
    },
    deleteDeck: (id) => LZ.store.set({ decks: imported().filter((deck) => deck.id !== id) }),
  };

  // ---- Time spent (core/time/TimeReport.kt, SpeedTrend.kt) ----

  const monday = (at) => { const day = new Date(at); return new Date(day.getFullYear(), day.getMonth(), day.getDate() - ((day.getDay() + 6) % 7)).getTime(); };
  /** The last eight Mondays, oldest first. */
  const weekStarts = () => Array.from({ length: 8 }, (_, at) => { const day = new Date(monday(LZ.now)); return new Date(day.getFullYear(), day.getMonth(), day.getDate() - 7 * (7 - at)).getTime(); });
  const wordsIn = (check) => check.words ?? tokens(check.text).length;
  /** Half of the weight is at this rate or below it (core/time/Median.kt). */
  const median = (pairs) => {
    const sorted = pairs.filter(([, weight]) => weight > 0).map(([amount, weight]) => [amount / weight, weight]).sort((a, b) => a[0] - b[0]);
    const half = sorted.reduce((sum, [, weight]) => sum + weight, 0) / 2;
    let passed = 0;
    for (const [at, [rate, weight]] of sorted.entries()) {
      passed += weight;
      if (passed > half) return rate;
      if (passed === half) return (rate + (sorted[at + 1]?.[0] ?? rate)) / 2;
    }
    return null;
  };
  const totals = (checks) => checks.reduce((sum, { measured, time: [writing, review] }) => ({
    messages: sum.messages + 1, measured: sum.measured + (measured ? writing : 0), estimated: sum.estimated + (measured ? 0 : writing),
    review: sum.review + (review ?? 0), untimed: sum.untimed + (review === null ? 1 : 0),
  }), { messages: 0, measured: 0, estimated: 0, review: 0, untimed: 0 });
  const offered = (check) => check.offered ?? check.changes?.length ?? 0;
  const teaches = (check) => check.measured && wordsIn(check) >= 3;
  const enough = (checks) => checks.length >= 5 && checks.reduce((sum, check) => sum + wordsIn(check), 0) >= 30;
  const perWord = (checks) => median(checks.map((check) => [check.time[0], wordsIn(check)]));

  const speed = (checks, language) => {
    const starts = weekStarts();
    const recent = checks.filter((check) => check.at >= starts[0]);
    const written = Map.groupBy(recent.filter(teaches), (check) => check.language);
    const most = [...written].map(([code, of]) => [code, of.reduce((sum, check) => sum + wordsIn(check), 0)]).sort((a, b) => b[1] - a[1])[0]?.[0];
    const chosen = language ?? most ?? null;
    if (!chosen) return { language: null, dominant: false, points: [], every: 1, change: null };
    const writing = written.get(chosen) ?? [];
    const cards = recent.filter((check) => check.language === chosen && check.time[1] !== null && offered(check) > 0);
    const inWeek = (list, start) => list.filter((check) => monday(check.at) === start);
    const weeks = starts.map((start) => inWeek(writing, start)).filter((of) => of.length);
    const every = weeks.filter(enough).length * 2 >= weeks.length ? 1 : 2;
    const points = starts.filter((_, at) => at % every === 0).map((start) => {
      const from = starts.indexOf(start);
      const of = (list) => starts.slice(from, from + every).flatMap((week) => inWeek(list, week));
      return { start, word: enough(of(writing)) ? perWord(of(writing)) : null,
        change: of(cards).length >= 5 ? median(of(cards).map((check) => [check.time[1], offered(check)])) : null };
    });
    const full = points.map((point, at) => ({ ...point, at })).filter((point) => point.word !== null);
    const weeksAgo = full.length > 1 ? (full.at(-1).at - full[0].at) * every : 0;
    let change = null;
    if (weeksAgo >= 2 && full.at(-1).at * every + every >= 7) {
      const moved = full.at(-1).word / full[0].word - 1;
      const direction = moved <= -0.1 ? 'faster' : moved >= 0.1 ? 'slower' : 'same';
      change = { direction, percent: Math.max(10, Math.round(Math.abs(moved) * 20) * 5), weeksAgo };
    }
    return { language: chosen, dominant: language === null, points, every, change };
  };

  LZ.time = {
    /** olderOnly: as if every check was from before Time spent began. */
    report(language, olderOnly = false) {
      const checks = LZ.messages.all(language).map((check) => (olderOnly ? { ...check, measured: false, time: [4 * wordsIn(check), null] } : check));
      const timed = checks.filter((check) => check.time[1] !== null);
      const changed = timed.filter((check) => offered(check) > 0);
      const basis = (code) => (olderOnly ? 'default' : enough(LZ.messages.all(code).filter(teaches)) ? 'language' : enough(LZ.messages.all().filter(teaches)) ? 'all' : 'default');
      return {
        all: totals(checks), weeks: weekStarts().map((start) => ({ start, ...totals(checks.filter((check) => monday(check.at) === start)) })),
        week: totals(checks.filter((check) => monday(check.at) === monday(LZ.now))),
        languages: [...Map.groupBy(checks.filter((check) => check.language), (check) => check.language)]
          .map(([code, of]) => ({ code, ...totals(of), perWord: perWord(of.filter((check) => check.measured)), basis: of.some((check) => !check.measured) ? basis(code) : null }))
          .sort((a, b) => b.measured + b.estimated + b.review - a.measured - a.estimated - a.review),
        perMessage: median(timed.map((check) => [check.time[0] + check.time[1], 1])), perWord: perWord(checks.filter((check) => check.measured)),
        perChange: median(changed.map((check) => [check.time[1], offered(check)])), speed: speed(checks, language),
      };
    },
    /** "45 s", "12 min", "2 h 5 min": minutes are rounded. */
    duration(seconds) {
      if (seconds < 59.5) return LZ.s('lab_time_spent_seconds', Math.round(seconds));
      const minutes = Math.round(seconds / 60);
      return minutes < 60 ? LZ.s('lab_time_spent_minutes', minutes) : LZ.s('lab_time_spent_hours', Math.floor(minutes / 60), minutes % 60);
    },
    perWord: (seconds) => LZ.s('lab_time_spent_per_word_value', seconds.toFixed(1)),
  };

  // ---- Translations (core/chat/TranslationReliance.kt) ----

  const share = (part, whole) => Math.round((part * 100) / whole);
  LZ.reliance = {
    /** sample: a state's own weeks, in place of the writer's. */
    report(language, sample = null) {
      const counts = sample ? [sample] : Object.entries(LZ.data.replies).filter(([code]) => language === null || code === language).map(([, weeks]) => weeks);
      const weeks = weekStarts().map((start, at) => {
        const [replies, needed] = counts.reduce(([all, need], of) => [all + (of[at]?.[0] ?? 0), need + (of[at]?.[1] ?? 0)], [0, 0]);
        return { start, replies, needed, percent: replies >= 5 ? share(needed, replies) : null };
      });
      const add = (of) => of.reduce((sum, week) => ({ replies: sum.replies + week.replies, needed: sum.needed + week.needed }), { replies: 0, needed: 0 });
      const { replies, needed } = add(weeks);
      const before = add(weeks.slice(0, 4));
      const now = add(weeks.slice(4));
      const trend = before.replies < 20 || now.replies < 20 ? null : { now: share(now.needed, now.replies), before: share(before.needed, before.replies) };
      if (trend) trend.direction = trend.now <= trend.before - 10 ? 'down' : trend.now >= trend.before + 10 ? 'up' : 'same';
      return { replies, needed, percent: replies >= 10 ? share(needed, replies) : null, weeks, trend };
    },
    summary: ({ replies, needed, percent }) => replies === 0 ? null
      : percent === null ? LZ.plural('lab_reliance_summary', replies, needed, replies) : LZ.plural('lab_reliance_summary_percent', replies, needed, replies, percent),
  };
})();
