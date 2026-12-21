// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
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

import static com.dukemud.Game.game;
import static com.dukemud.Handler.equipChar;
import static com.dukemud.Handler.extractChar;
import static com.dukemud.Handler.extractObj;
import static com.dukemud.Handler.invalidAlign;
import static com.dukemud.Handler.objFromChar;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Handler.objToObj;
import static com.dukemud.Handler.unequipChar;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.CRASH_FILE;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.SECS_PER_REAL_DAY;
import static com.dukemud.Utils.getFilename;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.time;

import com.dukemud.Structs.IntRef;
import com.dukemud.Structs.Special;
import com.dukemud.act.ActSocial;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ObjData;
import com.dukemud.model.ObjFileElem;
import com.dukemud.model.RentInfo;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.RentCode;
import com.dukemud.type.WearPosition;
import java.nio.ByteBuffer;

/**
 * Port of CircleMUD 3.1 objsave.c: saving and loading of rent / crash files.
 *
 * <p>USE_AUTOEQ is 0 in structs.h, so obj_file_elem has no location field and (as in C) everything
 * loads into the inventory.
 */
public final class ObjSave {
  private ObjSave() {}

  /* these factors should be unique integers */
  public static final int RENT_FACTOR = 1;
  public static final int CRYO_FACTOR = 4;

  public static final int LOC_INVENTORY = 0;
  public static final int MAX_BAG_ROWS = 5;

  /* fread(&rent, sizeof(struct rent_info), 1, fl): null when fewer than a full record was read */
  private static RentInfo freadRent(CFile fl) {
    byte[] b = new byte[RentInfo.SIZE];
    if (fl.fread(b, 0, b.length) < b.length) {
      return null;
    }
    return RentInfo.read(newWrap(b), 0);
  }

  static ObjFileElem freadObject(CFile fl) {
    byte[] b = new byte[ObjFileElem.SIZE];
    if (fl.fread(b, 0, b.length) < b.length) {
      return null;
    }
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
    if ((itemnum = Db.realObject(object.getItemNumber())) == NOTHING) {
      return (null);
    }

    obj = Db.readObject(itemnum, Db.REAL);
    obj.setVal(0, object.getValue(0));
    obj.setVal(1, object.getValue(1));
    obj.setVal(2, object.getValue(2));
    obj.setVal(3, object.getValue(3));
    obj.extraFlags(Flags.fromBits(object.getExtraFlags()));
    obj.setWeight(object.getWeight());
    obj.setTimer(object.getTimer());
    obj.affectFlags(Flags.fromBits(object.getBitvector()));

    for (j = 0; j < MAX_OBJ_AFFECT; j++) {
      obj.getAffected(j).setLocation(object.getAffected(j).getLocation());
      obj.getAffected(j).setModifier(object.getAffected(j).getModifier());
    }

    return (obj);
  }

  public static boolean objToStore(ObjData obj, CFile fl, int location) {
    int j;
    ObjFileElem object = new ObjFileElem();

    object.setItemNumber(obj.getVnum());
    object.setValue(0, obj.getVal(0));
    object.setValue(1, obj.getVal(1));
    object.setValue(2, obj.getVal(2));
    object.setValue(3, obj.getVal(3));
    object.setExtraFlags((int) obj.extraFlags().bits());
    object.setWeight(obj.getWeight());
    object.setTimer(obj.getTimer());
    object.setBitvector(obj.affectFlags().bits());
    for (j = 0; j < MAX_OBJ_AFFECT; j++) {
      object.getAffected(j).setLocation(obj.getAffected(j).getLocation());
      object.getAffected(j).setModifier(obj.getAffected(j).getModifier());
    }

    byte[] b = new byte[ObjFileElem.SIZE];
    object.write(newWrap(b), 0);
    if (fl.fwrite(b, 0, b.length) < b.length) {
      log("SYSERR: error writing object in Obj_to_store");
      return false;
    }
    return true;
  }

