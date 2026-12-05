package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** 958: extra pocket. Up to 2 lie on each floor (Pavor); sewing one on is permanent: +1 backpack slot, at most +10. */
public class Pocket extends Item {

	public static final String AC_SEW = "SESHPD_SEW";
	public static final int MAX = 10;

	/** pockets already sewn on in this run, and pockets already placed on floors */
	public static int sewn = 0, placed = 0;

	{
		image = ItemSpriteSheet.SESHPD_POCKET;
		stackable = true;
		defaultAction = AC_SEW;
	}

	@Override public String name() { return "bolso"; }

	@Override
	public String desc() {
		return "Um bolso de pano cru, com linha e agulha presas nele. Costurado na sua roupa, ele fica para sempre.\n\n"
				+ "_Costurar_ dá _+1 espaço na mochila_ (no máximo +" + MAX + "). Você já costurou _" + sewn + "_.";
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> a = super.actions(hero);
		a.add(AC_SEW);
		return a;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_SEW.equals(action) ? "COSTURAR" : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_SEW.equals(action)) return;
		if (sewn >= MAX) {
			GLog.w("Não cabe mais nenhum bolso na sua roupa.");
			return;
		}
		detach(hero.belongings.backpack);
		sewn++;
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		GLog.p("Você costura o bolso na roupa. A mochila ganha mais um espaço (" + sewn + "/" + MAX + ").");
		hero.spendAndNext(3f);
		updateQuickslot();
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 15 * quantity; }

	/** called when a regular Pavor floor is built: 0-2 pockets, never more than MAX in the whole run */
	public static int toPlace() {
		int n = Math.min(Random.Int(3), MAX - placed);
		placed += n;
		return n;
	}

	public static void resetRun() { sewn = 0; placed = 0; }
	public static void save(Bundle b) { b.put("seshpd_pockets", sewn); b.put("seshpd_pockets_placed", placed); }
	public static void load(Bundle b) { sewn = b.getInt("seshpd_pockets"); placed = b.getInt("seshpd_pockets_placed"); }
}
