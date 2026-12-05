/*
 * seshpd 958 - phone mode on PC: the window stands up with a phone's shape (9:19.5), 85% of the monitor's height,
 * so the game lays itself out exactly like on a phone. Turning it off brings back the previous window size.
 * (Fullscreen is turned off while it is on.)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.noosa.Game;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Point;

public class PhoneMode {

	private static final String KEY = "seshpd_phone_mode";
	private static final String KEY_W = "seshpd_phone_prev_w", KEY_H = "seshpd_phone_prev_h";

	public static boolean on() {
		return GameSettings.getBoolean(KEY, false);
	}

	public static void set(boolean value) {
		if (value == on()) return;
		if (value) {
			Point p = SPDSettings.windowResolution();
			GameSettings.put(KEY_W, p.x);
			GameSettings.put(KEY_H, p.y);
		}
		GameSettings.put(KEY, value);
		if (SPDSettings.fullscreen()) SPDSettings.fullscreen(false);
		Gdx.app.postRunnable(new Runnable() {
			@Override
			public void run() {
				int w, h;
				if (on()) {
					Graphics.DisplayMode mode = Gdx.graphics.getDisplayMode();
					h = Math.round(mode.height * 0.85f);
					w = Math.round(h * 9 / 19.5f);
				} else {
					w = GameSettings.getInt(KEY_W, 1280);
					h = GameSettings.getInt(KEY_H, 720);
					if (w < 400 || h < 300) { w = 1280; h = 720; }
				}
				Gdx.graphics.setWindowedMode(w, h);
				SPDSettings.windowResolution(new Point(w, h));
			}
		});
	}
}
