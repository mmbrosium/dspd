package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** 955: the blacksmith's mine has three floors, each with its own tool and its own ore.
 *  Floor 1 (crystal): magic glove + crystal shards. Floor 2 (gnoll): pickaxe + dark gold.
 *  Floor 3 (fungus): purifying bag + fungus nodes. Tools only need to be carried. */
public class MineItems {

	private static abstract class Base extends Item {
		{ unique = true; }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 0; }
	}

	public static class Glove extends Base {
		{ image = ItemSpriteSheet.SESHPD_MINE_GLOVE; }
		@Override public String name() { return "luva mágica"; }
		@Override public String desc() {
			return "Uma luva de couro do ferreiro, costurada com fio encantado. Não precisa vestir: basta levar.\n\n"
					+ "No _1º andar da mina_ (cristais) ela quebra cristais e arranca os _estilhaços de cristal_ das paredes "
					+ "sem que eles se partam. Também serve para golpear o _cristal gigante_.\n\n"
					+ "Sem a luva, os estilhaços viram pó na sua mão.";
		}
	}

	public static class Bag extends Base {
		{ image = ItemSpriteSheet.SESHPD_PURIFY_BAG; }
		@Override public String name() { return "bolsa purificadora"; }
		@Override public String desc() {
			return "Uma bolsa de linho com uma pedra verde costurada na boca. Ela segura os esporos lá dentro.\n\n"
					+ "No _3º andar da mina_ (fungos) ela colhe os _nós de fungo_ das paredes. "
					+ "Sem a bolsa, o nó se desfaz em pó assim que sai da parede.";
		}
	}

	public static class Shard extends Base {
		{ image = ItemSpriteSheet.SESHPD_CRYSTAL_SHARD; stackable = true; }
		@Override public String name() { return "estilhaço de cristal"; }
		@Override public String desc() {
			return "Um caco de cristal que ainda brilha por dentro. O ferreiro paga em favor: _40 estilhaços_ completam o serviço, "
					+ "e cada um a mais vale um favor extra.";
		}
	}

	public static class Node extends Base {
		{ image = ItemSpriteSheet.SESHPD_FUNGUS_NODE; stackable = true; }
		@Override public String name() { return "nó de fungo"; }
		@Override public String desc() {
			return "Um caroço de micélio que ainda pulsa. É assim que o cogumelo gigante se espalha pela mina. "
					+ "O ferreiro paga em favor por cada um que você trouxer (até 40).";
		}
	}
}
