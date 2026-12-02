/*
 * seshpd - editor: keep chosen effects on the hero all the time (for testing builds and challenges).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.watabou.utils.Bundle;

public class ConstantEffects extends Buff {

	public static final String[] NAMES = {"Sangramento", "Veneno", "Pavor", "Machucado", "Aleijado", "Enjoo"};

	{
		revivePersists = true;
	}

	public int mask = 0;

	public static boolean has(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch, int i) {
		ConstantEffects c = ch.buff(ConstantEffects.class);
		return c != null && (c.mask & (1 << i)) != 0;
	}

	public static void toggle(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch, int i, boolean on) {
		ConstantEffects c = Buff.affect(ch, ConstantEffects.class);
		if (on) c.mask |= 1 << i; else c.mask &= ~(1 << i);
		if (c.mask == 0) c.detach(); else c.apply();
	}

	private void apply() {
		if ((mask & 1) != 0 && target.buff(Bleeding.class) == null) Buff.affect(target, Bleeding.class).set(3);
		if ((mask & 2) != 0) { Poison p = target.buff(Poison.class); if (p == null || p.cooldown() < 2) Buff.affect(target, Poison.class).set(3); }
		if ((mask & 4) != 0) Buff.prolong(target, Wounds.Dread.class, 2f);
		if ((mask & 8) != 0) Buff.prolong(target, Wounds.Hurt.class, 2f);
		if ((mask & 16) != 0) Buff.prolong(target, Cripple.class, 2f);
		if ((mask & 32) != 0) Buff.prolong(target, Wounds.Nausea.class, 2f);
	}

	@Override
	public boolean act() {
		if (target.isAlive()) apply();
		spend(TICK);
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("mask", mask);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		mask = bundle.getInt("mask");
	}
}
