# Linguize: everything you can see, and where it lives

This is the app's full information hierarchy: every screen, every part of it, every text, button, menu, message and state, in the order it shows. It says what is there now, not what should change.

It covers 54 screens and places, 221 parts and 1531 things on them, as the code stood on 23 December 2026 (commit 4958bf2).

## How to read it

- **Numbers** are addresses. `6.3` is a screen, `6.3.2` a part of it, `6.3.2.1` a thing in that part, and longer numbers are things inside things.
- **(kind)** after a name says what it is: text, button, row, menu, field, chart, message and so on.
- **"Words in quotes"** are the app's own, letter for letter. `{curly brackets}` stand for something filled in, such as a name or a number.
- *Words in italics after a dot* say when it shows. Without them it always shows.
- **→** says where a tap leads.
- **Names without quotes** are only this document's names for things.
- A thing used in several places is described once and linked from the others.
- **Taps** count from the list of conversations, the first tab, to the screen.
- "Linguize" chosen as the language means every language at once (Auto-detect).
- All of it was checked against the app's code, its test pictures and the prototypes, not by hand on a phone.

## The whole app at a glance

The app has four tabs, [4.1 Conversations](#41-conversations) (Chat), [5.1 Notes list](#51-notes-list), [6.1 Progress overview](#61-progress-overview) and [7.1 History list](#71-history-list). Everything else inside the app opens above one of them. Outside the app there is a card that pops up over other apps.

### At a glance: 1 Outside the app

| Place | What it is | What is on it |
|---|---|---|
| [1.1 App icon](#11-app-icon) | Linguize on the phone's home screen and in its list of apps. | Icon, Opens to, Long-press menu |
| [1.2 Selection menu](#12-selection-menu) | Linguize in Android's menu over text you select in any app. | Entries |
| [1.3 Share sheet](#13-share-sheet) | Linguize among the apps in Android's share sheet. | Entry |
| [1.4 Quick Settings tile](#14-quick-settings-tile) | A tile in the panel you pull down from the top of the phone, for text you copied. | Tile |
| [1.5 Accessibility button](#15-accessibility-button) | Android's own button, for apps whose selection menu doesn't show Linguize. | What a tap opens |
| [1.6 Android's settings](#16-androids-settings) | What Android shows about Linguize in the phone's own settings. | Accessibility, App info |

### At a glance: 2 Check card

| Place | What it is | What is on it |
|---|---|---|
| [2.1 Popup](#21-popup) | The card that floats over another app, holding a check or an explanation. | Around the card, Above the card, Card, Closing it, By where it opened, Language menu, App voice menu, Accepted text |
| [2.2 A check](#22-a-check) | The card with what Linguize found in your text: rewordings, fixes, and the buttons to accept them. | Verdict, Rewordings, Fixes, Marks in the text, An open change, Accepted changes, Foot of the card, How the card behaves, Where the card differs, Changes as a record |
| [2.3 Type to accept](#23-type-to-accept) | A way to accept a change by typing it, in place of the Accept button. | Field, While you type |
| [2.4 Meaning](#24-meaning) | How Linguize read your text, what it assumed, and how the text is likely to come across. | Closed row, Open section, Clarify choices, How it lands, Unclear meaning, Replying to, In a saved check |
| [2.5 Teach me](#25-teach-me) | A one-minute lesson on one change, written in your own language, with a short quiz. | Row, Lesson |
| [2.6 Check failures](#26-check-failures) | Why a check gave no result, and what to do about it. | Message, Reasons, More exact lines |
| [2.7 Understand a message](#27-understand-a-message) | A translation of someone else's message, with notes on what's hard to get; nothing to correct, and never saved in History. | Header, Explanation |
| [2.8 Copied or shared text](#28-copied-or-shared-text) | Asks whether text that came without a selection is your own writing or a message you got. | Copied text, Shared text, On closing |

### At a glance: 3 Around every page

| Place | What it is | What is on it |
|---|---|---|
| [3.1 Top bar](#31-top-bar) | The strip at the top of the app's pages: the app or the page's name, the way back, and what you can reach from anywhere. | On the four tabs, On every other page, Page titles, Phone's Back |
| [3.2 Language selector](#32-language-selector) | The app's one choice of language: Chat, Notes, Progress and History all follow it. Checks from other apps don't. | Closed, Menu, Names, Icons |
| [3.3 Bottom bar](#33-bottom-bar) | The app's four main places. | Tabs |
| [3.4 Passing messages](#34-passing-messages) | Short messages that come and go by themselves. | Toast, Snackbar, From several places, From one place |

### At a glance: 4 Chat

| Screen | What it is | Taps | What is on it |
|---|---|---|---|
| [4.1 Conversations](#41-conversations) | The Chat tab: your conversations with a practice partner, to open one or start another. | 0 | List, Conversation menu, Rename dialog, Delete dialog |
| [4.2 New conversation](#42-new-conversation) | A sheet to say who you want to practise with, and start. | 1 | Sheet |
| [4.3 A conversation](#43-a-conversation) | Chat with a partner who only talks, while Linguize checks what you write before it goes. | 1 | Title bar, Messages, Message menu, Edit dialog, Message box |
| [4.4 Sending a message](#44-sending-a-message) | The check every message goes through before it is sent, in place of the message box. | 3 | Review |
| [4.5 A message's corrections](#45-a-messages-corrections) | What was changed in a message you sent, in a card under its bubble. | 2 | Changes, Reason |

### At a glance: 5 Notes

| Screen | What it is | Taps | What is on it |
|---|---|---|---|
| [5.1 Notes list](#51-notes-list) | The Notes tab: your notes, to open, delete or start one. | 1 | List |
| [5.2 A note](#52-a-note) | One note: write or paste a message, check it, then copy or share it. | 2 | Title bar, Editor |

### At a glance: 6 Progress

| Screen | What it is | Taps | What is on it |
|---|---|---|---|
| [6.1 Progress overview](#61-progress-overview) | How your writing is going, all counted from what you have already written, with a way into each page of detail. | 1 | This week, Language cards, Saved by you |
| [6.2 Time spent](#62-time-spent) | How long you spend writing and reviewing messages, and whether you're getting faster. | 2 | Language and History, This week, All time, Averages, By language, Last 8 weeks, Speed over time, How it's counted |
| [6.3 Words](#63-words) | Every word of a frequency deck and every word you've typed, in one language and one list. | 2 | Language and summary, Words over time, Word list, Your decks, How words are counted, About these lists, Deck menu, Show menu, Sort menu, Count by menu, Parts of speech, Import dialog, Delete dialog |
| [6.4 A word](#64-a-word) | One word: where it stands in the deck, how often you used it right and wrong, and your sentences with it. | 3 | Counts, Where you used it |
| [6.5 Your conjugations](#65-your-conjugations) | Which tenses and persons you use in one language, Spanish or Catalan. | 2 | Conjugations summary, Forms used each month, Tenses and persons, Verbs shown, Flagged as wrong, How verb forms are counted |
| [6.6 One verb form](#66-one-verb-form) | One tense and person, with the verbs and sentences you used it in. | 3 | This form, Verbs in this form, Your sentences |
| [6.7 Verbs you use](#67-verbs-you-use) | Every verb you've used, or every verb in one form, with a search. | 3 | Verb list, Sort menu |
| [6.8 Your patterns](#68-your-patterns) | Fixes that keep coming back in one language, in groups, with an explanation if you ask for one. | 2 | Patterns summary, Recurring, Explain my patterns, Not grouped, How patterns are counted |
| [6.9 One pattern](#69-one-pattern) | One kind of fix, with its count over time and every example. | 3 | Pattern summary, Most common, Examples, Fixes not grouped, Kinds of fix |
| [6.10 Translations](#610-translations) | How often you needed the translation of a reply in the chat, in one language. | 2 | Language shown, Summary, Last 8 weeks, How it's counted |
| [6.11 Phrasebook](#611-phrasebook) | Phrases you kept, by language: ones you starred on a change in [2.2 A check](#22-a-check), [4.5 A message's corrections](#45-a-messages-corrections) or [7.2 A saved check](#72-a-saved-check), and ones you typed here. | 2 | Search and count, Add a phrase, Phrase list, Export, Export sheet, After adding, copying or deleting |

### At a glance: 7 History

| Screen | What it is | Taps | What is on it |
|---|---|---|---|
| [7.1 History list](#71-history-list) | Every message and check you kept, one row each, newest first. | 1 | Top and bottom, History off card, Source filter, Messages by day, End of the list, Export and Delete all, Export share sheet, Delete all dialog, After deleting one check |
| [7.2 A saved check](#72-a-saved-check) | A read-only record of one check: what you wrote, what went back, and what was suggested. | 2 | Top, Details card, Before and After, Suggestions, Saved change explanation, Saved meaning, Delete, Delete this check dialog |

### At a glance: 8 Settings

| Screen | What it is | Taps | What is on it |
|---|---|---|---|
| [8.1 Settings page](#81-settings-page) | Every setting, in groups; each row shows its current value under its name. | 1 | Top, Model group, Checking group, Writing preferences group, About you group, In other apps group, App group, History group, About group |
| [8.2 Service](#82-service) | Whose AI does the checking. | 2 | Choices |
| [8.3 Model](#83-model) | Which of the service's models does the checking. | 2 | Choices, Under the choices |
| [8.4 What to suggest](#84-what-to-suggest) | Whether checks suggest fixes, rewordings or both. | 2 | Choices |
| [8.5 Languages](#85-languages) | Choose the languages you write in, and their order. | 2 | Search, Your languages, Suggested, Every language, Search results, Messages |
| [8.6 Writing in](#86-writing-in) | Which of your languages the Register and Punctuation settings are for. | 2 | Choices |
| [8.7 Register](#87-register) | How formal suggestions should be, in the language chosen in Writing in. | 2 | Choices |
| [8.8 Punctuation](#88-punctuation) | How strictly missing punctuation is flagged, in the language chosen in Writing in. | 2 | Choices |
| [8.9 Per-app voice](#89-per-app-voice) | The apps you write in, and which have settings of their own. | 2 | Apps, Reset all dialog |
| [8.10 One app's voice](#810-one-apps-voice) | What checks from one app use instead of your settings. | 3 | Language, Register choices, What to suggest choices, Reset |
| [8.11 What Linguize knows](#811-what-linguize-knows) | Short notes about you that chats use; you can read, change and delete them. | 2 | Switch, Notes about you, Note editor, Forget everything dialog, Messages |
| [8.12 Show in selection menu](#812-show-in-selection-menu) | Which Linguize entries Android's menu for selected text shows. | 2 | Choices |
| [8.13 Accessibility button setup](#813-accessibility-button-setup) | How to turn on the button for apps whose selection menu doesn't show Linguize. | 2 | Explanation, Steps |
| [8.14 Position](#814-position) | Where on the screen the check card pops up over another app. | 2 | Choices |
| [8.15 Start on](#815-start-on) | Which tab the app opens on. | 2 | Choices |
| [8.16 Open-source notices](#816-open-source-notices) | Credits and licences for the data in the app. | 2 | Notices |

## 1 Outside the app

### 1.1 App icon

Linguize on the phone's home screen and in its list of apps.

#### 1.1.1 Icon

- `1.1.1.1` **Icon** (icon): the end of the wordmark, ·ize, in black on off-white, with a red line under it; in dark mode off-white on black with a lighter red line; one colour when the phone uses themed icons
- `1.1.1.2` **Name** (text) "Linguize"

#### 1.1.2 Opens to

- `1.1.2.1` **First page** (link): the tab chosen in [8.15 Start on](#815-start-on); an app still open in the background comes back where you left it
  - `1.1.2.1.1` **Chat** (link): your latest conversation in the current language → [4.3 A conversation](#43-a-conversation) · *Start on is Chat, as at first; the conversation was active in the last 6 hours, or you haven't written in it yet*
  - `1.1.2.1.2` **Chat list** (link) → [4.1 Conversations](#41-conversations) · *Start on is Chat, and there is no such conversation*
  - `1.1.2.1.3` **Notes** (link): the note you had open last, else your newest, else a new one with a sample text → [5.2 A note](#52-a-note) · *Start on is Notes*
  - `1.1.2.1.4` **Progress** (link) → [6.1 Progress overview](#61-progress-overview) · *Start on is Progress*
  - `1.1.2.1.5` **History** (link) → [7.1 History list](#71-history-list) · *Start on is History*

#### 1.1.3 Long-press menu

Android's menu when you hold the icon; it adds its own items. Linguize's three show once the app has been opened. Android picks the short or the long wording by the room it has.
- `1.1.3.1` **Check copied** (menu item) "Check copied" or "Check copied text": a clipboard icon; checks the copied text at once, without asking what to do with it → [2.2 A check](#22-a-check)
- `1.1.3.2` **Understand** (menu item) "Understand" or "Understand copied text": a speech bubble icon; explains the copied text at once → [2.7 Understand a message](#27-understand-a-message)
- `1.1.3.3` **Notes shortcut** (menu item) "Notes" or "Write a note": a pencil icon; the note you had open last, as in [1.1.2 Opens to](#112-opens-to) → [5.2 A note](#52-a-note)

#### 1.1.4 Empty, loading and failed

- `1.1.4.1` **Nothing to read** (card): as in [2.8.4 Empty, loading and failed](#284-empty-loading-and-failed) · *Check copied or Understand, with no copied text*

### 1.2 Selection menu

Linguize in Android's menu over text you select in any app.
Opens from: selecting text; Android may keep the entries behind its own ⋮. Apps that draw a menu of their own may not show them; for those there is the [1.5 Accessibility button](#15-accessibility-button).

#### 1.2.1 Entries

- `1.2.1.1` **Linguize entry** (menu item) "Linguize": detects the language, or uses the one in the app's rule in [8.9 Per-app voice](#89-per-app-voice) → [2.1 Popup](#21-popup) · *on at first*
- `1.2.1.2` **Catalanize entry** (menu item) "Catalanize": checks as Catalan → [2.1 Popup](#21-popup) · *off at first; turned on in [8.12 Show in selection menu](#812-show-in-selection-menu)*
- `1.2.1.3` **Castilianize entry** (menu item) "Castilianize": checks as Spanish → [2.1 Popup](#21-popup) · *off at first; turned on in [8.12 Show in selection menu](#812-show-in-selection-menu)*

#### 1.2.2 Empty, loading and failed

- `1.2.2.1` **Only spaces selected** (gesture): nothing opens

### 1.3 Share sheet

Linguize among the apps in Android's share sheet.
Opens from: Share in another app · *only when it shares text; not images or files*.

#### 1.3.1 Entry

- `1.3.1.1` **Linguize in the sheet** (icon) "Linguize": the app icon and its name → [2.8.2 Shared text](#282-shared-text)

#### 1.3.2 Empty, loading and failed

- `1.3.2.1` **No text** (passing message) "No text to check": a short toast; nothing opens · *what was shared has no words in it*

### 1.4 Quick Settings tile

A tile in the panel you pull down from the top of the phone, for text you copied.
Opens from: Android's Quick Settings, once you add the tile there.

#### 1.4.1 Tile

- `1.4.1.1` **Tile** (button): a button, not a switch, so it always shows in the off colour; a locked phone asks to be unlocked first → [2.8.1 Copied text](#281-copied-text)
  - `1.4.1.1.1` **Tile icon** (icon): a clipboard
  - `1.4.1.1.2` **Tile name** (text) "Linguize"
  - `1.4.1.1.3` **Tile second line** (text) "Copied text"

### 1.5 Accessibility button

Android's own button, for apps whose selection menu doesn't show Linguize.
Opens from: any app, once turned on as in [8.13 Accessibility button setup](#813-accessibility-button-setup). Android draws it: a floating button, or one in the navigation bar.

#### 1.5.1 What a tap opens

- `1.5.1.1` **Your text** (link): checks what you selected in the field you're typing in, or all of it → [2.1 Popup](#21-popup) · *the field has text of yours*
- `1.5.1.2` **Copied text to explain** (link) → [2.7 Understand a message](#27-understand-a-message) · *the field is empty or shows only its hint, or no typing field is active*
- `1.5.1.3` **Waiting popup** (link): brings back a popup left behind when you opened the app from it → [2.1 Popup](#21-popup) · *under 15 minutes ago; a check, if you aren't in another field; an explanation, if you're in no field; the [2.1.8 Accepted text](#218-accepted-text), from any field*
- `1.5.1.4` **Nothing** (gesture): the tap does nothing · *a popup is already on screen, the phone is locked or its screen is off*

#### 1.5.2 Empty, loading and failed

All are long toasts; how they look: [3.4.1 Toast](#341-toast).
- `1.5.2.1` **Private field** (passing message) "This field looks private, so Linguize didn't read it.": nothing opens · *a password, code, PIN, card number, phone number, email address, number or date field*
- `1.5.2.2` **Can't open** (passing message) "Couldn't open the check. Tap your writing field and try again."
- `1.5.2.3` **Can't put back** (passing message) "Couldn't put the text back. Copy your accepted text from the popup.": with [2.1.8 Accepted text](#218-accepted-text) · *the popup closed with accepted changes and the app refused them*
- `1.5.2.4` **Field changed** (passing message) "The field changed or is gone. Copy your accepted text from the popup.": with [2.1.8 Accepted text](#218-accepted-text) · *the popup closed with accepted changes, but the field's text is no longer what was checked*
- `1.5.2.5` **Can't show accepted text** (passing message) "Couldn't show the accepted text. Try the check again." · *that popup can't open either*
- `1.5.2.6` **Can't start** (passing message) "Couldn't start the shortcut. Turn Linguize off and on in Accessibility." · *Android turned Linguize on, but wouldn't give it the button*

### 1.6 Android's settings

What Android shows about Linguize in the phone's own settings.
Opens from: [8.13 Accessibility button setup](#813-accessibility-button-setup), or the phone's Settings.

#### 1.6.1 Accessibility

- `1.6.1.1` **Linguize in Accessibility** (row) "Linguize": Android's own page, with its switch and shortcut
  - `1.6.1.1.1` **Description** (text) "Adds a Linguize button for apps like Telegram where Linguize isn't in the selection menu. When you tap the button, Linguize reads the text field you're typing in, at that moment only, and sends the text to the service you set up (Gemini or OpenAI) to check it. Nothing goes back into the field unless you accept it. When a check can't tell what your text means and you tap Pick their message, Linguize reads the messages on screen, at that moment only, so you can choose the one you're replying to. The message you choose is sent only when you tap Check again. If there is no usable typing field, it reads copied text to explain its meaning. You can also choose Understand copied text from a check. Understanding is never saved in correction History. If History is on, a check is saved on this phone after changes are successfully applied. Linguize skips fields that look like passwords, codes, numbers or email addresses."

#### 1.6.2 App info

- `1.6.2.1` **Linguize in App info** (row) "Linguize": the app icon and its name; everything else there is Android's

## 2 Check card

### 2.1 Popup

The card that floats over another app, holding a check or an explanation.
Opens from: [1.2 Selection menu](#12-selection-menu), [1.3 Share sheet](#13-share-sheet), [1.4 Quick Settings tile](#14-quick-settings-tile), [1.1.3 Long-press menu](#113-long-press-menu), [1.5 Accessibility button](#15-accessibility-button). It opens without the keyboard.

#### 2.1.1 Around the card

The popup sits at the bottom of the screen at first, or in the middle or at the top, as chosen in [8.14 Position](#814-position); from the [1.3 Share sheet](#13-share-sheet) it is always at the bottom.
- `2.1.1.1` **Dimmed background** (gesture "Close card"): the app you were in, darkened; a tap on it closes the popup, as in [2.1.4 Closing it](#214-closing-it)

#### 2.1.2 Above the card

A row of buttons, left to right.
- `2.1.2.1` **Wordmark button** (button "Open Linguize") "lingu·ize": opens a new Linguize window on the first page of [1.1.2 Opens to](#112-opens-to), even if the app was left open on another page; the popup waits and comes back when you leave the app
- `2.1.2.2` **Language button** (button): the icon and name of the language the text is checked as, then ▾ → [2.1.6 Language menu](#216-language-menu) · *only while the card is a check*
- `2.1.2.3` **App voice button** (button): what is different for this app, then ▾; cut short when there's no room → [2.1.7 App voice menu](#217-app-voice-menu) · *only while the card is a check, from [1.2 Selection menu](#12-selection-menu) or [1.5 Accessibility button](#15-accessibility-button), and the app you were in has a rule in [8.9 Per-app voice](#89-per-app-voice)*
  - `2.1.2.3.1` **From the rule** (text) "{what's set}, {app} rule": the rule's register; without one, what it suggests; without either, its language. The app is its name, or its technical name if the phone doesn't give one
  - `2.1.2.3.2` **From this check** (text) "{what's set}, this check": the register you chose in the menu; without one, what to suggest · *you chose something other than the rule*

#### 2.1.3 Card

Rounded, with a shadow; one of these at a time.
- `2.1.3.1` **Check** (card): your text and its corrections → [2.2 A check](#22-a-check), [2.3 Type to accept](#23-type-to-accept), [2.4 Meaning](#24-meaning), [2.5 Teach me](#25-teach-me)
- `2.1.3.2` **Explanation** (card) → [2.7 Understand a message](#27-understand-a-message)
- `2.1.3.3` **Choice** (card): what to do with the text → [2.8 Copied or shared text](#28-copied-or-shared-text)
- `2.1.3.4` **Accepted text card** (card) → [2.1.8 Accepted text](#218-accepted-text)
- `2.1.3.5` **Scrolling** (gesture): the card is at most 80% of the space on screen and scrolls inside, its bottom edge faded while there's more; while you type a change in [2.3 Type to accept](#23-type-to-accept) it can take all the space above the keyboard

#### 2.1.4 Closing it

- `2.1.4.1` **Tap outside** (gesture): closes the popup; accepted changes go where the text came from, as in [2.1.5 By where it opened](#215-by-where-it-opened) · *while the check is showing; closed from an explanation opened out of a check, that check's accepted changes go nowhere*
- `2.1.4.2` **Phone's Back** (gesture): one step at a time: closes the keyboard, then an open menu, then goes back from an explanation to its check, or from shared text to the choice; when there's none of these it closes the popup, as a tap outside does

#### 2.1.5 By where it opened

- `2.1.5.1` **From selection menu** (card): accepted changes replace the text you selected
  - `2.1.5.1.1` **Text you can only read** (card): the check has nothing to accept or put back, only to copy · *the app doesn't let you change the selected text*
  - `2.1.5.1.2` **No settings button** (card): a check that fails for want of a key or model says so, without the button to settings that [2.6 Check failures](#26-check-failures) has
- `2.1.5.2` **From share sheet** (card): nothing can go back to the app, so the check has nothing to accept, only to copy
- `2.1.5.3` **From tile or icon** (card): accepted changes replace the copied text, with [2.8.3 On closing](#283-on-closing); the check ends with the row that leads to [2.7 Understand a message](#27-understand-a-message)
- `2.1.5.4` **From accessibility button** (card): accepted changes go into the field; the check ends with the row that leads to [2.7 Understand a message](#27-understand-a-message); an unclear check can also pick the message you're answering from the screen

#### 2.1.6 Language menu

Opens over the card. Choosing another language checks the text again and drops the changes you accepted.
- `2.1.6.1` **Auto-detect** (choice) "Auto-detect": Linguize's icon, an A in a circle · *chosen at first, unless [1.2 Selection menu](#12-selection-menu) named a language or the app's rule in [8.9 Per-app voice](#89-per-app-voice) sets one*
  - `2.1.6.1.1` **What it does** (text) "Detects the language"
- `2.1.6.2` **Your languages** (choice): one row each, in the order of [8.5 Languages](#85-languages), then the chosen one if it isn't among them; icons and names as in [3.2.4 Icons](#324-icons) and [3.2.3 Names](#323-names)
  - `2.1.6.2.1` **Catalanize choice** (text) "Catalanize", and under it "Catalan"
  - `2.1.6.2.2` **Castilianize choice** (text) "Castilianize", and under it "Spanish"
  - `2.1.6.2.3` **Any other language** (text): its Linguize name, and its English name under it
- `2.1.6.3` **Chosen language** (icon): a tick at the right of its row

#### 2.1.7 App voice menu

Opens over the card. A tick marks what the check uses: your choice for this check, or the rule's. Nothing is ticked in a group that neither sets. Another choice closes the menu and checks again; it holds for this check only.
- `2.1.7.1` **Register group** (heading) "Register"
  - `2.1.7.1.1` **Casual** (choice) "Casual"
  - `2.1.7.1.2` **Everyday** (choice) "Everyday"
  - `2.1.7.1.3` **Formal** (choice) "Formal"
- `2.1.7.2` **Suggestions group** (heading) "What to suggest"
  - `2.1.7.2.1` **Both** (choice) "Fixes and rewordings"
  - `2.1.7.2.2` **Fixes** (choice) "Fixes only"
  - `2.1.7.2.3` **Rewordings** (choice) "Rewordings only"
- `2.1.7.3` **Save as rule** (menu item) "Save as {app} rule": keeps the choices for that app, in [8.10 One app's voice](#810-one-apps-voice), and closes the menu · *you chose something other than the rule*

#### 2.1.8 Accepted text

A popup of its own, with only the wordmark above it, after the popup from [1.5 Accessibility button](#15-accessibility-button) couldn't put your changes into the field.
- `2.1.8.1` **What to do** (text) "Copy your accepted text, then paste it into the app."
- `2.1.8.2` **Your text** (text): the text with the changes you accepted
- `2.1.8.3` **Copy accepted text** (button) "Copy accepted text": copies it; the card stays
- `2.1.8.4` **Dismiss** (button) "Dismiss": closes it

#### 2.1.9 Empty, loading and failed

A check's own failures: [2.6 Check failures](#26-check-failures). An explanation's: [2.7.3 Empty, loading and failed](#273-empty-loading-and-failed).
- `2.1.9.1` **Too many checks** (message) "This check wasn't started.": under the title and advice for too many checks in [2.6 Check failures](#26-check-failures); no Retry · *from [1.2 Selection menu](#12-selection-menu), after 6 checks from one app or 12 in all within a minute*
- `2.1.9.2` **Can't open the app** (passing message) "Couldn't open Linguize. Try again.": a short toast · *the wordmark or the button to settings, in a popup from [1.4 Quick Settings tile](#14-quick-settings-tile), [1.1 App icon](#11-app-icon) or [1.5 Accessibility button](#15-accessibility-button)*

### 2.2 A check

The card with what Linguize found in your text: rewordings, fixes, and the buttons to accept them.
Opens from: [2.1 Popup](#21-popup) and [2.8 Copied or shared text](#28-copied-or-shared-text) by itself; [5.2 A note](#52-a-note) "Check"; [4.4 Sending a message](#44-sending-a-message) when you send; as a record, without its buttons, in [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections); Back from [2.7 Understand a message](#27-understand-a-message).

#### 2.2.1 Verdict

- `2.2.1.1` **All clear** (message) · *nothing found and nothing left out; it is then the whole card above its foot*
  - `2.2.1.1.1` **Check mark** (icon)
  - `2.2.1.1.2` **Title** (heading) "Looks good"
  - `2.2.1.1.3` **What was looked for** (text): one of three lines, by [8.4 What to suggest](#84-what-to-suggest)
    - `2.2.1.1.3.1` **Both kinds** (text) "Nothing to fix, sounds natural" · *fixes and rewordings asked for*
    - `2.2.1.1.3.2` **Fixes only** (text) "Nothing to fix" · *only fixes asked for*
    - `2.2.1.1.3.3` **Rewordings only** (text) "Sounds natural" · *only rewordings asked for*
  - `2.2.1.1.4` **Leave as written** (button): the same button as [2.2.6.3 Save or Close](#226-accepted-changes) · *not in a note or a chat, nor where the text came from an app that doesn't let it be changed*
- `2.2.1.2` **Suggestions left out** (message): on top of the card, with a line under it when more follows · *Linguize had to hold back part of the answer, even after asking the service a second time*
  - `2.2.1.2.1` **Title** (heading): one of three
    - `2.2.1.2.1.1` **Both kinds** (heading) "Some suggestions are unavailable" · *fixes and rewordings held back*
    - `2.2.1.2.1.2` **Fixes** (heading) "Some fixes are unavailable" · *only fixes held back*
    - `2.2.1.2.1.3` **Rewordings** (heading) "Some rewordings are unavailable" · *only rewordings held back*
  - `2.2.1.2.2` **Detail** (text) "Linguize couldn't prepare all the suggestions. Check again for a new result."
  - `2.2.1.2.3` **Check again** (button) "Check again": checks the same text again and keeps your clarifications and accepted changes

#### 2.2.2 Rewordings

- `2.2.2.1` **Rewordings section** (card): more natural ways to say it, above the fixes · *rewordings asked for in [8.4 What to suggest](#84-what-to-suggest)*
  - `2.2.2.1.1` **None found** (message) "Sounds natural": with a check mark, in place of the section · *no rewordings, and neither rewordings nor fixes were held back*
  - `2.2.2.1.2` **Count** (heading) "{n} rewordings": grey; every rewording of this check, accepted and skipped ones included · *at least one is not accepted yet*
  - `2.2.2.1.3` **Marked text** (text): your whole text with each rewording marked where it stands, as in [2.2.4 Marks in the text](#224-marks-in-the-text); fixes still on offer are already made in it, without marks, but fixes you skipped are not
  - `2.2.2.1.4` **Copy** (icon button "Copy with rewordings"): after the last word; copies the text with what you accepted and every rewording and fix left, skipped ones included; the card stays open
  - `2.2.2.1.5` **Open rewording** (card): under the text → [2.2.5 An open change](#225-an-open-change) · *one of the rewordings is open*
  - `2.2.2.1.6` **Accept all** (button) "Accept all": grey; accepts every rewording left, skipped ones included, as one step · *the text can be changed*
  - `2.2.2.1.7` **Section done** (message) "{n} rewordings accepted": one grey line with a check mark in place of the section · *all rewordings accepted, fixes still left*

#### 2.2.3 Fixes

- `2.2.3.1` **Fixes section** (card): mistakes, under the rewordings with a line between · *fixes asked for in [8.4 What to suggest](#84-what-to-suggest)*
  - `2.2.3.1.1` **None found** (message) "Nothing to fix": with a check mark, in place of the section · *no fixes, and none were held back*
  - `2.2.3.1.2` **Count** (heading) "{n} fixes": red; every fix of this check, accepted and skipped ones included, without those an accepted rewording already covers · *at least one is not accepted yet*
  - `2.2.3.1.3` **Marked text** (text): your whole text with each fix marked where it stands, as in [2.2.4 Marks in the text](#224-marks-in-the-text); what you accepted is already in it
  - `2.2.3.1.4` **Copy** (icon button "Copy with fixes"): after the last word; copies the text with what you accepted and every fix left, skipped ones included; the card stays open
  - `2.2.3.1.5` **Open fix** (card): under the text → [2.2.5 An open change](#225-an-open-change) · *one of the fixes is open*
  - `2.2.3.1.6` **Accept all** (button) "Accept all": grey; accepts every fix left, skipped ones included, as one step · *the text can be changed*
  - `2.2.3.1.7` **Section done** (message): one grey line with a check mark in place of the section · *all fixes accepted or covered, rewordings still left*
    - `2.2.3.1.7.1` **All accepted** (text) "{n} fixes accepted"
    - `2.2.3.1.7.2` **All covered** (text) "{n} fixes covered by rewordings": accepted rewordings already include them
    - `2.2.3.1.7.3` **Some of each** (text) "{fixes accepted}, {fixes covered}": the first half as "{n} fixes accepted", the second as "{n} covered by rewordings"

#### 2.2.4 Marks in the text

- `2.2.4.1` **Fix** (text): the old words in grey with a line through them, then the new words; a solid red underline under both
- `2.2.4.2` **Rewording** (text): the old words in grey with a line through them, then the new words; a thinner dotted grey underline under both
- `2.2.4.3` **Added words** (text): only the new words, underlined
- `2.2.4.4` **Removed words** (text): stay in the text, in grey with a line through them, underlined
- `2.2.4.5` **Line break** (icon): a ¶ where a line break is added; a ¶ with a line through it where one is removed
- `2.2.4.6` **Other spacing** (icon): a small caret between the words, underlined, where only spacing changes
- `2.2.4.7` **Open change** (text): a faint grey tint behind it
- `2.2.4.8` **Skipped change** (text): your own words again, without a mark; still opens when tapped
- `2.2.4.9` **Skipped addition** (icon): a quiet grey caret where words or spacing would have gone in, a quiet grey ¶ where a line break would have gone out
- `2.2.4.10` **Accepted change** (text): the new words as plain text, no mark
- `2.2.4.11` **Tap a change** (gesture): opens it, up to 24 dp beside it too; a tap on the open one, or elsewhere in the text, closes it
- `2.2.4.12` **Keyboard focus** (text): a tint and an underline on the change a hardware keyboard has reached

#### 2.2.5 An open change

- `2.2.5.1` **Change panel** (card): grey, with a red line at its start edge for fixes and rewordings alike; one is open at a time. The first change of the card opens by itself
  - `2.2.5.1.1` **The change** (text): one of three
    - `2.2.5.1.1.1` **Replaced** (text) "{old words} → {new words}": old words with a line through them, new words bold
    - `2.2.5.1.1.2` **Added** (text) "Add {words}": what is added
    - `2.2.5.1.1.3` **Removed** (text) "Remove {words}": what is removed
    - `2.2.5.1.1.4` **Unseen characters** (text): named in the three lines above as "line break", "space" (exactly one) or "spacing" (anything else)
  - `2.2.5.1.2` **What became of it** (text): → [7.2 A saved check](#72-a-saved-check) · *only in a saved check*
  - `2.2.5.1.3` **Words around it** (text): up to 2 lines · *a removal or a spacing change*
  - `2.2.5.1.4` **Reason** (text): why, from the service · *it gave one*
  - `2.2.5.1.5` **Star** (icon button "Save {phrase} in Phrasebook"): an outline until saved, filled once saved; a tap saves the new words in [6.11 Phrasebook](#611-phrasebook), another takes them out. A tap does nothing while the phrasebook loads or saves · *the new words hold a letter and are at most 300 characters; not in the check before sending a chat message*
  - `2.2.5.1.6` **Skip** (button) "Skip": leaves the text as you wrote it there and opens the next change · *the text can be changed*
  - `2.2.5.1.7` **Accept** (button) "Accept": grey, or only outlined while a reading below is being clarified; takes the change and opens the next. Accepting a rewording also takes away the fixes it covers · *the text can be changed; with the setting on, a field stands here for changes that have words to type* → [2.3 Type to accept](#23-type-to-accept)
  - `2.2.5.1.8` **Impact** (figure) "Impact": three small bars, how much the change matters: 1 filled for a score of 0 to 5, 2 for 6 to 8, 3 for 9 or 10 · *the service scored it*
  - `2.2.5.1.9` **Confidence** (figure) "Confidence": three small bars, how sure the service is, on the same steps · *the service scored it*
  - `2.2.5.1.10` **Teach me** (row) "Teach me": under a line → [2.5 Teach me](#25-teach-me) · *there is a reason, and more than spacing changes; in the marked text of [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections) also without a reason*
  - `2.2.5.1.11` **Assumed reading** (row) "Assumed you meant: {reading}": under a line, one row for each reading this change rests on, with a › at its end; opens the choices of [2.4.3 Clarify choices](#243-clarify-choices) in place · *the change rests on a reading you haven't answered, and no other reading shares its topic; plain text without the › in a record*
  - `2.2.5.1.12` **Your answer** (text) "You clarified: {answer}" · *the change rests on a reading you answered; not in a record*

#### 2.2.6 Accepted changes

- `2.2.6.1` **Final text** (text): the text with everything accepted, plain; it takes the place of both sections · *every change accepted or covered*
  - `2.2.6.1.1` **Copy** (icon button "Copy text"): copies it; the card stays open
- `2.2.6.2` **Accepted row** (row): the last row above the foot; under a line while changes are left, right under the final text once all are accepted · *at least one change accepted*
  - `2.2.6.2.1` **Count** (text) "{n} changes accepted"
  - `2.2.6.2.2` **Undo** (button) "Undo": takes back the last step, a whole Accept all at once, and opens the change it brought back
  - `2.2.6.2.3` **Put it back** (button): black, the card's main action; closes the card with the accepted changes in the text
    - `2.2.6.2.3.1` **In a chat** (button) "Send": sends the message with the accepted changes
    - `2.2.6.2.3.2` **Everywhere else** (button) "Replace": puts the text back in the app or the note it came from; for copied text, puts it on the clipboard
- `2.2.6.3` **Save or Close** (row): in the accepted row's place, at the right, under a line · *every change skipped, none accepted and none open; not in a note or a chat, nor for text that can't be changed*
  - `2.2.6.3.1` **Save** (button) "Save": black; leaves the text as you wrote it, keeps the check in [7.1 History list](#71-history-list) and closes the card · *History on*
  - `2.2.6.3.2` **Close** (button) "Close": black; leaves the text as you wrote it and closes the card · *History off*

#### 2.2.7 Foot of the card

- `2.2.7.1` **Meaning** (row) "Meaning": edge to edge under a line; opens in place → [2.4 Meaning](#24-meaning) · *Linguize could check the text; not while checking, after a failure, for another language or an unclear text*
- `2.2.7.2` **Understand copied text** (row) "Understand copied text": under a line, with a › at its end, in every state of the card → [2.7 Understand a message](#27-understand-a-message) · *only on the popup from the [1.5 Accessibility button](#15-accessibility-button) and on the card for copied text*
  - `2.2.7.2.1` **Subtitle** (text) "Translate and explain copied text"

#### 2.2.8 How the card behaves

- `2.2.8.1` **Moving on** (gesture): Accept or Skip opens the next change, rewordings first, then fixes, once around to any left behind; when none is left the card scrolls to its last row
- `2.2.8.2` **Copied** (passing message) "Copied": after any copy button · *Android 12 or older; newer versions show their own notice* → [3.4 Passing messages](#34-passing-messages)
- `2.2.8.3` **Star failed** (passing message) "Couldn't update Phrasebook. Try again." · *a tap on the star couldn't be saved* → [3.4 Passing messages](#34-passing-messages)
- `2.2.8.4` **Back from settings** (message): the card checks again by itself · *it had failed, or a setting it uses changed*
- `2.2.8.5` **Long card** (gesture): the card scrolls inside itself, with its bottom edge faded while there is more · *in a popup and in a chat; in a note the page scrolls instead*

#### 2.2.9 Where the card differs

- `2.2.9.1` **Popup from the menu** (card): everything above, but no Understand copied text, and no way to settings after a failure. When the app doesn't let its text be changed, also no Skip, Accept, Accept all, Undo, Replace, Save or Close; the copy buttons and Meaning stay → [2.1 Popup](#21-popup)
- `2.2.9.2` **Popup from the button** (card): everything above, with Understand copied text; the only place that can pick the message you reply to → [2.1 Popup](#21-popup)
- `2.2.9.3` **Copied text** (card): everything above, with Understand copied text; Replace goes to the clipboard → [2.8 Copied or shared text](#28-copied-or-shared-text)
- `2.2.9.4` **Shared text** (card): no Skip, Accept, Accept all, Undo or Replace; the copy buttons and Meaning stay; Save or Close only under an all clear; no Understand copied text → [2.8 Copied or shared text](#28-copied-or-shared-text)
- `2.2.9.5` **Note** (card): flat, without a shadow; no Understand copied text; Replace puts the text in the note; no Save or Close → [5.2 A note](#52-a-note)
- `2.2.9.6` **Chat** (card): Send in place of Replace; no star, no Understand copied text and no Save or Close; the button to send it as written stands under the card, outside it → [4.4 Sending a message](#44-sending-a-message)
- `2.2.9.7` **Saved check** (card): the marks and the change panel only, as in the record below, with what became of each change → [7.2 A saved check](#72-a-saved-check)
- `2.2.9.8` **Message corrections** (card): the marks and the change panel only, as in the record below, without impact, confidence and readings → [4.5 A message's corrections](#45-a-messages-corrections)

#### 2.2.10 Changes as a record

- `2.2.10.1` **Marked text** (text): fixes and rewordings together in one text, each with its own underline; no copy button, and no change open at first. A tap opens [2.2.5 An open change](#225-an-open-change) without Skip and Accept · *in [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections)*
- `2.2.10.2` **Two texts** (text): in place of the one text, fixes first, then rewordings · *a fix and a rewording touch the same words*
  - `2.2.10.2.1` **Fixes count** (heading) "{n} fixes": red
  - `2.2.10.2.2` **Rewordings count** (heading) "{n} rewordings": grey

#### 2.2.11 Empty, loading and failed

- `2.2.11.1` **Checking** (message) · *a check is running and nothing was accepted before*
  - `2.2.11.1.1` **Your text** (text): in grey, up to 8 lines
  - `2.2.11.1.2` **Moving bar** (icon "Checking")
- `2.2.11.2` **Checking again** (message) · *a check is running and changes were accepted before*
  - `2.2.11.2.1` **Moving bar** (icon "Checking")
  - `2.2.11.2.2` **Kept text** (text): the text with the accepted changes
  - `2.2.11.2.3` **Kept count** (text) "{n} changes accepted"
  - `2.2.11.2.4` **Undo** (button) "Undo"
- `2.2.11.3` **Another language** (message) · *you chose a language and the text isn't in it*
  - `2.2.11.3.1` **Title** (heading) "This isn't {language}"
  - `2.2.11.3.2` **What to do** (text): by where the card is
    - `2.2.11.3.2.1` **In a popup** (text) "It looks like {language}. Choose Auto-detect to check it in that language.", or "Choose Auto-detect to check it in any language." · *the second when the language isn't known*
    - `2.2.11.3.2.2` **In a note** (text) "It looks like {language}. Choose Linguize at the top to check it in that language.", or "Choose Linguize at the top to check it in any language." · *the second when the language isn't known*
    - `2.2.11.3.2.3` **In a chat** (text) "It looks like {language}. Write in this conversation's language, or start a new conversation.", or "Write in this conversation's language, or start a new conversation." · *the second when the language isn't known*
  - `2.2.11.3.3` **Kept changes** (row): the text with the accepted changes, their count, Undo, and Replace or Send · *changes were accepted before*
- `2.2.11.4` **Unclear text** (message): Linguize couldn't tell what it means → [2.4.5 Unclear meaning](#245-unclear-meaning)
- `2.2.11.5` **Failed check** (message) → [2.6 Check failures](#26-check-failures)

### 2.3 Type to accept

A way to accept a change by typing it, in place of the Accept button.
Opens from: [2.2.5 An open change](#225-an-open-change), once "Type to accept" is on in the [8.1 Settings page](#81-settings-page) (off at first); only where the text can be changed.

#### 2.3.1 Field

- `2.3.1.1` **Typing field** (field) "Type the change": in Accept's place, first in the row under the reason; empty for each change · *the change has words to type; removals and spacing changes keep the Accept button*
  - `2.3.1.1.1` **First look** (field): the keyboard stays closed until you tap the field or a change, type, or accept one; from then on each next field opens the keyboard by itself
  - `2.3.1.1.2` **Keyboard** (field): no autocorrect and no automatic capitals; in the check's language when one was chosen
- `2.3.1.2` **Star** (icon button "Save {phrase} in Phrasebook"): after the field, as in [2.2.5 An open change](#225-an-open-change)
- `2.3.1.3` **Skip** (button) "Skip": after the star, as in [2.2.5 An open change](#225-an-open-change)
- `2.3.1.4` **Accept all** (button) "Accept all": still under the text; needs no typing

#### 2.3.2 While you type

- `2.3.2.1` **Right so far** (field): no mark
- `2.3.2.2` **Not matching** (message) "Not quite": red, under a red-outlined field, from the first character that doesn't match until it does. Letters, accents, capitals and punctuation count; the kind of apostrophe and extra spaces don't
- `2.3.2.3` **Correct** (icon "Correct"): a check mark at the field's end, the words bold and the field's outline dark; the field takes no more typing, and 0.7 seconds later the change is accepted and the next one opens
- `2.3.2.4` **Change settling** (text): in the text above, the old words and the underline fade and the new words glow for a moment · *when correct*
- `2.3.2.5` **Vibration** (gesture): one light buzz · *when correct, with "Vibrate when correct" on in the [8.1 Settings page](#81-settings-page) (on at first), and the phone's touch feedback on*
- `2.3.2.6` **Sound** (gesture): one short sound · *when correct, with "Sound when correct" on in the [8.1 Settings page](#81-settings-page) (off at first), and the phone not on silent or vibrate*
- `2.3.2.7` **Shortened text** (text): only the lines of the open change with one line above and one below, edges faded · *the keyboard is open for the field and the text is longer than 4 lines*
- `2.3.2.8` **Lesson** (row): opening [2.5 Teach me](#25-teach-me) closes the keyboard; what you typed stays

### 2.4 Meaning

How Linguize read your text, what it assumed, and how the text is likely to come across.
Opens from: the foot of [2.2 A check](#22-a-check) "Meaning"; [7.2 A saved check](#72-a-saved-check) "Meaning". An unclear text shows its own version in the card.

#### 2.4.1 Closed row

- `2.4.1.1` **Title** (heading) "Meaning": with a chevron that turns when open. It stays open when the same text is checked again; another text starts closed
- `2.4.1.2` **Summary** (text): under the title · *only while closed*
  - `2.4.1.2.1` **Reading** (text): what your text says, up to 2 lines · *the service gave one*
  - `2.4.1.2.2` **How it lands** (text) "{how it lands} · {summary}": one line · *the service judged it*
  - `2.4.1.2.3` **Open assumptions** (text) "{n} assumptions": those you haven't answered · *at least one*
  - `2.4.1.2.4` **Nothing to sum up** (text) "How your message was read" · *none of the three above*

#### 2.4.2 Open section

- `2.4.2.1` **Full reading** (text): what your text says, on a grey block; can be selected · *the service gave one*
- `2.4.2.2` **Clarify** (row) "Clarify what you mean": with a › at its end; opens [2.4.3 Clarify choices](#243-clarify-choices) in place, with only the field · *you haven't clarified the whole text; not in a saved check*
- `2.4.2.3` **Your clarification** (row) "Your clarification": what you wrote under it, with a › at its end; opens the field again with your words in it · *you clarified the whole text; without the › in a saved check*
  - `2.4.2.3.1` **Remove** (button) "Remove clarification": red; checks again without it · *not in a saved check*
- `2.4.2.4` **Assumptions** (heading) "Assumptions" · *there are any, answered or not*
  - `2.4.2.4.1` **Explanation** (text) "The suggestions rely on this reading. If it isn't what you meant, clarify it and Linguize checks again."
  - `2.4.2.4.2` **Explanation, saved** (text) "The suggestions relied on this reading of your text." · *in a saved check, in place of the one above*
  - `2.4.2.4.3` **Answered assumption** (card): grey, before the open ones · *one for each you answered*
    - `2.4.2.4.3.1` **Topic** (text): what it is about
    - `2.4.2.4.3.2` **Your answer** (row) "Your clarification": your words under it, with a › at its end; opens the field again with them · *without the › in a saved check*
    - `2.4.2.4.3.3` **Remove** (button) "Remove clarification": red; checks again without it · *not in a saved check*
  - `2.4.2.4.4` **Open assumption** (row): grey, with a › at its end; opens [2.4.3 Clarify choices](#243-clarify-choices) inside it, under a line · *one for each unanswered; without the › in a saved check, or when two share a topic*
    - `2.4.2.4.4.1` **Topic** (text): what it is about
    - `2.4.2.4.4.2` **Reading** (text): what Linguize took it to mean
    - `2.4.2.4.4.3` **Words** (text): the words in your text it rests on, in quotation marks · *the service named them*

#### 2.4.3 Clarify choices

- `2.4.3.1` **Question** (text) "What did you mean?"
- `2.4.3.2` **Readings** (choice): the reading Linguize used, then its other readings; none chosen at first · *only for an assumption*
- `2.4.3.3` **Something else** (choice) "Something else": last; shows the field · *only for an assumption*
- `2.4.3.4` **Your words** (field) "Say it in your own words": grows to 4 lines · *after Something else; at once for the whole text or an earlier answer*
- `2.4.3.5` **Too long** (message) "Use {n} characters or fewer.": red, under the field; the limit is 3,000 · *over the limit*
- `2.4.3.6` **Send clarification** (button) "Clarify": off until there is an answer; checks the text again. Black, but grey under an open change, and on an unclear text that keeps accepted changes
- `2.4.3.7` **Cancel** (button) "Cancel": closes the choices, changes nothing

#### 2.4.4 How it lands

- `2.4.4.1` **Title** (heading) "How it lands" · *the service judged it; older saved checks have none*
- `2.4.4.2` **Line** (text) "{how it lands} · {summary}": the first half is one of three, the second the service's words
  - `2.4.4.2.1` **Good** (text) "Lands well"
  - `2.4.4.2.2` **Mixed** (text) "Could land differently"
  - `2.4.4.2.3` **Bad** (text) "Could land badly"
- `2.4.4.3` **Judged text** (text): your corrected text on a grey block, up to 4 parts of it tinted and heavier · *the service named the parts*
- `2.4.4.4` **Caption** (text) "Highlighted words shape it most." · *with the judged text*
- `2.4.4.5` **Warmth** (chart) "Warmth": five steps, filled from the left, from "Cold" to "Warm"
- `2.4.4.6` **Directness** (chart) "Directness": five steps, filled from the left, from "Indirect" to "Blunt"
- `2.4.4.7` **Formality** (chart) "Formality": five steps, filled from the left, from "Casual" to "Formal"
- `2.4.4.8` **Notes** (heading) "Good to know": up to 3 short notes under it · *there are any*
- `2.4.4.9` **Caveat** (text) "A likely reading. People and places vary."

#### 2.4.5 Unclear meaning

- `2.4.5.1` **Title** (heading) "Linguize couldn't tell what this means": this and the rows below are the whole card, in place of suggestions and the Meaning row · *the service couldn't tell what the text means*
- `2.4.5.2` **What to do** (text) "Try writing it as a full sentence, or clarify what you mean."
- `2.4.5.3` **Original text** (heading) "Original text": your text under it on a grey block
- `2.4.5.4` **Clarify** (row) "Clarify what you mean": opens the field of [2.4.3 Clarify choices](#243-clarify-choices) in place, under the title "Meaning" · *not clarified yet*
- `2.4.5.5` **Your clarification** (row) "Your clarification": your words under it; opens the field again with them, under the title "Meaning" · *already clarified*
  - `2.4.5.5.1` **Remove** (button) "Remove clarification": red; checks again without it
- `2.4.5.6` **Message you answer** (card): → [2.4.6 Replying to](#246-replying-to) · *not in a note or a chat*
- `2.4.5.7` **Kept changes** (row): the text with the accepted changes, their count "{n} changes accepted", "Undo", and "Replace" or "Send" · *changes were accepted before*

#### 2.4.6 Replying to

- `2.4.6.1` **Question** (heading) "What are you replying to?" · *no message added yet*
- `2.4.6.2` **Pick** (button) "Pick their message": reads the messages on screen above your text field, only when tapped · *only on the popup from the [1.5 Accessibility button](#15-accessibility-button)*
- `2.4.6.3` **Paste** (button) "Paste": takes the copied text as their message
- `2.4.6.4` **Nothing found** (message) "No messages found. Copy it, then tap Paste.": under the buttons · *Pick found none*
- `2.4.6.5` **Nothing copied** (message) "Copy their message first.": under the buttons · *Paste found no text*
- `2.4.6.6` **Picker** (heading) "Tap their message": in place of the question, with both buttons under the list · *Pick found some*
  - `2.4.6.6.1` **Message** (row): up to the last 4 on screen, oldest first, 3 lines each; a tap chooses it
- `2.4.6.7` **Chosen message** (heading) "Replying to": in place of the question and the buttons · *a message is chosen*
  - `2.4.6.7.1` **Their message** (text): in quotation marks on a grey block, up to 4 lines; of a long one only the last 3,000 characters are kept
  - `2.4.6.7.2` **Remove** (icon button "Remove"): a ×; back to the question
  - `2.4.6.7.3` **Check again** (button) "Check again": black; checks your text again as an answer to it

#### 2.4.7 In a saved check

- `2.4.7.1` **Read-only section** (row): the same row and parts, but nothing can be clarified, removed or checked again → [7.2 A saved check](#72-a-saved-check) · *there is a reading, a clarification, an assumption or how it lands*

### 2.5 Teach me

A one-minute lesson on one change, written in your own language, with a short quiz.
Opens from: [2.2.5 An open change](#225-an-open-change) "Teach me", also in [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections). It opens in place.

#### 2.5.1 Row

- `2.5.1.1` **Teach me** (row) "Teach me": with a chevron that turns when open; a tap opens or closes the lesson · *when, as in [2.2.5 An open change](#225-an-open-change)*

#### 2.5.2 Lesson

- `2.5.2.1` **Title** (heading) "Lesson": the rule under it
- `2.5.2.2` **Your version** (heading) "Your version": why what you wrote was wrong, or right but less natural, in that sentence
- `2.5.2.3` **Examples** (heading) "Examples": 3 sentences, each with its translation under it
- `2.5.2.4` **Common trap** (heading) "Common trap": a mistake to watch for
- `2.5.2.5` **Quick quiz** (heading) "Quick quiz": 2 questions, one after the other
  - `2.5.2.5.1` **Number** (text) "Question {n} of {total}"
  - `2.5.2.5.2` **Question** (text)
  - `2.5.2.5.3` **Answers** (choice): 2 to 4, each with a ○; none chosen at first, and the first tap is final
  - `2.5.2.5.4` **Marks** (icon): once answered, ✓ and bold on the right answer, ✗ and red on a wrong one you chose
    - `2.5.2.5.4.1` **You were right** (text) "Right": at the end of the answer you chose
    - `2.5.2.5.4.2` **You were wrong** (text) "Not quite": red, at the end of the answer you chose
    - `2.5.2.5.4.3` **The right one** (text) "Right answer": at the end of the right answer · *you chose another*
  - `2.5.2.5.5` **Feedback** (text): one line under the answers · *once answered*
- `2.5.2.6` **Score** (text) "{n} of {total} right" · *both questions answered*
- `2.5.2.7` **Try again** (button) "Try again": clears your answers; the lesson stays the same · *both questions answered*
- `2.5.2.8` **Hide lesson** (button) "Hide lesson": outlined; closes the lesson and forgets your answers

#### 2.5.3 Empty, loading and failed

- `2.5.3.1` **Writing** (message) "Writing your lesson": with a turning circle · *the lesson is being made; one made before is read from the phone, without the internet*
- `2.5.3.2` **Failed lesson** (message): the title of one of the reasons in [2.6 Check failures](#26-check-failures), then the more exact line if there is one, or else that reason's hint
  - `2.5.3.2.1` **Retry** (button) "Retry": asks for the lesson again; shown for every reason

### 2.6 Check failures

Why a check gave no result, and what to do about it.
Opens from: [2.2 A check](#22-a-check), in the card's place; the same message appears in [2.7 Understand a message](#27-understand-a-message) and, when a reply doesn't come, in [4.3 A conversation](#43-a-conversation). The titles also stand in [7.2 A saved check](#72-a-saved-check), [2.5 Teach me](#25-teach-me), [6.8 Your patterns](#68-your-patterns), [8.3 Model](#83-model) and under a message in [4.3 A conversation](#43-a-conversation) that couldn't be translated.

#### 2.6.1 Message

- `2.6.1.1` **Title** (heading): the reason → [2.6.2 Reasons](#262-reasons)
- `2.6.1.2` **Hint** (text): what to do, under the title · *for every reason but No usable result*
- `2.6.1.3` **More exact line** (text): in small print → [2.6.3 More exact lines](#263-more-exact-lines) · *Linguize knows more*
- `2.6.1.4` **Service's own words** (text): in small print, as the service sent them, up to 4 lines · *the service sent a message; not under a chat reply*
- `2.6.1.5` **Open settings** (button) "Open settings": black → [8.1 Settings page](#81-settings-page); back from there, a check card checks again by itself · *the key or the model is the reason; not on the popup from the [1.2 Selection menu](#12-selection-menu)*
- `2.6.1.6` **Retry** (button) "Retry": black; checks the same text again · *any other reason, except text too long and too many checks*
- `2.6.1.7` **Kept changes** (row): under a line, the text with the accepted changes, "{n} changes accepted" and "Undo", without Replace or Send · *changes were accepted before*

#### 2.6.2 Reasons

- `2.6.2.1` **No key** (heading) "No API key": hint "Add one in settings", with Open settings · *no key saved for the service in use*
- `2.6.2.2` **Bad key** (heading) "API key rejected": hint "Add a working key in settings", with Open settings · *the service refused the key, or the key can't be sent as saved*
- `2.6.2.3` **Bad model** (heading) "Model not available": hint "Pick another model in settings", with Open settings · *the service doesn't offer the chosen model to this key*
- `2.6.2.4` **Offline** (heading) "No connection": hint "Connect to the internet, then retry", with Retry · *the service couldn't be reached*
- `2.6.2.5` **Timed out** (heading) "Took too long": hint "Wait a moment, then retry", with Retry · *no answer within the time limit*
- `2.6.2.6` **Limit reached** (heading) "Service usage limit reached": hint "Wait a minute, then retry", with Retry · *the service says there were too many requests or the quota is used up*
- `2.6.2.7` **Service down** (heading) "Service unavailable": hint "Wait a moment, then retry", with Retry · *the service had an error of its own*
- `2.6.2.8` **No result** (heading) "No usable result": no hint, with Retry · *an answer came that Linguize can't use, or any other refusal*
- `2.6.2.9` **Too long** (heading) "Text too long": hint "Check a shorter part", no button · *over 3,000 characters*
- `2.6.2.10` **Too many** (heading) "Too many checks in a minute": hint "Wait a minute, then select the text again", then "This check wasn't started.", no button · *only on the popup from the [1.2 Selection menu](#12-selection-menu)*

#### 2.6.3 More exact lines

- `2.6.3.1` **Limit** (text) "Linguize checks up to {n} characters at a time.": the number is 3,000 · *with Text too long*
- `2.6.3.2` **Broken key** (text) "The saved key contains invalid characters. Paste the key again in settings." · *with API key rejected, when the saved key has characters no key can have*
- `2.6.3.3` **Empty** (text) "The result came back empty." · *with No usable result*
- `2.6.3.4` **Too big** (text) "The result was too long to use. Check a shorter part." · *with No usable result*
- `2.6.3.5` **Unreadable** (text) "The result came back in a form Linguize couldn't read." · *with No usable result*
- `2.6.3.6` **Cut off** (text) "The result was cut off before the end." · *with No usable result*
- `2.6.3.7` **Incomplete** (text) "The result was missing parts." · *with No usable result*
- `2.6.3.8` **Refused** (text) "Linguize couldn't help with this text. Change it, then check again." · *with No usable result, when the service won't handle the text*

### 2.7 Understand a message

A translation of someone else's message, with notes on what's hard to get; nothing to correct, and never saved in History.
Opens from: [2.8 Copied or shared text](#28-copied-or-shared-text) "Understand it"; [1.1.3 Long-press menu](#113-long-press-menu) "Understand"; [1.5 Accessibility button](#15-accessibility-button) with nothing typed; the row "Understand copied text" at the end of [2.2 A check](#22-a-check) in a popup from the accessibility button, the tile or the icon's long-press menu.

#### 2.7.1 Header

Only when you come from a check you had done something in: accepted a change (even if you undid it), copied a version, clarified the meaning or taken a clarification away, or given the message you're answering. From a check you did nothing in there is no way back to it.
- `2.7.1.1` **Back to the check** (icon button "Back"): an arrow; the check is as you left it → [2.2 A check](#22-a-check)
- `2.7.1.2` **Card title** (heading) "Understand copied text"

#### 2.7.2 Explanation

- `2.7.2.1` **Translation title** (heading) "Translation"
- `2.7.2.2` **Translation** (text): the whole message in English, on a grey panel; can be selected
- `2.7.2.3` **Message title** (heading) "Copied text": also when the text was shared, not copied
- `2.7.2.4` **Message** (text): the original, in grey, whole; can be selected
- `2.7.2.5` **Notes title** (heading) "Notes" · *only when there are notes; up to 8*
  - `2.7.2.5.1` **Note's words** (text): the words of the message it's about, in grey; can be selected
  - `2.7.2.5.2` **Note's explanation** (text): what they mean, in English; can be selected

#### 2.7.3 Empty, loading and failed

- `2.7.3.1` **Reading** (figure "Reading copied text…"): a moving bar, alone on the card · *a moment, from [1.5 Accessibility button](#15-accessibility-button)*
- `2.7.3.2` **Understanding** (figure "Understanding…"): the title "Copied text", the message in grey, up to 8 lines, and a moving bar
- `2.7.3.3` **No copied text** (message) "No copied text is available. Select your writing or copy a message, then try again." · *from [1.5 Accessibility button](#15-accessibility-button), or from the row in its check*
  - `2.7.3.3.1` **Read again** (button) "Retry": reads the copied text again
- `2.7.3.4` **Copied text out of reach** (message) "Couldn't access copied text. Close this popup, copy the message, and try again." · *as above, when Android doesn't let Linguize read it within a second and a half*
  - `2.7.3.4.1` **Read again after that** (button) "Retry": reads the copied text again
- `2.7.3.5` **Explanation failed** (message): the titles, advice and buttons of [2.6 Check failures](#26-check-failures), with Retry for the same message, or the button to [8.1 Settings page](#81-settings-page) when the key or model is the problem; text over 3,000 characters is too long

### 2.8 Copied or shared text

Asks whether text that came without a selection is your own writing or a message you got.
Opens from: [1.4 Quick Settings tile](#14-quick-settings-tile); [1.3 Share sheet](#13-share-sheet). The icon's [1.1.3 Long-press menu](#113-long-press-menu) skips the question. In a [2.1 Popup](#21-popup), with only the wordmark above the card.

#### 2.8.1 Copied text

- `2.8.1.1` **Copied title** (heading) "Copied text"
- `2.8.1.2` **The copied text** (text): up to 6 lines, then …
- `2.8.1.3` **Question** (text) "Check your own writing, or understand a message you got."
- `2.8.1.4` **Check my text** (button) "Check my text" → [2.2 A check](#22-a-check)
- `2.8.1.5` **Understand copied message** (button) "Understand it" → [2.7 Understand a message](#27-understand-a-message)

#### 2.8.2 Shared text

- `2.8.2.1` **Shared title** (heading) "Shared text"
- `2.8.2.2` **The shared text** (text): in grey, up to 6 lines, then …
- `2.8.2.3` **Check it** (row) "Check it" → [2.2 A check](#22-a-check)
  - `2.8.2.3.1` **What checking gives** (text) "Fixes and rewordings for your writing"
- `2.8.2.4` **Understand it** (row) "Understand it" → [2.7 Understand a message](#27-understand-a-message)
  - `2.8.2.4.1` **What understanding gives** (text) "Translate and explain a message you got"
- `2.8.2.5` **Back to the choice** (gesture): the phone's Back in the check or the explanation returns here, and drops the check

#### 2.8.3 On closing

Long toasts, when a popup with a check of copied text closes and you had accepted changes.
- `2.8.3.1` **Copied with changes** (passing message) "Copied with your changes. Paste it where you need it.": the corrected text took the copied text's place
- `2.8.3.2` **Copy failed** (passing message) "Couldn't copy your changes. Try again." · *Android didn't take it*

#### 2.8.4 Empty, loading and failed

For copied text only. For shared text without words: [1.3.2 Empty, loading and failed](#132-empty-loading-and-failed).
- `2.8.4.1` **Reading copied text** (figure "Reading copied text…"): a moving bar, alone on the card · *a moment, as the popup opens*
- `2.8.4.2` **Nothing copied** (message) "Nothing copied" · *nothing, or only spaces*
  - `2.8.4.2.1` **Nothing copied advice** (text) "Copy some text, then retry."
- `2.8.4.3` **Not text** (message) "Copied item isn't text" · *an image, a file or the like*
  - `2.8.4.3.1` **Not text advice** (text) "Copy the words themselves, then retry."
- `2.8.4.4` **Can't read** (message) "Couldn't read copied text" · *Android didn't let Linguize read it*
  - `2.8.4.4.1` **Can't read advice** (text) "Copy it again, then retry."
- `2.8.4.5` **Retry reading** (button) "Retry": under each of the three; reads the copied text again

## 3 Around every page

### 3.1 Top bar

The strip at the top of the app's pages: the app or the page's name, the way back, and what you can reach from anywhere.
Shows on: every page of the app. Popups have [2.1.2 Above the card](#212-above-the-card) instead. It doesn't change as the page scrolls.

#### 3.1.1 On the four tabs

[4.1 Conversations](#41-conversations), [5.1 Notes list](#51-notes-list), [6.1 Progress overview](#61-progress-overview) and [7.1 History list](#71-history-list); the tab's name is only in the [3.3 Bottom bar](#33-bottom-bar). Left to right:
- `3.1.1.1` **Wordmark** (image "Linguize") "lingu·ize": not a button
- `3.1.1.2` **Selector on tabs** (icon button "Language: {name}, {meaning}"): the current language's icon and ▾ → [3.2 Language selector](#32-language-selector)
- `3.1.1.3` **Settings gear** (icon button "Settings") → [8.1 Settings page](#81-settings-page)

#### 3.1.2 On every other page

Left to right:
- `3.1.2.1` **Back** (icon button "Back to {page}"): an arrow; goes back to the page you came from, which it names to screen readers. From a conversation or a note it is always the list; from Settings opened by a popup it is the tab chosen in [8.15 Start on](#815-start-on)
- `3.1.2.2` **Page title** (heading): one line, then …; every one is in [3.1.3 Page titles](#313-page-titles)
  - `3.1.2.2.1` **Under the title** (text) "With {who}" · *only in [4.3 A conversation](#43-a-conversation), when you gave a partner who isn't the title too; one line, then …*
- `3.1.2.3` **Selector on a note** (icon button "Language: {name}, {meaning}") → [3.2 Language selector](#32-language-selector) · *only on [5.2 A note](#52-a-note)*

#### 3.1.3 Page titles

- `3.1.3.1` **Conversation title** (text): the conversation's own, or "New conversation" until it has one · *[4.3 A conversation](#43-a-conversation)*
- `3.1.3.2` **Note title** (text) "Note" · *[5.2 A note](#52-a-note), whatever the note is called*
- `3.1.3.3` **Time spent title** (text) "Time spent" · *[6.2 Time spent](#62-time-spent)*
- `3.1.3.4` **Words title** (text) "Words" · *[6.3 Words](#63-words)*
- `3.1.3.5` **Word title** (text): the word · *[6.4 A word](#64-a-word)*
- `3.1.3.6` **Conjugations title** (text) "Your conjugations" · *[6.5 Your conjugations](#65-your-conjugations)*
- `3.1.3.7` **Verb form title** (text) "{tense}, {person}", or the form alone when it has no person · *[6.6 One verb form](#66-one-verb-form)*
- `3.1.3.8` **Verbs title** (text) "Verbs you use", or "Verbs in {verb form}" for those of one form · *[6.7 Verbs you use](#67-verbs-you-use)*
- `3.1.3.9` **Patterns title** (text) "Your patterns" · *[6.8 Your patterns](#68-your-patterns)*
- `3.1.3.10` **Pattern title** (text): the kind of fix, by the name it has in [6.8 Your patterns](#68-your-patterns) · *[6.9 One pattern](#69-one-pattern)*
- `3.1.3.11` **Translations title** (text) "Translations" · *[6.10 Translations](#610-translations)*
- `3.1.3.12` **Phrasebook title** (text) "Phrasebook" · *[6.11 Phrasebook](#611-phrasebook)*
- `3.1.3.13` **Saved check title** (text) "Saved check" · *[7.2 A saved check](#72-a-saved-check)*
- `3.1.3.14` **Settings title** (text) "Settings" · *[8.1 Settings page](#81-settings-page)*
- `3.1.3.15` **Service title** (text) "Service" · *[8.2 Service](#82-service)*
- `3.1.3.16` **Model title** (text) "Model" · *[8.3 Model](#83-model)*
- `3.1.3.17` **Suggest title** (text) "What to suggest" · *[8.4 What to suggest](#84-what-to-suggest)*
- `3.1.3.18` **Languages title** (text) "Languages" · *[8.5 Languages](#85-languages)*
- `3.1.3.19` **Writing in title** (text) "Writing in" · *[8.6 Writing in](#86-writing-in)*
- `3.1.3.20` **Register title** (text) "Register" · *[8.7 Register](#87-register)*
- `3.1.3.21` **Punctuation title** (text) "Punctuation" · *[8.8 Punctuation](#88-punctuation)*
- `3.1.3.22` **Per-app voice title** (text) "Per-app voice" · *[8.9 Per-app voice](#89-per-app-voice)*
- `3.1.3.23` **One app title** (text): the app's name, or its technical name if it isn't installed · *[8.10 One app's voice](#810-one-apps-voice)*
- `3.1.3.24` **What Linguize knows title** (text) "What Linguize knows" · *[8.11 What Linguize knows](#811-what-linguize-knows)*
- `3.1.3.25` **Selection menu title** (text) "Show in selection menu" · *[8.12 Show in selection menu](#812-show-in-selection-menu)*
- `3.1.3.26` **Accessibility title** (text) "Accessibility button" · *[8.13 Accessibility button setup](#813-accessibility-button-setup)*
- `3.1.3.27` **Position title** (text) "Position" · *[8.14 Position](#814-position)*
- `3.1.3.28` **Start on title** (text) "Start on" · *[8.15 Start on](#815-start-on)*
- `3.1.3.29` **Notices title** (text) "Open-source notices" · *[8.16 Open-source notices](#816-open-source-notices)*

#### 3.1.4 Phone's Back

- `3.1.4.1` **Back on a page** (gesture): closes the keyboard first if it's open; then the same as the arrow, except while a message is reviewed in [4.4 Sending a message](#44-sending-a-message), where it does what "Edit message" does
- `3.1.4.2` **Back on a tab** (gesture): goes to the tab chosen in [8.15 Start on](#815-start-on); on that tab, leaves the app

### 3.2 Language selector

The app's one choice of language: Chat, Notes, Progress and History all follow it. Checks from other apps don't.
Shows on: the [3.1 Top bar](#31-top-bar) of the four tabs and of [5.2 A note](#52-a-note). A conversation keeps its own language, so it has none.

#### 3.2.1 Closed

- `3.2.1.1` **Selector** (icon button "Language: {name}, {meaning}"): the chosen language's icon and ▾, ▴ while the menu is open → [3.2.2 Menu](#322-menu)

#### 3.2.2 Menu

Your choice is kept until you change it.
- `3.2.2.1` **All languages** (choice) "Linguize", and under it "Auto-detect": every language · *chosen at first*
- `3.2.2.2` **Each of your languages** (choice): in the order of [8.5 Languages](#85-languages), where at first there are Catalan and Spanish; then the chosen one if it isn't among them. Each has its icon, its name, and under it the language
- `3.2.2.3` **Tick** (icon): at the right of the chosen row
- `3.2.2.4` **Divider** (image): a thin line
- `3.2.2.5` **Add languages** (menu item) "Add languages…": a plus icon → [8.5 Languages](#85-languages)

#### 3.2.3 Names

Used here, in [2.1.6 Language menu](#216-language-menu) and in [8.5 Languages](#85-languages).
- `3.2.3.1` **Name for all** (text) "Linguize", meaning "Auto-detect"; in a popup "Auto-detect", meaning "Detects the language"
- `3.2.3.2` **Name for Catalan** (text) "Catalanize", meaning "Catalan"
- `3.2.3.3` **Name for Spanish** (text) "Castilianize", meaning "Spanish"
- `3.2.3.4` **Names for the rest** (text): one for each of the app's 181 other languages, made the same way (Gallicize for French), meaning the language's English name

#### 3.2.4 Icons

All are small circles, slightly faded.
- `3.2.4.1` **All languages icon** (icon): an A in a circle
- `3.2.4.2` **Flag** (icon): the language's flag
- `3.2.4.3` **Emblem** (icon): a sign Linguize draws · *10 languages no flag fits: Avestan, Church Slavic, Cree, Fula, Inuktitut, Inupiaq, Navajo, Ojibwa, Ossetic, Pali*
- `3.2.4.4` **Speech bubble** (icon): with three dots · *a language the app has no entry for*

### 3.3 Bottom bar

The app's four main places.
Shows on: [4.1 Conversations](#41-conversations), [4.3 A conversation](#43-a-conversation), [5.1 Notes list](#51-notes-list), [5.2 A note](#52-a-note), [6.1 Progress overview](#61-progress-overview) and [7.1 History list](#71-history-list); hidden on every other page, and while the keyboard is open.

#### 3.3.1 Tabs

Left to right. The tab you're in has a grey pill behind its icon, and a darker icon and label. A tap opens the tab's first page, also from a page above it: Chat in a conversation leads back to the list.
- `3.3.1.1` **Chat tab** (button) "Chat": a speech bubble → [4.1 Conversations](#41-conversations)
- `3.3.1.2` **Notes tab** (button) "Notes": a pencil → [5.1 Notes list](#51-notes-list)
- `3.3.1.3` **Progress tab** (button) "Progress": four bars → [6.1 Progress overview](#61-progress-overview)
- `3.3.1.4` **History tab** (button) "History": a clock → [7.1 History list](#71-history-list)

### 3.4 Passing messages

Short messages that come and go by themselves.
Shows on: any page or popup, after something you did.

#### 3.4.1 Toast

- `3.4.1.1` **A toast** (passing message): text in a small bubble that Android draws near the bottom of the screen, over whatever app is open; no button; gone after about 2 seconds (short) or 3.5 (long)

#### 3.4.2 Snackbar

- `3.4.2.1` **A snackbar** (passing message): a black bar across the bottom of the page (off-white in dark mode), above the [3.3 Bottom bar](#33-bottom-bar) when there is one; goes after about 4 seconds, or when you leave the page
  - `3.4.2.1.1` **Snackbar text** (text): what happened
  - `3.4.2.1.2` **Snackbar button** (button): undoes it, or tries again

#### 3.4.3 From several places

Short toasts.
- `3.4.3.1` **Copied** (passing message) "Copied": after any copy button · *only on Android 11 and 12; later versions show their own message*
- `3.4.3.2` **No app for that** (passing message) "Couldn't open that. No app can handle it." · *no app opens the link that gets a key in [8.1 Settings page](#81-settings-page), Android's settings in [8.13 Accessibility button setup](#813-accessibility-button-setup), the share in [5.2 A note](#52-a-note), or the exports in [7.1 History list](#71-history-list), [6.3 Words](#63-words) and [6.11 Phrasebook](#611-phrasebook)*

#### 3.4.4 From one place

Their words are with the screen they belong to.
- `3.4.4.1` **Snackbars by screen** (passing message): something was deleted, with a button to undo it: [7.1 History list](#71-history-list), [6.11 Phrasebook](#611-phrasebook), [8.11 What Linguize knows](#811-what-linguize-knows). A deletion didn't finish, with a button to try again, and this one stays until you do or leave: [7.1 History list](#71-history-list)
- `3.4.4.2` **Toasts by screen** (passing message)
  - `3.4.4.2.1` **Outside the app** (passing message): [1.3 Share sheet](#13-share-sheet), [1.5 Accessibility button](#15-accessibility-button), [2.1 Popup](#21-popup), [2.8 Copied or shared text](#28-copied-or-shared-text)
  - `3.4.4.2.2` **Something was added** (passing message): [6.11 Phrasebook](#611-phrasebook), [8.11 What Linguize knows](#811-what-linguize-knows)
  - `3.4.4.2.3` **Something wasn't possible** (passing message): saving or removing a phrase in [2.2 A check](#22-a-check), [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections); exporting in [7.1 History list](#71-history-list) and [6.3 Words](#63-words); removing the last language, or adding one too many, in [8.5 Languages](#85-languages)

## 4 Chat

### 4.1 Conversations

The Chat tab: your conversations with a practice partner, to open one or start another.
Opens from: [3.3 Bottom bar](#33-bottom-bar) "Chat"; Back from [4.3 A conversation](#43-a-conversation); the app itself when it starts on Chat ([8.15 Start on](#815-start-on)) and there is no conversation to go on with. The [3.1 Top bar](#31-top-bar) is the one every tab has, with the [3.2 Language selector](#32-language-selector) and no title of its own.

#### 4.1.1 List

- `4.1.1.1` **Key notice** (message): a grey strip at the top of the list · *no key saved for the service in use*
  - `4.1.1.1.1` **Notice title** (text) "No API key"
  - `4.1.1.1.2` **Notice hint** (text) "Add one in settings to get replies and checks."
  - `4.1.1.1.3` **Open settings** (button) "Open settings" → [8.1 Settings page](#81-settings-page)
- `4.1.1.2` **Conversation** (row): the one with the latest message first; only those in the language chosen at the top, or all of them under Linguize; only those you have written in, plus the last one opened → [4.3 A conversation](#43-a-conversation)
  - `4.1.1.2.1` **Title** (text): one line. The name you gave it; else whoever you said you are talking to; else a title made with the first reply; else the first line of your first message. The second and the last are cut near 40 characters with an ellipsis
  - `4.1.1.2.2` **No title yet** (text) "New conversation" · *you named nobody and no reply to you has come yet, or you saved an empty title*
  - `4.1.1.2.3` **Flag** (icon): the flag (or emblem) of the conversation's language · *Linguize chosen at the top*
  - `4.1.1.2.4` **Last time** (text): when the last message came: the time of day if today, else day and month, with the year if it isn't this year
  - `4.1.1.2.5` **With whom** (text) "With {person}" · *you said who you are talking to, and the title isn't already exactly that*
  - `4.1.1.2.6` **Last message** (text): one line of the partner's last message · *the partner wrote last*
  - `4.1.1.2.7` **Your last message** (text) "You: {message}": one line · *you wrote last*
  - `4.1.1.2.8` **More** (icon button "Rename or delete {title}") → [4.1.2 Conversation menu](#412-conversation-menu)
- `4.1.1.3` **New** (button) "New conversation": with a plus, floating at the bottom right over the list → [4.2 New conversation](#42-new-conversation)

#### 4.1.2 Conversation menu

- `4.1.2.1` **Rename** (menu item) "Rename" → [4.1.3 Rename dialog](#413-rename-dialog)
- `4.1.2.2` **Delete** (menu item) "Delete": in red → [4.1.4 Delete dialog](#414-delete-dialog)

#### 4.1.3 Rename dialog

- `4.1.3.1` **Dialog title** (heading) "Rename conversation"
- `4.1.3.2` **Title field** (field) "Title": one line, up to 60 characters, holding the present title; empty if it has none
- `4.1.3.3` **Cancel** (button) "Cancel"
- `4.1.3.4` **Save** (button) "Save": always on. Saving it empty leaves the conversation untitled until the next reply gives it a title

#### 4.1.4 Delete dialog

- `4.1.4.1` **Dialog title** (heading) "Delete conversation?"
- `4.1.4.2` **What goes** (text) "Its messages, their checks in History and what was learned from it are deleted."
- `4.1.4.3` **Cancel** (button) "Cancel"
- `4.1.4.4` **Delete for good** (button) "Delete": in red; there is no undo

#### 4.1.5 Empty, loading and failed

- `4.1.5.1` **Empty, one language** (message) "No conversations in {language} yet" · *a language chosen at the top and no conversation in it*
- `4.1.5.2` **Empty, any language** (message) "No conversations yet" · *Linguize chosen at the top and no conversation*
- `4.1.5.3` **Empty hint** (text) "Start one and your partner writes first.": under either of the two. While the list is being read, or couldn't be, the page also says it is empty; there is no sign of loading
- `4.1.5.4` **Not loaded** (message) "Couldn't load conversations. Try again.": above the list
  - `4.1.5.4.1` **Retry loading** (button) "Retry"
- `4.1.5.5` **Not saved** (message): above the list, one at a time
  - `4.1.5.5.1` **New one not saved** (text) "Couldn't save the new conversation. Try again."
  - `4.1.5.5.2` **Name not saved** (text) "Couldn't save the conversation's name. Try again."
  - `4.1.5.5.3` **Not deleted** (text) "Couldn't delete the conversation. Try again."
  - `4.1.5.5.4` **Message not edited** (text) "Couldn't edit the message. Try again." · *you came back from the conversation where it failed*
  - `4.1.5.5.5` **Retry saving** (button) "Retry": tries the same thing again; for a message not edited it only takes the notice away here

### 4.2 New conversation

A sheet to say who you want to practise with, and start.
Opens from: [4.1 Conversations](#41-conversations) "New conversation", over the list. It closes with Cancel, Back (which closes the keyboard first), a swipe down or a tap outside.

#### 4.2.1 Sheet

- `4.2.1.1` **Handle** (gesture): the short bar at the top; pull it down to close
- `4.2.1.2` **Sheet title** (heading) "New conversation"
- `4.2.1.3` **Who** (field) "Who are you talking to?": one line, up to 300 characters, empty at first. The partner plays whoever you write
  - `4.2.1.3.1` **Example** (text) "My kid's teacher" · *field empty*
  - `4.2.1.3.2` **Who note** (text) "Optional. Leave it empty to chat with a friendly native speaker."
- `4.2.1.4` **People** (heading) "People you write to" · *[8.11 What Linguize knows](#811-what-linguize-knows) is on and holds at least one person*
  - `4.2.1.4.1` **Person** (button): up to 8, side by side, each showing up to 40 characters; a tap puts it in the field
- `4.2.1.5` **Language line** (text): the conversation's language can't be chosen here
  - `4.2.1.5.1` **Language icon** (icon): the chosen language's flag (or emblem), always the plain one, not your variety's; or Linguize's mark, an A in a circle
  - `4.2.1.5.2` **Chosen language** (text) "In {language}. Change it at the top." · *a language chosen at the top*
  - `4.2.1.5.3` **Last language** (text) "In the language you last used here. Choose one at the top.": if there is none yet, it is the only language in your selection menu, else the one you check most in History, else Spanish, or the first of your languages if Spanish isn't one of them · *Linguize chosen at the top*
- `4.2.1.6` **Cancel** (button) "Cancel"
- `4.2.1.7` **Start** (button) "Start": always on → [4.3 A conversation](#43-a-conversation)

### 4.3 A conversation

Chat with a partner who only talks, while Linguize checks what you write before it goes.
Opens from: a row of [4.1 Conversations](#41-conversations); "Start" in [4.2 New conversation](#42-new-conversation); [7.2 A saved check](#72-a-saved-check) of a chat message; the app itself when it starts on Chat ([8.15 Start on](#815-start-on)), with the latest conversation in the language chosen at the top, if its last message is less than 6 hours old or you haven't written in it yet. The [3.3 Bottom bar](#33-bottom-bar) stays, except while the keyboard is up.

#### 4.3.1 Title bar

- `4.3.1.1` **Back** (icon button "Back to {page before}"): always to the list, spoken as Conversations → [4.1 Conversations](#41-conversations)
- `4.3.1.2` **Conversation title** (heading): as in the list, one line
- `4.3.1.3` **Untitled** (heading) "New conversation" · *no title yet, or the conversation is still being opened*
- `4.3.1.4` **Partner** (text) "With {person}": small, under the title · *you said who you are talking to, and the title isn't already exactly that*

The bar has no language selector and no settings button: a conversation keeps its language.

#### 4.3.2 Messages

- `4.3.2.1` **Key notice** (message): the same strip as in [4.1.1.1 Key notice](#411-list), fixed above the messages · *no key saved for the service in use*
- `4.3.2.2` **Your message** (card): on the right, black with white text (white with black text in the dark theme). Oldest message at the top, newest at the bottom, where the page opens. No message shows its date or time of day
  - `4.3.2.2.1` **Your words** (text): as sent, with the changes you accepted
  - `4.3.2.2.2` **How it went** (text): small, at the bubble's bottom right
    - `4.3.2.2.2.1` **Clean** (text) "Looks good": with a small tick before it · *the check found nothing to change*
    - `4.3.2.2.2.2` **Unchanged** (text) "Sent as written" · *nothing accepted, or the accepted changes left the text as it was*
    - `4.3.2.2.2.3` **Corrected** (text) "Corrected, {n} change", "Corrected, {n} changes" · *at least one accepted change is a fix*
    - `4.3.2.2.2.4` **Reworded** (text) "Reworded, {n} change", "Reworded, {n} changes" · *every accepted change is a rewording*
    - `4.3.2.2.2.5` **No line** (text): nothing · *a message kept without a check; every message is checked now*
  - `4.3.2.2.3` **Tap yours** (gesture): opens what changed under the bubble, which gets a red outline; again closes it · *only a message sent with accepted changes; any other does nothing* → [4.5 A message's corrections](#45-a-messages-corrections)
  - `4.3.2.2.4` **Hold yours** (gesture): on the bubble's edge → [4.3.3 Message menu](#433-message-menu); on the words it selects them, with Android's [1.2 Selection menu](#12-selection-menu)
- `4.3.2.3` **Partner's message** (card): on the left, white with a thin grey outline (dark grey in the dark theme)
  - `4.3.2.3.1` **Partner's words** (text): the partner writes first in every conversation. If the service can't (no key, no connection or any other failure), the first message is a ready-made greeting in Catalan, Spanish, English, French, German, Italian, Portuguese, Dutch, Galician or Basque, and in English for any other language
  - `4.3.2.3.2` **Tap theirs** (gesture): turns the bubble into its translation, and back → [4.3.2.4 Translated message](#432-messages)
  - `4.3.2.3.3` **Hold theirs** (gesture): as on yours → [4.3.3 Message menu](#433-message-menu)
  - `4.3.2.3.4` **Translate hint** (text) "Tap to translate": small, under the partner's latest message · *until you translate a message for the first time*
- `4.3.2.4` **Translated message** (card): the partner's bubble in pale red with a red outline
  - `4.3.2.4.1` **Translation** (text): the message in your own language
  - `4.3.2.4.2` **Word notes** (text): up to 3 under it, each the words, a colon and an explanation · *only when the message came without a translation, so it is asked for on the tap*
  - `4.3.2.4.3` **Waiting for it** (text) "Translating" · *while it is asked for*
  - `4.3.2.4.4` **Translation failed** (text): the failure's title, as in [2.6 Check failures](#26-check-failures)
  - `4.3.2.4.5` **Try again** (text) "Tap to try again": under that title. The first tap shows the original again; the next one asks for the translation again
- `4.3.2.5` **Partner writing** (figure): three dots in a partner's bubble, at the end · *while the first message or a reply is being written*

#### 4.3.3 Message menu

- `4.3.3.1` **Copy message** (menu item) "Copy message": copies the words as sent; for confirmation see [3.4 Passing messages](#34-passing-messages)
- `4.3.3.2` **Copy translation** (menu item) "Copy translation" · *the partner's message, while its translation shows*
- `4.3.3.3` **Edit message** (menu item) "Edit message": takes the message and everything after it out of the chat, their checks out of History, and puts its words, as sent, in the message box with the keyboard up, in place of anything you had typed there. If you sent more messages after it, it asks first → [4.3.4 Edit dialog](#434-edit-dialog) · *only your messages; dimmed while a message is being checked, reviewed or saved, while the partner writes, while the conversation is being saved and while another edit is under way*
- `4.3.3.4` **Message time** (text): under a line, as in [4.5.1.2 Time taken](#451-changes) · *your message without accepted changes, if its check is in History*

#### 4.3.4 Edit dialog

- `4.3.4.1` **Dialog title** (heading) "Delete {n} checks?": counts your messages from this one on, so at least 2
- `4.3.4.2` **What goes** (text) "Editing this message deletes it and the messages after it from the chat. Their checks are deleted from History."
- `4.3.4.3` **Cancel** (button) "Cancel"
- `4.3.4.4` **Delete and edit** (button) "Delete": in red; there is no undo

#### 4.3.5 Message box

- `4.3.5.1` **Message field** (field): at the bottom; grows with the text up to about 6 lines, then scrolls. The keyboard is asked for the conversation's language. It can be used while the partner writes; sending then drops the reply being written. Text you haven't sent is kept while you are away from the conversation, but not once you open or start another one
  - `4.3.5.1.1` **Field hint** (text) "Write a message" · *field empty, in English or a language not in the next list*
  - `4.3.5.1.2` **Field hint, translated** (text): the same in the conversation's language, for 54 languages: in the table [Every language](#every-language), at the end · *field empty*
- `4.3.5.2` **Send** (icon button "Check and send message"): an arrow; grey and off while the field is empty, red when there is text. It never sends unchecked → [4.4 Sending a message](#44-sending-a-message)

The box gives way to [4.4 Sending a message](#44-sending-a-message) from the tap until the message is sent. It is missing while a new conversation is being saved, or couldn't be.

#### 4.3.6 Empty, loading and failed

- `4.3.6.1` **Opening** (message): an empty page under the title · *until the conversation has been read; one that no longer exists goes back to the list*
- `4.3.6.2` **Saving bar** (figure): a moving bar under the title, without words · *while a new conversation is being saved*
- `4.3.6.3` **Not loaded** (message) "Couldn't load conversations. Try again.": under the title
  - `4.3.6.3.1` **Retry loading** (button) "Retry"
- `4.3.6.4` **Not saved** (message): under the title, for this conversation: the same four messages as in [4.1.5.5 Not saved](#415-empty-loading-and-failed)
  - `4.3.6.4.1` **Retry saving** (button) "Retry": tries the same thing again, a message not edited included
- `4.3.6.5` **No reply** (message) "No reply yet": after your last message · *you wrote last, no reply has come and no reason is known, as after leaving before it came*
  - `4.3.6.5.1` **Retry reply** (button) "Retry"
- `4.3.6.6` **Reply failed** (message): after your last message, the title, hint and any detail of [2.6 Check failures](#26-check-failures), without a card. A key you add in settings after a missing one brings the reply by itself
  - `4.3.6.6.1` **Retry failed reply** (button) "Retry" · *any reason but the next*
  - `4.3.6.6.2` **Fix in settings** (button) "Open settings" · *no key, a rejected key or a model that can't be used* → [8.1 Settings page](#81-settings-page)
- `4.3.6.7` **Reply not saved** (message) "Couldn't save the reply. Try again.": at the end; the reply isn't shown until it is saved
  - `4.3.6.7.1` **Retry saving reply** (button) "Retry": saves the same reply

### 4.4 Sending a message

The check every message goes through before it is sent, in place of the message box.
Opens from: [4.3 A conversation](#43-a-conversation), the arrow "Check and send message". If the check finds nothing to change the message goes by itself. The title and the messages stay above; the card gets at most 62 percent of the height, and all of it while you type a change ([2.3 Type to accept](#23-type-to-accept)). The partner's last message goes to the service with the check and is not shown.

#### 4.4.1 Review

- `4.4.1.1` **Edit message** (button) "Edit message": with a back arrow, above the card. It stops the check and goes back to your text as you left it, with the keyboard; Android's Back does the same. There is no other stop button → [4.3.5 Message box](#435-message-box)
- `4.4.1.2` **Check card** (card): as in [2.2 A check](#22-a-check), in the conversation's language, with [2.4 Meaning](#24-meaning) and [2.5 Teach me](#25-teach-me). Without the star that saves a phrase, without the last button that closes the card leaving the text as written, and without the choice of a message you are replying to. What reads differently:
  - `4.4.1.2.1` **Send** (button) "Send": where other cards have Replace; sends the text with the changes you accepted. If a new check then comes back unclear or in another language, the button stays for the changes accepted before, but a tap does nothing · *something accepted*
  - `4.4.1.2.2` **Other language, known** (text) "It looks like {language}. Write in this conversation's language, or start a new conversation." · *the message isn't in the conversation's language*
  - `4.4.1.2.3` **Other language, unknown** (text) "Write in this conversation's language, or start a new conversation." · *the same, when Linguize can't name the language*
- `4.4.1.3` **Send as written** (button) "Send as written": under the card, on the right; sends your text untouched. After "Retry" or a clarification a clean message no longer goes by itself but waits for this button, and its bubble then says "Sent as written" · *a result is showing and nothing is accepted*

#### 4.4.2 Empty, loading and failed

- `4.4.2.1` **Checking** (card): the card with your text, up to 8 lines, and a moving bar without words, under Edit message
- `4.4.2.2` **Checking bar** (figure): only a moving bar, for the moment before the card is there
- `4.4.2.3` **Saving bar** (figure): only a moving bar, without Edit message · *while the message is being saved*
- `4.4.2.4` **Check failed** (card): as in [2.6 Check failures](#26-check-failures), in the card, with Edit message above and no way to send
- `4.4.2.5` **Message not saved** (message) "Couldn't save your message. Your draft is still here.": in place of the card, under Edit message
  - `4.4.2.5.1` **Retry sending** (button) "Retry": saves the same message, accepted changes included, without another check

### 4.5 A message's corrections

What was changed in a message you sent, in a card under its bubble.
Opens from: a tap on one of your messages in [4.3 A conversation](#43-a-conversation) whose line starts with Corrected or Reworded. A second tap closes it, and so does opening another: one at a time.

#### 4.5.1 Changes

- `4.5.1.1` **Marked text** (card): what you typed, with each accepted change written in it, as in [2.2 A check](#22-a-check), to read only
  - `4.5.1.1.1` **Old words** (text): grey and struck through
  - `4.5.1.1.2` **New words** (text): after the old ones; a solid red underline for a fix, a dotted grey one for a rewording
  - `4.5.1.1.3` **Tap a change** (gesture): opens its reason under the text and tints the change; again closes it; one at a time → [4.5.2 Reason](#452-reason)
  - `4.5.1.1.4` **Fixes count** (text) "{n} fix", "{n} fixes": in red, over a first text with only the fixes · *a fix and a rewording you accepted touch the same words*
  - `4.5.1.1.5` **Rewordings count** (text) "{n} rewording", "{n} rewordings": in grey, over a second text with only the rewordings · *the same*
- `4.5.1.2` **Time taken** (text): under a line, the last thing in the card · *the check is in History*
  - `4.5.1.2.1` **Both measured** (text) "Writing {time}, reviewing {time}": what a chat message normally says
  - `4.5.1.2.2` **Neither measured** (text) "Writing about {time} (estimated), review not timed": a message from before times were kept
  - `4.5.1.2.3` **Writing estimated** (text) "Writing about {time} (estimated), reviewing {time}": only for text from other apps, in [7.2 A saved check](#72-a-saved-check)
  - `4.5.1.2.4` **Time values** (text): "{n} s", "{n} min", "{n} min {n} s", "{n} h {n} min"

#### 4.5.2 Reason

- `4.5.2.1` **Change** (text) "{old} → {new}": the old words struck through; "Add {words}" or "Remove {words}" when there is nothing on one side. The panel is grey with a red edge, for fixes and rewordings alike
- `4.5.2.2` **Words around it** (text): the words on either side · *the change only removes words or changes spaces*
- `4.5.2.3` **Why** (text): the reason the check gave
- `4.5.2.4` **No reason** (text) "No explanation recorded." · *the change was saved without one*
- `4.5.2.5` **Star** (icon button "Save {phrase} in Phrasebook"): filled once saved; a second tap takes it out of the [6.11 Phrasebook](#611-phrasebook) · *the new words have a letter and are at most 300 characters*
- `4.5.2.6` **Lesson** (link) "Teach me": opens in place → [2.5 Teach me](#25-teach-me)

It has no Accept, no Skip and no bars for how much the change matters.

## 5 Notes

### 5.1 Notes list

The Notes tab: your notes, to open, delete or start one.
Opens from: [3.3 Bottom bar](#33-bottom-bar) "Notes"; Back from [5.2 A note](#52-a-note). The [3.1 Top bar](#31-top-bar) is the one every tab has, with the [3.2 Language selector](#32-language-selector) and no title of its own; the language chosen doesn't change the list.

#### 5.1.1 List

- `5.1.1.1` **Deleted notice** (message) "Note deleted": above the list, or alone after the last note · *after deleting one, until you undo it, delete another, start a new one or open one other than the note you had open last*
  - `5.1.1.1.1` **Undo** (button) "Undo": brings the note back
- `5.1.1.2` **Note** (row): the last changed first, all in one card → [5.2 A note](#52-a-note)
  - `5.1.1.2.1` **Note title** (text): its first line, up to 60 characters and then an ellipsis; notes brought over from the old writing pad show the title they had
  - `5.1.1.2.2` **Changed on** (text): day and month of the last change, with the year if it isn't this year
  - `5.1.1.2.3` **Delete** (icon button "Delete note"): a bin; deletes at once, without asking
- `5.1.1.3` **New** (button) "New note": with a plus, floating at the bottom right over the list → [5.2 A note](#52-a-note)

#### 5.1.2 Empty, loading and failed

- `5.1.2.1` **Loading** (message): nothing but New note · *while the notes are being read*
- `5.1.2.2` **Empty** (message) "No notes yet" · *no notes, and none just deleted*
  - `5.1.2.2.1` **Empty hint** (text) "Write a message here, check it, then copy or share it. Notes stay on this phone."
- `5.1.2.3` **Storage failure** (card): at the top, in red, one at a time, until it works (a note not opened: until you open another). The same card shows on this page and in [5.2 A note](#52-a-note), whichever is open
  - `5.1.2.3.1` **Not read** (text) "Couldn't read your notes. Try again."
  - `5.1.2.3.2` **Not deleted** (text) "Couldn't delete this note. Try again."
  - `5.1.2.3.3` **Not restored** (text) "Couldn't restore this note. Try again.": after "Undo"
  - `5.1.2.3.4` **Not opened** (text) "Couldn't open this note. Try again."
  - `5.1.2.3.5` **Not saved** (text) "Couldn't save this note. Your text is still here."
  - `5.1.2.3.6` **Retry** (button) "Retry": tries the same thing again

### 5.2 A note

One note: write or paste a message, check it, then copy or share it.
Opens from: a row of [5.1 Notes list](#51-notes-list) or its "New note"; a shortcut on the [1.1 App icon](#11-app-icon); the app itself when it starts on Notes ([8.15 Start on](#815-start-on)). The last two open the note you had open last, else the newest, else a new one with a sample.

#### 5.2.1 Title bar

- `5.2.1.1` **Back** (icon button "Back to {page before}"): always to the list, spoken as Notes → [5.1 Notes list](#51-notes-list)
- `5.2.1.2` **Page title** (heading) "Note"
- `5.2.1.3` **Language** (menu): the [3.2 Language selector](#32-language-selector), here on a page that isn't a tab. The note is checked in the language chosen; under Linguize the language is detected

The [3.3 Bottom bar](#33-bottom-bar) stays, except while the keyboard is up.

#### 5.2.2 Editor

- `5.2.2.1` **Key notice** (message): a grey strip above everything · *no key saved for the service in use*
  - `5.2.2.1.1` **Notice title** (text) "Add an API key to start"
  - `5.2.2.1.2` **Notice hint** (text) "Linguize checks with Gemini or OpenAI, using your own key."
  - `5.2.2.1.3` **Add key** (button) "Add key" → [8.1 Settings page](#81-settings-page)
- `5.2.2.2` **Editor title** (heading) "Write and check"
- `5.2.2.3` **Text box** (field): at least 4 lines, growing with the text. It saves by itself just after you stop typing and when you leave; an empty note isn't kept. A new note opens with the cursor in it and the keyboard up. Typing closes the check card without its changes
  - `5.2.2.3.1` **Box hint** (text) "Write or paste a message" · *box empty*
  - `5.2.2.3.2` **Sample** (text): a sentence with one mistake in it, in the first of your languages that has one (Catalan, Spanish, French, German, Italian, Portuguese, English), else English; not kept unless you change it · *there are no notes, and the page opened from the shortcut or at the app's start*
  - `5.2.2.3.3` **Sample hint** (text) "A sample to try. Check it, or write your own.": under the box · *the sample is untouched*
  - `5.2.2.3.4` **Nothing to check** (text) "No text to check.": under the box, in red, with a red outline · *Check tapped with the box empty, until you type*
- `5.2.2.4` **Check** (button) "Check": always on; shows the check card
- `5.2.2.5` **Copy** (button) "Copy": copies the whole note; for confirmation see [3.4 Passing messages](#34-passing-messages) · *off while the box is empty*
- `5.2.2.6` **Share** (button) "Share": opens Android's own share choice with the note, titled "Share". Copy and Share first put the changes you accepted into the note and close the check card · *off while the box is empty*
- `5.2.2.7` **Check card** (card): as in [2.2 A check](#22-a-check), under the editor, as long as it needs, with [2.4 Meaning](#24-meaning), [2.5 Teach me](#25-teach-me) and the star that saves a phrase. Without the last button that closes the card leaving the text as written, and without the choice of a message you are replying to. What differs:
  - `5.2.2.7.1` **Replace** (button) "Replace": puts the changes you accepted into the note and closes the card · *something accepted*
  - `5.2.2.7.2` **Other language, known** (text) "It looks like {language}. Choose Linguize at the top to check it in that language." · *the note isn't in the language chosen at the top*
  - `5.2.2.7.3` **Other language, unknown** (text) "Choose Linguize at the top to check it in any language." · *the same, when Linguize can't name the language*
- `5.2.2.8` **Where notes live** (text) "Notes stay on this phone. Checks here aren't saved in History.": always the end of the page
- `5.2.2.9` **Other apps tip** (text) "In other apps, select text and choose Linguize in the menu."

#### 5.2.3 Empty, loading and failed

- `5.2.3.1` **Opening** (message): the box, empty, until the note is read; there is no sign of loading
- `5.2.3.2` **Checking** (card): the check card with the note's text, up to 8 lines, and a moving bar without words
- `5.2.3.3` **Check failed** (card): as in [2.6 Check failures](#26-check-failures), under the editor
- `5.2.3.4` **Storage failure card** (card): at the top, as in [5.1.2.3 Storage failure](#512-empty-loading-and-failed); here mostly a note not opened or not saved. When a note couldn't be opened, the box holds the note you had open before, not the one you tapped; with none before it, it is empty and takes no typing

## 6 Progress

### 6.1 Progress overview

How your writing is going, all counted from what you have already written, with a way into each page of detail.
Opens from: [3.3 Bottom bar](#33-bottom-bar) "Progress"; on opening the app when [8.15 Start on](#815-start-on) is set to it; Back from [6.2 Time spent](#62-time-spent), [6.3 Words](#63-words), [6.5 Your conjugations](#65-your-conjugations), [6.8 Your patterns](#68-your-patterns), [6.10 Translations](#610-translations) and [6.11 Phrasebook](#611-phrasebook).
Title: none of its own. The [3.1 Top bar](#31-top-bar) shows the app's wordmark; the name "Progress" is only in the [3.3 Bottom bar](#33-bottom-bar). The [3.2 Language selector](#32-language-selector) in the top bar decides what the whole page counts: one language, or every language when Linguize is chosen.

#### 6.1.1 This week

- `6.1.1.1` **This week** (heading) "This week"
- `6.1.1.2` **Time card** (card): one figure for the tab, never one per language; counts the chosen language, or all of them under Linguize → [6.2 Time spent](#62-time-spent)
  - `6.1.1.2.1` **Total time** (figure): time spent writing and reviewing since Monday, measured and estimated added together, with nothing here to say which; written as in [6.2.2.1.1 Total time](#622-this-week). With nothing since Monday but something earlier, it is 0 s and 0 messages
  - `6.1.1.2.2` **What it counts** (text) "Writing and reviewing, {n} messages"
  - `6.1.1.2.3` **Last 8 weeks** (chart): eight small red bars, one a week, this week last; the tallest is the week with the most time; a week with none is a thin grey line. No labels, dates or numbers

#### 6.1.2 Language cards

- `6.1.2.1` **Your writing** (heading) "Your writing" · *one language chosen: a single card follows, and the language isn't named*
- `6.1.2.2` **Language heading** (heading): starts a card for each language · *Linguize chosen*. Languages with words written, verb forms used or phrases saved: first yours, in the order of [8.5 Languages](#85-languages), then any others in order of their two-letter code. If none has anything yet, all of yours
  - `6.1.2.2.1` **Language icon** (icon): the language's round flag, or its emblem or a speech bubble, as in [3.2 Language selector](#32-language-selector)
  - `6.1.2.2.2` **Language's app name** (text): such names as in [3.2 Language selector](#32-language-selector)
- `6.1.2.3` **Language card** (card): up to four rows in this order. Under Linguize each row opens its page in that card's language; otherwise in the chosen one
  - `6.1.2.3.1` **Words** (row) "Words" → [6.3 Words](#63-words)
    - `6.1.2.3.1.1` **Words written** (text) "{n} words you've written": different words you've used correctly at least once · *at least one*
    - `6.1.2.3.1.2` **Words written, some new** (text) "{words written}, {n} new this month": in place of the line above · *at least one was first used correctly this calendar month*
    - `6.1.2.3.1.3` **What it's for** (text) "Common words you've used, and the ones you haven't" · *no words yet, or not read yet*
  - `6.1.2.3.2` **Your conjugations** (row) "Your conjugations" → [6.5 Your conjugations](#65-your-conjugations) · *Spanish and Catalan only*
    - `6.1.2.3.2.1` **Forms used** (text) "{n} of {total} forms used": forms you've used, of those in that language's table · *some verb form found*
    - `6.1.2.3.2.2` **What it's for** (text) "Which verb tenses you use in Spanish and Catalan" · *none found, or not read yet*
  - `6.1.2.3.3` **Your patterns** (row) "Your patterns" → [6.8 Your patterns](#68-your-patterns)
    - `6.1.2.3.3.1` **Top patterns** (text): the most frequent groups of fixes, named as in [6.8 Your patterns](#68-your-patterns), the second name starting in lower case · *one language chosen, at least 3 saved checks counted, and a group seen in at least 2 of them*
      - `6.1.2.3.3.1.1` **One pattern** (text) "{first}" · *one group*
      - `6.1.2.3.3.1.2` **Two patterns** (text) "{first} and {second}" · *two groups*
      - `6.1.2.3.3.1.3` **More patterns** (text) "{first}, {second} and {n} more" · *three groups or more*
    - `6.1.2.3.3.2` **What it's for** (text) "Fixes that keep coming back" · *otherwise, and always under Linguize*
    - `6.1.2.3.3.3` **Top pattern over time** (chart): six small red bars at the row's end: how often the most frequent group came up in six equal stretches between your first and latest counted check; a stretch with none is a thin grey line. No labels · *only with Top patterns*
  - `6.1.2.3.4` **Translations** (row) "Translations" → [6.10 Translations](#610-translations)
    - `6.1.2.3.4.1` **Translations needed** (text): the first line of [6.10.2 Summary](#6102-summary), with the percentage from 10 replies · *at least one reply counted in this language*
    - `6.1.2.3.4.2` **What it's for** (text) "How often you need a reply's translation" · *none counted, not read yet, or couldn't be read*

#### 6.1.3 Saved by you

- `6.1.3.1` **Saved by you** (heading) "Saved by you": once for the page, after every language card
- `6.1.3.2` **Phrasebook** (row) "Phrasebook" → [6.11 Phrasebook](#611-phrasebook)
  - `6.1.3.2.1` **Phrases saved** (text) "{n} phrases saved": in the chosen language, or all under Linguize · *at least one*
  - `6.1.3.2.2` **What it's for** (text) "Phrases you starred on a check" · *none saved in the chosen language, or none at all under Linguize*
  - `6.1.3.2.3` **No second line** (text): the title alone · *phrases not read yet, or couldn't be read*

#### 6.1.4 Empty, loading and failed

- `6.1.4.1` **Nothing timed** (message): inside the Time card, which still opens [6.2 Time spent](#62-time-spent) · *no message counted yet in the chosen language, or in any under Linguize*
  - `6.1.4.1.1` **Title** (text) "Nothing timed yet"
  - `6.1.4.1.2` **What will show** (text) "Time you spend writing and reviewing shows here."
- `6.1.4.2` **Time loading** (card): the Time card, blank, under its heading; no spinner · *until time is read, and after the language changes*
- `6.1.4.3` **Rows loading** (text): no sign of loading; each row shows its What it's for line until its count is ready
- `6.1.4.4` **Couldn't load** (message) "Couldn't load your writing. Try again.": above everything else; the rest of the page still shows · *your words or verb forms couldn't be read, or only partly, and nothing read earlier is kept*
- `6.1.4.5` **Couldn't refresh** (message) "Couldn't refresh your writing. Showing the last available results.": in the same place; rows keep their earlier counts · *the same failure, with an earlier reading of either kept*
  - `6.1.4.5.1` **Try again** (button) "Try again": under either message; reads words and verb forms again
- `6.1.4.6` **History off** (message): none; this page doesn't mention it

### 6.2 Time spent

How long you spend writing and reviewing messages, and whether you're getting faster.
Opens from: [6.1 Progress overview](#61-progress-overview), the card under "This week".
Title in the [3.1 Top bar](#31-top-bar): "Time spent", with Back. No [3.2 Language selector](#32-language-selector) here: the page follows the language chosen on the tab. Nothing on this page can be tapped, and no period or filter can be changed.

#### 6.2.1 Language and History

- `6.2.1.1` **Language** (heading): the chosen language's name
- `6.2.1.2` **Every language** (heading) "Auto-detect" · *Linguize chosen: every language counted together*
- `6.2.1.3` **History off** (message) "History is off, so new messages aren't timed.": in its own card; what was counted before still shows below · *History off in [8.1 Settings page](#81-settings-page)*

#### 6.2.2 This week

- `6.2.2.1` **This week card** (card): no heading of its own; Monday to now
  - `6.2.2.1.1` **Total time** (figure): writing plus reviewing, measured and estimated together. Times on this page and in the Time card of [6.1 Progress overview](#61-progress-overview) take one of these forms
    - `6.2.2.1.1.1` **Under a minute** (text) "{n} s"
    - `6.2.2.1.1.2` **Under an hour** (text) "{n} min": rounded to the nearest minute
    - `6.2.2.1.1.3` **An hour or more** (text) "{n} h {n} min"
  - `6.2.2.1.2` **Period and messages** (text) "{period}, {messages}": the words "this week" and "{n} messages"
  - `6.2.2.1.3` **Split** (chart): a flat bar shared, left to right, between measured writing (red), estimated writing (lighter red) and reviewing (black; white in the dark theme) · *only if the total is above zero*
  - `6.2.2.1.4` **Writing** (text) "Writing": after a red dot, followed by a colon and the time, measured and estimated together
    - `6.2.2.1.4.1` **Measured and estimated** (text) "{time} measured, {time} estimated": measured is chat writing; estimated is writing in other apps and in older checks · *only if some was estimated*
  - `6.2.2.1.5` **Reviewing** (text) "Reviewing": after a black dot (white in the dark theme), followed by a colon and the time; always measured, never estimated
    - `6.2.2.1.5.1` **Not timed** (text) "Not timed for {n} older messages" · *only if some checks counted were saved without a time*

#### 6.2.3 All time

- `6.2.3.1` **All time** (heading) "All time"
- `6.2.3.2` **All time card** (card): as in [6.2.2 This week](#622-this-week), for every message counted so far; beside the total only "{n} messages", with no period

#### 6.2.4 Averages

- `6.2.4.1` **Averages** (heading) "Averages": for all time; each is the middle value, not the mean
- `6.2.4.2` **Per message** (row) "Per message": writing plus reviewing for a typical message; older checks left out
- `6.2.4.3` **Per word** (row) "Per word, writing in the chat": seconds with one decimal, "{seconds} s"; measured chat writing only
- `6.2.4.4` **Per change** (row) "Per change reviewed": reviewing time for each change offered; messages with no changes left out
- `6.2.4.5` **Not yet** (text) "Not yet": second line of any of the three · *nothing yet to work it out from*

#### 6.2.5 By language

- `6.2.5.1` **By language** (heading) "By language" · *only if a counted message has a known language*
- `6.2.5.2` **Language** (row): the language's name; not tappable. Most time first; a single row when one language is chosen. Messages in an unknown language have no row
  - `6.2.5.2.1` **Time and messages** (text) "{time}, {messages}": all time, with "{n} messages"
  - `6.2.5.2.2` **Speed** (text) "Per word, writing in the chat": then a colon and "{seconds} s" · *only if some chat writing in it was measured*
  - `6.2.5.2.3` **What the estimate uses** (text): one of three lines · *only if some writing in it was estimated*
    - `6.2.5.2.3.1` **This language** (text) "Writing not measured is estimated from your chat speed in this language" · *at least 5 measured chat messages of 3 words or more in it, with 30 words in all*
    - `6.2.5.2.3.2` **All languages** (text) "Writing not measured is estimated from your chat speed in all languages" · *too few in it, but that many across your languages*
    - `6.2.5.2.3.3` **Typical speed** (text) "Writing not measured is estimated at a typical speed until you write more in the chat": 4 seconds a word · *too few in all*

#### 6.2.6 Last 8 weeks

- `6.2.6.1` **Last 8 weeks** (heading) "Last 8 weeks"
- `6.2.6.2` **Time by week** (chart): eight bars, one a week from Monday, this week last. Red is measured time (chat writing and all reviewing); lighter red on top is estimated writing. The tallest bar is the week with the most time; a week with none is a thin grey line. No numbers or scale
  - `6.2.6.2.1` **First week** (text): under the left end, the date of that week's Monday: month and day, with the year if it isn't this year
  - `6.2.6.2.2` **This week label** (text) "This week": under the right end
- `6.2.6.3` **Measured** (text) "Measured": legend, after a red dot
- `6.2.6.4` **Estimated** (text) "Estimated": legend, after a lighter red dot; both legends always show

#### 6.2.7 Speed over time

- `6.2.7.1` **Speed over time** (heading) "Speed over time": the last 8 weeks, in one language, with nothing estimated
- `6.2.7.2` **Change in speed** (text): the latest writing point against the earliest one · *only if the two start at least 2 weeks apart and the latest covers this week or last week*
  - `6.2.7.2.1` **Faster** (text) "You're writing about {n}% faster than {n} weeks ago": rounded to the nearest 5 · *a word takes at least 10% less time*
  - `6.2.7.2.2` **Slower** (text) "You're writing about {n}% slower than {n} weeks ago": rounded to the nearest 5 · *a word takes at least 10% more time*
  - `6.2.7.2.3` **Same** (text) "About the same speed as {n} weeks ago" · *less than 10% either way*
- `6.2.7.3` **Which language** (text) "{language}, the language you write most in the chat. Choose a language at the top to see another." · *Linguize chosen; the selector it speaks of is on the tab, not on this page*
- `6.2.7.4` **Writing speed** (text) "Writing: seconds per word, lower is faster"
  - `6.2.7.4.1` **Latest writing speed** (figure) "{seconds} s": one decimal, from the latest point that has enough; "Not yet" and no chart if none has
  - `6.2.7.4.2` **Writing line** (chart): red dots, one a week, joined where neighbours both have enough; starts at zero. A point needs 5 chat messages of 3 words or more and 30 words in all; a period with fewer is a grey dot on the baseline
- `6.2.7.5` **Reviewing speed** (text) "Reviewing: seconds per change, lower is faster"
  - `6.2.7.5.1` **Latest reviewing speed** (figure): from the latest point that has enough, in the forms of [6.2.2.1.1 Total time](#622-this-week); "Not yet" and no chart if none has
  - `6.2.7.5.2` **Reviewing line** (chart): the same in black (white in the dark theme), less tall. A point needs 5 messages, from the chat or other apps, whose check offered a change
- `6.2.7.6` **Ends of each chart** (text): on the left the first period's Monday, as a date; on the right "This week"
- `6.2.7.7` **Grey dot** (text) "Too few messages to tell": legend, after a grey dot · *only if a chart shown has one*
- `6.2.7.8` **Two weeks a point** (text) "Each point is two weeks: most weeks had too few messages.": four points in place of eight · *fewer than half the weeks with chat writing have enough for a point*
- `6.2.7.9` **Left out** (text) "Messages timed before pauses were capped at 30 seconds are left out." · *only if there are some in these 8 weeks*
- `6.2.7.10` **Not enough** (message): in place of the change and both charts · *neither chart has a point, or under Linguize no chat message of 3 words or more was measured in these 8 weeks*
  - `6.2.7.10.1` **Title** (text) "Not enough to tell yet"
  - `6.2.7.10.2` **What it needs** (text) "Send 5 messages of 3 words or more in a week, in the chat."
  - `6.2.7.10.3` **Notes that can follow** (text): the Which language and Left out lines, each on its own condition

#### 6.2.8 How it's counted

- `6.2.8.1` **How it's counted** (heading) "How it's counted": last on the page, in every state
- `6.2.8.2` **Writing in the chat** (text) "Writing in the chat is measured from your first keystroke to Send. Pauses count up to 30 seconds, and nothing counts while the app isn't on screen."
- `6.2.8.3` **Reviewing time** (text) "Reviewing is measured while a result is on the card, in the chat or over another app, until you send or put the text back. Waiting for the check doesn't count, and a card left alone counts up to two minutes."
- `6.2.8.4` **Writing in other apps** (text) "Writing in other apps can't be seen, so it's estimated: its words times your own speed in the chat around that time, from the 20 chat messages nearest to it (in that language when there's enough), or a typical 4 s a word until there is."
- `6.2.8.5` **Older checks** (text) "Checks saved before Time spent count too. Their writing is estimated the same way. Their review wasn't timed, so it isn't counted or guessed."
- `6.2.8.6` **How averages work** (text) "Averages show a typical message (the median), so one slow message doesn't skew them. Totals include every message. Per message leaves out older checks, whose review wasn't timed."
- `6.2.8.7` **How speed works** (text) "Speed over time uses only messages written in the chat, of 3 words or more, never estimates. A week needs 5 of them and 30 words to show a point. Under Linguize it shows the language you write most."
- `6.2.8.8` **What counts** (text) "Only messages you sent or put back count, and only while History is on. Thinking before you type and reading replies aren't counted. Deleting a message from History deletes its time, older checks included."

#### 6.2.9 Empty, loading and failed

In each state the language heading, the History off note (if History is off) and How it's counted still show.
- `6.2.9.1` **Loading** (message) "Time spent": after a small spinner, in place of the figures · *until time is read*
- `6.2.9.2` **Nothing timed** (message): in place of the figures · *no message counted in the chosen language, or in any under Linguize*
  - `6.2.9.2.1` **Title** (text) "Nothing timed yet"
  - `6.2.9.2.2` **How to start** (text) "Send a message in the chat, or put a checked message back in another app, and the time shows here."
- `6.2.9.3` **Older checks only** (message): no message of its own. Every section shows, with "{time} measured, {time} estimated" at 0 s measured, Reviewing at 0 s with its Not timed line, all three averages "Not yet", bars all in the lighter red, and Speed over time as Not enough · *every message counted was saved without a time*
- `6.2.9.4` **Couldn't be read** (message): none. If the times can't be read, saved checks count as older checks; if History can't be read, older checks are left out

### 6.3 Words

Every word of a frequency deck and every word you've typed, in one language and one list.
Opens from: [6.1 Progress overview](#61-progress-overview), the "Words" row of a language's card; Back from [6.4 A word](#64-a-word).
Title in the [3.1 Top bar](#31-top-bar): "Words", with Back. No [3.2 Language selector](#32-language-selector) here: the page keeps the language of the row you tapped.
What counts here, and on [6.5 Your conjugations](#65-your-conjugations): what you typed yourself in the newest 3,000 saved checks, chat messages included. Notes are never saved to History, so they never count. A check answered from an earlier check of the same text doesn't count again, and a check of exactly what an earlier check put back doesn't count at all. Only Spanish and Catalan come with a deck and with grammar (parts of speech and dictionary forms); that is what most differences below rest on.

#### 6.3.1 Language and summary

- `6.3.1.1` **Language** (heading): the page's language: Catalan and Spanish by the app's names, any other by the phone's
- `6.3.1.2` **Summary card** (card)
  - `6.3.1.2.1` **Nothing written** (message): first in the card · *nothing counted in this language yet*
    - `6.3.1.2.1.1` **Title** (text) "Nothing written in {language} yet"
    - `6.3.1.2.1.2` **What will count** (text) "Text you write in checks and chats will count here."
  - `6.3.1.2.2` **Coverage sentence** (heading): about the largest group below of which you've used at least half; the smallest group if there is none · *something written, and a deck*
    - `6.3.1.2.2.1` **Built-in deck** (text) "You've used {n}% of the {n} most common words"
    - `6.3.1.2.2.2` **Your own deck** (text) "You've used {n}% of the first {n} words in this deck"
    - `6.3.1.2.2.3` **Not a level** (text) "A count of words you've written, not a level. The deck is approximate."
  - `6.3.1.2.3` **Coverage bars** (chart): one bar for each group of the deck's most common words, black (white in the dark theme) on a light track; how full it is, is the share you've used right at least once. With nothing written, all are empty · *a deck*
    - `6.3.1.2.3.1` **Top groups** (text) "Top {n}": 100, 500, 1000, 2000 and 5000, each only if the deck is larger
    - `6.3.1.2.3.2` **Whole deck** (text) "All {n}": always the last bar; 5000 for the built-in decks
    - `6.3.1.2.3.3` **Used of group** (text) "{n} of {n}": at the right end of each
  - `6.3.1.2.4` **By spelling** (text) "{n} words matched by spelling, without their part of speech" · *at least one, with a deck that has parts of speech, and not when counting by Lemmas*
  - `6.3.1.2.5` **Deck unreadable** (message) "Linguize couldn't read this deck": in place of the coverage sentence and bars · *the chosen deck can't be read*
  - `6.3.1.2.6` **Words** (figure) "Words": different spellings used right at least once; a thin line separates the figures from the bars. All five figures need something written
  - `6.3.1.2.7` **Lexemes** (figure) "Lexemes": a word with its part of speech, used right at least once · *Spanish and Catalan only*
  - `6.3.1.2.8` **Lemmas** (figure) "Lemmas": dictionary forms, used right at least once · *Spanish and Catalan only*
  - `6.3.1.2.9` **Words written** (figure) "Words written": every word typed, right or wrong, names left out
  - `6.3.1.2.10` **This month** (figure) "This month": words typed this calendar month
  - `6.3.1.2.11` **New this month** (text) "{n} new words this month." · *at least one was first used right this calendar month*
- `6.3.1.3` **Deck** (menu) "Deck": which deck the page counts against; shows its name, a dot and its size → [6.3.7 Deck menu](#637-deck-menu) · *only with two decks or more for this language*

#### 6.3.2 Words over time

- `6.3.2.1` **Words over time** (heading) "Words over time" · *the whole group: only if words were first used right on two different days or more, or on one day before today*
- `6.3.2.2` **Growth chart** (chart): lines that rise in steps from your first day to today, drawn on one scale, with a thin baseline and no numbers. The red line, lightly filled below, is your words; with a deck, a black line (white in the dark theme) is the part of them in the deck's most common words
  - `6.3.2.2.1` **First day** (text): under the left end, the day a word was first used right: month and day, with the year if it isn't this year. All dates on these seven pages are written so
  - `6.3.2.2.2` **Today** (text): under the right end, today's date
- `6.3.2.3` **Your words** (text) "All your words: {n}": legend, after a red dot; counted as Count by says
- `6.3.2.4` **Common words** (text) "Of the top {n}: {n}": legend, after a black dot (white in the dark theme): how many of the deck's first 1000 words, or of all of them in a smaller deck · *a deck*

#### 6.3.3 Word list

- `6.3.3.1` **Word list** (heading) "Word list"
- `6.3.3.2` **Search** (field) "Search words": finds the letters anywhere in the word, accents ignored
- `6.3.3.3` **Show** (menu) "Show": which words the list has; the choice shows after the name, as "{choice} ({n})" → [6.3.8 Show menu](#638-show-menu)
- `6.3.3.4` **Sort** (menu) "Sort" → [6.3.9 Sort menu](#639-sort-menu)
- `6.3.3.5` **Count by** (menu) "Count by" → [6.3.10 Count by menu](#6310-count-by-menu) · *Spanish and Catalan only, with something written; every other language counts word forms*
- `6.3.3.6` **Ambiguous forms** (text) "An ambiguous form counts toward every word it could be, so these counts can add up to more than the words you wrote." · *counting by Lexemes or Lemmas, with at least one such form*
- `6.3.3.7` **Words to try next** (card): above the rows · *Show is Not yet, a deck, and the search empty*
  - `6.3.3.7.1` **Title** (heading) "Words to try next"
  - `6.3.3.7.2` **Groups** (text): the most common deck words you haven't used right, up to 5 in each group, separated by commas; a group with none is left out. In order
    - `6.3.3.7.2.1` **Verbs** (text) "Verbs"
    - `6.3.3.7.2.2` **Nouns** (text) "Nouns"
    - `6.3.3.7.2.3` **Adjectives** (text) "Adjectives"
    - `6.3.3.7.2.4` **Adverbs** (text) "Adverbs"
    - `6.3.3.7.2.5` **Other words** (text) "Other words"
    - `6.3.3.7.2.6` **One group** (text) "Next in this deck": up to 10 words, in place of the groups · *counting by Lemmas, or a deck without parts of speech*
  - `6.3.3.7.3` **Copy 5 words** (button) "Copy 5 words": copies up to five of the most common ones, of mixed parts of speech where the deck has them, as "Words I want to use: {words}"; Android 12 and older then show one of the [3.4 Passing messages](#34-passing-messages) · *at least one single word left; an imported deck can have phrases too*
  - `6.3.3.7.4` **What for** (text) "To use in your next message or chat." · *with Copy 5 words*
  - `6.3.3.7.5` **Deck finished** (text) "You've used every word in this deck.": in place of the groups and the button · *no word left*
- `6.3.3.8` **Word row** (row): one for each word → [6.4 A word](#64-a-word) · *opens only if you've used the word, right or wrong; tapping any other does nothing*
  - `6.3.3.8.1` **Rank** (figure): the word's place in the deck, 1 the most common; blank for a word not in it · *a deck*
  - `6.3.3.8.2` **Word** (text): the word
  - `6.3.3.8.3` **Details** (text): one line of what applies, separated by commas, in this order
    - `6.3.3.8.3.1` **Part of speech** (text): as in [6.3.11 Parts of speech](#6311-parts-of-speech)
    - `6.3.3.8.3.2` **Meaning** (text): from the deck · *only a deck you imported with meanings*
    - `6.3.3.8.3.3` **Could be** (text) "could be {words}": the lexemes, each as "{word} ({part of speech})" · *counting by Word forms, an ambiguous form*
    - `6.3.3.8.3.4` **Forms** (text) "Forms: {forms}": the spellings you used · *counting by Lexemes or Lemmas, a word not in the deck, or no deck*
    - `6.3.3.8.3.5` **Forms, some ambiguous** (text) "Forms: {forms} (ambiguous: {forms})": in place of the line above · *counting by Lexemes, with an ambiguous form*
    - `6.3.3.8.3.6` **Not in the deck** (text) "not in list" · *a deck, and this word isn't in it*
  - `6.3.3.8.4` **Right and wrong** (text) "{n} right, {n} wrong": at the row's end; dark if used right at least once, grey if only ever wrong
  - `6.3.3.8.5` **Share right and last use** (text) "{n}% right, last {date}": below it; never 100% with any wrong use, never 0% with any right one
  - `6.3.3.8.6` **Not used** (text) "Not yet": grey, in place of both lines · *never used*
- `6.3.3.9` **No match** (message) "No words match": in its own card, in place of the rows · *nothing fits the search and Show, or nothing written and no deck*
- `6.3.3.10` **Names left out** (text) "{n} names left out: {names}": the names, up to 8, most written first · *at least one*
- `6.3.3.11` **Export CSV** (button) "Export CSV": opens Android's share sheet, titled "Export your words", with a file of every word form you've used in this language, whatever Show and the search say: word, lemma, part of speech, deck rank, right, wrong, share right, first and last date. Greyed out while the page is still counting, and while your writing or your decks couldn't be read · *something written*

#### 6.3.4 Your decks

- `6.3.4.1` **Your decks** (heading) "Your decks": the decks you imported, in every language
- `6.3.4.2` **No decks** (row): not tappable · *none imported*
  - `6.3.4.2.1` **Title** (text) "No imported decks"
  - `6.3.4.2.2` **What to import** (text) "A CSV or tab-separated file with a word column. Anki exports work too."
- `6.3.4.3` **Imported deck** (row): not tappable; one for each, in the order imported
  - `6.3.4.3.1` **Name** (text): the name you gave it
  - `6.3.4.3.2` **Language and size** (text) "{language}, {size}": the size as "{n} words"
  - `6.3.4.3.3` **Delete** (button) "Delete": red → [6.3.13 Delete dialog](#6313-delete-dialog)
- `6.3.4.4` **Import a deck** (button) "Import a deck": opens Android's file picker; a file it can read leads to → [6.3.12 Import dialog](#6312-import-dialog)
- `6.3.4.5` **Import result** (text): under the button; stays until the next import or deletion. One of
  - `6.3.4.5.1` **Imported** (text) "Imported {n} words": the page then shows that deck, in that deck's language, even if it was showing another; coming back from a word then returns it to the language of the row you tapped
  - `6.3.4.5.2` **Empty file** (text) "This file is empty": after Import in the dialog
  - `6.3.4.5.3` **No word column** (text) "Linguize couldn't find a word column in this file": after Import in the dialog
  - `6.3.4.5.4` **Unreadable file** (text) "Linguize couldn't read this file": before the dialog, which doesn't open
  - `6.3.4.5.5` **Too large** (text) "This file is too large to import": over 5 MB; before the dialog, which doesn't open. A file with more than 20,000 words is cut to 20,000 without a message
  - `6.3.4.5.6` **Not saved** (text) "This phone couldn't save your deck. Try again.": also inside the dialog, which stays open

#### 6.3.5 How words are counted

- `6.3.5.1` **How it's counted** (heading) "How it's counted"
- `6.3.5.2` **Only your words** (text) "Only words you typed yourself count, from your saved checks. Words Linguize suggested never count."
- `6.3.5.3` **Used wrong** (text) "A word Linguize flags as wrong counts as used wrong, whether or not you accept the fix. Words a fix keeps, and rewordings, don't count against you."
- `6.3.5.4` **The percent** (text) "Right and wrong add up to every use. The percent is the share used right."
- `6.3.5.5` **Matching** (text) "Linguize matches each word you typed to its dictionary form and part of speech, so 'casas' counts toward 'casa'. When the part of speech isn't known, it matches by spelling."
- `6.3.5.6` **Count by explained** (text) "Word forms are spellings as you wrote them. A lexeme is a word with its part of speech, so la the article and la the pronoun stay apart. A lemma groups every lexeme with the same dictionary form." · *Spanish and Catalan only, with something written*
- `6.3.5.7` **Ambiguous explained** (text) "When a form could be more than one word, it counts toward each and is marked ambiguous."
- `6.3.5.8` **Deleting** (text) "Delete a check and its words leave this list."

#### 6.3.6 About these lists

- `6.3.6.1` **About these lists** (heading) "About these lists": shown in every language, also those without a built-in deck
- `6.3.6.2` **Where they come from** (text) "Adapted from OpenSubtitles2018 frequency lists by hermitdave/FrequencyWords and doozan/spanish_data, CC BY-SA 4.0. Subtitles reflect spoken, informal language: a guide, not a syllabus."

#### 6.3.7 Deck menu

In every menu on these pages the choice has a tick, and the closed menu shows its name, the choice and a small arrow. The first deck in this menu is chosen at first, and again whenever the page opens in another language or for the first time after the app was closed.
- `6.3.7.1` **Built-in deck** (menu item) "Most common words": then a dot and "{n} words", 5000; first in the menu · *Spanish and Catalan only*
- `6.3.7.2` **Your imported decks** (menu item): each by its name, then a dot and "{n} words", in the order imported · *those in this language*

#### 6.3.8 Show menu

Each option is followed by its number of words in brackets, the search left out of account. Show, Sort and the search stay as you leave them until the app closes; opening the page in another language puts Show back to All and empties the search.
- `6.3.8.1` **All** (menu item) "All": every word of the deck and every word of yours; chosen at first
- `6.3.8.2` **Used** (menu item) "Used": used right at least once
- `6.3.8.3` **Not yet** (menu item) "Not yet": deck words not yet used right; one used only wrong is here too, except when counting by Word forms · *a deck*
- `6.3.8.4` **Used wrong** (menu item) "Used wrong": flagged at least once, whether or not it was also used right

#### 6.3.9 Sort menu

- `6.3.9.1` **Rank** (menu item) "Rank": the deck's order, words not in it last; chosen at first with a deck · *a deck*
- `6.3.9.2` **Most used** (menu item) "Most used": right and wrong together; chosen at first without a deck
- `6.3.9.3` **Most misused** (menu item) "Most misused": most times wrong first, then the lowest share right
- `6.3.9.4` **Newest** (menu item) "Newest": the words you began using most recently
- `6.3.9.5` **A to Z** (menu item) "A–Z": in the language's own alphabetical order

#### 6.3.10 Count by menu

- `6.3.10.1` **Word forms** (menu item) "Word forms": each spelling as you wrote it
- `6.3.10.2` **Lexemes** (menu item) "Lexemes": a word with its part of speech; chosen at first, and again after you open a verb from [6.5 Your conjugations](#65-your-conjugations), [6.6 One verb form](#66-one-verb-form) or [6.7 Verbs you use](#67-verbs-you-use)
- `6.3.10.3` **Lemmas** (menu item) "Lemmas": all words with one dictionary form; the only choice still there after the app is closed, unless you last opened Words in a language without this menu. Word forms goes back to Lexemes

#### 6.3.11 Parts of speech

- `6.3.11.1` **Names** (text): in this order; a word with none known, or with several, shows none, and so does every deck word when counting by Lemmas
  - `6.3.11.1.1` **Noun** (text) "noun"
  - `6.3.11.1.2` **Verb** (text) "verb"
  - `6.3.11.1.3` **Adjective** (text) "adj"
  - `6.3.11.1.4` **Adverb** (text) "adv"
  - `6.3.11.1.5` **Pronoun** (text) "pron"
  - `6.3.11.1.6` **Determiner** (text) "det"
  - `6.3.11.1.7` **Article** (text) "art"
  - `6.3.11.1.8` **Preposition** (text) "prep"
  - `6.3.11.1.9` **Conjunction** (text) "conj"
  - `6.3.11.1.10` **Numeral** (text) "num"
  - `6.3.11.1.11` **Interjection** (text) "interj"
  - `6.3.11.1.12` **Anything else** (text) "other"

#### 6.3.12 Import dialog

- `6.3.12.1` **Title** (heading) "Import deck"
- `6.3.12.2` **Name** (field) "Name": filled in with the file's name without its ending, or "My deck" if it has none; left empty, that name is used
- `6.3.12.3` **Language question** (text) "Language of the words"
- `6.3.12.4` **Languages** (choice): one of, in this order, each once: the page's language, chosen at first; your languages; Spanish and Catalan; any other language with words or a deck
- `6.3.12.5` **Not saved** (message) "This phone couldn't save your deck. Try again." · *saving failed*
- `6.3.12.6` **Cancel** (button) "Cancel": imports nothing; greyed out while saving
- `6.3.12.7` **Import** (button) "Import": reads the file, saves the deck and shows it; greyed out while saving

#### 6.3.13 Delete dialog

- `6.3.13.1` **Question** (heading) "Delete this deck?"
- `6.3.13.2` **What goes** (text) "Its words are deleted from this phone. Your messages are not affected."
- `6.3.13.3` **Cancel** (button) "Cancel"
- `6.3.13.4` **Delete** (button) "Delete": red; deletes the deck at once, and the page goes back to the language's first deck if this one was chosen

#### 6.3.14 Empty, loading and failed

- `6.3.14.1` **Loading** (message) "Counting your words": after a spinner, alone on the page · *until words are first read*
- `6.3.14.2` **Counting again** (message): none; after another deck or Count by is chosen, and when the page opens in another language or for the first time, the coverage, the Deck menu, Rank and Not yet go for a moment, then return
- `6.3.14.3` **Couldn't load** (message) "Couldn't load your writing. Try again.": alone on the page, or with [6.3.14.5.1 Decks not read](#6314-empty-loading-and-failed) below it · *your writing couldn't be read, or only partly, and nothing read earlier is kept*
- `6.3.14.4` **Couldn't refresh** (message) "Couldn't refresh your writing. Showing the last available results.": first on the page, above the earlier results · *the same failure, with an earlier reading kept*
  - `6.3.14.4.1` **Try again** (button) "Try again": under either message; reads everything again
- `6.3.14.5` **Storage message** (card): between the summary and the Deck menu, one at a time
  - `6.3.14.5.1` **Decks not read** (text) "This phone couldn't read your saved decks. Try again."
  - `6.3.14.5.2` **Choice not read** (text) "This phone couldn't read your saved selection. Try again."
  - `6.3.14.5.3` **Choice not saved** (text) "This phone couldn't save your selection. Try again."
  - `6.3.14.5.4` **Deck not deleted** (text) "This phone couldn't finish deleting this deck. Try again."
  - `6.3.14.5.5` **Retry** (button) "Retry"
- `6.3.14.6` **Export failed** (passing message) "Couldn't export your words": see also [3.4 Passing messages](#34-passing-messages)
- `6.3.14.7` **History off** (message) "History is off. New checks aren't saved.": last on the page, also under Loading and Couldn't load · *History off in [8.1 Settings page](#81-settings-page)*
- `6.3.14.8` **No words at all** (message): in place of the page · *nothing written in any language, no deck, and the page opened without a language, which only happens when the language is changed in a second Linguize window, opened with a popup's [2.1.2.1 Wordmark button](#212-above-the-card)*
  - `6.3.14.8.1` **Title** (text) "No words yet"
  - `6.3.14.8.2` **What will show** (text) "Words from the checks you put back show up here."
- `6.3.14.9` **Language unknown** (heading) "Other": in place of the language's name · *text in no known language, on a page opened without a language, which only happens when the language is changed in a second Linguize window, opened with a popup's [2.1.2.1 Wordmark button](#212-above-the-card)*

### 6.4 A word

One word: where it stands in the deck, how often you used it right and wrong, and your sentences with it.
Opens from: [6.3 Words](#63-words), a row you've used; the verbs of [6.5 Your conjugations](#65-your-conjugations), [6.6 One verb form](#66-one-verb-form) and [6.7 Verbs you use](#67-verbs-you-use).
Title in the [3.1 Top bar](#31-top-bar): the word itself, with Back. It is counted as Count by said in [6.3 Words](#63-words); from the conjugation pages always as a lexeme.

#### 6.4.1 Counts

- `6.4.1.1` **Counts card** (card)
  - `6.4.1.1.1` **Rank** (row) "Rank in {deck}": the word's place, at the row's end · *it is in the chosen deck*
  - `6.4.1.1.2` **Word and meaning** (row): the word; under it its part of speech, as in [6.3.11 Parts of speech](#6311-parts-of-speech), and the deck's meaning, each if known · *at least one known*
  - `6.4.1.1.3` **Not used** (text) "You haven't used this word yet.": the last thing on the page · *no use left, such as after its check was deleted*
  - `6.4.1.1.4` **Used right** (row) "Used right": times
  - `6.4.1.1.5` **Used wrong** (row) "Used wrong": times flagged by Linguize
  - `6.4.1.1.6` **Share right** (row) "Right": "{n}%"
  - `6.4.1.1.7` **Messages** (row) "Messages": how many saved checks and chat messages have it
  - `6.4.1.1.8` **First used** (row) "First used": date
  - `6.4.1.1.9` **Last used** (row) "Last used": date
  - `6.4.1.1.10` **Could be** (row) "Could be": every lexeme it may be, each as in [6.3.3.8.3.3 Could be](#633-word-list) · *counted by Word forms, Spanish and Catalan only*
  - `6.4.1.1.11` **Lexemes** (row) "Lexemes": those with this dictionary form · *counted by Lemmas, a word not in the deck*
  - `6.4.1.1.12` **Forms you used** (row) "Forms you used": the spellings · *counted by Lexemes or Lemmas*
  - `6.4.1.1.13` **Ambiguous forms** (row) "Ambiguous forms": those that could also be another word · *counted by Lexemes, a word not in the deck, with at least one*
  - `6.4.1.1.14` **By spelling** (row) "Matched by spelling" · *a deck word reached only by its spelling*
- `6.4.1.2` **Ambiguous explained** (text) "When a form could be more than one word, it counts toward each and is marked ambiguous.": under the card · *the word, or a form of it, is ambiguous*

#### 6.4.2 Where you used it

- `6.4.2.1` **Where you used it** (heading) "Where you used it"
- `6.4.2.2` **Sentence** (row): newest first, up to 30 → [7.2 A saved check](#72-a-saved-check)
  - `6.4.2.2.1` **Your sentence** (text): the word in bold and underlined if right, in bold red and struck through if flagged as wrong. Over 200 characters, it is cut around the word, with … at the cut
  - `6.4.2.2.2` **Date and source** (text) "{date}, {source}": the source is always "Saved check", for chat messages too
  - `6.4.2.2.3` **Date, source and fixed** (text) "{date}, {source}, fixed": in place of the line above · *flagged as wrong*
- `6.4.2.3` **Only the newest** (text) "The newest {n} of {n} uses." · *more uses than sentences shown*

#### 6.4.3 Empty, loading and failed

- `6.4.3.1` **Loading** (message): none; the page is blank until words are read
- `6.4.3.2` **Couldn't load** (message): both messages and Try again, first on the page, as in [6.3.14.3 Couldn't load](#6314-empty-loading-and-failed) and [6.3.14.4 Couldn't refresh](#6314-empty-loading-and-failed)
- `6.4.3.3` **Gone** (message) "This word isn't in your words anymore.": alone on the page · *the word is no longer in the list, such as after its checks were deleted; also for a moment over the first deck word opened after the app starts*
- `6.4.3.4` **History off** (message): none; this page doesn't mention it

### 6.5 Your conjugations

Which tenses and persons you use in one language, Spanish or Catalan.
Opens from: [6.1 Progress overview](#61-progress-overview), the "Your conjugations" row of the Spanish or Catalan card; Back from [6.6 One verb form](#66-one-verb-form), [6.7 Verbs you use](#67-verbs-you-use) and [6.4 A word](#64-a-word).
Title in the [3.1 Top bar](#31-top-bar): "Your conjugations", with Back. What counts is as in [6.3 Words](#63-words), but a form flagged as wrong counts only under Flagged as wrong.

#### 6.5.1 Conjugations summary

- `6.5.1.1` **Language** (heading): the page's language
- `6.5.1.2` **Totals card** (card)
  - `6.5.1.2.1` **Forms used** (figure) "{n} of {n}": over "forms used"; out of 83 in Spanish and 89 in Catalan, the three Other forms not included
  - `6.5.1.2.2` **Verbs** (figure): the number of different verbs, over "verbs"
  - `6.5.1.2.3` **What counts** (text) "Counted from what you typed yourself. Words Linguize flags as wrong don't count."

#### 6.5.2 Forms used each month

- `6.5.2.1` **Forms used each month** (heading) "Forms used each month" · *the whole group: only if a tense and person form was used*
- `6.5.2.2` **Forms by month** (chart): red bars, one a month, up to 6, the last being the last month with a form; a month with none is a thin grey line. No scale
  - `6.5.2.2.1` **Forms** (figure): the month's number, above its bar
  - `6.5.2.2.2` **Month** (text): its short name, below
- `6.5.2.3` **What it shows** (text) "How many different tense and person forms you used each month."

#### 6.5.3 Tenses and persons

- `6.5.3.1` **Tenses and persons** (heading) "Tenses and persons"
- `6.5.3.2` **Grid** (chart): a table, a tense in each row and a person in each column
  - `6.5.3.2.1` **Corner** (heading) "Tense"
  - `6.5.3.2.2` **Persons** (heading): six, not translated. Spanish: yo, tú, él, nos., vos., ellos. Catalan: jo, tu, ell, nos., vos., ells
  - `6.5.3.2.3` **Tenses** (heading): 14 rows in Spanish, 15 in Catalan, in this order
    - `6.5.3.2.3.1` **Present** (text) "Present"
    - `6.5.3.2.3.2` **Preterite** (text) "Preterite" · *Spanish only*
    - `6.5.3.2.3.3` **Past with vaig** (text) "Past with vaig" · *Catalan only*
    - `6.5.3.2.3.4` **Imperfect** (text) "Imperfect"
    - `6.5.3.2.3.5` **Future** (text) "Future"
    - `6.5.3.2.3.6` **Conditional** (text) "Conditional"
    - `6.5.3.2.3.7` **Present subjunctive** (text) "Present subjunctive"
    - `6.5.3.2.3.8` **Imperfect subjunctive** (text) "Imperfect subjunctive"
    - `6.5.3.2.3.9` **Imperative** (text) "Imperative"
    - `6.5.3.2.3.10` **Perfect** (text) "Perfect"
    - `6.5.3.2.3.11` **Pluperfect** (text) "Pluperfect"
    - `6.5.3.2.3.12` **Future perfect** (text) "Future perfect"
    - `6.5.3.2.3.13` **Conditional perfect** (text) "Conditional perfect"
    - `6.5.3.2.3.14` **Perfect subjunctive** (text) "Perfect subjunctive"
    - `6.5.3.2.3.15` **Pluperfect subjunctive** (text) "Pluperfect subjunctive"
    - `6.5.3.2.3.16` **Simple past** (text) "Simple past" · *Catalan only*
  - `6.5.3.2.4` **Used cell** (button): filled grey with the number of uses, with one decimal when some were shared between two forms → [6.6 One verb form](#66-one-verb-form)
  - `6.5.3.2.5` **Unused cell** (button): empty, with a thin red outline → [6.6 One verb form](#66-one-verb-form)
  - `6.5.3.2.6` **No such form** (text): a blank space that can't be tapped · *the imperative's first person singular*
- `6.5.3.3` **Other forms** (chart): one more row under the grid, with its own three columns and the same cells → [6.6 One verb form](#66-one-verb-form)
  - `6.5.3.3.1` **Infinitive column** (heading) "Inf."
  - `6.5.3.3.2` **Gerund column** (heading) "Ger."
  - `6.5.3.3.3` **Participle column** (heading) "Part."
  - `6.5.3.3.4` **Row name** (heading) "Other forms": at the start of the row, under them
- `6.5.3.4` **How to read it** (text) "Empty cells are forms you haven't used yet. Tap a cell to see your sentences."

#### 6.5.4 Verbs shown

- `6.5.4.1` **Verbs you use** (heading) "Verbs you use" · *the whole group: at least one verb*
- `6.5.4.2` **Verb** (row): up to 5, most used first → [6.4 A word](#64-a-word)
  - `6.5.4.2.1` **Verb name** (text): its infinitive
  - `6.5.4.2.2` **Forms and tenses** (text) "{n} forms: {tenses}": tense names as in [6.5.3.2.3 Tenses](#653-tenses-and-persons), or
    - `6.5.4.2.2.1` **Infinitive** (text) "Infinitive"
    - `6.5.4.2.2.2` **Gerund** (text) "Gerund"
    - `6.5.4.2.2.3` **Participle** (text) "Participle"
- `6.5.4.3` **Show all** (button) "Show all {n} verbs" → [6.7 Verbs you use](#67-verbs-you-use) · *more than 5 verbs*
- `6.5.4.4` **Tap a verb** (text) "Tap a verb to see its counts and sentences in Words.": in place of the button · *5 verbs or fewer*

#### 6.5.5 Flagged as wrong

- `6.5.5.1` **Flagged as wrong** (heading) "Flagged as wrong" · *the whole group: at least one*
- `6.5.5.2` **Flagged form** (row): not tappable; up to 10, newest first
  - `6.5.5.2.1` **Form** (text): the verb form you typed
  - `6.5.5.2.2` **Its sentence** (text): the sentence you typed it in
- `6.5.5.3` **What these are** (text) "Forms Linguize proposed fixing, whether or not you accepted. They aren't counted above."

#### 6.5.6 How verb forms are counted

- `6.5.6.1` **How it's counted** (heading) "How it's counted": last on the page, in every state
- `6.5.6.2` **Explanation** (text) "Linguize reads the text you typed in checks and chats, before any fix, and recognises verb forms on this phone. Nothing is sent anywhere. He comido and vaig menjar count once, as their own tense. A form that could be two things, like cante, counts half for each. The reading can be wrong, especially for verbs it doesn't know."

#### 6.5.7 Empty, loading and failed

In each state the language and How it's counted still show.
- `6.5.7.1` **Loading** (message) "Counting your verbs": after a spinner
- `6.5.7.2` **No verb forms** (message): in place of the figures · *none found in this language*
  - `6.5.7.2.1` **Title** (text) "No verb forms yet"
  - `6.5.7.2.2` **What will show** (text) "Text you write in Spanish or Catalan in checks and chats appears here."
- `6.5.7.3` **Couldn't load** (message): both messages and Try again, under the language, as in [6.3.14.3 Couldn't load](#6314-empty-loading-and-failed) and [6.3.14.4 Couldn't refresh](#6314-empty-loading-and-failed)
- `6.5.7.4` **Other language** (message) "Your conjugations isn't available for {language} yet. It covers Spanish and Catalan." · *any other language; no row opens the page in one, so this only shows when the language is changed in a second Linguize window, opened with a popup's [2.1.2.1 Wordmark button](#212-above-the-card)*
- `6.5.7.5` **History off** (message): none; neither this page nor the two it opens mention it

### 6.6 One verb form

One tense and person, with the verbs and sentences you used it in.
Opens from: [6.5 Your conjugations](#65-your-conjugations), any cell of Tenses and persons or Other forms; Back from [6.7 Verbs you use](#67-verbs-you-use) and [6.4 A word](#64-a-word).
Title in the [3.1 Top bar](#31-top-bar): "{tense}, {person}", the person as in the grid's columns but without a dot; for the infinitive, gerund and participle only that name. With Back.

#### 6.6.1 This form

- `6.6.1.1` **Form card** (card)
  - `6.6.1.1.1` **Person and pronouns** (text) "{person}: {pronouns}" · *not for the infinitive, gerund and participle*. The six, each with its pronouns, which are not translated
    - `6.6.1.1.1.1` **First singular** (text) "First person singular": Spanish yo; Catalan jo
    - `6.6.1.1.1.2` **Second singular** (text) "Second person singular": Spanish tú; Catalan tu
    - `6.6.1.1.1.3` **Third singular** (text) "Third person singular": Spanish él, ella, usted; Catalan ell, ella, vostè
    - `6.6.1.1.1.4` **First plural** (text) "First person plural": Spanish nosotros; Catalan nosaltres
    - `6.6.1.1.1.5` **Second plural** (text) "Second person plural": Spanish vosotros; Catalan vosaltres
    - `6.6.1.1.1.6` **Third plural** (text) "Third person plural": Spanish ellos, ellas, ustedes; Catalan ells, elles, vostès
  - `6.6.1.1.2` **Uses** (heading) "Used {n} times": with one decimal when some were shared
  - `6.6.1.1.3` **Last used** (text) "Last used {date}"
  - `6.6.1.1.4` **Not used** (message) "You haven't used this form yet.": in place of Uses and Last used, and the last thing on the page · *never used*
- `6.6.1.2` **Shared uses** (text) "Some of these could also be another form, so they count in part." · *some uses could be another form*

#### 6.6.2 Verbs in this form

- `6.6.2.1` **Verbs** (heading) "Verbs"
- `6.6.2.2` **Verb** (row): as in [6.5.4.2 Verb](#654-verbs-shown), up to 5, but with "Used {n} times" in this form as its second line → [6.4 A word](#64-a-word)
- `6.6.2.3` **Show all** (button) "Show all {n} verbs" → [6.7 Verbs you use](#67-verbs-you-use) · *more than 5; with 5 or fewer, the text of [6.5.4.4 Tap a verb](#654-verbs-shown) in its place*

#### 6.6.3 Your sentences

- `6.6.3.1` **Your sentences** (heading) "Your sentences"
- `6.6.3.2` **Sentence** (text): up to 3, newest first, each different, in a grey box; can be selected but not tapped. Over about 200 characters, it is cut, with … at the cut
  - `6.6.3.2.1` **Form and date** (text) "Form: {form}, {date}": below the box; the form as you typed it

#### 6.6.4 Empty, loading and failed

- `6.6.4.1` **Loading** (message) "Counting your verbs": after a spinner, alone on the page
- `6.6.4.2` **Couldn't load** (message): both messages and Try again, first on the page, as in [6.3.14.3 Couldn't load](#6314-empty-loading-and-failed) and [6.3.14.4 Couldn't refresh](#6314-empty-loading-and-failed)

### 6.7 Verbs you use

Every verb you've used, or every verb in one form, with a search.
Opens from: [6.5 Your conjugations](#65-your-conjugations) and [6.6 One verb form](#66-one-verb-form), the "Show all {n} verbs" button; Back from [6.4 A word](#64-a-word).
Title in the [3.1 Top bar](#31-top-bar): "Verbs you use", or "Verbs in {form}" for one form, the form named as in [6.6 One verb form](#66-one-verb-form). With Back.

#### 6.7.1 Verb list

- `6.7.1.1` **How many** (heading) "{n} verbs": all of them, whatever the search says
- `6.7.1.2` **Search verbs** (field) "Search verbs": finds the letters anywhere in the verb, accents ignored
- `6.7.1.3` **Sort** (menu) "Sort" → [6.7.2 Sort menu](#672-sort-menu)
- `6.7.1.4` **Verb** (row): as in [6.5.4.2 Verb](#654-verbs-shown), or as in [6.6.2.2 Verb](#662-verbs-in-this-form) for one form → [6.4 A word](#64-a-word)
- `6.7.1.5` **No match** (message) "No verbs match.": in place of the rows · *nothing fits the search*
- `6.7.1.6` **Tap a verb** (text) "Tap a verb to see its counts and sentences in Words.": last on the page, always

#### 6.7.2 Sort menu

- `6.7.2.1` **Most used** (menu item) "Most used": chosen at first
- `6.7.2.2` **Most forms** (menu item) "Most forms": used in the most tenses and persons · *not for one form*
- `6.7.2.3` **A to Z** (menu item) "A–Z": in the language's own alphabetical order

#### 6.7.3 Empty, loading and failed

- `6.7.3.1` **Loading** (message) "Counting your verbs": after a spinner, alone on the page
- `6.7.3.2` **Couldn't load** (message): both messages and Try again, first on the page, as in [6.3.14.3 Couldn't load](#6314-empty-loading-and-failed) and [6.3.14.4 Couldn't refresh](#6314-empty-loading-and-failed)

### 6.8 Your patterns

Fixes that keep coming back in one language, in groups, with an explanation if you ask for one.
Opens from: [6.1 Progress overview](#61-progress-overview), the "Your patterns" row of any language's card; Back from [6.9 One pattern](#69-one-pattern) and [8.1 Settings page](#81-settings-page).
Title in the [3.1 Top bar](#31-top-bar): "Your patterns", with Back. What counts here, and on [6.9 One pattern](#69-one-pattern): fixes you accepted and put back, and rewordings too if Linguize recognises their kind, in the newest 400 saved checks, chat messages included; a text checked again counts once.

#### 6.8.1 Patterns summary

- `6.8.1.1` **Language** (heading): the page's language; "Auto-detect" if it was opened without one, which only happens when the language is changed in a second Linguize window, opened with a popup's [2.1.2.1 Wordmark button](#212-above-the-card)
- `6.8.1.2` **Totals card** (card) · *at least one pattern*
  - `6.8.1.2.1` **Patterns** (figure): the number of groups below, over "patterns"
  - `6.8.1.2.2` **Checks counted** (figure): over "checks counted"; those without a fix count too
  - `6.8.1.2.3` **Since** (text) "Since {date}": the oldest check counted
- `6.8.1.3` **Groups are hints** (text) "Linguize groups the fixes itself, so treat the groups as hints." · *at least one group rests on a guess, not on the change itself*

#### 6.8.2 Recurring

- `6.8.2.1` **Recurring** (heading) "Recurring" · *the whole group: at least one kind of fix seen in 2 different checks or more*
- `6.8.2.2` **Pattern** (row): one for each such kind, most checks first → [6.9 One pattern](#69-one-pattern)
  - `6.8.2.2.1` **Kind of fix** (text): one of [6.9.5 Kinds of fix](#695-kinds-of-fix)
  - `6.8.2.2.2` **Count and trend** (text) "{count}, {trend}": the count as "{n} times in {n} checks", and the trend one of
    - `6.8.2.2.2.1` **Fewer** (text) "seen in fewer recent checks": the share of checks with it is at least 15 points lower in the newer half of the checks than in the older half
    - `6.8.2.2.2.2` **Steady** (text) "about as often lately": less than 15 points either way
    - `6.8.2.2.2.3` **More** (text) "seen in more recent checks": at least 15 points higher
    - `6.8.2.2.2.4` **Too early** (text) "too early for a trend": fewer than 8 checks counted, or fewer than 3 with this fix
  - `6.8.2.2.3` **Over time** (chart): at the row's end, six small red bars: how often it came up in six equal stretches between your first and latest counted check; a stretch with none is a thin grey line. No labels
- `6.8.2.3` **What the trend rests on** (text) "Based only on checks you saved. Different kinds of text can change it too."

#### 6.8.3 Explain my patterns

- `6.8.3.1` **Explain my patterns** (heading) "Explain my patterns" · *the whole group: at least one pattern*
- `6.8.3.2` **Explanation card** (card)
  - `6.8.3.2.1` **Saved explanation** (text): first in the card; one is kept in all, and it shows only in a language that all its checks are in. It is deleted by itself once a check it used is deleted, is no longer among the newest 400, or has its text checked again with a new answer · *one was written*
    - `6.8.3.2.1.1` **Summary** (text): a short text about your patterns, written by the service
    - `6.8.3.2.1.2` **Tips** (text): up to 8, each under the name of its pattern, as in [6.9.5 Kinds of fix](#695-kinds-of-fix)
    - `6.8.3.2.1.3` **Who wrote it** (text) "Written by {service} on {date}, from {n} saved checks.": Google Gemini or OpenAI
    - `6.8.3.2.1.4` **Newer checks** (text) "Newer checks aren't included." · *checks were saved or changed since*
  - `6.8.3.2.2` **Failure** (message): a bold title and, for most, a line below, worded as in [2.6 Check failures](#26-check-failures) without its advice or buttons: no key, key not accepted, model not available, no connection, took too long, usage limit reached, service unavailable or no usable result · *the last try failed, until you leave the page or a check is saved*
  - `6.8.3.2.3` **What is sent** (text) "Sends the groups and a few examples to {service}." · *a key saved, no explanation yet*
  - `6.8.3.2.4` **Explain** (button) "Explain my patterns": asks the service set in [8.2 Service](#82-service) · *a key saved, no explanation yet*. This and Explain again are greyed out while checks load or after they couldn't be loaded
  - `6.8.3.2.5` **Explain again** (button) "Explain again": replaces the explanation · *a key saved, and an explanation*
  - `6.8.3.2.6` **Delete explanation** (button) "Delete explanation": red; deletes it at once, without asking · *a key saved, and an explanation*
  - `6.8.3.2.7` **Working** (message) "Explaining your patterns": after a spinner, in place of What is sent and the buttons; an earlier explanation still shows. Opening a pattern, leaving the page and coming back, turning the phone, or a check saved meanwhile stops it, and nothing is written · *while the service answers*
  - `6.8.3.2.8` **No key** (message) "Add an API key in settings to explain your patterns.": in place of the buttons; an earlier explanation still shows · *no key saved*
  - `6.8.3.2.9` **Open settings** (button) "Open settings" → [8.1 Settings page](#81-settings-page) · *no key saved*

#### 6.8.4 Not grouped

- `6.8.4.1` **Not grouped** (heading) "Not grouped" · *the whole group: at least one such fix*
- `6.8.4.2` **Other fixes** (row) → [6.9 One pattern](#69-one-pattern)
  - `6.8.4.2.1` **How many** (text) "{n} other fixes"
  - `6.8.4.2.2` **What they are** (text) "Seen in only one check, or no rule matched"

#### 6.8.5 How patterns are counted

- `6.8.5.1` **How it's counted** (heading) "How it's counted"
- `6.8.5.2` **What counts** (text) "Only fixes you accepted and put back count. A text checked again counts once, and reused answers don't count."
- `6.8.5.3` **Deleting** (text) "Deleting a check removes it from here, and deletes any explanation that used it."
- `6.8.5.4` **Version and limit** (text) "Analyser {version}. Reads your {n} newest checks at most.": now patterns-v1, and 400

#### 6.8.6 Empty, loading and failed

- `6.8.6.1` **Loading** (message) "Loading your patterns": after a spinner, alone on the page
- `6.8.6.2` **No patterns** (message): in place of the summary, Recurring and Explain my patterns; Not grouped can still show · *no kind of fix seen in 2 checks yet*
  - `6.8.6.2.1` **Title** (text) "No patterns yet"
  - `6.8.6.2.2` **When they show** (text) "Patterns appear once the same kind of fix shows up in 2 saved checks."
- `6.8.6.3` **Couldn't load** (message) "Couldn't load your checks.": alone on the page; if earlier results are kept, below them, just above How it's counted
  - `6.8.6.3.1` **Retry** (button) "Retry"
- `6.8.6.4` **History off** (message) "History is off. New checks aren't saved.": last on the page, in every state · *History off in [8.1 Settings page](#81-settings-page)*

### 6.9 One pattern

One kind of fix, with its count over time and every example.
Opens from: [6.8 Your patterns](#68-your-patterns), a row of Recurring or Not grouped; Back from [7.2 A saved check](#72-a-saved-check).
Title in the [3.1 Top bar](#31-top-bar): the kind's name, as in [6.9.5 Kinds of fix](#695-kinds-of-fix), with Back.

#### 6.9.1 Pattern summary

- `6.9.1.1` **Pattern card** (card)
  - `6.9.1.1.1` **Count** (heading) "{n} times in {n} checks"
  - `6.9.1.1.2` **About** (text): the sentence for this kind, in [6.9.5 Kinds of fix](#695-kinds-of-fix)
  - `6.9.1.1.3` **Over time** (chart): as in [6.8.2.2.3 Over time](#682-recurring), but across the card, with the date of the first counted check under its left end and of the latest under its right · *only if there is more than one counted check*
  - `6.9.1.1.4` **Trend** (text): as in [6.8.2.2.2 Count and trend](#682-recurring), starting with a capital letter
  - `6.9.1.1.5` **Grouped surely** (text) "Grouped by the change itself." · *every example's change shows its kind*
  - `6.9.1.1.6` **Grouped by a guess** (text) "Grouped by Linguize. It can be wrong.": in place of the line above · *at least one was guessed from its words or its saved reason*
- `6.9.1.2` **What the trend rests on** (text) "Based only on checks you saved. Different kinds of text can change it too."

#### 6.9.2 Most common

- `6.9.2.1` **Most common** (heading) "Most common" · *the whole group: at least one change seen more than once*
- `6.9.2.2` **Repeated change** (row): not tappable; up to 5, most frequent first
  - `6.9.2.2.1` **The change** (text) "{before} → {after}": in lower case, whatever you typed, so a change of only capitals looks the same on both sides
  - `6.9.2.2.2` **Nothing there** (text) "(deleted)": in place of a side with no text
  - `6.9.2.2.3` **How often** (text) "{n} times": at the row's end

#### 6.9.3 Examples

- `6.9.3.1` **Examples** (heading) "Examples"
- `6.9.3.2` **Example** (row): every one, newest first → [7.2 A saved check](#72-a-saved-check)
  - `6.9.3.2.1` **Date and source** (text): one line, its parts separated by ",": the check's date, where it came from, then the kind or how it was grouped
    - `6.9.3.2.1.1` **From the chat** (text) "Chat"
    - `6.9.3.2.1.2` **From elsewhere** (text) "Another app": every check not made in the chat
    - `6.9.3.2.1.3` **By the change** (text) "The change itself shows this" · *this example, in a pattern grouped in more than one way; so too the next two*
    - `6.9.3.2.1.4` **By its words** (text) "Linguize's guess from the words"
    - `6.9.3.2.1.5` **By the reason** (text) "Linguize's guess from the saved reason"
  - `6.9.3.2.2` **The change** (text) "{before} → {after}": as you typed it and as fixed; "(deleted)" for a side with no text
  - `6.9.3.2.3` **Reason** (text): the reason saved with the fix, up to 3 lines · *if it has one*

#### 6.9.4 Fixes not grouped

Under "Not grouped" the page has only this: no count, chart, trend or Most common.
- `6.9.4.1` **What they are** (text) "Fixes seen in only one check, or that no rule matched."
- `6.9.4.2` **Examples** (heading) "Examples": rows as in [6.9.3.2 Example](#693-examples), but with the kind's name in the first line where one was recognised, and never how it was grouped · *at least one*

#### 6.9.5 Kinds of fix

The titles this page can have, each with the sentence of its About line. In languages other than Spanish and Catalan, a kind comes only from punctuation, capital letters, accents, a close spelling, or the reason saved with the fix.
- `6.9.5.1` **Written accents** (text) "Written accents"
  - `6.9.5.1.1` **About accents** (text) "Words that needed a written accent, or had one they didn't need."
- `6.9.5.2` **Opening marks** (text) "Opening ¿ and ¡" · *Spanish only*
  - `6.9.5.2.1` **About opening marks** (text) "Spanish questions and exclamations that needed ¿ or ¡ at the start."
- `6.9.5.3` **Capital letters** (text) "Capital letters"
  - `6.9.5.3.1` **About capitals** (text) "Words that needed a capital letter, or didn't."
- `6.9.5.4` **Punctuation** (text) "Punctuation and spacing"
  - `6.9.5.4.1` **About punctuation** (text) "Commas, full stops and spaces."
- `6.9.5.5` **Elision** (text) "Elision (l', d')" · *Catalan only*
  - `6.9.5.5.1` **About elision** (text) "In Catalan, el, la and de shorten before a vowel: l'home, d'acord."
- `6.9.5.6` **Tenir que** (text) "Tenir que instead of haver de" · *Catalan only*
  - `6.9.5.6.1` **About tenir que** (text) "In Catalan, obligation is usually haver de or caldre, not tenir que."
- `6.9.5.7` **Ser and estar** (text) "Ser and estar": from the words in Spanish and Catalan; in other languages only from the saved reason
  - `6.9.5.7.1` **About ser and estar** (text) "One of ser and estar swapped for the other."
- `6.9.5.8` **Por and para** (text) "Por and para": from the words in Spanish; in other languages only from the saved reason
  - `6.9.5.8.1` **About por and para** (text) "Por swapped for para, or para for por."
- `6.9.5.9` **Gender** (text) "Gender agreement"
  - `6.9.5.9.1` **About gender** (text) "Words that needed to match the gender of the noun."
- `6.9.5.10` **Number** (text) "Singular and plural" · *Spanish and Catalan only*
  - `6.9.5.10.1` **About number** (text) "Words that needed to match singular or plural."
- `6.9.5.11` **Agreement** (text) "Agreement": only from the saved reason
  - `6.9.5.11.1` **About agreement** (text) "Words that needed to agree with each other."
- `6.9.5.12` **Articles** (text) "Articles"
  - `6.9.5.12.1` **About articles** (text) "An article added, removed or changed."
- `6.9.5.13` **Prepositions** (text) "Prepositions"
  - `6.9.5.13.1` **About prepositions** (text) "A preposition added, removed or changed."
- `6.9.5.14` **Subjunctive** (text) "Subjunctive": only from the saved reason
  - `6.9.5.14.1` **About the subjunctive** (text) "Verbs that needed the subjunctive, or didn't."
- `6.9.5.15` **Verb forms** (text) "Verb forms": only from the saved reason
  - `6.9.5.15.1` **About verb forms** (text) "Verbs in another tense or form."
- `6.9.5.16` **Spelling** (text) "Spelling"
  - `6.9.5.16.1` **About spelling** (text) "Words spelled almost right."
- `6.9.5.17` **No kind** (text) "Not grouped": the title of the fixes in no pattern

#### 6.9.6 Empty, loading and failed

- `6.9.6.1` **Loading** (message) "Loading your patterns": after a spinner, alone on the page
- `6.9.6.2` **Couldn't load** (message) "Couldn't load your checks.": alone on the page, with a "Retry" button. If earlier results are kept they show, and nothing says the refresh failed
- `6.9.6.3` **Gone** (message) "This pattern isn't in your saved checks anymore.": alone on the page · *such as after its checks were deleted*
- `6.9.6.4` **History off** (message): none; this page doesn't mention it

### 6.10 Translations

How often you needed the translation of a reply in the chat, in one language.
Opens from: [6.1 Progress overview](#61-progress-overview), the "Translations" row of a language's card.
Title in the [3.1 Top bar](#31-top-bar): "Translations", with Back. No [3.2 Language selector](#32-language-selector) here. Nothing on this page can be tapped, and no period or filter can be changed.

#### 6.10.1 Language shown

- `6.10.1.1` **Language** (heading): the name of the language whose card you came from

#### 6.10.2 Summary

- `6.10.2.1` **Summary card** (card)
  - `6.10.2.1.1` **Translations needed** (text): all replies counted so far; measured, never estimated
    - `6.10.2.1.1.1` **Without a percentage** (text) "Translation needed for {n} of {n} replies" · *1 to 9 replies*
    - `6.10.2.1.1.2` **With a percentage** (text) "Translation needed for {n} of {n} replies ({n}%)" · *10 replies or more*
  - `6.10.2.1.2` **Trend** (text): the last 4 weeks against the 4 before
    - `6.10.2.1.2.1` **Down** (text) "{n}% in the last 4 weeks, down from {n}% the 4 weeks before" · *at least 10 percentage points lower*
    - `6.10.2.1.2.2` **Up** (text) "{n}% in the last 4 weeks, up from {n}% the 4 weeks before" · *at least 10 percentage points higher*
    - `6.10.2.1.2.3` **About the same** (text) "{n}% in the last 4 weeks, about the same as the 4 weeks before" · *less than 10 points either way*
    - `6.10.2.1.2.4` **No trend yet** (text) "A trend shows once there are more replies" · *fewer than 20 replies in either 4 weeks*
  - `6.10.2.1.3` **Reassurance** (text) "Needing a translation is part of learning. A new topic or a new partner can raise it for a while."

#### 6.10.3 Last 8 weeks

The whole section shows only if at least one of the 8 weeks has 5 replies or more.
- `6.10.3.1` **Last 8 weeks** (heading) "Last 8 weeks"
- `6.10.3.2` **Share by week** (chart): eight red bars, one a week from Monday, this week last; full height is 100%. A week at 0% is a thin red line; a week with fewer than 5 replies is a thin grey line. No numbers or scale
  - `6.10.3.2.1` **First week** (text): under the left end, the date of that week's Monday: month and day, with the year if it isn't this year
  - `6.10.3.2.2` **This week label** (text) "This week": under the right end
- `6.10.3.3` **Legend** (text) "Share of replies that needed a translation": after a red dot
- `6.10.3.4` **What a bar needs** (text) "A week needs 5 replies for a bar"

#### 6.10.4 How it's counted

- `6.10.4.1` **How it's counted** (heading) "How it's counted": last on the page, in every state
- `6.10.4.2` **What needing means** (text) "A reply needed its translation when the translation stayed on screen for at least 2.5 seconds. A tap and a quick tap back doesn't count."
- `6.10.4.3` **When time counts** (text) "Time counts only while the chat and the reply are on screen. Each reply counts once, however often you tap it."
- `6.10.4.4` **Which replies count** (text) "Only replies you answered count, from this version on. Older replies can't be measured."
- `6.10.4.5` **Percentage and trend** (text) "The percentage shows from 10 replies. The trend compares the last 4 weeks with the 4 before, each with at least 20 replies."
- `6.10.4.6` **Deleting** (text) "Deleting a conversation deletes what was counted for its replies. So does editing a sent message, for the replies it removes."

#### 6.10.5 Empty, loading and failed

In each state the language heading and How it's counted still show.
- `6.10.5.1` **Loading** (message) "Translations": after a small spinner, in place of the summary · *until replies are read*
- `6.10.5.2` **Nothing counted** (message): in place of the summary · *no reply counted in this language*
  - `6.10.5.2.1` **Title** (text) "No replies measured yet"
  - `6.10.5.2.2` **How to start** (text) "Replies in the chat count from this version on. Tap one to see its translation."
- `6.10.5.3` **Couldn't be read** (message): no message of its own; the page shows Nothing counted

### 6.11 Phrasebook

Phrases you kept, by language: ones you starred on a change in [2.2 A check](#22-a-check), [4.5 A message's corrections](#45-a-messages-corrections) or [7.2 A saved check](#72-a-saved-check), and ones you typed here.
Opens from: [6.1 Progress overview](#61-progress-overview), the "Phrasebook" row; Back from [7.2 A saved check](#72-a-saved-check).
Title in the [3.1 Top bar](#31-top-bar): "Phrasebook", with Back. No [3.2 Language selector](#32-language-selector) here: the page shows the language chosen on the tab, or every language under Linguize, and only the group headings say which.

#### 6.11.1 Search and count

- `6.11.1.1` **Search** (field) "Search phrases": the hint inside. Filters as you type, ignoring capitals and accents; every word typed must be in the phrase, the words it replaced or its meaning. No button to clear it, and the text stays if you leave the page and come back while the app is open · *only if there is a phrase saved in the language shown*
- `6.11.1.2` **Phrases saved** (heading) "{n} phrases saved": all in the language shown, whatever the search finds
- `6.11.1.3` **Add phrase** (button) "Add phrase": opens a form in the page, under this line → [6.11.2 Add a phrase](#6112-add-a-phrase) · *hidden while the form is open*

#### 6.11.2 Add a phrase

- `6.11.2.1` **Add card** (card)
  - `6.11.2.1.1` **Phrase** (field) "Phrase": hint "How a native would say it"; up to 300 characters
  - `6.11.2.1.2` **Instead of** (field) "Instead of": hint "What you used to write (optional)"; up to 300 characters
  - `6.11.2.1.3` **Meaning or note** (field) "Meaning or note": hint "In your own language (optional)"
  - `6.11.2.1.4` **Language** (choice) "Language": your languages by name, in the order of [8.5 Languages](#85-languages), then the one now chosen if it isn't among them (it leaves the list once you choose another). Chosen at first: the language shown; under Linguize, that of the first group on the page, or Catalan if no group with a known language comes first
  - `6.11.2.1.5` **Cancel** (button) "Cancel": closes the form and drops what you typed
  - `6.11.2.1.6` **Save phrase** (button) "Save phrase": saves it and closes the form; if the same phrase, replaced words and language are already saved, no second one is added · *greyed out until Phrase has text*

#### 6.11.3 Phrase list

- `6.11.3.1` **Language group** (heading): the language's name, above a card of its phrases, newest first. Catalan, then Spanish, then others in order of their two-letter code; a single group when one language is chosen
- `6.11.3.2` **Other group** (heading) "Other": phrases with no known language, last · *Linguize chosen*
- `6.11.3.3` **Phrase** (row): tap to show its actions, tap again to hide them; only one is open at a time
  - `6.11.3.3.1` **Phrase text** (text): in bold
  - `6.11.3.3.2` **Replaced words** (text) "Instead of '{phrase}'": the words it replaced · *only if there were any*
  - `6.11.3.3.3` **Copy** (icon button "Copy {phrase}"): copies the phrase alone
  - `6.11.3.3.4` **Meaning** (text): the reason the check gave, or the note you typed · *only if there is one*
  - `6.11.3.3.5` **Source and date** (text): these parts, joined by ", "
    - `6.11.3.3.5.1` **Source** (text): "From a fix", "From a rewording" or "Added by you"
    - `6.11.3.3.5.2` **App** (text): the name of the app the text came from · *only if known and still installed*
    - `6.11.3.3.5.3` **Date saved** (text): month and day, with the year if it isn't this year
  - `6.11.3.3.6` **Open check** (button) "Open check" → [7.2 A saved check](#72-a-saved-check) · *row open, and the phrase was starred in [7.2 A saved check](#72-a-saved-check) or [4.5 A message's corrections](#45-a-messages-corrections) for a check saved in History; it stays if that check is deleted later, and then opens [7.2.9.2 Already deleted](#729-empty-loading-and-failed). Not for one starred on a check card or typed here*
  - `6.11.3.3.7` **Delete** (button) "Delete": in red; deletes at once, with no question → [6.11.6 After adding, copying or deleting](#6116-after-adding-copying-or-deleting) · *row open*
- `6.11.3.4` **Swipe left** (gesture): on any phrase; uncovers "Delete" on red and deletes it when let go far enough → [6.11.6 After adding, copying or deleting](#6116-after-adding-copying-or-deleting)

#### 6.11.4 Export

- `6.11.4.1` **Export as text** (row) "Export as text" → [6.11.5 Export sheet](#6115-export-sheet) · *only if there is a phrase saved in the language shown*
  - `6.11.4.1.1` **What it does** (text) "Share every phrase with another app": every phrase in every language, whatever the search or the language shown

#### 6.11.5 Export sheet

- `6.11.5.1` **Share sheet** (sheet) "Export phrasebook": Android's own list of apps; the name is the one the app gives it, which Android may leave out
  - `6.11.5.1.1` **Exported text** (text): starts "Linguize phrasebook"; then for each language its name, or "Other", and each phrase with its replaced words and meaning on lines below. No sources or dates

#### 6.11.6 After adding, copying or deleting

- `6.11.6.1` **Added** (passing message) "Phrase saved"
- `6.11.6.2` **Copied** (passing message) "Copied" · *Android 12 or older; newer versions show their own*
- `6.11.6.3` **Deleted** (passing message) "Phrase deleted": at the bottom, for a few seconds
  - `6.11.6.3.1` **Undo** (button) "Undo": puts the phrase back where it was
- `6.11.6.4` **No app to share with** (passing message): as in [3.4 Passing messages](#34-passing-messages)

#### 6.11.7 Empty, loading and failed

- `6.11.7.1` **Nothing saved** (message): under "{n} phrases saved" (at 0) and Add phrase; no search or export · *no phrase in the language shown, even if there are some in others*
  - `6.11.7.1.1` **Title** (text) "No phrases yet"
  - `6.11.7.1.2` **How to start** (text) "Tap the star on a fix or rewording to save it."
- `6.11.7.2` **No match** (message) "No phrases match": in place of the list; export stays · *the search finds nothing*
- `6.11.7.3` **Loading** (message): none; the page is blank under its title until phrases are read
- `6.11.7.4` **Couldn't load** (message) "Couldn't load your phrases. Try again.": the only thing on the page
- `6.11.7.5` **Couldn't save** (message) "Couldn't save this phrase. Your changes are still here.": at the top of the page; the form stays open as it was, and there is no Retry
- `6.11.7.6` **Couldn't delete** (message) "Couldn't delete this phrase. Try again.": at the top of the page; the phrase stays in the list
- `6.11.7.7` **Couldn't undo** (message) "Couldn't restore this phrase. Try again.": at the top of the page
- `6.11.7.8` **Retry** (button) "Retry": under each of these messages but Couldn't save; tries the same thing again

## 7 History

### 7.1 History list

Every message and check you kept, one row each, newest first.
Opens from: [3.3 Bottom bar](#33-bottom-bar) "History"; the app itself, when [8.15 Start on](#815-start-on) is set to History; Back from [7.2 A saved check](#72-a-saved-check).

#### 7.1.1 Top and bottom

- `7.1.1.1` **Top bar** (text): as in [3.1 Top bar](#31-top-bar) on a tab: the wordmark, the language selector and Settings. The page has no title of its own; its name is only in the bottom bar
- `7.1.1.2` **Bottom bar** (menu): as in [3.3 Bottom bar](#33-bottom-bar), with History chosen
- `7.1.1.3` **What is listed** (text): chat messages you sent, checks put back in another app with at least one change, and checks you closed with "Save" ([2.2.6.3 Save or Close](#226-accepted-changes)). A check that was closed, copied or failed without that is not listed, nor is a check of copied text whose accepted changes went to the clipboard. Checks made in Notes are never saved
- `7.1.1.4` **Language selector's effect** (text): the list follows the [3.2 Language selector](#32-language-selector): every language under Linguize, else only messages in the chosen language. A message whose language is unknown is listed only under Linguize

#### 7.1.2 History off card

- `7.1.2.1` **History is off** (message) "History is off. New checks aren't saved.": the first thing on the page; what was saved before stays listed under it · *only when History is off in Settings*
  - `7.1.2.1.1` **Open settings** (button) "Open settings" → [8.1 Settings page](#81-settings-page)

#### 7.1.3 Source filter

- `7.1.3.1` **Source** (menu): shows the chosen source's name with a small arrow, down when closed and up when open · *only when the messages in the chosen language come from two or more sources, or a source is chosen*
  - `7.1.3.1.1` **All sources** (choice) "All sources": first, and chosen at first
  - `7.1.3.1.2` **An app** (choice): one for each app with messages in the chosen language, by name, or by its technical name if it isn't installed; the app of the newest message first
  - `7.1.3.1.3` **Chat** (choice) "Chat": last · *only when there are chat messages in the chosen language, or it is the chosen one*
  - `7.1.3.1.4` **Tick** (icon): beside the chosen one

#### 7.1.4 Messages by day

- `7.1.4.1` **Day** (heading): one above each day's messages, by the day the check started
  - `7.1.4.1.1` **Today** (text) "Today"
  - `7.1.4.1.2` **Yesterday** (text) "Yesterday"
  - `7.1.4.1.3` **Older day** (text): the short date as the phone writes it, month and day; with the year when it isn't this year
- `7.1.4.2` **Day's card** (card): one card a day, with a thin line between rows
  - `7.1.4.2.1` **Message** (row): the same row for every source → [7.2 A saved check](#72-a-saved-check)
    - `7.1.4.2.1.1` **First line** (text): small and grey; its parts joined by ", "
      - `7.1.4.2.1.1.1` **Time** (text): when the check started, in 12 or 24 hours as the phone is set
      - `7.1.4.2.1.1.2` **Source** (text): nothing when the app isn't known or isn't installed any more
        - `7.1.4.2.1.1.2.1` **App name** (text): the app the text was in, by its own name
        - `7.1.4.2.1.1.2.2` **Chat with title** (text) "Chat · {conversation title}": a chat message; who you chat with stands in when the conversation has no title
        - `7.1.4.2.1.1.2.3` **Chat** (text) "Chat": a chat message whose conversation was deleted, or has neither title nor partner
      - `7.1.4.2.1.1.3` **Language** (text) · *only when the language selector is on Linguize*
        - `7.1.4.2.1.1.3.1` **Found by itself** (text) "{language} (auto-detected)": nobody asked for a language
        - `7.1.4.2.1.1.3.2` **Asked for** (text): only the language's name: it was checked as that language
        - `7.1.4.2.1.1.3.3` **Not known** (text) "Language unknown"
    - `7.1.4.2.1.2` **Your text** (text): the first line that isn't empty of what you wrote, before changes; up to two lines, then cut with dots
    - `7.1.4.2.1.3` **What came of it** (text): small and grey; the first of these that fits
      - `7.1.4.2.1.3.1` **Meaning unclear** (text) "Meaning unclear" · *only when you had accepted changes, checked again on the same card and that last check came back unclear*
      - `7.1.4.2.1.3.2` **Wrong language** (text) "Wrong language" · *the same, when the last check found another language than the one asked for*
      - `7.1.4.2.1.3.3` **No changes** (text) "No changes offered" · *the check suggested nothing*
      - `7.1.4.2.1.3.4` **No result** (text) "No result" · *no suggestions and no readable result on record: an old or damaged record*
      - `7.1.4.2.1.3.5` **Counts** (text): those that aren't zero, in this order, joined by ", "
        - `7.1.4.2.1.3.5.1` **Fixes** (text) "{n} fix" or "{n} fixes"
        - `7.1.4.2.1.3.5.2` **Rewordings** (text) "{n} rewording" or "{n} rewordings"
        - `7.1.4.2.1.3.5.3` **Accepted** (text) "{n} accepted" · *only when at least one was accepted*
    - `7.1.4.2.1.4` **Swipe to delete** (gesture): swiping the row toward its start (left) uncovers red with "Delete" in white. Letting go past the point deletes it at once, without a question. For a chat message only the History record goes; the conversation keeps the message

#### 7.1.5 End of the list

- `7.1.5.1` **More checks** (text): 25 load at a time; the next ones load by themselves when you come within 5 rows of the end
- `7.1.5.2` **Load more** (button) "Load more checks": at the bottom of the last card, usually gone before you reach it · *only while there are more and none are loading*
- `7.1.5.3` **Loading more** (icon "Loading checks"): a turning circle in the button's place
- `7.1.5.4` **Couldn't load more** (message) "Couldn't load your checks.": in the button's place, under the rows already loaded
  - `7.1.5.4.1` **Try again** (button) "Retry"

#### 7.1.6 Export and Delete all

- `7.1.6.1` **Data card** (card): last on the page, also under an empty or failed list; about every check in every language and from every source, whatever is chosen above · *only when at least one check is saved*
  - `7.1.6.1.1` **Export** (row) "Export": writes all history to a file, then opens Android's share sheet → [7.1.7 Export share sheet](#717-export-share-sheet)
    - `7.1.6.1.1.1` **What it makes** (text) "A JSON Lines file, to share with another app"
    - `7.1.6.1.1.2` **Writing it** (text) "Exporting…": in place of the line above, with the row greyed and not tappable, while the file is written
  - `7.1.6.1.2` **Delete all** (row) "Delete all": in red → [7.1.8 Delete all dialog](#718-delete-all-dialog)
    - `7.1.6.1.2.1` **What it does** (text) "Deletes every saved check from this phone": in grey
- `7.1.6.2` **How many** (text) "{n} check since {date}" or "{n} checks since {date}": under the card; the date of the oldest one, short, with the year when it isn't this year

#### 7.1.7 Export share sheet

- `7.1.7.1` **Share sheet** (sheet) "Export history": Android's own, to pick the app that gets the file. The file is named linguize-history with the date, and is deleted from the phone about 5 minutes later. It doesn't open if you left History and came back more than 10 seconds after the file was ready
- `7.1.7.2` **Export failed** (passing message) "Couldn't export history. Try again."

#### 7.1.8 Delete all dialog

- `7.1.8.1` **Delete all checks** (dialog) "Delete all checks?"
  - `7.1.8.1.1` **What it does** (text) "This deletes all saved history from this phone. It can't be undone."
  - `7.1.8.1.2` **Cancel** (button) "Cancel": closes it; so does a tap outside
  - `7.1.8.1.3` **Delete** (button) "Delete": in red; deletes every check and any exported file, with no Undo

#### 7.1.9 After deleting one check

- `7.1.9.1` **Check deleted** (passing message) "Check deleted": at the bottom for a few seconds; the check is really deleted when it goes. Deleting another replaces it
  - `7.1.9.1.1` **Undo** (button) "Undo": puts the row back
- `7.1.9.2` **Deletion incomplete** (passing message) "Deletion incomplete": stays until you tap; the row stays hidden meanwhile · *only when the phone couldn't finish deleting*
  - `7.1.9.2.1` **Retry** (button) "Retry": tries every unfinished deletion again

#### 7.1.10 Empty, loading and failed

- `7.1.10.1` **Loading** (icon "Loading checks"): a turning circle, while the first checks load; under the [7.1.2 History off card](#712-history-off-card) if that shows, and above Export and Delete all once the number of checks is known
- `7.1.10.2` **Couldn't load** (message) "Couldn't load your checks." · *nothing could be loaded at all*
  - `7.1.10.2.1` **Try again** (button) "Retry"
- `7.1.10.3` **Nothing saved yet** (message) "Chat messages and checks you put back in other apps appear here.": in a card, with no filter and no Export or Delete all · *only when History is on*
- `7.1.10.4` **Nothing saved, History off** (message): only the [7.1.2 History off card](#712-history-off-card)
- `7.1.10.5` **Nothing for the choice** (message): in a card, under the source filter if that shows; Export and Delete all stay below
  - `7.1.10.5.1` **From an app** (text) "No messages from {app} yet." · *an app is chosen, under Linguize*
  - `7.1.10.5.2` **From Chat** (text) "No chat messages yet." · *Chat is chosen, under Linguize*
  - `7.1.10.5.3` **App and language** (text) "No messages from {app} in {language} yet."
  - `7.1.10.5.4` **Chat and language** (text) "No chat messages in {language} yet."
  - `7.1.10.5.5` **In a language** (text) "No messages in {language} yet." · *All sources, and the language selector on one language*

### 7.2 A saved check

A read-only record of one check: what you wrote, what went back, and what was suggested.
Opens from: [7.1 History list](#71-history-list) a message; [6.11 Phrasebook](#611-phrasebook) a phrase; [6.9 One pattern](#69-one-pattern) an example; [6.4 A word](#64-a-word) a message.

#### 7.2.1 Top

- `7.2.1.1` **Top bar** (text) "Saved check": the page's title, with Back as in [3.1 Top bar](#31-top-bar); no language selector, Settings or bottom bar
- `7.2.1.2` **Read only** (text): nothing here can be accepted, skipped, undone, copied with a button, clarified or checked again
- `7.2.1.3` **When** (heading): the day and time the check started
  - `7.2.1.3.1` **Today** (text) "Today, {time}"
  - `7.2.1.3.2` **Yesterday** (text) "Yesterday, {time}"
  - `7.2.1.3.3` **Older** (text) "{date}, {time}": the short date, with the year when it isn't this year

#### 7.2.2 Details card

- `7.2.2.1` **Source** (row): the app's name, or Chat with the conversation's title, worded as in [7.1 History list](#71-history-list); when the source isn't known, the language lines take its place
  - `7.2.2.1.1` **Target language** (text) "Target language: {language}": the language as in [7.1 History list](#71-history-list), with auto-detected after it, or unknown
  - `7.2.2.1.2` **Detected language** (text) "Detected language: {language}" · *only when the language found isn't the target language*
  - `7.2.2.1.3` **Time spent** (text): one line, with the times written as in [6.2 Time spent](#62-time-spent) · *not until it has been read*
    - `7.2.2.1.3.1` **Chat message** (text) "Writing {time}, reviewing {time}": both measured
    - `7.2.2.1.3.2` **Another app** (text) "Writing about {time} (estimated), reviewing {time}"
    - `7.2.2.1.3.3` **Older check** (text) "Writing about {time} (estimated), review not timed": saved before times were kept
- `7.2.2.2` **Open conversation** (row) "Open conversation": moves to the Chat tab, so Back from there goes to [4.1 Conversations](#41-conversations), not here · *only for a chat message whose conversation still exists* → [4.3 A conversation](#43-a-conversation)

#### 7.2.3 Before and After

- `7.2.3.1` **Before** (heading) "Before"
- `7.2.3.2` **What you wrote** (card): your text exactly as written, on a grey panel; can be selected
  - `7.2.3.2.1` **Couldn't check** (text) "Couldn't check: {reason}": under the text, with a reason from [2.6 Check failures](#26-check-failures) · *only when you had accepted changes and a later check on the same card failed; the row in History shows the earlier counts*
  - `7.2.3.2.2` **Meaning unclear** (text) "Meaning unclear" · *only when that later check came back unclear*
  - `7.2.3.2.3` **Wrong language** (text) "Wrong language" · *only when that later check found another language*
- `7.2.3.3` **After** (heading) "After"
- `7.2.3.4` **What went back** (card): the text that was put back in the app or sent, on a grey panel; can be selected
  - `7.2.3.4.1` **Left as written** (text) "Left as written": under the text, which is the same as Before · *only when you closed the check with "Save" ([2.2.6.3 Save or Close](#226-accepted-changes))*

#### 7.2.4 Suggestions

- `7.2.4.1` **Suggestions** (heading) "Suggestions"
- `7.2.4.2` **Suggestions card** (card): the text as written with every suggestion in place, taken or not, of the last check on the card that could judge the text; a later one that failed, or came back unclear or in another language, doesn't replace them
  - `7.2.4.2.1` **A change** (text): the old words struck through in grey, then the new words; a space or line break that was changed is shown in words
    - `7.2.4.2.1.1` **Fix underline** (figure): a solid red line under a fix
    - `7.2.4.2.1.2` **Rewording underline** (figure): a dotted grey line under a rewording
    - `7.2.4.2.1.3` **Tap a change** (gesture): tints it and opens its explanation under the text; another tap closes it; one open at a time, none at first → [7.2.5 Saved change explanation](#725-saved-change-explanation)
  - `7.2.4.2.2` **Two texts** (text): the fixes and the rewordings each in a text of their own, one under the other · *only when a fix and a rewording overlap*
    - `7.2.4.2.2.1` **Fixes heading** (heading) "{n} fix" or "{n} fixes": in red
    - `7.2.4.2.2.2` **Rewordings heading** (heading) "{n} rewording" or "{n} rewordings": in grey
- `7.2.4.3` **Suggestions as rows** (card): in place of the marked text, one row for each suggestion · *only when the saved places no longer fit the text (an old or damaged record)*
  - `7.2.4.3.1` **Suggestion** (row): with a small arrow; opens the explanation under it, without repeating the change; several can be open
    - `7.2.4.3.1.1` **The change** (text) "{old words} → {new words}", "Add {new words}" or "Remove {old words}"
    - `7.2.4.3.1.2` **What became of it** (text): as in [7.2.5 Saved change explanation](#725-saved-change-explanation)
- `7.2.4.4` **No suggestions** (message) "No suggestion details available.": in place of the text · *the check suggested nothing*

#### 7.2.5 Saved change explanation

- `7.2.5.1` **Explanation** (card): a grey panel with a red line on its left edge, for fixes and rewordings alike; as in [2.2 A check](#22-a-check), without Accept, Skip, the typing field and Clarify
  - `7.2.5.1.1` **The change** (text) "{old words} → {new words}", "Add {new words}" or "Remove {old words}": when there are both, the old words are struck through and the new ones bold
  - `7.2.5.1.2` **What became of it** (text): only a saved check has this line
    - `7.2.5.1.2.1` **Accepted** (text) "Accepted"
    - `7.2.5.1.2.2` **Not accepted** (text) "Not accepted": ignored, or accepted and then undone
    - `7.2.5.1.2.3` **Copied** (text) "Copied": not accepted, but in a version you copied
    - `7.2.5.1.2.4` **Covered** (text) "Covered by a rewording": a fix inside a rewording you accepted or copied
  - `7.2.5.1.3` **Words around it** (text): the words on both sides, up to two lines · *only for a change that is hard to see, such as a space*
  - `7.2.5.1.4` **Reason** (text): why it was suggested
  - `7.2.5.1.5` **No reason** (text) "No explanation recorded.": in place of the reason when none was saved
  - `7.2.5.1.6` **Phrasebook star** (icon button "Save {new words} in Phrasebook"): as in [2.2 A check](#22-a-check); saves the new words to the [6.11 Phrasebook](#611-phrasebook) or takes them out · *only when the new words have a letter and are at most 300 characters*
  - `7.2.5.1.7` **Impact and Confidence** (figure) "Impact" and "Confidence": two meters of three steps, as in [2.2 A check](#22-a-check) · *only when they were saved*
  - `7.2.5.1.8` **Teach me** (link) "Teach me": opens a lesson in place, as in [2.5 Teach me](#25-teach-me) · *more than spacing changes; in the marked text even when no explanation was saved, in the rows only when one was*
  - `7.2.5.1.9` **Assumption** (text) "Assumed you meant: {reading}": one line for each open assumption the change rested on; not tappable

#### 7.2.6 Saved meaning

- `7.2.6.1` **Meaning** (card): as in [2.4 Meaning](#24-meaning), under the suggestions; closed at first; a tap on its head opens and closes it · *only when the result can still be read and says something about the meaning*
  - `7.2.6.1.1` **Closed** (text): the meaning in up to two lines, how it lands in one line, and how many assumptions were left open
  - `7.2.6.1.2` **Open** (text): the full meaning, your clarification if you gave one, the assumptions with any answers you gave, and how it lands with its scales and notes
  - `7.2.6.1.3` **What it lacks** (text): nothing can be clarified, answered, changed or removed, and the other readings of an assumption aren't offered

#### 7.2.7 Delete

- `7.2.7.1` **Delete this check** (row) "Delete this check": in red, last on the page → [7.2.8 Delete this check dialog](#728-delete-this-check-dialog)
  - `7.2.7.1.1` **What it does** (text) "Removes it from this phone"
- `7.2.7.2` **Deleting** (row) "Deleting…": in place of the row's name; greyed and not tappable. When done, the page closes by itself, with no message and no Undo

#### 7.2.8 Delete this check dialog

- `7.2.8.1` **Delete the check** (dialog) "Delete this check?"
  - `7.2.8.1.1` **What it does** (text) "It will be deleted from this phone. This can't be undone."
  - `7.2.8.1.2` **Cancel** (button) "Cancel": closes it; so does a tap outside
  - `7.2.8.1.3` **Delete** (button) "Delete": in red

#### 7.2.9 Empty, loading and failed

- `7.2.9.1` **Loading** (icon "Loading checks"): a turning circle
- `7.2.9.2` **Already deleted** (message) "This check was deleted.": in place of everything else
- `7.2.9.3` **Couldn't load** (message) "Couldn't load your checks."
  - `7.2.9.3.1` **Try again** (button) "Retry"
- `7.2.9.4` **Couldn't delete** (message) "Couldn't delete this check. Try deleting it again.": in red above the delete row; what you see of the check stays

## 8 Settings

### 8.1 Settings page

Every setting, in groups; each row shows its current value under its name.
Opens from: [3.1 Top bar](#31-top-bar) the Settings icon on Chat, Notes, Progress and History; the Open settings button of [7.1 History list](#71-history-list), [6.8 Your patterns](#68-your-patterns), [4.1 Conversations](#41-conversations), [4.3 A conversation](#43-a-conversation), [5.2 A note](#52-a-note) and [2.6 Check failures](#26-check-failures); Back from every page below.

#### 8.1.1 Top

- `8.1.1.1` **Top bar** (text) "Settings": the page's title, with Back as in [3.1 Top bar](#31-top-bar); no language selector or bottom bar
- `8.1.1.2` **Back's effect** (text): going back to a page with an open check card checks again if that check had failed or a setting it depends on changed

#### 8.1.2 Model group

- `8.1.2.1` **Group name** (heading) "Model"
- `8.1.2.2` **Saved key** (row) "API key": not tappable itself · *only when a key is saved for the chosen service*
  - `8.1.2.2.1` **Its last letters** (text) "Saved, ends in {last 4 characters}"
  - `8.1.2.2.2` **Delete key** (button) "Delete key": in red; deletes it at once, without a question or Undo
- `8.1.2.3` **Service** (row) "Service" → [8.2 Service](#82-service)
  - `8.1.2.3.1` **Chosen service** (text) "Google Gemini" or "OpenAI"
- `8.1.2.4` **Key entry** (field) "{service} API key": the label above an empty field · *only when no key is saved for the chosen service, or it can't be read*
  - `8.1.2.4.1` **Hint in the field** (text) "Paste key"
  - `8.1.2.4.2` **What you type** (text): shown as dots
  - `8.1.2.4.3` **Note** (text): under the field
    - `8.1.2.4.3.1` **Privacy** (text) "Saved only on this phone, and sent only to {service}."
    - `8.1.2.4.3.2` **Couldn't save** (message) "This phone couldn't save the key. Try again.": the field gets a red edge and keeps what you typed
    - `8.1.2.4.3.3` **Can't be read** (message) "This phone can no longer read the saved key. Paste it again.": the field gets a red edge
  - `8.1.2.4.4` **Save** (button) "Save": greyed while the field is empty; then saves the key, loads the models and tests the connection by itself
  - `8.1.2.4.5` **Get a key** (button) "Get a key": opens the service's key page in the browser: Google AI Studio or the OpenAI platform
  - `8.1.2.4.6` **Delete key** (button) "Delete key": in red · *only when the saved key can't be read*
- `8.1.2.5` **Model** (row) "Model" → [8.3 Model](#83-model)
  - `8.1.2.5.1` **Chosen model** (text): with a key, the model's technical name, or "{model} (recommended)"
  - `8.1.2.5.2` **Without a key** (text) "{model}, more once a key is saved"
- `8.1.2.6` **Connection** (row) "Connection": not tappable itself · *only when a key is saved*
  - `8.1.2.6.1` **Not tested** (text) "Not tested yet": after you change to a service whose key is saved, and each time the app is opened after being closed
  - `8.1.2.6.2` **Testing** (text) "Testing…"
  - `8.1.2.6.3` **Works** (text) "Works · {seconds} s": how long the test check took, to a tenth of a second
  - `8.1.2.6.4` **Didn't work** (text) "Didn't work: {reason}": in red; a reason from [2.6 Check failures](#26-check-failures). Under it, when there are any, the app's explanation from there and the service's own words
  - `8.1.2.6.5` **Test** (button) "Test": sends a short check; greyed while testing. It also runs by itself when a key is saved or a model is picked

#### 8.1.3 Checking group

- `8.1.3.1` **Group name** (heading) "Checking"
- `8.1.3.2` **What to suggest** (row) "What to suggest" → [8.4 What to suggest](#84-what-to-suggest)
  - `8.1.3.2.1` **Chosen** (text) "Fixes and rewordings", "Fixes only" or "Rewordings only"
- `8.1.3.3` **Type to accept** (switch) "Type to accept": off at first; what it does on the card is in [2.3 Type to accept](#23-type-to-accept)
  - `8.1.3.3.1` **What it does** (text) "Type each change yourself to accept it, so you learn it"
  - `8.1.3.3.2` **Vibrate** (switch) "Vibrate when correct": on at first · *only while Type to accept is on*
  - `8.1.3.3.3` **Sound** (switch) "Sound when correct": off at first · *only while Type to accept is on*
    - `8.1.3.3.3.1` **When it's silent** (text) "Not when your phone is on silent or vibrate"

#### 8.1.4 Writing preferences group

- `8.1.4.1` **Group name** (heading) "Writing preferences"
- `8.1.4.2` **Languages** (row) "Languages": in a card of its own → [8.5 Languages](#85-languages)
  - `8.1.4.2.1` **Yours** (text): your languages by their Linguize names, in your order, joined by ", "; at first "Catalanize" and "Castilianize"
- `8.1.4.3` **Writing in** (row) "Writing in": first of a card of three → [8.6 Writing in](#86-writing-in)
  - `8.1.4.3.1` **Chosen language** (text): its name; your first language at first, and again each time the app is opened after being closed
- `8.1.4.4` **Register** (row) "Register": for the language in Writing in → [8.7 Register](#87-register)
  - `8.1.4.4.1` **Chosen register** (text) "Casual", "Everyday" or "Formal"
- `8.1.4.5` **Punctuation** (row) "Punctuation": for the language in Writing in → [8.8 Punctuation](#88-punctuation)
  - `8.1.4.5.1` **Chosen level** (text) "Strict", "Moderate" or "Casual"
- `8.1.4.6` **Per-app voice** (row) "Per-app voice": in a card of its own → [8.9 Per-app voice](#89-per-app-voice)
  - `8.1.4.6.1` **No rules** (text) "Same settings in every app"
  - `8.1.4.6.2` **With rules** (text) "{n} app has its own rule" or "{n} apps have their own rules"

#### 8.1.5 About you group

- `8.1.5.1` **Group name** (heading) "About you"
- `8.1.5.2` **What Linguize knows** (row) "What Linguize knows": no second line until the notes have been read → [8.11 What Linguize knows](#811-what-linguize-knows)
  - `8.1.5.2.1` **Off** (text) "Off": even when notes are kept
  - `8.1.5.2.2` **No notes** (text) "Nothing yet"
  - `8.1.5.2.3` **Number of notes** (text) "{n} note" or "{n} notes"

#### 8.1.6 In other apps group

- `8.1.6.1` **Group name** (heading) "In other apps"
- `8.1.6.2` **Show in selection menu** (row) "Show in selection menu" → [8.12 Show in selection menu](#812-show-in-selection-menu)
  - `8.1.6.2.1` **Entries on** (text) "Linguize", "Catalanize" and "Castilianize": those that are on, in this order, joined by ", "; only the first at first
- `8.1.6.3` **Accessibility button** (row) "Accessibility button" → [8.13 Accessibility button setup](#813-accessibility-button-setup)
  - `8.1.6.3.1` **What it's for** (text) "For apps like Telegram that hide other apps' entries": the same whether the button is on or off
- `8.1.6.4` **Position** (row) "Position" → [8.14 Position](#814-position)
  - `8.1.6.4.1` **Chosen position** (text) "Bottom", "Middle" or "Top"

#### 8.1.7 App group

- `8.1.7.1` **Group name** (heading) "App"
- `8.1.7.2` **Start on** (row) "Start on" → [8.15 Start on](#815-start-on)
  - `8.1.7.2.1` **Chosen tab** (text) "Chat", "Notes", "Progress" or "History"

#### 8.1.8 History group

- `8.1.8.1` **Group name** (heading) "History"
- `8.1.8.2` **Save in History** (switch) "Save applied changes in History": on at first. Export and Delete all are on [7.1 History list](#71-history-list), not here
  - `8.1.8.2.1` **On** (text) "Saved on this phone after changes are applied"
  - `8.1.8.2.2` **Off** (text) "New checks aren't saved. Saved ones stay until you delete them."

#### 8.1.9 About group

- `8.1.9.1` **Group name** (heading) "About"
- `8.1.9.2` **Open-source notices** (row) "Open-source notices" → [8.16 Open-source notices](#816-open-source-notices)
  - `8.1.9.2.1` **What is in it** (text) "Language names, flags and word lists"

#### 8.1.10 Empty, loading and failed

- `8.1.10.1` **Settings loading** (text): the page is empty under its title for the moment it takes to read the settings
- `8.1.10.2` **Nothing can open it** (passing message) "Couldn't open that. No app can handle it.": after a button that leaves the app, here and on every page of this part

### 8.2 Service

Whose AI does the checking.
Opens from: [8.1 Settings page](#81-settings-page) "Service".

#### 8.2.1 Choices

- `8.2.1.1` **Top bar** (text) "Service": the page's title, with Back
- `8.2.1.2` **Google Gemini** (choice) "Google Gemini": chosen at first
  - `8.2.1.2.1` **What it needs** (text) "Needs a Gemini API key from Google AI Studio."
- `8.2.1.3` **OpenAI** (choice) "OpenAI"
  - `8.2.1.3.1` **What it needs** (text) "Needs an OpenAI API key."
- `8.2.1.4` **Kept apart** (text): each service keeps its own key and chosen model. The key is entered on [8.1 Settings page](#81-settings-page), not here

### 8.3 Model

Which of the service's models does the checking.
Opens from: [8.1 Settings page](#81-settings-page) "Model".

#### 8.3.1 Choices

- `8.3.1.1` **Top bar** (text) "Model": the page's title, with Back
- `8.3.1.2` **Recommended model** (choice) "{model} (recommended)": first, and chosen at first; gemini-3.5-flash-lite for Google Gemini, gpt-6.1-sol for OpenAI
- `8.3.1.3` **Other model** (choice): one for each other model your key can use, by its technical name, newest version first · *only once the list has loaded*
- `8.3.1.4` **What a tap does** (text): chooses it and, when a key is saved, tests the connection; the result shows only on [8.1 Settings page](#81-settings-page)

#### 8.3.2 Under the choices

- `8.3.2.1` **Note** (text) "Models your {service} key can use. The recommended one is the fastest and cheapest that checks well.": also shown when no key is saved
- `8.3.2.2` **Refresh** (button) "Refresh models": loads the list again; greyed while loading · *only when a key is saved*

#### 8.3.3 Empty, loading and failed

- `8.3.3.1` **Loading** (message) "Loading the models your {service} key can use…": in place of the note; only the recommended model can be chosen
- `8.3.3.2` **Couldn't load** (message) "Couldn't load the models your {service} key can use. The recommended one still works.": in place of the note
  - `8.3.3.2.1` **Try again** (button) "Retry": in place of Refresh
- `8.3.3.3` **Your model isn't listed** (text): no choice is marked while the model you chose before isn't in the list
- `8.3.3.4` **No key** (text): only the recommended model, with the note and no button

### 8.4 What to suggest

Whether checks suggest fixes, rewordings or both.
Opens from: [8.1 Settings page](#81-settings-page) "What to suggest".

#### 8.4.1 Choices

- `8.4.1.1` **Top bar** (text) "What to suggest": the page's title, with Back
- `8.4.1.2` **Both** (choice) "Fixes and rewordings": chosen at first
  - `8.4.1.2.1` **What they are** (text) "Fixes correct mistakes. Rewordings make it sound more natural."
- `8.4.1.3` **Fixes** (choice) "Fixes only": no second line
- `8.4.1.4` **Rewordings** (choice) "Rewordings only": no second line

### 8.5 Languages

Choose the languages you write in, and their order.
Opens from: [8.1 Settings page](#81-settings-page) "Languages"; [3.2 Language selector](#32-language-selector) "Add languages…".

#### 8.5.1 Search

- `8.5.1.1` **Top bar** (text) "Languages": the page's title, with Back
- `8.5.1.2` **Search** (field) "Search languages": the words are the hint in the empty field. Finds a language by its code, English name, own name, Linguize name or another name for it, with or without accents
- `8.5.1.3` **Note** (text) "Checked languages appear in the selector at the top. Unchecking one keeps everything saved in it." · *only while the search is empty*

#### 8.5.2 Your languages

- `8.5.2.1` **Your languages** (heading) "Your languages" · *only while the search is empty*
- `8.5.2.2` **Your language** (checkbox): checked; one row each in your order, which is also the order in the [3.2 Language selector](#32-language-selector). At first Catalan, then Spanish. Each row looks as under Every language
  - `8.5.2.2.1` **Move up** (icon button "Move {Linguize name} up"): an arrow up; moves it one place up · *on every row but the first*

#### 8.5.3 Suggested

- `8.5.3.1` **Suggested** (heading) "Suggested" · *only while the search is empty, and only when your last 200 messages in History have a language you haven't added*
- `8.5.3.2` **Why** (text) "You've written in these before."
- `8.5.3.3` **Suggested language** (checkbox): one row each, the most used first

#### 8.5.4 Every language

- `8.5.4.1` **Every language** (heading) "Every language" · *only while the search is empty*
- `8.5.4.2` **Language** (checkbox): 183 rows, A to Z by English name, your languages and the suggested ones again among them
  - `8.5.4.2.1` **Flag** (icon): round, of the language's country, region or people; Spain's for Spanish and Catalonia's for Catalan. Arabic, Esperanto, Ido, Interlingua, Interlingue, Latin, Marathi, Volapük and Yiddish have a flag of the language itself. Ten languages have a drawn emblem instead: Avestan, Church Slavic, Cree, Fula, Inuktitut, Inupiaq, Navajo, Ojibwa, Ossetic and Pali
  - `8.5.4.2.2` **Linguize name** (text): large
  - `8.5.4.2.3` **What it means** (text): grey; the English name, then the language's own name, joined by ", "; the own name is left out when it is the same as the English one
  - `8.5.4.2.4` **Box** (checkbox): checking adds the language at once, at the end of yours; unchecking takes it off at once and deletes nothing
- `8.5.4.3` **All 183 languages** (text): in the table [Every language](#every-language), at the end

#### 8.5.5 Search results

- `8.5.5.1` **Found languages** (checkbox): the same rows in one card without a heading, checked if they are yours, without the arrow; first an exact code, then names with a word that starts with the search, then the others, each A to Z · *only while there is something in the search*

#### 8.5.6 Messages

- `8.5.6.1` **Your only language** (passing message) "{Linguize name} is your only language. Check another one first.": when you uncheck the last one; it stays checked
- `8.5.6.2` **Too many** (passing message) "You can have up to {n} languages. Uncheck one first.": the number is 24; the box stays empty

#### 8.5.7 Empty, loading and failed

- `8.5.7.1` **Nothing found** (message) "No language matches '{search}'"

### 8.6 Writing in

Which of your languages the Register and Punctuation settings are for.
Opens from: [8.1 Settings page](#81-settings-page) "Writing in".

#### 8.6.1 Choices

- `8.6.1.1` **Top bar** (text) "Writing in": the page's title, with Back
- `8.6.1.2` **A language** (choice): one for each of your languages, by name, in the order of [8.5 Languages](#85-languages); the first is chosen at first, and again each time the app is opened after being closed
  - `8.6.1.2.1` **When chosen** (text) "Register and punctuation below apply to {language}.": the two rows it means are under Writing in on [8.1 Settings page](#81-settings-page), not on this page
  - `8.6.1.2.2` **When not chosen** (text) "Switch to set a separate profile for {language}."
- `8.6.1.3` **What it changes** (text): only which language's Register and Punctuation you see and set; not the language of a check

### 8.7 Register

How formal suggestions should be, in the language chosen in Writing in.
Opens from: [8.1 Settings page](#81-settings-page) "Register".

#### 8.7.1 Choices

- `8.7.1.1` **Top bar** (text) "Register": the page's title, with Back; the page doesn't say which language it is for
- `8.7.1.2` **Casual** (choice) "Casual"
  - `8.7.1.2.1` **What it means** (text) "Ordinary chat, familiar expressions kept."
- `8.7.1.3` **Everyday** (choice) "Everyday": chosen at first
  - `8.7.1.3.1` **What it means** (text) "Neutral everyday writing."
- `8.7.1.4` **Formal** (choice) "Formal"
  - `8.7.1.4.1` **What it means** (text) "Professional or careful expression."

### 8.8 Punctuation

How strictly missing punctuation is flagged, in the language chosen in Writing in.
Opens from: [8.1 Settings page](#81-settings-page) "Punctuation".

#### 8.8.1 Choices

- `8.8.1.1` **Top bar** (text) "Punctuation": the page's title, with Back; the page doesn't say which language it is for
- `8.8.1.2` **Strict** (choice) "Strict"
  - `8.8.1.2.1` **What it means** (text) "Flags every missing mark, including final periods, and ¿ and ¡ in Spanish."
- `8.8.1.3` **Moderate** (choice) "Moderate": chosen at first
  - `8.8.1.3.1` **What it means** (text) "Flags missing sentence breaks and question marks. Final periods and ¿ are optional."
- `8.8.1.4` **Casual** (choice) "Casual"
  - `8.8.1.4.1` **What it means** (text) "Flags missing punctuation only when it would confuse a reader."

### 8.9 Per-app voice

The apps you write in, and which have settings of their own.
Opens from: [8.1 Settings page](#81-settings-page) "Per-app voice"; Back from [8.10 One app's voice](#810-one-apps-voice).

#### 8.9.1 Apps

- `8.9.1.1` **Top bar** (text) "Per-app voice": the page's title, with Back
- `8.9.1.2` **Note** (text) "Checks from an app follow its rule. The card says when one applies."
- `8.9.1.3` **With a rule** (heading) "With a rule": apps you gave a rule, A to Z, those not installed last. An app you just gave a rule, or whose rule you just reset, stays in the group it was in until you leave Linguize and come back · *only when there are any*
- `8.9.1.4` **Recent apps** (heading) "Recent apps": other apps among your last 100 checks in History, the newest first · *only when there are any*
- `8.9.1.5` **Messaging apps** (heading) "Messaging apps": the rest of 18 known messaging and mail apps, only those installed: WhatsApp, WhatsApp Business, Telegram, Signal, Google Messages, Samsung Messages, Gmail, Outlook, Proton Mail, Messenger, Instagram, Google Chat, Slack, Teams, Discord, Viber, LINE and LinkedIn, in this order · *only when there are any*
- `8.9.1.6` **App** (row): under one of the three headings; each app once, in the first group it fits; Linguize itself is left out → [8.10 One app's voice](#810-one-apps-voice)
  - `8.9.1.6.1` **App name** (text): or its technical name when it isn't installed
  - `8.9.1.6.2` **Its rule** (text): what the rule sets, in the order language, register, what to suggest, joined by ", "
  - `8.9.1.6.3` **No rule** (text) "Usual settings"
- `8.9.1.7` **Reset all** (button) "Reset all rules": in red, last · *only when an app has a rule* → [8.9.2 Reset all dialog](#892-reset-all-dialog)

#### 8.9.2 Reset all dialog

- `8.9.2.1` **Reset all rules** (dialog) "Reset all rules?"
  - `8.9.2.1.1` **What it does** (text) "Every app goes back to your settings."
  - `8.9.2.1.2` **Cancel** (button) "Cancel": closes it; so does a tap outside
  - `8.9.2.1.3` **Reset** (button) "Reset": in red

#### 8.9.3 Empty, loading and failed

- `8.9.3.1` **Loading** (text): the page is empty under its title until the apps have been read
- `8.9.3.2` **No apps** (message) "Apps you check text in appear here.": under the note · *no rules, no recent apps and none of the messaging apps installed*

### 8.10 One app's voice

What checks from one app use instead of your settings.
Opens from: [8.9 Per-app voice](#89-per-app-voice) an app.

#### 8.10.1 Language

- `8.10.1.1` **Top bar** (text): the page's title is the app's name, or its technical name when it isn't installed; with Back
- `8.10.1.2` **Group name** (heading) "Language"
- `8.10.1.3` **Auto-detect** (choice) "Auto-detect": chosen at first
  - `8.10.1.3.1` **What it means** (text) "Detects the language"
- `8.10.1.4` **A language** (choice): one for each of your languages, by name, in your order; also the rule's own language when you no longer have it
- `8.10.1.5` **Note** (text) "A language entry in the selection menu, or the card's language picker, still wins."

#### 8.10.2 Register choices

- `8.10.2.1` **Group name** (heading) "Register"
- `8.10.2.2` **Same as settings** (choice) "Same as settings": chosen at first
- `8.10.2.3` **Casual** (choice) "Casual": with its explanation as in [8.7 Register](#87-register)
- `8.10.2.4` **Everyday** (choice) "Everyday": with its explanation as in [8.7 Register](#87-register)
- `8.10.2.5` **Formal** (choice) "Formal": with its explanation as in [8.7 Register](#87-register)

#### 8.10.3 What to suggest choices

- `8.10.3.1` **Group name** (heading) "What to suggest"
- `8.10.3.2` **Same as settings** (choice) "Same as settings": chosen at first
- `8.10.3.3` **Both** (choice) "Fixes and rewordings": no explanation, unlike on [8.4 What to suggest](#84-what-to-suggest)
- `8.10.3.4` **Fixes** (choice) "Fixes only"
- `8.10.3.5` **Rewordings** (choice) "Rewordings only"

#### 8.10.4 Reset

- `8.10.4.1` **What a tap does** (text): each choice is saved at once. Punctuation can't be set for one app
- `8.10.4.2` **Reset rule** (button) "Reset rule": in red; sets all three back at once, without a question · *only when the app has a rule*

### 8.11 What Linguize knows

Short notes about you that chats use; you can read, change and delete them.
Opens from: [8.1 Settings page](#81-settings-page) "What Linguize knows".

#### 8.11.1 Switch

- `8.11.1.1` **Top bar** (text) "What Linguize knows": the page's title, with Back
- `8.11.1.2` **Remember** (switch) "Remember things about me": on at first; off, with 0 notes, after the notes kept on the phone turned out to be damaged
  - `8.11.1.2.1` **On** (text) "Linguize notes what you tell it in chats."
  - `8.11.1.2.2` **Off** (text) "Nothing new is noted. Notes stay until you delete them."

#### 8.11.2 Notes about you

- `8.11.2.1` **How many** (heading) "{n} note" or "{n} notes": also with 0
- `8.11.2.2` **Add note** (button) "Add note": beside the number; opens the editor under it · *not while you are adding, and not with 40 notes* → [8.11.3 Note editor](#8113-note-editor)
- `8.11.2.3` **Group** (heading): each with a card of its notes, the oldest first; a group without notes isn't shown
  - `8.11.2.3.1` **You** (text) "You"
  - `8.11.2.3.2` **People** (text) "People you write to"
  - `8.11.2.3.3` **Situations** (text) "Situations and goals"
  - `8.11.2.3.4` **Preferences** (text) "Preferences"
- `8.11.2.4` **A note about you** (row): a tap shows or hides its buttons; one note open at a time
  - `8.11.2.4.1` **The note** (text): in full
  - `8.11.2.4.2` **Where it's from** (text): small and grey; dates are short, with the year when it isn't this year
    - `8.11.2.4.2.1` **Yours** (text) "Added by you"
    - `8.11.2.4.2.2` **Yours, changed** (text) "Edited by you": also a changed note whose conversations were all deleted
    - `8.11.2.4.2.3` **One chat** (text) "From a chat on {date}"
    - `8.11.2.4.2.4` **One chat, changed** (text) "From a chat on {date}, edited by you"
    - `8.11.2.4.2.5` **Several chats** (text) "From {n} chats, latest on {date}"
    - `8.11.2.4.2.6` **Several chats, changed** (text) "From {n} chats, latest on {date}, edited by you"
  - `8.11.2.4.3` **Edit** (button) "Edit": turns the row into the editor · *only while the note is open* → [8.11.3 Note editor](#8113-note-editor)
  - `8.11.2.4.4` **Delete** (button) "Delete": in red; deletes it at once · *only while the note is open*
  - `8.11.2.4.5` **Swipe to delete** (gesture): toward the start (left), as in [7.1 History list](#71-history-list); deletes it at once
- `8.11.2.5` **Forget everything** (row) "Forget everything": in red, in a card of its own · *only when there is a note* → [8.11.4 Forget everything dialog](#8114-forget-everything-dialog)
  - `8.11.2.5.1` **What it does** (text) "Delete every note"
- `8.11.2.6` **Privacy** (text) "Notes stay on this phone. Chats send them to the service you set up.": last on the page, always

#### 8.11.3 Note editor

- `8.11.3.1` **Note** (field) "Note": up to 140 characters; no line breaks
  - `8.11.3.1.1` **Hint in the field** (text) "Moved here for work last year"
- `8.11.3.2` **About** (text) "About": above the four choices
  - `8.11.3.2.1` **You** (choice) "You": chosen at first for a new note; a note you edit keeps its own
  - `8.11.3.2.2` **People** (choice) "People you write to"
  - `8.11.3.2.3` **Situations** (choice) "Situations and goals"
  - `8.11.3.2.4` **Preferences** (choice) "Preferences"
- `8.11.3.3` **Cancel** (button) "Cancel": closes the editor and drops what you typed
- `8.11.3.4` **Save** (button) "Save": greyed while the field is empty

#### 8.11.4 Forget everything dialog

- `8.11.4.1` **Forget everything** (dialog) "Forget everything?"
  - `8.11.4.1.1` **What it does** (text) "Every note about you is deleted. This can't be undone."
  - `8.11.4.1.2` **Cancel** (button) "Cancel": closes it; so does a tap outside
  - `8.11.4.1.3` **Delete all** (button) "Delete all": in red

#### 8.11.5 Messages

- `8.11.5.1` **Note added** (passing message) "Note added"
- `8.11.5.2` **Note deleted** (passing message) "Note deleted": at the bottom for a few seconds; if you left the page before it went, it shows again when you come back
  - `8.11.5.2.1` **Undo** (button) "Undo": brings the note back

#### 8.11.6 Empty, loading and failed

- `8.11.6.1` **Loading** (text): the page is empty under its title until the notes have been read
- `8.11.6.2` **No notes** (message) "Notes about you from chats appear here. You can also add your own.": in a card under the number · *0 notes and not adding one*
- `8.11.6.3` **Couldn't load** (message) "Couldn't load your notes. Try again.": alone in a card, with nothing else on the page
  - `8.11.6.3.1` **Try again** (button) "Retry"
- `8.11.6.4` **Couldn't save** (message) "Couldn't save your changes. Try again.": in a card at the top, above the switch
  - `8.11.6.4.1` **Try again** (button) "Retry" · *not when saving from the editor failed: the editor stays open with your text*
- `8.11.6.5` **Couldn't undo** (message) "Couldn't restore your notes. Try again.": in a card at the top, after an Undo that failed
  - `8.11.6.5.1` **Try again** (button) "Retry"

### 8.12 Show in selection menu

Which Linguize entries Android's menu for selected text shows.
Opens from: [8.1 Settings page](#81-settings-page) "Show in selection menu".

#### 8.12.1 Choices

- `8.12.1.1` **Top bar** (text) "Show in selection menu": the page's title, with Back
- `8.12.1.2` **Linguize** (checkbox) "Linguize": the only one checked at first
  - `8.12.1.2.1` **What it does** (text) "Detects the language"
- `8.12.1.3` **Catalanize** (checkbox) "Catalanize" · *only when Catalan is one of your languages, or this is on already*
  - `8.12.1.3.1` **What it does** (text) "Catalan": checks as that language
- `8.12.1.4` **Castilianize** (checkbox) "Castilianize" · *only when Spanish is one of your languages, or this is on already*
  - `8.12.1.4.1` **What it does** (text) "Spanish": checks as that language
- `8.12.1.5` **Note** (text) "Each entry checks in that language. Keep at least one."
- `8.12.1.6` **Last one** (text): the last checked entry can't be unchecked; a tap does nothing and says nothing
- `8.12.1.7` **Where they show** (text): the entries themselves are in [1.2 Selection menu](#12-selection-menu). No other language has an entry of its own

### 8.13 Accessibility button setup

How to turn on the button for apps whose selection menu doesn't show Linguize.
Opens from: [8.1 Settings page](#81-settings-page) "Accessibility button".

#### 8.13.1 Explanation

- `8.13.1.1` **Top bar** (text) "Accessibility button": the page's title, with Back
- `8.13.1.2` **What it's for** (card) "Some apps, like Telegram, don't show other apps in their selection menu. Linguize can add a button instead. It reads text only when you tap the button, and skips fields that look like passwords, codes, numbers or email addresses."

#### 8.13.2 Steps

- `8.13.2.1` **Steps** (heading) "Steps": the three below are in one card and not tappable; the page doesn't say whether the button is on
- `8.13.2.2` **Step 1** (row) "1. Open Accessibility"
  - `8.13.2.2.1` **How** (text) "Installed apps › Linguize. Turn on Linguize and its shortcut."
- `8.13.2.3` **Step 2** (row) "2. If Android says it's restricted"
  - `8.13.2.3.1` **How** (text) "Open App info, tap ⋮, choose Allow restricted settings, then try step 1 again."
- `8.13.2.4` **Step 3** (row) "3. Tap the floating button while you type"
  - `8.13.2.4.1` **What happens** (text) "Linguize checks the field you're in. With nothing typed, it explains copied text.": see [1.5 Accessibility button](#15-accessibility-button)
- `8.13.2.5` **Open Accessibility** (button) "Open Accessibility": under the steps, in the same card → [1.6 Android's settings](#16-androids-settings)
- `8.13.2.6` **Open App info** (button) "Open App info": after it, on the same line or under it when there's no room → [1.6 Android's settings](#16-androids-settings)

### 8.14 Position

Where on the screen the check card pops up over another app.
Opens from: [8.1 Settings page](#81-settings-page) "Position".

#### 8.14.1 Choices

- `8.14.1.1` **Top bar** (text) "Position": the page's title, with Back
- `8.14.1.2` **Bottom** (choice) "Bottom": chosen at first
  - `8.14.1.2.1` **What it does** (text) "Leaves the top of the app visible."
- `8.14.1.3` **Middle** (choice) "Middle": no second line
- `8.14.1.4` **Top** (choice) "Top"
  - `8.14.1.4.1` **What it does** (text) "Leaves the typing field visible."

### 8.15 Start on

Which tab the app opens on.
Opens from: [8.1 Settings page](#81-settings-page) "Start on".

#### 8.15.1 Choices

- `8.15.1.1` **Top bar** (text) "Start on": the page's title, with Back
- `8.15.1.2` **Chat** (choice) "Chat": chosen at first
  - `8.15.1.2.1` **What opens** (text) "Your current conversation, with the list one Back away"
- `8.15.1.3` **Notes** (choice) "Notes": chosen at first instead of Chat if you had turned off opening to chat in an older version
  - `8.15.1.3.1` **What opens** (text) "The editor and your notes"
- `8.15.1.4` **Progress** (choice) "Progress"
  - `8.15.1.4.1` **What opens** (text) "Your words, patterns and time spent"
- `8.15.1.5` **History** (choice) "History"
  - `8.15.1.5.1` **What opens** (text) "Everything you wrote, newest first"
- `8.15.1.6` **Note** (text) "Back from any other tab returns here."

### 8.16 Open-source notices

Credits and licences for the data in the app.
Opens from: [8.1 Settings page](#81-settings-page) "Open-source notices".

#### 8.16.1 Notices

- `8.16.1.1` **Top bar** (text) "Open-source notices": the page's title, with Back
- `8.16.1.2` **Languages notice** (heading) "Languages"
  - `8.16.1.2.1` **Its text** (card): plain text you can select, with web addresses that aren't links: the flag pictures (circle-flags by HatScripts, MIT License) and the language names (Unicode CLDR 49, Unicode License), with both licences in full
- `8.16.1.3` **Words notice** (heading) "Words"
  - `8.16.1.3.1` **Its text** (card): plain text you can select, with its formatting marks showing: where the Catalan and Spanish word lists come from (word counts from film subtitles, OpenSubtitles 2018, CC BY-SA 4.0)

#### 8.16.2 Empty, loading and failed

- `8.16.2.1` **Loading or can't be read** (text): a notice that can't be read is left out with its heading; the page is empty until they have been read

## Things that show in more than one place

| What | Where it shows or can be changed |
|---|---|
| The language you look at or write in | [3.2 Language selector](#32-language-selector) for Chat, Notes, Progress and History; [2.1.6 Language menu](#216-language-menu) for one check; the entries of [1.2 Selection menu](#12-selection-menu); [8.10.1 Language](#8101-language) for checks from one app |
| Which languages you have | [8.5 Languages](#85-languages). They, in their order, are also the choices in [3.2 Language selector](#32-language-selector), [2.1.6 Language menu](#216-language-menu), [8.6 Writing in](#86-writing-in), [8.10.1 Language](#8101-language), [6.11.2 Add a phrase](#6112-add-a-phrase) and [6.3.12 Import dialog](#6312-import-dialog), and they order the cards in [6.1.2 Language cards](#612-language-cards). They decide whether [8.12 Show in selection menu](#812-show-in-selection-menu) offers Catalanize and Castilianize, and help pick the language in [4.2 New conversation](#42-new-conversation) under Linguize and the sample in [5.2 A note](#52-a-note) |
| Register | [8.7 Register](#87-register) for a language; [8.10.2 Register choices](#8102-register-choices) for an app; [2.1.7 App voice menu](#217-app-voice-menu) for one check |
| What to suggest | [8.4 What to suggest](#84-what-to-suggest) for every check; [8.10.3 What to suggest choices](#8103-what-to-suggest-choices) for an app; [2.1.7 App voice menu](#217-app-voice-menu) for one check |
| Punctuation | [8.8 Punctuation](#88-punctuation) only |
| The check card | [2.1 Popup](#21-popup), [5.2 A note](#52-a-note), [4.4 Sending a message](#44-sending-a-message); as a record in [7.2 A saved check](#72-a-saved-check) and [4.5 A message's corrections](#45-a-messages-corrections) |
| Meaning | [2.2 A check](#22-a-check) in all three places; [7.2.6 Saved meaning](#726-saved-meaning) |
| Teach me | A change open in [2.2 A check](#22-a-check), [7.2 A saved check](#72-a-saved-check) or [4.5 A message's corrections](#45-a-messages-corrections) |
| An explanation of your patterns | [6.8.3 Explain my patterns](#683-explain-my-patterns) |
| The star that saves a phrase | A change open in [2.2 A check](#22-a-check) (not in [4.4 Sending a message](#44-sending-a-message)), [7.2 A saved check](#72-a-saved-check) or [4.5 A message's corrections](#45-a-messages-corrections); the phrases are in [6.11 Phrasebook](#611-phrasebook), where you can also type one |
| Translation of a message | A tap in [4.3 A conversation](#43-a-conversation); [2.7 Understand a message](#27-understand-a-message); how often you needed one: [6.10 Translations](#610-translations) and its row in [6.1 Progress overview](#61-progress-overview) |
| Time on one message | [4.5 A message's corrections](#45-a-messages-corrections); [4.3.3 Message menu](#433-message-menu) for a message without accepted changes; [7.2 A saved check](#72-a-saved-check) |
| Time in total | [6.1.1 This week](#611-this-week); [6.2 Time spent](#62-time-spent) |
| A saved check | Opened from [7.1 History list](#71-history-list), [6.4 A word](#64-a-word), [6.9 One pattern](#69-one-pattern) and [6.11 Phrasebook](#611-phrasebook) |
| A word | Opened from [6.3 Words](#63-words), [6.5 Your conjugations](#65-your-conjugations), [6.6 One verb form](#66-one-verb-form) and [6.7 Verbs you use](#67-verbs-you-use) |
| Copied text | [1.4 Quick Settings tile](#14-quick-settings-tile), [1.1.3 Long-press menu](#113-long-press-menu), [1.5 Accessibility button](#15-accessibility-button) with nothing typed, and the last row of [2.2 A check](#22-a-check) in their popups; as the message you are answering, "Paste" in [2.4.6 Replying to](#246-replying-to) |
| People you write to | [8.11 What Linguize knows](#811-what-linguize-knows); offered in [4.2 New conversation](#42-new-conversation) |
| Missing key | [4.1 Conversations](#41-conversations) and [4.3 A conversation](#43-a-conversation) (the same strip), [5.2 A note](#52-a-note) (its own words), [2.6 Check failures](#26-check-failures), whose words also show for a reply in [4.3 A conversation](#43-a-conversation), in [2.7 Understand a message](#27-understand-a-message) and in [2.5 Teach me](#25-teach-me), and [6.8.3 Explain my patterns](#683-explain-my-patterns); entered on [8.1.2 Model group](#812-model-group) |
| History being off | [7.1 History list](#71-history-list), [6.2 Time spent](#62-time-spent), [6.3 Words](#63-words), [6.8 Your patterns](#68-your-patterns); on the check card, "Close" in place of "Save" ([2.2.6.3 Save or Close](#226-accepted-changes)); switched on [8.1.8 History group](#818-history-group) |
| Export | History on [7.1 History list](#71-history-list); phrases on [6.11 Phrasebook](#611-phrasebook); words on [6.3 Words](#63-words). None on [8.1 Settings page](#81-settings-page) |
| Search | [8.5 Languages](#85-languages), [6.11 Phrasebook](#611-phrasebook), [6.3 Words](#63-words), [6.7 Verbs you use](#67-verbs-you-use). None in [7.1 History list](#71-history-list), [4.1 Conversations](#41-conversations) or [5.1 Notes list](#51-notes-list) |
| Deleting, then Undo | A check in [7.1 History list](#71-history-list), a note in [5.1 Notes list](#51-notes-list), a phrase in [6.11 Phrasebook](#611-phrasebook), a note in [8.11 What Linguize knows](#811-what-linguize-knows) |
| Deleting after a question, no Undo | A conversation, a sent message and what follows it (when another message of yours follows), a check on its own page, all history, a deck, everything Linguize knows, all app rules |
| Deleting at once, no question, no Undo | The key on [8.1.2 Model group](#812-model-group), one app's rule in [8.10 One app's voice](#810-one-apps-voice), the explanation in [6.8 Your patterns](#68-your-patterns), a phrase by a tap on its filled star, a note whose text you clear in [5.2 A note](#52-a-note) and leave empty, a sent message with nothing of yours after it (its words go back in the box) |
| Android's Accessibility settings | [8.13 Accessibility button setup](#813-accessibility-button-setup) tells how to turn it on; [1.6 Android's settings](#16-androids-settings) has the switch |

## Every language

The 183 languages the app can work in, as [8.5 Languages](#85-languages) lists them. The last column is the hint in the message box of [4.3 A conversation](#43-a-conversation); where it is empty the hint is in English.

| Language | Linguize name | Own name | Message box hint |
|---|---|---|---|
| Abkhazian | Abkhazize | Аԥсуа бызшәа |  |
| Afar | Afarize | Qafaraf |  |
| Afrikaans | Afrikaanize |  | Skryf 'n boodskap |
| Akan | Akanize |  |  |
| Albanian | Albanianize | Shqip | Shkruaj një mesazh |
| Amharic | Amharicize | አማርኛ |  |
| Arabic | Arabicize | العربية | اكتب رسالة |
| Aragonese | Aragonesize | Aragonés |  |
| Armenian | Armenianize | Հայերեն |  |
| Assamese | Assamesize | অসমীয়া |  |
| Avaric | Avarize | Авар мацӀ |  |
| Avestan | Avestanize | Avesta |  |
| Aymara | Aymarize | Aymar aru |  |
| Azerbaijani | Azerize | Azərbaycan |  |
| Bambara | Bambarize | Bamanakan |  |
| Bangla | Banglize | বাংলা | বার্তা লেখো |
| Bashkir | Bashkirize | Башҡорт |  |
| Basque | Basquize | Euskara | Idatzi mezu bat |
| Belarusian | Belarusianize | Беларуская |  |
| Bislama | Bislamize |  |  |
| Bosnian | Bosnianize | Bosanski | Napiši poruku |
| Breton | Bretonize | Brezhoneg |  |
| Bulgarian | Bulgarianize | Български | Напиши съобщение |
| Burmese | Burmesize | မြန်မာ |  |
| Catalan | Catalanize | Català | Escriu un missatge |
| Chamorro | Chamorrize | Chamoru |  |
| Chechen | Chechenize | Нохчийн |  |
| Chinese | Sinicize | 中文 | 输入消息 |
| Church Slavic | Slavonicize | Ѩзыкъ словѣньскъ |  |
| Chuvash | Chuvashize | Чӑваш чӗлхи |  |
| Cornish | Cornicize | Kernewek |  |
| Corsican | Corsicanize | Corsu |  |
| Cree | Creeize | ᓀᐦᐃᔭᐍᐏᐣ |  |
| Croatian | Croatianize | Hrvatski | Napiši poruku |
| Czech | Czechize | Čeština | Napiš zprávu |
| Danish | Danicize | Dansk | Skriv en besked |
| Divehi | Divehize | ދިވެހި |  |
| Dutch | Dutchize | Nederlands | Schrijf een bericht |
| Dzongkha | Dzongkhize | རྫོང་ཁ |  |
| English | Anglicize |  | Write a message |
| Esperanto | Esperantize |  | Skribu mesaĝon |
| Estonian | Estonianize | Eesti | Kirjuta sõnum |
| Ewe | Eweize | Eʋegbe |  |
| Faroese | Faroesize | Føroyskt |  |
| Fijian | Fijianize | Vosa Vakaviti |  |
| Finnish | Fennicize | Suomi | Kirjoita viesti |
| French | Gallicize | Français | Écris un message |
| Fula | Fulize | Pulaar |  |
| Galician | Galicianize | Galego | Escribe unha mensaxe |
| Ganda | Gandize | Luganda |  |
| Georgian | Georgianize | ქართული |  |
| German | Germanize | Deutsch | Schreib eine Nachricht |
| Greek | Hellenize | Ελληνικά | Γράψε ένα μήνυμα |
| Guarani | Guaranize | Avañe'ẽ |  |
| Gujarati | Gujaratize | ગુજરાતી |  |
| Haitian Creole | Haitianize | Kreyòl ayisyen |  |
| Hausa | Hausize |  |  |
| Hebrew | Hebraize | עברית | כתיבת הודעה |
| Herero | Hererize | Otjiherero |  |
| Hindi | Hindize | हिन्दी | संदेश लिखो |
| Hiri Motu | Motuize |  |  |
| Hungarian | Hungarianize | Magyar | Írj egy üzenetet |
| Icelandic | Icelandicize | Íslenska | Skrifaðu skilaboð |
| Ido | Idize |  |  |
| Igbo | Igboize | Asụsụ Igbo |  |
| Indonesian | Indonesianize | Indonesia | Tulis pesan |
| Interlingua | Interlinguize |  |  |
| Interlingue | Occidentalize |  |  |
| Inuktitut | Inuktitutize | ᐃᓄᒃᑎᑐᑦ |  |
| Inupiaq | Inupiaqize | Iñupiaq |  |
| Irish | Hibernicize | Gaeilge | Scríobh teachtaireacht |
| Italian | Italianize | Italiano | Scrivi un messaggio |
| Japanese | Japanize | 日本語 | メッセージを入力 |
| Javanese | Javanesize | Jawa |  |
| Kalaallisut | Greenlandicize |  |  |
| Kannada | Kannadize | ಕನ್ನಡ |  |
| Kanuri | Kanurize |  |  |
| Kashmiri | Kashmirize | کٲشُر |  |
| Kazakh | Kazakhize | Қазақ тілі |  |
| Khmer | Khmerize | ខ្មែរ |  |
| Kikuyu | Kikuyuize | Gĩgĩkũyũ |  |
| Kinyarwanda | Kinyarwandize | Ikinyarwanda |  |
| Komi | Komize | Коми кыв |  |
| Kongo | Kongize | Kikongo |  |
| Korean | Koreanize | 한국어 | 메시지 입력 |
| Kuanyama | Kuanyamize | Oshikwanyama |  |
| Kurdish | Kurdicize | Kurdî (kurmancî) |  |
| Kyrgyz | Kyrgyzize | Кыргызча |  |
| Lao | Laoize | ລາວ |  |
| Latin | Latinize | Latina |  |
| Latvian | Latvianize | Latviešu | Uzraksti ziņu |
| Limburgish | Limburgicize | Limburgs |  |
| Lingala | Lingalize | Lingála |  |
| Lithuanian | Lithuanianize | Lietuvių | Parašyk žinutę |
| Luba-Katanga | Lubize | Tshiluba |  |
| Luxembourgish | Luxembourgicize | Lëtzebuergesch |  |
| Macedonian | Macedonianize | Македонски | Напиши порака |
| Malagasy | Malagasize |  |  |
| Malay | Malayize | Melayu | Tulis mesej |
| Malayalam | Malayalamize | മലയാളം |  |
| Maltese | Maltesize | Malti |  |
| Manx | Manxize | Gaelg |  |
| Marathi | Marathize | मराठी |  |
| Marshallese | Marshallesize | Kajin M̧ajeļ |  |
| Mongolian | Mongolianize | Монгол |  |
| Māori | Māorize |  |  |
| Nauru | Nauruanize | Dorerin Naoero |  |
| Navajo | Navajize | Diné bizaad |  |
| Ndonga | Ndongize | Oshindonga |  |
| Nepali | Nepalize | नेपाली |  |
| North Ndebele | Sindebelize | IsiNdebele |  |
| Northern Sami | Samize | Davvisámegiella |  |
| Norwegian | Norskize | Norsk | Skriv en melding |
| Norwegian Bokmål | Bokmålize | Norsk bokmål | Skriv en melding |
| Norwegian Nynorsk | Nynorskize | Norsk nynorsk |  |
| Nyanja | Nyanjize | ChiCheŵa |  |
| Occitan | Occitanize |  |  |
| Odia | Odize | ଓଡ଼ିଆ |  |
| Ojibwa | Ojibwize | ᐊᓂᔑᓈᐯᒧᐎᓐ |  |
| Oromo | Oromize | Oromoo |  |
| Ossetic | Ossetize | Ирон |  |
| Pali | Palize | पालि |  |
| Pashto | Pashtize | پښتو |  |
| Persian | Persianize | فارسی | یک پیام بنویس |
| Polish | Polonize | Polski | Napisz wiadomość |
| Portuguese | Portuguesize | Português | Escreve uma mensagem; in Brazil: Escreva uma mensagem |
| Punjabi | Punjabize | ਪੰਜਾਬੀ |  |
| Quechua | Quechuize | Runasimi |  |
| Romanian | Romanianize | Română | Scrie un mesaj |
| Romansh | Romanshize | Rumantsch |  |
| Rundi | Rundize | Ikirundi |  |
| Russian | Russianize | Русский | Напиши сообщение |
| Samoan | Samoanize | Gagana fa'a Sāmoa |  |
| Sango | Sangize | Sängö |  |
| Sanskrit | Sanskritize | संस्कृत भाषा |  |
| Sardinian | Sardinianize | Sardu |  |
| Scottish Gaelic | Gaelicize | Gàidhlig |  |
| Serbian | Serbianize | Српски | Напиши поруку |
| Shona | Shonize | ChiShona |  |
| Sichuan Yi | Nuosuize | ꆈꌠꉙ |  |
| Sindhi | Sindhize | سنڌي |  |
| Sinhala | Sinhalaize | සිංහල |  |
| Slovak | Slovakize | Slovenčina | Napíš správu |
| Slovenian | Slovenize | Slovenščina | Napiši sporočilo |
| Somali | Soomaalize | Soomaali |  |
| South Ndebele | Ndebelize | IsiNdebele |  |
| Southern Sotho | Sesothize | Sesotho |  |
| Spanish | Castilianize | Español | Escribe un mensaje |
| Sundanese | Sundanesize | Basa Sunda |  |
| Swahili | Swahilize | Kiswahili | Andika ujumbe |
| Swati | Swatize | SiSwati |  |
| Swedish | Swedicize | Svenska | Skriv ett meddelande |
| Tagalog | Tagalogize |  | Magsulat ng mensahe |
| Tahitian | Tahitianize | Reo Tahiti |  |
| Tajik | Tajikize | Тоҷикӣ |  |
| Tamil | Tamilize | தமிழ் |  |
| Tatar | Tatarize | Татар |  |
| Telugu | Telugize | తెలుగు |  |
| Thai | Thaize | ไทย | พิมพ์ข้อความ |
| Tibetan | Tibetanize | བོད་སྐད་ |  |
| Tigrinya | Tigrinyize | ትግርኛ |  |
| Tongan | Tonganize | Lea fakatonga |  |
| Tsonga | Tsongize | Xitsonga |  |
| Tswana | Tswanize | Setswana |  |
| Turkish | Turkicize | Türkçe | Bir mesaj yaz |
| Turkmen | Turkmenize | Türkmen dili |  |
| Twi | Twize |  |  |
| Ukrainian | Ukrainianize | Українська | Напиши повідомлення |
| Urdu | Urdize | اردو | پیغام لکھو |
| Uyghur | Uyghurize | ئۇيغۇرچە |  |
| Uzbek | Uzbekize | O‘zbek |  |
| Venda | Vendize | Tshivenḓa |  |
| Vietnamese | Vietnamesize | Tiếng Việt | Viết tin nhắn |
| Volapük | Volapükize |  |  |
| Walloon | Walloonize | Walon |  |
| Welsh | Cymricize | Cymraeg | Ysgrifenna neges |
| Western Frisian | Frisianize | Frysk |  |
| Wolof | Wolofize |  |  |
| Xhosa | Xhosize | IsiXhosa |  |
| Yiddish | Yiddishize | ייִדיש |  |
| Yoruba | Yorubize | Èdè Yorùbá |  |
| Zhuang | Zhuangize | Vahcuengh |  |
| Zulu | Zulize | IsiZulu |  |

## Words only a screen reader says

These never show on screen. TalkBack reads them out.

| Words | What they are for |
|---|---|
| "Show explanation" | a closed suggestion row on a saved check |
| "Hide explanation" | an open suggestion row on a saved check |
| "Why remove {…}" | the action that opens a change |
| "Low" | how many bars of Impact and Confidence are filled |
| "Medium" | how many bars of Impact and Confidence are filled |
| "High" | how many bars of Impact and Confidence are filled |
| "Clarify: {…}" | the row that opens a clarification, in Meaning and A check |
| "Clarify meaning" | the row that opens a clarification, in Meaning |
| "Remove clarification: {…}" | the button that removes a clarification, in Meaning |
| "Choose this message" | what tapping a message in the picker does |
| "Your text" | the name of a note's text box |
| "Why add {…}" | the action that opens a change |
| "Why {…} becomes {…}" | the action that opens a change |
| "Accept {…} to {…}" | the action that accepts a change |
| "{…} becomes {…}" | an open change, in words in place of the arrow |
| "Delete check" | a message row in History, the action that stands in for the swipe |
| "Saving message…" | the moving bar while a message is saved |
| "Saving conversation…" | the moving bar while a new conversation is saved |
| "{…}. Change for this check" | the App voice button in a popup, after its words |
| "Change rule for {…}" | an app's row on Per-app voice, what a tap does |
| "Conversations" | the page named by the conversation's Back arrow |
| "Your message" | the name of the message field |
| "Checking your message" | the moving bar before the check card is there |
| "Writing a reply" | the three dots while the partner writes |
| "Reply: {…}" | a partner's bubble |
| "Show translation" | what a tap on a partner's bubble does |
| "Show original" | what a tap on a translated bubble does |
| "Reply, translated: {…}" | a partner's bubble showing its translation |
| "Show corrections" | what a tap on a corrected bubble does |
| "Hide corrections" | what a tap on a corrected bubble does while its corrections are open |
| "You wrote: {…}" | the marked text of a message's corrections |
| "Open your conjugations" | what tapping the Your conjugations row does |
| "{…}: {…} forms, {…} in total so far" | a bar of Forms used each month |
| "Not used yet" | an unused cell of the conjugation grid |
| "No such form" | the blank space for the imperative's first person singular |
| "{…}, {…}: {…}" | a cell of the conjugation grid: tense, person and uses |
| "Open in Words" | what tapping a verb does |
| "{…} in {…}" | what tapping a row does, under Linguize: the row's own label and the card's language |
| "Show details" | whether a section that opens in place is open, and what a tap does |
| "Hide details" | whether a section that opens in place is open, and what a tap does |
| "Expanded" | whether a section that opens in place is open, and what a tap does |
| "Collapsed" | whether a section that opens in place is open, and what a tap does |
| "Show messages from" | the source filter in History, before the chosen source |
| "Sections of the app" | the bottom bar as a whole |
| "{…} this week. {…}" | the time card on the overview, as one sentence |
| "{…}, {…}, {…}" | a row on Languages: Linguize name, English name, own name |
| "Show how your message was read" | what tapping the Meaning row does |
| "Hide how your message was read" | what tapping the Meaning row does |
| "Edit note" | a note on What Linguize knows, an action |
| "Show note actions" | a closed note on What Linguize knows, what a tap does |
| "Hide note actions" | an open note on What Linguize knows, what a tap does |
| "Open note" | what a tap on a note's row does |
| "Open your patterns" | what tapping the Your patterns row does |
| "Open pattern" | what tapping a pattern does |
| "Times seen from {…} to {…}, oldest first: {…}" | the chart of one pattern |
| "{…} becomes {…}" | a change, in place of the arrow |
| "Saved" | the state of the star |
| "Not saved" | the state of the star |
| "Show phrase actions" | what tapping a closed phrase does |
| "Hide phrase actions" | what tapping an open phrase does |
| "Delete phrase" | the delete action offered on a phrase's row |
| "Check or understand copied text" | the Quick Settings tile |
| "Skip this change" | the action that skips a change |
| "Change {…} of {…}" | which change of how many is open, before the change |
| "{…}. {…}" | which change of how many is open, before the change |
| "Open a short lesson on this change" | what tapping the Teach me row does |
| "Not answered" | a quiz answer before a choice is made |
| "Open time spent" | what tapping the time card does |
| "Time by week, from {…} to {…} this week" | the chart of the last 8 weeks on Time spent |
| "Writing, seconds per word by week, lower is faster: {…}" | the writing speed chart, one week a point |
| "Writing, seconds per word by two weeks, lower is faster: {…}" | the writing speed chart, two weeks a point |
| "Reviewing, seconds per change by week, lower is faster: {…}" | the reviewing speed chart, one week a point |
| "Reviewing, seconds per change by two weeks, lower is faster: {…}" | the reviewing speed chart, two weeks a point |
| "too few messages" | the value of a speed chart's grey dot |
| "What shapes it most: {…}" | the caption under the judged text, with the highlighted words |
| "{…}: {…} of {…}, from {…} to {…}" | the Warmth, Directness and Formality bars, as one phrase |
| "Open translations" | what tapping the Translations row does |
| "Share of replies whose translation you needed, by week from {…}: {…}" | the chart of the last 8 weeks on Translations |
| "too few replies" | a week with fewer than 5 replies in that chart |
| "Type {…} to accept it" | the typing field, with the words to type |
| "Not quite. Check the change above" | the longer version of the Not quite message |
| "{…}: {…} of {…} used" | a coverage bar |
| "Delete deck {…}" | the Delete button of an imported deck |
| "Open words" | what tapping the Words row does |
| "Words you've used grew from {…} on {…} to {…} on {…}" | the chart Words over time, without a deck |
| "Words you've used grew from {…} on {…} to {…} on {…}. Of the top {…}, {…} used." | the chart Words over time, with a deck |
| "Open word" | what tapping a word does |

## Words in the app that never show

They are in the app's files, but nothing a user does can bring them up.

| Words | Why |
|---|---|
| "Accepted, final text not saved" | only for a saved check without a final text, and History lists none of those |
| "A suggested version was copied. Nothing was put back in the app." | a check that was only copied is saved but not listed in History, so its page can't be opened |
| "No final text was saved." | every check listed in History has a final text |
| "Unassessed" | a change without scores shows no bars at all, so the label is never used |
| "English" | the app's own language, told to the AI service only |
| "Try writing it as a full sentence." | for an unclear text that cannot be clarified; every card that checks a text lets you clarify it |
| "Closed. Nothing was put back in the app." | a check that was just closed is not listed in History |
| "The end of this check wasn't saved. Linguize closed, or History was turned off." | a check whose end wasn't saved is not listed in History |
| "No checks saved" | the line under Export and Delete all is only there when at least one check is saved |
| "Couldn't check" | a check that ended as failed is not listed in History |
| "End not saved" | a check whose end wasn't saved is not listed in History |
| "copied" | a check that was only copied is not listed in History |
| "All changes accepted" | needs accepted changes on a card whose text cannot be changed, where nothing can be accepted |
| "Show all verbs" | nothing in the app uses it; the button gives the number of verbs |
| "Noted on {…}" | every learned note comes from a chat |
| "Noted on {…}, edited by you" | every learned note comes from a chat |
| "Writing {…}, review not timed" | a message whose writing was measured always has its review measured too |
| "Last {…}" | only for a use with no share right, and every use has one |
| "You've used {…}% of the {…} most common word forms" | needs a deck of ungrouped word forms; both built-in decks are grouped and an imported one never counts as such |
| "This list counts word forms. “Vaig” and “anar” are separate entries until Linguize can group them." | needs a deck of ungrouped word forms; both built-in decks are grouped and an imported one never counts as such |
| "Conversation" | chat messages are read as saved checks, so they say Saved check |
| "unknown" | an unknown part of speech is always left out |
