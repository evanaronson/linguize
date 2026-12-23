# The prototypes and their canvas

For a Claude Code session. `design/canvas/` holds a web page for every screen of the app, and
[Linguize app prototype](https://claude.ai/artifact/KEBVSZQUDfd8bD3VZu1MzP) shows them on a claude.ai Design canvas, where
they can be clicked through and edited. A canvas can't read or write the repo, so a session moves the files, and only
when the owner asks or is about to look: **update** sends the repo to the canvas, **save** brings the canvas to the repo.

The app is the truth. A new feature or redesign is tried on the canvas first, saved, then built in Kotlin. A bug is fixed
in the app first.

## Once per session

The checks draw boards with the canvas's own runtime, which isn't ours to commit. Read `artifact-type/dc-runtime.js` from
the canvas (Artifact, `action: "read"`, with `path`) and copy it to `design/.runtime/dc-runtime.js`.

## Update the canvas

1. `python3 scripts/design/generate.py`, then `python3 scripts/design/check_boards.py`.
2. `node scripts/design/check.cjs` draws every board and fails on errors, missing files and overflow.
3. `python3 scripts/design/canvas.py prepare` stages the files in `design/.runtime/publish` and prints what changed. If it asks
   for an upload first (a font, a flag sheet, or a new picture of the app), send that file with `asset: true`, record its id as it
   says, and run it again.
4. Check the canvas hasn't been edited since the last time: its newest version is `version` in the record
   (`design/canvases/reference.json`), or save it first.
5. Publish: `url` from the record, `root` `design/.runtime/publish`, `file_path` one of its files, and
   `files` as printed (a line per publish, when there are too many for one). A file replaced for the first time in a session must be read first (`paths`). "write_conflict" with
   nobody editing is claude.ai updating the canvas itself: send the same files again.
   Where the session has the `claude-artifacts` tools in place of Artifact: `upload_asset`, `list_files` and `publish_files` with
   `mode: "patch"`, `base_version` the newest version, and each file's full path. An unknown newest version whose files still
   have the record's hashes is also claude.ai's own update, with nothing to save.
6. Commit, run `python3 scripts/design/canvas.py sent`, put the version id the publish answered with in the record as `version`, and commit that.

## Save what was changed on the canvas

1. Read the changed files from the canvas: `action: "list"` with `scope: "files"` gives each file's hash; compare with the
   record, and read those that differ with `paths`. They land in a folder the result names.
2. `python3 scripts/design/canvas.py pull FOLDER` copies them here. A file changed in both places is merged, and it says
   where a choice is needed.
3. Look at `git diff design/`. Tell the owner what changed in plain words, then commit.
4. Update the canvas, so both hold the same.

## Build a saved design in the app

1. `git diff` of the board is the brief: what moved, which words, which token.
2. Wording goes in `strings.xml`, colours in `Theme.kt`, sizes in `Dimensions.kt`, motion in `Motion.kt`; then the screen, with the
   components in [docs/components.md](../docs/components.md). `python3 scripts/design/generate.py` carries the first four back here.
3. Draw the real screen (`ScreenShots`, see [docs/testing.md](../docs/testing.md)) and compare:
   `python3 scripts/design/diff.py APP.png PROTOTYPE.png OUT.png`. Fix the app until only text smoothing is left.

The canvas's last page shows the real screen of each main prototype: `"app"` in `design/boards/*.json` names its picture, and
`canvas.py prepare` uses the ones in `app/build/screens`. Run the `*ShotsTest` classes first to renew them.

## After changing a screen in the app

1. If wording, colours, sizes or motion changed: `python3 scripts/design/generate.py`, then
   `python3 scripts/design/check_boards.py`. CI runs both, and fails when generated files are old, a board's wording isn't the
   app's, or a screen has no board.
2. If the screen looks the same, stop here.
3. Otherwise change its prototype in the same branch, draw its pictures again
   (`./gradlew testDebugUnitTest --tests '*WordsShotsTest'`), and compare only those: `node scripts/design/compare.cjs words-used`.

The canvas can wait. Before it is next updated or designed on, `python3 scripts/design/canvas.py affected` lists the
prototypes whose Kotlin source changed since the last update, to check that none was missed.

## Try something without touching this canvas

Create a Design canvas (Artifact `quickstart`, `intent: "design"`), add `design/canvases/NAME.json` with its `url` and a
`createdAt` time, and use the same steps with NAME: `canvas.py prepare NAME`. Its first update asks for the fonts and flags.

**Before and after:** to show a redesign beside today's app, put only what changes in `design/drafts/NAME/`:

- `After<Screen>.dc.html` for each screen that changes. In the second phone it takes `<Screen>`'s place.
- A `<Part>.dc.html` for anything two screens share, so each is made once.
- `after.css` and `after.js` for what these screens need. `after.js` sets `LZ.home = 'AfterMain.dc.html'`.
- `boards.json`: the rows, each with its heading, one or two sentences on why, and its boards.
  For a new round, copy what the owner saw to `Round1<Screen>.dc.html` and list it under `earlier`, on a page of its own.

Add `"draft": "NAME"` to the canvas's record. `canvas.py prepare NAME` then sends only the files these boards use, and
`DRAFT=NAME node scripts/design/check.cjs` checks them. Before is always today's app. Once the owner agrees, move the new
screens into `design/canvas`, build them in the app, and delete the draft.

## Whole-app check

About 10 minutes, so only before a branch that changes screens goes to `main`. A full test run draws the pictures first.

`node scripts/design/compare.cjs [area]` lays each prototype over the app's own picture of the same state (`app/build/screens`,
drawn by the `*ShotsTest` classes), light and dark, and lists what differs by more than 2 dp or in colour. The states are in
`design/compare/*.cjs`; without an area it also names pictures that have no prototype yet.

`node scripts/design/crawl.cjs` clicks through the app from Main and lists any screen that can't be reached and any control that
does nothing. `--new-user` starts from FirstRun, with no key and nothing written; `--only words words` keeps to one area.

How a board is built: [BRIEF.md](BRIEF.md).
