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

import static com.dukemud.Structs.MAX_SKILLS;
import static com.dukemud.Structs.MAX_TONGUE;

import java.nio.ByteBuffer;

/*
 *  If you want to add new values to the playerfile, do it here.  DO NOT
 * ADD, DELETE OR MOVE ANY OF THE VARIABLES - doing so will change the
 * size of the structure and ruin the playerfile.  However, you can change
 * the names of the spares to something more meaningful, and then use them
 * in your new code.  They will automatically be transferred from the
 * playerfile into memory when players log in.
 */
public class PlayerSpecialDataSaved {
  public static final int SIZE = 328;

  public int[] skills = new int[MAX_SKILLS + 1]; /* array of skills plus skill 0 */
  public int PADDING0; /* used to be spells_to_learn */
  public boolean[] talks = new boolean[MAX_TONGUE]; /* PC s Tongues 0 for NPC */
  public int wimpLevel; /* Below this # of hit points, flee! */
  public int freezeLevel; /* Level of god who froze char, if any */
  public int invisLevel; /* level of invisibility */
  public int loadRoom; /* Which room to place char in */
  public long pref; /* preference flags for PC's. */
  public int badPws; /* number of bad password attemps */
  public int[] conditions = new int[3]; /* Drunk, full, thirsty */

  /* spares below for future expansion.  You can change the names from
  'sparen' to something meaningful, but don't change the order.  */

  public int spare0;
  public int spare1;
  public int spare2;
  public int spare3;
  public int spare4;
  public int spare5;
  public int spellsToLearn; /* How many can you learn yet this level*/
  public int spare7;
  public int spare8;
  public int spare9;
  public int spare10;
  public int spare11;
  public int spare12;
  public int spare13;
  public int spare14;
  public int spare15;
  public int spare16;
  public long spare17;
  public long spare18;
  public long spare19;
  public long spare20;
  public long spare21;

  static PlayerSpecialDataSaved read(ByteBuffer b, int o0) {
    PlayerSpecialDataSaved s = new PlayerSpecialDataSaved();
    s.readFields(b, o0);
    return s;
  }

  private void readFields(ByteBuffer b, int o) {
    for (int i = 0; i <= MAX_SKILLS; i++) {
      skills[i] = b.get(o + i);
    }
    PADDING0 = b.get(o + 201);
    for (int i = 0; i < MAX_TONGUE; i++) {
      talks[i] = b.get(o + 202 + i) != 0;
    }
    wimpLevel = b.getInt(o + 208);
    freezeLevel = b.get(o + 212);
    invisLevel = b.getShort(o + 214);
    loadRoom = b.getShort(o + 216);
    pref = b.getLong(o + 224);
    badPws = b.get(o + 232) & 0xFF;
    for (int i = 0; i < 3; i++) {
      conditions[i] = b.get(o + 233 + i);
    }
    spare0 = b.get(o + 236) & 0xFF;
    spare1 = b.get(o + 237) & 0xFF;
    spare2 = b.get(o + 238) & 0xFF;
    spare3 = b.get(o + 239) & 0xFF;
    spare4 = b.get(o + 240) & 0xFF;
    spare5 = b.get(o + 241) & 0xFF;
    spellsToLearn = b.getInt(o + 244);
    spare7 = b.getInt(o + 248);
    spare8 = b.getInt(o + 252);
    spare9 = b.getInt(o + 256);
    spare10 = b.getInt(o + 260);
    spare11 = b.getInt(o + 264);
    spare12 = b.getInt(o + 268);
    spare13 = b.getInt(o + 272);
    spare14 = b.getInt(o + 276);
    spare15 = b.getInt(o + 280);
    spare16 = b.getInt(o + 284);
    spare17 = b.getLong(o + 288);
    spare18 = b.getLong(o + 296);
    spare19 = b.getLong(o + 304);
    spare20 = b.getLong(o + 312);
    spare21 = b.getLong(o + 320);
  }

  void write(ByteBuffer b, int o) {
    for (int i = 0; i <= MAX_SKILLS; i++) {
      b.put(o + i, (byte) skills[i]);
    }
    b.put(o + 201, (byte) PADDING0);
    for (int i = 0; i < MAX_TONGUE; i++) {
      b.put(o + 202 + i, (byte) (talks[i] ? 1 : 0));
    }
    b.putInt(o + 208, wimpLevel);
    b.put(o + 212, (byte) freezeLevel);
    b.putShort(o + 214, (short) invisLevel);
    b.putShort(o + 216, (short) loadRoom);
    b.putLong(o + 224, pref);
    b.put(o + 232, (byte) badPws);
    for (int i = 0; i < 3; i++) {
      b.put(o + 233 + i, (byte) conditions[i]);
    }
    b.put(o + 236, (byte) spare0);
    b.put(o + 237, (byte) spare1);
    b.put(o + 238, (byte) spare2);
    b.put(o + 239, (byte) spare3);
    b.put(o + 240, (byte) spare4);
    b.put(o + 241, (byte) spare5);
    b.putInt(o + 244, spellsToLearn);
    b.putInt(o + 248, spare7);
    b.putInt(o + 252, spare8);
    b.putInt(o + 256, spare9);
    b.putInt(o + 260, spare10);
    b.putInt(o + 264, spare11);
    b.putInt(o + 268, spare12);
    b.putInt(o + 272, spare13);
    b.putInt(o + 276, spare14);
    b.putInt(o + 280, spare15);
    b.putInt(o + 284, spare16);
    b.putLong(o + 288, spare17);
    b.putLong(o + 296, spare18);
    b.putLong(o + 304, spare19);
    b.putLong(o + 312, spare20);
    b.putLong(o + 320, spare21);
  }
}
