/*
 * seshpd - Pavor e Inanição: searchable scenery. Barrels and crates (sewers to caves), shelves, tables and broken chairs
 * (dwarven city), rubble and bone piles (demon halls). Each takes one tile, blocks walking and missiles but not sight,
 * and can be searched once by tapping it while standing next to it (1 turn, 1/4 turn with the Greed intention).
 *
 * Stored as a blob (value = type+1 unsearched, type+101 searched) so it saves with the level, and drawn as images
 * over the floor (the tile itself is CUSTOM_DECO: floor look, solid).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

public class Scenery extends Blob {

	public static final String TEXTURE = "sprites/seshpd_scenery.png";

	public static final int BARREL = 0, CRATE = 1, CRATE_FOOD = 2, CRATE_WEAPONS = 3, CRATE_WANDS = 4,
			SHELF = 5, TABLE = 6, CHAIR = 7, RUBBLE = 8, BONES = 9;
	public static final String[] NAMES = {"barril", "caixa", "caixa de comida", "caixa de armas", "caixa de varinhas",
			"estante", "mesa", "cadeira quebrada", "escombros", "pilha de ossos"};

	// ------------------------------------------------------------ blob (state + drawing)

	@Override
	protected void evolve() {
		int cell;
		for (int i = area.top - 1; i <= area.bottom; i++) {
			for (int j = area.left - 1; j <= area.right; j++) {
				cell = j + i * Dungeon.level.width();
				if (Dungeon.level.insideMap(cell)) {
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}
	}

	private transient HashMap<Integer, Image> images;

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		images = new HashMap<>();
		for (int cell = 0; cell < cur.length; cell++) {
			if (cur[cell] > 0) draw(emitter, cell);
		}
	}

	private void draw(BlobEmitter emitter, int cell) {
		int v = cur[cell];
		int type = (v > 100 ? v - 101 : v - 1);
		Image img = new Image(TEXTURE);
		img.frame(img.texture.uvRect(type * 16, 0, type * 16 + 16, 16));
		img.point(DungeonTilemap.tileToWorld(cell));
		if (v > 100) img.brightness(0.7f);
		emitter.add(img);
		images.put(cell, img);
	}

	@Override
	public String tileDesc() {
		return null;
	}

	public static int typeAt(int cell) {
		Blob b = Dungeon.level.blobs.get(Scenery.class);
		if (b == null || cell < 0 || cell >= b.cur.length || b.cur[cell] <= 0) return -1;
		int v = b.cur[cell];
		return v > 100 ? v - 101 : v - 1;
	}

	public static boolean searched(int cell) {
		Blob b = Dungeon.level.blobs.get(Scenery.class);
		return b != null && b.cur[cell] > 100;
	}

	// ------------------------------------------------------------ placement (level generation)

	private static int[] poolFor(int depth) {
		if (depth <= 15) return new int[]{BARREL, BARREL, CRATE, CRATE, CRATE_FOOD, CRATE_WEAPONS, CRATE_WANDS};
		if (depth <= 20) return new int[]{SHELF, SHELF, TABLE, CHAIR, BARREL, CRATE};
		return new int[]{RUBBLE, RUBBLE, BONES};
	}

	/** called at the end of RegularLevel.createItems when the challenge is on */
	public static void place(RegularLevel level) {
		if (!Pavor.active() || Dungeon.depth <= 0) return;
		int[] pool = poolFor(Dungeon.depth);
		int w = level.width();
		Scenery blob = null;
		int placed = 0;
		for (Room r : level.rooms()) {
			if (!(r instanceof StandardRoom) || r instanceof FountainRoom || r.isEntrance() || r.isExit()) continue;
			if (r instanceof SpecialRoom || r instanceof SecretRoom) continue;
			if (r.width() < 4 || r.height() < 4) continue;
			int want = Random.IntRange(1, 3);
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = r.top + 1; y < r.bottom; y++) {
				for (int x = r.left + 1; x < r.right; x++) {
					int c = x + y * w;
					if (ok(level, c)) cells.add(c);
				}
			}
			Random.shuffle(cells);
			for (int c : cells) {
				if (want <= 0) break;
				if (!ok(level, c)) continue;
				int reachBefore = reachable(level);
				Level.set(c, Terrain.CUSTOM_DECO, level);
				if (reachable(level) < reachBefore - 1) {
					Level.set(c, Terrain.EMPTY, level);   // would cut a path: undo
					continue;
				}
				if (blob == null) blob = Blob.seed(c, pool[Random.Int(pool.length)] + 1, Scenery.class, level);
				else blob.seed(level, c, pool[Random.Int(pool.length)] + 1);
				want--;
				placed++;
			}
		}
	}

	private static boolean ok(Level level, int c) {
		int t0 = level.map[c];
		if ((t0 != Terrain.EMPTY && t0 != Terrain.GRASS && t0 != Terrain.EMPTY_DECO) || level.heaps.get(c) != null || level.traps.get(c) != null) return false;
		if (level.findMob(c) != null) return false;
		boolean nearWall = false;
		for (int n : PathFinder.NEIGHBOURS4) {
			if (level.map[c + n] == Terrain.WALL || level.map[c + n] == Terrain.WALL_DECO) nearWall = true;
		}
		if (!nearWall) return false;
		for (int n : PathFinder.NEIGHBOURS8) {
			int t = level.map[c + n];
			if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.CUSTOM_DECO
					|| t == Terrain.ENTRANCE || t == Terrain.EXIT || t == Terrain.ALCHEMY || t == Terrain.WELL) return false;
		}
		return true;
	}

	private static int reachable(Level level) {
		int start = level.entrance();
		if (start < 0) return 0;
		PathFinder.setMapSize(level.width(), level.height());
		boolean[] pass = new boolean[level.length()];
		for (int i = 0; i < pass.length; i++) {
			pass[i] = level.map[i] != Terrain.CUSTOM_DECO && (Terrain.flags[level.map[i]] & (Terrain.PASSABLE | Terrain.AVOID)) != 0
					|| level.map[i] == Terrain.DOOR || level.map[i] == Terrain.LOCKED_DOOR || level.map[i] == Terrain.SECRET_DOOR;
		}
		PathFinder.buildDistanceMap(start, pass);
		int n = 0;
		for (int i = 0; i < pass.length; i++) if (PathFinder.distance[i] < Integer.MAX_VALUE) n++;
		return n;
	}

	// ------------------------------------------------------------ searching

	/** hero action: walk next to the object, then search it */
	public static class SearchAction extends HeroAction {
		public SearchAction(int dst) { this.dst = dst; }
	}

	/** searches the object at cell; returns the time it took */
	public static float search(Hero hero, int cell) {
		Scenery blob = (Scenery) Dungeon.level.blobs.get(Scenery.class);
		int type = typeAt(cell);
		if (blob == null || type < 0) return 0;
		if (blob.cur[cell] > 100) {
			GLog.i("Você já vasculhou esta " + NAMES[type] + ".");
			return 0;
		}
		blob.cur[cell] = type + 101;
		blob.off[cell] = type + 101;
		if (blob.images != null && blob.images.get(cell) != null) blob.images.get(cell).brightness(0.7f);
		hero.sprite.turnTo(hero.pos, cell);
		CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 4);
		Sample.INSTANCE.play(Assets.Sounds.OPEN, 0.5f, 1.3f);

		float luck = SeshpdStory.intent == SeshpdStory.GREED ? 1.5f + SeshpdStory.progress() : 1f;
		Item found = loot(type, luck);
		if (found == null) {
			GLog.i("Você vasculha a " + NAMES[type] + ". Não encontrou nada.");
		} else {
			if (found instanceof Gold) found.quantity(Math.max(1, Math.round(found.quantity() * SeshpdStory.goldMult())));
			GLog.p("Você vasculha a " + NAMES[type] + " e encontra: " + found.title() + ".");
			if (!found.doPickUp(hero, hero.pos)) Dungeon.level.drop(found, hero.pos).sprite.drop();
		}
		return SeshpdStory.intent == SeshpdStory.GREED ? 0.25f : 1f;
	}

	private static Item loot(int type, float luck) {
		float r = Random.Float();
		switch (type) {
			case BARREL:        if (r < 0.25f * luck) return Generator.random(Generator.Category.FOOD); break;
			case CRATE:         if (r < 0.20f * luck) return Generator.random(); break;
			case CRATE_FOOD:    if (r < 0.45f * luck) return Generator.random(Generator.Category.FOOD); break;
			case CRATE_WEAPONS: if (r < 0.25f * luck) return Generator.random(Random.Int(2) == 0 ? Generator.Category.WEAPON : Generator.Category.MISSILE); break;
			case CRATE_WANDS:   if (r < 0.06f * luck) return Generator.random(Generator.Category.WAND);
			                    if (r < 0.25f * luck) return Generator.random(Generator.Category.STONE); break;
			case SHELF:         if (r < 0.25f * luck) return Generator.random(Generator.Category.SCROLL); break;
			case TABLE:         if (r < 0.20f * luck) return Generator.random(Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.FOOD); break;
			case CHAIR:         break;
			case RUBBLE:        if (r < 0.15f * luck) return Generator.random(); break;
			case BONES:         if (r < 0.20f * luck) return Generator.random(); break;
		}
		if (Random.Float() < 0.15f * luck) return new Gold(Random.IntRange(5 + Dungeon.depth * 2, 15 + Dungeon.depth * 5));
		if (Pavor.active() && Random.Float() < 0.08f * luck) return Pavor.randomMedical();
		return null;
	}

	/** short description when the hero examines the tile */
	public static String describe(int cell) {
		int t = typeAt(cell);
		if (t < 0) return null;
		return "Um(a) " + NAMES[t] + ". " + (searched(cell) ? "Você já vasculhou." : "Toque estando ao lado para vasculhar.");
	}
}
