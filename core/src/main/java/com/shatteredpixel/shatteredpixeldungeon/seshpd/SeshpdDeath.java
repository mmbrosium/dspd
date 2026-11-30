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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/**
 * Short death scenes played before the "game over" banner.
 * For now: the basic death (killed by an enemy's attack). The hero drops to the knees,
 * closes the eyes and falls forward, while everything around fades into a vignette that
 * leaves only the floor under the hero lit. Input is blocked except for Skip / Menu.
 */
public class SeshpdDeath {

	/** What killed the hero, recorded by Hero.die. */
	public static Object cause;

	/** True when the current death has a scene (so the hero sprite must not turn into bones). */
	public static boolean wantsScene() {
		return cause instanceof Char && !(cause instanceof Hero);
	}

	/** Called by GameScene.gameOver. Returns true if a scene was started; it calls onDone when finished. */
	public static boolean play(Scene scene, Callback onDone) {
		boolean play = wantsScene() && Dungeon.hero != null && Dungeon.hero.sprite != null
				&& Dungeon.hero.sprite.parent != null;
		cause = null;
		if (!play) return false;
		scene.add(new BasicDeath(Dungeon.hero.sprite, onDone));
		return true;
	}

	// ---------------------------------------------------------------------------------------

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
					int a = Math.round(t * 0.9f * 255);
					pm.drawPixel(x, y, a); // RGBA8888: black with alpha a
				}
			}
			tx.bitmap(pm);
		}
		return tx;
	}

	/** Copies the sprite's current frame into its own texture; optionally closes the eyes. */
	private static SmartTexture frameCopy(CharSprite sprite, boolean closeEyes) {
		SmartTexture src = (SmartTexture) sprite.texture;
		RectF f = sprite.frame();
		int left = Math.round(f.left * src.width), top = Math.round(f.top * src.height);
		int w = Math.round(sprite.width), h = Math.round(sprite.height);
		Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		pm.setBlending(Pixmap.Blending.None);
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				pm.drawPixel(x, y, src.bitmap.getPixel(left + x, top + y));
			}
		}
		if (closeEyes) {
			// eyes are the dark pixels in the face that sit next to skin; paint them as shut lids
			for (int y = 2; y < Math.min(9, h); y++) {
				for (int x = 1; x < w - 1; x++) {
					int p = pm.getPixel(x, y);
					if ((p & 0xFF) == 0 || !isDark(p)) continue;
					int l = pm.getPixel(x - 1, y), r = pm.getPixel(x + 1, y);
					int skin = isSkin(l) ? l : (isSkin(r) ? r : 0);
					if (skin != 0) pm.drawPixel(x, y, darken(skin));
				}
			}
		}
		return new SmartTexture(pm);
	}

	private static int R(int p) { return (p >>> 24) & 0xFF; }
	private static int G(int p) { return (p >>> 16) & 0xFF; }
	private static int B(int p) { return (p >>> 8) & 0xFF; }
	private static boolean isDark(int p) { return R(p) + G(p) + B(p) < 90; }
	private static boolean isSkin(int p) {
		return (p & 0xFF) > 0 && R(p) > 150 && R(p) >= G(p) && G(p) >= B(p) && R(p) - B(p) > 30;
	}
	private static int darken(int p) {
		int r = R(p) * 7 / 10, g = G(p) * 7 / 10, b = B(p) * 7 / 10;
		return (r << 24) | (g << 16) | (b << 8) | 0xFF;
	}

	// ---------------------------------------------------------------------------------------

	private static class BasicDeath extends Group {

		private static final float KNEEL_START = 0.25f, KNEEL_END = 0.55f;
		private static final float EYES = 0.6f;
		private static final float FALL_START = 0.85f, FALL_END = 1.3f;
		private static final float END = 2.4f;

		private final CharSprite hero;
		private final Callback onDone;
		private final Image vig;
		private final Image body;
		private final SmartTexture closedEyes;
		private final PointerArea blocker;
		private final StyledButton btnSkip, btnMenu;
		private final float dir;
		private float time = 0;
		private boolean done = false, eyesShut = false;

		BasicDeath(CharSprite hero, Callback onDone) {
			this.hero = hero;
			this.onDone = onDone;
			dir = hero.flipHorizontal ? -1f : 1f;   // fall towards where the hero was facing

			PointF c = hero.center();
			vig = new Image(vignette());
			vig.scale.set(VIG_SCALE);
			vig.x = c.x - VIG_SIZE * VIG_SCALE / 2f;
			vig.y = c.y + 4 - VIG_SIZE * VIG_SCALE / 2f;   // centre a bit low, on the floor under the hero
			vig.alpha(0);
			add(vig);

			body = new Image(frameCopy(hero, false));
			closedEyes = frameCopy(hero, true);
			body.x = hero.x;
			body.y = hero.y;
			body.flipHorizontal = hero.flipHorizontal;
			body.origin.set(body.width / 2f, body.height);
			add(body);
			hero.visible = false;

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

		private static float ease(float t) {
			t = GameMath.gate(0f, t, 1f);
			return t * t * (3 - 2 * t);
		}

		private void pose(float t) {
			vig.alpha(ease(t / 0.7f));

			float kneel = ease((t - KNEEL_START) / (KNEEL_END - KNEEL_START));
			float fall = ease((t - FALL_START) / (FALL_END - FALL_START));

			// drop to the knees: squash from the feet up, then fall forward around the knees
			body.scale.y = 1f - 0.25f * kneel + 0.15f * fall;
			body.angle = dir * 80f * fall;
			body.x = hero.x + dir * 2f * fall;

			if (!eyesShut && t >= EYES) {
				eyesShut = true;
				body.texture(closedEyes);
			}
		}

		@Override
		public void update() {
			super.update();
			if (done) return;
			time += Game.elapsed;
			pose(time);
			if (time >= END) finish();
		}

		private void finish() {
			if (done) return;
			done = true;
			pose(END);
			blocker.destroy();
			remove(blocker);
			btnSkip.destroy();
			remove(btnSkip);
			btnMenu.destroy();
			remove(btnMenu);
			onDone.call();
		}
	}
}
