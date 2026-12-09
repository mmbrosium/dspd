/*
 * seshpd 963 - food variety: vegetables, fruits, legumes, fungi (each spoils at its own pace), spices (never spoil),
 * typical dishes named after the main ingredient (assado, sopa, picles, geleia, fruta seca) and small cuts of meat
 * ("naco") dropped by enemies.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Food963 {

	public static final int VEG = 0, FRUIT = 1, LEGUME = 2, FUNGO = 3;
	private static final String[] GROUP = {"vegetal", "fruta", "legume", "fungo"};

	// spoil pace (steps in the bag per charge)
	private static final int LEAF = 100, FUNGUS = 130, SOFT = 170, HARD = 230, ROOT = 400;
	// size (energy)
	private static final int S = 0, M = 1, L = 2;

	/** name, feminine?, group, pace, size, look */
	private static final Object[][] CROPS = {
			{"alface", true, VEG, LEAF, S, "Uma alface de folhas largas, já meio murchas nas pontas."},
			{"alcachofra", true, VEG, HARD, M, "Uma alcachofra fechada, cheia de escamas duras."},
			{"repolho", false, VEG, HARD, L, "Um repolho pesado e bem fechado."},
			{"repolho roxo", false, VEG, HARD, L, "Um repolho roxo, quase da cor de um hematoma."},
			{"pimentão vermelho", false, VEG, HARD, S, "Um pimentão vermelho e brilhante."},
			{"pimentão amarelo", false, VEG, HARD, S, "Um pimentão amarelo, docinho."},
			{"pimentão verde", false, VEG, HARD, S, "Um pimentão verde, meio amargo."},
			{"vagem", true, VEG, HARD, S, "Um punhado de vagens compridas."},
			{"brócolis", false, VEG, LEAF, M, "Um maço de brócolis. As flores já começam a amarelar."},
			{"pepino", false, VEG, HARD, M, "Um pepino comprido, fresquinho por dentro."},
			{"couve-flor", true, VEG, LEAF, M, "Uma couve-flor branca, com manchinhas escuras."},
			{"rúcula", true, VEG, LEAF, S, "Um maço de rúcula, picante e frágil."},
			{"laranja", true, FRUIT, HARD, S, "Uma laranja de casca grossa. Mata a sede."},
			{"melancia", true, FRUIT, HARD, L, "Uma melancia inteira. Pesada, mas cheia de água."},
			{"melão", false, FRUIT, HARD, L, "Um melão de casca rendada, cheiroso."},
			{"abacaxi", false, FRUIT, HARD, L, "Um abacaxi espinhento, com a coroa ainda verde."},
			{"manga", true, FRUIT, SOFT, M, "Uma manga madura. Mole e muito doce."},
			{"coco", false, FRUIT, HARD, M, "Um coco duro. Dá trabalho, mas tem água dentro."},
			{"pera", true, FRUIT, HARD, S, "Uma pera amarelada e suculenta."},
			{"kiwi", false, FRUIT, SOFT, S, "Um kiwi peludo e azedinho."},
			{"maçã verde", true, FRUIT, HARD, S, "Uma maçã verde, ácida e crocante."},
			{"pêssego", false, FRUIT, SOFT, S, "Um pêssego aveludado. Amassa fácil."},
			{"morango", false, FRUIT, SOFT, S, "Um punhado de morangos vermelhos. Estragam rápido."},
			{"tomate", false, LEGUME, SOFT, S, "Um tomate vermelho e firme."},
			{"abóbora", true, LEGUME, ROOT, L, "Uma abóbora gorda de casca dura. Dura muito."},
			{"batata doce", true, LEGUME, ROOT, M, "Uma batata doce roxa por fora."},
			{"batata asterix", true, LEGUME, ROOT, M, "Uma batata asterix de casca vermelha."},
			{"batata salsa", true, LEGUME, ROOT, S, "Uma batata salsa amarelinha e cheirosa."},
			{"shimeji", false, FUNGO, FUNGUS, S, "Um cacho de shimeji. Cogumelo de comer, não de alucinar."},
			{"shitake", false, FUNGO, FUNGUS, S, "Alguns shitakes de chapéu marrom."},
	};
	public static final int CROP_COUNT = CROPS.length;

	private static float energyOf(int size) {
		return size == S ? Hunger.HUNGRY / 5f : size == M ? Hunger.HUNGRY / 3f : Hunger.HUNGRY / 2f;
	}

	// ================================================================ crops

	public static class Crop extends Food {
		public int kind = 0;
		{ stackable = true; apply(); }

		public Crop() {}
		public Crop(int kind) { this.kind = kind; apply(); }

		private int k() { return Math.max(0, Math.min(CROP_COUNT - 1, kind)); }
		void apply() { image = ItemSpriteSheet.SESHPD_CROP + k(); energy = energyOf((Integer) CROPS[k()][4]); }

		public String baseName() { return (String) CROPS[k()][0]; }
		public int group() { return (Integer) CROPS[k()][2]; }
		@Override public boolean freshFem() { return (Boolean) CROPS[k()][1]; }
		@Override public float freshRate() { return (Integer) CROPS[k()][3]; }
		@Override public int value() { return 5 * quantity; }

		@Override public String name() {
			String n = baseName();
			if (Fresh.active(this) && freshStage > 0) n += " " + Fresh.stageName(this);
			if (freshHerb != 0) n += " com " + Healing960.herbName(freshHerb);
			return n;
		}
		@Override public String desc() {
			int pace = (Integer) CROPS[k()][3];
			String speed = pace <= LEAF ? "Estraga _muito rápido_" : pace <= SOFT ? "Estraga _rápido_" : pace >= ROOT ? "Dura _bastante_" : "Dura um tempo razoável";
			return CROPS[k()][5] + "\n\nTipo: _" + GROUP[group()] + "_. " + speed
					+ ".\n\nNo caldeirão: sozinho vira " + (group() == FRUIT ? "_fruta seca_ (nunca estraga)" : "_assado_")
					+ "; dois com água do odre viram _sopa_" + extra() + "." + Fresh.descLine(this);
		}
		private String extra() {
			String s = "; com tempero e carne viram _refeição completa_";
			if (group() == FRUIT) s += "; com açúcar vira _geleia_";
			if (pickles(this)) s += "; com sal vira _picles_";
			return s;
		}
		@Override protected void satisfy(Hero hero) {
			super.satisfy(hero);
			if (group() == FRUIT && freshStage < Fresh.PODRE) {
				Thirst t = hero.buff(Thirst.class);
				if (t != null) t.quench(Thirst.PER_SIP);
			}
		}
		@Override public boolean isSimilar(Item item) { return super.isSimilar(item) && ((Crop) item).kind == kind; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); apply(); }
	}

	/** a random fruit/vegetable for crates (the old apple/carrot/potato too) */
	public static Food randomProduce() {
		if (Random.Int(CROP_COUNT + 3) < 3) return Produce.random();
		return new Crop(Random.Int(CROP_COUNT));
	}

	// ------------------------------------------------------------ helpers for any produce (crops + apple/carrot/potato)

	public static boolean isProduce(Item i) {
		return i instanceof Crop || i instanceof Produce.Apple || i instanceof Produce.Carrot || i instanceof Produce.Potato;
	}
	public static int groupOf(Item i) {
		if (i instanceof Crop) return ((Crop) i).group();
		if (i instanceof Produce.Apple) return FRUIT;
		return LEGUME;
	}
	public static String nameOf(Item i) {
		if (i instanceof Crop) return ((Crop) i).baseName();
		if (i instanceof Produce.Apple) return "maçã";
		if (i instanceof Produce.Carrot) return "cenoura";
		if (i instanceof Produce.Potato) return "batata";
		return "?";
	}
	public static boolean femOf(Item i) { return !(i instanceof Food) || ((Food) i).freshFem(); }
	/** same kind of produce? */
	public static boolean sameKind(Item a, Item b) { return a.getClass() == b.getClass() && nameOf(a).equals(nameOf(b)); }
	public static boolean pickles(Item i) {
		if (!(i instanceof Crop)) return false;
		String n = ((Crop) i).baseName();
		return n.equals("pepino") || n.equals("vagem") || n.equals("repolho") || n.equals("repolho roxo");
	}
	private static boolean notRotten(Item i) { return !(i instanceof Food) || ((Food) i).freshStage < Fresh.PODRE; }
	private static boolean clean(Item i) { return !(i instanceof Food) || !Fresh.active((Food) i) || ((Food) i).freshStage == Fresh.LIMPA; }

	// ================================================================ spices

	public static final String[] SPICES = {"manjericão", "alho", "alho poró", "cebola", "cebolinha", "cebola roxa", "sal", "açúcar", "pimenta", "salsinha"};
	public static final int SAL = 6, ACUCAR = 7;

	public static class Spice extends Item {
		public int kind = 0;
		{ stackable = true; apply(); }
		public Spice() {}
		public Spice(int kind) { this.kind = kind; apply(); }
		private int k() { return Math.max(0, Math.min(SPICES.length - 1, kind)); }
		void apply() { image = ItemSpriteSheet.SESHPD_SPICE + k(); }
		@Override public String name() { return SPICES[k()]; }
		@Override public String desc() {
			String s = "Tempero: _nunca estraga_ e não se come sozinho.\n\nNo caldeirão: _tempero + uma carne + um vegetal, fruta, legume ou fungo_ = _refeição completa_ (deixa bem alimentado).";
			if (k() == SAL) s += "\n\nSal + pepino, vagem ou repolho = _picles_ (nunca estraga).";
			if (k() == ACUCAR) s += "\n\nAçúcar + uma fruta = _geleia_ (nunca estraga, acalma a cabeça).";
			return s;
		}
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 10 * quantity; }
		@Override public boolean isSimilar(Item item) { return super.isSimilar(item) && ((Spice) item).kind == kind; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); apply(); }
	}

	public static boolean isSpice(Item i) { return i instanceof Spice || i instanceof Healing962.Rosemary; }

	/** a random spice (barrels, storage) */
	public static Item randomSpice() {
		if (Random.Int(SPICES.length + 1) == 0) return new Healing962.Rosemary();
		// salt and sugar are the most common
		int k = Random.Int(3) == 0 ? (Random.Int(2) == 0 ? SAL : ACUCAR) : Random.Int(SPICES.length);
		return new Spice(k);
	}

	// ================================================================ dishes

	public static final int ASSADO = 0, SOPA = 1, SOPA_LEGUMES = 2, FRUTA_SECA = 3, PICLES = 4, GELEIA = 5;

	public static class Dish extends Food {
		public int type = ASSADO;
		public String ing = "";      // main ingredient name
		public boolean ingFem = true;
		{ stackable = true; apply(); }
		public Dish() {}
		public Dish(int type, String ing, boolean fem) { this.type = type; this.ing = ing; this.ingFem = fem; apply(); }

		private int t() { return Math.max(0, Math.min(GELEIA, type)); }
		void apply() {
			image = ItemSpriteSheet.SESHPD_DISH + t();
			switch (t()) {
				case ASSADO: default: energy = Hunger.HUNGRY / 2f; break;
				case SOPA: energy = Hunger.HUNGRY * 0.8f; break;
				case SOPA_LEGUMES: energy = Hunger.HUNGRY; break;
				case FRUTA_SECA: energy = Hunger.HUNGRY / 4f; break;
				case PICLES: energy = Hunger.HUNGRY / 4f; break;
				case GELEIA: energy = Hunger.HUNGRY / 3f; break;
			}
		}
		@Override public float freshRate() {
			switch (t()) {
				case ASSADO: return 300;
				case SOPA: case SOPA_LEGUMES: return 400;
				default: return 0;   // dried fruit, pickles and jam never go off
			}
		}
		@Override public boolean freshFem() { return t() == SOPA || t() == SOPA_LEGUMES || t() == FRUTA_SECA || t() == GELEIA; }
		public String baseName() {
			switch (t()) {
				case ASSADO: default: return ing + (ingFem ? " assada" : " assado");
				case SOPA: return "sopa de " + ing;
				case SOPA_LEGUMES: return ing.isEmpty() ? "sopa de legumes" : "sopa de " + ing;
				case FRUTA_SECA: return ing + (ingFem ? " seca" : " seco");
				case PICLES: return "picles de " + ing;
				case GELEIA: return "geleia de " + ing;
			}
		}
		@Override public String name() {
			String n = baseName();
			if (Fresh.active(this) && freshStage > 0) n += " " + Fresh.stageName(this);
			if (freshHerb != 0) n += " com " + Healing960.herbName(freshHerb);
			return n;
		}
		@Override public String desc() {
			String s;
			switch (t()) {
				case ASSADO: default: s = "Assado na brasa até dourar. Comida quente enche mais e cura um pouco mais."; break;
				case SOPA: s = "Uma sopa rala, mas quente. Mata a fome e um pouco da sede."; break;
				case SOPA_LEGUMES: s = ing.equals("restos") ? "O que ia estragar virou sopa. Não é bonito, mas está limpo e quente. Mata a fome e um pouco da sede."
						: "Uma sopa grossa de legumes variados. Mata bem a fome e um pouco da sede."; break;
				case FRUTA_SECA: s = "Fruta seca no calor do caldeirão. Leve, doce e _nunca estraga_."; break;
				case PICLES: s = "Conserva no sal, num potinho bem fechado. Azedinho e _nunca estraga_."; break;
				case GELEIA: s = "Geleia grossa num pote. Doce de casa: _acalma a cabeça_ e _nunca estraga_."; break;
			}
			return s + Fresh.descLine(this);
		}
		@Override protected void satisfy(Hero hero) {
			super.satisfy(hero);
			if (t() == SOPA || t() == SOPA_LEGUMES) {
				Thirst th = hero.buff(Thirst.class);
				if (th != null) th.quench(Thirst.PER_SIP);
			}
			if (t() == GELEIA && Mind.restore(hero, 1)) GLog.p("Doce de casa. Você se sente um pouco melhor.");
		}
		@Override public int value() { return (t() == SOPA_LEGUMES ? 25 : 15) * quantity; }
		@Override public boolean isSimilar(Item item) {
			return super.isSimilar(item) && ((Dish) item).type == type && ((Dish) item).ing.equals(ing);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("type", type); b.put("ing", ing); b.put("ingfem", ingFem); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b); type = b.getInt("type"); ing = b.getString("ing"); ingFem = b.getBoolean("ingfem"); apply();
		}
	}

	public static boolean cooked(Food f) { return f instanceof Dish && (((Dish) f).type == ASSADO || ((Dish) f).type == SOPA || ((Dish) f).type == SOPA_LEGUMES); }

	// ================================================================ naco (small cut of meat from enemies)

	public static class Naco extends MysteryMeat {
		public int kind = 0;   // 0 rat, 1 brute, 2 fish, 3 piranha (966)
		public static final int FISH = 2, PIRANHA = 3;
		{ apply(); }
		public Naco() {}
		public Naco(int kind) { this.kind = kind; apply(); }
		void apply() {
			image = kind >= FISH ? ItemSpriteSheet.SESHPD_FISH + (kind - FISH) : ItemSpriteSheet.SESHPD_NACO + (kind == 1 ? 1 : 0);
			energy = kind == 1 ? Hunger.HUNGRY / 3f : kind == FISH ? Hunger.HUNGRY / 3f : kind == PIRANHA ? Hunger.HUNGRY / 4f : Hunger.HUNGRY / 5f;
		}
		@Override public boolean freshFem() { return false; }
		@Override public String name() {
			String n = kind == 1 ? "naco de bruto" : kind == FISH ? "peixe cru" : kind == PIRANHA ? "carne de piranha" : "naco de rato";
			if (Fresh.active(this) && freshStage > 0) n += " " + Fresh.stageName(this);
			if (freshHerb != 0) n += " com " + Healing960.herbName(freshHerb);
			return n;
		}
		@Override public String desc() {
			return (kind == 1 ? "Um naco de carne cortado de um gnoll bruto. Duro e fibroso, mas dá pra aproveitar."
					: kind == FISH ? "Um peixe pálido das águas da masmorra. Ainda se mexe um pouco."
					: kind == PIRANHA ? "Um pedaço de piranha, cheio de espinhas. Os dentes ficaram de lembrança."
					: "Um pedacinho de carne de rato. Pouca coisa, e crua dá medo.")
					+ "\n\nCarne crua: comer assim é arriscado. Melhor cozinhar, ou usar no caldeirão com _tempero + um vegetal_ para uma _refeição completa_."
					+ Fresh.descLine(this);
		}
		@Override public int value() { return 3 * quantity; }
		@Override public boolean isSimilar(Item item) { return super.isSimilar(item) && item instanceof Naco && ((Naco) item).kind == kind; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); apply(); }
	}

	/** Mob.rollToDropLoot: in Pavor, rats and brutes sometimes leave a small cut of meat */
	public static void mobDied(Mob m) {
		if (!Pavor.active() || m == null || m.pos < 0) return;
		Item n = null;
		if (m instanceof Rat && Random.Float() < 0.25f) n = new Naco(0);
		else if (m instanceof Brute && Random.Float() < 0.5f) n = new Naco(1);
		if (n != null) com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(n, m.pos).sprite.drop();
		Fishing.mobDied(m);   //966
	}

	// ================================================================ recipes

	private static Item find(ArrayList<Item> in, java.util.function.Predicate<Item> p) {
		for (Item i : in) if (p.test(i)) return i;
		return null;
	}
	private static int count(ArrayList<Item> in, java.util.function.Predicate<Item> p) {
		int c = 0;
		for (Item i : in) if (p.test(i)) c++;
		return c;
	}

	/** 1 produce alone: vegetable/legume/fungus -> assado, fruit -> fruta seca */
	public static class RoastRecipe extends Recipe {
		@Override public boolean testIngredients(ArrayList<Item> in) {
			return in.size() == 1 && isProduce(in.get(0)) && notRotten(in.get(0)) && in.get(0).quantity() >= 1;
		}
		@Override public int cost(ArrayList<Item> in) { return 1; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Item out = sampleOutput(in);
			in.get(0).quantity(in.get(0).quantity() - 1);
			return out;
		}
		@Override public Item sampleOutput(ArrayList<Item> in) {
			Item p = in.get(0);
			return new Dish(groupOf(p) == FRUIT ? FRUTA_SECA : ASSADO, nameOf(p), femOf(p));
		}
	}

	private static Waterskin skin(ArrayList<Item> in) {
		for (Item i : in) if (i instanceof Waterskin) return (Waterskin) i;
		return null;
	}

	/** 2 produce (or leftovers going off) + water from the waterskin -> sopa */
	public static class SoupRecipe extends Recipe {
		private static boolean ok(Item i) {
			return (isProduce(i) || Healing962.isMeat(i)) && notRotten(i);
		}
		@Override public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 3) return false;
			Waterskin w = skin(in);
			if (w == null || w.seshpdVolume() < Healing960.WATER) return false;
			ArrayList<Item> f = foods(in);
			if (f.size() != 2 || !ok(f.get(0)) || !ok(f.get(1))) return false;
			// meat only goes in as leftovers (a soup of what was going off)
			boolean leftovers = !clean(f.get(0)) || !clean(f.get(1));
			return leftovers || (isProduce(f.get(0)) && isProduce(f.get(1)));
		}
		private static ArrayList<Item> foods(ArrayList<Item> in) {
			ArrayList<Item> f = new ArrayList<>();
			for (Item i : in) if (!(i instanceof Waterskin)) f.add(i);
			return f;
		}
		@Override public int cost(ArrayList<Item> in) { return 1; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Item out = sampleOutput(in);
			for (Item i : foods(in)) i.quantity(i.quantity() - 1);
			skin(in).seshpdUse(Healing960.WATER);
			return out;
		}
		@Override public Item sampleOutput(ArrayList<Item> in) {
			ArrayList<Item> f = foods(in);
			if (f.size() < 2) return new Dish(SOPA_LEGUMES, "", true);
			if (!clean(f.get(0)) || !clean(f.get(1))) return new Dish(SOPA_LEGUMES, "restos", false);
			if (sameKind(f.get(0), f.get(1))) return new Dish(SOPA, nameOf(f.get(0)), femOf(f.get(0)));
			return new Dish(SOPA_LEGUMES, "", true);
		}
	}

	/** salt + cucumber/green bean/cabbage -> picles; sugar + fruit -> geleia */
	public static class PreserveRecipe extends Recipe {
		private static Item spice(ArrayList<Item> in) { return find(in, i -> i instanceof Spice); }
		private static Item produce(ArrayList<Item> in) { return find(in, Food963::isProduce); }
		@Override public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 2) return false;
			Item s = spice(in), p = produce(in);
			if (s == null || p == null || !notRotten(p)) return false;
			int k = ((Spice) s).kind;
			return (k == SAL && pickles(p)) || (k == ACUCAR && groupOf(p) == FRUIT);
		}
		@Override public int cost(ArrayList<Item> in) { return 1; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Item out = sampleOutput(in);
			for (Item i : in) i.quantity(i.quantity() - 1);
			return out;
		}
		@Override public Item sampleOutput(ArrayList<Item> in) {
			Item p = produce(in);
			if (p == null) return new Dish(GELEIA, "?", true);
			return new Dish(((Spice) spice(in)).kind == SAL ? PICLES : GELEIA, nameOf(p), femOf(p));
		}
	}

	/** name of a complete meal by the produce used: vegetable roast, legume stew, fruit loin, fungus stir-fry */
	public static String mealName(Item produce) {
		String n = nameOf(produce);
		switch (groupOf(produce)) {
			case VEG: default: return "assado com " + n;
			case LEGUME: return "ensopado de " + n;
			case FRUIT: return "lombo com " + n;
			case FUNGO: return "refogado de " + n;
		}
	}
	public static int mealDish(Item produce) {
		switch (groupOf(produce)) {
			case VEG: default: return 0;
			case LEGUME: case FUNGO: return 1;
			case FRUIT: return 2;
		}
	}

	// ================================================================ editor (spawn list)

	/** how many kinds an item has (1 for normal items) */
	public static int variants(Item i) {
		if (i instanceof Crop) return CROP_COUNT;
		if (i instanceof Spice) return SPICES.length;
		if (i instanceof Dish) return GELEIA + 1;
		if (i instanceof Naco) return 4;
		return 1;
	}
	private static final String[] DISH_ING = {"abóbora", "tomate", "", "manga", "pepino", "morango"};
	public static void setVariant(Item i, int v) {
		if (v < 0 || i == null) return;
		if (i instanceof Crop) { ((Crop) i).kind = v; ((Crop) i).apply(); }
		else if (i instanceof Spice) { ((Spice) i).kind = v; ((Spice) i).apply(); }
		else if (i instanceof Dish) { Dish d = (Dish) i; d.type = v; d.ing = DISH_ING[Math.min(v, 5)]; d.ingFem = v != 1 && v != 4 && v != 5; d.apply(); }
		else if (i instanceof Naco) { ((Naco) i).kind = v; ((Naco) i).apply(); }
	}

	// ================================================================ registration helpers

	public static Item[] samples() {
		ArrayList<Item> l = new ArrayList<>();
		for (int i = 0; i < CROP_COUNT; i++) l.add(new Crop(i));
		for (int i = 0; i < SPICES.length; i++) l.add(new Spice(i));
		return l.toArray(new Item[0]);
	}
}
