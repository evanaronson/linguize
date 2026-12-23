#!/usr/bin/env python3
"""Checks design/canvas against the app without a browser: wording, colours, parts and sources.

    python3 scripts/design/check_boards.py [--root FOLDER]          one line per problem, and exit 1 if there is any

- data-str="name" holds the app's string, and data-str-label="name" its aria-label. %1$s and {{x}} stand for any text;
  text that is one {{binding}} comes from LZ.s() and isn't read.
- Colours come from generated/tokens.css: kit.css may mix its own, and Phone*.dc.html draw other apps.
- <dc-import name="X"> has a board, every board is in one design/boards/*.json, and every board there has a file.
- Every Kotlin file listed exists, and every file with an @Composable under ui, menu or accessibility is listed.
"""
import argparse
import json
import re
import sys
from html.parser import HTMLParser
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import generate  # noqa: E402
from check_architecture import code_only  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
SOURCES = Path("app/src/main/java/com/evanaronson/linguize")
SCREENS = ("ui", "menu", "accessibility")
BOARD = ".dc.html"
VOID = {"area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "source", "track", "wbr"}

BINDING = re.compile(r"\{\{.*?\}\}", re.S)
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[sd]")
DECLARATION = re.compile(r"(?<![\w-])([\w-]+)\s*:\s*([^;{}]*)(?=[;}]|\Z)")
COLOUR = re.compile(r"#[0-9a-f]{3,8}\b|(?<![\w-])(?:rgba?|hsla?|hwb|lab|lch|oklab|oklch|color)\([^)]*\)", re.I)
# Properties that take a colour, where a word such as red is one.
COLOURED = re.compile(r"^--|color|background|border|outline|shadow|fill|stroke|decoration|rule")
NAMED = re.compile(r"(?<![\w-])(?:" + "|".join("""
    aliceblue antiquewhite aqua aquamarine azure beige bisque black blanchedalmond blue blueviolet brown burlywood
    cadetblue chartreuse chocolate coral cornflowerblue cornsilk crimson cyan darkblue darkcyan darkgoldenrod darkgr[ae]y
    darkgreen darkkhaki darkmagenta darkolivegreen darkorange darkorchid darkred darksalmon darkseagreen darkslateblue
    darkslategr[ae]y darkturquoise darkviolet deeppink deepskyblue dimgr[ae]y dodgerblue firebrick floralwhite forestgreen
    fuchsia gainsboro ghostwhite gold goldenrod gr[ae]y green greenyellow honeydew hotpink indianred indigo ivory khaki
    lavender lavenderblush lawngreen lemonchiffon lightblue lightcoral lightcyan lightgoldenrodyellow lightgr[ae]y
    lightgreen lightpink lightsalmon lightseagreen lightskyblue lightslategr[ae]y lightsteelblue lightyellow lime
    limegreen linen magenta maroon mediumaquamarine mediumblue mediumorchid mediumpurple mediumseagreen mediumslateblue
    mediumspringgreen mediumturquoise mediumvioletred midnightblue mintcream mistyrose moccasin navajowhite navy oldlace
    olive olivedrab orange orangered orchid palegoldenrod palegreen paleturquoise palevioletred papayawhip peachpuff peru
    pink plum powderblue purple rebeccapurple red rosybrown royalblue saddlebrown salmon sandybrown seagreen seashell
    sienna silver skyblue slateblue slategr[ae]y snow springgreen steelblue tan teal thistle tomato turquoise violet wheat
    white whitesmoke yellow yellowgreen""".split()) + r")(?![\w-])", re.I)


def tidy(text):
    return " ".join(text.split())


def is_binding(text):
    return BINDING.fullmatch(text.strip()) is not None


def matches(text, wording):
    """Whether [text] is the app's [wording], with anything where it has a placeholder."""
    parts = [re.escape(part.replace("%%", "%")) for part in PLACEHOLDER.split(tidy(wording))]
    return re.fullmatch(".+?".join(parts), tidy(text), re.S) is not None


def raw_colours(css):
    """(line, property, colour) for each colour written out in [css]."""
    def blank(match):
        return re.sub(r"[^\n]", " ", match.group())
    css = re.sub(r"/\*.*?\*/", blank, css, flags=re.S)
    css = re.sub(r"\{\{.*?\}\}|\"[^\"]*\"|'[^']*'|url\([^)]*\)", blank, css, flags=re.S)
    for declaration in DECLARATION.finditer(css):
        name, value = declaration.group(1).lower(), re.sub(r"--[\w-]+", "", declaration.group(2))
        if "mask" in name:  # A mask only reads how opaque a colour is.
            continue
        found = [match.group() for match in COLOUR.finditer(value)]
        if COLOURED.search(name):
            found += [match.group() for match in NAMED.finditer(COLOUR.sub("", value))]
        for colour in found:
            yield css.count("\n", 0, declaration.start()) + 1, name, colour


class Board(HTMLParser):
    """What one board says and uses: [wording] is (line, attribute, name, text), [styles] is (line, css)."""

    def __init__(self, source):
        super().__init__(convert_charrefs=True)
        self.wording, self.styles, self.parts, self.open = [], [], [], []
        self.feed(source)
        self.close()
        while self.open:
            self.leave()

    def handle_starttag(self, tag, attrs):
        line, attrs = self.getpos()[0], {name: value or "" for name, value in attrs}
        if tag == "dc-import":
            self.parts.append((line, attrs.get("name", "")))
        if "style" in attrs:
            self.styles.append((line, attrs["style"]))
        if "data-str-label" in attrs:
            self.wording.append((line, "data-str-label", attrs["data-str-label"], attrs.get("aria-label", "")))
        element = {"tag": tag, "line": line, "name": attrs.get("data-str"), "text": []}
        self.open.append(element)
        if tag in VOID:
            self.leave()

    def handle_startendtag(self, tag, attrs):
        self.handle_starttag(tag, attrs)
        # HTML ignores the slash of <div/>; only a void element ends there, and it already has.

    def handle_endtag(self, tag):
        if any(element["tag"] == tag for element in self.open):
            while self.leave() != tag:
                pass

    def handle_data(self, data):
        if self.open and self.open[-1]["tag"] == "style":
            self.styles.append((self.getpos()[0], data))
        for element in self.open:
            element["text"].append(data)

    def leave(self):
        element = self.open.pop()
        if element["name"] is not None:
            self.wording.append((element["line"], "data-str", element["name"], "".join(element["text"])))
        return element["tag"]


def app_wording(root):
    """Every string's possible texts, by name: a plural has one for each quantity, an array one for each item."""
    generate.RES = root / "app/src/main/res"
    values, plurals, arrays = generate.strings()
    return {**{name: [text] for name, text in values.items()}, **{name: list(forms.values()) for name, forms in plurals.items()}, **arrays}


def check(root):
    """The number of boards, and what is wrong with them."""
    canvas = root / "design/canvas"
    errors = []
    app = app_wording(root)
    boards = {path.name.removesuffix(BOARD): path for path in sorted(canvas.glob(f"*{BOARD}"))}

    for name, path in boards.items():
        where = path.relative_to(root)
        board = Board(path.read_text(encoding="utf-8"))
        for line, attribute, string, text in sorted(board.wording):
            if string not in app:
                errors.append(f"{where}:{line}: {attribute}=\"{string}\" names no string in the app")
            elif not is_binding(text) and not any(matches(text, wording) for wording in app[string]):
                errors.append(f"{where}:{line}: {attribute}=\"{string}\" says \"{tidy(text)}\"; the app says \"{tidy(app[string][-1])}\"")
        for line, part in board.parts:
            if "{{" not in part and part not in boards:
                errors.append(f"{where}:{line}: <dc-import name=\"{part}\"> has no {part}{BOARD}")
        if not name.startswith("Phone"):
            for start, css in board.styles:
                for line, prop, colour in raw_colours(css):
                    errors.append(f"{where}:{start + line - 1}: {prop} uses {colour}; use a colour from generated/tokens.css")

    for path in sorted(canvas.glob("*.css")):
        if path.name != "kit.css":
            for line, prop, colour in raw_colours(path.read_text(encoding="utf-8")):
                errors.append(f"{path.relative_to(root)}:{line}: {prop} uses {colour}; use a colour from generated/tokens.css")

    listed, sources = {}, set()
    for path in sorted((root / "design/boards").glob("*.json")):
        where = path.relative_to(root)
        try:
            rows = json.loads(path.read_text(encoding="utf-8"))
        except ValueError as error:
            errors.append(f"{where}: can't be read as JSON: {error}")
            continue
        for board in (board for row in rows for board in row["boards"]):
            name = board["file"]
            if name in listed:
                errors.append(f"{where}: {name} is already in {listed[name]}")
            listed.setdefault(name, where)
            if name not in boards:
                errors.append(f"{where}: {name} has no design/canvas/{name}{BOARD}")
            for source in board.get("sources", []):
                sources.add(source)
                if not (root / SOURCES / source).is_file():
                    errors.append(f"{where}: {name} lists {source}, which doesn't exist")
    errors += [f"{boards[name].relative_to(root)}: in no design/boards/*.json" for name in boards if name not in listed]

    for folder in SCREENS:
        for path in sorted((root / SOURCES / folder).rglob("*.kt")):
            source = path.relative_to(root / SOURCES).as_posix()
            if source not in sources and re.search(r"@Composable\b", code_only(path.read_text(encoding="utf-8"))):
                errors.append(f"{SOURCES / source}: has an @Composable, and no board in design/boards/*.json lists it as a source")
    return len(boards), errors


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--root", type=Path, default=ROOT)
    count, errors = check(parser.parse_args().root.resolve())
    for error in errors:
        print(error, file=sys.stderr)
    if errors:
        raise SystemExit(1)
    print(f"{count} boards agree with the app: wording, colours, parts and sources.")


if __name__ == "__main__":
    main()
