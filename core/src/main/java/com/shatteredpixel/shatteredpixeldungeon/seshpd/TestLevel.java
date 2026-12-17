package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

/** 973: north = enemy rooms; south = training rat, grass (glints), water with items, the region's objects, boss arena;
 *  end of the corridor = showcase of the mod's items (look only). Searching shows the effect and finds nothing.
 *  968 (editor): the test map. A long corridor with 3x3 rooms above it, each shut by a door (so the enemy inside does not
 *  keep spotting you) with a wall torch and one pinned enemy, and a 7x7 boss arena with a door at the far end.
 *  972: a placeholder sign by the stairs picks the floor (region): it swaps the enemies in the rooms and the boss.
 *  Enemies here take no damage (always 0) and never die; nothing goes to badges or the bestiary.
 *  Nothing is spent here (hunger, thirst, oil, food), our hero takes no damage and every weapon needs 0 strength.
 *  It lives on branch TEST at the depth it was opened from; the stairs take you back to that floor. */
public class TestLevel extends Level {

	/** 968: flip to false to switch the test map off (the button disappears; nothing else changes) */
	public static final boolean ENABLED = true;

	public static final int BRANCH = 8;

	/** 972: the regions the sign offers, with their enemies (same lists as the editor's enemy button) and boss */
	static final String[] FLOORS = {"1-5 Esgoto", "6-10 Prisão", "11-15 Cavernas", "16-20 Cidade anã", "21-25 Salões"};
	static final Class<?>[] BOSSES = {Goo.class, Tengu.class, DM300.class, DwarfKing.class, YogDzewa.class};
	static int maxRooms() { int m = 0; for (int r = 0; r < 5; r++) m = Math.max(m, mobsOf(r).length); return m; }
	/** 975: the halls also get Yog's six fists (boss 5's hands), each in its own room */
	static final Class<?>[] FISTS = {com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.BurningFist.class,
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.SoiledFist.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.RottingFist.class,
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.RustedFist.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.BrightFist.class,
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist.DarkFist.class};
	static Class<?>[] mobsOf(int region) {
		Class<?>[] base = WndEditor.WndSpawn.MOBS[region];
		if (region != 4) return base;
		Class<?>[] all = java.util.Arrays.copyOf(base, base.length + FISTS.length);
		System.arraycopy(FISTS, 0, all, base.length, FISTS.length);
		return all;
	}
	static final int ROOMS = maxRooms();
	/** 973: north rooms + corridor; the south side needs 51 columns (dummy, grass, water, objects, arena) */
	static final int RW = Math.max(51, 3 + ROOMS * 4);
	/** 973: everything the mod adds, shown (not taken) in a room at the end of the corridor */
	static java.util.List<Class<?>> showcase() {
		java.util.ArrayList<Class<?>> l = new java.util.ArrayList<>();
		java.util.List<Class<?>> armors = new java.util.ArrayList<>();
		for (Class<?>[] t : com.shatteredpixel.shatteredpixeldungeon.items.armor.SeshpdArmors.TIERS) armors.addAll(java.util.Arrays.asList(t));
		for (Class<?> c : WndSpawnCategory.modItems())
			if (armors.contains(c) || c.getName().toLowerCase(java.util.Locale.ROOT).contains("seshpd")) l.add(c);
		return l;
	}
	static final int SHOW_H = 15;                                      // showcase rows (y 1..15)
	static final int SC = Math.max(3, (showcase().size() + SHOW_H - 1) / SHOW_H);
	static final int GY = 17, GW = 31, GH = 13;                         // 974: gallery under the dummy room (all scenery, animated first)
	static final int W = RW + SC + 1, H = GY + GH + 1;
	static final int SOUTH = 9;                                        // first row of the south rooms (7 rows, wall row 8 above)
	static final int DX = 1, GX = 9, WX = 21, OX = 31, AX = 43;        // dummy, grass, water, objects, arena (left columns)
	static final int AY = SOUTH;                                       // arena: 7x7 inside, from (AX, AY)
	static final int SIGN = 1 + 4 * W;            // the floor picker, on the wall above the start of the corridor
	static final int SIGN2 = (RW - 2) + 4 * W;    // and a second one at the far end
	/** 973: interactable pieces per region (the scenery room swaps with the floor picked) */
	static final int[][] PROPS = {
			{SceneryDefs.BARREL_, SceneryDefs.CRATE_, SceneryDefs.CRATE_FOOD_, SceneryDefs.WEAPONS_, SceneryDefs.CRATE_STONE_,
					SceneryDefs.BARREL_OPEN_, SceneryDefs.BARREL_RUSTY_, SceneryDefs.BARREL_BROKEN_, SceneryDefs.URN_, SceneryDefs.URN_OLD_,
					SceneryDefs.URN_BROKEN_, SceneryDefs.POT_, SceneryDefs.JUG_, SceneryDefs.BONES_, SceneryDefs.CABINET_MOULD_},
			{SceneryDefs.BARREL_, SceneryDefs.CRATE_, SceneryDefs.WEAPONS_, SceneryDefs.SHIELD_RACK_, SceneryDefs.BOOKCASE_,
					SceneryDefs.BARREL_OPEN_, SceneryDefs.URN_, SceneryDefs.POT_, SceneryDefs.JUG_, SceneryDefs.PLATES_,
					SceneryDefs.CABINET_, SceneryDefs.CABINET_BROKEN_, SceneryDefs.BUCKET_, SceneryDefs.BONES_, SceneryDefs.RUBBLE_},
			{SceneryDefs.CART_TIPPED_, SceneryDefs.POOL_, SceneryDefs.MINER_, SceneryDefs.COCOON_, SceneryDefs.PICK_BROKEN_,
					SceneryDefs.DYNAMITE_, SceneryDefs.BRACE_, SceneryDefs.CARBIDE_, SceneryDefs.RAIL_CART_, SceneryDefs.BARREL_RUSTY_,
					SceneryDefs.URN_OLD_, SceneryDefs.CRATE_STONE_, SceneryDefs.KEYS_WALL_, SceneryDefs.TALLY_},
			{SceneryDefs.ANVIL_, SceneryDefs.ALE_KEG_, SceneryDefs.BRAZIER_, SceneryDefs.KING_STATUE_, SceneryDefs.GEARS_,
					SceneryDefs.SPRINGS_, SceneryDefs.BOILER_, SceneryDefs.MECH_ARM_, SceneryDefs.BOOKCASE_, SceneryDefs.TABLE_,
					SceneryDefs.BARREL_, SceneryDefs.CRATE_},
			{SceneryDefs.BONE_ALTAR_, SceneryDefs.RUNE_PILLAR_, SceneryDefs.CAGE_, SceneryDefs.SULFUR_, SceneryDefs.HELM_BROKEN_,
					SceneryDefs.CHEST_BROKEN_, SceneryDefs.GREAVES_BROKEN_, SceneryDefs.COLUMN_, SceneryDefs.RUINS_, SceneryDefs.SCORCH_,
					SceneryDefs.RUBBLE_, SceneryDefs.BONES_}};

