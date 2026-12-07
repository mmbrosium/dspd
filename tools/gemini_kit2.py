"""seshpd: o mesmo kit do gemini_kit.py, para qualquer índice do items.png.
uso: python3 tools/gemini_kit2.py PASTA "indice:nome:ref1,ref2,ref3" ...
(refs = índices de itens originais do SPD para a imagem ESTILO)"""
import sys, os
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(__file__))
import style_check as sc
from gemini_kit import big, PINK, F

def main(d, specs):
    os.makedirs(d, exist_ok=True)
    for spec in specs:
        idx, name, refs = spec.split(':')
        idx = int(idx); refs = [int(r) for r in refs.split(',') if r]
        s = sc.cr(idx)
        pre = os.path.join(d, f'{idx}_{name}')
        big(s, PINK).convert('RGB').save(pre + '_EDITAR.png')
        W = 16 * 16
        o = Image.new('RGB', (max(1, len(refs)) * (W + 20) + 20, W + 60), (46, 48, 44)); dr = ImageDraw.Draw(o)
        dr.text((20, 8), 'ESTILO DO JOGO (itens originais) - copiar o acabamento, NÃO o objeto', fill=(255, 220, 90), font=F(13))
        for j, i in enumerate(refs):
            r = Image.new('RGBA', (W, W), (62, 64, 60, 255)); r.alpha_composite(sc.cr(i).resize((W, W), Image.NEAREST))
            o.paste(r.convert('RGB'), (20 + j * (W + 20), 40))
        o.save(pre + '_ESTILO.png')
        m = big(s, PINK).convert('RGB'); dr = ImageDraw.Draw(m)
        for g in range(1, 4):
            dr.line((g * 128, 0, g * 128, 512), fill=(255, 255, 255), width=2)
            dr.line((0, g * 128, 512, g * 128), fill=(255, 255, 255), width=2)
        for r_ in range(4):
            for c in range(4):
                dr.text((c * 128 + 6, r_ * 128 + 4), 'ABCD'[c] + str(r_ + 1), fill=(255, 255, 255), font=F(22), stroke_width=2, stroke_fill=(0, 0, 0))
        m.save(pre + '_MAPA.png')
    print(len(specs), 'itens em', d)

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
