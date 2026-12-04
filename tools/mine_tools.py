# seshpd 955: blacksmith mine tools/items (provisional icons) at SESHPD+84..87
#  84 luva mágica  85 bolsa purificadora  86 estilhaço de cristal  87 nó de fungo
from PIL import Image
PATH = 'core/src/main/assets/sprites/items.png'
im = Image.open(PATH).convert('RGBA')
OUT = (26, 24, 30)

def slot(i):
    return (i % 16) * 16, 512 + (i // 16) * 16

def draw(i, rows, pal):
    ox, oy = slot(i)
    for x in range(16):
        for y in range(16):
            im.putpixel((ox + x, oy + y), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                c = OUT if ch == 'o' else pal[ch]
                im.putpixel((ox + x, oy + y), tuple(c) + (255,))

glove = [
 "....o.o.o.....",
 "...oaoaoao....",
 "...oaoaoaoo...",
 "...oaoaoaoao..",
 "...oabababao..",
 ".o.oabbbbbao..",
 "oaooabbbbbbo..",
 "oabbabbbbbbo..",
 ".oabbbbbbbbo..",
 "..oabbbbbbo...",
 "...occccco....",
 "...ocdcdco....",
 "...occccco....",
 "....ooooo.....",
]
draw(84, glove, {'a': (150, 210, 240), 'b': (90, 150, 200), 'c': (120, 80, 150), 'd': (230, 220, 120)})

bag = [
 ".....ooo......",
 "....oaaao.....",
 ".....oao......",
 "....ooooo.....",
 "...obbbbbo....",
 "..obcbbbbbo...",
 ".obccbbbbbbo..",
 ".obcbbddbbbo..",
 ".obbbdeedbbo..",
 ".obbbdeedbbo..",
 ".obbbbddbbbo..",
 "..obbbbbbbo...",
 "...ooooooo....",
]
draw(85, bag, {'a': (200, 170, 90), 'b': (210, 205, 185), 'c': (245, 245, 235), 'd': (90, 170, 120), 'e': (170, 240, 190)})

shard = [
 "......o.....",
 ".....oao....",
 ".....oabo...",
 "....oaabo...",
 "....oabbo...",
 "...oaabbco..",
 "...oabbbco..",
 "..oaabbcco..",
 "..oabbbcco..",
 "...oabbco...",
 "....obco....",
 ".....oo.....",
]
draw(86, shard, {'a': (240, 250, 255), 'b': (140, 200, 240), 'c': (70, 120, 200)})

node = [
 "....ooooo....",
 "...oaaaaao...",
 "..oaabaabao..",
 "..oaaaaaaao..",
 "...ooccoo....",
 "....occo.....",
 "...odccdo....",
 "..od.cc.do...",
 ".od..oo..do..",
 ".o........o..",
]
draw(87, node, {'a': (170, 110, 160), 'b': (240, 200, 230), 'c': (220, 210, 180), 'd': (150, 140, 110)})
im.save(PATH)
sheet = Image.new('RGBA', (64, 16))
for k in range(4):
    x, y = slot(84 + k)
    sheet.paste(im.crop((x, y, x + 16, y + 16)), (k * 16, 0))
sheet.resize((512, 128), Image.NEAREST).save('/tmp/claude-0/-home-user-seshpd/6713a61a-be9e-5923-b07a-58f13bd54220/scratchpad/minetools.png')
