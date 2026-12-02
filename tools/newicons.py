# seshpd: 5 versions of each new item icon (treatment items + keepsakes), drawn with iconkit
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from iconkit import Icon

R = {}
def item(name):
    def deco(f):
        R[name] = f
        return f
    return deco

# ---------------------------------------------------------------- treatment items
@item("Bandagem")
def bandage(v):
    i = Icon()
    mat = ['cloth', 'beige', 'cloth', 'cloth', 'cloth'][v]
    if v in (0, 1, 2):
        i.ellipse(2, 3, 11, 12, mat)            # roll
        i.ellipse(5, 6, 8, 9, 'grey' if v != 1 else 'leather')   # core
        i.clear(6, 7, 7, 8)
        i.poly([(10, 9), (14, 11), (13, 13), (9, 12)], mat)       # loose end
        if v == 2:
            i.dot(4, 5, (200, 30, 30)); i.dot(3, 6, (200, 30, 30)); i.dot(5, 6, (200, 30, 30)); i.dot(4, 7, (200, 30, 30))
    elif v == 3:
        i.rect(2, 5, 13, 10, mat)               # folded strip
        i.line([(2, 7), (13, 7)], 'beige')
        i.rect(6, 4, 9, 11, 'red')
    else:
        i.ellipse(1, 4, 8, 11, mat); i.ellipse(7, 4, 14, 11, mat)  # two rolls
        i.ellipse(3, 6, 6, 9, 'grey'); i.ellipse(9, 6, 12, 9, 'grey')
        i.clear(4, 7, 5, 8); i.clear(10, 7, 11, 8)
    return i

@item("Álcool")
def alcohol(v):
    i = Icon()
    glass = ['glass', 'glass', 'amber', 'glass', 'glass'][v]
    if v == 0:      # round flask
        i.rect(6, 1, 9, 3, 'cork'); i.rect(6, 4, 9, 6, glass); i.ellipse(3, 6, 12, 14, glass)
        i.ellipse(5, 9, 10, 13, 'water')
    elif v == 1:    # tall bottle with cross label
        i.rect(6, 1, 9, 2, 'cork'); i.rect(6, 3, 9, 5, glass); i.rect(4, 6, 11, 14, glass)
        i.rect(5, 8, 10, 12, 'paper')
        for p in ((7, 9), (8, 9), (6, 10), (7, 10), (8, 10), (9, 10), (7, 11), (8, 11)): i.dot(*p, (200, 30, 30))
    elif v == 2:    # brown apothecary bottle
        i.rect(6, 1, 9, 2, 'cork'); i.rect(6, 3, 9, 4, glass); i.rect(4, 5, 11, 14, glass)
        i.rect(5, 8, 10, 11, 'paper'); i.line([(6, 9), (9, 9)], 'grey'); i.line([(6, 10), (8, 10)], 'grey')
    elif v == 3:    # square flask
        i.rect(6, 1, 9, 3, 'cork'); i.rect(3, 4, 12, 14, glass); i.rect(4, 8, 11, 13, 'water')
    else:           # small vial, tilted
        i.poly([(9, 1), (12, 4), (6, 13), (3, 10)], glass)
        i.poly([(9, 1), (12, 4), (11, 5), (8, 2)], 'cork')
        i.poly([(7, 8), (9, 9), (6, 13), (4, 10)], 'water')
    return i

@item("Kit de costura")
def sewing(v):
    i = Icon()
    if v == 0:      # red spool + needle
        i.rect(5, 2, 12, 3, 'wood'); i.rect(6, 4, 11, 11, 'red'); i.rect(5, 12, 12, 13, 'wood')
        for y in (5, 7, 9): i.line([(6, y), (11, y)], 'meat')
        i.line([(1, 2), (5, 9)], 'steel')
    elif v == 1:    # leather pouch with needle
        i.poly([(3, 6), (12, 6), (13, 13), (2, 13)], 'leather'); i.rect(3, 4, 12, 7, 'dleather')
        i.line([(8, 1), (12, 8)], 'steel'); i.px(8, 1, 'steel')
        i.line([(4, 10), (11, 10)], 'red')
    elif v == 2:    # tin box open
        i.rect(1, 7, 14, 13, 'iron'); i.rect(2, 8, 13, 12, 'black')
        i.rect(3, 9, 5, 11, 'red'); i.rect(7, 9, 9, 11, 'blue'); i.line([(10, 9), (13, 12)], 'steel')
        i.poly([(1, 3), (14, 1), (14, 3), (1, 6)], 'iron')
    elif v == 3:    # needle with thread loop
        i.line([(3, 13), (12, 2)], 'steel'); i.px(12, 2, 'steel')
        i.ellipse(3, 2, 10, 9, 'red'); i.ellipse(5, 4, 8, 7, 'red'); i.clear(5, 4, 8, 7)
    else:           # pincushion
        i.ellipse(2, 5, 13, 13, 'red'); i.rect(2, 11, 13, 13, 'wood')
        for (x, y) in ((5, 3), (8, 2), (11, 4)): i.line([(x, y), (x + 1, y + 4)], 'steel')
    return i

