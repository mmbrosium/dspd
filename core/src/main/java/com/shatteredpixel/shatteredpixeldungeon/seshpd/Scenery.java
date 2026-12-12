/*
 * seshpd - Pavor e Inanição: scenery (furniture, wall and floor details). The pieces are listed in SceneryDefs; the
 * themed rooms are built by SceneryRooms; the drawing (ground layer, "lado B" layer over characters, glint on
 * searchable things) is SceneryView.
 *
 * State is a blob so it saves with the level: value = id+1 (not searched) or id+101 (searched). A second array
 * "extra" holds a variant (what lies on a table, what sits on a wall shelf). Themed rooms are kept to announce them
 * once when the hero walks in.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Scenery extends Blob {

	public int[] extra;                 // per cell variant, may be null
	public int[] rooms = new int[0];    // themed rooms: left, top, right, bottom, theme, announced (6 ints each)

	// ------------------------------------------------------------ blob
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

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		SceneryView.build(this);
	}

	@Override
	public String tileDesc() {
		return null;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (extra != null) bundle.put("seshpd_extra", extra);
		bundle.put("seshpd_rooms", rooms);
		Campfire.store(fires, bundle);   //964
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("seshpd_extra")) extra = bundle.getIntArray("seshpd_extra");
		if (bundle.contains("seshpd_rooms")) rooms = bundle.getIntArray("seshpd_rooms");
		Campfire.restore(fires, bundle);   //964
	}

	/** 964: what each campfire still has to give, by cell */
	public java.util.HashMap<Integer, float[]> fires = new java.util.HashMap<>();

	// ------------------------------------------------------------ queries
	public static Scenery get() {
		return Dungeon.level == null ? null : (Scenery) Dungeon.level.blobs.get(Scenery.class);
	}

	/** 970: old saves: id+1 / id+101 (searched); now id+1001 / id+2001, so there is room for more than 100 pieces */
	static int decode(int v) {
		return v > 2000 ? v - 2001 : v > 1000 ? v - 1001 : v > 100 ? v - 101 : v - 1;
	}
	static boolean isSearched(int v) { return v > 2000 || (v > 100 && v <= 1000); }

	public static int typeAt(int cell) {
		Scenery b = get();
		if (b == null || cell < 0 || cell >= b.cur.length || b.cur[cell] <= 0) return -1;
		int v = b.cur[cell];
		return decode(v);
	}

	/** same as typeAt, for a level that is still being built (Dungeon.level is not it yet) */
	public static int typeAt0(com.shatteredpixel.shatteredpixeldungeon.levels.Level level, int cell) {
		Blob b = level.blobs.get(Scenery.class);
		if (b == null || cell < 0 || cell >= b.cur.length || b.cur[cell] <= 0) return -1;
		int v = b.cur[cell];
		return decode(v);
	}

	/** 959: the cell that owns this spot - the top half of a tall piece (bed, shelf, lamp post) belongs to the piece below */
	public static int owner(int cell) {
		if (typeAt(cell) >= 0 || Dungeon.level == null) return cell;
		int below = cell + Dungeon.level.width();
		if (Dungeon.level.map[cell] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CUSTOM_DECO) return cell;
		SceneryDefs.Def d = SceneryDefs.get(typeAt(below));
		return d != null && d.up >= 0 ? below : cell;
	}

	/** 959: safe room furniture is clean, never mossy */
	public static boolean clean(int type) {
		return type >= SceneryDefs.SAFE_BED_;   //970: and everything after   //965: and storage (own looks)   //960: and the new light sources (no moss copy)
	}

	public static SceneryDefs.Def defAt(int cell) {
		return SceneryDefs.get(typeAt(cell));
	}

	public static boolean searched(int cell) {
		Scenery b = get();
		return b != null && cell >= 0 && cell < b.cur.length && isSearched(b.cur[cell]);
	}

	public static int extraAt(int cell) {
		Scenery b = get();
		return b == null || b.extra == null || cell < 0 || cell >= b.extra.length ? 0 : b.extra[cell];
	}

	/** tapping it walks next to it and searches (only things that can hold loot) */
	public static boolean searchableAt(int cell) {
		if (TestLevel.isSign(cell)) return true;   //972: the floor picker
		if (Forage.at(cell)) return true;   //960: green glint in the grass
		SceneryDefs.Def d = defAt(cell);
		int t = typeAt(cell);
		if (t == SceneryDefs.SAFE_BED_ || t == SceneryDefs.STASH_) return true; //958: used, not searched
		if (t == SceneryDefs.CAMPFIRE_) return true;   //964: cook / throw in the fire
		return d != null && d.searchable();
	}

	/** frame of the ground part, taking the variant into account */
	public static int frameAt(int cell) {
		int t = typeAt(cell);
		SceneryDefs.Def d = SceneryDefs.get(t);
		if (d == null) return -1;
		int f = d.frame;
		if (t == SceneryDefs.WALL_SHELF_L_ || t == SceneryDefs.WALL_SHELF_R_) f += 2 * (extraAt(cell) % 4);
		if (t == SceneryDefs.WALL_FUNGI_ || t == SceneryDefs.WALL_CRYSTAL_) f += 4 * (extraAt(cell) % 3);   //964: looks
		if (t == SceneryDefs.LAVA_ROCK_) f += 3 * (extraAt(cell) % 2);
		if (t == SceneryDefs.FIRE_CRYSTAL_) f += 4 * (extraAt(cell) % 2);
		return clean(t) ? f : regional(f);
	}

	/** in the sewers every piece uses its grimy, mossy copy (visual only) */
	public static int regional(int frame) {
		int dz = TestLevel.fakeDepth();   //973
		return dz >= 1 && dz <= 5 ? frame + SceneryArt.MOSS : frame;
	}

	public static Image image(int frame) {
		Image img = new Image(SceneryArt.TEXTURE);
		int x = (frame % SceneryArt.COLS) * 16, y = (frame / SceneryArt.COLS) * 16;
		img.frame(img.texture.uvRect(x, y, x + 16, y + 16));
		return img;
	}

	/** inspection window: name */
	public static String name(int cell) {
		if (TestLevel.isSign(cell)) return "Seletor de andar";   //972: placeholder
		SceneryDefs.Def d = defAt(cell);
		if (d == null) return null;
		String n = d.bare();
		return Character.toUpperCase(n.charAt(0)) + n.substring(1);
	}

	/** inspection window: description */
	public static String describe(int cell) {
		if (TestLevel.isSign(cell)) return "Placa provisória do mapa de testes. Toque para escolher o andar: troca os inimigos das salas e o chefe da arena.";   //972
		int t = typeAt(cell);
		SceneryDefs.Def d = SceneryDefs.get(t);
		if (d == null) return null;
		String txt = (t == SceneryDefs.PAPERS_ || t == SceneryDefs.OPEN_BOOK_)
				? (t == SceneryDefs.PAPERS_ ? "Páginas soltas, com letra apressada:\n\n" : "Um diário aberto. A última página diz:\n\n")
				+ SceneryTexts.pick(SceneryTexts.LORE, cell)
				: SceneryTexts.pick(d.desc, cell);
		if (d.searchable()) {
			txt += searched(cell) ? "\n\nVocê já vasculhou aqui." : "\n\nToque para vasculhar.";
		}
		if (t == SceneryDefs.CAMPFIRE_) txt += Campfire.status(cell);   //964
		int on = extraAt(cell);
		if (on > 0 && t >= SceneryDefs.TABLE_FAR_L_ && t <= SceneryDefs.TABLE_NEAR_R_) {
			String[] things = {"uma caneca", "faca e garfo", "um prato com restos", "um pano sujo", "uma gaze manchada", "uma garrafa vazia"};
			txt += "\n\nEm cima: " + things[(on - 1) % things.length] + ".";
		}
		return txt;
	}

	// ------------------------------------------------------------ level generation
	/** called at the end of RegularLevel.createItems when the challenge is on */
	public static void place(RegularLevel level) {
		SceneryRooms.place(level);
		SafeRoom.signs(level);   //969
		Forage.place(level);   //960
	}

	/** puts a piece in the blob (no terrain change here) */
	public static Scenery put(com.shatteredpixel.shatteredpixeldungeon.levels.Level level, int cell, int id, int variant) {
		Scenery b = (Scenery) level.blobs.get(Scenery.class);
		if (b == null) b = Blob.seed(cell, id + 1001, Scenery.class, level);
		else {
			b.cur[cell] = 0;
			b.seed(level, cell, id + 1001);
		}
		if (variant != 0) {
			if (b.extra == null) b.extra = new int[level.length()];
			b.extra[cell] = variant;
		}
		return b;
	}

	// ------------------------------------------------------------ themed room announcement
	/** called every hero turn: the first time the hero steps inside a themed room, say what it is */
	public static void checkRoom(Hero hero) {
		Scenery b = get();
		if (b == null || b.rooms.length == 0) return;
		int w = Dungeon.level.width();
		int x = hero.pos % w, y = hero.pos / w;
		for (int i = 0; i + 5 < b.rooms.length; i += 6) {
			if (b.rooms[i + 5] != 0) continue;
			if (x > b.rooms[i] && x < b.rooms[i + 2] && y > b.rooms[i + 1] && y < b.rooms[i + 3]) {
				b.rooms[i + 5] = 1;
				String[] lines = SceneryTexts.ROOM_LINES[b.rooms[i + 4]];
				GLog.i(SceneryTexts.pick(lines, b.rooms[i] + b.rooms[i + 1] * w));
			}
		}
	}

	private static int nextRoom = 0;

	/** dev: a free floor cell inside the next themed room (cycles through them), -1 if none */
	public static int nextThemedRoomCell() {
		Scenery b = get();
		if (b == null || b.rooms.length < 6) return -1;
		int n = b.rooms.length / 6;
		int w = Dungeon.level.width();
		for (int k = 0; k < n; k++) {
			int i = ((nextRoom + k) % n) * 6;
			for (int y = b.rooms[i + 3] - 1; y > b.rooms[i + 1]; y--) {
				for (int x = b.rooms[i] + 1; x < b.rooms[i + 2]; x++) {
					int c = x + y * w;
					if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) {
						nextRoom = (nextRoom + k + 1) % n;
						return c;
					}
				}
			}
		}
		return -1;
	}

	// ------------------------------------------------------------ searching
	/** hero action: walk next to the object, then search it */
	public static class SearchAction extends HeroAction {
		public SearchAction(int dst) { this.dst = dst; }
	}

	/** searches the object at cell; returns the time it took */
	public static float search(Hero hero, int cell) {
		if (TestLevel.isSign(cell)) { TestLevel.menu(cell); return 0; }   //972
		if (FountainRoom.isFountain(cell)) { FountainRoom.menu(hero, cell); return 0; } //959
		if (Forage.at(cell)) return Forage.collect(hero, cell); //960
		if (typeAt(cell) == SceneryDefs.CAMPFIRE_) { Campfire.menu(hero, cell); return 0; }   //964
		Scenery blob = get();
		int type = typeAt(cell);
		SceneryDefs.Def d = SceneryDefs.get(type);
		if (blob == null || d == null) return 0;
		float used = SafeRoom.use(hero, cell); //958: bed and stash
		if (used >= 0) return used;
		if (!d.searchable()) {
			GLog.i(SceneryTexts.pick(d.desc, cell));
			return 0;
		}
		if (TestLevel.on()) {   //973: the effect only; nothing found, never used up
			hero.sprite.turnTo(hero.pos, cell);
			CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 4);
			Sample.INSTANCE.play(Assets.Sounds.OPEN, 0.5f, 1.3f);
			GLog.i("Mapa de testes: você vasculha " + d.name + ", mas aqui não sai nada.");
			return 1f;
		}
		if (isSearched(blob.cur[cell])) {
			GLog.i("Você já vasculhou " + d.name + ".");
			return 0;
		}
		blob.cur[cell] = type + 2001;
		blob.off[cell] = type + 2001;
		SceneryView.searched(cell);
		hero.sprite.turnTo(hero.pos, cell);
		CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 4);
		Sample.INSTANCE.play(Assets.Sounds.OPEN, 0.5f, 1.3f);

		float luck = SeshpdStory.intent == SeshpdStory.GREED ? 1.5f + SeshpdStory.progress() : 1f;
		luck *= Lighting.lootMult(cell);   // you find more where you can see
		if (d.loot == SceneryDefs.L_ROPE) {   //965: vines and webs always give a rope
			Item rope = new Junk.Rope();
			GLog.p("Você puxa " + d.name + " e trança uma " + rope.title() + ".");
			if (!rope.doPickUp(hero, hero.pos)) Dungeon.level.drop(rope, hero.pos).sprite.drop();
			return 1f;
		}
		//970: the pool is drunk, the keg poured, the cocoon cut open
		if (d.loot == SceneryDefs.L_WATER) {
			Thirst th = hero.buff(Thirst.class);
			if (th != null) th.quench(3 * Thirst.PER_SIP);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			GLog.p("Você bebe da poça de água. Gelada, com gosto de pedra. A sede passa.");
			return 1f;
		}
		if (d.loot == SceneryDefs.L_ALE) {
			Item beer = new Drinks.Beer();
			GLog.p("Você abre a torneira do barril e enche uma caneca: " + beer.title() + ".");
			if (!beer.doPickUp(hero, hero.pos)) Dungeon.level.drop(beer, hero.pos).sprite.drop();
			return 1f;
		}
		if (d.loot == SceneryDefs.L_COCOON && Random.Int(4) == 0) {
			int spot = -1;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
				int c = cell + n;
				if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) { spot = c; break; }
			}
			if (spot >= 0) {
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m = Dungeon.depth >= 11
						? new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner()
						: new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat();
				m.pos = spot;
				m.state = m.HUNTING;
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(m);
				GLog.n("Você corta o casulo e algo vivo pula lá de dentro!");
				return 1f;
			}
		}
		Item found = Pavor.active() && d.name.startsWith("o barril") && d.loot == SceneryDefs.L_FOOD && Random.Float() < 0.2f * luck
				? Food963.randomSpice() : loot(d.loot, luck);   //963: spices in barrels
		if (found == null) {
			GLog.i("Você vasculha " + d.name + ". Não encontrou nada.");
		} else {
			if (found instanceof Gold) found.quantity(Math.max(1, Math.round(found.quantity() * SeshpdStory.goldMult())));
			GLog.p("Você vasculha " + d.name + " e encontra: " + found.title() + ".");
			if (!found.doPickUp(hero, hero.pos)) Dungeon.level.drop(found, hero.pos).sprite.drop();
		}
		return SeshpdStory.intent == SeshpdStory.GREED ? 0.25f : 1f;
	}

	/** 952: Pavor larders - fresh food, a drink now and then, a treat */
	private static Item pavorFood() {
		switch (Random.chances(new float[]{4, 3, 1, 1})) {
			case 0: default: return Food963.randomProduce();   //963
			case 1: return Generator.random(Generator.Category.FOOD);
			case 2: return Random.Int(2) == 0 ? new Drinks.Beer() : new Drinks.Mead();
			case 3: return Random.Int(2) == 0 ? new Produce.Cookie() : new Produce.Bolacha();
		}
	}

	private static Item loot(int table, float luck) {
		// a real weapon or armor is a lottery ticket: about 1 in 100 (any tier, any level)
		if (Random.Float() < 0.01f * luck) {
			return Wear.damage(Generator.random(Random.Int(2) == 0 ? Generator.Category.WEAPON : Generator.Category.ARMOR));
		}
		// things to fix worn gear: whetstones among weapons and stones, polishing cream among crates and shelves
		if ((table == SceneryDefs.L_WEAPON || table == SceneryDefs.L_STONE) && Random.Float() < 0.05f * luck) return new WearFixer.Whetstone();
		if ((table == SceneryDefs.L_ANY || table == SceneryDefs.L_SHELF) && Random.Float() < 0.04f * luck) return new WearFixer.PolishCream();
		//960: healing - flasks and herb potions on shelves, tables and medical spots; junk in rubble, bones and nests
		if (Pavor.active()) {
			//966: a fishing net, now and then, among crates, shelves and cabinets
			if ((table == SceneryDefs.L_ANY || table == SceneryDefs.L_SHELF || table == SceneryDefs.L_CABINET) && Random.Float() < 0.025f * luck) return new Fishing.Net();
			if ((table == SceneryDefs.L_SHELF || table == SceneryDefs.L_POTION_FOOD || table == SceneryDefs.L_MED) && Random.Float() < 0.08f * luck) {
				switch (Random.chances(new float[]{4, 3, 1, 1})) {
					case 0: default: return new Oil.Empty();
					case 1: return new Healing960.RedPotion();
					case 2: return new Healing960.RedBluePotion();
					case 3: return new Healing960.YellowTonic();
				}
			}
			//966: lamp oil lives in barrels, crates, shelves and cabinets now (no more drops on the floor)
			if ((table == SceneryDefs.L_FOOD || table == SceneryDefs.L_ANY || table == SceneryDefs.L_SHELF || table == SceneryDefs.L_CABINET) && Random.Float() < 0.10f * luck) return new Oil.Drop();
			if ((table == SceneryDefs.L_ANY || table == SceneryDefs.L_BONES || table == SceneryDefs.L_STONE) && Random.Float() < 0.12f * luck) {
				return Random.Int(2) == 0 ? Healing960.randomJunk() : Junk.randomJunk(); //961: tralha too
			}
			//962: drinks in pantries and shelves, rosemary and chewing herbs in food spots
			if ((table == SceneryDefs.L_POTION_FOOD || table == SceneryDefs.L_FOOD || table == SceneryDefs.L_SHELF) && Random.Float() < 0.07f * luck) return Healing962.randomDrink();
			if ((table == SceneryDefs.L_FOOD || table == SceneryDefs.L_POTION_FOOD) && Random.Float() < 0.05f * luck) return Random.Int(2) == 0 ? new Healing962.Rosemary() : Healing962.randomChew();
		}
		//970: points of interest
		float q = Random.Float();
		switch (table) {
			case SceneryDefs.L_ORE:
				if (q < 0.30f * luck) return new Gold(Random.IntRange(10 + Dungeon.depth * 3, 25 + Dungeon.depth * 6));
				if (q < 0.42f * luck && Pavor.active()) return new Healing960.Flint();
				if (q < 0.52f * luck) return Generator.random(Generator.Category.STONE);
				break;
			case SceneryDefs.L_MINER:
				if (q < 0.45f * luck) {
					switch (Random.chances(new float[]{3, 3, 2, 2})) {
						case 0: default: return new com.shatteredpixel.shatteredpixeldungeon.items.Torch();
						case 1: return Pavor.active() ? new Junk.Rope() : new com.shatteredpixel.shatteredpixeldungeon.items.Torch();
						case 2: return Pavor.active() ? new Healing960.Flint() : new Gold(20 + Dungeon.depth * 4);
						case 3: return new Gold(Random.IntRange(15 + Dungeon.depth * 3, 30 + Dungeon.depth * 6));
					}
				}
				break;
			case SceneryDefs.L_COCOON:
				if (q < 0.30f * luck) return Generator.random();
				break;
			case SceneryDefs.L_BOMB:
				if (q < 0.40f * luck) return new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb();
				break;
			case SceneryDefs.L_TECH:
				if (q < 0.25f * luck && Pavor.active()) return Junk.randomJunk();
				if (q < 0.35f * luck && Pavor.active()) return new Oil.Drop();
				if (q < 0.42f * luck) return Generator.random(Generator.Category.STONE);
				break;
			case SceneryDefs.L_ARMOR:   // the gear you stopped seeing: real armour and weapons, worn
				if (q < 0.10f * luck) return Wear.damage(Generator.random(Generator.Category.ARMOR));
				if (q < 0.17f * luck) return Wear.damage(Generator.random(Generator.Category.WEAPON));
				if (q < 0.30f * luck && Pavor.active()) return Junk.randomJunk();
				break;
			case SceneryDefs.L_RARE:
				if (q < 0.06f * luck) return Generator.random(Generator.Category.RING);
				if (q < 0.10f * luck) return Generator.random(Generator.Category.WAND);
				if (q < 0.35f * luck) return new Gold(Random.IntRange(30 + Dungeon.depth * 5, 60 + Dungeon.depth * 8));
				break;
			case SceneryDefs.L_KEYS:
				if (q < 0.30f * luck) return new Gold(Random.IntRange(10 + Dungeon.depth * 3, 25 + Dungeon.depth * 5));
				if (q < 0.40f * luck && Pavor.active()) return Junk.randomJunk();
				break;
		}
		float r = Random.Float();
		switch (table) {
			case SceneryDefs.L_FOOD:        if (r < 0.25f * luck) return Pavor.active() ? pavorFood() : Generator.random(Generator.Category.FOOD); break;
			case SceneryDefs.L_ANY:         if (r < 0.15f * luck) return Generator.random(); break;
			case SceneryDefs.L_WEAPON:      if (r < 0.20f * luck) return Generator.random(Generator.Category.MISSILE); break;
			case SceneryDefs.L_STONE:       if (r < 0.05f * luck) return Generator.random(Generator.Category.WAND);
			                                if (r < 0.22f * luck) return Generator.random(Generator.Category.STONE); break;
			case SceneryDefs.L_SCROLL:      if (r < 0.20f * luck) return Generator.random(Generator.Category.SCROLL); break;
			case SceneryDefs.L_POTION_FOOD: if (r < 0.18f * luck) return Generator.random(Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.FOOD); break;
			case SceneryDefs.L_SHELF:       if (r < 0.15f * luck) return Generator.random(Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL); break;
			case SceneryDefs.L_MED:         if (r < 0.20f * luck && Pavor.active()) return Pavor.randomMedical(); break;
			case SceneryDefs.L_BONES:       if (r < 0.15f * luck) return Generator.random(); break;
			//965: urns hold coins (and now and then a runestone), jugs and pots hold drinks, cabinets a bit of everything
			case SceneryDefs.L_URN:         if (r < 0.35f * luck) return new Gold(Random.IntRange(8 + Dungeon.depth * 3, 20 + Dungeon.depth * 6));
			                                if (r < 0.40f * luck) return Generator.random(Generator.Category.STONE); break;
			case SceneryDefs.L_DRINK:       if (r < 0.15f * luck) return new Drinks.Water();
			                                if (r < 0.30f * luck && Pavor.active()) return Healing962.randomDrink(); break;
			case SceneryDefs.L_CABINET:     if (r < 0.10f * luck && Pavor.active()) return Junk.randomJunk();
			                                if (r < 0.20f * luck) return Pavor.active() ? pavorFood() : Generator.random(Generator.Category.FOOD);
			                                if (r < 0.28f * luck) return Generator.random(Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL); break;
		}
		if (Random.Float() < 0.15f * luck) return new Gold(Random.IntRange(5 + Dungeon.depth * 2, 15 + Dungeon.depth * 5));
		if (Pavor.active() && Random.Float() < 0.06f * luck) return Pavor.randomMedical();
		return null;
	}
}