	public static int regionOf(int depth) { return Math.max(0, Math.min(4, (Math.max(1, depth) - 1) / 5)); }
	/** the region the next map is built for (-1: the floor the map was opened from) */
	static int nextRegion = -1;
	public int region = 0;

	public int back = 1;   // the floor the stairs lead to
	/** our hero as they were when they came in; put back when they leave */
	public Bundle snap;

	/** set while the map is being made, so the journal and badges are not touched */
	static boolean building = false;
	static Bundle pending;

	public static boolean on() {
		return Dungeon.branch == BRANCH && Dungeon.level instanceof TestLevel;
	}

	/** journal and badges stay as they were */
	public static boolean quiet() { return building || on() || current != null; }

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	//973: the tiles follow the floor picked
	@Override public String tilesTex() {
		return new String[]{Assets.Environment.TILES_SEWERS, Assets.Environment.TILES_PRISON, Assets.Environment.TILES_CAVES,
				Assets.Environment.TILES_CITY, Assets.Environment.TILES_HALLS}[Math.max(0, Math.min(4, region))];
	}
	@Override public String waterTex() {
		return new String[]{Assets.Environment.WATER_SEWERS, Assets.Environment.WATER_PRISON, Assets.Environment.WATER_CAVES,
				Assets.Environment.WATER_CITY, Assets.Environment.WATER_HALLS}[Math.max(0, Math.min(4, region))];
	}
	/** 973: the depth the picked floor stands for (scenery looks, moss in the sewers) */
	public static int fakeDepth() { return on() ? ((TestLevel) Dungeon.level).region * 5 + 3 : Dungeon.depth; }
	/** 973: only the corridor's weapons, wands, potions and scrolls can be taken; the rest is to look at */
	public static boolean locked(int cell) {
		if (!on()) return false;
		int w = Dungeon.level.width(), x = cell % w, y = cell / w;
		return y >= SOUTH || x >= RW;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("seshpd_back", back);
		bundle.put("seshpd_region", region);
		if (snap != null) bundle.put("seshpd_snap", snap);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		back = Math.max(1, bundle.getInt("seshpd_back"));
		region = bundle.contains("seshpd_region") ? bundle.getInt("seshpd_region") : regionOf(back);
		snap = bundle.contains("seshpd_snap") ? bundle.getBundle("seshpd_snap") : null;
		locked = false;   // older 968 test saves
	}

