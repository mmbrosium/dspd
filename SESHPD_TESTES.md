# seshpd — Lista de testes (versão 948)

Missões curtas para caçar bugs. Marque com [x] o que passou. Se algo der errado, anote **o andar**, **o que você
fez** e, se der, mande um print. Para ir rápido, ligue **Trapaças** e **Modo dev** na seleção de herói
(botão de engrenagem) e use o **Editor** (menu ☰ → Editor seshpd).

## A. Começo da partida (Pavor e Inanição ligado)
- [ ] A1. Escolher o desafio Pavor e começar: aparecem as 3 perguntas (alinhamento, intenção, lembrança).
- [ ] A2. "Ao acaso" e "Voltar" funcionam; o botão "Próximo" só acende depois de escolher.
- [ ] A3. Na janela do herói (toque no retrato) aparecem Alinhamento, Intenção, Bônus e Lembrança, sem texto cortado.
- [ ] A4. A lembrança escolhida faz efeito (ex.: espada de madeira = ataque mais rápido; chá = poções duram mais).

## B. Sede, fome e odre
- [ ] B1. A Sede sobe com o tempo; beber do odre baixa. O texto do odre NÃO fala em "abençoar" nem cura vida.
- [ ] B2. Achar a sala da fonte (botão "[teste] ir para a fonte"), pisar na fonte: o odre enche.
- [ ] B3. Purificar o odre perto de um caldeirão de alquimia.
- [ ] B4. O odre cresce: começa com 10 goles e ganha +1 a cada 5 goles bebidos.

## C. Ferimentos e cura
- [ ] C1. Botão "[teste] ferimentos": aparecem Laceração, Infecção, Machucado, Enjoo, Aleijado.
- [ ] C2. Kit de costura fecha a laceração; bandagem só segura.
- [ ] C3. Álcool limpa a infecção e mostra "x/3" usos; no 3º uso some.
- [ ] C4. Infecção NUNCA mata sozinha (para em 1 de vida) e vira parasitas só depois de 300 turnos.
- [ ] C5. Lavar ferida com o odre (LAVAR FERIDA): parasitas voltam a infecção; água suja às vezes envenena 2 turnos.
- [ ] C6. Poção de cura e Poço de Saúde tiram TODOS os ferimentos (e o poço mata a sede).
- [ ] C7. Rasgar uma armadura leve (RASGAR) dá panos rasgados.

## D. Cansaço e Pânico
- [ ] D1. Cansado aparece com o tempo (Com sono → Cansado → Exausto); descansar (T no PC) recupera.
- [ ] D2. Cercado por 2+ inimigos aparece Pânico; só passa ao entrar em OUTRA sala (porta não conta).
- [ ] D3. Matar 5 do mesmo inimigo: "Você não tem mais medo de X".

## E. Salas com história (novo)
- [ ] E1. Botão "[teste] ir para sala com tema": leva para uma sala montada; ao dar um passo aparece a frase da sala.
- [ ] E2. Ver vários tipos: depósito, cozinha, latrina, toca (esgoto); refeitório, arsenal, cela, guardas, tortura,
      capela (prisão). Anote se algum NUNCA aparece.
- [ ] E3. Tocar numa peça que brilha: o herói vai até ela e vasculha; o brilho some; tocar de novo diz "já vasculhou".
- [ ] E4. Examinar (lupa ou segurar o dedo) qualquer peça: imagem, nome e texto próprio. Papéis/livro aberto mostram
      um diário de sobrevivente.
- [ ] E5. Ficar ATRÁS de uma estante ou cama alta: a parte de cima fica meio transparente.
- [ ] E6. Sair da sala: a decoração (papéis, correntes, ganchos...) some; caixas, barris e o que dá para vasculhar ficam.
- [ ] E7. Andar em cima de bancos, papéis e correntes funciona; caixas/mesas bloqueiam.
- [ ] E8. **Nenhuma sala fica sem saída** e nenhum item/chave fica preso atrás de móveis. (Importante!)
- [ ] E9. No esgoto os móveis têm musgo/limo; na prisão não.
- [ ] E10. Examinar chão, parede, tapete, água e mato com o Pavor ligado: textos com clima (não "nada de interessante").
- [ ] E11. Salvar, sair e voltar: as salas continuam iguais e o que foi vasculhado continua vasculhado.

