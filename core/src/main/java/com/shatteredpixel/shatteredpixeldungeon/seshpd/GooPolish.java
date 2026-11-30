/*
 * seshpd - boss rewards.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;

/** Permanent effect of the Goo Jelly: strengthens each armour weight's speciality (see Armor.seshpdDefenseMult). */
public class GooPolish extends Buff {
	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}
}
