# seshpd 952: rare variants for mobs that had none (same frames, recoloured sheets)
#   seshpd_bat_rare.png    morcego pálido: bone-white body, crimson wings, red eyes
#   seshpd_dm100_rare.png  DM-100 sobrecarregado: dark rusted bronze, red-hot eye (both rows)
#   seshpd_ghoul_rare.png  carniçal pútrido: grey-green rotten skin, darker rags
#   seshpd_golem_rare.png  golem rúnico: pale blue-grey stone, glowing cyan runes
import colorsys, sys
from PIL import Image

D = 'core/src/main/assets/sprites/'


def lum(r, g, b): return 0.299 * r + 0.587 * g + 0.114 * b


def ramp(cols, t):
    t = max(0.0, min(1.0, t)) * (len(cols) - 1)
    i = min(int(t), len(cols) - 2); f = t - i
    a, b = cols[i], cols[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))


def recolor(src, dst, fn):
    im = Image.open(D + src).convert('RGBA'); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a or (r, g, b) == (0, 0, 0): continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            out = fn(r, g, b, h, s, v)
            if out: px[x, y] = tuple(out) + (a,)
    im.save(D + dst)
    return im


def bat(r, g, b, h, s, v):
    if s > 0.5 and (h < 0.05 or h > 0.92):           # red: eyes bright, wing membranes crimson
        return (255, 70, 60) if v > 0.75 else ramp([(70, 6, 24), (150, 20, 50)], v / 0.75)
    return ramp([(96, 88, 100), (170, 162, 172), (226, 220, 222)], v / 0.45)   # dark body -> pale


def dm100(r, g, b, h, s, v):
    if s > 0.35 and v > 0.45:                         # the eye (yellow or cyan) -> red-hot
        return ramp([(150, 30, 10), (255, 110, 40), (255, 220, 150)], (v - 0.45) / 0.55)
    return ramp([(40, 26, 18), (92, 58, 34), (150, 98, 54), (196, 150, 96)], v)   # grey metal -> rusted bronze


def ghoul(r, g, b, h, s, v):
    if s < 0.18:                                      # pale skin -> grey-green rot
        return ramp([(40, 52, 34), (88, 104, 70), (138, 152, 106), (178, 186, 140)], v)
    if s > 0.5 and (h < 0.05 or h > 0.9):             # red eyes stay, brighter
        return (230, 60, 40)
    return ramp([(26, 22, 18), (60, 48, 36), (92, 74, 52)], v)   # rags darker


def golem(r, g, b, h, s, v):
    if s > 0.4 and 0.08 < h < 0.2:                    # gold runes -> cyan glow
        return ramp([(40, 150, 190), (130, 240, 255)], v)
    return ramp([(38, 44, 58), (78, 90, 110), (122, 136, 158), (170, 184, 204)], v / 0.6)   # stone -> blue-grey


def bat_sheet():
    """the bat is drawn in pure black: inner black (not touching transparency) is body, the rest is outline"""
    im = Image.open(D + 'bat.png').convert('RGBA'); px = im.load(); out = im.copy(); po = out.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a: continue
            if (r, g, b) == (0, 0, 0):
                inner = all(0 <= x + dx < im.width and 0 <= y + dy < im.height and px[x + dx, y + dy][3]
                            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if inner: po[x, y] = (150, 142, 150, a)
            elif (r, g, b) == (26, 26, 26): po[x, y] = (214, 208, 212, a)
            elif r < 80: po[x, y] = (120, 16, 40, a)                     # wing membrane
            else: po[x, y] = (255, 60, 50, a)                            # eyes
    out.save(D + 'seshpd_bat_rare.png')
    return out


imgs = [bat_sheet(), recolor('dm100.png', 'seshpd_dm100_rare.png', dm100),
        recolor('ghoul.png', 'seshpd_ghoul_rare.png', ghoul), recolor('golem.png', 'seshpd_golem_rare.png', golem)]
if len(sys.argv) > 1:
    orig = [Image.open(D + f).convert('RGBA') for f in ('bat.png', 'dm100.png', 'ghoul.png', 'golem.png')]
    W = 256; H = sum(o.height * 2 + 6 for o in orig)
    pv = Image.new('RGBA', (W, H), (60, 60, 66, 255)); y = 0
    for o, n in zip(orig, imgs):
        pv.alpha_composite(o, (0, y)); y += o.height + 1
        pv.alpha_composite(n, (0, y)); y += n.height + 5
    pv.resize((W * 4, H * 4), Image.NEAREST).save(sys.argv[1])
