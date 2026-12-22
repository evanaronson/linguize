#!/usr/bin/env python3
"""Makes a copy of Roboto for each text size the app uses, with letters as wide as Android draws them.

    python3 scripts/design/fonts.py        needs fonttools and brotli; run it when the app starts using another size

Android rounds each letter's width to a whole pixel at the text's size, and a browser doesn't, so lines would end up to
2 dp apart and now and then wrap at another word. The app's pictures have 3 pixels to a dp.
"""
import io
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont

FONTS = Path(__file__).resolve().parents[2] / "design/canvas/fonts"
SIZES = {"Regular": (12, 14, 16, 22, 24), "Medium": (11, 12, 14, 16, 24), "Bold": (12, 14, 16)}


def main():
    for weight, sizes in SIZES.items():
        for size in sizes:
            font = TTFont(FONTS / f"Roboto-{weight}.woff2")
            options = subset.Options(layout_features=["kern", "liga", "mark", "mkmk", "ccmp", "locl"], notdef_outline=True)
            only = subset.Subsetter(options)
            only.populate(unicodes=font.getBestCmap())
            only.subset(font)
            units = font["head"].unitsPerEm
            widths = font["hmtx"].metrics
            for glyph, (width, left) in widths.items():
                widths[glyph] = (round(int(width * size * 3 / units + 0.5) * units / (size * 3)), left)
            font.flavor = "woff2"
            font["head"].modified = font["head"].created
            font.recalcTimestamp = False
            made = io.BytesIO()
            font.save(made)
            (FONTS / f"Roboto-{weight}-{size}.woff2").write_bytes(made.getvalue())


if __name__ == "__main__":
    main()