	// ------------------------------------------------------------ going in and out

	/** the editor button: a fresh map every time, and a picture of our hero before anything changes */
	public static void enter() {
		nextRegion = -1;
		Bundle b = new Bundle();
		b.put("hero", Dungeon.hero);
		b.put("gold", Dungeon.gold);
		b.put("energy", Dungeon.energy);
		Dungeon.quickslot.storePlaceholders(b);
		com.shatteredpixel.shatteredpixeldungeon.Statistics.storeInBundle(b);
		com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll.save(b);
		com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion.save(b);
		com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring.save(b);
		pending = b;
		int depth = Math.max(1, Dungeon.depth);
		Dungeon.generatedLevels.remove(Integer.valueOf(depth + 1000 * BRANCH));
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.RETURN;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnDepth = depth;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnBranch = BRANCH;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnPos = -1;
		com.watabou.noosa.Game.switchScene(com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class);
	}

	/** the test map our hero is on (Dungeon.level is often already null when the next level comes in) */
	static TestLevel current;

	/** Dungeon.switchLevel, before the new level is set: keep the picture going in, put it back going out */
	public static void onSwitch(Level from, Level to) {
		boolean loading = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode == com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.CONTINUE;
		if (from instanceof TestLevel) current = (TestLevel) from;
		if (to instanceof TestLevel) {
			TestLevel t = (TestLevel) to;
			if (!loading && t.snap == null) {
				//974: Dungeon.newLevel() clears Dungeon.level, so when the sign rebuilds the map 'from' is null:
				//the picture must come from the map we were on, or leaving would keep everything taken here
				if (from instanceof TestLevel && ((TestLevel) from).snap != null) t.snap = ((TestLevel) from).snap;
				else if (current != null && current != t && current.snap != null) t.snap = current.snap;
				else if (pending != null) t.snap = pending;
			}
			pending = null;
			current = t;
			cleanse();
			return;
		}
		TestLevel was = current;
		current = null;
		if (loading || was == null || was.snap == null) return;
		{
			Bundle b = was.snap;
			was.snap = null;
			try {
				Dungeon.quickslot.reset();
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll.restore(b);
				com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion.restore(b);
				com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring.restore(b);
				Dungeon.quickslot.restorePlaceholders(b);
				Hero h = (Hero) b.get("hero");
				if (h != null) Dungeon.hero = h;
				Dungeon.gold = b.getInt("gold");
				Dungeon.energy = b.getInt("energy");
				com.shatteredpixel.shatteredpixeldungeon.Statistics.restoreFromBundle(b);
			} catch (Throwable t) {
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n("Não deu para desfazer o mapa de testes: " + t);
			}
		}
	}

