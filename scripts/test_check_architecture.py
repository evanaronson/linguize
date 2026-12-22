"""Regression cases for import parsing, the motion rule and the gate's failure behavior."""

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

    def motion(self, body, relative="ui/card/Example.kt"):
        """The problems in [body], placed on line 3 of a UI file, without the file's path."""
        package = ".".join(("com.evanaronson.linguize", *Path(relative).parts[:-1]))
        self.source(relative, f"package {package}\n\n{body}\n")
        _, errors = check(self.repo)
        return [error.split(relative + ":", 1)[1] for error in errors]

    def test_every_raw_animation_spec_is_reported_in_every_ui_layer(self):
        calls = ("tween(180)", "spring()", "snap<Float>()", "keyframes { durationMillis = 90 }",
                 "keyframes<Pair<Int, Int>> { }", "TweenSpec<Float>(90)", "SpringSpec<Float>()",
                 "KeyframesSpec(config)", "infiniteRepeatable(flip)", "androidx.compose.animation.core.tween(180)")
        for call in calls:
            with self.subTest(call=call):
                problem, = self.motion(f"val spec = {call}")
                self.assertTrue(problem.startswith("3: "), problem)
                self.assertIn("ui/motion/Motion.kt", problem)
        self.source("ui/card/Example.kt", "package com.evanaronson.linguize.ui.card\n")
        for layer in ("menu", "accessibility"):
            with self.subTest(layer=layer):
                self.assertEqual(1, len(self.motion("val spec = tween(180)", f"{layer}/Example.kt")))
                self.source(f"{layer}/Example.kt", f"package com.evanaronson.linguize.{layer}\n")

    def test_the_motion_package_and_the_layers_below_ui_are_exempt(self):
        self.assertEqual([], self.motion("val flip = tween<Float>(180)", "ui/motion/Motion.kt"))
        self.assertEqual([], self.motion("fun snap() = snap(1)", "core/Example.kt"))

    def test_specs_in_comments_imports_and_strings_are_not_code(self):
        self.assertEqual([], self.motion('''import androidx.compose.animation.core.tween
/* tween(1) /* spring() */ snap() */ // keyframes { }
val quote = '"' // the string below still starts where it does
val escaped = "\\" tween(1)"
val raw = """ "tween(1)" """"
val name = "a $quote b ${ quote.map { "spring()" } } snap()"'''))
        self.assertEqual(["3: tween: animation specs belong in ui/motion/Motion.kt; use one by name"],
                         self.motion('val shown = "in ${ tween(1) }"'))

    def test_names_that_only_look_like_specs_and_other_timers_pass(self):
        self.assertEqual([], self.motion("fun snap(to: Int) = Unit\nval spring = 1\nsettle.snapTo(0f)\n"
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
                problem, = self.motion(call)
                self.assertIn(f"without {missing};", problem)

    def test_animations_given_their_motion_pass_by_name_or_position(self):
        self.assertEqual([], self.motion("""AnimatedVisibility(
    visible = open == true, // not enter, exit
    enter = Motion.expandIn(from = Alignment.Top),
    exit = Motion.collapseOut(),
) { return@AnimatedVisibility }
AnimatedVisibility(open, Modifier, Motion.revealIn(), Motion.revealOut()) { }
Crossfade(side, Modifier.semantics { a = 1 }, animationSpec = Motion.flip) { }
val a by animateFloatAsState(if (open) f(1, 2) else 0f, Motion.typingRoom(open), label = "a")
val b by animateValueAsState(1, Int.VectorConverter, Motion.flip)"""))


if __name__ == "__main__":
    unittest.main()
