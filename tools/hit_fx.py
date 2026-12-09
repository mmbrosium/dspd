"""DSPD 967 - hit effects sheet (our own art; Chrono Trigger used only as a reference for timing and feel).

sprites/seshpd_hitfx.png, 48x48 frames, 5 frames per row, effect centred on the frame (drawn on the TARGET):
  rows 0-4   blunt  tier 1-5   (white star -> sparkles -> shock ring -> fire burst -> burst + light pillar)
  rows 5-9   cut    tier 1-5   (thin crescent -> thick -> with echo -> cross -> big glowing crescent + shards)
  rows 10-14 pierce tier 1-5   (spark -> diamond -> star + ring -> double ring -> big star + speed lines)
  rows 15-21 enemy contact: bite, claw, pinch, sting, smash, whip, spit
Cut/pierce are drawn in white/grey so the game can tint them by the weapon's strength; blunt and enemy effects have
their own colours.

  python3 tools/hit_fx.py preview.png          -> preview board
  python3 tools/hit_fx.py --apply preview.png  -> also writes the sheet
"""
import math
import sys
from PIL import Image, ImageDraw

F = 48
N = 5
W = (255, 255, 255, 255)
CREAM = (255, 246, 214, 255)
PALE = (214, 226, 240, 255)
GREY = (150, 164, 184, 255)
Y1 = (255, 248, 176, 255)
Y2 = (255, 214, 72, 255)
O1 = (246, 140, 40, 255)
R1 = (196, 56, 30, 255)
DK = (90, 30, 20, 255)


def put(im, x, y, c):
    x, y = int(round(x)), int(round(y))
    if 0 <= x < im.width and 0 <= y < im.height and c is not None:
        if c[3] < 255:
            o = im.getpixel((x, y))
            if o[3] > 0:
                a = c[3] / 255
                c = tuple(int(o[i] * (1 - a) + c[i] * a) for i in range(3)) + (max(o[3], c[3]),)
        im.putpixel((x, y), c)


def fade(c, a):
    return c[:3] + (int(c[3] * a),)


def star4(im, cx, cy, ln, wd, core=W, edge=None):
    """4-point star: long thin rays"""
    for y in range(-ln, ln + 1):
        for x in range(-ln, ln + 1):
            d1 = abs(x) / max(1, ln) + abs(y) / max(0.6, wd)
            d2 = abs(y) / max(1, ln) + abs(x) / max(0.6, wd)
            d = min(d1, d2)
            if d <= 1:
                put(im, cx + x, cy + y, core if d < 0.55 or edge is None else edge)


def diag_star(im, cx, cy, ln, c):
    for i in range(-ln, ln + 1):
        put(im, cx + i, cy + i, c)
        put(im, cx + i, cy - i, c)


def ring(im, cx, cy, r, w, c, gap=0.0, seed=0):
    for y in range(-int(r) - 2, int(r) + 3):
        for x in range(-int(r) - 2, int(r) + 3):
            d = math.hypot(x, y)
            if r - w <= d <= r:
                if gap > 0:
                    a = (math.atan2(y, x) + seed) % (math.pi / 3)
                    if a < gap * math.pi / 3:
                        continue
                put(im, cx + x, cy + y, c)


def disc(im, cx, cy, r, c):
    for y in range(-int(r) - 1, int(r) + 2):
        for x in range(-int(r) - 1, int(r) + 2):
            if math.hypot(x, y) <= r:
                put(im, cx + x, cy + y, c)


def sparkle(im, x, y, s=1, c=W):
    put(im, x, y, c)
    for i in range(1, s + 1):
        cc = c if i < s else fade(c, 0.6)
        put(im, x + i, y, cc); put(im, x - i, y, cc); put(im, x, y + i, cc); put(im, x, y - i, cc)


def crescent(im, cx, cy, r, th, a0, a1, prog, core=W, edge=GREY, cut=0.0):
    """a crescent swept from a0 to a0+(a1-a0)*prog (degrees); thick in the middle, pointed ends.
    cut: how much of the tail is already gone (0..1)"""
    end = a0 + (a1 - a0) * prog
    start = a0 + (a1 - a0) * cut
    lo, hi = min(start, end), max(start, end)
    span = abs(a1 - a0)
    for y in range(-int(r) - 2, int(r) + 3):
        for x in range(-int(r) - 2, int(r) + 3):
            d = math.hypot(x, y)
            if d > r or d < r - th - 1:
                continue
            a = math.degrees(math.atan2(y, x))
            for aa in (a, a + 360, a - 360):
                if lo <= aa <= hi:
                    u = (aa - a0) / (a1 - a0) if a1 != a0 else 0
                    t = math.sin(math.pi * max(0, min(1, u))) * th
                    if d >= r - t:
                        put(im, cx + x, cy + y, core if d >= r - t * 0.45 else edge)
                    break


