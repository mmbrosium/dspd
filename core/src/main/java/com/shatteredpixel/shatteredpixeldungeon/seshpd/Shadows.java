/*
 * seshpd - Pavor e Inanição: visibility. Standing still for a turn where no light reaches (our hero's own glow does
 * not count) hides the hero in the shadows: enemies only notice them when right next to them, and even then they
 * first wonder ("?") and have a harder time being sure.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Shadows {

	/** below this much light (without the hero's glow) a place counts as shadow */
	public static final float DARK = 0.25f;

	private static int lastPos = -1;
	private static int still = 0;
	private static float lastTurn = -1;
	private static boolean acted = false;
	private static boolean wasHidden = false;

	/** Hero.act: once per hero turn */
	public static void heroTurn(Hero h) {
		float now = Actor.now();
		if (now == lastTurn) return;
		lastTurn = now;
		if (h.pos == lastPos && !acted) still++;
		else still = 0;
		lastPos = h.pos;
		acted = false;
		boolean hid = hidden();
		if (hid && !wasHidden) GLog.i("Você fica parado nas sombras. Fica difícil te ver.");
		else if (!hid && wasHidden && still == 0 && Lighting.active()) GLog.i("Você sai das sombras.");
		wasHidden = hid;
	}

	/** our hero attacked (or did something loud): they are no longer hidden */
	public static void acted() {
		acted = true;
		still = 0;
		wasHidden = false;
	}

	/** a new floor or a loaded game: start counting again */
	public static void reset() {
		lastPos = -1; still = 0; lastTurn = -1; acted = false; wasHidden = false;
	}

	public static boolean hidden() {
		Hero h = Dungeon.hero;
		if (h == null || !Lighting.active() || still < 1) return false;
		if (h.buff(Light.class) != null) return false;
		return Lighting.ambientAt(h.pos) < DARK;
	}

	/** is this character our hero, hidden in the shadows? */
	public static boolean hides(Char c) {
		return c == Dungeon.hero && hidden();
	}

	/** 0..100: how easy our hero is to spot right now */
	public static int visibility() {
		Hero h = Dungeon.hero;
		if (h == null) return 100;
		float amb = Lighting.ambientAt(h.pos);
		if (h.buff(Light.class) != null) amb = 1f;
		float v = 0.15f + 0.85f * amb;
		if (still < 1) v = Math.max(v, 0.45f);      // moving or fighting draws the eye
		if (hidden()) v = Math.min(v, 0.15f);
		return Math.round(Math.min(1f, v) * 100);
	}
}
