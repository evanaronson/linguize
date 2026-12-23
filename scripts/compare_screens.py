#!/usr/bin/env python3
"""Compare two folders of screenshots drawn by ScreenShots (app/build/screens).

A change meant to be invisible is: draw before and after, then run
    python3 scripts/compare_screens.py BEFORE AFTER [--out DIFFS]
It prints each image that differs, with the box the difference sits in, and exits 1 if any
image differs, is missing or is new. Needs Pillow.
"""

import argparse
from pathlib import Path
import sys

from PIL import Image, ImageChops


def compare(before: Path, after: Path, out: Path | None) -> list[str]:
    old = {path.name: path for path in before.glob("*.png")}
    new = {path.name: path for path in after.glob("*.png")}
    problems = [f"{name}: missing after" for name in sorted(old.keys() - new.keys())]
    problems += [f"{name}: only after" for name in sorted(new.keys() - old.keys())]
    if not old.keys() & new.keys():
        problems.append("no images in common")
    for name in sorted(old.keys() & new.keys()):
        with Image.open(old[name]) as left, Image.open(new[name]) as right:
            left, right = left.convert("RGB"), right.convert("RGB")
            if left.size != right.size:
                problems.append(f"{name}: size {left.size} became {right.size}")
                continue
            difference = ImageChops.difference(left, right)
            box = difference.getbbox()
            if box is None:
                continue
            top = max(high for _, high in difference.getextrema())
            problems.append(f"{name}: differs in px {box} (dp y {box[1] // 3} to {box[3] // 3}), by up to {top}/255")
            if out:
                out.mkdir(parents=True, exist_ok=True)
                sheet = Image.new("RGB", (left.width * 3, left.height))
                marked = difference.convert("L").point(lambda value: 255 if value else 0)
                for index, image in enumerate((left, right, marked.convert("RGB"))):
                    sheet.paste(image, (index * left.width, 0))
                sheet.save(out / name)
    return problems


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("before", type=Path)
    parser.add_argument("after", type=Path)
    parser.add_argument("--out", type=Path, help="write before | after | difference sheets here")
    args = parser.parse_args()
    problems = compare(args.before, args.after, args.out)
    for problem in problems:
        print(problem)
    if problems:
        return 1
    print(f"Identical: {len(list(args.after.glob('*.png')))} images.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
