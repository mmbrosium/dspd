"""seshpd: 'fiscal de estilo' para os sprites novos de itens (SESHPD+0..87).
Aplica os filtros automáticos e gera uma folha antes/depois. Não altera items.png.
  1  trava de paleta: cada cor vira a cor parecida mais próxima entre as usadas em 3+ itens originais do SPD
     (se nenhuma for parecida, a cor fica como está)
  3a remove pixels soltos (sem vizinho sólido nas 8 direções)
  3b no máximo 13 cores (90% dos itens do SPD ficam nisso) (junta a cor menos usada na mais parecida)
  3d contorno preto SÓLIDO (sprite sem sombra translúcida): o anel preto de fora sai e vira sombra
  3c refaz o contorno como o SPD: preto alfa 102 em volta de tudo (8 vizinhos)
uso: python3 tools/style_check.py SAIDA_DIR [--tol=36] [--apply]"""
import sys, os
from collections import Counter
from PIL import Image, ImageDraw, ImageFont

SRC = os.path.join(os.path.dirname(__file__), '..', 'core/src/main/assets/sprites/items.png')
SHADOW = (0, 0, 0, 102)
MAXC = 13   # p90 dos itens originais
PAL_TOL = 36   # diferença máxima (ao quadrado) para trocar uma cor pela do SPD
KEEP_LOOSE = {86}  # estilhaços: o pó é de propósito
im = Image.open(SRC).convert('RGBA')

