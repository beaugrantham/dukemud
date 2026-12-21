// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spells.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spells.c                                      Part of CircleMUD *
// *  Usage: Implementation of "manual spells".  Circle 2.2 spell compat.    *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_CHAR;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Game.game;
import static com.dukemud.Spells.SAVING_PARA;
import static com.dukemud.Spells.SAVING_SPELL;
import static com.dukemud.Spells.SPELL_CHARM;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.addFollower;
import static com.dukemud.Utils.age;
import static com.dukemud.Utils.circleFollow;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.sprintbit;
import static com.dukemud.Utils.sprinttype;
import static com.dukemud.Utils.stopFollower;

import com.dukemud.act.ActInformative;
import com.dukemud.act.ActItem;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.model.TimeInfoData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.Sex;

/**
 * Port of CircleMUD 3.1 spells.c ("manual spells").
 *
 * <p>Java naming: Spells.java already holds the spells.h constants, so the implementation file
 * spells.c is called SpellFns. ASPELL(name) becomes a static method (int level, CharData ch,
 * CharData victim, ObjData obj).
 */
public final class SpellFns {
  private SpellFns() {}

  public static void spellCreateWater(int level, CharData ch, CharData victim, ObjData obj) {
    int water;

    if (ch == null || obj == null) {
      return;
    }
    /* level = MAX(MIN(level, LVL_IMPL), 1);  - not used */

    if (obj.getType() == ItemType.DRINKCON) {
      if ((obj.getLiquid() != Liquid.WATER) && (obj.getVal(1) != 0)) {
        ActItem.nameFromDrinkcon(obj);
        obj.setLiquid(Liquid.SLIME);
        ActItem.nameToDrinkcon(obj, Liquid.SLIME);
      } else {
        water = Math.max(obj.getVal(0) - obj.getVal(1), 0);
        if (water > 0) {
          if (obj.getVal(1) >= 0) {
            ActItem.nameFromDrinkcon(obj);
          }
          obj.setLiquid(Liquid.WATER);
          obj.setVal(1, obj.getVal(1) + water);
          ActItem.nameToDrinkcon(obj, Liquid.WATER);
          ActItem.weightChangeObject(obj, water);
          act("$p is filled.", false, ch, obj, null, TO_CHAR);
        }
      }
    }
  }

  public static void spellRecall(int level, CharData ch, CharData victim, ObjData obj) {
    if (victim == null || victim.isNpc()) {
      return;
    }

    act("$n disappears.", true, victim, null, null, TO_ROOM);
    Handler.charFromRoom(victim);
    Handler.charToRoom(victim, game.rMortalStartRoom);
    act("$n appears in the middle of the room.", true, victim, null, null, TO_ROOM);
    ActInformative.lookAtRoom(victim, false);
  }

  public static void spellTeleport(int level, CharData ch, CharData victim, ObjData obj) {
    int toRoom;

    if (victim == null || victim.isNpc()) {
      return;
    }

    do {
      toRoom = randNumber(0, game.topOfWorld);
    } while (game.world[toRoom].isFlagged(RoomFlag.PRIVATE, RoomFlag.DEATH, RoomFlag.GODROOM));

    act("$n slowly fades out of existence and is gone.", false, victim, null, null, TO_ROOM);
    Handler.charFromRoom(victim);
    Handler.charToRoom(victim, toRoom);
    act("$n slowly fades into existence.", false, victim, null, null, TO_ROOM);
    ActInformative.lookAtRoom(victim, false);
  }

  static final String SUMMON_FAIL = "You failed.\r\n";

