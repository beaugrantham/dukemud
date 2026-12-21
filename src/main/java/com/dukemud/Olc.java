// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): olc.c, olc.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: olc.c                                         Part of CircleMUD *
// *  Usage: online creation                                                 *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Interpreter.halfChop;
import static com.dukemud.Interpreter.isNumber;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.searchBlock;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.REMOVE_BIT;
import static com.dukemud.Utils.SET_BIT;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.sprintbit;

import com.dukemud.Structs.StrRef;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.model.RoomData;

/**
 * Port of olc.c: online creation.
 *
 * <p>PLEASE, FOR THE LOVE OF GOD, DON'T TRY TO USE THIS YET!!! *** DO *** NOT *** SEND ME MAIL
 * ASKING WHY IT DOESN'T WORK -- IT'S NOT DONE!! (as in the C original: do_olc refuses everyone
 * except a character named "Ras".)
 */
public final class Olc {
  private Olc() {}

  /* olc.h */
  public static final int OLC_SET = 0;
  public static final int OLC_SHOW = 1;
  public static final int OLC_REPEAT = 2;
  public static final int OLC_ROOM = 3;
  public static final int OLC_MOB = 4;
  public static final int OLC_OBJ = 5;

  public static final int OLC_COPY = 0;
  public static final int OLC_NAME = 1;
  public static final int OLC_DESC = 2;
  public static final int OLC_ALIASES = 3;

  public static final int MAX_ROOM_NAME = 75;
  public static final int MAX_MOB_NAME = 50;
  public static final int MAX_OBJ_NAME = 50;
  public static final int MAX_ROOM_DESC = 1024;
  public static final int MAX_MOB_DESC = 512;
  public static final int MAX_OBJ_DESC = 512;

  /* OLC command format:
   *
   * olc {"." | {<"room"|"mobile"|"object"> <number>}} <arguments>
   * olc {"set"|"show"} <attribute> <arguments>
   */

  public static final String OLC_USAGE =
      "Usage: olc { . | set | show | obj | mob | room} [args]\r\n";

  /* local globals */

  public static final String[] olcModes = {
    "set", /* set OLC characteristics */ "show", /* show OLC characteristics */
    ".", /* repeat last modification command */ "room", /* modify a room */
    "mobile", /* modify a mobile */ "object", /* modify an object */ "\n"
  };

  public static final String[] olcCommands = {
    "copy", "name", "description", "aliases", "\n", /* many more to be added */
  };

