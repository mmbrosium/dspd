"""seshpd 969: the safe room's sign - a small wooden plaque on the wall beside its door, with a green shelter mark
(a little house with a door). Frame 233 of sprites/seshpd_props.png.
python3 tools/safe_sign.py [preview.png] [--apply]"""
import sys
from PIL import Image
sys.path.insert(0, 'tools')
from storage_props import blank, put, outline, WOOD, SHEET

FRAME = 233
GREEN = [(22, 70, 34), (40, 120, 54), (80, 180, 86), (160, 236, 150)]
IRON = [(40, 40, 46), (90, 90, 100), (150, 150, 160)]


def sign():
    img = blank(); o = img.load()
    # two hanging strings from nails
    for (x, y) in ((5, 1), (10, 1)): put(o, img, x, y, IRON[2])
    for y in (2, 3):
        put(o, img, 5, y, (120, 96, 60)); put(o, img, 10, y, (120, 96, 60))
    # the board, x 2..13, y 4..12
    for y in range(4, 13):
        for x in range(2, 14):
            c = WOOD[3] if y in (4, 5) else WOOD[2] if y < 11 else WOOD[1]
            if y in (7, 10) and x % 5 == 1: c = WOOD[1]   # grain
            put(o, img, x, y, c)
    for x in range(2, 14): put(o, img, x, 4, WOOD[4])
    # the shelter mark: roof + walls + a door, green, lit on top
    roof = [(7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6), (5, 7), (6, 7), (9, 7), (10, 7)]
    for x, y in roof: put(o, img, x, y, GREEN[3] if y == 5 else GREEN[2])
    for y in (8, 9, 10):
        for x in range(6, 10):
            door = x in (7, 8) and y >= 9
            put(o, img, x, y, GREEN[0] if door else GREEN[2] if x == 6 else GREEN[1])
    return outline(img)


if __name__ == '__main__':
    s = sign()
    if '--apply' in sys.argv:
        sheet = Image.open(SHEET).convert('RGBA')
        x, y = (FRAME % 16) * 16, (FRAME // 16) * 16
        sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16)); sheet.alpha_composite(s, (x, y)); sheet.save(SHEET)
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if args:
        wall = Image.open('core/src/main/assets/environment/tiles_prison.png').convert('RGBA').crop((0, 16 * 12, 16, 16 * 13))
        pv = wall.copy(); pv.alpha_composite(s)
        pv.resize((160, 160), Image.NEAREST).save(args[0])
