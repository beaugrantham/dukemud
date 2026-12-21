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

/* Char's points.  Used in char_file_u *DO*NOT*CHANGE* */
public class CharPointData {
  public static final int SIZE = 32;

  private int mana;
  private int maxMana; /* Max mana for PC/NPC    */
  private int hit;
  private int maxHit; /* Max hit for PC/NPC                      */
  private int move;
  private int maxMove; /* Max move for PC/NPC                     */

  private int armor; /* Internal -100..100, external -10..10 AC */
  private int gold; /* Money carried                           */
  private int bankGold; /* Gold the char has in a bank account    */
  private int exp; /* The experience of the player            */

  private int hitroll; /* Any bonus or penalty to the hit roll    */
  private int damroll; /* Any bonus or penalty to the damage roll */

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

  public int getMana() {
    return mana;
  }

  public void setMana(int value) {
    this.mana = value;
  }

  public int getMaxMana() {
    return maxMana;
  }

  public void setMaxMana(int value) {
    this.maxMana = value;
  }

  public int getHit() {
    return hit;
  }

  public void setHit(int value) {
    this.hit = value;
  }

  public int getMaxHit() {
    return maxHit;
  }

  public void setMaxHit(int value) {
    this.maxHit = value;
  }

  public int getMove() {
    return move;
  }

  public void setMove(int value) {
    this.move = value;
  }

  public int getMaxMove() {
    return maxMove;
  }

  public void setMaxMove(int value) {
    this.maxMove = value;
  }

  public int getArmor() {
    return armor;
  }

  public void setArmor(int value) {
    this.armor = value;
  }

  public int getGold() {
    return gold;
  }

  public void setGold(int value) {
    this.gold = value;
  }

  public int getBankGold() {
    return bankGold;
  }

  public void setBankGold(int value) {
    this.bankGold = value;
  }

  public int getExp() {
    return exp;
  }

  public void setExp(int value) {
    this.exp = value;
  }

  public int getHitroll() {
    return hitroll;
  }

  public void setHitroll(int value) {
    this.hitroll = value;
  }

  public int getDamroll() {
    return damroll;
  }

  public void setDamroll(int value) {
    this.damroll = value;
  }
}
