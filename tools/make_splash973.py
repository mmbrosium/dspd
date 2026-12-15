"""973d: placeholder splash screens for DSPD (Pavor): 5 regions + 5 bosses, 800x450 jpg in splashes/dspd/.
Each is plainly a placeholder: dark scene colours, the name in the logo's gothic font, 'arte provisória'.
Bosses show their own game sprite, enlarged. Usage: python3 make_splash973.py <spd-src root>"""
import sys, math, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter
root = sys.argv[1]
OUT = root + '/core/src/main/assets/splashes/dspd/'
FONT = root + '/tools/fonts/GrenzeGotisch.ttf'
W, H = 800, 450

def font(size, weight=800):
    f = ImageFont.truetype(FONT, size)
    try: f.set_variation_by_axes([weight])
    except Exception: pass
    return f

def scene(top, bottom, seed):
    rnd = random.Random(seed)
    im = Image.new('RGB', (W, H)); px = im.load()
    for y in range(H):
        t = y / H
        c = tuple(int(top[i] * (1 - t) + bottom[i] * t) for i in range(3))
        for x in range(W):
            d = math.hypot((x - W / 2) / (W / 2), (y - H / 2) / (H / 2))
            v = max(0.15, 1 - 0.75 * d * d)
            n = rnd.randint(-5, 5)
            px[x, y] = tuple(max(0, min(255, int(ch * v) + n)) for ch in c)
    # chunky stone blocks in the dark, so it reads as a place
    d = ImageDraw.Draw(im)
    for _ in range(40):
        bx, by = rnd.randrange(W), rnd.randrange(H)
        bw, bh = rnd.randint(30, 90), rnd.randint(16, 40)
        col = tuple(max(0, int(c * 0.6)) for c in bottom)
        d.rectangle((bx, by, bx + bw, by + bh), outline=col)
    return im

def label(im, title, sub):
    d = ImageDraw.Draw(im)
    f = font(64)
    bb = d.textbbox((0, 0), title, font=f)
    x = (W - (bb[2] - bb[0])) // 2; y = H - 150
    d.text((x + 3, y + 4), title, (0, 0, 0), font=f)
    d.text((x, y), title, (196, 204, 178), font=f)
    fs = font(24, 500)
    bb = d.textbbox((0, 0), sub, font=fs)
    d.text(((W - (bb[2] - bb[0])) // 2, y + 76), sub, (150, 128, 186), font=fs)

def flame_glow(im, cx, cy, r, col):
    g = Image.new('L', (W, H), 0)
    ImageDraw.Draw(g).ellipse((cx - r, cy - r, cx + r, cy + r), fill=120)
    g = g.filter(ImageFilter.GaussianBlur(r / 2))
    im.paste(Image.new('RGB', (W, H), col), (0, 0), g)

REGIONS = [
    ('sewers', 'Os Esgotos', (22, 34, 26), (10, 18, 14)),
    ('prison', 'A Prisão', (30, 30, 36), (12, 12, 16)),
    ('caves', 'As Cavernas', (44, 30, 20), (18, 12, 8)),
    ('city', 'A Cidade Anã', (40, 34, 30), (16, 12, 12)),
    ('halls', 'Os Salões', (46, 14, 18), (16, 4, 8)),
]
for i, (key, name, top, bot) in enumerate(REGIONS):
    im = scene(top, bot, i)
    flame_glow(im, W // 2, 150, 90, (70, 50, 96))
    label(im, name, 'arte provisória · DSPD')
    im.save(OUT + key + '.jpg', quality=90)

BOSSES = [  # file, sprite, frame w, h, name, region colours
    ('goo', 'goo.png', 20, 14, 'Goo', REGIONS[0]),
    ('tengu', 'tengu.png', 14, 16, 'Tengu', REGIONS[1]),
    ('dm300', 'dm300.png', 25, 22, 'DM-300', REGIONS[2]),
    ('king', 'king.png', 16, 16, 'O Rei dos Anões', REGIONS[3]),
    ('yog', 'yog.png', 20, 19, 'Yog-Dzewa', REGIONS[4]),
]
for i, (key, spr, fw, fh, name, reg) in enumerate(BOSSES):
    im = scene(reg[2], reg[3], 10 + i)
    flame_glow(im, W // 2, 170, 150, (60, 20, 40))
    sheet = Image.open(root + '/core/src/main/assets/sprites/' + spr).convert('RGBA')
    fr = sheet.crop((0, 0, fw, fh))
    k = min(200 // fh, 300 // fw)
    big = fr.resize((fw * k, fh * k), Image.NEAREST)
    shadow = Image.new('RGBA', big.size, (0, 0, 0, 160)); shadow.putalpha(big.split()[3].point(lambda a: 160 if a else 0))
    bx, by = (W - big.width) // 2, 250 - big.height
    im.paste(shadow, (bx + 10, by + 10), shadow)
    im.paste(big, (bx, by), big)
    label(im, name, 'arte provisória · DSPD')
    im.save(OUT + 'boss_' + key + '.jpg', quality=90)
print('ok')
