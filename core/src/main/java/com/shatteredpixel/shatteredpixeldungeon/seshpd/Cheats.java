/*
 * seshpd 963 - editor switches (on/off): no negative effects, no damage at all, enemies never attack.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.HashMap;

public class Cheats extends Buff {

	public static final int INVINCIBLE = 0, INVULNERABLE = 1, PEACEFUL = 2;
	public static final String[] NAMES = {"Invencível (sem status ruins)", "Invulnerável (sem dano)", "Inimigos não atacam"};

	{ revivePersists = true; }

	public int mask = 0;

	public static boolean on(int flag) {
		Hero h = Dungeon.hero;
		if (h == null) return false;
		if ((flag == INVINCIBLE || flag == INVULNERABLE) && TestLevel.on()) return true;   //968: the test map hurts nobody
		Cheats c = h.buff(Cheats.class);
		return c != null && (c.mask & (1 << flag)) != 0;
	}

	public static void set(int flag, boolean v) {
		Hero h = Dungeon.hero;
		if (h == null) return;
		Cheats c = Buff.affect(h, Cheats.class);
		if (v) c.mask |= 1 << flag; else c.mask &= ~(1 << flag);
		if (c.mask == 0) c.detach();
		if (v && flag == INVINCIBLE) {   // clear what is already there
			for (Buff b : h.buffs().toArray(new Buff[0])) if (b.type == buffType.NEGATIVE) b.detach();
		}
	}

	private static final HashMap<Class, Boolean> NEG = new HashMap<>();

	/** Char.isImmune: our hero ignores every negative effect while invincible */
	public static boolean immune(Char ch, Class effect) {
		if (!(ch instanceof Hero) || effect == null || !Buff.class.isAssignableFrom(effect) || !on(INVINCIBLE)) return false;
		Boolean neg = NEG.get(effect);
		if (neg == null) {
			try { neg = ((Buff) Reflection.newInstance(effect)).type == buffType.NEGATIVE; } catch (Throwable t) { neg = false; }
			NEG.put(effect, neg);
		}
		return neg;
	}

	/** Hero.damage / Hero.die */
	public static boolean invulnerable(Char ch) { return ch instanceof Hero && on(INVULNERABLE); }

	/** Mob.canAttack */
	public static boolean peaceful(Char target) { return target instanceof Hero && on(PEACEFUL); }

	@Override public boolean act() { spend(TICK * 10); return true; }
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("mask", mask); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); mask = b.getInt("mask"); }
}
