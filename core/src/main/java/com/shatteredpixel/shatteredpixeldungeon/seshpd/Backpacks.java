/*
 * seshpd 961 - Pavor e Inanição: the backpack grows. Sold in shops, +4 slots per level, compartments at lv2-4.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class Backpacks {

	public static final int MAX = 5;
	public static final int SLOTS_PER_LEVEL = 4;

	/** current backpack level, 1..5 */
	public static int level = 1;

	public static int extraSlots() { return Pavor.active() ? (level - 1) * SLOTS_PER_LEVEL : 0; }

	/** gold price of level lv (lv2 400, lv3 800, lv4 1200, lv5 1600) */
	public static int price(int lv) { return 400 * (lv - 1); }

	/** which shop this is: 1 on floor 6, 2 on 11, ... */
	public static int shopIndex() { return Math.max(1, Dungeon.depth / 5); }

	/** the upgrade a shop on this floor should sell, or null */
	public static Upgrade forShop() {
		if (!Pavor.active() || level >= MAX) return null;
		int next = level + 1;
		if (next > shopIndex() + 1) return null;
		Upgrade u = new Upgrade();
		u.target = next;
		return u;
	}

	public static int icon() { return icon(level); }

	public static int icon(int lv) {
		if (!Pavor.active() || lv <= 1) return ItemSpriteSheet.BACKPACK;
		if (lv <= 4) return ItemSpriteSheet.SESHPD_PACK + (lv - 1);
		Hero h = Dungeon.hero;
		int sub = h == null ? 0 : h.subClass.ordinal();
		if (sub < 1 || sub > 12) return ItemSpriteSheet.SESHPD_PACK + 3;
		boolean hero = h.belongings.armor() instanceof ClassArmor;
		return (hero ? ItemSpriteSheet.SESHPD_PACK5_HERO : ItemSpriteSheet.SESHPD_PACK5_RED) + sub - 1;
	}

	private static String look(int lv) {
		switch (lv) {
			case 2: return "camuflagem ocre, com um bolso lateral";
			case 3: return "camuflagem cinza, com uma corda pendurada no bolso lateral";
			case 4: return "camuflagem de deserto, cheia de adesivos";
			default: return "vermelha, que ganha as cores do herói quando a armadura é encantada com a coroa do rei";
		}
	}

	private static String unlock(int lv) {
		switch (lv) {
			case 2: return "uma _bainha de armas_";
			case 3: return "_amarras de armadura_";
			case 4: return "uma _bolsinha de relíquias_ (artefatos e anéis)";
			default: return null;
		}
	}

	private static Bag compartment(int lv) {
		switch (lv) {
			case 2: return new Compartments.WeaponBag();
			case 3: return new Compartments.ArmorBag();
			case 4: return new Compartments.TrinketBag();
			default: return null;
		}
	}

	public static void reset() { level = 1; }
	public static void save(Bundle b) { b.put("seshpd_pack_lv", level); }
	public static void load(Bundle b) { level = b.contains("seshpd_pack_lv") ? Math.max(1, Math.min(MAX, b.getInt("seshpd_pack_lv"))) : 1; }

	/** the shop item: buying it swaps your backpack for a bigger one on the spot */
	public static class Upgrade extends Item {

		public int target = 2;

		{
			image = ItemSpriteSheet.SESHPD_PACK;
			unique = true;
		}

		@Override public int image() { return icon(target); }
		@Override public String name() { return "mochila nível " + target; }

		@Override
		public String desc() {
			String u = unlock(target);
			return "Uma mochila maior, " + look(target) + ". Troca na hora pela sua.\n\n"
					+ "_+" + SLOTS_PER_LEVEL + " espaços_ e _+2 kg_ de capacidade. Tudo dentro fica _" + Math.round(8.75f * (target - 1)) + "% mais leve_ (já contando as anteriores)"
					+ (u == null ? "." : ". Vem com " + u + ", que guarda as coisas à parte e diminui o peso da carga.");
		}

		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return price(target) / 5; }

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			if (target <= level) return true;
			level = target;
			Bag c = compartment(target);
			if (c != null) {
				c.identify();
				if (!c.collect(hero.belongings.backpack)) Dungeon.level.drop(c, hero.pos).sprite.drop();
			}
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			Weight.invalidate();
			GLog.p("Você troca de mochila. Agora ela é de nível " + level + " (+" + SLOTS_PER_LEVEL + " espaços, +2 kg, itens "
					+ Math.round((1f - Weight.packMult()) * 100) + "% mais leves).");
			GameScene.pickUp(this, pos);
			hero.spendAndNext(pickupDelay());
			Item.updateQuickslot();
			return true;
		}

		private static final String TARGET = "target";
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put(TARGET, target); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); target = Math.max(2, b.getInt(TARGET)); }
	}

	/** ignores the shop's floor multiplier: the prices are fixed */
	public static boolean fixedPrice(Item item) { return item instanceof Upgrade; }
}
