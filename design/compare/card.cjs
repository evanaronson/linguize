'use strict';
// CardShotsTest.kt, with the checks of CardSamples.kt, and the lessons of LibraryShotsTest.kt.

const { change, TEXT, deletion, fix, rewording, covering, reviewed, clean, REQUEST, accent, sender, contract, colleague, landing, request, linked, meaning } = require('./data/checks.cjs');

const LESSON = {
  rule: 'The periphrastic past uses vaig + infinitive.', yours: 'Vaig poder is past; you meant the future.',
  examples: [0, 1, 2].map((it) => ({ sentence: `Frase ${it}.`, translation: `Sentence ${it}.` })), trap: 'Vaig looks like \'I go\'.',
  quiz: [{ question: 'Q1', options: ['a', 'b'], correct: 1, feedback: 'Because b.' }, { question: 'Q2', options: ['c', 'd', 'e'], correct: 0, feedback: 'Because c.' }],
};
const lessons = (lesson) => `(LZ) => { LZ.data.lessons.sample = ${JSON.stringify(lesson)}; }`;
/** The field waits for a tap, as it does when the card first shows. */
const blur = (page) => page.evaluate(() => document.activeElement.blur());
const bar = (y) => ({ box: [36, y, 288, 4], why: 'the bar moves: the two were caught at other moments' });
/** Bars and spinners as they stand after so many frames. */
const still = (frames) => `.progress::before, .progress::after, .spinner, .spinner::after { animation-delay: -${frames * 16}ms; animation-play-state: paused; }`;

/** The tests' cards have no star or lesson but where they ask for one. */
const card = (check, more) => ({ check, state: 'done', noStar: true, noLesson: true, ...more });
const cards = (app, list, more) => ({ app: `card-${app}`, board: 'CardErrors', query: `cards=${encodeURIComponent(JSON.stringify(list))}`, ...more });
const one = (app, check, props, more) => cards(app, [card(check, props)], more);
const failed = (reason, more) => card(reviewed(), { state: reason, ...more });
/** Fixes accepted before a new answer. */
const kept = (check = {}) => card({ ...reviewed(deletion, fix), ...check }, { retained: [[1]] });

/** Presses each button that says one of [names], in turn; "Accept 2" is the second there. */
const press = (...names) => async (page) => {
  for (const name of names) {
    const [, words, nth = 1] = name.match(/^(.*?)(?: (\d))?$/);
    const says = new RegExp(`^${words.replace(/[?.“”]/g, '\\$&')}(\\s*›)?$`);
    await page.getByRole('button', { name: says }).or(page.getByRole('radio', { name: says })).nth(nth - 1).click();
    await page.waitForTimeout(500);
  }
};
const type = (text) => async (page) => { await page.locator('textarea').fill(text); };
const accept = (text) => async (page) => { await page.locator('textarea').fill(text); await page.waitForTimeout(1900); };
const steps = (...all) => async (page) => { for (const step of all) await step(page); };
const show = async (page) => { await page.locator('.disclosure--meaning > .disclosure__header').first().click(); await page.waitForTimeout(300); };

const both = [reviewed(deletion, fix, rewording)];
const messages = ['Com va?', 'Vens dissabte?', 'A quina hora?', 'On quedem? Jo puc portar el cotxe si ve també la teva germana.'];
const unclear = { kind: 'unclear', text: '  Jo demà això…\nperò ell?  ' };
const typed = (app, after) => one(app, reviewed(rewording, fix), { typeToAccept: true }, { after });
const teaching = (app, after, props) => one(app, reviewed({ ...rewording, lesson: 'sample' }), { noLesson: false, ...props },
  { after, data: lessons({ ...LESSON, yours: 'Cine is what most people say; you wrote it once already.' }) });
const lesson = (app, props, more) => ({
  app: `lesson-${app}`, board: 'TeachMe', query: `change=${JSON.stringify({ from: 'podré', to: 'vaig poder', why: 'Past, not future.', lesson: 'sample' })}&${props}`,
  data: `(LZ) => { LZ.data.lessons.sample = ${JSON.stringify(LESSON)}; if (/dark/.test(location.search)) document.documentElement.dataset.theme = 'dark'; }`,
  css: `body { padding: 16px; } #dc-root > .sc-host > div { box-sizing: border-box; padding: 4px 20px; border-radius: 24px; background: var(--card); } ${still(80)}`, ...more,
});

