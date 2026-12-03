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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class RatSprite extends MobSprite {
	
	public RatSprite() {
		super();
		build( Assets.Sprites.RAT, 0 );
		play( idle );
	}

	private void build( Object tex, int o ) {
		texture( tex );
		
		TextureFilm frames = new TextureFilm( texture, 16, 15 );
		
		idle = new Animation( 2, true );
		idle.frames( frames, o+0, o+0, o+0, o+1 );
		
		run = new Animation( 10, true );
		run.frames( frames, o+6, o+7, o+8, o+9, o+10 );
		
		attack = new Animation( 15, false );
		attack.frames( frames, o+2, o+3, o+4, o+5, o+0 );
		
		die = new Animation( 10, false );
		die.frames( frames, o+11, o+12, o+13, o+14 );
	}

	//951 (Pavor): ordinary rats come in a few looks (same rat, other colours)
	@Override
	public void link( com.shatteredpixel.shatteredpixeldungeon.actors.Char ch ) {
		super.link( ch );
		int v = com.shatteredpixel.shatteredpixeldungeon.seshpd.MobLooks.variant( ch, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat.class );
		if (v > 0) {
			build( com.shatteredpixel.shatteredpixeldungeon.seshpd.MobLooks.RATS, (v - 1) * 16 );
			play( idle );
		}
	}
}