  public static void spellSummon(int level, CharData ch, CharData victim, ObjData obj) {
    if (ch == null || victim == null) {
      return;
    }

    if (victim.getLevel() > Math.min(LVL_IMMORT - 1, level + 3)) {
      sendToChar(ch, "%s", SUMMON_FAIL);
      return;
    }

    if (!Config.pkAllowed) {
      if (victim.isMobFlagged(MobFlag.AGGRESSIVE)) {
        act(
            "As the words escape your lips and $N travels\r\n"
                + "through time and space towards you, you realize that $E is\r\n"
                + "aggressive and might harm you, so you wisely send $M back.",
            false,
            ch,
            null,
            victim,
            TO_CHAR);
        return;
      }
      if (!victim.isNpc()
          && !victim.isPrefFlagged(PrefFlag.SUMMONABLE)
          && !victim.isPlayerFlagged(PlayerFlag.KILLER)) {
        sendToChar(
            victim,
            "%s just tried to summon you to: %s.\r\n"
                + "%s failed because you have summon protection on.\r\n"
                + "Type NOSUMMON to allow other players to summon you.\r\n",
            ch.getName(),
            game.world[ch.getInRoom()].getName(),
            (ch.getSex() == Sex.MALE) ? "He" : "She");

        sendToChar(ch, "You failed because %s has summon protection on.\r\n", victim.getName());
        mudlog(
            BRF,
            LVL_IMMORT,
            true,
            "%s failed summoning %s to %s.",
            ch.getName(),
            victim.getName(),
            game.world[ch.getInRoom()].getName());
        return;
      }
    }

    if (victim.isMobFlagged(MobFlag.NOSUMMON)
        || (victim.isNpc() && Magic.magSavingthrow(victim, SAVING_SPELL, 0))) {
      sendToChar(ch, "%s", SUMMON_FAIL);
      return;
    }

    act("$n disappears suddenly.", true, victim, null, null, TO_ROOM);

    Handler.charFromRoom(victim);
    Handler.charToRoom(victim, ch.getInRoom());

    act("$n arrives suddenly.", true, victim, null, null, TO_ROOM);
    act("$n has summoned you!", false, ch, null, victim, TO_VICT);
    ActInformative.lookAtRoom(victim, false);
  }

  public static void spellLocateObject(int level, CharData ch, CharData victim, ObjData obj) {
    ObjData i;
    String name;
    int j;

    /*
     * FIXME: This is broken.  The spell parser routines took the argument
     * the player gave to the spell and located an object with that keyword.
     * Since we're passed the object and not the keyword we can only guess
     * at what the player originally meant to search for. -gg
     */
    name = Handler.fname(obj.getName());
    j = level / 2;

    for (i = game.objectList; i != null && (j > 0); i = i.getNext()) {
      if (Handler.isname(name, i.getName()) == 0) {
        continue;
      }

      /* C prints "%c%s" with UPPER(*short_description) and the whole string. */
      sendToChar(ch, "%c%s", UPPER(i.getShortDescription().charAt(0)), i.getShortDescription());

      if (i.getCarriedBy() != null) {
        sendToChar(ch, " is being carried by %s.\r\n", i.getCarriedBy().pers(ch));
      } else if (i.getInRoom() != NOWHERE) {
        sendToChar(ch, " is in %s.\r\n", game.world[i.getInRoom()].getName());
      } else if (i.getInObj() != null) {
        sendToChar(ch, " is in %s.\r\n", i.getInObj().getShortDescription());
      } else if (i.getWornBy() != null) {
        sendToChar(ch, " is being worn by %s.\r\n", i.getWornBy().pers(ch));
      } else {
        sendToChar(ch, "'s location is uncertain.\r\n");
      }

      j--;
    }

    if (j == level / 2) {
      sendToChar(ch, "You sense nothing.\r\n");
    }
  }

  public static void spellCharm(int level, CharData ch, CharData victim, ObjData obj) {
    AffectedType af = new AffectedType();

    if (victim == null || ch == null) {
      return;
    }

    if (victim == ch) {
      sendToChar(ch, "You like yourself even better!\r\n");
    } else if (!victim.isNpc() && !victim.isPrefFlagged(PrefFlag.SUMMONABLE)) {
      sendToChar(ch, "You fail because SUMMON protection is on!\r\n");
    } else if (victim.isAffectFlagged(AffectFlag.SANCTUARY)) {
      sendToChar(ch, "Your victim is protected by sanctuary!\r\n");
    } else if (victim.isMobFlagged(MobFlag.NOCHARM)) {
      sendToChar(ch, "Your victim resists!\r\n");
    } else if (ch.isAffectFlagged(AffectFlag.CHARM)) {
      sendToChar(ch, "You can't have any followers of your own!\r\n");
    } else if (victim.isAffectFlagged(AffectFlag.CHARM) || level < victim.getLevel()) {
      sendToChar(ch, "You fail.\r\n");
    }
    /* player charming another player - no legal reason for this */
    else if (!Config.pkAllowed && !victim.isNpc()) {
      sendToChar(ch, "You fail - shouldn't be doing it anyway.\r\n");
    } else if (circleFollow(victim, ch)) {
      sendToChar(ch, "Sorry, following in circles can not be allowed.\r\n");
    } else if (Magic.magSavingthrow(victim, SAVING_PARA, 0)) {
      sendToChar(ch, "Your victim resists!\r\n");
    } else {
      if (victim.getMaster() != null) {
        stopFollower(victim);
      }

      addFollower(victim, ch);

      af.setType(SPELL_CHARM);
      af.setDuration(24 * 2);
      if (ch.getCha() != 0) {
        af.setDuration(af.getDuration() * ch.getCha());
      }
      if (victim.getInt() != 0) {
        af.setDuration(af.getDuration() / victim.getInt());
      }
      af.setModifier(0);
      af.setLocation(ApplyType.NONE);
      af.flags(Flags.of(AffectFlag.CHARM));
      Handler.affectToChar(victim, af);

      act("Isn't $n just such a nice fellow?", false, ch, null, victim, TO_VICT);
      if (victim.isNpc()) {
        victim.removeMobFlag(MobFlag.SPEC);
      }
    }
  }

