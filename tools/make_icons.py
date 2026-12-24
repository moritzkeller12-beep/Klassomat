#!/usr/bin/env python3
"""Build the Klassomat launcher icons from the master image (light tile with the dark cube).

Usage: PYTHONPATH=~/tools/pylibs python3 tools/make_icons.py [tools/icon-klassomat-light.webp]

Only the cube is cut out of the master; the plate around it and its shadow are dropped. The cut-out
edge copies its colour from the cube itself, so no light or dark fringe from the plate remains.
The light master becomes the default resources (mipmap-*dpi); the dark master is the same image
with inverted colours (mipmap-night-*dpi): light cube, dark symbols, dark background.

There is one clean design for all places:
- adaptive launcher icon: transparent foreground with the cube on the 108 dp canvas, background
  is @color/ic_launcher_background; the launcher supplies the mask (circle, squircle, ...);
- splash screen (Android 12+): the same foreground bitmap, so the cube is exactly as large as on
  the home screen;
- the legacy raster icons are gone; the app supports Android 8+ (API 26+), which always uses the
  adaptive icon, so nothing can show an extra tile border.
The cube is 62 % of the visible 72 dp part of the 108 dp canvas (about 44.6 dp), the same share
the themed silhouette (ic_launcher_monochrome.xml) uses. It stays inside the 66 dp safe circle.
WebP keeps the icons small (each file is capped at MAX_BYTES).
Needs Pillow (pip3 install --target ~/tools/pylibs pillow).
"""
import os
import sys
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageOps

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/res")
LIGHT_SRC = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "tools/icon-klassomat-light.webp")

# Adaptive icon geometry: 108 dp canvas; the launcher shows the central 72 dp (visible part).
CANVAS_DP = 108
VISIBLE_DP = 72
CANVAS_PX = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
CUBE = 0.62  # cube width relative to the visible 72 dp tile
CUBE_CANVAS = CUBE * VISIBLE_DP / CANVAS_DP  # cube width relative to the 108 dp canvas
QUALITY = 95
MAX_BYTES = 8000  # every icon file stays below this size

# Bounds of the cube in the master (fractions), taken from the dark pixels of the light master.
CUBE_BOX = (0.2715, 0.2676, 0.7266, 0.7559)
BODY_CUTOFF = 128  # luminance split between cube body and plate/shadow
HOLE_VALUE = 128  # flood-fill mark for the area outside the cube while filling enclosed holes

# Resource folder prefix. The dark master is the inverted light master, so both share the cube.
VARIANTS = [
    dict(invert=False, prefix="mipmap-%s"),
    dict(invert=True, prefix="mipmap-night-%s"),
]


def save_capped(image, path):
    """Save as WebP, lowering the quality until the file fits into MAX_BYTES."""
    q = QUALITY
    while True:
        image.save(path, quality=q, method=6)
        if os.path.getsize(path) <= MAX_BYTES or q <= 60:
            return
        q -= 5


def clean_cube(master, invert):
    """Cut the cube out of a master and return it as RGBA, tightly cropped, without a fringe.

    The cube body is found by brightness (dark in the light master, light in the inverted one).
    Enclosed bright symbols become part of the cube (holes are filled); the soft shadow stays out.
    The outer 1-2 px of the mask are mixed with the plate colour, so their colour is replaced by
    the colour of the neighbouring cube pixels (defringe).
    """
    img = ImageOps.invert(master) if invert else master
    w, h = img.size
    margin = 24
    x0 = max(0, round(CUBE_BOX[0] * w) - margin)
    y0 = max(0, round(CUBE_BOX[1] * h) - margin)
    x1 = min(w, round(CUBE_BOX[2] * w) + margin)
    y1 = min(h, round(CUBE_BOX[3] * h) + margin)
    crop = img.crop((x0, y0, x1, y1)).convert("RGB")
    cw, ch = crop.size

    lum = crop.convert("L").load()
    mask = Image.new("L", crop.size, 0)
    mp = mask.load()
    for y in range(ch):
        for x in range(cw):
            v = lum[x, y]
            if (v > BODY_CUTOFF) if invert else (v < BODY_CUTOFF):
                mp[x, y] = 255

    # Fill enclosed holes (symbols drawn on the cube faces): flood the outside, keep the rest.
    filled = mask.copy()
    ImageDraw.floodfill(filled, (0, 0), HOLE_VALUE)
    filled = filled.point(lambda v: 0 if v == HOLE_VALUE else 255)

    # Interior = cube pixels that are not mixed with the plate (erode 2 px).
    interior = filled.filter(ImageFilter.MinFilter(5)).load()
    rgb = list(crop.get_flattened_data() if hasattr(crop, "get_flattened_data") else crop.getdata())
    known = bytearray(cw * ch)
    for y in range(ch):
        base = y * cw
        for x in range(cw):
            if interior[x, y]:
                known[base + x] = 1
    # Copy the interior colour outwards over the mixed edge pixels (a few layers are enough).
    for _ in range(4):
        new_known = bytearray(known)
        for y in range(1, ch - 1):
            base = y * cw
            for x in range(1, cw - 1):
                i = base + x
                if known[i]:
                    continue
                rs = gs = bs = n = 0
                for j in (i - 1, i + 1, i - cw, i + cw,
                          i - cw - 1, i - cw + 1, i + cw - 1, i + cw + 1):
                    if known[j]:
                        r, g, b = rgb[j]
                        rs += r
                        gs += g
                        bs += b
                        n += 1
                if n:
                    rgb[i] = (rs // n, gs // n, bs // n)
                    new_known[i] = 1
        known = new_known
    cleaned = Image.new("RGB", crop.size)
    cleaned.putdata(rgb)

    # Crop tightly to the cut-out cube.
    bbox = filled.getbbox()
    cube = cleaned.crop(bbox).convert("RGBA")
    cube.putalpha(filled.crop(bbox))
    return cube


def resize_cube(cube, size):
    """Resize the cube with premultiplied alpha, so transparent areas cannot darken the edge."""
    w, h = size
    r, g, b, a = cube.split()
    rp = ImageChops.multiply(r, a).resize(size, Image.LANCZOS).load()
    gp = ImageChops.multiply(g, a).resize(size, Image.LANCZOS).load()
    bp = ImageChops.multiply(b, a).resize(size, Image.LANCZOS).load()
    ap = a.resize(size, Image.LANCZOS).load()
    out = Image.new("RGBA", size, (0, 0, 0, 0))
    op = out.load()
    for y in range(h):
        for x in range(w):
            av = ap[x, y]
            if av < 4:
                continue
            op[x, y] = (
                min(255, rp[x, y] * 255 // av),
                min(255, gp[x, y] * 255 // av),
                min(255, bp[x, y] * 255 // av),
                av,
            )
    return out


master = Image.open(LIGHT_SRC).convert("RGB")
for v in VARIANTS:
    cube = clean_cube(master, v["invert"])
    for density, canvas in CANVAS_PX.items():
        folder = os.path.join(RES, v["prefix"] % density)
        os.makedirs(folder, exist_ok=True)
        # Even sizes keep the cube exactly centred on the even canvas.
        cw = round(canvas * CUBE_CANVAS / 2) * 2
        ch = round(cw * cube.size[1] / cube.size[0] / 2) * 2
        icon = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
        icon.alpha_composite(resize_cube(cube, (cw, ch)), ((canvas - cw) // 2, (canvas - ch) // 2))
        save_capped(icon, os.path.join(folder, "ic_launcher_foreground.webp"))

print("icons written; light from", LIGHT_SRC, "and dark from the same image inverted")
