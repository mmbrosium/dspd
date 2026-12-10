package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/** 958 (Pavor): safe room on the floor before each boss (4, 9, 14, 19, 24) and on floor 0.
 *  Nothing can come in or attack inside. Bed: sleep (clears Cansado and Machucado). Chest: the shared stash.
 *  The first visit shows a short tutorial that depends on the floor. */
public class SafeRoom extends StandardRoom {

	// W wall, . floor, V carpet, E desk, L lamp, T shelf, C chair, M bed, S stash
	private static final String[] LAYOUT = {
			"WWWWWWW",
			"WELWTTW",
			"W.C...W",
			"W.VVV.W",
			"W.VVVMW",
			"WSVVVMW",
			"WWWWWWW",
	};

	private boolean flip = Random.Int(2) == 0;

	public SafeRoom noFlip() { flip = false; return this; }

	@Override public float[] sizeCatProbs() { return new float[]{1, 0, 0}; }
	@Override public int minWidth() { return 7; }
	@Override public int maxWidth() { return 7; }
	@Override public int minHeight() { return 7; }
	@Override public int maxHeight() { return 7; }
	@Override public int maxConnections(int direction) { return direction == ALL ? 1 : 1; }

	private char at(int x, int y) {
		return LAYOUT[y].charAt(flip ? 6 - x : x);
	}

	private static boolean walk(char c) { return c == '.' || c == 'V'; }

	@Override
	public boolean canConnect(Point p) {
		if (!super.canConnect(p)) return false;
		int x = p.x - left, y = p.y - top;
		int ix = x == 0 ? 1 : x == 6 ? 5 : x, iy = y == 0 ? 1 : y == 6 ? 5 : y;
		return ix >= 1 && ix <= 5 && iy >= 1 && iy <= 5 && walk(at(ix, iy));
	}

	@Override public boolean canPlaceCharacter(Point p, Level l) { return false; }
	@Override public boolean canPlaceItem(Point p, Level l) { return false; }
	@Override public boolean canPlaceTrap(Point p) { return false; }
	@Override public boolean canPlaceGrass(Point p) { return false; }
	@Override public boolean canPlaceWater(Point p) { return false; }

	@Override
	public void paint(Level level) {
		for (int y = 0; y < 7; y++) {
			for (int x = 0; x < 7; x++) {
				char c = at(x, y);
				Painter.set(level, left + x, top + y, c == 'W' ? Terrain.WALL : c == 'V' ? Terrain.EMPTY_SP : Terrain.EMPTY);
			}
		}
		for (Door door : connected.values()) door.set(Door.Type.REGULAR);
		paintFurniture(level, left, top);
	}

	/** paints the whole 7x7 room at x0,y0 (floor 0 map) */
	public void paintRoom(Level level, int x0, int y0) {
		for (int y = 0; y < 7; y++) {
			for (int x = 0; x < 7; x++) {
				char c = at(x, y);
				level.map[x0 + x + (y0 + y) * level.width()] = c == 'W' ? Terrain.WALL : c == 'V' ? Terrain.EMPTY_SP : Terrain.EMPTY;
			}
		}
		level.map[x0 + (y0 + 4) * level.width()] = Terrain.DOOR;
		paintFurniture(level, x0, y0);
	}

	/** 969: a green shelter sign on the wall beside a door, so the room can be found */
	static void sign(Level level, int door) {
		int w = level.width();
		for (int c : new int[]{door + 1, door - 1, door - w}) {
			if (c < 0 || c >= level.length()) continue;
			if (level.map[c] != Terrain.WALL && level.map[c] != Terrain.WALL_DECO) continue;
			if (Scenery.typeAt0(level, c) >= 0) continue;
			Scenery.put(level, c, SceneryDefs.SAFE_SIGN_, 0);
			return;
		}
	}

	/** 969: signs go up once the floor is finished (the caves painter turns walls into floor after the rooms) */
	public static void signs(com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel level) {
		for (com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room r : level.rooms()) {
			if (!(r instanceof SafeRoom)) continue;
			for (Door d : r.connected.values()) if (d != null) sign(level, level.pointToCell(d));
		}
	}

	/** furniture + safe zone; also used by the floor 0 map */
	public void paintFurniture(Level level, int x0, int y0) {
		int w = level.width();
		for (int y = 1; y < 6; y++) {
			for (int x = 1; x < 6; x++) {
				int c = x0 + x + (y0 + y) * w;
				int id = -1;
				switch (at(x, y)) {
					case 'E': id = SceneryDefs.DESK_; break;
					case 'L': id = SceneryDefs.LAMP_; break;
					case 'T': id = SceneryDefs.SAFE_SHELF_; break;
					case 'C': id = SceneryDefs.CHAIR_; break;
					case 'S': id = SceneryDefs.STASH_; break;
					case 'M': id = y == 5 ? SceneryDefs.SAFE_BED_ : -2; break;
				}
				if (id == -2) {
					//top half of the bed: blocking, drawn by the bed below it
					Level.set(c, Terrain.CUSTOM_DECO, level);
				} else if (id >= 0) {
					Level.set(c, Terrain.CUSTOM_DECO, level);
					Scenery.put(level, c, id, 0);
				}
			}
		}
		Zone z = (Zone) level.blobs.get(Zone.class);
		for (int y = 0; y < 7; y++) {
			for (int x = 0; x < 7; x++) {
				int c = x0 + x + (y0 + y) * w;
				if (at(x, y) != 'W' || level.map[c] == Terrain.DOOR) {
					if (z == null) z = Blob.seed(c, 1, Zone.class, level);
					else { z.cur[c] = 0; z.seed(level, c, 1); }
				}
			}
		}
		//doors of this room are also safe
		for (Door d : connected.values()) {
			int c = level.pointToCell(d);
			if (z != null) { z.cur[c] = 0; z.seed(level, c, 1); }
		}
	}

