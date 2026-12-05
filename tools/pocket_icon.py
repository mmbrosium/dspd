"""seshpd: ícone do Bolso (SESHPD+88): a bolsinha de veludo (POUCH) recolorida para pano cru com costura."""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
import style_check as sc
SRC = sc.SRC
im = Image.open(SRC).convert('RGBA')
def cr(i): x, y = i % 16 * 16, i // 16 * 16; return im.crop((x, y, x + 16, y + 16))
base = cr(482)
# rampa de pano cru tirada do próprio SPD (cores do pergaminho/odre)
RAMP = [(97, 49, 11), (143, 99, 57), (174, 123, 73), (206, 160, 106), (236, 192, 108)]
sol = [base.getpixel((x, y)) for y in range(16) for x in range(16) if base.getpixel((x, y))[3] == 255]
lums = sorted({.3 * p[0] + .59 * p[1] + .11 * p[2] for p in sol})
out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(16):
    for x in range(16):
        p = base.getpixel((x, y))
        if p[3] == 255:
            l = .3 * p[0] + .59 * p[1] + .11 * p[2]
            t = (lums.index(l)) / max(1, len(lums) - 1)
            r = RAMP[min(len(RAMP) - 1, int(t * len(RAMP)))]
            # gold drawstring stays yellowish
            if p[0] > 180 and p[1] > 140 and p[2] < 120: r = (230, 200, 90)
            out.putpixel((x, y), r + (255,))
        else:
            out.putpixel((x, y), p)
k = 512 + 88
im.paste(out, (k % 16 * 16, k // 16 * 16))
im.save(SRC)
Image.new('RGBA', (16, 16)).save('/dev/null', 'png') if False else None
big = Image.new('RGBA', (160, 80), (62, 64, 60, 255))
big.alpha_composite(base.resize((64, 64), Image.NEAREST), (8, 8)); big.alpha_composite(out.resize((64, 64), Image.NEAREST), (88, 8))
big.save(sys.argv[1] if len(sys.argv) > 1 else '/tmp/pocket.png')
