/*
 * seshpd - Pavor e Inanição: every piece of scenery (furniture, wall and floor details) with its art, kind, loot and
 * inspection texts. Ids 0..9 keep the meaning they had in the first version (old saves).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import static com.shatteredpixel.shatteredpixeldungeon.seshpd.SceneryArt.*;

public class SceneryDefs {

	/** SOLID: blocks walking (terrain CUSTOM_DECO). FLOOR: walkable, drawn under characters. WALL: on a wall face. */
	public static final int SOLID = 0, FLOOR = 1, WALL = 2;

	/** loot tables used when searching */
	public static final int L_NONE = -1, L_FOOD = 0, L_ANY = 1, L_WEAPON = 2, L_STONE = 3, L_SCROLL = 4,
			L_POTION_FOOD = 5, L_MED = 6, L_SHELF = 7, L_BONES = 8,
			L_URN = 9, L_DRINK = 10, L_CABINET = 11, L_ROPE = 12,   //965
			L_ORE = 13, L_WATER = 14, L_MINER = 15, L_COCOON = 16, L_BOMB = 17, L_ALE = 18, L_TECH = 19, L_ARMOR = 20,
			L_RARE = 21, L_KEYS = 22;   //970

	public static class Def {
		public final String name;      // with article, e.g. "o barril"
		public final int frame, up;    // up = frame of the part drawn over characters (lado B), -1 if none
		public final int kind, loot;
		public final String[] desc;
		/** drawing scale (the player asked single-tile pieces at 80-90%); set in the static block below */
		public float scale = 1f;

		Def(String name, int frame, int up, int kind, int loot, String... desc) {
			this.name = name; this.frame = frame; this.up = up; this.kind = kind; this.loot = loot; this.desc = desc;
		}

		public boolean searchable() { return loot != L_NONE; }

		/** "barril" (without article) */
		public String bare() { return name.substring(name.indexOf(' ') + 1); }
	}

	// ids
	public static final int BARREL_ = 0, CRATE_ = 1, CRATE_FOOD_ = 2, WEAPONS_ = 3, CRATE_STONE_ = 4, BOOKCASE_ = 5,
			TABLE_ = 6, CHAIR_ = 7, RUBBLE_ = 8, BONES_ = 9, SHIELD_RACK_ = 10, TABLE_SET_ = 11, STOOL_ = 12,
			STRAW_BED_ = 13, BED_ = 14, BOOKCASE_SEW_ = 15, POTION_SHELF_ = 16, CANDLES_ = 17, RAT_NEST_ = 18,
			BUCKET_ = 19, TABLE_FAR_L_ = 20, TABLE_FAR_M_ = 21, TABLE_FAR_R_ = 22, TABLE_NEAR_L_ = 23,
			TABLE_NEAR_M_ = 24, TABLE_NEAR_R_ = 25, BENCH_L_ = 26, BENCH_M_ = 27, BENCH_R_ = 28,
			WALL_SHELF_L_ = 29, WALL_SHELF_R_ = 30, WALL_CRACK_ = 31, WALL_HOLE_ = 32, WALL_EYES_ = 33,
			WALL_HOOKS_ = 34, WALL_TAP_ = 35, PAPERS_ = 36, OPEN_BOOK_ = 37, BURNED_BOOKS_ = 38, FOOD_SCRAPS_ = 39,
			CHAINS_ = 40, SHACKLES_ = 41, BALL_CHAIN_ = 42, CAULDRON_ = 43, TORTURE_TOP_ = 44, TORTURE_BOTTOM_ = 45,
			LAMP_ = 46, LAMP_POST_ = 47, SAFE_BED_ = 48, STASH_ = 49, DESK_ = 50, SAFE_SHELF_ = 51,
			TORCH_ = 52, CAMPFIRE_ = 53, FIRE_BARREL_ = 54,   //960: light sources
			CANDEEIRO_ = 55, WALL_FUNGI_ = 56, WALL_CRYSTAL_ = 57, GEYSER_ = 58, LAVA_ROCK_ = 59, FIRE_CRYSTAL_ = 60,   //964: lights by area
			BARREL_OPEN_ = 61, BARREL_RUSTY_ = 62, BARREL_BROKEN_ = 63, URN_ = 64, URN_OLD_ = 65, URN_BROKEN_ = 66,
			JUG_ = 67, POT_ = 68, PLATES_ = 69, CABINET_ = 70, CABINET_BROKEN_ = 71, CABINET_MOULD_ = 72,
			WALL_VINES_ = 73, WALL_WEB_ = 74,   //965: storage
			SAFE_SIGN_ = 75,   //969
			//970: points of interest by region
			KEYS_WALL_ = 76, TALLY_ = 77, CART_TIPPED_ = 78, POOL_ = 79, MINER_ = 80, COCOON_ = 81, PICK_BROKEN_ = 82,
			DYNAMITE_ = 83, BRACE_ = 84, CARBIDE_ = 85, RAIL_CART_ = 86, ANVIL_ = 87, ALE_KEG_ = 88, BRAZIER_ = 89,
			KING_STATUE_ = 90, GEARS_ = 91, SPRINGS_ = 92, BOILER_ = 93, MECH_ARM_ = 94, BONE_ALTAR_ = 95,
			RUNE_PILLAR_ = 96, CAGE_ = 97, SULFUR_ = 98, HELM_BROKEN_ = 99, CHEST_BROKEN_ = 100, GREAVES_BROKEN_ = 101,
			COLUMN_ = 102, RUINS_ = 103, SCORCH_ = 104;

	private static final String LONG_TABLE = "Uma mesa comprida de mogno, escura e pesada. Os arranhões contam muitas refeições.";

	public static final Def[] DEFS = {
			new Def("o barril", BARREL, -1, SOLID, L_FOOD,
					"Um barril de madeira com aros enferrujados. Algo balança lá dentro.",
					"O barril cheira a vinagre e mofo. Talvez ainda tenha algo aproveitável.",
					"Alguém marcou o barril com um X de carvão. Marcou por quê?"),
			new Def("a caixa", CRATE, -1, SOLID, L_ANY,
					"Uma caixa de tábuas pregadas. Os pregos estão frouxos.",
					"Uma caixa de mantimentos esquecida. A madeira inchou com a umidade.",
					"Tem um nome riscado na tampa, ilegível. Nunca voltaram para buscar."),
			new Def("a caixa de comida", CRATE_FOOD, -1, SOLID, L_FOOD,
					"Uma caixa aberta com restos de comida. Os ratos chegaram primeiro, mas talvez não em tudo.",
					"O cheiro é forte. Carne, frutas... e algo que já foi carne."),
			new Def("a pilha de armas", WEAPON_PILE, -1, SOLID, L_WEAPON,
					"Espadas e um escudo jogados num canto. A maioria está cega e torta.",
					"Armas de quem não precisa mais delas. O sangue seco ainda está no cabo."),
			new Def("a caixa de pedra", CRATE_STONE, -1, SOLID, L_STONE,
					"Uma caixa talhada em pedra. Pesada demais para alguém ter levado embora.",
					"A tampa de pedra está rachada. Há marcas de dedos na poeira."),
			new Def("a estante", BOOKCASE, BOOKCASE_UP, SOLID, L_SCROLL,
					"Uma estante alta, cheia de livros inchados de umidade. Dá para se esconder atrás dela.",
					"Livros de registro: nomes, datas, sentenças. Muitos nomes estão riscados."),
			new Def("a mesa", TABLE, -1, SOLID, L_POTION_FOOD,
					"Uma mesa de tábuas. Ainda tem migalhas e manchas de vela.",
					"A mesa balança numa perna mais curta. Alguém calçou com um osso."),
			new Def("a cadeira", CHAIR, -1, SOLID, L_NONE,
					"Uma cadeira de madeira. Está virada para a porta, como se alguém esperasse alguém.",
					"Uma cadeira simples. O assento afundou de tanto uso."),
			new Def("os escombros", RUBBLE, -1, SOLID, L_ANY,
					"Pedras caídas do teto. Pode haver algo soterrado.",
					"Um monte de entulho. Melhor não ficar embaixo do que restou do teto."),
			new Def("a pilha de ossos", BONES, -1, SOLID, L_BONES,
					"Ossos amontoados e uma caveira. Alguém morreu aqui, ou foi trazido para cá.",
					"Os ossos têm marcas de dentes pequenos. Ratos. Muitos ratos.",
					"Uma caveira sorri para você. Pelo menos alguém está de bom humor."),
			new Def("a pilha de escudos", SHIELD_RACK, -1, SOLID, L_WEAPON,
					"Escudos amassados empilhados no chão. Ninguém voltou para buscá-los.",
					"Escudos da guarda da prisão. Pelo estado, a guarda perdeu."),
			new Def("a mesa posta", TABLE_SET, -1, SOLID, L_FOOD,
					"Um prato e uma vela derretida até o fim. A refeição foi interrompida.",
					"A comida no prato endureceu. Quem estava comendo saiu com pressa."),
			new Def("o banquinho de pedra", STOOL, -1, SOLID, L_NONE,
					"Um banquinho de pedra, frio e liso de tanto uso."),
			new Def("a cama de palha", STRAW_BED, -1, SOLID, L_MED,
					"Palha úmida e um trapo dobrado como travesseiro. Ainda está quente? Não... é só impressão.",
					"Uma cama de palha de prisioneiro. Coisas pequenas se escondem embaixo dela."),
			new Def("a cama", BED, BED_UP, SOLID, L_MED,
					"Uma cama de verdade, com cobertor vermelho. Um luxo aqui embaixo. Dá para se esconder atrás da cabeceira.",
					"O cobertor está bordado em dourado, mas cheira a doença."),
			new Def("a estante", BOOKCASE_SEW, BOOKCASE_SEW_UP, SOLID, L_SCROLL,
					"Uma estante velha encostada no esgoto. Os livros incharam de umidade. Dá para se esconder atrás dela.",
					"Manuais de manutenção dos canos. Alguém anotou nas margens: \"NÃO abra a comporta 3\"."),
			new Def("a prateleira", POTION_SHELF, -1, SOLID, L_SHELF,
					"Frascos coloridos numa tábua. Os rótulos apagaram.",
					"Uma prateleira de boticário. Alguns frascos ainda estão cheios."),
			new Def("as velas", CANDLES, -1, SOLID, L_NONE,
					"Velas acesas. Alguém as acendeu, e não faz muito tempo.",
					"A cera escorreu até o chão. As chamas tremem sem vento nenhum."),
			new Def("o ninho de rato", RAT_NEST, -1, SOLID, L_ANY,
					"Palha, pano e ossinhos. Ratos guardam coisas brilhantes, às vezes.",
					"Um ninho de rato fedorento. Algo se mexe lá dentro... ou se mexia."),
			new Def("o balde", BUCKET, -1, SOLID, L_NONE,
					"Um balde de madeira com água turva. Melhor não perguntar para que era usado.",
					"O balde da latrina. O cheiro responde todas as perguntas."),
			new Def("a mesa comprida", TABLE_FAR_L, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("a mesa comprida", TABLE_FAR_M, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("a mesa comprida", TABLE_FAR_R, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("a mesa comprida", TABLE_NEAR_L, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("a mesa comprida", TABLE_NEAR_M, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("a mesa comprida", TABLE_NEAR_R, -1, SOLID, L_NONE, LONG_TABLE),
			new Def("o banco", BENCH_L, -1, FLOOR, L_NONE, "Um banco de mogno, gasto no meio. Dá para sentar."),
			new Def("o banco", BENCH_M, -1, FLOOR, L_NONE, "Um banco de mogno, gasto no meio. Dá para sentar."),
			new Def("o banco", BENCH_R, -1, FLOOR, L_NONE, "Um banco de mogno, gasto no meio. Dá para sentar."),
			new Def("a prateleira de parede", WALL_SHELF_L_0, -1, WALL, L_SHELF,
					"Uma tábua presa na parede com coisas em cima.", "Uma prateleira torta. Ainda segura alguma coisa."),
			new Def("a prateleira de parede", WALL_SHELF_R_0, -1, WALL, L_SHELF,
					"Uma tábua presa na parede com coisas em cima.", "Uma prateleira torta. Ainda segura alguma coisa."),
			new Def("a rachadura", WALL_CRACK, -1, WALL, L_NONE,
					"Uma rachadura funda na parede. Um ar frio sai de dentro.",
					"A parede está rachando. Você ouve pedrinhas caindo do outro lado."),
			new Def("o tijolo faltando", WALL_HOLE, -1, WALL, L_NONE,
					"Falta um tijolo aqui. O buraco é escuro demais para ver o fundo.",
					"Alguém tirou esse tijolo de propósito. Para olhar, ou para esconder algo?"),
			new Def("o tijolo faltando", WALL_EYES, -1, WALL, L_NONE,
					"Espere... esses olhos estavam aqui? Quem está aí?",
					"Dois pontos amarelos piscam no escuro do buraco. Quando você olha direito, somem.",
					"Algo te observa pela parede. Não ataca. Só observa."),
			new Def("os ganchos", WALL_HOOKS, -1, WALL, L_NONE,
					"Ganchos de ferro pendurados em correntes. Para carne. Você espera que seja só carne.",
					"Correntes balançam devagar, mesmo sem ninguém por perto."),
			new Def("a torneira", WALL_TAP, -1, WALL, L_NONE,
					"Uma torneira de ferro. Você gira: só sai ferrugem. Está seca há muito tempo.",
					"A torneira pinga uma gota marrom de vez em quando. Não dá para beber isso."),
			new Def("os papéis", PAPERS, -1, FLOOR, L_NONE),          // lore: SceneryTexts.lore
			new Def("o livro aberto", OPEN_BOOK, -1, FLOOR, L_NONE),  // lore: SceneryTexts.lore
			new Def("os livros queimados", BURNED_BOOKS, -1, FLOOR, L_NONE,
					"Alguém queimou esses livros às pressas. Uma página escapou do fogo: \"...não confie no guarda do terceiro...\"",
					"Cinzas e capas queimadas. Ainda tem uma brasa acesa. Quem queimou estava aqui agora há pouco.",
					"Só sobraram as capas. O que quer que estivesse escrito, alguém não queria que fosse lido."),
			new Def("os restos de comida", FOOD_SCRAPS, -1, FLOOR, L_NONE,
					"Restos roídos e ossinhos. Os ratos deixaram isso. Você não está com tanta fome... ainda.",
					"Um pedaço de carne velha, cheio de moscas."),
			new Def("as correntes", CHAINS, -1, FLOOR, L_NONE,
					"Correntes jogadas no chão. Os elos estão gastos de tanto puxarem.",
					"Correntes pesadas. Prenderam alguém por muito tempo."),
			new Def("as algemas", SHACKLES, -1, FLOOR, L_NONE,
					"Algemas abertas. Alguém conseguiu sair delas. Ou foi solto. Ou foi tirado.",
					"As algemas estão abertas... por dentro."),
			new Def("a bola de prisioneiro", BALL_CHAIN, -1, FLOOR, L_NONE,
					"Uma bola de ferro presa a uma corrente partida. O prisioneiro levou o resto da corrente.",
					"Pesada demais para carregar. Alguém arrastou isso por anos."),
			new Def("o caldeirão seco", CAULDRON_DRY, -1, SOLID, L_NONE,
					"Um caldeirão vazio. No fundo, uma crosta seca do último ensopado.",
					"Seco há muito tempo. Ainda cheira a fumaça e cebola."),
			new Def("a maca do torturador", TORTURE_TOP, -1, SOLID, L_NONE,
					"Uma maca de tábuas com manchas escuras. Melhor não pensar em quem deitou aqui.",
					"As tábuas estão marcadas de unhas."),
			new Def("a maca do torturador", TORTURE_BOTTOM, -1, SOLID, L_BONES,
					"Correias de couro e argolas de ferro. Alguém deixou coisas embaixo da maca.",
					"As correias foram cortadas. Alguém saiu daqui com ajuda."),
			new Def("o lampião", LAMP, -1, SOLID, L_NONE,
					"Um lampião de ferro no chão, com a chama baixa atrás do vidro sujo. Alguém ainda cuida dele.",
					"O vidro está quente. A luz treme e as sombras da sala se mexem junto.",
					"Um lampião dos guardas. O óleo cheira forte. Ele só serve para iluminar."),
			new Def("o poste de luz", LAMP_POST, LAMP_POST_UP, SOLID, L_NONE,
					"Um poste de ferro preso numa base de pedra, com uma lanterna no alto. A prisão nunca fica totalmente escura.",
					"A lanterna range de leve no gancho. A luz alcança bem longe daqui.",
					"Os guardas acendiam esses postes a cada troca de turno. Alguém continua acendendo."),
			//958: safe room furniture (the bed and the stash are used, not searched)
			new Def("a cama", BED, BED_UP, SOLID, L_NONE,
					"Uma cama de verdade, com cobertor limpo. Aqui dá para dormir sem medo."),
			new Def("o baú", CRATE_STONE, -1, SOLID, L_NONE,
					"Um baú pesado. O que você guarda nele aparece no baú de todos os quartos seguros."),
			new Def("a escrivaninha", TABLE, -1, SOLID, L_NONE,
					"Uma escrivaninha com papel, tinta e uma lamparina. Alguém escreveu um diário aqui.",
					"Na escrivaninha, um bilhete: \"Durma. Coma. Guarde o que não precisa. Desça só quando estiver pronto.\""),
			new Def("a estante", BOOKCASE, BOOKCASE_UP, SOLID, L_NONE,
					"Livros velhos, mas secos. Um deles ensina a fazer curativos.",
					"Um mapa rabiscado da masmorra, cheio de Xs vermelhos."),
			//960: light sources (decorative, examine only)
			new Def("a tocha", TORCH, -1, WALL, L_NONE,
					"Uma tocha presa na parede por uma argola de ferro. Alguém a acendeu não faz muito tempo.",
					"A chama dança e estala. Os inimigos não gostam muito de ficar perto da luz.",
					"Piche e pano velho enrolados num cabo de madeira. Cheira a fumaça."),
			new Def("a fogueira", CAMPFIRE, -1, SOLID, L_NONE,
					"Uma fogueira pequena dentro de um círculo de pedras. Ainda tem brasa.",
					"O calor é bom. Por um momento a masmorra parece menos fria.",
					"Restos de um acampamento: alguém passou a noite aqui."),
			new Def("o barril de fogo", FIRE_BARREL, -1, SOLID, L_NONE,
					"Um barril de ferro cheio de lenha queimando. Ilumina bem longe.",
					"As chamas sobem pela boca do barril. O ferro está quente demais para encostar.",
					"Fuligem por toda a borda. Alguém alimenta esse fogo."),
			//964: lights by area
			new Def("o candeeiro", CANDEEIRO, CANDEEIRO_UP, SOLID, L_NONE,
					"Um candeeiro de ferro fundido, com pé de degraus e uma lanterna de vidro no alto. Parece ter vindo de uma praça antiga.",
					"A chama dentro do vidro treme. O ferro tem desenhos de folhas, já gastos pela ferrugem.",
					"Alguém trouxe isso lá de cima, peça por peça. A prisão tinha pretensões."),
			new Def("os fungos brilhantes", WALL_FUNGI, -1, WALL, L_NONE,
					"Fungos minúsculos crescem nas frestas da pedra e brilham num verde-azulado. Pulsam devagar, como se respirassem.",
					"Esporos luminosos flutuam perto da parede. É bonito, de um jeito meio inquietante.",
					"Eles iluminam a sala dos dois lados da parede. Os mineiros usavam isso como lampião."),
			new Def("os cristais", WALL_CRYSTAL, -1, SOLID, L_NONE,   //974: on the floor, not the wall
					"Cristais azuis brotam de uma rachadura no chão. A luz deles vai e volta, escurece e clareia.",
					"Frios ao toque. A luz deles chega longe pela caverna.",
					"Os anões arrancavam isso para vender. Estes sobraram."),
			new Def("o feixe de luz", GEYSER, GEYSER_UP, FLOOR, L_NONE,
					"Uma fenda fina no chão. De tempos em tempos, um raio violeta sobe dela até o teto.",
					"Ficar em cima não faz nada, só arrepia os pelos do braço.",
					"Magia antiga dos anões, ainda vazando da cidade."),
			new Def("a rocha de lava", LAVA_ROCK, -1, SOLID, L_NONE,
					"Uma rocha escura com veios de lava por dentro. Esquenta o ar, mas não queima quem passa perto.",
					"A lava pulsa devagar nas rachaduras, como um coração.",
					"Aqui embaixo até as pedras estão vivas."),
			new Def("os cristais de fogo", FIRE_CRYSTAL, -1, SOLID, L_NONE,
					"Cristais vermelhos saindo de uma base de basalto. Brilham como brasa e esfriam, e brilham de novo.",
					"Quentes, mas não queimam. A luz deles é cor de sangue.",
					"Dizem que nascem onde algum demônio morreu."),
			//965: storage
			new Def("o barril aberto", BARREL_OPEN, -1, SOLID, L_FOOD,
					"Um barril sem tampa, cheio até a metade de grãos. Os ratos já descobriram.",
					"Cheira a trigo velho e poeira. Lá no fundo pode ter algo melhor.",
					"Alguém abriu e não fechou. Típico."),
			new Def("o barril enferrujado", BARREL_RUSTY, -1, SOLID, L_FOOD,
					"Os aros estão podres de ferrugem e a madeira escureceu de umidade.",
					"Um fio de ferrugem escorre pelas tábuas. Ainda aguenta, por pouco.",
					"Pela cor, está aqui embaixo há anos."),
			new Def("o barril quebrado", BARREL_BROKEN, -1, SOLID, L_FOOD,
					"Só sobrou o fundo. As tábuas estão espalhadas e os grãos pelo chão.",
					"Alguém (ou alguma coisa) arrebentou este barril com vontade.",
					"Entre as lascas ainda dá para catar alguma coisa."),
			new Def("a urna", URN, -1, SOLID, L_URN,
					"Uma urna de barro com tampa e pintura de losangos. Pesa mais do que parece.",
					"Algo tilinta lá dentro quando você encosta.",
					"Os antigos guardavam moedas assim. Ou cinzas."),
			new Def("a urna velha", URN_OLD, -1, SOLID, L_URN,
					"Uma urna desbotada, rachada de cima a baixo e com a boca lascada.",
					"O barro está tão seco que esfarela na mão.",
					"Já foi bonita. Hoje é só pó e rachaduras."),
			new Def("a urna quebrada", URN_BROKEN, -1, FLOOR, L_URN,
					"Cacos de uma urna espalhados pelo chão. O fundo ainda está de pé.",
					"Alguém quebrou para ver o que tinha dentro. Talvez tenha sobrado algo.",
					"Cuidado com os cacos."),
			new Def("o jarro", JUG, -1, SOLID, L_DRINK,
					"Um jarro de barro esmaltado de azul, com bico e alça.",
					"Ainda tem um pouco de líquido no fundo. Cheira a... água? Talvez.",
					"O esmalte está trincado, mas segura bem."),
			new Def("o pote", POT, -1, SOLID, L_DRINK,
					"Um pote azul com a boca coberta por um pano amarrado com barbante.",
					"Conserva, mel ou coisa pior. Só abrindo para saber.",
					"O barbante está firme. Quem amarrou queria guardar bem."),
			new Def("os pratos", PLATES, -1, SOLID, L_FOOD,
					"Uma pilha de pratos lascados e uma caneca em cima.",
					"Alguns ainda têm restos de comida grudados.",
					"Ninguém lava louça aqui embaixo."),
			new Def("o armário", CABINET, CABINET_UP, SOLID, L_CABINET,
					"Um armário de madeira com duas portas e puxadores de ferro.",
					"As portas rangem. Lá dentro, prateleiras empoeiradas.",
					"Bem feito. Alguém se importava com este lugar."),
			new Def("o armário quebrado", CABINET_BROKEN, CABINET_BROKEN_UP, SOLID, L_CABINET,
					"Uma das portas caiu e está escorada do lado. As prateleiras estão à mostra.",
					"Alguém revirou tudo com pressa. Talvez tenha deixado algo para trás.",
					"A dobradiça arrancada ainda balança."),
			new Def("o armário mofado", CABINET_MOULD, CABINET_MOULD_UP, SOLID, L_CABINET,
					"Um armário tomado de mofo verde, com cogumelos brotando no pé.",
					"O cheiro de umidade é forte. Melhor não respirar fundo.",
					"Seja o que for que tem lá dentro, está úmido."),
			//965: pull them once and they give a rope
			new Def("as vinhas", WALL_VINES, -1, WALL, L_ROPE,
					"Cipós finos descem pela parede, presos nas frestas da pedra.",
					"As vinhas são duras e compridas. Dariam uma boa corda.",
					"Como algo cresce aqui sem sol? Melhor não pensar."),
			new Def("a teia", WALL_WEB, -1, WALL, L_ROPE,
					"Uma teia grossa no canto da parede. A dona não parece estar em casa.",
					"Os fios são grossos como barbante. Enrolados, dariam uma corda.",
					"Tem uma aranha pequena pendurada. Ela te encara."),
			//969: marks the safe room's doors
			new Def("a placa de abrigo", SAFE_SIGN, -1, WALL, L_NONE,
					"Uma placa de madeira com uma casinha verde pintada. Do outro lado da porta: um _quarto seguro_.",
					"Alguém pendurou isso para quem viesse depois. Gentileza rara aqui embaixo.",
					"A tinta verde ainda brilha um pouco no escuro."),
			//970: points of interest - prison
			new Def("o molho de chaves", KEYS_WALL, -1, WALL, L_KEYS,
					"Um aro de ferro com chaves enferrujadas, pendurado num prego. O carcereiro nunca voltou para buscar.",
					"Chaves de celas que já não existem. Ou existem, e ninguém lembra onde.",
					"Uma delas é diferente das outras. Mais nova."),
			new Def("os dias riscados", TALLY, -1, WALL, L_NONE,
					"Riscos na parede, de quatro em quatro, cortados por um quinto. Alguém contou os dias aqui.",
					"Os riscos param no meio de um grupo. O que aconteceu no dia seguinte?",
					"Mais de cem dias. Embaixo, bem pequeno: \"ainda estou aqui\"."),
			//caves: extraction
			new Def("o carrinho tombado", CART_TIPPED, -1, SOLID, L_ORE,
					"Um carrinho de minério virado de lado. As pedras se espalharam pelo chão.",
					"As rodas ainda giram com um rangido quando você encosta.",
					"Alguém empurrou com força demais. Ou foi empurrado."),
			new Def("a poça de água", POOL, -1, FLOOR, L_WATER,
					"Uma poça de água limpa que pinga do teto. Dá para beber.",
					"A água é gelada e tem gosto de pedra. Melhor do que nada.",
					"Seu reflexo parece cansado. Muito cansado."),
			new Def("o minerador morto", MINER, -1, FLOOR, L_MINER,
					"Os ossos de um minerador, ainda de capacete. A picareta ficou do lado.",
					"A lâmpada do capacete apagou há muito tempo. A dele também.",
					"Ele cavou até onde deu. Talvez tenha deixado algo útil na bolsa."),
			new Def("o casulo", COCOON, -1, SOLID, L_COCOON,
					"Um casulo de seda pendurado. Tem algo enrolado lá dentro.",
					"O casulo se mexe? Não... é só a sua lamparina tremendo. Né?",
					"Do tamanho de um cachorro. Melhor cortar com cuidado."),
			new Def("a picareta quebrada", PICK_BROKEN, -1, FLOOR, L_STONE,
					"Uma picareta partida ao meio. O cabo estalou na pedra mais dura.",
					"A cabeça de ferro ainda tem fio. O cabo, nenhum futuro.",
					"Quem quebra uma picareta aqui embaixo não volta para buscar outra."),
			new Def("a caixa de dinamite", DYNAMITE, -1, SOLID, L_BOMB,
					"Uma caixa com bananas de dinamite e uma placa vermelha de aviso. Longe do fogo.",
					"Os pavios estão secos. Ótimo para os mineiros, péssimo para você se algo pegar fogo.",
					"Alguém riscou na tampa: \"conta até três\"."),
			//mine
			new Def("a escora", BRACE, -1, WALL, L_NONE,
					"Vigas de madeira segurando o teto da galeria. Rangem quando você passa.",
					"A madeira está rachada no meio. Melhor não encostar.",
					"Pregos enferrujados e uma marca a faca: o nome de um mineiro."),
			new Def("a lanterna de carbureto", CARBIDE, -1, WALL, L_NONE,
					"Uma lanterna de cobre pendurada num gancho. A chama branca chia baixinho.",
					"Cheira a alho queimado. É o carbureto.",
					"Quem acendeu ainda deve estar por perto."),
			new Def("o vagonete", RAIL_CART, -1, SOLID, L_ORE,
					"Um vagonete cheio de pedra e minério, parado nos trilhos.",
					"As rodas estão travadas de ferrugem. Ninguém empurra isso há anos.",
					"Brilha alguma coisa amarela no meio das pedras."),
			//dwarf city: technology
			new Def("a bigorna", ANVIL, -1, SOLID, L_WEAPON,
					"Uma bigorna anã sobre um bloco de pedra, com o martelo ainda em cima.",
					"A face está polida de tanto uso. Os anões batiam ferro aqui dia e noite.",
					"Marcas de runas no pé da bigorna. Um nome de família."),
			new Def("o barril de cerveja", ALE_KEG, -1, SOLID, L_ALE,
					"Um barril anão de carvalho escuro, com torneira de latão e uma caneca em cima.",
					"Ainda pinga. Cheira a malte e a festa que acabou mal.",
					"Os anões nunca deixam um barril pela metade. Este ficou."),
			new Def("o braseiro", BRAZIER, -1, SOLID, L_NONE,
					"Uma bacia de pedra talhada com brasas que nunca apagam.",
					"O calor é bom. Por um momento, você esquece onde está.",
					"Os anões mantinham o fogo aceso. Quem mantém agora?"),
			new Def("a estátua do rei", KING_STATUE, KING_STATUE_UP, SOLID, L_NONE,
					"A estátua de um rei anão, de barba trançada. A cabeça caiu e está aos pés dele.",
					"A placa diz: \"Ele cavou fundo demais, e o fundo cavou de volta\".",
					"A coroa ainda está na cabeça caída. Ninguém teve coragem de pegar."),
			new Def("as engrenagens", GEARS, -1, SOLID, L_TECH,
					"Uma engrenagem de ferro do tamanho de uma roda, com outra de latão encostada.",
					"Peças de alguma máquina enorme. Os dentes ainda estão afiados.",
					"Graxa velha, endurecida. Faz tempo que nada gira aqui."),
			new Def("as molas e parafusos", SPRINGS, -1, FLOOR, L_TECH,
					"Molas, porcas e parafusos espalhados pelo chão. Alguém desmontou algo com pressa.",
					"Cuidado onde pisa. Uma mola dessas salta longe.",
					"Peças pequenas, bem feitas. Coisa de anão."),
			new Def("a caldeira", BOILER, -1, SOLID, L_TECH,
					"Uma caldeira de cobre rebitada, com um manômetro e um cano torto. Ainda solta vapor.",
					"O ponteiro está no vermelho. Melhor não demorar aqui.",
					"Morna. Alguém ou alguma coisa alimentou o fogo há pouco."),
			new Def("o braço mecânico", MECH_ARM, -1, SOLID, L_RARE,
					"Um braço de latão arrancado de alguma máquina, com uma garra de três dedos.",
					"Fios saem do ombro. A garra ainda se fecha sozinha de vez em quando.",
					"Os anões construíam servos assim. Onde está o resto dele?"),
			//depths: ruin and war
			new Def("o altar de ossos", BONE_ALTAR, -1, SOLID, L_URN,
					"Uma laje de pedra negra com uma caveira, ossos cruzados e velas vermelhas.",
					"Há uma tigela com algo escuro e seco. Não é vinho.",
					"As velas queimam sem derreter. Melhor não perguntar."),
			new Def("o pilar de runas", RUNE_PILLAR, RUNE_PILLAR_UP, SOLID, L_NONE,
					"Um pilar de pedra negra com runas que brilham vermelho, como brasa.",
					"Olhar as runas por muito tempo dá dor de cabeça. E vontade de tocar.",
					"As runas pulsam devagar. No ritmo do seu coração."),
			new Def("a gaiola", CAGE, CAGE_UP, SOLID, L_RARE,
					"Uma gaiola de ferro pendurada por uma corrente. Um esqueleto encolhido lá dentro.",
					"A gaiola balança sem vento. O prisioneiro ainda segura alguma coisa na mão.",
					"Um osso caiu no chão. O resto continua esperando."),
			new Def("a fenda de enxofre", SULFUR, -1, FLOOR, L_NONE,
					"Uma rachadura no chão, crostada de enxofre amarelo. Lá dentro brilha brasa.",
					"O cheiro de ovo podre arde no nariz. Fumaça sobe devagar.",
					"O chão aqui é quente. O fundo está mais perto do que você pensa."),
			new Def("o elmo quebrado", HELM_BROKEN, -1, FLOOR, L_ARMOR,
					"Um elmo amassado e rachado, com a viseira arrancada ao lado.",
					"Quem usava não precisou mais dele. Ou da cabeça.",
					"O metal é bom. Talvez sobre algo inteiro por perto."),
			new Def("o peitoral quebrado", CHEST_BROKEN, -1, FLOOR, L_ARMOR,
					"Um peitoral de aço com um furo do tamanho de um punho bem no meio.",
					"A correia de couro foi cortada. O resto ficou para trás.",
					"Algo atravessou isso. Algo grande."),
			new Def("as grevas quebradas", GREAVES_BROKEN, -1, FLOOR, L_ARMOR,
					"Placas de perna: uma de pé, outra caída, uma joelheira rolou para longe.",
					"Ferrugem nas juntas. Este soldado não corre mais.",
					"Restos de uma batalha que ninguém venceu."),
			new Def("a coluna caída", COLUMN, -1, SOLID, L_ANY,
					"Uma coluna tombada, partida em dois. O capitel rolou até a parede.",
					"Já sustentou um salão inteiro. Agora sustenta musgo.",
					"Embaixo dela, um brilho? Ou só pedra molhada."),
			new Def("os escombros da ruína", RUINS, -1, SOLID, L_ANY,
					"Blocos de pedra talhada empilhados. Um ainda tem restos de tinta vermelha.",
					"Era uma parede com desenhos. Agora é um monte.",
					"Algo pode ter ficado soterrado aqui."),
			new Def("o chão queimado", SCORCH, -1, FLOOR, L_NONE,
					"O chão está preto de fuligem, com brasas ainda acesas no meio.",
					"Algo queimou aqui. Ou alguém.",
					"As cinzas ainda estão mornas."),
	};

	static {
		//single-tile pieces a bit smaller so they sit inside their square (player, 02/12)
		for (int id : new int[]{BARREL_, CRATE_, CRATE_FOOD_, WEAPONS_, CRATE_STONE_, CHAIR_, RUBBLE_, BONES_, SHIELD_RACK_,
				STOOL_, STRAW_BED_, RAT_NEST_, CAULDRON_, FOOD_SCRAPS_, CHAINS_, SHACKLES_, BALL_CHAIN_, OPEN_BOOK_, BURNED_BOOKS_}) {
			DEFS[id].scale = 0.9f;
		}
		DEFS[BUCKET_].scale = 0.78f;
		DEFS[CANDLES_].scale = 0.85f;
		DEFS[LAMP_].scale = 0.9f;
		DEFS[TABLE_SET_].scale = 0.92f;
		DEFS[TABLE_].scale = 0.92f;
		DEFS[DESK_].scale = 0.92f;
		DEFS[STASH_].scale = 0.9f;
		DEFS[POTION_SHELF_].scale = 0.9f;
		DEFS[LAVA_ROCK_].scale = 0.9f;
		DEFS[FIRE_CRYSTAL_].scale = 0.9f;
		for (int id = BARREL_OPEN_; id <= PLATES_; id++) DEFS[id].scale = 0.9f;   //965
		for (int id : new int[]{CART_TIPPED_, COCOON_, DYNAMITE_, RAIL_CART_, ANVIL_, ALE_KEG_, BRAZIER_, GEARS_, BOILER_,
				MECH_ARM_, BONE_ALTAR_, COLUMN_, RUINS_}) DEFS[id].scale = 0.9f;   //970
		DEFS[JUG_].scale = 0.8f; DEFS[POT_].scale = 0.85f; DEFS[PLATES_].scale = 0.85f;
	}

	public static Def get(int id) {
		return id >= 0 && id < DEFS.length ? DEFS[id] : null;
	}
}
