// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): config.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: config.c                                      Part of CircleMUD *
// *  Usage: Configuration of various aspects of CircleMUD operation         *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.NOWHERE;

/**
 * Port of CircleMUD 3.1 config.c (game configuration; edit these to change the game). The
 * explanatory comments of the C file are in the original source.
 */
public final class Config {
  private Config() {}

  /* config.c: #define TRUE 1, YES 1, FALSE 0, NO 0 */
  public static final int TRUE = 1;
  public static final int YES = 1;
  public static final int FALSE = 0;
  public static final int NO = 0;

  public static int pkAllowed = NO;

  public static int ptAllowed = NO;

  public static int levelCanShout = 1;

  public static int hollerMoveCost = 20;

  public static int tunnelSize = 2;

  public static int maxExpGain = 100000;

  public static int maxExpLoss = 500000;

  public static int maxNpcCorpseTime = 5;

  public static int maxPcCorpseTime = 10;

  public static int idleVoid = 8;

  public static int idleRentTime = 48;

  public static int idleMaxLevel = LVL_GOD;

  public static int dtsAreDumps = YES;

  public static int loadIntoInventory = NO;

  public static final String OK = "Okay.\r\n";

  public static final String NOPERSON = "No-one by that name here.\r\n";

  public static final String NOEFFECT = "Nothing seems to happen.\r\n";

  public static int trackThroughDoors = YES;

  public static int immortLevelOk = 0;

  public static int freeRent = YES;

  public static int maxObjSave = 30;

  public static int minRentCost = 100;

  public static int autoSave = YES;

  public static int autosaveTime = 5;

  public static int crashFileTimeout = 10;

  public static int rentFileTimeout = 30;

  public static int mortalStartRoom = 3001;

  public static int immortStartRoom = 1204;

  public static int frozenStartRoom = 1202;

  public static int donationRoom1 = 3063;

  public static int donationRoom2 = NOWHERE;

  public static int donationRoom3 = NOWHERE;

  public static final int DFLT_PORT = 4000;

  public static final String DFLT_IP = null;

  public static final String DFLT_DIR = "lib";

  public static String logname = null;

  public static int maxPlaying = 300;

  public static int maxFilesize = 50000;

  public static int maxBadPws = 3;

  public static int siteokEveryone = TRUE;

  public static int nameserverIsSlow = NO;

  public static final String MENU =
      "\r\n"
          + "Welcome to DukeMUD!\r\n"
          + "0) Exit from DukeMUD.\r\n"
          + "1) Enter the game.\r\n"
          + "2) Enter description.\r\n"
          + "3) Read the background story.\r\n"
          + "4) Change password.\r\n"
          + "5) Delete this character.\r\n"
          + "\r\n"
          + "   Make your choice: ";

  public static final String WELC_MESSG =
      "\r\n"
          + "Welcome to the land of DukeMUD!  May your visit here be... Interesting."
          + "\r\n\r\n";

  public static final String START_MESSG =
      "Welcome.  This is your new DukeMUD character!  You can now earn gold,\r\n"
          + "gain experience, find weapons and equipment, and much more -- while\r\n"
          + "meeting people from around the world!\r\n";

  public static int useAutowiz = YES;

  public static int minWizlistLev = LVL_GOD;
}
