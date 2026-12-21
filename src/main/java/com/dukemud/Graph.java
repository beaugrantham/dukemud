// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): graph.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: graph.c                                       Part of CircleMUD *
// *  Usage: various graph algorithms                                        *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_WORLD;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_OF_DIRS;
import static com.dukemud.Utils.BFS_ALREADY_THERE;
import static com.dukemud.Utils.BFS_ERROR;
import static com.dukemud.Utils.BFS_NO_PATH;
import static com.dukemud.Utils.randNumber;

import com.dukemud.act.ActComm;
import com.dukemud.act.ActMovement;
import com.dukemud.model.CharData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.RoomFlag;

/** Port of graph.c: various graph algorithms (breadth-first search for track and hunting). */
public final class Graph {
  private Graph() {}

  /** struct bfs_queue_struct */
  static final class BfsQueueStruct {
    int room; /* room_rnum */
    int dir; /* char dir */
    BfsQueueStruct next;
  }

  /* Utility macros */
  private static void MARK(int room) {
    game.world[room].setFlag(RoomFlag.BFS_MARK);
  }

  private static void UNMARK(int room) {
    game.world[room].removeFlag(RoomFlag.BFS_MARK);
  }

  private static boolean IS_MARKED(int room) {
    return game.world[room].isFlagged(RoomFlag.BFS_MARK);
  }

  private static int TOROOM(int x, Direction y) {
    return game.world[x].exit(y).getToRoom();
  }

  private static boolean IS_CLOSED(int x, Direction y) {
    return game.world[x].exit(y).isFlagged(ExitFlag.CLOSED);
  }

  public static boolean VALID_EDGE(int x, Direction y) {
    if (game.world[x].exit(y) == null || TOROOM(x, y) == NOWHERE) {
      return false;
    }
    if (!Config.trackThroughDoors && IS_CLOSED(x, y)) {
      return false;
    }
    if (game.world[TOROOM(x, y)].isFlagged(RoomFlag.NOTRACK) || IS_MARKED(TOROOM(x, y))) {
      return false;
    }

    return true;
  }

  public static void bfsEnqueue(int room, int dir) {
    BfsQueueStruct curr = new BfsQueueStruct();
    curr.room = room;
    curr.dir = (byte) dir; /* char dir */
    curr.next = null;

    if (game.queueTail != null) {
      game.queueTail.next = curr;
      game.queueTail = curr;
    } else {
      game.queueHead = game.queueTail = curr;
    }
  }

  public static void bfsDequeue() {
    if ((game.queueHead = game.queueHead.next) == null) {
      game.queueTail = null;
    }
  }

  public static void bfsClearQueue() {
    while (game.queueHead != null) {
      bfsDequeue();
    }
  }

  /*
   * find_first_step: given a source room and a target room, find the first
   * step on the shortest path from the source to the target.
   *
   * Intended usage: in mobile_activity, give a mob a dir to go if they're
   * tracking another mob or a PC.  Or, a 'track' skill for PCs.
   */
  public static int findFirstStep(int src, int target) {
    int currDir;
    int currRoom;

    if (src == NOWHERE || target == NOWHERE || src > game.topOfWorld || target > game.topOfWorld) {
      Utils.log(
          "SYSERR: Illegal value %d or %d passed to find_first_step. (%s)", src, target, "graph.c");
      return (BFS_ERROR);
    }
    if (src == target) {
      return (BFS_ALREADY_THERE);
    }

    /* clear marks first, some OLC systems will save the mark. */
    for (currRoom = 0; currRoom <= game.topOfWorld; currRoom++) {
      UNMARK(currRoom);
    }

    MARK(src);

    /* first, enqueue the first steps, saving which direction we're going. */
    for (Direction d : Direction.values()) {
      if (VALID_EDGE(src, d)) {
        MARK(TOROOM(src, d));
        bfsEnqueue(TOROOM(src, d), d.value());
      }
    }

    /* now, do the classic BFS. */
    while (game.queueHead != null) {
      if (game.queueHead.room == target) {
        currDir = game.queueHead.dir;
        bfsClearQueue();
        return (currDir);
      } else {
        for (Direction d : Direction.values()) {
          if (VALID_EDGE(game.queueHead.room, d)) {
            MARK(TOROOM(game.queueHead.room, d));
            bfsEnqueue(TOROOM(game.queueHead.room, d), game.queueHead.dir);
          }
        }
        bfsDequeue();
      }
    }

    return (BFS_NO_PATH);
  }

  /********************************************************
   * Functions and Commands which use the above functions. *
   ********************************************************/

  public static void doTrack(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    int dir;
    Direction randDir;

    /* The character must have the track skill. */
    if (ch.isNpc() || ch.getSkill(Spells.SKILL_TRACK) == 0) {
      Comm.sendToChar(ch, "You have no idea how.\r\n");
      return;
    }
    Interpreter.oneArgument(argument, arg);
    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Whom are you trying to track?\r\n");
      return;
    }
    /* The person can't see the victim. */
    if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) == null) {
      Comm.sendToChar(ch, "No one is around by that name.\r\n");
      return;
    }
    /* We can't track the victim. */
    if (vict.isAffectFlagged(AffectFlag.NOTRACK)) {
      Comm.sendToChar(ch, "You sense no trail.\r\n");
      return;
    }

    /* 101 is a complete failure, no matter what the proficiency. */
    if (randNumber(0, 101) >= ch.getSkill(Spells.SKILL_TRACK)) {
      int tries = 10;
      /* Find a random direction. :) */
      do {
        randDir = Direction.fromValue(randNumber(0, NUM_OF_DIRS - 1));
      } while (!ch.canGo(randDir) && --tries != 0);
      Comm.sendToChar(ch, "You sense a trail %s from here!\r\n", randDir.displayName());
      return;
    }

    /* They passed the skill check. */
    dir = findFirstStep(ch.getInRoom(), vict.getInRoom());

    switch (dir) {
      case BFS_ERROR:
        Comm.sendToChar(ch, "Hmm.. something seems to be wrong.\r\n");
        break;
      case BFS_ALREADY_THERE:
        Comm.sendToChar(ch, "You're already in the same room!!\r\n");
        break;
      case BFS_NO_PATH:
        Comm.sendToChar(ch, "You can't sense a trail to %s from here.\r\n", vict.himHer());
        break;
      default: /* Success! */
        Comm.sendToChar(ch, "You sense a trail %s from here!\r\n", Direction.NAMES[dir]);
        break;
    }
  }

  public static void huntVictim(CharData ch) {
    int dir;
    boolean found;
    CharData tmp;

    if (ch == null || ch.getHunting() == null || ch.getFighting() != null) {
      return;
    }

    /* make sure the char still exists */
    for (found = false, tmp = game.characterList; tmp != null && !found; tmp = tmp.getNext()) {
      if (ch.getHunting() == tmp) {
        found = true;
      }
    }

    if (!found) {
      String actbuf = "Damn!  My prey is gone!!";

      ActComm.doSay(ch, actbuf, null, 0);
      ch.setHunting(null);
      return;
    }
    if ((dir = findFirstStep(ch.getInRoom(), (ch.getHunting()).getInRoom())) < 0) {
      String buf = Printf.format("Damn!  I lost %s!", (ch.getHunting()).himHer());
      ActComm.doSay(ch, buf, null, 0);
      ch.setHunting(null);
    } else {
      ActMovement.performMove(ch, Direction.fromValue(dir), true);
      if (ch.getInRoom() == (ch.getHunting()).getInRoom()) {
        Fight.hit(ch, ch.getHunting(), Spells.TYPE_UNDEFINED);
      }
    }
  }
}
