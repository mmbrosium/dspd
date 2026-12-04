package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.HashSet;

/** 954: spore mask, found 2 per floor in the fungus mine. 300 turns of protection from the mine's
 *  toxic and corrosive spores. Only works down in the mine: it is made for that air. */
public class SporeMask extends Item {

	public static final String AC_WEAR = "SESHPD_WEAR";
	public static final float DURATION = 300f;

	{
		image = ItemSpriteSheet.SESHPD_SPORE_MASK;
		stackable = true;
		defaultAction = AC_WEAR;
	}

	@Override public String name() { return "máscara de esporos"; }

	@Override
	public String desc() {
		return "Uma máscara de couro com dois filtros cheios de musgo seco. Os mineiros usavam para passar pelo "
				+ "fungo da mina.\n\nVestir protege do _gás tóxico_ e do _gás corrosivo_ do fungo por _300 turnos_. "
				+ "Só funciona dentro da mina: os filtros foram feitos para aqueles esporos, não para outros gases.";
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> a = super.actions(hero);
		a.add(AC_WEAR);
		return a;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_WEAR.equals(action) ? "VESTIR" : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_WEAR.equals(action)) return;
		detach(hero.belongings.backpack);
		Worn old = hero.buff(Worn.class);
		if (old != null) old.detach();
		Buff.affect(hero, Worn.class, DURATION);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		GLog.p("Você aperta as tiras da máscara. O ar fica com cheiro de musgo.");
		hero.spendAndNext(1f);
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 20 * quantity; }

	public static boolean inMine() {
		return Dungeon.level instanceof MiningLevel;
	}

	public static class Worn extends FlavourBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public HashSet<Class> immunities() {
			HashSet<Class> s = new HashSet<>();
			if (inMine()) { s.add(ToxicGas.class); s.add(CorrosiveGas.class); }
			return s;
		}

		@Override public int icon() { return BuffIndicator.IMMUNITY; }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		@Override public String name() { return "Máscara de esporos"; }
		@Override
		public String desc() {
			return "Os filtros seguram os esporos do fungo: sem dano do gás tóxico e corrosivo "
					+ (inMine() ? "aqui na mina." : "(só dentro da mina — aqui fora ela não adianta).")
					+ "\n\nTurnos restantes: " + dispTurns();
		}
	}
}