  /* The actual do_olc command for the interpreter.  Determines the target
  entity, checks permissions, and passes control to olc_interpreter */
  public static void doOlc(CharData ch, String argument, Command cmd, int subcmd) {
    Object olcTarg = null;
    StringBuilder modeArg = new StringBuilder();
    StringBuilder arg = new StringBuilder();
    int rnum;
    int vnum = NOWHERE; /* room_vnum: sh_int in C, assignments below are truncated to 16 bits */
    int olcMode;

    /* WARNING!  **DO NOT** under any circumstances remove the code below!!!!  */
    if (!ch.getName().equals("Ras")) {
      Comm.sendToChar(ch, "OLC is not yet complete.  Sorry.\r\n");
      return;
    }
    /* WARNING!  **DO NOT** under any circumstances remove the code above!!!!  */

    /* first, figure out the first (mode) argument */
    StringBuilder rest = new StringBuilder();
    halfChop(argument, modeArg, rest);
    argument = rest.toString();
    if ((olcMode = searchBlock(modeArg.toString(), olcModes, false)) < 0) {
      Comm.sendToChar(ch, "Invalid mode '%s'.\r\n%s", modeArg.toString(), OLC_USAGE);
      return;
    }
    switch (olcMode) {
      case OLC_SET:
      case OLC_SHOW:
        olcSetShow(ch, olcMode, argument);
        return;
      case OLC_REPEAT:
        if ((olcMode = ch.getLastOlcMode()) == 0 || ((olcTarg = ch.getLastOlcTarg()) == null)) {
          Comm.sendToChar(ch, "No last OLC operation!\r\n");
          return;
        }
        break;
      case OLC_ROOM:
        if (argument.length() > 0 && isdigit(argument.charAt(0))) {
          /* room specified.  take the numeric argument off */
          argument = oneArgument(argument, arg);
          if (!isNumber(arg.toString())) {
            Comm.sendToChar(ch, "Invalid room vnum '%s'.\r\n", arg.toString());
            return;
          }
          vnum = (short) Db.atoi(arg.toString()); /* room_vnum is sh_int */
          if ((rnum = Db.realRoom(vnum)) == NOWHERE) {
            Comm.sendToChar(ch, "No such room!\r\n");
            return;
          }
        } else {
          rnum = ch.getInRoom();
          vnum = GET_ROOM_VNUM(ch.getInRoom());
          Comm.sendToChar(ch, "(Using current room %d)\r\n", vnum);
        }

        olcTarg = game.world[rnum];
        break;
      case OLC_MOB:
        argument = oneArgument(argument, arg);
        if (!isNumber(arg.toString())) {
          Comm.sendToChar(ch, "Invalid mob vnum '%s'.\r\n", arg.toString());
          return;
        }
        vnum = (short) Db.atoi(arg.toString()); /* room_vnum is sh_int */
        if ((rnum = Db.realMobile(vnum)) == NOBODY) {
          Comm.sendToChar(ch, "No such mobile vnum.\r\n");
        } else {
          olcTarg = game.mobProto[rnum];
        }
        break;
      case OLC_OBJ:
        argument = oneArgument(argument, arg);
        if (!isNumber(arg.toString())) {
          Comm.sendToChar(ch, "Invalid obj vnum '%s'\r\n", arg.toString());
          return;
        }
        vnum = (short) Db.atoi(arg.toString()); /* room_vnum is sh_int */
        if ((rnum = Db.realObject(vnum)) == NOTHING) {
          Comm.sendToChar(ch, "No object with vnum %d.\r\n", vnum);
        } else {
          olcTarg = game.objProto[rnum];
        }
        break;
      default:
        Comm.sendToChar(ch, "Usage: olc {.|set|show|obj|mob|room} [args]\r\n");
        return;
    }

    if (olcTarg == null) {
      return;
    }

    if (!canModify(ch, vnum)) {
      Comm.sendToChar(ch, "You can't modify that.\r\n");
      return;
    }
    ch.setLastOlcMode(olcMode);
    ch.setLastOlcTarg(olcTarg);

    game.olcCh = ch;
    olcInterpreter(olcTarg, olcMode, argument);
    /* freshen? */
  }

  /* OLC interpreter command; called by do_olc */
  public static void olcInterpreter(Object targ, int mode, String arg) {
    int command;
    StringBuilder commandString = new StringBuilder();
    CharData olcMob = null;
    RoomData olcRoom = null;
    ObjData olcObj = null;

    StringBuilder rest = new StringBuilder();
    halfChop(arg, commandString, rest);
    arg = rest.toString();
    if ((command = searchBlock(commandString.toString(), olcCommands, false)) < 0) {
      Comm.sendToChar(game.olcCh, "Invalid OLC command '%s'.\r\n", commandString.toString());
      return;
    }
    switch (mode) {
      case OLC_ROOM:
        olcRoom = (RoomData) targ;
        break;
      case OLC_MOB:
        olcMob = (CharData) targ;
        break;
      case OLC_OBJ:
        olcObj = (ObjData) targ;
        break;
      default:
        Utils.log("SYSERR: Invalid OLC mode %d passed to interp.", mode);
        return;
    }

    final RoomData fr = olcRoom;
    final CharData fm = olcMob;
    final ObjData fo = olcObj;

    switch (command) {
      case OLC_COPY:
        switch (mode) {
          case OLC_ROOM:
            break;
          case OLC_MOB:
            break;
          case OLC_OBJ:
            break;
          default:
            break;
        }
        break;
      case OLC_NAME:
        switch (mode) {
          case OLC_ROOM:
            olcString(StrRef.of(() -> fr.getName(), v -> fr.setName(v)), MAX_ROOM_NAME, arg);
            break;
          case OLC_MOB:
            olcString(
                StrRef.of(
                    () -> fm.getPlayer().getShortDescr(), v -> fm.getPlayer().setShortDescr(v)),
                MAX_MOB_NAME,
                arg);
            break;
          case OLC_OBJ:
            olcString(
                StrRef.of(() -> fo.getShortDescription(), v -> fo.setShortDescription(v)),
                MAX_OBJ_NAME,
                arg);
            break;
          default:
            break;
        }
        break;

      case OLC_DESC:
        switch (mode) {
          case OLC_ROOM:
            olcString(
                StrRef.of(() -> fr.getDescription(), v -> fr.setDescription(v)),
                MAX_ROOM_DESC,
                arg);
            break;
          case OLC_MOB:
            olcString(
                StrRef.of(() -> fm.getPlayer().getLongDescr(), v -> fm.getPlayer().setLongDescr(v)),
                MAX_MOB_DESC,
                arg);
            break;
          case OLC_OBJ:
            olcString(
                StrRef.of(() -> fo.getDescription(), v -> fo.setDescription(v)), MAX_OBJ_DESC, arg);
            break;
          default:
            break;
        }
        break;

      case OLC_ALIASES:
        switch (mode) {
          case OLC_ROOM:
            break;
          case OLC_MOB:
            break;
          case OLC_OBJ:
            break;
          default:
            break;
        }
      default:
        break;
    }
  }

