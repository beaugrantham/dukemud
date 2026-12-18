package com.dukemud.type;

import com.dukemud.Utils;

/** CharClass (CLASS_* in structs.h). */
public enum CharClass implements CEnum {
  UNDEFINED(-1, "Undefined", "CLASS_UNDEFINED"),
  MAGIC_USER(0, "Magic User", "CLASS_MAGIC_USER"),
  CLERIC(1, "Cleric", "CLASS_CLERIC"),
  THIEF(2, "Thief", "CLASS_THIEF"),
  WARRIOR(3, "Warrior", "CLASS_WARRIOR");

  private static final CharClass[] VALUES = values();

  /**
   * The playable classes' names as a C-style table ending in "\n" (pc_class_types), for
   * sprinttype().
   */
  public static final String[] NAMES = {"Magic User", "Cleric", "Thief", "Warrior", "\n"};

  private final int value;
  private final String displayName;
  private final String cName;

  CharClass(int value, String displayName, String cName) {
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
   * The CharClass for a number read from a file; one out of range is logged and read as undefined.
   */
  public static CharClass fromValue(int v) {
    for (CharClass e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    Utils.log("SYSERR: Unknown CharClass %d, using UNDEFINED.", v);
    return UNDEFINED;
  }
}
