// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spec_procs.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spec_procs.c                                  Part of CircleMUD *
// *  Usage: implementation of special procedures for mobiles/objects/rooms  *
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
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.SpellParser.spellInfo;
import static com.dukemud.Spells.*;
import static com.dukemud.Handler.*;
import static com.dukemud.Constants.intApp;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.TO_NOTVICT;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Interpreter.CMD_IS;
import static com.dukemud.Interpreter.IS_MOVE;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Interpreter.twoArguments;
import static com.dukemud.Interpreter.SCMD_DROP;
import static com.dukemud.Interpreter.SCMD_UNLOCK;
import static com.dukemud.Interpreter.SCMD_OPEN;
import static com.dukemud.Interpreter.SCMD_CLOSE;
import static com.dukemud.Interpreter.SCMD_LOCK;

/** Port of spec_procs.c: sort_spells, how_good, list_skills and the special procedures. */
public final class SpecProcs {
	private SpecProcs() {}

	/* spell_sort_info[] is indexed 1..MAX_SKILLS */
	public static final int[] spellSortInfo = new int[MAX_SKILLS + 1];

	public static void sortSpells() {
		/* initialize array, avoiding reserved. */
		Integer[] tmp = new Integer[MAX_SKILLS];
		for (int a = 1; a <= MAX_SKILLS; a++)
			tmp[a - 1] = a;

		/* qsort() with strcmp(); a stable sort matches glibc's merge-sort qsort */
		java.util.Arrays.sort(tmp, (x, y) -> spellInfo[x].name.compareTo(spellInfo[y].name));
		for (int a = 1; a <= MAX_SKILLS; a++)
			spellSortInfo[a] = tmp[a - 1];
	}

	public static String howGood(int percent) {
		if (percent < 0)
			return " error)";
		if (percent == 0)
			return " (not learned)";
		if (percent <= 10)
			return " (awful)";
		if (percent <= 20)
			return " (bad)";
		if (percent <= 40)
			return " (poor)";
		if (percent <= 55)
			return " (average)";
		if (percent <= 70)
			return " (fair)";
		if (percent <= 80)
			return " (good)";
		if (percent <= 85)
			return " (very good)";

		return " (superb)";
	}

	public static final String[] pracTypes = {
		"spell",
		"skill"
	};

	static int LEARNED(CharData ch) { return PlayerClass.pracParams[PlayerClass.LEARNED_LEVEL][GET_CLASS(ch).value()]; }
	static int MINGAIN(CharData ch) { return PlayerClass.pracParams[PlayerClass.MIN_PER_PRAC][GET_CLASS(ch).value()]; }
	static int MAXGAIN(CharData ch) { return PlayerClass.pracParams[PlayerClass.MAX_PER_PRAC][GET_CLASS(ch).value()]; }
	static String SPLSKL(CharData ch) { return pracTypes[PlayerClass.pracParams[PlayerClass.PRAC_TYPE][GET_CLASS(ch).value()]]; }

	public static void listSkills(CharData ch) {
		final String overflow = "\r\n**OVERFLOW**\r\n";
		final int bufsize = MAX_STRING_LENGTH;
		int i, sortpos, nlen;
		StringBuilder buf2 = new StringBuilder();

		if (GET_PRACTICES(ch) == 0) {
			Comm.sendToChar(ch, "You have no practice sessions remaining.\r\n");
			return;
		}

		buf2.append(Printf.format("You have %d practice session%s remaining.\r\n"
				+ "You know of the following %ss:\r\n", GET_PRACTICES(ch),
				GET_PRACTICES(ch) == 1 ? "" : "s", SPLSKL(ch)));

		for (sortpos = 1; sortpos <= MAX_SKILLS; sortpos++) {
			i = spellSortInfo[sortpos];
			if (GET_LEVEL(ch) >= spellInfo[i].minLevel[GET_CLASS(ch).value()]) {
				String line = Printf.format("%-20s %s\r\n", spellInfo[i].name, howGood(GET_SKILL(ch, i)));
				nlen = line.length();
				if (buf2.length() + nlen >= bufsize)
					break;
				buf2.append(line);
			}
		}
		if (buf2.length() >= bufsize)
			buf2.setLength(bufsize - overflow.length() - 1);

		Modify.pageString(ch.desc, buf2.toString(), TRUE);
	}

