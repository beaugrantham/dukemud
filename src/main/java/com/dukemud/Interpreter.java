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

import static com.dukemud.Game.game;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.CRYPT;
import static com.dukemud.Utils.GET_ROOM_SPEC;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.isalpha;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.isspace;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.strCmp;

import com.dukemud.act.ActInformative;
import com.dukemud.act.ActWizard;
import com.dukemud.model.CharData;
import com.dukemud.model.CharFileU;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ObjData;
import com.dukemud.model.PlayerSpecialData;
import com.dukemud.model.TxtQ;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.MobFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Sex;

/** Port of CircleMUD 3.1 interpreter.h / interpreter.c. */
public final class Interpreter {
  private Interpreter() {}

  /*
   * Alert! Changed from 'struct alias' to 'struct alias_data' in bpl15
   * because a Windows 95 compiler gives a warning about it having similiar
   * named member.
   */
  public static class AliasData {
    public String alias;
    public String replacement;
    public int type;
    public AliasData next;
  }

  /**
   * ACMD(name): void name(struct char_data *ch, char *argument, Command cmd, int subcmd). An ACMD
   * in Java is a static method matching this interface.
   */
  public interface Acmd {
    void call(CharData ch, String argument, Command cmd, int subcmd);
  }

  /* ACMD(do_move) is declared here in C; its body is in act.movement.c */

  /* struct command_info and cmd_info[] are Command and CommandRegistry. */

  /*
   * SUBCOMMANDS
   *   You can define these however you want to, and the definitions of the
   *   subcommands are independent from function to function.
   */

  public static final String[] fill = {"in", "from", "with", "the", "on", "at", "to", "\n"};

  public static final String[] reserved = {
    "a", "an", "self", "me", "all", "room", "someone", "something", "\n"
  };

  /*
   * String-pointer convention: C functions that return "a pointer into argument"
   * return the remaining String here; "char *first_arg" outputs are StringBuilders
   * (cleared, then filled).  skip_spaces(&p) becomes p = skip_spaces(p).
   */

  private static char at(String s, int i) {
    return i < s.length() ? s.charAt(i) : 0;
  }

  /*
   * searches an array of strings for a target string.  "exact" can be
   * 0 or non-0, depending on whether or not the match must be exact for
   * it to be returned.  Returns -1 if not found; 0..n otherwise.  Array
   * must be terminated with a '\n' so it knows to stop searching.
   *
   * NOTE: the C version also lower-cases 'arg' in place as a side effect;
   * Java strings are immutable, so callers that rely on that must lower() it
   * themselves (use the StringBuilder overload to get the C behaviour).
   */
  public static int searchBlock(String arg, String[] list, boolean exact) {
    int i;
    int l;

    /*  We used to have \r as the first character on certain array items to
     *  prevent the explicit choice of that point.  It seems a bit silly to
     *  dump control characters into arrays to prevent that, so we'll just
     *  check in here to see if the first character of the argument is '!',
     *  and if so, just blindly return a '-1' for not found. - ae.
     */
    if (at(arg, 0) == '!') {
      return -1;
    }

    /* Make into lower case, and get length of string */
    StringBuilder lc = new StringBuilder();
    for (l = 0; l < arg.length(); l++) {
      lc.append(LOWER(arg.charAt(l)));
    }
    String a = lc.toString();

    if (exact) {
      for (i = 0; at(list[i], 0) != '\n'; i++) {
        if (a.equals(list[i])) {
          return i;
        }
      }
    } else {
      if (l == 0) {
        l = 1;
      } /* Avoid "" to match the first available string */
      for (i = 0; at(list[i], 0) != '\n'; i++) {
        if (strncmp(a, list[i], l) == 0) {
          return i;
        }
      }
    }

    return -1;
  }

  /** search_block() that lower-cases the caller's buffer in place, as the C version does. */
  public static int searchBlock(StringBuilder arg, String[] list, boolean exact) {
    int r = searchBlock(arg.toString(), list, exact);
    for (int k = 0; k < arg.length(); k++) {
      arg.setCharAt(k, LOWER(arg.charAt(k)));
    }
    return r;
  }

  /* strncmp() on C strings */
  private static int strncmp(String a, String b, int n) {
    for (int i = 0; i < n; i++) {
      char x = at(a, i);
      char y = at(b, i);
      if (x != y) {
        return x - y;
      }
      if (x == 0) {
        return 0;
      }
    }
    return 0;
  }

  public static boolean isNumber(String str) {
    for (int i = 0; i < str.length(); i++) {
      if (!isdigit(str.charAt(i))) {
        return false;
      }
    }
    return true;
  }

  /* Function to skip over the leading spaces of a string. */
  public static String skipSpaces(String string) {
    int i = 0;
    while (i < string.length() && isspace(string.charAt(i))) {
      i++;
    }
    return string.substring(i);
  }

  /*
   * Given a string, change all instances of double dollar signs ($$) to
   * single dollar signs ($).  (C modifies in place; Java returns the result.)
   */
  public static String deleteDoubledollar(String string) {
    int first = string.indexOf('$');
    if (first < 0) {
      return string;
    }

    StringBuilder out = new StringBuilder(string.substring(0, first));
    int ddread = first;
    while (ddread < string.length()) {
      char c = string.charAt(ddread++);
      out.append(c);
      if (c == '$' && ddread < string.length() && string.charAt(ddread) == '$') {
        ddread++;
      } /* skip if we saw 2 $'s in a row */
    }
    return out.toString();
  }

  public static int fillWord(String argument) {
    return searchBlock(argument, fill, true) >= 0 ? 1 : 0;
  }

  public static int reservedWord(String argument) {
    return searchBlock(argument, reserved, true) >= 0 ? 1 : 0;
  }

  /*
   * copy the first non-fill-word, space-delimited argument of 'argument'
   * to 'first_arg'; return the remainder of the string.
   */
  public static String oneArgument(String argument, StringBuilder firstArg) {
    if (argument == null) {
      log("SYSERR: one_argument received a NULL pointer!");
      firstArg.setLength(0);
      return null;
    }

    do {
      argument = skipSpaces(argument);

      firstArg.setLength(0);
      int p = 0;
      while (p < argument.length() && !isspace(argument.charAt(p))) {
        firstArg.append(LOWER(argument.charAt(p)));
        p++;
      }
      argument = argument.substring(p);
    } while (fillWord(firstArg.toString()) != 0);

    return argument;
  }

