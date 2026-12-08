#!/usr/bin/env python3
"""seshpd 960 - extra frames appended to sprites/seshpd_props.png (after the moss copies, 134+):
134 wall torch, 135 campfire, 136 fire barrel, 137-141 nail plank (5 looks, barricade wood colours),
142-156 flame animation (5 frames each: torch, campfire, fire barrel; 963).
Run from the repo root: python3 tools/light_planks.py [preview.png]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import props as P

SHEET = 'core/src/main/assets/sprites/seshpd_props.png'
WOOD = [(53, 42, 24), (63, 49, 23), (83, 69, 42), (102, 84, 43), (110, 91, 48), (125, 101, 50)]
IRON = [(30, 29, 34), (50, 48, 56), (74, 72, 82), (104, 101, 112), (150, 146, 158)]
FIRE = [(196, 70, 20), (240, 130, 30), (255, 200, 70), (255, 245, 190)]
STONE = [(58, 56, 60), (84, 82, 88), (110, 108, 114)]
NAIL = (150, 146, 140)
RUST = (120, 70, 40)


def px(o, x, y, c, a=255):
    if 0 <= x < 16 and 0 <= y < 16:
        o[x, y] = tuple(c[:3]) + (a,)


EDGE = (24, 19, 20)
RUSTI = [(40, 32, 31), (58, 46, 41), (78, 61, 50), (98, 76, 58), (120, 92, 66)]   # rusty iron, dark -> light
EMBER = [(70, 24, 14), (140, 46, 20), (205, 92, 34), (240, 150, 60)]
FL = [(150, 46, 22), (212, 98, 32), (242, 170, 62), (255, 232, 160)]               # softer flame colours


def soft_outline(img):
    return P.outline(img, EDGE + (255,))


def flame_frame(kind, f):
    """one of 5 animation frames of a flame (963b, emoji-like: round bright foot, darker rim, red tongues),
    its foot at the bottom middle of the 16x16 picture. kind: 0 torch, 1 campfire, 2 fire barrel"""
    import math
    img = P.blank(); o = img.load()
    h0, w = ((8, 5), (9, 7), (12, 11))[kind]
    ph = 2 * math.pi * f / 5
    h = h0 + (0, 1, 0, -1, 1)[f]
    mask = set()

    def shape(cx, h, w, amp, phase, base=15, foot=0.85):
        for k in range(h):
            y = base - k
            t = k / max(1, h - 1)
            prof = min(1.0, foot + 1.6 * t) * (1 - t) ** 1.1 / 0.82       # round foot, widest low, pointed top
            half = max(0.0, w / 2 * min(1.0, prof))
            sx = cx + amp * t ** 1.5 * math.sin(phase + k * 0.6)
            for x in range(16):
                if abs(x + 0.5 - sx) <= half + (0.3 if t < 0.85 else 0): mask.add((x, y))

    amp = (0.8, 1.3, 1.6)[kind]
    shape(8, h, w, amp, ph)
    if kind:                                                            # side tongues rise from the shoulders
        sh = max(3, int(h * 0.62) + (1, 0, 2, 1, 0)[f])
        shape(8 - w * 0.3, sh, max(2, w // 3), 0.9, ph + 2, base=15 - (1 if kind == 1 else 0), foot=1.0)
        sh = max(3, int(h * 0.62) + (0, 2, 1, 0, 1)[f])
        shape(8 + w * 0.3, sh, max(2, w // 3), 0.9, ph + 4, base=15 - (1 if kind == 1 else 0), foot=1.0)
    # 963c: the foot is rounded like the bowl it burns in (drum mouth / torch cup / stone ring), so its corners are eaten
    bcy, brx, bry = ((13.0, 2.8, 3.0), (11.0, 3.9, 4.0), (12.0, 5.6, 3.6))[kind]
    for (x, y) in list(mask):
        if y + 0.5 > bcy and ((x + 0.5 - 8) / brx) ** 2 + ((y + 0.5 - bcy) / bry) ** 2 > 1: mask.discard((x, y))
    top = min(y for _, y in mask)

    def depth(x, y):                                                     # steps to the outside (the foot counts as inside)
        for d in range(1, 5):
            for dx, dy in ((d, 0), (-d, 0), (0, -d), (d, -d), (-d, -d)):
                if (x + dx, y + dy) not in mask and not (y + dy > 15): return d
        return 5
    for (x, y) in mask:
        t = (15 - y) / max(1, 15 - top)
        d = depth(x, y)
        if d == 1: c = FL[0] if t > 0.45 else FL[1]                       # darker rim, red tips
        elif d == 2: c = FL[1] if t > 0.7 else FL[2]
        else: c = FL[3] if t < 0.55 else FL[2]                            # pale core low in the flame
        px(o, x, y, c, 225 if (d == 1 and t > 0.8) else 255)
    # a dark ember fleck or two inside the flame (not every frame) and a loose spark
    for (fx, fy) in (((7, 12), (9, 11)), (), ((8, 10),), (), ((9, 13),))[f]:
        if kind and (fx, fy) in mask and o[fx, fy][:3] in (FL[2], FL[3]): px(o, fx, fy, FL[1] if kind == 1 else (170, 60, 26))
    sy = top - 1 - (f % 3)
    sx = 8 + (-1, 1, 0, 2, -2)[f] * (1 + kind // 2)
    if sy >= 0: px(o, sx, sy, FL[2], 200)
    return img


def _arc(x, cx, cy, rx, ry, front=True):
    import math
    u = (x + 0.5 - cx) / rx
    r = ry * math.sqrt(max(0.0, 1 - u * u))
    return cy + r if front else cy - r


def lip_of(img, cx, cy, rx, ry, x0, x1):
    """keeps only what is in front of an oval mouth's centre line (drawn again OVER the flame)"""
    img = img.copy(); o = img.load()
    for x in range(16):
        cut = _arc(x, cx, cy, rx, ry) - 0.6 if x0 <= x <= x1 else 99
        for y in range(16):
            if y + 0.5 < cut: o[x, y] = (0, 0, 0, 0)
    return img


