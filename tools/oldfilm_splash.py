#!/usr/bin/env python3
"""976: old film / VHS pass over a painted splash (800x450): faded warm colour, soft chroma bleed,
scanlines, a tracking band, vignette, grain, dust and a couple of scratches. Only for the pictures.
usage: oldfilm_splash.py in.jpg out.jpg [seed]"""
import sys, random
from PIL import Image, ImageFilter, ImageChops, ImageEnhance, ImageDraw
src, dst = sys.argv[1], sys.argv[2]
seed = int(sys.argv[3]) if len(sys.argv) > 3 else 976
rnd = random.Random(seed)
im = Image.open(src).convert('RGB').resize((800, 450), Image.LANCZOS)
W, H = im.size
# faded, slightly warm (old print): lower saturation and contrast, lift the blacks, tint
im = ImageEnhance.Color(im).enhance(0.84)
im = ImageEnhance.Contrast(im).enhance(0.93)
lift = Image.new('RGB', (W, H), (14, 11, 8))
im = ImageChops.add(im, lift, scale=1.0)
tint = Image.new('RGB', (W, H), (255, 246, 228))
im = ImageChops.multiply(im, tint)
# softer: a touch more blur, like a worn tape
im = im.filter(ImageFilter.GaussianBlur(0.7))
# chroma bleed: red a bit to the right, blue a bit to the left, blurred sideways
r, g, b = im.split()
r = ImageChops.offset(r, 2, 0).filter(ImageFilter.BoxBlur(1))
b = ImageChops.offset(b, -2, 0).filter(ImageFilter.BoxBlur(1))
im = Image.merge('RGB', (r, g, b))
# scanlines: every other line a little darker
sl = Image.new('L', (W, H), 255)
d = ImageDraw.Draw(sl)
for y in range(0, H, 3): d.line([(0, y), (W, y)], fill=228)
im = ImageChops.multiply(im, Image.merge('RGB', (sl, sl, sl)))
# a tracking band: a thin strip shifted sideways and brightened
y0 = rnd.randint(int(H * 0.55), int(H * 0.85)); bh = rnd.randint(5, 9)
band = im.crop((0, y0, W, y0 + bh))
band = ImageEnhance.Brightness(ImageChops.offset(band, rnd.randint(6, 14), 0)).enhance(1.10)
im.paste(band, (0, y0))
# vignette
vg = Image.new('L', (W, H), 0)
ImageDraw.Draw(vg).ellipse((-W * 0.18, -H * 0.25, W * 1.18, H * 1.25), fill=255)
vg = vg.filter(ImageFilter.GaussianBlur(90))
dark = Image.new('RGB', (W, H), (8, 6, 4))
im = Image.composite(im, dark, vg)
# grain
noise = Image.effect_noise((W, H), 30).convert('RGB')
im = Image.blend(im, ImageChops.overlay(im, noise), 0.22)
# dust specks and two faint vertical scratches
d = ImageDraw.Draw(im)
for _ in range(22):
    x, y = rnd.randrange(W), rnd.randrange(H); s = rnd.choice((1, 1, 2))
    c = rnd.choice(((236, 226, 206), (20, 16, 12)))
    d.ellipse((x, y, x + s, y + s), fill=c)
for _ in range(rnd.randint(0, 1)):
    x = rnd.randrange(40, W - 40); y1 = rnd.randrange(0, H // 3); y2 = y1 + rnd.randrange(H // 5, H // 3)
    d.line([(x, y1), (x + rnd.randint(-2, 2), y2)], fill=(150, 142, 128), width=1)
im.save(dst, quality=90)
