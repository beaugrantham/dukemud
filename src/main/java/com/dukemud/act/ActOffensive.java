// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.offensive.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.offensive.c                               Part of CircleMUD *
// *  Usage: player-level commands of an offensive nature                    *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Spells.SKILL_BACKSTAB;
import static com.dukemud.Spells.SKILL_BASH;
import static com.dukemud.Spells.SKILL_KICK;
import static com.dukemud.Spells.SKILL_RESCUE;
import static com.dukemud.Spells.TYPE_HIT;
import static com.dukemud.Spells.TYPE_PIERCE;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.PULSE_VIOLENCE;
import static com.dukemud.Utils.randNumber;

import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.Config;
import com.dukemud.Fight;
import com.dukemud.Interpreter;
import com.dukemud.Limits;
import com.dukemud.Printf;
import com.dukemud.Structs;
import com.dukemud.Utils;
import com.dukemud.model.CharData;
import com.dukemud.model.FollowType;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/** Port of act.offensive.c: player-level commands of an offensive nature. */
public final class ActOffensive {
  private ActOffensive() {}

  public static void doAssist(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData helpee;
    CharData opponent;

    if (ch.getFighting() != null) {
      Comm.sendToChar(ch, "You're already fighting!  How can you assist someone else?\r\n");
      return;
    }
    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Whom do you wish to assist?\r\n");
    } else if ((helpee = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if (helpee == ch) {
      Comm.sendToChar(ch, "You can't help yourself any more than this!\r\n");
    } else {
      /*
       * Hit the same enemy the person you're helping is.
       */
      if (helpee.getFighting() != null) {
        opponent = helpee.getFighting();
      } else {
        for (opponent = game.world[ch.getInRoom()].getPeople();
            opponent != null && (opponent.getFighting() != helpee);
            opponent = opponent.getNextInRoom()) {}
      }

      if (opponent == null) {
        Comm.act("But nobody is fighting $M!", false, ch, null, helpee, Comm.TO_CHAR);
      } else if (!ch.canSee(opponent)) {
        Comm.act("You can't see who is fighting $M!", false, ch, null, helpee, Comm.TO_CHAR);
      } else if (!Config.pkAllowed && !opponent.isNpc()) /* prevent accidental pkill */ {
        Comm.act(
            "Use 'murder' if you really want to attack $N.",
            false,
            ch,
            null,
            opponent,
            Comm.TO_CHAR);
      } else {
        Comm.sendToChar(ch, "You join the fight!\r\n");
        Comm.act("$N assists you!", false, helpee, null, ch, Comm.TO_CHAR);
        Comm.act("$n assists $N.", false, ch, null, helpee, Comm.TO_NOTVICT);
        Fight.hit(ch, opponent, TYPE_UNDEFINED);
      }
    }
  }

  public static void doHit(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;

    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Hit who?\r\n");
    } else if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "They don't seem to be here.\r\n");
    } else if (vict == ch) {
      Comm.sendToChar(ch, "You hit yourself...OUCH!.\r\n");
      Comm.act("$n hits $mself, and says OUCH!", false, ch, null, vict, Comm.TO_ROOM);
    } else if (ch.isAffectFlagged(AffectFlag.CHARM) && (ch.getMaster() == vict)) {
      Comm.act(
          "$N is just such a good friend, you simply can't hit $M.",
          false,
          ch,
          null,
          vict,
          Comm.TO_CHAR);
    } else {
      if (!Config.pkAllowed) {
        if (!vict.isNpc() && !ch.isNpc()) {
          if (subcmd != Interpreter.SCMD_MURDER) {
            Comm.sendToChar(ch, "Use 'murder' to hit another player.\r\n");
            return;
          } else {
            Fight.checkKiller(ch, vict);
          }
        }
        if (ch.isAffectFlagged(AffectFlag.CHARM) && !ch.getMaster().isNpc() && !vict.isNpc()) {
          return;
        } /* you can't order a charmed pet to attack a player */
      }
      if ((ch.getPos() == Position.STANDING) && (vict != ch.getFighting())) {
        Fight.hit(ch, vict, TYPE_UNDEFINED);
        ch.setWaitState(PULSE_VIOLENCE + 2);
      } else {
        Comm.sendToChar(ch, "You do the best you can!\r\n");
      }
    }
  }

  public static void doKill(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;

    if (ch.getLevel() < LVL_IMPL || ch.isNpc()) {
      doHit(ch, argument, cmd, subcmd);
      return;
    }
    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      Comm.sendToChar(ch, "Kill who?\r\n");
    } else {
      if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
        Comm.sendToChar(ch, "They aren't here.\r\n");
      } else if (ch == vict) {
        Comm.sendToChar(ch, "Your mother would be so sad.. :(\r\n");
      } else {
        Comm.act("You chop $M to pieces!  Ah!  The blood!", false, ch, null, vict, Comm.TO_CHAR);
        Comm.act("$N chops you to pieces!", false, vict, null, ch, Comm.TO_CHAR);
        Comm.act("$n brutally slays $N!", false, ch, null, vict, Comm.TO_NOTVICT);
        Fight.rawKill(vict);
      }
    }
  }

  public static void doBackstab(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData vict;
    int percent;
    int prob;

    if (ch.isNpc() || ch.getSkill(SKILL_BACKSTAB) == 0) {
      Comm.sendToChar(ch, "You have no idea how to do that.\r\n");
      return;
    }

    Interpreter.oneArgument(argument, buf);

    if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "Backstab who?\r\n");
      return;
    }
    if (vict == ch) {
      Comm.sendToChar(ch, "How can you sneak up on yourself?\r\n");
      return;
    }
    if (ch.getEq(WearPosition.WIELD) == null) {
      Comm.sendToChar(ch, "You need to wield a weapon to make it a success.\r\n");
      return;
    }
    if ((ch.getEq(WearPosition.WIELD)).getVal(3) != TYPE_PIERCE - TYPE_HIT) {
      Comm.sendToChar(ch, "Only piercing weapons can be used for backstabbing.\r\n");
      return;
    }
    if (vict.getFighting() != null) {
      Comm.sendToChar(ch, "You can't backstab a fighting person -- they're too alert!\r\n");
      return;
    }

    if (vict.isMobFlagged(MobFlag.AWARE) && vict.isAwake()) {
      Comm.act("You notice $N lunging at you!", false, vict, null, ch, Comm.TO_CHAR);
      Comm.act("$e notices you lunging at $m!", false, vict, null, ch, Comm.TO_VICT);
      Comm.act("$n notices $N lunging at $m!", false, vict, null, ch, Comm.TO_NOTVICT);
      Fight.hit(vict, ch, TYPE_UNDEFINED);
      return;
    }

    percent = randNumber(1, 101); /* 101% is a complete failure */
    prob = ch.getSkill(SKILL_BACKSTAB);

    if (vict.isAwake() && (percent > prob)) {
      Fight.damage(ch, vict, 0, SKILL_BACKSTAB);
    } else {
      Fight.hit(ch, vict, SKILL_BACKSTAB);
    }

    ch.setWaitState(2 * PULSE_VIOLENCE);
  }

  public static void doOrder(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder name = new StringBuilder();
    StringBuilder message = new StringBuilder();
    boolean found = false;
    CharData vict;
    FollowType k;

    Interpreter.halfChop(argument, name, message);

    if (name.length() == 0 || message.length() == 0) {
      Comm.sendToChar(ch, "Order who to do what?\r\n");
    } else if ((vict = getCharVis(ch, name.toString(), null, FIND_CHAR_ROOM)) == null
        && !Interpreter.isAbbrev(name.toString(), "followers")) {
      Comm.sendToChar(ch, "That person isn't here.\r\n");
    } else if (ch == vict) {
      Comm.sendToChar(ch, "You obviously suffer from skitzofrenia.\r\n");
    } else {
      if (ch.isAffectFlagged(AffectFlag.CHARM)) {
        Comm.sendToChar(ch, "Your superior would not aprove of you giving orders.\r\n");
        return;
      }
      if (vict != null) {
        String buf = Printf.format("$N orders you to '%s'", message);
        Comm.act(buf, false, vict, null, ch, Comm.TO_CHAR);
        Comm.act("$n gives $N an order.", false, ch, null, vict, Comm.TO_ROOM);

        if ((vict.getMaster() != ch) || !vict.isAffectFlagged(AffectFlag.CHARM)) {
          Comm.act("$n has an indifferent look.", false, vict, null, null, Comm.TO_ROOM);
        } else {
          Comm.sendToChar(ch, "%s", Config.OK);
          Interpreter.commandInterpreter(vict, message.toString());
        }
      } else {
        /* This is order "followers" */
        String buf = Printf.format("$n issues the order '%s'.", message);
        Comm.act(buf, false, ch, null, null, Comm.TO_ROOM);

        for (k = ch.getFollowers(); k != null; k = k.getNext()) {
          if (ch.getInRoom() == k.getFollower().getInRoom()) {
            if (k.getFollower().isAffectFlagged(AffectFlag.CHARM)) {
              found = true;
              Interpreter.commandInterpreter(k.getFollower(), message.toString());
            }
          }
        }
        if (found) {
          Comm.sendToChar(ch, "%s", Config.OK);
        } else {
          Comm.sendToChar(ch, "Nobody here is a loyal subject of yours!\r\n");
        }
      }
    }
  }

  public static void doFlee(CharData ch, String argument, Command cmd, int subcmd) {
    int i;
    int loss;
    Direction attempt;
    CharData wasFighting;

    if (ch.getPos().isBelow(Position.FIGHTING)) {
      Comm.sendToChar(ch, "You are in pretty bad shape, unable to flee!\r\n");
      return;
    }

    for (i = 0; i < 6; i++) {
      attempt =
          Direction.fromValue(
              Utils.randNumber(0, Structs.NUM_OF_DIRS - 1)); /* Select a random direction */
      if (ch.canGo(attempt)
          && !game.world[ch.exit(attempt).getToRoom()].isFlagged(RoomFlag.DEATH)) {
        Comm.act("$n panics, and attempts to flee!", true, ch, null, null, Comm.TO_ROOM);
        wasFighting = ch.getFighting();
        if (ActMovement.doSimpleMove(ch, attempt, true)) {
          Comm.sendToChar(ch, "You flee head over heels.\r\n");
          if (wasFighting != null && !ch.isNpc()) {
            loss = wasFighting.getMaxHit() - wasFighting.getHit();
            loss *= wasFighting.getLevel();
            Limits.gainExp(ch, -loss);
          }
        } else {
          Comm.act("$n tries to flee, but can't!", true, ch, null, null, Comm.TO_ROOM);
        }
        return;
      }
    }
    Comm.sendToChar(ch, "PANIC!  You couldn't escape!\r\n");
  }

  public static void doBash(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    int percent;
    int prob;

    Interpreter.oneArgument(argument, arg);

    if (ch.isNpc() || ch.getSkill(SKILL_BASH) == 0) {
      Comm.sendToChar(ch, "You have no idea how.\r\n");
      return;
    }
    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.PEACEFUL)) {
      Comm.sendToChar(ch, "This room just has such a peaceful, easy feeling...\r\n");
      return;
    }
    if (ch.getEq(WearPosition.WIELD) == null) {
      Comm.sendToChar(ch, "You need to wield a weapon to make it a success.\r\n");
      return;
    }
    if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
      if (ch.getFighting() != null && ch.getInRoom() == (ch.getFighting()).getInRoom()) {
        vict = ch.getFighting();
      } else {
        Comm.sendToChar(ch, "Bash who?\r\n");
        return;
      }
    }
    if (vict == ch) {
      Comm.sendToChar(ch, "Aren't we funny today...\r\n");
      return;
    }
    percent = randNumber(1, 101); /* 101% is a complete failure */
    prob = ch.getSkill(SKILL_BASH);

    if (vict.isMobFlagged(MobFlag.NOBASH)) {
      percent = 101;
    }

    if (percent > prob) {
      Fight.damage(ch, vict, 0, SKILL_BASH);
      ch.setPos(Position.SITTING);
    } else {
      /*
       * If we bash a player and they wimp out, they will move to the previous
       * room before we set them sitting.  If we try to set the victim sitting
       * first to make sure they don't flee, then we can't bash them!  So now
       * we only set them sitting if they didn't flee. -gg 9/21/98
       */
      if (Fight.damage(ch, vict, 1, SKILL_BASH) > 0) {
        /* -1 = dead, 0 = miss */
        vict.setWaitState(PULSE_VIOLENCE);
        if (ch.getInRoom() == vict.getInRoom()) {
          vict.setPos(Position.SITTING);
        }
      }
    }
    ch.setWaitState(PULSE_VIOLENCE * 2);
  }

  public static void doRescue(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    CharData tmpCh;
    int percent;
    int prob;

    if (ch.isNpc() || ch.getSkill(SKILL_RESCUE) == 0) {
      Comm.sendToChar(ch, "You have no idea how to do that.\r\n");
      return;
    }

    Interpreter.oneArgument(argument, arg);

    if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "Whom do you want to rescue?\r\n");
      return;
    }
    if (vict == ch) {
      Comm.sendToChar(ch, "What about fleeing instead?\r\n");
      return;
    }
    if (ch.getFighting() == vict) {
      Comm.sendToChar(ch, "How can you rescue someone you are trying to kill?\r\n");
      return;
    }
    for (tmpCh = game.world[ch.getInRoom()].getPeople();
        tmpCh != null && (tmpCh.getFighting() != vict);
        tmpCh = tmpCh.getNextInRoom()) {}

    if (tmpCh == null) {
      Comm.act("But nobody is fighting $M!", false, ch, null, vict, Comm.TO_CHAR);
      return;
    }
    percent = randNumber(1, 101); /* 101% is a complete failure */
    prob = ch.getSkill(SKILL_RESCUE);

    if (percent > prob) {
      Comm.sendToChar(ch, "You fail the rescue!\r\n");
      return;
    }
    Comm.sendToChar(ch, "Banzai!  To the rescue...\r\n");
    Comm.act("You are rescued by $N, you are confused!", false, vict, null, ch, Comm.TO_CHAR);
    Comm.act("$n heroically rescues $N!", false, ch, null, vict, Comm.TO_NOTVICT);

    if (vict.getFighting() == tmpCh) {
      Fight.stopFighting(vict);
    }
    if (tmpCh.getFighting() != null) {
      Fight.stopFighting(tmpCh);
    }
    if (ch.getFighting() != null) {
      Fight.stopFighting(ch);
    }

    Fight.setFighting(ch, tmpCh);
    Fight.setFighting(tmpCh, ch);

    vict.setWaitState(2 * PULSE_VIOLENCE);
  }

  public static void doKick(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData vict;
    int percent;
    int prob;

    if (ch.isNpc() || ch.getSkill(SKILL_KICK) == 0) {
      Comm.sendToChar(ch, "You have no idea how.\r\n");
      return;
    }
    Interpreter.oneArgument(argument, arg);

    if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_ROOM)) == null) {
      if (ch.getFighting() != null && ch.getInRoom() == (ch.getFighting()).getInRoom()) {
        vict = ch.getFighting();
      } else {
        Comm.sendToChar(ch, "Kick who?\r\n");
        return;
      }
    }
    if (vict == ch) {
      Comm.sendToChar(ch, "Aren't we funny today...\r\n");
      return;
    }
    /* 101% is a complete failure */
    percent = ((10 - (Fight.computeArmorClass(vict) / 10)) * 2) + randNumber(1, 101);
    prob = ch.getSkill(SKILL_KICK);

    if (percent > prob) {
      Fight.damage(ch, vict, 0, SKILL_KICK);
    } else {
      Fight.damage(ch, vict, ch.getLevel() / 2, SKILL_KICK);
    }

    ch.setWaitState(PULSE_VIOLENCE * 3);
  }
}
