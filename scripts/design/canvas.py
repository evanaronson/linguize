#!/usr/bin/env python3
"""Keeps a claude.ai canvas and design/canvas the same. A session sends and reads the files; this says which.

    python3 scripts/design/canvas.py prepare [NAME]          stages what the canvas should hold, and lists what to send
    python3 scripts/design/canvas.py sent [NAME]             records it as sent
    python3 scripts/design/canvas.py pull [NAME] FOLDER      brings edits made on the canvas (its files, read into FOLDER) here
    python3 scripts/design/canvas.py affected [NAME]         the prototypes whose Kotlin source changed since it was sent
    python3 scripts/design/canvas.py uploaded [NAME] FILE ID records a font's or picture's upload

NAME is a record in design/canvases (reference if left out). Each design/boards/<area>.json is a page of the
canvas; its rows and boards keep their order. A "section" starts a screen, whose first board is the screen as it normally
looks. The first page's map shows that board of every section, and the last page the app's own pictures: both are made here.

A record with a "draft" is a canvas that puts today's screens beside new ones, from design/drafts/<draft>: its boards.json
has the rows, and its After<Screen> boards take their screen's place in a second phone, AfterMain, made here from Main.
"""
import hashlib
import html
import json
import math
import re
import shutil
import subprocess
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CANVAS = ROOT / "design/canvas"
STAGE = ROOT / "design/.runtime/publish"
RECORDS = ROOT / "design/canvases"
DRAFTS = ROOT / "design/drafts"
SOURCES = Path("app/src/main/java/com/evanaronson/linguize")
SHOTS = ROOT / "app/build/screens"
PER_PUBLISH = 250
BINARY = {".woff2", ".webp"}
TOKENS = "ds/linguize/tokens.json"
PICTURE = """<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<style>
body{{margin:0}}
</style>
</helmet>
<img src="/_blob/{id}" alt="{title}" width="{width}" height="{height}" style="display:block">
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":{width},"height":{height}}}}}'>
// The real screen, drawn by {shot} in app/src/test/…/design. Not a design to edit: canvas.py makes this from the app.
class Component extends DCLogic {{}}
</script>
</body>
</html>
"""
MAP = """<!doctype html>
<html lang="en">
<head>
{head}
</head>
<body>
<x-dc>
<helmet>
<style>
body{{margin:0}}
</style>
</helmet>
<div class="map" data-theme="{{{{theme}}}}">
{parts}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"dark":{{"editor":"boolean","default":false}},"$preview":{{"width":{width},"height":{height}}}}}'>
// Not a design to edit: canvas.py makes this from design/boards. Its styles are in map.css.
class Component extends DCLogic {{ renderVals() {{ return {{ dark: LZ.theme(this) === 'dark', theme: LZ.theme(this) }}; }} }}
</script>
</body>
</html>
"""
MAP_SCREEN = """<a class="map__screen" href="{file}.dc.html"><span class="map__frame" aria-hidden="true" inert=""><span class="map__drawn{look}">\
<dc-import name="{file}" dark="{{{{dark}}}}"{props} hint-size="{width}px,800px"></dc-import></span></span><span class="t-title-medium">{name}</span></a>"""
# In the app's own order: what it's for, its four tabs with Progress's larger views under it, and Settings.
PAGES = [("app", "Start here"), ("card", "Check card"), ("chat", "Chat"), ("notes", "Notes"), ("progress", "Progress"),
         ("words", "Progress › Words"), ("conjugations", "Progress › Conjugations"), ("patterns", "Progress › Patterns"),
         ("history", "History"), ("settings", "Settings"), ("pieces", "Extra: pieces"), ("phone", "Extra: the phone")]
