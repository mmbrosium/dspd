# seshpd: hit effect sheet (sprites/seshpd_slash.png), 64x64 frames, origin = attacker centre (32,32), facing right.
# Rows: 0 arc white core, 1 arc edge (tinted in game), 2 critical arc core, 3 critical edge, 4 thrust core, 5 thrust edge,
#       6 shock ring on the floor (4 frames), 7 cracks + impact flash.
import math
from PIL import Image
F = 64
sheet = Image.new('RGBA', (4 * F, 8 * F), (0, 0, 0, 0))
def cell(col, row): return (col * F, row * F)
def px(img, x, y, c, a=255):
    x, y = int(round(x)), int(round(y))
    if 0 <= x < img.width and 0 <= y < img.height:
        old = img.getpixel((x, y))
        if old[3] < a: img.putpixel((x, y), c + (a,))
def arc(core, edge, cx, cy, R, thick, a0, a1, sweep, fade, gaps=False):
    ae = a0 + (a1 - a0) * sweep
    lo, hi = min(a0, ae), max(a0, ae)
    for y in range(F):
        for x in range(F):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy; r = math.hypot(dx, dy)
            if r > R + 0.5 or r < R - thick - 1: continue
            ang = math.degrees(math.atan2(dy, dx))
            if not (lo <= ang <= hi): continue
            u = (ang - a0) / (a1 - a0)
            if u < fade: continue
            w = thick * math.sin(math.pi * min(1, max(0, u))) ** 0.8 + 0.6
            d = R - r
            if d < 0 or d > w: continue
            if gaps and int(ang / 7) % 3 == 0: continue
            if d / max(w, 0.01) < 0.4: px(core, x, y, (255, 255, 255))
            else: px(edge, x, y, (255, 255, 255))
def star(img, x, y, s):
    px(img, x, y, (255, 255, 255))
    for i in range(1, s + 1):
        for dx, dy in ((i, 0), (-i, 0), (0, i), (0, -i)): px(img, x + dx, y + dy, (255, 255, 255), 255 if i < s else 150)
def line(img, x0, y0, x1, y1, c=(255, 255, 255), a=255):
    n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
    for i in range(n):
        t = i / max(1, n - 1); px(img, x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, c, a)
def frames(draw, row_core, row_edge):
    for f in range(3):
        core = Image.new('RGBA', (F, F)); edge = Image.new('RGBA', (F, F))
        draw(core, edge, f)
        sheet.alpha_composite(core, cell(f, row_core)); sheet.alpha_composite(edge, cell(f, row_edge))
O = 32
def normal(core, edge, f):
    sw, fd, gp = ((0.45, 0, False), (1, 0, False), (1, 0.45, True))[f]
    arc(core, edge, O + 3, O, 12, 2.2, -80, 70, sw, fd, gp)
def crit(core, edge, f):
    sw, fd, gp = ((0.45, 0, False), (1, 0, False), (1, 0.45, True))[f]
    arc(core, edge, O + 3, O, 15, 3, -80, 70, sw, fd, gp)
    if f >= 1: arc(core, edge, O + 4, O, 10, 2, 70, -60, 1, 0 if f == 1 else 0.5)
    if f >= 1: star(core, O + 17, O, 3 if f == 1 else 2)
def thrust(core, edge, f):   # target centre is 16 px to the right
    y = O; x0 = O + 5; tx = O + 16
    if f == 0: line(core, x0, y, x0 + 6, y); line(edge, x0, y - 1, x0 + 4, y - 1)
    if f == 1:
        line(core, x0, y, tx + 8, y); line(edge, x0 + 2, y - 1, tx + 4, y - 1); line(edge, x0 + 2, y + 1, tx + 4, y + 1)
        star(core, tx + 6, y, 2)
    if f == 2:
        for s in range(x0 + 6, tx + 10, 4): line(core, s, y, s + 1, y)
        line(edge, tx, y - 1, tx + 8, y - 1); px(edge, tx + 8, y, (255, 255, 255))
frames(normal, 0, 1); frames(crit, 2, 3); frames(thrust, 4, 5)
for t in range(4):   # shock ring on the floor, centred on the impact point
    im = Image.new('RGBA', (F, F)); R = 4 + t * 4
    for a in range(0, 360, 6):
        px(im, O + R * math.cos(math.radians(a)), O + R * 0.38 * math.sin(math.radians(a)), (230, 220, 200), 255 - t * 55)
    sheet.alpha_composite(im, cell(t, 6))
im = Image.new('RGBA', (F, F))
for ex, ey in ((-7, 2), (6, 3), (-3, -2), (8, -1)): line(im, O, O, O + ex, O + ey, (40, 32, 26))
sheet.alpha_composite(im, cell(0, 7))
im = Image.new('RGBA', (F, F)); star(im, O, O - 3, 4)
for dx in range(-6, 7): px(im, O + dx, O, (255, 255, 255), 200)
sheet.alpha_composite(im, cell(1, 7))
sheet.save('core/src/main/assets/sprites/seshpd_slash.png')
