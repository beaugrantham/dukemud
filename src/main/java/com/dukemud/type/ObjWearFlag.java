package com.dukemud.type;

/** Take/wear flags (C ITEM_WEAR_TAKE ...): a bit of obj_flags.wear_flags. */
public enum ObjWearFlag implements Flag {
  TAKE(0, "TAKE", "ITEM_WEAR_TAKE"),
  FINGER(1, "FINGER", "ITEM_WEAR_FINGER"),
  NECK(2, "NECK", "ITEM_WEAR_NECK"),
  BODY(3, "BODY", "ITEM_WEAR_BODY"),
  HEAD(4, "HEAD", "ITEM_WEAR_HEAD"),
  LEGS(5, "LEGS", "ITEM_WEAR_LEGS"),
  FEET(6, "FEET", "ITEM_WEAR_FEET"),
  HANDS(7, "HANDS", "ITEM_WEAR_HANDS"),
  ARMS(8, "ARMS", "ITEM_WEAR_ARMS"),
  SHIELD(9, "SHIELD", "ITEM_WEAR_SHIELD"),
  ABOUT(10, "ABOUT", "ITEM_WEAR_ABOUT"),
  WAIST(11, "WAIST", "ITEM_WEAR_WAIST"),
  WRIST(12, "WRIST", "ITEM_WEAR_WRIST"),
  WIELD(13, "WIELD", "ITEM_WEAR_WIELD"),
  HOLD(14, "HOLD", "ITEM_WEAR_HOLD");

  /** The names as a C-style table ending in "\n", indexed by bit number, for sprintbit(). */
  public static final String[] NAMES = {
    "TAKE", "FINGER", "NECK", "BODY", "HEAD", "LEGS", "FEET", "HANDS", "ARMS", "SHIELD", "ABOUT",
    "WAIST", "WRIST", "WIELD", "HOLD", "\n"
  };

  private final int bit;
  private final String displayName;
  private final String cName;

  ObjWearFlag(int bit, String displayName, String cName) {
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
