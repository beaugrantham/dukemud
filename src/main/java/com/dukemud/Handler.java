// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): handler.c, handler.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: handler.c                                     Part of CircleMUD *
// *  Usage: internal funcs: moving and finding chars/objs                   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: handler.h                                     Part of CircleMUD *
// *  Usage: header file: prototypes of handling and utility functions       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Db.atoi;
import static com.dukemud.Db.createObj;
import static com.dukemud.Db.freeChar;
import static com.dukemud.Db.freeObj;
import static com.dukemud.Db.saveChar;
import static com.dukemud.Game.game;
import static com.dukemud.Spells.SAVING_BREATH;
import static com.dukemud.Spells.SAVING_PARA;
import static com.dukemud.Spells.SAVING_PETRI;
import static com.dukemud.Spells.SAVING_ROD;
import static com.dukemud.Spells.SAVING_SPELL;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.IS_SET;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.SECS_PER_MUD_YEAR;
import static com.dukemud.Utils.coreDump;
import static com.dukemud.Utils.dieFollower;
import static com.dukemud.Utils.exit;
import static com.dukemud.Utils.isalpha;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strlcpyCopy;

import com.dukemud.Structs.IntRef;
import com.dukemud.Structs.StrRef;
import com.dukemud.act.ActWizard;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ExtraDescrData;
import com.dukemud.model.ObjData;
import com.dukemud.model.RoomData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/**
 * Port of CircleMUD 3.1 handler.h / handler.c.
 *
 * <p>Pointer-to-pointer / pointer-to-int parameters become StrRef / IntRef / one-element arrays.
 */
public final class Handler {
  private Handler() {}

  /* find all dots */
  public static final int FIND_INDIV = 0;
  public static final int FIND_ALL = 1;
  public static final int FIND_ALLDOT = 2;
  /* Generic Find */
  public static final int FIND_CHAR_ROOM = (1 << 0);
  public static final int FIND_CHAR_WORLD = (1 << 1);
  public static final int FIND_OBJ_INV = (1 << 2);
  public static final int FIND_OBJ_ROOM = (1 << 3);
  public static final int FIND_OBJ_WORLD = (1 << 4);
  public static final int FIND_OBJ_EQUIP = (1 << 5);

