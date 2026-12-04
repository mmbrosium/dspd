"""seshpd: ida e volta com IAs de imagem.
  out DIR          gera cada item novo ampliado 32x (512x512), pixels nítidos, fundo transparente
  in  NUM ARQ.png  lê a imagem que a IA devolveu (qualquer tamanho), reduz para 16x16, tira fundo e borrão,
                   prende nas cores do SPD (quando parecidas), refaz a sombra e grava no slot do item.
                   Grava também ARQ_16.png e ARQ_cmp.png (antes/depois) para conferir.
  in  NUM ARQ.png --preview   só gera a comparação, não mexe no jogo"""
import sys, os
from collections import Counter
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
import style_check as sc

SES, Z = 512, 32

def out(d):
    os.makedirs(d, exist_ok=True)
    for k in range(88):
        s = sc.cr(SES + k)
        if not sc.solids(s): continue
        name = (sc.NAMES[k] if k < len(sc.NAMES) else str(k)).replace('/', '-').replace(' ', '_')
        s.resize((16 * Z, 16 * Z), Image.NEAREST).save(os.path.join(d, f'{k:02d}_{name}.png'))
    print('ok', d)

def bg_color(im):
    """cor de fundo = a mais comum nas bordas (se a imagem não for transparente)"""
    w, h = im.size
    edge = [im.getpixel((x, y)) for x in range(w) for y in (0, h - 1)] + [im.getpixel((x, y)) for y in range(h) for x in (0, w - 1)]
    c = Counter(p[:3] for p in edge if p[3] > 128)
    return c.most_common(1)[0][0] if c and sum(c.values()) > len(edge) * .5 else None

MAGIC = (7, 251, 129)   #cor marcadora improvável

def to16(path, cells=14):
    from PIL import ImageDraw
    im = Image.open(path).convert('RGBA')
    bg = bg_color(im)
    w, h = im.size
    # fundo = só o que encosta na borda (brilho branco no meio do item fica)
    if bg:
        rgb = im.convert('RGB')
        test = rgb.copy()
        sat = max(bg) - min(bg) > 120   #fundo colorido (verde/rosa): sombra sobre ele também é fundo
        rp = rgb.load()
        if sat:
            #chroma key (verde/rosa puro): tudo que for o fundo ou o fundo sombreado sai, até em buraco fechado
            bb = sum(v * v for v in bg)
            for y in range(h):
                for x in range(w):
                    p = rp[x, y]; t = sum(a * b for a, b in zip(p, bg)) / bb
                    if 0.25 < t < 1.1 and sum((a - t * b) ** 2 for a, b in zip(p, bg)) < 35 ** 2: rp[x, y] = MAGIC
        else:
            #fundo branco/cinza: só o que encosta na borda (brilho branco no meio do item fica)
            for c in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
                if rp[c] != MAGIC: ImageDraw.floodfill(rgb, c, MAGIC, thresh=40)
        a = im.getchannel('A'); im = rgb.convert('RGBA'); im.putalpha(a)
    def isbg(p): return p[3] < 128 or p[:3] == MAGIC
    px = im.load()
    xs = [x for x in range(w) for y in range(0, h, max(1, h // 64)) if not isbg(px[x, y])]
    ys = [y for y in range(h) for x in range(0, w, max(1, w // 64)) if not isbg(px[x, y])]
    box = (min(xs), min(ys), max(xs) + 1, max(ys) + 1)
    obj = im.crop(box); ow, oh = obj.size
    side = max(ow, oh)
    # o objeto ocupa no máximo 14 px (sobra 1 px de cada lado para a sombra)
    cell = side / cells
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    ox = (16 - round(ow / cell)) // 2; oy = (16 - round(oh / cell)) // 2
    op = obj.load()
    for gy in range(round(oh / cell)):
        for gx in range(round(ow / cell)):
            # cor mais frequente no miolo da célula (ignora as bordas borradas)
            x0, y0 = gx * cell, gy * cell
            samp = Counter()
            for sy in range(int(y0 + cell * .25), max(int(y0 + cell * .25) + 1, int(y0 + cell * .75))):
                for sx in range(int(x0 + cell * .25), max(int(x0 + cell * .25) + 1, int(x0 + cell * .75))):
                    if sx < ow and sy < oh:
                        p = op[sx, sy]
                        samp['bg' if isbg(p) else (p[0] // 8 * 8, p[1] // 8 * 8, p[2] // 8 * 8)] += 1
            if not samp: continue
            c, n = samp.most_common(1)[0]
            if c != 'bg' and 0 <= ox + gx < 16 and 0 <= oy + gy < 16:
                out.putpixel((ox + gx, oy + gy), c + (255,))
    # anel cinza/preto em volta (sombra ou contorno que a IA desenhou): sai, o jogo refaz a sombra
    so = sc.solids(out)
    edge = [q for q in so if any(p not in so for p in sc.n8(*q))]
    gray = [q for q in edge if (sc.lab(so[q])[1] ** 2 + sc.lab(so[q])[2] ** 2) ** .5 < 10]
    if len(gray) > len(edge) / 2 and len(gray) < .4 * len(so):
        for q in gray: out.putpixel(q, (0, 0, 0, 0))
    return out

def recenter(s16, k):
    """põe o item no mesmo lugar do original"""
    o = sc.solids(sc.cr(SES + k)); n = sc.solids(s16)
    if not o or not n: return s16
    cx = lambda d, i: (min(p[i] for p in d) + max(p[i] for p in d)) / 2
    dx, dy = round(cx(o, 0) - cx(n, 0)), round(cx(o, 1) - cx(n, 1))
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), c in n.items():
        if 0 <= x + dx < 16 and 0 <= y + dy < 16: out.putpixel((x + dx, y + dy), c + (255,))
    return out

def finish(s16, k):
    # mesmas regras do fiscal: pixels soltos, paleta SPD quando parecida, máx. 13 cores, sombra do SPD
    return sc.fix(s16, k)

def cmp_img(before, after, path):
    W = 16 * 12
    o = Image.new('RGBA', (W * 2 + 30, W + 20), (62, 64, 60, 255))
    o.alpha_composite(before.resize((W, W), Image.NEAREST), (10, 10))
    o.alpha_composite(after.resize((W, W), Image.NEAREST), (W + 20, 10))
    o.save(path)

def inn(k, path, preview=False):
    k = int(k)
    o = sc.solids(sc.cr(SES + k))
    target = max(max(p[0] for p in o) - min(p[0] for p in o), max(p[1] for p in o) - min(p[1] for p in o)) + 1
    #a IA pode ter desenhado (ou não) um anel em volta: testa os dois tamanhos e fica com o que bate com o original
    best = None
    for cells in (target, target + 2):
        r = to16(path, cells); n = sc.solids(r)
        if not n: continue
        size = max(max(p[0] for p in n) - min(p[0] for p in n), max(p[1] for p in n) - min(p[1] for p in n)) + 1
        if best is None or abs(size - target) < best[0]: best = (abs(size - target), r)
    s = finish(recenter(best[1], k), k)
    base = os.path.splitext(path)[0]
    s.save(base + '_16.png'); cmp_img(sc.cr(SES + k), s, base + '_cmp.png')
    print('stats', sc.stats(s))
    if not preview:
        im = Image.open(sc.SRC).convert('RGBA')
        im.paste(s, ((SES + k) % 16 * 16, (SES + k) // 16 * 16)); im.save(sc.SRC)
        print('gravado no item', k)

if __name__ == '__main__':
    if sys.argv[1] == 'out': out(sys.argv[2])
    else: inn(sys.argv[2], sys.argv[3], '--preview' in sys.argv)