  /*
   * one_word is like one_argument, except that words in quotes ("") are
   * considered one word.
   */
  public static String oneWord(String argument, StringBuilder firstArg) {
    do {
      argument = skipSpaces(argument);

      firstArg.setLength(0);
      int p = 0;
      if (at(argument, 0) == '\"') {
        p++;
        while (p < argument.length() && argument.charAt(p) != '\"') {
          firstArg.append(LOWER(argument.charAt(p)));
          p++;
        }
        p++; /* C steps past the closing quote (or the NUL) */
      } else {
        while (p < argument.length() && !isspace(argument.charAt(p))) {
          firstArg.append(LOWER(argument.charAt(p)));
          p++;
        }
      }
      argument = p >= argument.length() ? "" : argument.substring(p);
    } while (fillWord(firstArg.toString()) != 0);

    return argument;
  }

  /* same as one_argument except that it doesn't ignore fill words */
  public static String anyOneArg(String argument, StringBuilder firstArg) {
    argument = skipSpaces(argument);

    firstArg.setLength(0);
    int p = 0;
    while (p < argument.length() && !isspace(argument.charAt(p))) {
      firstArg.append(LOWER(argument.charAt(p)));
      p++;
    }
    return argument.substring(p);
  }

  /*
   * Same as one_argument except that it takes two args and returns the rest;
   * ignores fill words
   */
  public static String twoArguments(
      String argument, StringBuilder firstArg, StringBuilder secondArg) {
    return oneArgument(oneArgument(argument, firstArg), secondArg); /* :-) */
  }

  /*
   * determine if a given string is an abbreviation of another
   * returns 1 if arg1 is an abbreviation of arg2
   */
  public static boolean isAbbrev(String arg1, String arg2) {
    if (arg1.isEmpty()) {
      return false;
    }

    int i = 0;
    for (; i < arg1.length() && i < arg2.length(); i++) {
      if (LOWER(arg1.charAt(i)) != LOWER(arg2.charAt(i))) {
        return false;
      }
    }

    return i >= arg1.length();
  }

  /*
   * Return first space-delimited token in arg1; remainder of string in arg2.
   */
  public static void halfChop(String string, StringBuilder arg1, StringBuilder arg2) {
    String temp = anyOneArg(string, arg1);
    temp = skipSpaces(temp);
    arg2.setLength(0);
    arg2.append(temp);
  }

  public static final int ALIAS_SIMPLE = 0;
  public static final int ALIAS_COMPLEX = 1;

  public static final char ALIAS_SEP_CHAR = ';';
  public static final char ALIAS_VAR_CHAR = '$';
  public static final char ALIAS_GLOB_CHAR = '*';

  public static final int SCMD_NORTH = 1;
  public static final int SCMD_EAST = 2;
  public static final int SCMD_SOUTH = 3;
  public static final int SCMD_WEST = 4;
  public static final int SCMD_UP = 5;
  public static final int SCMD_DOWN = 6;
  public static final int SCMD_INFO = 0;
  public static final int SCMD_HANDBOOK = 1;
  public static final int SCMD_CREDITS = 2;
  public static final int SCMD_NEWS = 3;
  public static final int SCMD_WIZLIST = 4;
  public static final int SCMD_POLICIES = 5;
  public static final int SCMD_VERSION = 6;
  public static final int SCMD_IMMLIST = 7;
  public static final int SCMD_MOTD = 8;
  public static final int SCMD_IMOTD = 9;
  public static final int SCMD_CLEAR = 10;
  public static final int SCMD_WHOAMI = 11;
  public static final int SCMD_NOSUMMON = 0;
  public static final int SCMD_NOHASSLE = 1;
  public static final int SCMD_BRIEF = 2;
  public static final int SCMD_COMPACT = 3;
  public static final int SCMD_NOTELL = 4;
  public static final int SCMD_NOAUCTION = 5;
  public static final int SCMD_DEAF = 6;
  public static final int SCMD_NOGOSSIP = 7;
  public static final int SCMD_NOGRATZ = 8;
  public static final int SCMD_NOWIZ = 9;
  public static final int SCMD_QUEST = 10;
  public static final int SCMD_ROOMFLAGS = 11;
  public static final int SCMD_NOREPEAT = 12;
  public static final int SCMD_HOLYLIGHT = 13;
  public static final int SCMD_SLOWNS = 14;
  public static final int SCMD_AUTOEXIT = 15;
  public static final int SCMD_TRACK = 16;
  public static final int SCMD_REROLL = 0;
  public static final int SCMD_PARDON = 1;
  public static final int SCMD_NOTITLE = 2;
  public static final int SCMD_SQUELCH = 3;
  public static final int SCMD_FREEZE = 4;
  public static final int SCMD_THAW = 5;
  public static final int SCMD_UNAFFECT = 6;
  public static final int SCMD_WHISPER = 0;
  public static final int SCMD_ASK = 1;
  public static final int SCMD_HOLLER = 0;
  public static final int SCMD_SHOUT = 1;
  public static final int SCMD_GOSSIP = 2;
  public static final int SCMD_AUCTION = 3;
  public static final int SCMD_GRATZ = 4;
  public static final int SCMD_SHUTDOW = 0;
  public static final int SCMD_SHUTDOWN = 1;
  public static final int SCMD_QUI = 0;
  public static final int SCMD_QUIT = 1;
  public static final int SCMD_DATE = 0;
  public static final int SCMD_UPTIME = 1;
  public static final int SCMD_COMMANDS = 0;
  public static final int SCMD_SOCIALS = 1;
  public static final int SCMD_WIZHELP = 2;
  public static final int SCMD_DROP = 0;
  public static final int SCMD_JUNK = 1;
  public static final int SCMD_DONATE = 2;
  public static final int SCMD_BUG = 0;
  public static final int SCMD_TYPO = 1;
  public static final int SCMD_IDEA = 2;
  public static final int SCMD_LOOK = 0;
  public static final int SCMD_READ = 1;
  public static final int SCMD_QSAY = 0;
  public static final int SCMD_QECHO = 1;
  public static final int SCMD_POUR = 0;
  public static final int SCMD_FILL = 1;
  public static final int SCMD_POOFIN = 0;
  public static final int SCMD_POOFOUT = 1;
  public static final int SCMD_HIT = 0;
  public static final int SCMD_MURDER = 1;
  public static final int SCMD_EAT = 0;
  public static final int SCMD_TASTE = 1;
  public static final int SCMD_DRINK = 2;
  public static final int SCMD_SIP = 3;
  public static final int SCMD_USE = 0;
  public static final int SCMD_QUAFF = 1;
  public static final int SCMD_RECITE = 2;
  public static final int SCMD_ECHO = 0;
  public static final int SCMD_EMOTE = 1;
  public static final int SCMD_OPEN = 0;
  public static final int SCMD_CLOSE = 1;
  public static final int SCMD_UNLOCK = 2;
  public static final int SCMD_LOCK = 3;
  public static final int SCMD_PICK = 4;

