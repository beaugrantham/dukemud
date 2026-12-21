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

package com.dukemud.model;

import static com.dukemud.Structs.MAX_OBJ_AFFECT;

import com.dukemud.type.ApplyType;
import java.nio.ByteBuffer;

/* ====================== File Element for Objects ======================= */
/*                 BEWARE: Changing it will ruin rent files    */
/* 64-bit Linux layout: 56 bytes                                            */
public class ObjFileElem {
  public static final int SIZE = 56;

  private int itemNumber; /* obj_vnum, short @0 */
  private int[] value = new int[4]; /* int[4]    @4  */
  private int extraFlags; /* int       @20 */
  private int weight; /* int       @24 */
  private int timer; /* int       @28 */
  private long bitvector; /* long      @32 */
  private ObjAffectedType[] affected = new ObjAffectedType[MAX_OBJ_AFFECT]; /* @40 */

  public int getItemNumber() {
    return itemNumber;
  }

  public void setItemNumber(int value) {
    this.itemNumber = value;
  }

  public int[] getValue() {
    return value;
  }

  public void setValue(int[] value) {
    this.value = value;
  }

  public int getValue(int i) {
    return value[i];
  }

  public void setValue(int i, int v) {
    value[i] = v;
  }

  public int getExtraFlags() {
    return extraFlags;
  }

  public void setExtraFlags(int value) {
    this.extraFlags = value;
  }

  public int getWeight() {
    return weight;
  }

  public void setWeight(int value) {
    this.weight = value;
  }

  public int getTimer() {
    return timer;
  }

  public void setTimer(int value) {
    this.timer = value;
  }

  public long getBitvector() {
    return bitvector;
  }

  public void setBitvector(long value) {
    this.bitvector = value;
  }

  public ObjAffectedType[] getAffected() {
    return affected;
  }

  public void setAffected(ObjAffectedType[] value) {
    this.affected = value;
  }

  public ObjAffectedType getAffected(int i) {
    return affected[i];
  }

  public void setAffected(int i, ObjAffectedType v) {
    affected[i] = v;
  }

  public ObjFileElem() {
    for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
      affected[i] = new ObjAffectedType();
    }
  }

  public static ObjFileElem read(ByteBuffer b, int o) {
    ObjFileElem e = new ObjFileElem();
    e.itemNumber = b.getShort(o);
    for (int i = 0; i < 4; i++) {
      e.value[i] = b.getInt(o + 4 + 4 * i);
    }
    e.extraFlags = b.getInt(o + 20);
    e.weight = b.getInt(o + 24);
    e.timer = b.getInt(o + 28);
    e.bitvector = b.getLong(o + 32);
    for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
      e.affected[i].setLocation(ApplyType.fromValue(b.get(o + 40 + 2 * i)));
      e.affected[i].setModifier(b.get(o + 41 + 2 * i));
    }
    return e;
  }

  public void write(ByteBuffer b, int o) {
    for (int i = 0; i < SIZE; i++) {
      b.put(o + i, (byte) 0);
    }
    b.putShort(o, (short) itemNumber);
    for (int i = 0; i < 4; i++) {
      b.putInt(o + 4 + 4 * i, value[i]);
    }
    b.putInt(o + 20, extraFlags);
    b.putInt(o + 24, weight);
    b.putInt(o + 28, timer);
    b.putLong(o + 32, bitvector);
    for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
      b.put(o + 40 + 2 * i, (byte) affected[i].getLocation().value());
      b.put(o + 41 + 2 * i, (byte) affected[i].getModifier());
    }
  }
}
