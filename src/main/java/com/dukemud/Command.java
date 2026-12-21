// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): interpreter.c, interpreter.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: interpreter.c                                 Part of CircleMUD *
// *  Usage: parse user commands, search for specials, call ACMD functions   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: interpreter.h                                 Part of CircleMUD *
// *  Usage: header file: public procs, macro defs, subcommand defines       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.act.ActMovement;
import com.dukemud.type.Position;

/**
 * One row of the command table: C struct command_info.
 *
 * <p>The rows live in {@link CommandRegistry}, in the C order (the order matters: the first row
 * whose name starts with what the player typed wins).
 */
public final class Command {
  private final String name; /* C: command */
  private final Position minimumPosition; /* C: minimum_position */
  private final Interpreter.Acmd handler; /* C: command_pointer (null: not implemented) */
  private final int minimumLevel; /* C: minimum_level */
  private final int subcmd; /* C: subcmd */
  private int index; /* row number in the table (C: the "cmd" int) */

  public Command(
      String name,
      Position minimumPosition,
      Interpreter.Acmd handler,
      int minimumLevel,
      int subcmd) {
    this.name = name;
    this.minimumPosition = minimumPosition;
    this.handler = handler;
    this.minimumLevel = minimumLevel;
    this.subcmd = subcmd;
  }

  /** C: cmd_info[cmd].command (also CMD_NAME) */
  public String name() {
    return name;
  }

  /** C: cmd_info[cmd].minimum_position */
  public Position minimumPosition() {
    return minimumPosition;
  }

  /** C: cmd_info[cmd].command_pointer */
  public Interpreter.Acmd handler() {
    return handler;
  }

  /** C: cmd_info[cmd].minimum_level */
  public int minimumLevel() {
    return minimumLevel;
  }

  /** C: cmd_info[cmd].subcmd */
  public int subcmd() {
    return subcmd;
  }

  /**
   * The row number, which is what C passes around as "cmd". Only the code that relies on the layout
   * of the table uses it: the movement rows 1-6 are north..down (so a movement command's index is
   * its direction + 1), and the social messages are kept sorted by row.
   */
  public int index() {
    return index;
  }

  void index(int index) {
    this.index = index;
  }

  /** C: CMD_IS(name, cmd) for this command */
  public boolean is(String commandName) {
    return name.equals(commandName);
  }

  /** C: IS_MOVE(cmd) for this command */
  public boolean isMove() {
    return handler == ActMovement.ACMD_DO_MOVE;
  }

  /**
   * C: CMD_IS(name, cmd); a null command (C: cmd 0, a special called without a command) is no
   * command at all.
   */
  public static boolean is(Command cmd, String commandName) {
    return cmd != null && cmd.is(commandName);
  }

  /** C: IS_MOVE(cmd); false for a null command. */
  public static boolean isMove(Command cmd) {
    return cmd != null && cmd.isMove();
  }
}
