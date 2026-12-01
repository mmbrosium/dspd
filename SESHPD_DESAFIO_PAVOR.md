# Desafio "Pavor e Inanição" (Dread and Starvation) — especificação

Pedido do jogador (dez/2026). Inspiração: Fear and Hunger, Project Zomboid, Funger.
Tudo isso só vale quando o desafio estiver ativado (como os desafios do jogo, ex.: "Chefes mais fortes").

Status: **definido, aguardando implementação** (respostas do jogador no fim). Tabela de inimigos: `SESHPD_INIMIGOS.tsv`.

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
6. Efeitos por inimigo: o jogador preenche a tabela `SESHPD_INIMIGOS.tsv` (sugestões já preenchidas).
