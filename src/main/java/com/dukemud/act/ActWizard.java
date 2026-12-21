// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.wizard.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.wizard.c                                  Part of CircleMUD *
// *  Usage: Player-level god commands and other goodies                     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Comm.TO_CHAR;
import static com.dukemud.Comm.TO_NOTVICT;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Config.NOPERSON;
import static com.dukemud.Config.OK;
import static com.dukemud.Config.loadIntoInventory;
import static com.dukemud.Constants.dexApp;
import static com.dukemud.Constants.intApp;
import static com.dukemud.Constants.npcClassTypes;
import static com.dukemud.Constants.wisApp;
import static com.dukemud.Db.FASTBOOT_FILE;
import static com.dukemud.Db.KILLSCRIPT_FILE;
import static com.dukemud.Db.PAUSE_FILE;
import static com.dukemud.Db.REAL;
import static com.dukemud.Db.atoi;
import static com.dukemud.Db.charToStore;
import static com.dukemud.Db.clearChar;
import static com.dukemud.Db.freeChar;
import static com.dukemud.Db.loadChar;
import static com.dukemud.Db.readMobile;
import static com.dukemud.Db.readObject;
import static com.dukemud.Db.realMobile;
import static com.dukemud.Db.realObject;
import static com.dukemud.Db.realRoom;
import static com.dukemud.Db.resetZone;
import static com.dukemud.Db.saveChar;
import static com.dukemud.Db.storeToChar;
import static com.dukemud.Db.vnumMobile;
import static com.dukemud.Db.vnumObject;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.FIND_CHAR_WORLD;
import static com.dukemud.Handler.affectRemove;
import static com.dukemud.Handler.affectTotal;
import static com.dukemud.Handler.charFromRoom;
import static com.dukemud.Handler.charToRoom;
import static com.dukemud.Handler.extractChar;
import static com.dukemud.Handler.extractCharFinal;
import static com.dukemud.Handler.extractObj;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.getNumber;
import static com.dukemud.Handler.getObjInEquipVis;
import static com.dukemud.Handler.getObjInListVis;
import static com.dukemud.Handler.getObjVis;
import static com.dukemud.Handler.getPlayerVis;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Handler.objToRoom;
import static com.dukemud.Interpreter.SCMD_DATE;
import static com.dukemud.Interpreter.SCMD_FREEZE;
import static com.dukemud.Interpreter.SCMD_NOTITLE;
import static com.dukemud.Interpreter.SCMD_PARDON;
import static com.dukemud.Interpreter.SCMD_POOFIN;
import static com.dukemud.Interpreter.SCMD_POOFOUT;
import static com.dukemud.Interpreter.SCMD_REROLL;
import static com.dukemud.Interpreter.SCMD_SHUTDOWN;
import static com.dukemud.Interpreter.SCMD_SQUELCH;
import static com.dukemud.Interpreter.SCMD_THAW;
import static com.dukemud.Interpreter.SCMD_UNAFFECT;
import static com.dukemud.Interpreter.commandInterpreter;
import static com.dukemud.Interpreter.deleteDoubledollar;
import static com.dukemud.Interpreter.halfChop;
import static com.dukemud.Interpreter.isAbbrev;
import static com.dukemud.Interpreter.isNumber;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.searchBlock;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Interpreter.twoArguments;
import static com.dukemud.Screen.CCCYN;
import static com.dukemud.Screen.CCGRN;
import static com.dukemud.Screen.CCNRM;
import static com.dukemud.Screen.CCYEL;
import static com.dukemud.Screen.cNRM;
import static com.dukemud.Structs.DRUNK;
import static com.dukemud.Structs.FULL;
import static com.dukemud.Structs.LVL_FREEZE;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.MAX_PWD_LENGTH;
import static com.dukemud.Structs.MAX_SKILLS;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.THIRST;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.ONOFF;
import static com.dukemud.Utils.SECS_PER_MUD_YEAR;
import static com.dukemud.Utils.YESNO;
import static com.dukemud.Utils.age;
import static com.dukemud.Utils.asctime;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.sprintbit;
import static com.dukemud.Utils.sprinttype;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strlcpyCopy;
import static com.dukemud.Utils.time;
import static com.dukemud.Utils.touch;

import com.dukemud.CFile;
import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.Config;
import com.dukemud.Fight;
import com.dukemud.House;
import com.dukemud.Interpreter;
import com.dukemud.Limits;
import com.dukemud.Modify;
import com.dukemud.ObjSave;
import com.dukemud.PlayerClass;
import com.dukemud.Printf;
import com.dukemud.Shop;
import com.dukemud.SpellParser;
import com.dukemud.Structs;
import com.dukemud.Structs.IntRef;
import com.dukemud.Structs.StrRef;
import com.dukemud.UnixCrypt;
import com.dukemud.Utils;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.CharFileU;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ExtraDescrData;
import com.dukemud.model.FollowType;
import com.dukemud.model.ObjData;
import com.dukemud.model.RoomData;
import com.dukemud.model.RoomDirectionData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sex;

/** Port of act.wizard.c: player-level god commands and other goodies. */
public final class ActWizard {
  private ActWizard() {}

