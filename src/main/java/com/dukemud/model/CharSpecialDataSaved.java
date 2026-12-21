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

import java.nio.ByteBuffer;

/*
 * char_special_data_saved: specials which both a PC and an NPC have in
 * common, but which must be saved to the playerfile for PC's.
 *
 * WARNING:  Do not change this structure.  Doing so will ruin the
 * playerfile.  If you want to add to the playerfile, use the spares
 * in player_special_data.
 */
public class CharSpecialDataSaved {
  public static final int SIZE = 48;

  private int alignment; /* +-1000 for alignments                */
  private long idnum; /* player's idnum; -1 for mobiles */
  private long act; /* act flag for NPC's; player flag for PC's */

  private long affectedBy; /* Bitvector for spells/skills affected by */
  private int[] applySavingThrow = new int[5]; /* Saving throw (Bonuses) */

  static CharSpecialDataSaved read(ByteBuffer b, int o) {
    CharSpecialDataSaved s = new CharSpecialDataSaved();
    s.alignment = b.getInt(o);
    s.idnum = b.getLong(o + 8);
    s.act = b.getLong(o + 16);
    s.affectedBy = b.getLong(o + 24);
    for (int i = 0; i < 5; i++) {
      s.applySavingThrow[i] = b.getShort(o + 32 + 2 * i);
    }
    return s;
  }

  void write(ByteBuffer b, int o) {
    b.putInt(o, alignment);
    b.putLong(o + 8, idnum);
    b.putLong(o + 16, act);
    b.putLong(o + 24, affectedBy);
    for (int i = 0; i < 5; i++) {
      b.putShort(o + 32 + 2 * i, (short) applySavingThrow[i]);
    }
  }

  public int getAlignment() {
    return alignment;
  }

  public void setAlignment(int value) {
    this.alignment = value;
  }

  public long getIdnum() {
    return idnum;
  }

  public void setIdnum(long value) {
    this.idnum = value;
  }

  public long getAct() {
    return act;
  }

  public void setAct(long value) {
    this.act = value;
  }

  public long getAffectedBy() {
    return affectedBy;
  }

  public void setAffectedBy(long value) {
    this.affectedBy = value;
  }

  public int[] getApplySavingThrow() {
    return applySavingThrow;
  }

  public void setApplySavingThrow(int[] value) {
    this.applySavingThrow = value;
  }

  public int getApplySavingThrow(int i) {
    return applySavingThrow[i];
  }

  public void setApplySavingThrow(int i, int value) {
    this.applySavingThrow[i] = value;
  }
}
