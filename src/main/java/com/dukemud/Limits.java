// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): limits.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: limits.c                                      Part of CircleMUD *
// *  Usage: limits & gain funcs for HMV, exp, hunger/thirst, idle time      *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Structs.DRUNK;
import static com.dukemud.Structs.FULL;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.MAX_TITLE_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.THIRST;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.CMP;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.age;
import static com.dukemud.Utils.coreDump;
import static com.dukemud.Utils.mudlog;

import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.Sex;

/** Port of CircleMUD 3.1 limits.c (set_title lives here too). */
public final class Limits {
  private Limits() {}

  public static void setTitle(CharData ch, String title) {
    if (title == null) {
      if (ch.getSex() == Sex.FEMALE) {
        title = PlayerClass.titleFemale(ch.getCharClass(), ch.getLevel());
      } else {
        title = PlayerClass.titleMale(ch.getCharClass(), ch.getLevel());
      }
    }

    if (title.length() > MAX_TITLE_LENGTH) {
      title = title.substring(0, MAX_TITLE_LENGTH);
    }

    ch.setTitle(title);
  }

  public static void runAutowiz() {
    if (Config.useAutowiz) {
      String buf =
          Printf.format(
              "nice ../bin/autowiz %d %s %d %s %d &",
              Config.minWizlistLev,
              Db.WIZLIST_FILE,
              LVL_IMMORT,
              Db.IMMLIST_FILE,
              (int) ProcessHandle.current().pid());

      mudlog(CMP, LVL_IMMORT, false, "Initiating autowiz.");
      try {
        new ProcessBuilder("sh", "-c", buf)
            .directory(CFile.cwd != null ? new java.io.File(CFile.cwd) : null)
            .inheritIO()
            .start()
            .waitFor();
      } catch (Exception e) {
        /* system() failing is ignored in C as well */
      }
      Db.rebootWizlists();
    }
  }

  public static void gainExp(CharData ch, int gain) {
    boolean isAltered = false;
    int numLevels = 0;

    if (!ch.isNpc() && ((ch.getLevel() < 1 || ch.getLevel() >= LVL_IMMORT))) {
      return;
    }

    if (ch.isNpc()) {
      ch.setExp(ch.getExp() + gain);
      return;
    }
    if (gain > 0) {
      gain = MIN(Config.maxExpGain, gain); /* put a cap on the max gain per kill */
      ch.setExp(ch.getExp() + gain);
      while (ch.getLevel() < LVL_IMMORT - Config.immortLevelOk
          && ch.getExp() >= PlayerClass.levelExp(ch.getCharClass(), ch.getLevel() + 1)) {
        ch.setLevel(ch.getLevel() + 1);
        numLevels++;
        PlayerClass.advanceLevel(ch);
        isAltered = true;
      }

      if (isAltered) {
        mudlog(
            BRF,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s advanced %d level%s to level %d.",
            ch.getName(),
            numLevels,
            numLevels == 1 ? "" : "s",
            ch.getLevel());
        if (numLevels == 1) {
          Comm.sendToChar(ch, "You rise a level!\r\n");
        } else {
          Comm.sendToChar(ch, "You rise %d levels!\r\n", numLevels);
        }
        setTitle(ch, null);
        if (ch.getLevel() >= LVL_IMMORT) {
          runAutowiz();
        }
      }
    } else if (gain < 0) {
      gain = MAX(-Config.maxExpLoss, gain); /* Cap max exp lost per death */
      ch.setExp(ch.getExp() + gain);
      if (ch.getExp() < 0) {
        ch.setExp(0);
      }
    }
  }

  public static void gainExpRegardless(CharData ch, int gain) {
    boolean isAltered = false;
    int numLevels = 0;

    ch.setExp(ch.getExp() + gain);
    if (ch.getExp() < 0) {
      ch.setExp(0);
    }

    if (!ch.isNpc()) {
      while (ch.getLevel() < LVL_IMPL
          && ch.getExp() >= PlayerClass.levelExp(ch.getCharClass(), ch.getLevel() + 1)) {
        ch.setLevel(ch.getLevel() + 1);
        numLevels++;
        PlayerClass.advanceLevel(ch);
        isAltered = true;
      }

      if (isAltered) {
        mudlog(
            BRF,
            MAX(LVL_IMMORT, ch.getInvisLevel()),
            true,
            "%s advanced %d level%s to level %d.",
            ch.getName(),
            numLevels,
            numLevels == 1 ? "" : "s",
            ch.getLevel());
        if (numLevels == 1) {
          Comm.sendToChar(ch, "You rise a level!\r\n");
        } else {
          Comm.sendToChar(ch, "You rise %d levels!\r\n", numLevels);
        }
        setTitle(ch, null);
        if (ch.getLevel() >= LVL_IMMORT) {
          runAutowiz();
        }
      }
    }
  }

