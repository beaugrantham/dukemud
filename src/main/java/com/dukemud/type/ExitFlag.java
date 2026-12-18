package com.dukemud.type;

/** Exit flags (EX_* in structs.h), kept in RoomDirectionData.exitInfo. */
public enum ExitFlag implements Flag {
  ISDOOR(0, "DOOR", "EX_ISDOOR"),
  CLOSED(1, "CLOSED", "EX_CLOSED"),
  LOCKED(2, "LOCKED", "EX_LOCKED"),
  PICKPROOF(3, "PICKPROOF", "EX_PICKPROOF");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {"DOOR", "CLOSED", "LOCKED", "PICKPROOF", "\n"};

  private final int bit;
  private final String displayName;
  private final String cName;

  ExitFlag(int bit, String displayName, String cName) {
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
