package com.dukemud.type;

/** Extra object flags (C ITEM_GLOW ...): a bit of obj_flags.extra_flags. */
public enum ObjExtraFlag implements Flag {
  GLOW(0, "GLOW", "ITEM_GLOW"),
  HUM(1, "HUM", "ITEM_HUM"),
  NORENT(2, "NO_RENT", "ITEM_NORENT"),
  NODONATE(3, "NO_DONATE", "ITEM_NODONATE"),
  NOINVIS(4, "NO_INVIS", "ITEM_NOINVIS"),
  INVISIBLE(5, "INVISIBLE", "ITEM_INVISIBLE"),
  MAGIC(6, "MAGIC", "ITEM_MAGIC"),
  NODROP(7, "NO_DROP", "ITEM_NODROP"),
  BLESS(8, "BLESS", "ITEM_BLESS"),
  ANTI_GOOD(9, "ANTI_GOOD", "ITEM_ANTI_GOOD"),
  ANTI_EVIL(10, "ANTI_EVIL", "ITEM_ANTI_EVIL"),
  ANTI_NEUTRAL(11, "ANTI_NEUTRAL", "ITEM_ANTI_NEUTRAL"),
  ANTI_MAGIC_USER(12, "ANTI_MAGE", "ITEM_ANTI_MAGIC_USER"),
  ANTI_CLERIC(13, "ANTI_CLERIC", "ITEM_ANTI_CLERIC"),
  ANTI_THIEF(14, "ANTI_THIEF", "ITEM_ANTI_THIEF"),
  ANTI_WARRIOR(15, "ANTI_WARRIOR", "ITEM_ANTI_WARRIOR"),
  NOSELL(16, "NO_SELL", "ITEM_NOSELL");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "GLOW",
    "HUM",
    "NO_RENT",
    "NO_DONATE",
    "NO_INVIS",
    "INVISIBLE",
    "MAGIC",
    "NO_DROP",
    "BLESS",
    "ANTI_GOOD",
    "ANTI_EVIL",
    "ANTI_NEUTRAL",
    "ANTI_MAGE",
    "ANTI_CLERIC",
    "ANTI_THIEF",
    "ANTI_WARRIOR",
    "NO_SELL",
    "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  ObjExtraFlag(int bit, String displayName, String cName) {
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