## K. Equipamento danificado (novo, 947)
- [ ] K1. Botão "[teste] equipamento danificado": ganha 3 armas (com arranhões, ferrugem, rachaduras), 1 armadura, pedras e creme.
- [ ] K2. O nome mostra o estado e o texto diz quanto perde (-20/-40/-60%). Equipar: dano/precisão ou defesa caem no painel.
- [ ] K3. Pedra de amolar só deixa escolher armas danificadas; o creme só armaduras. Depois o item volta ao normal.
- [ ] K4. Ferreiro (andares 11-14): oferece "Limpar" por ouro; sem ouro avisa; "Outro assunto" segue a conversa normal.
- [ ] K5. Vasculhar bastante: às vezes aparece pedra de amolar ou creme. Loja (com Pavor) vende os dois.

## L. Armaduras com atributo (refeito, 949)
- [ ] L0. Editor → Status → "[teste] inimigo ao lado" → "Autoteste": deve dizer "tudo certo" (63 checagens).
- [ ] L1. Examinar cada armadura (fora as iniciais e heroicas): aparece "Atributo único" com o efeito novo.
- [ ] L2. Pergaminho de transmutação numa armadura: vira outra da MESMA força, mantendo nível, glifo, desgaste e selo.
- [ ] L3. Transmutar armadura inicial: recusa com mensagem e o pergaminho volta. Heroica: "Você não pode fugir do destino de ser o/a <classe>!".
- [ ] L4. Couro: esquiva maior no painel. Malha: dano recebido cai 1/3. Placas: bate 10% mais forte e recebe 20% menos.
- [ ] L5. Brunea: no primeiro golpe num inimigo aparece um segundo número (metade do dano) com "!" branco, sem gastar turno.
- [ ] L6. Peitoral: com metade da vida o dano cai; com 1/3 cai mais. Armadilha NÃO conta como magia.
- [ ] L7. Placas de couro: com pouca vida ataca mais rápido; com muita, fome e sede sobem mais devagar.
- [ ] L8. Escamas de couro: aleijado/raízes curtos (até 2 turnos = nem pega). Placas: laceração "raspa nas placas".
- [ ] L9. Escamas de dragão: sem pânico/terror; fogo dura pouco e machuca menos.

## N. Inimigos desconfiados e loot raro (novo, 949, com Pavor)
- [ ] N1. Editor → Status → "[teste] inimigo ao lado" → "Rato vagando, longe": o rato mostra "?" quando te vê de longe.
- [ ] N2. Com "?", ele vem olhar mas só depois pode virar "!" (caçando). Dá pra fugir da vista e ele se perde.
- [ ] N3. Chefes também começam desconfiados (Goo, Tengu, DM-300, Rei Anão; o Yog não se mexe).
- [ ] N4. Andares com bem menos itens soltos; inimigos deixam cair menos coisa.
- [ ] N5. Sem o Pavor, inimigos se comportam como antes.

## M. Luz e escuridão (atualizado, 950, com Pavor)
- [ ] M1. Longe do herói o chão e as paredes escurecem, com névoa se mexendo devagar.
- [ ] M2. Inimigos ficam escuros como o chão onde estão; no escuro eles piscam em vermelho de vez em quando.
- [ ] M3. Prisão: tochas na parede, lampiões no chão e postes de luz iluminam em volta e tremulam. Examinar mostra a descrição.
- [ ] M4. Sem o Pavor, nada muda.
- [ ] M5. Celular: o jogo não fica lento (no PC a luz custa ~0,15 ms por recálculo).

## O. Visibilidade e sombras (novo, 950, com Pavor)
- [ ] O1. Painel mostra "Visibilidade NN%".
- [ ] O2. Parar 1 turno num canto escuro: "nas sombras", herói mais escuro, mensagem no registro.
- [ ] O3. Nas sombras: inimigo de longe não te acha; colado em você ele mostra "?" e demora para ter certeza.
- [ ] O4. Andar ou atacar: sai das sombras.
- [ ] O5. Perto de luz (poste, tocha, entrada) não dá para se esconder.

