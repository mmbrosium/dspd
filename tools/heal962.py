# seshpd 962: placeholder icons for powders, powder potions, chewing herbs, drinks, rosemary and complete meals.
# items.png grows to 752 px (rows 44-46). First index 688 = xy(1,44).
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
import props as P
from iconkit import Icon, M, ramp

PATH = 'core/src/main/assets/sprites/items.png'
M['mint'] = ramp('#145a3a', '#22905a', '#40c080', '#b0f0d0')
M['fennel'] = ramp('#4a5a10', '#7a9020', '#a8c040', '#e8f0a0')
M['rosemary'] = ramp('#1a3a26', '#2a5a3a', '#3e7a50', '#8ab89a')
M['milk'] = ramp('#a8a8b0', '#d0d0d8', '#f0f0f6', '#ffffff')
M['honey'] = ramp('#8a5408', '#c08414', '#eab030', '#fff0a0')
M['tea'] = ramp('#4a3a10', '#7a6420', '#a8903a', '#e0d080')
M['must'] = ramp('#3a0c2a', '#6a1a4a', '#9a3070', '#d890c0')
M['wine'] = ramp('#3a0610', '#6a0c20', '#9a1a34', '#e07a8a')
M['broth'] = ramp('#6a4010', '#9a6420', '#c88c3a', '#f0c880')
M['beer'] = ramp('#6a3a08', '#a8640c', '#d8901c', '#ffe080')
M['gold2'] = ramp('#7a5a00', '#c09400', '#f0cc20', '#fff8b0')

def five(m): return M[m] + [tuple(min(255, c + 40) for c in M[m][3])]
def potion(m): return P.remap(P.item(352), five(m))
def recolor(idx, m): return P.remap(P.item(idx), five(m))

def powder(m, double=False):
    i = Icon()
    if double:
        i.poly([(1, 13), (5, 8), (9, 13)], m); i.poly([(6, 13), (11, 6), (15, 13)], m)
    else:
        i.poly([(3, 13), (8, 7), (13, 13)], m)
    i.rect(2, 13, 14, 14, m)
    out = i.render()
    if double:
        px = out.load(); px[12, 3] = (255, 255, 255, 255); px[13, 4] = (255, 255, 230, 255)
    return out

def powder2(m1, m2):
    i = Icon(); i.poly([(2, 13), (6, 8), (10, 13)], m1); i.poly([(7, 13), (11, 8), (15, 13)], m2); i.rect(2, 13, 14, 14, m1)
    return i.render()

def dots(img, color, pts):
    px = img.load()
    for (x, y) in pts:
        if px[x, y][3] > 0: px[x, y] = color + (255,)
    return img

HERB = 512 + 52   # SESHPD_HERB_RED
BEER, MEAD, WATER = 512 + 60, 512 + 61, 512 + 63
STEAK, STEWED = None, None
import re
src = open('core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java').read()
FOOD = int(re.search(r'FOOD\s*=\s*xy\((\d+),\s*(\d+)\)', src).group(1)), int(re.search(r'FOOD\s*=\s*xy\((\d+),\s*(\d+)\)', src).group(2))
FOODI = (FOOD[0] - 1) + 16 * (FOOD[1] - 1)
STEAK, STEWED = FOODI + 1, FOODI + 2

icons = [
    powder('red'), powder('blue'), powder('amber'),
    powder2('red', 'blue'), powder2('blue', 'amber'), powder2('red', 'amber'),
    powder('red', True), powder('blue', True), powder('amber', True),
    potion('gold2'),                                    # tônico amarelo forte
    potion('runer'), potion('ruby'),                    # pó vermelho, pó vermelho duplo
    potion('cyan'), potion('runeb'),                    # pó azul, pó azul duplo
    potion('amber'), potion('honey'),                   # pó amarelo, pó amarelo duplo
    potion('violet'), potion('green'), potion('orange'),# roxa, verde, laranja
    recolor(HERB, 'leaf'), recolor(HERB, 'mint'), recolor(HERB, 'fennel'),   # hortelã, menta, erva-doce
    recolor(BEER, 'beer'),                              # cerveja grande
    recolor(MEAD, 'wine'), recolor(MEAD, 'must'),       # vinho pequeno, vinho grande
    recolor(WATER, 'milk'), recolor(WATER, 'honey'), recolor(WATER, 'tea'), recolor(WATER, 'must'),  # leite, água com mel, chá, mosto
    recolor(STEWED, 'broth'),                           # caldo
    recolor(HERB, 'rosemary'),                          # alecrim
    dots(P.item(STEAK), (60, 140, 60), [(4, 6), (8, 5), (11, 7), (6, 8)]),     # assado com alecrim
    recolor(STEWED, 'beige'),                           # ensopado de batata
    dots(P.item(STEAK), (220, 40, 30), [(5, 6), (6, 6), (10, 7), (11, 7)]),    # lombo com maçã
]

sheet = Image.open(PATH).convert('RGBA')
if sheet.height < 752:
    big = Image.new('RGBA', (sheet.width, 752), (0, 0, 0, 0)); big.paste(sheet, (0, 0)); sheet = big
for k, img in enumerate(icons):
    idx = 688 + k
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img.convert('RGBA'), (x, y))
sheet.save(PATH)
print(len(icons), 'icons, last', 688 + len(icons) - 1)
