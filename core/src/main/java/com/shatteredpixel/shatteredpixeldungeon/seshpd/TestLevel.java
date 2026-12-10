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

	public static final int BRANCH = 8;
	static final int ROOMS = 10;
	static final int W = 3 + ROOMS * 4, H = 9;

	static final Class<?>[] PINNED = {Rat.class, Snake.class, Crab.class, Gnoll.class, Skeleton.class,
			Bat.class, Brute.class, Spinner.class, Monk.class, Golem.class};

	static final Class<?>[] WEAPONS = {
			WornShortsword.class, Gloves.class, Dagger.class, Rapier.class,
			Shortsword.class, HandAxe.class, Spear.class, Quarterstaff.class, Dirk.class, Sickle.class,
			Sword.class, Mace.class, Scimitar.class, RoundShield.class, Sai.class, Whip.class,
			Longsword.class, BattleAxe.class, Flail.class, RunicBlade.class, AssassinsBlade.class, Crossbow.class, Katana.class,
			Greatsword.class, WarHammer.class, Glaive.class, Greataxe.class, Greatshield.class, Gauntlet.class, WarScythe.class,
			ThrowingStone.class, ThrowingKnife.class, Javelin.class, Tomahawk.class, ThrowingHammer.class, Trident.class};

	public int back = 1;   // the floor the stairs lead to

	public static boolean on() {
		return Dungeon.branch == BRANCH && Dungeon.level instanceof TestLevel;
	}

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
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		back = Math.max(1, bundle.getInt("seshpd_back"));
		locked = false;   // older 968 test saves
	}

	static int room(int i) { return 2 + i * 4; }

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
		for (int i = 0; i < ROOMS && i < PINNED.length; i++) {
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

	@Override
	protected void createItems() {
		int x = 3, y = 7;
		for (Class<?> c : WEAPONS) {
			Item it = (Item) Reflection.newInstance(c);
			if (it == null) continue;
			if (it instanceof Weapon) { ((Weapon) it).enchantment = null; it.cursed = false; }
			it.identify();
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
