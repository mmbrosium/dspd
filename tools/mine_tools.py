# seshpd 955b: blacksmith mine items, redone on top of the game's own sprites (SESHPD+84..87)
#  84 luva mágica (base: luvas + manopla)   85 bolsa purificadora (base: odre, espelhado e mais escuro)
#  86 estilhaços (base: cristais exóticos, verde e azul, com pó)   87 nó de fungo (paleta do cogumelo gigante)
# Outline like the game's items: black at alpha 102, never solid black.
from PIL import Image
import colorsys
PATH = 'core/src/main/assets/sprites/items.png'
S = '/tmp/claude-0/-home-user-seshpd/6713a61a-be9e-5923-b07a-58f13bd54220/scratchpad/'
im = Image.open(PATH).convert('RGBA')
SH = (0, 0, 0, 102)

def crop(i):
    x, y = (i % 16) * 16, (i // 16) * 16
    return im.crop((x, y, x + 16, y + 16))

def put(i, spr):
    x, y = (i % 16) * 16, (i // 16) * 16
    for a in range(16):
        for b in range(16):
            im.putpixel((x + a, y + b), spr.getpixel((a, b)))

def lum(c): return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]

def ramp_map(c, lo, hi, ramp):
    t = (lum(c) - lo) / max(1, hi - lo)
    return ramp[max(0, min(len(ramp) - 1, int(round(t * (len(ramp) - 1)))))]

def outline(spr):
    """black-at-102 shadow around every solid pixel (4-neighbours)"""
    out = spr.copy()
    for x in range(16):
        for y in range(16):
            if spr.getpixel((x, y))[3] != 0: continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < 16 and 0 <= ny < 16 and spr.getpixel((nx, ny))[3] == 255:
                    out.putpixel((x, y), SH); break
    return out

def solid_only(spr):
    o = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(16):
        for y in range(16):
            p = spr.getpixel((x, y))
            if p[3] == 255: o.putpixel((x, y), p)
    return o

# ---- 84 luva mágica: shape of the leather gloves, cuff of the stone gauntlet, dark blue leather + gold + rune
gl = solid_only(crop(98)); ga = solid_only(crop(133))
LEATHER = [(30, 34, 74), (44, 52, 108), (62, 76, 146), (92, 110, 186), (140, 160, 222)]
GOLD = [(120, 84, 20), (176, 132, 40), (226, 186, 74)]
vals = [lum(gl.getpixel((x, y))) for x in range(16) for y in range(16) if gl.getpixel((x, y))[3]]
lo, hi = min(vals), max(vals)
glove = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
ys = [y for x in range(16) for y in range(16) if gl.getpixel((x, y))[3]]
bottom = max(ys)
for x in range(16):
    for y in range(16):
        p = gl.getpixel((x, y))
        if not p[3]: continue
        if y >= bottom - 2:                      # cuff, like the gauntlet's band
            c = ramp_map(p, lo, hi, GOLD)
        elif lum(p) > hi - 10:                   # knuckle highlights: light leather (a couple glow, below)
            c = LEATHER[3]
        else:
            c = ramp_map(p, lo, hi, LEATHER)
        glove.putpixel((x, y), c + (255,))
# two stitches on the knuckles glow
tops = sorted([(y, x) for x in range(16) for y in range(16) if glove.getpixel((x, y)) == LEATHER[3] + (255,)])[:2]
for (y, x) in tops: glove.putpixel((x, y), (160, 236, 252, 255))
# a small rune on the back of the hand
cx = sum(x for x in range(16) for y in range(16) if glove.getpixel((x, y))[3]) // max(1, sum(1 for x in range(16) for y in range(16) if glove.getpixel((x, y))[3]))
for (dx, dy) in ((0, 0), (0, 1), (-1, 1), (1, 1)):
    yy = bottom - 6 + dy
    if glove.getpixel((cx + dx, yy))[3]: glove.putpixel((cx + dx, yy), (120, 220, 250, 255))
glove.putpixel((cx, bottom - 6), (220, 250, 255, 255))
put(512 + 84, outline(glove))

# ---- 85 bolsa purificadora: waterskin mirrored, darker, cord kept, green stone sewn on
ws = solid_only(crop(480)).transpose(Image.FLIP_LEFT_RIGHT)
bag = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
cells = []
for x in range(16):
    for y in range(16):
        p = ws.getpixel((x, y))
        if not p[3]: continue
        r, g, b = p[:3]
        if r > 140 and g < 60:                   # red cord: darker red
            c = (int(r * 0.7), int(g * 0.7), int(b * 0.7))
        else:                                    # leather: darker, a bit greyer
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            rr, gg, bb = colorsys.hls_to_rgb(h, l * 0.78, s * 0.75)
            c = (int(rr * 255), int(gg * 255), int(bb * 255))
            cells.append((x, y))
        bag.putpixel((x, y), c + (255,))
mx = sorted(cells)[len(cells) // 2][0]
my = sorted(y for (x, y) in cells)[len(cells) * 2 // 3]
for (dx, dy, c) in ((0, 0, (120, 230, 150)), (1, 0, (60, 170, 100)), (0, 1, (60, 170, 100)), (1, 1, (30, 110, 66))):
    if bag.getpixel((mx + dx, my + dy))[3]: bag.putpixel((mx + dx, my + dy), c + (255,))
put(512 + 85, outline(bag))

# ---- 86 estilhaços: two tiny crystals (green, blue) in the exotic-crystal style + dust
GREEN = [(24, 110, 60), (44, 170, 84), (110, 226, 130), (220, 255, 226)]
BLUE = [(30, 70, 160), (54, 120, 220), (120, 184, 250), (226, 244, 255)]
sh = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
def crystal(ox, oy, R, rows):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': sh.putpixel((ox + x, oy + y), R[int(ch)] + (255,))
crystal(3, 3, GREEN, [".3.", "322", "221", "210", "21.", ".0."])
crystal(9, 6, BLUE, [".3.", "321", "211", "10.", ".0."])
for (x, y, c) in ((6, 10, GREEN[2]), (4, 12, GREEN[1]), (12, 12, BLUE[2]), (9, 13, BLUE[1])):
    sh.putpixel((x, y), c + (255,))
put(512 + 86, outline(sh))

# ---- 87 nó de fungo: a swollen knot of mycelium in the fungal core's colours, roots underneath
CAP = [(94, 93, 54), (140, 155, 82), (185, 214, 97), (222, 240, 150)]
SPOT = (79, 131, 62)
ROOT = [(120, 104, 80), (176, 160, 124), (214, 204, 170)]
nd = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
rows = [
    "....1221....",
    "..12233221..",
    ".1223332221.",
    ".12s22232s1.",
    "112222s22211",
    "01122222211.",
    ".001111100..",
]
for y, row in enumerate(rows):
    for x, ch in enumerate(row):
        if ch == '.': continue
        c = SPOT if ch == 's' else CAP[int(ch)]
        nd.putpixel((2 + x, 3 + y), c + (255,))
roots = [(5, 10, 1), (4, 11, 1), (3, 12, 0), (7, 10, 2), (7, 11, 1), (7, 12, 1), (8, 13, 0),
         (10, 10, 1), (11, 11, 1), (12, 12, 0), (6, 13, 0)]
for (x, y, k) in roots:
    nd.putpixel((x, y), ROOT[k] + (255,))
put(512 + 87, outline(nd))

im.save(PATH)
sheet = Image.new('RGBA', (16 * 8, 16), (90, 90, 90, 255))
for k, i in enumerate([84, 85, 86, 87]):
    sheet.alpha_composite(crop(512 + i), (k * 32, 0))
sheet.resize((sheet.width * 6, sheet.height * 6), Image.NEAREST).save(S + 'minetools2.png')
