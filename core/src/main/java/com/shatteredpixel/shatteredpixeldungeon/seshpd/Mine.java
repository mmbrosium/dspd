package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

/** 955: the blacksmith's elevator. Under his forge there are three mine floors, one per job:
 *  1 crystal (glove + shards, crystal spire), 2 gnoll (pickaxe + dark gold, geomancer),
 *  3 fungus (purifying bag + nodes, fungal core). Ore and bosses are paid in favor; everything he does costs favor. */
public class Mine {

	public static final int CRYSTAL = Blacksmith.Quest.CRYSTAL, GNOLL = Blacksmith.Quest.GNOLL, FUNGI = Blacksmith.Quest.FUNGI;
	public static final int NEEDED = 40;      //ore for the full 2000 favor
	public static final int PER = 50;         //favor per ore up to NEEDED
	public static final int EXTRA = 25;       //favor per crystal shard beyond NEEDED
	public static final int BOSS = 1000;

	public static final int SHARPEN_COST = 300;
	public static final int CLEAN_COST = 50;  //per level of wear

	/** new runs use the elevator; old saves with a quest already given keep the classic quest */
	public static boolean elevator = false;
	public static int[] delivered = new int[4];
	public static boolean[] beaten = new boolean[4];
	public static boolean[] paid = new boolean[4];

	public static boolean on() { return elevator && Pavor.active(); } //966 vanilla gate

	public static void reset() {
		elevator = false;
		delivered = new int[4];
		beaten = new boolean[4];
		paid = new boolean[4];
	}

	public static String floorName(int t) {
		switch (t) {
			case CRYSTAL: return "1º andar: cristais";
			case GNOLL:   return "2º andar: gnolls";
			case FUNGI:   return "3º andar: fungos";
			default:      return "?";
		}
	}

	public static String bossName(int t) {
		switch (t) {
			case CRYSTAL: return "cristal gigante";
			case GNOLL:   return "gnoll gigante";
			default:      return "cogumelo gigante";
		}
	}

	/** the mine floor we are standing on (1-3), or 0 */
	public static int floor() {
		if (on() && Dungeon.level instanceof MiningLevel && Dungeon.branch >= 1 && Dungeon.branch <= 3) return Dungeon.branch; //966 vanilla gate
		return 0;
	}

	// ---- favor ----

	public static int favorFor(int t, int n) {
		int f = PER * Math.min(n, NEEDED);
		if (t == CRYSTAL) f += EXTRA * Math.max(0, n - NEEDED);
		return f;
	}

	private static Class<? extends Item> ore(int t) {
		switch (t) {
			case CRYSTAL: return MineItems.Shard.class;
			case GNOLL:   return DarkGold.class;
			default:      return MineItems.Node.class;
		}
	}

	public static String oreName(int t) {
		switch (t) {
			case CRYSTAL: return "estilhaços";
			case GNOLL:   return "ouro escuro";
			default:      return "nós de fungo";
		}
	}

	private static int held(Hero h, int t) {
		Item it = h.belongings.getItem(ore(t));
		return it == null ? 0 : it.quantity();
	}

	/** favor the hero would get by handing everything over now */
	public static int pending(Hero h) {
		int f = 0;
		for (int t = 1; t <= 3; t++) {
			f += favorFor(t, delivered[t] + held(h, t)) - favorFor(t, delivered[t]);
			if (beaten[t] && !paid[t]) f += BOSS;
		}
		return f;
	}

	public static void deliver(Hero h) {
		int total = 0;
		StringBuilder sb = new StringBuilder();
		for (int t = 1; t <= 3; t++) {
			int n = held(h, t);
			if (n > 0) {
				int f = favorFor(t, delivered[t] + n) - favorFor(t, delivered[t]);
				delivered[t] += n;
				Item it = h.belongings.getItem(ore(t));
				it.detachAll(h.belongings.backpack);
				total += f;
				sb.append(n).append(" ").append(oreName(t)).append(" (+").append(f).append("). ");
			}
			if (beaten[t] && !paid[t]) {
				paid[t] = true;
				total += BOSS;
				sb.append(bossName(t)).append(" (+").append(BOSS).append("). ");
			}
		}
		Blacksmith.Quest.favor += total;
		Statistics.questScores[2] += total;
		Item.updateQuickslot();
		GLog.p("O ferreiro confere tudo: " + sb + "Favor: " + Blacksmith.Quest.favor + ".");
	}

	public static boolean spend(int cost) {
		if (Blacksmith.Quest.favor < cost) {
			GLog.w("\"Sem favor, sem serviço.\" (você tem " + Blacksmith.Quest.favor + ", precisa de " + cost + ")");
			return false;
		}
		Blacksmith.Quest.favor -= cost;
		return true;
	}

	public static void bossBeaten() {
		int f = floor();
		if (f > 0) beaten[f] = true;
	}

	// ---- texts ----

