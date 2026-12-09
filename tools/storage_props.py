#!/usr/bin/env python3
"""seshpd 965 - storage scenery, appended to sprites/seshpd_props.png from frame 216 on:
  barrels : open (grain inside), rusty, broken (staves + spilled grain)
  urns    : closed (clay, lid), old (faded, cracked, chipped rim), broken (bottom half + shards)
  kitchen : jug (jarro), pot with lid (pote), stack of plates (pratos)
  cabinet : double door wardrobe 16x32 (bottom + top tile): normal, broken (one door hanging), mouldy
Run from the repo root: python3 tools/storage_props.py [preview.png]   (writes the sheet only with --apply)"""
import os, sys, math
from PIL import Image

SHEET = 'core/src/main/assets/sprites/seshpd_props.png'
FIRST = 216
EDGE = (24, 19, 20)
WOOD = [(46, 28, 12), (70, 44, 18), (100, 64, 26), (124, 82, 36), (150, 104, 52), (178, 132, 74)]
DWOOD = [(34, 22, 12), (52, 36, 20), (74, 52, 30), (94, 68, 40), (112, 84, 52), (134, 104, 68)]   # old, grey-brown
IRON = [(30, 30, 36), (52, 52, 60), (82, 82, 92), (120, 120, 130)]
RUST = [(64, 30, 14), (106, 50, 20), (150, 76, 30), (186, 110, 50)]
GRAIN = [(150, 120, 60), (196, 164, 90), (230, 206, 130)]
CLAY = [(84, 40, 24), (128, 62, 34), (168, 88, 48), (200, 120, 72), (226, 156, 104)]
OLDCLAY = [(76, 62, 56), (112, 92, 80), (144, 122, 106), (172, 152, 134), (198, 182, 164)]
GLAZE = [(30, 46, 70), (46, 72, 108), (70, 104, 146), (110, 146, 184), (170, 200, 226)]
PLATE = [(120, 116, 108), (170, 166, 156), (210, 206, 196), (240, 238, 230)]
MOSS = [(36, 58, 26), (58, 90, 34), (90, 128, 48), (136, 170, 70)]
SHROOM = [(120, 60, 40), (180, 100, 60), (220, 170, 120)]


def blank(h=16):
    return Image.new('RGBA', (16, h), (0, 0, 0, 0))


def put(o, img, x, y, c, a=255):
    if 0 <= x < img.width and 0 <= y < img.height:
        o[x, y] = tuple(c[:3]) + (a,)


def outline(img):
    out = img.copy(); s = img.load(); o = out.load()
    for y in range(img.height):
        for x in range(img.width):
            if s[x, y][3]: continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < img.width and 0 <= ny < img.height and s[nx, ny][3] == 255:
                    o[x, y] = EDGE + (255,); break
    return out


def shadow(img, a=80):
    """soft contact shadow on the floor under the foot of the prop"""
    s = img.load(); W, H = img.size
    pts = [(x, y) for y in range(H) for x in range(W) if s[x, y][3] == 255]
    if not pts: return img
    l = min(p[0] for p in pts); r = max(p[0] for p in pts); b = max(p[1] for p in pts)
    sh = Image.new('RGBA', img.size, (0, 0, 0, 0)); o = sh.load()
    cx, rx = (l + r) / 2 + 0.5, (r - l) / 2 + 1.5
    for y in range(max(0, b - 2), min(H, b + 2)):
        for x in range(W):
            e = ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - b) / 2.0) ** 2
            if e <= 1: o[x, y] = (8, 6, 10, int(a * (1 - e * 0.5)))
    sh.alpha_composite(img)
    return sh


def shade(ramp, x, x0, x1, bias=0):
    """cylinder shading: light on the left third, dark on the right edge"""
    t = (x - x0) / max(1, (x1 - x0))
    i = 4 if t < 0.2 else 3 if t < 0.45 else 2 if t < 0.75 else 1
    return ramp[max(0, min(len(ramp) - 1, i + bias))]


def finish(img):
    return shadow(outline(img))


# ------------------------------------------------------------------ barrels

def barrel_body(img, wood, hoop, top=3, bot=13, x0=3, x1=12, staves=True):
    o = img.load()
    for y in range(top + 1, bot + 1):
        bulge = 1 if top + 3 <= y <= bot - 2 else 0
        for x in range(x0 - bulge, x1 + 1 + bulge):
            c = shade(wood, x, x0 - bulge, x1 + bulge)
            if staves and (x - x0) % 3 == 2 and y not in (top + 1,): c = wood[max(0, wood.index(c) - 1)]
            put(o, img, x, y, c)
    for hy in (top + 3, bot - 2):
        bulge = 1
        for x in range(x0 - bulge, x1 + 1 + bulge):
            put(o, img, x, hy, shade(hoop, x, x0 - 1, x1 + 1, -1))
    # bottom rim darker
    for x in range(x0, x1 + 1): put(o, img, x, bot, wood[0])


