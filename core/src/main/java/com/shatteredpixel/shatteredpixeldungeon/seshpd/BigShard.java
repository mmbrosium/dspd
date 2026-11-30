/*
 * seshpd - boss rewards.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** Dropped by DM-300 (in addition to the regular metal shards). */
public class BigShard extends Item {

	private static final String AC_ABSORB = "ABSORB";

	{
		image = ItemSpriteSheet.BIG_SHARD;
		stackable = true;
		defaultAction = AC_ABSORB;
		unique = true;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_ABSORB);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_ABSORB.equals(action) ? "ABSORVER" : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ABSORB.equals(action)) {
			if (hero.buff(BigShardBuff.class) != null) {
				GLog.w("Você já absorveu um estilhaço grande.");
				return;
			}
			detach(hero.belongings.backpack);
			Buff.affect(hero, BigShardBuff.class);
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			hero.spendAndNext(1f);
			GLog.p("O estilhaço se funde a você. Parte da magia que te atingir vai recarregar suas varinhas e artefatos.");
		}
	}



	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public int value() { return 80 * quantity; }
}
