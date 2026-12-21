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

/* Char's abilities.  Used in char_file_u *DO*NOT*CHANGE* */
public class CharAbilityData {
  public static final int SIZE = 7;

  private int str;
  private int strAdd; /* 000 - 100 if strength 18             */
  private int intel;
  private int wis;
  private int dex;
  private int con;
  private int cha;

  static CharAbilityData read(ByteBuffer b, int o) {
    CharAbilityData a = new CharAbilityData();
    a.str = b.get(o);
    a.strAdd = b.get(o + 1);
    a.intel = b.get(o + 2);
    a.wis = b.get(o + 3);
    a.dex = b.get(o + 4);
    a.con = b.get(o + 5);
    a.cha = b.get(o + 6);
    return a;
  }

  void write(ByteBuffer b, int o) {
    b.put(o, (byte) str);
    b.put(o + 1, (byte) strAdd);
    b.put(o + 2, (byte) intel);
    b.put(o + 3, (byte) wis);
    b.put(o + 4, (byte) dex);
    b.put(o + 5, (byte) con);
    b.put(o + 6, (byte) cha);
  }

  /* struct assignment: *dst = *src */
  public void copyFrom(CharAbilityData s) {
    str = s.str;
    strAdd = s.strAdd;
    intel = s.intel;
    wis = s.wis;
    dex = s.dex;
    con = s.con;
    cha = s.cha;
  }

  public int getStr() {
    return str;
  }

  public void setStr(int value) {
    this.str = value;
  }

  public int getStrAdd() {
    return strAdd;
  }

  public void setStrAdd(int value) {
    this.strAdd = value;
  }

  public int getIntel() {
    return intel;
  }

  public void setIntel(int value) {
    this.intel = value;
  }

  public int getWis() {
    return wis;
  }

  public void setWis(int value) {
    this.wis = value;
  }

  public int getDex() {
    return dex;
  }

  public void setDex(int value) {
    this.dex = value;
  }

  public int getCon() {
    return con;
  }

  public void setCon(int value) {
    this.con = value;
  }

  public int getCha() {
    return cha;
  }

  public void setCha(int value) {
    this.cha = value;
  }
}
