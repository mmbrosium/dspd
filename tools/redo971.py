#!/usr/bin/env python3
"""seshpd 971 repaginada: the 8 Gemini pieces that turned to mud when shrunk, redrawn by hand at 16px
following the Gemini drawing (same design and colours). Writes NNN_nome_mao.png (raw, no outline: the importer finishes them)."""
import os, sys
from PIL import Image

PIECES = {
 241: ('dinamite', dict(W=(165,115,65), w=(120,82,46), d=(78,52,30), H=(200,150,95), R=(205,55,42), r=(140,32,30),
                       Y=(235,225,195), O=(235,145,40), K=(42,32,28)), [
  "................",
  "................",
  "................",
  "....HHHHHHHHH...",
  "...HWWWWWWWWWd..",
  "..dwwwwwwwwwwd..",
  "..dYRYRYRYRYRd..",
  ".dRrRrRrRrRrRrd.",
  ".HHHHHHHHHHHHHw.",
  ".WWWWWWWWWWWWWd.",
  ".wOKOKOKOKOKOKd.",
  ".wKOKOKOKOKOKOd.",
  ".WWWWWWWWWWWWWd.",
  ".wwwwwwwwwwwwwd.",
  ".dddddddddddddd.",
  "................"]),
 244: ('vagonete', dict(K=(40,38,42), k=(85,80,84), G=(232,182,52), g=(165,118,30), I=(96,96,102), i=(58,56,62),
                       h=(145,145,152), U=(135,72,40), B=(30,30,34), T=(115,115,120), t=(92,62,38)), [
  "................",
  "................",
  "................",
  "....kKGkKkGK....",
  "...KkKKgKkKKk...",
  "..hhhhhhhhhhhh..",
  "..IiIIIIIIIIiI..",
  "..IiUIIIIIUIiI..",
  "..IiIIIIIIIIiI..",
  "..iiiiiiiiiiii..",
  "...BB......BB...",
  "..BhBB....BhBB..",
  "TTTBBTTTTTTBBTTT",
  ".t..t..t..t..t..",
  "................",
  "................"]),
 246: ('barril_cerveja', dict(W=(170,108,56), w=(126,78,40), d=(80,50,28), H=(205,145,85), A=(212,168,72),
                             a=(150,110,40), F=(240,232,205)), [
  "................",
  "................",
  "................",
  "................",
  "...wwwwwwwddd...",
  "..wHHWAWWWdHHd..",
  ".wWHWWAWWdHWWWd.",
  ".wWWWWAWWdWwwWd.",
  ".wWWWWAWWdWwwWd.",
  ".wWWWWAWWdWWWWd.",
  "..wwwwAwwwdWAWd.",
  "...wwwawwwwdAd..",
  "....d.....d.aF..",
  "...dWd...dWd.F..",
  "..dWWWd.dWWWd...",
  "................"]),
 250: ('engrenagens', dict(I=(72,72,78), i=(44,43,48), h=(118,118,126), K=(24,22,25), G=(222,170,58),
                          g=(150,104,34), Y=(250,216,112)), [
  "................",
  "................",
  "....ii..ii......",
  "...iIIhhIIi.....",
  ".iiIIhhhhIIii...",
  ".iIIhiiiihIIi...",
  "..IhiKKKKihI....",
  ".iIhiKKKKihIi...",
  ".iIIhiKKihIIii..",
  "..iIIhiihIIG.YG.",
  ".iiIIIIIIIGgYYGG",
  "...iIi.iIGYgKgYG",
  "....i...iGYgKgY.",
  ".........GgYYgG.",
  "..........G.gG..",
  "................"]),
 251: ('molas', dict(I=(112,112,120), i=(56,56,62), h=(168,168,176), A=(205,162,62), a=(140,105,35), K=(30,28,30)), [
  "................",
  "................",
  "................",
  "................",
  "................",
  "......hih.......",
  "....h.IiI.hih...",
  "...hihhihhIiI...",
  "...IiIIiIIhih...",
  "..hihhihhIiIih..",
  "..IiIIiIIhihIi..",
  ".AhihhihhIiIihA.",
  ".aIiIIiIIhihIia.",
  "..i.hK..iI.Ah...",
  "................",
  "................"]),
 253: ('braco_mecanico', dict(B=(192,152,70), b=(132,96,40), y=(232,198,112), I=(92,92,98), i=(56,55,60),
                             h=(140,140,146), J=(62,62,68), R=(172,52,40), L=(72,92,152)), [
  "................",
  "................",
  "................",
  "................",
  "..........RyB...",
  ".........yBBbL..",
  "........yBBbbRL.",
  ".......yBBbb.R..",
  "......yBBbb..L..",
  ".....IJBbb......",
  "...iIIIJb.......",
  "..iIhIIi........",
  ".iIi.iIi.i......",
  ".Ii..Ii..Ii.....",
  ".i...i....i.....",
  "................"]),
 260: ('elmo', dict(I=(122,120,124), i=(76,73,77), h=(178,175,178), K=(26,20,20), U=(142,82,40), u=(96,56,30)), [
  "................",
  "................",
  "................",
  "................",
  "....iiiii.......",
  "...iIhhIIi......",
  "..iIhhIUIIi.....",
  "..IIhIIIKKi.....",
  "..IUIIKKKKi.....",
  "..IIIiKKKKIi....",
  "..iIUIIKKKIi....",
  "..iIIUIIiIIi.hI.",
  "...iiIIi.iiIhIKI",
  "....i.iiI.iIIKIK",
  ".........iiiiii.",
  "................"]),
}

CAGE_PAL = dict(I=(100,84,72), i=(62,50,44), U=(145,84,46), S=(228,218,184), s=(162,150,120))
CAGE_BODY = [
  "......iUi.......",
  "......i.i.......",
  ".......U........",
  ".....iIUIi......",
  "....iI.I.Ii.....",
  "...iI..I..Ii....",
  "...IUIUIUIUI....",
  "...I.I.I.I.I....",
  "...I.I.I.I.I....",
  "...IUIUIUIUI....",
  "...I.I.I.I.I....",
  "...I.ISSI.I.I...",
  "...I.SsSI.I..I..",
  "...IUIsIUIUI.I..",
  "...I.SsS.I.I.I..",
  "...I.IsSSI.I.I..",
  "...I.SSsSI.I.I..",
  "...IUIUIUIUII...",
  "...iiiiiiiiii...",
]


def paint(rows, pal, h):
    img = Image.new('RGBA', (16, h)); p = img.load()
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row, len(row))
        for x, ch in enumerate(row):
            if ch != '.': p[x, y] = pal[ch] + (255,)
    return img


def cage():
    top = 30 - len(CAGE_BODY)
    chain = [".......i........" if y % 2 == 0 else ".......I........" for y in range(top)]
    return paint(chain + CAGE_BODY + ["." * 16] * 2, CAGE_PAL, 32)


def main(d):
    for f, (n, pal, rows) in PIECES.items():
        paint(rows, pal, 16).save(os.path.join(d, f'{f}_{n}_mao.png'))
    cage().save(os.path.join(d, '257_gaiola_mao.png'))
    print('ok', len(PIECES) + 1)


if __name__ == '__main__':
    main(sys.argv[1])
