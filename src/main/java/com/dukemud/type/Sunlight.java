package com.dukemud.type;

/** Sun state for weather_data (SUN_* in structs.h). */
public enum Sunlight implements CEnum {
  DARK(0, "SUN_DARK"),
  RISE(1, "SUN_RISE"),
  LIGHT(2, "SUN_LIGHT"),
  SET(3, "SUN_SET");

  private final int value;
  private final String cName;

  Sunlight(int value, String cName) {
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

  /** The constant for a number read from a file. */
  public static Sunlight fromValue(int v) {
    for (Sunlight e : values()) {
      if (e.value == v) {
        return e;
      }
    }
    return DARK;
  }
}
