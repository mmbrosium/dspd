"""973: placeholder DSPD title logo, drawn into interfaces/banners.png (title + glow, portrait and landscape).
'DREAD AND STARVATION' big, 'PIXEL DUNGEON' small. Usage: python3 make_logo973.py <spd-src root> [preview.png]"""
import sys, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
root = sys.argv[1]
FONT = root + '/core/src/main/assets/fonts/pixel_font.ttf'
random.seed(973)

def text_mask(lines, w, h, gap=2):
    """lines: [(text, px size)] -> 1-bit mask centred in w x h"""
    rendered = []
    for t, sz in lines:
        f = ImageFont.truetype(FONT, sz)
        bb = f.getbbox(t)
        im = Image.new('L', (bb[2] - bb[0] + 2, bb[3] - bb[1] + 2), 0)
        d = ImageDraw.Draw(im); d.fontmode = '1'
        d.text((1 - bb[0], 1 - bb[1]), t, 255, font=f)
        if im.width > w - 6:   # squeeze if it does not fit
            im = im.resize((w - 6, im.height), Image.NEAREST)
        rendered.append(im)
    total = sum(r.height for r in rendered) + gap * (len(rendered) - 1)
    m = Image.new('L', (w, h), 0)
    y = (h - total) // 2
    for r in rendered:
        m.paste(r, ((w - r.width) // 2, y)); y += r.height + gap
    return m.point(lambda v: 255 if v > 127 else 0)

def stone(mask, top=(150, 172, 120), bot=(62, 84, 46), red=False):
    w, h = mask.size
    out = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    px = out.load(); mk = mask.load()
    ys = [y for y in range(h) for x in range(w) if mk[x, y]]
    y0, y1 = (min(ys), max(ys)) if ys else (0, 1)
    for y in range(h):
        t = (y - y0) / max(1, y1 - y0)
        base = tuple(int(top[i] * (1 - t) + bot[i] * t) for i in range(3))
        for x in range(w):
            if mk[x, y]:
                n = random.choice((0, 0, 0, -18, 14))
                px[x, y] = tuple(max(0, min(255, c + n)) for c in base) + (255,)
    edge = mask.filter(ImageFilter.MaxFilter(3))
    outline = ImageChops.subtract(edge, mask)
    shadow = Image.new('L', (w, h), 0); shadow.paste(edge, (1, 2))
    res = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    res.paste((20, 14, 12, 200), (0, 0), shadow)
    res.paste((86, 18, 16, 255) if red else (24, 30, 20, 255), (0, 0), outline)
    res.alpha_composite(out)
    return res

def glow(mask):
    g = mask.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(1.2))
    out = Image.new('RGBA', mask.size, (190, 255, 140, 0))
    out.putalpha(g.point(lambda v: int(v * 0.8)))
    return out

def crop_mask(m):
    bb = m.getbbox(); return m.crop(bb)

def logo(w, h, big_lines, small, big_sz, small_sz):
    big = crop_mask(text_mask([(t, big_sz) for t in big_lines], w, h, gap=3))
    sm = crop_mask(text_mask([(small, small_sz)], w, h))
    gap = 4
    total = big.height + gap + sm.height
    y0 = (h - total) // 2
    bm = Image.new('L', (w, h), 0); bm.paste(big, ((w - big.width) // 2, y0))
    smm = Image.new('L', (w, h), 0); smm.paste(sm, ((w - sm.width) // 2, y0 + big.height + gap))
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    img.alpha_composite(stone(bm, red=True))
    img.alpha_composite(stone(smm, (200, 194, 164), (124, 116, 92)))
    return img, glow(ImageChops.lighter(bm, smm))

p = root + '/core/src/main/assets/interfaces/banners.png'
sheet = Image.open(p).convert('RGBA')
port, port_g = logo(139, 100, ['DREAD AND', 'STARVATION'], 'PIXEL DUNGEON', 24, 16)
land, land_g = logo(240, 57, ['DREAD AND STARVATION'], 'PIXEL DUNGEON', 24, 16)
clear = Image.new('RGBA', (139, 100), (0, 0, 0, 0))
for box, im in (((0, 0), port), ((139, 0), port_g), ((0, 100), land), ((240, 100), land_g)):
    sheet.paste(Image.new('RGBA', im.size, (0, 0, 0, 0)), box)
    sheet.paste(im, box)
sheet.save(p)
if len(sys.argv) > 2:
    prev = Image.new('RGBA', (480, 157), (12, 10, 10, 255))
    prev.alpha_composite(port, (0, 0)); prev.alpha_composite(land, (139 + 20, 20))
    prev.resize((960, 314), Image.NEAREST).save(sys.argv[2])
