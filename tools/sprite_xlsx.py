"""seshpd: planilha pixel a pixel dos sprites novos de itens (SESHPD+0..87).

  export SAIDA.xlsx   gera a planilha: uma aba por item (grade 16x16) + a base do SPD sugerida ao lado
  import ENTRADA.xlsx lê a planilha de volta e grava em items.png (a sombra é refeita sozinha)
  bases SAIDA.png     folha com as 3 bases do SPD mais parecidas com cada item novo

Cada célula da grade tem a cor de fundo do pixel e o código dele (ex.: A5732B). Para mudar um pixel,
pinte a célula OU troque o código. Célula vazia = transparente. 'S' = sombra (ignorada: o jogo refaz).
"""
import sys, os, re
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(__file__))
import style_check as sc

ROOT = os.path.join(os.path.dirname(__file__), '..')
SRC = sc.SRC
JAVA = os.path.join(ROOT, 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java')
SES = 512


def spd_names():
    txt = open(JAVA).read()
    base = {m[0]: int(m[1]) - 1 + 16 * (int(m[2]) - 1)
            for m in re.findall(r'int (\w+)\s*=\s*xy\(\s*(\d+)\s*,\s*(\d+)\s*\)', txt)}
    out = {}
    for name, b, n in re.findall(r'public static final int (\w+)\s*=\s*(\w+)\s*\+\s*(\d+)\s*;', txt):
        if b in base:
            out.setdefault(base[b] + int(n), name)
    return out


def norm(s):
    """sprite -> (silhueta centrada 16x16, cores sólidas) para comparar formas"""
    so = sc.solids(s)
    if not so: return set(), []
    xs = [p[0] for p in so]; ys = [p[1] for p in so]
    dx = 8 - (min(xs) + max(xs) + 1) // 2; dy = 8 - (min(ys) + max(ys) + 1) // 2
    return {(x + dx, y + dy) for x, y in so}, list(so.values())


def color_sim(a, b):
    """quão parecidas são duas listas de cores (0..1), por tom médio em Lab"""
    if not a or not b: return 0
    la = [sc.lab(c) for c in a]; lb = [sc.lab(c) for c in b]
    tot = 0
    for p in la:
        tot += min(sum((u - v) ** 2 for u, v in zip(p, q)) for q in lb) ** .5
    return max(0, 1 - tot / len(la) / 40)


def suggest(k, top=3):
    m, cs = norm(sc.cr(SES + k))
    cs_s = cs[::max(1, len(cs) // 24)]
    res = []
    for i in range(1, SES):
        m2, c2 = norm(sc.cr(i))
        if not m2: continue
        iou = len(m & m2) / len(m | m2)
        if iou < .3: continue
        res.append((.6 * iou + .4 * color_sim(cs_s, c2[::max(1, len(c2) // 24)]), i))
    return [i for _, i in sorted(res, reverse=True)[:top]]


def hexc(c): return '%02X%02X%02X' % c[:3]


def export(path):
    from openpyxl import Workbook
    from openpyxl.styles import PatternFill, Font, Alignment, Border, Side
    from openpyxl.utils import get_column_letter as L
    names = spd_names()
    wb = Workbook()
    ws = wb.active; ws.title = 'Como usar'
    lines = [
        "Planilha dos sprites novos do seshpd — cada aba é um item, 16 x 16 pixels.",
        "",
        "A grade da ESQUERDA é o nosso item. A grade da DIREITA é o item original do SPD mais parecido (só referência).",
        "Cada célula = 1 pixel. A cor de fundo é a cor do pixel; o texto é o código da cor (ex.: A5732B).",
        "",
        "Para mudar um pixel: pinte a célula com outra cor OU troque o código escrito nela.",
        "Para apagar um pixel: apague o texto e tire a cor de fundo.",
        "'S' é a sombra translúcida. Não precisa desenhar: o jogo refaz a sombra sozinho em volta do item.",
        "",
        "Dica de estilo do SPD: luz vindo de cima à esquerda, 6 a 10 cores, sem pixel solto, sem contorno preto sólido.",
        "As colunas abaixo da grade mostram as cores usadas pelo item e pela base do SPD.",
        "",
        "Para IA (Gemini/ChatGPT): copie o bloco 'TEXTO' embaixo da grade. Cada linha é uma linha do sprite,",
        "16 códigos separados por espaço; '.' = transparente. Peça para devolver no MESMO formato, e cole de volta no lugar.",
        "",
        "Depois é só me mandar o arquivo: eu leio a planilha e coloco no jogo.",
    ]
    for r, t in enumerate(lines, 1): ws.cell(r, 1, t)
    ws.column_dimensions['A'].width = 120
    idx = wb.create_sheet('Índice')
    idx.append(['nº', 'item', 'aba', 'base SPD sugerida 1', 'base 2', 'base 3'])
    thin = Side(style='thin', color='555555')
    for k in range(88):
        s = sc.cr(SES + k)
        if not sc.solids(s): continue
        name = sc.NAMES[k] if k < len(sc.NAMES) else f'#{k}'
        sug = suggest(k)
        title = (f'{k:02d} ' + re.sub(r'[\[\]\*\?/\\:]', '-', name))[:31]
        idx.append([k, name, title] + [f'{names.get(i, "?")} (#{i})' for i in sug])
        w = wb.create_sheet(title)
        w['A1'] = f'{k} — {name}'; w['A1'].font = Font(bold=True, size=13)
        w['S1'] = f'BASE SPD: {names.get(sug[0], "?")} (#{sug[0]}) — só referência' if sug else 'sem base'
        w['S1'].font = Font(bold=True, color='888888')
        for col in range(1, 36): w.column_dimensions[L(col)].width = 7.2
        for row in range(3, 19): w.row_dimensions[row].height = 30

        def grid(spr, c0, locked):
            pal = []
            for y in range(16):
                for x in range(16):
                    p = spr.getpixel((x, y)); cell = w.cell(3 + y, c0 + x)
                    cell.border = Border(left=thin, right=thin, top=thin, bottom=thin)
                    cell.alignment = Alignment(horizontal='center', vertical='center')
                    if p[3] == 255:
                        h = hexc(p); cell.value = h
                        cell.fill = PatternFill('solid', fgColor=h)
                        lum = .3 * p[0] + .59 * p[1] + .11 * p[2]
                        cell.font = Font(size=7, color='000000' if lum > 110 else 'FFFFFF')
                        if h not in pal: pal.append(h)
                    elif p[3] > 0 and p[:3] == (0, 0, 0):
                        cell.value = 'S'; cell.fill = PatternFill('solid', fgColor='9A9A9A')
                        cell.font = Font(size=7, color='555555')
                    elif p[3] > 0:
                        h = hexc(p) + '%02X' % p[3]; cell.value = h  #vidro: cor + transparência
                        cell.fill = PatternFill('solid', fgColor=hexc(p)); cell.font = Font(size=6, italic=True)
            return pal

        pal = grid(s, 2, False)
        if sug: bpal = grid(sc.cr(sug[0]), 19, True)
        else: bpal = []
        w.cell(20, 2, 'cores do item:').font = Font(bold=True)
        for j, h in enumerate(pal):
            c = w.cell(21, 2 + j, h); c.fill = PatternFill('solid', fgColor=h); c.font = Font(size=7)
        w.cell(20, 19, 'cores da base SPD:').font = Font(bold=True)
        for j, h in enumerate(bpal[:16]):
            c = w.cell(21, 19 + j, h); c.fill = PatternFill('solid', fgColor=h); c.font = Font(size=7)
        w.cell(23, 2, 'TEXTO (para IA): 16 linhas x 16 códigos, "." = transparente').font = Font(bold=True)
        for y in range(16):
            row = []
            for x in range(16):
                p = s.getpixel((x, y))
                row.append(hexc(p) if p[3] == 255 else ('.' if p[3] == 0 or p[:3] == (0, 0, 0) else hexc(p) + '%02X' % p[3]))
            w.cell(24 + y, 2, ' '.join(row)).font = Font(name='Courier New', size=9)
        w.freeze_panes = 'A3'
    idx.column_dimensions['B'].width = 26; idx.column_dimensions['C'].width = 30
    for c in 'DEF': idx.column_dimensions[c].width = 28
    wb.save(path)
    print('planilha:', path)


def parse_hex(v):
    if not isinstance(v, str): return None
    v = v.strip().lstrip('#').upper()
    if re.fullmatch(r'[0-9A-F]{6}', v): return tuple(int(v[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
    if re.fullmatch(r'[0-9A-F]{8}', v): return tuple(int(v[i:i + 2], 16) for i in (0, 2, 4, 6))
    return None


def import_(path):
    from openpyxl import load_workbook
    wb = load_workbook(path)
    im = Image.open(SRC).convert('RGBA')
    changed = []
    for w in wb.worksheets:
        m = re.match(r'(\d\d) ', w.title)
        if not m: continue
        k = int(m.group(1)); orig = sc.cr(SES + k)
        # o bloco TEXTO, se alguém trocou ele inteiro, tem prioridade
        txt_rows = [w.cell(24 + y, 2).value or '' for y in range(16)]
        out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        orig_txt = [' '.join(hexc(orig.getpixel((x, y))) if orig.getpixel((x, y))[3] == 255 else
                             ('.' if orig.getpixel((x, y))[3] == 0 or orig.getpixel((x, y))[:3] == (0, 0, 0)
                              else hexc(orig.getpixel((x, y))) + '%02X' % orig.getpixel((x, y))[3])
                             for x in range(16)) for y in range(16)]
        use_text = any(a.split() != b.split() for a, b in zip(txt_rows, orig_txt))
        for y in range(16):
            toks = txt_rows[y].split() if use_text else []
            for x in range(16):
                o = orig.getpixel((x, y))
                o = (0, 0, 0, 0) if (o[3] < 255 and o[:3] == (0, 0, 0)) else o
                if use_text:
                    t = toks[x] if x < len(toks) else '.'
                    p = parse_hex(t) or (0, 0, 0, 0)
                else:
                    cell = w.cell(3 + y, 2 + x)
                    t = parse_hex(cell.value)
                    fc = cell.fill.fgColor.rgb if cell.fill and cell.fill.fill_type == 'solid' else None
                    f = parse_hex(fc[-6:]) if isinstance(fc, str) else None
                    if cell.value == 'S' and (f is None or f[:3] == (154, 154, 154)): f = None
                    if t and t != o: p = t
                    elif f and f[:3] != o[:3] and cell.value != 'S': p = f[:3] + (o[3] if o[3] else 255,)
                    elif cell.value in (None, '') and f is None: p = (0, 0, 0, 0)
                    else: p = o
                out.putpixel((x, y), p)
        # sombra refeita como o SPD
        so = {(x, y) for y in range(16) for x in range(16) if out.getpixel((x, y))[3] > 0}
        for q in sc.outline(so): out.putpixel(q, sc.SHADOW)
        if out.tobytes() != orig.tobytes():
            changed.append(k)
            im.paste(out, ((SES + k) % 16 * 16, (SES + k) // 16 * 16))
    im.save(SRC)
    print('itens alterados:', changed)


def bases_sheet(path):
    names = spd_names()
    Z = 4
    items = [k for k in range(88) if sc.solids(sc.cr(SES + k))]
    COLS, CW, CH = 4, 16 * Z * 4 + 60, 16 * Z + 40
    rows = (len(items) + COLS - 1) // COLS
    sh = Image.new('RGBA', (COLS * CW + 20, rows * CH + 50), (30, 30, 36, 255)); d = ImageDraw.Draw(sh)
    F = lambda sz: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', sz)
    d.text((10, 10), "Item novo (amarelo) e as 3 bases do SPD mais parecidas (forma + cor)", fill=(255, 220, 90), font=F(16))
    for n, k in enumerate(items):
        x0, y0 = 10 + (n % COLS) * CW, 44 + (n // COLS) * CH
        for j, i in enumerate([SES + k] + suggest(k)):
            bx = x0 + j * (16 * Z + 14)
            d.rectangle((bx - 2, y0 - 2, bx + 16 * Z + 1, y0 + 16 * Z + 1), fill=(90, 80, 30) if j == 0 else (62, 64, 60))
            sh.alpha_composite(sc.cr(i).resize((16 * Z, 16 * Z), Image.NEAREST), (bx, y0))
        name = sc.NAMES[k] if k < len(sc.NAMES) else f'#{k}'
        d.text((x0, y0 + 16 * Z + 3), f"{k} {name}", fill=(235, 235, 235), font=F(10))
    sh.save(path); print('bases:', path)


if __name__ == '__main__':
    cmd, arg = sys.argv[1], sys.argv[2]
    {'export': export, 'import': import_, 'bases': bases_sheet}[cmd](arg)
