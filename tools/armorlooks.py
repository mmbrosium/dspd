# seshpd: per-armour hero looks. Rows 8..20 of a hero sheet = the 13 seshpd armours, in ItemSpriteSheet order:
# padded, yellow robes, mantle, brown tunic, light cloak, leatherette, hide, leather mail,
# breastplate, leather scale, leather plate, brigandine, dragon scale.
# Each look = a base armour row of the same hero (for the silhouette), recoloured by luminance into new ramps,
# plus a small pattern on the torso (quilting, scales, rivets...).
import sys
from PIL import Image

FW, FH = 12, 15
UPRIGHT = [f for f in range(21) if f not in (8, 9, 10, 11, 12)]

def hx(c): return (int(c[1:3], 16), int(c[3:5], 16), int(c[5:7], 16))
def lum(c): return 0.3*c[0] + 0.59*c[1] + 0.11*c[2]
def ramp(*cs): return [hx(c) for c in cs]

# colour groups of the warrior's base rows (found by diffing against row 0)
GROUPS = {
	1: {'main': ['#c9c1b9','#6b635b','#9e9286','#fbf2e7','#a59f98','#f7e6d1'],
	    'trim': ['#0054a6','#7da3c6','#afc2d3','#00134d','#00468c','#3d689a','#001c6c']},
	2: {'main': ['#341c0c','#8c6845','#a67c52','#4d2a13','#735538','#6c3c1a'], 'trim': ['#ffc61c']},
	3: {'main': ['#9da8b1','#818e98','#b0b0b0','#c4c4c4','#28323b','#838e97','#616f7b','#65717b','#434f59','#414f5b','#797979','#979797'],
	    'trim': ['#360a59','#552674']},
	4: {'main': ['#beba7e','#a6a26d','#dad591','#cec885','#807d54','#bab252','#6c672f'],
	    'trim': ['#cc1414','#a30202','#6c0101','#ff0202','#ff1919','#a61111'], 'dark': ['#341c0c']},
	5: {'main': ['#1f2f2f','#95a7a2','#d2e0d6','#576d67','#596d6d','#778a88','#adc5b4','#384b49'],
	    'trim': ['#584478','#c1acd3','#9274af','#b483ce','#d6b7e5','#9684af']},
}

BLACK  = ramp('#0c0b10', '#1d1c24', '#2e2d38', '#45434f', '#5d5a66')
STEEL  = ramp('#2a2f36', '#4d555e', '#7d8790', '#b4bcc4', '#e8eef2')
BROWN  = ramp('#2a1608', '#4a2a12', '#6e4422', '#946238', '#b88452')
GOLD   = ramp('#5a3a06', '#9a6a10', '#d29a1c', '#f5c842', '#fff09a')

LOOKS = [
	# padded: beige quilted gambeson, mustard shoulders/belt
	dict(base=1, main=ramp('#4e3e2a', '#7a6646', '#a89270', '#cdb994', '#e8d9b4'),
	     trim=ramp('#4a3204', '#8a6410', '#c8961e', '#f0c84a'), pattern='quilt', shoulders=(232, 186, 58)),
	# yellow robes
	dict(base=1, main=ramp('#5a3e04', '#9a7210', '#d2a820', '#f2d040', '#fff08a'),
	     trim=ramp('#3a2410', '#5e3c1c', '#80562c', '#a87444'), pattern=None),
	# mantle: purple
	dict(base=1, main=ramp('#1e1230', '#3a2858', '#5a4280', '#7c62a4', '#a08ac4'),
	     trim=ramp('#141418', '#26262e', '#3c3c46', '#56565e'), pattern=None),
	# brown tunic: brown with cream collar and orange stripe
	dict(base=1, main=ramp('#2e1a0c', '#50321a', '#74502e', '#967046', '#b48c5e'),
	     trim=ramp('#a8460c', '#e07020', '#f4e8d0', '#fffaf0'), pattern=None),
	# light cloak: dark clothes, green cloak trim
	dict(base=1, main=ramp('#18181e', '#26262e', '#363640', '#4a4a56', '#5e5e6a'),
	     trim=ramp('#0e2410', '#1e4a24', '#3a7d3a', '#5aa852'), pattern='cloak'),
	# leatherette: black
	dict(base=2, main=BLACK, trim=ramp('#c8a030', '#ffd24a'), pattern=None),
	# hide: tan with black spots
	dict(base=2, main=ramp('#3a2a0c', '#7a5c1c', '#b08a32', '#d6b04e', '#ecd078'),
	     trim=ramp('#c8a030', '#ffd24a'), pattern='spots'),
	# leather mail: steel rings over brown leather
	dict(base=3, main=ramp('#262a30', '#454b52', '#6c737a', '#959ca2', '#c0c6ca'),
	     trim=BROWN[1:4], pattern='leatherbelt'),
	# breastplate: bright steel, brown legs
	dict(base=5, main=ramp('#1c2228', '#4e5862', '#808a94', '#aab4bc', '#ccd4da'),
	     trim=BROWN[1:], pattern='shine'),
	# leather scale: brown scales
	dict(base=4, main=BROWN, trim=ramp('#2a1608', '#3e2210', '#583418', '#704422', '#8a5630', '#a06a3c'),
	     dark=ramp('#1a0e04'), pattern='scales'),
	# leather plate: brown leather plates with bronze rivets
	dict(base=5, main=ramp('#24140a', '#583418', '#7e5028', '#a2703e', '#c49058'),
	     trim=ramp('#7a4a10', '#b8781c', '#e8a83a', '#ffd070'), pattern='bands'),
	# brigandine: black leather with steel rivets
	dict(base=5, main=BLACK, trim=STEEL[1:], pattern='rivets'),
	# dragon scale: crimson scales, gold
	dict(base=4, main=GOLD, trim=ramp('#3c0404', '#6e0a0a', '#a01414', '#d02020', '#f04030', '#ff7050'),
	     dark=ramp('#2a0606'), pattern='dragon', shoulders=(245, 200, 66)),
]

