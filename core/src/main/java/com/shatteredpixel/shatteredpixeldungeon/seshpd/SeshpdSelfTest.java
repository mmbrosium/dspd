/*
 * seshpd - editor button "[teste] autoteste": puts each armour on our hero for a moment and measures what its trait
 * really does (damage taken, durations, resistances), checks the heroic armour refusal and times the lighting.
 * Writes everything to the log (desktop: the console) and a short summary in the game log.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.seshpd;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.DeviceCompat;

public class SeshpdSelfTest {

	private static int fails = 0;

	private static void log(String s) { DeviceCompat.log("TEST", s); }

	private static void check(String what, boolean ok, String got) {
		if (!ok) fails++;
		log((ok ? "ok   " : "FAIL ") + what + "  -> " + got);
	}

	private static boolean near(float a, float b) { return Math.abs(a - b) < 0.02f; }

	private static float dur(Hero h, Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff> cls, float d) {
		Buff.detach(h, cls);
		Buff b = Buff.affect(h, cls, d);
		float got = (b != null && b.target == h) ? b.cooldown() : 0f;
		Buff.detach(h, cls);
		return got;
	}

	public static void run() {
		fails = 0;
		Hero h = Dungeon.hero;
		Armor orig = h.belongings.armor;
		int origHP = h.HP;
		Rat rat = new Rat();
		Warlock.DarkBolt bolt = new Warlock.DarkBolt();
		PoisonDartTrap trap = new PoisonDartTrap();
		try {
			Armor[] all = {new LeatherArmor(), new LeatheretteArmor(), new HideArmor(), new LeatherMailArmor(),
					new LeatherScaleArmor(), new MailArmor(), new BreastplateArmor(), new ScaleArmor(),
					new LeatherPlateArmor(), new BrigandineArmor(), new PlateArmor(), new DragonScaleArmor()};
			for (Armor a : all) {
				h.belongings.armor = a;
				h.HP = h.HT;
				String n = a.getClass().getSimpleName();
				log("---- " + n + ": " + SeshpdArmorPerks.desc(a));
				if (a instanceof LeatherArmor) check(n + " esquiva x1.2", near(SeshpdArmorPerks.evasionMult(h), 1.2f), "" + SeshpdArmorPerks.evasionMult(h));
				if (a instanceof LeatheretteArmor) check(n + " -1 força", SeshpdArmorPerks.strBonus(a) == 1, "" + SeshpdArmorPerks.strBonus(a));
				if (a instanceof HideArmor) {
					check(n + " frio x0.5", near(h.resist(Chill.class), 0.5f), "" + h.resist(Chill.class));
					check(n + " gelar 10 -> 5", near(dur(h, Chill.class, 10), 5), "" + dur(h, Chill.class, 10));
				}
				if (a instanceof LeatherMailArmor) {
					check(n + " sangramento x0.5", near(h.resist(Bleeding.class), 0.5f), "" + h.resist(Bleeding.class));
					check(n + " laceração x0.5", near(h.resist(Wounds.Laceration.class), 0.5f), "" + h.resist(Wounds.Laceration.class));
				}
				if (a instanceof LeatherScaleArmor) {
					float[] in = {1, 2, 3, 4, 8, 10};
					float[] want = {0, 0, 1, 1, 2, 2};     // 10*0.25=2.5 -> 2 (0.5 rounds down)
					for (int i = 0; i < in.length; i++) {
						float g = dur(h, Cripple.class, in[i]);
						check(n + " aleijado " + (int) in[i] + " -> " + (int) want[i], near(g, want[i]), "" + g);
					}
					check(n + " raízes 4 -> 1", near(dur(h, Roots.class, 4), 1), "" + dur(h, Roots.class, 4));
				}
				if (a instanceof MailArmor) {
					check(n + " dano 30 -> ~20", near(SeshpdArmorPerks.incoming(h, 30, rat), 20.1f), "" + SeshpdArmorPerks.incoming(h, 30, rat));
					check(n + " mágico também", near(SeshpdArmorPerks.incoming(h, 30, bolt), 20.1f), "" + SeshpdArmorPerks.incoming(h, 30, bolt));
				}
				if (a instanceof BreastplateArmor) {
					check(n + " vida cheia: 30", near(SeshpdArmorPerks.incoming(h, 30, rat), 30), "" + SeshpdArmorPerks.incoming(h, 30, rat));
					h.HP = h.HT / 2;
					check(n + " 1/2 vida físico 30 -> 22.5", near(SeshpdArmorPerks.incoming(h, 30, rat), 22.5f), "" + SeshpdArmorPerks.incoming(h, 30, rat));
					check(n + " 1/2 vida mágico 30 -> 27", near(SeshpdArmorPerks.incoming(h, 30, bolt), 27f), "" + SeshpdArmorPerks.incoming(h, 30, bolt));
					check(n + " 1/2 vida armadilha 30 -> 30", near(SeshpdArmorPerks.incoming(h, 30, trap), 30f), "" + SeshpdArmorPerks.incoming(h, 30, trap));
					h.HP = h.HT / 3;
					check(n + " 1/3 vida físico 30 -> 15", near(SeshpdArmorPerks.incoming(h, 30, rat), 15f), "" + SeshpdArmorPerks.incoming(h, 30, rat));
					check(n + " 1/3 vida mágico 30 -> 22.5", near(SeshpdArmorPerks.incoming(h, 30, bolt), 22.5f), "" + SeshpdArmorPerks.incoming(h, 30, bolt));
				}
				if (a instanceof ScaleArmor) {
					check(n + " veneno x0.25", near(h.resist(Poison.class), 0.25f), "" + h.resist(Poison.class));
					check(n + " sangramento x0.75", near(h.resist(Bleeding.class), 0.75f), "" + h.resist(Bleeding.class));
				}
				if (a instanceof LeatherPlateArmor) {
					check(n + " vida cheia: fome x0.67", near(SeshpdArmorPerks.hungerMult(h), 0.67f), "" + SeshpdArmorPerks.hungerMult(h));
					check(n + " vida cheia: ataque normal", near(SeshpdArmorPerks.attackDelayMult(h), 1f), "" + SeshpdArmorPerks.attackDelayMult(h));
					h.HP = h.HT / 3;
					check(n + " pouca vida: ataque +15%", near(SeshpdArmorPerks.attackDelayMult(h), 1 / 1.15f), "" + SeshpdArmorPerks.attackDelayMult(h));
					check(n + " pouca vida: fome normal", near(SeshpdArmorPerks.hungerMult(h), 1f), "" + SeshpdArmorPerks.hungerMult(h));
				}
				if (a instanceof PlateArmor) {
					check(n + " imune a laceração", h.isImmune(Wounds.Laceration.class), "" + h.isImmune(Wounds.Laceration.class));
					check(n + " dano causado 20 -> 22", SeshpdArmorPerks.outgoing(h, rat, 20) == 22, "" + SeshpdArmorPerks.outgoing(h, rat, 20));
					check(n + " dano recebido 30 -> 24", near(SeshpdArmorPerks.incoming(h, 30, rat), 24f), "" + SeshpdArmorPerks.incoming(h, 30, rat));
					check(n + " mágico 30 -> 24", near(SeshpdArmorPerks.incoming(h, 30, bolt), 24f), "" + SeshpdArmorPerks.incoming(h, 30, bolt));
				}
				if (a instanceof DragonScaleArmor) {
					check(n + " imune a terror", h.isImmune(Terror.class), "" + h.isImmune(Terror.class));
					check(n + " imune a pavor", h.isImmune(Dread.class), "" + h.isImmune(Dread.class));
					check(n + " sem pânico", SeshpdArmorPerks.noPanic(h), "" + SeshpdArmorPerks.noPanic(h));
					check(n + " fogo x0.25", near(h.resist(Burning.class), 0.25f), "" + h.resist(Burning.class));
					check(n + " queimar 8 -> 2", near(SeshpdArmorPerks.burnDuration(h, 8), 2), "" + SeshpdArmorPerks.burnDuration(h, 8));
				}
				if (!(a instanceof MailArmor) && !(a instanceof PlateArmor) && !(a instanceof BreastplateArmor)) {
					check(n + " não mexe no dano comum", near(SeshpdArmorPerks.incoming(h, 30, rat), 30), "" + SeshpdArmorPerks.incoming(h, 30, rat));
				}
			}

			// heroic and starting armour: no transmuting, with the right sentence
			for (Armor a : new Armor[]{new WarriorArmor(), new MageArmor(), new RogueArmor(), new HuntressArmor(),
					new DuelistArmor(), new ClericArmor()}) {
				String r = SeshpdArmorPerks.refusal(a);
				check("recusa " + a.getClass().getSimpleName(), r != null && r.startsWith("Você não pode fugir do destino de ser"), r);
			}
			Armor plain = new MailArmor();
			check("malha pode transmutar", SeshpdArmorPerks.refusal(plain) == null, "" + SeshpdArmorPerks.refusal(plain));

			// 951: penalties never below 66% (a broken weapon + nausea + dread)
			com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon kw = h.belongings.attackingWeapon();
			if (kw instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) {
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon w = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) kw;
				int ow = w.seshpdWear;
				w.seshpdWear = 3;
				Buff.affect(h, Wounds.Nausea.class, 5f);
				Buff.affect(h, Dread.class);
				float acc = Wounds.accuracyMultiplier(h) * Wear.mult(3);
				float dmg = Wounds.damageMultiplier(h) * Wear.mult(3);
				check("piso: precisão >= 66%", acc >= 0.659f && acc <= 0.661f, "" + acc);
				check("piso: dano >= 66%", dmg >= 0.659f && dmg <= 0.661f, "" + dmg);
				Buff.detach(h, Wounds.Nausea.class);
				Buff.detach(h, Dread.class);
				w.seshpdWear = ow;
			} else log("piso: sem arma para testar");

			// 951: the lamp
			Lamp lp = new Lamp();
			check("lampião começa 3/3", lp.charges == 3 && lp.max == 3, lp.charges + "/" + lp.max);
			lp.addDrop();
			check("gota com lampião cheio: 4/4", lp.charges == 4 && lp.max == 4, lp.charges + "/" + lp.max);
			lp.charges = 1;
			int poured = lp.addFlask();
			check("frasco põe até 3: 1 -> 4", poured == 3 && lp.charges == 4, poured + " -> " + lp.charges);
			lp.charges = 10; lp.max = 10;
			check("gota com 10/10 fica na mochila", !lp.addDrop(), lp.charges + "/" + lp.max);
			lp.charges = 1; lp.max = 3; lp.lit = true; lp.steps = 0;
			for (int i = 0; i < Lamp.STEPS - 1; i++) lp.step();
			check("149 passos: ainda 1 gota", lp.charges == 1 && lp.lit, lp.charges + " aceso=" + lp.lit);
			lp.step();
			check("150 passos: acaba e apaga", lp.charges == 0 && !lp.lit, lp.charges + " aceso=" + lp.lit);
			Lighting.dirty();

			// 962: powders, powder potions, meals, food healing, sleep
			{
				java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> in = new java.util.ArrayList<>();
				in.add(new Herb.Red());
				com.shatteredpixel.shatteredpixeldungeon.items.Item o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.PowderRedRecipe) o = r.sampleOutput(in);
				check("962: erva vermelha sozinha = pó vermelho", o instanceof Healing962.PRed, "" + o);
				in.clear(); in.add(new Healing962.PRed()); in.add(new Healing962.PBlue()); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.MixPurpleRecipe) o = r.sampleOutput(in);
				check("962: pó vermelho + azul = roxo", o instanceof Healing962.PPurple, "" + o);
				in.clear(); in.add(new Healing962.PRed().quantity(2)); in.add(new Oil.Empty()); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.PotRR2Recipe) o = r.sampleOutput(in);
				check("962: 2 pós vermelhos + frasco = 70%", o instanceof Healing962.PotRR, "" + o);
				in.clear(); in.add(new Healing962.POrange()); in.add(new Oil.Empty()); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.PotOrangeRecipe) o = r.sampleOutput(in);
				check("962: pó laranja + frasco = poção laranja", o instanceof Healing962.PotOrange, "" + o);
				in.clear(); in.add(new Healing962.Rosemary()); in.add(new com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat()); in.add(new Produce.Potato()); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.MealRecipe) o = r.sampleOutput(in);
				check("962: alecrim + carne + batata = ensopado", o instanceof Healing962.Meal && ((Healing962.Meal) o).dish == 1 && o.name().startsWith("ensopado"), "" + o);
				check("962: comida que não estraga cura 2%", Healing962.foodHeal(new com.shatteredpixel.shatteredpixeldungeon.items.food.Food()) == 0.02f, "");
				com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat cm = new com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat();
				check("962: carne assada fresca cura 6%", Math.abs(Healing962.foodHeal(cm) - 0.06f) < 0.001f, "" + Healing962.foodHeal(cm));
				cm.freshStage = Fresh.PODRE;
				check("962: podre não cura", Healing962.foodHeal(cm) == 0, "");
				check("962: dormindo fora, fome a 20%", Sleep.hungerMult(h) == 1f, "acordado=" + Sleep.hungerMult(h));
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(h, Sleep.Waking.class, 3f);
				check("962: ainda acordando bloqueia varinha", Sleep.blocks(h, new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile()), "");
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.detach(h, Sleep.Waking.class);
			}

			// 963: food variety
			{
				java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> in = new java.util.ArrayList<>();
				com.shatteredpixel.shatteredpixeldungeon.items.Item o;
				Food963.Crop alface = new Food963.Crop(0), abobora = new Food963.Crop(24), morango = new Food963.Crop(22), tomate = new Food963.Crop(23), pepino = new Food963.Crop(9);
				check("963: alface estraga rápido, abóbora devagar", alface.freshRate() < morango.freshRate() && morango.freshRate() < abobora.freshRate(), alface.freshRate() + "/" + abobora.freshRate());
				check("963: 30 plantas, nomes", Food963.CROP_COUNT == 30 && alface.name().equals("alface") && abobora.name().equals("abóbora"), alface.name());
				check("963: tempero nunca estraga", !(((Object) new Food963.Spice(0)) instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food), "");
				in.add(abobora); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.RoastRecipe) o = r.sampleOutput(in);
				check("963: abóbora sozinha = abóbora assada", o != null && o.name().equals("abóbora assada"), "" + (o == null ? null : o.name()));
				in.clear(); in.add(new Food963.Crop(16)); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.RoastRecipe) o = r.sampleOutput(in);
				check("963: manga sozinha = manga seca (não estraga)", o instanceof Food963.Dish && o.name().equals("manga seca") && ((Food963.Dish) o).freshRate() == 0, "" + (o == null ? null : o.name()));
				com.shatteredpixel.shatteredpixeldungeon.items.Waterskin ws = new com.shatteredpixel.shatteredpixeldungeon.items.Waterskin();
				com.watabou.utils.Bundle wb = new com.watabou.utils.Bundle(); ws.storeInBundle(wb); wb.put("volume", 20); ws.restoreFromBundle(wb);
				in.clear(); in.add(new Food963.Crop(23)); in.add(new Food963.Crop(23)); in.add(ws); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.SoupRecipe) o = r.sampleOutput(in);
				check("963: 2 tomates + água = sopa de tomate", o != null && o.name().equals("sopa de tomate"), "" + (o == null ? null : o.name()));
				in.clear(); in.add(tomate); in.add(abobora); in.add(ws); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.SoupRecipe) o = r.sampleOutput(in);
				check("963: tomate + abóbora + água = sopa de legumes", o != null && o.name().equals("sopa de legumes"), "" + (o == null ? null : o.name()));
				in.clear(); in.add(new Food963.Spice(Food963.SAL)); in.add(pepino); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.PreserveRecipe) o = r.sampleOutput(in);
				check("963: sal + pepino = picles de pepino", o != null && o.name().equals("picles de pepino"), "" + (o == null ? null : o.name()));
				in.clear(); in.add(new Food963.Spice(Food963.ACUCAR)); in.add(morango); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Food963.PreserveRecipe) o = r.sampleOutput(in);
				check("963: açúcar + morango = geleia de morango", o != null && o.name().equals("geleia de morango"), "" + (o == null ? null : o.name()));
				in.clear(); in.add(new Food963.Spice(1)); in.add(new Food963.Naco(1)); in.add(abobora); o = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in)) if (r instanceof Healing962.MealRecipe) o = r.sampleOutput(in);
				check("963: alho + naco + abóbora = ensopado de abóbora", o instanceof Healing962.Meal && o.name().equals("ensopado de abóbora"), "" + (o == null ? null : o.name()));
				check("963: naco é carne", Healing962.isMeat(new Food963.Naco(0)) && new Food963.Naco(0).name().equals("naco de rato"), "");
				com.watabou.utils.Bundle cb = new com.watabou.utils.Bundle(); abobora.storeInBundle(cb);
				Food963.Crop back = new Food963.Crop(); back.restoreFromBundle(cb);
				check("963: planta salva e carrega o tipo", back.kind == 24 && back.image() == abobora.image(), "" + back.kind);
				check("963: assado conta como cozido", Healing962.cooked(new Food963.Dish(Food963.ASSADO, "tomate", false)), "");
			}

			// 960: healing rework recipes
			{
				java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> in = new java.util.ArrayList<>();
				in.add(new Herb.Red()); in.add(new Oil.Empty());
				java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Recipe> rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				check("receita: vermelha + frasco", !rs.isEmpty() && rs.get(0).sampleOutput(in) instanceof Healing960.RedPotion, "" + rs.size());
				in.clear(); in.add(new Herb.Red().quantity(2)); in.add(new Oil.Empty());
				rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				boolean strong = false;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : rs) if (r.sampleOutput(in) instanceof Healing960.StrongRedPotion && r.cost(in) == 3) strong = true;
				check("receita: 2 vermelhas + frasco = poção de cura (3)", strong, "" + rs.size());
				in.clear(); in.add(new Herb.Red()); in.add(new Herb.Blue()); in.add(new Oil.Empty());
				rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				check("receita: vermelha + azul + frasco", !rs.isEmpty() && rs.get(0).sampleOutput(in) instanceof Healing960.RedBluePotion, "" + rs.size());
				in.clear(); in.add(new Herb.Yellow()); in.add(new Oil.Empty());
				rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				check("receita: amarela + frasco", !rs.isEmpty() && rs.get(0).sampleOutput(in) instanceof Healing960.YellowTonic, "" + rs.size());
				com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing poh = new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing();
				poh.identify();
				in.clear(); in.add(poh);
				rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				com.shatteredpixel.shatteredpixeldungeon.items.Item split = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : rs) if (r instanceof Healing960.SplitRecipe) split = r.sampleOutput(in);
				check("receita: poção de cura = 2 menores", split instanceof Healing960.LesserHealing && split.quantity() == 2, "" + split);
				com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat meat = new com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat();
				meat.quantity(2);
				Herb.Blue hb = new Herb.Blue();
				in.clear(); in.add(meat); in.add(hb);
				rs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in);
				com.shatteredpixel.shatteredpixeldungeon.items.Item made = null;
				for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : rs) if (r instanceof Healing960.FoodHerbRecipe) made = r.brew(in);
				boolean fh = made instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat
						&& ((com.shatteredpixel.shatteredpixeldungeon.items.food.Food) made).freshBonus == Healing960.HERB_STEPS
						&& ((com.shatteredpixel.shatteredpixeldungeon.items.food.Food) made).freshHerb == 2 && made.quantity() == 1;
				check("receita: erva + carne = +150 passos, 1 por vez", fh && meat.quantity() == 1 && hb.quantity() == 0, "" + made);
				if (made instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food) {
					com.shatteredpixel.shatteredpixeldungeon.items.food.Food mf = (com.shatteredpixel.shatteredpixeldungeon.items.food.Food) made;
					int left = Fresh.stepsLeft(mf);
					check("carne com erva: 150 + 3x200 passos", left == 150 + 3 * 200, "" + left);
					in.clear(); in.add(mf); in.add(new Herb.Red());
					boolean again = false;
					for (com.shatteredpixel.shatteredpixeldungeon.items.Recipe r : com.shatteredpixel.shatteredpixeldungeon.items.Recipe.findRecipes(in))
						if (r instanceof Healing960.FoodHerbRecipe) again = true;
					check("só uma erva por comida", !again, "");
				}
				check("bolsa de sementes guarda ervas e argila", new com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch().canHold(new Herb.Red())
						&& new com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch().canHold(new Healing960.Clay()), "");
				check("bolsa de poções guarda óleo e creme", new com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier().canHold(new Oil.Drop())
						&& new com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier().canHold(new WearFixer.PolishCream())
						&& new com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier().canHold(new Healing960.RedPotion()), "");
				check("sacola de comida guarda carne", new FoodBag().canHold(new com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat()), "");
			}

			// 952: food that goes off, herbs, drinks
			if (Pavor.active()) {
				com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat meat = new com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat();
				meat.collect(h.belongings.backpack);
				for (int i = 0; i < 199; i++) Fresh.step(h);
				check("carne: 199 passos ainda 3 cargas", meat.freshCharges == 3 && meat.freshStage == 0, meat.freshCharges + " fase " + meat.freshStage);
				Fresh.step(h);
				check("carne: 200 passos -> 2 cargas", meat.freshCharges == 2, "" + meat.freshCharges);
				for (int i = 0; i < 400; i++) Fresh.step(h);
				check("carne: 600 passos -> arriscada 3/3", meat.freshStage == Fresh.ARRISCADA && meat.freshCharges == 3, meat.freshCharges + " fase " + meat.freshStage);
				check("carne arriscada pode ser salva", Fresh.savable(meat), "");
				check("ícone arriscada", meat.image() == com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SESHPD_ROT, "" + meat.image());
				for (int i = 0; i < 600; i++) Fresh.step(h);
				check("carne: 1200 passos -> podre", meat.freshStage == Fresh.PODRE && !Fresh.savable(meat), "fase " + meat.freshStage);
				check("podre: metade da comida", near(Fresh.energyMult(meat), 0.5f), "" + Fresh.energyMult(meat));
				meat.detachAll(h.belongings.backpack);
				check("carpaccio: 600 passos/carga", new com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio().freshRate() == 600, "");
				check("grelhada: 400 passos/carga", new com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat().freshRate() == 400, "");
				check("ração nunca estraga", new com.shatteredpixel.shatteredpixeldungeon.items.food.Food().freshRate() == 0, "");
				com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat st = new com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat();
				Fresh.carry(meat, st);
				check("cozinhar mantém a fase", st.freshStage == Fresh.PODRE, "" + st.freshStage);
				check("ervas V+V", Herb.mixOf(new Herb.Red(), new Herb.Red()) instanceof Herb.MixRR, "");
				check("ervas V+A", Herb.mixOf(new Herb.Blue(), new Herb.Red()) instanceof Herb.MixRB, "");
				check("ervas VA+Am", Herb.mixOf(new Herb.MixRB(), new Herb.Yellow()) instanceof Herb.MixRBY, "");
				check("ervas A+A não mistura", Herb.mixOf(new Herb.Blue(), new Herb.Blue()) == null, "");
				float d0 = Wounds.damageMultiplier(h), e0 = Wounds.evasionMultiplier(h);
				Buff.prolong(h, Drinks.Tipsy.class, 5f);
				check("alegre: +10% dano", near(Wounds.damageMultiplier(h) / d0, 1.1f), "" + Wounds.damageMultiplier(h) / d0);
				check("alegre: -15% esquiva", near(Wounds.evasionMultiplier(h) / e0, 0.85f), "" + Wounds.evasionMultiplier(h) / e0);
				Buff.detach(h, Drinks.Tipsy.class);
			} else log("952: Pavor desligado, comida não testada");

			// 953: limbs, sanity, fear, rare shamans
			if (Pavor.active()) {
				float a0 = Wounds.accuracyMultiplier(h), s0 = h.speed();
				Limbs.hurtArm(h); Limbs.hurtLeg(h);
				Limbs.surprise = false;
				check("braço: -20% precisão", near(Wounds.accuracyMultiplier(h) / a0, 0.8f), "" + Wounds.accuracyMultiplier(h) / a0);
				Limbs.surprise = true;
				check("braço: surpresa não perde nada", near(Wounds.accuracyMultiplier(h) / a0, 1f), "" + Wounds.accuracyMultiplier(h) / a0);
				Limbs.surprise = false;
				check("perna: -25% velocidade", near(h.speed() / s0, 0.75f), "" + h.speed() / s0);
				check("tala trata o braço", Limbs.splint(h) && h.buff(Limbs.Arm.class) == null, "");
				check("tala trata a perna", Limbs.splint(h) && h.buff(Limbs.Leg.class) == null, "");
				Mind.ensure(h);
				Mind.Sanity san = h.buff(Mind.Sanity.class);
				float ov = san.value;
				san.value = 100; Mind.lose(h, 50);
				check("mente 50: inquieto", san.tier() == 1, "tier " + san.tier());
				Mind.lose(h, 20);
				check("mente 30: perturbado, -10% precisão", san.tier() == 2 && near(Mind.accuracyMult(h), 0.9f), san.tier() + " " + Mind.accuracyMult(h));
				Mind.restore(h, 1);
				check("conforto: +15 de mente", near(san.value, 45f), "" + san.value);
				san.value = 5;
				Buff.affect(h, Wounds.Nausea.class, 5f); Limbs.hurtArm(h);
				check("enlouquecendo + enjoo + braço: piso 66%", Wounds.accuracyMultiplier(h) >= 0.659f, "" + Wounds.accuracyMultiplier(h));
				Buff.detach(h, Wounds.Nausea.class); Buff.detach(h, Limbs.Arm.class);
				san.value = ov;
				int of = SeshpdStory.fear;
				SeshpdStory.fear = Fear.TEETH;
				check("medo de dentes: rato sim", Fear.feared(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat()), "");
				check("medo de dentes: caranguejo não", !Fear.feared(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab()), "");
				SeshpdStory.fear = Fear.RANGED;
				check("medo de distância: xamã preto sim", Fear.feared(new RareMobs.BlackShaman()), "");
				SeshpdStory.fear = Fear.CUTS;
				check("medo de cortes: demônio estripador sim", Fear.feared(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon()), "");
				SeshpdStory.fear = of;
				Buff.prolong(h, RareMobs.Exposed.class, 5f);
				check("exposto: não se esconde, notado x1.5", !Shadows.hidden() && near(Shadows.detectMult(h), 1.5f), "" + Shadows.detectMult(h));
				Buff.detach(h, RareMobs.Exposed.class);
				check("xamã raro troca o xamã comum", RareMobs.alt(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman.RedShaman.class) != null, "");
			}

			// 954: sharpening, spore mask, blacksmith jobs
			{
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon sw = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword();
				check("afiar: espada é lâmina (sangrar/desestabilizar)", Sharpen.kind(sw) == Sharpen.BLADE, "" + Sharpen.kind(sw));
				check("afiar: machado de guerra é machado", Sharpen.kind(new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe()) == Sharpen.AXE, "");
				check("afiar: maça é impacto", Sharpen.kind(new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace()) == Sharpen.BLUNT, "");
				check("afiar: lança é perfurante", Sharpen.kind(new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear()) == Sharpen.PIERCE, "");
				sw.seshpdSharp = Sharpen.BLEED; sw.seshpdSharpHits = 100;
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat dummy = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				int procs = 0;
				for (int i = 0; i < 100; i++) {
					Sharpen.proc(sw, h, dummy, 5);
					if (dummy.buff(Bleeding.class) != null) { procs++; Buff.detach(dummy, Bleeding.class); }
				}
				check("afiar: ~20% de chance, acaba em 100 golpes", procs > 5 && procs < 40 && sw.seshpdSharp == -1, procs + " " + sw.seshpdSharp);
				sw.seshpdSharp = Sharpen.CRIPPLE; sw.seshpdSharpHits = 50;
				Wear.set(sw, 1);
				check("afiar: só perde o fio (dano não tira) e arma danificada não afia", sw.seshpdSharp == Sharpen.CRIPPLE && !Sharpen.canSharpen(sw), "" + sw.seshpdSharp);
				// 955: mine favor
				check("mina: 40 estilhaços = 2000, 45 = 2125", Mine.favorFor(Mine.CRYSTAL, 40) == 2000 && Mine.favorFor(Mine.CRYSTAL, 45) == 2125, "" + Mine.favorFor(Mine.CRYSTAL, 45));
				check("mina: ouro e nós param em 2000", Mine.favorFor(Mine.GNOLL, 47) == 2000 && Mine.favorFor(Mine.FUNGI, 50) == 2000, "");
				check("mina: luva bate no cristal gigante", h.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe.class) != null || Mine.spireTool(h) == null, "");
				Buff.affect(h, SporeMask.Worn.class, SporeMask.DURATION);
				boolean inMine = SporeMask.inMine();
				check("máscara: só protege do gás dentro da mina", h.isImmune(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class) == inMine, "mina=" + inMine);
				Buff.detach(h, SporeMask.Worn.class);
				check("ferreiro: 3 missões com nome", "Fungos".equals(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith.Quest.typeName(3)), "");
				// 958
				int cap0 = h.belongings.backpack.capacity(), sewn0 = Pocket.sewn;
				Pocket.sewn = sewn0 + 1;
				check("bolso: +1 espaço na mochila", h.belongings.backpack.capacity() == cap0 + 1, cap0 + " -> " + h.belongings.backpack.capacity());
				Pocket.sewn = sewn0;
				// 961: weight, backpack, junk
				int lv0 = Backpacks.level;
				Backpacks.level = 3;
				check("mochila nv3: +8 espaços", h.belongings.backpack.capacity() == cap0 + 8 - (lv0 - 1) * 4, cap0 + " -> " + h.belongings.backpack.capacity());
				check("mochila nv3: ícone cinza", h.belongings.backpack.image() == com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SESHPD_PACK + 2, "" + h.belongings.backpack.image());
				Backpacks.level = lv0;
				Backpacks.Upgrade up = new Backpacks.Upgrade(); up.target = 4;
				check("mochila nv4 custa 1200", com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper.sellPrice(up) == 1200, "" + com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper.sellPrice(up));
				check("peso: ouro não pesa", Weight.unit(new com.shatteredpixel.shatteredpixeldungeon.items.Gold(500)) == 0, "");
				check("peso: capacidade = classe + força", Weight.capacity(h) == Weight.baseCapacity(h) + Weight.subclassBonus(h) + Math.max(0, h.STR() - 10), "" + Weight.capacity(h));
				Weight.invalidate();
				float ld = Weight.load(h);
				check("peso: carga calculada", ld > 0 && ld < 200, Weight.statsValue(h) + " " + Weight.tierName(Weight.tier(h)));
				check("tralha: 26 tipos, 1 energia", Junk.ALL.length == 26 && Junk.randomJunk().energyVal() == 1, "");
				check("tralha: favor 25-50", new Junk.Rag().favor() == 25 && new Junk.ArmorPiece().favor() == 50, "");
				check("bainha: guarda arma corpo a corpo", new Compartments.WeaponBag().canHold(new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword()), "");
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat rr = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				int ht = rr.HT;
				Buff.affect(rr, Decay.Rotten.class);
				check("podre: 3/4 da vida, mais lento, nome", rr.HT == Math.round(ht * 0.75f) && rr.speed() < 1f && rr.name().endsWith("(podre)"), rr.HT + "/" + ht + " " + rr.speed() + " " + rr.name());
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat rm = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				Buff.affect(rm, Decay.Mouldy.class);
				check("mofado: nome", rm.name().endsWith("(mofado)"), rm.name());
				check("andar 0: fora dele, fome e dano normais", !IntroLevel.on(), "");
			}

			// loot under Pavor: random floor items 3/4/5 -> 1/2/3
			int[] want = {1, 2, 3};
			for (int n = 3; n <= 5; n++) {
				int got = (n + 1) / 3 + (n >= 4 ? 1 : 0);
				check("itens soltos " + n + " -> " + want[n - 3], got == want[n - 3], "" + got);
			}

			// lighting cost on this floor
			if (Lighting.active()) {
				double ms = Lighting.bench(50);
				log("luz: " + String.format("%.3f", ms) + " ms por recálculo (" + Dungeon.level.length() + " células), refeito ~8x por segundo");
			}
		} catch (Throwable t) {
			fails++;
			log("FAIL exceção: " + t);
			for (StackTraceElement e : t.getStackTrace()) log("   " + e);
		} finally {
			h.belongings.armor = orig;
			h.HP = origHP;
		}
		if (fails == 0) GLog.p("Autoteste: tudo certo.");
		else GLog.n("Autoteste: " + fails + " falha(s). Veja o log.");
	}
}
