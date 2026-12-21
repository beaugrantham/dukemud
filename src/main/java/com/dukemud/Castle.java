// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): castle.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: castle.c                                      Part of CircleMUD *
// *  Usage: Special procedures for King's Castle area                       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Special procedures for Kings Castle by Pjotr (d90-pem@nada.kth.se)     *
// *  Coded by Sapowox (d90-jkr@nada.kth.se)                                 *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_CHAR;
import static com.dukemud.Comm.TO_NOTVICT;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.objFromRoom;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Interpreter.SCMD_CLOSE;
import static com.dukemud.Interpreter.SCMD_LOCK;
import static com.dukemud.Interpreter.SCMD_OPEN;
import static com.dukemud.Interpreter.SCMD_UNLOCK;
import static com.dukemud.Spells.SPELL_COLOR_SPRAY;
import static com.dukemud.Spells.SPELL_FIREBALL;
import static com.dukemud.Spells.SPELL_HARM;
import static com.dukemud.Spells.SPELL_HEAL;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.randNumber;

import com.dukemud.Structs.Special;
import com.dukemud.act.ActMovement;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.Direction;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.Position;

/**
 * Port of castle.c: special procedures for the King's Castle area.
 *
 * <p>Special procedures for Kings Castle by Pjotr (d90-pem@nada.kth.se) Coded by Sapowox
 * (d90-jkr@nada.kth.se)
 */
public final class Castle {
  private Castle() {}

  /* IMPORTANT!
  The below defined number is the zone number of the Kings Castle.
  Change it to apply to your chosen zone number. The default zone
  number (On Alex and Alfa) is 80 (That is rooms and mobs have numbers
  in the 8000 series... */

  public static final int zKINGSC = 150;

  /* strncmp(a, b, n) == 0 with C's stop-at-NUL semantics */
  private static boolean strncmp0(String a, String b, int n) {
    for (int i = 0; i < n; i++) {
      int ca = i < a.length() ? a.charAt(i) : 0;
      int cb = i < b.length() ? b.charAt(i) : 0;
      if (ca != cb) {
        return false;
      }
      if (ca == 0) {
        return true;
      }
    }
    return true;
  }

  /*
   * Assign castle special procedures.
   *
   * NOTE: The mobile number isn't fully specified. It's only an offset
   * from the zone's base.
   */
  public static void castleMobSpec(int mobnum, Special specproc) {
    int vmv = castleVirtual(mobnum);
    int rmr = NOBODY;

    if (vmv != NOBODY) {
      rmr = Db.realMobile(vmv);
    }

    if (rmr == NOBODY) {
      if (!game.miniMud) {
        log("SYSERR: assign_kings_castle(): can't find mob #%d.", vmv);
      }
    } else {
      game.mobIndex[rmr].setFunc(specproc);
    }
  }

  public static int castleVirtual(int offset) {
    int zon;

    if ((zon = Db.realZone(zKINGSC)) == NOWHERE) {
      return NOBODY;
    }

    return game.zoneTable[zon].bot + offset;
  }

  public static int castleRealRoom(int roomoffset) {
    int zon;

    if ((zon = Db.realZone(zKINGSC)) == NOWHERE) {
      return NOWHERE;
    }

    return Db.realRoom(game.zoneTable[zon].bot + roomoffset);
  }

