// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spell_parser.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spell_parser.c                                Part of CircleMUD *
// *  Usage: top-level magic routines; outside points of entry to magic sys. *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Spells.CAST_POTION;
import static com.dukemud.Spells.CAST_SCROLL;
import static com.dukemud.Spells.CAST_SPELL;
import static com.dukemud.Spells.CAST_STAFF;
import static com.dukemud.Spells.CAST_WAND;
import static com.dukemud.Spells.DEFAULT_STAFF_LVL;
import static com.dukemud.Spells.DEFAULT_WAND_LVL;
import static com.dukemud.Spells.MAG_AFFECTS;
import static com.dukemud.Spells.MAG_ALTER_OBJS;
import static com.dukemud.Spells.MAG_AREAS;
import static com.dukemud.Spells.MAG_CREATIONS;
import static com.dukemud.Spells.MAG_DAMAGE;
import static com.dukemud.Spells.MAG_GROUPS;
import static com.dukemud.Spells.MAG_MANUAL;
import static com.dukemud.Spells.MAG_MASSES;
import static com.dukemud.Spells.MAG_POINTS;
import static com.dukemud.Spells.MAG_SUMMONS;
import static com.dukemud.Spells.MAG_UNAFFECTS;
import static com.dukemud.Spells.MAX_SPELLS;
import static com.dukemud.Spells.SAVING_BREATH;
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
import static com.dukemud.Spells.SPELL_ACID_BREATH;
import static com.dukemud.Spells.SPELL_ANIMATE_DEAD;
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
import static com.dukemud.Spells.SPELL_FIRE_BREATH;
import static com.dukemud.Spells.SPELL_FROST_BREATH;
import static com.dukemud.Spells.SPELL_GAS_BREATH;
import static com.dukemud.Spells.SPELL_GROUP_ARMOR;
import static com.dukemud.Spells.SPELL_GROUP_HEAL;
import static com.dukemud.Spells.SPELL_HARM;
import static com.dukemud.Spells.SPELL_HEAL;
import static com.dukemud.Spells.SPELL_IDENTIFY;
import static com.dukemud.Spells.SPELL_INFRAVISION;
import static com.dukemud.Spells.SPELL_INVISIBLE;
import static com.dukemud.Spells.SPELL_LIGHTNING_BOLT;
import static com.dukemud.Spells.SPELL_LIGHTNING_BREATH;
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
import static com.dukemud.Spells.SPELL_TELEPORT;
import static com.dukemud.Spells.SPELL_WATERWALK;
import static com.dukemud.Spells.SPELL_WORD_OF_RECALL;
import static com.dukemud.Spells.TAR_CHAR_ROOM;
import static com.dukemud.Spells.TAR_CHAR_WORLD;
import static com.dukemud.Spells.TAR_FIGHT_SELF;
import static com.dukemud.Spells.TAR_FIGHT_VICT;
import static com.dukemud.Spells.TAR_IGNORE;
import static com.dukemud.Spells.TAR_NOT_SELF;
import static com.dukemud.Spells.TAR_OBJ_EQUIP;
import static com.dukemud.Spells.TAR_OBJ_INV;
import static com.dukemud.Spells.TAR_OBJ_ROOM;
import static com.dukemud.Spells.TAR_OBJ_WORLD;
import static com.dukemud.Spells.TAR_SELF_ONLY;
import static com.dukemud.Spells.TOP_SPELL_DEFINE;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.NUM_CLASSES;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.PULSE_VIOLENCE;
import static com.dukemud.Utils.IS_SET;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.strlcpyCopy;

import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.CharClass;
import com.dukemud.type.Position;
import com.dukemud.type.RoomFlag;

/** Port of CircleMUD 3.1 spell_parser.c. */
public final class SpellParser {
  private SpellParser() {}

  public static final String unusedSpellname = "!UNUSED!"; /* So we can get &unused_spellname */

  public static final SpellInfoType[] spellInfo = new SpellInfoType[TOP_SPELL_DEFINE + 1];

  static {
    for (int i = 0; i < spellInfo.length; i++) {
      spellInfo[i] = new SpellInfoType();
    }
  }

  /** struct spell_info_type (spells.h) */
  public static final class SpellInfoType {
    public Position minPosition;
    public int manaMin;
    public int manaMax;
    public int manaChange;
    public int[] minLevel = new int[NUM_CLASSES];
    public int routines;
    public boolean violent;
    public int targets;
    public String name;
    public String wearOffMsg;
  }

  public static String skillName(int num) {
    if (num > 0 && num <= TOP_SPELL_DEFINE) {
      return spellInfo[num].name;
    } else if (num == -1) {
      return "UNUSED";
    } else {
      return "UNDEFINED";
    }
  }

  public static int findSkillNum(String name) {
    int skindex;
    boolean ok;
    String temp;
    String temp2;
    StringBuilder first = new StringBuilder();
    StringBuilder first2 = new StringBuilder();
    String tempbuf;

    for (skindex = 1; skindex <= TOP_SPELL_DEFINE; skindex++) {
      if (Interpreter.isAbbrev(name, spellInfo[skindex].name)) {
        return skindex;
      }

      ok = true;
      tempbuf = strlcpyCopy(spellInfo[skindex].name, 256);
      temp = Interpreter.anyOneArg(tempbuf, first);
      temp2 = Interpreter.anyOneArg(name, first2);
      while (first.length() > 0 && first2.length() > 0 && ok) {
        if (!Interpreter.isAbbrev(first2.toString(), first.toString())) {
          ok = false;
        }
        temp = Interpreter.anyOneArg(temp, first);
        temp2 = Interpreter.anyOneArg(temp2, first2);
      }

      if (ok && first2.length() == 0) {
        return skindex;
      }
    }

    return -1;
  }

