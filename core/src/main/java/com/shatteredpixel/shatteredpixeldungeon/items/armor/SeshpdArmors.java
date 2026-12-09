/*
 * seshpd - armour lists by strength tier, and the starting armour of each hero.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class SeshpdArmors {

	/** index 0 = tier 1 (10 str) ... index 4 = tier 5 (18 str) */
	public static final Class<?>[][] TIERS = new Class<?>[][]{
			{ClothArmor.class, PaddedArmor.class, YellowRobes.class, MantleArmor.class, BrownTunic.class, LightCloak.class},
			{LeatherArmor.class, LeatheretteArmor.class, HideArmor.class, LeatherMailArmor.class},
			{MailArmor.class, BreastplateArmor.class, LeatherScaleArmor.class},
			{ScaleArmor.class, LeatherPlateArmor.class, BrigandineArmor.class},
			{PlateArmor.class, DragonScaleArmor.class}
	};

	/** A random armour of the given tier (1-5), not yet randomised/identified. */
	public static Armor ofTier(int tier) {
		Class<?>[] options = TIERS[Math.max(1, Math.min(5, tier)) - 1];
		return (Armor) Reflection.newInstance(options[Random.Int(options.length)]);
	}

	public static Armor starting(HeroClass cl) {
		switch (cl) {
			case WARRIOR:  return new PaddedArmor();
			case MAGE:     return new YellowRobes();
			case ROGUE:    return new MantleArmor();
			case HUNTRESS: return new LightCloak();
			case CLERIC:   return new BrownTunic();
			case DUELIST: default: return new ClothArmor();
		}
	}

	/** Warrior and Duelist are "heavy" heroes, everyone else is "light". */
	public static boolean heavyClass(HeroClass cl) {
		return cl == HeroClass.WARRIOR || cl == HeroClass.DUELIST;
	}

	/** The Huntress wearing her light cloak uses a dedicated row (7) of her sprite sheet. */
	public static boolean lightCloakLook(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.HUNTRESS
				&& hero.buff(HeroDisguise.class) == null
				&& hero.belongings.armor() instanceof LightCloak;
	}

	// ---------------- per-armour looks on the hero sprite ----------------
	// Rows 8..20 of each hero sheet hold one look per seshpd armour (same order as below).
	// Only classes listed in LOOK_CLASSES have those rows drawn so far; others fall back to the tier row.

	public static final Class<?>[] LOOK_ORDER = {
			PaddedArmor.class, YellowRobes.class, MantleArmor.class, BrownTunic.class, LightCloak.class,
			LeatheretteArmor.class, HideArmor.class, LeatherMailArmor.class,
			BreastplateArmor.class, LeatherScaleArmor.class,
			LeatherPlateArmor.class, BrigandineArmor.class,
			DragonScaleArmor.class
	};

	public static final java.util.EnumSet<HeroClass> LOOK_CLASSES = java.util.EnumSet.allOf(HeroClass.class); //958: every hero (tools/armorlooks_all.py)

	/** Sprite row for the hero's current armour, or -1 to use the normal tier row. */
	public static int lookRow(Hero hero) {
		if (hero == null || hero.buff(HeroDisguise.class) != null) return -1;
		if (lightCloakLook(hero)) return 7;
		return lookRow(hero.heroClass, hero.belongings.armor());
	}

	public static int lookRow(HeroClass cl, Armor a) {
		if (a == null || !LOOK_CLASSES.contains(cl)) return -1;
		for (int i = 0; i < LOOK_ORDER.length; i++) {
			if (LOOK_ORDER[i] == a.getClass()) return 8 + i;
		}
		return -1;
	}

	/** Row to draw: the armour's own look if there is one, else the tier row. */
	public static int spriteRow(Hero hero) {
		int r = lookRow(hero);
		return r >= 0 ? r : hero.tier();
	}

	// ---------------- "keepsake" bonuses of the starting armours ----------------
	// Each starting armour gives a small extra bonus, but only to the hero it belongs to.

	/** True if the hero is wearing their own starting armour of the given class. */
	public static boolean ownerBonus(Hero hero, Class<? extends Armor> cls) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return false; //966 vanilla gate
		if (hero == null || hero.belongings.armor() == null) return false;
		return hero.belongings.armor().getClass() == cls && starting(hero.heroClass).getClass() == cls;
	}

	public static boolean isKeepsake(Armor a) {
		for (HeroClass cl : HeroClass.values()) if (starting(cl).getClass() == a.getClass()) return true;
		return false;
	}

	/** Short description of the keepsake bonus, for the armour info. */
	public static String keepsakeDesc(Armor a) {
		for (HeroClass cl : HeroClass.values()) {
			if (starting(cl).getClass() != a.getClass()) continue;
			String who = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(cl.title());
			String bonus;
			switch (cl) {
				case WARRIOR:  bonus = "protege ainda mais e não reduz sua esquiva"; break;
				case MAGE:     bonus = "suas varinhas recuperam um pouco de carga enquanto você caminha"; break;
				case ROGUE:    bonus = "enquanto estiver invisível, você se move 25% mais rápido"; break;
				case DUELIST:  bonus = "ataques surpresa causam um pouco mais de dano"; break;
				case CLERIC:   bonus = "seus artefatos recuperam um pouco de carga enquanto você caminha"; break;
				case HUNTRESS: default: bonus = "andar na grama às vezes revela uma semente (no máximo 2 por andar)"; break;
			}
			return "_Lembrança de casa (" + who + "):_ " + Character.toUpperCase(bonus.charAt(0)) + bonus.substring(1)
					+ ". Só funciona com quem a trouxe de casa.";
		}
		return null;
	}

	private static float stepWand = 0, stepArtifact = 0;

	/** Called by Hero.move after every step the hero takes (not affected by speed effects). */
	public static void onStep(Hero hero, int oldTerrain) {
		if (ownerBonus(hero, YellowRobes.class)) {
			// 1/10 of a charge every 10 steps, to one wand that isn't full
			stepWand += 0.01f;
			if (stepWand >= 0.1f) {
				stepWand = 0;
				ArrayList<Wand> wands = new ArrayList<>();
				for (Item i : hero.belongings) {
					if (i instanceof Wand && ((Wand) i).curCharges < ((Wand) i).maxCharges) wands.add((Wand) i);
				}
				if (!wands.isEmpty()) {
					Random.element(wands).gainCharge(0.1f);
					Item.updateQuickslot();
				}
			}
		}
		if (ownerBonus(hero, BrownTunic.class)) {
			// one turn of artifact recharge every 10 steps
			stepArtifact += 0.1f;
			if (stepArtifact >= 1f) {
				stepArtifact = 0;
				ArrayList<Artifact.ArtifactBuff> arts = new ArrayList<>();
				for (Buff b : hero.buffs()) {
					if (b instanceof Artifact.ArtifactBuff && !((Artifact.ArtifactBuff) b).isCursed()) {
						arts.add((Artifact.ArtifactBuff) b);
					}
				}
				if (!arts.isEmpty()) {
					Random.element(arts).charge(hero, 1f);
					Item.updateQuickslot();
				}
			}
		}
		if (ownerBonus(hero, LightCloak.class) && Dungeon.level != null) {
			int t = Dungeon.level.map[hero.pos];
			boolean grass = t == Terrain.GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.HIGH_GRASS
					|| oldTerrain == Terrain.HIGH_GRASS;
			if (grass) {
				CloakSeeds tracker = Buff.affect(hero, CloakSeeds.class);
				if (tracker.depth != Dungeon.depth) { tracker.depth = Dungeon.depth; tracker.found = 0; }
				float chance = oldTerrain == Terrain.HIGH_GRASS ? 0.03f : 0.015f;
				if (tracker.found < 2 && Random.Float() < chance) {
					tracker.found++;
					Dungeon.level.drop(Generator.random(Generator.Category.SEED), hero.pos).sprite.drop();
					//green version of the scroll of terror's flare
					if (hero.sprite != null) new Flare(5, 32).color(0x33FF55, true).show(hero.sprite, 2f);
					GLog.i("Sua capa se enrosca na grama e traz uma semente.");
				}
			}
		}
	}

	/** Remembers how many cloak seeds were found on the current floor. */
	public static class CloakSeeds extends Buff {
		{ revivePersists = true; }
		public int depth = -1, found = 0;
		@Override
		public boolean act() { spend(TICK * 1000); return true; }
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("depth", depth);
			bundle.put("found", found);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			depth = bundle.getInt("depth");
			found = bundle.getInt("found");
		}
	}
}
