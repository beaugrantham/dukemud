package com.dukemud.type;

import com.dukemud.Utils;

/** A character's sex (SEX_* in structs.h). */
public enum Sex implements CEnum {
  NEUTRAL(0, "neutral", "SEX_NEUTRAL"),
  MALE(1, "male", "SEX_MALE"),
  FEMALE(2, "female", "SEX_FEMALE");

  /** The names as a C-style table ending in "\n", for sprinttype() and searchBlock(). */
  public static final String[] NAMES = {"neutral", "male", "female", "\n"};

  private final int value;
  private final String displayName;
  private final String cName;

  Sex(int value, String displayName, String cName) {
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
   * The sex for a number read from a file. C stores any number in the byte; an out-of-range one
   * cannot be represented here and is read as neutral.
   */
  public static Sex fromValue(int v) {
    switch (v) {
      case 1:
        return MALE;
      case 2:
        return FEMALE;
      default:
        if (v != 0) {
          Utils.log("SYSERR: Unknown sex %d, using neutral.", v);
        }
        return NEUTRAL;
    }
  }

  /** Pronoun helpers behind HSHR, HSSH and HMHR. */
  public String hisHer() {
    return this == NEUTRAL ? "its" : (this == MALE ? "his" : "her");
  }

  public String heShe() {
    return this == NEUTRAL ? "it" : (this == MALE ? "he" : "she");
  }

  public String himHer() {
    return this == NEUTRAL ? "it" : (this == MALE ? "him" : "her");
  }
}
