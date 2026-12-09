"""966: placeholder icons - fishing net (771), raw fish (772), piranha cut (773). --apply writes items.png"""
import sys
from PIL import Image
P = {'.': None, 'k': (34, 26, 22), 'b': (110, 74, 40), 'B': (156, 108, 60), 'y': (196, 160, 100), 'Y': (226, 200, 140),
     'g': (70, 86, 96), 'G': (120, 146, 160), 'W': (196, 214, 222), 'w': (232, 240, 244), 'e': (20, 20, 24),
     'r': (150, 40, 40), 'R': (196, 70, 64), 'p': (232, 136, 126), 'P': (246, 190, 176), 't': (240, 236, 220)}
NET = [
"................",
"..kkkkkkkkkkkk..",
".kbBBBBBBBBBBbk.",
".kBkyk.kyk.kyBk.",
".kByYykyYykyYBk.",
".kBk.kyk.kyk.Bk.",
".kByk.kyk.kykBk.",
".kBkykyYykyYyBk.",
".kBk.kyk.kyk.Bk.",
".kBykyYykyYykBk.",
".kBk.kyk.kyk.Bk.",
".kbBBBBBBBBBBbk.",
"..kkkkkkkkkkkk..",
"......kRRk......",
".......kk.......",
"................"]
FISH = [
"................",
"................",
"................",
".......kkkk.....",
".....kkGWWGkk...",
"..k.kGWwwWWGGk..",
".kGkGWWwwWWWWek.",
".kGGGWWWWWWWWWk.",
".kGkGGWWWWWWGk..",
"..k.kgGGGGGGk...",
".....kkgggkk....",
".......kkkk.....",
"................",
"................",
"................",
"................"]
PIRANHA = [
"................",
"................",
"................",
"................",
"......kkkkk.....",
"....kkRRRRRkk...",
"...kRRpPPpRRRk..",
"..kRpPPPPPpRtk..",
"..kRpPpppPpRtk..",
"..kRRpPPPpRRtk..",
"...kRRRRRRRRtk..",
"....kkrrrrrkk...",
"......kkkkk.....",
"................",
"................",
"................"]
def tile(rows):
    t = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if P[ch]: t.putpixel((x, y), P[ch] + (255,))
    return t
tiles = {771: tile(NET), 772: tile(FISH), 773: tile(PIRANHA)}
if __name__ == '__main__':
    out = Image.new('RGBA', (16 * 3 * 8, 16 * 8), (40, 40, 40, 255))
    for i, (k, t) in enumerate(sorted(tiles.items())):
        out.paste(t.resize((128, 128), Image.NEAREST), (i * 128, 0), t.resize((128, 128), Image.NEAREST))
    out.save(sys.argv[2] if len(sys.argv) > 2 else 'fishing_preview.png')
    if len(sys.argv) > 1 and sys.argv[1] == '--apply':
        f = 'core/src/main/assets/sprites/items.png'
        im = Image.open(f).convert('RGBA')
        W = im.width // 16
        for k, t in tiles.items():
            x, y = (k % W) * 16, (k // W) * 16
            im.paste(Image.new('RGBA', (16, 16), (0, 0, 0, 0)), (x, y))
            im.paste(t, (x, y))
        im.save(f)
