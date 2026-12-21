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

/* Extra description: used in objects, mobiles, and rooms */
public class ExtraDescrData {
  private String keyword; /* Keyword in look/examine          */
  private String description; /* What to see                      */
  private ExtraDescrData next; /* Next in list                     */

  public String getKeyword() {
    return keyword;
  }

  public void setKeyword(String value) {
    keyword = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    description = value;
  }

  public ExtraDescrData getNext() {
    return next;
  }

  public void setNext(ExtraDescrData value) {
    next = value;
  }
}
