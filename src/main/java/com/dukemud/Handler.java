// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): handler.c, handler.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: handler.c                                     Part of CircleMUD *
// *  Usage: internal funcs: moving and finding chars/objs                   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: handler.h                                     Part of CircleMUD *
// *  Usage: header file: prototypes of handling and utility functions       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.Spells.*;
import static com.dukemud.Db.*;

/**
 * Port of CircleMUD 3.1 handler.h / handler.c.
 *
 * Pointer-to-pointer / pointer-to-int parameters
 * become StrRef / IntRef / one-element arrays.
 */
public final class Handler {
	private Handler() {}

	/* find all dots */
	public static final int FIND_INDIV = 0;
	public static final int FIND_ALL = 1;
	public static final int FIND_ALLDOT = 2;
	/* Generic Find */
	public static final int FIND_CHAR_ROOM = (1 << 0);
	public static final int FIND_CHAR_WORLD = (1 << 1);
	public static final int FIND_OBJ_INV = (1 << 2);
	public static final int FIND_OBJ_ROOM = (1 << 3);
	public static final int FIND_OBJ_WORLD = (1 << 4);
	public static final int FIND_OBJ_EQUIP = (1 << 5);

	public static String fname(String namelist) {
		StringBuilder holder = new StringBuilder();
		for (int i = 0; i < namelist.length(); i++) {
			char c = namelist.charAt(i);
			if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')))	/* isalpha() in the C locale */
				break;
			if (holder.length() >= 29)	/* static char holder[30] */
				break;
			holder.append(c);
		}
		return holder.toString();
	}

	/* extractions_pending lives in handler.c / db.c's extern list */
	public static int extractionsPending = 0;

	public static int isname(String str, String namelist) {
		int curname = 0, curstr;
		int nl = namelist.length();

		for (;;) {
			for (curstr = 0;; curstr++, curname++) {
				char cs = curstr < str.length() ? str.charAt(curstr) : 0;
				char cn = curname < nl ? namelist.charAt(curname) : 0;
				if (cs == 0 && !isalpha(cn))
					return 1;

				if (cn == 0)
					return 0;

				if (cs == 0 || cn == ' ')
					break;

				if (LOWER(cs) != LOWER(cn))
					break;
			}

			/* skip to next name */
			while (curname < nl && isalpha(namelist.charAt(curname)))
				curname++;
			if (curname >= nl)
				return 0;
			curname++;			/* first char of new name */
		}
	}

	public static void affectModify(CharData ch, ApplyType loc, int mod, Flags<AffectFlag> bitv, boolean add) {
		/* byte loc, sbyte mod: callers pass values that fit */
		mod = (byte) mod;
		if (add)
			ch.affectFlags(ch.affectFlags().with(bitv));
		else {
			ch.affectFlags(ch.affectFlags().without(bitv));
			mod = -mod;
		}

		switch (loc) {
		case NONE:
			break;

		case STR:
			GET_STR(ch, GET_STR(ch) + mod);
			break;
		case DEX:
			GET_DEX(ch, GET_DEX(ch) + mod);
			break;
		case INT:
			GET_INT(ch, GET_INT(ch) + mod);
			break;
		case WIS:
			GET_WIS(ch, GET_WIS(ch) + mod);
			break;
		case CON:
			GET_CON(ch, GET_CON(ch) + mod);
			break;
		case CHA:
			GET_CHA(ch, GET_CHA(ch) + mod);
			break;

		case CLASS:
			/* ??? GET_CLASS(ch) += mod; */
			break;

		case LEVEL:
			/* ??? GET_LEVEL(ch) += mod; */
			break;

		case AGE:
			ch.player.time.birth -= ((long) mod * SECS_PER_MUD_YEAR);
			break;

		case CHAR_WEIGHT:
			GET_WEIGHT(ch, GET_WEIGHT(ch) + mod);
			break;

		case CHAR_HEIGHT:
			GET_HEIGHT(ch, GET_HEIGHT(ch) + mod);
			break;

		case MANA:
			GET_MAX_MANA(ch, GET_MAX_MANA(ch) + mod);
			break;

		case HIT:
			GET_MAX_HIT(ch, GET_MAX_HIT(ch) + mod);
			break;

		case MOVE:
			GET_MAX_MOVE(ch, GET_MAX_MOVE(ch) + mod);
			break;

		case GOLD:
			break;

		case EXP:
			break;

		case AC:
			GET_AC(ch, GET_AC(ch) + mod);
			break;

		case HITROLL:
			GET_HITROLL(ch, GET_HITROLL(ch) + mod);
			break;

		case DAMROLL:
			GET_DAMROLL(ch, GET_DAMROLL(ch) + mod);
			break;

		case SAVING_PARA:
			GET_SAVE(ch, SAVING_PARA, GET_SAVE(ch, SAVING_PARA) + mod);
			break;

		case SAVING_ROD:
			GET_SAVE(ch, SAVING_ROD, GET_SAVE(ch, SAVING_ROD) + mod);
			break;

		case SAVING_PETRI:
			GET_SAVE(ch, SAVING_PETRI, GET_SAVE(ch, SAVING_PETRI) + mod);
			break;

		case SAVING_BREATH:
			GET_SAVE(ch, SAVING_BREATH, GET_SAVE(ch, SAVING_BREATH) + mod);
			break;

		case SAVING_SPELL:
			GET_SAVE(ch, SAVING_SPELL, GET_SAVE(ch, SAVING_SPELL) + mod);
			break;

		default:
			log("SYSERR: Unknown apply adjust %d attempt (%s, affect_modify).", loc, "handler.c");
			break;

		} /* switch */
	}

