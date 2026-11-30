/*
 * seshpd - extra armour.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class LeatherPlateArmor extends Armor {

	{
		image = ItemSpriteSheet.LEATHER_PLATE;
		weight = Weight.LIGHT;
	}

	public LeatherPlateArmor() {
		super( 4 );
	}

}
