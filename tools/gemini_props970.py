#!/usr/bin/env python3
"""seshpd 970: Gemini kit for the scenery pieces (same idea as gemini_kit.py, for sprites/seshpd_props.png).
  NNN_nome_EDITAR.png : the piece on pink #FF00FF, 32x (512x512, or 512x1024 for the tall ones)
  970_FILEIRAS.png    : every piece by region, numbered, 8x on pink (to talk about rows)
  970_ESTILO.png      : pieces already in the game, for the finish (barrels, crates, urns, lights)
Back from Gemini: python3 tools/gemini_props970.py --import PASTA  (reads NNN_*.png, 512 wide, and writes the frames)
uso: python3 tools/gemini_props970.py PASTA"""
import os, sys, glob
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
import poi969 as P

PINK = (255, 0, 255)
NAMES = {234: 'chaves', 235: 'dias_riscados', 236: 'carrinho_tombado', 237: 'poca', 238: 'minerador', 239: 'casulo',
         240: 'picareta_quebrada', 241: 'dinamite', 242: 'escora', 243: 'lanterna_carbureto', 244: 'vagonete',
         245: 'bigorna', 246: 'barril_cerveja', 247: 'braseiro', 248: 'estatua_rei', 250: 'engrenagens', 251: 'molas',
         252: 'caldeira', 253: 'braco_mecanico', 254: 'altar_ossos', 255: 'pilar_runas', 257: 'gaiola', 259: 'enxofre',
         260: 'elmo', 261: 'peitoral', 262: 'grevas', 263: 'coluna', 264: 'escombros', 265: 'chao_queimado'}
ROWS = [('Prisão', [234, 235]), ('Cavernas', [236, 237, 238, 239, 240, 241]), ('Mina', [242, 243, 244]),
        ('Cidade anã', [245, 246, 247, 248, 250, 251, 252, 253]),
        ('Profundezas', [254, 255, 257, 259, 260, 261, 262, 263, 264, 265])]
TALL = {248: 249, 255: 256, 257: 258}


def F(n):
    try: return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', n)
    except OSError: return ImageFont.load_default()


def piece(sheet, f):
    """the piece as in the game: 16x16, or 16x32 (top frame above the bottom one)"""
    cut = lambda k: sheet.crop(((k % 16) * 16, (k // 16) * 16, (k % 16) * 16 + 16, (k // 16) * 16 + 16))
    if f in TALL:
        im = Image.new('RGBA', (16, 32)); im.paste(cut(TALL[f]), (0, 0)); im.paste(cut(f), (0, 16)); return im
    return cut(f)


def on_pink(im, z):
    bg = Image.new('RGBA', (im.width * z, im.height * z), PINK + (255,))
    big = im.resize((im.width * z, im.height * z), Image.NEAREST)
    a = big.split()[3].point(lambda v: 255 if v >= 128 else 0)   # Gemini works with hard edges; soft ones are kept as solid
    bg.paste(big, (0, 0), a)
    return bg.convert('RGB')


def export(d):
    os.makedirs(d, exist_ok=True)
    sheet = Image.open(P.SHEET).convert('RGBA')
    for _, fs in ROWS:
        for f in fs:
            on_pink(piece(sheet, f), 32).save(os.path.join(d, f'{f}_{NAMES[f]}_EDITAR.png'))
    # rows
    Z, cell = 8, 16 * 8 + 24
    W = 24 + 10 * cell; H = 50 + len(ROWS) * (32 * Z + 70)
    o = Image.new('RGB', (W, H), (40, 40, 44)); dr = ImageDraw.Draw(o)
    dr.text((20, 12), 'DSPD 970 - cenário novo por região (fundo rosa = transparente)', fill=(255, 220, 90), font=F(18))
    y = 50
    for name, fs in ROWS:
        dr.text((20, y), name, fill=(150, 230, 160), font=F(16)); y += 26
        for i, f in enumerate(fs):
            im = on_pink(piece(sheet, f), Z)
            x = 20 + i * cell
            o.paste(im, (x, y + 32 * Z - im.height))
            dr.text((x, y + 32 * Z + 4), f'{f} {NAMES[f]}', fill=(230, 230, 230), font=F(11))
        y += 32 * Z + 44
    o.save(os.path.join(d, '970_FILEIRAS.png'))
    # style: pieces already in the game
    ref = [0, 1, 3, 216, 217, 219, 222, 225, 136, 134]
    o = Image.new('RGB', (20 + len(ref) * 148, 200), (46, 48, 44)); dr = ImageDraw.Draw(o)
    dr.text((20, 8), 'ESTILO DO JOGO (cenário que já existe) - copiar o acabamento, NÃO o objeto', fill=(255, 220, 90), font=F(13))
    for j, f in enumerate(ref):
        r = Image.new('RGBA', (128, 128), (62, 64, 60, 255)); r.alpha_composite(piece(sheet, f).resize((128, 128), Image.NEAREST))
        o.paste(r.convert('RGB'), (20 + j * 148, 40))
    o.save(os.path.join(d, '970_ESTILO.png'))
    print('kit em', d)


def back(d):
    """Gemini's 512-wide images back into 16x16 frames: sample the middle of each 32x32 block, pink = transparent"""
    sheet = Image.open(P.SHEET).convert('RGBA')
    for path in sorted(glob.glob(os.path.join(d, '[0-9][0-9][0-9]_*.png'))):
        f = int(os.path.basename(path)[:3])
        if f not in NAMES: continue
        g = Image.open(path).convert('RGB')
        rows = 32 if f in TALL else 16
        g = g.resize((512, rows * 32), Image.NEAREST)
        im = Image.new('RGBA', (16, rows))
        for y in range(rows):
            for x in range(16):
                c = g.getpixel((x * 32 + 16, y * 32 + 16))
                if abs(c[0] - 255) + c[1] + abs(c[2] - 255) < 120: continue
                im.putpixel((x, y), c + (255,))
        parts = [(f, im)] if f not in TALL else [(TALL[f], im.crop((0, 0, 16, 16))), (f, im.crop((0, 16, 16, 32)))]
        for k, p in parts:
            x, y = (k % 16) * 16, (k // 16) * 16
            sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16)); sheet.alpha_composite(p, (x, y))
        print('importado', f, NAMES[f])
    sheet.save(P.SHEET)


if __name__ == '__main__':
    if '--import' in sys.argv: back(sys.argv[sys.argv.index('--import') + 1])
    else: export(sys.argv[1] if len(sys.argv) > 1 else 'gemini970')
