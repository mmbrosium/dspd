# Roteiro: retocar ícones do seshpd no Gemini

## Por que o Gemini "esquece" e como contornar

Em edição de imagem, o Gemini não volta atrás: ele edita **a última imagem que ele mesmo gerou**. Cada pedido novo
soma um pouco de estrago ao anterior: as cores mudam, o pixel engorda, o objeto vira outro. Por isso:

1. **As regras ficam num Gem** (um "Gemini personalizado"). Assim você não precisa repetir tudo em cada conversa.
2. **Uma conversa por item.** Nada de fazer a luva e depois a bolsa no mesmo chat.
3. **No máximo 2 correções seguidas.** Se na 3ª ainda não estiver bom, abra uma conversa nova no Gem e mande de novo
   a melhor versão que saiu até ali (ou o EDITAR original).
4. **Sempre reanexe a imagem base** junto da correção. Assim ele parte dela, e não do resultado já estragado.

## As imagens do kit (pasta `icones`)

Para cada item tem três arquivos, com o número do item na frente:

- `NN_nome_EDITAR.png`: o ícone em fundo rosa. **É esta que o Gemini edita.**
- `NN_nome_ESTILO.png`: itens originais do jogo, para ele copiar o acabamento. Só serve de referência.
- `NN_nome_MAPA.png`: o ícone com zonas A1 a D4, para você apontar onde mexer. Não mande para editar.

---

## PASSO 1: criar o Gem (uma vez só)

No Gemini: menu lateral → **Gems** (ou "Explorar Gems") → **Novo Gem**.
Nome: `Pixel SPD`. Em **Instruções**, cole o texto abaixo e salve.

```text
Você é um pixel artist que retoca ícones de itens do jogo Shattered Pixel Dungeon (SPD).
Seu trabalho é RETOCAR, nunca redesenhar.

FORMATO DA IMAGEM QUE VOCÊ RECEBE E DEVOLVE
- O ícone tem 16x16 pixels e vem ampliado 32 vezes: imagem de 512x512 em que cada bloco quadrado de 32x32 é 1 pixel.
- Devolva SEMPRE no mesmo formato: 512x512, grade de 16x16 blocos perfeitamente quadrados e alinhados.
- Fundo rosa puro #FF00FF, liso, sem textura, sem sombra no chão, sem moldura.
- Proibido: anti-aliasing, degradê, borrão, ruído, brilho suave, pixels de tamanho diferente, meio-pixel.

O QUE MANTER
- O mesmo objeto, a mesma silhueta, o mesmo tamanho e a mesma posição na grade.
- A mesma paleta de cores. Pode usar tons um pouco mais claros ou escuros das cores que já existem,
  mas não invente cores novas.

ESTILO DO SPD (o que buscar)
- Luz vindo de cima à esquerda: topo e lado esquerdo mais claros, base e lado direito mais escuros.
- 3 a 4 tons por material (sombra, base, meio, brilho), no total 6 a 10 cores no ícone inteiro.
- Bordas feitas com o tom mais escuro do próprio material. NUNCA contorno preto sólido.
- Brilho em 1 a 2 pixels no máximo, no canto superior esquerdo das partes duras (metal, vidro, cristal).
- Nada de pixel solto sem vizinho (a não ser um brilho intencional).
- Detalhe só onde ajuda a entender o objeto: uma costura, uma rachadura, um reflexo.

QUANDO EU MANDAR UMA IMAGEM "ESTILO"
- É referência de acabamento dos itens originais do jogo. Copie o jeito de sombrear, não o objeto.

QUANDO EU MANDAR UMA IMAGEM "MAPA"
- Ela divide o ícone em zonas: colunas A, B, C, D (da esquerda para a direita) e linhas 1, 2, 3, 4 (de cima para baixo).
  Cada zona tem 4x4 pixels. Use só para saber onde mexer. Nunca desenhe a grade nem as letras.

SEMPRE
- Edite a imagem EDITAR mais recente que eu anexar, não uma versão antiga sua.
- Mude só o que eu pedir; o resto fica pixel por pixel igual.
- Responda só com a imagem, sem texto.
```

> Se não aparecer a opção de Gem, cole esse mesmo texto como **primeira mensagem** de cada conversa nova.

---

## PASSO 2: primeira mensagem de cada item

Abra uma conversa nova **dentro do Gem Pixel SPD**, anexe o `EDITAR` e o `ESTILO` do item e cole:

```text
Item: [NOME DO ITEM, ex.: luva mágica de couro azul com punho dourado].
Imagem 1 = EDITAR (é esta que você retoca). Imagem 2 = ESTILO (só referência de acabamento).
Dê um polimento no estilo do SPD: [O QUE MELHORAR, ex.: mais volume nos dedos, costura no punho, brilho no couro].
Mantenha silhueta, tamanho, posição, paleta e o fundo rosa #FF00FF. 512x512, blocos de 32x32.
```

Exemplos para a parte "O QUE MELHORAR":
- "mais volume: um tom mais claro no topo e um tom mais escuro na base"
- "deixar o metal mais brilhante com 1 pixel de brilho no canto"
- "o objeto está chapado, falta sombreado"
- "tirar o excesso de detalhe, ficar mais limpo"

---

## PASSO 3: correções (no máximo 2 por conversa)

Anexe **a imagem que ficou melhor até agora** (baixe e reanexe) e, se quiser apontar a zona, o `MAPA` também:

```text
Use a imagem anexada como base (não a sua anterior).
Na zona [B2 e C2]: [O QUE MUDAR, ex.: o brilho está grande demais, deixe só 1 pixel].
Todo o resto fica exatamente igual. Mesmo formato: 512x512, blocos de 32x32, fundo #FF00FF.
```

Correções rápidas que costumam funcionar:
- "Os pixels ficaram borrados/de tamanhos diferentes. Refaça na grade de 16x16 blocos exatos, sem anti-aliasing."
- "Você mudou as cores. Volte para a paleta da imagem anexada."
- "Você mudou o formato do objeto. Mantenha a silhueta da imagem anexada."
- "Tire o contorno preto. A borda é o tom mais escuro do próprio material."
- "O fundo não está liso. Fundo rosa #FF00FF puro."

---

## PASSO 4: quando ele se perder

Se ele começar a desenhar outra coisa, mudar o tamanho ou piorar a cada pedido:
**pare, abra uma conversa nova no Gem** e recomece do Passo 2 com a melhor imagem que você tiver.
Não adianta brigar na mesma conversa: ele continua partindo da versão estragada.

---

## PASSO 5: me mandar

Baixe a imagem final (pode vir em qualquer tamanho, PNG ou JPG) e me mande dizendo **o número do item**
(ex.: "84 luva"). Eu faço o resto: reduzo para 16x16, tiro o fundo rosa e o borrão, padronizo as cores,
refaço a sombra suave, e te mostro o antes e depois antes de colocar no jogo.

Se a imagem do Gemini vier muito borrada, pode passar antes no **Pixel Art Fixer** (grátis), mas não é obrigatório.
