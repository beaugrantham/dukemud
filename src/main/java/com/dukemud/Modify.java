// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): modify.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: modify.c                                      Part of CircleMUD *
// *  Usage: Run-time modification of game variables                         *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.Structs.StrRef;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.PlayerFlag;

/** Port of modify.c (string_write, string_add, page_string, do_skillset, ...). */
public final class Modify {
  private Modify() {}

  /* Put the player in "writing" mode: d.str points at the string being edited. */
  public static void stringWrite(
      DescriptorData d, StrRef writeto, long len, long mailto, Object data) {
    if (d.getCharacter() != null && !d.getCharacter().isNpc()) {
      d.getCharacter().setPlayerFlag(PlayerFlag.WRITING);
    }

    if (data != null) {
      Utils.mudlog(
          Utils.BRF,
          Structs.LVL_IMMORT,
          true,
          "SYSERR: string_write: I don't understand special data.");
    }

    d.setStr(writeto);
    d.setMaxStr(len);
    d.setMailTo(mailto);
  }

  /* Add user input to the 'current' string (as defined by d->str) */
  public static void stringAdd(DescriptorData d, String str) {
    boolean terminator;

    /* determine if this is the terminal string, and truncate if so */
    /* changed to only accept '@' at the beginning of line - J. Elson 1/17/94 */

    str = Interpreter.deleteDoubledollar(str);

    if ((terminator = (!str.isEmpty() && str.charAt(0) == '@'))) {
      str = "";
    }

    str = smashTilde(str);

    if (d.getStr().get() == null) {
      if (str.length() + 3 > d.getMaxStr()) {
        /* \r\n\0 */
        Comm.sendToChar(d.getCharacter(), "String too long - Truncated.\r\n");
        str = str.substring(0, (int) d.getMaxStr() - 3) + "\r\n";
        d.getStr().set(str);
        terminator = true;
      } else {
        d.getStr().set(str);
      }
    } else {
      if (str.length() + d.getStr().get().length() + 3 > d.getMaxStr()) {
        /* \r\n\0 */
        Comm.sendToChar(d.getCharacter(), "String too long.  Last line skipped.\r\n");
        terminator = true;
      } else {
        d.getStr().set(d.getStr().get() + str);
      }
    }

    if (terminator) {
      if (d.getState() == ConnectionState.PLAYING
          && (d.getCharacter().isPlayerFlagged(PlayerFlag.MAILING))) {
        Mail.storeMail(d.getMailTo(), d.getCharacter().getIdnum(), d.getStr().get());
        d.setMailTo(0);
        Comm.writeToOutput(d, "Message sent!\r\n");
        if (!d.getCharacter().isNpc()) {
          d.getCharacter().removePlayerFlag(PlayerFlag.MAILING, PlayerFlag.WRITING);
        }
      }
      d.setStr(null);

      if (d.getMailTo() >= Boards.BOARD_MAGIC) {
        Boards.boardSaveBoard((int) (d.getMailTo() - Boards.BOARD_MAGIC));
        d.setMailTo(0);
      }
      if (d.getState() == ConnectionState.EXDESC) {
        Comm.writeToOutput(d, "%s", Config.MENU);
        d.setState(ConnectionState.MENU);
      }
      if (d.getState() == ConnectionState.PLAYING
          && d.getCharacter() != null
          && !d.getCharacter().isNpc()) {
        d.getCharacter().removePlayerFlag(PlayerFlag.WRITING);
      }
    } else {
      d.getStr().set(d.getStr().get() + "\r\n");
    }
  }

  /*
   * Put '#if 1' here to erase ~, or roll your own method.  (Disabled in stock CircleMUD,
   * but the function is kept because other MUD packages use it.)
   */
  public static String smashTilde(String str) {
    return str;
  }

  public static final String[] stringFields = {
    "name", "short", "long", "description", "title", "delete-description", "\n"
  };

  /* maximum length for text field x+1 */
  public static final int[] length = {15, 60, 256, 240, 60};

