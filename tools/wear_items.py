# seshpd: icons for the "Danificado" restore items (SESHPD+45, +46 = 557, 558 in items.png)
#   557 pedra de amolar (whetstone)   558 creme de polir (polishing cream)
import sys
from PIL import Image
import props3

PATH = 'core/src/main/assets/sprites/items.png'
sheet = Image.open(PATH).convert('RGBA')
for idx, img in ((557, props3.whetstone()), (558, props3.polish_cream())):
    x, y = (idx % 16) * 16, (idx // 16) * 16
    sheet.paste((0, 0, 0, 0), (x, y, x + 16, y + 16))
    sheet.alpha_composite(img, (x, y))
sheet.save(PATH)
if len(sys.argv) > 1:
    pv = sheet.crop((13 * 16, 34 * 16, 15 * 16, 35 * 16))
    pv.resize((pv.width * 8, pv.height * 8), Image.NEAREST).save(sys.argv[1])
