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

public class MessageList {
  private int aType; /* Attack type */
  private int numberOfAttacks; /* How many attack messages to chose from. */
  private MessageType msg; /* List of messages. */

  public int getAType() {
    return aType;
  }

  public void setAType(int value) {
    this.aType = value;
  }

  public int getNumberOfAttacks() {
    return numberOfAttacks;
  }

  public void setNumberOfAttacks(int value) {
    this.numberOfAttacks = value;
  }

  public MessageType getMsg() {
    return msg;
  }

  public void setMsg(MessageType value) {
    this.msg = value;
  }
}
