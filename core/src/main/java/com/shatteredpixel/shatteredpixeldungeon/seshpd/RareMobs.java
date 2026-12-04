/*
 * seshpd - Pavor e Inanição: rare variants for the mobs that had none (1 in 50, like the albino rat).
 *  - morcego pálido (bat): drinks all the blood it draws, bites open wounds; always drops a healing potion
 *  - DM-100 sobrecarregado: its lightning can stun for a moment, and it bursts in sparks when destroyed; drops oil
 *  - carniçal pútrido (ghoul): rotten bites poison and infect
 *  - golem rúnico: runes soak up magic and elements, heavy blows cripple; always drops equipment
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM100Sprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GolemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashMap;

public class RareMobs {

	/** Pavor only: base class -> its new rare variant */
	public static final HashMap<Class<? extends Mob>, Class<? extends Mob>> ALTS = new HashMap<>();
	static {
		ALTS.put(Bat.class, PaleBat.class);
		ALTS.put(DM100.class, OverloadedDM.class);
		ALTS.put(Ghoul.class, PutridGhoul.class);
		ALTS.put(Golem.class, RunicGolem.class);
	}

	public static Class<? extends Mob> alt(Class<? extends Mob> cl) {
		return Pavor.active() ? ALTS.get(cl) : null;
	}

	// ================================================================ morcego pálido

	public static class PaleBat extends Bat {
		{
			spriteClass = PaleBatSprite.class;
			HP = HT = 40;
			EXP = 10;
		}
		@Override public String name() { return "morcego pálido"; }
		@Override public String description() {
			return "Um morcego branco como osso, de asas cor de sangue. Bebe _todo o sangue_ que tira e suas mordidas "
					+ "deixam feridas abertas. Raro. Sempre carrega uma poção de cura.";
		}
		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);   // the bat heals damage - 4
			int extra = Math.min(4, HT - HP);
			if (damage > 0 && extra > 0) {
				HP += extra;
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(extra), FloatingText.HEALING);
			}
			if (damage > 0 && Random.Int(3) == 0) Buff.affect(enemy, Bleeding.class).set(Random.NormalFloat(3, 5));
			return damage;
		}
		@Override public float lootChance() { return 1f; }
	}

	public static class PaleBatSprite extends BatSprite {
		public PaleBatSprite() { super(); texture("sprites/seshpd_bat_rare.png"); frame(idle.frames[0]); }
	}

	// ================================================================ DM-100 sobrecarregado

	public static class OverloadedDM extends DM100 {
		{
			spriteClass = OverloadedDMSprite.class;
			HP = HT = 30;
			EXP = 9;
			loot = Oil.Flask.class;
			lootChance = 1f;
		}
		@Override public String name() { return "DM-100 sobrecarregado"; }
		@Override public String description() {
			return "Um DM-100 enferrujado, com o olho em brasa. Os raios dele podem te _paralisar_ por um instante, "
					+ "e quando é destruído ele _explode em faíscas_ em volta. Raro. Sempre deixa um frasco de óleo.";
		}
		@Override
		protected boolean doAttack(Char enemy) {
			int before = enemy.HP;
			boolean ranged = !Dungeon.level.adjacent(pos, enemy.pos);
			boolean r = super.doAttack(enemy);
			if (ranged && enemy.isAlive() && enemy.HP < before && Random.Int(3) == 0) {
				Buff.prolong(enemy, Paralysis.class, 1f);
				if (enemy == Dungeon.hero) GLog.w("O choque te paralisa!");
			}
			return r;
		}
		@Override
		public void die(Object cause) {
			super.die(cause);
			if (sprite != null && sprite.visible) sprite.centerEmitter().burst(SparkParticle.FACTORY, 12);
			for (int off : PathFinder.NEIGHBOURS8) {
				Char c = Actor.findChar(pos + off);
				if (c != null && c.isAlive()) {
					c.damage(Random.NormalIntRange(2, 6), new DM100.LightningBolt());
					if (c.sprite != null) c.sprite.flash();
					if (c == Dungeon.hero && !c.isAlive()) Dungeon.fail(this);
				}
			}
		}
	}

	public static class OverloadedDMSprite extends DM100Sprite {
		public OverloadedDMSprite() { super(); texture("sprites/seshpd_dm100_rare.png"); frame(idle.frames[0]); }
	}

	// ================================================================ carniçal pútrido

	public static class PutridGhoul extends Ghoul {
		{
			spriteClass = PutridGhoulSprite.class;
			HP = HT = 60;
			EXP = 7;
			loot = Herb.Blue.class;
			lootChance = 0.5f;
		}
		@Override public String name() { return "carniçal pútrido"; }
		@Override public String description() {
			return "Um carniçal verde de podre, que fede de longe. As mordidas dele _envenenam_ e podem _infeccionar_ a ferida. "
					+ "Raro. Às vezes carrega uma erva azul.";
		}
		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (damage > 0) {
				if (Random.Int(3) == 0) Buff.affect(enemy, Poison.class).set(3);
				if (enemy instanceof Hero && Random.Int(5) == 0 && enemy.buff(Wounds.Infection.class) == null
						&& enemy.buff(Wounds.Parasites.class) == null) {
					Buff.affect(enemy, Wounds.Infection.class);
					GLog.n("A mordida pútrida infeccionou!");
				}
			}
			return damage;
		}
	}

	public static class PutridGhoulSprite extends GhoulSprite {
		public PutridGhoulSprite() { super(); texture("sprites/seshpd_ghoul_rare.png"); frame(idle.frames[0]); }
	}

	// ================================================================ golem rúnico

	public static class RunicGolem extends Golem {
		{
			spriteClass = RunicGolemSprite.class;
			HP = HT = 150;
			EXP = 15;
		}
		@Override public String name() { return "golem rúnico"; }
		@Override public String description() {
			return "Um golem de pedra azulada, coberto de runas que brilham. As runas _absorvem um terço_ da magia e dos elementos, "
					+ "e os golpes dele _aleijam_. Raro. Sempre deixa um equipamento.";
		}
		@Override
		public void damage(int dmg, Object src) {
			if (!(src instanceof Char)) dmg = Math.round(dmg * 0.67f);
			super.damage(dmg, src);
		}
		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (damage > 0 && Random.Int(2) == 0) Buff.prolong(enemy, Cripple.class, 3f);
			return damage;
		}
		@Override public float lootChance() { return 1f; }
	}

	public static class RunicGolemSprite extends GolemSprite {
		public RunicGolemSprite() { super(); texture("sprites/seshpd_golem_rare.png"); frame(idle.frames[0]); }
	}
}