PICTURES = ("real", "Extra: the real app")
NOT_FEATURES = {"app", "pieces", "phone"}
GUIDE = """Start with the first phone. It’s the whole app, and everything in it works.

The pages follow the app: one page for each part. A big heading is a screen. Its first row is the screen as it normally looks. The rows under it are its menus, and what it shows when something is empty, loading or failed.

You can skip the pages named Extra."""
# The owner's Linguize design system. The tokens sent are the app's own (generated/tokens.json), not a copy of its.
DESIGN_SYSTEM = "https://claude.ai/artifact/3VqYWCoVKABdunABdjtm4v"
GAP, ROW_GAP, SECTION_GAP = 80, 200, 480
# Headings read from far out, where a whole page is in view: a screen's, and a row's. Each is (text size, room for it).
SECTION, ROW = (144, 240), (64, 250)
# A draft's rows: where the reason and the boards start, under the heading. Zoomed out, a board's name needs 220 above it.
WHY_TOP, BOARDS_TOP, NOTE_WIDTH = 100, 540, 800
PARTS_WIDTH = 6000
MAP_WIDTH, MAP_LINE = 1704, 516
WINDOW = 1.6


def board_source(name, draft=None):
    return source_of(f"{name}.dc.html", draft).read_text()


def source_of(path, draft=None):
    """A file of the draft, else of the app's prototypes."""
    own = DRAFTS / draft / path if draft else None
    return own if own and own.exists() else CANVAS / path


def size(name, draft=None):
    match = re.search(r'"\$preview":\{"width":(\d+),"height":(\d+)\}', board_source(name, draft))
    if not match:
        raise SystemExit(f"{name}.dc.html has no $preview size")
    return int(match.group(1)), int(match.group(2))


def areas():
    """Each page's rows of boards: (area, title, rows)."""
    for area, title in PAGES:
        path = ROOT / f"design/boards/{area}.json"
        if path.exists():
            yield area, title, json.loads(path.read_text())


def shots():
    """The app's own pictures shown beside the prototypes: {board: picture}. A board names one as "app"."""
    return {board["file"]: board["app"] for _, _, rows in areas() for row in rows for board in row["boards"] if "app" in board}


