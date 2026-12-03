#!/usr/bin/env python3
"""seshpd - light sources for the prison (decorative, examine only): a floor lantern and a lamp post (2 tiles).
Used by props_export.py. Hand-placed pixels in the game's style: dark iron, warm glass, 1px black outline."""
import props as P

IRON = [(30, 29, 34), (50, 48, 56), (74, 72, 82), (104, 101, 112), (138, 134, 146)]
BRASS = [(92, 64, 26), (134, 98, 40), (176, 136, 62)]
GLOW = [(255, 246, 196), (255, 214, 110), (246, 158, 52), (196, 104, 34)]
STONE = [(58, 56, 60), (80, 78, 84), (104, 102, 108), (128, 126, 132)]


def _put(o, x, y, c):
    o[x, y] = c + (255,) if len(c) == 3 else c


def _lantern(img, x0, y0, big=True):
    """a lantern whose top-left corner is (x0, y0); big = 8 wide x 12 tall, else 6 x 9"""
    o = img.load()
    w = 8 if big else 6
    gh = 6 if big else 4        # glass height
    # handle ring
    for x in range(x0 + w // 2 - 1, x0 + w // 2 + 1):
        _put(o, x, y0, IRON[3])
    _put(o, x0 + w // 2 - 2, y0 + 1, IRON[2]); _put(o, x0 + w // 2 + 1, y0 + 1, IRON[2])
    # cap (roof)
    for x in range(x0 + 1, x0 + w - 1):
        _put(o, x, y0 + 2, IRON[2] if x < x0 + w // 2 else IRON[1])
    for x in range(x0, x0 + w):
        _put(o, x, y0 + 3, BRASS[1] if x < x0 + w // 2 else BRASS[0])
    # glass with the flame
    gy = y0 + 4
    for y in range(gy, gy + gh):
        for x in range(x0, x0 + w):
            if x in (x0, x0 + w - 1):
                c = IRON[3] if x == x0 else IRON[1]
            else:
                dx = abs(x - (x0 + (w - 1) / 2)); dy = abs(y - (gy + gh * 0.6))
                d = dx + dy * 0.7
                c = GLOW[0] if d < 1.2 else GLOW[1] if d < 2.2 else GLOW[2] if d < 3.4 else GLOW[3]
            _put(o, x, y, c)
    # a vertical bar in the middle of the glass (iron frame)
    if big:
        for y in range(gy, gy + gh):
            if y not in (gy + gh - 3, gy + gh - 2):     # not over the flame
                _put(o, x0 + w // 2, y, IRON[2])
    # base
    for x in range(x0, x0 + w):
        _put(o, x, gy + gh, BRASS[1] if x < x0 + w // 2 else BRASS[0])
    for x in range(x0 + 1, x0 + w - 1):
        _put(o, x, gy + gh + 1, IRON[1])
    return gy + gh + 2


def floor_lamp():
    """a lantern standing on the floor"""
    img = P.blank()
    _lantern(img, 4, 2, True)
    return P.contact(P.outline(img))


def lamp_post():
    """an iron post with a lantern on top, on a stone foot. Returns (ground, upper)."""
    tall = P.blank(16, 32)
    o = tall.load()
    end = _lantern(tall, 5, 3, False)
    # the arm/pole
    for y in range(end, 28):
        _put(o, 7, y, IRON[3]); _put(o, 8, y, IRON[1])
    for x in (6, 9):                                     # a ring halfway down
        _put(o, x, 18, IRON[2])
    _put(o, 7, 18, IRON[4]); _put(o, 8, 18, IRON[2])
    # stone foot
    for y in range(27, 31):
        for x in range(4, 12):
            c = STONE[3] if y == 27 else STONE[2] if x < 8 else STONE[1]
            if y == 30: c = STONE[0]
            _put(o, x, y, c)
    tall = P.contact(P.outline(tall))
    return tall.crop((0, 16, 16, 32)), tall.crop((0, 0, 16, 16))


if __name__ == '__main__':
    from PIL import Image
    g, u = lamp_post()
    sheet = Image.new('RGBA', (48, 32), (40, 40, 46, 255))
    sheet.alpha_composite(floor_lamp(), (0, 16))
    sheet.alpha_composite(u, (16, 0)); sheet.alpha_composite(g, (16, 16))
    sheet.resize((48 * 8, 32 * 8), Image.NEAREST).save('/tmp/lamps_preview.png')