	/* This updates a character by subtracting everything he is affected by */
	/* restoring original abilities, and then affecting all again           */
	public static void affectTotal(CharData ch) {
		AffectedType af;
		int i, j;

		for (i = 0; i < NUM_WEARS; i++) {
			if (GET_EQ(ch, i) != null)
				for (j = 0; j < MAX_OBJ_AFFECT; j++)
					affectModify(ch, GET_EQ(ch, i).affected[j].location,
						GET_EQ(ch, i).affected[j].modifier,
						GET_EQ(ch, i).affectFlags(), false);
		}

		for (af = ch.affected; af != null; af = af.next)
			affectModify(ch, af.location, af.modifier, af.flags(), false);

		ch.affAbils = Db.copyAbils(ch.realAbils);

		for (i = 0; i < NUM_WEARS; i++) {
			if (GET_EQ(ch, i) != null)
				for (j = 0; j < MAX_OBJ_AFFECT; j++)
					affectModify(ch, GET_EQ(ch, i).affected[j].location,
						GET_EQ(ch, i).affected[j].modifier,
						GET_EQ(ch, i).affectFlags(), true);
		}

		for (af = ch.affected; af != null; af = af.next)
			affectModify(ch, af.location, af.modifier, af.flags(), true);

		/* Make certain values are between 0..25, not < 0 and not > 25! */

		i = (IS_NPC(ch) || GET_LEVEL(ch) >= LVL_GRGOD) ? 25 : 18;

		GET_DEX(ch, MAX(0, MIN(GET_DEX(ch), i)));
		GET_INT(ch, MAX(0, MIN(GET_INT(ch), i)));
		GET_WIS(ch, MAX(0, MIN(GET_WIS(ch), i)));
		GET_CON(ch, MAX(0, MIN(GET_CON(ch), i)));
		GET_CHA(ch, MAX(0, MIN(GET_CHA(ch), i)));
		GET_STR(ch, MAX(0, GET_STR(ch)));

		if (IS_NPC(ch)) {
			GET_STR(ch, MIN(GET_STR(ch), i));
		} else {
			if (GET_STR(ch) > 18) {
				i = GET_ADD(ch) + ((GET_STR(ch) - 18) * 10);
				GET_ADD(ch, MIN(i, 100));
				GET_STR(ch, 18);
			}
		}
	}

	/* Insert an affect_type in a char_data structure
	   Automatically sets apropriate bits and apply's */
	public static void affectToChar(CharData ch, AffectedType af) {
		AffectedType affectedAlloc = new AffectedType();

		affectedAlloc.type = af.type;
		affectedAlloc.duration = af.duration;
		affectedAlloc.modifier = af.modifier;
		affectedAlloc.location = af.location;
		affectedAlloc.bitvector = af.bitvector;
		affectedAlloc.next = ch.affected;
		ch.affected = affectedAlloc;

		affectModify(ch, af.location, af.modifier, af.flags(), true);
		affectTotal(ch);
	}

	/*
	 * Remove an affected_type structure from a char (called when duration
	 * reaches zero). Pointer *af must never be NIL!  Frees mem and calls
	 * affect_location_apply
	 */
	public static void affectRemove(CharData ch, AffectedType af) {
		AffectedType temp;

		if (ch.affected == null) {
			coreDump();
			return;
		}

		affectModify(ch, af.location, af.modifier, af.flags(), false);
		/* REMOVE_FROM_LIST(af, ch->affected, next); */
		if (af == ch.affected)
			ch.affected = af.next;
		else {
			temp = ch.affected;
			while (temp != null && temp.next != af)
				temp = temp.next;
			if (temp != null)
				temp.next = af.next;
		}
		affectTotal(ch);
	}

	/* Call affect_remove with every spell of spelltype "skill" */
	public static void affectFromChar(CharData ch, int type) {
		AffectedType hjp, next;

		for (hjp = ch.affected; hjp != null; hjp = next) {
			next = hjp.next;
			if (hjp.type == type)
				affectRemove(ch, hjp);
		}
	}

	/*
	 * Return TRUE if a char is affected by a spell (SPELL_XXX),
	 * FALSE indicates not affected.
	 */
	public static boolean affectedBySpell(CharData ch, int type) {
		AffectedType hjp;

		for (hjp = ch.affected; hjp != null; hjp = hjp.next)
			if (hjp.type == type)
				return true;

		return false;
	}

	public static void affectJoin(CharData ch, AffectedType af,
			boolean addDur, boolean avgDur, boolean addMod, boolean avgMod) {
		AffectedType hjp, next;
		boolean found = false;

		for (hjp = ch.affected; !found && hjp != null; hjp = next) {
			next = hjp.next;

			if ((hjp.type == af.type) && (hjp.location == af.location)) {
				if (addDur)
					af.duration += hjp.duration;
				if (avgDur)
					af.duration /= 2;

				if (addMod)
					af.modifier += hjp.modifier;
				if (avgMod)
					af.modifier /= 2;

				affectRemove(ch, hjp);
				affectToChar(ch, af);
				found = true;
			}
		}
		if (!found)
			affectToChar(ch, af);
	}