def png_size(content):
    """In dp: ScreenShots draws three pixels for each."""
    return tuple(int.from_bytes(content[at:at + 4], "big") // 3 for at in (16, 20))


def canvas_index(record):
    created_at = record["createdAt"]
    boards, order, notes, pages = {}, [], {}, []

    def page(area, title, rows):
        """Rows of (section or None, heading, [(file, title, size, whether it works)]). A section's rows make a block, and the
        blocks go beside each other, then under, so that a page is about as wide as a window is for its height."""
        pages.append({"id": area, "name": title})
        blocks = []
        for row in rows:
            blocks.append([row]) if row[0] or not blocks else blocks[-1].append(row)
        sizes = [(max([sum(max(width, 240) + GAP for _, _, (width, _), _ in shown) - GAP for _, _, shown in block]
                      + [len(section or "") * SECTION[0] * 0.6 for section, *_ in block] + [len(heading) * ROW[0] * 0.6 for _, heading, _ in block]),
                  SECTION[1] + sum(ROW[1] + max(height for _, _, (_, height), _ in shown) + ROW_GAP for _, _, shown in block)) for block in blocks]

        def lines(across):
            return [range(at, min(at + across, len(blocks))) for at in range(0, len(blocks), across)]

        def shape(across):
            wide = max(sum(sizes[at][0] + SECTION_GAP for at in line) for line in lines(across))
            tall = sum(max(sizes[at][1] for at in line) + SECTION_GAP for line in lines(across))
            nearly_empty = len(lines(across)[-1]) * 2 < across
            return abs(math.log(wide / tall / WINDOW)) + (1 if nearly_empty else 0)

        top, named = 0, 0
        for line in lines(min(range(1, len(blocks) + 1), key=shape)):
            left = 0
            for at in line:
                y, wide = top, math.ceil(sizes[at][0])
                for section, heading, shown in blocks[at]:
                    if section:
                        notes[f"{area}-{named}-screen"] = {"x": left, "y": y, "text": section, "kind": "title1", "size": SECTION[0], "maxW": wide, "page": area}
                        y += SECTION[1]
                    notes[f"{area}-{named}"] = {"x": left, "y": y, "text": heading, "kind": "title1", "size": ROW[0], "maxW": wide, "page": area}
                    named += 1
                    x, y = left, y + ROW[1]
                    for file, name, (width, height), works in shown:
                        if file:
                            boards[f"{file}.dc.html"] = {"x": x, "y": y, "w": max(40, width), "h": max(40, height), "title": name, "page": area} | (
                                {"is_interactive": True} if works else {})
                            order.append(f"{file}.dc.html")
                        else:
                            notes[f"{area}-guide"] = {"x": x, "y": y, "w": width, "text": name, "size": 24, "page": area}
                        x += max(width, 240) + GAP
                    y += max(height for _, _, (_, height), _ in shown) + ROW_GAP
                left += wide + SECTION_GAP
            top += math.ceil(max(sizes[at][1] for at in line)) + SECTION_GAP

    pictures = []
    for area, title, rows in areas():
        shown = [(row.get("section"), row["row"], [(board["file"], board["title"], size(board["file"]), True) for board in row["boards"]])
                 for row in rows]
        if area == "app" and has_map():
            shown[0][2].append((None, GUIDE, (560, 760), False))
            shown.append(("Map of the app", "Each screen, under the part of the app it belongs to", [("Map", "Map", (MAP_WIDTH, map_height()), True)]))
        page(area, title, shown)
        of_page = []
        for section, boards_of in sections(rows):
            drawn = [(f"App-{board['file']}", board["title"], picture["size"], False) for board in boards_of
                     if (picture := record["assets"].get(shot_path(board.get("app"))))]
            if drawn:
                of_page.append((None if of_page else title, section, drawn))
        pictures += of_page
    if pictures:
        page(*PICTURES, pictures)
    return {"v": 3, "createdOnFiles": {"v": 1, "at": created_at}, "title": "Linguize app prototype",
            "launch": {"view": "canvas", "page": "app"}, "pages": pages, "boards": boards, "order": order, "notes": notes,
            "designSystems": [{"title": "Linguize", "namespace": "linguize", "artifact": DESIGN_SYSTEM, "version": None, "copiedAt": created_at}]}


def draft_phones(draft):
    """The two phones of a draft, opened at its start: Main as it is, and AfterMain with the draft's own screens in it."""
    folder = DRAFTS / draft
    start = json.loads((folder / "boards.json").read_text())["start"]
    today = (CANVAS / "Main.dc.html").read_text().replace("LZ.nav.startApp();", f"LZ.settings.set({{ start: '{start}' }});\n    LZ.nav.startApp();")
    new = today
    for board in folder.glob("After*Screen.dc.html"):
        name = board.name.removesuffix(".dc.html")
        new = new.replace(f'name="{name.removeprefix("After")}"', f'name="{name}"')
    new = new.replace("</head>", '<link rel="stylesheet" href="after.css">\n<script src="after.js"></script>\n</head>')
    (folder / "Main.dc.html").write_text(today)
    (folder / "AfterMain.dc.html").write_text(new)


def draft_index(record):
    """A page for the newest round and one for each earlier round. Each row of a round is a column of its page: a heading,
    why, and the boards beside each other."""
    draft, created_at = record["draft"], record["createdAt"]
    plan = json.loads((DRAFTS / draft / "boards.json").read_text())
    pages, boards, notes = [], {}, {}
    for back, part in enumerate([plan, *plan.get("earlier", [])]):
        page, left = part["round"].lower().replace(" ", "-") if back else "round", 0
        pages.append({"id": page, "name": part.get("round", "Round 1")})
        for number, row in enumerate(part["rows"]):
            sizes = [size(board["file"], draft) for board in row["boards"]]
            wide = max(sum(width + GAP for width, _ in sizes) - GAP, NOTE_WIDTH)
            notes[f"{page}-row-{number}"] = {"x": left, "y": 0, "text": row["row"], "kind": "title1", "size": 56, "maxW": wide, "page": page}
            notes[f"{page}-why-{number}"] = {"x": left, "y": WHY_TOP, "w": NOTE_WIDTH, "text": row["why"], "size": 28, "page": page}
            x = left
            for board, (width, height) in zip(row["boards"], sizes):
                boards[f"{board['file']}.dc.html"] = {"x": x, "y": BOARDS_TOP, "w": width, "h": height, "title": board["title"], "page": page, "is_interactive": True}
                x += width + GAP
            left += wide + SECTION_GAP // 2
    return {"v": 3, "createdOnFiles": {"v": 1, "at": created_at}, "title": plan["title"], "launch": {"view": "canvas", "page": "round"},
            "pages": pages, "boards": boards, "order": list(boards), "notes": notes,
            "designSystems": [{"title": "Linguize", "namespace": "linguize", "artifact": DESIGN_SYSTEM, "version": None, "copiedAt": created_at}]}


def draft_files(record):
    """Only what the draft's boards use: themselves, their parts, and the styles and scripts these link."""
    draft = record["draft"]
    draft_phones(draft)
    index = draft_index(record)
    files, waiting = {}, list(index["boards"])
    while waiting:
        name = waiting.pop()
        if name in files or name == "support.js":
            continue
        content = source_of(name, draft).read_bytes()
        files[name] = with_uploads(content.decode(), record["assets"]).encode() if name == "generated/icons.css" else content
        if name.endswith(".dc.html"):
            text = content.decode()
            waiting += [f"{part}.dc.html" for part in re.findall(r'<dc-import name="(\w+)"', text)]
            waiting += [path.removeprefix("./") for path in re.findall(r'<(?:link rel="stylesheet" href|script src)="([^"]+)"', text)]
    add_parts(index, sorted(name for name in files if name.endswith(".dc.html") and name not in index["boards"]), draft)
    files[TOKENS] = (CANVAS / "generated/tokens.json").read_bytes()
    files["canvas.json"] = (json.dumps(index, indent=1, ensure_ascii=False) + "\n").encode()
    return files


def add_parts(index, names, draft):
    """A canvas shows every board it holds, so the ones the two phones are made of get a page of their own."""
    index["pages"].append({"id": "parts", "name": "Parts, nothing to look at"})
    x = y = tallest = 0
    for name in names:
        width, height = size(name.removesuffix(".dc.html"), draft)
        if x and x + width > PARTS_WIDTH:
            x, y, tallest = 0, y + tallest + 2 * GAP, 0
        index["boards"][name] = {"x": x, "y": y, "w": width, "h": height, "page": "parts", "is_interactive": True}
        x, tallest = x + width + GAP, max(tallest, height)
    index["order"] = list(index["boards"])


def sections(rows):
    """A page's screens: [(name, its boards)]. The first board is the screen as it normally looks."""
    found = []
    for row in rows:
        if "section" in row or not found:
            found.append((row.get("section", row["row"]), []))
        found[-1][1].extend(row["boards"])
    return found


def map_lines():
    """The map's lines: [[(page title, its screens)]]. Progress's larger views share the line under it."""
    lines = []
    for area, title, rows in areas():
        if area in NOT_FEATURES:
            continue
        part = (title, [(name, boards[0]["file"]) for name, boards in sections(rows)])
        if " › " in title and lines and " › " in lines[-1][0][0]:
            lines[-1].append(part)
        else:
            lines.append([part])
    return lines


def has_map():
    return (CANVAS / "Main.dc.html").exists()


def map_height():
    return len(map_lines()) * MAP_LINE + 48


def own_props(name):
    """What a board shows by itself, as attributes: an import isn't given its data-props."""
    props = json.loads(html.unescape(re.search(r"data-props='([^']*)'", board_source(name)).group(1)))
    given = {key: prop["default"] for key, prop in props.items() if key not in ("dark", "$preview") and prop.get("default") not in (None, "", False)}
    return "".join(f' {re.sub("([A-Z])", lambda letter: "-" + letter[0].lower(), key)}="{html.escape(value)}"' for key, value in given.items())


def app_map():
    head = board_source("Main").split("<head>\n")[1].split("\n</head>")[0]
    head = re.sub(r"<title>.*</title>", "<title>Map</title>", head).replace('<link rel="stylesheet" href="kit.css">', '<link rel="stylesheet" href="kit.css">\n<link rel="stylesheet" href="map.css">')
    parts = []
    for line in map_lines():
        under = " map__line--under" if " › " in line[0][0] else ""
        parts.append(f'<div class="map__line{under}">')
        for title, screens in line:
            parts.append(f'<section class="map__part"><h2 class="t-headline-small">{title.split(" › ")[-1]}</h2><div class="map__screens">')
            for name, file in screens:
                # A card without a phone round it takes the phone's own styles from here.
                look = ("" if '<div class="phone' in board_source(file) else " phone") + ("" if size(file)[0] == 360 else " map__drawn--alone")
                parts.append(MAP_SCREEN.format(file=file, name=name, width=size(file)[0], look=look, props=own_props(file)))
            parts.append("</div></section>")
        parts.append("</div>")
    return MAP.format(head=head, parts="\n".join(parts), width=MAP_WIDTH, height=map_height())


def shot_path(picture):
    return f"app/{picture}-light.png"


def digest(content):
    return hashlib.sha256(content).hexdigest()


def assets(record):
    """The files a canvas takes only as uploads, by path: fonts, flags, and the app's pictures if they have been drawn here."""
    files = {str(path.relative_to(CANVAS)): path for path in sorted(CANVAS.rglob("*")) if path.suffix in BINARY}
    if "draft" in record:
        return files
    drawn = {shot_path(shot): SHOTS / f"{shot}-light.png" for shot in shots().values()}
    return files | {path: file for path, file in drawn.items() if file.exists()}


def with_uploads(text, uploads):
    """generated/icons.css as the canvas needs it: uploads by address, not by path."""
    for path, upload in uploads.items():
        text = text.replace(f'url("../{path}")', f'url("/_blob/{upload["id"]}")')
    return text


def canvas_files(record):
    """What the canvas should hold: {path under project/: content}."""
    if "draft" in record:
        return draft_files(record)
    files = {}
    for path in sorted(CANVAS.rglob("*")):
        name = str(path.relative_to(CANVAS))
        if not path.is_file() or path.suffix in BINARY | {".sha256"}:
            continue
        content = path.read_bytes()
        if name == "generated/icons.css":
            content = with_uploads(content.decode(), record["assets"]).encode()
        # The tokens go where the canvas's colour and text menus look for them.
        files[TOKENS if name == "generated/tokens.json" else name] = content
    for board, shot in shots().items():
        if picture := record["assets"].get(shot_path(shot)):
            width, height = picture["size"]
            files[f"App-{board}.dc.html"] = PICTURE.format(title=shot, id=picture["id"], shot=shot, width=width, height=height).encode()
    if has_map():
        files["Map.dc.html"] = app_map().encode()
    files["canvas.json"] = (json.dumps(canvas_index(record), indent=1, ensure_ascii=False) + "\n").encode()
    return files


def load(name):
    path = RECORDS / f"{name}.json"
    if not path.exists():
        raise SystemExit(f"No canvas called {name} in design/canvases")
    return {"assets": {}, "files": {}} | json.loads(path.read_text())


def save(name, record):
    (RECORDS / f"{name}.json").write_text(json.dumps(record, indent=1) + "\n")


def prepare(name):
    record = load(name)
    for path, file in assets(record).items():
        if record["assets"].get(path, {}).get("sha256") != digest(file.read_bytes()):
            print(f"Upload {file.relative_to(ROOT)}, then: scripts/design/canvas.py uploaded {name} {path} ID")
    files = canvas_files(record)
    shutil.rmtree(STAGE, ignore_errors=True)
    for path, content in files.items():
        (STAGE / "project" / path).parent.mkdir(parents=True, exist_ok=True)
        (STAGE / "project" / path).write_bytes(content)
    send = {f"project/{path}": f"project/{path}" for path, content in files.items() if record["files"].get(path) != digest(content)}
    send |= {f"project/{path}": None for path in record["files"] if path not in files}
    (STAGE / "files.json").write_text(json.dumps(send) + "\n")
    print(f"{len(send)} of {len(files)} files to send to {record['url']}, from {STAGE.relative_to(ROOT)}:")
    # The index goes last, so it never names a board that isn't there yet.
    names = sorted(send, key=lambda path: path == "project/canvas.json")
    for at in range(0, len(names), PER_PUBLISH):
        print(json.dumps({path: send[path] for path in names[at:at + PER_PUBLISH]}))
    unlisted = [] if "draft" in record else sorted(path.name for path in CANVAS.glob("*.dc.html") if path.name not in json.loads(files["canvas.json"])["boards"])
    if unlisted:
        print("In no design/boards/*.json: " + ", ".join(unlisted))


def sent(name):
    # A later merge compares with what this commit holds.
    if subprocess.run(["git", "status", "--porcelain", "design/canvas", "design/drafts"], cwd=ROOT, capture_output=True, text=True, check=True).stdout:
        sys.exit("Commit design/canvas and design/drafts first.")
    record = load(name)
    record["commit"] = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True, check=True).stdout.strip()
    record["files"] = {path: digest(content) for path, content in canvas_files(record).items()}
    save(name, record)


