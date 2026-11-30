/*
 * seshpd - death animations.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.CorrosionParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/**
 * Short death scenes played before the "game over" banner, one per kind of death.
 * Everything around fades into a vignette that leaves only the floor under the hero lit,
 * input is blocked except for Skip / Menu, then the usual game over appears.
 */
public class SeshpdDeath {

	public enum Kind { BASIC, FIRE, POISON, TOXIC, CORROSION, OOZE, ELECTRIC, DEATH_RAY, BOMB, FALL, HUNGER, FROST }

	/** What killed the hero (recorded by Hero.die and refined by Dungeon.fail). */
	public static Object cause;
	/** Debug only: forces a kind, to preview scenes. */
	public static Kind forced;

	public static void recordFail(Object c) {
		// Dungeon.fail often reports the attacker; keep the more specific damage source from Hero.die
		if (cause == null || classify(c) != Kind.BASIC) cause = c;
	}

	public static boolean wantsScene() {
		return cause != null || forced != null;
	}

	// ---------------------------------------------------------------- classification

	private static boolean has(ArrayList<String> names, String... keys) {
		for (String n : names) for (String k : keys) if (n.equals(k)) return true;
		return false;
	}

	public static Kind classify(Object c) {
		if (forced != null) return forced;
		if (c == null) return Kind.BASIC;
		ArrayList<String> names = new ArrayList<>();
		Class<?> k = c instanceof Class ? (Class<?>) c : c.getClass();
		for (Class<?> x = k; x != null && x != Object.class; x = x.getSuperclass()) {
			names.add(x.getSimpleName());
			if (x.getEnclosingClass() != null) names.add(x.getEnclosingClass().getSimpleName());
		}
		if (has(names, "Chasm")) return Kind.FALL;
		if (has(names, "Hunger")) return Kind.HUNGER;
		if (has(names, "Burning", "Fire", "WandOfFireblast", "Blazing", "InfernalBrew", "PotionOfDragonsBreath",
				"Firebomb", "FireTrap", "BurningTrap")) return Kind.FIRE;
		if (has(names, "WandOfFrost", "Freezing", "Frost", "FrostTrap", "BlizzardBrew", "PotionOfSnapFreeze",
				"FrostBomb", "Chill")) return Kind.FROST;
		if (has(names, "Electricity", "LightningTrap", "ShockingTrap", "Shocking", "WandOfLightning", "LightningBolt",
				"ShockingBrew", "StormCloud")) return Kind.ELECTRIC;
		if (has(names, "DeathGaze", "Eye", "DisintegrationTrap", "WandOfDisintegration", "GrimTrap", "Grim",
				"DarkBolt")) return Kind.DEATH_RAY;
		if (has(names, "ToxicGas", "ToxicTrap")) return Kind.TOXIC;
		if (has(names, "Poison", "PoisonDartTrap")) return Kind.POISON;
		if (has(names, "Ooze")) return Kind.OOZE;
		if (has(names, "Corrosion", "CorrosiveGas", "CorrosionTrap")) return Kind.CORROSION;
		if (has(names, "Bomb", "ExplosiveTrap")) return Kind.BOMB;
		return Kind.BASIC;
	}

	/** Called by GameScene.gameOver. Returns true if a scene was started; it calls onDone when finished. */
	public static boolean play(Scene scene, Callback onDone) {
		Kind kind = classify(cause);
		boolean play = wantsScene() && Dungeon.hero != null && Dungeon.hero.sprite != null
				&& Dungeon.hero.sprite.parent != null;
		cause = null;
		forced = null;
		if (!play) return false;
		CharSprite s = Dungeon.hero.sprite;
		DeathScene d;
		switch (kind) {
			case FIRE:      d = new FireDeath(s, onDone); break;
			case POISON:    d = new PoisonDeath(s, onDone, false); break;
			case TOXIC:     d = new PoisonDeath(s, onDone, true); break;
			case CORROSION: d = new MeltDeath(s, onDone, false); break;
			case OOZE:      d = new MeltDeath(s, onDone, true); break;
			case ELECTRIC:  d = new ShockDeath(s, onDone, false); break;
			case DEATH_RAY: d = new ShockDeath(s, onDone, true); break;
			case BOMB:      d = new BombDeath(s, onDone); break;
			case FALL:      d = new FallDeath(s, onDone); break;
			case HUNGER:    d = new HungerDeath(s, onDone); break;
			case FROST:     d = new FrostDeath(s, onDone); break;
			default:        d = new BasicDeath(s, onDone); break;
		}
		scene.add(d);
		return true;
	}

