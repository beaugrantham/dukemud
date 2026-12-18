package com.dukemud.type;

/** Player flags (C PLR_KILLER ...): a bit of char_specials.saved.act when the character is a PC. */
public enum PlayerFlag implements Flag {
  KILLER(0, "KILLER", "PLR_KILLER"),
  THIEF(1, "THIEF", "PLR_THIEF"),
  FROZEN(2, "FROZEN", "PLR_FROZEN"),
  DONTSET(3, "DONTSET", "PLR_DONTSET"),
  WRITING(4, "WRITING", "PLR_WRITING"),
  MAILING(5, "MAILING", "PLR_MAILING"),
  CRASH(6, "CSH", "PLR_CRASH"),
  SITEOK(7, "SITEOK", "PLR_SITEOK"),
  NOSHOUT(8, "NOSHOUT", "PLR_NOSHOUT"),
  NOTITLE(9, "NOTITLE", "PLR_NOTITLE"),
  DELETED(10, "DELETED", "PLR_DELETED"),
  LOADROOM(11, "LOADRM", "PLR_LOADROOM"),
  NOWIZLIST(12, "NO_WIZL", "PLR_NOWIZLIST"),
  NODELETE(13, "NO_DEL", "PLR_NODELETE"),
  INVSTART(14, "INVST", "PLR_INVSTART"),
  CRYO(15, "CRYO", "PLR_CRYO"),
  NOTDEADYET(16, "DEAD", "PLR_NOTDEADYET");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "KILLER", "THIEF", "FROZEN", "DONTSET", "WRITING", "MAILING", "CSH", "SITEOK", "NOSHOUT",
    "NOTITLE", "DELETED", "LOADRM", "NO_WIZL", "NO_DEL", "INVST", "CRYO", "DEAD", "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  PlayerFlag(int bit, String displayName, String cName) {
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
