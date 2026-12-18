package com.dukemud.type;

import com.dukemud.Utils;

/** SectorType (SECT_* in structs.h). */
public enum SectorType implements CEnum {
  INSIDE(0, "Inside", "SECT_INSIDE"),
  CITY(1, "City", "SECT_CITY"),
  FIELD(2, "Field", "SECT_FIELD"),
  FOREST(3, "Forest", "SECT_FOREST"),
  HILLS(4, "Hills", "SECT_HILLS"),
  MOUNTAIN(5, "Mountains", "SECT_MOUNTAIN"),
  WATER_SWIM(6, "Water (Swim)", "SECT_WATER_SWIM"),
  WATER_NOSWIM(7, "Water (No Swim)", "SECT_WATER_NOSWIM"),
  FLYING(8, "In Flight", "SECT_FLYING"),
  UNDERWATER(9, "Underwater", "SECT_UNDERWATER");

  private static final SectorType[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "Inside",
    "City",
    "Field",
    "Forest",
    "Hills",
    "Mountains",
    "Water (Swim)",
    "Water (No Swim)",
    "In Flight",
    "Underwater",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;

  SectorType(int value, String displayName, String cName) {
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

  /**
   * The SectorType for a number read from a file; one out of range is logged and read as INSIDE.
   */
  public static SectorType fromValue(int v) {
    for (SectorType e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    Utils.log("SYSERR: Unknown SectorType %d, using INSIDE.", v);
    return INSIDE;
  }
}
