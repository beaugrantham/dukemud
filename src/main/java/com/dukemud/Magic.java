// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): magic.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: magic.c                                       Part of CircleMUD *
// *  Usage: low-level functions for magic; spell template code              *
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
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Game.game;
import static com.dukemud.Spells.SPELL_ANIMATE_DEAD;
import static com.dukemud.Spells.SPELL_ARMOR;
import static com.dukemud.Spells.SPELL_BLESS;
import static com.dukemud.Spells.SPELL_BLINDNESS;
import static com.dukemud.Spells.SPELL_BURNING_HANDS;
import static com.dukemud.Spells.SPELL_CALL_LIGHTNING;
import static com.dukemud.Spells.SPELL_CHILL_TOUCH;
import static com.dukemud.Spells.SPELL_CLONE;
import static com.dukemud.Spells.SPELL_COLOR_SPRAY;
import static com.dukemud.Spells.SPELL_CREATE_FOOD;
import static com.dukemud.Spells.SPELL_CURE_BLIND;
import static com.dukemud.Spells.SPELL_CURE_CRITIC;
import static com.dukemud.Spells.SPELL_CURE_LIGHT;
import static com.dukemud.Spells.SPELL_CURSE;
import static com.dukemud.Spells.SPELL_DETECT_ALIGN;
import static com.dukemud.Spells.SPELL_DETECT_INVIS;
import static com.dukemud.Spells.SPELL_DETECT_MAGIC;
import static com.dukemud.Spells.SPELL_DISPEL_EVIL;
import static com.dukemud.Spells.SPELL_DISPEL_GOOD;
import static com.dukemud.Spells.SPELL_EARTHQUAKE;
import static com.dukemud.Spells.SPELL_ENERGY_DRAIN;
import static com.dukemud.Spells.SPELL_FIREBALL;
import static com.dukemud.Spells.SPELL_GROUP_ARMOR;
import static com.dukemud.Spells.SPELL_GROUP_HEAL;
import static com.dukemud.Spells.SPELL_GROUP_RECALL;
import static com.dukemud.Spells.SPELL_HARM;
import static com.dukemud.Spells.SPELL_HEAL;
import static com.dukemud.Spells.SPELL_INFRAVISION;
import static com.dukemud.Spells.SPELL_INVISIBLE;
import static com.dukemud.Spells.SPELL_LIGHTNING_BOLT;
import static com.dukemud.Spells.SPELL_MAGIC_MISSILE;
import static com.dukemud.Spells.SPELL_POISON;
import static com.dukemud.Spells.SPELL_PROT_FROM_EVIL;
import static com.dukemud.Spells.SPELL_REMOVE_CURSE;
import static com.dukemud.Spells.SPELL_REMOVE_POISON;
import static com.dukemud.Spells.SPELL_SANCTUARY;
import static com.dukemud.Spells.SPELL_SENSE_LIFE;
import static com.dukemud.Spells.SPELL_SHOCKING_GRASP;
import static com.dukemud.Spells.SPELL_SLEEP;
import static com.dukemud.Spells.SPELL_STRENGTH;
import static com.dukemud.Spells.SPELL_WATERWALK;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Utils.addFollower;
import static com.dukemud.Utils.dice;
import static com.dukemud.Utils.randNumber;

import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.FollowType;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.CharClass;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.Position;

/** Port of CircleMUD 3.1 magic.c: low-level functions for magic; spell template code. */
public final class Magic {
  private Magic() {}

  /*
   * Saving throws are now in class.c as of bpl13.
   * (Java: PlayerClass.saving_throws.)
   */

  /*
   * Negative apply_saving_throw[] values make saving throws better!
   * Then, so do negative modifiers.  Though people may be used to
   * the reverse of that. It's due to the code modifying the target
   * saving throw instead of the random number of the character as
   * in some other systems.
   */
  public static boolean magSavingthrow(CharData ch, int type, int modifier) {
    /* NPCs use warrior tables according to some book */
    CharClass classSav = CharClass.WARRIOR;
    int save;

    if (!ch.isNpc()) {
      classSav = ch.getCharClass();
    }

    save = PlayerClass.savingThrows(classSav, type, ch.getLevel());
    save += ch.getSave(type);
    save += modifier;

    /* Throwing a 0 is always a failure. */
    if (Math.max(1, save) < randNumber(0, 99)) {
      return true;
    }

    /* Oops, failed. Sorry. */
    return false;
  }

