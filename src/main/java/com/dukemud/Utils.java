// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): utils.c, utils.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: utils.c                                       Part of CircleMUD *
// *  Usage: various internal functions of a utility nature                  *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: utils.h                                       Part of CircleMUD *
// *  Usage: header file: utility macros and prototypes of utility funcs     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;

import com.dukemud.Structs.Special;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.FollowType;
import com.dukemud.model.PlayerSpecialData;
import com.dukemud.model.RoomData;
import com.dukemud.model.TimeInfoData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sunlight;
import java.time.ZonedDateTime;

/**
 * Port of CircleMUD 3.1 utils.h (macros and constants) and the parts of utils.c that the macros
 * need. The rest of utils.c is added to this class when it is ported.
 *
 * <p>Macro conventions: - A C macro that is only read becomes a static method with the same name. -
 * A C macro that is also assigned to (GET_LEVEL(ch) = 5, GET_HIT(ch) -= x, SET_BIT(PLR_FLAGS(ch),
 * f)) becomes a getter FOO(ch) plus a setter overload FOO(ch, value): GET_FOO(ch, 5); PLR_FLAGS(ch,
 * SET_BIT(PLR_FLAGS(ch), f)); - Accessor macros on CharData are being migrated to instance methods
 * (ch.getLevel(), ch.setHit(v), ch.isNpc(), ...). - Macros used as conditions return boolean.
 */
public final class Utils {
  private Utils() {}

  /* external declarations and prototypes **********************************/

  public static final int READ_SIZE = 256;

  /* #define log basic_mud_log */
  public static void log(String format, Object... args) {
    basicMudLog(format, args);
  }

  /* utils.c: basic_mud_vlog() / basic_mud_log() */
  public static void basicMudVlog(String format, Object... args) {
    if (game.logfile == null) {
      System.out.println("SYSERR: Using log() before stream was initialized!");
      return;
    }
    if (format == null) {
      format = "SYSERR: log() received a NULL format.";
    }

    ZonedDateTime now = ZonedDateTime.now();
    /* asctime() is "Wed Dec  9 21:55:12 2026"; the C code prints chars 4..18 of it. */
    String timeS =
        String.format(
            java.util.Locale.US,
            "%s %2d %02d:%02d:%02d",
            now.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
            now.getDayOfMonth(),
            now.getHour(),
            now.getMinute(),
            now.getSecond());

    game.logfile.print(Printf.format("%-15.15s :: ", timeS));
    game.logfile.print(Printf.format(format, args));
    game.logfile.print('\n');
    game.logfile.flush();
  }

  /* So mudlog() can use the same function. */
  public static void basicMudLog(String format, Object... args) {
    basicMudVlog(format, args);
  }

  /* C: time(0) / time(NULL).  Seconds since the epoch. */
  /* asctime(localtime(&t)): "Www Mmm dd hh:mm:ss yyyy\n" (day of month space padded) */
  public static String asctime(long t) {
    java.time.ZonedDateTime z =
        java.time.Instant.ofEpochSecond(t).atZone(java.time.ZoneId.systemDefault());
    return String.format(
        java.util.Locale.US,
        "%s %s %2d %02d:%02d:%02d %d\n",
        z.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
        z.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
        z.getDayOfMonth(),
        z.getHour(),
        z.getMinute(),
        z.getSecond(),
        z.getYear());
  }

  public static long time(long ignored) {
    return System.currentTimeMillis() / 1000;
  }

  /* utils.c ***************************************************************/

  /* external globals */
  /* extern struct time_data time_info;  -- defined in db.c */

