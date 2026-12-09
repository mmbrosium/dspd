/*
 * seshpd - Pavor e Inanição: effects of the 24 "old keepsakes" (lembranças antigas).
 * Each hook is a small multiplier or check called from the game's own code (marked //seshpd there).
 * Values come from SESHPD_DESAFIO_PAVOR.md and can be tuned here.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SeshpdStory.CHILDHOOD;
import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SeshpdStory.FAMILY;
import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SeshpdStory.FRIENDS;
import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SeshpdStory.TREASURE;
import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SeshpdStory.has;

public class Keepsakes {

	/** ring of energy +0 / ring of sharpshooting +0 equivalents */
	public static final float ENERGY0 = 1.175f;
	public static final float SHARP0 = 1.2f;

	// ------------------------------------------------------------ accuracy / attack speed

	public static float accuracyMult(Hero h, KindOfWeapon wep) {
		float m = 1f;
		boolean ranged = wep instanceof MissileWeapon;
		if (ranged && has(FAMILY, HeroClass.HUNTRESS)) m *= 1.05f;   // aljava de couro
		if (!ranged && has(FAMILY, HeroClass.DUELIST)) m *= 1.05f;   // luvas finas de couro
		return m;
	}

	public static int adjacentEnemies(Hero h) {
		int n = 0;
		for (int off : PathFinder.NEIGHBOURS8) {
			Char c = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(h.pos + off);
			if (c != null && c.alignment == Char.Alignment.ENEMY && c.isAlive()) n++;
		}
		return n;
	}

	/** multiplier on attack delay (lower = faster) */
	public static float attackDelayMult(Hero h) {
		float m = 1f;
		if (has(CHILDHOOD, HeroClass.WARRIOR)) {               // espada de madeira: agitado/ansioso/frenético
			int n = adjacentEnemies(h);
			float bonus = n >= 4 ? 0.15f : n == 3 ? 0.10f : n == 2 ? 0.05f : 0f;
			m /= 1f + bonus;
		}
		if (has(CHILDHOOD, HeroClass.HUNTRESS)) {              // pena de rapina: arco e besta
			Item thrown = h.belongings.thrownWeapon;
			boolean bow = thrown instanceof SpiritBow.SpiritArrow
					|| (thrown instanceof Dart && h.belongings.weapon() instanceof Crossbow);
			if (bow) m *= 0.75f;
		}
		return m;
	}

	// ------------------------------------------------------------ damage on hit

	public static int onAttack(Hero h, Char enemy, int damage) {
		if (!Pavor.active()) return damage; //966 vanilla gate
		Moodles.onHeroAttack(h);
		if (!(enemy instanceof Mob)) return damage;
		Mob mob = (Mob) enemy;
		if (mob.surprisedBy(h)) damage = Math.round(damage * SeshpdStory.surpriseMult());
		if (has(FRIENDS, HeroClass.ROGUE) && (mob.state == mob.SLEEPING || mob.state == mob.WANDERING)) {
			damage = Math.round(damage * 1.25f);                 // polimento de lâmina
		}
		if (has(TREASURE, HeroClass.ROGUE) && Random.Int(4) == 0 && damage > 0) {   // rubi rachado
			if (!enemy.isImmune(Poison.class)) {
				Buff.affect(enemy, Poison.class).set(2 + Dungeon.scalingDepth() / 3f);
			} else {
				Buff.affect(enemy, Corrosion.class).set(2f, 1 + Dungeon.scalingDepth() / 5);
			}
		}
		return damage;
	}

	// ------------------------------------------------------------ recharge, hunger, durability

	public static float wandRecharge() { return has(FAMILY, HeroClass.MAGE) ? ENERGY0 : 1f; }
	public static float artifactRecharge() { return has(FRIENDS, HeroClass.MAGE) ? ENERGY0 : 1f; }
	public static float tomeRecharge() { return has(FAMILY, HeroClass.CLERIC) ? ENERGY0 : 1f; }
	public static float hungerDelay() { return has(FRIENDS, HeroClass.WARRIOR) ? 2f : 1f; }
	public static float thrownDurability() { return has(FRIENDS, HeroClass.HUNTRESS) ? SHARP0 : 1f; }

	// ------------------------------------------------------------ buff durations

	/** set while a potion is being drunk / a cleric spell is being cast */
	public static boolean drinking = false, casting = false;

	/** adjusts the duration of a timed buff being given to the hero */
	public static float buffDuration(Char target, FlavourBuff buff, float duration) {
		if (!(target instanceof Hero)) return duration;
		if (buff.type == Buff.buffType.NEGATIVE && has(FRIENDS, HeroClass.DUELIST)) {   // pano reforçado
			return Math.max(0.5f, duration - 2f);
		}
		if (buff.type == Buff.buffType.POSITIVE) {
			if (drinking && has(FRIENDS, HeroClass.CLERIC)) duration *= 1.5f;           // folhas de chá
			if (casting && has(TREASURE, HeroClass.CLERIC)) duration += 5f;             // terço partido
		}
		return duration;
	}

	// ------------------------------------------------------------ scrolls, traps, drops, water, armour

	/** folha rabiscada: after a scroll is read, maybe give it back */
	public static void onScrollRead(Scroll scroll) {
		if (!has(CHILDHOOD, HeroClass.MAGE) || scroll == null) return;
		float chance = (scroll instanceof ScrollOfUpgrade || scroll instanceof ScrollOfTransmutation) ? 0.02f : 0.05f;
		if (Random.Float() < chance) {
			Item copy = Reflection.newInstance(scroll.getClass());
			if (copy != null && copy.collect()) GLog.p("Os rabiscos da folha... o pergaminho não se desfez!");
		}
	}

	/** arame torto: chance for a trap not to go off under the hero */
	public static boolean trapFizzles(int pos) {
		if (!has(CHILDHOOD, HeroClass.ROGUE) || Dungeon.hero == null || Dungeon.hero.pos != pos) return false;
		if (Random.Float() < 0.15f) {
			GLog.p("Você trava o mecanismo com o arame torto. A armadilha não dispara.");
			return true;
		}
		return false;
	}

	/** moeda antiga: enemies may drop gold or energy */
	public static void onMobDeath(Mob mob) {
		if (!has(CHILDHOOD, HeroClass.DUELIST) || mob.alignment != Char.Alignment.ENEMY) return;
		if (Random.Float() >= 0.05f) return;
		Item drop = Random.Int(2) == 0 ? new Gold().quantity(Random.IntRange(10, 20 + 5 * Dungeon.depth))
				: new EnergyCrystal().quantity(Random.IntRange(1, 3));
		Dungeon.level.drop(drop, mob.pos).sprite.drop();
	}

	/** linha de costura: fountain water is clean */
	public static boolean cleanWater() { return has(TREASURE, HeroClass.HUNTRESS); }

	/** óleo de manutenção: no armour penalties */
	public static boolean noArmorPenalty() { return has(TREASURE, HeroClass.DUELIST); }

	/** bainha sem alça / página arrancada */
	public static boolean doubleEnchant() { return has(TREASURE, HeroClass.WARRIOR); }
	public static boolean doubleGlyph() { return has(TREASURE, HeroClass.MAGE); }

	/** flor seca: chance for each seed put in the pot to be kept: 15%, then 7%, then 3% */
	public static int seedsSaved(int seeds) {
		if (!has(CHILDHOOD, HeroClass.CLERIC)) return 0;
		float[] chances = {0.15f, 0.07f, 0.03f};
		int saved = 0;
		for (int i = 0; i < seeds && saved < chances.length; i++) {
			if (Random.Float() < chances[saved]) saved++;
		}
		return saved;
	}
}
