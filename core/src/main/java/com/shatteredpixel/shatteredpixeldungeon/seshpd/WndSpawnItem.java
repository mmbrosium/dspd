/*
 * seshpd - pick quantity / upgrade level and put the item in the backpack.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.utils.Reflection;

public class WndSpawnItem extends Window {

	private static final int WIDTH = 124;
	private static final int BTN_H = 18;
	private static final int GAP = 2;
	private static final int MAX_LEVEL = 15;
	private static final int MAX_QTY = 99;

	private final Class<?> cls;
	private final Item preview;
	private int qty = 1;
	private int level = 0;

	private RenderedTextBlock lblQty, lblLevel;
	private float qtyY, levelY;
	private float pos;

	public WndSpawnItem(Class<?> cls) {
		super();
		this.cls = cls;
		preview = (Item) Reflection.newInstance(cls);

		IconTitle title = new IconTitle(preview);
		title.label(preview.trueName());
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		pos = title.bottom() + 4;

		if (preview.stackable) {
			qtyY = pos;
			lblQty = stepper(new Runnable() {
				public void run() { qty = Math.max(1, qty - (qty > 10 ? 10 : 1)); refresh(); }
			}, new Runnable() {
				public void run() { qty = Math.min(MAX_QTY, qty + (qty >= 10 ? 10 : 1)); refresh(); }
			});
		}
		if (preview.isUpgradable()) {
			levelY = pos;
			lblLevel = stepper(new Runnable() {
				public void run() { level = Math.max(0, level - 1); refresh(); }
			}, new Runnable() {
				public void run() { level = Math.min(MAX_LEVEL, level + 1); refresh(); }
			});
		}

		RedButton create = new RedButton("Criar") {
			@Override
			protected void onClick() {
				spawn();
				hide();
			}
		};
		create.icon(Icons.PLUS.get());
		create.textColor(TITLE_COLOR);
		add(create);
		create.setRect(0, pos, WIDTH, BTN_H + 2);
		pos = create.bottom();

		resize(WIDTH, (int) pos);
		refresh();
	}

	private RenderedTextBlock stepper(final Runnable minus, final Runnable plus) {
		RedButton m = new RedButton("-") {
			@Override
			protected void onClick() { minus.run(); }
		};
		RedButton p = new RedButton("+") {
			@Override
			protected void onClick() { plus.run(); }
		};
		add(m);
		add(p);
		m.setRect(0, pos, BTN_H + 4, BTN_H);
		p.setRect(WIDTH - BTN_H - 4, pos, BTN_H + 4, BTN_H);
		RenderedTextBlock lbl = PixelScene.renderTextBlock(7);
		add(lbl);
		lbl.setPos(0, pos); // centred in refresh()
		pos += BTN_H + GAP;
		return lbl;
	}

	private void refresh() {
		if (lblQty != null) {
			lblQty.text("Quantidade: " + qty);
			lblQty.setPos((WIDTH - lblQty.width()) / 2f, qtyY + (BTN_H - lblQty.height()) / 2f);
			PixelScene.align(lblQty);
		}
		if (lblLevel != null) {
			lblLevel.text("Nível: +" + level);
			lblLevel.setPos((WIDTH - lblLevel.width()) / 2f, levelY + (BTN_H - lblLevel.height()) / 2f);
			PixelScene.align(lblLevel);
		}
	}

	private void spawn() {
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;

		// stackable items come as one stack; anything else as separate copies
		int copies = preview.stackable ? 1 : qty;
		for (int n = 0; n < copies; n++) {
			Item item = (Item) Reflection.newInstance(cls);
			if (item == null) return;
			if (level > 0) item.upgrade(level);
			if (item.stackable) item.quantity(qty);
			item.cursed = false;
			item.identify();
			if (!item.collect()) {
				Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
			}
		}
		Item.updateQuickslot();
		GLog.p("Criado: " + preview.trueName() + (level > 0 ? " +" + level : "")
				+ (qty > 1 ? " x" + qty : ""));
	}
}
