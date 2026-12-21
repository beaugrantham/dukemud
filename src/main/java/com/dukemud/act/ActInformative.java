// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.informative.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.informative.c                             Part of CircleMUD *
// *  Usage: Player-level commands of an informative nature                  *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Constants.circlemudVersion;
import static com.dukemud.Constants.fullness;
import static com.dukemud.Constants.monthName;
import static com.dukemud.Constants.weekdays;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.FIND_CHAR_WORLD;
import static com.dukemud.Handler.FIND_OBJ_EQUIP;
import static com.dukemud.Handler.FIND_OBJ_INV;
import static com.dukemud.Handler.FIND_OBJ_ROOM;
import static com.dukemud.Handler.affectedBySpell;
import static com.dukemud.Handler.fname;
import static com.dukemud.Handler.genericFind;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.getNumber;
import static com.dukemud.Handler.isname;
import static com.dukemud.Screen.CCCYN;
import static com.dukemud.Screen.CCGRN;
import static com.dukemud.Screen.CCNRM;
import static com.dukemud.Screen.CCRED;
import static com.dukemud.Screen.CCYEL;
import static com.dukemud.Screen.COLOR_LEV;
import static com.dukemud.Screen.cNRM;
import static com.dukemud.Screen.cOFF;
import static com.dukemud.Screen.cSPR;
import static com.dukemud.Structs.DRUNK;
import static com.dukemud.Structs.FULL;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.MAX_NOTE_LENGTH;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.THIRST;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.IS_DARK;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.ONOFF;
import static com.dukemud.Utils.SECS_PER_MUD_HOUR;
import static com.dukemud.Utils.SECS_PER_REAL_MIN;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.YESNO;
import static com.dukemud.Utils.age;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.realTimePassed;
import static com.dukemud.Utils.sprintbit;
import static com.dukemud.Utils.sprinttype;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strnCmp;
import static com.dukemud.Utils.time;

import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.CommandRegistry;
import com.dukemud.Config;
import com.dukemud.Fight;
import com.dukemud.Interpreter;
import com.dukemud.Modify;
import com.dukemud.PlayerClass;
import com.dukemud.Printf;
import com.dukemud.Scanf;
import com.dukemud.Spells;
import com.dukemud.Structs.StrRef;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ExtraDescrData;
import com.dukemud.model.ObjData;
import com.dukemud.model.TimeInfoData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/** Port of act.informative.c. */
public final class ActInformative {
  private ActInformative() {}

  /* local globals */

  /* For show_obj_to_char 'mode'. /-- arbitrary */
  public static final int SHOW_OBJ_LONG = 0;
  public static final int SHOW_OBJ_SHORT = 1;
  public static final int SHOW_OBJ_ACTION = 2;

  public static void showObjToChar(ObjData obj, CharData ch, int mode) {
    if (obj == null || ch == null) {
      log("SYSERR: NULL pointer in show_obj_to_char(): obj=%s ch=%s", obj, ch);
      return;
    }

    switch (mode) {
      case SHOW_OBJ_LONG:
        Comm.sendToChar(ch, "%s", obj.getDescription());
        break;

      case SHOW_OBJ_SHORT:
        Comm.sendToChar(ch, "%s", obj.getShortDescription());
        break;

      case SHOW_OBJ_ACTION:
        switch (obj.getType()) {
          case NOTE:
            if (obj.getActionDescription() != null) {
              String notebuf =
                  Printf.format(
                      "There is something written on it:\r\n\r\n%s", obj.getActionDescription());
              if (notebuf.length()
                  > MAX_NOTE_LENGTH + 63) /* snprintf(notebuf, sizeof(notebuf)) */ {
                notebuf = notebuf.substring(0, MAX_NOTE_LENGTH + 63);
              }
              Modify.pageString(ch.getDesc(), notebuf, true);
            } else {
              Comm.sendToChar(ch, "It's blank.\r\n");
            }
            return;

          case DRINKCON:
            Comm.sendToChar(ch, "It looks like a drink container.");
            break;

          default:
            Comm.sendToChar(ch, "You see nothing special..");
            break;
        }
        break;

      default:
        log("SYSERR: Bad display mode (%d) in show_obj_to_char().", mode);
        return;
    }

    showObjModifiers(obj, ch);
    Comm.sendToChar(ch, "\r\n");
  }

  public static void showObjModifiers(ObjData obj, CharData ch) {
    if (obj.isExtraFlagged(ObjExtraFlag.INVISIBLE)) {
      Comm.sendToChar(ch, " (invisible)");
    }

    if (obj.isExtraFlagged(ObjExtraFlag.BLESS) && ch.isAffectFlagged(AffectFlag.DETECT_ALIGN)) {
      Comm.sendToChar(ch, " ..It glows blue!");
    }

    if (obj.isExtraFlagged(ObjExtraFlag.MAGIC) && ch.isAffectFlagged(AffectFlag.DETECT_MAGIC)) {
      Comm.sendToChar(ch, " ..It glows yellow!");
    }

    if (obj.isExtraFlagged(ObjExtraFlag.GLOW)) {
      Comm.sendToChar(ch, " ..It has a soft glowing aura!");
    }

    if (obj.isExtraFlagged(ObjExtraFlag.HUM)) {
      Comm.sendToChar(ch, " ..It emits a faint humming sound!");
    }
  }

  public static void listObjToChar(ObjData list, CharData ch, int mode, boolean show) {
    ObjData i;
    boolean found = false;

    for (i = list; i != null; i = i.getNextContent()) {
      if (ch.canSeeObj(i)) {
        showObjToChar(i, ch, mode);
        found = true;
      }
    }
    if (!found && show) {
      Comm.sendToChar(ch, " Nothing.\r\n");
    }
  }

  private static final int[] diagnosisPercent = {100, 90, 75, 50, 30, 15, 0, -1};
  private static final String[] diagnosisText = {
    "is in excellent condition.",
    "has a few scratches.",
    "has some small wounds and bruises.",
    "has quite a few wounds.",
    "has some big nasty wounds and scratches.",
    "looks pretty hurt.",
    "is in awful condition.",
    "is bleeding awfully from big wounds."
  };

  public static void diagCharToChar(CharData i, CharData ch) {
    int percent;
    int arIndex;
    String pers = i.pers(ch);

    if (i.getMaxHit() > 0) {
      percent = (100 * i.getHit()) / i.getMaxHit();
    } else {
      percent = -1;
    } /* How could MAX_HIT be < 1?? */

    for (arIndex = 0; diagnosisPercent[arIndex] >= 0; arIndex++) {
      if (percent >= diagnosisPercent[arIndex]) {
        break;
      }
    }

    Comm.sendToChar(
        ch, "%c%s %s\r\n", UPPER(pers.charAt(0)), pers.substring(1), diagnosisText[arIndex]);
  }

  public static void lookAtChar(CharData i, CharData ch) {
    int j;
    boolean found;
    ObjData tmpObj;

    if (ch.getDesc() == null) {
      return;
    }

    if (i.getPlayer().getDescription() != null) {
      Comm.sendToChar(ch, "%s", i.getPlayer().getDescription());
    } else {
      Comm.act("You see nothing special about $m.", false, i, null, ch, Comm.TO_VICT);
    }

    diagCharToChar(i, ch);

    found = false;
    for (j = 0; !found && j < NUM_WEARS; j++) {
      if (i.getEq(j) != null && ch.canSeeObj(i.getEq(j))) {
        found = true;
      }
    }

    if (found) {
      Comm.sendToChar(ch, "\r\n"); /* act() does capitalization. */
      Comm.act("$n is using:", false, i, null, ch, Comm.TO_VICT);
      for (j = 0; j < NUM_WEARS; j++) {
        if (i.getEq(j) != null && ch.canSeeObj(i.getEq(j))) {
          Comm.sendToChar(ch, "%s", WearPosition.fromValue(j).wornLabel());
          showObjToChar(i.getEq(j), ch, SHOW_OBJ_SHORT);
        }
      }
    }
    if (ch != i && (ch.isThief() || ch.getLevel() >= LVL_IMMORT)) {
      found = false;
      Comm.act("\r\nYou attempt to peek at $s inventory:", false, i, null, ch, Comm.TO_VICT);
      for (tmpObj = i.getCarrying(); tmpObj != null; tmpObj = tmpObj.getNextContent()) {
        if (ch.canSeeObj(tmpObj) && (randNumber(0, 20) < ch.getLevel())) {
          showObjToChar(tmpObj, ch, SHOW_OBJ_SHORT);
          found = true;
        }
      }

      if (!found) {
        Comm.sendToChar(ch, "You can't see anything.\r\n");
      }
    }
  }

