// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spec_procs.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spec_procs.c                                  Part of CircleMUD *
// *  Usage: implementation of special procedures for mobiles/objects/rooms  *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_NOTVICT;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Constants.intApp;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.charToRoom;
import static com.dukemud.Handler.extractObj;
import static com.dukemud.Handler.getCharRoom;
import static com.dukemud.Handler.objFromObj;
import static com.dukemud.Handler.objFromRoom;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Handler.objToRoom;
import static com.dukemud.Interpreter.SCMD_CLOSE;
import static com.dukemud.Interpreter.SCMD_DROP;
import static com.dukemud.Interpreter.SCMD_LOCK;
import static com.dukemud.Interpreter.SCMD_OPEN;
import static com.dukemud.Interpreter.SCMD_UNLOCK;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Interpreter.twoArguments;
import static com.dukemud.SpellParser.spellInfo;
import static com.dukemud.Spells.CAST_SPELL;
import static com.dukemud.Spells.SPELL_BLINDNESS;
import static com.dukemud.Spells.SPELL_BURNING_HANDS;
import static com.dukemud.Spells.SPELL_CHILL_TOUCH;
import static com.dukemud.Spells.SPELL_COLOR_SPRAY;
import static com.dukemud.Spells.SPELL_DISPEL_EVIL;
import static com.dukemud.Spells.SPELL_ENERGY_DRAIN;
import static com.dukemud.Spells.SPELL_FIREBALL;
import static com.dukemud.Spells.SPELL_LIGHTNING_BOLT;
import static com.dukemud.Spells.SPELL_MAGIC_MISSILE;
import static com.dukemud.Spells.SPELL_POISON;
import static com.dukemud.Spells.SPELL_SHOCKING_GRASP;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Structs.MAX_SKILLS;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.addFollower;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.strlcpyCopy;

import com.dukemud.Structs.Special;
import com.dukemud.act.ActComm;
import com.dukemud.act.ActItem;
import com.dukemud.act.ActMovement;
import com.dukemud.act.ActSocial;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;

/** Port of spec_procs.c: sort_spells, how_good, list_skills and the special procedures. */
public final class SpecProcs {
  private SpecProcs() {}

  /* spell_sort_info[] is indexed 1..MAX_SKILLS */
  public static final int[] spellSortInfo = new int[MAX_SKILLS + 1];

  public static void sortSpells() {
    /* initialize array, avoiding reserved. */
    Integer[] tmp = new Integer[MAX_SKILLS];
    for (int a = 1; a <= MAX_SKILLS; a++) {
      tmp[a - 1] = a;
    }

    /* qsort() with strcmp(); a stable sort matches glibc's merge-sort qsort */
    java.util.Arrays.sort(tmp, (x, y) -> spellInfo[x].name.compareTo(spellInfo[y].name));
    for (int a = 1; a <= MAX_SKILLS; a++) {
      spellSortInfo[a] = tmp[a - 1];
    }
  }

  public static String howGood(int percent) {
    if (percent < 0) {
      return " error)";
    }
    if (percent == 0) {
      return " (not learned)";
    }
    if (percent <= 10) {
      return " (awful)";
    }
    if (percent <= 20) {
      return " (bad)";
    }
    if (percent <= 40) {
      return " (poor)";
    }
    if (percent <= 55) {
      return " (average)";
    }
    if (percent <= 70) {
      return " (fair)";
    }
    if (percent <= 80) {
      return " (good)";
    }
    if (percent <= 85) {
      return " (very good)";
    }

    return " (superb)";
  }

  public static final String[] pracTypes = {"spell", "skill"};

  static int LEARNED(CharData ch) {
    return PlayerClass.pracParams[PlayerClass.LEARNED_LEVEL][ch.getCharClass().value()];
  }

  static int MINGAIN(CharData ch) {
    return PlayerClass.pracParams[PlayerClass.MIN_PER_PRAC][ch.getCharClass().value()];
  }

  static int MAXGAIN(CharData ch) {
    return PlayerClass.pracParams[PlayerClass.MAX_PER_PRAC][ch.getCharClass().value()];
  }

  static String SPLSKL(CharData ch) {
    return pracTypes[PlayerClass.pracParams[PlayerClass.PRAC_TYPE][ch.getCharClass().value()]];
  }

