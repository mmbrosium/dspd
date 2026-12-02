/*
 * seshpd - Pavor e Inanição: drawing the scenery in two layers, like a map editor's Back / Front:
 *   ground (lado A): drawn over the floor and UNDER characters (furniture bodies, benches, papers, chains...)
 *   upper  (lado B): drawn OVER characters and walls (tops of bookcases, beds, shield racks; things on the wall face)
 * When our hero stands behind a tall piece, its top turns see-through so we never lose sight of them (visual only).
 * Searchable things that were not searched yet get a small 4-point glint that pulses; it goes away once searched.
 * Eyes in wall holes blink now and then.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.HashMap;

public class SceneryView {

	public static Group ground, upper;

	private static final HashMap<Integer, Image> tops = new HashMap<>();
	private static final HashMap<Integer, Image> glints = new HashMap<>();
	private static final HashMap<Integer, Image> eyes = new HashMap<>();

	/** GameScene: the layer under characters (added right after the level visuals) */
	public static Group makeGround() {
		ground = new Group();
		tops.clear(); glints.clear(); eyes.clear();
		return ground;
	}

	/** GameScene: the layer over characters and walls */
	public static Group makeUpper() {
		upper = new Group() {
			private float time = 0;

			@Override
			public void update() {
				super.update();
				time += Game.elapsed;
				int heroPos = Dungeon.hero == null ? -1 : Dungeon.hero.pos;
				int w = Dungeon.level.width();
				for (HashMap.Entry<Integer, Image> e : tops.entrySet()) {
					float target = (heroPos == e.getKey() - w) ? 0.45f : 1f;
					Image im = e.getValue();
					im.alpha(im.alpha() + (target - im.alpha()) * Math.min(1f, Game.elapsed * 10f));
				}
				for (HashMap.Entry<Integer, Image> e : glints.entrySet()) {
					float ph = (time * 1.6f + e.getKey() * 0.37f) % 3f;      // a short twinkle every few seconds
					float a = ph < 1f ? (float) Math.sin(ph * Math.PI) : 0f;
					Image g = e.getValue();
					g.alpha(0.15f + 0.85f * a);
					g.scale.set(0.6f + 0.4f * a);
				}
				for (HashMap.Entry<Integer, Image> e : eyes.entrySet()) {
					boolean blink = ((int) (time * 4 + e.getKey()) % 23) == 0;
					int f = blink ? SceneryArt.WALL_EYES_BLINK : SceneryArt.WALL_EYES;
					setFrame(e.getValue(), f);
				}
			}
		};
		return upper;
	}

	private static void setFrame(Image img, int frame) {
		int x = (frame % SceneryArt.COLS) * 16, y = (frame / SceneryArt.COLS) * 16;
		img.frame(img.texture.uvRect(x, y, x + 16, y + 16));
	}

	public static void build(Scenery s) {
		if (ground == null || upper == null) return;
		ground.clear();
		upper.clear();
		tops.clear(); glints.clear(); eyes.clear();
		for (int cell = 0; cell < s.cur.length; cell++) {
			if (s.cur[cell] > 0) add(cell);
		}
	}

	private static void add(int cell) {
		int t = Scenery.typeAt(cell);
		SceneryDefs.Def d = SceneryDefs.get(t);
		if (d == null) return;
		int w = Dungeon.level.width();
		PointF p = DungeonTilemap.tileToWorld(cell);

		Image body = Scenery.image(Scenery.frameAt(cell));
		body.point(p);
		if (d.kind == SceneryDefs.WALL) upper.add(body);    // the wall face is drawn after characters
		else ground.add(body);
		if (t == SceneryDefs.WALL_EYES_) eyes.put(cell, body);

		int on = Scenery.extraAt(cell);
		if (on > 0 && t >= SceneryDefs.TABLE_FAR_L_ && t <= SceneryDefs.TABLE_NEAR_R_) {
			Image thing = Scenery.image(SceneryArt.ON_TABLE_0 + (on - 1) % 6);
			thing.point(p);
			ground.add(thing);
		}

		if (d.up >= 0) {
			Image top = Scenery.image(d.up);
			top.point(DungeonTilemap.tileToWorld(cell - w));
			upper.add(top);
			tops.put(cell, top);
		}

		if (d.searchable() && !Scenery.searched(cell)) {
			Image g = Scenery.image(SceneryArt.GLINT);
			g.origin.set(8, 8);
			g.point(new PointF(p.x + 4 + Random.Int(3), p.y - 3 + Random.Int(3)));
			upper.add(g);
			glints.put(cell, g);
		}
	}

	/** the object was searched: its glint goes away */
	public static void searched(int cell) {
		Image g = glints.remove(cell);
		if (g != null) g.killAndErase();
	}
}
