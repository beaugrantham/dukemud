// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.movement.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.movement.c                                Part of CircleMUD *
// *  Usage: movement commands, door handling, & sleep/rest/etc state        *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Constants.dexAppSkill;
import static com.dukemud.Constants.movementLoss;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.FIND_OBJ_INV;
import static com.dukemud.Handler.FIND_OBJ_ROOM;
import static com.dukemud.Handler.charFromRoom;
import static com.dukemud.Handler.charToRoom;
import static com.dukemud.Handler.extractChar;
import static com.dukemud.Handler.fname;
import static com.dukemud.Handler.genericFind;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.isname;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.IS_SET;
import static com.dukemud.Utils.SECT;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.addFollower;
import static com.dukemud.Utils.circleFollow;
import static com.dukemud.Utils.logDeathTrap;
import static com.dukemud.Utils.numPcInRoom;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.stopFollower;
import static com.dukemud.Utils.strCmp;

import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.CommandRegistry;
import com.dukemud.Config;
import com.dukemud.Fight;
import com.dukemud.House;
import com.dukemud.Interpreter;
import com.dukemud.Printf;
import com.dukemud.Spells;
import com.dukemud.model.CharData;
import com.dukemud.model.FollowType;
import com.dukemud.model.ObjData;
import com.dukemud.model.RoomDirectionData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.ItemType;
import com.dukemud.type.Position;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;
import com.dukemud.type.WearPosition;

/** Port of act.movement.c: movement commands, door handling, and sleep/rest/etc state. */
public final class ActMovement {
  private ActMovement() {}