  /*
   * AutoEQ by Burkhard Knopf <burkhard.knopf@informatik.tu-clausthal.de>
   */
  public static void autoEquip(CharData ch, ObjData obj, int location) {
    /* Lots of checks... */
    if (location > 0) {
      /* Was wearing it. */
      WearPosition pos = WearPosition.fromValue(location - 1);
      if (pos == null) /* not a wear position: the C default case */ {
        location = LOC_INVENTORY;
      } else {
        switch (pos) {
          case LIGHT:
            break;
          case FINGER_R:
          case FINGER_L:
            if (!obj.canWear(ObjWearFlag.FINGER)) /* not fitting :( */ {
              location = LOC_INVENTORY;
            }
            break;
          case NECK_1:
          case NECK_2:
            if (!obj.canWear(ObjWearFlag.NECK)) {
              location = LOC_INVENTORY;
            }
            break;
          case BODY:
            if (!obj.canWear(ObjWearFlag.BODY)) {
              location = LOC_INVENTORY;
            }
            break;
          case HEAD:
            if (!obj.canWear(ObjWearFlag.HEAD)) {
              location = LOC_INVENTORY;
            }
            break;
          case LEGS:
            if (!obj.canWear(ObjWearFlag.LEGS)) {
              location = LOC_INVENTORY;
            }
            break;
          case FEET:
            if (!obj.canWear(ObjWearFlag.FEET)) {
              location = LOC_INVENTORY;
            }
            break;
          case HANDS:
            if (!obj.canWear(ObjWearFlag.HANDS)) {
              location = LOC_INVENTORY;
            }
            break;
          case ARMS:
            if (!obj.canWear(ObjWearFlag.ARMS)) {
              location = LOC_INVENTORY;
            }
            break;
          case SHIELD:
            if (!obj.canWear(ObjWearFlag.SHIELD)) {
              location = LOC_INVENTORY;
            }
            break;
          case ABOUT:
            if (!obj.canWear(ObjWearFlag.ABOUT)) {
              location = LOC_INVENTORY;
            }
            break;
          case WAIST:
            if (!obj.canWear(ObjWearFlag.WAIST)) {
              location = LOC_INVENTORY;
            }
            break;
          case WRIST_R:
          case WRIST_L:
            if (!obj.canWear(ObjWearFlag.WRIST)) {
              location = LOC_INVENTORY;
            }
            break;
          case WIELD:
            if (!obj.canWear(ObjWearFlag.WIELD)) {
              location = LOC_INVENTORY;
            }
            break;
          case HOLD:
            if (obj.canWear(ObjWearFlag.HOLD)) {
              break;
            }
            if (ch.isWarrior()
                && obj.canWear(ObjWearFlag.WIELD)
                && obj.getType() == ItemType.WEAPON) {
              break;
            }
            location = LOC_INVENTORY;
            break;
          default:
            location = LOC_INVENTORY;
        }
      }

      if (location > 0) {
        /* Wearable. */
        if (ch.getEq(pos) == null) {
          /*
           * Check the characters's alignment to prevent them from being
           * zapped through the auto-equipping.
           */
          if (invalidAlign(ch, obj) || PlayerClass.invalidClass(ch, obj)) {
            location = LOC_INVENTORY;
          } else {
            equipChar(ch, obj, pos);
          }
        } else {
          /* Oops, saved a player with double equipment? */
          mudlog(
              BRF,
              LVL_IMMORT,
              true,
              "SYSERR: autoeq: '%s' already equipped in position %d.",
              ch.getName(),
              location);
          location = LOC_INVENTORY;
        }
      }
    }
    if (location <= 0) /* Inventory */ {
      objToChar(obj, ch);
    }
  }

  public static boolean crashDeleteFile(String name) {
    StringBuilder filename = new StringBuilder();
    CFile fl;

    if (!getFilename(filename, 50, CRASH_FILE, name)) {
      return false;
    }
    if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
      if (CFile.exists(filename.toString())) /* if it fails but NOT because of no file */ {
        log("SYSERR: deleting crash file %s (1)", filename);
      }
      return false;
    }
    fl.fclose();

    /* if it fails, NOT because of no file */
    if (CFile.remove(filename.toString()) < 0 && CFile.exists(filename.toString())) {
      log("SYSERR: deleting crash file %s (2)", filename);
    }

