package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/** 976: an old film / VHS feel over DSPD's pictures only (loading and boss screens):
 *  a light flicker, a soft band rolling down and, now and then, a quick tracking glitch line. */
public class FilmFx extends Group {

	private final Image pic;
	private final ColorBlock flicker, band, glitch;
	private float tick = 0, bandY = 0, glitchLife = 0;

	public FilmFx(Image pic) {
		this.pic = pic;
		flicker = new ColorBlock(1, 1, 0xFF000000);
		band = new ColorBlock(1, 1, 0xFFFFF4E0);
		glitch = new ColorBlock(1, 1, 0xFFFFFFFF);
		add(flicker); add(band); add(glitch);
		glitch.visible = false;
		bandY = Random.Float();
		layout();
	}

	private void layout() {
		float w = pic.width(), h = pic.height();
		flicker.x = pic.x; flicker.y = pic.y; flicker.size(w, h);
		band.x = pic.x; band.size(w, Math.max(2, h * 0.07f));
		glitch.x = pic.x; glitch.size(w, Math.max(1, h * 0.006f));
	}

	@Override
	public void update() {
		super.update();
		layout();
		float h = pic.height();
		tick -= Game.elapsed;
		if (tick <= 0) {   // the projector's flicker
			tick = Random.Float(0.05f, 0.12f);
			flicker.alpha(Random.Float(0f, 0.07f));
		}
		bandY += Game.elapsed / 6f;   // one pass every 6 s
		if (bandY > 1.1f) bandY = -0.1f;
		band.y = pic.y + bandY * h;
		band.alpha(0.045f);
		if (glitchLife > 0) {
			glitchLife -= Game.elapsed;
			if (glitchLife <= 0) glitch.visible = false;
		} else if (Random.Float() < Game.elapsed * 0.35f) {   // about once every 3 s
			glitchLife = Random.Float(0.04f, 0.10f);
			glitch.visible = true;
			glitch.y = pic.y + Random.Float(0.1f, 0.95f) * h;
			glitch.alpha(Random.Float(0.10f, 0.22f));
		}
	}
}
