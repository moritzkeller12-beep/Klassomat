#!/usr/bin/env python3
"""Build the Klassomat launcher icons from the master image (dark rounded tile with the cube).

Usage: PYTHONPATH=~/tools/pylibs python3 tools/make_icons.py [tools/icon-klassomat.webp]
Writes mipmap-*/ic_launcher.webp (legacy), mipmap-*/ic_launcher_foreground.webp (adaptive) and
mipmap-*/ic_splash_foreground.webp (splash screen: only the cube, no tile border).
WebP keeps the icons small (each file is capped at 5500 bytes, about 36 KB for all files).
Needs Pillow (pip3 install --target ~/tools/pylibs pillow).
"""
import os
import sys
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "tools/icon-klassomat.webp")
RES = os.path.join(ROOT, "app/src/main/res")

img = Image.open(SRC).convert("RGB")
w, h = img.size
if w != h:
    s = min(w, h)
    img = img.crop(((w - s) // 2, (h - s) // 2, (w - s) // 2 + s, (h - s) // 2 + s))
    w = h = s

# Dark rounded tile inside the black canvas (fractions measured on the 1256 px preview:
# x 90..1145, y 90..1124). Every launcher icon is cut from this tile.
TILE = (0.0717, 0.0717, 0.9116, 0.8949)
tile = img.crop((round(TILE[0] * w), round(TILE[1] * h), round(TILE[2] * w), round(TILE[3] * h)))

LEGACY = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
ADAPTIVE = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
CORNER = 0.225  # corner radius of the legacy icon, as a fraction of its side
BACKGROUND = (11, 11, 13, 255)  # same as @color/ic_launcher_background (#0B0B0D)
TILE_SCALE = 0.62  # tile side relative to the icon side: wide black border around the cube
QUALITY = 95
MAX_BYTES = 5500  # every icon file stays below this size
SPLASH_SCALE = 0.80  # side of the cube image relative to the adaptive icon canvas
SPLASH_FADE = (0.32, 0.42)  # radius (full alpha, zero alpha) as a fraction of the master side


def save_capped(image, path):
    """Save as WebP, lowering the quality until the file fits into MAX_BYTES."""
    q = QUALITY
    while True:
        image.save(path, quality=q, method=6)
        if os.path.getsize(path) <= MAX_BYTES or q <= 60:
            return
        q -= 5


def with_tile(side):
    """Square icon canvas: black background with the tile centred at TILE_SCALE."""
    canvas = Image.new("RGBA", (side, side), BACKGROUND)
    inner = round(side * TILE_SCALE)
    off = (side - inner) // 2
    canvas.paste(tile.resize((inner, inner), Image.LANCZOS), (off, off))
    return canvas


def rounded(icon):
    """Legacy launcher icon with transparent rounded corners (launchers show it as it is).

    Lint requires the corners to be transparent (IconLauncherShape).
    """
    s = icon.size[0]
    big = s * 4
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, big - 1, big - 1), radius=round(big * CORNER), fill=255)
    out = icon.convert("RGBA")
    out.putalpha(mask.resize((s, s), Image.LANCZOS))
    return out


# Splash foreground: only the cube from the middle of the master, without the dark tile border.
# The outer area fades to transparent so the round splash mask never cuts a visible edge.
side = round(w * SPLASH_FADE[1] * 2)
cube = img.convert("RGBA").crop((round((w - side) / 2), round((h - side) / 2), round((w + side) / 2), round((h + side) / 2)))
mask = Image.new("L", cube.size, 0)
inner = w * SPLASH_FADE[0]
outer = w * SPLASH_FADE[1]
center = side / 2
mp = mask.load()
for y in range(side):
    for x in range(side):
        d = ((x - center) ** 2 + (y - center) ** 2) ** 0.5
        if d <= inner:
            mp[x, y] = 255
        elif d < outer:
            mp[x, y] = round(255 * (outer - d) / (outer - inner))
cube.putalpha(mask)

for density, size in LEGACY.items():
    folder = os.path.join(RES, f"mipmap-{density}")
    os.makedirs(folder, exist_ok=True)
    save_capped(rounded(with_tile(size)),
                os.path.join(folder, "ic_launcher.webp"))

    # Adaptive foreground: the tile at 62 % of the 108 dp canvas, so it fits inside the
    # 72 dp mask (circle, squircle) and keeps a wide black border around the cube.
    canvas = ADAPTIVE[density]
    side = round(canvas * TILE_SCALE)
    fg = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    off = (canvas - side) // 2
    fg.paste(tile.resize((side, side), Image.LANCZOS), (off, off))
    save_capped(fg, os.path.join(folder, "ic_launcher_foreground.webp"))

    splash_side = round(canvas * SPLASH_SCALE)
    splash = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    off = (canvas - splash_side) // 2
    splash.paste(cube.resize((splash_side, splash_side), Image.LANCZOS), (off, off))
    save_capped(splash, os.path.join(folder, "ic_splash_foreground.webp"))

print("icons written; tile", tile.size, "from", SRC)
