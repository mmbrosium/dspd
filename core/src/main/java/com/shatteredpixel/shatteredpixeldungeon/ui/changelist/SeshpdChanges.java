/*
 * seshpd - changelog of the seshpd mod, shown above the original v4.X changelog.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.ui.changelist;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;

public class SeshpdChanges {

	public static void addAllChanges(ArrayList<ChangeInfo> changeInfos) {

		ChangeInfo changes = new ChangeInfo("DSPD", true, "Dread & Starvation Pixel Dungeon. Mudanças desta versão modificada (o registro original do jogo vem logo abaixo).");
		changes.hardlight(0x88DDFF);
		changeInfos.add(changes);

		//978
		changes = new ChangeInfo("Maiores (978)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Cena final: a Monge",
				"Com o Pavor, sair da masmorra com o Amuleto agora mostra uma despedida do herói, uma por subclasse. "
				+ "A primeira é a Duelista Monge: na porta da masmorra ela arranca o terço do pescoço, segura no alto, "
				+ "solta no chão e vai embora, deixando a fé para trás. Toque na tela para pular.\n"
				+ "Dá para ver pelo Editor > Cena final. As outras subclasses vêm depois."));

		//977
		changes = new ChangeInfo("Menores (977)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Telas da ascensão",
				"Com o Pavor: pegar o Amuleto de Yendor mostra uma imagem atrás da cena do amuleto; subir com ele mostra uma tela "
				+ "por região (Salões, Cidade anã, Cavernas, Prisão, Esgoto); e sair da masmorra no fim mostra a saída ao amanhecer. "
				+ "Imagens provisórias até a arte final.\nO amuleto também aparece no Editor > Criar item > Outros, para testar."));

		//976
		changes = new ChangeInfo("Menores (976)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Telas com cara de filme velho",
				"As pinturas das telas de região e dos chefes ganharam um filtro de fita VHS / filme antigo: cor desbotada, "
				+ "linhas de varredura, grão, poeira e vinheta. Na tela, a imagem tremula de leve, uma faixa clara desce devagar "
				+ "e de vez em quando passa uma falha de fita. Só nas imagens, o jogo em si não muda."));

		//975
		changes = new ChangeInfo("Menores (975)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Chefes e mapa de testes",
				"Os golpes dos chefes ficaram maiores, mais lentos e dourados, com tremor de tela, e chefe sempre mostra o golpe. "
				+ "No mapa de testes, os Salões trazem as 6 mãos do Yog-Dzewa, cada uma na sua sala."));
		changes.addButton(new ChangeButton(Icons.get(Icons.BACKPACK_LRG), "Editor e arte",
				"Editor > Itens > _Esvaziar mochila_: apaga tudo o que está na mochila (fica o que está equipado e as bolsas), "
				+ "para limpar o que vazou do mapa de testes antes do 974.\n"
				+ "Caldeira e escora redesenhadas; o contorno preto das peças de cenário virou um tom escuro da própria cor."));

		//974
		changes = new ChangeInfo("Maiores (974)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Telas de carregamento",
				"Cada região tem 3 pinturas que se alternam de andar em andar, agora borradas e enevoadas, como quadros. "
				+ "A tela do chefe aparece sempre que tu desce para o andar dele enquanto ele estiver vivo.\n\n"
				+ "Nova opção em Configurações > Interface: _pular a introdução de chefes já abatidos_ (mostra só a imagem)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), "Versão de PC",
				"Interface maior por padrão. O botão de tela troca entre _tela cheia_, _tela cheia em janela_ e janelas de "
				+ "tamanho fixo (1280x720, 1600x900, 1920x1080) e modo celular.\n"
				+ "Atalho: _M_ abre o menu de trapaças, se a partida tiver trapaças (dá para trocar a tecla nos controles)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Mapa de testes",
				"Nova galeria embaixo da sala do rato de treino, com todas as peças de cenário (as animadas primeiro) e a "
				+ "tábua com pregos, para testar animação e arte.\n\n"
				+ "Lá nada de ruim pega no herói (inclusive o Estressado). Os chefes não saem mais da arena: se tu sai, eles esperam."));

		changes = new ChangeInfo("Correções (974)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Correções",
				"Sair do mapa de testes por teleporte não dá mais conquista nem deixa os itens de lá com o herói.\n"
				+ "12 ícones de itens que apareciam cortados (creme de polir, nó de fungo, lampião, frasco, coquetel, máscara, "
				+ "luva, saco, cristal, gota de óleo, capa leve) foram arrumados.\n"
				+ "Poste e candeeiro com a cabeça menor; cristais das cavernas no chão, não na parede; tábua com pregos sem o "
				+ "contorno preto."));

		//973
		changes = new ChangeInfo("Maiores (973)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Mapa de testes repaginado",
				"_Norte:_ os inimigos, cada um na sua sala.\n"
				+ "_Sul:_ um rato de treino que não reage (para ver a animação das armas), uma sala de grama alta, pisoteada e baixa "
				+ "com o brilho de coisa escondida, uma sala alagada com itens na água, uma sala com os objetos de vasculhar do andar "
				+ "e a arena do chefe.\n"
				+ "_Fim do corredor:_ a vitrine com todos os itens novos do mod (armaduras, comidas, ervas, bebidas, tralhas...).\n\n"
				+ "Lá é só para testar: vasculhar mostra a fumacinha e o som, mas não sai nada; os itens da vitrine, da água e da grama "
				+ "não podem ser pegos (as armas, poções e pergaminhos do corredor podem, para equipar e testar). "
				+ "A placa troca também os objetos e o visual do chão conforme o andar escolhido. O mapa já vem todo revelado."));

		changes = new ChangeInfo("Menores (973)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Logo nova e ícone provisório",
				"Tela de título com a logo do DSPD: _Dread_ em cima, _and_ no meio entre duas chamas pretas com um leve roxo, "
				+ "_Starvation_ embaixo e _Pixel Dungeon_ pequeno por último, em letra gótica com a pedra do jogo original. "
				+ "O ícone do aplicativo virou um lampião aceso; na tela do celular o nome continua DSPD. "
				+ "Os créditos originais seguem intactos em Sobre."));

		changes = new ChangeInfo("Maiores (973d)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Telas de região e de chefe",
				"Com o Pavor, cada região tem a sua própria imagem na tela de carregamento e um texto de entrada novo, "
				+ "no clima de fome e medo.\n\n"
				+ "E na primeira vez que você desce para o andar de um chefe (5, 10, 15, 20 e 25) aparece uma tela com a imagem dele e "
				+ "uma historinha de quem ele é, com o botão _Enfrentar_.\n\n"
				+ "As imagens ainda são provisórias, até a arte final ficar pronta."));

		changes = new ChangeInfo("Menores (973e)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Primeira arte das telas",
				"As telas de região (esgoto, prisão, mina, cidade anã e profundezas) e as dos cinco chefes ganharam a primeira versão "
				+ "da arte nova, no lugar dos provisórios. Ainda vão ser ajustadas para combinar mais com o jogo."));

		//972
		changes = new ChangeInfo("Maiores (972)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Mapa de testes com chefes",
				"Cada inimigo fica numa sala fechada por porta (sem o \"!?\" toda hora) e o chefe da região numa arena 7x7. "
				+ "Uma placa provisória perto da escada (e outra na porta da arena) escolhe o andar: troca os inimigos e o chefe "
				+ "(Goo, Tengu, DM-300, Rei dos Anões, Yog-Dzewa).\n\n"
				+ "Lá os inimigos levam sempre 0 de dano e não morrem, para testar animações e combate; nada vai para conquistas "
				+ "ou bestiário, o chefe não tranca o andar e o peso da mochila não conta."));

		changes = new ChangeInfo("Correções (972)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Correções",
				"9 peças de cenário voltaram para a arte anterior (dinamite, barril de cerveja, bigorna, engrenagens, molas, braço, "
				+ "vagonete, gaiola, elmo).\nO jogo agora se chama DSPD também nos links e no pacote de PC."));

		//971
		changes = new ChangeInfo("Maiores (971)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Luz que respeita paredes",
				"A luz agora para nas paredes e nas portas fechadas: uma tocha na sala vizinha não ilumina mais a sua. "
				+ "Tochas, barris de fogo, fogueiras e as outras luzes continuam desenhadas depois de vistas, junto com a luz delas. "
				+ "O topo das paredes já vistas não fica mais preto (parecia corredor vazio)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Painel com chances",
				"Siglas em maiúscula e minúscula. Precisão e esquiva agora mostram a _chance_ contra os inimigos do andar, "
				+ "e a esquiva se divide em _física_ e _mágica_ (magia mira com o dobro da precisão)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Cenário repaginado",
				"19 peças de cenário da mina, cidade anã e profundezas com arte nova (estátua do rei, pilar de runas, caldeira, "
				+ "braseiro, altar de ossos, restos de armadura e outras)."));

		changes = new ChangeInfo("Menores (971)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Sono e brilho",
				"Com sono: a descrição ensina a dormir (segurar o botão de esperar sem inimigos à vista) e mostra quanto falta; "
				+ "dormir tira o cansaço duas vezes mais rápido.\n\n"
				+ "O brilho de coisas para explorar pisca mais forte e mais vezes; nas paredes ele fica na frente da parede."));

		changes = new ChangeInfo("Correções (971)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Correções",
				"Luz de tocha \"fantasma\" (vinha de uma tocha fora de vista ou da sala ao lado).\n"
				+ "28 ícones de itens com a base cortada (argila, terra seca, barro, cascalho e outros) agora têm o contorno fechado embaixo."));

		//970
		changes = new ChangeInfo("Maiores (970)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Pontos de interesse por região",
				"Quanto mais fundo, mais coisa para explorar. O esgoto fica como estava; cada região abaixo ganha mais peças e mais salas com tema.\n\n"
				+ "_Prisão:_ molho de chaves e dias riscados na parede.\n"
				+ "_Cavernas (extração):_ carrinho tombado, poça de água (beber mata a sede), minerador morto, casulo de aranha "
				+ "(cuidado ao cortar), picareta quebrada e caixa de dinamite.\n"
				+ "_Mina:_ escoras, lanterna de carbureto, vagonete e dinamite.\n"
				+ "_Cidade anã (tecnologia):_ bigorna, barril de cerveja (tira uma caneca), braseiro, estátua do rei sem cabeça, "
				+ "engrenagens, molas e parafusos, caldeira e braço mecânico.\n"
				+ "_Profundezas (ruína e guerra):_ altar de ossos, pilar de runas, gaiola pendurada, fenda de enxofre, elmo, peitoral e grevas "
				+ "quebrados, coluna caída, escombros e chão queimado."));
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Salas com tema no fundo",
				"Cavernas: _galeria de mineração_, _acampamento de mineiros_ e _ninho de aranhas_. "
				+ "Cidade anã: _oficina_, _casa de máquinas_ e _salão_. Profundezas: _campo de batalha_, _ruínas_ e _santuário_. "
				+ "A mina tem a sua _frente de lavra_. E quanto mais fundo, mais salas com tema por andar."));
		changes.addButton(new ChangeButton(Icons.get(Icons.BACKPACK), "Armaduras e armas de volta",
				"Elmos, peitorais e grevas quebrados das profundezas podem ter _armaduras e armas de verdade_ (gastas). "
				+ "Gaiolas e braços mecânicos às vezes guardam anéis e varinhas."));
		changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), "Luzes novas",
				"Lanterna de carbureto (branca), braseiro (fogo), pilar de runas (vermelho), fenda de enxofre (amarelo), "
				+ "velas do altar e brasas do chão queimado."));

		//969
		changes = new ChangeInfo("Maiores (969)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.BACKPACK), "Mochila maior = itens mais leves",
				"Cada nível de mochila agora faz _todos os itens pesarem menos_ (cerca de 9% por nível: o que pesava 0,8 kg passa a 0,6 kg lá pelo nível 4) "
				+ "e aumenta a _capacidade em +2 kg_ por nível (20, 22, 24...)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Incógnito",
				"A trapaça \"inimigos não atacam\" virou _Incógnito_: os inimigos simplesmente _não te veem_. Sem \"!\" nem \"?\" em cima deles, "
				+ "e quem já estava te caçando volta a vagar."));
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Sala segura com placa",
				"Toda sala segura tem uma _placa de madeira com uma casinha verde_ na parede ao lado da porta, e o lampião de dentro brilha _verde_. "
				+ "Dá pra achar de longe."));
		changes.addButton(new ChangeButton(Icons.get(Icons.ALERT), "Armadilhas",
				"As tábuas com pregos usam a _arte nova_ em tudo (no chão, no ícone e na janela), sem a grade laranja antiga, e continuam visíveis depois de pisadas. "
				+ "Quanto _mais fundo_, mais tábuas por andar."));

		changes = new ChangeInfo("Menores (969)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), "Editor",
				"Menu de Status _compacto_: trapaças em duas colunas, letra menor. Os botões de teste foram para uma janela própria, _Testes..._"));
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Luz",
				"A luz do _poste_ e do _candeeiro_ sai da cabeça deles (um quadrado acima), não do pé. "
				+ "Nas _cavernas_ as paredes não ficam mais claras que o chão na frente delas."));

		changes = new ChangeInfo("Correções (969)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(ChangeIcons.V061_BUGFIX, com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene.class, "bugfixes"),
				"- Estante, mesa e outros móveis não aparecem mais em _salas queimadas_, campos minados, salas de ritual e outras salas especiais\n"
				+ "- O peso das _correntes etéreas_ (e de tudo) agora cai com a mochila"));

		//968
		changes = new ChangeInfo("Editor (968)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.STAIRS), "Mapa de testes",
				"No _Teleporte de andar_, embaixo de \"Ir\": um corredor com uma salinha 3x3 para _cada inimigo comum e raro_ (sem chefes), "
				+ "cada uma com tocha e o inimigo preso no meio. Eles batem, mas _não machucam_.\n\n"
				+ "No chão: _todas as armas_ (tiers 1 a 5 e de arremesso), _varinhas_, _poções e pergaminhos com as versões exóticas_, já identificados. "
				+ "Lá nada gasta e as armas pedem _força 0_.\n\n"
				+ "_Ao sair, você volta exatamente como entrou:_ mochila, vida, experiência, ouro e o que você conhecia de poções e pergaminhos. "
				+ "Diário e emblemas não contam nada do que acontece lá. O mapa é refeito a cada entrada."));
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Inimigo",
				"Novo botão no editor: escolha a região (1-4, 6-9, 11-14, 16-19, 21-24), o inimigo (sem chefes) e toque no chão onde ele vai nascer. "
				+ "Não gasta turno. No mapa de testes ele já nasce preso no lugar."));

		//967
		changes = new ChangeInfo("Maiores (967)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MACE), "Efeitos de golpe por tier",
				"Quando um golpe acerta, aparece um efeito em cima do alvo, de acordo com o tipo da arma e o _tier_ (1 a 5). O crítico usa o tier de cima.\n\n"
				+ "_Contundente:_ estrela, faíscas, onda de choque, explosão de fogo e coluna de luz.\n"
				+ "_Corte:_ meia-lua fina, grossa, com eco, em X e meia-lua grande com estilhaços.\n"
				+ "_Estocada:_ faísca, losango, estrela com anel, anel duplo e estrela com linhas de velocidade."));
		changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "Golpes dos inimigos em você",
				"Cada golpe de inimigo que te acerta mostra o seu efeito: _mordida_ (mandíbula fechando), _garra_, _pinça_, _ferrão_, "
				+ "_esmagar_, _chicote_ e _cuspe_."));

		changes = new ChangeInfo("Correções (966d-967)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(ChangeIcons.V061_BUGFIX, com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene.class, "bugfixes"),
				"- O golpe especial de um inimigo podia _travar o jogo_ de vez\n"
				+ "- O jogo agora se chama _DSPD_ (Dread & Starvation Pixel Dungeon); os saves continuam onde estavam"));

		//966
		changes = new ChangeInfo("Maiores (966)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_NET), "Rede de pesca",
				"No caldeirão: _1 madeira_ (graveto ou tábua) + _2 cordas, trapos ou panos rasgados_. Também aparece em caixas e armários.\n\n"
				+ "Jogue numa água com pelo menos _3x3_ e espere de _10 a 300 turnos_: vem _peixe_, _carne de piranha_ ou tralha do fundo. "
				+ "Dura 3 lances. As piranhas também deixam carne quando morrem."));
		changes.addButton(new ChangeButton(Icons.get(Icons.CHALLENGE_COLOR), "Tudo só no desafio",
				"Sem o desafio _Pavor e Inanição_, o jogo volta a ser o original: golpes, animações, luz, cenário e mecânicas novas só "
				+ "aparecem com ele ligado. O _editor_, os números dos inimigos e os nomes novos das armaduras também. Painel de atributos e buscador de seed continuam sempre disponíveis."));

		changes = new ChangeInfo("Menores (966)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Painel de atributos em 3 modos",
				"Ajustes: _Ícones_ (só ícone e número), _Siglas_ (VDA 100%, DAN 1-8...) ou _Nomes_ completos. Nas sombras, o olho fica roxo."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_FISH), "Sala de estar e chão limpo",
				"Sala com tema nova no esgoto: mesa, cadeiras, estantes e livros. No chão, só o que a masmorra gera; óleo e ervas "
				+ "vêm de móveis e do mato. Sem lampião a luz é de 5x5."));

		changes = new ChangeInfo("Correções (966)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(ChangeIcons.V061_BUGFIX, com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene.class, "bugfixes"),
				"- Barril de fogo e móveis parecendo presos na parede da frente\n"
				+ "- O topo das paredes e os cantos sumiam no escuro\n"
				+ "- Golpes novos apareciam fora do desafio\n"
				+ "- Mensagem das sombras repetindo no registro\n"
				+ "- Se o jogo fechar, a tela inicial mostra o erro pra mandar ao desenvolvedor"));

		//965: in the base game's style, major and minor changes
		changes = new ChangeInfo("Maiores (964-965)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.GREATAXE), "Golpes com peso",
				"Cada arma tem seu efeito de golpe: _corte_ (espadas, machados, foices), _estocada_ (adagas, lanças) e _impacto_ "
				+ "(maças, martelos). A cor do rastro segue a força do golpe, o _crítico_ faz um arco maior, e as armas pesadas dão um "
				+ "pulinho e tremem a tela.\n\nOs inimigos que esmagam (brutos, golens, slimes) agora pulam _no próprio lugar_ e o "
				+ "impacto aparece no chão."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_FLINT), "Fogueira",
				"Uma fogueira por andar comum (não nos andares de chefe nem no anterior). Parado a até 2 quadrados dela, sem inimigos à "
				+ "vista, ela devolve até _5% de cada atributo_: vida, fome, sede, mente e cansaço, uma vez por fogueira. O que já está "
				+ "cheio vai para o resto.\n\nTocando nela: _cozinhar carne crua_ ou _jogar algo no fogo_. Examinar mostra o que ainda "
				+ "pode dar."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_LAMP_LIT), "Luzes de cada região",
				"Prisão: _candeeiros_ de ferro fundido. Cavernas: _fungos brilhantes_ e _cristais_ nas paredes, que acendem e apagam. "
				+ "Cidade dos anões: _feixes de luz_ violeta saindo do chão. Profundezas: _rochas de lava_ e _cristais de fogo_."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHEST), "Depósitos de verdade",
				"Peças novas de cenário: _barril aberto_ (com grãos), _barril enferrujado_, _barril quebrado_, _urna_, _urna velha_, "
				+ "_urna quebrada_, _jarro_, _pote_, _pilha de pratos_ e _armário_ de duas portas (normal, quebrado e mofado).\n\n"
				+ "Aparecem nos depósitos, cozinhas, refeitórios, salas da guarda e capelas, e soltas pelos andares. Barris dão comida e "
				+ "temperos, urnas dão _moedas_ (às vezes uma pedra rúnica), jarros e potes dão _bebidas_ e armários um pouco de tudo."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_ROPE), "Vinhas, teias e corda",
				"Esgoto e cavernas têm _vinhas_ e _teias_ nas paredes (na prisão, só teias). Puxe uma vez e ganhe uma _corda improvisada_.\n\n"
				+ "A corda é _tralha_ para o ferreiro e, no caldeirão, _corda + graveto = tala_."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.AMULET), "Amuleto x quarto seguro",
				"Com o Amuleto de Yendor em mãos os quartos seguros _não protegem mais_: inimigos podem entrar. Mas ainda escondem você: "
				+ "dentro de um, nada é chamado até lá. As fogueiras também param de aquecer. A subida é um desafio."));

		changes = new ChangeInfo("Menores (964-965)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_POT_POWDER), "Cerca de 100 ícones novos",
				"Ervas, pós, poções, bebidas, comidas, ferramentas e tralhas redesenhados, em pixel art mais caprichada.\n\n"
				+ "Poções _grandes_ usam o frasco redondo; as _menores_ (cura menor, tônicos, álcool) usam um _tubo_ fino, e a cruz da "
				+ "cura menor agora é azul. Pederneira nova (pedra, fuzil de ferro e faíscas)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.SLEEP), "Fome e sede com pausa",
				"Depois de comer, a fome fica parada por _30 turnos_; depois de beber, a sede por _15 turnos_. Ninguém fica com fome logo "
				+ "depois de almoçar."));
		changes.addButton(new ChangeButton(Icons.get(Icons.INFO), "Painel de atributos",
				"O painel do canto da tela usa letra um pouco maior no PC e o tamanho certo no celular."));

		changes = new ChangeInfo("Correções (964-965)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(ChangeIcons.V061_BUGFIX, com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene.class, "bugfixes"),
				"- O painel de atributos ficava _gigante_ no celular\n"
				+ "- Dois pixels cinza dentro do frasco vazio\n"
				+ "- Os tubos das poções menores sumiam quando reduzidos"));

		changes = new ChangeInfo("Comidas e receitas (963)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_CROP + 24), "30 vegetais, frutas, legumes e fungos",
				"Alface, repolho, pimentões, brócolis, pepino, laranja, melancia, manga, morango, tomate, abóbora, batatas, shimeji, shitake e mais. "
				+ "Aparecem em caixas de comida e pelo chão.\n\nCada um estraga no seu ritmo: _folhas muito rápido_, frutas moles rápido, "
				+ "frutas duras e vegetais num tempo razoável, _raízes e abóbora bem devagar_. Frutas matam um pouco a sede."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_SPICE + 6), "Temperos",
				"Manjericão, alho, alho poró, cebola, cebolinha, cebola roxa, sal, açúcar, pimenta e salsinha (e o alecrim). "
				+ "_Nunca estragam_. Aparecem mais em _barris_. Vão para a bolsa de veludo."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_DISH + 1), "Pratos típicos",
				"No caldeirão:\n- 1 vegetal/legume/fungo sozinho = _assado_ (\"abóbora assada\")\n- 1 fruta sozinha = _fruta seca_ (nunca estraga)\n"
				+ "- 2 iguais + água do odre = _sopa de X_\n- 2 diferentes + água = _sopa de legumes_\n- comida começando a estragar + água = _sopa de restos_ (salva a comida)\n"
				+ "- sal + pepino/vagem/repolho = _picles_ (nunca estraga)\n- açúcar + fruta = _geleia_ (nunca estraga, acalma a cabeça)\n"
				+ "- qualquer tempero + carne + qualquer planta = _refeição completa_ com nome do prato (\"ensopado de abóbora\", \"lombo com manga\")."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_NACO + 1), "Nacos de carne",
				"Ratos às vezes deixam um _naco de rato_ (1 em 4) e gnolls brutos um _naco de bruto_ (1 em 2). É carne crua pequena: estraga, "
				+ "e serve na refeição completa."));

		changes = new ChangeInfo("Cura, bebidas e sono (962)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_POWDER + 6), "Escada de cura e pó",
				"Erva sozinha: _15%_. Frasco + erva: _25%_. Frasco + 2 ervas: _40%_. Frasco + pó: _55%_. Frasco + 2 pós: _70%_.\n\n"
				+ "_Pó_: erva sozinha no caldeirão (gasta 1 de energia). Não se come, só mistura:\n"
				+ "- vermelho + azul = _roxo_ (cura 40%, limpa e imuniza)\n"
				+ "- azul + amarelo = _verde_ (limpa, imuniza e acalma a mente)\n"
				+ "- vermelho + amarelo = _laranja_ (cura 40% e +40 de mente)\n"
				+ "- dois iguais = _duplo_ (vermelho 70%, azul imunidade de 150 turnos, amarelo +85 de mente)\n\n"
				+ "Mente: erva amarela +20, tônico +30, tônico forte (2 ervas) +55."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_HORTELA), "Ervas de mascar",
				"_Hortelã_: +15 de mente na hora. _Menta_: +15 de mente aos poucos e cura o enjoo. _Erva-doce_: +10 de mente e engana a fome."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_WINE_LARGE), "Bebidas",
				"Cerveja e vinho não deixam mais bêbado: curam vida e mente. Cerveja 5%/+5, caneco grande 10%/+10, garrafinha de vinho 10%/+15, "
				+ "garrafa de vinho 20%/+25. Frasco de água limpa cura 20%.\n\n"
				+ "Novas: _leite_, _água com mel_, _chá de ervas_, _mosto_ e _caldo_. Aparecem em despensas, prateleiras e lojas."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_MEAL), "Comida que cura e refeições",
				"Comer cura um pouco aos poucos: comida que não estraga 2%, fresca 4% (+2% se cozida), arriscada 1%, podre nada.\n\n"
				+ "Novo tempero _alecrim_. No caldeirão: _alecrim + carne + cenoura, batata ou maçã_ = assado com alecrim, ensopado de batata "
				+ "ou lombo com maçã. Enche como torta de carne e deixa _bem alimentado_. Estraga devagar."));
		changes.addButton(new ChangeButton(Icons.get(Icons.SLEEP), "Dormir fora da cama",
				"Segure o botão de esperar sem inimigos à vista: o herói dorme ali mesmo e a tela escurece. A vida volta conforme o chão: "
				+ "_grama 100%_, _chão 70%_, _água 30%_. O cansaço passa. Fome e sede andam a 20% (na cama, 10%).\n\n"
				+ "Inimigo chegando te acorda assustado: _Ainda acordando_ por 3 turnos (sem varinhas nem arremesso). "
				+ "Dormir no mato alto esconde você; na água é fácil ser notado. Mais ervas pelos andares."));

		changes = new ChangeInfo("Peso e mochila (961)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_PACK + 1), "Mochila que cresce",
				"Os bolsos costurados saíram. Agora a _mochila evolui_ nas lojas, +4 espaços por nível:\n"
				+ "- nível 2 (1ª loja, 400 de ouro): camuflagem ocre, vem com a _bainha de armas_\n"
				+ "- nível 3 (2ª loja, 800): cinza, vem com as _amarras de armadura_\n"
				+ "- nível 4 (3ª loja, 1200): deserto, vem com a _bolsinha de relíquias_ (artefatos e anéis)\n"
				+ "- nível 5 (4ª loja, 1600): vermelha, com um objeto da sua subclasse. Ganha as cores do herói quando a armadura é encantada com a coroa do rei.\n\n"
				+ "Se pular uma loja, a próxima oferece o nível que faltou."));
		changes.addButton(new ChangeButton(Icons.get(Icons.BACKPACK), "Peso",
				"Todo item tem peso (kg, ou libras nas configurações). Ouro não pesa. A capacidade vem da classe (Guerreiro 30, Duelista 26, "
				+ "Caçadora 22, Clériga 20, Ladino 20, Mago 18), da subclasse (+4 nas de força, +2 nas outras) e da força (+1 por ponto acima de 10).\n\n"
				+ "Cada compartimento que você tem tira 5% do peso (até 35%).\n\n"
				+ "_Até 40%_: leve, +esquiva e +dano surpresa. _70-100%_: pesado, +dano físico com a força. _100-125%_: lento e cansa mais. "
				+ "_125-150%_: muito lento e esquiva menos. _Acima de 150%_: não anda.\n\n"
				+ "Nova linha _Carga_ nos atributos. O peso aparece na descrição de cada item."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_JUNK + 5), "Tralha",
				"26 tipos de tralha pelos andares e nos cenários: pano gasto, lâminas quebradas, engrenagens, madeiras, pregos tortos, ossos...\n\n"
				+ "Cada uma vale _1 de energia_ no caldeirão, ou _25 a 50 de favor_ com o ferreiro (conforme o tamanho). "
				+ "No menu do ferreiro, _Tralha_: entregar tudo de uma vez ou escolher uma por uma."));
		changes.addButton(new ChangeButton(Icons.get(Icons.JOURNAL), "Histórico",
				"Menu (três pontinhos) > _Histórico_: mostra as últimas 300 mensagens do registro."));

		changes = new ChangeInfo("Segundo teste no celular (960)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_POT_RED2), "Cura nova",
				"Toda cura agora é _aos poucos_ (regeneração), nunca de uma vez.\n\n"
				+ "No caldeirão, com um _frasco vazio_:\n"
				+ "- 1 erva vermelha = _poção vermelha_ (45%), 1 de energia\n"
				+ "- 2 ervas vermelhas = _poção de cura_ (75%), 3 de energia\n"
				+ "- vermelha + azul = _poção limpadora_ (40%, tira efeitos ruins e dá 50 turnos de imunidade), 1 de energia\n"
				+ "- amarela = _tônico amarelo_ (mente, pânico, cansaço, sono e um pouco de vida), 1 de energia\n"
				+ "- Poção de Cura + 2 de energia = 2 _poções de cura menores_ (2/3 cada)\n\n"
				+ "O frasco volta vazio depois de beber. Frascos e poções também aparecem explorando."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_CLAY), "Materiais e frascos",
				"Alguns matos altos _brilham verde_: toque para achar graveto, lascas de pedra, cascalho, pederneira, palha, argila, "
				+ "barro, lama ou terra seca. Todos viram energia no caldeirão.\n\n"
				+ "_Argila (ou barro, ou lama) + água do odre_ = frasco vazio. _Terra seca + água_ = barro."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_APPLE), "Comida + erva",
				"No caldeirão, _uma erva + uma comida que estraga_ = a comida dura _mais 150 passos_ e leva o efeito da erva. "
				+ "Funciona com comida cozida e congelada também (soma com a duração dela). Uma erva por comida.\n\n"
				+ "O ícone da comida mostra quantos passos faltam para estragar. As receitas estão na página de comida do guia de alquimia."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_FOOD_BAG), "Bolsas",
				"Ervas e materiais vão na bolsa de sementes. Óleo, frascos, poções novas e creme de polir vão na bolsa de poções. "
				+ "Nova _sacola de comida_ nas lojas (enquanto você não tiver uma)."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_LAMP_LIT), "Luz e lampião",
				"A masmorra tem luz própria agora: tochas, fogueiras, barris de fogo, velas, lampiões e postes. Os inimigos preferem "
				+ "andar no escuro, mas às vezes entram na luz.\n\n"
				+ "Lampião apagado: no escuro você só enxerga as casas ao seu lado. Aceso: visão normal. O lampião mostra os passos que "
				+ "faltam e avisa quando faltam 20. A mente agora sobe bem mais rápido na luz e com o lampião."));
		changes.addButton(new ChangeButton(Icons.get(Icons.BUFFS), "Atributos e perguntas",
				"Nova linha _Velocidade de ataque_. Toque numa linha na aba de efeitos do herói para ver a explicação. O painel desceu "
				+ "um pouco para não brigar com o ícone de ação.\n\n"
				+ "Tela de perguntas: alinhamentos em colunas (bom, neutro, mau), a descrição não fica presa da pergunta anterior, o (i) "
				+ "explica os números e os botões subiram."));
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Outros",
				"- A escada do andar 1 não volta mais para o andar 0.\n"
				+ "- Tábua com pregos: parece uma tábua solta no chão, bem apagada (5 jeitos), e continua sendo armadilha.\n"
				+ "- Corredores largos sem pedacinhos de parede soltos.\n"
				+ "- Efeitos ao contato (sangramento, infecção...) bem mais raros.\n"
				+ "- O odre explica como purificar a água."));

		changes = new ChangeInfo("Correções do teste no celular (959)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Andar 0 e escadas",
				"O andar 0 não tem mais escada para cima: você começa no cascalho do jardim. A escada para cima do andar 1 "
				+ "volta para o andar 0 (antes levava a salas vazias \"-1\", \"-2\"...).\n\n"
				+ "A lista de jogos salvos mostra \"0\" para quem está no andar 0."));
		changes.addButton(new ChangeButton(Icons.get(Icons.ALERT), "Inimigos",
				"O \"!\" fica em cima do inimigo enquanto ele estiver te caçando. A ficha do inimigo mostra o que ele está fazendo "
				+ "(dormindo, vagando, procurando, te caçando) e os números dele: dano, precisão, esquiva, defesa, velocidade e vida."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WATERSKIN), "Fonte",
				"Pisar na fonte não faz mais nada sozinho. Toque nela: _Encher o odre_, _Lavar as feridas_ ou _Sair_."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_POCKET), "Mochila e bolsas",
				"Os bolsos costurados agora aparecem de verdade na mochila (a janela cresce). Bolsa de sementes, de pergaminhos, "
				+ "de poções e aljava têm o _dobro_ de espaço."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_LAMP_LIT), "Luz, visibilidade e mente",
				"Masmorra mais clara e lampião iluminando mais longe. Visibilidade: só a luz do lugar = até 75%, só o lampião = 75%, "
				+ "os dois juntos = 100%. Ficar na luz ou com o lampião aceso recupera a _mente_ (mais rápido com os dois).\n\n"
				+ "A aba de efeitos do herói agora mostra os atributos (dano, fome, sede, visibilidade, mente, lampião)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), "Outros",
				"Botões da tela de perguntas não se sobrepõem mais. A cama do quarto seguro tem nome ao tocar e não fica coberta de musgo."));

		changes = new ChangeInfo("Andar 0, quartos seguros e mais (958)", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_LAMP_LIT), "Andar 0",
				"No Pavor, a partida começa no _andar 0_: o jardim diante da fortaleza, o portão, um corredor com o caldeirão, "
				+ "o quarto da escada e um _quarto seguro_. Lá nada acontece: sem fome, sem sede, sem cansaço, sem morte.\n\n"
				+ "Na chegada dá para explorar, começar ao lado da escada ou pular direto para o andar 1."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHEST), "Quartos seguros",
				"Nos andares 4, 9, 14, 19 e 24 há um _quarto seguro_ (os andares de chefe têm mapa fixo, por isso ficam um antes). "
				+ "Nenhum inimigo entra nem ataca lá dentro.\n\n"
				+ "- _Cama:_ dormir tira o Cansado e o Machucado e recupera vida (a fome e a sede continuam).\n"
				+ "- _Baú:_ o mesmo baú em todos os quartos seguros, 12 itens.\n"
				+ "- Na primeira visita aparece uma dica."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_POCKET), "Bolso",
				"Bolsos aparecem pelos andares (0 a 2 por andar). _Costure_ um na roupa e a mochila ganha +1 espaço, até +10."));
		changes.addButton(new ChangeButton(Icons.get(Icons.DEPTH), "Tábuas com pregos e corredores largos",
				"_Tábuas com pregos_ escondidas a partir do andar 2: ferem, fazem sangrar, aleijam e podem infeccionar. "
				+ "Um aviso no log diz quando o andar tem tábuas.\n\n"
				+ "Os corredores agora costumam ter _3 de largura_ (os de 1 ficaram raros)."));
		changes.addButton(new ChangeButton(Icons.get(Icons.SKULL), "Inimigos mofados e podres",
				"Qualquer inimigo comum pode vir _mofado_ ou _podre_:\n\n"
				+ "- _Mofado:_ soltando esporos. Os golpes podem dar enjoo e, ao morrer, ele estoura numa nuvem de esporos. A máscara protege.\n"
				+ "- _Podre (falta um membro):_ menos vida e mais lento, mas a mordida infecciona."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), "Capa de espinhos (provisória)",
				"A velha capa de espinhos voltou com outra função: não devolve dano (isso é o encantamento Espinhos). "
				+ "Os golpes que você leva a deixam _eriçada_, e eriçada ela _prende e deixa lento_ quem te ataca corpo a corpo. "
				+ "Uma por partida, a partir do andar 6."));
		changes.addButton(new ChangeButton(Icons.get(Icons.SEED), "Seed na partida e modo celular",
				"- Menu → _Seed da partida_: código e itens dos andares que você já alcançou. Com trapaças: todos os andares, nova partida com a seed e o Seed Finder.\n"
				+ "- PC: Ajustes → Tela → _Modo celular_ deixa a janela em pé, como um celular.\n"
				+ "- Mago, Ladino, Caçadora, Duelista e Clériga agora também mudam de visual com cada armadura."));

		changes = new ChangeInfo("Ferreiro e mina", false, null);
		changes.hardlight(0xCCCCCC);
		changeInfos.add(changes);
		changes.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite(), "Menu do ferreiro",
				"Falar com o ferreiro agora abre _quatro menus_:\n\n"
				+ "- _Conversar:_ papo e dicas de combate.\n"
				+ "- _Missões:_ o serviço da mina, o progresso e a entrega do minério.\n"
				+ "- _Manutenção:_ limpar o equipamento e afiar armas.\n"
				+ "- _Forja:_ reforjar, endurecer, aprimorar e o resto.\n\n"
				+ "Ícones novos para a luva mágica, a bolsa purificadora, os estilhaços e o nó de fungo.\n\n"
				+ "Todos os itens novos agora têm a sombra suave dos itens originais, sem contorno preto sólido."));
		changes.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite(), "Mina do ferreiro: elevador",
				"Debaixo da forja tem um _elevador_ para _três andares de mina_, um serviço em cada. Vá e volte quando quiser:\n\n"
				+ "- _1º andar, cristais:_ a _luva mágica_ arranca _estilhaços de cristal_ sem quebrar. Chefe: cristal gigante.\n"
				+ "- _2º andar, gnolls:_ a _picareta_ cava o _ouro escuro_. Chefe: gnoll gigante.\n"
				+ "- _3º andar, fungos:_ a _bolsa purificadora_ colhe os _nós de fungo_. Chefe: cogumelo gigante.\n\n"
				+ "Sem a ferramenta certa o minério vira pó. Cada andar paga até 2000 de favor (40 peças) + 1000 pelo chefe; "
				+ "estilhaço além de 40 vale +25. Entregue tudo ao ferreiro para virar favor.\n\n"
				+ "_Tudo do ferreiro custa favor_ (afiar, limpar, serviços da forja). Acabou o favor, acabou."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_SPORE_MASK), "Missão dos fungos",
				"A mina tomada pelo fungo agora pode ser jogada. O _cogumelo gigante_ solta esporos quando você chega perto, em ciclo: "
				+ "_tóxico, tóxico, corrosivo_.\n\n"
				+ "Há _2 máscaras de esporos_ no andar dos fungos. Cada uma protege por _300 turnos_, e só contra o gás de lá."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_WHETSTONE), "Afiar",
				"Serviço novo do ferreiro. Cada tipo de arma tem dois fios para escolher:\n\n"
				+ "- _Lâminas:_ sangramento ou desestabilizar (-15% de precisão do alvo).\n"
				+ "- _Machados:_ sangramento ou aleijar.\n"
				+ "- _Impacto:_ tontura ou enfraquecer.\n"
				+ "- _Perfurantes:_ aleijar ou desestabilizar.\n\n"
				+ "20% de chance por golpe. Dura _100 golpes_; depois só o fio se vai, a arma não estraga. Custa 300 de favor."));

		changes = new ChangeInfo("Pavor e Inanição", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton(new ChangeButton(Icons.CHALLENGE_COLOR.get(), "Novo desafio",
				"_Pavor e Inanição_: um desafio de sobrevivência inspirado em Fear & Hunger e Project Zomboid.\n\n"
				+ "- _Sede_: beba do odre. Ele começa com 10 goles e cresce com o uso. No desafio o odre só mata a sede, não cura.\n"
				+ "- _Sala da fonte_ em cada andar comum: pise na fonte para encher o odre (água turva: 1 em 10 de envenenar). Purifique perto de um caldeirão.\n"
				+ "- Os desafios agora ficam liberados sem precisar vencer o jogo."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_BANDAGE), "Ferimentos e cura",
				"Inimigos podem causar _sangramento_, _laceração grande_, _infecção_, _parasitas_, _machucado_, _enjoo_, _pavor_ e outros (1 em 4 golpes; os fortes 1 em 8).\n\n"
				+ "Itens novos: _bandagem_, _álcool_ (3 usos), _kit de costura_, _pano rasgado_ (rasgue armaduras leves) e _tala_. Aparecem no chão e na loja.\n\n"
				+ "Infecção vira parasitas em 300 turnos e nunca mata sozinha. Lavar a ferida com água (odre ou fonte) ganha tempo.\n\n"
				+ "Poção de cura e Poço de Saúde curam tudo isso."));
		changes.addButton(new ChangeButton(Icons.BUFFS.get(), "Cansado e Pânico",
				"_Cansado_: Com sono / Cansado / Exausto, menos dano e esquiva. Descansar recupera (até as camas existirem).\n\n"
				+ "_Pânico_: cercado por 2, 3 ou 4+ inimigos, menos precisão e dano. Só passa numa sala nova. Derrote 5 de um tipo e perca o medo dele."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.KEEPSAKE), "Perguntas e lembranças",
				"Antes de começar: _alinhamento_, _intenção_ e uma _lembrança antiga_ da sua classe (24 lembranças diferentes), com bônus que crescem a cada andar e chefe."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_CRATE_ICON), "Salas com história",
				"No esgoto e na prisão, 1 em cada 3 salas vira um cômodo: depósito, cozinha, latrina, toca de ratos, refeitório, "
				+ "arsenal, cela, sala dos guardas, sala de tortura e capela. Cada um tem sua frase ao entrar.\n\n"
				+ "Móveis feitos a partir da arte original: mesa comprida de mogno com bancos, estantes e camas altas (a parte de cima "
				+ "fica na frente do herói e fica transparente quando ele está atrás), prateleiras, rachaduras, olhos no escuro, "
				+ "ganchos, correntes, algemas, papéis com diários de sobreviventes, livros queimados...\n\n"
				+ "Tudo tem descrição própria ao examinar. O que pode ser vasculhado _brilha_ até você vasculhar. "
				+ "Raramente (1 em 100) você acha uma arma ou armadura de verdade.\n\n"
				+ "No esgoto tudo tem musgo e limo. Decoração só aparece enquanto está à vista; o que dá para vasculhar fica no mapa."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_WHETSTONE), "Equipamento danificado",
				"Armas e armaduras achadas no cenário vêm estragadas: _com arranhões_ (-20%), _com ferrugem_ (-40%) ou "
				+ "_com rachaduras_ (-60%). Armas perdem dano e precisão; armaduras perdem defesa. Sempre dá para usar e "
				+ "nada quebra de vez.\n\n"
				+ "Para deixar como era: a _pedra de amolar_ (armas), o _creme de polir_ (armaduras) ou o _ferreiro_, "
				+ "que limpa tudo por um punhado de ouro. Pedras e cremes aparecem em caixas, estantes e na loja."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARMOR_MAIL), "Cada armadura com seu atributo",
				"Couro: +20% de esquiva. Pele animal: frio pela metade (congelar, gelar e dano). "
				+ "Couro com malha: sangramento e laceração pela metade. Escamas de couro: aleijar e raízes/teias duram 75% menos. "
				+ "Malha: todo dano 33% menor. Peitoral: com metade da vida ou menos, -25% de dano físico e -10% mágico; "
				+ "com 1/3 da vida, -50% e -25% (armadilhas não contam como magia). "
				+ "Escamas de lagarto: veneno, gás, ácido e corrosão 75% menores; sangramento 25% menor. "
				+ "Placas de couro: abaixo de metade da vida, ataca 15% mais rápido; acima, fome e sede 33% menores. "
				+ "Brunea: o primeiro golpe num inimigo (ou um ataque surpresa) dá um golpe extra de metade do dano, sem gastar turno. "
				+ "Placas: imune a laceração, +10% de dano causado e -20% de dano recebido. "
				+ "Escamas de dragão: imune a medo (terror, pavor, pânico) e fogo 75% menor.\n\n"
				+ "O _pergaminho de transmutação_ agora transforma armaduras em outra da mesma força, mantendo nível, "
				+ "glifos e o selo. As iniciais e as heroicas não mudam."));
		changes.addButton(new ChangeButton(Icons.get(Icons.INVESTIGATE), "Inimigos desconfiados",
				"Com o Pavor, todo inimigo (chefes também, até o Tengu) primeiro desconfia: aparece um _?_ em cima dele. "
				+ "Ele vem olhar, mas ainda não sabe onde você está. Só no turno seguinte ele pode te achar de vez (_!_). "
				+ "Dá tempo de sair da vista ou se esconder.\n\n"
				+ "Itens também ficaram raros: menos itens soltos pelo andar e os inimigos deixam cair metade do que deixavam."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_CRATE_ICON), "Luz e escuridão",
				"Com o Pavor, longe da luz o mapa fica escuro e com névoa. O herói, as tochas da prisão, velas, fogo, "
				+ "brasas e a escada de entrada iluminam.\n\n"
				+ "Na prisão agora há _lampiões no chão_ e _postes de luz_. São só decoração: dá para examinar, e eles iluminam a sala.\n\n"
				+ "Os inimigos ficam com a mesma escuridão e névoa do chão onde estão. No escuro eles _piscam em vermelho_ de vez em quando, "
				+ "para você ainda conseguir achá-los.\n\n"
				+ "Na luz é mais fácil notar armadilhas e portas escondidas, e vasculhar rende mais. No escuro, menos."));
		changes.addButton(new ChangeButton(Icons.BUFFS.get(), "Mente (sanidade)",
				"Com o Pavor, sua _mente_ vai de 100% a 0% (aparece no painel de atributos).\n\n"
				+ "_Cai:_ no escuro com o lampião apagado, em pânico, com ferimentos feios e, principalmente, perto do que você tem medo.\n"
				+ "_Volta:_ devagar na luz quando está tudo calmo (bem mais rápido em andar seguro), com cookie e bolacha, erva amarela, "
				+ "a mistura completa, ou vencendo o que você teme.\n\n"
				+ "Abaixo de 70% você fica _inquieto_ e ouve coisas. Abaixo de 40%, _perturbado_: vê vultos de monstros que não estão lá "
				+ "e a precisão cai 10%. Abaixo de 15%, _enlouquecendo_: alucinações o tempo todo e -20% de precisão. "
				+ "Nada de drogas ou bebida aqui: beber não mexe na mente."));
		changes.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite(), "Medo",
				"A abertura do Pavor ganhou uma _4ª pergunta_: do que você tem medo? _Garras, dentes, ataques à distância, corpo a corpo_ "
				+ "ou _cortes_.\n\nVer um inimigo desse tipo pela primeira vez, levar golpe dele ou ficar do lado dele abala bem mais a sua mente. "
				+ "Vencer um deles acalma um pouco. Partidas antigas ficam sem medo."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_SPLINT), "Braço e perna machucados",
				"Golpes fortes (golens, brutos, estátuas, caranguejos, monges...) e cair num buraco podem machucar um membro.\n\n"
				+ "- _Braço:_ -20% de dano e de precisão, menos nos ataques surpresa.\n"
				+ "- _Perna:_ anda 25% mais devagar.\n\n"
				+ "A _tala_ resolve na hora; sozinho sara em 300 turnos. Tudo respeita o limite de 66%."));
		changes.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.seshpd.RareMobs.WhiteShamanSprite(), "Xamãs raros",
				"Dois xamãs gnolls raros, ao contrário do que a máscara sugere:\n\n"
				+ "- _Máscara branca:_ magia das _sombras_. Cega por um instante, _apaga o seu lampião_ e abala a mente.\n"
				+ "- _Máscara preta:_ magia da _luz_. Ofusca e te deixa _exposto_: sem se esconder e mais fácil de notar por 20 turnos.\n\n"
				+ "Os raros novos (morcego pálido, DM-100 sobrecarregado, carniçal pútrido, golem rúnico) agora têm _3 visuais_ cada."));
		changes.addButton(new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.seshpd.RareMobs.PaleBatSprite(), "Inimigos raros novos",
				"Com o Pavor, quatro inimigos ganharam uma versão rara (1 em 50, como o rato albino):\n\n"
				+ "- _Morcego pálido:_ bebe todo o sangue que tira e abre feridas. Sempre carrega uma poção de cura.\n"
				+ "- _DM-100 sobrecarregado:_ o raio pode paralisar por um instante e ele explode em faíscas ao ser destruído. Deixa um frasco de óleo.\n"
				+ "- _Carniçal pútrido:_ mordidas envenenam e podem infeccionar. Às vezes deixa uma erva azul.\n"
				+ "- _Golem rúnico:_ as runas absorvem 1/3 da magia e dos elementos, e os golpes aleijam. Sempre deixa um equipamento.\n\n"
				+ "Comida podre agora vira _1 de energia_ no pote de alquimia."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_ROT), "Comida que estraga",
				"Com o Pavor, a _carne_ (e o que se faz com ela) e as novas _frutas e legumes_ (maçã, cenoura, batata) estragam. "
				+ "Têm _3 cargas_: a cada _200 passos_ na mochila perde uma; sem cargas, passa de fase: _limpa, arriscada, podre_. "
				+ "Congelada dura 600 passos por carga, cozida/assada 400. Só começa a estragar depois que você pega.\n\n"
				+ "No chão: gás tóxico, corrosivo ou fedorento apodrece na hora; comida que você largou avança uma fase quando você troca de andar.\n\n"
				+ "Arriscada pode dar enjoo ou veneno, mas a carne dá para _salvar_ com água e uma erva (vira carne cozida). "
				+ "Podre faz mal e não tem salvação, mas jogada no chão o cheiro _atrai inimigos_.\n\n"
				+ "Rações e o pastel nunca estragam."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_HERB_RBY), "Ervas",
				"Três ervas novas: _vermelha_ cura 30% da vida, _azul_ cura veneno, infecção e enjoo, _amarela_ acalma a cabeça "
				+ "(tira pânico e pavor).\n\nMisture: vermelha+vermelha cura 70%; vermelha+azul cura 45% e desintoxica; "
				+ "com mais uma amarela vira a _mistura completa_ (tudo, mais forte). Aparece uma por andar, e na loja."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_BEER), "Bebidas e comida de conforto",
				"_Cerveja_ (na caneca) e _hidromel_ (na garrafa) deixam você _alegre_: +10% de dano, -15% de esquiva. "
				+ "A garrafa de hidromel vira um frasco vazio.\n\n"
				+ "_Cookie com gotas de chocolate_ e _bolacha_ quase não matam a fome, mas acalmam a cabeça.\n\n"
				+ "O _frasco vazio_ agora serve: encha com água do cantil (2 gotas) para ter um frasco de água, "
				+ "ou com álcool e um pano rasgado para fazer um _molotov_, que pega fogo onde cair."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_LAMP_LIT), "Lampião",
				"Com o Pavor você começa com um _lampião_ na barra rápida. Acender ou apagar gasta 1 turno.\n\n"
				+ "Aceso, gasta _1 gota de óleo a cada 150 passos_ (passos, não tempo). Começa com 3/3 e pode chegar a 10/10.\n"
				+ "- _Aceso:_ você enxerga no escuro, mas chama atenção e não consegue se esconder.\n"
				+ "- _Apagado:_ no escuro você só enxerga 2 passos à frente, mas pode ficar nas sombras.\n\n"
				+ "Óleo: _2 gotas_ em cada andar (com o lampião cheio, ele passa a guardar uma a mais), um _frasco de óleo_ "
				+ "na loja e um com o ferreiro. O frasco enche até 3 gotas e sobra um _frasco vazio_ para outras receitas."));
		changes.addButton(new ChangeButton(Icons.BUFFS.get(), "Castigos com limite",
				"Somando tudo (cansaço, pânico, ferimentos, arma danificada...), dano, precisão e esquiva _nunca caem abaixo de 66%_."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SESHPD_CRATE_ICON), "Ratos e gnolls diferentes",
				"Com o Pavor, ratos e gnolls batedores aparecem com visuais diferentes: rato cinza de esgoto, rato do campo "
				+ "de rabo listrado, gnoll ensanguentado de olhos brancos, gnoll sarnento. Mesmos status, só o visual."));
		changes.addButton(new ChangeButton(new BuffIcon(BuffIndicator.SHADOWS, true), "Visibilidade e sombras",
				"Novo atributo no painel: _Visibilidade_, o quanto é fácil te ver.\n\n"
				+ "Fique parado um turno num lugar onde nenhuma luz chega (a sua própria luz não conta) e você fica _nas sombras_: "
				+ "o herói fica mais escuro e os inimigos só te notam se estiverem colados em você. Mesmo assim eles primeiro desconfiam (_?_) "
				+ "e têm metade da chance de ter certeza. Quem já te caçava de longe volta a só desconfiar.\n\n"
				+ "Andar ou atacar te tira das sombras."));

		changes = new ChangeInfo("Ferramentas", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton(new ChangeButton(Icons.SEED.get(), "Seed Finder",
				"Na tela inicial: procure seeds com os itens que você quer e jogue com elas."));
		changes.addButton(new ChangeButton(Icons.TALENT.get(), "Editor DSPD",
				"No menu da partida (se as trapaças estiverem ligadas): _Status_ (vida, força, nível, ouro, efeitos constantes), "
				+ "_Itens_ (criar qualquer item, editar e excluir itens da mochila, níveis de -máx a +máx, artefatos +0 a +10) e "
				+ "_Teleporte de andar_.\n\nNa seleção de herói: _Trapaças_ e _Modo dev_."));
		changes.addButton(new ChangeButton(Icons.STATS.get(), "Atributos na tela",
				"Dano, precisão, esquiva, defesa, velocidade, fome e sede no canto da tela, atualizados na hora."));
		changes.addButton(new ChangeButton(Icons.KEYBOARD.get(), "Versão de PC",
				"Layout de celular por padrão, tela cheia sem bordas, Esc não fecha mais o jogo, Z interage, X explora, T descansa e botão _Comandos_ no menu."));

		changes = new ChangeInfo("Jogo", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DRAGON_SCALE), "Armaduras leves e pesadas",
				"18 armaduras, leves (mais esquiva) ou pesadas (mais defesa), com afinidade de classe. Cada classe começa com a sua, que dá um bônus de _lembrança de casa_. "
				+ "Cada armadura tem seu visual no Guerreiro."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.GOO_JELLY), "Prêmios dos chefes",
				"_Geleia de Goo_ (polimento permanente da armadura) e _Estilhaço grande dwarven_ do DM-300 (absorve dano mágico e vira carga)."));
		changes.addButton(new ChangeButton(Icons.SKULL.get(), "Animações de morte",
				"12 animações diferentes conforme o que te matou: inimigo, fogo, veneno, gás, corrosão, gosma, choque, raio da morte, bomba, queda, fome e frio."));
		changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD), "Ataques dos inimigos",
				"Cada inimigo tem até 3 ataques animados próprios (mordida, pulo, corte de vento, garras, cuspe...). 1 em 4 continua sendo o ataque padrão."));
	}
}
