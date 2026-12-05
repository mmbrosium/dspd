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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor;
import com.shatteredpixel.shatteredpixeldungeon.seshpd.Thirst;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;

import java.util.ArrayList;

public class Waterskin extends Item {

	private static final int MAX_VOLUME	= 20;

	//seshpd (Pavor e Inanição): the waterskin starts smaller and grows with use; fountain water is impure
	public static final String AC_PURIFY = "PURIFY";
	public static final String AC_WASH = "WASH";
	private boolean impure = false;
	private int sips = 0;

	public int maxVolume() {
		if (!Pavor.active()) return MAX_VOLUME;
		return Math.min(MAX_VOLUME, 10 + sips / 5);
	}

	public boolean impure() {
		return impure && volume > 0;
	}

	private static boolean nearAlchemy(Hero hero) {
		if (Dungeon.level.map[hero.pos] == Terrain.ALCHEMY) return true;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (Dungeon.level.insideMap(c) && Dungeon.level.map[c] == Terrain.ALCHEMY) return true;
		}
		return false;
	}

	/** fills from a fountain: free action, but the water is not clean */
	public void fillFromFountain() {
		if (volume >= maxVolume()) {
			GLog.i("O odre já está cheio.");
			return;
		}
		volume = maxVolume();
		impure = !com.shatteredpixel.shatteredpixeldungeon.seshpd.Keepsakes.cleanWater();
		GLog.i("Você enche o odre na fonte. A água parece turva...");
		updateQuickslot();
	}

	private static final String AC_DRINK	= "DRINK";

	private static final float TIME_TO_DRINK = 1f;

	private static final String TXT_STATUS	= "%d/%d";

	{
		image = ItemSpriteSheet.WATERSKIN;

		defaultAction = AC_DRINK;

		unique = true;
	}

	private int volume = 0;

	//seshpd 952: water for the flask and for saving meat
	public int seshpdVolume() { return volume; }
	public void seshpdUse(int n) { volume = Math.max(0, volume - n); updateQuickslot(); }

	private static final String VOLUME	= "volume";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VOLUME, volume );
		bundle.put( "seshpd_impure", impure );
		bundle.put( "seshpd_sips", sips );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		volume	= bundle.getInt( VOLUME );
		impure	= bundle.getBoolean( "seshpd_impure" );
		sips	= bundle.getInt( "seshpd_sips" );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (volume > 0) {
			actions.add( AC_DRINK );
		}
		if (Pavor.active() && impure() && nearAlchemy(hero)) {
			actions.add( AC_PURIFY );
		}
		if (Pavor.active() && volume >= 2 && (hero.buff(com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.Infection.class) != null
				|| hero.buff(com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.Parasites.class) != null)) {
			actions.add( AC_WASH );
		}
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_PURIFY )) {
			impure = false;
			hero.spend(TIME_TO_DRINK);
			hero.busy();
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			GLog.p("Você ferve a água no caldeirão. Agora ela está pura.");
			updateQuickslot();
			return;
		}

		if (action.equals( AC_WASH )) {
			if (volume >= 2 && com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.wash(hero, impure())) {
				volume -= 2;
				if (volume == 0) impure = false;
				hero.spend(TIME_TO_DRINK);
				hero.busy();
				hero.sprite.operate(hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.DRINK);
				updateQuickslot();
			}
			return;
		}

		if (action.equals( AC_DRINK ) && Pavor.active()) {
			drinkPavor(hero);
			return;
		}

		if (action.equals( AC_DRINK )) {

			if (volume > 0) {
				
				float missingHealthPercent = 1f - (hero.HP / (float)hero.HT);

				//each drop is worth 5% of total health
				float dropsNeeded = missingHealthPercent / 0.05f;

				//we are getting extra heal value, scale back drops needed accordingly
				if (dropsNeeded > 1.01f && VialOfBlood.delayBurstHealing()){
					dropsNeeded /= VialOfBlood.totalHealMultiplier();
				}

				//add extra drops if we can gain shielding
				int curShield = 0;
				if (hero.buff(Barrier.class) != null) curShield = hero.buff(Barrier.class).shielding();
				int maxShield = Math.round(hero.HT *0.2f*hero.pointsInTalent(Talent.SHIELDING_DEW));
				if (hero.hasTalent(Talent.SHIELDING_DEW)){
					float missingShieldPercent = 1f - (curShield / (float)maxShield);
					missingShieldPercent *= 0.2f*hero.pointsInTalent(Talent.SHIELDING_DEW);
					if (missingShieldPercent > 0){
						dropsNeeded += missingShieldPercent / 0.05f;
					}
				}

				//trimming off 0.01 drops helps with floating point errors
				int dropsToConsume = (int)Math.ceil(dropsNeeded - 0.01f);
				dropsToConsume = (int)GameMath.gate(1, dropsToConsume, volume);

				if (Dewdrop.consumeDew(dropsToConsume, hero, true)){
					volume -= dropsToConsume;
					Catalog.countUses(Dewdrop.class, dropsToConsume);

					hero.spend(TIME_TO_DRINK);
					hero.busy();

					Sample.INSTANCE.play(Assets.Sounds.DRINK);
					hero.sprite.operate(hero.pos);

					updateQuickslot();
				}


			} else {
				GLog.w( Messages.get(this, "empty") );
			}

		}
	}

	//seshpd: drinking quenches thirst and still heals like dew
	private void drinkPavor(Hero hero) {
		if (volume <= 0) {
			GLog.w( Messages.get(this, "empty") );
			return;
		}
		//in this challenge the waterskin only quenches thirst; it does not heal
		Thirst thirst = hero.buff(Thirst.class);
		int forThirst = thirst == null ? 0 : thirst.sipsNeeded();
		if (forThirst <= 0) {
			GLog.i("Você não está com sede agora.");
			return;
		}
		int sipsToUse = (int) GameMath.gate(1, forThirst, volume);

		thirst.quench(sipsToUse * Thirst.PER_SIP);
		GLog.i(sipsToUse == 1 ? "Você toma um gole d'água." : "Você toma " + sipsToUse + " goles d'água.");
		volume -= sipsToUse;
		int before = maxVolume();
		sips += sipsToUse;
		if (maxVolume() > before) GLog.p("O odre ficou mais folgado: agora cabem " + maxVolume() + " goles.");

		if (impure && Random.Int(10) == 0) {
			Buff.affect(hero, Poison.class).set(3 + Dungeon.scalingDepth() / 4f);
			GLog.n("A água estava contaminada!");
		}
		if (volume == 0) impure = false;

		hero.spend(TIME_TO_DRINK);
		hero.busy();
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
		updateQuickslot();
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_PURIFY)) return "PURIFICAR";
		if (action.equals(AC_WASH)) return "LAVAR FERIDA";
		return super.actionName(action, hero);
	}

	@Override
	public String info() {
		String info = super.info();
 		if (Pavor.active()) {
			//seshpd: replace the healing text, the waterskin only holds drinking water here
			info = desc() + "\n\nNeste desafio o odre guarda _água para beber_: mata a sede, mas não cura."
					+ "\n\nCabem " + maxVolume() + " goles (cresce conforme você bebe). "
					+ (volume == 0 ? "Está vazio." : impure ? "_A água está contaminada_: 1 em 10 de envenenar. \n\n_Como purificar:_ vá até o _caldeirão de alquimia_ do andar, fique em pé _ao lado dele_ (ou em cima), abra o odre e toque em _PURIFICAR_. A água ferve e fica limpa (1 turno)." : "A água está pura.");
		}

		if (Pavor.active()) return info;

		if (volume == 0){
			info += "\n\n" + Messages.get(this, "desc_water");
		} else {
			info += "\n\n" + Messages.get(this, "desc_heal");
		}

		if (isFull()){
			info += "\n\n" + Messages.get(this, "desc_full");
		}

		return info;
	}

	public void empty() {
		volume = 0;
		updateQuickslot();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public boolean isFull() {
		return volume >= maxVolume();
	}

	public void collectDew( Dewdrop dew ) {

		GLog.i( Messages.get(this, "collected") );
		volume += dew.quantity;
		if (volume >= maxVolume()) {
			volume = maxVolume();
			GLog.p( Messages.get(this, "full") );
		}

		updateQuickslot();
	}

	public void fill() {
		volume = maxVolume();
		updateQuickslot();
	}

	@Override
	public String status() {
		return Messages.format( TXT_STATUS, volume, maxVolume() );
	}

}