	// ---------------------------------------------------------------- shared helpers

	private static final String VIGNETTE_KEY = "seshpd_vignette";
	private static final int VIG_SIZE = 512;
	private static final float VIG_SCALE = 4f;      // texture px -> world px

	private static SmartTexture vignette() {
		boolean fresh = !TextureCache.contains(VIGNETTE_KEY);
		SmartTexture tx = TextureCache.create(VIGNETTE_KEY, VIG_SIZE, VIG_SIZE);
		if (fresh) {
			Pixmap pm = tx.bitmap;
			pm.setBlending(Pixmap.Blending.None);
			float c = VIG_SIZE / 2f;
			float clear = 13f / VIG_SCALE, dark = 70f / VIG_SCALE;   // lit floor radius / full dark radius, world px
			for (int x = 0; x < VIG_SIZE; x++) {
				for (int y = 0; y < VIG_SIZE; y++) {
					float d = (float) Math.hypot(x + 0.5f - c, (y + 0.5f - c) * 1.15f);
					float t = GameMath.gate(0f, (d - clear) / (dark - clear), 1f);
					t = t * t * (3 - 2 * t);
					pm.drawPixel(x, y, Math.round(t * 0.9f * 255)); // RGBA8888: black with alpha
				}
			}
			tx.bitmap(pm);
		}
		return tx;
	}

	static int R(int p) { return (p >>> 24) & 0xFF; }
	static int G(int p) { return (p >>> 16) & 0xFF; }
	static int B(int p) { return (p >>> 8) & 0xFF; }
	static int A(int p) { return p & 0xFF; }
	static int rgba(int r, int g, int b, int a) {
		r = Math.max(0, Math.min(255, r)); g = Math.max(0, Math.min(255, g)); b = Math.max(0, Math.min(255, b));
		return (r << 24) | (g << 16) | (b << 8) | a;
	}
	static int rgbaHex(int hex) { return (hex << 8) | 0xFF; }
	static int lerp(int p, int q, float t) {
		t = GameMath.gate(0f, t, 1f);
		return rgba(Math.round(R(p) + (R(q) - R(p)) * t), Math.round(G(p) + (G(q) - G(p)) * t),
				Math.round(B(p) + (B(q) - B(p)) * t), A(p));
	}
	static float lum(int p) { return (0.299f * R(p) + 0.587f * G(p) + 0.114f * B(p)) / 255f; }
	static boolean isOutline(int p) { return R(p) + G(p) + B(p) < 40; }
	/** Recolours a pixel into a colour family, keeping its brightness. */
	static int tintTo(int p, int hex, float t) {
		float l = 0.35f + lum(p) * 0.9f;
		int target = rgba(Math.round(((hex >> 16) & 0xFF) * l), Math.round(((hex >> 8) & 0xFF) * l),
				Math.round((hex & 0xFF) * l), A(p));
		return lerp(p, target, t);
	}
	static boolean isSkin(int p) {
		return A(p) > 0 && R(p) > 150 && R(p) >= G(p) && G(p) >= B(p) && R(p) - B(p) > 30;
	}
	static int darken(int p, float f) {
		return rgba(Math.round(R(p) * f), Math.round(G(p) * f), Math.round(B(p) * f), A(p));
	}

	/** A live, editable copy of the hero's current frame. */
	static class BodyCanvas {
		final int w, h;
		final int[] open, closed;
		final Pixmap pm;
		final SmartTexture tx;
		boolean eyesShut = false;

