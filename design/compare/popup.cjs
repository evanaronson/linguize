'use strict';
// PopupShotsTest.kt and HostShotsTest.kt, with the checks of CardSamples.kt.
const { deletion, fix, rewording, reviewed, request } = require('./data/checks.cjs');

const json = (value) => encodeURIComponent(JSON.stringify(value));
/** On the app's ground, or, for the two that only their hosts show, on nothing: the pictures have white or black under them. */
const onPhone = (ground = '') => async (page) => {
  await page.evaluate(() => { document.body.className = 'phone'; document.body.dataset.theme = LZ.theme({ props: {} }); });
  if (ground) await page.addStyleTag({ content: `body.phone { background: ${ground} } body.phone[data-theme="dark"] { background: #000 }` });
  await page.waitForTimeout(200);
};
const steps = (...all) => async (page) => { for (const step of all) await step(page); };

const LANGUAGES = `LZ.store.set({ languages: ['ca', 'es'], varieties: {}, language: null });`;
const GMAIL = `LZ.store.set({ appVoice: { 'com.google.android.gm': { register: 'formal', judgments: 'fix' } } }); LZ.appVoice.names['com.google.android.gm'] = 'com.google.android.gm'; LZ.card.kindsOf = () => ['fix', 'natural'];`;
const card = (app, query = '', { check = reviewed(deletion, fix), more = '', after, ...rest } = {}) => ({
  app: `popup-${app}`, board: 'FloatingCard', query: `check=${json(check)}&noStar=true&noLesson=true&${query}`,
  data: `(LZ) => { ${LANGUAGES} ${more} }`, after: after ? steps(onPhone(), after) : onPhone(), ...rest,
});
// The app's test hands the card its check as it is, whatever the rule leaves out.
const voice = (app, query, more) => card(app, `app=com.google.android.gm&${query}`, { more: GMAIL, ...more });

const COPIED = 'Et va bé si quedem dissabte a les cinc a la plaça de la Vila? Porto el pastís.';
const READING = { translation: 'Is it OK if we meet on Saturday at five in the main square? I\'m bringing the cake.', notes: [
  { quote: 'Et va bé', explanation: 'A light way to propose something.' }, { quote: 'la plaça de la Vila', explanation: 'The square by the town hall.' }] };

/** A card in each of [states], one under another. */
const stack = (app, board, states, { look = 'body.phone { padding: 16px; gap: 16px; }', ...more } = {}) => ({ app, board, ...more, after: async (page) => {
  await onPhone()(page);
  const drawn = [];
  for (const state of states) {
    await page.evaluate((props) => __dcSetProps(__dcRootName(), props), state);
    await page.waitForTimeout(80);
    drawn.push(await page.evaluate(() => document.querySelector('#dc-root').innerHTML));
  }
  await page.evaluate((all) => { document.querySelector('#dc-root').innerHTML = all.join(''); }, drawn);
  await page.addStyleTag({ content: `#dc-root, #dc-root > * { display: contents } ${look}` });
} });

const understand = (app, cards, more) => ({ app: `understand-${app}`, board: 'UnderstandCardMessages', query: `cards=${json(cards)}`, ...more });

/** A chip by itself, open or not, on the app's ground. */
const picker = (app, board, query, look, { data = '', open } = {}) => ({ app, board, query, data: `(LZ) => { ${LANGUAGES} ${data} }`, after: async (page) => {
  await onPhone()(page);
  await page.addStyleTag({ content: `#dc-root, #dc-root > * { display: contents } ${look}` });
  if (open) await page.click('.popup__choice .button');
  await page.waitForTimeout(200);
} });
const chip = (app, query = '', open = false) => picker(`app-voice-chip-${app}`, 'CardVoice', `app=com.whatsapp&${query}`,
  'body.phone { padding: 20px 36px; align-items: flex-start; } body.phone::before { content: ""; position: absolute; z-index: -1; inset: 16px 16px auto; height: 56px; border-radius: 24px; background: var(--card); }',
  { open, data: `LZ.store.set({ appVoice: { 'com.whatsapp': { language: 'ca', register: 'casual', judgments: 'fix' } } }); LZ.appVoice.names['com.whatsapp'] = 'WhatsApp';` });

