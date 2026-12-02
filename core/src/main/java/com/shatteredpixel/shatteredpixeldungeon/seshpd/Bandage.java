/*
 * seshpd - Pavor e Inanição: bandage. Stops bleeding, closes a cleaned parasite wound, holds a laceration for a while.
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

public class Bandage extends MedItem {

	{
		image = ItemSpriteSheet.SESHPD_BANDAGE;
	}

	@Override
	protected boolean treat(Hero hero) {
		Wounds.Parasites par = hero.buff(Wounds.Parasites.class);
		if (par != null) {
			if (!par.cleaned) {
				GLog.w("A ferida está cheia de parasitas. Limpe com álcool antes de enfaixar.");
				return false;
			}
			par.detach();
			GLog.p("Você enfaixa a ferida limpa. Ela vai sarar.");
			return true;
		}
		Bleeding b = hero.buff(Bleeding.class);
		if (b != null) {
			b.detach();
			GLog.p("Você enfaixa o corte e o sangramento para.");
			return true;
		}
		Wounds.Laceration lac = hero.buff(Wounds.Laceration.class);
		if (lac != null) {
			lac.detach();
			Buff.affect(hero, Bleeding.class).set(Math.max(2, hero.HT / 10f));
			GLog.w("A bandagem segura um pouco o corte fundo, mas ele ainda sangra. Precisa de costura.");
			return true;
		}
		return false;
	}

	@Override
	public int value() { return 5 * quantity; }
}
