# seshpd icon kit: draw 16x16 items by "material" shapes, then shade (light from top-right) and outline in black,
# like Shattered Pixel Dungeon's own item sprites.
from PIL import Image, ImageDraw

def ramp(*hexes):
    return [tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) for h in hexes]

# material ramps: [dark, mid, light, highlight]
M = {
 'wood':   ramp('#5a3618', '#8a5a2c', '#b07a40', '#d8a868'),
 'leather':ramp('#4a2a14', '#6e4422', '#946238', '#b88452'),
 'dleather':ramp('#2a1a10', '#463020', '#604430', '#7c5a40'),
 'iron':   ramp('#4a5058', '#7a828c', '#aab2bc', '#e4ecf2'),
 'steel':  ramp('#5a6470', '#8c98a4', '#c4ccd6', '#ffffff'),
 'gold':   ramp('#8a5a10', '#c8901c', '#f0c040', '#fff0a0'),
 'brass':  ramp('#6a4a14', '#9a7428', '#c49a44', '#e8c878'),
 'cloth':  ramp('#a8a090', '#cec8b8', '#ece6d8', '#ffffff'),
 'beige':  ramp('#8a7450', '#b09a70', '#d0bc92', '#ece0bc'),
 'grey':   ramp('#5a5a5e', '#808086', '#a4a4aa', '#c8c8ce'),
 'red':    ramp('#6a1010', '#a81c1c', '#d8382c', '#ff7a60'),
 'ruby':   ramp('#5a0814', '#a01428', '#e0303c', '#ffb0b0'),
 'pink':   ramp('#a05050', '#d07a72', '#f0a89c', '#ffd8d0'),
 'blue':   ramp('#142a7a', '#2a54c0', '#4a8af0', '#bce0ff'),
 'cyan':   ramp('#1a5a80', '#3a8ab8', '#6ac0e8', '#d0f4ff'),
 'purple': ramp('#3a1450', '#5e2a80', '#8a4ab8', '#c8a0f0'),
 'violet': ramp('#4a2470', '#7444a8', '#a070d8', '#dcc0ff'),
 'green':  ramp('#1e4a1a', '#2e7a28', '#4caa3c', '#a4e08a'),
 'leaf':   ramp('#2a5016', '#4a8024', '#74b038', '#b8e078'),
 'orange': ramp('#7a3a08', '#c0640c', '#ec9420', '#ffd070'),
 'amber':  ramp('#7a4a0a', '#b8780e', '#e8a828', '#fff0a0'),
 'glass':  ramp('#5a7a88', '#8ab0c0', '#bcdce8', '#ffffff'),
 'water':  ramp('#2a5a8a', '#4a88c0', '#7ab8e0', '#d8f0ff'),
 'paper':  ramp('#a89c80', '#cfc4a4', '#ece4c8', '#ffffff'),
 'black':  ramp('#101014', '#24242c', '#3a3a46', '#5a5a6a'),
 'feather':ramp('#121216', '#26262e', '#3c3c48', '#62627a'),
 'wax':    ramp('#b8a888', '#e0d4b8', '#f6eedc', '#ffffff'),
 'flame':  ramp('#c84a08', '#f08c18', '#ffd040', '#fffbe0'),
 'meat':   ramp('#6a1a14', '#a8302a', '#d85a4c', '#f0a090'),
 'fat':    ramp('#c0a088', '#e8d0b8', '#fff0e0', '#ffffff'),
 'bone':   ramp('#9a8a6a', '#c4b48e', '#e4d8b4', '#ffffff'),
 'rune':   ramp('#3a1a5a', '#6a2e9a', '#9a50d0', '#e0b8ff'),
 'runeb':  ramp('#123c7a', '#2060c0', '#40a0ff', '#c0e8ff'),
 'runer':  ramp('#6a0c0c', '#b01818', '#e83030', '#ffa0a0'),
 'cork':   ramp('#6a4420', '#946232', '#ba844a', '#dcae74'),
}

class Icon:
    def __init__(self):
        self.mat = Image.new('L', (16, 16), 0)   # 0 = empty, else material index + 1
        self.names = []
        self.d = ImageDraw.Draw(self.mat)
        self.flat = {}   # (x,y) -> fixed colour (details drawn after shading)

    def _m(self, name):
        if name not in self.names: self.names.append(name)
        return self.names.index(name) + 1

    def rect(self, x0, y0, x1, y1, m): self.d.rectangle((x0, y0, x1, y1), fill=self._m(m))
    def ellipse(self, x0, y0, x1, y1, m): self.d.ellipse((x0, y0, x1, y1), fill=self._m(m))
    def poly(self, pts, m): self.d.polygon(pts, fill=self._m(m))
    def line(self, pts, m, w=1): self.d.line(pts, fill=self._m(m), width=w)
    def px(self, x, y, m): self.mat.putpixel((x, y), self._m(m))
    def clear(self, x0, y0, x1, y1): self.d.rectangle((x0, y0, x1, y1), fill=0)
    def clearpx(self, x, y): self.mat.putpixel((x, y), 0)
    def dot(self, x, y, color):   # detail pixel drawn on top after shading, e.g. rune marks
        self.flat[(x, y)] = color

    def render(self, outline=(0, 0, 0)):
        W = 16
        mp = self.mat.load()
        out = Image.new('RGBA', (W, W), (0, 0, 0, 0))
        o = out.load()
        for y in range(W):
            for x in range(W):
                v = mp[x, y]
                if not v: continue
                r = M[self.names[v - 1]]
                def same(dx, dy):
                    xx, yy = x + dx, y + dy
                    return 0 <= xx < W and 0 <= yy < W and mp[xx, yy] == v
                up, right, down, left = same(0, -1), same(1, 0), same(0, 1), same(-1, 0)
                if not up and not right: c = r[3]
                elif not up or not right: c = r[2]
                elif not down or not left: c = r[0]
                else: c = r[1]
                o[x, y] = c + (255,)
        for (x, y), c in self.flat.items():
            if mp[x, y]: o[x, y] = c + (255,)
        # black outline, 4-neighbour
        res = out.copy(); rp = res.load()
        for y in range(W):
            for x in range(W):
                if o[x, y][3]: continue
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < W and 0 <= yy < W and o[xx, yy][3]:
                        rp[x, y] = outline + (255,)
                        break
        return res
