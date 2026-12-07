# seshpd — anotações para continuar o trabalho

Este arquivo é o "ponto de partida" para uma sessão nova do Claude Code (ou qualquer pessoa) continuar o projeto.

## O que é

App Android **seshpd**: Shattered Pixel Dungeon **4.0.3** modificado, com Seed Finder, editor dentro da partida e
mudanças de gameplay. Instala **ao lado** do jogo oficial (`com.mmbrosium.seshpd`), com saves próprios.

- Repositório: `mmbrosium/seshpd`
  - branch **`app`**: código do jogo (este arquivo)
  - branch `main`: editor de save em Svelte (site em https://mmbrosium.github.io/seshpd/)
  - branch `gh-pages`: site publicado + o APK em `app/seshpd.apk`
- Link do APK: https://mmbrosium.github.io/seshpd/app/seshpd.apk
- O jogador joga **no celular, em pé (retrato)**. Teste sempre nesse formato.
- Idioma do jogador: português. Textos novos em PT (e EN em `items.properties` quando for item).

## O que já existe

| Recurso | Onde |
|---|---|
| Seed Finder (tela inicial, no lugar do botão de apoio) | `seshpd/SeedFinder.java`, `WndSeedFinder.java`, `WndSeedInfo.java`, `scenes/TitleScene.java` |
| Simulação não suja o diário global | `journal/Catalog.java`, `journal/Bestiary.java` (`seshpdSuppress`) |
| Seed personalizada sempre liberada | `scenes/HeroSelectScene.java` (2 trechos `//seshpd`) |
| Editor na partida (menu → "Editor seshpd") | `seshpd/WndEditor.java`, `WndSpawnCategory.java`, `WndSpawnList.java`, `WndSpawnItem.java`, `windows/WndGame.java` |
| Armaduras leves/pesadas + afinidade de classe | `items/armor/Armor.java` (enum `Weight`, `seshpdDefenseMult`, `seshpdEvasionBonus`) |
| 18 armaduras, armadura inicial por classe, sorteio por tier | `items/armor/SeshpdArmors.java` + 13 classes novas em `items/armor/` |
| "Lembrança de casa": bônus da armadura inicial só para a classe dona | `SeshpdArmors.ownerBonus/onStep/keepsakeDesc`, ganchos em `actors/hero/Hero.java` |
| Geleia de Goo (cai do Goo, no lugar da gosma) | `seshpd/GooJelly.java`, `GooPolish.java`, `actors/mobs/Goo.java` |
| Estilhaço grande dwarven (cai do DM-300) | `seshpd/BigShard.java`, `BigShardBuff.java`, `actors/mobs/DM300.java`, `Hero.damage` |
| Visual da Caçadora com a Capa Leve (linha 7 de `huntress.png`) | `sprites/HeroSprite.java`, `SeshpdArmors.lightCloakLook` |
| Animações de morte (12 tipos, pela causa) | `seshpd/SeshpdDeath.java`, ganchos em `Hero.die`, `Dungeon.fail`, `HeroSprite.die`, `GameScene.gameOver` |

Tudo que foi mexido no código original está marcado com o comentário `seshpd`.

### Números atuais (ajustáveis)
- Leve: defesa ×0.75, esquiva +1×(2+nível) (afinidade +1.5×; geleia +0.5×)
- Pesada: defesa ×1.25 (afinidade ×1.35; geleia +0.15), esquiva −0.75×(2+nível) (afinidade −0.5×)
- Classes pesadas: Guerreiro, Duelista. Leves: Mago, Ladino, Caçadora, Clérigo.
- Estilhaço: absorve 1/3 do dano mágico (até 1/2 com armadura melhor/força); 10 de dano = 1 carga de varinha, ou 2 turnos de recarga de artefato.
- Lembrança de casa: Guerreiro +25% defesa sem perder esquiva; Mago 0,1 carga de varinha a cada 10 passos; Ladino +25% velocidade invisível; Duelista +20% em ataque surpresa; Clérigo 1 turno de artefato a cada 10 passos; Caçadora semente na grama (1,5% / 3% na alta, máx. 2 por andar) com brilho verde.

## Sprites

- `core/src/main/assets/sprites/items.png` ganhou 4 linhas (256×576). Itens novos começam no índice 512 (`ItemSpriteSheet.SESHPD`).
- Os ícones são gerados por script Python (recolorir/compor a partir dos sprites originais), não desenhados à mão.
  Ao mudar um ícone, atualizar também o `assignItemRect` correspondente.
- `huntress.png`: linha 7 (y 105–119) é o visual da Capa Leve.

## Pendências / ideias do jogador

0. **Desafio "Pavor e Inanição"**: especificação em `SESHPD_DESAFIO_PAVOR.md` (em definição).

1. **Animações de morte: feitas.** Tipos: BASIC (inimigo e outros), FIRE, POISON, TOXIC, CORROSION, OOZE, ELECTRIC,
   DEATH_RAY, BOMB, FALL, HUNGER, FROST. A causa é classificada pelo nome da classe em `SeshpdDeath.classify`.
   Na versão de PC (debug), o editor tem "[teste] animações de morte" para ver cada uma.
2. **Ouro**: o jogador quer dar mais uso ao ouro (ideia ainda não detalhada).
3. Broche dourado também no visual da Caçadora no mapa (hoje só no ícone).
4. Equilíbrio das armaduras e bônus: ajustar depois de o jogador testar.
6. **Editor v2: feito (versão 937).** Pendente só confirmar o bug do toque na lista no celular.
   - Menu "Editor seshpd" com 3 botões: **Status**, **Itens**, **Voltar**. Botões com ícones.
   - Status: os ajustes de hoje (vida, nível, força, ouro, energia) com - e +.
   - Itens: **Criar item** e **Inventário** (editar nível/quantidade ou excluir item da mochila).
   - Bug relatado: criar item "não funciona" no celular (suspeita: toque na lista com rolagem vira arraste).
   - Artefatos sem nível no criar item (`Artifact.isUpgradable()` é false): permitir +0 a +10
     (nível visível; converter com `levelCap`). Botões de nível: -máx, -5, -1, +1, +5, +máx.
   - Painel de atributos no canto superior esquerdo (debaixo do retrato), em tempo real
     (anéis, buffs etc.): esquiva, defesa e outros a definir.
7. **Visual das armaduras no herói:** linhas 8–20 de cada `<classe>.png` (agora 256x320) = as 13 armaduras novas, na
   ordem de `SeshpdArmors.LOOK_ORDER`. Geradas por `tools/armorlooks.py` (recolorir uma linha base + padrão no tronco).
   Feito: Guerreiro (`LOOK_CLASSES`). Falta: Mago, Ladino, Caçadora, Duelista, Clérigo (adicionar a classe em
   `LOOK_CLASSES` quando as linhas dela existirem; os grupos de cores em `GROUPS` são do Guerreiro).
8. **Animações de ataque dos inimigos:** até 3 por inimigo; o jogador preenche `SESHPD_ATAQUES.xlsx`.
5. Gosma de Goo agora só vem dos Slimes Cáusticos (4 receitas de alquimia ficaram mais raras).

## Como compilar

O ambiente de nuvem `seshpd` tem um script que instala o Android SDK em `/opt/android-sdk`.

```bash
echo "sdk.dir=/opt/android-sdk" > local.properties
./gradlew --no-daemon --max-workers=1 android:assembleRelease
```

- Use `--max-workers=1`: o Maven Central às vezes responde 429 com downloads em paralelo; se falhar, repita.
- O APK sai em `android/build/outputs/apk/release/android-release.apk`.
- **Assinatura:** precisa do `seshpd.keystore` na raiz (NÃO está no repositório). O jogador guardou uma cópia; peça a ele
  se não estiver na sessão. Senhas padrão `seshpd` (ou `SESHPD_STORE_PASS` / `SESHPD_KEY_PASS`).
  Sem a mesma chave, o APK novo não instala por cima e o jogador perderia as partidas do app.
- Suba `appVersionCode` em `build.gradle` a cada APK publicado (atual: 936).
- Publicar: copiar o APK para `app/seshpd.apk` na branch `gh-pages` e dar push.

## Como testar sem celular

A versão de PC roda numa tela virtual e dá para clicar/tirar print:

```bash
Xvfb :99 -screen 0 1100x900x24 &
DISPLAY=:99 ./gradlew --no-daemon -q --max-workers=1 desktop:debug &
# depois: xdotool search --name seshpd ; xdotool windowsize <id> 405 880  (formato celular)
# prints: import -window <id> arquivo.png
```

- Saves de teste ficam em `~/.local/share/.mmbrosium/seshpd/`. Para pular a introdução, adicionar
  `<entry key="intro">false</entry>` e `<entry key="language">pt</entry>` no `settings.xml`.
- A versão de PC roda em modo "debug": o editor mostra um botão extra "[teste] morrer para um rato" (não aparece no APK).
- Erros de `GitHubUpdates` no log da versão de PC são normais (sem internet para o verificador de atualização).

## Versão de PC (Windows)

Link: https://mmbrosium.github.io/seshpd/app/seshpd-pc.zip (pasta com `jre/` do Windows, `seshpd.jar` e `Jogar seshpd.bat`).
Como gerar: `./gradlew desktop:release` → `desktop/build/libs/desktop-4.0.3.jar`; tirar do jar os nativos que não são
de Windows x64 (`zip -d seshpd.jar '*.so' '*.dylib' 'linux/*' 'macos/*' 'windows/x86/*' 'windows/arm64/*'`);
juntar com o JRE 17 Temurin de Windows (github.com/adoptium/temurin17-binaries, arquivo `..._jre_x64_windows_...zip`).
O pacote tem ~85 MB (o GitHub aceita até 100 MB por arquivo).

## Fila de pedidos (02/12)
1. **Perguntas iniciais + lembranças** do Pavor (em andamento).
2. **Menu de missões** no editor: escolher variação de cada missão (Fantasma, Varinhas, Ferreiro, Imp), marcar concluída,
   escolher recompensa e se já foi pega.
3. **Seed Finder** estilo app original: abre como um "segundo app" numa janela, com filtros por lista.
4. **Seed na partida:** com trapaças → ver e mexer na seed + informações; sem trapaças → só informações da seed.
   Vale para partidas com seed escolhida ou aleatória.
5. **Modo celular no PC** com as laterais mostrando o mapa borrado.

## Direção de arte (combinada com o jogador em 02/12) — LER ANTES DE FAZER QUALQUER ARTE
- O jogador é o diretor de arte. Ele aprova "batendo o olho"; a conversa é troca: eu pergunto, ele responde e vice-versa.
- **Regra:** partir da arte ORIGINAL do jogo (recortar, recolorir, recombinar, "remodelar" como um Tripo AI faria).
  Desenhar do zero só quando não houver base, e sempre checando se o resultado "casa com o universo" do Shattered
  (ex.: o kit de armadura do jogo é tesoura/martelo — não é literal, mas combina com o estilo).
- Acertos que ele gostou: a capa verde da Caçadora, o uso de itens antigos/não usados (ex.: capa de espinhos).
- Não gostou: ícones e objetos desenhados do zero pelo `tools/iconkit.py` (ficam "básicos", não parecem do jogo).
- Amostra aprovada como CAMINHO ("estamos chegando lá"): `decor_samples` = pilha de espadas/escudos com sprites reais,
  caixa de pedra com o tijolo da cidade, estante/estátua originais, prateleira com poções reais. Falta polir.
  Duas peças saíram com o sprite errado (caixa com comida e velas): conferir índices no `ItemSpriteSheet` (comida em
  FOOD = xy(1,28), vela em QUEST = xy(1,30)).
- **Lado A / lado B (camadas, como o editor de mapas do Stardew: Back / Buildings / Front / AlwaysFront):** objetos mais
  altos que 16 px usam duas partes: a de baixo no chão (camada normal) e a de cima numa camada desenhada POR CIMA dos
  personagens (o jogo já faz isso com paredes: `DungeonWallsTilemap` / parte "wall" de `CustomTilemap`). Usar isso para
  estantes, armários, camas com cabeceira, crucifixo etc., dando relevo/perspectiva.
- Fontes de arte úteis: `environment/tiles_<região>.png` (estantes, estátuas, pedestais, portas por região),
  `environment/custom_tiles/*.png` (braseiros, pilhas de ouro, pilares com estandarte, círculo ritual da cidade),
  `sprites/items.png` (armas, escudos, poções, comida, velas), sprites de inimigos (ocultistas = necromante/anão bruxo
  recolorido, encapuzado).

## Próximo passo combinado: salas com história (só com Pavor)
Parte das salas comuns vira cômodo de quem vivia ali: móveis montados com a arte original, frase ao entrar
(ex.: "Uma mesa comprida, pratos quebrados. Alguém jantava aqui."), móveis vasculháveis com itens do tema.
Proposta por região (aguardando confirmação final do jogador):
- Esgoto: depósito, cozinha velha, latrina, toca dos ratos.
- Prisão: cela com prisioneiro morto, refeitório, arsenal (pilhas de armas/escudos), sala dos guardas, capela (só ambiente: altar, velas, bancos).
- Cavernas: acampamento gnoll, mina abandonada, depósito de minério.
- Cidade: sala de estar, sala de jantar, biblioteca, forja, banho de pedra, quarto.
- Salões: altar profanado, sala de tortura, ossário, ruínas.
**Respostas do jogador (02/12):**
- **1 em cada 3** salas comuns vira cômodo (não poluir; o jogo precisa manter a cara do Shattered).
- Fear & Hunger foi só EXEMPLO de ambientação. **Nada de ocultistas/crucificado/inimigos novos** agora; salas são só
  ambiente + móveis + frase. NPCs nas salas ficam para o futuro.
- Começar por **esgoto e prisão**; depois cavernas, cidade dos anões e salões demoníacos.
Enquanto isso: produzir os sprites base no estilo novo (caixas/baús de pedra e madeira, pilhas de armas, mesa, cadeira,
cama, prateleira, velas) e mostrar uma folha de amostras para aprovação ANTES de colocar no jogo.
**Feito (02/12):** `tools/props.py` monta 21 móveis SÓ com arte original (barril do esgoto, tábua da missão da prisão
sem sangue = caixa/mesa/cadeira/cama, baú recolorido em pedra, espadas espelhadas cruzadas + escudo, palha do chão,
tapete vermelho com borda dourada = cobertor, velas originais acesas, estantes da região com tampo = 2 tiles).
Gera `props_sheet.png` (folha), `props_rooms.png` (maquetes + demo lado A/B) e `seshpd_props.png` (linha 0 = chão,
linha 1 = parte de cima).
**Rodada 2 (feedback "saturado demais"):** filtro `envify` com as regras dos objetos de cenário originais (contorno no
tom escuro do próprio objeto, só o pé quase preto; valores baixos, máx ~200; cores fortes ficam escuras como os livros
das estantes; ruído de textura; luz de cima; sombra de contato). Caixa e balde redesenhados só com cores do barril.
Imagem `props_antes_depois.png`.
**Esconderijo (resposta do jogador):** atrás de móvel alto o herói SOME para os inimigos, mas para o jogador o lado B
fica meio transparente (só visual). Usar os ícones do jogo "?" (perdeu de vista) / "!" (viu). Ideia dele: sistema de
furtividade + "lugares para se esconder" (proposta na conversa de 02/12).

## Cenário — pedidos do jogador (02/12, rodada 3) — LER ANTES DE MEXER EM CENÁRIO
Aprovado: a dessaturação ("ficou magnífica"). Os sprites feitos até agora serão usados (só polir).
**Peças de vários quadrados (lado A/B e módulos):**
- Pensar como as cercas do Stardew: peças de início / meio / fim que se encaixam (2x1, 3x1, até 4 quadrados).
- Mesa longa **2x6 de mogno** (madeira escura) com **bancos** dos dois lados; em cima, itens só visuais (copo, talher,
  garfo, gaze, pano, prato com restos).
- **Maca do torturador** (tiles 0/16 de `prison_quest.png`): parte de cima + parte de baixo — o modelo de 2 partes.
- Regra: móvel fica DENTRO do quadrado; só "estoura" de propósito (maca, estante alta, cama).
**Parede:** prateleira presa na parede (com poção, vela, papel, caveira em cima); rachadura; tijolo faltando;
tijolo faltando com **olhos amarelos piscando** ("Espere... esses olhos estavam aqui? Quem está aí?"); ganchos
pendurados; torneira (seca).
**Chão:** papéis jogados, livros, livros queimados, cinzas, restos de comida, ossos, correntes, algemas, bola de
prisioneiro, caldeirão seco. **Livros abertos / diários perdidos de sobreviventes** (lore, enquanto não há NPCs).
**Inspecionar:** cada peça tem descrição própria. Trocar também textos padrão chatos do jogo (canteiro d'água, tapete...
"nada de interessante aqui") por textos com clima, quando o Pavor estiver ligado.
**Pontos de interesse:** caixas, barris, ossos etc. vasculháveis ganham um **brilho de 4 pontas** (versão pequena do
brilho do pergaminho de remover maldição) só no cenário; some depois de vasculhado.
**Armas/armaduras achadas no cenário vêm "Danificadas"** (só não-drops): menos precisão e dano (armadura: menos
defesa). **NADA de durabilidade que quebra item.** Restaurar: **pedra de amolar** (armas; sprite de pedra com furinhos,
cor ocre/dourada) e **creme de polir** (armaduras). Só voltam ao estado original.
**Respostas (02/12):** Danificado em 3 níveis: **Arranhado -20% / Enferrujado -40% / Quebrado -60%** (dano e precisão
na arma; defesa na armadura). Sempre usável. O **ferreiro limpa** o item (volta ao normal); pedra de amolar / creme também.
Pedra e creme podem ser achados em caixas etc. **Achar arma/armadura no cenário: ~1% por objeto vasculhado**, raridade
e nível aleatórios (pode sair algo lendário +5 na primeira caixa — "como ganhar na loteria").
**945: feito o passo 1** (`SceneryDefs`/`SceneryRooms`/`SceneryView`/`SceneryTexts`, folha `sprites/seshpd_props.png` gerada por
`tools/props_export.py`; botão de teste "ir para sala com tema"). Próximo: Danificado + pedra/creme.
Ordem combinada: 1) móveis no jogo (camadas, brilho, vasculhar, descrições) no esgoto e prisão; 2) Danificado + pedra/creme.
Filosofia do jogador: "a graça não é como você sobrevive, é como você morre" (Project Zomboid / Pathologic 2) — pode
morrer por descuido, mas sempre por algo que dava para evitar.
**Ideias futuras:** espada quebrada em 3 partes (pomo na prisão, bainha mais à frente, lâmina nas cavernas) que o
ferreiro reforja — nova missão do ferreiro; esconderijos/furtividade (ver acima).

