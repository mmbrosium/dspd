#!/usr/bin/env python3
"""seshpd - props for the themed rooms, composed ONLY from the game's original art
(crop / recolor / recombine). Run from the repo root:

    python3 tools/props.py <out_dir>

Writes <out_dir>/props_sheet.png (showcase, 4x) and <out_dir>/seshpd_props.png (16 px tiles, 2 rows:
row 0 = ground part ("lado A"), row 1 = upper part drawn over characters ("lado B", empty if the prop is short).
"""
import sys, os
from PIL import Image, ImageDraw

A = 'core/src/main/assets/'
ITEMS = Image.open(A + 'sprites/items.png').convert('RGBA')
SEW = Image.open(A + 'environment/tiles_sewers.png').convert('RGBA')
PRI = Image.open(A + 'environment/tiles_prison.png').convert('RGBA')
CARPET = Image.open(A + 'environment/custom_tiles/carpet.png').convert('RGBA')
PQ = Image.open(A + 'environment/custom_tiles/prison_quest.png').convert('RGBA')


def tile(img, i, cols=16):
    return img.crop(((i % cols) * 16, (i // cols) * 16, (i % cols) * 16 + 16, (i // cols) * 16 + 16))


def item(i):
    return tile(ITEMS, i)


def blank(w=16, h=16):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def ramp_of(img, skip_black=True):
    """the distinct colors of an image, dark to light"""
    cols = set()
    for y in range(img.height):
        for x in range(img.width):
            p = img.getpixel((x, y))
            if p[3] and not (skip_black and p[:3] == (0, 0, 0)):
                cols.add(p[:3])
    return sorted(cols, key=lum)


def remap(img, ramp, keep_black=True):
    """recolor by brightness rank onto another ramp (how the game makes its recolored variants)"""
    src = ramp_of(img)
    out = img.copy()
    if not src:
        return out
    lo, hi = lum(src[0]), lum(src[-1])
    for y in range(img.height):
        for x in range(img.width):
            p = img.getpixel((x, y))
            if not p[3] or (keep_black and p[:3] == (0, 0, 0)):
                continue
            t = 0 if hi == lo else (lum(p) - lo) / (hi - lo)
            c = ramp[min(len(ramp) - 1, int(round(t * (len(ramp) - 1))))]
            out.putpixel((x, y), c + (p[3],))
    return out


def replace(img, fn):
    out = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            p = img.getpixel((x, y))
            q = fn(p, x, y)
            if q is not None:
                out.putpixel((x, y), q)
    return out


def paste(dst, src, x, y):
    dst.alpha_composite(src, (x, y))
    return dst


def outline(img, col=(0, 0, 0, 255)):
    """1px black outline around opaque pixels (game style)"""
    out = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < img.width and 0 <= ny < img.height and img.getpixel((nx, ny))[3] and img.getpixel((nx, ny))[:3] != (0, 0, 0):
                    out.putpixel((x, y), col)
                    break
    return out


def shadow(img, alpha=90):
    """soft contact shadow under the prop, like the statues/barrels sit on the floor"""
    sh = blank(img.width, img.height)
    bottom = {}
    for x in range(img.width):
        for y in range(img.height - 1, -1, -1):
            if img.getpixel((x, y))[3]:
                bottom[x] = y
                break
    for x, y in bottom.items():
        if y + 1 < img.height:
            sh.putpixel((x, y + 1), (0, 0, 0, alpha))
    sh.alpha_composite(img)
    return sh


def flipx(img):
    return img.transpose(Image.FLIP_LEFT_RIGHT)


def rot(img, deg):
    return img.rotate(deg, resample=Image.NEAREST, expand=False)



# ---------------------------------------------------------------- "environment" look
# Rules taken from the original scenery tiles (barrel, statue, cage, bookshelf):
#  - no pure black outline: edges are a dark shade of the object's own colour; only the foot touches near-black
#  - low values (nothing brighter than ~200), a bit less saturation than inventory items
#  - per-pixel texture noise (originals have 60-80 tones per tile)
#  - light from above: top brighter, base darker; soft contact shadow on the floor
import colorsys, random


def envify(img, seed=1, sat=0.72, vlo=0.09, vhi=0.78):
    rnd = random.Random(seed)
    W, H = img.size
    px = img.load()
    ys = [y for y in range(H) for x in range(W) if px[x, y][3] == 255]
    if not ys:
        return img
    top, bot = min(ys), max(ys)
    out = img.copy()
    o = out.load()

    def solid(x, y):
        return 0 <= x < W and 0 <= y < H and px[x, y][3] == 255 and px[x, y][:3] != (0, 0, 0)

    for y in range(H):
        for x in range(W):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if (r, g, b) == (0, 0, 0) and a == 255:
                # player's rule (02/12): no thick black outline on scenery. The outer edge disappears (the object is
                # "bruto", like the hero sprite); lines inside the object become a darker shade of its own colour;
                # only the foot keeps a dark (not black) line so it sits on the floor.
                nb = [px[x + dx, y + dy] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if solid(x + dx, y + dy)]
                outer = any(not (0 <= x + dx < W and 0 <= y + dy < H) or px[x + dx, y + dy][3] == 0
                            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                foot = not solid(x, y + 1) and not solid(x, y + 2) and y > (top + bot) / 2
                if not nb:
                    o[x, y] = (0, 0, 0, 0)
                    continue
                ar = sum(c[0] for c in nb) / len(nb); ag = sum(c[1] for c in nb) / len(nb); ab = sum(c[2] for c in nb) / len(nb)
                hh, ss, vv = colorsys.rgb_to_hsv(ar / 255, ag / 255, ab / 255)
                if outer and not foot:
                    o[x, y] = (0, 0, 0, 0)
                    continue
                k = 0.45 if foot else 0.62
                rr, gg, bb = colorsys.hsv_to_rgb(hh, ss * 0.9, max(0.06, vv * k))
                o[x, y] = (int(rr * 255), int(gg * 255), int(bb * 255), 255)
                continue
            if a < 255:
                continue
            hh, ss, vv = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            t = (y - top) / max(1, bot - top)
            vv = vlo + vv * (vhi - vlo)
            vv *= 1.10 - 0.28 * t
            vv += rnd.uniform(-0.025, 0.025)
            ss *= sat
            if ss > 0.45:                  # strong colours stay dark, like the books on the original shelves
                vv = min(vv, 0.62 - 0.25 * (ss - 0.45))
            rr, gg, bb = colorsys.hsv_to_rgb(hh, ss, min(1, max(0, vv)))
            o[x, y] = (int(rr * 255), int(gg * 255), int(bb * 255), 255)
    return out


def contact(img, alpha=70):
    """soft shadow on the floor around the foot of the prop"""
    W, H = img.size
    px = img.load()
    xs = [x for y in range(H) for x in range(W) if px[x, y][3] == 255]
    ys = [y for y in range(H) for x in range(W) if px[x, y][3] == 255]
    if not xs:
        return img
    l, r, b = min(xs), max(xs), max(ys)
    sh = blank(W, H)
    cx, rx = (l + r) / 2, (r - l) / 2 + 1.5
    for y in range(max(0, b - 2), min(H, b + 2)):
        for x in range(W):
            if ((x - cx) / rx) ** 2 + ((y - b) / 2.0) ** 2 <= 1:
                sh.putpixel((x, y), (0, 0, 0, alpha))
    sh.alpha_composite(img)
    return sh


NATIVE = set()      # props that already are scenery art (barrel, bookcase): no envify


def native(fn):
    NATIVE.add(fn.__name__)
    return fn


def finish(fn):
    """run a prop and give it the environment look; returns (ground, upper)"""
    g, u = fn()
    tall = blank(16, 32)
    if u is not None:
        tall.alpha_composite(u, (0, 0))
    tall.alpha_composite(g, (0, 16))
    if getattr(fn, '__name__', '') not in NATIVE:
        tall = contact(envify(tall, seed=hash(getattr(fn, '__name__', 'x')) & 0xffff))
    return tall.crop((0, 16, 16, 32)), (tall.crop((0, 0, 16, 16)) if u is not None else None)


# ---------------------------------------------------------------- palettes taken from the game
BARREL_WOOD = [(30, 18, 8), (47, 31, 16), (66, 37, 9), (84, 55, 26), (104, 62, 21), (117, 79, 25), (126, 88, 34), (137, 99, 45)]
WOOD = [(0x3d, 0x22, 0x10), (100, 51, 21), (135, 71, 29), (141, 89, 45), (181, 125, 79)]          # chest wood
STONE = ramp_of(item(34))                                                                         # tomb stone
DARK_STONE = [(60, 60, 64), (82, 82, 88), (105, 105, 110), (130, 130, 134), (160, 160, 162)]
STRAW = ramp_of(tile(SEW, 65).crop((2, 2, 14, 14)))
CLOTH_GREY = [(58, 58, 66), (84, 84, 94), (112, 112, 122), (140, 140, 150)]
CLOTH_RED = [(80, 20, 14), (128, 30, 10), (160, 65, 13), (186, 76, 15)]                           # greatshield red

# clean plank board from the prison quest table (blood removed)
def plank_board():
    b = tile(PQ, 0)

    def unblood(p, x, y):
        r, g, bb, a = p
        if a and r - g > 30:   # red stains -> wood around them
            return (107, 85, 53, 255) if (x + y) % 3 else (118, 94, 59, 255)
        return None
    return replace(b, unblood)


BOARD = plank_board()


# ---------------------------------------------------------------- props (each returns (ground, upper))
@native
def barrel():
    """the sewers' own barrel (statue tile), lifted off its floor"""
    t = tile(SEW, 74)
    floor = tile(SEW, 0)
    return replace(t, lambda p, x, y: (0, 0, 0, 0) if p == floor.getpixel((x, y)) else None), None


def crate_wood(pal=None):
    """3/4 crate in the barrel's wood: a clear plank top face catching the light, front planks with
    corner posts, battens and one diagonal brace, nail heads. Only colours of the original barrel."""
    P = pal or BARREL_WOOD
    out = blank()
    o = out.load()
    L, R, T, F, B = 1, 14, 2, 7, 14        # left, right, top-face start, front start, bottom
    for y in range(T, B + 1):
        for x in range(L, R + 1):
            if y < F:                      # top face: planks run left-right, lit from above
                c = P[7] if (y - T) % 2 == 0 else P[6]
                if x in (L, R): c = P[5]
                if y == F - 1: c = P[5]
            else:                          # front face in shade, vertical planks
                c = P[4] if (x // 4) % 2 else P[3]
                if x in (5, 10): c = P[1]                          # seams
                if x in (L, L + 1, R - 1, R): c = P[2]             # corner posts
                if y in (F, B - 1): c = P[2]                       # battens
                bx = L + 2 + (B - 2 - y) * 9 // 5                  # diagonal brace
                if F < y < B - 1 and bx <= x <= bx + 1: c = P[5]
                if y == B: c = P[0]
            o[x, y] = c + (255,)
    for x, y in ((L, F), (R, F), (L, B - 1), (R, B - 1)):  # nails
        o[x, y] = (150, 146, 138, 255)
    return outline(out), None


def crate_stone():
    """same crate cut in stone: the prison statue's colours"""
    stone = [(46, 46, 41), (57, 56, 50), (70, 68, 61), (86, 82, 73), (105, 97, 81), (124, 115, 97), (161, 147, 117), (183, 167, 135)]
    return crate_wood(stone)


def chest_wood():
    return shadow(item(36)), None


def chest_stone():
    return shadow(remap(item(36), STONE)), None


def crate_food():
    """crate with the lid off: meat, berries and a steak poking out"""
    base, _ = crate_wood()
    out = base.copy()
    paste(out, Image.new('RGBA', (12, 2), (40, 24, 12, 255)), 2, 4)
    paste(out, item(432).crop((2, 3, 14, 11)), 0, -2)
    paste(out, item(433).crop((2, 3, 14, 10)), 5, -1)
    paste(out, item(442).crop((3, 3, 13, 12)), 8, -3)
    return out, None


def weapon_pile():
    """a low heap of swords lying on the floor (the item sprites squashed flat, crossed) with a round shield lying
    on top - a little mound, not things standing up"""
    def flat(i, flip=False, h=7):
        im = item(i)
        if flip: im = flipx(im)
        return im.resize((15, h), Image.NEAREST)
    out = blank()
    paste(out, flat(120, True), 0, 8)
    paste(out, flat(112), 1, 9)
    paste(out, flat(99, True, 6), 2, 7)
    paste(out, flat(128, False, 6), 0, 10)
    shield = item(115).crop((1, 1, 15, 15)).resize((9, 5), Image.NEAREST)
    paste(out, shield, 6, 8)
    return out, None


def shield_rack():
    """a pile of shields lying flat, stacked (was a standing rack: too big, per the player)"""
    out = blank()
    big = item(132).crop((0, 0, 16, 16)).resize((11, 6), Image.NEAREST)
    rnd = item(115).crop((1, 1, 15, 15)).resize((10, 5), Image.NEAREST)
    paste(out, big, 3, 10)
    paste(out, rnd, 1, 8)
    paste(out, flipx(big), 4, 6)
    return out, None


def table():
    """the plank board re-stained as wood: top seen from above, front edge, two legs"""
    out = blank()
    wood = remap(BOARD, WOOD[1:])
    paste(out, wood.crop((0, 2, 16, 11)), 0, 2)
    edge = Image.new('RGBA', (16, 2), WOOD[1] + (255,))
    paste(out, edge, 0, 11)
    for x in (1, 13):
        paste(out, Image.new('RGBA', (2, 3), WOOD[0] + (255,)), x, 13)
    return shadow(outline(out)), None


def table_set():
    """table with a steak and a lit candle on it"""
    t, _ = table()
    paste(t, item(433).crop((2, 3, 14, 11)), 1, 2)
    c = item(466).crop((2, 1, 10, 13)).crop((0, 2, 8, 12))
    paste(t, c, 8, -2)
    t.putpixel((11, 0), (255, 160, 40, 255))
    return t, None


def chair():
    out = blank()
    wood = remap(BOARD, WOOD[1:])
    paste(out, wood.crop((4, 1, 12, 8)), 4, 1)
    paste(out, wood.crop((2, 9, 14, 12)), 2, 8)
    paste(out, Image.new('RGBA', (12, 1), WOOD[0] + (255,)), 2, 11)
    for x in (3, 12):
        paste(out, Image.new('RGBA', (1, 3), WOOD[0] + (255,)), x, 12)
    return shadow(outline(out)), None


def straw_bed():
    """a mound of the floor straw (lighter on top, darker at the rim) with a rolled rag as pillow"""
    hay = tile(SEW, 65).crop((0, 2, 16, 14))
    hay = replace(hay, lambda p, x, y: (0, 0, 0, 0) if (x - 7.5) ** 2 / 64 + (y - 6) ** 2 / 30 > 1 else None)
    def shade(p, x, y):
        if not p[3]: return None
        k = 1.25 if y < 5 else (0.75 if y > 9 else 1.0)
        return tuple(min(255, int(c * k)) for c in p[:3]) + (255,)
    hay = replace(hay, shade)
    m = blank()
    paste(m, hay, 0, 3)
    rag = remap(item(176).crop((4, 2, 12, 6)), [(70, 66, 58), (96, 90, 80), (122, 116, 104), (146, 140, 126)])
    paste(m, outline(rag), 1, 3)
    return outline(m), None


def bed():
    """wooden bed, 2 tiles tall: the headboard sits on the upper layer (drawn over whoever stands behind).
    Blanket = the red carpet with its gold trim."""
    tall = blank(16, 32)
    wood = remap(BOARD, WOOD[1:])
    paste(tall, wood.crop((1, 2, 15, 12)), 1, 9)                         # headboard
    paste(tall, Image.new('RGBA', (16, 14), WOOD[1] + (255,)), 0, 17)     # frame
    pillow = Image.new('RGBA', (10, 4), (230, 228, 220, 255))
    paste(pillow, Image.new('RGBA', (10, 1), (190, 188, 180, 255)), 0, 3)
    paste(tall, pillow, 3, 17)
    blanket = CARPET.crop((112, 48, 128, 64)).crop((1, 2, 15, 12))
    paste(tall, blanket, 1, 21)
    for x in (0, 14):
        paste(tall, Image.new('RGBA', (2, 2), WOOD[0] + (255,)), x, 30)
    tall = shadow(outline(tall))
    return tall.crop((0, 16, 16, 32)), tall.crop((0, 0, 16, 16))


def stool():
    """the stone stool from the carpet sheet, red floor removed"""
    t = CARPET.crop((16, 80, 32, 96))
    t = replace(t, lambda p, x, y: (0, 0, 0, 0) if p[0] > 2 * p[1] + 20 or (p[0] < 50 and p[1] < 10) else None)
    return shadow(outline(t)), None


def bookcase(tiles):
    """the region's bookshelf wall tile as a free-standing case, 2 tiles tall with a wooden cap"""
    tall = blank(16, 32)
    body = tile(tiles, 50)
    paste(tall, body.crop((0, 3, 16, 16)), 0, 19)
    paste(tall, body.crop((0, 3, 16, 16)), 0, 7)
    cap = tile(tiles, 92).crop((0, 0, 16, 4))
    paste(tall, cap, 0, 4)
    tall = outline(tall, (30, 22, 14, 255))
    tall = contact(tall)
    return tall.crop((0, 16, 16, 32)), tall.crop((0, 0, 16, 16))


def potion_shelf():
    out = blank()
    for k, idx in enumerate((368, 371, 373)):
        p = item(idx).crop((3, 2, 13, 14))
        paste(out, p, k * 5 - 1, 1)
    board = BOARD.crop((0, 0, 16, 4))
    paste(out, outline(board), 0, 11)
    return shadow(out), None


def candles():
    """three of the game's (unlit) candles, different heights, with a small flame each"""
    out = blank()
    c = item(466).crop((2, 1, 10, 13))

    def lit(img, x, y):
        paste(out, img, x, y)
        fx = x + 3
        out.putpixel((fx, y - 1), (255, 235, 120, 255))
        out.putpixel((fx, y - 2), (255, 160, 40, 255))
    lit(c.crop((0, 0, 8, 12)), 4, 4)
    lit(c.crop((0, 3, 8, 12)), 0, 7)
    lit(c.crop((0, 5, 8, 12)), 8, 9)
    return shadow(out), None


def bones_pile():
    out = blank()
    paste(out, item(32), 0, 3)
    paste(out, item(492).crop((0, 0, 16, 11)), 2, 5)
    return out, None


def rat_nest():
    out = blank()
    hay = tile(SEW, 65).crop((0, 4, 16, 14))
    hay = replace(hay, lambda p, x, y: (0, 0, 0, 0) if (x - 8) ** 2 / 64 + (y - 5) ** 2 / 25 > 1 else None)
    paste(out, outline(hay), 0, 5)
    paste(out, item(492).crop((0, 0, 16, 11)), 1, 2)
    return out, None


def bucket():
    """latrine bucket: a small pail with the barrel's hoops and wood, murky water, rope handle"""
    P = BARREL_WOOD
    out = blank()
    o = out.load()
    for y in range(7, 15):                 # tapered body
        half = 5 if y < 11 else 4
        for x in range(8 - half, 8 + half):
            c = P[5] if (x % 3) else P[4]
            if x == 8 - half: c = P[3]
            if x == 8 + half - 1: c = P[2]
            if y in (8, 13): c = (70, 68, 64) if x % 2 else (90, 88, 82)   # iron hoops
            if y == 14: c = P[1]
            o[x, y] = c + (255,)
    for x in range(3, 13):                 # rim and dark water
        o[x, 6] = P[7] + (255,)
    for x in range(4, 12):
        o[x, 7] = (44, 52, 36, 255)
    o[6, 7] = (70, 80, 58, 255)
    for x, y in ((3, 5), (4, 3), (5, 2), (6, 2), (9, 2), (10, 2), (11, 3), (12, 5), (3, 4), (12, 4)):
        o[x, y] = (120, 104, 76, 255)
    return outline(out), None


@native
def bookcase_pri(): return bookcase(PRI)


@native
def bookcase_sew(): return bookcase(SEW)


PROPS = [
    ('Barril', barrel), ('Caixa', crate_wood), ('Caixa de pedra', crate_stone), ('Caixa c/ comida', crate_food),
    ('Baú', chest_wood), ('Baú de pedra', chest_stone), ('Pilha de armas', weapon_pile), ('Suporte de escudos', shield_rack),
    ('Mesa', table), ('Mesa posta', table_set), ('Cadeira', chair), ('Banco de pedra', stool), ('Cama de palha', straw_bed),
    ('Cama', bed), ('Estante (prisão)', bookcase_pri), ('Estante (esgoto)', bookcase_sew),
    ('Prateleira', potion_shelf), ('Velas', candles), ('Ossos', bones_pile), ('Toca de rato', rat_nest), ('Balde', bucket),
]


def main(out_dir):
    os.makedirs(out_dir, exist_ok=True)
    made = [(n, *finish(f)) for n, f in PROPS]

    # 16px sheet: row 0 ground, row 1 upper
    sheet = blank(16 * len(made), 32)
    for i, (n, g, u) in enumerate(made):
        sheet.alpha_composite(g, (i * 16, 0))
        if u is not None:
            sheet.alpha_composite(u, (i * 16, 16))
    sheet.save(os.path.join(out_dir, 'seshpd_props.png'))

    # showcase: each prop on sewers and prison floor, 4x
    Z, cols = 4, 5
    cw, ch = 2 * 16 * Z + 24, 32 * Z + 30
    rows = (len(made) + cols - 1) // cols
    show = Image.new('RGBA', (cols * cw + 8, rows * ch + 8), (34, 32, 40, 255))
    d = ImageDraw.Draw(show)
    from PIL import ImageFont
    try:
        font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 13)
    except OSError:
        font = None
    for i, (n, g, u) in enumerate(made):
        cx, cy = 8 + (i % cols) * cw, 8 + (i // cols) * ch
        for k, (tiles, wall) in enumerate(((SEW, 48), (PRI, 48))):
            cell = blank(16, 32)
            cell.alpha_composite(tile(tiles, wall), (0, 0))
            cell.alpha_composite(tile(tiles, 0), (0, 16))
            if u is not None:
                cell.alpha_composite(u, (0, 0))
            cell.alpha_composite(g, (0, 16))
            show.alpha_composite(cell.resize((16 * Z, 32 * Z), Image.NEAREST), (cx + k * (16 * Z + 6), cy))
        d.text((cx, cy + 32 * Z + 4), n, fill=(240, 220, 140), font=font)
    show.save(os.path.join(out_dir, 'props_sheet.png'))
    return made


def hero():
    w = Image.open(A + 'sprites/warrior.png').convert('RGBA').crop((0, 0, 12, 15))
    out = blank()
    out.alpha_composite(w, (2, 1))
    return out


def room(tiles, w, h, props, heroes, layered=True, Z=4, ghost=False, mobs=()):
    """mock-up of a room: walls on top, floor, ground parts, characters, then the upper parts (lado B).
    props: list of (x, y, prop_fn); heroes: list of (x, y)"""
    img = blank(w * 16, h * 16)
    made = {(x, y): finish(fn) for x, y, fn in props}
    for y in range(h):
        for x in range(w):
            if y == 0 or x == 0 or x == w - 1:
                img.alpha_composite(tile(tiles, 48 if y == 0 else 0), (x * 16, y * 16))
                if y > 0:
                    img.alpha_composite(Image.new('RGBA', (16, 16), (0, 0, 0, 255)), (x * 16, y * 16))
            else:
                img.alpha_composite(tile(tiles, 0), (x * 16, y * 16))
    for (x, y), (g, u) in sorted(made.items(), key=lambda k: k[0][1]):
        img.alpha_composite(g, (x * 16, y * 16))
        if u is not None and not layered:
            img.alpha_composite(u, (x * 16, (y - 1) * 16))
    for x, y in heroes:
        img.alpha_composite(hero(), (x * 16, y * 16))
    icons = Image.open(A + 'interfaces/icons.png').convert('RGBA')
    for x, y, icon in mobs:
        rat = Image.open(A + 'sprites/rat.png').convert('RGBA').crop((0, 0, 16, 15))
        img.alpha_composite(rat, (x * 16, y * 16 + 1))
        emo = icons.crop((16, 80, 24, 88)) if icon == '!' else icons.crop((24, 80, 32, 88))
        img.alpha_composite(emo, (x * 16 + 10, y * 16 - 6))
    if layered:
        for (x, y), (g, u) in made.items():
            if u is not None:
                if ghost and (x, y - 1) in heroes:     # visual only: we still see our hero
                    u = u.copy()
                    u.putalpha(u.getchannel('A').point(lambda a: a * 45 // 100))
                img.alpha_composite(u, (x * 16, (y - 1) * 16))
    return img.resize((w * 16 * Z, h * 16 * Z), Image.NEAREST)


def mockups(out_dir):
    from PIL import ImageFont
    try:
        font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 15)
    except OSError:
        font = None
    pr = [(1, 1, weapon_pile), (2, 1, shield_rack), (6, 1, bookcase_pri), (7, 1, bookcase_pri),
          (2, 3, table_set), (3, 3, table), (4, 3, table_set), (2, 4, chair), (3, 4, chair), (4, 4, chair),
          (7, 4, crate_wood), (7, 5, barrel), (1, 5, candles), (5, 2, bookcase_pri)]
    a = room(PRI, 9, 7, pr, [(5, 1), (6, 5)])
    sw = [(1, 1, barrel), (2, 1, barrel), (3, 1, crate_food), (6, 1, crate_wood), (7, 1, crate_stone),
          (1, 4, rat_nest), (2, 5, bones_pile), (5, 3, potion_shelf), (7, 5, bucket), (4, 5, straw_bed), (6, 4, bed)]
    b = room(SEW, 9, 7, sw, [(6, 3), (3, 3)])
    noz = room(PRI, 4, 4, [(2, 2, bookcase_pri)], [(2, 1)], layered=False, Z=6)
    yez = room(PRI, 4, 4, [(2, 2, bookcase_pri)], [(2, 1)], layered=True, Z=6)
    gho = room(PRI, 4, 4, [(2, 2, bookcase_pri)], [(2, 1)], layered=True, Z=6, ghost=True, mobs=[(1, 3, '?')])
    W = max(a.width + b.width + 40, 3 * noz.width + 80)
    H = max(a.height, b.height) + noz.height + 90
    out = Image.new('RGBA', (W, H), (34, 32, 40, 255))
    d = ImageDraw.Draw(out)
    out.alpha_composite(a, (10, 30)); d.text((10, 6), 'Prisão: refeitório / arsenal', fill=(240, 220, 140), font=font)
    out.alpha_composite(b, (30 + a.width, 30)); d.text((30 + a.width, 6), 'Esgoto: depósito / toca', fill=(240, 220, 140), font=font)
    y2 = 60 + max(a.height, b.height)
    out.alpha_composite(noz, (10, y2)); d.text((10, y2 - 24), 'Sem lado B (herói por cima da estante)', fill=(200, 200, 200), font=font)
    out.alpha_composite(yez, (40 + noz.width, y2)); d.text((40 + noz.width, y2 - 24), 'Com lado B', fill=(200, 200, 200), font=font)
    out.alpha_composite(gho, (70 + 2 * noz.width, y2)); d.text((70 + 2 * noz.width, y2 - 24), 'Escondido + transparência só visual', fill=(140, 230, 140), font=font)
    out.save(os.path.join(out_dir, 'props_rooms.png'))


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else '.')
    mockups(sys.argv[1] if len(sys.argv) > 1 else '.')
