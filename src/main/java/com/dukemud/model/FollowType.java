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

/* Structure used for chars following other chars */
public class FollowType {
  private CharData follower;
  private FollowType next;

  public CharData getFollower() {
    return follower;
  }

  public void setFollower(CharData value) {
    follower = value;
  }

  public FollowType getNext() {
    return next;
  }

  public void setNext(FollowType value) {
    next = value;
  }
}
