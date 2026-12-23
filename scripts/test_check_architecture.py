"""Regression cases for import parsing, the motion and design rules and the gate's failure behavior."""

from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from check_architecture import PACKAGE_PATH, SOURCE_ROOT, check


class ArchitectureGuardTest(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.addCleanup(self.folder.cleanup)
        self.repo = Path(self.folder.name)

    def source(self, relative, source):
        file = self.repo / SOURCE_ROOT / PACKAGE_PATH / relative
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(source, encoding="utf-8")

    def test_forbidden_import_reports_path_line_and_nonzero_exit(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.core\n"
                    "import com.evanaronson.linguize.ui.card.CardState as State\n")
        result = subprocess.run([sys.executable, str(Path(__file__).with_name("check_architecture.py")),
                                 "--root", str(self.repo)], capture_output=True, text=True)
        self.assertEqual(1, result.returncode)
        self.assertIn("core/Example.kt:2", result.stderr)
        self.assertIn("import com.evanaronson.linguize.ui.card.CardState", result.stderr)
        self.assertIn("forbidden dependency core -> ui", result.stderr)

    def test_android_is_rejected_in_both_pure_layers(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.core\nimport android.os.Bundle\n")
        self.source("codec/Example.kt", "package com.evanaronson.linguize.codec\nimport androidx.annotation.StringRes\n")
        _, errors = check(self.repo)
        self.assertEqual(2, len(errors))
        self.assertTrue(all("must remain free of Android" in error for error in errors))

    def test_semicolon_separated_android_import_is_checked_on_its_physical_line(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.core; import android.os.Bundle\n")
        _, errors = check(self.repo)
        self.assertEqual(1, len(errors))
        self.assertIn("core/Example.kt:1", errors[0])
        self.assertIn("import android.os.Bundle", errors[0])
        self.assertIn("must remain free of Android", errors[0])

    def test_semicolon_sequence_checks_declarations_after_an_allowed_import(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.core\n"
                    "import com.evanaronson.linguize.codec.Tokens; "
                    "import com.evanaronson.linguize.ui.card.CardState\n")
        _, errors = check(self.repo)
        self.assertEqual(1, len(errors))
        self.assertIn("core/Example.kt:2", errors[0])
        self.assertIn("forbidden dependency core -> ui", errors[0])

    def test_allowed_semicolon_sequences_include_package_and_import_on_one_line(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.core; "
                    "import com.evanaronson.linguize.codec.Tokens;\n"
                    "import com.evanaronson.linguize.codec.Codec\n")
        self.assertEqual((1, []), check(self.repo))

    def test_allowed_edges_and_import_examples_in_comments_and_strings(self):
        self.source("core/Example.kt", '''/* Outer comment /* nested comment */
import android.os.Bundle
*/
package com.evanaronson.linguize.core
import com.evanaronson.linguize.codec.Tokens // allowed lower layer
val example = """
import android.app.Activity
"""
''')
        self.source("data/Example.kt", "package com.evanaronson.linguize.data\n"
                    "import com.evanaronson.linguize.R\nimport java.io.OutputStream\n")
        self.source("ui/popup/Example.kt", "package com.evanaronson.linguize.ui.popup\n"
                    "import com.evanaronson.linguize.ui.settings.SettingsViewModel\n"
                    "import com.evanaronson.linguize.ui.text.titleResource\n")
        self.assertEqual((3, []), check(self.repo))

    def test_package_mismatch_cannot_hide_a_lower_layer_file(self):
        self.source("core/Example.kt", "package com.evanaronson.linguize.ui\n")
        _, errors = check(self.repo)
        self.assertIn("expected com.evanaronson.linguize.core", errors[0])

    def test_missing_source_tree_fails_instead_of_passing_an_empty_scan(self):
        count, errors = check(self.repo)
        self.assertEqual(0, count)
        self.assertIn("no Kotlin sources found", errors[0])

    def problems(self, body, relative="ui/card/Example.kt", unconverted=()):
        """The problems in [body], placed on line 3 of a UI file, without the file's path."""
        package = ".".join(("com.evanaronson.linguize", *Path(relative).parts[:-1]))
        self.source(relative, f"package {package}\n\n{body}\n")
        _, errors = check(self.repo, unconverted)
        return [error.split(relative + ":", 1)[1] for error in errors]

    def test_every_raw_animation_spec_is_reported_in_every_ui_layer(self):
        calls = ("tween(180)", "spring()", "snap<Float>()", "keyframes { durationMillis = 90 }",
                 "keyframes<Pair<Int, Int>> { }", "TweenSpec<Float>(90)", "SpringSpec<Float>()",
                 "KeyframesSpec(config)", "infiniteRepeatable(flip)", "androidx.compose.animation.core.tween(180)")
        for call in calls:
            with self.subTest(call=call):
                problem, = self.problems(f"val spec = {call}")
                self.assertTrue(problem.startswith("3: "), problem)
                self.assertIn("ui/motion/Motion.kt", problem)
        self.source("ui/card/Example.kt", "package com.evanaronson.linguize.ui.card\n")
        for layer in ("menu", "accessibility"):
            with self.subTest(layer=layer):
                self.assertEqual(1, len(self.problems("val spec = tween(180)", f"{layer}/Example.kt")))
                self.source(f"{layer}/Example.kt", f"package com.evanaronson.linguize.{layer}\n")

    def test_the_motion_package_and_the_layers_below_ui_are_exempt(self):
        self.assertEqual([], self.problems("val flip = tween<Float>(180)", "ui/motion/Motion.kt"))
        self.assertEqual([], self.problems("fun snap() = snap(1)", "core/Example.kt"))

    def test_specs_in_comments_imports_and_strings_are_not_code(self):
        self.assertEqual([], self.problems('''import androidx.compose.animation.core.tween
/* tween(1) /* spring() */ snap() */ // keyframes { }
val quote = '"' // the string below still starts where it does
val escaped = "\\" tween(1)"
val raw = """ "tween(1)" """"
val name = "a $quote b ${ quote.map { "spring()" } } snap()"'''))
        self.assertEqual(["3: tween: animation specs belong in ui/motion/Motion.kt; use one by name"],
                         self.problems('val shown = "in ${ tween(1) }"'))

    def test_names_that_only_look_like_specs_and_other_timers_pass(self):
        self.assertEqual([], self.problems("fun snap(to: Int) = Unit\nval spring = 1\nsettle.snapTo(0f)\n"
                                         "delay(UNDO_MS)\nhandler.postDelayed(it, 1500)"))

    def test_animations_left_on_the_library_defaults_are_reported(self):
        for call, missing in (
            ("AnimatedVisibility(open) { Text() }", "enter and exit"),
            ("AnimatedVisibility(visible = open, enter = Motion.expandIn()) { }", "exit"),
            ("AnimatedVisibility(open, Modifier, Motion.expandIn()) { }", "exit"),
            ("Crossfade(side, label = f(a, b)) { }", "animationSpec"),
            ("val a by animateFloatAsState(if (open) 1f else 0f, label = \"a, b\")", "animationSpec"),
            ("val a by animateValueAsState<Int, V>(1, Int.VectorConverter)", "animationSpec"),
        ):
            with self.subTest(call=call):
                problem, = self.problems(call)
                self.assertIn(f"without {missing};", problem)

    def test_animations_given_their_motion_pass_by_name_or_position(self):
        self.assertEqual([], self.problems("""AnimatedVisibility(
    visible = open == true, // not enter, exit
    enter = Motion.expandIn(from = Alignment.Top),
    exit = Motion.collapseOut(),
) { return@AnimatedVisibility }
AnimatedVisibility(open, Modifier, Motion.revealIn(), Motion.revealOut()) { }
Crossfade(side, Modifier.semantics { a = 1 }, animationSpec = Motion.flip) { }
val a by animateFloatAsState(if (open) f(1, 2) else 0f, Motion.typingRoom(open), label = "a")
val b by animateValueAsState(1, Int.VectorConverter, Motion.flip)"""))

    def test_colours_alphas_radii_and_sizes_as_numbers_are_reported_in_every_ui_layer(self):
        for line, problem in (
            ("val ink = Color(0xFF111111)", "Color(0x"),
            ("val tint = accent.copy(alpha = 0.3f)", "an alpha as a number"),
            ("val tint = accent.copy(alpha = if (dark) 0.1f else Alphas.scrim)", "an alpha as a number"),
            ("Box(Modifier.alpha(0.5f))", "an alpha as a number"),
            ("val shape = RoundedCornerShape(12.dp)", "RoundedCornerShape with a number"),
            ("val shape = RoundedCornerShape(topEnd = Radii.bar, bottomEnd = 4.dp)", "RoundedCornerShape with a number"),
            ("private val Shape = RoundedCornerShape(50)", "RoundedCornerShape with a number"),
            ("Box(Modifier.padding(8.dp).size(20.dp))", "20.dp is a size"),
            ("Box(Modifier.fillMaxWidth().heightIn(min = 48.dp))", "48.dp is a size"),
            ("Box(Modifier.widthIn(max = if (wide) 96.dp else Sizes.icon))", "96.dp is a size"),
            ("Box(Modifier.requiredSize(24.dp))", "24.dp is a size"),
            ("Box(Modifier.defaultMinSize(minHeight = 40.dp))", "40.dp is a size"),
            ("Box(Modifier.border(1.dp, outline, CircleShape))", "1.dp is a size"),
            ("val edge = BorderStroke(1.dp, outline)", "1.dp is a size"),
            ("Surface(shape = shape, shadowElevation = 6.dp) { }", "6.dp is a size"),
            ("drawLine(grid, from, to, strokeWidth = 1.5.dp.toPx())", "1.5.dp is a size"),
            ("LanguageIcon(code, size = 20.dp)", "20.dp is a size"),
            ("fun Mark(modifier: Modifier = Modifier, size: Dp = 24.dp) { }", "24.dp is a size"),
            ("val width = if (focused) 2.dp else Strokes.hairline", "2.dp is a size"),
            ("Box(Modifier.padding(vertical = 11.dp))", "11.dp is off the spacing scale"),
            ("Spacer(Modifier.height(5.dp))", "5.dp is off the spacing scale"),
            ("Box(Modifier.offset(x = (-12).dp))", "(-12).dp is off the spacing scale"),
            ("Box(Modifier.offset(x = -12.dp))", "-12.dp is off the spacing scale"),
        ):
            with self.subTest(line=line):
                found, = self.problems(line)
                self.assertTrue(found.startswith(f"3: {problem}"), found)
        for layer in ("menu", "accessibility"):
            with self.subTest(layer=layer):
                self.source("ui/card/Example.kt", "package com.evanaronson.linguize.ui.card\n")
                self.assertEqual(1, len(self.problems("val tint = Color(0xFF111111)", f"{layer}/Example.kt")))
                self.source(f"{layer}/Example.kt", f"package com.evanaronson.linguize.{layer}\n")

    def test_spacing_on_the_scale_and_names_pass(self):
        self.assertEqual([], self.problems("""private val BubbleRadius = 18.dp
private val HeaderPull = (-12).dp // out of the card's padding
private val Gap: Dp = 2.5.dp

val shape = RoundedCornerShape(topStart = if (first) Radii.card else 0.dp, topEnd = BubbleRadius)
Column(Modifier.padding(start = 20.dp, top = 6.dp).size(Sizes.icon), Arrangement.spacedBy(8.dp)) {
    Spacer(Modifier.height(16.dp)) // height(11.dp)
    Spacer(Modifier.weight(1f).widthIn(min = 8.dp))
    Text("size(20.dp)", color = tint.copy(alpha = tint.alpha * fade), style = style.copy(lineHeight = 1.5.em))
}
val fade = listOf(container.copy(alpha = 0f), container.copy(alpha = 1f), container.copy(alpha = Alphas.scrim))
val gap = 4.dp.roundToPx()
val padding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
Surface(Modifier.shadow(if (floating) PopupElevation else 0.dp)) { }"""))

    def test_the_theme_and_the_layers_below_ui_are_exempt_from_the_design_rule(self):
        self.assertEqual([], self.problems("private val Ink = Color(0xFF111111)\nval icon = 24.dp", "ui/theme/Theme.kt"))
        self.assertEqual([], self.problems("val copy = state.copy(alpha = 0.3f)", "core/Example.kt"))

    def test_a_file_still_to_convert_passes_until_it_is_converted_or_gone(self):
        listed = ("ui/card/Example.kt",)
        self.assertEqual([], self.problems("val ink = Color(0xFF111111)", unconverted=listed))
        # Only the design rule waits.
        self.assertEqual(1, len(self.problems("val ink = Color(0xFF111111)\nval spec = tween(180)", unconverted=listed)))
        problem, = self.problems("val ink = Linguize.colors.proof", unconverted=listed)
        self.assertIn("remove it from UNCONVERTED", problem)
        _, errors = check(self.repo, ("ui/card/Example.kt", "ui/card/Gone.kt"))
        self.assertEqual(2, len(errors))
        self.assertIn("ui/card/Gone.kt:1: no such file", errors[1])


if __name__ == "__main__":
    unittest.main()
