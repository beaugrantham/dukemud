package com.dukemud.type;

/** Container flags (CONT_* in structs.h), kept in value[1] of a container object. */
public enum ContainerFlag implements Flag {
  CLOSEABLE(0, "CLOSEABLE", "CONT_CLOSEABLE"),
  PICKPROOF(1, "PICKPROOF", "CONT_PICKPROOF"),
  CLOSED(2, "CLOSED", "CONT_CLOSED"),
  LOCKED(3, "LOCKED", "CONT_LOCKED");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {"CLOSEABLE", "PICKPROOF", "CLOSED", "LOCKED", "\n"};

  private final int bit;
  private final String displayName;
  private final String cName;

  ContainerFlag(int bit, String displayName, String cName) {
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