def build_map(colors, target):
	cs = sorted({hx(c) for c in colors}, key=lum)
	out = {}
	for i, c in enumerate(cs):
		j = round(i * (len(target) - 1) / max(1, len(cs) - 1))
		out[c] = target[j]
	return out

def shade(c, d):
	return tuple(max(0, min(255, int(v + d))) for v in c)

def make_row(im, look):
	px = im.load()
	base = look['base']
	g = GROUPS[base]
	cmap = {}
	cmap.update(build_map(g['main'], look['main']))
	cmap.update(build_map(g['trim'], look['trim']))
	if 'dark' in g and 'dark' in look:
		cmap.update(build_map(g['dark'], look['dark']))
	maingroup = {hx(c) for c in g['main']}
	row = Image.new('RGBA', (im.width, FH), (0, 0, 0, 0))
	rp = row.load()
	for x in range(im.width):
		for y in range(FH):
			p = px[x, base*FH + y]
			if p[3] == 0: continue
			c = p[:3]
			rp[x, y] = (cmap.get(c, c)) + (p[3],)
	# torso patterns on upright frames
	pat = look['pattern']
	if pat:
		for f in UPRIGHT:
			if f * FW >= im.width: continue
			for fx in range(FW):
				x = f*FW + fx
				for y in range(FH):
					p = px[x, base*FH + y]
					if p[3] == 0 or p[:3] not in maingroup: continue
					if px[x, y] == p: continue  # not clothing
					c = rp[x, y][:3]
					L = lum(c)
					if pat == 'quilt' and 7 <= y <= 11 and (fx + y) % 3 == 0 and L > 60:
						rp[x, y] = shade(c, -38) + (255,)
					elif pat == 'spots' and 6 <= y <= 12 and (fx*7 + y*5 + f) % 9 == 0:
						rp[x, y] = (24, 18, 10, 255)
					elif pat == 'scales' and 7 <= y <= 11:
						if (y % 2 == 0 and fx % 2 == 0) or (y % 2 == 1 and fx % 2 == 1):
							rp[x, y] = shade(c, -30) + (255,)
					elif pat == 'dragon' and 7 <= y <= 11:
						if (y % 2 == 0 and fx % 2 == 0) or (y % 2 == 1 and fx % 2 == 1):
							rp[x, y] = (150, 18, 18, 255)
						else:
							rp[x, y] = (215, 40, 30, 255) if L < 200 else c + (255,)
					elif pat == 'bands' and y in (8, 10) and L > 40:
						rp[x, y] = shade(c, -45) + (255,)
					elif pat == 'rivets' and 7 <= y <= 11 and (fx + 2*y) % 4 == 0 and L > 10:
						rp[x, y] = (176, 186, 196, 255)
					elif pat == 'shine' and y == 8 and L > 120:
						rp[x, y] = (255, 255, 255, 255)
					elif pat == 'leatherbelt' and y == 10:
						rp[x, y] = (110, 68, 34, 255)
					elif pat == 'cloak' and 7 <= y <= 12 and L > 30 and (fx <= 3 or fx >= 9):
						rp[x, y] = (58, 125, 58, 255) if y < 10 else (30, 74, 36, 255)
	sh = look.get('shoulders')
	if sh:
		for f in UPRIGHT:
			for fx in range(FW):
				x = f*FW + fx
				for y in range(FH):
					p = px[x, base*FH + y]
					if p[3] == 0 or px[x, y] == p: continue
					if p[:3] in maingroup or p[:3] in {hx(c) for c in g['trim']}:
						if y <= 9: rp[x, y] = sh + (255,)
						break
	return row

def main(src, dst, preview):
	im = Image.open(src).convert('RGBA')
	rows = 21
	out = Image.new('RGBA', (im.width, 320), (0, 0, 0, 0))
	out.alpha_composite(im.crop((0, 0, im.width, min(im.height, 8*FH))), (0, 0))
	looks = [make_row(im, l) for l in LOOKS]
	for i, r in enumerate(looks):
		out.alpha_composite(r, (0, (8+i)*FH))
	out.save(dst)
	# preview: base rows 1-5 + 13 looks, frames 0, 2 (run), 13 (attack)
	cols = 5 + len(looks)
	pv = Image.new('RGBA', (cols*14, 3*16), (60, 60, 60, 255))
	srcrows = [out.crop((0, r*FH, out.width, (r+1)*FH)) for r in list(range(1, 6)) + list(range(8, 8+len(looks)))]
	for i, r in enumerate(srcrows):
		for k, f in enumerate((0, 3, 14)):
			pv.alpha_composite(r.crop((f*FW, 0, f*FW+FW, FH)), (i*14+1, k*16))
	pv.resize((pv.width*5, pv.height*5), Image.NEAREST).save(preview)

if __name__ == '__main__':
	main(*sys.argv[1:4])
