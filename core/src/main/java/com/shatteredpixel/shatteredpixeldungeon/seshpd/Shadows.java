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
	private static boolean told = false;   //966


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
		//951: the lamp burns per step
		if (lastPos >= 0 && h.pos != lastPos && Dungeon.level.adjacent(h.pos, lastPos)) {
			Lamp l = Lamp.get();
			if (!TestLevel.on()) {   //968: nothing is spent on the test map
				if (l != null) l.step();
				Fresh.step(h);
			}   //952: food goes off per step
		}
		Fresh.floorCheck();
		if (lastPos < 0) Lamp.ensure(h);
		lastPos = h.pos;
		acted = false;
		boolean hid = hidden();
		//966: said once per session only (the panel shows "nas sombras"), it was flooding the log
		if (hid && !wasHidden && !told) { told = true; GLog.i("Você fica parado nas sombras. Fica difícil te ver (o painel mostra \"nas sombras\")."); }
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
		if (h.buff(Light.class) != null || Lamp.heroLit()) return false;   //951: a lit lamp gives you away
		if (h.buff(RareMobs.Exposed.class) != null) return false;          //953: black-mask light magic
		return Lighting.ambientAt(h.pos) < DARK;
	}

	/** is this character our hero, hidden in the shadows? */
	public static boolean hides(Char c) {
		return c == Dungeon.hero && hidden();
	}

	/** 951: enemies notice a lit lamp in the dark more easily (x1.25 in the dark, x1.5 in pitch black) */
	public static float detectMult(Char c) {
		if (c == Dungeon.hero && c.buff(RareMobs.Exposed.class) != null) return 1.5f;   //953
		if (c != Dungeon.hero || !Lighting.active() || !Lamp.heroLit()) return 1f;
		float amb = Lighting.ambientAt(c.pos);
		return amb < 0.08f ? 1.5f : amb < DARK ? 1.25f : 1f;
	}

	/** 0..100: how easy our hero is to spot right now.
	 *  959: the dungeon's own lights alone give at most 75%, the lit lamp alone 75%, both together 100%. */
	public static int visibility() {
		Hero h = Dungeon.hero;
		if (h == null) return 100;
		if (!Lighting.active()) return 100;
		if (h.buff(Light.class) != null || h.buff(RareMobs.Exposed.class) != null) return 100;
		float amb = Lighting.ambientAt(h.pos);
		boolean litRoom = amb >= DARK;
		float v = 0.15f + 0.60f * Math.min(1f, amb);     // room light only: 15% .. 75%
		if (still < 1) v = Math.max(v, 0.45f);           // moving or fighting draws the eye
		if (Lamp.heroLit()) v = litRoom ? 1f : Math.max(v, 0.75f);
		if (hidden()) v = Math.min(v, 0.15f);
		return Math.round(Math.min(1f, v) * 100);
	}
}
