package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;

import java.util.ArrayList;

/** 958 (Pavor): corridors 3 tiles wide (minimum 3x3 inside). The tunnel is laid like a normal one and then widened. */
public class WideTunnelRoom extends TunnelRoom {

	@Override public int minWidth()  { return 5; }
	@Override public int minHeight() { return 5; }
	@Override public int maxWidth()  { return 12; }
	@Override public int maxHeight() { return 12; }

	@Override
	public void paint(Level level) {
		super.paint(level);
		int floor = level.tunnelTile();
		ArrayList<Integer> grow = new ArrayList<>();
		for (int y = top + 1; y <= bottom - 1; y++) {
			for (int x = left + 1; x <= right - 1; x++) {
				int c = x + y * level.width();
				if (level.map[c] == floor) continue;
				int w = level.width();
				if (level.map[c - 1] == floor || level.map[c + 1] == floor || level.map[c - w] == floor || level.map[c + w] == floor) {
					grow.add(c);
				}
			}
		}
		for (int c : grow) Painter.set(level, c, floor);

		//960: no thin wall slivers left inside (they made the wall tops look broken): a wall piece inside the room
		//     with floor on both sides, or on 3 sides, becomes floor. Repeat until nothing changes.
		int w = level.width();
		boolean changed = true;
		while (changed) {
			changed = false;
			for (int y = top + 1; y <= bottom - 1; y++) {
				for (int x = left + 1; x <= right - 1; x++) {
					int c = x + y * w;
					if (level.map[c] == floor) continue;
					boolean l = level.map[c - 1] == floor, r = level.map[c + 1] == floor;
					boolean u = level.map[c - w] == floor, d = level.map[c + w] == floor;
					int n = (l ? 1 : 0) + (r ? 1 : 0) + (u ? 1 : 0) + (d ? 1 : 0);
					if ((l && r) || (u && d) || n >= 3) {
						Painter.set(level, c, floor);
						changed = true;
					}
				}
			}
		}
	}
}
