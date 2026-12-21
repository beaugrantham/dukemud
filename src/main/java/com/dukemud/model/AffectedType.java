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

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.Flags;
import java.nio.ByteBuffer;

/* An affect structure.  Used in char_file_u *DO*NOT*CHANGE* */
/* File form is 24 bytes (the trailing "next" pointer is not meaningful on disk). */
public class AffectedType {
  public static final int SIZE = 24;

  private int type; /* The type of spell that caused this      */
  private int duration; /* For how long its effects will last      */
  private int modifier; /* This is added to apropriate ability     */
  private ApplyType location = ApplyType.NONE; /* Tells which ability to change(APPLY_XXX)*/
  private long bitvector; /* Tells which bits to set (AFF_XXX) */

  public Flags<AffectFlag> flags() {
    return Flags.fromBits(bitvector);
  }

  public void flags(Flags<AffectFlag> f) {
    bitvector = f.bits();
  }

  private AffectedType next;

  static AffectedType read(ByteBuffer b, int o) {
    AffectedType a = new AffectedType();
    a.setType(b.getShort(o));
    a.setDuration(b.getShort(o + 2));
    a.setModifier(b.get(o + 4));
    a.setLocation(ApplyType.fromValue(b.get(o + 5)));
    a.setBitvector(b.getLong(o + 8));
    return a;
  }

  void write(ByteBuffer b, int o) {
    b.putShort(o, (short) type);
    b.putShort(o + 2, (short) duration);
    b.put(o + 4, (byte) modifier);
    b.put(o + 5, (byte) location.value());
    b.putLong(o + 8, bitvector);
  }

  public int getType() {
    return type;
  }

  public void setType(int value) {
    type = value;
  }

  public int getDuration() {
    return duration;
  }

  public void setDuration(int value) {
    duration = value;
  }

  public int getModifier() {
    return modifier;
  }

  public void setModifier(int value) {
    modifier = value;
  }

  public ApplyType getLocation() {
    return location;
  }

  public void setLocation(ApplyType value) {
    location = value;
  }

  public long getBitvector() {
    return bitvector;
  }

  public void setBitvector(long value) {
    bitvector = value;
  }

  public AffectedType getNext() {
    return next;
  }

  public void setNext(AffectedType value) {
    next = value;
  }
}
