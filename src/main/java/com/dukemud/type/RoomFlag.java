package com.dukemud.type;

/** Room flags (ROOM_* in structs.h), kept in RoomData.roomFlags. */
public enum RoomFlag implements Flag {
  DARK(0, "DARK", "ROOM_DARK"),
  DEATH(1, "DEATH", "ROOM_DEATH"),
  NOMOB(2, "NO_MOB", "ROOM_NOMOB"),
  INDOORS(3, "INDOORS", "ROOM_INDOORS"),
  PEACEFUL(4, "PEACEFUL", "ROOM_PEACEFUL"),
  SOUNDPROOF(5, "SOUNDPROOF", "ROOM_SOUNDPROOF"),
  NOTRACK(6, "NO_TRACK", "ROOM_NOTRACK"),
  NOMAGIC(7, "NO_MAGIC", "ROOM_NOMAGIC"),
  TUNNEL(8, "TUNNEL", "ROOM_TUNNEL"),
  PRIVATE(9, "PRIVATE", "ROOM_PRIVATE"),
  GODROOM(10, "GODROOM", "ROOM_GODROOM"),
  HOUSE(11, "HOUSE", "ROOM_HOUSE"),
  HOUSE_CRASH(12, "HCRSH", "ROOM_HOUSE_CRASH"),
  ATRIUM(13, "ATRIUM", "ROOM_ATRIUM"),
  OLC(14, "OLC", "ROOM_OLC"),
  BFS_MARK(15, "*", "ROOM_BFS_MARK");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "DARK",
    "DEATH",
    "NO_MOB",
    "INDOORS",
    "PEACEFUL",
    "SOUNDPROOF",
    "NO_TRACK",
    "NO_MAGIC",
    "TUNNEL",
    "PRIVATE",
    "GODROOM",
    "HOUSE",
    "HCRSH",
    "ATRIUM",
    "OLC",
    "*",
    "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  RoomFlag(int bit, String displayName, String cName) {
    this.bit = bit;
    this.displayName = displayName;
    this.cName = cName;
  }

  @Override
  public int bit() {
    return bit;
  }

  @Override
  public int value() {
    return 1 << bit;
  }

  @Override
  public String cName() {
    return cName;
  }

  public String displayName() {
    return displayName;
  }
}