## Feedback 02/12 (noite) — aplicado na 946
- Transparência do lado B quando o herói está atrás: 40-65% (usando 55%).
- Peças de 1 quadrado em 80-90% da escala (balde 78%). Escudos e armas DEITADOS, em montinho (pilha), não em pé.
- Esgoto mais sujo: musgo, limo, ar tóxico (só visual) -> cópia "MOSS" de cada peça.
- Decoração de parede menos saturada.
- **Sem contorno preto grosso** no cenário (o herói não tem contorno; só itens no inventário/chão como chave e ouro têm).
  Borda = tom escuro da cor do objeto, ou nada. Basear-se no barril original.
- **Fora da visão:** decoração pura não é desenhada; o que dá para vasculhar (pontos de interesse) continua desenhado
  como parte do mapa lembrado.
- **Ideia para depois (perguntar):** jogo mais escuro de propósito, luz só perto de lanternas/velas/postes de luz; fora
  da luz uma névoa. Decidir se é só visual ou se reduz a visão.
- O jogador gostou das animações de morte ("bobinho, era isso que eu buscava"). Pediu lista de testes: `SESHPD_TESTES.md`.

## Ideias futuras do jogador (não fazer agora)
- **Andar 0 como mini vila** com historinha: começar com ~500 de ouro para gastar em lojas da vila antes de descer
  (ele lembra de uma versão/mod do jogo que fazia isso). Junta com o plano do andar 0 (jardim, portão, quartos seguros).