  /* creates a random number in interval [from;to] */
  public static int randNumber(int from, int to) {
    /* error checking in case people call this incorrectly */
    if (from > to) {
      int tmp = from;
      from = to;
      to = tmp;
      log(
          "SYSERR: rand_number() should be called with lowest, then highest. (%d, %d), not (%d,"
              + " %d).",
          from, to, to, from);
    }

    /*
     * This should always be of the form:
     *
     * ((float)(to - from + 1) * rand() / (float)(RAND_MAX + from) + from);
     *
     * if you are using rand() due to historical non-randomness of the
     * lower bits in older implementations.  We always use circle_random()
     * though, which shouldn't have that problem.
     */
    return (int) ((CircleRandom.circleRandom() % (to - from + 1)) + from);
  }

  /* simulates dice roll */
  public static int dice(int num, int size) {
    int sum = 0;

    if (size <= 0 || num <= 0) {
      return 0;
    }

    while (num-- > 0) {
      sum += randNumber(1, size);
    }

    return sum;
  }

  /* Be wary of sign issues with this. */
  public static int MIN(int a, int b) {
    return a < b ? a : b;
  }

  /* Be wary of sign issues with this. */
  public static int MAX(int a, int b) {
    return a > b ? a : b;
  }

  /*
   * C: char *CAP(char *txt) upper-cases the first character IN PLACE and returns txt.
   * Java strings are immutable: use the return value (CAP(buf) as a statement has no effect).
   */
  public static String CAP(String txt) {
    if (txt.isEmpty()) {
      return txt;
    }
    return UPPER(txt.charAt(0)) + txt.substring(1);
  }

  /*
   * strlcpy(): in C, copies up to totalsize-1 chars into dest and returns strlen(source).
   * Java: the (truncated) copy is what the caller would find in dest.
   */
  public static String strlcpyCopy(String source, int totalsize) {
    return source.length() > totalsize - 1
        ? source.substring(0, Math.max(0, totalsize - 1))
        : source;
  }

  /* Strips \r\n from end of string. */
  public static String pruneCrlf(String txt) {
    int i = txt.length();
    while (i > 0 && (txt.charAt(i - 1) == '\n' || txt.charAt(i - 1) == '\r')) {
      i--;
    }
    return txt.substring(0, i);
  }

  /* char at index i of a C string, 0 at or past the terminator */
  private static char cat(String s, int i) {
    return i < s.length() ? s.charAt(i) : 0;
  }

  /*
   * str_cmp: a case-insensitive version of strcmp().
   * Returns: 0 if equal, > 0 if arg1 > arg2, or < 0 if arg1 < arg2.
   *
   * Scan until strings are found different or we reach the end of both.
   */
  public static int strCmp(String arg1, String arg2) {
    int chk;
    int i;

    if (arg1 == null || arg2 == null) {
      log("SYSERR: str_cmp() passed a NULL pointer, %p or %p.", arg1, arg2);
      return 0;
    }

    for (i = 0; cat(arg1, i) != 0 || cat(arg2, i) != 0; i++) {
      if ((chk = LOWER(cat(arg1, i)) - LOWER(cat(arg2, i))) != 0) {
        return chk;
      }
    } /* not equal */

    return 0;
  }

  /*
   * strn_cmp: a case-insensitive version of strncmp().
   * Returns: 0 if equal, > 0 if arg1 > arg2, or < 0 if arg1 < arg2.
   *
   * Scan until strings are found different, the end of both, or n is reached.
   */
  public static int strnCmp(String arg1, String arg2, int n) {
    int chk;
    int i;

    if (arg1 == null || arg2 == null) {
      log("SYSERR: strn_cmp() passed a NULL pointer, %p or %p.", arg1, arg2);
      return 0;
    }

    for (i = 0; (cat(arg1, i) != 0 || cat(arg2, i) != 0) && (n > 0); i++, n--) {
      if ((chk = LOWER(cat(arg1, i)) - LOWER(cat(arg2, i))) != 0) {
        return chk;
      }
    } /* not equal */

    return 0;
  }

