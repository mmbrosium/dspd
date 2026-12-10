#!/usr/bin/env python3
"""seshpd 969e - points of interest for the lower regions (preview / showdown sheet first, the sheet later).
Our own pixel art, 16x16 (a few are 16x32: bottom tile + top tile).
  cavernas : carrinho de minério tombado, poça de água limpa, esqueleto de minerador, casulo de aranha
  mina     : escora de madeira (parede), caixa de dinamite, lanterna de carbureto (parede), vagonete nos trilhos
  cidade   : bigorna anã, barril de cerveja anã, braseiro de pedra, estátua quebrada de rei anão (16x32)
  profundez: altar de ossos, pilar de runas (16x32), gaiola pendurada (16x32), fenda de enxofre
Run from the repo root: python3 tools/poi969.py preview.png"""
import sys, math
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, 'tools')
from storage_props import blank, put, outline, shadow, WOOD, DWOOD, IRON, RUST, MOSS

STONE = [(52, 50, 56), (78, 76, 82), (108, 106, 112), (140, 138, 142), (174, 172, 174)]
DSTONE = [(62, 66, 78), (90, 96, 108), (122, 128, 138), (156, 162, 170), (196, 200, 206)]   # dwarf stone
BONE = [(110, 98, 80), (160, 148, 124), (204, 194, 170), (236, 230, 212)]
WATER = [(20, 52, 70), (34, 90, 116), (66, 146, 170), (150, 214, 228), (226, 250, 255)]
ORE = [(120, 90, 30), (196, 154, 50), (246, 214, 110)]
WEB = [(150, 150, 156), (200, 200, 206), (236, 236, 240)]
RED = [(90, 20, 18), (150, 36, 28), (210, 66, 40), (250, 130, 80)]
FIRE = [(86, 22, 12), (162, 48, 20), (226, 108, 40), (255, 186, 90), (255, 240, 192)]
COPPER = [(84, 46, 24), (132, 76, 38), (182, 116, 62), (222, 164, 104)]
RUNE = [(90, 10, 20), (180, 30, 40), (250, 80, 70), (255, 190, 170)]
SULF = [(110, 100, 20), (186, 170, 40), (236, 222, 90), (255, 250, 190)]
PLATE_M = [(150, 146, 136), (206, 202, 190)]
BASALT = [(26, 22, 26), (40, 34, 38), (58, 50, 52), (80, 70, 70)]


def P(img):
    return img, img.load()


def rect(o, img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): put(o, img, x, y, c)


def glow(img, col, a=60, r=2):
    out = Image.new('RGBA', img.size, (0, 0, 0, 0)); o = out.load(); s = img.load()
    W, H = img.size
    for y in range(H):
        for x in range(W):
            if s[x, y][3]: continue
            d = min((abs(dx) + abs(dy) for dy in range(-r, r + 1) for dx in range(-r, r + 1)
                     if 0 <= x + dx < W and 0 <= y + dy < H and s[x + dx, y + dy][3] == 255 and s[x + dx, y + dy][:3] in GLOWSET), default=99)
            if d <= r: o[x, y] = tuple(col) + (int(a * (1 - (d - 1) / r)),)
    out.alpha_composite(img)
    return out


GLOWSET = set()


# ================================================================== cavernas
def cart_tipped():
    img, o = P(blank())
    # a mine cart knocked on its side: the open mouth faces us, wheels up in the air, ore spilled in front
    body = [(3, 4, 12, 4), (2, 5, 13, 5), (2, 6, 13, 11), (3, 12, 12, 12)]
    for x0, y0, x1, y1 in body: rect(o, img, x0, y0, x1, y1, IRON[1])
    rect(o, img, 2, 5, 13, 5, IRON[3]); rect(o, img, 2, 6, 2, 11, IRON[2]); rect(o, img, 13, 6, 13, 11, IRON[0])
    rect(o, img, 4, 7, 11, 11, (22, 20, 24))          # the dark inside
    rect(o, img, 4, 7, 11, 7, (40, 36, 40))
    for x in (2, 13): put(o, img, x, 8, RUST[2]); put(o, img, x, 9, RUST[1])   # rust streaks
    for x in range(3, 13, 3): put(o, img, x, 12, RUST[1])
    # two wheels stuck up on the left side
    for cy in (3, 8):
        rect(o, img, 0, cy, 1, cy + 2, IRON[0]); put(o, img, 0, cy + 1, IRON[2])
    # ore spilling out of the mouth onto the floor
    for x, y, c in ((5, 11, ORE[1]), (7, 10, STONE[3]), (8, 11, ORE[2]), (10, 11, STONE[2]), (6, 13, STONE[2]), (8, 13, ORE[1]),
                    (9, 14, STONE[3]), (11, 13, ORE[2]), (12, 14, STONE[1]), (7, 14, ORE[0]), (13, 13, STONE[2])):
        put(o, img, x, y, c)
    return shadow(outline(img))

