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
	}
}
