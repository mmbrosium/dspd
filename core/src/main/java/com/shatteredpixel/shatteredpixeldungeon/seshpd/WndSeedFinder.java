/*
 * seshpd - in-game seed finder window.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;

import java.util.ArrayList;
import java.util.List;

public class WndSeedFinder extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int BTN_H = 16;
	private static final int GAP = 2;
	private static final int MAX_RESULTS = 6;
	private static final long FRAME_BUDGET_NS = 30_000_000L; // ~30ms of searching per frame

	// remembered while the app is open
	private static String itemsText = "";
	private static int floors = 4;
	private static boolean needAll = true;
	private static final ArrayList<Long> results = new ArrayList<>();
	private static long nextSeed = -1;

	private final int width;

	private IconTitle title;
	private RenderedTextBlock lblItems;
	private RedButton btnItems;
	private RedButton btnMinus, btnPlus;
	private RenderedTextBlock lblFloors;
	private CheckBox chkAll;
	private RedButton btnSearch;
	private RenderedTextBlock lblStatus;
	private final ArrayList<RedButton> resultButtons = new ArrayList<>();
	private RedButton btnView;

	private boolean searching = false;
	private List<String> queries;
	private long tested = 0;

	public WndSeedFinder() {
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		title = new IconTitle(Icons.MAGNIFY.get(), "Seed Finder");
		add(title);

		lblItems = PixelScene.renderTextBlock("Itens que você quer (um por linha). Pode ser parte do nome, ex: _anel_, _varinha de raios_, _+3_.", 6);
		add(lblItems);

		btnItems = new RedButton("") {
			@Override
			protected void onClick() {
				stopSearch();
				ShatteredPixelDungeon.scene().addToFront(new WndTextInput("Itens",
						"Um item por linha, no idioma do jogo. Acentos não importam.",
						itemsText, 500, true, "OK", "Cancelar") {
					@Override
					public void onSelect(boolean positive, String text) {
						if (positive) {
							itemsText = text;
							results.clear();
							refresh();
						}
					}
				});
			}
		};
		add(btnItems);

		btnMinus = new RedButton("-") {
			@Override
			protected void onClick() {
				if (floors > 1) { floors--; results.clear(); refresh(); }
			}
		};
		add(btnMinus);
		btnPlus = new RedButton("+") {
			@Override
			protected void onClick() {
				if (floors < SeedFinder.MAX_FLOORS) { floors++; results.clear(); refresh(); }
			}
		};
		add(btnPlus);
		lblFloors = PixelScene.renderTextBlock(7);
		add(lblFloors);

		chkAll = new CheckBox("Precisa ter TODOS") {
			@Override
			protected void onClick() {
				super.onClick();
				needAll = checked();
				results.clear();
				refresh();
			}
		};
		chkAll.checked(needAll);
		add(chkAll);

		btnSearch = new RedButton("") {
			@Override
			protected void onClick() {
				if (searching) stopSearch();
				else startSearch();
				refresh();
			}
		};
		add(btnSearch);

		lblStatus = PixelScene.renderTextBlock(6);
		add(lblStatus);

		btnView = new RedButton("Ver itens de uma seed") {
			@Override
			protected void onClick() {
				stopSearch();
				ShatteredPixelDungeon.scene().addToFront(new WndTextInput("Ver seed",
						"Digite o código da seed (ex: ABC-DEF-GHI).",
						"", 30, false, "Ver", "Cancelar") {
					@Override
					public void onSelect(boolean positive, String text) {
						if (positive && text != null && !text.trim().isEmpty()) {
							long seed = DungeonSeed.convertFromText(text.trim());
							ShatteredPixelDungeon.scene().addToFront(new WndSeedInfo(seed, floors));
						}
					}
				});
			}
		};
		btnView.icon(Icons.SEED.get());
		add(btnView);

		refresh();
	}

	private void startSearch() {
		queries = SeedFinder.parseQueries(itemsText);
		if (queries.isEmpty()) {
			ShatteredPixelDungeon.scene().addToFront(new WndMessage("Primeiro diga quais itens você quer (botão de itens)."));
			return;
		}
		if (results.size() >= MAX_RESULTS) results.clear();
		if (nextSeed < 0) nextSeed = SeedFinder.randomStart();
		tested = 0;
		searching = true;
		SeedFinder.begin();
	}

	private void stopSearch() {
		if (!searching) return;
		searching = false;
		SeedFinder.end();
		refresh();
	}

	@Override
	public void update() {
		super.update();
		if (!searching) return;

		boolean changed = false;
		long start = System.nanoTime();
		while (searching && System.nanoTime() - start < FRAME_BUDGET_NS) {
			long seed = nextSeed;
			nextSeed = SeedFinder.next(nextSeed);
			tested++;
			boolean ok;
			try {
				ok = SeedFinder.test(seed, floors, queries, needAll);
			} catch (Throwable t) {
				ok = false; // a seed that fails to simulate is just skipped
			}
			if (ok) {
				results.add(seed);
				changed = true;
				if (results.size() >= MAX_RESULTS) {
					stopSearch();
				}
			}
		}
		if (changed) refresh();
		else updateStatus();
	}

	private void updateStatus() {
		String s;
		if (searching) {
			s = "Procurando... " + tested + " seeds testadas, " + results.size() + " achadas.";
		} else if (results.isEmpty()) {
			s = "Nenhum resultado ainda.";
		} else {
			s = "Toque numa seed para ver os itens e jogar:";
		}
		lblStatus.text(s, width);
	}

	private void refresh() {
		String summary = itemsText.trim().isEmpty() ? "Escolher itens..." : itemsText.trim().replace("\n", ", ");
		if (summary.length() > 40) summary = summary.substring(0, 38) + "...";
		btnItems.text(summary);

		lblFloors.text("Até o andar " + floors);
		btnSearch.text(searching ? "Parar" : (results.isEmpty() ? "Buscar" : "Buscar mais"));
		btnSearch.icon(Icons.get(searching ? Icons.CLOSE : Icons.MAGNIFY));

		for (RedButton b : resultButtons) b.destroy();
		resultButtons.clear();
		for (final long seed : results) {
			RedButton b = new RedButton(DungeonSeed.convertToCode(seed)) {
				@Override
				protected void onClick() {
					stopSearch();
					ShatteredPixelDungeon.scene().addToFront(new WndSeedInfo(seed, floors));
				}
			};
			b.icon(Icons.SEED.get());
			add(b);
			resultButtons.add(b);
		}

		updateStatus();
		layout();
	}

	private void layout() {
		float pos = 0;
		title.setRect(0, pos, width, 0);
		pos = title.bottom() + 4;

		lblItems.maxWidth(width);
		lblItems.setPos(0, pos);
		pos = lblItems.bottom() + GAP;

		btnItems.setRect(0, pos, width, BTN_H + 2);
		pos = btnItems.bottom() + GAP;

		btnMinus.setRect(0, pos, BTN_H + 4, BTN_H);
		btnPlus.setRect(width - BTN_H - 4, pos, BTN_H + 4, BTN_H);
		lblFloors.setPos((width - lblFloors.width()) / 2f, pos + (BTN_H - lblFloors.height()) / 2f);
		PixelScene.align(lblFloors);
		pos += BTN_H + GAP;

		chkAll.setRect(0, pos, width, BTN_H);
		pos = chkAll.bottom() + GAP;

		btnSearch.setRect(0, pos, width, BTN_H + 2);
		pos = btnSearch.bottom() + 3;

		lblStatus.setPos(0, pos);
		pos = lblStatus.bottom() + GAP;

		for (RedButton b : resultButtons) {
			b.setRect(0, pos, width, BTN_H);
			pos = b.bottom() + 1;
		}
		pos += GAP + 2;

		btnView.setRect(0, pos, width, BTN_H);
		pos = btnView.bottom();

		resize(width, (int) pos);
	}

	@Override
	public void onBackPressed() {
		stopSearch();
		super.onBackPressed();
	}

	@Override
	public void destroy() {
		if (searching) {
			searching = false;
			SeedFinder.end();
		}
		super.destroy();
	}
}
