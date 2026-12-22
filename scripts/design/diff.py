#!/usr/bin/env python3
"""How far a prototype is from the app: the app's screenshot, the prototype's, and what differs.

    python3 scripts/design/diff.py APP.png PROTOTYPE.png OUT.png [--shift Y]

Both are 3x screenshots at 360 wide. --shift moves the app's down by Y px (64 when the app's was drawn
without its top bar). Text edges always differ a little: the browser and Android smooth type differently.
"""
import sys
from PIL import Image, ImageChops

args = [arg for arg in sys.argv[1:] if arg != "--shift"]
shift = int(args.pop()) * 3 if "--shift" in sys.argv else 0
app, web = (Image.open(path).convert("RGB") for path in args[:2])
moved = Image.new("RGB", web.size, "#f0f")
moved.paste(app, (0, shift))
overlap = (0, shift, min(app.width, web.width), min(app.height + shift, web.height))
off = ImageChops.difference(moved.crop(overlap), web.crop(overlap)).convert("L").point(lambda v: 255 if v > 60 else 0)
share = 100 * off.histogram()[255] / (off.width * off.height)
sheet = Image.new("RGB", (web.width * 3, web.height))
sheet.paste(moved, (0, 0))
sheet.paste(web, (web.width, 0))
sheet.paste(off.convert("RGB"), (web.width * 2, shift))
sheet.resize((sheet.width // 3, sheet.height // 3), Image.LANCZOS).save(args[2])
print(f"{share:.2f}% of pixels differ. {args[2]}: app, prototype, difference")