  /*
   * This is the actual command interpreter called from game_loop() in comm.c
   * It makes sure you are the proper level and position to execute the command,
   * then calls the appropriate function.
   */
  public static void commandInterpreter(CharData ch, String argument) {
    Command cmd;
    String line;
    StringBuilder arg = new StringBuilder();

    ch.removeAffectFlag(AffectFlag.HIDE);

    /* just drop to next line for hitting CR */
    argument = skipSpaces(argument);
    if (argument.isEmpty()) {
      return;
    }

    /*
     * special case to handle one-character, non-alphanumeric commands;
     * requested by many people so "'hi" or ";godnet test" is possible.
     * Patch sent by Eric Green and Stefan Wasilewski.
     */
    if (!isalpha(argument.charAt(0))) {
      arg.append(argument.charAt(0));
      line = argument.substring(1);
    } else {
      line = anyOneArg(argument, arg);
    }

    /* otherwise, find the command */
    String a = arg.toString();
    cmd = CommandRegistry.lookup(a, ch.getLevel());

    if (cmd == null) {
      Comm.sendToChar(ch, "Huh?!?\r\n");
    } else if (!ch.isNpc()
        && ch.isPlayerFlagged(PlayerFlag.FROZEN)
        && ch.getLevel() < Structs.LVL_IMPL) {
      Comm.sendToChar(ch, "You try, but the mind-numbing cold prevents you...\r\n");
    } else if (cmd.handler() == null) {
      Comm.sendToChar(ch, "Sorry, that command hasn't been implemented yet.\r\n");
    } else if (ch.isNpc() && cmd.minimumLevel() >= Structs.LVL_IMMORT) {
      Comm.sendToChar(ch, "You can't use immortal commands while switched.\r\n");
    } else if (ch.getPos().isBelow(cmd.minimumPosition())) {
      switch (ch.getPos()) {
        case DEAD:
          Comm.sendToChar(ch, "Lie still; you are DEAD!!! :-(\r\n");
          break;
        case INCAP:
        case MORTALLYW:
          Comm.sendToChar(ch, "You are in a pretty bad shape, unable to do anything!\r\n");
          break;
        case STUNNED:
          Comm.sendToChar(ch, "All you can do right now is think about the stars!\r\n");
          break;
        case SLEEPING:
          Comm.sendToChar(ch, "In your dreams, or what?\r\n");
          break;
        case RESTING:
          Comm.sendToChar(ch, "Nah... You feel too relaxed to do that..\r\n");
          break;
        case SITTING:
          Comm.sendToChar(ch, "Maybe you should get on your feet first?\r\n");
          break;
        case FIGHTING:
          Comm.sendToChar(ch, "No way!  You're fighting for your life!\r\n");
          break;
        default:
          break;
      }
    } else if (game.noSpecials || !special(ch, cmd, line)) {
      cmd.handler().call(ch, line, cmd, cmd.subcmd());
    }
  }

  /**************************************************************************
   * Routines to handle aliasing                                             *
   **************************************************************************/

  public static AliasData findAlias(AliasData aliasList, String str) {
    while (aliasList != null) {
      if (str.charAt(0) == aliasList.alias.charAt(0)) /* hey, every little bit counts :-) */ {
        if (str.equals(aliasList.alias)) {
          return (aliasList);
        }
      }

      aliasList = aliasList.next;
    }

    return (null);
  }

  public static void freeAlias(AliasData a) {
    a.alias = null;
    a.replacement = null;
  }

  /* The interface to the outside world: do_alias */
  public static void doAlias(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    String repl;
    AliasData a;
    AliasData temp;

    if (ch.isNpc()) {
      return;
    }

    repl = anyOneArg(argument, arg);

    if (arg.length() == 0) {
      /* no argument specified -- list currently defined aliases */
      Comm.sendToChar(ch, "Currently defined aliases:\r\n");
      if ((a = ch.getAliases()) == null) {
        Comm.sendToChar(ch, " None.\r\n");
      } else {
        while (a != null) {
          Comm.sendToChar(ch, "%-15s %s\r\n", a.alias, a.replacement);
          a = a.next;
        }
      }
    } else {
      /* otherwise, add or remove aliases */
      /* is this an alias we've already defined? */
      if ((a = findAlias(ch.getAliases(), arg.toString())) != null) {
        /* REMOVE_FROM_LIST(a, GET_ALIASES(ch), next) */
        if (a == ch.getAliases()) {
          ch.setAliases(a.next);
        } else {
          temp = ch.getAliases();
          while (temp != null && temp.next != a) {
            temp = temp.next;
          }
          if (temp != null) {
            temp.next = a.next;
          }
        }
        freeAlias(a);
      }
      /* if no replacement string is specified, assume we want to delete */
      if (repl.isEmpty()) {
        if (a == null) {
          Comm.sendToChar(ch, "No such alias.\r\n");
        } else {
          Comm.sendToChar(ch, "Alias deleted.\r\n");
        }
      } else {
        /* otherwise, either add or redefine an alias */
        if (strCmp(arg.toString(), "alias") == 0) {
          Comm.sendToChar(ch, "You can't alias 'alias'.\r\n");
          return;
        }
        a = new AliasData();
        a.alias = arg.toString();
        repl = deleteDoubledollar(repl);
        a.replacement = repl;
        if (repl.indexOf(ALIAS_SEP_CHAR) >= 0 || repl.indexOf(ALIAS_VAR_CHAR) >= 0) {
          a.type = ALIAS_COMPLEX;
        } else {
          a.type = ALIAS_SIMPLE;
        }
        a.next = ch.getAliases();
        ch.setAliases(a);
        Comm.sendToChar(ch, "Alias added.\r\n");
      }
    }
  }

