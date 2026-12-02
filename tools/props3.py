#!/usr/bin/env python3
"""seshpd - scenery round 3 (player's requests of 02/12): modular multi-tile pieces (start / middle / end, like
Stardew fences), a long mahogany table with benches and table clutter, wall shelves and wall details (cracks,
missing bricks, eyes in the dark, hooks, tap), floor clutter (papers, books, burned books, chains, shackles, ball
and chain, dry cauldron), the torturer's table (2 parts), the 4-point "searchable" glint, and the whetstone /
polishing cream icons. Uses the environment filter of props.py. Run from the repo root:

    python3 tools/props3.py <out_dir>
"""
import sys, os, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from props import *          # noqa: F401,F403  (tile, item, blank, envify, contact, outline, remap, ...)
from PIL import Image, ImageDraw, ImageFont

MAHOGANY = [(34, 15, 12), (52, 23, 17), (70, 31, 22), (88, 40, 28), (106, 50, 35), (124, 62, 44), (142, 76, 54)]
IRON = [(28, 28, 32), (46, 46, 52), (66, 66, 74), (90, 90, 98), (118, 118, 126), (146, 146, 152)]


def px(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), tuple(c) + ((255,) if len(c) == 3 else ()))


def noisy(c, rnd, k=6):
    return tuple(max(0, min(255, v + rnd.randint(-k, k))) for v in c)


# ---------------------------------------------------------------- long mahogany table (2 rows x N)
def table_piece(row, part):
    """row 'far' (back half) or 'near' (front half with apron and legs); part 'L', 'M' or 'R'.
    Planks run along the table, so pieces join seamlessly into 2x3, 2x6..."""
    P = MAHOGANY
    rnd = random.Random(hash((row, part)) & 0xffff)
    out = blank()
    y0 = 5 if row == 'far' else 0
    yS = 15 if row == 'far' else 8           # last row of top surface
    x0 = 1 if part == 'L' else 0
    x1 = 14 if part == 'R' else 15
    for y in range(y0, yS + 1):
        for x in range(x0, x1 + 1):
            gy = y + (0 if row == 'far' else 16)
            plank = (gy - 5) // 3
            c = P[4] if plank % 2 else P[5]
            if (gy - 5) % 3 == 2: c = P[3]                       # gap between planks
            if (x + plank * 5) % 16 == 0: c = P[2]               # plank ends, staggered
            if row == 'far' and y == y0: c = P[6]                # far edge catches the light
            if x in (x0,) and part == 'L' or x == x1 and part == 'R': c = P[3]
            px(out, x, y, noisy(c, rnd, 4))
    if row == 'near':
        for y in range(9, 12):                                   # apron (front edge in shade)
            for x in range(x0, x1 + 1):
                px(out, x, y, noisy(P[2] if y > 9 else P[3], rnd, 3))
        legs = {'L': [2], 'R': [12], 'M': []}[part]
        for lx in legs:
            for y in range(12, 16):
                px(out, lx, y, P[1]); px(out, lx + 1, y, P[2])
    return outline(out)


def bench_piece(part):
    P = MAHOGANY
    rnd = random.Random(hash(('bench', part)) & 0xffff)
    out = blank()
    x0 = 1 if part == 'L' else 0
    x1 = 14 if part == 'R' else 15
    for x in range(x0, x1 + 1):
        px(out, x, 8, noisy(P[6], rnd, 3))
        px(out, x, 9, noisy(P[5], rnd, 3))
        px(out, x, 10, noisy(P[4], rnd, 3))
        px(out, x, 11, noisy(P[2], rnd, 3))
    for lx in {'L': [2], 'R': [12], 'M': [7]}[part]:
        for y in range(12, 15):
            px(out, lx, y, P[1]); px(out, lx + 1, y, P[2])
    return outline(out)