  public static void spellLevel(int spell, CharClass charClass, int level) {
    boolean bad = false;
    int chclass = charClass.value();

    if (spell < 0 || spell > TOP_SPELL_DEFINE) {
      log("SYSERR: attempting assign to illegal spellnum %d/%d", spell, TOP_SPELL_DEFINE);
      return;
    }

    if (chclass < 0 || chclass >= NUM_CLASSES) {
      log(
          "SYSERR: assigning '%s' to illegal class %d/%d.",
          skillName(spell), chclass, NUM_CLASSES - 1);
      bad = true;
    }

    if (level < 1 || level > LVL_IMPL) {
      log("SYSERR: assigning '%s' to illegal level %d/%d.", skillName(spell), level, LVL_IMPL);
      bad = true;
    }

    if (!bad) {
      spellInfo[spell].minLevel[chclass] = level;
    }
  }

  public static void spello(
      int spl,
      String name,
      int maxMana,
      int minMana,
      int manaChange,
      Position minpos,
      int targets,
      boolean violent,
      int routines,
      String wearoff) {
    int i;

    for (i = 0; i < NUM_CLASSES; i++) {
      spellInfo[spl].minLevel[i] = LVL_IMMORT;
    }
    spellInfo[spl].manaMax = maxMana;
    spellInfo[spl].manaMin = minMana;
    spellInfo[spl].manaChange = manaChange;
    spellInfo[spl].minPosition = minpos;
    spellInfo[spl].targets = targets;
    spellInfo[spl].violent = violent;
    spellInfo[spl].routines = routines;
    spellInfo[spl].name = name;
    spellInfo[spl].wearOffMsg = wearoff;
  }

  public static void unusedSpell(int spl) {
    int i;

    for (i = 0; i < NUM_CLASSES; i++) {
      spellInfo[spl].minLevel[i] = LVL_IMPL + 1;
    }
    spellInfo[spl].manaMax = 0;
    spellInfo[spl].manaMin = 0;
    spellInfo[spl].manaChange = 0;
    spellInfo[spl].minPosition = Position.DEAD;
    spellInfo[spl].targets = 0;
    spellInfo[spl].violent = false;
    spellInfo[spl].routines = 0;
    spellInfo[spl].name = unusedSpellname;
  }

  /* #define skillo(skill, name) spello(skill, name, 0, 0, 0, 0, 0, false, 0, NULL); */
  private static void skillo(int skill, String name) {
    spello(skill, name, 0, 0, 0, Position.DEAD, 0, false, 0, null);
  }

