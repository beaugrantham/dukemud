package com.dukemud.type;

import com.dukemud.Utils;

/** ApplyType (APPLY_* in structs.h). */
public enum ApplyType implements CEnum {
  NONE(0, "NONE", "APPLY_NONE"),
  STR(1, "STR", "APPLY_STR"),
  DEX(2, "DEX", "APPLY_DEX"),
  INT(3, "INT", "APPLY_INT"),
  WIS(4, "WIS", "APPLY_WIS"),
  CON(5, "CON", "APPLY_CON"),
  CHA(6, "CHA", "APPLY_CHA"),
  CLASS(7, "CLASS", "APPLY_CLASS"),
  LEVEL(8, "LEVEL", "APPLY_LEVEL"),
  AGE(9, "AGE", "APPLY_AGE"),
  CHAR_WEIGHT(10, "CHAR_WEIGHT", "APPLY_CHAR_WEIGHT"),
  CHAR_HEIGHT(11, "CHAR_HEIGHT", "APPLY_CHAR_HEIGHT"),
  MANA(12, "MAXMANA", "APPLY_MANA"),
  HIT(13, "MAXHIT", "APPLY_HIT"),
  MOVE(14, "MAXMOVE", "APPLY_MOVE"),
  GOLD(15, "GOLD", "APPLY_GOLD"),
  EXP(16, "EXP", "APPLY_EXP"),
  AC(17, "ARMOR", "APPLY_AC"),
  HITROLL(18, "HITROLL", "APPLY_HITROLL"),
  DAMROLL(19, "DAMROLL", "APPLY_DAMROLL"),
  SAVING_PARA(20, "SAVING_PARA", "APPLY_SAVING_PARA"),
  SAVING_ROD(21, "SAVING_ROD", "APPLY_SAVING_ROD"),
  SAVING_PETRI(22, "SAVING_PETRI", "APPLY_SAVING_PETRI"),
  SAVING_BREATH(23, "SAVING_BREATH", "APPLY_SAVING_BREATH"),
  SAVING_SPELL(24, "SAVING_SPELL", "APPLY_SAVING_SPELL");

  private static final ApplyType[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "NONE",
    "STR",
    "DEX",
    "INT",
    "WIS",
    "CON",
    "CHA",
    "CLASS",
    "LEVEL",
    "AGE",
    "CHAR_WEIGHT",
    "CHAR_HEIGHT",
    "MAXMANA",
    "MAXHIT",
    "MAXMOVE",
    "GOLD",
    "EXP",
    "ARMOR",
    "HITROLL",
    "DAMROLL",
    "SAVING_PARA",
    "SAVING_ROD",
    "SAVING_PETRI",
    "SAVING_BREATH",
    "SAVING_SPELL",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;

  ApplyType(int value, String displayName, String cName) {
    this.value = value;
    this.displayName = displayName;
    this.cName = cName;
  }

  @Override
  public int value() {
    return value;
  }

  @Override
  public String cName() {
    return cName;
  }

  public String displayName() {
    return displayName;
  }

  /** The ApplyType for a number read from a file; one out of range is logged and read as NONE. */
  public static ApplyType fromValue(int v) {
    for (ApplyType e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    Utils.log("SYSERR: Unknown ApplyType %d, using NONE.", v);
    return NONE;
  }
}
