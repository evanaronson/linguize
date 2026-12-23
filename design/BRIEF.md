# Building a prototype screen

Every screen of the app exists here as a web page a claude.ai Design canvas can show and edit. `Main.dc.html` is the
whole app in one phone: it draws each screen's own board and keeps the back stack. It also draws what
the phone adds: a keyboard for the field being typed in, and Back on the Escape key (the keyboard first, then what is
open, then the page). The app's source is the truth;
the pictures its tests draw are the check.

## Files

| Path | What it is |
|---|---|
| `design/canvas/<Name>.dc.html` | One board: a screen, a state of one, or a shared part |
| `design/canvas/kit.css` | The shared components as classes, one block per composable in `ui/components`. `Components.dc.html` shows each |
| `design/canvas/generated/` | Colours, type, wording, icons, languages and motion, written from the app by `scripts/design/generate.py`. Never edit |
| `design/canvas/proto.js` | `LZ.nav` (routes, back), `LZ.store` (what the writer changed), `LZ.watch`, `LZ.notify` (snackbar), `LZ.theme` |
| `design/canvas/data.js`, `data-<area>.js`, `<area>.css` | Sample content and an area's own styles |
| `design/boards/<area>.json` | A page of the canvas: its screens, their rows of boards, and the Kotlin files each mirrors |

## A screen

Start from `NoticesScreen.dc.html` (its `<head>` lines are the same everywhere; add your area's css and js after them,
and also to `Main.dc.html`). A screen is `<div class="phone" data-theme="{{theme}}">` holding `AppBar`, a
`<div class="scroll">` with the content, and `AppTabs` where the app shows them (the four tabs, a conversation, a note).
`HomeActivity.kt` says which bar each page has.

- **Build from the Kotlin source**, in its order, with its exact sizes: 1 dp is 1 px. Use kit classes first; what only
  your screen has goes in `<area>.css` with a class named after the composable. Compose's `Column` doesn't stretch its
  children (`.col`), and `spacedBy(n)` is `gap`.
- **Colours** only as `var(--on-surface-variant)` and the like, named as in `Theme.kt`. **Text styles** only as
  `t-body-large` and the like. **Icons** `<i class="ic ic-check"></i>`.
  A size written in an area's css needs its font too: `font-family: var(--font-14); font-size: 14px`. Each size has a copy
  of Roboto with letters as wide as Android draws them, so lines wrap where the app's do (`scripts/design/fonts.py`).
- **Wording** comes from the app. Write it as literal text with its resource name, `<span data-str="history">History</span>`,
  so it can be edited on the canvas; `scripts/design/check_boards.py` compares it with `strings.xml`. Text with counts or
  names in it: `LZ.s('name', …)` or `LZ.plural('name', n)` in `renderVals()`. Never write your own UI wording.
- **Motion** uses `var(--m-expand)`, `var(--m-collapse)`, `var(--ease)`, `var(--m-reveal)` with `var(--ease-reveal)`, and
  `LZ.motion.CORRECT_HOLD_MILLIS` and so on. Never a duration of your own for something the app animates.
- **It works.** Every control does what the app does: rows open their route, switches switch, filters filter, menus open and
  close, text can be typed, delete deletes and can be undone. Keep what other screens must see in `LZ.store`, the rest in
  `state`. Every tap that leaves goes through `LZ.nav.open(route)` with the app's own route token (`Screen.saved` in
  `Navigation.kt`). Leave nothing that looks tappable and isn't.
- **States** (empty, loading, error, off) are a `state` tweak in `data-props`, plus a small board that imports the screen
  with it: `<dc-import name="WordsScreen" state="empty"></dc-import>`.
- **Real elements**: `<button>`, `<input>` with a label, `aria-label` on an icon button, `aria-checked` on a switch or radio.
- **Size**: `$preview` height is the screen's whole content, so the board shows all of it; the app shows it at 800.

## Rules of the canvas runtime

- `{{ path }}` is a lookup, never an expression. Work values out in `renderVals()`. In a list, put handlers on each item.
- `<sc-if value="{{x}}" hint-placeholder-val="{{ false }}">`, `<sc-for list="{{xs}}" as="x" hint-placeholder-count="3">`.
- `<dc-import name="Part" some-prop="{{x}}">children</dc-import>`: props arrive in camelCase as strings or values; children
  as `this.props.children`, returned from `renderVals()`. Its wrapper has no box of its own (`display: contents`).
- Close every tag, quote every attribute. Events are `onClick`, `onInput`. An input with `value` needs `onInput`.
- Plain JavaScript in `class Component extends DCLogic`. No markup built in scripts, no network, no emoji.

## Checking

    node scripts/design/check.cjs --out design/.runtime/shots WordsScreen "Main?route=words"     loads, and draws at 3x
    node scripts/design/compare.cjs progress        every picture the app's tests drew of an area, against the prototype
    node scripts/design/compare.cjs words-used      one of them

`design/compare/<area>.cjs` gives each of the app's pictures the board that shows it, and the board the data the app's test
used, so the two must be the same: every text, icon, colour and edge, light and dark. A screen is done when all its pictures
say "same" and `node scripts/design/crawl.cjs --only <kind>` finds nothing dead. The pictures come from the app's `*ShotsTest`
classes, in `app/build/screens`.

## `design/boards/<area>.json`

A file is a page of the canvas: a part of the app, in the app's own order (`PAGES` in `canvas.py`). A `section` is a screen,
and its rows are always in this order: **The screen** (first the board of how it normally looks, which the map on the first
page also shows), then rows of its own if it needs them, **Menus and actions**, and **Empty, loading and failed**. A title says
what is different ("Loading"), not the screen again. A part that is no screen goes on `pieces`, what Android draws on `phone`.

    [{"section": "Words", "row": "The screen", "boards": [
      {"file": "WordsScreen", "title": "Words", "sources": ["ui/words/WordsScreen.kt", "ui/words/WordDecks.kt"]},
      {"file": "WordsSpanish", "title": "Spanish"}]},
     {"row": "Empty, loading and failed", "boards": [
      {"file": "WordsEmpty", "title": "Nothing yet"}]}]

## The writer in the samples

One person, on every screen: an English speaker in Barcelona who writes Catalan (Central) and Spanish (Mexican, informal).
They chat with friends and colleagues in WhatsApp and Gmail and practise in Linguize's chat. Today is Tuesday 17 November
2026, 14:20. Sentences are short, ordinary and correct where they should be; mistakes are ones a learner makes
("la playa" for "la platja", "he anat a comprar pa" is right). Never lorem ipsum, never a real person's full name.
