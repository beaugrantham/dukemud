// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.other.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.other.c                                   Part of CircleMUD *
// *  Usage: Miscellaneous player-level commands                             *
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
import static com.dukemud.Handler.affectFromChar;
import static com.dukemud.Handler.affectToChar;
import static com.dukemud.Handler.extractChar;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.getObjInListVis;
import static com.dukemud.Handler.isname;
import static com.dukemud.Handler.objFromChar;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Handler.unequipChar;
import static com.dukemud.Spells.SKILL_HIDE;
import static com.dukemud.Spells.SKILL_SNEAK;
import static com.dukemud.Spells.SKILL_STEAL;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_TITLE_LENGTH;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.CMP;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.stopFollower;
import static com.dukemud.Utils.strCmp;

import com.dukemud.Alias;
import com.dukemud.CFile;
import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.Config;
import com.dukemud.Constants;
import com.dukemud.Db;
import com.dukemud.Fight;
import com.dukemud.House;
import com.dukemud.Interpreter;
import com.dukemud.Limits;
import com.dukemud.ObjSave;
import com.dukemud.Printf;
import com.dukemud.Shop;
import com.dukemud.SpecProcs;
import com.dukemud.SpellParser;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.FollowType;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/** Port of act.other.c: miscellaneous player-level commands. */
public final class ActOther {
  private ActOther() {}

  public static void doQuit(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.isNpc() || ch.getDesc() == null) {
      return;
    }