	// ------------------------------------------------------------ the safe zone
	public static class Zone extends Blob {
		public boolean announced = false;

		@Override
		protected void evolve() {
			for (int i = area.top - 1; i <= area.bottom; i++) {
				for (int j = area.left - 1; j <= area.right; j++) {
					int cell = j + i * Dungeon.level.width();
					if (Dungeon.level.insideMap(cell)) { off[cell] = cur[cell]; volume += off[cell]; }
				}
			}
		}

		@Override public void use(BlobEmitter emitter) { super.use(emitter); }
		@Override public String tileDesc() { return "Quarto seguro: nada te ataca aqui dentro."; }

		@Override
		public void storeInBundle(Bundle bundle) { super.storeInBundle(bundle); bundle.put("seshpd_announced", announced); }

		@Override
		public void restoreFromBundle(Bundle bundle) { super.restoreFromBundle(bundle); announced = bundle.getBoolean("seshpd_announced"); }
	}

	public static boolean safe(int cell) {
		if (Dungeon.level == null) return false;
		Blob b = Dungeon.level.blobs.get(Zone.class);
		return b != null && cell >= 0 && cell < b.cur.length && b.cur[cell] > 0;
	}

	public static boolean safe(Char ch) { return ch != null && safe(ch.pos); }

	/** 964: with the Amulet of Yendor in hand the safe rooms no longer protect (the climb back up is a challenge) */
	public static boolean protects() { return !Campfire.amulet(); }

	/** 964: ...but they still hide where our hero is: with the Amulet inside a safe room, nothing is called to them */
	public static boolean hidden() { return Dungeon.hero != null && Campfire.amulet() && safe(Dungeon.hero.pos); }

	/** monsters (not allies) never step into a safe room */
	public static void blockMobs(Char ch, boolean[] passable) {
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY || Dungeon.level == null) return;
		if (!protects()) return;   //964
		Blob b = Dungeon.level.blobs.get(Zone.class);
		if (b == null || b.volume <= 0) return;
		for (int i = 0; i < passable.length && i < b.cur.length; i++) if (b.cur[i] > 0) passable[i] = false;
	}

	// ------------------------------------------------------------ tutorial on the first visit
	public static void check(Hero hero) {
		if (Dungeon.level == null) return;
		Zone z = (Zone) Dungeon.level.blobs.get(Zone.class);
		if (z == null || z.announced || !safe(hero.pos)) return;
		z.announced = true;
		final String t = tutorial();
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() { //windows are built on the render thread
			@Override public void call() { GameScene.show(new WndMessage(t)); }
		});
	}

	public static String tutorial() {
		int d = IntroLevel.on() ? 0 : Dungeon.depth; //958: floor 0 is depth 1 on its own branch
		String head = "_Quarto seguro._ Nada entra aqui e nada te ataca aqui dentro.\n\n";
		if (d <= 0) return head + "_Água e fome._ O odre enche nas fontes e poças, mas essa água pode estar suja: "
				+ "purifique perto de um caldeirão. A comida que você pega começa a estragar; coma antes que apodreça.";
		if (d < 9) return head + "_Preciso dormir._ Lutar e andar cansa. Durma na _cama_ para tirar o _Cansado_ e o _Machucado_. "
				+ "Dormir leva tempo: a fome e a sede continuam.";
		if (d < 14) return head + "_Armazém!_ O _baú_ é o mesmo em todos os quartos seguros: guarde aqui o que não precisa "
				+ "carregar e pegue de volta no próximo quarto.";
		String[] tips = {
				"Os chefes ficam logo abaixo. Durma, guarde o que pesa e desça inteiro.",
				"Ervas misturadas curam mais do que separadas.",
				"Um bolso costurado é para sempre. Você acha até dois por andar.",
				"Quem tem medo de algo luta pior contra aquilo. Mate cinco e o medo passa.",
				"Tábuas podres escondem pregos. Álcool e bandagem antes que vire parasita."};
		return head + tips[Math.abs(d * 7) % tips.length];
	}

	// ------------------------------------------------------------ using the furniture
	/** time spent if the tap on this cell was the bed or the stash, -1 otherwise */
	public static float use(Hero hero, int cell) {
		int t = Scenery.typeAt(cell);
		if (t == SceneryDefs.SAFE_BED_) return sleep(hero);
		if (t == SceneryDefs.STASH_) { Stash.open(hero); return 0; }
		return -1;
	}

	public static float sleep(Hero hero) {
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(hero, Sleep.BedRest.class, 31f); //962: hunger and thirst at 10% in bed
		Moodles.Tiredness tired = hero.buff(Moodles.Tiredness.class);
		if (tired != null) tired.sleep();
		Wounds.Hurt hurt = hero.buff(Wounds.Hurt.class);
		if (hurt != null) hurt.detach();
		hero.HP = Math.min(hero.HT, hero.HP + hero.HT / 4);
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p("Você dorme um sono pesado e sem sonhos. Acorda descansado.");
		return 30f;
	}
}
