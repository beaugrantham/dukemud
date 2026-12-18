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

import com.dukemud.Structs.MemoryRec;
import com.dukemud.type.Position;

/* Specials used by NPCs, not PCs */
public class MobSpecialData {
  public MemoryRec memory; /* List of attackers to remember        */
  public int attackType; /* The Attack Type Bitvector for NPC's     */
  public Position defaultPos = Position.DEAD; /* Default position for NPC                */
  public int damnodice; /* The number of damage dice's        */
  public int damsizedice; /* The size of the damage dice's           */
}