TCX, TCY, TRX, TRY = 7.5, 5.0, 3.0, 1.2      # torch cup mouth


def torch():
    """an iron wall sconce holding a little iron cup of pitch (seen from a little above; the flame sits in the cup)"""
    img = P.blank(); o = img.load()
    for y in range(11, 15): px(o, 7, y, RUSTI[1]); px(o, 8, y, RUSTI[2])      # wall plate
    for x in range(5, 11): px(o, x, 12, RUSTI[3] if x < 9 else RUSTI[2])     # bracket arm
    px(o, 5, 11, RUSTI[2]); px(o, 10, 11, RUSTI[1])
    for y in range(8, 12): px(o, 7, y, WOOD[4]); px(o, 8, y, WOOD[2])        # handle
    for y in range(4, 9):                                                    # the cup, narrowing down
        for x in range(4, 12):
            u = (x + 0.5 - TCX) / TRX; v = (y + 0.5 - TCY) / TRY
            e = u * u + v * v
            if e <= 1.0:
                c = (150, 116, 82) if (e > 0.5 and y >= TCY) else RUSTI[2] if e > 0.5 else EMBER[1 + (x + y) % 2]
                px(o, x, y, c)
            elif y > TCY and abs(x + 0.5 - TCX) <= TRX - (y - TCY) * 0.6 and y + 0.5 >= _arc(x, TCX, TCY, TRX, TRY):
                sh = (0, 1, 3, 4, 2, 1, 0, 0)[x - 4]
                px(o, x, y, RUSTI[sh] if y != round(_arc(x, TCX, TCY, TRX, TRY)) + 1 else RUSTI[max(0, sh - 1)])
    return soft_outline(img)


def torch_lip():
    return lip_of(torch(), TCX, TCY, TRX, TRY, 4, 11)


CCX, CCY, CRX, CRY = 7.5, 11.0, 6.2, 3.0     # campfire stone ring


