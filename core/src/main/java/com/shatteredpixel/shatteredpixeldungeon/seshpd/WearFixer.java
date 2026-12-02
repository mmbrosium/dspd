/*
 * seshpd - "Danificado": items that bring a worn weapon (whetstone) or armour (polishing cream) back to how it was.
 * They never make an item better than new.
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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class WearFixer extends Item {

	private static final String AC_USE = "FIX";

	{
		stackable = true;
		defaultAction = AC_USE;
	}

	protected abstract boolean fits(Item it);
	protected abstract String verb();
	protected abstract String noneMsg();
	protected abstract String doneMsg(Item it);

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? verb() : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_USE.equals(action)) return;
		boolean any = false;
		for (Item it : hero.belongings) if (fits(it) && Wear.of(it) > 0) any = true;
		if (!any) {
			GLog.w(noneMsg());
			return;
		}
		curUser = hero;
		curItem = this;
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() { return "Escolha o que " + verb().toLowerCase(); }

			@Override
			public boolean itemSelectable(Item item) { return fits(item) && Wear.of(item) > 0; }

			@Override
			public void onSelect(Item item) {
				if (item == null) return;
				Wear.set(item, 0);
				WearFixer.this.detach(Dungeon.hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				GLog.p(doneMsg(item));
				Dungeon.hero.spendAndNext(2f);
				com.shatteredpixel.shatteredpixeldungeon.items.Item.updateQuickslot();
			}
		});
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public int value() { return 25 * quantity; }

	public static class Whetstone extends WearFixer {
		{ image = ItemSpriteSheet.SESHPD_WHETSTONE; }

		@Override protected boolean fits(Item it) { return it instanceof MeleeWeapon; }
		@Override protected String verb() { return "AMOLAR"; }
		@Override protected String noneMsg() { return "Nenhuma das suas armas precisa ser amolada."; }
		@Override protected String doneMsg(Item it) {
			return "Você passa a lâmina na pedra até a ferrugem sair. " + Messages_cap(it.name()) + " voltou a ser como era.";
		}
		@Override public String name() { return "pedra de amolar"; }
		@Override public String desc() {
			return "Uma pedra cor de ocre, cheia de furinhos, gasta de tanto uso. Tira arranhões, ferrugem e "
					+ "rachaduras de uma arma, deixando-a como era. Só não a deixa melhor do que nova.\n\n"
					+ "Some depois de usada.";
		}
	}

	public static class PolishCream extends WearFixer {
		{ image = ItemSpriteSheet.SESHPD_POLISH_CREAM; }

		@Override protected boolean fits(Item it) { return it instanceof Armor; }
		@Override protected String verb() { return "POLIR"; }
		@Override protected String noneMsg() { return "Nenhuma das suas armaduras precisa de polimento."; }
		@Override protected String doneMsg(Item it) {
			return "Você esfrega o creme até o metal e o couro voltarem a brilhar. " + Messages_cap(it.name()) + " voltou a ser como era.";
		}
		@Override public String name() { return "creme de polir"; }
		@Override public String desc() {
			return "Um potinho de creme espesso que cheira a cera e óleo. Tira arranhões, ferrugem e rachaduras "
					+ "de uma armadura, deixando-a como era. Só não a deixa melhor do que nova.\n\n"
					+ "Acaba depois de usado.";
		}
	}

	private static String Messages_cap(String s) {
		return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.capitalize(s);
	}
}
