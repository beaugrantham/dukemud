// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): fight.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: fight.c                                       Part of CircleMUD *
// *  Usage: Combat system                                                   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.Handler.*;
import static com.dukemud.Constants.*;
import static com.dukemud.Screen.*;
import static com.dukemud.Spells.*;

/** Port of fight.c: combat system. */
public final class Fight {
	private Fight() {}

	/* Structures */
	public static CharData combatList = null;	/* head of l-list of fighting chars */
	public static CharData nextCombatList = null;

	/* Weapon attack texts */
	public static final AttackHitType[] attackHitText = {
		new AttackHitType("hit", "hits"),		/* 0 */
		new AttackHitType("sting", "stings"),
		new AttackHitType("whip", "whips"),
		new AttackHitType("slash", "slashes"),
		new AttackHitType("bite", "bites"),
		new AttackHitType("bludgeon", "bludgeons"),	/* 5 */
		new AttackHitType("crush", "crushes"),
		new AttackHitType("pound", "pounds"),
		new AttackHitType("claw", "claws"),
		new AttackHitType("maul", "mauls"),
		new AttackHitType("thrash", "thrashes"),	/* 10 */
		new AttackHitType("pierce", "pierces"),
		new AttackHitType("blast", "blasts"),
		new AttackHitType("punch", "punches"),
		new AttackHitType("stab", "stabs")
	};

	private static boolean IS_WEAPON(int type) { return ((type) >= TYPE_HIT) && ((type) < TYPE_SUFFERING); }

	/* The Fight related routines */

	public static void appear(CharData ch) {
		if (affectedBySpell(ch, SPELL_INVISIBLE))
			affectFromChar(ch, SPELL_INVISIBLE);

		ch.removeAffectFlag(AffectFlag.INVISIBLE, AffectFlag.HIDE);

		if (GET_LEVEL(ch) < LVL_IMMORT)
			Comm.act("$n slowly fades into existence.", FALSE, ch, null, null, Comm.TO_ROOM);
		else
			Comm.act("You feel a strange presence as $n appears, seemingly from nowhere.",
					FALSE, ch, null, null, Comm.TO_ROOM);
	}

	public static int computeArmorClass(CharData ch) {
		int armorclass = GET_AC(ch);

		if (ch.isAwake())
			armorclass += dexApp[GET_DEX(ch)].defensive * 10;

		return MAX(-100, armorclass);      /* -100 is lowest */
	}

	public static void freeMessagesType(MsgType msg) {
		/* Garbage collected. */
		msg.attackerMsg = null;
		msg.victimMsg = null;
		msg.roomMsg = null;
	}

	public static void freeMessages() {
		int i;

		for (i = 0; i < MAX_MESSAGES; i++)
			while (Db.fightMessages[i] != null && Db.fightMessages[i].msg != null) {
				MessageType former = Db.fightMessages[i].msg;

				freeMessagesType(former.dieMsg);
				freeMessagesType(former.missMsg);
				freeMessagesType(former.hitMsg);
				freeMessagesType(former.godMsg);

				Db.fightMessages[i].msg = Db.fightMessages[i].msg.next;
			}
	}

