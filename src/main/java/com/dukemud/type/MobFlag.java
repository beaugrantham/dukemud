package com.dukemud.type;

/** Mobile flags (C MOB_SPEC ...): a bit of char_specials.saved.act when the character is an NPC. */
public enum MobFlag implements Flag {
  SPEC(0, "SPEC", "MOB_SPEC"),
  SENTINEL(1, "SENTINEL", "MOB_SENTINEL"),
  SCAVENGER(2, "SCAVENGER", "MOB_SCAVENGER"),
  ISNPC(3, "ISNPC", "MOB_ISNPC"),
  AWARE(4, "AWARE", "MOB_AWARE"),
  AGGRESSIVE(5, "AGGR", "MOB_AGGRESSIVE"),
  STAY_ZONE(6, "STAY-ZONE", "MOB_STAY_ZONE"),
  WIMPY(7, "WIMPY", "MOB_WIMPY"),
  AGGR_EVIL(8, "AGGR_EVIL", "MOB_AGGR_EVIL"),
  AGGR_GOOD(9, "AGGR_GOOD", "MOB_AGGR_GOOD"),
  AGGR_NEUTRAL(10, "AGGR_NEUTRAL", "MOB_AGGR_NEUTRAL"),
  MEMORY(11, "MEMORY", "MOB_MEMORY"),
  HELPER(12, "HELPER", "MOB_HELPER"),
  NOCHARM(13, "NO_CHARM", "MOB_NOCHARM"),
  NOSUMMON(14, "NO_SUMMN", "MOB_NOSUMMON"),
  NOSLEEP(15, "NO_SLEEP", "MOB_NOSLEEP"),
  NOBASH(16, "NO_BASH", "MOB_NOBASH"),
  NOBLIND(17, "NO_BLIND", "MOB_NOBLIND"),
  NOTDEADYET(18, "DEAD", "MOB_NOTDEADYET");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "SPEC",
    "SENTINEL",
    "SCAVENGER",
    "ISNPC",
    "AWARE",
    "AGGR",
    "STAY-ZONE",
    "WIMPY",
    "AGGR_EVIL",
    "AGGR_GOOD",
    "AGGR_NEUTRAL",
    "MEMORY",
    "HELPER",
    "NO_CHARM",
    "NO_SUMMN",
    "NO_SLEEP",
    "NO_BASH",
    "NO_BLIND",
    "DEAD",
    "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  MobFlag(int bit, String displayName, String cName) {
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
