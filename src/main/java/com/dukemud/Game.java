// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): db.c, db.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: db.c                                          Part of CircleMUD *
// *  Usage: Loading/saving chars, booting/resetting world, internal funcs   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: db.h                                          Part of CircleMUD *
// *  Usage: header file for database handling                               *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

/**
 * Holds the one running game (C: the globals of db.c). Tests may replace it with {@link #reset()}.
 */
public final class Game {
  private Game() {}

  /** The state of the running game. */
  public static GameState game = new GameState();

  /** Start over with an empty state (for tests that boot more than one world in one JVM). */
  public static void reset() {
    game = new GameState();
  }
}
