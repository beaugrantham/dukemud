// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): objsave.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: objsave.c                                     Part of CircleMUD *
// *  Usage: loading/saving player objects for rent and crash-save           *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.type.ConnectionState;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.WearPosition;

import java.nio.ByteBuffer;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.Handler.*;

/**
 * Port of CircleMUD 3.1 objsave.c: saving and loading of rent / crash files.
 *
 * USE_AUTOEQ is 0 in structs.h, so obj_file_elem has no location field and
 * (as in C) everything loads into the inventory.
 */
public final class ObjSave {
	private ObjSave() {}

	/* these factors should be unique integers */
	public static final int RENT_FACTOR	= 1;
	public static final int CRYO_FACTOR	= 4;

	public static final int LOC_INVENTORY	= 0;
	public static final int MAX_BAG_ROWS	= 5;

	/* fread(&rent, sizeof(struct rent_info), 1, fl): null when fewer than a full record was read */
	private static RentInfo freadRent(CFile fl) {
		byte[] b = new byte[RentInfo.SIZE];
		if (fl.fread(b, 0, b.length) < b.length)
			return null;
		return RentInfo.read(newWrap(b), 0);
	}

	static ObjFileElem freadObject(CFile fl) {
		byte[] b = new byte[ObjFileElem.SIZE];
		if (fl.fread(b, 0, b.length) < b.length)
			return null;
		return ObjFileElem.read(newWrap(b), 0);
	}

	private static ByteBuffer newWrap(byte[] b) {
		return ByteBuffer.wrap(b).order(java.nio.ByteOrder.LITTLE_ENDIAN);
	}

	public static ObjData objFromStore(ObjFileElem object, IntRef location) {
		ObjData obj;
		int itemnum;
		int j;

		location.value = 0;
		if ((itemnum = Db.realObject(object.itemNumber)) == NOTHING)
			return (null);

		obj = Db.readObject(itemnum, Db.REAL);
		GET_OBJ_VAL(obj, 0, object.value[0]);
		GET_OBJ_VAL(obj, 1, object.value[1]);
		GET_OBJ_VAL(obj, 2, object.value[2]);
		GET_OBJ_VAL(obj, 3, object.value[3]);
		obj.extraFlags(Flags.fromBits(object.extraFlags));
		GET_OBJ_WEIGHT(obj, object.weight);
		GET_OBJ_TIMER(obj, object.timer);
		obj.affectFlags(Flags.fromBits(object.bitvector));

		for (j = 0; j < MAX_OBJ_AFFECT; j++) {
			obj.affected[j].location = object.affected[j].location;
			obj.affected[j].modifier = object.affected[j].modifier;
		}

		return (obj);
	}

	public static int objToStore(ObjData obj, CFile fl, int location) {
		int j;
		ObjFileElem object = new ObjFileElem();

		object.itemNumber = GET_OBJ_VNUM(obj);
		object.value[0] = GET_OBJ_VAL(obj, 0);
		object.value[1] = GET_OBJ_VAL(obj, 1);
		object.value[2] = GET_OBJ_VAL(obj, 2);
		object.value[3] = GET_OBJ_VAL(obj, 3);
		object.extraFlags = (int) obj.extraFlags().bits();
		object.weight = GET_OBJ_WEIGHT(obj);
		object.timer = GET_OBJ_TIMER(obj);
		object.bitvector = obj.affectFlags().bits();
		for (j = 0; j < MAX_OBJ_AFFECT; j++) {
			object.affected[j].location = obj.affected[j].location;
			object.affected[j].modifier = obj.affected[j].modifier;
		}

		byte[] b = new byte[ObjFileElem.SIZE];
		object.write(newWrap(b), 0);
		if (fl.fwrite(b, 0, b.length) < b.length) {
			log("SYSERR: error writing object in Obj_to_store");
			return (0);
		}
		return (1);
	}

