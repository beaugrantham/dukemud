// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): class.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: class.c                                       Part of CircleMUD *
// *  Usage: Source file for class-specific code                             *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Spells.SAVING_BREATH;
import static com.dukemud.Spells.SAVING_PARA;
import static com.dukemud.Spells.SAVING_PETRI;
import static com.dukemud.Spells.SAVING_ROD;
import static com.dukemud.Spells.SAVING_SPELL;
import static com.dukemud.Spells.SKILL_BACKSTAB;
import static com.dukemud.Spells.SKILL_BASH;
import static com.dukemud.Spells.SKILL_HIDE;
import static com.dukemud.Spells.SKILL_KICK;
import static com.dukemud.Spells.SKILL_PICK_LOCK;
import static com.dukemud.Spells.SKILL_RESCUE;
import static com.dukemud.Spells.SKILL_SNEAK;
import static com.dukemud.Spells.SKILL_STEAL;
import static com.dukemud.Spells.SKILL_TRACK;
import static com.dukemud.Spells.SPELL_ARMOR;
import static com.dukemud.Spells.SPELL_BLESS;
import static com.dukemud.Spells.SPELL_BLINDNESS;
import static com.dukemud.Spells.SPELL_BURNING_HANDS;
import static com.dukemud.Spells.SPELL_CALL_LIGHTNING;
import static com.dukemud.Spells.SPELL_CHARM;
import static com.dukemud.Spells.SPELL_CHILL_TOUCH;
import static com.dukemud.Spells.SPELL_CLONE;
import static com.dukemud.Spells.SPELL_COLOR_SPRAY;
import static com.dukemud.Spells.SPELL_CONTROL_WEATHER;
import static com.dukemud.Spells.SPELL_CREATE_FOOD;
import static com.dukemud.Spells.SPELL_CREATE_WATER;
import static com.dukemud.Spells.SPELL_CURE_BLIND;
import static com.dukemud.Spells.SPELL_CURE_CRITIC;
import static com.dukemud.Spells.SPELL_CURE_LIGHT;
import static com.dukemud.Spells.SPELL_CURSE;
import static com.dukemud.Spells.SPELL_DETECT_ALIGN;
import static com.dukemud.Spells.SPELL_DETECT_INVIS;
import static com.dukemud.Spells.SPELL_DETECT_MAGIC;
import static com.dukemud.Spells.SPELL_DETECT_POISON;
import static com.dukemud.Spells.SPELL_DISPEL_EVIL;
import static com.dukemud.Spells.SPELL_DISPEL_GOOD;
import static com.dukemud.Spells.SPELL_EARTHQUAKE;
import static com.dukemud.Spells.SPELL_ENCHANT_WEAPON;
import static com.dukemud.Spells.SPELL_ENERGY_DRAIN;
import static com.dukemud.Spells.SPELL_FIREBALL;
import static com.dukemud.Spells.SPELL_GROUP_ARMOR;
import static com.dukemud.Spells.SPELL_GROUP_HEAL;
import static com.dukemud.Spells.SPELL_HARM;
import static com.dukemud.Spells.SPELL_HEAL;
import static com.dukemud.Spells.SPELL_INFRAVISION;
import static com.dukemud.Spells.SPELL_INVISIBLE;
import static com.dukemud.Spells.SPELL_LIGHTNING_BOLT;
import static com.dukemud.Spells.SPELL_LOCATE_OBJECT;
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
import static com.dukemud.Spells.SPELL_SUMMON;
import static com.dukemud.Spells.SPELL_WORD_OF_RECALL;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;

import com.dukemud.act.ActWizard;
import com.dukemud.model.CharData;
import com.dukemud.model.GuildInfoType;
import com.dukemud.model.ObjData;
import com.dukemud.type.CharClass;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.PrefFlag;

/**
 * Port of CircleMUD 3.1 class.c (Java: PlayerClass, since a class named Class would clash with
 * java.lang.Class).
 */
public final class PlayerClass {
  private PlayerClass() {}

  /* Names first */

  public static final String[] pcClassTypes = {"Magic User", "Cleric", "Thief", "Warrior", "\n"};

  public static final String[] classAbbrevs = {"Mu", "Cl", "Th", "Wa", "\n"};