def barrel_top(img, inside, wood, top=3, x0=3, x1=12):
    """the top ellipse: rim of wood and the inside (lid planks or contents)"""
    o = img.load()
    for x in range(x0 + 1, x1): put(o, img, x, top - 1, wood[3])
    for x in range(x0, x1 + 1): put(o, img, x, top, wood[3])
    for x in range(x0 + 1, x1): put(o, img, x, top + 1, wood[2])
    for x in range(x0 + 1, x1):
        put(o, img, x, top, inside(x, 0));
    for x in range(x0 + 2, x1 - 1):
        put(o, img, x, top - 1, inside(x, -1)); put(o, img, x, top + 1, inside(x, 1))


def barrel_open():
    img = blank(); barrel_body(img, WOOD, IRON)
    def inside(x, r):
        if r == -1: return (28, 18, 10)
        return GRAIN[(x * 7 + r * 3) % 3] if r >= 0 else GRAIN[0]
    barrel_top(img, inside, WOOD)
    o = img.load()
    put(o, img, 6, 2, GRAIN[2]); put(o, img, 8, 2, GRAIN[1]); put(o, img, 7, 1, GRAIN[1])   # little heap of grain
    return finish(img)


def barrel_rusty():
    img = blank(); barrel_body(img, DWOOD, RUST)
    def inside(x, r): return DWOOD[2] if (x % 3) else DWOOD[1]
    barrel_top(img, inside, DWOOD)
    o = img.load()
    # rust streaks running down from the hoops, a stain and a missing nail
    for (x, y) in ((5, 7), (5, 8), (9, 8), (9, 9), (10, 12), (6, 12)):
        put(o, img, x, y, RUST[1])
    for (x, y) in ((4, 9), (4, 10), (11, 6)):
        put(o, img, x, y, MOSS[1])
    return finish(img)


def barrel_broken():
    """the bottom half of a barrel, jagged staves, a loose hoop and grain spilled on the floor"""
    img = blank(); o = img.load()
    tops = [9, 7, 10, 8, 11, 9, 7, 10, 9, 11]
    for i, x in enumerate(range(3, 13)):
        for y in range(tops[i], 14):
            put(o, img, x, y, shade(DWOOD, x, 3, 12))
    for x in range(3, 13): put(o, img, x, 12, shade(IRON, x, 3, 12, -1))
    for x in range(3, 13): put(o, img, x, 13, DWOOD[0])
    # dark inside behind the low staves
    for x in range(4, 12):
        y = tops[x - 3]
        if y >= 9: put(o, img, x, y, (30, 20, 12))
    # loose stave and spilled grain
    for x, y in ((12, 5), (13, 6), (14, 7)): put(o, img, x, y, DWOOD[3])
    for x, y in ((13, 5), (14, 6), (15, 7)): put(o, img, x, y, DWOOD[1])
    for x, y, k in ((1, 14, 1), (2, 14, 2), (2, 13, 0), (13, 14, 1), (14, 14, 2), (14, 13, 1), (0, 14, 0)):
        put(o, img, x, y, GRAIN[k])
    return finish(img)


# ------------------------------------------------------------------ urns

def urn_shape(img, ramp, y0=2, y1=14, rim=True):
    """neck 4px wide, shoulders out to 12px, belly, narrow foot"""
    o = img.load()
    widths = {y0: 3, y0 + 1: 2, y0 + 2: 2, y0 + 3: 4, y0 + 4: 5, y0 + 5: 6, y0 + 6: 6, y0 + 7: 6, y0 + 8: 5, y0 + 9: 4, y0 + 10: 3, y0 + 11: 3}
    for y in range(y0, y1):
        hw = widths.get(y, 3)
        x0, x1 = 8 - hw, 7 + hw
        for x in range(x0, x1 + 1):
            put(o, img, x, y, shade(ramp, x, x0, x1))
    # rim line and a band
    for x in range(5, 11): put(o, img, x, y0, ramp[3] if x < 8 else ramp[2])
    for x in range(3, 13):
        if img.getpixel((x, y0 + 6))[3]: put(o, img, x, y0 + 6, ramp[1] if x > 9 else ramp[2])
    return o