module.exports = [
  // Waiting and failing.
  cards('loading', [card(reviewed(), { state: 'loading' }), card({ text: `${TEXT}. `.repeat(20).trim() }, { state: 'loading' })], { ignore: [bar(72), bar(334), { box: [296, 300, 22, 16], why: 'where a cut text ends: the app fits one letter more before the dots' }] }),
  cards('loading-retained', [{ ...kept(), state: 'loading' }], { ignore: [bar(34)] }),
  cards('failures', ['no_key', 'bad_key', 'bad_model', 'offline', 'timeout', 'rate_limited', 'server', 'bad_response', 'too_long', 'too_many'].map((it) => failed(it))),
  cards('failure-messages', ['input_too_long', 'invalid_key', 'empty_reply', 'reply_too_large', 'invalid_reply', 'truncated_reply', 'incomplete_reply', 'declined']
    .map((message) => failed('bad_response', { message, detail: 'HTTP 400: the provider\'s own words about it.' }))),
  cards('failure-details', [failed('server', { detail: 'The provider said something long. '.repeat(12) }), failed('no_key', { noSettings: true }), { ...kept(), state: 'offline' }],
    { ignore: [{ box: [308, 140, 14, 7], why: 'the app keeps the space before the three dots a long text ends in; a browser drops it' }] }),

  // Reviewing.
  one('one-fix', reviewed(fix)),
  one('several-fixes', reviewed(deletion, fix)),
  one('one-rewording', reviewed(rewording)),
  one('fixes-and-rewordings', ...both),
  cards('one-kind', [card(reviewed(fix), { kinds: ['fix'] }), card(reviewed(rewording), { kinds: ['natural'] })]),
  one('fix-opened', ...both, {}, { after: press('Why amigo becomes amigos') }),
  one('fix-closed', reviewed(fix), {}, { after: press('Why amigo becomes amigos') }),
  one('kinds-of-change', { text: 'Voy la playa  mañana\ny luego a casa de Ana', changes: [
    { kind: 'fix', from: '', after: 'Voy ', to: 'a ', why: 'Ir takes a before a place.' }, { kind: 'fix', from: '  ', to: ' ', why: 'One space is enough.' },
    { kind: 'fix', from: '\n', to: ' ', why: null }, { kind: 'fix', from: 'Ana', to: 'Ana.', why: null }] }, {}, { after: press('Skip') }),
  one('line-break', { text: 'Voy a la playa mañana\ny luego a casa', changes: [{ kind: 'fix', from: '\n', to: ' ', why: 'The sentence goes on.' }] }),
  cards('fix-assumes', [card(linked), card(linked, { settled: [colleague] })],
    { ignore: [{ box: [16, 970, 328, 30], why: "the second card's end: the app's test screen is shorter, and it scrolls" }] }),
  one('fix-clarifying', linked, {}, { after: async (page) => { await page.locator('.explanation .clarify-link').click(); } }),
  one('one-accepted', ...both, {}, { after: press('Accept') }),
  one('accepted-and-skipped', ...both, {}, { after: press('Accept', 'Skip', 'Skip') }),
  cards('fix-covered', [card(reviewed(deletion, fix, covering)), card(reviewed(fix, rewording, covering), { maxHeight: 399 })], { after: press('Accept', 'Accept 2') }),
  one('all-accepted', ...both, {}, { after: press('Accept all', 'Accept all') }),
  one('all-accepted-send', reviewed(fix), { host: 'chat' }, { after: press('Accept') }),
  cards('all-skipped', [card(reviewed(fix)), card(reviewed(rewording), { saves: false })], { after: press('Skip', 'Skip') }),
  one('read-only', ...both, { readOnly: true }),
  one('long-text', { text: Array.from({ length: 60 }, (_, it) => `Frase numero ${it + 1} amb unes quantes paraules per omplir la linia.`).join(' '),
    changes: [{ kind: 'fix', from: 'numero 2 ', to: 'número 2 ', why: 'It takes an accent.' }] }, { maxHeight: 768 }),
  one('phrase-to-save', reviewed(rewording), { noStar: false }),

  // Finished and withheld.
  cards('clean', [card(clean), card(clean, { saves: false }), card(clean, { kinds: ['fix'], noLeave: true }), card(clean, { kinds: ['natural'], noLeave: true })]),
  cards('withheld', [card({ text: 'haurem de experimentat', withheld: ['fix'] }), card({ ...clean, withheld: ['natural'] }), card({ ...clean, withheld: ['fix', 'natural'] })]),
  one('withheld-suggestions', { ...reviewed(fix), withheld: ['fix'] }),
  one('withheld-accepted', { ...reviewed(fix), withheld: ['fix'] }, {}, { after: press('Accept') }),

  // Another language. The app's test shows the Notes and Chat words on the same floating card.
  cards('wrong-language', ['popup', 'note', 'chat'].flatMap((host) => ['fr', null].map((found) => card({ kind: 'wrong_language', text: TEXT, found }, { host }))),
    { css: '.card--flat { box-shadow: var(--shadow-card); } .sc-host:nth-child(2n + 3) .card { margin-top: 16px; }' }),
  cards('wrong-language-retained', [kept({ kind: 'wrong_language', found: 'fr' })]),

  // Couldn't be understood.
  cards('unclear', [card(unclear, { host: 'chat' }), card(unclear, { host: 'chat', noClarify: true }),
    card({ ...unclear, next: { meaning: 'still-unclear' } }, { host: 'chat', settled: [{ about: '', answer: 'I meant that he will bring it tomorrow.' }] })],
  { data: `(LZ) => { LZ.data.checks['still-unclear'] = LZ.card.make(${JSON.stringify(unclear)}); }` }),
  one('unclear-clarifying', unclear, { host: 'chat' }, { after: press('Clarify what you mean') }),
  one('unclear-clarifying-filled', unclear, { host: 'chat' }, { after: steps(press('Clarify what you mean'), type('He will bring it tomorrow.')) }),
  cards('unclear-retained', [{ ...kept({ kind: 'unclear' }), noReply: true }]),
  one('replying-to', { kind: 'unclear', text: 'a les 5' }, { messages }),
  one('replying-to-picking', { kind: 'unclear', text: 'a les 5' }, { messages }, { after: press('Pick their message') }),
  one('replying-to-picked', { kind: 'unclear', text: 'a les 5' }, { messages }, { after: press('Pick their message', messages[1]) }),

  { app: 'card-replying-to-steps', board: 'CardReplyingSteps', css: '.card-board { gap: 24px; }', query: `steps=${encodeURIComponent(JSON.stringify([
    { step: 'choose' }, { step: 'none', messages }, { step: 'empty', messages }, { step: 'picking', messages }, { step: 'chosen', messages: ['Vens dissabte?'] }]))}` },

  // Meaning and how it lands.
  cards('meaning-closed', [request, { text: REQUEST, meaning }, { text: REQUEST, meaning, assumptions: [contract] }, { text: REQUEST, meaning, landing },
    { text: REQUEST, meaning, assumptions: [sender, contract], landing }].map((check, index) => card(check, { settled: index === 4 ? [colleague] : [] }))),
  one('meaning-open', request, {}, { after: show }),
  one('meaning-settled', request, { settled: [{ about: '', answer: 'Only the signed copy.' }, colleague] }, { after: show }),
  one('meaning-only', { text: REQUEST, meaning }, { noClarify: true }, { after: show }),
  one('clarify-assumption', request, {}, { after: steps(show, press('Who sends it? You “me envies”', 'Your colleague')) }),
  one('clarify-something-else', request, {}, { after: steps(show, press('Who sends it? You “me envies”', 'Something else'), type('The estate agent, by Friday')) }),
  one('clarify-meaning', request, {}, { after: steps(show, press('Clarify what you mean')) }),
  one('clarify-too-long', { ...request, assumptions: [], landing: null }, {}, { after: steps(show, press('Clarify what you mean'), type('Too long. '.repeat(1200))) }),
  cards('tones', ['lands_well', 'could_land_differently', 'could_land_badly']
    .map((overall) => card({ ...clean, meaning: 'Good morning.', landing: { ...landing, overall } }, { noLeave: true }))),
  { app: 'card-tone-details', board: 'CardLandings', css: '.card-board { gap: 32px; }', query: `landings=${encodeURIComponent(JSON.stringify([
    landing, { text: 'Gràcies per tot!', warmth: 5, directness: 1, formality: 1 },
    { text: 'Envia\'m això ja. No ho repetiré.', warmth: 1, directness: 5, formality: 5, drivers: ['Envia\'m això ja', 'No ho repetiré'], notes: ['Ja reads as impatience.'] }]))}` },

  // Type to accept.
  typed('type-to-accept'),
  typed('type-to-accept-typing', steps(type('cin'), blur)),
  typed('type-to-accept-off', type('cix')),
  typed('type-to-accept-accepted', accept('cinema')),
  typed('type-to-accept-finished', steps(accept('cinema'), accept('amigos'))),
  one('type-to-accept-removal', reviewed(deletion, fix), { typeToAccept: true }),

  one('type-to-accept-correct', reviewed(rewording, fix), { typeToAccept: true }, {
    data: '(LZ) => { LZ.motion = { ...LZ.motion, CORRECT_HOLD_MILLIS: 1e6 }; }',
    after: async (page) => {
      await type('cinema')(page);
      await page.waitForTimeout(200);
      await page.evaluate(() => { for (const it of document.getAnimations()) { it.pause(); it.currentTime = 288; } });
    },
  }),

  // Teach me.
  teaching('teach-me'),
  { ...teaching('teach-me-loading', async (page) => { await page.clock.install(); await page.clock.pauseAt(Date.now() + 1000); await page.getByText('Teach me').click(); }), css: still(120) },
  teaching('teach-me-failed', undefined, { lessonState: 'failed' }),
  teaching('teach-me-lesson', press('Teach me')),
  teaching('teach-me-answered', press('Teach me', 'a')),
  teaching('teach-me-finished', press('Teach me', 'b', 'd')),
  lesson('closed', 'state=closed'),
  lesson('loading', 'state=loading'),
  lesson('failed', 'state=failed'),
  lesson('failed-message', `state=failed&failure=${JSON.stringify({ reason: 'bad_key', message: 'invalid_key' })}`),
  lesson('ready', 'state=ready'),
  lesson('half-answered', 'state=ready', { after: press('b') }),
  lesson('finished', 'state=ready', { after: press('a', 'c') }),
];