## N. Inimigos desconfiados e loot raro (novo, 949, com Pavor)
- [ ] N1. Editor → Status → "[teste] inimigo ao lado" → "Rato vagando, longe": o rato mostra "?" quando te vê de longe.
- [ ] N2. Com "?", ele vem olhar mas só depois pode virar "!" (caçando). Dá pra fugir da vista e ele se perde.
- [ ] N3. Chefes também começam desconfiados (Goo, Tengu, DM-300, Rei Anão; o Yog não se mexe).
- [ ] N4. Andares com bem menos itens soltos; inimigos deixam cair menos coisa.
- [ ] N5. Sem o Pavor, inimigos se comportam como antes.

## M. Luz e escuridão (novo, 948, com Pavor)
- [ ] M1. Longe do herói o chão e as paredes escurecem, com névoa se mexendo devagar.
- [ ] M2. Inimigos continuam bem visíveis no escuro.
- [ ] M3. Prisão: tochas na parede iluminam em volta e tremulam. Velas das salas com tema também.
- [ ] M4. Sem o Pavor, nada muda.
- [ ] M5. Celular: o jogo não fica lento.

## P. Lampião, óleo e piso (novo, 951, com Pavor)
- [ ] P1. Partida nova: lampião na barra rápida (3/3). Partida antiga: aparece no primeiro turno.
- [ ] P2. Tocar no lampião: apaga/acende, gasta 1 turno, o ícone muda.
- [ ] P3. Apagado no escuro: só enxerga 2 passos; inimigos mais longe somem. Dá para ficar "nas sombras".
- [ ] P4. Aceso no escuro: Visibilidade sobe (50% a 100%), não dá para se esconder.
- [ ] P5. Andar 150 passos aceso gasta 1 gota; sem óleo ele apaga sozinho.
- [ ] P6. 2 gotas de óleo por andar; pegar enche o lampião (cheio: vira 4/4, 5/5...). Loja vende frasco; o ferreiro dá um.
- [ ] P7. Frasco de óleo: enche até 3 gotas e vira frasco vazio.
- [ ] P8. Ratos e gnolls batedores com visuais diferentes.
- [ ] P9. Muitos castigos juntos: dano/precisão/esquiva não caem abaixo de 66% (painel de atributos).

## Q. Comida que estraga, ervas e bebidas (novo, 952, com Pavor)
- [ ] Q1. Carne/frutas na mochila: a cada 200 passos perde 1 carga (veja na descrição); com 0 vira arriscada, depois podre. O ícone muda.
- [ ] Q2. Carpaccio congelado dura 600 passos por carga; carne grelhada/cozida e torta de carne, 400.
- [ ] Q3. Comida no chão que você nunca pegou não estraga. Gás tóxico/corrosivo/fedorento em cima: apodrece na hora.
- [ ] Q4. Largar comida, trocar de andar e voltar: ela avançou uma fase.
- [ ] Q5. Carne arriscada: botão SALVAR (precisa de 1 erva e água: frasco de água ou 2 gotas no cantil) -> carne cozida limpa.
- [ ] Q6. Comer arriscada às vezes dá enjoo/veneno; podre sempre faz mal. Jogar comida podre atrai inimigos próximos.
- [ ] Q7. Ervas: vermelha cura, azul tira veneno/infecção/enjoo, amarela tira pânico/pavor. MISTURAR: V+V, V+A, (V+A)+Am.
- [ ] Q8. Cerveja/hidromel: ícone "Alegre", +dano e -esquiva no painel; hidromel deixa um frasco vazio.
- [ ] Q9. Frasco vazio: ÁGUA (2 gotas do cantil) e MOLOTOV (álcool + pano rasgado). Molotov arremessado pega fogo em volta.
- [ ] Q10. Cookie e bolacha: matam pouca fome e acalmam o pânico. Rações e pastel nunca estragam.
- [ ] Q11. 1 erva por andar, frutas/legumes às vezes; loja vende erva vermelha, uma bebida e um doce.
- [ ] Q12. Comida podre no pote de alquimia (botão de energia): dá 1 de energia cada.
- [ ] Q13. Raros novos (editor: "[teste] inimigo ao lado"): morcego pálido, DM-100 sobrecarregado, carniçal pútrido, golem rúnico.
      Visual certo, nome e descrição; DM explode em faíscas ao morrer; golem aleija; carniçal envenena/infecciona.

