package com.dukemud.type;

import com.dukemud.Utils;

/** ItemType (ITEM_* in structs.h). */
public enum ItemType implements CEnum {
  UNDEFINED(
      0, "UNDEFINED", "ITEM_UNDEFINED"), /* not a C constant: type 0 appears in tables and files */
  LIGHT(1, "LIGHT", "ITEM_LIGHT"),
  SCROLL(2, "SCROLL", "ITEM_SCROLL"),
  WAND(3, "WAND", "ITEM_WAND"),
  STAFF(4, "STAFF", "ITEM_STAFF"),
  WEAPON(5, "WEAPON", "ITEM_WEAPON"),
  FIREWEAPON(6, "FIRE WEAPON", "ITEM_FIREWEAPON"),
  MISSILE(7, "MISSILE", "ITEM_MISSILE"),
  TREASURE(8, "TREASURE", "ITEM_TREASURE"),
  ARMOR(9, "ARMOR", "ITEM_ARMOR"),
  POTION(10, "POTION", "ITEM_POTION"),
  WORN(11, "WORN", "ITEM_WORN"),
  OTHER(12, "OTHER", "ITEM_OTHER"),
  TRASH(13, "TRASH", "ITEM_TRASH"),
  TRAP(14, "TRAP", "ITEM_TRAP"),
  CONTAINER(15, "CONTAINER", "ITEM_CONTAINER"),
  NOTE(16, "NOTE", "ITEM_NOTE"),
  DRINKCON(17, "LIQ CONTAINER", "ITEM_DRINKCON"),
  KEY(18, "KEY", "ITEM_KEY"),
  FOOD(19, "FOOD", "ITEM_FOOD"),
  MONEY(20, "MONEY", "ITEM_MONEY"),
  PEN(21, "PEN", "ITEM_PEN"),
  BOAT(22, "BOAT", "ITEM_BOAT"),
  FOUNTAIN(23, "FOUNTAIN", "ITEM_FOUNTAIN");

  private static final ItemType[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "UNDEFINED",
    "LIGHT",
    "SCROLL",
    "WAND",
    "STAFF",
    "WEAPON",
    "FIRE WEAPON",
    "MISSILE",
    "TREASURE",
    "ARMOR",
    "POTION",
    "WORN",
    "OTHER",
    "TRASH",
    "TRAP",
    "CONTAINER",
    "NOTE",
    "LIQ CONTAINER",
    "KEY",
    "FOOD",
    "MONEY",
    "PEN",
    "BOAT",
    "FOUNTAIN",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;

  ItemType(int value, String displayName, String cName) {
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

  /** The ItemType for a number read from a file; one out of range is logged and read as LIGHT. */
  public static ItemType fromValue(int v) {
    for (ItemType e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    Utils.log("SYSERR: Unknown ItemType %d, using UNDEFINED.", v);
    return UNDEFINED;
  }
}