  public static String fname(String namelist) {
    StringBuilder holder = new StringBuilder();
    for (int i = 0; i < namelist.length(); i++) {
      char c = namelist.charAt(i);
      if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) /* isalpha() in the C locale */ {
        break;
      }
      if (holder.length() >= 29) /* static char holder[30] */ {
        break;
      }
      holder.append(c);
    }
    return holder.toString();
  }

  /* extractions_pending lives in handler.c / db.c's extern list */

  public static int isname(String str, String namelist) {
    int curname = 0;
    int curstr;
    int nl = namelist.length();

    for (; ; ) {
      for (curstr = 0; ; curstr++, curname++) {
        char cs = curstr < str.length() ? str.charAt(curstr) : 0;
        char cn = curname < nl ? namelist.charAt(curname) : 0;
        if (cs == 0 && !isalpha(cn)) {
          return 1;
        }

        if (cn == 0) {
          return 0;
        }

        if (cs == 0 || cn == ' ') {
          break;
        }

        if (LOWER(cs) != LOWER(cn)) {
          break;
        }
      }

      /* skip to next name */
      while (curname < nl && isalpha(namelist.charAt(curname))) {
        curname++;
      }
      if (curname >= nl) {
        return 0;
      }
      curname++; /* first char of new name */
    }
  }

  public static void affectModify(
      CharData ch, ApplyType loc, int mod, Flags<AffectFlag> bitv, boolean add) {
    /* byte loc, sbyte mod: callers pass values that fit */
    mod = (byte) mod;
    if (add) {
      ch.affectFlags(ch.affectFlags().with(bitv));
    } else {
      ch.affectFlags(ch.affectFlags().without(bitv));
      mod = -mod;
    }

    switch (loc) {
      case NONE:
        break;

      case STR:
        ch.setStr(ch.getStr() + mod);
        break;
      case DEX:
        ch.setDex(ch.getDex() + mod);
        break;
      case INT:
        ch.setInt(ch.getInt() + mod);
        break;
      case WIS:
        ch.setWis(ch.getWis() + mod);
        break;
      case CON:
        ch.setCon(ch.getCon() + mod);
        break;
      case CHA:
        ch.setCha(ch.getCha() + mod);
        break;

      case CLASS:
        /* ??? GET_CLASS(ch) += mod; */
        break;

      case LEVEL:
        /* ??? GET_LEVEL(ch) += mod; */
        break;

      case AGE:
        ch.getPlayer()
            .getTime()
            .setBirth(ch.getPlayer().getTime().getBirth() - ((long) mod * SECS_PER_MUD_YEAR));
        break;

      case CHAR_WEIGHT:
        ch.setWeight(ch.getWeight() + mod);
        break;

      case CHAR_HEIGHT:
        ch.setHeight(ch.getHeight() + mod);
        break;

      case MANA:
        ch.setMaxMana(ch.getMaxMana() + mod);
        break;

      case HIT:
        ch.setMaxHit(ch.getMaxHit() + mod);
        break;

      case MOVE:
        ch.setMaxMove(ch.getMaxMove() + mod);
        break;

      case GOLD:
        break;

      case EXP:
        break;

      case AC:
        ch.setAc(ch.getAc() + mod);
        break;

      case HITROLL:
        ch.setHitroll(ch.getHitroll() + mod);
        break;

      case DAMROLL:
        ch.setDamroll(ch.getDamroll() + mod);
        break;

      case SAVING_PARA:
        ch.setSave(SAVING_PARA, ch.getSave(SAVING_PARA) + mod);
        break;

      case SAVING_ROD:
        ch.setSave(SAVING_ROD, ch.getSave(SAVING_ROD) + mod);
        break;

      case SAVING_PETRI:
        ch.setSave(SAVING_PETRI, ch.getSave(SAVING_PETRI) + mod);
        break;

      case SAVING_BREATH:
        ch.setSave(SAVING_BREATH, ch.getSave(SAVING_BREATH) + mod);
        break;

      case SAVING_SPELL:
        ch.setSave(SAVING_SPELL, ch.getSave(SAVING_SPELL) + mod);
        break;

      default:
        log("SYSERR: Unknown apply adjust %d attempt (%s, affect_modify).", loc, "handler.c");
        break;
    } /* switch */
  }

  /* This updates a character by subtracting everything he is affected by */
  /* restoring original abilities, and then affecting all again           */
  public static void affectTotal(CharData ch) {
    AffectedType af;
    int i;
    int j;

    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        for (j = 0; j < MAX_OBJ_AFFECT; j++) {
          affectModify(
              ch,
              ch.getEq(i).getAffected(j).getLocation(),
              ch.getEq(i).getAffected(j).getModifier(),
              ch.getEq(i).affectFlags(),
              false);
        }
      }
    }

    for (af = ch.getAffected(); af != null; af = af.getNext()) {
      affectModify(ch, af.getLocation(), af.getModifier(), af.flags(), false);
    }

    ch.setAffAbils(Db.copyAbils(ch.getRealAbils()));

    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        for (j = 0; j < MAX_OBJ_AFFECT; j++) {
          affectModify(
              ch,
              ch.getEq(i).getAffected(j).getLocation(),
              ch.getEq(i).getAffected(j).getModifier(),
              ch.getEq(i).affectFlags(),
              true);
        }
      }
    }

    for (af = ch.getAffected(); af != null; af = af.getNext()) {
      affectModify(ch, af.getLocation(), af.getModifier(), af.flags(), true);
    }

    /* Make certain values are between 0..25, not < 0 and not > 25! */

    i = (ch.isNpc() || ch.getLevel() >= LVL_GRGOD) ? 25 : 18;

    ch.setDex(MAX(0, MIN(ch.getDex(), i)));
    ch.setInt(MAX(0, MIN(ch.getInt(), i)));
    ch.setWis(MAX(0, MIN(ch.getWis(), i)));
    ch.setCon(MAX(0, MIN(ch.getCon(), i)));
    ch.setCha(MAX(0, MIN(ch.getCha(), i)));
    ch.setStr(MAX(0, ch.getStr()));

    if (ch.isNpc()) {
      ch.setStr(MIN(ch.getStr(), i));
    } else {
      if (ch.getStr() > 18) {
        i = ch.getAdd() + ((ch.getStr() - 18) * 10);
        ch.setAdd(MIN(i, 100));
        ch.setStr(18);
      }
    }
  }

  /* Insert an affect_type in a char_data structure
  Automatically sets apropriate bits and apply's */
  public static void affectToChar(CharData ch, AffectedType af) {
    AffectedType affectedAlloc = new AffectedType();

    affectedAlloc.setType(af.getType());
    affectedAlloc.setDuration(af.getDuration());
    affectedAlloc.setModifier(af.getModifier());
    affectedAlloc.setLocation(af.getLocation());
    affectedAlloc.setBitvector(af.getBitvector());
    affectedAlloc.setNext(ch.getAffected());
    ch.setAffected(affectedAlloc);

    affectModify(ch, af.getLocation(), af.getModifier(), af.flags(), true);
    affectTotal(ch);
  }

  /*
   * Remove an affected_type structure from a char (called when duration
   * reaches zero). Pointer *af must never be NIL!  Frees mem and calls
   * affect_location_apply
   */
  public static void affectRemove(CharData ch, AffectedType af) {
    AffectedType temp;

    if (ch.getAffected() == null) {
      coreDump();
      return;
    }

    affectModify(ch, af.getLocation(), af.getModifier(), af.flags(), false);
    /* REMOVE_FROM_LIST(af, ch->affected, next); */
    if (af == ch.getAffected()) {
      ch.setAffected(af.getNext());
    } else {
      temp = ch.getAffected();
      while (temp != null && temp.getNext() != af) {
        temp = temp.getNext();
      }
      if (temp != null) {
        temp.setNext(af.getNext());
      }
    }
    affectTotal(ch);
  }

  /* Call affect_remove with every spell of spelltype "skill" */
  public static void affectFromChar(CharData ch, int type) {
    AffectedType hjp;
    AffectedType next;

    for (hjp = ch.getAffected(); hjp != null; hjp = next) {
      next = hjp.getNext();
      if (hjp.getType() == type) {
        affectRemove(ch, hjp);
      }
    }
  }

  /*
   * Return TRUE if a char is affected by a spell (SPELL_XXX),
   * FALSE indicates not affected.
   */
  public static boolean affectedBySpell(CharData ch, int type) {
    AffectedType hjp;

    for (hjp = ch.getAffected(); hjp != null; hjp = hjp.getNext()) {
      if (hjp.getType() == type) {
        return true;
      }
    }

    return false;
  }

  public static void affectJoin(
      CharData ch,
      AffectedType af,
      boolean addDur,
      boolean avgDur,
      boolean addMod,
      boolean avgMod) {
    AffectedType hjp;
    AffectedType next;
    boolean found = false;

    for (hjp = ch.getAffected(); !found && hjp != null; hjp = next) {
      next = hjp.getNext();

      if ((hjp.getType() == af.getType()) && (hjp.getLocation() == af.getLocation())) {
        if (addDur) {
          af.setDuration(af.getDuration() + hjp.getDuration());
        }
        if (avgDur) {
          af.setDuration(af.getDuration() / 2);
        }

        if (addMod) {
          af.setModifier(af.getModifier() + hjp.getModifier());
        }
        if (avgMod) {
          af.setModifier(af.getModifier() / 2);
        }

        affectRemove(ch, hjp);
        affectToChar(ch, af);
        found = true;
      }
    }
    if (!found) {
      affectToChar(ch, af);
    }
  }

  /* move a player out of a room */
  public static void charFromRoom(CharData ch) {
    CharData temp;

    if (ch == null || ch.getInRoom() == NOWHERE) {
      log("SYSERR: NULL character or NOWHERE in %s, char_from_room", "handler.c");
      exit(1);
    }

    if (ch.getFighting() != null) {
      Fight.stopFighting(ch);
    }

    if (ch.getEq(WearPosition.LIGHT) != null) {
      if ((ch.getEq(WearPosition.LIGHT)).getType() == ItemType.LIGHT) {
        if ((ch.getEq(WearPosition.LIGHT)).getVal(2) != 0) /* Light is ON */ {
          game.world[ch.getInRoom()].setLight(game.world[ch.getInRoom()].getLight() - 1);
        }
      }
    }

    /* REMOVE_FROM_LIST(ch, world[IN_ROOM(ch)].people, next_in_room); */
    RoomData rm = game.world[ch.getInRoom()];
    if (ch == rm.getPeople()) {
      rm.setPeople(ch.getNextInRoom());
    } else {
      temp = rm.getPeople();
      while (temp != null && temp.getNextInRoom() != ch) {
        temp = temp.getNextInRoom();
      }
      if (temp != null) {
        temp.setNextInRoom(ch.getNextInRoom());
      }
    }
    ch.setInRoom(NOWHERE);
    ch.setNextInRoom(null);
  }

  /* place a character in a room */
  public static void charToRoom(CharData ch, int room) {
    if (ch == null || room == NOWHERE || room > game.topOfWorld) {
      log(
          "SYSERR: Illegal value(s) passed to char_to_room. (Room: %d/%d Ch: %p",
          room, game.topOfWorld, ch);
    } else {
      ch.setNextInRoom(game.world[room].getPeople());
      game.world[room].setPeople(ch);
      ch.setInRoom(room);

      if (ch.getEq(WearPosition.LIGHT) != null) {
        if ((ch.getEq(WearPosition.LIGHT)).getType() == ItemType.LIGHT) {
          if ((ch.getEq(WearPosition.LIGHT)).getVal(2) != 0) /* Light ON */ {
            game.world[room].setLight(game.world[room].getLight() + 1);
          }
        }
      }

      /* Stop fighting now, if we left. */
      if (ch.getFighting() != null && ch.getInRoom() != (ch.getFighting()).getInRoom()) {
        Fight.stopFighting(ch.getFighting());
        Fight.stopFighting(ch);
      }
    }
  }

  /* give an object to a char   */
  public static void objToChar(ObjData object, CharData ch) {
    if (object != null && ch != null) {
      object.setNextContent(ch.getCarrying());
      ch.setCarrying(object);
      object.setCarriedBy(ch);
      object.setInRoom(NOWHERE);
      ch.setCarryWeight(ch.getCarryWeight() + object.getWeight());
      ch.setCarryItems(ch.getCarryItems() + 1);

      /* set flag for crash-save system, but not on mobs! */
      if (!ch.isNpc()) {
        ch.setPlayerFlag(PlayerFlag.CRASH);
      }
    } else {
      log("SYSERR: NULL obj (%p) or char (%p) passed to obj_to_char.", object, ch);
    }
  }

  /* take an object from a char */
  public static void objFromChar(ObjData object) {
    ObjData temp;

    if (object == null) {
      log("SYSERR: NULL object passed to obj_from_char.");
      return;
    }
    /* REMOVE_FROM_LIST(object, object->carried_by->carrying, next_content); */
    CharData cb = object.getCarriedBy();
    if (object == cb.getCarrying()) {
      cb.setCarrying(object.getNextContent());
    } else {
      temp = cb.getCarrying();
      while (temp != null && temp.getNextContent() != object) {
        temp = temp.getNextContent();
      }
      if (temp != null) {
        temp.setNextContent(object.getNextContent());
      }
    }

    /* set flag for crash-save system, but not on mobs! */
    if (!object.getCarriedBy().isNpc()) {
      object.getCarriedBy().setPlayerFlag(PlayerFlag.CRASH);
    }

    object
        .getCarriedBy()
        .setCarryWeight(object.getCarriedBy().getCarryWeight() - object.getWeight());
    object.getCarriedBy().setCarryItems(object.getCarriedBy().getCarryItems() - 1);
    object.setCarriedBy(null);
    object.setNextContent(null);
  }

  /* Return the effect of a piece of armor in position eq_pos */
  public static int applyAc(CharData ch, WearPosition eqPos) {
    int factor;

    if (ch.getEq(eqPos) == null) {
      coreDump();
      return 0;
    }

    if (!((ch.getEq(eqPos)).getType() == ItemType.ARMOR)) {
      return 0;
    }

    switch (eqPos) {
      case BODY:
        factor = 3;
        break; /* 30% */
      case HEAD:
        factor = 2;
        break; /* 20% */
      case LEGS:
        factor = 2;
        break; /* 20% */
      default:
        factor = 1;
        break; /* all others 10% */
    }

    return factor * (ch.getEq(eqPos)).getVal(0);
  }

  public static boolean invalidAlign(CharData ch, ObjData obj) {
    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_EVIL) && ch.isEvil()) {
      return true;
    }
    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_GOOD) && ch.isGood()) {
      return true;
    }
    if (obj.isExtraFlagged(ObjExtraFlag.ANTI_NEUTRAL) && ch.isNeutral()) {
      return true;
    }
    return false;
  }

  public static void equipChar(CharData ch, ObjData obj, WearPosition pos) {
    int j;

    if (pos == null) {
      coreDump();
      return;
    }

    if (ch.getEq(pos) != null) {
      log("SYSERR: Char is already equipped: %s, %s", ch.getName(), obj.getShortDescription());
      return;
    }
    if (obj.getCarriedBy() != null) {
      log("SYSERR: EQUIP: Obj is carried_by when equip.");
      return;
    }
    if (obj.getInRoom() != NOWHERE) {
      log("SYSERR: EQUIP: Obj is in_room when equip.");
      return;
    }
    if (invalidAlign(ch, obj) || PlayerClass.invalidClass(ch, obj)) {
      Comm.act(
          "You are zapped by $p and instantly let go of it.", false, ch, obj, null, Comm.TO_CHAR);
      Comm.act(
          "$n is zapped by $p and instantly lets go of it.", false, ch, obj, null, Comm.TO_ROOM);
      /* Changed to drop in inventory instead of the ground. */
      objToChar(obj, ch);
      return;
    }

    ch.setEq(pos, obj);
    obj.setWornBy(ch);
    obj.setWornOn(pos.value());

    if (obj.getType() == ItemType.ARMOR) {
      ch.setAc(ch.getAc() - applyAc(ch, pos));
    }

    if (ch.getInRoom() != NOWHERE) {
      if (pos == WearPosition.LIGHT && obj.getType() == ItemType.LIGHT) {
        if (obj.getVal(2) != 0) /* if light is ON */ {
          game.world[ch.getInRoom()].setLight(game.world[ch.getInRoom()].getLight() + 1);
        }
      }
    } else {
      log("SYSERR: ch.getInRoom() = NOWHERE when equipping char %s.", ch.getName());
    }

    for (j = 0; j < MAX_OBJ_AFFECT; j++) {
      affectModify(
          ch,
          obj.getAffected(j).getLocation(),
          obj.getAffected(j).getModifier(),
          obj.affectFlags(),
          true);
    }

    affectTotal(ch);
  }

  public static ObjData unequipChar(CharData ch, WearPosition pos) {
    int j;
    ObjData obj;

    if (pos == null || ch.getEq(pos) == null) {
      coreDump();
      return null;
    }

    obj = ch.getEq(pos);
    obj.setWornBy(null);
    obj.setWornOn(-1);

    if (obj.getType() == ItemType.ARMOR) {
      ch.setAc(ch.getAc() + applyAc(ch, pos));
    }

    if (ch.getInRoom() != NOWHERE) {
      if (pos == WearPosition.LIGHT && obj.getType() == ItemType.LIGHT) {
        if (obj.getVal(2) != 0) /* if light is ON */ {
          game.world[ch.getInRoom()].setLight(game.world[ch.getInRoom()].getLight() - 1);
        }
      }
    } else {
      log("SYSERR: ch.getInRoom() = NOWHERE when unequipping char %s.", ch.getName());
    }

    ch.setEq(pos, null);

    for (j = 0; j < MAX_OBJ_AFFECT; j++) {
      affectModify(
          ch,
          obj.getAffected(j).getLocation(),
          obj.getAffected(j).getModifier(),
          obj.affectFlags(),
          false);
    }

    affectTotal(ch);

    return obj;
  }

  /* "2.sword": strips the "2." from name, returns 2 (1 if no dot, 0 if prefix not numeric) */
  public static int getNumber(StrRef name) {
    int i;
    String number;
    String nm = name.get();
    int ppos;

    if ((ppos = nm.indexOf('.')) >= 0) {
      number = strlcpyCopy(nm.substring(0, ppos), MAX_INPUT_LENGTH);
      name.set(nm.substring(ppos + 1));

      for (i = 0; i < number.length(); i++) {
        if (!isdigit(number.charAt(i))) {
          return 0;
        }
      }

      return atoi(number);
    }
    return 1;
  }

  /* a StrRef over a local String, for the "get_number(&name)" idiom */
  private static StrRef box(String s) {
    final String[] h = {s};
    return StrRef.of(() -> h[0], v -> h[0] = v);
  }

  /* Search a given list for an object number, and return a ptr to that obj */
  public static ObjData getObjInListNum(int num, ObjData list) {
    ObjData i;

    for (i = list; i != null; i = i.getNextContent()) {
      if (i.getRnum() == num) {
        return i;
      }
    }

    return null;
  }

  /* search the entire world for an object number, and return a pointer  */
  public static ObjData getObjNum(int nr) {
    ObjData i;

    for (i = game.objectList; i != null; i = i.getNext()) {
      if (i.getRnum() == nr) {
        return i;
      }
    }

    return null;
  }

  /* search a room for a char, and return a pointer if found..  */
  public static CharData getCharRoom(String name, IntRef number, int room) {
    CharData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    if (number.value == 0) {
      return null;
    }

    for (i = game.world[room].getPeople(); i != null && number.value != 0; i = i.getNextInRoom()) {
      if (isname(name, i.getPcName()) != 0) {
        if (--number.value == 0) {
          return i;
        }
      }
    }

    return null;
  }

  /* search all over the world for a char num, and return a pointer if found */
  public static CharData getCharNum(int nr) {
    CharData i;

    for (i = game.characterList; i != null; i = i.getNext()) {
      if (i.getMobRnum() == nr) {
        return i;
      }
    }

    return null;
  }

  /* put an object in a room */
  public static void objToRoom(ObjData object, int room) {
    if (object == null || room == NOWHERE || room > game.topOfWorld) {
      log(
          "SYSERR: Illegal value(s) passed to obj_to_room. (Room #%d/%d, obj %p)",
          room, game.topOfWorld, object);
    } else {
      object.setNextContent(game.world[room].getContents());
      game.world[room].setContents(object);
      object.setInRoom(room);
      object.setCarriedBy(null);
      if (game.world[room].isFlagged(RoomFlag.HOUSE)) {
        game.world[room].setFlag(RoomFlag.HOUSE_CRASH);
      }
    }
  }

  /* Take an object from a room */
  public static void objFromRoom(ObjData object) {
    ObjData temp;

    if (object == null || object.getInRoom() == NOWHERE) {
      log(
          "SYSERR: NULL object (%p) or obj not in a room (%d) passed to obj_from_room",
          object, object == null ? 0 : object.getInRoom());
      return;
    }

    /* REMOVE_FROM_LIST(object, world[IN_ROOM(object)].contents, next_content); */
    RoomData rm = game.world[object.getInRoom()];
    if (object == rm.getContents()) {
      rm.setContents(object.getNextContent());
    } else {
      temp = rm.getContents();
      while (temp != null && temp.getNextContent() != object) {
        temp = temp.getNextContent();
      }
      if (temp != null) {
        temp.setNextContent(object.getNextContent());
      }
    }

    if (game.world[object.getInRoom()].isFlagged(RoomFlag.HOUSE)) {
      game.world[object.getInRoom()].setFlag(RoomFlag.HOUSE_CRASH);
    }
    object.setInRoom(NOWHERE);
    object.setNextContent(null);
  }

  /* put an object in an object (quaint)  */
  public static void objToObj(ObjData obj, ObjData objTo) {
    ObjData tmpObj;

    if (obj == null || objTo == null || obj == objTo) {
      log(
          "SYSERR: NULL object (%p) or same source (%p) and target (%p) obj passed to obj_to_obj.",
          obj, obj, objTo);
      return;
    }

    obj.setNextContent(objTo.getContains());
    objTo.setContains(obj);
    obj.setInObj(objTo);

    for (tmpObj = obj.getInObj(); tmpObj.getInObj() != null; tmpObj = tmpObj.getInObj()) {
      tmpObj.setWeight(tmpObj.getWeight() + obj.getWeight());
    }

    /* top level object.  Subtract weight from inventory if necessary. */
    tmpObj.setWeight(tmpObj.getWeight() + obj.getWeight());
    if (tmpObj.getCarriedBy() != null) {
      tmpObj
          .getCarriedBy()
          .setCarryWeight(tmpObj.getCarriedBy().getCarryWeight() + obj.getWeight());
    }
  }

  /* remove an object from an object */
  public static void objFromObj(ObjData obj) {
    ObjData temp;
    ObjData objFrom;

    if (obj.getInObj() == null) {
      log("SYSERR: (%s): trying to illegally extract obj from obj.", "handler.c");
      return;
    }
    objFrom = obj.getInObj();
    /* REMOVE_FROM_LIST(obj, obj_from->contains, next_content); */
    if (obj == objFrom.getContains()) {
      objFrom.setContains(obj.getNextContent());
    } else {
      temp = objFrom.getContains();
      while (temp != null && temp.getNextContent() != obj) {
        temp = temp.getNextContent();
      }
      if (temp != null) {
        temp.setNextContent(obj.getNextContent());
      }
    }

    /* Subtract weight from containers container */
    for (temp = obj.getInObj(); temp.getInObj() != null; temp = temp.getInObj()) {
      temp.setWeight(temp.getWeight() - obj.getWeight());
    }

    /* Subtract weight from char that carries the object */
    temp.setWeight(temp.getWeight() - obj.getWeight());
    if (temp.getCarriedBy() != null) {
      temp.getCarriedBy().setCarryWeight(temp.getCarriedBy().getCarryWeight() - obj.getWeight());
    }

    obj.setInObj(null);
    obj.setNextContent(null);
  }

  /* Set all carried_by to point to new owner */
  public static void objectListNewOwner(ObjData list, CharData ch) {
    if (list != null) {
      objectListNewOwner(list.getContains(), ch);
      objectListNewOwner(list.getNextContent(), ch);
      list.setCarriedBy(ch);
    }
  }

  /* Extract an object from the world */
  public static void extractObj(ObjData obj) {
    ObjData temp;

    if (obj.getWornBy() != null) {
      if (unequipChar(obj.getWornBy(), WearPosition.fromValue(obj.getWornOn())) != obj) {
        log("SYSERR: Inconsistent worn_by and worn_on pointers!!");
      }
    }
    if (obj.getInRoom() != NOWHERE) {
      objFromRoom(obj);
    } else if (obj.getCarriedBy() != null) {
      objFromChar(obj);
    } else if (obj.getInObj() != null) {
      objFromObj(obj);
    }

    /* Get rid of the contents of the object, as well. */
    while (obj.getContains() != null) {
      extractObj(obj.getContains());
    }

    /* REMOVE_FROM_LIST(obj, object_list, next); */
    if (obj == game.objectList) {
      game.objectList = obj.getNext();
    } else {
      temp = game.objectList;
      while (temp != null && temp.getNext() != obj) {
        temp = temp.getNext();
      }
      if (temp != null) {
        temp.setNext(obj.getNext());
      }
    }

    if (obj.getRnum() != NOTHING) {
      game.objIndex[obj.getRnum()].setNumber(game.objIndex[obj.getRnum()].getNumber() - 1);
    }
    freeObj(obj);
  }

  public static void updateObject(ObjData obj, int use) {
    if (obj.getTimer() > 0) {
      obj.setTimer(obj.getTimer() - use);
    }
    if (obj.getContains() != null) {
      updateObject(obj.getContains(), use);
    }
    if (obj.getNextContent() != null) {
      updateObject(obj.getNextContent(), use);
    }
  }

  public static void updateCharObjects(CharData ch) {
    int i;

    if (ch.getEq(WearPosition.LIGHT) != null) {
      if ((ch.getEq(WearPosition.LIGHT)).getType() == ItemType.LIGHT) {
        if ((ch.getEq(WearPosition.LIGHT)).getVal(2) > 0) {
          i = (ch.getEq(WearPosition.LIGHT)).getVal(2) - 1;
          (ch.getEq(WearPosition.LIGHT)).setVal(2, i);
          if (i == 1) {
            Comm.sendToChar(ch, "Your light begins to flicker and fade.\r\n");
            Comm.act("$n's light begins to flicker and fade.", false, ch, null, null, Comm.TO_ROOM);
          } else if (i == 0) {
            Comm.sendToChar(ch, "Your light sputters out and dies.\r\n");
            Comm.act("$n's light sputters out and dies.", false, ch, null, null, Comm.TO_ROOM);
            game.world[ch.getInRoom()].setLight(game.world[ch.getInRoom()].getLight() - 1);
          }
        }
      }
    }

    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        updateObject(ch.getEq(i), 2);
      }
    }

    if (ch.getCarrying() != null) {
      updateObject(ch.getCarrying(), 1);
    }
  }

  /* Extract a ch completely from the world, and leave his stuff behind */
  public static void extractCharFinal(CharData ch) {
    CharData k;
    CharData temp;
    DescriptorData d;
    ObjData obj;
    int i;

    if (ch.getInRoom() == NOWHERE) {
      log(
          "SYSERR: NOWHERE extracting char %s. (%s, extract_char_final)",
          ch.getName(), "handler.c");
      exit(1);
    }

    /*
     * We're booting the character of someone who has switched so first we
     * need to stuff them back into their own body.  This will set ch->desc
     * we're checking below this loop to the proper value.
     */
    if (!ch.isNpc() && ch.getDesc() == null) {
      for (d = game.descriptorList; d != null; d = d.getNext()) {
        if (d.getOriginal() == ch) {
          ActWizard.doReturn(d.getCharacter(), null, null, 0);
          break;
        }
      }
    }

    if (ch.getDesc() != null) {
      /*
       * This time we're extracting the body someone has switched into
       * (not the body of someone switching as above) so we need to put
       * the switcher back to their own body.
       *
       * If this body is not possessed, the owner won't have a
       * body after the removal so dump them to the main menu.
       */
      if (ch.getDesc().getOriginal() != null) {
        ActWizard.doReturn(ch, null, null, 0);
      } else {
        /*
         * Now we boot anybody trying to log in with the same character, to
         * help guard against duping.  ConnectionState.DISCONNECT is used to close a
         * descriptor without extracting the d->character associated with it,
         * for being link-dead, so we want ConnectionState.CLOSE to clean everything up.
         * If we're here, we know it's a player so no IS_NPC check required.
         */
        for (d = game.descriptorList; d != null; d = d.getNext()) {
          if (d == ch.getDesc()) {
            continue;
          }
          if (d.getCharacter() != null && ch.getIdnum() == d.getCharacter().getIdnum()) {
            d.setState(ConnectionState.CLOSE);
          }
        }
        ch.getDesc().setState(ConnectionState.MENU);
        Comm.writeToOutput(ch.getDesc(), "%s", Config.MENU);
      }
    }

    /* On with the character's assets... */

    if (ch.getFollowers() != null || ch.getMaster() != null) {
      dieFollower(ch);
    }

    /* transfer objects to room, if any */
    while (ch.getCarrying() != null) {
      obj = ch.getCarrying();
      objFromChar(obj);
      objToRoom(obj, ch.getInRoom());
    }

    /* transfer equipment to room, if any */
    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        objToRoom(unequipChar(ch, WearPosition.fromValue(i)), ch.getInRoom());
      }
    }

    if (ch.getFighting() != null) {
      Fight.stopFighting(ch);
    }

    for (k = game.combatList; k != null; k = temp) {
      temp = k.getNextFighting();
      if (k.getFighting() == ch) {
        Fight.stopFighting(k);
      }
    }
    /* we can't forget the hunters either... */
    for (temp = game.characterList; temp != null; temp = temp.getNext()) {
      if (temp.getHunting() == ch) {
        temp.setHunting(null);
      }
    }

    charFromRoom(ch);

    if (ch.isNpc()) {
      if (ch.getMobRnum() != NOTHING) /* prototyped */ {
        game.mobIndex[ch.getMobRnum()].setNumber(game.mobIndex[ch.getMobRnum()].getNumber() - 1);
      }
      MobAct.clearMemory(ch);
    } else {
      saveChar(ch);
      ObjSave.crashDeleteCrashfile(ch);
    }

    /* If there's a descriptor, they're in the menu now. */
    if (ch.isNpc() || ch.getDesc() == null) {
      freeChar(ch);
    }
  }

  /*
   * Q: Why do we do this?
   * A: Because trying to iterate over the character
   *    list with 'ch = ch->next' does bad things if
   *    the current character happens to die. The
   *    trivial workaround of 'vict = next_vict'
   *    doesn't work if the _next_ person in the list
   *    gets killed, for example, by an area spell.
   *
   * Q: Why do we leave them on the character_list?
   * A: Because code doing 'vict = vict->next' would
   *    get really confused otherwise.
   */
  public static void extractChar(CharData ch) {
    if (ch.isNpc()) {
      ch.setMobFlag(MobFlag.NOTDEADYET);
    } else {
      ch.setPlayerFlag(PlayerFlag.NOTDEADYET);
    }

    game.extractionsPending++;
  }

  /*
   * I'm not particularly pleased with the MOB/PLR
   * hoops that have to be jumped through but it
   * hardly calls for a completely new variable.
   * Ideally it would be its own list, but that
   * would change the '->next' pointer, potentially
   * confusing some code. Ugh. -gg 3/15/2001
   *
   * NOTE: This doesn't handle recursive extractions.
   */
  public static void extractPendingChars() {
    CharData vict;
    CharData nextVict;
    CharData prevVict;

    if (game.extractionsPending < 0) {
      log("SYSERR: Negative (%d) extractions pending.", game.extractionsPending);
    }

    for (vict = game.characterList, prevVict = null;
        vict != null && game.extractionsPending != 0;
        vict = nextVict) {
      nextVict = vict.getNext();

      if (vict.isMobFlagged(MobFlag.NOTDEADYET)) {
        vict.removeMobFlag(MobFlag.NOTDEADYET);
      } else if (vict.isPlayerFlagged(PlayerFlag.NOTDEADYET)) {
        vict.removePlayerFlag(PlayerFlag.NOTDEADYET);
      } else {
        /* Last non-free'd character to continue chain from. */
        prevVict = vict;
        continue;
      }

      extractCharFinal(vict);
      game.extractionsPending--;

      if (prevVict != null) {
        prevVict.setNext(nextVict);
      } else {
        game.characterList = nextVict;
      }
    }

    if (game.extractionsPending > 0) {
      log("SYSERR: Couldn't find %d extractions as counted.", game.extractionsPending);
    }

    game.extractionsPending = 0;
  }

  /* ***********************************************************************
   * Here follows high-level versions of some earlier routines, ie functions*
   * which incorporate the actual player-data                               *.
   *********************************************************************** */

  public static CharData getPlayerVis(CharData ch, String name, IntRef number, int inroom) {
    CharData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    for (i = game.characterList; i != null; i = i.getNext()) {
      if (i.isNpc()) {
        continue;
      }
      if (inroom == FIND_CHAR_ROOM && i.getInRoom() != ch.getInRoom()) {
        continue;
      }
      if (strCmp(i.getPcName(), name) != 0) /* If not same, continue */ {
        continue;
      }
      if (!ch.canSee(i)) {
        continue;
      }
      if (--number.value != 0) {
        continue;
      }
      return i;
    }

    return null;
  }

  public static CharData getCharRoomVis(CharData ch, String name, IntRef number) {
    CharData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    /* JE 7/18/94 :-) :-) */
    if (strCmp(name, "self") == 0 || strCmp(name, "me") == 0) {
      return ch;
    }

    /* 0.<name> means PC with name */
    if (number.value == 0) {
      return getPlayerVis(ch, name, null, FIND_CHAR_ROOM);
    }

    for (i = game.world[ch.getInRoom()].getPeople();
        i != null && number.value != 0;
        i = i.getNextInRoom()) {
      if (isname(name, i.getPcName()) != 0) {
        if (ch.canSee(i)) {
          if (--number.value == 0) {
            return i;
          }
        }
      }
    }

    return null;
  }

  public static CharData getCharWorldVis(CharData ch, String name, IntRef number) {
    CharData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    if ((i = getCharRoomVis(ch, name, number)) != null) {
      return i;
    }

    if (number.value == 0) {
      return getPlayerVis(ch, name, null, 0);
    }

    for (i = game.characterList; i != null && number.value != 0; i = i.getNext()) {
      if (ch.getInRoom() == i.getInRoom()) {
        continue;
      }
      if (isname(name, i.getPcName()) == 0) {
        continue;
      }
      if (!ch.canSee(i)) {
        continue;
      }
      if (--number.value != 0) {
        continue;
      }

      return i;
    }
    return null;
  }

  public static CharData getCharVis(CharData ch, String name, IntRef number, int where) {
    if (where == FIND_CHAR_ROOM) {
      return getCharRoomVis(ch, name, number);
    } else if (where == FIND_CHAR_WORLD) {
      return getCharWorldVis(ch, name, number);
    } else {
      return null;
    }
  }

  public static ObjData getObjInListVis(CharData ch, String name, IntRef number, ObjData list) {
    ObjData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    if (number.value == 0) {
      return null;
    }

    for (i = list; i != null && number.value != 0; i = i.getNextContent()) {
      if (isname(name, i.getName()) != 0) {
        if (ch.canSeeObj(i)) {
          if (--number.value == 0) {
            return i;
          }
        }
      }
    }

    return null;
  }

  /* search the entire world for an object, and return a pointer  */
  public static ObjData getObjVis(CharData ch, String name, IntRef number) {
    ObjData i;

    if (number == null) {
      StrRef nm = box(name);
      number = new IntRef(getNumber(nm));
      name = nm.get();
    }

    if (number.value == 0) {
      return null;
    }

    /* scan items carried */
    if ((i = getObjInListVis(ch, name, number, ch.getCarrying())) != null) {
      return i;
    }

    /* scan room */
    if ((i = getObjInListVis(ch, name, number, game.world[ch.getInRoom()].getContents())) != null) {
      return i;
    }

    /* ok.. no luck yet. scan the entire obj list   */
    for (i = game.objectList; i != null && number.value != 0; i = i.getNext()) {
      if (isname(name, i.getName()) != 0) {
        if (ch.canSeeObj(i)) {
          if (--number.value == 0) {
            return i;
          }
        }
      }
    }

    return null;
  }

  public static ObjData getObjInEquipVis(
      CharData ch, String arg, IntRef number, ObjData[] equipment) {
    int j;

    if (number == null) {
      StrRef nm = box(arg);
      number = new IntRef(getNumber(nm));
      arg = nm.get();
    }

    if (number.value == 0) {
      return null;
    }

    for (j = 0; j < NUM_WEARS; j++) {
      if (equipment[j] != null
          && ch.canSeeObj(equipment[j])
          && isname(arg, equipment[j].getName()) != 0) {
        if (--number.value == 0) {
          return equipment[j];
        }
      }
    }

    return null;
  }

  public static int getObjPosInEquipVis(
      CharData ch, String arg, IntRef number, ObjData[] equipment) {
    int j;

    if (number == null) {
      StrRef nm = box(arg);
      number = new IntRef(getNumber(nm));
      arg = nm.get();
    }

    if (number.value == 0) {
      return -1;
    }

    for (j = 0; j < NUM_WEARS; j++) {
      if (equipment[j] != null
          && ch.canSeeObj(equipment[j])
          && isname(arg, equipment[j].getName()) != 0) {
        if (--number.value == 0) {
          return j;
        }
      }
    }

    return -1;
  }

  private static final int[] moneyLimit = {
    1, 10, 20, 75, 200, 1000, 5000, 10000, 20000, 75000, 150000, 250000, 500000, 1000000, 0
  };
  private static final String[] moneyDescription = {
    "a gold coin",
    "a tiny pile of gold coins",
    "a handful of gold coins",
    "a little pile of gold coins",
    "a small pile of gold coins",
    "a pile of gold coins",
    "a big pile of gold coins",
    "a large heap of gold coins",
    "a huge mound of gold coins",
    "an enormous mound of gold coins",
    "a small mountain of gold coins",
    "a mountain of gold coins",
    "a huge mountain of gold coins",
    "an enormous mountain of gold coins",
    null
  };

  public static String moneyDesc(int amount) {
    int cnt;

    if (amount <= 0) {
      log("SYSERR: Try to create negative or 0 money (%d).", amount);
      return null;
    }

    for (cnt = 0; moneyLimit[cnt] != 0; cnt++) {
      if (amount <= moneyLimit[cnt]) {
        return moneyDescription[cnt];
      }
    }

    return "an absolutely colossal mountain of gold coins";
  }

  public static ObjData createMoney(int amount) {
    ObjData obj;
    ExtraDescrData newDescr;
    String buf;

    if (amount <= 0) {
      log("SYSERR: Try to create negative or 0 money. (%d)", amount);
      return null;
    }
    obj = createObj();
    newDescr = new ExtraDescrData();

    if (amount == 1) {
      obj.setName("coin gold");
      obj.setShortDescription("a gold coin");
      obj.setDescription("One miserable gold coin is lying here.");
      newDescr.setKeyword("coin gold");
      newDescr.setDescription("It's just one miserable little gold coin.");
    } else {
      obj.setName("coins gold");
      obj.setShortDescription(moneyDesc(amount));
      buf = Printf.format("%s is lying here.", moneyDesc(amount));
      obj.setDescription(CAP(buf));

      newDescr.setKeyword("coins gold");
      if (amount < 10) {
        buf = Printf.format("There are %d coins.", amount);
      } else if (amount < 100) {
        buf = Printf.format("There are about %d coins.", 10 * (amount / 10));
      } else if (amount < 1000) {
        buf = Printf.format("It looks to be about %d coins.", 100 * (amount / 100));
      } else if (amount < 100000) {
        buf =
            Printf.format(
                "You guess there are, maybe, %d coins.",
                1000 * ((amount / 1000) + randNumber(0, (amount / 1000))));
      } else {
        buf = "There are a LOT of coins.";
      }
      newDescr.setDescription(buf);
    }

    newDescr.setNext(null);
    obj.setExDescription(newDescr);

    obj.setType(ItemType.MONEY);
    obj.wearFlags(Flags.of(ObjWearFlag.TAKE));
    obj.setVal(0, amount);
    obj.setCost(amount);
    obj.setRnum(NOTHING);

    return obj;
  }

  /* Generic Find, designed to find any object/character
   *
   * Calling:
   *  *arg     is the pointer containing the string to be searched for.
   *           This string doesn't have to be a single word, the routine
   *           extracts the next word itself.
   *  bitv..   All those bits that you want to "search through".
   *           Bit found will be result of the function
   *  *ch      This is the person that is trying to "find"
   *  **tar_ch Will be NULL if no character was found, otherwise points
   * **tar_obj Will be NULL if no object was found, otherwise points
   *
   * The routine used to return a pointer to the next word in *arg (just
   * like the one_argument routine), but now it returns an integer that
   * describes what it filled in.
   *
   * Java: tar_ch and tar_obj are one-element arrays standing in for the C double pointers.
   */
  public static int genericFind(
      String arg, long bitvector, CharData ch, CharData[] tarCh, ObjData[] tarObj) {
    int i;
    boolean found;
    StringBuilder nameBuf = new StringBuilder();
    IntRef number;

    tarCh[0] = null;
    tarObj[0] = null;

    Interpreter.oneArgument(arg, nameBuf);

    if (nameBuf.length() == 0) {
      return 0;
    }
    StrRef nm = box(nameBuf.toString());
    number = new IntRef(getNumber(nm));
    if (number.value == 0) {
      return 0;
    }
    String name = nm.get();

    if (IS_SET(bitvector, FIND_CHAR_ROOM)) {
      /* Find person in room */
      if ((tarCh[0] = getCharRoomVis(ch, name, number)) != null) {
        return FIND_CHAR_ROOM;
      }
    }

    if (IS_SET(bitvector, FIND_CHAR_WORLD)) {
      if ((tarCh[0] = getCharWorldVis(ch, name, number)) != null) {
        return FIND_CHAR_WORLD;
      }
    }

    if (IS_SET(bitvector, FIND_OBJ_EQUIP)) {
      for (found = false, i = 0; i < NUM_WEARS && !found; i++) {
        if (ch.getEq(i) != null
            && isname(name, ch.getEq(i).getName()) != 0
            && --number.value == 0) {
          tarObj[0] = ch.getEq(i);
          found = true;
        }
      }
      if (found) {
        return FIND_OBJ_EQUIP;
      }
    }

    if (IS_SET(bitvector, FIND_OBJ_INV)) {
      if ((tarObj[0] = getObjInListVis(ch, name, number, ch.getCarrying())) != null) {
        return FIND_OBJ_INV;
      }
    }

    if (IS_SET(bitvector, FIND_OBJ_ROOM)) {
      if ((tarObj[0] = getObjInListVis(ch, name, number, game.world[ch.getInRoom()].getContents()))
          != null) {
        return FIND_OBJ_ROOM;
      }
    }

    if (IS_SET(bitvector, FIND_OBJ_WORLD)) {
      if ((tarObj[0] = getObjVis(ch, name, number)) != null) {
        return FIND_OBJ_WORLD;
      }
    }

    return 0;
  }

  /* a function to scan for "all" or "all.x" */
  public static int findAllDots(StrRef arg) {
    String a = arg.get();
    if (a.equals("all")) {
      return FIND_ALL;
    } else if (a.startsWith("all.")) {
      arg.set(a.substring(4));
      return FIND_ALLDOT;
    } else {
      return FIND_INDIV;
    }
  }
}
