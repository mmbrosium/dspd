# seshpd 954: spore mask icon at SESHPD+83 (items.png, 14x13 used)
from PIL import Image
PATH = 'core/src/main/assets/sprites/items.png'
im = Image.open(PATH).convert('RGBA')
ox, oy = (83 % 16) * 16, 512 + (83 // 16) * 16
for x in range(16):
    for y in range(16):
        im.putpixel((ox + x, oy + y), (0, 0, 0, 0))
OUT = (26, 26, 22)
LEA = [(58, 44, 30), (88, 66, 42), (120, 92, 58)]
PLT = [(62, 74, 58), (92, 108, 84), (128, 146, 112), (168, 184, 146)]
LENS = [(40, 70, 60), (90, 150, 120), (190, 230, 200)]
CAN = [(96, 70, 20), (150, 112, 36), (204, 160, 60)]
px = {}
def p(x, y, c): px[(x, y)] = c
# face plate: rounded shape rows 1..10, x 2..11
shape = {1: (4, 9), 2: (3, 10), 3: (2, 11), 4: (2, 11), 5: (2, 11), 6: (2, 11), 7: (3, 10), 8: (3, 10), 9: (4, 9), 10: (5, 8)}
for y, (a, b) in shape.items():
    for x in range(a, b + 1):
        d = (x - a) / max(1, b - a)
        p(x, y, PLT[3] if (y <= 2 and d < 0.5) else PLT[2] if d < 0.45 else PLT[1] if d < 0.85 else PLT[0])
# outline
cells = set(px)
for (x, y) in list(cells):
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        if (x + dx, y + dy) not in cells and (x + dx, y + dy) not in px:
            px[(x + dx, y + dy)] = OUT
# straps
for x in (0, 1):
    p(x, 4, LEA[1]); p(x, 5, LEA[0])
for x in (12, 13):
    p(x, 4, LEA[1]); p(x, 5, LEA[0])
# lenses
for (cx, cy) in ((4, 4), (8, 4)):
    p(cx, cy, LENS[1]); p(cx + 1, cy, LENS[1]); p(cx, cy + 1, LENS[0]); p(cx + 1, cy + 1, LENS[0]); p(cx, cy, LENS[2])
# filter canisters
for (cx) in (3, 9):
    for x in range(cx, cx + 2):
        for y in range(8, 12):
            p(x, y, CAN[2] if x == cx and y < 10 else CAN[1] if y < 11 else CAN[0])
    p(cx - 1, 9, OUT); p(cx + 2, 9, OUT); p(cx, 12, OUT); p(cx + 1, 12, OUT)
    p(cx, 9, (60, 44, 14))
for (x, y), c in px.items():
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((ox + x, oy + y), tuple(c) + (255,))
im.save(PATH)
big = im.crop((ox, oy, ox + 16, oy + 16)).resize((128, 128), Image.NEAREST)
big.save('/tmp/claude-0/-home-user-seshpd/6713a61a-be9e-5923-b07a-58f13bd54220/scratchpad/mask.png')
