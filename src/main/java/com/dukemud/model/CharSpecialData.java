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

import com.dukemud.type.Position;

/* Special playing constants shared by PCs and NPCs which aren't in pfile */
public class CharSpecialData {
  private CharData fighting; /* Opponent */
  private CharData hunting; /* Char hunted by this char */

  private Position position = Position.DEAD; /* Standing, fighting, sleeping, etc. */

  private int carryWeight; /* Carried weight */
  private int carryItems; /* Number of items carried */
  private int timer; /* Timer for update */

  private CharSpecialDataSaved saved = new CharSpecialDataSaved(); /* constants saved in plrfile */

  public CharData getFighting() {
    return fighting;
  }

  public void setFighting(CharData value) {
    this.fighting = value;
  }

  public CharData getHunting() {
    return hunting;
  }

  public void setHunting(CharData value) {
    this.hunting = value;
  }

  public Position getPosition() {
    return position;
  }

  public void setPosition(Position value) {
    this.position = value;
  }

  public int getCarryWeight() {
    return carryWeight;
  }

  public void setCarryWeight(int value) {
    this.carryWeight = value;
  }

  public int getCarryItems() {
    return carryItems;
  }

  public void setCarryItems(int value) {
    this.carryItems = value;
  }

  public int getTimer() {
    return timer;
  }

  public void setTimer(int value) {
    this.timer = value;
  }

  public CharSpecialDataSaved getSaved() {
    return saved;
  }

  public void setSaved(CharSpecialDataSaved value) {
    this.saved = value;
  }
}
