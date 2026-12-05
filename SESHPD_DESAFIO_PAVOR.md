# Desafio "Pavor e Inanição" (Dread and Starvation) — especificação

Pedido do jogador (dez/2026). Inspiração: Fear and Hunger, Project Zomboid, Funger.
Tudo isso só vale quando o desafio estiver ativado (como os desafios do jogo, ex.: "Chefes mais fortes").

Status: **definido, aguardando implementação** (respostas do jogador no fim). Tabela de inimigos: `SESHPD_INIMIGOS.xlsx` (planilha enviada ao jogador para preencher; `.tsv` é a mesma coisa em texto).

## 1. Um desafio só
Tudo fica num único desafio novo: **Pavor e Inanição**.

## 2. Efeitos ao contato dos inimigos
Inimigos podem aplicar efeitos ao acertar. Ex.: Gnoll Scout/Brute → Sangramento e/ou Aleijado (o jogo tem "Aleijado" = Cripple;
não existe "osso quebrado"). Cada inimigo precisa de um comportamento coerente — tabela a montar por região da masmorra.

## 3. Moodles (estados de humor/condição, estilo Project Zomboid)
- **Pânico**: ao enfrentar 2+ inimigos, a precisão cai (anulado por outros efeitos).
- **Entediado**: 600 turnos sem combate nem conversa com NPC (contados por turno, não afetados por velocidade).
- **Machucado**: ao sofrer um ataque forte.
- (mais moodles negativos a definir)

## 4. Sede
O odre precisa de água para beber. O jogo avisa "com sede" e depois "sedento"; sedento perde vida como na fome.

## 5. Armadilhas escondidas
Mais armadilhas pouco visíveis (o jogo avisa ao entrar no andar que há). Ex.: **tábuas com pregos** — causam sangramento
e podem continuar afetando o jogador se não tratado.

## 6. Itens novos
- **Bandagem**: para sangramento.
- **Kit de costura**: para laceração grande.
- **Pano rasgado**: alternativa pior à bandagem.
- **Álcool**: só para higienizar (ex.: evitar infecção de ferida).

## 7. Quarto seguro (antes dos chefes)
Nos andares 0, 5, 10, 15, 20 e 25: antes da sala do chefe, ao descer a escada, o jogador chega a um corredor com uma
porta para um quarto pequeno. **Não muda o salvamento**: a morte continua permanente. A cama serve para **dormir e tirar o
moodle "Cansado"** (como no Project Zomboid). O quarto é zona segura (nada ataca lá).

**Baú compartilhado (stash):** uma caixa sempre encostada na parede perto da cama. Os itens guardados nela aparecem em
todos os quartos seguros (guardou no 0, aparece no 5, 10...).

Corredor (R = porta, X = área do quarto, P = parede, L = livre):
```
PRPPPPPP
PLPXXXXXP
PLPXXXXXP
PLRXXXXXP
PLPXXXXXP
PLPXXXXXP
PRPPPPPPP
```

Quarto: interior de 5x5 a 7x7, não precisa ser quadrado (6x5, 7x5, 5x6, 5x7...).
- **Estante de livros** (já existe no jogo): encostada na parede/canto, 1xY, até um espaço vazio.
- **Escrivaninha** 2x1 (horizontal), num canto, com **lamparina** em cima. Sempre deixa um bloco vazio até a estante.
- **Cadeira** junto da escrivaninha, com um bloco de separação da parede.
- **Tapete verde** no meio (o mesmo tapete vermelho dos andares dos anões, recolorido de verde).
- **Cama** 1x2 (vertical) num canto.

Exemplos do jogador (E escrivaninha, T estante, C cadeira, V tapete verde, M cama):
```
PPPPPP
PEELTTP
PLCLLLP
PLVVLLP
PLVVMP
PLVVMP
PPPPPP

PPPPPPPP
PTTTTLEEP
PLLLLLCLP
PLLVVVVLP
PLLVVVVLP
PLLVVVVLP
PMLVVVVLP
PMLVVVVLP
PPPPPPPP
```