  /* Assign the spells on boot up */
  public static void magAssignSpells() {
    int i;

    /* Do not change the loop below. */
    for (i = 0; i <= TOP_SPELL_DEFINE; i++) {
      unusedSpell(i);
    }
    /* Do not change the loop above. */

    spello(
        SPELL_ANIMATE_DEAD,
        "animate dead",
        35,
        10,
        3,
        Position.STANDING,
        TAR_OBJ_ROOM,
        false,
        MAG_SUMMONS,
        null);

    spello(
        SPELL_ARMOR,
        "armor",
        30,
        15,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM,
        false,
        MAG_AFFECTS,
        "You feel less protected.");

    spello(
        SPELL_BLESS,
        "bless",
        35,
        5,
        3,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV,
        false,
        MAG_AFFECTS | MAG_ALTER_OBJS,
        "You feel less righteous.");

    spello(
        SPELL_BLINDNESS,
        "blindness",
        35,
        25,
        1,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_NOT_SELF,
        false,
        MAG_AFFECTS,
        "You feel a cloak of blindness dissolve.");

    spello(
        SPELL_BURNING_HANDS,
        "burning hands",
        30,
        10,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_CALL_LIGHTNING,
        "call lightning",
        40,
        25,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_CHARM,
        "charm person",
        75,
        50,
        2,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_NOT_SELF,
        true,
        MAG_MANUAL,
        "You feel more self-confident.");

    spello(
        SPELL_CHILL_TOUCH,
        "chill touch",
        30,
        10,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE | MAG_AFFECTS,
        "You feel your strength return.");

    spello(
        SPELL_CLONE,
        "clone",
        80,
        65,
        5,
        Position.STANDING,
        TAR_SELF_ONLY,
        false,
        MAG_SUMMONS,
        null);

    spello(
        SPELL_COLOR_SPRAY,
        "color spray",
        30,
        15,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_CONTROL_WEATHER,
        "control weather",
        75,
        25,
        5,
        Position.STANDING,
        TAR_IGNORE,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_CREATE_FOOD,
        "create food",
        30,
        5,
        4,
        Position.STANDING,
        TAR_IGNORE,
        false,
        MAG_CREATIONS,
        null);

    spello(
        SPELL_CREATE_WATER,
        "create water",
        30,
        5,
        4,
        Position.STANDING,
        TAR_OBJ_INV | TAR_OBJ_EQUIP,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_CURE_BLIND,
        "cure blind",
        30,
        5,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM,
        false,
        MAG_UNAFFECTS,
        null);

    spello(
        SPELL_CURE_CRITIC,
        "cure critic",
        30,
        10,
        2,
        Position.FIGHTING,
        TAR_CHAR_ROOM,
        false,
        MAG_POINTS,
        null);

    spello(
        SPELL_CURE_LIGHT,
        "cure light",
        30,
        10,
        2,
        Position.FIGHTING,
        TAR_CHAR_ROOM,
        false,
        MAG_POINTS,
        null);

    spello(
        SPELL_CURSE,
        "curse",
        80,
        50,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV,
        true,
        MAG_AFFECTS | MAG_ALTER_OBJS,
        "You feel more optimistic.");

    spello(
        SPELL_DETECT_ALIGN,
        "detect alignment",
        20,
        10,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "You feel less aware.");

    spello(
        SPELL_DETECT_INVIS,
        "detect invisibility",
        20,
        10,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "Your eyes stop tingling.");

    spello(
        SPELL_DETECT_MAGIC,
        "detect magic",
        20,
        10,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "The detect magic wears off.");

    spello(
        SPELL_DETECT_POISON,
        "detect poison",
        15,
        5,
        1,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV | TAR_OBJ_ROOM,
        false,
        MAG_MANUAL,
        "The detect poison wears off.");

    spello(
        SPELL_DISPEL_EVIL,
        "dispel evil",
        40,
        25,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_DISPEL_GOOD,
        "dispel good",
        40,
        25,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_EARTHQUAKE,
        "earthquake",
        40,
        25,
        3,
        Position.FIGHTING,
        TAR_IGNORE,
        true,
        MAG_AREAS,
        null);

    spello(
        SPELL_ENCHANT_WEAPON,
        "enchant weapon",
        150,
        100,
        10,
        Position.STANDING,
        TAR_OBJ_INV,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_ENERGY_DRAIN,
        "energy drain",
        40,
        25,
        1,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE | MAG_MANUAL,
        null);

    spello(
        SPELL_GROUP_ARMOR,
        "group armor",
        50,
        30,
        2,
        Position.STANDING,
        TAR_IGNORE,
        false,
        MAG_GROUPS,
        null);

    spello(
        SPELL_FIREBALL,
        "fireball",
        40,
        30,
        2,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_GROUP_HEAL,
        "group heal",
        80,
        60,
        5,
        Position.STANDING,
        TAR_IGNORE,
        false,
        MAG_GROUPS,
        null);

    spello(
        SPELL_HARM,
        "harm",
        75,
        45,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_HEAL,
        "heal",
        60,
        40,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM,
        false,
        MAG_POINTS | MAG_UNAFFECTS,
        null);

    spello(
        SPELL_INFRAVISION,
        "infravision",
        25,
        10,
        1,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "Your night vision seems to fade.");

    spello(
        SPELL_INVISIBLE,
        "invisibility",
        35,
        25,
        1,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV | TAR_OBJ_ROOM,
        false,
        MAG_AFFECTS | MAG_ALTER_OBJS,
        "You feel yourself exposed.");

    spello(
        SPELL_LIGHTNING_BOLT,
        "lightning bolt",
        30,
        15,
        1,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_LOCATE_OBJECT,
        "locate object",
        25,
        20,
        1,
        Position.STANDING,
        TAR_OBJ_WORLD,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_MAGIC_MISSILE,
        "magic missile",
        25,
        10,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_POISON,
        "poison",
        50,
        20,
        3,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_NOT_SELF | TAR_OBJ_INV,
        true,
        MAG_AFFECTS | MAG_ALTER_OBJS,
        "You feel less sick.");

    spello(
        SPELL_PROT_FROM_EVIL,
        "protection from evil",
        40,
        10,
        3,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "You feel less protected.");

    spello(
        SPELL_REMOVE_CURSE,
        "remove curse",
        45,
        25,
        5,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV | TAR_OBJ_EQUIP,
        false,
        MAG_UNAFFECTS | MAG_ALTER_OBJS,
        null);

    spello(
        SPELL_REMOVE_POISON,
        "remove poison",
        40,
        8,
        4,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_OBJ_INV | TAR_OBJ_ROOM,
        false,
        MAG_UNAFFECTS | MAG_ALTER_OBJS,
        null);

    spello(
        SPELL_SANCTUARY,
        "sanctuary",
        110,
        85,
        5,
        Position.STANDING,
        TAR_CHAR_ROOM,
        false,
        MAG_AFFECTS,
        "The white aura around your body fades.");

    spello(
        SPELL_SENSE_LIFE,
        "sense life",
        20,
        10,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM | TAR_SELF_ONLY,
        false,
        MAG_AFFECTS,
        "You feel less aware of your surroundings.");

    spello(
        SPELL_SHOCKING_GRASP,
        "shocking grasp",
        30,
        15,
        3,
        Position.FIGHTING,
        TAR_CHAR_ROOM | TAR_FIGHT_VICT,
        true,
        MAG_DAMAGE,
        null);

    spello(
        SPELL_SLEEP,
        "sleep",
        40,
        25,
        5,
        Position.STANDING,
        TAR_CHAR_ROOM,
        true,
        MAG_AFFECTS,
        "You feel less tired.");

    spello(
        SPELL_STRENGTH,
        "strength",
        35,
        30,
        1,
        Position.STANDING,
        TAR_CHAR_ROOM,
        false,
        MAG_AFFECTS,
        "You feel weaker.");

    spello(
        SPELL_SUMMON,
        "summon",
        75,
        50,
        3,
        Position.STANDING,
        TAR_CHAR_WORLD | TAR_NOT_SELF,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_TELEPORT,
        "teleport",
        75,
        50,
        3,
        Position.STANDING,
        TAR_CHAR_ROOM,
        false,
        MAG_MANUAL,
        null);

    spello(
        SPELL_WATERWALK,
        "waterwalk",
        40,
        20,
        2,
        Position.STANDING,
        TAR_CHAR_ROOM,
        false,
        MAG_AFFECTS,
        "Your feet seem less buoyant.");

    spello(
        SPELL_WORD_OF_RECALL,
        "word of recall",
        20,
        10,
        2,
        Position.FIGHTING,
        TAR_CHAR_ROOM,
        false,
        MAG_MANUAL,
        null);

    /* NON-castable spells should appear below here. */

    spello(
        SPELL_IDENTIFY,
        "identify",
        0,
        0,
        0,
        Position.DEAD,
        TAR_CHAR_ROOM | TAR_OBJ_INV | TAR_OBJ_ROOM,
        false,
        MAG_MANUAL,
        null);

    /*
     * These spells are currently not used, not implemented, and not castable.
     * Values for the 'breath' spells are filled in assuming a dragon's breath.
     */

    spello(SPELL_FIRE_BREATH, "fire breath", 0, 0, 0, Position.SITTING, TAR_IGNORE, true, 0, null);

    spello(SPELL_GAS_BREATH, "gas breath", 0, 0, 0, Position.SITTING, TAR_IGNORE, true, 0, null);

    spello(
        SPELL_FROST_BREATH, "frost breath", 0, 0, 0, Position.SITTING, TAR_IGNORE, true, 0, null);

    spello(SPELL_ACID_BREATH, "acid breath", 0, 0, 0, Position.SITTING, TAR_IGNORE, true, 0, null);

    spello(
        SPELL_LIGHTNING_BREATH,
        "lightning breath",
        0,
        0,
        0,
        Position.SITTING,
        TAR_IGNORE,
        true,
        0,
        null);

    /*
     * Declaration of skills - this actually doesn't do anything except
     * set it up so that immortals can use these skills by default.  The
     * min level to use the skill for other classes is set up in class.c.
     */

    skillo(SKILL_BACKSTAB, "backstab");
    skillo(SKILL_BASH, "bash");
    skillo(SKILL_HIDE, "hide");
    skillo(SKILL_KICK, "kick");
    skillo(SKILL_PICK_LOCK, "pick lock");
    skillo(SKILL_RESCUE, "rescue");
    skillo(SKILL_SNEAK, "sneak");
    skillo(SKILL_STEAL, "steal");
    skillo(SKILL_TRACK, "track");
  }

