package com.dukemud.type;

import com.dukemud.Utils;

/**
 * The liquids of drink containers and fountains (LIQ_* in structs.h). The number is stored in
 * value[2] of the object; this enum also holds what C keeps in four parallel tables: drinks[] (the
 * name shown to players), drink_name[] (the keyword that must end the object's alias list),
 * color_liquid[] and drink_aff[][] (the effect on drunkenness, hunger and thirst of one sip).
 */
public enum Liquid implements CEnum {
  WATER(0, "LIQ_WATER", "water", "water", "clear", 0, 1, 10),
  BEER(1, "LIQ_BEER", "beer", "beer", "brown", 3, 2, 5),
  WINE(2, "LIQ_WINE", "wine", "wine", "clear", 5, 2, 5),
  ALE(3, "LIQ_ALE", "ale", "ale", "brown", 2, 2, 5),
  DARKALE(4, "LIQ_DARKALE", "dark ale", "ale", "dark", 1, 2, 5),
  WHISKY(5, "LIQ_WHISKY", "whisky", "whisky", "golden", 6, 1, 4),
  LEMONADE(6, "LIQ_LEMONADE", "lemonade", "lemonade", "red", 0, 1, 8),
  FIREBRT(7, "LIQ_FIREBRT", "firebreather", "firebreather", "green", 10, 0, 0),
  LOCALSPC(8, "LIQ_LOCALSPC", "local speciality", "local", "clear", 3, 3, 3),
  SLIME(9, "LIQ_SLIME", "slime mold juice", "juice", "light green", 0, 4, -8),
  MILK(10, "LIQ_MILK", "milk", "milk", "white", 0, 3, 6),
  TEA(11, "LIQ_TEA", "tea", "tea", "brown", 0, 1, 6),
  COFFE(12, "LIQ_COFFE", "coffee", "coffee", "black", 0, 1, 6),
  BLOOD(13, "LIQ_BLOOD", "blood", "blood", "red", 0, 2, -1),
  SALTWATER(14, "LIQ_SALTWATER", "salt water", "salt", "clear", 0, 1, -2),
  CLEARWATER(15, "LIQ_CLEARWATER", "clear water", "water", "crystal clear", 0, 0, 13);

  /** drinks[] as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "water",
    "beer",
    "wine",
    "ale",
    "dark ale",
    "whisky",
    "lemonade",
    "firebreather",
    "local speciality",
    "slime mold juice",
    "milk",
    "tea",
    "coffee",
    "blood",
    "salt water",
    "clear water",
    "\n"
  };

  /** drinknames[] as a C-style table ending in "\n", for searchBlock(). */
  public static final String[] KEYWORDS = {
    "water",
    "beer",
    "wine",
    "ale",
    "ale",
    "whisky",
    "lemonade",
    "firebreather",
    "local",
    "juice",
    "milk",
    "tea",
    "coffee",
    "blood",
    "salt",
    "water",
    "\n"
  };

  /** color_liquid[] as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] COLORS = {
    "clear",
    "brown",
    "clear",
    "brown",
    "dark",
    "golden",
    "red",
    "green",
    "clear",
    "light green",
    "white",
    "brown",
    "black",
    "red",
    "clear",
    "crystal clear",
    "\n"
  };

  private final int value;
  private final String cName;
  private final String displayName;
  private final String keyword;
  private final String color;
  private final int drunk;
  private final int full;
  private final int thirst;

  Liquid(
      int value,
      String cName,
      String displayName,
      String keyword,
      String color,
      int drunk,
      int full,
      int thirst) {
    this.value = value;
    this.cName = cName;
    this.displayName = displayName;
    this.keyword = keyword;
    this.color = color;
    this.drunk = drunk;
    this.full = full;
    this.thirst = thirst;
  }

  @Override
  public int value() {
    return value;
  }

  @Override
  public String cName() {
    return cName;
  }

  /** C: drinks[] */
  public String displayName() {
    return displayName;
  }

  /** C: drinknames[] */
  public String keyword() {
    return keyword;
  }

  /** C: color_liquid[] */
  public String color() {
    return color;
  }

  /** C: drink_aff[][DRUNK] */
  public int drunk() {
    return drunk;
  }

  /** C: drink_aff[][FULL] */
  public int full() {
    return full;
  }

  /** C: drink_aff[][THIRST] */
  public int thirst() {
    return thirst;
  }

  /**
   * The liquid for the number stored in an object. C indexes its tables with any number the object
   * file holds (reading outside them); a number that is not a liquid is logged and read as water.
   */
  public static Liquid fromValue(int v) {
    Liquid[] all = values();
    if (v >= 0 && v < all.length) {
      return all[v];
    }
    Utils.log("SYSERR: Unknown liquid %d, using water.", v);
    return WATER;
  }
}
