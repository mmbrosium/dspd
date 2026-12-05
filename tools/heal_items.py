# seshpd 960: icons for the healing rework (SESHPD+89..103 = 601..615 in items.png)
#   601 sacola de comida  602 poção vermelha  603 poção vermelha forte  604 poção vermelha e azul
#   605 tônico amarelo    606 poção de cura menor
#   607 graveto 608 lascas de pedra 609 cascalho 610 pederneira 611 palha
#   612 argila 613 barro 614 lama 615 terra seca
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
import props as P
from iconkit import Icon, M, ramp

PATH = 'core/src/main/assets/sprites/items.png'
M['clay'] = ramp('#7a3418', '#b05428', '#d4783c', '#f0a868')
M['mud'] = ramp('#3a2414', '#5a3a20', '#7a5230', '#9a6c44')
M['wetmud'] = ramp('#2a1a10', '#40291a', '#5a3c26', '#7a5a40')
M['dirt'] = ramp('#7a6040', '#a08458', '#c4a878', '#e0c89a')
M['flint'] = ramp('#1a1a22', '#34343e', '#50505e', '#8a8a9a')
M['straw'] = ramp('#8a6a18', '#c09a30', '#e0c050', '#fff090')

def potion(mat):
    return P.remap(P.item(352), M[mat] + [tuple(min(255, c + 40) for c in M[mat][3])])

def foodbag():
    base = P.item(482)
    out = P.remap(base, [(97, 70, 30), (130, 100, 50), (160, 130, 70), (190, 160, 96), (220, 196, 130)])
    px = out.load()
    for (x, y) in ((7, 9), (8, 9), (7, 10), (8, 10)): px[x, y] = (210, 50, 40, 255)
    px[8, 8] = (60, 140, 40, 255)
    return out

def stick():
    i = Icon(); i.line([(3, 13), (12, 3)], 'wood', 2); i.line([(8, 8), (11, 9)], 'wood'); return i.render()

def chips():
    i = Icon(); i.poly([(3, 10), (6, 7), (8, 11)], 'grey'); i.poly([(9, 5), (13, 6), (11, 9)], 'grey')
    i.poly([(7, 12), (11, 11), (12, 14), (8, 14)], 'grey'); return i.render()

def gravel():
    i = Icon()
    for (x, y) in ((4, 10), (7, 11), (10, 10), (5, 13), (9, 13), (12, 12), (7, 8), (3, 12)):
        i.ellipse(x - 1, y - 1, x + 1, y, 'grey')
    return i.render()

def flint():
    i = Icon(); i.poly([(4, 11), (7, 5), (12, 4), (13, 9), (9, 13)], 'flint'); i.dot(9, 7, (190, 190, 210)); return i.render()

def straw():
    i = Icon()
    for k in range(5): i.line([(3 + k, 13), (9 + k, 3)], 'straw')
    i.rect(5, 8, 10, 9, 'cork'); return i.render()

def lump(mat, flat=False):
    i = Icon()
    if flat: i.ellipse(2, 9, 13, 14, mat)
    else: i.ellipse(3, 6, 12, 13, mat); i.ellipse(5, 4, 10, 8, mat)
    return i.render()

def dirt():
    i = Icon(); i.poly([(2, 13), (8, 5), (14, 13)], 'dirt'); return i.render()

icons = [foodbag(), potion('red'), potion('ruby'), potion('purple'), potion('amber'), potion('pink'),
         stick(), chips(), gravel(), flint(), straw(), lump('clay'), lump('mud'), lump('wetmud', True), dirt()]
sheet = Image.open(PATH).convert('RGBA')
for k, img in enumerate(icons):
    idx = 601 + k
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(PATH)
if len(sys.argv) > 1:
    pv = Image.new('RGBA', (16 * len(icons), 16), (60, 60, 66, 255))
    for k, img in enumerate(icons): pv.alpha_composite(img, (16 * k, 0))
    pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(sys.argv[1])
