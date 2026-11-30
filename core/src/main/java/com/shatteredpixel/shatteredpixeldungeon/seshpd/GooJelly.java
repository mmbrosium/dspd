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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;

import java.util.ArrayList;

/** Dropped by Goo. Polishes the hero's armour for the rest of the run. */
public class GooJelly extends Item {

	private static final String AC_APPLY = "APPLY";

	{
		image = ItemSpriteSheet.GOO_JELLY;
		stackable = true;
		defaultAction = AC_APPLY;
		unique = true;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_APPLY);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_APPLY.equals(action) ? "APLICAR" : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_APPLY.equals(action)) {
			if (hero.buff(GooPolish.class) != null) {
				GLog.w("Sua armadura já está polida com a geleia.");
				return;
			}
			detach(hero.belongings.backpack);
			Buff.affect(hero, GooPolish.class);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.spendAndNext(1f);
			GLog.p("A geleia endurece sobre suas armaduras. Armaduras leves esquivam mais, pesadas protegem mais.");
		}
	}



	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public int value() { return 50 * quantity; }
}