	/* move a player out of a room */
	public static void charFromRoom(CharData ch) {
		CharData temp;

		if (ch == null || IN_ROOM(ch) == NOWHERE) {
			log("SYSERR: NULL character or NOWHERE in %s, char_from_room", "handler.c");
			exit(1);
		}

		if (FIGHTING(ch) != null)
			Fight.stopFighting(ch);

		if (GET_EQ(ch, WearPosition.LIGHT) != null)
			if (GET_OBJ_TYPE(GET_EQ(ch, WearPosition.LIGHT)) == ItemType.LIGHT)
				if (GET_OBJ_VAL(GET_EQ(ch, WearPosition.LIGHT), 2) != 0)	/* Light is ON */
					world[IN_ROOM(ch)].light--;

		/* REMOVE_FROM_LIST(ch, world[IN_ROOM(ch)].people, next_in_room); */
		RoomData rm = world[IN_ROOM(ch)];
		if (ch == rm.people)
			rm.people = ch.nextInRoom;
		else {
			temp = rm.people;
			while (temp != null && temp.nextInRoom != ch)
				temp = temp.nextInRoom;
			if (temp != null)
				temp.nextInRoom = ch.nextInRoom;
		}
		IN_ROOM(ch, NOWHERE);
		ch.nextInRoom = null;
	}

	/* place a character in a room */
	public static void charToRoom(CharData ch, int room) {
		if (ch == null || room == NOWHERE || room > topOfWorld)
			log("SYSERR: Illegal value(s) passed to char_to_room. (Room: %d/%d Ch: %p",
				room, topOfWorld, ch);
		else {
			ch.nextInRoom = world[room].people;
			world[room].people = ch;
			IN_ROOM(ch, room);

			if (GET_EQ(ch, WearPosition.LIGHT) != null)
				if (GET_OBJ_TYPE(GET_EQ(ch, WearPosition.LIGHT)) == ItemType.LIGHT)
					if (GET_OBJ_VAL(GET_EQ(ch, WearPosition.LIGHT), 2) != 0)	/* Light ON */
						world[room].light++;

			/* Stop fighting now, if we left. */
			if (FIGHTING(ch) != null && IN_ROOM(ch) != IN_ROOM(FIGHTING(ch))) {
				Fight.stopFighting(FIGHTING(ch));
				Fight.stopFighting(ch);
			}
		}
	}

	/* give an object to a char   */
	public static void objToChar(ObjData object, CharData ch) {
		if (object != null && ch != null) {
			object.nextContent = ch.carrying;
			ch.carrying = object;
			object.carriedBy = ch;
			object.inRoom = NOWHERE;
			IS_CARRYING_W(ch, IS_CARRYING_W(ch) + GET_OBJ_WEIGHT(object));
			IS_CARRYING_N(ch, IS_CARRYING_N(ch) + 1);

			/* set flag for crash-save system, but not on mobs! */
			if (!IS_NPC(ch))
				ch.setPlayerFlag(PlayerFlag.CRASH);
		} else
			log("SYSERR: NULL obj (%p) or char (%p) passed to obj_to_char.", object, ch);
	}

	/* take an object from a char */
	public static void objFromChar(ObjData object) {
		ObjData temp;

		if (object == null) {
			log("SYSERR: NULL object passed to obj_from_char.");
			return;
		}
		/* REMOVE_FROM_LIST(object, object->carried_by->carrying, next_content); */
		CharData cb = object.carriedBy;
		if (object == cb.carrying)
			cb.carrying = object.nextContent;
		else {
			temp = cb.carrying;
			while (temp != null && temp.nextContent != object)
				temp = temp.nextContent;
			if (temp != null)
				temp.nextContent = object.nextContent;
		}

		/* set flag for crash-save system, but not on mobs! */
		if (!IS_NPC(object.carriedBy))
			object.carriedBy.setPlayerFlag(PlayerFlag.CRASH);

		IS_CARRYING_W(object.carriedBy, IS_CARRYING_W(object.carriedBy) - GET_OBJ_WEIGHT(object));
		IS_CARRYING_N(object.carriedBy, IS_CARRYING_N(object.carriedBy) - 1);
		object.carriedBy = null;
		object.nextContent = null;
	}

	/* Return the effect of a piece of armor in position eq_pos */
	public static int applyAc(CharData ch, WearPosition eqPos) {
		int factor;

		if (GET_EQ(ch, eqPos) == null) {
			coreDump();
			return 0;
		}

		if (!(GET_OBJ_TYPE(GET_EQ(ch, eqPos)) == ItemType.ARMOR))
			return 0;

		switch (eqPos) {

		case BODY:
			factor = 3;
			break;			/* 30% */
		case HEAD:
			factor = 2;
			break;			/* 20% */
		case LEGS:
			factor = 2;
			break;			/* 20% */
		default:
			factor = 1;
			break;			/* all others 10% */
		}

		return factor * GET_OBJ_VAL(GET_EQ(ch, eqPos), 0);
	}

	public static int invalidAlign(CharData ch, ObjData obj) {
		if (obj.isExtraFlagged(ObjExtraFlag.ANTI_EVIL) && IS_EVIL(ch))
			return TRUE;
		if (obj.isExtraFlagged(ObjExtraFlag.ANTI_GOOD) && IS_GOOD(ch))
			return TRUE;
		if (obj.isExtraFlagged(ObjExtraFlag.ANTI_NEUTRAL) && IS_NEUTRAL(ch))
			return TRUE;
		return FALSE;
	}