  public static void listSkills(CharData ch) {
    final String overflow = "\r\n**OVERFLOW**\r\n";
    final int bufsize = MAX_STRING_LENGTH;
    int i;
    int sortpos;
    int nlen;
    StringBuilder buf2 = new StringBuilder();

    if (ch.getPractices() == 0) {
      Comm.sendToChar(ch, "You have no practice sessions remaining.\r\n");
      return;
    }

    buf2.append(
        Printf.format(
            "You have %d practice session%s remaining.\r\n" + "You know of the following %ss:\r\n",
            ch.getPractices(), ch.getPractices() == 1 ? "" : "s", SPLSKL(ch)));

    for (sortpos = 1; sortpos <= MAX_SKILLS; sortpos++) {
      i = spellSortInfo[sortpos];
      if (ch.getLevel() >= spellInfo[i].minLevel[ch.getCharClass().value()]) {
        String line = Printf.format("%-20s %s\r\n", spellInfo[i].name, howGood(ch.getSkill(i)));
        nlen = line.length();
        if (buf2.length() + nlen >= bufsize) {
          break;
        }
        buf2.append(line);
      }
    }
    if (buf2.length() >= bufsize) {
      buf2.setLength(bufsize - overflow.length() - 1);
    }

    Modify.pageString(ch.getDesc(), buf2.toString(), true);
  }

  /* ********************************************************************
   *  Special procedures for mobiles                                     *
   ******************************************************************** */

  public static final Special guild =
      (ch, me, cmd, argument) -> {
        int skillNum;
        int percent;

        if (ch.isNpc() || !Command.is(cmd, "practice")) {
          return false;
        }

        argument = skipSpaces(argument);

        if (argument.isEmpty()) {
          listSkills(ch);
          return true;
        }
        if (ch.getPractices() <= 0) {
          sendToChar(ch, "You do not seem to be able to practice now.\r\n");
          return true;
        }

        skillNum = SpellParser.findSkillNum(argument);

        if (skillNum < 1
            || ch.getLevel() < spellInfo[skillNum].minLevel[ch.getCharClass().value()]) {
          sendToChar(ch, "You do not know of that %s.\r\n", SPLSKL(ch));
          return true;
        }
        if (ch.getSkill(skillNum) >= LEARNED(ch)) {
          sendToChar(ch, "You are already learned in that area.\r\n");
          return true;
        }
        sendToChar(ch, "You practice for a while...\r\n");
        ch.setPractices(ch.getPractices() - 1);

        percent = ch.getSkill(skillNum);
        percent += MIN(MAXGAIN(ch), MAX(MINGAIN(ch), intApp[ch.getInt()].learn));

        ch.setSkill(skillNum, MIN(LEARNED(ch), percent));

        if (ch.getSkill(skillNum) >= LEARNED(ch)) {
          sendToChar(ch, "You are now learned in that area.\r\n");
        }

        return true;
      };

  public static final Special dump =
      (ch, me, cmd, argument) -> {
        ObjData k;
        int value = 0;

        for (k = game.world[ch.getInRoom()].getContents();
            k != null;
            k = game.world[ch.getInRoom()].getContents()) {
          act("$p vanishes in a puff of smoke!", false, null, k, null, TO_ROOM);
          extractObj(k);
        }

        if (!Command.is(cmd, "drop")) {
          return false;
        }

        ActItem.doDrop(ch, argument, cmd, SCMD_DROP);

        for (k = game.world[ch.getInRoom()].getContents();
            k != null;
            k = game.world[ch.getInRoom()].getContents()) {
          act("$p vanishes in a puff of smoke!", false, null, k, null, TO_ROOM);
          value += MAX(1, MIN(50, k.getCost() / 10));
          extractObj(k);
        }

        if (value != 0) {
          sendToChar(ch, "You are awarded for outstanding performance.\r\n");
          act("$n has been awarded for being a good citizen.", true, ch, null, null, TO_ROOM);

          if (ch.getLevel() < 3) {
            Limits.gainExp(ch, value);
          } else {
            ch.setGold(ch.getGold() + value);
          }
        }
        return true;
      };

  private static final String mayorOpenPath =
      "W3a3003b33000c111d0d111Oe333333Oe22c222112212111a1S.";
  private static final String mayorClosePath =
      "W3a3003b33000c111d0d111CE333333CE22c222112212111a1S.";

