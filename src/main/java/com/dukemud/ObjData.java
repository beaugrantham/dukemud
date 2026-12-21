// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): structs.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: structs.h                                     Part of CircleMUD *
// *  Usage: header file for central structures and contstants               *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.NOTHING;

import com.dukemud.Structs.ExtraDescrData;
import com.dukemud.Structs.ObjAffectedType;
import com.dukemud.Structs.ObjFlagData;
import com.dukemud.Structs.Special;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;

/* ================== Memory Structure for Objects ================== */
public class ObjData {
  private int itemNumber; /* Where in data-base */
  private int inRoom; /* In what room -1 when conta/carr */

  private ObjFlagData objFlags = new ObjFlagData(); /* Object information               */
  private ObjAffectedType[] affected = new ObjAffectedType[MAX_OBJ_AFFECT]; /* affects */

  private String name; /* Title of object :get etc.        */
  private String description; /* When in room                     */
  private String shortDescription; /* when worn/carry/in cont.         */
  private String actionDescription; /* What to write when used          */
  private ExtraDescrData exDescription; /* extra descriptions     */
  private CharData carriedBy; /* Carried by :NULL in room/conta   */
  private CharData wornBy; /* Worn by?       */
  private int wornOn; /* Worn where?       */

  private ObjData inObj; /* In what object NULL when none    */
  private ObjData contains; /* Contains objects                 */

  private ObjData nextContent; /* For 'contains' lists             */
  private ObjData next; /* For the object list              */