  /* log a death trap hit */
  public static void logDeathTrap(CharData ch) {
    mudlog(
        BRF,
        LVL_IMMORT,
        true,
        "%s hit death trap #%d (%s)",
        ch.getName(),
        GET_ROOM_VNUM(ch.getInRoom()),
        game.world[ch.getInRoom()].getName());
  }

  /* the "touch" command, essentially. */
  public static int touch(String path) {
    CFile fl;

    if ((fl = CFile.fopen(path, "a")) == null) {
      log("SYSERR: %s: %s", path, CFile.strerrorLast);
      return -1;
    } else {
      fl.fclose();
      return 0;
    }
  }

  /*
   * mudlog -- log mud messages to a file & to online imm's syslogs
   * based on syslog by Fen Jul 3, 1992
   */
  public static void mudlog(int type, int level, boolean file, String str, Object... args) {
    String buf;
    DescriptorData i;

    if (str == null) {
      return;
    } /* eh, oh well. */

    if (file) {
      basicMudVlog(str, args);
    }

    if (level < 0) {
      return;
    }

    String msg = Printf.format(str, args);
    if (msg.length() > MAX_STRING_LENGTH - 6 - 1) /* vsnprintf(buf + 2, sizeof(buf) - 6, ...) */ {
      msg = msg.substring(0, MAX_STRING_LENGTH - 6 - 1);
    }
    buf = "[ " + msg + " ]\r\n";

    for (i = game.descriptorList; i != null; i = i.getNext()) {
      if (i.getState() != ConnectionState.PLAYING || i.getCharacter().isNpc()) /* switch */ {
        continue;
      }
      if (i.getCharacter().getLevel() < level) {
        continue;
      }
      if (i.getCharacter().isPlayerFlagged(PlayerFlag.WRITING)) {
        continue;
      }
      if (type
          > (i.getCharacter().isPrefFlagged(PrefFlag.LOG1) ? 1 : 0)
              + (i.getCharacter().isPrefFlagged(PrefFlag.LOG2) ? 2 : 0)) {
        continue;
      }

      Comm.sendToChar(
          i.getCharacter(),
          "%s%s%s",
          Screen.CCGRN(i.getCharacter(), Screen.cNRM),
          buf,
          Screen.CCNRM(i.getCharacter(), Screen.cNRM));
    }
  }

  /* <ctype.h> in the C locale */
  public static boolean isspace(int c) {
    return c == ' ' || (c >= 9 && c <= 13);
  }

  public static boolean isdigit(int c) {
    return c >= '0' && c <= '9';
  }

  public static boolean islower(int c) {
    return c >= 'a' && c <= 'z';
  }

  public static boolean isupper(int c) {
    return c >= 'A' && c <= 'Z';
  }

  public static boolean isalpha(int c) {
    return islower(c) || isupper(c);
  }

  public static boolean isalnum(int c) {
    return isalpha(c) || isdigit(c);
  }

  public static char tolower(int c) {
    return LOWER((char) c);
  }

  public static char toupper(int c) {
    return UPPER((char) c);
  }

  /* C exit(): the MUD never returns from these. */
  public static void exit(int status) {
    game.logfile.flush();
    System.exit(status);
  }

  /* char of a C string at index i, treating the end as the NUL terminator */
  private static char first(String s) {
    return s.isEmpty() ? 0 : s.charAt(0);
  }

  /*
   * Char-buffer convention: where C fills a caller's "char *result", Java fills a
   * StringBuilder (cleared first, as the C code overwrites the buffer).
   *
   * bitvector_t is unsigned long, so the shift is unsigned.
   */
  public static int sprintbit(long bitvector, String[] names, StringBuilder result, int reslen) {
    int len = 0;
    int nlen;
    long nr;

    result.setLength(0);

    for (nr = 0; bitvector != 0 && len < reslen; bitvector >>>= 1) {
      if (IS_SET(bitvector, 1)) {
        String s = first(names[(int) nr]) != '\n' ? names[(int) nr] : "UNDEFINED";
        /* snprintf(result + len, reslen - len, "%s ", s) */
        String full = s + " ";
        nlen = full.length();
        int room = reslen - len - 1; /* snprintf leaves room for the NUL */
        result.append(nlen > room ? full.substring(0, Math.max(0, room)) : full);
        if (len + nlen >= reslen || nlen < 0) {
          break;
        }
        len += nlen;
      }

      if (first(names[(int) nr]) != '\n') {
        nr++;
      }
    }

    if (result.length() == 0) {
      result.append(strlcpyCopy("NOBITS ", reslen));
      len = "NOBITS ".length();
    }

    return len;
  }

