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
	public static final float MAX_DARK = 0.76f;

	// ---------------------------------------------------------------- the light map (shared by logic and view)

	private static float[] light;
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

	private static void source(ArrayList<float[]> list, int cell, float radius, float strength) {
		list.add(new float[]{cell, radius, strength});
	}

	private static void compute(Level lv) {
		int w = lv.width(), len = lv.length();
		if (light == null || light.length != len) light = new float[len];
		java.util.Arrays.fill(light, 0f);

		ArrayList<float[]> src = new ArrayList<>();
		float heroR = Dungeon.hero.buff(Light.class) != null ? 6.5f : 3.4f;
		source(src, Dungeon.hero.pos, heroR + flicker * 0.15f, 1f);

		boolean prison = lv instanceof PrisonLevel;
		Scenery sc = Scenery.get();
		Blob fire = lv.blobs.get(Fire.class);
		for (int c = 0; c < len; c++) {
			int t = lv.map[c];
			if (prison && t == Terrain.WALL_DECO)                source(src, c, 4.5f + flicker * 0.3f, 1f);   // wall torches
			else if (t == Terrain.EMBERS)                         source(src, c, 1.6f, 0.45f);
			else if (t == Terrain.ENTRANCE || t == Terrain.ENTRANCE_SP) source(src, c, 3f, 0.7f);    // light from above
			else if (t == Terrain.ALCHEMY)                        source(src, c, 2.2f, 0.6f);
			if (sc != null && Scenery.typeAt(c) == SceneryDefs.CANDLES_) source(src, c, 3.4f + flicker * 0.25f, 0.95f);
			if (fire != null && fire.volume > 0 && fire.cur[c] > 0) source(src, c, 3.5f, 1f);
		}

		for (float[] s : src) {
			int sc0 = (int) s[0];
			float r = s[1], str = s[2];
			int sx = sc0 % w, sy = sc0 / w, ir = (int) Math.ceil(r);
			for (int y = Math.max(0, sy - ir); y <= Math.min(lv.height() - 1, sy + ir); y++) {
				for (int x = Math.max(0, sx - ir); x <= Math.min(w - 1, sx + ir); x++) {
					float d = (float) Math.sqrt((x - sx) * (x - sx) + (y - sy) * (y - sy));
					if (d >= r) continue;
					float f = 1f - d / r;
					f = str * f * f * (3 - 2 * f);           // smooth falloff
					int c = x + y * w;
					light[c] = Math.min(1f, light[c] + f * (1f - light[c]));   // overlapping lights add softly
				}
			}
		}
	}

	// ---------------------------------------------------------------- the view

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
				if (draw) {
					float dark = 1f - light[c];
					int x = c % w, y = c / w;
					// a slow mist drifting over the dark parts
					float mist = 0.10f * (float) Math.sin(time * 0.6f + x * 0.55f + y * 0.35f)
							+ 0.07f * (float) Math.sin(time * 0.37f - x * 0.3f + y * 0.8f);
					float a = Math.max(0f, Math.min(1f, dark * (MAX_DARK + mist * dark)));
					// near light the shade is a grey-blue mist, far away it becomes almost black
					float m = dark * dark;
					int r = Math.round(46 + (6 - 46) * m), g = Math.round(52 + (8 - 52) * m), b = Math.round(66 + (14 - 66) * m);
					col = (r << 24) | (g << 16) | (b << 8) | Math.round(a * 255);
				}
				p.drawPixel(c % w, c / w, col);
			}
			texture.bitmap(p);
		}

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
