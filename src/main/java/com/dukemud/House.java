// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): house.c, house.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: house.c                                       Part of CircleMUD *
// *  Usage: Handling of player houses                                       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Db.HCONTROL_FILE;
import static com.dukemud.Db.LIB_HOUSE;
import static com.dukemud.Db.atoi;
import static com.dukemud.Db.freeObj;
import static com.dukemud.Db.getIdByName;
import static com.dukemud.Db.getNameById;
import static com.dukemud.Db.realRoom;
import static com.dukemud.Game.game;
import static com.dukemud.Interpreter.halfChop;
import static com.dukemud.Interpreter.isAbbrev;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.searchBlock;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_OF_DIRS;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.asctime;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.strlcpyCopy;

import com.dukemud.Structs.IntRef;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.model.ObjFileElem;
import com.dukemud.type.Direction;
import com.dukemud.type.RoomFlag;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Port of house.c / house.h: handling of player houses. */
public final class House {
  private House() {}

  /* ---- house.h ---- */
  public static final int MAX_HOUSES = 100;
  public static final int MAX_GUESTS = 10;
  public static final int HOUSE_PRIVATE = 0;

  /** struct house_control_rec; 192 bytes in the 64-bit Linux layout. */
  public static class HouseControlRec {
    public static final int SIZE = 192;
    public int vnum; /* short @0   vnum of this house */
    public int atrium; /* short @2   vnum of atrium */
    public int exitNum; /* short @4   direction of house's exit */
    public long builtOn; /* @8  date this house was built */
    public int mode; /* int @16 mode of ownership */
    public long owner; /* @24 idnum of house's owner */
    public int numOfGuests; /* int @32 how many guests for house */
    public long[] guests = new long[MAX_GUESTS]; /* @40 idnums of house's guests */
    public long lastPayment; /* @120 date of last house payment */
    public long[] spare = new long[8]; /* @128 */

    public void copyFrom(HouseControlRec o) {
      vnum = o.vnum;
      atrium = o.atrium;
      exitNum = o.exitNum;
      builtOn = o.builtOn;
      mode = o.mode;
      owner = o.owner;
      numOfGuests = o.numOfGuests;
      System.arraycopy(o.guests, 0, guests, 0, MAX_GUESTS);
      lastPayment = o.lastPayment;
      System.arraycopy(o.spare, 0, spare, 0, 8);
    }

    public static HouseControlRec read(byte[] b) {
      ByteBuffer bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
      HouseControlRec h = new HouseControlRec();
      h.vnum = bb.getShort(0);
      h.atrium = bb.getShort(2);
      h.exitNum = bb.getShort(4);
      h.builtOn = bb.getLong(8);
      h.mode = bb.getInt(16);
      h.owner = bb.getLong(24);
      h.numOfGuests = bb.getInt(32);
      for (int i = 0; i < MAX_GUESTS; i++) {
        h.guests[i] = bb.getLong(40 + 8 * i);
      }
      h.lastPayment = bb.getLong(120);
      for (int i = 0; i < 8; i++) {
        h.spare[i] = bb.getLong(128 + 8 * i);
      }
      return h;
    }

    public byte[] write() {
      byte[] b = new byte[SIZE];
      ByteBuffer bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
      bb.putShort(0, (short) vnum);
      bb.putShort(2, (short) atrium);
      bb.putShort(4, (short) exitNum);
      bb.putLong(8, builtOn);
      bb.putInt(16, mode);
      bb.putLong(24, owner);
      bb.putInt(32, numOfGuests);
      for (int i = 0; i < MAX_GUESTS; i++) {
        bb.putLong(40 + 8 * i, guests[i]);
      }
      bb.putLong(120, lastPayment);
      for (int i = 0; i < 8; i++) {
        bb.putLong(128 + 8 * i, spare[i]);
      }
      return b;
    }
  }

  public static int TOROOM(int room, Direction dir) {
    return game.world[room].exit(dir) != null ? game.world[room].exit(dir).getToRoom() : NOWHERE;
  }

  /* local globals */