  public static int sprinttype(int type, String[] names, StringBuilder result, int reslen) {
    int nr = 0;

    while (type != 0 && first(names[nr]) != '\n') {
      type--;
      nr++;
    }

    String src = first(names[nr]) != '\n' ? names[nr] : "UNDEFINED";
    result.setLength(0);
    result.append(strlcpyCopy(src, reslen));
    return src.length();
  }

  /* Calculate the REAL time passed over the last t2-t1 centuries (secs) */
  public static TimeInfoData realTimePassed(long t2, long t1) {
    long secs;
    TimeInfoData now = new TimeInfoData(); /* C: static, returned by pointer */

    secs = t2 - t1;

    now.setHours((int) ((secs / SECS_PER_REAL_HOUR) % 24)); /* 0..23 hours */
    secs -= SECS_PER_REAL_HOUR * now.getHours();

    now.setDay((int) (secs / SECS_PER_REAL_DAY)); /* 0..34 days  */
    /* secs -= SECS_PER_REAL_DAY * now.day; - Not used. */

    now.setMonth(-1);
    now.setYear(-1);

    return now;
  }

  /* Calculate the MUD time passed over the last t2-t1 centuries (secs) */
  public static TimeInfoData mudTimePassed(long t2, long t1) {
    long secs;
    TimeInfoData now = new TimeInfoData(); /* C: static, returned by pointer */

    secs = t2 - t1;

    now.setHours((int) ((secs / SECS_PER_MUD_HOUR) % 24)); /* 0..23 hours */
    secs -= SECS_PER_MUD_HOUR * now.getHours();

    now.setDay((int) ((secs / SECS_PER_MUD_DAY) % 35)); /* 0..34 days  */
    secs -= SECS_PER_MUD_DAY * now.getDay();

    now.setMonth((int) ((secs / SECS_PER_MUD_MONTH) % 17)); /* 0..16 months */
    secs -= SECS_PER_MUD_MONTH * now.getMonth();

    now.setYear((int) (secs / SECS_PER_MUD_YEAR)); /* 0..XX? years */

    return now;
  }

  public static long mudTimeToSecs(TimeInfoData now) {
    long when = 0;

    when += (long) now.getYear() * SECS_PER_MUD_YEAR;
    when += (long) now.getMonth() * SECS_PER_MUD_MONTH;
    when += (long) now.getDay() * SECS_PER_MUD_DAY;
    when += (long) now.getHours() * SECS_PER_MUD_HOUR;

    return time(0) - when;
  }

  public static TimeInfoData age(CharData ch) {
    TimeInfoData playerAge = mudTimePassed(time(0), ch.getPlayer().getTime().getBirth());

    playerAge.setYear(playerAge.getYear() + 17); /* All players start at 17 */

    return playerAge;
  }

  /* Check if making CH follow VICTIM will create an illegal */
  /* Follow "Loop/circle"                                    */
  public static boolean circleFollow(CharData ch, CharData victim) {
    CharData k;

    for (k = victim; k != null; k = k.getMaster()) {
      if (k == ch) {
        return true;
      }
    }

    return false;
  }