	public static void equipChar(CharData ch, ObjData obj, WearPosition pos) {
		int j;

		if (pos == null) {
			coreDump();
			return;
		}

		if (GET_EQ(ch, pos) != null) {
			log("SYSERR: Char is already equipped: %s, %s", GET_NAME(ch),
				obj.shortDescription);
			return;
		}
		if (obj.carriedBy != null) {
			log("SYSERR: EQUIP: Obj is carried_by when equip.");
			return;
		}
		if (obj.inRoom != NOWHERE) {
			log("SYSERR: EQUIP: Obj is in_room when equip.");
			return;
		}
		if (invalidAlign(ch, obj) != 0 || PlayerClass.invalidClass(ch, obj) != 0) {
			Comm.act("You are zapped by $p and instantly let go of it.", FALSE, ch, obj, null, Comm.TO_CHAR);
			Comm.act("$n is zapped by $p and instantly lets go of it.", FALSE, ch, obj, null, Comm.TO_ROOM);
			/* Changed to drop in inventory instead of the ground. */
			objToChar(obj, ch);
			return;
		}

		GET_EQ(ch, pos, obj);
		obj.wornBy = ch;
		obj.wornOn = pos.value();

		if (GET_OBJ_TYPE(obj) == ItemType.ARMOR)
			GET_AC(ch, GET_AC(ch) - applyAc(ch, pos));

		if (IN_ROOM(ch) != NOWHERE) {
			if (pos == WearPosition.LIGHT && GET_OBJ_TYPE(obj) == ItemType.LIGHT)
				if (GET_OBJ_VAL(obj, 2) != 0)	/* if light is ON */
					world[IN_ROOM(ch)].light++;
		} else
			log("SYSERR: IN_ROOM(ch) = NOWHERE when equipping char %s.", GET_NAME(ch));

		for (j = 0; j < MAX_OBJ_AFFECT; j++)
			affectModify(ch, obj.affected[j].location,
				obj.affected[j].modifier,
				obj.affectFlags(), true);

		affectTotal(ch);
	}

	public static ObjData unequipChar(CharData ch, WearPosition pos) {
		int j;
		ObjData obj;

		if (pos == null || GET_EQ(ch, pos) == null) {
			coreDump();
			return null;
		}

		obj = GET_EQ(ch, pos);
		obj.wornBy = null;
		obj.wornOn = -1;

		if (GET_OBJ_TYPE(obj) == ItemType.ARMOR)
			GET_AC(ch, GET_AC(ch) + applyAc(ch, pos));

		if (IN_ROOM(ch) != NOWHERE) {
			if (pos == WearPosition.LIGHT && GET_OBJ_TYPE(obj) == ItemType.LIGHT)
				if (GET_OBJ_VAL(obj, 2) != 0)	/* if light is ON */
					world[IN_ROOM(ch)].light--;
		} else
			log("SYSERR: IN_ROOM(ch) = NOWHERE when unequipping char %s.", GET_NAME(ch));

		GET_EQ(ch, pos, null);

		for (j = 0; j < MAX_OBJ_AFFECT; j++)
			affectModify(ch, obj.affected[j].location,
				obj.affected[j].modifier,
				obj.affectFlags(), false);

		affectTotal(ch);

		return obj;
	}

	/* "2.sword": strips the "2." from name, returns 2 (1 if no dot, 0 if prefix not numeric) */
	public static int getNumber(StrRef name) {
		int i;
		String number;
		String nm = name.get();
		int ppos;

		if ((ppos = nm.indexOf('.')) >= 0) {
			number = strlcpyCopy(nm.substring(0, ppos), MAX_INPUT_LENGTH);
			name.set(nm.substring(ppos + 1));

			for (i = 0; i < number.length(); i++)
				if (!isdigit(number.charAt(i)))
					return 0;

			return atoi(number);
		}
		return 1;
	}

	/* a StrRef over a local String, for the "get_number(&name)" idiom */
	private static StrRef box(String s) {
		final String[] h = { s };
		return StrRef.of(() -> h[0], v -> h[0] = v);
	}

	/* Search a given list for an object number, and return a ptr to that obj */
	public static ObjData getObjInListNum(int num, ObjData list) {
		ObjData i;

		for (i = list; i != null; i = i.nextContent)
			if (GET_OBJ_RNUM(i) == num)
				return i;

		return null;
	}

	/* search the entire world for an object number, and return a pointer  */
	public static ObjData getObjNum(int nr) {
		ObjData i;

		for (i = objectList; i != null; i = i.next)
			if (GET_OBJ_RNUM(i) == nr)
				return i;

		return null;
	}

	/* search a room for a char, and return a pointer if found..  */
	public static CharData getCharRoom(String name, IntRef number, int room) {
		CharData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		if (number.value == 0)
			return null;

		for (i = world[room].people; i != null && number.value != 0; i = i.nextInRoom)
			if (isname(name, i.player.name) != 0)
				if (--number.value == 0)
					return i;

		return null;
	}

	/* search all over the world for a char num, and return a pointer if found */
	public static CharData getCharNum(int nr) {
		CharData i;

		for (i = characterList; i != null; i = i.next)
			if (GET_MOB_RNUM(i) == nr)
				return i;

		return null;
	}

	/* put an object in a room */
	public static void objToRoom(ObjData object, int room) {
		if (object == null || room == NOWHERE || room > topOfWorld)
			log("SYSERR: Illegal value(s) passed to obj_to_room. (Room #%d/%d, obj %p)",
				room, topOfWorld, object);
		else {
			object.nextContent = world[room].contents;
			world[room].contents = object;
			object.inRoom = room;
			object.carriedBy = null;
			if (Db.world[room].isFlagged(RoomFlag.HOUSE))
				Db.world[room].setFlag(RoomFlag.HOUSE_CRASH);
		}
	}

	/* Take an object from a room */
	public static void objFromRoom(ObjData object) {
		ObjData temp;

		if (object == null || object.inRoom == NOWHERE) {
			log("SYSERR: NULL object (%p) or obj not in a room (%d) passed to obj_from_room",
				object, object == null ? 0 : object.inRoom);
			return;
		}

		/* REMOVE_FROM_LIST(object, world[IN_ROOM(object)].contents, next_content); */
		RoomData rm = world[object.inRoom];
		if (object == rm.contents)
			rm.contents = object.nextContent;
		else {
			temp = rm.contents;
			while (temp != null && temp.nextContent != object)
				temp = temp.nextContent;
			if (temp != null)
				temp.nextContent = object.nextContent;
		}

		if (Db.world[object.inRoom].isFlagged(RoomFlag.HOUSE))
			Db.world[object.inRoom].setFlag(RoomFlag.HOUSE_CRASH);
		object.inRoom = NOWHERE;
		object.nextContent = null;
	}