	public static void loadMessages() {
		CFile fl;
		int i, type;
		MessageType messages;
		String chk;

		if ((fl = CFile.fopen(Db.MESS_FILE, "r")) == null) {
			log("SYSERR: Error reading combat message file %s: %s", Db.MESS_FILE, "No such file or directory");
			exit(1);
		}

		for (i = 0; i < MAX_MESSAGES; i++) {
			Db.fightMessages[i] = new MessageList();
			Db.fightMessages[i].aType = 0;
			Db.fightMessages[i].numberOfAttacks = 0;
			Db.fightMessages[i].msg = null;
		}

		/* fgets leaves chk unchanged at EOF; model that by keeping the previous value */
		chk = fgetsKeep(fl, "");
		while (!fl.feof() && (chk.charAt(0) == '\n' || chk.charAt(0) == '*'))
			chk = fgetsKeep(fl, chk);

		while (chk.length() > 0 && chk.charAt(0) == 'M') {
			chk = fgetsKeep(fl, chk);
			type = Scanf.sscanf(chk, " %d\n").i(0);
			for (i = 0; (i < MAX_MESSAGES) && (Db.fightMessages[i].aType != type) &&
					(Db.fightMessages[i].aType != 0); i++)
				;
			if (i >= MAX_MESSAGES) {
				log("SYSERR: Too many combat messages.  Increase MAX_MESSAGES and recompile.");
				exit(1);
			}
			messages = new MessageType();
			Db.fightMessages[i].numberOfAttacks++;
			Db.fightMessages[i].aType = type;
			messages.next = Db.fightMessages[i].msg;
			Db.fightMessages[i].msg = messages;

			messages.dieMsg.attackerMsg = ActSocial.freadAction(fl, i);
			messages.dieMsg.victimMsg = ActSocial.freadAction(fl, i);
			messages.dieMsg.roomMsg = ActSocial.freadAction(fl, i);
			messages.missMsg.attackerMsg = ActSocial.freadAction(fl, i);
			messages.missMsg.victimMsg = ActSocial.freadAction(fl, i);
			messages.missMsg.roomMsg = ActSocial.freadAction(fl, i);
			messages.hitMsg.attackerMsg = ActSocial.freadAction(fl, i);
			messages.hitMsg.victimMsg = ActSocial.freadAction(fl, i);
			messages.hitMsg.roomMsg = ActSocial.freadAction(fl, i);
			messages.godMsg.attackerMsg = ActSocial.freadAction(fl, i);
			messages.godMsg.victimMsg = ActSocial.freadAction(fl, i);
			messages.godMsg.roomMsg = ActSocial.freadAction(fl, i);
			chk = fgetsKeep(fl, chk);
			while (!fl.feof() && (chk.charAt(0) == '\n' || chk.charAt(0) == '*'))
				chk = fgetsKeep(fl, chk);
		}

		fl.fclose();
	}

	/** fgets(chk, 128, fl): at EOF with nothing read the buffer keeps its old contents. */
	private static String fgetsKeep(CFile fl, String old) {
		String s = fl.fgets(128);
		return s != null ? s : old;
	}

	public static void updatePos(CharData victim) {
		if ((victim.getHit() > 0) && (GET_POS(victim).isAbove(Position.STUNNED)))
			return;
		else if (victim.getHit() > 0)
			GET_POS(victim, Position.STANDING);
		else if (victim.getHit() <= -11)
			GET_POS(victim, Position.DEAD);
		else if (victim.getHit() <= -6)
			GET_POS(victim, Position.MORTALLYW);
		else if (victim.getHit() <= -3)
			GET_POS(victim, Position.INCAP);
		else
			GET_POS(victim, Position.STUNNED);
	}

	public static void checkKiller(CharData ch, CharData vict) {
		if (vict.isPlayerFlagged(PlayerFlag.KILLER) || vict.isPlayerFlagged(PlayerFlag.THIEF))
			return;
		if (ch.isPlayerFlagged(PlayerFlag.KILLER) || IS_NPC(ch) || IS_NPC(vict) || ch == vict)
			return;

		ch.setPlayerFlag(PlayerFlag.KILLER);
		Comm.sendToChar(ch, "If you want to be a PLAYER KILLER, so be it...\r\n");
		mudlog(BRF, LVL_IMMORT, TRUE, "PC Killer bit set on %s for initiating attack on %s at %s.",
				GET_NAME(ch), GET_NAME(vict), Db.world[IN_ROOM(vict)].name);
	}

	/* start one char fighting another (yes, it is horrible, I know... )  */
	public static void setFighting(CharData ch, CharData vict) {
		if (ch == vict)
			return;

		if (FIGHTING(ch) != null) {
			coreDump();
			return;
		}

		ch.nextFighting = combatList;
		combatList = ch;

		if (ch.isAffectFlagged(AffectFlag.SLEEP))
			affectFromChar(ch, SPELL_SLEEP);

		FIGHTING(ch, vict);
		GET_POS(ch, Position.FIGHTING);

		if (Config.pkAllowed == 0)
			checkKiller(ch, vict);
	}

	/* remove a char from the list of fighting chars */
	public static void stopFighting(CharData ch) {
		CharData temp;

		if (ch == nextCombatList)
			nextCombatList = ch.nextFighting;

		/* REMOVE_FROM_LIST(ch, combat_list, next_fighting) */
		if (ch == combatList)
			combatList = combatList.nextFighting;
		else {
			temp = combatList;
			while (temp != null && temp.nextFighting != ch)
				temp = temp.nextFighting;
			if (temp != null)
				temp.nextFighting = ch.nextFighting;
		}
		ch.nextFighting = null;
		FIGHTING(ch, null);
		GET_POS(ch, Position.STANDING);
		updatePos(ch);
	}

