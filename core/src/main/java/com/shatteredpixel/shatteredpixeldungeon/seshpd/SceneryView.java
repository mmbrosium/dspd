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
	/** 960: nail planks drawn as loose barricade planks (faint while hidden) */
	private static final HashMap<Integer, Image> planks = new HashMap<>();
	private static float plankSync = 0;
	/** 963: animated flames: image -> {first frame, phase} */
	private static final HashMap<Image, int[]> flames = new HashMap<>();
	/** 964: looping animations of the area lights: image -> {first frame, frame step, phase, sequence} */
	private static final HashMap<Image, int[]> anims = new HashMap<>();
	private static final int[][] SEQ = {
			{0, 1, 2, 1},                                         // 0 candeeiro: the flame flickers
			{0, 1, 2, 3, 2, 1},                                   // 1 wall fungi: pulse
			{0, 0, 1, 2, 3, 3, 2, 1},                             // 2 crystals: dark -> bright -> dark
			{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 3, 4, 5, 0, 0},   // 3 geyser: idle, then a bolt
			{0, 1, 2, 1},                                         // 4 lava: slow pulse
	};
	private static final float[] FPS = {6, 3, 2.5f, 9, 2};

	/** purely decorative images (nothing to search) and the cell that must be in view for them to be drawn */
	private static final HashMap<Image, Integer> deco = new HashMap<>();
	/** see-through strength of a tall piece's top when our hero is behind it (player: 40-65%) */
	public static final float BEHIND_ALPHA = 0.55f;

	/** GameScene: the layer under characters (added right after the level visuals) */
	public static Group makeGround() {
		ground = new Group();
		tops.clear(); glints.clear(); eyes.clear(); deco.clear(); planks.clear(); flames.clear(); anims.clear(); plankSync = 0;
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
					float target = (heroPos == e.getKey() - w) ? BEHIND_ALPHA : 1f;
					Image im = e.getValue();
					im.alpha(im.alpha() + (target - im.alpha()) * Math.min(1f, Game.elapsed * 10f));
				}
				for (HashMap.Entry<Integer, Image> e : glints.entrySet()) {
					float ph = (time * 1.6f + e.getKey() * 0.37f) % 2.2f;    //971: brighter and more often - it says "look here"
					float a = ph < 1.1f ? (float) Math.sin(ph / 1.1f * Math.PI) : 0f;
					Image g = e.getValue();
					g.alpha(0.4f + 0.6f * a);
					g.scale.set(0.75f + 0.55f * a);
				}
				//decoration is only drawn while in view; searchable things stay (remembered like the map)
				boolean[] fov = Dungeon.level.heroFOV;
				for (HashMap.Entry<Image, Integer> e : deco.entrySet()) {
					int c = e.getValue();
					boolean see = c >= 0 && c < fov.length && fov[c];
					if (!see && c + w < fov.length && c + w >= 0) see = fov[c + w];   // a top is seen with its base
					//971: a light, once seen, stays drawn (its light is still on the map, so must be the torch)
					if (!see && c >= 0 && c < fov.length && (Dungeon.level.visited[c] || Dungeon.level.mapped[c])
							&& SceneryRooms.isLight(Scenery.typeAt(c))) see = true;
					e.getKey().visible = see;
				}
				plankSync -= Game.elapsed;
				if (plankSync <= 0) { plankSync = 0.25f; syncPlanks(); }
				for (HashMap.Entry<Integer, Image> e : planks.entrySet()) {
					int c = e.getKey();
					e.getValue().visible = c < fov.length && fov[c];
				}
				for (HashMap.Entry<Integer, Image> e : eyes.entrySet()) {
					boolean blink = ((int) (time * 4 + e.getKey()) % 23) == 0;
					int f = Scenery.regional(blink ? SceneryArt.WALL_EYES_BLINK : SceneryArt.WALL_EYES);
					setFrame(e.getValue(), f);
				}
				for (HashMap.Entry<Image, int[]> e : flames.entrySet()) {
					int[] a = e.getValue();
					setFrame(e.getKey(), a[0] + (int) (time * 8 + a[1]) % 5);
				}
				for (HashMap.Entry<Image, int[]> e : anims.entrySet()) {
					int[] a = e.getValue();
					int[] seq = SEQ[a[3]];
					setFrame(e.getKey(), a[0] + a[1] * seq[(int) (time * FPS[a[3]] + a[2]) % seq.length]);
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
		tops.clear(); glints.clear(); eyes.clear(); deco.clear(); planks.clear(); flames.clear(); anims.clear(); plankSync = 0;
		for (int cell = 0; cell < s.cur.length; cell++) {
			if (s.cur[cell] > 0) add(cell);
		}
		buildForage(Forage.get());
	}

	/** 960: green glints on tall grass with something to pick out */
	public static void buildForage(Forage f) {
		if (f == null || upper == null) return;
		for (int cell = 0; cell < f.cur.length; cell++) {
			if (f.cur[cell] <= 0 || glints.containsKey(cell)) continue;
			PointF p = DungeonTilemap.tileToWorld(cell);
			Image g = Scenery.image(SceneryArt.GLINT);
			g.hardlight(0.35f, 1f, 0.3f);
			g.origin.set(8, 8);
			g.point(new PointF(p.x + 3 + Random.Int(4), p.y + 1 + Random.Int(4)));
			upper.add(g);
			glints.put(cell, g);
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
		if (d.scale < 1f) {                       // shrink towards the foot, centred in the square
			body.origin.set(8, 16);
			body.scale.set(d.scale);
		}
		boolean decorative = !d.searchable();
		if (decorative) deco.put(body, cell);
		if (d.kind == SceneryDefs.WALL) upper.add(body);    // the wall face is drawn after characters
		else ground.add(body);
		if (t == SceneryDefs.WALL_EYES_) eyes.put(cell, body);

		int on = Scenery.extraAt(cell);
		if (on > 0 && t >= SceneryDefs.TABLE_FAR_L_ && t <= SceneryDefs.TABLE_NEAR_R_) {
			Image thing = Scenery.image(Scenery.regional(SceneryArt.ON_TABLE_0 + (on - 1) % 6));
			thing.point(p);
			ground.add(thing);
			deco.put(thing, cell);
		}

		if (d.up >= 0) {
			Image top = Scenery.image(Scenery.clean(t) ? d.up : Scenery.regional(d.up));
			top.point(DungeonTilemap.tileToWorld(cell - w));
			upper.add(top);
			tops.put(cell, top);
			if (decorative) deco.put(top, cell);
		}

		//963: fire sources burn (flames rising, like the prison torches)
		if (t == SceneryDefs.TORCH_ || t == SceneryDefs.CAMPFIRE_ || t == SceneryDefs.FIRE_BARREL_) {
			int first = t == SceneryDefs.TORCH_ ? SceneryArt.FLAME_TORCH : t == SceneryDefs.CAMPFIRE_ ? SceneryArt.FLAME_CAMPFIRE : SceneryArt.FLAME_BARREL;
			int dy = t == SceneryDefs.CAMPFIRE_ ? -4 : t == SceneryDefs.TORCH_ ? -10 : -9;   // the flame's foot sits in the ring / the cup / the drum
			Image fl = Scenery.image(first);
			fl.point(new PointF(p.x, p.y + dy));
			upper.add(fl);
			deco.put(fl, cell);
			flames.put(fl, new int[]{first, Math.abs(cell * 7) % 5});
			//the fire sits INSIDE the drum / cup / stone ring: their front part is drawn again over the flame's foot
			Image lip = Scenery.image(t == SceneryDefs.TORCH_ ? SceneryArt.TORCH_LIP : t == SceneryDefs.CAMPFIRE_ ? SceneryArt.CAMPFIRE_LIP : SceneryArt.FIRE_BARREL_LIP);
			lip.point(p);
			upper.add(lip);
			deco.put(lip, cell);
			upper.add(new FireFx(cell, t));
		}

		//964: the area lights move
		int seq = -1, step = 1;
		if (t == SceneryDefs.CANDEEIRO_) { seq = 0; step = 2; }
		else if (t == SceneryDefs.WALL_FUNGI_) seq = 1;
		else if (t == SceneryDefs.WALL_CRYSTAL_ || t == SceneryDefs.FIRE_CRYSTAL_) seq = 2;
		else if (t == SceneryDefs.GEYSER_) { seq = 3; step = 2; }
		else if (t == SceneryDefs.LAVA_ROCK_) seq = 4;
		if (seq >= 0) {
			int phase = Math.abs(cell * 13) % SEQ[seq].length;
			anims.put(body, new int[]{Scenery.frameAt(cell), step, phase, seq});
			Image top = tops.get(cell);
			if (top != null) anims.put(top, new int[]{d.up, step, phase, seq});
		}

		if (d.searchable() && !Scenery.searched(cell)) {
			Image g = Scenery.image(SceneryArt.GLINT);
			g.origin.set(8, 8);
			//971: on a wall face the glint sits on the face itself (above it, it hid behind the wall's top)
			g.point(new PointF(p.x + 4 + Random.Int(3), d.kind == SceneryDefs.WALL ? p.y + 2 + Random.Int(3) : p.y - 3 + Random.Int(3)));
			upper.add(g);
			glints.put(cell, g);
		}
	}

	/** 969: the icon of a nail plank (info window, journal) - the same plank as on the floor */
	public static Image plankIcon(com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t) {
		return Scenery.image(SceneryArt.PLANK + Math.abs(t.pos * 7 + 3) % 5);
	}

	/** 960: one image per active nail plank: 75% size, barely visible until found */
	private static void syncPlanks() {
		if (ground == null || Dungeon.level == null) return;
		java.util.HashSet<Integer> live = new java.util.HashSet<>();
		for (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t : Dungeon.level.traps.valueList()) {
			if (!(t instanceof com.shatteredpixel.shatteredpixeldungeon.levels.traps.NailPlankTrap)) continue;
			live.add(t.pos);
			Image im = planks.get(t.pos);
			if (im == null) {
				im = Scenery.image(SceneryArt.PLANK + Math.abs(t.pos * 7 + 3) % 5);
				im.origin.set(8, 8);
				im.scale.set(0.75f);
				im.point(DungeonTilemap.tileToWorld(t.pos));
				ground.add(im);
				planks.put(t.pos, im);
			}
			im.alpha(!t.active ? 0.6f : t.visible ? 1f : 0.28f);   //969: a sprung plank stays, dimmer and darker
			if (!t.active) im.brightness(0.55f);
		}
		for (Integer c : new java.util.ArrayList<>(planks.keySet())) {
			if (!live.contains(c)) planks.remove(c).killAndErase();
		}
	}

	/** the object was searched: its glint goes away */
	public static void searched(int cell) {
		Image g = glints.remove(cell);
		if (g != null) g.killAndErase();
	}

	/** 963: flames over a torch, campfire or fire barrel (only while in view) */
	public static class FireFx extends com.watabou.noosa.particles.Emitter {
		private final int pos;
		FireFx(int cell, int type) {
			pos = cell;
			PointF p = DungeonTilemap.tileToWorld(cell);
			if (type == SceneryDefs.TORCH_)          pos(p.x + 6, p.y - 4, 4, 1);
			else if (type == SceneryDefs.CAMPFIRE_)  pos(p.x + 5, p.y + 3, 6, 2);
			else                                     pos(p.x + 5, p.y - 2, 6, 2);   // above the barrel's flame
			pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, type == SceneryDefs.TORCH_ ? 0.3f : 0.18f);
		}
		@Override public void update() {
			boolean[] fov = Dungeon.level == null ? null : Dungeon.level.heroFOV;
			if (visible = (fov != null && pos < fov.length && (fov[pos] || Dungeon.level.visited[pos] || Dungeon.level.mapped[pos]))) super.update();   //971: burns while remembered too
		}
	}
}
