/*
 * seshpd - enemy attack animations (SESHPD_ATAQUES.xlsx).
 * When an enemy attacks the hero in melee, 1 time in 4 it uses the game's plain attack; otherwise it picks one of
 * its own moves (up to 3). Moves are visual only: the sprite is pushed along a short path while the attack frames
 * play, plus small effects (wind slashes, claws, spit, dust...). Damage and timing stay exactly the game's.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.HashMap;

public class SeshpdAttackFx extends Gizmo {

	public enum Move {
		LUNGE, BITE, TAIL, HOP_SMASH, C_DOWN, C_UP, TRIANGLE, SLASH_H, SLASH_V, SLASH_D, CLAW3, PISTON,
		SPIT_GOO, SPIT_ROT, WHIP, UPPERCUT, KICK, KISS, PUSH, GROUND_SLAM, STAB_UP, ARMS_H, ARMS_V, RUN_OVER,
		TONGUE, PINCH, STING, HEADBUTT, TOSS
	}

	private static final HashMap<String, Move[]> MOVES = new HashMap<>();
	private static void put(String cls, Move... m) { MOVES.put(cls, m); }

	static {
		put("Rat", Move.BITE, Move.TAIL, Move.LUNGE);
		put("Albino", Move.BITE, Move.TAIL, Move.LUNGE);
		put("Snake", Move.BITE, Move.TAIL, Move.LUNGE);
		put("Gnoll", Move.BITE, Move.LUNGE);
		put("GnollExile", Move.BITE, Move.LUNGE, Move.STAB_UP);
		put("Swarm", Move.TRIANGLE, Move.C_DOWN, Move.C_UP);
		put("Crab", Move.PINCH, Move.STING, Move.LUNGE);
		put("HermitCrab", Move.PINCH, Move.STING, Move.LUNGE);
		put("Slime", Move.HOP_SMASH, Move.LUNGE);
		put("CausticSlime", Move.HOP_SMASH, Move.LUNGE, Move.SPIT_GOO);
		put("FetidRat", Move.BITE, Move.TAIL, Move.SPIT_ROT);
		put("GnollTrickster", Move.TOSS, Move.LUNGE, Move.STAB_UP);
		put("GreatCrab", Move.PINCH, Move.STING, Move.GROUND_SLAM);
		put("Goo", Move.HOP_SMASH, Move.LUNGE, Move.SPIT_GOO);
		put("Skeleton", Move.SLASH_V, Move.LUNGE);
		put("NecroSkeleton", Move.SLASH_V, Move.LUNGE);
		put("Thief", Move.SLASH_H, Move.SLASH_V, Move.SLASH_D);
		put("Bandit", Move.SLASH_H, Move.SLASH_V, Move.SLASH_D);
		put("DM100", Move.PISTON, Move.LUNGE);
		put("Guard", Move.WHIP, Move.LUNGE);
		put("Necromancer", Move.HEADBUTT, Move.LUNGE);
		put("SpectralNecromancer", Move.HEADBUTT, Move.LUNGE);
		put("RotLasher", Move.STAB_UP, Move.SLASH_V, Move.SLASH_H);
		put("Tengu", Move.TOSS, Move.LUNGE, Move.STAB_UP);
		put("Bat", Move.BITE, Move.C_DOWN, Move.C_UP);
		put("Brute", Move.BITE, Move.LUNGE, Move.GROUND_SLAM);
		put("ArmoredBrute", Move.BITE, Move.LUNGE, Move.GROUND_SLAM);
		put("Shaman", Move.HEADBUTT, Move.SLASH_H, Move.SLASH_V);
		put("Spinner", Move.BITE);
		put("FungalSpinner", Move.BITE);
		put("DM200", Move.RUN_OVER, Move.HOP_SMASH, Move.LUNGE);
		put("DM201", Move.HOP_SMASH, Move.PISTON);
		put("CrystalGuardian", Move.BITE, Move.LUNGE, Move.GROUND_SLAM);
		put("DM300", Move.RUN_OVER, Move.HOP_SMASH, Move.PISTON);
		put("Elemental", Move.HOP_SMASH, Move.LUNGE);
		put("Monk", Move.UPPERCUT, Move.LUNGE, Move.KICK);
		put("Senior", Move.UPPERCUT, Move.LUNGE, Move.KICK);
		put("Golem", Move.PISTON, Move.LUNGE, Move.HOP_SMASH);
		put("DwarfKing", Move.C_DOWN, Move.SLASH_H, Move.GROUND_SLAM);
		put("Succubus", Move.PUSH, Move.KICK, Move.KISS);
		put("Scorpio", Move.PINCH, Move.STING);
		put("Acidic", Move.PINCH, Move.STING);
		put("RipperDemon", Move.CLAW3, Move.CLAW3, Move.CLAW3);
		put("YogFist", Move.LUNGE, Move.GROUND_SLAM);
		put("Piranha", Move.BITE, Move.TAIL);
		put("PhantomPiranha", Move.BITE, Move.TAIL);
		put("Bee", Move.TRIANGLE, Move.C_DOWN, Move.C_UP);
		put("Mimic", Move.BITE, Move.TONGUE, Move.HOP_SMASH);
		put("GoldenMimic", Move.BITE, Move.TONGUE, Move.HOP_SMASH);
		put("CrystalMimic", Move.BITE, Move.TONGUE, Move.HOP_SMASH);
		put("EbonyMimic", Move.BITE, Move.TONGUE, Move.HOP_SMASH);
		put("Statue", Move.SLASH_H, Move.SLASH_V, Move.SLASH_D);
		put("ArmoredStatue", Move.SLASH_H, Move.SLASH_V, Move.SLASH_D);
		put("Wraith", Move.ARMS_H, Move.ARMS_V);
		put("TormentedSpirit", Move.ARMS_H, Move.ARMS_V);
	}

	/** dwarf king always goes 1 -> 2 -> 3 -> plain attack */
	private static int kingStep = 0;

	private static Move[] movesFor(Char ch) {
		Class<?> c = ch.getClass();
		while (c != null && c != Object.class) {
			Move[] m = MOVES.get(c.getSimpleName());
			if (m != null) return m;
			c = c.getSuperclass();
		}
		Class<?> enc = ch.getClass().getEnclosingClass();
		return enc == null ? null : MOVES.get(enc.getSimpleName());
	}

	/** 967: the blow an enemy is known for (its first move that is not a plain lunge) */
	static Move primary(Char ch) {
		Move[] m = movesFor(ch);
		if (m == null) return null;
		for (Move x : m) if (x != Move.LUNGE) return x;
		return m[0];
	}

	/** called from CharSprite.attack */
	public static void onAttack(CharSprite sprite, int cell) {
		if (!Pavor.active()) return; //966 vanilla gate
		Char ch = sprite.ch;
		if (ch instanceof Mob) HitFx.lastMove.put(ch, null);   //967: the game's own attack unless a move is picked below
		if (!(ch instanceof Mob) || Dungeon.hero == null || cell != Dungeon.hero.pos || sprite.parent == null) return;
		if (!sprite.visible || sprite.isMoving) return;
		Move[] moves = movesFor(ch);
		if (moves == null) return;
		Move move;
		if (ch.getClass().getSimpleName().equals("DwarfKing")) {
			int s = kingStep++ % 4;
			if (s == 3) return;
			move = moves[s];
		} else {
			boolean boss = ch.properties().contains(Char.Property.BOSS);
			if (!boss && Random.Int(4) == 0) return;   // the game's own attack (975: bosses always show a blow)
			move = Random.element(moves);
		}
		//966: the actor thread holds the sprite's lock here - adding to the scene from it deadlocked the game
		final Move m = move;
		HitFx.lastMove.put(ch, move);   //967
		com.watabou.noosa.Game.runOnRenderThread(() -> { if (sprite.parent != null) sprite.parent.add(new SeshpdAttackFx(sprite, cell, m)); });
	}

	// ------------------------------------------------------------ instance

	private final CharSprite sprite;
	private final Move move;
	private final PointF base;
	private final float dx, dy;      // unit vector towards the target
	private final PointF target;     // target centre, world px
	private final float duration;
	private float time = 0;
	private boolean fxDone = false;
	private final float baseScaleX, baseScaleY;
	private final boolean baseFlip;
	/** 975: bosses hit bigger, slower and in gold, and shake the screen */
	private final boolean boss;
	private final float big;

	private SeshpdAttackFx(CharSprite sprite, int cell, Move move) {
		this.sprite = sprite;
		this.move = move;
		this.base = new PointF(sprite.x, sprite.y);
		PointF from = sprite.center();
		this.target = DungeonTilemap.tileCenterToWorld(cell);
		float vx = target.x - from.x, vy = target.y - from.y;
		float len = (float) Math.max(0.001, Math.hypot(vx, vy));
		this.dx = vx / len;
		this.dy = vy / len;
		this.baseScaleX = sprite.scale.x;
		this.baseScaleY = sprite.scale.y;
		this.baseFlip = sprite.flipHorizontal;
		this.boss = sprite.ch != null && sprite.ch.properties().contains(Char.Property.BOSS);
		this.big = boss ? 1.6f : 1f;
		float d;
		switch (move) {
			case HOP_SMASH: case GROUND_SLAM: case C_DOWN: case C_UP: case TRIANGLE: d = 0.42f; break;
			case SPIT_GOO: case SPIT_ROT: case KISS: case TOSS: d = 0.40f; break;
			default: d = 0.30f;
		}
		duration = boss ? d * 1.7f : d;
		if (boss) sprite.flash();   // the wind-up
	}

	private static float bump(float t) {          // 0 -> 1 -> 0
		return (float) Math.sin(Math.PI * Math.max(0, Math.min(1, t)));
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		float t = Math.min(1f, time / duration);
		float ox = 0, oy = 0;
		float px = -dy, py = dx;   // perpendicular

		switch (move) {
			case LUNGE: case BITE: case PINCH: case STING: case HEADBUTT: case KICK: case STAB_UP:
				float reach = move == Move.HEADBUTT ? 5 : move == Move.BITE ? 5 : 6;
				float b = bump(t);
				ox = dx * reach * b; oy = dy * reach * b;
				if (move == Move.STAB_UP) oy += 3 * b;
				if (move == Move.BITE && t > 0.5f && !fxDone) { fxDone = true; snap(); }
				if (move == Move.PINCH && t > 0.5f && !fxDone) { fxDone = true; snap(); }
				if (move == Move.STING && t > 0.5f && !fxDone) { fxDone = true; sting(); }
				break;
			case PUSH: case RUN_OVER:
				float r2 = move == Move.RUN_OVER ? 11 : 7;
				float b2 = t < 0.4f ? t / 0.4f : 1 - (t - 0.4f) / 0.6f;
				ox = dx * r2 * b2; oy = dy * r2 * b2;
				break;
			case TAIL:
				sprite.flipHorizontal = t > 0.15f && t < 0.75f ? !baseFlip : baseFlip;
				ox = -dx * 2 * bump(t) + dx * 4 * bump(t * 2 - 1);
				oy = -dy * 2 * bump(t);
				break;
			case HOP_SMASH: case GROUND_SLAM:
				//965: it jumps on its own spot and slams it (the impact is under it, the shock reaches the hero)
				float h = move == Move.GROUND_SLAM ? 4 : 10;
				ox = 0;
				oy = -h * bump(Math.min(1, t * 1.6f));
				if (t > 0.62f && !fxDone) { fxDone = true; slam(); }
				break;
			case C_DOWN: case C_UP:
				float ang = (float) (Math.PI * t);
				float side = move == Move.C_DOWN ? -1 : 1;
				ox = dx * 6 * (float) Math.sin(ang) + px * 5 * side * (float) Math.cos(ang);
				oy = dy * 6 * (float) Math.sin(ang) + py * 5 * side * (float) Math.cos(ang);
				float fade = bump(t);
				ox *= fade > 0 ? 1 : 0; oy *= fade > 0 ? 1 : 0;
				break;
			case TRIANGLE:
				if (t < 0.4f) { ox = dx * 7 * t / 0.4f; oy = dy * 7 * t / 0.4f; }
				else if (t < 0.7f) { float k = (t - 0.4f) / 0.3f; ox = dx * 7 * (1 - k) + px * 5 * k; oy = dy * 7 * (1 - k) + py * 5 * k; }
				else { float k = (t - 0.7f) / 0.3f; ox = px * 5 * (1 - k); oy = py * 5 * (1 - k); }
				break;
			case UPPERCUT:
				ox = dx * 6 * bump(t);
				oy = dy * 6 * bump(t) + (t < 0.3f ? 2 * t / 0.3f : 2 - 6 * bump((t - 0.3f) / 0.7f));
				break;
			case SLASH_H: case SLASH_V: case SLASH_D: case CLAW3:
				ox = dx * 5 * bump(t); oy = dy * 5 * bump(t);
				if (t > 0.35f && !fxDone) { fxDone = true; slash(); }
				break;
			case PISTON:
				float s = 1 + 0.35f * bump(t);
				sprite.scale.set(baseScaleX * (Math.abs(dx) > 0.3f ? s : 1), baseScaleY * (Math.abs(dy) > 0.3f ? s : 1));
				ox = dx * 3 * bump(t); oy = dy * 3 * bump(t);
				break;
			case ARMS_H: case ARMS_V:
				float s2 = 1 + 0.3f * bump(t);
				sprite.scale.set(baseScaleX * (move == Move.ARMS_H ? s2 : 1), baseScaleY * (move == Move.ARMS_V ? s2 : 1));
				break;
			case WHIP: case TONGUE:
				ox = -dx * 2 * bump(t); oy = -dy * 2 * bump(t);
				if (t > 0.3f && !fxDone) { fxDone = true; lash(move == Move.TONGUE ? 0xFFF08898 : 0xFF9AA4AE); }
				break;
			case SPIT_GOO: case SPIT_ROT: case KISS: case TOSS:
				ox = -dx * 2 * bump(t); oy = -dy * 2 * bump(t);
				if (t > 0.3f && !fxDone) { fxDone = true; projectile(); }
				break;
		}

		if (boss && !bossFx && t > 0.55f) { bossFx = true; bossHit(); }
		sprite.x = base.x + ox * big;
		sprite.y = base.y + oy * big;

		if (t >= 1f || sprite.ch == null || !sprite.ch.isAlive()) {
			sprite.x = base.x;
			sprite.y = base.y;
			sprite.scale.set(baseScaleX, baseScaleY);
			sprite.flipHorizontal = baseFlip;
			killAndErase();
		}
	}

	// ------------------------------------------------------------ small effects

	private boolean bossFx = false;

	/** 975: the boss's blow lands: a wide gold arc or ring at the target, by move, and the screen shakes */
	private void bossHit() {
		Group g = fxLayer();
		if (g == null) return;
		int gold = 0xFFFFD060, white = 0xFFFFFFFF;
		int n = 24;
		switch (move) {
			case C_DOWN: case C_UP: case SLASH_H: case SLASH_V: case SLASH_D: case CLAW3: case TRIANGLE: {
				// a big crescent across the hero, perpendicular to the blow
				float px = -dy, py = dx;
				for (int i = 0; i < n; i++) {
					float k = i / (n - 1f) - 0.5f;
					float bow = (1 - 4 * k * k) * 7f;
					float x = target.x + px * k * 34 - dx * bow, y = target.y + py * k * 34 - dy * bow;
					int th = 1 + Math.round(3 * (1 - 4 * k * k));
					g.add(new Spark(x, y, i * 0.01f, 0.40f, white, th, th));
					g.add(new Spark(x - dx * 2, y - dy * 2, i * 0.01f + 0.04f, 0.45f, gold, Math.max(1, th - 1), Math.max(1, th - 1)));
				}
				break;
			}
			default: {
				// a gold shock ring round the hero
				for (int i = 0; i < n; i++) {
					double a = 2 * Math.PI * i / n;
					g.add(new Spark(target.x + (float) Math.cos(a) * 11, target.y + (float) Math.sin(a) * 8, 0, 0.35f, gold, 2, 2));
					g.add(new Spark(target.x + (float) Math.cos(a) * 15, target.y + (float) Math.sin(a) * 11, 0.06f, 0.35f, white, 1, 1));
				}
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.shake(1.5f, 0.25f);
	}

	private Group fxLayer() {
		return sprite.parent;
	}

	/** wind slash (Hyper Light Drifter style): a bright arc that fades */
	private void slash() {
		if (move != Move.CLAW3 && Dungeon.hero != null) { SlashFx.enemyCut(sprite, Dungeon.hero.pos); return; }   //965: the new crescent
		Group g = fxLayer();
		if (g == null) return;
		int lines = move == Move.CLAW3 ? 3 : 1;
		for (int l = 0; l < lines; l++) {
			float off = (l - (lines - 1) / 2f) * 4f;
			int n = 15;
			for (int i = 0; i < n; i++) {
				float k = i / (n - 1f) - 0.5f;          // -0.5 .. 0.5 along the cut
				float bow = (1 - 4 * k * k) * 4f;        // crescent shape
				float x, y;
				switch (move) {
					case SLASH_H: x = target.x + k * 20; y = target.y + off - bow; break;
					case SLASH_V: x = target.x + off + bow; y = target.y + k * 20; break;
					default:      x = target.x + k * 18 + off + bow * 0.7f; y = target.y - k * 18 + off + bow * 0.7f; break;
				}
				float thick = 1 + 2 * (1 - 4 * k * k);   // thicker in the middle
				g.add(new Spark(x, y, i * 0.008f, 0.26f, 0xFFFFFFFF, Math.round(thick), Math.round(thick)));
				g.add(new Spark(x + 1, y + 1, i * 0.008f + 0.03f, 0.30f, 0xFF7AE8FF, 1, 1));   // cyan trail
			}
		}
	}

	private void snap() {
		Group g = fxLayer();
		if (g == null) return;
		for (int i = -1; i <= 1; i++) {
			g.add(new Spark(target.x + i * 3, target.y - 3, 0, 0.15f, 0xFFFFFFFF, 1, 2));
			g.add(new Spark(target.x + i * 3, target.y + 2, 0.05f, 0.15f, 0xFFFFFFFF, 1, 2));
		}
	}

	private void sting() {
		Group g = fxLayer();
		if (g != null) g.add(new Spark(target.x, target.y, 0, 0.18f, 0xFFFFE070, 3, 3));
	}

	private void slam() {
		if (sprite.ch == null) return;
		String n = sprite.ch.getClass().getSimpleName();
		boolean small = n.contains("Slime") || n.contains("Mimic") || n.contains("Elemental") || n.contains("Crab");
		SlashFx.impactCell(fxLayer(), sprite.ch.pos, small ? 1f : boss ? 3f : 2f);
	}

	private void lash(int color) {
		Group g = fxLayer();
		if (g == null) return;
		PointF from = sprite.center();
		for (int i = 0; i <= 10; i++) {
			float k = i / 10f;
			g.add(new Spark(from.x + (target.x - from.x) * k, from.y + (target.y - from.y) * k + (float) Math.sin(k * Math.PI) * -2,
					k * 0.06f, 0.18f, color, 2, 2));
		}
	}

	private void projectile() {
		Group g = fxLayer();
		if (g == null) return;
		int color = move == Move.SPIT_GOO ? 0xFF2A2A2A : move == Move.SPIT_ROT ? 0xFF8A9A20 : move == Move.KISS ? 0xFFFF6090 : 0xFFB0B0B0;
		g.add(new Shot(sprite.center(), target, color, move == Move.KISS));
	}

	/** a pixel that appears after a delay and fades out */
	private static class Spark extends ColorBlock {
		private float delay, life;
		private final float total;

		Spark(float x, float y, float delay, float life, int color, int w, int h) {
			super(w, h, color);
			this.x = x - w / 2f;
			this.y = y - h / 2f;
			this.delay = delay;
			this.life = this.total = life;
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			if (delay > 0) { delay -= Game.elapsed; return; }
			visible = true;
			life -= Game.elapsed;
			alpha(Math.max(0, life / total));
			if (life <= 0) killAndErase();
		}
	}

	/** a small blob/heart flying to the target */
	private static class Shot extends ColorBlock {
		private final PointF from, to;
		private float t = 0;
		private final boolean heart;

		Shot(PointF from, PointF to, int color, boolean heart) {
			super(heart ? 3 : 2, heart ? 3 : 2, color);
			this.from = from;
			this.to = to;
			this.heart = heart;
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed / 0.18f;
			float k = Math.min(1, t);
			x = from.x + (to.x - from.x) * k - width / 2f;
			y = from.y + (to.y - from.y) * k - height / 2f - (float) Math.sin(k * Math.PI) * 4;
			if (t >= 1) killAndErase();
		}
	}
}