  /* HAS_SPELL_ROUTINE and SPELL_ROUTINES (utils.h) live here, next to spell_info[]. */
  public static int SPELL_ROUTINES(int spl) {
    return spellInfo[spl].routines;
  }

  public static boolean HAS_SPELL_ROUTINE(int spl, int flag) {
    return IS_SET(SPELL_ROUTINES(spl), flag);
  }

  static final class Syllable {
    final String org;
    final String news;

    Syllable(String o, String n) {
      org = o;
      news = n;
    }
  }

  static final Syllable[] syls = {
    new Syllable(" ", " "),
    new Syllable("ar", "abra"),
    new Syllable("ate", "i"),
    new Syllable("cau", "kada"),
    new Syllable("blind", "nose"),
    new Syllable("bur", "mosa"),
    new Syllable("cu", "judi"),
    new Syllable("de", "oculo"),
    new Syllable("dis", "mar"),
    new Syllable("ect", "kamina"),
    new Syllable("en", "uns"),
    new Syllable("gro", "cra"),
    new Syllable("light", "dies"),
    new Syllable("lo", "hi"),
    new Syllable("magi", "kari"),
    new Syllable("mon", "bar"),
    new Syllable("mor", "zak"),
    new Syllable("move", "sido"),
    new Syllable("ness", "lacri"),
    new Syllable("ning", "illa"),
    new Syllable("per", "duda"),
    new Syllable("ra", "gru"),
    new Syllable("re", "candus"),
    new Syllable("son", "sabru"),
    new Syllable("tect", "infra"),
    new Syllable("tri", "cula"),
    new Syllable("ven", "nofo"),
    new Syllable("word of", "inset"),
    new Syllable("a", "i"),
    new Syllable("b", "v"),
    new Syllable("c", "q"),
    new Syllable("d", "m"),
    new Syllable("e", "o"),
    new Syllable("f", "y"),
    new Syllable("g", "t"),
    new Syllable("h", "p"),
    new Syllable("i", "u"),
    new Syllable("j", "y"),
    new Syllable("k", "t"),
    new Syllable("l", "r"),
    new Syllable("m", "w"),
    new Syllable("n", "b"),
    new Syllable("o", "a"),
    new Syllable("p", "s"),
    new Syllable("q", "d"),
    new Syllable("r", "f"),
    new Syllable("s", "g"),
    new Syllable("t", "h"),
    new Syllable("u", "e"),
    new Syllable("v", "z"),
    new Syllable("w", "x"),
    new Syllable("x", "n"),
    new Syllable("y", "l"),
    new Syllable("z", "k"),
    new Syllable("", "")
  };

  public static int magManacost(CharData ch, int spellnum) {
    SpellInfoType SINFO = spellInfo[spellnum];
    return Math.max(
        SINFO.manaMax
            - (SINFO.manaChange * (ch.getLevel() - SINFO.minLevel[ch.getCharClass().value()])),
        SINFO.manaMin);
  }