  public static void gainCondition(CharData ch, int condition, int value) {
    boolean intoxicated;

    if (ch.isNpc() || ch.getCond(condition) == -1) /* No change */ {
      return;
    }

    intoxicated = (ch.getCond(DRUNK) > 0);

    ch.setCond(condition, ch.getCond(condition) + value);

    ch.setCond(condition, Math.max(0, ch.getCond(condition)));
    ch.setCond(condition, Math.min(24, ch.getCond(condition)));

    if (ch.getCond(condition) != 0 || ch.isPlayerFlagged(PlayerFlag.WRITING)) {
      return;
    }

    switch (condition) {
      case FULL:
        Comm.sendToChar(ch, "You are hungry.\r\n");
        break;
      case THIRST:
        Comm.sendToChar(ch, "You are thirsty.\r\n");
        break;
      case DRUNK:
        if (intoxicated) {
          Comm.sendToChar(ch, "You are now sober.\r\n");
        }
        break;
      default:
        break;
    }
  }

  /* When age < 15 return the value p0 */
  /* When age in 15..29 calculate the line between p1 & p2 */
  /* When age in 30..44 calculate the line between p2 & p3 */
  /* When age in 45..59 calculate the line between p3 & p4 */
  /* When age in 60..79 calculate the line between p4 & p5 */
  /* When age >= 80 return the value p6 */
  public static int graf(int grafage, int p0, int p1, int p2, int p3, int p4, int p5, int p6) {
    if (grafage < 15) {
      return (p0);
    } /* < 15   */ else if (grafage <= 29) {
      return (p1 + (((grafage - 15) * (p2 - p1)) / 15));
    } /* 15..29 */ else if (grafage <= 44) {
      return (p2 + (((grafage - 30) * (p3 - p2)) / 15));
    } /* 30..44 */ else if (grafage <= 59) {
      return (p3 + (((grafage - 45) * (p4 - p3)) / 15));
    } /* 45..59 */ else if (grafage <= 79) {
      return (p4 + (((grafage - 60) * (p5 - p4)) / 20));
    } /* 60..79 */ else {
      return (p6);
    } /* >= 80 */
  }

  /* manapoint gain pr. game hour */
  public static int manaGain(CharData ch) {
    int gain;

    if (ch.isNpc()) {
      /* Neat and fast */
      gain = ch.getLevel();
    } else {
      gain = graf(age(ch).getYear(), 4, 8, 12, 16, 12, 10, 8);

      /* Position calculations    */
      switch (ch.getPos()) {
        case SLEEPING:
          gain *= 2;
          break;
        case RESTING:
          gain += (gain / 2); /* Divide by 2 */
          break;
        case SITTING:
          gain += (gain / 4); /* Divide by 4 */
          break;
        default:
          break;
      }

      if (ch.isMagicUser() || ch.isCleric()) {
        gain *= 2;
      }

      if ((ch.getCond(FULL) == 0) || (ch.getCond(THIRST) == 0)) {
        gain /= 4;
      }
    }

    if (ch.isAffectFlagged(AffectFlag.POISON)) {
      gain /= 4;
    }

    return (gain);
  }

  /* Hitpoint gain pr. game hour */
  public static int hitGain(CharData ch) {
    int gain;

    if (ch.isNpc()) {
      /* Neat and fast */
      gain = ch.getLevel();
    } else {
      gain = graf(age(ch).getYear(), 8, 12, 20, 32, 16, 10, 4);

      /* Position calculations    */
      switch (ch.getPos()) {
        case SLEEPING:
          gain += (gain / 2); /* Divide by 2 */
          break;
        case RESTING:
          gain += (gain / 4); /* Divide by 4 */
          break;
        case SITTING:
          gain += (gain / 8); /* Divide by 8 */
          break;
        default:
          break;
      }

      if (ch.isMagicUser() || ch.isCleric()) {
        gain /= 2;
      } /* Ouch. */

      if ((ch.getCond(FULL) == 0) || (ch.getCond(THIRST) == 0)) {
        gain /= 4;
      }
    }

    if (ch.isAffectFlagged(AffectFlag.POISON)) {
      gain /= 4;
    }

    return (gain);
  }

  /* move gain pr. game hour */
  public static int moveGain(CharData ch) {
    int gain;

    if (ch.isNpc()) {
      /* Neat and fast */
      gain = ch.getLevel();
    } else {
      gain = graf(age(ch).getYear(), 16, 20, 24, 20, 16, 12, 10);

      /* Position calculations    */
      switch (ch.getPos()) {
        case SLEEPING:
          gain += (gain / 2); /* Divide by 2 */
          break;
        case RESTING:
          gain += (gain / 4); /* Divide by 4 */
          break;
        case SITTING:
          gain += (gain / 8); /* Divide by 8 */
          break;
        default:
          break;
      }

      if ((ch.getCond(FULL) == 0) || (ch.getCond(THIRST) == 0)) {
        gain /= 4;
      }
    }

    if (ch.isAffectFlagged(AffectFlag.POISON)) {
      gain /= 4;
    }

    return (gain);
  }