	/* put an object in an object (quaint)  */
	public static void objToObj(ObjData obj, ObjData objTo) {
		ObjData tmpObj;

		if (obj == null || objTo == null || obj == objTo) {
			log("SYSERR: NULL object (%p) or same source (%p) and target (%p) obj passed to obj_to_obj.",
				obj, obj, objTo);
			return;
		}

		obj.nextContent = objTo.contains;
		objTo.contains = obj;
		obj.inObj = objTo;

		for (tmpObj = obj.inObj; tmpObj.inObj != null; tmpObj = tmpObj.inObj)
			GET_OBJ_WEIGHT(tmpObj, GET_OBJ_WEIGHT(tmpObj) + GET_OBJ_WEIGHT(obj));

		/* top level object.  Subtract weight from inventory if necessary. */
		GET_OBJ_WEIGHT(tmpObj, GET_OBJ_WEIGHT(tmpObj) + GET_OBJ_WEIGHT(obj));
		if (tmpObj.carriedBy != null)
			IS_CARRYING_W(tmpObj.carriedBy, IS_CARRYING_W(tmpObj.carriedBy) + GET_OBJ_WEIGHT(obj));
	}

	/* remove an object from an object */
	public static void objFromObj(ObjData obj) {
		ObjData temp, objFrom;

		if (obj.inObj == null) {
			log("SYSERR: (%s): trying to illegally extract obj from obj.", "handler.c");
			return;
		}
		objFrom = obj.inObj;
		/* REMOVE_FROM_LIST(obj, obj_from->contains, next_content); */
		if (obj == objFrom.contains)
			objFrom.contains = obj.nextContent;
		else {
			temp = objFrom.contains;
			while (temp != null && temp.nextContent != obj)
				temp = temp.nextContent;
			if (temp != null)
				temp.nextContent = obj.nextContent;
		}

		/* Subtract weight from containers container */
		for (temp = obj.inObj; temp.inObj != null; temp = temp.inObj)
			GET_OBJ_WEIGHT(temp, GET_OBJ_WEIGHT(temp) - GET_OBJ_WEIGHT(obj));

		/* Subtract weight from char that carries the object */
		GET_OBJ_WEIGHT(temp, GET_OBJ_WEIGHT(temp) - GET_OBJ_WEIGHT(obj));
		if (temp.carriedBy != null)
			IS_CARRYING_W(temp.carriedBy, IS_CARRYING_W(temp.carriedBy) - GET_OBJ_WEIGHT(obj));

		obj.inObj = null;
		obj.nextContent = null;
	}

	/* Set all carried_by to point to new owner */
	public static void objectListNewOwner(ObjData list, CharData ch) {
		if (list != null) {
			objectListNewOwner(list.contains, ch);
			objectListNewOwner(list.nextContent, ch);
			list.carriedBy = ch;
		}
	}

	/* Extract an object from the world */
	public static void extractObj(ObjData obj) {
		ObjData temp;

		if (obj.wornBy != null)
			if (unequipChar(obj.wornBy, WearPosition.fromValue(obj.wornOn)) != obj)
				log("SYSERR: Inconsistent worn_by and worn_on pointers!!");
		if (obj.inRoom != NOWHERE)
			objFromRoom(obj);
		else if (obj.carriedBy != null)
			objFromChar(obj);
		else if (obj.inObj != null)
			objFromObj(obj);

		/* Get rid of the contents of the object, as well. */
		while (obj.contains != null)
			extractObj(obj.contains);

		/* REMOVE_FROM_LIST(obj, object_list, next); */
		if (obj == objectList)
			objectList = obj.next;
		else {
			temp = objectList;
			while (temp != null && temp.next != obj)
				temp = temp.next;
			if (temp != null)
				temp.next = obj.next;
		}

		if (GET_OBJ_RNUM(obj) != NOTHING)
			objIndex[GET_OBJ_RNUM(obj)].number--;
		freeObj(obj);
	}

	public static void updateObject(ObjData obj, int use) {
		if (GET_OBJ_TIMER(obj) > 0)
			GET_OBJ_TIMER(obj, GET_OBJ_TIMER(obj) - use);
		if (obj.contains != null)
			updateObject(obj.contains, use);
		if (obj.nextContent != null)
			updateObject(obj.nextContent, use);
	}

	public static void updateCharObjects(CharData ch) {
		int i;

		if (GET_EQ(ch, WearPosition.LIGHT) != null)
			if (GET_OBJ_TYPE(GET_EQ(ch, WearPosition.LIGHT)) == ItemType.LIGHT)
				if (GET_OBJ_VAL(GET_EQ(ch, WearPosition.LIGHT), 2) > 0) {
					i = GET_OBJ_VAL(GET_EQ(ch, WearPosition.LIGHT), 2) - 1;
					GET_OBJ_VAL(GET_EQ(ch, WearPosition.LIGHT), 2, i);
					if (i == 1) {
						Comm.sendToChar(ch, "Your light begins to flicker and fade.\r\n");
						Comm.act("$n's light begins to flicker and fade.", FALSE, ch, null, null, Comm.TO_ROOM);
					} else if (i == 0) {
						Comm.sendToChar(ch, "Your light sputters out and dies.\r\n");
						Comm.act("$n's light sputters out and dies.", FALSE, ch, null, null, Comm.TO_ROOM);
						world[IN_ROOM(ch)].light--;
					}
				}

		for (i = 0; i < NUM_WEARS; i++)
			if (GET_EQ(ch, i) != null)
				updateObject(GET_EQ(ch, i), 2);

		if (ch.carrying != null)
			updateObject(ch.carrying, 1);
	}

