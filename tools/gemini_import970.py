#!/usr/bin/env python3
"""seshpd 970: bring a Gemini drawing (any size, made from scratch) down to a 16x16 / 16x32 scenery frame.
  1. pink background out (also the JPG fringe), crop to the drawing
  2. box-average down so it fits 16 wide (16 or 32 tall), feet on the bottom row, centred
  3. colours: at most N, picked from the drawing itself (so the look is kept), coverage >= 50% = solid pixel
  4. our finish: warm dark outline + contact shadow (standing pieces) or soft edge (floor pieces)
uso: python3 tools/gemini_import970.py PASTA [--apply] [--colors 12]
     files named NNN_*.png/jpg (NNN = frame, see gemini_props970.NAMES). Writes PASTA/970_ANTES_DEPOIS.png;
     --apply also writes the frames into sprites/seshpd_props.png"""
import os, sys, glob, warnings
warnings.simplefilter("ignore", DeprecationWarning)
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(__file__))
import poi969 as P
from gemini_props970 import NAMES, TALL, piece, F

FLOOR = {235, 237, 251, 259, 265}          # flat on the ground / on the wall: no outline, soft edge
WALLS = {234, 235, 242, 243}               # hang on a wall: no floor shadow


def is_pink(c):
    """pink and everything blended with pink (JPG / blur fringe): red and blue well above green, close to each other"""
    r, g, b = c[:3]
    return min(r, b) - g > 55 and abs(r - b) < 110


def reduce(src, tall, ncol=12):
    im = src.convert('RGB')
    W, H = im.size
    mask = Image.new('L', (W, H)); m = mask.load(); p = im.load()
    for y in range(H):
        for x in range(W):
            m[x, y] = 0 if is_pink(p[x, y]) else 255
    # eat the blended rim: a couple of source pixels per side (scaled to the drawing size)
    from PIL import ImageFilter
    er = max(1, min(W, H) // 160) * 2 + 1
    mask = mask.filter(ImageFilter.MinFilter(er))
    box = mask.getbbox()
    if box is None: raise ValueError('imagem vazia (só rosa)')
    im, mask = im.crop(box), mask.crop(box)
    tw, th = 16, 32 if tall else 16
    k = min((tw - 1) / im.width, (th - 1 if not tall else th) / im.height)   # keep 1px for the outline
    nw, nh = max(1, round(im.width * k)), max(1, round(im.height * k))
    # colour average only over the drawing (pink must not bleed in): premultiply by the mask
    rgba = im.copy(); rgba.putalpha(mask)
    pre = Image.new('RGBA', rgba.size); pre.paste(rgba, (0, 0), mask)
    small = pre.resize((nw, nh), Image.BOX)
    cov = mask.resize((nw, nh), Image.BOX)
    # palette from the drawing itself
    pts = [c for c, a in zip(im.getdata(), mask.getdata()) if a]
    sw = Image.new('RGB', (len(pts), 1)); sw.putdata(pts)
    pal = sw.quantize(colors=ncol, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    out = Image.new('RGBA', (tw, th)); o = out.load()
    ox, oy = (tw - nw) // 2, th - nh
    sp, cp = small.load(), cov.load()
    for y in range(nh):
        for x in range(nw):
            if cp[x, y] < 128: continue
            r, g, b, a = sp[x, y]
            f = 255 / max(1, a)
            c = (min(255, round(r * f)), min(255, round(g * f)), min(255, round(b * f)))
            q = Image.new('RGB', (1, 1), c).quantize(palette=pal, dither=Image.Dither.NONE).convert('RGB').getpixel((0, 0))
            o[ox + x, oy + y] = q + (255,)
    return out


def finish(img, f):
    if f in FLOOR: return P.soften(img, .6)
    img = P.outline(img)
    return img if f in WALLS else P.shadow(img)


def run(d, apply=False, ncol=12):
    sheet = Image.open(P.SHEET).convert('RGBA')
    done = []
    for path in sorted(glob.glob(os.path.join(d, '[0-9][0-9][0-9]_*'))):
        if not path.lower().endswith(('.png', '.jpg', '.jpeg', '.webp')) or '_EDITAR' in path: continue
        f = int(os.path.basename(path)[:3])
        if f not in NAMES: continue
        new = finish(reduce(Image.open(path), f in TALL, ncol), f)
        done.append((f, piece(sheet, f), new))
        print('ok', f, NAMES[f])
    if not done: print('nada para importar em', d); return
    # before / after, 8x, on the region floor colour
    Z = 8; cw = 16 * Z * 2 + 40
    out = Image.new('RGB', (20 + len(done) * cw, 32 * Z + 70), (40, 40, 44)); dr = ImageDraw.Draw(out)
    for i, (f, old, new) in enumerate(done):
        x = 20 + i * cw
        for j, im in enumerate((old, new)):
            bg = Image.new('RGBA', (16, 32), (58, 54, 60, 255)); bg.alpha_composite(im, (0, 32 - im.height))
            out.paste(bg.resize((16 * Z, 32 * Z), Image.NEAREST).convert('RGB'), (x + j * (16 * Z + 8), 30))
        dr.text((x, 8), f'{f} {NAMES[f]}: antes | depois', fill=(240, 220, 160), font=F(12))
    out.save(os.path.join(d, '970_ANTES_DEPOIS.png'))
    if apply:
        for f, _, new in done:
            parts = [(f, new)] if f not in TALL else [(TALL[f], new.crop((0, 0, 16, 16))), (f, new.crop((0, 16, 16, 32)))]
            for k, p in parts:
                x, y = (k % 16) * 16, (k // 16) * 16
                sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16)); sheet.alpha_composite(p, (x, y))
        sheet.save(P.SHEET)
        print('folha atualizada')


if __name__ == '__main__':
    a = sys.argv[1:]
    n = int(a[a.index('--colors') + 1]) if '--colors' in a else 12
    run([x for x in a if not x.startswith('--') and not x.isdigit()][0], '--apply' in a, n)
