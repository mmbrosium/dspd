/*
 * seshpd 965 - weapon hit effects (visual only; damage and timing stay the game's).
 * Every melee weapon has a kind of damage:
 *   CORTANTE (cut)      - a white crescent sweeps in front of the blow
 *   PERFURANTE (pierce) - a straight streak to the target with a flash on the tip
 *   CONTUNDENTE (blunt) - an impact on the floor: flash, shock ring, cracks, chunks of floor and dust.
 *                         Heavy blunt weapons (and critical blows) hop and shake the screen.
 * The edge of the cut/streak takes the colour of the weapon's strength (10 steel ... 20 red).
 * A "critical" blow is a surprise attack: a bigger crescent with a second one coming back.
 * Enemies that jump and smash (DM-300, golems, slimes...) land on their own spot: the impact is under them and the
 * shock ring reaches whoever is next to them.
 * Sheet: sprites/seshpd_slash.png (tools/slash_fx.py), 64x64 frames, origin = attacker centre, facing right.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.HashSet;

public class SlashFx extends Gizmo {

	public static final String SHEET = "sprites/seshpd_slash.png";
	private static final int F = 64;

	public enum Kind { CORTANTE, PERFURANTE, CONTUNDENTE }

	private static final HashSet<String> PIERCE = new HashSet<>(Arrays.asList(
			"Dagger", "Dirk", "AssassinsBlade", "Rapier", "Spear", "Sai"));
	private static final HashSet<String> BLUNT = new HashSet<>(Arrays.asList(
			"Cudgel", "Mace", "Flail", "WarHammer", "Quarterstaff", "MagesStaff", "Gloves", "Gauntlet",
			"RoundShield", "Greatshield", "Crossbow"));

	public static Kind kindOf(KindOfWeapon w) {
		if (w == null) return null;
		String n = w.getClass().getSimpleName();
		if (PIERCE.contains(n)) return Kind.PERFURANTE;
		if (BLUNT.contains(n)) return Kind.CONTUNDENTE;
		return Kind.CORTANTE;    // every blade: swords, axes, sickles, scythes, whips, glaive...
	}

	public static String kindName(Kind k) {
		return k == Kind.CORTANTE ? "cortante" : k == Kind.PERFURANTE ? "perfurante" : "contundente";
	}

	/** edge colour by the weapon's strength (10, 12, 14, 16, 18, 20) */
	public static int tint(KindOfWeapon w) {
		int str = w instanceof Weapon ? ((Weapon) w).STRReq(0) : 10;
		if (str >= 20) return 0xFF5A46;
		if (str >= 18) return 0xCD8CFF;
		if (str >= 16) return 0xFFD75A;
		if (str >= 14) return 0x78FFC8;
		if (str >= 12) return 0x96D2FF;
		return 0xAAB9CD;
	}

	// ------------------------------------------------------------ entry points

	/** CharSprite.attack: our hero swings the weapon in hand */
	public static void heroAttack(CharSprite sprite, int cell) {
		if (!Pavor.active()) return; //966 vanilla gate
		if (!(sprite.ch instanceof Hero) || sprite.parent == null || !sprite.visible) return;
		Hero h = (Hero) sprite.ch;
		KindOfWeapon w = h.belongings.attackingWeapon();
		Kind k = kindOf(w);
		if (k == null) return;
		Char target = Actor.findChar(cell);
		boolean crit = target instanceof Mob && ((Mob) target).surprisedBy(h, true);
		HitFx.lastCrit = crit;   //967
		boolean heavy = k == Kind.CONTUNDENTE && (crit || (w instanceof Weapon && ((Weapon) w).STRReq(0) >= 16));
		final int col = tint(w);
		//the actor thread holds the sprite's lock here: build the swing on the render thread (else they deadlock)
		com.watabou.noosa.Game.runOnRenderThread(() -> { if (sprite.parent != null) sprite.parent.add(new SlashFx(sprite, cell, k, col, crit, heavy)); });
	}

	/** SeshpdAttackFx: an enemy blade (statues, skeletons, thieves...) */
	public static void enemyCut(CharSprite sprite, int cell) {
		if (!Pavor.active()) return; //966 vanilla gate
		com.watabou.noosa.Game.runOnRenderThread(() -> { if (sprite.parent != null) sprite.parent.add(new SlashFx(sprite, cell, Kind.CORTANTE, 0xAAB9CD, false, false, false)); });
	}

	/** an impact at a world point: flash, shock ring, cracks, chunks of floor, dust and (strength > 0) a screen shake */
	public static void impact(Group g, PointF at, float shake) {
		if (g == null) return;
		g.add(new Frames(at, 1, 7, 1, 0.08f, 0, 0));          // flash
		g.add(new Frames(at, 0, 6, 4, 0.06f, 0, 0));          // ring
		g.add(new Frames(at, 0, 7, 1, 0.45f, 0, 0));          // cracks
		for (int i = 0; i < 16; i++) {
			int[] cols = {0xFFBEAF96, 0xFF96876F, 0xFFD7CDB9, 0xFF786C5C};
			int s = i % 3 == 0 ? 2 : 1;
			g.add(new Chunk(at.x, at.y - 2, Random.Float(-11, 11), Random.Float(-30, -10), cols[i % 4], s));
		}
		if (shake > 0) PixelScene.shake(shake, 0.2f);
	}

	public static void impactCell(Group g, int cell, float shake) {
		PointF p = DungeonTilemap.tileCenterToWorld(cell);
		p.y += 5;   // the floor under the feet
		impact(g, p, shake);
		CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 3);
	}

	// ------------------------------------------------------------ one swing

	private final CharSprite sprite;
	private final Kind kind;
	private final int color;
	private final boolean crit, heavy, hop;
	private final PointF from, to, base;
	private final float dist, angle;
	private float time = 0;
	private boolean fired = false;
	private static final float DURATION = 0.30f;

	private SlashFx(CharSprite sprite, int cell, Kind kind, int color, boolean crit, boolean heavy) {
		this(sprite, cell, kind, color, crit, heavy, true);
	}

	private SlashFx(CharSprite sprite, int cell, Kind kind, int color, boolean crit, boolean heavy, boolean hop) {
		this.sprite = sprite; this.kind = kind; this.color = color; this.crit = crit; this.heavy = heavy;
		this.hop = hop && heavy;
		from = sprite.center();
		to = DungeonTilemap.tileCenterToWorld(cell);
		base = new PointF(sprite.x, sprite.y);
		dist = (float) Math.max(1, Math.hypot(to.x - from.x, to.y - from.y));
		angle = (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
		if (kind != Kind.CONTUNDENTE) fire();    // blades show at once, the blunt impact waits for the blow to land
	}

	private void fire() {
		fired = true;
		Group g = sprite.parent;
		if (g == null) return;
		if (kind == Kind.CONTUNDENTE) {
			PointF p = new PointF(to.x, to.y + 5);
			impact(g, p, heavy ? 2f : 0f);
			return;
		}
		//the arc sits in front of the attacker; with a reach weapon it is moved forward so it lands on the target
		float push = Math.max(0, dist - 16);
		float ox = from.x + (to.x - from.x) / dist * push, oy = from.y + (to.y - from.y) / dist * push;
		int row = kind == Kind.PERFURANTE ? 4 : crit ? 2 : 0;
		float sx = kind == Kind.PERFURANTE ? dist / 16f : 1f;
		if (kind == Kind.PERFURANTE) { ox = from.x; oy = from.y; }
		g.add(new Frames(new PointF(ox, oy), 0, row, 3, 0.05f, angle, sx).tinted(0xFFFFFF));
		g.add(new Frames(new PointF(ox, oy), 0, row + 1, 3, 0.05f, angle, sx).tinted(color));
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		float t = Math.min(1f, time / DURATION);
		if (kind == Kind.CONTUNDENTE) {
			if (hop) {   // a little jump towards the target, then the slam
				float b = (float) Math.sin(Math.PI * Math.min(1f, t / 0.6f));
				sprite.y = base.y - 7 * b;
				sprite.x = base.x + (to.x - from.x) / dist * 4 * b;
			}
			if (!fired && t >= (hop ? 0.6f : 0.35f)) fire();
		}
		if (t >= 1f) {
			if (hop) { sprite.x = base.x; sprite.y = base.y; }
			killAndErase();
		}
	}

	// ------------------------------------------------------------ pieces

	/** a few frames of the sheet played once at a point (origin = sheet frame centre) */
	private static class Frames extends Image {
		private final int col0, row, count;
		private final float step;
		private float time = 0;

		Frames(PointF at, int col0, int row, int count, float step, float angle, float sx) {
			super(SHEET);
			this.col0 = col0; this.row = row; this.count = count; this.step = step;
			setFrame(0);
			origin.set(F / 2f, F / 2f);
			x = at.x - F / 2f; y = at.y - F / 2f;
			this.angle = angle;
			scale.set(sx, 1);
		}

		Frames tinted(int rgb) { hardlight(rgb); return this; }

		private void setFrame(int k) {
			int c = col0 + k;
			frame(texture.uvRect(c * F, row * F, (c + 1) * F, (row + 1) * F));
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			int k = (int) (time / step);
			if (k >= count) { killAndErase(); return; }
			setFrame(k);
		}
	}

	/** a chunk of floor thrown up that falls back and fades */
	private static class Chunk extends ColorBlock {
		private float vx, vy, life = 0.45f, t = 0;
		Chunk(float x, float y, float vx, float vy, int color, int s) {
			super(s, s, color);
			this.x = x; this.y = y; this.vx = vx; this.vy = vy;
		}
		@Override
		public void update() {
			super.update();
			float dt = Game.elapsed;
			t += dt;
			vy += 90 * dt;
			x += vx * dt; y += vy * dt;
			alpha(Math.max(0, 1 - t / life));
			if (t >= life) killAndErase();
		}
	}
}
