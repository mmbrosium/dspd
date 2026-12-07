/*
 * seshpd 962 - Pavor e Inanição: healing, part 2.
 *  - herb ladder: herb 15%, flask+herb 25%, flask+2 herbs 40%, flask+powder 55%, flask+2 powders 70%
 *  - powders (herb in the cauldron, no flask) only mix: red/blue/yellow, purple, green, orange, doubles
 *  - chewing herbs (mint, spearmint, fennel) for the mind
 *  - drinks: beer and wine (no drunkenness), milk, honey water, herb tea, grape must, broth
 *  - rosemary + meat + vegetable = a complete meal (well fed)
 *  - food heals a little over time, by its state
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Healing962 {

	// ================================================================ helpers

	/** heal a share of max HP over time; false if already full */
	public static boolean heal(Hero h, float frac) {
		if (h.HP >= h.HT || frac <= 0) return false;
		Healing960.regen(h, Math.max(1, Math.round(h.HT * frac)));
		return true;
	}

	/** flat mind points, and panic levels off */
	public static boolean mind(Hero h, float amount, int panic) {
		boolean did = false;
		Moodles.Panic p = h.buff(Moodles.Panic.class);
		if (panic > 0 && p != null && p.level > 0) { p.level = Math.max(0, p.level - panic); did = true; }
		Mind.Sanity s = h.buff(Mind.Sanity.class);
		if (s != null && s.value < Mind.MAX && amount > 0) { s.change(amount); did = true; }
		if (did) BuffIndicator.refreshHero();
		return did;
	}

	static boolean cleanse(Hero h, float turns) {
		PotionOfHealing.cure(h);
		Herb.cure(h);
		Buff.prolong(h, PotionOfCleansing.Cleanse.class, turns);
		return true;
	}

	// ================================================================ powders

	public static abstract class Powder extends Item {
		{ stackable = true; }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public boolean isSimilar(Item item) { return item.getClass() == getClass(); }
		@Override public int value() { return 20 * quantity; }
		protected abstract String what();
		@Override public String desc() {
			return what() + "\n\nPó de erva não se come: só serve para _misturar_ no caldeirão. "
					+ "Com um _frasco vazio_ vira uma poção mais forte que a da erva.";
		}
	}
	public static class PRed extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 0; }
		@Override public String name() { return "pó vermelho"; }
		@Override protected String what() { return "Erva vermelha seca e moída no pilão. Com frasco: cura _55%_. Dois pós: _70%_. Com pó azul vira pó roxo; com amarelo, laranja."; } }
	public static class PBlue extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 1; }
		@Override public String name() { return "pó azul"; }
		@Override protected String what() { return "Erva azul seca e moída. Com frasco: _limpa_ os efeitos ruins e dá imunidade. Com amarelo vira pó verde; com vermelho, roxo."; } }
	public static class PYellow extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 2; }
		@Override public String name() { return "pó amarelo"; }
		@Override protected String what() { return "Erva amarela seca e moída. Com frasco: _+65 de mente_. Com azul vira pó verde; com vermelho, laranja."; } }
	public static class PPurple extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 3; }
		@Override public String name() { return "pó roxo"; }
		@Override protected String what() { return "Pó vermelho e azul juntos. Com frasco: cura _40%_, limpa e dá imunidade."; } }
	public static class PGreen extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 4; }
		@Override public String name() { return "pó verde"; }
		@Override protected String what() { return "Pó azul e amarelo juntos. Com frasco: limpa, dá imunidade e _acalma a mente_ (+30)."; } }
	public static class POrange extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 5; }
		@Override public String name() { return "pó laranja"; }
		@Override protected String what() { return "Pó vermelho e amarelo juntos. Com frasco: cura _40%_ da vida e _+40 de mente_."; } }
	public static class PRedD extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 6; }
		@Override public String name() { return "pó vermelho duplo"; }
		@Override protected String what() { return "Dois pós vermelhos socados juntos. Com frasco: cura _70%_."; } }
	public static class PBlueD extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 7; }
		@Override public String name() { return "pó azul duplo"; }
		@Override protected String what() { return "Dois pós azuis. Com frasco: limpeza forte e _imunidade longa_ (150 turnos)."; } }
	public static class PYellowD extends Powder { { image = ItemSpriteSheet.SESHPD_POWDER + 8; }
		@Override public String name() { return "pó amarelo duplo"; }
		@Override protected String what() { return "Dois pós amarelos. Com frasco: _+85 de mente_ e tira pânico e pavor."; } }

	// herb -> powder (costs energy), powder + powder -> mix
	public static class PowderRedRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{Herb.Red.class}; inQuantity = new int[]{1}; cost = 1; output = PRed.class; outQuantity = 1; } }
	public static class PowderBlueRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{Herb.Blue.class}; inQuantity = new int[]{1}; cost = 1; output = PBlue.class; outQuantity = 1; } }
	public static class PowderYellowRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{Herb.Yellow.class}; inQuantity = new int[]{1}; cost = 1; output = PYellow.class; outQuantity = 1; } }
	public static class MixPurpleRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PRed.class, PBlue.class}; inQuantity = new int[]{1, 1}; cost = 1; output = PPurple.class; outQuantity = 1; } }
	public static class MixGreenRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PBlue.class, PYellow.class}; inQuantity = new int[]{1, 1}; cost = 1; output = PGreen.class; outQuantity = 1; } }
	public static class MixOrangeRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PRed.class, PYellow.class}; inQuantity = new int[]{1, 1}; cost = 1; output = POrange.class; outQuantity = 1; } }
	public static class MixRRRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PRed.class}; inQuantity = new int[]{2}; cost = 1; output = PRedD.class; outQuantity = 1; } }
	public static class MixBBRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PBlue.class}; inQuantity = new int[]{2}; cost = 1; output = PBlueD.class; outQuantity = 1; } }
	public static class MixYYRecipe extends Recipe.SimpleRecipe { { inputs = new Class[]{PYellow.class}; inQuantity = new int[]{2}; cost = 1; output = PYellowD.class; outQuantity = 1; } }

	// ================================================================ powder potions

	public static class PotRed extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 0; }
		@Override public String name() { return "poção de pó vermelho"; }
		@Override public String desc() { return "Pó vermelho dissolvido num frasco. Recupera _55% da vida_ aos poucos.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { if (!heal(h, 0.55f)) return false; GLog.p("A poção desce grossa e quente."); return true; } }
	public static class PotRR extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 1; }
		@Override public String name() { return "poção de pó vermelho forte"; }
		@Override public String desc() { return "Dois pós vermelhos num frasco. Recupera _70% da vida_ aos poucos.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { if (!heal(h, 0.70f)) return false; GLog.p("Um calor forte se espalha e os ferimentos fecham."); return true; } }
	public static class PotBlue extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 2; }
		@Override public String name() { return "poção de pó azul"; }
		@Override public String desc() { return "Pó azul num frasco. _Tira todos os efeitos ruins_ e te deixa _imune por 50 turnos_.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { cleanse(h, 50f); GLog.p("O amargo azul limpa seu sangue."); return true; } }
	public static class PotBB extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 3; }
		@Override public String name() { return "poção de pó azul forte"; }
		@Override public String desc() { return "Dois pós azuis num frasco. Tira todos os efeitos ruins e te deixa _imune por 150 turnos_.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { cleanse(h, 150f); GLog.p("Você se sente limpo por dentro, e por muito tempo."); return true; } }
	public static class PotYellow extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 4; }
		@Override public String name() { return "poção de pó amarelo"; }
		@Override public String desc() { return "Pó amarelo num frasco. _+65 de mente_, tira dois níveis de pânico e o sono.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { mind(h, 65, 2); Buff.detach(h, Drowsy.class); GLog.p("Sua cabeça clareia."); return true; } }
	public static class PotYY extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 5; }
		@Override public String name() { return "poção de pó amarelo forte"; }
		@Override public String desc() { return "Dois pós amarelos num frasco. _+85 de mente_, tira todo o pânico, o pavor e o sono.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { mind(h, 85, 99); Buff.detach(h, Wounds.Dread.class); Buff.detach(h, Drowsy.class); GLog.p("Uma calma funda toma conta de você."); return true; } }
	public static class PotPurple extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 6; }
		@Override public String name() { return "poção roxa"; }
		@Override public String desc() { return "Pó roxo num frasco. Recupera _40% da vida_ aos poucos, tira os efeitos ruins e dá _imunidade por 50 turnos_.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { cleanse(h, 50f); heal(h, 0.40f); GLog.p("A poção roxa cura e limpa."); return true; } }
	public static class PotGreen extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 7; }
		@Override public String name() { return "poção verde"; }
		@Override public String desc() { return "Pó verde num frasco. Tira os efeitos ruins, dá _imunidade por 50 turnos_ e _acalma a mente_ (+30).\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { cleanse(h, 50f); mind(h, 30, 1); GLog.p("Um frescor limpa o corpo e a cabeça."); return true; } }
	public static class PotOrange extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_POWDER + 8; }
		@Override public String name() { return "poção laranja"; }
		@Override public String desc() { return "Pó laranja num frasco. Recupera _40% da vida_ aos poucos e _+40 de mente_.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { boolean a = heal(h, 0.40f), b = mind(h, 40, 1); if (!a && !b) return false; GLog.p("Doce e quente: corpo e cabeça melhoram."); return true; } }
	public static class StrongYellow extends Healing960.HealPotion { { image = ItemSpriteSheet.SESHPD_POT_YELLOW2; }
		@Override public String name() { return "tônico amarelo forte"; }
		@Override public String desc() { return "Duas ervas amarelas fervidas. _+55 de mente_, tira o pânico, o pavor e o sono.\n\nSobra o frasco vazio."; }
		@Override protected boolean drink(Hero h) { mind(h, 55, 3); Buff.detach(h, Wounds.Dread.class); Buff.detach(h, Drowsy.class); GLog.p("O tônico forte acalma de vez sua cabeça."); return true; } }

	private static abstract class FlaskRecipe extends Recipe.SimpleRecipe { { cost = 1; outQuantity = 1; } }
	public static class PotRedRecipe extends FlaskRecipe { { inputs = new Class[]{PRed.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotRed.class; } }
	public static class PotRR2Recipe extends FlaskRecipe { { inputs = new Class[]{PRed.class, Oil.Empty.class}; inQuantity = new int[]{2, 1}; output = PotRR.class; } }
	public static class PotRRRecipe extends FlaskRecipe { { inputs = new Class[]{PRedD.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotRR.class; } }
	public static class PotBlueRecipe extends FlaskRecipe { { inputs = new Class[]{PBlue.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotBlue.class; } }
	public static class PotBB2Recipe extends FlaskRecipe { { inputs = new Class[]{PBlue.class, Oil.Empty.class}; inQuantity = new int[]{2, 1}; output = PotBB.class; } }
	public static class PotBBRecipe extends FlaskRecipe { { inputs = new Class[]{PBlueD.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotBB.class; } }
	public static class PotYellowRecipe extends FlaskRecipe { { inputs = new Class[]{PYellow.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotYellow.class; } }
	public static class PotYY2Recipe extends FlaskRecipe { { inputs = new Class[]{PYellow.class, Oil.Empty.class}; inQuantity = new int[]{2, 1}; output = PotYY.class; } }
	public static class PotYYRecipe extends FlaskRecipe { { inputs = new Class[]{PYellowD.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotYY.class; } }
	public static class PotPurpleRecipe extends FlaskRecipe { { inputs = new Class[]{PPurple.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotPurple.class; } }
	public static class PotGreenRecipe extends FlaskRecipe { { inputs = new Class[]{PGreen.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotGreen.class; } }
	public static class PotOrangeRecipe extends FlaskRecipe { { inputs = new Class[]{POrange.class, Oil.Empty.class}; inQuantity = new int[]{1, 1}; output = PotOrange.class; } }
	public static class StrongYellowRecipe extends FlaskRecipe { { inputs = new Class[]{Herb.Yellow.class, Oil.Empty.class}; inQuantity = new int[]{2, 1}; cost = 2; output = StrongYellow.class; } }

	// ================================================================ chewing herbs

	public static abstract class Chew extends MedItem {
		{ stackable = true; }
		@Override public boolean isSimilar(Item item) { return item.getClass() == getClass(); }
		@Override public String actionName(String action, Hero hero) { return AC_USE.equals(action) ? "MASCAR" : super.actionName(action, hero); }
		@Override public int value() { return 10 * quantity; }
	}
	public static class Hortela extends Chew { { image = ItemSpriteSheet.SESHPD_HORTELA; }
		@Override public String name() { return "hortelã"; }
		@Override public String desc() { return "Folhas de hortelã. Mascar dá um frescor na hora: _+15 de mente_ imediatamente."; }
		@Override protected boolean treat(Hero h) { if (!mind(h, 15, 1)) return false; GLog.p("O frescor da hortelã clareia a cabeça."); return true; } }
	public static class Menta extends Chew { { image = ItemSpriteSheet.SESHPD_MENTA; }
		@Override public String name() { return "menta"; }
		@Override public String desc() { return "Folhas de menta, mais suaves. Mascar acalma _aos poucos_ (+15 de mente em 15 turnos) e _cura o enjoo_."; }
		@Override protected boolean treat(Hero h) { Buff.detach(h, Wounds.Nausea.class); Buff.affect(h, MintCalm.class).reset(); GLog.p("O gosto da menta assenta o estômago e a cabeça."); return true; } }
	public static class ErvaDoce extends Chew { { image = ItemSpriteSheet.SESHPD_ERVA_DOCE; }
		@Override public String name() { return "erva-doce"; }
		@Override public String desc() { return "Sementes e folhas de erva-doce. Mascar dá _+10 de mente_ e engana um pouco a _fome_."; }
		@Override protected boolean treat(Hero h) { mind(h, 10, 0); Hunger hu = h.buff(Hunger.class); if (hu != null) hu.satisfy(60); GLog.p("O doce da erva-doce engana o estômago."); return true; } }

	/** menta: +1 mind per turn for 15 turns */
	public static class MintCalm extends Buff {
		public static final float DURATION = 15f;
		{ type = buffType.POSITIVE; }
		public float left = DURATION;
		@Override public boolean act() {
			if (target instanceof Hero) mind((Hero) target, 1, 0);
			left--;
			if (left <= 0) detach();
			spend(TICK);
			return true;
		}
		public void reset() { left = DURATION; }
		@Override public int icon() { return BuffIndicator.HERB_HEALING; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.4f, 1f, 0.7f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - left) / DURATION); }
		@Override public String iconTextDisplay() { return Integer.toString((int) left); }
		@Override public String name() { return "Menta"; }
		@Override public String desc() { return "A menta ainda está fazendo efeito: _+1 de mente por turno_ por mais " + (int) left + " turnos."; }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("left", left); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); left = b.getFloat("left"); }
	}

	public static Item randomChew() {
		switch (Random.Int(3)) { case 0: default: return new Hortela(); case 1: return new Menta(); case 2: return new ErvaDoce(); }
	}

	// ================================================================ drinks

	/** a drink that heals a share of HP and some mind */
	public static abstract class Restorative extends Drinks.Drink {
		protected float hp = 0, mindPts = 0; protected int sips = 1; protected boolean bottle = false;
		protected abstract String look();
		@Override public String desc() {
			String s = look();
			ArrayList<String> fx = new ArrayList<>();
			if (sips > 0) fx.add("mata a sede (" + sips + (sips == 1 ? " gole" : " goles") + ")");
			if (hp > 0) fx.add("recupera _" + Math.round(hp * 100) + "% da vida_ aos poucos");
			if (mindPts > 0) fx.add("_+" + Math.round(mindPts) + " de mente_");
			String extra = extra();
			if (!extra.isEmpty()) fx.add(extra);
			if (!fx.isEmpty()) s += "\n\n" + Character.toUpperCase(String.join(", ", fx).charAt(0)) + String.join(", ", fx).substring(1) + ".";
			if (bottle) s += " Sobra a garrafa (um frasco vazio).";
			return s;
		}
		protected String extra() { return ""; }
		protected void more(Hero h) { }
		@Override protected void drink(Hero h) {
			if (sips > 0) quench(h, sips);
			heal(h, hp);
			mind(h, mindPts, 0);
			more(h);
			if (bottle) giveEmpty(h);
			GLog.i("Você bebe " + name() + ".");
		}
		@Override public int value() { return 15 * quantity; }
	}

	public static class BeerLarge extends Restorative { { image = ItemSpriteSheet.SESHPD_BEER_LARGE; hp = 0.10f; mindPts = 10; sips = 3; }
		@Override public String name() { return "caneco grande de cerveja"; }
		@Override protected String look() { return "Um caneco cheio até a borda, de cerveja escura e encorpada."; }
		@Override public int value() { return 30 * quantity; } }
	public static class WineSmall extends Restorative { { image = ItemSpriteSheet.SESHPD_WINE_SMALL; hp = 0.10f; mindPts = 15; sips = 1; bottle = true; }
		@Override public String name() { return "garrafinha de vinho"; }
		@Override protected String look() { return "Uma garrafinha de vinho tinto, áspero mas honesto."; }
		@Override public int value() { return 35 * quantity; } }
	public static class WineLarge extends Restorative { { image = ItemSpriteSheet.SESHPD_WINE_LARGE; hp = 0.20f; mindPts = 25; sips = 2; bottle = true; }
		@Override public String name() { return "garrafa de vinho"; }
		@Override protected String look() { return "Uma garrafa grande de vinho tinto, guardada com cuidado por alguém."; }
		@Override public int value() { return 60 * quantity; } }
	public static class Milk extends Restorative { { image = ItemSpriteSheet.SESHPD_MILK; hp = 0.03f; sips = 2; bottle = true; }
		@Override public String name() { return "frasco de leite"; }
		@Override protected String look() { return "Leite de cabra num frasco. Ainda bom, por sorte."; }
		@Override protected String extra() { return "engana um pouco a fome"; }
		@Override protected void more(Hero h) { Hunger hu = h.buff(Hunger.class); if (hu != null) hu.satisfy(40); } }
	public static class HoneyWater extends Restorative { { image = ItemSpriteSheet.SESHPD_HONEY_WATER; mindPts = 10; sips = 3; bottle = true; }
		@Override public String name() { return "água com mel"; }
		@Override protected String look() { return "Água adoçada com mel. Simples e reconfortante."; } }
	public static class Tea extends Restorative { { image = ItemSpriteSheet.SESHPD_TEA; mindPts = 15; sips = 2; bottle = true; }
		@Override public String name() { return "chá de ervas"; }
		@Override protected String look() { return "Chá de ervas, já frio, num frasco tampado."; }
		@Override protected String extra() { return "cura o enjoo"; }
		@Override protected void more(Hero h) { Buff.detach(h, Wounds.Nausea.class); } }
	public static class Must extends Restorative { { image = ItemSpriteSheet.SESHPD_MUST; hp = 0.05f; sips = 2; bottle = true; }
		@Override public String name() { return "mosto"; }
		@Override protected String look() { return "Suco de uva espremido, antes de virar vinho. Doce e grosso."; } }
	public static class Broth extends Restorative { { image = ItemSpriteSheet.SESHPD_BROTH; hp = 0.05f; sips = 1; }
		@Override public String name() { return "caldo"; }
		@Override protected String look() { return "Uma tigela de caldo de ossos e legumes, ainda morno."; }
		@Override protected String extra() { return "_mata bem a fome_"; }
		@Override protected void more(Hero h) { Hunger hu = h.buff(Hunger.class); if (hu != null) hu.satisfy(Hunger.HUNGRY / 2f); } }

	public static Item randomDrink() {
		switch (Random.chances(new float[]{3, 2, 1, 3, 3, 2, 2, 2, 2})) {
			case 0: default: return new Drinks.Beer();
			case 1: return new BeerLarge();
			case 2: return new WineLarge();
			case 3: return new WineSmall();
			case 4: return new Milk();
			case 5: return new HoneyWater();
			case 6: return new Tea();
			case 7: return new Must();
			case 8: return new Broth();
		}
	}

	// ================================================================ rosemary and complete meals

	public static class Rosemary extends Item {
		{ image = ItemSpriteSheet.SESHPD_ROSEMARY; stackable = true; }
		@Override public String name() { return "alecrim"; }
		@Override public String desc() {
			return "Raminhos de alecrim seco. Tempero: não estraga e não se come sozinho.\n\n"
					+ "No caldeirão: _alecrim (ou outro tempero) + uma carne + um vegetal, fruta, legume ou fungo_ = uma _refeição completa_ (deixa bem alimentado).";
		}
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 10 * quantity; }
	}

	public static class Meal extends Food {
		public int dish = 0;   // 0 roast (carrot), 1 stew (potato), 2 loin (apple)
		public String ing = "";   //963: full name by the produce used ("ensopado de abóbora")
		{ image = ItemSpriteSheet.SESHPD_MEAL; energy = Hunger.STARVING * 2f; stackable = true; }
		private static final String[] NAMES = {"assado com alecrim", "ensopado de batata", "lombo com maçã"};
		private static final String[] LOOKS = {"Carne assada com cenoura e alecrim, ainda cheirando a lenha.",
				"Um ensopado grosso de carne e batata, temperado com alecrim.",
				"Lombo dourado com pedaços de maçã e um ramo de alecrim."};
		@Override public int image() { return com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.icon(ItemSpriteSheet.SESHPD_MEAL + Math.max(0, Math.min(2, dish)), freshStage); }
		@Override public float freshRate() { return 500; }
		@Override public boolean freshFem() { return false; }
		@Override public String name() {
			String n = ing.isEmpty() ? NAMES[Math.max(0, Math.min(2, dish))] : ing;
			return com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.active(this) && freshStage > 0 ? n + " " + com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.stageName(this) : n;
		}
		@Override public String desc() {
			return (ing.isEmpty() ? LOOKS[Math.max(0, Math.min(2, dish))] : "Carne preparada no caldeirão com tempero: " + ing + ". Cheira a comida de verdade.") + "\n\nUma _refeição completa_: enche como uma torta de carne e deixa você _bem alimentado_ "
					+ "(a fome para por um bom tempo). Estraga como qualquer comida." + com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.descLine(this);
		}
		@Override protected void satisfy(Hero hero) { super.satisfy(hero); Buff.affect(hero, WellFed.class).reset(); }
		@Override public boolean isSimilar(Item item) { return super.isSimilar(item) && ((Meal) item).dish == dish && ((Meal) item).ing.equals(ing); }
		@Override public int value() { return 45 * quantity; }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("dish", dish); b.put("ing", ing); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); dish = b.getInt("dish"); ing = b.getString("ing"); }
	}

	public static boolean isMeat(Item i) {
		return i instanceof MysteryMeat || i instanceof ChargrilledMeat || i instanceof StewedMeat || i instanceof FrozenCarpaccio;
	}

	public static class MealRecipe extends Recipe {
		private static Item find(ArrayList<Item> in, Class<?> c) { for (Item i : in) if (c.isInstance(i)) return i; return null; }
		private static Item meat(ArrayList<Item> in) { for (Item i : in) if (isMeat(i)) return i; return null; }
		private static Item veg(ArrayList<Item> in) {
			for (Item i : in) if (Food963.isProduce(i)) return i;   //963: any vegetable, fruit, legume or fungus
			return null;
		}
		private static boolean fresh(Item i) { return !(i instanceof Food) || ((Food) i).freshStage < Fresh.PODRE; }
		@Override public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 3) return false;
			Item r = null, m = meat(in), v = veg(in);
			for (Item i : in) if (Food963.isSpice(i)) r = i;   //963: any spice
			return r != null && m != null && v != null && fresh(m) && fresh(v);
		}
		@Override public int cost(ArrayList<Item> in) { return 2; }
		@Override public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			Item out = sampleOutput(in);
			for (Item i : in) i.quantity(i.quantity() - 1);
			return out;
		}
		@Override public Item sampleOutput(ArrayList<Item> in) {
			Meal m = new Meal();
			Item v = veg(in);
			if (v == null) return m;
			m.dish = Food963.mealDish(v);
			m.ing = Food963.mealName(v);
			return m;
		}
	}

	// ================================================================ food heals a little

	public static boolean cooked(Food f) {
		return f instanceof ChargrilledMeat || f instanceof StewedMeat || f instanceof MeatPie || f instanceof Meal || Food963.cooked(f);
	}

	/** % of max HP a food heals over time, by its state (Pavor only) */
	public static float foodHeal(Food f) {
		if (!Fresh.active(f)) return 0.02f;
		if (f.freshStage >= Fresh.PODRE) return 0;
		if (f.freshStage == Fresh.ARRISCADA) return 0.01f;
		return 0.04f + (cooked(f) ? 0.02f : 0);
	}

	public static void foodEaten(Hero h, Food f) {
		if (!Pavor.active() || f == null) return;
		heal(h, foodHeal(f));
	}
}
