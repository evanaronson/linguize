# The check card

`CheckCard.dc.html` is the app's `ResultCard` with its `CheckViewModel`: it loads, shows the changes, walks them, accepts, undoes, asks what you meant, checks again, fails and retries, and hands back the text. A host gives it a text and hears what came of it. The popup, a note and a chat message all use this one part.

Files: `card.css`, `card.js` (rules, `LZ.card`), `data-card.js` (samples, `LZ.data.checks`), and the parts `Card*.dc.html` and `TeachMe.dc.html`.

## Head lines

After the usual ones, in this order. `data-settings.js` and `data-history.js` come first: the card reads Settings, the Phrasebook and History from them.

```html
<link rel="stylesheet" href="card.css">
<script src="data-settings.js"></script>
<script src="data-history.js"></script>
<script src="card.js"></script>
<script src="data-card.js"></script>
```

`Main.dc.html` already has them. A part's own head isn't loaded when it is imported, so every board that shows a card needs these lines.

## Use

A note (the card sits in the scrolling page, flat):

```html
<sc-if value="{{checking}}" hint-placeholder-val="{{ false }}">
  <dc-import name="CheckCard" text="{{checked}}" language="{{language}}" host="note" session="{{session}}" on-apply="{{apply}}" on-change="{{changed}}"></dc-import>
</sc-if>
```

```js
check: () => this.setState({ checked: this.state.draft }),       // the text as it was when Check was tapped
language: LZ.store.get('language', null) ?? '',                  // '' detects it
session: `note:${note.id}`,                                      // kept while the writer visits Settings and comes back
apply: (outcome) => { this.setState({ draft: outcome.text, checked: null }); LZ.card.forget(`note:${note.id}`); },
```

A chat message (floats over the composer, scrolls inside, says Send):

```html
<dc-import name="CheckCard" text="{{draft}}" language="{{conversationLanguage}}" host="chat" max-height="420" session="{{session}}" on-apply="{{send}}"></dc-import>
```

```js
send: (outcome) => {
  const session = LZ.card.save(outcome, { chat: { id: chat.id, title: chat.title }, time: [writing, reviewing] });   // in History; null when History is off
  this.sendMessage({ raw: outcome.original, text: outcome.text, changes: outcome.changes.filter((it) => it.decision === 'accepted'), session });
},
```

The card is as wide as what holds it. It draws no scrim, header or page.

## Props

| Prop | |
|---|---|
| `text` | What to check. New text is a new check. Any text works: a sample when it is one (below), else common mistakes are found in it, else it's clean |
| `check` | Instead of `text`: a sample's id, or a check object |
| `language` | The language asked for, `'ca'` or `'es'`; empty detects it. Another one checks again |
| `host` | `popup` (default), `note` or `chat`. Sets Replace or Send, Save or Close, the star, the shadow and the wrong-language hint |
| `session` | A key. The card comes back as it was left when its host is drawn again. `LZ.card.forget(key)` once it's done |
| `max-height` | Pixels. Longer content scrolls inside. Leave it out in a note |
| `app` | The app the text came from, for a starred phrase |
| `kinds` | `['fix']` or `['natural']` to override Settings' What to suggest |
| `read-only` | Text that can't be put back: only Copy, no Accept |
| `can-leave` | With `read-only`: still offers Save and Close, as shared text does |
| `recheck` | A number. A new one checks the same text again |
| `messages` | `popup`: the texts on the screen behind, for Pick their message |
| `state` | For boards: `loading`, `done`, or a failure (`no_key`, `bad_key`, `bad_model`, `offline`, `timeout`, `rate_limited`, `server`, `bad_response`, `too_long`, `too_many`). Without it the card loads, then answers |
| `retained`, `settled` | For boards: a `new LZ.card.Revision(text, edits, accepted)` kept while it checks again, and what was already clarified |
| `no-lesson`, `no-settings`, `no-star` | Leave out Teach me, the way to Settings, or the star |
| `open`, `accepted`, `typed`, `type-to-accept`, `meaning-open`, `lesson-state` | For boards: the open change's id (`-1` for none), `[[0], [1]]` accepted in those steps, half-typed text, the setting, Meaning open, Teach me's `loading`, `failed` or `ready` |

| Callback | |
|---|---|
| `on-apply(outcome)` | Replace or Send. Put `outcome.text` back and close the card |
| `on-leave(outcome)` | `popup`: Save or Close with nothing accepted |
| `on-change(outcome)` | After every step, so a host closed some other way still has the accepted text |
| `on-settings()` | Open settings, for a key or model problem. Without it: `LZ.nav.open('settings')` |
| `on-understand()` | Adds the Understand copied text row |

