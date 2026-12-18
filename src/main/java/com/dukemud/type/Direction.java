package com.dukemud.type;

/** A compass direction out of a room (NORTH..DOWN in structs.h). */
public enum Direction implements CEnum {
  NORTH(0, "north", "NORTH"),
  EAST(1, "east", "EAST"),
  SOUTH(2, "south", "SOUTH"),
  WEST(3, "west", "WEST"),
  UP(4, "up", "UP"),
  DOWN(5, "down", "DOWN");

  private static final Direction[] VALUES = values();

  /** The names as a C-style table ending in "\n" (the C table dirs[]), for searchBlock(). */
  public static final String[] NAMES = {"north", "east", "south", "west", "up", "down", "\n"};

  private final int value;
  private final String displayName;
  private final String cName;

  Direction(int value, String displayName, String cName) {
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

  /** The opposite direction (the C table rev_dir[]). */
  public Direction opposite() {
    return VALUES[value ^ (value < 4 ? 2 : 1)];
  }

  /** The Direction for a number, or null when it is not 0..5. */
  public static Direction fromValue(int v) {
    return v >= 0 && v < VALUES.length ? VALUES[v] : null;
  }
}
