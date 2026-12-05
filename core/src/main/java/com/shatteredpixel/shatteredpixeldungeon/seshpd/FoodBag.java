/*
 * seshpd 960 - Pavor e Inanição: a burlap sack for food (sold in shops while you have none).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class FoodBag extends Bag {

	{
		image = ItemSpriteSheet.SESHPD_FOOD_BAG;
	}

	@Override
	public boolean canHold(Item item) {
		return item instanceof Food && super.canHold(item);
	}

	@Override
	public int capacity() { return 19; }

	@Override
	public String name() { return "sacola de comida"; }

	@Override
	public String desc() {
		return "Uma sacola de estopa com um forro encerado por dentro. Guarda até " + capacity() + " tipos de _comida_, "
				+ "liberando espaço na mochila. A comida dentro dela continua estragando normalmente.";
	}

	@Override
	public int value() { return 30; }
}
