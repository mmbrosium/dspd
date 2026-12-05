/*
 * seshpd - Pavor e Inanição: food that goes off.
 * Meat (and the dishes made from it) and fruits/vegetables have 3 charges, like throwing weapons. Every 200 steps in
 * the bag one charge goes; at 0 the food moves to the next stage and gets 3 charges again:
 *     limpa -> arriscada -> podre
 * Frozen food lasts 600 steps per charge, cooked food 400. It only starts going off once our hero picks it up.
 * On the floor: toxic/corrosive/stench gas rots it at once; food our hero left behind goes one stage further for
 * each floor change. Arriscada meat can be saved (water + a herb = carne cozida). Podre is only good as bait.
 * Rations, the pasty and other preserved food never go off.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Fresh {

	public static final int CHARGES = 3;
	public static final int LIMPA = 0, ARRISCADA = 1, PODRE = 2;

	/** floor changes so far in this run (saved with the run) */
	public static int floors = 0;
	private static int lastDepth = -1, lastBranch = -1;

	// ------------------------------------------------------------ per item

	public static boolean active(Food f) {
		return Pavor.active() && f.freshRate() > 0;
	}

	private static final int[] BASES = {
			ItemSpriteSheet.MEAT, ItemSpriteSheet.STEAK, ItemSpriteSheet.STEWED, ItemSpriteSheet.CARPACCIO,
			ItemSpriteSheet.MEAT_PIE, ItemSpriteSheet.SESHPD_APPLE, ItemSpriteSheet.SESHPD_CARROT, ItemSpriteSheet.SESHPD_POTATO };

	/** the icon of a food at a stage (the base icon when there is no drawn variant) */
	public static int icon(int base, int stage) {
		if (stage <= LIMPA) return base;
		for (int i = 0; i < BASES.length; i++) {
			if (BASES[i] == base) return ItemSpriteSheet.SESHPD_ROT + i * 2 + Math.min(stage, PODRE) - 1;
		}
		return base;
	}

	public static String stageName(Food f) {
		boolean fem = f.freshFem();
		return f.freshStage == LIMPA ? (fem ? "limpa" : "limpo") : f.freshStage == ARRISCADA ? (fem ? "arriscada" : "arriscado") : "podre";
	}

	public static String descLine(Food f) {
		if (!active(f)) return "";
		String s = "\n\nEstado: _" + stageName(f) + "_";
		if (f.freshStage < PODRE) {
			s += ", " + f.freshCharges + "/" + CHARGES + " cargas (1 carga a cada " + (int) f.freshRate() + " passos na mochila)";
			s += ". Faltam _" + stepsLeft(f) + " passos_ para " + (f.freshStage == LIMPA ? "começar a estragar" : "apodrecer")
					+ (f.freshBonus > 0 ? " (" + f.freshBonus + " deles vêm da erva)" : "");
		}
		s += ".";
		if (f.freshHerb != 0) {   //960
			s += "\n\nTem _" + Healing960.herbName(f.freshHerb) + "_ misturada: "
					+ (f.freshHerb == 1 ? "ao comer, recupera 15% da vida aos poucos." : f.freshHerb == 2 ? "ao comer, cura veneno, infecção e enjoo." : "ao comer, acalma a cabeça.");
		} else if (f.freshStage < PODRE) {
			s += "\n\nNo caldeirão: _uma erva + esta comida_ = dura mais " + Healing960.HERB_STEPS + " passos (e leva o efeito da erva).";
		}
		if (f.freshStage == ARRISCADA) {
			s += " Comer assim pode dar enjoo ou envenenar."
					+ (savable(f) ? " Com _água e uma erva_ dá para salvar: vira carne cozida." : "");
		} else if (f.freshStage == PODRE) {
			s += " Não tem mais salvação. Comer faz mal; jogada no chão, o cheiro _atrai inimigos_. No pote de alquimia vira _1 de energia_.";
		} else if (!f.freshTouched) {
			s += " Só começa a estragar depois que você pegar.";
		}
		return s;
	}

	/** 960: steps (in the bag) until the next stage */
	public static int stepsLeft(Food f) {
		int rate = (int) f.freshRate();
		return f.freshBonus + Math.max(0, f.freshCharges - 1) * rate + Math.max(0, rate - f.freshSteps);
	}

	/** can this food be saved with water + a herb (when arriscada)? */
	public static boolean savable(Food f) {
		return active(f) && f.freshStage == ARRISCADA && f.freshMeat();
	}

	/** energy left in food at a stage */
	public static float energyMult(Food f) {
		if (!active(f)) return 1f;
		return f.freshStage == ARRISCADA ? 0.8f : f.freshStage == PODRE ? 0.5f : 1f;
	}

	/** Food.execute: our hero ate it */
	public static void onEaten(Hero h, Food f) {
		if (!active(f)) return;
		if (f.freshHerb != 0) Healing960.herbEaten(h, f);   //960
		if (f.freshStage == ARRISCADA) {
			if (Random.Int(2) == 0) {
				Buff.prolong(h, Wounds.Nausea.class, 20f);
				GLog.w("Estava meio passada. Seu estômago revira.");
			} else if (Random.Int(4) == 0) {
				Buff.affect(h, Poison.class).set(2 + h.lvl / 4);
				GLog.w("Estava meio passada. Você não se sente bem.");
			}
		} else if (f.freshStage == PODRE) {
			Buff.prolong(h, Wounds.Nausea.class, 40f);
			Buff.affect(h, Poison.class).set(4 + h.lvl / 3);
			GLog.n("Estava podre! Você passa mal.");
		}
	}

	/** a stage forward: 3 charges again */
	public static void advance(Food f, int n) {
		if (n <= 0 || f.freshStage >= PODRE) return;
		f.freshStage = Math.min(PODRE, f.freshStage + n);
		f.freshCharges = CHARGES;
		f.freshSteps = 0;
	}

	/** a cooked/frozen version keeps how far gone the original was */
	public static Item carry(Item from, Item to) {
		if (from instanceof Food && to instanceof Food) {
			Food a = (Food) from, b = (Food) to;
			b.freshStage = a.freshStage;
			b.freshCharges = a.freshCharges;
			b.freshTouched = a.freshTouched;
			b.freshHerb = a.freshHerb;   //960: herb steps stack with the cooked food's own
			b.freshBonus = a.freshBonus;
		}
		return to;
	}

	// ------------------------------------------------------------ hooks

	/** Shadows.heroTurn: our hero moved one square */
	public static void step(Hero h) {
		if (!Pavor.active()) return;
		boolean any = false;
		for (Item i : h.belongings) {
			if (!(i instanceof Food)) continue;
			Food f = (Food) i;
			if (f.freshRate() <= 0 || f.freshStage >= PODRE) continue;
			f.freshTouched = true;
			any = true;
			if (f.freshBonus > 0) { f.freshBonus--; continue; }   //960: herb steps go first
			if (++f.freshSteps >= f.freshRate()) {
				f.freshSteps = 0;
				if (--f.freshCharges <= 0) {
					String before = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.capitalize(f.name());
					advance(f, 1);
					if (f.freshStage == ARRISCADA) GLog.w(before + ": começou a estragar.");
					else GLog.n(before + ": apodreceu.");
				}
				Item.updateQuickslot();
			}
		}
		if (any) Item.updateQuickslot();   //960: the step counter on the food icons
	}

	/** Shadows.heroTurn: food on the floor - gas rots it; and remember it was seen on this floor */
	public static void floorCheck() {
		if (!Pavor.active() || Dungeon.level == null) return;
		Blob tox = Dungeon.level.blobs.get(ToxicGas.class);
		Blob cor = Dungeon.level.blobs.get(CorrosiveGas.class);
		Blob sten = Dungeon.level.blobs.get(StenchGas.class);
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			if (heap.type != Heap.Type.HEAP) continue;
			boolean gas = gasAt(tox, heap.pos) || gasAt(cor, heap.pos) || gasAt(sten, heap.pos);
			for (Item i : heap.items) {
				if (!(i instanceof Food)) continue;
				Food f = (Food) i;
				if (!active(f)) continue;
				if (gas && f.freshStage < PODRE) {
					advance(f, PODRE);
					if (heap.sprite != null) heap.sprite.view(heap);
					if (Dungeon.level.heroFOV[heap.pos]) GLog.w("O gás apodrece a comida no chão.");
				}
				if (f.freshTouched) f.freshLeftAt = floors;
			}
		}
	}

	private static boolean gasAt(Blob b, int pos) {
		return b != null && b.volume > 0 && b.cur[pos] > 0;
	}

	/** GameScene.create: count floor changes, and age the food our hero left on this floor */
	public static void levelEntered() {
		if (!Pavor.active() || Dungeon.level == null) return;
		if (lastDepth != Dungeon.depth || lastBranch != Dungeon.branch) {
			if (lastDepth != -1) floors++;
			lastDepth = Dungeon.depth;
			lastBranch = Dungeon.branch;
		}
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			boolean changed = false;
			for (Item i : heap.items) {
				if (!(i instanceof Food)) continue;
				Food f = (Food) i;
				if (!active(f) || !f.freshTouched || f.freshLeftAt < 0 || f.freshLeftAt >= floors) continue;
				advance(f, Math.max(1, floors - f.freshLeftAt - 1));
				f.freshLeftAt = floors;
				changed = true;
			}
			if (changed) if (heap.sprite != null) heap.sprite.view(heap);
		}
	}

	/** rotten food thrown: the smell draws enemies that are not already after our hero */
	public static void bait(Food f, int cell) {
		if (!active(f) || f.freshStage < PODRE) return;
		int n = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY && m.state != m.HUNTING
					&& Dungeon.level.distance(m.pos, cell) <= 8) {
				m.beckon(cell);
				n++;
			}
		}
		if (n > 0) GLog.i("O cheiro de podre se espalha. Algo vem farejar.");
	}

	// ------------------------------------------------------------ save

	public static void reset() { floors = 0; lastDepth = -1; lastBranch = -1; }

	public static void save(Bundle b) {
		b.put("seshpd_fresh_floors", floors);
		b.put("seshpd_fresh_depth", lastDepth);
		b.put("seshpd_fresh_branch", lastBranch);
	}

	public static void load(Bundle b) {
		floors = b.getInt("seshpd_fresh_floors");
		lastDepth = b.contains("seshpd_fresh_depth") ? b.getInt("seshpd_fresh_depth") : -1;
		lastBranch = b.contains("seshpd_fresh_branch") ? b.getInt("seshpd_fresh_branch") : -1;
	}

	// ------------------------------------------------------------ saving arriscada meat

	public static final String AC_SAVE = "SESHPD_SAVE";

	/** arriscada meat + water + a single herb = a fresh carne cozida */
	public static void saveMeat(final Hero hero, final Food food) {
		if (!savable(food)) return;
		if (!Drinks.hasWater(hero)) {
			GLog.w("Para salvar a carne você precisa de _água_ (um frasco de água ou " + Drinks.FLASK_DEW + " gotas no cantil) e de uma _erva_.");
			return;
		}
		boolean anyHerb = false;
		for (Item i : hero.belongings.backpack.items) if (i instanceof Herb && ((Herb) i).single()) anyHerb = true;
		if (!anyHerb) {
			GLog.w("Para salvar a carne você precisa de uma _erva_ (vermelha, azul ou amarela) e de água.");
			return;
		}
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Cozinhar a carne com qual erva?"; }
			@Override public boolean itemSelectable(Item item) { return item instanceof Herb && ((Herb) item).single(); }
			@Override public void onSelect(Item item) {
				if (!(item instanceof Herb) || !savable(food) || !Drinks.hasWater(hero)) return;
				item.detach(hero.belongings.backpack);
				Drinks.useWater(hero);
				food.detach(hero.belongings.backpack);
				StewedMeat meat = new StewedMeat();
				meat.freshTouched = true;
				if (!meat.collect()) Dungeon.level.drop(meat, hero.pos).sprite.drop();
				GLog.p("Você ferve a carne com a erva. Ficou boa de novo: carne cozida.");
				Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.5f, 1.2f);
				hero.sprite.operate(hero.pos);
				hero.spendAndNext(2f);
			}
		});
	}
}
