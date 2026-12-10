/*
 * seshpd - Pavor e Inanição: what each enemy can cause when it hits the hero (SESHPD_INIMIGOS.xlsx).
 * Effects are not on every hit: ~1 in 4 for common ones, ~1 in 8 for strong ones (laceration, dread),
 * and only one effect per hit. Effects the game already gives (e.g. caustic slime ooze) are left alone.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.HashMap;

public class PavorEffects {

	enum E { BLEED, LACERATION, INFECTION, INFECTION_GRAVE, POISON, CRIPPLE, HURT, NAUSEA, DREAD, BLIND, SHOCK, ROOTS, CORROSION, ARM, LEG }

	private static final HashMap<String, E[]> TABLE = new HashMap<>();
	private static void put(String cls, E... effects) { TABLE.put(cls, effects); }

	static {
		// esgoto
		put("Rat", E.INFECTION);
		put("Albino", E.BLEED);
		put("Snake", E.POISON);
		put("Gnoll", E.BLEED);
		put("GnollExile", E.HURT);
		put("Swarm", E.INFECTION);
		put("Crab", E.CRIPPLE, E.LEG);
		put("HermitCrab", E.CRIPPLE, E.HURT, E.LEG);
		put("Slime", E.CORROSION);
		put("FetidRat", E.NAUSEA, E.INFECTION);
		put("GnollTrickster", E.POISON);
		put("GreatCrab", E.CRIPPLE, E.HURT, E.LEG);
		// prisão
		put("Skeleton", E.HURT, E.ARM);
		put("NecroSkeleton", E.HURT);
		put("Thief", E.BLEED);
		put("Bandit", E.BLEED, E.BLIND);
		put("DM100", E.SHOCK);
		put("Guard", E.CRIPPLE, E.LEG);
		put("RotLasher", E.ROOTS, E.POISON);
		// cavernas
		put("Bat", E.BLEED, E.INFECTION);
		put("Brute", E.BLEED, E.CRIPPLE, E.ARM);
		put("ArmoredBrute", E.HURT, E.CRIPPLE, E.ARM, E.LEG);
		put("Spinner", E.POISON);
		put("DM200", E.HURT, E.ARM);
		put("CrystalWisp", E.BLIND);
		put("CrystalGuardian", E.HURT, E.ARM);
		put("GnollGuard", E.BLEED);
		put("GnollSapper", E.HURT);
		put("FungalSpinner", E.INFECTION);
		put("FungalSentry", E.INFECTION);
		// cidade
		put("Ghoul", E.INFECTION_GRAVE);
		put("Monk", E.HURT, E.ARM);
		put("Senior", E.HURT, E.ARM);
		put("Golem", E.HURT, E.CRIPPLE, E.ARM, E.LEG);
		// salões
		put("Succubus", E.INFECTION);
		put("Scorpio", E.CRIPPLE, E.POISON, E.LEG);
		put("RipperDemon", E.LACERATION);
		// qualquer andar
		put("Piranha", E.LACERATION);
		put("PhantomPiranha", E.LACERATION);
		put("Bee", E.POISON);
		put("Mimic", E.HURT);
		put("GoldenMimic", E.HURT);
		put("CrystalMimic", E.BLEED);
		put("EbonyMimic", E.DREAD);
		put("Statue", E.HURT, E.ARM);
		put("ArmoredStatue", E.HURT, E.CRIPPLE, E.ARM, E.LEG);
		put("Wraith", E.DREAD);
		put("TormentedSpirit", E.DREAD);
	}

	/** 953: does this enemy cause any of these effects? (fear of cuts) */
	static boolean causes(Char enemy, E... effects) {
		E[] list = TABLE.get(enemy.getClass().getSimpleName());
		if (list == null) return false;
		for (E a : list) for (E b : effects) if (a == b) return true;
		return false;
	}

	private static boolean strong(E e) {
		return e == E.LACERATION || e == E.DREAD || e == E.INFECTION_GRAVE || e == E.ARM || e == E.LEG;
	}

	private static float lastEffect = -100f;

	/** called from Hero.defenseProc when an enemy lands a hit */
	public static void onHeroHit(Hero hero, Char enemy, int damage) {
		if (!Pavor.active() || enemy == null || damage <= 0 || !hero.isAlive() || Cheats.invulnerable(hero)) return;   //968: no wounds while invulnerable
		Mind.onHeroHit(hero, enemy, damage);   //953: sanity
		E[] list = TABLE.get(enemy.getClass().getSimpleName());
		if (list == null) return;
		E e = list[Random.Int(list.length)];
		//960: much rarer (the user felt it happened all the time): 1 in 10 (strong 1 in 20), only for a real hit
		//     (at least 10% of max HP, or half chance), and never twice within 15 turns
		float chance = strong(e) ? 1 / 20f : 1 / 10f;
		if (damage < hero.HT / 10) chance /= 2f;
		float now = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.now();
		if (now - lastEffect < 15f && now >= lastEffect) return;
		if (Random.Float() >= chance) return;
		lastEffect = now;
		apply(hero, e);
	}

	private static final String[] LABEL = {"Sangrando!", "Corte fundo!", "Infecção!", "Infecção grave!", "Veneno!",
			"Aleijado!", "Machucado!", "Enjoo!", "Pavor!", "Cego!", "Choque!", "Preso!", "Corrosão!", "Braço!", "Perna!"};

	/** a short label over the hero and a little burst, so the player sees what the hit did */
	private static void show(Hero hero, E e) {
		if (hero.sprite == null || !hero.sprite.visible) return;
		hero.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEGATIVE, LABEL[e.ordinal()]);
		com.watabou.noosa.particles.Emitter em = hero.sprite.emitter();
		switch (e) {
			case BLEED: case LACERATION:
				em.burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle.BURST, e == E.LACERATION ? 12 : 6); break;
			case INFECTION: case INFECTION_GRAVE: case POISON:
				em.burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle.SPLASH, 6); break;
			case DREAD: case NAUSEA:
				em.burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.UP, 6); break;
			case SHOCK:
				em.burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 6); break;
			default:
				em.burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.DUST), 4);
		}
	}

	private static void apply(Hero hero, E e) {
		show(hero, e);
		float depthScale = 1 + Dungeon.scalingDepth() / 5f;
		switch (e) {
			case BLEED:
				Buff.affect(hero, Bleeding.class).set(2 + depthScale);
				GLog.w("Você está sangrando.");
				break;
			case LACERATION:
				if (hero.isImmune(Wounds.Laceration.class)) { GLog.i("A lâmina raspa nas placas e não entra."); break; }
				Buff.affect(hero, Wounds.Laceration.class);
				GLog.n("Um corte fundo! Você precisa costurar isso.");
				break;
			case INFECTION:
			case INFECTION_GRAVE:
				if (hero.buff(Wounds.Parasites.class) != null) break;
				Wounds.Infection inf = Buff.affect(hero, Wounds.Infection.class);
				if (e == E.INFECTION_GRAVE) inf.grave = true;
				GLog.w(e == E.INFECTION_GRAVE ? "A mordida infeccionou feio." : "A ferida está suja: infecção.");
				break;
			case POISON:
				Buff.affect(hero, Poison.class).set(2 + depthScale);
				break;
			case CRIPPLE:
				Buff.prolong(hero, Cripple.class, Cripple.DURATION / 2f);
				break;
			case HURT:
				Buff.prolong(hero, Wounds.Hurt.class, Wounds.Hurt.DURATION);
				GLog.w("Esse golpe doeu: você está machucado.");
				break;
			case NAUSEA:
				Buff.prolong(hero, Wounds.Nausea.class, Wounds.Nausea.DURATION);
				GLog.w("O fedor te deixa enjoado.");
				break;
			case DREAD:
				Buff.prolong(hero, Wounds.Dread.class, Wounds.Dread.DURATION);
				GLog.w("Um pavor gelado toma conta de você.");
				break;
			case BLIND:
				Buff.prolong(hero, Blindness.class, 2f);
				break;
			case SHOCK:
				Buff.prolong(hero, Paralysis.class, 1f);
				break;
			case ROOTS:
				Buff.prolong(hero, Roots.class, 2f);
				break;
			case ARM:
				Limbs.hurtArm(hero);
				break;
			case LEG:
				Limbs.hurtLeg(hero);
				break;
			case CORROSION:
				Buff.affect(hero, Corrosion.class).set(2f, 1 + Dungeon.scalingDepth() / 4);
				break;
		}
	}
}