	public static void makeCorpse(CharData ch) {
		String buf2;
		ObjData corpse, o;
		ObjData money;
		int i;

		corpse = Db.createObj();

		corpse.itemNumber = NOTHING;
		corpse.inRoom = NOWHERE;
		corpse.name = "corpse";

		buf2 = Printf.format("The corpse of %s is lying here.", GET_NAME(ch));
		corpse.description = buf2;

		buf2 = Printf.format("the corpse of %s", GET_NAME(ch));
		corpse.shortDescription = buf2;

		GET_OBJ_TYPE(corpse, ItemType.CONTAINER);
		corpse.wearFlags(Flags.of(ObjWearFlag.TAKE));
		corpse.extraFlags(Flags.of(ObjExtraFlag.NODONATE));
		GET_OBJ_VAL(corpse, 0, 0);	/* You can't store stuff in a corpse */
		GET_OBJ_VAL(corpse, 3, 1);	/* corpse identifier */
		GET_OBJ_WEIGHT(corpse, GET_WEIGHT(ch) + IS_CARRYING_W(ch));
		GET_OBJ_RENT(corpse, 100000);
		if (IS_NPC(ch))
			GET_OBJ_TIMER(corpse, Config.maxNpcCorpseTime);
		else
			GET_OBJ_TIMER(corpse, Config.maxPcCorpseTime);

		/* transfer character's inventory to the corpse */
		corpse.contains = ch.carrying;
		for (o = corpse.contains; o != null; o = o.nextContent)
			o.inObj = corpse;
		objectListNewOwner(corpse, null);

		/* transfer character's equipment to the corpse */
		for (i = 0; i < NUM_WEARS; i++)
			if (GET_EQ(ch, i) != null)
				objToObj(unequipChar(ch, WearPosition.fromValue(i)), corpse);

		/* transfer gold */
		if (GET_GOLD(ch) > 0) {
			/*
			 * following 'if' clause added to fix gold duplication loophole
			 * The above line apparently refers to the old "partially log in,
			 * kill the game character, then finish login sequence" duping
			 * bug. The duplication has been fixed (knock on wood) but the
			 * test below shall live on, for a while. -gg 3/3/2002
			 */
			if (IS_NPC(ch) || ch.desc != null) {
				money = createMoney(GET_GOLD(ch));
				objToObj(money, corpse);
			}
			GET_GOLD(ch, 0);
		}
		ch.carrying = null;
		IS_CARRYING_N(ch, 0);
		IS_CARRYING_W(ch, 0);

		objToRoom(corpse, IN_ROOM(ch));
	}

	/* When ch kills victim */
	public static void changeAlignment(CharData ch, CharData victim) {
		/*
		 * new alignment change algorithm: if you kill a monster with alignment A,
		 * you move 1/16th of the way to having alignment -A.  Simple and fast.
		 */
		GET_ALIGNMENT(ch, GET_ALIGNMENT(ch) + (-GET_ALIGNMENT(victim) - GET_ALIGNMENT(ch)) / 16);
	}

	public static void deathCry(CharData ch) {
		Comm.act("Your blood freezes as you hear $n's death cry.", FALSE, ch, null, null, Comm.TO_ROOM);

		for (Direction door : Direction.values())
			if (CAN_GO(ch, door))
				Comm.sendToRoom(Db.world[IN_ROOM(ch)].exit(door).toRoom, "Your blood freezes as you hear someone's death cry.\r\n");
	}

	public static void rawKill(CharData ch) {
		if (FIGHTING(ch) != null)
			stopFighting(ch);

		while (ch.affected != null)
			affectRemove(ch, ch.affected);

		deathCry(ch);

		makeCorpse(ch);
		extractChar(ch);
	}

	public static void die(CharData ch) {
		Limits.gainExp(ch, -(GET_EXP(ch) / 2));
		if (!IS_NPC(ch))
			ch.removePlayerFlag(PlayerFlag.KILLER, PlayerFlag.THIEF);
		rawKill(ch);
	}

	public static void performGroupGain(CharData ch, int base, CharData victim) {
		int share;

		share = MIN(Config.maxExpGain, MAX(1, base));

		if (share > 1)
			Comm.sendToChar(ch, "You receive your share of experience -- %d points.\r\n", share);
		else
			Comm.sendToChar(ch, "You receive your share of experience -- one measly little point!\r\n");

		Limits.gainExp(ch, share);
		changeAlignment(ch, victim);
	}