	/* ********************************************************************
	*  Special procedures for mobiles                                     *
	******************************************************************** */

	public static final Special guild = (ch, me, cmd, argument) -> {
		int skillNum, percent;

		if (IS_NPC(ch) || !CMD_IS("practice", cmd))
			return (FALSE);

		argument = skipSpaces(argument);

		if (argument.isEmpty()) {
			listSkills(ch);
			return (TRUE);
		}
		if (GET_PRACTICES(ch) <= 0) {
			sendToChar(ch, "You do not seem to be able to practice now.\r\n");
			return (TRUE);
		}

		skillNum = SpellParser.findSkillNum(argument);

		if (skillNum < 1 ||
				GET_LEVEL(ch) < spellInfo[skillNum].minLevel[GET_CLASS(ch).value()]) {
			sendToChar(ch, "You do not know of that %s.\r\n", SPLSKL(ch));
			return (TRUE);
		}
		if (GET_SKILL(ch, skillNum) >= LEARNED(ch)) {
			sendToChar(ch, "You are already learned in that area.\r\n");
			return (TRUE);
		}
		sendToChar(ch, "You practice for a while...\r\n");
		GET_PRACTICES(ch, GET_PRACTICES(ch) - 1);

		percent = GET_SKILL(ch, skillNum);
		percent += MIN(MAXGAIN(ch), MAX(MINGAIN(ch), intApp[GET_INT(ch)].learn));

		SET_SKILL(ch, skillNum, MIN(LEARNED(ch), percent));

		if (GET_SKILL(ch, skillNum) >= LEARNED(ch))
			sendToChar(ch, "You are now learned in that area.\r\n");

		return (TRUE);
	};

	public static final Special dump = (ch, me, cmd, argument) -> {
		ObjData k;
		int value = 0;

		for (k = Db.world[IN_ROOM(ch)].contents; k != null; k = Db.world[IN_ROOM(ch)].contents) {
			act("$p vanishes in a puff of smoke!", FALSE, null, k, null, TO_ROOM);
			extractObj(k);
		}

		if (!CMD_IS("drop", cmd))
			return (FALSE);

		ActItem.doDrop(ch, argument, cmd, SCMD_DROP);

		for (k = Db.world[IN_ROOM(ch)].contents; k != null; k = Db.world[IN_ROOM(ch)].contents) {
			act("$p vanishes in a puff of smoke!", FALSE, null, k, null, TO_ROOM);
			value += MAX(1, MIN(50, GET_OBJ_COST(k) / 10));
			extractObj(k);
		}

		if (value != 0) {
			sendToChar(ch, "You are awarded for outstanding performance.\r\n");
			act("$n has been awarded for being a good citizen.", TRUE, ch, null, null, TO_ROOM);

			if (GET_LEVEL(ch) < 3)
				Limits.gainExp(ch, value);
			else
				GET_GOLD(ch, GET_GOLD(ch) + value);
		}
		return (TRUE);
	};

	private static final String mayorOpenPath =
		"W3a3003b33000c111d0d111Oe333333Oe22c222112212111a1S.";
	private static final String mayorClosePath =
		"W3a3003b33000c111d0d111CE333333CE22c222112212111a1S.";
	private static String mayorPath = null;
	private static int mayorPathIndex;
	private static boolean mayorMove = false;