const DOTS = 'the three dots of the cut name, two thirds of a dp to the side';
const WAITS = 'the bar moves: the two were caught at other moments';
const bar = (y) => ({ box: [36, y, 288, 4], why: WAITS });
const alone = '.popup__choice { display: none; }';

module.exports = [
  card('bottom', 'position=bottom'),
  card('middle', 'position=middle&language=ca'),
  card('top', 'position=top&language=es'),
  card('loading', 'state=loading', { ignore: [bar(762)] }),
  card('long-card', '', { check: request, after: async (page) => { await page.locator('.disclosure--meaning > .disclosure__header').click(); await page.waitForTimeout(600); } }),
  card('language-menu', 'position=middle&menu=language'),
  card('language-picked', 'position=middle&language=ca'),
  voice('voice', '', { ignore: [{ box: [284, 230, 12, 5], why: DOTS }] }),
  voice('voice-menu', 'position=top&menu=voice', { ignore: [{ box: [284, 42, 12, 5], why: DOTS }] }),
  voice('voice-chosen', `position=top&menu=voice&override=${json({ register: 'casual' })}`),
  card('typing', 'typeToAccept=true&typed=cin', { check: reviewed(rewording, fix),
    // The keyboard is 280 high.
    css: '.popup { padding-bottom: 296px !important; }', after: (page) => page.locator('.explanation__typing textarea, .explanation__typing input').focus() }),
  card('understand-copied', 'from=button', { check: reviewed(fix), css: alone }),

  stack('clipboard-cards', 'CardClipboard', [{ state: 'reading' }, { state: 'choose', text: COPIED }, { text: `${COPIED} `.repeat(6).trim() }, { state: 'empty' }, { state: 'not_text' }, { state: 'unavailable' }], { ignore: [bar(72)] }),
  { app: 'clipboard-popup', board: 'FloatingCard', query: `from=clipboard&text=${encodeURIComponent(COPIED)}`, after: onPhone(), css: alone },
  { app: 'share-choose', board: 'FloatingCard', query: `from=share&text=${encodeURIComponent('Et va bé si quedem dissabte a les cinc?')}`, after: onPhone('#fff') },
  { app: 'share-choose-long', board: 'FloatingCard', query: `from=share&text=${encodeURIComponent('Et va bé si quedem dissabte a les cinc a la plaça de la Vila? '.repeat(8))}`, after: onPhone('#fff'),
    ignore: [{ box: [303, 619, 21, 17], why: 'where a cut text ends: the app fits one letter more before the dots' }] },
  { app: 'recovery', board: 'FloatingCard', query: `from=recovery&text=${encodeURIComponent('Anteayer yo fui al cine con mis amigo')}`, after: onPhone('#fff') },

  // With somewhere to tell it, the picker shows the language it is given.
  stack('language-picker', 'LanguagePicker', ['', 'ca', 'fr'].map((selected) => ({ selected, onSelect: true })),
    { data: `(LZ) => { ${LANGUAGES} }`, look: 'body.phone { padding: 0 16px; align-items: flex-start; } .popup__choice { margin-top: 8px; }' }),
  picker('language-picker-open', 'LanguagePicker', 'selected=ca', 'body.phone { padding: 8px 16px; align-items: flex-start; }', { open: true }),
  picker('language-picker-open-above', 'LanguagePicker', '', 'body.phone { padding: 16px; align-items: flex-end; justify-content: flex-end; }', { open: true }),
  chip('rule'),
  chip('this-check', `override=${json({ register: 'formal' })}`),
  chip('menu', '', true),
  chip('menu-this-check', `override=${json({ register: 'formal' })}`, true),

  understand('waiting', [{ state: 'reading' }, { state: 'loading', text: COPIED }, { state: 'nothing' }, { state: 'unavailable' }], { ignore: [bar(72), bar(240)] }),
  understand('done', [{ state: 'done', text: COPIED, reading: READING }, { state: 'done', text: COPIED, reading: { ...READING, notes: [] }, back: true }]),
  understand('failed', [{ state: 'offline', text: COPIED }, { state: 'no_key', text: COPIED, back: true }]),
  { app: 'understand-popup', board: 'FloatingCard', query: `from=clipboard&job=understand&canGoBack=true&understandState=done&text=${encodeURIComponent(COPIED)}`,
    data: `(LZ) => { LZ.data.readings[${JSON.stringify(COPIED)}] = ${JSON.stringify(READING)}; }`, after: onPhone(), css: alone },
];
