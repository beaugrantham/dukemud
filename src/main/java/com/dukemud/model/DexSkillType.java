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

public class DexSkillType {
  public final int pPocket;
  public final int pLocks;
  public final int traps;
  public final int sneak;
  public final int hide;

  public DexSkillType(int pPocket, int pLocks, int traps, int sneak, int hide) {
    this.pPocket = pPocket;
    this.pLocks = pLocks;
    this.traps = traps;
    this.sneak = sneak;
    this.hide = hide;
  }
}