  /* Modification of character skills */
  public static void doSkillset(CharData ch, String argument, Command cmd, int subcmd) {
    CharData vict;
    StringBuilder name = new StringBuilder();
    StringBuilder buf = new StringBuilder();
    String help;
    int skill;
    int value;
    int i;
    int qend;

    argument = Interpreter.oneArgument(argument, name);

    if (name.length() == 0) {
      /* no arguments. print an informative text */
      Comm.sendToChar(
          ch,
          "Syntax: skillset <name> '<skill>' <value>\r\n"
              + "Skill being one of the following:\r\n");
      for (qend = 0, i = 0; i <= Spells.TOP_SPELL_DEFINE; i++) {
        if (SpellParser.spellInfo[i].name == SpellParser.unusedSpellname) /* This is valid. */ {
          continue;
        }
        Comm.sendToChar(ch, "%18s", SpellParser.spellInfo[i].name);
        if (qend++ % 4 == 3) {
          Comm.sendToChar(ch, "\r\n");
        }
      }
      if (qend % 4 != 0) {
        Comm.sendToChar(ch, "\r\n");
      }
      return;
    }

    if ((vict = Handler.getCharVis(ch, name.toString(), null, Handler.FIND_CHAR_WORLD)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
      return;
    }
    argument = Interpreter.skipSpaces(argument);

    /* If there is no chars in argument */
    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "Skill name expected.\r\n");
      return;
    }
    if (argument.charAt(0) != '\'') {
      Comm.sendToChar(ch, "Skill must be enclosed in: ''\r\n");
      return;
    }
    /* Locate the last quote and lowercase the magic words (if any) */

    StringBuilder arg = new StringBuilder(argument);
    for (qend = 1; qend < arg.length() && arg.charAt(qend) != '\''; qend++) {
      arg.setCharAt(qend, Utils.LOWER(arg.charAt(qend)));
    }

    if (qend >= arg.length() || arg.charAt(qend) != '\'') {
      Comm.sendToChar(ch, "Skill must be enclosed in: ''\r\n");
      return;
    }
    help = arg.substring(1, qend);
    if ((skill = SpellParser.findSkillNum(help)) <= 0) {
      Comm.sendToChar(ch, "Unrecognized skill.\r\n");
      return;
    }
    argument = arg.substring(qend + 1); /* skip to next parameter */
    argument = Interpreter.oneArgument(argument, buf);

    if (buf.length() == 0) {
      Comm.sendToChar(ch, "Learned value expected.\r\n");
      return;
    }
    value = Db.atoi(buf.toString());
    if (value < 0) {
      Comm.sendToChar(ch, "Minimum value for learned is 0.\r\n");
      return;
    }
    if (value > 100) {
      Comm.sendToChar(ch, "Max value for learned is 100.\r\n");
      return;
    }
    if (vict.isNpc()) {
      Comm.sendToChar(ch, "You can't set NPC skills.\r\n");
      return;
    }

