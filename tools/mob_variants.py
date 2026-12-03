#!/usr/bin/env python3
"""seshpd 951: look variants of common enemies (same animations and stats, only colours/details).
Writes core/src/main/assets/sprites/seshpd_rat_vars.png and seshpd_gnoll_vars.png: one row per variant, laid out
exactly like row 0 of the original sheet. Run from the repo root: python3 tools/mob_variants.py [preview.png]"""
import sys
from PIL import Image

A = 'core/src/main/assets/sprites/'


def row(sheet, fw, fh, r=0):
    return sheet.crop((0, r * fh, sheet.width, (r + 1) * fh))


def recolor(img, table, extra=None):
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if not p[3]:
                continue
            c = p[:3]
            if extra:
                n = extra(x, y, c)
                if n:
                    px[x, y] = n + (p[3],)
                    continue
            if c in table:
                px[x, y] = table[c] + (p[3],)
    return out


# ---------------------------------------------------------------- rat (16x15 frames)
RAT_FUR = [(52, 38, 24), (82, 60, 38), (85, 72, 57), (115, 99, 79), (110, 93, 74), (145, 124, 98)]
RAT_TAIL = [(204, 126, 130), (229, 142, 147), (245, 152, 157)]
RAT_NOSE = [(206, 79, 85), (163, 62, 66), (136, 65, 54)]


def rat_grey(img):
    """sewer grey: slate fur, dark scaly tail, black nose"""
    grey = [(34, 36, 40), (58, 60, 66), (66, 68, 74), (96, 98, 104), (92, 94, 100), (130, 132, 138)]
    t = dict(zip(RAT_FUR, grey))
    t.update(dict(zip(RAT_TAIL, [(62, 58, 60), (84, 78, 80), (104, 98, 100)])))
    t.update(dict(zip(RAT_NOSE, [(40, 34, 36), (30, 26, 28), (50, 40, 40)])))
    return recolor(img, t)


def rat_banded(img, fw):
    """field rat: tawny fur, ringed tail, pale snout"""
    tawny = [(64, 40, 16), (104, 70, 30), (110, 80, 44), (150, 112, 62), (144, 106, 58), (188, 150, 96)]
    t = dict(zip(RAT_FUR, tawny))
    t.update(dict(zip(RAT_NOSE, [(236, 200, 186), (200, 160, 150), (180, 130, 110)])))
    ring = [(70, 44, 24), (84, 54, 30), (96, 62, 36)]

    def tail(x, y, c):
        if c in RAT_TAIL:
            i = RAT_TAIL.index(c)
            return ring[i] if (x % fw) % 2 == 0 else c
        return None
    return recolor(img, t, tail)


# ---------------------------------------------------------------- gnoll scout (12x15 frames)
GN_FUR = [(199, 150, 84), (155, 88, 28), (157, 108, 42), (128, 75, 26), (247, 198, 132)]
GN_CHEST = [(221, 206, 184), (174, 157, 134), (130, 116, 92), (119, 97, 70), (192, 166, 133)]
EYE = (0, 0, 0)
WHITE_EYE = (236, 236, 228)


def gnoll_bloody(img, fw):
    """blood-soaked chest and muzzle, white eyes"""
    blood = [(176, 70, 64), (140, 44, 40), (112, 40, 36), (98, 44, 38), (160, 60, 54)]
    t = {EYE: WHITE_EYE}

    def spatter(x, y, c):     # stains on the chest and drops on the fur, fixed to the frame so they don't jump around
        fx = x % fw
        if c in GN_CHEST and (y >= 10 or (y == 9 and fx % 3 == 1)):   # a dark stain over the belly
            return blood[GN_CHEST.index(c)]
        if c in GN_FUR[:3] and (fx * 7 + y * 3) % 17 == 0:
            return (140, 24, 24)
        if 5 <= y <= 6 and fx >= 10 and c in GN_FUR:
            return (150, 30, 30)
        return None
    return recolor(img, t, spatter)


def gnoll_mangy(img, fw):
    """grey mangy fur, pale chest, white eyes, a bloody muzzle"""
    fur = [(150, 142, 128), (104, 92, 76), (118, 108, 92), (84, 74, 62), (188, 180, 164)]
    chest = [(206, 200, 190), (164, 156, 146), (124, 118, 108), (110, 100, 88), (184, 176, 164)]
    t = dict(zip(GN_FUR, fur))
    t.update(dict(zip(GN_CHEST, chest)))
    t[EYE] = WHITE_EYE

    def muzzle(x, y, c):
        fx = x % fw
        if 5 <= y <= 6 and fx >= 9 and c != EYE and c not in [(36, 13, 1), (97, 46, 7), (64, 22, 3)]:
            return (150, 30, 30)
        return None
    return recolor(img, t, muzzle)


def build():
    rat = Image.open(A + 'rat.png').convert('RGBA')
    r0 = row(rat, 16, 15)
    rats = Image.new('RGBA', (rat.width, 15 * 2), (0, 0, 0, 0))
    rats.alpha_composite(rat_grey(r0), (0, 0))
    rats.alpha_composite(rat_banded(r0, 16), (0, 15))
    rats.save(A + 'seshpd_rat_vars.png')

    gn = Image.open(A + 'gnoll.png').convert('RGBA')
    g0 = row(gn, 12, 15)
    gns = Image.new('RGBA', (gn.width, 15 * 2), (0, 0, 0, 0))
    gns.alpha_composite(gnoll_bloody(g0, 12), (0, 0))
    gns.alpha_composite(gnoll_mangy(g0, 12), (0, 15))
    gns.save(A + 'seshpd_gnoll_vars.png')
    return r0, rats, g0, gns


if __name__ == '__main__':
    r0, rats, g0, gns = build()
    if len(sys.argv) > 1:
        W = 16 * 4
        pv = Image.new('RGBA', (W * 2 + 8, 15 * 3), (60, 60, 66, 255))
        for k, im in enumerate([r0, rats.crop((0, 0, 256, 15)), rats.crop((0, 15, 256, 30))]):
            pv.alpha_composite(im.crop((0, 0, W, 15)), (0, 15 * k))
        for k, im in enumerate([g0, gns.crop((0, 0, 256, 15)), gns.crop((0, 15, 256, 30))]):
            pv.alpha_composite(im.crop((0, 0, 48, 15)), (W + 8, 15 * k))
        pv.resize((pv.width * 6, pv.height * 6), Image.NEAREST).save(sys.argv[1])
