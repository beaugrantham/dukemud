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

import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;

public class RoomDirectionData {
  private String generalDescription; /* When look DIR. */

  private String keyword; /* for open/close */

  private int exitInfo; /* Exit info (raw bitvector, see flags()) */
  private int key; /* Key's number (-1 for no key) */
  private int toRoom; /* Where direction leads (NOWHERE) */

  public Flags<ExitFlag> flags() {
    return Flags.fromBits(exitInfo);
  }

  public void flags(Flags<ExitFlag> f) {
    exitInfo = (int) f.bits();
  }

  /** True if any of the flags is set. */
  public boolean isFlagged(ExitFlag... f) {
    return flags().hasAny(f);
  }

  public void setFlag(ExitFlag... f) {
    flags(flags().with(f));
  }

  public void removeFlag(ExitFlag... f) {
    flags(flags().without(f));
  }

  public void toggleFlag(ExitFlag f) {
    flags(flags().toggled(f));
  }

  public String getGeneralDescription() {
    return generalDescription;
  }

  public void setGeneralDescription(String value) {
    generalDescription = value;
  }

  public String getKeyword() {
    return keyword;
  }

  public void setKeyword(String value) {
    keyword = value;
  }

  public int getExitInfo() {
    return exitInfo;
  }

  public void setExitInfo(int value) {
    exitInfo = value;
  }

  public int getKey() {
    return key;
  }

  public void setKey(int value) {
    key = value;
  }

  public int getToRoom() {
    return toRoom;
  }

  public void setToRoom(int value) {
    toRoom = value;
  }
}
