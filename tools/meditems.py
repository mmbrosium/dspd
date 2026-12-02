# seshpd: icons for the Pavor treatment items (indices SESHPD+15..19 = 527..531 in items.png)
import sys
from PIL import Image
P = {'#':(46,36,28,255),'W':(240,240,232,255),'w':(196,192,180,255),'c':(150,86,40,255),'g':(170,200,210,255),
     'L':(236,232,220,255),'R':(200,30,30,255),'a':(200,226,236,255),'t':(196,150,92,255),'r':(196,40,40,255),
     'S':(140,20,20,255),'s':(210,214,220,255),'C':(200,180,140,255),'k':(160,138,100,255),'b':(176,128,80,255),
     'B':(128,88,48,255),'.':None}
ICONS = {
527: ["...#####....","..#WWWWW#...",".#WWwwwWW#..","#WWw###wWW#.","#Ww#...#wW#.","#Ww#...#wW#.",
      "#WWw###wWW##",".#WWwwwWWWW#","..#WWWWWwWW#","...#####WWW#","........###."],
528: ["..####..","..#cc#..","..#cc#..","..####..","..#gg#..",".#gggg#.","#gggggg#","#LLRRLL#","#LRRRRL#",
      "#LLRRLL#","#aaaaaa#","#aaaaaa#","#gaaaag#",".######."],
529: ["#.....#####..","s#...#ttttt#.",".s#..#rrrrr#.","..s#.#SSSSS#.","...s##rrrrr#.","....s#SSSSS#.",
      ".....#rrrrr#.",".....#SSSSS#.",".....#ttttt#.","......#####.."],
530: ["..##..###....",".#CC##CCC#...","#CCCCCCCCC##.","#CkCCCCkCCCC#",".#CCCCCCCCCk#","#CCCkCCCCCC#.",
      "#CCCCCCCkCCC#",".#CkCCCCCCC#.","#CCCC##CCCC#.",".###..#C#C#..",".......#.#..."],
531: ["##############","#bbbWWbbbbWWb#","#BBBWWBBBBWWB#","##############","#bbbWWbbbbWWb#","#BBBWWBBBBWWB#",
      "##############"],
}
im = Image.open(sys.argv[1]).convert('RGBA')
for idx, rows in ICONS.items():
    x0, y0 = (idx % 16) * 16, (idx // 16) * 16
    for y in range(16):
        for x in range(16): im.putpixel((x0+x, y0+y), (0,0,0,0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if P[ch]: im.putpixel((x0+x, y0+y), P[ch])
im.save(sys.argv[1])
pv = Image.new('RGBA', (5*18, 18), (60,60,60,255))
for i, idx in enumerate(sorted(ICONS)):
    x0, y0 = (idx % 16) * 16, (idx // 16) * 16
    pv.alpha_composite(im.crop((x0, y0, x0+16, y0+16)), (i*18+1, 1))
pv.resize((pv.width*6, pv.height*6), Image.NEAREST).save(sys.argv[2])
