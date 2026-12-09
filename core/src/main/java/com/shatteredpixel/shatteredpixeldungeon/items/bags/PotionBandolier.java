/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class PotionBandolier extends Bag {

	{
		image = ItemSpriteSheet.BANDOLIER;
	}

	@Override
	public boolean canHold( Item item ) {
		if (item instanceof Potion || item instanceof LiquidMetal || item instanceof Waterskin
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing960.HealPotion   //seshpd 960
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Drinks.Drink   //962: drinks
				|| item.getClass().getEnclosingClass() == com.shatteredpixel.shatteredpixeldungeon.seshpd.Oil.class
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.WearFixer.PolishCream){
			return super.canHold(item);
		} else {
			return false;
		}
	}

	public int capacity(){
		return com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active() ? 38 : 19; //seshpd 959: twice the room; 966 vanilla gate
	}

	@Override
	public int value() {
		return 40;
	}

}