  /* affect_update: called from comm.c (causes spells to wear off) */
  public static void affectUpdate() {
    AffectedType af;
    AffectedType next;
    CharData i;

    for (i = game.characterList; i != null; i = i.getNext()) {
      for (af = i.getAffected(); af != null; af = next) {
        next = af.getNext();
        if (af.getDuration() >= 1) {
          af.setDuration(af.getDuration() - 1);
        } else if (af.getDuration() == -1) /* No action */ {
          af.setDuration(-1);
        } /* GODs only! unlimited */ else {
          if ((af.getType() > 0) && (af.getType() <= Spells.MAX_SPELLS)) {
            if (af.getNext() == null
                || (af.getNext().getType() != af.getType())
                || (af.getNext().getDuration() > 0)) {
              if (SpellParser.spellInfo[af.getType()].wearOffMsg != null) {
                sendToChar(i, "%s\r\n", SpellParser.spellInfo[af.getType()].wearOffMsg);
              }
            }
          }
          Handler.affectRemove(i, af);
        }
      }
    }
  }

  /*
   *  mag_materials:
   *  Checks for up to 3 vnums (spell reagents) in the player's inventory.
   *
   * No spells implemented in Circle use mag_materials, but you can use
   * it to implement your own spells which require ingredients (i.e., some
   * heal spell which requires a rare herb or some such.)
   */
  public static boolean magMaterials(
      CharData ch, int item0, int item1, int item2, int extract, int verbose) {
    ObjData tobj;
    ObjData obj0 = null;
    ObjData obj1 = null;
    ObjData obj2 = null;

    for (tobj = ch.getCarrying(); tobj != null; tobj = tobj.getNextContent()) {
      if ((item0 > 0) && (tobj.getVnum() == item0)) {
        obj0 = tobj;
        item0 = -1;
      } else if ((item1 > 0) && (tobj.getVnum() == item1)) {
        obj1 = tobj;
        item1 = -1;
      } else if ((item2 > 0) && (tobj.getVnum() == item2)) {
        obj2 = tobj;
        item2 = -1;
      }
    }
    if ((item0 > 0) || (item1 > 0) || (item2 > 0)) {
      if (verbose != 0) {
        switch (randNumber(0, 2)) {
          case 0:
            sendToChar(ch, "A wart sprouts on your nose.\r\n");
            break;
          case 1:
            sendToChar(ch, "Your hair falls out in clumps.\r\n");
            break;
          case 2:
            sendToChar(ch, "A huge corn develops on your big toe.\r\n");
            break;
          default:
            break;
        }
      }
      return false;
    }
    if (extract != 0) {
      if (item0 < 0) {
        Handler.extractObj(obj0);
      }
      if (item1 < 0) {
        Handler.extractObj(obj1);
      }
      if (item2 < 0) {
        Handler.extractObj(obj2);
      }
    }
    if (verbose != 0) {
      sendToChar(ch, "A puff of smoke rises from your pack.\r\n");
      act("A puff of smoke rises from $n's pack.", true, ch, null, null, TO_ROOM);
    }
    return true;
  }

