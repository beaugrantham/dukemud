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

import static com.dukemud.Structs.EXDSCR_LENGTH;
import static com.dukemud.Structs.HOST_LENGTH;
import static com.dukemud.Structs.MAX_AFFECT;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Structs.MAX_PWD_LENGTH;
import static com.dukemud.Structs.MAX_TITLE_LENGTH;
import static com.dukemud.Structs.getCstr;
import static com.dukemud.Structs.putCstr;

import java.nio.ByteBuffer;

/* ==================== File Structure for Player ======================= */
/*             BEWARE: Changing it will ruin the playerfile   */
/* 64-bit Linux layout: 1608 bytes per record                                */
public class CharFileU {
  public static final int SIZE = 1608;

  /* char_player_data */
  public String name; /* char[MAX_NAME_LENGTH+1]  @0   */
  public String description; /* char[EXDSCR_LENGTH]      @21  */
  public String title; /* char[MAX_TITLE_LENGTH+1] @261 */
  public int sex; /* @342 */
  public int chclass; /* @343 */
  public int level; /* @344 */
  public int hometown; /* sh_int @346 */
  public long birth; /* Time of birth of character     @352 */
  public int played; /* Number of secs played in total @360 */
  public int weight; /* ubyte @364 */
  public int height; /* ubyte @365 */

  public String pwd; /* character's password char[MAX_PWD_LENGTH+1] @366 */

  public CharSpecialDataSaved charSpecialsSaved = new CharSpecialDataSaved(); /* @384 */
  public PlayerSpecialDataSaved playerSpecialsSaved = new PlayerSpecialDataSaved(); /* @432 */
  public CharAbilityData abilities = new CharAbilityData(); /* @760 */
  public CharPointData points = new CharPointData(); /* @768 */
  public AffectedType[] affected = new AffectedType[MAX_AFFECT]; /* @800 */

  public long lastLogon; /* Time (in secs) of last logon @1568 */
  public String host; /* host of last logon char[HOST_LENGTH+1] @1576 */

  public CharFileU() {
    for (int i = 0; i < MAX_AFFECT; i++) {
      affected[i] = new AffectedType();
    }
  }

  /* Read one record located at byte offset 'o' of 'b' (little-endian). */
  public static CharFileU read(ByteBuffer b, int o) {
    CharFileU c = new CharFileU();
    c.name = getCstr(b, o, MAX_NAME_LENGTH + 1);
    c.description = getCstr(b, o + 21, EXDSCR_LENGTH);
    c.title = getCstr(b, o + 261, MAX_TITLE_LENGTH + 1);
    c.sex = b.get(o + 342);
    c.chclass = b.get(o + 343);
    c.level = b.get(o + 344);
    c.hometown = b.getShort(o + 346);
    c.birth = b.getLong(o + 352);
    c.played = b.getInt(o + 360);
    c.weight = b.get(o + 364) & 0xFF;
    c.height = b.get(o + 365) & 0xFF;
    c.pwd = getCstr(b, o + 366, MAX_PWD_LENGTH + 1);
    c.charSpecialsSaved = CharSpecialDataSaved.read(b, o + 384);
    c.playerSpecialsSaved = PlayerSpecialDataSaved.read(b, o + 432);
    c.abilities = CharAbilityData.read(b, o + 760);
    c.points = CharPointData.read(b, o + 768);
    for (int i = 0; i < MAX_AFFECT; i++) {
      c.affected[i] = AffectedType.read(b, o + 800 + AffectedType.SIZE * i);
    }
    c.lastLogon = b.getLong(o + 1568);
    c.host = getCstr(b, o + 1576, HOST_LENGTH + 1);
    return c;
  }

  /* Write one record at byte offset 'o' (padding bytes are zeroed). */
  public void write(ByteBuffer b, int o) {
    for (int i = 0; i < SIZE; i++) {
      b.put(o + i, (byte) 0);
    }
    putCstr(b, o, MAX_NAME_LENGTH + 1, name);
    putCstr(b, o + 21, EXDSCR_LENGTH, description);
    putCstr(b, o + 261, MAX_TITLE_LENGTH + 1, title);
    b.put(o + 342, (byte) sex);
    b.put(o + 343, (byte) chclass);
    b.put(o + 344, (byte) level);
    b.putShort(o + 346, (short) hometown);
    b.putLong(o + 352, birth);
    b.putInt(o + 360, played);
    b.put(o + 364, (byte) weight);
    b.put(o + 365, (byte) height);
    putCstr(b, o + 366, MAX_PWD_LENGTH + 1, pwd);
    charSpecialsSaved.write(b, o + 384);
    playerSpecialsSaved.write(b, o + 432);
    abilities.write(b, o + 760);
    points.write(b, o + 768);
    for (int i = 0; i < MAX_AFFECT; i++) {
      affected[i].write(b, o + 800 + AffectedType.SIZE * i);
    }
    b.putLong(o + 1568, lastLogon);
    putCstr(b, o + 1576, HOST_LENGTH + 1, host);
  }
}