def pull(name, folder):
    """A file changed only on the canvas is copied here; one changed in both places is merged line by line."""
    record = load(name)
    folder = Path(folder) / "project" if (Path(folder) / "project").is_dir() else Path(folder)
    mine = canvas_files(record)
    for path in sorted(folder.rglob("*")):
        name_there = str(path.relative_to(folder))
        if not path.is_file() or name_there.startswith(("ds/", "App-", "Map.dc.html")):
            continue
        theirs = path.read_bytes()
        if digest(theirs) in (record["files"].get(name_there), digest(mine.get(name_there, b""))):
            continue
        if name_there == "canvas.json":
            print("canvas.json: boards or notes were moved or added there. Bring what matters into design/boards by hand.")
        elif name_there.startswith("generated/"):
            print(f"{name_there}: made from the app. Change the app's own file, then run scripts/design/generate.py.")
        else:
            here = source_of(name_there, record.get("draft"))
            unchanged = digest(mine.get(name_there, b"")) == record["files"].get(name_there)
            if not here.exists() or unchanged:
                here.write_bytes(theirs)
                print(f"{name_there}: taken from the canvas")
                continue
            base = subprocess.run(["git", "show", f"{record.get('commit')}:{here.relative_to(ROOT)}"], cwd=ROOT, capture_output=True).stdout
            with tempfile.NamedTemporaryFile() as before:
                before.write(base)
                before.flush()
                clashes = subprocess.run(["git", "merge-file", "-L", "here", "-L", "last sent", "-L", "canvas", str(here), before.name, str(path)]).returncode
            print(f"{name_there}: merged" + (f", {clashes} places need a choice" if clashes else ""))


