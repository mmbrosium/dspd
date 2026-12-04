/*
 * seshpd - Pavor e Inanição: hurt limbs (953).
 *  - braço machucado: -20% damage and accuracy, but not on surprise/stealth attacks
 *  - perna machucada: walks 25% slower
 * Strong blows (golems, brutes, statues, crabs...) and falling into a chasm can hurt a limb. A splint treats it;
 * left alone it heals in 300 turns. Everything stays above the 66% floor (Wounds).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Limbs {

	public static final int HEAL_TURNS = 300;

	/** Hero.attackSkill: is the attack being made a surprise one? (a hurt arm does not matter then) */
	public static boolean surprise = false;

	public static abstract class Hurt extends Buff {
		{ type = buffType.NEGATIVE; announced = true; }
		public int left = HEAL_TURNS;

		@Override
		public boolean act() {
			if (!Pavor.active() || --left <= 0) {
				if (target instanceof Hero) GLog.p(healed());
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		protected abstract String healed();

		@Override public float iconFadePercent() { return Math.max(0, (HEAL_TURNS - left) / (float) HEAL_TURNS); }
		@Override public String iconTextDisplay() { return Integer.toString(left); }

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("left", left); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); left = b.getInt("left"); }
	}

	public static class Arm extends Hurt {
		@Override public int icon() { return BuffIndicator.WEAKNESS; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.55f, 0.35f); }
		@Override public String name() { return "Braço machucado"; }
		@Override public String desc() {
			return "Seu braço está machucado. Seus golpes saem _20% mais fracos_ e _20% menos precisos_, "
					+ "menos nos _ataques surpresa_ (aí a força vem do jeito, não do braço).\n\n"
					+ "Uma _tala_ resolve. Sozinho, sara em " + left + " turnos.";
		}
		@Override protected String healed() { return "Seu braço sarou."; }
	}

	public static class Leg extends Hurt {
		@Override public int icon() { return BuffIndicator.CRIPPLE; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.55f, 0.35f); }
		@Override public String name() { return "Perna machucada"; }
		@Override public String desc() {
			return "Sua perna está machucada. Você anda _25% mais devagar_.\n\n"
					+ "Uma _tala_ resolve. Sozinha, sara em " + left + " turnos.";
		}
		@Override protected String healed() { return "Sua perna sarou."; }
	}

	public static void hurtArm(Hero h) {
		Arm a = Buff.affect(h, Arm.class);
		a.left = HEAL_TURNS;
		GLog.n("Seu braço foi machucado!");
	}

	public static void hurtLeg(Hero h) {
		Leg l = Buff.affect(h, Leg.class);
		l.left = HEAL_TURNS;
		GLog.n("Sua perna foi machucada!");
	}

	/** the splint: arm first, then leg. false = nothing to treat */
	public static boolean splint(Hero h) {
		Arm a = h.buff(Arm.class);
		if (a != null) { a.detach(); GLog.p("Você imobiliza o braço com a tala. Já dá para bater direito."); return true; }
		Leg l = h.buff(Leg.class);
		if (l != null) { l.detach(); GLog.p("Você imobiliza a perna com a tala. Já dá para andar direito."); return true; }
		return false;
	}

	public static float accuracyMult(Hero h) { return h.buff(Arm.class) != null && !surprise ? 0.8f : 1f; }
	public static float damageMult(Hero h) { return h.buff(Arm.class) != null && !surprise ? 0.8f : 1f; }
	public static float evasionMult(Hero h) { return 1f; }
	public static float speedMult(Hero h) { return h.buff(Leg.class) != null ? 0.75f : 1f; }
}
