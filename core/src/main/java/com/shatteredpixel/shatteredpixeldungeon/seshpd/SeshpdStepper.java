/*
 * seshpd - a value picker: label on top, then -max -big -1 +1 +big +max.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ui.Component;

public class SeshpdStepper extends Component {

	public interface Listener {
		void onChange(int value);
	}

	public static final int HEIGHT = 30;

	private final String name;
	private final String prefix;
	private final int min, max;
	private int value;
	private final Listener listener;

	private RenderedTextBlock label;
	private final RedButton[] buttons = new RedButton[6];

	public SeshpdStepper(String name, String prefix, int min, int max, int value, int big, Listener listener) {
		super();
		this.name = name;
		this.prefix = prefix;
		this.min = min;
		this.max = max;
		this.value = value;
		this.listener = listener;

		label = PixelScene.renderTextBlock(7);
		add(label);

		String[] texts = {"-máx", "-" + big, "-1", "+1", "+" + big, "+máx"};
		final int[] deltas = {Integer.MIN_VALUE, -big, -1, 1, big, Integer.MAX_VALUE};
		for (int i = 0; i < 6; i++) {
			final int d = deltas[i];
			buttons[i] = new RedButton(texts[i], 6) {
				@Override
				protected void onClick() {
					change(d);
				}
			};
			add(buttons[i]);
		}
		refresh();
	}

	private void change(int delta) {
		long v = (long) value + delta;
		int nv = (int) Math.max(min, Math.min(max, v));
		if (nv == value) return;
		value = nv;
		refresh();
		listener.onChange(value);
	}

	public int value() {
		return value;
	}

	private void refresh() {
		label.text(name + ": _" + prefix + value + "_  (" + prefix + min + " a " + prefix + max + ")");
		buttons[0].enable(value > min);
		buttons[1].enable(value > min);
		buttons[2].enable(value > min);
		buttons[3].enable(value < max);
		buttons[4].enable(value < max);
		buttons[5].enable(value < max);
		layout();
	}

	@Override
	protected void layout() {
		label.setPos(x + (width - label.width()) / 2f, y);
		PixelScene.align(label);
		float bw = (width - 5) / 6f;
		for (int i = 0; i < 6; i++) {
			buttons[i].setRect(x + i * (bw + 1), y + 11, bw, 18);
		}
		height = HEIGHT;
	}
}
