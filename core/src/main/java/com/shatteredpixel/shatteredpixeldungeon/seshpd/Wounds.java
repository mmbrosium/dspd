/*
 * seshpd - Pavor e Inanição: wounds and moodles caused by enemies.
 *   Laceration  (Laceração grande) - heavy bleeding that does not stop; sewing kit (a bandage turns it into bleeding)
 *   Infection   (Infecção)         - dirty wound, slow damage; alcohol cleans it. Untreated it becomes Parasites
 *   Parasites   (Corroendo por parasitas) - worse; alcohol to clean, then a bandage
 *   Hurt        (Machucado)        - a strong blow: less damage for a long while (beds will clear it)
 *   Nausea      (Enjoo)            - less accuracy for a short time
 *   Dread       (Pavor)            - less accuracy and damage for a short time
 * Bleeding, Cripple, Poison, Blindness... are the game's own buffs.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Wounds {

	// ------------------------------------------------------------ damage over time base

	public static abstract class Dot extends Buff {
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		protected float age = 0;      // turns since it started
		protected float partial = 0;  // accumulated damage

		/** damage per turn */
		protected abstract float rate();

		@Override
		public boolean act() {
			if (target.isAlive()) {
				age++;
				partial += rate();
				if (partial >= 1) {
					int d = (int) partial;
					partial -= d;
					//infection and parasites wear you down but never kill on their own
					if (!lethal()) d = Math.min(d, target.HP - 1);
					if (d > 0) target.damage(d, this);
					if (target == Dungeon.hero && !target.isAlive()) {
						Dungeon.fail(this);
						GLog.n("Você morreu dos ferimentos...");
					}
				}
				tick();
				spend(TICK);
			} else {
				detach();
			}
			return true;
		}

		protected void tick() {}

		protected boolean lethal() { return true; }

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("age", age);
			bundle.put("partial", partial);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			age = bundle.getFloat("age");
			partial = bundle.getFloat("partial");
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString((int) age);
		}
	}

	// ------------------------------------------------------------ Laceração grande

	public static class Laceration extends Dot {
		@Override
		protected float rate() {
			//about 1 HP every 2 turns early on, scaling with max HP
			return Math.max(0.5f, target.HT / 60f);
		}

		@Override
		public int icon() { return BuffIndicator.BLEEDING; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.55f, 0f, 0f); }

		@Override
		public String name() { return "Laceração grande"; }

		@Override
		public String desc() {
			return "Um corte fundo que não para de sangrar. Você perde vida a cada turno até costurar.\n\n"
					+ "_Kit de costura_ fecha o corte. Uma _bandagem_ só segura o sangramento por um tempo.";
		}
	}

	// ------------------------------------------------------------ Infecção

	public static class Infection extends Dot {
		public static final int TURNS_TO_PARASITES = 300;
		public boolean grave = false;

		@Override
		protected float rate() {
			return grave ? 1 / 18f : 1 / 30f;
		}

		@Override
		protected boolean lethal() { return false; }

		@Override
		protected void tick() {
			if (age >= TURNS_TO_PARASITES) {
				Parasites p = Buff.affect(target, Parasites.class);
				detach();
				if (target instanceof Hero) GLog.n("A ferida infeccionou de vez: você está corroendo por parasitas!");
			}
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("grave", grave);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			grave = bundle.getBoolean("grave");
		}

		@Override
		public int icon() { return BuffIndicator.POISON; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.5f, 0.1f); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(Math.max(0, TURNS_TO_PARASITES - (int) age));
		}

		@Override
		public String name() { return grave ? "Infecção grave" : "Infecção"; }

		@Override
		public String desc() {
			return "A ferida está suja e dói. Você perde vida devagar.\n\n"
					+ "Use _álcool_ para limpar (ou lave com água do odre ou da fonte para ganhar tempo). Se não tratar em " + Math.max(0, TURNS_TO_PARASITES - (int) age)
					+ " turnos, vira _Corroendo por parasitas_.";
		}
	}

	// ------------------------------------------------------------ Corroendo por parasitas

	public static class Parasites extends Dot {
		public boolean cleaned = false;

		@Override
		protected float rate() {
			return cleaned ? 1 / 30f : 1 / 12f;
		}

		@Override
		protected boolean lethal() { return false; }

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("cleaned", cleaned);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			cleaned = bundle.getBoolean("cleaned");
		}

		@Override
		public int icon() { return BuffIndicator.OOZE; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.25f, 0.6f); }

		@Override
		public String name() { return cleaned ? "Ferida limpa" : "Corroendo por parasitas"; }

		@Override
		public String desc() {
			if (cleaned) return "A ferida foi limpa, mas continua aberta. Use uma _bandagem_ para fechar.";
			return "Parasitas corroem a ferida aberta. Você perde vida a cada poucos turnos.\n\n"
					+ "Tratamento: primeiro _álcool_ para limpar, depois _bandagem_. Cada um gasta 1 turno.\n\nLavar com água (odre ou fonte) faz voltar a ser só uma infecção.";
		}
	}

	// ------------------------------------------------------------ moodles

	public static class Hurt extends FlavourBuff {
		public static final float DURATION = 300f;
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon() { return BuffIndicator.WEAKNESS; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.9f, 0.45f, 0.3f); }

		@Override
		public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }

		@Override
		public String name() { return "Machucado"; }

		@Override
		public String desc() {
			return "Você levou um golpe forte e está dolorido. Seu dano cai _15%_.\n\n"
					+ "Passa com o tempo (" + dispTurns() + "). Dormir numa cama também vai curar.";
		}
	}

	public static class Nausea extends FlavourBuff {
		public static final float DURATION = 15f;
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon() { return BuffIndicator.VERTIGO; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0.8f, 0.2f); }

		@Override
		public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }

		@Override
		public String name() { return "Enjoo"; }

		@Override
		public String desc() {
			return "O fedor revirou seu estômago. Sua precisão cai _20%_.\n\nPassa em " + dispTurns() + ".";
		}
	}

	public static class Dread extends FlavourBuff {
		public static final float DURATION = 10f;
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon() { return BuffIndicator.TERROR; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.3f, 0.9f); }

		@Override
		public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }

		@Override
		public String name() { return "Pavor"; }

		@Override
		public String desc() {
			return "Algo nessa criatura gela seu sangue. Precisão e dano caem _15%_.\n\nPassa em " + dispTurns() + ".";
		}
	}

	/** washing a dirty wound with water: parasites go back to a plain infection, an infection starts over.
	 *  Impure water may poison for 2 turns. Returns false if there was nothing to wash. */
	public static boolean wash(Hero hero, boolean impure) {
		Parasites par = hero.buff(Parasites.class);
		Infection inf = hero.buff(Infection.class);
		if (par == null && inf == null) return false;
		if (par != null) {
			par.detach();
			Buff.affect(hero, Infection.class);
			GLog.i("Você lava a ferida. Os parasitas saem, mas ela continua infeccionada.");
		} else {
			inf.age = 0;
			GLog.i("Você lava a ferida. A infecção não piora por enquanto.");
		}
		if (impure && com.watabou.utils.Random.Int(2) == 0) {
			Buff.affect(hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class).set(2f);
			GLog.w("A água suja te deixou enjoado...");
		}
		return true;
	}

	/** healing potion, well of health, healing darts...: removes all Pavor wounds and moodles */
	public static void cureAll(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch) {
		Buff.detach(ch, Laceration.class);
		Buff.detach(ch, Infection.class);
		Buff.detach(ch, Parasites.class);
		Buff.detach(ch, Hurt.class);
		Buff.detach(ch, Nausea.class);
		Buff.detach(ch, Dread.class);
	}

	// ------------------------------------------------------------ hooks used by Hero

	/** 951: all the penalties together never take damage, accuracy or evasion below this */
	public static final float FLOOR = 0.66f;

	/** the damaged weapon's own penalty (applied in Weapon/MeleeWeapon), so the floor can count it too */
	private static float wearMult(Hero h) {
		com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon w = h.belongings.attackingWeapon();
		return w instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon
				? Wear.mult(((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) w).seshpdWear) : 1f;
	}

	/** penalties m (with the weapon wear wm applied elsewhere): keeps m * wm >= FLOOR */
	private static float floored(float m, float wm) {
		if (wm <= 0) return m;
		return Math.max(FLOOR, m * wm) / wm;
	}

	public static float accuracyMultiplier(Hero h) {
		if (!Pavor.active()) return 1f; //966 vanilla gate
		float m = 1f;
		if (h.buff(Nausea.class) != null) m *= 0.8f;
		if (h.buff(Dread.class) != null) m *= 0.85f;
		m *= Moodles.accuracyMult(h);
		m *= Limbs.accuracyMult(h);
		m *= Mind.accuracyMult(h);   //953: sanity
		return floored(m, wearMult(h));
	}

	public static float damageMultiplier(Hero h) {
		if (!Pavor.active()) return 1f; //966 vanilla gate
		float m = 1f;
		if (h.buff(Hurt.class) != null) m *= 0.85f;
		if (h.buff(Dread.class) != null) m *= 0.85f;
		m *= Moodles.damageMult(h);
		m *= Limbs.damageMult(h);
		m *= Drinks.damageMult(h);   //952: tipsy
		return floored(m, wearMult(h));
	}

	/** Moodles.evasionMult and the like: evasion penalties, floored */
	public static float evasionMultiplier(Hero h) {
		if (!Pavor.active()) return 1f; //966 vanilla gate
		return Math.max(FLOOR, Moodles.evasionMult(h) * Limbs.evasionMult(h) * Drinks.evasionMult(h));
	}
}