  public static final Special mayor =
      (ch, me, cmd, argument) -> {
        if (!game.mayorMove) {
          if (game.timeInfo.getHours() == 6) {
            game.mayorMove = true;
            game.mayorPath = mayorOpenPath;
            game.mayorPathIndex = 0;
          } else if (game.timeInfo.getHours() == 20) {
            game.mayorMove = true;
            game.mayorPath = mayorClosePath;
            game.mayorPathIndex = 0;
          }
        }
        if (cmd != null
            || !game.mayorMove
            || (ch.getPos().isBelow(Position.SLEEPING))
            || (ch.getPos() == Position.FIGHTING)) {
          return false;
        }

        switch (game.mayorPath.charAt(game.mayorPathIndex)) {
          case '0':
          case '1':
          case '2':
          case '3':
            ActMovement.performMove(
                ch, Direction.fromValue(game.mayorPath.charAt(game.mayorPathIndex) - '0'), true);
            break;

          case 'W':
            ch.setPos(Position.STANDING);
            act("$n awakens and groans loudly.", false, ch, null, null, TO_ROOM);
            break;

          case 'S':
            ch.setPos(Position.SLEEPING);
            act("$n lies down and instantly falls asleep.", false, ch, null, null, TO_ROOM);
            break;

          case 'a':
            act("$n says 'Hello Honey!'", false, ch, null, null, TO_ROOM);
            act("$n smirks.", false, ch, null, null, TO_ROOM);
            break;

          case 'b':
            act(
                "$n says 'What a view!  I must get something done about that dump!'",
                false,
                ch,
                null,
                null,
                TO_ROOM);
            break;

          case 'c':
            act(
                "$n says 'Vandals!  Youngsters nowadays have no respect for anything!'",
                false,
                ch,
                null,
                null,
                TO_ROOM);
            break;

          case 'd':
            act("$n says 'Good day, citizens!'", false, ch, null, null, TO_ROOM);
            break;

          case 'e':
            act("$n says 'I hereby declare the bazaar open!'", false, ch, null, null, TO_ROOM);
            break;

          case 'E':
            act("$n says 'I hereby declare Midgaard closed!'", false, ch, null, null, TO_ROOM);
            break;

          case 'O':
            ActMovement.doGenDoor(ch, "gate", null, SCMD_UNLOCK);
            ActMovement.doGenDoor(ch, "gate", null, SCMD_OPEN);
            break;

          case 'C':
            ActMovement.doGenDoor(ch, "gate", null, SCMD_CLOSE);
            ActMovement.doGenDoor(ch, "gate", null, SCMD_LOCK);
            break;

          case '.':
            game.mayorMove = false;
            break;
          default:
            break;
        }

        game.mayorPathIndex++;
        return false;
      };

  /* ********************************************************************
   *  General special procedures for mobiles                             *
   ******************************************************************** */

  public static void npcSteal(CharData ch, CharData victim) {
    int gold;

    if (victim.isNpc()) {
      return;
    }
    if (victim.getLevel() >= LVL_IMMORT) {
      return;
    }
    if (!ch.canSee(victim)) {
      return;
    }

    if (victim.isAwake() && (randNumber(0, ch.getLevel()) == 0)) {
      act("You discover that $n has $s hands in your wallet.", false, ch, null, victim, TO_VICT);
      act("$n tries to steal gold from $N.", true, ch, null, victim, TO_NOTVICT);
    } else {
      /* Steal some gold coins */
      gold = (victim.getGold() * randNumber(1, 10)) / 100;
      if (gold > 0) {
        ch.setGold(ch.getGold() + gold);
        victim.setGold(victim.getGold() - gold);
      }
    }
  }

  /*
   * Quite lethal to low-level characters.
   */
  public static final Special snake =
      (ch, me, cmd, argument) -> {
        if (cmd != null || ch.getPos() != Position.FIGHTING || ch.getFighting() == null) {
          return false;
        }

        if ((ch.getFighting()).getInRoom() != ch.getInRoom() || randNumber(0, ch.getLevel()) != 0) {
          return false;
        }

        act("$n bites $N!", true, ch, null, ch.getFighting(), TO_NOTVICT);
        act("$n bites you!", true, ch, null, ch.getFighting(), TO_VICT);
        SpellParser.callMagic(ch, ch.getFighting(), null, SPELL_POISON, ch.getLevel(), CAST_SPELL);
        return true;
      };

