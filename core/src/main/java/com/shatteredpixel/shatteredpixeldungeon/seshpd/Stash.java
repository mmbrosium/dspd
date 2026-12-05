package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** 958: the chest of the safe rooms. One chest, shared by every safe room of the run. */
public class Stash {

	public static final int SIZE = 12;
	public static ArrayList<Item> items = new ArrayList<>();

	public static void open(final Hero hero) {
		//958: may be called from the actor thread (searching the chest); windows are built on the render thread
		com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {
			@Override public void call() { openNow(hero); }
		});
	}

	private static void openNow(final Hero hero) {
		String[] opts = new String[]{"Guardar um item", "Pegar um item (" + items.size() + "/" + SIZE + ")", "Fechar"};
		GameScene.show(new WndOptions(new ItemSprite(ItemSpriteSheet.CHEST), "Baú",
				"O mesmo baú espera em todos os quartos seguros. Cabem " + SIZE + " itens (pilhas contam como um).", opts) {
			@Override
			protected boolean enabled(int index) {
				return index != 1 || !items.isEmpty();
			}
			@Override
			protected void onSelect(int index) {
				if (index == 0) store(hero);
				else if (index == 1) take(hero);
			}
		});
	}

	private static void store(final Hero hero) {
		if (items.size() >= SIZE) { GLog.w("O baú está cheio."); return; }
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Guardar no baú"; }
			@Override public boolean itemSelectable(Item item) { return !item.isEquipped(hero) && !(item instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) && !item.unique; }
			@Override
			public void onSelect(Item item) {
				if (item == null) return;
				Item it = item.detachAll(hero.belongings.backpack);
				for (Item s : items) {
					if (s.isSimilar(it) && it.stackable) { s.quantity(s.quantity() + it.quantity()); it = null; break; }
				}
				if (it != null) items.add(it);
				Item.updateQuickslot();
				GLog.i("Você guarda " + item.name() + " no baú.");
				open(hero);
			}
		});
	}

	private static void take(final Hero hero) {
		final String[] names = new String[items.size() + 1];
		for (int i = 0; i < items.size(); i++) names[i] = items.get(i).title();
		names[items.size()] = "Voltar";
		GameScene.show(new WndOptions(new ItemSprite(ItemSpriteSheet.CHEST), "Pegar do baú", "Qual item?", names) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= items.size()) { open(hero); return; }
				Item it = items.get(index);
				if (it.doPickUp(hero, hero.pos)) {
					items.remove(index);
					GLog.i("Você pega " + it.title() + " do baú.");
				} else {
					GLog.w("Não cabe na mochila.");
				}
				open(hero);
			}
		});
	}

	public static void reset() { items = new ArrayList<>(); }

	public static void save(Bundle b) { b.put("seshpd_stash", items); }

	public static void load(Bundle b) {
		items = new ArrayList<>();
		if (!b.contains("seshpd_stash")) return;
		for (Bundlable o : b.getCollection("seshpd_stash")) items.add((Item) o);
	}
}