  /* Called when stop following persons, or stopping charm */
  /* This will NOT do if a character quits/dies!!          */
  public static void stopFollower(CharData ch) {
    FollowType j;
    FollowType k;

    if (ch.getMaster() == null) {
      coreDump();
      return;
    }

    if (ch.isAffectFlagged(AffectFlag.CHARM)) {
      Comm.act("You realize that $N is a jerk!", false, ch, null, ch.getMaster(), Comm.TO_CHAR);
      Comm.act("$n realizes that $N is a jerk!", false, ch, null, ch.getMaster(), Comm.TO_NOTVICT);
      Comm.act("$n hates your guts!", false, ch, null, ch.getMaster(), Comm.TO_VICT);
      if (Handler.affectedBySpell(ch, Spells.SPELL_CHARM)) {
        Handler.affectFromChar(ch, Spells.SPELL_CHARM);
      }
    } else {
      Comm.act("You stop following $N.", false, ch, null, ch.getMaster(), Comm.TO_CHAR);
      Comm.act("$n stops following $N.", true, ch, null, ch.getMaster(), Comm.TO_NOTVICT);
      Comm.act("$n stops following you.", true, ch, null, ch.getMaster(), Comm.TO_VICT);
    }

    if (ch.getMaster().getFollowers().getFollower() == ch) {
      /* Head of follower-list? */
      k = ch.getMaster().getFollowers();
      ch.getMaster().setFollowers(k.getNext());
      /* free(k); */
    } else {
      /* locate follower who is not head of list */
      for (k = ch.getMaster().getFollowers(); k.getNext().getFollower() != ch; k = k.getNext()) {}

      j = k.getNext();
      k.setNext(j.getNext());
      /* free(j); */
    }

    ch.setMaster(null);
    ch.removeAffectFlag(AffectFlag.CHARM, AffectFlag.GROUP);
  }

  public static int numFollowersCharmed(CharData ch) {
    FollowType lackey;
    int total = 0;

    for (lackey = ch.getFollowers(); lackey != null; lackey = lackey.getNext()) {
      if (lackey.getFollower().isAffectFlagged(AffectFlag.CHARM)
          && lackey.getFollower().getMaster() == ch) {
        total++;
      }
    }

    return total;
  }

  /* Called when a character that follows/is followed dies */
  public static void dieFollower(CharData ch) {
    FollowType j;
    FollowType k;

    if (ch.getMaster() != null) {
      stopFollower(ch);
    }

    for (k = ch.getFollowers(); k != null; k = j) {
      j = k.getNext();
      stopFollower(k.getFollower());
    }
  }

  /* Do NOT call this before having checked if a circle of followers */
  /* will arise. CH will follow leader                               */
  public static void addFollower(CharData ch, CharData leader) {
    FollowType k;

    if (ch.getMaster() != null) {
      coreDump();
      return;
    }

    ch.setMaster(leader);

    k = new FollowType();

    k.setFollower(ch);
    k.setNext(leader.getFollowers());
    leader.setFollowers(k);

    Comm.act("You now follow $N.", false, ch, null, leader, Comm.TO_CHAR);
    if (leader.canSee(ch)) {
      Comm.act("$n starts following you.", true, ch, null, leader, Comm.TO_VICT);
    }
    Comm.act("$n starts to follow $N.", true, ch, null, leader, Comm.TO_NOTVICT);
  }

  /*
   * get_line reads the next non-blank line off of the input stream.
   * The newline character is removed from the input.  Lines which begin
   * with '*' are considered to be comments.
   *
   * Returns the number of lines advanced in the file.  The line is placed in
   * buf (a StringBuilder in Java, cleared first only when a line was read).
   */
  public static int getLine(CFile fl, StringBuilder buf) {
    String temp;
    int lines = 0;
    int sl;

    do {
      if ((temp = fl.fgets(READ_SIZE)) == null) {
        return 0;
      }
      lines++;
    } while (temp.charAt(0) == '*' || temp.charAt(0) == '\n' || temp.charAt(0) == '\r');

    /* Last line of file doesn't always have a \n, but it should. */
    sl = temp.length();
    while (sl > 0 && (temp.charAt(sl - 1) == '\n' || temp.charAt(sl - 1) == '\r')) {
      sl--;
    }

    buf.setLength(0);
    buf.append(temp, 0, sl);
    return lines;
  }

