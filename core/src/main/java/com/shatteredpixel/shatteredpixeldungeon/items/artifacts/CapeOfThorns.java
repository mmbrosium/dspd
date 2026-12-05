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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class CapeOfThorns extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_CAPE;

		levelCap = 10;

		charge = 0;
		chargeCap = 100;
		cooldown = 0;

		defaultAction = "NONE"; //so it can be quickslotted
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Thorns();
	}
	
	@Override
	public void charge(Hero target, float amount) {
		if (cooldown == 0) {
			charge += Math.round(4*amount);
			updateQuickslot();
		}
		if (charge >= chargeCap){
			target.buff(Thorns.class).proc(0, null, null);
		}
	}
	
	@Override
	public String name() { return "Capa de espinhos"; }

	@Override
	public String desc() {
		//seshpd 958: placeholder text for the new function
		String desc = "Uma capa trançada com galhos de espinheiro. Ela não devolve o golpe: os espinhos _agarram_ quem chega perto.\n\n"
				+ "Os golpes que você recebe a deixam eriçada. Eriçada, ela prende por um instante e deixa lento quem te atacar corpo a corpo. "
				+ "Quanto mais prende, mais forte fica.\n\n_(função provisória)_";
		if (isEquipped( Dungeon.hero )) {
			desc += "\n\n";
			if (cooldown == 0)
				desc += "A capa está quieta. Carga: " + charge + "%.";
			else
				desc += "A capa está eriçada por mais " + cooldown + " turnos.";
		}

		return desc;
	}

	//seshpd 958: one cape per Pavor run, somewhere from floor 6 on
	public static boolean seshpdDropped = false;

	public static boolean seshpdShouldDrop() {
		if (seshpdDropped || !com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active() || Dungeon.depth < 6 || Dungeon.branch != 0) return false;
		if (Dungeon.depth >= 14 || Random.Int(5) == 0) { seshpdDropped = true; return true; }
		return false;
	}

	public class Thorns extends ArtifactBuff{

		@Override
		public boolean act(){
			if (cooldown > 0) {
				cooldown--;
				if (cooldown == 0) {
					GLog.w("Os espinhos da capa voltam a assentar.");
				}
				updateQuickslot();
			}
			spend(TICK);
			return true;
		}

		public int proc(int damage, Char attacker, Char defender){
			if (cooldown == 0){
				charge += damage*(0.5+level()*0.05);
				if (charge >= chargeCap){
					charge = 0;
					cooldown = 10+level();
					GLog.p("Os espinhos da capa se eriçam!");
				}
			}

			//seshpd 958 (placeholder): the thorns no longer reflect damage (that is the Thorns glyph's job).
			// While bristling, a melee attacker gets snagged: held in place and slowed. Each snag teaches the cape.
			if (cooldown != 0 && attacker != null && attacker.isAlive() && Dungeon.level.adjacent(attacker.pos, defender.pos)
					&& !attacker.properties().contains(Char.Property.IMMOVABLE)) {
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(attacker, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots.class, 1f + level() / 4f);
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(attacker, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple.class, 3f + level() / 2f);
				if (attacker.sprite != null) attacker.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL, "preso!");

				exp++;

				if (exp >= (level()+1)*3 && level() < levelCap){
					exp -= (level()+1)*3;
					upgrade();
					Catalog.countUse(CapeOfThorns.class);
					GLog.p("Os espinhos da capa ficam mais fortes.");
				}

			}
			updateQuickslot();
			return damage;
		}

		@Override
		public String name() { return "Espinhos eriçados"; }

		@Override
		public String desc() {
			return "Os espinhos da capa estão eriçados. Quem te atacar corpo a corpo fica preso e lento.\n\nTurnos restantes: " + dispTurns(cooldown) + ".";
		}

		@Override
		public int icon() {
			if (cooldown == 0)
				return BuffIndicator.NONE;
			else
				return BuffIndicator.THORNS;
		}

		@Override
		public void detach(){
			cooldown = 0;
			charge = 0;
			super.detach();
		}

	}


}
