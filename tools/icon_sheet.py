#!/usr/bin/env python3
"""seshpd: export item icons for the art director.
usage: icon_sheet.py OUTDIR "index:name" ...   (index into items.png, 16 columns of 16x16)
Writes OUTDIR/folha.png (labelled overview: icon x6, name, size) and OUTDIR/png/NNN_name.png (16x16 originals)
plus OUTDIR/png8x/ (the same, 8x bigger, nearest neighbour) and OUTDIR.zip."""
import sys, os, re, shutil, unicodedata
from PIL import Image, ImageDraw, ImageFont

SHEET = os.path.join(os.path.dirname(__file__), '..', 'core', 'src', 'main', 'assets', 'sprites', 'items.png')
out = sys.argv[1]
items = [(int(a.split(':', 1)[0]), a.split(':', 1)[1]) for a in sys.argv[2:]]
src = Image.open(SHEET).convert('RGBA')
os.makedirs(os.path.join(out, 'png'), exist_ok=True)
os.makedirs(os.path.join(out, 'png8x'), exist_ok=True)

def slug(s):
    s = unicodedata.normalize('NFKD', s).encode('ascii', 'ignore').decode()
    return re.sub(r'[^a-z0-9]+', '_', s.lower()).strip('_')

font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 13)
small = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 11)
Z, CW, CH, COLS = 6, 160, 156, 6
rows = (len(items) + COLS - 1) // COLS
sheet = Image.new('RGBA', (COLS * CW, rows * CH), (40, 40, 46, 255))
d = ImageDraw.Draw(sheet)
for n, (idx, name) in enumerate(items):
    x, y = (idx % 16) * 16, (idx // 16) * 16
    ic = src.crop((x, y, x + 16, y + 16))
    bb = ic.getbbox()
    w, h = (bb[2] - bb[0], bb[3] - bb[1]) if bb else (0, 0)
    fn = '%03d_%s.png' % (idx, slug(name))
    ic.save(os.path.join(out, 'png', fn))
    ic.resize((128, 128), Image.NEAREST).save(os.path.join(out, 'png8x', fn))
    cx, cy = (n % COLS) * CW, (n // COLS) * CH
    # checkerboard so the transparent parts show
    for i in range(16):
        for j in range(16):
            c = (70, 70, 78, 255) if (i + j) % 2 else (58, 58, 66, 255)
            d.rectangle((cx + 32 + i * Z, cy + 6 + j * Z, cx + 32 + i * Z + Z - 1, cy + 6 + j * Z + Z - 1), fill=c)
    big = ic.resize((16 * Z, 16 * Z), Image.NEAREST)
    sheet.alpha_composite(big, (cx + 32, cy + 6))
    words, lines, cur = name.split(), [], ''
    for wd in words:
        t = (cur + ' ' + wd).strip()
        if d.textlength(t, font=font) > CW - 6 and cur: lines.append(cur); cur = wd
        else: cur = t
    lines.append(cur)
    ty = cy + 106
    for ln in lines[:2]:
        d.text((cx + (CW - d.textlength(ln, font=font)) / 2, ty), ln, font=font, fill=(255, 255, 200, 255)); ty += 15
    d.text((cx + 4, cy + 4), '#%d' % idx, font=small, fill=(140, 140, 150, 255))
    info = '16x16, desenho %dx%d' % (w, h)
    d.text((cx + (CW - d.textlength(info, font=small)) / 2, ty), info, font=small, fill=(170, 170, 180, 255))
sheet.save(os.path.join(out, 'folha.png'))
shutil.make_archive(out, 'zip', os.path.dirname(out) or '.', os.path.basename(out))
print('ok', len(items), 'icons ->', out)
