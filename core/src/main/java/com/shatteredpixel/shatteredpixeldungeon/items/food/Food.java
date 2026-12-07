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

package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Food extends Item {

	public static final float TIME_TO_EAT	= 3f;
	
	public static final String AC_EAT	= "EAT";
	
	public float energy = Hunger.HUNGRY;

	//seshpd 952: food that goes off (see seshpd.Fresh). Only meat, its dishes and fruits/vegetables.
	public int freshStage = 0, freshCharges = com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.CHARGES, freshSteps = 0;
	public boolean freshTouched = false;
	public int freshLeftAt = -1;
	//seshpd 960: a herb mixed in (1 red, 2 blue, 3 yellow) and the extra steps it gave
	public int freshHerb = 0, freshBonus = 0;

	/** steps per charge, 0 = never goes off */
	public float freshRate() { return 0; }
	/** feminine name? (for "arriscada"/"arriscado") */
	public boolean freshFem() { return true; }
	/** meat: can be saved with water + a herb */
	public boolean freshMeat() { return false; }
	
	{
		stackable = true;
		image = ItemSpriteSheet.RATION;

		defaultAction = AC_EAT;

		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_EAT );
		if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.savable(this)) actions.add( com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.AC_SAVE );
		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.AC_SAVE )) {
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.saveMeat(hero, this);
		}

		if (action.equals( AC_EAT )) {
			
			Food eaten = (Food) detach( hero.belongings.backpack );
			Catalog.countUse(getClass());
			
			satisfy(hero);
			GLog.i( Messages.get(this, "eat_msg") );
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.onEaten(hero, eaten == null ? this : eaten);
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing962.foodEaten(hero, eaten == null ? this : eaten); //962: food heals a little
			
			hero.sprite.operate( hero.pos );
			hero.busy();
			SpellSprite.show( hero, SpellSprite.FOOD );
			eatSFX();
			
			hero.spend( eatingTime() );

			Talent.onFoodEaten(hero, energy, this);
			
			Statistics.foodEaten++;
			Badges.validateFoodEaten();
			
		}
	}

	protected void eatSFX(){
		Sample.INSTANCE.play( Assets.Sounds.EAT );
	}

	protected float eatingTime(){
		if (Dungeon.hero.hasTalent(Talent.IRON_STOMACH)
			|| Dungeon.hero.hasTalent(Talent.ENERGIZING_MEAL)
			|| Dungeon.hero.hasTalent(Talent.MYSTICAL_MEAL)
			|| Dungeon.hero.hasTalent(Talent.INVIGORATING_MEAL)
			|| Dungeon.hero.hasTalent(Talent.FOCUSED_MEAL)
			|| Dungeon.hero.hasTalent(Talent.ENLIGHTENING_MEAL)){
			return TIME_TO_EAT - 2;
		} else {
			return TIME_TO_EAT;
		}
	}
	
	protected void satisfy( Hero hero ){
		float foodVal = energy * com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.energyMult(this);
		if (Dungeon.isChallenged(Challenges.NO_FOOD)){
			foodVal /= 3f;
		}

		Artifact.ArtifactBuff buff = hero.buff( HornOfPlenty.hornRecharge.class );
		if (buff != null && buff.isCursed()){
			foodVal *= 0.67f;
			GLog.n( Messages.get(Hunger.class, "cursedhorn") );
		}

		Buff.affect(hero, Hunger.class).satisfy(foodVal);
	}
	
	// ---- seshpd 952: freshness
	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.AC_SAVE)) return "SALVAR";
		return super.actionName(action, hero);
	}

	@Override
	public String name() {
		String n = super.name();
		if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.active(this) && freshStage > 0) {
			n += " " + com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.stageName(this);
		}
		if (freshHerb != 0) n += " com " + com.shatteredpixel.shatteredpixeldungeon.seshpd.Healing960.herbName(freshHerb);   //960
		return n;
	}

	@Override
	public int image() {
		if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.active(this)) {
			return com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.icon(image, freshStage);
		}
		return image;
	}

	@Override
	public String desc() {
		return super.desc() + com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.descLine(this);
	}

	@Override
	public boolean isSimilar(Item item) {
		if (!super.isSimilar(item)) return false;
		return !(item instanceof Food) || (((Food) item).freshStage == freshStage && ((Food) item).freshHerb == freshHerb);
	}

	@Override
	public Item merge(Item other) {
		if (other instanceof Food && isSimilar(other)) {
			Food o = (Food) other;
			freshCharges = Math.min(freshCharges, o.freshCharges);
			freshSteps = Math.max(freshSteps, o.freshSteps);
			freshTouched |= o.freshTouched;
			freshBonus = Math.min(freshBonus, o.freshBonus);
		}
		return super.merge(other);
	}

	@Override
	public boolean collect(com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag container) {
		freshTouched = true;   // in our hero's bag: it starts going off
		return super.collect(container);
	}

	@Override
	protected void onThrow(int cell) {
		super.onThrow(cell);
		com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.bait(this, cell);
	}

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		if (freshRate() > 0) {
			bundle.put("fresh_stage", freshStage);
			bundle.put("fresh_charges", freshCharges);
			bundle.put("fresh_steps", freshSteps);
			bundle.put("fresh_touched", freshTouched);
			bundle.put("fresh_left", freshLeftAt);
			bundle.put("fresh_herb", freshHerb);
			bundle.put("fresh_bonus", freshBonus);
		}
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("fresh_stage")) {
			freshStage = bundle.getInt("fresh_stage");
			freshCharges = bundle.getInt("fresh_charges");
			freshSteps = bundle.getInt("fresh_steps");
			freshTouched = bundle.getBoolean("fresh_touched");
			freshLeftAt = bundle.getInt("fresh_left");
			freshHerb = bundle.getInt("fresh_herb");
			freshBonus = bundle.getInt("fresh_bonus");
		}
	}

	//seshpd 952: rotten food is only good for bait, or 1 alchemy energy each
	@Override
	public int energyVal() {
		if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.active(this) && freshStage >= com.shatteredpixel.shatteredpixeldungeon.seshpd.Fresh.PODRE) return quantity;
		return super.energyVal();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public int value() {
		return 10 * quantity;
	}
}
