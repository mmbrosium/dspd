/*
 * seshpd - Pavor e Inanição: torn cloth. A worse bandage: may stop bleeding, otherwise slows it. Comes from tearing light armour.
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

public class TornCloth extends MedItem {

	{
		image = ItemSpriteSheet.SESHPD_TORN_CLOTH;
	}

	@Override
	protected boolean treat(Hero hero) {
		Bleeding b = hero.buff(Bleeding.class);
		if (b != null) {
			if (Random.Int(2) == 0) {
				b.detach();
				GLog.p("Você amarra o pano no corte e o sangramento para.");
			} else {
				float half = b.level() / 2f;
				b.detach();
				Buff.affect(hero, Bleeding.class).set(half);
				GLog.i("O pano ajuda um pouco, mas o corte ainda sangra.");
			}
			return true;
		}
		return false;
	}

	@Override
	public int value() { return 2 * quantity; }
}