		BodyCanvas(CharSprite sprite) {
			SmartTexture src = (SmartTexture) sprite.texture;
			RectF f = sprite.frame();
			int left = Math.round(f.left * src.width), top = Math.round(f.top * src.height);
			w = Math.round(sprite.width);
			h = Math.round(sprite.height);
			open = new int[w * h];
			for (int x = 0; x < w; x++)
				for (int y = 0; y < h; y++)
					open[x + y * w] = src.bitmap.getPixel(left + x, top + y);
			closed = open.clone();
			// eyes: dark face pixels next to skin become shut lids
			for (int y = 2; y < Math.min(9, h); y++) {
				for (int x = 1; x < w - 1; x++) {
					int p = open[x + y * w];
					if (A(p) == 0 || R(p) + G(p) + B(p) >= 90) continue;
					int l = open[x - 1 + y * w], r = open[x + 1 + y * w];
					int skin = isSkin(l) ? l : (isSkin(r) ? r : 0);
					if (skin != 0) closed[x + y * w] = darken(skin, 0.7f);
				}
			}
			pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
			pm.setBlending(Pixmap.Blending.None);
			tx = new SmartTexture(pm);
			draw(null);
		}

		int base(int x, int y) {
			if (x < 0 || y < 0 || x >= w || y >= h) return 0;
			return (eyesShut ? closed : open)[x + y * w];
		}

		interface Shader { int at(int x, int y, int p); }

		void draw(Shader s) {
			for (int x = 0; x < w; x++) {
				for (int y = 0; y < h; y++) {
					int p = base(x, y);
					if (s != null) p = s.at(x, y, p);
					pm.drawPixel(x, y, p);
				}
			}
			tx.bitmap(pm);
		}
	}

	/** A jagged bolt made of thin light segments (lightning or death ray). */
	static class Bolt extends Group {
		private float life = 0.35f;
		Bolt(PointF from, PointF to, int color) {
			PointF prev = from;
			int segs = 5;
			for (int i = 1; i <= segs; i++) {
				float t = i / (float) segs;
				PointF next = i == segs ? to : new PointF(from.x + (to.x - from.x) * t + Random.Float(-4, 4),
						from.y + (to.y - from.y) * t);
				float dx = next.x - prev.x, dy = next.y - prev.y;
				float len = (float) Math.sqrt(dx * dx + dy * dy);
				float ang = (float) Math.toDegrees(Math.atan2(dy, dx));
				for (int glow = 1; glow >= 0; glow--) {
					ColorBlock seg = new ColorBlock(len, glow == 1 ? 3 : 1, glow == 1 ? color : 0xFFFFFFFF);
					seg.origin.set(0, seg.height / 2f);
					seg.x = prev.x;
					seg.y = prev.y - seg.height / 2f;
					seg.angle = ang;
					if (glow == 1) seg.alpha(0.5f);
					add(seg);
				}
				prev = next;
			}
		}
		@Override
		public void update() {
			super.update();
			if ((life -= Game.elapsed) <= 0) killAndErase();
			else for (Object g : members) if (g instanceof ColorBlock) ((ColorBlock) g).alpha(life / 0.35f);
		}
		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	// ---------------------------------------------------------------- base scene

	abstract static class DeathScene extends Group {

		protected final CharSprite hero;
		protected final Callback onDone;
		protected final Image vig;
		protected final BodyCanvas canvas;
		protected final Image body;
		protected final Group fx;
		private final PointerArea blocker;
		private final StyledButton btnSkip, btnMenu;
		protected final float dir;
		protected final PointF center;
		protected final float end;
		protected float time = 0;
		private boolean done = false;

