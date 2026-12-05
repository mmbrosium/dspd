/*
 * seshpd - shows the items of a seed and lets the player start a run with it.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.ui.Component;

public class WndSeedInfo extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;
	private static final int BTN_H = 16;

	public WndSeedInfo(final long seed, int floors) {
		this(DungeonSeed.convertToCode(seed), simulate(seed, floors), true);
	}

	/** runs the seed simulation. It wipes the game in memory: in a run, save first and reload after. */
	public static String simulate(long seed, int floors) {
		String text;
		SeedFinder.begin();
		try {
			text = SeedFinder.describe(seed, floors);
		} catch (Throwable t) {
			SeedFinder.report(t);
			text = "Não foi possível simular essa seed.";
		} finally {
			SeedFinder.end();
		}
		return text;
	}

	/** 958: already simulated text; play = show "Jogar esta seed" */
	public WndSeedInfo(final String code, String text, boolean play) {
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(Icons.SEED.get(), "Seed " + code);
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock body = PixelScene.renderTextBlock(text, 6);
		body.maxWidth(width - 4);

		ScrollPane pane = new ScrollPane(new Component());
		add(pane);
		Component content = pane.content();
		content.add(body);
		body.setPos(0, 0);
		content.setSize(width - 4, body.height());

		RedButton btnPlay = new RedButton("Jogar esta seed") {
			@Override
			protected void onClick() {
				int slot = GamesInProgress.firstEmpty();
				if (slot == -1) {
					ShatteredPixelDungeon.scene().addToFront(new WndMessage(
							"Todos os espaços de partida estão ocupados. Apague uma partida antes."));
					return;
				}
				SPDSettings.customSeed(code);
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			}
		};
		btnPlay.icon(Icons.ENTER.get());
		if (play) add(btnPlay);

		RedButton btnCopy = new RedButton("Copiar código") {
			@Override
			protected void onClick() {
				Gdx.app.getClipboard().setContents(code);
				text("Copiado!");
			}
		};
		btnCopy.icon(Icons.COPY.get());
		add(btnCopy);

		int maxPane = (int) (PixelScene.uiCamera.height * 0.85f) - (int) title.height() - 2 * BTN_H - 12;
		int paneH = (int) Math.min(body.height() + 2, Math.max(40, maxPane));

		// size the window first: the scroll pane's camera depends on the final window position
		float paneTop = title.bottom() + 4;
		float total = paneTop + paneH + 4 + (play ? BTN_H + 2 : 0) + BTN_H;
		resize(width, (int) total);

		pane.setRect(2, paneTop, width - 2, paneH);
		float pos = paneTop + paneH + 4;
		if (play) {
			btnPlay.setRect(0, pos, width, BTN_H);
			pos = btnPlay.bottom() + 2;
		}
		btnCopy.setRect(0, pos, width, BTN_H);
	}
}
