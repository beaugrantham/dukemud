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

public class StrAppType {
  public int tohit; /* To Hit (THAC0) Bonus/Penalty        */
  public int todam; /* Damage Bonus/Penalty                */
  public int carryW; /* Maximum weight that can be carrried */
  public int wieldW; /* Maximum weight that can be wielded  */

  public StrAppType() {}

  public StrAppType(int tohit, int todam, int carryW, int wieldW) {
    this.tohit = tohit;
    this.todam = todam;
    this.carryW = carryW;
    this.wieldW = wieldW;
  }
}