@item("Pano rasgado")
def torn(v):
    i = Icon()
    mat = ['beige', 'grey', 'cloth', 'beige', 'beige'][v]
    if v in (0, 1, 2):
        i.poly([(2, 3), (6, 2), (10, 3), (14, 2), (13, 8), (14, 13), (9, 12), (5, 14), (1, 12), (2, 7)], mat)
        for (x, y) in ((4, 13), (8, 12), (12, 13), (13, 6)): i.clearpx(x, y)
        if v == 2:
            for y in (5, 9): i.line([(3, y), (13, y)], 'red')
        else:
            i.line([(4, 6), (8, 10)], 'leather' if v == 0 else 'black')
    elif v == 3:    # folded square
        i.rect(2, 3, 13, 12, mat); i.poly([(2, 3), (9, 3), (2, 10)], 'cloth')
        i.clearpx(13, 12); i.clearpx(12, 12); i.clearpx(13, 11)
    else:           # knotted strip
        i.line([(1, 12), (6, 7)], mat, 3); i.line([(9, 7), (14, 3)], mat, 3); i.ellipse(5, 5, 10, 10, mat)
        i.ellipse(6, 6, 9, 9, 'beige')
    return i

@item("Tala")
def splint(v):
    i = Icon()
    wrap = ['cloth', 'cloth', 'red', 'cloth', 'cloth'][v]
    if v in (0, 2):     # two horizontal boards with wraps
        i.rect(1, 4, 14, 6, 'wood'); i.rect(1, 9, 14, 11, 'wood')
        for x in (3, 10): i.rect(x, 3, x + 2, 12, wrap)
    elif v == 1:        # diagonal
        i.line([(2, 12), (12, 2)], 'wood', 3); i.line([(4, 14), (14, 4)], 'wood', 3)
        for (x, y) in ((5, 8), (9, 4)): i.rect(x, y, x + 3, y + 3, wrap)
    elif v == 3:        # vertical boards
        i.rect(4, 1, 6, 14, 'wood'); i.rect(9, 1, 11, 14, 'wood')
        for y in (3, 10): i.rect(3, y, 12, y + 2, wrap)
    else:               # single board + rolled strip
        i.rect(2, 2, 6, 14, 'wood'); i.ellipse(8, 6, 14, 12, 'cloth'); i.ellipse(10, 8, 12, 10, 'grey')
        i.rect(1, 6, 7, 8, 'cloth')
    return i

# ---------------------------------------------------------------- keepsakes: family
@item("Braçadeiras reforçadas")
def bracer(v):
    i = Icon()
    leather = ['leather', 'dleather', 'leather', 'leather', 'dleather'][v]
    spike = 'iron' if v != 3 else 'steel'
    if v in (0, 1, 3):
        i.poly([(2, 5), (13, 4), (13, 11), (2, 12)], leather)
        i.line([(2, 7), (13, 6)], 'dleather'); i.line([(2, 10), (13, 9)], 'dleather')
        for x in (4, 8, 12):
            i.poly([(x - 1, 4), (x + 1, 4), (x, 1)], spike)
            i.poly([(x - 1, 12), (x + 1, 12), (x, 14)], spike)
    elif v == 2:
        i.ellipse(1, 4, 14, 12, leather); i.ellipse(4, 6, 11, 10, 'black')
        for (x, y) in ((7, 2), (2, 7), (13, 7), (7, 13)): i.px(x, y, spike)
        for (x, y) in ((4, 4), (10, 4), (4, 11), (10, 11)): i.rect(x, y, x, y, spike)
    else:
        i.rect(3, 3, 12, 13, leather)
        for y in (5, 8, 11):
            i.line([(3, y), (12, y)], 'iron')
        for x in (5, 10): i.px(x, 2, spike); i.px(x, 1, spike)
    return i

