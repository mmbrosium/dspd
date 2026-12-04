/*
 * seshpd - Pavor e Inanição: splint. Treats a crippled leg (3 turns).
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

public class Splint extends MedItem {

	{
		image = ItemSpriteSheet.SESHPD_SPLINT;
	}

	@Override
	protected float useTime() { return 3f; }

	@Override
	protected boolean treat(Hero hero) {
		if (Limbs.splint(hero)) return true;   //953: hurt arm/leg
		Cripple c = hero.buff(Cripple.class);
		if (c != null) {
			c.detach();
			GLog.p("Você imobiliza a perna com a tala. Já dá para andar direito.");
			return true;
		}
		return false;
	}

	@Override
	public int value() { return 5 * quantity; }
}
