/*
 * seshpd - Pavor e Inanição: oil for the lamp.
 *  - Drop: 2 lie on every floor. Picked up, it goes straight into the lamp (or makes it hold one more when full).
 *    With the lamp at 10/10 it stays in the bag for later.
 *  - Flask: shops sell one, the blacksmith has one to spare. Pours up to 3 drops and leaves an empty flask.
 *  - Empty flask: kept for crafting (drinks, fire bombs - coming with the food update).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Oil {

	public static final String AC_POUR = "POUR";

	private static abstract class OilItem extends Item {
		{
			stackable = true;
			defaultAction = AC_POUR;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_POUR);
			return actions;
		}

		@Override
		public String actionName(String action, Hero hero) {
			if (action.equals(AC_POUR)) return "NO LAMPIÃO";
			return super.actionName(action, hero);
		}

		@Override
		public boolean isUpgradable() { return false; }

		@Override
		public boolean isIdentified() { return true; }
	}

	public static class Drop extends OilItem {
		{
			image = ItemSpriteSheet.SESHPD_OIL_DROP;
		}

		@Override public String name() { return "gota de óleo"; }
		@Override public String desc() {
			return "Uma gota grossa de óleo de lampião, guardada num pedaço de cera. Ao pegar, vai direto para o lampião; "
					+ "com ele cheio, faz o lampião guardar uma gota a mais (até 10). Com o lampião em 10/10, fica na mochila.";
		}

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			Lamp l = Lamp.get();
			if (l != null && l.addDrop()) {
				GLog.p("Você põe a gota de óleo no lampião (" + l.charges + "/" + l.max + ").");
				Sample.INSTANCE.play(Assets.Sounds.DRINK, 0.5f, 1.4f);
				hero.spendAndNext(TIME_TO_PICK_UP);
				return true;
			}
			return super.doPickUp(hero, pos);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (action.equals(AC_POUR)) {
				Lamp l = Lamp.get();
				if (l == null) { GLog.w("Você não tem lampião."); return; }
				if (!l.addDrop()) { GLog.i("O lampião já está no máximo."); return; }
				detach(hero.belongings.backpack);
				GLog.p("Você põe a gota de óleo no lampião (" + l.charges + "/" + l.max + ").");
				hero.spendAndNext(1f);
			}
		}

		@Override
		public int value() { return 10 * quantity; }
	}

	public static class Flask extends OilItem {
		{
			image = ItemSpriteSheet.SESHPD_OIL_FLASK;
		}

		@Override public String name() { return "frasco de óleo"; }
		@Override public String desc() {
			return "Um frasco de óleo de lampião. Enche até _3 gotas_ do lampião (não aumenta o tamanho dele). "
					+ "Sobra um frasco vazio, que dá para encher de novo com outras coisas.";
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (action.equals(AC_POUR)) {
				Lamp l = Lamp.get();
				if (l == null) { GLog.w("Você não tem lampião."); return; }
				int n = l.addFlask();
				if (n <= 0) { GLog.i("O lampião já está cheio."); return; }
				detach(hero.belongings.backpack);
				GLog.p("Você enche o lampião com " + n + (n == 1 ? " gota" : " gotas") + " (" + l.charges + "/" + l.max + ").");
				Sample.INSTANCE.play(Assets.Sounds.DRINK, 0.6f, 1.2f);
				Empty e = new Empty();
				if (!e.collect()) com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(e, hero.pos).sprite.drop();
				hero.spendAndNext(1f);
			}
		}

		@Override
		public int value() { return 40 * quantity; }
	}

	public static class Empty extends Item {
		{
			image = ItemSpriteSheet.SESHPD_EMPTY_FLASK;
			stackable = true;
		}

		@Override public String name() { return "frasco vazio"; }
		@Override public String desc() {
			return "Um frasco de vidro vazio. Dá para encher com _água_ do cantil (" + Drinks.FLASK_DEW + " gotas), "
					+ "ou com _álcool_ e um _pano rasgado_ para fazer um molotov.";
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			Drinks.flaskActions(hero, actions);
			return actions;
		}

		@Override
		public String actionName(String action, Hero hero) {
			String n = Drinks.flaskActionName(action);
			return n != null ? n : super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			Drinks.flaskExecute(hero, this, action);
		}

		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 5 * quantity; }
	}
}