def urn_closed():
    img = blank(); o = urn_shape(img, CLAY)
    # lid with a knob
    for x in range(5, 11): put(o, img, x, 2, CLAY[4] if x < 8 else CLAY[3])
    put(o, img, 7, 1, CLAY[3]); put(o, img, 8, 1, CLAY[2])
    # painted pattern on the belly
    for x in (4, 6, 8, 10): put(o, img, x, 9, (60, 30, 20))
    for x in (5, 7, 9, 11): put(o, img, x, 10, (60, 30, 20))
    return finish(img)


def urn_old():
    img = blank(); o = urn_shape(img, OLDCLAY)
    # chipped rim (no lid), dark mouth, cracks and a faded band
    put(o, img, 6, 2, (34, 26, 24)); put(o, img, 7, 2, (34, 26, 24)); put(o, img, 8, 2, (34, 26, 24))
    img.putpixel((10, 2), (0, 0, 0, 0))
    for x, y in ((9, 5), (9, 6), (10, 7), (10, 8), (11, 9), (5, 10), (5, 11), (6, 12)):
        put(o, img, x, y, OLDCLAY[0])
    for x, y in ((4, 12), (3, 9)): put(o, img, x, y, MOSS[1])
    return finish(img)


def urn_broken():
    img = blank(); o = img.load()
    # bottom of the urn, jagged top
    tops = {4: 11, 5: 9, 6: 10, 7: 8, 8: 10, 9: 9, 10: 11, 11: 12}
    for x, t in tops.items():
        for y in range(t, 14): put(o, img, x, y, shade(CLAY, x, 4, 11))
        if t <= 10 and x not in (4, 11): put(o, img, x, t, (40, 22, 14))
    for x in range(6, 10): put(o, img, x, 14, CLAY[1])
    # shards around
    for pts, k in ((((1, 12), (2, 12), (2, 13)), 3), (((13, 11), (14, 11), (13, 12)), 2), (((12, 14), (13, 14)), 4), (((2, 9), (3, 8)), 2)):
        for x, y in pts: put(o, img, x, y, CLAY[k])
    return finish(img)


# ------------------------------------------------------------------ kitchen pieces

def jug():
    """a clay jug (jarro) with a glazed top half, a spout and a handle"""
    img = blank(); o = img.load()
    widths = {4: 2, 5: 2, 6: 3, 7: 4, 8: 4, 9: 4, 10: 4, 11: 4, 12: 3, 13: 3}
    for y, hw in widths.items():
        x0, x1 = 7 - hw, 6 + hw
        for x in range(x0, x1 + 1):
            put(o, img, x, y, shade(GLAZE if y <= 8 else CLAY, x, x0, x1))
    for x in range(4, 10): put(o, img, x, 3, GLAZE[3] if x < 7 else GLAZE[2])
    put(o, img, 3, 3, GLAZE[3]); put(o, img, 2, 2, GLAZE[3])                 # spout
    for x, y in ((11, 5), (12, 6), (12, 7), (12, 8), (11, 9)): put(o, img, x, y, CLAY[2])   # handle
    for x in range(5, 9): put(o, img, x, 4, (20, 26, 40))                    # dark mouth
    return finish(img)


def pot():
    """a squat glazed pot (pote) with a lid tied with string"""
    img = blank(); o = img.load()
    widths = {7: 4, 8: 5, 9: 6, 10: 6, 11: 6, 12: 5, 13: 4}
    for y, hw in widths.items():
        x0, x1 = 8 - hw, 7 + hw
        for x in range(x0, x1 + 1): put(o, img, x, y, shade(GLAZE, x, x0, x1, -1))
    for x in range(4, 12): put(o, img, x, 6, (200, 186, 150) if x < 8 else (166, 150, 116))   # cloth lid
    for x in range(5, 11): put(o, img, x, 5, (220, 208, 174) if x < 8 else (186, 170, 134))
    for x in range(3, 13): put(o, img, x, 7, (122, 90, 50))                                     # string
    put(o, img, 12, 8, (122, 90, 50)); put(o, img, 13, 9, (122, 90, 50))
    return finish(img)