## Respostas do jogador
1. Os dois desafios viram um só: Pavor e Inanição.
2. Morte é permanente. Camas tiram "Cansado". Quarto seguro = nada acontece lá. Adicionar baú compartilhado entre quartos.
3. **Sede:** o odre vem com o herói como no jogo base. A sede demora um pouco mais que a fome para aparecer, mas no mesmo
   ritmo (seguir a fórmula da fome no código). Enche-se o odre nas **poças** (as que o jogo tem para apagar fogo).
   Água de poça é **contaminada**: ao beber, 1 em 10 de ficar envenenado (veneno curto). Para **purificar**, usar um
   **caldeirão** (alquimia). O jogo mostra se a água do odre é contaminada ou pura.
4. Tábuas com pregos sem tratamento viram o moodle **"Corroendo por parasitas"** (parecido com "Corroendo por gosma").
   Tratamento: álcool para limpar e depois bandagem. Cada ação gasta 1 turno.
5. Itens novos aparecem **no chão e na loja**. **Pano rasgado** sai de rasgar **armaduras leves** (nunca pesadas) — detalhes depois.
6. Efeitos por inimigo: o jogador preenche `SESHPD_INIMIGOS.xlsx` (63 criaturas, sem chefes, andares conferidos no
   `MobSpawner`; sugestões já preenchidas). Quando voltar preenchida, substituir o arquivo.

## 8. Moodle "Cansado" (detalhes do jogador)
- Um contador de cansaço sobe com as ações. A cada **1000** pontos o estado piora:
  **Com sono** → **Cansado** → **Exausto**. Dormir na cama do quarto seguro zera.
- Efeito por nível: dano causado reduzido em **40% / 60% / 80%** e esquiva reduzida em **15% / 30% / 60%**.
- Quanto soma cada ação:
  - 1 por turno de ação (base).
  - +0,5 se **com fome**; +0,5 se **com sede**. Se **faminto** / **sedento**: +1 cada.
    Ex.: faminto e sedento → cada ação soma 3 (faltavam 500 → passa a 497).
  - **Cada ataque**: +0,2.
  - Velocidade de movimento reduz o custo do passo (ex. do jogador: velocidade 150% → 0,5 por passo).
    Fórmula proposta: custo do passo = max(0, 2 − multiplicador de velocidade).

## 9. Moodle "Pânico" (detalhes do jogador)
- Surge quando há **2 ou mais inimigos adjacentes** ao herói (confirmado: basta estarem colados, mesmo sem ter atacado;
  não basta estar no campo de visão).
- Níveis: **Pânico** (2 inimigos) → **Estressado** (3) → **Surtado** (4+).
  Efeito: precisão e dano reduzidos em **20% / 40% / 60%**.
- Só some ao **entrar numa sala nova**. Nenhuma poção remove.
- Ataque surpresa ao passar por uma porta não conta como "lutar com vários".
- **Perder o medo:** depois de derrotar **5** do mesmo tipo de inimigo, esse tipo não causa mais pânico.
  Mensagem: "Você não tem mais medo de X".

## 10. Andar 0 (introdução)
- Só existe com o desafio **Pavor e Inanição** ativo. Funciona como **tutorial** do modo difícil.
- Área curta ao ar livre (~20x10), em degradê: **cascalho → grama (jardim) → muralha da fortaleza** com o **portão grande**.
- Passando o portão: um **corredor 3x3**; à **esquerda** uma sala 3x3 (com a escada para descer) e à **direita** o
  **quarto seguro** (safe room).
- Cada quarto seguro tem um **tutorial** do que ele ensina:
  - Andar 0: **água e fome** (odre, poças, caldeirão).
  - Andar 5: **preciso dormir** (cama e Cansado).
  - Andar 10: **armazém!** (baú compartilhado).
  - Andar 15 em diante: dicas curtas/curiosidades.
- No andar 0 nada acontece: sem fome, sem moodles, sem morte.
- Antes de começar, opções: **Pular introdução** (itens iniciais aleatórios entre as escolhas) e
  **Começar ao lado da escada** (desce direto).

