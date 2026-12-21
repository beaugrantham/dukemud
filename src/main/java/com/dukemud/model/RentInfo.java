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

import com.dukemud.type.RentCode;
import java.nio.ByteBuffer;

/* header block for rent files.  BEWARE: Changing it will ruin rent files  */
/* 14 ints = 56 bytes                                                       */
public class RentInfo {
  public static final int SIZE = 56;

  private int time;
  private int rentcode; /* the number as stored in the file; see code() */
  private int netCostPerDiem;
  private int gold;
  private int account;
  private int nitems;
  private int spare0;
  private int spare1;
  private int spare2;
  private int spare3;
  private int spare4;
  private int spare5;
  private int spare6;
  private int spare7;

  public int getTime() {
    return time;
  }

  public void setTime(int value) {
    this.time = value;
  }

  public int getRentcode() {
    return rentcode;
  }

  public void setRentcode(int value) {
    this.rentcode = value;
  }

  public int getNetCostPerDiem() {
    return netCostPerDiem;
  }

  public void setNetCostPerDiem(int value) {
    this.netCostPerDiem = value;
  }

  public int getGold() {
    return gold;
  }

  public void setGold(int value) {
    this.gold = value;
  }

  public int getAccount() {
    return account;
  }

  public void setAccount(int value) {
    this.account = value;
  }

  public int getNitems() {
    return nitems;
  }

  public void setNitems(int value) {
    this.nitems = value;
  }

  public int getSpare0() {
    return spare0;
  }

  public void setSpare0(int value) {
    this.spare0 = value;
  }

  public int getSpare1() {
    return spare1;
  }

  public void setSpare1(int value) {
    this.spare1 = value;
  }

  public int getSpare2() {
    return spare2;
  }

  public void setSpare2(int value) {
    this.spare2 = value;
  }

  public int getSpare3() {
    return spare3;
  }

  public void setSpare3(int value) {
    this.spare3 = value;
  }

  public int getSpare4() {
    return spare4;
  }

  public void setSpare4(int value) {
    this.spare4 = value;
  }

  public int getSpare5() {
    return spare5;
  }

  public void setSpare5(int value) {
    this.spare5 = value;
  }

  public int getSpare6() {
    return spare6;
  }

  public void setSpare6(int value) {
    this.spare6 = value;
  }

  public int getSpare7() {
    return spare7;
  }

  public void setSpare7(int value) {
    this.spare7 = value;
  }

  /** The rent code; a number in the file that is not a rent code reads as UNDEF (C: rentcode). */
  public RentCode code() {
    return RentCode.fromValue(rentcode);
  }

  public void setCode(RentCode c) {
    rentcode = c.value();
  }

  public static RentInfo read(ByteBuffer b, int o) {
    RentInfo r = new RentInfo();
    r.time = b.getInt(o);
    r.rentcode = b.getInt(o + 4);
    r.netCostPerDiem = b.getInt(o + 8);
    r.gold = b.getInt(o + 12);
    r.account = b.getInt(o + 16);
    r.nitems = b.getInt(o + 20);
    r.spare0 = b.getInt(o + 24);
    r.spare1 = b.getInt(o + 28);
    r.spare2 = b.getInt(o + 32);
    r.spare3 = b.getInt(o + 36);
    r.spare4 = b.getInt(o + 40);
    r.spare5 = b.getInt(o + 44);
    r.spare6 = b.getInt(o + 48);
    r.spare7 = b.getInt(o + 52);
    return r;
  }

  public void write(ByteBuffer b, int o) {
    b.putInt(o, time);
    b.putInt(o + 4, rentcode);
    b.putInt(o + 8, netCostPerDiem);
    b.putInt(o + 12, gold);
    b.putInt(o + 16, account);
    b.putInt(o + 20, nitems);
    b.putInt(o + 24, spare0);
    b.putInt(o + 28, spare1);
    b.putInt(o + 32, spare2);
    b.putInt(o + 36, spare3);
    b.putInt(o + 40, spare4);
    b.putInt(o + 44, spare5);
    b.putInt(o + 48, spare6);
    b.putInt(o + 52, spare7);
  }
}