## R. 953 — Mente, Medo, braço/perna, xamãs raros (Pavor e Inanição)
- [ ] R1. Partida nova: aparece a 4ª pergunta (medo): garras, dentes, à distância, corpo a corpo, cortes.
- [ ] R2. Painel de atributos mostra "Mente NN%". No escuro com o lampião apagado a mente cai devagar; em andar seguro/claro ela volta.
- [ ] R3. Abaixo de 70%: sussurros/sons. Abaixo de 40%: vultos de inimigos que somem (alucinação) e −10% de precisão. Abaixo de 15%: −20%.
      Atalho: editor → "Mente -30" duas vezes.
- [ ] R4. Ver pela 1ª vez o inimigo do seu medo tira mente; ser acertado por ele tira mais; matá-lo devolve um pouco.
- [ ] R5. Comida de conforto (biscoito/bolacha) e erva amarela devolvem mente.
- [ ] R6. Caranguejos, esqueletos, guardas, brutos, golens etc. às vezes machucam o braço ("Braço!") ou a perna ("Perna!"). Cair num buraco pode machucar a perna.
- [ ] R7. Braço machucado: menos dano e precisão, MAS ataque surpresa não perde nada. Perna machucada: mais lento.
- [ ] R8. Tala cura braço e perna. Nada passa do piso de 66%.
- [ ] R9. Xamã de máscara branca: raio de sombra, cega e APAGA o lampião, tira mente.
- [ ] R10. Xamã de máscara preta: raio de luz dourada, cega rápido e deixa "Exposto" (não consegue se esconder, é notado mais fácil).
- [ ] R11. Raros (morcego, DM-100, carniçal, golem) aparecem em 3 visuais diferentes.

## S. 955 — Mina do ferreiro (elevador), afiar
- [ ] S1. (956) Falar com o ferreiro abre 4 menus: Conversar (dica aleatória) / Missões (1ª vez: explicação + ferramentas; depois Progresso e Entregar) / Manutenção (Limpar, Afiar) / Forja (serviços; sem favor ele recusa). "Voltar" volta ao menu principal.
- [ ] S1b. (956) Ícones novos de luva, bolsa, estilhaços e nó de fungo, sem contorno preto forte.
- [ ] S2. 1ª conversa: ele explica a mina de 3 andares e dá luva mágica, picareta e bolsa purificadora.
- [ ] S3. A escada da mina vira um elevador: 1º cristais, 2º gnolls, 3º fungos (✓ quando o chefe morreu). Dá para ir e voltar.
- [ ] S4. 1º andar: com a luva, os veios dão estilhaços de cristal. Sem a luva: "vira pó". A luva bate no cristal gigante.
- [ ] S5. 2º andar: picareta + ouro escuro, gnoll gigante (como antes).
- [ ] S6. 3º andar: a bolsa colhe nós de fungo dos veios. Cogumelo gigante solta gás (tóxico, tóxico, corrosivo); 2 máscaras no chão.
- [ ] S7. Entregar: cada andar paga 50 por peça até 40 (2000) + 1000 pelo chefe; estilhaço além de 40 vale +25. "Conversar" mostra o progresso.
- [ ] S8. Tudo custa favor: afiar 300, limpar 50 por nível de dano, serviços da forja (reforjar, endurecer, melhorar...). Sem favor, sem serviço.
- [ ] S9. Afiar: dura 100 golpes; depois só some o fio, a arma continua igual.
- [ ] S10. Seed Finder mostra as recompensas do ferreiro.

## F. Inimigos
- [ ] F1. Inimigos às vezes causam efeitos (1 em 4 golpes; os fortes 1 em 8) e mostram o nome do efeito.
- [ ] F2. Ataques animados diferentes (mordida, pulo, corte de vento...). 1 em 4 é o ataque normal.
- [ ] F3. Rei Anão alterna os ataques 1, 2, 3 e o normal.

## G. Editor e ferramentas (com Trapaças)
- [ ] G1. Criar item, editar nível (-máx a +máx), excluir item, identificar.
- [ ] G2. Artefato vai de +0 a +10.
- [ ] G3. Teleporte de andar (1 a 26) — andares novos e já visitados.
- [ ] G4. Efeitos constantes ligam e desligam.
- [ ] G5. Atributos na tela mudam na hora ao equipar anel/arma.
- [ ] G6. Seed Finder na tela inicial acha seeds e começa a partida.
- [ ] G7. Sem Trapaças: o editor NÃO aparece no menu, só o painel de atributos.

