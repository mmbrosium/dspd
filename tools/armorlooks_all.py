#!/usr/bin/env python3
"""seshpd 958: per-armour looks for the other heroes (mage, rogue, huntress, duelist, cleric).
Same 13 looks as tools/armorlooks.py (the Warrior's), but the colour groups of each hero's base rows are found
automatically: the colours of row N that differ from row 0 (bare clothes) are split into the main cloth and the trim
by their hue (2-means on chroma), the bigger group being the main one.
Run from the repo root:  python3 tools/armorlooks_all.py [preview_dir]"""
import sys, math, colorsys
from PIL import Image
sys.path.insert(0, 'tools')
import armorlooks as al

A = 'core/src/main/assets/sprites/'
FW, FH = al.FW, al.FH


def tohex(c): return '#%02x%02x%02x' % c


def chroma(c):
	r, g, b = [v / 255 for v in c]
	h, l, s = colorsys.rgb_to_hls(r, g, b)
	return (math.cos(h * 2 * math.pi) * s, math.sin(h * 2 * math.pi) * s)


def groups_for(im, base):
	px = im.load()
	count = {}
	for x in range(im.width):
		for y in range(FH):
			p = px[x, base * FH + y]
			if p[3] == 0: continue
			if px[x, y] == p: continue
			count[p[:3]] = count.get(p[:3], 0) + 1
	cols = [c for c in count if count[c] >= 2]
	if len(cols) < 2:
		return {'main': [tohex(c) for c in cols], 'trim': [tohex(c) for c in cols]}
	pts = {c: chroma(c) for c in cols}
	# init: the most common colour and the one farthest from it
	a = max(cols, key=lambda c: count[c])
	b = max(cols, key=lambda c: (pts[c][0] - pts[a][0]) ** 2 + (pts[c][1] - pts[a][1]) ** 2)
	ca, cb = pts[a], pts[b]
	for _ in range(10):
		ga = [c for c in cols if (pts[c][0]-ca[0])**2 + (pts[c][1]-ca[1])**2 <= (pts[c][0]-cb[0])**2 + (pts[c][1]-cb[1])**2]
		gb = [c for c in cols if c not in ga]
		if not gb: break
		def mean(g): 
			w = sum(count[c] for c in g)
			return (sum(pts[c][0]*count[c] for c in g)/w, sum(pts[c][1]*count[c] for c in g)/w)
		ca, cb = mean(ga), mean(gb)
	if not gb or sum(count[c] for c in gb) < 0.08 * sum(count.values()):
		return {'main': [tohex(c) for c in cols], 'trim': [tohex(c) for c in cols]}
	if sum(count[c] for c in gb) > sum(count[c] for c in ga): ga, gb = gb, ga
	return {'main': [tohex(c) for c in ga], 'trim': [tohex(c) for c in gb]}


HAND = {k: {g: list(v) for g, v in d.items()} for k, d in al.GROUPS.items()}  # the Warrior's groups


def merged(im, base):
	"""the Warrior's hand-made groups (the armour art is shared), plus this hero's extra colours, each one
	joining the group of the nearest known colour"""
	g = {k: list(v) for k, v in HAND[base].items()}
	known = {al.hx(c): k for k, v in g.items() for c in v}
	auto = groups_for(im, base)
	for c in set(auto['main']) | set(auto['trim']):
		rgb = al.hx(c)
		if rgb in known: continue
		near = min(known, key=lambda k: sum((a - b) ** 2 for a, b in zip(k, rgb)))
		g[known[near]].append(c)
	return g


def build(cls, preview_dir=None):
	path = A + cls + '.png'
	im = Image.open(path).convert('RGBA')
	al.GROUPS = {b: merged(im, b) for b in range(1, 6)}
	out = Image.new('RGBA', (im.width, 320), (0, 0, 0, 0))
	out.alpha_composite(im.crop((0, 0, im.width, 8 * FH)), (0, 0))
	px = im.load()
	for i, l in enumerate(al.LOOKS):
		row = al.make_row(im, l)
		rp = row.load()
		b = l['base']
		# only clothing changes: a pixel equal to the bare row 0 (head, hair, skin) keeps its colour
		for x in range(im.width):
			for y in range(FH):
				p = px[x, b * FH + y]
				if p[3] and px[x, y] == p:
					rp[x, y] = p
		out.alpha_composite(row, (0, (8 + i) * FH))
	out.save(path)
	if preview_dir:
		cols = 5 + len(al.LOOKS)
		pv = Image.new('RGBA', (cols * 14, 3 * 16), (60, 60, 60, 255))
		rows = [out.crop((0, r * FH, out.width, (r + 1) * FH)) for r in list(range(1, 6)) + list(range(8, 8 + len(al.LOOKS)))]
		for i, r in enumerate(rows):
			for k, f in enumerate((0, 3, 14)):
				pv.alpha_composite(r.crop((f * FW, 0, f * FW + FW, FH)), (i * 14 + 1, k * 16))
		pv.resize((pv.width * 5, pv.height * 5), Image.NEAREST).save(f'{preview_dir}/looks_{cls}.png')


if __name__ == '__main__':
	pd = sys.argv[1] if len(sys.argv) > 1 else None
	for c in ['mage', 'rogue', 'huntress', 'duelist', 'cleric']:
		build(c, pd)
		print(c, 'ok')