@item("Cristal de safira")
def sapphire(v):
    i = Icon()
    m = ['blue', 'cyan', 'blue', 'violet', 'blue'][v]
    if v in (0, 1, 3):
        i.poly([(7, 1), (12, 5), (10, 14), (5, 14), (3, 5)], m)
        i.line([(7, 1), (7, 14)], m)
        i.dot(6, 4, (230, 245, 255)); i.dot(6, 5, (190, 225, 255))
    elif v == 2:     # cluster
        i.poly([(6, 2), (9, 6), (8, 14), (4, 14), (3, 6)], m)
        i.poly([(11, 6), (13, 9), (12, 14), (9, 14), (9, 9)], 'cyan')
        i.poly([(2, 9), (4, 11), (3, 14), (1, 14)], 'cyan')
    else:            # chipped oval gem in iron setting
        i.ellipse(2, 3, 13, 13, 'iron'); i.ellipse(4, 5, 11, 11, m)
        i.clearpx(11, 5); i.clearpx(12, 5)
    return i

@item("Botas reforçadas")
def boots(v):
    i = Icon()
    lea = ['leather', 'dleather', 'leather', 'beige', 'leather'][v]
    i.rect(5, 2, 10, 10, lea)
    i.poly([(5, 10), (14, 10), (14, 13), (5, 13)], lea)
    i.rect(5, 12, 14, 13, 'dleather')
    i.rect(5, 2, 10, 3, 'iron' if v != 4 else 'gold')
    if v != 3:
        i.rect(5, 6, 10, 7, 'iron')
    # little cloud wings (hermes)
    cl = 'cloth'
    if v in (0, 1, 3):
        i.ellipse(1, 4, 5, 7, cl); i.ellipse(0, 6, 4, 9, cl)
    elif v == 2:
        i.poly([(5, 4), (1, 2), (0, 5), (2, 6), (0, 8), (5, 8)], 'feather' if False else cl)
    else:
        i.ellipse(0, 3, 5, 8, 'gold')
    return i

@item("Aljava de couro")
def quiver(v):
    i = Icon()
    lea = ['leather', 'dleather', 'leather', 'beige', 'leather'][v]
    fl = ['red', 'cloth', 'green', 'red', 'cloth'][v]
    if v in (0, 1, 2, 3):
        i.poly([(4, 4), (10, 4), (11, 14), (5, 14)], lea)
        i.line([(4, 7), (10, 7)], 'dleather'); i.line([(5, 11), (11, 11)], 'dleather')
        for x in (5, 7, 9):
            i.line([(x, 1), (x, 3)], fl)
        i.line([(12, 2), (3, 13)], 'dleather')   # strap
    else:   # quiver lying diagonal
        i.line([(3, 13), (11, 5)], lea, 4)
        for (x, y) in ((11, 2), (13, 3), (13, 5)): i.line([(x, y), (x - 1, y + 2)], fl)
    return i

@item("Luvas finas de couro")
def wraps(v):
    i = Icon()
    m = ['cloth', 'cloth', 'beige', 'cloth', 'cloth'][v]
    if v in (0, 2, 3):
        i.rect(4, 2, 11, 13, m)
        for y in (4, 7, 10): i.line([(4, y), (11, y + 1)], 'beige' if m == 'cloth' else 'leather')
        i.rect(1, 6, 4, 9, m)   # thumb
        if v == 3: i.rect(4, 12, 11, 13, 'red')
    elif v == 1:
        i.ellipse(2, 3, 9, 12, m); i.ellipse(6, 5, 13, 14, m)
        i.ellipse(4, 5, 7, 10, 'grey'); i.clear(5, 6, 6, 9)
    else:   # fist
        i.rect(3, 4, 12, 12, m)
        for x in (5, 7, 9): i.line([(x, 4), (x, 7)], 'beige')
        i.rect(3, 12, 12, 14, 'leather')
    return i

