package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Random;

/** 954: the blacksmith's "afiar" service. A sharpened melee weapon has a 20% chance per hit to cause
 *  an effect that depends on the kind of weapon. Lasts 100 hits, or until the weapon gets worn. */
public class Sharpen {

	public static final int HITS = 100;
	public static final float CHANCE = 0.2f;

	public static final int BLEED = 0, UNSTEADY = 1, CRIPPLE = 2, DAZE = 3, WEAKEN = 4;
	public static final String[] NAMES = {"Sangramento", "Desestabilizar", "Aleijar", "Tontura", "Enfraquecer"};
	public static final String[] DESC = {
			"o alvo sangra",
			"o alvo erra mais (-15% de precisão por 5 turnos)",
			"o alvo fica lento por 3 turnos",
			"o alvo fica tonto e anda sem rumo por 3 turnos",
			"o alvo bate mais fraco por 4 turnos"};

	public static final int BLADE = 0, AXE = 1, BLUNT = 2, PIERCE = 3;
	public static final String[] KINDS = {"lâmina", "machado", "impacto", "perfurante"};
	public static final int[][] OPTIONS = {{BLEED, UNSTEADY}, {BLEED, CRIPPLE}, {DAZE, WEAKEN}, {CRIPPLE, UNSTEADY}};

	public static int kind(Item w) {
		if (w instanceof HandAxe || w instanceof BattleAxe || w instanceof Greataxe
				|| w instanceof Sickle || w instanceof WarScythe) return AXE;
		if (w instanceof Spear || w instanceof Glaive || w instanceof Sai) return PIERCE;
		if (w instanceof Mace || w instanceof WarHammer || w instanceof Flail || w instanceof Cudgel
				|| w instanceof Quarterstaff || w instanceof MagesStaff || w instanceof Gauntlet
				|| w instanceof Gloves || w instanceof RoundShield || w instanceof Greatshield
				|| w instanceof Whip || w instanceof Crossbow) return BLUNT;
		return BLADE;
	}

	public static boolean canSharpen(Item it) {
		return it instanceof MeleeWeapon && Wear.of(it) == 0;
	}

	public static int cost(Item it) {
		int tier = it instanceof MeleeWeapon ? ((MeleeWeapon) it).tier : 1;
		return 40 + 30 * tier;
	}

	public static void clear(Weapon w) {
		w.seshpdSharp = -1;
		w.seshpdSharpHits = 0;
	}

	/** called from Weapon.proc for every hit */
	public static void proc(Weapon w, Char attacker, Char defender, int damage) {
		if (w.seshpdSharp < 0 || w.seshpdSharpHits <= 0) return;
		if (!(attacker instanceof Hero)) return;
		if (Wear.of(w) > 0) { clear(w); return; }
		w.seshpdSharpHits--;
		if (defender.isAlive() && Random.Float() < CHANCE) {
			switch (w.seshpdSharp) {
				case BLEED:    Buff.affect(defender, Bleeding.class).set(Math.max(2, Math.round(damage * 0.4f))); break;
				case UNSTEADY: Buff.affect(defender, Unsteady.class, 5f); break;
				case CRIPPLE:  Buff.affect(defender, Cripple.class, 3f); break;
				case DAZE:     Buff.affect(defender, Vertigo.class, 3f); break;
				case WEAKEN:   Buff.affect(defender, Weakness.class, 4f); break;
			}
			if (defender.sprite != null) {
				defender.sprite.showStatus(0xC8C8D8, NAMES[w.seshpdSharp] + "!");
			}
		}
		if (w.seshpdSharpHits <= 0) {
			clear(w);
			GLog.w("O fio da sua arma se foi.");
		}
	}

	public static String info(Weapon w) {
		if (w.seshpdSharp < 0 || w.seshpdSharpHits <= 0) return "";
		return "\n\nAfiada: _" + NAMES[w.seshpdSharp] + "_ (" + DESC[w.seshpdSharp] + "), 20% de chance por golpe. "
				+ "Restam _" + w.seshpdSharpHits + " golpes_. Some se a arma ficar danificada.";
	}

	/** target's accuracy x0.85 */
	public static class Unsteady extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.VERTIGO; }
		@Override public String name() { return "Desestabilizado"; }
		@Override public String desc() { return "Está desequilibrado e erra mais os golpes (-15% de precisão).\n\nTurnos restantes: " + dispTurns(); }
	}

	// ---- blacksmith flow ----

	public static void offer(Hero hero) {
		boolean any = false;
		for (Item it : hero.belongings) if (canSharpen(it)) any = true;
		if (!any) {
			GLog.w("\"Não vejo arma boa pra afiar. Arma danificada eu limpo antes.\"");
			return;
		}
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Escolha a arma para afiar"; }
			@Override public boolean itemSelectable(Item item) { return canSharpen(item); }
			@Override
			public void onSelect(Item item) {
				if (item == null) return;
				choose((Weapon) item);
			}
		});
	}

	private static void choose(final Weapon w) {
		final int k = kind(w);
		final int cost = cost(w);
		final int[] opt = OPTIONS[k];
		GameScene.show(new WndOptions(new BlacksmithSprite(), "Afiar",
				"\"Arma de " + KINDS[k] + ". Posso deixar o fio de dois jeitos.\"\n\n"
						+ "_" + NAMES[opt[0]] + "_: " + DESC[opt[0]] + ".\n"
						+ "_" + NAMES[opt[1]] + "_: " + DESC[opt[1]] + ".\n\n"
						+ "20% de chance por golpe, dura " + HITS + " golpes ou até a arma ficar danificada. "
						+ "Custa _" + cost + " de ouro_.",
				NAMES[opt[0]] + " (" + cost + ")", NAMES[opt[1]] + " (" + cost + ")", "Deixa pra lá") {
			@Override
			protected void onSelect(int index) {
				if (index > 1) return;
				if (Dungeon.gold < cost) {
					GLog.w("Você não tem ouro suficiente.");
					return;
				}
				Dungeon.gold -= cost;
				w.seshpdSharp = opt[index];
				w.seshpdSharpHits = HITS;
				Item.updateQuickslot();
				GLog.p("O ferreiro passa a pedra no fio. " + w.name() + " agora causa " + NAMES[opt[index]].toLowerCase() + ".");
			}
		});
	}
}
