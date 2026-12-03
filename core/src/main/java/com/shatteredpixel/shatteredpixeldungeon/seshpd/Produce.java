/*
 * seshpd - Pavor e Inanição: fruits and vegetables (they go off, like meat) and comfort food (never goes off, calms the mind).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Produce {

	private static abstract class Veg extends Food {
		@Override public float freshRate() { return 200; }
		@Override public int value() { return 5 * quantity; }
		protected String withStage(String n) {
			return com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.active(this) && freshStage > 0
					? n + " " + com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.stageName(this) : n;
		}
		protected String line() { return com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.descLine(this); }
	}

	public static class Apple extends Veg {
		{ image = ItemSpriteSheet.SESHPD_APPLE; energy = Hunger.HUNGRY / 3f; }
		@Override public String name() { return withStage("maçã"); }
		@Override public String desc() { return "Uma maçã vermelha, meio amassada. Mata um pouco a fome e a sede." + line(); }
		@Override protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Thirst t = hero.buff(Thirst.class);
			if (t != null && freshStage < com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.PODRE) t.quench(Thirst.PER_SIP);
		}
	}

	public static class Carrot extends Veg {
		{ image = ItemSpriteSheet.SESHPD_CARROT; energy = Hunger.HUNGRY / 3f; }
		@Override public String name() { return withStage("cenoura"); }
		@Override public String desc() { return "Uma cenoura com terra ainda grudada. Crocante e honesta." + line(); }
	}

	public static class Potato extends Veg {
		{ image = ItemSpriteSheet.SESHPD_POTATO; energy = Hunger.HUNGRY / 2.5f; }
		@Override public String name() { return withStage("batata"); }
		@Override public String desc() { return "Uma batata crua. Enche mais que uma fruta, mas não é nenhum banquete." + line(); }
	}

	public static Food random() {
		switch (Random.Int(3)) {
			case 0: default: return new Apple();
			case 1: return new Carrot();
			case 2: return new Potato();
		}
	}

	// ================================================================ comfort food

	private static abstract class Comfort extends Food {
		@Override public int value() { return 15 * quantity; }
		@Override protected void satisfy(Hero hero) {
			super.satisfy(hero);
			if (Mind.restore(hero, 1)) GLog.p("Um gostinho de casa. Você se sente um pouco melhor.");
			else GLog.p("Um gostinho de casa.");
		}
	}

	public static class Cookie extends Comfort {
		{ image = ItemSpriteSheet.SESHPD_COOKIE; energy = Hunger.HUNGRY / 6f; }
		@Override public String name() { return "cookie com gotas de chocolate"; }
		@Override public String desc() {
			return "Um cookie com gotas de chocolate, embrulhado num guardanapo. Quase não mata a fome, mas _acalma a cabeça_. "
					+ "Nunca estraga.";
		}
	}

	public static class Bolacha extends Comfort {
		{ image = ItemSpriteSheet.SESHPD_BOLACHA; energy = Hunger.HUNGRY / 4f; }
		@Override public String name() { return "bolacha"; }
		@Override public String desc() {
			return "Uma bolacha de água e sal, seca e quebradiça. Lembra a cozinha de casa: _acalma a cabeça_ um pouco. Nunca estraga.";
		}
	}
}
