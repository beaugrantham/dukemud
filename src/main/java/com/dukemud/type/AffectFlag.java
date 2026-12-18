package com.dukemud.type;

/**
 * Affect flags (C AFF_BLIND ...): a bit of an affect bitvector (char affectedBy, object affect
 * flags, affected_type).
 */
public enum AffectFlag implements Flag {
  BLIND(0, "BLIND", "AFF_BLIND"),
  INVISIBLE(1, "INVIS", "AFF_INVISIBLE"),
  DETECT_ALIGN(2, "DET-ALIGN", "AFF_DETECT_ALIGN"),
  DETECT_INVIS(3, "DET-INVIS", "AFF_DETECT_INVIS"),
  DETECT_MAGIC(4, "DET-MAGIC", "AFF_DETECT_MAGIC"),
  SENSE_LIFE(5, "SENSE-LIFE", "AFF_SENSE_LIFE"),
  WATERWALK(6, "WATWALK", "AFF_WATERWALK"),
  SANCTUARY(7, "SANCT", "AFF_SANCTUARY"),
  GROUP(8, "GROUP", "AFF_GROUP"),
  CURSE(9, "CURSE", "AFF_CURSE"),
  INFRAVISION(10, "INFRA", "AFF_INFRAVISION"),
  POISON(11, "POISON", "AFF_POISON"),
  PROTECT_EVIL(12, "PROT-EVIL", "AFF_PROTECT_EVIL"),
  PROTECT_GOOD(13, "PROT-GOOD", "AFF_PROTECT_GOOD"),
  SLEEP(14, "SLEEP", "AFF_SLEEP"),
  NOTRACK(15, "NO_TRACK", "AFF_NOTRACK"),
  UNUSED16(16, "UNUSED", "AFF_UNUSED16"),
  UNUSED17(17, "UNUSED", "AFF_UNUSED17"),
  SNEAK(18, "SNEAK", "AFF_SNEAK"),
  HIDE(19, "HIDE", "AFF_HIDE"),
  UNUSED20(20, "UNUSED", "AFF_UNUSED20"),
  CHARM(21, "CHARM", "AFF_CHARM");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "BLIND",
    "INVIS",
    "DET-ALIGN",
    "DET-INVIS",
    "DET-MAGIC",
    "SENSE-LIFE",
    "WATWALK",
    "SANCT",
    "GROUP",
    "CURSE",
    "INFRA",
    "POISON",
    "PROT-EVIL",
    "PROT-GOOD",
    "SLEEP",
    "NO_TRACK",
    "UNUSED",
    "UNUSED",
    "SNEAK",
    "HIDE",
    "UNUSED",
    "CHARM",
    "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  AffectFlag(int bit, String displayName, String cName) {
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