  /*
   * Every spell that does damage comes through here.  This calculates the
   * amount of damage, adds in any modifiers, determines what the saves are,
   * tests for save and calls damage().
   *
   * -1 = dead, otherwise the amount of damage done.
   */
  public static int magDamage(int level, CharData ch, CharData victim, int spellnum, int savetype) {
    int dam = 0;

    if (victim == null || ch == null) {
      return 0;
    }

    switch (spellnum) {
      /* Mostly mages */
      case SPELL_MAGIC_MISSILE:
      case SPELL_CHILL_TOUCH: /* chill touch also has an affect */
        if (ch.isMagicUser()) {
          dam = dice(1, 8) + 1;
        } else {
          dam = dice(1, 6) + 1;
        }
        break;
      case SPELL_BURNING_HANDS:
        if (ch.isMagicUser()) {
          dam = dice(3, 8) + 3;
        } else {
          dam = dice(3, 6) + 3;
        }
        break;
      case SPELL_SHOCKING_GRASP:
        if (ch.isMagicUser()) {
          dam = dice(5, 8) + 5;
        } else {
          dam = dice(5, 6) + 5;
        }
        break;
      case SPELL_LIGHTNING_BOLT:
        if (ch.isMagicUser()) {
          dam = dice(7, 8) + 7;
        } else {
          dam = dice(7, 6) + 7;
        }
        break;
      case SPELL_COLOR_SPRAY:
        if (ch.isMagicUser()) {
          dam = dice(9, 8) + 9;
        } else {
          dam = dice(9, 6) + 9;
        }
        break;
      case SPELL_FIREBALL:
        if (ch.isMagicUser()) {
          dam = dice(11, 8) + 11;
        } else {
          dam = dice(11, 6) + 11;
        }
        break;

      /* Mostly clerics */
      case SPELL_DISPEL_EVIL:
        dam = dice(6, 8) + 6;
        if (ch.isEvil()) {
          victim = ch;
          dam = ch.getHit() - 1;
        } else if (victim.isGood()) {
          act("The gods protect $N.", false, ch, null, victim, TO_CHAR);
          return 0;
        }
        break;
      case SPELL_DISPEL_GOOD:
        dam = dice(6, 8) + 6;
        if (ch.isGood()) {
          victim = ch;
          dam = ch.getHit() - 1;
        } else if (victim.isEvil()) {
          act("The gods protect $N.", false, ch, null, victim, TO_CHAR);
          return 0;
        }
        break;

      case SPELL_CALL_LIGHTNING:
        dam = dice(7, 8) + 7;
        break;

      case SPELL_HARM:
        dam = dice(8, 8) + 8;
        break;

      case SPELL_ENERGY_DRAIN:
        if (victim.getLevel() <= 2) {
          dam = 100;
        } else {
          dam = dice(1, 10);
        }
        break;

      /* Area spells */
      case SPELL_EARTHQUAKE:
        dam = dice(2, 8) + level;
        break;
      default:
        break;
    } /* switch(spellnum) */

    /* divide damage by two if victim makes his saving throw */
    if (magSavingthrow(victim, savetype, 0)) {
      dam /= 2;
    }

    /* and finally, inflict the damage */
    return Fight.damage(ch, victim, dam, spellnum);
  }

  /*
   * Every spell that does an affect comes through here.  This determines
   * the effect, whether it is added or replacement, whether it is legal or
   * not, etc.
   *
   * affect_join(vict, aff, add_dur, avg_dur, add_mod, avg_mod)
   */

  public static final int MAX_SPELL_AFFECTS = 5; /* change if more needed */

