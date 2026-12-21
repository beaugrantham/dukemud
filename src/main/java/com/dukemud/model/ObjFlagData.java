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

import com.dukemud.type.ItemType;

/* object flags; used in obj_data */
public class ObjFlagData {
  private int[] value = new int[4]; /* Values of the item (see list)    */
  private ItemType typeFlag = ItemType.UNDEFINED; /* Type of item     */
  private int wearFlags; /* Where you can wear it     */
  private int extraFlags; /* If it hums, glows, etc.     */
  private int weight; /* Weigt what else                  */
  private int cost; /* Value when sold (gp.)            */
  private int costPerDay; /* Cost to keep pr. real day        */
  private int timer; /* Timer for object                 */
  private long bitvector; /* To set chars bits                */

  public int[] getValue() {
    return value;
  }

  public void setValue(int[] value) {
    this.value = value;
  }

  public int getValue(int i) {
    return value[i];
  }

  public void setValue(int i, int v) {
    value[i] = v;
  }

  public ItemType getTypeFlag() {
    return typeFlag;
  }

  public void setTypeFlag(ItemType value) {
    typeFlag = value;
  }

  public int getWearFlags() {
    return wearFlags;
  }

  public void setWearFlags(int value) {
    wearFlags = value;
  }

  public int getExtraFlags() {
    return extraFlags;
  }

  public void setExtraFlags(int value) {
    extraFlags = value;
  }

  public int getWeight() {
    return weight;
  }

  public void setWeight(int value) {
    weight = value;
  }

  public int getCost() {
    return cost;
  }

  public void setCost(int value) {
    cost = value;
  }

  public int getCostPerDay() {
    return costPerDay;
  }

  public void setCostPerDay(int value) {
    costPerDay = value;
  }

  public int getTimer() {
    return timer;
  }

  public void setTimer(int value) {
    timer = value;
  }

  public long getBitvector() {
    return bitvector;
  }

  public void setBitvector(long value) {
    bitvector = value;
  }
}