def pool():
    img, o = P(blank())
    # a clear puddle on the floor (FLOOR kind, no outline): drinkable
    for y in range(4, 14):
        for x in range(1, 15):
            e = ((x + .5 - 8) / 6.6) ** 2 + ((y + .5 - 9) / 4.6) ** 2
            if e > 1: continue
            c = WATER[1] if e > .62 else WATER[2]
            if e > .86: c = STONE[1]   # wet rim
            put(o, img, x, y, c)
    for x, y in ((5, 7), (6, 7), (9, 9), (10, 9), (11, 9), (7, 11)): put(o, img, x, y, WATER[3])
    put(o, img, 6, 6, WATER[4]); put(o, img, 10, 8, WATER[4])
    # a drip ring
    for x, y in ((8, 10), (9, 10), (7, 10), (8, 11)): put(o, img, x, y, WATER[3])
    return img


def miner_skeleton():
    img, o = P(blank())
    # lying skeleton with a helmet and a pickaxe beside it
    rect(o, img, 2, 9, 4, 11, BONE[2])            # skull
    put(o, img, 2, 10, BONE[0]); put(o, img, 3, 11, (40, 30, 30))
    rect(o, img, 1, 8, 5, 8, COPPER[2]); rect(o, img, 2, 7, 4, 7, COPPER[3])   # helmet
    put(o, img, 3, 7, (255, 240, 170))            # helmet lamp
    for x in range(5, 12): put(o, img, x, 10, BONE[1] if x % 2 else BONE[2])   # spine
    for x in (6, 8, 10):
        put(o, img, x, 9, BONE[2]); put(o, img, x, 11, BONE[2])               # ribs
    put(o, img, 12, 9, BONE[2]); put(o, img, 13, 8, BONE[1]); put(o, img, 12, 11, BONE[2]); put(o, img, 13, 12, BONE[1])   # legs
    # pickaxe: handle diagonal, iron head
    for i in range(6): put(o, img, 6 + i, 6 - i // 2 + 0, WOOD[3] if i % 2 else WOOD[2])
    for x, y in ((10, 2), (11, 3), (12, 3), (13, 4), (9, 3)): put(o, img, x, y, IRON[3])
    put(o, img, 11, 2, IRON[2])
    return shadow(outline(img), 60)


def cocoon():
    img, o = P(blank())
    # a silk cocoon hanging from strands, something inside
    for y in range(0, 4): put(o, img, 8, y, WEB[1])
    put(o, img, 6, 1, WEB[0]); put(o, img, 10, 1, WEB[0]); put(o, img, 7, 2, WEB[0]); put(o, img, 9, 2, WEB[0])
    for y in range(4, 15):
        hw = [1, 2, 3, 3, 4, 4, 4, 3, 3, 2, 1][y - 4]
        for x in range(8 - hw, 8 + hw):
            c = WEB[2] if x < 8 - hw + 2 else WEB[1]
            if (x + y) % 4 == 0: c = WEB[0]   # wrapping lines
            put(o, img, x, y, c)
    put(o, img, 8, 9, (110, 70, 70)); put(o, img, 7, 10, (90, 56, 56))   # a hint of what's inside
    return outline(img)


# ================================================================== mina
def wall_brace():
    img, o = P(blank())
    # timber props against the wall: two posts and a cap beam (WALL kind)
    rect(o, img, 1, 2, 14, 4, WOOD[3]); rect(o, img, 1, 4, 14, 4, WOOD[1])
    for x in (2, 12):
        rect(o, img, x, 4, x + 2, 15, WOOD[2]); rect(o, img, x, 4, x, 15, WOOD[3]); rect(o, img, x + 2, 4, x + 2, 15, WOOD[1])
    for x in (4, 11): put(o, img, x, 3, IRON[3])   # nails
    # a small sign scratch
    put(o, img, 7, 3, WOOD[1]); put(o, img, 8, 3, WOOD[1])
    return outline(img)


def dynamite_crate():
    img, o = P(blank())
    rect(o, img, 2, 7, 13, 14, WOOD[2])
    rect(o, img, 2, 7, 13, 8, WOOD[4]); rect(o, img, 2, 14, 13, 14, WOOD[1])
    for x in (2, 13): rect(o, img, x, 7, x, 14, WOOD[1])
    rect(o, img, 3, 11, 12, 11, WOOD[1])
    # red warning plate with a white flame mark
    rect(o, img, 5, 9, 10, 13, RED[1]); rect(o, img, 6, 10, 9, 12, RED[2])
    put(o, img, 7, 10, (250, 240, 220)); put(o, img, 8, 11, (250, 240, 220)); put(o, img, 7, 12, (250, 240, 220)); put(o, img, 8, 12, (250, 240, 220))
    # three separate sticks standing in the crate, light tops, white fuses
    for x, top in ((4, 3), (7, 2), (10, 3)):
        rect(o, img, x, top, x + 1, 7, RED[2]); rect(o, img, x + 1, top, x + 1, 7, RED[1]); put(o, img, x, top, RED[3])
        put(o, img, x + 1, top - 1, (230, 226, 210)); put(o, img, x + 2, top - 2, (230, 226, 210))
    return shadow(outline(img))

def carbide_lamp():
    img, o = P(blank())
    # a carbide lamp hanging on a hook (WALL kind, yellow-white light)
    put(o, img, 8, 1, IRON[3]); put(o, img, 8, 2, IRON[2]); put(o, img, 7, 3, IRON[2]); put(o, img, 9, 3, IRON[2])
    rect(o, img, 6, 4, 10, 11, COPPER[2]); rect(o, img, 6, 4, 6, 11, COPPER[3]); rect(o, img, 10, 4, 10, 11, COPPER[1])
    rect(o, img, 6, 7, 10, 7, COPPER[0])
    # reflector + flame on the front
    rect(o, img, 4, 5, 5, 8, IRON[3]); put(o, img, 5, 6, (255, 244, 190)); put(o, img, 5, 7, (255, 210, 120))
    put(o, img, 4, 6, (255, 255, 230))
    rect(o, img, 7, 12, 9, 12, COPPER[1])
    GLOWSET.update({(255, 244, 190), (255, 255, 230), (255, 210, 120)})
    return glow(outline(img), (255, 220, 140), 70)


def rail_cart():
    img, o = P(blank())
    # rails under it
    for x in range(0, 16):
        put(o, img, x, 13, IRON[3]); put(o, img, x, 15, IRON[2])
        if x % 4 == 1: rect(o, img, x, 12, x + 1, 15, DWOOD[2])
    # the cart, full of ore
    for y in range(4, 12):
        inset = (y - 4) // 4
        for x in range(2 + inset, 14 - inset):
            c = IRON[2] if y < 6 else IRON[1]
            if y == 4: c = IRON[3]
            if y == 8: c = RUST[2] if x % 2 else RUST[1]
            put(o, img, x, y, c)
    for x, c in ((3, ORE[1]), (5, STONE[3]), (6, ORE[2]), (8, STONE[2]), (9, ORE[1]), (11, STONE[3]), (12, ORE[0])):
        put(o, img, x, 3, c)
    for x, c in ((5, ORE[0]), (7, STONE[3]), (10, ORE[2])): put(o, img, x, 2, c)
    for cx in (4, 10):
        rect(o, img, cx, 11, cx + 1, 12, IRON[0]); put(o, img, cx, 11, IRON[3])
    return outline(img)


# ================================================================== cidade anã
def anvil():
    img, o = P(blank())
    # block of stone base
    rect(o, img, 5, 10, 10, 14, DSTONE[1]); rect(o, img, 5, 10, 10, 10, DSTONE[3]); rect(o, img, 10, 10, 10, 14, DSTONE[0])
    # anvil: horn left, face on top
    rect(o, img, 4, 5, 12, 6, IRON[3]); rect(o, img, 2, 5, 3, 5, IRON[3]); put(o, img, 1, 5, IRON[2])
    rect(o, img, 3, 6, 12, 7, IRON[2]); rect(o, img, 6, 8, 10, 9, IRON[1])
    rect(o, img, 4, 4, 12, 4, (200, 200, 210))   # polished face
    # hammer resting on it
    rect(o, img, 9, 2, 12, 3, IRON[2]); put(o, img, 9, 2, IRON[3])
    for x in range(12, 15): put(o, img, x, 3 if x < 14 else 2, WOOD[3])
    return shadow(outline(img))


def ale_barrel():
    img, o = P(blank())
    # an upright dwarven keg: dark oak, three iron hoops, a brass tap and a foaming mug on the lid
    for y in range(5, 15):
        bulge = 1 if 7 <= y <= 12 else 0
        for x in range(3 - bulge, 13 + bulge):
            e = abs(x + .5 - 8) / (5 + bulge)
            c = DWOOD[5] if e < .25 else DWOOD[4] if e < .5 else DWOOD[3] if e < .8 else DWOOD[1]
            if (x - 3) % 3 == 0 and .3 < e < .9: c = DWOOD[2]   # staves
            put(o, img, x, y, c)
    for y in (6, 10, 13):
        for x in range(2, 14):
            if img.getpixel((x, y))[3]: put(o, img, x, y, IRON[3] if x < 7 else IRON[2])
    rect(o, img, 4, 4, 11, 5, DWOOD[3]); rect(o, img, 4, 4, 11, 4, DWOOD[5])   # lid
    # brass tap in front
    rect(o, img, 7, 11, 9, 11, ORE[2]); put(o, img, 8, 12, ORE[1]); put(o, img, 7, 10, ORE[1])
    # mug on the lid with foam
    rect(o, img, 9, 1, 11, 3, PLATE_M[1]); rect(o, img, 9, 1, 11, 1, (250, 248, 236)); put(o, img, 12, 2, PLATE_M[0])
    put(o, img, 10, 0, (250, 248, 236))
    put(o, img, 8, 15, (210, 170, 80), 180)
    return shadow(outline(img))

def brazier():
    img, o = P(blank())
    # carved stone bowl on a short pillar, fire inside
    rect(o, img, 6, 10, 9, 14, DSTONE[1]); rect(o, img, 6, 10, 6, 14, DSTONE[3]); rect(o, img, 9, 10, 9, 14, DSTONE[0])
    rect(o, img, 4, 14, 11, 14, DSTONE[2])
    for x in range(2, 14):
        put(o, img, x, 7, DSTONE[3]); put(o, img, x, 8, DSTONE[2])
        if 3 <= x <= 12: put(o, img, x, 9, DSTONE[1])
    rect(o, img, 3, 6, 12, 6, (30, 20, 20))   # coals
    for x in (4, 7, 10): put(o, img, x, 6, FIRE[2])
    # flames
    fl = [(5, 5, 2), (6, 4, 3), (7, 2, 4), (8, 3, 4), (9, 4, 3), (10, 5, 2), (7, 4, 3), (8, 1, 3), (6, 5, 2), (9, 5, 2), (8, 5, 1), (7, 5, 1)]
    for x, y, k in fl: put(o, img, x, y, FIRE[k])
    put(o, img, 7, 3, FIRE[4]); put(o, img, 8, 4, FIRE[4])
    GLOWSET.update({FIRE[3], FIRE[4]})
    return glow(outline(img), (255, 160, 70), 60)


def king_statue():
    img = Image.new('RGBA', (16, 32), (0, 0, 0, 0)); o = img.load()
    # plinth with a plaque
    rect(o, img, 1, 26, 14, 31, DSTONE[1]); rect(o, img, 1, 26, 14, 26, DSTONE[3]); rect(o, img, 14, 26, 14, 31, DSTONE[0])
    rect(o, img, 4, 28, 11, 30, (150, 120, 50)); rect(o, img, 5, 29, 10, 29, (110, 86, 34))
    # boots + robe
    rect(o, img, 4, 23, 11, 25, DSTONE[1]); rect(o, img, 3, 25, 6, 25, DSTONE[2]); rect(o, img, 9, 25, 12, 25, DSTONE[2])
    # broad torso and shoulders
    rect(o, img, 3, 12, 12, 22, DSTONE[2]); rect(o, img, 2, 12, 13, 13, DSTONE[3])
    rect(o, img, 3, 14, 3, 22, DSTONE[3]); rect(o, img, 12, 14, 12, 22, DSTONE[1])
    # big braided beard falling over the chest (light stone, tapering)
    for y in range(12, 22):
        hw = 3 if y < 16 else 2 if y < 19 else 1
        for x in range(8 - hw, 8 + hw): put(o, img, x, y, DSTONE[3] if x in (8 - hw, 8 + hw - 1) or (x == 7 and y % 3 == 0) else DSTONE[4])
    put(o, img, 7, 22, DSTONE[3]); put(o, img, 8, 22, DSTONE[3])
    # belt with gold buckle (beard goes over it)
    for x in range(3, 13):
        if not (6 <= x <= 9): put(o, img, x, 19, DSTONE[0])
    put(o, img, 4, 19, ORE[1]); put(o, img, 11, 19, ORE[1])
    # the head is broken off: jagged neck
    for x, y in ((5, 11), (6, 10), (7, 11), (8, 9), (9, 10), (10, 11)): put(o, img, x, y, DSTONE[2])
    put(o, img, 8, 10, DSTONE[0]); put(o, img, 7, 12, DSTONE[1])
    # crack down the body, moss at the feet
    for x, y in ((10, 14), (10, 15), (11, 16), (10, 17)): put(o, img, x, y, DSTONE[0])
    put(o, img, 3, 24, MOSS[2]); put(o, img, 4, 25, MOSS[1]); put(o, img, 12, 24, MOSS[2]); put(o, img, 13, 25, MOSS[3])
    # the fallen crowned head on the plinth
    rect(o, img, 11, 22, 14, 25, DSTONE[3]); put(o, img, 14, 25, DSTONE[1]); put(o, img, 12, 24, DSTONE[0])
    for x in (11, 13): put(o, img, x, 21, ORE[1])
    put(o, img, 12, 21, ORE[2])
    return shadow(outline(img))

def bone_altar():
    img, o = P(blank())
    # a low slab of black stone with bones and a candle, an offering bowl
    rect(o, img, 2, 8, 13, 14, BASALT[2]); rect(o, img, 2, 8, 13, 8, BASALT[3]); rect(o, img, 2, 14, 13, 14, BASALT[0])
    for x in range(3, 13, 3): rect(o, img, x, 10, x, 13, BASALT[1])   # carved grooves
    # skull in the middle
    rect(o, img, 6, 4, 9, 7, BONE[2]); put(o, img, 6, 7, BONE[1]); put(o, img, 9, 7, BONE[1])
    put(o, img, 7, 5, (30, 10, 10)); put(o, img, 8, 5, (30, 10, 10)); put(o, img, 7, 7, BONE[0])
    # crossed bones
    for i in range(5): put(o, img, 2 + i, 7 - i // 2, BONE[3]); put(o, img, 13 - i, 7 - i // 2, BONE[3])
    # red candles
    for x in (3, 12):
        rect(o, img, x, 4, x, 6, RED[2]); put(o, img, x, 3, FIRE[3]); put(o, img, x, 2, FIRE[4])
    # blood bowl
    rect(o, img, 6, 8, 9, 8, RED[1])
    GLOWSET.update({FIRE[3], FIRE[4]})
    return glow(shadow(outline(img)), (255, 120, 60), 50)


def rune_pillar():
    img = Image.new('RGBA', (16, 32), (0, 0, 0, 0)); o = img.load()
    rect(o, img, 3, 28, 12, 31, BASALT[2]); rect(o, img, 3, 28, 12, 28, BASALT[3])
    rect(o, img, 3, 2, 12, 4, BASALT[2]); rect(o, img, 3, 2, 12, 2, BASALT[3])
    rect(o, img, 4, 5, 11, 27, BASALT[1]); rect(o, img, 4, 5, 5, 27, BASALT[2]); rect(o, img, 11, 5, 11, 27, BASALT[0])
    # glowing runes stacked
    runes = [[(7, 7), (8, 7), (6, 8), (9, 8), (7, 9), (8, 9)],                    # ring
             [(7, 12), (8, 12), (6, 13), (9, 13), (7, 14), (8, 14), (7, 13)],      # eye
             [(6, 17), (9, 17), (7, 18), (8, 18), (7, 19), (8, 19), (6, 20), (9, 20)],   # crossed
             [(7, 22), (8, 22), (6, 23), (9, 23), (7, 24), (8, 24), (7, 25), (8, 25)]]   # tear
    for r in runes:
        for x, y in r: put(o, img, x, y, RUNE[2])
        x, y = r[0]; put(o, img, x, y, RUNE[3])
    # crack
    for x, y in ((10, 9), (10, 10), (9, 11)): put(o, img, x, y, BASALT[0])
    GLOWSET.update({RUNE[2], RUNE[3]})
    return glow(shadow(outline(img)), (255, 60, 50), 70)


def hanging_cage():
    img = Image.new('RGBA', (16, 32), (0, 0, 0, 0)); o = img.load()
    # chain from the ceiling
    for y in range(0, 12): put(o, img, 8, y, IRON[3] if y % 2 else IRON[1])
    # cage: dome + bars
    for x in range(5, 11): put(o, img, x, 12, IRON[2])
    put(o, img, 4, 13, IRON[2]); put(o, img, 11, 13, IRON[2])
    for x in (3, 5, 7, 9, 12):
        for y in range(14, 25): put(o, img, x if x != 12 else 12, y, IRON[2] if x != 3 else IRON[3])
    for x in range(3, 13): put(o, img, x, 25, IRON[1]); put(o, img, x, 14, IRON[2])
    # the prisoner's bones inside, slumped
    rect(o, img, 6, 17, 8, 19, BONE[2]); put(o, img, 6, 18, (30, 20, 20)); put(o, img, 8, 18, (30, 20, 20))
    for y in range(20, 25): put(o, img, 7, y, BONE[1])
    put(o, img, 6, 21, BONE[2]); put(o, img, 8, 21, BONE[2]); put(o, img, 10, 22, BONE[2]); put(o, img, 11, 23, BONE[1])
    # a bone fallen on the floor below
    put(o, img, 6, 29, BONE[2]); put(o, img, 7, 29, BONE[3]); put(o, img, 8, 30, BONE[2])
    return outline(img)


def sulfur_vent():
    img, o = P(blank())
    # a jagged crack in the floor: glowing inside, crusted with yellow sulphur, a wisp of smoke (FLOOR kind)
    crack = {}
    pts = [(2, 12), (3, 12), (4, 11), (5, 11), (6, 10), (7, 10), (8, 9), (9, 9), (10, 8), (11, 7), (12, 7), (13, 6)]
    for x, y in pts:
        for dy in (0, 1): crack[(x, y + dy)] = 1
    for x, y in ((7, 11), (8, 10), (6, 11), (9, 10)): crack[(x, y)] = 1   # wider in the middle
    for (x, y) in crack:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                q = (x + dx, y + dy)
                if q not in crack: put(o, img, q[0], q[1], SULF[1] if (q[0] + q[1]) % 3 else SULF[2])
    for (x, y) in crack:
        mid = 6 <= x <= 9
        put(o, img, x, y, FIRE[3] if mid and (x + y) % 2 else FIRE[2] if mid else (40, 16, 8))
    for x, y in ((3, 14), (11, 10), (13, 8), (2, 10), (9, 12), (12, 5)): put(o, img, x, y, SULF[3])
    for x, y, a in ((8, 7, 150), (9, 5, 120), (8, 4, 100), (10, 3, 80), (9, 2, 60)): put(o, img, x, y, (214, 208, 160), a)
    return img

REGIONS = [
    ('Cavernas (11-15)', 'tiles_caves.png', [
        (cart_tipped, 'Carrinho tombado', 'vasculhar: minério, pederneira'),
        (pool, 'Poça de água limpa', 'beber: -sede (3 goles)'),
        (miner_skeleton, 'Minerador morto', 'vasculhar: tocha, corda, picareta'),
        (cocoon, 'Casulo de aranha', 'cortar: item ou aranha!')]),
    ('Mina (missão do ferreiro)', 'tiles_caves.png', [
        (wall_brace, 'Escora de madeira', 'parede; quebrar = desaba'),
        (dynamite_crate, 'Caixa de dinamite', 'vasculhar: bomba; fogo = BUM'),
        (carbide_lamp, 'Lanterna de carbureto', 'parede; luz amarela'),
        (rail_cart, 'Vagonete nos trilhos', 'vasculhar: minério / ouro')]),
    ('Cidade anã (16-20)', 'tiles_city.png', [
        (anvil, 'Bigorna anã', 'afiar a arma (1x)'),
        (ale_barrel, 'Barril de cerveja anã', 'beber: -sede, +mente, tonto'),
        (brazier, 'Braseiro de pedra', 'luz + calor, cozinhar'),
        (king_statue, 'Estátua do rei anão', 'ler a placa: +mente / lore')]),
    ('Profundezas (21-25)', 'tiles_halls.png', [
        (bone_altar, 'Altar de ossos', 'oferecer vida: bênção ou maldição'),
        (rune_pillar, 'Pilar de runas', 'luz vermelha; tocar = visão'),
        (hanging_cage, 'Gaiola pendurada', 'vasculhar: anel/chave rara'),
        (sulfur_vent, 'Fenda de enxofre', 'luz; gás venenoso às vezes')]),
]

WALLS = {wall_brace, carbide_lamp}


def preview(path):
    Z, cw, rh = 4, 310, 128 + 56
    W = 4 * cw + 20; H = 34 + len(REGIONS) * (rh + 26) + 6
    sheet = Image.new('RGB', (W, H), (18, 16, 20)); d = ImageDraw.Draw(sheet)
    try:
        f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 15)
        fs = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 12)
    except OSError:
        f = fs = ImageFont.load_default()
    d.text((10, 8), 'DSPD 969 - vitrine de pontos de interesse (arte nossa, 16x16 / 16x32)', fill=(240, 220, 160), font=f)
    y = 34
    for name, tiles, items in REGIONS:
        d.text((10, y), name, fill=(150, 220, 160), font=f)
        y += 24
        ts = Image.open('core/src/main/assets/environment/' + tiles).convert('RGBA')
        floor = ts.crop((0, 0, 16, 16)); wall = ts.crop((0, 16 * 12, 16, 16 * 13))
        for i, (fn, title, use) in enumerate(items):
            spr = fn()
            bg = Image.new('RGBA', (48, 32))
            for tx in range(3):
                for ty in range(2):
                    bg.paste(wall if (fn in WALLS and ty == 1 and tx == 1) or ty == 0 and fn in WALLS else floor, (tx * 16, ty * 16))
            bg.alpha_composite(spr, (16, 32 - spr.height))
            x = 10 + i * cw
            sheet.paste(bg.resize((48 * Z, 32 * Z), Image.NEAREST).convert('RGB'), (x, y))
            sheet.paste(bg.resize((96, 64), Image.NEAREST).convert('RGB'), (x + 48 * Z + 8, y + 64))
            d.text((x, y + 32 * Z + 6), title, fill=(240, 236, 220), font=f)
            d.text((x, y + 32 * Z + 26), use, fill=(180, 176, 168), font=fs)
        y += rh + 26
    sheet.save(path)


if __name__ == '__main__':
    preview(sys.argv[1] if len(sys.argv) > 1 else 'poi969.png')
