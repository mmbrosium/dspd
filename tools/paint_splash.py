#!/usr/bin/env python3
"""974: Gemini art -> splash 800x450 in the soft, hazy look of the original SPD paintings.
usage: paint_splash.py in.jpg out.jpg"""
import sys
from PIL import Image, ImageFilter, ImageChops, ImageEnhance
src, dst = sys.argv[1], sys.argv[2]
im = Image.open(src).convert('RGB')
w, h = im.size; th = round(w * 9 / 16)
if th <= h: im = im.crop((0, (h - th) // 2, w, (h - th) // 2 + th))
# soft chunky pixels like the originals: 400x225 painted, shown at 2x with soft edges
small = im.resize((400, 225), Image.LANCZOS).filter(ImageFilter.GaussianBlur(0.45))
base = small.resize((800, 450), Image.NEAREST).filter(ImageFilter.GaussianBlur(0.6))
# haze: a very blurred copy laid over with 'screen', so the light spills like fog
glow = base.filter(ImageFilter.GaussianBlur(18))
glow = ImageEnhance.Brightness(glow).enhance(1.25)
haze = ImageChops.screen(base, glow)
out = Image.blend(base, haze, 0.38)
out = ImageEnhance.Color(out).enhance(0.85)
out = ImageEnhance.Contrast(out).enhance(0.95)
# fine grain, like a painted canvas
import random
random.seed(974)
noise = Image.effect_noise((800, 450), 18).convert('RGB')
out = Image.blend(out, ImageChops.overlay(out, noise), 0.18)
out.save(dst, quality=92)
