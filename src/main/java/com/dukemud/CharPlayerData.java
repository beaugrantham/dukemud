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
  public String passwd; /* character's password      */
  public String name; /* PC / NPC s name (kill ...  )         */
  public String shortDescr; /* for NPC 'actions'                    */
  public String longDescr; /* for 'look'        */
  public String description; /* Extra descriptions                   */
  public String title; /* PC / NPC's title                     */
  public Sex sex = Sex.NEUTRAL; /* PC / NPC's sex                       */
  public CharClass chclass = CharClass.MAGIC_USER; /* PC / NPC's class (NPCs are 0, as in C)  */
  public int level; /* PC / NPC's level                     */
  public int hometown; /* PC s Hometown (zone)                 */
  public TimeData time = new TimeData(); /* PC's AGE in days                 */
  public int weight; /* PC / NPC's weight                    */
  public int height; /* PC / NPC's height                    */
}