  /*
   * Routine: assign_kings_castle
   *
   * Used to assign function pointers to all mobiles in the Kings Castle.
   * Called from spec_assign.c.
   */
  public static void assignKingsCastle() {
    castleMobSpec(0, CastleGuard); /* Gwydion */
    /* Added the previous line -- Furry */
    castleMobSpec(1, kingWelmar); /* Our dear friend, the King */
    castleMobSpec(3, CastleGuard); /* Jim */
    castleMobSpec(4, CastleGuard); /* Brian */
    castleMobSpec(5, CastleGuard); /* Mick */
    castleMobSpec(6, CastleGuard); /* Matt */
    castleMobSpec(7, CastleGuard); /* Jochem */
    castleMobSpec(8, CastleGuard); /* Anne */
    castleMobSpec(9, CastleGuard); /* Andrew */
    castleMobSpec(10, CastleGuard); /* Bertram */
    castleMobSpec(11, CastleGuard); /* Jeanette */
    castleMobSpec(12, peter); /* Peter */
    castleMobSpec(13, trainingMaster); /* The training master */
    castleMobSpec(16, James); /* James the Butler */
    castleMobSpec(17, cleaning); /* Ze Cleaning Fomen */
    castleMobSpec(20, tim); /* Tim, Tom's twin */
    castleMobSpec(21, tom); /* Tom, Tim's twin */
    castleMobSpec(24, DicknDavid); /* Dick, guard of the Treasury */
    castleMobSpec(25, DicknDavid); /* David, Dicks brother */
    castleMobSpec(26, jerry); /* Jerry, the Gambler */
    castleMobSpec(27, CastleGuard); /* Michael */
    castleMobSpec(28, CastleGuard); /* Hans */
    castleMobSpec(29, CastleGuard); /* Boris */
  }

  /*
   * Routine: member_of_staff
   *
   * Used to see if a character is a member of the castle staff.
   * Used mainly by BANZAI:ng NPC:s.
   */
  public static boolean memberOfStaff(CharData chChar) {
    int chNum;

    if (!chChar.isNpc()) {
      return false;
    }

    chNum = chChar.getMobVnum();

    if (chNum == castleVirtual(1)) {
      return true;
    }

    if (chNum > castleVirtual(2) && chNum < castleVirtual(15)) {
      return true;
    }

    if (chNum > castleVirtual(15) && chNum < castleVirtual(18)) {
      return true;
    }

    if (chNum > castleVirtual(18) && chNum < castleVirtual(30)) {
      return true;
    }

    return false;
  }

  /*
   * Function: member_of_royal_guard
   *
   * Returns TRUE if the character is a guard on duty, otherwise FALSE.
   * Used by Peter the captain of the royal guard.
   */
  public static boolean memberOfRoyalGuard(CharData chChar) {
    int chNum;

    if (chChar == null || !chChar.isNpc()) {
      return false;
    }

    chNum = chChar.getMobVnum();

    if (chNum == castleVirtual(3) || chNum == castleVirtual(6)) {
      return true;
    }

    if (chNum > castleVirtual(7) && chNum < castleVirtual(12)) {
      return true;
    }

    if (chNum > castleVirtual(23) && chNum < castleVirtual(26)) {
      return true;
    }

    return false;
  }

  /*
   * Function: find_npc_by_name
   *
   * Returns a pointer to an npc by the given name.
   * Used by Tim and Tom
   */
  public static CharData findNpcByName(CharData chAtChar, String pszName, int iLen) {
    CharData ch;

    for (ch = game.world[chAtChar.getInRoom()].getPeople(); ch != null; ch = ch.getNextInRoom()) {
      if (ch.isNpc() && strncmp0(pszName, ch.getPlayer().getShortDescr(), iLen)) {
        return (ch);
      }
    }

    return (null);
  }

  /*
   * Function: find_guard
   *
   * Returns the pointer to a guard on duty.
   * Used by Peter the Captain of the Royal Guard
   */
  public static CharData findGuard(CharData chAtChar) {
    CharData ch;

    for (ch = game.world[chAtChar.getInRoom()].getPeople(); ch != null; ch = ch.getNextInRoom()) {
      if (ch.getFighting() == null && memberOfRoyalGuard(ch)) {
        return (ch);
      }
    }

    return (null);
  }