  public static boolean getFilename(
      StringBuilder filename, int fbufsize, int mode, String origName) {
    String prefix;
    String middle;
    String suffix;
    String name;

    if (origName == null || origName.isEmpty() || filename == null) {
      log(
          "SYSERR: NULL pointer or empty string passed to get_filename(), %p or %p.",
          origName, filename);
      return false;
    }

    switch (mode) {
      case CRASH_FILE:
        prefix = Db.LIB_PLROBJS;
        suffix = Db.SUF_OBJS;
        break;
      case ALIAS_FILE:
        prefix = Db.LIB_PLRALIAS;
        suffix = Db.SUF_ALIAS;
        break;
      case ETEXT_FILE:
        prefix = Db.LIB_PLRTEXT;
        suffix = Db.SUF_TEXT;
        break;
      default:
        return false;
    }

    StringBuilder nm = new StringBuilder();
    for (int p = 0; p < origName.length(); p++) {
      nm.append(LOWER(origName.charAt(p)));
    }
    name = nm.toString();

    switch (LOWER(name.charAt(0))) {
      case 'a':
      case 'b':
      case 'c':
      case 'd':
      case 'e':
        middle = "A-E";
        break;
      case 'f':
      case 'g':
      case 'h':
      case 'i':
      case 'j':
        middle = "F-J";
        break;
      case 'k':
      case 'l':
      case 'm':
      case 'n':
      case 'o':
        middle = "K-O";
        break;
      case 'p':
      case 'q':
      case 'r':
      case 's':
      case 't':
        middle = "P-T";
        break;
      case 'u':
      case 'v':
      case 'w':
      case 'x':
      case 'y':
      case 'z':
        middle = "U-Z";
        break;
      default:
        middle = "ZZZ";
        break;
    }

    filename.setLength(0);
    filename.append(
        strlcpyCopy(
            Printf.format("%s%s" + Db.SLASH + "%s.%s", prefix, middle, name, suffix), fbufsize));
    return true;
  }

  public static int numPcInRoom(RoomData room) {
    int i = 0;
    CharData ch;

    for (ch = room.getPeople(); ch != null; ch = ch.getNextInRoom()) {
      if (!ch.isNpc()) {
        i++;
      }
    }

    return i;
  }

  /*
   * #define core_dump() core_dump_real(__FILE__, __LINE__)
   * The caller's file and line come from the stack.
   */
  public static void coreDump() {
    StackWalker.StackFrame f = StackWalker.getInstance().walk(s -> s.skip(1).findFirst()).get();
    coreDumpReal(f.getFileName(), f.getLineNumber());
  }

  /*
   * This function (derived from basic fork(); abort(); idea by Erwin S.
   * Andreasen) causes your MUD to dump core (assuming you can) but
   * continue running.  In Java it only logs; the C version does nothing more
   * by default either ("#if 0 /* By default, let's not litter. *\/").
   */
  public static void coreDumpReal(String who, int line) {
    log("SYSERR: Assertion failed at %s:%d!", who, line);
  }

  /* various constants *****************************************************/

  /* defines for mudlog() */
  public static final int OFF = 0;
  public static final int BRF = 1;
  public static final int NRM = 2;
  public static final int CMP = 3;

  /* get_filename() */
  public static final int CRASH_FILE = 0;
  public static final int ETEXT_FILE = 1;
  public static final int ALIAS_FILE = 2;

  /* breadth-first searching */
  public static final int BFS_ERROR = (-1);
  public static final int BFS_ALREADY_THERE = (-2);
  public static final int BFS_NO_PATH = (-3);

