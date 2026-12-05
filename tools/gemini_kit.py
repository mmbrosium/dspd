"""seshpd: kit para retocar ícones no Gemini (ou outra IA de imagem).
Para cada item novo gera, numa pasta:
  NN_nome_EDITAR.png      o ícone ampliado 32x em fundo rosa #FF00FF (é ESTE que a IA edita)
  NN_nome_ESTILO.png      itens originais do SPD parecidos, para a IA copiar o estilo (só referência)
  NN_nome_MAPA.png        o ícone com uma grade A1..D4 (cada zona = 4x4 pixels) para pedir ajustes por zona
uso: python3 tools/gemini_kit.py PASTA"""
import sys, os
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
import style_check as sc
import sprite_xlsx as sx

SES, Z = 512, 32
PINK = (255, 0, 255, 255)
#bases escolhidas à mão onde a máquina erra
OVERRIDE = {84: [98, 133], 85: [480], 86: [275], 87: [439]}
F = lambda sz: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', sz)

def big(s, bg):
    #sem a sombra translúcida: no rosa ela vira roxo e a IA acha que é desenho (o jogo refaz a sombra)
    t = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            p = s.getpixel((x, y))
            if p[3] == 255 or (p[3] > 0 and p[:3] != (0, 0, 0)): t.putpixel((x, y), p)
    o = Image.new('RGBA', (16 * Z, 16 * Z), bg)
    o.alpha_composite(t.resize((16 * Z, 16 * Z), Image.NEAREST))
    return o

def main(d):
    os.makedirs(d, exist_ok=True)
    names = sx.spd_names()
    for k in range(88):
        s = sc.cr(SES + k)
        if not sc.solids(s): continue
        name = (sc.NAMES[k] if k < len(sc.NAMES) else str(k)).replace('/', '-').replace(' ', '_')
        pre = os.path.join(d, f'{k:02d}_{name}')
        big(s, PINK).convert('RGB').save(pre + '_EDITAR.png')
        # estilo: bases do SPD lado a lado, fundo escuro do inventário
        refs = OVERRIDE.get(k) or sx.suggest(k)[:3]
        W = 16 * 16
        o = Image.new('RGB', (len(refs) * (W + 20) + 20, W + 60), (46, 48, 44)); dr = ImageDraw.Draw(o)
        dr.text((20, 8), 'ESTILO DO JOGO (itens originais) - copiar o acabamento, NÃO o objeto', fill=(255, 220, 90), font=F(13))
        for j, i in enumerate(refs):
            r = Image.new('RGBA', (W, W), (62, 64, 60, 255)); r.alpha_composite(sc.cr(i).resize((W, W), Image.NEAREST))
            o.paste(r.convert('RGB'), (20 + j * (W + 20), 40))
        o.save(pre + '_ESTILO.png')
        # mapa com zonas
        m = big(s, PINK).convert('RGB'); dr = ImageDraw.Draw(m)
        for g in range(1, 4):
            dr.line((g * 128, 0, g * 128, 512), fill=(255, 255, 255), width=2)
            dr.line((0, g * 128, 512, g * 128), fill=(255, 255, 255), width=2)
        for r_ in range(4):
            for c in range(4):
                dr.text((c * 128 + 6, r_ * 128 + 4), 'ABCD'[c] + str(r_ + 1), fill=(255, 255, 255), font=F(22),
                        stroke_width=2, stroke_fill=(0, 0, 0))
        m.save(pre + '_MAPA.png')
    print('kit em', d)

if __name__ == '__main__':
    main(sys.argv[1])
