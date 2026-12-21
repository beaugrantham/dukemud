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

/* This structure is purely intended to be an easy way to transfer */
/* and return information about time (real or mudwise).            */
public class TimeInfoData {
  private int hours;
  private int day;
  private int month;
  private int year;

  public int getHours() {
    return hours;
  }

  public void setHours(int value) {
    hours = value;
  }

  public int getDay() {
    return day;
  }

  public void setDay(int value) {
    day = value;
  }

  public int getMonth() {
    return month;
  }

  public void setMonth(int value) {
    month = value;
  }

  public int getYear() {
    return year;
  }

  public void setYear(int value) {
    year = value;
  }
}
