# seshpd 952: food, herbs and drinks (items.png grows to 624 px tall: 3 more rows)
#   SESHPD+52..57 ervas (vermelha, azul, amarela, V+V, V+A, V+A+Am)
#   SESHPD+58 cookie  59 bolacha  60 cerveja (caneca)  61 hidromel (garrafa)  62 molotov  63 frasco d'água
#   SESHPD+64 maçã  65 cenoura  66 batata
#   SESHPD+67.. stage variants: for each perishable (carne, carne assada, ensopado, carpaccio, torta, maçã, cenoura,
#   batata) 2 icons: arriscada, podre
import sys
from PIL import Image
import props as P

PATH = 'core/src/main/assets/sprites/items.png'
H = 624
SES = 512
POT = 353   # potion bottle shape (as in lamp_items)

GREEN = [(28, 60, 24), (44, 92, 34), (70, 130, 46), (110, 168, 64)]
RED = [(92, 18, 22), (150, 30, 34), (206, 56, 52), (240, 110, 96)]
BLUE = [(20, 40, 98), (34, 72, 160), (60, 120, 214), (128, 182, 244)]
YEL = [(118, 86, 10), (178, 140, 20), (230, 196, 44), (252, 236, 130)]
TAN = [(104, 62, 24), (150, 98, 44), (198, 146, 78), (232, 194, 128)]
CHIP = [(52, 28, 14), (78, 44, 22)]
CRACK = [(150, 112, 50), (196, 158, 84), (230, 202, 128), (248, 232, 176)]
WOOD = [(60, 36, 18), (96, 60, 30), (136, 90, 46), (172, 122, 66)]
IRON = [(44, 44, 50), (80, 80, 88), (124, 124, 134)]
FOAM = [(196, 190, 170), (232, 228, 214), (252, 252, 246)]
AMBER = [(100, 52, 8), (160, 92, 16), (214, 146, 36), (246, 204, 96)]
BOTTLE = [(30, 54, 38), (46, 84, 58), (74, 122, 86), (132, 176, 140)]
WATER = [(26, 60, 120), (44, 98, 176), (84, 150, 220), (170, 214, 248)]
RAG = [(110, 92, 70), (160, 140, 110), (206, 190, 160)]
APPLE = [(96, 16, 18), (156, 30, 28), (206, 60, 44), (240, 120, 92)]
ORANGE = [(132, 54, 8), (194, 92, 16), (236, 136, 36), (252, 186, 96)]
POTATO = [(82, 56, 28), (124, 88, 48), (166, 126, 76), (204, 168, 112)]


