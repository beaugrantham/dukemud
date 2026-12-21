// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): spells.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: spells.h                                      Part of CircleMUD *
// *  Usage: header file: constants and fn prototypes for spell system       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;

/**
 * Port of CircleMUD 3.1 spells.h (constants, spell_info_type, prototypes). The spell routines
 * themselves arrive with magic.c / spells.c / spell_parser.c.
 */
public final class Spells {
  private Spells() {}

  public static final int DEFAULT_STAFF_LVL = 12;
  public static final int DEFAULT_WAND_LVL = 12;
  public static final int CAST_UNDEFINED = (-1);
  public static final int CAST_SPELL = 0;
  public static final int CAST_POTION = 1;
  public static final int CAST_WAND = 2;
  public static final int CAST_STAFF = 3;
  public static final int CAST_SCROLL = 4;
  public static final int MAG_DAMAGE = (1 << 0);
  public static final int MAG_AFFECTS = (1 << 1);
  public static final int MAG_UNAFFECTS = (1 << 2);
  public static final int MAG_POINTS = (1 << 3);
  public static final int MAG_ALTER_OBJS = (1 << 4);
  public static final int MAG_GROUPS = (1 << 5);
  public static final int MAG_MASSES = (1 << 6);
  public static final int MAG_AREAS = (1 << 7);
  public static final int MAG_SUMMONS = (1 << 8);
  public static final int MAG_CREATIONS = (1 << 9);
  public static final int MAG_MANUAL = (1 << 10);
  public static final int TYPE_UNDEFINED = (-1);
  public static final int SPELL_RESERVED_DBC = 0; /* SKILL NUMBER ZERO -- RESERVED */
  public static final int SPELL_ARMOR = 1; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_TELEPORT = 2; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_BLESS = 3; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_BLINDNESS = 4; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_BURNING_HANDS = 5; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CALL_LIGHTNING = 6; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CHARM = 7; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CHILL_TOUCH = 8; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CLONE = 9; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_COLOR_SPRAY = 10; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CONTROL_WEATHER = 11; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CREATE_FOOD = 12; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CREATE_WATER = 13; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CURE_BLIND = 14; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CURE_CRITIC = 15; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CURE_LIGHT = 16; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_CURSE = 17; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DETECT_ALIGN = 18; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DETECT_INVIS = 19; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DETECT_MAGIC = 20; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DETECT_POISON = 21; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DISPEL_EVIL = 22; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_EARTHQUAKE = 23; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_ENCHANT_WEAPON = 24; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_ENERGY_DRAIN = 25; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_FIREBALL = 26; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_HARM = 27; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_HEAL = 28; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_INVISIBLE = 29; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_LIGHTNING_BOLT = 30; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_LOCATE_OBJECT = 31; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_MAGIC_MISSILE = 32; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_POISON = 33; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_PROT_FROM_EVIL = 34; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_REMOVE_CURSE = 35; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_SANCTUARY = 36; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_SHOCKING_GRASP = 37; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_SLEEP = 38; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_STRENGTH = 39; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_SUMMON = 40; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_VENTRILOQUATE = 41; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_WORD_OF_RECALL = 42; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_REMOVE_POISON = 43; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_SENSE_LIFE = 44; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_ANIMATE_DEAD = 45; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_DISPEL_GOOD = 46; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_GROUP_ARMOR = 47; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_GROUP_HEAL = 48; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_GROUP_RECALL = 49; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_INFRAVISION = 50; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_WATERWALK = 51; /* Reserved Skill[] DO NOT CHANGE */
  public static final int MAX_SPELLS = 130;
  public static final int SKILL_BACKSTAB = 131; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_BASH = 132; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_HIDE = 133; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_KICK = 134; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_PICK_LOCK = 135; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_RESCUE = 137; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_SNEAK = 138; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_STEAL = 139; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SKILL_TRACK = 140; /* Reserved Skill[] DO NOT CHANGE */
  public static final int SPELL_IDENTIFY = 201;
  public static final int SPELL_FIRE_BREATH = 202;
  public static final int SPELL_GAS_BREATH = 203;
  public static final int SPELL_FROST_BREATH = 204;
  public static final int SPELL_ACID_BREATH = 205;
  public static final int SPELL_LIGHTNING_BREATH = 206;
  public static final int TOP_SPELL_DEFINE = 299;
  public static final int TYPE_HIT = 300;
  public static final int TYPE_STING = 301;
  public static final int TYPE_WHIP = 302;
  public static final int TYPE_SLASH = 303;
  public static final int TYPE_BITE = 304;
  public static final int TYPE_BLUDGEON = 305;
  public static final int TYPE_CRUSH = 306;
  public static final int TYPE_POUND = 307;
  public static final int TYPE_CLAW = 308;
  public static final int TYPE_MAUL = 309;
  public static final int TYPE_THRASH = 310;
  public static final int TYPE_PIERCE = 311;
  public static final int TYPE_BLAST = 312;
  public static final int TYPE_PUNCH = 313;
  public static final int TYPE_STAB = 314;
  public static final int TYPE_SUFFERING = 399;
  public static final int SAVING_PARA = 0;
  public static final int SAVING_ROD = 1;
  public static final int SAVING_PETRI = 2;
  public static final int SAVING_BREATH = 3;
  public static final int SAVING_SPELL = 4;
  public static final int TAR_IGNORE = (1 << 0);
  public static final int TAR_CHAR_ROOM = (1 << 1);
  public static final int TAR_CHAR_WORLD = (1 << 2);
  public static final int TAR_FIGHT_SELF = (1 << 3);
  public static final int TAR_FIGHT_VICT = (1 << 4);
  public static final int TAR_SELF_ONLY = (1 << 5); /* Only a check, use with i.e. TAR_CHAR_ROOM */
  public static final int TAR_NOT_SELF = (1 << 6); /* Only a check, use with i.e. TAR_CHAR_ROOM */
  public static final int TAR_OBJ_INV = (1 << 7);
  public static final int TAR_OBJ_ROOM = (1 << 8);
  public static final int TAR_OBJ_WORLD = (1 << 9);
  public static final int TAR_OBJ_EQUIP = (1 << 10);
  public static final int SPELL_TYPE_SPELL = 0;
  public static final int SPELL_TYPE_POTION = 1;
  public static final int SPELL_TYPE_WAND = 2;
  public static final int SPELL_TYPE_STAFF = 3;
  public static final int SPELL_TYPE_SCROLL = 4;