def cr(i):
    x, y = (i % 16) * 16, (i // 16) * 16
    return im.crop((x, y, x + 16, y + 16))

def solids(s):
    return {(x, y): s.getpixel((x, y))[:3] for y in range(16) for x in range(16) if s.getpixel((x, y))[3] == 255}

def n8(x, y):
    return [(x + dx, y + dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1) if (dx or dy)]

def outline(so):
    return {p for q in so for p in n8(*q) if p not in so and 0 <= p[0] < 16 and 0 <= p[1] < 16}

# --- common SPD palette ---
use = Counter()
for i in range(512):
    use.update(set(solids(cr(i)).values()))
PAL = [c for c, v in use.items() if v >= 3]

def lab(c):
    def f(u):
        u /= 255; u = ((u + .055) / 1.055) ** 2.4 if u > .04045 else u / 12.92; return u
    r, g, b = map(f, c)
    X = (r * .4124 + g * .3576 + b * .1805) / .9505
    Y = r * .2126 + g * .7152 + b * .0722
    Z = (r * .0193 + g * .1192 + b * .9505) / 1.089
    g3 = lambda t: t ** (1 / 3) if t > .008856 else 7.787 * t + 16 / 116
    return (116 * g3(Y) - 16, 500 * (g3(X) - g3(Y)), 200 * (g3(Y) - g3(Z)))
LP = {c: lab(c) for c in PAL}
def dist(a, b):
    A, B = lab(a), lab(b); return sum((p - q) ** 2 for p, q in zip(A, B))
cache = {}
def nearest(c):
    if c not in cache:
        L = lab(c); best = min(PAL, key=lambda p: sum((u - v) ** 2 for u, v in zip(L, LP[p])))
        #trava: só troca se a cor do SPD for parecida (diferença < 12); senão mantém a nossa
        cache[c] = best if sum((u - v) ** 2 for u, v in zip(L, LP[best])) < PAL_TOL else c
    return cache[c]

def stats(s):
    so = solids(s)
    sh = {(x, y) for y in range(16) for x in range(16) if 0 < s.getpixel((x, y))[3] < 255}
    orph = sum(1 for q in so if not any(p in so for p in n8(*q)))
    gaps = len(outline(so) - sh)
    off = sum(1 for c in so.values() if use[c] < 3)
    return dict(cores=len(set(so.values())), px=len(so), soltos=orph, buracos=gaps,
                fora=round(100 * off / max(1, len(so))))

def has_shadow(s):
    return any(0 < s.getpixel((x, y))[3] < 255 for y in range(16) for x in range(16))

def fix(s, k=-1):
    so = solids(s)
    if not has_shadow(s):                                                        # 3d
        edge = [q for q in so if any(p not in so for p in n8(*q))]
        dark = [q for q in edge if lab(so[q])[0] < 22]
        if len(dark) > len(edge) / 2 and len(dark) < 0.4 * len(so):   #trava: não apagar o item
            so = {q: c for q, c in so.items() if q not in set(dark)}
    if k not in KEEP_LOOSE:
        so = {q: c for q, c in so.items() if any(p in so for p in n8(*q))}      # 3a
    so = {q: nearest(c) for q, c in so.items()}                                  # 1
    while len(set(so.values())) > MAXC:                                          # 3b
        cnt = Counter(so.values()); worst = min(cnt, key=cnt.get)
        to = min((c for c in cnt if c != worst), key=lambda c: dist(c, worst))
        so = {q: (to if c == worst else c) for q, c in so.items()}
    #vidro e brilhos semitransparentes (não pretos) ficam como estão
    glass = {(x, y): s.getpixel((x, y)) for y in range(16) for x in range(16)
             if 0 < s.getpixel((x, y))[3] < 255 and s.getpixel((x, y))[:3] != (0, 0, 0)}
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for p in outline(set(so) | set(glass)): out.putpixel(p, SHADOW)              # 3c
    for q, c in glass.items(): out.putpixel(q, c)
    for q, c in so.items(): out.putpixel(q, c + (255,))
    return out

NAMES = ["acolchoada", "manto amarelo", "manto", "túnica marrom", "capa leve", "couro sintético", "pele", "malha de couro",
         "peitoral", "escamas de couro", "placas de couro", "brigantina", "escamas de dragão", "geleia de Goo", "estilhaço grande",
         "bandagem", "álcool", "kit de costura", "pano rasgado", "tala"]
CL = ["Guerreiro", "Mago", "Ladino", "Caçadora", "Duelista", "Clériga"]
for cat in ["Família", "Amigos", "Tesouro", "Infância"]:
    for c in CL: NAMES.append(f"lembr. {cat[:4]}/{c[:4]}")
NAMES += ["caixote", "pedra de afiar", "creme de polir", "lampião aceso", "lampião apagado", "gota de óleo", "frasco de óleo",
          "frasco vazio", "erva vermelha", "erva azul", "erva amarela", "erva VV", "erva VA", "erva VAA", "biscoito", "bolacha",
          "cerveja", "hidromel", "molotov", "cantil", "maçã", "cenoura", "batata"]
for k in range(8): NAMES += [f"comida {k+1} arriscada", f"comida {k+1} podre"]
NAMES += ["máscara de esporos", "luva mágica", "bolsa purificadora", "estilhaços", "nó de fungo"]

if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    outdir = args[0] if args else '.'
    if '--tol' in ' '.join(sys.argv):
        PAL_TOL = int([a for a in sys.argv if a.startswith('--tol=')][0][6:])
    Z, COLS = 5, 6
    CW, CH = 16 * Z * 2 + 36, 16 * Z + 58
    items = [(k, cr(512 + k)) for k in range(88) if solids(cr(512 + k))]
    rows = (len(items) + COLS - 1) // COLS
    sheet = Image.new('RGBA', (COLS * CW + 20, rows * CH + 70), (30, 30, 36, 255))
    d = ImageDraw.Draw(sheet)
    F = lambda sz, b=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if b else ''), sz)
    d.text((10, 8), "Sprites novos do seshpd — ANTES (esq.) e DEPOIS dos filtros (dir.)", fill=(255, 220, 90), font=F(18, True))
    d.text((10, 34), "c=cores  s=pixels soltos  b=falhas na sombra translúcida  f=% de cores fora da paleta do SPD   (vermelho = fora do padrão do SPD)",
           fill=(200, 200, 200), font=F(12))
    fixed = Image.open(SRC).convert('RGBA')
    report = []
    for n, (k, s) in enumerate(items):
        x0, y0 = 10 + (n % COLS) * CW, 64 + (n // COLS) * CH
        f = fix(s, k)
        fixed.paste(f, ((512 + k) % 16 * 16, (512 + k) // 16 * 16))
        for j, spr in enumerate((s, f)):
            bx = x0 + j * (16 * Z + 12)
            d.rectangle((bx - 2, y0 - 2, bx + 16 * Z + 1, y0 + 16 * Z + 1), fill=(62, 64, 60, 255))
            sheet.alpha_composite(spr.resize((16 * Z, 16 * Z), Image.NEAREST), (bx, y0))
        d.text((x0 + 16 * Z + 1, y0 + 30), "→", fill=(160, 160, 160), font=F(12))
        name = NAMES[k] if k < len(NAMES) else f"#{k}"
        d.text((x0, y0 + 16 * Z + 4), f"{k} {name}", fill=(235, 235, 235), font=F(11, True))
        st, sf = stats(s), stats(f)
        bad = lambda key, v: {'cores': v > MAXC, 'soltos': v > 0, 'buracos': v > 18, 'fora': v > 50}[key]
        xx = x0
        for key, lab_ in (('cores', 'c'), ('soltos', 's'), ('buracos', 'b'), ('fora', 'f')):
            t = f"{lab_}{st[key]}>{sf[key]} "
            d.text((xx, y0 + 16 * Z + 20), t, fill=(240, 90, 90) if bad(key, st[key]) else (150, 200, 150), font=F(10))
            xx += d.textlength(t, font=F(10))
        report.append((k, name, st, sf))
    sheet.save(os.path.join(outdir, 'sprites_antes_depois.png'))
    fixed.save(os.path.join(outdir, 'items_filtrado.png'))
    with open(os.path.join(outdir, 'fiscal.txt'), 'w') as fh:
        for k, name, st, sf in report: fh.write(f"{k:3} {name:24} antes {st}  depois {sf}\n")
    print(len(items), "sprites")
    if '--apply' in sys.argv:
        fixed.save(SRC); print("aplicado em items.png")
