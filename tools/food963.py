# seshpd 963: placeholder icons for new produce, spices, dishes and meat cuts.
# items.png grows to 784 px (rows 46-48). First index 722.
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
import props as P
from iconkit import Icon, M, ramp

PATH = 'core/src/main/assets/sprites/items.png'
R = lambda *h: ramp(*h)
M.update({
 'lettuce': R('#3a6a1a', '#5a9a2a', '#8ac848', '#c8f090'), 'cabbage': R('#5a7a3a', '#8aaa5a', '#b8d488', '#e8f8c8'),
 'rcabbage': R('#3a1440', '#6a2a70', '#9a4aa0', '#d090d8'), 'artich': R('#3a4a20', '#5a7038', '#80985a', '#b8c890'),
 'pred': R('#6a0c0c', '#b01c18', '#e84030', '#ffa090'), 'pyel': R('#8a6a00', '#d0a000', '#f8d020', '#fff8a0'),
 'pgreen': R('#1a4a14', '#2a7a20', '#48a838', '#a0e080'), 'bean': R('#2a5a14', '#4a8a24', '#70b840', '#b0e080'),
 'cucumber': R('#143a14', '#245a20', '#3a8030', '#80b870'), 'cauli': R('#a89c78', '#d0c8a0', '#f0ead0', '#ffffff'),
 'orange2': R('#8a3a00', '#d06a08', '#f89a20', '#ffd080'), 'wmelon': R('#1a4a14', '#2a7a20', '#4aa838', '#a0e080'),
 'melon': R('#8a8a40', '#b8b868', '#e0e098', '#fffff0'), 'pine': R('#7a4a08', '#b07814', '#d8a830', '#ffe080'),
 'mango': R('#8a5000', '#d08a10', '#f8c030', '#fff0a0'), 'coco': R('#3a2410', '#5a3a1c', '#7a5430', '#a07a50'),
 'pear': R('#6a7a10', '#9aaa28', '#c8d048', '#f0f8a0'), 'kiwi': R('#4a3418', '#6e5028', '#94703c', '#b89458'),
 'gapple': R('#3a6a10', '#5a9a1c', '#88c830', '#d0f080'), 'peach': R('#a04a30', '#d07850', '#f0a078', '#ffd8c0'),
 'straw': R('#6a0818', '#b01428', '#e83040', '#ff9aa0'), 'tomato': R('#6a1008', '#b02414', '#e84828', '#ffa080'),
 'pumpkin': R('#7a3a00', '#c06008', '#e88a20', '#ffc070'), 'sweetp': R('#4a1a28', '#7a2e40', '#a84a5a', '#d08090'),
 'redpot': R('#5a1a14', '#8a2e24', '#b84a3a', '#e08070'), 'salsa': R('#8a7020', '#c0a040', '#e8cc70', '#fff0b0'),
 'shimeji': R('#8a7a5a', '#bcae88', '#e0d4b0', '#fffcec'), 'shitake': R('#3a2210', '#5e3a1c', '#86582e', '#b07e4e'),
 'stem': R('#8a8060', '#b8ae8a', '#ddd4b0', '#f8f0d8'), 'garlic': R('#a8a090', '#d4ccbc', '#f0ebe0', '#ffffff'),
 'onion': R('#7a4a10', '#b0741c', '#d8a040', '#f8d890'), 'ronion': R('#4a1030', '#7a2050', '#a84078', '#d890b8'),
 'chive': R('#1a5a14', '#2a8a20', '#48b838', '#a0f080'), 'salt': R('#909098', '#c0c0c8', '#e8e8f0', '#ffffff'),
 'sugar': R('#a89878', '#d0c4a4', '#f0e8d0', '#ffffff'), 'chili': R('#6a0808', '#b01010', '#e82820', '#ff9080'),
 'plate': R('#5a5a64', '#8a8a96', '#b8b8c4', '#e8e8f0'), 'bowl': R('#4a2c14', '#6e4422', '#946238', '#b88452'),
 'soup': R('#7a4a10', '#b07420', '#d8a040', '#f8d890'), 'vsoup': R('#4a5a14', '#6e8a24', '#98b840', '#d0e890'),
 'dried': R('#3a1c0c', '#5e3418', '#844e28', '#a87040'), 'jar': R('#4a6a70', '#7a9aa4', '#aac8d0', '#e8f8ff'),
 'pickle': R('#2a4a10', '#46701c', '#6a9a30', '#a8d070'), 'jelly': R('#5a0818', '#9a1430', '#d02a48', '#ff90a8'),
 'ratm': R('#6a3a3a', '#9a5a58', '#c88480', '#f0b8b0'), 'brutem': R('#4a0c0c', '#7a1a18', '#a83028', '#d87060'),
})
def five(m): return M[m] + [tuple(min(255, c + 40) for c in M[m][3])]
def recolor(idx, m): return P.remap(P.item(idx), five(m))
APPLE, CARROT, POTATO, HERB, POUCH = 512 + 64, 512 + 65, 512 + 66, 512 + 52, 482

def head(m, leaf=None):   # round leafy head
    i = Icon(); i.ellipse(2, 3, 13, 14, m)
    if leaf: i.ellipse(3, 2, 8, 6, leaf)
    return i.render()
def bell(m):
    i = Icon(); i.ellipse(3, 4, 12, 14, m); i.rect(7, 1, 8, 4, 'pgreen'); return i.render()
def long(m, curve=False):
    i = Icon()
    if curve: i.line([(2, 12), (6, 9), (11, 7), (14, 3)], m, 3)
    else: i.ellipse(1, 6, 14, 11, m)
    return i.render()
def florets(m, stem='bean'):
    i = Icon(); i.rect(7, 9, 9, 14, stem)
    for (x, y) in ((3, 3), (8, 2), (5, 6), (10, 6)): i.ellipse(x, y, x + 4, y + 4, m)
    return i.render()