def fire_blob(im, cx, cy, r, t):
    """a puff of fire: white core, yellow, orange, dark red rim; t = 0..1 age"""
    for y in range(-int(r) - 1, int(r) + 2):
        for x in range(-int(r) - 1, int(r) + 2):
            wob = 0.85 + 0.15 * math.sin(math.atan2(y, x) * 5 + r)
            d = math.hypot(x, y) / (r * wob)
            if d > 1:
                continue
            k = d + t * 0.6
            c = W if k < 0.3 else Y1 if k < 0.5 else Y2 if k < 0.7 else O1 if k < 0.9 else R1
            put(im, cx + x, cy + y, c)


# ---------------------------------------------------------------- blunt (punch / club)

def blunt(tier, f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    t = f / (N - 1)
    if tier == 1:                       # small white star that blinks out
        ln = [3, 6, 5, 3, 1][f]
        star4(im, c, c, ln, 1.2)
        if f in (1, 2):
            for a in (30, 150, 270):
                r = 5 + f * 2
                put(im, c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)), CREAM)
    elif tier == 2:                     # star + sparkles flying out
        ln = [4, 8, 7, 4, 2][f]
        star4(im, c, c, ln, 1.5, W, PALE)
        for i, a in enumerate((20, 100, 200, 300)):
            r = 4 + f * 3
            if f >= 1:
                sparkle(im, c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)), 1 if f < 3 else 0)
    elif tier == 3:                     # big star, diagonal flash and a shock ring
        ln = [5, 10, 8, 5, 2][f]
        star4(im, c, c, ln, 2, W, PALE)
        if f in (1, 2):
            diag_star(im, c, c, ln // 2, CREAM)
        if f >= 1:
            ring(im, c, c, 4 + f * 4, 2 if f < 3 else 1, fade(PALE, 1 - (f - 1) * 0.25), gap=0.3 if f >= 3 else 0)
        for a in range(0, 360, 72):
            r = 6 + f * 3
            if f >= 2:
                sparkle(im, c + r * math.cos(math.radians(a + 15)), c + r * math.sin(math.radians(a + 15)), 1)
    elif tier == 4:                     # fire burst (crisis-arm like): blob grows, breaks into embers
        if f == 0:
            star4(im, c, c, 7, 2, W, Y1)
        elif f <= 2:
            fire_blob(im, c, c, 6 + f * 3, (f - 1) * 0.3)
            star4(im, c, c, 6 + f * 4, 1.5, W, Y1)
        else:
            ring(im, c, c, 10 + (f - 2) * 4, 2, O1 if f == 3 else fade(R1, 0.7), gap=0.4, seed=f)
            for a in range(0, 360, 45):
                r = 8 + f * 3
                put(im, c + r * math.cos(math.radians(a + f * 9)), c + r * math.sin(math.radians(a + f * 9)), Y2 if f == 3 else O1)
            if f == 3:
                fire_blob(im, c, c, 5, 0.6)
    else:                               # tier 5: burst + light pillar + double shock ring
        if f == 0:
            star4(im, c, c, 10, 2.5, W, Y1)
        else:
            ph = [0, 22, 24, 20, 10][f]
            pw = [0, 4, 6, 4, 2][f]
            for y in range(-ph, ph + 1):
                w2 = pw * (1 - abs(y) / (ph + 1)) ** 0.5
                for x in range(-int(w2) - 1, int(w2) + 2):
                    if abs(x) <= w2:
                        put(im, c + x, c + y, W if abs(x) < w2 * 0.5 else Y1)
            if f <= 2:
                fire_blob(im, c, c + 2, 6 + f * 3, 0.1 * f)
            ring(im, c, c, 6 + f * 4, 2, fade(Y2, 1 - f * 0.15), gap=0.25 if f > 2 else 0, seed=1)
            if f >= 2:
                ring(im, c, c, 2 + f * 4, 1, fade(O1, 0.9), gap=0.5, seed=2)
            for a in range(0, 360, 40):
                r = 10 + f * 3
                if f >= 2:
                    sparkle(im, c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)), 1, Y1)
    return im