  /*
   * Function: get_victim
   *
   * Returns a pointer to a randomly chosen character in the same room,
   * fighting someone in the castle staff...
   * Used by BANZAII-ing characters and King Welmar...
   */
  public static CharData getVictim(CharData chAtChar) {
    CharData ch;
    int iNum_bad_guys = 0;
    int iVictim;

    for (ch = game.world[chAtChar.getInRoom()].getPeople(); ch != null; ch = ch.getNextInRoom()) {
      if (ch.getFighting() != null && memberOfStaff(ch.getFighting())) {
        iNum_bad_guys++;
      }
    }

    if (iNum_bad_guys == 0) {
      return (null);
    }

    iVictim = randNumber(0, iNum_bad_guys); /* How nice, we give them a chance */
    if (iVictim == 0) {
      return (null);
    }

    iNum_bad_guys = 0;

    for (ch = game.world[chAtChar.getInRoom()].getPeople(); ch != null; ch = ch.getNextInRoom()) {
      if (ch.getFighting() == null) {
        continue;
      }

      if (!memberOfStaff(ch.getFighting())) {
        continue;
      }

      if (++iNum_bad_guys != iVictim) {
        continue;
      }

      return (ch);
    }

    return (null);
  }

  /*
   * Function: banzaii
   *
   * Makes a character banzaii on attackers of the castle staff.
   * Used by Guards, Tim, Tom, Dick, David, Peter, Master, King and Guards.
   */
  public static boolean banzaii(CharData ch) {
    CharData chOpponent;

    if (!ch.isAwake() || ch.getPos() == Position.FIGHTING || (chOpponent = getVictim(ch)) == null) {
      return false;
    }

    act(
        "$n roars: 'Protect the Kingdom of Great King Welmar!  BANZAIIII!!!'",
        false,
        ch,
        null,
        null,
        TO_ROOM);
    Fight.hit(ch, chOpponent, TYPE_UNDEFINED);
    return true;
  }

  /*
   * Function: do_npc_rescue
   *
   * Makes ch_hero rescue ch_victim.
   * Used by Tim and Tom
   */
  public static boolean doNpcRescue(CharData chHero, CharData chVictim) {
    CharData chBadGuy;

    for (chBadGuy = game.world[chHero.getInRoom()].getPeople();
        chBadGuy != null && (chBadGuy.getFighting() != chVictim);
        chBadGuy = chBadGuy.getNextInRoom()) {}

    /* NO WAY I'll rescue the one I'm fighting! */
    if (chBadGuy == null || chBadGuy == chHero) {
      return false;
    }

    act("You bravely rescue $N.\r\n", false, chHero, null, chVictim, TO_CHAR);
    act("You are rescued by $N, your loyal friend!\r\n", false, chVictim, null, chHero, TO_CHAR);
    act("$n heroically rescues $N.", false, chHero, null, chVictim, TO_NOTVICT);

    if (chBadGuy.getFighting() != null) {
      Fight.stopFighting(chBadGuy);
    }
    if (chHero.getFighting() != null) {
      Fight.stopFighting(chHero);
    }

    Fight.setFighting(chHero, chBadGuy);
    Fight.setFighting(chBadGuy, chHero);
    return true;
  }

  /*
   * Procedure to block a person trying to enter a room.
   * Used by Tim/Tom at Kings bedroom and Dick/David at treasury.
   */
  public static boolean blockWay(
      CharData ch, Command cmd, String arg, int iIn_room, int iProhibited_direction) {
    if (cmd == null || cmd.index() != ++iProhibited_direction) {
      return false;
    }

    if (ch.getPlayer().getShortDescr() != null
        && strncmp0(ch.getPlayer().getShortDescr(), "King Welmar", 11)) {
      return false;
    }

    if (ch.getInRoom() != Db.realRoom(iIn_room)) {
      return false;
    }

    if (!memberOfStaff(ch)) {
      act("The guard roars at $n and pushes $m back.", false, ch, null, null, TO_ROOM);
    }

    sendToChar(ch, "The guard roars: 'Entrance is Prohibited!', and pushes you back.\r\n");
    return true;
  }

  /*
   * Routine to check if an object is trash...
   * Used by James the Butler and the Cleaning Lady.
   */
  public static boolean isTrash(ObjData i) {
    if (!i.canWear(ObjWearFlag.TAKE)) {
      return false;
    }

    if (i.getType() == ItemType.DRINKCON || i.getCost() <= 10) {
      return true;
    }

    return false;
  }