- **Novo desafio "Desprovido de tudo"**: começar sem nada (oposto da vila).
- **NPCs** nas salas com história; **companheiros inteligentes** se der.

## Estado atual
- Versão publicada: **946** (946: sem contorno preto, escala 80-90%, pilhas deitadas, musgo no esgoto, decoração some fora da visão, transparência 55%) | antes **945** (salas com história no esgoto/prisão, camadas lado A/B, brilho, descrições) (APK e PC). Pendências do jogador: escolher ícones na planilha `SESHPD_ICONES.xlsx`.
- Fila depois das salas: armadilha de tábua com prego, quartos seguros (cama, baú), andar 0, bolsos, menu de missões,
  Seed Finder em janela, seed na partida, modo celular no PC, visual das armaduras nas outras 5 classes.

## Feedback 02/12 (noite 2) — luz e corredores
- **Luz: só visual.** Longe da luz o mapa fica escuro e enevoado, mas os inimigos aparecem normalmente. A versão "mais difícil"
  fica para o desafio "Na Escuridão".
- **Luz ajuda a achar coisas:** perto de uma fonte de luz, armadilhas e itens escondidos são descobertos com mais facilidade;
  quanto mais longe da luz, menor a chance.
- **Corredores largos:** os corredores passam a ser 3xY (Y = distância de uma porta até a outra; mínimo 3x3).
  Corredores de 1xY continuam existindo, mas ficam raros.