	public static String intro() {
		return "\"Debaixo da forja tem uma escotilha com elevador. São _três andares de mina_, um serviço em cada:\n\n"
				+ "_1º andar, cristais:_ leve a _luva mágica_ e me traga _estilhaços de cristal_. Lá embaixo tem um _cristal gigante_.\n"
				+ "_2º andar, gnolls:_ a _picareta_ cava, me traga _ouro escuro_. Cuidado com o _gnoll gigante_.\n"
				+ "_3º andar, fungos:_ a _bolsa purificadora_ colhe os _nós de fungo_. O _cogumelo gigante_ solta gás; tem máscaras lá.\n\n"
				+ "Cada andar paga até 2000 de favor em minério (40 peças) e mais 1000 pelo bicho grande. "
				+ "Estilhaço a mais eu também pago. Tudo que eu faço custa favor. Acabou o favor, acabou o serviço.\"";
	}

	public static String progress() {
		StringBuilder sb = new StringBuilder("\"Como vai a mina?\"\n");
		for (int t = 1; t <= 3; t++) {
			sb.append("\n_").append(floorName(t)).append("_: ")
					.append(delivered[t]).append("/").append(NEEDED).append(" ").append(oreName(t))
					.append(", ").append(bossName(t)).append(beaten[t] ? " derrotado" : " vivo");
		}
		sb.append("\n\nFavor guardado: _").append(Blacksmith.Quest.favor).append("_.");
		return sb.toString();
	}

	/** hands the three tools over at the start */
	public static void giveTools(Hero h) {
		Item[] tools = {new MineItems.Glove(), Blacksmith.Quest.pickaxe != null ? Blacksmith.Quest.pickaxe : new Pickaxe(), new MineItems.Bag()};
		Blacksmith.Quest.pickaxe = null;
		for (Item it : tools) {
			if (!it.doPickUp(h)) Dungeon.level.drop(it, h.pos).sprite.drop();
		}
		GLog.i("Você recebeu a luva mágica, a picareta e a bolsa purificadora.");
	}

	// ---- elevator ----

	public static void elevator(final Hero hero, final LevelTransition t, final Level from) {
		String[] opts = new String[4];
		for (int f = 1; f <= 3; f++) opts[f - 1] = floorName(f) + (beaten[f] ? " ✓" : "");
		opts[3] = "Ficar aqui";
		GameScene.show(new WndOptions(new BlacksmithSprite(), "Elevador",
				"Uma plataforma de madeira presa a correntes. A alavanca tem três marcas.", opts) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index > 2) return;
				LevelTransition go = new LevelTransition(from, t.cell(), t.type, t.destDepth, index + 1, t.destType);
				from.seshpdSuperTransition(hero, go);
			}
		});
	}

	// ---- mining ----

	public static boolean hasGlove(Hero h) { return h.belongings.getItem(MineItems.Glove.class) != null; }
	public static boolean hasBag(Hero h)   { return h.belongings.getItem(MineItems.Bag.class) != null; }

	/** may the hero dig this cell with what they carry? */
	public static boolean canMine(Hero h, int cell) {
		int m = Dungeon.level.map[cell];
		boolean diggable = m == Terrain.WALL || m == Terrain.WALL_DECO || m == Terrain.MINE_CRYSTAL || m == Terrain.MINE_BOULDER;
		if (!diggable) return false;
		if (h.belongings.getItem(Pickaxe.class) != null) return true;
		int f = floor();
		if (f == CRYSTAL && hasGlove(h)) return true;
		return f == FUNGI && hasBag(h) && m == Terrain.WALL_DECO;
	}

	/** the ore that comes out of a vein on this floor, or null if it breaks (wrong tool). Classic quest: dark gold. */
	public static Item oreFromVein(Hero h) {
		int f = floor();
		if (f == CRYSTAL) {
			if (hasGlove(h)) return new MineItems.Shard();
			GLog.w("O estilhaço vira pó na sua mão. Você precisa da luva mágica.");
			return null;
		}
		if (f == FUNGI) {
			if (hasBag(h)) return new MineItems.Node();
			GLog.w("O nó de fungo se desfaz em pó. Você precisa da bolsa purificadora.");
			return null;
		}
		return new DarkGold();
	}

	/** something to hit the crystal spire with: the pickaxe, or the glove acting as one */
	private static final Pickaxe GLOVE_PICK = new Pickaxe();
	public static Pickaxe spireTool(Hero h) {
		Pickaxe p = h.belongings.getItem(Pickaxe.class);
		if (p != null) return p;
		return hasGlove(h) ? GLOVE_PICK : null;
	}

	// ---- save ----

	public static void store(Bundle node) {
		node.put("seshpd_elevator", elevator);
		node.put("seshpd_delivered", delivered);
		node.put("seshpd_beaten", beaten);
		node.put("seshpd_paid", paid);
	}

	public static void restore(Bundle node) {
		reset();
		if (node == null || node.isNull()) return;
		elevator = node.getBoolean("seshpd_elevator");
		if (node.contains("seshpd_delivered")) {
			delivered = node.getIntArray("seshpd_delivered");
			beaten = node.getBooleanArray("seshpd_beaten");
			paid = node.getBooleanArray("seshpd_paid");
		}
	}
}