  /*
   * Function: fry_victim
   *
   * Finds a suitabe victim, and cast some _NASTY_ spell on him.
   * Used by King Welmar
   */
  public static void fryVictim(CharData ch) {
    CharData tch;

    if (ch.getMana() < 10) {
      return;
    }

    /* Find someone suitable to fry ! */
    if ((tch = getVictim(ch)) == null) {
      return;
    }

    switch (randNumber(0, 8)) {
      case 1:
      case 2:
      case 3:
        sendToChar(ch, "You raise your hand in a dramatical gesture.\r\n");
        act("$n raises $s hand in a dramatical gesture.", true, ch, null, null, TO_ROOM);
        SpellParser.castSpell(ch, tch, null, SPELL_COLOR_SPRAY);
        break;
      case 4:
      case 5:
        sendToChar(ch, "You concentrate and mumble to yourself.\r\n");
        act("$n concentrates, and mumbles to $mself.", true, ch, null, null, TO_ROOM);
        SpellParser.castSpell(ch, tch, null, SPELL_HARM);
        break;
      case 6:
      case 7:
        act("You look deeply into the eyes of $N.", true, ch, null, tch, TO_CHAR);
        act("$n looks deeply into the eyes of $N.", true, ch, null, tch, TO_NOTVICT);
        act("You see an ill-boding flame in the eye of $n.", true, ch, null, tch, TO_VICT);
        SpellParser.castSpell(ch, tch, null, SPELL_FIREBALL);
        break;
      default:
        if (randNumber(0, 1) == 0) {
          SpellParser.castSpell(ch, ch, null, SPELL_HEAL);
        }
        break;
    }

    ch.setMana(ch.getMana() - 10);

    return;
  }

  /*
   * Function: king_welmar
   *
   * Control the actions and movements of the King.
   * Used by King Welmar.
   */
  private static final String[] kingMonolog = {
    "$n proclaims 'Primus in regnis Geticis coronam'.",
    "$n proclaims 'regiam gessi, subiique regis'.",
    "$n proclaims 'munus et mores colui sereno'.",
    "$n proclaims 'principe dignos'."
  };
  private static final String kingBedroomPath = "s33004o1c1S.";
  private static final String kingThronePath = "W3o3cG52211rg.";
  private static final String kingMonologPath = "ABCDPPPP.";

