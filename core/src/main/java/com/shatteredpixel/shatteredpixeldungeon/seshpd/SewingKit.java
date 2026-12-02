/*
 * seshpd - Pavor e Inanição: sewing kit. Closes a large laceration (3 turns).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class SewingKit extends MedItem {

	{
		image = ItemSpriteSheet.SESHPD_SEWING_KIT;
	}

	@Override
	protected float useTime() { return 3f; }

	@Override
	protected boolean treat(Hero hero) {
		Wounds.Laceration lac = hero.buff(Wounds.Laceration.class);
		if (lac != null) {
			lac.detach();
			Bleeding b = hero.buff(Bleeding.class);
			if (b != null) b.detach();
			GLog.p("Você costura o corte fundo. Doeu, mas fechou.");
			return true;
		}
		return false;
	}

	@Override
	public int value() { return 12 * quantity; }
}