# ---------------------------------------------------------------- things lying on the table (visual only)
def t_cup():
    out = blank()
    for y in range(6, 11):
        for x in range(6, 10):
            px(out, x, y, IRON[4] if x < 8 else IRON[3])
    for x in range(6, 10): px(out, x, 6, IRON[5])
    px(out, 7, 7, IRON[1]); px(out, 8, 7, IRON[1])            # dark inside
    px(out, 10, 7, IRON[3]); px(out, 11, 8, IRON[3]); px(out, 10, 9, IRON[3])   # handle
    return outline(out)


def t_cutlery():
    """knife and fork lying side by side"""
    out = blank()
    for x in range(3, 12):                                     # knife: blade + wooden handle
        px(out, x, 7, IRON[5] if x < 8 else MAHOGANY[3])
        if x < 8: px(out, x, 8, IRON[3])
    for x in range(4, 12):                                     # fork
        px(out, x, 11, IRON[4] if x > 5 else IRON[3])
    for y in (10, 12): px(out, 4, y, IRON[4]); px(out, 3, y, IRON[4])
    px(out, 3, 11, IRON[4])
    return outline(out)


def t_plate():
    out = blank()
    for y in range(6, 12):
        for x in range(3, 13):
            if ((x - 7.5) / 5) ** 2 + ((y - 8.5) / 3) ** 2 <= 1:
                px(out, x, y, (176, 170, 156) if y < 9 else (150, 144, 132))
    for x, y in ((6, 8), (7, 8), (9, 9), (8, 7)):
        px(out, x, y, (110, 70, 40))                          # scraps
    px(out, 10, 7, (214, 205, 180))                           # little bone
    px(out, 11, 7, (214, 205, 180))
    return outline(out)


def t_cloth():
    rag = remap(item(176).crop((3, 4, 13, 12)), [(84, 80, 70), (110, 104, 92), (136, 130, 116)])
    out = blank()
    paste(out, rag, 3, 5)
    return out


def t_gauze():
    """a folded gauze with a red stain"""
    out = blank()
    for y in range(7, 11):
        for x in range(5, 11):
            px(out, x, y, (214, 208, 192) if (x + y) % 3 else (190, 184, 168))
    px(out, 7, 8, (120, 30, 26)); px(out, 8, 8, (150, 40, 30)); px(out, 8, 9, (120, 30, 26))
    return outline(out)


def t_bottle():
    """an old dark-glass bottle"""
    out = blank()
    b = remap(item(371).crop((3, 1, 13, 15)), [(20, 34, 24), (32, 54, 38), (48, 76, 54), (84, 110, 88)])
    paste(out, b, 3, 0)
    return out


TABLE_THINGS = [t_cup, t_cutlery, t_plate, t_cloth, t_gauze, t_bottle]


# ---------------------------------------------------------------- wall pieces (drawn over a wall tile)
def wall_shelf(part, thing=None):
    """plank fixed to the wall with a bracket; L and R join into a 2-wide shelf"""
    P = MAHOGANY
    out = blank()
    x0 = 2 if part == 'L' else 0
    x1 = 13 if part == 'R' else 15
    for x in range(x0, x1 + 1):
        px(out, x, 10, P[6]); px(out, x, 11, P[4]); px(out, x, 12, P[2])
    bx = 4 if part == 'L' else 11
    for i in range(3):
        px(out, bx, 13 + i, IRON[2])
        if i < 2: px(out, bx + (1 if part == 'L' else -1), 13, IRON[2])
    out = outline(out)
    if thing:
        paste(out, thing(), 0, 0)
    return out


def on_shelf_potion():
    o = blank(); paste(o, remap(item(373).crop((3, 2, 13, 14)), [(22, 26, 48), (34, 42, 74), (52, 64, 104), (96, 104, 130)]), 3, -2); return o


def on_shelf_candle():
    o = blank(); c = item(466).crop((2, 1, 10, 13)).crop((0, 3, 8, 12)); paste(o, c, 4, 1)
    px(o, 7, 0, (255, 170, 60)); return o


