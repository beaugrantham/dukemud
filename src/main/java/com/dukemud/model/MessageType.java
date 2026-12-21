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

public class MessageType {
  private MsgType dieMsg = new MsgType(); /* messages when death */
  private MsgType missMsg = new MsgType(); /* messages when miss */
  private MsgType hitMsg = new MsgType(); /* messages when hit */
  private MsgType godMsg = new MsgType(); /* messages when hit on god */
  private MessageType next; /* to next messages of this kind. */

  public MsgType getDieMsg() {
    return dieMsg;
  }

  public void setDieMsg(MsgType value) {
    this.dieMsg = value;
  }

  public MsgType getMissMsg() {
    return missMsg;
  }

  public void setMissMsg(MsgType value) {
    this.missMsg = value;
  }

  public MsgType getHitMsg() {
    return hitMsg;
  }

  public void setHitMsg(MsgType value) {
    this.hitMsg = value;
  }

  public MsgType getGodMsg() {
    return godMsg;
  }

  public void setGodMsg(MsgType value) {
    this.godMsg = value;
  }

  public MessageType getNext() {
    return next;
  }

  public void setNext(MessageType value) {
    this.next = value;
  }
}
