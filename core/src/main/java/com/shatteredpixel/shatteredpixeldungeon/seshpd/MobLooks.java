/*
 * seshpd - Pavor e Inanição: look variants of common enemies. Same enemy, same animations and stats, other colours
 * and details (sheets made by tools/mob_variants.py). The look is picked from the enemy's id, so it never changes.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class MobLooks {

	public static final String RATS = "sprites/seshpd_rat_vars.png";     // rows: sewer grey, field rat
	public static final String GNOLLS = "sprites/seshpd_gnoll_vars.png"; // rows: bloodied, mangy

	/** 0 = the original look, 1..2 = a variant row. Only for exactly that class, and only with Pavor. */
	public static int variant(Char ch, Class<?> cls) {
		if (ch == null || ch.getClass() != cls || !Pavor.active()) return 0;
		return (int) (((ch.id() * 2654435761L) >>> 8) % 3);
	}
}