  /*
   * XXX: These constants should be configurable. See act.informative.c
   * and utils.c for other places to change.
   */
  /* mud-life time */
  public static final int SECS_PER_MUD_HOUR = 75;
  public static final int SECS_PER_MUD_DAY = (24 * SECS_PER_MUD_HOUR);
  public static final int SECS_PER_MUD_MONTH = (35 * SECS_PER_MUD_DAY);
  public static final int SECS_PER_MUD_YEAR = (17 * SECS_PER_MUD_MONTH);

  /* real-life time (remember Real Life?) */
  public static final int SECS_PER_REAL_MIN = 60;
  public static final int SECS_PER_REAL_HOUR = (60 * SECS_PER_REAL_MIN);
  public static final int SECS_PER_REAL_DAY = (24 * SECS_PER_REAL_HOUR);
  public static final int SECS_PER_REAL_YEAR = (365 * SECS_PER_REAL_DAY);

  /* string utils **********************************************************/

  public static String YESNO(boolean a) {
    return a ? "YES" : "NO";
  }

  public static String YESNO(long a) {
    return a != 0 ? "YES" : "NO";
  }

  public static String ONOFF(boolean a) {
    return a ? "ON" : "OFF";
  }

  public static String ONOFF(long a) {
    return a != 0 ? "ON" : "OFF";
  }

  public static char LOWER(char c) {
    return (c >= 'A' && c <= 'Z') ? (char) (c + ('a' - 'A')) : c;
  }

  public static char UPPER(char c) {
    return (c >= 'a' && c <= 'z') ? (char) (c + ('A' - 'a')) : c;
  }

  public static boolean ISNEWL(char ch) {
    return ch == '\n' || ch == '\r';
  }

  /* See also: ANA, SANA.  (strchr() also matches the terminating NUL, so "" gives "an".) */
  public static String AN(String string) {
    return (string.isEmpty() || "aeiouAEIOU".indexOf(string.charAt(0)) >= 0) ? "an" : "a";
  }

  /* memory utils **********************************************************/

  /*
   * CREATE()/RECREATE() have no Java equivalent: use "new" / array copies.
   * REMOVE_FROM_LIST() is a statement macro that cannot be a method; port it
   * at each use (see the comment in utils.h).
   */

  /* basic bitvector utils *************************************************/

  public static boolean IS_SET(long flag, long bit) {
    return (flag & bit) != 0;
  }

  public static int SET_BIT(int var, int bit) {
    return var | bit;
  }

  public static long SET_BIT(long var, long bit) {
    return var | bit;
  }

  public static int REMOVE_BIT(int var, int bit) {
    return var & ~bit;
  }

  public static long REMOVE_BIT(long var, long bit) {
    return var & ~bit;
  }

  public static int TOGGLE_BIT(int var, int bit) {
    return var ^ bit;
  }

  public static long TOGGLE_BIT(long var, long bit) {
    return var ^ bit;
  }

  /*
   * Accessing player specific data structures on a mobile is a very bad thing
   * to do.  Consider that changing these variables for a single mob will change
   * it for every other single mob in the game.  If we didn't specifically check
   * for it, 'wimpy' would be an extremely bad thing for a mob to do, as an
   * example.  If you really couldn't care less, change CHECK_PLAYER_SPECIAL.
   *
   * <p>CHECK_PLAYER_SPECIAL(ch, var): logs (with the caller's file:line) if ch is a mob. The
   * CharData accessors call it; callerDepth is the index of the call site in the stack trace taken
   * inside this method (0 = this method).
   */
  public static PlayerSpecialData checkPlayerSpecial(CharData ch, String var, int callerDepth) {
    if (ch.getPlayerSpecials() == game.dummyMob) {
      StackTraceElement e = new Throwable().getStackTrace()[callerDepth];
      log("SYSERR: Mob using '" + var + "' at " + e.getFileName() + ":" + e.getLineNumber() + ".");
    }
    return ch.getPlayerSpecials();
  }

