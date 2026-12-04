# seshpd: rare variants for mobs that had none (same frames, recoloured sheets), each in 3 looks
#   seshpd_bat_rare[_2,_3].png    morcego pálido: bone/ashen/dusk body, crimson/violet/ember wings
#   seshpd_dm100_rare[...].png    DM-100 sobrecarregado: rusted bronze / blackened iron / verdigris copper
#   seshpd_ghoul_rare[...].png    carniçal pútrido: rot green / bruised purple / jaundiced yellow
#   seshpd_golem_rare[...].png    golem rúnico: blue-grey with cyan / slate with violet / sandstone with green runes
#   seshpd_shaman_rare.png        xamãs raros: row 0 white mask (shadow magic), row 1 black mask (light magic)
import colorsys, sys
from PIL import Image

D = 'core/src/main/assets/sprites/'


def ramp(cols, t):
    t = max(0.0, min(1.0, t)) * (len(cols) - 1)
    i = min(int(t), len(cols) - 2); f = t - i
    a, b = cols[i], cols[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))


def recolor(src, fn):
    im = Image.open(D + src).convert('RGBA'); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a or (r, g, b) == (0, 0, 0): continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            out = fn(r, g, b, h, s, v)
            if out: px[x, y] = tuple(out) + (a,)
    return im


def suffix(k): return '' if k == 0 else '_%d' % (k + 1)


# ---- bat (drawn in pure black: inner black is body, black touching transparency is outline)
BAT = [((150, 142, 150), (214, 208, 212), (120, 16, 40), (255, 60, 50)),     # pale, crimson
       ((112, 108, 120), (176, 172, 186), (78, 30, 110), (210, 120, 255)),   # ashen, violet
       ((132, 112, 96), (196, 176, 150), (140, 60, 14), (255, 170, 60))]     # dusk, ember


def bat(k):
    body, hi, wing, eye = BAT[k]
    im = Image.open(D + 'bat.png').convert('RGBA'); px = im.load(); out = im.copy(); po = out.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a: continue
            if (r, g, b) == (0, 0, 0):
                inner = all(0 <= x + dx < im.width and 0 <= y + dy < im.height and px[x + dx, y + dy][3]
                            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if inner: po[x, y] = body + (a,)
            elif (r, g, b) == (26, 26, 26): po[x, y] = hi + (a,)
            elif r < 80: po[x, y] = wing + (a,)
            else: po[x, y] = eye + (a,)
    return out


DM = [([(40, 26, 18), (92, 58, 34), (150, 98, 54), (196, 150, 96)], [(150, 30, 10), (255, 110, 40), (255, 220, 150)]),
      ([(22, 22, 26), (48, 46, 52), (82, 78, 86), (120, 114, 122)], [(170, 70, 0), (255, 160, 30), (255, 240, 170)]),
      ([(24, 50, 44), (50, 96, 82), (86, 146, 120), (140, 196, 164)], [(160, 160, 170), (230, 240, 255), (255, 255, 255)])]


def dm(k):
    metal, eye = DM[k]
    def fn(r, g, b, h, s, v):
        if s > 0.35 and v > 0.45: return ramp(eye, (v - 0.45) / 0.55)
        return ramp(metal, v)
    return recolor('dm100.png', fn)


GH = [([(40, 52, 34), (88, 104, 70), (138, 152, 106), (178, 186, 140)], (230, 60, 40)),
      ([(46, 30, 50), (90, 64, 96), (138, 108, 140), (182, 156, 180)], (250, 220, 90)),
      ([(62, 54, 22), (118, 106, 48), (170, 158, 86), (212, 202, 132)], (200, 40, 30))]


def ghoul(k):
    skin, eye = GH[k]
    def fn(r, g, b, h, s, v):
        if s < 0.18: return ramp(skin, v)
        if s > 0.5 and (h < 0.05 or h > 0.9): return eye
        return ramp([(26, 22, 18), (60, 48, 36), (92, 74, 52)], v)
    return recolor('ghoul.png', fn)


GO = [([(38, 44, 58), (78, 90, 110), (122, 136, 158), (170, 184, 204)], [(40, 150, 190), (130, 240, 255)]),
      ([(30, 30, 40), (62, 62, 78), (98, 96, 116), (138, 134, 156)], [(130, 50, 200), (220, 150, 255)]),
      ([(70, 52, 34), (122, 96, 64), (168, 140, 100), (208, 184, 140)], [(40, 160, 70), (150, 255, 150)])]


def golem(k):
    stone, rune = GO[k]
    def fn(r, g, b, h, s, v):
        if s > 0.4 and 0.08 < h < 0.2: return ramp(rune, v)
        return ramp(stone, v / 0.6)
    return recolor('golem.png', fn)


def shamans():
    """from the red-mask row: row 0 white mask, row 1 black mask (eye holes glow pale gold)"""
    src = Image.open(D + 'shaman.png').convert('RGBA')
    out = Image.new('RGBA', (src.width, 30), (0, 0, 0, 0))
    row = src.crop((0, 0, src.width, 15))   # frames are 12x15
    for k, (mask, holes) in enumerate((([(150, 150, 160), (212, 212, 220), (250, 250, 252)], None),
                                       ([(14, 12, 18), (36, 32, 42), (64, 58, 72)], (255, 230, 140)))):
        im = row.copy(); px = im.load(); orig = row.load()
        def is_mask(x, y):
            if not (0 <= x < im.width and 0 <= y < im.height): return False
            r, g, b, a = orig[x, y]
            if not a: return False
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            return s > 0.65 and (h <= 0.055 or h > 0.94)
        for y in range(im.height):
            for x in range(im.width):
                r, g, b, a = orig[x, y]
                if not a: continue
                if is_mask(x, y):
                    v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)[2]
                    px[x, y] = ramp(mask, (v - 0.4) / 0.45) + (a,)
                elif holes and (r, g, b) == (0, 0, 0) and sum(is_mask(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))) >= 2:
                    px[x, y] = holes + (a,)     # eye holes glow behind the black mask
        out.alpha_composite(im, (0, 15 * k))
    out.save(D + 'seshpd_shaman_rare.png')
    return out


sheets = []
for k in range(3):
    for name, fn in (('bat', bat), ('dm100', dm), ('ghoul', ghoul), ('golem', golem)):
        im = fn(k); im.save(D + 'seshpd_%s_rare%s.png' % (name, suffix(k))); sheets.append(im)
sh = shamans()

if len(sys.argv) > 1:
    W = 256
    order = [sheets[i * 4 + j] for j in range(4) for i in range(3)]   # by mob, 3 looks each
    H = sum(o.height + 2 for o in order) + sh.height + 8
    pv = Image.new('RGBA', (W, H), (60, 60, 66, 255)); y = 0
    for n, o in enumerate(order):
        pv.alpha_composite(o.crop((0, 0, min(W, o.width), o.height)), (0, y)); y += o.height + (6 if n % 3 == 2 else 1)
    pv.alpha_composite(sh, (0, y))
    pv.resize((W * 4, H * 4), Image.NEAREST).save(sys.argv[1])
