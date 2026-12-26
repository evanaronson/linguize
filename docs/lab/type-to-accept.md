# Type to accept

Accepting a change by typing it. A switch in **Settings › Checking**, off by default.

## The problem

Accepting a change is one tap. The text gets better, but the writer doesn't: a tap on
Accept doesn't make them notice that *estas* became *estàs*, so they write *estas* again
tomorrow. The owner wanted a way to make the correction pass through their own fingers.

## How it works for the writer

With **Type to accept** on, every check card (the popup over other apps, the selection-menu
card, Chat's review panel, Notes, the clipboard card: they all share `ResultCard`) works
like this:

- The [review flow](review-flow.md) still opens on the first change and walks them in
  order, rewordings first, so a fix is never typed only to be replaced by a rewording. On the
  open change, the **Accept** button is replaced by a field. When the card first shows,
  nothing has focus and the keyboard stays down, so the writer sees the whole result first
  (see [First look](#first-look)). A tap on the field focuses it and opens the keyboard.
- The writer types the change's new text, the bold part of "estas → **estàs**".
- The field compares as they type. While the text is still the start of the change,
  nothing happens. The moment one character is off, the field turns to the error state
  (the theme's error colour and outline) with a short "Not quite" under it, short enough
  to sit beside Skip on a phone. Screen readers hear "Not quite. Check the change above".
  Fixing the character clears it.
- As soon as the text matches exactly, it is **correct** (below): a short beat that shows
  it, then the change is accepted, with no extra tap. It is the same Accept as the
  button's: the same History recording, the same move to the next change, whose field
  opens empty, takes focus by itself and keeps the keyboard up.
- **Skip** stays beside the field, as does the Phrasebook star.
- **Teach me** closes the keyboard and leaves the field, so the lesson has the room. What
  was typed stays; a tap on the field brings the keyboard back.
- With the switch off, the card is exactly as before.

## First look

The owner, with the switch on: the card autofocused the first change's field and the keyboard
came up over much of the card before they had seen the result. Now:

- **When the card first shows, nothing is focused.** The writer sees the whole card: the
  text, the open change, Meaning. The field is there, empty, with its placeholder.
- **The keyboard opens when the writer reaches for it**: a tap on the field, or a tap on
  another change in the text (which opens that change with its field focused).
- **Once the writer has engaged** (typed in a field, tapped one, tapped a change, or accepted
  a change with the screen reader's action), every later change's
  field takes focus by itself, as before, so they can fly through. Within the same
  explanation the field keeps focus between changes; in a new passage the new field takes it.
- **Skip is not engaging.** Skipping before engaging moves on with nothing focused.
- Engagement belongs to the check shown: a new answer (a retry, a clarification, another
  language) starts unfocused again.
- **Room to type** is unchanged: it starts once a field has focus and the keyboard is up.

### No keyboard from the app below

The owner, over WhatsApp, after the first look shipped: the card showed with its field
unfocused, but a keyboard was up under it. It was WhatsApp's: the writer had been typing
there, and the popup no longer took focus into its own field, so nothing closed it. Typing
went to WhatsApp (or nowhere), its keys could land on the card's backdrop, and the navigation
buttons under it were invisible though they still worked: "Keyboard didn't work… it just
didn't show the buttons at the bottom." (Before, the autofocused field made the keyboard the
card's own, which hid this.) Now, on every way in:

- **The first look comes with no keyboard at all.** Whatever keyboard is up when the card
  opens closes. The text-selection menu, Share and Copy & check popups ask for it to close as
  their window first takes focus, besides keeping it hidden for the window
  (`SOFT_INPUT_STATE_ALWAYS_HIDDEN`), which Android doesn't always honour for a see-through
  window over the app that has the keyboard. The accessibility button's card keeps the soft
  keyboard hidden while it shows (see [the spec](../accessibility-spec.md#the-keyboard)).
- **A tap on the field (or on a change) opens the keyboard for the card's field**, never for
  the app below; after that later fields take focus by themselves, as above.
- **Back** is unchanged: with the keyboard up it only closes it; with it closed, Back does
  what it always did.
- **The navigation buttons** always show: the popups keep Android's scrim behind three-button
  navigation with icons for the theme (`enableEdgeToEdge`), and the accessibility card never
  covers the navigation bar or the keyboard.

## Correct: the beat before the accept

Accepting the moment the last character landed made the field vanish under the writer's
finger, which "feels like a bug". Now an exact match first shows that it's right:

- **The field.** It locks (more typing is ignored), its outline turns ink, its text turns
  semibold and a check appears at its end. Screen readers hear "Correct" (the check is a
  polite live region). The theme has one colour, proof vermilion, kept for marks and
  errors; success is ink with a check, as elsewhere on the card ("Looks good", "All
  accepted"). No overlay, no banner.
- **The text above.** The change resolves in place. The card writes a pending change as its
  old words struck through, then the new ones ([one change view](review-flow.md#one-change-view));
  on a match the struck old words fade out and the underline lets go, over the expand time,
  while the new words alone get a brief soft highlight in the mark's colour, which rises,
  holds and fades (`Motion.SETTLE_MILLIS`, 600 ms: twice the expand time plus the collapse time of
  the [expand pattern](expand-pattern.md)). The writer sees their sentence fixed: by the
  accept, only the new words are left, which is how an accepted change looks. (The faded
  old words still take their room until the accept, so the line closes up then.) Deletions
  keep Accept.
- **The hold.** `Motion.CORRECT_HOLD_MILLIS` is 700 ms from the match: under about 400 ms the
  success isn't registered before it's gone; over a second it feels sluggish across many
  changes. Then the change is accepted through the same `onAccept`, exactly once, and the
  card moves on with the existing motion. After the last change it's the same beat, then
  the card's usual finished state (the final text, then "2 changes accepted, Undo, Replace").
- **Leaving during the hold** (the card closes, Edit message, Skip, rotation) still accepts
  the matched change, once: the writer typed it right.
- **Motion.** The hold and the other waits are counted in frames, like animations, so they
  pause with the screen. The system's animator scale shortens the motion (the settle, the
  panels), not the hold, so the success state always shows; with animations off the change
  simply shows settled.
- **Feel and sound.** Two switches under Type to accept, shown while it is on: **Vibrate
  when correct** (on by default), a light `CONFIRM` haptic (a keyboard tap where that isn't
  available), not played when the system's touch feedback is off; and **Sound when
  correct** (off by default), a short, quiet two-note sound on the sonification stream at
  its system volume, never while the ringer is on silent or vibrate. Both are stored in
  `lab_type_to_accept`. The sound is original, generated by `scripts/make_correct_sound.py`
  (see `assets/lab_sounds_SOURCES.md`), 11 KB.

## Room to type

The owner, typing a change in Chat with the keyboard up: "I can't see the actual thing I'm
correcting." The screen showed the partner's last bubble, Edit message, and the card
scrolled to its explanation; the writer's own text, with the change in it, had scrolled
away. The fix is about size, not a different mode: while the field has focus and the
keyboard is up, the writer's text around the change and the field are in view together,
and the space comes from what can give it up.

- **The text around the change.** A text of more than four lines narrows to the change's
  lines with one line above and one below (`typingWindow`), faded at the edges where it
  goes on. The rest of the text is still there for screen readers; it widens again when
  typing ends. A short text shows whole.
- **In view together.** The card (or the screen, in Notes) scrolls so that the line before
  the change, the change line ("de una → d'una"), its reason and the field are all in view;
  if that can't fit, at least the change itself and the field. It does this once the panel
  has opened, and again whenever the keyboard settles at a new height. While typing, the
  explanation's own scroll into view (which brought the whole panel up and pushed the text
  away) stands back.
- **Nothing is removed.** Impact and Confidence, Teach me and Meaning stay on
  the card, below the field, where scrolling reaches them.
- **Chat.** The review normally takes at most 62% of the height above the keyboard, so the
  conversation stays in view. While typing it takes all of it: the conversation yields its
  height (it stays in place, scrolled, and comes back as the keyboard closes). Edit message
  stays above the card as a slim bar, and Send as written keeps its place under it.
- **The floating card** normally leaves a fifth of the screen free to tap away; while
  typing it takes the room above the keyboard. **Notes** ends the page above the keyboard
  while typing, so scrolling can reach the field.
- **When it ends.** As soon as the field loses focus or the keyboard closes (after the last
  change, Back, Teach me), the layout relaxes, with the expand pattern's motion. The height
  shares animate, not the heights, so the review still follows the keyboard as it moves.
- **How it's known.** The field's real focus and the keyboard's real IME insets
  (`imeVisible()`, the signal Back already uses), held for 250 ms when they drop
  (`Motion.TYPING_HANDOFF_MILLIS`) so moving from one change to the next doesn't make the layout
  jump. With the switch off there is no field, so nothing changes.

## Decisions

**What to type.** The change's new text as the card shows it: line breaks inside it read
as one space, and spaces at either end are dropped. Spaces inside count ("de la", not
"dela"). What's typed gets the same treatment: keyboards add a space after a word (or two),
so spaces at either end of the typing are ignored and a run of spaces counts as one.

**Exact characters.** Case, accents and punctuation all count: accents are often the
lesson, so *estas* and *estás* are both "not quite" for *estàs*. Two exceptions, both
about how text is encoded rather than what it says:

- *Unicode forms are the same.* é typed as one character, or as e followed by a combining
  accent, is the same é (canonical equivalence, compared in decomposed form). The writer
  isn't told they're off while a letter still waits for its accent (a dead key).
- *Apostrophes are one.* ' (straight), ’ (typographic) and ʼ (modifier letter) all
  match each other. The model writes either, and keyboards type either; making the writer
  hunt for the right one teaches nothing about the language.

**Deletions and spacing keep Accept.** A deletion ("remove yo") has nothing to type, and a
spacing change (a space, a line break) has nothing visible to type. Asking the writer to
type nothing, or a lone space, would be a ritual, not a lesson. So those changes keep the
normal Accept button. An insertion is typed like any other change.

**Long rewordings are typed in full.** A rewording can be a whole clause. The field wraps,
so the writer sees everything they typed, and typed line breaks are dropped. Typing a long
rewording is the point of the setting; Skip is there when it isn't worth it.

**No Accept all.** The sections have no Accept all while the setting is on: one tap would take
every change without typing any, which is what the setting is there to stop (the owner: "accept
all is like cheating because you don't have to type the right thing"). Each change is typed or
skipped. With the setting off, Accept all is there as before.

**What still accepts without typing.** The screen-reader action on the text that accepts a
change ("Accept amigo to amigos") stays, because it is how the card is used without seeing the
field. The copy buttons still copy the text with every fix in it.

**Where the switch lives.** Settings › Checking, under What to suggest: both say how checks
behave on the card. Not App, which is about the app's shell (Start on).

## Accessibility

- The field's label names what to type: "Type estàs to accept it". The placeholder says
  "Type the change".
- The error is set on the field (Android's error state) and its message is a polite live
  region, so it is read out as it appears, in full ("Not quite. Check the change above").
- A match is announced as "Correct" (a polite live region on the field's check).
- While the text is narrowed for typing, screen readers still get the whole text and its
  per-change actions; nothing on the card leaves the semantics tree.
- The review flow's spoken position ("Change 2 of 5. estas becomes estàs") is unchanged.

## The keyboard's language

The writer types the change in the language being checked, so the field hints that language to
the keyboard (`EditorInfo.hintLocales`), with the region of the writer's variety ("es-MX"), as
the [Chat composer](chat.md#the-composer-speaks-the-language) does. It is the language the check
was asked for: the conversation's in Chat, the app's in Notes, the Catalanize or Castilianize
entry or the card's picker in other apps. Under Auto-detect there is no hint, even once the
check found a language. `CardActions.keyboardLanguage` (from `CheckViewModel.checkLanguage`)
reaches the field through `LocalKeyboardLanguage`; `typeToAcceptKeyboardOptions(tag)` keeps
autocorrect and capitals off and adds the hint.

## How it's built

- `data/lab/TypeToAcceptPreferences.kt`: the switch, in its own preferences file
  (`lab_type_to_accept`), never the app's `settings`. Nothing changes in History.
- `ui/settings/TypeToAcceptSetting.kt`: the switch row (`SwitchRow`), placed in the
  Checking card of `SettingsScreen`.
- `ui/card/TypeToAccept.kt`: `TypeToAccept` (the pure rules: `target`, `typed`,
  `progress`), and `TypeToAcceptField`, built on the shared `LinguizeTextField`, which
  accepts through the same `onAccept` as the button, once.
- Small hooks: `Suggestions` reads the switch once per check and passes it through the
  review flow (`ReviewSelection.typeToAccept`). `ChangeExplanation` turns it into a
  `TypeTarget` (the change's id and text) for the open change; `ExplanationPanel` shows the
  field instead of Accept when it has one. The field is keyed on the change's id, so each
  change starts empty. `LinguizeTextField` gained `announceSupporting` for the live message.
- Room to type: `CardTyping` (in `TypeToAccept.kt`) holds whether a field has focus with the
  keyboard up (`active`), the change resolving (`resolving`) and where the field sits.
  `ResultCard` keeps one, or uses its host's (`LocalCardTyping`): Chat's
  `ConversationAndReview`, `FloatingPopup` and Notes' `NotePage` provide one so they can
  give the card the room. `TrackTyping` sets `active`. `HighlightedText` narrows the text
  (`typingWindow`, a layout modifier with a fade) and keeps the change and the field in view
  (a `BringIntoViewRequester` with the rectangle from the change's line to the field).
- First look: `ReviewFlow.engaged` (set by an accept, a tap on a change, or `engage()` from
  the field when it gains focus or is typed in) is passed down as `ReviewSelection.autoFocus`
  and `TypeTarget.autoFocus`. `TypeToAcceptField` requests focus and shows the keyboard for a
  change only when `autoFocus` is true, once per change (`LaunchedEffect(key, autoFocus)`).
- Correct: `TypeToAcceptField` is one field per explanation (its state is keyed on the
  change, the field isn't, so focus and the keyboard stay between changes). It locks on a
  match, waits `Motion.CORRECT_HOLD_MILLIS` by the frame clock (`Motion.frameDelay`) and accepts once,
  also from its dispose. `LinguizeTextField` gained `success` (ink outline, check,
  "Correct") and `spokenSupporting`. `CorrectFeedback.kt`: `CorrectFeedback` reads the two
  switches and calls a `FeedbackOutput` (the device, or `LocalFeedbackOutput` in tests).
  `TeachMe` takes `onOpen`; `LocalLessonTeacher` lets tests give the card a lesson writer.

- No keyboard from the app below: `FirstLookKeyboard` (in `menu/`) closes the keyboard once,
  as a popup activity's window first takes focus (the insets controller and the input method
  manager). The accessibility card: `CardKeyboard` and `OverlayWindow` (see
  [the spec](../accessibility-spec.md#the-keyboard)).

Tests: `TypeToAcceptTest` (the rules; the switches gate the feedback; the settle fits in the
hold), `TypeToAcceptCardTest` (off is unchanged; a deletion keeps Accept; the card opens with
nothing focused and no keyboard, and a tap on the field focuses it and opens the keyboard; Skip before engaging focuses nothing; a tap
on another change opens its field focused; typing, the error and its clearing, accepting and
moving on, the next field focused by itself; Skip), `TypeToAcceptLayoutTest` (real IME insets
and its own frame clock: the change and the field in the card's viewport together, in a
long text and in a lower section; the rest stays below the field; the layout relaxes when
the keyboard closes or focus leaves; off is unchanged; Correct, then one accept after the
hold, with focus kept into the next change; the struck old words fade out during the hold and
only the new words are left after it; leaving mid-hold accepts once; the switches;
Teach me leaves the field and keeps what was typed), `ChatTypingRoomTest` (the review takes
the height and the conversation yields it, then gets it back), `TypeToAcceptSettingTest`
(off by default, persists; the two switches under it, their defaults, persisting),
`CheckViewModelTest` (the selection popup closes a keyboard left up by the app below as it
first takes focus, and still keeps it hidden for its window; its navigation bar keeps the
scrim, with icons for the light and the dark theme), `OverlayKeyboardTest` and
`ReplacementRecoveryTest` (the accessibility card: show mode hidden while it shows, back as a
card field takes focus, which opens the keyboard, and on a detour and on closing; the window
fits above the keyboard and inside the navigation bar).

## Limits

- The switch is read when a check is shown. Turning it on while a card is open applies from
  the next check.
- That the app's keyboard below really closes as the card opens, and that the navigation
  buttons show under the card's own keyboard, can only be seen on a device: Robolectric has no
  other app, no keyboard window and no navigation bar. The tests check what the card asks of
  Android.
- Focus waiting for the first tap, then the field opening the keyboard by itself, the room to
  type, the haptic and the sound have been checked in tests (Robolectric, with IME insets sent to the view), not yet on a
  device: not on the popup over other apps, where the keyboard and the card share the
  screen, and not with each keyboard's own animation.
- Moving from the rewordings to the fixes changes passage (rewordings are walked first), so
  a new field takes focus a frame later and the keyboard may blink there. Within a passage
  the field stays.
- The sound loads when a card first shows with it on, so the very first match after turning
  it on in Settings may be silent.
- Keyboard autocorrect is asked to stay off in the field; some keyboards ignore that.
- The language hint only helps when the writer has that keyboard language installed, and only
  where the keyboard honours hint locales (not yet seen on a device).