  public static void magAffects(
      int level, CharData ch, CharData victim, int spellnum, int savetype) {
    AffectedType[] af = new AffectedType[MAX_SPELL_AFFECTS];
    boolean accumAffect = false;
    boolean accumDuration = false;
    String toVict = null;
    String toRoom = null;
    int i;

    if (victim == null || ch == null) {
      return;
    }

    for (i = 0; i < MAX_SPELL_AFFECTS; i++) {
      af[i] = new AffectedType();
      af[i].setType(spellnum);
      af[i].flags(Flags.none());
      af[i].setModifier(0);
      af[i].setLocation(ApplyType.NONE);
    }

    switch (spellnum) {
      case SPELL_CHILL_TOUCH:
        af[0].setLocation(ApplyType.STR);
        if (magSavingthrow(victim, savetype, 0)) {
          af[0].setDuration(1);
        } else {
          af[0].setDuration(4);
        }
        af[0].setModifier(-1);
        accumDuration = true;
        toVict = "You feel your strength wither!";
        break;

      case SPELL_ARMOR:
        af[0].setLocation(ApplyType.AC);
        af[0].setModifier(-20);
        af[0].setDuration(24);
        accumDuration = true;
        toVict = "You feel someone protecting you.";
        break;

      case SPELL_BLESS:
        af[0].setLocation(ApplyType.HITROLL);
        af[0].setModifier(2);
        af[0].setDuration(6);

        af[1].setLocation(ApplyType.SAVING_SPELL);
        af[1].setModifier(-1);
        af[1].setDuration(6);

        accumDuration = true;
        toVict = "You feel righteous.";
        break;

      case SPELL_BLINDNESS:
        if (victim.isMobFlagged(MobFlag.NOBLIND) || magSavingthrow(victim, savetype, 0)) {
          sendToChar(ch, "You fail.\r\n");
          return;
        }

        af[0].setLocation(ApplyType.HITROLL);
        af[0].setModifier(-4);
        af[0].setDuration(2);
        af[0].flags(Flags.of(AffectFlag.BLIND));

        af[1].setLocation(ApplyType.AC);
        af[1].setModifier(40);
        af[1].setDuration(2);
        af[1].flags(Flags.of(AffectFlag.BLIND));

        toRoom = "$n seems to be blinded!";
        toVict = "You have been blinded!";
        break;

      case SPELL_CURSE:
        if (magSavingthrow(victim, savetype, 0)) {
          sendToChar(ch, "%s", Config.NOEFFECT);
          return;
        }

        af[0].setLocation(ApplyType.HITROLL);
        af[0].setDuration(1 + (ch.getLevel() / 2));
        af[0].setModifier(-1);
        af[0].flags(Flags.of(AffectFlag.CURSE));

        af[1].setLocation(ApplyType.DAMROLL);
        af[1].setDuration(1 + (ch.getLevel() / 2));
        af[1].setModifier(-1);
        af[1].flags(Flags.of(AffectFlag.CURSE));

        accumDuration = true;
        accumAffect = true;
        toRoom = "$n briefly glows red!";
        toVict = "You feel very uncomfortable.";
        break;

      case SPELL_DETECT_ALIGN:
        af[0].setDuration(12 + level);
        af[0].flags(Flags.of(AffectFlag.DETECT_ALIGN));
        accumDuration = true;
        toVict = "Your eyes tingle.";
        break;

      case SPELL_DETECT_INVIS:
        af[0].setDuration(12 + level);
        af[0].flags(Flags.of(AffectFlag.DETECT_INVIS));
        accumDuration = true;
        toVict = "Your eyes tingle.";
        break;

      case SPELL_DETECT_MAGIC:
        af[0].setDuration(12 + level);
        af[0].flags(Flags.of(AffectFlag.DETECT_MAGIC));
        accumDuration = true;
        toVict = "Your eyes tingle.";
        break;

      case SPELL_INFRAVISION:
        af[0].setDuration(12 + level);
        af[0].flags(Flags.of(AffectFlag.INFRAVISION));
        accumDuration = true;
        toVict = "Your eyes glow red.";
        toRoom = "$n's eyes glow red.";
        break;

      case SPELL_INVISIBLE:
        /* C also defaults a null victim to ch here, but victim was checked at the top. */
        af[0].setDuration(12 + (ch.getLevel() / 4));
        af[0].setModifier(-40);
        af[0].setLocation(ApplyType.AC);
        af[0].flags(Flags.of(AffectFlag.INVISIBLE));
        accumDuration = true;
        toVict = "You vanish.";
        toRoom = "$n slowly fades out of existence.";
        break;

      case SPELL_POISON:
        if (magSavingthrow(victim, savetype, 0)) {
          sendToChar(ch, "%s", Config.NOEFFECT);
          return;
        }

        af[0].setLocation(ApplyType.STR);
        af[0].setDuration(ch.getLevel());
        af[0].setModifier(-2);
        af[0].flags(Flags.of(AffectFlag.POISON));
        toVict = "You feel very sick.";
        toRoom = "$n gets violently ill!";
        break;

      case SPELL_PROT_FROM_EVIL:
        af[0].setDuration(24);
        af[0].flags(Flags.of(AffectFlag.PROTECT_EVIL));
        accumDuration = true;
        toVict = "You feel invulnerable!";
        break;

      case SPELL_SANCTUARY:
        af[0].setDuration(4);
        af[0].flags(Flags.of(AffectFlag.SANCTUARY));

        accumDuration = true;
        toVict = "A white aura momentarily surrounds you.";
        toRoom = "$n is surrounded by a white aura.";
        break;

      case SPELL_SLEEP:
        if (!Config.pkAllowed && !ch.isNpc() && !victim.isNpc()) {
          return;
        }
        if (victim.isMobFlagged(MobFlag.NOSLEEP)) {
          return;
        }
        if (magSavingthrow(victim, savetype, 0)) {
          return;
        }

        af[0].setDuration(4 + (ch.getLevel() / 4));
        af[0].flags(Flags.of(AffectFlag.SLEEP));

        if (victim.getPos().isAbove(Position.SLEEPING)) {
          sendToChar(victim, "You feel very sleepy...  Zzzz......\r\n");
          act("$n goes to sleep.", true, victim, null, null, TO_ROOM);
          victim.setPos(Position.SLEEPING);
        }
        break;

      case SPELL_STRENGTH:
        if (victim.getAdd() == 100) {
          return;
        }

        af[0].setLocation(ApplyType.STR);
        af[0].setDuration((ch.getLevel() / 2) + 4);
        af[0].setModifier(1 + (level > 18 ? 1 : 0));
        accumDuration = true;
        accumAffect = true;
        toVict = "You feel stronger!";
        break;

      case SPELL_SENSE_LIFE:
        toVict = "Your feel your awareness improve.";
        af[0].setDuration(ch.getLevel());
        af[0].flags(Flags.of(AffectFlag.SENSE_LIFE));
        accumDuration = true;
        break;

      case SPELL_WATERWALK:
        af[0].setDuration(24);
        af[0].flags(Flags.of(AffectFlag.WATERWALK));
        accumDuration = true;
        toVict = "You feel webbing between your toes.";
        break;
      default:
        break;
    }

    /*
     * If this is a mob that has this affect set in its mob file, do not
     * perform the affect.  This prevents people from un-sancting mobs
     * by sancting them and waiting for it to fade, for example.
     */
    if (victim.isNpc() && !Handler.affectedBySpell(victim, spellnum)) {
      for (i = 0; i < MAX_SPELL_AFFECTS; i++) {
        if (victim.affectFlags().intersects(af[i].flags())) {
          sendToChar(ch, "%s", Config.NOEFFECT);
          return;
        }
      }
    }

    /*
     * If the victim is already affected by this spell, and the spell does
     * not have an accumulative effect, then fail the spell.
     */
    if (Handler.affectedBySpell(victim, spellnum) && !(accumDuration || accumAffect)) {
      sendToChar(ch, "%s", Config.NOEFFECT);
      return;
    }

    for (i = 0; i < MAX_SPELL_AFFECTS; i++) {
      if (!af[i].flags().isEmpty() || (af[i].getLocation() != ApplyType.NONE)) {
        Handler.affectJoin(victim, af[i], accumDuration, false, accumAffect, false);
      }
    }

    if (toVict != null) {
      act(toVict, false, victim, null, ch, TO_CHAR);
    }
    if (toRoom != null) {
      act(toRoom, true, victim, null, ch, TO_ROOM);
    }
  }

