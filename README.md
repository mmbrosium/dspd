# seshpd

Versão modificada do [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) 4.0.3, com:

- **Seed Finder dentro do jogo**: botão na tela inicial. Busca seeds que tenham os itens que você quer até um certo andar, mostra os itens de qualquer seed e começa uma partida com ela. Baseado na lógica do [shpd-seed-finder](https://github.com/alessiomarotta/shpd-seed-finder).
- **Editor dentro da partida**: no menu do jogo, "Editor seshpd". Cura, nível, vida máxima, força, ouro, energia, identificar a mochila e criar qualquer item (com nível e quantidade).

- **Tela de escolha de herói** (em pé): heróis com ícone e nome, descrição legível, botão "Descender" e voltar/opções alinhados embaixo. Seed personalizada liberada sempre.
- **Armaduras leves e pesadas**: leves protegem menos e aumentam a esquiva; pesadas protegem mais e diminuem a esquiva. Heróis "pesados" (Guerreiro, Duelista) e "leves" (Mago, Ladino, Caçadora, Clérigo) ganham bônus extra com armaduras do seu tipo. 18 armaduras de 10 a 18 de força, e cada herói começa com a sua.
- **Geleia de Goo** (cai do Goo, no lugar da gosma): efeito permanente que reforça a especialidade de cada tipo de armadura.
- **Estilhaço grande dwarven** (cai do DM-300, além dos estilhaços normais): efeito permanente; parte do dano mágico recebido vira carga de varinha ou artefato.

O app instala **ao lado** do jogo oficial (`com.mmbrosium.seshpd`), com saves próprios.

## Onde está o código novo

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/seshpd/` (Seed Finder e editor)
- Pequenas mudanças em `TitleScene`, `WndGame`, `journal/Catalog`, `journal/Bestiary` (marcadas com `seshpd`) e nos `build.gradle`.

## Gerar o APK

```bash
./gradlew android:assembleRelease
```

Precisa do arquivo `seshpd.keystore` na raiz (não fica no repositório). Senhas via `SESHPD_STORE_PASS` / `SESHPD_KEY_PASS`.

## Licença

GPLv3, igual ao jogo original. Veja `LICENSE.txt` e `README-upstream.md`.
