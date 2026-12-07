/*
 * seshpd - scrollable list of items of one category.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.List;

public class WndSpawnList extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 170;
	private static final int ROW_H = 18;

	private final ArrayList<Row> rows = new ArrayList<>();

	public WndSpawnList(String label, List<Class<?>> classes) {
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(Icons.BACKPACK.get(), label);
		title.setRect(0, 0, width, 0);
		add(title);

		ScrollPane pane = new ScrollPane(new Component()) {
			@Override
			public void onClick(float x, float y) {
				for (Row r : rows) {
					if (r.inside(x, y)) {
						GameScene.show(r.variant >= 0 ? new WndSpawnItem(r.cls, r.variant) : new WndSpawnItem(r.cls));
						return;
					}
				}
			}
		};
		add(pane);
		Component content = pane.content();

		float pos = 0;
		for (Class<?> c : classes) {
			if (!WndSpawnCategory.isItem(c)) continue;
			Item item;
			try {
				item = (Item) Reflection.newInstance(c);
			} catch (Throwable t) {
				item = null;
			}
			if (item == null) continue;
			int n = Food963.variants(item);   //963: one row per kind
			for (int v = n > 1 ? 0 : -1; v < (n > 1 ? n : 0); v++) {
				Item it = item;
				if (v >= 0) { it = (Item) Reflection.newInstance(c); Food963.setVariant(it, v); }
				Row r = new Row(c, it, width);
				r.variant = v;
				content.add(r);
				r.setRect(0, pos, width, ROW_H);
				rows.add(r);
				pos += ROW_H + 1;
			}
		}
		content.setSize(width, pos);

		float top = title.bottom() + 3;
		int maxH = (int) (PixelScene.uiCamera.height * 0.8f);
		int paneH = (int) Math.min(pos, maxH - top);

		// size the window first: the scroll pane's camera depends on the final window position
		resize(width, (int) (top + paneH));
		pane.setRect(0, top, width, paneH);
	}

	private static class Row extends Component {
		final Class<?> cls;
		int variant = -1;
		private final ColorBlock bg;
		private final com.watabou.noosa.Image icon;
		private final RenderedTextBlock mark;
		private final RenderedTextBlock text;

		Row(Class<?> cls, Item item, int width) {
			super();
			this.cls = cls;
			bg = new ColorBlock(1, 1, 0x22FFFFFF);
			add(bg);
			icon = SafeIcon.of(item);
			add(icon);
			if (SafeIcon.hidden(item)) {
				mark = PixelScene.renderTextBlock("?", 8);
				mark.hardlight(0xFFFF44);
				add(mark);
			} else mark = null;
			text = PixelScene.renderTextBlock(item.name(), 7);
			add(text);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			bg.size(width, height);
			icon.x = x + 1 + (16 - icon.width()) / 2f;
			icon.y = y + (height - icon.height()) / 2f;
			PixelScene.align(icon);
			if (mark != null) {
				mark.setPos(icon.x + (icon.width() - mark.width()) / 2f, icon.y + (icon.height() - mark.height()) / 2f);
				PixelScene.align(mark);
			}
			text.maxWidth((int) (width - 20));
			text.setPos(x + 19, y + (height - text.height()) / 2f);
			PixelScene.align(text);
		}
	}
}
