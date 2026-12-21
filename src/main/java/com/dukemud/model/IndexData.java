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

import com.dukemud.Structs.Special;

/*
 * Element in monster and object index-tables.
 *
 * NOTE: Assumes sizeof(mob_vnum) >= sizeof(obj_vnum)
 */
public class IndexData {
  private int vnum; /* virtual number of this mob/obj */
  private int number; /* number of existing units of this mob/obj */
  private Special func;

  public int getVnum() {
    return vnum;
  }

  public void setVnum(int value) {
    this.vnum = value;
  }

  public int getNumber() {
    return number;
  }

  public void setNumber(int value) {
    this.number = value;
  }

  public Special getFunc() {
    return func;
  }

  public void setFunc(Special value) {
    this.func = value;
  }
}
