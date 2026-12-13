"""973b: placeholder DSPD title logo in the style of the original stone letters, into interfaces/banners_dspd.png.
DREAD / (flame) AND (flame) / STARVATION / PIXEL DUNGEON (small), the same in portrait and landscape.
Layout: logo at 0,0, glow layer beside it. Prints the frame and where AND is (for the flames in TitleScene).
Usage: python3 make_logo973b.py <spd-src root> [preview.png]"""
import sys, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
root = sys.argv[1]
FONT = root + '/tools/fonts/GrenzeGotisch.ttf'   # 973b: gothic, SIL Open Font License (tools/fonts/GrenzeGotisch-OFL.txt)
WEIGHT = 800
random.seed(9731)

FILL = (132, 142, 111); HI1 = (212, 219, 200); HI2 = (177, 186, 162); LO = (70, 78, 53)
RIGHT = (88, 95, 70); LEFT = (123, 132, 101); OUT = (15, 20, 8)
NOISE = [(131, 141, 110), (126, 136, 106), (116, 126, 96), (132, 142, 111), (132, 142, 111)]
CRACK = [(101, 110, 83), (83, 93, 66)]; MOSS = [(96, 122, 62), (78, 104, 52)]

def font(size):
    f = ImageFont.truetype(FONT, size)
    try: f.set_variation_by_axes([WEIGHT])
    except Exception: pass
    return f

def word(t, size, bold=1, track=1):
    """letter by letter, with a little extra room so the thick letters do not merge"""
    if track:
        ims = [word(c, size, bold, 0) if c != ' ' else Image.new('L', (size // 3, 1), 0) for c in t]
        f = font(size)
        top = min(f.getbbox(c)[1] for c in t if c != ' ')
        hgt = max(f.getbbox(c)[3] for c in t if c != ' ') - top + 2
        w = sum(i.width for i in ims) + track * (len(ims) - 1)
        out = Image.new('L', (w, hgt), 0); x = 0
        for c, i in zip(t, ims):
            if c != ' ': out.paste(i, (x, f.getbbox(c)[1] - top))
            x += i.width + track
        return out.crop(out.getbbox())
    f = font(size)
    bb = f.getbbox(t)
    im = Image.new('L', (bb[2] - bb[0] + 4 + bold, bb[3] - bb[1] + 4), 0)
    d = ImageDraw.Draw(im); d.fontmode = '1'
    d.text((2 - bb[0], 2 - bb[1]), t, 255, font=f)
    for _ in range(bold):   # thicker strokes, like the original
        im = ImageChops.lighter(im, ImageChops.offset(im, 1, 0))
    return im.crop(im.getbbox())

def shade(mask):
    w, h = mask.size
    m = mask.load()
    inside = lambda x, y: 0 <= x < w and 0 <= y < h and m[x, y] > 0
    out = Image.new('RGBA', (w, h), (0, 0, 0, 0)); p = out.load()
    for y in range(h):
        for x in range(w):
            if not m[x, y]: continue
            if not inside(x, y - 1): c = HI1
            elif not inside(x, y - 2): c = HI2
            elif not inside(x, y + 1): c = LO
            elif not inside(x + 1, y): c = RIGHT
            elif not inside(x - 1, y): c = LEFT
            else:
                c = random.choice(NOISE)
                if random.random() < 0.035: c = random.choice(MOSS)
            p[x, y] = c + (255,)
    # a few cracks: short diagonal runs inside the letters
    for _ in range(max(1, w * h // 260)):
        x, y = random.randrange(w), random.randrange(h)
        dx = random.choice((-1, 1))
        for _ in range(random.randint(2, 4)):
            if inside(x, y) and inside(x, y - 1) and inside(x, y + 1) and inside(x - 1, y) and inside(x + 1, y):
                p[x, y] = random.choice(CRACK) + (255,)
            x += dx; y += 1
    return out

def compose(w, h, parts):
    """parts: [(mask, x, y)] -> (logo RGBA, union mask)"""
    union = Image.new('L', (w, h), 0)
    for mk, x, y in parts: union.paste(255, (x, y), mk)
    edge = union.filter(ImageFilter.MaxFilter(3))
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    shadow = Image.new('L', (w, h), 0); shadow.paste(edge, (0, 2))
    img.paste((0, 0, 0, 209), (0, 0), shadow)
    img.paste(OUT + (255,), (0, 0), edge)
    for mk, x, y in parts:
        layer = Image.new('RGBA', (w, h), (0, 0, 0, 0)); layer.paste(shade(mk), (x, y), mk)
        img.alpha_composite(layer)
    # loose debris around, like the original
    for _ in range(14):
        x, y = random.randrange(w), random.randrange(h)
        if not edge.getpixel((x, y)) and x + 1 < w and y + 1 < h:
            img.putpixel((x, y), (15, 20, 8, 230))
            if random.random() < .4: img.putpixel((x + 1, y), (15, 20, 8, 230))
    return img, union

def glow(union):
    g = union.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(1.5))
    out = Image.new('RGBA', union.size, (120, 84, 170, 0))
    out.putalpha(g.point(lambda v: int(v * 0.55)))
    return out

# the portrait screen can be only 135 px wide: fit STARVATION in it
BIG = 32
while word('Starvation', BIG, 0).width > 125: BIG -= 1
SMALL = max(12, BIG * 9 // 20)
dread, and_, starv = word('Dread', BIG, 0), word('and', BIG - 4, 0), word('Starvation', BIG, 0)
pixel = word('Pixel Dungeon', SMALL, 0)
GAP = 2

PW = max(dread.width, and_.width, starv.width, pixel.width) + 8
PH = 4 + dread.height + GAP + and_.height + GAP + starv.height + GAP + 2 + pixel.height + 6
y = 4; parts = []
parts.append((dread, (PW - dread.width) // 2, y)); y += dread.height + GAP
and_x, and_y = (PW - and_.width) // 2, y
parts.append((and_, and_x, y)); y += and_.height + GAP
parts.append((starv, (PW - starv.width) // 2, y)); y += starv.height + GAP + 2
parts.append((pixel, (PW - pixel.width) // 2, y))
port, pu = compose(PW, PH, parts)

sheet = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
sheet.paste(port, (0, 0)); sheet.paste(glow(pu), (PW, 0))
sheet.save(root + '/core/src/main/assets/interfaces/banners_dspd.png')
print('BIG', BIG, 'LOGO', PW, PH, 'AND x', and_x, and_x + and_.width, 'y', and_y, and_y + and_.height)
if len(sys.argv) > 2:
    prev = Image.new('RGBA', (PW + 10, PH + 10), (24, 20, 28, 255))
    prev.alpha_composite(port, (5, 5))
    prev.resize((prev.width * 4, prev.height * 4), Image.NEAREST).save(sys.argv[2])
