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
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.utils.Reflection;

public class WndSpawnItem extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 160;
	private static final int BTN_H = 18;
	private static final int GAP = 3;
	static final int MAX_QTY = 99;

	private final Class<?> cls;
	private final Item preview;
	private int qty = 1;
	private int level = 0;

	private int variant = -1;   //963: kind of a multi-kind item (crops, spices, dishes, naco)
	public WndSpawnItem(Class<?> cls, int variant) {
		this(cls);
		this.variant = variant;
		Food963.setVariant(preview, variant);
	}

	public WndSpawnItem(Class<?> cls) {
		super();
		this.cls = cls;
		preview = (Item) Reflection.newInstance(cls);
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(SafeIcon.of(preview), preview.name());
		title.setRect(0, 0, width, 0);
		add(title);
		float pos = title.bottom() + 4;

		if (preview.stackable) {
			SeshpdStepper s = new SeshpdStepper("Quantidade", "", 1, MAX_QTY, 1, 10,
					new SeshpdStepper.Listener() {
						public void onChange(int v) { qty = v; }
					});
			add(s);
			s.setRect(0, pos, width, SeshpdStepper.HEIGHT);
			pos = s.bottom() + GAP;
		}
		if (SeshpdLevels.levelable(preview)) {
			SeshpdStepper s = new SeshpdStepper("Nível", "+", 0, SeshpdLevels.max(preview), 0, 5,
					new SeshpdStepper.Listener() {
						public void onChange(int v) { level = v; }
					});
			add(s);
			s.setRect(0, pos, width, SeshpdStepper.HEIGHT);
			pos = s.bottom() + GAP;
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
		create.setRect(0, pos, width, BTN_H + 2);
		pos = create.bottom();

		resize(width, (int) pos);
	}

	private void spawn() {
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;

		Item item = (Item) Reflection.newInstance(cls);
		Food963.setVariant(item, variant);
		if (item == null) return;
		if (level > 0) SeshpdLevels.set(item, level);
		if (item.stackable) item.quantity(qty);
		item.cursed = false;
		if (SafeIcon.hidden(item)) {
			//keep unknown potions/scrolls/rings unknown, so the journal still has to be discovered
			item.levelKnown = true;
			item.cursedKnown = true;
		} else {
			item.identify();
		}
		if (!item.collect()) {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
			GLog.w("Mochila cheia: o item caiu no chão.");
		}
		Item.updateQuickslot();
		GLog.p("Criado: " + item.name() + (level > 0 ? " +" + level : "")
				+ (item.stackable && qty > 1 ? " x" + qty : ""));
	}
}
