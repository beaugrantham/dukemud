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

package com.dukemud;

import com.dukemud.Structs.TimeData;
import com.dukemud.type.CharClass;
import com.dukemud.type.Sex;

/* general player-related info, usually PC's and NPC's */
public class CharPlayerData {
  private String passwd; /* character's password      */
  private String name; /* PC / NPC s name (kill ...  )         */
  private String shortDescr; /* for NPC 'actions'                    */
  private String longDescr; /* for 'look'        */
  private String description; /* Extra descriptions                   */
  private String title; /* PC / NPC's title                     */
  private Sex sex = Sex.NEUTRAL; /* PC / NPC's sex                       */
  private CharClass chclass = CharClass.MAGIC_USER; /* PC / NPC's class (NPCs are 0, as in C)  */
  private int level; /* PC / NPC's level                     */
  private int hometown; /* PC s Hometown (zone)                 */
  private TimeData time = new TimeData(); /* PC's AGE in days                 */
  private int weight; /* PC / NPC's weight                    */
  private int height; /* PC / NPC's height                    */

  public String getPasswd() {
    return passwd;
  }

  public void setPasswd(String value) {
    this.passwd = value;
  }

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }

  public String getShortDescr() {
    return shortDescr;
  }

  public void setShortDescr(String value) {
    this.shortDescr = value;
  }

  public String getLongDescr() {
    return longDescr;
  }

  public void setLongDescr(String value) {
    this.longDescr = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String value) {
    this.title = value;
  }

  public Sex getSex() {
    return sex;
  }

  public void setSex(Sex value) {
    this.sex = value;
  }

  public CharClass getChclass() {
    return chclass;
  }

  public void setChclass(CharClass value) {
    this.chclass = value;
  }

  public int getLevel() {
    return level;
  }

  public void setLevel(int value) {
    this.level = value;
  }

  public int getHometown() {
    return hometown;
  }

  public void setHometown(int value) {
    this.hometown = value;
  }

  public TimeData getTime() {
    return time;
  }

  public void setTime(TimeData value) {
    this.time = value;
  }

  public int getWeight() {
    return weight;
  }

  public void setWeight(int value) {
    this.weight = value;
  }

  public int getHeight() {
    return height;
  }

  public void setHeight(int value) {
    this.height = value;
  }
}
