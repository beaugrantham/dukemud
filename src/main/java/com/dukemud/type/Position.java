package com.dukemud.type;

import com.dukemud.Utils;

/**
 * A character's position (POS_* in structs.h). Positions are ordered from DEAD to STANDING and the
 * code compares them with isBelow/isAtMost/isAbove/isAtLeast, as the C code uses < and >.
 */
public enum Position implements CEnum {
  DEAD(0, "Dead", "POS_DEAD"), /* dead */
  MORTALLYW(1, "Mortally wounded", "POS_MORTALLYW"), /* mortally wounded */
  INCAP(2, "Incapacitated", "POS_INCAP"), /* incapacitated */
  STUNNED(3, "Stunned", "POS_STUNNED"), /* stunned */
  SLEEPING(4, "Sleeping", "POS_SLEEPING"), /* sleeping */
  RESTING(5, "Resting", "POS_RESTING"), /* resting */
  SITTING(6, "Sitting", "POS_SITTING"), /* sitting */
  FIGHTING(7, "Fighting", "POS_FIGHTING"), /* fighting */
  STANDING(8, "Standing", "POS_STANDING"); /* standing */

  private static final Position[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "Dead",
    "Mortally wounded",
    "Incapacitated",
    "Stunned",
    "Sleeping",
    "Resting",
    "Sitting",
    "Fighting",
    "Standing",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;

  Position(int value, String displayName, String cName) {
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

  public boolean isBelow(Position p) {
    return value < p.value;
  }

  public boolean isAtMost(Position p) {
    return value <= p.value;
  }

  public boolean isAbove(Position p) {
    return value > p.value;
  }

  public boolean isAtLeast(Position p) {
    return value >= p.value;
  }

  /**
   * The position for a number read from a file. C stores any number; one out of range cannot be
   * represented here and is read as standing.
   */
  public static Position fromValue(int v) {
    if (v >= 0 && v < VALUES.length) {
      return VALUES[v];
    }
    Utils.log("SYSERR: Unknown position %d, using standing.", v);
    return STANDING;
  }
}