  public static final Special kingWelmar =
      (ch, me, cmd, argument) -> {
        if (!game.kingMove) {
          if (game.timeInfo.getHours() == 8 && ch.getInRoom() == castleRealRoom(51)) {
            game.kingMove = true;
            game.kingPath = kingThronePath;
            game.kingPathIndex = 0;
          } else if (game.timeInfo.getHours() == 21 && ch.getInRoom() == castleRealRoom(17)) {
            game.kingMove = true;
            game.kingPath = kingBedroomPath;
            game.kingPathIndex = 0;
          } else if (game.timeInfo.getHours() == 12 && ch.getInRoom() == castleRealRoom(17)) {
            game.kingMove = true;
            game.kingPath = kingMonologPath;
            game.kingPathIndex = 0;
          }
        }
        if (cmd != null
            || (ch.getPos().isBelow(Position.SLEEPING))
            || (ch.getPos() == Position.SLEEPING && !game.kingMove)) {
          return false;
        }

        if (ch.getPos() == Position.FIGHTING) {
          fryVictim(ch);
          return false;
        } else if (banzaii(ch)) {
          return false;
        }

        if (!game.kingMove) {
          return false;
        }

        char pc = game.kingPath.charAt(game.kingPathIndex);
        switch (pc) {
          case '0':
          case '1':
          case '2':
          case '3':
          case '4':
          case '5':
            ActMovement.performMove(ch, Direction.fromValue(pc - '0'), true);
            break;

          case 'A':
          case 'B':
          case 'C':
          case 'D':
            act(kingMonolog[pc - 'A'], false, ch, null, null, TO_ROOM);
            break;

          case 'P':
            break;

          case 'W':
            ch.setPos(Position.STANDING);
            act("$n awakens and stands up.", false, ch, null, null, TO_ROOM);
            break;

          case 'S':
            ch.setPos(Position.SLEEPING);
            act(
                "$n lies down on $s beautiful bed and instantly falls asleep.",
                false,
                ch,
                null,
                null,
                TO_ROOM);
            break;

          case 'r':
            ch.setPos(Position.SITTING);
            act("$n sits down on $s great throne.", false, ch, null, null, TO_ROOM);
            break;

          case 's':
            ch.setPos(Position.STANDING);
            act("$n stands up.", false, ch, null, null, TO_ROOM);
            break;

          case 'G':
            act("$n says 'Good morning, trusted friends.'", false, ch, null, null, TO_ROOM);
            break;

          case 'g':
            act("$n says 'Good morning, dear subjects.'", false, ch, null, null, TO_ROOM);
            break;

          case 'o':
            ActMovement.doGenDoor(ch, "door", null, SCMD_UNLOCK);
            ActMovement.doGenDoor(ch, "door", null, SCMD_OPEN);
            break;

          case 'c':
            ActMovement.doGenDoor(ch, "door", null, SCMD_CLOSE);
            ActMovement.doGenDoor(ch, "door", null, SCMD_LOCK);
            break;

          case '.':
            game.kingMove = false;
            break;
          default:
            break;
        }

        game.kingPathIndex++;
        return false;
      };

  /*
   * Function: training_master
   *
   * Acts actions to the training room, if his students are present.
   * Also allowes warrior-class to practice.
   * Used by the Training Master.
   */
  public static final Special trainingMaster =
      (ch, me, cmd, argument) -> {
        CharData pupil1;
        CharData pupil2 = null;
        CharData tch;

        if (!ch.isAwake() || (ch.getPos() == Position.FIGHTING)) {
          return false;
        }

        if (cmd != null) {
          return false;
        }

        if (banzaii(ch) || randNumber(0, 2) != 0) {
          return false;
        }

        if ((pupil1 = findNpcByName(ch, "Brian", 5)) == null) {
          return false;
        }

        if ((pupil2 = findNpcByName(ch, "Mick", 4)) == null) {
          return false;
        }

        if (pupil1.getFighting() != null || pupil2.getFighting() != null) {
          return false;
        }

        if (randNumber(0, 1) != 0) {
          tch = pupil1;
          pupil1 = pupil2;
          pupil2 = tch;
        }

        switch (randNumber(0, 7)) {
          case 0:
            act(
                "$n hits $N on $s head with a powerful blow.",
                false,
                pupil1,
                null,
                pupil2,
                TO_NOTVICT);
            act(
                "You hit $N on $s head with a powerful blow.",
                false,
                pupil1,
                null,
                pupil2,
                TO_CHAR);
            act(
                "$n hits you on your head with a powerful blow.",
                false,
                pupil1,
                null,
                pupil2,
                TO_VICT);
            break;

          case 1:
            act("$n hits $N in $s chest with a thrust.", false, pupil1, null, pupil2, TO_NOTVICT);
            act("You manage to thrust $N in the chest.", false, pupil1, null, pupil2, TO_CHAR);
            act("$n manages to thrust you in your chest.", false, pupil1, null, pupil2, TO_VICT);
            break;

          case 2:
            sendToChar(ch, "You command your pupils to bow.\r\n");
            act("$n commands $s pupils to bow.", false, ch, null, null, TO_ROOM);
            act("$n bows before $N.", false, pupil1, null, pupil2, TO_NOTVICT);
            act("$N bows before $n.", false, pupil1, null, pupil2, TO_NOTVICT);
            act(
                "You bow before $N, who returns your gesture.",
                false,
                pupil1,
                null,
                pupil2,
                TO_CHAR);
            act(
                "You bow before $n, who returns your gesture.",
                false,
                pupil1,
                null,
                pupil2,
                TO_VICT);
            break;

          case 3:
            act(
                "$N yells at $n, as he fumbles and drops $s sword.",
                false,
                pupil1,
                null,
                ch,
                TO_NOTVICT);
            act("$n quickly picks up $s weapon.", false, pupil1, null, null, TO_ROOM);
            act(
                "$N yells at you, as you fumble, losing your weapon.",
                false,
                pupil1,
                null,
                ch,
                TO_CHAR);
            sendToChar(pupil1, "You quickly pick up your weapon again.\r\n");
            act(
                "You yell at $n, as he fumbles, losing $s weapon.",
                false,
                pupil1,
                null,
                ch,
                TO_VICT);
            break;

          case 4:
            act(
                "$N tricks $n, and slashes him across the back.",
                false,
                pupil1,
                null,
                pupil2,
                TO_NOTVICT);
            act(
                "$N tricks you, and slashes you across your back.",
                false,
                pupil1,
                null,
                pupil2,
                TO_CHAR);
            act(
                "You trick $n, and quickly slash him across $s back.",
                false,
                pupil1,
                null,
                pupil2,
                TO_VICT);
            break;

          case 5:
            act(
                "$n lunges a blow at $N but $N parries skillfully.",
                false,
                pupil1,
                null,
                pupil2,
                TO_NOTVICT);
            act(
                "You lunge a blow at $N but $E parries skillfully.",
                false,
                pupil1,
                null,
                pupil2,
                TO_CHAR);
            act(
                "$n lunges a blow at you, but you skillfully parry it.",
                false,
                pupil1,
                null,
                pupil2,
                TO_VICT);
            break;

          case 6:
            act(
                "$n clumsily tries to kick $N, but misses.",
                false,
                pupil1,
                null,
                pupil2,
                TO_NOTVICT);
            act(
                "You clumsily miss $N with your poor excuse for a kick.",
                false,
                pupil1,
                null,
                pupil2,
                TO_CHAR);
            act(
                "$n fails an unusually clumsy attempt at kicking you.",
                false,
                pupil1,
                null,
                pupil2,
                TO_VICT);
            break;

          default:
            sendToChar(ch, "You show your pupils an advanced technique.\r\n");
            act("$n shows $s pupils an advanced technique.", false, ch, null, null, TO_ROOM);
            break;
        }

        return false;
      };