  /* simple function to determine if char can walk on water */
  public static boolean hasBoat(CharData ch) {
    ObjData obj;
    int i;

    if (ch.getLevel() > LVL_IMMORT) {
      return true;
    }

    if (ch.isAffectFlagged(AffectFlag.WATERWALK)) {
      return true;
    }

    /* non-wearable boats in inventory will do it */
    for (obj = ch.getCarrying(); obj != null; obj = obj.getNextContent()) {
      if (obj.getType() == ItemType.BOAT && (ActItem.findEqPos(ch, obj, null) == null)) {
        return true;
      }
    }

    /* and any boat you're wearing will do it too */
    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null && (ch.getEq(i)).getType() == ItemType.BOAT) {
        return true;
      }
    }

    return false;
  }

  /* do_simple_move assumes
   *    1. That there is no master and no followers.
   *    2. That the direction exists.
   *
   *   Returns :
   *   1 : If succes.
   *   0 : If fail
   */
  public static boolean doSimpleMove(CharData ch, Direction dir, boolean needSpecialsCheck) {
    int wasIn;
    int needMovement;

    /*
     * Check for special routines (North is 1 in command list, but 0 here) Note
     * -- only check if following; this avoids 'double spec-proc' bug
     */
    if (needSpecialsCheck && Interpreter.special(ch, CommandRegistry.get(dir.value() + 1), "")) {
      return false;
    }

    /* charmed? */
    if (ch.isAffectFlagged(AffectFlag.CHARM)
        && ch.getMaster() != null
        && ch.getInRoom() == ch.getMaster().getInRoom()) {
      Comm.sendToChar(ch, "The thought of leaving your master makes you weep.\r\n");
      Comm.act("$n bursts into tears.", false, ch, null, null, Comm.TO_ROOM);
      return false;
    }

    /* if this room or the one we're going to needs a boat, check for one */
    if ((SECT(ch.getInRoom()) == SectorType.WATER_NOSWIM)
        || (SECT(ch.exit(dir).getToRoom()) == SectorType.WATER_NOSWIM)) {
      if (!hasBoat(ch)) {
        Comm.sendToChar(ch, "You need a boat to go there.\r\n");
        return false;
      }
    }

    /* move points needed is avg. move loss for src and destination sect type */
    needMovement =
        (movementLoss[SECT(ch.getInRoom()).value()]
                + movementLoss[SECT(ch.exit(dir).getToRoom()).value()])
            / 2;

    if (ch.getMove() < needMovement && !ch.isNpc()) {
      if (needSpecialsCheck && ch.getMaster() != null) {
        Comm.sendToChar(ch, "You are too exhausted to follow.\r\n");
      } else {
        Comm.sendToChar(ch, "You are too exhausted.\r\n");
      }

      return false;
    }
    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.ATRIUM)) {
      if (!House.houseCanEnter(ch, GET_ROOM_VNUM(ch.exit(dir).getToRoom()))) {
        Comm.sendToChar(ch, "That's private property -- no trespassing!\r\n");
        return false;
      }
    }
    if (game.world[ch.exit(dir).getToRoom()].isFlagged(RoomFlag.TUNNEL)
        && numPcInRoom(game.world[ch.exit(dir).getToRoom()]) >= Config.tunnelSize) {
      if (Config.tunnelSize > 1) {
        Comm.sendToChar(ch, "There isn't enough room for you to go there!\r\n");
      } else {
        Comm.sendToChar(ch, "There isn't enough room there for more than one person!\r\n");
      }
      return false;
    }
    /* Mortals and low level gods cannot enter greater god rooms. */
    if (game.world[ch.exit(dir).getToRoom()].isFlagged(RoomFlag.GODROOM)
        && ch.getLevel() < LVL_GRGOD) {
      Comm.sendToChar(ch, "You aren't godly enough to use that room!\r\n");
      return false;
    }

    /* Now we know we're allow to go into the room. */
    if (ch.getLevel() < LVL_IMMORT && !ch.isNpc()) {
      ch.setMove(ch.getMove() - needMovement);
    }

    if (!ch.isAffectFlagged(AffectFlag.SNEAK)) {
      String buf2 = Printf.format("$n leaves %s.", dir.displayName());
      Comm.act(buf2, true, ch, null, null, Comm.TO_ROOM);
    }
    wasIn = ch.getInRoom();
    charFromRoom(ch);
    charToRoom(ch, game.world[wasIn].exit(dir).getToRoom());

    if (!ch.isAffectFlagged(AffectFlag.SNEAK)) {
      Comm.act("$n has arrived.", true, ch, null, null, Comm.TO_ROOM);
    }

    if (ch.getDesc() != null) {
      ActInformative.lookAtRoom(ch, false);
    }

    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.DEATH) && ch.getLevel() < LVL_IMMORT) {
      logDeathTrap(ch);
      Fight.deathCry(ch);
      extractChar(ch);
      return false;
    }
    return true;
  }

  public static boolean performMove(CharData ch, Direction dir, boolean needSpecialsCheck) {
    int wasIn;
    FollowType k;
    FollowType next;

    if (ch == null || dir == null || ch.getFighting() != null) {
      return false;
    } else if (ch.exit(dir) == null || ch.exit(dir).getToRoom() == NOWHERE) {
      Comm.sendToChar(ch, "Alas, you cannot go that way...\r\n");
    } else if (ch.exit(dir).isFlagged(ExitFlag.CLOSED)) {
      if (ch.exit(dir).getKeyword() != null) {
        Comm.sendToChar(ch, "The %s seems to be closed.\r\n", fname(ch.exit(dir).getKeyword()));
      } else {
        Comm.sendToChar(ch, "It seems to be closed.\r\n");
      }
    } else {
      if (ch.getFollowers() == null) {
        return doSimpleMove(ch, dir, needSpecialsCheck);
      }

      wasIn = ch.getInRoom();
      if (!doSimpleMove(ch, dir, needSpecialsCheck)) {
        return false;
      }

      for (k = ch.getFollowers(); k != null; k = next) {
        next = k.getNext();
        if ((k.getFollower().getInRoom() == wasIn)
            && (k.getFollower().getPos().isAtLeast(Position.STANDING))) {
          Comm.act("You follow $N.\r\n", false, k.getFollower(), null, ch, Comm.TO_CHAR);
          performMove(k.getFollower(), dir, true);
        }
      }
      return true;
    }
    return false;
  }

  public static final Interpreter.Acmd ACMD_DO_MOVE = ActMovement::doMove;

  public static void doMove(CharData ch, String argument, Command cmd, int subcmd) {
    /*
     * This is basically a mapping of cmd numbers to perform_move indices.
     * It cannot be done in perform_move because perform_move is called
     * by other functions which do not require the remapping.
     */
    performMove(ch, Direction.fromValue(subcmd - 1), false);
  }

  public static Direction findDoor(CharData ch, String type, String dir, String cmdname) {
    Direction door;

    if (!dir.isEmpty()) {
      /* a direction was specified */
      if ((door = Direction.fromValue(Interpreter.searchBlock(dir, Direction.NAMES, false)))
          == null) {
        /* Partial Match */
        Comm.sendToChar(ch, "That's not a direction.\r\n");
        return null;
      }
      if (ch.exit(door) != null) {
        /* Braces added according to indent. -gg */
        if (ch.exit(door).getKeyword() != null) {
          if (isname(type, ch.exit(door).getKeyword()) != 0) {
            return door;
          } else {
            Comm.sendToChar(ch, "I see no %s there.\r\n", type);
            return null;
          }
        } else {
          return door;
        }
      } else {
        Comm.sendToChar(ch, "I really don't see how you can %s anything there.\r\n", cmdname);
        return null;
      }
    } else {
      /* try to locate the keyword */
      if (type.isEmpty()) {
        Comm.sendToChar(ch, "What is it you want to %s?\r\n", cmdname);
        return null;
      }
      for (Direction d : Direction.values()) {
        if (ch.exit(d) != null) {
          if (ch.exit(d).getKeyword() != null) {
            if (isname(type, ch.exit(d).getKeyword()) != 0) {
              return d;
            }
          }
        }
      }

      Comm.sendToChar(ch, "There doesn't seem to be %s %s here.\r\n", AN(type), type);
      return null;
    }
  }

  public static boolean hasKey(CharData ch, int key) {
    ObjData o;

    for (o = ch.getCarrying(); o != null; o = o.getNextContent()) {
      if (o.getVnum() == key) {
        return true;
      }
    }

    if (ch.getEq(WearPosition.HOLD) != null) {
      if ((ch.getEq(WearPosition.HOLD)).getVnum() == key) {
        return true;
      }
    }

    return false;
  }

  public static final int NEED_OPEN = (1 << 0);
  public static final int NEED_CLOSED = (1 << 1);
  public static final int NEED_UNLOCKED = (1 << 2);
  public static final int NEED_LOCKED = (1 << 3);

  public static final String[] cmdDoor = {"open", "close", "unlock", "lock", "pick"};

  public static final int[] flagsDoor = {
    NEED_CLOSED | NEED_UNLOCKED,
    NEED_OPEN,
    NEED_CLOSED | NEED_LOCKED,
    NEED_CLOSED | NEED_UNLOCKED,
    NEED_CLOSED | NEED_LOCKED
  };

  /* EXITN, OPEN_DOOR, CLOSE_DOOR, LOCK_DOOR, UNLOCK_DOOR, TOGGLE_LOCK macros */
  private static RoomDirectionData EXITN(int room, Direction door) {
    return game.world[room].exit(door);
  }

  private static void OPEN_DOOR(int room, ObjData obj, Direction door) {
    if (obj != null) {
      obj.removeContainerFlag(ContainerFlag.CLOSED);
    } else {
      EXITN(room, door).removeFlag(ExitFlag.CLOSED);
    }
  }

  private static void CLOSE_DOOR(int room, ObjData obj, Direction door) {
    if (obj != null) {
      obj.setContainerFlag(ContainerFlag.CLOSED);
    } else {
      EXITN(room, door).setFlag(ExitFlag.CLOSED);
    }
  }

  private static void LOCK_DOOR(int room, ObjData obj, Direction door) {
    if (obj != null) {
      obj.setContainerFlag(ContainerFlag.LOCKED);
    } else {
      EXITN(room, door).setFlag(ExitFlag.LOCKED);
    }
  }

  private static void UNLOCK_DOOR(int room, ObjData obj, Direction door) {
    if (obj != null) {
      obj.removeContainerFlag(ContainerFlag.LOCKED);
    } else {
      EXITN(room, door).removeFlag(ExitFlag.LOCKED);
    }
  }

  private static void TOGGLE_LOCK(int room, ObjData obj, Direction door) {
    if (obj != null) {
      obj.toggleContainerFlag(ContainerFlag.LOCKED);
    } else {
      EXITN(room, door).toggleFlag(ExitFlag.LOCKED);
    }
  }

  public static void doDoorcmd(CharData ch, ObjData obj, Direction door, int scmd) {
    String buf;
    int otherRoom = NOWHERE;
    RoomDirectionData back = null;

    buf = Printf.format("$n %ss ", cmdDoor[scmd]);
    if (obj == null && ((otherRoom = ch.exit(door).getToRoom()) != NOWHERE)) {
      if ((back = game.world[otherRoom].exit(door.opposite())) != null) {
        if (back.getToRoom() != ch.getInRoom()) {
          back = null;
        }
      }
    }

    switch (scmd) {
      case Interpreter.SCMD_OPEN:
        OPEN_DOOR(ch.getInRoom(), obj, door);
        if (back != null) {
          OPEN_DOOR(otherRoom, obj, door.opposite());
        }
        Comm.sendToChar(ch, "%s", Config.OK);
        break;

      case Interpreter.SCMD_CLOSE:
        CLOSE_DOOR(ch.getInRoom(), obj, door);
        if (back != null) {
          CLOSE_DOOR(otherRoom, obj, door.opposite());
        }
        Comm.sendToChar(ch, "%s", Config.OK);
        break;

      case Interpreter.SCMD_LOCK:
        LOCK_DOOR(ch.getInRoom(), obj, door);
        if (back != null) {
          LOCK_DOOR(otherRoom, obj, door.opposite());
        }
        Comm.sendToChar(ch, "*Click*\r\n");
        break;

      case Interpreter.SCMD_UNLOCK:
        UNLOCK_DOOR(ch.getInRoom(), obj, door);
        if (back != null) {
          UNLOCK_DOOR(otherRoom, obj, door.opposite());
        }
        Comm.sendToChar(ch, "*Click*\r\n");
        break;

      case Interpreter.SCMD_PICK:
        TOGGLE_LOCK(ch.getInRoom(), obj, door);
        if (back != null) {
          TOGGLE_LOCK(otherRoom, obj, door.opposite());
        }
        Comm.sendToChar(ch, "The lock quickly yields to your skills.\r\n");
        buf = "$n skillfully picks the lock on ";
        break;
      default:
        break;
    }

    /* Notify the room. */
    buf =
        buf
            + Printf.format(
                "%s%s.",
                obj != null ? "" : "the ",
                obj != null ? "$p" : ch.exit(door).getKeyword() != null ? "$F" : "door");
    if (obj == null || obj.getInRoom() != NOWHERE) {
      Comm.act(buf, false, ch, obj, obj != null ? null : ch.exit(door).getKeyword(), Comm.TO_ROOM);
    }

    /* Notify the other room */
    if (back != null && (scmd == Interpreter.SCMD_OPEN || scmd == Interpreter.SCMD_CLOSE)) {
      Comm.sendToRoom(
          ch.exit(door).getToRoom(),
          "The %s is %s%s from the other side.",
          back.getKeyword() != null ? fname(back.getKeyword()) : "door",
          cmdDoor[scmd],
          scmd == Interpreter.SCMD_CLOSE ? "d" : "ed");
    }
  }

  public static boolean okPick(CharData ch, int keynum, int pickproof, int scmd) {
    int percent;
    int skillLvl;

    if (scmd != Interpreter.SCMD_PICK) {
      return true;
    }

    percent = randNumber(1, 101);
    skillLvl = ch.getSkill(Spells.SKILL_PICK_LOCK) + dexAppSkill[ch.getDex()].pLocks;

    if (keynum == NOTHING) {
      Comm.sendToChar(ch, "Odd - you can't seem to find a keyhole.\r\n");
    } else if (pickproof != 0) {
      Comm.sendToChar(ch, "It resists your attempts to pick it.\r\n");
    } else if (percent > skillLvl) {
      Comm.sendToChar(ch, "You failed to pick the lock.\r\n");
    } else {
      return true;
    }

    return false;
  }

  private static boolean DOOR_IS_OPENABLE(CharData ch, ObjData obj, Direction door) {
    return obj != null
        ? ((obj.getType() == ItemType.CONTAINER) && obj.isContainerFlagged(ContainerFlag.CLOSEABLE))
        : (ch.exit(door).isFlagged(ExitFlag.ISDOOR));
  }

  private static boolean DOOR_IS_OPEN(CharData ch, ObjData obj, Direction door) {
    return obj != null
        ? (!obj.isContainerFlagged(ContainerFlag.CLOSED))
        : (!ch.exit(door).isFlagged(ExitFlag.CLOSED));
  }

  private static boolean DOOR_IS_UNLOCKED(CharData ch, ObjData obj, Direction door) {
    return obj != null
        ? (!obj.isContainerFlagged(ContainerFlag.LOCKED))
        : (!ch.exit(door).isFlagged(ExitFlag.LOCKED));
  }

  private static boolean DOOR_IS_PICKPROOF(CharData ch, ObjData obj, Direction door) {
    return obj != null
        ? (obj.isContainerFlagged(ContainerFlag.PICKPROOF))
        : (ch.exit(door).isFlagged(ExitFlag.PICKPROOF));
  }

  private static boolean DOOR_IS_CLOSED(CharData ch, ObjData obj, Direction door) {
    return !DOOR_IS_OPEN(ch, obj, door);
  }

  private static boolean DOOR_IS_LOCKED(CharData ch, ObjData obj, Direction door) {
    return !DOOR_IS_UNLOCKED(ch, obj, door);
  }

  private static int DOOR_KEY(CharData ch, ObjData obj, Direction door) {
    return obj != null ? obj.getVal(2) : ch.exit(door).getKey();
  }

  public static void doGenDoor(CharData ch, String argument, Command cmd, int subcmd) {
    Direction door = null;
    int keynum;
    StringBuilder type = new StringBuilder();
    StringBuilder dir = new StringBuilder();
    ObjData[] obj = new ObjData[1];
    CharData[] victim = new CharData[1];

    argument = Interpreter.skipSpaces(argument);
    if (argument.isEmpty()) {
      Comm.sendToChar(
          ch, "%c%s what?\r\n", UPPER(cmdDoor[subcmd].charAt(0)), cmdDoor[subcmd].substring(1));
      return;
    }
    Interpreter.twoArguments(argument, type, dir);
    if (genericFind(type.toString(), FIND_OBJ_INV | FIND_OBJ_ROOM, ch, victim, obj) == 0) {
      door = findDoor(ch, type.toString(), dir.toString(), cmdDoor[subcmd]);
    }

    ObjData o = obj[0];
    if ((o != null) || (door != null)) {
      keynum = DOOR_KEY(ch, o, door);
      if (!(DOOR_IS_OPENABLE(ch, o, door))) {
        Comm.act("You can't $F that!", false, ch, null, cmdDoor[subcmd], Comm.TO_CHAR);
      } else if (!DOOR_IS_OPEN(ch, o, door) && IS_SET(flagsDoor[subcmd], NEED_OPEN)) {
        Comm.sendToChar(ch, "But it's already closed!\r\n");
      } else if (!DOOR_IS_CLOSED(ch, o, door) && IS_SET(flagsDoor[subcmd], NEED_CLOSED)) {
        Comm.sendToChar(ch, "But it's currently open!\r\n");
      } else if (!(DOOR_IS_LOCKED(ch, o, door)) && IS_SET(flagsDoor[subcmd], NEED_LOCKED)) {
        Comm.sendToChar(ch, "Oh.. it wasn't locked, after all..\r\n");
      } else if (!(DOOR_IS_UNLOCKED(ch, o, door)) && IS_SET(flagsDoor[subcmd], NEED_UNLOCKED)) {
        Comm.sendToChar(ch, "It seems to be locked.\r\n");
      } else if (!hasKey(ch, keynum)
          && (ch.getLevel() < LVL_GOD)
          && ((subcmd == Interpreter.SCMD_LOCK) || (subcmd == Interpreter.SCMD_UNLOCK))) {
        Comm.sendToChar(ch, "You don't seem to have the proper key.\r\n");
      } else if (okPick(ch, keynum, DOOR_IS_PICKPROOF(ch, o, door) ? 1 : 0, subcmd)) {
        doDoorcmd(ch, o, door, subcmd);
      }
    }
  }

  public static void doEnter(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    Interpreter.oneArgument(argument, buf);

    if (buf.length() > 0) {
      /* an argument was supplied, search for door keyword */
      for (Direction door : Direction.values()) {
        if (ch.exit(door) != null) {
          if (ch.exit(door).getKeyword() != null) {
            if (strCmp(ch.exit(door).getKeyword(), buf.toString()) == 0) {
              performMove(ch, door, true);
              return;
            }
          }
        }
      }
      Comm.sendToChar(ch, "There is no %s here.\r\n", buf);
    } else if (game.world[ch.getInRoom()].isFlagged(RoomFlag.INDOORS)) {
      Comm.sendToChar(ch, "You are already indoors.\r\n");
    } else {
      /* try to locate an entrance */
      for (Direction door : Direction.values()) {
        if (ch.exit(door) != null) {
          if (ch.exit(door).getToRoom() != NOWHERE) {
            if (!ch.exit(door).isFlagged(ExitFlag.CLOSED)
                && game.world[ch.exit(door).getToRoom()].isFlagged(RoomFlag.INDOORS)) {
              performMove(ch, door, true);
              return;
            }
          }
        }
      }
      Comm.sendToChar(ch, "You can't seem to find anything to enter.\r\n");
    }
  }

  public static void doLeave(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.outside()) {
      Comm.sendToChar(ch, "You are outside.. where do you want to go?\r\n");
    } else {
      for (Direction door : Direction.values()) {
        if (ch.exit(door) != null) {
          if (ch.exit(door).getToRoom() != NOWHERE) {
            if (!ch.exit(door).isFlagged(ExitFlag.CLOSED)
                && !game.world[ch.exit(door).getToRoom()].isFlagged(RoomFlag.INDOORS)) {
              performMove(ch, door, true);
              return;
            }
          }
        }
      }
      Comm.sendToChar(ch, "I see no obvious exits to the outside.\r\n");
    }
  }

  public static void doStand(CharData ch, String argument, Command cmd, int subcmd) {
    switch (ch.getPos()) {
      case STANDING:
        Comm.sendToChar(ch, "You are already standing.\r\n");
        break;
      case SITTING:
        Comm.sendToChar(ch, "You stand up.\r\n");
        Comm.act("$n clambers to $s feet.", true, ch, null, null, Comm.TO_ROOM);
        /* Will be sitting after a successful bash and may still be fighting. */
        ch.setPos(ch.getFighting() != null ? Position.FIGHTING : Position.STANDING);
        break;
      case RESTING:
        Comm.sendToChar(ch, "You stop resting, and stand up.\r\n");
        Comm.act("$n stops resting, and clambers on $s feet.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.STANDING);
        break;
      case SLEEPING:
        Comm.sendToChar(ch, "You have to wake up first!\r\n");
        break;
      case FIGHTING:
        Comm.sendToChar(ch, "Do you not consider fighting as standing?\r\n");
        break;
      default:
        Comm.sendToChar(ch, "You stop floating around, and put your feet on the ground.\r\n");
        Comm.act(
            "$n stops floating around, and puts $s feet on the ground.",
            true,
            ch,
            null,
            null,
            Comm.TO_ROOM);
        ch.setPos(Position.STANDING);
        break;
    }
  }

  public static void doSit(CharData ch, String argument, Command cmd, int subcmd) {
    switch (ch.getPos()) {
      case STANDING:
        Comm.sendToChar(ch, "You sit down.\r\n");
        Comm.act("$n sits down.", false, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SITTING);
        break;
      case SITTING:
        Comm.sendToChar(ch, "You're sitting already.\r\n");
        break;
      case RESTING:
        Comm.sendToChar(ch, "You stop resting, and sit up.\r\n");
        Comm.act("$n stops resting.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SITTING);
        break;
      case SLEEPING:
        Comm.sendToChar(ch, "You have to wake up first.\r\n");
        break;
      case FIGHTING:
        Comm.sendToChar(ch, "Sit down while fighting? Are you MAD?\r\n");
        break;
      default:
        Comm.sendToChar(ch, "You stop floating around, and sit down.\r\n");
        Comm.act("$n stops floating around, and sits down.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SITTING);
        break;
    }
  }

  public static void doRest(CharData ch, String argument, Command cmd, int subcmd) {
    switch (ch.getPos()) {
      case STANDING:
        Comm.sendToChar(ch, "You sit down and rest your tired bones.\r\n");
        Comm.act("$n sits down and rests.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.RESTING);
        break;
      case SITTING:
        Comm.sendToChar(ch, "You rest your tired bones.\r\n");
        Comm.act("$n rests.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.RESTING);
        break;
      case RESTING:
        Comm.sendToChar(ch, "You are already resting.\r\n");
        break;
      case SLEEPING:
        Comm.sendToChar(ch, "You have to wake up first.\r\n");
        break;
      case FIGHTING:
        Comm.sendToChar(ch, "Rest while fighting?  Are you MAD?\r\n");
        break;
      default:
        Comm.sendToChar(ch, "You stop floating around, and stop to rest your tired bones.\r\n");
        Comm.act("$n stops floating around, and rests.", false, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SITTING);
        break;
    }
  }

  public static void doSleep(CharData ch, String argument, Command cmd, int subcmd) {
    switch (ch.getPos()) {
      case STANDING:
      case SITTING:
      case RESTING:
        Comm.sendToChar(ch, "You go to sleep.\r\n");
        Comm.act("$n lies down and falls asleep.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SLEEPING);
        break;
      case SLEEPING:
        Comm.sendToChar(ch, "You are already sound asleep.\r\n");
        break;
      case FIGHTING:
        Comm.sendToChar(ch, "Sleep while fighting?  Are you MAD?\r\n");
        break;
      default:
        Comm.sendToChar(ch, "You stop floating around, and lie down to sleep.\r\n");
        Comm.act(
            "$n stops floating around, and lie down to sleep.", true, ch, null, null, Comm.TO_ROOM);
        ch.setPos(Position.SLEEPING);
        break;
    }
  }

  public static void doWake(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    boolean self = false;

    Interpreter.oneArgument(argument, arg);
    if (arg.length() > 0) {
      if (ch.getPos() == Position.SLEEPING) {
        Comm.sendToChar(ch, "Maybe you should wake yourself up first.\r\n");
      } else if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
        Comm.sendToChar(ch, "%s", Config.NOPERSON);
      } else if (vict == ch) {
        self = true;
      } else if (vict.isAwake()) {
        Comm.act("$E is already awake.", false, ch, null, vict, Comm.TO_CHAR);
      } else if (vict.isAffectFlagged(AffectFlag.SLEEP)) {
        Comm.act("You can't wake $M up!", false, ch, null, vict, Comm.TO_CHAR);
      } else if (vict.getPos().isBelow(Position.SLEEPING)) {
        Comm.act("$E's in pretty bad shape!", false, ch, null, vict, Comm.TO_CHAR);
      } else {
        Comm.act("You wake $M up.", false, ch, null, vict, Comm.TO_CHAR);
        Comm.act("You are awakened by $n.", false, vict, null, ch, Comm.TO_VICT | Comm.TO_SLEEP);
        vict.setPos(Position.SITTING);
      }
      if (!self) {
        return;
      }
    }
    if (ch.isAffectFlagged(AffectFlag.SLEEP)) {
      Comm.sendToChar(ch, "You can't wake up!\r\n");
    } else if (ch.getPos().isAbove(Position.SLEEPING)) {
      Comm.sendToChar(ch, "You are already awake...\r\n");
    } else {
      Comm.sendToChar(ch, "You awaken, and sit up.\r\n");
      Comm.act("$n awakens.", true, ch, null, null, Comm.TO_ROOM);
      ch.setPos(Position.SITTING);
    }
  }

  public static void doFollow(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData leader;

    Interpreter.oneArgument(argument, buf);

    if (buf.length() > 0) {
      if ((leader = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
        Comm.sendToChar(ch, "%s", Config.NOPERSON);
        return;
      }
    } else {
      Comm.sendToChar(ch, "Whom do you wish to follow?\r\n");
      return;
    }

    if (ch.getMaster() == leader) {
      Comm.act("You are already following $M.", false, ch, null, leader, Comm.TO_CHAR);
      return;
    }
    if (ch.isAffectFlagged(AffectFlag.CHARM) && (ch.getMaster() != null)) {
      Comm.act(
          "But you only feel like following $N!", false, ch, null, ch.getMaster(), Comm.TO_CHAR);
    } else {
      /* Not Charmed follow person */
      if (leader == ch) {
        if (ch.getMaster() == null) {
          Comm.sendToChar(ch, "You are already following yourself.\r\n");
          return;
        }
        stopFollower(ch);
      } else {
        if (circleFollow(ch, leader)) {
          Comm.sendToChar(ch, "Sorry, but following in loops is not allowed.\r\n");
          return;
        }
        if (ch.getMaster() != null) {
          stopFollower(ch);
        }
        ch.removeAffectFlag(AffectFlag.GROUP);
        addFollower(ch, leader);
      }
    }
  }
}