	public static void groupGain(CharData ch, CharData victim) {
		int totMembers, base, totGain;
		CharData k;
		FollowType f;

		if ((k = ch.master) == null)
			k = ch;

		if (k.isAffectFlagged(AffectFlag.GROUP) && (IN_ROOM(k) == IN_ROOM(ch)))
			totMembers = 1;
		else
			totMembers = 0;

		for (f = k.followers; f != null; f = f.next)
			if (f.follower.isAffectFlagged(AffectFlag.GROUP) && IN_ROOM(f.follower) == IN_ROOM(ch))
				totMembers++;

		/* round up to the next highest tot_members */
		totGain = (GET_EXP(victim) / 3) + totMembers - 1;

		/* prevent illegal xp creation when killing players */
		if (!IS_NPC(victim))
			totGain = MIN(Config.maxExpLoss * 2 / 3, totGain);

		if (totMembers >= 1)
			base = MAX(1, totGain / totMembers);
		else
			base = 0;

		if (k.isAffectFlagged(AffectFlag.GROUP) && IN_ROOM(k) == IN_ROOM(ch))
			performGroupGain(k, base, victim);

		for (f = k.followers; f != null; f = f.next)
			if (f.follower.isAffectFlagged(AffectFlag.GROUP) && IN_ROOM(f.follower) == IN_ROOM(ch))
				performGroupGain(f.follower, base, victim);
	}

	public static void soloGain(CharData ch, CharData victim) {
		int exp;

		exp = MIN(Config.maxExpGain, GET_EXP(victim) / 3);

		/* Calculate level-difference bonus */
		if (IS_NPC(ch))
			exp += MAX(0, (exp * MIN(4, (GET_LEVEL(victim) - GET_LEVEL(ch)))) / 8);
		else
			exp += MAX(0, (exp * MIN(8, (GET_LEVEL(victim) - GET_LEVEL(ch)))) / 8);

		exp = MAX(exp, 1);

		if (exp > 1)
			Comm.sendToChar(ch, "You receive %d experience points.\r\n", exp);
		else
			Comm.sendToChar(ch, "You receive one lousy experience point.\r\n");

		Limits.gainExp(ch, exp);
		changeAlignment(ch, victim);
	}

	public static String replaceString(String str, String weaponSingular, String weaponPlural) {
		StringBuilder buf = new StringBuilder();

		for (int i = 0; i < str.length(); i++) {
			char c = str.charAt(i);
			if (c == '#') {
				char n = ++i < str.length() ? str.charAt(i) : '\0';
				switch (n) {
				case 'W':
					buf.append(weaponPlural);
					break;
				case 'w':
					buf.append(weaponSingular);
					break;
				default:
					buf.append('#');
					break;
				}
				if (n == '\0')
					break;
			} else
				buf.append(c);
		}				/* For */

		return buf.toString();
	}

	private static final String[][] damWeapons = {
		/* use #w for singular (i.e. "slash") and #W for plural (i.e. "slashes") */
		{
			"$n tries to #w $N, but misses.",	/* 0: 0     */
			"You try to #w $N, but miss.",
			"$n tries to #w you, but misses."
		},
		{
			"$n tickles $N as $e #W $M.",	/* 1: 1..2  */
			"You tickle $N as you #w $M.",
			"$n tickles you as $e #W you."
		},
		{
			"$n barely #W $N.",		/* 2: 3..4  */
			"You barely #w $N.",
			"$n barely #W you."
		},
		{
			"$n #W $N.",			/* 3: 5..6  */
			"You #w $N.",
			"$n #W you."
		},
		{
			"$n #W $N hard.",			/* 4: 7..10  */
			"You #w $N hard.",
			"$n #W you hard."
		},
		{
			"$n #W $N very hard.",		/* 5: 11..14  */
			"You #w $N very hard.",
			"$n #W you very hard."
		},
		{
			"$n #W $N extremely hard.",	/* 6: 15..19  */
			"You #w $N extremely hard.",
			"$n #W you extremely hard."
		},
		{
			"$n massacres $N to small fragments with $s #w.",	/* 7: 19..23 */
			"You massacre $N to small fragments with your #w.",
			"$n massacres you to small fragments with $s #w."
		},
		{
			"$n OBLITERATES $N with $s deadly #w!!",	/* 8: > 23   */
			"You OBLITERATE $N with your deadly #w!!",
			"$n OBLITERATES you with $s deadly #w!!"
		}
	};

