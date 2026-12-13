"""973b: the title flames, from green to a black flame with a faint purple rim.
Usage: python3 recolor_fireball973.py <original fireball png> <out png>"""
import sys
from PIL import Image
RIM, CORE = (128, 98, 168), (16, 10, 24)
im = Image.open(sys.argv[1]).convert('RGBA'); px = im.load()
for y in range(im.height):
    for x in range(im.width):
        r, g, b, a = px[x, y]
        if not a: continue
        w = min(r, b) / 255.0          # white-hot core of the green flame -> darkest part
        w = min(1.0, w * 1.15)
        c = tuple(int(RIM[i] + (CORE[i] - RIM[i]) * w) for i in range(3))
        px[x, y] = c + (a,)
im.save(sys.argv[2])