@item("Vela abençoada")
def candle(v):
    i = Icon()
    holder = ['gold', 'brass', 'iron', 'gold', 'brass'][v]
    i.ellipse(2, 11, 13, 14, holder)
    i.rect(5, 6, 10, 12, 'wax')
    i.ellipse(11, 9, 14, 12, holder); i.clearpx(12, 10)    # finger ring
    i.poly([(7, 1), (9, 3), (9, 5), (6, 5), (6, 3)], 'flame')
    i.dot(7, 4, (255, 255, 230))
    if v == 1: i.px(6, 7, 'wax'); i.px(10, 9, 'wax')
    if v == 3:
        for (x, y) in ((3, 2), (12, 3), (2, 6)): i.dot(x, y, (255, 240, 160)); i.px(x, y, 'gold')
    if v == 4: i.rect(5, 6, 10, 7, 'red')
    return i

# ---------------------------------------------------------------- friends
@item("Carne seca")
def jerky(v):
    i = Icon()
    if v in (0, 1, 2):
        for k, y in enumerate((3, 7, 11) if v != 2 else (4, 9)):
            i.poly([(2, y), (13, y - 1), (14, y + 2), (3, y + 3)], 'meat')
            i.line([(3, y + 1), (13, y)], 'fat')
    elif v == 3:     # tied bundle
        for x in (3, 6, 9): i.rect(x, 2, x + 3, 13, 'meat')
        i.rect(2, 7, 13, 8, 'leather')
    else:            # wrapped in paper
        i.poly([(2, 4), (13, 2), (14, 12), (3, 14)], 'paper')
        i.poly([(5, 5), (11, 4), (12, 10), (6, 11)], 'meat')
        i.line([(6, 7), (11, 6)], 'fat')
    return i

@item("Punhado de runas")
def runes(v):
    i = Icon()
    m = ['rune', 'violet', 'rune', 'rune', 'violet'][v]
    stones = [((2, 7, 7, 12), (4, 9)), ((7, 3, 12, 8), (9, 5)), ((9, 9, 14, 14), (11, 11))]
    if v == 3: stones = [((3, 3, 9, 9), (6, 6)), ((7, 8, 13, 14), (10, 11))]
    if v == 4: stones = [((1, 9, 5, 13), (3, 11)), ((5, 4, 10, 9), (7, 6)), ((10, 8, 14, 12), (12, 10)), ((6, 10, 10, 14), (8, 12))]
    for (box, c) in stones:
        if v == 2: i.rect(*box, m)
        else: i.ellipse(*box, m)
    for (box, c) in stones:
        i.dot(c[0], c[1], (255, 220, 255)); i.dot(c[0] + 1, c[1], (240, 200, 255)); i.dot(c[0], c[1] + 1, (240, 200, 255))
    return i

@item("Polimento de lâmina")
def polish(v):
    i = Icon()
    oil = ['amber', 'amber', 'glass', 'amber', 'gold'][v]
    i.ellipse(2, 5, 9, 13, oil); i.rect(4, 2, 7, 5, 'cork' if v != 2 else 'iron')
    if v != 3:
        i.poly([(9, 8), (14, 7), (14, 13), (8, 14)], 'cloth')
        i.line([(10, 10), (13, 9)], 'beige')
    else:
        i.line([(9, 13), (14, 3)], 'steel'); i.px(14, 2, 'steel')
    if v == 4: i.dot(4, 8, (255, 255, 220))
    return i

@item("Flechas de aço")
def arrows(v):
    i = Icon()
    shaft = ['wood', 'iron', 'wood', 'wood', 'dleather'][v]
    tip = 'steel'
    fl = ['cloth', 'cloth', 'red', 'black', 'cloth'][v]
    n = 1 if v in (0, 1) else 2 if v in (2, 4) else 3
    for k in range(n):
        o = k * 3
        i.line([(2 + o, 13), (11 + o, 4) if o == 0 else (11, 4 + o)], shaft)
        tx, ty = (11 + o, 4) if o == 0 else (11, 4 + o)
        i.poly([(tx, ty - 1), (tx + 2, ty - 2), (tx + 1, ty + 1)], tip)
        i.line([(1 + o, 12), (2 + o, 14)] if o == 0 else [(1, 12 - o), (2, 14 - o)], fl)
    return i

