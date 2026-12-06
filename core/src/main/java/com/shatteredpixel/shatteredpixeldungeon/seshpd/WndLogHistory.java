/*
 * seshpd 961 - Menu -> Histórico: every message of this session, newest at the bottom, with its colour.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndLogHistory extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;

	public WndLogHistory() {
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(Icons.JOURNAL.get(), "Histórico de mensagens");
		title.setRect(0, 0, width, 0);
		add(title);

		ArrayList<String> lines;
		synchronized (GameLog.HISTORY) { lines = new ArrayList<>(GameLog.HISTORY); }

		ScrollPane pane = new ScrollPane(new Component());
		add(pane);
		Component content = pane.content();
		float y = 0;
		if (lines.isEmpty()) lines.add("Nada por enquanto.");
		for (String text : lines) {
			int color = CharSprite.DEFAULT;
			if (text.startsWith(GLog.POSITIVE)) { text = text.substring(GLog.POSITIVE.length()); color = CharSprite.POSITIVE; }
			else if (text.startsWith(GLog.NEGATIVE)) { text = text.substring(GLog.NEGATIVE.length()); color = CharSprite.NEGATIVE; }
			else if (text.startsWith(GLog.WARNING)) { text = text.substring(GLog.WARNING.length()); color = CharSprite.WARNING; }
			else if (text.startsWith(GLog.HIGHLIGHT)) { text = text.substring(GLog.HIGHLIGHT.length()); color = CharSprite.NEUTRAL; }
			RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
			t.maxWidth(width - 6);
			t.hardlight(color);
			t.setPos(0, y);
			content.add(t);
			y += t.height() + 2;
		}
		content.setSize(width - 4, y);

		int paneH = (int) Math.min(y + 2, Math.max(60, PixelScene.uiCamera.height * 0.8f - title.height() - 8));
		float paneTop = title.bottom() + 4;
		resize(width, (int) (paneTop + paneH + 2));
		pane.setRect(2, paneTop, width - 2, paneH);
		pane.scrollTo(0, Math.max(0, y - paneH));   // newest at the bottom, already in view
	}
}
