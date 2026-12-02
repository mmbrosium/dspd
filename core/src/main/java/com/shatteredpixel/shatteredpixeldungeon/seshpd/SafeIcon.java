/*
 * seshpd - item icons for the spawner that never reveal this run's unidentified potion colours,
 * scroll runes or ring gems: unknown ones show a dark placeholder with a question mark.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

public class SafeIcon {

	public static boolean hidden(Item item) {
		if (item instanceof Potion) return !((Potion) item).isKnown();
		if (item instanceof Scroll) return !((Scroll) item).isKnown();
		if (item instanceof Ring) return !((Ring) item).isKnown();
		return false;
	}

	/** sprite to show for this item in the spawner */
	public static Image of(Item item) {
		if (!hidden(item)) return new ItemSprite(item);
		int holder = item instanceof Potion ? ItemSpriteSheet.POTION_HOLDER
				: item instanceof Scroll ? ItemSpriteSheet.SCROLL_HOLDER : ItemSpriteSheet.RING_HOLDER;
		ItemSprite s = new ItemSprite(holder);
		s.brightness(0.35f);
		return s;
	}

	/** small "?" drawn over a hidden icon */
	public static RenderedTextBlock mark(Group parent, Image icon) {
		RenderedTextBlock q = PixelScene.renderTextBlock("?", 8);
		q.hardlight(0xFFFF44);
		parent.add(q);
		q.setPos(icon.x + (icon.width() - q.width()) / 2f, icon.y + (icon.height() - q.height()) / 2f);
		PixelScene.align(q);
		return q;
	}
}