## 11. História e escolha de itens (estilo Fear and Hunger) — VERSÃO ANTIGA (substituída pela seção 12, a confirmar)
Cada herói tem sua história e **3 perguntas** direcionadas; cada resposta dá um bônus ou item. Histórias diferentes por classe.

### Guerreiro
1. **Como é sua personalidade?**
   - Resposta 1: + esquiva base
   - Resposta 2: + defesa base
2. **Suas motivações**
   - 1: o selo quebrado vem com um aprimoramento extra
   - 2: pergaminho do terror
   - 3: poção de pureza
   - 4: +1 de força base
   - 5: +5 de vida extra (começa com 30 em vez de 25 — conferir o valor base no código)
3. **Item familiar**
   - 1: **Dardos longos** (item novo, 10 de força, parecido com a lança de pesca, dano menor, vem 2)
   - 2: **Capa rasgada** (consumível, 1 uso, cura 5, escala com o nível do herói)
   - 3: **Broquel** (consumível, reduz em 50% os golpes físicos, até 5 golpes; o jogo avisa quantos faltam)

### Mago, Ladino, Caçadora, Duelista, Clérigo
O jogador vai mandar as perguntas e respostas de cada um.

## 12. Perguntas iniciais (versão de 02/12)

Três perguntas antes de começar. Cada pergunta é sorteada de um banco de **5 variações** de texto (para não ficar
repetitivo), com perguntas "retóricas" sobre a vida/intenções do herói. A tela de escolha lembra a seleção de herói;
cada opção tem ícone e um botão de **informação** com a descrição e o efeito.

### 12.1 Alinhamento
| Opção | Bônus (escala com o nível do herói) | Mundo |
|---|---|---|
| Bom | esquiva **ou** regeneração de vida | inimigos mais agressivos; lojista dá desconto 5% → 10% → 15% → 20% → 25% (não acumula, máx. 25%) |
| Neutro | defesa **ou** vida bruta | padrão do jogo |
| Mau | dano base **ou** efeitos de dano (ex.: ataque surpresa) | inimigos com receio de atacar; lojista cobra +2% → 4% → 6% → 8% → 10% |

### 12.2 Intenção
| Opção | Efeito |
|---|---|
| Grana | chance de achar itens/ouro em estantes, barris, estátuas e objetos do cenário ("0,25 de tempo" — a confirmar) |
| Glória | +dano e +defesa/esquiva (depende da classe) |
| Conhecimento | identifica todos os tipos de item mais rápido |

Escala (vale para a Intenção): cada chefe derrotado soma **1% / 2% / 4% / 8%** (soma simples: 15% nos 4 chefes) e
cada andar soma **0,6%** (andares 1 a 25 = 15%; não contam o 0 e o 26). Total máximo **30%**.

### 12.3 Lembrança antiga (4 opções; o item depende da classe)
Itens **permanentes**, desgastados (nada "novo em folha"), ficam visíveis no status do herói.
Ordem das classes: Guerreiro, Mago, Ladino, Caçadora, Duelista, Clérigo.

**Família**
- Guerreiro — Braçadeiras reforçadas: +defesa (~5%). Ícone: braçadeira de couro com espinhos de ferro.
- Mago — Cristal de safira: recarga de varinhas = anel de energia +0. Ícone: cristal azul facetado.
- Ladino — Botas reforçadas: +esquiva (~5%). Ícone: inspirado nas grevas, com nuvenzinhas (botas de Hermes), sem reaproveitar.
- Caçadora — Aljava de couro: +precisão com arco (~5%). Ícone: aljava de couro simples.
- Duelista — Luvas finas de couro: +precisão dos golpes (~5%). Ícone: faixas brancas de mão (Muay Thai).
- Clérigo — Vela abençoada: recarga do tomo (= anel de energia +0 para o tomo). Ícone: vela baixa com alça de dedo e chama.