  public static void spellIdentify(int level, CharData ch, CharData victim, ObjData obj) {
    int i;
    boolean found;
    int len;

    if (obj != null) {
      StringBuilder bitbuf = new StringBuilder();

      sprinttype(obj.getType().value(), ItemType.NAMES, bitbuf, MAX_STRING_LENGTH);
      sendToChar(
          ch,
          "You feel informed:\r\nObject '%s', Item type: %s\r\n",
          obj.getShortDescription(),
          bitbuf.toString());

      if (obj.affectFlags().bits() != 0) {
        sprintbit(obj.affectFlags().bits(), AffectFlag.NAMES, bitbuf, MAX_STRING_LENGTH);
        sendToChar(ch, "Item will give you following abilities:  %s\r\n", bitbuf.toString());
      }

      sprintbit(obj.extraFlags().bits(), ObjExtraFlag.NAMES, bitbuf, MAX_STRING_LENGTH);
      sendToChar(ch, "Item is: %s\r\n", bitbuf.toString());

      sendToChar(
          ch, "Weight: %d, Value: %d, Rent: %d\r\n", obj.getWeight(), obj.getCost(), obj.getRent());

      switch (obj.getType()) {
        case SCROLL:
        case POTION:
          {
            /*
             * C snprintf()s at bitbuf+len, so the first write replaces the old
             * contents; if no spell is >= 1 the earlier contents are printed.
             */
            StringBuilder sp = new StringBuilder();
            boolean wrote = false;
            len = 0;

            if (obj.getVal(1) >= 1) {
              sp.append(" ").append(SpellParser.skillName(obj.getVal(1)));
              wrote = true;
              len = sp.length();
            }

            if (obj.getVal(2) >= 1 && len < MAX_STRING_LENGTH) {
              sp.append(" ").append(SpellParser.skillName(obj.getVal(2)));
              wrote = true;
              len = sp.length();
            }

            if (obj.getVal(3) >= 1 && len < MAX_STRING_LENGTH) {
              sp.append(" ").append(SpellParser.skillName(obj.getVal(3)));
              wrote = true;
              len = sp.length();
            }
            if (wrote) {
              bitbuf.setLength(0);
              bitbuf.append(sp);
            }

            sendToChar(
                ch,
                "This %s casts: %s\r\n",
                ItemType.NAMES[obj.getType().value()],
                bitbuf.toString());
            break;
          }
        case WAND:
        case STAFF:
          sendToChar(
              ch,
              "This %s casts: %s\r\nIt has %d maximum charge%s and %d remaining.\r\n",
              ItemType.NAMES[obj.getType().value()],
              SpellParser.skillName(obj.getVal(3)),
              obj.getVal(1),
              obj.getVal(1) == 1 ? "" : "s",
              obj.getVal(2));
          break;
        case WEAPON:
          sendToChar(
              ch,
              "Damage Dice is '%dD%d' for an average per-round damage of %.1f.\r\n",
              obj.getVal(1),
              obj.getVal(2),
              ((obj.getVal(2) + 1) / 2.0) * obj.getVal(1));
          break;
        case ARMOR:
          sendToChar(ch, "AC-apply is %d\r\n", obj.getVal(0));
          break;
        default:
          break;
      }
      found = false;
      for (i = 0; i < MAX_OBJ_AFFECT; i++) {
        if ((obj.getAffected(i).getLocation() != ApplyType.NONE)
            && (obj.getAffected(i).getModifier() != 0)) {
          if (!found) {
            sendToChar(ch, "Can affect you as :\r\n");
            found = true;
          }
          sprinttype(
              obj.getAffected(i).getLocation().value(), ApplyType.NAMES, bitbuf, MAX_STRING_LENGTH);
          sendToChar(
              ch, "   Affects: %s By %d\r\n", bitbuf.toString(), obj.getAffected(i).getModifier());
        }
      }
    } else if (victim != null) {
      /* victim */
      sendToChar(ch, "Name: %s\r\n", victim.getName());
      if (!victim.isNpc()) {
        /* C calls age() four times; it is pure, so one call is the same. */
        TimeInfoData a = age(victim);
        sendToChar(
            ch,
            "%s is %d years, %d months, %d days and %d hours old.\r\n",
            victim.getName(),
            a.getYear(),
            a.getMonth(),
            a.getDay(),
            a.getHours());
      }
      sendToChar(ch, "Height %d cm, Weight %d pounds\r\n", victim.getHeight(), victim.getWeight());
      sendToChar(
          ch,
          "Level: %d, Hits: %d, Mana: %d\r\n",
          victim.getLevel(),
          victim.getHit(),
          victim.getMana());
      sendToChar(
          ch,
          "AC: %d, Hitroll: %d, Damroll: %d\r\n",
          Fight.computeArmorClass(victim),
          victim.getHitroll(),
          victim.getDamroll());
      sendToChar(
          ch,
          "Str: %d/%d, Int: %d, Wis: %d, Dex: %d, Con: %d, Cha: %d\r\n",
          victim.getStr(),
          victim.getAdd(),
          victim.getInt(),
          victim.getWis(),
          victim.getDex(),
          victim.getCon(),
          victim.getCha());
    }
  }

