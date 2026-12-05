package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/** 958 (Pavor): rotten plank with rusty nails, always hidden. Bleeding, a limp, and the wound gets infected
 *  (untreated, the infection turns into "Corroendo por parasitas"). Breaks after one use. */
public class NailPlankTrap extends Trap {

	{
		color = ORANGE;
		shape = GRILL;
		canBeHidden = true;
	}

	@Override
	public String name() { return "tábua com pregos"; }

	@Override
	public String desc() {
		return "Uma tábua podre cheia de pregos enferrujados, escondida no chão. Quem pisa sangra, manca por um tempo "
				+ "e a ferida infecciona: sem tratamento (álcool, depois bandagem) ela vira _Corroendo por parasitas_.";
	}

	@Override
	public void activate() {
		Char ch = Actor.findChar(pos);
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.center(pos).burst(BloodParticle.BURST, 6);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STAB);
		}
		if (ch == null || ch.flying) return;
		int dmg = 2 + Dungeon.scalingDepth() / 2;
		ch.damage(dmg, this);
		if (!ch.isAlive()) return;
		Buff.affect(ch, Bleeding.class).set(2 + Dungeon.scalingDepth() / 3f);
		Buff.prolong(ch, Cripple.class, 4f);
		if (ch instanceof Hero) {
			if (ch.buff(Wounds.Parasites.class) == null && ch.buff(Wounds.Infection.class) == null) {
				Buff.affect(ch, Wounds.Infection.class);
			}
			GLog.n("Pregos enferrujados atravessam o seu pé! A ferida vai infeccionar se você não tratar.");
		}
	}
}
