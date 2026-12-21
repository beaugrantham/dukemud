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

public class TxtQ {
  private TxtBlock head;
  private TxtBlock tail;

  public TxtBlock getHead() {
    return head;
  }

  public void setHead(TxtBlock value) {
    head = value;
  }

  public TxtBlock getTail() {
    return tail;
  }

  public void setTail(TxtBlock value) {
    tail = value;
  }
}
