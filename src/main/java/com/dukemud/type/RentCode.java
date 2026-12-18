package com.dukemud.type;

/** Rent codes in the header of a rent file (RENT_* in structs.h). */
public enum RentCode implements CEnum {
  UNDEF(0, "RENT_UNDEF"),
  CRASH(1, "RENT_CRASH"),
  RENTED(2, "RENT_RENTED"),
  CRYO(3, "RENT_CRYO"),
  FORCED(4, "RENT_FORCED"),
  TIMEDOUT(5, "RENT_TIMEDOUT");

  private final int value;
  private final String cName;

  RentCode(int value, String cName) {
    this.value = value;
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

  /**
   * The constant for a number read from a file; any number that is not a rent code reads as UNDEF
   * (RentInfo keeps the raw number).
   */
  public static RentCode fromValue(int v) {
    for (RentCode e : values()) {
      if (e.value == v) {
        return e;
      }
    }
    return UNDEF;
  }
}
