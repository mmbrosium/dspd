/*
 * seshpd - read and set an item's upgrade level the way the editor shows it.
 * Artifacts use their visible +0..+10 scale.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;

public class SeshpdLevels {

	public static final int MAX_ITEM_LEVEL = 15;
	public static final int MAX_ARTIFACT_LEVEL = 10;

	public static boolean levelable(Item item) {
		if (item instanceof Artifact) return ((Artifact) item).seshpdLevelCap() > 0;
		return item.isUpgradable();
	}

	public static int max(Item item) {
		return item instanceof Artifact ? MAX_ARTIFACT_LEVEL : MAX_ITEM_LEVEL;
	}

	public static int get(Item item) {
		if (item instanceof Artifact) {
			int cap = ((Artifact) item).seshpdLevelCap();
			return cap <= 0 ? 0 : Math.round(item.level() * 10f / cap);
		}
		return item.level();
	}

	public static void set(Item item, int visible) {
		if (item instanceof Artifact) {
			int cap = ((Artifact) item).seshpdLevelCap();
			int target = Math.round(visible * cap / 10f);
			if (target > item.level()) {
				//artifacts recalculate their charges on upgrade
				item.upgrade(target - item.level());
			} else {
				item.level(target);
			}
		} else if (item instanceof Wand) {
			item.level(Math.max(0, visible));
			((Wand) item).updateLevel();
			((Wand) item).curCharges = ((Wand) item).maxCharges;
		} else {
			//set directly so weapons/armour keep their enchantments and glyphs
			item.level(Math.max(0, visible));
		}
		Item.updateQuickslot();
	}
}
