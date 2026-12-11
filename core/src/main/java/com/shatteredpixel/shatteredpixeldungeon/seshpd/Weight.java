/*
 * seshpd 961 - Pavor e Inanição: weight and load.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.GameSettings;

import java.util.Locale;

public class Weight {

	// ------------------------------------------------------------ units

	private static final String KEY_LB = "seshpd_pounds";
	public static boolean pounds() { return GameSettings.getBoolean(KEY_LB, false); }
	public static void setPounds(boolean v) { GameSettings.put(KEY_LB, v); }

	/** "1,5 kg" or "3,3 lb" */
	public static String fmt(float kg) {
		float v = pounds() ? kg * 2.2046f : kg;
		String n = v >= 10 || Math.abs(v - Math.round(v)) < 0.05f ? String.valueOf(Math.round(v)) : String.format(Locale.US, "%.1f", v).replace('.', ',');
		return n + (pounds() ? " lb" : " kg");
	}

	// ------------------------------------------------------------ per item

	private static final float[] MELEE = {1.5f, 2.5f, 3.5f, 4.5f, 6f};
	private static final float[] ARMOR = {3f, 6f, 9f, 12f, 15f};

	private static float tierOf(float[] t, int tier) { return t[Math.max(0, Math.min(t.length - 1, tier - 1))]; }

	/** 969: a better backpack spreads the load: each level above 1 makes everything lighter (lv5 = 65%) */
	public static float packMult() {
		return Pavor.active() ? 1f - 0.0875f * (Math.max(1, Backpacks.level) - 1) : 1f;
	}

	/** weight of ONE unit, in kg, as carried in the current backpack */
	public static float unit(Item i) {
		return Math.round(rawUnit(i) * packMult() * 100f) / 100f;
	}

	/** weight of ONE unit, in kg, before the backpack */
	public static float rawUnit(Item i) {
		if (i == null) return 0;
		if (i instanceof Gold || i instanceof Dewdrop || i instanceof EnergyCrystal || i instanceof Key) return 0;
		if (i instanceof Backpacks.Upgrade) return 0;
		if (i instanceof Junk) return ((Junk) i).weight();
		if (i instanceof MagesStaff) return 1.5f;
		if (i instanceof SpiritBow) return 1f;
		if (i instanceof MeleeWeapon) return tierOf(MELEE, ((MeleeWeapon) i).tier);
		if (i instanceof Dart) return 0.05f;
		if (i instanceof MissileWeapon) return 0.3f * Math.max(1, ((MissileWeapon) i).tier);
		if (i instanceof ClassArmor) return 6f;
		if (i instanceof Armor) return tierOf(ARMOR, ((Armor) i).tier);
		if (i instanceof Wand) return 0.4f;
		if (i instanceof Ring) return 0.05f;
		if (i instanceof Artifact) return 0.8f;
		if (i instanceof Trinket) return 0.2f;
		if (i instanceof Bag) return 0.5f;
		if (i instanceof Potion || i instanceof Healing960.HealPotion) return 0.4f;
		if (i instanceof Scroll) return 0.1f;
		if (i instanceof Plant.Seed) return 0.02f;
		if (i instanceof Runestone) return 0.3f;
		if (i instanceof Spell) return 0.2f;
		if (i instanceof Bomb) return 1f;
		if (i instanceof Herb) return 0.05f;
		if (i instanceof Healing962.Powder || i instanceof Healing962.Chew) return 0.05f;
		if (i instanceof Healing962.Rosemary || i instanceof Food963.Spice) return 0.02f;
		if (i instanceof Food963.Naco) return 0.15f;
		if (i instanceof Food963.Crop) return 0.3f;
		if (i instanceof Drinks.Drink) return 0.5f;
		if (i instanceof Berry) return 0.1f;
		if (i instanceof SmallRation) return 0.3f;
		if (i instanceof Food) return 0.4f;
		if (i instanceof Waterskin) return 0.8f;
		if (i instanceof Lamp) return 1f;
		if (i instanceof Oil.Flask) return 0.5f;
		if (i instanceof Oil.Empty) return 0.2f;
		if (i instanceof Oil.Drop) return 0.05f;
		if (i instanceof Torch) return 0.5f;
		if (i instanceof Honeypot) return 1f;
		if (i instanceof Ankh) return 0.3f;
		if (i instanceof Amulet) return 0.2f;
		return 0.3f;
	}

	public static float of(Item i) {
		return i == null ? 0 : unit(i) * Math.max(1, i.quantity());
	}

	// ------------------------------------------------------------ hero

	public static float baseCapacity(Hero h) {
		switch (h.heroClass) {
			case WARRIOR:  return 30;
			case DUELIST:  return 26;
			case HUNTRESS: return 22;
			case CLERIC:   return 20;
			case ROGUE:    return 20;
			case MAGE:     return 18;
			default:       return 20;
		}
	}

	public static float subclassBonus(Hero h) {
		HeroSubClass s = h.subClass;
		if (s == null || s == HeroSubClass.NONE) return 0;
		switch (s) {
			case BERSERKER: case GLADIATOR: case CHAMPION: case PALADIN: return 4;
			default: return 2;
		}
	}

	public static float capacity(Hero h) {
		return baseCapacity(h) + subclassBonus(h) + Math.max(0, h.STR() - 10) + packBonus();
	}

	/** 969: +2 kg of room per backpack level above 1 */
	public static float packBonus() { return Pavor.active() ? 2f * (Math.max(1, Backpacks.level) - 1) : 0; }

	/** compartments you own: 5% off the whole load each, at most 35% */
	public static int compartments(Hero h) {
		int n = 0;
		for (Class<?> c : new Class<?>[]{VelvetPouch.class, ScrollHolder.class, PotionBandolier.class, MagicalHolster.class,
				FoodBag.class, Compartments.WeaponBag.class, Compartments.ArmorBag.class, Compartments.TrinketBag.class}) {
			if (h.belongings.getItem((Class) c) != null) n++;
		}
		return n;
	}

	public static float reduction(Hero h) { return Math.min(0.35f, 0.05f * compartments(h)); }

	private static long cacheAt = 0;
	private static Hero cacheHero = null;
	private static float cacheLoad = 0;

	/** total weight carried, after the compartment discount */
	public static float load(Hero h) {
		long now = System.currentTimeMillis();
		if (h == cacheHero && now - cacheAt < 150) return cacheLoad;
		float sum = 0;
		for (Item i : h.belongings) sum += of(i);
		cacheLoad = sum * (1f - reduction(h));
		cacheHero = h;
		cacheAt = now;
		return cacheLoad;
	}

	public static void invalidate() { cacheAt = 0; }

	public static float ratio(Hero h) {
		return load(h) / Math.max(1, capacity(h));
	}

	public static final int LIGHT = 0, NORMAL = 1, HEAVY = 2, OVER1 = 3, OVER2 = 4, STUCK = 5;

	public static int tier(Hero h) {
		if (!Pavor.active() || h == null || TestLevel.on()) return NORMAL;   //972: weight never matters on the test map
		float r = ratio(h);
		if (r <= 0.40f) return LIGHT;
		if (r <= 0.70f) return NORMAL;
		if (r <= 1.00f) return HEAVY;
		if (r <= 1.25f) return OVER1;
		if (r <= 1.50f) return OVER2;
		return STUCK;
	}

	public static String tierName(int t) {
		switch (t) {
			case LIGHT: return "leve";
			case HEAVY: return "pesado";
			case OVER1: return "sobrecarregado";
			case OVER2: return "muito sobrecarregado";
			case STUCK: return "travado";
			default: return "normal";
		}
	}

	public static String tierEffect(int t) {
		switch (t) {
			case LIGHT: return "+15% de esquiva e +25% de dano em ataques surpresa.";
			case HEAVY: return "+dano físico, que cresce com a sua força.";
			case OVER1: return "Anda mais devagar (x0,75) e cansa mais rápido.";
			case OVER2: return "Anda bem devagar (x0,5), esquiva menos e cansa muito.";
			case STUCK: return "Não consegue andar até largar alguma coisa.";
			default: return "Sem bônus nem penalidade.";
		}
	}

	// ------------------------------------------------------------ effects

	public static float speedMult(Hero h) {
		int t = tier(h);
		return t == OVER1 ? 0.75f : t == OVER2 ? 0.5f : 1f;
	}

	public static float evasionMult(Hero h) {
		int t = tier(h);
		return t == LIGHT ? 1.15f : t == OVER2 || t == STUCK ? 0.75f : 1f;
	}

	/** call before Limbs.surprise is cleared */
	public static float damageMult(Hero h) {
		int t = tier(h);
		if (t == LIGHT && Limbs.surprise) return 1.25f;
		if (t == HEAVY) return 1f + 0.02f * Math.max(0, h.STR() - 5);
		return 1f;
	}

	public static float tiredAdd(Hero h) {
		int t = tier(h);
		return t == OVER1 ? 0.5f : t >= OVER2 ? 1f : 0f;
	}

	/** true (with a message) when the hero is too loaded to take a step */
	public static boolean blocksMove(Hero h) {
		if (tier(h) != STUCK) return false;
		GLog.w("Você está carregando peso demais para andar. Largue alguma coisa.");
		return true;
	}

	/** the line shown in item descriptions */
	public static String descLine(Item i) {
		if (!Pavor.active() || i == null) return "";
		float u = unit(i);
		if (u <= 0) return "";
		String s = "\n\nPeso: _" + fmt(u) + "_";
		if (i.quantity() > 1) s += " cada (" + fmt(of(i)) + " no total)";
		return s + ".";
	}

	public static String statsValue(Hero h) {
		return fmt(load(h)) + " / " + fmt(capacity(h)).replace(" kg", "").replace(" lb", "") + (pounds() ? " lb" : " kg");
	}
}
