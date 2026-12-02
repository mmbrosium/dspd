/*
 * seshpd - Pavor e Inanição: alcohol. Cleans infections and parasite wounds (then a bandage).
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

public class Alcohol extends MedItem {

	public static final int USES = 3;
	public int uses = USES;

	{
		image = ItemSpriteSheet.SESHPD_ALCOHOL;
		stackable = false;   // each bottle keeps its own uses
	}

	@Override
	protected boolean useUp() {
		uses--;
		updateQuickslot();
		return uses <= 0;
	}

	@Override
	public String status() { return uses + "/" + USES; }

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("uses", uses);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("uses")) uses = bundle.getInt("uses");
	}


	@Override
	protected boolean treat(Hero hero) {
		Wounds.Infection inf = hero.buff(Wounds.Infection.class);
		if (inf != null) {
			inf.detach();
			GLog.p("Você limpa a ferida com álcool. Arde, mas a infecção some.");
			return true;
		}
		Wounds.Parasites par = hero.buff(Wounds.Parasites.class);
		if (par != null && !par.cleaned) {
			par.cleaned = true;
			GLog.p("Você limpa os parasitas com álcool. Agora enfaixe a ferida.");
			return true;
		}
		return false;
	}

	@Override
	public int value() { return 6 * quantity; }
}