- **947 feito:** Danificado (com arranhões −20%, com ferrugem −40%, com rachaduras −60%), pedra de amolar, creme de polir,
  ferreiro limpa por ouro (30 por nível de desgaste). Pedra/creme em caixas, estantes e na loja (com Pavor).
- Estado: versão 947.

## 948 feito
- Atributo único por armadura (SeshpdArmorPerks): couro furtivo, corino -1 força, pele animal frio/cansaço, couro com malha
  sangramento/laceração, escamas de couro aleijar/raízes, malha -1 dano, peitoral +50% com pouca vida, escamas de lagarto
  veneno/ácido, placas de couro regeneração, brunea pressa ao esquivar, placas paralisia/tontura/lentidão, dragão fogo.
- Transmutação de armadura (mesma força; iniciais recusam; heroica "Você não pode fugir do destino de ser o/a <classe>!").
- Luz e escuridão (Lighting): só visual + bônus de achar armadilhas/portas e de vasculhar perto da luz.
- Pendente: corredores largos 3xY.
- Estado: versão 948.

## 949 feito
- Atributos das armaduras refeitos (sem imitar glifos): ver SeshpdArmorPerks (resist/immune/incoming/outgoing/brunea).
- Pavor: todo inimigo inimigo do herói passa por INVESTIGATING ("?") antes de caçar (Mob.seshpdInvestigates).
  1º turno não confirma (exceto adjacente), 2º turno -0.33 de chance.