## H. Mortes e ranking
- [ ] H1. Botão "[teste] animações de morte": todas as 12 tocam e depois aparece a tela de fim.
- [ ] H2. Morrer de verdade: a animação toca uma vez só, sem travar.
- [ ] H3. Rankings → aba de desafios mostra os 10 desafios sem cortar.

## I. Versão de PC (Windows)
- [ ] I1. Abre pelo "Jogar seshpd.bat".
- [ ] I2. Esc não fecha o jogo; tela cheia sem bordas funciona.
- [ ] I3. Z interage, X examina, T descansa; menu → Comandos mostra as teclas.

## J. Atualização do app (celular)
- [ ] J1. O APK novo instala POR CIMA do antigo e as partidas continuam lá.

## K. Novidades da 958
- [ ] K1. Partida nova no Pavor começa no **andar 0**: janela com 3 opções (explorar / começar ao lado da escada / pular). Testar as três.
- [ ] K2. No andar 0: fome, sede e cansaço não sobem; nada te machuca. A barra de cima e a lista de partidas mostram andar 0.
- [ ] K3. Andar 0: jardim, portão, corredor com caldeirão, quarto da escada (esquerda) e quarto seguro (direita). A escada leva ao andar 1.
- [ ] K4. Quarto seguro (andares 4, 9, 14, 19, 24, ou "[teste] ir para o quarto seguro"): na 1ª visita aparece a dica; inimigos não entram nem atacam lá dentro.
- [ ] K5. Tocar na **cama**: dorme 30 turnos, tira Cansado e Machucado, recupera vida.
- [ ] K6. Tocar no **baú**: guardar e pegar itens. O que você guardou num quarto seguro aparece no quarto seguro de outro andar.
- [ ] K7. **Bolso** (aparece no chão ou pelo editor, Outros): COSTURAR dá +1 espaço na mochila, até +10.
- [ ] K8. **Tábuas com pregos** a partir do andar 2: aviso no log; pisar fere, faz sangrar, aleija e pode infeccionar.
- [ ] K9. Corredores costumam ter 3 de largura.
- [ ] K10. Inimigos **mofados** (esporos verdes, "(mofado)" no nome): golpes dão enjoo às vezes; ao morrer soltam esporos. **Podres** ("(podre)"): mais lentos, menos vida, mordida infecciona. Editor → inimigo ao lado → últimas duas opções.
- [ ] K11. **Capa de espinhos** (Editor → Itens → Outros, ou uma por partida a partir do andar 6): leve golpes até ela eriçar; quem bater corpo a corpo fica "preso!" e lento. Ela NÃO devolve dano.
- [ ] K12. Menu → **Seed da partida**: copiar código; "itens até o andar atual" mostra a lista e volta para a partida no mesmo lugar. Sem trapaças só aparecem essas duas opções.
- [ ] K13. PC: Ajustes → Tela → **Modo celular**: a janela fica em pé; desligar volta ao tamanho anterior.
- [ ] K14. Mago, Ladino, Caçadora, Duelista e Clériga: cada armadura muda o visual do herói (como o Guerreiro).

## L. Correções da 959
- [ ] L1. Tela de perguntas do Pavor: Voltar, Ao acaso e Próximo lado a lado, sem se sobrepor.
- [ ] L2. Andar 0: você começa no cascalho, sem escada para cima. Descer ao andar 1 e subir pela escada de lá volta ao andar 0.
- [ ] L3. Quarto seguro: tocar na parte de cima da cama mostra "Cama"; a cama não tem musgo.
- [ ] L4. Inimigo te caçando tem um "!" em cima o tempo todo. Lupa no inimigo: estado (dormindo/vagando/procurando/te caçando) e números (dano, precisão, esquiva, defesa, velocidade, vida).
- [ ] L5. Toque no retrato do herói → aba das setas: aparecem os atributos (dano... mente) e o lampião, depois os efeitos.
- [ ] L6. Costure um bolso: a mochila mostra os espaços extras (5 por linha). Bolsas de sementes/pergaminhos/poções/aljava com o dobro de espaço, cabendo na tela.
- [ ] L7. Fonte: pisar nela só dá uma dica. Tocar nela abre o menu Encher o odre / Lavar as feridas / Sair (opções indisponíveis ficam apagadas).
- [ ] L8. Visibilidade: lampião aceso no escuro = 75%; lugar iluminado sem lampião = até 75%; os dois = 100%.
- [ ] L9. A masmorra está mais clara? (dizer se ainda está escura demais no celular)
- [ ] L10. Mente: perto de luz ou com o lampião aceso ela volta a subir.