  public static final Special tom =
      (ch, me, cmd, argument) -> castleTwinProc(ch, cmd, argument, 48, "Tim");

  public static final Special tim =
      (ch, me, cmd, argument) -> castleTwinProc(ch, cmd, argument, 49, "Tom");

  /*
   * Common routine for the Castle Twins.
   */
  public static boolean castleTwinProc(
      CharData ch, Command cmd, String arg, int ctlnum, String twinname) {
    CharData king;
    CharData twin;

    if (!ch.isAwake()) {
      return false;
    }

    if (cmd != null) {
      return blockWay(ch, cmd, arg, castleVirtual(ctlnum), 1);
    }

    if ((king = findNpcByName(ch, "King Welmar", 11)) != null) {
      if (ch.getMaster() == null) {
        ActMovement.doFollow(ch, "King Welmar", null, 0);
      }
      if (king.getFighting() != null) {
        doNpcRescue(ch, king);
      }
    }

    if ((twin = findNpcByName(ch, twinname, twinname.length())) != null) {
      if (twin.getFighting() != null && 2 * twin.getHit() < ch.getHit()) {
        doNpcRescue(ch, twin);
      }
    }

    if (ch.getPos() != Position.FIGHTING) {
      banzaii(ch);
    }

    return false;
  }

  /*
   * Routine for James the Butler.
   * Complains if he finds any trash...
   *
   * This doesn't make sure he _can_ carry it...
   */
  public static final Special James = (ch, me, cmd, argument) -> castleCleaner(ch, cmd, true);

