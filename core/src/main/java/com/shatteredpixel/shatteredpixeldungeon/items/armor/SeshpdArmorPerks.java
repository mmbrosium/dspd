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
		if (!(ch instanceof Hero)) return false;
		Armor a = ((Hero) ch).belongings.armor();
		return a != null && a.getClass() == cls;
	}

	/** one short line shown in the armour's description */
	public static String desc(Armor a) {
		String t = null;
		if      (a instanceof LeatherArmor)      t = "Passos macios: os inimigos demoram mais para notar você.";
		else if (a instanceof LeatheretteArmor)  t = "Leve como nada: pede 1 de força a menos.";
		else if (a instanceof HideArmor)         t = "Quente: resiste ao frio e ao congelamento. Com o Pavor, o cansaço vem 25% mais devagar.";
		else if (a instanceof LeatherMailArmor)  t = "Anéis no couro: resiste a sangramento e corta pela metade a chance de laceração.";
		else if (a instanceof LeatherScaleArmor) t = "Escorregadia: resiste a ser aleijado e a ficar preso por raízes e teias.";
		else if (a instanceof MailArmor)         t = "Elos que espalham o golpe: todo golpe recebido causa 1 de dano a menos (mais 1 a cada 3 melhorias).";
		else if (a instanceof BreastplateArmor)  t = "Coração protegido: com menos de 1/3 da vida, protege 50% mais.";
		else if (a instanceof ScaleArmor)        t = "Pele de lagarto: resiste a veneno, gás tóxico e ácido.";
		else if (a instanceof LeatherPlateArmor) t = "Moldada ao corpo: não aperta as feridas, a vida volta 20% mais rápido.";
		else if (a instanceof BrigandineArmor)   t = "Ágil: depois de esquivar, você fica rápido por um instante.";
		else if (a instanceof PlateArmor)        t = "Inabalável: resiste a paralisia, tontura e lentidão.";
		else if (a instanceof DragonScaleArmor)  t = "Escamas de dragão: resiste ao fogo.";
		return t == null ? null : "_Atributo único_ - " + t;
	}

	// ---------------------------------------------------------------- hooks

	/** Char.resist: extra 50% resistances from the hero's armour */
	public static float resist(Char ch, Class effect) {
		if (!(ch instanceof Hero)) return 1f;
		Armor a = ((Hero) ch).belongings.armor();
		if (a == null) return 1f;
		Class<?>[] list;
		if      (a.getClass() == HideArmor.class)         list = new Class<?>[]{Chill.class, Frost.class};
		else if (a.getClass() == LeatherMailArmor.class)  list = new Class<?>[]{Bleeding.class};
		else if (a.getClass() == LeatherScaleArmor.class) list = new Class<?>[]{Cripple.class, Roots.class};
		else if (a.getClass() == ScaleArmor.class)        list = new Class<?>[]{Poison.class, ToxicGas.class, Corrosion.class, CorrosiveGas.class, Ooze.class};
		else if (a.getClass() == PlateArmor.class)        list = new Class<?>[]{Paralysis.class, Vertigo.class, Slow.class};
		else if (a.getClass() == DragonScaleArmor.class)  list = new Class<?>[]{Burning.class, Fire.class};
		else return 1f;
		for (Class<?> c : list) if (c.isAssignableFrom(effect)) return 0.5f;
		return 1f;
	}

	/** Char.stealth */
	public static float stealth(Char ch) {
		return wearing(ch, LeatherArmor.class) ? 1f : 0f;
	}

	/** Armor.STRReq */
	public static int strBonus(Armor a) {
		return a instanceof LeatheretteArmor ? 1 : 0;
	}

	/** Armor.proc: flat reduction of every hit */
	public static int afterProc(Armor a, Char defender, int damage) {
		if (a instanceof MailArmor && wearing(defender, MailArmor.class)) {
			damage -= 1 + Math.max(0, a.buffedLvl()) / 3;
		}
		return Math.max(0, damage);
	}

	/** Armor.DRMax: the breastplate guards a wounded hero better */
	public static int drMax(Armor a, int max) {
		Hero h = Dungeon.hero;
		if (a instanceof BreastplateArmor && h != null && h.belongings.armor() == a && h.HP * 3 < h.HT) {
			return Math.round(max * 1.5f);
		}
		return max;
	}

	/** Regeneration: delay is divided by this */
	public static float regenMult(Char ch) {
		return wearing(ch, LeatherPlateArmor.class) ? 1.2f : 1f;
	}

	/** Moodles.Tiredness: tiredness gained per turn is multiplied by this */
	public static float tirednessMult(Char ch) {
		return wearing(ch, HideArmor.class) ? 0.75f : 1f;
	}

	/** PavorEffects: chance that a laceration actually lands */
	public static boolean lacerationLands(Char ch) {
		return !wearing(ch, LeatherMailArmor.class) || Random.Int(2) == 0;
	}

	/** Char.attack, when the hero dodges */
	public static void onDodge(Char defender) {
		if (wearing(defender, BrigandineArmor.class)) {
			Buff.prolong(defender, Haste.class, 1f);
		}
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