	/*
	 * AutoEQ by Burkhard Knopf <burkhard.knopf@informatik.tu-clausthal.de>
	 */
	public static void autoEquip(CharData ch, ObjData obj, int location) {
		int j = 0;

		/* Lots of checks... */
		if (location > 0) {	/* Was wearing it. */
			WearPosition pos = WearPosition.fromValue(j = (location - 1));
			if (pos == null)	/* not a wear position: the C default case */
				location = LOC_INVENTORY;
			else switch (pos) {
			case LIGHT:
				break;
			case FINGER_R:
			case FINGER_L:
				if (!obj.canWear(ObjWearFlag.FINGER)) /* not fitting :( */
					location = LOC_INVENTORY;
				break;
			case NECK_1:
			case NECK_2:
				if (!obj.canWear(ObjWearFlag.NECK))
					location = LOC_INVENTORY;
				break;
			case BODY:
				if (!obj.canWear(ObjWearFlag.BODY))
					location = LOC_INVENTORY;
				break;
			case HEAD:
				if (!obj.canWear(ObjWearFlag.HEAD))
					location = LOC_INVENTORY;
				break;
			case LEGS:
				if (!obj.canWear(ObjWearFlag.LEGS))
					location = LOC_INVENTORY;
				break;
			case FEET:
				if (!obj.canWear(ObjWearFlag.FEET))
					location = LOC_INVENTORY;
				break;
			case HANDS:
				if (!obj.canWear(ObjWearFlag.HANDS))
					location = LOC_INVENTORY;
				break;
			case ARMS:
				if (!obj.canWear(ObjWearFlag.ARMS))
					location = LOC_INVENTORY;
				break;
			case SHIELD:
				if (!obj.canWear(ObjWearFlag.SHIELD))
					location = LOC_INVENTORY;
				break;
			case ABOUT:
				if (!obj.canWear(ObjWearFlag.ABOUT))
					location = LOC_INVENTORY;
				break;
			case WAIST:
				if (!obj.canWear(ObjWearFlag.WAIST))
					location = LOC_INVENTORY;
				break;
			case WRIST_R:
			case WRIST_L:
				if (!obj.canWear(ObjWearFlag.WRIST))
					location = LOC_INVENTORY;
				break;
			case WIELD:
				if (!obj.canWear(ObjWearFlag.WIELD))
					location = LOC_INVENTORY;
				break;
			case HOLD:
				if (obj.canWear(ObjWearFlag.HOLD))
					break;
				if (IS_WARRIOR(ch) && obj.canWear(ObjWearFlag.WIELD) && GET_OBJ_TYPE(obj) == ItemType.WEAPON)
					break;
				location = LOC_INVENTORY;
				break;
			default:
				location = LOC_INVENTORY;
			}

			if (location > 0) {	    /* Wearable. */
				if (GET_EQ(ch, pos) == null) {
					/*
					 * Check the characters's alignment to prevent them from being
					 * zapped through the auto-equipping.
					 */
					if (invalidAlign(ch, obj) != 0 || PlayerClass.invalidClass(ch, obj) != 0)
						location = LOC_INVENTORY;
					else
						equipChar(ch, obj, pos);
				} else {	/* Oops, saved a player with double equipment? */
					mudlog(BRF, LVL_IMMORT, TRUE, "SYSERR: autoeq: '%s' already equipped in position %d.", GET_NAME(ch), location);
					location = LOC_INVENTORY;
				}
			}
		}
		if (location <= 0)	/* Inventory */
			objToChar(obj, ch);
	}

	public static int crashDeleteFile(String name) {
		StringBuilder filename = new StringBuilder();
		CFile fl;

		if (getFilename(filename, 50, CRASH_FILE, name) == 0)
			return (0);
		if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
			if (CFile.exists(filename.toString()))	/* if it fails but NOT because of no file */
				log("SYSERR: deleting crash file %s (1)", filename);
			return (0);
		}
		fl.fclose();

		/* if it fails, NOT because of no file */
		if (CFile.remove(filename.toString()) < 0 && CFile.exists(filename.toString()))
			log("SYSERR: deleting crash file %s (2)", filename);

