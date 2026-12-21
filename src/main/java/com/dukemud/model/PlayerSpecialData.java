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

import com.dukemud.Interpreter;

/*
 * Specials needed only by PCs, not NPCs.  Space for this structure is
 * not allocated in memory for NPCs, but it is for PCs and the portion
 * of it labelled 'saved' is saved in the playerfile.  This structure can
 * be changed freely; beware, though, that changing the contents of
 * player_special_data_saved will corrupt the playerfile.
 */
public class PlayerSpecialData {
  private PlayerSpecialDataSaved saved = new PlayerSpecialDataSaved();

  private String poofin; /* Description on arrival of a god.     */
  private String poofout; /* Description upon a god's exit.       */
  private Interpreter.AliasData aliases; /* Character's aliases */
  private long lastTell; /* idnum of last tell from */
  private Object lastOlcTarg; /* olc control */
  private int lastOlcMode; /* olc control */

  public PlayerSpecialDataSaved getSaved() {
    return saved;
  }

  public void setSaved(PlayerSpecialDataSaved value) {
    this.saved = value;
  }

  public String getPoofin() {
    return poofin;
  }

  public void setPoofin(String value) {
    this.poofin = value;
  }

  public String getPoofout() {
    return poofout;
  }

  public void setPoofout(String value) {
    this.poofout = value;
  }

  public Interpreter.AliasData getAliases() {
    return aliases;
  }

  public void setAliases(Interpreter.AliasData value) {
    this.aliases = value;
  }

  public long getLastTell() {
    return lastTell;
  }

  public void setLastTell(long value) {
    this.lastTell = value;
  }

  public Object getLastOlcTarg() {
    return lastOlcTarg;
  }

  public void setLastOlcTarg(Object value) {
    this.lastOlcTarg = value;
  }

  public int getLastOlcMode() {
    return lastOlcMode;
  }

  public void setLastOlcMode(int value) {
    this.lastOlcMode = value;
  }
}