  /* can_modify: determine if a particular char can modify a vnum */
  public static boolean canModify(CharData ch, int vnum) {
    return true;
  }

  /* generic fn for modifying a string */
  public static void olcString(StrRef string, int maxlen, String arg) {
    arg = skipSpaces(arg);

    if (arg.length() == 0) {
      Comm.sendToChar(
          game.olcCh,
          "Enter new string (max of %d characters); use '@' on a new line when done.\r\n",
          maxlen);
      string.set("");
      Modify.stringWrite(game.olcCh.getDesc(), string, maxlen, 0, null);
    } else {
      if (arg.length() > maxlen) {
        Comm.sendToChar(game.olcCh, "String too long (cannot be more than %d chars).\r\n", maxlen);
      } else {
        string.set(arg);
        Comm.sendToChar(game.olcCh, "%s", Config.OK);
      }
    }
  }

  /*
   * generic fn for modifying a bitvector (C's CAP(this_name) in the loop upper-cases the entire
   * word)
   */
  public static int olcBitvector(int bv, String[] names, String arg) {
    int newbv;
    int flagnum;
    boolean doremove = false;
    String thisName;
    StringBuilder buf = new StringBuilder();

    arg = skipSpaces(arg);

    if (arg.length() == 0) {
      Comm.sendToChar(game.olcCh, "Flag list or flag modifiers required.\r\n");
      return bv;
    }
    /* determine if this is 'absolute' or 'relative' mode */
    if (arg.charAt(0) == '+' || arg.charAt(0) == '-') {
      newbv = bv;
    } else {
      newbv = 0;
    }

    while (arg.length() > 0) {
      arg = oneArgument(arg, buf); /* get next argument */

      /* change to upper-case */
      String b = buf.toString().toUpperCase();

      /* determine if this is an add or a subtract */
      if (b.length() > 0 && (b.charAt(0) == '+' || b.charAt(0) == '-')) {
        thisName = b.substring(1);
        doremove = b.charAt(0) == '-';
      } else {
        thisName = b;
        doremove = false;
      }

      /* figure out which one we're dealing with */
      if ((flagnum = searchBlock(thisName, names, true)) < 0) {
        Comm.sendToChar(game.olcCh, "Unknown flag: %s\r\n", thisName);
      } else {
        if (doremove) {
          newbv = REMOVE_BIT(newbv, (1 << flagnum));
        } else {
          newbv = SET_BIT(newbv, (1 << flagnum));
        }
      }
    }

    StringBuilder out = new StringBuilder();
    sprintbit(newbv, names, out, 1024);
    Comm.sendToChar(game.olcCh, "Flags now set to: %s\r\n", out.toString());
    return newbv;
  }

  public static void olcSetShow(CharData ch, int olcMode, String arg) {}
}