**Amigos**
- Guerreiro — Carne seca: fome dura o dobro. Ícone: fatias de bacon.
- Mago — Punhado de runas: recarga de artefatos = anel de energia +0. Ícone: 3 pedrinhas de runa roxas.
- Caçadora (?) — Flechas de aço: arremessáveis duram mais (= anel de pontaria +0). Ícone: flecha prateada.
- Duelista — Pano reforçado: efeitos negativos duram 2 turnos a menos (mínimo meio turno, para o moodle aparecer).
  Ícone: bandagem/pano de treinador reforçado.
- Clérigo — Folhas de chá: poções mais fortes (ex.: força dá +5 de vida permanente; pureza e limpeza duram mais).
  Ícone: folhas de chá (estilo Stardew).
- **Falta 1 item** (provavelmente do Ladino).

**Tesouro**
- Bainha sem alça — armas podem ter um 2º encantamento (ou maldição). Ícone: bainha estilo Master Sword, roxo escuro com ponta roxo claro.
- Página arrancada — armaduras podem ter um 2º glifo (ou maldição). Ícone: página com runas azuis.
- Rubi rachado — armas e arremessáveis envenenam (se o alvo for imune, corrosão laranja). Ícone: gema vermelha com rachadura preta.
- Linha de costura — toda água do odre fica limpa (útil se o desafio "sem orvalho" estiver ativo). Ícone: carretel de linha.
- Terço partido — efeitos de magia duram +5 turnos (acumula com a subclasse do Clérigo). Ícone: terço/crucifixo quebrado.
- **Falta 1 item** e a classe de cada um.

**Infância**
- Guerreiro — Espada de madeira: imune a Pânico; no lugar dá Agitação / Anseio / Frenesi (+5% / 10% / 15% velocidade de
  ataque). Ícone: espada de 14 de força em madeira, com faixas cruzadas ligando lâmina, guarda e cabo.
- Mago — Folha rabiscada: 5% de chance de não gastar pergaminho (2% em aprimoramento/transmutação). Ícone: folha com runas vermelhas.
- Ladino — Arame torto: armadilhas têm leve chance de não disparar. Ícone: carretel de arame.
- Caçadora — Pena de rapina desgastada: arcos (e besta) atacam mais rápido (0,5 turno). Ícone: pena grande de asa, preta (estilo harpia do Terraria).
- Duelista — Moeda antiga: +5% de chance de ouro ou +5% de energia (um ou outro). Ícone: moeda de latão ocre.
- Clérigo — Flor seca: no caldeirão, cada semente tem 15% de não ser gasta (depois 7%, depois 3%). Ícone: trevo de 5 folhas laranja, mordido.

## 13. Cenário pesquisável
Com o desafio ativo, objetos do cenário podem ser vasculhados (tocar no quadrado). Sem nada: "Não encontrou nada"
(texto branco). Com item: avisa. Objetos ocupam 1 quadrado, bloqueiam tiro mas não visão (como estátuas).
- Esgoto, prisão, cavernas: barris (1, 2, conjunto) e caixas (única, dupla, com comida, armas, espadas, varinhas).
- Cidade dos anões: estantes (vazia, poucos livros, muitos livros), mesas, cadeiras quebradas, prateleiras.
- Salões (21–24): pilhas de pedra, escombros, ruínas.

## 14. Bolsos extras
Item novo **Bolso**: até 2 por andar, uso permanente, +1 espaço na mochila cada (máximo +10).

## 15. Pesca (ideia, baixa prioridade)
Vara de pesca com durabilidade; pode pescar peixe que mata um pouco a fome e a sede (como uma ração pequena).

## 16. Efeitos e ataques dos inimigos (planilhas revisadas)
- `SESHPD_INIMIGOS.xlsx`: efeitos aprovados. Nova cura: item **Tala** (3 turnos) para Aleijado (caranguejos, estátua
  encouraçada). Os efeitos **não podem acontecer em todo golpe** — chance moderada.
- `SESHPD_ATAQUES.xlsx`: até 3 animações por inimigo; 1/4 dos ataques continua sendo o ataque padrão do jogo. "-" = ataque
  padrão. Rei dos Anões segue sempre 1 → 2 → 3 e depois um ataque padrão de recarga. Tipos ganharam "Raro" e "Semi-Chefe".

