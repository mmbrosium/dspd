package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;

/**
 * 978: the hero's farewell when leaving the dungeon with the Amulet, one per subclass.
 * Pilot: the Duelist Monk tears off her rosary, holds it out, lets it drop on the doorstep and walks away.
 */
public class ExitScene extends PixelScene {

	/** true when opened from the editor: goes back to the game instead of the rankings */
	public static boolean preview = false;

	public static boolean has(HeroSubClass sub) { return sub == HeroSubClass.MONK; }

	public static boolean hasFor() {
		return Dungeon.hero != null && has(Dungeon.hero.subClass);
	}

	static final int PW = 76, PH = 122;
	static final int IDLE_ROSARY = 0, GRAB = 1, HOLD = 2, RELEASE = 3, IDLE = 4;

	Image bg, hero, rosary;
	TextureFilm poses, beads;
	float t = 0, s = 1, groundY, handX, handY;
	float rvx, rvy; int bounces = 0; boolean rosaryFree = false, done = false;
	float walkT = 0;
	int step = 0;

	@Override
	public void create() {
		super.create();
		int w = Camera.main.width, h = Camera.main.height;

		bg = new Image("splashes/dspd/exit_bg.jpg");
		float sc = Math.max(w / bg.width, h / bg.height);
		bg.scale.set(sc);
		bg.x = (w - bg.width()) / 2f;
		bg.y = (h - bg.height()) / 2f;
		add(bg);

		s = Math.max(1, (int) (h * 0.42f / PH));
		groundY = bg.y + bg.height() * 0.88f;

		hero = new Image("sprites/seshpd_exit_monk.png");
		poses = new TextureFilm(hero.texture, PW, PH);
		hero.frame(poses.get(IDLE_ROSARY));
		hero.scale.set(s);
		hero.x = (int) (bg.x + bg.width() * 0.5f - PW * s / 2f);
		hero.y = (int) (groundY - PH * s);
		add(hero);

		rosary = new Image("sprites/seshpd_exit_rosary.png");
		beads = new TextureFilm(rosary.texture, 16, 16);
		rosary.frame(beads.get(0));
		rosary.scale.set(s);
		rosary.visible = false;
		add(rosary);

		add(new FilmFx(bg));

		PointerArea skip = new PointerArea(0, 0, w, h) {
			@Override
			protected void onClick(com.watabou.input.PointerEvent event) {
				if (t > 1f) finish();
			}
		};
		add(skip);

		fadeIn();
	}

	@Override
	public void update() {
		super.update();
		if (done) return;
		float dt = Game.elapsed;
		t += dt;

		if (step == 0 && t > 2.0f) { step = 1; hero.frame(poses.get(GRAB)); }
		if (step == 1 && t > 2.8f) {   // rips it off the neck
			step = 2; hero.frame(poses.get(HOLD));
			Sample.INSTANCE.play(Assets.Sounds.CHAINS, 0.5f, 1.4f);
			burst(hero.x + 34 * s, hero.y + 24 * s, Speck.LIGHT, 4);
		}
		if (step == 2 && t > 4.6f) {   // ...and lets it go
			step = 3; hero.frame(poses.get(RELEASE));
			handX = hero.x + 45 * s; handY = hero.y + 27 * s;
			rosary.x = handX; rosary.y = handY; rosary.visible = true;
			rvx = 4 * s; rvy = 0; rosaryFree = true;
		}
		if (step == 3 && t > 5.4f) { step = 4; hero.frame(poses.get(IDLE)); }
		if (step == 4 && t > 6.6f) { step = 5; }   // turns and walks away
		if (step == 5) {
			walkT += dt;
			hero.x += 24 * s * dt;
			hero.y = (int) (groundY - PH * s) - (((int) (walkT * 4)) % 2 == 0 ? 0 : s);
			if (hero.x > Camera.main.width - PW * s * 0.9f) hero.alpha(Math.max(0, hero.alpha() - dt * 1.2f));
			if (hero.alpha() <= 0 || hero.x > Camera.main.width) { step = 6; t = 0; }
		}
		if (step == 6 && t > 0.6f) { step = 7; burst(rosary.x + 10 * s, rosary.y + 12 * s, Speck.DISCOVER, 1); }
		if (step == 7 && t > 3.2f) finish();

		if (rosaryFree) {
			rvy += 520 * s * dt;
			rosary.x += rvx * dt; rosary.y += rvy * dt;
			if (bounces == 0) rosary.frame(beads.get(((int) (t * 12)) % 3));
			float floor = groundY - 14 * s;
			if (rosary.y >= floor) {
				rosary.y = floor;
				if (bounces == 0) {
					bounces = 1; rvy = -rvy * 0.28f; rvx *= 0.5f;
					rosary.frame(beads.get(3));
					Sample.INSTANCE.play(Assets.Sounds.BONES, 0.7f, 1.3f);
					burst(rosary.x + 8 * s, floor + 14 * s, Speck.DUST, 5);
					PixelScene.shake(0.6f, 0.15f);
				} else {
					rosaryFree = false;
					Sample.INSTANCE.play(Assets.Sounds.BONES, 0.35f, 1.6f);
				}
			}
		}
	}

	void burst(float x, float y, int type, int n) {
		for (int i = 0; i < n; i++) {
			Speck sp = (Speck) recycle(Speck.class);
			sp.reset(i, x, y, type);
			add(sp);
		}
	}

	void finish() {
		if (done) return;
		done = true;
		if (preview) {
			preview = false;
			Game.switchScene(GameScene.class);
		} else {
			Music.INSTANCE.playTracks(new String[]{Assets.Music.THEME_2, Assets.Music.THEME_1}, new float[]{1, 1}, false);
			Game.switchScene(RankingsScene.class);
		}
	}

	@Override
	protected void onBackPressed() { finish(); }
}
