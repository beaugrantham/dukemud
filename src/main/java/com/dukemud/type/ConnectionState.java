package com.dukemud.type;

import com.dukemud.Utils;

/** ConnectionState (CON_* in structs.h). */
public enum ConnectionState implements CEnum {
  PLAYING(0, "Playing", "CON_PLAYING"),
  CLOSE(1, "Disconnecting", "CON_CLOSE"),
  GET_NAME(2, "Get name", "CON_GET_NAME"),
  NAME_CNFRM(3, "Confirm name", "CON_NAME_CNFRM"),
  PASSWORD(4, "Get password", "CON_PASSWORD"),
  NEWPASSWD(5, "Get new PW", "CON_NEWPASSWD"),
  CNFPASSWD(6, "Confirm new PW", "CON_CNFPASSWD"),
  QSEX(7, "Select sex", "CON_QSEX"),
  QCLASS(8, "Select class", "CON_QCLASS"),
  RMOTD(9, "Reading MOTD", "CON_RMOTD"),
  MENU(10, "Main Menu", "CON_MENU"),
  EXDESC(11, "Get descript.", "CON_EXDESC"),
  CHPWD_GETOLD(12, "Changing PW 1", "CON_CHPWD_GETOLD"),
  CHPWD_GETNEW(13, "Changing PW 2", "CON_CHPWD_GETNEW"),
  CHPWD_VRFY(14, "Changing PW 3", "CON_CHPWD_VRFY"),
  DELCNF1(15, "Self-Delete 1", "CON_DELCNF1"),
  DELCNF2(16, "Self-Delete 2", "CON_DELCNF2"),
  DISCONNECT(17, "Disconnecting", "CON_DISCONNECT");

  private static final ConnectionState[] VALUES = values();

  /** The names as a C-style table ending in "\n", for sprinttype(). */
  public static final String[] NAMES = {
    "Playing",
    "Disconnecting",
    "Get name",
    "Confirm name",
    "Get password",
    "Get new PW",
    "Confirm new PW",
    "Select sex",
    "Select class",
    "Reading MOTD",
    "Main Menu",
    "Get descript.",
    "Changing PW 1",
    "Changing PW 2",
    "Changing PW 3",
    "Self-Delete 1",
    "Self-Delete 2",
    "Disconnecting",
    "\n"
  };

  private final int value;
  private final String displayName;
  private final String cName;

  ConnectionState(int value, String displayName, String cName) {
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
   * The ConnectionState for a number read from a file; one out of range is logged and read as
   * PLAYING.
   */
  public static ConnectionState fromValue(int v) {
    for (ConnectionState e : VALUES) {
      if (e.value == v) {
        return e;
      }
    }
    Utils.log("SYSERR: Unknown ConnectionState %d, using PLAYING.", v);
    return PLAYING;
  }
}