  public static void saySpell(CharData ch, int spellnum, CharData tch, ObjData tobj) {
    String lbuf;
    String buf1;
    String buf2;
    StringBuilder buf = new StringBuilder();
    String format;

    CharData i;
    int j;
    int ofs = 0;

    lbuf = skillName(spellnum);

    while (ofs < lbuf.length()) {
      for (j = 0; syls[j].org.length() != 0; j++) {
        if (lbuf.startsWith(syls[j].org, ofs)) {
          buf.append(syls[j].news);
          ofs += syls[j].org.length();
          break;
        }
      }
      /* i.e., we didn't find a match in syls[] */
      if (syls[j].org.length() == 0) {
        Utils.log("No entry in syllable table for substring of '%s'", lbuf);
        ofs++;
      }
    }

    if (tch != null && tch.getInRoom() == ch.getInRoom()) {
      if (tch == ch) {
        format = "$n closes $s eyes and utters the words, '%s'.";
      } else {
        format = "$n stares at $N and utters the words, '%s'.";
      }
    } else if (tobj != null
        && ((tobj.getInRoom() == ch.getInRoom()) || (tobj.getCarriedBy() == ch))) {
      format = "$n stares at $p and utters the words, '%s'.";
    } else {
      format = "$n utters the words, '%s'.";
    }

    buf1 = Printf.format(format, skillName(spellnum));
    buf2 = Printf.format(format, buf.toString());

    for (i = game.world[ch.getInRoom()].getPeople(); i != null; i = i.getNextInRoom()) {
      if (i == ch || i == tch || i.getDesc() == null || !i.isAwake()) {
        continue;
      }
      if (ch.getCharClass() == i.getCharClass()) {
        Comm.performAct(buf1, ch, tobj, tch, i);
      } else {
        Comm.performAct(buf2, ch, tobj, tch, i);
      }
    }

    if (tch != null && tch != ch && tch.getInRoom() == ch.getInRoom()) {
      buf1 =
          Printf.format(
              "$n stares at you and utters the words, '%s'.",
              ch.getCharClass() == tch.getCharClass() ? skillName(spellnum) : buf.toString());
      Comm.act(buf1, false, ch, null, tch, Comm.TO_VICT);
    }
  }

  /*
   * This function is the very heart of the entire magic system.  All
   * invocations of all types of magic -- objects, spoken and unspoken PC
   * and NPC spells, the works -- all come through this function eventually.
   * This is also the entry point for non-spoken or unrestricted spells.
   * Spellnum 0 is legal but silently ignored here, to make callers simpler.
   */
  public static int callMagic(
      CharData caster, CharData cvict, ObjData ovict, int spellnum, int level, int casttype) {
    int savetype;

    if (spellnum < 1 || spellnum > TOP_SPELL_DEFINE) {
      return 0;
    }

    SpellInfoType SINFO = spellInfo[spellnum];

    if (game.world[caster.getInRoom()].isFlagged(RoomFlag.NOMAGIC)) {
      Comm.sendToChar(caster, "Your magic fizzles out and dies.\r\n");
      Comm.act("$n's magic fizzles out and dies.", false, caster, null, null, Comm.TO_ROOM);
      return 0;
    }
    if (game.world[caster.getInRoom()].isFlagged(RoomFlag.PEACEFUL)
        && (SINFO.violent || IS_SET(SINFO.routines, MAG_DAMAGE))) {
      Comm.sendToChar(
          caster, "A flash of white light fills the room, dispelling your violent magic!\r\n");
      Comm.act(
          "White light from no particular source suddenly fills the room, then vanishes.",
          false,
          caster,
          null,
          null,
          Comm.TO_ROOM);
      return 0;
    }
    /* determine the type of saving throw */
    switch (casttype) {
      case CAST_STAFF:
      case CAST_SCROLL:
      case CAST_POTION:
      case CAST_WAND:
        savetype = SAVING_ROD;
        break;
      case CAST_SPELL:
        savetype = SAVING_SPELL;
        break;
      default:
        savetype = SAVING_BREATH;
        break;
    }

    if (IS_SET(SINFO.routines, MAG_DAMAGE)) {
      if (Magic.magDamage(level, caster, cvict, spellnum, savetype) == -1) {
        return -1;
      }
    } /* Successful and target died, don't cast again. */

    if (IS_SET(SINFO.routines, MAG_AFFECTS)) {
      Magic.magAffects(level, caster, cvict, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_UNAFFECTS)) {
      Magic.magUnaffects(level, caster, cvict, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_POINTS)) {
      Magic.magPoints(level, caster, cvict, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_ALTER_OBJS)) {
      Magic.magAlterObjs(level, caster, ovict, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_GROUPS)) {
      Magic.magGroups(level, caster, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_MASSES)) {
      Magic.magMasses(level, caster, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_AREAS)) {
      Magic.magAreas(level, caster, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_SUMMONS)) {
      Magic.magSummons(level, caster, ovict, spellnum, savetype);
    }

    if (IS_SET(SINFO.routines, MAG_CREATIONS)) {
      Magic.magCreations(level, caster, spellnum);
    }

    if (IS_SET(SINFO.routines, MAG_MANUAL))
    /* MANUAL_SPELL(spellname) is spellname(level, caster, cvict, ovict) */
    {
      switch (spellnum) {
        case SPELL_CHARM:
          SpellFns.spellCharm(level, caster, cvict, ovict);
          break;
        case SPELL_CREATE_WATER:
          SpellFns.spellCreateWater(level, caster, cvict, ovict);
          break;
        case SPELL_DETECT_POISON:
          SpellFns.spellDetectPoison(level, caster, cvict, ovict);
          break;
        case SPELL_ENCHANT_WEAPON:
          SpellFns.spellEnchantWeapon(level, caster, cvict, ovict);
          break;
        case SPELL_IDENTIFY:
          SpellFns.spellIdentify(level, caster, cvict, ovict);
          break;
        case SPELL_LOCATE_OBJECT:
          SpellFns.spellLocateObject(level, caster, cvict, ovict);
          break;
        case SPELL_SUMMON:
          SpellFns.spellSummon(level, caster, cvict, ovict);
          break;
        case SPELL_WORD_OF_RECALL:
          SpellFns.spellRecall(level, caster, cvict, ovict);
          break;
        case SPELL_TELEPORT:
          SpellFns.spellTeleport(level, caster, cvict, ovict);
          break;
        default:
          break;
      }
    }

    return 1;
  }

