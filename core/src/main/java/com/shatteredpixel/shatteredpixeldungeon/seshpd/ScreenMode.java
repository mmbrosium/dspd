/*
 * seshpd 974 - PC screen modes, one button that steps through them:
 * full screen (default) -> full screen in a window (borderless) -> free window with ready sizes -> phone shape -> again.
 * The free window can still be dragged to any size.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Point;

public class ScreenMode {

	private static final String KEY = "dspd_screen_mode";

	public static final int FULL = 0, BORDERLESS = 1, PHONE = 5;
	/** free window sizes for modes 2, 3, 4 */
	static final int[][] SIZES = {{1280, 720}, {1600, 900}, {1920, 1080}};
	static final int COUNT = 6;

	public static int mode() {
		if (!GameSettings.contains(KEY)) {   //older settings
			if (PhoneMode.on()) return PHONE;
			return SPDSettings.fullscreen() ? FULL : 2;
		}
		return GameSettings.getInt(KEY, FULL, 0, COUNT - 1);
	}

	/** exclusive full screen (covers the task bar) */
	public static boolean exclusive() { return mode() == FULL; }

	public static String label(int m) {
		switch (m) {
			case FULL: return "Tela cheia";
			case BORDERLESS: return "Tela cheia em janela";
			case PHONE: return "Tela livre: modo celular";
			default: return "Tela livre: " + SIZES[m - 2][0] + "x" + SIZES[m - 2][1];
		}
	}

	public static String label() { return "Tela: " + label(mode()); }

	/** next mode, skipping window sizes bigger than the monitor */
	public static void next() {
		int m = mode();
		int mw = Integer.MAX_VALUE, mh = Integer.MAX_VALUE;
		try { mw = Gdx.graphics.getDisplayMode().width; mh = Gdx.graphics.getDisplayMode().height; } catch (Throwable ignored) { }
		for (int i = 0; i < COUNT; i++) {
			m = (m + 1) % COUNT;
			if (m >= 2 && m <= 4 && (SIZES[m - 2][0] > mw || SIZES[m - 2][1] > mh)) continue;
			break;
		}
		set(m);
	}

	public static void set(int m) {
		GameSettings.put(KEY, m);
		if (m == PHONE) {
			PhoneMode.set(true);   //turns full screen off and stands the window up
			return;
		}
		if (PhoneMode.on()) GameSettings.put("seshpd_phone_mode", false);
		if (m >= 2) SPDSettings.windowResolution(new Point(SIZES[m - 2][0], SIZES[m - 2][1]));
		boolean full = m == FULL || m == BORDERLESS;
		if (SPDSettings.fullscreen() != full) SPDSettings.fullscreen(full);   //this also asks the window to change
		else com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.updateSystemUI();
	}
}
