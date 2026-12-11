"""971: item icons whose soft rim touches the bottom of the 16x16 frame look cut flat.
Move the drawing up (1-2 px, if there is room at the top) and close the rim underneath."""
import sys
from collections import Counter
from PIL import Image
SHEET = 'core/src/main/assets/sprites/items.png'
FIRST = 16 * 32   # seshpd items start at row 33

def fix(fr):
    px = fr.load()
    a = lambda x, y: px[x, y][3]
    rows = [sum(1 for x in range(16) if a(x, y)) for y in range(16)]
    if rows[15] < 3: return None
    semi = [px[x, y] for y in range(16) for x in range(16) if 0 < a(x, y) < 200]
    if len(semi) < 6: return None          # no soft rim (dark outline icons end fine)
    rim = Counter(semi).most_common(1)[0][0]
    top = next(y for y in range(16) if rows[y])
    k = min(top, 2)
    if k == 0: return None
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    out.paste(fr.crop((0, k, 16, 16)), (0, 0))
    q = out.load()
    solid = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and q[x, y][3] >= 200
    add = [(x, y) for y in range(16) for x in range(16)
           if q[x, y][3] == 0 and (solid(x, y - 1) or solid(x - 1, y) or solid(x + 1, y))]
    for x, y in add: q[x, y] = rim
    # round the rim's corners: a rim pixel below a rim pixel's diagonal solid
    return out

def main(apply):
    im = Image.open(SHEET).convert('RGBA')
    W, H = im.size
    changed = []
    for idx in range(FIRST, (H // 16) * (W // 16)):
        x, y = (idx % 16) * 16, (idx // 16) * 16
        fr = im.crop((x, y, x + 16, y + 16))
        new = fix(fr)
        if new is None: continue
        changed.append((idx - FIRST, fr, new))
        if apply:
            im.paste(Image.new('RGBA', (16, 16), (0, 0, 0, 0)), (x, y))
            im.paste(new, (x, y))
    print(len(changed), 'icons', [c[0] for c in changed])
    # before/after preview
    n = len(changed); cols = 12
    prev = Image.new('RGBA', (cols * 76, ((n + cols - 1) // cols) * 40), (88, 88, 78, 255))
    for i, (_, a, b) in enumerate(changed):
        px_, py_ = (i % cols) * 76, (i // cols) * 40
        prev.paste(a.resize((32, 32), Image.NEAREST), (px_ + 4, py_ + 4), a.resize((32, 32), Image.NEAREST))
        prev.paste(b.resize((32, 32), Image.NEAREST), (px_ + 40, py_ + 4), b.resize((32, 32), Image.NEAREST))
    prev.save(sys.argv[-1] if sys.argv[-1].endswith('.png') else 'cut971.png')
    if apply: im.save(SHEET)

main('--apply' in sys.argv)
