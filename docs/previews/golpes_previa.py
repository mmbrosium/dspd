import math, random
from PIL import Image, ImageDraw, ImageFont
A='/home/user/spd-src/core/src/main/assets/'
war=Image.open(A+'sprites/warrior.png').convert('RGBA')
rat=Image.open(A+'sprites/rat.png').convert('RGBA')
bru=Image.open(A+'sprites/brute.png').convert('RGBA')
tiles=Image.open(A+'environment/tiles_sewers.png').convert('RGBA')
FONT=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
def hero(k, flip=False):
    im=war.crop((k*12,0,k*12+12,15)); return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im
def ratf(k, flip=True):
    im=rat.crop((k*16,0,k*16+16,15)); return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im
def brutef(k, flip=False):
    im=bru.crop((k*12,0,k*12+12,16)); return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im
FLOOR=tiles.crop((0,0,16,16))
TW,TH=6,4
def floor():
    im=Image.new('RGBA',(TW*16,TH*16),(0,0,0,255))
    for y in range(TH):
        for x in range(TW): im.alpha_composite(FLOOR,(x*16,y*16))
    return im
def put(img,spr,cx,cy):   # cx,cy = foot centre
    img.alpha_composite(spr,(int(cx-spr.width/2),int(cy-spr.height)))
def whiteflash(spr):
    s=spr.copy(); p=s.load()
    for y in range(s.height):
        for x in range(s.width):
            if p[x,y][3]: q=p[x,y]; p[x,y]=(min(255,q[0]+130),min(255,q[1]+130),min(255,q[2]+130),255)
    return s
# tier colours (strength 10..20)
TIER={10:(170,185,205),12:(150,210,255),14:(120,255,200),16:(255,215,90),18:(205,140,255),20:(255,90,70)}
def mix(a,b,t): return tuple(int(a[i]+(b[i]-a[i])*t) for i in range(3))
def px(img,x,y,c,a=255):
    x,y=int(round(x)),int(round(y))
    if 0<=x<img.width and 0<=y<img.height:
        img.alpha_composite(Image.new('RGBA',(1,1),c+(a,)),(x,y))
def arc(img,cx,cy,R,thick,a0,a1,sweep,fade,tint,gaps=False):
    """crescent: angles in degrees, sweep 0..1 drawn part, fade 0..1 (1 = gone); thick in px at middle"""
    ae=a0+(a1-a0)*sweep
    for y in range(img.height):
        for x in range(img.width):
            dx,dy=x+0.5-cx,y+0.5-cy; r=math.hypot(dx,dy)
            if r>R+0.5 or r<R-thick-1: continue
            ang=math.degrees(math.atan2(dy,dx))
            lo,hi=min(a0,ae),max(a0,ae)
            if not (lo<=ang<=hi): continue
            u=(ang-a0)/(a1-a0) if a1!=a0 else 0
            if u<fade: continue             # tail eaten away first
            w=thick*math.sin(math.pi*min(1,max(0,u)))**0.8+0.6
            d=R-r
            if d<0 or d>w: continue
            if gaps and int(ang/7)%3==0: continue
            k=d/max(w,0.01)
            c=(255,255,255) if k<0.35 else mix((255,255,255),tint,min(1,(k-0.35)/0.45))
            px(img,x,y,c)
def star(img,x,y,s,c=(255,255,255)):
    px(img,x,y,c)
    for i in range(1,s+1):
        a=255 if i<s else 150
        for dx,dy in((i,0),(-i,0),(0,i),(0,-i)): px(img,x+dx,y+dy,c,a)
def line(img,x0,y0,x1,y1,c,a=255):
    n=int(max(abs(x1-x0),abs(y1-y0)))+1
    for i in range(n):
        t=i/max(1,n-1); px(img,x0+(x1-x0)*t,y0+(y1-y0)*t,c,a)

HX,HY=2*16+8,2*16+13; TX,TY=3*16+8,2*16+13   # hero / target foot

def panel_slash(f, tier=10, crit=False):
    img=floor()
    hk=[0,13,14,15,0,0,0,0][f] if f<8 else 0
    put(img,hero(hk),HX,HY)
    hit=f in(2,3)
    put(img,whiteflash(ratf(0)) if hit else ratf(0),TX+1+(1 if f==3 else 0),TY)
    tint=TIER[tier]; cx,cy=HX+3,HY-8; R=12 if not crit else 15; th=2.2 if not crit else 3
    if f==1: arc(img,cx,cy,R,th,-80,70,0.45,0,tint)
    if f==2: arc(img,cx,cy,R,th,-80,70,1,0,tint)
    if f==3: arc(img,cx,cy,R,th,-80,70,1,0.45,tint,gaps=True)
    if crit:
        if f==2: arc(img,cx+1,cy,R-5,2,70,-60,1,0,tint)
        if f==3: arc(img,cx+1,cy,R-5,2,70,-60,1,0.5,tint)
        if f in(2,3): star(img,TX+2,TY-8,3 if f==2 else 2)
    if f==4 and crit: star(img,TX+3,TY-9,1)
    return img
def panel_thrust(f, tier=10):
    img=floor()
    hk=[0,13,14,15,0,0,0,0][f]
    put(img,hero(hk),HX+(1 if f in(2,3) else 0),HY)
    hit=f in(2,3)
    put(img,whiteflash(ratf(0)) if hit else ratf(0),TX+1+(1 if f==3 else 0),TY)
    tint=TIER[tier]; y=HY-7; x0=HX+5
    if f==1: line(img,x0,y,x0+6,y,(255,255,255)); line(img,x0,y-1,x0+4,y-1,tint,160)
    if f==2:
        line(img,x0,y,TX+8,y,(255,255,255)); line(img,x0+2,y-1,TX+4,y-1,tint); line(img,x0+2,y+1,TX+4,y+1,tint,160)
        star(img,TX+6,y,2)
    if f==3:
        for s in range(x0+6,TX+10,4): line(img,s,y,s+1,y,(255,255,255))
        line(img,TX,y-1,TX+8,y-1,tint,140); star(img,TX+8,y,1,tint)
    return img
