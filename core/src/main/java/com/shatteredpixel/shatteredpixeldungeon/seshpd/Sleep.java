/*
 * seshpd 962 - Pavor e Inanição: sleeping outside a bed.
 *  Hold the wait button with no enemy in sight and our hero falls asleep where he stands.
 *  Healing depends on the ground (grass best, water worst); hunger and thirst slow down (20%, 10% in a bed).
 *  An enemy showing up wakes him "still waking up" for 3 turns: no wands, no throwing.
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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Sleep {

	/** healing share of max HP per turn asleep, before the ground multiplier */
	public static final float HEAL_PER_TURN = 0.01f;

	public static float surface(int cell) {
		int t = Dungeon.level.map[cell];
		if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) return 1f;
		if (t == Terrain.WATER) return 0.3f;
		return 0.7f;
	}

	public static String surfaceName(int cell) {
		float s = surface(cell);
		return s >= 1f ? "na grama" : s <= 0.3f ? "na água" : "no chão";
	}

	public static boolean asleep(Char c) { return c != null && c.buff(Outside.class) != null; }

	/** Hunger/Thirst: how fast they grow */
	public static float hungerMult(Char c) {
		if (c == null) return 1f;
		if (c.buff(BedRest.class) != null) return 0.1f;
		if (c.buff(Outside.class) != null) return 0.2f;
		return 1f;
	}

	/** Char.stealth: tall grass hides a sleeper, water gives him away */
	public static float stealth(Char c) {
		if (!asleep(c)) return 0;
		int t = Dungeon.level.map[c.pos];
		if (t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) return 4f;
		if (t == Terrain.WATER) return -1.5f;
		return 0;
	}

	/** Regeneration: keep sleeping while still tired, even at full HP */
	public static boolean keepSleeping(Hero h) {
		if (!asleep(h)) return false;
		Moodles.Tiredness t = h.buff(Moodles.Tiredness.class);
		return t != null && t.points > 0;
	}

	/** Hero.act, every resting turn */
	public static void onRestTurn(Hero h) {
		if (!Pavor.active() || !h.resting || asleep(h) || Pavor.isSafeFloor()) return;
		if (h.visibleEnemies() > 0) return;
		Buff.affect(h, Outside.class);
		GLog.i("Você fecha os olhos e dorme ali mesmo, " + surfaceName(h.pos) + ".");
		GameScene.seshpdSleepShade(true);
	}

	/** wands and thrown weapons are refused while still waking up */
	public static boolean blocks(Hero h, Item item) {
		if (h == null || h.buff(Waking.class) == null) return false;
		if (item instanceof Wand || item instanceof MissileWeapon) {
			GLog.w("Você ainda está acordando. Não consegue mirar direito.");
			return true;
		}
		return false;
	}

	public static class Outside extends Buff {
		{ type = buffType.NEUTRAL; }
		private float partial = 0;

		@Override
		public boolean act() {
			if (!(target instanceof Hero)) { detach(); return true; }
			Hero h = (Hero) target;
			if (!h.resting || !h.isAlive()) { wake(false); return true; }
			if (h.visibleEnemies() > 0) { wake(true); return true; }
			float s = surface(h.pos);
			if (h.HP < h.HT) {
				partial += h.HT * HEAL_PER_TURN * s;
				if (partial >= 1) {
					int n = (int) partial;
					h.HP = Math.min(h.HT, h.HP + n);
					partial -= n;
				}
			}
			Moodles.Tiredness t = h.buff(Moodles.Tiredness.class);
			if (t != null) t.points = Math.max(0, t.points - Moodles.Tiredness.REST_RECOVERY * (2f * s / 0.7f - 1f));  // the extra over normal resting; 971: sleeping clears it twice as fast
			if (h.HP >= h.HT && (t == null || t.points <= 0)) {
				GLog.p("Você acorda descansado.");
				h.resting = false;
				wake(false);
				return true;
			}
			spend(TICK);
			return true;
		}

		public void wake(boolean enemy) {
			detach();
			GameScene.seshpdSleepShade(false);
			if (enemy && target instanceof Hero) {
				Buff.affect(target, Waking.class, Waking.DURATION);
				GLog.w("Você acorda num susto! Tem alguém por perto.");
				((Hero) target).interrupt();
			}
		}

		@Override public int icon() { return BuffIndicator.DROWSY; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.5f, 0.5f, 1f); }
		@Override public String name() { return "Dormindo"; }
		@Override public String desc() {
			return "Você está dormindo " + surfaceName(target.pos) + ". A vida volta "
					+ (surface(target.pos) >= 1f ? "bem" : surface(target.pos) <= 0.3f ? "devagar" : "normalmente")
					+ ", o cansaço passa e a fome e a sede andam bem mais devagar.\n\n"
					+ "Um inimigo por perto te acorda assustado. Dormir no mato alto esconde você; na água, é fácil ser notado.";
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("partial", partial); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); partial = b.getFloat("partial"); }
		@Override public void detach() { super.detach(); }
	}

	public static class Waking extends FlavourBuff {
		public static final float DURATION = 3f;
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.DROWSY; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.6f, 0.3f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		@Override public String name() { return "Ainda acordando"; }
		@Override public String desc() {
			return "Você acabou de acordar no susto. Ainda não consegue mirar: _sem varinhas e sem armas de arremesso_.\n\nPassa em " + dispTurns() + ".";
		}
	}

	/** a bed: hunger and thirst at 10% while sleeping in it */
	public static class BedRest extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
	}
}
