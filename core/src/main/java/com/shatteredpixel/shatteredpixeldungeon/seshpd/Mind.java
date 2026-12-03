/*
 * seshpd - Pavor e Inanição: the mind. 952: only a stub (comfort food and the yellow herb calm our hero down); 953 brings sanity.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class Mind {

	/** calms our hero down: amount 1 = a little (comfort food), 2 = a lot (herb), 3 = everything */
	public static boolean restore(Hero h, int amount) {
		boolean did = false;
		Moodles.Panic p = h.buff(Moodles.Panic.class);
		if (p != null && p.level > 0) {
			p.level = Math.max(0, p.level - amount);
			did = true;
		}
		Wounds.Dread d = h.buff(Wounds.Dread.class);
		if (d != null && amount >= 2) { d.detach(); did = true; }
		if (did) BuffIndicator.refreshHero();
		return did;
	}
}