def on_shelf_paper():
    o = blank(); paste(o, item(304).crop((2, 3, 14, 12)), 2, 1); return o


def on_shelf_skull():
    o = blank(); paste(o, item(32).crop((0, 0, 16, 9)), 0, 1); return o


def wall_crack():
    out = blank()
    path = [(9, 1), (9, 2), (8, 3), (8, 4), (9, 5), (10, 6), (10, 7), (9, 8), (8, 9), (8, 10), (7, 11), (6, 12), (11, 7), (12, 8)]
    for x, y in path:
        px(out, x, y, (24, 22, 20))
        px(out, x + 1, y, (60, 56, 50, 255)) if (x + 1, y) not in path else None
    return out


def wall_hole(eyes=0):
    """a missing brick; eyes=1 open yellow eyes, eyes=2 blinking (half closed)"""
    out = blank()
    for y in range(6, 10):
        for x in range(4, 12):
            px(out, x, y, (10, 9, 10) if y > 6 else (34, 30, 28))
    for x in range(4, 12): px(out, x, 10, (96, 92, 84))          # lit sill
    if eyes == 1:
        for x in (6, 9):
            px(out, x, 8, (236, 206, 60)); px(out, x, 7, (150, 120, 30))
    elif eyes == 2:
        for x in (6, 9):
            px(out, x, 8, (150, 120, 30))
    return out


def wall_hooks():
    out = blank()
    for hx, ln in ((4, 6), (10, 9)):
        for y in range(0, ln):
            px(out, hx, y, IRON[3] if y % 2 else IRON[2])      # chain links
        px(out, hx, ln, IRON[4]); px(out, hx, ln + 1, IRON[4])
        px(out, hx + 1, ln + 2, IRON[4]); px(out, hx + 2, ln + 1, IRON[4])   # hook
    return outline(out)


def wall_tap():
    out = blank()
    for x in range(5, 11):
        px(out, x, 7, IRON[3]); px(out, x, 8, IRON[2])
    for y in range(8, 12):
        px(out, 10, y, IRON[3]); px(out, 11, y, IRON[1])
    px(out, 7, 5, IRON[4]); px(out, 7, 6, IRON[3]); px(out, 6, 5, IRON[4]); px(out, 8, 5, IRON[4])   # valve
    px(out, 10, 12, (60, 50, 34))                              # rust drip, dry
    return outline(out)


