#!/usr/bin/env python3
"""seshpd 961 - new rows 40-43 of items.png (indices 624-687):
624-627 backpack lv1-4, 628-639 lv5 red (by subclass ordinal 1..12), 640-651 lv5 hero colours,
652 weapon bag, 653 armour bag, 654 trinket bag, 655+ junk (see JUNK below).
Run from the repo root:  python3 tools/backpacks.py [preview.png]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import props as P

PATH = 'core/src/main/assets/sprites/items.png'
NEW_H = 688

def hexr(*h): return [tuple(int(x[i:i + 2], 16) for i in (1, 3, 5)) for x in h]

sheet = Image.open(PATH).convert('RGBA')
if sheet.height < NEW_H:
    big = Image.new('RGBA', (sheet.width, NEW_H), (0, 0, 0, 0)); big.paste(sheet, (0, 0)); sheet = big

def tile(i): return sheet.crop((i % 16 * 16, i // 16 * 16, i % 16 * 16 + 16, i // 16 * 16 + 16))
BASE = tile(481)

def lum(c): return .3 * c[0] + .59 * c[1] + .11 * c[2]

def recolor(img, ramp, camo=None, seed=0):
    """luminance-rank recolour (black outline kept); camo = (colour_a, colour_b) blotches on the body"""
    src = sorted({lum(img.getpixel((x, y))) for y in range(16) for x in range(16)
                  if img.getpixel((x, y))[3] and img.getpixel((x, y))[:3] != (0, 0, 0)})
    out = img.copy(); o = out.load()
    for y in range(16):
        for x in range(16):
            p = img.getpixel((x, y))
            if not p[3] or p[:3] == (0, 0, 0): continue
            t = src.index(lum(p)) / max(1, len(src) - 1)
            c = ramp[min(len(ramp) - 1, int(t * len(ramp)))]
            if camo and 2 <= x <= 9 and 3 <= y <= 13 and t > 0.3:
                h = (x * 7 + y * 13 + (x // 2) * (y // 3) * 5 + seed) % 11
                if h in (0, 1, 2): c = camo[0]
                elif h in (5, 6): c = camo[1]
            o[x, y] = c + (255,)
    return out

def px(o, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16: o[x, y] = c + (255,)

def side_pocket(img, ramp):
    o = img.load()
    for y in range(8, 14):
        for x in range(11, 15):
            c = ramp[2] if x < 14 else ramp[1]
            if y == 8: c = ramp[3]
            px(o, x, y, c)
    for y in range(7, 15): px(o, 15, y, (0, 0, 0))
    for x in range(11, 16): px(o, x, 14, (0, 0, 0)); px(o, x, 7, (0, 0, 0))
    px(o, 12, 10, (20, 20, 20))   # button

def rope(img):
    o = img.load()
    R = hexr('#8a6a3a', '#c8a464', '#e8cc8c')
    for k, (x, y) in enumerate(((12, 8), (13, 7), (13, 6), (14, 5), (14, 4), (13, 3))):
        px(o, x, y, R[k % 3])

def stickers(img):
    o = img.load()
    Y = hexr('#a07810', '#e0b020', '#fff070')
    for (x, y, c) in ((4, 5, 2), (3, 6, 1), (4, 6, 2), (5, 6, 0)): px(o, x, y, Y[c])      # 4px pyramid
    G = hexr('#1e6a1a', '#3ca030', '#8ae070')
    for k, (x, y) in enumerate(((3, 12), (4, 12), (5, 11), (6, 11), (7, 10), (8, 10))):   # 6x2 rising in steps of 2
        px(o, x, y, G[min(2, k // 2)]); px(o, x, y - 1, G[min(2, k // 2 + 1) if k < 5 else 2])

RAMP_STD = [c for c in [(39, 32, 16), (61, 46, 24), (108, 92, 47), (144, 128, 93), (166, 153, 110)]]
OCHRE = hexr('#3a2a0e', '#6a4c18', '#9c7428', '#c49a44', '#e0c070')
GREY = hexr('#24262a', '#44484e', '#6c7078', '#9298a0', '#b8bec4')
DESERT = hexr('#5a4628', '#8a7048', '#b49a6c', '#d4bc8c', '#ecdcb0')
RED = hexr('#3a0c0c', '#6a1414', '#a02020', '#c84038', '#e87060')
HERO = {   # camo of each hero's colours
    'warrior': (hexr('#2a1a10', '#5a3418', '#8a5028', '#b4743c', '#d89c5c'), hexr('#a02c20', '#c8b8a0')),
    'mage': (hexr('#1e1036', '#3c2066', '#5e3498', '#8a58c8', '#b490e8'), hexr('#d0c060', '#2a1450')),
    'rogue': (hexr('#101614', '#1e2a26', '#30443c', '#4a6458', '#6c8a7c'), hexr('#801818', '#0a0e0c')),
    'huntress': (hexr('#14280e', '#24461a', '#386a28', '#56923c', '#80bc5c'), hexr('#8a5a2c', '#1a3010')),
    'duelist': (hexr('#20102c', '#3c1e50', '#5a3074', '#7c4c98', '#a476c0'), hexr('#3aa0a0', '#d8c8e0')),
    'cleric': (hexr('#5a5650', '#8a867c', '#b8b4a8', '#dcd8cc', '#f8f6ee'), hexr('#d0a030', '#7a6a48')),
}
CLASS_OF = ['warrior', 'warrior', 'mage', 'mage', 'rogue', 'rogue', 'huntress', 'huntress', 'duelist', 'duelist', 'cleric', 'cleric']

def lv(n, ramp=None, camo=None):
    img = BASE.copy()
    if n == 1: return img
    if n == 2: img = recolor(img, OCHRE, (hexr('#4e3a12')[0], hexr('#b89040')[0]), 1); side_pocket(img, OCHRE)
    if n == 3: img = recolor(img, GREY, (hexr('#33363a')[0], hexr('#888e94')[0]), 2); side_pocket(img, GREY); rope(img)
    if n == 4: img = recolor(img, DESERT, (hexr('#a08660')[0], hexr('#e4d4a4')[0]), 3); side_pocket(img, DESERT); rope(img); stickers(img)
    if n == 5:
        img = recolor(img, ramp, camo, 4); side_pocket(img, ramp); rope(img); stickers(img)
    return img

# ---- tiny subclass objects (drawn over the pack)
IRON = hexr('#3a3c44', '#6a6e78', '#a4a8b4', '#dcdee6')
WOOD = hexr('#4a2c12', '#7a4c22', '#a8743c')
def obj(img, sub):
    o = img.load(); K = (0, 0, 0)
    if sub == 'GLADIATOR':   # helmet on top (mask with grill)
        for x in range(4, 10):
            for y in range(0, 4): px(o, x, y, IRON[2] if x < 8 else IRON[1])
        for x in range(3, 11): px(o, x, 4, K)
        for y in range(0, 5): px(o, 3, y, K); px(o, 10, y, K)
        for x in (5, 7): px(o, x, 2, K); px(o, x, 3, K)
        px(o, 6, 1, IRON[3]); px(o, 8, 1, (190, 40, 30))
    elif sub == 'BERSERKER':   # axe on the left
        for y in range(4, 15): px(o, 1, y, WOOD[2] if y % 2 else WOOD[1])
        for y in range(3, 8):
            for x in range(0, 4):
                if x != 1 and not (x == 3 and y in (3, 7)): px(o, x, y, IRON[2] if x < 3 else IRON[3])
    elif sub in ('WARLOCK', 'BATTLEMAGE'):   # wand on the left
        tip = (200, 40, 50) if sub == 'WARLOCK' else (200, 120, 255)
        tip2 = (90, 220, 200) if sub == 'WARLOCK' else (250, 230, 255)
        for y in range(4, 15): px(o, 1, y, WOOD[2] if y < 9 else WOOD[1]); px(o, 0, y, K); px(o, 2, y, K)
        px(o, 1, 3, tip); px(o, 1, 2, tip2); px(o, 0, 2, K); px(o, 2, 2, K); px(o, 1, 1, K)
    elif sub == 'ASSASSIN':   # obsidian blade along the bottom
        for x in range(1, 13): px(o, x, 15, (24, 18, 34) if x % 3 else (70, 50, 100))
        px(o, 13, 15, (130, 110, 160)); px(o, 0, 15, WOOD[1])
    elif sub == 'FREERUNNER':   # two speed potions on the side
        for bx in (0, 3):
            for y in range(9, 14):
                for x in range(bx, bx + 2): px(o, x, y, (240, 170, 40) if y > 10 else (200, 220, 230))
            px(o, bx, 8, (120, 80, 40)); px(o, bx + 1, 8, (120, 80, 40))
    elif sub == 'SNIPER':   # bow on the left
        for k, y in enumerate(range(2, 15)):
            x = 0 if 4 <= y <= 12 else 1
            px(o, x, y, WOOD[2] if k % 2 else WOOD[1])
        for y in range(3, 14): px(o, 2, y, (230, 230, 220))
    elif sub == 'WARDEN':   # waterskin hanging on the left
        for y in range(7, 14):
            for x in range(0, 4):
                if (x, y) not in ((0, 7), (3, 7), (0, 13), (3, 13)): px(o, x, y, (120, 80, 40) if x < 2 else (90, 58, 30))
        px(o, 1, 6, (70, 46, 24)); px(o, 2, 6, (70, 46, 24)); px(o, 1, 9, (160, 112, 60))
    elif sub == 'CHAMPION':   # rapier on the left
        for y in range(1, 13): px(o, 1, y, IRON[3] if y % 2 else IRON[2])
        for x in range(0, 3): px(o, x, 12, (210, 170, 60))
        px(o, 1, 13, WOOD[1]); px(o, 1, 14, (210, 170, 60))
    elif sub == 'MONK':   # cape of thorns hanging on a hook (left)
        px(o, 1, 2, IRON[3]); px(o, 2, 3, IRON[2])
        for y in range(4, 14):
            w = 2 + (y - 4) // 3
            for x in range(0, min(5, w)): px(o, x, y, (110, 60, 40) if (x + y) % 3 else (70, 34, 24))
        px(o, 3, 11, (160, 160, 150)); px(o, 1, 8, (160, 160, 150))
    elif sub == 'PRIEST':   # cross
        G = hexr('#a07818', '#e0b438', '#fff0a0')
        for y in range(2, 13): px(o, 1, y, G[1]); px(o, 2, y, G[0])
        for x in range(0, 4): px(o, x, 5, G[2] if x < 2 else G[1])
    elif sub == 'PALADIN':   # holy cudgel
        for y in range(7, 15): px(o, 1, y, WOOD[1])
        for y in range(2, 7):
            for x in range(0, 3): px(o, x, y, WOOD[2] if x < 2 else WOOD[1])
        px(o, 1, 4, (255, 230, 120))
    return P.outline(strip_outline(img))

def strip_outline(img):
    """remove the outer black outline so P.outline can draw a clean one around the pack + object"""
    out = img.copy(); o = out.load()
    for y in range(16):
        for x in range(16):
            p = img.getpixel((x, y))
            if p[3] and p[:3] == (0, 0, 0):
                inner = False
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < 16 and 0 <= yy < 16 and img.getpixel((xx, yy))[3] and img.getpixel((xx, yy))[:3] != (0, 0, 0):
                        pass
                # keep inner seams: only drop black pixels touching transparency
                touch_empty = any(not (0 <= x + dx < 16 and 0 <= y + dy < 16) or not img.getpixel((x + dx, y + dy))[3]
                                  for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if touch_empty: o[x, y] = (0, 0, 0, 0)
    return out

SUBS = ['BERSERKER', 'GLADIATOR', 'BATTLEMAGE', 'WARLOCK', 'ASSASSIN', 'FREERUNNER', 'SNIPER', 'WARDEN',
        'CHAMPION', 'MONK', 'PRIEST', 'PALADIN']
icons = [lv(1), P.outline(strip_outline(lv(2))), P.outline(strip_outline(lv(3))), P.outline(strip_outline(lv(4)))]
for s in SUBS: icons.append(obj(lv(5, RED, (hexr('#5a1010')[0], hexr('#d05a48')[0])), s))
for i, s in enumerate(SUBS):
    ramp, camo = HERO[CLASS_OF[i]]
    icons.append(obj(lv(5, ramp, tuple(camo)), s))

# ---- compartments
def bag_from(i, ramp, deco):
    img = recolor(tile(i), ramp); o = img.load(); deco(o); return img
def d_sword(o):
    for y in range(1, 9): px(o, 8, y, IRON[3] if y % 2 else IRON[2])
    for x in range(6, 11): px(o, x, 8, (200, 160, 60))
def d_plate(o):
    for y in range(6, 11):
        for x in range(5, 10): px(o, x, y, IRON[2] if x < 8 else IRON[1])
    px(o, 7, 7, IRON[3])
def d_ring(o):
    for (x, y) in ((6, 7), (7, 6), (8, 6), (9, 7), (9, 8), (8, 9), (7, 9), (6, 8)): px(o, x, y, (230, 190, 60))
    px(o, 8, 5, (90, 200, 255))
icons.append(bag_from(485, hexr('#2a1a0e', '#4a3018', '#6e4a26', '#946638', '#b4884c'), d_sword))
icons.append(bag_from(484, GREY, d_plate))
icons.append(bag_from(482, hexr('#1e1036', '#3c2066', '#5e3498', '#8a58c8', '#b490e8'), d_ring))

# ---- junk (simple, game-style)
from iconkit import Icon, M, ramp as R
M['rust'] = R('#5a2a10', '#8a4418', '#b46428', '#d08848')
M['charcoal'] = R('#101012', '#202024', '#34343a', '#4c4c54')
M['burnt'] = R('#1a1008', '#3a2412', '#5a3a1e', '#7a5430')
M['ceramic'] = R('#7a3a20', '#a8583a', '#c87a58', '#e8a080')
def J(f):
    i = Icon(); f(i); return i.render()
JUNK = [
 ('pano gasto', lambda i: (i.poly([(3, 4), (12, 3), (13, 12), (4, 13)], 'beige'), i.clear(10, 9, 13, 13))),
 ('trapo', lambda i: (i.poly([(2, 6), (8, 3), (14, 7), (9, 13), (3, 11)], 'cloth'), i.clear(6, 6, 7, 8))),
 ('ferrugem', lambda i: (i.ellipse(3, 7, 9, 12, 'rust'), i.ellipse(8, 9, 13, 13, 'rust'))),
 ('lata aberta', lambda i: (i.rect(4, 5, 11, 13, 'iron'), i.rect(5, 3, 12, 5, 'grey'), i.clear(6, 6, 9, 7))),
 ('bota furada', lambda i: (i.rect(5, 2, 9, 11, 'leather'), i.rect(5, 10, 13, 13, 'leather'), i.clear(10, 11, 11, 12))),
 ('lâmina quebrada', lambda i: (i.line([(3, 13), (9, 7)], 'steel', 2), i.line([(10, 5), (12, 3)], 'steel', 2))),
 ('lâmina sem fio', lambda i: (i.line([(3, 13), (12, 4)], 'grey', 2), i.rect(2, 12, 4, 14, 'wood'))),
 ('cabo', lambda i: (i.line([(4, 12), (11, 5)], 'leather', 2), i.px(12, 4, 'iron'))),
 ('pomo', lambda i: (i.ellipse(5, 5, 11, 11, 'brass'), i.rect(7, 2, 9, 5, 'iron'))),
 ('guarda de espada', lambda i: (i.rect(2, 7, 13, 9, 'brass'), i.rect(7, 4, 8, 12, 'iron'))),
 ('peça de armadura', lambda i: (i.poly([(3, 5), (12, 4), (13, 11), (8, 13), (3, 11)], 'iron'), i.px(6, 7, 'steel'))),
 ('peça de anel', lambda i: (i.ellipse(4, 5, 11, 12, 'gold'), i.ellipse(6, 7, 9, 10, 'gold'), i.clear(6, 7, 9, 10), i.clear(10, 6, 12, 9))),
 ('pedaço de cajado', lambda i: (i.line([(4, 13), (11, 4)], 'wood', 2), i.px(12, 3, 'wood'))),
 ('cristal apagado', lambda i: i.poly([(8, 2), (12, 7), (8, 14), (4, 7)], 'grey')),
 ('engrenagem quebrada', lambda i: (i.ellipse(3, 3, 12, 12, 'iron'), i.clear(6, 6, 9, 9), i.clear(11, 2, 13, 6),
                                     [i.px(x, y, 'iron') for (x, y) in ((7, 1), (14, 7), (7, 14), (1, 7))])),
 ('peça mecânica quebrada', lambda i: (i.rect(3, 6, 12, 10, 'brass'), i.rect(5, 4, 7, 12, 'iron'), i.px(10, 8, 'black'))),
 ('madeira talhada', lambda i: (i.rect(2, 6, 13, 9, 'wood'), i.px(5, 7, 'leather'), i.px(9, 8, 'leather'))),
 ('madeira rachada', lambda i: (i.rect(2, 5, 13, 10, 'wood'), i.line([(4, 7), (11, 8)], 'dleather'))),
 ('madeira estilhaçada', lambda i: (i.poly([(2, 9), (7, 4), (9, 6), (5, 11)], 'wood'), i.poly([(9, 9), (13, 6), (13, 9)], 'wood'))),
 ('madeira queimada', lambda i: (i.rect(2, 6, 13, 9, 'burnt'), i.px(12, 7, 'orange'))),
 ('carvão inútil', lambda i: (i.ellipse(3, 6, 9, 11, 'charcoal'), i.ellipse(8, 8, 12, 12, 'charcoal'))),
 ('prego torto', lambda i: (i.line([(5, 3), (7, 8)], 'iron'), i.line([(7, 8), (11, 12)], 'iron'), i.rect(4, 2, 6, 3, 'grey'))),
 ('corrente partida', lambda i: [(i.ellipse(x, y, x + 3, y + 3, 'iron'), i.clearpx(x + 1, y + 1)) for (x, y) in ((2, 9), (5, 6), (8, 3))]),
 ('fivela', lambda i: (i.rect(4, 4, 11, 11, 'brass'), i.clear(6, 6, 9, 9), i.line([(7, 4), (7, 9)], 'iron'))),
 ('osso roído', lambda i: (i.line([(4, 11), (11, 4)], 'bone', 2), i.ellipse(2, 10, 5, 13, 'bone'), i.ellipse(10, 2, 13, 5, 'bone'))),
 ('caco de cerâmica', lambda i: i.poly([(3, 6), (9, 3), (13, 8), (7, 13)], 'ceramic')),
]
for name, f in JUNK: icons.append(J(f))

for k, img in enumerate(icons):
    idx = 624 + k
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(PATH)
print(len(icons), 'icons, last index', 624 + len(icons) - 1)
if len(sys.argv) > 1:
    cols = 16; rows = (len(icons) + cols - 1) // cols
    pv = Image.new('RGBA', (16 * cols, 16 * rows), (60, 60, 66, 255))
    for k, img in enumerate(icons): pv.alpha_composite(img, (k % cols * 16, k // cols * 16))
    pv.resize((pv.width * 5, pv.height * 5), Image.NEAREST).save(sys.argv[1])
