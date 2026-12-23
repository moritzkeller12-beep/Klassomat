#!/usr/bin/env python3
"""Build the Klassomat launcher icons from the master image (light tile with the dark cube).

Usage: PYTHONPATH=~/tools/pylibs python3 tools/make_icons.py [tools/icon-klassomat-light.webp]

The light master becomes the default resources (mipmap-*dpi). The dark master is the same image
with inverted colours (mipmap-night-*dpi): dark tile, light cube, dark symbols, no metallic look.
So a light system theme shows the light icon and a dark one shows the dark icon.
Writes ic_launcher.webp (legacy), ic_launcher_foreground.webp (adaptive) and
ic_splash_foreground.webp (splash screen: only the cube, no tile border) for every density.
WebP keeps the icons small (each file is capped at 5500 bytes).
Needs Pillow (pip3 install --target ~/tools/pylibs pillow).
"""
import os
import sys
from PIL import Image, ImageDraw, ImageOps

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/res")
LIGHT_SRC = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "tools/icon-klassomat-light.webp")

LEGACY = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
ADAPTIVE = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
CORNER = 0.225  # corner radius of the legacy icon, as a fraction of its side
TILE_CORNER = 0.18  # corner radius of the tile inside the master, as a fraction of the tile side
TILE_SCALE = 0.62  # tile side relative to the icon side: wide border around the cube
QUALITY = 95
MAX_BYTES = 5500  # every icon file stays below this size
SPLASH_SCALE = 0.80  # side of the cube image relative to the adaptive icon canvas
SPLASH_FADE = (0.30, 0.39)  # radius (full alpha, zero alpha) as a fraction of the master side

TILE = (0.1045, 0.1016, 0.8936, 0.8994)  # tile bounds (left, top, right, bottom) in the light master
LIGHT_BACKGROUND = (242, 242, 247, 255)  # @color/ic_launcher_background in values/colors.xml
DARK_BACKGROUND = (11, 11, 13, 255)  # @color/ic_launcher_background in values-night/colors.xml

# Resource folder prefix and the canvas colour around the tile. The dark master is the inverted
# light master, so both share the same tile bounds.
VARIANTS = [
    dict(invert=False, background=LIGHT_BACKGROUND, prefix="mipmap-%s"),
    dict(invert=True, background=DARK_BACKGROUND, prefix="mipmap-night-%s"),
]


def save_capped(image, path):
    """Save as WebP, lowering the quality until the file fits into MAX_BYTES."""
    q = QUALITY
    while True:
        image.save(path, quality=q, method=6)
        if os.path.getsize(path) <= MAX_BYTES or q <= 60:
            return
        q -= 5


def round_mask(side, radius):
    """Anti-aliased rounded-square alpha mask (white inside, black outside)."""
    big = side * 4
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, big - 1, big - 1), radius=round(big * radius), fill=255)
    return mask.resize((side, side), Image.LANCZOS)


def prepare(img, invert):
    """Cut the rounded tile and the faded splash cube out of a master."""
    w, h = img.size
    if w != h:
        s = min(w, h)
        img = img.crop(((w - s) // 2, (h - s) // 2, (w - s) // 2 + s, (h - s) // 2 + s))
        w = h = s
    if invert:
        img = ImageOps.invert(img)

    tile = img.crop((round(TILE[0] * w), round(TILE[1] * h), round(TILE[2] * w), round(TILE[3] * h))).convert("RGBA")
    tside = max(tile.size)
    tile = tile.resize((tside, tside), Image.LANCZOS)
    tile.putalpha(round_mask(tside, TILE_CORNER))

    # Splash foreground: only the cube from the middle of the master, without the tile border.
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
    return tile, cube


def with_tile(side, tile, background):
    """Square icon canvas: background colour with the tile centred at TILE_SCALE."""
    canvas = Image.new("RGBA", (side, side), background)
    inner = round(side * TILE_SCALE)
    off = (side - inner) // 2
    canvas.alpha_composite(tile.resize((inner, inner), Image.LANCZOS), (off, off))
    return canvas


def rounded(icon):
    """Legacy launcher icon with transparent rounded corners (launchers show it as it is).

    Lint requires the corners to be transparent (IconLauncherShape).
    """
    out = icon.convert("RGBA")
    out.putalpha(round_mask(out.size[0], CORNER))
    return out


master = Image.open(LIGHT_SRC).convert("RGB")
for v in VARIANTS:
    tile, cube = prepare(master, v["invert"])
    background = v["background"]
    for density in LEGACY:
        folder = os.path.join(RES, v["prefix"] % density)
        os.makedirs(folder, exist_ok=True)
        save_capped(rounded(with_tile(LEGACY[density], tile, background)),
                    os.path.join(folder, "ic_launcher.webp"))

        # Adaptive foreground: the tile at 62 % of the 108 dp canvas, so it fits inside the
        # 72 dp mask (circle, squircle) and keeps a wide border around the cube.
        canvas = ADAPTIVE[density]
        side = round(canvas * TILE_SCALE)
        fg = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
        off = (canvas - side) // 2
        fg.alpha_composite(tile.resize((side, side), Image.LANCZOS), (off, off))
        save_capped(fg, os.path.join(folder, "ic_launcher_foreground.webp"))

        splash_side = round(canvas * SPLASH_SCALE)
        splash = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
        off = (canvas - splash_side) // 2
        splash.alpha_composite(cube.resize((splash_side, splash_side), Image.LANCZOS), (off, off))
        save_capped(splash, os.path.join(folder, "ic_splash_foreground.webp"))

print("icons written; light from", LIGHT_SRC, "and dark from the same image inverted")
