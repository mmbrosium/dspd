from PIL import Image, ImageDraw
import math
base = Image.open('base.png').convert('RGBA')
W, H = base.size
OUT = (20, 14, 18, 255)
SKIN, SKIN_D, SKIN_H = (106, 61, 78, 255), (83, 46, 54, 255), (138, 86, 98, 255)
BR, BR_D, BR_H = (49, 29, 27, 255), (44, 24, 24, 255), (66, 44, 38, 255)
BEAD, BEAD_H, BEAD_D = (112, 66, 36, 255), (168, 112, 64, 255), (70, 40, 22, 255)
CROSS, CROSS_H = (150, 110, 60, 255), (205, 165, 100, 255)
PURPLE = {(0x56, 0x2d, 0x71), (0x44, 0x23, 0x55)}

def strip(img):
    """remove outline so we can re-outline after edits"""
    px = img.load()
    for y in range(H):
        for x in range(W):
            if px[x, y][3] and px[x, y][:3] == OUT[:3]: px[x, y] = (0, 0, 0, 0)
def outline(img):
    px = img.load(); pts = []
    for y in range(H):
        for x in range(W):
            if px[x, y][3] == 0 and any(0 <= x+dx < W and 0 <= y+dy < H and px[x+dx, y+dy][3] for dx, dy in ((1,0),(-1,0),(0,1),(0,-1))): pts.append((x, y))
    for p in pts: px[p] = OUT
def erase_forearm(img, keep_hand):
    px = img.load()
    for y in range(47, 76):
        for x in range(44, W):
            c = px[x, y]
            if not c[3] or c[:3] in PURPLE: continue
            if keep_hand and not (x >= 49 and y >= 61): continue   # only drop the dagger
            px[x, y] = (0, 0, 0, 0)
def thick(d, a, b, w, col):
    d.line([a, b], fill=col, width=w)
def forearm(img, hand, open_hand=False):
    d = ImageDraw.Draw(img); e = (46, 49)
    thick(d, e, hand, 5, BR_D); thick(d, e, hand, 3, BR); thick(d, (e[0]-1, e[1]), (hand[0]-1, hand[1]), 1, BR_H)
    hx, hy = hand
    if open_hand:
        d.rectangle((hx-2, hy-2, hx+2, hy+1), fill=SKIN)
        for i in (-2, 0, 2): d.line([(hx+i, hy-2), (hx+i, hy-5)], fill=SKIN)     # spread fingers
        d.point((hx+3, hy-1), fill=SKIN); d.point((hx+4, hy-2), fill=SKIN)        # thumb
        d.line([(hx-2, hy+1), (hx+2, hy+1)], fill=SKIN_D)
    else:
        d.rectangle((hx-2, hy-2, hx+2, hy+2), fill=SKIN)
        d.line([(hx-2, hy-2), (hx+1, hy-2)], fill=SKIN_H)
        d.line([(hx-2, hy+2), (hx+2, hy+2)], fill=SKIN_D); d.point((hx+2, hy), fill=SKIN_D)
def bead(d, x, y):
    d.point((x, y), fill=BEAD); d.point((x+1, y), fill=BEAD_D); d.point((x, y-1), fill=BEAD_H)
def cross(d, x, y):   # top at (x,y)
    d.line([(x, y), (x, y+5)], fill=CROSS); d.line([(x-2, y+1), (x+2, y+1)], fill=CROSS); d.point((x, y), fill=CROSS_H)
    d.line([(x+1, y+2), (x+1, y+5)], fill=BEAD_D)
def rosary_neck(img):
    d = ImageDraw.Draw(img)
    for t in range(0, 15):
        a = math.pi * t / 14
        x = round(33 + 6 * math.cos(a)); y = round(22 + 11 * math.sin(a))
        bead(d, x, y)
    cross(d, 33, 34)
def rosary_hanging(img, hx, hy):
    d = ImageDraw.Draw(img)
    for t in range(0, 12):   # a loop hanging from the fist
        a = math.pi * t / 11
        x = round(hx + 3 * math.cos(a)); y = round(hy + 3 + 9 * math.sin(a))
        bead(d, x, y)
    cross(d, hx, hy + 13)

def pose(name, arm=None, open_hand=False, neck=False, hang=None, keep_hand=True):
    img = base.copy(); strip(img)
    erase_forearm(img, keep_hand and arm is None)
    if neck: rosary_neck(img)
    if arm: forearm(img, arm, open_hand)
    if hang: rosary_hanging(img, *hang)
    outline(img); return img
HOLD = (52, 27)
frames = [
    pose('idle_rosary', neck=True),
    pose('grab', arm=(36, 25), neck=True),
    pose('hold', arm=HOLD, hang=HOLD),
    pose('release', arm=HOLD, open_hand=True),
    pose('idle'),
]
sheet = Image.new('RGBA', (W * len(frames), H), (0, 0, 0, 0))
for i, f in enumerate(frames): sheet.paste(f, (i * W, 0))
sheet.save('monk_poses.png')
# rosary props: 0,1,2 tumbling (16x16), 3 lying on the ground
R = Image.new('RGBA', (64, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(R)
for k in range(3):
    ox = k * 16
    for t in range(12):
        a = 2 * math.pi * t / 12 + k * 0.9
        bead(d, round(ox + 7 + 4 * math.cos(a)), round(6 + 3 * math.sin(a)))
    cross(d, ox + 7 + [0, 3, -3][k], 8)
for t in range(10):
    x = 48 + 2 + t; y = 13 - (1 if t in (2, 3, 6, 7) else 0)
    bead(d, x, y)
d.line([(60, 12), (60, 15)], fill=CROSS); d.line([(59, 13), (63, 13)], fill=CROSS)
R.save('monk_rosary.png')
v = Image.new('RGBA', sheet.size, (60, 90, 60, 255)); v.alpha_composite(sheet)
v.resize((sheet.width * 3, H * 3), Image.NEAREST).save('poses_view.png')