  /*
   * Common code for James and the Cleaning Woman.
   */
  public static boolean castleCleaner(CharData ch, Command cmd, boolean gripe) {
    ObjData i;

    if (cmd != null || !ch.isAwake() || ch.getPos() == Position.FIGHTING) {
      return false;
    }

    for (i = game.world[ch.getInRoom()].getContents(); i != null; i = i.getNextContent()) {
      if (!isTrash(i)) {
        continue;
      }

      if (gripe) {
        act(
            "$n says: 'My oh my!  I ought to fire that lazy cleaning woman!'",
            false,
            ch,
            null,
            null,
            TO_ROOM);
        act("$n picks up a piece of trash.", false, ch, null, null, TO_ROOM);
      }
      objFromRoom(i);
      objToChar(i, ch);
      return true;
    }

    return false;
  }

  /*
   * Routine for the Cleaning Woman.
   * Picks up any trash she finds...
   */
  public static final Special cleaning = (ch, me, cmd, argument) -> castleCleaner(ch, cmd, false);

  /*
   * Routine: CastleGuard
   *
   * Standard routine for ordinary castle guards.
   */
  public static final Special CastleGuard =
      (ch, me, cmd, argument) -> {
        if (cmd != null || !ch.isAwake() || (ch.getPos() == Position.FIGHTING)) {
          return false;
        }

        return (banzaii(ch));
      };

  /*
   * Routine: DicknDave
   *
   * Routine for the guards Dick and David.
   */
  public static final Special DicknDavid =
      (ch, me, cmd, argument) -> {
        if (!ch.isAwake()) {
          return false;
        }

        if (cmd == null && ch.getPos() != Position.FIGHTING) {
          banzaii(ch);
        }

        return (blockWay(ch, cmd, argument, castleVirtual(36), 1));
      };

  /*
   * Routine: peter
   * Routine for Captain of the Guards.
   */
  public static final Special peter =
      (ch, me, cmd, argument) -> {
        CharData chGuard = null;

        if (cmd != null || !ch.isAwake() || ch.getPos() == Position.FIGHTING) {
          return false;
        }

        if (banzaii(ch)) {
          return false;
        }

        if (randNumber(0, 3) == 0 && (chGuard = findGuard(ch)) != null) {
          switch (randNumber(0, 5)) {
            case 0:
              act(
                  "$N comes sharply into attention as $n inspects $M.",
                  false,
                  ch,
                  null,
                  chGuard,
                  TO_NOTVICT);
              act(
                  "$N comes sharply into attention as you inspect $M.",
                  false,
                  ch,
                  null,
                  chGuard,
                  TO_CHAR);
              act(
                  "You go sharply into attention as $n inspects you.",
                  false,
                  ch,
                  null,
                  chGuard,
                  TO_VICT);
              break;
            case 1:
              act("$N looks very small, as $n roars at $M.", false, ch, null, chGuard, TO_NOTVICT);
              act("$N looks very small as you roar at $M.", false, ch, null, chGuard, TO_CHAR);
              act("You feel very small as $N roars at you.", false, ch, null, chGuard, TO_VICT);
              break;
            case 2:
              act("$n gives $N some Royal directions.", false, ch, null, chGuard, TO_NOTVICT);
              act("You give $N some Royal directions.", false, ch, null, chGuard, TO_CHAR);
              act("$n gives you some Royal directions.", false, ch, null, chGuard, TO_VICT);
              break;
            case 3:
              act("$n looks at you.", false, ch, null, chGuard, TO_VICT);
              act("$n looks at $N.", false, ch, null, chGuard, TO_NOTVICT);
              act("$n growls: 'Those boots need polishing!'", false, ch, null, chGuard, TO_ROOM);
              act("You growl at $N.", false, ch, null, chGuard, TO_CHAR);
              break;
            case 4:
              act("$n looks at you.", false, ch, null, chGuard, TO_VICT);
              act("$n looks at $N.", false, ch, null, chGuard, TO_NOTVICT);
              act("$n growls: 'Straighten that collar!'", false, ch, null, chGuard, TO_ROOM);
              act("You growl at $N.", false, ch, null, chGuard, TO_CHAR);
              break;
            default:
              act("$n looks at you.", false, ch, null, chGuard, TO_VICT);
              act("$n looks at $N.", false, ch, null, chGuard, TO_NOTVICT);
              act(
                  "$n growls: 'That chain mail looks rusty!  CLEAN IT !!!'",
                  false,
                  ch,
                  null,
                  chGuard,
                  TO_ROOM);
              act("You growl at $N.", false, ch, null, chGuard, TO_CHAR);
              break;
          }
        }

        return false;
      };

