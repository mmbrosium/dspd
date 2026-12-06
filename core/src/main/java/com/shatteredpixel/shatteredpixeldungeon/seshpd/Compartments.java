/*
 * seshpd 961 - Pavor e Inanição: compartments that come with the backpack upgrades.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Compartments {

	public static class WeaponBag extends Bag {
		{ image = ItemSpriteSheet.SESHPD_WEAPON_BAG; }
		@Override public boolean canHold(Item item) { return item instanceof MeleeWeapon && super.canHold(item); }
		@Override public int capacity() { return 19; }
		@Override public String name() { return "bainha de armas"; }
		@Override public String desc() {
			return "O compartimento lateral da mochila, com alças de couro para prender _armas corpo a corpo_. "
					+ "Guarda até " + capacity() + " armas e reduz um pouco o peso que você carrega.";
		}
		@Override public int value() { return 0; }
	}

	public static class ArmorBag extends Bag {
		{ image = ItemSpriteSheet.SESHPD_ARMOR_BAG; }
		@Override public boolean canHold(Item item) { return item instanceof Armor && super.canHold(item); }
		@Override public int capacity() { return 19; }
		@Override public String name() { return "amarras de armadura"; }
		@Override public String desc() {
			return "Cordas e correias presas na mochila, feitas para levar _armaduras_ de reserva. "
					+ "Guarda até " + capacity() + " armaduras e reduz um pouco o peso que você carrega.";
		}
		@Override public int value() { return 0; }
	}

	public static class TrinketBag extends Bag {
		{ image = ItemSpriteSheet.SESHPD_TRINKET_BAG; }
		@Override public boolean canHold(Item item) {
			return (item instanceof Artifact || item instanceof Ring || item instanceof Trinket) && super.canHold(item);
		}
		@Override public int capacity() { return 19; }
		@Override public String name() { return "bolsinha de relíquias"; }
		@Override public String desc() {
			return "Uma bolsinha de veludo costurada por dentro da mochila, para _artefatos, anéis e bugigangas_. "
					+ "Guarda até " + capacity() + " itens e reduz um pouco o peso que você carrega.";
		}
		@Override public int value() { return 0; }
	}

	public static boolean isSeshpdBag(Bag b) {
		return b instanceof FoodBag || b instanceof WeaponBag || b instanceof ArmorBag || b instanceof TrinketBag;
	}
}
