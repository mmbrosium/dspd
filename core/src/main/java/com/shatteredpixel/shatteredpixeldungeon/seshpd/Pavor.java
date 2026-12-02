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

	public static boolean active() {
		return Dungeon.isChallenged(Challenges.PAVOR);
	}

	/** floors where nothing happens (the floor 0 intro, later) */
	public static boolean isSafeFloor() {
		return Dungeon.depth == 0;
	}

	/** gives the hero the challenge's buffs; called with Hunger in Hero.live() */
	public static void live(Hero hero) {
		if (active()) Buff.affect(hero, Thirst.class);
	}

	/** fountain rooms: every regular floor except boss floors and floor 0 */
	public static boolean wantsFountain() {
		return active() && Dungeon.depth > 0 && !Dungeon.bossLevel();
	}
}