  /*
   * Procedure for Jerry and Michael in x08 of King's Castle.
   * Code by Sapowox modified by Pjotr.(Original code from Master)
   */
  public static final Special jerry =
      (ch, me, cmd, argument) -> {
        CharData gambler1;
        CharData gambler2 = null;
        CharData tch;

        if (!ch.isAwake() || (ch.getPos() == Position.FIGHTING)) {
          return false;
        }

        if (cmd != null) {
          return false;
        }

        if (banzaii(ch) || randNumber(0, 2) != 0) {
          return false;
        }

        gambler1 = ch; /* C tests this for NULL, but ch was already used above */

        if ((gambler2 = findNpcByName(ch, "Michael", 7)) == null) {
          return false;
        }

        if (gambler1.getFighting() != null || gambler2.getFighting() != null) {
          return false;
        }

        if (randNumber(0, 1) != 0) {
          tch = gambler1;
          gambler1 = gambler2;
          gambler2 = tch;
        }

        switch (randNumber(0, 5)) {
          case 0:
            act(
                "$n rolls the dice and cheers loudly at the result.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act("You roll the dice and cheer. GREAT!", false, gambler1, null, gambler2, TO_CHAR);
            act("$n cheers loudly as $e rolls the dice.", false, gambler1, null, gambler2, TO_VICT);
            break;
          case 1:
            act(
                "$n curses the Goddess of Luck roundly as he sees $N's roll.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act(
                "You curse the Goddess of Luck as $N rolls.",
                false,
                gambler1,
                null,
                gambler2,
                TO_CHAR);
            act("$n swears angrily. You are in luck!", false, gambler1, null, gambler2, TO_VICT);
            break;
          case 2:
            act(
                "$n sighs loudly and gives $N some gold.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act(
                "You sigh loudly at the pain of having to give $N some gold.",
                false,
                gambler1,
                null,
                gambler2,
                TO_CHAR);
            act(
                "$n sighs loudly as $e gives you your rightful win.",
                false,
                gambler1,
                null,
                gambler2,
                TO_VICT);
            break;
          case 3:
            act(
                "$n smiles remorsefully as $N's roll tops $s.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act(
                "You smile sadly as you see that $N beats you. Again.",
                false,
                gambler1,
                null,
                gambler2,
                TO_CHAR);
            act(
                "$n smiles remorsefully as your roll tops $s.",
                false,
                gambler1,
                null,
                gambler2,
                TO_VICT);
            break;
          case 4:
            act(
                "$n excitedly follows the dice with $s eyes.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act(
                "You excitedly follow the dice with your eyes.",
                false,
                gambler1,
                null,
                gambler2,
                TO_CHAR);
            act(
                "$n excitedly follows the dice with $s eyes.",
                false,
                gambler1,
                null,
                gambler2,
                TO_VICT);
            break;
          default:
            act(
                "$n says 'Well, my luck has to change soon', as he shakes the dice.",
                false,
                gambler1,
                null,
                gambler2,
                TO_NOTVICT);
            act(
                "You say 'Well, my luck has to change soon' and shake the dice.",
                false,
                gambler1,
                null,
                gambler2,
                TO_CHAR);
            act(
                "$n says 'Well, my luck has to change soon', as he shakes the dice.",
                false,
                gambler1,
                null,
                gambler2,
                TO_VICT);
            break;
        }
        return false;
      };
}