  /*
   * This function is used to provide services to mag_groups.  This function
   * is the one you should change to add new group spells.
   */
  public static void performMagGroups(
      int level, CharData ch, CharData tch, int spellnum, int savetype) {
    switch (spellnum) {
      case SPELL_GROUP_HEAL:
        magPoints(level, ch, tch, SPELL_HEAL, savetype);
        break;
      case SPELL_GROUP_ARMOR:
        magAffects(level, ch, tch, SPELL_ARMOR, savetype);
        break;
      case SPELL_GROUP_RECALL:
        SpellFns.spellRecall(level, ch, tch, null);
        break;
      default:
        break;
    }
  }

  /*
   * Every spell that affects the group should run through here
   * perform_mag_groups contains the switch statement to send us to the right
   * magic.
   *
   * group spells affect everyone grouped with the caster who is in the room,
   * caster last.
   *
   * To add new group spells, you shouldn't have to change anything in
   * mag_groups -- just add a new case to perform_mag_groups.
   */
  public static void magGroups(int level, CharData ch, int spellnum, int savetype) {
    CharData tch;
    CharData k;
    FollowType f;
    FollowType fNext;

    if (ch == null) {
      return;
    }

    if (!ch.isAffectFlagged(AffectFlag.GROUP)) {
      return;
    }
    if (ch.getMaster() != null) {
      k = ch.getMaster();
    } else {
      k = ch;
    }
    for (f = k.getFollowers(); f != null; f = fNext) {
      fNext = f.getNext();
      tch = f.getFollower();
      if (tch.getInRoom() != ch.getInRoom()) {
        continue;
      }
      if (!tch.isAffectFlagged(AffectFlag.GROUP)) {
        continue;
      }
      if (ch == tch) {
        continue;
      }
      performMagGroups(level, ch, tch, spellnum, savetype);
    }

    if ((k != ch) && k.isAffectFlagged(AffectFlag.GROUP)) {
      performMagGroups(level, ch, k, spellnum, savetype);
    }
    performMagGroups(level, ch, ch, spellnum, savetype);
  }

