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

/* These data contain information about a players time data */
public class TimeData {
  private long birth; /* This represents the characters age                */
  private long logon; /* Time of the last logon (used to calculate played) */
  private int played; /* This is the total accumulated time played in secs */

  public long getBirth() {
    return birth;
  }

  public void setBirth(long value) {
    birth = value;
  }

  public long getLogon() {
    return logon;
  }

  public void setLogon(long value) {
    logon = value;
  }

  public int getPlayed() {
    return played;
  }

  public void setPlayed(int value) {
    played = value;
  }
}