## 17. Ideias para depois
- Rei de Amarelo (Fear & Hunger 2) como chefe bônus.

## 18. Respostas de 02/12 (fecham as seções 12–16)
- **Lembranças:** a pessoa escolhe 1 entre 4 (Família, Amigos, Tesouro, Infância); cada uma dá o item da sua classe.
  Ordem sempre: Guerreiro, Mago, Ladino, Caçadora, Duelista, Clérigo.
  - Amigos do **Ladino**: *Polimento de lâmina* — dano bônus em inimigos dormindo/desavisados (diferente da runa de surpresa).
    Ícone a definir (frasco de óleo + pano).
  - Tesouro: Guerreiro bainha, Mago página, Ladino rubi, **Caçadora linha de costura**, **Duelista óleo de manutenção**
    (armaduras sem penalidades para ela), Clérigo terço.
- O questionário antigo do Guerreiro (seção 11) foi **substituído** pela seção 12.
- **Alinhamento:** usa a mesma escala da Intenção (até 30%, chefes + andares). Bom = inimigos notam mais rápido;
  Mau = inimigos com **acerto reduzido** contra o herói (não perdem turno). Desconto/aumento muda **a cada loja nova**
  (4 lojas: andares 6, 11, 16, 21): bom 5→25%, mau 2→10%.
- **Grana:** o "0,25" é o **tempo para vasculhar** um objeto (¼ de turno).
- **Glória:** livre para qualquer classe (sem divisão fixa). O bônus é "puro": não é afetado por pedras de aumento
  (ex.: pedra de defesa que tira esquiva não reduz o bônus de esquiva da Glória).
- **Sede / odre:**
  - Sem "Terra estéril": gotas de orvalho entram no odre e são **puras**.
  - Com "Terra estéril": a única água vem das **fontes** (impura, 1 em 10 envenena).
  - O odre começa com **10** goles e cresce com o uso até 20 (estilo chifre da fartura, sem gerar água sozinho).
  - Encher na fonte **não gasta turno**; beber gasta 1 turno. Purificar perto de um caldeirão.
  - **Sala da fonte:** 7x7 redonda (layout do jogador: tapete em losango, fonte no meio, pontos para objetos), uma por
    andar comum (não no 0 nem em andar de chefe), **somada** às salas normais.

### Implementado (versão 938)
- Desafio na lista; sede (Com sede 360 / Sedento 510, mesmo ritmo da fome); odre 10→20, impuro/puro, beber tira sede e
  cura como orvalho, purificar perto do caldeirão; sala da fonte (por enquanto usa o desenho do poço).

### Implementado (versão 939) — fase 2
- Ferimentos/moodles: Laceração grande, Infecção (vira Parasitas em 150 turnos), Corroendo por parasitas (álcool → bandagem),
  Machucado (−15% dano, 300 turnos até existirem camas), Enjoo (−20% precisão, 15 t), Pavor (−15% precisão e dano, 10 t).
  Usa também os do jogo: Sangramento, Aleijado, Veneno, Cegueira, Raízes, Paralisia (choque), Corrosão.
- Itens: bandagem, álcool, kit de costura (3 t), pano rasgado (50% para o sangramento), tala (3 t, cura Aleijado).
  1–2 por andar; loja vende 2 bandagens, álcool, kit e tala. Armadura leve (não vestida) tem RASGAR → 1+tier panos.
- Efeitos dos inimigos (`seshpd/PavorEffects.java`, da planilha): 1 em 4 por golpe que acerta; fortes (laceração,
  pavor, infecção grave) 1 em 8; um efeito por golpe. Inimigos à distância (necromante, olho) ainda não aplicam.

### Implementado (versão 941) — perguntas iniciais e lembranças
- Tela de 3 perguntas (5 textos sorteados cada) ao começar com o Pavor: alinhamento (6 opções: Bom esquiva/regeneração,
  Neutro defesa/vida, Mau dano/surpresa), intenção (Grana/Glória/Conhecimento) e lembrança (4 categorias → item da classe).
  "Ao acaso" sorteia a resposta. Escolhas aparecem na janela do herói (com o bônus atual).