		DeathScene(CharSprite hero, Callback onDone, float end) {
			this.hero = hero;
			this.onDone = onDone;
			this.end = end;
			dir = hero.flipHorizontal ? -1f : 1f;   // where the hero was facing
			center = hero.center();

			vig = new Image(vignette());
			vig.scale.set(VIG_SCALE);
			vig.x = center.x - VIG_SIZE * VIG_SCALE / 2f;
			vig.y = center.y + 4 - VIG_SIZE * VIG_SCALE / 2f;
			vig.alpha(0);
			add(vig);

			canvas = new BodyCanvas(hero);
			body = new Image(canvas.tx);
			body.x = hero.x;
			body.y = hero.y;
			body.flipHorizontal = hero.flipHorizontal;
			body.origin.set(body.width / 2f, body.height);
			add(body);
			hero.visible = false;

			fx = new Group();
			add(fx);

			blocker = new PointerArea(0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height);
			blocker.camera = PixelScene.uiCamera;
			blocker.blockLevel = PointerArea.ALWAYS_BLOCK;
			add(blocker);

			btnSkip = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "Pular", 9) {
				@Override
				protected void onClick() { finish(); }
			};
			btnSkip.icon(Icons.get(Icons.ARROW));
			btnMenu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "Menu", 9) {
				@Override
				protected void onClick() { GameScene.show(new WndGame()); }
			};
			btnMenu.icon(Icons.get(Icons.PREFS));
			for (StyledButton b : new StyledButton[]{btnSkip, btnMenu}) {
				b.camera = PixelScene.uiCamera;
				b.setSize(Math.max(60, b.reqWidth()), 20);
				add(b);
			}
			float y = PixelScene.uiCamera.height - 30;
			float total = btnSkip.width() + btnMenu.width() + 4;
			btnSkip.setPos(PixelScene.align(PixelScene.uiCamera, (PixelScene.uiCamera.width - total) / 2f), y);
			btnMenu.setPos(btnSkip.right() + 4, y);
		}

		static float ease(float t) {
			t = GameMath.gate(0f, t, 1f);
			return t * t * (3 - 2 * t);
		}

		static float phase(float t, float a, float b) {
			return ease((t - a) / (b - a));
		}

		/** Emitter placed over the body, added to the effects layer. */
		protected Emitter emitter() {
			Emitter e = new Emitter();
			e.pos(body.x + 2, body.y + 2, body.width - 4, body.height - 4);
			fx.add(e);
			return e;
		}

		/** Turns the body's pixels into flying particles; filter decides which pixels (null = all). */
		protected void shatter(BodyCanvas.Shader colour, PixelFilter filter, float spread, float lift, float gravity,
		                       float windX, float minLife, float maxLife) {
			for (int x = 0; x < canvas.w; x++) {
				for (int y = 0; y < canvas.h; y++) {
					int p = canvas.base(x, y);
					if (A(p) == 0) continue;
					if (filter != null && !filter.keep(x, y)) continue;
					if (colour != null) p = colour.at(x, y, p);
					PixelParticle part = new PixelParticle.Shrinking();
					int fx0 = body.flipHorizontal ? canvas.w - 1 - x : x;
					float px = body.x + fx0 + 0.5f, py = body.y + y + 0.5f;
					int argb = (A(p) << 24) | (R(p) << 16) | (G(p) << 8) | B(p);
					part.reset(px, py, argb, 1.5f, Random.Float(minLife, maxLife));
					float ang = (float) Math.atan2(py - (body.y + canvas.h / 2f), px - (body.x + canvas.w / 2f));
					float sp = Random.Float(0.4f, 1f) * spread;
					part.speed.set((float) Math.cos(ang) * sp + windX * Random.Float(0.6f, 1.2f),
							(float) Math.sin(ang) * sp - lift * Random.Float(0.5f, 1f));
					part.acc.set(windX * 0.3f, gravity);
					fx.add(part);
				}
			}
		}

		interface PixelFilter { boolean keep(int x, int y); }

		/** Kneel, close the eyes and fall (towards facing direction * sign). */
		protected void kneelAndFall(float t, float k0, float k1, float eyes, float f0, float f1, float sign) {
			float kneel = phase(t, k0, k1);
			float fall = phase(t, f0, f1);
			body.scale.y = 1f - 0.25f * kneel + 0.15f * fall;
			body.angle = sign * dir * 80f * fall;
			body.x = hero.x + sign * dir * 2f * fall;
			if (!canvas.eyesShut && t >= eyes) {
				canvas.eyesShut = true;
				redraw(t);
			}
		}

		/** Redraws the body with the scene's current colours. */
		protected void redraw(float t) { canvas.draw(null); }

		protected abstract void pose(float t);

		@Override
		public void update() {
			super.update();
			if (done) return;
			float last = time;
			time += Game.elapsed;
			vig.alpha(ease(time / 0.7f));
			pose(time);
			events(last, time);
			if (time >= end) finish();
		}