  /*
   * mag_objectmagic: This is the entry-point for all magic items.  This should
   * only be called by the 'quaff', 'use', 'recite', etc. routines.
   *
   * For reference, object values 0-3:
   * staff  - [0] level [1] max charges [2] num charges [3] spell num
   * wand   - [0] level [1] max charges [2] num charges [3] spell num
   * scroll - [0] level [1] spell num [2] spell num [3] spell num
   * potion - [0] level [1] spell num [2] spell num [3] spell num
   *
   * Staves and wands will default to level 14 if the level is not specified;
   * the DikuMUD format did not specify staff and wand levels in the world
   * files (this is a CircleMUD enhancement).
   */
  public static void magObjectmagic(CharData ch, ObjData obj, String argument) {
    StringBuilder argb = new StringBuilder();
    int i;
    int k;
    CharData[] tch = new CharData[1];
    CharData nextTch;
    ObjData[] tobj = new ObjData[1];

    Interpreter.oneArgument(argument, argb);
    String arg = argb.toString();

    k =
        Handler.genericFind(
            arg,
            Handler.FIND_CHAR_ROOM
                | Handler.FIND_OBJ_INV
                | Handler.FIND_OBJ_ROOM
                | Handler.FIND_OBJ_EQUIP,
            ch,
            tch,
            tobj);

    switch (obj.getType()) {
      case STAFF:
        Comm.act("You tap $p three times on the ground.", false, ch, obj, null, Comm.TO_CHAR);
        if (obj.getActionDescription() != null) {
          Comm.act(obj.getActionDescription(), false, ch, obj, null, Comm.TO_ROOM);
        } else {
          Comm.act("$n taps $p three times on the ground.", false, ch, obj, null, Comm.TO_ROOM);
        }

        if (obj.getVal(2) <= 0) {
          Comm.sendToChar(ch, "It seems powerless.\r\n");
          Comm.act("Nothing seems to happen.", false, ch, obj, null, Comm.TO_ROOM);
        } else {
          obj.setVal(2, obj.getVal(2) - 1);
          ch.setWaitState(PULSE_VIOLENCE);
          /* Level to cast spell at. */
          k = obj.getVal(0) != 0 ? obj.getVal(0) : DEFAULT_STAFF_LVL;

          /*
           * Problem : Area/mass spells on staves can cause crashes.
           * Solution: Remove the special nature of area/mass spells on staves.
           * Problem : People like that behavior.
           * Solution: We special case the area/mass spells here.
           */
          if (HAS_SPELL_ROUTINE(obj.getVal(3), MAG_MASSES | MAG_AREAS)) {
            for (i = 0, tch[0] = game.world[ch.getInRoom()].getPeople();
                tch[0] != null;
                tch[0] = tch[0].getNextInRoom()) {
              i++;
            }
            while (i-- > 0) {
              callMagic(ch, null, null, obj.getVal(3), k, CAST_STAFF);
            }
          } else {
            for (tch[0] = game.world[ch.getInRoom()].getPeople();
                tch[0] != null;
                tch[0] = nextTch) {
              nextTch = tch[0].getNextInRoom();
              if (ch != tch[0]) {
                callMagic(ch, tch[0], null, obj.getVal(3), k, CAST_STAFF);
              }
            }
          }
        }
        break;
      case WAND:
        if (k == Handler.FIND_CHAR_ROOM) {
          if (tch[0] == ch) {
            Comm.act("You point $p at yourself.", false, ch, obj, null, Comm.TO_CHAR);
            Comm.act("$n points $p at $mself.", false, ch, obj, null, Comm.TO_ROOM);
          } else {
            Comm.act("You point $p at $N.", false, ch, obj, tch[0], Comm.TO_CHAR);
            if (obj.getActionDescription() != null) {
              Comm.act(obj.getActionDescription(), false, ch, obj, tch[0], Comm.TO_ROOM);
            } else {
              Comm.act("$n points $p at $N.", true, ch, obj, tch[0], Comm.TO_ROOM);
            }
          }
        } else if (tobj[0] != null) {
          Comm.act("You point $p at $P.", false, ch, obj, tobj[0], Comm.TO_CHAR);
          if (obj.getActionDescription() != null) {
            Comm.act(obj.getActionDescription(), false, ch, obj, tobj[0], Comm.TO_ROOM);
          } else {
            Comm.act("$n points $p at $P.", true, ch, obj, tobj[0], Comm.TO_ROOM);
          }
        } else if (IS_SET(spellInfo[obj.getVal(3)].routines, MAG_AREAS | MAG_MASSES)) {
          /* Wands with area spells don't need to be pointed. */
          Comm.act("You point $p outward.", false, ch, obj, null, Comm.TO_CHAR);
          Comm.act("$n points $p outward.", true, ch, obj, null, Comm.TO_ROOM);
        } else {
          Comm.act("At what should $p be pointed?", false, ch, obj, null, Comm.TO_CHAR);
          return;
        }

        if (obj.getVal(2) <= 0) {
          Comm.sendToChar(ch, "It seems powerless.\r\n");
          Comm.act("Nothing seems to happen.", false, ch, obj, null, Comm.TO_ROOM);
          return;
        }
        obj.setVal(2, obj.getVal(2) - 1);
        ch.setWaitState(PULSE_VIOLENCE);
        if (obj.getVal(0) != 0) {
          callMagic(ch, tch[0], tobj[0], obj.getVal(3), obj.getVal(0), CAST_WAND);
        } else {
          callMagic(ch, tch[0], tobj[0], obj.getVal(3), DEFAULT_WAND_LVL, CAST_WAND);
        }
        break;
      case SCROLL:
        if (arg.length() != 0) {
          if (k == 0) {
            Comm.act(
                "There is nothing to here to affect with $p.", false, ch, obj, null, Comm.TO_CHAR);
            return;
          }
        } else {
          tch[0] = ch;
        }

        Comm.act("You recite $p which dissolves.", true, ch, obj, null, Comm.TO_CHAR);
        if (obj.getActionDescription() != null) {
          Comm.act(obj.getActionDescription(), false, ch, obj, null, Comm.TO_ROOM);
        } else {
          Comm.act("$n recites $p.", false, ch, obj, null, Comm.TO_ROOM);
        }

        ch.setWaitState(PULSE_VIOLENCE);
        for (i = 1; i <= 3; i++) {
          if (callMagic(ch, tch[0], tobj[0], obj.getVal(i), obj.getVal(0), CAST_SCROLL) <= 0) {
            break;
          }
        }

        if (obj != null) {
          Handler.extractObj(obj);
        }
        break;
      case POTION:
        tch[0] = ch;
        Comm.act("You quaff $p.", false, ch, obj, null, Comm.TO_CHAR);
        if (obj.getActionDescription() != null) {
          Comm.act(obj.getActionDescription(), false, ch, obj, null, Comm.TO_ROOM);
        } else {
          Comm.act("$n quaffs $p.", true, ch, obj, null, Comm.TO_ROOM);
        }

        ch.setWaitState(PULSE_VIOLENCE);
        for (i = 1; i <= 3; i++) {
          if (callMagic(ch, ch, null, obj.getVal(i), obj.getVal(0), CAST_POTION) <= 0) {
            break;
          }
        }

        if (obj != null) {
          Handler.extractObj(obj);
        }
        break;
      default:
        Utils.log("SYSERR: Unknown object_type %d in mag_objectmagic.", obj.getType());
        break;
    }
  }