  /*
   * Valid numeric replacements are only $1 .. $9 (makes parsing a little
   * easier, and it's not that much of a limitation anyway.)  Also valid
   * is "$*", which stands for the entire original line after the alias.
   * ";" is used to delimit commands.
   */
  public static final int NUM_TOKENS = 9;

  public static void performComplexAlias(TxtQ inputQ, String orig, AliasData a) {
    TxtQ tempQueue = new TxtQ();
    String[] tokens = new String[NUM_TOKENS];
    StringBuilder buf = new StringBuilder();
    int numOfTokens = 0;
    int num;

    /* First, parse the original string (strtok on " ") */
    for (String tk : orig.split(" ")) {
      if (tk.isEmpty()) {
        continue;
      }
      if (numOfTokens >= NUM_TOKENS) {
        break;
      }
      tokens[numOfTokens++] = tk;
    }

    /* now parse the alias */
    String repl = a.replacement;
    for (int p = 0; p < repl.length(); p++) {
      char temp = repl.charAt(p);
      if (temp == ALIAS_SEP_CHAR) {
        Comm.writeToQ(trunc(buf), tempQueue, 1);
        buf.setLength(0);
      } else if (temp == ALIAS_VAR_CHAR) {
        p++;
        if (p >= repl.length()) /* C reads the terminating NUL here */ {
          break;
        }
        temp = repl.charAt(p);
        if ((num = temp - '1') < numOfTokens && num >= 0) {
          buf.append(tokens[num]);
        } else if (temp == ALIAS_GLOB_CHAR) {
          buf.append(orig);
        } else {
          buf.append(temp);
          if (temp == '$') /* redouble $ for act safety */ {
            buf.append('$');
          }
        }
      } else {
        buf.append(temp);
      }
    }

    Comm.writeToQ(trunc(buf), tempQueue, 1);

    /* push our temp_queue on to the _front_ of the input queue */
    if (inputQ.getHead() == null) {
      inputQ.setHead(tempQueue.getHead());
      inputQ.setTail(tempQueue.getTail());
    } else {
      tempQueue.getTail().setNext(inputQ.getHead());
      inputQ.setHead(tempQueue.getHead());
    }
  }

  /* buf[MAX_INPUT_LENGTH - 1] = '\0' */
  private static String trunc(StringBuilder buf) {
    return buf.length() > Structs.MAX_INPUT_LENGTH - 1
        ? buf.substring(0, Structs.MAX_INPUT_LENGTH - 1)
        : buf.toString();
  }

  /*
   * Given a character and a string, perform alias replacement on it.
   *
   * Return values:
   *   false (0): String was modified in place; call command_interpreter immediately.
   *   true  (1): String was _not_ modified in place; rather, the expanded aliases
   *      have been placed at the front of the character's input queue.
   */
  public static boolean performAlias(DescriptorData d, StringBuilder orig) {
    StringBuilder firstArg = new StringBuilder();
    String ptr;
    AliasData a;
    AliasData tmp;

    /* Mobs don't have alaises. */
    if (d.getCharacter().isNpc()) {
      return false;
    }

    /* bail out immediately if the guy doesn't have any aliases */
    if ((tmp = d.getCharacter().getAliases()) == null) {
      return false;
    }

    /* find the alias we're supposed to match */
    ptr = anyOneArg(orig.toString(), firstArg);

    /* bail out if it's null */
    if (firstArg.length() == 0) {
      return false;
    }

    /* if the first arg is not an alias, return without doing anything */
    if ((a = findAlias(tmp, firstArg.toString())) == null) {
      return false;
    }

    if (a.type == ALIAS_SIMPLE) {
      String r = a.replacement; /* strlcpy(orig, a->replacement, maxlen) */
      orig.setLength(0);
      orig.append(
          r.length() > Structs.MAX_INPUT_LENGTH - 1
              ? r.substring(0, Structs.MAX_INPUT_LENGTH - 1)
              : r);
      return false;
    } else {
      performComplexAlias(d.getInput(), ptr, a);
      return true;
    }
  }

  public static boolean special(CharData ch, Command cmd, String arg) {
    ObjData i;
    CharData k;
    int j;

    /* special in room? */
    if (GET_ROOM_SPEC(ch.getInRoom()) != null) {
      if (GET_ROOM_SPEC(ch.getInRoom()).call(ch, game.world[ch.getInRoom()], cmd, arg)) {
        return true;
      }
    }

    /* special in equipment list? */
    for (j = 0; j < Structs.NUM_WEARS; j++) {
      if (ch.getEq(j) != null && (ch.getEq(j)).getSpec() != null) {
        if ((ch.getEq(j)).getSpec().call(ch, ch.getEq(j), cmd, arg)) {
          return true;
        }
      }
    }

    /* special in inventory? */
    for (i = ch.getCarrying(); i != null; i = i.getNextContent()) {
      if (i.getSpec() != null) {
        if (i.getSpec().call(ch, i, cmd, arg)) {
          return true;
        }
      }
    }

    /* special in mobile present? */
    for (k = game.world[ch.getInRoom()].getPeople(); k != null; k = k.getNextInRoom()) {
      if (!k.isMobFlagged(MobFlag.NOTDEADYET)) {
        if (k.getMobSpec() != null && k.getMobSpec().call(ch, k, cmd, arg)) {
          return true;
        }
      }
    }

    /* special in object present? */
    for (i = game.world[ch.getInRoom()].getContents(); i != null; i = i.getNextContent()) {
      if (i.getSpec() != null) {
        if (i.getSpec().call(ch, i, cmd, arg)) {
          return true;
        }
      }
    }

    return false;
  }

  /* *************************************************************************
   *  Stuff for controlling the non-playing sockets (get name, pwd etc)       *
   ************************************************************************* */

  /* This function needs to die. */
  public static boolean _parse_name(String arg, StringBuilder name) {
    int i;

    arg = skipSpaces(arg);
    name.setLength(0);
    for (i = 0; i < arg.length(); i++) {
      if (!isalpha(arg.charAt(i))) {
        return true;
      }
      name.append(arg.charAt(i));
    }

    if (i == 0) {
      return true;
    }

    return false;
  }