  public static final Special thief =
      (ch, me, cmd, argument) -> {
        CharData cons;

        if (cmd != null || ch.getPos() != Position.STANDING) {
          return false;
        }

        for (cons = game.world[ch.getInRoom()].getPeople();
            cons != null;
            cons = cons.getNextInRoom()) {
          if (!cons.isNpc() && cons.getLevel() < LVL_IMMORT && randNumber(0, 4) == 0) {
            npcSteal(ch, cons);
            return true;
          }
        }

        return false;
      };

  public static final Special magicUser =
      (ch, me, cmd, argument) -> {
        CharData vict;

        if (cmd != null || ch.getPos() != Position.FIGHTING) {
          return false;
        }

        /* pseudo-randomly choose someone in the room who is fighting me */
        for (vict = game.world[ch.getInRoom()].getPeople();
            vict != null;
            vict = vict.getNextInRoom()) {
          if (vict.getFighting() == ch && randNumber(0, 4) == 0) {
            break;
          }
        }

        /* if I didn't pick any of those, then just slam the guy I'm fighting */
        if (vict == null && (ch.getFighting()).getInRoom() == ch.getInRoom()) {
          vict = ch.getFighting();
        }

        /* Hm...didn't pick anyone...I'll wait a round. */
        if (vict == null) {
          return true;
        }

        if (ch.getLevel() > 13 && randNumber(0, 10) == 0) {
          SpellParser.castSpell(ch, vict, null, SPELL_POISON);
        }

        if (ch.getLevel() > 7 && randNumber(0, 8) == 0) {
          SpellParser.castSpell(ch, vict, null, SPELL_BLINDNESS);
        }

        if (ch.getLevel() > 12 && randNumber(0, 12) == 0) {
          if (ch.isEvil()) {
            SpellParser.castSpell(ch, vict, null, SPELL_ENERGY_DRAIN);
          } else if (ch.isGood()) {
            SpellParser.castSpell(ch, vict, null, SPELL_DISPEL_EVIL);
          }
        }

        if (randNumber(0, 4) != 0) {
          return true;
        }

        switch (ch.getLevel()) {
          case 4:
          case 5:
            SpellParser.castSpell(ch, vict, null, SPELL_MAGIC_MISSILE);
            break;
          case 6:
          case 7:
            SpellParser.castSpell(ch, vict, null, SPELL_CHILL_TOUCH);
            break;
          case 8:
          case 9:
            SpellParser.castSpell(ch, vict, null, SPELL_BURNING_HANDS);
            break;
          case 10:
          case 11:
            SpellParser.castSpell(ch, vict, null, SPELL_SHOCKING_GRASP);
            break;
          case 12:
          case 13:
            SpellParser.castSpell(ch, vict, null, SPELL_LIGHTNING_BOLT);
            break;
          case 14:
          case 15:
          case 16:
          case 17:
            SpellParser.castSpell(ch, vict, null, SPELL_COLOR_SPRAY);
            break;
          default:
            SpellParser.castSpell(ch, vict, null, SPELL_FIREBALL);
            break;
        }
        return true;
      };

  /* ********************************************************************
   *  Special procedures for mobiles                                      *
   ******************************************************************** */

  public static final Special guildGuard =
      (ch, me, cmd, argument) -> {
        int i;
        CharData guard = (CharData) me;
        final String buf = "The guard humiliates you, and blocks your way.\r\n";
        final String buf2 = "The guard humiliates $n, and blocks $s way.";

        if (!Command.isMove(cmd) || guard.isAffectFlagged(AffectFlag.BLIND)) {
          return false;
        }

        if (ch.getLevel() >= LVL_IMMORT) {
          return false;
        }

        for (i = 0; PlayerClass.guildInfo[i].guildRoom != NOWHERE; i++) {
          /* Wrong guild or not trying to enter. */
          if (GET_ROOM_VNUM(ch.getInRoom()) != PlayerClass.guildInfo[i].guildRoom
              || cmd.index() != PlayerClass.guildInfo[i].direction) {
            continue;
          }

          /* Allow the people of the guild through. */
          if (!ch.isNpc() && ch.getCharClass().value() == PlayerClass.guildInfo[i].pcClass) {
            continue;
          }

          sendToChar(ch, "%s", buf);
          act(buf2, false, ch, null, null, TO_ROOM);
          return true;
        }

        return false;
      };