def affected(name):
    """The prototypes to look at again. A record from before a rebase has a commit git may not have; then all are."""
    commit = load(name).get("commit")
    changed = subprocess.run(["git", "diff", "--name-only", f"{commit}..HEAD", "--", str(SOURCES)], cwd=ROOT, capture_output=True, text=True)
    files = {Path(line).relative_to(SOURCES).as_posix() for line in changed.stdout.splitlines()}
    for area, _ in PAGES:
        path = ROOT / f"design/boards/{area}.json"
        for board in [board for row in json.loads(path.read_text()) for board in row["boards"]] if path.exists() else []:
            because = sorted(files.intersection(board.get("sources", []))) if changed.returncode == 0 else ["everything"]
            if because:
                print(f"{board['file']}: {', '.join(because)}")


def uploaded(name, path, upload):
    record = load(name)
    content = assets(record)[path].read_bytes()
    record["assets"][path] = {"id": upload, "sha256": digest(content)} | ({"size": png_size(content)} if path.startswith("app/") else {})
    save(name, record)


def main():
    commands = {"prepare": (prepare, 0), "sent": (sent, 0), "pull": (pull, 1), "affected": (affected, 0),
                "uploaded": (uploaded, 2)}
    command, values = (commands.get(sys.argv[1]), sys.argv[2:]) if len(sys.argv) > 1 else (None, [])
    if not command or len(values) not in (command[1], command[1] + 1):
        raise SystemExit(__doc__)
    command[0](*(values if len(values) > command[1] else ["reference", *values]))


if __name__ == "__main__":
    main()
