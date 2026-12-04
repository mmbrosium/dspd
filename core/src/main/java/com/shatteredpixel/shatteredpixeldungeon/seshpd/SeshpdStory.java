/*
 * seshpd - Pavor e Inanição: the three opening questions (alignment, intention, old keepsake) and their effects.
 * Spec: SESHPD_DESAFIO_PAVOR.md sections 12 and 18.
 *
 * Scale used by alignment and intention: each boss beaten adds 1% / 2% / 4% / 8% (flat, 15% total) and each floor
 * reached adds 0.6% (floors 1-25, 15% total): 30% at most.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SeshpdStory {

	// ------------------------------------------------------------ choices

	public static final int GOOD_EVASION = 0, GOOD_REGEN = 1, NEUTRAL_DEFENSE = 2, NEUTRAL_HEALTH = 3,
			EVIL_DAMAGE = 4, EVIL_SURPRISE = 5;
	public static final int GREED = 0, GLORY = 1, KNOWLEDGE = 2;
	public static final int FAMILY = 0, FRIENDS = 1, TREASURE = 2, CHILDHOOD = 3;

	/** choices of the run being played (-1 = none: challenge off or not chosen) */
	public static int align = -1, intent = -1, keepsake = -1, fear = -1;
	/** choices made on the question screens, copied into the run when it starts */
	public static int pendingAlign = -1, pendingIntent = -1, pendingKeepsake = -1, pendingFear = -1;

	public static void init() {
		if (Pavor.active()) {
			align = pendingAlign; intent = pendingIntent; keepsake = pendingKeepsake; fear = pendingFear;
		} else {
			align = intent = keepsake = fear = -1;
		}
		pendingAlign = pendingIntent = pendingKeepsake = pendingFear = -1;
	}

	public static void save(Bundle b) {
		b.put("seshpd_align", align);
		b.put("seshpd_intent", intent);
		b.put("seshpd_keepsake", keepsake);
		b.put("seshpd_fear", fear);
	}

	public static void load(Bundle b) {
		align = b.contains("seshpd_align") ? b.getInt("seshpd_align") : -1;
		intent = b.contains("seshpd_intent") ? b.getInt("seshpd_intent") : -1;
		keepsake = b.contains("seshpd_keepsake") ? b.getInt("seshpd_keepsake") : -1;
		fear = b.contains("seshpd_fear") ? b.getInt("seshpd_fear") : -1;
	}

	public static void randomize() {
		pendingAlign = Random.Int(6);
		pendingIntent = Random.Int(3);
		pendingKeepsake = Random.Int(4);
		pendingFear = Random.Int(5);
	}

	public static boolean good() { return align == GOOD_EVASION || align == GOOD_REGEN; }
	public static boolean evil() { return align == EVIL_DAMAGE || align == EVIL_SURPRISE; }

	// ------------------------------------------------------------ texts

	public static final String[] ALIGN_NAMES = {"Bom (esquiva)", "Bom (regeneração)", "Neutro (defesa)",
			"Neutro (vida)", "Mau (dano)", "Mau (golpes surpresa)"};
	public static final String[] ALIGN_DESC = {
			"Você ajuda quem precisa, mesmo quando custa caro.\n\n_+ esquiva_ (até 30%). Lojistas dão desconto (5% a mais a cada loja). Os bichos são mais agressivos com você.",
			"Você ajuda quem precisa, mesmo quando custa caro.\n\n_+ regeneração de vida_ (até 30%). Lojistas dão desconto (5% a mais a cada loja). Os bichos são mais agressivos com você.",
			"Você não se mete em nada que não seja seu.\n\n_+ defesa_ (até 30%). O mundo te trata como trata qualquer um.",
			"Você não se mete em nada que não seja seu.\n\n_+ vida máxima_ (até 30%). O mundo te trata como trata qualquer um.",
			"Você pega o que quer e não pede desculpas.\n\n_+ dano_ (até 30%). Lojistas cobram mais (2% a mais a cada loja). Os bichos erram mais contra você, com receio.",
			"Você pega o que quer e não pede desculpas.\n\n_+ dano em ataques surpresa_ (até 30%). Lojistas cobram mais (2% a mais a cada loja). Os bichos erram mais contra você, com receio.",
	};
	public static final String[] INTENT_NAMES = {"Grana", "Glória", "Conhecimento"};
	public static final String[] INTENT_DESC = {
			"Fama, luxo, poder: tudo isso começa com ouro.\n\n_+ ouro_ encontrado (até 30%). Com o cenário vasculhável, também mais chance de achar itens em barris, caixas e estantes.",
			"Você quer ser lembrado. Quer a perfeição.\n\n_+ dano_ (até 30%) e _+ defesa e esquiva_ (até 15%). Esses bônus não são afetados por pedras de aumento.",
			"Você só quer entender o que existe lá embaixo.\n\nItens se revelam _mais rápido_ com o uso (25% mais rápido, até 55%).",
	};
	public static final String[] KEEPSAKE_CATS = {"Família", "Amigos", "Tesouro", "Infância"};

	// [category][class]  class order: warrior, mage, rogue, huntress, duelist, cleric
	public static final String[][] KEEPSAKE_NAMES = {
			{"Braçadeiras reforçadas", "Cristal de safira", "Botas reforçadas", "Aljava de couro", "Luvas finas de couro", "Vela abençoada"},
			{"Carne seca", "Punhado de runas", "Polimento de lâmina", "Flechas de aço", "Pano reforçado", "Folhas de chá"},
			{"Bainha sem alça", "Página arrancada", "Rubi rachado", "Linha de costura", "Óleo de manutenção", "Terço partido"},
			{"Espada de madeira", "Folha rabiscada", "Arame torto", "Pena de rapina desgastada", "Moeda antiga", "Flor seca"},
	};
	public static final String[][] KEEPSAKE_DESC = {
			{"Couro gasto com espinhos de ferro, presente do seu pai.\n\n_+5% de defesa._",
			 "Um cristal azul lascado, herança da sua mãe.\n\nVarinhas recarregam _como com um anel de energia +0_.",
			 "Botas remendadas que seu irmão usava para fugir de casa.\n\n_+5% de esquiva._",
			 "A aljava velha da sua mãe, costurada e recosturada.\n\n_+5% de precisão_ com arco e arremessos.",
			 "Faixas de couro fino que sua irmã usava nas mãos.\n\n_+5% de precisão_ nos golpes corpo a corpo.",
			 "Uma vela baixa de alça, acesa nas orações da família.\n\nO _tomo sagrado_ recarrega como com um anel de energia +0."},
			{"Tiras de carne seca embrulhadas por um velho amigo.\n\nA _fome_ demora o dobro para chegar.",
			 "Três pedrinhas de runa roxas, de um colega de estudos.\n\n_Artefatos_ recarregam como com um anel de energia +0.",
			 "Um vidrinho de óleo e um pano, de um amigo de mãos leves.\n\n_+25% de dano_ em inimigos dormindo ou desavisados.",
			 "Pontas de flecha prateadas, presente da guilda.\n\n_Arremessáveis duram mais_, como com um anel de pontaria +0.",
			 "Um pano de treinador reforçado, de quem te ensinou a lutar.\n\nEfeitos negativos duram _2 turnos a menos_ (no mínimo meio turno).",
			 "Folhas de chá secas de uma irmã do templo.\n\n_Poções ficam mais fortes_: efeitos duram 50% mais; força dá também +5 de vida máxima."},
			{"A bainha de uma espada que você nunca teve.\n\nSuas armas podem ter _um segundo encantamento_ (ou maldição).",
			 "Uma página arrancada, cheia de runas azuis.\n\nSuas armaduras podem ter _um segundo glifo_ (ou maldição).",
			 "Um rubi bonito, mas rachado ao meio.\n\nSeus golpes e arremessos podem _envenenar_ (ou corroer quem não pega veneno).",
			 "Um carretel de linha encerada.\n\nToda água do seu odre fica _limpa_.",
			 "Um frasco de óleo para couro e metal.\n\nArmaduras _não têm penalidades_ para você (força e peso).",
			 "Um terço com as contas soltas.\n\nOs efeitos das suas _magias duram 5 turnos a mais_."},
			{"A espada de madeira com que você brincava de herói.\n\n_Imune a Pânico_. Cercado, fica Agitado / Ansioso / Frenético: +5% / 10% / 15% de velocidade de ataque.",
			 "Uma folha cheia de rabiscos de criança.\n\n_5% de chance_ de um pergaminho não ser gasto (2% em aprimoramento e transmutação).",
			 "Um carretel de arame torto que você usava em travessuras.\n\nArmadilhas têm _15% de chance_ de não disparar.",
			 "A pena preta de uma ave de rapina que você achou criança.\n\nArcos e besta _atacam mais rápido_.",
			 "Uma moeda de latão, ocre de tão velha.\n\nInimigos têm _5% de chance_ de deixar ouro ou energia.",
			 "Um trevo de cinco folhas, seco e meio comido.\n\nNo caldeirão, sementes têm chance de _não ser gastas_ (15%, depois 7%, depois 3%)."},
	};

	public static int classIndex(Hero h) {
		return h == null ? 0 : h.heroClass.ordinal();
	}

	public static int classIndex(HeroClass c) {
		return c.ordinal();
	}

	/** keepsake id = category*6 + class, or -1 */
	public static int keepsakeId() {
		if (keepsake < 0 || Dungeon.hero == null) return -1;
		return keepsake * 6 + classIndex(Dungeon.hero);
	}

	public static boolean has(int category, HeroClass cls) {
		return keepsake == category && Dungeon.hero != null && Dungeon.hero.heroClass == cls;
	}

	// ------------------------------------------------------------ scale

	/** 0 .. 0.30 */
	public static float progress() {
		int deepest = Math.max(Dungeon.depth, Statistics.deepestFloor);
		float boss = 0;
		if (deepest > 5) boss += 1;
		if (deepest > 10) boss += 2;
		if (deepest > 15) boss += 4;
		if (deepest > 20) boss += 8;
		float floors = Math.min(15f, Math.min(25, Math.max(0, deepest)) * 0.6f);
		return (boss + floors) / 100f;
	}

	// ------------------------------------------------------------ hero multipliers

	public static float evasionMult(Hero h) {
		float m = 1f, p = progress();
		if (align == GOOD_EVASION) m *= 1 + p;
		if (intent == GLORY) m *= 1 + p / 2f;
		if (has(FAMILY, HeroClass.ROGUE)) m *= 1.05f;
		return m;
	}

	public static float defenseMult(Hero h) {
		float m = 1f, p = progress();
		if (align == NEUTRAL_DEFENSE) m *= 1 + p;
		if (intent == GLORY) m *= 1 + p / 2f;
		if (has(FAMILY, HeroClass.WARRIOR)) m *= 1.05f;
		return m;
	}

	public static float damageMult(Hero h) {
		float m = 1f, p = progress();
		if (align == EVIL_DAMAGE) m *= 1 + p;
		if (intent == GLORY) m *= 1 + p;
		return m;
	}

	public static float regenMult() {
		return align == GOOD_REGEN ? 1 + progress() : 1f;
	}

	public static float healthMult() {
		return align == NEUTRAL_HEALTH ? 1 + progress() : 1f;
	}

	public static float surpriseMult() {
		return align == EVIL_SURPRISE ? 1 + progress() : 1f;
	}

	/** enemies hit an evil hero less often */
	public static float enemyAccuracyMult() {
		return evil() ? 0.9f : 1f;
	}

	/** a good hero is noticed sooner */
	public static float stealthMult() {
		return good() ? 0.8f : 1f;
	}

	/** shop price multiplier; shops are on floors 6, 11, 16, 21 */
	public static float priceMult() {
		int shop = Math.max(1, Math.min(5, (Dungeon.depth - 1) / 5));
		if (good()) return 1f - 0.05f * shop;
		if (evil()) return 1f + 0.02f * shop;
		return 1f;
	}

	public static float goldMult() {
		return intent == GREED ? 1 + progress() : 1f;
	}

	/** identification speed (Knowledge) */
	public static float identifyMult() {
		return intent == KNOWLEDGE ? 1.25f + progress() : 1f;
	}
}