## M. Novidades da 960 (2º teste no celular)
- [ ] M1. Tela de perguntas: alinhamentos em colunas (esquerda bom, meio neutro, direita mau). Ao passar para a próxima pergunta a descrição some. O (i) mostra "Como funciona" com números. Botões mais altos (longe dos botões do Android).
- [ ] M2. Corredores largos: as linhas das paredes ficam contínuas, sem pedacinhos soltos no topo.
- [ ] M3. Lampião: o painel mostra "Lampião aceso N passos"; com 20 passos sobrando aparece "Cuidado: o lampião vai se apagar em 20 passos!".
- [ ] M4. Tábua com pregos: aparece como uma tábua solta no chão, bem apagada (5 jeitos, menor que a casa). Depois de achada fica nítida. Continua ferindo.
- [ ] M5. Mente: na luz e/ou com o lampião aceso, sobe rápido (dá para ver subir em poucos turnos).
- [ ] M6. Bolsas: ervas e materiais vão para a bolsa de sementes; óleo, frascos, poções novas e creme de polir vão para a bolsa de poções. Loja vende a sacola de comida (se você não tiver).
- [ ] M7. Escada do andar 1 para cima: "Você não pode sair ainda...". Não volta para o andar 0.
- [ ] M8. Painel: nova linha "Vel. de ataque". Retrato → aba das setas → tocar numa linha abre a explicação. O painel não fica mais por baixo do ícone de ação (círculo cinza).
- [ ] M9. Odre com água contaminada: a descrição explica como purificar (ao lado do caldeirão, PURIFICAR).
- [ ] M10. Luz: tochas na parede, barris de fogo, velas, fogueiras (cavernas), lampiões e postes. Lampião apagado no escuro: só as casas ao seu lado. Aceso: visão normal. Inimigos vagando preferem o escuro.
- [ ] M11. Mato alto brilhando verde: tocar → acha graveto/lascas/cascalho/pederneira/palha/argila/barro/lama/terra seca (1 turno).
- [ ] M12. Caldeirão: argila (ou barro/lama) + odre com 3 goles = frasco vazio; terra seca + odre = barro. Erva(s) + frasco = poções (vermelha 45%, 2 vermelhas 75%, vermelha+azul limpa e dá imunidade 50 turnos, amarela = tônico). Poção de Cura + 2 de energia = 2 menores. Materiais viram energia.
- [ ] M13. Toda cura é aos poucos (os números verdes vão subindo). Depois de beber, o frasco vazio volta.
- [ ] M14. Comida que estraga + 1 erva no caldeirão = "com erva vermelha/azul/amarela", +150 passos. O ícone da comida mostra os passos que faltam (verde limpa, laranja arriscada). Guia de alquimia → página da comida tem as receitas novas.
- [ ] M15. Efeitos ao contato (sangrando, infecção...) acontecem bem menos.

## N. Novidades da 961 (peso e mochila)
- [ ] N1. Menu (três pontinhos) → Histórico: lista as mensagens antigas do registro, com as cores, rolando até a última.
- [ ] N2. Atributos: nova linha "Carga X / Y kg" (ícone verde = leve, laranja = pesado, vermelho = sobrecarregado). Tocar nela explica as faixas.
- [ ] N3. Descrição de qualquer item: "Peso: N kg" (pilhas mostram o total). Ouro não mostra peso.
- [ ] N4. Configurações → Tela: "Peso em libras (lb)" troca kg por lb em todo lugar.
- [ ] N5. Carregar muita coisa: acima de 100% fica lento; acima de 150% o herói não anda ("Você está carregando peso demais...").
- [ ] N6. 1ª loja (andar 6): vende "mochila nível 2" por 400. Comprar troca o ícone da mochila (ocre), dá +4 espaços e a bainha de armas (armas corpo a corpo vão para ela).
- [ ] N7. Lojas seguintes: nível 3 (800, cinza, amarras de armadura), nível 4 (1200, deserto, bolsinha de relíquias), nível 5 (1600, vermelha com objeto da subclasse; cores do herói com a armadura da coroa).
- [ ] N8. Bolsos costurados não aparecem mais nos andares (saves antigos mantêm os espaços já costurados).
- [ ] N9. Tralha pelo chão e nos cenários (pano gasto, lâmina quebrada, prego torto...). Caldeirão: 1 de energia cada.
- [ ] N10. Ferreiro → Tralha: "Entregar toda a tralha (+N)" dá o favor de uma vez; "Escolher" abre a mochila só com a tralha e reabre depois de cada peça até acabar ou você fechar.

