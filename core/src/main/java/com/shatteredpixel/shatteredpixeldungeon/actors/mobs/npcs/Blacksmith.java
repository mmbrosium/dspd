/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBlacksmith;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class Blacksmith extends NPC {
	
	{
		spriteClass = BlacksmithSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public Notes.Landmark landmark() {
		return (!Quest.completed() || Quest.rewardsAvailable()) ? Notes.Landmark.TROLL : null;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		} else if (!Quest.rewardsAvailable() && Quest.completed()){
			Notes.remove( landmark() );
		}
		return super.act();
	}
	
	//seshpd: danificado - the blacksmith cleans worn weapons and armour for gold, whatever the state of his quest
	@Override
	public boolean interact(Char c) {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) return seshpdInteract(c); //966 vanilla gate
		//951: the blacksmith has a flask of lamp oil to spare, once
		if (c == Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active() && !Quest.seshpdOilGiven) {
			Quest.seshpdOilGiven = true;
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Oil.Flask f = new com.shatteredpixel.shatteredpixeldungeon.seshpd.Oil.Flask();
			if (!f.collect()) Dungeon.level.drop(f, Dungeon.hero.pos).sprite.drop();
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p("\"Toma, sobrou um frasco de óleo da forja. Aqui embaixo, sem luz, você não dura.\"");
		}
		//956: four menus - Conversar, Missões, Manutenção, Forja. Everything costs favor.
		if (c == Dungeon.hero) {
			sprite.turnTo( pos, c.pos );
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
							new BlacksmithSprite(), "Ferreiro",
							"\"Fala. Que que vai ser?\"\n\nFavor guardado: _" + Quest.favor + "_. Tudo aqui custa favor.",
							"Conversar", "Missões", "Manutenção", "Forja", "Tralha") {
						@Override
						protected void onSelect(int index) {
							switch (index) {
								case 0: seshpdTalk(); break;
								case 1: seshpdMissions(); break;
								case 2: seshpdMaintenance(); break;
								case 3: seshpdForge(); break;
								case 4: seshpdJunk(); break;
							}
						}
					});
				}
			});
			return true;
		}
		return seshpdInteract(c);
	}

	//956: combat tips and small talk
	private static final String[] SESHPD_TALK = {
			"\"Arma de lâmina corta e faz sangrar. Machado também, e ainda aleija. Martelo deixa o bicho tonto.\"",
			"\"Briga em corredor. Em sala aberta eles te cercam, num corredor vem um de cada vez.\"",
			"\"Bicho que atira, você encosta nele. Bicho que bate forte, você mantém longe e joga coisa.\"",
			"\"Arma suja perde o corte. Traz aqui que eu limpo, mas custa favor.\"",
			"\"Armadura pesada protege, mas cansa. Se você vive correndo, vai de couro.\"",
			"\"Descansa antes de abrir porta nova. Lutar meio morto é pedir pra morrer.\"",
			"\"Sem luz aqui embaixo você não vê o que te morde. Cuida do óleo do lampião.\"",
			"\"Os gnolls da mina são burros, mas vêm em bando. O gigante comanda as pedras: não fica parado embaixo do teto.\"",
			"\"O cristal gigante não morre, ele quebra. Bate até rachar e corre dos cacos.\"",
			"\"O cogumelo lá do fundo solta gás sem parar. Máscara antes de chegar perto, não depois.\"",
			"\"Ataque surpresa dói o dobro. Bicho dormindo é bicho que você escolhe quando acordar.\"",
			"\"Eu já fui aventureiro. Aí uma pedra caiu no meu joelho. Agora eu bato ferro.\""
	};

	private void seshpdTalk() {
		tell(com.watabou.utils.Random.element(SESHPD_TALK));
	}

	private void seshpdMissions() {
		if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.on() || !Quest.given) {
			seshpdInteract(Dungeon.hero);
			return;
		}
		final int pending = com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.pending(Dungeon.hero);
		final java.util.ArrayList<String> opts = new java.util.ArrayList<>();
		opts.add("Progresso");
		if (pending > 0) opts.add("Entregar (+" + pending + " favor)");
		opts.add("Voltar");
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
				new BlacksmithSprite(), "Missões",
				"\"Três andares lá embaixo, um serviço em cada. Trouxe alguma coisa?\"", opts.toArray(new String[0])) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) tell(com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.progress());
				else if (index == 1 && pending > 0) com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.deliver(Dungeon.hero);
				else interact(Dungeon.hero);
			}
		});
	}

	private void seshpdMaintenance() {
		final boolean dirty = !com.shatteredpixel.shatteredpixeldungeon.seshpd.Wear.damaged(Dungeon.hero).isEmpty();
		final int cleanCost = com.shatteredpixel.shatteredpixeldungeon.seshpd.Wear.cleanFavor(Dungeon.hero);
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
				new BlacksmithSprite(), "Manutenção",
				"\"Limpo o que tá sujo e afio o que tá limpo.\"\n\nFavor guardado: _" + Quest.favor + "_.",
				dirty ? "Limpar tudo (" + cleanCost + " favor)" : "Limpar (nada sujo)",
				"Afiar arma (" + com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.SHARPEN_COST + " favor)",
				"Voltar") {
			@Override
			protected boolean enabled(int index) {
				return index != 0 || dirty;
			}
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					if (!com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.spend(cleanCost)) return;
					for (Item it : com.shatteredpixel.shatteredpixeldungeon.seshpd.Wear.damaged(Dungeon.hero)) {
						com.shatteredpixel.shatteredpixeldungeon.seshpd.Wear.set(it, 0);
					}
					Item.updateQuickslot();
					GLog.p("O ferreiro raspa, lixa e afia. Seu equipamento volta a ser como era.");
				} else if (index == 1) {
					com.shatteredpixel.shatteredpixeldungeon.seshpd.Sharpen.offer(Dungeon.hero);
				} else if (index == 2) {
					interact(Dungeon.hero);
				}
			}
		});
	}

	//961: junk for favor
	private void seshpdJunk() {
		final com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h = Dungeon.hero;
		final int total = com.shatteredpixel.shatteredpixeldungeon.seshpd.Junk.totalFavor(h);
		if (total == 0) {
			tell("\"Tralha? Pano velho, lâmina quebrada, prego torto... Eu derreto, desmancho e reaproveito. Traz que eu pago em favor.\"");
			return;
		}
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
				new BlacksmithSprite(), "Tralha",
				"\"Deixa eu ver o que você arrastou até aqui.\"\n\nA tralha que você carrega vale _" + total + " de favor_. Favor guardado: _" + Quest.favor + "_.",
				"Entregar toda a tralha (+" + total + ")", "Escolher", "Voltar") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) com.shatteredpixel.shatteredpixeldungeon.seshpd.Junk.giveAll(h);
				else if (index == 1) com.shatteredpixel.shatteredpixeldungeon.seshpd.Junk.choose(h);
				else interact(h);
			}
		});
	}

	private void seshpdForge() {
		if (Quest.smithRewards != null && Quest.smiths > 0){
			GameScene.show( new WndBlacksmith.WndSmith( Blacksmith.this, Dungeon.hero ) );
		} else if (Quest.rewardsAvailable()) {
			GameScene.show(new WndBlacksmith(Blacksmith.this, Dungeon.hero));
		} else {
			tell("\"Forja não trabalha de graça. Desce na mina e me traz serviço, aí a gente conversa.\"");
		}
	}

	private boolean seshpdInteract(Char c) {
		
		sprite.turnTo( pos, c.pos );

		if (c != Dungeon.hero){
			return true;
		}
		
		//955: elevator mode: intro hands over the three tools; later talks show progress
		if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.on()) {
			if (!Quest.given) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show(new WndQuest(Blacksmith.this, com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.intro()) {
							@Override
							public void hide() {
								super.hide();
								if (Quest.given) return;
								Quest.given = true;
								Quest.started = true;
								Quest.completed = false;
								com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.giveTools(Dungeon.hero);
							}
						});
					}
				});
			} else {
				tell(com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.progress());
			}
			return true;
		}

		if (!Quest.given) {

			String msg1 = "";
			String msg2 = "";

			switch (Dungeon.hero.heroClass){
				case WARRIOR:   msg1 += Messages.get(Blacksmith.this, "intro_quest_warrior"); break;
				case MAGE:      msg1 += Messages.get(Blacksmith.this, "intro_quest_mage"); break;
				case ROGUE:     msg1 += Messages.get(Blacksmith.this, "intro_quest_rogue"); break;
				case HUNTRESS:  msg1 += Messages.get(Blacksmith.this, "intro_quest_huntress"); break;
				case DUELIST:   msg1 += Messages.get(Blacksmith.this, "intro_quest_duelist"); break;
				case CLERIC:    msg1 += Messages.get(Blacksmith.this, "intro_quest_cleric"); break;
			}

			msg1 += "\n\n" + Messages.get(Blacksmith.this, "intro_quest_start");

			switch (Quest.type){
				case Quest.CRYSTAL: msg2 += Messages.get(Blacksmith.this, "intro_quest_crystal"); break;
				case Quest.GNOLL:   msg2 += Messages.get(Blacksmith.this, "intro_quest_gnoll"); break;
				case Quest.FUNGI:   msg2 += "Cuidado: a mina tomou fungo. As _sentinelas de cogumelo_ atiram veneno em quem elas veem, mas não andam. Fique fora da vista delas.\n\n"
						+ "No fundo tem um _cogumelo gigante_ que solta esporos quando você chega perto: tóxico, tóxico, corrosivo, sem parar. "
						+ "Os mineiros deixaram _duas máscaras de esporos_ lá embaixo. Cada uma segura 300 turnos, e só funciona lá dentro.\n\n"
						+ "Pago a mais se você derrubar o cogumelo gigante."; break;
			}

			final String msg1Final = msg1;
			final String msg2Final = msg2;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(Blacksmith.this, msg1Final) {
						@Override
						public void hide() {
							super.hide();

							Quest.given = true;
							Quest.completed = false;
							Item pick = Quest.pickaxe != null ? Quest.pickaxe : new Pickaxe();
							if (pick.doPickUp( Dungeon.hero )) {
								GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", pick.name()) ));
							} else {
								Dungeon.level.drop( pick, Dungeon.hero.pos ).sprite.drop();
							}
							Quest.pickaxe = null;

							if (msg2Final != ""){
								GameScene.show(new WndQuest(Blacksmith.this, msg2Final));
							}

						}
					} );
				}
			});
			
		} else if (!Quest.completed) {

			String msg = Messages.get(this, "reminder") + "\n\n";
			switch (Quest.type){
				case Quest.CRYSTAL: msg += Messages.get(Blacksmith.this, "reminder_crystal"); break;
				case Quest.GNOLL:   msg += Messages.get(Blacksmith.this, "reminder_gnoll"); break;
				case Quest.FUNGI:   msg += Messages.get(Blacksmith.this, "reminder_fungi"); break;
			}
			tell(msg);

		} else if (Quest.rewardsAvailable()) {

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//in case game was closed during smith reward selection
					if (Quest.smithRewards != null && Quest.smiths > 0){
						GameScene.show( new WndBlacksmith.WndSmith( Blacksmith.this, Dungeon.hero ) );
					} else {
						GameScene.show(new WndBlacksmith(Blacksmith.this, Dungeon.hero));
					}
				}
			});

		} else {
			
			tell( Messages.get(this, "get_lost") );
			
		}

		return true;
	}
	
	private void tell( String text ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndQuest( Blacksmith.this, text ) );
			}
		});
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}
	
	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	public static class Quest {

		private static int type = 0;
		public static final int CRYSTAL = 1;
		public static final int GNOLL = 2;
		public static final int FUNGI = 3; //seshpd 954: playable (spore gas + masks)

		//quest state information
		private static boolean spawned;
		private static boolean given;
		private static boolean started;
		private static boolean bossBeaten;
		private static boolean completed;

		//reward tracking. Stores remaining favor, the pickaxe, and how many of each reward has been chosen
		public static int favor;
		public static boolean seshpdChosenFlag = false; //954
		public static Item pickaxe;
		public static boolean freePickaxe;
		public static int reforges;
		public static int hardens;
		public static int upgrades;
		public static int smiths;

		//pre-generate these so they are consistent between seeds
		public static ArrayList<Item> smithRewards;
		public static Weapon.Enchantment smithEnchant;
		public static Armor.Glyph smithGlyph;
		
		public static void reset() {
			seshpdOilGiven = false;
			seshpdChosenFlag = false;
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.reset();
			type        = 0;

			spawned		= false;
			given		= false;
			started     = false;
			bossBeaten  = false;
			completed	= false;

			favor       = 0;
			pickaxe     = new Pickaxe().identify(false);
			freePickaxe = false;
			reforges    = 0;
			hardens     = 0;
			upgrades    = 0;
			smiths      = 0;

			smithRewards = null;
			smithEnchant = null;
			smithGlyph = null;
		}
		
		private static final String NODE	= "blacksmith";

		private static final String TYPE    	= "type";
		private static final String ALTERNATIVE	= "alternative";

		private static final String SPAWNED		= "spawned";
		private static final String GIVEN		= "given";
		private static final String STARTED		= "started";
		private static final String BOSS_BEATEN	= "boss_beaten";
		private static final String COMPLETED	= "completed";

		private static final String FAVOR	    = "favor";
		private static final String SESHPD_OIL  = "seshpd_oil";
		/** 951: the spare oil flask was given */
		public static boolean seshpdOilGiven = false;
		private static final String PICKAXE	    = "pickaxe";
		private static final String FREE_PICKAXE= "free_pickaxe";
		private static final String REFORGES	= "reforges";
		private static final String HARDENS	    = "hardens";
		private static final String UPGRADES	= "upgrades";
		private static final String SMITHS	    = "smiths";
		private static final String SMITH_REWARDS = "smith_rewards";
		private static final String ENCHANT		= "enchant";
		private static final String GLYPH		= "glyph";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			node.put( SESHPD_OIL, seshpdOilGiven );
			node.put( "seshpd_chosen", seshpdChosenFlag );
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.store(node);
			
			if (spawned) {
				node.put( TYPE, type );

				node.put( GIVEN, given );
				node.put( STARTED, started );
				node.put( BOSS_BEATEN, bossBeaten );
				node.put( COMPLETED, completed );

				node.put( FAVOR, favor );
				if (pickaxe != null) node.put( PICKAXE, pickaxe );
				node.put( FREE_PICKAXE, freePickaxe );
				node.put( REFORGES, reforges );
				node.put( HARDENS, hardens );
				node.put( UPGRADES, upgrades );
				node.put( SMITHS, smiths );

				if (smithRewards != null) {
					node.put( SMITH_REWARDS, smithRewards );
					if (smithEnchant != null) {
						node.put(ENCHANT, smithEnchant);
						node.put(GLYPH, smithGlyph);
					}
				}
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );
			seshpdOilGiven = !node.isNull() && node.getBoolean( SESHPD_OIL );
			seshpdChosenFlag = !node.isNull() && node.getBoolean( "seshpd_chosen" );
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.restore(node);
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				type = node.getInt(TYPE);

				given = node.getBoolean( GIVEN );
				started = node.getBoolean( STARTED );
				bossBeaten = node.getBoolean( BOSS_BEATEN );
				completed = node.getBoolean( COMPLETED );

				favor = node.getInt( FAVOR );
				if (node.contains(PICKAXE)) {
					pickaxe = (Item) node.get(PICKAXE);
				} else {
					pickaxe = null;
				}
				if (node.contains(FREE_PICKAXE)){
					freePickaxe = node.getBoolean(FREE_PICKAXE);
				}
				reforges = node.getInt( REFORGES );
				hardens = node.getInt( HARDENS );
				upgrades = node.getInt( UPGRADES );
				smiths = node.getInt( SMITHS );

				if (node.contains( SMITH_REWARDS )){
					smithRewards = new ArrayList<>((Collection<Item>) ((Collection<?>) node.getCollection( SMITH_REWARDS )));
					if (node.contains(ENCHANT)) {
						smithEnchant = (Weapon.Enchantment) node.get(ENCHANT);
						smithGlyph   = (Armor.Glyph) node.get(GLYPH);
					}
				} else {
					smithRewards = null;
				}

			} else {
				reset();
			}
			//seshpd 955: a quest not handed out yet switches to the elevator mine
			if (spawned && !given && com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.elevator = true; //966 vanilla gate
		}
		
		public static ArrayList<Room> spawn( ArrayList<Room> rooms ) {
			if (!spawned && Dungeon.depth > 11 && Random.Int( 15 - Dungeon.depth ) == 0) {
				
				rooms.add(new BlacksmithRoom());
				spawned = true;

				//seshpd 955: elevator mine with all three jobs (type kept for old code paths)
				if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Pavor.active()) { //966 vanilla gate
				type = Random.IntRange(1, 3);
				com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.elevator = true;
				} else { //966 vanilla gate
				//Currently cannot roll the fungi quest, as it is not fully implemented
				type = Random.IntRange(1, 2); //966 vanilla gate
				} //966 vanilla gate
				
				given = false;
				generateRewards( true );
				
			}
			return rooms;
		}

		public static void generateRewards( boolean useDecks ){
			smithRewards = new ArrayList<>();
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			ArrayList<Item> toUndo = new ArrayList<>();
			while (smithRewards.get(0).getClass() == smithRewards.get(1).getClass()) {
				if (useDecks)   toUndo.add(smithRewards.get(1));
				smithRewards.remove(1);
				smithRewards.add(Generator.randomWeapon(3, useDecks));
			}
			for (Item i : toUndo){
				Generator.undoDrop(i);
			}
			smithRewards.add(Generator.randomMissile(3, useDecks));
			smithRewards.add(Generator.randomArmor(3));

			//30%:+0, 45%:+1, 20%:+2, 5%:+3
			int rewardLevel;
			float itemLevelRoll = Random.Float();
			if (itemLevelRoll < 0.3f){
				rewardLevel = 0;
			} else if (itemLevelRoll < 0.75f){
				rewardLevel = 1;
			} else if (itemLevelRoll < 0.95f){
				rewardLevel = 2;
			} else {
				rewardLevel = 3;
			}

			for (Item i : smithRewards){
				i.level(rewardLevel);
				if (i instanceof Weapon) {
					((Weapon) i).enchant(null);
				} else if (i instanceof Armor){
					((Armor) i).inscribe(null);
				}
				i.cursed = false;
			}

			// 30% base chance to be enchanted, stored separately so status isn't revealed early
			//we generate first so that the outcome doesn't affect the number of RNG rolls
			smithEnchant = Weapon.Enchantment.random();
			smithGlyph = Armor.Glyph.random();

			float enchantRoll = Random.Float();
			if (enchantRoll > 0.3f * ParchmentScrap.enchantChanceMultiplier()){
				smithEnchant = null;
				smithGlyph = null;
			}

		}

		/** seshpd 955: editor test - start the elevator quest right here */
		public static void seshpdTestGive(){
			spawned = given = started = true;
			completed = false;
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.elevator = true;
		}

		public static String typeName(int t){
			switch (t){
				case CRYSTAL: return "Cristais";
				case GNOLL:   return "Gnolls";
				case FUNGI:   return "Fungos";
				default:      return "?";
			}
		}

		public static int Type(){
			//seshpd 955: in the elevator mine, each floor is its own job
			if (com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.on() && Dungeon.branch >= 1 && Dungeon.branch <= 3 && Dungeon.depth >= 11 && Dungeon.depth <= 14) return Dungeon.branch;
			return type;
		}

		public static boolean given(){
			return given;
		}

		public static boolean started(){
			return started;
		}

		public static void start(){
			started = true;
		}

		public static boolean beatBoss(){
			com.shatteredpixel.shatteredpixeldungeon.seshpd.Mine.bossBeaten(); //seshpd 955
			return bossBeaten = true;
		}

		public static boolean bossBeaten(){
			return bossBeaten;
		}

		public static boolean completed(){
			return given && completed;
		}

		public static void complete(){
			completed = true;

			favor = 0;
			DarkGold gold = Dungeon.hero.belongings.getItem(DarkGold.class);
			if (gold != null){
				favor += Math.min(2000, gold.quantity()*50);
				gold.detachAll(Dungeon.hero.belongings.backpack);
			}

			Pickaxe pick = Dungeon.hero.belongings.getItem(Pickaxe.class);
			if (pick.isEquipped(Dungeon.hero)) {
				boolean wasCursed = pick.cursed;
				pick.cursed = false; //so that it can always be removed
				pick.doUnequip(Dungeon.hero, false);
				pick.cursed = wasCursed;
			}
			pick.detach(Dungeon.hero.belongings.backpack);
			Quest.pickaxe = pick;

			if (bossBeaten) favor += 1000;

			Statistics.questScores[2] += favor;

			if (favor >= 2500){
				freePickaxe = true;
			}
		}

		public static boolean rewardsAvailable(){
			return favor > 0
					|| (Quest.smithRewards != null && Quest.smiths > 0)
					|| (pickaxe != null && freePickaxe);
		}

	}
}
