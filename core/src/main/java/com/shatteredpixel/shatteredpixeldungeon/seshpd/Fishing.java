package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 966: fishing net. Made from 1 piece of wood + 2 cords/rags in the alchemy pot.
 * Cast it into water with at least 3x3 of water around the spot; between 10 and 300 turns later something
 * gets caught (fish, a piranha cut, or junk). 3 casts, then it tears.
 */
public class Fishing {

	public static boolean waterAround(int cell) {
		if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return false;
		int w = Dungeon.level.width();
		int x = cell % w, y = cell / w;
		if (x < 1 || y < 1 || x >= w - 1 || y >= Dungeon.level.height() - 1) return false;
		for (int dy = -1; dy <= 1; dy++)
			for (int dx = -1; dx <= 1; dx++)
				if (Dungeon.level.map[cell + dx + dy * w] != Terrain.WATER) return false;
		return true;
	}

	public static class Net extends Item {

		public static final String AC_CAST = "CAST";
		public int uses = 3;

		{
			image = ItemSpriteSheet.SESHPD_NET;
			defaultAction = AC_CAST;
			stackable = false;
		}

		@Override public String name() { return "rede de pesca"; }

		@Override
		public String desc() {
			String s = "Uma rede tosca, feita de madeira e corda velha. Jogue-a num lugar com _bastante água_ "
					+ "(pelo menos 3x3) e espere: cedo ou tarde alguma coisa fica presa nela.\n\n"
					+ "Pode vir um _peixe_, uma _piranha_... ou só tralha do fundo.";
			s += "\n\nUsos restantes: _" + uses + "_ de 3.";
			NetCast nc = Dungeon.hero == null ? null : Dungeon.hero.buff(NetCast.class);
			if (nc != null) s += "\n\nUma rede já está na água.";
			return s;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> a = super.actions(hero);
			a.add(AC_CAST);
			return a;
		}

		@Override
		public String actionName(String action, Hero hero) {
			if (action.equals(AC_CAST)) return "LANÇAR";
			return super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (!action.equals(AC_CAST)) return;
			if (hero.buff(NetCast.class) != null) {
				GLog.w("Você já tem uma rede na água. Espere ela pegar alguma coisa.");
				return;
			}
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					if (Dungeon.level.distance(hero.pos, cell) > 3 || !Dungeon.level.heroFOV[cell]) {
						GLog.w("Longe demais para jogar a rede.");
						return;
					}
					if (!waterAround(cell)) {
						GLog.w("Esta região não possui água suficiente para gerar peixes.");
						return;
					}
					uses--;
					NetCast nc = Buff.affect(hero, NetCast.class);
					nc.set(cell, Dungeon.depth, Random.IntRange(10, 300));
					Sample.INSTANCE.play(Assets.Sounds.WATER);
					hero.sprite.operate(cell);
					hero.spendAndNext(1f);
					if (uses <= 0) {
						detach(hero.belongings.backpack);
						GLog.i("Você joga a rede na água. Ela está tão gasta que este vai ser o último lance.");
					} else {
						GLog.i("Você joga a rede na água. Agora é esperar.");
					}
				}
				@Override
				public String prompt() { return "Onde jogar a rede?"; }
			});
		}

		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 10; }

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("uses", uses); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); if (b.contains("uses")) uses = b.getInt("uses"); }
	}

	/** the net in the water: counts down, then leaves the catch where it was cast */
	public static class NetCast extends Buff {

		{ type = buffType.NEUTRAL; }

		int cell, depth, left;

		void set(int cell, int depth, int left) { this.cell = cell; this.depth = depth; this.left = left; }

		@Override
		public boolean act() {
			if (--left <= 0) {
				if (Dungeon.depth == depth && Dungeon.level != null && cell >= 0 && cell < Dungeon.level.length()) {
					Item got = rollCatch();
					Dungeon.level.drop(got, cell).sprite.drop();
					if (got instanceof Junk) GLog.i("A rede voltou com " + got.name() + " do fundo.");
					else GLog.p("Algo se debate na rede! Você pegou: " + got.name() + ".");
					Sample.INSTANCE.play(Assets.Sounds.WATER);
				} else {
					GLog.w("A rede que você deixou em outro andar se perdeu na correnteza.");
				}
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		static Item rollCatch() {
			float r = Random.Float();
			if (r < 0.65f) return new Food963.Naco(Food963.Naco.FISH);
			if (r < 0.90f) return new Food963.Naco(Food963.Naco.PIRANHA);
			Item j = Healing960.randomJunk();
			return j != null ? j : new Food963.Naco(Food963.Naco.FISH);
		}

		@Override public String name() { return "Rede na água"; }
		@Override public String desc() { return "Sua rede está na água. Alguma coisa deve cair nela em breve."; }

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cell", cell); b.put("depth", depth); b.put("left", left); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cell = b.getInt("cell"); depth = b.getInt("depth"); left = b.getInt("left"); }
	}

	static boolean wood(Item i) {
		return i instanceof Healing960.Stick || i instanceof Junk.CarvedWood || i instanceof Junk.CrackedWood || i instanceof Junk.SplinteredWood;
	}
	static boolean cord(Item i) {
		return i instanceof Junk.Rope || i instanceof Junk.Rag || i instanceof TornCloth;
	}

	/** 1 piece of wood + 2 cords / rags / torn cloth, in 3 slots */
	public static class NetRecipe extends Recipe {
		@Override
		public boolean testIngredients(ArrayList<Item> in) {
			if (in.size() != 3) return false;
			int w = 0, c = 0;
			for (Item i : in) {
				if (i.quantity() < 1) return false;
				if (wood(i)) w++;
				else if (cord(i)) c++;
				else return false;
			}
			return w == 1 && c == 2;
		}
		@Override public int cost(ArrayList<Item> in) { return 0; }
		@Override
		public Item brew(ArrayList<Item> in) {
			if (!testIngredients(in)) return null;
			for (Item i : in) i.quantity(i.quantity() - 1);
			return new Net();
		}
		@Override public Item sampleOutput(ArrayList<Item> in) { return new Net(); }
	}

	/** Mob.rollToDropLoot: piranhas leave a cut of their meat (Pavor) */
	public static void mobDied(Mob m) {
		if (!Pavor.active() || !(m instanceof Piranha) || m.pos < 0 || Dungeon.level == null) return;
		if (Random.Float() < 0.5f) Dungeon.level.drop(new Food963.Naco(Food963.Naco.PIRANHA), m.pos).sprite.drop();
	}
}
