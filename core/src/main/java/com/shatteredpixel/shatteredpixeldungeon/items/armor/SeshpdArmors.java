/*
 * seshpd - armour lists by strength tier, and the starting armour of each hero.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class SeshpdArmors {

	/** index 0 = tier 1 (10 str) ... index 4 = tier 5 (18 str) */
	public static final Class<?>[][] TIERS = new Class<?>[][]{
			{ClothArmor.class, PaddedArmor.class, YellowRobes.class, MantleArmor.class, BrownTunic.class, LightCloak.class},
			{LeatherArmor.class, LeatheretteArmor.class, HideArmor.class, LeatherMailArmor.class},
			{MailArmor.class, BreastplateArmor.class, LeatherScaleArmor.class},
			{ScaleArmor.class, LeatherPlateArmor.class, BrigandineArmor.class},
			{PlateArmor.class, DragonScaleArmor.class}
	};

	/** A random armour of the given tier (1-5), not yet randomised/identified. */
	public static Armor ofTier(int tier) {
		Class<?>[] options = TIERS[Math.max(1, Math.min(5, tier)) - 1];
		return (Armor) Reflection.newInstance(options[Random.Int(options.length)]);
	}

	public static Armor starting(HeroClass cl) {
		switch (cl) {
			case WARRIOR:  return new PaddedArmor();
			case MAGE:     return new YellowRobes();
			case ROGUE:    return new MantleArmor();
			case HUNTRESS: return new LightCloak();
			case CLERIC:   return new BrownTunic();
			case DUELIST: default: return new ClothArmor();
		}
	}

	/** Warrior and Duelist are "heavy" heroes, everyone else is "light". */
	public static boolean heavyClass(HeroClass cl) {
		return cl == HeroClass.WARRIOR || cl == HeroClass.DUELIST;
	}
}