## O. Novidades da 962 (cura, bebidas e sono)
- [ ] O1. Erva vermelha crua cura 15%. Caldeirão: erva + frasco = 25%; 2 ervas + frasco = 40%.
- [ ] O2. Erva sozinha no caldeirão = pó (gasta 1 de energia). Pó + frasco = 55%; 2 pós (ou pó duplo) + frasco = 70%.
- [ ] O3. Misturas de pó: vermelho+azul = roxo, azul+amarelo = verde, vermelho+amarelo = laranja, dois iguais = duplo. Cada um + frasco vira a poção do nome.
- [ ] O4. Guia de alquimia, página da comida: aparecem as receitas de pó, poções de pó, tônico forte e as 3 refeições.
- [ ] O5. Erva amarela +20 de mente; tônico amarelo +30; tônico amarelo forte (2 ervas + frasco) +55.
- [ ] O6. Hortelã (+15 na hora), menta (+15 aos poucos, ícone "Menta" contando turnos, cura enjoo), erva-doce (+10 e menos fome).
- [ ] O7. Cerveja não deixa mais "Alegre"; cura 5% e +5 de mente. Caneco grande, garrafinha e garrafa de vinho curam vida e mente. Frasco de água cura 20%.
- [ ] O8. Leite, água com mel, chá de ervas, mosto e caldo aparecem em despensas/prateleiras e na loja; vão para a bolsa de poções.
- [ ] O9. Comer cura um pouquinho aos poucos (números verdes): fresca mais, arriscada menos, podre nada.
- [ ] O10. Alecrim + carne + cenoura/batata/maçã no caldeirão = refeição completa; comer dá "Bem alimentado".
- [ ] O11. Segurar o botão de esperar sem inimigos: "Você fecha os olhos e dorme ali mesmo", a tela escurece, ícone "Dormindo". Acorda descansado sozinho.
- [ ] O12. Na grama a vida volta mais rápido que no chão; na água bem devagar. Fome e sede sobem bem devagar dormindo.
- [ ] O13. Inimigo aparecendo: acorda assustado, efeito "Ainda acordando" 3 turnos; tentar usar varinha ou arremessar mostra "Você ainda está acordando".
- [ ] O14. Mais ervas pelo chão (2 por andar), às vezes hortelã/menta/erva-doce e alecrim.

## P. Novidades da 963 (comidas e receitas)
- [ ] P1. Caixas de comida e o chão trazem vegetais, frutas, legumes e fungos novos (30 tipos), com ícone e nome certos.
- [ ] P2. Alface/rúcula estragam rápido; abóbora e batatas duram bastante (ver "Faltam X passos" na descrição).
- [ ] P3. Barris às vezes dão temperos (sal, açúcar, alho...). Temperos nunca estragam e vão para a bolsa de veludo.
- [ ] P4. Caldeirão: abóbora sozinha = "abóbora assada"; manga sozinha = "manga seca" (nunca estraga).
- [ ] P5. 2 tomates + odre com água = "sopa de tomate"; tomate + abóbora + água = "sopa de legumes"; comida arriscada + água = "sopa de restos".
- [ ] P6. Sal + pepino = "picles de pepino"; açúcar + morango = "geleia de morango" (acalma a cabeça).
- [ ] P7. Qualquer tempero + carne + qualquer planta = refeição com nome ("ensopado de abóbora", "lombo com manga", "refogado de shimeji").
- [ ] P8. Matar ratos às vezes deixa "naco de rato"; gnolls brutos, "naco de bruto".
- [ ] P9. Editor > Itens > Comidas: cada comida nova aparece separada na lista.
- [ ] P10. Guia de alquimia (página da comida) mostra os pratos novos.
