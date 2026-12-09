/*
 * seshpd - every armour (except the starting and the class armours) has one trait of its own, so that turning one
 * armour into another with a scroll of transmutation is a real choice. Also holds the armour transmutation itself.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class SeshpdArmorPerks {

	/** the hero's worn armour is exactly this kind */
	public static boolean wearing(Char ch, Class<? extends Armor> cls) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return false; //966 vanilla gate
		if (!(ch instanceof Hero)) return false;
		Armor a = ((Hero) ch).belongings.armor();
		return a != null && a.getClass() == cls;
	}

	/** one short line shown in the armour's description */
	public static String desc(Armor a) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return null; //966 vanilla gate
		String t = null;
		if      (a instanceof LeatherArmor)      t = "Leve e justa: +20% de esquiva.";
		else if (a instanceof LeatheretteArmor)  t = "Leve como nada: pede 1 de força a menos.";
		else if (a instanceof HideArmor)         t = "Quente: frio e congelamento duram metade e causam metade do dano.";
		else if (a instanceof LeatherMailArmor)  t = "Anéis no couro: sangramento e laceração causam metade do dano.";
		else if (a instanceof LeatherScaleArmor) t = "Escorregadia: ser aleijado ou preso por raízes e teias dura só 1/4 do tempo "
				+ "(arredondado para baixo; 4 turnos viram 1).";
		else if (a instanceof MailArmor)         t = "Elos que espalham o golpe: todo dano recebido é 33% menor.";
		else if (a instanceof BreastplateArmor)  t = "Coração protegido: com metade da vida ou menos, -25% de dano físico e -10% de "
				+ "dano mágico. Com 1/3 da vida ou menos, -50% físico e -25% mágico. Armadilhas não contam.";
		else if (a instanceof ScaleArmor)        t = "Pele de lagarto: veneno, gás tóxico, ácido e corrosão têm efeito 75% menor; "
				+ "sangramento e feridas, 25% menor.";
		else if (a instanceof LeatherPlateArmor) t = "Moldada ao corpo: com menos de metade da vida, ataca 15% mais rápido. "
				+ "Com mais da metade, fome e sede sobem 33% mais devagar.";
		else if (a instanceof BrigandineArmor)   t = "Furtiva: um ataque surpresa, ou o primeiro golpe num inimigo novo, vem com "
				+ "um golpe extra de metade do dano, sem gastar turno.";
		else if (a instanceof PlateArmor)        t = "Inabalável: laceração não te afeta, seu dano é 10% maior e todo dano físico "
				+ "ou mágico recebido é 20% menor.";
		else if (a instanceof DragonScaleArmor)  t = "Escamas de dragão: terror, pavor e pânico não te afetam. Fogo dura e queima 75% menos.";
		return t == null ? null : "_Atributo único_ - " + t;
	}

	// ---------------------------------------------------------------- hooks

	private static Armor worn(Char ch) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return null; //966 vanilla gate
		return ch instanceof Hero ? ((Hero) ch).belongings.armor() : null;
	}

	/** Char.resist: multiplier for effects and the damage they cause */
	public static float resist(Char ch, Class effect) {
		Armor a = worn(ch);
		if (a == null) return 1f;
		Class<?> k = a.getClass();
		if (k == HideArmor.class && (Chill.class.isAssignableFrom(effect) || Frost.class.isAssignableFrom(effect))) return 0.5f;
		if (k == LeatherMailArmor.class && (Bleeding.class.isAssignableFrom(effect)
				|| com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.Laceration.class.isAssignableFrom(effect))) return 0.5f;
		if (k == ScaleArmor.class) {
			for (Class<?> c : new Class<?>[]{Poison.class, ToxicGas.class, Corrosion.class, CorrosiveGas.class, Ooze.class})
				if (c.isAssignableFrom(effect)) return 0.25f;
			if (Bleeding.class.isAssignableFrom(effect)
					|| com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.Dot.class.isAssignableFrom(effect)) return 0.75f;
		}
		if (k == DragonScaleArmor.class && (Burning.class.isAssignableFrom(effect) || Fire.class.isAssignableFrom(effect))) return 0.25f;
		return 1f;
	}

	/** Char.isImmune */
	public static boolean immune(Char ch, Class effect) {
		Armor a = worn(ch);
		if (a == null) return false;
		if (a.getClass() == PlateArmor.class
				&& com.shatteredpixel.shatteredpixeldungeon.seshpd.Wounds.Laceration.class.isAssignableFrom(effect)) return true;
		if (a.getClass() == DragonScaleArmor.class
				&& (Terror.class.isAssignableFrom(effect) || Dread.class.isAssignableFrom(effect))) return true;
		return false;
	}

	/** Moodles.Panic: dragon scale keeps the hero calm */
	public static boolean noPanic(Char ch) {
		return wearing(ch, DragonScaleArmor.class);
	}

	/** Hero.defenseSkill */
	public static float evasionMult(Char ch) {
		return wearing(ch, LeatherArmor.class) ? 1.2f : 1f;
	}

	/** Armor.STRReq */
	public static int strBonus(Armor a) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return 0; //966 vanilla gate
		return a instanceof LeatheretteArmor ? 1 : 0;
	}

	private static boolean isMagic(Object src) {
		return src != null && !(src instanceof com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap)
				&& com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic.RESISTS.contains(src.getClass());
	}

	/** Hero.damage: damage the hero takes, after armour */
	public static float incoming(Hero h, float dmg, Object src) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return dmg; //966 vanilla gate
		Armor a = h.belongings.armor();
		if (a == null || dmg <= 0 || src == null) return dmg;
		boolean physical = src instanceof Char;
		boolean magic = isMagic(src);
		Class<?> k = a.getClass();
		if (k == MailArmor.class && !(src instanceof Hunger)
				&& !(src instanceof com.shatteredpixel.shatteredpixeldungeon.seshpd.Thirst)) {
			dmg *= 0.67f;
		} else if (k == BreastplateArmor.class && (physical || magic)) {
			float hp = h.HP / (float) h.HT;
			if (hp <= 1 / 3f)      dmg *= physical ? 0.5f : 0.75f;
			else if (hp <= 0.5f)   dmg *= physical ? 0.75f : 0.9f;
		} else if (k == PlateArmor.class && (physical || magic)) {
			dmg *= 0.8f;
		}
		return dmg;
	}

	/** Hero.attackProc: damage the hero deals */
	public static int outgoing(Hero h, Char enemy, int dmg) {
		if (wearing(h, PlateArmor.class)) dmg = Math.round(dmg * 1.1f);
		return dmg;
	}

	/** Hero.attackDelay */
	public static float attackDelayMult(Hero h) {
		return wearing(h, LeatherPlateArmor.class) && h.HP * 2 < h.HT ? 1f / 1.15f : 1f;
	}

	/** Hunger and Thirst: how fast they go up */
	public static float hungerMult(Char ch) {
		return wearing(ch, LeatherPlateArmor.class) && ch.HP * 2 > ch.HT ? 0.67f : 1f;
	}

	/** Buff.affect / prolong: the leather scales shrug off crippling and roots */
	public static boolean shrugs(Char ch, Class<?> buff) {
		return wearing(ch, LeatherScaleArmor.class) && (Cripple.class.isAssignableFrom(buff) || Roots.class.isAssignableFrom(buff));
	}

	public static float buffDuration(Char ch, Class<?> buff, float duration) {
		if (!shrugs(ch, buff)) return duration;
		float r = duration * 0.25f;
		float whole = (float) Math.floor(r);
		return (r - whole > 0.5f) ? whole + 1 : whole;      // 0.5 still rounds down, 0.51 rounds up
	}

	/** Burning.reignite */
	public static float burnDuration(Char ch, float duration) {
		return wearing(ch, DragonScaleArmor.class) ? duration * 0.25f : duration;
	}

	// brigandine: a surprise attack, or the first blow on a new enemy, brings an extra half-damage blow
	private static boolean bruneaPending = false;

	/** Hero.attackProc, before the hit lands */
	public static void bruneaCheck(Hero h, Char enemy) {
		bruneaPending = false;
		if (!wearing(h, BrigandineArmor.class) || !(enemy instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob)) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m = (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) enemy;
		if (m.surprisedBy(h) || !m.seshpdHeroHit) bruneaPending = true;
		m.seshpdHeroHit = true;
	}

	/** Char.attack, right after the hero's hit landed */
	public static void bruneaBonus(Char attacker, Char enemy, int dealt) {
		if (!bruneaPending || !(attacker instanceof Hero)) return;
		bruneaPending = false;
		int bonus = dealt / 2;
		if (bonus <= 0 || !enemy.isAlive()) return;
		Char.seshpdHitIcon(com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HIT_SUPR + 18);   // white "!" = extra blow
		enemy.damage(bonus, attacker);
	}

	// ---------------------------------------------------------------- transmutation

	public static String article(HeroClass cl) {
		return (cl == HeroClass.HUNTRESS || cl == HeroClass.DUELIST || cl == HeroClass.CLERIC) ? "a" : "o";
	}

	/** why this armour can't be transmuted, or null if it can */
	public static String refusal(Armor a) {
		if (a instanceof ClassArmor) {
			HeroClass cl = Dungeon.hero != null ? Dungeon.hero.heroClass : HeroClass.WARRIOR;
			String t = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase(cl.title());
			return "Você não pode fugir do destino de ser " + article(cl) + " " + t + "!";
		}
		if (SeshpdArmors.isKeepsake(a)) {
			return "Essa armadura veio de casa com você. A magia escorrega nela e não muda nada.";
		}
		if (options(a).isEmpty()) return "Não existe outra armadura desse tipo para virar.";
		return null;
	}

	private static ArrayList<Class<?>> options(Armor a) {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Class<?> c : SeshpdArmors.TIERS[Math.max(1, Math.min(5, a.tier)) - 1]) {
			if (c == a.getClass()) continue;
			boolean keepsake = false;
			for (HeroClass cl : HeroClass.values()) if (SeshpdArmors.starting(cl).getClass() == c) keepsake = true;
			if (!keepsake) out.add(c);
		}
		return out;
	}

	/** another armour of the same strength, keeping level, glyphs, curse, wear and the warrior's seal */
	public static Armor transmute(Armor a) {
		ArrayList<Class<?>> opts = options(a);
		if (opts.isEmpty()) return a;
		Armor n = (Armor) Reflection.newInstance(opts.get(Random.Int(opts.size())));
		n.level(0);
		int level = a.trueLevel();
		if (level > 0) n.upgrade(level);
		else if (level < 0) n.degrade(-level);
		n.glyph = a.glyph;
		n.seshpdGlyph2 = a.seshpdGlyph2;
		n.glyphHardened = a.glyphHardened;
		n.curseInfusionBonus = a.curseInfusionBonus;
		n.masteryPotionBonus = a.masteryPotionBonus;
		n.levelKnown = a.levelKnown;
		n.cursedKnown = a.cursedKnown;
		n.cursed = a.cursed;
		n.augment = a.augment;
		n.seshpdWear = a.seshpdWear;
		n.seal = a.seal;
		a.seal = null;
		return n;
	}
}