  static {
    for (int i = 0; i < MAX_HOUSES; i++) {
      game.houseControl[i] = new HouseControlRec();
    }
  }

  /* First, the basics: finding the filename; loading/saving objects */

  /* Return a filename given a house vnum */
  public static boolean houseGetFilename(int vnum, StringBuilder filename, int maxlen) {
    if (vnum == NOWHERE) {
      return false;
    }

    filename.setLength(0);
    filename.append(strlcpyCopy(Printf.format(LIB_HOUSE + "%d.house", vnum), maxlen));
    return true;
  }

  /* Load all objects for a house */
  public static boolean houseLoad(int vnum) {
    CFile fl;
    StringBuilder filename = new StringBuilder();
    ObjFileElem object;
    int rnum;
    IntRef i = new IntRef();

    if ((rnum = realRoom(vnum)) == NOWHERE) {
      return false;
    }
    if (!houseGetFilename(vnum, filename, MAX_STRING_LENGTH)) {
      return false;
    }
    if ((fl = CFile.fopen(filename.toString(), "r+b")) == null) /* no file found */ {
      return false;
    }
    while (!fl.feof()) {
      object = ObjSave.freadObject(fl);
      if (!fl.feof() && object != null) {
        Handler.objToRoom(ObjSave.objFromStore(object, i), rnum);
      }
    }

    fl.fclose();

    return true;
  }

  /* Save all objects for a house (recursive; initial call must be followed
  by a call to House_restore_weight)  Assumes file is open already. */
  public static boolean houseSave(ObjData obj, CFile fp) {
    ObjData tmp;
    boolean result;

    if (obj != null) {
      houseSave(obj.getContains(), fp);
      houseSave(obj.getNextContent(), fp);
      result = ObjSave.objToStore(obj, fp, 0);
      if (!result) {
        return false;
      }

      for (tmp = obj.getInObj(); tmp != null; tmp = tmp.getInObj()) {
        tmp.setWeight(tmp.getWeight() - obj.getWeight());
      }
    }
    return true;
  }

  /* restore weight of containers after House_save has changed them for saving */
  public static void houseRestoreWeight(ObjData obj) {
    if (obj != null) {
      houseRestoreWeight(obj.getContains());
      houseRestoreWeight(obj.getNextContent());
      if (obj.getInObj() != null) {
        obj.getInObj().setWeight(obj.getInObj().getWeight() + obj.getWeight());
      }
    }
  }

  /* Save all objects in a house */
  public static void houseCrashsave(int vnum) {
    int rnum;
    StringBuilder buf = new StringBuilder();
    CFile fp;

    if ((rnum = realRoom(vnum)) == NOWHERE) {
      return;
    }
    if (!houseGetFilename(vnum, buf, MAX_STRING_LENGTH)) {
      return;
    }
    if ((fp = CFile.fopen(buf.toString(), "wb")) == null) {
      log("SYSERR: Error saving house file: %s", CFile.strerrorLast); /* perror */
      return;
    }
    if (!houseSave(game.world[rnum].getContents(), fp)) {
      fp.fclose();
      return;
    }
    fp.fclose();
    houseRestoreWeight(game.world[rnum].getContents());
    game.world[rnum].removeFlag(RoomFlag.HOUSE_CRASH);
  }