    /*
     * find_skill_num() guarantees a valid spell_info[] index, or -1, and we
     * checked for the -1 above so we are safe here.
     */
    vict.setSkill(skill, value);
    Utils.mudlog(
        Utils.BRF,
        Structs.LVL_IMMORT,
        true,
        "%s changed %s's %s to %d.",
        ch.getName(),
        vict.getName(),
        SpellParser.spellInfo[skill].name,
        value);
    Comm.sendToChar(
        ch,
        "You change %s's %s to %d.\r\n",
        vict.getName(),
        SpellParser.spellInfo[skill].name,
        value);
  }

  /*********************************************************************
   * New Pagination Code
   * Michael Buselli submitted the following code for an enhanced pager
   * for CircleMUD.  All functions below are his.  --JE 8 Mar 96
   *
   * In Java a "pointer into the string" is the remaining suffix of the
   * text, so the length of a page is the difference of two suffix lengths.
   *********************************************************************/

  /* Traverse down the string until the begining of the next page has been
   * reached.  Return null if this is the last page of the string.
   */
  public static String nextPage(String str) {
    int col = 1;
    int line = 1;
    boolean specCode = false;

    for (int p = 0; ; p++) {
      /* If end of string, return NULL. */
      if (p >= str.length()) {
        return null;
      }

      char c = str.charAt(p);

      /* If we're at the start of the next page, return this fact. */
      if (line > Comm.PAGE_LENGTH) {
        return str.substring(p);
      }

      /* Check for the begining of an ANSI color code block. */
      else if (c == '\u001B' && !specCode) {
        specCode = true;
      }

      /* Check for the end of an ANSI color code block. */
      else if (c == 'm' && specCode) {
        specCode = false;
      }

      /* Check for everything else. */
      else if (!specCode) {
        /* Carriage return puts us in column one. */
        if (c == '\r') {
          col = 1;
        }
        /* Newline puts us on the next line. */
        else if (c == '\n') {
          line++;
        }

        /* We need to check here and see if we are over the page width,
         * and if so, compensate by going to the begining of the next line.
         */
        else if (col++ > Comm.PAGE_WIDTH) {
          col = 1;
          line++;
        }
      }
    }
  }

  /* Function that returns the number of pages in the string. */
  public static int countPages(String str) {
    int pages;

    for (pages = 1; (str = nextPage(str)) != null; pages++) {}
    return (pages);
  }

  /* This function assigns all the pointers for showstr_vector for the
   * page_string function, after showstr_vector has been allocated and
   * showstr_count set.
   */
  public static void paginateString(String str, DescriptorData d) {
    int i;

    if (d.getShowstrCount() != 0) {
      d.getShowstrVector()[0] = str;
    }

    for (i = 1; i < d.getShowstrCount() && str != null; i++) {
      str = d.getShowstrVector()[i] = nextPage(str);
    }

    d.setShowstrPage(0);
  }

  /* The call that gets the paging ball rolling... */
  public static void pageString(DescriptorData d, String str, boolean keepInternal) {
    String actbuf = "";

    if (d == null) {
      return;
    }

    if (str == null || str.isEmpty()) {
      return;
    }

    d.setShowstrCount(countPages(str));
    d.setShowstrVector(new String[d.getShowstrCount()]);

    if (keepInternal) {
      d.setShowstrHead(str); /* strdup(): Java strings are immutable */
      paginateString(d.getShowstrHead(), d);
    } else {
      paginateString(str, d);
    }

    showString(d, actbuf);
  }

  /* The call that displays the next page. */
  public static void showString(DescriptorData d, String input) {
    StringBuilder bufsb = new StringBuilder();
    String buffer;
    int diff;

    Interpreter.anyOneArg(input, bufsb);
    char b0 = bufsb.length() > 0 ? bufsb.charAt(0) : '\0';

    /* Q is for quit. :) */
    if (Utils.LOWER(b0) == 'q') {
      d.setShowstrVector(null);
      d.setShowstrCount(0);
      d.setShowstrHead(null);
      return;
    }
    /* R is for refresh, so back up one page internally so we can display
     * it again.
     */
    else if (Utils.LOWER(b0) == 'r') {
      d.setShowstrPage(Utils.MAX(0, d.getShowstrPage() - 1));
    }

    /* B is for back, so back up two pages internally so we can display the
     * correct page here.
     */
    else if (Utils.LOWER(b0) == 'b') {
      d.setShowstrPage(Utils.MAX(0, d.getShowstrPage() - 2));
    }

    /* Feature to 'goto' a page.  Just type the number of the page and you
     * are there!
     */
    else if (Utils.isdigit(b0)) {
      d.setShowstrPage(
          Utils.MAX(0, Math.min(Db.atoi(bufsb.toString()) - 1, d.getShowstrCount() - 1)));
    } else if (b0 != '\0') {
      Comm.sendToChar(
          d.getCharacter(),
          "Valid commands while paging are RETURN, Q, R, B, or a numeric value.\r\n");
      return;
    }
    /* If we're displaying the last page, just send it to the character, and
     * then free up the space we used.
     */
    if (d.getShowstrPage() + 1 >= d.getShowstrCount()) {
      Comm.sendToChar(d.getCharacter(), "%s", d.getShowstrVector()[d.getShowstrPage()]);
      d.setShowstrVector(null);
      d.setShowstrCount(0);
      d.setShowstrHead(null);
    }
    /* Or if we have more to show.... */
    else {
      String cur = d.getShowstrVector()[d.getShowstrPage()];
      diff = cur.length() - d.getShowstrVector()[d.getShowstrPage() + 1].length();
      if (diff > Structs.MAX_STRING_LENGTH - 3) /* 3=\r\n\0 */ {
        diff = Structs.MAX_STRING_LENGTH - 3;
      }
      buffer = cur.substring(0, diff);
      /*
       * Fix for prompt overwriting last line in compact mode submitted by
       * Peter Ajamian <peter@pajamian.dhs.org> on 04/21/2001
       */
      if (buffer.length() >= 2
          && buffer.charAt(diff - 2) == '\r'
          && buffer.charAt(diff - 1) == '\n') {
      } else if (buffer.length() >= 2
          && buffer.charAt(diff - 2) == '\n'
          && buffer.charAt(diff - 1) == '\r')
      /* This is backwards.  Fix it. */
      {
        buffer = buffer.substring(0, diff - 2) + "\r\n";
      } else if (diff >= 1 && (buffer.charAt(diff - 1) == '\r' || buffer.charAt(diff - 1) == '\n'))
      /* Just one of \r\n.  Overwrite it. */
      {
        buffer = buffer.substring(0, diff - 1) + "\r\n";
      } else
      /* Tack \r\n onto the end to fix bug with prompt overwriting last line. */
      {
        buffer = buffer + "\r\n";
      }
      Comm.sendToChar(d.getCharacter(), "%s", buffer);
      d.setShowstrPage(d.getShowstrPage() + 1);
    }
  }
}
