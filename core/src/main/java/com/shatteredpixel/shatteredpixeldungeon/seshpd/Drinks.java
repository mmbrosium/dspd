/*
 * seshpd - Pavor e Inanição: drinks and the empty flask.
 *  - cerveja (in a wooden tankard) and hidromel (glass bottle): tipsy, like Terraria - more damage, less defence.
 *    No effect on the mind. The mead bottle is kept as an empty flask.
 *  - empty flask: fill it with water from the waterskin (a drink, and the water that saves arriscada meat),
 *    or with alcohol and a torn cloth to make a molotov.
 *  - molotov: thrown, sets the spot and around it on fire.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Drinks {

	public static final String AC_DRINK = "DRINK";

	public static abstract class Drink extends Item {
		{
			stackable = true;
			defaultAction = AC_DRINK;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> a = super.actions(hero);
			a.add(AC_DRINK);
			return a;
		}

		@Override
		public String actionName(String action, Hero hero) {
			if (action.equals(AC_DRINK)) return "BEBER";
			return super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (action.equals(AC_DRINK)) {
				detach(hero.belongings.backpack);
				drink(hero);
				Sample.INSTANCE.play(Assets.Sounds.DRINK);
				hero.sprite.operate(hero.pos);
				hero.spendAndNext(1f);
			}
		}

		protected abstract void drink(Hero hero);

		protected void quench(Hero hero, int sips) {
			Thirst t = hero.buff(Thirst.class);
			if (t != null) t.quench(sips * Thirst.PER_SIP);
		}

		protected void giveEmpty(Hero hero) {
			Oil.Empty e = new Oil.Empty();
			if (!e.collect()) Dungeon.level.drop(e, hero.pos).sprite.drop();
		}

		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
	}

	public static class Beer extends Drink {
		{ image = ItemSpriteSheet.SESHPD_BEER; }
		@Override public String name() { return "caneca de cerveja"; }
		@Override public String desc() {
			return "Uma caneca de madeira com cerveja morna e espuma rala. Mata a sede (2 goles), recupera _5% da vida_ aos poucos e dá _+5 de mente_.";
		}
		@Override protected void drink(Hero hero) {
			quench(hero, 2);
			Healing962.heal(hero, 0.05f);   //962: no more drunkenness from beer
			Healing962.mind(hero, 5, 0);
			GLog.i("Você vira a caneca. O mundo fica um pouco mais quente.");
		}
		@Override public int value() { return 20 * quantity; }
	}

	public static class Mead extends Drink {
		{ image = ItemSpriteSheet.SESHPD_MEAD; }
		@Override public String name() { return "garrafa de hidromel"; }
		@Override public String desc() {
			return "Hidromel doce numa garrafa de vidro. Deixa você _alegre_ por " + (int) Tipsy.MEAD
					+ " turnos: _+10% de dano_, mas _-15% de esquiva_. Sobra a garrafa, um frasco vazio.";
		}
		@Override protected void drink(Hero hero) {
			quench(hero, 1);
			Buff.prolong(hero, Tipsy.class, Tipsy.MEAD);
			GLog.i("O hidromel desce doce e esquenta o peito.");
			giveEmpty(hero);
		}
		@Override public int value() { return 30 * quantity; }
	}

	public static class Water extends Drink {
		{ image = ItemSpriteSheet.SESHPD_WATER_FLASK; }
		@Override public String name() { return "frasco de água"; }
		@Override public String desc() {
			return "Um frasco cheio de água limpa. Mata a sede (3 goles), recupera _20% da vida_ aos poucos e sobra o frasco vazio. "
					+ "Também serve para salvar carne arriscada, junto com uma erva.";
		}
		@Override protected void drink(Hero hero) {
			quench(hero, 3);
			Healing962.heal(hero, 0.20f);   //962: clean water heals
			GLog.i("Você bebe o frasco de água.");
			giveEmpty(hero);
		}
		@Override public int value() { return 10 * quantity; }
	}

	/** tipsy: more damage, less defence (Wounds reads it) */
	public static class Tipsy extends FlavourBuff {
		public static final float BEER = 150f, MEAD = 300f;
		{ type = buffType.NEUTRAL; announced = true; }
		@Override public int icon() { return BuffIndicator.FURY; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.7f, 0.3f); }
		@Override public float iconFadePercent() { return Math.max(0, (MEAD - visualcooldown()) / MEAD); }
		@Override public String name() { return "Alegre"; }
		@Override public String desc() {
			return "Você bebeu. Bate com mais vontade (_+10% de dano_), mas se protege pior (_-15% de esquiva_).\n\nPassa em " + dispTurns() + ".";
		}
	}

	public static float damageMult(Hero h) { return h.buff(Tipsy.class) != null ? 1.10f : 1f; }
	public static float evasionMult(Hero h) { return h.buff(Tipsy.class) != null ? 0.85f : 1f; }

	// ================================================================ molotov

	public static class Molotov extends Item {
		{
			image = ItemSpriteSheet.SESHPD_MOLOTOV;
			stackable = true;
			defaultAction = AC_THROW;
		}
		@Override public String name() { return "molotov"; }
		@Override public String desc() {
			return "Um frasco cheio de álcool com um pano enfiado no gargalo. Arremesse: _pega fogo_ onde cair e em volta. "
					+ "Cuidado com o fogo perto de você e da grama.";
		}
		@Override
		protected void onThrow(int cell) {
			if (Dungeon.level.pit[cell]) { super.onThrow(cell); return; }
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			for (int off : PathFinder.NEIGHBOURS9) {
				int c = cell + off;
				if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]) {
					GameScene.add(Blob.seed(c, off == 0 ? 6 : 4, Fire.class));
				}
			}
		}
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 25 * quantity; }
	}

	// ================================================================ the empty flask

	public static final String AC_WATER = "FILL_WATER", AC_MOLOTOV = "MAKE_MOLOTOV";

	/** water for the flask: 2 drops from the waterskin */
	public static final int FLASK_DEW = 2;

	public static void flaskActions(Hero hero, ArrayList<String> actions) {
		actions.add(AC_WATER);
		actions.add(AC_MOLOTOV);
	}

	public static String flaskActionName(String action) {
		if (action.equals(AC_WATER)) return "ÁGUA";
		if (action.equals(AC_MOLOTOV)) return "MOLOTOV";
		return null;
	}

	/** Oil.Empty.execute */
	public static void flaskExecute(Hero hero, Item flask, String action) {
		if (action.equals(AC_WATER)) {
			Waterskin w = hero.belongings.getItem(Waterskin.class);
			if (w == null || w.seshpdVolume() < FLASK_DEW) {
				GLog.w("Precisa de " + FLASK_DEW + " gotas de água no cantil para encher o frasco.");
				return;
			}
			w.seshpdUse(FLASK_DEW);
			flask.detach(hero.belongings.backpack);
			Water water = new Water();
			if (!water.collect()) Dungeon.level.drop(water, hero.pos).sprite.drop();
			GLog.p("Você enche o frasco com água do cantil.");
			Sample.INSTANCE.play(Assets.Sounds.DRINK, 0.6f, 1.3f);
			hero.spendAndNext(1f);
		} else if (action.equals(AC_MOLOTOV)) {
			Alcohol alc = hero.belongings.getItem(Alcohol.class);
			TornCloth cloth = hero.belongings.getItem(TornCloth.class);
			if (alc == null || cloth == null) {
				GLog.w("Para um molotov você precisa de _álcool_ e de um _pano rasgado_.");
				return;
			}
			if (alc.useUp()) alc.detach(hero.belongings.backpack);
			cloth.detach(hero.belongings.backpack);
			flask.detach(hero.belongings.backpack);
			Molotov m = new Molotov();
			if (!m.collect()) Dungeon.level.drop(m, hero.pos).sprite.drop();
			GLog.p("Você enche o frasco de álcool e enfia o pano no gargalo. Um molotov.");
			Sample.INSTANCE.play(Assets.Sounds.DRINK, 0.6f, 0.8f);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(2f);
		}
	}

	/** water for saving meat: a water flask (kept as an empty flask) or 2 drops from the waterskin */
	public static boolean hasWater(Hero hero) {
		if (hero.belongings.getItem(Water.class) != null) return true;
		Waterskin w = hero.belongings.getItem(Waterskin.class);
		return w != null && w.seshpdVolume() >= FLASK_DEW;
	}

	public static void useWater(Hero hero) {
		Water f = hero.belongings.getItem(Water.class);
		if (f != null) {
			f.detach(hero.belongings.backpack);
			Oil.Empty e = new Oil.Empty();
			if (!e.collect()) Dungeon.level.drop(e, hero.pos).sprite.drop();
			return;
		}
		Waterskin w = hero.belongings.getItem(Waterskin.class);
		if (w != null) w.seshpdUse(FLASK_DEW);
	}
}
