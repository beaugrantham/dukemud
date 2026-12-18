package com.dukemud.type;

/**
 * WearPosition (WEAR_* in structs.h).
 *
 * <p>NOTE: Don't confuse these constants with the ITEM_ bitvectors which control the valid places
 * you can wear a piece of equipment
 */
public enum WearPosition implements CEnum {
  LIGHT(0, "Used as light", "WEAR_LIGHT", "<used as light>      "),
  FINGER_R(1, "Worn on right finger", "WEAR_FINGER_R", "<worn on finger>     "),
  FINGER_L(2, "Worn on left finger", "WEAR_FINGER_L", "<worn on finger>     "),
  NECK_1(3, "First worn around Neck", "WEAR_NECK_1", "<worn around neck>   "),
  NECK_2(4, "Second worn around Neck", "WEAR_NECK_2", "<worn around neck>   "),
  BODY(5, "Worn on body", "WEAR_BODY", "<worn on body>       "),
  HEAD(6, "Worn on head", "WEAR_HEAD", "<worn on head>       "),
  LEGS(7, "Worn on legs", "WEAR_LEGS", "<worn on legs>       "),
  FEET(8, "Worn on feet", "WEAR_FEET", "<worn on feet>       "),
  HANDS(9, "Worn on hands", "WEAR_HANDS", "<worn on hands>      "),
  ARMS(10, "Worn on arms", "WEAR_ARMS", "<worn on arms>       "),
  SHIELD(11, "Worn as shield", "WEAR_SHIELD", "<worn as shield>     "),
  ABOUT(12, "Worn about body", "WEAR_ABOUT", "<worn about body>    "),
  WAIST(13, "Worn around waist", "WEAR_WAIST", "<worn about waist>   "),
  WRIST_R(14, "Worn around right wrist", "WEAR_WRIST_R", "<worn around wrist>  "),
  WRIST_L(15, "Worn around left wrist", "WEAR_WRIST_L", "<worn around wrist>  "),
  WIELD(16, "Wielded", "WEAR_WIELD", "<wielded>            "),
  HOLD(17, "Held", "WEAR_HOLD", "<held>               ");

  private static final WearPosition[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "Used as light",
    "Worn on right finger",
    "Worn on left finger",
    "First worn around Neck",
    "Second worn around Neck",
    "Worn on body",
    "Worn on head",
    "Worn on legs",
    "Worn on feet",
    "Worn on hands",
    "Worn on arms",
    "Worn as shield",
    "Worn about body",
    "Worn around waist",
    "Worn around right wrist",
    "Worn around left wrist",
    "Wielded",
    "Held",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;
  private final String wornLabel;

  WearPosition(int value, String displayName, String cName, String wornLabel) {
    this.value = value;
    this.displayName = displayName;
    this.cName = cName;
    this.wornLabel = wornLabel;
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

  /** The padded label shown beside an item in an equipment list (C: wear_where[]). */
  public String wornLabel() {
    return wornLabel;
  }

  /** The WearPosition for a number, or null when there is none (C uses -1 for "not worn"). */
  public static WearPosition fromValue(int v) {
    for (WearPosition e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    return null;
  }

  /**
   * The next slot, for paired positions: right finger -> left finger, neck 1 -> neck 2, right wrist
   * -> left wrist.
   */
  public WearPosition next() {
    return fromValue(value + 1);
  }
}
