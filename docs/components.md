# Shared components

What every screen and the popup are built from. The code is in
[ui/components/](../app/src/main/java/com/evanaronson/linguize/ui/components/); each
component says there what it is for and when another one fits better. Look here before
building a row, a card or a muted line by hand.

| Component | What for | States |
|---|---|---|
| **Pages and cards** | | |
| `AppNavigation` | The one top bar | A tab, a page, a page with a subtitle or the language selector |
| `ScreenColumn` | A scrolling page | |
| `SectionHeader` | The title above a card | With an action |
| `SectionCard` | A group's card | Padded for rows, or for text (`CardTextPadding`) |
| `ListCard` | A card of rows with hairlines between them | Rows written out, or one per item of a list |
| `Modifier.cardSegment` | One item of a card in a lazy list | First, middle, last, only |
| `CardNote` | Muted text under a card | An error's colour |
| `ResultSurface` | The popup's card | With a footer, scrolling, flat inside a screen |
| `Modifier.insetPanel` | The grey inset inside a card | |
| `Hairline`, `RowDivider` | A line between a card's parts, between its rows | |
| **Rows** | | |
| `ListRow` | A title, a summary and something at the end | To press or not, destructive, faded by its caller |
| `RowText` | A row's title and summary, for a row that isn't a `ListRow` | |
| `SwitchRow` | A setting that is on or off | On, off |
| `ChoiceRow`, `ChoiceCard`, `ChoicePage` | One option, a choice in a card, a page that is one choice | Chosen, with a description, checkboxes |
| `SwipeToDelete`, `SwipeRow` | A row that swiping deletes, and what is in it | |
| `ClarifyLink` | A row in the popup that goes somewhere | |
| `FooterRow` | The same at a card's foot, edge to edge | |
| `Disclosure` | A row that opens in place | Open, closed |
| `Chevron` | The arrow of a row that goes somewhere | |
| **Text** | | |
| `Quiet` | Muted body text: a status, an explanation | |
| `Caption` | Small muted text under or beside something | |
| `Meta` | A date, a source, a field's name | |
| `FinePrint` | The smallest muted text | |
| `CardLabel` | A small title inside a card | A heading or not |
| `TextBlock` | Text on an inset, to select | |
| **Buttons, fields and menus** | | |
| `LinguizeButton` | Every button with words | Filled, tonal, outlined, text, destructive; disabled |
| `LinguizeIconButton` | An icon that is a button | Muted, disabled |
| `FormActions` | Cancel and Save at the end of a form | Save disabled |
| `ConfirmDialog` | The question before deleting for good | |
| `LinguizeTextField` | Every text field | Empty, focused, error, success; label, supporting text, large |
| `SearchField` | The search over a list | |
| `FilterDropdown` | What a page shows: a language, a source, an order | Closed, open; labelled, with icons, details or a footer |
| `MenuButton` | A button that opens a menu over the popup | Closed, open |
| `LanguagePicker` | The popup's language button | Closed, open |
| **Status** | | |
| `PageLoading`, `Spinner` | A page being read; the spinner in it | |
| `ProgressBar` | A check, a reply or a save under way | |
| `EmptyCard`, `EmptyMessage` | Nothing yet, and how it fills: a page, a part of a card | |
| `NoticeStrip` | What a screen can't do without, and the button that adds it | |
| `RetryNotice` | Something couldn't be read | |
| `EvidenceFailureNotice` | The same for what comes from History | Nothing to show, earlier results kept |
| `CardMessage` | The popup's whole message | Success |
| `SuccessLine` | A check mark and what is right | Quiet |
| **Numbers and charts** | | |
| `Stats` | Every number on a page, each over what it is | One, several |
| `MoreStats` | The rest of a page's numbers, at the end of its first card | Closed, open; in groups |
| `NumberRow` | A row of a list with its number at the end | Opens, stays; with a line about it |
| `ColumnName` | What a list's numbers are, at the end of its `SectionHeader` | |
| `ShowAll` | The rest of a list that shows its first few | |
| `NumberChart` | Numbers and how they changed, around one of `StepLines`, `TimeBars` or `WeekDots` | With a key |
| `CountedPageMenu` | The menu of a page of numbers, which ends with How it's counted | |
| `ChartAxis`, `ChartLegend` | A chart's first and last date, its key | |

## Colours, sizes and spacing

Colours are in [Theme.kt](../app/src/main/java/com/evanaronson/linguize/ui/theme/Theme.kt),
animations in [Motion.kt](../app/src/main/java/com/evanaronson/linguize/ui/motion/Motion.kt),
and the rest in [Dimensions.kt](../app/src/main/java/com/evanaronson/linguize/ui/theme/Dimensions.kt):

| Object | Holds |
|---|---|
| `Sizes` | Touch targets, least heights, icons, charts |
| `Radii` | Corners |
| `Strokes` | The thickness of lines |
| `Alphas` | How much of a colour shows, for every place that thins one |

Names say what a value is for, not how large it is. A size, radius or stroke moves there
once two files use it. Until then it is a `private val` with a name at the top of its file.

Padding and gaps are plain numbers, such as `8.dp`, from this scale: 0, 1, 2, 3, 4, 6, 8,
10, 12, 14, 16, 18, 20, 24, 32, 40, 48, 56, 64, 96. One that has to be off it gets a name
at the top of its file.

[The architecture check](../scripts/check_architecture.py) fails a file that writes a
colour, an alpha, a corner or a size as a number, or spacing off the scale. Its
`UNCONVERTED` list names the files from before this rule. Take a file off the list when
you convert it, and never add one.

## Adding one

Three uses in two files are enough reason, or two long ones. Then:

1. Write it in `ui/components`, the caller's `modifier` first in the chain, with a line on
   what it is for and when to use another. Leave out a colour the old code left out: in the
   popup, text without one isn't `onSurface`.
2. Draw its states at the end of
   [ComponentShotsTest](../app/src/test/java/com/evanaronson/linguize/design/ComponentShotsTest.kt).
3. Make its web copy in [kit.css](../design/canvas/kit.css), draw it at the same place in
   [Components.dc.html](../design/canvas/Components.dc.html), and record the new
   [components.json](../design/components.json): see [Testing](testing.md#shared-components).
4. Add it to the table above.
