package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;

/** 973d (Pavor only): our own loading screens. Each region has its own picture and opening text, and the first time
 *  our hero goes down to a boss floor a screen shows who waits there, with a short story, before the fight.
 *  Pictures: splashes/dspd/<region>.jpg and splashes/dspd/boss_<boss>.jpg, 800x450 (placeholders until the final art). */
public class DspdIntros {

	/** Pavor is also checked before a run has started (the first loading screen of a new game) */
	public static boolean on() {
		if (Dungeon.hero == null) return (SPDSettings.challenges() & Challenges.PAVOR) != 0;
		return Pavor.active();
	}

	static final String[] REGION_FILES = {"sewers", "prison", "caves", "city", "halls"};
	static final String[] BOSS_FILES = {"goo", "tengu", "dm300", "king", "yog"};

	/** region 1..5; 974: three pictures per region, a different one on each floor */
	public static String regionSplash(int region, int depth) {
		return "splashes/dspd/" + REGION_FILES[clamp(region) - 1] + "_" + "abc".charAt(Math.floorMod(depth, 3)) + ".jpg";
	}

	/** 974: the boss of this floor still stands in this run (the stairs down stay shut until it falls) */
	public static boolean bossAlive(int depth) {
		return bossFloor(depth) && com.shatteredpixel.shatteredpixeldungeon.Statistics.deepestFloor <= depth;
	}

	/** 974: beaten at least once, in any run */
	public static boolean beatenEver(int depth) {
		com.shatteredpixel.shatteredpixeldungeon.Badges.Badge[] b = {
				com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.BOSS_SLAIN_1, com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.BOSS_SLAIN_2,
				com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.BOSS_SLAIN_3, com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.BOSS_SLAIN_4,
				com.shatteredpixel.shatteredpixeldungeon.Badges.Badge.VICTORY};
		return com.shatteredpixel.shatteredpixeldungeon.Badges.isUnlocked(b[clamp(depth / 5) - 1]);
	}

	/** 974 (Interface settings): bosses already beaten show only their picture, no story */
	public static void skipBeaten(boolean v) { SPDSettings.put("dspd_skip_boss_intro", v); }
	public static boolean skipBeaten() { return SPDSettings.getBoolean("dspd_skip_boss_intro", false); }
	public static boolean showBossStory(int depth) { return !(skipBeaten() && beatenEver(depth)); }

	/** boss floor 5, 10, 15, 20, 25 */
	public static boolean bossFloor(int depth) { return depth >= 5 && depth <= 25 && depth % 5 == 0; }

	/** 977: going back up with the Amulet: one picture per region, the amulet taken, and the way out */
	public static String ascendSplash(int region) { return "splashes/dspd/ascend_" + REGION_FILES[clamp(region) - 1] + ".jpg"; }
	public static final String AMULET = "splashes/dspd/amulet.jpg", ESCAPE = "splashes/dspd/escape.jpg";
	public static boolean hasAmulet() {
		return com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero != null
				&& com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.Amulet.class) != null;
	}
	public static String bossSplash(int depth) { return "splashes/dspd/boss_" + BOSS_FILES[clamp(depth / 5) - 1] + ".jpg"; }

	static int clamp(int r) { return Math.max(1, Math.min(5, r)); }

	public static String regionText(int region) { return REGION_TEXT[clamp(region) - 1]; }

	public static String bossText(int depth) { return BOSS_TEXT[clamp(depth / 5) - 1]; }

	public static final String FACE = "Enfrentar";

	//rascunho: o diretor criativo revisa
	static final String[] REGION_TEXT = {
			"O cheiro chega antes da escuridão. Água parada, ratos gordos demais e um silêncio que não é silêncio.\n\n"
			+ "Lá em cima ficou a última refeição quente de que você vai se lembrar por muito tempo. Aqui embaixo cada migalha conta, "
			+ "e cada sombra também pode estar com fome.",
			"Os corredores de pedra ainda guardam o eco das correntes. Quem foi trancado aqui não saiu; só parou de gritar.\n\n"
			+ "Celas abertas não são um bom sinal. Poupe a luz: no escuro da prisão, o medo pesa mais que a armadura.",
			"A pedra fica quente e úmida. Os túneis foram cavados por mãos que desistiram no meio do caminho: picaretas quebradas, "
			+ "trilhos que levam a lugar nenhum.\n\n"
			+ "Os gnolls caçam em bando e sentem o cheiro da fraqueza. Aqui, comer é sobreviver mais um andar.",
			"Uma cidade inteira esculpida na rocha, e nenhuma voz viva. As forjas apagaram; as mesas continuam postas, com os pratos vazios.\n\n"
			+ "Alguma coisa fez os anões esquecerem a fome, e depois o próprio nome. Não fique parado muito tempo: as estátuas parecem mudar de lugar.",
			"Não há mais teto nem chão firme, só o calor e um zumbido que entra nos ossos.\n\n"
			+ "Os demônios não dormem e não sentem fome. Só você sente. Daqui em diante, cada passo é contra a vontade do próprio corpo, "
			+ "e lá no fundo alguma coisa espera há muito tempo.",
	};

	static final String[] BOSS_TEXT = {
			"_O Goo._\n\nTudo que desce pelo esgoto termina nele: restos, ratos, gente. Uma massa que nunca para de comer e nunca fica cheia.\n\n"
			+ "Dizem que, encostando o ouvido na gosma, ainda dá para ouvir quem ele engoliu por último.",
			"_Tengu._\n\nO assassino que guardava a prisão virou parte dela. Mascarado, rápido, some na fumaça e aparece nas suas costas.\n\n"
			+ "Ele não odeia você. Só gosta demais do que faz.",
			"_DM-300._\n\nA máquina dos anões cavava sem parar e, quando os anões pararam, ela continuou. Engole minério, cospe gás e já não reconhece dono.\n\n"
			+ "O barulho dela foi a última coisa que muito minerador ouviu.",
			"_O Rei dos Anões._\n\nEle trocou a fome do seu povo por magia proibida, e mantém os súditos de pé depois da morte. "
			+ "A coroa pesa, mas ele não a larga.\n\n"
			+ "Ninguém entra no salão do trono sem se ajoelhar, de um jeito ou de outro.",
			"_Yog-Dzewa._\n\nO olho que se abriu no fundo do mundo. Tudo que você sentiu até aqui, o pavor, a fome, o frio, vem dele.\n\n"
			+ "Ele não guarda o Amuleto. É a escuridão que o Amuleto mantém presa.",
	};
}
