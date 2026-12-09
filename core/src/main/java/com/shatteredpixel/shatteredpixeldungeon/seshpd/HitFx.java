package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

import java.util.WeakHashMap;

/**
 * DSPD 967 - the hit effect drawn ON the target when a blow lands (sprites/seshpd_hitfx.png, tools/hit_fx.py).
 * Our hero: by the weapon's kind (blunt / cut / pierce) and tier 1-5 (a critical blow uses the next tier).
 * Enemies hitting our hero: by the kind of blow they just did (bite, claw, pinch, sting, smash, whip, spit).
 * Only with the challenge on.
 */
public class HitFx extends Image {

	public static final String SHEET = "sprites/seshpd_hitfx.png";
	private static final int F = 48, N = 5;
	private static final float STEP = 0.05f;

	public static final int BLUNT = 0, CUT = 5, PIERCE = 10;
	public static final int BITE = 15, CLAW = 16, PINCH = 17, STING = 18, SMASH = 19, WHIP = 20, SPIT = 21;

	private final int row;
	private float time = 0;

	private HitFx(PointF at, int row, int tint, boolean flip) {
		super(SHEET);
		this.row = row;
		setFrame(0);
		origin.set(F / 2f, F / 2f);
		x = at.x - F / 2f;
		y = at.y - F / 2f;
		if (flip) scale.x = -1;
		if (tint != 0) hardlight(tint);
	}

	private void setFrame(int k) {
		frame(texture.uvRect(k * F, row * F, (k + 1) * F, (row + 1) * F));
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		int k = (int) (time / STEP);
		if (k >= N) { killAndErase(); return; }
		setFrame(k);
	}

	/** plays an effect row centred on a character (called from any thread) */
	public static void play(Char target, int row, int tint, boolean flip) {
		if (target == null || target.sprite == null) return;
		final CharSprite s = target.sprite;
		Game.runOnRenderThread(() -> {
			Group g = s.parent;
			if (g == null || !s.visible) return;
			g.add(new HitFx(s.center(), row, tint, flip));
		});
	}

	// ------------------------------------------------------------ who hit whom

	/** set by SlashFx.heroAttack when the swing starts */
	static volatile boolean lastCrit = false;
	/** set by SeshpdAttackFx.onAttack: the move each enemy is doing (null = the game's own attack) */
	static final java.util.Map<Char, SeshpdAttackFx.Move> lastMove = java.util.Collections.synchronizedMap(new WeakHashMap<>());   // actor + render threads

	/** Char.attack, right after a blow lands */
	public static void onHit(Char attacker, Char defender) {
		if (!Pavor.active() || attacker == null || defender == null) return;
		try {
			if (attacker instanceof Hero) heroHit((Hero) attacker, defender);
			else if (attacker instanceof Mob && defender == Dungeon.hero) enemyHit((Mob) attacker, defender);
		} catch (Throwable ignored) {
			//visual only: never let an effect break a fight
		}
	}

	private static void heroHit(Hero h, Char target) {
		KindOfWeapon w = h.belongings.attackingWeapon();
		int tier = 1;
		if (w instanceof MeleeWeapon) tier = ((MeleeWeapon) w).tier;
		else if (w instanceof MissileWeapon) tier = ((MissileWeapon) w).tier;
		boolean crit = lastCrit;
		lastCrit = false;
		if (crit) tier++;
		tier = Math.max(1, Math.min(5, tier));
		int base;
		int tint = 0;
		if (w instanceof MissileWeapon) {
			base = PIERCE;
			tint = SlashFx.tint(w);
		} else {
			SlashFx.Kind k = SlashFx.kindOf(w);
			if (k == null || k == SlashFx.Kind.CONTUNDENTE) base = BLUNT;       // fists and clubs
			else if (k == SlashFx.Kind.PERFURANTE) { base = PIERCE; tint = SlashFx.tint(w); }
			else { base = CUT; tint = SlashFx.tint(w); }
		}
		boolean flip = target.sprite != null && h.sprite != null && target.sprite.center().x < h.sprite.center().x;
		play(target, base + tier - 1, tint == 0 ? 0 : tint, flip);
	}

	private static void enemyHit(Mob m, Char hero) {
		SeshpdAttackFx.Move mv = lastMove.get(m);
		if (mv == null || mv == SeshpdAttackFx.Move.LUNGE) mv = SeshpdAttackFx.primary(m);
		if (mv == null) return;
		boolean flip = m.sprite != null && hero.sprite != null && hero.sprite.center().x < m.sprite.center().x;
		switch (mv) {
			case BITE: case TRIANGLE: play(hero, BITE, 0, flip); break;
			case CLAW3: case C_DOWN: case C_UP: play(hero, CLAW, 0, flip); break;
			case PINCH: play(hero, PINCH, 0, flip); break;
			case STING: play(hero, STING, 0, flip); break;
			case TAIL: case WHIP: case ARMS_H: case ARMS_V: case TONGUE: play(hero, WHIP, 0, flip); break;
			case SPIT_GOO: case SPIT_ROT: play(hero, SPIT, 0, flip); break;
			case SLASH_H: case SLASH_V: case SLASH_D: case STAB_UP: play(hero, CUT + 1, 0xAAB9CD, flip); break;
			case KISS: break;
			default: play(hero, SMASH, 0, flip);   // smashes, kicks, headbutts, pistons, tosses...
		}
	}
}
