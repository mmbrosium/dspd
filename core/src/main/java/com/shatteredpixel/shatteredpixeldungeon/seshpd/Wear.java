/*
 * seshpd - "Danificado": weapons and armour found in the scenery come worn.
 *   1 Arranhado   -20%      2 Enferrujado  -40%      3 Quebrado  -60%
 * Weapons lose damage and accuracy, armour loses defence. Always usable; there is NO durability and nothing breaks.
 * The blacksmith, a whetstone (weapons) or polishing cream (armour) only bring the item back to how it was.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Wear {

	public static final int MAX = 3;
	public static final String[] NAMES  = {"", "Arranhado", "Enferrujado", "Quebrado"};
	/** added after the item's name; written so it fits any gender */
	public static final String[] SUFFIX = {"", "com arranhões", "com ferrugem", "com rachaduras"};

	public static float mult(int wear) {
		return 1f - 0.2f * Math.max(0, Math.min(MAX, wear));
	}

	public static int of(Item it) {
		if (it instanceof Weapon) return ((Weapon) it).seshpdWear;
		if (it instanceof Armor)  return ((Armor) it).seshpdWear;
		return 0;
	}

	public static void set(Item it, int wear) {
		wear = Math.max(0, Math.min(MAX, wear));
		if (it instanceof Weapon) {
			((Weapon) it).seshpdWear = wear;
		}
		else if (it instanceof Armor) ((Armor) it).seshpdWear = wear;
	}

	/** only melee weapons and armour can be worn */
	public static boolean canWear(Item it) {
		return it instanceof MeleeWeapon || it instanceof Armor;
	}

	/** a found item: 50% scratched, 35% rusty, 15% broken */
	public static Item damage(Item it) {
		if (!canWear(it)) return it;
		int r = Random.Int(20);
		set(it, r < 10 ? 1 : r < 17 ? 2 : 3);
		return it;
	}

	public static String name(String base, int wear) {
		return wear <= 0 ? base : base + " " + SUFFIX[Math.min(MAX, wear)];
	}

	/** the line shown in the item's description */
	public static String info(Item it) {
		int w = of(it);
		if (w <= 0) return "";
		int pct = Math.round(w * 20);
		String what = it instanceof Armor ? "defesa" : "dano e precisão";
		String fix  = it instanceof Armor ? "um _creme de polir_" : "uma _pedra de amolar_";
		return "\n\nEstado: _" + NAMES[w] + "_ (-" + pct + "% de " + what + "). "
				+ "Ainda dá para usar. O ferreiro ou " + fix + " deixam como novo.";
	}

	public static ArrayList<Item> damaged(Hero hero) {
		ArrayList<Item> list = new ArrayList<>();
		for (Item it : hero.belongings) if (of(it) > 0) list.add(it);
		return list;
	}

	/** 955: what the blacksmith asks to clean everything, in favor */
	public static int cleanFavor(Hero hero) {
		int cost = 0;
		for (Item it : damaged(hero)) cost += Mine.CLEAN_COST * of(it);
		return cost;
	}

	/** what the blacksmith asks to clean everything */
	public static int cleanCost(Hero hero) {
		int cost = 0;
		for (Item it : damaged(hero)) cost += 30 * of(it);
		return cost;
	}
}