  public static void checkIdling(CharData ch) {
    ch.getCharSpecials().setTimer(ch.getCharSpecials().getTimer() + 1);
    if (ch.getCharSpecials().getTimer() > Config.idleVoid) {
      if (ch.getWasIn() == NOWHERE && ch.getInRoom() != NOWHERE) {
        ch.setWasIn(ch.getInRoom());
        if (ch.getFighting() != null) {
          Fight.stopFighting(ch.getFighting());
          Fight.stopFighting(ch);
        }
        Comm.act("$n disappears into the void.", true, ch, null, null, Comm.TO_ROOM);
        Comm.sendToChar(ch, "You have been idle, and are pulled into a void.\r\n");
        Db.saveChar(ch);
        ObjSave.crashCrashsave(ch);
        Handler.charFromRoom(ch);
        Handler.charToRoom(ch, 1);
      } else if (ch.getCharSpecials().getTimer() > Config.idleRentTime) {
        if (ch.getInRoom() != NOWHERE) {
          Handler.charFromRoom(ch);
        }
        Handler.charToRoom(ch, 3);
        if (ch.getDesc() != null) {
          ch.getDesc().setState(ConnectionState.DISCONNECT);
          /*
           * For the 'if (d->character)' test in close_socket().
           * -gg 3/1/98 (Happy anniversary.)
           */
          ch.getDesc().setCharacter(null);
          ch.setDesc(null);
        }
        if (Config.freeRent) {
          ObjSave.crashRentsave(ch, 0);
        } else {
          ObjSave.crashIdlesave(ch);
        }
        mudlog(CMP, LVL_GOD, true, "%s force-rented and extracted (idle).", ch.getName());
        Handler.extractChar(ch);
      }
    }
  }

  /* Update PCs, NPCs, and objects */
  public static void pointUpdate() {
    CharData i;
    CharData nextChar;
    ObjData j;
    ObjData nextThing;
    ObjData jj;
    ObjData nextThing2;

    /* characters */
    for (i = game.characterList; i != null; i = nextChar) {
      nextChar = i.getNext();

      gainCondition(i, FULL, -1);
      gainCondition(i, DRUNK, -1);
      gainCondition(i, THIRST, -1);

      if (i.getPos().isAtLeast(Position.STUNNED)) {
        i.setHit(Math.min(i.getHit() + hitGain(i), i.getMaxHit()));
        i.setMana(Math.min(i.getMana() + manaGain(i), i.getMaxMana()));
        i.setMove(Math.min(i.getMove() + moveGain(i), i.getMaxMove()));
        if (i.isAffectFlagged(AffectFlag.POISON)) {
          if (Fight.damage(i, i, 2, Spells.SPELL_POISON) == -1) {
            continue;
          }
        } /* Oops, they died. -gg 6/24/98 */
        if (i.getPos().isAtMost(Position.STUNNED)) {
          Fight.updatePos(i);
        }
      } else if (i.getPos() == Position.INCAP) {
        if (Fight.damage(i, i, 1, Spells.TYPE_SUFFERING) == -1) {
          continue;
        }
      } else if (i.getPos() == Position.MORTALLYW) {
        if (Fight.damage(i, i, 2, Spells.TYPE_SUFFERING) == -1) {
          continue;
        }
      }
      if (!i.isNpc()) {
        Handler.updateCharObjects(i);
        if (i.getLevel() < Config.idleMaxLevel) {
          checkIdling(i);
        }
      }
    }

    /* objects */
    for (j = game.objectList; j != null; j = nextThing) {
      nextThing = j.getNext(); /* Next in object list */

      /* If this is a corpse */
      if (j.isCorpse()) {
        /* timer count down */
        if (j.getTimer() > 0) {
          j.setTimer(j.getTimer() - 1);
        }

        if (j.getTimer() == 0) {

          if (j.getCarriedBy() != null) {
            Comm.act("$p decays in your hands.", false, j.getCarriedBy(), j, null, Comm.TO_CHAR);
          } else if ((j.getInRoom() != NOWHERE)
              && (game.world[j.getInRoom()].getPeople() != null)) {
            Comm.act(
                "A quivering horde of maggots consumes $p.",
                true,
                game.world[j.getInRoom()].getPeople(),
                j,
                null,
                Comm.TO_ROOM);
            Comm.act(
                "A quivering horde of maggots consumes $p.",
                true,
                game.world[j.getInRoom()].getPeople(),
                j,
                null,
                Comm.TO_CHAR);
          }
          for (jj = j.getContains(); jj != null; jj = nextThing2) {
            nextThing2 = jj.getNextContent(); /* Next in inventory */
            Handler.objFromObj(jj);

            if (j.getInObj() != null) {
              Handler.objToObj(jj, j.getInObj());
            } else if (j.getCarriedBy() != null) {
              Handler.objToRoom(jj, j.getCarriedBy().getInRoom());
            } else if (j.getInRoom() != NOWHERE) {
              Handler.objToRoom(jj, j.getInRoom());
            } else {
              coreDump();
            }
          }
          Handler.extractObj(j);
        }
      }
    }
  }
}