	/* Extract a ch completely from the world, and leave his stuff behind */
	public static void extractCharFinal(CharData ch) {
		CharData k, temp;
		DescriptorData d;
		ObjData obj;
		int i;

		if (IN_ROOM(ch) == NOWHERE) {
			log("SYSERR: NOWHERE extracting char %s. (%s, extract_char_final)",
				GET_NAME(ch), "handler.c");
			exit(1);
		}

		/*
		 * We're booting the character of someone who has switched so first we
		 * need to stuff them back into their own body.  This will set ch->desc
		 * we're checking below this loop to the proper value.
		 */
		if (!IS_NPC(ch) && ch.desc == null) {
			for (d = descriptorList; d != null; d = d.next)
				if (d.original == ch) {
					ActWizard.doReturn(d.character, null, 0, 0);
					break;
				}
		}

		if (ch.desc != null) {
			/*
			 * This time we're extracting the body someone has switched into
			 * (not the body of someone switching as above) so we need to put
			 * the switcher back to their own body.
			 *
			 * If this body is not possessed, the owner won't have a
			 * body after the removal so dump them to the main menu.
			 */
			if (ch.desc.original != null)
				ActWizard.doReturn(ch, null, 0, 0);
			else {
				/*
				 * Now we boot anybody trying to log in with the same character, to
				 * help guard against duping.  ConnectionState.DISCONNECT is used to close a
				 * descriptor without extracting the d->character associated with it,
				 * for being link-dead, so we want ConnectionState.CLOSE to clean everything up.
				 * If we're here, we know it's a player so no IS_NPC check required.
				 */
				for (d = descriptorList; d != null; d = d.next) {
					if (d == ch.desc)
						continue;
					if (d.character != null && GET_IDNUM(ch) == GET_IDNUM(d.character))
						STATE(d, ConnectionState.CLOSE);
				}
				STATE(ch.desc, ConnectionState.MENU);
				Comm.writeToOutput(ch.desc, "%s", Config.MENU);
			}
		}

		/* On with the character's assets... */

		if (ch.followers != null || ch.master != null)
			dieFollower(ch);

		/* transfer objects to room, if any */
		while (ch.carrying != null) {
			obj = ch.carrying;
			objFromChar(obj);
			objToRoom(obj, IN_ROOM(ch));
		}

		/* transfer equipment to room, if any */
		for (i = 0; i < NUM_WEARS; i++)
			if (GET_EQ(ch, i) != null)
				objToRoom(unequipChar(ch, WearPosition.fromValue(i)), IN_ROOM(ch));

		if (FIGHTING(ch) != null)
			Fight.stopFighting(ch);

		for (k = Fight.combatList; k != null; k = temp) {
			temp = k.nextFighting;
			if (FIGHTING(k) == ch)
				Fight.stopFighting(k);
		}
		/* we can't forget the hunters either... */
		for (temp = characterList; temp != null; temp = temp.next)
			if (HUNTING(temp) == ch)
				HUNTING(temp, null);

		charFromRoom(ch);

		if (IS_NPC(ch)) {
			if (GET_MOB_RNUM(ch) != NOTHING)	/* prototyped */
				mobIndex[GET_MOB_RNUM(ch)].number--;
			MobAct.clearMemory(ch);
		} else {
			saveChar(ch);
			ObjSave.crashDeleteCrashfile(ch);
		}

		/* If there's a descriptor, they're in the menu now. */
		if (IS_NPC(ch) || ch.desc == null)
			freeChar(ch);
	}

	/*
	 * Q: Why do we do this?
	 * A: Because trying to iterate over the character
	 *    list with 'ch = ch->next' does bad things if
	 *    the current character happens to die. The
	 *    trivial workaround of 'vict = next_vict'
	 *    doesn't work if the _next_ person in the list
	 *    gets killed, for example, by an area spell.
	 *
	 * Q: Why do we leave them on the character_list?
	 * A: Because code doing 'vict = vict->next' would
	 *    get really confused otherwise.
	 */
	public static void extractChar(CharData ch) {
		if (IS_NPC(ch))
			ch.setMobFlag(MobFlag.NOTDEADYET);
		else
			ch.setPlayerFlag(PlayerFlag.NOTDEADYET);

		extractionsPending++;
	}

	/*
	 * I'm not particularly pleased with the MOB/PLR
	 * hoops that have to be jumped through but it
	 * hardly calls for a completely new variable.
	 * Ideally it would be its own list, but that
	 * would change the '->next' pointer, potentially
	 * confusing some code. Ugh. -gg 3/15/2001
	 *
	 * NOTE: This doesn't handle recursive extractions.
	 */
	public static void extractPendingChars() {
		CharData vict, nextVict, prevVict;

		if (extractionsPending < 0)
			log("SYSERR: Negative (%d) extractions pending.", extractionsPending);

		for (vict = characterList, prevVict = null; vict != null && extractionsPending != 0; vict = nextVict) {
			nextVict = vict.next;

			if (vict.isMobFlagged(MobFlag.NOTDEADYET))
				vict.removeMobFlag(MobFlag.NOTDEADYET);
			else if (vict.isPlayerFlagged(PlayerFlag.NOTDEADYET))
				vict.removePlayerFlag(PlayerFlag.NOTDEADYET);
			else {
				/* Last non-free'd character to continue chain from. */
				prevVict = vict;
				continue;
			}

			extractCharFinal(vict);
			extractionsPending--;

			if (prevVict != null)
				prevVict.next = nextVict;
			else
				characterList = nextVict;
		}

		if (extractionsPending > 0)
			log("SYSERR: Couldn't find %d extractions as counted.", extractionsPending);

		extractionsPending = 0;
	}

