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

import static com.dukemud.Structs.NUM_OF_DIRS;

import com.dukemud.Structs.ExtraDescrData;
import com.dukemud.Structs.RoomDirectionData;
import com.dukemud.Structs.Special;
import com.dukemud.type.Direction;
import com.dukemud.type.Flags;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;

/* ================== Memory Structure for room ======================= */
public class RoomData {
  private int number; /* Rooms number (vnum)       */
  private int zone; /* Room zone (for resetting)          */
  private SectorType sectorType = SectorType.INSIDE; /* sector type (move/hide)            */
  private String name; /* Rooms name 'You are ...'           */
  private String description; /* Shown when entered                 */
  private ExtraDescrData exDescription; /* for examine/look       */
  private RoomDirectionData[] dirOption = new RoomDirectionData[NUM_OF_DIRS]; /* Directions */

  /** C: room->number (the vnum) */
  public int getNumber() {
    return number;
  }

  public void setNumber(int value) {
    number = value;
  }

  /** C: room->zone */
  public int getZone() {
    return zone;
  }

  public void setZone(int value) {
    zone = value;
  }

  /** C: room->sector_type */
  public SectorType getSectorType() {
    return sectorType;
  }

  public void setSectorType(SectorType value) {
    sectorType = value;
  }

  /** C: room->name */
  public String getName() {
    return name;
  }

  public void setName(String value) {
    name = value;
  }

  /** C: room->description */
  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    description = value;
  }

  /** C: room->ex_description */
  public ExtraDescrData getExDescription() {
    return exDescription;
  }

  public void setExDescription(ExtraDescrData value) {
    exDescription = value;
  }

  /** C: room->room_flags as a raw bitvector (see flags()) */
  public int getRoomFlags() {
    return roomFlags;
  }

  public void setRoomFlags(int value) {
    roomFlags = value;
  }

  /** C: room->light */
  public int getLight() {
    return light;
  }

  public void setLight(int value) {
    light = value;
  }

  /** C: room->func */
  public Special getFunc() {
    return func;
  }

  public void setFunc(Special value) {
    func = value;
  }

  /** C: room->dir_option[], indexed by direction number; null where there is no exit. */
  public RoomDirectionData[] getDirOption() {
    return dirOption;
  }

  public RoomDirectionData getDirOption(int dir) {
    return dirOption[dir];
  }

  public void setDirOption(int dir, RoomDirectionData value) {
    dirOption[dir] = value;
  }

  public RoomDirectionData exit(Direction d) {
    return dirOption[d.value()];
  }

  private int roomFlags; /* DEATH,DARK ... etc (raw bitvector, see flags()) */

  private int light; /* Number of lightsources in room     */
  private Special func;

  private ObjData contents; /* List of items in room              */
  private CharData people; /* List of NPC / PC in room           */

  /** C: room->contents (items in the room) */
  public ObjData getContents() {
    return contents;
  }

  public void setContents(ObjData value) {
    contents = value;
  }

  /** C: room->people (characters in the room) */
  public CharData getPeople() {
    return people;
  }

  public void setPeople(CharData value) {
    people = value;
  }

  public Flags<RoomFlag> flags() {
    return Flags.fromBits(roomFlags);
  }

  public void flags(Flags<RoomFlag> f) {
    roomFlags = (int) f.bits();
  }

  /** True if any of the flags is set. */
  public boolean isFlagged(RoomFlag... f) {
    return flags().hasAny(f);
  }

  public void setFlag(RoomFlag... f) {
    flags(flags().with(f));
  }

  public void removeFlag(RoomFlag... f) {
    flags(flags().without(f));
  }

  public void toggleFlag(RoomFlag f) {
    flags(flags().toggled(f));
  }
}
