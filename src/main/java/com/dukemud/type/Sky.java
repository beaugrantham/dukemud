package com.dukemud.type;

/** Sky conditions for weather_data (SKY_* in structs.h). */
public enum Sky implements CEnum {
  CLOUDLESS(0, "SKY_CLOUDLESS"),
  CLOUDY(1, "SKY_CLOUDY"),
  RAINING(2, "SKY_RAINING"),
  LIGHTNING(3, "SKY_LIGHTNING");

  private final int value;
  private final String cName;

  Sky(int value, String cName) {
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
  public static Sky fromValue(int v) {
    for (Sky e : values()) {
      if (e.value == v) {
        return e;
      }
    }
    return CLOUDLESS;
  }
}