def plates():
    """a stack of plates with a cup"""
    img = blank(); o = img.load()
    for i in range(4):
        y = 13 - i * 2
        for x in range(3, 13):
            put(o, img, x, y, PLATE[2] if x < 9 else PLATE[1])
            put(o, img, x, y + 1, PLATE[0])
        put(o, img, 3, y + 1, PLATE[1]); put(o, img, 12, y, PLATE[1])
    for x in range(4, 12): put(o, img, x, 6, PLATE[3] if x < 8 else PLATE[2])
    for x in range(5, 11): put(o, img, x, 5, PLATE[3])
    for x in range(6, 10): put(o, img, x, 6, PLATE[1])                      # the hollow of the top plate
    for y in range(2, 5):                                                    # a cup on top
        for x in range(9, 13): put(o, img, x, y, GLAZE[3] if x < 11 else GLAZE[2])
    put(o, img, 13, 3, GLAZE[2])
    for x in range(10, 12): put(o, img, x, 2, GLAZE[0])
    return finish(img)


# ------------------------------------------------------------------ cabinet (16x32)

def cabinet(kind):
    """kind 0 normal, 1 broken (right door hanging open, dark shelves), 2 mouldy"""
    wood = WOOD if kind == 0 else DWOOD
    img = blank(32); o = img.load()
    x0, x1, y0, y1 = 2, 13, 9, 29
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): put(o, img, x, y, wood[3] if x < 8 else wood[2])
    # cornice and feet
    for x in range(x0 - 1, x1 + 2):
        put(o, img, x, y0 - 1, wood[4]); put(o, img, x, y0, wood[2])
    for x in range(x0, x1 + 1): put(o, img, x, y0 - 2, wood[3])
    for x in (x0, x0 + 1, x1 - 1, x1): put(o, img, x, y1 + 1, wood[0])
    # the two doors with a panel each
    for x0d in (3, 8):
        for y in range(y0 + 2, y1 - 1):
            put(o, img, x0d, y, wood[4]); put(o, img, x0d + 4, y, wood[1])
        for x in range(x0d, x0d + 5):
            put(o, img, x, y0 + 2, wood[4]); put(o, img, x, y1 - 1, wood[1])
        for y in range(y0 + 4, y1 - 3):
            for x in range(x0d + 1, x0d + 4): put(o, img, x, y, wood[2] if x0d == 3 else wood[1])
    # gap between the doors, handles, hinges
    for y in range(y0 + 2, y1 - 1): put(o, img, 7, y, wood[0])
    put(o, img, 6, 19, IRON[3]); put(o, img, 6, 20, IRON[2]); put(o, img, 9, 19, IRON[3]); put(o, img, 9, 20, IRON[2])
    for y in (y0 + 3, y1 - 3): put(o, img, 2, y, IRON[2]); put(o, img, 13, y, IRON[1])
    if kind == 1:
        # right door gone: dark inside with shelves and junk; the door leans broken against the side
        for y in range(y0 + 2, y1 - 1):
            for x in range(8, 13): put(o, img, x, y, (26, 18, 12))
        for ys in (15, 21, 27):
            for x in range(8, 13): put(o, img, x, ys, wood[1])
        put(o, img, 9, 14, CLAY[3]); put(o, img, 10, 14, CLAY[2]); put(o, img, 11, 20, PLATE[2]); put(o, img, 12, 20, PLATE[1])
        for y in range(y0 + 6, y1 + 1):
            x = 14 + (1 if y > y0 + 12 else 0)
            put(o, img, x, y, wood[2] if y % 5 else wood[1])
        put(o, img, 13, y0 + 3, wood[0])
        for x, y in ((5, 12), (4, 13), (5, 14)): put(o, img, x, y, wood[0])   # crack in the left door
    if kind == 2:
        for x, y in ((2, 25), (2, 26), (3, 26), (3, 27), (4, 28), (2, 28), (3, 28), (12, 27), (13, 27), (13, 28), (11, 28),
                     (5, 8), (6, 8), (10, 9), (11, 9), (2, 15), (2, 16), (3, 16), (12, 12), (13, 12), (13, 13)):
            put(o, img, x, y, MOSS[(x + y) % 3 + 1])
        for x, y in ((3, 22), (4, 23), (10, 24), (11, 25), (9, 13), (4, 16)):
            put(o, img, x, y, MOSS[0])
        # two little mushrooms on the base and a stain
        put(o, img, 1, 28, SHROOM[1]); put(o, img, 0, 28, SHROOM[2]); put(o, img, 1, 29, SHROOM[2])
        put(o, img, 14, 26, SHROOM[1]); put(o, img, 14, 27, SHROOM[2])
    img = outline(img)
    img = shadow(img)
    return img.crop((0, 16, 16, 32)), img.crop((0, 0, 16, 16))


# ------------------------------------------------------------------ wall pieces (965: give a rope)

