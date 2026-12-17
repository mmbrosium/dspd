/*
 * seshpd - Pavor e Inanição: furnishing the level. One in three ordinary rooms (plain rectangles) of the sewers and
 * the prison becomes a themed room (storeroom, kitchen, latrine, rat den / dining hall, armoury, cell, guard room,
 * torture room, chapel). The other rooms get a few loose barrels and crates as before. Every solid piece is checked
 * so it never cuts a path.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SceneryDefs.*;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class SceneryRooms {

	static boolean DEBUG970 = false;

	public static void place(RegularLevel level) {
		if (!Pavor.active() || Dungeon.depth <= 0) return;

		ArrayList<Room> plain = new ArrayList<>(), other = new ArrayList<>();
		for (Room r : level.rooms()) {
			if (!(r instanceof StandardRoom) || odd(r) || r instanceof FountainRoom || r instanceof SafeRoom || r.isEntrance() || r.isExit()) continue;
			if (r instanceof SpecialRoom || r instanceof SecretRoom) continue;
			if (r.width() < 5 || r.height() < 5) continue;
			if (isPlain(level, r)) plain.add(r);   //970: every region has themed rooms now
			else other.add(r);
		}

		// 1 in 3 rooms becomes a themed room (at least one when there is a plain room)
		int total = plain.size() + other.size();
		//970: the deeper, the more of them (sewers/prison 1 in 3, caves 1 in 2.5, city 1 in 2, depths 1 in 1.7)
		int dz = Dungeon.depth;
		float per = dz <= 10 ? 3f : dz <= 15 ? 2.5f : dz <= 20 ? 2f : 1.7f;
		int themed = Math.min(plain.size(), Math.max(plain.isEmpty() ? 0 : 1, Math.round(total / per)));
		Random.shuffle(plain);
		int[] pool = Dungeon.depth <= 5
				? new int[]{SceneryTexts.DEPOSITO, SceneryTexts.COZINHA, SceneryTexts.LATRINA, SceneryTexts.TOCA, SceneryTexts.SALA}
				: Dungeon.depth <= 10 ? new int[]{SceneryTexts.REFEITORIO, SceneryTexts.ARSENAL, SceneryTexts.CELA, SceneryTexts.GUARDAS,
				SceneryTexts.TORTURA, SceneryTexts.CAPELA}
				: level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel ? new int[]{SceneryTexts.MINA}   //970
				: Dungeon.depth <= 15 ? new int[]{SceneryTexts.GALERIA, SceneryTexts.ACAMPAMENTO, SceneryTexts.NINHO}
				: Dungeon.depth <= 20 ? new int[]{SceneryTexts.OFICINA, SceneryTexts.MAQUINAS, SceneryTexts.SALAO}
				: new int[]{SceneryTexts.BATALHA, SceneryTexts.RUINAS, SceneryTexts.SANTUARIO};
		ArrayList<Integer> themes = new ArrayList<>();
		for (int t : pool) themes.add(t);
		Random.shuffle(themes);

		for (int i = 0; i < plain.size(); i++) {
			Room r = plain.get(i);
			if (i < themed) {
				int theme = themes.get(i % themes.size());
				new Ctx(level, r).paint(theme);
				Scenery b = (Scenery) level.blobs.get(Scenery.class);
				if (b != null) {
					int[] old = b.rooms, n = new int[old.length + 6];
					System.arraycopy(old, 0, n, 0, old.length);
					n[old.length] = r.left; n[old.length + 1] = r.top; n[old.length + 2] = r.right; n[old.length + 3] = r.bottom;
					n[old.length + 4] = theme; n[old.length + 5] = 0;
					b.rooms = n;
				}
			} else {
				other.add(r);
			}
		}
		for (Room r : other) new Ctx(level, r).scatter();
		if (DEBUG970) {
			Scenery sb = (Scenery) level.blobs.get(Scenery.class);
			int[] cnt = new int[SceneryDefs.DEFS.length];
			if (sb != null) for (int i = 0; i < sb.cur.length; i++) if (sb.cur[i] > 0) cnt[Scenery.decode(sb.cur[i])]++;
			StringBuilder t = new StringBuilder("[SCN] depth " + Dungeon.depth + " themed " + themed + "/" + total + " plain " + plain.size() + ":");
			for (int i = 0; i < cnt.length; i++) if (cnt[i] > 0) t.append(' ').append(SceneryDefs.DEFS[i].bare()).append('=').append(cnt[i]);
			System.out.println(t);
		}

		//950: the prison has lanterns on the floor and lamp posts (decorative, they only give light)
		//960: every region has its own light sources now (torches, campfires, fire barrels, candles, lamps)
		for (Room r : level.rooms()) {
			if (!(r instanceof StandardRoom) || odd(r) || r instanceof SecretRoom || r instanceof SafeRoom) continue;
			if (r.width() < 5 || r.height() < 5) continue;
			int n = (r.width() >= 8 && r.height() >= 8) ? 2 : (Random.Int(10) < 6 ? 1 : 0);
			new Ctx(level, r).lights(n);
		}

		//965: vines and cobwebs on the walls (sewers and caves; only cobwebs in the prison) - they give a rope
		if (Dungeon.depth <= 15) {
			for (Room r : level.rooms()) {
				if (!(r instanceof StandardRoom) || odd(r) || r instanceof SecretRoom || r instanceof SafeRoom) continue;
				if (r.width() < 4 || Random.Int(4) != 0) continue;
				boolean prison = Dungeon.depth >= 6 && Dungeon.depth <= 10;
				new Ctx(level, r).wallSome(1, prison ? new int[]{WALL_WEB_} : new int[]{WALL_VINES_, WALL_VINES_, WALL_WEB_});
			}
		}

		//964: one campfire per floor (not on boss floors nor the floor before them, which has the safe room's beds)
		int dd = Dungeon.depth;
		if (dd % 5 != 0 && dd % 5 != 4) {
			ArrayList<Room> rs = new ArrayList<>();
			for (Room r : level.rooms()) {
				if (!(r instanceof StandardRoom) || odd(r) || r instanceof SecretRoom || r instanceof SafeRoom || r instanceof FountainRoom) continue;
				if (r.width() >= 6 && r.height() >= 6) rs.add(r);
			}
			Random.shuffle(rs);
			for (Room r : rs) if (new Ctx(level, r).campfire()) break;
		}
	}

	/** 969: rooms that already have a look of their own (burned, minefield, ritual, shop...) get no furniture */
	static boolean odd(Room r) {
		return r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BurnedRoom
				|| r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MinefieldRoom
				|| r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualRoom
				|| r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom
				|| r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom
				|| r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
	}

	/** room with enough ordinary floor to furnish (pillars, deco lines, cells etc. are fine: every piece checks
	 *  its own cell) - at least half of the inside and 9 cells */
	private static boolean isPlain(Level level, Room r) {
		int w = level.width(), free = 0, all = 0;
		for (int y = r.top + 1; y < r.bottom; y++) {
			for (int x = r.left + 1; x < r.right; x++) {
				int t = level.map[x + y * w];
				all++;
				if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS) free++;
			}
		}
		return free >= 9 && free * 2 >= all;
	}

	// ------------------------------------------------------------ painting one room
	/** 971: everything that gives light (placement spacing, and it stays drawn once seen, like the map) */
	public static boolean isLight(int t) {
		return t == SceneryDefs.LAMP_ || t == SceneryDefs.LAMP_POST_ || t == SceneryDefs.CANDLES_ || t == SceneryDefs.TORCH_
				|| t == SceneryDefs.CAMPFIRE_ || t == SceneryDefs.FIRE_BARREL_ || (t >= SceneryDefs.CANDEEIRO_ && t <= SceneryDefs.FIRE_CRYSTAL_)
				|| t == SceneryDefs.CARBIDE_ || t == SceneryDefs.BRAZIER_ || t == SceneryDefs.RUNE_PILLAR_ || t == SceneryDefs.SULFUR_
				|| t == SceneryDefs.BONE_ALTAR_ || t == SceneryDefs.SAFE_SIGN_;
	}

	private static class Ctx {
		final Level level;
		final Room r;
		final int w;
		final HashSet<Integer> used = new HashSet<>();

		Ctx(Level level, Room r) {
			this.level = level; this.r = r; this.w = level.width();
		}

		int cell(int x, int y) { return x + y * w; }

		boolean floorFree(int c) {
			int t = level.map[c];
			if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.GRASS) return false;
			if (used.contains(c) || Scenery.typeAt0(level, c) >= 0) return false;
			return level.heaps.get(c) == null && level.traps.get(c) == null && level.findMob(c) == null;
		}

		boolean nearDoor(int c) {
			for (int n : PathFinder.NEIGHBOURS9) {
				int t = level.map[c + n];
				if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.SECRET_DOOR
						|| t == Terrain.ENTRANCE || t == Terrain.EXIT || t == Terrain.WELL || t == Terrain.ALCHEMY) return true;
			}
			return false;
		}

		/** 950: n light sources along the walls or loose on the floor
		 *  964: each area has its own two: sewers torch + fire barrel, prison candeeiro + candles, caves glowing fungi +
		 *  crystals on the wall, city violet light geysers in the floor, halls lava rocks + fire crystals */
		void lights(int n) {
			if (n <= 0) return;
			ArrayList<Integer> wallSide = new ArrayList<>(), open = new ArrayList<>(), byDoor = new ArrayList<>();
			for (int y = r.top + 1; y < r.bottom; y++) {
				for (int x = r.left + 1; x < r.right; x++) {
					int c = cell(x, y);
					if (!floorFree(c)) continue;
					if (nearDoor(c)) { byDoor.add(c); continue; }
					if (nearWall(c)) wallSide.add(c); else open.add(c);
				}
			}
			Random.shuffle(wallSide);
			Random.shuffle(open);
			Random.shuffle(byDoor);
			int placed = 0;
			int d = Dungeon.depth;

			if (d >= 11 && d <= 15) {             // caves: everything on the wall face (lights both sides of the wall)
				ArrayList<Integer> xs = new ArrayList<>();
				for (int x = r.left + 1; x < r.right; x++) xs.add(x);
				Random.shuffle(xs);
				for (int x : xs) {
					if (placed >= n) break;
					int c = cell(x, r.top);
					if (tooClose(c)) continue;
					if (Random.Int(2) == 0) continue;   //974: crystals stand on the floor now (below), fungi stay on the wall
					if (wall(x, SceneryDefs.WALL_FUNGI_, Random.Int(3))) { placed++; used.add(c); }
				}
				//974: crystal clusters grow out of the floor, next to the walls (never on the wall face)
				for (int c : wallSide) {
					if (placed >= n) break;
					if (tooClose(c)) continue;
					if (solid(c, SceneryDefs.WALL_CRYSTAL_, Random.Int(3))) placed++;
				}
				return;
			}

			if (d >= 16 && d <= 20) {             // city: light geysers, walkable, in the middle of the room or by a door
				ArrayList<Integer> spots = new ArrayList<>(open);
				if (Random.Int(3) == 0) spots.addAll(0, byDoor);
				for (int c : spots) {
					if (placed >= n) break;
					if (tooClose(c)) continue;
					if (floor(c, SceneryDefs.GEYSER_)) placed++;
				}
				return;
			}

			//sewers: a torch on the back wall first
			if (d <= 5 && Random.Int(3) > 0) {
				ArrayList<Integer> xs = new ArrayList<>();
				for (int x = r.left + 1; x < r.right; x++) xs.add(x);
				Random.shuffle(xs);
				for (int x : xs) {
					int below = cell(x, r.top + 1);
					if (!floorFree(below) || nearDoor(below)) continue;
					if (wall(x, SceneryDefs.TORCH_, 0)) { placed++; used.add(cell(x, r.top)); break; }
				}
			}
			boolean prison = d >= 6 && d <= 10;
			for (int c : wallSide) {
				if (placed >= n) break;
				if (tooClose(c)) continue;
				boolean back = level.map[c - w] == Terrain.WALL || level.map[c - w] == Terrain.WALL_DECO;   // the candeeiro leans on the back wall
				int id = prison ? (back && Random.Int(3) > 0 ? SceneryDefs.CANDEEIRO_ : SceneryDefs.CANDLES_) : floorLight(d);
				if (solid(c, id, Random.Int(2))) placed++;
			}
			for (int c : open) {
				if (placed >= n) break;
				if (tooClose(c)) continue;
				int id = prison ? (Random.Int(2) == 0 ? SceneryDefs.CANDEEIRO_ : SceneryDefs.CANDLES_) : floorLight(d);
				if (solid(c, id, Random.Int(2))) placed++;
			}
		}

		/** 964: what stands on the floor and gives light (sewers and halls) */
		private int floorLight(int depth) {
			if (depth <= 5) return SceneryDefs.FIRE_BARREL_;
			return Random.Int(2) == 0 ? SceneryDefs.LAVA_ROCK_ : SceneryDefs.FIRE_CRYSTAL_;
		}

		/** 964: the floor's one campfire, in the open middle of a room */
		boolean campfire() {
			ArrayList<Integer> open = new ArrayList<>();
			for (int y = r.top + 2; y < r.bottom - 1; y++) {
				for (int x = r.left + 2; x < r.right - 1; x++) {
					int c = cell(x, y);
					if (floorFree(c) && !nearDoor(c) && !nearWall(c)) open.add(c);
				}
			}
			Random.shuffle(open);
			for (int c : open) if (!tooClose(c) && solid(c, SceneryDefs.CAMPFIRE_)) return true;   //966: away from other fires
			return false;
		}

		/** 966: any light source within 3 steps, anywhere on the floor (not only the ones this room placed) */
		private boolean tooClose(int c) {
			int w = level.width(), cx = c % w, cy = c / w;
			for (int y = Math.max(0, cy - 3); y <= Math.min(level.height() - 1, cy + 3); y++) {
				for (int x = Math.max(0, cx - 3); x <= Math.min(w - 1, cx + 3); x++) {
					int o = x + y * w;
					if (o != c && isLight(Scenery.typeAt0(level, o)) && level.distance(o, c) < 4) return true;
				}
			}
			return false;
		}

		static boolean isLight(int t) { return SceneryRooms.isLight(t); }

		boolean nearWall(int c) {
			for (int n : PathFinder.NEIGHBOURS4) {
				int t = level.map[c + n];
				if (t == Terrain.WALL || t == Terrain.WALL_DECO) return true;
			}
			return false;
		}

		/** blocking piece; refused if it would cut a path */
		boolean solid(int c, int id) { return solid(c, id, 0); }

		boolean solid(int c, int id, int variant) {
			if (!floorFree(c) || nearDoor(c)) return false;
			//966: never right above the front (south) wall - its edge covers the foot and the piece looks stuck on the wall
			int south = c + level.width();
			if (south < level.length() && com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.wallStitcheable(level.map[south])) return false;
			int before = reachable();
			int old = level.map[c];
			Level.set(c, Terrain.CUSTOM_DECO, level);
			if (reachable() < before - 1) {
				Level.set(c, old, level);
				return false;
			}
			Scenery.put(level, c, id, variant);
			used.add(c);
			return true;
		}

		/** walkable piece drawn under characters */
		boolean floor(int c, int id) {
			if (!floorFree(c)) return false;
			int t = level.map[c];
			if (t == Terrain.DOOR) return false;
			Scenery.put(level, c, id, 0);
			used.add(c);
			return true;
		}

		/** piece on the wall face above the room's top row */
		boolean wall(int x, int id, int variant) {
			if (x <= r.left || x >= r.right) return false;
			int c = cell(x, r.top);
			if (level.map[c] != Terrain.WALL && level.map[c] != Terrain.WALL_DECO) return false;
			if (Scenery.typeAt0(level, c) >= 0) return false;
			Scenery.put(level, c, id, variant);
			return true;
		}

		ArrayList<Integer> cells(boolean edge, boolean center) {
			ArrayList<Integer> l = new ArrayList<>();
			for (int y = r.top + 1; y < r.bottom; y++) {
				for (int x = r.left + 1; x < r.right; x++) {
					int c = cell(x, y);
					boolean e = nearWall(c);
					if ((e && edge) || (!e && center)) l.add(c);
				}
			}
			Random.shuffle(l);
			return l;
		}

		void some(int count, boolean edge, boolean center, boolean isSolid, int... ids) {
			for (int c : cells(edge, center)) {
				if (count <= 0) return;
				int id = ids[Random.Int(ids.length)];
				if (isSolid ? solid(c, id) : floor(c, id)) count--;
			}
		}

		/** solid tall piece against the top wall (its upper part covers the wall) */
		void tallTop(int count, int... ids) {
			ArrayList<Integer> xs = new ArrayList<>();
			for (int x = r.left + 1; x < r.right; x++) xs.add(x);
			Random.shuffle(xs);
			for (int x : xs) {
				if (count <= 0) return;
				if (solid(cell(x, r.top + 1), ids[Random.Int(ids.length)])) count--;
			}
		}

		void wallSome(int count, int... ids) {
			ArrayList<Integer> xs = new ArrayList<>();
			for (int x = r.left + 1; x < r.right; x++) xs.add(x);
			Random.shuffle(xs);
			for (int x : xs) {
				if (count <= 0) return;
				if (wall(x, ids[Random.Int(ids.length)], 0)) count--;
			}
		}

		/** a 2-wide shelf on the wall */
		void wallShelf() {
			for (int tries = 0; tries < 6; tries++) {
				int x = Random.IntRange(r.left + 1, r.right - 2);
				int ca = cell(x, r.top), cb = cell(x + 1, r.top);
				if (Scenery.typeAt0(level, ca) >= 0 || Scenery.typeAt0(level, cb) >= 0) continue;
				if (level.map[ca] != Terrain.WALL || level.map[cb] != Terrain.WALL) continue;
				wall(x, WALL_SHELF_L_, Random.Int(4));
				wall(x + 1, WALL_SHELF_R_, Random.Int(4));
				return;
			}
		}

		/** long mahogany table, 2 rows deep, with benches on both sides and things on top */
		boolean longTable() {
			int iw = r.width() - 2, ih = r.height() - 2;
			if (iw < 5 || ih < 4) return false;
			int len = Math.min(6, iw - 2);
			int x0 = r.left + 1 + (iw - len) / 2;
			int y0 = r.top + 1 + (ih - 2) / 2;      // table rows y0, y0+1; benches y0-1 and y0+2
			for (int i = 0; i < len; i++) {
				for (int y = y0; y <= y0 + 1; y++) {           // benches are optional (only where there is floor)
					if (!floorFree(cell(x0 + i, y))) return false;
				}
				if (nearDoor(cell(x0 + i, y0)) || nearDoor(cell(x0 + i, y0 + 1))) return false;
			}
			int before = reachable();
			for (int i = 0; i < len; i++) {
				Level.set(cell(x0 + i, y0), Terrain.CUSTOM_DECO, level);
				Level.set(cell(x0 + i, y0 + 1), Terrain.CUSTOM_DECO, level);
			}
			if (reachable() < before - 2 * len) {
				for (int i = 0; i < len; i++) {
					Level.set(cell(x0 + i, y0), Terrain.EMPTY, level);
					Level.set(cell(x0 + i, y0 + 1), Terrain.EMPTY, level);
				}
				return false;
			}
			for (int i = 0; i < len; i++) {
				int part = i == 0 ? 0 : i == len - 1 ? 2 : 1;
				int far = cell(x0 + i, y0), near = cell(x0 + i, y0 + 1);
				Scenery.put(level, far, TABLE_FAR_L_ + part, Random.Int(3) == 0 ? 0 : 1 + Random.Int(6));
				Scenery.put(level, near, TABLE_NEAR_L_ + part, Random.Int(3) == 0 ? 0 : 1 + Random.Int(6));
				used.add(far); used.add(near);
				floor(cell(x0 + i, y0 - 1), BENCH_L_ + part);
				floor(cell(x0 + i, y0 + 2), BENCH_L_ + part);
			}
			return true;
		}

		/** the torturer's table: two tiles, top and bottom */
		boolean torture() {
			for (int c : cells(false, true)) {
				int below = c + w;
				if (!floorFree(c) || !floorFree(below) || nearDoor(c) || nearDoor(below)) continue;
				if (solid(c, TORTURE_TOP_)) {
					if (solid(below, TORTURE_BOTTOM_)) return true;
					undo(c);
				}
			}
			return false;
		}

		void undo(int c) {
			Level.set(c, Terrain.EMPTY, level);
			Scenery b = (Scenery) level.blobs.get(Scenery.class);
			if (b != null) { b.cur[c] = 0; }
			used.remove(c);
		}

		void paint(int theme) {
			switch (theme) {
				case SceneryTexts.DEPOSITO:
					some(Random.IntRange(4, 7), true, false, true, BARREL_, BARREL_, CRATE_, CRATE_, CRATE_FOOD_, CRATE_STONE_,
							BARREL_OPEN_, BARREL_RUSTY_, URN_, URN_OLD_, POT_);   //965
					if (Random.Int(2) == 0) tallTop(1, CABINET_, CABINET_BROKEN_, CABINET_MOULD_);
					some(Random.IntRange(0, 1), true, false, true, BARREL_BROKEN_);
					some(Random.IntRange(0, 1), false, true, false, URN_BROKEN_);
					wallSome(Random.IntRange(1, 2), WALL_CRACK_, WALL_HOOKS_);
					some(Random.IntRange(0, 2), false, true, false, PAPERS_, FOOD_SCRAPS_);
					break;
				case SceneryTexts.COZINHA:
					if (!longTable()) some(1, false, true, true, TABLE_SET_);
					some(1, true, false, true, CAULDRON_);
					some(Random.IntRange(1, 2), true, false, true, BUCKET_, BARREL_, CRATE_FOOD_, BARREL_OPEN_);
					some(Random.IntRange(1, 3), true, false, true, JUG_, POT_, PLATES_, URN_);   //965
					if (Random.Int(3) == 0) tallTop(1, CABINET_, CABINET_BROKEN_);
					wallShelf();
					some(Random.IntRange(1, 2), false, true, false, FOOD_SCRAPS_);
					break;
				case SceneryTexts.SALA:   //966: living room
					if (Random.Int(2) == 0 || !longTable()) { some(1, false, true, true, TABLE_SET_, TABLE_); }
					some(Random.IntRange(2, 3), false, true, true, CHAIR_, CHAIR_, STOOL_);
					some(Random.IntRange(1, 2), true, false, true, BOOKCASE_, BOOKCASE_SEW_);
					some(1, true, false, true, CANDLES_);
					if (Random.Int(3) == 0) tallTop(1, CABINET_, CABINET_MOULD_);
					some(Random.IntRange(1, 2), false, true, false, OPEN_BOOK_, PAPERS_, BURNED_BOOKS_);
					if (Random.Int(2) == 0) wallShelf(); else wallSome(1, WALL_CRACK_);
					break;
				case SceneryTexts.LATRINA:
					some(Random.IntRange(2, 3), true, false, true, BUCKET_);
					wallSome(Random.IntRange(1, 2), WALL_TAP_);
					wallSome(1, WALL_CRACK_, WALL_HOLE_);
					some(Random.IntRange(1, 2), false, true, false, PAPERS_, FOOD_SCRAPS_);
					break;
				case SceneryTexts.TOCA:
					some(Random.IntRange(2, 3), true, true, true, RAT_NEST_);
					some(Random.IntRange(1, 2), true, false, true, BONES_);
					some(Random.IntRange(2, 3), false, true, false, FOOD_SCRAPS_, FOOD_SCRAPS_, PAPERS_);
					wallSome(1, Random.Int(3) == 0 ? WALL_EYES_ : WALL_HOLE_);
					break;
				case SceneryTexts.REFEITORIO:
					if (!longTable()) { some(2, false, true, true, TABLE_SET_); some(2, false, true, true, CHAIR_); }
					wallShelf();
					some(Random.IntRange(1, 2), true, false, true, CANDLES_, BUCKET_, BARREL_, JUG_, PLATES_);
					if (Random.Int(2) == 0) tallTop(1, CABINET_, CABINET_BROKEN_, CABINET_MOULD_);   //965
					some(1, false, true, false, FOOD_SCRAPS_);
					break;
				case SceneryTexts.ARSENAL:
					some(Random.IntRange(2, 3), true, false, true, WEAPONS_);
					some(Random.IntRange(1, 2), true, false, true, SHIELD_RACK_);
					some(Random.IntRange(1, 2), true, false, true, CRATE_, CRATE_STONE_);
					wallSome(1, WALL_HOOKS_);
					break;
				case SceneryTexts.CELA:
					some(1, true, false, true, STRAW_BED_);
					some(1, true, false, true, BUCKET_);
					some(Random.IntRange(2, 3), false, true, false, CHAINS_, SHACKLES_, BALL_CHAIN_);
					wallSome(1, WALL_HOOKS_);
					wallSome(1, WALL_CRACK_, Random.Int(4) == 0 ? WALL_EYES_ : WALL_HOLE_);
					wallSome(1, TALLY_);   //970
					break;
				case SceneryTexts.GUARDAS:
					wallSome(1, KEYS_WALL_);   //970
					some(1, false, true, true, TABLE_SET_);
					some(Random.IntRange(1, 2), false, true, true, CHAIR_, STOOL_);
					tallTop(1, BOOKCASE_);
					wallShelf();
					some(Random.IntRange(1, 2), false, true, false, PAPERS_, OPEN_BOOK_);
					some(1, true, false, true, CRATE_, JUG_);
					if (Random.Int(3) == 0) tallTop(1, CABINET_, CABINET_BROKEN_);   //965
					break;
				case SceneryTexts.GALERIA:
					wallSome(Random.IntRange(2, 3), BRACE_);
					wallSome(1, CARBIDE_);
					some(Random.IntRange(1, 2), true, false, true, RAIL_CART_, CART_TIPPED_);
					some(1, true, false, true, DYNAMITE_);
					some(Random.IntRange(1, 2), false, true, false, PICK_BROKEN_);
					some(Random.IntRange(0, 1), true, false, true, CRATE_STONE_, BARREL_);
					break;
				case SceneryTexts.MINA:
					wallSome(Random.IntRange(1, 3), BRACE_);
					wallSome(Random.IntRange(0, 1), CARBIDE_);
					some(Random.IntRange(1, 2), true, false, true, RAIL_CART_, DYNAMITE_, CART_TIPPED_);
					some(Random.IntRange(0, 1), false, true, false, PICK_BROKEN_, MINER_);
					break;
				case SceneryTexts.ACAMPAMENTO:
					some(1, false, true, false, MINER_);
					some(1, false, true, false, POOL_);
					some(Random.IntRange(2, 3), true, false, true, BARREL_, CRATE_, CRATE_FOOD_, BARREL_OPEN_);
					some(1, true, false, true, DYNAMITE_);
					wallSome(1, CARBIDE_);
					some(Random.IntRange(0, 1), false, true, false, PICK_BROKEN_);
					break;
				case SceneryTexts.NINHO:
					some(Random.IntRange(2, 3), true, true, true, COCOON_);
					wallSome(2, WALL_WEB_);
					some(Random.IntRange(1, 2), true, false, true, BONES_);
					some(Random.IntRange(0, 1), false, true, false, MINER_);
					break;
				case SceneryTexts.OFICINA:
					some(1, true, false, true, ANVIL_);
					some(Random.IntRange(1, 2), true, false, true, GEARS_, MECH_ARM_);
					some(Random.IntRange(1, 2), false, true, false, SPRINGS_);
					some(1, true, false, true, BRAZIER_);
					some(Random.IntRange(0, 1), true, false, true, WEAPONS_, CRATE_);
					break;
				case SceneryTexts.MAQUINAS:
					some(Random.IntRange(1, 2), true, false, true, BOILER_);
					some(2, true, false, true, GEARS_);
					some(2, false, true, false, SPRINGS_);
					some(Random.IntRange(0, 1), true, false, true, MECH_ARM_);
					some(1, true, false, true, BARREL_RUSTY_);
					break;
				case SceneryTexts.SALAO:
					tallTop(1, KING_STATUE_);
					some(Random.IntRange(1, 2), true, false, true, BRAZIER_);
					some(Random.IntRange(1, 2), true, false, true, ALE_KEG_);
					if (!longTable()) some(1, false, true, true, TABLE_SET_);
					some(Random.IntRange(1, 2), false, true, true, CHAIR_, STOOL_);
					break;
				case SceneryTexts.BATALHA:
					some(Random.IntRange(2, 4), false, true, false, HELM_BROKEN_, CHEST_BROKEN_, GREAVES_BROKEN_);
					some(Random.IntRange(1, 2), false, true, false, SCORCH_);
					some(Random.IntRange(1, 2), true, false, true, WEAPONS_, SHIELD_RACK_, BONES_);
					some(Random.IntRange(0, 1), true, false, true, RUINS_);
					break;
				case SceneryTexts.RUINAS:
					some(Random.IntRange(1, 2), true, true, true, COLUMN_);
					some(Random.IntRange(1, 2), true, false, true, RUINS_, RUBBLE_);
					some(1, false, true, false, SCORCH_);
					tallTop(Random.IntRange(0, 1), RUNE_PILLAR_);
					some(Random.IntRange(0, 1), false, true, false, CHEST_BROKEN_, HELM_BROKEN_);
					break;
				case SceneryTexts.SANTUARIO:
					some(1, false, true, true, BONE_ALTAR_);
					tallTop(Random.IntRange(1, 2), RUNE_PILLAR_);
					tallTop(1, CAGE_);
					some(1, false, true, false, SULFUR_);
					some(Random.IntRange(1, 2), true, false, true, BONES_, URN_OLD_);
					break;
				case SceneryTexts.TORTURA:
					torture();
					some(Random.IntRange(2, 3), false, true, false, CHAINS_, SHACKLES_, BALL_CHAIN_);
					wallSome(Random.IntRange(1, 2), WALL_HOOKS_);
					some(1, true, false, true, BUCKET_, BONES_);
					break;
				case SceneryTexts.CAPELA:
					tallTop(Random.IntRange(2, 3), CANDLES_);
					pews();
					some(1, false, true, false, OPEN_BOOK_);
					some(1, true, false, true, STOOL_);
					some(Random.IntRange(1, 2), true, false, true, URN_, URN_OLD_);   //965: offering urns
					break;
			}
		}

		/** rows of benches facing the top wall */
		void pews() {
			int iw = r.width() - 2;
			if (iw < 3) return;
			int len = Math.min(4, iw - 2);
			int x0 = r.left + 1 + (iw - len) / 2;
			for (int y = r.top + 3; y < r.bottom - 1; y += 2) {
				for (int i = 0; i < len; i++) {
					floor(cell(x0 + i, y), len == 1 ? BENCH_M_ : i == 0 ? BENCH_L_ : i == len - 1 ? BENCH_R_ : BENCH_M_);
				}
			}
		}

		/** ordinary room: a few loose barrels and crates as before */
		void scatter() {
			int[] pool;
			if (Dungeon.depth <= 10) pool = new int[]{BARREL_, BARREL_, CRATE_, CRATE_, CRATE_FOOD_, WEAPONS_, CRATE_STONE_,
					BARREL_OPEN_, BARREL_RUSTY_, BARREL_BROKEN_, URN_, URN_OLD_, URN_BROKEN_, POT_};   //965
			else if (Dungeon.depth <= 15) pool = new int[]{BARREL_, CRATE_, CRATE_STONE_, BARREL_RUSTY_, URN_OLD_,   //970: extraction
					CART_TIPPED_, PICK_BROKEN_, DYNAMITE_, MINER_, POOL_, COCOON_};
			else if (Dungeon.depth <= 20) pool = new int[]{BOOKCASE_, TABLE_, CHAIR_, BARREL_, CRATE_,   //970: technology
					GEARS_, SPRINGS_, BOILER_, ALE_KEG_, BRAZIER_};
			else pool = new int[]{RUBBLE_, BONES_, HELM_BROKEN_, CHEST_BROKEN_, GREAVES_BROKEN_, COLUMN_, RUINS_, SCORCH_, SCORCH_};   //970: ruin and war
			int want = Dungeon.depth <= 10 ? Random.IntRange(0, 2) : Random.IntRange(1, 2 + Dungeon.depth / 10);   //970: more deeper down
			for (int c : cells(true, false)) {
				if (want <= 0) break;
				int id = pool[Random.Int(pool.length)];
				if (id == BOOKCASE_ && c - w >= 0 && Scenery.typeAt0(level, c - w) >= 0) continue;
				if (SceneryDefs.get(id).kind == FLOOR ? floor(c, id) : solid(c, id)) want--;
			}
		}

		int reachable() {
			int start = level.entrance();
			if (start < 0) return 0;
			PathFinder.setMapSize(level.width(), level.height());
			boolean[] pass = new boolean[level.length()];
			for (int i = 0; i < pass.length; i++) {
				pass[i] = level.map[i] != Terrain.CUSTOM_DECO && (Terrain.flags[level.map[i]] & (Terrain.PASSABLE | Terrain.AVOID)) != 0
						|| level.map[i] == Terrain.DOOR || level.map[i] == Terrain.LOCKED_DOOR || level.map[i] == Terrain.SECRET_DOOR;
			}
			PathFinder.buildDistanceMap(start, pass);
			int n = 0;
			for (int i = 0; i < pass.length; i++) if (PathFinder.distance[i] < Integer.MAX_VALUE) n++;
			return n;
		}
	}
}
