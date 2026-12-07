/*
 * seshpd - Pavor e Inanição: RE-style herbs. Red heals, blue cures poison/infection/nausea, yellow calms the mind.
 * Mixes (MISTURAR): red+red = strong heal; red+blue = heal and cure; red+blue+yellow = everything, stronger.
 * A herb is also what saves arriscada meat (with water).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class Herb extends MedItem {

	public static final String AC_MIX = "MIX";

	/** red/blue/yellow parts in this herb */
	protected int red, blue, yellow;

	@Override
	protected float useTime() { return 1f; }

	/** a single herb (not a mix): what saves arriscada meat */
	public boolean single() { return red + blue + yellow == 1; }

	/** what mixing this with another herb makes, or null */
	public static Herb mixOf(Herb a, Herb b) {
		int r = a.red + b.red, bl = a.blue + b.blue, y = a.yellow + b.yellow;
		if (r == 2 && bl == 0 && y == 0) return new MixRR();
		if (r == 1 && bl == 1 && y == 0) return new MixRB();
		if (r == 1 && bl == 1 && y == 1) return new MixRBY();
		return null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (canMixWithSomething(hero)) actions.add(AC_MIX);
		return actions;
	}

	private boolean canMixWithSomething(Hero hero) {
		for (Item i : hero.belongings.backpack.items) {
			if (i instanceof Herb && (i != this || i.quantity() > 1) && mixOf(this, (Herb) i) != null) return true;
		}
		return false;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_MIX)) return "MISTURAR";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_MIX)) {
			final Herb self = this;
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override public String textPrompt() { return "Misturar com qual erva?"; }
				@Override public boolean itemSelectable(Item item) {
					return item instanceof Herb && (item != self || item.quantity() > 1) && mixOf(self, (Herb) item) != null;
				}
				@Override public void onSelect(Item item) {
					if (!(item instanceof Herb)) return;
					Herb made = mixOf(self, (Herb) item);
					if (made == null) return;
					self.detach(hero.belongings.backpack);
					item.detach(hero.belongings.backpack);
					if (!made.collect()) com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(made, hero.pos).sprite.drop();
					GLog.p("Você amassa as ervas juntas: " + made.name() + ".");
					Sample.INSTANCE.play(Assets.Sounds.EAT, 0.6f, 1.4f);
					hero.sprite.operate(hero.pos);
					hero.spendAndNext(1f);
				}
			});
		}
	}

	// ---- effects
	protected static boolean heal(Hero h, float frac) {
		if (h.HP >= h.HT) return false;
		//960: all healing is over time
		Healing960.regen(h, Math.max(5, Math.round(h.HT * frac)));
		return true;
	}

	protected static boolean cure(Hero h) {
		boolean did = false;
		Poison p = h.buff(Poison.class);
		if (p != null) { p.detach(); did = true; }
		Wounds.Infection inf = h.buff(Wounds.Infection.class);
		if (inf != null) { inf.detach(); did = true; }
		Wounds.Nausea n = h.buff(Wounds.Nausea.class);
		if (n != null) { n.detach(); did = true; }
		return did;
	}

	@Override
	public boolean isSimilar(Item item) { return item.getClass() == getClass(); }

	@Override
	public int value() { return 15 * (red + blue + yellow) * quantity; }

	// ================================================================ the herbs

	public static class Red extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_RED; red = 1; }
		@Override public String name() { return "erva vermelha"; }
		@Override public String desc() {
			return "Folhas vermelhas e grossas. Mastigar vai fechando os machucados aos poucos: cura _15%_ da vida.\n\nNo caldeirão, com um _frasco vazio_, vira poção (25%; duas ervas, 40%). Sem frasco vira _pó_ (gasta energia), que com frasco cura ainda mais (55%, dois pós 70%).\n\n"
					+ "Misture com outra vermelha para uma cura forte, ou com uma azul para curar e desintoxicar. "
					+ "Também salva carne arriscada (com água).";
		}
		@Override protected boolean treat(Hero h) {
			if (!heal(h, 0.15f)) return false;
			GLog.p("O amargor da erva vermelha alivia a dor.");
			return true;
		}
	}

	public static class Blue extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_BLUE; blue = 1; }
		@Override public String name() { return "erva azul"; }
		@Override public String desc() {
			return "Folhas azuladas de cheiro forte. Cura _veneno, infecção e enjoo_.\n\n"
					+ "Misture com uma vermelha para curar e desintoxicar ao mesmo tempo. Também salva carne arriscada (com água).";
		}
		@Override protected boolean treat(Hero h) {
			if (!cure(h)) return false;
			GLog.p("A erva azul limpa seu sangue.");
			return true;
		}
	}

	public static class Yellow extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_YELLOW; yellow = 1; }
		@Override public String name() { return "erva amarela"; }
		@Override public String desc() {
			return "Folhas amarelas, de cheiro doce. Acalmam a cabeça: _+20 de mente_ e menos _pânico_. Com frasco vira tônico (+30; duas ervas, +55).\n\n"
					+ "Junto de uma mistura vermelha+azul, faz a mistura completa. Também salva carne arriscada (com água).";
		}
		@Override protected boolean treat(Hero h) {
			if (!Healing962.mind(h, 20, 1)) return false;
			GLog.p("O cheiro doce da erva amarela acalma sua cabeça.");
			return true;
		}
	}

	public static class MixRR extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_RR; red = 2; }
		@Override public String name() { return "mistura vermelha"; }
		@Override public String desc() { return "Duas ervas vermelhas amassadas juntas. Cura _25%_ da vida (no frasco renderiam mais)."; }
		@Override protected boolean treat(Hero h) {
			if (!heal(h, 0.25f)) return false;
			GLog.p("A mistura vermelha fecha seus ferimentos.");
			return true;
		}
	}

	public static class MixRB extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_RB; red = 1; blue = 1; }
		@Override public String name() { return "mistura vermelha e azul"; }
		@Override public String desc() {
			return "Erva vermelha e azul amassadas juntas. Cura _15%_ da vida e também _veneno, infecção e enjoo_.\n\n"
					+ "Junte uma erva amarela para a mistura completa.";
		}
		@Override protected boolean treat(Hero h) {
			boolean a = heal(h, 0.15f), b = cure(h);
			if (!a && !b) return false;
			GLog.p("A mistura cura e limpa seu corpo.");
			return true;
		}
	}

	public static class MixRBY extends Herb {
		{ image = ItemSpriteSheet.SESHPD_HERB_RBY; red = 1; blue = 1; yellow = 1; }
		@Override public String name() { return "mistura completa"; }
		@Override public String desc() {
			return "As três ervas juntas. Cura _25%_ da vida, _veneno, infecção e enjoo_, e dá _+20 de mente_.";
		}
		@Override protected boolean treat(Hero h) {
			boolean a = heal(h, 0.25f), b = cure(h), c = Healing962.mind(h, 20, 1);
			if (!a && !b && !c) return false;
			GLog.p("A mistura completa te deixa inteiro de novo.");
			return true;
		}
	}

	/** a random herb for floor drops (red most often) */
	public static Herb randomHerb() {
		switch (com.watabou.utils.Random.chances(new float[]{5, 3, 2})) {
			case 0: default: return new Red();
			case 1: return new Blue();
			case 2: return new Yellow();
		}
	}
}
