#!/usr/bin/env python3
"""Converte arte do Gemini (2576x1449) em splash 800x450 com pixel real 2x.
uso: pixelize_splash.py entrada.jpg saida.jpg [cores]"""
import sys
from PIL import Image, ImageEnhance
src, dst = sys.argv[1], sys.argv[2]
colors = int(sys.argv[3]) if len(sys.argv) > 3 else 96
im = Image.open(src).convert('RGB')
# corta para 16:9 exato
w, h = im.size; th = round(w * 9 / 16)
if th <= h: im = im.crop((0, (h - th) // 2, w, (h - th) // 2 + th))
small = im.resize((400, 225), Image.BOX)
small = ImageEnhance.Contrast(small).enhance(1.06)
small = small.quantize(colors=colors, method=Image.Quantize.FASTOCTREE, dither=Image.NONE).convert('RGB')
small.resize((800, 450), Image.NEAREST).save(dst, quality=95)
