#!/usr/bin/env python3
"""seshpd 964 - light sources by region, appended to sprites/seshpd_props.png from frame 160 on:
  prison : iron lamp post (16x32: post + lantern on the tile above), 2 glow frames
  caves  : glowing fungi (3 looks) and crystals (3 looks), floor-sized like short grass
  dwarves: light crystal on a carved pedestal (16x32), 2 glow frames
  depths : lava rock (2 looks x 3 pulse frames) and fire crystals (2 looks)
Run from the repo root: python3 tools/light_regions.py [preview.png]   (writes the sheet only with --apply)"""
import os, sys, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import props as P

SHEET = 'core/src/main/assets/sprites/seshpd_props.png'
FIRST = 160
EDGE = (24, 19, 20)
IRON = [(26, 25, 30), (44, 42, 50), (66, 64, 74), (96, 93, 104), (138, 134, 146)]
STONE_D = [(70, 74, 84), (98, 102, 112), (128, 132, 140), (160, 164, 170)]       # dwarf stone, cool grey
BASALT = [(30, 26, 28), (46, 40, 42), (64, 56, 56), (84, 74, 72)]
LAVA = [(150, 40, 16), (222, 90, 26), (255, 170, 60), (255, 236, 160)]
CYAN = [(18, 52, 70), (34, 100, 130), (70, 170, 196), (160, 236, 244), (232, 255, 255)]
VIOLET = [(56, 30, 86), (104, 58, 156), (164, 118, 216), (222, 200, 250), (250, 246, 255)]
FIRE = [(86, 22, 12), (162, 48, 20), (226, 108, 40), (255, 186, 90), (255, 240, 192)]
FUNGUS = [(26, 64, 62), (44, 130, 112), (100, 214, 170), (200, 255, 228)]
STEM = [(120, 116, 100), (168, 164, 144), (206, 202, 182)]
GLASS = [(255, 214, 120), (255, 238, 180), (230, 160, 70)]


def px(o, x, y, c, a=255):
    if 0 <= x < 16 and 0 <= y < 16:
        o[x, y] = tuple(c[:3]) + (a,)


def outline(img):
    return P.outline(img, EDGE + (255,))