@item("Pano reforçado")
def trainer(v):
    i = Icon()
    m = ['cloth', 'cloth', 'beige', 'cloth', 'grey'][v]
    stripe = ['red', 'blue', 'red', 'green', 'red'][v]
    if v in (0, 1, 2):
        i.ellipse(1, 4, 14, 12, m); i.rect(6, 4, 9, 12, stripe)
        i.ellipse(5, 7, 10, 9, 'grey'); i.clear(6, 8, 9, 8)
    elif v == 3:
        i.rect(2, 3, 13, 12, m); i.rect(2, 6, 13, 8, stripe)
        for x in (3, 6, 9, 12): i.px(x, 13, m)
    else:
        i.poly([(1, 10), (6, 3), (14, 6), (9, 13)], m); i.line([(4, 7), (11, 10)], stripe, 2)
    return i

@item("Folhas de chá")
def tea(v):
    i = Icon()
    m = ['leaf', 'green', 'leaf', 'leaf', 'leaf'][v]
    if v in (0, 1):
        i.poly([(7, 1), (11, 5), (9, 10), (6, 10), (4, 5)], m); i.line([(7, 2), (7, 14)], 'green')
        i.poly([(3, 7), (6, 10), (3, 13), (1, 10)], m); i.poly([(11, 8), (14, 10), (12, 13), (9, 11)], m)
    elif v == 2:   # in a small cup
        i.ellipse(2, 7, 13, 14, 'cloth'); i.ellipse(3, 7, 12, 9, 'amber')
        i.poly([(6, 1), (9, 3), (8, 7), (5, 6)], m)
    elif v == 3:   # bundle tied
        for x in (3, 6, 9): i.poly([(x, 2), (x + 3, 2), (x + 2, 10), (x + 1, 10)], m)
        i.rect(3, 9, 12, 10, 'leather'); i.line([(7, 10), (7, 14)], 'green')
    else:          # dried brown leaves
        i.poly([(7, 1), (11, 5), (9, 10), (6, 10), (4, 5)], 'beige'); i.line([(7, 2), (7, 14)], 'leather')
        i.poly([(11, 8), (14, 10), (12, 13), (9, 11)], 'leaf')
    return i

# ---------------------------------------------------------------- treasure
@item("Bainha sem alça")
def scabbard(v):
    i = Icon()
    body = ['purple', 'purple', 'dleather', 'purple', 'black'][v]
    tip = ['violet', 'gold', 'iron', 'violet', 'violet'][v]
    i.line([(3, 13), (12, 3)], body, 3)
    i.poly([(11, 2), (14, 1), (13, 4)], tip)          # throat
    i.poly([(1, 13), (3, 11), (4, 14)], tip)          # chape
    if v in (0, 3):
        i.line([(6, 10), (8, 8)], tip)
    if v == 3: i.px(7, 9, 'gold')
    return i

@item("Página arrancada")
def page(v):
    i = Icon()
    pap = ['paper', 'paper', 'beige', 'paper', 'paper'][v]
    i.poly([(2, 2), (13, 2), (13, 7), (11, 9), (13, 11), (12, 14), (2, 14)], pap)
    ink = (40, 110, 220) if v != 3 else (60, 160, 255)
    rows = [(4, 4), (4, 7), (4, 10)] if v != 4 else [(4, 4), (4, 8)]
    for (x, y) in rows:
        for k in range(0, 7, 2): i.dot(x + k, y, ink); i.dot(x + k, y + 1, ink)
    if v == 1: i.dot(8, 12, ink); i.dot(9, 12, ink)
    if v == 3:
        for (x, y) in ((3, 3), (11, 12)): i.dot(x, y, (180, 230, 255))
    return i

@item("Rubi rachado")
def ruby(v):
    i = Icon()
    if v in (0, 1, 2):
        i.poly([(4, 2), (11, 2), (14, 6), (7, 14), (1, 6)], 'ruby')
        i.line([(1, 6), (14, 6)], 'red')
    elif v == 3:
        i.ellipse(2, 2, 13, 13, 'ruby')
    else:
        i.poly([(7, 1), (13, 7), (7, 14), (2, 7)], 'ruby')
    crack = [(8, 3), (7, 5), (8, 7), (6, 9), (7, 11)]
    if v == 1: crack = [(4, 4), (6, 6), (6, 8), (9, 10)]
    for (x, y) in crack: i.dot(x, y, (10, 5, 5))
    if v == 2:
        for (x, y) in ((7, 4), (7, 6), (6, 8), (7, 10)): i.dot(x + 1, y, (10, 5, 5))
    return i

