/*
 * seshpd - Pavor e Inanição (Dread and Starvation) challenge: shared helpers.
 * Spec: SESHPD_DESAFIO_PAVOR.md
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class Pavor {

	/** a random treatment item for floor drops */
	public static com.shatteredpixel.shatteredpixeldungeon.items.Item randomMedical() {
		switch (com.watabou.utils.Random.chances(new float[]{4, 3, 3, 2, 1, 4})) {
			case 5: return Herb.randomHerb();   //952
			case 0: default: return new Bandage();
			case 1: return new Alcohol();
			case 2: return new TornCloth().quantity(2);
			case 3: return new Splint();
			case 4: return new SewingKit();
		}
	}

	/** what a shop sells */
	public static java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> shopMedical() {
		java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> out = new java.util.ArrayList<>();
		out.add(new Bandage().quantity(2));
		out.add(new Alcohol());
		out.add(new SewingKit());
		out.add(new Splint());
		return out;
	}

	public static boolean active() {
		return Dungeon.isChallenged(Challenges.PAVOR);
	}

	/** floors where nothing happens (the floor 0 intro, later) */
	public static boolean isSafeFloor() {
		return Dungeon.depth == 0 || Dungeon.branch == IntroLevel.BRANCH || TestLevel.on();
	}

	/** gives the hero the challenge's buffs; called with Hunger in Hero.live() */
	public static void live(Hero hero) {
		if (active()) {
			Buff.affect(hero, Thirst.class);
			Buff.affect(hero, Moodles.Tiredness.class);
			Buff.affect(hero, Moodles.Panic.class);
		}
	}

	/** fountain rooms: every regular floor except boss floors and floor 0 */
	public static boolean wantsFountain() {
		return active() && Dungeon.depth > 0 && !Dungeon.bossLevel();
	}
}
