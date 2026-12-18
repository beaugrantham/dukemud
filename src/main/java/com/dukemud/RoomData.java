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

import static com.dukemud.Structs.NUM_OF_DIRS;

import com.dukemud.Structs.ExtraDescrData;
import com.dukemud.Structs.RoomDirectionData;
import com.dukemud.Structs.Special;
import com.dukemud.type.Direction;
import com.dukemud.type.Flags;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;

/* ================== Memory Structure for room ======================= */
public class RoomData {
  public int number; /* Rooms number (vnum)       */
  public int zone; /* Room zone (for resetting)          */
  public SectorType sectorType = SectorType.INSIDE; /* sector type (move/hide)            */
  public String name; /* Rooms name 'You are ...'           */
  public String description; /* Shown when entered                 */
  public ExtraDescrData exDescription; /* for examine/look       */
  public RoomDirectionData[] dirOption = new RoomDirectionData[NUM_OF_DIRS]; /* Directions */

  public RoomDirectionData exit(Direction d) {
    return dirOption[d.value()];
  }

  public int roomFlags; /* DEATH,DARK ... etc (raw bitvector, see flags()) */

  public int light; /* Number of lightsources in room     */
  public Special func;

  public ObjData contents; /* List of items in room              */
  public CharData people; /* List of NPC / PC in room           */

  public Flags<RoomFlag> flags() {
    return Flags.fromBits(roomFlags);
  }

  public void flags(Flags<RoomFlag> f) {
    roomFlags = (int) f.bits();
  }

  /** True if any of the flags is set. */
  public boolean isFlagged(RoomFlag... f) {
    return flags().hasAny(f);
  }

  public void setFlag(RoomFlag... f) {
    flags(flags().with(f));
  }

  public void removeFlag(RoomFlag... f) {
    flags(flags().without(f));
  }

  public void toggleFlag(RoomFlag f) {
    flags(flags().toggled(f));
  }
}