@item("Linha de costura")
def thread(v):
    i = Icon()
    th = ['wax', 'cloth', 'beige', 'blue', 'wax'][v]
    i.rect(4, 2, 11, 3, 'wood'); i.rect(5, 4, 10, 11, th); i.rect(4, 12, 11, 13, 'wood')
    for y in (5, 7, 9): i.line([(5, y), (10, y)], 'beige' if th != 'blue' else 'cyan')
    if v in (1, 4): i.line([(10, 8), (14, 13)], th)
    if v == 2: i.line([(1, 3), (4, 10)], 'steel')
    return i

@item("Óleo de manutenção")
def oil(v):
    i = Icon()
    can = ['iron', 'brass', 'amber', 'iron', 'leather'][v]
    if v in (0, 1):
        i.ellipse(2, 6, 12, 14, can); i.line([(9, 7), (14, 2)], can); i.rect(5, 3, 8, 6, can)
    elif v == 2:
        i.rect(6, 1, 9, 3, 'cork'); i.ellipse(3, 4, 12, 14, can)
    elif v == 3:
        i.rect(3, 4, 12, 14, can); i.rect(6, 1, 9, 4, 'iron'); i.rect(4, 7, 11, 11, 'red')
    else:
        i.ellipse(2, 3, 13, 14, can); i.rect(6, 1, 9, 3, 'cork')
    i.dot(4, 9, (255, 250, 220))
    return i

@item("Terço partido")
def rosary(v):
    i = Icon()
    bead = ['wood', 'ruby', 'bone', 'wood', 'black'][v]
    cross = ['gold', 'iron', 'gold', 'wood', 'gold'][v]
    pts = [(4, 2), (7, 1), (10, 2), (12, 4), (12, 7), (2, 4), (2, 7), (3, 9)]
    if v == 3: pts = pts[:-1]
    for (x, y) in pts:
        i.rect(x, y, x + 1, y + 1, bead)
    i.rect(8, 8, 9, 14, cross); i.rect(6, 10, 11, 11, cross)
    if v != 2: i.px(11, 9, bead)
    return i

# ---------------------------------------------------------------- childhood
@item("Espada de madeira")
def woodsword(v):
    i = Icon()
    w = ['wood', 'beige', 'wood', 'wood', 'leather'][v]
    i.line([(5, 10), (13, 2)], w, 3)                     # blade
    i.px(13, 1, w); i.px(14, 2, w)
    i.line([(2, 9), (6, 13)], 'dleather', 2)             # guard
    i.line([(1, 14), (4, 11)], 'leather', 2)             # grip
    wrap = ['cloth', 'red', 'cloth', 'cloth', 'cloth'][v]
    for (x, y) in ((7, 8), (8, 7)): i.px(x, y, wrap)     # crossed wraps linking blade and guard
    i.px(6, 9, wrap); i.px(9, 8, wrap)
    if v == 2: i.px(3, 12, wrap)
    if v == 3:
        for (x, y) in ((10, 4), (11, 5)): i.dot(x, y, (90, 55, 25))
    return i

@item("Folha rabiscada")
def scribble(v):
    i = Icon()
    pap = ['paper', 'beige', 'paper', 'paper', 'paper'][v]
    i.poly([(3, 1), (13, 2), (12, 14), (2, 13)], pap)
    ink = (200, 30, 30)
    marks = [(5, 4), (6, 5), (7, 4), (9, 5), (10, 4), (5, 8), (6, 7), (8, 8), (9, 7), (10, 8), (5, 11), (7, 11), (8, 10)]
    if v == 2: marks = [(x + (y % 2), y) for (x, y) in marks]
    if v == 3: marks = [(6, 6), (7, 6), (8, 6), (6, 7), (8, 7), (6, 8), (7, 8), (8, 8), (7, 10), (7, 4)]
    for (x, y) in marks: i.dot(x, y, ink)
    if v == 4: i.poly([(10, 1), (13, 2), (13, 5)], 'beige')
    return i

