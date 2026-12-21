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

import com.dukemud.type.ApplyType;

/* Used in obj_file_elem *DO*NOT*CHANGE* */
public class ObjAffectedType {
  private ApplyType location = ApplyType.NONE; /* Which ability to change (APPLY_XXX) */
  private int modifier; /* How much it changes by              */

  public ApplyType getLocation() {
    return location;
  }

  public void setLocation(ApplyType value) {
    location = value;
  }

  public int getModifier() {
    return modifier;
  }

  public void setModifier(int value) {
    modifier = value;
  }
}
