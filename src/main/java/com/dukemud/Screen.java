// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): screen.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: screen.h                                      Part of CircleMUD *
// *  Usage: header file with ANSI color codes for online color              *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.model.CharData;
import com.dukemud.type.PrefFlag;

/** Port of CircleMUD 3.1 screen.h (ANSI colour macros). */
public final class Screen {
  private Screen() {}

  public static final String KNRM = "\u001B[0m";
  public static final String KRED = "\u001B[31m";
  public static final String KGRN = "\u001B[32m";
  public static final String KYEL = "\u001B[33m";
  public static final String KBLU = "\u001B[34m";
  public static final String KMAG = "\u001B[35m";
  public static final String KCYN = "\u001B[36m";
  public static final String KWHT = "\u001B[37m";
  public static final String KNUL = "";

  /* conditional color.  pass it a pointer to a char_data and a color level. */
  public static final int cOFF = 0;
  public static final int cSPR = 1;
  public static final int cNRM = 2;
  public static final int cCMP = 3;

  public static int _clrlevel(CharData ch) {
    return !ch.isNpc()
        ? (ch.isPrefFlagged(PrefFlag.COLOR_1) ? 1 : 0)
            + (ch.isPrefFlagged(PrefFlag.COLOR_2) ? 2 : 0)
        : 0;
  }

  public static boolean clr(CharData ch, int lvl) {
    return _clrlevel(ch) >= lvl;
  }

  public static String CCNRM(CharData ch, int lvl) {
    return clr(ch, lvl) ? KNRM : KNUL;
  }

  public static String CCRED(CharData ch, int lvl) {
    return clr(ch, lvl) ? KRED : KNUL;
  }

  public static String CCGRN(CharData ch, int lvl) {
    return clr(ch, lvl) ? KGRN : KNUL;
  }

  public static String CCYEL(CharData ch, int lvl) {
    return clr(ch, lvl) ? KYEL : KNUL;
  }

  public static String CCBLU(CharData ch, int lvl) {
    return clr(ch, lvl) ? KBLU : KNUL;
  }

  public static String CCMAG(CharData ch, int lvl) {
    return clr(ch, lvl) ? KMAG : KNUL;
  }

  public static String CCCYN(CharData ch, int lvl) {
    return clr(ch, lvl) ? KCYN : KNUL;
  }

  public static String CCWHT(CharData ch, int lvl) {
    return clr(ch, lvl) ? KWHT : KNUL;
  }

  public static int COLOR_LEV(CharData ch) {
    return _clrlevel(ch);
  }

  /* In C these macros capture a variable named 'ch'; here it is a parameter. */
  public static String QNRM(CharData ch) {
    return CCNRM(ch, cSPR);
  }

  public static String QRED(CharData ch) {
    return CCRED(ch, cSPR);
  }

  public static String QGRN(CharData ch) {
    return CCGRN(ch, cSPR);
  }

  public static String QYEL(CharData ch) {
    return CCYEL(ch, cSPR);
  }

  public static String QBLU(CharData ch) {
    return CCBLU(ch, cSPR);
  }

  public static String QMAG(CharData ch) {
    return CCMAG(ch, cSPR);
  }

  public static String QCYN(CharData ch) {
    return CCCYN(ch, cSPR);
  }

  public static String QWHT(CharData ch) {
    return CCWHT(ch, cSPR);
  }
}