	public static final Special mayor = (ch, me, cmd, argument) -> {
		if (!mayorMove) {
			if (Db.timeInfo.hours == 6) {
				mayorMove = true;
				mayorPath = mayorOpenPath;
				mayorPathIndex = 0;
			} else if (Db.timeInfo.hours == 20) {
				mayorMove = true;
				mayorPath = mayorClosePath;
				mayorPathIndex = 0;
			}
		}
		if (cmd != 0 || !mayorMove || (GET_POS(ch).isBelow(Position.SLEEPING)) ||
				(GET_POS(ch) == Position.FIGHTING))
			return (FALSE);

		switch (mayorPath.charAt(mayorPathIndex)) {
		case '0':
		case '1':
		case '2':
		case '3':
			ActMovement.performMove(ch, Direction.fromValue(mayorPath.charAt(mayorPathIndex) - '0'), 1);
			break;

		case 'W':
			GET_POS(ch, Position.STANDING);
			act("$n awakens and groans loudly.", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'S':
			GET_POS(ch, Position.SLEEPING);
			act("$n lies down and instantly falls asleep.", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'a':
			act("$n says 'Hello Honey!'", FALSE, ch, null, null, TO_ROOM);
			act("$n smirks.", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'b':
			act("$n says 'What a view!  I must get something done about that dump!'",
				FALSE, ch, null, null, TO_ROOM);
			break;

		case 'c':
			act("$n says 'Vandals!  Youngsters nowadays have no respect for anything!'",
				FALSE, ch, null, null, TO_ROOM);
			break;

		case 'd':
			act("$n says 'Good day, citizens!'", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'e':
			act("$n says 'I hereby declare the bazaar open!'", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'E':
			act("$n says 'I hereby declare Midgaard closed!'", FALSE, ch, null, null, TO_ROOM);
			break;

		case 'O':
			ActMovement.doGenDoor(ch, "gate", 0, SCMD_UNLOCK);
			ActMovement.doGenDoor(ch, "gate", 0, SCMD_OPEN);
			break;

		case 'C':
			ActMovement.doGenDoor(ch, "gate", 0, SCMD_CLOSE);
			ActMovement.doGenDoor(ch, "gate", 0, SCMD_LOCK);
			break;

		case '.':
			mayorMove = false;
			break;

		}

		mayorPathIndex++;
		return (FALSE);
	};

	/* ********************************************************************
	*  General special procedures for mobiles                             *
	******************************************************************** */

	public static void npcSteal(CharData ch, CharData victim) {
		int gold;

		if (IS_NPC(victim))
			return;
		if (GET_LEVEL(victim) >= LVL_IMMORT)
			return;
		if (!CAN_SEE(ch, victim))
			return;

		if (victim.isAwake() && (randNumber(0, GET_LEVEL(ch)) == 0)) {
			act("You discover that $n has $s hands in your wallet.", FALSE, ch, null, victim, TO_VICT);
			act("$n tries to steal gold from $N.", TRUE, ch, null, victim, TO_NOTVICT);
		} else {
			/* Steal some gold coins */
			gold = (GET_GOLD(victim) * randNumber(1, 10)) / 100;
			if (gold > 0) {
				GET_GOLD(ch, GET_GOLD(ch) + gold);
				GET_GOLD(victim, GET_GOLD(victim) - gold);
			}
		}
	}

	/*
	 * Quite lethal to low-level characters.
	 */
	public static final Special snake = (ch, me, cmd, argument) -> {
		if (cmd != 0 || GET_POS(ch) != Position.FIGHTING || FIGHTING(ch) == null)
			return (FALSE);

		if (IN_ROOM(FIGHTING(ch)) != IN_ROOM(ch) || randNumber(0, GET_LEVEL(ch)) != 0)
			return (FALSE);

		act("$n bites $N!", 1, ch, null, FIGHTING(ch), TO_NOTVICT);
		act("$n bites you!", 1, ch, null, FIGHTING(ch), TO_VICT);
		SpellParser.callMagic(ch, FIGHTING(ch), null, SPELL_POISON, GET_LEVEL(ch), CAST_SPELL);
		return (TRUE);
	};

	public static final Special thief = (ch, me, cmd, argument) -> {
		CharData cons;

		if (cmd != 0 || GET_POS(ch) != Position.STANDING)
			return (FALSE);

		for (cons = Db.world[IN_ROOM(ch)].people; cons != null; cons = cons.nextInRoom)
			if (!IS_NPC(cons) && GET_LEVEL(cons) < LVL_IMMORT && randNumber(0, 4) == 0) {
				npcSteal(ch, cons);
				return (TRUE);
			}

		return (FALSE);
	};

	public static final Special magicUser = (ch, me, cmd, argument) -> {
		CharData vict;

		if (cmd != 0 || GET_POS(ch) != Position.FIGHTING)
			return (FALSE);

		/* pseudo-randomly choose someone in the room who is fighting me */
		for (vict = Db.world[IN_ROOM(ch)].people; vict != null; vict = vict.nextInRoom)
			if (FIGHTING(vict) == ch && randNumber(0, 4) == 0)
				break;

		/* if I didn't pick any of those, then just slam the guy I'm fighting */
		if (vict == null && IN_ROOM(FIGHTING(ch)) == IN_ROOM(ch))
			vict = FIGHTING(ch);

		/* Hm...didn't pick anyone...I'll wait a round. */
		if (vict == null)
			return (TRUE);

		if (GET_LEVEL(ch) > 13 && randNumber(0, 10) == 0)
			SpellParser.castSpell(ch, vict, null, SPELL_POISON);

		if (GET_LEVEL(ch) > 7 && randNumber(0, 8) == 0)
			SpellParser.castSpell(ch, vict, null, SPELL_BLINDNESS);

		if (GET_LEVEL(ch) > 12 && randNumber(0, 12) == 0) {
			if (IS_EVIL(ch))
				SpellParser.castSpell(ch, vict, null, SPELL_ENERGY_DRAIN);
			else if (IS_GOOD(ch))
				SpellParser.castSpell(ch, vict, null, SPELL_DISPEL_EVIL);
		}

		if (randNumber(0, 4) != 0)
			return (TRUE);

		switch (GET_LEVEL(ch)) {
		case 4:
		case 5:
			SpellParser.castSpell(ch, vict, null, SPELL_MAGIC_MISSILE);
			break;
		case 6:
		case 7:
			SpellParser.castSpell(ch, vict, null, SPELL_CHILL_TOUCH);
			break;
		case 8:
		case 9:
			SpellParser.castSpell(ch, vict, null, SPELL_BURNING_HANDS);
			break;
		case 10:
		case 11:
			SpellParser.castSpell(ch, vict, null, SPELL_SHOCKING_GRASP);
			break;
		case 12:
		case 13:
			SpellParser.castSpell(ch, vict, null, SPELL_LIGHTNING_BOLT);
			break;
		case 14:
		case 15:
		case 16:
		case 17:
			SpellParser.castSpell(ch, vict, null, SPELL_COLOR_SPRAY);
			break;
		default:
			SpellParser.castSpell(ch, vict, null, SPELL_FIREBALL);
			break;
		}
		return (TRUE);
	};

	/* ********************************************************************
	*  Special procedures for mobiles                                      *
	******************************************************************** */

	public static final Special guildGuard = (ch, me, cmd, argument) -> {
		int i;
		CharData guard = (CharData) me;
		final String buf = "The guard humiliates you, and blocks your way.\r\n";
		final String buf2 = "The guard humiliates $n, and blocks $s way.";

		if (!IS_MOVE(cmd) || guard.isAffectFlagged(AffectFlag.BLIND))
			return (FALSE);

		if (GET_LEVEL(ch) >= LVL_IMMORT)
			return (FALSE);

		for (i = 0; PlayerClass.guildInfo[i].guildRoom != NOWHERE; i++) {
			/* Wrong guild or not trying to enter. */
			if (GET_ROOM_VNUM(IN_ROOM(ch)) != PlayerClass.guildInfo[i].guildRoom || cmd != PlayerClass.guildInfo[i].direction)
				continue;

			/* Allow the people of the guild through. */
			if (!IS_NPC(ch) && GET_CLASS(ch).value() == PlayerClass.guildInfo[i].pcClass)
				continue;

			sendToChar(ch, "%s", buf);
			act(buf2, FALSE, ch, null, null, TO_ROOM);
			return (TRUE);
		}

		return (FALSE);
	};

	public static final Special puff = (ch, me, cmd, argument) -> {
		if (cmd != 0)
			return (FALSE);

		switch (randNumber(0, 60)) {
		case 0:
			ActComm.doSay(ch, "My god!  It's full of stars!", 0, 0);
			return (TRUE);
		case 1:
			ActComm.doSay(ch, "How'd all those fish get up here?", 0, 0);
			return (TRUE);
		case 2:
			ActComm.doSay(ch, "I'm a very female dragon.", 0, 0);
			return (TRUE);
		case 3:
			ActComm.doSay(ch, "I've got a peaceful, easy feeling.", 0, 0);
			return (TRUE);
		default:
			return (FALSE);
		}
	};

	public static final Special fido = (ch, me, cmd, argument) -> {
		ObjData i, temp, nextObj;

		if (cmd != 0 || !ch.isAwake())
			return (FALSE);

		for (i = Db.world[IN_ROOM(ch)].contents; i != null; i = i.nextContent) {
			if (!IS_CORPSE(i))
				continue;

			act("$n savagely devours a corpse.", FALSE, ch, null, null, TO_ROOM);
			for (temp = i.contains; temp != null; temp = nextObj) {
				nextObj = temp.nextContent;
				objFromObj(temp);
				objToRoom(temp, IN_ROOM(ch));
			}
			extractObj(i);
			return (TRUE);
		}

		return (FALSE);
	};

	public static final Special janitor = (ch, me, cmd, argument) -> {
		ObjData i;

		if (cmd != 0 || !ch.isAwake())
			return (FALSE);

		for (i = Db.world[IN_ROOM(ch)].contents; i != null; i = i.nextContent) {
			if (!i.canWear(ObjWearFlag.TAKE))
				continue;
			if (GET_OBJ_TYPE(i) != ItemType.DRINKCON && GET_OBJ_COST(i) >= 15)
				continue;
			act("$n picks up some trash.", FALSE, ch, null, null, TO_ROOM);
			objFromRoom(i);
			objToChar(i, ch);
			return (TRUE);
		}

		return (FALSE);
	};

	private static int cityguardSpitSocial;	/* static int spit_social */

	public static final Special cityguard = (ch, me, cmd, argument) -> {
		CharData tch, evil, spittle;
		int maxEvil, minCha;

		if (cmd != 0 || !ch.isAwake() || FIGHTING(ch) != null)
			return (FALSE);

		maxEvil = 1000;
		minCha = 6;
		spittle = evil = null;

		for (tch = Db.world[IN_ROOM(ch)].people; tch != null; tch = tch.nextInRoom) {
			if (!CAN_SEE(ch, tch))
				continue;

			if (!IS_NPC(tch) && tch.isPlayerFlagged(PlayerFlag.KILLER)) {
				act("$n screams 'HEY!!!  You're one of those PLAYER KILLERS!!!!!!'", FALSE, ch, null, null, TO_ROOM);
				Fight.hit(ch, tch, TYPE_UNDEFINED);
				return (TRUE);
			}

			if (!IS_NPC(tch) && tch.isPlayerFlagged(PlayerFlag.THIEF)) {
				act("$n screams 'HEY!!!  You're one of those PLAYER THIEVES!!!!!!'", FALSE, ch, null, null, TO_ROOM);
				Fight.hit(ch, tch, TYPE_UNDEFINED);
				return (TRUE);
			}

			if (FIGHTING(tch) != null && GET_ALIGNMENT(tch) < maxEvil && (IS_NPC(tch) || IS_NPC(FIGHTING(tch)))) {
				maxEvil = GET_ALIGNMENT(tch);
				evil = tch;
			}

			if (GET_CHA(tch) < minCha) {
				spittle = tch;
				minCha = GET_CHA(tch);
			}
		}

		if (evil != null && GET_ALIGNMENT(FIGHTING(evil)) >= 0) {
			act("$n screams 'PROTECT THE INNOCENT!  BANZAI!  CHARGE!  ARARARAGGGHH!'", FALSE, ch, null, null, TO_ROOM);
			Fight.hit(ch, evil, TYPE_UNDEFINED);
			return (TRUE);
		}

		/* Reward the socially inept. */
		if (spittle != null && randNumber(0, 9) == 0) {
			if (cityguardSpitSocial == 0)
				cityguardSpitSocial = Interpreter.findCommand("spit");

			if (cityguardSpitSocial > 0) {
				String spitbuf = strlcpyCopy(GET_NAME(spittle), MAX_NAME_LENGTH + 1);

				ActSocial.doAction(ch, spitbuf, cityguardSpitSocial, 0);
				return (TRUE);
			}
		}

		return (FALSE);
	};

	public static int PET_PRICE(CharData pet) { return GET_LEVEL(pet) * 300; }

	public static final Special petShops = (ch, me, cmd, argument) -> {
		StringBuilder buf = new StringBuilder(), petName = new StringBuilder();
		int petRoom;
		CharData pet;

		/* Gross. */
		petRoom = IN_ROOM(ch) + 1;

		if (CMD_IS("list", cmd)) {
			sendToChar(ch, "Available pets are:\r\n");
			for (pet = Db.world[petRoom].people; pet != null; pet = pet.nextInRoom) {
				/* No, you can't have the Implementor as a pet if he's in there. */
				if (!IS_NPC(pet))
					continue;
				sendToChar(ch, "%8d - %s\r\n", PET_PRICE(pet), GET_NAME(pet));
			}
			return (TRUE);
		} else if (CMD_IS("buy", cmd)) {

			twoArguments(argument, buf, petName);

			if ((pet = getCharRoom(buf.toString(), null, petRoom)) == null || !IS_NPC(pet)) {
				sendToChar(ch, "There is no such pet!\r\n");
				return (TRUE);
			}
			if (GET_GOLD(ch) < PET_PRICE(pet)) {
				sendToChar(ch, "You don't have enough gold!\r\n");
				return (TRUE);
			}
			GET_GOLD(ch, GET_GOLD(ch) - PET_PRICE(pet));

			pet = Db.readMobile(GET_MOB_RNUM(pet), Db.REAL);
			GET_EXP(pet, 0);
			pet.setAffectFlag(AffectFlag.CHARM);

			if (petName.length() != 0) {
				String nb = Printf.format("%s %s", pet.player.name, petName);
				/* free(pet->player.name); don't free the prototype! */
				pet.player.name = strlcpyCopy(nb, MAX_STRING_LENGTH);

				nb = Printf.format("%sA small sign on a chain around the neck says 'My name is %s'\r\n",
					pet.player.description, petName);
				/* free(pet->player.description); don't free the prototype! */
				pet.player.description = strlcpyCopy(nb, MAX_STRING_LENGTH);
			}
			charToRoom(pet, IN_ROOM(ch));
			addFollower(pet, ch);

			/* Be certain that pets can't get/carry/use/wield/wear items */
			IS_CARRYING_W(pet, 1000);
			IS_CARRYING_N(pet, 100);

			sendToChar(ch, "May you enjoy your pet.\r\n");
			act("$n buys $N as a pet.", FALSE, ch, null, pet, TO_ROOM);

			return (TRUE);
		}

		/* All commands except list and buy */
		return (FALSE);
	};

	/* ********************************************************************
	*  Special procedures for objects                                     *
	******************************************************************** */

	public static final Special bank = (ch, me, cmd, argument) -> {
		int amount;

		if (CMD_IS("balance", cmd)) {
			if (GET_BANK_GOLD(ch) > 0)
				sendToChar(ch, "Your current balance is %d coins.\r\n", GET_BANK_GOLD(ch));
			else
				sendToChar(ch, "You currently have no money deposited.\r\n");
			return (TRUE);
		} else if (CMD_IS("deposit", cmd)) {
			if ((amount = Db.atoi(argument)) <= 0) {
				sendToChar(ch, "How much do you want to deposit?\r\n");
				return (TRUE);
			}
			if (GET_GOLD(ch) < amount) {
				sendToChar(ch, "You don't have that many coins!\r\n");
				return (TRUE);
			}
			GET_GOLD(ch, GET_GOLD(ch) - amount);
			GET_BANK_GOLD(ch, GET_BANK_GOLD(ch) + amount);
			sendToChar(ch, "You deposit %d coins.\r\n", amount);
			act("$n makes a bank transaction.", TRUE, ch, null, null, TO_ROOM);
			return (TRUE);
		} else if (CMD_IS("withdraw", cmd)) {
			if ((amount = Db.atoi(argument)) <= 0) {
				sendToChar(ch, "How much do you want to withdraw?\r\n");
				return (TRUE);
			}
			if (GET_BANK_GOLD(ch) < amount) {
				sendToChar(ch, "You don't have that many coins deposited!\r\n");
				return (TRUE);
			}
			GET_GOLD(ch, GET_GOLD(ch) + amount);
			GET_BANK_GOLD(ch, GET_BANK_GOLD(ch) - amount);
			sendToChar(ch, "You withdraw %d coins.\r\n", amount);
			act("$n makes a bank transaction.", TRUE, ch, null, null, TO_ROOM);
			return (TRUE);
		} else
			return (FALSE);
	};
}
