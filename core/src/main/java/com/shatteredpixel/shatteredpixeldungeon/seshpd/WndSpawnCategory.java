/*
 * seshpd - item spawner: category picker and the item lists behind it.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.ArcaneResin;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SeshpdArmors;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ArcaneBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FlashBangBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Noisemaker;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RegrowthBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ShrapnelBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.WoollyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.BeaconOfReturning;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ReclaimTrap;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Recycle;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TelekineticGrab;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WildEnergy;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WndSpawnCategory extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 170;
	private static final int BTN_H = 18;
	private static final int GAP = 2;

	private static List<Class<?>> from(Generator.Category... cats) {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Generator.Category c : cats) out.addAll(Arrays.asList(c.classes));
		return out;
	}

	private static List<Class<?>> armorsByTier() {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Class<?>[] tier : SeshpdArmors.TIERS) out.addAll(Arrays.asList(tier));
		return out;
	}

	private static List<Class<?>> list(Class<?>... classes) {
		return new ArrayList<>(Arrays.asList(classes));
	}

	static List<Class<?>> COMIDAS() { return list(Food963.Crop.class, Food963.Spice.class, Food963.Dish.class, Food963.Naco.class, Produce.Apple.class, Produce.Carrot.class, Produce.Potato.class, Healing962.Rosemary.class, Healing962.Meal.class); }
	static List<Class<?>> PAVOR() { return list(Bandage.class, Alcohol.class, SewingKit.class, TornCloth.class, Splint.class, Junk.Rope.class, Healing960.Stick.class); }
	static List<Class<?>> OUTROS() { return list(GooJelly.class, BigShard.class, WearFixer.Whetstone.class, WearFixer.PolishCream.class, Oil.Drop.class, Oil.Flask.class, Oil.Empty.class, Herb.Red.class, Herb.Blue.class, Herb.Yellow.class, Herb.MixRR.class, Herb.MixRB.class, Herb.MixRBY.class, Produce.Apple.class, Produce.Carrot.class, Produce.Potato.class, Produce.Cookie.class, Produce.Bolacha.class, Drinks.Beer.class, Drinks.Mead.class, Drinks.Water.class, Drinks.Molotov.class, SporeMask.class, Healing962.PRed.class, Healing962.PBlue.class, Healing962.PYellow.class, Healing962.PotRed.class, Healing962.PotOrange.class, Healing962.PotGreen.class, Healing962.StrongYellow.class, Healing962.Hortela.class, Healing962.Menta.class, Healing962.ErvaDoce.class, Healing962.BeerLarge.class, Healing962.WineSmall.class, Healing962.WineLarge.class, Healing962.Milk.class, Healing962.HoneyWater.class, Healing962.Tea.class, Healing962.Must.class, Healing962.Broth.class, Healing962.Rosemary.class, Healing962.Meal.class, Backpacks.Upgrade.class, Compartments.WeaponBag.class, Compartments.ArmorBag.class, Compartments.TrinketBag.class, Junk.Rag.class, Junk.BrokenBlade.class, Junk.ArmorPiece.class, Junk.BentNail.class, Junk.BurntWood.class, com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns.class, MineItems.Glove.class, MineItems.Bag.class, MineItems.Shard.class, MineItems.Node.class, Ankh.class, Honeypot.class, Stylus.class, Torch.class, KingsCrown.class,
						TengusMask.class, VelvetPouch.class, ScrollHolder.class, PotionBandolier.class,
						MagicalHolster.class, com.shatteredpixel.shatteredpixeldungeon.items.Amulet.class); }
	/** 973: everything the mod adds (for the test map showcase), no repeats */
	public static List<Class<?>> modItems() {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (List<Class<?>> l : java.util.Arrays.asList(armorsByTier(), PAVOR(), COMIDAS(), OUTROS()))
			for (Class<?> c : l) if (!out.contains(c)) out.add(c);
		return out;
	}

	public WndSpawnCategory() {
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(Icons.BACKPACK.get(), "Criar item");
		title.setRect(0, 0, width, 0);
		add(title);

		List<Class<?>> potions = from(Generator.Category.POTION);
		potions.addAll(ExoticPotion.regToExo.values());
		List<Class<?>> scrolls = from(Generator.Category.SCROLL);
		scrolls.addAll(ExoticScroll.regToExo.values());

		Object[][] cats = {
				{"Armas", from(Generator.Category.WEP_T1, Generator.Category.WEP_T2, Generator.Category.WEP_T3,
						Generator.Category.WEP_T4, Generator.Category.WEP_T5)},
				{"Armaduras", armorsByTier()},
				{"Arremesso", from(Generator.Category.MIS_T1, Generator.Category.MIS_T2, Generator.Category.MIS_T3,
						Generator.Category.MIS_T4, Generator.Category.MIS_T5)},
				{"Varinhas", from(Generator.Category.WAND)},
				{"Anéis", from(Generator.Category.RING)},
				{"Artefatos", from(Generator.Category.ARTIFACT)},
				{"Bugigangas", from(Generator.Category.TRINKET)},
				{"Poções", potions},
				{"Pergaminhos", scrolls},
				{"Pedras", from(Generator.Category.STONE)},
				{"Sementes", from(Generator.Category.SEED)},
				{"Comida", from(Generator.Category.FOOD)},
				{"Bombas", list(Bomb.class, ArcaneBomb.class, Firebomb.class, FlashBangBomb.class, FrostBomb.class,
						HolyBomb.class, Noisemaker.class, RegrowthBomb.class, ShrapnelBomb.class, SmokeBomb.class,
						WoollyBomb.class)},
				{"Alquimia", list(AquaBrew.class, BlizzardBrew.class, CausticBrew.class, InfernalBrew.class,
						ShockingBrew.class, UnstableBrew.class,
						ElixirOfAquaticRejuvenation.class, ElixirOfArcaneArmor.class, ElixirOfDragonsBlood.class,
						ElixirOfFeatherFall.class, ElixirOfHoneyedHealing.class, ElixirOfIcyTouch.class,
						ElixirOfMight.class, ElixirOfToxicEssence.class,
						Alchemize.class, BeaconOfReturning.class, CurseInfusion.class, MagicalInfusion.class,
						PhaseShift.class, ReclaimTrap.class, Recycle.class, SummonElemental.class,
						TelekineticGrab.class, UnstableSpell.class, WildEnergy.class,
						ArcaneResin.class, LiquidMetal.class, EnergyCrystal.class)},
				{"Comidas", COMIDAS()},   //963
				{"Pavor", PAVOR()},
				{"Outros", OUTROS()},
		};

		float pos = title.bottom() + 3;
		float half = (width - GAP) / 2f;
		for (int i = 0; i < cats.length; i++) {
			final String label = (String) cats[i][0];
			@SuppressWarnings("unchecked")
			final List<Class<?>> classes = (List<Class<?>>) cats[i][1];
			RedButton b = new RedButton(label, 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndSpawnList(label, classes));
				}
			};
			//seshpd: show the first item of the category as the button icon
			for (Class<?> c : classes) {
				if (!isItem(c)) continue;
				try {
					b.icon(SafeIcon.of((Item) com.watabou.utils.Reflection.newInstance(c)));
					break;
				} catch (Throwable t) { /* try the next one */ }
			}
			add(b);
			boolean left = i % 2 == 0;
			boolean lastAlone = left && i == cats.length - 1;
			b.setRect(left ? 0 : half + GAP, pos, lastAlone ? width : half, BTN_H + 2);
			if (!left || lastAlone) pos += BTN_H + 2 + GAP;
		}

		resize(width, (int) pos - GAP);
	}

	static boolean isItem(Class<?> c) {
		return Item.class.isAssignableFrom(c);
	}
}
