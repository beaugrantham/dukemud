// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spec_assign.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spec_assign.c                                 Part of CircleMUD *
// *  Usage: Functions to assign function pointers to objs/mobs/rooms        *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Db.realMobile;
import static com.dukemud.Db.realObject;
import static com.dukemud.Db.realRoom;
import static com.dukemud.Game.game;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.log;

import com.dukemud.Structs.Special;
import com.dukemud.type.RoomFlag;

/** Port of spec_assign.c: functions to assign function pointers to objs/mobs/rooms. */
public final class SpecAssign {
  private SpecAssign() {}

  /**
   * Test hook (no C counterpart): when set, assign_mobiles/objects/rooms assign nothing, like a C
   * server with those calls patched out.
   */
  public static boolean disabled = false;

  /* functions to perform assignments */

  public static void ASSIGNMOB(int mob, Special fname) {
    int rnum;

    if ((rnum = realMobile(mob)) != NOBODY) {
      game.mobIndex[rnum].func = fname;
    } else if (game.miniMud == 0) {
      log("SYSERR: Attempt to assign spec to non-existant mob #%d", mob);
    }
  }

  public static void ASSIGNOBJ(int obj, Special fname) {
    int rnum;

    if ((rnum = realObject(obj)) != NOTHING) {
      game.objIndex[rnum].func = fname;
    } else if (game.miniMud == 0) {
      log("SYSERR: Attempt to assign spec to non-existant obj #%d", obj);
    }
  }

  public static void ASSIGNROOM(int room, Special fname) {
    int rnum;

    if ((rnum = realRoom(room)) != NOWHERE) {
      game.world[rnum].setFunc(fname);
    } else if (game.miniMud == 0) {
      log("SYSERR: Attempt to assign spec to non-existant room #%d", room);
    }
  }

  /* ********************************************************************
   *  Assignments                                                        *
   ******************************************************************** */