  /*
   * mass spells affect every creature in the room except the caster.
   *
   * No spells of this class currently implemented.
   */
  public static void magMasses(int level, CharData ch, int spellnum, int savetype) {
    CharData tch;
    CharData tchNext;

    for (tch = game.world[ch.getInRoom()].getPeople(); tch != null; tch = tchNext) {
      tchNext = tch.getNextInRoom();
      if (tch == ch) {
        continue;
      }

      switch (spellnum) {
        default:
          break;
      }
    }
  }

  /*
   * Every spell that affects an area (room) runs through here.  These are
   * generally offensive spells.  This calls mag_damage to do the actual
   * damage -- all spells listed here must also have a case in mag_damage()
   * in order for them to work.
   *
   *  area spells have limited targets within the room.
   */
  public static void magAreas(int level, CharData ch, int spellnum, int savetype) {
    CharData tch;
    CharData nextTch;
    String toChar = null;
    String toRoom = null;

    if (ch == null) {
      return;
    }

    /*
     * to add spells to this fn, just add the message here plus an entry
     * in mag_damage for the damaging part of the spell.
     */
    switch (spellnum) {
      case SPELL_EARTHQUAKE:
        toChar = "You gesture and the earth begins to shake all around you!";
        toRoom = "$n gracefully gestures and the earth begins to shake violently!";
        break;
      default:
        break;
    }

    if (toChar != null) {
      act(toChar, false, ch, null, null, TO_CHAR);
    }
    if (toRoom != null) {
      act(toRoom, false, ch, null, null, TO_ROOM);
    }

    for (tch = game.world[ch.getInRoom()].getPeople(); tch != null; tch = nextTch) {
      nextTch = tch.getNextInRoom();

      /*
       * The skips: 1: the caster
       *            2: immortals
       *            3: if no pk on this mud, skips over all players
       *            4: pets (charmed NPCs)
       */

      if (tch == ch) {
        continue;
      }
      if (!tch.isNpc() && tch.getLevel() >= LVL_IMMORT) {
        continue;
      }
      if (!Config.pkAllowed && !ch.isNpc() && !tch.isNpc()) {
        continue;
      }
      if (!ch.isNpc() && tch.isNpc() && tch.isAffectFlagged(AffectFlag.CHARM)) {
        continue;
      }

      /* Doesn't matter if they die here so we don't check. -gg 6/24/98 */
      magDamage(level, ch, tch, spellnum, 1);
    }
  }

  /*
   *  Every spell which summons/gates/conjours a mob comes through here.
   *
   *  None of these spells are currently implemented in CircleMUD; these
   *  were taken as examples from the JediMUD code.  Summons can be used
   *  for spells like clone, ariel servant, etc.
   *
   * 10/15/97 (gg) - Implemented Animate Dead and Clone.
   */

  /*
   * These use act(), don't put the \r\n.
   *
   * Note: the C array is missing a comma after the "disappears in a thick
   * black cloud!" entry, so that string and the next one are one element.
   * That is relied on by the indexes below (10 and 11); kept as is.
   */
  public static final String[] magSummonMsgs = {
    "\r\n",
    "$n makes a strange magical gesture; you feel a strong breeze!",
    "$n animates a corpse!",
    "$N appears from a cloud of thick blue smoke!",
    "$N appears from a cloud of thick green smoke!",
    "$N appears from a cloud of thick red smoke!",
    "$N disappears in a thick black cloud!"
        + "As $n makes a strange magical gesture, you feel a strong breeze.",
    "As $n makes a strange magical gesture, you feel a searing heat.",
    "As $n makes a strange magical gesture, you feel a sudden chill.",
    "As $n makes a strange magical gesture, you feel the dust swirl.",
    "$n magically divides!",
    "$n animates a corpse!"
  };

  /*
   * Keep the \r\n because these use send_to_char.
   */
  public static final String[] magSummonFailMsgs = {
    "\r\n",
    "There are no such creatures.\r\n",
    "Uh oh...\r\n",
    "Oh dear.\r\n",
    "Gosh durnit!\r\n",
    "The elements resist!\r\n",
    "You failed.\r\n",
    "There is no corpse!\r\n"
  };

  /* These mobiles do not exist. */
  public static final int MOB_MONSUM_I = 130;
  public static final int MOB_MONSUM_II = 140;
  public static final int MOB_MONSUM_III = 150;
  public static final int MOB_GATE_I = 160;
  public static final int MOB_GATE_II = 170;
  public static final int MOB_GATE_III = 180;