  public ObjData() {
    for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
      affected[i] = new ObjAffectedType();
    }
  }

  /** C: obj->in_room */
  public int getInRoom() {
    return inRoom;
  }

  public void setInRoom(int value) {
    inRoom = value;
  }

  /** C: obj->carried_by */
  public CharData getCarriedBy() {
    return carriedBy;
  }

  public void setCarriedBy(CharData value) {
    carriedBy = value;
  }

  /** C: obj->worn_by */
  public CharData getWornBy() {
    return wornBy;
  }

  public void setWornBy(CharData value) {
    wornBy = value;
  }

  /** C: obj->in_obj */
  public ObjData getInObj() {
    return inObj;
  }

  public void setInObj(ObjData value) {
    inObj = value;
  }

  /** C: obj->contains (head of the contents list) */
  public ObjData getContains() {
    return contains;
  }

  public void setContains(ObjData value) {
    contains = value;
  }

  /** C: obj->next_content */
  public ObjData getNextContent() {
    return nextContent;
  }

  public void setNextContent(ObjData value) {
    nextContent = value;
  }

  /** C: obj->next (global object list) */
  public ObjData getNext() {
    return next;
  }

  public void setNext(ObjData value) {
    next = value;
  }

  /** C: obj->name (keywords) */
  public String getName() {
    return name;
  }

  public void setName(String value) {
    name = value;
  }

  /** C: obj->description (shown in a room) */
  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    description = value;
  }

  /** C: obj->short_description */
  public String getShortDescription() {
    return shortDescription;
  }

  public void setShortDescription(String value) {
    shortDescription = value;
  }

  /** C: obj->action_description */
  public String getActionDescription() {
    return actionDescription;
  }

  public void setActionDescription(String value) {
    actionDescription = value;
  }

  /** C: obj->ex_description */
  public ExtraDescrData getExDescription() {
    return exDescription;
  }

  public void setExDescription(ExtraDescrData value) {
    exDescription = value;
  }

  /** C: obj->worn_on */
  public int getWornOn() {
    return wornOn;
  }

  public void setWornOn(int value) {
    wornOn = value;
  }

  /** C: obj->obj_flags, the raw struct (most callers want getType() and the other accessors) */
  public ObjFlagData getObjFlags() {
    return objFlags;
  }

  public void setObjFlags(ObjFlagData value) {
    objFlags = value;
  }

  /** C: obj->affected, the MAX_OBJ_AFFECT slots. */
  public ObjAffectedType[] getAffected() {
    return affected;
  }

  public ObjAffectedType getAffected(int i) {
    return affected[i];
  }

  public void setAffected(ObjAffectedType[] value) {
    affected = value;
  }

  public void setAffected(int i, ObjAffectedType value) {
    affected[i] = value;
  }

  /* container flags: kept in value[1] of a container (CONT_*) */
  public Flags<ContainerFlag> containerFlags() {
    return Flags.fromBits(objFlags.getValue(1));
  }

  public void containerFlags(Flags<ContainerFlag> f) {
    objFlags.setValue(1, (int) f.bits());
  }

  /** True if any of the flags is set. */
  public boolean isContainerFlagged(ContainerFlag... f) {
    return containerFlags().hasAny(f);
  }

  public void setContainerFlag(ContainerFlag... f) {
    containerFlags(containerFlags().with(f));
  }

  public void removeContainerFlag(ContainerFlag... f) {
    containerFlags(containerFlags().without(f));
  }

  public void toggleContainerFlag(ContainerFlag f) {
    containerFlags(containerFlags().toggled(f));
  }

  /* extra flags: obj_flags.extra_flags (ITEM_GLOW ...) */
  public Flags<ObjExtraFlag> extraFlags() {
    return Flags.fromBits(objFlags.getExtraFlags());
  }

  public void extraFlags(Flags<ObjExtraFlag> f) {
    objFlags.setExtraFlags((int) f.bits());
  }

  /** True if any of the flags is set. */
  public boolean isExtraFlagged(ObjExtraFlag... f) {
    return extraFlags().hasAny(f);
  }

  public void setExtraFlag(ObjExtraFlag... f) {
    extraFlags(extraFlags().with(f));
  }

  public void removeExtraFlag(ObjExtraFlag... f) {
    extraFlags(extraFlags().without(f));
  }

  public void toggleExtraFlag(ObjExtraFlag f) {
    extraFlags(extraFlags().toggled(f));
  }

  /* wear flags: obj_flags.wear_flags (ITEM_WEAR_TAKE ...) */
  public Flags<ObjWearFlag> wearFlags() {
    return Flags.fromBits(objFlags.getWearFlags());
  }

  public void wearFlags(Flags<ObjWearFlag> f) {
    objFlags.setWearFlags((int) f.bits());
  }

  /** True if the object can be worn in any of the given ways (C CAN_WEAR). */
  public boolean canWear(ObjWearFlag... f) {
    return wearFlags().hasAny(f);
  }

  public void setWearFlag(ObjWearFlag... f) {
    wearFlags(wearFlags().with(f));
  }

  public void removeWearFlag(ObjWearFlag... f) {
    wearFlags(wearFlags().without(f));
  }

  public void toggleWearFlag(ObjWearFlag f) {
    wearFlags(wearFlags().toggled(f));
  }

  /* affect flags: obj_flags.bitvector (AFF_*), applied to the wearer */
  public Flags<AffectFlag> affectFlags() {
    return Flags.fromBits(objFlags.getBitvector());
  }

  public void affectFlags(Flags<AffectFlag> f) {
    objFlags.setBitvector(f.bits());
  }

  public boolean isAffectFlagged(AffectFlag... f) {
    return affectFlags().hasAny(f);
  }

  /* ---- Accessors and helpers (C macros from utils.h) ---- */

  /** C: GET_OBJ_TYPE */
  public ItemType getType() {
    return objFlags.getTypeFlag();
  }

  /** C: GET_OBJ_TYPE (assigned) */
  public void setType(ItemType value) {
    objFlags.setTypeFlag(value);
  }

  /** C: GET_OBJ_COST */
  public int getCost() {
    return objFlags.getCost();
  }

  /** C: GET_OBJ_COST (assigned) */
  public void setCost(int value) {
    objFlags.setCost(value);
  }

  /** C: GET_OBJ_RENT */
  public int getRent() {
    return objFlags.getCostPerDay();
  }

  /** C: GET_OBJ_RENT (assigned) */
  public void setRent(int value) {
    objFlags.setCostPerDay(value);
  }

  /** C: GET_OBJ_VAL */
  public int getVal(int i) {
    return objFlags.getValue(i);
  }

  /** C: GET_OBJ_VAL (assigned) */
  public void setVal(int i, int value) {
    objFlags.setValue(i, value);
  }

  /** The liquid of a drink container or fountain (C: GET_OBJ_VAL(obj, 2)) */
  public Liquid getLiquid() {
    return Liquid.fromValue(objFlags.getValue(2));
  }

  /** C: GET_OBJ_VAL(obj, 2) (assigned) of a drink container or fountain */
  public void setLiquid(Liquid liquid) {
    objFlags.setValue(2, liquid.value());
  }

  /** C: GET_OBJ_WEIGHT */
  public int getWeight() {
    return objFlags.getWeight();
  }

  /** C: GET_OBJ_WEIGHT (assigned) */
  public void setWeight(int value) {
    objFlags.setWeight(value);
  }

  /** C: GET_OBJ_TIMER */
  public int getTimer() {
    return objFlags.getTimer();
  }

  /** C: GET_OBJ_TIMER (assigned) */
  public void setTimer(int value) {
    objFlags.setTimer(value);
  }

  /** C: GET_OBJ_RNUM */
  public int getRnum() {
    return itemNumber;
  }

  /** C: GET_OBJ_RNUM (assigned) */
  public void setRnum(int value) {
    itemNumber = value;
  }

  /**
   * C: VALID_OBJ_RNUM. Check for NOWHERE or the top array index? If using unsigned types, the top
   * array index will catch everything. If using signed types, NOTHING will catch the majority of
   * bad accesses.
   */
  public boolean hasValidRnum() {
    return getRnum() <= game.topOfObjt && getRnum() != NOTHING;
  }

  /** C: GET_OBJ_VNUM */
  public int getVnum() {
    return hasValidRnum() ? game.objIndex[getRnum()].vnum : NOTHING;
  }

  /** C: GET_OBJ_SPEC */
  public Special getSpec() {
    return hasValidRnum() ? game.objIndex[getRnum()].func : null;
  }

  /** C: IS_CORPSE */
  public boolean isCorpse() {
    return getType() == ItemType.CONTAINER && getVal(3) == 1;
  }

  private boolean startsWithVowel() {
    return name.isEmpty()
        || "aeiouAEIOU".indexOf(name.charAt(0)) >= 0; /* strchr() matches the NUL too */
  }

  /** C: ANA ("An" or "A" before the object's name) */
  public String ana() {
    return startsWithVowel() ? "An" : "A";
  }

  /** C: SANA ("an" or "a" before the object's name) */
  public String sana() {
    return startsWithVowel() ? "an" : "a";
  }

  /** C: OBJS: the short description as seen by vict */
  public String shortDescFor(CharData vict) {
    return vict.canSeeObj(this) ? shortDescription : "something";
  }

  /** C: OBJN: the first keyword as seen by vict */
  public String nameFor(CharData vict) {
    return vict.canSeeObj(this) ? Handler.fname(name) : "something";
  }
}