  /*
   * cast_spell is used generically to cast any spoken spell, assuming we
   * already have the target char/obj and spell number.  It checks all
   * restrictions, etc., prints the words, etc.
   *
   * Entry point for NPC casts.  Recommended entry point for spells cast
   * by NPCs via specprocs.
   */
  public static int castSpell(CharData ch, CharData tch, ObjData tobj, int spellnum) {
    if (spellnum < 0 || spellnum > TOP_SPELL_DEFINE) {
      Utils.log("SYSERR: cast_spell trying to call spellnum %d/%d.", spellnum, TOP_SPELL_DEFINE);
      return 0;
    }

    SpellInfoType SINFO = spellInfo[spellnum];

    if (ch.getPos().isBelow(SINFO.minPosition)) {
      switch (ch.getPos()) {
        case SLEEPING:
          Comm.sendToChar(ch, "You dream about great magical powers.\r\n");
          break;
        case RESTING:
          Comm.sendToChar(ch, "You cannot concentrate while resting.\r\n");
          break;
        case SITTING:
          Comm.sendToChar(ch, "You can't do this sitting!\r\n");
          break;
        case FIGHTING:
          Comm.sendToChar(ch, "Impossible!  You can't concentrate enough!\r\n");
          break;
        default:
          Comm.sendToChar(ch, "You can't do much of anything like this!\r\n");
          break;
      }
      return 0;
    }
    if (ch.isAffectFlagged(AffectFlag.CHARM) && (ch.getMaster() == tch)) {
      Comm.sendToChar(ch, "You are afraid you might hurt your master!\r\n");
      return 0;
    }
    if ((tch != ch) && IS_SET(SINFO.targets, TAR_SELF_ONLY)) {
      Comm.sendToChar(ch, "You can only cast this spell upon yourself!\r\n");
      return 0;
    }
    if ((tch == ch) && IS_SET(SINFO.targets, TAR_NOT_SELF)) {
      Comm.sendToChar(ch, "You cannot cast this spell upon yourself!\r\n");
      return 0;
    }
    if (IS_SET(SINFO.routines, MAG_GROUPS) && !ch.isAffectFlagged(AffectFlag.GROUP)) {
      Comm.sendToChar(ch, "You can't cast this spell if you're not in a group!\r\n");
      return 0;
    }
    Comm.sendToChar(ch, "%s", Config.OK);
    saySpell(ch, spellnum, tch, tobj);

    return callMagic(ch, tch, tobj, spellnum, ch.getLevel(), CAST_SPELL);
  }