  /* Defined mobiles. */
  public static final int MOB_ELEMENTAL_BASE = 20; /* Only one for now. */
  public static final int MOB_CLONE = 10;
  public static final int MOB_ZOMBIE = 11;
  public static final int MOB_AERIALSERVANT = 19;

  public static void magSummons(int level, CharData ch, ObjData obj, int spellnum, int savetype) {
    CharData mob = null;
    ObjData tobj;
    ObjData nextObj;
    int pfail = 0;
    int msg = 0;
    int fmsg = 0;
    int num = 1;
    int i;
    boolean handleCorpse = false;
    int mobNum;

    if (ch == null) {
      return;
    }

    switch (spellnum) {
      case SPELL_CLONE:
        msg = 10;
        fmsg = randNumber(2, 6); /* Random fail message. */
        mobNum = MOB_CLONE;
        pfail = 50; /* 50% failure, should be based on something later. */
        break;

      case SPELL_ANIMATE_DEAD:
        if (obj == null || !obj.isCorpse()) {
          act(magSummonFailMsgs[7], false, ch, null, null, TO_CHAR);
          return;
        }
        handleCorpse = true;
        msg = 11;
        fmsg = randNumber(2, 6); /* Random fail message. */
        mobNum = MOB_ZOMBIE;
        pfail = 10; /* 10% failure, should vary in the future. */
        break;

      default:
        return;
    }

    if (ch.isAffectFlagged(AffectFlag.CHARM)) {
      sendToChar(ch, "You are too giddy to have any followers!\r\n");
      return;
    }
    if (randNumber(0, 101) < pfail) {
      sendToChar(ch, "%s", magSummonFailMsgs[fmsg]);
      return;
    }
    for (i = 0; i < num; i++) {
      if ((mob = Db.readMobile(mobNum, Db.VIRTUAL)) == null) {
        sendToChar(ch, "You don't quite remember how to make that creature.\r\n");
        return;
      }
      Handler.charToRoom(mob, ch.getInRoom());
      mob.setCarryWeight(0);
      mob.setCarryItems(0);
      mob.setAffectFlag(AffectFlag.CHARM);
      if (spellnum == SPELL_CLONE) {
        /* Don't mess up the prototype; use new string copies. */
        mob.setPcName(ch.getName());
        mob.getPlayer().setShortDescr(ch.getName());
      }
      act(magSummonMsgs[msg], false, ch, null, mob, TO_ROOM);
      addFollower(mob, ch);
    }
    if (handleCorpse) {
      for (tobj = obj.getContains(); tobj != null; tobj = nextObj) {
        nextObj = tobj.getNextContent();
        Handler.objFromObj(tobj);
        Handler.objToChar(tobj, mob);
      }
      Handler.extractObj(obj);
    }
  }

  public static void magPoints(
      int level, CharData ch, CharData victim, int spellnum, int savetype) {
    int healing = 0;
    int move = 0;

    if (victim == null) {
      return;
    }

    switch (spellnum) {
      case SPELL_CURE_LIGHT:
        healing = dice(1, 8) + 1 + (level / 4);
        sendToChar(victim, "You feel better.\r\n");
        break;
      case SPELL_CURE_CRITIC:
        healing = dice(3, 8) + 3 + (level / 4);
        sendToChar(victim, "You feel a lot better!\r\n");
        break;
      case SPELL_HEAL:
        healing = 100 + dice(3, 8);
        sendToChar(victim, "A warm feeling floods your body.\r\n");
        break;
      default:
        break;
    }
    victim.setHit(Math.min(victim.getMaxHit(), victim.getHit() + healing));
    victim.setMove(Math.min(victim.getMaxMove(), victim.getMove() + move));
    Fight.updatePos(victim);
  }

