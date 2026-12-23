"""The design scripts: what's generated from the app, and moving files to a canvas and back."""

from pathlib import Path
import json
import re
import subprocess
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(Path(__file__).with_name("design")))
import canvas
import generate


class GenerateTest(unittest.TestCase):
    def test_a_motion_value_can_be_arithmetic_on_the_ones_above_it(self):
        values = generate.motion_values("const val EXPAND_MILLIS = 220\nconst val WAIT_MILLIS = 320L\nconst val RATIO = 1f\n"
                                        "const val SETTLE_MILLIS = 2 * EXPAND_MILLIS + WAIT_MILLIS\n")
        self.assertEqual({"EXPAND_MILLIS": 220, "WAIT_MILLIS": 320, "RATIO": 1, "SETTLE_MILLIS": 760}, values)

    def test_a_motion_value_it_cannot_read_stops_it(self):
        with self.assertRaises(SystemExit):
            generate.motion_values("const val EXPAND_MILLIS = duration()\n")

    def test_a_spring_becomes_a_curve_from_nothing_to_all(self):
        millis, curve = generate.spring_css(400)
        self.assertTrue(300 < millis < 600)
        self.assertTrue(curve.startswith("linear(0, ") and curve.endswith(", 1)"))

    def test_an_unknown_colour_stops_it(self):
        self.assertEqual("#0f1214", generate.css_color("Color(0xFF0F1214)", {}))
        self.assertEqual("#0f121480", generate.css_color("Color(0x800F1214)", {}))
        with self.assertRaises(SystemExit):
            generate.css_color("someColor()", {})


class CanvasTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.there = self.root / "there"
        for path, text in {"design/canvas/Words.dc.html": board("one\ntwo\nthree\nfour\nfive"), "design/canvas/kit.css": ".row {}\n",
                           "design/canvas/generated/icons.css": 'x { src: url("../fonts/A.woff2") }\n', "design/canvas/fonts/A.woff2": "font",
                           "design/boards/app.json": json.dumps([{"row": "Words", "boards": [
                               {"file": "Words", "title": "Words", "app": "words", "sources": ["ui/words/WordsScreen.kt"]}]}]),
                           "design/canvases/reference.json": json.dumps({"url": "https://example.com", "createdAt": "2026-01-01T00:00:00Z"}),
                           f"{canvas.SOURCES}/ui/words/WordsScreen.kt": "fun Words() {}\n"}.items():
            (self.root / path).parent.mkdir(parents=True, exist_ok=True)
            (self.root / path).write_text(text)
        for name, path in {"ROOT": ".", "CANVAS": "design/canvas", "STAGE": "design/.runtime/publish", "RECORDS": "design/canvases",
                           "DRAFTS": "design/drafts"}.items():
            patch = mock.patch.object(canvas, name, (self.root / path).resolve())
            patch.start()
            self.addCleanup(patch.stop)
        patch = mock.patch("builtins.print", side_effect=lambda *text: self.printed.append(" ".join(map(str, text))))
        self.printed = []
        patch.start()
        self.addCleanup(patch.stop)
        self.git("init", "-q")
        self.commit()
        canvas.uploaded("reference", "fonts/A.woff2", "ab12")
        canvas.sent("reference")

    def git(self, *command):
        subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@example.com", *command], cwd=self.root, check=True, capture_output=True)

    def commit(self):
        self.git("add", "-A")
        self.git("commit", "-qm", "x", "--allow-empty")

    def words(self):
        return self.root / "design/canvas/Words.dc.html"

    def on_canvas(self, name, text):
        (self.there / "project" / name).parent.mkdir(parents=True, exist_ok=True)
        (self.there / "project" / name).write_text(text)

    def to_send(self):
        canvas.prepare("reference")
        return json.loads((canvas.STAGE / "files.json").read_text())

    def test_only_what_changed_is_sent_and_a_removed_file_goes(self):
        self.assertEqual({}, self.to_send())
        self.words().write_text(board("one"))
        (self.root / "design/canvas/kit.css").unlink()
        self.assertEqual({"project/Words.dc.html": "project/Words.dc.html", "project/kit.css": None}, self.to_send())

    def test_sent_waits_for_a_commit_that_later_merges_can_compare_with(self):
        self.words().write_text(board("changed"))
        with self.assertRaises(SystemExit):
            canvas.sent("reference")
        self.commit()
        canvas.sent("reference")
        self.assertEqual({}, self.to_send())

    def test_a_font_is_sent_by_its_upload_and_asked_for_again_when_it_changes(self):
        self.to_send()
        self.assertIn('url("/_blob/ab12")', (canvas.STAGE / "project/generated/icons.css").read_text())
        (self.root / "design/canvas/fonts/A.woff2").write_text("another font")
        self.to_send()
        self.assertTrue(any(line.startswith("Upload design/canvas/fonts/A.woff2") for line in self.printed))

    def test_the_apps_pictures_have_a_page_of_their_own(self):
        picture = self.root / "app/build/screens/words-light.png"
        picture.parent.mkdir(parents=True)
        picture.write_bytes(b"\x89PNG\r\n\x1a\n\0\0\0\rIHDR" + (1080).to_bytes(4, "big") + (2400).to_bytes(4, "big"))
        with mock.patch.object(canvas, "SHOTS", picture.parent):
            self.to_send()
            self.assertTrue(any(line.startswith("Upload app/build/screens/words-light.png") for line in self.printed))
            canvas.uploaded("reference", "app/words-light.png", "cd34")
        self.assertEqual({"project/App-Words.dc.html", "project/canvas.json"}, set(self.to_send()))
        self.assertIn('src="/_blob/cd34"', (canvas.STAGE / "project/App-Words.dc.html").read_text())
        boards = json.loads((canvas.STAGE / "project/canvas.json").read_text())["boards"]
        self.assertEqual((360, 800), (boards["App-Words.dc.html"]["w"], boards["App-Words.dc.html"]["h"]))
        self.assertEqual(("app", "real"), (boards["Words.dc.html"]["page"], boards["App-Words.dc.html"]["page"]))

    def test_a_page_is_screens_with_rows_and_the_map_shows_each_screen_as_it_normally_looks(self):
        main = '<!doctype html>\n<html>\n<head>\n<title>Linguize</title>\n<link rel="stylesheet" href="kit.css">\n</head>\n' + board("main")
        for name, text in {"Main": main, "Chats": board("chats").replace('"$preview"', '"state":{"default":"a \\"list\\""},"openRow":{"default":""},"$preview"'),
                           "ChatsEmpty": board("none"), "Thread": board("thread"), "Drawn": board("piece")}.items():
            (self.root / f"design/canvas/{name}.dc.html").write_text(text)
        for area, rows in {"app": [{"section": "Use the app", "row": "Click", "boards": [{"file": "Main", "title": "The app"}]}],
                           "chat": [{"section": "Chats", "row": "The screen", "boards": [{"file": "Chats", "title": "Chats"}]},
                                    {"row": "Empty", "boards": [{"file": "ChatsEmpty", "title": "None"}]},
                                    {"section": "A chat", "row": "The screen", "boards": [{"file": "Thread", "title": "A chat"}]}],
                           "words": [{"section": "Words", "row": "The screen", "boards": [{"file": "Words", "title": "Words"}]}],
                           "pieces": [{"section": "Pieces", "row": "Drawn", "boards": [{"file": "Drawn", "title": "Drawn"}]}]}.items():
            (self.root / f"design/boards/{area}.json").write_text(json.dumps(rows))
        self.to_send()
        drawn = (canvas.STAGE / "project/Map.dc.html").read_text()
        self.assertEqual(["Chats", "Thread", "Words"], re.findall(r'<a class="map__screen" href="(\w+).dc.html"', drawn))
        self.assertIn('name="Chats" dark="{{dark}}" state="a &quot;list&quot;" hint-size', drawn)
        index = json.loads((canvas.STAGE / "project/canvas.json").read_text())
        self.assertEqual(["Start here", "Chat", "Progress › Words", "Extra: pieces"], [page["name"] for page in index["pages"]])
        self.assertEqual("app", index["boards"]["Map.dc.html"]["page"])
        texts = [note["text"] for note in sorted(index["notes"].values(), key=lambda note: (note["x"], note["y"])) if note["page"] == "chat"]
        self.assertEqual(["Chats", "The screen", "Empty", "A chat", "The screen"], texts)

    def test_an_edit_on_the_canvas_is_taken(self):
        self.on_canvas("Words.dc.html", board("one\nTWO\nthree\nfour\nfive"))
        canvas.pull("reference", self.there)
        self.assertIn("TWO", self.words().read_text())

    def test_edits_in_both_places_are_merged(self):
        self.words().write_text(board("one\ntwo\nthree\nfour\nFIVE"))
        self.on_canvas("Words.dc.html", board("ONE\ntwo\nthree\nfour\nfive"))
        canvas.pull("reference", self.there)
        self.assertEqual(board("ONE\ntwo\nthree\nfour\nFIVE"), self.words().read_text())

    def test_a_generated_file_is_never_taken_from_the_canvas(self):
        self.on_canvas("generated/icons.css", "changed")
        canvas.pull("reference", self.there)
        self.assertIn("../fonts/A.woff2", (self.root / "design/canvas/generated/icons.css").read_text())

    def test_a_draft_sends_todays_app_the_new_one_and_only_what_they_use(self):
        for path, text in {"design/canvas/Main.dc.html": '<head></head>LZ.nav.startApp();<dc-import name="WordsScreen">' + board("app"),
                           "design/canvas/WordsScreen.dc.html": '<link rel="stylesheet" href="kit.css">' + board("today"),
                           "design/canvas/generated/tokens.json": "{}",
                           "design/drafts/words/AfterWordsScreen.dc.html": board("new"),
                           "design/drafts/words/after.css": "", "design/drafts/words/after.js": "",
                           "design/drafts/words/boards.json": json.dumps({"title": "Words", "start": "progress", "rows": [
                               {"row": "Try it", "why": "Why", "boards": [{"file": "Main", "title": "Before"}, {"file": "AfterMain", "title": "After"}]}],
                               "round": "Round 2", "earlier": [{"round": "Round 1", "rows": [{"row": "Words", "why": "Why", "boards": [{"file": "Round1Words", "title": "Spanish"}]}]}]}),
                           "design/drafts/words/Round1Words.dc.html": board("old"),
                           "design/canvases/words.json": json.dumps({"url": "https://example.com", "createdAt": "2026-01-01T00:00:00Z", "draft": "words", "assets": {}})}.items():
            (self.root / path).parent.mkdir(parents=True, exist_ok=True)
            (self.root / path).write_text(text)
        files = canvas.canvas_files(canvas.load("words"))
        self.assertIn(b'name="WordsScreen"', files["Main.dc.html"])
        self.assertIn(b'name="AfterWordsScreen"', files["AfterMain.dc.html"])
        self.assertIn("kit.css", files)
        self.assertNotIn("Words.dc.html", files)
        pages = {name: place["page"] for name, place in json.loads(files["canvas.json"])["boards"].items()}
        self.assertEqual({"Main.dc.html": "round", "AfterMain.dc.html": "round", "WordsScreen.dc.html": "parts", "AfterWordsScreen.dc.html": "parts",
                          "Round1Words.dc.html": "round-1"}, pages)
        self.assertEqual(["Round 2", "Round 1"], [page["name"] for page in json.loads(files["canvas.json"])["pages"]][:2])

    def test_affected_names_the_prototypes_of_changed_kotlin(self):
        canvas.affected("reference")
        self.assertEqual([], self.printed)
        (self.root / canvas.SOURCES / "ui/words/WordsScreen.kt").write_text("fun Words() { }\n")
        self.commit()
        canvas.affected("reference")
        self.assertEqual(["Words: ui/words/WordsScreen.kt"], self.printed)


def board(text):
    return f'<x-dc>\n{text}\n</x-dc>\n<script data-props=\'{{"$preview":{{"width":360,"height":800}}}}\'></script>\n'


if __name__ == "__main__":
    unittest.main()