def fruit(m, x0=3, y0=4, x1=12, y1=14, leaf=True):
    i = Icon(); i.ellipse(x0, y0, x1, y1, m)
    if leaf: i.rect(8, y0 - 2, 9, y0, 'wood'); i.ellipse(9, y0 - 3, 12, y0 - 1, 'leaf')
    return i.render()
def big(m, stripes=None):
    i = Icon(); i.ellipse(1, 4, 14, 14, m)
    out = i.render()
    if stripes:
        px = out.load()
        for x in range(3, 14, 3):
            for y in range(5, 14):
                if px[x, y][3] and px[x, y][:3] != (0, 0, 0): px[x, y] = stripes + (255,)
    return out
def pineapple():
    i = Icon(); i.ellipse(4, 6, 11, 15, 'pine')
    i.poly([(5, 6), (7, 1), (8, 5), (10, 0), (10, 6)], 'leaf'); return i.render()
def strawberry():
    out = fruit('straw', 4, 5, 11, 13)
    px = out.load()
    for (x, y) in ((6, 8), (9, 9), (7, 11), (8, 7)): px[x, y] = (255, 230, 120, 255)
    return out
def mushrooms(m, cap, many):
    i = Icon()
    if many:
        for (x, y) in ((2, 6), (6, 4), (10, 7)): i.rect(x + 1, y + 3, x + 2, 14, 'stem'); i.ellipse(x, y, x + 4, y + 3, cap)
    else:
        i.rect(7, 8, 9, 14, 'stem'); i.ellipse(2, 3, 14, 9, cap)
    return i.render()
def bulb(m, top='chive'):
    i = Icon(); i.ellipse(3, 6, 12, 14, m); i.poly([(6, 7), (8, 2), (9, 7)], m); i.line([(8, 2), (9, 0)], top); return i.render()
def leek():
    i = Icon(); i.rect(6, 7, 9, 15, 'garlic'); i.poly([(5, 8), (3, 0), (8, 6), (12, 0), (10, 8)], 'chive'); return i.render()
def chives():
    i = Icon()
    for k in range(4): i.line([(5 + k * 2, 15), (4 + k * 2, 2)], 'chive')
    i.rect(4, 10, 12, 11, 'straw'); return i.render()
def chili():
    i = Icon(); i.line([(4, 3), (6, 8), (9, 12), (12, 14)], 'chili', 3); i.rect(3, 1, 5, 3, 'pgreen'); return i.render()
def plate(food):
    i = Icon(); i.ellipse(1, 7, 14, 14, 'plate'); i.ellipse(4, 4, 11, 11, food); return i.render()
def bowl(liquid):
    i = Icon(); i.poly([(1, 7), (14, 7), (11, 14), (4, 14)], 'bowl'); i.rect(2, 6, 13, 8, liquid); return i.render()
def dried():
    i = Icon()
    for (x, y) in ((2, 8), (7, 5), (9, 10), (4, 11)): i.ellipse(x, y, x + 5, y + 4, 'dried')
    return i.render()
def jar(fill):
    i = Icon(); i.rect(4, 2, 11, 4, 'wood'); i.rect(3, 5, 12, 14, 'jar'); i.rect(4, 7, 11, 13, fill); return i.render()

icons = [
    head('lettuce'), P.remap(P.item(CARROT), five('artich')), head('cabbage'), head('rcabbage'),
    bell('pred'), bell('pyel'), bell('pgreen'), long('bean', True), florets('pgreen'), long('cucumber'),
    florets('cauli'), recolor(HERB, 'chive'),
    fruit('orange2'), big('wmelon', (40, 90, 30)), big('melon'), pineapple(), fruit('mango', 2, 5, 13, 13),
    fruit('coco', leaf=False), recolor(APPLE, 'pear'), fruit('kiwi', leaf=False), recolor(APPLE, 'gapple'),
    recolor(APPLE, 'peach'), strawberry(),
    recolor(APPLE, 'tomato'), big('pumpkin'), recolor(POTATO, 'sweetp'), recolor(POTATO, 'redpot'), recolor(CARROT, 'salsa'),
    mushrooms('shimeji', 'shimeji', True), mushrooms('shitake', 'shitake', False),
    recolor(HERB, 'lettuce'), bulb('garlic'), leek(), bulb('onion'), chives(), bulb('ronion'),
    recolor(POUCH, 'salt'), recolor(POUCH, 'sugar'), chili(), recolor(HERB, 'chive'),
    plate('pumpkin'), bowl('soup'), bowl('vsoup'), dried(), jar('pickle'), jar('jelly'),
    P.remap(P.item(512 + 128 + 0 if False else 0), five('ratm')) if False else None, None,
]
# meat cuts from the game's raw meat sprite
import re
src = open('core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java').read()
m = re.search(r'FOOD\s*=\s*xy\((\d+),\s*(\d+)\)', src); FOOD = (int(m.group(1)) - 1) + 16 * (int(m.group(2)) - 1)
def small(img):
    s = img.resize((12, 9), Image.NEAREST); o = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); o.alpha_composite(s, (2, 5)); return o
icons[-2] = small(recolor(FOOD, 'ratm'))
icons[-1] = recolor(FOOD, 'brutem')

sheet = Image.open(PATH).convert('RGBA')
if sheet.height < 784:
    b = Image.new('RGBA', (sheet.width, 784), (0, 0, 0, 0)); b.paste(sheet, (0, 0)); sheet = b
for k, img in enumerate(icons):
    idx = 722 + k
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img.convert('RGBA'), (x, y))
sheet.save(PATH)
print(len(icons), 'icons, last', 722 + len(icons) - 1)