		/** One-off things that happen at given moments (between last and now). */
		protected void events(float last, float now) {}

		protected static boolean crossed(float last, float now, float at) {
			return last < at && now >= at;
		}

		private void finish() {
			if (done) return;
			done = true;
			float last = time;
			time = end;
			pose(end);
			events(last, end);
			blocker.destroy();
			remove(blocker);
			btnSkip.destroy();
			remove(btnSkip);
			btnMenu.destroy();
			remove(btnMenu);
			onDone.call();
		}
	}

	// ---------------------------------------------------------------- the scenes

	/** Killed by an enemy: drops to the knees, eyes close, falls forward. */
	static class BasicDeath extends DeathScene {
		BasicDeath(CharSprite s, Callback d) { super(s, d, 2.4f); }
		@Override
		protected void pose(float t) { kneelAndFall(t, 0.25f, 0.55f, 0.6f, 0.85f, 1.3f, 1f); }
	}

	/** Burns from the feet up like a match, turns to charcoal, then the ashes are blown away. */
	static class FireDeath extends DeathScene {
		private final float wind = Random.Int(2) == 0 ? -1f : 1f;
		private Emitter flames, smoke;
		FireDeath(CharSprite s, Callback d) { super(s, d, 3.4f); }

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.2f)) {
				flames = emitter();
				flames.pour(FlameParticle.FACTORY, 0.03f);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
			}
			if (crossed(last, now, 1.5f)) {
				if (flames != null) flames.on = false;
				smoke = emitter();
				smoke.pour(SmokeParticle.FACTORY, 0.08f);
			}
			if (crossed(last, now, 1.95f)) {
				if (smoke != null) smoke.on = false;
				shatter((x, y, p) -> {
					int[] ash = {0x2a2626, 0x4a4444, 0x6e6666, 0x1a1414};
					return rgbaHex(ash[Random.Int(ash.length)]);
				}, null, 8f, 6f, -4f, wind * 38f, 0.9f, 1.8f);
				body.visible = false;
			}
		}

		@Override
		protected void pose(float t) {
			if (t > 1.95f) return;
			float front = canvas.h + 2 - (canvas.h + 5) * phase(t, 0.2f, 1.5f);   // burning line moving up
			canvas.draw((x, y, p) -> {
				if (A(p) == 0) return p;
				if (y > front + 2) {          // already burnt: charcoal
					int[] coal = {0x141010, 0x221a18, 0x2e2422};
					return isOutline(p) ? p : rgbaHex(coal[(x * 3 + y) % coal.length]);
				} else if (y >= front - 1) {  // the flame line
					int[] fire = {0xffef6a, 0xffb02e, 0xff5a1a};
					return rgbaHex(fire[Random.Int(fire.length)]);
				}
				return p;
			});
			body.x = hero.x + (t < 1.5f ? Random.Float(-0.5f, 0.5f) : 0);
		}
	}

	/** Poison: kneels, turns purple, falls on the back with the eyes shut. Toxic gas: same, face turns green. */
	static class PoisonDeath extends DeathScene {
		private final boolean gas;
		private Emitter bubbles;
		PoisonDeath(CharSprite s, Callback d, boolean gas) { super(s, d, 3.0f); this.gas = gas; }

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.1f)) {
				bubbles = emitter();
				if (gas) {
					bubbles.burst(Speck.factory(Speck.TOXIC), 2);          // just a whiff, so the face stays visible
					Sample.INSTANCE.play(Assets.Sounds.GAS);
				} else bubbles.pour(PoisonParticle.SPLASH, 0.1f);
			}
			if (gas && crossed(last, now, 0.6f) && bubbles != null) bubbles.burst(Speck.factory(Speck.TOXIC), 1);
			if (crossed(last, now, 1.6f) && bubbles != null) bubbles.on = false;
		}

		@Override
		protected void redraw(float t) { tint(t); }

		private void tint(float t) {
			float k = phase(t, 0.1f, 1.2f);
			canvas.draw((x, y, p) -> {
				if (A(p) == 0 || isOutline(p)) return p;
				if (gas) {
					float grad = 1f - (y / (float) canvas.h) * 0.85f;     // strongest on the face
					return tintTo(p, 0x4cc23a, k * grad);
				}
				return tintTo(p, 0x9a4fd0, k * 0.75f);
			});
		}

		@Override
		protected void pose(float t) {
			tint(t);
			// falls backwards (onto the back), hands to the chest
			kneelAndFall(t, 0.4f, 0.8f, 0.9f, 1.2f, 1.7f, -1f);
		}
	}

	/** Corrosion melts the hero from the head down; the Goo's ooze does the same in black goo. */
	static class MeltDeath extends DeathScene {
		private final boolean ooze;
		private final float[] speed;
		private final Group puddle = new Group();
		private final ColorBlock[] pool = new ColorBlock[2];
		private float dripTimer = 0;
		private Emitter drips;
		MeltDeath(CharSprite s, Callback d, boolean ooze) {
			super(s, d, 3.1f);
			this.ooze = ooze;
			speed = new float[canvas.w];
			for (int i = 0; i < speed.length; i++) speed[i] = Random.Float(0.75f, 1.25f);
			addToBack(puddle);
			bringToFront(body);
			bringToFront(fx);
		}

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.2f)) {
				if (!ooze) {
					drips = emitter();
					drips.pour(CorrosionParticle.SPLASH, 0.12f);
				}
			}
			if (crossed(last, now, 2.2f) && drips != null) drips.on = false;
		}

		@Override
		protected void pose(float t) {
			final float tint = phase(t, 0.15f, 0.9f);
			final float melt = phase(t, 0.5f, 2.3f);
			// black goo dripping off the body
			if (ooze && t > 0.2f && t < 2.2f && (dripTimer -= Game.elapsed) <= 0) {
				dripTimer = 0.07f;
				PixelParticle d = new PixelParticle();
				d.reset(body.x + Random.Float(2, body.width - 2), body.y + body.height * Random.Float(0.2f + melt * 0.6f, 0.95f),
						Random.Int(2) == 0 ? 0x111111 : 0x2e2e2e, Random.Float(1f, 2f), Random.Float(0.4f, 0.8f));
				d.speed.set(0, Random.Float(4, 10));
				d.acc.set(0, 30);
				fx.add(d);
			}
			final int colour = ooze ? 0x1a1a1a : 0xb4c034;
			final int h = canvas.h;
			canvas.draw((x, y, p) -> {
				int fx0 = x;
				float drop = melt * h * speed[fx0];
				int pool = Math.round(melt * 3f);
				if (y >= h - pool) {                          // the pool at the feet
					int[] goo = ooze ? new int[]{0x0e0e0e, 0x2a2a2a, 0x3c3c3c} : new int[]{0x6e7a14, 0x96a424, 0xc8d44a};
					return rgbaHex(goo[(x + y) % goo.length]);
				}
				int src = canvas.base(x, Math.round(y - drop));
				if (A(src) == 0 || y - drop < 0) return 0;
				float k = GameMath.gate(0f, tint * 1.6f - (Math.round(y - drop) / (float) h) * 0.6f, 1f);
				return isOutline(src) ? src : tintTo(src, colour, ooze ? k * 0.9f : k * 0.7f);
			});
			// the puddle spreads past the body
			float wpx = 6 + 16 * melt;
			if (pool[0] == null) {
				pool[0] = new ColorBlock(1, 2, ooze ? 0xFF111111 : 0xFF6E7A14);
				pool[1] = new ColorBlock(1, 1, ooze ? 0xFF3A3A3A : 0xFFC8D44A);
				puddle.add(pool[0]);
				puddle.add(pool[1]);
			}
			for (int i = 0; i < 2; i++) {
				pool[i].size(Math.max(1, wpx - i * 5), i == 0 ? 2 : 1);
				pool[i].x = center.x - pool[i].width() / 2f;
				pool[i].y = hero.y + hero.height - 2 + i * 0.5f;
				pool[i].visible = melt > 0.05f;
			}
		}
	}

	/** Lightning strikes, the hero explodes from the inside (no gore); the death ray does it in purple. */
	static class ShockDeath extends DeathScene {
		private final boolean ray;
		private float flash = 0;
		ShockDeath(CharSprite s, Callback d, boolean ray) { super(s, d, 2.6f); this.ray = ray; }

		private void strike() {
			PointF to = new PointF(center.x + Random.Float(-2, 2), center.y);
			PointF from = new PointF(to.x + Random.Float(-10, 10), to.y - 70);
			fx.add(new Bolt(from, to, ray ? 0xFFB050FF : 0xFF8AD8FF));
			Emitter e = emitter();
			e.burst(ray ? PurpleParticle.BURST : SparkParticle.FACTORY, 8);
			flash = 1f;
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			GameScene.flash(ray ? 0x30A040FF : 0x30FFFFFF);
		}

		@Override
		protected void events(float last, float now) {
			for (float at : new float[]{0.15f, 0.45f, 0.75f}) if (crossed(last, now, at)) strike();
			if (crossed(last, now, 1.05f)) {
				final int glow = ray ? 0xc070ff : 0xbfe8ff;
				shatter((x, y, p) -> lerp(p, rgbaHex(glow), 0.45f), null, 70f, 30f, 120f, 0, 0.5f, 1.0f);
				Emitter e = emitter();
				e.burst(ray ? PurpleParticle.BURST : SparkParticle.FACTORY, 16);
				body.visible = false;
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
			}
		}

		@Override
		protected void pose(float t) {
			if (!body.visible) return;
			flash = Math.max(0, flash - Game.elapsed * 4f);
			final float f = flash, charge = phase(t, 0.1f, 1.0f);
			final int glow = ray ? 0xc070ff : 0xdff4ff;
			canvas.draw((x, y, p) -> A(p) == 0 ? p : lerp(p, rgbaHex(glow), Math.max(f, charge * 0.35f)));
			body.x = hero.x + Random.Float(-1, 1) * charge;
		}
	}

	/** One side of the hero explodes; what is left is thrown off screen. */
	static class BombDeath extends DeathScene {
		private final float side = Random.Int(2) == 0 ? -1f : 1f;   // which side blows up (screen side)
		private boolean thrown = false;
		BombDeath(CharSprite s, Callback d) { super(s, d, 2.4f); }

		private boolean onBlownSide(int x) {
			int sx = body.flipHorizontal ? canvas.w - 1 - x : x;      // screen-space column
			return side > 0 ? sx >= canvas.w / 2 : sx < canvas.w / 2;
		}

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.2f)) {
				Emitter e = new Emitter();
				e.pos(center.x + side * 4 - 3, center.y - 3, 6, 6);
				fx.add(e);
				e.burst(BlastParticle.FACTORY, 20);
				Emitter s = new Emitter();
				s.pos(center.x + side * 4 - 4, center.y - 4, 8, 8);
				fx.add(s);
				s.burst(SmokeParticle.FACTORY, 6);
				shatter(null, (x, y) -> onBlownSide(x), 60f, 25f, 140f, side * 40f, 0.5f, 1.0f);
				canvas.draw((x, y, p) -> onBlownSide(x) ? 0 : p);
				PixelScene.shake(3, 0.4f);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				// the other half flies off the other way, spinning
				thrown = true;
				body.origin.set(body.width / 2f, body.height / 2f);
				body.y -= body.height / 2f - 0;
				body.speed.set(-side * 150f, -110f);
				body.acc.set(0, 320f);
				body.angularSpeed = -side * 720f;
			}
		}

		@Override
		protected void pose(float t) { /* motion handled by speed/acc once thrown */ }
	}

	/** Fell to death: no body, only blood and the equipment on the floor. */
	static class FallDeath extends DeathScene {
		FallDeath(CharSprite s, Callback d) {
			super(s, d, 2.2f);
			body.visible = false;
		}

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.05f)) {
				PixelScene.shake(2, 0.3f);
				Sample.INSTANCE.play(Assets.Sounds.FALLING, 0.6f);
				// blood on the floor
				int[] reds = {0xFF7A0A0A, 0xFFA01414, 0xFF5A0606};
				for (int i = 0; i < 14; i++) {
					ColorBlock b = new ColorBlock(Random.Int(1, 4), Random.Int(1, 3), reds[Random.Int(reds.length)]);
					b.x = center.x + Random.Float(-7, 6);
					b.y = hero.y + hero.height - Random.Float(1, 6);
					addToBack(b);
					bringToFront(fx);
				}
				Emitter e = emitter();
				e.burst(BloodParticle.BURST, 10);
				// the equipment lies where the hero landed
				Hero h = Dungeon.hero;
				Item[] gear = {h.belongings.weapon(), h.belongings.armor(), h.belongings.artifact(),
						h.belongings.misc(), h.belongings.ring()};
				float[][] spots = {{-8, -1}, {4, 1}, {-3, -7}, {7, -6}, {-1, 4}};
				int n = 0;
				for (Item it : gear) {
					if (it == null) continue;
					ItemSprite spr = new ItemSprite(it);
					spr.x = center.x - 8 + spots[n][0];
					spr.y = center.y - 8 + spots[n][1];
					fx.add(spr);
					n++;
				}
			}
		}

		@Override
		protected void pose(float t) { }
	}

	/** Starvation: a ration lies just ahead; the hero collapses, crawls for it and never reaches it. */
	static class HungerDeath extends DeathScene {
		private final ItemSprite ration;
		HungerDeath(CharSprite s, Callback d) {
			super(s, d, 3.6f);
			ration = new ItemSprite(new Food());
			ration.x = center.x - 8 + dir * 26;   // just out of reach of the crawling hand
			ration.y = hero.y + hero.height - 14;
			fx.add(ration);
		}

		@Override
		protected void pose(float t) {
			float kneel = phase(t, 0.3f, 0.6f);
			float fall = phase(t, 0.8f, 1.2f);
			body.scale.y = 1f - 0.25f * kneel + 0.15f * fall;
			body.angle = dir * 80f * fall;
			// three lurches towards the food, each a little shorter
			float crawl = 0, bob = 0;
			float[] starts = {1.4f, 1.9f, 2.4f};
			float[] lengths = {2.0f, 1.5f, 1.0f};
			for (int i = 0; i < 3; i++) {
				float p = phase(t, starts[i], starts[i] + 0.35f);
				crawl += lengths[i] * p;
				if (p > 0 && p < 1) bob = (float) Math.sin(p * Math.PI);
			}
			body.x = hero.x + dir * (2f * fall + crawl);
			body.y = hero.y - bob;
			if (!canvas.eyesShut && t >= 3.0f) {
				canvas.eyesShut = true;
				canvas.draw(null);
			}
		}
	}

	/** Freezes from the feet up and stays still inside a block of ice. */
	static class FrostDeath extends DeathScene {
		private Emitter snow;
		private final Group ice = new Group();
		FrostDeath(CharSprite s, Callback d) {
			super(s, d, 2.8f);
			add(ice);
			bringToFront(fx);
		}

		@Override
		protected void events(float last, float now) {
			if (crossed(last, now, 0.1f)) {
				snow = emitter();
				snow.pour(SnowParticle.FACTORY, 0.06f);
			}
			if (crossed(last, now, 1.3f)) {
				if (snow != null) snow.on = false;
				Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.5f);
				float w = body.width + 4, h = body.height + 3;
				ColorBlock block = new ColorBlock(w, h, 0xFF9AD6FF);
				block.x = body.x - 2;
				block.y = body.y - 2;
				block.alpha(0.35f);
				ice.add(block);
				ColorBlock top = new ColorBlock(w, 1, 0xFFE8F8FF);
				top.x = block.x;
				top.y = block.y;
				top.alpha(0.8f);
				ice.add(top);
				ColorBlock shine = new ColorBlock(1, 4, 0xFFFFFFFF);
				shine.x = block.x + 2;
				shine.y = block.y + 2;
				shine.alpha(0.7f);
				ice.add(shine);
			}
		}

		@Override
		protected void pose(float t) {
			final float front = canvas.h - (canvas.h + 2) * phase(t, 0.1f, 1.2f);   // ice line moving up
			canvas.draw((x, y, p) -> {
				if (A(p) == 0 || y < front) return p;
				return lerp(tintTo(p, 0x8fd0ff, 0.75f), rgbaHex(0xe8f8ff), 0.15f);
			});
		}
	}
}
