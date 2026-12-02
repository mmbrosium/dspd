/*
 * seshpd - small live panel under the hero portrait: damage, accuracy, evasion, defense, speed.
 * Values follow the same formulas the game uses (rings, armour, weapon, strength), without side effects.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

public class SeshpdStatsPane extends Component {

	private static final String KEY = "seshpd_stats_pane";

	private static boolean enabled = SPDSettings.getBoolean(KEY, true);

	public static boolean enabled() { return enabled; }

	public static void setEnabled(boolean value) {
		enabled = value;
		SPDSettings.put(KEY, value);
	}

	private ColorBlock bg;
	private RenderedTextBlock text;
	private float timer = 0;
	private String last = "";

	@Override
	protected void createChildren() {
		bg = new ColorBlock(1, 1, 0x88000000);
		add(bg);
		text = PixelScene.renderTextBlock(6);
		add(text);
	}

	@Override
	protected void layout() {
		text.setPos(x + 2, y + 2);
		PixelScene.align(text);
		bg.x = x;
		bg.y = y;
		bg.size(text.width() + 4, text.height() + 4);
		width = bg.width();
		height = bg.height();
	}

	@Override
	public synchronized void update() {
		super.update();
		visible = enabled && Dungeon.hero != null;
		if (!visible) return;
		timer -= Game.elapsed;
		if (timer > 0) return;
		timer = 0.2f;
		String s;
		try {
			s = describe(Dungeon.hero);
		} catch (Throwable t) {
			s = last;
		}
		if (!s.equals(last)) {
			last = s;
			text.text(s);
			layout();
		}
	}

	static String describe(Hero h) {
		KindOfWeapon wep = h.belongings.attackingWeapon();
		boolean unarmed = RingOfForce.fightingUnarmed(h);

		// damage
		int dmin, dmax;
		if (!unarmed && wep != null) {
			dmin = wep.min();
			dmax = wep.max();
			if (wep instanceof MeleeWeapon) {
				dmin = ((MeleeWeapon) wep).augment.damageFactor(dmin);
				dmax = ((MeleeWeapon) wep).augment.damageFactor(dmax);
				int exStr = h.STR() - ((MeleeWeapon) wep).STRReq();
				if (exStr > 0) dmax += exStr;
			}
		} else {
			dmin = 1;
			dmax = Math.max(h.STR() - 8, 1);
		}

		float wm = Wounds.damageMultiplier(h);
		dmin = Math.round(dmin * wm);
		dmax = Math.round(dmax * wm);

		// accuracy
		float acc = h.seshpdBaseAccuracy() * RingOfAccuracy.accuracyMultiplier(h);
		if (!unarmed && wep != null) acc *= wep.accuracyFactor(h, null);
		acc *= Wounds.accuracyMultiplier(h);

		// evasion
		float eva = h.seshpdBaseEvasion() * RingOfEvasion.evasionMultiplier(h);
		if (h.paralysed > 0) eva /= 2;
		Armor arm = h.belongings.armor();
		if (arm != null) eva = arm.evasionFactor(h, eva);

		// defense (blocking)
		int bmin = 0, bmax = 0;
		if (arm != null) {
			bmin = arm.DRMin();
			bmax = arm.DRMax();
			if (h.STR() < arm.STRReq()) {
				bmin = Math.max(0, bmin - 2 * (arm.STRReq() - h.STR()));
				bmax = Math.max(0, bmax - 2 * (arm.STRReq() - h.STR()));
			}
		}
		if (!unarmed && h.belongings.weapon() instanceof Weapon) {
			int w = h.belongings.weapon().defenseFactor(h);
			bmax += Math.max(0, w);
		}

		int speed = Math.round(h.speed() * 100);

		return "Dano _" + dmin + "-" + dmax + "_\n"
				+ "Precisão _" + Math.max(1, Math.round(acc)) + "_\n"
				+ "Esquiva _" + Math.max(1, Math.round(eva)) + "_\n"
				+ "Defesa _" + bmin + "-" + bmax + "_\n"
				+ "Velocidade _" + speed + "%_";
	}
}