  public static final int RECON = 1;
  public static final int USURP = 2;
  public static final int UNSWITCH = 3;

  /* This function seems a bit over-extended. */
  public static boolean performDupeCheck(DescriptorData d) {
    DescriptorData k;
    DescriptorData nextK;
    CharData target = null;
    CharData ch;
    CharData nextCh;
    int mode = 0;

    long id = d.getCharacter().getIdnum();

    /*
     * Now that this descriptor has successfully logged in, disconnect all
     * other descriptors controlling a character with the same ID number.
     */

    for (k = game.descriptorList; k != null; k = nextK) {
      nextK = k.getNext();

      if (k == d) {
        continue;
      }

      if (k.getOriginal() != null && (k.getOriginal().getIdnum() == id)) {
        /* Original descriptor was switched, booting it and restoring normal body control. */

        Comm.writeToOutput(d, "\r\nMultiple login detected -- disconnecting.\r\n");
        k.setState(ConnectionState.CLOSE);
        if (target == null) {
          target = k.getOriginal();
          mode = UNSWITCH;
        }
        if (k.getCharacter() != null) {
          k.getCharacter().setDesc(null);
        }
        k.setCharacter(null);
        k.setOriginal(null);
      } else if (k.getCharacter() != null
          && k.getCharacter().getIdnum() == id
          && k.getOriginal() != null) {
        /* Character taking over their own body, while an immortal was switched to it. */

        ActWizard.doReturn(k.getCharacter(), null, null, 0);
      } else if (k.getCharacter() != null && k.getCharacter().getIdnum() == id) {
        /* Character taking over their own body. */

        if (target == null && k.getState() == ConnectionState.PLAYING) {
          Comm.writeToOutput(k, "\r\nThis body has been usurped!\r\n");
          target = k.getCharacter();
          mode = USURP;
        }
        k.getCharacter().setDesc(null);
        k.setCharacter(null);
        k.setOriginal(null);
        Comm.writeToOutput(k, "\r\nMultiple login detected -- disconnecting.\r\n");
        k.setState(ConnectionState.CLOSE);
      }
    }

    /*
     * now, go through the character list, deleting all characters that
     * are not already marked for deletion from the above step (i.e., in the
     * CON_HANGUP state), and have not already been selected as a target for
     * switching into.  In addition, if we haven't already found a target,
     * choose one if one is available (while still deleting the other
     * duplicates, though theoretically none should be able to exist).
     */

    for (ch = game.characterList; ch != null; ch = nextCh) {
      nextCh = ch.getNext();

      if (ch.isNpc()) {
        continue;
      }
      if (ch.getIdnum() != id) {
        continue;
      }

      /* ignore chars with descriptors (already handled by above step) */
      if (ch.getDesc() != null) {
        continue;
      }

      /* don't extract the target char we've found one already */
      if (ch == target) {
        continue;
      }

      /* we don't already have a target and found a candidate for switching */
      if (target == null) {
        target = ch;
        mode = RECON;
        continue;
      }

      /* we've found a duplicate - blow him away, dumping his eq in limbo. */
      if (ch.getInRoom() != Structs.NOWHERE) {
        Handler.charFromRoom(ch);
      }
      Handler.charToRoom(ch, 1);
      Handler.extractChar(ch);
    }

    /* no target for switching into was found - allow login to continue */
    if (target == null) {
      return false;
    }

    /* Okay, we've found a target.  Connect d to target. */
    Db.freeChar(d.getCharacter()); /* get rid of the old char */
    d.setCharacter(target);
    d.getCharacter().setDesc(d);
    d.setOriginal(null);
    d.getCharacter().getCharSpecials().setTimer(0);
    d.getCharacter().removePlayerFlag(PlayerFlag.MAILING, PlayerFlag.WRITING);
    d.getCharacter().removeAffectFlag(AffectFlag.GROUP);
    d.setState(ConnectionState.PLAYING);

    switch (mode) {
      case RECON:
        Comm.writeToOutput(d, "Reconnecting.\r\n");
        Comm.act("$n has reconnected.", true, d.getCharacter(), null, null, Comm.TO_ROOM);
        mudlog(
            NRM,
            MAX(Structs.LVL_IMMORT, d.getCharacter().getInvisLevel()),
            true,
            "%s [%s] has reconnected.",
            d.getCharacter().getName(),
            d.getHost());
        break;
      case USURP:
        Comm.writeToOutput(d, "You take over your own body, already in use!\r\n");
        Comm.act(
            "$n suddenly keels over in pain, surrounded by a white aura...\r\n"
                + "$n's body has been taken over by a new spirit!",
            true,
            d.getCharacter(),
            null,
            null,
            Comm.TO_ROOM);
        mudlog(
            NRM,
            MAX(Structs.LVL_IMMORT, d.getCharacter().getInvisLevel()),
            true,
            "%s has re-logged in ... disconnecting old socket.",
            d.getCharacter().getName());
        break;
      case UNSWITCH:
        Comm.writeToOutput(d, "Reconnecting to unswitched char.");
        mudlog(
            NRM,
            MAX(Structs.LVL_IMMORT, d.getCharacter().getInvisLevel()),
            true,
            "%s [%s] has reconnected.",
            d.getCharacter().getName(),
            d.getHost());
        break;
      default:
        break;
    }

    return true;
  }

