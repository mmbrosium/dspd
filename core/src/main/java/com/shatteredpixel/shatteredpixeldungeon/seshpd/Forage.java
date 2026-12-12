/*
 * seshpd 960 - Pavor e Inanição: some tall grass glints green - something useful is caught in it
 * (sticks, stone chips, gravel, flint, straw, clay, mud...). Tap it to pick it out (1 turn).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Forage extends Blob {

	/** chance for each tall grass cell */
	public static final float CHANCE = 0.14f;   //966: a bit more (herbs come from here now)

	@Override
	protected void evolve() {
		int cell;
		for (int i = area.top - 1; i <= area.bottom; i++) {
			for (int j = area.left - 1; j <= area.right; j++) {
				cell = j + i * Dungeon.level.width();
				if (Dungeon.level.insideMap(cell)) {
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		SceneryView.buildForage(this);
	}

	@Override
	public String tileDesc() { return null; }

	public static Forage get() {
		return Dungeon.level == null ? null : (Forage) Dungeon.level.blobs.get(Forage.class);
	}

	private static boolean grass(int t) {
		return t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.GRASS;
	}

	/** something to pick out of the grass at this cell? */
	public static boolean at(int cell) {
		Forage f = get();
		return f != null && cell >= 0 && cell < f.cur.length && f.cur[cell] > 0 && grass(Dungeon.level.map[cell]);
	}

	/** level generation: mark some of the tall grass */
	public static void place(Level level) {
		if (!Pavor.active()) return;
		Forage f = null;
		for (int c = 0; c < level.length(); c++) {
			int t = level.map[c];
			if ((t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) && Random.Float() < CHANCE) {
				if (f == null) f = Blob.seed(c, 1, Forage.class, level);
				else f.seed(level, c, 1);
			}
		}
	}

	/** our hero picks it out; returns the time it took */
	public static float collect(Hero hero, int cell) {
		Forage f = get();
		if (f == null) return 0;
		if (TestLevel.on()) {   //973: the effect only, nothing found (the glint goes, as in a real floor)
			f.cur[cell] = 0;
			f.off[cell] = 0;
			SceneryView.searched(cell);
			hero.sprite.turnTo(hero.pos, cell);
			CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
			Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 0.8f, 1.2f);
			GLog.i("Mapa de testes: você remexe no mato, mas aqui não sai nada.");
			return 1f;
		}
		f.cur[cell] = 0;
		f.off[cell] = 0;
		SceneryView.searched(cell);
		hero.sprite.turnTo(hero.pos, cell);
		CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
		Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 0.8f, 1.2f);
		//966: the grass is where herbs are now (they no longer lie on the floor)
		float r = Random.Float();
		Item found = r < 0.35f ? Herb.randomHerb() : r < 0.45f ? Healing962.randomChew() : r < 0.50f ? new Healing962.Rosemary() : Healing960.randomJunk();
		GLog.p("Você remexe no mato e encontra: " + found.title() + ".");
		if (!found.doPickUp(hero, hero.pos)) Dungeon.level.drop(found, hero.pos).sprite.drop();
		return 1f;
	}
}