@item("Arame torto")
def wire(v):
    i = Icon()
    m = ['iron', 'brass', 'iron', 'steel', 'iron'][v]
    if v in (0, 1, 3):
        i.ellipse(2, 2, 12, 12, m); i.ellipse(5, 5, 9, 9, 'wood'); i.clear(6, 6, 8, 8)
        for k in range(3, 11, 2): i.dot(k, 3 + (k % 3), (40, 40, 48))
        i.line([(11, 10), (13, 12), (12, 14)], m)
    elif v == 2:
        i.line([(2, 12), (5, 3), (8, 12), (11, 3), (13, 9)], m)
    else:
        for r in range(3):
            i.ellipse(2 + r * 2, 2 + r * 2, 13 - r * 2, 13 - r * 2, m)
            i.clear(3 + r * 2, 3 + r * 2, 12 - r * 2, 12 - r * 2)
    return i

@item("Pena de rapina desgastada")
def feather(v):
    i = Icon()
    m = ['feather', 'feather', 'black', 'feather', 'dleather'][v]
    i.poly([(13, 1), (14, 3), (8, 11), (3, 13), (5, 8)], m)
    i.line([(2, 14), (13, 2)], 'bone' if v != 1 else 'grey')
    for (x, y) in ((9, 7), (6, 10)): i.clearpx(x + 2, y)
    if v == 3:
        for (x, y) in ((11, 3), (9, 5)): i.dot(x, y, (70, 70, 100))
    if v == 4: i.px(14, 1, 'leather')
    return i

@item("Moeda antiga")
def coin(v):
    i = Icon()
    m = ['brass', 'brass', 'gold', 'amber', 'brass'][v]
    if v != 4:
        i.ellipse(2, 2, 13, 13, m); i.ellipse(4, 4, 11, 11, m)
    else:
        i.ellipse(1, 4, 10, 13, m); i.ellipse(6, 2, 14, 10, m)
    dark = (90, 60, 20)
    for (x, y) in ((6, 5), (7, 5), (8, 5), (6, 6), (6, 7), (7, 7), (8, 7), (8, 8), (6, 9), (7, 9), (8, 9)) if v != 2 else ((7, 5), (6, 6), (8, 6), (6, 7), (8, 7), (6, 8), (8, 8), (7, 9)):
        i.dot(x, y, dark)
    if v == 1: i.clearpx(12, 4); i.clearpx(12, 5)
    return i

@item("Flor seca")
def clover(v):
    i = Icon()
    m = ['orange', 'orange', 'amber', 'leaf', 'orange'][v]
    import math
    for k in range(5):
        a = -math.pi / 2 + k * 2 * math.pi / 5
        cx, cy = 7.5 + 3.6 * math.cos(a), 6.5 + 3.6 * math.sin(a)
        i.ellipse(int(cx - 2), int(cy - 2), int(cx + 2), int(cy + 2), m)
    i.ellipse(6, 5, 9, 8, 'amber' if m != 'amber' else 'orange')
    i.line([(7, 9), (6, 14)], 'green')
    if v in (0, 2, 4):    # bitten
        i.clearpx(11, 3); i.clearpx(12, 4); i.clearpx(12, 3)
    if v == 1:
        i.clearpx(3, 8); i.clearpx(3, 9)
    return i

ORDER_MED = ["Bandagem", "Álcool", "Kit de costura", "Pano rasgado", "Tala"]
ORDER_KEEP = ["Braçadeiras reforçadas", "Cristal de safira", "Botas reforçadas", "Aljava de couro", "Luvas finas de couro", "Vela abençoada",
              "Carne seca", "Punhado de runas", "Polimento de lâmina", "Flechas de aço", "Pano reforçado", "Folhas de chá",
              "Bainha sem alça", "Página arrancada", "Rubi rachado", "Linha de costura", "Óleo de manutenção", "Terço partido",
              "Espada de madeira", "Folha rabiscada", "Arame torto", "Pena de rapina desgastada", "Moeda antiga", "Flor seca"]

def render(name, v):
    return R[name](v).render()

if __name__ == '__main__':
    from PIL import Image
    names = ORDER_MED + ORDER_KEEP
    pv = Image.new('RGBA', (5 * 18 + 2, len(names) * 18), (70, 70, 70, 255))
    for r, n in enumerate(names):
        for v in range(5):
            pv.alpha_composite(render(n, v), (v * 18 + 1, r * 18 + 1))
    pv.resize((pv.width * 5, pv.height * 5), Image.NEAREST).save(sys.argv[1])
