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

	private static final float SCALE = 0.85f;

	private static final String KEY = "seshpd_stats_pane";

	private static boolean enabled = SPDSettings.getBoolean(KEY, true);

	public static boolean enabled() { return enabled; }

	//966: 3 modes - 0 icon + number (default), 1 short code + number ("VDA 100%"), 2 full names
	private static final String KEY_MODE = "seshpd_stats_mode";
	public static final String[] MODE_NAMES = {"Ícones", "Siglas", "Nomes"};
	private static int mode = SPDSettings.getInt(KEY_MODE, SPDSettings.getBoolean("seshpd_stats_names", false) ? 2 : 0, 0, 2);
	public static int mode() { return mode; }
	public static void setMode(int value) { mode = Math.max(0, Math.min(2, value)); SPDSettings.put(KEY_MODE, mode); forceRefresh = true; }
	public static boolean names() { return mode == 2; }
	private static boolean forceRefresh = false;
	//971: upper and lower case, easier to read; physical and magic evasion apart
	private static final String[] CODES = {"Dan", "Pre", "EsF", "EsM", "Def", "Vel", "VdA", "Fom", "Sed", "Vis", "Men", "Lam", "Car"};

	static String shortRow(String row, int i) {
		if (row == null || row.isEmpty()) return row;
		String v = compact(row);
		return mode == 1 && i < CODES.length ? CODES[i] + " " + v : v;
	}

	/** "Dano _1-8_" -> "_1-8_", "Lampião _aceso_ _719_ passos" -> "_719_", "Carga _9,9 kg / 20 kg_ (pesado)" -> "_9,9/20_" */
	static String compact(String row) {
		if (row == null || row.isEmpty()) return row;
		int b = row.lastIndexOf('_');
		int a = b > 0 ? row.lastIndexOf('_', b - 1) : -1;
		if (a < 0) return row;
		String v = row.substring(a + 1, b).replace(" kg", "").replace(" lb", "").replace(" / ", "/");
		return "_" + v + "_";
	}

	public static void setEnabled(boolean value) {
		enabled = value;
		SPDSettings.put(KEY, value);
	}

	//icons: damage, accuracy, evasion, defense, speed, attack speed, hunger, thirst, visibility, mind, lamp
	private static final int[] ICONS = {BuffIndicator.WEAPON, BuffIndicator.MARK, BuffIndicator.MARK, BuffIndicator.MARK,
			BuffIndicator.ARMOR, BuffIndicator.HASTE, BuffIndicator.FURY, BuffIndicator.HUNGER, BuffIndicator.HUNGER,
			BuffIndicator.SHADOWS, BuffIndicator.VERTIGO, BuffIndicator.LIGHT, BuffIndicator.WEAKNESS};
	private static final String[] TITLES = {"Dano", "Precisão", "Esquiva física", "Esquiva mágica", "Defesa", "Velocidade", "Velocidade de ataque",
			"Fome", "Sede", "Visibilidade", "Mente", "Lampião", "Carga"};
	/** 960: what each row means (tap a row in the hero window) */
	public static final String[] EXPLAIN = {
			"Quanto cada golpe seu tira de vida, do menor ao maior. Já conta arma, força, ferimentos e bônus da história.",
			"Chance de acertar um golpe nos inimigos deste andar (a média deles). O número ao lado é a precisão em pontos: "
					+ "quanto maior que a esquiva do inimigo, mais você acerta. Ferimentos e mente baixa reduzem.",
			"Chance de desviar de um golpe físico (mordida, espada, flecha) dos inimigos deste andar. "
					+ "O número ao lado é a esquiva em pontos. Armaduras pesadas, ferimentos e cansaço reduzem.",
			"Chance de desviar de magia (raios, feitiços, rajadas) dos inimigos deste andar. "
					+ "A magia mira com o dobro da precisão, por isso é bem mais difícil de evitar do que um golpe.",
			"Quanto a armadura bloqueia de cada golpe recebido (do menor ao maior). Força abaixo do pedido pela armadura reduz.",
			"Velocidade de movimento. 100% = um passo por turno. Perna machucada, cansaço e peso reduzem.",
			"Velocidade de ataque. 100% = um golpe por turno. Armas leves batem mais rápido, pesadas mais devagar.",
			"0% = satisfeito, 100% = morrendo de fome. Comer baixa. Com muita fome a vida para de voltar e depois cai.",
			"0% = matou a sede, 100% = desidratado. Beba água do odre (encha nas fontes). Com muita sede você fica fraco.",
			"O quanto os inimigos te enxergam. Só a luz do lugar: até 75%. Só o lampião aceso: 75%. Os dois juntos: 100%. "
					+ "Parado no escuro com o lampião apagado você se esconde nas sombras (15%).",
			"Sua sanidade. Cai ao ver inimigos que você teme, no escuro com o lampião apagado e em pânico. "
					+ "Volta na luz e com o lampião aceso (mais rápido com os dois) e muito mais no quarto seguro. "
					+ "Abaixo de 70% você fica inquieto, abaixo de 40% perturbado (sussurros e alucinações).",
			"Aceso: você enxerga no escuro, mas chama atenção. Apagado: só enxerga o que está ao seu lado, mas pode se esconder. "
					+ "Os passos mostram quanto o óleo ainda dura com ele aceso.",
			"Quanto peso você carrega e quanto aguenta. A capacidade vem da classe, da subclasse e da força (+1 kg por ponto acima de 10). "
					+ "Cada compartimento que você tem (sementes, pergaminhos, poções, varinhas, comida, armas, armaduras, relíquias) tira 5% do peso, até 35%. "
					+ "Até 40%: leve (+esquiva, +dano surpresa). 40-70%: normal. 70-100%: pesado (+dano físico com a força). "
					+ "100-125%: lento e cansa mais. 125-150%: muito lento, esquiva menos. Acima de 150%: não anda. Ouro não pesa."};
	private static final int ROWS = ICONS.length;
	private final boolean[] empty = new boolean[ROWS];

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
			tint(icons[i], i);
			add(icons[i]);
			icons[i].scale.set(SCALE);   //963: smaller panel (0.85)
			texts[i] = PixelScene.renderTextBlock(9);   //965: 9 at the right zoom = about the size approved on the PC
			//965 fix: keep the device zoom (the text is rendered at screen size); just shrink it by SCALE
			texts[i].zoom(SCALE / (float) Math.round(PixelScene.defaultZoom * com.watabou.utils.DeviceCompat.getRealPixelScaleX()));
			add(texts[i]);
		}
	}

	@Override
	protected void layout() {
		float w = 0;
		float yy = y + 2;
		for (int i = 0; i < ROWS; i++) {
			boolean vis = i < shown && !empty[i];   //960: rows with nothing to say leave no lone icon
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
		if (mode != 2) for (int i = 0; i < rows.length; i++) rows[i] = shortRow(rows[i], i);
		String key = String.join("|", rows) + mode;
		if (forceRefresh || !key.equals(last)) {
			forceRefresh = false;
			last = key;
			shown = rows.length;
			for (int i = 0; i < rows.length && i < ROWS; i++) {
				texts[i].text(rows[i]);
				empty[i] = rows[i] == null || rows[i].isEmpty();
				icons[i].resetColor();
				tint(icons[i], i);
			}
			layout();
		}
	}

	private static void tint(BuffIcon ic, int i) {
		if (i == 2) ic.hardlight(0.3f, 0.6f, 1f);    // evasion: blue target
		if (i == 3) ic.hardlight(0.75f, 0.4f, 1f);   //971: magic evasion: violet target
		if (i == 8) ic.hardlight(0.35f, 0.65f, 1f);  // thirst: blue
		if (i == 11 && !Lamp.heroLit()) ic.hardlight(0.4f, 0.4f, 0.4f);
		if (i == 9 && mode != 2 && Shadows.hidden()) ic.hardlight(0.55f, 0.4f, 0.9f);   //966: hidden in the shadows (purple eye)
		if (i == 12 && Dungeon.hero != null) {   //961: load tier colour
			int t = Weight.tier(Dungeon.hero);
			if (t == Weight.LIGHT) ic.hardlight(0.4f, 1f, 0.4f);
			else if (t == Weight.HEAVY) ic.hardlight(1f, 0.7f, 0.2f);
			else if (t > Weight.HEAVY) ic.hardlight(1f, 0.25f, 0.25f);
			else ic.resetColor();
		}
	}

	/** 959: the same rows inside the hero window's buff tab (always shown there, even with the pane off).
	 *  960: each row can be tapped: hits gets {top, bottom, row} */
	public static float addRows(Component content, float pos, float width, java.util.ArrayList<float[]> hits) {
		String[] rows;
		try { rows = describe(Dungeon.hero); } catch (Throwable t) { return pos; }
		for (int i = 0; i < rows.length && i < ROWS; i++) {
			if (rows[i] == null || rows[i].isEmpty()) continue;
			BuffIcon ic = new BuffIcon(ICONS[i], true);
			tint(ic, i);
			ic.x = 0; ic.y = pos;
			content.add(ic);
			RenderedTextBlock t = PixelScene.renderTextBlock(rows[i], 8);
			t.maxWidth((int) (width - ic.width() - 2));
			t.setPos(ic.width() + 2, pos + (ic.height() - t.height()) / 2f);
			PixelScene.align(t);
			content.add(t);
			float h = Math.max(ic.height(), t.height());
			if (hits != null) hits.add(new float[]{pos, pos + h, i});
			pos += h + 2;
		}
		return pos + 4;
	}

	/** 960: the explanation window of a row */
	public static void explain(int i) {
		BuffIcon ic = new BuffIcon(ICONS[i], true);
		tint(ic, i);
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(
				new com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage(ic, TITLES[i], EXPLAIN[i]));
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
		//971: as chances against this floor's enemies (Char.hit: uniform rolls, magic aims with twice the accuracy)
		float[] foe = foe();
		int a = Math.max(1, Math.round(acc)), e = Math.max(1, Math.round(eva));
		out.add("Precisão " + a + " _" + pct(hitChance(acc, foe[1])) + "%_");
		out.add("Esquiva física " + e + " _" + pct(1f - hitChance(foe[0], eva)) + "%_");
		out.add("Esquiva mágica _" + pct(1f - hitChance(2f * foe[0], eva)) + "%_");
		out.add("Defesa _" + bmin + "-" + bmax + "_");
		out.add("Velocidade _" + speed + "%_");
		out.add("Vel. de ataque _" + Math.round(100f / Math.max(0.05f, h.attackDelay())) + "%_");   //960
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
			while (out.size() < 9) out.add("");
			out.add("Visibilidade _" + Shadows.visibility() + "%_" + (Shadows.hidden() ? " (nas sombras)" : ""));
		}
		Mind.Sanity san = h.buff(Mind.Sanity.class);
		if (san != null) {   //953: sanity
			while (out.size() < 10) out.add("");
			out.add("Mente _" + Math.round(san.value) + "%_" + (san.tier() == 0 ? "" : " (" + san.name().toLowerCase() + ")"));
		}
		Lamp lamp = Lamp.get();
		if (lamp != null) {  //960: how long the oil lasts
			while (out.size() < 11) out.add("");
			out.add("Lampião " + (Lamp.heroLit() ? "_aceso_ " : "apagado ") + "_" + lamp.stepsLeft() + "_ passos");
		}
		if (Pavor.active()) {  //961: load
			while (out.size() < 12) out.add("");
			int t = Weight.tier(h);
			out.add("Carga _" + Weight.statsValue(h) + "_" + (t == Weight.NORMAL ? "" : " (" + Weight.tierName(t) + ")"));
		}
		return out.toArray(new String[0]);
	}

	/** 971: P(hit) when the attacker rolls U(0, acu) against U(0, def) */
	static float hitChance(float acu, float def) {
		if (acu <= 0) return 0f;
		if (def <= 0) return 1f;
		return acu >= def ? 1f - def / (2f * acu) : acu / (2f * def);
	}

	static int pct(float p) { return Math.round(100f * Math.max(0f, Math.min(1f, p))); }

	/** 971: average accuracy and evasion of the enemies on this floor (or a guess by depth when there are none) */
	static float[] foe() {
		Hero h = Dungeon.hero;
		float atk = 0, def = 0;
		int n = 0;
		if (Dungeon.level != null) {
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
				if (m.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY || !m.isAlive()) continue;
				if (m.properties().contains(com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS)) continue;
				try {
					atk += m.attackSkill(h);
					def += Math.max(m.defenseSkill, m.defenseSkill(h));   // asleep or unaware a mob reads 0 here
					n++;
				} catch (Throwable ignored) {}
			}
		}
		if (n == 0) {
			int d = Math.max(1, Dungeon.depth);
			return new float[]{8f + 1.5f * d, 2f + 1.2f * d};
		}
		return new float[]{atk / n, def / n};
	}
}
