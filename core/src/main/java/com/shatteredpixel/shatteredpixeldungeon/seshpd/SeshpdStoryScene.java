/*
 * seshpd - Pavor e Inanição: the three opening questions, laid out like the hero select screen.
 * Each question text is drawn from 5 variations. Each option has an icon, a name and an info button.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SeshpdStoryScene extends PixelScene {

	private static final String[][] QUESTIONS = {
			{"Quando alguém pede ajuda no meio da rua, o que você faz?",
			 "O que as pessoas que te conhecem diriam de você, se fossem sinceras?",
			 "Você acha uma bolsa cheia de moedas com o nome de outra pessoa. E agora?",
			 "Quando a vida aperta, até onde você vai para sair inteiro?",
			 "Olhando para trás, de que tipo de pessoa você se orgulha de ser?"},
			{"Por que alguém desceria de livre vontade para essa masmorra?",
			 "O que te espera lá no fundo que valha tudo isso?",
			 "Quando contarem essa história na taverna, o que vão dizer que você buscava?",
			 "Muitos desceram antes de você. Nenhum voltou. Por que você vai?",
			 "Se você só pudesse trazer uma coisa lá de baixo, o que seria?"},
			{"Antes de partir, você guardou uma lembrança no bolso. De quem era?",
			 "Nas noites ruins, o que te faz lembrar de quem você era?",
			 "Tudo que você tem cabe numa mochila. Mas uma coisa ali não tem preço. Qual?",
			 "Quando a escuridão apertar, em que você vai segurar?",
			 "Que pedaço da sua vida antiga desce com você?"},
			{"No escuro, o que você mais teme encontrar?",
			 "Qual é o som que te faz gelar por dentro?",
			 "Desde criança, um pesadelo volta sempre. O que tem nele?",
			 "Se a tocha apagar agora, o que você imagina vindo na sua direção?",
			 "Todo mundo tem um medo que não consegue explicar. Qual é o seu?"},
	};

	private int step = 0;
	private final int[] chosen = {-1, -1, -1, -1};
	private final String[] questionText = new String[4];

	private RenderedTextBlock stepLabel, question, optName, optDesc;
	private IconButton info;
	private final ArrayList<OptionButton> options = new ArrayList<>();
	private StyledButton btnNext, btnRandom, btnBack;

	@Override
	public void create() {
		super.create();
		for (int i = 0; i < 4; i++) questionText[i] = Random.element(QUESTIONS[i]);

		ColorBlock bg = new ColorBlock(Camera.main.width, Camera.main.height, 0xFF000000);
		add(bg);

		stepLabel = renderTextBlock(6);
		stepLabel.hardlight(0x999999);
		add(stepLabel);
		question = renderTextBlock(9);
		add(question);
		optName = renderTextBlock(9);
		optName.hardlight(Window.TITLE_COLOR);
		add(optName);
		optDesc = renderTextBlock(7);
		add(optDesc);
		info = new IconButton(Icons.get(Icons.INFO)) {
			@Override
			protected void onClick() {
				int c = chosen[step];
				if (c < 0) return;
				ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(optionIcon(step, c), optionName(step, c),
						optionDesc(step, c) + "\n\n_Como funciona_\n" + optionDetail(step, c)));
			}
		};
		add(info);

		btnBack = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "Voltar") {
			@Override
			protected void onClick() { onBackPressed(); }
		};
		btnBack.icon(Icons.get(Icons.LEFTARROW));
		add(btnBack);

		btnRandom = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "Ao acaso") {
			@Override
			protected void onClick() {
				chosen[step] = Random.Int(optionCount(step));
				refresh();
			}
		};
		btnRandom.icon(Icons.get(Icons.SHUFFLE));
		add(btnRandom);

		btnNext = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "") {
			@Override
			protected void onClick() { next(); }
		};
		btnNext.textColor(Window.TITLE_COLOR);
		btnNext.icon(Icons.get(Icons.ENTER));
		add(btnNext);

		build();
		fadeIn();
	}

	private int optionCount(int s) {
		return s == 0 ? 6 : s == 1 ? 3 : s == 2 ? 4 : 5;
	}

	private HeroClass cls() {
		return GamesInProgress.selectedClass == null ? HeroClass.WARRIOR : GamesInProgress.selectedClass;
	}

	String optionName(int s, int i) {
		if (s == 0) return SeshpdStory.ALIGN_NAMES[i];
		if (s == 1) return SeshpdStory.INTENT_NAMES[i];
		if (s == 3) return "Medo de " + Fear.NAMES[i].toLowerCase();
		return SeshpdStory.KEEPSAKE_CATS[i] + ": " + SeshpdStory.KEEPSAKE_NAMES[i][cls().ordinal()];
	}

	String optionDesc(int s, int i) {
		if (s == 0) return SeshpdStory.ALIGN_DESC[i];
		if (s == 1) return SeshpdStory.INTENT_DESC[i];
		if (s == 3) return Fear.DESC[i];
		return SeshpdStory.KEEPSAKE_DESC[i][cls().ordinal()];
	}

	private static final String SCALE = "O bônus começa em _0%_ e cresce com a partida: +0,6% por andar alcançado (até 15%) "
			+ "e +1%, +2%, +4% e +8% depois de cada chefe (andares 5, 10, 15 e 20). Máximo: _30%_. "
			+ "O valor atual aparece no retrato do herói (aba de estatísticas, \"Bônus atual\").";

	/** 960: the numbers behind each answer, for the (i) window */
	String optionDetail(int s, int i) {
		if (s == 0) {
			String side;
			if (i <= 1) side = "_Bom:_ lojas (andares 6, 11, 16, 21) dão 5% de desconto a mais em cada loja, até 25%. "
					+ "Em troca os inimigos te notam mais cedo (sua furtividade cai 20%).";
			else if (i <= 3) side = "_Neutro:_ nenhum efeito colateral. Lojas e inimigos te tratam normalmente.";
			else side = "_Mau:_ lojas cobram 2% a mais em cada loja, até 10%. Em troca os inimigos acertam 10% menos em você.";
			String stat = new String[]{"Esquiva multiplicada pelo bônus.", "Velocidade da regeneração de vida multiplicada pelo bônus.",
					"Defesa (bloqueio da armadura) multiplicada pelo bônus.", "Vida máxima multiplicada pelo bônus.",
					"Todo dano que você causa multiplicado pelo bônus.", "Dano de ataques surpresa (inimigo dormindo ou sem te ver) multiplicado pelo bônus."}[i];
			return stat + "\n\n" + SCALE + "\n\n" + side;
		}
		if (s == 1) {
			if (i == 0) return "Ouro encontrado multiplicado pelo bônus. Também melhora a sorte ao vasculhar barris, caixas e estantes.\n\n" + SCALE;
			if (i == 1) return "Dano multiplicado pelo bônus inteiro; defesa e esquiva pela metade dele (até 15%).\n\n" + SCALE;
			return "Armas, armaduras e anéis se identificam 25% mais rápido desde o começo, e mais o bônus da partida (até 55%).\n\n" + SCALE;
		}
		if (s == 2) {
			return "A lembrança não ocupa espaço: é uma parte da história do herói, e o efeito acima vale a partida inteira, "
					+ "desde o primeiro turno. Ela aparece no retrato do herói (aba de estatísticas). "
					+ "Cada classe tem uma lembrança diferente em cada categoria.";
		}
		return "Na primeira vez que você vê cada inimigo desse tipo, a mente cai _" + (i == 3 ? "2" : "3") + " pontos_. "
				+ "Ficar ao lado dele tira um pouco por turno. Com a mente baixa podem vir sussurros, pavor e alucinações.\n\n"
				+ "Depois de matar _5_ de um mesmo tipo, você perde o medo dele.\n\n"
				+ "A mente volta na luz e com o lampião aceso, e muito mais rápido no quarto seguro.";
	}

	Image optionIcon(int s, int i) {
		if (s == 0) {
			int[] icons = {BuffIndicator.MARK, BuffIndicator.HEALING, BuffIndicator.ARMOR, BuffIndicator.HEART,
					BuffIndicator.WEAPON, BuffIndicator.PREPARATION};
			BuffIcon b = new BuffIcon(icons[i], true);
			if (i == 0) b.hardlight(0.3f, 0.6f, 1f);
			return b;
		}
		if (s == 1) {
			int[] items = {ItemSpriteSheet.GOLD, ItemSpriteSheet.CROWN, ItemSpriteSheet.GUIDE_PAGE};
			return new ItemSprite(items[i]);
		}
		if (s == 3) {   // 953: a monster for each fear
			com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite m;
			switch (i) {
				case 0: default: m = new com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite(); break;
				case 1: m = new com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite(); break;
				case 2: m = new com.shatteredpixel.shatteredpixeldungeon.sprites.ShamanSprite.Red(); break;
				case 3: m = new com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite(); break;
				case 4: m = new com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite(); break;
			}
			return m;
		}
		return new ItemSprite(ItemSpriteSheet.KEEPSAKE + i * 6 + cls().ordinal());
	}

	private void build() {
		for (OptionButton b : options) { b.killAndErase(); b.destroy(); }
		options.clear();
		for (int i = 0; i < optionCount(step); i++) {
			OptionButton b = new OptionButton(i);
			add(b);
			options.add(b);
		}
		refresh();
	}

	private void refresh() {
		stepLabel.text("Pergunta " + (step + 1) + " de 4   (" + new String[]{"alinhamento", "intenção", "lembrança antiga", "medo"}[step] + ")");
		question.text(questionText[step], Math.min(Camera.main.width - 20, 200));
		int c = chosen[step];
		optName.text(c < 0 ? "Escolha uma resposta" : optionName(step, c));
		optName.hardlight(c < 0 ? 0x999999 : Window.TITLE_COLOR);
		info.visible = info.active = c >= 0;
		optDesc.text(c < 0 ? " " : optionDesc(step, c));
		optDesc.visible = c >= 0;   //960: the previous question's text no longer stays on screen
		btnNext.text(step == 3 ? "Começar" : "Próximo");
		btnNext.enable(c >= 0);
		for (OptionButton b : options) b.selected(b.index == c);
		layout();
	}

	private void layout() {
		float w = Camera.main.width, h = Camera.main.height;
		float cx = w / 2f;

		stepLabel.setPos(cx - stepLabel.width() / 2f, 16);
		align(stepLabel);
		question.setPos(cx - question.width() / 2f, stepLabel.bottom() + 8);
		align(question);

		int cols = optionCount(step) == 4 ? 2 : 3;
		float size = 40, gap = 6;
		float gridW = cols * size + (cols - 1) * gap;
		float top = question.bottom() + 16;
		for (OptionButton b : options) {
			int col = b.index % cols, row = b.index / cols;
			if (step == 0) { col = b.index / 2; row = b.index % 2; }   //960: columns = good, neutral, evil
			b.setRect(cx - gridW / 2f + col * (size + gap), top + row * (size + gap), size, size);
		}
		int rows = (optionCount(step) + cols - 1) / cols;
		float after = top + rows * (size + gap) + 6;

		optName.maxWidth((int) (w - 40));
		optName.setPos(cx - optName.width() / 2f - (info.visible ? 8 : 0), after);
		align(optName);
		info.setRect(optName.right() + 2, optName.top() - 3, 16, 16);
		optDesc.maxWidth((int) Math.min(w - 30, 200));
		optDesc.setPos(cx - optDesc.width() / 2f, optName.bottom() + 8);
		align(optDesc);

		float by = h - 48;   //960: higher, away from the phone's own buttons
		//959: three equal buttons that never overlap, whatever the screen width
		float bw = (w - 16 - 4) / 3f;
		btnBack.setRect(8, by, bw, 21);
		btnRandom.setRect(8 + bw + 2, by, bw, 21);
		btnNext.setRect(8 + 2 * (bw + 2), by, bw, 21);
	}

	private void next() {
		if (chosen[step] < 0) return;
		if (step < 3) {
			step++;
			build();
			return;
		}
		SeshpdStory.pendingAlign = chosen[0];
		SeshpdStory.pendingIntent = chosen[1];
		SeshpdStory.pendingKeepsake = chosen[2];
		SeshpdStory.pendingFear = chosen[3];
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class);
	}

	@Override
	protected void onBackPressed() {
		if (step > 0) {
			step--;
			build();
		} else {
			ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class);
		}
	}

	private class OptionButton extends StyledButton {
		final int index;
		private ColorBlock frame;

		OptionButton(int index) {
			super(Chrome.Type.GREY_BUTTON_TR, "");
			this.index = index;
			icon(optionIcon(step, index));
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			frame = new ColorBlock(1, 1, 0x00000000);
			add(frame);
		}

		void selected(boolean on) {
			bg.brightness(on ? 1.3f : 0.7f);
			if (icon != null) icon.alpha(on ? 1f : 0.6f);
		}

		@Override
		protected void layout() {
			super.layout();
			if (icon != null) {
				icon.scale.set(2f);
				icon.x = x + (width - icon.width()) / 2f;
				icon.y = y + (height - icon.height()) / 2f;
				PixelScene.align(icon);
			}
		}

		@Override
		protected void onClick() {
			chosen[step] = index;
			refresh();
		}
	}
}
