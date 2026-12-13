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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.Image;

public class BannerSprites {

	public enum  Type {
		TITLE_PORT,
		TITLE_GLOW_PORT,
		TITLE_LAND,
		TITLE_GLOW_LAND,
		BOSS_SLAIN,
		GAME_OVER,
	}

	/** 973b: the DSPD logo (Dread / and / Starvation / Pixel Dungeon), same frame in portrait and landscape */
	public static final String DSPD = "interfaces/banners_dspd.png";
	public static final int LOGO_W = 133, LOGO_H = 88;
	/** where "and" sits on the logo: left, right, bottom (the two flames go beside it) */
	public static final int AND_L = 49, AND_R = 84, AND_B = 43;

	public static Image get( Type type ) {
		if (type == Type.TITLE_PORT || type == Type.TITLE_LAND || type == Type.TITLE_GLOW_PORT || type == Type.TITLE_GLOW_LAND) {
			Image logo = new Image( DSPD );
			boolean glow = type == Type.TITLE_GLOW_PORT || type == Type.TITLE_GLOW_LAND;
			logo.frame( logo.texture.uvRect( glow ? LOGO_W : 0, 0, glow ? 2 * LOGO_W : LOGO_W, LOGO_H ) );
			return logo;
		}
		Image icon = new Image( Assets.Interfaces.BANNERS );
		switch (type) {
			case TITLE_PORT:
				icon.frame( icon.texture.uvRect( 0, 0, 139, 100 ) );
				break;
			case TITLE_GLOW_PORT:
				icon.frame( icon.texture.uvRect( 139, 0, 278, 100 ) );
				break;
			case TITLE_LAND:
				icon.frame( icon.texture.uvRect( 0, 100, 240, 157) );
				break;
			case TITLE_GLOW_LAND:
				icon.frame( icon.texture.uvRect( 240, 100, 480, 157 ) );
				break;
			case BOSS_SLAIN:
				icon.frame( icon.texture.uvRect( 0, 157, 127, 225 ) );
				break;
			case GAME_OVER:
				icon.frame( icon.texture.uvRect( 128, 157, 256, 192 ) );
				break;
		}
		return icon;
	}
}
