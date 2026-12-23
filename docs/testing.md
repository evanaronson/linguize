# Testing

`./gradlew testDebugUnitTest` runs the JVM and Robolectric regressions in
[app/src/test/](../app/src/test/). They run in one process, one test after another.

## Compose UI tests use their own frame clock

Compose UI tests compose on their own frame clock through
[OwnComposition](../app/src/test/java/com/evanaronson/linguize/testing/OwnComposition.kt).
They never call `activity.setContent`, and never set content on a `ComposeView` without
their own recomposer.

`activity.setContent` recomposes on the process-wide Compose frame dispatcher. In a full
Robolectric run an earlier test's window can leave that dispatcher stalled, so no
recomposition happens: the test passes alone and fails in CI. `OwnComposition` gives each
test a `BroadcastFrameClock` and `Recomposer` and sends every frame itself.

- `show { … }` replaces the activity's content with a fresh composition and settles it.
- `settle(frames)` sends frames 16 ms apart, with the main looper idled and the view
  measured each frame. Pass more frames when the content waits or animates longer.
- `nodes()` returns the semantics tree, for assertions and accessibility actions.
- `dispose()` in `@After`, before the activity is destroyed. Afterwards run what is still
  posted, `shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))`: left out, it
  stalls the shared dispatcher for the tests that come later.

Measure size is a constructor parameter. The width is exact by default; pass
`exactWidth = false` to let `Modifier.width` narrow the content, as `setContent`'s
wrap-content host does.

Tests that need no views compose into a `Composition` with an empty applier, on a
`MonotonicFrameClock` of their own (see `NavigationStateTest`).

Tests that drive an activity whose content the app sets itself, such as `CheckActivity`
or `HomeActivity`, still use the shared dispatcher. Keep their UI assertions few, and
check state through the view model where possible.

## Pictures of screens

[ScreenShots](../app/src/test/java/com/evanaronson/linguize/design/ScreenShots.kt) draws a
screen state at 360 dp, light and dark, into `app/build/screens/`. It is how a change
nobody should see is shown to be one. The pictures aren't kept in the repository.

```kotlin
@Test fun empty() = ScreenShots.draw("words-empty") { WordsScreen(…) }
```

Give it sample data with fixed times. Pass a `height` to take in a long page whole, and
`after` to press or open something first. A test that uses it is annotated like
[ComponentShotsTest](../app/src/test/java/com/evanaronson/linguize/design/ComponentShotsTest.kt)
(native graphics, a plain `Application`).

Draw before the change, keep the pictures, draw again and compare:

```sh
./gradlew testDebugUnitTest --tests '*ShotsTest'
cp -r app/build/screens /tmp/before
# make the change, draw again
python3 scripts/compare_screens.py /tmp/before app/build/screens --out /tmp/differences
```

It lists each picture that differs and where, and `--out` writes before, after and the
difference side by side. It needs Pillow.

## Shared components

`ComponentShotsTest` draws the [shared components](components.md) and compares where each
text sits with [design/components.json](../design/components.json). The prototypes have web
copies of the components, compared with the same file, so the app and the prototypes can't
drift apart unnoticed.

When the test says components moved and that is meant:

1. Change the web copies to match: [kit.css](../design/canvas/kit.css) for how they look,
   [Components.dc.html](../design/canvas/Components.dc.html) for the page of all of them.
2. Record the new places: `cp app/build/components.json design/components.json`.
3. Run `node scripts/design/components.cjs` until every text sits where the app draws it.

When it isn't meant, the change moved something it shouldn't have.