	/* message for doing damage with a weapon */
	public static void damMessage(int dam, CharData ch, CharData victim, int wType) {
		String buf;
		int msgnum;

		wType -= TYPE_HIT;		/* Change to base of table with text */

		if (dam == 0)		msgnum = 0;
		else if (dam <= 2)	msgnum = 1;
		else if (dam <= 4)	msgnum = 2;
		else if (dam <= 6)	msgnum = 3;
		else if (dam <= 10)	msgnum = 4;
		else if (dam <= 14)	msgnum = 5;
		else if (dam <= 19)	msgnum = 6;
		else if (dam <= 23)	msgnum = 7;
		else			msgnum = 8;

		/* damage message to onlookers */
		buf = replaceString(damWeapons[msgnum][0],
				attackHitText[wType].singular, attackHitText[wType].plural);
		Comm.act(buf, FALSE, ch, null, victim, Comm.TO_NOTVICT);

		/* damage message to damager */
		Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
		buf = replaceString(damWeapons[msgnum][1],
				attackHitText[wType].singular, attackHitText[wType].plural);
		Comm.act(buf, FALSE, ch, null, victim, Comm.TO_CHAR);
		Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));

		/* damage message to damagee */
		Comm.sendToChar(victim, "%s", CCRED(victim, cCMP));
		buf = replaceString(damWeapons[msgnum][2],
				attackHitText[wType].singular, attackHitText[wType].plural);
		Comm.act(buf, FALSE, ch, null, victim, Comm.TO_VICT | Comm.TO_SLEEP);
		Comm.sendToChar(victim, "%s", CCNRM(victim, cCMP));
	}

	/*
	 *  message for doing damage with a spell or skill
	 *  C3.0: Also used for weapon damage on miss and death blows
	 */
	public static int skillMessage(int dam, CharData ch, CharData vict, int attacktype) {
		int i, j, nr;
		MessageType msg;

		ObjData weap = GET_EQ(ch, WearPosition.WIELD);

		for (i = 0; i < MAX_MESSAGES; i++) {
			if (Db.fightMessages[i] != null && Db.fightMessages[i].aType == attacktype) {
				nr = dice(1, Db.fightMessages[i].numberOfAttacks);
				for (j = 1, msg = Db.fightMessages[i].msg; (j < nr) && msg != null; j++)
					msg = msg.next;

				if (!IS_NPC(vict) && (GET_LEVEL(vict) >= LVL_IMMORT)) {
					Comm.act(msg.godMsg.attackerMsg, FALSE, ch, weap, vict, Comm.TO_CHAR);
					Comm.act(msg.godMsg.victimMsg, FALSE, ch, weap, vict, Comm.TO_VICT);
					Comm.act(msg.godMsg.roomMsg, FALSE, ch, weap, vict, Comm.TO_NOTVICT);
				} else if (dam != 0) {
					/*
					 * Don't send redundant color codes for TYPE_SUFFERING & other types
					 * of damage without attacker_msg.
					 */
					if (GET_POS(vict) == Position.DEAD) {
						if (msg.dieMsg.attackerMsg != null) {
							Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
							Comm.act(msg.dieMsg.attackerMsg, FALSE, ch, weap, vict, Comm.TO_CHAR);
							Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
						}

						Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
						Comm.act(msg.dieMsg.victimMsg, FALSE, ch, weap, vict, Comm.TO_VICT | Comm.TO_SLEEP);
						Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

						Comm.act(msg.dieMsg.roomMsg, FALSE, ch, weap, vict, Comm.TO_NOTVICT);
					} else {
						if (msg.hitMsg.attackerMsg != null) {
							Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
							Comm.act(msg.hitMsg.attackerMsg, FALSE, ch, weap, vict, Comm.TO_CHAR);
							Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
						}

						Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
						Comm.act(msg.hitMsg.victimMsg, FALSE, ch, weap, vict, Comm.TO_VICT | Comm.TO_SLEEP);
						Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

						Comm.act(msg.hitMsg.roomMsg, FALSE, ch, weap, vict, Comm.TO_NOTVICT);
					}
				} else if (ch != vict) {	/* Dam == 0 */
					if (msg.missMsg.attackerMsg != null) {
						Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
						Comm.act(msg.missMsg.attackerMsg, FALSE, ch, weap, vict, Comm.TO_CHAR);
						Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
					}

					Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
					Comm.act(msg.missMsg.victimMsg, FALSE, ch, weap, vict, Comm.TO_VICT | Comm.TO_SLEEP);
					Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

					Comm.act(msg.missMsg.roomMsg, FALSE, ch, weap, vict, Comm.TO_NOTVICT);
				}
				return 1;
			}
		}
		return 0;
	}

	/*
	 * Alert: As of bpl14, this function returns the following codes:
	 *	< 0	Victim died.
	 *	= 0	No damage.
	 *	> 0	How much damage done.
	 */
	public static int damage(CharData ch, CharData victim, int dam, int attacktype) {
		if (GET_POS(victim).isAtMost(Position.DEAD)) {
			/* This is "normal"-ish now with delayed extraction. -gg 3/15/2001 */
			if (victim.isPlayerFlagged(PlayerFlag.NOTDEADYET) || victim.isMobFlagged(MobFlag.NOTDEADYET))
				return -1;

			log("SYSERR: Attempt to damage corpse '%s' in room #%d by '%s'.",
					GET_NAME(victim), GET_ROOM_VNUM(IN_ROOM(victim)), GET_NAME(ch));
			die(victim);
			return -1;			/* -je, 7/7/92 */
		}

		/* peaceful rooms */
		if (ch != victim && Db.world[IN_ROOM(ch)].isFlagged(RoomFlag.PEACEFUL)) {
			Comm.sendToChar(ch, "This room just has such a peaceful, easy feeling...\r\n");
			return 0;
		}

		/* shopkeeper protection */
		if (!Shop.okDamageShopkeeper(ch, victim))
			return 0;

		/* You can't damage an immortal! */
		if (!IS_NPC(victim) && (GET_LEVEL(victim) >= LVL_IMMORT))
			dam = 0;

		if (victim != ch) {
			/* Start the attacker fighting the victim */
			if (GET_POS(ch).isAbove(Position.STUNNED) && (FIGHTING(ch) == null))
				setFighting(ch, victim);

			/* Start the victim fighting the attacker */
			if (GET_POS(victim).isAbove(Position.STUNNED) && (FIGHTING(victim) == null)) {
				setFighting(victim, ch);
				if (victim.isMobFlagged(MobFlag.MEMORY) && !IS_NPC(ch))
					MobAct.remember(victim, ch);
			}
		}

		/* If you attack a pet, it hates your guts */
		if (victim.master == ch)
			stopFollower(victim);

		/* If the attacker is invisible, he becomes visible */
		if (ch.isAffectFlagged(AffectFlag.INVISIBLE, AffectFlag.HIDE))
			appear(ch);

		/* Cut damage in half if victim has sanct, to a minimum 1 */
		if (victim.isAffectFlagged(AffectFlag.SANCTUARY) && dam >= 2)
			dam /= 2;

		/* Check for PK if this is not a PK MUD */
		if (Config.pkAllowed == 0) {
			checkKiller(ch, victim);
			if (ch.isPlayerFlagged(PlayerFlag.KILLER) && (ch != victim))
				dam = 0;
		}

		/* Set the maximum damage per round and subtract the hit points */
		dam = MAX(MIN(dam, 100), 0);
		victim.setHit(victim.getHit() - dam);

		/* Gain exp for the hit */
		if (ch != victim)
			Limits.gainExp(ch, GET_LEVEL(victim) * dam);

		updatePos(victim);

		/*
		 * skill_message sends a message from the messages file in lib/misc.
		 * dam_message just sends a generic "You hit $n extremely hard.".
		 * skill_message is preferable to dam_message because it is more
		 * descriptive.
		 *
		 * If we are _not_ attacking with a weapon (i.e. a spell), always use
		 * skill_message. If we are attacking with a weapon: If this is a miss or a
		 * death blow, send a skill_message if one exists; if not, default to a
		 * dam_message. Otherwise, always send a dam_message.
		 */
		if (!IS_WEAPON(attacktype))
			skillMessage(dam, ch, victim, attacktype);
		else {
			if (GET_POS(victim) == Position.DEAD || dam == 0) {
				if (skillMessage(dam, ch, victim, attacktype) == 0)
					damMessage(dam, ch, victim, attacktype);
			} else {
				damMessage(dam, ch, victim, attacktype);
			}
		}

		/* Use send_to_char -- act() doesn't send message if you are DEAD. */
		switch (GET_POS(victim)) {
		case MORTALLYW:
			Comm.act("$n is mortally wounded, and will die soon, if not aided.", TRUE, victim, null, null, Comm.TO_ROOM);
			Comm.sendToChar(victim, "You are mortally wounded, and will die soon, if not aided.\r\n");
			break;
		case INCAP:
			Comm.act("$n is incapacitated and will slowly die, if not aided.", TRUE, victim, null, null, Comm.TO_ROOM);
			Comm.sendToChar(victim, "You are incapacitated an will slowly die, if not aided.\r\n");
			break;
		case STUNNED:
			Comm.act("$n is stunned, but will probably regain consciousness again.", TRUE, victim, null, null, Comm.TO_ROOM);
			Comm.sendToChar(victim, "You're stunned, but will probably regain consciousness again.\r\n");
			break;
		case DEAD:
			Comm.act("$n is dead!  R.I.P.", FALSE, victim, null, null, Comm.TO_ROOM);
			Comm.sendToChar(victim, "You are dead!  Sorry...\r\n");
			break;

		default:			/* >= POSITION SLEEPING */
			if (dam > (victim.getMaxHit() / 4))
				Comm.sendToChar(victim, "That really did HURT!\r\n");

			if (victim.getHit() < (victim.getMaxHit() / 4)) {
				Comm.sendToChar(victim, "%sYou wish that your wounds would stop BLEEDING so much!%s\r\n",
						CCRED(victim, cSPR), CCNRM(victim, cSPR));
				if (ch != victim && victim.isMobFlagged(MobFlag.WIMPY))
					ActOffensive.doFlee(victim, null, 0, 0);
			}
			if (!IS_NPC(victim) && GET_WIMP_LEV(victim) != 0 && (victim != ch) &&
					victim.getHit() < GET_WIMP_LEV(victim) && victim.getHit() > 0) {
				Comm.sendToChar(victim, "You wimp out, and attempt to flee!\r\n");
				ActOffensive.doFlee(victim, null, 0, 0);
			}
			break;
		}

		/* Help out poor linkless people who are attacked */
		if (!IS_NPC(victim) && victim.desc == null && GET_POS(victim).isAbove(Position.STUNNED)) {
			ActOffensive.doFlee(victim, null, 0, 0);
			if (FIGHTING(victim) == null) {
				Comm.act("$n is rescued by divine forces.", FALSE, victim, null, null, Comm.TO_ROOM);
				GET_WAS_IN(victim, IN_ROOM(victim));
				charFromRoom(victim);
				charToRoom(victim, 0);
			}
		}

		/* stop someone from fighting if they're stunned or worse */
		if (GET_POS(victim).isAtMost(Position.STUNNED) && FIGHTING(victim) != null)
			stopFighting(victim);

		/* Uh oh.  Victim died. */
		if (GET_POS(victim) == Position.DEAD) {
			if (ch != victim && (IS_NPC(victim) || victim.desc != null)) {
				if (ch.isAffectFlagged(AffectFlag.GROUP))
					groupGain(ch, victim);
				else
					soloGain(ch, victim);
			}

			if (!IS_NPC(victim)) {
				mudlog(BRF, LVL_IMMORT, TRUE, "%s killed by %s at %s", GET_NAME(victim), GET_NAME(ch), Db.world[IN_ROOM(victim)].name);
				if (ch.isMobFlagged(MobFlag.MEMORY))
					MobAct.forget(ch, victim);
			}
			die(victim);
			return -1;
		}
		return dam;
	}

	/*
	 * Calculate the THAC0 of the attacker.
	 *
	 * 'victim' currently isn't used but you could use it for special cases like
	 * weapons that hit evil creatures easier or a weapon that always misses
	 * attacking an animal.
	 */
	public static int computeThaco(CharData ch, CharData victim) {
		int calcThaco;

		if (!IS_NPC(ch))
			calcThaco = PlayerClass.thaco(GET_CLASS(ch), GET_LEVEL(ch));
		else		/* THAC0 for monsters is set in the HitRoll */
			calcThaco = 20;
		calcThaco -= strApp[STRENGTH_APPLY_INDEX(ch)].tohit;
		calcThaco -= GET_HITROLL(ch);
		calcThaco -= (int) ((GET_INT(ch) - 13) / 1.5);	/* Intelligence helps! */
		calcThaco -= (int) ((GET_WIS(ch) - 13) / 1.5);	/* So does wisdom */

		return calcThaco;
	}

	public static void hit(CharData ch, CharData victim, int type) {
		ObjData wielded = GET_EQ(ch, WearPosition.WIELD);
		int wType, victimAc, calcThaco, dam, diceroll;

		/* Do some sanity checking, in case someone flees, etc. */
		if (IN_ROOM(ch) != IN_ROOM(victim)) {
			if (FIGHTING(ch) != null && FIGHTING(ch) == victim)
				stopFighting(ch);
			return;
		}

		/* Find the weapon type (for display purposes only) */
		if (wielded != null && GET_OBJ_TYPE(wielded) == ItemType.WEAPON)
			wType = GET_OBJ_VAL(wielded, 3) + TYPE_HIT;
		else {
			if (IS_NPC(ch) && ch.mobSpecials.attackType != 0)
				wType = ch.mobSpecials.attackType + TYPE_HIT;
			else
				wType = TYPE_HIT;
		}

		/* Calculate chance of hit. Lower THAC0 is better for attacker. */
		calcThaco = computeThaco(ch, victim);

		/* Calculate the raw armor including magic armor.  Lower AC is better for defender. */
		victimAc = computeArmorClass(victim) / 10;

		/* roll the die and take your chances... */
		diceroll = randNumber(1, 20);

		/*
		 * Decide whether this is a hit or a miss.
		 *
		 *  Victim asleep = hit, otherwise:
		 *     1   = Automatic miss.
		 *   2..19 = Checked vs. AC.
		 *    20   = Automatic hit.
		 */
		boolean hitp;
		if (diceroll == 20 || !victim.isAwake())
			hitp = true;
		else if (diceroll == 1)
			hitp = false;
		else
			hitp = (calcThaco - diceroll <= victimAc);

		if (!hitp)
			/* the attacker missed the victim */
			damage(ch, victim, 0, type == SKILL_BACKSTAB ? SKILL_BACKSTAB : wType);
		else {
			/* okay, we know the guy has been hit.  now calculate damage. */

			/* Start with the damage bonuses: the damroll and strength apply */
			dam = strApp[STRENGTH_APPLY_INDEX(ch)].todam;
			dam += GET_DAMROLL(ch);

			/* Maybe holding arrow? */
			if (wielded != null && GET_OBJ_TYPE(wielded) == ItemType.WEAPON) {
				/* Add weapon-based damage if a weapon is being wielded */
				dam += dice(GET_OBJ_VAL(wielded, 1), GET_OBJ_VAL(wielded, 2));
			} else {
				/* If no weapon, add bare hand damage instead */
				if (IS_NPC(ch))
					dam += dice(ch.mobSpecials.damnodice, ch.mobSpecials.damsizedice);
				else
					dam += randNumber(0, 2);	/* Max 2 bare hand damage for players */
			}

			/*
			 * Include a damage multiplier if victim isn't ready to fight:
			 *
			 * Position sitting  1.33 x normal
			 * Position resting  1.66 x normal
			 * Position sleeping 2.00 x normal
			 * Position stunned  2.33 x normal
			 * Position incap    2.66 x normal
			 * Position mortally 3.00 x normal
			 *
			 * Note, this is a hack because it depends on the particular
			 * values of the POSITION_XXX constants.
			 */
			if (GET_POS(victim).isBelow(Position.FIGHTING))
				dam *= 1 + (Position.FIGHTING.value() - GET_POS(victim).value()) / 3;

			/* at least 1 hp damage min per hit */
			dam = MAX(1, dam);

			if (type == SKILL_BACKSTAB)
				damage(ch, victim, dam * PlayerClass.backstabMult(GET_LEVEL(ch)), SKILL_BACKSTAB);
			else
				damage(ch, victim, dam, wType);
		}
	}

	/* control the fights going on.  Called every 2 seconds from comm.c. */
	public static void performViolence() {
		CharData ch;

		for (ch = combatList; ch != null; ch = nextCombatList) {
			nextCombatList = ch.nextFighting;

			if (FIGHTING(ch) == null || IN_ROOM(ch) != IN_ROOM(FIGHTING(ch))) {
				stopFighting(ch);
				continue;
			}

			if (IS_NPC(ch)) {
				if (GET_MOB_WAIT(ch) > 0) {
					GET_MOB_WAIT(ch, GET_MOB_WAIT(ch) - PULSE_VIOLENCE);
					continue;
				}
				GET_MOB_WAIT(ch, 0);
				if (GET_POS(ch).isBelow(Position.FIGHTING)) {
					GET_POS(ch, Position.FIGHTING);
					Comm.act("$n scrambles to $s feet!", TRUE, ch, null, null, Comm.TO_ROOM);
				}
			}

			if (GET_POS(ch).isBelow(Position.FIGHTING)) {
				Comm.sendToChar(ch, "You can't fight while sitting!!\r\n");
				continue;
			}

			hit(ch, FIGHTING(ch), TYPE_UNDEFINED);
			if (ch.isMobFlagged(MobFlag.SPEC) && GET_MOB_SPEC(ch) != null && !ch.isMobFlagged(MobFlag.NOTDEADYET)) {
				String actbuf = "";
				GET_MOB_SPEC(ch).call(ch, ch, 0, actbuf);
			}
		}
	}
}
