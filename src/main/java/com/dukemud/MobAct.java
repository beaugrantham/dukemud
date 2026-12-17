// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): mobact.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: mobact.c                                      Part of CircleMUD *
// *  Usage: Functions for generating intelligent (?) behavior in mobiles    *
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
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.Handler.*;

/** Port of mobact.c: functions for generating intelligent (?) behavior in mobiles. */
public final class MobAct {
	private MobAct() {}

	public static final MobFlag[] MOB_AGGR_TO_ALIGN = { MobFlag.AGGR_EVIL, MobFlag.AGGR_NEUTRAL, MobFlag.AGGR_GOOD };

	public static void mobileActivity() {
		CharData ch, nextCh, vict;
		ObjData obj, bestObj;
		Direction door;
		int max;
		boolean found;
		MemoryRec names;

		for (ch = Db.characterList; ch != null; ch = nextCh) {
			nextCh = ch.next;

			if (!IS_MOB(ch))
				continue;

			/* Examine call for special procedure */
			if (ch.isMobFlagged(MobFlag.SPEC) && Comm.noSpecials == 0) {
				if (Db.mobIndex[GET_MOB_RNUM(ch)].func == null) {
					log("SYSERR: %s (#%d): Attempting to call non-existing mob function.",
							ch.getName(), GET_MOB_VNUM(ch));
					ch.removeMobFlag(MobFlag.SPEC);
				} else {
					String actbuf = "";
					if (Db.mobIndex[GET_MOB_RNUM(ch)].func.call(ch, ch, 0, actbuf) != 0)
						continue;		/* go to next char */
				}
			}

			/* If the mob has no specproc, do the default actions */
			if (ch.getFighting() != null || !ch.isAwake())
				continue;

			/* Scavenger (picking up objects) */
			if (ch.isMobFlagged(MobFlag.SCAVENGER))
				if (Db.world[ch.getInRoom()].contents != null && randNumber(0, 10) == 0) {
					max = 1;
					bestObj = null;
					for (obj = Db.world[ch.getInRoom()].contents; obj != null; obj = obj.nextContent)
						if (CAN_GET_OBJ(ch, obj) && GET_OBJ_COST(obj) > max) {
							bestObj = obj;
							max = GET_OBJ_COST(obj);
						}
					if (bestObj != null) {
						objFromRoom(bestObj);
						objToChar(bestObj, ch);
						Comm.act("$n gets $p.", FALSE, ch, bestObj, null, Comm.TO_ROOM);
					}
				}

			/* Mob Movement */
			if (!ch.isMobFlagged(MobFlag.SENTINEL) && (ch.getPos() == Position.STANDING) &&
					((door = Direction.fromValue(randNumber(0, 18))) != null) && CAN_GO(ch, door) &&
					!Db.world[EXIT(ch, door).toRoom].isFlagged(RoomFlag.NOMOB, RoomFlag.DEATH) &&
					(!ch.isMobFlagged(MobFlag.STAY_ZONE) ||
					(Db.world[EXIT(ch, door).toRoom].zone == Db.world[ch.getInRoom()].zone))) {
				ActMovement.performMove(ch, door, 1);
			}

			/* Aggressive Mobs */
			if (ch.isMobFlagged(MobFlag.AGGRESSIVE) || ch.isMobFlagged(MOB_AGGR_TO_ALIGN)) {
				found = false;
				for (vict = Db.world[ch.getInRoom()].people; vict != null && !found; vict = vict.nextInRoom) {
					if (vict.isNpc() || !CAN_SEE(ch, vict) || vict.isPrefFlagged(PrefFlag.NOHASSLE))
						continue;

					if (ch.isMobFlagged(MobFlag.WIMPY) && vict.isAwake())
						continue;

					if (ch.isMobFlagged(MobFlag.AGGRESSIVE) ||
							(ch.isMobFlagged(MobFlag.AGGR_EVIL) && vict.isEvil()) ||
							(ch.isMobFlagged(MobFlag.AGGR_NEUTRAL) && vict.isNeutral()) ||
							(ch.isMobFlagged(MobFlag.AGGR_GOOD) && vict.isGood())) {

						/* Can a master successfully control the charmed monster? */
						if (aggressiveMobOnALeash(ch, ch.master, vict))
							continue;

						Fight.hit(ch, vict, Spells.TYPE_UNDEFINED);
						found = true;
					}
				}
			}

			/* Mob Memory */
			if (ch.isMobFlagged(MobFlag.MEMORY) && MEMORY(ch) != null) {
				found = false;
				for (vict = Db.world[ch.getInRoom()].people; vict != null && !found; vict = vict.nextInRoom) {
					if (vict.isNpc() || !CAN_SEE(ch, vict) || vict.isPrefFlagged(PrefFlag.NOHASSLE))
						continue;

					for (names = MEMORY(ch); names != null && !found; names = names.next) {
						if (names.id != vict.getIdnum())
							continue;

						/* Can a master successfully control the charmed monster? */
						if (aggressiveMobOnALeash(ch, ch.master, vict))
							continue;

						found = true;
						Comm.act("'Hey!  You're the fiend that attacked me!!!', exclaims $n.", FALSE, ch, null, null, Comm.TO_ROOM);
						Fight.hit(ch, vict, Spells.TYPE_UNDEFINED);
					}
				}
			}

			/*
			 * Charmed Mob Rebellion
			 *
			 * In order to rebel, there need to be more charmed monsters
			 * than the person can feasibly control at a time.  Then the
			 * mobiles have a chance based on the charisma of their leader.
			 *
			 * 1-4 = 0, 5-7 = 1, 8-10 = 2, 11-13 = 3, 14-16 = 4, 17-19 = 5, etc.
			 */
			if (ch.isAffectFlagged(AffectFlag.CHARM) && ch.master != null && numFollowersCharmed(ch.master) > (ch.master.getCha() - 2) / 3) {
				if (!aggressiveMobOnALeash(ch, ch.master, ch.master)) {
					if (CAN_SEE(ch, ch.master) && !ch.master.isPrefFlagged(PrefFlag.NOHASSLE))
						Fight.hit(ch, ch.master, Spells.TYPE_UNDEFINED);
					stopFollower(ch);
				}
			}

			/* Helper Mobs */
			if (ch.isMobFlagged(MobFlag.HELPER) && !ch.isAffectFlagged(AffectFlag.BLIND, AffectFlag.CHARM)) {
				found = false;
				for (vict = Db.world[ch.getInRoom()].people; vict != null && !found; vict = vict.nextInRoom) {
					if (ch == vict || !vict.isNpc() || vict.getFighting() == null)
						continue;
					if ((vict.getFighting()).isNpc() || ch == vict.getFighting())
						continue;

					Comm.act("$n jumps to the aid of $N!", FALSE, ch, null, vict, Comm.TO_ROOM);
					Fight.hit(ch, vict.getFighting(), Spells.TYPE_UNDEFINED);
					found = true;
				}
			}

			/* Add new mobile actions here */

		}				/* end for() */
	}

