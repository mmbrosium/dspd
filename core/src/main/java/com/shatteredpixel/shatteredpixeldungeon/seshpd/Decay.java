/*
 * seshpd 958 - Pavor: decayed enemies. Any common enemy (rat, gnoll, crab, skeleton, ...) can come mouldy or rotten,
 * so every species gets two more versions without new animations.
 *  - Mofado (mouldy): a fungus took it. Its hits can make you sick (Enjoo); when it dies it bursts in a cloud of spores.
 *  - Podre (rotten, missing a limb): something already ate part of it. Less life and slower, but its bites infect.
 * Built on ChampionEnemy so it reuses the attack/damage hooks, but it is not a champion (no warning, no aura ring).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Decay {

	public static final float CHANCE = 0.12f; // each, from floor 2

	/** called for every enemy a level spawns (next to the champion roll) */
	public static void roll(Mob m) {
		if (!Pavor.active() || Dungeon.depth < 2 || IntroLevel.on() || TestLevel.on()) return;
		float r = Random.Float(); // always rolled, so the level generation stays the same with or without a hit
		if (m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS)
				|| m.properties().contains(Char.Property.INORGANIC) || m.properties().contains(Char.Property.FIERY)
				|| m.alignment != Char.Alignment.ENEMY || m.buff(ChampionEnemy.class) != null) return;
		if (r < CHANCE && !m.properties().contains(Char.Property.DEMONIC)) Buff.affect(m, Mouldy.class);
		else if (r < 2 * CHANCE) Buff.affect(m, Rotten.class);
	}

	/** name tag: "rato (mofado)" */
	public static String tag(Char ch, String name) {
		if (ch.buff(Mouldy.class) != null) return name + " (mofado)";
		if (ch.buff(Rotten.class) != null) return name + " (podre)";
		return name;
	}

	/** the tint survives damage flashes */
	public static void retint(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s) {
		if (s.ch == null) return;
		Base b = s.ch.buff(Base.class);
		if (b != null && !b.off) s.tint(b.tintColor(), 0.35f);
	}

	public static float speed(Char ch) {
		return ch.buff(Rotten.class) != null ? 0.75f : 1f;
	}

	public static void onDeath(Mob m) {
		if (m.buff(Mouldy.class) == null || Dungeon.level == null) return;
		GameScene.add(Blob.seed(m.pos, 20 + 2 * Dungeon.depth, ToxicGas.class));
		CellEmitter.get(m.pos).burst(Speck.factory(Speck.TOXIC), 8);
		Hero h = Dungeon.hero;
		if (h != null && h.isAlive() && Dungeon.level.adjacent(h.pos, m.pos) && h.buff(SporeMask.Worn.class) == null) {
			Buff.prolong(h, Wounds.Nausea.class, Wounds.Nausea.DURATION);
			GLog.w("O corpo mofado estoura em esporos. Você respira um pouco.");
		}
	}

	public static abstract class Base extends ChampionEnemy {
		{ type = buffType.NEGATIVE; rays = 0; }
		Emitter spores;
		boolean off = false;
		int tintColor() { return color; }

		abstract int particle();

		@Override
		public void fx(boolean on) {
			if (target.sprite == null) return;
			off = !on;
			if (on) {
				target.sprite.tint(color, 0.35f);
				if (spores == null) spores = target.sprite.emitter();
				spores.pour(Speck.factory(particle()), 1.2f);
			} else {
				target.sprite.resetColor();
				if (spores != null) { spores.on = false; spores = null; }
			}
		}
	}

	public static class Mouldy extends Base {
		{ color = 0x7FA050; }
		@Override int particle() { return Speck.TOXIC; }

		@Override
		public void onAttackProc(Char enemy) {
			if (enemy instanceof Hero && Random.Int(8) == 0 && enemy.buff(SporeMask.Worn.class) == null) {   //960: was 1 in 4
				Buff.prolong(enemy, Wounds.Nausea.class, 8f);
			}
		}

		@Override public String name() { return "Mofado"; }
		@Override public String desc() {
			return "Um fungo tomou conta deste inimigo. Os golpes podem dar _enjoo_, e ao morrer ele estoura numa nuvem de esporos.\n\nUma máscara contra esporos protege.";
		}
	}

	public static class Rotten extends Base {
		{ color = 0x6E5A3A; }
		@Override int particle() { return Speck.STENCH; }

		private boolean cut = false;

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)) {
				if (!cut) { // a missing limb: a quarter less life
					cut = true;
					target.HT = Math.max(1, Math.round(target.HT * 0.75f));
					target.HP = Math.min(target.HP, target.HT);
				}
				return true;
			}
			return false;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (enemy instanceof Hero && Random.Int(7) == 0 && enemy.buff(Wounds.Infection.class) == null   //960: was 1 in 3
					&& enemy.buff(Wounds.Parasites.class) == null) {
				Buff.affect(enemy, Wounds.Infection.class);
				GLog.w("A mordida podre deixa a ferida suja: infecção.");
			}
		}

		@Override public float meleeDamageFactor() { return 0.9f; }

		@Override public String name() { return "Podre (falta um membro)"; }
		@Override public String desc() {
			return "Algo já comeu parte deste inimigo: falta um membro. Tem menos vida e é mais lento, mas a mordida podre _infecciona_.";
		}

		@Override
		public void storeInBundle(Bundle bundle) { super.storeInBundle(bundle); bundle.put("cut", cut); }
		@Override
		public void restoreFromBundle(Bundle bundle) { super.restoreFromBundle(bundle); cut = bundle.getBoolean("cut"); }
	}
}
