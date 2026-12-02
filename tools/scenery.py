# seshpd: searchable scenery tiles (16x16 each, in a row) + a crate item icon for the changelog
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from iconkit import Icon
from PIL import Image

def crate(i, extra=None):
    i.rect(1, 3, 14, 14, 'wood')
    i.rect(1, 3, 14, 5, 'leather')
    for x in (1, 14): i.line([(x, 3), (x, 14)], 'dleather')
    i.line([(2, 6), (13, 13)], 'leather'); i.line([(2, 13), (13, 6)], 'leather')
    for (x, y) in ((2, 4), (13, 4), (2, 13), (13, 13)): i.dot(x, y, (120, 120, 130))

def t_barrel():
    i = Icon(); i.ellipse(2, 1, 13, 14, 'wood'); i.rect(3, 1, 12, 14, 'wood')
    for y in (3, 12): i.line([(2, y), (13, y)], 'iron')
    i.ellipse(4, 0, 11, 3, 'leather'); return i
def t_crate():
    i = Icon(); crate(i); return i
def t_crate_food():
    i = Icon(); crate(i); i.ellipse(3, 0, 8, 4, 'amber'); i.ellipse(8, 1, 12, 4, 'red'); return i
def t_crate_weapons():
    i = Icon(); crate(i); i.line([(4, 0), (4, 4)], 'steel'); i.line([(8, 0), (9, 4)], 'iron'); i.line([(11, 1), (12, 4)], 'steel'); return i
def t_crate_wands():
    i = Icon(); crate(i); i.line([(5, 0), (5, 4)], 'wood'); i.px(5, 0, 'gold'); i.line([(9, 0), (10, 4)], 'dleather'); i.px(9, 0, 'blue'); return i
def t_shelf():
    i = Icon(); i.rect(1, 1, 14, 14, 'dleather'); i.rect(2, 2, 13, 13, 'wood')
    for y in (5, 9): i.line([(2, y), (13, y)], 'dleather')
    for k, x in enumerate((3, 5, 6, 9, 11)): i.rect(x, 2 + (k % 2), x, 4, ['red', 'blue', 'green', 'amber', 'purple'][k])
    for k, x in enumerate((3, 4, 8, 12)): i.rect(x, 6 + (k % 2), x, 8, ['green', 'red', 'beige', 'blue'][k])
    return i
def t_table():
    i = Icon(); i.rect(1, 5, 14, 8, 'wood'); i.rect(2, 9, 3, 14, 'dleather'); i.rect(12, 9, 13, 14, 'dleather')
    i.ellipse(6, 2, 9, 5, 'glass'); return i
def t_chair():
    i = Icon(); i.rect(3, 1, 5, 13, 'wood'); i.rect(3, 7, 11, 9, 'wood'); i.line([(10, 10), (12, 14)], 'dleather')
    i.line([(6, 12), (13, 13)], 'leather'); return i
def t_rubble():
    i = Icon(); i.ellipse(1, 7, 9, 14, 'grey'); i.ellipse(6, 4, 14, 13, 'grey'); i.ellipse(4, 9, 8, 13, 'iron')
    i.rect(10, 11, 13, 14, 'black'); return i
def t_bones():
    i = Icon(); i.ellipse(2, 8, 13, 14, 'bone'); i.ellipse(5, 3, 10, 8, 'bone')
    i.dot(6, 5, (40, 30, 30)); i.dot(9, 5, (40, 30, 30)); i.line([(1, 12), (6, 9)], 'bone'); i.line([(9, 9), (14, 12)], 'bone'); return i

TILES = [t_barrel, t_crate, t_crate_food, t_crate_weapons, t_crate_wands, t_shelf, t_table, t_chair, t_rubble, t_bones]

def build(dst_tiles, items_png, preview):
    out = Image.new('RGBA', (16 * len(TILES), 16), (0, 0, 0, 0))
    for k, f in enumerate(TILES):
        out.alpha_composite(f().render(), (k * 16, 0))
    out.save(dst_tiles)
    im = Image.open(items_png).convert('RGBA')
    idx = 556; x0, y0 = (idx % 16) * 16, (idx // 16) * 16
    im.paste((0, 0, 0, 0), (x0, y0, x0 + 16, y0 + 16)); im.alpha_composite(t_crate().render(), (x0, y0)); im.save(items_png)
    pv = Image.new('RGBA', (out.width + 4, 20), (90, 90, 90, 255)); pv.alpha_composite(out, (2, 2))
    pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(preview)

if __name__ == '__main__':
    build(*sys.argv[1:4])