  public static void doEcho(CharData ch, String argument, Command cmd, int subcmd) {
    argument = Interpreter.skipSpaces(argument);

    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "Yes.. but what?\r\n");
    } else {
      String buf;

      if (subcmd == Interpreter.SCMD_EMOTE) {
        buf = Utils.strlcpyCopy(Printf.format("$n %s", argument), Structs.MAX_INPUT_LENGTH + 4);
      } else {
        buf = Utils.strlcpyCopy(argument, Structs.MAX_INPUT_LENGTH + 4);
      }

      Comm.act(buf, false, ch, null, null, Comm.TO_ROOM);

      if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        Comm.sendToChar(ch, "%s", Config.OK);
      } else {
        Comm.act(buf, false, ch, null, null, Comm.TO_CHAR);
      }
    }
  }

  /* ---- do_echo is above (already ported) ---- */

  public static void doSend(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    StringBuilder buf = new StringBuilder();
    CharData vict;

    halfChop(argument, arg, buf);

    if (arg.length() == 0) {
      sendToChar(ch, "Send what to who?\r\n");
      return;
    }
    if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "%s", NOPERSON);
      return;
    }
    sendToChar(vict, "%s\r\n", buf);
    if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
      sendToChar(ch, "Sent.\r\n");
    } else {
      sendToChar(ch, "You send '%s' to %s.\r\n", buf, vict.getName());
    }
  }

  /* take a string, and return an rnum.. used for goto, at, etc.  -je 4/6/93 */
  public static int findTargetRoom(CharData ch, String rawroomstr) {
    int location = NOWHERE;
    StringBuilder roomstr = new StringBuilder();

    oneArgument(rawroomstr, roomstr);

    if (roomstr.length() == 0) {
      sendToChar(ch, "You must supply a room number or name.\r\n");
      return (NOWHERE);
    }

    if (isdigit(roomstr.charAt(0)) && roomstr.indexOf(".") < 0) {
      if ((location = realRoom(atoi(roomstr.toString()))) == NOWHERE) {
        sendToChar(ch, "No room exists with that number.\r\n");
        return (NOWHERE);
      }
    } else {
      CharData targetMob;
      ObjData targetObj;
      final String[] mobobjstr = {roomstr.toString()};
      StrRef mobobjref = StrRef.of(() -> mobobjstr[0], v -> mobobjstr[0] = v);
      IntRef num = new IntRef(getNumber(mobobjref));

      if ((targetMob = getCharVis(ch, mobobjstr[0], num, FIND_CHAR_WORLD)) != null) {
        if ((location = targetMob.getInRoom()) == NOWHERE) {
          sendToChar(ch, "That character is currently lost.\r\n");
          return (NOWHERE);
        }
      } else if ((targetObj = getObjVis(ch, mobobjstr[0], num)) != null) {
        if (targetObj.getInRoom() != NOWHERE) {
          location = targetObj.getInRoom();
        } else if (targetObj.getCarriedBy() != null
            && targetObj.getCarriedBy().getInRoom() != NOWHERE) {
          location = targetObj.getCarriedBy().getInRoom();
        } else if (targetObj.getWornBy() != null && targetObj.getWornBy().getInRoom() != NOWHERE) {
          location = targetObj.getWornBy().getInRoom();
        }

        if (location == NOWHERE) {
          sendToChar(ch, "That object is currently not in a room.\r\n");
          return (NOWHERE);
        }
      }

      if (location == NOWHERE) {
        sendToChar(ch, "Nothing exists by that name.\r\n");
        return (NOWHERE);
      }
    }

    /* a location has been found -- if you're >= GRGOD, no restrictions. */
    if (ch.getLevel() >= LVL_GRGOD) {
      return (location);
    }

    if (game.world[location].isFlagged(RoomFlag.GODROOM)) {
      sendToChar(ch, "You are not godly enough to use that room!\r\n");
    } else if (game.world[location].isFlagged(RoomFlag.PRIVATE)
        && game.world[location].getPeople() != null
        && game.world[location].getPeople().getNextInRoom() != null) {
      sendToChar(ch, "There's a private conversation going on in that room.\r\n");
    } else if (game.world[location].isFlagged(RoomFlag.HOUSE)
        && !House.houseCanEnter(ch, GET_ROOM_VNUM(location))) {
      sendToChar(ch, "That's private property -- no trespassing!\r\n");
    } else {
      return (location);
    }

    return (NOWHERE);
  }

  public static void doAt(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder command = new StringBuilder();
    StringBuilder buf = new StringBuilder();
    int location;
    int originalLoc;

    halfChop(argument, buf, command);
    if (buf.length() == 0) {
      sendToChar(ch, "You must supply a room number or a name.\r\n");
      return;
    }

    if (command.length() == 0) {
      sendToChar(ch, "What do you want to do there?\r\n");
      return;
    }

    if ((location = findTargetRoom(ch, buf.toString())) == NOWHERE) {
      return;
    }

    /* a location has been found. */
    originalLoc = ch.getInRoom();
    charFromRoom(ch);
    charToRoom(ch, location);
    commandInterpreter(ch, command.toString());

    /* check if the char is still there */
    if (ch.getInRoom() == location) {
      charFromRoom(ch);
      charToRoom(ch, originalLoc);
    }
  }

  public static void doGoto(CharData ch, String argument, Command cmd, int subcmd) {
    String buf;
    int location;

    if ((location = findTargetRoom(ch, argument)) == NOWHERE) {
      return;
    }

    buf =
        strlcpyCopy(
            Printf.format(
                "$n %s",
                ch.getPoofout() != null ? ch.getPoofout() : "disappears in a puff of smoke."),
            MAX_STRING_LENGTH);
    act(buf, true, ch, null, null, TO_ROOM);

    charFromRoom(ch);
    charToRoom(ch, location);

    buf =
        strlcpyCopy(
            Printf.format(
                "$n %s",
                ch.getPoofin() != null ? ch.getPoofin() : "appears with an ear-splitting bang."),
            MAX_STRING_LENGTH);
    act(buf, true, ch, null, null, TO_ROOM);

    ActInformative.lookAtRoom(ch, false);
  }

  public static void doTrans(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    DescriptorData i;
    CharData victim;

    oneArgument(argument, buf);
    if (buf.length() == 0) {
      sendToChar(ch, "Whom do you wish to transfer?\r\n");
    } else if (strCmp("all", buf.toString()) != 0) {
      if ((victim = getCharVis(ch, buf.toString(), null, FIND_CHAR_WORLD)) == null) {
        sendToChar(ch, "%s", NOPERSON);
      } else if (victim == ch) {
        sendToChar(ch, "That doesn't make much sense, does it?\r\n");
      } else {
        if ((ch.getLevel() < victim.getLevel()) && !victim.isNpc()) {
          sendToChar(ch, "Go transfer someone your own size.\r\n");
          return;
        }
        act("$n disappears in a mushroom cloud.", false, victim, null, null, TO_ROOM);
        charFromRoom(victim);
        charToRoom(victim, ch.getInRoom());
        act("$n arrives from a puff of smoke.", false, victim, null, null, TO_ROOM);
        act("$n has transferred you!", false, ch, null, victim, TO_VICT);
        ActInformative.lookAtRoom(victim, false);
      }
    } else {
      /* Trans All */
      if (ch.getLevel() < LVL_GRGOD) {
        sendToChar(ch, "I think not.\r\n");
        return;
      }

      for (i = game.descriptorList; i != null; i = i.getNext()) {
        if (i.getState() == ConnectionState.PLAYING
            && i.getCharacter() != null
            && i.getCharacter() != ch) {
          victim = i.getCharacter();
          if (victim.getLevel() >= ch.getLevel()) {
            continue;
          }
          act("$n disappears in a mushroom cloud.", false, victim, null, null, TO_ROOM);
          charFromRoom(victim);
          charToRoom(victim, ch.getInRoom());
          act("$n arrives from a puff of smoke.", false, victim, null, null, TO_ROOM);
          act("$n has transferred you!", false, ch, null, victim, TO_VICT);
          ActInformative.lookAtRoom(victim, false);
        }
      }
      sendToChar(ch, "%s", OK);
    }
  }

  public static void doTeleport(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();
    CharData victim;
    int target;

    twoArguments(argument, buf, buf2);

    if (buf.length() == 0) {
      sendToChar(ch, "Whom do you wish to teleport?\r\n");
    } else if ((victim = getCharVis(ch, buf.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "%s", NOPERSON);
    } else if (victim == ch) {
      sendToChar(ch, "Use 'goto' to teleport yourself.\r\n");
    } else if (victim.getLevel() >= ch.getLevel()) {
      sendToChar(ch, "Maybe you shouldn't do that.\r\n");
    } else if (buf2.length() == 0) {
      sendToChar(ch, "Where do you wish to send this person?\r\n");
    } else if ((target = findTargetRoom(ch, buf2.toString())) != NOWHERE) {
      sendToChar(ch, "%s", OK);
      act("$n disappears in a puff of smoke.", false, victim, null, null, TO_ROOM);
      charFromRoom(victim);
      charToRoom(victim, target);
      act("$n arrives from a puff of smoke.", false, victim, null, null, TO_ROOM);
      act("$n has teleported you!", false, ch, null, victim, TO_VICT);
      ActInformative.lookAtRoom(victim, false);
    }
  }

  public static void doVnum(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();

    halfChop(argument, buf, buf2);

    if (buf.length() == 0
        || buf2.length() == 0
        || (!isAbbrev(buf.toString(), "mob") && !isAbbrev(buf.toString(), "obj"))) {
      sendToChar(ch, "Usage: vnum { obj | mob } <name>\r\n");
      return;
    }
    if (isAbbrev(buf.toString(), "mob")) {
      if (vnumMobile(buf2.toString(), ch) == 0) {
        sendToChar(ch, "No mobiles by that name.\r\n");
      }
    }

    if (isAbbrev(buf.toString(), "obj")) {
      if (vnumObject(buf2.toString(), ch) == 0) {
        sendToChar(ch, "No objects by that name.\r\n");
      }
    }
  }

  public static void doStatRoom(CharData ch) {
    StringBuilder buf2 = new StringBuilder();
    ExtraDescrData desc;
    RoomData rm = game.world[ch.getInRoom()];
    int found;
    int column;
    ObjData j;
    CharData k;

    sendToChar(ch, "Room name: %s%s%s\r\n", CCCYN(ch, cNRM), rm.getName(), CCNRM(ch, cNRM));

    sprinttype(rm.getSectorType().value(), SectorType.NAMES, buf2, MAX_STRING_LENGTH);
    sendToChar(
        ch,
        "Zone: [%3d], VNum: [%s%5d%s], RNum: [%5d], Type: %s\r\n",
        game.zoneTable[rm.getZone()].number,
        CCGRN(ch, cNRM),
        rm.getNumber(),
        CCNRM(ch, cNRM),
        ch.getInRoom(),
        buf2);

    sprintbit(rm.flags().bits(), RoomFlag.NAMES, buf2, MAX_STRING_LENGTH);
    sendToChar(ch, "SpecProc: %s, Flags: %s\r\n", rm.getFunc() == null ? "None" : "Exists", buf2);

    sendToChar(
        ch,
        "Description:\r\n%s",
        rm.getDescription() != null ? rm.getDescription() : "  None.\r\n");

    if (rm.getExDescription() != null) {
      sendToChar(ch, "Extra descs:%s", CCCYN(ch, cNRM));
      for (desc = rm.getExDescription(); desc != null; desc = desc.getNext()) {
        sendToChar(ch, " %s", desc.getKeyword());
      }
      sendToChar(ch, "%s\r\n", CCNRM(ch, cNRM));
    }

    sendToChar(ch, "Chars present:%s", CCYEL(ch, cNRM));
    column = 14; /* ^^^ strlen ^^^ */
    for (found = 0, k = rm.getPeople(); k != null; k = k.getNextInRoom()) {
      if (!ch.canSee(k)) {
        continue;
      }

      column +=
          sendToChar(
              ch,
              "%s %s(%s)",
              found++ != 0 ? "," : "",
              k.getName(),
              !k.isNpc() ? "PC" : (!k.isMob() ? "NPC" : "MOB"));
      if (column >= 62) {
        sendToChar(ch, "%s\r\n", k.getNextInRoom() != null ? "," : "");
        found = 0;
        column = 0;
      }
    }
    sendToChar(ch, "%s", CCNRM(ch, cNRM));

    if (rm.getContents() != null) {
      sendToChar(ch, "Contents:%s", CCGRN(ch, cNRM));
      column = 9; /* ^^^ strlen ^^^ */

      for (found = 0, j = rm.getContents(); j != null; j = j.getNextContent()) {
        if (!ch.canSeeObj(j)) {
          continue;
        }

        column += sendToChar(ch, "%s %s", found++ != 0 ? "," : "", j.getShortDescription());
        if (column >= 62) {
          sendToChar(ch, "%s\r\n", j.getNextContent() != null ? "," : "");
          found = 0;
          column = 0;
        }
      }
      sendToChar(ch, "%s", CCNRM(ch, cNRM));
    }

    for (Direction dir : Direction.values()) {
      String buf1;
      RoomDirectionData exit = rm.exit(dir);

      if (exit == null) {
        continue;
      }

      if (exit.getToRoom() == NOWHERE) {
        buf1 = strlcpyCopy(Printf.format(" %sNONE%s", CCCYN(ch, cNRM), CCNRM(ch, cNRM)), 128);
      } else {
        buf1 =
            strlcpyCopy(
                Printf.format(
                    "%s%5d%s", CCCYN(ch, cNRM), GET_ROOM_VNUM(exit.getToRoom()), CCNRM(ch, cNRM)),
                128);
      }

      sprintbit(exit.flags().bits(), ExitFlag.NAMES, buf2, MAX_STRING_LENGTH);

      sendToChar(
          ch,
          "Exit %s%-5s%s:  To: [%s], Key: [%5d], Keywrd: %s, Type: %s\r\n%s",
          CCCYN(ch, cNRM),
          dir.displayName(),
          CCNRM(ch, cNRM),
          buf1,
          exit.getKey(),
          exit.getKeyword() != null ? exit.getKeyword() : "None",
          buf2,
          exit.getGeneralDescription() != null
              ? exit.getGeneralDescription()
              : "  No exit description.\r\n");
    }
  }

  public static void doStatObject(CharData ch, ObjData j) {
    int i;
    int found;
    int vnum;
    ObjData j2;
    ExtraDescrData desc;
    StringBuilder buf = new StringBuilder();

    vnum = j.getVnum();
    sendToChar(
        ch,
        "Name: '%s%s%s', Aliases: %s\r\n",
        CCYEL(ch, cNRM),
        j.getShortDescription() != null ? j.getShortDescription() : "<None>",
        CCNRM(ch, cNRM),
        j.getName());

    sprinttype(j.getType().value(), ItemType.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(
        ch,
        "VNum: [%s%5d%s], RNum: [%5d], Type: %s, SpecProc: %s\r\n",
        CCGRN(ch, cNRM),
        vnum,
        CCNRM(ch, cNRM),
        j.getRnum(),
        buf,
        j.getSpec() != null ? "Exists" : "None");

    if (j.getExDescription() != null) {
      sendToChar(ch, "Extra descs:%s", CCCYN(ch, cNRM));
      for (desc = j.getExDescription(); desc != null; desc = desc.getNext()) {
        sendToChar(ch, " %s", desc.getKeyword());
      }
      sendToChar(ch, "%s\r\n", CCNRM(ch, cNRM));
    }

    sprintbit(j.wearFlags().bits(), ObjWearFlag.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(ch, "Can be worn on: %s\r\n", buf);

    sprintbit(j.affectFlags().bits(), AffectFlag.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(ch, "Set char bits : %s\r\n", buf);

    sprintbit(j.extraFlags().bits(), ObjExtraFlag.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(ch, "Extra flags   : %s\r\n", buf);

    sendToChar(
        ch,
        "Weight: %d, Value: %d, Cost/day: %d, Timer: %d\r\n",
        j.getWeight(),
        j.getCost(),
        j.getRent(),
        j.getTimer());

    sendToChar(
        ch,
        "In room: %d (%s), ",
        GET_ROOM_VNUM(j.getInRoom()),
        j.getInRoom() == NOWHERE ? "Nowhere" : game.world[j.getInRoom()].getName());

    /*
     * NOTE: In order to make it this far, we must already be able to see the
     *       character holding the object. Therefore, we do not need CAN_SEE().
     */
    sendToChar(
        ch, "In object: %s, ", j.getInObj() != null ? j.getInObj().getShortDescription() : "None");
    sendToChar(
        ch, "Carried by: %s, ", j.getCarriedBy() != null ? j.getCarriedBy().getName() : "Nobody");
    sendToChar(ch, "Worn by: %s\r\n", j.getWornBy() != null ? j.getWornBy().getName() : "Nobody");

    switch (j.getType()) {
      case LIGHT:
        if (j.getVal(2) == -1) {
          sendToChar(ch, "Hours left: Infinite\r\n");
        } else {
          sendToChar(ch, "Hours left: [%d]\r\n", j.getVal(2));
        }
        break;
      case SCROLL:
      case POTION:
        sendToChar(
            ch,
            "Spells: (Level %d) %s, %s, %s\r\n",
            j.getVal(0),
            SpellParser.skillName(j.getVal(1)),
            SpellParser.skillName(j.getVal(2)),
            SpellParser.skillName(j.getVal(3)));
        break;
      case WAND:
      case STAFF:
        sendToChar(
            ch,
            "Spell: %s at level %d, %d (of %d) charges remaining\r\n",
            SpellParser.skillName(j.getVal(3)),
            j.getVal(0),
            j.getVal(2),
            j.getVal(1));
        break;
      case WEAPON:
        sendToChar(ch, "Todam: %dd%d, Message type: %d\r\n", j.getVal(1), j.getVal(2), j.getVal(3));
        break;
      case ARMOR:
        sendToChar(ch, "AC-apply: [%d]\r\n", j.getVal(0));
        break;
      case TRAP:
        sendToChar(ch, "Spell: %d, - Hitpoints: %d\r\n", j.getVal(0), j.getVal(1));
        break;
      case CONTAINER:
        sprintbit(j.containerFlags().bits(), ContainerFlag.NAMES, buf, MAX_STRING_LENGTH);
        sendToChar(
            ch,
            "Weight capacity: %d, Lock Type: %s, Key Num: %d, Corpse: %s\r\n",
            j.getVal(0),
            buf,
            j.getVal(2),
            YESNO(j.getVal(3)));
        break;
      case DRINKCON:
      case FOUNTAIN:
        sprinttype(j.getVal(2), Liquid.NAMES, buf, MAX_STRING_LENGTH);
        sendToChar(
            ch,
            "Capacity: %d, Contains: %d, Poisoned: %s, Liquid: %s\r\n",
            j.getVal(0),
            j.getVal(1),
            YESNO(j.getVal(3)),
            buf);
        break;
      case NOTE:
        sendToChar(ch, "Tongue: %d\r\n", j.getVal(0));
        break;
      case KEY:
        /* Nothing */
        break;
      case FOOD:
        sendToChar(ch, "Makes full: %d, Poisoned: %s\r\n", j.getVal(0), YESNO(j.getVal(3)));
        break;
      case MONEY:
        sendToChar(ch, "Coins: %d\r\n", j.getVal(0));
        break;
      default:
        sendToChar(
            ch,
            "Values 0-3: [%d] [%d] [%d] [%d]\r\n",
            j.getVal(0),
            j.getVal(1),
            j.getVal(2),
            j.getVal(3));
        break;
    }

    /*
     * I deleted the "equipment status" code from here because it seemed
     * more or less useless and just takes up valuable screen space.
     */

    if (j.getContains() != null) {
      int column;

      sendToChar(ch, "\r\nContents:%s", CCGRN(ch, cNRM));
      column = 9; /* ^^^ strlen ^^^ */

      for (found = 0, j2 = j.getContains(); j2 != null; j2 = j2.getNextContent()) {
        column += sendToChar(ch, "%s %s", found++ != 0 ? "," : "", j2.getShortDescription());
        if (column >= 62) {
          sendToChar(ch, "%s\r\n", j2.getNextContent() != null ? "," : "");
          found = 0;
          column = 0;
        }
      }
      sendToChar(ch, "%s", CCNRM(ch, cNRM));
    }

    found = 0;
    sendToChar(ch, "Affections:");
    for (i = 0; i < MAX_OBJ_AFFECT; i++) {
      if (j.getAffected(i).getModifier() != 0) {
        sprinttype(j.getAffected(i).getLocation().value(), ApplyType.NAMES, buf, MAX_STRING_LENGTH);
        sendToChar(
            ch, "%s %+d to %s", found++ != 0 ? "," : "", j.getAffected(i).getModifier(), buf);
      }
    }
    if (found == 0) {
      sendToChar(ch, " None");
    }

    sendToChar(ch, "\r\n");
  }

  public static void doStatCharacter(CharData ch, CharData k) {
    StringBuilder buf = new StringBuilder();
    int i;
    int i2;
    int column;
    int found = 0;
    ObjData j;
    FollowType fol;
    AffectedType aff;

    sprinttype(k.getSex().value(), Sex.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(
        ch,
        "%s %s '%s'  IDNum: [%5d], In room [%5d]\r\n",
        buf,
        (!k.isNpc() ? "PC" : (!k.isMob() ? "NPC" : "MOB")),
        k.getName(),
        k.getIdnum(),
        GET_ROOM_VNUM(k.getInRoom()));

    if (k.isMob()) {
      sendToChar(
          ch,
          "Alias: %s, VNum: [%5d], RNum: [%5d]\r\n",
          k.getPcName(),
          k.getMobVnum(),
          k.getMobRnum());
    }

    sendToChar(ch, "Title: %s\r\n", k.getTitle() != null ? k.getTitle() : "<None>");

    sendToChar(
        ch,
        "L-Des: %s",
        k.getPlayer().getLongDescr() != null ? k.getPlayer().getLongDescr() : "<None>\r\n");

    sprinttype(
        k.getCharClass().value(),
        k.isNpc() ? npcClassTypes : PlayerClass.pcClassTypes,
        buf,
        MAX_STRING_LENGTH);
    sendToChar(
        ch,
        "%sClass: %s, Lev: [%s%2d%s], XP: [%s%7d%s], Align: [%4d]\r\n",
        k.isNpc() ? "Monster " : "",
        buf,
        CCYEL(ch, cNRM),
        k.getLevel(),
        CCNRM(ch, cNRM),
        CCYEL(ch, cNRM),
        k.getExp(),
        CCNRM(ch, cNRM),
        k.getAlignment());

    if (!k.isNpc()) {
      String buf1;
      String buf2;

      buf1 = strlcpyCopy(asctime(k.getPlayer().getTime().getBirth()), 64);
      buf2 = strlcpyCopy(asctime(k.getPlayer().getTime().getLogon()), 64);
      buf1 = buf1.substring(0, 10);
      buf2 = buf2.substring(0, 10);

      sendToChar(
          ch,
          "Created: [%s], Last Logon: [%s], Played [%dh %dm], Age [%d]\r\n",
          buf1,
          buf2,
          k.getPlayer().getTime().getPlayed() / 3600,
          ((k.getPlayer().getTime().getPlayed() % 3600) / 60),
          age(k).getYear());

      sendToChar(
          ch,
          "Hometown: [%d], Speaks: [%d/%d/%d], (STL[%d]/per[%d]/NSTL[%d])\r\n",
          k.getHome(),
          k.getTalk(0) ? 1 : 0,
          k.getTalk(1) ? 1 : 0,
          k.getTalk(2) ? 1 : 0,
          k.getPractices(),
          intApp[k.getInt()].learn,
          wisApp[k.getWis()].bonus);
    }
    sendToChar(
        ch,
        "Str: [%s%d/%d%s]  Int: [%s%d%s]  Wis: [%s%d%s]  "
            + "Dex: [%s%d%s]  Con: [%s%d%s]  Cha: [%s%d%s]\r\n",
        CCCYN(ch, cNRM),
        k.getStr(),
        k.getAdd(),
        CCNRM(ch, cNRM),
        CCCYN(ch, cNRM),
        k.getInt(),
        CCNRM(ch, cNRM),
        CCCYN(ch, cNRM),
        k.getWis(),
        CCNRM(ch, cNRM),
        CCCYN(ch, cNRM),
        k.getDex(),
        CCNRM(ch, cNRM),
        CCCYN(ch, cNRM),
        k.getCon(),
        CCNRM(ch, cNRM),
        CCCYN(ch, cNRM),
        k.getCha(),
        CCNRM(ch, cNRM));

    sendToChar(
        ch,
        "Hit p.:[%s%d/%d+%d%s]  Mana p.:[%s%d/%d+%d%s]  Move p.:[%s%d/%d+%d%s]\r\n",
        CCGRN(ch, cNRM),
        k.getHit(),
        k.getMaxHit(),
        Limits.hitGain(k),
        CCNRM(ch, cNRM),
        CCGRN(ch, cNRM),
        k.getMana(),
        k.getMaxMana(),
        Limits.manaGain(k),
        CCNRM(ch, cNRM),
        CCGRN(ch, cNRM),
        k.getMove(),
        k.getMaxMove(),
        Limits.moveGain(k),
        CCNRM(ch, cNRM));

    sendToChar(
        ch,
        "Coins: [%9d], Bank: [%9d] (Total: %d)\r\n",
        k.getGold(),
        k.getBankGold(),
        k.getGold() + k.getBankGold());

    sendToChar(
        ch,
        "AC: [%d%+d/10], Hitroll: [%2d], Damroll: [%2d], Saving throws: [%d/%d/%d/%d/%d]\r\n",
        k.getAc(),
        dexApp[k.getDex()].defensive,
        k.getHitroll(),
        k.getDamroll(),
        k.getSave(0),
        k.getSave(1),
        k.getSave(2),
        k.getSave(3),
        k.getSave(4));

    sprinttype(k.getPos().value(), Position.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(
        ch,
        "Pos: %s, Fighting: %s",
        buf,
        k.getFighting() != null ? (k.getFighting()).getName() : "Nobody");

    if (k.isNpc()) {
      sendToChar(
          ch,
          ", Attack type: %s",
          Fight.attackHitText[k.getMobSpecials().getAttackType()].singular);
    }

    if (k.getDesc() != null) {
      sprinttype(k.getDesc().getState().value(), ConnectionState.NAMES, buf, MAX_STRING_LENGTH);
      sendToChar(ch, ", Connected: %s", buf);
    }

    if (k.isNpc()) {
      sprinttype(k.getDefaultPos().value(), Position.NAMES, buf, MAX_STRING_LENGTH);
      sendToChar(ch, ", Default position: %s\r\n", buf);
      sprintbit(k.mobFlags().bits(), MobFlag.NAMES, buf, MAX_STRING_LENGTH);
      sendToChar(ch, "NPC flags: %s%s%s\r\n", CCCYN(ch, cNRM), buf, CCNRM(ch, cNRM));
    } else {
      sendToChar(ch, ", Idle Timer (in tics) [%d]\r\n", k.getCharSpecials().getTimer());

      sprintbit(k.playerFlags().bits(), PlayerFlag.NAMES, buf, MAX_STRING_LENGTH);
      sendToChar(ch, "PLR: %s%s%s\r\n", CCCYN(ch, cNRM), buf, CCNRM(ch, cNRM));

      sprintbit(k.prefFlags().bits(), PrefFlag.NAMES, buf, MAX_STRING_LENGTH);
      sendToChar(ch, "PRF: %s%s%s\r\n", CCGRN(ch, cNRM), buf, CCNRM(ch, cNRM));
    }

    if (k.isMob()) {
      sendToChar(
          ch,
          "Mob Spec-Proc: %s, NPC Bare Hand Dam: %dd%d\r\n",
          (game.mobIndex[k.getMobRnum()].getFunc() != null ? "Exists" : "None"),
          k.getMobSpecials().getDamnodice(),
          k.getMobSpecials().getDamsizedice());
    }

    for (i = 0, j = k.getCarrying(); j != null; j = j.getNextContent(), i++) {}
    sendToChar(
        ch,
        "Carried: weight: %d, items: %d; Items in: inventory: %d, ",
        k.getCarryWeight(),
        k.getCarryItems(),
        i);

    for (i = 0, i2 = 0; i < NUM_WEARS; i++) {
      if (k.getEq(i) != null) {
        i2++;
      }
    }
    sendToChar(ch, "eq: %d\r\n", i2);

    if (!k.isNpc()) {
      sendToChar(
          ch,
          "Hunger: %d, Thirst: %d, Drunk: %d\r\n",
          k.getCond(FULL),
          k.getCond(THIRST),
          k.getCond(DRUNK));
    }

    column =
        sendToChar(
            ch,
            "Master is: %s, Followers are:",
            k.getMaster() != null ? k.getMaster().getName() : "<none>");
    if (k.getFollowers() == null) {
      sendToChar(ch, " <none>\r\n");
    } else {
      for (fol = k.getFollowers(); fol != null; fol = fol.getNext()) {
        column += sendToChar(ch, "%s %s", found++ != 0 ? "," : "", fol.getFollower().pers(ch));
        if (column >= 62) {
          sendToChar(ch, "%s\r\n", fol.getNext() != null ? "," : "");
          found = 0;
          column = 0;
        }
      }
      if (column != 0) {
        sendToChar(ch, "\r\n");
      }
    }

    /* Showing the bitvector */
    sprintbit(k.affectFlags().bits(), AffectFlag.NAMES, buf, MAX_STRING_LENGTH);
    sendToChar(ch, "AFF: %s%s%s\r\n", CCYEL(ch, cNRM), buf, CCNRM(ch, cNRM));

    /* Routine to show what spells a char is affected by */
    if (k.getAffected() != null) {
      for (aff = k.getAffected(); aff != null; aff = aff.getNext()) {
        sendToChar(
            ch,
            "SPL: (%3dhr) %s%-21s%s ",
            aff.getDuration() + 1,
            CCCYN(ch, cNRM),
            SpellParser.skillName(aff.getType()),
            CCNRM(ch, cNRM));

        if (aff.getModifier() != 0) {
          sendToChar(
              ch, "%+d to %s", aff.getModifier(), ApplyType.NAMES[aff.getLocation().value()]);
        }

        if (!aff.flags().isEmpty()) {
          if (aff.getModifier() != 0) {
            sendToChar(ch, ", ");
          }

          sprintbit(aff.flags().bits(), AffectFlag.NAMES, buf, MAX_STRING_LENGTH);
          sendToChar(ch, "sets %s", buf);
        }
        sendToChar(ch, "\r\n");
      }
    }
  }

  public static void doStat(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf1 = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();
    CharData victim;
    ObjData object;
    CharFileU tmpStore = new CharFileU();

    halfChop(argument, buf1, buf2);

    if (buf1.length() == 0) {
      sendToChar(ch, "Stats on who or what?\r\n");
      return;
    } else if (isAbbrev(buf1.toString(), "room")) {
      doStatRoom(ch);
    } else if (isAbbrev(buf1.toString(), "mob")) {
      if (buf2.length() == 0) {
        sendToChar(ch, "Stats on which mobile?\r\n");
      } else {
        if ((victim = getCharVis(ch, buf2.toString(), null, FIND_CHAR_WORLD)) != null) {
          doStatCharacter(ch, victim);
        } else {
          sendToChar(ch, "No such mobile around.\r\n");
        }
      }
    } else if (isAbbrev(buf1.toString(), "player")) {
      if (buf2.length() == 0) {
        sendToChar(ch, "Stats on which player?\r\n");
      } else {
        if ((victim = getPlayerVis(ch, buf2.toString(), null, FIND_CHAR_WORLD)) != null) {
          doStatCharacter(ch, victim);
        } else {
          sendToChar(ch, "No such player around.\r\n");
        }
      }
    } else if (isAbbrev(buf1.toString(), "file")) {
      if (buf2.length() == 0) {
        sendToChar(ch, "Stats on which player?\r\n");
      } else if ((victim = getPlayerVis(ch, buf2.toString(), null, FIND_CHAR_WORLD)) != null) {
        doStatCharacter(ch, victim);
      } else {
        victim = new CharData();
        clearChar(victim);
        if (loadChar(buf2.toString(), tmpStore) >= 0) {
          storeToChar(tmpStore, victim);
          victim.getPlayer().getTime().setLogon(tmpStore.getLastLogon());
          charToRoom(victim, 0);
          if (victim.getLevel() > ch.getLevel()) {
            sendToChar(ch, "Sorry, you can't do that.\r\n");
          } else {
            doStatCharacter(ch, victim);
          }
          extractCharFinal(victim);
        } else {
          sendToChar(ch, "There is no such player.\r\n");
        }
      }
    } else if (isAbbrev(buf1.toString(), "object")) {
      if (buf2.length() == 0) {
        sendToChar(ch, "Stats on which object?\r\n");
      } else {
        if ((object = getObjVis(ch, buf2.toString(), null)) != null) {
          doStatObject(ch, object);
        } else {
          sendToChar(ch, "No such object around.\r\n");
        }
      }
    } else {
      final String[] name = {buf1.toString()};
      StrRef nameref = StrRef.of(() -> name[0], v -> name[0] = v);
      IntRef number = new IntRef(getNumber(nameref));

      if ((object = getObjInEquipVis(ch, name[0], number, ch.getEquipment())) != null) {
        doStatObject(ch, object);
      } else if ((object = getObjInListVis(ch, name[0], number, ch.getCarrying())) != null) {
        doStatObject(ch, object);
      } else if ((victim = getCharVis(ch, name[0], number, FIND_CHAR_ROOM)) != null) {
        doStatCharacter(ch, victim);
      } else if ((object =
              getObjInListVis(ch, name[0], number, game.world[ch.getInRoom()].getContents()))
          != null) {
        doStatObject(ch, object);
      } else if ((victim = getCharVis(ch, name[0], number, FIND_CHAR_WORLD)) != null) {
        doStatCharacter(ch, victim);
      } else if ((object = getObjVis(ch, name[0], number)) != null) {
        doStatObject(ch, object);
      } else {
        sendToChar(ch, "Nothing around by that name.\r\n");
      }
    }
  }

  public static void doShutdown(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();

    if (subcmd != SCMD_SHUTDOWN) {
      sendToChar(ch, "If you want to shut something down, say so!\r\n");
      return;
    }
    oneArgument(argument, arg);

    if (arg.length() == 0) {
      log("(GC) Shutdown by %s.", ch.getName());
      Comm.sendToAll("Shutting down.\r\n");
      game.circleShutdown = 1;
    } else if (strCmp(arg.toString(), "reboot") == 0) {
      log("(GC) Reboot by %s.", ch.getName());
      Comm.sendToAll("Rebooting.. come back in a minute or two.\r\n");
      touch(FASTBOOT_FILE);
      game.circleShutdown = game.circleReboot = 1;
    } else if (strCmp(arg.toString(), "die") == 0) {
      log("(GC) Shutdown by %s.", ch.getName());
      Comm.sendToAll("Shutting down for maintenance.\r\n");
      touch(KILLSCRIPT_FILE);
      game.circleShutdown = 1;
    } else if (strCmp(arg.toString(), "pause") == 0) {
      log("(GC) Shutdown by %s.", ch.getName());
      Comm.sendToAll("Shutting down for maintenance.\r\n");
      touch(PAUSE_FILE);
      game.circleShutdown = 1;
    } else {
      sendToChar(ch, "Unknown shutdown option.\r\n");
    }
  }

  public static void stopSnooping(CharData ch) {
    if (ch.getDesc().getSnooping() == null) {
      sendToChar(ch, "You aren't snooping anyone.\r\n");
    } else {
      sendToChar(ch, "You stop snooping.\r\n");
      ch.getDesc().getSnooping().setSnoopBy(null);
      ch.getDesc().setSnooping(null);
    }
  }

  public static void doSnoop(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData victim;
    CharData tch;

    if (ch.getDesc() == null) {
      return;
    }

    oneArgument(argument, arg);

    if (arg.length() == 0) {
      stopSnooping(ch);
    } else if ((victim = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "No such person around.\r\n");
    } else if (victim.getDesc() == null) {
      sendToChar(ch, "There's no link.. nothing to snoop.\r\n");
    } else if (victim == ch) {
      stopSnooping(ch);
    } else if (victim.getDesc().getSnoopBy() != null) {
      sendToChar(ch, "Busy already. \r\n");
    } else if (victim.getDesc().getSnooping() == ch.getDesc()) {
      sendToChar(ch, "Don't be stupid.\r\n");
    } else {
      if (victim.getDesc().getOriginal() != null) {
        tch = victim.getDesc().getOriginal();
      } else {
        tch = victim;
      }

      if (tch.getLevel() >= ch.getLevel()) {
        sendToChar(ch, "You can't.\r\n");
        return;
      }
      sendToChar(ch, "%s", OK);

      if (ch.getDesc().getSnooping() != null) {
        ch.getDesc().getSnooping().setSnoopBy(null);
      }

      ch.getDesc().setSnooping(victim.getDesc());
      victim.getDesc().setSnoopBy(ch.getDesc());
    }
  }

  public static void doSwitch(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData victim;

    oneArgument(argument, arg);

    if (ch.getDesc().getOriginal() != null) {
      sendToChar(ch, "You're already switched.\r\n");
    } else if (arg.length() == 0) {
      sendToChar(ch, "Switch with who?\r\n");
    } else if ((victim = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "No such character.\r\n");
    } else if (ch == victim) {
      sendToChar(ch, "Hee hee... we are jolly funny today, eh?\r\n");
    } else if (victim.getDesc() != null) {
      sendToChar(ch, "You can't do that, the body is already in use!\r\n");
    } else if ((ch.getLevel() < LVL_IMPL) && !victim.isNpc()) {
      sendToChar(ch, "You aren't holy enough to use a mortal's body.\r\n");
    } else if (ch.getLevel() < LVL_GRGOD
        && game.world[victim.getInRoom()].isFlagged(RoomFlag.GODROOM)) {
      sendToChar(ch, "You are not godly enough to use that room!\r\n");
    } else if (ch.getLevel() < LVL_GRGOD
        && game.world[victim.getInRoom()].isFlagged(RoomFlag.HOUSE)
        && !House.houseCanEnter(ch, GET_ROOM_VNUM(victim.getInRoom()))) {
      sendToChar(ch, "That's private property -- no trespassing!\r\n");
    } else {
      sendToChar(ch, "%s", OK);

      ch.getDesc().setCharacter(victim);
      ch.getDesc().setOriginal(ch);

      victim.setDesc(ch.getDesc());
      ch.setDesc(null);
    }
  }

  public static void doReturn(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.getDesc() != null && ch.getDesc().getOriginal() != null) {
      sendToChar(ch, "You return to your original body.\r\n");

      /*
       * If someone switched into your original body, disconnect them.
       *   - JE 2/22/95
       *
       * Zmey: here we put someone switched in our body to disconnect state
       * but we must also NULL his pointer to our character, otherwise
       * close_socket() will damage our character's pointer to our descriptor
       * (which is assigned below in this function). 12/17/99
       */
      if (ch.getDesc().getOriginal().getDesc() != null) {
        ch.getDesc().getOriginal().getDesc().setCharacter(null);
        ch.getDesc().getOriginal().getDesc().setState(ConnectionState.DISCONNECT);
      }

      /* Now our descriptor points to our original body. */
      ch.getDesc().setCharacter(ch.getDesc().getOriginal());
      ch.getDesc().setOriginal(null);

      /* And our body's pointer to descriptor now points to our descriptor. */
      ch.getDesc().getCharacter().setDesc(ch.getDesc());
      ch.setDesc(null);
    }
  }

  public static void doLoad(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();

    twoArguments(argument, buf, buf2);

    if (buf.length() == 0 || buf2.length() == 0 || !isdigit(buf2.charAt(0))) {
      sendToChar(ch, "Usage: load { obj | mob } <number>\r\n");
      return;
    }
    if (!isNumber(buf2.toString())) {
      sendToChar(ch, "That is not a number.\r\n");
      return;
    }

    if (isAbbrev(buf.toString(), "mob")) {
      CharData mob;
      int rNum;

      if ((rNum = realMobile(atoi(buf2.toString()))) == NOBODY) {
        sendToChar(ch, "There is no monster with that number.\r\n");
        return;
      }
      mob = readMobile(rNum, REAL);
      charToRoom(mob, ch.getInRoom());

      act("$n makes a quaint, magical gesture with one hand.", true, ch, null, null, TO_ROOM);
      act("$n has created $N!", false, ch, null, mob, TO_ROOM);
      act("You create $N.", false, ch, null, mob, TO_CHAR);
    } else if (isAbbrev(buf.toString(), "obj")) {
      ObjData obj;
      int rNum;

      if ((rNum = realObject(atoi(buf2.toString()))) == NOTHING) {
        sendToChar(ch, "There is no object with that number.\r\n");
        return;
      }
      obj = readObject(rNum, REAL);
      if (loadIntoInventory) {
        objToChar(obj, ch);
      } else {
        objToRoom(obj, ch.getInRoom());
      }
      act("$n makes a strange magical gesture.", true, ch, null, null, TO_ROOM);
      act("$n has created $p!", false, ch, obj, null, TO_ROOM);
      act("You create $p.", false, ch, obj, null, TO_CHAR);
    } else {
      sendToChar(ch, "That'll have to be either 'obj' or 'mob'.\r\n");
    }
  }

  public static void doVstat(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();

    twoArguments(argument, buf, buf2);

    if (buf.length() == 0 || buf2.length() == 0 || !isdigit(buf2.charAt(0))) {
      sendToChar(ch, "Usage: vstat { obj | mob } <number>\r\n");
      return;
    }
    if (!isNumber(buf2.toString())) {
      sendToChar(ch, "That's not a valid number.\r\n");
      return;
    }

    if (isAbbrev(buf.toString(), "mob")) {
      CharData mob;
      int rNum;

      if ((rNum = realMobile(atoi(buf2.toString()))) == NOBODY) {
        sendToChar(ch, "There is no monster with that number.\r\n");
        return;
      }
      mob = readMobile(rNum, REAL);
      charToRoom(mob, 0);
      doStatCharacter(ch, mob);
      extractChar(mob);
    } else if (isAbbrev(buf.toString(), "obj")) {
      ObjData obj;
      int rNum;

      if ((rNum = realObject(atoi(buf2.toString()))) == NOTHING) {
        sendToChar(ch, "There is no object with that number.\r\n");
        return;
      }
      obj = readObject(rNum, REAL);
      doStatObject(ch, obj);
      extractObj(obj);
    } else {
      sendToChar(ch, "That'll have to be either 'obj' or 'mob'.\r\n");
    }
  }

  /* clean a room of all mobiles and objects */
  public static void doPurge(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData vict;
    ObjData obj;

    oneArgument(argument, buf);

    /* argument supplied. destroy single object or char */
    if (buf.length() != 0) {
      if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) != null) {
        if (!vict.isNpc() && (ch.getLevel() <= vict.getLevel())) {
          sendToChar(ch, "Fuuuuuuuuu!\r\n");
          return;
        }
        act("$n disintegrates $N.", false, ch, null, vict, TO_NOTVICT);

        if (!vict.isNpc()) {
          mudlog(
              BRF,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) %s has purged %s.",
              ch.getName(),
              vict.getName());
          if (vict.getDesc() != null) {
            vict.getDesc().setState(ConnectionState.CLOSE);
            vict.getDesc().setCharacter(null);
            vict.setDesc(null);
          }
        }
        extractChar(vict);
      } else if ((obj =
              getObjInListVis(ch, buf.toString(), null, game.world[ch.getInRoom()].getContents()))
          != null) {
        act("$n destroys $p.", false, ch, obj, null, TO_ROOM);
        extractObj(obj);
      } else {
        sendToChar(ch, "Nothing here by that name.\r\n");
        return;
      }

      sendToChar(ch, "%s", OK);
    } else {
      /* no argument. clean out the room */
      int i;

      act("$n gestures... You are surrounded by scorching flames!", false, ch, null, null, TO_ROOM);
      Comm.sendToRoom(ch.getInRoom(), "The world seems a little cleaner.\r\n");

      for (vict = game.world[ch.getInRoom()].getPeople();
          vict != null;
          vict = vict.getNextInRoom()) {
        if (!vict.isNpc()) {
          continue;
        }

        /* Dump inventory. */
        while (vict.getCarrying() != null) {
          extractObj(vict.getCarrying());
        }

        /* Dump equipment. */
        for (i = 0; i < NUM_WEARS; i++) {
          if (vict.getEq(i) != null) {
            extractObj(vict.getEq(i));
          }
        }

        /* Dump character. */
        extractChar(vict);
      }

      /* Clear the ground. */
      while (game.world[ch.getInRoom()].getContents() != null) {
        extractObj(game.world[ch.getInRoom()].getContents());
      }
    }
  }

  public static final String[] logtypes = {"off", "brief", "normal", "complete", "\n"};

  public static void doSyslog(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int tp;

    oneArgument(argument, arg);
    if (arg.length() == 0) {
      sendToChar(
          ch,
          "Your syslog is currently %s.\r\n",
          logtypes[
              (ch.isPrefFlagged(PrefFlag.LOG1) ? 1 : 0)
                  + (ch.isPrefFlagged(PrefFlag.LOG2) ? 2 : 0)]);
      return;
    }
    if (((tp = searchBlock(arg.toString(), logtypes, false)) == -1)) {
      sendToChar(ch, "Usage: syslog { Off | Brief | Normal | Complete }\r\n");
      return;
    }
    ch.removePrefFlag(PrefFlag.LOG1, PrefFlag.LOG2);
    if ((tp & 1) != 0) {
      ch.setPrefFlag(PrefFlag.LOG1);
    }
    if ((tp & 2) != 0) {
      ch.setPrefFlag(PrefFlag.LOG2);
    }

    sendToChar(ch, "Your syslog is now %s.\r\n", logtypes[tp]);
  }

  public static void doAdvance(CharData ch, String argument, Command cmd, int subcmd) {
    CharData victim;
    StringBuilder name = new StringBuilder();
    StringBuilder level = new StringBuilder();
    int newlevel;
    int oldlevel;

    twoArguments(argument, name, level);

    if (name.length() != 0) {
      if ((victim = getCharVis(ch, name.toString(), null, FIND_CHAR_WORLD)) == null) {
        sendToChar(ch, "That player is not here.\r\n");
        return;
      }
    } else {
      sendToChar(ch, "Advance who?\r\n");
      return;
    }

    if (ch.getLevel() <= victim.getLevel()) {
      sendToChar(ch, "Maybe that's not such a great idea.\r\n");
      return;
    }
    if (victim.isNpc()) {
      sendToChar(ch, "NO!  Not on NPC's.\r\n");
      return;
    }
    if (level.length() == 0 || (newlevel = atoi(level.toString())) <= 0) {
      sendToChar(ch, "That's not a level!\r\n");
      return;
    }
    if (newlevel > LVL_IMPL) {
      sendToChar(ch, "%d is the highest possible level.\r\n", LVL_IMPL);
      return;
    }
    if (newlevel > ch.getLevel()) {
      sendToChar(ch, "Yeah, right.\r\n");
      return;
    }
    if (newlevel == victim.getLevel()) {
      sendToChar(ch, "They are already at that level.\r\n");
      return;
    }
    oldlevel = victim.getLevel();
    if (newlevel < victim.getLevel()) {
      PlayerClass.doStart(victim);
      victim.setLevel(newlevel);
      sendToChar(
          victim,
          "You are momentarily enveloped by darkness!\r\nYou feel somewhat diminished.\r\n");
    } else {
      act(
          "$n makes some strange gestures.\r\n"
              + "A strange feeling comes upon you,\r\n"
              + "Like a giant hand, light comes down\r\n"
              + "from above, grabbing your body, that\r\n"
              + "begins to pulse with colored lights\r\n"
              + "from inside.\r\n\r\n"
              + "Your head seems to be filled with demons\r\n"
              + "from another plane as your body dissolves\r\n"
              + "to the elements of time and space itself.\r\n"
              + "Suddenly a silent explosion of light\r\n"
              + "snaps you back to reality.\r\n\r\n"
              + "You feel slightly different.",
          false,
          ch,
          null,
          victim,
          TO_VICT);
    }

    sendToChar(ch, "%s", OK);

    if (newlevel < oldlevel) {
      log(
          "(GC) %s demoted %s from level %d to %d.",
          ch.getName(), victim.getName(), oldlevel, newlevel);
    } else {
      log(
          "(GC) %s has advanced %s to level %d (from %d)",
          ch.getName(), victim.getName(), newlevel, oldlevel);
    }

    if (oldlevel >= LVL_IMMORT && newlevel < LVL_IMMORT) {
      /* If they are no longer an immortal, let's remove some of the
       * nice immortal only flags, shall we?
       */
      victim.removePrefFlag(PrefFlag.LOG1, PrefFlag.LOG2);
      victim.removePrefFlag(PrefFlag.NOHASSLE, PrefFlag.HOLYLIGHT);
      Limits.runAutowiz();
    }

    Limits.gainExpRegardless(
        victim, PlayerClass.levelExp(victim.getCharClass(), newlevel) - victim.getExp());
    saveChar(victim);
  }

  public static void doRestore(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData vict;
    int i;

    oneArgument(argument, buf);
    if (buf.length() == 0) {
      sendToChar(ch, "Whom do you wish to restore?\r\n");
    } else if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "%s", NOPERSON);
    } else if (!vict.isNpc() && ch != vict && vict.getLevel() >= ch.getLevel()) {
      sendToChar(ch, "They don't need your help.\r\n");
    } else {
      vict.setHit(vict.getMaxHit());
      vict.setMana(vict.getMaxMana());
      vict.setMove(vict.getMaxMove());

      if (!vict.isNpc() && ch.getLevel() >= LVL_GRGOD) {
        if (vict.getLevel() >= LVL_IMMORT) {
          for (i = 1; i <= MAX_SKILLS; i++) {
            vict.setSkill(i, 100);
          }
        }

        if (vict.getLevel() >= LVL_GRGOD) {
          vict.getRealAbils().setStrAdd(100);
          vict.getRealAbils().setIntel(25);
          vict.getRealAbils().setWis(25);
          vict.getRealAbils().setDex(25);
          vict.getRealAbils().setStr(25);
          vict.getRealAbils().setCon(25);
          vict.getRealAbils().setCha(25);
        }
      }
      Fight.updatePos(vict);
      affectTotal(vict);
      sendToChar(ch, "%s", OK);
      act("You have been fully healed by $N!", false, vict, null, ch, TO_CHAR);
    }
  }

  public static void snoopCheck(CharData ch) {
    /*  This short routine is to ensure that characters that happen
     *  to be snooping (or snooped) and get advanced/demoted will
     *  not be snooping/snooped someone of a higher/lower level (and
     *  thus, not entitled to be snooping.
     */
    if (ch == null || ch.getDesc() == null) {
      return;
    }
    if (ch.getDesc().getSnooping() != null
        && (ch.getDesc().getSnooping().getCharacter().getLevel() >= ch.getLevel())) {
      ch.getDesc().getSnooping().setSnoopBy(null);
      ch.getDesc().setSnooping(null);
    }

    if (ch.getDesc().getSnoopBy() != null
        && (ch.getLevel() >= ch.getDesc().getSnoopBy().getCharacter().getLevel())) {
      ch.getDesc().getSnoopBy().setSnooping(null);
      ch.getDesc().setSnoopBy(null);
    }
  }

  public static void performImmortVis(CharData ch) {
    if (ch.getInvisLevel() == 0 && !ch.isAffectFlagged(AffectFlag.HIDE, AffectFlag.INVISIBLE)) {
      Comm.sendToChar(ch, "You are already fully visible.\r\n");
      return;
    }

    ch.setInvisLevel(0);
    Fight.appear(ch);
    Comm.sendToChar(ch, "You are now fully visible.\r\n");
  }

  public static void performImmortInvis(CharData ch, int level) {
    CharData tch;

    for (tch = game.world[ch.getInRoom()].getPeople(); tch != null; tch = tch.getNextInRoom()) {
      if (tch == ch) {
        continue;
      }
      if (tch.getLevel() >= ch.getInvisLevel() && tch.getLevel() < level) {
        act("You blink and suddenly realize that $n is gone.", false, ch, null, tch, TO_VICT);
      }
      if (tch.getLevel() < ch.getInvisLevel() && tch.getLevel() >= level) {
        act("You suddenly realize that $n is standing beside you.", false, ch, null, tch, TO_VICT);
      }
    }

    ch.setInvisLevel(level);
    sendToChar(ch, "Your invisibility level is %d.\r\n", level);
  }

  public static void doInvis(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int level;

    if (ch.isNpc()) {
      sendToChar(ch, "You can't do that!\r\n");
      return;
    }

    oneArgument(argument, arg);
    if (arg.length() == 0) {
      if (ch.getInvisLevel() > 0) {
        performImmortVis(ch);
      } else {
        performImmortInvis(ch, ch.getLevel());
      }
    } else {
      level = atoi(arg.toString());
      if (level > ch.getLevel()) {
        sendToChar(ch, "You can't go invisible above your own level.\r\n");
      } else if (level < 1) {
        performImmortVis(ch);
      } else {
        performImmortInvis(ch, level);
      }
    }
  }

  public static void doGecho(CharData ch, String argument, Command cmd, int subcmd) {
    DescriptorData pt;

    argument = skipSpaces(argument);
    argument = deleteDoubledollar(argument);

    if (argument.isEmpty()) {
      sendToChar(ch, "That must be a mistake...\r\n");
    } else {
      for (pt = game.descriptorList; pt != null; pt = pt.getNext()) {
        if (pt.getState() == ConnectionState.PLAYING
            && pt.getCharacter() != null
            && pt.getCharacter() != ch) {
          sendToChar(pt.getCharacter(), "%s\r\n", argument);
        }
      }

      if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        sendToChar(ch, "%s", OK);
      } else {
        sendToChar(ch, "%s\r\n", argument);
      }
    }
  }

  public static void doPoofset(CharData ch, String argument, Command cmd, int subcmd) {
    boolean poofin;

    switch (subcmd) {
      case SCMD_POOFIN:
        poofin = true;
        break;
      case SCMD_POOFOUT:
        poofin = false;
        break;
      default:
        return;
    }

    argument = skipSpaces(argument);

    String msg = argument.isEmpty() ? null : argument;
    if (poofin) {
      ch.setPoofin(msg);
    } else {
      ch.setPoofout(msg);
    }

    sendToChar(ch, "%s", OK);
  }

  public static void doDc(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    DescriptorData d;
    int numToDc;

    oneArgument(argument, arg);
    if ((numToDc = atoi(arg.toString())) == 0) {
      sendToChar(ch, "Usage: DC <user number> (type USERS for a list)\r\n");
      return;
    }
    for (d = game.descriptorList; d != null && d.getDescNum() != numToDc; d = d.getNext()) {}

    if (d == null) {
      sendToChar(ch, "No such connection.\r\n");
      return;
    }
    if (d.getCharacter() != null && d.getCharacter().getLevel() >= ch.getLevel()) {
      if (!ch.canSee(d.getCharacter())) {
        sendToChar(ch, "No such connection.\r\n");
      } else {
        sendToChar(ch, "Umm.. maybe that's not such a good idea...\r\n");
      }
      return;
    }

    /* We used to just close the socket here using close_socket(), but
     * various people pointed out this could cause a crash if you're
     * closing the person below you on the descriptor list.  Just setting
     * to ConnectionState.CLOSE leaves things in a massively inconsistent state so I
     * had to add this new flag to the descriptor. -je
     *
     * It is a much more logical extension for a ConnectionState.DISCONNECT to be used
     * for in-game socket closes and ConnectionState.CLOSE for out of game closings.
     * This will retain the stability of the close_me hack while being
     * neater in appearance. -gg 12/1/97
     *
     * For those unlucky souls who actually manage to get disconnected
     * by two different immortals in the same 1/10th of a second, we have
     * the below 'if' check. -gg 12/17/99
     */
    if (d.getState() == ConnectionState.DISCONNECT || d.getState() == ConnectionState.CLOSE) {
      sendToChar(ch, "They're already being disconnected.\r\n");
    } else {
      /*
       * Remember that we can disconnect people not in the game and
       * that rather confuses the code when it expected there to be
       * a character context.
       */
      if (d.getState() == ConnectionState.PLAYING) {
        d.setState(ConnectionState.DISCONNECT);
      } else {
        d.setState(ConnectionState.CLOSE);
      }

      sendToChar(ch, "Connection #%d closed.\r\n", numToDc);
      log("(GC) Connection closed by %s.", ch.getName());
    }
  }

  public static void doWizlock(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int value;
    String when;

    oneArgument(argument, arg);
    if (arg.length() != 0) {
      value = atoi(arg.toString());
      if (value < 0 || value > ch.getLevel()) {
        sendToChar(ch, "Invalid wizlock value.\r\n");
        return;
      }
      game.circleRestrict = value;
      when = "now";
    } else {
      when = "currently";
    }

    switch (game.circleRestrict) {
      case 0:
        sendToChar(ch, "The game is %s completely open.\r\n", when);
        break;
      case 1:
        sendToChar(ch, "The game is %s closed to new players.\r\n", when);
        break;
      default:
        sendToChar(
            ch, "Only level %d and above may enter the game %s.\r\n", game.circleRestrict, when);
        break;
    }
  }

  public static void doDate(CharData ch, String argument, Command cmd, int subcmd) {
    String tmstr;
    long mytime;
    int d;
    int h;
    int m;

    if (subcmd == SCMD_DATE) {
      mytime = time(0);
    } else {
      mytime = game.bootTime;
    }

    tmstr = asctime(mytime);
    tmstr = tmstr.substring(0, tmstr.length() - 1);

    if (subcmd == SCMD_DATE) {
      sendToChar(ch, "Current machine time: %s\r\n", tmstr);
    } else {
      mytime = time(0) - game.bootTime;
      d = (int) (mytime / 86400);
      h = (int) ((mytime / 3600) % 24);
      m = (int) ((mytime / 60) % 60);

      sendToChar(ch, "Up since %s: %d day%s, %d:%02d\r\n", tmstr, d, d == 1 ? "" : "s", h, m);
    }
  }

  public static void doLast(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharFileU chdata = new CharFileU();

    oneArgument(argument, arg);
    if (arg.length() == 0) {
      sendToChar(ch, "For whom do you wish to search?\r\n");
      return;
    }
    if (loadChar(arg.toString(), chdata) < 0) {
      sendToChar(ch, "There is no such player.\r\n");
      return;
    }
    if ((chdata.getLevel() > ch.getLevel()) && (ch.getLevel() < LVL_IMPL)) {
      sendToChar(ch, "You are not sufficiently godly for that!\r\n");
      return;
    }
    sendToChar(
        ch,
        "[%5d] [%2d %s] %-12s : %-18s : %-20s\r\n",
        chdata.getCharSpecialsSaved().getIdnum(),
        chdata.getLevel(),
        PlayerClass.classAbbrevs[chdata.getChclass()],
        chdata.getName(),
        chdata.getHost(),
        asctime(chdata.getLastLogon()));
  }

  public static void doForce(CharData ch, String argument, Command cmd, int subcmd) {
    DescriptorData i;
    DescriptorData nextDesc;
    CharData vict;
    CharData nextForce;
    StringBuilder arg = new StringBuilder();
    StringBuilder toForceSb = new StringBuilder();
    String toForce;
    String buf1;

    halfChop(argument, arg, toForceSb);
    toForce = toForceSb.toString();

    buf1 = strlcpyCopy(Printf.format("$n has forced you to '%s'.", toForce), MAX_INPUT_LENGTH + 32);

    if (arg.length() == 0 || toForce.isEmpty()) {
      sendToChar(ch, "Whom do you wish to force do what?\r\n");
    } else if ((ch.getLevel() < LVL_GRGOD)
        || (strCmp("all", arg.toString()) != 0 && strCmp("room", arg.toString()) != 0)) {
      if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
        sendToChar(ch, "%s", NOPERSON);
      } else if (!vict.isNpc() && ch.getLevel() <= vict.getLevel()) {
        sendToChar(ch, "No, no, no!\r\n");
      } else {
        sendToChar(ch, "%s", OK);
        act(buf1, true, ch, null, vict, TO_VICT);
        mudlog(
            NRM,
            MAX(LVL_GOD, ch.getInvisLevel()),
            true,
            "(GC) %s forced %s to %s",
            ch.getName(),
            vict.getName(),
            toForce);
        commandInterpreter(vict, toForce);
      }
    } else if (strCmp("room", arg.toString()) == 0) {
      sendToChar(ch, "%s", OK);
      mudlog(
          NRM,
          MAX(LVL_GOD, ch.getInvisLevel()),
          true,
          "(GC) %s forced room %d to %s",
          ch.getName(),
          GET_ROOM_VNUM(ch.getInRoom()),
          toForce);

      for (vict = game.world[ch.getInRoom()].getPeople(); vict != null; vict = nextForce) {
        nextForce = vict.getNextInRoom();
        if (!vict.isNpc() && vict.getLevel() >= ch.getLevel()) {
          continue;
        }
        act(buf1, true, ch, null, vict, TO_VICT);
        commandInterpreter(vict, toForce);
      }
    } else {
      /* force all */
      sendToChar(ch, "%s", OK);
      mudlog(
          NRM,
          MAX(LVL_GOD, ch.getInvisLevel()),
          true,
          "(GC) %s forced all to %s",
          ch.getName(),
          toForce);

      for (i = game.descriptorList; i != null; i = nextDesc) {
        nextDesc = i.getNext();

        if (i.getState() != ConnectionState.PLAYING
            || (vict = i.getCharacter()) == null
            || (!vict.isNpc() && vict.getLevel() >= ch.getLevel())) {
          continue;
        }
        act(buf1, true, ch, null, vict, TO_VICT);
        commandInterpreter(vict, toForce);
      }
    }
  }

  public static void doWiznet(CharData ch, String argument, Command cmd, int subcmd) {
    String buf1;
    String buf2;
    DescriptorData d;
    boolean emote = false;
    int level = LVL_IMMORT;

    argument = skipSpaces(argument);
    argument = deleteDoubledollar(argument);

    if (argument.isEmpty()) {
      sendToChar(
          ch,
          "Usage: wiznet <text> | #<level> <text> | *<emotetext> |\r\n"
              + "        wiznet @<level> *<emotetext> | wiz @\r\n");
      return;
    }
    switch (argument.charAt(0)) {
      case '*':
      case '#':
        if (argument.charAt(0) == '*') {
          emote = true;
        }
        StringBuilder b1 = new StringBuilder();
        oneArgument(argument.substring(1), b1);
        if (isNumber(b1.toString())) {
          StringBuilder rest = new StringBuilder();
          halfChop(argument.substring(1), b1, rest);
          argument = rest.toString();
          level = MAX(atoi(b1.toString()), LVL_IMMORT);
          if (level > ch.getLevel()) {
            sendToChar(ch, "You can't wizline above your own level.\r\n");
            return;
          }
        } else if (emote) {
          argument = argument.substring(1);
        }
        break;

      case '@':
        sendToChar(ch, "God channel status:\r\n");
        for (d = game.descriptorList; d != null; d = d.getNext()) {
          if (d.getState() != ConnectionState.PLAYING || d.getCharacter().getLevel() < LVL_IMMORT) {
            continue;
          }
          if (!ch.canSee(d.getCharacter())) {
            continue;
          }

          sendToChar(
              ch,
              "  %-" + MAX_NAME_LENGTH + "s%s%s%s\r\n",
              d.getCharacter().getName(),
              d.getCharacter().isPlayerFlagged(PlayerFlag.WRITING) ? " (Writing)" : "",
              d.getCharacter().isPlayerFlagged(PlayerFlag.MAILING) ? " (Writing mail)" : "",
              d.getCharacter().isPrefFlagged(PrefFlag.NOWIZ) ? " (Offline)" : "");
        }
        return;

      case '\\':
        argument = argument.substring(1);
        break;
      default:
        break;
    }
    if (ch.isPrefFlagged(PrefFlag.NOWIZ)) {
      sendToChar(ch, "You are offline!\r\n");
      return;
    }
    argument = skipSpaces(argument);

    if (argument.isEmpty()) {
      sendToChar(ch, "Don't bother the gods like that!\r\n");
      return;
    }
    final int bufsize = MAX_INPUT_LENGTH + MAX_NAME_LENGTH + 32;
    if (level > LVL_IMMORT) {
      buf1 =
          strlcpyCopy(
              Printf.format(
                  "%s: <%d> %s%s\r\n", ch.getName(), level, emote ? "<--- " : "", argument),
              bufsize);
      buf2 =
          strlcpyCopy(
              Printf.format("Someone: <%d> %s%s\r\n", level, emote ? "<--- " : "", argument),
              bufsize);
    } else {
      buf1 =
          strlcpyCopy(
              Printf.format("%s: %s%s\r\n", ch.getName(), emote ? "<--- " : "", argument), bufsize);
      buf2 =
          strlcpyCopy(Printf.format("Someone: %s%s\r\n", emote ? "<--- " : "", argument), bufsize);
    }

    for (d = game.descriptorList; d != null; d = d.getNext()) {
      if ((d.getState() == ConnectionState.PLAYING)
          && (d.getCharacter().getLevel() >= level)
          && (!d.getCharacter().isPrefFlagged(PrefFlag.NOWIZ))
          && (!d.getCharacter().isPlayerFlagged(PlayerFlag.WRITING, PlayerFlag.MAILING))
          && (d != ch.getDesc() || !(d.getCharacter().isPrefFlagged(PrefFlag.NOREPEAT)))) {
        sendToChar(d.getCharacter(), "%s", CCCYN(d.getCharacter(), cNRM));
        if (d.getCharacter().canSee(ch)) {
          sendToChar(d.getCharacter(), "%s", buf1);
        } else {
          sendToChar(d.getCharacter(), "%s", buf2);
        }
        sendToChar(d.getCharacter(), "%s", CCNRM(d.getCharacter(), cNRM));
      }
    }

    if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
      sendToChar(ch, "%s", OK);
    }
  }

  public static void doZreset(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int i;
    int j;

    oneArgument(argument, arg);
    if (arg.length() == 0) {
      sendToChar(ch, "You must specify a zone.\r\n");
      return;
    }
    if (arg.charAt(0) == '*') {
      for (i = 0; i <= game.topOfZoneTable; i++) {
        resetZone(i);
      }
      sendToChar(ch, "Reset world.\r\n");
      mudlog(
          NRM,
          MAX(LVL_GRGOD, ch.getInvisLevel()),
          true,
          "(GC) %s reset entire world.",
          ch.getName());
      return;
    } else if (arg.charAt(0) == '.') {
      i = game.world[ch.getInRoom()].getZone();
    } else {
      j = atoi(arg.toString());
      for (i = 0; i <= game.topOfZoneTable; i++) {
        if (game.zoneTable[i].number == j) {
          break;
        }
      }
    }
    if (i <= game.topOfZoneTable) {
      resetZone(i);
      sendToChar(
          ch, "Reset zone %d (#%d): %s.\r\n", i, game.zoneTable[i].number, game.zoneTable[i].name);
      mudlog(
          NRM,
          MAX(LVL_GRGOD, ch.getInvisLevel()),
          true,
          "(GC) %s reset zone %d (%s)",
          ch.getName(),
          i,
          game.zoneTable[i].name);
    } else {
      sendToChar(ch, "Invalid zone number.\r\n");
    }
  }

  /*
   *  General fn for wizcommands of the sort: cmd <player>
   */
  public static void doWizutil(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    long result;

    oneArgument(argument, arg);

    if (arg.length() == 0) {
      sendToChar(ch, "Yes, but for whom?!?\r\n");
    } else if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
      sendToChar(ch, "There is no such player.\r\n");
    } else if (vict.isNpc()) {
      sendToChar(ch, "You can't do that to a mob!\r\n");
    } else if (vict.getLevel() > ch.getLevel()) {
      sendToChar(ch, "Hmmm...you'd better not.\r\n");
    } else {
      switch (subcmd) {
        case SCMD_REROLL:
          sendToChar(ch, "Rerolled...\r\n");
          PlayerClass.rollRealAbils(vict);
          log("(GC) %s has rerolled %s.", ch.getName(), vict.getName());
          sendToChar(
              ch,
              "New stats: Str %d/%d, Int %d, Wis %d, Dex %d, Con %d, Cha %d\r\n",
              vict.getStr(),
              vict.getAdd(),
              vict.getInt(),
              vict.getWis(),
              vict.getDex(),
              vict.getCon(),
              vict.getCha());
          break;
        case SCMD_PARDON:
          if (!vict.isPlayerFlagged(PlayerFlag.THIEF, PlayerFlag.KILLER)) {
            sendToChar(ch, "Your victim is not flagged.\r\n");
            return;
          }
          vict.removePlayerFlag(PlayerFlag.THIEF, PlayerFlag.KILLER);
          sendToChar(ch, "Pardoned.\r\n");
          sendToChar(vict, "You have been pardoned by the Gods!\r\n");
          mudlog(
              BRF,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) %s pardoned by %s",
              vict.getName(),
              ch.getName());
          break;
        case SCMD_NOTITLE:
          vict.togglePlayerFlag(PlayerFlag.NOTITLE);
          result = vict.playerFlags().has(PlayerFlag.NOTITLE) ? 1 : 0;
          mudlog(
              NRM,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) Notitle %s for %s by %s.",
              ONOFF(result),
              vict.getName(),
              ch.getName());
          sendToChar(
              ch, "(GC) Notitle %s for %s by %s.\r\n", ONOFF(result), vict.getName(), ch.getName());
          break;
        case SCMD_SQUELCH:
          vict.togglePlayerFlag(PlayerFlag.NOSHOUT);
          result = vict.playerFlags().has(PlayerFlag.NOSHOUT) ? 1 : 0;
          mudlog(
              BRF,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) Squelch %s for %s by %s.",
              ONOFF(result),
              vict.getName(),
              ch.getName());
          sendToChar(
              ch, "(GC) Squelch %s for %s by %s.\r\n", ONOFF(result), vict.getName(), ch.getName());
          break;
        case SCMD_FREEZE:
          if (ch == vict) {
            sendToChar(ch, "Oh, yeah, THAT'S real smart...\r\n");
            return;
          }
          if (vict.isPlayerFlagged(PlayerFlag.FROZEN)) {
            sendToChar(ch, "Your victim is already pretty cold.\r\n");
            return;
          }
          vict.setPlayerFlag(PlayerFlag.FROZEN);
          vict.setFreezeLevel(ch.getLevel());
          sendToChar(
              vict,
              "A bitter wind suddenly rises and drains every erg of heat from your body!\r\n"
                  + "You feel frozen!\r\n");
          sendToChar(ch, "Frozen.\r\n");
          act(
              "A sudden cold wind conjured from nowhere freezes $n!",
              false,
              vict,
              null,
              null,
              TO_ROOM);
          mudlog(
              BRF,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) %s frozen by %s.",
              vict.getName(),
              ch.getName());
          break;
        case SCMD_THAW:
          if (!vict.isPlayerFlagged(PlayerFlag.FROZEN)) {
            sendToChar(ch, "Sorry, your victim is not morbidly encased in ice at the moment.\r\n");
            return;
          }
          if (vict.getFreezeLevel() > ch.getLevel()) {
            sendToChar(
                ch,
                "Sorry, a level %d God froze %s... you can't unfreeze %s.\r\n",
                vict.getFreezeLevel(),
                vict.getName(),
                vict.himHer());
            return;
          }
          mudlog(
              BRF,
              MAX(LVL_GOD, ch.getInvisLevel()),
              true,
              "(GC) %s un-frozen by %s.",
              vict.getName(),
              ch.getName());
          vict.removePlayerFlag(PlayerFlag.FROZEN);
          sendToChar(
              vict,
              "A fireball suddenly explodes in front of you, melting the ice!\r\n"
                  + "You feel thawed.\r\n");
          sendToChar(ch, "Thawed.\r\n");
          act(
              "A sudden fireball conjured from nowhere thaws $n!",
              false,
              vict,
              null,
              null,
              TO_ROOM);
          break;
        case SCMD_UNAFFECT:
          if (vict.getAffected() != null) {
            while (vict.getAffected() != null) {
              affectRemove(vict, vict.getAffected());
            }
            sendToChar(
                vict, "There is a brief flash of light!\r\nYou feel slightly different.\r\n");
            sendToChar(ch, "All spells removed.\r\n");
          } else {
            sendToChar(ch, "Your victim does not have any affections!\r\n");
            return;
          }
          break;
        default:
          log("SYSERR: Unknown subcmd %d passed to do_wizutil (%s)", subcmd, "act.wizard.c");
          break;
      }
      saveChar(vict);
    }
  }

  /* single zone printing fn used by "show zone" so it's not repeated in the
  code 3 times ... -je, 4/6/93 */

  /* FIXME: overflow possible */
  public static String printZoneToBuf(int zone) {
    return Printf.format(
        "%3d %-30.30s Age: %3d; Reset: %3d (%1d); Range: %5d-%5d\r\n",
        game.zoneTable[zone].number,
        game.zoneTable[zone].name,
        game.zoneTable[zone].age,
        game.zoneTable[zone].lifespan,
        game.zoneTable[zone].resetMode,
        game.zoneTable[zone].bot,
        game.zoneTable[zone].top);
  }

  /* snprintf(buf + len, size - len, ...) into a StringBuilder: the (possibly truncated) text is
   * left after 'len' characters, exactly like C leaves it; returns the untruncated length. */
  private static int snprintfAt(StringBuilder buf, int len, int size, String s) {
    int room = size - len - 1;
    buf.setLength(len);
    buf.append(s.length() > room ? s.substring(0, Math.max(room, 0)) : s);
    return s.length();
  }

  private static final class ShowStruct {
    final String cmd;
    final int level;

    ShowStruct(String cmd, int level) {
      this.cmd = cmd;
      this.level = level;
    }
  }

  private static final ShowStruct[] showFields = {
    new ShowStruct("nothing", 0), /* 0 */
    new ShowStruct("zones", LVL_IMMORT), /* 1 */
    new ShowStruct("player", LVL_GOD),
    new ShowStruct("rent", LVL_GOD),
    new ShowStruct("stats", LVL_IMMORT),
    new ShowStruct("errors", LVL_IMPL), /* 5 */
    new ShowStruct("death", LVL_GOD),
    new ShowStruct("godrooms", LVL_GOD),
    new ShowStruct("shops", LVL_IMMORT),
    new ShowStruct("houses", LVL_GOD),
    new ShowStruct("snoop", LVL_GRGOD), /* 10 */
    new ShowStruct("\n", 0)
  };

  public static void doShow(CharData ch, String argument, Command cmd, int subcmd) {
    CharFileU vbuf = new CharFileU();
    int i;
    int j;
    int k;
    int l;
    int con;
    int nlen; /* i, j, k to specifics? */
    int len;
    int zrn;
    int zvn;
    boolean self = false;
    CharData vict;
    ObjData obj;
    DescriptorData d;
    StringBuilder field = new StringBuilder();
    StringBuilder valueSb = new StringBuilder();
    String value;
    StringBuilder buf = new StringBuilder();
    final int SIZEOF_BUF = MAX_STRING_LENGTH;

    argument = skipSpaces(argument);

    if (argument.isEmpty()) {
      sendToChar(ch, "Show options:\r\n");
      for (j = 0, i = 1; showFields[i].level != 0; i++) {
        if (showFields[i].level <= ch.getLevel()) {
          sendToChar(ch, "%-15s%s", showFields[i].cmd, (!((++j % 5) != 0) ? "\r\n" : ""));
        }
      }
      sendToChar(ch, "\r\n");
      return;
    }

    twoArguments(argument, field, valueSb);
    value = valueSb.toString();

    for (l = 0; showFields[l].cmd.charAt(0) != '\n'; l++) {
      if (showFields[l].cmd.startsWith(field.toString())) {
        break;
      }
    }

    if (ch.getLevel() < showFields[l].level) {
      sendToChar(ch, "You are not godly enough for that!\r\n");
      return;
    }
    if (value.equals(".")) {
      self = true;
    }

    switch (l) {
      /* show zone */
      case 1:
        /* tightened up by JE 4/6/93 */
        if (self) {
          buf.append(printZoneToBuf(game.world[ch.getInRoom()].getZone()));
        } else if (!value.isEmpty() && isNumber(value)) {
          for (zvn = atoi(value), zrn = 0;
              zrn <= game.topOfZoneTable && game.zoneTable[zrn].number != zvn;
              zrn++) /* C tests zone_table[top+1] first: same result */ {}
          if (zrn <= game.topOfZoneTable) {
            buf.append(printZoneToBuf(zrn));
          } else {
            sendToChar(ch, "That is not a valid zone.\r\n");
            return;
          }
        } else {
          for (len = zrn = 0; zrn <= game.topOfZoneTable; zrn++) {
            nlen = snprintfAt(buf, len, SIZEOF_BUF, printZoneToBuf(zrn));
            if (len + nlen >= SIZEOF_BUF) {
              break;
            }
            len += nlen;
          }
        }
        Modify.pageString(ch.getDesc(), buf.toString(), true);
        break;

      /* show player */
      case 2:
        if (value.isEmpty()) {
          sendToChar(ch, "A name would help.\r\n");
          return;
        }

        if (loadChar(value, vbuf) < 0) {
          sendToChar(ch, "There is no such player.\r\n");
          return;
        }

        sendToChar(
            ch,
            "Player: %-12s (%s) [%2d %s]\r\n",
            vbuf.getName(),
            Sex.NAMES[vbuf.getSex()],
            vbuf.getLevel(),
            PlayerClass.classAbbrevs[vbuf.getChclass()]);
        sendToChar(
            ch,
            "Au: %-8d  Bal: %-8d  Exp: %-8d  Align: %-5d  Lessons: %-3d\r\n",
            vbuf.getPoints().getGold(),
            vbuf.getPoints().getBankGold(),
            vbuf.getPoints().getExp(),
            vbuf.getCharSpecialsSaved().getAlignment(),
            vbuf.getPlayerSpecialsSaved().getSpellsToLearn());
        /* ctime() uses static buffer: do not combine. */
        sendToChar(ch, "Started: %-20.16s  ", asctime(vbuf.getBirth()));
        sendToChar(
            ch,
            "Last: %-20.16s  Played: %3dh %2dm\r\n",
            asctime(vbuf.getLastLogon()),
            vbuf.getPlayed() / 3600,
            vbuf.getPlayed() / 60 % 60);
        break;

      /* show rent */
      case 3:
        if (value.isEmpty()) {
          sendToChar(ch, "A name would help.\r\n");
          return;
        }
        ObjSave.crashListrent(ch, value);
        break;

      /* show stats */
      case 4:
        i = 0;
        j = 0;
        k = 0;
        con = 0;
        for (vict = game.characterList; vict != null; vict = vict.getNext()) {
          if (vict.isNpc()) {
            j++;
          } else if (ch.canSee(vict)) {
            i++;
            if (vict.getDesc() != null) {
              con++;
            }
          }
        }
        for (obj = game.objectList; obj != null; obj = obj.getNext()) {
          k++;
        }
        sendToChar(
            ch,
            "Current stats:\r\n"
                + "  %5d players in game  %5d connected\r\n"
                + "  %5d registered\r\n"
                + "  %5d mobiles          %5d prototypes\r\n"
                + "  %5d objects          %5d prototypes\r\n"
                + "  %5d rooms            %5d zones\r\n"
                + "  %5d large bufs\r\n"
                + "  %5d buf switches     %5d overflows\r\n",
            i,
            con,
            game.topOfPTable + 1,
            j,
            game.topOfMobt + 1,
            k,
            game.topOfObjt + 1,
            game.topOfWorld + 1,
            game.topOfZoneTable + 1,
            game.bufLargecount,
            game.bufSwitches,
            game.bufOverflows);
        break;

      /* show errors */
      case 5:
        buf.append("Errant Rooms\r\n------------\r\n");
        len = buf.length();
        for (i = 0, k = 0; i <= game.topOfWorld; i++) {
          for (Direction dir : Direction.values()) {
            if (game.world[i].exit(dir) != null && game.world[i].exit(dir).getToRoom() == 0) {
              nlen =
                  snprintfAt(
                      buf,
                      len,
                      SIZEOF_BUF,
                      Printf.format(
                          "%2d: [%5d] %s\r\n", ++k, GET_ROOM_VNUM(i), game.world[i].getName()));
              if (len + nlen >= SIZEOF_BUF) {
                break;
              }
              len += nlen;
            }
          }
        }
        Modify.pageString(ch.getDesc(), buf.toString(), true);
        break;

      /* show death */
      case 6:
        buf.append("Death Traps\r\n-----------\r\n");
        len = buf.length();
        for (i = 0, j = 0; i <= game.topOfWorld; i++) {
          if (game.world[i].isFlagged(RoomFlag.DEATH)) {
            nlen =
                snprintfAt(
                    buf,
                    len,
                    SIZEOF_BUF,
                    Printf.format(
                        "%2d: [%5d] %s\r\n", ++j, GET_ROOM_VNUM(i), game.world[i].getName()));
            if (len + nlen >= SIZEOF_BUF) {
              break;
            }
            len += nlen;
          }
        }
        Modify.pageString(ch.getDesc(), buf.toString(), true);
        break;

      /* show godrooms */
      case 7:
        buf.append("Godrooms\r\n--------------------------\r\n");
        len = buf.length();
        for (i = 0, j = 0; i <= game.topOfWorld; i++) {
          if (game.world[i].isFlagged(RoomFlag.GODROOM)) {
            nlen =
                snprintfAt(
                    buf,
                    len,
                    SIZEOF_BUF,
                    Printf.format(
                        "%2d: [%5d] %s\r\n", ++j, GET_ROOM_VNUM(i), game.world[i].getName()));
            if (len + nlen >= SIZEOF_BUF) {
              break;
            }
            len += nlen;
          }
        }
        Modify.pageString(ch.getDesc(), buf.toString(), true);
        break;

      /* show shops */
      case 8:
        Shop.showShops(ch, value);
        break;

      /* show houses */
      case 9:
        House.hcontrolListHouses(ch);
        break;

      /* show snoop */
      case 10:
        i = 0;
        sendToChar(ch, "People currently snooping:\r\n--------------------------\r\n");
        for (d = game.descriptorList; d != null; d = d.getNext()) {
          if (d.getSnooping() == null || d.getCharacter() == null) {
            continue;
          }
          if (d.getState() != ConnectionState.PLAYING
              || ch.getLevel() < d.getCharacter().getLevel()) {
            continue;
          }
          if (!ch.canSee(d.getCharacter()) || d.getCharacter().getInRoom() == NOWHERE) {
            continue;
          }
          i++;
          sendToChar(
              ch,
              "%-10s - snooped by %s.\r\n",
              d.getSnooping().getCharacter().getName(),
              d.getCharacter().getName());
        }
        if (i == 0) {
          sendToChar(ch, "No one is currently snooping.\r\n");
        }
        break;

      /* show what? */
      default:
        sendToChar(ch, "Sorry, I don't understand that.\r\n");
        break;
    }
  }

  /***************** The do_set function ***********************************/

  private static final int PC = 1;

  private static final int NPC = 2;
  private static final int BOTH = 3;

  private static final int MISC = 0;
  private static final int BINARY = 1;
  private static final int NUMBER = 2;

  private static final class SetStruct {
    final String cmd;
    final int level;
    final int pcnpc;
    final int type;

    SetStruct(String cmd, int level, int pcnpc, int type) {
      this.cmd = cmd;
      this.level = level;
      this.pcnpc = pcnpc;
      this.type = type;
    }
  }

  /* The set options available */
  private static final SetStruct[] setFields = {
    new SetStruct("brief", LVL_GOD, PC, BINARY), /* 0 */
    new SetStruct("invstart", LVL_GOD, PC, BINARY), /* 1 */
    new SetStruct("title", LVL_GOD, PC, MISC),
    new SetStruct("nosummon", LVL_GRGOD, PC, BINARY),
    new SetStruct("maxhit", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("maxmana", LVL_GRGOD, BOTH, NUMBER), /* 5 */
    new SetStruct("maxmove", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("hit", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("mana", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("move", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("align", LVL_GOD, BOTH, NUMBER), /* 10 */
    new SetStruct("str", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("stradd", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("int", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("wis", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("dex", LVL_GRGOD, BOTH, NUMBER), /* 15 */
    new SetStruct("con", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("cha", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("ac", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("gold", LVL_GOD, BOTH, NUMBER),
    new SetStruct("bank", LVL_GOD, PC, NUMBER), /* 20 */
    new SetStruct("exp", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("hitroll", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("damroll", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("invis", LVL_IMPL, PC, NUMBER),
    new SetStruct("nohassle", LVL_GRGOD, PC, BINARY), /* 25 */
    new SetStruct("frozen", LVL_FREEZE, PC, BINARY),
    new SetStruct("practices", LVL_GRGOD, PC, NUMBER),
    new SetStruct("lessons", LVL_GRGOD, PC, NUMBER),
    new SetStruct("drunk", LVL_GRGOD, BOTH, MISC),
    new SetStruct("hunger", LVL_GRGOD, BOTH, MISC), /* 30 */
    new SetStruct("thirst", LVL_GRGOD, BOTH, MISC),
    new SetStruct("killer", LVL_GOD, PC, BINARY),
    new SetStruct("thief", LVL_GOD, PC, BINARY),
    new SetStruct("level", LVL_IMPL, BOTH, NUMBER),
    new SetStruct("room", LVL_IMPL, BOTH, NUMBER), /* 35 */
    new SetStruct("roomflag", LVL_GRGOD, PC, BINARY),
    new SetStruct("siteok", LVL_GRGOD, PC, BINARY),
    new SetStruct("deleted", LVL_IMPL, PC, BINARY),
    new SetStruct("class", LVL_GRGOD, BOTH, MISC),
    new SetStruct("nowizlist", LVL_GOD, PC, BINARY), /* 40 */
    new SetStruct("quest", LVL_GOD, PC, BINARY),
    new SetStruct("loadroom", LVL_GRGOD, PC, MISC),
    new SetStruct("color", LVL_GOD, PC, BINARY),
    new SetStruct("idnum", LVL_IMPL, PC, NUMBER),
    new SetStruct("passwd", LVL_IMPL, PC, MISC), /* 45 */
    new SetStruct("nodelete", LVL_GOD, PC, BINARY),
    new SetStruct("sex", LVL_GRGOD, BOTH, MISC),
    new SetStruct("age", LVL_GRGOD, BOTH, NUMBER),
    new SetStruct("height", LVL_GOD, BOTH, NUMBER),
    new SetStruct("weight", LVL_GOD, BOTH, NUMBER), /* 50 */
    new SetStruct("\n", 0, BOTH, MISC)
  };

  /* RANGE(low, high): value = MAX(low, MIN(high, value)) */
  private static int RANGE(int low, int high, int value) {
    return MAX(low, MIN(high, value));
  }

  public static boolean performSet(CharData ch, CharData vict, int mode, String valArg) {
    int i;
    int value = 0;
    boolean on = false;
    boolean off = false;
    int rnum;
    int rvnum;

    /* Check to make sure all the levels are correct */
    if (ch.getLevel() != LVL_IMPL) {
      if (!vict.isNpc() && ch.getLevel() <= vict.getLevel() && vict != ch) {
        sendToChar(ch, "Maybe that's not such a great idea...\r\n");
        return false;
      }
    }
    if (ch.getLevel() < setFields[mode].level) {
      sendToChar(ch, "You are not godly enough for that!\r\n");
      return false;
    }

    /* Make sure the PC/NPC is correct */
    if (vict.isNpc() && (setFields[mode].pcnpc & NPC) == 0) {
      sendToChar(ch, "You can't do that to a beast!\r\n");
      return false;
    } else if (!vict.isNpc() && (setFields[mode].pcnpc & PC) == 0) {
      sendToChar(ch, "That can only be done to a beast!\r\n");
      return false;
    }

    /* Find the value of the argument */
    if (setFields[mode].type == BINARY) {
      if (valArg.equals("on") || valArg.equals("yes")) {
        on = true;
      } else if (valArg.equals("off") || valArg.equals("no")) {
        off = true;
      }
      if (!(on || off)) {
        sendToChar(ch, "Value must be 'on' or 'off'.\r\n");
        return false;
      }
      sendToChar(ch, "%s %s for %s.\r\n", setFields[mode].cmd, ONOFF(on), vict.getName());
    } else if (setFields[mode].type == NUMBER) {
      value = atoi(valArg);
      sendToChar(ch, "%s's %s set to %d.\r\n", vict.getName(), setFields[mode].cmd, value);
    } else {
      sendToChar(ch, "%s", OK);
    }

    switch (mode) {
      case 0:
        if (on) {
          vict.setPrefFlag(PrefFlag.BRIEF);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.BRIEF);
        }
        break;
      case 1:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.INVSTART);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.INVSTART);
        }
        break;
      case 2:
        Limits.setTitle(vict, valArg);
        sendToChar(ch, "%s's title is now: %s\r\n", vict.getName(), vict.getTitle());
        break;
      case 3:
        if (on) {
          vict.setPrefFlag(PrefFlag.SUMMONABLE);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.SUMMONABLE);
        }
        sendToChar(ch, "Nosummon %s for %s.\r\n", ONOFF(!on), vict.getName());
        break;
      case 4:
        value = RANGE(1, 5000, value);
        vict.setMaxHit(value);
        affectTotal(vict);
        break;
      case 5:
        value = RANGE(1, 5000, value);
        vict.setMaxMana(value);
        affectTotal(vict);
        break;
      case 6:
        value = RANGE(1, 5000, value);
        vict.setMaxMove(value);
        affectTotal(vict);
        break;
      case 7:
        value = RANGE(-9, vict.getMaxHit(), value);
        vict.setHit(value);
        affectTotal(vict);
        break;
      case 8:
        value = RANGE(0, vict.getMaxMana(), value);
        vict.setMana(value);
        affectTotal(vict);
        break;
      case 9:
        value = RANGE(0, vict.getMaxMove(), value);
        vict.setMove(value);
        affectTotal(vict);
        break;
      case 10:
        value = RANGE(-1000, 1000, value);
        vict.setAlignment(value);
        affectTotal(vict);
        break;
      case 11:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setStr(value);
        vict.getRealAbils().setStrAdd(0);
        affectTotal(vict);
        break;
      case 12:
        value = RANGE(0, 100, value);
        vict.getRealAbils().setStrAdd(value);
        if (value > 0) {
          vict.getRealAbils().setStr(18);
        }
        affectTotal(vict);
        break;
      case 13:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setIntel(value);
        affectTotal(vict);
        break;
      case 14:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setWis(value);
        affectTotal(vict);
        break;
      case 15:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setDex(value);
        affectTotal(vict);
        break;
      case 16:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setCon(value);
        affectTotal(vict);
        break;
      case 17:
        if (vict.isNpc() || vict.getLevel() >= LVL_GRGOD) {
          value = RANGE(3, 25, value);
        } else {
          value = RANGE(3, 18, value);
        }
        vict.getRealAbils().setCha(value);
        affectTotal(vict);
        break;
      case 18:
        value = RANGE(-100, 100, value);
        vict.setAc(value);
        affectTotal(vict);
        break;
      case 19:
        value = RANGE(0, 100000000, value);
        vict.setGold(value);
        break;
      case 20:
        value = RANGE(0, 100000000, value);
        vict.setBankGold(value);
        break;
      case 21:
        value = RANGE(0, 50000000, value);
        vict.setExp(value);
        break;
      case 22:
        value = RANGE(-20, 20, value);
        vict.setHitroll(value);
        affectTotal(vict);
        break;
      case 23:
        value = RANGE(-20, 20, value);
        vict.setDamroll(value);
        affectTotal(vict);
        break;
      case 24:
        if (ch.getLevel() < LVL_IMPL && ch != vict) {
          sendToChar(ch, "You aren't godly enough for that!\r\n");
          return false;
        }
        value = RANGE(0, vict.getLevel(), value);
        vict.setInvisLevel(value);
        break;
      case 25:
        if (ch.getLevel() < LVL_IMPL && ch != vict) {
          sendToChar(ch, "You aren't godly enough for that!\r\n");
          return false;
        }
        if (on) {
          vict.setPrefFlag(PrefFlag.NOHASSLE);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.NOHASSLE);
        }
        break;
      case 26:
        if (ch == vict && on) {
          sendToChar(ch, "Better not -- could be a long winter!\r\n");
          return false;
        }
        if (on) {
          vict.setPlayerFlag(PlayerFlag.FROZEN);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.FROZEN);
        }
        break;
      case 27:
      case 28:
        value = RANGE(0, 100, value);
        vict.setPractices(value);
        break;
      case 29:
      case 30:
      case 31:
        if (strCmp(valArg, "off") == 0) {
          vict.setCond((mode - 29), -1); /* warning: magic number here */
          sendToChar(ch, "%s's %s now off.\r\n", vict.getName(), setFields[mode].cmd);
        } else if (isNumber(valArg)) {
          value = atoi(valArg);
          value = RANGE(0, 24, value);
          vict.setCond((mode - 29), value); /* and here too */
          sendToChar(ch, "%s's %s set to %d.\r\n", vict.getName(), setFields[mode].cmd, value);
        } else {
          sendToChar(ch, "Must be 'off' or a value from 0 to 24.\r\n");
          return false;
        }
        break;
      case 32:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.KILLER);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.KILLER);
        }
        break;
      case 33:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.THIEF);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.THIEF);
        }
        break;
      case 34:
        if (value > ch.getLevel() || value > LVL_IMPL) {
          sendToChar(ch, "You can't do that.\r\n");
          return false;
        }
        value = RANGE(0, LVL_IMPL, value);
        vict.setLevel(value);
        break;
      case 35:
        if ((rnum = realRoom(value)) == NOWHERE) {
          sendToChar(ch, "No room exists with that number.\r\n");
          return false;
        }
        if (vict.getInRoom() != NOWHERE) /* Another Eric Green special. */ {
          charFromRoom(vict);
        }
        charToRoom(vict, rnum);
        break;
      case 36:
        if (on) {
          vict.setPrefFlag(PrefFlag.ROOMFLAGS);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.ROOMFLAGS);
        }
        break;
      case 37:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.SITEOK);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.SITEOK);
        }
        break;
      case 38:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.DELETED);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.DELETED);
        }
        break;
      case 39:
        CharClass newClass = PlayerClass.parseClass(valArg.isEmpty() ? (char) 0 : valArg.charAt(0));
        i = newClass.value();
        if (newClass == CharClass.UNDEFINED) {
          sendToChar(ch, "That is not a class.\r\n");
          return false;
        }
        vict.setCharClass(newClass);
        break;
      case 40:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.NOWIZLIST);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.NOWIZLIST);
        }
        break;
      case 41:
        if (on) {
          vict.setPrefFlag(PrefFlag.QUEST);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.QUEST);
        }
        break;
      case 42:
        if (strCmp(valArg, "off") == 0) {
          vict.removePlayerFlag(PlayerFlag.LOADROOM);
        } else if (isNumber(valArg)) {
          rvnum = atoi(valArg);
          if (realRoom(rvnum) != NOWHERE) {
            vict.setPlayerFlag(PlayerFlag.LOADROOM);
            vict.setLoadRoom(rvnum);
            sendToChar(ch, "%s will enter at room #%d.", vict.getName(), vict.getLoadRoom());
          } else {
            sendToChar(ch, "That room does not exist!\r\n");
            return false;
          }
        } else {
          sendToChar(ch, "Must be 'off' or a room's virtual number.\r\n");
          return false;
        }
        break;
      case 43:
        if (on) {
          vict.setPrefFlag(PrefFlag.COLOR_1, PrefFlag.COLOR_2);
        } else if (off) {
          vict.removePrefFlag(PrefFlag.COLOR_1, PrefFlag.COLOR_2);
        }
        break;
      case 44:
        if (ch.getIdnum() != 1 || !vict.isNpc()) {
          return false;
        }
        vict.setIdnum(value);
        break;
      case 45:
        if (ch.getIdnum() > 1) {
          sendToChar(ch, "Please don't use this command, yet.\r\n");
          return false;
        }
        if (vict.getLevel() >= LVL_GRGOD) {
          sendToChar(ch, "You cannot change that.\r\n");
          return false;
        }
        vict.setPasswd(
            strlcpyCopy(
                UnixCrypt.crypt(valArg, vict.getName()),
                MAX_PWD_LENGTH + 1)); /* strncpy: OK (G_P:MAX_PWD_LENGTH) */
        sendToChar(ch, "Password changed to '%s'.\r\n", valArg);
        break;
      case 46:
        if (on) {
          vict.setPlayerFlag(PlayerFlag.NODELETE);
        } else if (off) {
          vict.removePlayerFlag(PlayerFlag.NODELETE);
        }
        break;
      case 47:
        if ((i = searchBlock(valArg, Sex.NAMES, false)) < 0) {
          sendToChar(ch, "Must be 'male', 'female', or 'neutral'.\r\n");
          return false;
        }
        vict.setSex(Sex.fromValue(i));
        break;
      case 48: /* set age */
        if (value < 2 || value > 200) {
          /* Arbitrary limits. */
          sendToChar(ch, "Ages 2 to 200 accepted.\r\n");
          return false;
        }
        /*
         * NOTE: May not display the exact age specified due to the integer
         * division used elsewhere in the code.  Seems to only happen for
         * some values below the starting age (17) anyway. -gg 5/27/98
         */
        vict.getPlayer().getTime().setBirth(time(0) - ((long) (value - 17) * SECS_PER_MUD_YEAR));
        break;

      case 49: /* Blame/Thank Rick Glover. :) */
        vict.setHeight(value);
        affectTotal(vict);
        break;

      case 50:
        vict.setWeight(value);
        affectTotal(vict);
        break;

      default:
        sendToChar(ch, "Can't set that!\r\n");
        return false;
    }

    return true;
  }

  public static void doSet(CharData ch, String argument, Command cmd, int subcmd) {
    CharData vict = null;
    CharData cbuf = null;
    CharFileU tmpStore = new CharFileU();
    StringBuilder field = new StringBuilder();
    StringBuilder name = new StringBuilder();
    StringBuilder buf = new StringBuilder();
    int mode;
    int playerI = 0;
    boolean retval;
    boolean isFile = false;
    boolean isPlayer = false;

    halfChop(argument, name, buf);

    if (name.toString().equals("file")) {
      isFile = true;
      String b = buf.toString();
      name.setLength(0);
      buf.setLength(0);
      halfChop(b, name, buf);
    } else if (strCmp(name.toString(), "player") == 0) {
      isPlayer = true;
      String b = buf.toString();
      name.setLength(0);
      buf.setLength(0);
      halfChop(b, name, buf);
    } else if (strCmp(name.toString(), "mob") == 0) {
      String b = buf.toString();
      name.setLength(0);
      buf.setLength(0);
      halfChop(b, name, buf);
    }

    {
      String b = buf.toString();
      buf.setLength(0);
      halfChop(b, field, buf);
    }

    if (name.length() == 0 || field.length() == 0) {
      sendToChar(ch, "Usage: set <victim> <field> <value>\r\n");
      return;
    }

    /* find the target */
    if (!isFile) {
      if (isPlayer) {
        if ((vict = getPlayerVis(ch, name.toString(), null, FIND_CHAR_WORLD)) == null) {
          sendToChar(ch, "There is no such player.\r\n");
          return;
        }
      } else {
        /* is_mob */
        if ((vict = getCharVis(ch, name.toString(), null, FIND_CHAR_WORLD)) == null) {
          sendToChar(ch, "There is no such creature.\r\n");
          return;
        }
      }
    } else if (isFile) {
      /* try to load the player off disk */
      cbuf = new CharData();
      clearChar(cbuf);
      if ((playerI = loadChar(name.toString(), tmpStore)) > -1) {
        storeToChar(tmpStore, cbuf);
        if (cbuf.getLevel() >= ch.getLevel()) {
          freeChar(cbuf);
          sendToChar(ch, "Sorry, you can't do that.\r\n");
          return;
        }
        vict = cbuf;
      } else {
        sendToChar(ch, "There is no such player.\r\n");
        return;
      }
    }

    /* find the command in the list */
    for (mode = 0; setFields[mode].cmd.charAt(0) != '\n'; mode++) {
      if (setFields[mode].cmd.startsWith(field.toString())) {
        break;
      }
    }

    /* perform the set */
    retval = performSet(ch, vict, mode, buf.toString());

    /* save the character if a change was made */
    if (retval) {
      if (!isFile && !vict.isNpc()) {
        saveChar(vict);
      }
      if (isFile) {
        charToStore(vict, tmpStore);
        byte[] raw = new byte[CharFileU.SIZE];
        tmpStore.write(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0);
        game.playerFl.fseek((long) (playerI) * CharFileU.SIZE, CFile.SEEK_SET);
        game.playerFl.fwrite(raw, 0, CharFileU.SIZE);
        sendToChar(ch, "Saved in file.\r\n");
      }
    }

    /* free the memory if we allocated it earlier */
    if (isFile) {
      freeChar(cbuf);
    }
  }
}
