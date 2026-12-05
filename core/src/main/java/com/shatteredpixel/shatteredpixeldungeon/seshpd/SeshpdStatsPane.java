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
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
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

	//icons: damage, accuracy, evasion, defense, speed, hunger, thirst, visibility
	private static final int[] ICONS = {BuffIndicator.WEAPON, BuffIndicator.MARK, BuffIndicator.MARK,
			BuffIndicator.ARMOR, BuffIndicator.HASTE, BuffIndicator.HUNGER, BuffIndicator.HUNGER, BuffIndicator.SHADOWS, BuffIndicator.VERTIGO};
	private static final int ROWS = ICONS.length;

	private ColorBlock bg;
	private BuffIcon[] icons;          //created in createChildren (runs before field initialisers)
	private RenderedTextBlock[] texts;
	private float timer = 0;
	private String last = "";
	private int shown = 0;

	@Override
	protected void createChildren() {
		bg = new ColorBlock(1, 1, 0x88000000);
		add(bg);
		icons = new BuffIcon[ROWS];
		texts = new RenderedTextBlock[ROWS];
		for (int i = 0; i < ROWS; i++) {
			icons[i] = new BuffIcon(ICONS[i], false);
			if (i == 2) icons[i].hardlight(0.3f, 0.6f, 1f);   // evasion: blue target
			if (i == 6) icons[i].hardlight(0.35f, 0.65f, 1f); // thirst: blue
			add(icons[i]);
			texts[i] = PixelScene.renderTextBlock(6);
			add(texts[i]);
		}
	}

	@Override
	protected void layout() {
		float w = 0;
		float yy = y + 2;
		for (int i = 0; i < ROWS; i++) {
			boolean vis = i < shown;
			icons[i].visible = texts[i].visible = vis;
			if (!vis) continue;
			icons[i].x = x + 2;
			icons[i].y = yy;
			PixelScene.align(icons[i]);
			texts[i].setPos(x + 2 + icons[i].width() + 2, yy + (icons[i].height() - texts[i].height()) / 2f);
			PixelScene.align(texts[i]);
			w = Math.max(w, texts[i].right() - x);
			yy += Math.max(icons[i].height(), texts[i].height()) + 1;
		}
		bg.x = x;
		bg.y = y;
		bg.size(w + 2, yy - y + 1);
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
		String[] rows;
		try {
			rows = describe(Dungeon.hero);
		} catch (Throwable t) {
			return;
		}
		String key = String.join("|", rows);
		if (!key.equals(last)) {
			last = key;
			shown = rows.length;
			for (int i = 0; i < rows.length; i++) texts[i].text(rows[i]);
			layout();
		}
	}

	/** 959: the same rows inside the hero window's buff tab (always shown there, even with the pane off) */
	public static float addRows(Component content, float pos, float width) {
		String[] rows;
		try { rows = describe(Dungeon.hero); } catch (Throwable t) { return pos; }
		for (int i = 0; i < rows.length && i < ROWS; i++) {
			if (rows[i] == null || rows[i].isEmpty()) continue;
			BuffIcon ic = new BuffIcon(ICONS[i], true);
			if (i == 2) ic.hardlight(0.3f, 0.6f, 1f);
			if (i == 6) ic.hardlight(0.35f, 0.65f, 1f);
			ic.x = 0; ic.y = pos;
			content.add(ic);
			RenderedTextBlock t = PixelScene.renderTextBlock(rows[i], 8);
			t.maxWidth((int) (width - ic.width() - 2));
			t.setPos(ic.width() + 2, pos + (ic.height() - t.height()) / 2f);
			PixelScene.align(t);
			content.add(t);
			pos += Math.max(ic.height(), t.height()) + 2;
		}
		if (Lamp.get() != null) {
			BuffIcon ic = new BuffIcon(BuffIndicator.LIGHT, true);
			if (!Lamp.heroLit()) ic.hardlight(0.4f, 0.4f, 0.4f);
			ic.x = 0; ic.y = pos;
			content.add(ic);
			RenderedTextBlock t = PixelScene.renderTextBlock(Lamp.heroLit() ? "Lampião _aceso_" : "Lampião apagado", 8);
			t.setPos(ic.width() + 2, pos + (ic.height() - t.height()) / 2f);
			PixelScene.align(t);
			content.add(t);
			pos += Math.max(ic.height(), t.height()) + 2;
		}
		return pos + 4;
	}

	static String[] describe(Hero h) {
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

		float wm = Wounds.damageMultiplier(h) * SeshpdStory.damageMult(h);
		dmin = Math.round(dmin * wm);
		dmax = Math.round(dmax * wm);

		// accuracy
		float acc = h.seshpdBaseAccuracy() * RingOfAccuracy.accuracyMultiplier(h);
		if (!unarmed && wep != null) acc *= wep.accuracyFactor(h, null);
		acc *= Wounds.accuracyMultiplier(h);
		acc *= Keepsakes.accuracyMult(h, wep);

		// evasion
		float eva = h.seshpdBaseEvasion() * RingOfEvasion.evasionMultiplier(h);
		if (h.paralysed > 0) eva /= 2;
		Armor arm = h.belongings.armor();
		if (arm != null) eva = arm.evasionFactor(h, eva);
		eva *= SeshpdStory.evasionMult(h);
		eva *= Wounds.evasionMultiplier(h);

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

		bmin = Math.round(bmin * SeshpdStory.defenseMult(h));
		bmax = Math.round(bmax * SeshpdStory.defenseMult(h));
		int speed = Math.round(h.speed() * 100);

		java.util.ArrayList<String> out = new java.util.ArrayList<>();
		out.add("Dano _" + dmin + "-" + dmax + "_");
		out.add("Precisão _" + Math.max(1, Math.round(acc)) + "_");
		out.add("Esquiva _" + Math.max(1, Math.round(eva)) + "_");
		out.add("Defesa _" + bmin + "-" + bmax + "_");
		out.add("Velocidade _" + speed + "%_");
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger hunger = h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class);
		if (hunger != null) {
			out.add("Fome _" + Math.round(100f * hunger.hunger() / com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.STARVING) + "%_");
		}
		Thirst thirst = h.buff(Thirst.class);
		if (thirst != null) {
			if (hunger == null) out.add("");
			out.add("Sede _" + Math.round(100f * thirst.level() / Thirst.PARCHED) + "%_");
		}
		if (Lighting.active()) {    //950: how easy our hero is to spot
			while (out.size() < 7) out.add("");
			out.add("Visibilidade _" + Shadows.visibility() + "%_" + (Shadows.hidden() ? " (nas sombras)" : ""));
		}
		Mind.Sanity san = h.buff(Mind.Sanity.class);
		if (san != null) {   //953: sanity
			while (out.size() < 8) out.add("");
			out.add("Mente _" + Math.round(san.value) + "%_" + (san.tier() == 0 ? "" : " (" + san.name().toLowerCase() + ")"));
		}
		return out.toArray(new String[0]);
	}
}
