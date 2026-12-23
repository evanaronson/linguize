# Accessibility shortcut reliability

Status: delivered. The owner-tested lookup behavior comes from build 72
([33fd5fc7](https://github.com/evanaronson/linguize/commit/33fd5fc7346b8624531c097d31c9a7e84c5e39ef)).
The temporary diagnostic probe is absent from the current implementation.
This document keeps the reliability evidence and the contracts that remain in force.

## Evidence and outcome

The owner's build 143 screenshot showed both taps reaching the service: the first returned a container and hit the bounded lookup limit; the second returned an editor and displayed the card. Build 152 added one fresh query after 100 ms within the original tap and source window. The owner subsequently reported being unable to reproduce the two-tap failure. The production version retains that retry and removes all preview diagnostics.

On the owner's Galaxy S21, WhatsApp and Telegram worked while ChatGPT initially appeared to do nothing. The temporary probe established that ChatGPT's tap reached Linguize, but Android's service-wide input-focus lookup returned a non-editable item, without edit actions or an input-focused flag.

The bounded fallback found a focused editor. Some attempts reached the traversal limit before completing the search. Build 72 checks the returned item's subtree first, then the active source window if that subtree has no candidate. After retrying, the owner confirmed that ChatGPT worked and subsequently confirmed the requested replacement and clipboard checks. This is handset evidence for the tested cases, not a guarantee for every conversation or app version.

Build 65 fixed the separate WhatsApp Accept regression by detaching the overlay before replacement while keeping the check alive to record the result. The owner confirmed that replacement worked and Accept left the clipboard unchanged.

## Delivered behaviour

- Read writing only after an explicit shortcut tap. Keep the existing selection, card and manual Try it interaction.
- Keep the direct input-focus lookup. Recognize an editable node or one exposing Set text.
- On Android 13+, clear the accessibility node cache at the start of each explicit tap. Chat navigation can replace virtual editors while cached input focus still identifies the previous editor; refreshing that node cannot discover the replacement. Older Android versions retain the existing lookup path.
- If the service-wide focus query is missing or returns a container, query input focus within the active source window before scanning. This handles a missing global focus result without requiring a second tap when the window already exposes its focused editor.
- For fallback, require the source app and window to match the active root. Search the returned item's subtree first, then the same-window root only if the complete subtree has no candidate.
- Accept only one visible, enabled, input-focused editor. Bound each scan to 128 nodes and 150 ms. A private, ambiguous or incomplete scan cannot supply writing to Check. A lone unfocused editor is insufficient.
- When lookup reaches its limit, retry the fresh query once after 100 ms within the original tap. A new tap, service destruction, screen lock or source-window change cancels it. Private, ambiguous and genuinely empty fields do not schedule retries; a second limited lookup falls through to clipboard-based Understand.
- Check password and private-field metadata before reading contents. Refresh every candidate, including the direct result, before reading text; cached nodes may still hold the text from before focus changed. Recheck fallback eligibility and the active source window before reading.
- Give a short toast on failure, with instructions to focus the field and retry or paste into Try it. The temporary settings line, tap count, availability state, and stage tracking have been removed.

## Existing contracts

Individual Accept and Accept all change the card preview and keep the card open. Once all suggestions are resolved, the final text stays visible and can be copied. Replace or dismissal puts accepted changes back. Explicit Copy copies the chosen version, shows a brief toast, and keeps the popup open. Accept never copies, including when replacement fails.

Replacement targets the original field after the overlay detaches. Refresh it and require its full text to match the original before Set text. Preserve surrounding text and cursor placement.

Keep one History session per Check popup, Origin.Button, the source package and existing outcomes. Understand and unavailable inputs create no session. Start the check only after display setup succeeds; dispose of partial setup on failure. Replacement uses the text-action return value without post-write polling; see [History today](history.md) for what that outcome can establish.

## The keyboard

The card first shows with no keyboard ([Type to accept, First look](lab/type-to-accept.md#first-look)).
The writer was usually typing in the field the button reads, so that app's keyboard is often
up when the card opens. Left up, it stays over the card, types into the app below and not the
card, and the card's field looks unfocused under a working keyboard.

- **While the card shows, the soft keyboard is kept hidden**: the service sets its soft
  keyboard show mode to hidden (`SoftKeyboardController`, no extra permission), which closes
  the app's keyboard. `SOFT_INPUT_STATE_ALWAYS_HIDDEN` on the window alone did not reliably
  close another app's keyboard.
- **A card field taking focus gives the writer's show mode back** (a tap on the field or on a
  change, or a later field taking focus by itself once the writer engaged), in the same input
  event, and the field asks for the keyboard again a moment later, so the keyboard opens for
  the card's field.
- **The writer's show mode comes back** when the card hides for a detour (opening the app or
  settings), and when it closes, however it closes, including the recovery card and the
  service going away. Back over the app, the card hides the keyboard again unless one of its
  fields still has focus. What comes back is the mode the service had before, whatever it was.
- **The window fits above the keyboard and inside the navigation bar.** An accessibility
  overlay is layered above both the keyboard's window and the navigation bar. Laid out in
  screen, Android's compatibility fitting left the keyboard out, so the card's backdrop lay
  over the keyboard: its keys could reach the backdrop (which closes the card) instead of the
  keyboard. The window now fits the navigation bar, caption bar and keyboard explicitly; the
  backdrop still reaches under the status bar, and the card pads itself for it.
- **Back** is unchanged: with the keyboard up (or a card field focused) it only closes the
  keyboard and leaves the field; with it closed, Back closes the card as before.

Tests: `OverlayKeyboardTest` (hidden while the card first shows; a field taking focus restores
the mode and opens the keyboard; a detour restores it and returning hides it again; closing
restores the writer's own mode; the window's fitted insets), `ReplacementRecoveryTest` (through
the service: hidden while the card and its recovery show, restored after). What only a handset
shows: that Android closes the other app's keyboard for the hidden mode, and where the window,
the keyboard and the navigation buttons end up on screen.

## Verification and scope

The diagnostic releases passed unit tests and release builds. Regression checks
cover private, ambiguous, hidden, disabled, other-app and other-window nodes,
unfocused editors, scan limits, and a focused subtree within a large conversation.
Focus-resolution regressions also cover missing service-wide focus, window-local
focus in a large conversation, and private or foreign-window results. These cover
the lookup gap. Retry regressions cover a container-to-editor transition, a persistent lookup limit, cancellation on a new tap or context change, service destruction, and private or empty fields. The owner could not reproduce the chat-switch failure on build 152; other app versions and conversations still require handset checks.
Current changes must pass `testDebugUnitTest`, `lintRelease`, and `assembleRelease`,
as the [build workflow](../.github/workflows/build.yml) requires. Unit tests cover
the app's rules; handset checks remain necessary to establish behavior in another app.

The owner confirmed the ChatGPT test after being asked to verify replacement, clipboard preservation, a longer conversation and WhatsApp/Telegram. Exact Android and app versions were not captured. Retain bounded failure handling for attempts that exceed the lookup limit.

No background monitoring, new permissions, retrieval flags, screenshots, OCR, simulated typing, automatic clipboard access, field chooser, diagnostic screen, stored logs, notifications or general compatibility framework. Further accessibility features need a separate concrete use case.

## Code and regression tests

- [LinguizeAccessibilityService.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/LinguizeAccessibilityService.kt) owns the shortcut, popup lifecycle, and replacement.
- [FocusedField.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/FocusedField.kt) and [PrivateField.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/PrivateField.kt) own bounded lookup and private-field heuristics.
- [OverlayWindow.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/OverlayWindow.kt) and [UnlockedScreen.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/UnlockedScreen.kt) own display lifecycle and lock-screen visibility; [CardKeyboard.kt](../app/src/main/java/com/evanaronson/linguize/accessibility/CardKeyboard.kt) owns the keyboard's show mode while a card shows.
- [Accessibility tests](../app/src/test/java/com/evanaronson/linguize/accessibility/) preserve the lookup and lifecycle regressions.


## Smart shortcut and Understand

On a deliberate shortcut tap while unlocked, prefer a nonempty eligible editor.
Private fields retain the existing blocked feedback and never trigger clipboard fallback.
Hint-only fields do not start checks or history sessions: reject the platform hint
flag, or text matching the field's hint without a positive cursor/selection offset.
Selection actions alone describe capabilities and do not prove there is input.
WhatsApp and WhatsApp Business have an additional composer-only fallback for the
reported English placeholder "Message", including missing hint metadata and
misleading cursor offsets. It applies to the entry resource id (or omitted ids),
not search fields or other apps. Automatic routing conservatively treats a literal
one-word "Message" in that composer as a placeholder too: accessibility cannot
reliably distinguish those identical representations. Explicit text-selection
checks remain available. Other drafts still take priority. If there is no usable writing, open
Understand and capture plain clipboard text only after the actual overlay window
gains focus. No clipboard listener, background polling, URI coercion, or chat-bubble
scraping is used. A bounded focus failure shows unavailable guidance; missing or
non-text clipboard content explains how to supply input. Clipboard access denial
can also return no text on Android, so the message says unavailable rather than
claiming the clipboard is empty.

Check offers an explicit Understand copied text action because WhatsApp may retain
editor focus after a message is copied. Switching discards an untouched in-memory
Check and cancels its request. If the writer
already accepted a change (even if undone), copied a result, or clarified an
assumption, the same Check remains available through the standard back arrow, including its
accepted changes and Undo stack. Closing while Understand is showing puts its accepted
changes back, exactly as closing the Check does; with none accepted nothing is written or
saved to History. No return
action appears when there was no reviewed Check. A request already sent to the
provider cannot be retracted.

Understand uses a separate prompt, structured result, controller and UI content.
It has no history or write-back dependency. Translation appears first, followed by
the original copied text. Optional notes are separate structured quote/explanation
pairs, rendered below the source; every quote must occur in the original text.
No notes heading appears when none are needed. Retries use the captured source.
Configuration failures offer Open settings through the existing app-return gateway.
Returning retries a failed request or refreshes a successful/in-flight request when
its provider, model, or explanation language changed. Late answers from a replaced
request cannot replace the current result. Returning to a retained Check similarly
checks whether its settings changed and preserves accepted work on recheck.
It shares the existing popup frame, positioning, scrim, loading/errors and Meaning
text treatment. It has no Accept, Replace, correction highlights or persistent history.
The popup header contains no noninteractive Understand label.

The debug-only ClipboardProbeService and scripts/verify_clipboard_overlay.sh
verify the real platform boundary: another app seeds the clipboard, Settings owns
focus, and the actual accessibility overlay must gain focus before its text reader
can capture that source. These fixtures are absent from release builds.

## Replying to (Pick their message)

A separate, concrete use case ([Replying to](lab/reply-context.md#from-other-apps)): when a
check from the accessibility button comes back unclear, **Pick their message** reads the
conversation behind the card so the writer can choose the message they are answering.
It reads only on that tap, from the checked field's own window (the field's ancestors,
no window list and no new retrieval flags): visible, non-editable nodes with text whose
bounds end above the field's top, in screen order, skipping buttons, every editable or
private-looking field, and text with no letters (times, counts). At most 500 nodes or
150 ms; the card shows the last four and keeps nothing after it closes. A field that
went away, or a window Android no longer lets the service read, gives no messages, and
the card says to copy the message and tap Paste. The selection menu, share and copied-text
cards are activities that cover the app, which the service can't read behind without
retrieval flags, so they offer Paste only. Code: `ConversationOnScreen.kt`;
tests: `ConversationOnScreenTest`.