- EmoIcon agora segue o dono mesmo sem câmera própria (antes o "?" ficava fora do lugar).
- Pavor loot: itens soltos 3/4/5 -> 1/2/3; drop de inimigos x0.5. Itens garantidos não mudam.
- Escolhas: malha não reduz dano de fome/sede; couro com malha só reduz (não evita); pele animal sem bônus de cansaço;
  escamas de couro com 0 turnos = efeito não pega.
- Pendente: corredores largos 3xY; pote de alquimia (jogador vai detalhar).

## 950 feito
- Prisão: lampião (LAMP_) e poste de luz (LAMP_POST_, 2 tiles) em SceneryDefs; arte em tools/lamps.py -> props_export.
  SceneryRooms.lights(): 0-1 por sala (2 em salas 8x8+), poste encostado na parede de trás. Lighting usa como fonte.
- Inimigos: CharSprite.draw aplica a mesma sombra/névoa do chão (Lighting.shadeFor); inimigo no escuro pisca vermelho.
- Visibilidade (seshpd/Shadows): parado 1 turno com luz ambiente < 0.25 (sem a luz do herói) = nas sombras.
  Sleeping/Wandering: chance 0 se distância > 1; Investigating: x0.5 e não atualiza alvo; Hunting de longe volta a investigar.
  Atacar (Hero.attackProc) tira das sombras. Painel mostra "Visibilidade".
- Tengu: PrisonBossLevel chama tengu.seshpdWonder() ao aparecer.
- Autoteste no editor (SeshpdSelfTest): 55 checagens das armaduras, recusa da heroica, loot, tempo da luz.
- Testado no PC: postes/lampiões, sombras, rato desconfiado só colado, piscar vermelho, ferreiro (240 ouro), autoteste.
  Não testado: chefes ao vivo, celular de verdade (sem emulador).

## Plano combinado 03/12 (depois da 950) — sistemas "Fear & Hunger"
Decidido pelo jogador:
- PISO de castigos: somando tudo, dano/precisão/esquiva nunca abaixo de 66%. Todo castigo tem conserto visível.
- LAMPIÃO do herói (não é artefato): ligar/desligar gasta 1 turno, sem recurso. Gasta 1 gota a cada 150 passos
  (conta passos, não tempo: com velocidade gasta igual por casa). Começa 3/3, máximo 10/10. 2 gotas de óleo por andar.
  Pegar gota enche; o que passar vira frasco extra. Aceso: visível ~50% no escuro, 100% no breu; não dá pra se esconder.
- MEMBROS: braço machucado = menos dano e precisão, mas NÃO afeta ataque surpresa/furtivo. Perna machucada = mais lento (proposta).
- SEM cara ou coroa.
- COMIDA PERECÍVEL: começa a estragar só quando pega. 3 estágios: limpa -> arriscada -> podre (dá pra ver no item).
  Arriscada pode purificar. Rações (pequena e grande) sempre puras. No chão: contato com veneno/gás apodrece;
  se ficar no andar, cada troca de andar avança 1 estágio.
  Purificar: água + erva + carne = carne cozida.
- ERVAS vermelha, azul, amarela, misturáveis (estilo Resident Evil).
- SANIDADE (mente): sem drogas. Comidas de conforto (lembram infância/amigos): biscoito com gotas de chocolate, bolacha.
  Cerveja (caneco/jarra, não vidro) e hidromel (garrafa de vidro): menos defesa, mais dano (tipo "alegrinho" do Terraria).
- MEDO: o herói tem um medo (garras, dentes, longe, perto, quem causa laceração...).
- FERREIRO: oferece lista com as 3 missões (cristal, gnoll, fungos), recomenda uma, dá pra fazer as 3; cada uma 3000 de favor.
  Seed Finder mostra a missão. Novo serviço AFIAR: efeito por tipo de arma (inspirado na Duelista).
  Ex.: espada afiada = sangramento ou "desestabilizar" (-15% precisão do inimigo).
- FUNGOS: gás tóxico, tóxico, corrosivo (ciclo). 2 máscaras no andar da mina, 300 turnos, protegem só do gás daquela área.
- Estilhaço Grande continua drop do Rei Anão. Capa de Espinhos: função ainda aberta (não focar em dano; talvez refletir).
- Variações visuais de inimigos (rato: rabo/focinho; gnoll: sangue, olhos brancos). Depois: inimigos mofados/apodrecidos.

## 951 feito
- Piso 66%: Wounds.FLOOR; accuracy/damage contam o desgaste da arma (Wear) e evasionMultiplier. Limbs.java é stub (953).
- Lampião (seshpd/Lamp): item único na barra rápida; Lighting usa raio 3.4 aceso / 1.3 apagado; Level.updateFieldOfView
  chama Lighting.limitSight (apagado: células escuras > 2 passos somem). Shadows: aceso = não esconde, detectMult 1.25/1.5.
