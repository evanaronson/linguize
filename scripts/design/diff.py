#!/usr/bin/env python3
"""Where a prototype differs from the app's own picture of the same screen, in dp.

    python3 scripts/design/diff.py APP.png PROTOTYPE.png OUT.png [--shift Y]
    python3 scripts/design/diff.py --list CASES.json APP_DIR OUT_DIR        for compare.cjs

Both are 3x screenshots at 360 wide. --shift moves the app's down by Y dp (64 when the app's was drawn
without its top bar). The browser and Android smooth and space letters a little differently, so what moved by up to
two thirds of a dp is the same. OUT shows the app, the prototype, and what differs in red.
"""
import json
import sys
from multiprocessing import Pool
from pathlib import Path
from PIL import Image, ImageChops, ImageDraw, ImageFilter

THRESHOLD = 40
SIDEWAYS, DOWN = 2, 2


def boxes(mask):
    """Boxes around what is white in [mask], with what is within 6 dp taken together."""
    joined = mask.filter(ImageFilter.MaxFilter(7)).copy()
    found = []
    pixels = joined.load()
    for y in range(joined.height):
        for x in range(joined.width):
            if pixels[x, y] == 255:
                ImageDraw.floodfill(joined, (x, y), 100)
                part = joined.point(lambda value: 255 if value == 100 else 0)
                box = ImageChops.multiply(part, mask).getbbox()
                if box:
                    found.append(box)
                ImageDraw.floodfill(joined, (x, y), 0)
    return found


def strongest(image):
    red, green, blue = image.split()
    return ImageChops.lighter(ImageChops.lighter(red, green), blue)


def unmatched(one, other):
    """How far each pixel of [one] is from the closest of those near it in [other]."""
    least = None
    for x in range(-SIDEWAYS, SIDEWAYS + 1):
        for y in range(-DOWN, DOWN + 1):
            off = strongest(ImageChops.difference(one, ImageChops.offset(other, x, y)))
            least = off if least is None else ImageChops.darker(least, off)
    return least


def compare(app, web, out, shift=0, ignore=()):
    app, web = (Image.open(path).convert("RGB") for path in (app, web))
    moved = Image.new("RGB", web.size, "#f0f")
    moved.paste(app, (0, shift * 3))
    size = (web.width // 3, web.height // 3)
    ours, theirs = moved.resize(size, Image.BOX), web.resize(size, Image.BOX)
    soft = [image.filter(ImageFilter.BoxBlur(1)) for image in (moved, web)]
    differs = lambda off: off.resize((off.width // 3, off.height // 3), Image.BOX).point(lambda value: 255 if value > THRESHOLD else 0)
    # Moving a pixel only finds a closer match, so what is the same where it stands needs no search.
    mask = differs(strongest(ImageChops.difference(*soft)))
    around = mask.getbbox()
    if around:
        left, top, right, bottom = around
        near = (max(left - 2, 0), max(top - 2, 0), min(right + 2, size[0]), min(bottom + 2, size[1]))
        parts = [image.crop([side * 3 for side in near]) for image in soft]
        mask = Image.new("L", size, 0)
        mask.paste(differs(ImageChops.lighter(unmatched(*parts), unmatched(*reversed(parts)))), near[:2])
    draw = ImageDraw.Draw(mask)
    for x, y, width, height in ignore:
        draw.rectangle((x, y, x + width - 1, y + height - 1), fill=0)
    if shift:
        draw.rectangle((0, 0, size[0], shift - 1), fill=0)
    # A speck of 2 square dp is a corner that the two draw a shade apart; nothing in the app is that small.
    found = [(left, top, right, bottom) for left, top, right, bottom in boxes(mask) if (right - left) * (bottom - top) > 2]
    marked = Image.blend(theirs, Image.new("RGB", size, "white"), 0.7)
    pen = ImageDraw.Draw(marked)
    marked.paste("#e00000", mask=mask)
    for left, top, right, bottom in found:
        pen.rectangle((left - 3, top - 3, right + 2, bottom + 2), outline="#e00000")
    sheet = Image.new("RGB", (size[0] * 3 + 24, size[1]), "#f0f")
    for index, image in enumerate((ours, theirs, marked)):
        sheet.paste(image, (index * (size[0] + 12), 0))
    sheet.save(out)
    return found


def compare_case(case, app, out):
    name = case["name"]
    return name, compare(f"{app}/{name}.png", f"{out}/{name}-web.png", f"{out}/{name}.png", ignore=case["ignore"])


def main():
    args = sys.argv[1:]
    if args[0] == "--list":
        failed = False
        cases = sorted(json.loads(Path(args[1]).read_text()), key=lambda case: case["name"])
        with Pool() as pool:
            results = pool.starmap(compare_case, [(case, args[2], args[3]) for case in cases], chunksize=1)
        for name, found in results:
            failed |= bool(found)
            shown = ", ".join(f"{left},{top} {right - left}x{bottom - top}" for left, top, right, bottom in found[:8])
            print(f"DIFF {name}: {len(found)} places: {shown}" if found else f"same {name}")
        return int(failed)
    shift = int(args.pop()) if "--shift" in args else 0
    found = compare(*[arg for arg in args if arg != "--shift"], shift=shift)
    print(f"{len(found)} places differ. {args[2]}: app, prototype, difference")
    for left, top, right, bottom in found:
        print(f"  x {left}, y {top}, {right - left} x {bottom - top}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
