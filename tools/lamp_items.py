# seshpd 951: icons for the hero's lamp and oil (SESHPD+47..51 = 559..563 in items.png)
#   559 lampião aceso  560 lampião apagado  561 gota de óleo  562 frasco de óleo  563 frasco vazio
import sys
from PIL import Image
import props as P
import lamps as L

PATH = 'core/src/main/assets/sprites/items.png'
OIL = [(74, 42, 8), (128, 78, 14), (184, 124, 28), (226, 172, 52), (250, 214, 110)]
GLASS = [(70, 84, 96), (110, 128, 142), (160, 178, 190), (206, 220, 228), (240, 248, 252)]


def lamp(lit):
    img = P.blank()
    L._lantern(img, 4, 2, True)
    if not lit:   # cold glass: no flame
        px = img.load()
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[x, y]
                if a and r > 190 and g > 90:
                    v = (r + g + b) // 3
                    px[x, y] = (v // 3 + 30, v // 3 + 34, v // 3 + 44, 255)
    return P.outline(img)


def oil_drop():
    """a fat amber drop with a highlight"""
    img = P.blank()
    px = img.load()
    rows = [(8, 8), (7, 9), (7, 9), (6, 10), (5, 11), (4, 12), (4, 12), (4, 12), (4, 12), (5, 11), (6, 10)]
    for k, (a, b) in enumerate(rows):
        y = 3 + k
        for x in range(a, b):
            d = (x - 8) * 0.9 + (k - 6) * 0.6
            c = OIL[4] if d < -2.5 else OIL[3] if d < -0.5 else OIL[2] if d < 1.5 else OIL[1]
            px[x, y] = c + (255,)
    px[6, 8] = (255, 240, 190, 255); px[6, 9] = OIL[4] + (255,)
    return P.outline(img)


def flask(full):
    pot = P.item(POT)
    out = P.remap(pot, OIL if full else GLASS)
    if not full:   # keep it see-through: lighter alpha inside
        px = out.load()
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[x, y]
                if a and (r, g, b) != (0, 0, 0) and y > 5:
                    px[x, y] = (r, g, b, 150)
    return out


DEW = int(sys.argv[1]); POT = int(sys.argv[2])
sheet = Image.open(PATH).convert('RGBA')
icons = [lamp(True), lamp(False), oil_drop(), flask(True), flask(False)]
for k, img in enumerate(icons):
    idx = 559 + k
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(PATH)
if len(sys.argv) > 3:
    pv = Image.new('RGBA', (16 * 5, 16), (60, 60, 66, 255))
    for k, img in enumerate(icons):
        pv.alpha_composite(img, (16 * k, 0))
    pv.resize((pv.width * 8, pv.height * 8), Image.NEAREST).save(sys.argv[3])
