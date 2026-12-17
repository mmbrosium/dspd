/*
 * seshpd - quick list of the PC keys (reads the current key bindings, so custom keys show up too).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;

import java.util.ArrayList;

public class WndControls extends WndTitledMessage {

	public WndControls() {
		super(Icons.KEYBOARD.get(), "Comandos do teclado", text());
	}

	private static String keys(GameAction a) {
		ArrayList<Integer> ks = KeyBindings.getKeyboardKeysForAction(a);
		if (ks.isEmpty()) return "(sem tecla)";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < ks.size(); i++) {
			if (i > 0) sb.append(" / ");
			sb.append(KeyBindings.getKeyName(ks.get(i)));
		}
		return sb.toString();
	}

	private static String line(String what, GameAction a) {
		return "_" + keys(a) + "_  " + what + "\n";
	}

	private static String text() {
		return "Clique do mouse: andar, atacar, abrir portas, usar.\n"
				+ "Clique direito: examinar o que está embaixo do mouse.\n\n"
				+ line("andar para cima", SPDAction.N)
				+ "_" + keys(SPDAction.W) + " " + keys(SPDAction.S) + " " + keys(SPDAction.E) + "_  andar para esquerda, baixo, direita\n"
				+ line("interagir: pegar item do chão (ou esperar 1 turno)", SPDAction.WAIT_OR_PICKUP)
				+ line("explorar: procurar segredos / examinar", SPDAction.EXAMINE)
				+ line("descansar até curar", SPDAction.REST)
				+ line("mochila", SPDAction.INVENTORY)
				+ line("atacar o inimigo mais perto", SPDAction.TAG_ATTACK)
				+ line("pegar o item mais perto", SPDAction.TAG_LOOT)
				+ line("ação rápida (botão da direita)", SPDAction.TAG_ACTION)
				+ line("trocar de alvo", SPDAction.CYCLE)
				+ line("informações do herói", SPDAction.HERO_INFO)
				+ line("diário", SPDAction.JOURNAL)
				+ line("aproximar / afastar", SPDAction.ZOOM_IN)
				+ "_1-6_  itens rápidos (quickslots)\n"
				+ line("menu de trapaças (se a partida tiver trapaças)", SPDAction.DSPD_EDITOR)
				+ line("voltar / fechar janela / menu", SPDAction.BACK)
				+ "\nPara mudar as teclas: Ajustes > Teclado.";
	}
}