	/* ***********************************************************************
	* Here follows high-level versions of some earlier routines, ie functions*
	* which incorporate the actual player-data                               *.
	*********************************************************************** */

	public static CharData getPlayerVis(CharData ch, String name, IntRef number, int inroom) {
		CharData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		for (i = characterList; i != null; i = i.next) {
			if (IS_NPC(i))
				continue;
			if (inroom == FIND_CHAR_ROOM && IN_ROOM(i) != IN_ROOM(ch))
				continue;
			if (strCmp(i.player.name, name) != 0) /* If not same, continue */
				continue;
			if (!CAN_SEE(ch, i))
				continue;
			if (--number.value != 0)
				continue;
			return i;
		}

		return null;
	}

	public static CharData getCharRoomVis(CharData ch, String name, IntRef number) {
		CharData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		/* JE 7/18/94 :-) :-) */
		if (strCmp(name, "self") == 0 || strCmp(name, "me") == 0)
			return ch;

		/* 0.<name> means PC with name */
		if (number.value == 0)
			return getPlayerVis(ch, name, null, FIND_CHAR_ROOM);

		for (i = world[IN_ROOM(ch)].people; i != null && number.value != 0; i = i.nextInRoom)
			if (isname(name, i.player.name) != 0)
				if (CAN_SEE(ch, i))
					if (--number.value == 0)
						return i;

		return null;
	}

	public static CharData getCharWorldVis(CharData ch, String name, IntRef number) {
		CharData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		if ((i = getCharRoomVis(ch, name, number)) != null)
			return i;

		if (number.value == 0)
			return getPlayerVis(ch, name, null, 0);

		for (i = characterList; i != null && number.value != 0; i = i.next) {
			if (IN_ROOM(ch) == IN_ROOM(i))
				continue;
			if (isname(name, i.player.name) == 0)
				continue;
			if (!CAN_SEE(ch, i))
				continue;
			if (--number.value != 0)
				continue;

			return i;
		}
		return null;
	}

	public static CharData getCharVis(CharData ch, String name, IntRef number, int where) {
		if (where == FIND_CHAR_ROOM)
			return getCharRoomVis(ch, name, number);
		else if (where == FIND_CHAR_WORLD)
			return getCharWorldVis(ch, name, number);
		else
			return null;
	}

	public static ObjData getObjInListVis(CharData ch, String name, IntRef number, ObjData list) {
		ObjData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		if (number.value == 0)
			return null;

		for (i = list; i != null && number.value != 0; i = i.nextContent)
			if (isname(name, i.name) != 0)
				if (CAN_SEE_OBJ(ch, i))
					if (--number.value == 0)
						return i;

		return null;
	}

	/* search the entire world for an object, and return a pointer  */
	public static ObjData getObjVis(CharData ch, String name, IntRef number) {
		ObjData i;

		if (number == null) {
			StrRef nm = box(name);
			number = new IntRef(getNumber(nm));
			name = nm.get();
		}

		if (number.value == 0)
			return null;

		/* scan items carried */
		if ((i = getObjInListVis(ch, name, number, ch.carrying)) != null)
			return i;

		/* scan room */
		if ((i = getObjInListVis(ch, name, number, world[IN_ROOM(ch)].contents)) != null)
			return i;

		/* ok.. no luck yet. scan the entire obj list   */
		for (i = objectList; i != null && number.value != 0; i = i.next)
			if (isname(name, i.name) != 0)
				if (CAN_SEE_OBJ(ch, i))
					if (--number.value == 0)
						return i;

		return null;
	}

	public static ObjData getObjInEquipVis(CharData ch, String arg, IntRef number, ObjData[] equipment) {
		int j;

		if (number == null) {
			StrRef nm = box(arg);
			number = new IntRef(getNumber(nm));
			arg = nm.get();
		}

		if (number.value == 0)
			return null;

		for (j = 0; j < NUM_WEARS; j++)
			if (equipment[j] != null && CAN_SEE_OBJ(ch, equipment[j]) && isname(arg, equipment[j].name) != 0)
				if (--number.value == 0)
					return equipment[j];

		return null;
	}

	public static int getObjPosInEquipVis(CharData ch, String arg, IntRef number, ObjData[] equipment) {
		int j;

		if (number == null) {
			StrRef nm = box(arg);
			number = new IntRef(getNumber(nm));
			arg = nm.get();
		}

		if (number.value == 0)
			return -1;

		for (j = 0; j < NUM_WEARS; j++)
			if (equipment[j] != null && CAN_SEE_OBJ(ch, equipment[j]) && isname(arg, equipment[j].name) != 0)
				if (--number.value == 0)
					return j;

		return -1;
	}

	private static final int[] moneyLimit = {
		1, 10, 20, 75, 200, 1000, 5000, 10000, 20000, 75000, 150000, 250000, 500000, 1000000, 0 };
	private static final String[] moneyDescription = {
		"a gold coin",
		"a tiny pile of gold coins",
		"a handful of gold coins",
		"a little pile of gold coins",
		"a small pile of gold coins",
		"a pile of gold coins",
		"a big pile of gold coins",
		"a large heap of gold coins",
		"a huge mound of gold coins",
		"an enormous mound of gold coins",
		"a small mountain of gold coins",
		"a mountain of gold coins",
		"a huge mountain of gold coins",
		"an enormous mountain of gold coins",
		null };

