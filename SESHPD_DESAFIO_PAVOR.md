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

## 11. História e escolha de itens (estilo Fear and Hunger)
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
