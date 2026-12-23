"""Regression cases for what check_boards.py says about wording, colours, parts and sources."""

import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

SCRIPT = Path(__file__).parent / "design/check_boards.py"
sys.path.insert(0, str(SCRIPT.parent))

from check_boards import SOURCES, check  # noqa: E402

STRINGS = """<resources>
    <string name="save">Save</string>
    <string name="empty">You haven\\'t saved <b>anything</b> yet &amp; that\\'s fine.</string>
    <string name="since">Since %1$s, %2$d checks</string>
    <plurals name="verbs"><item quantity="one">%d verb</item><item quantity="other">%d verbs</item></plurals>
</resources>"""


class DesignBoardsTest(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.addCleanup(self.folder.cleanup)
        self.repo = Path(self.folder.name)
        self.write("app/src/main/res/values/strings.xml", STRINGS)
        self.boards = {}

    def write(self, relative, text):
        file = self.repo / relative
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(text, encoding="utf-8")

    def board(self, name, body="", sources=(), listed=True):
        self.write(f"design/canvas/{name}.dc.html", f"<!doctype html>\n<x-dc>{body}</x-dc>\n")
        if listed:
            self.boards[name] = list(sources)
            self.write("design/boards/area.json", json.dumps([{"row": "Row", "boards": [
                {"file": file, "title": file, "sources": listing} for file, listing in self.boards.items()]}]))

    def source(self, relative, text="@Composable\nfun Screen() {}\n"):
        self.write(SOURCES / relative, text)

    def errors(self):
        return check(self.repo)[1]

    def assert_error(self, *parts):
        errors = self.errors()
        self.assertEqual(1, len(errors), errors)
        for part in parts:
            self.assertIn(part, errors[0])

    def assert_fine(self):
        self.assertEqual([], self.errors())

    def test_reports_path_line_and_nonzero_exit(self):
        self.board("Words", '\n<button data-str="save">Keep</button>')
        result = subprocess.run([sys.executable, str(SCRIPT), "--root", str(self.repo)], capture_output=True, text=True)
        self.assertEqual(1, result.returncode)
        self.assertEqual('design/canvas/Words.dc.html:3: data-str="save" says "Keep"; the app says "Save"\n', result.stderr)

    def test_agreement_exits_zero_and_counts_the_boards(self):
        self.board("Words", '<button data-str="save">Save</button>')
        result = subprocess.run([sys.executable, str(SCRIPT), "--root", str(self.repo)], capture_output=True, text=True)
        self.assertEqual(0, result.returncode, result.stderr)
        self.assertIn("1 boards agree", result.stdout)

    # ---- Wording ----

    def test_entities_nested_markup_and_line_breaks_read_as_the_text_they_draw(self):
        self.board("Words", '<p data-str="empty">You haven&#39;t saved <strong>anything</strong>\n     yet &amp; that\'s fine.</p>')
        self.assert_fine()

    def test_an_element_ends_where_its_own_tag_does(self):
        self.board("Words", '<label data-str="save">Save<input value="x"><span></span></label><p>Not part of it</p>')
        self.assert_fine()

    def test_placeholders_stand_for_any_text_but_not_for_none(self):
        self.board("Words", '<p data-str="since">Since Jun 3, 14 checks</p><p data-str="since">Since {{day}}, {{count}} checks</p>')
        self.assert_fine()
        self.board("Words", '<p data-str="since">Since , 14 checks</p>')
        self.assert_error('data-str="since"', "Since %1$s, %2$d checks")

    def test_a_plural_may_use_any_of_its_quantities(self):
        self.board("Words", '<p data-str="verbs">1 verb</p><p data-str="verbs">5 verbs</p>')
        self.assert_fine()
        self.board("Words", '<p data-str="verbs">5 words</p>')
        self.assert_error('data-str="verbs"', "%d verbs")

    def test_text_that_is_one_binding_is_left_to_the_browser(self):
        self.board("Words", '<p data-str="save">{{label}}</p><i data-str-label="save" aria-label="{{label}}"></i>')
        self.assert_fine()

    def test_a_label_is_read_from_aria_label(self):
        self.board("Words", '<button data-str-label="save" aria-label="Save"><i></i></button>')
        self.assert_fine()
        self.board("Words", '<button data-str-label="save"><i></i>Save</button>')
        self.assert_error('data-str-label="save"', 'says ""')

    def test_a_name_the_app_no_longer_has_is_reported(self):
        self.board("Words", '<p data-str="gone">Save</p>')
        self.assert_error('data-str="gone"', "names no string")

    # ---- Colours ----

    def test_raw_colours_are_reported_wherever_a_board_puts_style(self):
        for style, colour in (("color: #C2341D", "#C2341D"), ("background: rgb(0 0 0 / 0.3)", "rgb(0 0 0 / 0.3)"),
                              ("fill: hsl(10, 80%, 40%)", "hsl(10, 80%, 40%)"), ("border: 1px solid Tomato", "Tomato")):
            with self.subTest(style):
                self.board("Words", f'\n<p style="{style}">x</p>')
                self.assert_error("Words.dc.html:3", colour)
                self.board("Words", f"<style>\n.a {{ padding: 0 }}\n.b {{ {style}; }}\n</style>")
                self.assert_error("Words.dc.html:4", colour)

    def test_an_area_stylesheet_is_checked_and_kit_generated_and_phones_are_not(self):
        rule = ".words:hover { color: var(--ink); background: white }"
        self.board("PhoneHome", '<p style="color: white">x</p>')
        self.write("design/canvas/kit.css", rule)
        self.write("design/canvas/generated/tokens.css", rule)
        self.assert_fine()
        self.write("design/canvas/words.css", "/* white\n#fff */\n" + rule)
        self.assert_error("words.css:3", "background uses white")

    def test_words_that_only_look_like_colours_are_not(self):
        self.board("Words", """<style>
            #abc .red, .tan:hover { color: var(--red); background: color-mix(in srgb, var(--proof) 45%, transparent); }
            .a { animation: tan 1s; content: "#fff"; border-color: currentColor; mask-image: linear-gradient(#000, transparent) }
            @media (min-width: 100px) { .b { background: url(red.svg) } }
        </style><p style="color: {{white}}; height: {{red}}">x</p>""")
        self.assert_fine()

    # ---- Parts, boards and sources ----

    def test_an_imported_part_needs_a_board(self):
        self.board("Words", '<dc-import name="AppBar"></dc-import><dc-import name="{{part}}"></dc-import>')
        self.assert_error('<dc-import name="AppBar">', "no AppBar.dc.html")

    def test_every_board_is_listed_once_and_every_listing_has_its_board(self):
        self.board("Words")
        self.board("Loose", listed=False)
        self.assert_error("Loose.dc.html", "in no design/boards/*.json")
        (self.repo / "design/canvas/Loose.dc.html").unlink()
        self.write("design/boards/other.json", '[{"row": "Row", "boards": [{"file": "Words", "title": "Words"}]}]')
        self.assert_error("other.json", "Words is already in design/boards/area.json")
        self.write("design/boards/other.json", '[{"row": "Row", "boards": [{"file": "Gone", "title": "Gone"}]}]')
        self.assert_error("other.json", "Gone has no design/canvas/Gone.dc.html")

    def test_a_board_list_that_is_not_json_is_reported(self):
        self.board("Words")
        self.write("design/boards/other.json", "[{]")
        self.assert_error("other.json", "can't be read as JSON")

    def test_a_listed_source_must_exist(self):
        self.board("Words", sources=["ui/words/WordsScreen.kt"])
        self.assert_error("Words lists ui/words/WordsScreen.kt")

    def test_every_composable_file_is_the_source_of_a_board(self):
        self.source("ui/words/WordsScreen.kt")
        self.board("Words", sources=["ui/words/WordsScreen.kt"])
        self.assert_fine()
        self.source("menu/Card.kt")
        self.assert_error("menu/Card.kt", "no board")

    def test_only_code_makes_a_file_composable(self):
        self.board("Words")
        self.source("ui/words/WordsViewModel.kt", '/** Read by an @Composable. */\n// @Composable\nval name = "@Composable"\n')
        self.source("core/Example.kt")
        self.assert_fine()


if __name__ == "__main__":
    unittest.main()
