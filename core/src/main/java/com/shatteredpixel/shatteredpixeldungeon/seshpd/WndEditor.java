/*
 * seshpd - in-game editor: change the hero and spawn items mid-run.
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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndEditor extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 170;
	private static final int BTN_H = 18;
	private static final int GAP = 2;

	private final int width;
	private float pos;
	private final RenderedTextBlock stats;

	public WndEditor() {
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(Icons.TALENT.get(), "Editor seshpd");
		title.setRect(0, 0, width, 0);
		add(title);
		pos = title.bottom() + 3;

		stats = PixelScene.renderTextBlock(6);
		stats.maxWidth(width);
		add(stats);
		stats.setPos(0, pos);
		pos += 20; // reserved for two lines of stats

		row(new Action("Curar tudo") {
			void run(Hero h) {
				h.HP = h.HT;
				Hunger hunger = h.buff(Hunger.class);
				if (hunger != null) hunger.satisfy(Hunger.STARVING);
			}
		}, new Action("+1 nível") {
			void run(Hero h) {
				h.earnExp(h.maxExp() - h.exp, PotionOfExperience.class);
			}
		});

		row(new Action("Vida máx -5") {
			void run(Hero h) {
				h.HTBoost -= 5;
				h.updateHT(false);
				h.HP = Math.min(h.HP, h.HT);
			}
		}, new Action("Vida máx +5") {
			void run(Hero h) {
				h.HTBoost += 5;
				h.updateHT(true);
			}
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

		RedButton identify = new RedButton("Identificar a mochila") {
			@Override
			protected void onClick() {
				for (Item i : Dungeon.hero.belongings) i.identify();
				Item.updateQuickslot();
				refresh();
			}
		};
		identify.icon(Icons.MAGNIFY.get());
		add(identify);
		identify.setRect(0, pos, width, BTN_H);
		pos = identify.bottom() + GAP;

		//debug builds only (desktop testing): preview each death animation
		if (com.watabou.utils.DeviceCompat.isDebug()) {
			RedButton die = new RedButton("[teste] animações de morte") {
				@Override
				protected void onClick() {
					hide();
					final SeshpdDeath.Kind[] kinds = SeshpdDeath.Kind.values();
					String[] names = new String[kinds.length];
					for (int i = 0; i < kinds.length; i++) names[i] = kinds[i].name();
					GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
							"Teste", "Escolha a morte:", names) {
						@Override
						protected void onSelect(int index) {
							SeshpdDeath.forced = kinds[index];
							Dungeon.hero.HP = 0;
							Dungeon.hero.die(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat());
						}
					});
				}
			};
			add(die);
			die.setRect(0, pos, width, BTN_H);
			pos = die.bottom() + GAP;
		}

		RedButton spawn = new RedButton("Criar item...") {
			@Override
			protected void onClick() {
				GameScene.show(new WndSpawnCategory());
			}
		};
		spawn.icon(Icons.BACKPACK.get());
		spawn.textColor(TITLE_COLOR);
		add(spawn);
		spawn.setRect(0, pos, width, BTN_H + 2);
		pos = spawn.bottom();

		resize(width, (int) pos);
		refresh();
	}

	private abstract class Action extends RedButton {
		Action(String label) {
			super(label, 7);
		}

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
