/*
 * seshpd - Pavor e Inanição: thirst. Works like hunger, starts a little later, same pace.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Thirst extends Buff {

	//hunger warns at 300 and starves at 450; thirst comes a bit later at the same pace
	public static final float THIRSTY = 360f;
	public static final float PARCHED = 510f;

	/** thirst removed by one sip from the waterskin */
	public static final float PER_SIP = 60f;

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private float level;
	private float partialDamage;
	/** 964: after drinking, thirst stays still for a while */
	private int pause;
	public static final int DRINK_PAUSE = 15;

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("level", level);
		bundle.put("partialDamage", partialDamage);
		bundle.put("pause", pause);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		level = bundle.getFloat("level");
		partialDamage = bundle.getFloat("partialDamage");
		pause = bundle.getInt("pause");
	}

	@Override
	public boolean act() {
		if (!Pavor.active()) {
			detach();
			return true;
		}
		if (Dungeon.level.locked || SPDSettings.intro() || Pavor.isSafeFloor()
				|| target.buff(ScrollOfChallenge.ChallengeArena.class) != null) {
			spend(TICK);
			return true;
		}
		if (target.isAlive() && target instanceof Hero) {
			Hero hero = (Hero) target;
			//runs started before tiredness/panic existed get them now
			if (hero.buff(Moodles.Tiredness.class) == null) Buff.affect(hero, Moodles.Tiredness.class);
			if (hero.buff(Moodles.Panic.class) == null) Buff.affect(hero, Moodles.Panic.class);
			Mind.ensure(hero);   //953
			if (isParched()) {
				partialDamage += target.HT / 1000f;
				if (partialDamage > 1) {
					target.damage((int) partialDamage, this);
					partialDamage -= (int) partialDamage;
				}
			} else {
				float gain = com.shatteredpixel.shatteredpixeldungeon.items.armor.SeshpdArmorPerks.hungerMult(hero) * Sleep.hungerMult(hero); //seshpd: placas de couro; 962 asleep
				if (pause > 0) { pause--; gain = 0; }                         //964: just drank
				float newLevel = level + gain;
				if (newLevel >= PARCHED) {
					GLog.n("Você está sedento! A garganta arde.");
					hero.damage(1, this);
					hero.interrupt();
					newLevel = PARCHED;
				} else if (newLevel >= THIRSTY && level < THIRSTY) {
					GLog.w("Você está com sede.");
				}
				level = newLevel;
			}
			spend(TICK);
		} else {
			diactivate();
		}
		return true;
	}

	public void quench(float amount) {
		float old = level;
		level = Math.max(0, level - amount);
		if (amount > 0) pause = DRINK_PAUSE;   //964
		if (old >= THIRSTY && level < THIRSTY) GLog.p("Sua sede passou.");
		BuffIndicator.refreshHero();
	}

	/** 964: the campfire's warmth - eases thirst without the after-drink pause */
	public void relieve(float amount) {
		level = Math.max(0, level - amount);
		BuffIndicator.refreshHero();
	}

	public float level() {
		return level;
	}

	/** 964: turns left before thirst grows again */
	public int pause() { return pause; }

	public boolean isThirsty() {
		return level >= THIRSTY;
	}

	public boolean isParched() {
		return level >= PARCHED;
	}

	/** sips needed to fully quench */
	public int sipsNeeded() {
		return (int) Math.ceil(level / PER_SIP - 0.01f);
	}

	@Override
	public int icon() {
		if (level < THIRSTY) return BuffIndicator.NONE;
		return level < PARCHED ? BuffIndicator.HUNGER : BuffIndicator.STARVATION;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.35f, 0.65f, 1f);
	}

	@Override
	public String name() {
		return level < PARCHED ? "Com sede" : "Sedento";
	}

	@Override
	public String desc() {
		if (level < PARCHED) {
			return "Sua boca está seca. Beba do odre logo, ou a sede vai começar a machucar.\n\n"
					+ "Encha o odre nas fontes (cuidado: a água pode estar contaminada).";
		}
		return "Você está sedento e perdendo vida aos poucos. Beba água o quanto antes!";
	}
}
