/*
 * seshpd 958 - the seed of the run being played, from the game menu.
 *  - always: the code (copy it) and the items of the floors you already reached (no spoilers)
 *  - with cheats on: the items of every floor, a new run with this seed, and the seed finder
 * The simulation wipes the game in memory, so the run is saved first and reloaded after (InterlevelScene CONTINUE);
 * the result window opens once the game is back.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Camera;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

public class WndSeedGame extends WndOptions {

	/** text waiting for the game to come back */
	private static String pendingCode, pendingText;
	/** open the seed finder when the title screen shows up */
	public static boolean openFinder = false;

	public WndSeedGame() {
		super(Icons.SEED.get(), "Seed " + DungeonSeed.convertToCode(Dungeon.seed), info(), options());
	}

	private static String info() {
		String s = "Código desta partida: _" + DungeonSeed.convertToCode(Dungeon.seed) + "_\n"
				+ "Andar mais fundo: " + Statistics.deepestFloor + ".";
		if (Dungeon.customSeedText != null && !Dungeon.customSeedText.isEmpty()) s += "\nSeed escolhida: " + Dungeon.customSeedText;
		if (!SeshpdRun.cheats) s += "\n\nCom as trapaças desligadas, só dá para ver os andares que você já alcançou.";
		return s;
	}

	private static String[] options() {
		if (SeshpdRun.cheats) return new String[]{"Copiar código", "Itens até o andar atual", "Itens de todos os andares",
				"Nova partida com esta seed", "Procurar outras seeds"};
		return new String[]{"Copiar código", "Itens até o andar atual"};
	}

	@Override
	protected void onSelect(int index) {
		final long seed = Dungeon.seed;
		final String code = DungeonSeed.convertToCode(seed);
		switch (index) {
			case 0:
				Gdx.app.getClipboard().setContents(code);
				GLog.i("Código da seed copiado: " + code);
				break;
			case 1: case 2:
				simulate(seed, index == 1 ? Math.max(1, Statistics.deepestFloor) : 26);
				break;
			case 3: {
				if (!save()) return;
				int slot = GamesInProgress.firstEmpty();
				if (slot == -1) {
					GameScene.show(new WndMessage("Todos os espaços de partida estão ocupados. Apague uma partida antes."));
					return;
				}
				SPDSettings.customSeed(code);
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				break;
			}
			case 4:
				if (!save()) return;
				openFinder = true;
				ShatteredPixelDungeon.switchScene(TitleScene.class);
				break;
		}
	}

	private static boolean save() {
		try {
			Dungeon.saveAll();
			return true;
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
			GLog.n("Não foi possível salvar a partida.");
			return false;
		}
	}

	private static long simSeed;
	private static int simFloors;

	private static void simulate(long seed, int floors) {
		if (!save()) return;
		simSeed = seed;
		simFloors = floors;
		ShatteredPixelDungeon.switchScene(SimScene.class);
	}

	/** an empty scene: the game scene is closed first, so building levels can't touch its map */
	public static class SimScene extends com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene {
		private boolean done = false;

		@Override
		public void create() {
			super.create();
			com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock t = renderTextBlock("Simulando a seed...", 9);
			t.setPos((Camera.main.width - t.width()) / 2f, (Camera.main.height - t.height()) / 2f);
			add(t);
		}

		@Override
		public void update() {
			super.update();
			if (done) return;
			done = true;
			pendingCode = DungeonSeed.convertToCode(simSeed);
			pendingText = WndSeedInfo.simulate(simSeed, simFloors);
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
			ShatteredPixelDungeon.switchScene(InterlevelScene.class);
		}
	}

	/** called when GameScene is ready */
	public static void showPending() {
		if (pendingText == null) return;
		String c = pendingCode, t = pendingText;
		pendingCode = pendingText = null;
		GameScene.show(new WndSeedInfo(c, t, false));
	}
}