    if (subcmd != Interpreter.SCMD_QUIT && ch.getLevel() < LVL_IMMORT) {
      Comm.sendToChar(ch, "You have to type quit--no less, to quit!\r\n");
    } else if (ch.getPos() == Position.FIGHTING) {
      Comm.sendToChar(ch, "No way!  You're fighting for your life!\r\n");
    } else if (ch.getPos().isBelow(Position.STUNNED)) {
      Comm.sendToChar(ch, "You die before your time...\r\n");
      Fight.die(ch);
    } else {
      Comm.act("$n has left the game.", true, ch, null, null, Comm.TO_ROOM);
      mudlog(
          NRM,
          Math.max(LVL_IMMORT, ch.getInvisLevel()),
          true,
          "%s has quit the game.",
          ch.getName());
      Comm.sendToChar(ch, "Goodbye, friend.. Come back soon!\r\n");

      /*  We used to check here for duping attempts, but we may as well
       *  do it right in extract_char(), since there is no check if a
       *  player rents out and it can leave them in an equally screwy
       *  situation.
       */

      if (Config.freeRent) {
        ObjSave.crashRentsave(ch, 0);
      }

      /* If someone is quitting in their house, let them load back here. */
      if (!ch.isPlayerFlagged(PlayerFlag.LOADROOM)
          && game.world[ch.getInRoom()].isFlagged(RoomFlag.HOUSE)) {
        ch.setLoadRoom(GET_ROOM_VNUM(ch.getInRoom()));
      }

      extractChar(ch); /* Char is saved before extracting. */
    }
  }

  public static void doSave(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.isNpc() || ch.getDesc() == null) {
      return;
    }

    /* Only tell the char we're saving if they actually typed "save" */
    if (cmd != null) {
      /*
       * This prevents item duplication by two PC's using coordinated saves
       * (or one PC with a house) and system crashes. Note that houses are
       * still automatically saved without this enabled. This code assumes
       * that guest immortals aren't trustworthy. If you've disabled guest
       * immortal advances from mortality, you may want < instead of <=.
       */
      if (Config.autoSave && ch.getLevel() <= LVL_IMMORT) {
        Comm.sendToChar(ch, "Saving aliases.\r\n");
        Alias.writeAliases(ch);
        return;
      }
      Comm.sendToChar(ch, "Saving %s and aliases.\r\n", ch.getName());
    }

    Alias.writeAliases(ch);
    Db.saveChar(ch);
    ObjSave.crashCrashsave(ch);
    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.HOUSE_CRASH)) {
      House.houseCrashsave(GET_ROOM_VNUM(ch.getInRoom()));
    }
  }

  /* generic function for commands which are normally overridden by
  special procs - i.e., shop commands, mail commands, etc. */
  public static void doNotHere(CharData ch, String argument, Command cmd, int subcmd) {
    Comm.sendToChar(ch, "Sorry, but you cannot do that here!\r\n");
  }

  public static void doSneak(CharData ch, String argument, Command cmd, int subcmd) {
    AffectedType af = new AffectedType();
    int percent;

    if (ch.isNpc() || ch.getSkill(SKILL_SNEAK) == 0) {
      Comm.sendToChar(ch, "You have no idea how to do that.\r\n");
      return;
    }
    Comm.sendToChar(ch, "Okay, you'll try to move silently for a while.\r\n");
    if (ch.isAffectFlagged(AffectFlag.SNEAK)) {
      affectFromChar(ch, SKILL_SNEAK);
    }

    percent = randNumber(1, 101); /* 101% is a complete failure */

    if (percent > ch.getSkill(SKILL_SNEAK) + Constants.dexAppSkill[ch.getDex()].sneak) {
      return;
    }

    af.setType(SKILL_SNEAK);
    af.setDuration(ch.getLevel());
    af.setModifier(0);
    af.setLocation(ApplyType.NONE);
    af.flags(Flags.of(AffectFlag.SNEAK));
    affectToChar(ch, af);
  }

  public static void doHide(CharData ch, String argument, Command cmd, int subcmd) {
    int percent;

    if (ch.isNpc() || ch.getSkill(SKILL_HIDE) == 0) {
      Comm.sendToChar(ch, "You have no idea how to do that.\r\n");
      return;
    }

    Comm.sendToChar(ch, "You attempt to hide yourself.\r\n");

    if (ch.isAffectFlagged(AffectFlag.HIDE)) {
      ch.removeAffectFlag(AffectFlag.HIDE);
    }

    percent = randNumber(1, 101); /* 101% is a complete failure */

    if (percent > ch.getSkill(SKILL_HIDE) + Constants.dexAppSkill[ch.getDex()].hide) {
      return;
    }

    ch.setAffectFlag(AffectFlag.HIDE);
  }

  public static void doSteal(CharData ch, String argument, Command cmd, int subcmd) {
    CharData vict;
    ObjData obj;
    StringBuilder victName = new StringBuilder();
    StringBuilder objName = new StringBuilder();
    int percent;
    int gold;
    int eqPos;
    boolean pcsteal = false;
    boolean ohoh = false;

    if (ch.isNpc() || ch.getSkill(SKILL_STEAL) == 0) {
      Comm.sendToChar(ch, "You have no idea how to do that.\r\n");
      return;
    }
    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.PEACEFUL)) {
      Comm.sendToChar(ch, "This room just has such a peaceful, easy feeling...\r\n");
      return;
    }

    Interpreter.twoArguments(argument, objName, victName);

    if ((vict = getCharVis(ch, victName.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "Steal what from who?\r\n");
      return;
    } else if (vict == ch) {
      Comm.sendToChar(ch, "Come on now, that's rather stupid!\r\n");
      return;
    }

    /* 101% is a complete failure */
    percent = randNumber(1, 101) - Constants.dexAppSkill[ch.getDex()].pPocket;

    if (vict.getPos().isBelow(Position.SLEEPING)) {
      percent = -1;
    } /* ALWAYS SUCCESS, unless heavy object. */

    if (!Config.ptAllowed && !vict.isNpc()) {
      pcsteal = true;
    }

    if (!vict.isAwake()) /* Easier to steal from sleeping people. */ {
      percent -= 50;
    }

    /* NO NO With Imp's and Shopkeepers, and if player thieving is not allowed */
    if (vict.getLevel() >= LVL_IMMORT || pcsteal || vict.getMobSpec() == Shop.shopKeeper) {
      percent = 101;
    } /* Failure */

    if (strCmp(objName.toString(), "coins") != 0 && strCmp(objName.toString(), "gold") != 0) {

      if ((obj = getObjInListVis(ch, objName.toString(), null, vict.getCarrying())) == null) {

        for (eqPos = 0; eqPos < NUM_WEARS; eqPos++) {
          if (vict.getEq(eqPos) != null
              && (isname(objName.toString(), vict.getEq(eqPos).getName()) != 0)
              && ch.canSeeObj(vict.getEq(eqPos))) {
            obj = vict.getEq(eqPos);
            break;
          }
        }
        if (obj == null) {
          Comm.act("$E hasn't got that item.", false, ch, null, vict, Comm.TO_CHAR);
          return;
        } else {
          /* It is equipment */
          if ((vict.getPos().isAbove(Position.STUNNED))) {
            Comm.sendToChar(ch, "Steal the equipment now?  Impossible!\r\n");
            return;
          } else {
            Comm.act("You unequip $p and steal it.", false, ch, obj, null, Comm.TO_CHAR);
            Comm.act("$n steals $p from $N.", false, ch, obj, vict, Comm.TO_NOTVICT);
            objToChar(unequipChar(vict, WearPosition.fromValue(eqPos)), ch);
          }
        }
      } else {
        /* obj found in inventory */

        percent += obj.getWeight(); /* Make heavy harder */

        if (percent > ch.getSkill(SKILL_STEAL)) {
          ohoh = true;
          Comm.sendToChar(ch, "Oops..\r\n");
          Comm.act("$n tried to steal something from you!", false, ch, null, vict, Comm.TO_VICT);
          Comm.act("$n tries to steal something from $N.", true, ch, null, vict, Comm.TO_NOTVICT);
        } else {
          /* Steal the item */
          if (ch.getCarryItems() + 1 < ch.canCarryN()) {
            if (ch.getCarryWeight() + obj.getWeight() < ch.canCarryW()) {
              objFromChar(obj);
              objToChar(obj, ch);
              Comm.sendToChar(ch, "Got it!\r\n");
            }
          } else {
            Comm.sendToChar(ch, "You cannot carry that much.\r\n");
          }
        }
      }
    } else {
      /* Steal some coins */
      if (vict.isAwake() && (percent > ch.getSkill(SKILL_STEAL))) {
        ohoh = true;
        Comm.sendToChar(ch, "Oops..\r\n");
        Comm.act(
            "You discover that $n has $s hands in your wallet.",
            false,
            ch,
            null,
            vict,
            Comm.TO_VICT);
        Comm.act("$n tries to steal gold from $N.", true, ch, null, vict, Comm.TO_NOTVICT);
      } else {
        /* Steal some gold coins */
        gold = (vict.getGold() * randNumber(1, 10)) / 100;
        gold = Math.min(1782, gold);
        if (gold > 0) {
          ch.setGold(ch.getGold() + gold);
          vict.setGold(vict.getGold() - gold);
          if (gold > 1) {
            Comm.sendToChar(ch, "Bingo!  You got %d gold coins.\r\n", gold);
          } else {
            Comm.sendToChar(ch, "You manage to swipe a solitary gold coin.\r\n");
          }
        } else {
          Comm.sendToChar(ch, "You couldn't get any gold...\r\n");
        }
      }
    }

    if (ohoh && vict.isNpc() && vict.isAwake()) {
      Fight.hit(vict, ch, TYPE_UNDEFINED);
    }
  }

  public static void doPractice(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();

    if (ch.isNpc()) {
      return;
    }

    Interpreter.oneArgument(argument, arg);

    if (arg.length() != 0) {
      Comm.sendToChar(ch, "You can only practice skills in your guild.\r\n");
    } else {
      SpecProcs.listSkills(ch);
    }
  }

  public static void doVisible(CharData ch, String argument, Command cmd, int subcmd) {
    if (ch.getLevel() >= LVL_IMMORT) {
      ActWizard.performImmortVis(ch);
      return;
    }

    if (ch.isAffectFlagged(AffectFlag.INVISIBLE)) {
      Fight.appear(ch);
      Comm.sendToChar(ch, "You break the spell of invisibility.\r\n");
    } else {
      Comm.sendToChar(ch, "You are already visible.\r\n");
    }
  }

  public static void doTitle(CharData ch, String argument, Command cmd, int subcmd) {
    argument = Interpreter.skipSpaces(argument);
    argument = Interpreter.deleteDoubledollar(argument);

    if (ch.isNpc()) {
      Comm.sendToChar(ch, "Your title is fine... go away.\r\n");
    } else if (ch.isPlayerFlagged(PlayerFlag.NOTITLE)) {
      Comm.sendToChar(ch, "You can't title yourself -- you shouldn't have abused it!\r\n");
    } else if (argument.contains("(") || argument.contains(")")) {
      Comm.sendToChar(ch, "Titles can't contain the ( or ) characters.\r\n");
    } else if (argument.length() > MAX_TITLE_LENGTH) {
      Comm.sendToChar(
          ch, "Sorry, titles can't be longer than %d characters.\r\n", MAX_TITLE_LENGTH);
    } else {
      Limits.setTitle(ch, argument);
      Comm.sendToChar(ch, "Okay, you're now %s %s.\r\n", ch.getName(), ch.getTitle());
    }
  }

  public static int performGroup(CharData ch, CharData vict) {
    if (vict.isAffectFlagged(AffectFlag.GROUP) || !ch.canSee(vict)) {
      return (0);
    }

    vict.setAffectFlag(AffectFlag.GROUP);
    if (ch != vict) {
      Comm.act("$N is now a member of your group.", false, ch, null, vict, Comm.TO_CHAR);
    }
    Comm.act("You are now a member of $n's group.", false, ch, null, vict, Comm.TO_VICT);
    Comm.act("$N is now a member of $n's group.", false, ch, null, vict, Comm.TO_NOTVICT);
    return (1);
  }

  public static void printGroup(CharData ch) {
    CharData k;
    FollowType f;

    if (!ch.isAffectFlagged(AffectFlag.GROUP)) {
      Comm.sendToChar(ch, "But you are not the member of a group!\r\n");
    } else {
      String buf;

      Comm.sendToChar(ch, "Your group consists of:\r\n");

      k = (ch.getMaster() != null ? ch.getMaster() : ch);

      if (k.isAffectFlagged(AffectFlag.GROUP)) {
        buf =
            Printf.format(
                "     [%3dH %3dM %3dV] [%2d %s] $N (Head of group)",
                k.getHit(), k.getMana(), k.getMove(), k.getLevel(), k.classAbbr());
        Comm.act(buf, false, ch, null, k, Comm.TO_CHAR);
      }

      for (f = k.getFollowers(); f != null; f = f.getNext()) {
        if (!f.getFollower().isAffectFlagged(AffectFlag.GROUP)) {
          continue;
        }

        buf =
            Printf.format(
                "     [%3dH %3dM %3dV] [%2d %s] $N",
                f.getFollower().getHit(),
                f.getFollower().getMana(),
                f.getFollower().getMove(),
                f.getFollower().getLevel(),
                f.getFollower().classAbbr());
        Comm.act(buf, false, ch, null, f.getFollower(), Comm.TO_CHAR);
      }
    }
  }

  public static void doGroup(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    CharData vict;
    FollowType f;
    int found;

    Interpreter.oneArgument(argument, buf);

    if (buf.length() == 0) {
      printGroup(ch);
      return;
    }

    if (ch.getMaster() != null) {
      Comm.act(
          "You can not enroll group members without being head of a group.",
          false,
          ch,
          null,
          null,
          Comm.TO_CHAR);
      return;
    }

    if (strCmp(buf.toString(), "all") == 0) {
      performGroup(ch, ch);
      for (found = 0, f = ch.getFollowers(); f != null; f = f.getNext()) {
        found += performGroup(ch, f.getFollower());
      }
      if (found == 0) {
        Comm.sendToChar(ch, "Everyone following you is already in your group.\r\n");
      }
      return;
    }

    if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if ((vict.getMaster() != ch) && (vict != ch)) {
      Comm.act("$N must follow you to enter your group.", false, ch, null, vict, Comm.TO_CHAR);
    } else {
      if (!vict.isAffectFlagged(AffectFlag.GROUP)) {
        performGroup(ch, vict);
      } else {
        if (ch != vict) {
          Comm.act("$N is no longer a member of your group.", false, ch, null, vict, Comm.TO_CHAR);
        }
        Comm.act("You have been kicked out of $n's group!", false, ch, null, vict, Comm.TO_VICT);
        Comm.act("$N has been kicked out of $n's group!", false, ch, null, vict, Comm.TO_NOTVICT);
        vict.removeAffectFlag(AffectFlag.GROUP);
      }
    }
  }

  public static void doUngroup(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    FollowType f;
    FollowType nextFol;
    CharData tch;

    Interpreter.oneArgument(argument, buf);

    if (buf.length() == 0) {
      if (ch.getMaster() != null || !(ch.isAffectFlagged(AffectFlag.GROUP))) {
        Comm.sendToChar(ch, "But you lead no group!\r\n");
        return;
      }

      for (f = ch.getFollowers(); f != null; f = nextFol) {
        nextFol = f.getNext();
        if (f.getFollower().isAffectFlagged(AffectFlag.GROUP)) {
          f.getFollower().removeAffectFlag(AffectFlag.GROUP);
          Comm.act("$N has disbanded the group.", true, f.getFollower(), null, ch, Comm.TO_CHAR);
          if (!f.getFollower().isAffectFlagged(AffectFlag.CHARM)) {
            stopFollower(f.getFollower());
          }
        }
      }

      ch.removeAffectFlag(AffectFlag.GROUP);
      Comm.sendToChar(ch, "You disband the group.\r\n");
      return;
    }
    if ((tch = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "There is no such person!\r\n");
      return;
    }
    if (tch.getMaster() != ch) {
      Comm.sendToChar(ch, "That person is not following you!\r\n");
      return;
    }

    if (!tch.isAffectFlagged(AffectFlag.GROUP)) {
      Comm.sendToChar(ch, "That person isn't in your group.\r\n");
      return;
    }

    tch.removeAffectFlag(AffectFlag.GROUP);

    Comm.act("$N is no longer a member of your group.", false, ch, null, tch, Comm.TO_CHAR);
    Comm.act("You have been kicked out of $n's group!", false, ch, null, tch, Comm.TO_VICT);
    Comm.act("$N has been kicked out of $n's group!", false, ch, null, tch, Comm.TO_NOTVICT);

    if (!tch.isAffectFlagged(AffectFlag.CHARM)) {
      stopFollower(tch);
    }
  }

  public static void doReport(CharData ch, String argument, Command cmd, int subcmd) {
    String buf;
    CharData k;
    FollowType f;

    if (!ch.isAffectFlagged(AffectFlag.GROUP)) {
      Comm.sendToChar(ch, "But you are not a member of any group!\r\n");
      return;
    }

    buf =
        Printf.format(
            "$n reports: %d/%dH, %d/%dM, %d/%dV\r\n",
            ch.getHit(),
            ch.getMaxHit(),
            ch.getMana(),
            ch.getMaxMana(),
            ch.getMove(),
            ch.getMaxMove());

    k = (ch.getMaster() != null ? ch.getMaster() : ch);

    for (f = k.getFollowers(); f != null; f = f.getNext()) {
      if (f.getFollower().isAffectFlagged(AffectFlag.GROUP) && f.getFollower() != ch) {
        Comm.act(buf, true, ch, null, f.getFollower(), Comm.TO_VICT);
      }
    }

    if (k != ch) {
      Comm.act(buf, true, ch, null, k, Comm.TO_VICT);
    }

    Comm.sendToChar(ch, "You report to the group.\r\n");
  }

  public static void doSplit(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder bufsb = new StringBuilder();
    String buf;
    int amount;
    int num;
    int share;
    int rest;
    CharData k;
    FollowType f;

    if (ch.isNpc()) {
      return;
    }

    Interpreter.oneArgument(argument, bufsb);

    if (Interpreter.isNumber(bufsb.toString())) {
      amount = Db.atoi(bufsb.toString());
      if (amount <= 0) {
        Comm.sendToChar(ch, "Sorry, you can't do that.\r\n");
        return;
      }
      if (amount > ch.getGold()) {
        Comm.sendToChar(ch, "You don't seem to have that much gold to split.\r\n");
        return;
      }
      k = (ch.getMaster() != null ? ch.getMaster() : ch);

      if (k.isAffectFlagged(AffectFlag.GROUP) && (k.getInRoom() == ch.getInRoom())) {
        num = 1;
      } else {
        num = 0;
      }

      for (f = k.getFollowers(); f != null; f = f.getNext()) {
        if (f.getFollower().isAffectFlagged(AffectFlag.GROUP)
            && (!f.getFollower().isNpc())
            && (f.getFollower().getInRoom() == ch.getInRoom())) {
          num++;
        }
      }

      if (num != 0 && ch.isAffectFlagged(AffectFlag.GROUP)) {
        share = amount / num;
        rest = amount % num;
      } else {
        Comm.sendToChar(ch, "With whom do you wish to share your gold?\r\n");
        return;
      }

      ch.setGold(ch.getGold() - share * (num - 1));

      buf = Printf.format("%s splits %d coins; you receive %d.\r\n", ch.getName(), amount, share);
      if (rest != 0) {
        buf +=
            Printf.format(
                "%d coin%s %s not splitable, so %s keeps the money.\r\n",
                rest, (rest == 1) ? "" : "s", (rest == 1) ? "was" : "were", ch.getName());
      }
      if (k.isAffectFlagged(AffectFlag.GROUP)
          && k.getInRoom() == ch.getInRoom()
          && !k.isNpc()
          && k != ch) {
        k.setGold(k.getGold() + share);
        Comm.sendToChar(k, "%s", buf);
      }

      for (f = k.getFollowers(); f != null; f = f.getNext()) {
        if (f.getFollower().isAffectFlagged(AffectFlag.GROUP)
            && (!f.getFollower().isNpc())
            && (f.getFollower().getInRoom() == ch.getInRoom())
            && f.getFollower() != ch) {

          f.getFollower().setGold(f.getFollower().getGold() + share);
          Comm.sendToChar(f.getFollower(), "%s", buf);
        }
      }
      Comm.sendToChar(
          ch, "You split %d coins among %d members -- %d coins each.\r\n", amount, num, share);

      if (rest != 0) {
        Comm.sendToChar(
            ch,
            "%d coin%s %s not splitable, so you keep the money.\r\n",
            rest,
            (rest == 1) ? "" : "s",
            (rest == 1) ? "was" : "were");
        ch.setGold(ch.getGold() + rest);
      }
    } else {
      Comm.sendToChar(ch, "How many coins do you wish to split with your group?\r\n");
      return;
    }
  }

  public static void doUse(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder arg = new StringBuilder();
    ObjData magItem;

    Interpreter.halfChop(argument, arg, buf);
    if (arg.length() == 0) {
      Comm.sendToChar(ch, "What do you want to %s?\r\n", cmd.name());
      return;
    }
    magItem = ch.getEq(WearPosition.HOLD);

    if (magItem == null || isname(arg.toString(), magItem.getName()) == 0) {
      switch (subcmd) {
        case Interpreter.SCMD_RECITE:
        case Interpreter.SCMD_QUAFF:
          if ((magItem = getObjInListVis(ch, arg.toString(), null, ch.getCarrying())) == null) {
            Comm.sendToChar(
                ch, "You don't seem to have %s %s.\r\n", AN(arg.toString()), arg.toString());
            return;
          }
          break;
        case Interpreter.SCMD_USE:
          Comm.sendToChar(
              ch, "You don't seem to be holding %s %s.\r\n", AN(arg.toString()), arg.toString());
          return;
        default:
          log("SYSERR: Unknown subcmd %d passed to do_use.", subcmd);
          return;
      }
    }
    switch (subcmd) {
      case Interpreter.SCMD_QUAFF:
        if (magItem.getType() != ItemType.POTION) {
          Comm.sendToChar(ch, "You can only quaff potions.\r\n");
          return;
        }
        break;
      case Interpreter.SCMD_RECITE:
        if (magItem.getType() != ItemType.SCROLL) {
          Comm.sendToChar(ch, "You can only recite scrolls.\r\n");
          return;
        }
        break;
      case Interpreter.SCMD_USE:
        if ((magItem.getType() != ItemType.WAND) && (magItem.getType() != ItemType.STAFF)) {
          Comm.sendToChar(ch, "You can't seem to figure out how to use it.\r\n");
          return;
        }
        break;
      default:
        break;
    }

    SpellParser.magObjectmagic(ch, magItem, buf.toString());
  }

  public static void doWimpy(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    int wimpLev;

    /* 'wimp_level' is a player_special. -gg 2/25/98 */
    if (ch.isNpc()) {
      return;
    }

    Interpreter.oneArgument(argument, arg);

    if (arg.length() == 0) {
      if (ch.getWimpLevel() != 0) {
        Comm.sendToChar(ch, "Your current wimp level is %d hit points.\r\n", ch.getWimpLevel());
        return;
      } else {
        Comm.sendToChar(ch, "At the moment, you're not a wimp.  (sure, sure...)\r\n");
        return;
      }
    }
    if (isdigit(arg.charAt(0))) {
      if ((wimpLev = Db.atoi(arg.toString())) != 0) {
        if (wimpLev < 0) {
          Comm.sendToChar(ch, "Heh, heh, heh.. we are jolly funny today, eh?\r\n");
        } else if (wimpLev > ch.getMaxHit()) {
          Comm.sendToChar(ch, "That doesn't make much sense, now does it?\r\n");
        } else if (wimpLev > (ch.getMaxHit() / 2)) {
          Comm.sendToChar(ch, "You can't set your wimp level above half your hit points.\r\n");
        } else {
          Comm.sendToChar(
              ch, "Okay, you'll wimp out if you drop below %d hit points.\r\n", wimpLev);
          ch.setWimpLevel(wimpLev);
        }
      } else {
        Comm.sendToChar(ch, "Okay, you'll now tough out fights to the bitter end.\r\n");
        ch.setWimpLevel(0);
      }
    } else {
      Comm.sendToChar(
          ch, "Specify at how many hit points you want to wimp out at.  (0 to disable)\r\n");
    }
  }

  public static void doDisplay(CharData ch, String argument, Command cmd, int subcmd) {
    int i;

    if (ch.isNpc()) {
      Comm.sendToChar(ch, "Mosters don't need displays.  Go away.\r\n");
      return;
    }
    argument = Interpreter.skipSpaces(argument);

    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "Usage: prompt { { H | M | V } | all | auto | none }\r\n");
      return;
    }

    if (strCmp(argument, "auto") == 0) {
      ch.togglePrefFlag(PrefFlag.DISPAUTO);
      Comm.sendToChar(
          ch, "Auto prompt %sabled.\r\n", ch.isPrefFlagged(PrefFlag.DISPAUTO) ? "en" : "dis");
      return;
    }

    if (strCmp(argument, "on") == 0 || strCmp(argument, "all") == 0) {
      ch.setPrefFlag(PrefFlag.DISPHP, PrefFlag.DISPMANA, PrefFlag.DISPMOVE);
    } else if (strCmp(argument, "off") == 0 || strCmp(argument, "none") == 0) {
      ch.removePrefFlag(PrefFlag.DISPHP, PrefFlag.DISPMANA, PrefFlag.DISPMOVE);
    } else {
      ch.removePrefFlag(PrefFlag.DISPHP, PrefFlag.DISPMANA, PrefFlag.DISPMOVE);

      for (i = 0; i < argument.length(); i++) {
        switch (LOWER(argument.charAt(i))) {
          case 'h':
            ch.setPrefFlag(PrefFlag.DISPHP);
            break;
          case 'm':
            ch.setPrefFlag(PrefFlag.DISPMANA);
            break;
          case 'v':
            ch.setPrefFlag(PrefFlag.DISPMOVE);
            break;
          default:
            Comm.sendToChar(ch, "Usage: prompt { { H | M | V } | all | auto | none }\r\n");
            return;
        }
      }
    }

    Comm.sendToChar(ch, "%s", Config.OK);
  }

  private static final String[] MONTHS = {
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
  };

  public static void doGenWrite(CharData ch, String argument, Command cmd, int subcmd) {
    CFile fl;
    String tmp;
    String filename;
    long size;

    switch (subcmd) {
      case Interpreter.SCMD_BUG:
        filename = Db.BUG_FILE;
        break;
      case Interpreter.SCMD_TYPO:
        filename = Db.TYPO_FILE;
        break;
      case Interpreter.SCMD_IDEA:
        filename = Db.IDEA_FILE;
        break;
      default:
        return;
    }

    /*
     * asctime(localtime(&ct)) is "Www Mmm dd hh:mm:ss yyyy\n"; the code prints (tmp + 4), 6 chars
     */
    java.time.ZonedDateTime now = java.time.ZonedDateTime.now();
    tmp =
        Printf.format(
            "%s %s%3d %02d:%02d:%02d %d\n",
            "Www",
            MONTHS[now.getMonthValue() - 1],
            now.getDayOfMonth(),
            now.getHour(),
            now.getMinute(),
            now.getSecond(),
            now.getYear());

    if (ch.isNpc()) {
      Comm.sendToChar(ch, "Monsters can't have ideas - Go away.\r\n");
      return;
    }

    argument = Interpreter.skipSpaces(argument);
    argument = Interpreter.deleteDoubledollar(argument);

    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "That must be a mistake...\r\n");
      return;
    }
    mudlog(CMP, LVL_IMMORT, false, "%s %s: %s", ch.getName(), cmd.name(), argument);

    if ((size = CFile.fileSize(filename)) < 0) {
      System.err.println("SYSERR: Can't stat() file: No such file or directory");
      return;
    }
    if (size >= Config.maxFilesize) {
      Comm.sendToChar(ch, "Sorry, the file is full right now.. try again later.\r\n");
      return;
    }
    if ((fl = CFile.fopen(filename, "a")) == null) {
      System.err.println("SYSERR: do_gen_write: " + CFile.strerrorLast);
      Comm.sendToChar(ch, "Could not open the file.  Sorry.\r\n");
      return;
    }
    fl.fprintf(
        "%-8s (%6.6s) [%5d] %s\n",
        ch.getName(), tmp.substring(4), GET_ROOM_VNUM(ch.getInRoom()), argument);
    fl.fclose();
    Comm.sendToChar(ch, "Okay.  Thanks!\r\n");
  }

  private static final int TOG_OFF = 0;
  private static final int TOG_ON = 1;

  /* Toggles the flag; returns nonzero if it is now set. */
  private static long PRF_TOG_CHK(CharData ch, PrefFlag flag) {
    ch.togglePrefFlag(flag);
    return ch.isPrefFlagged(flag) ? flag.value() : 0;
  }

  public static void doGenTog(CharData ch, String argument, Command cmd, int subcmd) {
    long result;

    final String[][] togMessages = {
      {
        "You are now safe from summoning by other players.\r\n",
        "You may now be summoned by other players.\r\n"
      },
      {"Nohassle disabled.\r\n", "Nohassle enabled.\r\n"},
      {"Brief mode off.\r\n", "Brief mode on.\r\n"},
      {"Compact mode off.\r\n", "Compact mode on.\r\n"},
      {"You can now hear tells.\r\n", "You are now deaf to tells.\r\n"},
      {"You can now hear auctions.\r\n", "You are now deaf to auctions.\r\n"},
      {"You can now hear shouts.\r\n", "You are now deaf to shouts.\r\n"},
      {"You can now hear gossip.\r\n", "You are now deaf to gossip.\r\n"},
      {
        "You can now hear the congratulation messages.\r\n",
        "You are now deaf to the congratulation messages.\r\n"
      },
      {"You can now hear the Wiz-channel.\r\n", "You are now deaf to the Wiz-channel.\r\n"},
      {"You are no longer part of the Quest.\r\n", "Okay, you are part of the Quest!\r\n"},
      {"You will no longer see the room flags.\r\n", "You will now see the room flags.\r\n"},
      {
        "You will now have your communication repeated.\r\n",
        "You will no longer have your communication repeated.\r\n"
      },
      {"HolyLight mode off.\r\n", "HolyLight mode on.\r\n"},
      {
        "Nameserver_is_slow changed to NO; IP addresses will now be resolved.\r\n",
        "Nameserver_is_slow changed to YES; sitenames will no longer be resolved.\r\n"
      },
      {"Autoexits disabled.\r\n", "Autoexits enabled.\r\n"},
      {"Will no longer track through doors.\r\n", "Will now track through doors.\r\n"}
    };

    if (ch.isNpc()) {
      return;
    }

    switch (subcmd) {
      case Interpreter.SCMD_NOSUMMON:
        result = PRF_TOG_CHK(ch, PrefFlag.SUMMONABLE);
        break;
      case Interpreter.SCMD_NOHASSLE:
        result = PRF_TOG_CHK(ch, PrefFlag.NOHASSLE);
        break;
      case Interpreter.SCMD_BRIEF:
        result = PRF_TOG_CHK(ch, PrefFlag.BRIEF);
        break;
      case Interpreter.SCMD_COMPACT:
        result = PRF_TOG_CHK(ch, PrefFlag.COMPACT);
        break;
      case Interpreter.SCMD_NOTELL:
        result = PRF_TOG_CHK(ch, PrefFlag.NOTELL);
        break;
      case Interpreter.SCMD_NOAUCTION:
        result = PRF_TOG_CHK(ch, PrefFlag.NOAUCT);
        break;
      case Interpreter.SCMD_DEAF:
        result = PRF_TOG_CHK(ch, PrefFlag.DEAF);
        break;
      case Interpreter.SCMD_NOGOSSIP:
        result = PRF_TOG_CHK(ch, PrefFlag.NOGOSS);
        break;
      case Interpreter.SCMD_NOGRATZ:
        result = PRF_TOG_CHK(ch, PrefFlag.NOGRATZ);
        break;
      case Interpreter.SCMD_NOWIZ:
        result = PRF_TOG_CHK(ch, PrefFlag.NOWIZ);
        break;
      case Interpreter.SCMD_QUEST:
        result = PRF_TOG_CHK(ch, PrefFlag.QUEST);
        break;
      case Interpreter.SCMD_ROOMFLAGS:
        result = PRF_TOG_CHK(ch, PrefFlag.ROOMFLAGS);
        break;
      case Interpreter.SCMD_NOREPEAT:
        result = PRF_TOG_CHK(ch, PrefFlag.NOREPEAT);
        break;
      case Interpreter.SCMD_HOLYLIGHT:
        result = PRF_TOG_CHK(ch, PrefFlag.HOLYLIGHT);
        break;
      case Interpreter.SCMD_SLOWNS:
        Config.nameserverIsSlow = !Config.nameserverIsSlow;
        result = Config.nameserverIsSlow ? 1 : 0;
        break;
      case Interpreter.SCMD_AUTOEXIT:
        result = PRF_TOG_CHK(ch, PrefFlag.AUTOEXIT);
        break;
      case Interpreter.SCMD_TRACK:
        Config.trackThroughDoors = !Config.trackThroughDoors;
        result = Config.trackThroughDoors ? 1 : 0;
        break;
      default:
        log("SYSERR: Unknown subcmd %d in do_gen_toggle.", subcmd);
        return;
    }

    if (result != 0) {
      Comm.sendToChar(ch, "%s", togMessages[subcmd][TOG_ON]);
    } else {
      Comm.sendToChar(ch, "%s", togMessages[subcmd][TOG_OFF]);
    }
  }
}
