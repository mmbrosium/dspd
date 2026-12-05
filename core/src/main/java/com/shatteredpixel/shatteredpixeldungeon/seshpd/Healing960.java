/*
 * seshpd 960 - Pavor e Inanição: the healing rework.
 *  - junk materials found by searching tall grass (green glint): worth alchemy energy; clay/mud make flasks
 *  - flasks are made in the alchemy pot (clay + water from the waterskin)
 *  - herb potions (herb + empty flask) heal over time, never at once
 *  - the Potion of Healing can be split into 2 lesser potions
 *  - a single herb + perishable food: lasts 150 steps more
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Healing960 {

	/** water a flask/mud recipe takes from the waterskin */
	public static final int WATER = 3;
	/** steps a herb adds to perishable food */
	public static final int HERB_STEPS = 150;

	/** regeneration: total amount healed over time (25% of what is left each turn, at least 1) */
	public static void regen(Hero h, int amount) {
		Buff.affect(h, Healing.class).setHeal(Math.max(1, amount), 0.25f, 1);
		h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(
				com.shatteredpixel.shatteredpixeldungeon.effects.Speck.HEALING), 3);
	}

	// ================================================================ junk materials

	public static abstract class Junk extends Item {
		{ stackable = true; }
		protected int energy = 1;
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int energyVal() { return energy * quantity; }
		@Override public int value() { return 2 * quantity; }
		protected String use() { return "No caldeirão de alquimia vira _" + energy + " de energia_."; }
		@Override public String desc() { return look() + "\n\n" + use(); }
		protected abstract String look();
	}

	public static class Stick extends Junk {
		{ image = ItemSpriteSheet.SESHPD_STICK; }
		@Override public String name() { return "graveto"; }
		@Override protected String look() { return "Um galho seco e torto, achado no meio do mato."; }
	}
	public static class StoneChips extends Junk {
		{ image = ItemSpriteSheet.SESHPD_STONE_CHIPS; }
		@Override public String name() { return "lascas de pedra"; }
		@Override protected String look() { return "Pedaços afiados que se soltaram das paredes."; }
	}
	public static class Gravel extends Junk {
		{ image = ItemSpriteSheet.SESHPD_GRAVEL; }
		@Override public String name() { return "cascalho"; }
		@Override protected String look() { return "Um punhado de pedrinhas miúdas."; }
	}
	public static class Flint extends Junk {
		{ image = ItemSpriteSheet.SESHPD_FLINT; energy = 2; }
		@Override public String name() { return "pederneira"; }
		@Override protected String look() { return "Uma pedra escura e lisa que solta faísca quando batida no ferro."; }
	}
	public static class Straw extends Junk {
		{ image = ItemSpriteSheet.SESHPD_STRAW; }
		@Override public String name() { return "palha"; }
		@Override protected String look() { return "Um feixe de palha seca, amarrado com mais palha."; }
	}
	public static class Clay extends Junk {
		{ image = ItemSpriteSheet.SESHPD_CLAY; }
		@Override public String name() { return "argila"; }
		@Override protected String look() { return "Um bolo de argila avermelhada, macia e fria."; }
		@Override protected String use() {
			return "No caldeirão: _argila + água do odre_ (" + WATER + " goles) vira um _frasco vazio_ (1 de energia). "
					+ "Sozinha vira " + energy + " de energia.";
		}
	}
	public static class Barro extends Junk {
		{ image = ItemSpriteSheet.SESHPD_BARRO; }
		@Override public String name() { return "barro"; }
		@Override protected String look() { return "Terra molhada e grudenta, boa de moldar."; }
		@Override protected String use() {
			return "No caldeirão: _barro + água do odre_ (" + WATER + " goles) vira um _frasco vazio_ (1 de energia), igual à argila. "
					+ "Sozinho vira " + energy + " de energia.";
		}
	}
	public static class Mud extends Junk {
		{ image = ItemSpriteSheet.SESHPD_MUD; }
		@Override public String name() { return "lama"; }
		@Override protected String look() { return "Lama escura e mole. Escorre entre os dedos."; }
		@Override protected String use() {
			return "No caldeirão: _lama + água do odre_ (" + WATER + " goles) vira um _frasco vazio_ (1 de energia), igual à argila. "
					+ "Sozinha vira " + energy + " de energia.";
		}
	}
	public static class DryEarth extends Junk {
		{ image = ItemSpriteSheet.SESHPD_DRY_EARTH; }
		@Override public String name() { return "terra seca"; }
		@Override protected String look() { return "Um monte de terra seca e solta."; }
		@Override protected String use() {
			return "No caldeirão: _terra seca + água do odre_ (" + WATER + " goles) vira _barro_ (sem gastar energia). "
					+ "Sozinha vira " + energy + " de energia.";
		}
	}

	/** what a green glint in the tall grass gives */
	public static Item randomJunk() {
		switch (Random.chances(new float[]{4, 3, 3, 1, 3, 2, 1, 1, 3})) {
			case 0: default: return new Stick();
			case 1: return new StoneChips();
			case 2: return new Gravel();
			case 3: return new Flint();
			case 4: return new Straw();
			case 5: return new Clay();
			case 6: return new Barro();
			case 7: return new Mud();
			case 8: return new DryEarth();
		}
	}

	// ================================================================ potions

	public static abstract class HealPotion extends MedItem {
		@Override public boolean isSimilar(Item item) { return item.getClass() == getClass(); }
		@Override public String actionName(String action, Hero hero) {
			if (action.equals(AC_USE)) return "BEBER";
			return super.actionName(action, hero);
		}
		@Override protected boolean treat(Hero hero) {
			if (!drink(hero)) return false;
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			Oil.Empty e = new Oil.Empty();   // the flask is kept
			if (!e.collect()) com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(e, hero.pos).sprite.drop();
			return true;
		}
		protected abstract boolean drink(Hero h);
		@Override public int value() { return 25 * quantity; }
	}

	public static class RedPotion extends HealPotion {
		{ image = ItemSpriteSheet.SESHPD_POT_RED; }
		@Override public String name() { return "poção vermelha"; }
		@Override public String desc() {
			return "Uma erva vermelha fervida num frasco. Vai fechando seus ferimentos aos poucos até recuperar _45% da vida_.\n\n"
					+ "Sobra o frasco vazio.";
		}
		@Override protected boolean drink(Hero h) {
			if (h.HP >= h.HT) return false;
			regen(h, Math.round(h.HT * 0.45f));
			GLog.p("O calor da poção se espalha pelo corpo.");
			return true;
		}
	}

	public static class StrongRedPotion extends HealPotion {
		{ image = ItemSpriteSheet.SESHPD_POT_RED2; }
		@Override public String name() { return "poção de cura"; }
		@Override public String desc() {
			return "Duas ervas vermelhas fervidas juntas. Vai fechando seus ferimentos aos poucos até recuperar _75% da vida_.\n\n"
					+ "Sobra o frasco vazio.";
		}
		@Override protected boolean drink(Hero h) {
			if (h.HP >= h.HT) return false;
			regen(h, Math.round(h.HT * 0.75f));
			GLog.p("A poção de cura aquece seu peito e os ferimentos começam a fechar.");
			return true;
		}
	}

	public static class RedBluePotion extends HealPotion {
		{ image = ItemSpriteSheet.SESHPD_POT_RB; }
		@Override public String name() { return "poção limpadora"; }
		@Override public String desc() {
			return "Erva vermelha e azul fervidas juntas. Recupera _40% da vida_ aos poucos, _tira todos os efeitos ruins_ "
					+ "(veneno, sangramento, infecção, enjoo...) e te deixa _imune a eles por 50 turnos_.\n\nSobra o frasco vazio.";
		}
		@Override protected boolean drink(Hero h) {
			PotionOfHealing.cure(h);
			regen(h, Math.round(h.HT * 0.40f));
			Buff.prolong(h, PotionOfCleansing.Cleanse.class, 50f);
			GLog.p("A poção limpa seu sangue. Por um tempo nada de ruim te pega.");
			return true;
		}
	}

	public static class YellowTonic extends HealPotion {
		{ image = ItemSpriteSheet.SESHPD_POT_YELLOW; }
		@Override public String name() { return "tônico amarelo"; }
		@Override public String desc() {
			return "Erva amarela fervida. Doce e forte: _recupera 25% da mente_, tira o _pânico_, o _pavor_, um nível de _cansaço_ "
					+ "e o _sono_, e recupera um pouco de vida (_15%_) aos poucos.\n\nSobra o frasco vazio.";
		}
		@Override protected boolean drink(Hero h) {
			Mind.restore(h, 3);
			Mind.Sanity s = h.buff(Mind.Sanity.class);
			if (s != null) s.change(25);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy.class);
			Moodles.Tiredness t = h.buff(Moodles.Tiredness.class);
			if (t != null) t.points = Math.max(0, t.points - Moodles.Tiredness.STEP);   // one level less tired
			if (h.HP < h.HT) regen(h, Math.round(h.HT * 0.15f));
			GLog.p("O tônico doce clareia sua cabeça.");
			return true;
		}
	}

	public static class LesserHealing extends HealPotion {
		{ image = ItemSpriteSheet.SESHPD_POT_LESSER; }
		@Override public String name() { return "poção de cura menor"; }
		@Override public String desc() {
			return "Meia poção de cura, dividida no caldeirão. Cura aos poucos _2/3 do que a poção inteira curaria_ "
					+ "e também tira os efeitos ruins do corpo.\n\nSobra o frasco vazio.";
		}
		@Override protected boolean drink(Hero h) {
			PotionOfHealing.cure(h);
			regen(h, Math.round((0.8f * h.HT + 14) * 0.66f));
			GLog.p("A poção de cura menor alivia seus ferimentos.");
			return true;
		}
	}

	// ================================================================ alchemy recipes

	private static Waterskin skin(ArrayList<Item> in) {
		for (Item i : in) if (i instanceof Waterskin) return (Waterskin) i;
		return null;
	}

	/** junk + water from the waterskin. The waterskin itself is kept (it is never used up). */
	public static abstract class WaterRecipe extends Recipe {
		protected abstract boolean takes(Item i);
		protected abstract Item make();
		@Override public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 2) return false;
			Waterskin w = skin(in);
			if (w == null || w.seshpdVolume() < WATER) return false;
			for (Item i : in) if (i != w && takes(i)) return true;
			return false;
		}
		@Override public int cost(ArrayList<Item> in) { return 1; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Waterskin w = skin(in);
			for (Item i : in) if (i != w) { i.quantity(i.quantity() - 1); break; }
			w.seshpdUse(WATER);
			return make();
		}
		@Override public Item sampleOutput(ArrayList<Item> in) { return make(); }
	}

	public static class FlaskRecipe extends WaterRecipe {
		@Override protected boolean takes(Item i) { return i instanceof Clay || i instanceof Barro || i instanceof Mud; }
		@Override protected Item make() { return new Oil.Empty(); }
	}

	public static class BarroRecipe extends WaterRecipe {
		@Override protected boolean takes(Item i) { return i instanceof DryEarth; }
		@Override protected Item make() { return new Barro(); }
		@Override public int cost(ArrayList<Item> in) { return 0; }
	}

	public static class RedRecipe extends Recipe.SimpleRecipe {
		{ inputs = new Class[]{Herb.Red.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; cost = 1; output = RedPotion.class; outQuantity = 1; }
	}
	public static class StrongRedRecipe extends Recipe.SimpleRecipe {
		{ inputs = new Class[]{Herb.Red.class, Oil.Empty.class}; inQuantity = new int[]{2, 1}; cost = 3; output = StrongRedPotion.class; outQuantity = 1; }
	}
	public static class RedBlueRecipe extends Recipe.SimpleRecipe {
		{ inputs = new Class[]{Herb.Red.class, Herb.Blue.class, Oil.Empty.class}; inQuantity = new int[]{1, 1, 1}; cost = 1; output = RedBluePotion.class; outQuantity = 1; }
	}
	public static class YellowRecipe extends Recipe.SimpleRecipe {
		{ inputs = new Class[]{Herb.Yellow.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; cost = 1; output = YellowTonic.class; outQuantity = 1; }
	}
	public static class SplitRecipe extends Recipe.SimpleRecipe {
		{ inputs = new Class[]{PotionOfHealing.class}; inQuantity = new int[]{1}; cost = 2; output = LesserHealing.class; outQuantity = 2; }
	}

	/** one herb + one perishable food: lasts longer and carries the herb's effect */
	public static class FoodHerbRecipe extends Recipe {
		private static Food food(ArrayList<Item> in) {
			for (Item i : in) if (i instanceof Food) return (Food) i;
			return null;
		}
		private static Herb herb(ArrayList<Item> in) {
			for (Item i : in) if (i instanceof Herb) return (Herb) i;
			return null;
		}
		@Override public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 2) return false;
			Food f = food(in); Herb h = herb(in);
			return f != null && h != null && h.single() && Fresh.active(f) && f.freshHerb == 0 && f.freshStage < Fresh.PODRE;
		}
		@Override public int cost(ArrayList<Item> in) { return 0; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Item out = sampleOutput(in);
			Food f = food(in); Herb h = herb(in);
			f.quantity(f.quantity() - 1);
			h.quantity(h.quantity() - 1);
			return out;
		}
		@Override public Item sampleOutput(ArrayList<Item> in) {
			Food f = food(in); Herb h = herb(in);
			Food out = (Food) f.duplicate();
			out.quantity(1);
			out.freshHerb = h instanceof Herb.Red ? 1 : h instanceof Herb.Blue ? 2 : 3;
			out.freshBonus += HERB_STEPS;
			return out;
		}
	}

	/** Fresh.onEaten: what the herb mixed into a food does */
	public static void herbEaten(Hero h, Food f) {
		switch (f.freshHerb) {
			case 1: if (h.HP < h.HT) regen(h, Math.round(h.HT * 0.15f)); break;
			case 2: Herb.cure(h); break;
			case 3: Mind.restore(h, 1); break;
		}
	}

	public static String herbName(int herb) {
		return herb == 1 ? "erva vermelha" : herb == 2 ? "erva azul" : herb == 3 ? "erva amarela" : "";
	}
}