# ---------------------------------------------------------------- cut (crescents over the target)

def cut(tier, f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    prog = [0.35, 0.8, 1.0, 1.0, 1.0][f]
    tail = [0.0, 0.0, 0.25, 0.6, 0.9][f]
    r = [13, 15, 17, 18, 21][tier - 1]
    th = [2, 3, 4, 5, 6][tier - 1]
    cy0 = c + r - 6                     # the arc's top passes through the target's body
    crescent(im, c - 2, cy0, r, th, -165, -15, prog, W, GREY, tail)
    if tier >= 3 and f >= 1:            # a fainter echo a little behind
        crescent(im, c - 4, cy0 + 3, r - 2, max(1, th - 2), -165, -15, max(0, prog - 0.25), fade(PALE, 0.7), fade(GREY, 0.6), min(1, tail + 0.2))
    if tier >= 4 and f >= 2:            # the second blow crosses the first
        p2 = [0, 0, 0.5, 1.0, 1.0][f]
        t2 = [0, 0, 0, 0.3, 0.75][f]
        crescent(im, c + 2, c - r + 8, r - 1, th - 1, 165, 15, p2, W, GREY, t2)
    if tier == 5 and f >= 2:            # glow and shards
        for i, a in enumerate((-120, -60, 0, 40)):
            rr = r + 2 + (f - 2) * 4
            sparkle(im, c - 2 + rr * math.cos(math.radians(a - 30)), cy0 + rr * math.sin(math.radians(a - 30)), 2 if f == 2 else 1)
        if f == 2:
            star4(im, c, c, 8, 1.5, W, PALE)
    if tier == 1 and f == 2:
        sparkle(im, c + 6, c - 4, 1)
    return im


# ---------------------------------------------------------------- pierce (flash at the tip)

def pierce(tier, f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    if tier == 1:
        ln = [2, 5, 4, 2, 0][f]
        for x in range(-ln * 2, ln + 1):
            put(im, c + x, c, W if x > -ln else PALE)
        if f in (1, 2):
            put(im, c + 1, c - 1, W); put(im, c + 1, c + 1, W)
    elif tier == 2:
        s = [2, 5, 4, 2, 1][f]
        for y in range(-s, s + 1):
            for x in range(-s, s + 1):
                if abs(x) + abs(y) * 2 <= s * 2 and abs(x) * 2 + abs(y) <= s * 2:
                    put(im, c + x, c + y, W if abs(x) + abs(y) < s else PALE)
        for x in range(-12, -2):
            if f <= 2:
                put(im, c + x - f * 2, c, fade(PALE, 0.7))
    elif tier == 3:
        star4(im, c, c, [3, 8, 6, 3, 1][f], 1.4, W, PALE)
        if f >= 1:
            ring(im, c, c, 3 + f * 3, 1, fade(PALE, 1 - f * 0.2))
    elif tier == 4:
        star4(im, c, c, [4, 10, 8, 4, 2][f], 1.8, W, PALE)
        if f >= 1:
            ring(im, c, c, 3 + f * 3, 2 if f < 3 else 1, PALE, gap=0.3 if f > 2 else 0)
        if f >= 2:
            ring(im, c, c, f * 5, 1, fade(GREY, 0.8), gap=0.5, seed=1)
    else:
        star4(im, c, c, [6, 14, 11, 6, 2][f], 2.2, W, PALE)
        diag_star(im, c, c, [2, 6, 5, 2, 0][f], CREAM)
        for i in range(5):               # speed lines in the direction of the thrust
            y = c - 8 + i * 4
            x0 = c - 20 + f * 3
            if f <= 3:
                for x in range(x0, x0 + 8 - abs(i - 2) * 2):
                    put(im, x, y, fade(PALE, 0.8))
        if f >= 2:
            ring(im, c, c, f * 4, 1, PALE, gap=0.4, seed=f)
    return im


# ---------------------------------------------------------------- enemy contact

TOOTH = (250, 250, 240, 255)
GUM = (150, 40, 52, 255)
JAWD = (70, 20, 28, 255)


def bite(f):
    """an upper and a lower jaw with fangs snap shut on the target, then a red flash and drops"""
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    gap = [13, 8, 2, 1, 5][f]
    if f < 4:
        for side in (-1, 1):            # -1 upper jaw, +1 lower jaw
            y0 = c + side * gap
            for x in range(-12, 13):
                bend = int(round((x * x) / 48))          # the jaw curves like a mouth
                yb = y0 + side * (2 - bend) * -1 if False else y0 - side * bend
                put(im, c + x, yb + side * 2, JAWD)
                put(im, c + x, yb + side * 1, GUM)
                put(im, c + x, yb, GUM)
            for i, x in enumerate((-10, -6, -2, 2, 6, 10)):
                bend = int(round((x * x) / 48))
                yb = y0 - side * bend
                ln = 5 if i in (1, 4) else 3        # canines longer
                for k in range(ln):
                    half = (ln - k) / ln * 1.6
                    for dx in (-1, 0, 1):
                        if abs(dx) <= half:
                            put(im, c + x + dx, yb - side * (k + 1), TOOTH if k < ln - 1 or dx == 0 else TOOTH)
                put(im, c + x - 1, yb - side * 1, (210, 205, 190, 255))
    if f in (2, 3):
        star4(im, c, c, 7 if f == 2 else 4, 1.3, W, (255, 130, 120, 255))
    if f >= 3:
        for k, a2 in enumerate((210, 250, 290, 330)):
            r = 5 + f * 2
            x, y = c + r * math.cos(math.radians(a2)), c + 6 + (f - 3) * 3 + r * 0.4 * math.sin(math.radians(a2))
            put(im, x, y, (200, 30, 30, 255)); put(im, x, y + 1, (140, 20, 20, 255))
    return im


def claw(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    prog = [0.3, 0.7, 1.0, 1.0, 1.0][f]
    tail = [0, 0, 0.2, 0.55, 0.85][f]
    for i in (-1, 0, 1):
        x0, y0, x1, y1 = c - 10 + i * 6, c - 12, c + 6 + i * 6, c + 12
        n = 30
        for k in range(n + 1):
            u = k / n
            if u > prog or u < tail:
                continue
            th = math.sin(math.pi * u) * 2
            x = x0 + (x1 - x0) * u + math.sin(u * math.pi) * -3
            y = y0 + (y1 - y0) * u
            for d in range(-int(th), int(th) + 1):
                put(im, x + d, y, W if abs(d) <= th * 0.4 else (255, 170, 170, 255))
    return im


def pinch(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    gap = [12, 8, 3, 2, 4][f]
    for side in (-1, 1):
        crescent(im, c, c + side * gap - side * 8, 9, 3, -160 if side < 0 else 20, -20 if side < 0 else 160, 1.0,
                 (240, 220, 200, 255), (200, 110, 70, 255))
    if f in (2, 3):
        star4(im, c, c, 5, 1, W, Y1)
    return im


def sting(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    tip = [-14, -6, 0, 0, 0][f]
    if f <= 2:
        for k in range(10):
            w = k / 10 * 2
            for d in range(-int(w), int(w) + 1):
                put(im, c + tip - k, c + d, (230, 230, 210, 255) if abs(d) < 1 else (120, 90, 60, 255))
    if f >= 2:
        disc(im, c, c, [0, 0, 3, 5, 6][f], fade((150, 220, 60, 255), [0, 0, 1, 0.8, 0.45][f]))
        disc(im, c, c, [0, 0, 1, 2, 2][f], fade((230, 255, 160, 255), [0, 0, 1, 0.8, 0.4][f]))
        for a in range(0, 360, 60):
            r = 4 + f * 2
            put(im, c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)), (150, 220, 60, 255))
    return im


def smash(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    ln = [6, 12, 10, 6, 2][f]
    star4(im, c, c, ln, 2.5, W, Y1)
    diag_star(im, c, c, ln // 2, Y1)
    if f >= 1:
        ring(im, c, c, 4 + f * 4, 2, fade(Y2, 1 - f * 0.18), gap=0.35 if f >= 3 else 0)
    for a in range(0, 360, 45):
        r = 6 + f * 3
        if f >= 2:
            put(im, c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)), O1)
    return im


def whip(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    prog = [0.35, 0.75, 1.0, 1.0, 1.0][f]
    tail = [0, 0, 0.3, 0.65, 0.9][f]
    n = 40
    for k in range(n + 1):
        u = k / n
        if u > prog or u < tail:
            continue
        x = c - 18 + 36 * u
        y = c + math.sin(u * math.pi * 2.2) * 7 * (1 - u * 0.5)
        th = 1.5 * (1 - u) + 0.5
        for d in range(-int(th), int(th) + 1):
            put(im, x, y + d, W if abs(d) < th * 0.6 else (220, 180, 140, 255))
    if f in (2, 3):
        sparkle(im, c + 16, c + 2, 2 if f == 2 else 1)
    return im


def spit(f):
    im = Image.new('RGBA', (F, F), (0, 0, 0, 0))
    c = F // 2
    G1, G2, G3 = (190, 255, 120, 255), (110, 200, 60, 255), (50, 110, 40, 255)
    if f == 0:
        disc(im, c - 8, c, 3, G2); disc(im, c - 8, c - 1, 1, G1)
    elif f == 1:
        disc(im, c, c, 6, G2); disc(im, c - 1, c - 2, 3, G1)
    else:
        n = f - 1
        disc(im, c, c + n, 5 - n, G3 if n > 1 else G2)
        for a in range(0, 360, 45):
            r = 5 + n * 4
            x, y = c + r * math.cos(math.radians(a)), c + r * math.sin(math.radians(a)) + n * 1.5
            disc(im, x, y, 2 - (n > 1), G2)
            put(im, x, y - 1, G1)
    return im


ENEMY = [('mordida', bite), ('garra', claw), ('pinça', pinch), ('ferrão', sting), ('esmagar', smash), ('chicote', whip), ('cuspe', spit)]

TINTS = [0xAAB9CD, 0x96D2FF, 0x78FFC8, 0xFFD75A, 0xCD8CFF]   # weapon strength colours (preview only)


def tint(im, rgb):
    r, g, b = (rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3] == 0:
                continue
            l = (p[0] + p[1] + p[2]) / 765
            if l > 0.97:
                continue                  # the white core stays white
            px[x, y] = (int(r * (0.55 + 0.45 * l)), int(g * (0.55 + 0.45 * l)), int(b * (0.55 + 0.45 * l)), p[3])
    return out


def sheet():
    rows = []
    for t in range(1, 6):
        rows.append([blunt(t, f) for f in range(N)])
    for t in range(1, 6):
        rows.append([cut(t, f) for f in range(N)])
    for t in range(1, 6):
        rows.append([pierce(t, f) for f in range(N)])
    for _, fn in ENEMY:
        rows.append([fn(f) for f in range(N)])
    im = Image.new('RGBA', (F * N, F * len(rows)), (0, 0, 0, 0))
    for r, row in enumerate(rows):
        for f, fr in enumerate(row):
            im.paste(fr, (f * F, r * F), fr)
    return im, rows


def preview(rows, path):
    S = 3
    labels = ([f'contundente T{t}' for t in range(1, 6)] + [f'corte T{t}' for t in range(1, 6)]
              + [f'estocada T{t}' for t in range(1, 6)] + [n for n, _ in ENEMY])
    hero = None
    try:
        hs = Image.open('core/src/main/assets/sprites/rat.png').convert('RGBA')
        hero = hs.crop((0, 0, 16, 15))
    except Exception:
        pass
    colw = F * S
    lab = 150
    out = Image.new('RGBA', (lab + colw * N, len(rows) * F * S + 40), (22, 24, 30, 255))
    d = ImageDraw.Draw(out)
    d.text((8, 10), 'DSPD 967 - prévia dos efeitos de golpe (5 quadros cada, tamanho x3)', fill=(255, 230, 140, 255))
    for r, row in enumerate(rows):
        y = 40 + r * F * S
        if r in (5, 10, 15):
            d.line((0, y - 1, out.width, y - 1), fill=(80, 80, 90, 255))
        d.text((8, y + F * S // 2 - 6), labels[r], fill=(230, 230, 230, 255))
        for f, fr in enumerate(row):
            x = lab + f * colw
            bg = Image.new('RGBA', (F, F), (56, 52, 48, 255))
            for yy in range(0, F, 16):
                for xx in range(0, F, 16):
                    if (xx // 16 + yy // 16) % 2:
                        ImageDraw.Draw(bg).rectangle((xx, yy, xx + 15, yy + 15), fill=(62, 58, 54, 255))
            if hero is not None:
                bg.paste(hero, (16, 17), hero)
            fr2 = tint(fr, TINTS[(r % 5)]) if 5 <= r < 15 else fr
            bg.paste(fr2, (0, 0), fr2)
            out.paste(bg.resize((colw, colw), Image.NEAREST), (x, y))
    out.save(path)


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    im, rows = sheet()
    preview(rows, args[0] if args else 'hitfx_preview.png')
    if '--apply' in sys.argv:
        im.save('core/src/main/assets/sprites/seshpd_hitfx.png')