  /*
   * Cannot use this spell on an equipped object or it will mess up the
   * wielding character's hit/dam totals.
   */
  public static void spellEnchantWeapon(int level, CharData ch, CharData victim, ObjData obj) {
    int i;

    if (ch == null || obj == null) {
      return;
    }

    /* Either already enchanted or not a weapon. */
    if (obj.getType() != ItemType.WEAPON || obj.isExtraFlagged(ObjExtraFlag.MAGIC)) {
      return;
    }

    /* Make sure no other affections. */
    for (i = 0; i < MAX_OBJ_AFFECT; i++) {
      if (obj.getAffected(i).getLocation() != ApplyType.NONE) {
        return;
      }
    }

    obj.setExtraFlag(ObjExtraFlag.MAGIC);

    obj.getAffected(0).setLocation(ApplyType.HITROLL);
    obj.getAffected(0).setModifier(1 + (level >= 18 ? 1 : 0));

    obj.getAffected(1).setLocation(ApplyType.DAMROLL);
    obj.getAffected(1).setModifier(1 + (level >= 20 ? 1 : 0));

    if (ch.isGood()) {
      obj.setExtraFlag(ObjExtraFlag.ANTI_EVIL);
      act("$p glows blue.", false, ch, obj, null, TO_CHAR);
    } else if (ch.isEvil()) {
      obj.setExtraFlag(ObjExtraFlag.ANTI_GOOD);
      act("$p glows red.", false, ch, obj, null, TO_CHAR);
    } else {
      act("$p glows yellow.", false, ch, obj, null, TO_CHAR);
    }
  }

  public static void spellDetectPoison(int level, CharData ch, CharData victim, ObjData obj) {
    if (victim != null) {
      if (victim == ch) {
        if (victim.isAffectFlagged(AffectFlag.POISON)) {
          sendToChar(ch, "You can sense poison in your blood.\r\n");
        } else {
          sendToChar(ch, "You feel healthy.\r\n");
        }
      } else {
        if (victim.isAffectFlagged(AffectFlag.POISON)) {
          act("You sense that $E is poisoned.", false, ch, null, victim, TO_CHAR);
        } else {
          act("You sense that $E is healthy.", false, ch, null, victim, TO_CHAR);
        }
      }
    }

    if (obj != null) {
      switch (obj.getType()) {
        case DRINKCON:
        case FOUNTAIN:
        case FOOD:
          if (obj.getVal(3) != 0) {
            act("You sense that $p has been contaminated.", false, ch, obj, null, TO_CHAR);
          } else {
            act("You sense that $p is safe for consumption.", false, ch, obj, null, TO_CHAR);
          }
          break;
        default:
          sendToChar(ch, "You sense that it should not be consumed.\r\n");
      }
    }
  }
}
