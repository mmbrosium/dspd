/*
 * seshpd - Pavor e Inanição: light and dark (visual only).
 * Far from a light source the map is dark and misty; near our hero, torches, candles, fire and the way out it is clear.
 * Enemies are NOT darkened (they are drawn above the floor shade). The harder version belongs to the "Na Escuridão" challenge.
 * Gameplay: hidden traps/doors are noticed more easily in the light, and searching scenery in the light finds more.
 *
 * Two shade images share the light map: one over the floor (under characters) and one over the walls only.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class Lighting {

	/** how dark the darkest spot gets (0..1) */
	public static final float MAX_DARK = 0.6f;   //959: was 0.76, too dark on phones

	// ---------------------------------------------------------------- the light map (shared by logic and view)

	private static float[] light;
	/** 950: light without our hero's own glow (what reaches the hero from the room) */
	private static float[] ambient;
	/** 963c: warmth (0-1): how much fire light reaches a cell (fires tint the place yellow-orange) */
	private static float[] warm;
	/** 964: the veil's colour per cell (weighted sum of the colours of the lights that reach it) */
	private static float[] tintR, tintG, tintB, tintW;
	/** 964: light colours: 1 fire (amber), 2 pale yellow (prison), 3 teal (fungi), 4 ice blue (crystals), 5 violet (city), 6 red-orange (halls) */
	static final int[][] TINT = {{0, 0, 0}, {255, 150, 50}, {255, 226, 140}, {70, 232, 200}, {130, 196, 255}, {196, 110, 255}, {255, 84, 40}, {120, 236, 140}, {255, 50, 60}, {240, 220, 90}};   //970: 8 rune red, 9 sulphur
	private static Level lightLevel;
	private static float lightTime = -1;
	private static int lightHeroPos = -1;
	private static float flicker = 0;

	public static boolean active() {
		return Pavor.active() && Dungeon.level != null && Dungeon.hero != null;
	}

	/** light at a cell, 0 (dark) .. 1 (fully lit). Always 1 when Pavor is off. */
	public static float at(int cell) {
		if (!active()) return 1f;
		ensure(false);
		return cell >= 0 && cell < light.length ? light[cell] : 0f;
	}

	/** 951: forget the light map (the lamp was lit or put out) */
	public static void dirty() { lightTime = -1; }

	/** 951: lamp out - dark cells further than 2 steps can't be seen (Level.updateFieldOfView, our hero only) */
	public static void limitSight(boolean[] fov) {
		if (!active() || Lamp.heroLit()) return;
		ensure(true);
		int hp = Dungeon.hero.pos;
		for (int c = 0; c < fov.length && c < ambient.length; c++) {
			if (fov[c] && ambient[c] < Shadows.DARK && Dungeon.level.distance(c, hp) > 2) fov[c] = false;   //966: 5x5 without the lamp
		}
	}

	/** 950: light at a cell not counting our hero's own glow. Always 1 when Pavor is off. */
	public static float ambientAt(int cell) {
		if (!active()) return 1f;
		ensure(false);
		return cell >= 0 && cell < ambient.length ? ambient[cell] : 0f;
	}

	/** hidden traps and doors: chance multiplier, 0.5x in the dark .. 1.5x in full light */
	public static float searchMult(int cell) {
		return active() ? 0.5f + at(cell) : 1f;
	}

	/** searching scenery: luck multiplier, 0.75x in the dark .. 1.25x in full light */
	public static float lootMult(int cell) {
		return active() ? 0.75f + 0.5f * at(cell) : 1f;
	}

	private static void ensure(boolean force) {
		Level lv = Dungeon.level;
		float now = Actor.now();
		int hp = Dungeon.hero.pos;
		if (!force && light != null && lv == lightLevel && light.length == lv.length() && now == lightTime && hp == lightHeroPos) return;
		lightLevel = lv;
		lightTime = now;
		lightHeroPos = hp;
		compute(lv);
	}

	/** 950 self test: milliseconds for one light map plus one shade pass over the whole floor */
	public static double bench(int n) {
		if (!active()) return -1;
		long t0 = System.nanoTime();
		int sink = 0, w = Dungeon.level.width();
		for (int i = 0; i < n; i++) {
			compute(Dungeon.level);
			for (int c = 0; c < light.length; c++) sink += shadeColor(light[c], c % w, c / w);
		}
		if (sink == 42) GLog0();
		return (System.nanoTime() - t0) / 1e6 / n;
	}
	private static void GLog0() {}

	private static void source(ArrayList<float[]> list, int cell, float radius, float strength) {
		list.add(new float[]{cell, radius, strength, 0, 0});
	}
	/** a light that is full strength up to "inner" tiles and fades from there to "radius" */
	private static void source(ArrayList<float[]> list, int cell, float radius, float strength, float inner) {
		list.add(new float[]{cell, radius, strength, inner, 0});
	}

	/** 963c: a fire: same light, plus warmth */
	private static void fire(ArrayList<float[]> list, int cell, float radius, float strength) {
		list.add(new float[]{cell, radius, strength, 0, 1});
	}

	/** 964: a coloured light (tint: see TINT) */
	private static void tinted(ArrayList<float[]> list, int cell, float radius, float strength, int tint) {
		list.add(new float[]{cell, radius, strength, 0, tint});
	}

	private static void compute(Level lv) {
		int w = lv.width(), len = lv.length();
		if (light == null || light.length != len) light = new float[len];
		if (ambient == null || ambient.length != len) ambient = new float[len];
		java.util.Arrays.fill(light, 0f);
		if (warm == null || warm.length != len) warm = new float[len];
		java.util.Arrays.fill(warm, 0f);
		if (tintW == null || tintW.length != len) { tintR = new float[len]; tintG = new float[len]; tintB = new float[len]; tintW = new float[len]; }
		java.util.Arrays.fill(tintR, 0f); java.util.Arrays.fill(tintG, 0f); java.util.Arrays.fill(tintB, 0f); java.util.Arrays.fill(tintW, 0f);

		blockTime = -1;   //971: walls/doors read again for every new light map
		ArrayList<float[]> src = new ArrayList<>();
		//951: our hero's lamp - lit 3.4, out only a faint glow around them
		boolean lit = Dungeon.hero.buff(Light.class) != null || Lamp.heroLit();
		if (lit) source(src, Dungeon.hero.pos, 8.5f + flicker * 0.15f, 1f, 5.5f);   //963: lit lamp = normal sight (fully lit around you)
		else     source(src, Dungeon.hero.pos, 2.9f, 0.9f, 1.3f);                    //966: out = the 5x5 around you, round (corners dimmer)

		boolean prison = lv instanceof PrisonLevel;
		Scenery sc = Scenery.get();
		Blob fire = lv.blobs.get(Fire.class);
		for (int c = 0; c < len; c++) {
			int t = lv.map[c];
			if (prison && t == Terrain.WALL_DECO)                fire(src, c, 4.5f + flicker * 0.3f, 1f);   // wall torches
			else if (t == Terrain.EMBERS)                         fire(src, c, 1.6f, 0.45f);
			else if (t == Terrain.ENTRANCE || t == Terrain.ENTRANCE_SP) source(src, c, 3f, 0.7f);    // light from above
			else if (t == Terrain.ALCHEMY)                        source(src, c, 2.2f, 0.6f);
			if (sc != null) {
				int st = Scenery.typeAt(c);
				if (st == SceneryDefs.CANDLES_)          tinted(src, c, 3.4f + flicker * 0.25f, 0.95f, prison ? 2 : 1);
				else if (st == SceneryDefs.LAMP_ && SafeRoom.safe(c)) tinted(src, c, 4.4f + flicker * 0.2f, 1f, 7);   //969: the safe room glows green
				else if (st == SceneryDefs.LAMP_)        source(src, c, 3.8f + flicker * 0.25f, 0.95f);   // floor lantern
				else if (st == SceneryDefs.SAFE_SIGN_)   tinted(src, c, 1.6f, 0.5f, 7);   //969: the sign glows a little
				else if (st == SceneryDefs.LAMP_POST_)   source(src, c >= w ? c - w : c, 5.0f + flicker * 0.3f, 1f);   // lamp post; 969: the light is in its head, one tile up
				else if (st == SceneryDefs.TORCH_)       fire(src, c, 4.2f + flicker * 0.35f, 1f);     //960: wall torch
				else if (st == SceneryDefs.CAMPFIRE_)    fire(src, c, 4.6f + flicker * 0.4f, 1f);
				else if (st == SceneryDefs.FIRE_BARREL_) fire(src, c, 5.2f + flicker * 0.4f, 1f);
				//964: lights by area
				else if (st == SceneryDefs.CANDEEIRO_)   tinted(src, c >= w ? c - w : c, 5.0f + flicker * 0.3f, 1f, 2);   //969: head, one tile up
				else if (st == SceneryDefs.WALL_FUNGI_)  tinted(src, c, 3.6f + Math.abs(flicker) * 0.3f, 0.9f, 3);
				else if (st == SceneryDefs.WALL_CRYSTAL_) tinted(src, c, 4.0f + flicker * 0.2f, 0.95f, 4);
				else if (st == SceneryDefs.GEYSER_)      tinted(src, c, 4.4f + flicker * 0.4f, 1f, 5);
				else if (st == SceneryDefs.LAVA_ROCK_)   tinted(src, c, 3.8f + flicker * 0.3f, 0.95f, 6);
				else if (st == SceneryDefs.FIRE_CRYSTAL_) tinted(src, c, 4.2f + flicker * 0.3f, 1f, 6);
				//970: points of interest
				else if (st == SceneryDefs.CARBIDE_)     tinted(src, c, 4.6f + flicker * 0.15f, 1f, 2);
				else if (st == SceneryDefs.BRAZIER_)     fire(src, c, 4.6f + flicker * 0.4f, 1f);
				else if (st == SceneryDefs.RUNE_PILLAR_) tinted(src, c, 3.8f + Math.abs(flicker) * 0.4f, 0.9f, 8);
				else if (st == SceneryDefs.SULFUR_)      tinted(src, c, 2.8f + flicker * 0.3f, 0.75f, 9);
				else if (st == SceneryDefs.BONE_ALTAR_)  fire(src, c, 2.8f + flicker * 0.3f, 0.8f);
				else if (st == SceneryDefs.SCORCH_)      fire(src, c, 1.4f, 0.35f);
			}
			if (fire != null && fire.volume > 0 && fire.cur[c] > 0) fire(src, c, 3.5f, 1f);
		}

		//the hero's glow (first source) is added last, so the light without it can be kept apart
		src.add(src.remove(0));
		for (int i = 0; i < src.size(); i++) {
			float[] s = src.get(i);
			if (i == src.size() - 1) System.arraycopy(light, 0, ambient, 0, len);
			int sc0 = (int) s[0];
			float r = s[1], str = s[2], inner = s[3];
			int sx = sc0 % w, sy = sc0 / w, ir = (int) Math.ceil(r);
			reach(lv, sc0, ir);   //971: light stops at walls (a torch next door no longer lights this room)
			for (int y = Math.max(0, sy - ir); y <= Math.min(lv.height() - 1, sy + ir); y++) {
				for (int x = Math.max(0, sx - ir); x <= Math.min(w - 1, sx + ir); x++) {
					float d = (float) Math.sqrt((x - sx) * (x - sx) + (y - sy) * (y - sy));
					if (d >= r) continue;
					if (!lit(x - sx, y - sy, ir)) continue;
					float f = d <= inner ? 1f : 1f - (d - inner) / (r - inner);
					f = str * f * f * (3 - 2 * f);           // smooth falloff
					int c = x + y * w;
					light[c] = Math.min(1f, light[c] + f * (1f - light[c]));   // overlapping lights add softly
					if (s[4] > 0) {
						warm[c] = Math.min(1f, warm[c] + f * (1f - warm[c]));
						int[] col = TINT[(int) s[4]];
						tintR[c] += f * col[0]; tintG[c] += f * col[1]; tintB[c] += f * col[2]; tintW[c] += f;
					}
				}
			}
		}
	}

	// ---------------------------------------------------------------- 971: walls stop the light

	private static boolean[] reachBox = new boolean[0];
	private static int reachSide = 0;

	/** which cells around a source its light reaches: open cells in a clear line from it, and the walls next to them */
	private static void reach(Level lv, int src, int ir) {
		int w = lv.width(), h = lv.height(), side = 2 * ir + 1;
		if (reachBox.length < side * side) reachBox = new boolean[side * side];
		reachSide = side;
		boolean[] los = blockers(lv);
		int sx = src % w, sy = src / w;
		//a light on a wall (torch, crystal, a lamp post's head) shines from the floor in front of it
		int ox = sx, oy = sy;
		if (los[src] && sy + 1 < h && !los[src + w]) oy = sy + 1;
		boolean[] open = new boolean[side * side];
		for (int dy = -ir; dy <= ir; dy++) {
			for (int dx = -ir; dx <= ir; dx++) {
				int x = sx + dx, y = sy + dy, i = (dx + ir) + (dy + ir) * side;
				open[i] = false;
				if (x < 0 || y < 0 || x >= w || y >= h) continue;
				int c = x + y * w;
				open[i] = !los[c] && clear(los, w, ox, oy, x, y);
			}
		}
		for (int dy = -ir; dy <= ir; dy++) {
			for (int dx = -ir; dx <= ir; dx++) {
				int i = (dx + ir) + (dy + ir) * side;
				boolean r = open[i] || (Math.abs(dx) <= 1 && Math.abs(dy) <= 1);
				if (!r) {
					int x = sx + dx, y = sy + dy;
					if (x >= 0 && y >= 0 && x < w && y < h && los[x + y * w]) {
						for (int ny = -1; ny <= 1 && !r; ny++) for (int nx = -1; nx <= 1 && !r; nx++) {
							int ax = dx + nx, ay = dy + ny;
							if (ax < -ir || ay < -ir || ax > ir || ay > ir) continue;
							if (open[(ax + ir) + (ay + ir) * side]) r = true;
						}
					}
				}
				reachBox[i] = r;
			}
		}
	}

	private static boolean[] block;
	private static Level blockLevel;
	private static float blockTime = -1;

	/** only walls and closed doors stop the light (tall grass, smoke and the like do not) */
	private static boolean[] blockers(Level lv) {
		float now = Actor.now();
		if (block != null && block.length == lv.length() && blockLevel == lv && blockTime == now) return block;
		if (block == null || block.length != lv.length()) block = new boolean[lv.length()];
		for (int c = 0; c < block.length; c++) block[c] = lv.losBlocking[c] && lv.solid[c];
		blockLevel = lv; blockTime = now;
		return block;
	}

	private static boolean lit(int dx, int dy, int ir) {
		return reachBox[(dx + ir) + (dy + ir) * reachSide];
	}

	/** no wall between two cells (Bresenham, the ends not counted) */
	private static boolean clear(boolean[] los, int w, int x0, int y0, int x1, int y1) {
		int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0), stx = x0 < x1 ? 1 : -1, sty = y0 < y1 ? 1 : -1, err = dx - dy;
		int x = x0, y = y0;
		while (true) {
			if (x == x1 && y == y1) return true;
			if ((x != x0 || y != y0) && los[x + y * w]) return false;
			int e2 = 2 * err;
			if (e2 > -dy) { err -= dy; x += stx; }
			if (e2 < dx)  { err += dx; y += sty; }
		}
	}

	// ---------------------------------------------------------------- the view

	/** time of the drifting mist (the floor shade drives it) */
	private static float mistTime = 0;

	/** shade over a cell with light l: RGBA8888, the same for the floor, the walls and the characters */
	static int shadeColor(float l, int x, int y) { return shadeColor(l, 0f, x, y); }

	/** 963c: ... and a yellow-orange veil where fire light reaches (it breathes with the flames) */
	static int shadeColor(float l, float heat, int x, int y) { return shadeColor(l, heat, 255, 150, 50, x, y); }

	/** 964: the veil in any colour */
	static int shadeColor(float l, float heat, int vr, int vg, int vb, int x, int y) {
		float dark = 1f - l;
		// a slow mist drifting over the dark parts
		float mist = 0.10f * (float) Math.sin(mistTime * 0.6f + x * 0.55f + y * 0.35f)
				+ 0.07f * (float) Math.sin(mistTime * 0.37f - x * 0.3f + y * 0.8f);
		float a = Math.max(0f, Math.min(1f, dark * (MAX_DARK + mist * dark)));
		// near light the shade is a grey-blue mist, far away it becomes almost black
		float m = dark * dark;
		int r = Math.round(46 + (14 - 46) * m), g = Math.round(52 + (17 - 52) * m), b = Math.round(66 + (26 - 66) * m);   //959: dark blue, not black
		if (heat > 0.01f) {
			float wa = WARM * heat * (0.85f + 0.15f * flicker);                 // the veil's own strength
			float na = a + wa * (1f - a);
			if (na > 0.001f) {
				r = Math.round((r * a + vr * wa * (1f - a)) / na);
				g = Math.round((g * a + vg * wa * (1f - a)) / na);
				b = Math.round((b * a + vb * wa * (1f - a)) / na);
				a = na;
			}
		}
		return (r << 24) | (g << 16) | (b << 8) | Math.round(a * 255);
	}

	/** 950: the shade over a character standing on a cell (same mist as the floor), or 0 when Pavor is off */
	public static int shadeFor(int cell) {
		if (!active() || Dungeon.level == null) return 0;
		int w = Dungeon.level.width();
		return shadeAt(cell, at(cell), w);
	}

	/** 964: shade of a cell with its own light colour */
	static int shadeAt(int c, float l, int w) {
		float h = warmAt(c);
		if (h <= 0.01f || tintW == null || c >= tintW.length || tintW[c] <= 0) return shadeColor(l, 0f, c % w, c / w);
		float k = 1f / tintW[c];
		return shadeColor(l, h, Math.round(tintR[c] * k), Math.round(tintG[c] * k), Math.round(tintB[c] * k), c % w, c / w);
	}

	/** 963c: strength of the fires' yellow-orange veil at full warmth */
	public static final float WARM = 0.24f;

	static float warmAt(int cell) { return warm == null || cell < 0 || cell >= warm.length ? 0f : warm[cell]; }

	/** 950: time for the red twinkle of enemies in the dark */
	public static float time() { return mistTime; }

	private static Shade floor, walls;

	/** GameScene: the shade over the floor (added before characters) */
	public static Image makeFloor() {
		floor = new Shade(false);
		return floor;
	}

	/** GameScene: the shade over the walls (added after the wall layers) */
	public static Image makeWalls() {
		walls = new Shade(true);
		return walls;
	}

	public static class Shade extends Image {

		private final boolean wallsOnly;
		private int mapW, mapH;
		private float timer = 0, time = 0;

		Shade(boolean wallsOnly) {
			super();
			this.wallsOnly = wallsOnly;
			mapW = Dungeon.level.width();
			mapH = Dungeon.level.height();
			int w2 = 1, h2 = 1;
			while (w2 < mapW) w2 <<= 1;
			while (h2 < mapH) h2 <<= 1;
			String key = "SeshpdShade" + (wallsOnly ? "W" : "F") + w2 + "x" + h2;
			texture(TextureCache.create(key, w2, h2));
			texture.bitmap.setBlending(Pixmap.Blending.None);
			texture.bitmap.setColor(0x00000000);
			texture.bitmap.fill();
			frame(0, 0, w2, h2);
			scale.set(DungeonTilemap.SIZE, DungeonTilemap.SIZE);
			x = 0; y = 0;
			visible = active();
			redraw();
		}

		@Override
		public void update() {
			super.update();
			visible = active();
			if (!visible) return;
			time += Game.elapsed;
			if (!wallsOnly) mistTime = time;
			timer -= Game.elapsed;
			if (timer <= 0) {
				timer = 0.12f;
				if (!wallsOnly) flicker = (float) Math.sin(time * 7.3f) * 0.6f + (float) Math.sin(time * 3.1f) * 0.4f;
				redraw();
			}
		}

		private void redraw() {
			if (!active()) return;
			Level lv = Dungeon.level;
			if (lv.width() != mapW || lv.height() != mapH) return;
			ensure(!wallsOnly);
			Pixmap p = texture.bitmap;
			int w = mapW;
			for (int c = 0; c < lv.length(); c++) {
				int col = 0;
				boolean draw = !wallsOnly || isWallish(lv, c);
				if (draw) col = shadeAt(c, wallsOnly ? wallLight(lv, c, w) : light[c], w);
				p.drawPixel(c % w, c / w, col);
			}
			texture.bitmap(p);
		}

		/** 966: a wall is lit by the floor in front of it: its top edge and the corners take the light of the
		 *  floor below / beside them, so the room outline stays readable instead of fading into the dark */
		private static float wallLight(Level lv, int c, int w) {
			int cx = c % w, cy = c / w, h = lv.height();
			float l = light[c];
			for (int dy = -1; dy <= 3; dy++) {
				int y = cy + dy;
				if (y < 0 || y >= h) continue;
				for (int dx = -1; dx <= 1; dx++) {
					int x = cx + dx;
					if (x < 0 || x >= w) continue;
					int o = x + y * w;
					if (isWallish(lv, o)) continue;
					float k = dy <= 0 ? 0.8f : dy == 1 ? 0.72f : dy == 2 ? 0.55f : 0.4f;   //969: walls no longer outshine the floor in front of them (the caves looked washed out)
					l = Math.max(l, light[o] * k);
				}
			}
			//971: the tops of walls already seen keep a floor of light: dark wall tops between two rows of
			//edges read as empty corridors
			if (l < WALL_MIN && (lv.visited[c] || lv.mapped[c] || (c + w < lv.length() && (lv.visited[c + w] || lv.mapped[c + w])))) l = WALL_MIN;
			return l;
		}

		private static final float WALL_MIN = 0.5f;

		private static boolean isWallish(Level lv, int c) {
			int t = lv.map[c];
			if (com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.wallStitcheable(t)) return true;
			int below = c + lv.width();
			return below < lv.length() && com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.wallStitcheable(lv.map[below]);
		}

		@Override
		public void destroy() {
			super.destroy();
		}
	}
}
