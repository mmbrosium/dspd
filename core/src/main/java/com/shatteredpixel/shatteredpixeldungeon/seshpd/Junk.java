/*
 * seshpd 961 - Pavor e Inanição: junk (tralha). Worth 1 energy in the cauldron, or favor at the blacksmith.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class Junk extends Item {

	{
		stackable = true;
	}

	/** 1 small, 2 medium, 3 large */
	public abstract int size();
	protected abstract String flavor();

	public float weight() { return size() == 1 ? 0.2f : size() == 2 ? 0.6f : 1.2f; }
	public int favor() { return size() == 1 ? 25 : size() == 2 ? 37 : 50; }

	@Override
	public String desc() {
		return flavor() + "\n\nÉ _tralha_: vale _1 de energia_ no caldeirão, ou _" + favor() + " de favor_ com o ferreiro.";
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return quantity; }
	@Override public int energyVal() { return quantity; }

	@SuppressWarnings("unchecked")
	public static final Class<? extends Junk>[] ALL = new Class[]{ WornCloth.class, Rag.class, Rust.class, OpenCan.class, HoledBoot.class, BrokenBlade.class, DullBlade.class, Hilt.class, Pommel.class, Crossguard.class, ArmorPiece.class, RingPiece.class, StaffPiece.class, DeadCrystal.class, BrokenGear.class, BrokenPart.class, CarvedWood.class, CrackedWood.class, SplinteredWood.class, BurntWood.class, UselessCoal.class, BentNail.class, BrokenChain.class, Buckle.class, ChewedBone.class, Shard.class };

	public static Junk randomJunk() {
		return Reflection.newInstance(Random.element(ALL));
	}

	// ------------------------------------------------------------ blacksmith

	public static ArrayList<Item> carried(Hero h) {
		ArrayList<Item> out = new ArrayList<>();
		for (Item i : h.belongings) if (i instanceof Junk) out.add(i);
		return out;
	}

	public static int totalFavor(Hero h) {
		int f = 0;
		for (Item i : carried(h)) f += ((Junk) i).favor() * i.quantity();
		return f;
	}

	/** hands everything over at once */
	public static void giveAll(Hero h) {
		int f = 0, n = 0;
		for (Item i : carried(h)) {
			f += ((Junk) i).favor() * i.quantity();
			n += i.quantity();
			i.detachAll(h.belongings.backpack);
		}
		if (n == 0) return;
		Blacksmith.Quest.favor += f;
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		GLog.p("O ferreiro separa a tralha (" + n + (n == 1 ? " peça" : " peças") + "). +" + f + " de favor.");
		Item.updateQuickslot();
	}

	/** a picker that stays open until the junk runs out or the player closes it */
	public static void choose(final Hero h) {
		if (carried(h).isEmpty()) return;
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Escolha a tralha (favor guardado: " + Blacksmith.Quest.favor + ")"; }
			@Override public boolean itemSelectable(Item item) { return item instanceof Junk; }
			@Override
			public void onSelect(Item item) {
				if (!(item instanceof Junk)) return;
				Item one = item.detach(h.belongings.backpack);
				if (one == null) return;
				int f = ((Junk) one).favor();
				Blacksmith.Quest.favor += f;
				Sample.INSTANCE.play(Assets.Sounds.GOLD);
				GLog.p("O ferreiro fica com " + one.name() + ". +" + f + " de favor.");
				Item.updateQuickslot();
				//reopen right away, so it feels like the same window staying open
				if (!carried(h).isEmpty()) com.watabou.noosa.Game.runOnRenderThread(() -> choose(h));
			}
		});
	}

	public static class WornCloth extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+0; } @Override public String name() { return "pano gasto"; } @Override protected String flavor() { return "Um pedaço de pano puído, bom só pra forrar alguma coisa."; } @Override public int size() { return 1; } }
	/** 965: pulled from vines or cobwebs on the walls - tralha for the blacksmith, and with a stick it makes a splint */
	public static class Rope extends Junk {
		{ image = ItemSpriteSheet.SESHPD_ROPE; }
		@Override public String name() { return "corda improvisada"; }
		@Override protected String flavor() { return "Cipó e fios de teia trançados até virar uma corda. Não aguenta peso, mas amarra bem.\n\nNo caldeirão, com um _graveto_, vira uma _tala_."; }
		@Override public int size() { return 1; }
	}
	public static class RopeSplintRecipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{ inputs = new Class[]{Rope.class, Healing960.Stick.class}; inQuantity = new int[]{1, 1}; cost = 0; output = Splint.class; outQuantity = 1; }
	}
	public static class Rag extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+1; } @Override public String name() { return "trapo"; } @Override protected String flavor() { return "Um trapo sujo e rasgado."; } @Override public int size() { return 1; } }
	public static class Rust extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+2; } @Override public String name() { return "ferrugem"; } @Override protected String flavor() { return "Lascas de ferrugem que caíram de alguma coisa de ferro."; } @Override public int size() { return 1; } }
	public static class OpenCan extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+3; } @Override public String name() { return "lata aberta"; } @Override protected String flavor() { return "Uma lata vazia, aberta à faca. O que tinha dentro sumiu faz tempo."; } @Override public int size() { return 1; } }
	public static class HoledBoot extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+4; } @Override public String name() { return "bota furada"; } @Override protected String flavor() { return "Uma bota sem par, com a sola furada."; } @Override public int size() { return 2; } }
	public static class BrokenBlade extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+5; } @Override public String name() { return "lâmina quebrada"; } @Override protected String flavor() { return "A metade de uma lâmina que partiu no meio."; } @Override public int size() { return 2; } }
	public static class DullBlade extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+6; } @Override public String name() { return "lâmina sem fio"; } @Override protected String flavor() { return "Uma lâmina inteira, mas tão cega que não corta manteiga."; } @Override public int size() { return 2; } }
	public static class Hilt extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+7; } @Override public String name() { return "cabo"; } @Override protected String flavor() { return "O cabo de uma arma, sem a lâmina."; } @Override public int size() { return 1; } }
	public static class Pommel extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+8; } @Override public String name() { return "pomo"; } @Override protected String flavor() { return "O contrapeso redondo do fim de um cabo de espada."; } @Override public int size() { return 1; } }
	public static class Crossguard extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+9; } @Override public String name() { return "guarda de espada"; } @Override protected String flavor() { return "A guarda de uma espada, torta de tanto apanhar."; } @Override public int size() { return 1; } }
	public static class ArmorPiece extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+10; } @Override public String name() { return "peça de armadura"; } @Override protected String flavor() { return "Uma placa solta de alguma armadura velha."; } @Override public int size() { return 3; } }
	public static class RingPiece extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+11; } @Override public String name() { return "peça de anel"; } @Override protected String flavor() { return "Um aro de anel partido. A pedra caiu em algum lugar."; } @Override public int size() { return 1; } }
	public static class StaffPiece extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+12; } @Override public String name() { return "pedaço de cajado"; } @Override protected String flavor() { return "Um pedaço de cajado quebrado. A magia saiu dele faz tempo."; } @Override public int size() { return 2; } }
	public static class DeadCrystal extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+13; } @Override public String name() { return "cristal apagado"; } @Override protected String flavor() { return "Um cristal que já brilhou. Agora é só vidro opaco."; } @Override public int size() { return 1; } }
	public static class BrokenGear extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+14; } @Override public String name() { return "engrenagem quebrada"; } @Override protected String flavor() { return "Uma engrenagem com metade dos dentes faltando."; } @Override public int size() { return 2; } }
	public static class BrokenPart extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+15; } @Override public String name() { return "peça mecânica quebrada"; } @Override protected String flavor() { return "Um pedaço de mecanismo que ninguém mais sabe montar."; } @Override public int size() { return 3; } }
	public static class CarvedWood extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+16; } @Override public String name() { return "madeira talhada"; } @Override protected String flavor() { return "Um pedaço de madeira trabalhada, de algum móvel antigo."; } @Override public int size() { return 2; } }
	public static class CrackedWood extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+17; } @Override public String name() { return "madeira rachada"; } @Override protected String flavor() { return "Uma tábua rachada de ponta a ponta."; } @Override public int size() { return 2; } }
	public static class SplinteredWood extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+18; } @Override public String name() { return "madeira estilhaçada"; } @Override protected String flavor() { return "Lascas de madeira, cheias de farpas."; } @Override public int size() { return 1; } }
	public static class BurntWood extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+19; } @Override public String name() { return "madeira queimada"; } @Override protected String flavor() { return "Um toco de madeira meio carbonizado."; } @Override public int size() { return 2; } }
	public static class UselessCoal extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+20; } @Override public String name() { return "carvão inútil"; } @Override protected String flavor() { return "Carvão úmido e esfarelado. Não pega fogo de jeito nenhum."; } @Override public int size() { return 1; } }
	public static class BentNail extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+21; } @Override public String name() { return "prego torto"; } @Override protected String flavor() { return "Um prego entortado. Dá pra endireitar na forja."; } @Override public int size() { return 1; } }
	public static class BrokenChain extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+22; } @Override public String name() { return "corrente partida"; } @Override protected String flavor() { return "Uns elos de corrente, partidos no meio."; } @Override public int size() { return 2; } }
	public static class Buckle extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+23; } @Override public String name() { return "fivela"; } @Override protected String flavor() { return "Uma fivela de cinto, sem o cinto."; } @Override public int size() { return 1; } }
	public static class ChewedBone extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+24; } @Override public String name() { return "osso roído"; } @Override protected String flavor() { return "Um osso roído por alguma coisa com dentes demais."; } @Override public int size() { return 1; } }
	public static class Shard extends Junk { { image = ItemSpriteSheet.SESHPD_JUNK+25; } @Override public String name() { return "caco de cerâmica"; } @Override protected String flavor() { return "Um caco de pote quebrado."; } @Override public int size() { return 1; } }
}
