/*
 * seshpd - per-run and global options: cheats (editor) on/off and developer mode.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;

public class SeshpdRun {

	private static final String KEY_CHEATS = "seshpd_cheats";
	private static final String KEY_DEV = "seshpd_dev";

	/** cheats allowed in the run being played (saved with the run) */
	public static boolean cheats = true;

	// ---- settings used when a new run starts
	public static boolean cheatsSetting() { return SPDSettings.getBoolean(KEY_CHEATS, true); }
	public static void cheatsSetting(boolean v) { SPDSettings.put(KEY_CHEATS, v); }

	/** developer mode: shows the [teste] buttons, also on the phone */
	public static boolean dev() { return DeviceCompat.isDebug() || SPDSettings.getBoolean(KEY_DEV, false); }
	public static void dev(boolean v) { SPDSettings.put(KEY_DEV, v); }

	// ---- hooks from Dungeon
	public static void init() { cheats = cheatsSetting(); SeshpdStory.init(); Fresh.reset(); Pocket.resetRun(); Backpacks.reset(); Stash.reset(); com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns.seshpdDropped = false; }
	public static void save(Bundle b) { b.put(KEY_CHEATS, cheats); SeshpdStory.save(b); Fresh.save(b); Pocket.save(b); Backpacks.save(b); Stash.save(b); b.put("seshpd_cape", com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns.seshpdDropped); }
	public static void load(Bundle b) { cheats = !b.contains(KEY_CHEATS) || b.getBoolean(KEY_CHEATS); SeshpdStory.load(b); Fresh.load(b); Pocket.load(b); Backpacks.load(b); Stash.load(b); com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns.seshpdDropped = b.getBoolean("seshpd_cape"); }
}