random.seed(3)
DUST=[(random.uniform(-1.1,1.1),random.uniform(-2.6,-0.8),random.choice([(190,175,150),(150,135,112),(215,205,185),(120,108,92)])) for _ in range(18)]
def bash_fx(img,ix,iy,t):
    """impact at foot point ix,iy; t = frames since impact"""
    if t==0:
        star(img,ix,iy-3,4)
        for dx in range(-6,7): px(img,ix+dx,iy,(255,255,255),200)
    if 0<=t<=3:   # shock ring on the floor (ellipse)
        R=4+t*4
        for a in range(0,360,6):
            x=ix+R*math.cos(math.radians(a)); y=iy+R*0.38*math.sin(math.radians(a))
            px(img,x,y,(230,220,200),255-t*55)
    if t>=0:      # cracks stay a little
        if t<=5:
            al=255 if t<4 else 120
            for (ex,ey) in((-7,2),(6,3),(-3,-2),(8,-1)):
                line(img,ix,iy,ix+ex,iy+ey,(40,32,26),al)
    if 0<=t<=6:   # debris: chunks of floor thrown up, falling back
        for n,(vx,vy,c) in enumerate(DUST):
            x=ix+vx*t*3.4; y=iy-2+vy*t*2.8+0.55*t*t
            if y>iy+3: continue
            sz=2 if n%3==0 and t<5 else 1
            for a in range(sz):
                for b in range(sz): px(img,x+a,y+b,c)
    if 1<=t<=6:   # dust puffs drifting sideways
        al=int(170*(1-(t-1)/6))
        for side in(-1,1):
            for k in range(3):
                cx=ix+side*(5+t*2+k*2); cy=iy-1-k-t*0.3; r=1.5+t*0.5-k*0.3
                for yy in range(int(cy-r),int(cy+r)+1):
                    for xx in range(int(cx-r),int(cx+r)+1):
                        if (xx-cx)**2+(yy-cy)**2<=r*r: px(img,xx,yy,(170,160,145),al)
def shake(img,t):
    if t<0 or t>4: return img
    a=[3,-2,2,-1,1][t]; out=Image.new('RGBA',img.size,(0,0,0,255)); out.alpha_composite(img,(a,(-a)//2)); return out
def panel_bash_hero(f):
    img=floor()
    # hop up, then slam on the target
    hy=[0,-4,-8,-6,0,0,0,0,0,0][f]; hx=[0,1,3,5,6,6,4,2,0,0][f]
    hk=[0,13,13,14,15,15,0,0,0,0][f]
    rt=f-4
    put(img,whiteflash(ratf(0)) if rt in(0,1) else ratf(0),TX+1,TY+(1 if rt in(0,1) else 0))
    if f>=4: bash_fx(img,TX,TY+1,rt)
    put(img,hero(hk),HX+hx,HY+hy)
    return shake(img,rt)
def panel_bash_enemy(f):
    """the brute jumps IN PLACE and slams its own spot: the impact is under the brute, the shockwave reaches the hero"""
    img=floor()
    by=[0,-3,-8,-11,-6,0,0,0,0,0][f]
    rt=f-5
    BX=HX+2
    if f>=5: bash_fx(img,BX,HY+1,rt)
    hurt=rt in(1,2)
    put(img,whiteflash(hero(0,True)) if hurt else hero(0,True),TX+(1 if hurt else 0),TY)
    put(img,brutef(2 if 1<=f<=5 else 0),BX,HY+by)
    return shake(img,rt)

N=10; Z=4
def label(img,txt):
    big=img.resize((img.width*Z,img.height*Z),Image.NEAREST).convert('RGB')
    out=Image.new('RGB',(big.width,big.height+24),(24,24,28)); out.paste(big,(0,24))
    ImageDraw.Draw(out).text((8,4),txt,fill=(240,230,170),font=FONT); return out
def grid(panels):
    w,h=panels[0].size; cols=3
    rows=(len(panels)+cols-1)//cols
    out=Image.new('RGB',(cols*w+(cols-1)*6,rows*h+(rows-1)*6),(10,10,12))
    for i,p in enumerate(panels): out.paste(p,((i%cols)*(w+6),(i//cols)*(h+6)))
    return out
frames=[]
for f in range(N):
    ps=[label(panel_slash(f if f<8 else 0),"Cortante (espada)"),
        label(panel_slash(f if f<8 else 0,crit=True),"Cortante crítico"),
        label(panel_thrust(f if f<8 else 0),"Perfurante (lança)"),
        label(panel_bash_hero(f),"Contundente (clava)"),
        label(panel_bash_enemy(f),"Inimigo pula e esmaga"),
        label(panel_slash(f if f<8 else 0,tier=16),"Cor por força: 16")]
    frames.append(grid(ps))
d=[90]*N; d[-1]=400
frames[0].save('/home/user/seshpd/docs/previews/golpes_previa.gif',save_all=True,append_images=frames[1:],duration=d,loop=0)
# tier strip
strip=[]
for t in (10,12,14,16,18,20): strip.append(label(panel_slash(2,tier=t),f"Força {t}"))
grid(strip).save('/home/user/seshpd/docs/previews/golpes_cores.png')
# frame sheet for checking
sheet=Image.new('RGB',(frames[0].width,frames[0].height*0+1))