  /*
   * do_cast is the entry point for PC-casted spells.  It parses the arguments,
   * determines the spell number and finds a target, throws the die to see if
   * the spell can be cast, checks for sufficient mana and subtracts it, and
   * passes control to cast_spell().
   */
  public static void doCast(CharData ch, String argument, Command cmd, int subcmd) {
    CharData tch = null;
    ObjData tobj = null;
    String s;
    String t;
    int mana;
    int spellnum;
    int i;
    boolean target = false;

    if (ch.isNpc()) {
      return;
    }

    /*
     * strtok() emulation: get: blank, spell name, target name.
     * The delimiter is the quote; the final strtok(NULL, "\0") has an empty
     * delimiter set and so returns the rest of the line (or NULL if empty).
     */
    int len = argument.length();
    int p = 0;
    while (p < len && argument.charAt(p) == '\'') {
      p++;
    }
    if (p >= len) {
      Comm.sendToChar(ch, "Cast what where?\r\n");
      return;
    }
    int q = argument.indexOf('\'', p);
    if (q < 0) {
      q = len;
    }
    p = q < len ? q + 1 : len;

    while (p < len && argument.charAt(p) == '\'') {
      p++;
    }
    if (p >= len) {
      Comm.sendToChar(ch, "Spell names must be enclosed in the Holy Magic Symbols: '\r\n");
      return;
    }
    q = argument.indexOf('\'', p);
    if (q < 0) {
      q = len;
    }
    s = argument.substring(p, q);
    p = q < len ? q + 1 : len;
    t = p < len ? argument.substring(p) : null;

    /* spellnum = search_block(s, spells, 0); */
    spellnum = findSkillNum(s);

    if ((spellnum < 1) || (spellnum > MAX_SPELLS)) {
      Comm.sendToChar(ch, "Cast what?!?\r\n");
      return;
    }
    SpellInfoType SINFO = spellInfo[spellnum];
    if (ch.getLevel() < SINFO.minLevel[ch.getCharClass().value()]) {
      Comm.sendToChar(ch, "You do not know that spell!\r\n");
      return;
    }
    if (ch.getSkill(spellnum) == 0) {
      Comm.sendToChar(ch, "You are unfamiliar with that spell.\r\n");
      return;
    }
    /* Find the target */
    if (t != null) {
      StringBuilder first = new StringBuilder();
      Interpreter.oneArgument(t, first);
      t = Interpreter.skipSpaces(first.toString());
    }
    if (IS_SET(SINFO.targets, TAR_IGNORE)) {
      target = true;
    } else if (t != null && t.length() != 0) {
      if (!target && (IS_SET(SINFO.targets, TAR_CHAR_ROOM))) {
        if ((tch = Handler.getCharVis(ch, t, null, Handler.FIND_CHAR_ROOM)) != null) {
          target = true;
        }
      }
      if (!target && IS_SET(SINFO.targets, TAR_CHAR_WORLD)) {
        if ((tch = Handler.getCharVis(ch, t, null, Handler.FIND_CHAR_WORLD)) != null) {
          target = true;
        }
      }

      if (!target && IS_SET(SINFO.targets, TAR_OBJ_INV)) {
        if ((tobj = Handler.getObjInListVis(ch, t, null, ch.getCarrying())) != null) {
          target = true;
        }
      }

      if (!target && IS_SET(SINFO.targets, TAR_OBJ_EQUIP)) {
        for (i = 0; !target && i < NUM_WEARS; i++) {
          if (ch.getEq(i) != null && Handler.isname(t, ch.getEq(i).getName()) != 0) {
            tobj = ch.getEq(i);
            target = true;
          }
        }
      }
      if (!target && IS_SET(SINFO.targets, TAR_OBJ_ROOM)) {
        if ((tobj = Handler.getObjInListVis(ch, t, null, game.world[ch.getInRoom()].getContents()))
            != null) {
          target = true;
        }
      }

      if (!target && IS_SET(SINFO.targets, TAR_OBJ_WORLD)) {
        if ((tobj = Handler.getObjVis(ch, t, null)) != null) {
          target = true;
        }
      }

    } else {
      /* if target string is empty */
      if (!target && IS_SET(SINFO.targets, TAR_FIGHT_SELF)) {
        if (ch.getFighting() != null) {
          tch = ch;
          target = true;
        }
      }
      if (!target && IS_SET(SINFO.targets, TAR_FIGHT_VICT)) {
        if (ch.getFighting() != null) {
          tch = ch.getFighting();
          target = true;
        }
      }
      /* if no target specified, and the spell isn't violent, default to self */
      if (!target && IS_SET(SINFO.targets, TAR_CHAR_ROOM) && !SINFO.violent) {
        tch = ch;
        target = true;
      }
      if (!target) {
        Comm.sendToChar(
            ch,
            "Upon %s should the spell be cast?\r\n",
            IS_SET(SINFO.targets, TAR_OBJ_ROOM | TAR_OBJ_INV | TAR_OBJ_WORLD | TAR_OBJ_EQUIP)
                ? "what"
                : "who");
        return;
      }
    }

    if (target && (tch == ch) && SINFO.violent) {
      Comm.sendToChar(
          ch, "You shouldn't cast that on yourself -- could be bad for your health!\r\n");
      return;
    }
    if (!target) {
      Comm.sendToChar(ch, "Cannot find the target of your spell!\r\n");
      return;
    }
    mana = magManacost(ch, spellnum);
    if ((mana > 0) && (ch.getMana() < mana) && (ch.getLevel() < LVL_IMMORT)) {
      Comm.sendToChar(ch, "You haven't the energy to cast that spell!\r\n");
      return;
    }

    /* You throws the dice and you takes your chances.. 101% is total failure */
    if (randNumber(0, 101) > ch.getSkill(spellnum)) {
      ch.setWaitState(PULSE_VIOLENCE);
      if (tch == null || !Fight.skillMessage(0, ch, tch, spellnum)) {
        Comm.sendToChar(ch, "You lost your concentration!\r\n");
      }
      if (mana > 0) {
        ch.setMana(Math.max(0, Math.min(ch.getMaxMana(), ch.getMana() - (mana / 2))));
      }
      if (SINFO.violent && tch != null && tch.isNpc()) {
        Fight.hit(tch, ch, TYPE_UNDEFINED);
      }
    } else {
      /* cast spell returns 1 on success; subtract mana & set waitstate */
      if (castSpell(ch, tch, tobj, spellnum) != 0) {
        ch.setWaitState(PULSE_VIOLENCE);
        if (mana > 0) {
          ch.setMana(Math.max(0, Math.min(ch.getMaxMana(), ch.getMana() - mana)));
        }
      }
    }
  }
}
