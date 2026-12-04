/*
 * seshpd - in-game seed finder.
 * Based on the logic of shpd-seed-finder by Alessio Marotta (GPLv3),
 * rewritten to run inside the game instead of replacing it.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.utils.Random;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SeedFinder {

	public static final int MAX_FLOORS = 24;

	/** One item found while simulating a seed. */
	public static class Found {
		public final int depth;
		public final Item item;
		public final String where; // null for items lying on the floor

		Found(int depth, Item item, String where) {
			this.depth = depth;
			this.item = item;
			this.where = where;
		}
	}

	// ---- simulation session: saves and restores the global state we touch ----

	private static boolean active = false;
	private static long savedSeed;
	private static String savedSeedText;
	private static boolean savedDaily, savedDailyReplay;
	private static HeroClass savedClass;

	public static void begin() {
		if (active) return;
		active = true;
		savedSeed = Dungeon.seed;
		savedSeedText = Dungeon.customSeedText;
		savedDaily = Dungeon.daily;
		savedDailyReplay = Dungeon.dailyReplay;
		savedClass = GamesInProgress.selectedClass;
		Catalog.seshpdSuppress = true;
		Dungeon.daily = Dungeon.dailyReplay = false;
	}

	public static void end() {
		if (!active) return;
		active = false;
		Dungeon.seed = savedSeed;
		Dungeon.customSeedText = savedSeedText;
		Dungeon.daily = savedDaily;
		Dungeon.dailyReplay = savedDailyReplay;
		GamesInProgress.selectedClass = savedClass;
		Dungeon.level = null;
		Dungeon.hero = null;
		Actor.clear();
		Random.resetGenerators();
		Catalog.seshpdSuppress = false;
	}

	// ---- seed simulation ----

	private static boolean ghostSeen, wandmakerSeen, impSeen, smithSeen;

	private static void initRun(long seed) {
		Dungeon.seed = seed;
		Dungeon.customSeedText = DungeonSeed.convertToCode(seed);
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.init();
		ghostSeen = wandmakerSeen = impSeen = smithSeen = false;
	}

	/** Generates the next floor and returns everything worth listing on it. */
	private static List<Found> nextFloor() {
		int depth = Dungeon.depth;
		Level level = Dungeon.newLevel();
		ArrayList<Found> out = new ArrayList<>();

		for (Heap h : level.heaps.valueList()) {
			String where = null;
			switch (h.type) {
				case FOR_SALE:      where = "loja"; break;
				case CHEST:         where = "baú"; break;
				case LOCKED_CHEST:  where = "baú trancado"; break;
				case CRYSTAL_CHEST: where = "baú de cristal"; break;
				case TOMB:          where = "túmulo"; break;
				case SKELETON:      where = "esqueleto"; break;
				case REMAINS:       where = "restos"; break;
				default: break;
			}
			for (Item i : h.items) out.add(new Found(depth, i, where));
		}

		for (Mob m : level.mobs) {
			if (m instanceof ArmoredStatue) {
				out.add(new Found(depth, ((ArmoredStatue) m).armor(), "estátua"));
				out.add(new Found(depth, ((ArmoredStatue) m).weapon(), "estátua"));
			} else if (m instanceof Statue) {
				out.add(new Found(depth, ((Statue) m).weapon(), "estátua"));
			} else if (m instanceof Mimic && ((Mimic) m).items != null) {
				String where = m instanceof GoldenMimic ? "mímico dourado"
						: m instanceof CrystalMimic ? "mímico de cristal" : "mímico";
				for (Item i : ((Mimic) m).items) out.add(new Found(depth, i, where));
			}
		}

		if (!ghostSeen && Ghost.Quest.armor != null) {
			ghostSeen = true;
			out.add(new Found(depth, Ghost.Quest.armor, "recompensa do Fantasma"));
			out.add(new Found(depth, Ghost.Quest.weapon, "recompensa do Fantasma"));
		}
		if (!wandmakerSeen && Wandmaker.Quest.wand1 != null) {
			wandmakerSeen = true;
			out.add(new Found(depth, Wandmaker.Quest.wand1, "recompensa do Wandmaker"));
			out.add(new Found(depth, Wandmaker.Quest.wand2, "recompensa do Wandmaker"));
		}
		//954: the blacksmith's rewards and the job he recommends
		if (!smithSeen && com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.smithRewards != null
				&& com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.Type() != 0) {
			smithSeen = true;
			String where = "Ferreiro (missão recomendada: "
					+ com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.typeName(
							com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.Type()) + ")";
			for (Item i : com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.smithRewards) {
				out.add(new Found(depth, i, where));
			}
		}
		if (!impSeen && Imp.Quest.reward != null) {
			impSeen = true;
			out.add(new Found(depth, Imp.Quest.reward, "recompensa do Imp"));
		}

		ArrayList<Found> clean = new ArrayList<>();
		for (Found f : out) {
			if (f.item == null) continue;
			if (f.item instanceof Gold || f.item instanceof Dewdrop
					|| f.item instanceof Key || f.item instanceof EnergyCrystal) continue;
			f.item.identify(false);
			clean.add(f);
		}

		Dungeon.depth++;
		return clean;
	}

	/** Lower-case and strip accents, so "pocao" matches "Poção". */
	public static String normalize(String s) {
		String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return n.toLowerCase(Locale.ROOT).trim();
	}

	public static List<String> parseQueries(String text) {
		ArrayList<String> q = new ArrayList<>();
		if (text == null) return q;
		for (String line : text.split("[\\n,;]")) {
			String n = normalize(line);
			if (!n.isEmpty()) q.add(n);
		}
		return q;
	}

	/** True when the seed has the requested items within the given floors. Must run between begin()/end(). */
	public static boolean test(long seed, int floors, List<String> queries, boolean needAll) {
		initRun(seed);
		boolean[] found = new boolean[queries.size()];
		int remaining = queries.size();

		for (int d = 0; d < floors; d++) {
			for (Found f : nextFloor()) {
				String name = normalize(f.item.title());
				for (int q = 0; q < queries.size(); q++) {
					if (!found[q] && name.contains(queries.get(q))) {
						found[q] = true;
						remaining--;
						if (!needAll) return true;
					}
				}
			}
			if (remaining == 0) return true;
		}
		return false;
	}

	/** Human readable list of the items of a seed, floor by floor. Must run between begin()/end(). */
	public static String describe(long seed, int floors) {
		initRun(seed);
		StringBuilder sb = new StringBuilder();

		for (int d = 0; d < floors; d++) {
			int depth = Dungeon.depth;
			List<Found> items = nextFloor();

			ArrayList<String> scrolls = new ArrayList<>(), potions = new ArrayList<>(),
					equip = new ArrayList<>(), rings = new ArrayList<>(), artifacts = new ArrayList<>(),
					wands = new ArrayList<>(), others = new ArrayList<>();

			for (Found f : items) {
				Item i = f.item;
				String line = "- " + i.title() + (f.where != null ? " _(" + f.where + ")_" : "");
				if (i instanceof Scroll) scrolls.add(line);
				else if (i instanceof Potion) potions.add(line);
				else if ((i instanceof Weapon && !(i instanceof MissileWeapon)) || i instanceof Armor) equip.add(line);
				else if (i instanceof Ring) rings.add(line);
				else if (i instanceof Artifact) artifacts.add(line);
				else if (i instanceof Wand) wands.add(line);
				else others.add(line);
			}

			sb.append("_--- Andar ").append(depth).append(" ---_\n");
			section(sb, "Equipamentos", equip);
			section(sb, "Anéis", rings);
			section(sb, "Artefatos", artifacts);
			section(sb, "Varinhas", wands);
			section(sb, "Pergaminhos", scrolls);
			section(sb, "Poções", potions);
			section(sb, "Outros", others);
			sb.append("\n");
		}
		return sb.toString();
	}

	private static void section(StringBuilder sb, String title, List<String> lines) {
		if (lines.isEmpty()) return;
		sb.append(title).append(":\n");
		for (String l : lines) sb.append(l).append("\n");
	}

	/** Seeds the user can type in the game are 0 .. TOTAL_SEEDS-1. */
	public static long randomStart() {
		return (long) (java.lang.Math.random() * DungeonSeed.TOTAL_SEEDS);
	}

	public static long next(long seed) {
		seed++;
		return seed >= DungeonSeed.TOTAL_SEEDS ? 0 : seed;
	}

	/** Report a crash in a simulated seed without killing the app. */
	static void report(Throwable t) {
		ShatteredPixelDungeon.reportException(t);
	}
}