def vines():
    """vines hanging down a wall face, with leaves"""
    img = blank(); o = img.load()
    import random
    rnd = random.Random(7)
    for sx, length in ((3, 12), (7, 15), (11, 10), (13, 6)):
        x = sx
        for y in range(0, length):
            if rnd.random() < 0.25: x += rnd.choice((-1, 1))
            x = max(1, min(14, x))
            put(o, img, x, y, MOSS[1] if y % 3 else MOSS[0])
            if rnd.random() < 0.45:
                lx = x + rnd.choice((-1, 1))
                put(o, img, lx, y, MOSS[2]); 
                if rnd.random() < 0.5: put(o, img, lx, y - 1, MOSS[3])
    return outline_soft(img)


def web():
    """a cobweb in the top corners of a wall face"""
    img = blank(); o = img.load()
    W = (214, 214, 220)
    import math
    for cx, sgn in ((0, 1), (15, -1)):
        for ang in (0, 30, 60, 90):
            a = math.radians(ang)
            for r in range(0, 9 if cx == 0 else 6):
                x = int(round(cx + sgn * r * math.cos(a))); y = int(round(r * math.sin(a)))
                put(o, img, x, y, W, 200)
        for rr in ((3, 150), (6, 120), (8, 100)) if cx == 0 else ((3, 150), (5, 110)):
            for t in range(0, 91, 6):
                a = math.radians(t)
                x = int(round(cx + sgn * rr[0] * math.cos(a))); y = int(round(rr[0] * math.sin(a) + (1 if 20 < t < 70 else 0)))
                if 0 <= x < 16 and 0 <= y < 16 and not o[x, y][3]: put(o, img, x, y, W, rr[1])
    put(o, img, 4, 10, (40, 30, 30)); put(o, img, 4, 9, W, 160)   # a little spider hanging
    return img


def outline_soft(img):
    out = img.copy(); s = img.load(); o = out.load()
    for y in range(16):
        for x in range(16):
            if s[x, y][3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and s[x + dx, y + dy][3] == 255 for dx, dy in ((1, 0), (-1, 0))):
                o[x, y] = (16, 24, 12, 200)
    return out


def build():
    out = [('barril aberto', barrel_open()), ('barril enferrujado', barrel_rusty()), ('barril quebrado', barrel_broken()),
           ('urna', urn_closed()), ('urna velha', urn_old()), ('urna quebrada', urn_broken()),
           ('jarro', jug()), ('pote', pot()), ('pratos', plates())]
    for k, n in ((0, 'armario'), (1, 'armario quebrado'), (2, 'armario mofado')):
        b, t = cabinet(k)
        out += [(n, b), (n + ' topo', t)]
    out += [('vinhas', vines()), ('teia', web())]
    return out


if __name__ == '__main__':
    frames = build()
    if '--apply' in sys.argv:
        sheet = Image.open(SHEET).convert('RGBA')
        need = ((FIRST + len(frames) - 1) // 16 + 1) * 16
        if sheet.height < need:
            big = Image.new('RGBA', (sheet.width, need)); big.paste(sheet, (0, 0)); sheet = big
        for k, (_, img) in enumerate(frames):
            f = FIRST + k
            x, y = (f % 16) * 16, (f // 16) * 16
            sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
            sheet.alpha_composite(img, (x, y))
        sheet.save(SHEET)
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if args:
        floor = Image.open('core/src/main/assets/environment/tiles_sewers.png').convert('RGBA').crop((0, 0, 16, 16))
        names = [n for n, _ in frames]
        d = dict(frames)
        single = [n for n in names if not n.startswith('armario')]
        wall = Image.open('core/src/main/assets/environment/tiles_sewers.png').convert('RGBA').crop((16*0, 16*12, 16, 16*13))
        Z = 6
        pv = Image.new('RGBA', (max(len(single), 3 * 2) * 18 + 2, 2 * 18 + 34 + 4), (20, 18, 20, 255))
        for i, n in enumerate(single):
            pv.alpha_composite(wall if n in ('vinhas', 'teia') else floor, (2 + i * 18, 2)); pv.alpha_composite(d[n], (2 + i * 18, 2))
        for i, n in enumerate(('armario', 'armario quebrado', 'armario mofado')):
            x = 2 + i * 18
            for yy in (22, 38): pv.alpha_composite(floor, (x, yy))
            pv.alpha_composite(d[n + ' topo'], (x, 22)); pv.alpha_composite(d[n], (x, 38))
        pv.resize((pv.width * Z, pv.height * Z), Image.NEAREST).save(args[0])