# ---------------------------------------------------------------- floor clutter
def f_papers():
    """loose pages on the floor: slanted sheets with lines of writing, no hard outline (they lie flat)"""
    out = blank()
    rnd = random.Random(9)
    for (x, y, w, h, sk) in ((1, 9, 6, 4, 1), (7, 6, 6, 4, -1), (6, 11, 5, 3, 0)):
        for yy in range(h):
            for xx in range(w):
                X = x + xx + (yy * sk) // 2
                c = (206, 196, 166) if yy else (224, 214, 184)
                if yy in (1, 2) and 0 < xx < w - 1 and rnd.random() < 0.55: c = (128, 112, 90)
                px(out, X, y + yy, noisy(c, rnd, 4))
        for xx in range(w):
            px(out, x + xx + (h * sk) // 2, y + h, (40, 38, 34))  # shadow under the sheet
    return out


def f_open_book():
    out = blank()
    for y in range(6, 12):
        for x in range(3, 13):
            c = (210, 200, 172) if x != 7 and x != 8 else (160, 150, 128)
            if y == 11: c = (128, 36, 36)                          # cover peeking
            px(out, x, y, c)
    for y in (7, 9):
        for x in (4, 5, 6, 9, 10, 11):
            if (x + y) % 3: px(out, x, y, (110, 96, 80))           # writing
    return outline(out)


def f_burned_books():
    """two charred books with glowing edges on a heap of ash"""
    out = blank()
    rnd = random.Random(5)
    for y in range(10, 16):                                       # ash heap
        for x in range(1, 15):
            if ((x - 7.5) / 7) ** 2 + ((y - 14) / 3.5) ** 2 <= 1:
                px(out, x, y, rnd.choice([(70, 68, 64), (92, 90, 84), (56, 54, 52), (110, 108, 100)]))
    for (bx, by) in ((2, 8), (8, 7)):                             # books: charred cover, burnt page edge
        for y in range(4):
            for x in range(6):
                c = (40, 30, 28) if y < 3 else (30, 22, 20)
                if y == 0 and x > 0: c = (64, 40, 32)
                if x == 5: c = (150, 130, 100) if y < 3 else (110, 90, 70)    # page edge
                px(out, bx + x, by + y, noisy(c, rnd, 4))
        px(out, bx + 5, by, (220, 110, 40)); px(out, bx + 5, by + 1, (180, 70, 30))   # embers
    px(out, 6, 12, (230, 120, 40))
    return out


def f_food_scraps():
    out = blank()
    paste(out, item(433).crop((3, 4, 13, 11)).rotate(30), 1, 6)
    for x, y in ((10, 12), (12, 11), (11, 13)):
        px(out, x, y, (214, 205, 180))
    return out


def f_chains():
    out = blank()
    for i in range(12):
        x, y = 2 + i, 8 + int(2.5 * ((i / 11.0 - 0.5) ** 2) * 4)
        c = IRON[4] if i % 2 else IRON[2]
        px(out, x, y, c)
        if i % 2: px(out, x, y - 1, IRON[3])
    return outline(out)


def f_shackles():
    out = blank()
    for cx in (5, 11):
        for a in range(12):
            import math
            x = cx + round(2.2 * math.cos(a * math.pi / 6)); y = 10 + round(1.6 * math.sin(a * math.pi / 6))
            px(out, x, y, IRON[4] if y < 10 else IRON[2])
    for x in range(7, 10):
        px(out, x, 9 + (x % 2), IRON[3])
    return outline(out)


def f_ball_chain():
    out = blank()
    for y in range(7, 14):
        for x in range(7, 14):
            d = ((x - 10) ** 2 + (y - 10) ** 2)
            if d <= 10:
                c = IRON[2]
                if d <= 3 and x < 10 and y < 10: c = IRON[4]
                elif x + y > 21: c = IRON[1]
                px(out, x, y, c)
    for i in range(6):
        px(out, 1 + i, 13 - (i % 2), IRON[4] if i % 2 else IRON[3])
    return outline(out)


def f_cauldron_dry():
    """the alchemy pot with no liquid: the hollow inside is dark and dusty"""
    t = tile(PRI, 64)
    floor = tile(PRI, 0)
    t = replace(t, lambda p, x, y: (0, 0, 0, 0) if p == floor.getpixel((x, y)) else None)
    # transparent pixels not reachable from the border = the inside of the pot
    seen, stack = set(), [(x, y) for x in range(16) for y in (0, 15)] + [(x, y) for y in range(16) for x in (0, 15)]
    while stack:
        x, y = stack.pop()
        if (x, y) in seen or not (0 <= x < 16 and 0 <= y < 16) or t.getpixel((x, y))[3]:
            continue
        seen.add((x, y))
        stack += [(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)]
    for y in range(16):
        for x in range(16):
            if not t.getpixel((x, y))[3] and (x, y) not in seen:
                t.putpixel((x, y), (22, 19, 16, 255) if y < 8 else (36, 31, 26, 255))
    px(t, 7, 9, (70, 64, 44)); px(t, 9, 8, (64, 70, 44)); px(t, 6, 8, (54, 50, 40))
    return t


def torture_table():
    """the game's own 2-part table from the prison quest (upper tile 0, lower tile 16)"""
    return tile(PQ, 0), tile(PQ, 16)


# ---------------------------------------------------------------- the "searchable" glint (4 points)
def glint(phase=0):
    out = blank()
    c = 8
    L = 3 if phase == 0 else 2
    col = (255, 250, 210)
    for i in range(1, L + 1):
        a = 255 - i * 55
        for x, y in ((c + i, c), (c - i, c), (c, c + i), (c, c - i)):
            out.putpixel((x, y), col + (a,))
    out.putpixel((c, c), (255, 255, 255, 255))
    return out


# ---------------------------------------------------------------- item icons (inventory style, not envified)
def whetstone():
    s = item(336)
    ochre = [(70, 46, 14), (118, 82, 26), (160, 116, 40), (196, 150, 62), (224, 186, 98)]
    s = replace(s, lambda p, x, y: None if not p[3] or p[:3] == (0, 0, 0) else ((0, 0, 0, 0) if False else None))
    rnd = random.Random(3)
    body = replace(s, lambda p, x, y: (40, 40, 40, 255) if p[3] and p[0] > 150 and p[2] < 90 else None)
    body = remap(body, ochre)
    rune = [(x, y) for y in range(16) for x in range(16) if s.getpixel((x, y))[3] and s.getpixel((x, y))[0] > 150 and s.getpixel((x, y))[2] < 90]
    for x, y in rune:
        body.putpixel((x, y), ochre[2] + (255,))
    for x, y in ((5, 7), (9, 6), (7, 10), (11, 9), (6, 9)):         # little holes
        if body.getpixel((x, y))[3] and body.getpixel((x, y))[:3] != (0, 0, 0):
            body.putpixel((x, y), (70, 46, 14, 255))
            if body.getpixel((x + 1, y + 1))[3]:
                body.putpixel((x + 1, y + 1), (224, 186, 98, 255))
    return body


def polish_cream():
    j = item(486)
    cream = [(96, 70, 40), (150, 120, 80), (214, 196, 150), (238, 226, 190), (252, 246, 224)]
    return remap(j, cream)


# ---------------------------------------------------------------- sheet + mock-up
def env(img, seed):
    return contact(envify(img, seed=seed))


def main(out_dir):
    os.makedirs(out_dir, exist_ok=True)
    font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 14)
    Z = 4
    W, H = 18, 13
    tiles = PRI
    img = blank(W * 16, H * 16)
    over = blank(W * 16, H * 16)        # lado B layer
    for y in range(H):
        for x in range(W):
            if y <= 1:
                img.alpha_composite(tile(tiles, 48), (x * 16, y * 16))
            else:
                img.alpha_composite(tile(tiles, 0), (x * 16, y * 16))
    for y in range(2, H):
        for x in (0, W - 1):
            img.alpha_composite(Image.new('RGBA', (16, 16), (0, 0, 0, 255)), (x * 16, y * 16))

    def put(fn_img, x, y, seed=1, layer=None, e=True):
        im = env(fn_img, seed) if e else fn_img
        (layer or img).alpha_composite(im, (x * 16, y * 16))

    # wall (row 1 is the wall face just above the floor)
    put(wall_shelf('L', on_shelf_potion), 2, 1, 11); put(wall_shelf('R', on_shelf_candle), 3, 1, 12)
    put(wall_crack(), 5, 1, 13, e=False)
    put(wall_hooks(), 7, 1, 14)
    put(wall_hole(1), 9, 1, 15, e=False)
    put(wall_shelf('L', on_shelf_paper), 11, 1, 16); put(wall_shelf('R', on_shelf_skull), 12, 1, 17)
    put(wall_tap(), 14, 1, 18)
    put(wall_crack(), 16, 0, 19, e=False)
    put(wall_hole(0), 1, 0, 20, e=False)

    # long table 2x6 with benches
    for i in range(6):
        part = 'L' if i == 0 else 'R' if i == 5 else 'M'
        put(bench_piece(part), 2 + i, 3, 30 + i)
        put(table_piece('far', part), 2 + i, 4, 40 + i)
        put(table_piece('near', part), 2 + i, 5, 50 + i)
        put(bench_piece(part), 2 + i, 6, 60 + i)
    for (x, y, f) in ((2, 4, t_cup), (3, 5, t_plate), (4, 4, t_cutlery), (5, 5, t_gauze), (6, 4, t_bottle), (7, 5, t_cloth), (3, 4, t_cutlery), (6, 5, t_plate)):
        put(f(), x, y, 70 + x * 3 + y)

    # torturer's table and its chains
    up, lo = torture_table()
    img.alpha_composite(up, (11 * 16, 4 * 16)); img.alpha_composite(lo, (11 * 16, 5 * 16))
    put(f_shackles(), 12, 5, 80); put(f_chains(), 10, 6, 81); put(f_ball_chain(), 13, 6, 82)

    # floor clutter
    put(f_papers(), 2, 9, 90); put(f_open_book(), 3, 10, 91); put(f_burned_books(), 4, 9, 92, e=False)
    put(f_food_scraps(), 8, 7, 93); put(f_cauldron_dry(), 15, 9, 94, e=False)
    put(finish(barrel)[0], 15, 4, e=False); put(finish(crate_wood)[0], 16, 4, e=False)
    put(finish(bones_pile)[0], 9, 10, e=False)
    put(finish(crate_stone)[0], 16, 11, e=False)
    for gx, gy in ((16, 4), (9, 10), (16, 11)):                   # searchable glint
        img.alpha_composite(glint(), (gx * 16 + 4, gy * 16 - 4))

    # hero sitting at the table
    img.alpha_composite(hero(), (4 * 16, 6 * 16))
    img.alpha_composite(over)
    room_img = img.resize((W * 16 * Z, H * 16 * Z), Image.NEAREST)

    # sheet of the separate pieces (at 5x)
    pieces = [('mesa L/M/R (fundo)', [table_piece('far', p) for p in 'LMR']),
              ('mesa L/M/R (frente)', [table_piece('near', p) for p in 'LMR']),
              ('banco L/M/R', [bench_piece(p) for p in 'LMR']),
              ('sobre a mesa', [f() for f in TABLE_THINGS]),
              ('parede', [wall_shelf('L', on_shelf_potion), wall_shelf('R', on_shelf_candle), wall_crack(), wall_hole(0),
                          wall_hole(1), wall_hole(2), wall_hooks(), wall_tap()]),
              ('chão', [f_papers(), f_open_book(), f_burned_books(), f_food_scraps(), f_chains(), f_shackles(),
                        f_ball_chain(), f_cauldron_dry()])]
    S = 5
    sheet = Image.new('RGBA', (8 * 16 * S + 260, len(pieces) * (16 * S + 10) + 140), (34, 32, 40, 255))
    d = ImageDraw.Draw(sheet)
    y = 8
    for name, imgs in pieces:
        d.text((8, y + 30), name, fill=(240, 220, 140), font=font)
        for k, im in enumerate(imgs):
            base = tile(PRI, 48 if name == 'parede' else 0).copy()
            e = name not in ('parede',) or k in (0, 1, 6, 7)
            base.alpha_composite(env(im, k + y) if e and im is not None else im)
            sheet.alpha_composite(base.resize((16 * S, 16 * S), Image.NEAREST), (250 + k * (16 * S + 2), y))
        y += 16 * S + 10
    d.text((8, y + 40), 'ícones: pedra de amolar / creme de polir', fill=(240, 220, 140), font=font)
    for k, ic in enumerate((whetstone(), polish_cream())):
        bg = Image.new('RGBA', (16, 16), (60, 56, 70, 255)); bg.alpha_composite(ic)
        sheet.alpha_composite(bg.resize((16 * S, 16 * S), Image.NEAREST), (250 + k * (16 * S + 2), y))
    sheet.save(os.path.join(out_dir, 'props3_pecas.png'))
    room_img.save(os.path.join(out_dir, 'props3_salao.png'))


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else '.')
