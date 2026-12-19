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

import java.nio.ByteBuffer;

/* Char's points.  Used in char_file_u *DO*NOT*CHANGE* */
public class CharPointData {
  public static final int SIZE = 32;

  public int mana;
  public int maxMana; /* Max mana for PC/NPC    */
  public int hit;
  public int maxHit; /* Max hit for PC/NPC                      */
  public int move;
  public int maxMove; /* Max move for PC/NPC                     */

  public int armor; /* Internal -100..100, external -10..10 AC */
  public int gold; /* Money carried                           */
  public int bankGold; /* Gold the char has in a bank account    */
  public int exp; /* The experience of the player            */

  public int hitroll; /* Any bonus or penalty to the hit roll    */
  public int damroll; /* Any bonus or penalty to the damage roll */

  static CharPointData read(ByteBuffer b, int o) {
    CharPointData p = new CharPointData();
    p.mana = b.getShort(o);
    p.maxMana = b.getShort(o + 2);
    p.hit = b.getShort(o + 4);
    p.maxHit = b.getShort(o + 6);
    p.move = b.getShort(o + 8);
    p.maxMove = b.getShort(o + 10);
    p.armor = b.getShort(o + 12);
    p.gold = b.getInt(o + 16);
    p.bankGold = b.getInt(o + 20);
    p.exp = b.getInt(o + 24);
    p.hitroll = b.get(o + 28);
    p.damroll = b.get(o + 29);
    return p;
  }

  void write(ByteBuffer b, int o) {
    b.putShort(o, (short) mana);
    b.putShort(o + 2, (short) maxMana);
    b.putShort(o + 4, (short) hit);
    b.putShort(o + 6, (short) maxHit);
    b.putShort(o + 8, (short) move);
    b.putShort(o + 10, (short) maxMove);
    b.putShort(o + 12, (short) armor);
    b.putInt(o + 16, gold);
    b.putInt(o + 20, bankGold);
    b.putInt(o + 24, exp);
    b.put(o + 28, (byte) hitroll);
    b.put(o + 29, (byte) damroll);
  }

  /* struct assignment: *dst = *src */
  public void copyFrom(CharPointData s) {
    mana = s.mana;
    maxMana = s.maxMana;
    hit = s.hit;
    maxHit = s.maxHit;
    move = s.move;
    maxMove = s.maxMove;
    armor = s.armor;
    gold = s.gold;
    bankGold = s.bankGold;
    exp = s.exp;
    hitroll = s.hitroll;
    damroll = s.damroll;
  }
}
