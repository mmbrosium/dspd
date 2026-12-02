# seshpd: icons for the 24 Pavor keepsakes (ItemSpriteSheet.KEEPSAKE = index 532 + category*6 + class)
import sys
from PIL import Image
P = {'#':(34,26,22),'b':(120,78,40),'B':(80,50,24),'l':(170,120,70),'g':(150,150,160),'G':(215,215,225),
     'k':(80,80,90),'u':(60,110,220),'U':(150,200,255),'n':(28,48,130),'w':(242,242,236),'W':(205,198,180),
     'r':(205,40,40),'R':(120,20,20),'p':(245,150,140),'v':(135,70,175),'V':(195,150,235),'m':(70,30,100),
     'e':(90,175,70),'E':(40,100,40),'o':(235,145,40),'O':(170,90,20),'y':(250,212,80),'Y':(185,145,60),
     'a':(215,155,45),'c':(250,250,255),'f':(255,190,60),'F':(255,245,190),'s':(190,195,205),'.':None}
I = [
# ---- família
["..g...g...g..",".#g#.#g#.#g#.","#BbbbbbbbbbB#","#bllllllllllb#"[:13],"#bkbbbkbbbkb#","#bllllllllll#","#BbbbbbbbbbB#",".#g#.#g#.#g#.","..g...g...g.."],
["....##....","...#UU#...","..#UUuu#..",".#UUuuun#.","#UUUuuunn#","#UUuuuunn#","#Uuuuuunn#","#uuuuunnn#",".#uuunnn#.","..#uunn#..","...#nn#...","....##...."],
["....#####....","....#lbb#....","..cc#lbb#....",".ccc#lbb#....","cccc#lbb#....",".cc#llbb#....","....#lbbb####","....#lbbbbbbb#","....#kkkkkkkk#",".....#########"],
["..w.r.w..",".#w#r#w#.",".#k#k#k#.","#BbbbbbB#","#blllllb#","#bbbbbbb#","#bYYYYYb#","#bbbbbbb#","#blllllb#","#bbbbbbb#","#bYYYYYb#","#bbbbbbb#",".#BbbbB#.","..#####.."],
["..#.#.#.#..",".#w#w#w#w#.",".#w#w#w#w#.",".#wwwwwwW#.","#w#WWWWWWW#","#ww#wwwwwW#",".#wWWWWWW#.",".#wwwwwwW#.",".#WWWWWWW#.",".#wwwwwwW#.","..#######.."],
[".....f.....","....fFf....","....fFf....",".....#.....","....#ww#...","....#wW#...","....#wW#...","..##aaaa##.",".#aaaaaaaa#","#Yaaaaaaaa#Y#"[:11],".#########."],
# ---- amigos
["..########..",".#ppprrppp#.","#rrpppprrrr#","#pprrrppppr#","#rrrpppprrp#",".#pprrrrpp#.","..########.."],
["....###.....","...#VVv#....","...#vmv#.###","....###.#VV#","..###...#vm#",".#VVv#...##.",".#vmv#......","..###......."],
["..##.......","..#w#......",".#aaa#.....","#aYaaa#....","#aaaaa#WWW.","#aaaaa#WwWW","#aYaaa#WWWw",".#aaa#.WwW.","..###......"],
["..........s#","........ss#.",".......s#...","......s#....",".....s#.....","....s#......","...s#.......","..b#........",".wb.........","w.r.........","..r........."],
["...######...","..#wwrrww#..",".#wwwrrwww#.","#wwwwrrwwww#","#WWWWrrWWWW#",".#wwwrrwww#.","..#wwrrww#..","...######..."],
["...#..#....","..#e#.#e#..",".#eEe#eEe#.",".#eEEeeEe#.","..#eEEEe#..","...#eEe#...","..#eEEe#...",".#eEe#E#...",".#ee#.E....","..##..E...."],
# ---- tesouro
[".........##",".......##V#","......#mmV#",".....#mmm#.","....#mmm#..","...#mmm#...","..#mmm#....","..#mm#.....",".#Ym#......","#YY#.......","##........."],
["#########..","#WWWWWWW#..","#WuWuuWW##.","#WWWWWWW#.#","#WuuWuWWW#.","#WWWWWWWW#.","#WuWuuuWW#.","#WWWWWWW#..","#WuuWWuW#..","#WWWWWW#...","########...."],
["....###....","...#pr#r#..","..#prr#rr#.",".#prrr#rrR#","#prrrr#rrR#","#rrrrr#RRR#",".#rrr#RRR#.","..#rr#RR#..","...#r#R#...","....###...."],
["#########","#BbbbbbB#",".#wWwWw#.",".#WwWwW#.",".#wWwWw#.",".#WwWwW#.",".#wWwWw#.","#BbbbbbB#","#########"],
["....##.....","...#kk#....","...#kk#....","..#aaaa#...",".#aYaaaa#..","#aaaaaaaa#.","#aYaaaaaa#.","#aaaaaaaa#.",".#aaaaaa#..","..######..."],
["..r.R.r....",".R.....R...","r.......r..","R........R.",".r......r..","..R.r.R....","....#......","...#Y#.....","..#YYY#....","...#Y#.....","...#Y#.....","....#......"],
# ---- infância
["........#l#","......#lll#",".....#lll#.","....#lll#..","...#lll#...","..w#lw#....",".#wBw#.....","#bwBw#.....","#bbw#......",".##........"],
["#########.","#WWWWWWW#.","#WrWrrWW#.","#WWWWWWW##","#WrrWrWW#.","#WWWWWWW#.","#WrWWrrW#.","#WWWWWW#..","#WrrrWW#..","########.."],
["..#####...",".#ggggg#..","#gkgkgkg#.","#ggggggg#.","#gkgkgkg#.","#ggggggg##","#gkgkgkg#g",".#ggggg#.g","..#####...g"],
["........#.",".......#k#","......#kk#",".....#kkk#","....#kkkk#","...#kkkk#.","..#kkkk#..",".#kkkk#...",".#kkk#....","#kk##.....","#k#.......","##........"],
["...####...","..#YaaY#..",".#YaaaaY#.","#YaYYYaaY#","#YaYaaaaY#","#YaYaaaaY#","#YaYYYaaY#",".#YaaaaY#.","..#YaaY#..","...####..."],
["...##.##...","..#oo#oo#..","..#oO#Oo#..",".##oOOOo##.","#ooOOOOOoo#","#oOOO#OOOO#",".##oOOOo##.","..#o#.#.#..","...#E#.....","...#E#.....","....#......"],
]
im = Image.open(sys.argv[1]).convert('RGBA')
for n, rows in enumerate(I):
    idx = 532 + n
    x0, y0 = (idx % 16) * 16, (idx // 16) * 16
    for y in range(16):
        for x in range(16): im.putpixel((x0+x, y0+y), (0,0,0,0))
    h = len(rows); w = max(len(r) for r in rows)
    ox, oy = (16 - w) // 2, (16 - h) // 2
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            c = P.get(ch)
            if c: im.putpixel((x0+ox+x, y0+oy+y), c + (255,))
im.save(sys.argv[1])
pv = Image.new('RGBA', (6*18, 4*18), (60,60,60,255))
for n in range(24):
    idx = 532 + n; x0, y0 = (idx % 16) * 16, (idx // 16) * 16
    pv.alpha_composite(im.crop((x0, y0, x0+16, y0+16)), ((n % 6)*18+1, (n // 6)*18+1))
pv.resize((pv.width*6, pv.height*6), Image.NEAREST).save(sys.argv[2])
