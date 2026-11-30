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
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Permanent effect of the Large Dwarven Shard: part of the magic damage the hero takes
 * (from enemies and traps, except instant-kill traps) is absorbed and turned into charge
 * for a wand or an artifact (50/50). Better armour and more strength absorb more.
 */
public class BigShardBuff extends Buff {
	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	static boolean isMagic(Object src) {
		if (src == null) return false;
		if (src instanceof GrimTrap) return false;
		if (src instanceof Trap) return true;
		return AntiMagic.RESISTS.contains(src.getClass());
	}

	/** Fraction of magic damage absorbed: 1/3 base, grows with armour tier/level and strength, max 1/2. */
	static float fraction(Hero hero) {
		float eff = 1f;
		Armor a = hero.belongings.armor();
		if (a != null) eff += 0.08f * (a.tier - 1) + 0.03f * Math.max(0, a.buffedLvl());
		eff += 0.02f * Math.max(0, hero.STR() - 10);
		return Math.min(0.5f, eff / 3f);
	}

	/** Called from Hero.damage. Returns the damage the hero should actually take. */
	public static int absorb(Hero hero, int dmg, Object src) {
		if (dmg <= 0 || hero.buff(BigShardBuff.class) == null || !isMagic(src)) return dmg;

		int absorbed = Math.round(dmg * fraction(hero));
		if (absorbed <= 0) return dmg;

		ArrayList<Wand> wands = new ArrayList<>();
		for (Item i : hero.belongings) {
			if (i instanceof Wand && ((Wand) i).curCharges < ((Wand) i).maxCharges) wands.add((Wand) i);
		}
		ArrayList<Artifact.ArtifactBuff> artifacts = new ArrayList<>();
		for (Buff b : hero.buffs()) {
			if (b instanceof Artifact.ArtifactBuff && !((Artifact.ArtifactBuff) b).isCursed()) {
				artifacts.add((Artifact.ArtifactBuff) b);
			}
		}

		boolean toWand = Random.Int(2) == 0;
		if (toWand && wands.isEmpty()) toWand = false;
		if (!toWand && artifacts.isEmpty()) toWand = !wands.isEmpty();

		if (toWand) {
			// 10 absorbed damage = 1 wand charge
			Random.element(wands).gainCharge(absorbed / 10f);
		} else if (!artifacts.isEmpty()) {
			// each absorbed point = 2 turns of artifact recharge
			Random.element(artifacts).charge(hero, absorbed * 2f);
		}
		Item.updateQuickslot();
		return dmg - absorbed;
	}
}
