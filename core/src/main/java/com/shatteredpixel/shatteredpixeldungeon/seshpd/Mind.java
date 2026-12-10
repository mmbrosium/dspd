/*
 * seshpd - Pavor e Inanição: sanity (953). "Mente" goes from 100 (lúcido) to 0.
 *  - it drops: in the dark with the lamp out, while in panic, when hurt badly, and above all with the enemies our
 *    hero fears (first sight, their hits, standing next to them)
 *  - it comes back: slowly in the light when things are calm (faster on safe floors), comfort food, the yellow herb,
 *    the full herb mix, beating a feared enemy
 *  - low sanity: whispers, then hallucinations (shapes that are not there, footsteps), and worse aim (floored at 66%)
 * No drugs or alcohol here, by design.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;

public class Mind {

	public static final float MAX = 100f;
	public static final float UNEASY = 70f, DISTURBED = 40f, BREAKING = 15f;

	public static Sanity get(Hero h) { return h == null ? null : h.buff(Sanity.class); }

	public static float value(Hero h) {
		Sanity s = get(h);
		return s == null ? MAX : s.value;
	}

	/** lose sanity (never below 0) */
	public static void lose(Hero h, float amt) {
		Sanity s = get(h);
		if (s != null && Pavor.active()) s.change(-amt);
	}

	/** calms our hero down: amount 1 = a little (comfort food), 2 = a lot (yellow herb), 3 = everything (full mix) */
	public static boolean restore(Hero h, int amount) {
		boolean did = false;
		Moodles.Panic p = h.buff(Moodles.Panic.class);
		if (p != null && p.level > 0) {
			p.level = Math.max(0, p.level - amount);
			did = true;
		}
		Wounds.Dread d = h.buff(Wounds.Dread.class);
		if (d != null && amount >= 2) { d.detach(); did = true; }
		Sanity s = get(h);
		if (s != null && s.value < MAX) {
			s.change(amount == 1 ? 15 : amount == 2 ? 40 : MAX);
			did = true;
		}
		if (did) BuffIndicator.refreshHero();
		return did;
	}

	/** -20% / -10% accuracy when the mind is going (Wounds applies the 66% floor) */
	public static float accuracyMult(Hero h) {
		float v = value(h);
		return v < BREAKING ? 0.8f : v < DISTURBED ? 0.9f : 1f;
	}

	// ------------------------------------------------------------ hooks

	/** PavorEffects.onHeroHit: an enemy landed a hit */
	public static void onHeroHit(Hero h, Char enemy, int damage) {
		if (Fear.feared(enemy)) {
			lose(h, 4 * Fear.weight());
		} else if (damage >= h.HT * 0.15f) {
			lose(h, 1);
		}
	}

	/** Moodles.onMobKilled: beating something you fear steadies you a little */
	public static void onMobKilled(Mob mob) {
		Hero h = Dungeon.hero;
		if (h != null && Fear.feared(mob)) {
			Sanity s = get(h);
			if (s != null) s.change(3);
		}
	}

	/** Pavor: makes sure our hero has the buff */
	public static void ensure(Hero h) {
		if (Pavor.active() && h.buff(Sanity.class) == null) Buff.affect(h, Sanity.class);
	}

	// ------------------------------------------------------------ the buff

	public static class Sanity extends Buff {
		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		public float value = MAX;
		private int lastTier = 0;
		private final HashSet<Integer> seen = new HashSet<>();   // feared enemies already met (not saved: a reload re-scares)

		public void change(float d) {
			if (d < 0 && TestLevel.on()) return;   //968: the test map is calm
			value = Math.max(0, Math.min(MAX, value + d));
			int t = tier();
			if (t > lastTier && target instanceof Hero) {
				GLog.n(t == 1 ? "Sua cabeça não para quieta. Você está inquieto."
						: t == 2 ? "Você não confia mais no que vê. Sua mente está perturbada."
						: "Sua mente está se partindo!");
			} else if (t < lastTier && target instanceof Hero) {
				GLog.p(t == 0 ? "Sua cabeça clareou." : "Você se sente um pouco mais você mesmo.");
			}
			if (t != lastTier) BuffIndicator.refreshHero();
			lastTier = t;
		}

		public int tier() {
			return value >= UNEASY ? 0 : value >= DISTURBED ? 1 : value >= BREAKING ? 2 : 3;
		}

		@Override
		public boolean act() {
			if (!Pavor.active()) { detach(); return true; }
			if (target instanceof Hero && target.isAlive()) tick((Hero) target);
			spend(TICK);
			return true;
		}

		private void tick(Hero h) {
			float d = 0;
			boolean lit = Lighting.active() && Lighting.ambientAt(h.pos) >= Shadows.DARK;
			boolean dark = Lighting.active() && !lit && !Lamp.heroLit();
			if (dark) d -= 1 / 25f;
			Moodles.Panic p = h.buff(Moodles.Panic.class);
			int panic = p == null ? 0 : p.level;
			d -= 0.05f * panic;

			boolean calm = panic == 0;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment != Char.Alignment.ENEMY || !h.fieldOfView[m.pos]) continue;
				calm = false;
				if (Fear.feared(m)) {
					if (seen.add(m.id())) {
						change(-3 * Fear.weight());
						GLog.w("Um arrepio sobe pela espinha: " + m.name() + ".");
						if (value < DISTURBED && Random.Int(3) == 0) Buff.prolong(h, Wounds.Dread.class, Wounds.Dread.DURATION);
					}
					if (Dungeon.level.adjacent(m.pos, h.pos)) d -= 0.1f * Fear.weight();
				}
			}
			//959: light soothes. Room light and a lit lamp both help, together most; even with enemies in sight a little
			boolean lamp = Lamp.heroLit();
			//960: much faster (the user saw no rise): ~1% per 2 turns with the lamp, 1%/turn safe floor
			float soothe = Pavor.isSafeFloor() ? 1f : lit && lamp ? 0.6f : lit ? 0.4f : lamp ? 0.3f : 0.02f;
			if (calm && !dark) d += soothe;
			else if (!dark && panic == 0) d += soothe / 3f;
			if (d != 0) change(d);

			// low sanity: whispers, then things that are not there
			int t = tier();
			if (t >= 1 && Random.Int(t == 1 ? 500 : 250) == 0) whisper();
			if (t >= 2 && Random.Int(t == 2 ? 90 : 40) == 0) hallucinate(h);
		}

		@Override public int icon() { return tier() == 0 ? BuffIndicator.NONE : BuffIndicator.VERTIGO; }
		@Override public void tintIcon(Image icon) {
			int t = tier();
			icon.hardlight(0.7f, t == 1 ? 0.6f : 0.35f, t == 3 ? 0.4f : 0.9f);
		}
		@Override public float iconFadePercent() { return value / MAX; }
		@Override public String iconTextDisplay() { return Integer.toString(Math.round(value)); }

		@Override
		public String name() {
			int t = tier();
			return t == 1 ? "Inquieto" : t == 2 ? "Perturbado" : "Enlouquecendo";
		}

		@Override
		public String desc() {
			int t = tier();
			String s = "Sua mente está em _" + Math.round(value) + "%_.";
			if (t == 1) s += " Você ouve coisas de vez em quando.";
			if (t == 2) s += " Você começa a ver coisas que não estão lá, e sua precisão cai _10%_.";
			if (t == 3) s += " As alucinações não param e sua precisão cai _20%_.";
			s += "\n\nCai no escuro com o lampião apagado, em pânico, com ferimentos feios e, principalmente, perto do que você "
					+ (Fear.current() >= 0 ? "tem medo (_" + Fear.NAMES[Fear.current()].toLowerCase() + "_)" : "tem medo") + ".\n"
					+ "Volta devagar na luz quando está tudo calmo (bem mais rápido em andar seguro), com comida de conforto, "
					+ "erva amarela, a mistura completa, ou vencendo o que você teme.";
			return s;
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("value", value);
			b.put("tier", lastTier);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			value = b.getFloat("value");
			lastTier = b.getInt("tier");
		}
	}

	// ------------------------------------------------------------ hallucinations

	private static final String[] WHISPERS = {
			"Alguém sussurra o seu nome.", "Você ouve passos atrás de você.", "Uma risada baixa, longe daqui.",
			"Você jura que algo se mexeu no canto do olho.", "Uma voz conhecida chama você lá do escuro.",
			"Você ouve unhas arranhando a pedra.", "Alguém respira perto do seu ouvido.",
	};

	private static void whisper() {
		GLog.i(Random.element(WHISPERS));
		Sample.INSTANCE.play(Random.oneOf(Assets.Sounds.STEP, Assets.Sounds.GHOST, Assets.Sounds.BONES), 0.4f, Random.Float(0.7f, 1.1f));
	}

	/** a shape of one of this floor's monsters shows up a few steps away, then fades: there was nothing there */
	public static void hallucinate(Hero h) {
		if (h.sprite == null || Dungeon.level == null) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			int dist = Dungeon.level.distance(c, h.pos);
			if (dist >= 3 && dist <= 6 && h.fieldOfView[c] && Dungeon.level.passable[c] && Actor.findChar(c) == null) cells.add(c);
		}
		if (cells.isEmpty()) { whisper(); return; }
		int cell = Random.element(cells);
		try {
			ArrayList<Class<? extends Mob>> rot = MobSpawner.getMobRotation(Math.max(1, Dungeon.depth));
			Mob fake = Reflection.newInstance(rot.get(0));
			if (fake == null) return;
			final CharSprite s = fake.sprite();
			s.place(cell);
			s.turnTo(cell, h.pos);
			s.alpha(0.85f);
			GameScene.effect(s);
			s.parent.add(new AlphaTweener(s, 0f, 2.5f) {
				@Override protected void onComplete() { s.killAndErase(); }
			});
			if (Random.Int(2) == 0) GLog.w("Tem alguma coisa ali... ou não?");
			Sample.INSTANCE.play(Assets.Sounds.STEP, 0.5f, 0.8f);
		} catch (Exception e) {
			Game.reportException(e);
		}
	}
}
