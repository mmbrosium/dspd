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

/** 968 (editor): the test map. A long corridor with 3x3 alcoves above it, a wall torch and one pinned enemy in each.
 *  Nothing is spent here (hunger, thirst, oil, food), our hero takes no damage and every weapon needs 0 strength.
 *  It lives on branch TEST at the depth it was opened from; the stairs take you back to that floor. */
public class TestLevel extends Level {

	/** 968: flip to false to switch the test map off (the button disappears; nothing else changes) */
	public static final boolean ENABLED = true;

	public static final int BRANCH = 8;

	/** every regular and rare enemy, no bosses (the same list as the editor's enemy button) */
	static Class<?>[] pinned() {
		java.util.ArrayList<Class<?>> l = new java.util.ArrayList<>();
		for (Class<?>[] region : WndEditor.WndSpawn.MOBS) java.util.Collections.addAll(l, region);
		return l.toArray(new Class<?>[0]);
	}
	static final Class<?>[] PINNED = pinned();
	static final int ROOMS = PINNED.length;
	static final int W = 3 + ROOMS * 4, H = 9;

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
		if (snap != null) bundle.put("seshpd_snap", snap);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		back = Math.max(1, bundle.getInt("seshpd_back"));
		snap = bundle.contains("seshpd_snap") ? bundle.getBundle("seshpd_snap") : null;
		locked = false;   // older 968 test saves
	}

	// ------------------------------------------------------------ going in and out

	/** the editor button: a fresh map every time, and a picture of our hero before anything changes */
	public static void enter() {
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

	// ------------------------------------------------------------ the map

	static int room(int i) { return 2 + i * 4; }

	@Override
	public void create() {
		building = true;
		try { super.create(); } finally { building = false; }
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		back = Math.max(1, Dungeon.depth);
		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;
		for (int y = 5; y <= 7; y++) for (int x = 1; x < W - 1; x++) map[x + y * W] = Terrain.EMPTY;
		for (int i = 0; i < ROOMS; i++)
			for (int y = 2; y <= 4; y++) for (int x = room(i); x < room(i) + 3; x++) map[x + y * W] = Terrain.EMPTY_SP;
		int entrance = 1 + 6 * W;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE, back, 0, LevelTransition.Type.REGULAR_ENTRANCE));
		for (int i = 0; i < ROOMS; i++) Scenery.put(this, room(i) + 1 + W, SceneryDefs.TORCH_, 0);
		return true;
	}

	@Override public Mob createMob() { return null; }
	@Override public Actor addRespawner() { return null; }

	@Override
	protected void createMobs() {
		for (int i = 0; i < ROOMS; i++) {
			Mob m = (Mob) Reflection.newInstance(PINNED[i]);
			if (m == null) continue;
			m.pos = room(i) + 1 + 3 * W;
			pin(m);
			m.buff(Pin.class).home = m.pos;
			mobs.add(m);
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
			drop(it, x + y * W);
			x++;
			if (x >= W - 2) { x = 3; y--; }
		}
	}

	@Override
	public int randomRespawnCell(Char ch) { return entrance() + 1; }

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
