/*
 * seshpd - Pavor e Inanição: a small round room with a fountain in the middle (player's layout, 7x7 inside).
 * It is added on top of the normal rooms of a regular floor. Stepping into the fountain fills the waterskin
 * for free (no turn), with impure water.
 *
 *   W W W W W W W W W
 *   W W o . . . o W W      o = spot for future scenery (barrels, crates...)
 *   W . . . c . . . W      c = green carpet (EMPTY_SP)
 *   W . . c c c . . W      F = fountain
 *   W . c c F c c . W
 *   W o . c c c . . W
 *   W . . . c . . . W
 *   W W . . . o . W W
 *   W W W W W W W W W
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Point;

public class FountainRoom extends StandardRoom {

	private static final String[] LAYOUT = {
			"WWWWWWWWW",
			"WW.....WW",
			"W...c...W",
			"W..ccc..W",
			"W.ccFcc.W",
			"W..ccc..W",
			"W...c...W",
			"WW.....WW",
			"WWWWWWWWW",
	};

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override public int minWidth() { return 9; }
	@Override public int maxWidth() { return 9; }
	@Override public int minHeight() { return 9; }
	@Override public int maxHeight() { return 9; }

	//doors only where the round floor touches the wall
	@Override
	public boolean canConnect(Point p) {
		if (!super.canConnect(p)) return false;
		int along = (p.x == left || p.x == right) ? p.y - top : p.x - left;
		return along >= 2 && along <= 6;
	}

	@Override
	public void paint(Level level) {
		for (int y = 0; y < 9; y++) {
			for (int x = 0; x < 9; x++) {
				char c = LAYOUT[y].charAt(x);
				int t = c == 'W' ? Terrain.WALL : c == 'c' ? Terrain.EMPTY_SP : c == 'F' ? Terrain.WELL : Terrain.EMPTY;
				Painter.set(level, left + x, top + y, t);
			}
		}
		for (Door door : connected.values()) {
			door.set(Door.Type.REGULAR);
		}
		int center = level.pointToCell(new Point(left + 4, top + 4));
		Blob.seed(center, 1, Fountain.class, level);
	}

	/** called when something steps into a well tile */
	public static void pressCell(int cell) {
		Blob b = Dungeon.level.blobs.get(Fountain.class);
		if (b == null || b.cur[cell] <= 0) return;
		if (Dungeon.hero == null || Dungeon.hero.pos != cell) return;
		Waterskin skin = Dungeon.hero.belongings.getItem(Waterskin.class);
		if (skin == null) {
			Wounds.wash(Dungeon.hero, !Keepsakes.cleanWater());
			GLog.i("A água da fonte corre fria. Você não tem onde guardá-la.");
			return;
		}
		skin.fillFromFountain();
		Wounds.wash(Dungeon.hero, !Keepsakes.cleanWater());
	}

	/** marks the fountain cell and makes it bubble; never runs out */
	public static class Fountain extends Blob {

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
			emitter.start(Speck.factory(Speck.BUBBLE), 0.35f, 0);
		}

		@Override
		public String tileDesc() {
			return "Uma fonte de água corrente. Pise nela para encher o odre (a água não é pura).";
		}
	}
}
