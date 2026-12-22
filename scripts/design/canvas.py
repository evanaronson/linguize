#!/usr/bin/env python3
"""Keeps a claude.ai canvas and design/canvas the same. A session sends and reads the files; this says which.

    python3 scripts/design/canvas.py prepare [NAME]          stages what the canvas should hold, and lists what to send
    python3 scripts/design/canvas.py sent [NAME]             records it as sent
    python3 scripts/design/canvas.py pull [NAME] FOLDER      brings edits made on the canvas (its files, read into FOLDER) here
    python3 scripts/design/canvas.py affected [NAME]         the prototypes whose Kotlin source changed since it was sent
    python3 scripts/design/canvas.py uploaded [NAME] FILE ID records a font's or picture's upload

NAME is a record in design/canvases (reference if left out). Each design/boards/<area>.json is a page of the
canvas; its rows and boards keep their order.
"""
import hashlib
import json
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
PAGES = [("app", "The app"), ("card", "Check card"), ("chat", "Chat"), ("history", "Notes and history"), ("progress", "Progress"),
         ("conjugations", "Conjugations and patterns"), ("settings", "Settings"), ("parts", "Shared parts")]
# The owner's Linguize design system. The tokens sent are the app's own (generated/tokens.json), not a copy of its.
DESIGN_SYSTEM = "https://claude.ai/artifact/3VqYWCoVKABdunABdjtm4v"
GAP, ROW_GAP, TITLE = 80, 200, 260


def size(name):
    source = (CANVAS / f"{name}.dc.html").read_text()
    match = re.search(r'"\$preview":\{"width":(\d+),"height":(\d+)\}', source)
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
    for area, title, rows in areas():
        pages.append({"id": area, "name": title})
        y = 0
        for at, row in enumerate(rows):
            x, tallest, y = 0, 0, y + TITLE
            for board in row["boards"]:
                shown = [(board["file"], board["title"], size(board["file"]))]
                if picture := record["assets"].get(shot_path(board.get("app"))):
                    shown.append((f"App-{board['file']}", "In the app", picture["size"]))
                for file, name, (width, height) in shown:
                    boards[f"{file}.dc.html"] = {
                        "x": x, "y": y, "w": max(40, width), "h": max(40, height), "title": name, "page": area, "is_interactive": True}
                    order.append(f"{file}.dc.html")
                    x += max(width, 240) + GAP
                    tallest = max(tallest, height)
            notes[f"{area}-{at}"] = {"x": 0, "y": y - TITLE + 10, "text": row["row"], "kind": "title1", "maxW": max(x - GAP, 900), "page": area}
            y += tallest + ROW_GAP
    return {"v": 3, "createdOnFiles": {"v": 1, "at": created_at}, "title": "Linguize app prototype",
            "launch": {"view": "canvas", "page": "app"}, "pages": pages, "boards": boards, "order": order, "notes": notes,
            "designSystems": [{"title": "Linguize", "namespace": "linguize", "artifact": DESIGN_SYSTEM, "version": None, "copiedAt": created_at}]}


def shot_path(picture):
    return f"app/{picture}-light.png"


def digest(content):
    return hashlib.sha256(content).hexdigest()


def assets():
    """The files a canvas takes only as uploads, by path: fonts, flags, and the app's pictures if they have been drawn here."""
    files = {str(path.relative_to(CANVAS)): path for path in sorted(CANVAS.rglob("*")) if path.suffix in BINARY}
    drawn = {shot_path(shot): SHOTS / f"{shot}-light.png" for shot in shots().values()}
    return files | {path: file for path, file in drawn.items() if file.exists()}


def with_uploads(text, uploads):
    """generated/icons.css as the canvas needs it: uploads by address, not by path."""
    for path, upload in uploads.items():
        text = text.replace(f'url("../{path}")', f'url("/_blob/{upload["id"]}")')
    return text


def canvas_files(record):
    """What the canvas should hold: {path under project/: content}."""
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
    for path, file in assets().items():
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
    unlisted = sorted(path.name for path in CANVAS.glob("*.dc.html") if path.name not in json.loads(files["canvas.json"])["boards"])
    if unlisted:
        print("In no design/boards/*.json: " + ", ".join(unlisted))


def sent(name):
    # A later merge compares with what this commit holds.
    if subprocess.run(["git", "status", "--porcelain", "design/canvas"], cwd=ROOT, capture_output=True, text=True, check=True).stdout:
        sys.exit("Commit design/canvas first.")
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
        if not path.is_file() or name_there.startswith(("ds/", "App-")):
            continue
        theirs = path.read_bytes()
        if digest(theirs) in (record["files"].get(name_there), digest(mine.get(name_there, b""))):
            continue
        if name_there == "canvas.json":
            print("canvas.json: boards or notes were moved or added there. Bring what matters into design/boards by hand.")
        elif name_there.startswith("generated/"):
            print(f"{name_there}: made from the app. Change the app's own file, then run scripts/design/generate.py.")
        else:
            here = CANVAS / name_there
            unchanged = digest(mine.get(name_there, b"")) == record["files"].get(name_there)
            if not here.exists() or unchanged:
                here.write_bytes(theirs)
                print(f"{name_there}: taken from the canvas")
                continue
            base = subprocess.run(["git", "show", f"{record.get('commit')}:design/canvas/{name_there}"], cwd=ROOT, capture_output=True).stdout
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
    content = assets()[path].read_bytes()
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