- Escala: chefes 1/2/4/8% + 0,6% por andar (até 15%) = até 30% (`SeshpdStory.progress`).
- Efeitos: ver `seshpd/SeshpdStory.java` e `seshpd/Keepsakes.java` (valores ajustáveis ali).
- Pendente: Grana nos objetos do cenário (quando existir), imunidade a Pânico da espada de madeira (quando existir o Pânico),
  texto do 2º encantamento/glifo na descrição do item.

### Implementado (versão 943)
- **Cansado** (`seshpd/Moodles.java`): +1 por turno (+0,5 com fome/sede, +1 faminto/sedento), +0,2 por ataque;
  Com sono / Cansado / Exausto a cada 1000: dano −40/60/80%, esquiva −15/30/60%. Provisório até as camas existirem:
  _descansar_ recupera 4 por turno.
- **Pânico**: 2/3/4+ inimigos colados → −20/40/60% precisão e dano; só passa ao entrar numa sala nova; parado numa porta
  não conta; 5 mortes do mesmo tipo = perde o medo dele; espada de madeira = imune. Nenhuma poção remove.
- **Animações de ataque** dos inimigos (`seshpd/SeshpdAttackFx.java`, da planilha SESHPD_ATAQUES.xlsx): 1 em 4 é o
  ataque padrão; Rei dos Anões sempre 1→2→3→padrão (só o visual; empurrão/atordoar/área ainda não).
- Efeito visual ao pegar um efeito de inimigo (texto + partículas).
- Ícones novos: 5 versões de cada (planilha `icones-seshpd.xlsx` enviada); no jogo está a versão 1 até a escolha.

### Implementado (versão 944)
- Infecção vira parasitas em **300** turnos; dano bem baixo (infecção 1 a cada 30 turnos, grave 18; parasitas 1 a cada 12,
  limpos 30) e **nunca matam sozinhos** (param em 1 de vida).
- **Álcool com 3 usos** por frasco.
- **Lavar a ferida**: odre (LAVAR FERIDA, 2 goles) ou pisar na fonte. Parasitas → infecção comum; infecção → recomeça a
  contagem. Água impura: 50% de veneno curto (2 turnos).
- **Cenário vasculhável** (`seshpd/Scenery.java`): 1–3 objetos por sala comum (não na entrada, saída, fonte, loja e salas
  especiais), encostados na parede, sem bloquear caminho. Esgoto→cavernas: barril e caixas (comum, comida, armas,
  varinhas); cidade: estante, mesa, cadeira quebrada; salões: escombros e ossos. Toque estando ao lado: 1 turno
  (¼ com Grana, que também aumenta a sorte). Prêmio: item conforme o objeto, ouro, às vezes item de cura.
- **Registro de mudanças**: seção "seshpd" no topo da aba v4.X da tela Mudanças, antes do registro original.
- Ideia anotada: corredores com 2 de largura (para caber objetos) — ainda não feito.

### Implementado (versão 958)
- Andar 0 (jardim, portão, corredor com caldeirão, quarto da escada, quarto seguro). Sem fome, sede, cansaço ou morte. Explorar / começar na escada / pular.
- Quartos seguros nos andares 4, 9, 14, 19 e 24 (os andares de chefe têm mapa fixo). Cama (dorme 30 turnos: tira Cansado e Machucado, +1/4 da vida) e baú compartilhado de 12 itens. Dica na 1ª visita.
- Bolso: 0–2 por andar, COSTURAR = +1 espaço (máx. +10).
- Tábuas com pregos (andar 2+), corredores de 3 de largura (80%).
- Inimigos mofados (enjoo, nuvem de esporos ao morrer) e podres (falta um membro: 3/4 da vida, 75% da velocidade, mordida infecciona). 12% cada, andar 2+.
- Capa de espinhos provisória: prende e deixa lento quem ataca corpo a corpo enquanto eriçada. Não reflete dano.
- Seed da partida no menu; modo celular no PC; visuais de armadura para as 6 classes.
- Pendente: caldeirão de alquimia (o que ele deve fazer?), teste no celular, balanceamento.
