package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

/** 958 (Pavor): floor 0, the tutorial. Gravel, a garden, the fortress wall and its gate; inside, a 3x3 corridor,
 *  the room with the stairs down on the left and a safe room on the right. Nothing happens here: no hunger,
 *  no thirst, no moodles, no death. It is depth 1 on branch INTRO so the rest of the game keeps its floor numbers. */
public class IntroLevel extends Level {

	public static final int BRANCH = 9;

	public boolean welcomed = false;

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("seshpd_welcomed", welcomed);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		welcomed = bundle.getBoolean("seshpd_welcomed");
	}

	public static boolean on() {
		return Dungeon.branch == BRANCH && Dungeon.level instanceof IntroLevel;
	}

	// W wall, . floor, , gravel, " grass, ' tall grass, + door, G gate, > stairs, F fountain, A cauldron, s safe room area
	private static final String[] MAP = {
			"WWWWWWWWWWWWWWWWWWWWW",
			"WWWWWWWWWWWWWWWWWWWWW",
			"WWWWWWWWWWWWsssssssWW",
			"WWWWWWWWWWWWsssssssWW",
			"WWWWWWWWWWWWsssssssWW",
			"WWWWW...W...sssssssWW",
			"WWWWW.>.+.A.+ssssssWW",
			"WWWWW...W...sssssssWW",
			"WWWWWWWWWWGWsssssssWW",
			"W\"\"\"\"\"\"\"\"\".\"\"\"\"\"\"\"\"\"W",
			"W'\"\"\"\"\"\"\"\".\"\"\"\"\"\"\"\"'W",
			"W\"\"F\"\"\"\"\"\".\"\"\"\"\"\"\"\"\"W",
			"W\"\"\"\"\"\"\"\"\".\"\"\"\"\"\"\"\"\"W",
			"W'\"\"\"\"\"\"\"\".\"\"\"\"\"\"\"\"'W",
			"W,,,\"\"\"\"\"\"\",\"\"\"\"\",,,W",
			"W,,,,,,,,,,,,,,,,,,,W",
			"W,,,,,,,,,,,,,,,,,,,W",
			"W,,,,,,,,,,,,,,,,,,,W",
			"W,,,,,,,,,.,,,,,,,,,W",
			"W,,,,,,,,,.,,,,,,,,,W",
			"WWWWWWWWWWWWWWWWWWWWW",
	};

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override public String tilesTex() { return Assets.Environment.TILES_SEWERS; }
	@Override public String waterTex() { return Assets.Environment.WATER_SEWERS; }

	@Override
	protected boolean build() {
		int w = MAP[0].length(), h = MAP.length;
		setSize(w, h);
		int exit = 0, entrance = 0, fountain = 0, cauldron = 0;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				char c = MAP[y].charAt(x);
				int cell = x + y * w, t;
				switch (c) {
					case '.': t = Terrain.EMPTY; break;
					case ',': t = Terrain.EMPTY_DECO; break;
					case '"': t = Terrain.GRASS; break;
					case '\'': t = Terrain.HIGH_GRASS; break;
					case '+': t = Terrain.DOOR; break;
					case 'G': t = Terrain.DOOR; break;
					case '>': t = Terrain.EXIT; exit = cell; break;
					case 'F': t = Terrain.WELL; fountain = cell; break;
					case 'A': t = Terrain.ALCHEMY; cauldron = cell; break;
					default: t = Terrain.WALL;
				}
				map[cell] = t;
			}
		}
		// the safe room (7x7 block starting at x=12, y=2), door on its left wall at y=6
		new SafeRoom().noFlip().paintRoom(this, 12, 2);
		map[12 + 6 * w] = Terrain.DOOR;
		entrance = 10 + 19 * w;
		map[entrance] = Terrain.EMPTY_DECO;   //959: no stairs up here - you walked in through the garden
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT, 1, 0, LevelTransition.Type.REGULAR_ENTRANCE));

		Blob.seed(fountain, 1, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth.class, this);
		Blob.seed(cauldron, 1, Alchemy.class, this);
		return true;
	}

	/** 959: where our hero starts (gravel at the bottom of the garden, no stairs) */
	@Override public int entrance() { return 10 + 19 * width(); }

	/** 959: older saves still have stairs up here; they lead nowhere */
	@Override
	public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.SURFACE) {
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("O caminho de volta ficou para trás. Só o Amuleto te deixa sair.");
			return false;
		}
		return super.activateTransition(hero, transition);
	}

	@Override public Mob createMob() { return null; }
	@Override protected void createMobs() { }
	@Override public Actor addRespawner() { return null; }
	@Override protected void createItems() { }

	@Override
	public int randomRespawnCell(Char ch) {
		return entrance() - width();
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.EMPTY_DECO) return "Cascalho";
		return super.tileName(tile);
	}

	/** the first time the hero arrives: explore, go straight to the stairs, or skip floor 0 */
	public static void welcome() {
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
				new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SESHPD_LAMP_LIT),
				"Andar 0",
				"Diante de você, o jardim e o portão da fortaleza. Lá dentro: a escada para a masmorra e um _quarto seguro_.\n\n"
						+ "Aqui nada acontece: sem fome, sem sede, sem cansaço, sem morte. É para aprender com calma.",
				"Explorar o andar 0", "Começar ao lado da escada", "Pular introdução (descer agora)") {
			@Override
			protected void onSelect(int index) {
				Level l = Dungeon.level;
				int exit = l.exit();
				if (index == 1) {
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, exit + 1);
					Dungeon.observe();
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
				} else if (index == 2) {
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.curTransition = l.getTransition(LevelTransition.Type.REGULAR_EXIT);
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.DESCEND;
					com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.switchScene(com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class);
				}
			}
		});
	}
}
