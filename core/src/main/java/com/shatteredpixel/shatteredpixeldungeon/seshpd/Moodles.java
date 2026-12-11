/*
 * seshpd - Pavor e Inanição moodles: Tiredness (Com sono / Cansado / Exausto) and Panic (Pânico / Estressado / Surtado).
 * Spec: SESHPD_DESAFIO_PAVOR.md sections 8 and 9.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public class Moodles {

	// ================================================================ Tiredness

	public static class Tiredness extends Buff {
		public static final float STEP = 1000f;
		/** resting recovers this much per turn, until safe-room beds exist */
		public static final float REST_RECOVERY = 4f;

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		public float points = 0;
		private int lastLevel = 0;

		public int level() {
			return (int) Math.min(3, points / STEP);
		}

		@Override
		public boolean act() {
			if (!Pavor.active()) { detach(); return true; }
			if (target.isAlive() && target instanceof Hero && !Pavor.isSafeFloor() && !Dungeon.level.locked) {
				Hero h = (Hero) target;
				if (h.resting) {
					points = Math.max(0, points - REST_RECOVERY);
				} else {
					float add = 1f;
					Hunger hu = h.buff(Hunger.class);
					if (hu != null) add += hu.isStarving() ? 1f : hu.hunger() >= Hunger.HUNGRY ? 0.5f : 0f;
					Thirst th = h.buff(Thirst.class);
					if (th != null) add += th.isParched() ? 1f : th.isThirsty() ? 0.5f : 0f;
					add += Weight.tiredAdd(h); //961: overloaded
					points += add;
				}
				int lv = level();
				if (lv > lastLevel) {
					GLog.w(lv == 1 ? "Você está com sono." : lv == 2 ? "Você está cansado." : "Você está exausto!");
					if (lv == 1) GLog.i("Segure o botão de esperar, sem inimigos à vista, para dormir ali mesmo.");   //971
				}
				lastLevel = lv;
			}
			spend(TICK);
			return true;
		}

		public void onAttack() { points += 0.2f; }

		public void sleep() {
			points = 0;
			lastLevel = 0;
			BuffIndicator.refreshHero();
		}

		@Override
		public int icon() { return level() == 0 ? BuffIndicator.NONE : BuffIndicator.DROWSY; }

		@Override
		public void tintIcon(Image icon) {
			int lv = level();
			if (lv == 1) icon.hardlight(0.8f, 0.8f, 1f);
			else if (lv == 2) icon.hardlight(0.6f, 0.6f, 1f);
			else icon.hardlight(0.5f, 0.3f, 0.9f);
		}

		@Override
		public String iconTextDisplay() { return Integer.toString((int) (points % STEP / 10)); }

		@Override
		public String name() {
			int lv = level();
			return lv == 1 ? "Com sono" : lv == 2 ? "Cansado" : "Exausto";
		}

		@Override
		public String desc() {
			int lv = level();
			int dmg = lv == 1 ? 40 : lv == 2 ? 60 : 80;
			int eva = lv == 1 ? 15 : lv == 2 ? 30 : 60;
			int left = Math.round(100f * (points - lv * STEP) / STEP);
			return "O corpo pesa. Seu dano cai _" + dmg + "%_ e sua esquiva cai _" + eva + "%_.\n\n"
					+ "Cansa mais com fome, com sede, com peso demais e lutando. "
					+ "Para passar (" + Math.max(0, left) + "% acima deste nível):\n"
					+ "_- Dormir:_ segure o botão de esperar sem inimigos à vista. Você dorme ali mesmo até descansar "
					+ "(na grama dorme melhor, na água pior).\n"
					+ "_- Cama do quarto seguro:_ tira todo o cansaço de uma vez.\n"
					+ "_- Fogueira_ e _tônico amarelo_ também ajudam.";
		}

		public float damageMult() {
			int lv = level();
			return lv == 0 ? 1f : lv == 1 ? 0.6f : lv == 2 ? 0.4f : 0.2f;
		}

		public float evasionMult() {
			int lv = level();
			return lv == 0 ? 1f : lv == 1 ? 0.85f : lv == 2 ? 0.7f : 0.4f;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("points", points);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			points = bundle.getFloat("points");
			lastLevel = level();
		}
	}

	// ================================================================ Panic

	public static class Panic extends Buff {
		{
			type = buffType.NEUTRAL;   //no potion or cleanse removes panic, only a new room
			revivePersists = true;
		}

		public int level = 0;            // 0 none, 1 pânico, 2 estressado, 3 surtado
		private int roomId = -1;         // room where the panic started
		private final java.util.HashMap<String, Integer> kills = new java.util.HashMap<>();

		@Override
		public boolean act() {
			if (!Pavor.active()) { detach(); return true; }
			if (target instanceof Hero && target.isAlive()) update((Hero) target);
			if (target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) { Scenery.checkRoom((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target); SafeRoom.check((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target); Campfire.tick((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target); }
			spend(TICK);
			return true;
		}

		private static int roomOf(int pos) {
			if (!(Dungeon.level instanceof RegularLevel)) return -1;
			Room r = ((RegularLevel) Dungeon.level).room(pos);
			return r == null ? -1 : System.identityHashCode(r);
		}

		boolean fears(Char c) {
			if (!(c instanceof Mob) || c.alignment != Char.Alignment.ENEMY || !c.isAlive()) return false;
			Integer k = kills.get(c.getClass().getSimpleName());
			return k == null || k < 5;
		}

		void update(Hero h) {
			if (SeshpdStory.has(SeshpdStory.CHILDHOOD, HeroClass.WARRIOR)) { level = 0; return; }   // espada de madeira
			if (com.shatteredpixel.shatteredpixeldungeon.items.armor.SeshpdArmorPerks.noPanic(h)) { level = 0; return; }   // escamas de dragão
			int n = 0;
			// an ambush while standing in a doorway does not count
			if (Dungeon.level.map[h.pos] != Terrain.OPEN_DOOR && Dungeon.level.map[h.pos] != Terrain.DOOR) {
				for (int off : PathFinder.NEIGHBOURS8) {
					Char c = Actor.findChar(h.pos + off);
					if (c != null && fears(c)) n++;
				}
			}
			int want = n >= 4 ? 3 : n == 3 ? 2 : n == 2 ? 1 : 0;
			int room = roomOf(h.pos);
			if (want > level) {
				level = want;
				roomId = room;
				GLog.n(level == 1 ? "Cercado! O pânico toma conta." : level == 2 ? "Você está estressado!" : "Você surtou!");
				BuffIndicator.refreshHero();
			} else if (level > 0 && n < 2 && room != -1 && room != roomId) {
				level = 0;     // only a new room calms you down
				GLog.p("Você respira fundo. O pânico passou.");
				BuffIndicator.refreshHero();
			}
		}

		public void onKill(Mob mob) {
			String k = mob.getClass().getSimpleName();
			int v = kills.containsKey(k) ? kills.get(k) + 1 : 1;
			kills.put(k, v);
			if (v == 5) GLog.p("Você não tem mais medo de " + mob.name() + ".");
		}

		public float mult() {
			return level == 0 ? 1f : level == 1 ? 0.8f : level == 2 ? 0.6f : 0.4f;
		}

		@Override
		public int icon() { return level == 0 ? BuffIndicator.NONE : BuffIndicator.TERROR; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(1f, 0.4f - 0.1f * level, 0.2f); }

		@Override
		public String name() { return level == 1 ? "Pânico" : level == 2 ? "Estressado" : "Surtado"; }

		@Override
		public String desc() {
			int p = level == 1 ? 20 : level == 2 ? 40 : 60;
			return "Inimigos demais ao seu redor. Precisão e dano caem _" + p + "%_.\n\n"
					+ "Só passa quando você entra numa _sala nova_. Depois de derrotar 5 de um mesmo tipo de inimigo, "
					+ "ele não te assusta mais.";
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("level", level);
			bundle.put("room", roomId);
			String[] names = kills.keySet().toArray(new String[0]);
			int[] counts = new int[names.length];
			for (int i = 0; i < names.length; i++) counts[i] = kills.get(names[i]);
			bundle.put("killNames", names);
			bundle.put("killCounts", counts);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			level = bundle.getInt("level");
			roomId = bundle.getInt("room");
			if (bundle.contains("killNames")) {
				String[] names = bundle.getStringArray("killNames");
				int[] counts = bundle.getIntArray("killCounts");
				for (int i = 0; i < names.length; i++) kills.put(names[i], counts[i]);
			}
		}
	}

	// ================================================================ hooks

	public static float damageMult(Hero h) {
		float m = 1f;
		Tiredness t = h.buff(Tiredness.class);
		if (t != null) m *= t.damageMult();
		Panic p = h.buff(Panic.class);
		if (p != null) m *= p.mult();
		return m;
	}

	public static float accuracyMult(Hero h) {
		Panic p = h.buff(Panic.class);
		return p == null ? 1f : p.mult();
	}

	public static float evasionMult(Hero h) {
		Tiredness t = h.buff(Tiredness.class);
		return t == null ? 1f : t.evasionMult();
	}

	public static void onHeroAttack(Hero h) {
		Tiredness t = h.buff(Tiredness.class);
		if (t != null) t.onAttack();
	}

	public static void onMobKilled(Mob mob) {
		if (Dungeon.hero == null) return;
		Panic p = Dungeon.hero.buff(Panic.class);
		if (p != null) p.onKill(mob);
		Mind.onMobKilled(mob);   //953
	}
}