  /* deal with newcomers and other non-playing sockets */
  public static void nanny(DescriptorData d, String arg) {
    int loadResult; /* Overloaded variable */

    arg = skipSpaces(arg);

    switch (d.getState()) {
      case GET_NAME: /* wait for input of name */
        if (d.getCharacter() == null) {
          d.setCharacter(new CharData());
          Db.clearChar(d.getCharacter());
          d.getCharacter().setPlayerSpecials(new PlayerSpecialData());
          d.getCharacter().setDesc(d);
        }
        if (arg.isEmpty()) {
          d.setState(ConnectionState.CLOSE);
        } else {
          StringBuilder tmpName = new StringBuilder();
          String buf;
          CharFileU tmpStore = new CharFileU();
          int playerI;

          if (_parse_name(arg, tmpName)
              || tmpName.length() < 2
              || tmpName.length() > Structs.MAX_NAME_LENGTH
              || !Ban.validName(tmpName.toString())
              || fillWord(buf = tmpName.toString()) != 0
              || reservedWord(buf) != 0) {
            Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
            return;
          }
          String tn = tmpName.toString();
          if ((playerI = Db.loadChar(tn, tmpStore)) > -1) {
            Db.storeToChar(tmpStore, d.getCharacter());
            d.getCharacter().setPfilepos(playerI);

            if (d.getCharacter().isPlayerFlagged(PlayerFlag.DELETED)) {
              /* We get a false positive from the original deleted character. */
              Db.freeChar(d.getCharacter());
              /* Check for multiple creations... */
              if (!Ban.validName(tn)) {
                Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
                return;
              }
              d.setCharacter(new CharData());
              Db.clearChar(d.getCharacter());
              d.getCharacter().setPlayerSpecials(new PlayerSpecialData());
              d.getCharacter().setDesc(d);
              tn = CAP(tn); /* CAP() capitalizes tmp_name in place in C */
              d.getCharacter().setPcName(tn);
              d.getCharacter().setPfilepos(playerI);
              Comm.writeToOutput(d, "Did I get that right, %s (Y/N)? ", tn);
              d.setState(ConnectionState.NAME_CNFRM);
            } else {
              /* undo it just in case they are set */
              d.getCharacter()
                  .removePlayerFlag(PlayerFlag.WRITING, PlayerFlag.MAILING, PlayerFlag.CRYO);
              d.getCharacter().removeAffectFlag(AffectFlag.GROUP);
              Comm.writeToOutput(d, "Password: ");
              Comm.echoOff(d);
              d.setIdleTics(0);
              d.setState(ConnectionState.PASSWORD);
            }
          } else {
            /* player unknown -- make new character */

            /* Check for multiple creations of a character. */
            if (!Ban.validName(tn)) {
              Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
              return;
            }
            tn = CAP(tn); /* CAP() capitalizes tmp_name in place in C */
            d.getCharacter().setPcName(tn);

            Comm.writeToOutput(d, "Did I get that right, %s (Y/N)? ", tn);
            d.setState(ConnectionState.NAME_CNFRM);
          }
        }
        break;

      case NAME_CNFRM: /* wait for conf. of new name    */
        if (!arg.isEmpty() && UPPER(arg.charAt(0)) == 'Y') {
          if (Ban.isbanned(d) >= Db.BAN_NEW) {
            mudlog(
                NRM,
                Structs.LVL_GOD,
                true,
                "Request for new char %s denied from [%s] (siteban)",
                d.getCharacter().getPcName(),
                d.getHost());
            Comm.writeToOutput(d, "Sorry, new characters are not allowed from your site!\r\n");
            d.setState(ConnectionState.CLOSE);
            return;
          }
          if (game.circleRestrict != 0) {
            Comm.writeToOutput(d, "Sorry, new players can't be created at the moment.\r\n");
            mudlog(
                NRM,
                Structs.LVL_GOD,
                true,
                "Request for new char %s denied from [%s] (wizlock)",
                d.getCharacter().getPcName(),
                d.getHost());
            d.setState(ConnectionState.CLOSE);
            return;
          }
          Comm.writeToOutput(
              d, "New character.\r\nGive me a password for %s: ", d.getCharacter().getPcName());
          Comm.echoOff(d);
          d.setState(ConnectionState.NEWPASSWD);
        } else if (!arg.isEmpty() && (arg.charAt(0) == 'n' || arg.charAt(0) == 'N')) {
          Comm.writeToOutput(d, "Okay, what IS it, then? ");
          Db.freeChar(d.getCharacter());
          d.setState(ConnectionState.GET_NAME);
        } else {
          Comm.writeToOutput(d, "Please type Yes or No: ");
        }
        break;

      case PASSWORD: /* get pwd for known player      */
        /*
         * To really prevent duping correctly, the player's record should
         * be reloaded from disk at this point (after the password has been
         * typed).  However I'm afraid that trying to load a character over
         * an already loaded character is going to cause some problem down the
         * road that I can't see at the moment.  So to compensate, I'm going to
         * (1) add a 15 or 20-second time limit for entering a password, and (2)
         * re-add the code to cut off duplicates when a player quits.  JE 6 Feb 96
         */

        Comm.echoOn(d); /* turn echo back on */

        /* New echo_on() eats the return on telnet. Extra space better than none. */
        Comm.writeToOutput(d, "\r\n");

        if (arg.isEmpty()) {
          d.setState(ConnectionState.CLOSE);
        } else {
          if (strncmp(
                  CRYPT(arg, d.getCharacter().getPasswd()),
                  d.getCharacter().getPasswd(),
                  Structs.MAX_PWD_LENGTH)
              != 0) {
            mudlog(
                BRF,
                Structs.LVL_GOD,
                true,
                "Bad PW: %s [%s]",
                d.getCharacter().getName(),
                d.getHost());
            d.getCharacter().setBadPws(d.getCharacter().getBadPws() + 1);
            Db.saveChar(d.getCharacter());
            d.setBadPws(d.getBadPws() + 1);
            if (d.getBadPws() >= Config.maxBadPws) {
              /* 3 strikes and you're out. */
              Comm.writeToOutput(d, "Wrong password... disconnecting.\r\n");
              d.setState(ConnectionState.CLOSE);
            } else {
              Comm.writeToOutput(d, "Wrong password.\r\nPassword: ");
              Comm.echoOff(d);
            }
            return;
          }

          /* Password was correct. */
          loadResult = d.getCharacter().getBadPws();
          d.getCharacter().setBadPws(0);
          d.setBadPws(0);

          if (Ban.isbanned(d) == Db.BAN_SELECT
              && !d.getCharacter().isPlayerFlagged(PlayerFlag.SITEOK)) {
            Comm.writeToOutput(
                d, "Sorry, this char has not been cleared for login from your site!\r\n");
            d.setState(ConnectionState.CLOSE);
            mudlog(
                NRM,
                Structs.LVL_GOD,
                true,
                "Connection attempt for %s denied from %s",
                d.getCharacter().getName(),
                d.getHost());
            return;
          }
          if (d.getCharacter().getLevel() < game.circleRestrict) {
            Comm.writeToOutput(d, "The game is temporarily restricted.. try again later.\r\n");
            d.setState(ConnectionState.CLOSE);
            mudlog(
                NRM,
                Structs.LVL_GOD,
                true,
                "Request for login denied for %s [%s] (wizlock)",
                d.getCharacter().getName(),
                d.getHost());
            return;
          }
          /* check and make sure no other copies of this player are logged in */
          if (performDupeCheck(d)) {
            return;
          }

          if (d.getCharacter().getLevel() >= Structs.LVL_IMMORT) {
            Comm.writeToOutput(d, "%s", game.imotd);
          } else {
            Comm.writeToOutput(d, "%s", game.motd);
          }

          mudlog(
              BRF,
              MAX(Structs.LVL_IMMORT, d.getCharacter().getInvisLevel()),
              true,
              "%s [%s] has connected.",
              d.getCharacter().getName(),
              d.getHost());

          if (loadResult != 0) {
            Comm.writeToOutput(
                d,
                "\r\n\r\n\007\007\007" + "%s%d LOGIN FAILURE%s SINCE LAST SUCCESSFUL LOGIN.%s\r\n",
                Screen.CCRED(d.getCharacter(), Screen.cSPR),
                loadResult,
                (loadResult > 1) ? "S" : "",
                Screen.CCNRM(d.getCharacter(), Screen.cSPR));
            d.getCharacter().setBadPws(0);
          }
          Comm.writeToOutput(d, "\r\n*** PRESS RETURN: ");
          d.setState(ConnectionState.RMOTD);
        }
        break;

      case NEWPASSWD:
      case CHPWD_GETNEW:
        if (arg.isEmpty()
            || arg.length() > Structs.MAX_PWD_LENGTH
            || arg.length() < 3
            || strCmp(arg, d.getCharacter().getPcName()) == 0) {
          Comm.writeToOutput(d, "\r\nIllegal password.\r\nPassword: ");
          return;
        }
        {
          String crypted = CRYPT(arg, d.getCharacter().getPcName());
          d.getCharacter()
              .setPasswd(
                  crypted.length() > Structs.MAX_PWD_LENGTH
                      ? crypted.substring(0, Structs.MAX_PWD_LENGTH)
                      : crypted);
        }

        Comm.writeToOutput(d, "\r\nPlease retype password: ");
        if (d.getState() == ConnectionState.NEWPASSWD) {
          d.setState(ConnectionState.CNFPASSWD);
        } else {
          d.setState(ConnectionState.CHPWD_VRFY);
        }
        break;

      case CNFPASSWD:
      case CHPWD_VRFY:
        if (strncmp(
                CRYPT(arg, d.getCharacter().getPasswd()),
                d.getCharacter().getPasswd(),
                Structs.MAX_PWD_LENGTH)
            != 0) {
          Comm.writeToOutput(d, "\r\nPasswords don't match... start over.\r\nPassword: ");
          if (d.getState() == ConnectionState.CNFPASSWD) {
            d.setState(ConnectionState.NEWPASSWD);
          } else {
            d.setState(ConnectionState.CHPWD_GETNEW);
          }
          return;
        }
        Comm.echoOn(d);

        if (d.getState() == ConnectionState.CNFPASSWD) {
          Comm.writeToOutput(d, "\r\nWhat is your sex (M/F)? ");
          d.setState(ConnectionState.QSEX);
        } else {
          Db.saveChar(d.getCharacter());
          Comm.writeToOutput(d, "\r\nDone.\r\n%s", Config.MENU);
          d.setState(ConnectionState.MENU);
        }
        break;

      case QSEX: /* query sex of new user         */
        switch (arg.isEmpty() ? '\0' : arg.charAt(0)) {
          case 'm':
          case 'M':
            d.getCharacter().setSex(Sex.MALE);
            break;
          case 'f':
          case 'F':
            d.getCharacter().setSex(Sex.FEMALE);
            break;
          default:
            Comm.writeToOutput(d, "That is not a sex..\r\n" + "What IS your sex? ");
            return;
        }

        Comm.writeToOutput(d, "%s\r\nClass: ", PlayerClass.classMenu);
        d.setState(ConnectionState.QCLASS);
        break;

      case QCLASS:
        CharClass chosenClass = PlayerClass.parseClass(arg.isEmpty() ? '\0' : arg.charAt(0));
        if (chosenClass == CharClass.UNDEFINED) {
          Comm.writeToOutput(d, "\r\nThat's not a class.\r\nClass: ");
          return;
        } else {
          d.getCharacter().setCharClass(chosenClass);
        }

        if (d.getCharacter().getPfilepos() < 0) {
          d.getCharacter().setPfilepos(Db.createEntry(d.getCharacter().getPcName()));
        }
        /* Now GET_NAME() will work properly. */
        Db.initChar(d.getCharacter());
        Db.saveChar(d.getCharacter());
        Comm.writeToOutput(d, "%s\r\n*** PRESS RETURN: ", game.motd);
        d.setState(ConnectionState.RMOTD);

        mudlog(
            NRM,
            Structs.LVL_IMMORT,
            true,
            "%s [%s] new player.",
            d.getCharacter().getName(),
            d.getHost());
        break;

      case RMOTD: /* read CR after printing motd   */
        Comm.writeToOutput(d, "%s", Config.MENU);
        d.setState(ConnectionState.MENU);
        break;

      case MENU:
        {
          /* get selection from main menu  */
          int loadRoom;

          switch (arg.isEmpty() ? '\0' : arg.charAt(0)) {
            case '0':
              Comm.writeToOutput(d, "Goodbye.\r\n");
              d.setState(ConnectionState.CLOSE);
              break;

            case '1':
              Db.resetChar(d.getCharacter());
              Alias.readAliases(d.getCharacter());

              if (d.getCharacter().isPlayerFlagged(PlayerFlag.INVSTART)) {
                d.getCharacter().setInvisLevel(d.getCharacter().getLevel());
              }

              /*
               * We have to place the character in a room before equipping them
               * or equip_char() will gripe about the person in NOWHERE.
               */
              if ((loadRoom = d.getCharacter().getLoadRoom()) != Structs.NOWHERE) {
                loadRoom = Db.realRoom(loadRoom);
              }

              /* If char was saved with NOWHERE, or real_room above failed... */
              if (loadRoom == Structs.NOWHERE) {
                if (d.getCharacter().getLevel() >= Structs.LVL_IMMORT) {
                  loadRoom = game.rImmortStartRoom;
                } else {
                  loadRoom = game.rMortalStartRoom;
                }
              }

              if (d.getCharacter().isPlayerFlagged(PlayerFlag.FROZEN)) {
                loadRoom = game.rFrozenStartRoom;
              }

              Comm.sendToChar(d.getCharacter(), "%s", Config.WELC_MESSG);
              d.getCharacter().setNext(game.characterList);
              game.characterList = d.getCharacter();
              Handler.charToRoom(d.getCharacter(), loadRoom);
              loadResult = ObjSave.crashLoad(d.getCharacter());

              /* Clear their load room if it's not persistant. */
              if (!d.getCharacter().isPlayerFlagged(PlayerFlag.LOADROOM)) {
                d.getCharacter().setLoadRoom(Structs.NOWHERE);
              }
              Db.saveChar(d.getCharacter());

              Comm.act(
                  "$n has entered the game.", true, d.getCharacter(), null, null, Comm.TO_ROOM);

              d.setState(ConnectionState.PLAYING);
              if (d.getCharacter().getLevel() == 0) {
                PlayerClass.doStart(d.getCharacter());
                Comm.sendToChar(d.getCharacter(), "%s", Config.START_MESSG);
              }
              ActInformative.lookAtRoom(d.getCharacter(), false);
              if (Mail.hasMail(d.getCharacter().getIdnum()) != 0) {
                Comm.sendToChar(d.getCharacter(), "You have mail waiting.\r\n");
              }
              if (loadResult == 2) {
                /* rented items lost */
                Comm.sendToChar(
                    d.getCharacter(),
                    "\r\n\007You could not afford your rent!\r\n"
                        + "Your possesions have been donated to the Salvation Army!\r\n");
              }
              d.setHasPrompt(false);
              break;

            case '2':
              if (d.getCharacter().getPlayer().getDescription() != null) {
                Comm.writeToOutput(
                    d, "Old description:\r\n%s", d.getCharacter().getPlayer().getDescription());
                d.getCharacter().getPlayer().setDescription(null);
              }
              Comm.writeToOutput(
                  d,
                  "Enter the new text you'd like others to see when they look at you.\r\n"
                      + "Terminate with a '@' on a new line.\r\n");
              final CharData fch = d.getCharacter();
              d.setStr(
                  Structs.StrRef.of(
                      () -> fch.getPlayer().getDescription(),
                      v -> fch.getPlayer().setDescription(v)));
              d.setMaxStr(Structs.EXDSCR_LENGTH);
              d.setState(ConnectionState.EXDESC);
              break;

            case '3':
              Modify.pageString(d, game.background, false);
              d.setState(ConnectionState.RMOTD);
              break;

            case '4':
              Comm.writeToOutput(d, "\r\nEnter your old password: ");
              Comm.echoOff(d);
              d.setState(ConnectionState.CHPWD_GETOLD);
              break;

            case '5':
              Comm.writeToOutput(d, "\r\nEnter your password for verification: ");
              Comm.echoOff(d);
              d.setState(ConnectionState.DELCNF1);
              break;

            default:
              Comm.writeToOutput(d, "\r\nThat's not a menu choice!\r\n%s", Config.MENU);
              break;
          }
          break;
        }

      case CHPWD_GETOLD:
        if (strncmp(
                CRYPT(arg, d.getCharacter().getPasswd()),
                d.getCharacter().getPasswd(),
                Structs.MAX_PWD_LENGTH)
            != 0) {
          Comm.echoOn(d);
          Comm.writeToOutput(d, "\r\nIncorrect password.\r\n%s", Config.MENU);
          d.setState(ConnectionState.MENU);
        } else {
          Comm.writeToOutput(d, "\r\nEnter a new password: ");
          d.setState(ConnectionState.CHPWD_GETNEW);
        }
        return;

      case DELCNF1:
        Comm.echoOn(d);
        if (strncmp(
                CRYPT(arg, d.getCharacter().getPasswd()),
                d.getCharacter().getPasswd(),
                Structs.MAX_PWD_LENGTH)
            != 0) {
          Comm.writeToOutput(d, "\r\nIncorrect password.\r\n%s", Config.MENU);
          d.setState(ConnectionState.MENU);
        } else {
          Comm.writeToOutput(
              d,
              "\r\nYOU ARE ABOUT TO DELETE THIS CHARACTER PERMANENTLY.\r\n"
                  + "ARE YOU ABSOLUTELY SURE?\r\n\r\n"
                  + "Please type \"yes\" to confirm: ");
          d.setState(ConnectionState.DELCNF2);
        }
        break;

      case DELCNF2:
        if (arg.equals("yes") || arg.equals("YES")) {
          if (d.getCharacter().isPlayerFlagged(PlayerFlag.FROZEN)) {
            Comm.writeToOutput(
                d,
                "You try to kill yourself, but the ice stops you.\r\n"
                    + "Character not deleted.\r\n\r\n");
            d.setState(ConnectionState.CLOSE);
            return;
          }
          if (d.getCharacter().getLevel() < Structs.LVL_GRGOD) {
            d.getCharacter().setPlayerFlag(PlayerFlag.DELETED);
          }
          Db.saveChar(d.getCharacter());
          ObjSave.crashDeleteFile(d.getCharacter().getName());
          Alias.deleteAliases(d.getCharacter().getName());
          Comm.writeToOutput(
              d, "Character '%s' deleted!\r\n" + "Goodbye.\r\n", d.getCharacter().getName());
          mudlog(
              NRM,
              Structs.LVL_GOD,
              true,
              "%s (lev %d) has self-deleted.",
              d.getCharacter().getName(),
              d.getCharacter().getLevel());
          d.setState(ConnectionState.CLOSE);
          return;
        } else {
          Comm.writeToOutput(d, "\r\nCharacter not deleted.\r\n%s", Config.MENU);
          d.setState(ConnectionState.MENU);
        }
        break;

      /*
       * It's possible, if enough pulses are missed, to kick someone off
       * while they are at the password prompt. We'll just defer to let
       * the game_loop() axe them.
       */
      case CLOSE:
        break;

      default:
        log(
            "SYSERR: Nanny: illegal state of con'ness (%d) for '%s'; closing connection.",
            d.getState(), d.getCharacter() != null ? d.getCharacter().getName() : "<unknown>");
        d.setState(ConnectionState.DISCONNECT); /* Safest to do. */
        break;
    }
  }
}
