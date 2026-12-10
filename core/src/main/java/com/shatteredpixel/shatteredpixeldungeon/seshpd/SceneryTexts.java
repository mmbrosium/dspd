/*
 * seshpd - Pavor e Inanição: texts for the scenery. Survivors' notes (papers / open books), the line shown when
 * entering a themed room, and moodier inspection texts for the game's own tiles (floor, walls, carpet, water...)
 * instead of "nothing interesting here". The choice is fixed per cell, so the same spot always says the same.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

public class SceneryTexts {

	/** same cell, same level -> same pick */
	public static String pick(String[] pool, int cell) {
		if (pool == null || pool.length == 0) return null;
		long h = cell * 2654435761L + Dungeon.depth * 40503L + Dungeon.seed;
		return pool[(int) ((h >>> 7) % pool.length + pool.length) % pool.length];
	}

	// ------------------------------------------------------------ survivors' notes
	public static final String[] LORE = {
			"\"Dia 3. A comida acabou. Bebi da torneira e passei a noite vomitando. Não bebam da torneira.\"",
			"\"Se alguém achar isso: os ratos não são o problema. O problema é o que come os ratos.\"",
			"\"Contei os passos até a escada: 212. Contei de novo: 230. A masmorra está mudando ou eu estou?\"",
			"\"Os guardas fugiram primeiro. Deixaram as chaves. Deixaram a gente também.\"",
			"\"Mamãe, se esta carta chegar, eu não volto. Diga ao Tomas que a espada é dele.\"",
			"\"Ouço batidas dentro da parede toda noite. Três batidas. Sempre três.\"",
			"\"Racionar. Racionar. Racionar. Comer só quando a barriga doer. Funcionou até o quinto andar.\"",
			"\"Lave as feridas. LAVE AS FERIDAS. O Bran não lavou. Não sobrou muito do Bran.\"",
			"\"A fonte do andar de cima tem água. Turva, mas tem. Ferva se puder. Eu não pude.\"",
			"\"Achei uma espada boa numa caixa. Boa demais. Quem deixa uma espada dessas numa caixa?\"",
			"\"Descansar atrás da estante me salvou. Eles passaram do lado e não me viram.\"",
			"\"Não sei quem escreveu nas paredes. A letra é igual à minha.\"",
			"\"Registro da guarda: prisioneiro 14 recusou comida pelo nono dia. Prisioneiro 14 ainda sorri.\"",
			"\"Inventário: 2 rações, 1 odre (meio), 3 bandagens, coragem nenhuma.\"",
			"\"Se você está lendo isso, ande devagar. Quem corre aqui embaixo morre cansado.\"",
	};

	// ------------------------------------------------------------ themed rooms
	public static final int DEPOSITO = 0, COZINHA = 1, LATRINA = 2, TOCA = 3,
			REFEITORIO = 4, ARSENAL = 5, CELA = 6, GUARDAS = 7, TORTURA = 8, CAPELA = 9, SALA = 10,   //966: sala de estar
			GALERIA = 11, ACAMPAMENTO = 12, NINHO = 13, OFICINA = 14, MAQUINAS = 15, SALAO = 16,
			BATALHA = 17, RUINAS = 18, SANTUARIO = 19, MINA = 20;   //970: caves, dwarf city, depths, the mine

	public static final String[][] ROOM_LINES = {
			{"Um depósito. Barris e caixas empilhados por alguém que pretendia voltar.",
					"Mantimentos esquecidos. O cheiro de mofo é quase reconfortante."},
			{"Uma cozinha velha. O caldeirão está frio há muito tempo.",
					"Alguém cozinhava aqui. Ainda dá para sentir o cheiro de cebola queimada."},
			{"Uma latrina. Você respira pela boca.",
					"Baldes, uma torneira seca e um cheiro que gruda na roupa."},
			{"Uma toca de ratos. O chão está coberto de restos roídos.",
					"Ninhos de palha e ossinhos. Muitos ratos moraram aqui. Talvez ainda morem."},
			{"Um refeitório. Uma mesa comprida, pratos largados. Alguém jantava aqui.",
					"Bancos de mogno e restos de uma refeição que ninguém terminou."},
			{"Um arsenal saqueado. Sobraram só as armas que ninguém quis.",
					"Escudos amassados e espadas tortas. A guarda se armou às pressas."},
			{"Uma cela. A palha ainda tem a forma de quem dormia nela.",
					"Correntes, um balde e marcas de giz na parede contando os dias."},
			{"A sala dos guardas. Papéis espalhados, uma vela derretida.",
					"Registros, uma mesa e uma cadeira virada para a porta."},
			{"Uma sala de tortura. O ar é pesado. Você não quer ficar aqui.",
					"Uma maca, correntes e ganchos. As manchas no chão não saíram com água."},
			{"Uma capela improvisada. As velas ainda queimam.",
					"Bancos virados para uma parede nua. Alguém rezava aqui, e não faz muito tempo."},
			{"Uma sala de estar esquecida. Cadeiras em volta de uma mesa, como se esperassem visita.",
					"Livros mofados, uma vela no fim e um tapete comido pelos ratos. Já foi um lugar aconchegante."},   //966
			//970
			{"Uma galeria de mineração. Escoras rangendo e trilhos que somem no escuro.",
					"Aqui se tirava minério. Ficaram as ferramentas, quebradas, e o pó."},
			{"Um acampamento de mineiros abandonado. Caixas, barris e uma poça de água limpa.",
					"Alguém dormia aqui entre um turno e outro. Não acordou para o próximo."},
			{"Um ninho. Casulos de seda pendem do teto e as paredes estão cobertas de teia.",
					"Silêncio demais. Os casulos têm o tamanho de gente."},
			{"Uma oficina anã. Bigorna, engrenagens e peças espalhadas por todo lado.",
					"Cheira a graxa e metal quente. Os anões consertavam máquinas aqui."},
			{"Uma casa de máquinas. Caldeiras chiando, engrenagens paradas.",
					"O chão vibra de leve. Alguma máquina, em algum lugar, ainda trabalha."},
			{"Um salão anão. Braseiros acesos, barris de cerveja e a estátua de um rei sem cabeça.",
					"Aqui se bebia e se cantava. Hoje só o fogo faz barulho."},
			{"Um campo de batalha. Armaduras partidas e o chão queimado.",
					"Ninguém venceu esta luta. Os dois lados ficaram aqui."},
			{"Ruínas de um salão antigo. Colunas caídas e pedras talhadas pelo chão.",
					"Já foi grandioso. O fundo engoliu tudo devagar."},
			{"Um santuário profano. Runas vermelhas brilham e um altar de ossos espera oferendas.",
					"O ar pesa. Algo aqui está prestando atenção em você."},
			{"Uma frente de lavra. Escoras, carrinhos e caixas de dinamite.",
					"Os mineiros trabalhavam rápido aqui. Rápido demais, pelo jeito."},
	};

	// ------------------------------------------------------------ the game's tiles, with Pavor on
	private static final String[] FLOOR_SEWERS = {
			"Pedras úmidas e escorregadias. Algo gosmento escorre entre elas.",
			"O chão do esgoto. Você prefere não olhar muito de perto.",
			"Marcas de botas na lama seca. Iam para o fundo. Nenhuma voltava.",
	};
	private static final String[] FLOOR_PRISON = {
			"Lajotas frias, gastas pelos passos de prisioneiros e guardas.",
			"Riscos de giz no chão: dias contados por alguém que parou de contar.",
			"Uma mancha escura no chão. Lavaram, mas não saiu.",
	};
	private static final String[] FLOOR_DEEP = {
			"O chão é frio. Lá embaixo, mais fundo, algo respira.",
			"Pedra antiga, polida por séculos de passos. Quantos chegaram até aqui?",
	};
	private static final String[] WALL = {
			"Uma parede de pedra fria. Às vezes parece que algo bate do outro lado.",
			"Tijolos úmidos e musgo. Alguém riscou um nome aqui, mas já está ilegível.",
			"Parede sólida. Pelo menos dela nada vai sair... você espera.",
	};
	private static final String[] CARPET = {
			"Um tapete que já foi bonito. Agora tem cheiro de mofo e algo pior.",
			"O tapete abafa seus passos. Isso é bom. Ou ruim, se outra coisa também andar por ele.",
	};
	private static final String[] WATER = {
			"Água parada e escura. Não dá para ver o fundo, nem o que mora nele.",
			"A água está fria e tem gosto de ferrugem. Melhor não beber sem ferver.",
	};
	private static final String[] GRASS = {
			"Mato crescendo entre as pedras, sem sol nenhum. Como?",
			"Musgo e capim pálido. Até as plantas aqui embaixo parecem doentes.",
	};
	private static final String[] EMBERS = {
			"Brasas e cinzas. Alguém fez uma fogueira aqui. Onde está esse alguém?",
	};

	/** flavour text for a game tile (only with Pavor on); null = keep the game's own text */
	public static String tileDesc(int cell, int tile, String original) {
		if (!Pavor.active()) return null;
		String[] pool = null;
		switch (tile) {
			case Terrain.EMPTY: case Terrain.EMPTY_DECO: case Terrain.CUSTOM_DECO_EMPTY:
				pool = Dungeon.depth <= 5 ? FLOOR_SEWERS : Dungeon.depth <= 10 ? FLOOR_PRISON : FLOOR_DEEP; break;
			case Terrain.WALL: case Terrain.WALL_DECO: pool = WALL; break;
			case Terrain.EMPTY_SP: pool = CARPET; break;
			case Terrain.WATER: pool = WATER; break;
			case Terrain.GRASS: case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: pool = GRASS; break;
			case Terrain.EMBERS: pool = EMBERS; break;
		}
		String add = pick(pool, cell);
		if (add == null) return null;
		return original == null || original.isEmpty() ? add : original + "\n\n" + add;
	}
}
