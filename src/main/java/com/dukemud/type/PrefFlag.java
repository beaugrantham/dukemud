package com.dukemud.type;

/** Preference flags (C PRF_BRIEF ...): a bit of player_special_data_saved.pref. */
public enum PrefFlag implements Flag {
  BRIEF(0, "BRIEF", "PRF_BRIEF"),
  COMPACT(1, "COMPACT", "PRF_COMPACT"),
  DEAF(2, "DEAF", "PRF_DEAF"),
  NOTELL(3, "NO_TELL", "PRF_NOTELL"),
  DISPHP(4, "D_HP", "PRF_DISPHP"),
  DISPMANA(5, "D_MANA", "PRF_DISPMANA"),
  DISPMOVE(6, "D_MOVE", "PRF_DISPMOVE"),
  AUTOEXIT(7, "AUTOEX", "PRF_AUTOEXIT"),
  NOHASSLE(8, "NO_HASS", "PRF_NOHASSLE"),
  QUEST(9, "QUEST", "PRF_QUEST"),
  SUMMONABLE(10, "SUMN", "PRF_SUMMONABLE"),
  NOREPEAT(11, "NO_REP", "PRF_NOREPEAT"),
  HOLYLIGHT(12, "LIGHT", "PRF_HOLYLIGHT"),
  COLOR_1(13, "C1", "PRF_COLOR_1"),
  COLOR_2(14, "C2", "PRF_COLOR_2"),
  NOWIZ(15, "NO_WIZ", "PRF_NOWIZ"),
  LOG1(16, "L1", "PRF_LOG1"),
  LOG2(17, "L2", "PRF_LOG2"),
  NOAUCT(18, "NO_AUC", "PRF_NOAUCT"),
  NOGOSS(19, "NO_GOS", "PRF_NOGOSS"),
  NOGRATZ(20, "NO_GTZ", "PRF_NOGRATZ"),
  ROOMFLAGS(21, "RMFLG", "PRF_ROOMFLAGS"),
  DISPAUTO(22, "DISPAUTO", "PRF_DISPAUTO");

  /**
   * The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). As in the
   * C source (preference_bits[]) it has no entry for DISPAUTO, so that bit prints as UNDEFINED.
   */
  public static final String[] NAMES = {
    "BRIEF", "COMPACT", "DEAF", "NO_TELL", "D_HP", "D_MANA", "D_MOVE", "AUTOEX", "NO_HASS", "QUEST",
    "SUMN", "NO_REP", "LIGHT", "C1", "C2", "NO_WIZ", "L1", "L2", "NO_AUC", "NO_GOS", "NO_GTZ",
    "RMFLG", "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  PrefFlag(int bit, String displayName, String cName) {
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