- Óleo (seshpd/Oil): Drop (2 por andar, RegularLevel), Flask (loja, ferreiro 1x via Blacksmith.Quest.seshpdOilGiven), Empty.
- Ícones itens 559-563 (tools/lamp_items.py). Variantes: tools/mob_variants.py -> seshpd_rat_vars.png, seshpd_gnoll_vars.png;
  RatSprite/GnollSprite.link escolhem por MobLooks.variant (id do mob, só Pavor, só a classe exata).

## 952 feito
- Comida que estraga (seshpd/Fresh): campos fresh* em Food (freshRate() > 0 = perecível; MysteryMeat 200, Chargrilled/Stewed/MeatPie 400,
  FrozenCarpaccio 600, Produce 200). Fresh.step no passo (Shadows.heroTurn), Fresh.floorCheck por turno (gás nas pilhas),
  Fresh.levelEntered no GameScene.create (contador de trocas de andar salvo pelo SeshpdRun). Fresh.carry mantém a fase ao
  grelhar/congelar (Burning, Frost, Heap). Ícones de fase: SESHPD_ROT + i*2 (+0 arriscada, +1 podre).
- Salvar carne: ação SALVAR em Food -> Fresh.saveMeat (erva simples + água: Drinks.hasWater/useWater; Waterskin.seshpdUse).
- Ervas (seshpd/Herb, MedItem): Red/Blue/Yellow, MixRR/MixRB/MixRBY; Herb.mixOf. Mind.restore é stub (953 faz a Sanidade).
- Produce: Apple/Carrot/Potato (perecíveis), Cookie/Bolacha (conforto). Drinks: Beer, Mead, Water, Molotov, Tipsy (Wounds lê).
- Frasco vazio (Oil.Empty) ganhou ÁGUA e MOLOTOV. items.png agora 256x624 (tools/food_items.py, SESHPD+52..82).
- Spawn: RegularLevel (erva, 60% fruta, 20% doce), ShopRoom (erva vermelha, bebida, doce), Scenery L_FOOD -> pavorFood, randomMedical com ervas.
- WndSpawnList/WndSpawnItem agora usam name() (antes mostravam "NO TEXT FOUND" nos itens seshpd).
- 952b: RareMobs (só Pavor, via MobSpawner.swapMobAlts): PaleBat, OverloadedDM, PutridGhoul, RunicGolem; folhas
  recoloridas em tools/rare_mobs.py (sprites/seshpd_*_rare.png). Sprite troca a textura e chama frame(idle.frames[0])
  (sem isso a janela de info quebrava). Food.energyVal(): podre = 1 por unidade. Estragar por troca de andar: só no chão.

## 953 feito
- Mind (sanidade 0-100, faixas 70/40/15, alucinações, sussurros), Fear (4ª pergunta, SeshpdStory.fear), Limbs (Arm/Leg, surpresa ignora braço, Splint cura), Chasm machuca perna.
- PavorEffects ARM/LEG nos inimigos pesados. RareMobs: WhiteShaman (sombra, snuff no lampião), BlackShaman (luz, Exposed); 3 looks por raro (looks()/look()).
- Não testado no jogo: tela da 4ª pergunta, alucinação, apagar lampião, celular. Autoteste 95 ok.

## 954 feito
- Blacksmith: menu (Conversar/Afiar/Limpar); escolha da missão (Quest.seshpdChosenFlag, salvo); type sorteado 1-3 = recomendação; typeName(); SeedFinder lista smithRewards.
- Fungos: FungalCore solta gás a cada 10 turnos se o herói está a ≤9 (tóxico, tóxico, corrosivo); fungos imunes ao gás; MiningLevel dropa 2 SporeMask (Worn 300 turnos, imune a Toxic/Corrosive só em MiningLevel). Nós de micélio NÃO feitos.
- Sharpen: Weapon.seshpdSharp/seshpdSharpHits; proc em Weapon.proc; Wear.set>0 limpa; Unsteady (precisão x0.85 em Char.hit).
- Ícone provisório da máscara: tools/spore_mask.py (SESHPD+83).

## 957 feito
- Itens novos padronizados (tools/style_check.py --tol=36 --apply): contorno preto sólido virou sombra translúcida alfa 102 (8 vizinhos, como o SPD), pixels soltos fora (menos estilhaços), cores trocadas só por cores do SPD quase iguais.
- ATENÇÃO: os geradores antigos (keepsakes.py, food_items.py, etc.) reescrevem os slots; depois de rodar algum, rode style_check --apply de novo.
- tools/ai_roundtrip.py: out DIR (ícones 512x512 para IA) / in NUM ARQ.png [--preview] (lê a imagem da IA, reduz para 16x16, tira fundo verde/rosa/branco, refaz sombra, grava). Fundo branco estraga item claro/vidro: peça fundo rosa #FF00FF.
- tools/sprite_xlsx.py: export (planilha pixel a pixel, base SPD sugerida ao lado, bloco de texto para IA), import (lê de volta, refaz a sombra), bases (folha com 3 bases sugeridas por forma+cor).

## 956 feito
- Ferreiro com 4 menus (Blacksmith.interact): Conversar (seshpdTalk, dicas aleatórias), Missões (seshpdMissions: intro/ferramentas via seshpdInteract, depois Progresso/Entregar), Manutenção (seshpdMaintenance: Limpar/Afiar), Forja (seshpdForge: WndSmith/WndBlacksmith, ou recusa sem favor).
- Ícones novos (tools/mine_tools.py): luva (base Gloves), bolsa (odre espelhado e escurecido), estilhaços (verde+azul+pó), nó de fungo. Contorno alfa 102 como os itens do jogo.