def glow(img, col, a=70):
    """a soft 1px halo of light colour around opaque pixels (drawn under them)"""
    out = P.blank(); o = out.load(); s = img.load()
    for y in range(16):
        for x in range(16):
            if s[x, y][3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and s[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                px(o, x, y, col, a)
    out.alpha_composite(img)
    return out


# ------------------------------------------------------------------ prison: iron lamp post (thin, 3px)

def shadow_ellipse(o, cx, cy, rx, ry, a=80):
    """a soft contact shadow on the floor (sits the piece IN the scene)"""
    for y in range(16):
        for x in range(16):
            u = (x + 0.5 - cx) / rx; v = (y + 0.5 - cy) / ry
            e = u * u + v * v
            if e <= 1 and not o[x, y][3]: o[x, y] = (8, 6, 10, int(a * (1 - e * 0.6)))


IRONG = [(20, 24, 24), (34, 42, 40), (54, 64, 60), (82, 94, 88), (124, 138, 130)]   # cast iron, a hint of green


def candeeiro(f):
    """964: a Lisbon-style cast iron lamp post (16x32): stepped fluted foot, slim column with a ring,
    a collar with two scrolls, and a lantern wider at the top (3 glass faces seen) under a little dome.
    f = 0..2: the flame and the glass flicker. Returns (bottom tile, top tile)."""
    img = Image.new('RGBA', (16, 32), (0, 0, 0, 0)); o = img.load()
    def put(x, y, c, a=255):
        if 0 <= x < 16 and 0 <= y < 32: o[x, y] = tuple(c[:3]) + (a,)
    def row(y, x0, x1, light=7, dark=10):
        for x in range(x0, x1 + 1): put(x, y, IRONG[3] if x < light else IRONG[2] if x < dark else IRONG[1])
    # finial and dome
    put(7, 0, IRONG[3]); put(8, 0, IRONG[2])
    row(1, 7, 8)
    row(2, 6, 9); row(3, 5, 10)
    row(4, 3, 12, 6, 11)                                                  # crown rim, wide
    put(3, 3, IRONG[3]); put(12, 3, IRONG[1])                             # little crown points
    # the lantern: inverted trapezoid, 3 faces of glass
    gl = [(255, 216, 128), (255, 236, 176), (240, 176, 84)]
    if f == 1: gl = [(255, 226, 146), (255, 244, 196), (246, 186, 96)]
    if f == 2: gl = [(250, 204, 116), (255, 230, 166), (232, 166, 76)]
    glass = []
    for k, y in enumerate(range(5, 12)):                                  # wider at the top, like the Lisbon lanterns
        x0, x1 = 3 + (k * 2) // 6, 12 - (k * 2) // 6
        for x in range(x0, x1 + 1):
            if x == x0: c = IRONG[3]
            elif x == x1: c = IRONG[1]
            else:
                t = (x - x0) / (x1 - x0)
                c = gl[0] if t < 0.3 else gl[1] if t < 0.72 else gl[2]   # left face, front face, right face (shade)
                glass.append((x, y))
            put(x, y, c)
    fx = (7, 8, 7)[f]
    put(fx, 9, (255, 252, 236)); put(fx + (f == 2), 8, (255, 252, 236)); put(fx, 10, (255, 236, 170))   # the flame
    row(12, 5, 10)                                                        # lantern foot
    row(13, 7, 8)
    # collar with two scrolls (14-16)
    row(14, 6, 9, 7, 9)
    put(4, 14, IRONG[3]); put(4, 15, IRONG[2]); put(5, 15, IRONG[3])    # left scroll
    put(11, 14, IRONG[1]); put(11, 15, IRONG[1]); put(10, 15, IRONG[2]) # right scroll
    # the column (3px) with a ring
    for y in range(14, 25):
        put(7, y, IRONG[3]); put(8, y, IRONG[2]); put(9, y, IRONG[1])
    row(19, 6, 10); put(6, 19, IRONG[4])
    # the foot: stepped and fluted
    row(25, 6, 10); row(26, 6, 10)
    for y in (27, 28): row(y, 5, 11, 7, 10); put(7, y, IRONG[1]); put(9, y, IRONG[1])   # flutes
    row(29, 4, 12, 7, 10); put(4, 29, IRONG[4])
    row(30, 4, 12, 7, 11); row(31, 5, 11, 7, 10)
    # outline (16x32)
    out = img.copy(); oo = out.load()
    for y in range(32):
        for x in range(16):
            if o[x, y][3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 32 and o[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                oo[x, y] = EDGE + (255,)
    # warm halo around the glass, contact shadow on the floor
    for y in range(2, 15):                                               # a round warm halo around the glass
        for x in range(16):
            if oo[x, y][3]: continue
            d = min(((x - gx) ** 2 + (y - gy) ** 2) ** 0.5 for (gx, gy) in glass)
            if d <= 3.2: oo[x, y] = gl[0] + (int(95 * (1 - d / 3.4)),)
    for y in range(29, 32):
        for x in range(16):
            u = (x + 0.5 - 10.0) / 6.0; v = (y + 0.5 - 31.0) / 1.8
            if u * u + v * v <= 1 and not oo[x, y][3]: oo[x, y] = (8, 6, 10, 75)
    return out.crop((0, 16, 16, 32)), out.crop((0, 0, 16, 16))


# ------------------------------------------------------------------ crystals

def shard(o, bx, by, h, w, tilt, pal):
    """a 6-sided crystal: left face dark, right face light, a bright ridge, a pale tip"""
    tip = max(2, w)
    for k in range(h):
        y = by - k
        c0 = bx + tilt * k
        half = w / 2 if k < h - tip else w / 2 * (h - k) / tip
        for x in range(round(c0 - half), round(c0 + half) + 1):
            if abs(x - c0) > half + 0.3: continue
            if k >= h - 2: c = pal[4] if abs(x - c0) < 1 else pal[3]
            elif abs(x - c0) < 0.6: c = pal[3]
            elif x < c0: c = pal[1] if x > c0 - half + 0.8 else pal[0]
            else: c = pal[2]
            px(o, x, y, c)


def wall_crystals(look, b=2):
    """964: cave crystals growing out of a crack in the wall face (small, pointing up and out)"""
    k = (0.5, 0.72, 0.92, 1.12)[b]
    pal = [tuple(min(255, int(c * k)) for c in col) for col in CYAN]
    img = P.blank(); o = img.load()
    for x in range(3, 13): px(o, x, 12 + (x % 3 == 0), (40, 34, 30), 200)   # the crack
    if look == 0: shard(o, 7, 12, 7, 2, 0.1, pal); shard(o, 5, 12, 4, 1, -0.5, pal); shard(o, 10, 12, 5, 1, 0.5, pal)
    elif look == 1: shard(o, 5, 12, 5, 2, -0.3, pal); shard(o, 9, 12, 6, 2, 0.3, pal)
    else: shard(o, 8, 12, 8, 2, -0.1, pal); shard(o, 11, 12, 3, 1, 0.6, pal); shard(o, 4, 12, 3, 1, -0.6, pal)
    return glow(outline(img), pal[3], (25, 40, 60, 90)[b])


def crystals(pal, look, ground=None, b=2):
    """b: 0 dark .. 3 bright (the glow comes and goes)"""
    k = (0.5, 0.72, 0.92, 1.12)[b]
    pal = [tuple(min(255, int(c * k)) for c in col) for col in pal]
    img = P.blank(); o = img.load()
    if ground:                                                           # a little rubble at the foot
        for (x, y) in ((4, 14), (5, 15), (10, 15), (11, 14), (8, 15)): px(o, x, y, ground[1]); px(o, x + 1, y, ground[0])
    if look == 0:
        shard(o, 8, 14, 10, 3, 0.15, pal); shard(o, 5, 14, 6, 2, -0.35, pal); shard(o, 11, 14, 7, 2, 0.35, pal)
    elif look == 1:
        shard(o, 6, 14, 8, 3, -0.2, pal); shard(o, 10, 14, 5, 2, 0.4, pal)
    else:
        shard(o, 9, 14, 11, 3, -0.1, pal); shard(o, 5, 14, 4, 2, -0.5, pal); shard(o, 12, 14, 4, 1, 0.5, pal)
    img = glow(outline(img), pal[3], (25, 40, 60, 90)[b]); o = img.load()
    shadow_ellipse(o, 8.5, 15.0, 6.0, 1.3, 60)
    return img


# ------------------------------------------------------------------ caves: glowing fungi on the wall (tiny, like particles)

def wall_fungi(look, f=0):
    """little glowing caps growing out of cracks in the wall face: 1-3px caps, dim stems, spores in the air"""
    img = P.blank(); o = img.load()
    groups = (((3, 6), (4, 7), (6, 6), (5, 9), (11, 10), (12, 11), (10, 12)),
              ((8, 4), (9, 5), (7, 6), (3, 11), (4, 12), (12, 8)),
              ((2, 4), (13, 5), (6, 10), (7, 11), (9, 10), (10, 13), (4, 13)))[look]
    for k, (x, y) in enumerate(groups):
        big = (k + look) % 3 == 0
        px(o, x, y + 1, FUNGUS[0], 230)                                  # stem / shade under the cap
        lv = (k * 3 + f) % 4                                             # each cap pulses on its own
        top = (FUNGUS[1], FUNGUS[2], FUNGUS[3], FUNGUS[2])[lv]
        px(o, x, y, top if big else (FUNGUS[1], FUNGUS[2], FUNGUS[2], FUNGUS[1])[lv])
        if big: px(o, x + 1, y, (FUNGUS[1], FUNGUS[1], FUNGUS[2], FUNGUS[1])[lv]); px(o, x - 1, y, FUNGUS[1], 220)
    img = glow(img, FUNGUS[2], 45); o = img.load()
    for (x, y) in (((5, 3), (12, 6), (9, 8)), ((10, 2), (5, 8), (13, 12)), ((8, 6), (3, 8), (12, 2)))[look]:
        px(o, x, y - f, FUNGUS[3], 150)                                  # drifting spores
    return img


# ------------------------------------------------------------------ dwarves: a geyser of light (16x32, walkable)

GEYSER = 6   # frames: 0 idle glow, 1 spurt, 2 bolt half way, 3 full bolt + spray, 4 fading, 5 last sparks


def beam(f):
    """a thin violet bolt of light shooting up from a glowing spot on the floor, like a geyser / lightning
    going upwards. Nothing physical: it takes no room and you can stand in it."""
    import random
    img = Image.new('RGBA', (16, 32), (0, 0, 0, 0)); o = img.load()
    def put(x, y, c, a):
        if 0 <= x < 16 and 0 <= y < 32 and a > o[x, y][3]: o[x, y] = tuple(c) + (a,)
    bot = 28
    # the spot on the floor: an oval that brightens as it fires
    lit = (0.55, 0.9, 1.0, 1.0, 0.75, 0.6)[f]
    for y in range(bot - 2, bot + 3):
        for x in range(16):
            u = (x + 0.5 - 7.5) / 4.5; v = (y + 0.5 - bot) / 1.7
            e = u * u + v * v
            if e <= 1: put(x, y, VIOLET[4] if e < 0.2 else VIOLET[3] if e < 0.55 else VIOLET[2], int(255 * lit * (1.05 - e * 0.7)))
    reach = (0, 10, 18, 27, 27, 0)[f]                                   # how high the bolt got
    rnd = random.Random(7 + f)
    x = 7
    pts = []
    for k in range(reach):
        y = bot - 1 - k
        if k % 3 == 2: x = max(5, min(10, x + rnd.choice((-1, 0, 1))))  # zig-zag like lightning
        pts.append((x, y))
    fade = 0.55 if f == 4 else 1.0
    for (x, y) in pts:
        put(x, y, VIOLET[4], int(255 * fade))                            # 1px white-violet core
        put(x - 1, y, VIOLET[3], int(150 * fade)); put(x + 1, y, VIOLET[3], int(150 * fade))   # thin halo
        put(x - 2, y, VIOLET[2], int(60 * fade)); put(x + 2, y, VIOLET[2], int(60 * fade))
    if f in (2, 3):                                                      # a little branch
        bx, by = pts[len(pts) // 2]
        for d in range(1, 4): put(bx + d, by - d, VIOLET[3], 170)
    if f == 3:                                                           # spray at the top, like water of a geyser
        tx, ty = pts[-1]
        for (dx, dy) in ((-2, 1), (-3, 3), (2, 1), (3, 3), (0, -1), (-1, 0), (1, 0)):
            put(tx + dx, ty + dy, VIOLET[4], 210)
    if f in (4, 5):                                                      # sparks drifting up
        for (sx, sy) in (((6, 9), (9, 5), (8, 14), (5, 20)), ((7, 4), (10, 11), (6, 16)))[f - 4]:
            put(sx, sy, VIOLET[4], 200 if f == 4 else 130)
    return img.crop((0, 16, 16, 32)), img.crop((0, 0, 16, 16))


# ------------------------------------------------------------------ depths: lava rock

def lava_rock(look, f):
    img = P.blank(); o = img.load()
    cx, cy, rx, ry = (7.5, 10.5, 6.2, 4.6) if look == 0 else (8.0, 11.0, 5.2, 4.0)
    for y in range(16):
        for x in range(16):
            u = (x + 0.5 - cx) / rx; v = (y + 0.5 - cy) / ry
            e = u * u + v * v + 0.12 * math.sin(x * 1.7 + y * 2.3 + look)
            if e > 1: continue
            c = BASALT[3] if (u < -0.2 and v < -0.2) else BASALT[2] if v < 0.2 else BASALT[1]
            if e > 0.8 and v > 0: c = BASALT[0]
            px(o, x, y, c)
    cracks = (((4, 9), (5, 10), (6, 10), (7, 11), (8, 11), (9, 10), (10, 10), (11, 11), (7, 12), (6, 13)),
              ((5, 10), (6, 11), (7, 11), (8, 12), (9, 12), (10, 11), (8, 13), (9, 9)))[look]
    for i, (x, y) in enumerate(cracks):
        lvl = (i + f) % 3
        px(o, x, y, LAVA[1 + lvl] if lvl < 2 else LAVA[1 + (f % 3)])
    img = outline(img); o = img.load()
    shadow_ellipse(o, 8.5, 14.6, 6.5, 1.5, 70)
    return img


def build():
    """(name, picture) in sheet order (frame numbers in the comments)"""
    out = []
    for f in range(3):                                                                             # 160-165 lamp post low/up x3
        lo, up = candeeiro(f); out += [('post_low%d' % f, lo), ('post_up%d' % f, up)]
    out += [('wfungi%d_%d' % (k, f), wall_fungi(k, f)) for k in range(3) for f in range(4)]       # 166-177
    out += [('wcrystal%d_%d' % (k, b), wall_crystals(k, b)) for k in range(3) for b in range(4)]   # 178-189
    for f in range(GEYSER):                                                                        # 190-201 geyser low/up x6
        lo, up = beam(f); out += [('beam_low%d' % f, lo), ('beam_up%d' % f, up)]
    out += [('lava%d_%d' % (k, f), lava_rock(k, f)) for k in range(2) for f in range(3)]          # 202-207
    out += [('fcrystal%d_%d' % (k, b), crystals(FIRE, k, BASALT, b)) for k in range(2) for b in range(4)]   # 208-215
    return out


if __name__ == '__main__':
    frames = build()
    if '--apply' in sys.argv:
        sheet = Image.open(SHEET).convert('RGBA')
        if sheet.height < 224:
            big = Image.new('RGBA', (sheet.width, 224)); big.paste(sheet, (0, 0)); sheet = big
        for k, (_, img) in enumerate(frames):
            f = FIRST + k
            x, y = (f % 16) * 16, (f // 16) * 16
            sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
            sheet.alpha_composite(img, (x, y))
        sheet.save(SHEET)
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if args:
        d = dict(frames)
        sheet = Image.open(SHEET).convert('RGBA')
        def tilef(i): return sheet.crop(((i % 16) * 16, (i // 16) * 16, (i % 16) * 16 + 16, (i // 16) * 16 + 16))
        # real game tiles as backgrounds
        tiles = Image.open('core/src/main/assets/environment/tiles_caves.png').convert('RGBA')
        def env(name, idx):
            t = Image.open('core/src/main/assets/environment/' + name).convert('RGBA')
            return t.crop(((idx % 16) * 16, (idx // 16) * 16, (idx % 16) * 16 + 16, (idx // 16) * 16 + 16))
        Z = 7
        rows = [('tiles_prison.png', [('post_low', 'post_up0'), ('post_low', 'post_up1')], False),
                ('tiles_caves.png', [('wfungi0', None), ('wfungi1', None), ('wfungi2', None)], True),
                ('tiles_caves.png', [('ccrystal0', None), ('ccrystal1', None), ('ccrystal2', None)], False),
                ('tiles_city.png', [('beam_low0', 'beam_up0'), ('beam_low1', 'beam_up1'), ('beam_low2', 'beam_up2')], False),
                ('tiles_halls.png', [(n, None) for n in ('lava0_0', 'lava0_1', 'lava0_2', 'lava1_0', 'fcrystal0', 'fcrystal1')], False)]
        pv = Image.new('RGBA', (6 * 20 + 4, len(rows) * 36 + 4), (20, 18, 20, 255))
        for r, (ts, items, onwall) in enumerate(rows):
            floor = env(ts, 0); wallt = env(ts, 4 * 16 if False else 48)
            for i, (low, up) in enumerate(items):
                x, y = 4 + i * 20, 4 + r * 36
                pv.alpha_composite(wallt if onwall else floor, (x, y + 16))
                pv.alpha_composite(floor if not onwall else wallt, (x, y)) if up else None
                if onwall: pv.alpha_composite(wallt, (x, y))
                pv.alpha_composite(d[low], (x, y + 16))
                if up: pv.alpha_composite(d[up], (x, y))
        pv.resize((pv.width * Z, pv.height * Z), Image.NEAREST).save(args[0])
