// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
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

import static com.dukemud.Game.game;
import static com.dukemud.Handler.objFromRoom;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.numFollowersCharmed;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.stopFollower;

import com.dukemud.act.ActMovement;
import com.dukemud.act.ActSocial;
import com.dukemud.model.CharData;
import com.dukemud.model.MemoryRec;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;

/** Port of mobact.c: functions for generating intelligent (?) behavior in mobiles. */
public final class MobAct {
  private MobAct() {}

  public static final MobFlag[] MOB_AGGR_TO_ALIGN = {
    MobFlag.AGGR_EVIL, MobFlag.AGGR_NEUTRAL, MobFlag.AGGR_GOOD
  };

  public static void mobileActivity() {
    CharData ch;
    CharData nextCh;
    CharData vict;
    ObjData obj;
    ObjData bestObj;
    Direction door;
    int max;
    boolean found;
    MemoryRec names;

    for (ch = game.characterList; ch != null; ch = nextCh) {
      nextCh = ch.getNext();

      if (!ch.isMob()) {
        continue;
      }

      /* Examine call for special procedure */
      if (ch.isMobFlagged(MobFlag.SPEC) && !game.noSpecials) {
        if (game.mobIndex[ch.getMobRnum()].getFunc() == null) {
          log(
              "SYSERR: %s (#%d): Attempting to call non-existing mob function.",
              ch.getName(), ch.getMobVnum());
          ch.removeMobFlag(MobFlag.SPEC);
        } else {
          String actbuf = "";
          if (game.mobIndex[ch.getMobRnum()].getFunc().call(ch, ch, null, actbuf)) {
            continue;
          } /* go to next char */
        }
      }

      /* If the mob has no specproc, do the default actions */
      if (ch.getFighting() != null || !ch.isAwake()) {
        continue;
      }

      /* Scavenger (picking up objects) */
      if (ch.isMobFlagged(MobFlag.SCAVENGER)) {
        if (game.world[ch.getInRoom()].getContents() != null && randNumber(0, 10) == 0) {
          max = 1;
          bestObj = null;
          for (obj = game.world[ch.getInRoom()].getContents();
              obj != null;
              obj = obj.getNextContent()) {
            if (ch.canGetObj(obj) && obj.getCost() > max) {
              bestObj = obj;
              max = obj.getCost();
            }
          }
          if (bestObj != null) {
            objFromRoom(bestObj);
            objToChar(bestObj, ch);
            Comm.act("$n gets $p.", false, ch, bestObj, null, Comm.TO_ROOM);
          }
        }
      }

      /* Mob Movement */
      if (!ch.isMobFlagged(MobFlag.SENTINEL)
          && (ch.getPos() == Position.STANDING)
          && ((door = Direction.fromValue(randNumber(0, 18))) != null)
          && ch.canGo(door)
          && !game.world[ch.exit(door).getToRoom()].isFlagged(RoomFlag.NOMOB, RoomFlag.DEATH)
          && (!ch.isMobFlagged(MobFlag.STAY_ZONE)
              || (game.world[ch.exit(door).getToRoom()].getZone()
                  == game.world[ch.getInRoom()].getZone()))) {
        ActMovement.performMove(ch, door, true);
      }

      /* Aggressive Mobs */
      if (ch.isMobFlagged(MobFlag.AGGRESSIVE) || ch.isMobFlagged(MOB_AGGR_TO_ALIGN)) {
        found = false;
        for (vict = game.world[ch.getInRoom()].getPeople();
            vict != null && !found;
            vict = vict.getNextInRoom()) {
          if (vict.isNpc() || !ch.canSee(vict) || vict.isPrefFlagged(PrefFlag.NOHASSLE)) {
            continue;
          }

          if (ch.isMobFlagged(MobFlag.WIMPY) && vict.isAwake()) {
            continue;
          }

          if (ch.isMobFlagged(MobFlag.AGGRESSIVE)
              || (ch.isMobFlagged(MobFlag.AGGR_EVIL) && vict.isEvil())
              || (ch.isMobFlagged(MobFlag.AGGR_NEUTRAL) && vict.isNeutral())
              || (ch.isMobFlagged(MobFlag.AGGR_GOOD) && vict.isGood())) {

            /* Can a master successfully control the charmed monster? */
            if (aggressiveMobOnALeash(ch, ch.getMaster(), vict)) {
              continue;
            }

            Fight.hit(ch, vict, Spells.TYPE_UNDEFINED);
            found = true;
          }
        }
      }

      /* Mob Memory */
      if (ch.isMobFlagged(MobFlag.MEMORY) && ch.getMemory() != null) {
        found = false;
        for (vict = game.world[ch.getInRoom()].getPeople();
            vict != null && !found;
            vict = vict.getNextInRoom()) {
          if (vict.isNpc() || !ch.canSee(vict) || vict.isPrefFlagged(PrefFlag.NOHASSLE)) {
            continue;
          }

          for (names = ch.getMemory(); names != null && !found; names = names.getNext()) {
            if (names.getId() != vict.getIdnum()) {
              continue;
            }

            /* Can a master successfully control the charmed monster? */
            if (aggressiveMobOnALeash(ch, ch.getMaster(), vict)) {
              continue;
            }

            found = true;
            Comm.act(
                "'Hey!  You're the fiend that attacked me!!!', exclaims $n.",
                false,
                ch,
                null,
                null,
                Comm.TO_ROOM);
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
      if (ch.isAffectFlagged(AffectFlag.CHARM)
          && ch.getMaster() != null
          && numFollowersCharmed(ch.getMaster()) > (ch.getMaster().getCha() - 2) / 3) {
        if (!aggressiveMobOnALeash(ch, ch.getMaster(), ch.getMaster())) {
          if (ch.canSee(ch.getMaster()) && !ch.getMaster().isPrefFlagged(PrefFlag.NOHASSLE)) {
            Fight.hit(ch, ch.getMaster(), Spells.TYPE_UNDEFINED);
          }
          stopFollower(ch);
        }
      }

      /* Helper Mobs */
      if (ch.isMobFlagged(MobFlag.HELPER)
          && !ch.isAffectFlagged(AffectFlag.BLIND, AffectFlag.CHARM)) {
        found = false;
        for (vict = game.world[ch.getInRoom()].getPeople();
            vict != null && !found;
            vict = vict.getNextInRoom()) {
          if (ch == vict || !vict.isNpc() || vict.getFighting() == null) {
            continue;
          }
          if ((vict.getFighting()).isNpc() || ch == vict.getFighting()) {
            continue;
          }

          Comm.act("$n jumps to the aid of $N!", false, ch, null, vict, Comm.TO_ROOM);
          Fight.hit(ch, vict.getFighting(), Spells.TYPE_UNDEFINED);
          found = true;
        }
      }

      /* Add new mobile actions here */

    } /* end for() */
  }

  /* Mob Memory Routines */

  /* make ch remember victim */
  public static void remember(CharData ch, CharData victim) {
    MemoryRec tmp;
    boolean present = false;

    if (!ch.isNpc() || victim.isNpc() || victim.isPrefFlagged(PrefFlag.NOHASSLE)) {
      return;
    }

    for (tmp = ch.getMemory(); tmp != null && !present; tmp = tmp.getNext()) {
      if (tmp.getId() == victim.getIdnum()) {
        present = true;
      }
    }

    if (!present) {
      tmp = new MemoryRec();
      tmp.setNext(ch.getMemory());
      tmp.setId(victim.getIdnum());
      ch.setMemory(tmp);
    }
  }

  /* make ch forget victim */
  public static void forget(CharData ch, CharData victim) {
    MemoryRec curr;
    MemoryRec prev = null;

    if ((curr = ch.getMemory()) == null) {
      return;
    }

    while (curr != null && curr.getId() != victim.getIdnum()) {
      prev = curr;
      curr = curr.getNext();
    }

    if (curr == null) {
      return;
    } /* person wasn't there at all. */

    if (curr == ch.getMemory()) {
      ch.setMemory(curr.getNext());
    } else {
      prev.setNext(curr.getNext());
    }
  }

  /* erase ch's memory */
  public static void clearMemory(CharData ch) {
    ch.setMemory(null);
  }

  /*
   * An aggressive mobile wants to attack something.  If
   * they're under the influence of mind altering PC, then
   * see if their master can talk them out of it, eye them
   * down, or otherwise intimidate the slave.
   */
  public static boolean aggressiveMobOnALeash(CharData slave, CharData master, CharData attack) {
    int dieroll;

    if (master == null || !slave.isAffectFlagged(AffectFlag.CHARM)) {
      return false;
    }

    if (game.snarlCmd == null) {
      game.snarlCmd = CommandRegistry.find("snarl");
    }

    /* Sit. Down boy! HEEEEeeeel! */
    dieroll = randNumber(1, 20);
    if (dieroll != 1 && (dieroll == 20 || dieroll > 10 - master.getCha() + slave.getInt())) {
      if (game.snarlCmd != null && attack != null && randNumber(0, 3) == 0) {
        String victbuf = attack.getName();
        if (victbuf.length() > MAX_NAME_LENGTH) {
          victbuf = victbuf.substring(0, MAX_NAME_LENGTH);
        }

        ActSocial.doAction(slave, victbuf, game.snarlCmd, 0);
      }

      /* Success! But for how long? Hehe. */
      return true;
    }

    /* So sorry, now you're a player killer... Tsk tsk. */
    return false;
  }
}
