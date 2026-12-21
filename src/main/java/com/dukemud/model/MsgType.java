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

public class MsgType {
  private String attackerMsg; /* message to attacker */
  private String victimMsg; /* message to victim   */
  private String roomMsg; /* message to room     */

  public String getAttackerMsg() {
    return attackerMsg;
  }

  public void setAttackerMsg(String value) {
    this.attackerMsg = value;
  }

  public String getVictimMsg() {
    return victimMsg;
  }

  public void setVictimMsg(String value) {
    this.victimMsg = value;
  }

  public String getRoomMsg() {
    return roomMsg;
  }

  public void setRoomMsg(String value) {
    this.roomMsg = value;
  }
}
