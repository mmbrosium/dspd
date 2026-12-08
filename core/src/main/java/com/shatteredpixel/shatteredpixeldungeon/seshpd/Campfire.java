/*
 * seshpd 964 - Pavor e Inanição: the campfire, the neutral light of every floor.
 *
 * One campfire per ordinary floor. It never goes out (it is the sign of a resting place).
 * While our hero stands within 2 squares of it (a 5x5 circle without its corners), with no enemy in view,
 * it gives back up to 5% of EACH attribute: life, hunger, thirst, mind and tiredness - once per campfire.
 * What an attribute does not need (it is already full) goes to the ones that still do.
 * Once spent it says so: you are not meant to stay. After taking the Amulet it no longer warms you.
 * Tapping it: cook raw meat, or throw something in the fire. Examining it shows what it can still give.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.HashMap;

public class Campfire {

	public static final String[] ATTR = {"Vida", "Fome", "Sede", "Mente", "Cansaço"};
	public static final int N = 5;
	/** what each campfire can give back of every attribute, in % */
	public static final float SHARE = 5f;
	/** how much (in %) each attribute in need gets per turn */
	public static final float RATE = 0.5f;
	/** flags kept after the shares: [N] greeted, [N+1] told it is spent */
	private static final int SLOTS = N + 2;

	private static float partialHP = 0;

	// ------------------------------------------------------------ the reserves (kept in the level's Scenery blob)

	static float[] pool(int cell, boolean create) {
		Scenery b = Scenery.get();
		if (b == null) return null;
		float[] p = b.fires.get(cell);
		if (p == null && create) {
			p = new float[SLOTS];
			for (int a = 0; a < N; a++) p[a] = SHARE;
			b.fires.put(cell, p);
		}
		return p;
	}

	static void store(HashMap<Integer, float[]> fires, Bundle bundle) {
		int[] cells = new int[fires.size()];
		float[] vals = new float[fires.size() * SLOTS];
		int i = 0;
		for (HashMap.Entry<Integer, float[]> e : fires.entrySet()) {
			cells[i] = e.getKey();
			System.arraycopy(e.getValue(), 0, vals, i * SLOTS, SLOTS);
			i++;
		}
		bundle.put("seshpd_fire_cells", cells);
		bundle.put("seshpd_fire_vals", vals);
	}

	static void restore(HashMap<Integer, float[]> fires, Bundle bundle) {
		fires.clear();
		if (!bundle.contains("seshpd_fire_cells")) return;
		int[] cells = bundle.getIntArray("seshpd_fire_cells");
		float[] vals = bundle.getFloatArray("seshpd_fire_vals");
		for (int i = 0; i < cells.length; i++) {
			float[] p = new float[SLOTS];
			System.arraycopy(vals, i * SLOTS, p, 0, SLOTS);
			fires.put(cells[i], p);
		}
	}

	// ------------------------------------------------------------ the attributes

	public static boolean amulet() {
		return Dungeon.hero != null && Dungeon.hero.belongings.getItem(Amulet.class) != null;
	}

	/** how much of an attribute is missing, in % (0 = full) */
	static float missing(Hero h, int a) {
		switch (a) {
			case 0: return 100f * (h.HT - h.HP) / Math.max(1, h.HT);
			case 1: { Hunger hu = h.buff(Hunger.class); return hu == null ? 0 : 100f * hu.hunger() / Hunger.STARVING; }
			case 2: { Thirst t = h.buff(Thirst.class); return t == null ? 0 : 100f * t.level() / Thirst.PARCHED; }
			case 3: return 100f * (Mind.MAX - Mind.value(h)) / Mind.MAX;
			default: { Moodles.Tiredness t = h.buff(Moodles.Tiredness.class); return t == null ? 0 : 100f * t.points / (3 * Moodles.Tiredness.STEP); }
		}
	}

	/** gives back pct % of an attribute */
	static void give(Hero h, int a, float pct) {
		switch (a) {
			case 0:
				partialHP += pct / 100f * h.HT;
				if (partialHP >= 1) { int hp = (int) partialHP; partialHP -= hp; h.HP = Math.min(h.HT, h.HP + hp); }
				break;
			case 1: { Hunger hu = h.buff(Hunger.class); if (hu != null) hu.affectHunger(pct / 100f * Hunger.STARVING); break; }
			case 2: { Thirst t = h.buff(Thirst.class); if (t != null) t.relieve(pct / 100f * Thirst.PARCHED); break; }
			case 3: { Mind.Sanity s = Mind.get(h); if (s != null) s.change(pct / 100f * Mind.MAX); break; }
			default: { Moodles.Tiredness t = h.buff(Moodles.Tiredness.class); if (t != null) t.points = Math.max(0, t.points - pct / 100f * 3 * Moodles.Tiredness.STEP); }
		}
	}

	// ------------------------------------------------------------ every turn

	/** the campfire whose warmth reaches cell (within 2 squares, corners of the 5x5 left out), or -1 */
	public static int near(int cell) {
		if (Dungeon.level == null) return -1;
		int w = Dungeon.level.width(), cx = cell % w, cy = cell / w;
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				if (dx * dx + dy * dy > 5) continue;
				int x = cx + dx, y = cy + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int c = x + y * w;
				if (Scenery.typeAt(c) == SceneryDefs.CAMPFIRE_) return c;
			}
		}
		return -1;
	}

	/** Moodles: called once per hero turn */
	public static void tick(Hero h) {
		if (!Pavor.active() || !h.isAlive()) return;
		int fire = near(h.pos);
		if (fire < 0) return;
		float[] p = pool(fire, true);
		if (p == null) return;
		if (amulet()) {
			if (p[N] < 2) { p[N] = 2; GLog.w("Com o Amuleto em mãos, o calor da fogueira já não te alcança."); }
			return;
		}
		if (h.visibleEnemies() > 0) return;

		float[] need = new float[N];
		boolean any = false;
		for (int a = 0; a < N; a++) { need[a] = missing(h, a); if (need[a] > 0.01f) any = true; }
		if (!any) return;

		float total = 0;
		for (int a = 0; a < N; a++) total += p[a];
		if (total <= 0.001f) {
			if (p[N + 1] == 0) {
				p[N + 1] = 1;
				GLog.w("A fogueira já te deu tudo o que podia. Talvez devêssemos nos aprofundar na masmorra...");
			}
			return;
		}

		boolean gave = false;
		for (int a = 0; a < N; a++) {
			if (need[a] <= 0.01f) continue;
			float want = Math.min(RATE, need[a]);
			float got = Math.min(want, p[a]);
			p[a] -= got;
			//what the full attributes do not need goes to this one
			for (int b = 0; b < N && got < want; b++) {
				if (b == a || need[b] > 0.01f || p[b] <= 0) continue;
				float more = Math.min(want - got, p[b]);
				p[b] -= more; got += more;
			}
			if (got > 0) { give(h, a, got); gave = true; }
		}
		if (gave) {
			if (p[N] == 0) { p[N] = 1; GLog.p("Você se aquece perto da fogueira. O corpo e a cabeça descansam um pouco."); }
			if (h.sprite != null && Dungeon.level.heroFOV[h.pos] && com.watabou.utils.Random.Int(4) == 0)
				h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
	}

	// ------------------------------------------------------------ examining and tapping

	/** extra lines for the examine window */
	public static String status(int cell) {
		if (amulet()) return "\n\nCom o Amuleto em mãos, o calor da fogueira já não te alcança.";
		float[] p = pool(cell, false);
		StringBuilder sb = new StringBuilder("\n\nFique a até 2 passos dela, sem inimigos à vista, para recuperar.\n_O calor ainda pode te dar:_");
		float total = 0;
		for (int a = 0; a < N; a++) {
			float v = p == null ? SHARE : p[a];
			total += v;
			sb.append("\n").append(ATTR[a]).append(": ").append(Math.round(v * 10) / 10f).append("%");
		}
		if (total <= 0.001f) return "\n\nA fogueira já te deu tudo o que podia. Talvez devêssemos nos aprofundar na masmorra...";
		sb.append("\n\nO que já estiver cheio passa para o que ainda falta.");
		return sb.toString();
	}

	/** tap: cook or throw something in the fire */
	public static void menu(final Hero hero, final int cell) {
		final String text = status(cell);
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {   //windows are built on the render thread
			@Override
			public void call() {
				GameScene.show(new WndOptions(Scenery.image(SceneryArt.CAMPFIRE), "Fogueira", text, "Cozinhar", "Jogar no fogo") {
					@Override
					protected void onSelect(int index) {
						if (index == 0) cook(hero, cell); else burn(hero, cell);
					}
				});
			}
		});
	}

	static boolean raw(Item i) {
		return i instanceof MysteryMeat || i instanceof FrozenCarpaccio;
	}

	static void cook(final Hero hero, final int cell) {
		boolean any = false;
		for (Item i : hero.belongings) if (raw(i)) any = true;
		if (!any) { GLog.w("Você não tem nada cru para assar. Carne crua (de rato, de bruto...) assa aqui."); return; }
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Assar o quê?"; }
			@Override public boolean itemSelectable(Item item) { return raw(item); }
			@Override public void onSelect(Item item) {
				if (item == null || !raw(item)) return;
				Item one = item.detach(hero.belongings.backpack);
				ChargrilledMeat meat = (ChargrilledMeat) Fresh.carry(one, new ChargrilledMeat());
				if (!meat.collect()) Dungeon.level.drop(meat, hero.pos).sprite.drop();
				GLog.p("Você assa " + one.title() + " na fogueira. Agora é carne assada.");
				Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.5f, 1.1f);
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 4);
				hero.sprite.operate(cell);
				hero.spendAndNext(2f);
			}
		});
	}

	static void burn(final Hero hero, final int cell) {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Jogar o quê no fogo?"; }
			@Override public boolean itemSelectable(Item item) {
				return !item.isEquipped(hero) && !item.unique && !(item instanceof Amulet);
			}
			@Override public void onSelect(Item item) {
				if (item == null || item.isEquipped(hero) || item.unique || item instanceof Amulet) return;
				Item one = item.detach(hero.belongings.backpack);
				if (one == null) return;
				GLog.i("Você joga " + one.title() + " no fogo. As chamas estalam e sobem por um instante.");
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
				hero.sprite.operate(cell);
				hero.spendAndNext(1f);
			}
		});
	}
}