`outcome`: `{ phase, accepted, text, original, language, detected, changes, meaning, assumptions, landing, settled }`. `phase` is `loading`, `failed`, `reviewed`, `unclear` or `wrong_language`; `accepted` counts accepted changes; `text` is `null` when that's 0; each of `changes` has a `decision`: `accepted`, `ignored` or `covered` (inside an accepted rewording). A clean text is `reviewed` with no `changes`.

To know whether a text needs a card at all: `LZ.card.check(text, language).edits.length`.

## Over another app

`FloatingCard` is the popup: the scrim, the wordmark, the language and app voice pickers, and this card, `UnderstandCard` (a message someone else wrote, explained), or the choice between them. It covers the nearest positioned box, so it goes last in a `.phone`.

```html
<dc-import name="FloatingCard" from="menu" text="{{selected}}" language="ca" app="com.google.android.gm" session="messages-card" on-close="{{closed}}"></dc-import>
```

`from`: `menu` (a text selection), `button` (the accessibility button), `clipboard` (the Quick Settings tile) or `share`. `on-close(text)` gives the text to put back, or `null`; it saves to History and copies by itself. `position` and the rules come from Settings. `LZ.phone` holds what the two phone screens remember.

## A past check

`CardRecord` shows a sent message's or saved check's changes, read only. `CardMeaning` shows its meaning and how it lands.

```html
<dc-import name="CardRecord" text="{{check.text}}" changes="{{changes}}" origin="{{origin}}"></dc-import>
<dc-import name="CardMeaning" check="{{check}}" place="page" read-only="{{yes}}"></dc-import>
```

`changes`: `[{ kind: 'fix' | 'natural', from, to, why, impact, confidence, status, lesson }]` in the text's order. `status` is the quiet line under the change ("Accepted"). Without `impact` there are no meters. `origin`: `{ language, app }` for the star; leave it out in Chat. `check` for `CardMeaning`: `{ text, meaning, assumptions, landing }`.

`CardText` is one text with its changes, `TeachMe` one lesson, `CardFailure` a failure with its way out (`reason`, `on-retry`, `on-settings`).

## A sample check

```js
LZ.card.make({
  id: 'ca-platja', language: 'ca',
  text: 'Diumenge vam anar a la playa.',
  changes: [
    { kind: 'fix', from: 'playa', to: 'platja', why: '“Playa” is Spanish.', confidence: 10, impact: 8, lesson: 'ca-platja' },
    { kind: 'fix', from: '', after: 'sí', to: ',', why: '…', confidence: 9, impact: 2 },   // an insertion says what it follows
  ],
  assumptions: [{ about: 'Who’s coming?', assumed: '…', words: '…', alternatives: ['…'] }],  // a change rests on them with assumes: [0]
  meaning: 'On Sunday we went to the beach.',
  landing: { text, overall: 'lands_well' | 'could_land_differently' | 'could_land_badly', summary: 'friendly', warmth: 4, directness: 3, formality: 1, drivers: ['words in text'], notes: ['…'] },
  next: { '…': 'other-id', meaning: 'other-id', reply: 'other-id', retry: 'other-id' },      // the check after that answer
})
```

`kind: 'unclear'` is a text Linguize couldn't understand. `withheld: ['natural']` says some suggestions are missing. `fix` changes are in one order and `natural` in another, each in the text's order. Scores are 0 to 10. `lesson` names one of `LZ.data.lessons`; without it Teach me makes a short one from the change.

Add your own with `Object.assign(LZ.data.checks, { [id]: LZ.card.make({ … }) })` in your data file, after `data-card.js`. A text that equals a sample's always gets that sample.

Samples: `ca-platja` (three fixes and a rewording), `es-boletos` (clean), `ca-claus` (an assumption to clarify), `ca-assaig` (couldn't be understood), `es-llaves` (gaps filled in), `es-contrato` (a deletion, and a rewording that covers a fix), `es-problema` (some suggestions missing).

## What it shares

| Where | What |
|---|---|
| `LZ.store` `settings` | `typeToAccept`, `vibrate`, `sound`, `suggest`, `historyEnabled`, `hasKey` |
| `LZ.phrases` | The star |
| `LZ.saved` | `LZ.card.save(outcome, { app \| chat, time, asWritten })` |
| `LZ.store` `clipboard` | What Copy copied, which Paste reads |
