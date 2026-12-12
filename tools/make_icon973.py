"""973: placeholder DSPD app icon (oil lantern), every Android density + desktop sizes.
Usage: python3 make_icon973.py <spd-src root> [preview.png]"""
import sys, math
from PIL import Image, ImageDraw
root = sys.argv[1]
ART = [
    ".......KKKK.......",
    "......K....K......",
    "......K....K......",
    ".....KKKKKKKK.....",
    "....KmmmmmmmmK....",
    "...KMMMMMMMMMMK...",
    "...KrKOOOOOOKrK...",
    "...KMKOYYYYOKMK...",
    "...KMKOYWWYOKMK...",
    "...KMKOYWWYOKMK...",
    "...KMKOOYYOOKMK...",
    "...KrKOOOOOOKrK...",
    "...KMMMMMMMMMMK...",
    "....KmmmmmmmmK....",
    "...KKKKKKKKKKKK...",
]
PAL = {'K': (26, 20, 16), 'M': (92, 70, 48), 'm': (150, 116, 78), 'r': (134, 66, 34),
       'O': (236, 132, 40), 'Y': (255, 210, 86), 'W': (255, 248, 206)}
N = 18

def art(grid):
    im = Image.new('RGBA', (grid, grid), (0, 0, 0, 0))
    ox = (grid - N) // 2; oy = (grid - len(ART)) // 2
    for y, row in enumerate(ART):
        for x, c in enumerate(row):
            if c in PAL: im.putpixel((ox + x, oy + y), PAL[c] + (255,))
    return im

def bg(grid):
    im = Image.new('RGBA', (grid, grid))
    cx, cy = grid / 2 - 0.5, grid / 2 - 0.5
    for y in range(grid):
        for x in range(grid):
            d = math.hypot(x - cx, y - cy) / (grid / 2)
            t = max(0.0, 1 - d)
            t = round(t * 5) / 5                     # stepped, pixel-art glow
            c0, c1 = (14, 22, 16), (120, 78, 30)
            im.putpixel((x, y), tuple(int(c0[i] + (c1[i] - c0[i]) * t * t) for i in range(3)) + (255,))
    return im

def up(im, size): return im.resize((size, size), Image.NEAREST)

res = root + '/android/src/main/res/'
# adaptive: 27-cell grid (108dp), the art inside the 18-cell safe zone
fg, bk = art(27), bg(27)
mono = Image.new('RGBA', (27, 27), (0, 0, 0, 0))
for y in range(27):
    for x in range(27):
        if fg.getpixel((x, y))[3]: mono.putpixel((x, y), (255, 255, 255, 255))
for dens, s in (('mdpi', 108), ('hdpi', 162), ('xhdpi', 216), ('xxhdpi', 324), ('xxxhdpi', 432)):
    up(fg, s).save(res + 'mipmap-%s/ic_launcher_foreground.png' % dens)
    up(bk, s).save(res + 'mipmap-%s/ic_launcher_background.png' % dens)
    up(mono, s).save(res + 'mipmap-%s/ic_launcher_monochrome.png' % dens)
# legacy: 24-cell rounded square
leg = bg(24); leg.alpha_composite(art(24))
mask = Image.new('L', (192, 192), 0); ImageDraw.Draw(mask).rounded_rectangle((0, 0, 191, 191), 28, fill=255)
big = up(leg, 192); big.putalpha(mask)
for dens, s in (('ldpi', 36), ('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
    big.resize((s, s), Image.NEAREST if 192 % s == 0 else Image.LANCZOS).save(res + 'mipmap-%s/ic_launcher.png' % dens)
for s in (16, 32, 48, 64, 128, 256):
    sq = up(leg, 24 * max(1, s // 24 + 1)).resize((s, s), Image.NEAREST)
    sq.save(root + '/desktop/src/main/assets/icons/icon_%d.png' % s)
if len(sys.argv) > 2:
    prev = Image.new('RGBA', (432 * 2 + 40, 432), (40, 40, 40, 255))
    a = up(bk, 432); a.alpha_composite(up(fg, 432)); prev.paste(a, (0, 0))
    prev.alpha_composite(up(leg, 192 * 2), (472, 24))
    prev.save(sys.argv[2])