  public static final Special puff =
      (ch, me, cmd, argument) -> {
        if (cmd != null) {
          return false;
        }

        switch (randNumber(0, 60)) {
          case 0:
            ActComm.doSay(ch, "My god!  It's full of stars!", null, 0);
            return true;
          case 1:
            ActComm.doSay(ch, "How'd all those fish get up here?", null, 0);
            return true;
          case 2:
            ActComm.doSay(ch, "I'm a very female dragon.", null, 0);
            return true;
          case 3:
            ActComm.doSay(ch, "I've got a peaceful, easy feeling.", null, 0);
            return true;
          default:
            return false;
        }
      };

  public static final Special fido =
      (ch, me, cmd, argument) -> {
        ObjData i;
        ObjData temp;
        ObjData nextObj;

        if (cmd != null || !ch.isAwake()) {
          return false;
        }

        for (i = game.world[ch.getInRoom()].getContents(); i != null; i = i.getNextContent()) {
          if (!i.isCorpse()) {
            continue;
          }

          act("$n savagely devours a corpse.", false, ch, null, null, TO_ROOM);
          for (temp = i.getContains(); temp != null; temp = nextObj) {
            nextObj = temp.getNextContent();
            objFromObj(temp);
            objToRoom(temp, ch.getInRoom());
          }
          extractObj(i);
          return true;
        }

        return false;
      };

  public static final Special janitor =
      (ch, me, cmd, argument) -> {
        ObjData i;

        if (cmd != null || !ch.isAwake()) {
          return false;
        }

        for (i = game.world[ch.getInRoom()].getContents(); i != null; i = i.getNextContent()) {
          if (!i.canWear(ObjWearFlag.TAKE)) {
            continue;
          }
          if (i.getType() != ItemType.DRINKCON && i.getCost() >= 15) {
            continue;
          }
          act("$n picks up some trash.", false, ch, null, null, TO_ROOM);
          objFromRoom(i);
          objToChar(i, ch);
          return true;
        }

        return false;
      };

  public static final Special cityguard =
      (ch, me, cmd, argument) -> {
        CharData tch;
        CharData evil;
        CharData spittle;
        int maxEvil;
        int minCha;

        if (cmd != null || !ch.isAwake() || ch.getFighting() != null) {
          return false;
        }

        maxEvil = 1000;
        minCha = 6;
        spittle = evil = null;

        for (tch = game.world[ch.getInRoom()].getPeople(); tch != null; tch = tch.getNextInRoom()) {
          if (!ch.canSee(tch)) {
            continue;
          }

          if (!tch.isNpc() && tch.isPlayerFlagged(PlayerFlag.KILLER)) {
            act(
                "$n screams 'HEY!!!  You're one of those PLAYER KILLERS!!!!!!'",
                false,
                ch,
                null,
                null,
                TO_ROOM);
            Fight.hit(ch, tch, TYPE_UNDEFINED);
            return true;
          }

          if (!tch.isNpc() && tch.isPlayerFlagged(PlayerFlag.THIEF)) {
            act(
                "$n screams 'HEY!!!  You're one of those PLAYER THIEVES!!!!!!'",
                false,
                ch,
                null,
                null,
                TO_ROOM);
            Fight.hit(ch, tch, TYPE_UNDEFINED);
            return true;
          }

          if (tch.getFighting() != null
              && tch.getAlignment() < maxEvil
              && (tch.isNpc() || (tch.getFighting()).isNpc())) {
            maxEvil = tch.getAlignment();
            evil = tch;
          }

          if (tch.getCha() < minCha) {
            spittle = tch;
            minCha = tch.getCha();
          }
        }

        if (evil != null && (evil.getFighting()).getAlignment() >= 0) {
          act(
              "$n screams 'PROTECT THE INNOCENT!  BANZAI!  CHARGE!  ARARARAGGGHH!'",
              false,
              ch,
              null,
              null,
              TO_ROOM);
          Fight.hit(ch, evil, TYPE_UNDEFINED);
          return true;
        }

        /* Reward the socially inept. */
        if (spittle != null && randNumber(0, 9) == 0) {
          if (game.cityguardSpitSocial == null) {
            game.cityguardSpitSocial = CommandRegistry.find("spit");
          }

          if (game.cityguardSpitSocial != null) {
            String spitbuf = strlcpyCopy(spittle.getName(), MAX_NAME_LENGTH + 1);

            ActSocial.doAction(ch, spitbuf, game.cityguardSpitSocial, 0);
            return true;
          }
        }

        return false;
      };