  /*
   * invalid_class is used by handler.c to determine if a piece of equipment is
   * usable by a particular class, based on the ITEM_ANTI_{class} bitvectors.
   */
  public static boolean invalidClass(CharData ch, ObjData obj) {
    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_MAGIC_USER) && ch.isMagicUser()) {
      return true;
    }

    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_CLERIC) && ch.isCleric()) {
      return true;
    }

    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_WARRIOR) && ch.isWarrior()) {
      return true;
    }

    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_THIEF) && ch.isThief()) {
      return true;
    }

    return false;
  }

  public static String titleMale(CharClass chclass, int level) {
    if (level <= 0 || level > LVL_IMPL) {
      return "the Man";
    }
    if (level == LVL_IMPL) {
      return "the Implementor";
    }

    switch (chclass) {
      case MAGIC_USER:
        switch (level) {
          case 1:
            return "the Apprentice of Magic";
          case 2:
            return "the Spell Student";
          case 3:
            return "the Scholar of Magic";
          case 4:
            return "the Delver in Spells";
          case 5:
            return "the Medium of Magic";
          case 6:
            return "the Scribe of Magic";
          case 7:
            return "the Seer";
          case 8:
            return "the Sage";
          case 9:
            return "the Illusionist";
          case 10:
            return "the Abjurer";
          case 11:
            return "the Invoker";
          case 12:
            return "the Enchanter";
          case 13:
            return "the Conjurer";
          case 14:
            return "the Magician";
          case 15:
            return "the Creator";
          case 16:
            return "the Savant";
          case 17:
            return "the Magus";
          case 18:
            return "the Wizard";
          case 19:
            return "the Warlock";
          case 20:
            return "the Sorcerer";
          case 21:
            return "the Necromancer";
          case 22:
            return "the Thaumaturge";
          case 23:
            return "the Student of the Occult";
          case 24:
            return "the Disciple of the Uncanny";
          case 25:
            return "the Minor Elemental";
          case 26:
            return "the Greater Elemental";
          case 27:
            return "the Crafter of Magics";
          case 28:
            return "the Shaman";
          case 29:
            return "the Keeper of Talismans";
          case 30:
            return "the Archmage";
          case LVL_IMMORT:
            return "the Immortal Warlock";
          case LVL_GOD:
            return "the Avatar of Magic";
          case LVL_GRGOD:
            return "the God of Magic";
          default:
            return "the Mage";
        }

      case CLERIC:
        switch (level) {
          case 1:
            return "the Believer";
          case 2:
            return "the Attendant";
          case 3:
            return "the Acolyte";
          case 4:
            return "the Novice";
          case 5:
            return "the Missionary";
          case 6:
            return "the Adept";
          case 7:
            return "the Deacon";
          case 8:
            return "the Vicar";
          case 9:
            return "the Priest";
          case 10:
            return "the Minister";
          case 11:
            return "the Canon";
          case 12:
            return "the Levite";
          case 13:
            return "the Curate";
          case 14:
            return "the Monk";
          case 15:
            return "the Healer";
          case 16:
            return "the Chaplain";
          case 17:
            return "the Expositor";
          case 18:
            return "the Bishop";
          case 19:
            return "the Arch Bishop";
          case 20:
            return "the Patriarch";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Cardinal";
          case LVL_GOD:
            return "the Inquisitor";
          case LVL_GRGOD:
            return "the God of good and evil";
          default:
            return "the Cleric";
        }

      case THIEF:
        switch (level) {
          case 1:
            return "the Pilferer";
          case 2:
            return "the Footpad";
          case 3:
            return "the Filcher";
          case 4:
            return "the Pick-Pocket";
          case 5:
            return "the Sneak";
          case 6:
            return "the Pincher";
          case 7:
            return "the Cut-Purse";
          case 8:
            return "the Snatcher";
          case 9:
            return "the Sharper";
          case 10:
            return "the Rogue";
          case 11:
            return "the Robber";
          case 12:
            return "the Magsman";
          case 13:
            return "the Highwayman";
          case 14:
            return "the Burglar";
          case 15:
            return "the Thief";
          case 16:
            return "the Knifer";
          case 17:
            return "the Quick-Blade";
          case 18:
            return "the Killer";
          case 19:
            return "the Brigand";
          case 20:
            return "the Cut-Throat";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Assasin";
          case LVL_GOD:
            return "the Demi God of thieves";
          case LVL_GRGOD:
            return "the God of thieves and tradesmen";
          default:
            return "the Thief";
        }

      case WARRIOR:
        switch (level) {
          case 1:
            return "the Swordpupil";
          case 2:
            return "the Recruit";
          case 3:
            return "the Sentry";
          case 4:
            return "the Fighter";
          case 5:
            return "the Soldier";
          case 6:
            return "the Warrior";
          case 7:
            return "the Veteran";
          case 8:
            return "the Swordsman";
          case 9:
            return "the Fencer";
          case 10:
            return "the Combatant";
          case 11:
            return "the Hero";
          case 12:
            return "the Myrmidon";
          case 13:
            return "the Swashbuckler";
          case 14:
            return "the Mercenary";
          case 15:
            return "the Swordmaster";
          case 16:
            return "the Lieutenant";
          case 17:
            return "the Champion";
          case 18:
            return "the Dragoon";
          case 19:
            return "the Cavalier";
          case 20:
            return "the Knight";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Warlord";
          case LVL_GOD:
            return "the Extirpator";
          case LVL_GRGOD:
            return "the God of war";
          default:
            return "the Warrior";
        }
      default:
        break;
    }

    /* Default title for classes which do not have titles defined */
    return "the Classless";
  }

  /*
   * Default titles of female characters.
   */
  public static String titleFemale(CharClass chclass, int level) {
    if (level <= 0 || level > LVL_IMPL) {
      return "the Woman";
    }
    if (level == LVL_IMPL) {
      return "the Implementress";
    }

    switch (chclass) {
      case MAGIC_USER:
        switch (level) {
          case 1:
            return "the Apprentice of Magic";
          case 2:
            return "the Spell Student";
          case 3:
            return "the Scholar of Magic";
          case 4:
            return "the Delveress in Spells";
          case 5:
            return "the Medium of Magic";
          case 6:
            return "the Scribess of Magic";
          case 7:
            return "the Seeress";
          case 8:
            return "the Sage";
          case 9:
            return "the Illusionist";
          case 10:
            return "the Abjuress";
          case 11:
            return "the Invoker";
          case 12:
            return "the Enchantress";
          case 13:
            return "the Conjuress";
          case 14:
            return "the Witch";
          case 15:
            return "the Creator";
          case 16:
            return "the Savant";
          case 17:
            return "the Craftess";
          case 18:
            return "the Wizard";
          case 19:
            return "the War Witch";
          case 20:
            return "the Sorceress";
          case 21:
            return "the Necromancress";
          case 22:
            return "the Thaumaturgess";
          case 23:
            return "the Student of the Occult";
          case 24:
            return "the Disciple of the Uncanny";
          case 25:
            return "the Minor Elementress";
          case 26:
            return "the Greater Elementress";
          case 27:
            return "the Crafter of Magics";
          case 28:
            return "Shaman";
          case 29:
            return "the Keeper of Talismans";
          case 30:
            return "Archwitch";
          case LVL_IMMORT:
            return "the Immortal Enchantress";
          case LVL_GOD:
            return "the Empress of Magic";
          case LVL_GRGOD:
            return "the Goddess of Magic";
          default:
            return "the Witch";
        }

      case CLERIC:
        switch (level) {
          case 1:
            return "the Believer";
          case 2:
            return "the Attendant";
          case 3:
            return "the Acolyte";
          case 4:
            return "the Novice";
          case 5:
            return "the Missionary";
          case 6:
            return "the Adept";
          case 7:
            return "the Deaconess";
          case 8:
            return "the Vicaress";
          case 9:
            return "the Priestess";
          case 10:
            return "the Lady Minister";
          case 11:
            return "the Canon";
          case 12:
            return "the Levitess";
          case 13:
            return "the Curess";
          case 14:
            return "the Nunne";
          case 15:
            return "the Healess";
          case 16:
            return "the Chaplain";
          case 17:
            return "the Expositress";
          case 18:
            return "the Bishop";
          case 19:
            return "the Arch Lady of the Church";
          case 20:
            return "the Matriarch";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Priestess";
          case LVL_GOD:
            return "the Inquisitress";
          case LVL_GRGOD:
            return "the Goddess of good and evil";
          default:
            return "the Cleric";
        }

      case THIEF:
        switch (level) {
          case 1:
            return "the Pilferess";
          case 2:
            return "the Footpad";
          case 3:
            return "the Filcheress";
          case 4:
            return "the Pick-Pocket";
          case 5:
            return "the Sneak";
          case 6:
            return "the Pincheress";
          case 7:
            return "the Cut-Purse";
          case 8:
            return "the Snatcheress";
          case 9:
            return "the Sharpress";
          case 10:
            return "the Rogue";
          case 11:
            return "the Robber";
          case 12:
            return "the Magswoman";
          case 13:
            return "the Highwaywoman";
          case 14:
            return "the Burglaress";
          case 15:
            return "the Thief";
          case 16:
            return "the Knifer";
          case 17:
            return "the Quick-Blade";
          case 18:
            return "the Murderess";
          case 19:
            return "the Brigand";
          case 20:
            return "the Cut-Throat";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Assasin";
          case LVL_GOD:
            return "the Demi Goddess of thieves";
          case LVL_GRGOD:
            return "the Goddess of thieves and tradesmen";
          default:
            return "the Thief";
        }

      case WARRIOR:
        switch (level) {
          case 1:
            return "the Swordpupil";
          case 2:
            return "the Recruit";
          case 3:
            return "the Sentress";
          case 4:
            return "the Fighter";
          case 5:
            return "the Soldier";
          case 6:
            return "the Warrior";
          case 7:
            return "the Veteran";
          case 8:
            return "the Swordswoman";
          case 9:
            return "the Fenceress";
          case 10:
            return "the Combatess";
          case 11:
            return "the Heroine";
          case 12:
            return "the Myrmidon";
          case 13:
            return "the Swashbuckleress";
          case 14:
            return "the Mercenaress";
          case 15:
            return "the Swordmistress";
          case 16:
            return "the Lieutenant";
          case 17:
            return "the Lady Champion";
          case 18:
            return "the Lady Dragoon";
          case 19:
            return "the Cavalier";
          case 20:
            return "the Lady Knight";
          /* no one ever thought up these titles 21-30 */
          case LVL_IMMORT:
            return "the Immortal Lady of War";
          case LVL_GOD:
            return "the Queen of Destruction";
          case LVL_GRGOD:
            return "the Goddess of war";
          default:
            return "the Warrior";
        }
      default:
        break;
    }

    /* Default title for classes which do not have titles defined */
    return "the Classless";
  }

  /* The menu for choosing a class in interpreter.c: */
  public static final String classMenu =
      "\r\n"
          + "Select a class:\r\n"
          + "  [C]leric\r\n"
          + "  [T]hief\r\n"
          + "  [W]arrior\r\n"
          + "  [M]agic-user\r\n";

  /*
   * The code to interpret a class letter -- used in interpreter.c when a
   * new character is selecting a class and by 'set class' in act.wizard.c.
   */
  public static CharClass parseClass(char arg) {
    arg = Utils.LOWER(arg);

    switch (arg) {
      case 'm':
        return CharClass.MAGIC_USER;
      case 'c':
        return CharClass.CLERIC;
      case 'w':
        return CharClass.WARRIOR;
      case 't':
        return CharClass.THIEF;
      default:
        return CharClass.UNDEFINED;
    }
  }

  /*
   * Roll the 6 stats for a character... each stat is made of the sum of
   * the best 3 out of 4 rolls of a 6-sided die.  Each class then decides
   * which priority will be given for the best to worst stats.
   */
  public static void rollRealAbils(CharData ch) {
    int i;
    int j;
    int k;
    int temp;
    int[] table = new int[6]; /* ubyte */
    int[] rolls = new int[4]; /* ubyte */

    for (i = 0; i < 6; i++) {
      table[i] = 0;
    }

    for (i = 0; i < 6; i++) {

      for (j = 0; j < 4; j++) {
        rolls[j] = Utils.randNumber(1, 6);
      }

      temp =
          rolls[0]
              + rolls[1]
              + rolls[2]
              + rolls[3]
              - Math.min(rolls[0], Math.min(rolls[1], Math.min(rolls[2], rolls[3])));

      for (k = 0; k < 6; k++) {
        if (table[k] < temp) {
          temp ^= table[k];
          table[k] ^= temp;
          temp ^= table[k];
        }
      }
    }

    ch.getRealAbils().setStrAdd(0);

    switch (ch.getCharClass()) {
      case MAGIC_USER:
        ch.getRealAbils().setIntel(table[0]);
        ch.getRealAbils().setWis(table[1]);
        ch.getRealAbils().setDex(table[2]);
        ch.getRealAbils().setStr(table[3]);
        ch.getRealAbils().setCon(table[4]);
        ch.getRealAbils().setCha(table[5]);
        break;
      case CLERIC:
        ch.getRealAbils().setWis(table[0]);
        ch.getRealAbils().setIntel(table[1]);
        ch.getRealAbils().setStr(table[2]);
        ch.getRealAbils().setDex(table[3]);
        ch.getRealAbils().setCon(table[4]);
        ch.getRealAbils().setCha(table[5]);
        break;
      case THIEF:
        ch.getRealAbils().setDex(table[0]);
        ch.getRealAbils().setStr(table[1]);
        ch.getRealAbils().setCon(table[2]);
        ch.getRealAbils().setIntel(table[3]);
        ch.getRealAbils().setWis(table[4]);
        ch.getRealAbils().setCha(table[5]);
        break;
      case WARRIOR:
        ch.getRealAbils().setStr(table[0]);
        ch.getRealAbils().setDex(table[1]);
        ch.getRealAbils().setCon(table[2]);
        ch.getRealAbils().setWis(table[3]);
        ch.getRealAbils().setIntel(table[4]);
        ch.getRealAbils().setCha(table[5]);
        if (ch.getRealAbils().getStr() == 18) {
          ch.getRealAbils().setStrAdd(Utils.randNumber(0, 100));
        }
        break;
      default:
        break;
    }
    ch.setAffAbils(Db.copyAbils(ch.getRealAbils())); /* C struct copy */
  }

  /* Some initializations for characters, including initial skills */
  public static void doStart(CharData ch) {
    ch.setLevel(1);
    ch.setExp(1);

    Limits.setTitle(ch, null);
    rollRealAbils(ch);

    ch.setMaxHit(10);
    ch.setMaxMana(100);
    ch.setMaxMove(82);

    switch (ch.getCharClass()) {
      case MAGIC_USER:
        break;

      case CLERIC:
        break;

      case THIEF:
        ch.setSkill(Spells.SKILL_SNEAK, 10);
        ch.setSkill(Spells.SKILL_HIDE, 5);
        ch.setSkill(Spells.SKILL_STEAL, 15);
        ch.setSkill(Spells.SKILL_BACKSTAB, 10);
        ch.setSkill(Spells.SKILL_PICK_LOCK, 10);
        ch.setSkill(Spells.SKILL_TRACK, 10);
        break;

      case WARRIOR:
        break;
      default:
        break;
    }

    advanceLevel(ch);
    Utils.mudlog(
        Utils.BRF,
        Math.max(Structs.LVL_IMMORT, ch.getInvisLevel()),
        true,
        "%s advanced to level %d",
        ch.getName(),
        ch.getLevel());

    ch.setHit(ch.getMaxHit());
    ch.setMana(ch.getMaxMana());
    ch.setMove(ch.getMaxMove());

    ch.setCond(Structs.THIRST, 24);
    ch.setCond(Structs.FULL, 24);
    ch.setCond(Structs.DRUNK, 0);

    if (Config.siteokEveryone) {
      ch.setPlayerFlag(PlayerFlag.SITEOK);
    }
  }

  public static long findClassBitvector(String arg) {
    int rpos;
    long ret = 0;

    for (rpos = 0; rpos < arg.length(); rpos++) {
      ret |= (1 << parseClass(arg.charAt(rpos)).value());
    }

    return (ret);
  }

  public static final int EXP_MAX = 10000000;

  public static int levelExp(CharClass chclass, int level) {
    if (level > Structs.LVL_IMPL || level < 0) {
      Utils.log("SYSERR: Requesting exp for invalid level %d!", level);
      return 0;
    }

    /*
     * Gods have exp close to EXP_MAX.  This statement should never have to
     * changed, regardless of how many mortal or immortal levels exist.
     */
    if (level > Structs.LVL_IMMORT) {
      return EXP_MAX - ((Structs.LVL_IMPL - level) * 1000);
    }

    /* Exp required for normal mortals is below */

    switch (chclass) {
      case MAGIC_USER:
        switch (level) {
          case 0:
            return 0;
          case 1:
            return 1;
          case 2:
            return 2500;
          case 3:
            return 5000;
          case 4:
            return 10000;
          case 5:
            return 20000;
          case 6:
            return 40000;
          case 7:
            return 60000;
          case 8:
            return 90000;
          case 9:
            return 135000;
          case 10:
            return 250000;
          case 11:
            return 375000;
          case 12:
            return 750000;
          case 13:
            return 1125000;
          case 14:
            return 1500000;
          case 15:
            return 1875000;
          case 16:
            return 2250000;
          case 17:
            return 2625000;
          case 18:
            return 3000000;
          case 19:
            return 3375000;
          case 20:
            return 3750000;
          case 21:
            return 4000000;
          case 22:
            return 4300000;
          case 23:
            return 4600000;
          case 24:
            return 4900000;
          case 25:
            return 5200000;
          case 26:
            return 5500000;
          case 27:
            return 5950000;
          case 28:
            return 6400000;
          case 29:
            return 6850000;
          case 30:
            return 7400000;
          /* add new levels here */
          case Structs.LVL_IMMORT:
            return 8000000;
          default:
            break;
        }
        break;

      case CLERIC:
        switch (level) {
          case 0:
            return 0;
          case 1:
            return 1;
          case 2:
            return 1500;
          case 3:
            return 3000;
          case 4:
            return 6000;
          case 5:
            return 13000;
          case 6:
            return 27500;
          case 7:
            return 55000;
          case 8:
            return 110000;
          case 9:
            return 225000;
          case 10:
            return 450000;
          case 11:
            return 675000;
          case 12:
            return 900000;
          case 13:
            return 1125000;
          case 14:
            return 1350000;
          case 15:
            return 1575000;
          case 16:
            return 1800000;
          case 17:
            return 2100000;
          case 18:
            return 2400000;
          case 19:
            return 2700000;
          case 20:
            return 3000000;
          case 21:
            return 3250000;
          case 22:
            return 3500000;
          case 23:
            return 3800000;
          case 24:
            return 4100000;
          case 25:
            return 4400000;
          case 26:
            return 4800000;
          case 27:
            return 5200000;
          case 28:
            return 5600000;
          case 29:
            return 6000000;
          case 30:
            return 6400000;
          /* add new levels here */
          case Structs.LVL_IMMORT:
            return 7000000;
          default:
            break;
        }
        break;

      case THIEF:
        switch (level) {
          case 0:
            return 0;
          case 1:
            return 1;
          case 2:
            return 1250;
          case 3:
            return 2500;
          case 4:
            return 5000;
          case 5:
            return 10000;
          case 6:
            return 20000;
          case 7:
            return 40000;
          case 8:
            return 70000;
          case 9:
            return 110000;
          case 10:
            return 160000;
          case 11:
            return 220000;
          case 12:
            return 440000;
          case 13:
            return 660000;
          case 14:
            return 880000;
          case 15:
            return 1100000;
          case 16:
            return 1500000;
          case 17:
            return 2000000;
          case 18:
            return 2500000;
          case 19:
            return 3000000;
          case 20:
            return 3500000;
          case 21:
            return 3650000;
          case 22:
            return 3800000;
          case 23:
            return 4100000;
          case 24:
            return 4400000;
          case 25:
            return 4700000;
          case 26:
            return 5100000;
          case 27:
            return 5500000;
          case 28:
            return 5900000;
          case 29:
            return 6300000;
          case 30:
            return 6650000;
          /* add new levels here */
          case Structs.LVL_IMMORT:
            return 7000000;
          default:
            break;
        }
        break;

      case WARRIOR:
        switch (level) {
          case 0:
            return 0;
          case 1:
            return 1;
          case 2:
            return 2000;
          case 3:
            return 4000;
          case 4:
            return 8000;
          case 5:
            return 16000;
          case 6:
            return 32000;
          case 7:
            return 64000;
          case 8:
            return 125000;
          case 9:
            return 250000;
          case 10:
            return 500000;
          case 11:
            return 750000;
          case 12:
            return 1000000;
          case 13:
            return 1250000;
          case 14:
            return 1500000;
          case 15:
            return 1850000;
          case 16:
            return 2200000;
          case 17:
            return 2550000;
          case 18:
            return 2900000;
          case 19:
            return 3250000;
          case 20:
            return 3600000;
          case 21:
            return 3900000;
          case 22:
            return 4200000;
          case 23:
            return 4500000;
          case 24:
            return 4800000;
          case 25:
            return 5150000;
          case 26:
            return 5500000;
          case 27:
            return 5950000;
          case 28:
            return 6400000;
          case 29:
            return 6850000;
          case 30:
            return 7400000;
          /* add new levels here */
          case Structs.LVL_IMMORT:
            return 8000000;
          default:
            break;
        }
        break;
      default:
        break;
    }

    /*
     * This statement should never be reached if the exp tables in this function
     * are set up properly.  If you see exp of 123456 then the tables above are
     * incomplete -- so, complete them!
     */
    Utils.log("SYSERR: XP tables not set up correctly in class.c!");
    return 123456;
  }

  public static int thaco(CharClass classNum, int level) {
    switch (classNum) {
      case MAGIC_USER:
        switch (level) {
          case 0:
            return 100;
          case 1:
            return 20;
          case 2:
            return 20;
          case 3:
            return 20;
          case 4:
            return 19;
          case 5:
            return 19;
          case 6:
            return 19;
          case 7:
            return 18;
          case 8:
            return 18;
          case 9:
            return 18;
          case 10:
            return 17;
          case 11:
            return 17;
          case 12:
            return 17;
          case 13:
            return 16;
          case 14:
            return 16;
          case 15:
            return 16;
          case 16:
            return 15;
          case 17:
            return 15;
          case 18:
            return 15;
          case 19:
            return 14;
          case 20:
            return 14;
          case 21:
            return 14;
          case 22:
            return 13;
          case 23:
            return 13;
          case 24:
            return 13;
          case 25:
            return 12;
          case 26:
            return 12;
          case 27:
            return 12;
          case 28:
            return 11;
          case 29:
            return 11;
          case 30:
            return 11;
          case 31:
            return 10;
          case 32:
            return 10;
          case 33:
            return 10;
          case 34:
            return 9;
          default:
            Utils.log("SYSERR: Missing level for mage thac0.");
        }
      case CLERIC:
        switch (level) {
          case 0:
            return 100;
          case 1:
            return 20;
          case 2:
            return 20;
          case 3:
            return 20;
          case 4:
            return 18;
          case 5:
            return 18;
          case 6:
            return 18;
          case 7:
            return 16;
          case 8:
            return 16;
          case 9:
            return 16;
          case 10:
            return 14;
          case 11:
            return 14;
          case 12:
            return 14;
          case 13:
            return 12;
          case 14:
            return 12;
          case 15:
            return 12;
          case 16:
            return 10;
          case 17:
            return 10;
          case 18:
            return 10;
          case 19:
            return 8;
          case 20:
            return 8;
          case 21:
            return 8;
          case 22:
            return 6;
          case 23:
            return 6;
          case 24:
            return 6;
          case 25:
            return 4;
          case 26:
            return 4;
          case 27:
            return 4;
          case 28:
            return 2;
          case 29:
            return 2;
          case 30:
            return 2;
          case 31:
            return 1;
          case 32:
            return 1;
          case 33:
            return 1;
          case 34:
            return 1;
          default:
            Utils.log("SYSERR: Missing level for cleric thac0.");
        }
      case THIEF:
        switch (level) {
          case 0:
            return 100;
          case 1:
            return 20;
          case 2:
            return 20;
          case 3:
            return 19;
          case 4:
            return 19;
          case 5:
            return 18;
          case 6:
            return 18;
          case 7:
            return 17;
          case 8:
            return 17;
          case 9:
            return 16;
          case 10:
            return 16;
          case 11:
            return 15;
          case 12:
            return 15;
          case 13:
            return 14;
          case 14:
            return 14;
          case 15:
            return 13;
          case 16:
            return 13;
          case 17:
            return 12;
          case 18:
            return 12;
          case 19:
            return 11;
          case 20:
            return 11;
          case 21:
            return 10;
          case 22:
            return 10;
          case 23:
            return 9;
          case 24:
            return 9;
          case 25:
            return 8;
          case 26:
            return 8;
          case 27:
            return 7;
          case 28:
            return 7;
          case 29:
            return 6;
          case 30:
            return 6;
          case 31:
            return 5;
          case 32:
            return 5;
          case 33:
            return 4;
          case 34:
            return 4;
          default:
            Utils.log("SYSERR: Missing level for thief thac0.");
        }
      case WARRIOR:
        switch (level) {
          case 0:
            return 100;
          case 1:
            return 20;
          case 2:
            return 19;
          case 3:
            return 18;
          case 4:
            return 17;
          case 5:
            return 16;
          case 6:
            return 15;
          case 7:
            return 14;
          case 8:
            return 14;
          case 9:
            return 13;
          case 10:
            return 12;
          case 11:
            return 11;
          case 12:
            return 10;
          case 13:
            return 9;
          case 14:
            return 8;
          case 15:
            return 7;
          case 16:
            return 6;
          case 17:
            return 5;
          case 18:
            return 4;
          case 19:
            return 3;
          case 20:
            return 2;
          case 21:
            return 1;
          case 22:
            return 1;
          case 23:
            return 1;
          case 24:
            return 1;
          case 25:
            return 1;
          case 26:
            return 1;
          case 27:
            return 1;
          case 28:
            return 1;
          case 29:
            return 1;
          case 30:
            return 1;
          case 31:
            return 1;
          case 32:
            return 1;
          case 33:
            return 1;
          case 34:
            return 1;
          default:
            Utils.log("SYSERR: Missing level for warrior thac0.");
        }
      default:
        Utils.log("SYSERR: Unknown class in thac0 chart.");
    }

    /* Will not get there unless something is wrong. */
    return 100;
  }

  public static void advanceLevel(CharData ch) {
    int addHp;
    int addMana = 0;
    int addMove = 0;
    int i;

    addHp = Constants.conApp[ch.getCon()].hitp;

    switch (ch.getCharClass()) {
      case MAGIC_USER:
        addHp += Utils.randNumber(3, 8);
        addMana = Utils.randNumber(ch.getLevel(), (int) (1.5 * ch.getLevel()));
        addMana = Utils.MIN(addMana, 10);
        addMove = Utils.randNumber(0, 2);
        break;

      case CLERIC:
        addHp += Utils.randNumber(5, 10);
        addMana = Utils.randNumber(ch.getLevel(), (int) (1.5 * ch.getLevel()));
        addMana = Utils.MIN(addMana, 10);
        addMove = Utils.randNumber(0, 2);
        break;

      case THIEF:
        addHp += Utils.randNumber(7, 13);
        addMana = 0;
        addMove = Utils.randNumber(1, 3);
        break;

      case WARRIOR:
        addHp += Utils.randNumber(10, 15);
        addMana = 0;
        addMove = Utils.randNumber(1, 3);
        break;
      default:
        break;
    }

    ch.setMaxHit(ch.getMaxHit() + Utils.MAX(1, addHp));
    ch.setMaxMove(ch.getMaxMove() + Utils.MAX(1, addMove));

    if (ch.getLevel() > 1) {
      ch.setMaxMana(ch.getMaxMana() + addMana);
    }

    if (ch.isMagicUser() || ch.isCleric()) {
      ch.setPractices(ch.getPractices() + Utils.MAX(2, Constants.wisApp[ch.getWis()].bonus));
    } else {
      ch.setPractices(
          ch.getPractices() + Utils.MIN(2, Utils.MAX(1, Constants.wisApp[ch.getWis()].bonus)));
    }

    if (ch.getLevel() >= Structs.LVL_IMMORT) {
      for (i = 0; i < 3; i++) {
        ch.setCond(i, -1);
      }
      ch.setPrefFlag(PrefFlag.HOLYLIGHT);
    }

    ActWizard.snoopCheck(ch);
    Db.saveChar(ch);
  }

  /*
   * This simply calculates the backstab multiplier based on a character's
   * level.  This used to be an array, but was changed to be a function so
   * that it would be easier to add more levels to your MUD.  This doesn't
   * really create a big performance hit because it's not used very often.
   */
  public static int backstabMult(int level) {
    if (level <= 0) {
      return 1;
    } /* level 0 */ else if (level <= 7) {
      return 2;
    } /* level 1 - 7 */ else if (level <= 13) {
      return 3;
    } /* level 8 - 13 */ else if (level <= 20) {
      return 4;
    } /* level 14 - 20 */ else if (level <= 28) {
      return 5;
    } /* level 21 - 28 */ else if (level < Structs.LVL_IMMORT) {
      return 6;
    } /* all remaining mortal levels */ else {
      return 20;
    } /* immortals */
  }

  /* class.c: prac_params[4][NUM_CLASSES]; the 4th row picks 'spell' (0) or 'skill' (1) */
  public static final int LEARNED_LEVEL = 0; /* % known which is considered "learned" */
  public static final int MAX_PER_PRAC = 1; /* max percent gain in skill per practice */
  public static final int MIN_PER_PRAC = 2; /* min percent gain in skill per practice */
  public static final int PRAC_TYPE = 3; /* should it say 'spell' or 'skill'?  */
  public static final int[][] pracParams = {
    /* MAG CLE THE WAR */
    {95, 95, 85, 80}, /* learned level */
    {100, 100, 12, 12}, /* max per practice */
    {25, 25, 0, 0}, /* min per practice */
    {0, 0, 1, 1}, /* prac name (SPELL = 0, SKILL = 1) */
  };

  /*
   * Saving throws for:
   * MCTW
   *   PARA, ROD, PETRI, BREATH, SPELL
   *     Levels 0-40
   * (class.c; the C switch fall-through behavior is kept as is.)
   */
  public static int savingThrows(CharClass classNum, int type, int level) {
    switch (classNum) {
      case MAGIC_USER:
        switch (type) {
          case SAVING_PARA: /* Paralyzation */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 70;
              case 2:
                return 69;
              case 3:
                return 68;
              case 4:
                return 67;
              case 5:
                return 66;
              case 6:
                return 65;
              case 7:
                return 63;
              case 8:
                return 61;
              case 9:
                return 60;
              case 10:
                return 59;
              case 11:
                return 57;
              case 12:
                return 55;
              case 13:
                return 54;
              case 14:
                return 53;
              case 15:
                return 53;
              case 16:
                return 52;
              case 17:
                return 51;
              case 18:
                return 50;
              case 19:
                return 48;
              case 20:
                return 46;
              case 21:
                return 45;
              case 22:
                return 44;
              case 23:
                return 42;
              case 24:
                return 40;
              case 25:
                return 38;
              case 26:
                return 36;
              case 27:
                return 34;
              case 28:
                return 32;
              case 29:
                return 30;
              case 30:
                return 28;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for mage paralyzation saving throw.");
                break;
            }
          case SAVING_ROD: /* Rods */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 55;
              case 2:
                return 53;
              case 3:
                return 51;
              case 4:
                return 49;
              case 5:
                return 47;
              case 6:
                return 45;
              case 7:
                return 43;
              case 8:
                return 41;
              case 9:
                return 40;
              case 10:
                return 39;
              case 11:
                return 37;
              case 12:
                return 35;
              case 13:
                return 33;
              case 14:
                return 31;
              case 15:
                return 30;
              case 16:
                return 29;
              case 17:
                return 27;
              case 18:
                return 25;
              case 19:
                return 23;
              case 20:
                return 21;
              case 21:
                return 20;
              case 22:
                return 19;
              case 23:
                return 17;
              case 24:
                return 15;
              case 25:
                return 14;
              case 26:
                return 13;
              case 27:
                return 12;
              case 28:
                return 11;
              case 29:
                return 10;
              case 30:
                return 9;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for mage rod saving throw.");
                break;
            }
          case SAVING_PETRI: /* Petrification */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 65;
              case 2:
                return 63;
              case 3:
                return 61;
              case 4:
                return 59;
              case 5:
                return 57;
              case 6:
                return 55;
              case 7:
                return 53;
              case 8:
                return 51;
              case 9:
                return 50;
              case 10:
                return 49;
              case 11:
                return 47;
              case 12:
                return 45;
              case 13:
                return 43;
              case 14:
                return 41;
              case 15:
                return 40;
              case 16:
                return 39;
              case 17:
                return 37;
              case 18:
                return 35;
              case 19:
                return 33;
              case 20:
                return 31;
              case 21:
                return 30;
              case 22:
                return 29;
              case 23:
                return 27;
              case 24:
                return 25;
              case 25:
                return 23;
              case 26:
                return 21;
              case 27:
                return 19;
              case 28:
                return 17;
              case 29:
                return 15;
              case 30:
                return 13;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for mage petrification saving throw.");
                break;
            }
          case SAVING_BREATH: /* Breath weapons */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 75;
              case 2:
                return 73;
              case 3:
                return 71;
              case 4:
                return 69;
              case 5:
                return 67;
              case 6:
                return 65;
              case 7:
                return 63;
              case 8:
                return 61;
              case 9:
                return 60;
              case 10:
                return 59;
              case 11:
                return 57;
              case 12:
                return 55;
              case 13:
                return 53;
              case 14:
                return 51;
              case 15:
                return 50;
              case 16:
                return 49;
              case 17:
                return 47;
              case 18:
                return 45;
              case 19:
                return 43;
              case 20:
                return 41;
              case 21:
                return 40;
              case 22:
                return 39;
              case 23:
                return 37;
              case 24:
                return 35;
              case 25:
                return 33;
              case 26:
                return 31;
              case 27:
                return 29;
              case 28:
                return 27;
              case 29:
                return 25;
              case 30:
                return 23;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for mage breath saving throw.");
                break;
            }
          case SAVING_SPELL: /* Generic spells */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 60;
              case 2:
                return 58;
              case 3:
                return 56;
              case 4:
                return 54;
              case 5:
                return 52;
              case 6:
                return 50;
              case 7:
                return 48;
              case 8:
                return 46;
              case 9:
                return 45;
              case 10:
                return 44;
              case 11:
                return 42;
              case 12:
                return 40;
              case 13:
                return 38;
              case 14:
                return 36;
              case 15:
                return 35;
              case 16:
                return 34;
              case 17:
                return 32;
              case 18:
                return 30;
              case 19:
                return 28;
              case 20:
                return 26;
              case 21:
                return 25;
              case 22:
                return 24;
              case 23:
                return 22;
              case 24:
                return 20;
              case 25:
                return 18;
              case 26:
                return 16;
              case 27:
                return 14;
              case 28:
                return 12;
              case 29:
                return 10;
              case 30:
                return 8;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for mage spell saving throw.");
                break;
            }
          default:
            Utils.log("SYSERR: Invalid saving throw type.");
            break;
        }
        break;
      case CLERIC:
        switch (type) {
          case SAVING_PARA: /* Paralyzation */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 60;
              case 2:
                return 59;
              case 3:
                return 48;
              case 4:
                return 46;
              case 5:
                return 45;
              case 6:
                return 43;
              case 7:
                return 40;
              case 8:
                return 37;
              case 9:
                return 35;
              case 10:
                return 34;
              case 11:
                return 33;
              case 12:
                return 31;
              case 13:
                return 30;
              case 14:
                return 29;
              case 15:
                return 27;
              case 16:
                return 26;
              case 17:
                return 25;
              case 18:
                return 24;
              case 19:
                return 23;
              case 20:
                return 22;
              case 21:
                return 21;
              case 22:
                return 20;
              case 23:
                return 18;
              case 24:
                return 15;
              case 25:
                return 14;
              case 26:
                return 12;
              case 27:
                return 10;
              case 28:
                return 9;
              case 29:
                return 8;
              case 30:
                return 7;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for cleric paralyzation saving throw.");
                break;
            }
          case SAVING_ROD: /* Rods */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 70;
              case 2:
                return 69;
              case 3:
                return 68;
              case 4:
                return 66;
              case 5:
                return 65;
              case 6:
                return 63;
              case 7:
                return 60;
              case 8:
                return 57;
              case 9:
                return 55;
              case 10:
                return 54;
              case 11:
                return 53;
              case 12:
                return 51;
              case 13:
                return 50;
              case 14:
                return 49;
              case 15:
                return 47;
              case 16:
                return 46;
              case 17:
                return 45;
              case 18:
                return 44;
              case 19:
                return 43;
              case 20:
                return 42;
              case 21:
                return 41;
              case 22:
                return 40;
              case 23:
                return 38;
              case 24:
                return 35;
              case 25:
                return 34;
              case 26:
                return 32;
              case 27:
                return 30;
              case 28:
                return 29;
              case 29:
                return 28;
              case 30:
                return 27;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for cleric rod saving throw.");
                break;
            }
          case SAVING_PETRI: /* Petrification */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 65;
              case 2:
                return 64;
              case 3:
                return 63;
              case 4:
                return 61;
              case 5:
                return 60;
              case 6:
                return 58;
              case 7:
                return 55;
              case 8:
                return 53;
              case 9:
                return 50;
              case 10:
                return 49;
              case 11:
                return 48;
              case 12:
                return 46;
              case 13:
                return 45;
              case 14:
                return 44;
              case 15:
                return 43;
              case 16:
                return 41;
              case 17:
                return 40;
              case 18:
                return 39;
              case 19:
                return 38;
              case 20:
                return 37;
              case 21:
                return 36;
              case 22:
                return 35;
              case 23:
                return 33;
              case 24:
                return 31;
              case 25:
                return 29;
              case 26:
                return 27;
              case 27:
                return 25;
              case 28:
                return 24;
              case 29:
                return 23;
              case 30:
                return 22;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for cleric petrification saving throw.");
                break;
            }
          case SAVING_BREATH: /* Breath weapons */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 80;
              case 2:
                return 79;
              case 3:
                return 78;
              case 4:
                return 76;
              case 5:
                return 75;
              case 6:
                return 73;
              case 7:
                return 70;
              case 8:
                return 67;
              case 9:
                return 65;
              case 10:
                return 64;
              case 11:
                return 63;
              case 12:
                return 61;
              case 13:
                return 60;
              case 14:
                return 59;
              case 15:
                return 57;
              case 16:
                return 56;
              case 17:
                return 55;
              case 18:
                return 54;
              case 19:
                return 53;
              case 20:
                return 52;
              case 21:
                return 51;
              case 22:
                return 50;
              case 23:
                return 48;
              case 24:
                return 45;
              case 25:
                return 44;
              case 26:
                return 42;
              case 27:
                return 40;
              case 28:
                return 39;
              case 29:
                return 38;
              case 30:
                return 37;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for cleric breath saving throw.");
                break;
            }
          case SAVING_SPELL: /* Generic spells */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 75;
              case 2:
                return 74;
              case 3:
                return 73;
              case 4:
                return 71;
              case 5:
                return 70;
              case 6:
                return 68;
              case 7:
                return 65;
              case 8:
                return 63;
              case 9:
                return 60;
              case 10:
                return 59;
              case 11:
                return 58;
              case 12:
                return 56;
              case 13:
                return 55;
              case 14:
                return 54;
              case 15:
                return 53;
              case 16:
                return 51;
              case 17:
                return 50;
              case 18:
                return 49;
              case 19:
                return 48;
              case 20:
                return 47;
              case 21:
                return 46;
              case 22:
                return 45;
              case 23:
                return 43;
              case 24:
                return 41;
              case 25:
                return 39;
              case 26:
                return 37;
              case 27:
                return 35;
              case 28:
                return 34;
              case 29:
                return 33;
              case 30:
                return 32;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for cleric spell saving throw.");
                break;
            }
          default:
            Utils.log("SYSERR: Invalid saving throw type.");
            break;
        }
        break;
      case THIEF:
        switch (type) {
          case SAVING_PARA: /* Paralyzation */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 65;
              case 2:
                return 64;
              case 3:
                return 63;
              case 4:
                return 62;
              case 5:
                return 61;
              case 6:
                return 60;
              case 7:
                return 59;
              case 8:
                return 58;
              case 9:
                return 57;
              case 10:
                return 56;
              case 11:
                return 55;
              case 12:
                return 54;
              case 13:
                return 53;
              case 14:
                return 52;
              case 15:
                return 51;
              case 16:
                return 50;
              case 17:
                return 49;
              case 18:
                return 48;
              case 19:
                return 47;
              case 20:
                return 46;
              case 21:
                return 45;
              case 22:
                return 44;
              case 23:
                return 43;
              case 24:
                return 42;
              case 25:
                return 41;
              case 26:
                return 40;
              case 27:
                return 39;
              case 28:
                return 38;
              case 29:
                return 37;
              case 30:
                return 36;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for thief paralyzation saving throw.");
                break;
            }
          case SAVING_ROD: /* Rods */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 70;
              case 2:
                return 68;
              case 3:
                return 66;
              case 4:
                return 64;
              case 5:
                return 62;
              case 6:
                return 60;
              case 7:
                return 58;
              case 8:
                return 56;
              case 9:
                return 54;
              case 10:
                return 52;
              case 11:
                return 50;
              case 12:
                return 48;
              case 13:
                return 46;
              case 14:
                return 44;
              case 15:
                return 42;
              case 16:
                return 40;
              case 17:
                return 38;
              case 18:
                return 36;
              case 19:
                return 34;
              case 20:
                return 32;
              case 21:
                return 30;
              case 22:
                return 28;
              case 23:
                return 26;
              case 24:
                return 24;
              case 25:
                return 22;
              case 26:
                return 20;
              case 27:
                return 18;
              case 28:
                return 16;
              case 29:
                return 14;
              case 30:
                return 13;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for thief rod saving throw.");
                break;
            }
          case SAVING_PETRI: /* Petrification */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 60;
              case 2:
                return 59;
              case 3:
                return 58;
              case 4:
                return 58;
              case 5:
                return 56;
              case 6:
                return 55;
              case 7:
                return 54;
              case 8:
                return 53;
              case 9:
                return 52;
              case 10:
                return 51;
              case 11:
                return 50;
              case 12:
                return 49;
              case 13:
                return 48;
              case 14:
                return 47;
              case 15:
                return 46;
              case 16:
                return 45;
              case 17:
                return 44;
              case 18:
                return 43;
              case 19:
                return 42;
              case 20:
                return 41;
              case 21:
                return 40;
              case 22:
                return 39;
              case 23:
                return 38;
              case 24:
                return 37;
              case 25:
                return 36;
              case 26:
                return 35;
              case 27:
                return 34;
              case 28:
                return 33;
              case 29:
                return 32;
              case 30:
                return 31;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for thief petrification saving throw.");
                break;
            }
          case SAVING_BREATH: /* Breath weapons */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 80;
              case 2:
                return 79;
              case 3:
                return 78;
              case 4:
                return 77;
              case 5:
                return 76;
              case 6:
                return 75;
              case 7:
                return 74;
              case 8:
                return 73;
              case 9:
                return 72;
              case 10:
                return 71;
              case 11:
                return 70;
              case 12:
                return 69;
              case 13:
                return 68;
              case 14:
                return 67;
              case 15:
                return 66;
              case 16:
                return 65;
              case 17:
                return 64;
              case 18:
                return 63;
              case 19:
                return 62;
              case 20:
                return 61;
              case 21:
                return 60;
              case 22:
                return 59;
              case 23:
                return 58;
              case 24:
                return 57;
              case 25:
                return 56;
              case 26:
                return 55;
              case 27:
                return 54;
              case 28:
                return 53;
              case 29:
                return 52;
              case 30:
                return 51;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for thief breath saving throw.");
                break;
            }
          case SAVING_SPELL: /* Generic spells */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 75;
              case 2:
                return 73;
              case 3:
                return 71;
              case 4:
                return 69;
              case 5:
                return 67;
              case 6:
                return 65;
              case 7:
                return 63;
              case 8:
                return 61;
              case 9:
                return 59;
              case 10:
                return 57;
              case 11:
                return 55;
              case 12:
                return 53;
              case 13:
                return 51;
              case 14:
                return 49;
              case 15:
                return 47;
              case 16:
                return 45;
              case 17:
                return 43;
              case 18:
                return 41;
              case 19:
                return 39;
              case 20:
                return 37;
              case 21:
                return 35;
              case 22:
                return 33;
              case 23:
                return 31;
              case 24:
                return 29;
              case 25:
                return 27;
              case 26:
                return 25;
              case 27:
                return 23;
              case 28:
                return 21;
              case 29:
                return 19;
              case 30:
                return 17;
              case 31:
                return 0;
              case 32:
                return 0;
              case 33:
                return 0;
              case 34:
                return 0;
              case 35:
                return 0;
              case 36:
                return 0;
              case 37:
                return 0;
              case 38:
                return 0;
              case 39:
                return 0;
              case 40:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for thief spell saving throw.");
                break;
            }
          default:
            Utils.log("SYSERR: Invalid saving throw type.");
            break;
        }
        break;
      case WARRIOR:
        switch (type) {
          case SAVING_PARA: /* Paralyzation */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 70;
              case 2:
                return 68;
              case 3:
                return 67;
              case 4:
                return 65;
              case 5:
                return 62;
              case 6:
                return 58;
              case 7:
                return 55;
              case 8:
                return 53;
              case 9:
                return 52;
              case 10:
                return 50;
              case 11:
                return 47;
              case 12:
                return 43;
              case 13:
                return 40;
              case 14:
                return 38;
              case 15:
                return 37;
              case 16:
                return 35;
              case 17:
                return 32;
              case 18:
                return 28;
              case 19:
                return 25;
              case 20:
                return 24;
              case 21:
                return 23;
              case 22:
                return 22;
              case 23:
                return 20;
              case 24:
                return 19;
              case 25:
                return 17;
              case 26:
                return 16;
              case 27:
                return 15;
              case 28:
                return 14;
              case 29:
                return 13;
              case 30:
                return 12;
              case 31:
                return 11;
              case 32:
                return 10;
              case 33:
                return 9;
              case 34:
                return 8;
              case 35:
                return 7;
              case 36:
                return 6;
              case 37:
                return 5;
              case 38:
                return 4;
              case 39:
                return 3;
              case 40:
                return 2;
              case 41:
                return 1; /* Some mobiles. */
              case 42:
                return 0;
              case 43:
                return 0;
              case 44:
                return 0;
              case 45:
                return 0;
              case 46:
                return 0;
              case 47:
                return 0;
              case 48:
                return 0;
              case 49:
                return 0;
              case 50:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for warrior paralyzation saving throw.");
                break;
            }
          case SAVING_ROD: /* Rods */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 80;
              case 2:
                return 78;
              case 3:
                return 77;
              case 4:
                return 75;
              case 5:
                return 72;
              case 6:
                return 68;
              case 7:
                return 65;
              case 8:
                return 63;
              case 9:
                return 62;
              case 10:
                return 60;
              case 11:
                return 57;
              case 12:
                return 53;
              case 13:
                return 50;
              case 14:
                return 48;
              case 15:
                return 47;
              case 16:
                return 45;
              case 17:
                return 42;
              case 18:
                return 38;
              case 19:
                return 35;
              case 20:
                return 34;
              case 21:
                return 33;
              case 22:
                return 32;
              case 23:
                return 30;
              case 24:
                return 29;
              case 25:
                return 27;
              case 26:
                return 26;
              case 27:
                return 25;
              case 28:
                return 24;
              case 29:
                return 23;
              case 30:
                return 22;
              case 31:
                return 20;
              case 32:
                return 18;
              case 33:
                return 16;
              case 34:
                return 14;
              case 35:
                return 12;
              case 36:
                return 10;
              case 37:
                return 8;
              case 38:
                return 6;
              case 39:
                return 5;
              case 40:
                return 4;
              case 41:
                return 3;
              case 42:
                return 2;
              case 43:
                return 1;
              case 44:
                return 0;
              case 45:
                return 0;
              case 46:
                return 0;
              case 47:
                return 0;
              case 48:
                return 0;
              case 49:
                return 0;
              case 50:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for warrior rod saving throw.");
                break;
            }
          case SAVING_PETRI: /* Petrification */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 75;
              case 2:
                return 73;
              case 3:
                return 72;
              case 4:
                return 70;
              case 5:
                return 67;
              case 6:
                return 63;
              case 7:
                return 60;
              case 8:
                return 58;
              case 9:
                return 57;
              case 10:
                return 55;
              case 11:
                return 52;
              case 12:
                return 48;
              case 13:
                return 45;
              case 14:
                return 43;
              case 15:
                return 42;
              case 16:
                return 40;
              case 17:
                return 37;
              case 18:
                return 33;
              case 19:
                return 30;
              case 20:
                return 29;
              case 21:
                return 28;
              case 22:
                return 26;
              case 23:
                return 25;
              case 24:
                return 24;
              case 25:
                return 23;
              case 26:
                return 21;
              case 27:
                return 20;
              case 28:
                return 19;
              case 29:
                return 18;
              case 30:
                return 17;
              case 31:
                return 16;
              case 32:
                return 15;
              case 33:
                return 14;
              case 34:
                return 13;
              case 35:
                return 12;
              case 36:
                return 11;
              case 37:
                return 10;
              case 38:
                return 9;
              case 39:
                return 8;
              case 40:
                return 7;
              case 41:
                return 6;
              case 42:
                return 5;
              case 43:
                return 4;
              case 44:
                return 3;
              case 45:
                return 2;
              case 46:
                return 1;
              case 47:
                return 0;
              case 48:
                return 0;
              case 49:
                return 0;
              case 50:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for warrior petrification saving throw.");
                break;
            }
          case SAVING_BREATH: /* Breath weapons */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 85;
              case 2:
                return 83;
              case 3:
                return 82;
              case 4:
                return 80;
              case 5:
                return 75;
              case 6:
                return 70;
              case 7:
                return 65;
              case 8:
                return 63;
              case 9:
                return 62;
              case 10:
                return 60;
              case 11:
                return 55;
              case 12:
                return 50;
              case 13:
                return 45;
              case 14:
                return 43;
              case 15:
                return 42;
              case 16:
                return 40;
              case 17:
                return 37;
              case 18:
                return 33;
              case 19:
                return 30;
              case 20:
                return 29;
              case 21:
                return 28;
              case 22:
                return 26;
              case 23:
                return 25;
              case 24:
                return 24;
              case 25:
                return 23;
              case 26:
                return 21;
              case 27:
                return 20;
              case 28:
                return 19;
              case 29:
                return 18;
              case 30:
                return 17;
              case 31:
                return 16;
              case 32:
                return 15;
              case 33:
                return 14;
              case 34:
                return 13;
              case 35:
                return 12;
              case 36:
                return 11;
              case 37:
                return 10;
              case 38:
                return 9;
              case 39:
                return 8;
              case 40:
                return 7;
              case 41:
                return 6;
              case 42:
                return 5;
              case 43:
                return 4;
              case 44:
                return 3;
              case 45:
                return 2;
              case 46:
                return 1;
              case 47:
                return 0;
              case 48:
                return 0;
              case 49:
                return 0;
              case 50:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for warrior breath saving throw.");
                break;
            }
          case SAVING_SPELL: /* Generic spells */
            switch (level) {
              case 0:
                return 90;
              case 1:
                return 85;
              case 2:
                return 83;
              case 3:
                return 82;
              case 4:
                return 80;
              case 5:
                return 77;
              case 6:
                return 73;
              case 7:
                return 70;
              case 8:
                return 68;
              case 9:
                return 67;
              case 10:
                return 65;
              case 11:
                return 62;
              case 12:
                return 58;
              case 13:
                return 55;
              case 14:
                return 53;
              case 15:
                return 52;
              case 16:
                return 50;
              case 17:
                return 47;
              case 18:
                return 43;
              case 19:
                return 40;
              case 20:
                return 39;
              case 21:
                return 38;
              case 22:
                return 36;
              case 23:
                return 35;
              case 24:
                return 34;
              case 25:
                return 33;
              case 26:
                return 31;
              case 27:
                return 30;
              case 28:
                return 29;
              case 29:
                return 28;
              case 30:
                return 27;
              case 31:
                return 25;
              case 32:
                return 23;
              case 33:
                return 21;
              case 34:
                return 19;
              case 35:
                return 17;
              case 36:
                return 15;
              case 37:
                return 13;
              case 38:
                return 11;
              case 39:
                return 9;
              case 40:
                return 7;
              case 41:
                return 6;
              case 42:
                return 5;
              case 43:
                return 4;
              case 44:
                return 3;
              case 45:
                return 2;
              case 46:
                return 1;
              case 47:
                return 0;
              case 48:
                return 0;
              case 49:
                return 0;
              case 50:
                return 0;
              default:
                Utils.log("SYSERR: Missing level for warrior spell saving throw.");
                break;
            }
          default:
            Utils.log("SYSERR: Invalid saving throw type.");
            break;
        }
      default:
        Utils.log("SYSERR: Invalid class saving throw.");
        break;
    }

    /* Should not get here unless something is wrong. */
    return 100;
  }

  /*
   * SPELLS AND SKILLS.  This area defines which spells are assigned to
   * which classes, and the minimum level the character must be to use
   * the spell or skill.
   */
  public static void initSpellLevels() {
    /* MAGES */
    SpellParser.spellLevel(SPELL_MAGIC_MISSILE, CharClass.MAGIC_USER, 1);
    SpellParser.spellLevel(SPELL_DETECT_INVIS, CharClass.MAGIC_USER, 2);
    SpellParser.spellLevel(SPELL_DETECT_MAGIC, CharClass.MAGIC_USER, 2);
    SpellParser.spellLevel(SPELL_CHILL_TOUCH, CharClass.MAGIC_USER, 3);
    SpellParser.spellLevel(SPELL_INFRAVISION, CharClass.MAGIC_USER, 3);
    SpellParser.spellLevel(SPELL_INVISIBLE, CharClass.MAGIC_USER, 4);
    SpellParser.spellLevel(SPELL_ARMOR, CharClass.MAGIC_USER, 4);
    SpellParser.spellLevel(SPELL_BURNING_HANDS, CharClass.MAGIC_USER, 5);
    SpellParser.spellLevel(SPELL_LOCATE_OBJECT, CharClass.MAGIC_USER, 6);
    SpellParser.spellLevel(SPELL_STRENGTH, CharClass.MAGIC_USER, 6);
    SpellParser.spellLevel(SPELL_SHOCKING_GRASP, CharClass.MAGIC_USER, 7);
    SpellParser.spellLevel(SPELL_SLEEP, CharClass.MAGIC_USER, 8);
    SpellParser.spellLevel(SPELL_LIGHTNING_BOLT, CharClass.MAGIC_USER, 9);
    SpellParser.spellLevel(SPELL_BLINDNESS, CharClass.MAGIC_USER, 9);
    SpellParser.spellLevel(SPELL_DETECT_POISON, CharClass.MAGIC_USER, 10);
    SpellParser.spellLevel(SPELL_COLOR_SPRAY, CharClass.MAGIC_USER, 11);
    SpellParser.spellLevel(SPELL_ENERGY_DRAIN, CharClass.MAGIC_USER, 13);
    SpellParser.spellLevel(SPELL_CURSE, CharClass.MAGIC_USER, 14);
    SpellParser.spellLevel(SPELL_POISON, CharClass.MAGIC_USER, 14);
    SpellParser.spellLevel(SPELL_FIREBALL, CharClass.MAGIC_USER, 15);
    SpellParser.spellLevel(SPELL_CHARM, CharClass.MAGIC_USER, 16);
    SpellParser.spellLevel(SPELL_ENCHANT_WEAPON, CharClass.MAGIC_USER, 26);
    SpellParser.spellLevel(SPELL_CLONE, CharClass.MAGIC_USER, 30);

    /* CLERICS */
    SpellParser.spellLevel(SPELL_CURE_LIGHT, CharClass.CLERIC, 1);
    SpellParser.spellLevel(SPELL_ARMOR, CharClass.CLERIC, 1);
    SpellParser.spellLevel(SPELL_CREATE_FOOD, CharClass.CLERIC, 2);
    SpellParser.spellLevel(SPELL_CREATE_WATER, CharClass.CLERIC, 2);
    SpellParser.spellLevel(SPELL_DETECT_POISON, CharClass.CLERIC, 3);
    SpellParser.spellLevel(SPELL_DETECT_ALIGN, CharClass.CLERIC, 4);
    SpellParser.spellLevel(SPELL_CURE_BLIND, CharClass.CLERIC, 4);
    SpellParser.spellLevel(SPELL_BLESS, CharClass.CLERIC, 5);
    SpellParser.spellLevel(SPELL_DETECT_INVIS, CharClass.CLERIC, 6);
    SpellParser.spellLevel(SPELL_BLINDNESS, CharClass.CLERIC, 6);
    SpellParser.spellLevel(SPELL_INFRAVISION, CharClass.CLERIC, 7);
    SpellParser.spellLevel(SPELL_PROT_FROM_EVIL, CharClass.CLERIC, 8);
    SpellParser.spellLevel(SPELL_POISON, CharClass.CLERIC, 8);
    SpellParser.spellLevel(SPELL_GROUP_ARMOR, CharClass.CLERIC, 9);
    SpellParser.spellLevel(SPELL_CURE_CRITIC, CharClass.CLERIC, 9);
    SpellParser.spellLevel(SPELL_SUMMON, CharClass.CLERIC, 10);
    SpellParser.spellLevel(SPELL_REMOVE_POISON, CharClass.CLERIC, 10);
    SpellParser.spellLevel(SPELL_WORD_OF_RECALL, CharClass.CLERIC, 12);
    SpellParser.spellLevel(SPELL_EARTHQUAKE, CharClass.CLERIC, 12);
    SpellParser.spellLevel(SPELL_DISPEL_EVIL, CharClass.CLERIC, 14);
    SpellParser.spellLevel(SPELL_DISPEL_GOOD, CharClass.CLERIC, 14);
    SpellParser.spellLevel(SPELL_SANCTUARY, CharClass.CLERIC, 15);
    SpellParser.spellLevel(SPELL_CALL_LIGHTNING, CharClass.CLERIC, 15);
    SpellParser.spellLevel(SPELL_HEAL, CharClass.CLERIC, 16);
    SpellParser.spellLevel(SPELL_CONTROL_WEATHER, CharClass.CLERIC, 17);
    SpellParser.spellLevel(SPELL_SENSE_LIFE, CharClass.CLERIC, 18);
    SpellParser.spellLevel(SPELL_HARM, CharClass.CLERIC, 19);
    SpellParser.spellLevel(SPELL_GROUP_HEAL, CharClass.CLERIC, 22);
    SpellParser.spellLevel(SPELL_REMOVE_CURSE, CharClass.CLERIC, 26);

    /* THIEVES */
    SpellParser.spellLevel(SKILL_SNEAK, CharClass.THIEF, 1);
    SpellParser.spellLevel(SKILL_PICK_LOCK, CharClass.THIEF, 2);
    SpellParser.spellLevel(SKILL_BACKSTAB, CharClass.THIEF, 3);
    SpellParser.spellLevel(SKILL_STEAL, CharClass.THIEF, 4);
    SpellParser.spellLevel(SKILL_HIDE, CharClass.THIEF, 5);
    SpellParser.spellLevel(SKILL_TRACK, CharClass.THIEF, 6);

    /* WARRIORS */
    SpellParser.spellLevel(SKILL_KICK, CharClass.WARRIOR, 1);
    SpellParser.spellLevel(SKILL_RESCUE, CharClass.WARRIOR, 3);
    SpellParser.spellLevel(SKILL_TRACK, CharClass.WARRIOR, 9);
    SpellParser.spellLevel(SKILL_BASH, CharClass.WARRIOR, 12);
  }

  /*
   * Guild info: used by guild_guard and guildmasters (spec_procs.c).
   * Add new guilds above the terminating { -1, NOWHERE, -1 } entry.
   */
  public static final GuildInfoType[] guildInfo = {

    /* Midgaard */
    new GuildInfoType(CharClass.MAGIC_USER.value(), 3017, Interpreter.SCMD_SOUTH),
    new GuildInfoType(CharClass.CLERIC.value(), 3004, Interpreter.SCMD_NORTH),
    new GuildInfoType(CharClass.THIEF.value(), 3027, Interpreter.SCMD_EAST),
    new GuildInfoType(CharClass.WARRIOR.value(), 3021, Interpreter.SCMD_EAST),

    /* Brass Dragon */
    new GuildInfoType(-999 /* all */, 5065, Interpreter.SCMD_WEST),

    /* this must go last -- add new guards above! */
    new GuildInfoType(-1, Structs.NOWHERE, -1)
  };
}