  public static void magUnaffects(int level, CharData ch, CharData victim, int spellnum, int type) {
    int spell = 0;
    boolean msgNotAffected = true;
    String toVict = null;
    String toRoom = null;

    if (victim == null) {
      return;
    }

    switch (spellnum) {
      case SPELL_HEAL:
        /*
         * Heal also restores health, so don't give the "no effect" message
         * if the target isn't afflicted by the 'blindness' spell.
         */
        msgNotAffected = false;
      /* fall-through */
      case SPELL_CURE_BLIND:
        spell = SPELL_BLINDNESS;
        toVict = "Your vision returns!";
        toRoom = "There's a momentary gleam in $n's eyes.";
        break;
      case SPELL_REMOVE_POISON:
        spell = SPELL_POISON;
        toVict = "A warm feeling runs through your body!";
        toRoom = "$n looks better.";
        break;
      case SPELL_REMOVE_CURSE:
        spell = SPELL_CURSE;
        toVict = "You don't feel so unlucky.";
        break;
      default:
        Utils.log("SYSERR: unknown spellnum %d passed to mag_unaffects.", spellnum);
        return;
    }

    if (!Handler.affectedBySpell(victim, spell)) {
      if (msgNotAffected) {
        sendToChar(ch, "%s", Config.NOEFFECT);
      }
      return;
    }

    Handler.affectFromChar(victim, spell);
    if (toVict != null) {
      act(toVict, false, victim, null, ch, TO_CHAR);
    }
    if (toRoom != null) {
      act(toRoom, true, victim, null, ch, TO_ROOM);
    }
  }

  public static void magAlterObjs(int level, CharData ch, ObjData obj, int spellnum, int savetype) {
    String toChar = null;

    if (obj == null) {
      return;
    }

    switch (spellnum) {
      case SPELL_BLESS:
        if (!obj.isExtraFlagged(ObjExtraFlag.BLESS) && (obj.getWeight() <= 5 * ch.getLevel())) {
          obj.setExtraFlag(ObjExtraFlag.BLESS);
          toChar = "$p glows briefly.";
        }
        break;
      case SPELL_CURSE:
        if (!obj.isExtraFlagged(ObjExtraFlag.NODROP)) {
          obj.setExtraFlag(ObjExtraFlag.NODROP);
          if (obj.getType() == ItemType.WEAPON) {
            obj.setVal(2, obj.getVal(2) - 1);
          }
          toChar = "$p briefly glows red.";
        }
        break;
      case SPELL_INVISIBLE:
        if (!obj.isExtraFlagged(ObjExtraFlag.NOINVIS, ObjExtraFlag.INVISIBLE)) {
          obj.setExtraFlag(ObjExtraFlag.INVISIBLE);
          toChar = "$p vanishes.";
        }
        break;
      case SPELL_POISON:
        if (((obj.getType() == ItemType.DRINKCON)
                || (obj.getType() == ItemType.FOUNTAIN)
                || (obj.getType() == ItemType.FOOD))
            && obj.getVal(3) == 0) {
          obj.setVal(3, 1);
          toChar = "$p steams briefly.";
        }
        break;
      case SPELL_REMOVE_CURSE:
        if (obj.isExtraFlagged(ObjExtraFlag.NODROP)) {
          obj.removeExtraFlag(ObjExtraFlag.NODROP);
          if (obj.getType() == ItemType.WEAPON) {
            obj.setVal(2, obj.getVal(2) + 1);
          }
          toChar = "$p briefly glows blue.";
        }
        break;
      case SPELL_REMOVE_POISON:
        if (((obj.getType() == ItemType.DRINKCON)
                || (obj.getType() == ItemType.FOUNTAIN)
                || (obj.getType() == ItemType.FOOD))
            && obj.getVal(3) != 0) {
          obj.setVal(3, 0);
          toChar = "$p steams briefly.";
        }
        break;
      default:
        break;
    }

    if (toChar == null) {
      sendToChar(ch, "%s", Config.NOEFFECT);
    } else {
      act(toChar, true, ch, obj, null, TO_CHAR);
    }

    /* C also has a to_room message here, but no spell ever sets one. */
    if (toChar != null) {
      act(toChar, true, ch, obj, null, TO_ROOM);
    }
  }

  public static void magCreations(int level, CharData ch, int spellnum) {
    ObjData tobj;
    int z;

    if (ch == null) {
      return;
    }
    /* level = MAX(MIN(level, LVL_IMPL), 1); - Hm, not used. */

    switch (spellnum) {
      case SPELL_CREATE_FOOD:
        z = 10;
        break;
      default:
        sendToChar(ch, "Spell unimplemented, it would seem.\r\n");
        return;
    }

    if ((tobj = Db.readObject(z, Db.VIRTUAL)) == null) {
      sendToChar(ch, "I seem to have goofed.\r\n");
      Utils.log("SYSERR: spell_creations, spell %d, obj %d: obj not found", spellnum, z);
      return;
    }
    Handler.objToChar(tobj, ch);
    act("$n creates $p.", false, ch, tobj, null, TO_ROOM);
    act("You create $p.", false, ch, tobj, null, TO_CHAR);
  }
}