		return (1);
	}

	public static int crashDeleteCrashfile(CharData ch) {
		StringBuilder filename = new StringBuilder();
		RentInfo rent;
		CFile fl;

		if (getFilename(filename, MAX_INPUT_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return (0);
		if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
			if (CFile.exists(filename.toString()))	/* if it fails, NOT because of no file */
				log("SYSERR: checking for crash file %s (3)", filename);
			return (0);
		}
		rent = freadRent(fl);
		fl.fclose();

		if (rent == null)
			return (0);

		if (rent.rentcode == RENT_CRASH)
			crashDeleteFile(GET_NAME(ch));

		return (1);
	}

	public static int crashCleanFile(String name) {
		StringBuilder filename = new StringBuilder();
		RentInfo rent;
		CFile fl;

		if (getFilename(filename, MAX_STRING_LENGTH, CRASH_FILE, name) == 0)
			return (0);
		/*
		 * open for write so that permission problems will be flagged now, at boot
		 * time.
		 */
		if ((fl = CFile.fopen(filename.toString(), "r+b")) == null) {
			if (CFile.exists(filename.toString()))	/* if it fails, NOT because of no file */
				log("SYSERR: OPENING OBJECT FILE %s (4)", filename);
			return (0);
		}
		rent = freadRent(fl);
		fl.fclose();

		if (rent == null)
			return (0);

		if ((rent.rentcode == RENT_CRASH) ||
				(rent.rentcode == RENT_FORCED) || (rent.rentcode == RENT_TIMEDOUT)) {
			if (rent.time < time(0) - ((long) Config.crashFileTimeout * SECS_PER_REAL_DAY)) {
				String filetype;

				crashDeleteFile(name);
				switch (rent.rentcode) {
				case RENT_CRASH:
					filetype = "crash";
					break;
				case RENT_FORCED:
					filetype = "forced rent";
					break;
				case RENT_TIMEDOUT:
					filetype = "idlesave";
					break;
				default:
					filetype = "UNKNOWN!";
					break;
				}
				log("    Deleting %s's %s file.", name, filetype);
				return (1);
			}
			/* Must retrieve rented items w/in 30 days */
		} else if (rent.rentcode == RENT_RENTED)
			if (rent.time < time(0) - ((long) Config.rentFileTimeout * SECS_PER_REAL_DAY)) {
				crashDeleteFile(name);
				log("    Deleting %s's rent file.", name);
				return (1);
			}
		return (0);
	}

	public static void updateObjFile() {
		int i;

		for (i = 0; i <= Db.topOfPTable; i++)
			if (!Db.playerTable[i].name.isEmpty())
				crashCleanFile(Db.playerTable[i].name);
	}

	public static void crashListrent(CharData ch, String name) {
		CFile fl;
		StringBuilder filename = new StringBuilder();
		ObjFileElem object;
		ObjData obj;
		RentInfo rent;

		if (getFilename(filename, MAX_INPUT_LENGTH, CRASH_FILE, name) == 0)
			return;
		if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
			Comm.sendToChar(ch, "%s has no rent file.\r\n", name);
			return;
		}
		rent = freadRent(fl);

		/* Oops, can't get the data, punt. */
		if (rent == null) {
			Comm.sendToChar(ch, "Error reading rent information.\r\n");
			fl.fclose();
			return;
		}

		Comm.sendToChar(ch, "%s\r\n", filename);
		switch (rent.rentcode) {
		case RENT_RENTED:
			Comm.sendToChar(ch, "Rent\r\n");
			break;
		case RENT_CRASH:
			Comm.sendToChar(ch, "Crash\r\n");
			break;
		case RENT_CRYO:
			Comm.sendToChar(ch, "Cryo\r\n");
			break;
		case RENT_TIMEDOUT:
		case RENT_FORCED:
			Comm.sendToChar(ch, "TimedOut\r\n");
			break;
		default:
			Comm.sendToChar(ch, "Undef\r\n");
			break;
		}
		while (!fl.feof()) {
			object = freadObject(fl);
			if (!fl.feof() && object != null)
				if (Db.realObject(object.itemNumber) != NOTHING) {
					obj = Db.readObject(object.itemNumber, Db.VIRTUAL);
					Comm.sendToChar(ch, " [%5d] (%5dau) %-20s\r\n",
							object.itemNumber, GET_OBJ_RENT(obj),
							obj.shortDescription);
					extractObj(obj);
				}
		}
		fl.fclose();
	}

	public static int crashWriteRentcode(CharData ch, CFile fl, RentInfo rent) {
		byte[] b = new byte[RentInfo.SIZE];
		rent.write(newWrap(b), 0);
		if (fl.fwrite(b, 0, b.length) < b.length) {
			log("SYSERR: writing rent code");
			return (0);
		}
		return (1);
	}

	/*
	 * Return values:
	 *  0 - successful load, keep char in rent room.
	 *  1 - load failure or load of crash items -- put char in temple.
	 *  2 - rented equipment lost (no $)
	 */
	public static int crashLoad(CharData ch) {
		CFile fl;
		StringBuilder filename = new StringBuilder();
		ObjFileElem object;
		RentInfo rent;
		int cost, origRentCode, numObjs = 0, j;
		float numOfDays;
		/* AutoEQ addition. */
		ObjData obj, obj2;
		ObjData[] contRow = new ObjData[MAX_BAG_ROWS];
		IntRef locref = new IntRef();
		int location;

		/* Empty all of the container lists (you never know ...) */
		for (j = 0; j < MAX_BAG_ROWS; j++)
			contRow[j] = null;

		if (getFilename(filename, MAX_STRING_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return (1);
		if ((fl = CFile.fopen(filename.toString(), "r+b")) == null) {
			if (CFile.exists(filename.toString())) {	/* if it fails, NOT because of no file */
				log("SYSERR: READING OBJECT FILE %s (5)", filename);
				Comm.sendToChar(ch,
						"\r\n********************* NOTICE *********************\r\n"
						+ "There was a problem loading your objects from disk.\r\n"
						+ "Contact a God for assistance.\r\n");
			}
			mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s entering game with no equipment.", GET_NAME(ch));
			return (1);
		}
		if (!fl.feof())
			rent = freadRent(fl);
		else {
			log("SYSERR: Crash_load: %s's rent file was empty!", GET_NAME(ch));
			return (1);
		}
		if (rent == null) {	/* C would use an uninitialised struct here */
			log("SYSERR: Crash_load: %s's rent file was empty!", GET_NAME(ch));
			fl.fclose();
			return (1);
		}

		if (rent.rentcode == RENT_RENTED || rent.rentcode == RENT_TIMEDOUT) {
			numOfDays = (float) (time(0) - rent.time) / SECS_PER_REAL_DAY;
			cost = (int) (rent.netCostPerDiem * numOfDays);
			if (cost > GET_GOLD(ch) + GET_BANK_GOLD(ch)) {
				fl.fclose();
				mudlog(BRF, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s entering game, rented equipment lost (no $).", GET_NAME(ch));
				crashCrashsave(ch);
				return (2);
			} else {
				GET_BANK_GOLD(ch, GET_BANK_GOLD(ch) - MAX(cost - GET_GOLD(ch), 0));
				GET_GOLD(ch, MAX(GET_GOLD(ch) - cost, 0));
				Db.saveChar(ch);
			}
		}
		switch (origRentCode = rent.rentcode) {
		case RENT_RENTED:
			mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s un-renting and entering game.", GET_NAME(ch));
			break;
		case RENT_CRASH:
			mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s retrieving crash-saved items and entering game.", GET_NAME(ch));
			break;
		case RENT_CRYO:
			mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s un-cryo'ing and entering game.", GET_NAME(ch));
			break;
		case RENT_FORCED:
		case RENT_TIMEDOUT:
			mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s retrieving force-saved items and entering game.", GET_NAME(ch));
			break;
		default:
			mudlog(BRF, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE,
					"SYSERR: %s entering game with undefined rent code %d.", GET_NAME(ch), rent.rentcode);
			break;
		}

		while (!fl.feof()) {
			object = freadObject(fl);
			if (fl.feof() || object == null)
				break;
			++numObjs;
			if ((obj = objFromStore(object, locref)) == null)
				continue;
			location = locref.value;

			autoEquip(ch, obj, location);
			/*
			 * What to do with a new loaded item:
			 *
			 * If there's a list with location less than 1 below this, then its
			 * container has disappeared from the file so we put the list back into
			 * the character's inventory. (Equipped items are 0 here.)
			 *
			 * If there's a list of contents with location of 1 below this, then we
			 * check if it is a container:
			 *   - Yes: Get it from the character, fill it, and give it back so we
			 *          have the correct weight.
			 *   -  No: The container is missing so we put everything back into the
			 *          character's inventory.
			 *
			 * For items with negative location, we check if there is already a list
			 * of contents with the same location.  If so, we put it there and if not,
			 * we start a new list.
			 *
			 * Since location for contents is < 0, the list indices are switched to
			 * non-negative.
			 *
			 * This looks ugly, but it works.
			 */
			if (location > 0) {		/* Equipped */
				for (j = MAX_BAG_ROWS - 1; j > 0; j--) {
					if (contRow[j] != null) {	/* No container, back to inventory. */
						for (; contRow[j] != null; contRow[j] = obj2) {
							obj2 = contRow[j].nextContent;
							objToChar(contRow[j], ch);
						}
						contRow[j] = null;
					}
				}
				if (contRow[0] != null) {	/* Content list existing. */
					if (GET_OBJ_TYPE(obj) == ItemType.CONTAINER) {
						/* Remove object, fill it, equip again. */
						obj = unequipChar(ch, WearPosition.fromValue(location - 1));
						obj.contains = null;	/* Should be NULL anyway, but just in case. */
						for (; contRow[0] != null; contRow[0] = obj2) {
							obj2 = contRow[0].nextContent;
							objToObj(contRow[0], obj);
						}
						equipChar(ch, obj, WearPosition.fromValue(location - 1));
					} else {			/* Object isn't container, empty the list. */
						for (; contRow[0] != null; contRow[0] = obj2) {
							obj2 = contRow[0].nextContent;
							objToChar(contRow[0], ch);
						}
						contRow[0] = null;
					}
				}
			} else {	/* location <= 0 */
				for (j = MAX_BAG_ROWS - 1; j > -location; j--) {
					if (contRow[j] != null) {	/* No container, back to inventory. */
						for (; contRow[j] != null; contRow[j] = obj2) {
							obj2 = contRow[j].nextContent;
							objToChar(contRow[j], ch);
						}
						contRow[j] = null;
					}
				}
				if (j == -location && contRow[j] != null) {	/* Content list exists. */
					if (GET_OBJ_TYPE(obj) == ItemType.CONTAINER) {
						/* Take the item, fill it, and give it back. */
						objFromChar(obj);
						obj.contains = null;
						for (; contRow[j] != null; contRow[j] = obj2) {
							obj2 = contRow[j].nextContent;
							objToObj(contRow[j], obj);
						}
						objToChar(obj, ch);	/* Add to inventory first. */
					} else {	/* Object isn't container, empty content list. */
						for (; contRow[j] != null; contRow[j] = obj2) {
							obj2 = contRow[j].nextContent;
							objToChar(contRow[j], ch);
						}
						contRow[j] = null;
					}
				}
				if (location < 0 && location >= -MAX_BAG_ROWS) {
					/*
					 * Let the object be part of the content list but put it at the
					 * list's end.  Thus having the items in the same order as before
					 * the character rented.
					 */
					objFromChar(obj);
					if ((obj2 = contRow[-location - 1]) != null) {
						while (obj2.nextContent != null)
							obj2 = obj2.nextContent;
						obj2.nextContent = obj;
					} else
						contRow[-location - 1] = obj;
				}
			}
		}

		/* Little hoarding check. -gg 3/1/98 */
		mudlog(NRM, MAX(ch.getInvisLevel(), LVL_GOD), TRUE, "%s (level %d) has %d object%s (max %d).",
				GET_NAME(ch), GET_LEVEL(ch), numObjs, numObjs != 1 ? "s" : "", Config.maxObjSave);

		/* turn this into a crash file by re-writing the control block */
		rent.rentcode = RENT_CRASH;
		rent.time = (int) time(0);
		fl.rewind();
		crashWriteRentcode(ch, fl, rent);

		fl.fclose();

		if ((origRentCode == RENT_RENTED) || (origRentCode == RENT_CRYO))
			return (0);
		else
			return (1);
	}

	public static int crashSave(ObjData obj, CFile fp, int location) {
		ObjData tmp;
		int result;

		if (obj != null) {
			crashSave(obj.nextContent, fp, location);
			crashSave(obj.contains, fp, MIN(0, location) - 1);
			result = objToStore(obj, fp, location);

			for (tmp = obj.inObj; tmp != null; tmp = tmp.inObj)
				GET_OBJ_WEIGHT(tmp, GET_OBJ_WEIGHT(tmp) - GET_OBJ_WEIGHT(obj));

			if (result == 0)
				return (0);
		}
		return (TRUE);
	}

	public static void crashRestoreWeight(ObjData obj) {
		if (obj != null) {
			crashRestoreWeight(obj.contains);
			crashRestoreWeight(obj.nextContent);
			if (obj.inObj != null)
				GET_OBJ_WEIGHT(obj.inObj, GET_OBJ_WEIGHT(obj.inObj) + GET_OBJ_WEIGHT(obj));
		}
	}

	/*
	 * Get !RENT items from equipment to inventory and
	 * extract !RENT out of worn containers.
	 */
	public static void crashExtractNorentEq(CharData ch) {
		int j;

		for (j = 0; j < NUM_WEARS; j++) {
			if (GET_EQ(ch, j) == null)
				continue;

			if (crashIsUnrentable(GET_EQ(ch, j)) != 0)
				objToChar(unequipChar(ch, WearPosition.fromValue(j)), ch);
			else
				crashExtractNorents(GET_EQ(ch, j));
		}
	}

	public static void crashExtractObjs(ObjData obj) {
		if (obj != null) {
			crashExtractObjs(obj.contains);
			crashExtractObjs(obj.nextContent);
			extractObj(obj);
		}
	}

	public static int crashIsUnrentable(ObjData obj) {
		if (obj == null)
			return (0);

		if (obj.isExtraFlagged(ObjExtraFlag.NORENT) || GET_OBJ_RENT(obj) < 0 ||
				GET_OBJ_RNUM(obj) == NOTHING || GET_OBJ_TYPE(obj) == ItemType.KEY)
			return (1);

		return (0);
	}

	public static void crashExtractNorents(ObjData obj) {
		if (obj != null) {
			crashExtractNorents(obj.contains);
			crashExtractNorents(obj.nextContent);
			if (crashIsUnrentable(obj) != 0)
				extractObj(obj);
		}
	}

	public static void crashExtractExpensive(ObjData obj) {
		ObjData tobj, max;

		max = obj;
		for (tobj = obj; tobj != null; tobj = tobj.nextContent)
			if (GET_OBJ_RENT(tobj) > GET_OBJ_RENT(max))
				max = tobj;
		extractObj(max);
	}

	public static void crashCalculateRent(ObjData obj, IntRef cost) {
		if (obj != null) {
			cost.value += MAX(0, GET_OBJ_RENT(obj));
			crashCalculateRent(obj.contains, cost);
			crashCalculateRent(obj.nextContent, cost);
		}
	}

	public static void crashCrashsave(CharData ch) {
		StringBuilder buf = new StringBuilder();
		RentInfo rent = new RentInfo();
		int j;
		CFile fp;

		if (IS_NPC(ch))
			return;

		if (getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return;
		if ((fp = CFile.fopen(buf.toString(), "wb")) == null)
			return;

		rent.rentcode = RENT_CRASH;
		rent.time = (int) time(0);
		if (crashWriteRentcode(ch, fp, rent) == 0) {
			fp.fclose();
			return;
		}

		for (j = 0; j < NUM_WEARS; j++)
			if (GET_EQ(ch, j) != null) {
				if (crashSave(GET_EQ(ch, j), fp, j + 1) == 0) {
					fp.fclose();
					return;
				}
				crashRestoreWeight(GET_EQ(ch, j));
			}

		if (crashSave(ch.carrying, fp, 0) == 0) {
			fp.fclose();
			return;
		}
		crashRestoreWeight(ch.carrying);

		fp.fclose();
		ch.removePlayerFlag(PlayerFlag.CRASH);
	}

	public static void crashIdlesave(CharData ch) {
		StringBuilder buf = new StringBuilder();
		RentInfo rent = new RentInfo();
		int j;
		IntRef cost = new IntRef(), costEq = new IntRef();
		CFile fp;

		if (IS_NPC(ch))
			return;

		if (getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return;
		if ((fp = CFile.fopen(buf.toString(), "wb")) == null)
			return;

		crashExtractNorentEq(ch);
		crashExtractNorents(ch.carrying);

		cost.value = 0;
		crashCalculateRent(ch.carrying, cost);

		costEq.value = 0;
		for (j = 0; j < NUM_WEARS; j++)
			crashCalculateRent(GET_EQ(ch, j), costEq);

		cost.value += costEq.value;
		cost.value *= 2;			/* forcerent cost is 2x normal rent */

		if (cost.value > GET_GOLD(ch) + GET_BANK_GOLD(ch)) {
			for (j = 0; j < NUM_WEARS; j++)	/* Unequip players with low gold. */
				if (GET_EQ(ch, j) != null)
					objToChar(unequipChar(ch, WearPosition.fromValue(j)), ch);

			while ((cost.value > GET_GOLD(ch) + GET_BANK_GOLD(ch)) && ch.carrying != null) {
				crashExtractExpensive(ch.carrying);
				cost.value = 0;
				crashCalculateRent(ch.carrying, cost);
				cost.value *= 2;
			}
		}

		if (ch.carrying == null) {
			for (j = 0; j < NUM_WEARS && GET_EQ(ch, j) == null; j++) /* Nothing */ ;
			if (j == NUM_WEARS) {	/* No equipment or inventory. */
				fp.fclose();
				crashDeleteFile(GET_NAME(ch));
				return;
			}
		}
		rent.netCostPerDiem = cost.value;

		rent.rentcode = RENT_TIMEDOUT;
		rent.time = (int) time(0);
		rent.gold = GET_GOLD(ch);
		rent.account = GET_BANK_GOLD(ch);
		if (crashWriteRentcode(ch, fp, rent) == 0) {
			fp.fclose();
			return;
		}
		for (j = 0; j < NUM_WEARS; j++) {
			if (GET_EQ(ch, j) != null) {
				if (crashSave(GET_EQ(ch, j), fp, j + 1) == 0) {
					fp.fclose();
					return;
				}
				crashRestoreWeight(GET_EQ(ch, j));
				crashExtractObjs(GET_EQ(ch, j));
			}
		}
		if (crashSave(ch.carrying, fp, 0) == 0) {
			fp.fclose();
			return;
		}
		fp.fclose();

		crashExtractObjs(ch.carrying);
	}

	public static void crashRentsave(CharData ch, int cost) {
		StringBuilder buf = new StringBuilder();
		RentInfo rent = new RentInfo();
		int j;
		CFile fp;

		if (IS_NPC(ch))
			return;

		if (getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return;
		if ((fp = CFile.fopen(buf.toString(), "wb")) == null)
			return;

		crashExtractNorentEq(ch);
		crashExtractNorents(ch.carrying);

		rent.netCostPerDiem = cost;
		rent.rentcode = RENT_RENTED;
		rent.time = (int) time(0);
		rent.gold = GET_GOLD(ch);
		rent.account = GET_BANK_GOLD(ch);
		if (crashWriteRentcode(ch, fp, rent) == 0) {
			fp.fclose();
			return;
		}
		for (j = 0; j < NUM_WEARS; j++)
			if (GET_EQ(ch, j) != null) {
				if (crashSave(GET_EQ(ch, j), fp, j + 1) == 0) {
					fp.fclose();
					return;
				}
				crashRestoreWeight(GET_EQ(ch, j));
				crashExtractObjs(GET_EQ(ch, j));
			}
		if (crashSave(ch.carrying, fp, 0) == 0) {
			fp.fclose();
			return;
		}
		fp.fclose();

		crashExtractObjs(ch.carrying);
	}

	public static void crashCryosave(CharData ch, int cost) {
		StringBuilder buf = new StringBuilder();
		RentInfo rent = new RentInfo();
		int j;
		CFile fp;

		if (IS_NPC(ch))
			return;

		if (getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, GET_NAME(ch)) == 0)
			return;
		if ((fp = CFile.fopen(buf.toString(), "wb")) == null)
			return;

		crashExtractNorentEq(ch);
		crashExtractNorents(ch.carrying);

		GET_GOLD(ch, MAX(0, GET_GOLD(ch) - cost));

		rent.rentcode = RENT_CRYO;
		rent.time = (int) time(0);
		rent.gold = GET_GOLD(ch);
		rent.account = GET_BANK_GOLD(ch);
		rent.netCostPerDiem = 0;
		if (crashWriteRentcode(ch, fp, rent) == 0) {
			fp.fclose();
			return;
		}
		for (j = 0; j < NUM_WEARS; j++)
			if (GET_EQ(ch, j) != null) {
				if (crashSave(GET_EQ(ch, j), fp, j + 1) == 0) {
					fp.fclose();
					return;
				}
				crashRestoreWeight(GET_EQ(ch, j));
				crashExtractObjs(GET_EQ(ch, j));
			}
		if (crashSave(ch.carrying, fp, 0) == 0) {
			fp.fclose();
			return;
		}
		fp.fclose();

		crashExtractObjs(ch.carrying);
		ch.setPlayerFlag(PlayerFlag.CRYO);
	}

	/* ************************************************************************
	* Routines used for the receptionist					  *
	************************************************************************* */

	public static void crashRentDeadline(CharData ch, CharData recep, long cost) {
		String buf;
		long rentDeadline;

		if (cost == 0)
			return;

		rentDeadline = ((GET_GOLD(ch) + GET_BANK_GOLD(ch)) / cost);
		buf = Printf.format("$n tells you, 'You can rent for %ld day%s with the gold you have\r\n"
				+ "on hand and in the bank.'\r\n", rentDeadline, rentDeadline != 1 ? "s" : "");
		Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);
	}

	public static int crashReportUnrentables(CharData ch, CharData recep, ObjData obj) {
		int hasNorents = 0;

		if (obj != null) {
			if (crashIsUnrentable(obj) != 0) {
				String buf;

				hasNorents = 1;
				buf = Printf.format("$n tells you, 'You cannot store %s.'", OBJS(obj, ch));
				Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);
			}
			hasNorents += crashReportUnrentables(ch, recep, obj.contains);
			hasNorents += crashReportUnrentables(ch, recep, obj.nextContent);
		}
		return (hasNorents);
	}

	/* cost and nitems are C "long *" out-parameters */
	public static void crashReportRent(CharData ch, CharData recep, ObjData obj,
			long[] cost, long[] nitems, int display, int factor) {
		if (obj != null) {
			if (crashIsUnrentable(obj) == 0) {
				nitems[0]++;
				cost[0] += MAX(0, (GET_OBJ_RENT(obj) * factor));
				if (display != 0) {
					String buf;

					buf = Printf.format("$n tells you, '%5d coins for %s..'", GET_OBJ_RENT(obj) * factor, OBJS(obj, ch));
					Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);
				}
			}
			crashReportRent(ch, recep, obj.contains, cost, nitems, display, factor);
			crashReportRent(ch, recep, obj.nextContent, cost, nitems, display, factor);
		}
	}

	public static int crashOfferRent(CharData ch, CharData recep, int display, int factor) {
		int i;
		long[] totalcost = { 0 }, numitems = { 0 };
		long norent;

		norent = crashReportUnrentables(ch, recep, ch.carrying);
		for (i = 0; i < NUM_WEARS; i++)
			norent += crashReportUnrentables(ch, recep, GET_EQ(ch, i));

		if (norent != 0)
			return (0);

		totalcost[0] = Config.minRentCost * factor;

		crashReportRent(ch, recep, ch.carrying, totalcost, numitems, display, factor);

		for (i = 0; i < NUM_WEARS; i++)
			crashReportRent(ch, recep, GET_EQ(ch, i), totalcost, numitems, display, factor);

		if (numitems[0] == 0) {
			Comm.act("$n tells you, 'But you are not carrying anything!  Just quit!'",
					FALSE, recep, null, ch, Comm.TO_VICT);
			return (0);
		}
		if (numitems[0] > Config.maxObjSave) {
			String buf;

			buf = Printf.format("$n tells you, 'Sorry, but I cannot store more than %d items.'", Config.maxObjSave);
			Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);
			return (0);
		}
		if (display != 0) {
			String buf;

			buf = Printf.format("$n tells you, 'Plus, my %d coin fee..'", Config.minRentCost * factor);
			Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);

			buf = Printf.format("$n tells you, 'For a total of %ld coins%s.'", totalcost[0], factor == RENT_FACTOR ? " per day" : "");
			Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);

			if (totalcost[0] > GET_GOLD(ch) + GET_BANK_GOLD(ch)) {
				Comm.act("$n tells you, '...which I see you can't afford.'", FALSE, recep, null, ch, Comm.TO_VICT);
				return (0);
			} else if (factor == RENT_FACTOR)
				crashRentDeadline(ch, recep, totalcost[0]);
		}
		return ((int) totalcost[0]);
	}

	public static int genReceptionist(CharData ch, CharData recep, int cmd, String arg, int mode) {
		int cost;
		String[] actionTable = { "smile", "dance", "sigh", "blush", "burp",
				"cough", "fart", "twiddle", "yawn" };

		if (cmd == 0 && randNumber(0, 5) == 0) {
			ActSocial.doAction(recep, null, Interpreter.findCommand(actionTable[randNumber(0, 8)]), 0);
			return (FALSE);
		}

		if (ch.desc == null || IS_NPC(ch))
			return (FALSE);

		if (!Interpreter.CMD_IS("offer", cmd) && !Interpreter.CMD_IS("rent", cmd))
			return (FALSE);

		if (!recep.isAwake()) {
			Comm.sendToChar(ch, "%s is unable to talk to you...\r\n", HSSH(recep));
			return (TRUE);
		}

		if (!CAN_SEE(recep, ch)) {
			Comm.act("$n says, 'I don't deal with people I can't see!'", FALSE, recep, null, null, Comm.TO_ROOM);
			return (TRUE);
		}

		if (Config.freeRent != 0) {
			Comm.act("$n tells you, 'Rent is free here.  Just quit, and your objects will be saved!'",
					FALSE, recep, null, ch, Comm.TO_VICT);
			return (1);
		}

		if (Interpreter.CMD_IS("rent", cmd)) {
			String buf = "";

			if ((cost = crashOfferRent(ch, recep, FALSE, mode)) == 0)
				return (TRUE);
			if (mode == RENT_FACTOR)
				buf = Printf.format("$n tells you, 'Rent will cost you %d gold coins per day.'", cost);
			else if (mode == CRYO_FACTOR)
				buf = Printf.format("$n tells you, 'It will cost you %d gold coins to be frozen.'", cost);
			Comm.act(buf, FALSE, recep, null, ch, Comm.TO_VICT);

			if (cost > GET_GOLD(ch) + GET_BANK_GOLD(ch)) {
				Comm.act("$n tells you, '...which I see you can't afford.'",
						FALSE, recep, null, ch, Comm.TO_VICT);
				return (TRUE);
			}
			if (cost != 0 && (mode == RENT_FACTOR))
				crashRentDeadline(ch, recep, cost);

			if (mode == RENT_FACTOR) {
				Comm.act("$n stores your belongings and helps you into your private chamber.", FALSE, recep, null, ch, Comm.TO_VICT);
				crashRentsave(ch, cost);
				mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s has rented (%d/day, %d tot.)",
						GET_NAME(ch), cost, GET_GOLD(ch) + GET_BANK_GOLD(ch));
			} else {			/* cryo */
				Comm.act("$n stores your belongings and helps you into your private chamber.\r\n"
						+ "A white mist appears in the room, chilling you to the bone...\r\n"
						+ "You begin to lose consciousness...",
						FALSE, recep, null, ch, Comm.TO_VICT);
				crashCryosave(ch, cost);
				mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), TRUE, "%s has cryo-rented.", GET_NAME(ch));
				ch.setPlayerFlag(PlayerFlag.CRYO);
			}

			Comm.act("$n helps $N into $S private chamber.", FALSE, ch, null, recep, Comm.TO_NOTVICT);

			GET_LOADROOM(ch, GET_ROOM_VNUM(IN_ROOM(ch)));
			extractChar(ch);	/* It saves. */
		} else {
			crashOfferRent(ch, recep, TRUE, mode);
			Comm.act("$N gives $n an offer.", FALSE, ch, null, recep, Comm.TO_ROOM);
		}
		return (TRUE);
	}

	public static final Special receptionist = ObjSave::receptionist;
	public static final Special cryogenicist = ObjSave::cryogenicist;

	/* SPECIAL(receptionist) */
	public static int receptionist(CharData ch, Object me, int cmd, String argument) {
		return (genReceptionist(ch, (CharData) me, cmd, argument, RENT_FACTOR));
	}

	/* SPECIAL(cryogenicist) */
	public static int cryogenicist(CharData ch, Object me, int cmd, String argument) {
		return (genReceptionist(ch, (CharData) me, cmd, argument, CRYO_FACTOR));
	}

	public static void crashSaveAll() {
		DescriptorData d;
		for (d = Db.descriptorList; d != null; d = d.next) {
			if ((STATE(d) == ConnectionState.PLAYING) && !IS_NPC(d.character)) {
				if (d.character.isPlayerFlagged(PlayerFlag.CRASH)) {
					crashCrashsave(d.character);
					Db.saveChar(d.character);
					d.character.removePlayerFlag(PlayerFlag.CRASH);
				}
			}
		}
	}
}
