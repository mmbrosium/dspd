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
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class VelvetPouch extends Bag {

	{
		image = ItemSpriteSheet.POUCH;
	}

	@Override
	public boolean canHold( Item item ) {
		if (item instanceof Plant.Seed || item instanceof Runestone
				|| item instanceof GooBlob || item instanceof MetalShard
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Herb   //seshpd 960: herbs and junk
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing960.Junk
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing962.Powder || item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing962.Chew || item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing962.Rosemary || item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Food963.Spice   //962, 963
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.WearFixer.Whetstone){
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
		return 30;
	}

}
