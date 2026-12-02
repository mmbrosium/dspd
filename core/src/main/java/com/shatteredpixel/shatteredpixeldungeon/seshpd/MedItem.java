/*
 * seshpd - Pavor e Inanição: base for the treatment items (bandage, alcohol, sewing kit, torn cloth, splint).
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
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class MedItem extends Item {

	public static final String AC_USE = "USE";

	{
		stackable = true;
		defaultAction = AC_USE;
	}

	/** true when this use spends the item (alcohol has several uses) */
	protected boolean useUp() { return true; }

	/** turns the treatment takes */
	protected float useTime() { return 1f; }

	/** apply the treatment; return false if there was nothing to treat (item is kept) */
	protected abstract boolean treat(Hero hero);

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_USE)) return "USAR";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_USE)) {
			if (treat(hero)) {
				if (useUp()) detach(hero.belongings.backpack);
				hero.spend(useTime());
				hero.busy();
				hero.sprite.operate(hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.UNLOCK, 0.7f, 1.3f);
				updateQuickslot();
			} else {
				GLog.i("Você não tem nada para tratar com isso agora.");
			}
		}
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }
}