  /* assign special procedures to mobiles */
  public static void assignMobiles() {
    if (disabled) {
      return;
    }
    Castle.assignKingsCastle();

    ASSIGNMOB(1, SpecProcs.puff);

    /* Immortal Zone */
    ASSIGNMOB(1200, ObjSave.receptionist);
    ASSIGNMOB(1201, Mail.postmaster);
    ASSIGNMOB(1202, SpecProcs.janitor);

    /* Midgaard */
    ASSIGNMOB(3005, ObjSave.receptionist);
    ASSIGNMOB(3010, Mail.postmaster);
    ASSIGNMOB(3020, SpecProcs.guild);
    ASSIGNMOB(3021, SpecProcs.guild);
    ASSIGNMOB(3022, SpecProcs.guild);
    ASSIGNMOB(3023, SpecProcs.guild);
    ASSIGNMOB(3024, SpecProcs.guildGuard);
    ASSIGNMOB(3025, SpecProcs.guildGuard);
    ASSIGNMOB(3026, SpecProcs.guildGuard);
    ASSIGNMOB(3027, SpecProcs.guildGuard);
    ASSIGNMOB(3059, SpecProcs.cityguard);
    ASSIGNMOB(3060, SpecProcs.cityguard);
    ASSIGNMOB(3061, SpecProcs.janitor);
    ASSIGNMOB(3062, SpecProcs.fido);
    ASSIGNMOB(3066, SpecProcs.fido);
    ASSIGNMOB(3067, SpecProcs.cityguard);
    ASSIGNMOB(3068, SpecProcs.janitor);
    ASSIGNMOB(3095, ObjSave.cryogenicist);
    ASSIGNMOB(3105, SpecProcs.mayor);

    /* MORIA */
    ASSIGNMOB(4000, SpecProcs.snake);
    ASSIGNMOB(4001, SpecProcs.snake);
    ASSIGNMOB(4053, SpecProcs.snake);
    ASSIGNMOB(4100, SpecProcs.magicUser);
    ASSIGNMOB(4102, SpecProcs.snake);
    ASSIGNMOB(4103, SpecProcs.thief);

    /* Redferne's */
    ASSIGNMOB(7900, SpecProcs.cityguard);

    /* PYRAMID */
    ASSIGNMOB(5300, SpecProcs.snake);
    ASSIGNMOB(5301, SpecProcs.snake);
    ASSIGNMOB(5304, SpecProcs.thief);
    ASSIGNMOB(5305, SpecProcs.thief);
    ASSIGNMOB(5309, SpecProcs.magicUser); /* should breath fire */
    ASSIGNMOB(5311, SpecProcs.magicUser);
    ASSIGNMOB(5313, SpecProcs.magicUser); /* should be a cleric */
    ASSIGNMOB(5314, SpecProcs.magicUser); /* should be a cleric */
    ASSIGNMOB(5315, SpecProcs.magicUser); /* should be a cleric */
    ASSIGNMOB(5316, SpecProcs.magicUser); /* should be a cleric */
    ASSIGNMOB(5317, SpecProcs.magicUser);

    /* High Tower Of Sorcery */
    ASSIGNMOB(2501, SpecProcs.magicUser); /* should likely be cleric */
    ASSIGNMOB(2504, SpecProcs.magicUser);
    ASSIGNMOB(2507, SpecProcs.magicUser);
    ASSIGNMOB(2508, SpecProcs.magicUser);
    ASSIGNMOB(2510, SpecProcs.magicUser);
    ASSIGNMOB(2511, SpecProcs.thief);
    ASSIGNMOB(2514, SpecProcs.magicUser);
    ASSIGNMOB(2515, SpecProcs.magicUser);
    ASSIGNMOB(2516, SpecProcs.magicUser);
    ASSIGNMOB(2517, SpecProcs.magicUser);
    ASSIGNMOB(2518, SpecProcs.magicUser);
    ASSIGNMOB(2520, SpecProcs.magicUser);
    ASSIGNMOB(2521, SpecProcs.magicUser);
    ASSIGNMOB(2522, SpecProcs.magicUser);
    ASSIGNMOB(2523, SpecProcs.magicUser);
    ASSIGNMOB(2524, SpecProcs.magicUser);
    ASSIGNMOB(2525, SpecProcs.magicUser);
    ASSIGNMOB(2526, SpecProcs.magicUser);
    ASSIGNMOB(2527, SpecProcs.magicUser);
    ASSIGNMOB(2528, SpecProcs.magicUser);
    ASSIGNMOB(2529, SpecProcs.magicUser);
    ASSIGNMOB(2530, SpecProcs.magicUser);
    ASSIGNMOB(2531, SpecProcs.magicUser);
    ASSIGNMOB(2532, SpecProcs.magicUser);
    ASSIGNMOB(2533, SpecProcs.magicUser);
    ASSIGNMOB(2534, SpecProcs.magicUser);
    ASSIGNMOB(2536, SpecProcs.magicUser);
    ASSIGNMOB(2537, SpecProcs.magicUser);
    ASSIGNMOB(2538, SpecProcs.magicUser);
    ASSIGNMOB(2540, SpecProcs.magicUser);
    ASSIGNMOB(2541, SpecProcs.magicUser);
    ASSIGNMOB(2548, SpecProcs.magicUser);
    ASSIGNMOB(2549, SpecProcs.magicUser);
    ASSIGNMOB(2552, SpecProcs.magicUser);
    ASSIGNMOB(2553, SpecProcs.magicUser);
    ASSIGNMOB(2554, SpecProcs.magicUser);
    ASSIGNMOB(2556, SpecProcs.magicUser);
    ASSIGNMOB(2557, SpecProcs.magicUser);
    ASSIGNMOB(2559, SpecProcs.magicUser);
    ASSIGNMOB(2560, SpecProcs.magicUser);
    ASSIGNMOB(2562, SpecProcs.magicUser);
    ASSIGNMOB(2564, SpecProcs.magicUser);

    /* SEWERS */
    ASSIGNMOB(7006, SpecProcs.snake);
    ASSIGNMOB(7009, SpecProcs.magicUser);
    ASSIGNMOB(7200, SpecProcs.magicUser);
    ASSIGNMOB(7201, SpecProcs.magicUser);
    ASSIGNMOB(7202, SpecProcs.magicUser);

    /* FOREST */
    ASSIGNMOB(6112, SpecProcs.magicUser);
    ASSIGNMOB(6113, SpecProcs.snake);
    ASSIGNMOB(6114, SpecProcs.magicUser);
    ASSIGNMOB(6115, SpecProcs.magicUser);
    ASSIGNMOB(6116, SpecProcs.magicUser); /* should be a cleric */
    ASSIGNMOB(6117, SpecProcs.magicUser);

    /* ARACHNOS */
    ASSIGNMOB(6302, SpecProcs.magicUser);
    ASSIGNMOB(6309, SpecProcs.magicUser);
    ASSIGNMOB(6312, SpecProcs.magicUser);
    ASSIGNMOB(6314, SpecProcs.magicUser);
    ASSIGNMOB(6315, SpecProcs.magicUser);

    /* Desert */
    ASSIGNMOB(5004, SpecProcs.magicUser);
    ASSIGNMOB(5005, SpecProcs.guildGuard); /* brass dragon */
    ASSIGNMOB(5010, SpecProcs.magicUser);
    ASSIGNMOB(5014, SpecProcs.magicUser);

    /* Drow City */
    ASSIGNMOB(5103, SpecProcs.magicUser);
    ASSIGNMOB(5104, SpecProcs.magicUser);
    ASSIGNMOB(5107, SpecProcs.magicUser);
    ASSIGNMOB(5108, SpecProcs.magicUser);

    /* Old Thalos */
    ASSIGNMOB(5200, SpecProcs.magicUser);
    ASSIGNMOB(5201, SpecProcs.magicUser);
    ASSIGNMOB(5209, SpecProcs.magicUser);

    /* New Thalos */
    /* 5481 - Cleric (or Mage... but he IS a high priest... *shrug*) */
    ASSIGNMOB(5404, ObjSave.receptionist);
    ASSIGNMOB(5421, SpecProcs.magicUser);
    ASSIGNMOB(5422, SpecProcs.magicUser);
    ASSIGNMOB(5423, SpecProcs.magicUser);
    ASSIGNMOB(5424, SpecProcs.magicUser);
    ASSIGNMOB(5425, SpecProcs.magicUser);
    ASSIGNMOB(5426, SpecProcs.magicUser);
    ASSIGNMOB(5427, SpecProcs.magicUser);
    ASSIGNMOB(5428, SpecProcs.magicUser);
    ASSIGNMOB(5434, SpecProcs.cityguard);
    ASSIGNMOB(5440, SpecProcs.magicUser);
    ASSIGNMOB(5455, SpecProcs.magicUser);
    ASSIGNMOB(5461, SpecProcs.cityguard);
    ASSIGNMOB(5462, SpecProcs.cityguard);
    ASSIGNMOB(5463, SpecProcs.cityguard);
    ASSIGNMOB(5482, SpecProcs.cityguard);
    /*
    5400 - Guildmaster (Mage)
    5401 - Guildmaster (Cleric)
    5402 - Guildmaster (Warrior)
    5403 - Guildmaster (Thief)
    5456 - Guildguard (Mage)
    5457 - Guildguard (Cleric)
    5458 - Guildguard (Warrior)
    5459 - Guildguard (Thief)
    */

    /* ROME */
    ASSIGNMOB(12009, SpecProcs.magicUser);
    ASSIGNMOB(12018, SpecProcs.cityguard);
    ASSIGNMOB(12020, SpecProcs.magicUser);
    ASSIGNMOB(12021, SpecProcs.cityguard);
    ASSIGNMOB(12025, SpecProcs.magicUser);
    ASSIGNMOB(12030, SpecProcs.magicUser);
    ASSIGNMOB(12031, SpecProcs.magicUser);
    ASSIGNMOB(12032, SpecProcs.magicUser);

    /* King Welmar's Castle (not covered in castle.c) */
    ASSIGNMOB(15015, SpecProcs.thief); /* Ergan... have a better idea? */
    ASSIGNMOB(15032, SpecProcs.magicUser); /* Pit Fiend, have something better?  Use it */

    /* DWARVEN KINGDOM */
    ASSIGNMOB(6500, SpecProcs.cityguard);
    ASSIGNMOB(6502, SpecProcs.magicUser);
    ASSIGNMOB(6509, SpecProcs.magicUser);
    ASSIGNMOB(6516, SpecProcs.magicUser);
  }

  /* assign special procedures to objects */
  public static void assignObjects() {
    if (disabled) {
      return;
    }
    ASSIGNOBJ(3096, Boards.genBoard); /* social board */
    ASSIGNOBJ(3097, Boards.genBoard); /* freeze board */
    ASSIGNOBJ(3098, Boards.genBoard); /* immortal board */
    ASSIGNOBJ(3099, Boards.genBoard); /* mortal board */

    ASSIGNOBJ(3034, SpecProcs.bank); /* atm */
    ASSIGNOBJ(3036, SpecProcs.bank); /* cashcard */
  }

  /* assign special procedures to rooms */
  public static void assignRooms() {
    if (disabled) {
      return;
    }
    int i;

    ASSIGNROOM(3030, SpecProcs.dump);
    ASSIGNROOM(3031, SpecProcs.petShops);

    if (Config.dtsAreDumps != 0) {
      for (i = 0; i <= game.topOfWorld; i++) {
        if (game.world[i].isFlagged(RoomFlag.DEATH)) {
          game.world[i].setFunc(SpecProcs.dump);
        }
      }
    }
  }
}
