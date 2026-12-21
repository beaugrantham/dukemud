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

/* memory structure for characters */
public class MemoryRec {
  /* struct memory_rec_struct / memory_rec */
  private long id;
  private MemoryRec next;

  public long getId() {
    return id;
  }

  public void setId(long value) {
    id = value;
  }

  public MemoryRec getNext() {
    return next;
  }

  public void setNext(MemoryRec value) {
    next = value;
  }
}