## 955 feito (refaz o ferreiro da 954)
- seshpd/Mine.java: elevador (CavesLevel BRANCH_EXIT -> janela -> Level.seshpdSuperTransition com destBranch 1/2/3), Dungeon.newLevel cria MiningLevel nos branches 2 e 3 (andares 11-14), Quest.Type() = Dungeon.branch dentro da mina.
- Ferramentas/minérios em MineItems (luva, bolsa, estilhaço, nó). Hero.actMine usa Mine.oreFromVein; Mine.canMine decide quem cava. CrystalSpire aceita a luva (Mine.spireTool).
- Favor: Mine.deliver (50/peça até 40, estilhaço extra +25, chefe +1000 uma vez por andar). Afiar 300 favor, limpar 50/nível. Serviços da forja = WndBlacksmith pelo menu.
- Saves antigos com missão já entregue seguem o modo clássico; missão não entregue vira elevador.
- Afiar não some mais com dano (só perde o fio após 100 golpes).
- Ícones provisórios: tools/mine_tools.py (SESHPD+84..87).

## 958 feito
- Andar 0 = seshpd/IntroLevel (depth 1, branch 9 = IntroLevel.BRANCH; Dungeon.init põe branch 9 no Pavor, menos durante a simulação do SeedFinder). Mapa fixo 21x21 em texto. IntroLevel.on() desliga fome (Hunger.act/affectHunger), dano no herói (Hero.damage), sede e moodles (Pavor.isSafeFloor). Janela de chegada em GameScene (flag welcomed no bundle). Barra e lista de partidas mostram 0.
- Quarto seguro = seshpd/SafeRoom (7x7 fixo, RegularLevel.initRooms em depth%5==4 no ramo 0; noFlip()/paintRoom para o andar 0). Zona = blob SafeRoom.Zone; Mob.act ignora herói na zona, Dungeon.findPassable bloqueia. Cama/baú via Scenery.search → SafeRoom.use. Baú compartilhado = seshpd/Stash (salvo em SeshpdRun). Janelas abertas via Game.runOnRenderThread (o ator não pode criar janela).
- Bolso = seshpd/Pocket (Backpack.capacity += sewn). Tábua = levels/traps/NailPlankTrap. Corredor largo = levels/rooms/connection/WideTunnelRoom (80% no Pavor).
- Mofado/podre = seshpd/Decay (buffs sobre ChampionEnemy, sem aviso de campeão; Level.rollForChampion → Decay.roll, 12% cada a partir do andar 2). Tinta via CharSprite.resetColor → Decay.retint. Nome via Char.name → Decay.tag, velocidade via Char.speed.
- Capa de espinhos: items/artifacts/CapeOfThorns reaproveitada (prende com Roots + Cripple em vez de refletir). Uma por partida (seshpdDropped no SeshpdRun) do andar 6 em diante, num baú.
- Seed na partida = seshpd/WndSeedGame: salva, troca para SimScene (cena vazia: gerar andar com GameScene aberta quebra em Trap.hide → updateMap), simula, volta com InterlevelScene CONTINUE e mostra WndSeedInfo(code, text, false).
- Modo celular = seshpd/PhoneMode (só PC; janela 9:19.5, 85% da altura do monitor).
- Visuais de armadura das outras 5 classes: tools/armorlooks_all.py (grupos de cor do Guerreiro + cores extras de cada herói; só pinta pixel que é roupa). LOOK_CLASSES = todas.
- Testes no PC: na seleção de herói, tocar na arte antes do botão de começar (senão o clique não pega no xdotool).

## 959 feito (correções do teste no celular)
- Andar 0 sem escada para cima (IntroLevel.entrance() = cascalho; Dungeon.switchLevel usa level.entrance()); saves antigos: a escada de cima só avisa. Andar 1 (Pavor) sobe para o andar 0 (SewerLevel.activateTransition).
- Tela de perguntas: 3 botões de largura igual.
- Scenery.owner(): a metade de cima de peças altas (cama, estante, poste) pertence à peça de baixo (toque e lupa). Móveis do quarto seguro sem musgo (Scenery.clean).
- Mob: "!" fica enquanto HUNTING o herói; info() com estado e números (dano/defesa amostrados com gerador próprio).
- WndHero aba de efeitos: SeshpdStatsPane.addRows (atributos + lampião).
- WndBag: linhas conforme a capacidade (bolsos), encolhe slots se não couber; bolsas 19 → 38.
- Fonte: menu (FountainRoom.menu) ao tocar; pisar só dá dica.
- Visibilidade: luz do lugar até 75%, lampião 75%, os dois 100%. Lighting MAX_DARK 0.76 → 0.6, lampião raio 3.4 → 4.2, sombra azul-escura. Mente: luz recupera (lugar+lampião 1/12, lugar 1/18, lampião 1/25 por turno; 1/4 disso com inimigos à vista).
- Pendente: paredes "sem os pixels de ligação" (não reproduzido, pedir print de perto).

## 960 feito (2º teste no celular)
- Perguntas: coluna = alinhamento (índice/2), descrição limpa entre perguntas, (i) com optionDetail, botões em h-48.
- SeshpdStatsPane: 11 linhas fixas (+Vel. de ataque = 100/attackDelay, +Lampião com passos), linhas vazias sem ícone,
  EXPLAIN[] por linha; WndHero BuffsTab registra faixas (seshpdHits) e abre WndTitledMessage. Painel em screentop+52.