def put(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[x, y] = tuple(c[:3]) + (255,)


def blob(px, cells, ramp, lx=-1.0, ly=-1.0):
    """fill cells (a set of (x, y)) shaded by light from the upper left: edges facing away go dark"""
    if not cells:
        return
    xs = [c[0] for c in cells]; ys = [c[1] for c in cells]
    cx = (min(xs) + max(xs)) / 2; cy = (min(ys) + max(ys)) / 2
    rx = max(1, (max(xs) - min(xs)) / 2); ry = max(1, (max(ys) - min(ys)) / 2)
    for (x, y) in cells:
        d = ((x - cx) / rx) * lx + ((y - cy) / ry) * ly     # >0 toward the light
        edge = sum((x + dx, y + dy) not in cells for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        v = 1.5 + d * 1.1 - (0.6 if edge and d < 0.3 else 0)
        put(px, x, y, ramp[max(0, min(len(ramp) - 1, int(round(v))))])


def ellipse(cx, cy, rx, ry):
    return {(x, y) for x in range(16) for y in range(16) if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0}


def leaf(px, x, y, ramp, dx, dy, n=3):
    """a leaf of n pixels growing from (x, y) in direction (dx, dy), with a light edge"""
    cells = set()
    for k in range(n):
        cx, cy = x + dx * k, y + dy * k
        cells.add((cx, cy))
        if 0 < k < n - 1:
            cells.add((cx + (1 if dy else 0), cy + (1 if dx else 0)))
    blob(px, cells, ramp)


def sprig(img, ramps, tie=False):
    """an RE-style herb: a green stem with three plump leaves (one colour each: mixes have mixed leaves)"""
    px = img.load()
    for y in range(9, 15):                        # stem
        put(px, 8 if y > 11 else 7 + (y % 2 == 0), y, GREEN[2] if y % 2 else GREEN[1])
    put(px, 7, 12, GREEN[2]); put(px, 6, 13, GREEN[3]); put(px, 5, 13, GREEN[2])   # a small green leaf low down
    left, top, right = ramps
    blob(px, ellipse(4.5, 7.5, 2.6, 1.8), left)
    blob(px, ellipse(11, 7.5, 2.6, 1.8), right)
    blob(px, ellipse(7.8, 4.5, 2.0, 3.3), top)
    put(px, 8, 3, top[0]); put(px, 8, 5, top[0]); put(px, 4, 7, left[0]); put(px, 11, 7, right[0])   # leaf veins
    if tie:
        for x in range(6, 11):
            put(px, x, 11, TAN[3] if x % 2 else TAN[1])


def herb(ramp):
    img = P.blank(); sprig(img, (ramp, ramp, ramp))
    return P.outline(img)


def mix(ramps):
    """a tied bunch: each leaf shows one herb that went in"""
    if len(ramps) == 2 and ramps[0] is ramps[1]:
        leaves = (ramps[0], ramps[0], ramps[0])
        img = P.blank(); sprig(img, leaves, True)
        px = img.load()
        blob(px, ellipse(2.6, 10, 1.6, 1.2), ramps[0]); blob(px, ellipse(13, 10, 1.6, 1.2), ramps[0])   # bigger bunch
        return P.outline(img)
    leaves = (ramps[0], ramps[1], ramps[0]) if len(ramps) == 2 else (ramps[0], ramps[2], ramps[1])
    img = P.blank(); sprig(img, leaves, True)
    return P.outline(img)


def cookie():
    img = P.blank(); px = img.load()
    blob(px, ellipse(7.5, 8, 6, 5.5), TAN)
    for (x, y) in ((5, 6), (9, 5), (10, 9), (6, 10), (8, 8), (4, 9)):
        put(px, x, y, CHIP[0]); put(px, x + 1, y, CHIP[1])
    return P.outline(img)


def bolacha():
    img = P.blank(); px = img.load()
    cells = {(x, y) for x in range(3, 13) for y in range(3, 13)}
    cells -= {(3, 3), (12, 3), (3, 12), (12, 12)}
    blob(px, cells, CRACK, -0.6, -0.6)
    for x in range(3, 13, 2):                     # crimped edges
        put(px, x, 3, CRACK[1]); put(px, x, 12, CRACK[0])
    for (x, y) in ((5, 6), (8, 6), (11, 6), (6, 9), (9, 9)):
        put(px, x, y, CRACK[0])                   # docking holes
    return P.outline(img)


def tankard():
    """a wooden beer mug with iron bands, a handle and foam"""
    img = P.blank(); px = img.load()
    for y in range(5, 15):
        for x in range(3, 11):
            c = WOOD[3] if x == 4 else WOOD[2] if x < 7 else WOOD[1] if x < 10 else WOOD[0]
            if x in (5, 8) and y > 5: c = WOOD[1] if x == 5 else WOOD[0]   # staves
            put(px, x, y, c)
    for x in range(3, 11):
        put(px, x, 7, IRON[2] if x < 7 else IRON[1]); put(px, x, 12, IRON[1] if x < 7 else IRON[0])
    for y in range(7, 13):                        # handle
        put(px, 12, y, WOOD[1])
    put(px, 11, 7, WOOD[1]); put(px, 11, 12, WOOD[1])
    for (x, y) in ((3, 4), (4, 3), (5, 3), (6, 4), (7, 3), (8, 3), (9, 4), (10, 4), (4, 4), (5, 4), (7, 4), (8, 4), (2, 5), (11, 5)):
        put(px, x, y, FOAM[2] if y == 3 else FOAM[1])
    put(px, 2, 5, FOAM[0]); put(px, 11, 5, FOAM[0])
    return P.outline(img)


def mead():
    """a long-necked glass bottle of amber mead with a cork"""
    img = P.blank(); px = img.load()
    body = ellipse(7.5, 10.5, 4, 4) | {(x, y) for x in range(4, 12) for y in range(9, 14)}
    for (x, y) in body:
        if y >= 8: put(px, x, y, AMBER[3] if x == 5 else AMBER[2] if x < 8 else AMBER[1] if x < 11 else AMBER[0])
    for y in range(3, 8):                         # neck (glass)
        put(px, 7, y, BOTTLE[3]); put(px, 8, y, BOTTLE[1])
    put(px, 7, 1, WOOD[3]); put(px, 8, 1, WOOD[2]); put(px, 7, 2, WOOD[2]); put(px, 8, 2, WOOD[1])
    for x in range(4, 12):                        # label
        put(px, x, 11, RAG[2] if x < 8 else RAG[1])
    put(px, 5, 9, (255, 236, 170))
    return P.outline(img)


def flask_with(ramp):
    pot = P.item(POT)
    return P.remap(pot, ramp)


def molotov():
    out = flask_with(AMBER).copy(); px = out.load()
    top = min(y for y in range(16) for x in range(16) if px[x, y][3])
    xs = [x for x in range(16) if px[x, top][3]]
    cx = (min(xs) + max(xs)) // 2
    for y in range(0, top + 3):                   # rag stuffed in the neck
        put(px, cx - 1, y, RAG[2]); put(px, cx, y, RAG[1])
    for k, y in enumerate(range(1, 6)):           # and hanging down the side
        put(px, cx + 1 + (k > 1), y, RAG[1] if k % 2 else RAG[0])
    put(px, cx - 1, 0, (240, 150, 60)); put(px, cx, 0, (250, 210, 110))   # a little flame
    return P.outline(out)


def apple():
    img = P.blank(); px = img.load()
    cells = ellipse(7, 9, 5.5, 5) | ellipse(9, 9, 5, 5)
    cells -= {(8, 4), (7, 4)}
    blob(px, cells, APPLE)
    put(px, 8, 3, WOOD[1]); put(px, 8, 4, WOOD[0])
    leaf(px, 9, 3, GREEN[1:], 1, -1, 3)
    put(px, 5, 7, (252, 190, 170))
    return P.outline(img)


def carrot():
    img = P.blank(); px = img.load()
    cells = set()
    for k in range(10):                           # a cone going down-left
        w = max(0, 2 - k // 4)
        for d in range(-w, w + 1):
            cells.add((11 - k + d, 5 + k + d // 2))
    blob(px, cells, ORANGE)
    for (x, y) in ((8, 8), (6, 11)):
        put(px, x, y, ORANGE[0])
    leaf(px, 12, 4, GREEN, 1, -1, 3); leaf(px, 11, 4, GREEN, 0, -1, 4); leaf(px, 12, 5, GREEN[1:], 1, 0, 3)
    return P.outline(img)


def potato():
    img = P.blank(); px = img.load()
    cells = ellipse(7.5, 9, 6, 4.5) | ellipse(6, 8, 4, 4)
    blob(px, cells, POTATO)
    for (x, y) in ((5, 7), (9, 9), (11, 8), (6, 11)):
        put(px, x, y, POTATO[0])
    return P.outline(img)


def stage(img, k, seed):
    """k=1 arriscada (going off: olive, a couple of spots), k=2 podre (grey-green, mold)"""
    out = img.copy(); px = out.load()
    tgt = (126, 120, 52) if k == 1 else (78, 88, 60)
    amt = 0.30 if k == 1 else 0.62
    inner = []
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if not a or (r, g, b) == (0, 0, 0):
                continue
            m = (r + g + b) / 3
            r, g, b = [c + (m - c) * (0.25 if k == 1 else 0.5) for c in (r, g, b)]          # less colour
            r, g, b = [c * (1 - amt) + t * amt for c, t in zip((r, g, b), tgt)]
            if k == 2: r, g, b = r * 0.82, g * 0.85, b * 0.8
            px[x, y] = (int(r), int(g), int(b), a)
            if all(px_ok(img, x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                inner.append((x, y))
    import random
    rnd = random.Random(seed)
    rnd.shuffle(inner)
    spots = inner[:2] if k == 1 else inner[:5]
    for i, (x, y) in enumerate(spots):
        if k == 1:
            px[x, y] = (70, 56, 26, 255)
        else:
            px[x, y] = (132, 176, 80, 255) if i % 2 == 0 else (196, 204, 176, 255)
            if px_ok(img, x + 1, y): px[x + 1, y] = (90, 128, 56, 255)
    return out


def px_ok(img, x, y):
    if not (0 <= x < 16 and 0 <= y < 16): return False
    p = img.getpixel((x, y))
    return p[3] and p[:3] != (0, 0, 0)


sheet = Image.open(PATH).convert('RGBA')
if sheet.height < H:
    big = Image.new('RGBA', (256, H), (0, 0, 0, 0)); big.paste(sheet, (0, 0)); sheet = big
P.ITEMS = sheet

new = {
    52: herb(RED), 53: herb(BLUE), 54: herb(YEL),
    55: mix([RED, RED]), 56: mix([RED, BLUE]), 57: mix([RED, BLUE, YEL]),
    58: cookie(), 59: bolacha(), 60: tankard(), 61: mead(), 62: molotov(), 63: flask_with(WATER),
    64: apple(), 65: carrot(), 66: potato(),
}
FOOD = 27 * 16
bases = [P.item(FOOD + 0), P.item(FOOD + 1), P.item(FOOD + 2), P.item(FOOD + 4), P.item(FOOD + 7), new[64], new[65], new[66]]
for i, b in enumerate(bases):
    new[67 + i * 2] = stage(b, 1, i * 7 + 1)
    new[68 + i * 2] = stage(b, 2, i * 7 + 3)

for off, img in new.items():
    idx = SES + off
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(PATH)

if len(sys.argv) > 1:
    keys = sorted(new)
    cols = 15
    rows = (len(keys) + cols - 1) // cols
    pv = Image.new('RGBA', (16 * cols, 16 * rows), (60, 60, 66, 255))
    for n, kk in enumerate(keys):
        pv.alpha_composite(new[kk], (16 * (n % cols), 16 * (n // cols)))
    pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(sys.argv[1])
