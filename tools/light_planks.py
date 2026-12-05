#!/usr/bin/env python3
"""seshpd 960 - extra frames appended to sprites/seshpd_props.png (after the moss copies, 134+):
134 wall torch, 135 campfire, 136 fire barrel, 137-141 nail plank (5 looks, barricade wood colours).
Run from the repo root: python3 tools/light_planks.py [preview.png]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import props as P

SHEET = 'core/src/main/assets/sprites/seshpd_props.png'
WOOD = [(53, 42, 24), (63, 49, 23), (83, 69, 42), (102, 84, 43), (110, 91, 48), (125, 101, 50)]
IRON = [(30, 29, 34), (50, 48, 56), (74, 72, 82), (104, 101, 112), (150, 146, 158)]
FIRE = [(196, 70, 20), (240, 130, 30), (255, 200, 70), (255, 245, 190)]
STONE = [(58, 56, 60), (84, 82, 88), (110, 108, 114)]
NAIL = (150, 146, 140)
RUST = (120, 70, 40)


def px(o, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        o[x, y] = c + (255,)


def flame(o, cx, base, h, w):
    """a little tear-shaped flame, bottom centre at (cx, base)"""
    for k in range(h):
        y = base - k
        half = max(0, round(w / 2 * (1 - (k / h) ** 1.3)))
        for x in range(cx - half, cx + half + 1):
            d = abs(x - cx) / max(1, half) if half else 0
            c = FIRE[3] if (d < 0.35 and k < h * 0.6) else FIRE[2] if d < 0.7 else FIRE[1]
            if k >= h - 2: c = FIRE[1] if d < 0.5 else FIRE[0]
            px(o, x, y, c)


def torch():
    img = P.blank(); o = img.load()
    for y in range(8, 15): px(o, 7, y, WOOD[4]); px(o, 8, y, WOOD[2])     # handle
    for x in range(5, 11): px(o, x, 11, IRON[2])                         # bracket ring
    px(o, 5, 12, IRON[1]); px(o, 10, 12, IRON[1]); px(o, 7, 13, IRON[3]); px(o, 8, 13, IRON[2])
    for x in range(6, 10): px(o, x, 8, IRON[3]); px(o, x, 7, WOOD[0])   # head wrap
    flame(o, 7, 6, 6, 4); px(o, 8, 5, FIRE[2])
    return P.outline(img)


def campfire():
    img = P.blank(); o = img.load()
    for (x, y) in ((3, 13), (5, 14), (8, 14), (11, 14), (13, 13), (2, 11), (14, 11)):
        px(o, x, y, STONE[2]); px(o, x + 1, y, STONE[1])
    for k in range(9):                                                    # two crossed logs
        px(o, 3 + k, 13 - k // 3, WOOD[4] if k % 2 else WOOD[3]); px(o, 3 + k, 14 - k // 3, WOOD[1])
        px(o, 12 - k, 13 - k // 3, WOOD[5] if k % 2 else WOOD[2]); px(o, 12 - k, 14 - k // 3, WOOD[0])
    flame(o, 8, 11, 9, 6); flame(o, 5, 11, 5, 2); flame(o, 11, 11, 6, 2)
    return P.outline(img)


def fire_barrel():
    img = P.blank(); o = img.load()
    for y in range(8, 16):
        for x in range(4, 12):
            c = IRON[3] if x == 10 else IRON[2] if x > 7 else IRON[1]
            if y in (9, 13): c = IRON[4] if x > 6 else IRON[3]
            px(o, x, y, c)
    for x in range(4, 12): px(o, x, 7, IRON[0])
    for x in range(5, 11): px(o, x, 7, (60, 30, 16))
    flame(o, 8, 7, 7, 6); flame(o, 6, 7, 4, 2); flame(o, 10, 7, 5, 2)
    return P.outline(img)


def plank(x0, y0, x1, y1, o, nails=(), broken=False):
    """a 3-wide plank from (x0,y0) to (x1,y1)"""
    n = max(abs(x1 - x0), abs(y1 - y0))
    for i in range(n + 1):
        if broken and n // 2 - 1 <= i <= n // 2: continue
        x = round(x0 + (x1 - x0) * i / n); y = round(y0 + (y1 - y0) * i / n)
        horiz = abs(x1 - x0) >= abs(y1 - y0)
        for j, c in enumerate((WOOD[5], WOOD[3], WOOD[1])):
            if horiz: px(o, x, y + j - 1, c)
            else: px(o, x + j - 1, y, c)
    for (x, y) in nails:
        px(o, x, y, NAIL); px(o, x + 1, y, RUST)


def planks(v):
    img = P.blank(); o = img.load()
    if v == 0: plank(2, 8, 13, 8, o, nails=((4, 8), (11, 7)))
    elif v == 1: plank(3, 12, 12, 4, o, nails=((5, 10), (10, 5), (8, 7)))
    elif v == 2:
        plank(2, 6, 13, 10, o, nails=((4, 6), (11, 9)))
        plank(5, 13, 10, 3, o, nails=((7, 8),))
    elif v == 3: plank(1, 9, 14, 9, o, nails=((3, 9), (8, 8), (12, 9)), broken=True)
    else:
        plank(4, 3, 9, 13, o, nails=((6, 6), (8, 11)))
        for (x, y) in ((10, 5), (11, 9), (3, 10)): px(o, x, y, NAIL); px(o, x, y - 1, (190, 186, 178))   # loose nails
    return P.outline(img)


frames = [torch(), campfire(), fire_barrel()] + [planks(v) for v in range(5)]
sheet = Image.open(SHEET).convert('RGBA')
for k, img in enumerate(frames):
    f = 134 + k
    x, y = (f % 16) * 16, (f // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(SHEET)
if len(sys.argv) > 1:
    pv = Image.new('RGBA', (16 * len(frames), 16), (70, 68, 64, 255))
    for k, img in enumerate(frames): pv.alpha_composite(img, (16 * k, 0))
    pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(sys.argv[1])