  public static int PET_PRICE(CharData pet) {
    return pet.getLevel() * 300;
  }

  public static final Special petShops =
      (ch, me, cmd, argument) -> {
        StringBuilder buf = new StringBuilder();
        StringBuilder petName = new StringBuilder();
        int petRoom;
        CharData pet;

        /* Gross. */
        petRoom = ch.getInRoom() + 1;

        if (Command.is(cmd, "list")) {
          sendToChar(ch, "Available pets are:\r\n");
          for (pet = game.world[petRoom].getPeople(); pet != null; pet = pet.getNextInRoom()) {
            /* No, you can't have the Implementor as a pet if he's in there. */
            if (!pet.isNpc()) {
              continue;
            }
            sendToChar(ch, "%8d - %s\r\n", PET_PRICE(pet), pet.getName());
          }
          return true;
        } else if (Command.is(cmd, "buy")) {

          twoArguments(argument, buf, petName);

          if ((pet = getCharRoom(buf.toString(), null, petRoom)) == null || !pet.isNpc()) {
            sendToChar(ch, "There is no such pet!\r\n");
            return true;
          }
          if (ch.getGold() < PET_PRICE(pet)) {
            sendToChar(ch, "You don't have enough gold!\r\n");
            return true;
          }
          ch.setGold(ch.getGold() - PET_PRICE(pet));

          pet = Db.readMobile(pet.getMobRnum(), Db.REAL);
          pet.setExp(0);
          pet.setAffectFlag(AffectFlag.CHARM);

          if (petName.length() != 0) {
            String nb = Printf.format("%s %s", pet.getPcName(), petName);
            /* free(pet->player.name); don't free the prototype! */
            pet.setPcName(strlcpyCopy(nb, MAX_STRING_LENGTH));

            nb =
                Printf.format(
                    "%sA small sign on a chain around the neck says 'My name is %s'\r\n",
                    pet.getPlayer().getDescription(), petName);
            /* free(pet->player.description); don't free the prototype! */
            pet.getPlayer().setDescription(strlcpyCopy(nb, MAX_STRING_LENGTH));
          }
          charToRoom(pet, ch.getInRoom());
          addFollower(pet, ch);

          /* Be certain that pets can't get/carry/use/wield/wear items */
          pet.setCarryWeight(1000);
          pet.setCarryItems(100);

          sendToChar(ch, "May you enjoy your pet.\r\n");
          act("$n buys $N as a pet.", false, ch, null, pet, TO_ROOM);

          return true;
        }

        /* All commands except list and buy */
        return false;
      };

  /* ********************************************************************
   *  Special procedures for objects                                     *
   ******************************************************************** */

  public static final Special bank =
      (ch, me, cmd, argument) -> {
        int amount;

        if (Command.is(cmd, "balance")) {
          if (ch.getBankGold() > 0) {
            sendToChar(ch, "Your current balance is %d coins.\r\n", ch.getBankGold());
          } else {
            sendToChar(ch, "You currently have no money deposited.\r\n");
          }
          return true;
        } else if (Command.is(cmd, "deposit")) {
          if ((amount = Db.atoi(argument)) <= 0) {
            sendToChar(ch, "How much do you want to deposit?\r\n");
            return true;
          }
          if (ch.getGold() < amount) {
            sendToChar(ch, "You don't have that many coins!\r\n");
            return true;
          }
          ch.setGold(ch.getGold() - amount);
          ch.setBankGold(ch.getBankGold() + amount);
          sendToChar(ch, "You deposit %d coins.\r\n", amount);
          act("$n makes a bank transaction.", true, ch, null, null, TO_ROOM);
          return true;
        } else if (Command.is(cmd, "withdraw")) {
          if ((amount = Db.atoi(argument)) <= 0) {
            sendToChar(ch, "How much do you want to withdraw?\r\n");
            return true;
          }
          if (ch.getBankGold() < amount) {
            sendToChar(ch, "You don't have that many coins deposited!\r\n");
            return true;
          }
          ch.setGold(ch.getGold() + amount);
          ch.setBankGold(ch.getBankGold() - amount);
          sendToChar(ch, "You withdraw %d coins.\r\n", amount);
          act("$n makes a bank transaction.", true, ch, null, null, TO_ROOM);
          return true;
        } else {
          return false;
        }
      };
}