  private static final String[] positions = {
    " is lying here, dead.",
    " is lying here, mortally wounded.",
    " is lying here, incapacitated.",
    " is lying here, stunned.",
    " is sleeping here.",
    " is resting here.",
    " is sitting here.",
    "!FIGHTING!",
    " is standing here."
  };

  public static void listOneChar(CharData i, CharData ch) {
    if (i.isNpc() && i.getPlayer().getLongDescr() != null && i.getPos() == i.getDefaultPos()) {
      if (i.isAffectFlagged(AffectFlag.INVISIBLE)) {
        Comm.sendToChar(ch, "*");
      }

      if (ch.isAffectFlagged(AffectFlag.DETECT_ALIGN)) {
        if (i.isEvil()) {
          Comm.sendToChar(ch, "(Red Aura) ");
        } else if (i.isGood()) {
          Comm.sendToChar(ch, "(Blue Aura) ");
        }
      }
      Comm.sendToChar(ch, "%s", i.getPlayer().getLongDescr());

      if (i.isAffectFlagged(AffectFlag.SANCTUARY)) {
        Comm.act("...$e glows with a bright light!", false, i, null, ch, Comm.TO_VICT);
      }
      if (i.isAffectFlagged(AffectFlag.BLIND)) {
        Comm.act("...$e is groping around blindly!", false, i, null, ch, Comm.TO_VICT);
      }

      return;
    }

    if (i.isNpc()) {
      Comm.sendToChar(
          ch,
          "%c%s",
          UPPER(i.getPlayer().getShortDescr().charAt(0)),
          i.getPlayer().getShortDescr().substring(1));
    } else {
      Comm.sendToChar(ch, "%s %s", i.getPcName(), i.getTitle());
    }

    if (i.isAffectFlagged(AffectFlag.INVISIBLE)) {
      Comm.sendToChar(ch, " (invisible)");
    }
    if (i.isAffectFlagged(AffectFlag.HIDE)) {
      Comm.sendToChar(ch, " (hidden)");
    }
    if (!i.isNpc() && i.getDesc() == null) {
      Comm.sendToChar(ch, " (linkless)");
    }
    if (!i.isNpc() && i.isPlayerFlagged(PlayerFlag.WRITING)) {
      Comm.sendToChar(ch, " (writing)");
    }

    if (i.getPos() != Position.FIGHTING) {
      Comm.sendToChar(ch, "%s", positions[i.getPos().value()]);
    } else {
      if (i.getFighting() != null) {
        Comm.sendToChar(ch, " is here, fighting ");
        if (i.getFighting() == ch) {
          Comm.sendToChar(ch, "YOU!");
        } else {
          if (i.getInRoom() == (i.getFighting()).getInRoom()) {
            Comm.sendToChar(ch, "%s!", (i.getFighting()).pers(ch));
          } else {
            Comm.sendToChar(ch, "someone who has already left!");
          }
        }
      } else /* NIL fighting pointer */ {
        Comm.sendToChar(ch, " is here struggling with thin air.");
      }
    }

    if (ch.isAffectFlagged(AffectFlag.DETECT_ALIGN)) {
      if (i.isEvil()) {
        Comm.sendToChar(ch, " (Red Aura)");
      } else if (i.isGood()) {
        Comm.sendToChar(ch, " (Blue Aura)");
      }
    }
    Comm.sendToChar(ch, "\r\n");

    if (i.isAffectFlagged(AffectFlag.SANCTUARY)) {
      Comm.act("...$e glows with a bright light!", false, i, null, ch, Comm.TO_VICT);
    }
  }

  public static void listCharToChar(CharData list, CharData ch) {
    CharData i;

    for (i = list; i != null; i = i.getNextInRoom()) {
      if (ch != i) {
        if (ch.canSee(i)) {
          listOneChar(i, ch);
        } else if (IS_DARK(ch.getInRoom())
            && !ch.canSeeInDark()
            && i.isAffectFlagged(AffectFlag.INFRAVISION)) {
          Comm.sendToChar(ch, "You see a pair of glowing red eyes looking your way.\r\n");
        }
      }
    }
  }

  public static void doAutoExits(CharData ch) {
    int slen = 0;

    Comm.sendToChar(ch, "%s[ Exits: ", CCCYN(ch, cNRM));

    for (Direction door : Direction.values()) {
      if (ch.exit(door) == null || ch.exit(door).getToRoom() == NOWHERE) {
        continue;
      }
      if (ch.exit(door).isFlagged(ExitFlag.CLOSED)) {
        continue;
      }

      Comm.sendToChar(ch, "%c ", LOWER(door.displayName().charAt(0)));
      slen++;
    }

    Comm.sendToChar(ch, "%s]%s\r\n", slen != 0 ? "" : "None!", CCNRM(ch, cNRM));
  }

  public static void doExits(CharData ch, String argument, Command cmd, int subcmd) {
    int len = 0;

    if (ch.isAffectFlagged(AffectFlag.BLIND)) {
      Comm.sendToChar(ch, "You can't see a damned thing, you're blind!\r\n");
      return;
    }

    Comm.sendToChar(ch, "Obvious exits:\r\n");

    for (Direction door : Direction.values()) {
      if (ch.exit(door) == null || ch.exit(door).getToRoom() == NOWHERE) {
        continue;
      }
      if (ch.exit(door).isFlagged(ExitFlag.CLOSED)) {
        continue;
      }

      len++;

      if (ch.getLevel() >= LVL_IMMORT) {
        Comm.sendToChar(
            ch,
            "%-5s - [%5d] %s\r\n",
            door.displayName(),
            GET_ROOM_VNUM(ch.exit(door).getToRoom()),
            game.world[ch.exit(door).getToRoom()].getName());
      } else {
        Comm.sendToChar(
            ch,
            "%-5s - %s\r\n",
            door.displayName(),
            IS_DARK(ch.exit(door).getToRoom()) && !ch.canSeeInDark()
                ? "Too dark to tell."
                : game.world[ch.exit(door).getToRoom()].getName());
      }
    }

    if (len == 0) {
      Comm.sendToChar(ch, " None.\r\n");
    }
  }

  public static void lookAtRoom(CharData ch, boolean ignoreBrief) {
    if (ch.getDesc() == null) {
      return;
    }

    if (IS_DARK(ch.getInRoom()) && !ch.canSeeInDark()) {
      Comm.sendToChar(ch, "It is pitch black...\r\n");
      return;
    } else if (ch.isAffectFlagged(AffectFlag.BLIND)) {
      Comm.sendToChar(ch, "You see nothing but infinite darkness...\r\n");
      return;
    }
    Comm.sendToChar(ch, "%s", CCCYN(ch, cNRM));
    if (!ch.isNpc() && ch.isPrefFlagged(PrefFlag.ROOMFLAGS)) {
      StringBuilder buf = new StringBuilder();
      sprintbit(game.world[ch.getInRoom()].flags().bits(), RoomFlag.NAMES, buf, MAX_STRING_LENGTH);
      Comm.sendToChar(
          ch,
          "[%5d] %s [ %s]",
          GET_ROOM_VNUM(ch.getInRoom()),
          game.world[ch.getInRoom()].getName(),
          buf);
    } else {
      Comm.sendToChar(ch, "%s", game.world[ch.getInRoom()].getName());
    }

    Comm.sendToChar(ch, "%s\r\n", CCNRM(ch, cNRM));

    if ((!ch.isNpc() && !ch.isPrefFlagged(PrefFlag.BRIEF))
        || ignoreBrief
        || game.world[ch.getInRoom()].isFlagged(RoomFlag.DEATH)) {
      Comm.sendToChar(ch, "%s", game.world[ch.getInRoom()].getDescription());
    }

    /* autoexits */
    if (!ch.isNpc() && ch.isPrefFlagged(PrefFlag.AUTOEXIT)) {
      doAutoExits(ch);
    }

    /* now list characters & objects */
    Comm.sendToChar(ch, "%s", CCGRN(ch, cNRM));
    listObjToChar(game.world[ch.getInRoom()].getContents(), ch, SHOW_OBJ_LONG, false);
    Comm.sendToChar(ch, "%s", CCYEL(ch, cNRM));
    listCharToChar(game.world[ch.getInRoom()].getPeople(), ch);
    Comm.sendToChar(ch, "%s", CCNRM(ch, cNRM));
  }