	/* Mob Memory Routines */

	/* make ch remember victim */
	public static void remember(CharData ch, CharData victim) {
		MemoryRec tmp;
		boolean present = false;

		if (!ch.isNpc() || victim.isNpc() || victim.isPrefFlagged(PrefFlag.NOHASSLE))
			return;

		for (tmp = MEMORY(ch); tmp != null && !present; tmp = tmp.next)
			if (tmp.id == victim.getIdnum())
				present = true;

		if (!present) {
			tmp = new MemoryRec();
			tmp.next = MEMORY(ch);
			tmp.id = victim.getIdnum();
			MEMORY(ch, tmp);
		}
	}

	/* make ch forget victim */
	public static void forget(CharData ch, CharData victim) {
		MemoryRec curr, prev = null;

		if ((curr = MEMORY(ch)) == null)
			return;

		while (curr != null && curr.id != victim.getIdnum()) {
			prev = curr;
			curr = curr.next;
		}

		if (curr == null)
			return;			/* person wasn't there at all. */

		if (curr == MEMORY(ch))
			MEMORY(ch, curr.next);
		else
			prev.next = curr.next;
	}

	/* erase ch's memory */
	public static void clearMemory(CharData ch) {
		MEMORY(ch, null);
	}

	private static int snarlCmd;		/* static local in aggressive_mob_on_a_leash */

	/*
	 * An aggressive mobile wants to attack something.  If
	 * they're under the influence of mind altering PC, then
	 * see if their master can talk them out of it, eye them
	 * down, or otherwise intimidate the slave.
	 */
	public static boolean aggressiveMobOnALeash(CharData slave, CharData master, CharData attack) {
		int dieroll;

		if (master == null || !slave.isAffectFlagged(AffectFlag.CHARM))
			return false;

		if (snarlCmd == 0)
			snarlCmd = Interpreter.findCommand("snarl");

		/* Sit. Down boy! HEEEEeeeel! */
		dieroll = randNumber(1, 20);
		if (dieroll != 1 && (dieroll == 20 || dieroll > 10 - master.getCha() + slave.getInt())) {
			if (snarlCmd > 0 && attack != null && randNumber(0, 3) == 0) {
				String victbuf = attack.getName();
				if (victbuf.length() > MAX_NAME_LENGTH)
					victbuf = victbuf.substring(0, MAX_NAME_LENGTH);

				ActSocial.doAction(slave, victbuf, snarlCmd, 0);
			}

			/* Success! But for how long? Hehe. */
			return true;
		}

		/* So sorry, now you're a player killer... Tsk tsk. */
		return false;
	}
}