  /* SPELL_ROUTINES(spl) -- (spell_info[spl].routines) is added with spell_parser.c */

  /*
   * See http://www.circlemud.org/~greerga/todo/todo.009 to eliminate MOB_ISNPC.
   * IS_MOB() acts as a VALID_MOB_RNUM()-like function.
   */

  /* HAS_SPELL_ROUTINE(spl, flag) is added with spell_parser.c */

  /* room utils ************************************************************/

  public static SectorType SECT(int room) {
    return VALID_ROOM_RNUM(room) ? game.world[room].getSectorType() : SectorType.INSIDE;
  }

  public static boolean IS_DARK(int room) {
    return roomIsDark(room);
  }

  public static boolean IS_LIGHT(int room) {
    return !IS_DARK(room);
  }

  public static boolean VALID_ROOM_RNUM(int rnum) {
    return rnum != NOWHERE && rnum <= game.topOfWorld;
  }

  public static int GET_ROOM_VNUM(int rnum) {
    return VALID_ROOM_RNUM(rnum) ? game.world[rnum].getNumber() : NOWHERE;
  }

  public static Special GET_ROOM_SPEC(int room) {
    return VALID_ROOM_RNUM(room) ? game.world[room].getFunc() : null;
  }

  /* utils.c: room_is_dark() */
  public static boolean roomIsDark(int room) {
    if (!VALID_ROOM_RNUM(room)) {
      log("room_is_dark: Invalid room rnum %d. (0-%d)", room, game.topOfWorld);
      return false;
    }

    if (game.world[room].getLight() != 0) {
      return false;
    }

    if (game.world[room].isFlagged(RoomFlag.DARK)) {
      return true;
    }

    if (SECT(room) == SectorType.INSIDE || SECT(room) == SectorType.CITY) {
      return false;
    }

    if (game.weatherInfo.getSunlight() == Sunlight.SET
        || game.weatherInfo.getSunlight() == Sunlight.DARK) {
      return true;
    }

    return false;
  }

  /* char utils ************************************************************/

  /*
   * I wonder if this definition of GET_REAL_LEVEL should be the definition
   * of GET_LEVEL?  JE
   */

  /*
   * SPELL_IDENTIFY (201) is one past the end of skills[MAX_SKILLS + 1]: in C the access lands on
   * the next member of the struct, the PADDING0 byte (do_skillset can reach it), so mirror that.
   */

  /* These three deprecated. */
  /* New, preferred macro. */

  /* descriptor-based utils ************************************************/

  /* Hrm, not many.  We should make more. -gg 3/4/99 */

  /* object utils **********************************************************/

  /*
   * Check for NOWHERE or the top array index?
   * If using unsigned types, the top array index will catch everything.
   * If using signed types, NOTHING will catch the majority of bad accesses.
   */

  /* compound utilities and other macros **********************************/

  /*
   * Used to compute CircleMUD version. To see if the code running is newer
   * than 3.0pl13, you would use: if (_CIRCLEMUD > CIRCLEMUD_VERSION(3,0,13))
   */
  public static int CIRCLEMUD_VERSION(int major, int minor, int patchlevel) {
    return (major << 16) + (minor << 8) + patchlevel;
  }

  /* Various macros building up to CAN_SEE */

  /* Can subject see character "obj"? */

  /* End of CAN_SEE */

  /* Is anyone carrying this object and if so, are they visible? */

  /* OS compatibility ******************************************************/

  /*
   * CRYPT(a,b): crypt(3).  The JDK has none, so UnixCrypt supplies a DES-based
   * implementation that is byte-identical to libcrypt.
   * (CircleMUD uses plain strings when built with NOCRYPT.)
   */
  public static String CRYPT(String a, String b) {
    return UnixCrypt.crypt(a, b);
  }
}
