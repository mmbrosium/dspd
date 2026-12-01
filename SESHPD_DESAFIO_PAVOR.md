# Desafio "Pavor e Inanição" (Dread and Starvation) — especificação

Pedido do jogador (dez/2026). Inspiração: Fear and Hunger, Project Zomboid, Funger.
Tudo isso só vale quando o desafio estiver ativado (como os desafios do jogo, ex.: "Chefes mais fortes").

Status: **em definição** — ver "Perguntas em aberto" no fim.

## 1. Dois desafios novos
1. Um desafio de "método de dificuldade do jogo" — **a definir com o jogador**.
2. **Pavor e Inanição** (abaixo).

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

## 7. Salvamento por "quarto seguro"
O progresso só é salvo nos andares 0, 5, 10, 15, 20 e 25. Antes da sala do chefe, ao descer a escada, o jogador
chega a um corredor com uma porta para um quarto pequeno. O personagem salva **dormindo na cama**.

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

## Perguntas em aberto (respostas do jogador vão aqui)
- Qual é o primeiro desafio ("método de dificuldade")?
- Salvamento: ao morrer, volta para o último save (sem morte permanente)? Fechar o app fora do quarto perde o progresso?
- Sede: onde enche o odre (água do chão, poços, orvalho)? Quanto tempo até ter sede?
- Moodles: números de cada um e quais outros moodles negativos.
- Itens: onde aparecem (chão, loja, receita)? Pano rasgado vem de rasgar armadura de pano?
- Tábuas com pregos: o que acontece se não tratar (infecção?) e como trata (álcool, bandagem)?
- Tabela de efeitos por inimigo.