	/** 972: build the map again for another region; our hero stays as they are, the picture taken at the door is kept */
	static int reloadPos = -1;
	public static void reload(int region) {
		nextRegion = region;
		int depth = Dungeon.depth;
		Dungeon.generatedLevels.remove(Integer.valueOf(depth + 1000 * BRANCH));
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.RETURN;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnDepth = depth;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnBranch = BRANCH;
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnPos = reloadPos;   // next to the sign used
		com.watabou.noosa.Game.switchScene(com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class);
	}

	/** (uses the saved map's own width, so older test maps still work) */
	public static boolean isSign(int cell) {
		if (!on()) return false;
		int w = Dungeon.level.width();
		return cell == 1 + 4 * w || cell == (RW - 2) + 4 * w;
	}

	/** 972: the sign: pick the floor */
	public static void menu(int cell) {
		int w = Dungeon.level.width();
		reloadPos = cell == (RW - 2) + 4 * w ? (RW - 2) + 5 * W : -1;
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {   //windows are built on the render thread
			@Override public void call() { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new WndFloor()); }
		});
	}

	public static class WndFloor extends com.shatteredpixel.shatteredpixeldungeon.ui.Window {
		public WndFloor() {
			super();
			int width = com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.landscape() ? 160 : 130;
			int cur = Dungeon.level instanceof TestLevel ? ((TestLevel) Dungeon.level).region : 0;
			com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle title = new com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle(
					com.shatteredpixel.shatteredpixeldungeon.ui.Icons.STAIRS.get(), "Escolher andar");
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 3;
			com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock t = com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.renderTextBlock(
					"Troca os inimigos das salas, o chefe da arena, os objetos da sala de objetos e o visual do chão. O mapa é refeito; você continua como está.", 6);
			t.maxWidth(width);
			t.setPos(0, pos);
			add(t);
			pos = t.bottom() + 3;
			for (int i = 0; i < FLOORS.length; i++) {
				final int r = i;
				Mob boss = (Mob) Reflection.newInstance(BOSSES[i]);
				String bn = boss == null ? "" : " · " + com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(boss.name());
				if (i == 4) bn += " + 6 mãos";   //975
				com.shatteredpixel.shatteredpixeldungeon.ui.RedButton b = new com.shatteredpixel.shatteredpixeldungeon.ui.RedButton(FLOORS[i] + bn, 7) {
					@Override protected void onClick() {
						hide();
						if (Dungeon.level instanceof TestLevel && ((TestLevel) Dungeon.level).region == r) return;
						reload(r);
					}
				};
				if (i == cur) b.textColor(com.shatteredpixel.shatteredpixeldungeon.ui.Window.TITLE_COLOR);
				add(b);
				b.setRect(0, pos, width, 18);
				pos = b.bottom() + 1;
			}
			resize(width, (int) pos);
		}
	}

	// ------------------------------------------------------------ the map

	static int room(int i) { return 2 + i * 4; }
	Class<?>[] roomMobs() { return mobsOf(region); }

	@Override
	public void create() {
		building = true;
		try { super.create(); } finally { building = false; }
		for (int i = 0; i < length(); i++) mapped[i] = true;   //973: the whole map shows from the start
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		back = Math.max(1, Dungeon.depth);
		region = nextRegion >= 0 ? nextRegion : regionOf(back);
		nextRegion = -1;
		int n = roomMobs().length;
		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;
		// corridor
		for (int y = 5; y <= 7; y++) for (int x = 1; x <= RW - 2; x++) map[x + y * W] = Terrain.EMPTY;
		// north: one closed room per enemy, 3x3, door at the bottom, torch on the top wall
		for (int i = 0; i < n; i++) {
			for (int y = 1; y <= 3; y++) for (int x = room(i); x < room(i) + 3; x++) map[x + y * W] = Terrain.EMPTY_SP;
			map[room(i) + 1 + 4 * W] = Terrain.DOOR;
		}
		// east, end of the corridor: the showcase of the mod's items
		for (int y = 1; y <= SHOW_H; y++) for (int x = RW; x < RW + SC; x++) map[x + y * W] = Terrain.EMPTY_SP;
		map[(RW - 1) + 6 * W] = Terrain.DOOR;
		// south, left to right, each behind a door: training dummy, grass, water, objects, boss arena
		southRoom(DX, 7, Terrain.EMPTY_SP);
		southRoom(GX, 11, Terrain.HIGH_GRASS);
		for (int y = SOUTH; y < SOUTH + 7; y++) {
			for (int x = GX + 4; x <= GX + 6; x++) map[x + y * W] = Terrain.FURROWED_GRASS;
			for (int x = GX + 7; x <= GX + 10; x++) map[x + y * W] = Terrain.GRASS;
		}
		southRoom(WX, 9, Terrain.WATER);
		southRoom(OX, 11, Terrain.EMPTY);
		southRoom(AX, 7, Terrain.EMPTY_SP);
		int entrance = 1 + 6 * W;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE, back, 0, LevelTransition.Type.REGULAR_ENTRANCE));
		for (int i = 0; i < n; i++) Scenery.put(this, room(i) + 1, SceneryDefs.TORCH_, 0);
		Scenery.put(this, AX + 1 + 8 * W, SceneryDefs.TORCH_, 0);
		Scenery.put(this, AX + 5 + 8 * W, SceneryDefs.TORCH_, 0);
		Scenery.put(this, RW + 1, SceneryDefs.TORCH_, 0);
		Scenery.put(this, SIGN, SceneryDefs.SAFE_SIGN_, 0);
		Scenery.put(this, SIGN2, SceneryDefs.SAFE_SIGN_, 0);
		// half the grass glints, in a checkerboard (so there is always a way through)
		Forage f = null;
		for (int y = SOUTH; y < SOUTH + 7; y++) for (int x = GX; x <= GX + 10; x++) {
			if ((x + y) % 2 == 0) continue;
			int c = x + y * W;
			if (f == null) f = com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(c, 1, Forage.class, this);
			else f.seed(this, c, 1);
		}
		// the region's objects: on the floor in rows (every other cell), wall pieces on the wall above
		int[] props = PROPS[Math.max(0, Math.min(4, region))];
		int fx = OX + 1, fy = SOUTH + 1, wx = OX + 1;
		for (int id : props) {
			SceneryDefs.Def d = SceneryDefs.get(id);
			if (d == null) continue;
			if (d.kind == SceneryDefs.WALL) {
				if (wx == OX + 5) wx++;   // the door
				if (wx > OX + 9) continue;
				Scenery.put(this, wx + 8 * W, id, 0);
				wx += 2;
				continue;
			}
			if (fy > SOUTH + 5) continue;
			int c = fx + fy * W;
			if (d.kind == SceneryDefs.SOLID) map[c] = Terrain.CUSTOM_DECO;
			Scenery.put(this, c, id, 0);
			fx += 2;
			if (fx > OX + 9) { fx = OX + 1; fy += 2; }
		}
		gallery();
		return true;
	}

	/** 974: every piece of scenery, to see the animations and the art: lights and animated pieces first,
	 *  floor pieces every other cell, wall pieces on the gallery's top wall; a nail plank to see the trap */
	void gallery() {
		for (int y = GY; y < GY + GH; y++) for (int x = 1; x <= GW; x++) map[x + y * W] = Terrain.EMPTY_SP;
		int door = (DX + 3) + (GY - 1) * W;
		map[door] = Terrain.DOOR;
		java.util.ArrayList<int[]> floor = new java.util.ArrayList<>(), wall = new java.util.ArrayList<>();
		int[] first = {SceneryDefs.CAMPFIRE_, SceneryDefs.FIRE_BARREL_, SceneryDefs.LAMP_POST_, SceneryDefs.CANDEEIRO_,
				SceneryDefs.GEYSER_, SceneryDefs.LAVA_ROCK_, SceneryDefs.FIRE_CRYSTAL_, SceneryDefs.BRAZIER_, SceneryDefs.LAMP_,
				SceneryDefs.CANDLES_, SceneryDefs.WALL_CRYSTAL_, SceneryDefs.WALL_CRYSTAL_, SceneryDefs.WALL_CRYSTAL_,
				SceneryDefs.TORCH_, SceneryDefs.WALL_FUNGI_, SceneryDefs.WALL_FUNGI_, SceneryDefs.WALL_FUNGI_, SceneryDefs.SAFE_SIGN_};
		java.util.HashMap<Integer, Integer> looks = new java.util.HashMap<>();
		java.util.ArrayList<Integer> order = new java.util.ArrayList<>();
		for (int id : first) order.add(id);
		for (int id = 0; id < SceneryDefs.DEFS.length; id++) if (!order.contains(id)) order.add(id);
		for (int id : order) {
			SceneryDefs.Def d = SceneryDefs.get(id);
			if (d == null) continue;
			int v = looks.containsKey(id) ? looks.get(id) + 1 : 0;
			looks.put(id, v);
			(d.kind == SceneryDefs.WALL ? wall : floor).add(new int[]{id, v});
		}
		int x = 1, y = GY + 1;
		for (int[] e : floor) {
			if (y >= GY + GH) break;
			int c = x + y * W;
			if (SceneryDefs.get(e[0]).kind == SceneryDefs.SOLID) map[c] = Terrain.CUSTOM_DECO;
			Scenery.put(this, c, e[0], e[1]);
			x += 2;
			if (x > GW) { x = 1; y += 2; }
		}
		// wall pieces: odd columns first, then the even ones, never by the door
		java.util.ArrayList<Integer> spots = new java.util.ArrayList<>();
		for (int i = 1; i <= GW; i += 2) spots.add(i);
		for (int i = 2; i <= GW; i += 2) if (Math.abs(i - (DX + 3)) > 1) spots.add(i);
		spots.remove(Integer.valueOf(DX + 3));
		for (int i = 0; i < wall.size() && i < spots.size(); i++) Scenery.put(this, spots.get(i) + (GY - 1) * W, wall.get(i)[0], wall.get(i)[1]);
		// the trap, revealed, in the free corner
		setTrap(new com.shatteredpixel.shatteredpixeldungeon.levels.traps.NailPlankTrap().reveal(), GW + (GY + GH - 1) * W);
	}

	/** 973: a 7-row room south of the corridor, from column x0, width w, floor t, door in the middle of its top wall */
	void southRoom(int x0, int w, int t) {
		for (int y = SOUTH; y < SOUTH + 7; y++) for (int x = x0; x < x0 + w; x++) map[x + y * W] = t;
		map[(x0 + w / 2) + (SOUTH - 1) * W] = Terrain.DOOR;
	}

	/** 973: a rat that never fights back, to see the weapons hit */
	public static class Dummy extends Rat {
		@Override public String name() { return "rato de treino"; }
		@Override public String description() { return "Um rato que não reage. Bata nele para ver a animação das armas; ele não sofre dano."; }
	}

	@Override public Mob createMob() { return null; }
	@Override public Actor addRespawner() { return null; }

	@Override
	protected void createMobs() {
		Class<?>[] l = roomMobs();
		for (int i = 0; i < l.length; i++) {
			Mob m = (Mob) Reflection.newInstance(l[i]);
			if (m == null) continue;
			m.pos = room(i) + 1 + 2 * W;
			pin(m);
			if (m.buff(Pin.class) != null) m.buff(Pin.class).home = m.pos;
			mobs.add(m);
		}
		Mob boss = (Mob) Reflection.newInstance(BOSSES[region]);   //972
		if (boss != null) {
			boss.pos = (AX + 3) + (AY + 4) * W;
			pin(boss);
			if (boss.buff(Pin.class) != null) boss.buff(Pin.class).home = boss.pos;
			mobs.add(boss);
		}
		addDummy();
	}

	/** 973 */
	void addDummy() {
		Dummy d = new Dummy();
		d.pos = (DX + 3) + (SOUTH + 4) * W;
		Buff.affect(d, Pin.class).home = d.pos;
		d.state = d.PASSIVE;
		mobs.add(d);
	}

	/** keeps a mob on its square and makes it notice our hero */
	public static void pin(Mob m) {
		m.state = m.WANDERING;
		Buff.affect(m, Pin.class);
	}

	/** what lies on the corridor floor, left to right: weapons by tier, thrown weapons, wands, potions, scrolls */
	static java.util.ArrayList<Class<?>> loot() {
		java.util.ArrayList<Class<?>> l = new java.util.ArrayList<>();
		com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category[] cats = {
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T1, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T2,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T3, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T4,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T5,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MIS_T1, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MIS_T2,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MIS_T3, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MIS_T4,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MIS_T5,
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WAND};
		for (com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category c : cats)
			for (Class<?> k : c.classes) if (!l.contains(k)) l.add(k);
		if (!l.contains(WornShortsword.class)) l.add(0, WornShortsword.class);
		for (Class<?> k : com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion.regToExo.keySet()) {
			l.add(k);
			l.add(com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion.regToExo.get(k));
		}
		for (Class<?> k : com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll.regToExo.keySet()) {
			l.add(k);
			l.add(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll.regToExo.get(k));
		}
		return l;
	}

	@Override
	protected void createItems() {
		int x = 3, y = 7;
		for (Class<?> c : loot()) {
			Item it;
			try { it = (Item) Reflection.newInstance(c); } catch (Throwable t) { continue; }
			if (it == null) continue;
			if (it instanceof Weapon) { ((Weapon) it).enchantment = null; }
			it.cursed = false;
			it.identify();
			if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion
					|| it instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll
					|| it instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon) it.quantity(3);
			if (y < 5) break;
			drop(it, x + y * W);
			x++;
			if (x >= RW - 2) { x = 3; y--; }
		}
		//973: the showcase, column by column
		int i = 0;
		for (Class<?> c : showcase()) {
			Item it = make(c);
			if (it == null) continue;
			drop(it, (RW + i / SHOW_H) + (1 + i % SHOW_H) * W);
			i++;
		}
		//973: a few things lying in the water
		Class<?>[] wet = {WornShortsword.class, Junk.Rope.class, Healing960.Stick.class, Bandage.class,
				com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing.class, Produce.Apple.class,
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify.class, Junk.Rag.class, Drinks.Beer.class};
		for (int k = 0; k < wet.length; k++) {
			Item it = make(wet[k]);
			if (it != null) drop(it, (WX + 1 + (k % 4) * 2) + (SOUTH + 1 + (k / 4) * 2) * W);
		}
	}

	static Item make(Class<?> c) {
		try {
			Item it = (Item) Reflection.newInstance(c);
			if (it != null) it.identify();
			return it;
		} catch (Throwable t) { return null; }
	}

	@Override
	public int randomRespawnCell(Char ch) { return entrance() + 1; }

	/** 972: bosses lock the floor when they see you; not here (the stairs always work) */
	@Override public void seal() { }
	@Override public void unseal() { }

	/** 974: nothing bad sticks to our hero here: no debuffs, no stress or panic from the crowded rooms */
	public static boolean blocks(Char c, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff b) {
		if (!(c instanceof Hero) || !(on() || building)) return false;
		return b.type == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.buffType.NEGATIVE
				|| b instanceof Moodles.Panic;
	}
	static void cleanse() {
		Hero h = Dungeon.hero;
		if (h == null) return;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff b : h.buffs().toArray(new com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff[0]))
			if (b.type == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.buffType.NEGATIVE || b instanceof Moodles.Panic) b.detach();
	}

	/** 972: enemies here take no damage and do not die */
	public static boolean shielded(Char c) {
		return on() && c instanceof Mob && c.alignment == Char.Alignment.ENEMY;
	}

	/** 974: the boss arena (7x7 inside) */
	public static boolean inArena(int cell) {
		if (!on() || cell < 0) return false;
		int w = Dungeon.level.width(), x = cell % w, y = cell / w;
		return x >= AX && x < AX + 7 && y >= AY && y < AY + 7;
	}

	/** 974: whatever stands in the arena (the boss and all it calls up) belongs to the arena: it never leaves it,
	 *  and it does nothing at all while our hero is outside. Called by Actor.process before a char acts;
	 *  true = skip this turn. */
	public static boolean hold(Char c) {
		if (!on() || !(c instanceof Mob) || c instanceof Dummy || c.alignment != Char.Alignment.ENEMY) return false;
		Mob m = (Mob) c;
		if (m.buff(ArenaBound.class) == null) {
			if (!inArena(m.pos)) return false;
			Buff.affect(m, ArenaBound.class);
		}
		Hero h = Dungeon.hero;
		boolean heroIn = h != null && inArena(h.pos);
		if (!inArena(m.pos)) {
			int back = arenaCell(m.pos);
			if (back >= 0) {
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(m, back);
				Dungeon.level.occupyCell(m);
			}
		}
		if (!heroIn) {
			if (m.state == m.HUNTING) m.state = m.WANDERING;
			return true;
		}
		return false;
	}

	static int arenaCell(int near) {
		Level lv = Dungeon.level;
		int best = -1, bd = Integer.MAX_VALUE, w = lv.width();
		for (int y = AY; y < AY + 7; y++) for (int x = AX; x < AX + 7; x++) {
			int c = x + y * w;
			if (!lv.passable[c] || Actor.findChar(c) != null) continue;
			int d = lv.distance(c, near);
			if (d < bd) { bd = d; best = c; }
		}
		return best;
	}

	public static class ArenaBound extends Buff {
		{ revivePersists = true; }
	}

	/** 972: a free cell near a boss for its summons (the Dwarf King looks for his own arena's spots) */
	public static int summonCell(int near) {
		java.util.ArrayList<Integer> l = new java.util.ArrayList<>();
		Level lv = Dungeon.level;
		for (int i = 0; i < lv.length(); i++)
			if (lv.passable[i] && Actor.findChar(i) == null && lv.distance(i, near) >= 2 && lv.distance(i, near) <= 3
					&& (!inArena(near) || inArena(i))) l.add(i);   //974
		return l.isEmpty() ? -1 : com.watabou.utils.Random.element(l);
	}

	/** 972: summons (Yog's, the king's, necromancer skeletons, swarm splits) would pile up forever: keep at most 6 */
	static void trim() {
		java.util.ArrayList<Mob> free = new java.util.ArrayList<>();
		for (Mob m : Dungeon.level.mobs) if (m.buff(Pin.class) == null && m.alignment == Char.Alignment.ENEMY && !m.properties().contains(Char.Property.BOSS)) free.add(m);
		for (int i = 0; i < free.size() - 6; i++) {
			Mob m = free.get(i);
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.EMPTY_SP) return "Sala de testes";
		return super.tileName(tile);
	}

	/** 968: rooted for good, also after a reload; mobs that teleport (golems) are put back on their square */
	public static class Pin extends Buff {
		{ revivePersists = true; }
		public int home = -1;
		@Override public boolean attachTo(Char target) {
			if (super.attachTo(target)) { target.rooted = true; return true; }
			return false;
		}
		@Override public boolean act() {
			target.rooted = true;
			if (on() && target.properties().contains(Char.Property.BOSS)) trim();
			if (home < 0) home = target.pos;
			if (target.pos != home && Actor.findChar(home) == null) {
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(target, home);
				if (target instanceof Mob) ((Mob) target).state = ((Mob) target).WANDERING;
			}
			spend(TICK);
			return true;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("home", home); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); home = b.contains("home") ? b.getInt("home") : -1; }
		@Override public void detach() { super.detach(); target.rooted = false; }
	}
}
