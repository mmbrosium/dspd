/*
 * seshpd - in-game editor (cheat menu): Status, Itens, Voltar.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

public class WndEditor extends Window {
	private static int lastFire = -1;


	static final int WIDTH_P = 124;
	static final int WIDTH_L = 160;
	static final int BTN_H = 18;
	static final int GAP = 2;

	static int width() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	public WndEditor() {
		super();
		int width = width();

		IconTitle title = new IconTitle(Icons.TALENT.get(), "Editor DSPD");
		title.setRect(0, 0, width, 0);
		add(title);
		float pos = title.bottom() + 4;

		pos = bigButton(this, "Status", HeroSprite.avatar(Dungeon.hero), pos, width, new Runnable() {
			public void run() { hide(); GameScene.show(new WndStatus()); }
		});
		pos = bigButton(this, "Itens", Icons.BACKPACK.get(), pos, width, new Runnable() {
			public void run() { hide(); GameScene.show(new WndItems()); }
		});
		pos = bigButton(this, "Teleporte de andar", Icons.STAIRS.get(), pos, width, new Runnable() {
			public void run() { hide(); GameScene.show(new WndTeleport()); }
		});
		pos = bigButton(this, "Inimigo", Icons.WARNING.get(), pos, width, new Runnable() {   //968
			public void run() { hide(); GameScene.show(new WndSpawn(-1)); }
		});
		pos = bigButton(this, "Cena final (Monge)", Icons.STAIRS.get(), pos, width, new Runnable() {   //978
			@Override public void run() {
				hide();
				ExitScene.preview = true;
				com.watabou.noosa.Game.switchScene(ExitScene.class);
			}
		});
		pos = bigButton(this, "Voltar", Icons.EXIT.get(), pos, width, new Runnable() {
			public void run() { hide(); GameScene.show(new WndGame()); }
		});

		resize(width, (int) pos - GAP);
	}

	static float bigButton(Window w, String text, Image icon, float pos, int width, final Runnable action) {
		RedButton b = new RedButton(text) {
			@Override
			protected void onClick() { action.run(); }
		};
		if (icon != null) b.icon(icon);
		w.add(b);
		b.setRect(0, pos, width, BTN_H + 4);
		return b.bottom() + GAP;
	}

	static float backButton(final Window w, float pos, int width) {
		RedButton b = new RedButton("Voltar", 7) {
			@Override
			protected void onClick() { w.hide(); GameScene.show(new WndEditor()); }
		};
		b.icon(Icons.LEFTARROW.get());
		w.add(b);
		b.setRect(0, pos + 2, width, BTN_H);
		return b.bottom();
	}

	// ---------------------------------------------------------------- Teleporte

	public static class WndTeleport extends Window {
		private int target;

		public WndTeleport() {
			super();
			int width = width();
			target = Math.max(1, Dungeon.depth);

			IconTitle title = new IconTitle(Icons.STAIRS.get(), "Teleporte de andar");
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 4;

			SeshpdStepper s = new SeshpdStepper("Andar", "", 1, 26, target, 5, new SeshpdStepper.Listener() {
				public void onChange(int v) { target = v; }
			});
			add(s);
			s.setRect(0, pos, width, SeshpdStepper.HEIGHT);
			pos = s.bottom() + 3;

			RenderedTextBlock note = PixelScene.renderTextBlock("Você chega na escada de entrada do andar. Andares novos são gerados pela seed da partida.", 6);
			note.maxWidth(width);
			add(note);
			note.setPos(0, pos);
			pos = note.bottom() + 4;

			pos = bigButton(this, "Ir", Icons.STAIRS.get(), pos, width, new Runnable() {
				public void run() {
					if (target == Dungeon.depth && Dungeon.branch == 0) { hide(); return; }
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode =
							com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.RETURN;
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnDepth = target;
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnBranch = 0;
					com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.returnPos = -1;
					com.watabou.noosa.Game.switchScene(com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class);
				}
			});
			if (TestLevel.ENABLED) pos = bigButton(this, "Mapa de testes", Icons.WARNING.get(), pos, width, new Runnable() {   //968
				public void run() {
					if (TestLevel.on()) { hide(); return; }
					TestLevel.enter();
				}
			});
			if (TestLevel.ENABLED) {
			RenderedTextBlock note2 = PixelScene.renderTextBlock("Norte: cada inimigo numa sala com porta. Sul: rato de treino, grama, água com itens, objetos do andar e o chefe numa arena 7x7. No fim do corredor, a vitrine dos itens novos (só para ver). Embaixo do rato de treino, a galeria com todo o cenário e as animações. Armas, poções e pergaminhos do corredor podem ser pegos. A placa perto da escada escolhe o andar. Inimigos levam 0 de dano; nada de ruim pega em você e nada vai para conquistas ou bestiário. Não gasta nada, força 0. Ao sair, você volta exatamente como entrou.", 6);
			note2.maxWidth(width);
			add(note2);
			note2.setPos(0, pos + 1);
			pos = note2.bottom() + 2;
			}
			pos = backButton(this, pos, width);
			resize(width, (int) pos);
		}
	}

	// ---------------------------------------------------------------- Inimigo (968)

	public static class WndSpawn extends Window {
		static final String[] REGIONS = {"Esgoto (1-4)", "Prisão (6-9)", "Cavernas (11-14)", "Cidade (16-19)", "Salões (21-24)"};
		static final String[] SHORT = {"1-4", "6-9", "11-14", "16-19", "21-24"};
		static final Class<?>[][] MOBS = {
				{com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CausticSlime.class},
				{com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bandit.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100.class,
						RareMobs.OverloadedDM.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer.class},
				{com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat.class, RareMobs.PaleBat.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredBrute.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman.RedShaman.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman.BlueShaman.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman.PurpleShaman.class, RareMobs.WhiteShaman.class, RareMobs.BlackShaman.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201.class},
				{com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul.class, RareMobs.PutridGhoul.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.FireElemental.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.FrostElemental.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.ShockElemental.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Senior.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem.class, RareMobs.RunicGolem.class},
				{com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Acidic.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon.class}};

		static int last = -1;

		public WndSpawn(int region) {
			super();
			int width = width();
			if (region < 0) region = last >= 0 ? last : Math.max(0, Math.min(4, (Math.max(1, Dungeon.depth) - 1) / 5));
			last = region;

			IconTitle title = new IconTitle(Icons.WARNING.get(), "Inimigo: " + REGIONS[region]);
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 4;

			float bw = (width - 4 * GAP) / 5f;
			for (int i = 0; i < 5; i++) {
				final int r = i;
				RedButton b = new RedButton(SHORT[i], 6) {
					@Override protected void onClick() { hide(); GameScene.show(new WndSpawn(r)); }
				};
				if (i == region) b.textColor(Window.TITLE_COLOR);
				add(b);
				b.setRect(i * (bw + GAP), pos, bw, BTN_H - 2);
			}
			pos += BTN_H;

			for (final Class<?> c : MOBS[region]) {
				final com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob probe =
						(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) com.watabou.utils.Reflection.newInstance(c);
				if (probe == null) continue;
				RedButton b = new RedButton(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(probe.name()), 7) {
					@Override protected void onClick() { hide(); place(c); }
				};
				add(b);
				b.setRect(0, pos, width, BTN_H - 2);
				pos = b.bottom() + 1;
			}
			pos = backButton(this, pos, width);
			resize(width, (int) pos);
		}

		static void place(final Class<?> c) {
			GameScene.selectCell(new com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector.Listener() {
				@Override
				public void onSelect(Integer cell) {
					if (cell == null) return;
					if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.passable[cell]
							|| com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(cell) != null) {
						GLog.w("Não dá para o inimigo nascer aí.");
						return;
					}
					com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m =
							(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) com.watabou.utils.Reflection.newInstance(c);
					if (m == null) return;
					m.pos = cell;
					m.state = m.WANDERING;
					GameScene.add(m);
					if (TestLevel.on()) { TestLevel.pin(m); TestLevel.Pin pn = m.buff(TestLevel.Pin.class); if (pn != null) pn.home = cell; }
					Dungeon.level.occupyCell(m);
					GLog.i(m.name() + " apareceu.");
				}
				@Override
				public String prompt() { return "Selecione onde o inimigo vai nascer"; }
			});
		}
	}

	// ---------------------------------------------------------------- Status

	public static class WndStatus extends Window {

		private final int width;
		private float pos;
		private final RenderedTextBlock stats;

		public WndStatus() {
			super();
			width = width();

			IconTitle title = new IconTitle(HeroSprite.avatar(Dungeon.hero), "Status");
			title.setRect(0, 0, width, 0);
			add(title);
			pos = title.bottom() + 3;

			stats = PixelScene.renderTextBlock(6);
			stats.maxWidth(width);
			add(stats);
			stats.setPos(0, pos);
			pos += 20;

			row(new Action("Curar tudo") {
				void run(Hero h) {
					h.HP = h.HT;
					Hunger hunger = h.buff(Hunger.class);
					if (hunger != null) hunger.satisfy(Hunger.STARVING);
				}
			}, new Action("+1 nível") {
				void run(Hero h) { h.earnExp(h.maxExp() - h.exp, PotionOfExperience.class); }
			});
			row(new Action("Vida máx -5") {
				void run(Hero h) {
					h.HTBoost -= 5;
					h.updateHT(false);
					h.HP = Math.min(h.HP, h.HT);
				}
			}, new Action("Vida máx +5") {
				void run(Hero h) { h.HTBoost += 5; h.updateHT(true); }
			});
			row(new Action("Força -1") {
				void run(Hero h) { if (h.STR > 1) h.STR--; }
			}, new Action("Força +1") {
				void run(Hero h) { h.STR++; }
			});
			row(new Action("Ouro +100") {
				void run(Hero h) { Dungeon.gold += 100; }
			}, new Action("Ouro +1000") {
				void run(Hero h) { Dungeon.gold += 1000; }
			});
			row(new Action("Energia +10") {
				void run(Hero h) { Dungeon.energy += 10; }
			}, new Action("Energia +100") {
				void run(Hero h) { Dungeon.energy += 100; }
			});

			RedButton constants = new RedButton("Efeitos constantes...", 7) {
				@Override
				protected void onClick() { GameScene.show(new WndConstants()); }
			};
			if (SeshpdRun.dev()) {
				row(constants, new RedButton("Testes...", 7) {   //969: the [teste] buttons live in their own window
					@Override
					protected void onClick() { hide(); GameScene.show(new WndTests()); }
				});
			} else {
				add(constants);
				constants.setRect(0, pos, width, BTN_H);
				pos = constants.bottom() + GAP;
			}

			//963: on/off switches; 969: two columns, short names
			RenderedTextBlock cheatsTitle = PixelScene.renderTextBlock("Trapaças (liga/desliga)", 7);
			cheatsTitle.hardlight(Window.TITLE_COLOR);
			add(cheatsTitle);
			cheatsTitle.setPos(0, pos + 1);
			pos = cheatsTitle.bottom() + GAP + 1;
			CheckBox[] boxes = new CheckBox[Cheats.NAMES.length + 1];
			for (int ci = 0; ci < Cheats.NAMES.length; ci++) {
				final int flag = ci;
				CheckBox cb = new CheckBox(Cheats.SHORT[ci], 7) {
					@Override
					protected void onClick() {
						super.onClick();
						Cheats.set(flag, checked());
						GLog.i(Cheats.NAMES[flag] + ": " + (checked() ? "LIGADO" : "desligado"));
					}
				};
				cb.checked(Cheats.on(flag));
				boxes[ci] = cb;
			}
			CheckBox show = new CheckBox("Atributos", 7) {
				@Override
				protected void onClick() {
					super.onClick();
					SeshpdStatsPane.setEnabled(checked());
				}
			};
			show.checked(SeshpdStatsPane.enabled());
			boxes[Cheats.NAMES.length] = show;
			for (int i = 0; i < boxes.length; i += 2) {
				if (i + 1 < boxes.length) row(boxes[i], boxes[i + 1]);
				else { add(boxes[i]); boxes[i].setRect(0, pos, width, BTN_H); pos = boxes[i].bottom() + GAP; }
			}
			RenderedTextBlock help = PixelScene.renderTextBlock("Invencível: sem status ruins. Invulnerável: sem dano. Incógnito: os inimigos não te veem.", 5);
			help.maxWidth(width);
			add(help);
			help.setPos(0, pos);
			pos = help.bottom() + GAP;

			pos = backButton(this, pos, width);
			resize(width, (int) pos);
			refresh();
		}

		private abstract class Action extends RedButton {
			Action(String label) { super(label, 7); }

			abstract void run(Hero h);

			@Override
			protected void onClick() {
				Hero h = Dungeon.hero;
				if (h == null || !h.isAlive()) return;
				run(h);
				refresh();
			}
		}

		private void row(RedButton left, RedButton right) {
			float half = (width - GAP) / 2f;
			add(left);
			left.setRect(0, pos, half, BTN_H);
			add(right);
			right.setRect(left.right() + GAP, pos, width - left.right() - GAP, BTN_H);
			pos += BTN_H + GAP;
		}

		private void refresh() {
			Hero h = Dungeon.hero;
			if (h == null) return;
			stats.text("Vida _" + h.HP + "/" + h.HT + "_   Força _" + h.STR + "_   Nível _" + h.lvl + "_\n"
					+ "Ouro _" + Dungeon.gold + "_   Energia _" + Dungeon.energy + "_", width);
		}
	}

	// ---------------------------------------------------------------- Testes (969: moved out of Status)

	public static class WndTests extends Window {
		private final int width;
		private float pos;

		public WndTests() {
			super();
			width = width();
			IconTitle title = new IconTitle(Icons.WARNING.get(), "Testes");
			title.setRect(0, 0, width, 0);
			add(title);
			pos = title.bottom() + 3;
				RedButton die = new RedButton("animações de morte", 7) {
					@Override
					protected void onClick() {
						hide();
						final SeshpdDeath.Kind[] kinds = SeshpdDeath.Kind.values();
						String[] names = new String[kinds.length];
						for (int i = 0; i < kinds.length; i++) names[i] = kinds[i].name();
						GameScene.show(new WndOptions("Teste", "Escolha a morte:", names) {
							@Override
							protected void onSelect(int index) {
								SeshpdDeath.forced = kinds[index];
								Dungeon.hero.HP = 0;
								Dungeon.hero.die(new Rat());
							}
						});
					}
				};
				add(die);
				die.setRect(0, pos, width, BTN_H);
				pos = die.bottom() + GAP;

				RedButton fountain = new RedButton("ir para a fonte", 7) {
					@Override
					protected void onClick() {
						com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob b =
								Dungeon.level.blobs.get(FountainRoom.Fountain.class);
						if (b == null) { GLog.w("Sem fonte neste andar."); return; }
						for (int i = 0; i < b.cur.length; i++) {
							if (b.cur[i] > 0) {
								int dest = i + Dungeon.level.width() * 2;
								com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, dest);
								Dungeon.observe();
								com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
								hide();
								return;
							}
						}
					}
				};
				add(fountain);
				fountain.setRect(0, pos, width, BTN_H);
				pos = fountain.bottom() + GAP;

				RedButton safe = new RedButton("ir para o quarto seguro", 7) {
					@Override
					protected void onClick() {
						com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob b =
								Dungeon.level.blobs.get(SafeRoom.Zone.class);
						if (b == null) { GLog.w("Sem quarto seguro neste andar (só no andar antes do chefe: 4, 9, 14, 19, 24)."); return; }
						for (int i = 0; i < b.cur.length; i++) {
							if (b.cur[i] > 0 && Dungeon.level.passable[i] && Dungeon.level.map[i] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR
									&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(i) == null) {
								com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, i);
								Dungeon.observe();
								com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
								hide();
								return;
							}
						}
					}
				};
				add(safe);
				safe.setRect(0, pos, width, BTN_H);
				pos = safe.bottom() + GAP;

				//963: jump next to a torch (964: cycles through every light of the floor) / campfire / fire barrel (to look at the flames)
				RedButton fire = new RedButton("ir até um fogo", 7) {
					@Override
					protected void onClick() {
						com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
						int start = (lastFire + 1) % l.length();
						for (int k = 0; k < l.length(); k++) {
							int c = (start + k) % l.length(), t = Scenery.typeAt(c);
							if (t != SceneryDefs.TORCH_ && t != SceneryDefs.CAMPFIRE_ && t != SceneryDefs.FIRE_BARREL_ && t < SceneryDefs.CANDEEIRO_) continue;   //964: and the area lights
							lastFire = c;
							GLog.i("[teste] " + Scenery.name(c));
							for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
								int d = c + n;
								if (d < 0 || d >= l.length() || !l.passable[d] || com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(d) != null) continue;
								com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, d);
								Dungeon.observe();
								com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
								hide();
								return;
							}
						}
						GLog.w("Nenhum fogo neste andar.");
					}
				};
				add(fire);
				fire.setRect(0, pos, width, BTN_H);
				pos = fire.bottom() + GAP;

				RedButton themed = new RedButton("ir para sala com tema", 7) {
					@Override
					protected void onClick() {
						int dest = Scenery.nextThemedRoomCell();
						if (dest < 0) { GLog.w("Sem salas com tema neste andar."); return; }
						com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, dest);
						Dungeon.observe();
						com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
						//958: also print the map to the log (# wall, . floor, + door, ^ trap, ~ water, " grass)
						com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
						for (int y = 0; y < l.height(); y++) {
							StringBuilder sb = new StringBuilder("[MAP] ");
							for (int x = 0; x < l.width(); x++) {
								int c = x + y * l.width(), t = l.map[c];
								char ch;
								if (c == Dungeon.hero.pos) ch = '@';
								else if (l.traps.get(c) != null) ch = '^';
								else if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR || t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR || t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR) ch = '+';
								else if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER) ch = '~';
								else if (l.passable[c]) ch = '.';
								else if (l.solid[c]) ch = '#';
								else ch = ' ';
								sb.append(ch);
							}
							System.out.println(sb);
						}
						hide();
					}
				};
				add(themed);
				themed.setRect(0, pos, width, BTN_H);
				pos = themed.bottom() + GAP;

				RedButton worn = new RedButton("equipamento danificado", 7) {
					@Override
					protected void onClick() {
						for (int w = 1; w <= 3; w++) {
							Item wep = Wear.damage(com.shatteredpixel.shatteredpixeldungeon.items.Generator.random(com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEAPON));
							Wear.set(wep, w); wep.identify(); wep.collect();
						}
						Item arm = com.shatteredpixel.shatteredpixeldungeon.items.Generator.random(com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.ARMOR);
						Wear.set(arm, 2); arm.identify(); arm.collect();
						new WearFixer.Whetstone().quantity(2).collect();
						new WearFixer.PolishCream().collect();
						Dungeon.gold += 300;
						GLog.p("3 armas (arranhada, enferrujada, quebrada), 1 armadura enferrujada, 2 pedras, 1 creme e 300 de ouro.");
						hide();
					}
				};
				add(worn);
				worn.setRect(0, pos, width, BTN_H);
				pos = worn.bottom() + GAP;

				RedButton wounds = new RedButton("ferimentos", 7) {
					@Override
					protected void onClick() {
						Hero h = Dungeon.hero;
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(h, Wounds.Laceration.class);
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(h, Wounds.Infection.class);
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(h, Wounds.Hurt.class, Wounds.Hurt.DURATION);
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(h, Wounds.Nausea.class, Wounds.Nausea.DURATION);
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple.class, 10f);
						h.HTBoost += 30; h.updateHT(true); h.HP = h.HT;
						for (Item i : new Item[]{new Bandage().quantity(3), new Alcohol().quantity(2), new SewingKit(), new Splint(), new TornCloth().quantity(3)}) i.collect();
						hide();
					}
				};
				add(wounds);
				wounds.setRect(0, pos, width, BTN_H);
				pos = wounds.bottom() + GAP;

				RedButton arms = new RedButton("armas de golpe", 7) {
					@Override
					protected void onClick() {
						String w = "com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.";
						for (String n : new String[]{"Sword","Mace","Dagger","Greataxe","WarHammer","Spear","Glaive","Scimitar"}) {
							try { ((Item) Class.forName(w + n).newInstance()).identify().collect(); } catch (Exception e) { }
						}
						Dungeon.hero.STR = 20;
						hide();
					}
				};
				add(arms);
				arms.setRect(0, pos, width, BTN_H);
				pos = arms.bottom() + GAP;

				RedButton mob = new RedButton("inimigo ao lado", 7) {
					@Override
					protected void onClick() {
						hide();
						final Class<?>[] types = {com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat.class,
								RareMobs.PaleBat.class,
								RareMobs.OverloadedDM.class,
								RareMobs.PutridGhoul.class,
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat.class,
								RareMobs.RunicGolem.class,
								RareMobs.WhiteShaman.class,
								RareMobs.BlackShaman.class,
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalCore.class,
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute.class,
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem.class,
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime.class};
						String[] names = new String[types.length + 8];
						for (int i = 0; i < types.length; i++) names[i] = types[i].getSimpleName();
						names[types.length] = "Rato vagando, longe (testa o \"?\")";
						names[types.length + 1] = "Ferreiro ao lado (testa a limpeza)";
						names[types.length + 2] = "Autoteste (armaduras, luz)";
						names[types.length + 3] = "Mente -30 (testa alucinações)";
						names[types.length + 4] = "Braço e perna machucados";
						names[types.length + 5] = "Elevador da mina (andar 11-14)";
						names[types.length + 6] = "Gnoll mofado (esporos)";
						names[types.length + 7] = "Rato podre (falta um membro)";
						GameScene.show(new WndOptions("Teste", "Criar inimigo ao lado:", names) {
							@Override
							protected void onSelect(int index) {
								if (index == types.length + 2) { SeshpdSelfTest.run(); return; }
								if (index >= types.length + 6) {
									com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob d = index == types.length + 6
											? new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll() : new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
									for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
										int c = Dungeon.hero.pos + n;
										if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) {
											d.pos = c;
											d.state = d.HUNTING;
											GameScene.add(d);
											if (index == types.length + 6) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(d, Decay.Mouldy.class); else com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(d, Decay.Rotten.class);
											return;
										}
									}
									GLog.w("Sem espaço ao lado.");
									return;
								}
								if (index == types.length + 3) {
									Mind.ensure(Dungeon.hero);
									Mind.lose(Dungeon.hero, 30);
									GLog.i("Mente: " + Math.round(Mind.value(Dungeon.hero)) + "%");
									if (Mind.value(Dungeon.hero) < Mind.DISTURBED) Mind.hallucinate(Dungeon.hero);
									return;
								}
								if (index == types.length + 5) {
									if (Dungeon.depth < 11 || Dungeon.depth > 14 || Dungeon.branch != 0) { GLog.w("Vá para um andar de 11 a 14 primeiro."); return; }
									if (!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.given()) {
										com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.seshpdTestGive();
										Mine.giveTools(Dungeon.hero);
									}
									Mine.elevator(Dungeon.hero, new com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition(Dungeon.level, Dungeon.hero.pos,
											com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT, Dungeon.depth, 1,
											com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_ENTRANCE), Dungeon.level);
									return;
								}
								if (index == types.length + 4) { Limbs.hurtArm(Dungeon.hero); Limbs.hurtLeg(Dungeon.hero); return; }
								if (index == types.length + 1) {
									com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith b = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith();
									for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
										int c = Dungeon.hero.pos + n;
										if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) {
											b.pos = c;
											GameScene.add(b);
											return;
										}
									}
									GLog.w("Sem espaço ao lado.");
									return;
								}
								if (index == types.length) {
									//a wandering rat 4-6 cells away, in view, to see the investigating "?"
									com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob r = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
									int best = -1;
									for (int c = 0; c < Dungeon.level.length(); c++) {
										int d = Dungeon.level.distance(c, Dungeon.hero.pos);
										if (d >= 4 && d <= 6 && Dungeon.level.heroFOV[c] && Dungeon.level.passable[c]
												&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) { best = c; break; }
									}
									if (best < 0) { GLog.w("Sem espaço livre à vista, a 4-6 passos."); return; }
									r.pos = best;
									r.state = r.WANDERING;
									GameScene.add(r);
									return;
								}
								com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m =
										(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) com.watabou.utils.Reflection.newInstance(types[index]);
								for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
									int c = Dungeon.hero.pos + n;
									if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null) {
										m.pos = c;
										m.state = m.HUNTING;
										GameScene.add(m);
										break;
									}
								}
							}
						});
					}
				};
				add(mob);
				mob.setRect(0, pos, width, BTN_H);
				pos = mob.bottom() + GAP;

				RedButton map = new RedButton("revelar mapa", 7) {
					@Override
					protected void onClick() {
						for (int i = 0; i < Dungeon.level.length(); i++) {
							Dungeon.level.mapped[i] = true;
							Dungeon.level.visited[i] = true;
						}
						com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
						//958: also print the map to the log (# wall, . floor, + door, ^ trap, ~ water, " grass)
						com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
						for (int y = 0; y < l.height(); y++) {
							StringBuilder sb = new StringBuilder("[MAP] ");
							for (int x = 0; x < l.width(); x++) {
								int c = x + y * l.width(), t = l.map[c];
								char ch;
								if (c == Dungeon.hero.pos) ch = '@';
								else if (l.traps.get(c) != null) ch = '^';
								else if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR || t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR || t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR) ch = '+';
								else if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER) ch = '~';
								else if (l.passable[c]) ch = '.';
								else if (l.solid[c]) ch = '#';
								else ch = ' ';
								sb.append(ch);
							}
							System.out.println(sb);
						}
						hide();
					}
				};
				add(map);
				map.setRect(0, pos, width, BTN_H);
				pos = map.bottom() + GAP;
			
			pos = backButton(this, pos, width);
			resize(width, (int) pos);
		}
	}

	public static class WndConstants extends Window {
		public WndConstants() {
			super();
			int width = width();
			IconTitle title = new IconTitle(Icons.BUFFS.get(), "Efeitos constantes");
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 3;
			RenderedTextBlock note = PixelScene.renderTextBlock("Marcados ficam sempre ativos no herói, até desmarcar.", 6);
			note.maxWidth(width);
			add(note);
			note.setPos(0, pos);
			pos = note.bottom() + 3;
			for (int i = 0; i < ConstantEffects.NAMES.length; i++) {
				final int idx = i;
				CheckBox cb = new CheckBox(ConstantEffects.NAMES[i]) {
					@Override
					protected void onClick() {
						super.onClick();
						ConstantEffects.toggle(Dungeon.hero, idx, checked());
					}
				};
				cb.checked(ConstantEffects.has(Dungeon.hero, i));
				add(cb);
				cb.setRect(0, pos, width, BTN_H);
				pos = cb.bottom() + GAP;
			}
			resize(width, (int) pos - GAP);
		}
	}

	// ---------------------------------------------------------------- Itens

	public static class WndItems extends Window {

		public WndItems() {
			super();
			int width = width();

			IconTitle title = new IconTitle(Icons.BACKPACK.get(), "Itens");
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 4;

			pos = bigButton(this, "Criar item", Icons.PLUS.get(), pos, width, new Runnable() {
				public void run() { GameScene.show(new WndSpawnCategory()); }
			});
			pos = bigButton(this, "Inventário", Icons.BACKPACK_LRG.get(), pos, width, new Runnable() {
				public void run() { pickToEdit(); }
			});
			pos = bigButton(this, "Identificar a mochila", Icons.MAGNIFY.get(), pos, width, new Runnable() {
				public void run() {
					for (Item i : Dungeon.hero.belongings) i.identify();
					Item.updateQuickslot();
					GLog.p("Todos os itens da mochila foram identificados.");
				}
			});
			//975: clear out whatever piled up (e.g. items an older version let out of the test map); keeps what is worn and the bags
			pos = bigButton(this, "Esvaziar mochila", Icons.CLOSE.get(), pos, width, new Runnable() {
				public void run() {
					GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(Icons.CLOSE.get(), "Esvaziar mochila",
							"Apaga tudo o que está na mochila e nas bolsas. Fica o que está equipado e as próprias bolsas. Não dá para desfazer.",
							"Esvaziar", "Cancelar") {
						@Override protected void onSelect(int index) {
							if (index != 0) return;
							int n = 0;
							for (Item i : new java.util.ArrayList<>(Dungeon.hero.belongings.backpack.items)) n += WndEditItem.clearItem(i);
							Item.updateQuickslot();
							GLog.w("Mochila esvaziada: " + n + " itens apagados.");
						}
					});
				}
			});

			pos = backButton(this, pos, width);
			resize(width, (int) pos);
		}
	}

	static void pickToEdit() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() { return "Escolha o item para editar"; }

			@Override
			public boolean itemSelectable(Item item) { return true; }

			@Override
			public void onSelect(Item item) {
				if (item != null) GameScene.show(new WndEditItem(item));
			}
		});
	}

	// ---------------------------------------------------------------- editar item

	public static class WndEditItem extends Window {

		public WndEditItem(final Item item) {
			super();
			final int width = width();
			final Hero hero = Dungeon.hero;

			final IconTitle title = new IconTitle(item);
			title.label(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(item.name()));
			title.setRect(0, 0, width, 0);
			add(title);
			float pos = title.bottom() + 4;

			if (item instanceof EquipableItem && ((EquipableItem) item).isEquipped(hero)) {
				RenderedTextBlock eq = PixelScene.renderTextBlock("(equipado)", 6);
				add(eq);
				eq.setPos((width - eq.width()) / 2f, pos);
				pos = eq.bottom() + 3;
			}

			if (item.stackable) {
				SeshpdStepper s = new SeshpdStepper("Quantidade", "", 1, WndSpawnItem.MAX_QTY,
						Math.min(item.quantity(), WndSpawnItem.MAX_QTY), 10, new SeshpdStepper.Listener() {
					public void onChange(int v) {
						item.quantity(v);
						Item.updateQuickslot();
						title.icon(new ItemSprite(item));
					}
				});
				add(s);
				s.setRect(0, pos, width, SeshpdStepper.HEIGHT);
				pos = s.bottom() + 3;
			}

			if (SeshpdLevels.levelable(item)) {
				SeshpdStepper s = new SeshpdStepper("Nível", "+", 0, SeshpdLevels.max(item),
						Math.min(SeshpdLevels.get(item), SeshpdLevels.max(item)), 5, new SeshpdStepper.Listener() {
					public void onChange(int v) {
						SeshpdLevels.set(item, v);
						item.identify();
						title.icon(new ItemSprite(item));
						if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
					}
				});
				add(s);
				s.setRect(0, pos, width, SeshpdStepper.HEIGHT);
				pos = s.bottom() + 3;
			}

			RedButton del = new RedButton("Excluir item", 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndOptions(new ItemSprite(item), item.title(),
							"Excluir este item? Não dá para desfazer.", "Excluir", "Cancelar") {
						@Override
						protected void onSelect(int index) {
							if (index != 0) return;
							delete(item);
							WndEditItem.this.hide();
						}
					});
				}
			};
			del.icon(Icons.CLOSE.get());
			del.textColor(0xFF6666);
			add(del);
			del.setRect(0, pos, width, BTN_H);
			pos = del.bottom() + GAP;

			RedButton other = new RedButton("Editar outro item", 7) {
				@Override
				protected void onClick() { hide(); pickToEdit(); }
			};
			other.icon(Icons.BACKPACK.get());
			add(other);
			other.setRect(0, pos, width, BTN_H);
			pos = other.bottom();

			resize(width, (int) pos);
		}

		/** 975: deletes an item (or a bag's contents); worn items and the bags stay */
		static int clearItem(Item i) {
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) {
				int n = 0;
				for (Item j : new java.util.ArrayList<>(((com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) i).items)) n += clearItem(j);
				return n;
			}
			if (i instanceof EquipableItem && ((EquipableItem) i).isEquipped(Dungeon.hero)) return 0;
			i.detachAll(Dungeon.hero.belongings.backpack);
			Dungeon.quickslot.clearItem(i);
			return 1;
		}

		static void delete(Item item) {
			Hero hero = Dungeon.hero;
			String name = item.title();
			if (item instanceof EquipableItem && ((EquipableItem) item).isEquipped(hero)) {
				((EquipableItem) item).doUnequip(hero, false, false);
			}
			item.detachAll(hero.belongings.backpack);
			Dungeon.quickslot.clearItem(item);
			Item.updateQuickslot();
			GLog.w("Excluído: " + name);
		}
	}
}
