#!/usr/bin/env python3
"""Makes a copy of Roboto for each text size the app uses, with letters as wide as Android draws them.

    python3 scripts/design/fonts.py        needs fonttools and brotli; run it when the app starts using another size

Android rounds each letter's width to a whole pixel at the text's size, and a browser doesn't, so lines would end up to
2 dp apart and now and then wrap at another word. The app's pictures have 3 pixels to a dp. Android also draws each word by
itself, so the space before a T or a Y keeps its width, and joins "fi" in letters spaced by less than 0.03 of their size,
which a browser does only for a ligature the font requires.
"""
import io
import math
from pathlib import Path

from fontTools import subset
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

FONTS = Path(__file__).resolve().parents[2] / "design/canvas/fonts"
SIZES = {"Regular": (12, 14, 16, 22, 24), "Medium": (11, 12, 14, 16, 24), "Bold": (12, 14, 16)}
LIGATURES = {("Regular", 14), ("Medium", 14), ("Medium", 16), ("Bold", 14)}
# What the app shows and Roboto lacks: how wide each is and its outline, in thousandths of the text's size.
SYMBOLS = {
    "→": (1000, [(204, 190), (715, 190), (638, 276), (652, 288), (697, 229), (796, 178), (796, 154), (697, 103),
        (652, 44), (638, 56), (715, 142), (204, 142)]),
    "✓": (840, [(736, 645), (652, 650), (590, 595), (493, 476), (390, 333), (298, 190), (238, 102), (210, 131),
        (176, 221), (119, 226), (57, 171), (74, 71), (110, -24), (143, -90), (186, -105), (233, -90),
        (305, 0), (374, 119), (457, 238), (562, 381), (657, 500), (738, 607)]),
    "✗": (690, [(612, 574), (548, 576), (495, 521), (412, 426), (355, 405), (324, 474), (295, 533), (271, 557),
        (205, 524), (229, 402), (279, 281), (200, 164), (114, 45), (57, -50), (60, -133), (95, -157),
        (143, -150), (195, -62), (279, 69), (336, 133), (376, 93), (438, -2), (471, -38), (536, 21),
        (486, 140), (429, 262), (505, 379), (593, 498), (612, 548)]),
    "○": (604, None),
}


def add_symbols(font):
    scale = font["head"].unitsPerEm / 1000
    for symbol, (width, outline) in SYMBOLS.items():
        pen = TTGlyphPen(None)
        contours = [outline] if outline else [circle(222), circle(190)[::-1]]
        for points in contours:
            pen.moveTo([value * scale for value in points[0]])
            for point in points[1:]:
                pen.lineTo([value * scale for value in point])
            pen.closePath()
        name = f"uni{ord(symbol):04X}"
        glyph = pen.glyph(round=round)
        font["glyf"][name] = glyph
        glyph.recalcBounds(font["glyf"])
        font["hmtx"].metrics[name] = (round(width * scale), glyph.xMin)
        for table in font["cmap"].tables:
            table.cmap[ord(symbol)] = name


def circle(radius):
    return [(302 + radius * math.cos(turn * math.tau / 48), 274 - radius * math.sin(turn * math.tau / 48)) for turn in range(48)]


def keep_spaces(font):
    for lookup in font["GPOS"].table.LookupList.Lookup:
        for pairs in lookup.SubTable:
            pairs = getattr(pairs, "ExtSubTable", pairs)
            if pairs.LookupType != 2 or pairs.Format != 1:
                continue
            for first, follow in zip(pairs.Coverage.glyphs, pairs.PairSet):
                follow.PairValueRecord = [] if first == "space" else [pair for pair in follow.PairValueRecord if pair.SecondGlyph != "space"]
                follow.PairValueCount = len(follow.PairValueRecord)


def main():
    for weight, sizes in SIZES.items():
        for size in sizes:
            font = TTFont(FONTS / f"Roboto-{weight}.woff2")
            options = subset.Options(layout_features=["kern", "liga", "mark", "mkmk", "ccmp", "locl"], notdef_outline=True)
            only = subset.Subsetter(options)
            only.populate(unicodes=font.getBestCmap())
            only.subset(font)
            add_symbols(font)
            units = font["head"].unitsPerEm
            widths = font["hmtx"].metrics
            for glyph, (width, left) in widths.items():
                pixels = int(int(width * size * 3 * 64 / units + 0.5) / 64 + 0.5)  # Android has the width in 64ths first.
                widths[glyph] = (round(pixels * units / (size * 3)), left)
            keep_spaces(font)
            if (weight, size) in LIGATURES:
                for feature in font["GSUB"].table.FeatureList.FeatureRecord:
                    feature.FeatureTag = feature.FeatureTag.replace("liga", "rlig")
            font.flavor = "woff2"
            font["head"].modified = font["head"].created
            font.recalcTimestamp = False
            made = io.BytesIO()
            font.save(made)
            (FONTS / f"Roboto-{weight}-{size}.woff2").write_bytes(made.getvalue())


if __name__ == "__main__":
    main()