  /* Delete a house save file */
  public static void houseDeleteFile(int vnum) {
    StringBuilder filename = new StringBuilder();
    CFile fl;

    if (!houseGetFilename(vnum, filename, MAX_INPUT_LENGTH)) {
      return;
    }
    if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
      if (!CFile.strerrorLast.equals("No such file or directory")) {
        log("SYSERR: Error deleting house file #%d. (1): %s", vnum, CFile.strerrorLast);
      }
      return;
    }
    fl.fclose();
    if (CFile.remove(filename.toString()) < 0) {
      log("SYSERR: Error deleting house file #%d. (2): %s", vnum, CFile.strerrorLast);
    }
  }

  /* List all objects in a house file */
  public static void houseListrent(CharData ch, int vnum) {
    CFile fl;
    StringBuilder filename = new StringBuilder();
    ObjFileElem object;
    ObjData obj;
    IntRef i = new IntRef();

    if (!houseGetFilename(vnum, filename, MAX_STRING_LENGTH)) {
      return;
    }
    if ((fl = CFile.fopen(filename.toString(), "rb")) == null) {
      sendToChar(ch, "No objects on file for house #%d.\r\n", vnum);
      return;
    }
    while (!fl.feof()) {
      object = ObjSave.freadObject(fl);
      if (!fl.feof() && object != null && (obj = ObjSave.objFromStore(object, i)) != null) {
        sendToChar(
            ch, " [%5d] (%5dau) %s\r\n", obj.getVnum(), obj.getRent(), obj.getShortDescription());
        freeObj(obj);
      }
    }
    fl.fclose();
  }

  /******************************************************************
   *  Functions for house administration (creation, deletion, etc.  *
   *****************************************************************/

  public static int findHouse(int vnum) {
    int i;

    for (i = 0; i < game.numOfHouses; i++) {
      if (game.houseControl[i].vnum == vnum) {
        return (i);
      }
    }

    return (NOWHERE);
  }

  /* Save the house control information */
  public static void houseSaveControl() {
    CFile fl;

    if ((fl = CFile.fopen(HCONTROL_FILE, "wb")) == null) {
      log("SYSERR: Unable to open house control file.: %s", CFile.strerrorLast); /* perror */
      return;
    }
    /* write all the house control recs in one fell swoop.  Pretty nifty, eh? */
    for (int i = 0; i < game.numOfHouses; i++) {
      byte[] b = game.houseControl[i].write();
      fl.fwrite(b, 0, b.length);
    }

    fl.fclose();
  }

  /* call from boot_db - will load control recs, load objs, set atrium bits */
  /* should do sanity checks on vnums & remove invalid records */
  public static void houseBoot() {
    HouseControlRec tempHouse;
    int realHouse;
    int realAtrium;
    CFile fl;

    for (int i = 0; i < MAX_HOUSES; i++) {
      game.houseControl[i] = new HouseControlRec();
    }

    if ((fl = CFile.fopen(HCONTROL_FILE, "rb")) == null) {
      if (CFile.strerrorLast.equals("No such file or directory")) {
        log("   House control file '%s' does not exist.", HCONTROL_FILE);
      } else {
        log("SYSERR: %s: %s", HCONTROL_FILE, CFile.strerrorLast);
      } /* perror */
      return;
    }
    byte[] rec = new byte[HouseControlRec.SIZE];
    while (!fl.feof() && game.numOfHouses < MAX_HOUSES) {
      int n = fl.fread(rec, 0, rec.length);

      if (fl.feof() || n < rec.length) {
        break;
      }
      tempHouse = HouseControlRec.read(rec);

      if (getNameById(tempHouse.owner) == null) {
        continue;
      } /* owner no longer exists -- skip */

      if ((realHouse = realRoom(tempHouse.vnum)) == NOWHERE) {
        continue;
      } /* this vnum doesn't exist -- skip */

      if (findHouse(tempHouse.vnum) != NOWHERE) {
        continue;
      } /* this vnum is already a house -- skip */

      if ((realAtrium = realRoom(tempHouse.atrium)) == NOWHERE) {
        continue;
      } /* house doesn't have an atrium -- skip */

      if (tempHouse.exitNum < 0 || tempHouse.exitNum >= NUM_OF_DIRS) {
        continue;
      } /* invalid exit num -- skip */

      if (TOROOM(realHouse, Direction.fromValue(tempHouse.exitNum)) != realAtrium) {
        continue;
      } /* exit num mismatch -- skip */

      game.houseControl[game.numOfHouses++].copyFrom(tempHouse);

      game.world[realHouse].setFlag(RoomFlag.HOUSE, RoomFlag.PRIVATE);
      game.world[realAtrium].setFlag(RoomFlag.ATRIUM);
      houseLoad(tempHouse.vnum);
    }

    fl.fclose();
    houseSaveControl();
  }

  /* "House Control" functions */

  public static final String HCONTROL_FORMAT =
      "Usage: hcontrol build <house vnum> <exit direction> <player name>\r\n"
          + "       hcontrol destroy <house vnum>\r\n"
          + "       hcontrol pay <house vnum>\r\n"
          + "       hcontrol show\r\n";

  public static void hcontrolListHouses(CharData ch) {
    int i;
    String timestr;
    String temp;
    String builtOn;
    String lastPay;
    String ownName;

    if (game.numOfHouses == 0) {
      sendToChar(ch, "No houses have been defined.\r\n");
      return;
    }
    sendToChar(
        ch,
        "Address  Atrium  Build Date  Guests  Owner        Last Paymt\r\n"
            + "-------  ------  ----------  ------  ------------ ----------\r\n");

    for (i = 0; i < game.numOfHouses; i++) {
      /* Avoid seeing <UNDEF> entries from self-deleted people. -gg 6/21/98 */
      if ((temp = getNameById(game.houseControl[i].owner)) == null) {
        continue;
      }

      if (game.houseControl[i].builtOn != 0) {
        timestr = asctime(game.houseControl[i].builtOn);
        builtOn = strlcpyCopy(timestr.substring(0, 10), 128);
      } else {
        builtOn = "Unknown";
      }

      if (game.houseControl[i].lastPayment != 0) {
        timestr = asctime(game.houseControl[i].lastPayment);
        lastPay = strlcpyCopy(timestr.substring(0, 10), 128);
      } else {
        lastPay = "None";
      }

      /* Now we need a copy of the owner's name to capitalize. -gg 6/21/98 */
      ownName = temp;
      sendToChar(
          ch,
          "%7d %7d  %-10s    %2d    %-12s %s\r\n",
          game.houseControl[i].vnum,
          game.houseControl[i].atrium,
          builtOn,
          game.houseControl[i].numOfGuests,
          CAP(ownName),
          lastPay);

      houseListGuests(ch, i, true);
    }
  }

  public static void hcontrolBuildHouse(CharData ch, String arg) {
    StringBuilder arg1 = new StringBuilder();
    HouseControlRec tempHouse = new HouseControlRec();
    int virtHouse;
    int virtAtrium;
    int realHouse;
    int realAtrium;
    int exitNum;
    long owner;

    if (game.numOfHouses >= MAX_HOUSES) {
      sendToChar(ch, "Max houses already defined.\r\n");
      return;
    }

    /* first arg: house's vnum */
    arg = oneArgument(arg, arg1);
    if (arg1.length() == 0) {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
      return;
    }
    virtHouse = atoi(arg1.toString());
    if ((realHouse = realRoom(virtHouse)) == NOWHERE) {
      sendToChar(ch, "No such room exists.\r\n");
      return;
    }
    if ((findHouse(virtHouse)) != NOWHERE) {
      sendToChar(ch, "House already exists.\r\n");
      return;
    }

    /* second arg: direction of house's exit */
    arg = oneArgument(arg, arg1);
    if (arg1.length() == 0) {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
      return;
    }
    if ((exitNum = searchBlock(arg1.toString(), Direction.NAMES, false)) < 0) {
      sendToChar(ch, "'%s' is not a valid direction.\r\n", arg1);
      return;
    }
    if (TOROOM(realHouse, Direction.fromValue(exitNum)) == NOWHERE) {
      sendToChar(ch, "There is no exit %s from room %d.\r\n", Direction.NAMES[exitNum], virtHouse);
      return;
    }

    realAtrium = TOROOM(realHouse, Direction.fromValue(exitNum));
    virtAtrium = GET_ROOM_VNUM(realAtrium);

    if (TOROOM(realAtrium, Direction.fromValue(exitNum).opposite()) != realHouse) {
      sendToChar(ch, "A house's exit must be a two-way door.\r\n");
      return;
    }

    /* third arg: player's name */
    oneArgument(arg, arg1);
    if (arg1.length() == 0) {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
      return;
    }
    if ((owner = getIdByName(arg1.toString())) < 0) {
      sendToChar(ch, "Unknown player '%s'.\r\n", arg1);
      return;
    }

    tempHouse.mode = HOUSE_PRIVATE;
    tempHouse.vnum = virtHouse;
    tempHouse.atrium = virtAtrium;
    tempHouse.exitNum = exitNum;
    tempHouse.builtOn = System.currentTimeMillis() / 1000L;
    tempHouse.lastPayment = 0;
    tempHouse.owner = owner;
    tempHouse.numOfGuests = 0;

    game.houseControl[game.numOfHouses++].copyFrom(tempHouse);

    game.world[realHouse].setFlag(RoomFlag.HOUSE, RoomFlag.PRIVATE);
    game.world[realAtrium].setFlag(RoomFlag.ATRIUM);
    houseCrashsave(virtHouse);

    sendToChar(ch, "House built.  Mazel tov!\r\n");
    houseSaveControl();
  }

  public static void hcontrolDestroyHouse(CharData ch, String arg) {
    int i;
    int j;
    int realAtrium;
    int realHouse;

    if (arg.isEmpty()) {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
      return;
    }
    if ((i = findHouse(atoi(arg))) == NOWHERE) {
      sendToChar(ch, "Unknown house.\r\n");
      return;
    }
    if ((realAtrium = realRoom(game.houseControl[i].atrium)) == NOWHERE) {
      log("SYSERR: House %d had invalid atrium %d!", atoi(arg), game.houseControl[i].atrium);
    } else {
      game.world[realAtrium].removeFlag(RoomFlag.ATRIUM);
    }

    if ((realHouse = realRoom(game.houseControl[i].vnum)) == NOWHERE) {
      log("SYSERR: House %d had invalid vnum %d!", atoi(arg), game.houseControl[i].vnum);
    } else {
      game.world[realHouse].removeFlag(RoomFlag.HOUSE, RoomFlag.PRIVATE, RoomFlag.HOUSE_CRASH);
    }

    houseDeleteFile(game.houseControl[i].vnum);

    for (j = i; j < game.numOfHouses - 1; j++) {
      game.houseControl[j].copyFrom(game.houseControl[j + 1]);
    }

    game.numOfHouses--;

    sendToChar(ch, "House deleted.\r\n");
    houseSaveControl();

    /*
     * Now, reset the ROOM_ATRIUM flag on all existing houses' atriums,
     * just in case the house we just deleted shared an atrium with another
     * house.  --JE 9/19/94
     */
    for (i = 0; i < game.numOfHouses; i++) {
      if ((realAtrium = realRoom(game.houseControl[i].atrium)) != NOWHERE) {
        game.world[realAtrium].setFlag(RoomFlag.ATRIUM);
      }
    }
  }

  public static void hcontrolPayHouse(CharData ch, String arg) {
    int i;

    if (arg.isEmpty()) {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
    } else if ((i = findHouse(atoi(arg))) == NOWHERE) {
      sendToChar(ch, "Unknown house.\r\n");
    } else {
      mudlog(
          NRM,
          MAX(LVL_IMMORT, ch.getInvisLevel()),
          true,
          "Payment for house %s collected by %s.",
          arg,
          ch.getName());

      game.houseControl[i].lastPayment = System.currentTimeMillis() / 1000L;
      houseSaveControl();
      sendToChar(ch, "Payment recorded.\r\n");
    }
  }

  /* The hcontrol command itself, used by imms to create/destroy houses */
  public static void doHcontrol(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg1 = new StringBuilder();
    StringBuilder arg2 = new StringBuilder();

    halfChop(argument, arg1, arg2);

    if (isAbbrev(arg1.toString(), "build")) {
      hcontrolBuildHouse(ch, arg2.toString());
    } else if (isAbbrev(arg1.toString(), "destroy")) {
      hcontrolDestroyHouse(ch, arg2.toString());
    } else if (isAbbrev(arg1.toString(), "pay")) {
      hcontrolPayHouse(ch, arg2.toString());
    } else if (isAbbrev(arg1.toString(), "show")) {
      hcontrolListHouses(ch);
    } else {
      sendToChar(ch, "%s", HCONTROL_FORMAT);
    }
  }

  /* The house command, used by mortal house owners to assign guests */
  public static void doHouse(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int i;
    int j;
    long id;

    oneArgument(argument, arg);

    if (!game.world[ch.getInRoom()].isFlagged(RoomFlag.HOUSE)) {
      sendToChar(ch, "You must be in your house to set guests.\r\n");
    } else if ((i = findHouse(GET_ROOM_VNUM(ch.getInRoom()))) == NOWHERE) {
      sendToChar(ch, "Um.. this house seems to be screwed up.\r\n");
    } else if (ch.getIdnum() != game.houseControl[i].owner) {
      sendToChar(ch, "Only the primary owner can set guests.\r\n");
    } else if (arg.length() == 0) {
      houseListGuests(ch, i, false);
    } else if ((id = getIdByName(arg.toString())) < 0) {
      sendToChar(ch, "No such player.\r\n");
    } else if (id == ch.getIdnum()) {
      sendToChar(ch, "It's your house!\r\n");
    } else {
      for (j = 0; j < game.houseControl[i].numOfGuests; j++) {
        if (game.houseControl[i].guests[j] == id) {
          for (; j < game.houseControl[i].numOfGuests; j++)
          /* C reads guests[j + 1], one past the last guest (and past the array for j == 9) */
          {
            game.houseControl[i].guests[j] =
                (j + 1 < MAX_GUESTS)
                    ? game.houseControl[i].guests[j + 1]
                    : game.houseControl[i].lastPayment;
          }
          game.houseControl[i].numOfGuests--;
          houseSaveControl();
          sendToChar(ch, "Guest deleted.\r\n");
          return;
        }
      }
      if (game.houseControl[i].numOfGuests == MAX_GUESTS) {
        sendToChar(ch, "You have too many guests.\r\n");
        return;
      }
      j = game.houseControl[i].numOfGuests++;
      game.houseControl[i].guests[j] = id;
      houseSaveControl();
      sendToChar(ch, "Guest added.\r\n");
    }
  }

  /* Misc. administrative functions */

  /* crash-save all the houses */
  public static void houseSaveAll() {
    int i;
    int realHouse;

    for (i = 0; i < game.numOfHouses; i++) {
      if ((realHouse = realRoom(game.houseControl[i].vnum)) != NOWHERE) {
        if (game.world[realHouse].isFlagged(RoomFlag.HOUSE_CRASH)) {
          houseCrashsave(game.houseControl[i].vnum);
        }
      }
    }
  }

  /* note: arg passed must be house vnum, so there. */
  public static boolean houseCanEnter(CharData ch, int house) {
    int i;
    int j;

    if (ch.getLevel() >= LVL_GRGOD || (i = findHouse(house)) == NOWHERE) {
      return true;
    }

    switch (game.houseControl[i].mode) {
      case HOUSE_PRIVATE:
        if (ch.getIdnum() == game.houseControl[i].owner) {
          return true;
        }
        for (j = 0; j < game.houseControl[i].numOfGuests; j++) {
          if (ch.getIdnum() == game.houseControl[i].guests[j]) {
            return true;
          }
        }
      default:
        break;
    }

    return false;
  }

  public static void houseListGuests(CharData ch, int i, boolean quiet) {
    int j;
    int numPrinted;
    String temp;

    if (game.houseControl[i].numOfGuests == 0) {
      if (!quiet) {
        sendToChar(ch, "  Guests: None\r\n");
      }
      return;
    }

    sendToChar(ch, "  Guests: ");

    for (numPrinted = j = 0; j < game.houseControl[i].numOfGuests; j++) {
      /* Avoid <UNDEF>. -gg 6/21/98 */
      if ((temp = getNameById(game.houseControl[i].guests[j])) == null) {
        continue;
      }

      numPrinted++;
      sendToChar(ch, "%c%s ", UPPER(temp.charAt(0)), temp.substring(1));
    }

    if (numPrinted == 0) {
      sendToChar(ch, "all dead");
    }

    sendToChar(ch, "\r\n");
  }
}
