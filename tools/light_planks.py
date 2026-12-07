#!/usr/bin/env python3
"""seshpd 960 - extra frames appended to sprites/seshpd_props.png (after the moss copies, 134+):
134 wall torch, 135 campfire, 136 fire barrel, 137-141 nail plank (5 looks, barricade wood colours),
142-156 flame animation (5 frames each: torch, campfire, fire barrel; 963).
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


def px(o, x, y, c, a=255):
    if 0 <= x < 16 and 0 <= y < 16:
        o[x, y] = tuple(c[:3]) + (a,)


EDGE = (24, 19, 20)
RUSTI = [(40, 32, 31), (58, 46, 41), (78, 61, 50), (98, 76, 58), (120, 92, 66)]   # rusty iron, dark -> light
EMBER = [(70, 24, 14), (140, 46, 20), (205, 92, 34), (240, 150, 60)]
FL = [(150, 46, 22), (212, 98, 32), (242, 170, 62), (255, 232, 160)]               # softer flame colours


def soft_outline(img):
    return P.outline(img, EDGE + (255,))


def flame_frame(kind, f):
    """one of 5 animation frames of a flame, its foot at the bottom middle of the 16x16 picture.
    kind: 0 torch (small), 1 campfire (medium), 2 fire barrel (wide)"""
    import math
    img = P.blank(); o = img.load()
    h0, w = ((7, 4), (9, 7), (9, 8))[kind]
    ph = 2 * math.pi * f / 5
    h = h0 + (0, 1, 0, -1, 1)[f]
    def tongue(cx, h, w, amp, phase, base=15):
        for k in range(h):
            y = base - k
            t = k / h
            half = w / 2 * (1 - t ** 1.25) * (1 + 0.12 * math.sin(phase + k))
            sx = cx + amp * t ** 1.4 * math.sin(phase + k * 0.55)
            for x in range(round(sx - half - 0.4), round(sx + half + 0.4) + 1):
                d = abs(x - sx) / max(0.5, half + 0.5)
                if d > 1: continue
                if t > 0.82 or d > 0.8: c, a = FL[0] if t > 0.82 else FL[1], 200 if t > 0.82 else 235
                elif d < 0.3 and t < 0.45: c, a = FL[3], 255
                elif d < 0.66: c, a = FL[2], 255
                else: c, a = FL[1], 255
                if o[x, y][3] and o[x, y][:3] in (FL[3], FL[2]) and c in (FL[0], FL[1]): continue
                px(o, x, y, c, a)
    amp = (0.9, 1.4, 1.5)[kind]
    tongue(7.5, h, w, amp, ph)
    if kind:
        tongue(7.5 - w * 0.33, max(3, h // 2 + (1, 0, 2, 1, 0)[f]), max(2, w // 3), 0.8, ph + 2)
        tongue(7.5 + w * 0.33, max(3, h // 2 + (0, 2, 1, 0, 1)[f]), max(2, w // 3), 0.8, ph + 4)
    # a spark that comes loose and rises
    sy = 15 - h - 1 - (f % 3)
    sx = 7 + (-1, 1, 0, 2, -2)[f] * (1 + kind // 2)
    if sy >= 0: px(o, sx, sy, FL[2], 200)
    return img


def torch():
    """an iron wall sconce with a wrapped torch (the flame is drawn on top, animated)"""
    img = P.blank(); o = img.load()
    for y in range(10, 14): px(o, 7, y, RUSTI[1]); px(o, 8, y, RUSTI[2])      # wall plate
    px(o, 7, 14, RUSTI[0]); px(o, 8, 14, RUSTI[1])
    for x in range(5, 11): px(o, x, 12, RUSTI[3] if x < 9 else RUSTI[2])     # bracket arm / ring
    px(o, 5, 11, RUSTI[2]); px(o, 10, 11, RUSTI[1])
    for y in range(7, 13): px(o, 7, y, WOOD[4]); px(o, 8, y, WOOD[2])        # handle
    for x in (6, 7, 8, 9): px(o, x, 6, (52, 40, 30)); px(o, x, 5, (70, 52, 36))   # charred wrap
    px(o, 7, 5, EMBER[2]); px(o, 8, 4, EMBER[1]); px(o, 6, 4, EMBER[0])
    return soft_outline(img)


def campfire():
    img = P.blank(); o = img.load()
    stones = ((2, 11), (4, 13), (7, 14), (10, 13), (12, 11), (3, 9), (12, 9))
    for (x, y) in stones:
        px(o, x, y, STONE[2]); px(o, x + 1, y, STONE[1]); px(o, x, y + 1, STONE[1]); px(o, x + 1, y + 1, STONE[0])
    for k in range(8):                                                       # two crossed logs
        px(o, 4 + k, 12 - k // 3, WOOD[3] if k % 2 else WOOD[2]); px(o, 4 + k, 13 - k // 3, WOOD[0])
        px(o, 11 - k, 12 - k // 3, WOOD[4] if k % 2 else WOOD[3]); px(o, 11 - k, 13 - k // 3, WOOD[1])
    for (x, y) in ((4, 12), (11, 12)): px(o, x, y, (42, 32, 26))             # charred ends
    for (x, y, c) in ((6, 11, 1), (7, 11, 3), (8, 11, 2), (9, 11, 1), (7, 12, 2), (8, 12, 1), (6, 10, 0), (9, 10, 0)):
        px(o, x, y, EMBER[c])                                                # glowing coals
    return soft_outline(img)


def fire_barrel():
    """a dented rusty drum with vent holes, coals glowing at the mouth"""
    img = P.blank(); o = img.load()
    shade = [0, 1, 2, 3, 4, 3, 3, 2, 1, 0]
    for y in range(6, 16):
        for i, x in enumerate(range(3, 13)):
            c = RUSTI[shade[i]]
            if y in (8, 13): c = RUSTI[min(4, shade[i] + 1)]                 # hoops
            if y == 15: c = RUSTI[max(0, shade[i] - 1)]
            px(o, x, y, c)
    for (x, y) in ((5, 10), (9, 11), (10, 7), (4, 14)): px(o, x, y, (112, 62, 36))   # rust
    for x in (6, 7): px(o, x, 11, EMBER[2])                                  # vent holes
    for x in (9, 10): px(o, x, 10, EMBER[1])
    px(o, 6, 10, EMBER[0]); px(o, 10, 11, EMBER[0])
    for x in range(3, 13): px(o, x, 5, RUSTI[3] if 4 < x < 11 else RUSTI[2])   # rim
    for x in range(4, 12): px(o, x, 6, EMBER[(x * 7) % 3])                  # coals inside the mouth
    px(o, 7, 6, EMBER[3]); px(o, 9, 6, EMBER[2])
    return soft_outline(img)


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
frames += [flame_frame(k, f) for k in range(3) for f in range(5)]   # 142-156: flames (torch, campfire, barrel) x 5
sheet = Image.open(SHEET).convert('RGBA')
if sheet.height < 160:                       # room for the flame frames
    big = Image.new('RGBA', (sheet.width, 160)); big.paste(sheet, (0, 0)); sheet = big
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
