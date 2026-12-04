/*
 * seshpd - Pavor e Inanição: our hero's fear (953), picked in the 4th opening question.
 * Feared enemies shake the mind much more: seeing one for the first time, every hit it lands, standing next to it.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

import java.util.Arrays;
import java.util.HashSet;

public class Fear {

	public static final int CLAWS = 0, TEETH = 1, RANGED = 2, MELEE = 3, CUTS = 4;

	public static final String[] NAMES = {"Garras", "Dentes", "Ataques à distância", "Corpo a corpo", "Cortes"};
	public static final String[] DESC = {
			"Bichos de garras e pinças: caranguejos, carniçais, brutos, demônios, escorpiões, súcubos...\n\n"
					+ "Ver um deles pela primeira vez, levar um golpe dele ou ficar do lado dele abala muito mais a sua _mente_.",
			"Bocas cheias de dentes: ratos, cobras, morcegos, gnolls, aranhas, piranhas, carniçais...\n\n"
					+ "Ver um deles pela primeira vez, levar uma mordida ou ficar do lado dele abala muito mais a sua _mente_.",
			"O que ataca de longe, sem você poder chegar perto: xamãs, bruxos, DM-100, olhos, escorpiões, necromantes...\n\n"
					+ "Ver um deles pela primeira vez ou levar um ataque dele abala muito mais a sua _mente_.",
			"O que vem para cima de você: todo inimigo que só ataca de perto.\n\n"
					+ "É o medo mais comum: aparece o tempo todo, mas cada susto é um pouco menor que nos outros medos.",
			"Lâminas e o que abre a carne: inimigos que fazem _sangrar_ ou causam _laceração_.\n\n"
					+ "Ver um deles pela primeira vez, levar um golpe dele ou ficar do lado dele abala muito mais a sua _mente_.",
	};

	private static final HashSet<String> CLAW = new HashSet<>(Arrays.asList(
			"Crab", "HermitCrab", "GreatCrab", "Ghoul", "PutridGhoul", "Brute", "ArmoredBrute", "RipperDemon", "Succubus",
			"Scorpio", "Acidic", "Golem", "RunicGolem", "Monk", "Senior", "Guard"));
	private static final HashSet<String> TOOTH = new HashSet<>(Arrays.asList(
			"Rat", "Albino", "FetidRat", "Snake", "Bat", "PaleBat", "Gnoll", "GnollExile", "GnollGuard", "Swarm", "Piranha",
			"PhantomPiranha", "Spinner", "FungalSpinner", "Ghoul", "PutridGhoul", "Mimic", "GoldenMimic", "CrystalMimic", "EbonyMimic", "Bee"));
	private static final HashSet<String> RANGE = new HashSet<>(Arrays.asList(
			"RedShaman", "BlueShaman", "PurpleShaman", "WhiteShaman", "BlackShaman", "Warlock", "DM100", "OverloadedDM",
			"Eye", "Scorpio", "Acidic", "Necromancer", "SpectralNecromancer", "GnollTrickster", "FireElemental",
			"FrostElemental", "ShockElemental", "ChaosElemental", "AllyElemental", "DM200", "DM201", "Spinner", "FungalSentry",
			"CrystalWisp", "GnollGeomancer", "DM300", "Tengu", "DwarfKing", "YogDzewa", "Goo"));

	/** our hero's fear, or -1 */
	public static int current() { return Pavor.active() ? SeshpdStory.fear : -1; }

	public static boolean ranged(Char c) { return RANGE.contains(c.getClass().getSimpleName()); }

	public static boolean feared(Char c) {
		int f = current();
		if (f < 0 || !(c instanceof Mob) || c.alignment != Char.Alignment.ENEMY) return false;
		String n = c.getClass().getSimpleName();
		switch (f) {
			case CLAWS: return CLAW.contains(n);
			case TEETH: return TOOTH.contains(n);
			case RANGED: return RANGE.contains(n);
			case MELEE: return !RANGE.contains(n);
			case CUTS: return PavorEffects.causes(c, PavorEffects.E.BLEED, PavorEffects.E.LACERATION);
		}
		return false;
	}

	/** how hard a feared enemy shakes the mind (melee is everywhere, so a bit less each time) */
	public static float weight() { return current() == MELEE ? 0.6f : 1f; }
}