    return true;
  }

  public static boolean crashDeleteCrashfile(CharData ch) {
    StringBuilder filename = new StringBuilder();
    RentInfo rent;
    CFile fl;

    if (!getFilename(filename, MAX_INPUT_LENGTH, CRASH_FILE, ch.getName())) {
      return false;
    }
    if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
      if (CFile.exists(filename.toString())) /* if it fails, NOT because of no file */ {
        log("SYSERR: checking for crash file %s (3)", filename);
      }
      return false;
    }
    rent = freadRent(fl);
    fl.fclose();

    if (rent == null) {
      return false;
    }

    if (rent.code() == RentCode.CRASH) {
      crashDeleteFile(ch.getName());
    }

    return true;
  }

  public static boolean crashCleanFile(String name) {
    StringBuilder filename = new StringBuilder();
    RentInfo rent;
    CFile fl;

    if (!getFilename(filename, MAX_STRING_LENGTH, CRASH_FILE, name)) {
      return false;
    }
    /*
     * open for write so that permission problems will be flagged now, at boot
     * time.
     */
    if ((fl = CFile.fopen(filename.toString(), "r+b")) == null) {
      if (CFile.exists(filename.toString())) /* if it fails, NOT because of no file */ {
        log("SYSERR: OPENING OBJECT FILE %s (4)", filename);
      }
      return false;
    }
    rent = freadRent(fl);
    fl.fclose();

    if (rent == null) {
      return false;
    }

    if ((rent.code() == RentCode.CRASH)
        || (rent.code() == RentCode.FORCED)
        || (rent.code() == RentCode.TIMEDOUT)) {
      if (rent.getTime() < time(0) - ((long) Config.crashFileTimeout * SECS_PER_REAL_DAY)) {
        String filetype;

        crashDeleteFile(name);
        switch (rent.code()) {
          case CRASH:
            filetype = "crash";
            break;
          case FORCED:
            filetype = "forced rent";
            break;
          case TIMEDOUT:
            filetype = "idlesave";
            break;
          default:
            filetype = "UNKNOWN!";
            break;
        }
        log("    Deleting %s's %s file.", name, filetype);
        return true;
      }
      /* Must retrieve rented items w/in 30 days */
    } else if (rent.code() == RentCode.RENTED) {
      if (rent.getTime() < time(0) - ((long) Config.rentFileTimeout * SECS_PER_REAL_DAY)) {
        crashDeleteFile(name);
        log("    Deleting %s's rent file.", name);
        return true;
      }
    }
    return false;
  }

  public static void updateObjFile() {
    int i;

    for (i = 0; i <= game.topOfPTable; i++) {
      if (!game.playerTable[i].name.isEmpty()) {
        crashCleanFile(game.playerTable[i].name);
      }
    }
  }

  public static void crashListrent(CharData ch, String name) {
    CFile fl;
    StringBuilder filename = new StringBuilder();
    ObjFileElem object;
    ObjData obj;
    RentInfo rent;

    if (!getFilename(filename, MAX_INPUT_LENGTH, CRASH_FILE, name)) {
      return;
    }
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
    switch (rent.code()) {
      case RENTED:
        Comm.sendToChar(ch, "Rent\r\n");
        break;
      case CRASH:
        Comm.sendToChar(ch, "Crash\r\n");
        break;
      case CRYO:
        Comm.sendToChar(ch, "Cryo\r\n");
        break;
      case TIMEDOUT:
      case FORCED:
        Comm.sendToChar(ch, "TimedOut\r\n");
        break;
      default:
        Comm.sendToChar(ch, "Undef\r\n");
        break;
    }
    while (!fl.feof()) {
      object = freadObject(fl);
      if (!fl.feof() && object != null) {
        if (Db.realObject(object.getItemNumber()) != NOTHING) {
          obj = Db.readObject(object.getItemNumber(), Db.VIRTUAL);
          Comm.sendToChar(
              ch,
              " [%5d] (%5dau) %-20s\r\n",
              object.getItemNumber(),
              obj.getRent(),
              obj.getShortDescription());
          extractObj(obj);
        }
      }
    }
    fl.fclose();
  }

  public static boolean crashWriteRentcode(CharData ch, CFile fl, RentInfo rent) {
    byte[] b = new byte[RentInfo.SIZE];
    rent.write(newWrap(b), 0);
    if (fl.fwrite(b, 0, b.length) < b.length) {
      log("SYSERR: writing rent code");
      return false;
    }
    return true;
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
    int cost;
    int numObjs = 0;
    int j;
    RentCode origRentCode;
    float numOfDays;
    /* AutoEQ addition. */
    ObjData obj;
    ObjData obj2;
    ObjData[] contRow = new ObjData[MAX_BAG_ROWS];
    IntRef locref = new IntRef();
    int location;

    /* Empty all of the container lists (you never know ...) */
    for (j = 0; j < MAX_BAG_ROWS; j++) {
      contRow[j] = null;
    }

    if (!getFilename(filename, MAX_STRING_LENGTH, CRASH_FILE, ch.getName())) {
      return (1);
    }
    if ((fl = CFile.fopen(filename.toString(), "r+b")) == null) {
      if (CFile.exists(filename.toString())) {
        /* if it fails, NOT because of no file */
        log("SYSERR: READING OBJECT FILE %s (5)", filename);
        Comm.sendToChar(
            ch,
            "\r\n********************* NOTICE *********************\r\n"
                + "There was a problem loading your objects from disk.\r\n"
                + "Contact a God for assistance.\r\n");
      }
      mudlog(
          NRM,
          MAX(LVL_IMMORT, ch.getInvisLevel()),
          true,
          "%s entering game with no equipment.",
          ch.getName());
      return (1);
    }
    if (!fl.feof()) {
      rent = freadRent(fl);
    } else {
      log("SYSERR: Crash_load: %s's rent file was empty!", ch.getName());
      return (1);
    }
    if (rent == null) {
      /* C would use an uninitialised struct here */
      log("SYSERR: Crash_load: %s's rent file was empty!", ch.getName());
      fl.fclose();
      return (1);
    }

    if (rent.code() == RentCode.RENTED || rent.code() == RentCode.TIMEDOUT) {
      numOfDays = (float) (time(0) - rent.getTime()) / SECS_PER_REAL_DAY;
      cost = (int) (rent.getNetCostPerDiem() * numOfDays);
      if (cost > ch.getGold() + ch.getBankGold()) {
        fl.fclose();
        mudlog(
            BRF,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s entering game, rented equipment lost (no $).",
            ch.getName());
        crashCrashsave(ch);
        return (2);
      } else {
        ch.setBankGold(ch.getBankGold() - MAX(cost - ch.getGold(), 0));
        ch.setGold(MAX(ch.getGold() - cost, 0));
        Db.saveChar(ch);
      }
    }
    switch (origRentCode = rent.code()) {
      case RENTED:
        mudlog(
            NRM,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s un-renting and entering game.",
            ch.getName());
        break;
      case CRASH:
        mudlog(
            NRM,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s retrieving crash-saved items and entering game.",
            ch.getName());
        break;
      case CRYO:
        mudlog(
            NRM,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s un-cryo'ing and entering game.",
            ch.getName());
        break;
      case FORCED:
      case TIMEDOUT:
        mudlog(
            NRM,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s retrieving force-saved items and entering game.",
            ch.getName());
        break;
      default:
        mudlog(
            BRF,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "SYSERR: %s entering game with undefined rent code %d.",
            ch.getName(),
            rent.getRentcode());
        break;
    }

    while (!fl.feof()) {
      object = freadObject(fl);
      if (fl.feof() || object == null) {
        break;
      }
      ++numObjs;
      if ((obj = objFromStore(object, locref)) == null) {
        continue;
      }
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
      if (location > 0) {
        /* Equipped */
        for (j = MAX_BAG_ROWS - 1; j > 0; j--) {
          if (contRow[j] != null) {
            /* No container, back to inventory. */
            for (; contRow[j] != null; contRow[j] = obj2) {
              obj2 = contRow[j].getNextContent();
              objToChar(contRow[j], ch);
            }
            contRow[j] = null;
          }
        }
        if (contRow[0] != null) {
          /* Content list existing. */
          if (obj.getType() == ItemType.CONTAINER) {
            /* Remove object, fill it, equip again. */
            obj = unequipChar(ch, WearPosition.fromValue(location - 1));
            obj.setContains(null); /* Should be NULL anyway, but just in case. */
            for (; contRow[0] != null; contRow[0] = obj2) {
              obj2 = contRow[0].getNextContent();
              objToObj(contRow[0], obj);
            }
            equipChar(ch, obj, WearPosition.fromValue(location - 1));
          } else {
            /* Object isn't container, empty the list. */
            for (; contRow[0] != null; contRow[0] = obj2) {
              obj2 = contRow[0].getNextContent();
              objToChar(contRow[0], ch);
            }
            contRow[0] = null;
          }
        }
      } else {
        /* location <= 0 */
        for (j = MAX_BAG_ROWS - 1; j > -location; j--) {
          if (contRow[j] != null) {
            /* No container, back to inventory. */
            for (; contRow[j] != null; contRow[j] = obj2) {
              obj2 = contRow[j].getNextContent();
              objToChar(contRow[j], ch);
            }
            contRow[j] = null;
          }
        }
        if (j == -location && contRow[j] != null) {
          /* Content list exists. */
          if (obj.getType() == ItemType.CONTAINER) {
            /* Take the item, fill it, and give it back. */
            objFromChar(obj);
            obj.setContains(null);
            for (; contRow[j] != null; contRow[j] = obj2) {
              obj2 = contRow[j].getNextContent();
              objToObj(contRow[j], obj);
            }
            objToChar(obj, ch); /* Add to inventory first. */
          } else {
            /* Object isn't container, empty content list. */
            for (; contRow[j] != null; contRow[j] = obj2) {
              obj2 = contRow[j].getNextContent();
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
            while (obj2.getNextContent() != null) {
              obj2 = obj2.getNextContent();
            }
            obj2.setNextContent(obj);
          } else {
            contRow[-location - 1] = obj;
          }
        }
      }
    }

    /* Little hoarding check. -gg 3/1/98 */
    mudlog(
        NRM,
        MAX(ch.getInvisLevel(), LVL_GOD),
        true,
        "%s (level %d) has %d object%s (max %d).",
        ch.getName(),
        ch.getLevel(),
        numObjs,
        numObjs != 1 ? "s" : "",
        Config.maxObjSave);

    /* turn this into a crash file by re-writing the control block */
    rent.setCode(RentCode.CRASH);
    rent.setTime((int) time(0));
    fl.rewind();
    crashWriteRentcode(ch, fl, rent);

    fl.fclose();

    if ((origRentCode == RentCode.RENTED) || (origRentCode == RentCode.CRYO)) {
      return (0);
    } else {
      return (1);
    }
  }

  public static boolean crashSave(ObjData obj, CFile fp, int location) {
    ObjData tmp;
    boolean result;

    if (obj != null) {
      crashSave(obj.getNextContent(), fp, location);
      crashSave(obj.getContains(), fp, MIN(0, location) - 1);
      result = objToStore(obj, fp, location);

      for (tmp = obj.getInObj(); tmp != null; tmp = tmp.getInObj()) {
        tmp.setWeight(tmp.getWeight() - obj.getWeight());
      }

      if (!result) {
        return false;
      }
    }
    return true;
  }

  public static void crashRestoreWeight(ObjData obj) {
    if (obj != null) {
      crashRestoreWeight(obj.getContains());
      crashRestoreWeight(obj.getNextContent());
      if (obj.getInObj() != null) {
        obj.getInObj().setWeight(obj.getInObj().getWeight() + obj.getWeight());
      }
    }
  }

  /*
   * Get !RENT items from equipment to inventory and
   * extract !RENT out of worn containers.
   */
  public static void crashExtractNorentEq(CharData ch) {
    int j;

    for (j = 0; j < NUM_WEARS; j++) {
      if (ch.getEq(j) == null) {
        continue;
      }

      if (crashIsUnrentable(ch.getEq(j))) {
        objToChar(unequipChar(ch, WearPosition.fromValue(j)), ch);
      } else {
        crashExtractNorents(ch.getEq(j));
      }
    }
  }

  public static void crashExtractObjs(ObjData obj) {
    if (obj != null) {
      crashExtractObjs(obj.getContains());
      crashExtractObjs(obj.getNextContent());
      extractObj(obj);
    }
  }

  public static boolean crashIsUnrentable(ObjData obj) {
    if (obj == null) {
      return false;
    }

    if (obj.isExtraFlagged(ObjExtraFlag.NORENT)
        || obj.getRent() < 0
        || obj.getRnum() == NOTHING
        || obj.getType() == ItemType.KEY) {
      return true;
    }

    return false;
  }

  public static void crashExtractNorents(ObjData obj) {
    if (obj != null) {
      crashExtractNorents(obj.getContains());
      crashExtractNorents(obj.getNextContent());
      if (crashIsUnrentable(obj)) {
        extractObj(obj);
      }
    }
  }

  public static void crashExtractExpensive(ObjData obj) {
    ObjData tobj;
    ObjData max;

    max = obj;
    for (tobj = obj; tobj != null; tobj = tobj.getNextContent()) {
      if (tobj.getRent() > max.getRent()) {
        max = tobj;
      }
    }
    extractObj(max);
  }

  public static void crashCalculateRent(ObjData obj, IntRef cost) {
    if (obj != null) {
      cost.value += MAX(0, obj.getRent());
      crashCalculateRent(obj.getContains(), cost);
      crashCalculateRent(obj.getNextContent(), cost);
    }
  }

  public static void crashCrashsave(CharData ch) {
    StringBuilder buf = new StringBuilder();
    RentInfo rent = new RentInfo();
    int j;
    CFile fp;

    if (ch.isNpc()) {
      return;
    }

    if (!getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, ch.getName())) {
      return;
    }
    if ((fp = CFile.fopen(buf.toString(), "wb")) == null) {
      return;
    }

    rent.setCode(RentCode.CRASH);
    rent.setTime((int) time(0));
    if (!crashWriteRentcode(ch, fp, rent)) {
      fp.fclose();
      return;
    }

    for (j = 0; j < NUM_WEARS; j++) {
      if (ch.getEq(j) != null) {
        if (!crashSave(ch.getEq(j), fp, j + 1)) {
          fp.fclose();
          return;
        }
        crashRestoreWeight(ch.getEq(j));
      }
    }

    if (!crashSave(ch.getCarrying(), fp, 0)) {
      fp.fclose();
      return;
    }
    crashRestoreWeight(ch.getCarrying());

    fp.fclose();
    ch.removePlayerFlag(PlayerFlag.CRASH);
  }

  public static void crashIdlesave(CharData ch) {
    StringBuilder buf = new StringBuilder();
    RentInfo rent = new RentInfo();
    int j;
    IntRef cost = new IntRef();
    IntRef costEq = new IntRef();
    CFile fp;

    if (ch.isNpc()) {
      return;
    }

    if (!getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, ch.getName())) {
      return;
    }
    if ((fp = CFile.fopen(buf.toString(), "wb")) == null) {
      return;
    }

    crashExtractNorentEq(ch);
    crashExtractNorents(ch.getCarrying());

    cost.value = 0;
    crashCalculateRent(ch.getCarrying(), cost);

    costEq.value = 0;
    for (j = 0; j < NUM_WEARS; j++) {
      crashCalculateRent(ch.getEq(j), costEq);
    }

    cost.value += costEq.value;
    cost.value *= 2; /* forcerent cost is 2x normal rent */

    if (cost.value > ch.getGold() + ch.getBankGold()) {
      for (j = 0; j < NUM_WEARS; j++) /* Unequip players with low gold. */ {
        if (ch.getEq(j) != null) {
          objToChar(unequipChar(ch, WearPosition.fromValue(j)), ch);
        }
      }

      while ((cost.value > ch.getGold() + ch.getBankGold()) && ch.getCarrying() != null) {
        crashExtractExpensive(ch.getCarrying());
        cost.value = 0;
        crashCalculateRent(ch.getCarrying(), cost);
        cost.value *= 2;
      }
    }

    if (ch.getCarrying() == null) {
      for (j = 0; j < NUM_WEARS && ch.getEq(j) == null; j++) /* Nothing */ {}
      if (j == NUM_WEARS) {
        /* No equipment or inventory. */
        fp.fclose();
        crashDeleteFile(ch.getName());
        return;
      }
    }
    rent.setNetCostPerDiem(cost.value);

    rent.setCode(RentCode.TIMEDOUT);
    rent.setTime((int) time(0));
    rent.setGold(ch.getGold());
    rent.setAccount(ch.getBankGold());
    if (!crashWriteRentcode(ch, fp, rent)) {
      fp.fclose();
      return;
    }
    for (j = 0; j < NUM_WEARS; j++) {
      if (ch.getEq(j) != null) {
        if (!crashSave(ch.getEq(j), fp, j + 1)) {
          fp.fclose();
          return;
        }
        crashRestoreWeight(ch.getEq(j));
        crashExtractObjs(ch.getEq(j));
      }
    }
    if (!crashSave(ch.getCarrying(), fp, 0)) {
      fp.fclose();
      return;
    }
    fp.fclose();

    crashExtractObjs(ch.getCarrying());
  }

  public static void crashRentsave(CharData ch, int cost) {
    StringBuilder buf = new StringBuilder();
    RentInfo rent = new RentInfo();
    int j;
    CFile fp;

    if (ch.isNpc()) {
      return;
    }

    if (!getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, ch.getName())) {
      return;
    }
    if ((fp = CFile.fopen(buf.toString(), "wb")) == null) {
      return;
    }

    crashExtractNorentEq(ch);
    crashExtractNorents(ch.getCarrying());

    rent.setNetCostPerDiem(cost);
    rent.setCode(RentCode.RENTED);
    rent.setTime((int) time(0));
    rent.setGold(ch.getGold());
    rent.setAccount(ch.getBankGold());
    if (!crashWriteRentcode(ch, fp, rent)) {
      fp.fclose();
      return;
    }
    for (j = 0; j < NUM_WEARS; j++) {
      if (ch.getEq(j) != null) {
        if (!crashSave(ch.getEq(j), fp, j + 1)) {
          fp.fclose();
          return;
        }
        crashRestoreWeight(ch.getEq(j));
        crashExtractObjs(ch.getEq(j));
      }
    }
    if (!crashSave(ch.getCarrying(), fp, 0)) {
      fp.fclose();
      return;
    }
    fp.fclose();

    crashExtractObjs(ch.getCarrying());
  }

  public static void crashCryosave(CharData ch, int cost) {
    StringBuilder buf = new StringBuilder();
    RentInfo rent = new RentInfo();
    int j;
    CFile fp;

    if (ch.isNpc()) {
      return;
    }

    if (!getFilename(buf, MAX_INPUT_LENGTH, CRASH_FILE, ch.getName())) {
      return;
    }
    if ((fp = CFile.fopen(buf.toString(), "wb")) == null) {
      return;
    }

    crashExtractNorentEq(ch);
    crashExtractNorents(ch.getCarrying());

    ch.setGold(MAX(0, ch.getGold() - cost));

    rent.setCode(RentCode.CRYO);
    rent.setTime((int) time(0));
    rent.setGold(ch.getGold());
    rent.setAccount(ch.getBankGold());
    rent.setNetCostPerDiem(0);
    if (!crashWriteRentcode(ch, fp, rent)) {
      fp.fclose();
      return;
    }
    for (j = 0; j < NUM_WEARS; j++) {
      if (ch.getEq(j) != null) {
        if (!crashSave(ch.getEq(j), fp, j + 1)) {
          fp.fclose();
          return;
        }
        crashRestoreWeight(ch.getEq(j));
        crashExtractObjs(ch.getEq(j));
      }
    }
    if (!crashSave(ch.getCarrying(), fp, 0)) {
      fp.fclose();
      return;
    }
    fp.fclose();

    crashExtractObjs(ch.getCarrying());
    ch.setPlayerFlag(PlayerFlag.CRYO);
  }

  /* ************************************************************************
   * Routines used for the receptionist   *
   ************************************************************************* */

  public static void crashRentDeadline(CharData ch, CharData recep, long cost) {
    String buf;
    long rentDeadline;

    if (cost == 0) {
      return;
    }

    rentDeadline = ((ch.getGold() + ch.getBankGold()) / cost);
    buf =
        Printf.format(
            "$n tells you, 'You can rent for %ld day%s with the gold you have\r\n"
                + "on hand and in the bank.'\r\n",
            rentDeadline, rentDeadline != 1 ? "s" : "");
    Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);
  }

  public static int crashReportUnrentables(CharData ch, CharData recep, ObjData obj) {
    int hasNorents = 0;

    if (obj != null) {
      if (crashIsUnrentable(obj)) {
        String buf;

        hasNorents = 1;
        buf = Printf.format("$n tells you, 'You cannot store %s.'", obj.shortDescFor(ch));
        Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);
      }
      hasNorents += crashReportUnrentables(ch, recep, obj.getContains());
      hasNorents += crashReportUnrentables(ch, recep, obj.getNextContent());
    }
    return (hasNorents);
  }

  /* cost and nitems are C "long *" out-parameters */
  public static void crashReportRent(
      CharData ch,
      CharData recep,
      ObjData obj,
      long[] cost,
      long[] nitems,
      boolean display,
      int factor) {
    if (obj != null) {
      if (!crashIsUnrentable(obj)) {
        nitems[0]++;
        cost[0] += MAX(0, (obj.getRent() * factor));
        if (display) {
          String buf;

          buf =
              Printf.format(
                  "$n tells you, '%5d coins for %s..'",
                  obj.getRent() * factor, obj.shortDescFor(ch));
          Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);
        }
      }
      crashReportRent(ch, recep, obj.getContains(), cost, nitems, display, factor);
      crashReportRent(ch, recep, obj.getNextContent(), cost, nitems, display, factor);
    }
  }

  public static int crashOfferRent(CharData ch, CharData recep, boolean display, int factor) {
    int i;
    long[] totalcost = {0};
    long[] numitems = {0};
    long norent;

    norent = crashReportUnrentables(ch, recep, ch.getCarrying());
    for (i = 0; i < NUM_WEARS; i++) {
      norent += crashReportUnrentables(ch, recep, ch.getEq(i));
    }

    if (norent != 0) {
      return (0);
    }

    totalcost[0] = Config.minRentCost * factor;

    crashReportRent(ch, recep, ch.getCarrying(), totalcost, numitems, display, factor);

    for (i = 0; i < NUM_WEARS; i++) {
      crashReportRent(ch, recep, ch.getEq(i), totalcost, numitems, display, factor);
    }

    if (numitems[0] == 0) {
      Comm.act(
          "$n tells you, 'But you are not carrying anything!  Just quit!'",
          false,
          recep,
          null,
          ch,
          Comm.TO_VICT);
      return (0);
    }
    if (numitems[0] > Config.maxObjSave) {
      String buf;

      buf =
          Printf.format(
              "$n tells you, 'Sorry, but I cannot store more than %d items.'", Config.maxObjSave);
      Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);
      return (0);
    }
    if (display) {
      String buf;

      buf = Printf.format("$n tells you, 'Plus, my %d coin fee..'", Config.minRentCost * factor);
      Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);

      buf =
          Printf.format(
              "$n tells you, 'For a total of %ld coins%s.'",
              totalcost[0], factor == RENT_FACTOR ? " per day" : "");
      Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);

      if (totalcost[0] > ch.getGold() + ch.getBankGold()) {
        Comm.act(
            "$n tells you, '...which I see you can't afford.'",
            false,
            recep,
            null,
            ch,
            Comm.TO_VICT);
        return (0);
      } else if (factor == RENT_FACTOR) {
        crashRentDeadline(ch, recep, totalcost[0]);
      }
    }
    return ((int) totalcost[0]);
  }

  public static boolean genReceptionist(
      CharData ch, CharData recep, Command cmd, String arg, int mode) {
    int cost;
    String[] actionTable = {
      "smile", "dance", "sigh", "blush", "burp", "cough", "fart", "twiddle", "yawn"
    };

    if (cmd == null && randNumber(0, 5) == 0) {
      ActSocial.doAction(recep, null, CommandRegistry.find(actionTable[randNumber(0, 8)]), 0);
      return false;
    }

    if (ch.getDesc() == null || ch.isNpc()) {
      return false;
    }

    if (!Command.is(cmd, "offer") && !Command.is(cmd, "rent")) {
      return false;
    }

    if (!recep.isAwake()) {
      Comm.sendToChar(ch, "%s is unable to talk to you...\r\n", recep.heShe());
      return true;
    }

    if (!recep.canSee(ch)) {
      Comm.act(
          "$n says, 'I don't deal with people I can't see!'",
          false,
          recep,
          null,
          null,
          Comm.TO_ROOM);
      return true;
    }

    if (Config.freeRent) {
      Comm.act(
          "$n tells you, 'Rent is free here.  Just quit, and your objects will be saved!'",
          false,
          recep,
          null,
          ch,
          Comm.TO_VICT);
      return true;
    }

    if (Command.is(cmd, "rent")) {
      String buf = "";

      if ((cost = crashOfferRent(ch, recep, false, mode)) == 0) {
        return true;
      }
      if (mode == RENT_FACTOR) {
        buf = Printf.format("$n tells you, 'Rent will cost you %d gold coins per day.'", cost);
      } else if (mode == CRYO_FACTOR) {
        buf = Printf.format("$n tells you, 'It will cost you %d gold coins to be frozen.'", cost);
      }
      Comm.act(buf, false, recep, null, ch, Comm.TO_VICT);

      if (cost > ch.getGold() + ch.getBankGold()) {
        Comm.act(
            "$n tells you, '...which I see you can't afford.'",
            false,
            recep,
            null,
            ch,
            Comm.TO_VICT);
        return true;
      }
      if (cost != 0 && (mode == RENT_FACTOR)) {
        crashRentDeadline(ch, recep, cost);
      }

      if (mode == RENT_FACTOR) {
        Comm.act(
            "$n stores your belongings and helps you into your private chamber.",
            false,
            recep,
            null,
            ch,
            Comm.TO_VICT);
        crashRentsave(ch, cost);
        mudlog(
            NRM,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s has rented (%d/day, %d tot.)",
            ch.getName(),
            cost,
            ch.getGold() + ch.getBankGold());
      } else {
        /* cryo */
        Comm.act(
            "$n stores your belongings and helps you into your private chamber.\r\n"
                + "A white mist appears in the room, chilling you to the bone...\r\n"
                + "You begin to lose consciousness...",
            false,
            recep,
            null,
            ch,
            Comm.TO_VICT);
        crashCryosave(ch, cost);
        mudlog(NRM, MAX(LVL_IMMORT, ch.getInvisLevel()), true, "%s has cryo-rented.", ch.getName());
        ch.setPlayerFlag(PlayerFlag.CRYO);
      }

      Comm.act("$n helps $N into $S private chamber.", false, ch, null, recep, Comm.TO_NOTVICT);

      ch.setLoadRoom(GET_ROOM_VNUM(ch.getInRoom()));
      extractChar(ch); /* It saves. */
    } else {
      crashOfferRent(ch, recep, true, mode);
      Comm.act("$N gives $n an offer.", false, ch, null, recep, Comm.TO_ROOM);
    }
    return true;
  }

  public static final Special receptionist = ObjSave::receptionist;
  public static final Special cryogenicist = ObjSave::cryogenicist;

  /* SPECIAL(receptionist) */
  public static boolean receptionist(CharData ch, Object me, Command cmd, String argument) {
    return (genReceptionist(ch, (CharData) me, cmd, argument, RENT_FACTOR));
  }

  /* SPECIAL(cryogenicist) */
  public static boolean cryogenicist(CharData ch, Object me, Command cmd, String argument) {
    return (genReceptionist(ch, (CharData) me, cmd, argument, CRYO_FACTOR));
  }

  public static void crashSaveAll() {
    DescriptorData d;
    for (d = game.descriptorList; d != null; d = d.getNext()) {
      if ((d.getState() == ConnectionState.PLAYING) && !d.getCharacter().isNpc()) {
        if (d.getCharacter().isPlayerFlagged(PlayerFlag.CRASH)) {
          crashCrashsave(d.getCharacter());
          Db.saveChar(d.getCharacter());
          d.getCharacter().removePlayerFlag(PlayerFlag.CRASH);
        }
      }
    }
  }
}
