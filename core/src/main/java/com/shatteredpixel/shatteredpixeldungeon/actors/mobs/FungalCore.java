/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FungalCoreSprite;

public class FungalCore extends Mob {

	{
		HP = HT = 300;
		spriteClass = FungalCoreSprite.class;

		EXP = 20;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.BOSS);

		immunities.add(ToxicGas.class);   //seshpd 954
		immunities.add(CorrosiveGas.class);
	}

	//seshpd 954: the core breathes out spores while you are near it: toxic, toxic, corrosive, again and again
	public static final int GAS_RANGE = 9;
	public static final int GAS_EVERY = 10;
	private int gasCycle = 0;
	private int gasTimer = 4;

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && Dungeon.hero.isAlive()
				&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= GAS_RANGE && --gasTimer <= 0) {
			gasTimer = GAS_EVERY;
			boolean corrosive = gasCycle % 3 == 2;
			gasCycle++;
			if (corrosive) {
				CorrosiveGas g = Blob.seed(pos, 220, CorrosiveGas.class);
				g.setStrength(3 + Dungeon.depth / 4, getClass());
				GameScene.add(g);
			} else {
				GameScene.add(Blob.seed(pos, 280, ToxicGas.class));
			}
			if (Dungeon.level.heroFOV[pos]) {
				GLog.w(corrosive ? "O cogumelo gigante solta uma nuvem de esporos CORROSIVOS!"
						: "O cogumelo gigante solta uma nuvem de esporos tóxicos.");
			}
		}
		return super.act();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("seshpd_gas_cycle", gasCycle);
		bundle.put("seshpd_gas_timer", gasTimer);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("seshpd_gas_cycle")) {
			gasCycle = bundle.getInt("seshpd_gas_cycle");
			gasTimer = bundle.getInt("seshpd_gas_timer");
		}
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		Blacksmith.Quest.beatBoss();
	}
}
