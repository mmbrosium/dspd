/*
 * seshpd - Pavor e Inanição: our hero's lamp. Not an artifact: it burns oil.
 * Lighting or putting it out takes a turn and costs nothing. While lit it burns 1 drop every 150 steps (steps, not
 * turns: being fast burns the same per square). Starts at 3/3 drops, holds up to 10.
 *  - lit: our hero sees the dark around them, but stands out in it (no hiding in the shadows);
 *  - out: only a couple of steps into the dark can be seen, and our hero can hide.
 * Oil: drops on the floors (2 per floor), a flask in shops and one from the blacksmith.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Lamp extends Item {

	public static final String AC_TOGGLE = "TOGGLE";
	public static final int START = 3, MAX = 10, STEPS = 150;

	public int charges = START;
	public int max = START;
	public boolean lit = true;
	public int steps = 0;

	{
		image = ItemSpriteSheet.SESHPD_LAMP_LIT;
		defaultAction = AC_TOGGLE;
		unique = true;
		bones = false;
	}

	/** our hero's lamp, or null */
	public static Lamp get() {
		Hero h = Dungeon.hero;
		return h == null ? null : h.belongings.getItem(Lamp.class);
	}

	/** is our hero carrying a lit lamp? (true when Pavor is off: nothing changes then) */
	public static boolean heroLit() {
		if (!Pavor.active()) return true;
		Lamp l = get();
		return l != null && l.lit;
	}

	/** Pavor: makes sure our hero has one (new runs get it with the starting items, old saves on the first turn) */
	public static void ensure(Hero h) {
		if (Pavor.active() && h.belongings.getItem(Lamp.class) == null) {
			give();
		}
	}

	/** a new lamp in the bag, and in the first free quick slot */
	public static void give() {
		Lamp l = new Lamp();
		if (!l.collect()) return;
		for (int s = 0; s < com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE; s++) {
			if (Dungeon.quickslot.getItem(s) == null) {
				Dungeon.quickslot.setSlot(s, l);
				break;
			}
		}
	}

	@Override
	public String name() { return lit ? "lampião aceso" : "lampião apagado"; }

	@Override
	public String desc() {
		return "Um lampião de ferro e vidro, seu desde o começo. Queima óleo: _1 gota a cada " + STEPS + " passos_ enquanto aceso.\n\n"
				+ "_Aceso:_ você enxerga no escuro, mas chama atenção nele e não consegue se esconder nas sombras.\n"
				+ "_Apagado:_ no escuro você só enxerga o que está bem ao seu lado, mas pode se esconder.\n\n"
				+ "Acender ou apagar gasta 1 turno.\n\nÓleo: _" + charges + "/" + max + " gotas_ (máximo " + MAX + ").\n"
				+ "Com esse óleo dá para andar _" + stepsLeft() + " passos_ com ele aceso"
				+ (charges > 0 ? " (a gota atual dura mais " + (STEPS - steps) + ")." : ".")
				+ (lit ? "" : "\n\nEle está apagado agora.");
	}

	@Override
	public String status() { return charges + "/" + max; }

	@Override
	public int image() { return lit ? ItemSpriteSheet.SESHPD_LAMP_LIT : ItemSpriteSheet.SESHPD_LAMP_OFF; }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		actions.add(AC_TOGGLE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TOGGLE)) return lit ? "APAGAR" : "ACENDER";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TOGGLE)) {
			if (!lit && charges <= 0) {
				GLog.w("O lampião está sem óleo.");
				return;
			}
			lit = !lit;
			GLog.i(lit ? "Você acende o lampião." : "Você apaga o lampião. O escuro fecha em volta.");
			Sample.INSTANCE.play(lit ? Assets.Sounds.BURNING : Assets.Sounds.PUFF, 0.6f);
			changed();
			hero.spendAndNext(1f);
		}
	}

	/** light and sight must follow at once */
	private void changed() {
		updateQuickslot();
		Lighting.dirty();
		Dungeon.observe();
	}

	/** 953: put out by something else (shadow magic). Relighting costs a turn as usual. */
	public void snuff() {
		if (!lit) return;
		lit = false;
		Sample.INSTANCE.play(Assets.Sounds.PUFF, 0.6f);
		changed();
	}

	/** 960: how many more steps the oil lasts while lit */
	public int stepsLeft() { return Math.max(0, charges * STEPS - steps); }

	/** Shadows.heroTurn: our hero moved one square */
	public void step() {
		if (!lit) return;
		if (stepsLeft() == 21) GLog.w("Cuidado: o lampião vai se apagar em 20 passos!");
		if (++steps >= STEPS) {
			steps = 0;
			charges--;
			updateQuickslot();
			if (charges <= 0) {
				charges = 0;
				lit = false;
				GLog.n("O óleo acabou e o lampião se apaga.");
				changed();
			} else if (charges == 1) {
				GLog.w("O lampião está quase sem óleo.");
			}
		}
	}

	/** a drop of oil: fills one drop, or makes the lamp hold one more when it is full. false = no room at all */
	public boolean addDrop() {
		if (charges < max) charges++;
		else if (max < MAX) { max++; charges++; }
		else return false;
		updateQuickslot();
		return true;
	}

	/** a flask: refills up to 3 drops (does not make the lamp bigger). Returns how many went in. */
	public int addFlask() {
		int n = Math.min(3, max - charges);
		charges += n;
		updateQuickslot();
		return n;
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public int value() { return 0; }

	private static final String CHARGES = "charges", MAXC = "max", LIT = "lit", STEPSK = "steps";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGES, charges);
		bundle.put(MAXC, max);
		bundle.put(LIT, lit);
		bundle.put(STEPSK, steps);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		charges = bundle.getInt(CHARGES);
		max = Math.max(START, bundle.getInt(MAXC));
		lit = bundle.getBoolean(LIT);
		steps = bundle.getInt(STEPSK);
	}
}
