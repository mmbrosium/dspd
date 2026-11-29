# seshpd

Versão modificada do [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) 4.0.3, com:

- **Seed Finder dentro do jogo**: botão na tela inicial. Busca seeds que tenham os itens que você quer até um certo andar, mostra os itens de qualquer seed e começa uma partida com ela. Baseado na lógica do [shpd-seed-finder](https://github.com/alessiomarotta/shpd-seed-finder).
- **Editor dentro da partida**: no menu do jogo, "Editor seshpd". Cura, nível, vida máxima, força, ouro, energia, identificar a mochila e criar qualquer item (com nível e quantidade).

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