  public static class SpellInfoType {
    public int minPosition; /* Position for caster  */
    public int manaMin; /* Min amount of mana used by a spell (highest lev) */
    public int manaMax; /* Max amount of mana used by a spell (lowest lev) */
    public int manaChange; /* Change in mana used by spell from lev to lev */
    public int[] minLevel = new int[Structs.NUM_CLASSES];
    public int routines;
    public int violent; /* byte */
    public int targets; /* See below for use with TAR_XXX  */
    public String name; /* Input size not limited. Originates from string constants. */
    public String wearOffMsg; /* Input size not limited. Originates from string constants. */
  }

  /* Possible Targets:
     bit 0 : IGNORE TARGET
     bit 1 : PC/NPC in room
     bit 2 : PC/NPC in world
     bit 3 : Object held
     bit 4 : Object in inventory
     bit 5 : Object in room
     bit 6 : Object in world
     bit 7 : If fighting, and no argument, select tar_char as self
     bit 8 : If fighting, and no argument, select tar_char as victim (fighting)
     bit 9 : If no argument, select self, if argument check that it IS self.
  */

  /* Attacktypes with grammar */
  public static class AttackHitType {
    public String singular;
    public String plural;

    public AttackHitType() {}

    public AttackHitType(String singular, String plural) {
      this.singular = singular;
      this.plural = plural;
    }
  }

  /**
   * ASPELL(spellname): void spellname(int level, struct char_data *ch, struct char_data *victim,
   * struct obj_data *obj)
   */
  public interface Aspell {
    void call(int level, CharData ch, CharData victim, ObjData obj);
  }

  /* MANUAL_SPELL(spellname) is a call-site macro; ported at its use in magic.c. */

  /* Prototypes (find_skill_num, mag_damage, ..., skill_name) are defined by the .c ports. */
}