	public static String moneyDesc(int amount) {
		int cnt;

		if (amount <= 0) {
			log("SYSERR: Try to create negative or 0 money (%d).", amount);
			return null;
		}

		for (cnt = 0; moneyLimit[cnt] != 0; cnt++)
			if (amount <= moneyLimit[cnt])
				return moneyDescription[cnt];

		return "an absolutely colossal mountain of gold coins";
	}

	public static ObjData createMoney(int amount) {
		ObjData obj;
		ExtraDescrData newDescr;
		String buf;

		if (amount <= 0) {
			log("SYSERR: Try to create negative or 0 money. (%d)", amount);
			return null;
		}
		obj = createObj();
		newDescr = new ExtraDescrData();

		if (amount == 1) {
			obj.name = "coin gold";
			obj.shortDescription = "a gold coin";
			obj.description = "One miserable gold coin is lying here.";
			newDescr.keyword = "coin gold";
			newDescr.description = "It's just one miserable little gold coin.";
		} else {
			obj.name = "coins gold";
			obj.shortDescription = moneyDesc(amount);
			buf = Printf.format("%s is lying here.", moneyDesc(amount));
			obj.description = CAP(buf);

			newDescr.keyword = "coins gold";
			if (amount < 10)
				buf = Printf.format("There are %d coins.", amount);
			else if (amount < 100)
				buf = Printf.format("There are about %d coins.", 10 * (amount / 10));
			else if (amount < 1000)
				buf = Printf.format("It looks to be about %d coins.", 100 * (amount / 100));
			else if (amount < 100000)
				buf = Printf.format("You guess there are, maybe, %d coins.",
					1000 * ((amount / 1000) + randNumber(0, (amount / 1000))));
			else
				buf = "There are a LOT of coins.";
			newDescr.description = buf;
		}

		newDescr.next = null;
		obj.exDescription = newDescr;

		GET_OBJ_TYPE(obj, ItemType.MONEY);
		obj.wearFlags(Flags.of(ObjWearFlag.TAKE));
		GET_OBJ_VAL(obj, 0, amount);
		GET_OBJ_COST(obj, amount);
		obj.itemNumber = NOTHING;

		return obj;
	}

	/* Generic Find, designed to find any object/character
	 *
	 * Calling:
	 *  *arg     is the pointer containing the string to be searched for.
	 *           This string doesn't have to be a single word, the routine
	 *           extracts the next word itself.
	 *  bitv..   All those bits that you want to "search through".
	 *           Bit found will be result of the function
	 *  *ch      This is the person that is trying to "find"
	 *  **tar_ch Will be NULL if no character was found, otherwise points
	 * **tar_obj Will be NULL if no object was found, otherwise points
	 *
	 * The routine used to return a pointer to the next word in *arg (just
	 * like the one_argument routine), but now it returns an integer that
	 * describes what it filled in.
	 *
	 * Java: tar_ch and tar_obj are one-element arrays standing in for the C double pointers.
	 */
	public static int genericFind(String arg, long bitvector, CharData ch,
			CharData[] tarCh, ObjData[] tarObj) {
		int i, found;
		StringBuilder nameBuf = new StringBuilder();
		IntRef number;

		tarCh[0] = null;
		tarObj[0] = null;

		Interpreter.oneArgument(arg, nameBuf);

		if (nameBuf.length() == 0)
			return 0;
		StrRef nm = box(nameBuf.toString());
		number = new IntRef(getNumber(nm));
		if (number.value == 0)
			return 0;
		String name = nm.get();

		if (IS_SET(bitvector, FIND_CHAR_ROOM)) {	/* Find person in room */
			if ((tarCh[0] = getCharRoomVis(ch, name, number)) != null)
				return FIND_CHAR_ROOM;
		}

		if (IS_SET(bitvector, FIND_CHAR_WORLD)) {
			if ((tarCh[0] = getCharWorldVis(ch, name, number)) != null)
				return FIND_CHAR_WORLD;
		}

		if (IS_SET(bitvector, FIND_OBJ_EQUIP)) {
			for (found = FALSE, i = 0; i < NUM_WEARS && found == 0; i++)
				if (GET_EQ(ch, i) != null && isname(name, GET_EQ(ch, i).name) != 0 && --number.value == 0) {
					tarObj[0] = GET_EQ(ch, i);
					found = TRUE;
				}
			if (found != 0)
				return FIND_OBJ_EQUIP;
		}

		if (IS_SET(bitvector, FIND_OBJ_INV)) {
			if ((tarObj[0] = getObjInListVis(ch, name, number, ch.carrying)) != null)
				return FIND_OBJ_INV;
		}

		if (IS_SET(bitvector, FIND_OBJ_ROOM)) {
			if ((tarObj[0] = getObjInListVis(ch, name, number, world[IN_ROOM(ch)].contents)) != null)
				return FIND_OBJ_ROOM;
		}

		if (IS_SET(bitvector, FIND_OBJ_WORLD)) {
			if ((tarObj[0] = getObjVis(ch, name, number)) != null)
				return FIND_OBJ_WORLD;
		}

		return 0;
	}

	/* a function to scan for "all" or "all.x" */
	public static int findAllDots(StrRef arg) {
		String a = arg.get();
		if (a.equals("all"))
			return FIND_ALL;
		else if (a.startsWith("all.")) {
			arg.set(a.substring(4));
			return FIND_ALLDOT;
		} else
			return FIND_INDIV;
	}
}