def campfire():
    """a ring of stones seen from a little above, ash and glowing coals inside, two crossed logs"""
    import math
    img = P.blank(); o = img.load()
    for y in range(16):                                                      # ash and coals inside the ring
        for x in range(16):
            u = (x + 0.5 - CCX) / (CRX - 1.2); v = (y + 0.5 - CCY) / (CRY - 0.8)
            e = u * u + v * v
            if e <= 1: px(o, x, y, EMBER[(x * 3 + y * 5) % 3 + (1 if e < 0.3 else 0)] if e < 0.55 else (48, 40, 36))
    for k in range(5):                                                       # two logs leaning together (a little teepee)
        y = 14 - k
        px(o, 4 + k * 3 // 4, y, WOOD[3] if k % 2 else WOOD[2]); px(o, 5 + k * 3 // 4, y, WOOD[0])
        px(o, 11 - k * 3 // 4, y, WOOD[4] if k % 2 else WOOD[3]); px(o, 10 - k * 3 // 4, y, WOOD[1])
    px(o, 4, 14, (42, 32, 26)); px(o, 11, 14, (42, 32, 26))                # charred ends
    n = 10
    for i in range(n):                                                       # the stones, back ones first (darker)
        a = math.pi + 2 * math.pi * (i + 0.5) / n
        order = sorted(range(n), key=lambda j: math.sin(math.pi + 2 * math.pi * (j + 0.5) / n))
    for i in order:
        a = math.pi + 2 * math.pi * (i + 0.5) / n
        sx = CCX + CRX * math.cos(a) - 1; sy = CCY + CRY * math.sin(a) - 0.5
        front = math.sin(a) > 0
        hi, mid, lo = (STONE[2], STONE[1], STONE[0]) if front else (STONE[1], STONE[0], (44, 42, 46))
        x, y = round(sx), round(sy)
        px(o, x, y, hi); px(o, x + 1, y, mid); px(o, x, y + 1, mid); px(o, x + 1, y + 1, lo)
    return soft_outline(img)


def campfire_lip():
    """only the front stones (and their outline) go over the flame: the coals and logs stay behind its rounded foot"""
    img = lip_of(campfire(), CCX, CCY - 0.4, CRX, CRY, 0, 15); o = img.load()
    keep = set(STONE) | {(44, 42, 46), EDGE}
    for x in range(16):
        for y in range(16):
            if o[x, y][3] and o[x, y][:3] not in keep: o[x, y] = (0, 0, 0, 0)
    for x in range(16):                          # an outline pixel left floating inside the ring goes too
        for y in range(16):
            if o[x, y][3] and o[x, y][:3] == EDGE and not any(0 <= x + dx < 16 and 0 <= y + dy < 16 and o[x + dx, y + dy][3] and o[x + dx, y + dy][:3] != EDGE for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                o[x, y] = (0, 0, 0, 0)
    return img


BCX, BCY, BRX, BRY = 7.5, 5.0, 6.0, 2.2      # the drum's mouth: an oval seen from a little above (like the vanilla barrel lid)


def _front(x, cy=BCY, ry=BRY):
    import math
    u = (x + 0.5 - BCX) / BRX
    return cy + ry * math.sqrt(max(0.0, 1 - u * u))


def fire_barrel():
    """a rusty drum seen in 3/4: oval mouth with coals glowing inside, curved hoops and bottom, vent holes.
    The front lip is also cut out on its own (fire_barrel_lip) and drawn OVER the flame, so the fire sits inside."""
    img = P.blank(); o = img.load()
    shade = [0, 1, 2, 3, 4, 4, 3, 3, 2, 2, 1, 0]
    for i, x in enumerate(range(2, 14)):
        top = _front(x)
        bot = _front(x, 13.0, 2.0)
        for y in range(16):
            u = (x + 0.5 - BCX) / BRX; v = (y + 0.5 - BCY) / BRY
            e = u * u + v * v
            if e <= 1.0:                                      # the mouth
                if e > 0.55: c = RUSTI[2] if y < BCY else ((150, 116, 82) if 2 <= shade[i] else RUSTI[3])   # rim: back darker, front lit
                elif y < BCY - 0.5: c = (34, 22, 18) if e > 0.3 else EMBER[1]           # dark inside, glow at the back
                else: c = EMBER[(x * 5 + y) % 3 + (1 if e < 0.2 else 0)]               # coals
                px(o, x, y, c)
            elif top <= y + 0.5 <= bot + 0.5:                 # the body
                c = RUSTI[shade[i]]
                if y == round(top) + 0 and y >= BCY: c = RUSTI[max(0, shade[i] - 2)]   # shadow under the lip
                for hy in (top + 3, top + 7):                 # curved hoops follow the rim
                    if round(hy) == y: c = RUSTI[min(4, shade[i] + 1)]
                    if round(hy) + 1 == y: c = RUSTI[max(0, shade[i] - 1)]
                if y >= round(bot): c = RUSTI[max(0, shade[i] - 1)]
                px(o, x, y, c)
    for (x, y) in ((4, 11), (10, 13), (11, 9), (3, 14)):     # rust
        if o[x, y][3]: px(o, x, y, (112, 62, 36))
    for x in (6, 7): px(o, x, round(_front(x)) + 5, EMBER[2])  # vent holes
    for x in (9, 10): px(o, x, round(_front(x)) + 4, EMBER[1])
    return soft_outline(img)


def fire_barrel_lip():
    """only the part of the drum in front of the mouth's centre line: drawn over the flame"""
    img = fire_barrel(); o = img.load()
    for x in range(16):
        cut = _front(x) - 0.6 if 2 <= x <= 13 else 99
        for y in range(16):
            if y + 0.5 < cut or (x < 2 or x > 13) and y < 9: o[x, y] = (0, 0, 0, 0)
    return img


def plank(x0, y0, x1, y1, o, nails=(), broken=False):
    """a 3-wide plank from (x0,y0) to (x1,y1)"""
    n = max(abs(x1 - x0), abs(y1 - y0))
    for i in range(n + 1):
        if broken and n // 2 - 1 <= i <= n // 2: continue
        x = round(x0 + (x1 - x0) * i / n); y = round(y0 + (y1 - y0) * i / n)
        horiz = abs(x1 - x0) >= abs(y1 - y0)
        for j, c in enumerate((WOOD[5], WOOD[3], WOOD[1])):
            if horiz: px(o, x, y + j - 1, c)
            else: px(o, x + j - 1, y, c)
    for (x, y) in nails:
        px(o, x, y, NAIL); px(o, x + 1, y, RUST)


def planks(v):
    img = P.blank(); o = img.load()
    if v == 0: plank(2, 8, 13, 8, o, nails=((4, 8), (11, 7)))
    elif v == 1: plank(3, 12, 12, 4, o, nails=((5, 10), (10, 5), (8, 7)))
    elif v == 2:
        plank(2, 6, 13, 10, o, nails=((4, 6), (11, 9)))
        plank(5, 13, 10, 3, o, nails=((7, 8),))
    elif v == 3: plank(1, 9, 14, 9, o, nails=((3, 9), (8, 8), (12, 9)), broken=True)
    else:
        plank(4, 3, 9, 13, o, nails=((6, 6), (8, 11)))
        for (x, y) in ((10, 5), (11, 9), (3, 10)): px(o, x, y, NAIL); px(o, x, y - 1, (190, 186, 178))   # loose nails
    return P.outline(img)


frames = [torch(), campfire(), fire_barrel()] + [planks(v) for v in range(5)]
frames += [flame_frame(k, f) for k in range(3) for f in range(5)]   # 142-156: flames (torch, campfire, barrel) x 5
frames += [fire_barrel_lip(), torch_lip(), campfire_lip()]          # 157-159: front lips drawn over the flames (barrel, torch, campfire)
sheet = Image.open(SHEET).convert('RGBA')
if sheet.height < 160:                       # room for the flame frames
    big = Image.new('RGBA', (sheet.width, 160)); big.paste(sheet, (0, 0)); sheet = big
for k, img in enumerate(frames):
    f = 134 + k
    x, y = (f % 16) * 16, (f // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(SHEET)
if len(sys.argv) > 1:
    pv = Image.new('RGBA', (16 * len(frames), 16), (70, 68, 64, 255))
    for k, img in enumerate(frames): pv.alpha_composite(img, (16 * k, 0))
    pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(sys.argv[1])