  public static void lookInDirection(CharData ch, Direction dir) {
    if (ch.exit(dir) != null) {
      if (ch.exit(dir).getGeneralDescription() != null) {
        Comm.sendToChar(ch, "%s", ch.exit(dir).getGeneralDescription());
      } else {
        Comm.sendToChar(ch, "You see nothing special.\r\n");
      }

      if (ch.exit(dir).isFlagged(ExitFlag.CLOSED) && ch.exit(dir).getKeyword() != null) {
        Comm.sendToChar(ch, "The %s is closed.\r\n", fname(ch.exit(dir).getKeyword()));
      } else if (ch.exit(dir).isFlagged(ExitFlag.ISDOOR) && ch.exit(dir).getKeyword() != null) {
        Comm.sendToChar(ch, "The %s is open.\r\n", fname(ch.exit(dir).getKeyword()));
      }
    } else {
      Comm.sendToChar(ch, "Nothing special there...\r\n");
    }
  }

  public static void lookInObj(CharData ch, String arg) {
    ObjData[] obj = {null};
    CharData[] dummy = {null};
    int amt;
    int bits;

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Look in what?\r\n");
    } else if ((bits =
            genericFind(arg, FIND_OBJ_INV | FIND_OBJ_ROOM | FIND_OBJ_EQUIP, ch, dummy, obj))
        == 0) {
      Comm.sendToChar(ch, "There doesn't seem to be %s %s here.\r\n", AN(arg), arg);
    } else if ((obj[0].getType() != ItemType.DRINKCON)
        && (obj[0].getType() != ItemType.FOUNTAIN)
        && (obj[0].getType() != ItemType.CONTAINER)) {
      Comm.sendToChar(ch, "There's nothing inside that!\r\n");
    } else {
      if (obj[0].getType() == ItemType.CONTAINER) {
        if (obj[0].isContainerFlagged(ContainerFlag.CLOSED)) {
          Comm.sendToChar(ch, "It is closed.\r\n");
        } else {
          Comm.sendToChar(ch, "%s", fname(obj[0].getName()));
          switch (bits) {
            case FIND_OBJ_INV:
              Comm.sendToChar(ch, " (carried): \r\n");
              break;
            case FIND_OBJ_ROOM:
              Comm.sendToChar(ch, " (here): \r\n");
              break;
            case FIND_OBJ_EQUIP:
              Comm.sendToChar(ch, " (used): \r\n");
              break;
            default:
              break;
          }

          listObjToChar(obj[0].getContains(), ch, SHOW_OBJ_SHORT, true);
        }
      } else {
        /* item must be a fountain or drink container */
        if (obj[0].getVal(1) <= 0) {
          Comm.sendToChar(ch, "It is empty.\r\n");
        } else {
          if (obj[0].getVal(0) <= 0 || obj[0].getVal(1) > obj[0].getVal(0)) {
            Comm.sendToChar(ch, "Its contents seem somewhat murky.\r\n"); /* BUG */
          } else {
            StringBuilder buf2 = new StringBuilder();
            amt = (obj[0].getVal(1) * 3) / obj[0].getVal(0);
            sprinttype(obj[0].getVal(2), Liquid.COLORS, buf2, MAX_STRING_LENGTH);
            Comm.sendToChar(ch, "It's %sfull of a %s liquid.\r\n", fullness[amt], buf2);
          }
        }
      }
    }
  }

  public static String findExdesc(String word, ExtraDescrData list) {
    ExtraDescrData i;

    for (i = list; i != null; i = i.getNext()) {
      if (isname(word, i.getKeyword()) != 0) {
        return (i.getDescription());
      }
    }

    return (null);
  }

  /*
   * Given the argument "look at <target>", figure out what object or char
   * matches the target.  First, see if there is another char in the room
   * with the name.  Then check local objs for exdescs.
   *
   * Thanks to Angus Mezick <angus@EDGIL.CCMAIL.COMPUSERVE.COM> for the
   * suggested fix to this problem.
   */
  public static void lookAtTarget(CharData ch, String arg) {
    int bits;
    int j;
    int fnum;
    int i = 0;
    boolean found = false;
    CharData[] foundChar = {null};
    ObjData obj;
    ObjData[] foundObj = {null};
    String desc;

    if (ch.getDesc() == null) {
      return;
    }

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Look at what?\r\n");
      return;
    }

    bits =
        genericFind(
            arg,
            FIND_OBJ_INV | FIND_OBJ_ROOM | FIND_OBJ_EQUIP | FIND_CHAR_ROOM,
            ch,
            foundChar,
            foundObj);

    /* Is the target a character? */
    if (foundChar[0] != null) {
      lookAtChar(foundChar[0], ch);
      if (ch != foundChar[0]) {
        if (foundChar[0].canSee(ch)) {
          Comm.act("$n looks at you.", true, ch, null, foundChar[0], Comm.TO_VICT);
        }
        Comm.act("$n looks at $N.", true, ch, null, foundChar[0], Comm.TO_NOTVICT);
      }
      return;
    }

    /* Strip off "number." from 2.foo and friends. */
    final String[] argh = {arg};
    StrRef argref = StrRef.of(() -> argh[0], v -> argh[0] = v);
    if ((fnum = getNumber(argref)) == 0) {
      Comm.sendToChar(ch, "Look at what?\r\n");
      return;
    }
    arg = argh[0];

    /* Does the argument match an extra desc in the room? */
    if ((desc = findExdesc(arg, game.world[ch.getInRoom()].getExDescription())) != null
        && ++i == fnum) {
      Modify.pageString(ch.getDesc(), desc, false);
      return;
    }

    /* Does the argument match an extra desc in the char's equipment? */
    for (j = 0; j < NUM_WEARS && !found; j++) {
      if (ch.getEq(j) != null && ch.canSeeObj(ch.getEq(j))) {
        if ((desc = findExdesc(arg, ch.getEq(j).getExDescription())) != null && ++i == fnum) {
          Comm.sendToChar(ch, "%s", desc);
          found = true;
        }
      }
    }

    /* Does the argument match an extra desc in the char's inventory? */
    for (obj = ch.getCarrying(); obj != null && !found; obj = obj.getNextContent()) {
      if (ch.canSeeObj(obj)) {
        if ((desc = findExdesc(arg, obj.getExDescription())) != null && ++i == fnum) {
          Comm.sendToChar(ch, "%s", desc);
          found = true;
        }
      }
    }

    /* Does the argument match an extra desc of an object in the room? */
    for (obj = game.world[ch.getInRoom()].getContents();
        obj != null && !found;
        obj = obj.getNextContent()) {
      if (ch.canSeeObj(obj)) {
        if ((desc = findExdesc(arg, obj.getExDescription())) != null && ++i == fnum) {
          Comm.sendToChar(ch, "%s", desc);
          found = true;
        }
      }
    }

    /* If an object was found back in generic_find */
    if (bits != 0) {
      if (!found) {
        showObjToChar(foundObj[0], ch, SHOW_OBJ_ACTION);
      } else {
        showObjModifiers(foundObj[0], ch);
        Comm.sendToChar(ch, "\r\n");
      }
    } else if (!found) {
      Comm.sendToChar(ch, "You do not see that here.\r\n");
    }
  }

  public static void doLook(CharData ch, String argument, Command cmd, int subcmd) {
    Direction lookDir;

    if (ch.getDesc() == null) {
      return;
    }

    if (ch.getPos().isBelow(Position.SLEEPING)) {
      Comm.sendToChar(ch, "You can't see anything but stars!\r\n");
    } else if (ch.isAffectFlagged(AffectFlag.BLIND)) {
      Comm.sendToChar(ch, "You can't see a damned thing, you're blind!\r\n");
    } else if (IS_DARK(ch.getInRoom()) && !ch.canSeeInDark()) {
      Comm.sendToChar(ch, "It is pitch black...\r\n");
      listCharToChar(game.world[ch.getInRoom()].getPeople(), ch); /* glowing red eyes */
    } else {
      StringBuilder arg = new StringBuilder();
      StringBuilder arg2 = new StringBuilder();

      Interpreter.halfChop(argument, arg, arg2);

      if (subcmd == Interpreter.SCMD_READ) {
        if (arg.length() == 0) {
          Comm.sendToChar(ch, "Read what?\r\n");
        } else {
          lookAtTarget(ch, arg.toString());
        }
        return;
      }
      if (arg.length() == 0) /* "look" alone, without an argument at all */ {
        lookAtRoom(ch, true);
      } else if (Interpreter.isAbbrev(arg.toString(), "in")) {
        lookInObj(ch, arg2.toString());
      }
      /* did the char type 'look <direction>?' */
      else if ((lookDir = Direction.fromValue(Interpreter.searchBlock(arg, Direction.NAMES, false)))
          != null) {
        lookInDirection(ch, lookDir);
      } else if (Interpreter.isAbbrev(arg.toString(), "at")) {
        lookAtTarget(ch, arg2.toString());
      } else {
        lookAtTarget(ch, arg.toString());
      }
    }
  }

  public static void doExamine(CharData ch, String argument, Command cmd, int subcmd) {
    CharData[] tmpChar = {null};
    ObjData[] tmpObject = {null};
    StringBuilder arg = new StringBuilder();

    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Examine what?\r\n");
      return;
    }

    /* look_at_target() eats the number. */
    lookAtTarget(ch, arg.toString());

    genericFind(
        arg.toString(),
        FIND_OBJ_INV | FIND_OBJ_ROOM | FIND_CHAR_ROOM | FIND_OBJ_EQUIP,
        ch,
        tmpChar,
        tmpObject);

    if (tmpObject[0] != null) {
      if ((tmpObject[0].getType() == ItemType.DRINKCON)
          || (tmpObject[0].getType() == ItemType.FOUNTAIN)
          || (tmpObject[0].getType() == ItemType.CONTAINER)) {
        Comm.sendToChar(ch, "When you look inside, you see:\r\n");
        lookInObj(ch, arg.toString());
      }
    }
  }

  public static void doGold(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.getGold() == 0) {
      Comm.sendToChar(ch, "You're broke!\r\n");
    } else if (ch.getGold() == 1) {
      Comm.sendToChar(ch, "You have one miserable little gold coin.\r\n");
    } else {
      Comm.sendToChar(ch, "You have %d gold coins.\r\n", ch.getGold());
    }
  }

  public static void doInventory(CharData ch, String argument, Command cmd, int subcmd) {
    Comm.sendToChar(ch, "You are carrying:\r\n");
    listObjToChar(ch.getCarrying(), ch, SHOW_OBJ_SHORT, true);
  }

  public static void doEquipment(CharData ch, String argument, Command cmd, int subcmd) {
    int i;
    boolean found = false;

    Comm.sendToChar(ch, "You are using:\r\n");
    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        if (ch.canSeeObj(ch.getEq(i))) {
          Comm.sendToChar(ch, "%s", WearPosition.fromValue(i).wornLabel());
          showObjToChar(ch.getEq(i), ch, SHOW_OBJ_SHORT);
          found = true;
        } else {
          Comm.sendToChar(ch, "%s", WearPosition.fromValue(i).wornLabel());
          Comm.sendToChar(ch, "Something.\r\n");
          found = true;
        }
      }
    }
    if (!found) {
      Comm.sendToChar(ch, " Nothing.\r\n");
    }
  }

  public static void doScore(CharData ch, String argument, Command cmd, int subcmd) {
    TimeInfoData playingTime;

    if (ch.isNpc()) {
      return;
    }

    Comm.sendToChar(ch, "You are %d years old.\r\n", ch.getAge());

    if (age(ch).getMonth() == 0 && age(ch).getDay() == 0) {
      Comm.sendToChar(ch, "  It's your birthday today.\r\n");
    } else {
      Comm.sendToChar(ch, "\r\n");
    }

    Comm.sendToChar(
        ch,
        "You have %d(%d) hit, %d(%d) mana and %d(%d) movement points.\r\n",
        ch.getHit(),
        ch.getMaxHit(),
        ch.getMana(),
        ch.getMaxMana(),
        ch.getMove(),
        ch.getMaxMove());

    Comm.sendToChar(
        ch,
        "Your armor class is %d/10, and your alignment is %d.\r\n",
        Fight.computeArmorClass(ch),
        ch.getAlignment());

    Comm.sendToChar(
        ch, "You have scored %d exp, and have %d gold coins.\r\n", ch.getExp(), ch.getGold());

    if (ch.getLevel() < LVL_IMMORT) {
      Comm.sendToChar(
          ch,
          "You need %d exp to reach your next level.\r\n",
          PlayerClass.levelExp(ch.getCharClass(), ch.getLevel() + 1) - ch.getExp());
    }

    playingTime =
        realTimePassed(
            (time(0) - ch.getPlayer().getTime().getLogon()) + ch.getPlayer().getTime().getPlayed(),
            0);
    Comm.sendToChar(
        ch,
        "You have been playing for %d day%s and %d hour%s.\r\n",
        playingTime.getDay(),
        playingTime.getDay() == 1 ? "" : "s",
        playingTime.getHours(),
        playingTime.getHours() == 1 ? "" : "s");

    Comm.sendToChar(
        ch, "This ranks you as %s %s (level %d).\r\n", ch.getName(), ch.getTitle(), ch.getLevel());

    switch (ch.getPos()) {
      case DEAD:
        Comm.sendToChar(ch, "You are DEAD!\r\n");
        break;
      case MORTALLYW:
        Comm.sendToChar(ch, "You are mortally wounded!  You should seek help!\r\n");
        break;
      case INCAP:
        Comm.sendToChar(ch, "You are incapacitated, slowly fading away...\r\n");
        break;
      case STUNNED:
        Comm.sendToChar(ch, "You are stunned!  You can't move!\r\n");
        break;
      case SLEEPING:
        Comm.sendToChar(ch, "You are sleeping.\r\n");
        break;
      case RESTING:
        Comm.sendToChar(ch, "You are resting.\r\n");
        break;
      case SITTING:
        Comm.sendToChar(ch, "You are sitting.\r\n");
        break;
      case FIGHTING:
        Comm.sendToChar(
            ch,
            "You are fighting %s.\r\n",
            ch.getFighting() != null ? (ch.getFighting()).pers(ch) : "thin air");
        break;
      case STANDING:
        Comm.sendToChar(ch, "You are standing.\r\n");
        break;
      default:
        Comm.sendToChar(ch, "You are floating.\r\n");
        break;
    }

    if (ch.getCond(DRUNK) > 10) {
      Comm.sendToChar(ch, "You are intoxicated.\r\n");
    }

    if (ch.getCond(FULL) == 0) {
      Comm.sendToChar(ch, "You are hungry.\r\n");
    }

    if (ch.getCond(THIRST) == 0) {
      Comm.sendToChar(ch, "You are thirsty.\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.BLIND)) {
      Comm.sendToChar(ch, "You have been blinded!\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.INVISIBLE)) {
      Comm.sendToChar(ch, "You are invisible.\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.DETECT_INVIS)) {
      Comm.sendToChar(ch, "You are sensitive to the presence of invisible things.\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.SANCTUARY)) {
      Comm.sendToChar(ch, "You are protected by Sanctuary.\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.POISON)) {
      Comm.sendToChar(ch, "You are poisoned!\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.CHARM)) {
      Comm.sendToChar(ch, "You have been charmed!\r\n");
    }

    if (affectedBySpell(ch, Spells.SPELL_ARMOR)) {
      Comm.sendToChar(ch, "You feel protected.\r\n");
    }

    if (ch.isAffectFlagged(AffectFlag.INFRAVISION)) {
      Comm.sendToChar(ch, "Your eyes are glowing red.\r\n");
    }

    if (ch.isPrefFlagged(PrefFlag.SUMMONABLE)) {
      Comm.sendToChar(ch, "You are summonable by other players.\r\n");
    }
  }

  public static void doTime(CharData ch, String argument, Command cmd, int subcmd) {
    String suf;
    int weekday;
    int day;

    /* day in [1..35] */
    day = game.timeInfo.getDay() + 1;

    /* 35 days in a month, 7 days a week */
    weekday = ((35 * game.timeInfo.getMonth()) + day) % 7;

    Comm.sendToChar(
        ch,
        "It is %d o'clock %s, on %s.\r\n",
        (game.timeInfo.getHours() % 12 == 0) ? 12 : (game.timeInfo.getHours() % 12),
        game.timeInfo.getHours() >= 12 ? "pm" : "am",
        weekdays[weekday]);

    /*
     * Peter Ajamian <peter@PAJAMIAN.DHS.ORG> supplied the following as a fix
     * for a bug introduced in the ordinal display that caused 11, 12, and 13
     * to be incorrectly displayed as 11st, 12nd, and 13rd.  Nate Winters
     * <wintersn@HOTMAIL.COM> had already submitted a fix, but it hard-coded a
     * limit on ordinal display which I want to avoid. -dak
     */

    suf = "th";

    if (((day % 100) / 10) != 1) {
      switch (day % 10) {
        case 1:
          suf = "st";
          break;
        case 2:
          suf = "nd";
          break;
        case 3:
          suf = "rd";
          break;
        default:
          break;
      }
    }

    Comm.sendToChar(
        ch,
        "The %d%s Day of the %s, Year %d.\r\n",
        day,
        suf,
        monthName[game.timeInfo.getMonth()],
        game.timeInfo.getYear());
  }

  public static void doWeather(CharData ch, String argument, Command cmd, int subcmd) {
    String[] skyLook = {"cloudless", "cloudy", "rainy", "lit by flashes of lightning"};

    if (ch.outside()) {
      Comm.sendToChar(
          ch,
          "The sky is %s and %s.\r\n",
          skyLook[game.weatherInfo.getSky().value()],
          game.weatherInfo.getChange() >= 0
              ? "you feel a warm wind from south"
              : "your foot tells you bad weather is due");
      if (ch.getLevel() >= LVL_GOD) {
        Comm.sendToChar(
            ch,
            "Pressure: %d (change: %d), Sky: %d (%s)\r\n",
            game.weatherInfo.getPressure(),
            game.weatherInfo.getChange(),
            game.weatherInfo.getSky(),
            skyLook[game.weatherInfo.getSky().value()]);
      }
    } else {
      Comm.sendToChar(ch, "You have no feeling about the weather at all.\r\n");
    }
  }

  public static void doHelp(CharData ch, String argument, Command cmd, int subcmd) {
    int chk;
    int bot;
    int top;
    int mid;
    int minlen;

    if (ch.getDesc() == null) {
      return;
    }

    argument = Interpreter.skipSpaces(argument);

    if (argument.isEmpty()) {
      Modify.pageString(ch.getDesc(), game.help, false);
      return;
    }
    if (game.helpTable == null) {
      Comm.sendToChar(ch, "No help available.\r\n");
      return;
    }

    bot = 0;
    top = game.topOfHelpt;
    minlen = argument.length();

    for (; ; ) {
      mid = (bot + top) / 2;

      if (bot > top) {
        Comm.sendToChar(ch, "There is no help on that word.\r\n");
        return;
      } else if ((chk = strnCmp(argument, game.helpTable[mid].keyword, minlen)) == 0) {
        /* trace backwards to find first matching entry. Thanks Jeff Fink! */
        while ((mid > 0)
            && ((chk = strnCmp(argument, game.helpTable[mid - 1].keyword, minlen)) == 0)) {
          mid--;
        }
        Modify.pageString(ch.getDesc(), game.helpTable[mid].entry, false);
        return;
      } else {
        if (chk > 0) {
          bot = mid + 1;
        } else {
          top = mid - 1;
        }
      }
    }
  }

  public static final String WHO_FORMAT =
      "format: who [minlev[-maxlev]] [-n name] [-c classlist] [-s] [-o] [-q] [-r] [-z]\r\n";

  /* FIXME: This whole thing just needs rewritten. */
  public static void doWho(CharData ch, String argument, Command cmd, int subcmd) {
    DescriptorData d;
    CharData tch;
    StringBuilder nameSearch = new StringBuilder();
    String buf;
    char mode;
    int low = 0;
    int high = LVL_IMPL;
    boolean localwho = false;
    boolean questwho = false;
    long showclass = 0;
    boolean shortList = false;
    boolean outlaws = false;
    int numCanSee = 0;
    boolean whoRoom = false;

    argument = Interpreter.skipSpaces(argument);
    buf = argument;
    StringBuilder arg = new StringBuilder();
    StringBuilder buf1 = new StringBuilder();
    StringBuilder nbuf = new StringBuilder();

    while (!buf.isEmpty()) {
      Interpreter.halfChop(buf, arg, buf1);
      if (arg.length() > 0 && isdigit(arg.charAt(0))) {
        Scanf.Result r = Scanf.sscanf(arg.toString(), "%d-%d");
        if (r.count >= 1) {
          low = r.i(0);
        }
        if (r.count >= 2) {
          high = r.i(1);
        }
        buf = buf1.toString();
      } else if (arg.length() > 0 && arg.charAt(0) == '-') {
        mode =
            arg.length() > 1
                ? arg.charAt(1)
                : '\0'; /* just in case; we destroy arg in the switch */
        switch (mode) {
          case 'o':
          case 'k':
            outlaws = true;
            buf = buf1.toString();
            break;
          case 'z':
            localwho = true;
            buf = buf1.toString();
            break;
          case 's':
            shortList = true;
            buf = buf1.toString();
            break;
          case 'q':
            questwho = true;
            buf = buf1.toString();
            break;
          case 'l':
            {
              String b1 = buf1.toString();
              Interpreter.halfChop(b1, arg, nbuf);
              Scanf.Result r = Scanf.sscanf(arg.toString(), "%d-%d");
              if (r.count >= 1) {
                low = r.i(0);
              }
              if (r.count >= 2) {
                high = r.i(1);
              }
              buf = nbuf.toString();
              break;
            }
          case 'n':
            {
              String b1 = buf1.toString();
              Interpreter.halfChop(b1, nameSearch, nbuf);
              buf = nbuf.toString();
              break;
            }
          case 'r':
            whoRoom = true;
            buf = buf1.toString();
            break;
          case 'c':
            {
              String b1 = buf1.toString();
              Interpreter.halfChop(b1, arg, nbuf);
              showclass = PlayerClass.findClassBitvector(arg.toString());
              buf = nbuf.toString();
              break;
            }
          default:
            Comm.sendToChar(ch, "%s", WHO_FORMAT);
            return;
        } /* end of switch */

      } else {
        /* endif */
        Comm.sendToChar(ch, "%s", WHO_FORMAT);
        return;
      }
    } /* end while (parser) */

    Comm.sendToChar(ch, "Players\r\n-------\r\n");

    for (d = game.descriptorList; d != null; d = d.getNext()) {
      if (d.getState() != ConnectionState.PLAYING) {
        continue;
      }

      if (d.getOriginal() != null) {
        tch = d.getOriginal();
      } else if ((tch = d.getCharacter()) == null) {
        continue;
      }

      if (nameSearch.length() > 0
          && strCmp(tch.getName(), nameSearch.toString()) != 0
          && tch.getTitle().indexOf(nameSearch.toString()) < 0) {
        continue;
      }
      if (!ch.canSee(tch) || tch.getLevel() < low || tch.getLevel() > high) {
        continue;
      }
      if (outlaws
          && !tch.isPlayerFlagged(PlayerFlag.KILLER)
          && !tch.isPlayerFlagged(PlayerFlag.THIEF)) {
        continue;
      }
      if (questwho && !tch.isPrefFlagged(PrefFlag.QUEST)) {
        continue;
      }
      if (localwho
          && game.world[ch.getInRoom()].getZone() != game.world[tch.getInRoom()].getZone()) {
        continue;
      }
      if (whoRoom && (tch.getInRoom() != ch.getInRoom())) {
        continue;
      }
      if (showclass != 0 && (showclass & (1L << tch.getCharClass().value())) == 0) {
        continue;
      }
      if (shortList) {
        Comm.sendToChar(
            ch,
            "%s[%2d %s] %-12.12s%s%s",
            (tch.getLevel() >= LVL_IMMORT ? CCYEL(ch, cSPR) : ""),
            tch.getLevel(),
            tch.classAbbr(),
            tch.getName(),
            (tch.getLevel() >= LVL_IMMORT ? CCNRM(ch, cSPR) : ""),
            (((++numCanSee % 4) == 0) ? "\r\n" : ""));
      } else {
        numCanSee++;
        Comm.sendToChar(
            ch,
            "%s[%2d %s] %s %s",
            (tch.getLevel() >= LVL_IMMORT ? CCYEL(ch, cSPR) : ""),
            tch.getLevel(),
            tch.classAbbr(),
            tch.getName(),
            tch.getTitle());

        if (tch.getInvisLevel() != 0) {
          Comm.sendToChar(ch, " (i%d)", tch.getInvisLevel());
        } else if (tch.isAffectFlagged(AffectFlag.INVISIBLE)) {
          Comm.sendToChar(ch, " (invis)");
        }

        if (tch.isPlayerFlagged(PlayerFlag.MAILING)) {
          Comm.sendToChar(ch, " (mailing)");
        } else if (tch.isPlayerFlagged(PlayerFlag.WRITING)) {
          Comm.sendToChar(ch, " (writing)");
        }

        if (tch.isPrefFlagged(PrefFlag.DEAF)) {
          Comm.sendToChar(ch, " (deaf)");
        }
        if (tch.isPrefFlagged(PrefFlag.NOTELL)) {
          Comm.sendToChar(ch, " (notell)");
        }
        if (tch.isPrefFlagged(PrefFlag.QUEST)) {
          Comm.sendToChar(ch, " (quest)");
        }
        if (tch.isPlayerFlagged(PlayerFlag.THIEF)) {
          Comm.sendToChar(ch, " (THIEF)");
        }
        if (tch.isPlayerFlagged(PlayerFlag.KILLER)) {
          Comm.sendToChar(ch, " (KILLER)");
        }
        if (tch.getLevel() >= LVL_IMMORT) {
          Comm.sendToChar(ch, "%s", CCNRM(ch, cSPR));
        } /* C passes this as the format string */
        Comm.sendToChar(ch, "\r\n");
      } /* endif shortlist */
    } /* end of for */
    if (shortList && (numCanSee % 4) != 0) {
      Comm.sendToChar(ch, "\r\n");
    }
    if (numCanSee == 0) {
      Comm.sendToChar(ch, "\r\nNobody at all!\r\n");
    } else if (numCanSee == 1) {
      Comm.sendToChar(ch, "\r\nOne lonely character displayed.\r\n");
    } else {
      Comm.sendToChar(ch, "\r\n%d characters displayed.\r\n", numCanSee);
    }
  }

  public static final String USERS_FORMAT =
      "format: users [-l minlevel[-maxlevel]] [-n name] [-h host] [-c classlist] [-o] [-p]\r\n";

  /* BIG OL' FIXME: Rewrite it all. Similar to do_who(). */
  public static void doUsers(CharData ch, String argument, Command cmd, int subcmd) {
    String line;
    String line2;
    String idletime;
    String classname;
    String state;
    String timeptr;
    char mode;
    StringBuilder nameSearch = new StringBuilder();
    StringBuilder hostSearch = new StringBuilder();
    CharData tch;
    DescriptorData d;
    int low = 0;
    int high = LVL_IMPL;
    int numCanSee = 0;
    long showclass = 0;
    boolean outlaws = false;
    boolean playing = false;
    boolean deadweight = false;
    String buf;
    StringBuilder arg = new StringBuilder();
    StringBuilder buf1 = new StringBuilder();
    StringBuilder nbuf = new StringBuilder();

    buf = argument;
    while (!buf.isEmpty()) {
      Interpreter.halfChop(buf, arg, buf1);
      if (arg.length() > 0 && arg.charAt(0) == '-') {
        mode =
            arg.length() > 1
                ? arg.charAt(1)
                : '\0'; /* just in case; we destroy arg in the switch */
        switch (mode) {
          case 'o':
          case 'k':
            outlaws = true;
            playing = true;
            buf = buf1.toString();
            break;
          case 'p':
            playing = true;
            buf = buf1.toString();
            break;
          case 'd':
            deadweight = true;
            buf = buf1.toString();
            break;
          case 'l':
            {
              playing = true;
              Interpreter.halfChop(buf1.toString(), arg, nbuf);
              Scanf.Result r = Scanf.sscanf(arg.toString(), "%d-%d");
              if (r.count >= 1) {
                low = r.i(0);
              }
              if (r.count >= 2) {
                high = r.i(1);
              }
              buf = nbuf.toString();
              break;
            }
          case 'n':
            playing = true;
            Interpreter.halfChop(buf1.toString(), nameSearch, nbuf);
            buf = nbuf.toString();
            break;
          case 'h':
            playing = true;
            Interpreter.halfChop(buf1.toString(), hostSearch, nbuf);
            buf = nbuf.toString();
            break;
          case 'c':
            playing = true;
            Interpreter.halfChop(buf1.toString(), arg, nbuf);
            showclass = PlayerClass.findClassBitvector(arg.toString());
            buf = nbuf.toString();
            break;
          default:
            Comm.sendToChar(ch, "%s", USERS_FORMAT);
            return;
        } /* end of switch */

      } else {
        /* endif */
        Comm.sendToChar(ch, "%s", USERS_FORMAT);
        return;
      }
    } /* end while (parser) */
    Comm.sendToChar(
        ch,
        "Num Class   Name         State          Idl Login@   Site\r\n"
            + "--- ------- ------------ -------------- --- -------- ------------------------\r\n");

    for (d = game.descriptorList; d != null; d = d.getNext()) {
      if (d.getState() != ConnectionState.PLAYING && playing) {
        continue;
      }
      if (d.getState() == ConnectionState.PLAYING && deadweight) {
        continue;
      }
      if (d.getState() == ConnectionState.PLAYING) {
        if (d.getOriginal() != null) {
          tch = d.getOriginal();
        } else if ((tch = d.getCharacter()) == null) {
          continue;
        }

        if (hostSearch.length() > 0 && d.getHost().indexOf(hostSearch.toString()) < 0) {
          continue;
        }
        if (nameSearch.length() > 0 && strCmp(tch.getName(), nameSearch.toString()) != 0) {
          continue;
        }
        if (!ch.canSee(tch) || tch.getLevel() < low || tch.getLevel() > high) {
          continue;
        }
        if (outlaws
            && !tch.isPlayerFlagged(PlayerFlag.KILLER)
            && !tch.isPlayerFlagged(PlayerFlag.THIEF)) {
          continue;
        }
        if (showclass != 0 && (showclass & (1L << tch.getCharClass().value())) == 0) {
          continue;
        }
        if (ch.getInvisLevel() > ch.getLevel()) {
          continue;
        }

        if (d.getOriginal() != null) {
          classname =
              Printf.format("[%2d %s]", d.getOriginal().getLevel(), d.getOriginal().classAbbr());
        } else {
          classname =
              Printf.format("[%2d %s]", d.getCharacter().getLevel(), d.getCharacter().classAbbr());
        }
      } else {
        classname = "   -   ";
      }

      /* asctime(localtime(&d->login_time)) + 11, first 8 chars */
      timeptr =
          java.time.ZonedDateTime.ofInstant(
                  java.time.Instant.ofEpochSecond(d.getLoginTime()),
                  java.time.ZoneId.systemDefault())
              .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));

      if (d.getState() == ConnectionState.PLAYING && d.getOriginal() != null) {
        state = "Switched";
      } else {
        state = ConnectionState.NAMES[d.getState().value()];
      }

      if (d.getCharacter() != null
          && d.getState() == ConnectionState.PLAYING
          && d.getCharacter().getLevel() < LVL_GOD) {
        idletime =
            Printf.format(
                "%3d",
                d.getCharacter().getCharSpecials().getTimer()
                    * SECS_PER_MUD_HOUR
                    / SECS_PER_REAL_MIN);
      } else {
        idletime = "";
      }

      line =
          Printf.format(
              "%3d %-7s %-12s %-14s %-3s %-8s ",
              d.getDescNum(),
              classname,
              d.getOriginal() != null && d.getOriginal().getPcName() != null
                  ? d.getOriginal().getPcName()
                  : d.getCharacter() != null && d.getCharacter().getPcName() != null
                      ? d.getCharacter().getPcName()
                      : "UNDEFINED",
              state,
              idletime,
              timeptr);

      if (d.getHost() != null && !d.getHost().isEmpty()) {
        line += Printf.format("[%s]\r\n", d.getHost());
      } else {
        line += "[Hostname unknown]\r\n";
      }

      if (d.getState() != ConnectionState.PLAYING) {
        line2 = Printf.format("%s%s%s", CCGRN(ch, cSPR), line, CCNRM(ch, cSPR));
        line = line2;
      }
      if (d.getState() != ConnectionState.PLAYING
          || (d.getState() == ConnectionState.PLAYING && ch.canSee(d.getCharacter()))) {
        Comm.sendToChar(ch, "%s", line);
        numCanSee++;
      }
    }

    Comm.sendToChar(ch, "\r\n%d visible sockets connected.\r\n", numCanSee);
  }

  /* Generic page_string function for displaying text */
  public static void doGenPs(CharData ch, String argument, Command cmd, int subcmd) {
    switch (subcmd) {
      case Interpreter.SCMD_CREDITS:
        Modify.pageString(ch.getDesc(), game.credits, false);
        break;
      case Interpreter.SCMD_NEWS:
        Modify.pageString(ch.getDesc(), game.news, false);
        break;
      case Interpreter.SCMD_INFO:
        Modify.pageString(ch.getDesc(), game.info, false);
        break;
      case Interpreter.SCMD_WIZLIST:
        Modify.pageString(ch.getDesc(), game.wizlist, false);
        break;
      case Interpreter.SCMD_IMMLIST:
        Modify.pageString(ch.getDesc(), game.immlist, false);
        break;
      case Interpreter.SCMD_HANDBOOK:
        Modify.pageString(ch.getDesc(), game.handbook, false);
        break;
      case Interpreter.SCMD_POLICIES:
        Modify.pageString(ch.getDesc(), game.policies, false);
        break;
      case Interpreter.SCMD_MOTD:
        Modify.pageString(ch.getDesc(), game.motd, false);
        break;
      case Interpreter.SCMD_IMOTD:
        Modify.pageString(ch.getDesc(), game.imotd, false);
        break;
      case Interpreter.SCMD_CLEAR:
        Comm.sendToChar(ch, "\033[H\033[J");
        break;
      case Interpreter.SCMD_VERSION:
        Comm.sendToChar(ch, "%s\r\n", circlemudVersion);
        break;
      case Interpreter.SCMD_WHOAMI:
        Comm.sendToChar(ch, "%s\r\n", ch.getName());
        break;
      default:
        log("SYSERR: Unhandled case in do_gen_ps. (%d)", subcmd);
        return;
    }
  }

  public static void performMortalWhere(CharData ch, String arg) {
    CharData i;
    DescriptorData d;

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Players in your Zone\r\n--------------------\r\n");
      for (d = game.descriptorList; d != null; d = d.getNext()) {
        if (d.getState() != ConnectionState.PLAYING || d.getCharacter() == ch) {
          continue;
        }
        if ((i = (d.getOriginal() != null ? d.getOriginal() : d.getCharacter())) == null) {
          continue;
        }
        if (i.getInRoom() == NOWHERE || !ch.canSee(i)) {
          continue;
        }
        if (game.world[ch.getInRoom()].getZone() != game.world[i.getInRoom()].getZone()) {
          continue;
        }
        Comm.sendToChar(ch, "%-20s - %s\r\n", i.getName(), game.world[i.getInRoom()].getName());
      }
    } else {
      /* print only FIRST char, not all. */
      for (i = game.characterList; i != null; i = i.getNext()) {
        if (i.getInRoom() == NOWHERE || i == ch) {
          continue;
        }
        if (!ch.canSee(i)
            || game.world[i.getInRoom()].getZone() != game.world[ch.getInRoom()].getZone()) {
          continue;
        }
        if (isname(arg, i.getPcName()) == 0) {
          continue;
        }
        Comm.sendToChar(ch, "%-25s - %s\r\n", i.getName(), game.world[i.getInRoom()].getName());
        return;
      }
      Comm.sendToChar(ch, "Nobody around by that name.\r\n");
    }
  }

  public static void printObjectLocation(int num, ObjData obj, CharData ch, boolean recur) {
    if (num > 0) {
      Comm.sendToChar(ch, "O%3d. %-25s - ", num, obj.getShortDescription());
    } else {
      Comm.sendToChar(ch, "%33s", " - ");
    }

    if (obj.getInRoom() != NOWHERE) {
      Comm.sendToChar(
          ch,
          "[%5d] %s\r\n",
          GET_ROOM_VNUM(obj.getInRoom()),
          game.world[obj.getInRoom()].getName());
    } else if (obj.getCarriedBy() != null) {
      Comm.sendToChar(ch, "carried by %s\r\n", obj.getCarriedBy().pers(ch));
    } else if (obj.getWornBy() != null) {
      Comm.sendToChar(ch, "worn by %s\r\n", obj.getWornBy().pers(ch));
    } else if (obj.getInObj() != null) {
      Comm.sendToChar(
          ch,
          "inside %s%s\r\n",
          obj.getInObj().getShortDescription(),
          (recur ? ", which is" : " "));
      if (recur) {
        printObjectLocation(0, obj.getInObj(), ch, recur);
      }
    } else {
      Comm.sendToChar(ch, "in an unknown location\r\n");
    }
  }

  public static void performImmortWhere(CharData ch, String arg) {
    CharData i;
    ObjData k;
    DescriptorData d;
    int num = 0;
    boolean found = false;

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Players\r\n-------\r\n");
      for (d = game.descriptorList; d != null; d = d.getNext()) {
        if (d.getState() == ConnectionState.PLAYING) {
          i = (d.getOriginal() != null ? d.getOriginal() : d.getCharacter());
          if (i != null && ch.canSee(i) && (i.getInRoom() != NOWHERE)) {
            if (d.getOriginal() != null) {
              Comm.sendToChar(
                  ch,
                  "%-20s - [%5d] %s (in %s)\r\n",
                  i.getName(),
                  GET_ROOM_VNUM(d.getCharacter().getInRoom()),
                  game.world[d.getCharacter().getInRoom()].getName(),
                  d.getCharacter().getName());
            } else {
              Comm.sendToChar(
                  ch,
                  "%-20s - [%5d] %s\r\n",
                  i.getName(),
                  GET_ROOM_VNUM(i.getInRoom()),
                  game.world[i.getInRoom()].getName());
            }
          }
        }
      }
    } else {
      for (i = game.characterList; i != null; i = i.getNext()) {
        if (ch.canSee(i) && i.getInRoom() != NOWHERE && isname(arg, i.getPcName()) != 0) {
          found = true;
          Comm.sendToChar(
              ch,
              "M%3d. %-25s - [%5d] %s\r\n",
              ++num,
              i.getName(),
              GET_ROOM_VNUM(i.getInRoom()),
              game.world[i.getInRoom()].getName());
        }
      }
      for (num = 0, k = game.objectList; k != null; k = k.getNext()) {
        if (ch.canSeeObj(k) && isname(arg, k.getName()) != 0) {
          found = true;
          printObjectLocation(++num, k, ch, true);
        }
      }
      if (!found) {
        Comm.sendToChar(ch, "Couldn't find any such thing.\r\n");
      }
    }
  }

  public static void doWhere(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();

    Interpreter.oneArgument(argument, arg);

    if (ch.getLevel() >= LVL_IMMORT) {
      performImmortWhere(ch, arg.toString());
    } else {
      performMortalWhere(ch, arg.toString());
    }
  }

  public static void doLevels(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    int i;

    if (ch.isNpc()) {
      Comm.sendToChar(ch, "You ain't nothin' but a hound-dog.\r\n");
      return;
    }

    /* snprintf into a MAX_STRING_LENGTH buffer: stop before it would overflow */
    for (i = 1; i < LVL_IMMORT; i++) {
      String part =
          Printf.format(
              "[%2d] %8d-%-8d : ",
              i,
              PlayerClass.levelExp(ch.getCharClass(), i),
              PlayerClass.levelExp(ch.getCharClass(), i + 1) - 1);
      if (buf.length() + part.length() >= MAX_STRING_LENGTH) {
        break;
      }
      buf.append(part);

      switch (ch.getSex()) {
        case MALE:
        case NEUTRAL:
          part = Printf.format("%s\r\n", PlayerClass.titleMale(ch.getCharClass(), i));
          break;
        case FEMALE:
          part = Printf.format("%s\r\n", PlayerClass.titleFemale(ch.getCharClass(), i));
          break;
        default:
          part = "Oh dear.  You seem to be sexless.\r\n";
          break;
      }
      if (buf.length() + part.length() >= MAX_STRING_LENGTH) {
        break;
      }
      buf.append(part);
    }

    if (buf.length() < MAX_STRING_LENGTH) {
      buf.append(
          Printf.format(
              "[%2d] %8d          : Immortality\r\n",
              LVL_IMMORT, PlayerClass.levelExp(ch.getCharClass(), LVL_IMMORT)));
    }
    Modify.pageString(ch.getDesc(), buf.toString(), true);
  }

  public static void doConsider(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData victim;
    int diff;

    Interpreter.oneArgument(argument, buf);

    if ((victim = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "Consider killing who?\r\n");
      return;
    }
    if (victim == ch) {
      Comm.sendToChar(ch, "Easy!  Very easy indeed!\r\n");
      return;
    }
    if (!victim.isNpc()) {
      Comm.sendToChar(ch, "Would you like to borrow a cross and a shovel?\r\n");
      return;
    }
    diff = (victim.getLevel() - ch.getLevel());

    if (diff <= -10) {
      Comm.sendToChar(ch, "Now where did that chicken go?\r\n");
    } else if (diff <= -5) {
      Comm.sendToChar(ch, "You could do it with a needle!\r\n");
    } else if (diff <= -2) {
      Comm.sendToChar(ch, "Easy.\r\n");
    } else if (diff <= -1) {
      Comm.sendToChar(ch, "Fairly easy.\r\n");
    } else if (diff == 0) {
      Comm.sendToChar(ch, "The perfect match!\r\n");
    } else if (diff <= 1) {
      Comm.sendToChar(ch, "You would need some luck!\r\n");
    } else if (diff <= 2) {
      Comm.sendToChar(ch, "You would need a lot of luck!\r\n");
    } else if (diff <= 3) {
      Comm.sendToChar(ch, "You would need a lot of luck and great equipment!\r\n");
    } else if (diff <= 5) {
      Comm.sendToChar(ch, "Do you feel lucky, punk?\r\n");
    } else if (diff <= 10) {
      Comm.sendToChar(ch, "Are you mad!?\r\n");
    } else if (diff <= 100) {
      Comm.sendToChar(ch, "You ARE mad!\r\n");
    }
  }

  public static void doDiagnose(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData vict;

    Interpreter.oneArgument(argument, buf);

    if (buf.length() > 0) {
      if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
        Comm.sendToChar(ch, "%s", Config.NOPERSON);
      } else {
        diagCharToChar(vict, ch);
      }
    } else {
      if (ch.getFighting() != null) {
        diagCharToChar(ch.getFighting(), ch);
      } else {
        Comm.sendToChar(ch, "Diagnose who?\r\n");
      }
    }
  }

  public static final String[] ctypes = {"off", "sparse", "normal", "complete", "\n"};

  public static void doColor(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int tp;

    if (ch.isNpc()) {
      return;
    }

    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Your current color level is %s.\r\n", ctypes[COLOR_LEV(ch)]);
      return;
    }
    if (((tp = Interpreter.searchBlock(arg, ctypes, false)) == -1)) {
      Comm.sendToChar(ch, "Usage: color { Off | Sparse | Normal | Complete }\r\n");
      return;
    }
    ch.removePrefFlag(PrefFlag.COLOR_1, PrefFlag.COLOR_2);
    if ((tp & 1) != 0) {
      ch.setPrefFlag(PrefFlag.COLOR_1);
    }
    if ((tp & 2) != 0) {
      ch.setPrefFlag(PrefFlag.COLOR_2);
    }

    Comm.sendToChar(
        ch, "Your %scolor%s is now %s.\r\n", CCRED(ch, cSPR), CCNRM(ch, cOFF), ctypes[tp]);
  }

  public static void doToggle(CharData ch, String argument, Command cmd, int subcmd) {
    String buf2;

    if (ch.isNpc()) {
      return;
    }

    if (ch.getWimpLevel() == 0) {
      buf2 = "OFF";
    } else {
      buf2 = Printf.format("%-3.3d", ch.getWimpLevel());
    }

    if (ch.getLevel() >= LVL_IMMORT) {
      Comm.sendToChar(
          ch,
          "      No Hassle: %-3s    " + "      Holylight: %-3s    " + "     Room Flags: %-3s\r\n",
          ONOFF(ch.isPrefFlagged(PrefFlag.NOHASSLE)),
          ONOFF(ch.isPrefFlagged(PrefFlag.HOLYLIGHT)),
          ONOFF(ch.isPrefFlagged(PrefFlag.ROOMFLAGS)));
    }

    Comm.sendToChar(
        ch,
        "Hit Pnt Display: %-3s    "
            + "     Brief Mode: %-3s    "
            + " Summon Protect: %-3s\r\n"
            + "   Move Display: %-3s    "
            + "   Compact Mode: %-3s    "
            + "       On Quest: %-3s\r\n"
            + "   Mana Display: %-3s    "
            + "         NoTell: %-3s    "
            + "   Repeat Comm.: %-3s\r\n"
            + " Auto Show Exit: %-3s    "
            + "           Deaf: %-3s    "
            + "     Wimp Level: %-3s\r\n"
            + " Gossip Channel: %-3s    "
            + "Auction Channel: %-3s    "
            + "  Grats Channel: %-3s\r\n"
            + "    Color Level: %s\r\n",
        ONOFF(ch.isPrefFlagged(PrefFlag.DISPHP)),
        ONOFF(ch.isPrefFlagged(PrefFlag.BRIEF)),
        ONOFF(!ch.isPrefFlagged(PrefFlag.SUMMONABLE)),
        ONOFF(ch.isPrefFlagged(PrefFlag.DISPMOVE)),
        ONOFF(ch.isPrefFlagged(PrefFlag.COMPACT)),
        YESNO(ch.isPrefFlagged(PrefFlag.QUEST)),
        ONOFF(ch.isPrefFlagged(PrefFlag.DISPMANA)),
        ONOFF(ch.isPrefFlagged(PrefFlag.NOTELL)),
        YESNO(!ch.isPrefFlagged(PrefFlag.NOREPEAT)),
        ONOFF(ch.isPrefFlagged(PrefFlag.AUTOEXIT)),
        YESNO(ch.isPrefFlagged(PrefFlag.DEAF)),
        buf2,
        ONOFF(!ch.isPrefFlagged(PrefFlag.NOGOSS)),
        ONOFF(!ch.isPrefFlagged(PrefFlag.NOAUCT)),
        ONOFF(!ch.isPrefFlagged(PrefFlag.NOGRATZ)),
        ctypes[COLOR_LEV(ch)]);
  }

  /*
   * C: cmd_sort_info[], the command table sorted by name for do_commands (strcmp: unsigned byte
   * compare, same as String.compareTo for ASCII). The RESERVED row is not included.
   */
  public static java.util.List<Command> sortedCommands;

  public static void sortCommands() {
    java.util.List<Command> sorted =
        new java.util.ArrayList<>(CommandRegistry.ALL.subList(1, CommandRegistry.ALL.size()));
    sorted.sort(
        java.util.Comparator.comparing(Command::name)); /* stable, like glibc qsort (merge sort) */
    sortedCommands = sorted;
  }

  public static void doCommands(CharData ch, String argument, Command cmd, int subcmd) {
    int no;
    boolean wizhelp = false;
    boolean socials = false;
    CharData vict;
    StringBuilder arg = new StringBuilder();

    Interpreter.oneArgument(argument, arg);

    if (arg.length() > 0) {
      if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null || vict.isNpc()) {
        Comm.sendToChar(ch, "Who is that?\r\n");
        return;
      }
      if (ch.getLevel() < vict.getLevel()) {
        Comm.sendToChar(ch, "You can't see the commands of people above your level.\r\n");
        return;
      }
    } else {
      vict = ch;
    }

    if (subcmd == Interpreter.SCMD_SOCIALS) {
      socials = true;
    } else if (subcmd == Interpreter.SCMD_WIZHELP) {
      wizhelp = true;
    }

    Comm.sendToChar(
        ch,
        "The following %s%s are available to %s:\r\n",
        wizhelp ? "privileged " : "",
        socials ? "socials" : "commands",
        vict == ch ? "you" : vict.getName());

    /* the sorted list does not contain 'RESERVED' */
    no = 1;
    for (Command c : sortedCommands) {
      if (c.minimumLevel() < 0 || vict.getLevel() < c.minimumLevel()) {
        continue;
      }

      if ((c.minimumLevel() >= LVL_IMMORT) != (wizhelp)) {
        continue;
      }

      if (!wizhelp
          && (socials)
              != (c.handler() == ActSocial.ACMD_DO_ACTION
                  || c.handler() == ActSocial.ACMD_DO_INSULT)) {
        continue;
      }

      Comm.sendToChar(ch, "%-11s%s", c.name(), no++ % 7 == 0 ? "\r\n" : "");
    }

    if (no % 7 != 1) {
      Comm.sendToChar(ch, "\r\n");
    }
  }
}
