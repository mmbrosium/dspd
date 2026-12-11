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

/** 968 (editor): the test map. A long corridor with 3x3 rooms above it, each shut by a door (so the enemy inside does not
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
	static int maxRooms() { int m = 0; for (Class<?>[] r : WndEditor.WndSpawn.MOBS) m = Math.max(m, r.length); return m; }
	static final int ROOMS = maxRooms();
	static final int RW = 3 + ROOMS * 4;          // rooms + corridor part; the arena comes after it
	static final int W = RW + 8, H = 9;
	static final int AX = RW, AY = 1;             // arena: 7x7 inside, from (AX, AY)
	static final int SIGN = 1 + 4 * W;            // the floor picker, on the wall above the start of the corridor
	static final int SIGN2 = (RW - 2) + 4 * W;    // and a second one by the arena door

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

	@Override public String tilesTex() { return Assets.Environment.TILES_PRISON; }
	@Override public String waterTex() { return Assets.Environment.WATER_PRISON; }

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
		if (to instanceof TestLevel && from instanceof TestLevel && !loading) {   //972: floor changed, keep the picture
			((TestLevel) to).snap = ((TestLevel) from).snap;
			pending = null;
			current = (TestLevel) to;
			return;
		}
		if (to instanceof TestLevel) {
			if (!loading && current == null && pending != null) ((TestLevel) to).snap = pending;
			pending = null;
			current = (TestLevel) to;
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

	public static boolean isSign(int cell) { return on() && (cell == SIGN || cell == SIGN2); }

	/** 972: the sign: pick the floor */
	public static void menu(int cell) {
		reloadPos = cell == SIGN2 ? SIGN2 + W : -1;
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
					"Troca os inimigos das salas e o chefe da arena. O mapa é refeito; você continua como está.", 6);
			t.maxWidth(width);
			t.setPos(0, pos);
			add(t);
			pos = t.bottom() + 3;
			for (int i = 0; i < FLOORS.length; i++) {
				final int r = i;
				Mob boss = (Mob) Reflection.newInstance(BOSSES[i]);
				String bn = boss == null ? "" : " · " + com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(boss.name());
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
	Class<?>[] roomMobs() { return WndEditor.WndSpawn.MOBS[region]; }

	@Override
	public void create() {
		building = true;
		try { super.create(); } finally { building = false; }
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
		// one closed room per enemy: 3x3, door at the bottom, torch on the top wall
		for (int i = 0; i < n; i++) {
			for (int y = 1; y <= 3; y++) for (int x = room(i); x < room(i) + 3; x++) map[x + y * W] = Terrain.EMPTY_SP;
			map[room(i) + 1 + 4 * W] = Terrain.DOOR;
		}
		// the boss arena, 7x7, door on its left wall
		for (int y = AY; y < AY + 7; y++) for (int x = AX; x < AX + 7; x++) map[x + y * W] = Terrain.EMPTY_SP;
		map[(AX - 1) + 6 * W] = Terrain.DOOR;
		int entrance = 1 + 6 * W;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE, back, 0, LevelTransition.Type.REGULAR_ENTRANCE));
		for (int i = 0; i < n; i++) Scenery.put(this, room(i) + 1, SceneryDefs.TORCH_, 0);
		Scenery.put(this, AX + 1, SceneryDefs.TORCH_, 0);
		Scenery.put(this, AX + 5, SceneryDefs.TORCH_, 0);
		Scenery.put(this, SIGN, SceneryDefs.SAFE_SIGN_, 0);
		Scenery.put(this, SIGN2, SceneryDefs.SAFE_SIGN_, 0);
		return true;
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
			boss.pos = (AX + 3) + (AY + 3) * W;
			pin(boss);
			if (boss.buff(Pin.class) != null) boss.buff(Pin.class).home = boss.pos;
			mobs.add(boss);
		}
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
	}

	@Override
	public int randomRespawnCell(Char ch) { return entrance() + 1; }

	/** 972: bosses lock the floor when they see you; not here (the stairs always work) */
	@Override public void seal() { }
	@Override public void unseal() { }

	/** 972: enemies here take no damage and do not die */
	public static boolean shielded(Char c) {
		return on() && c instanceof Mob && c.alignment == Char.Alignment.ENEMY;
	}

	/** 972: a free cell near a boss for its summons (the Dwarf King looks for his own arena's spots) */
	public static int summonCell(int near) {
		java.util.ArrayList<Integer> l = new java.util.ArrayList<>();
		Level lv = Dungeon.level;
		for (int i = 0; i < lv.length(); i++)
			if (lv.passable[i] && Actor.findChar(i) == null && lv.distance(i, near) >= 2 && lv.distance(i, near) <= 3) l.add(i);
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
