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

import com.dukemud.type.Position;

/* Special playing constants shared by PCs and NPCs which aren't in pfile */
public class CharSpecialData {
  public CharData fighting; /* Opponent */
  public CharData hunting; /* Char hunted by this char */

  public Position position = Position.DEAD; /* Standing, fighting, sleeping, etc. */

  public int carryWeight; /* Carried weight */
  public int carryItems; /* Number of items carried */
  public int timer; /* Timer for update */

  public CharSpecialDataSaved saved = new CharSpecialDataSaved(); /* constants saved in plrfile */
}