- Lamp.stepsLeft(), aviso em 20 passos. Lighting: lampião aceso raio 6.5 (visão normal), apagado 1.5; limitSight distância 1 (3x3).
- Mind: soothe por turno = seguro 1, luz+lampião 0.6, luz 0.4, lampião 0.3 (com inimigo à vista /3).
- Healing960: materiais (Junk, energyVal), poções (HealPotion -> regen via buff Healing 25%/turno, devolve Oil.Empty),
  receitas (FlaskRecipe/BarroRecipe com Waterskin.seshpdUse(3), Red/StrongRed/RedBlue/Yellow/Split, FoodHerbRecipe).
  Herb.heal agora é regen. Food: freshHerb/freshBonus (bônus gasto antes das cargas), Fresh.stepsLeft, ItemSlot.extra mostra passos.
- Forage (blob): 10% do mato alto com brilho verde (SceneryView.buildForage), toque coleta via Scenery.search.
- FoodBag (sacola de comida) nas lojas do Pavor; VelvetPouch + Herb/Junk/Whetstone; PotionBandolier + Oil.*/HealPotion/PolishCream.
- Luzes: SceneryDefs TORCH_ 52, CAMPFIRE_ 53, FIRE_BARREL_ 54 (frames 134-136, tools/light_planks.py; clean = sem musgo);
  SceneryRooms.lights em todos os andares (tocha na parede de trás + floorLight por região). Mob.Wandering.randomDestination
  escolhe o destino mais escuro de 3 (70%).
- Tábua com pregos: SceneryView.syncPlanks desenha PLANK 137-141 a 75%, alpha 0.28 escondida / 1 achada.
- WideTunnelRoom: remove paredes finas (piso dos dois lados ou em 3 lados) repetidamente.
- Contato: PavorEffects 1/10 (forte 1/20), metade se golpe < 10% da vida, 15 turnos entre efeitos; mofado 1/8, podre 1/7.
- Ícones itens 601-615 (tools/heal_items.py).

## 961 feito (peso e mochila)
- Histórico do log: GameLog.HISTORY (300), WndGame "Histórico" → seshpd/WndLogHistory.
- Peso: seshpd/Weight.java (unit/of/capacity/compartments/load/tier, efeitos speed/evasion/damage/tired/blocksMove, kg/lb em GameSettings "seshpd_pounds").
  Hooks: Hero.speed/defenseSkill/damageRoll/actMove, Moodles.Tiredness, WndInfoItem (descLine), SeshpdStatsPane linha 11 "Carga".
- Mochila: seshpd/Backpacks.java (level 1-5 em SeshpdRun, Upgrade vendido em ShopRoom, preço fixo em Shopkeeper.sellPrice, ícone em Backpack.image()).
- Compartimentos: seshpd/Compartments.java (WeaponBag, ArmorBag, TrinketBag), ícones nas abas (WndBag/InventoryPane).
- Tralha: seshpd/Junk.java (26 classes, favor 25/37/50, energia 1), chão (RegularLevel 1-3) e cenários; Blacksmith opção "Tralha".
- Bolsos: geração removida; Pocket.sewn continua somando (saves antigos).
- Sprites: items.png 688 de altura, SESHPD2 = xy(1,40), 624-680 (tools/backpacks.py).

## 962 feito (cura, bebidas e sono)
- seshpd/Healing962.java: heal()/mind() flat; pós (PRed..PYellowD) e receitas; poções de pó (PotRed..PotOrange), StrongYellow;
  Chew (Hortela, Menta+MintCalm, ErvaDoce); Restorative drinks (BeerLarge, WineSmall/Large, Milk, HoneyWater, Tea, Must, Broth);
  Rosemary + Meal (dish 0 assado/1 ensopado/2 lombo) + MealRecipe; foodHeal (2/4/+2/1/0%) chamado em Food.execute.
- Valores antigos: Herb.Red 15%, Yellow +20, misturas à mão 25/15/25; RedPotion 25, StrongRed 40, RedBlue 25; YellowTonic +30; Beer sem Tipsy; Water 20%.
- seshpd/Sleep.java: Outside (Hero.act resting -> onRestTurn), cura 1%/turno x chão, cansaço extra; BedRest (cama); Waking 3 turnos
  (Item AC_THROW / Wand AC_ZAP); hungerMult em Hunger/Thirst; stealth em Char; Regeneration não acorda se ainda cansado;
  GameScene.seshpdSleepShade (escurece).
- Sprites 688-721 (tools/heal962.py). tools/icon_sheet.py gera folha com nome/tamanho + zip de PNGs.

## 963 feito (comidas e receitas)
- seshpd/Food963.java: Crop (kind 0-29, tabela nome/gênero/grupo/ritmo/tamanho; ritmos 100/130/170/230/400), Spice (kind 0-9, sal=6, açúcar=7),
  Dish (ASSADO/SOPA/SOPA_LEGUMES/FRUTA_SECA/PICLES/GELEIA + ing), Naco (extends MysteryMeat, rato/bruto; Mob.rollToDropLoot -> mobDied).
- Receitas: RoastRecipe (1), PreserveRecipe (2), SoupRecipe (3, com odre). MealRecipe aceita qualquer tempero e qualquer planta; Meal.ing guarda o nome.
- Loot: Scenery pavorFood -> randomProduce; barril 20% tempero; RegularLevel 60% planta + 20% tempero. Editor: categoria Comidas com variantes
  (WndSpawnList/WndSpawnItem + Food963.variants/setVariant).
- Sprites 722-769 (tools/food963.py), TX_HEIGHT 784.
