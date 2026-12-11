// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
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

import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.Direction;
import com.dukemud.type.ItemType;
import com.dukemud.type.Position;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sex;
import com.dukemud.type.WearPosition;

import java.io.PrintStream;
import java.time.ZonedDateTime;

import static com.dukemud.Structs.*;

/**
 * Port of CircleMUD 3.1 utils.h (macros and constants) and the parts of
 * utils.c that the macros need.  The rest of utils.c is added to this class
 * when it is ported.
 *
 * Macro conventions:
 *   - A C macro that is only read becomes a static method with the same name.
 *   - A C macro that is also assigned to (GET_LEVEL(ch) = 5, GET_HIT(ch) -= x,
 *     SET_BIT(PLR_FLAGS(ch), f)) becomes a getter  FOO(ch)  plus a setter
 *     overload  FOO(ch, value):   GET_LEVEL(ch, 5);  GET_HIT(ch, GET_HIT(ch) - x);
 *     PLR_FLAGS(ch, SET_BIT(PLR_FLAGS(ch), f));
 *   - Macros used as conditions return boolean.
 */
public final class Utils {
	private Utils() {}

/* external declarations and prototypes **********************************/

	public static PrintStream logfile = System.err;

	public static final int READ_SIZE = 256;

	/* #define log basic_mud_log */
	public static void log(String format, Object... args) {
		basicMudLog(format, args);
	}

	/* utils.c: basic_mud_vlog() / basic_mud_log() */
	public static void basicMudVlog(String format, Object... args) {
		if (logfile == null) {
			System.out.println("SYSERR: Using log() before stream was initialized!");
			return;
		}
		if (format == null)
			format = "SYSERR: log() received a NULL format.";

		ZonedDateTime now = ZonedDateTime.now();
		/* asctime() is "Wed Dec  9 21:55:12 2026"; the C code prints chars 4..18 of it. */
		String timeS = String.format(java.util.Locale.US, "%s %2d %02d:%02d:%02d",
				now.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
				now.getDayOfMonth(), now.getHour(), now.getMinute(), now.getSecond());

		logfile.print(Printf.format("%-15.15s :: ", timeS));
		logfile.print(Printf.format(format, args));
		logfile.print('\n');
		logfile.flush();
	}

	/* So mudlog() can use the same function. */
	public static void basicMudLog(String format, Object... args) {
		basicMudVlog(format, args);
	}

	/* C: time(0) / time(NULL).  Seconds since the epoch. */
	/* asctime(localtime(&t)): "Www Mmm dd hh:mm:ss yyyy\n" (day of month space padded) */
	public static String asctime(long t) {
		java.time.ZonedDateTime z = java.time.Instant.ofEpochSecond(t).atZone(java.time.ZoneId.systemDefault());
		return String.format(java.util.Locale.US, "%s %s %2d %02d:%02d:%02d %d\n",
				z.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
				z.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US),
				z.getDayOfMonth(), z.getHour(), z.getMinute(), z.getSecond(), z.getYear());
	}

	public static long time(long ignored) { return System.currentTimeMillis() / 1000; }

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
			log("SYSERR: rand_number() should be called with lowest, then highest. (%d, %d), not (%d, %d).", from, to, to, from);
		}

		/*
		 * This should always be of the form:
		 *
		 *	((float)(to - from + 1) * rand() / (float)(RAND_MAX + from) + from);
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

		if (size <= 0 || num <= 0)
			return 0;

		while (num-- > 0)
			sum += randNumber(1, size);

		return sum;
	}

	/* Be wary of sign issues with this. */
	public static int MIN(int a, int b) { return a < b ? a : b; }

	/* Be wary of sign issues with this. */
	public static int MAX(int a, int b) { return a > b ? a : b; }

	/*
	 * C: char *CAP(char *txt) upper-cases the first character IN PLACE and returns txt.
	 * Java strings are immutable: use the return value (CAP(buf) as a statement has no effect).
	 */
	public static String CAP(String txt) {
		if (txt.isEmpty()) return txt;
		return UPPER(txt.charAt(0)) + txt.substring(1);
	}

	/*
	 * strlcpy(): in C, copies up to totalsize-1 chars into dest and returns strlen(source).
	 * Java: the (truncated) copy is what the caller would find in dest.
	 */
	public static String strlcpyCopy(String source, int totalsize) {
		return source.length() > totalsize - 1 ? source.substring(0, Math.max(0, totalsize - 1)) : source;
	}

	/* Strips \r\n from end of string. */
	public static String pruneCrlf(String txt) {
		int i = txt.length();
		while (i > 0 && (txt.charAt(i - 1) == '\n' || txt.charAt(i - 1) == '\r'))
			i--;
		return txt.substring(0, i);
	}

	/* char at index i of a C string, 0 at or past the terminator */
	private static char cat(String s, int i) { return i < s.length() ? s.charAt(i) : 0; }

	/*
	 * str_cmp: a case-insensitive version of strcmp().
	 * Returns: 0 if equal, > 0 if arg1 > arg2, or < 0 if arg1 < arg2.
	 *
	 * Scan until strings are found different or we reach the end of both.
	 */
	public static int strCmp(String arg1, String arg2) {
		int chk, i;

		if (arg1 == null || arg2 == null) {
			log("SYSERR: str_cmp() passed a NULL pointer, %p or %p.", arg1, arg2);
			return 0;
		}

		for (i = 0; cat(arg1, i) != 0 || cat(arg2, i) != 0; i++)
			if ((chk = LOWER(cat(arg1, i)) - LOWER(cat(arg2, i))) != 0)
				return chk;	/* not equal */

		return 0;
	}

	/*
	 * strn_cmp: a case-insensitive version of strncmp().
	 * Returns: 0 if equal, > 0 if arg1 > arg2, or < 0 if arg1 < arg2.
	 *
	 * Scan until strings are found different, the end of both, or n is reached.
	 */
	public static int strnCmp(String arg1, String arg2, int n) {
		int chk, i;

		if (arg1 == null || arg2 == null) {
			log("SYSERR: strn_cmp() passed a NULL pointer, %p or %p.", arg1, arg2);
			return 0;
		}

		for (i = 0; (cat(arg1, i) != 0 || cat(arg2, i) != 0) && (n > 0); i++, n--)
			if ((chk = LOWER(cat(arg1, i)) - LOWER(cat(arg2, i))) != 0)
				return chk;	/* not equal */

		return 0;
	}

	/* log a death trap hit */
	public static void logDeathTrap(CharData ch) {
		mudlog(BRF, LVL_IMMORT, TRUE, "%s hit death trap #%d (%s)", GET_NAME(ch), GET_ROOM_VNUM(IN_ROOM(ch)), Db.world[IN_ROOM(ch)].name);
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
	public static void mudlog(int type, int level, int file, String str, Object... args) {
		String buf;
		DescriptorData i;

		if (str == null)
			return;	/* eh, oh well. */

		if (file != 0)
			basicMudVlog(str, args);

		if (level < 0)
			return;

		String msg = Printf.format(str, args);
		if (msg.length() > MAX_STRING_LENGTH - 6 - 1)	/* vsnprintf(buf + 2, sizeof(buf) - 6, ...) */
			msg = msg.substring(0, MAX_STRING_LENGTH - 6 - 1);
		buf = "[ " + msg + " ]\r\n";

		for (i = Db.descriptorList; i != null; i = i.next) {
			if (STATE(i) != ConnectionState.PLAYING || IS_NPC(i.character)) /* switch */
				continue;
			if (GET_LEVEL(i.character) < level)
				continue;
			if (PLR_FLAGGED(i.character, PLR_WRITING))
				continue;
			if (type > (PRF_FLAGGED(i.character, PRF_LOG1) ? 1 : 0) + (PRF_FLAGGED(i.character, PRF_LOG2) ? 2 : 0))
				continue;

			Comm.sendToChar(i.character, "%s%s%s", Screen.CCGRN(i.character, Screen.cNRM), buf, Screen.CCNRM(i.character, Screen.cNRM));
		}
	}

	/* <ctype.h> in the C locale */
	public static boolean isspace(int c) { return c == ' ' || (c >= 9 && c <= 13); }
	public static boolean isdigit(int c) { return c >= '0' && c <= '9'; }
	public static boolean islower(int c) { return c >= 'a' && c <= 'z'; }
	public static boolean isupper(int c) { return c >= 'A' && c <= 'Z'; }
	public static boolean isalpha(int c) { return islower(c) || isupper(c); }
	public static boolean isalnum(int c) { return isalpha(c) || isdigit(c); }
	public static char tolower(int c) { return LOWER((char) c); }
	public static char toupper(int c) { return UPPER((char) c); }

	/* C exit(): the MUD never returns from these. */
	public static void exit(int status) { logfile.flush(); System.exit(status); }

	/* char of a C string at index i, treating the end as the NUL terminator */
	private static char first(String s) { return s.isEmpty() ? 0 : s.charAt(0); }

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
				int room = reslen - len - 1;	/* snprintf leaves room for the NUL */
				result.append(nlen > room ? full.substring(0, Math.max(0, room)) : full);
				if (len + nlen >= reslen || nlen < 0)
					break;
				len += nlen;
			}

			if (first(names[(int) nr]) != '\n')
				nr++;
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
		TimeInfoData now = new TimeInfoData();	/* C: static, returned by pointer */

		secs = t2 - t1;

		now.hours = (int) ((secs / SECS_PER_REAL_HOUR) % 24);	/* 0..23 hours */
		secs -= SECS_PER_REAL_HOUR * now.hours;

		now.day = (int) (secs / SECS_PER_REAL_DAY);	/* 0..34 days  */
		/* secs -= SECS_PER_REAL_DAY * now.day; - Not used. */

		now.month = -1;
		now.year = -1;

		return now;
	}

	/* Calculate the MUD time passed over the last t2-t1 centuries (secs) */
	public static TimeInfoData mudTimePassed(long t2, long t1) {
		long secs;
		TimeInfoData now = new TimeInfoData();	/* C: static, returned by pointer */

		secs = t2 - t1;

		now.hours = (int) ((secs / SECS_PER_MUD_HOUR) % 24);	/* 0..23 hours */
		secs -= SECS_PER_MUD_HOUR * now.hours;

		now.day = (int) ((secs / SECS_PER_MUD_DAY) % 35);	/* 0..34 days  */
		secs -= SECS_PER_MUD_DAY * now.day;

		now.month = (int) ((secs / SECS_PER_MUD_MONTH) % 17);	/* 0..16 months */
		secs -= SECS_PER_MUD_MONTH * now.month;

		now.year = (int) (secs / SECS_PER_MUD_YEAR);	/* 0..XX? years */

		return now;
	}

	public static long mudTimeToSecs(TimeInfoData now) {
		long when = 0;

		when += (long) now.year  * SECS_PER_MUD_YEAR;
		when += (long) now.month * SECS_PER_MUD_MONTH;
		when += (long) now.day   * SECS_PER_MUD_DAY;
		when += (long) now.hours * SECS_PER_MUD_HOUR;

		return time(0) - when;
	}

	public static TimeInfoData age(CharData ch) {
		TimeInfoData playerAge = mudTimePassed(time(0), ch.player.time.birth);

		playerAge.year += 17;	/* All players start at 17 */

		return playerAge;
	}

	/* Check if making CH follow VICTIM will create an illegal */
	/* Follow "Loop/circle"                                    */
	public static boolean circleFollow(CharData ch, CharData victim) {
		CharData k;

		for (k = victim; k != null; k = k.master) {
			if (k == ch)
				return true;
		}

		return false;
	}

	/* Called when stop following persons, or stopping charm */
	/* This will NOT do if a character quits/dies!!          */
	public static void stopFollower(CharData ch) {
		FollowType j, k;

		if (ch.master == null) {
			coreDump();
			return;
		}

		if (AFF_FLAGGED(ch, AFF_CHARM)) {
			Comm.act("You realize that $N is a jerk!", FALSE, ch, null, ch.master, Comm.TO_CHAR);
			Comm.act("$n realizes that $N is a jerk!", FALSE, ch, null, ch.master, Comm.TO_NOTVICT);
			Comm.act("$n hates your guts!", FALSE, ch, null, ch.master, Comm.TO_VICT);
			if (Handler.affectedBySpell(ch, Spells.SPELL_CHARM))
				Handler.affectFromChar(ch, Spells.SPELL_CHARM);
		} else {
			Comm.act("You stop following $N.", FALSE, ch, null, ch.master, Comm.TO_CHAR);
			Comm.act("$n stops following $N.", TRUE, ch, null, ch.master, Comm.TO_NOTVICT);
			Comm.act("$n stops following you.", TRUE, ch, null, ch.master, Comm.TO_VICT);
		}

		if (ch.master.followers.follower == ch) {	/* Head of follower-list? */
			k = ch.master.followers;
			ch.master.followers = k.next;
			/* free(k); */
		} else {			/* locate follower who is not head of list */
			for (k = ch.master.followers; k.next.follower != ch; k = k.next);

			j = k.next;
			k.next = j.next;
			/* free(j); */
		}

		ch.master = null;
		AFF_FLAGS(ch, REMOVE_BIT(AFF_FLAGS(ch), AFF_CHARM | AFF_GROUP));
	}

	public static int numFollowersCharmed(CharData ch) {
		FollowType lackey;
		int total = 0;

		for (lackey = ch.followers; lackey != null; lackey = lackey.next)
			if (AFF_FLAGGED(lackey.follower, AFF_CHARM) && lackey.follower.master == ch)
				total++;

		return total;
	}

	/* Called when a character that follows/is followed dies */
	public static void dieFollower(CharData ch) {
		FollowType j, k;

		if (ch.master != null)
			stopFollower(ch);

		for (k = ch.followers; k != null; k = j) {
			j = k.next;
			stopFollower(k.follower);
		}
	}

	/* Do NOT call this before having checked if a circle of followers */
	/* will arise. CH will follow leader                               */
	public static void addFollower(CharData ch, CharData leader) {
		FollowType k;

		if (ch.master != null) {
			coreDump();
			return;
		}

		ch.master = leader;

		k = new FollowType();

		k.follower = ch;
		k.next = leader.followers;
		leader.followers = k;

		Comm.act("You now follow $N.", FALSE, ch, null, leader, Comm.TO_CHAR);
		if (CAN_SEE(leader, ch))
			Comm.act("$n starts following you.", TRUE, ch, null, leader, Comm.TO_VICT);
		Comm.act("$n starts to follow $N.", TRUE, ch, null, leader, Comm.TO_NOTVICT);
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
			if ((temp = fl.fgets(READ_SIZE)) == null)
				return 0;
			lines++;
		} while (temp.charAt(0) == '*' || temp.charAt(0) == '\n' || temp.charAt(0) == '\r');

		/* Last line of file doesn't always have a \n, but it should. */
		sl = temp.length();
		while (sl > 0 && (temp.charAt(sl - 1) == '\n' || temp.charAt(sl - 1) == '\r'))
			sl--;

		buf.setLength(0);
		buf.append(temp, 0, sl);
		return lines;
	}

	public static int getFilename(StringBuilder filename, int fbufsize, int mode, String origName) {
		String prefix, middle, suffix;
		String name;

		if (origName == null || origName.isEmpty() || filename == null) {
			log("SYSERR: NULL pointer or empty string passed to get_filename(), %p or %p.",
					origName, filename);
			return 0;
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
			return 0;
		}

		StringBuilder nm = new StringBuilder();
		for (int p = 0; p < origName.length(); p++)
			nm.append(LOWER(origName.charAt(p)));
		name = nm.toString();

		switch (LOWER(name.charAt(0))) {
		case 'a':  case 'b':  case 'c':  case 'd':  case 'e':
			middle = "A-E";
			break;
		case 'f':  case 'g':  case 'h':  case 'i':  case 'j':
			middle = "F-J";
			break;
		case 'k':  case 'l':  case 'm':  case 'n':  case 'o':
			middle = "K-O";
			break;
		case 'p':  case 'q':  case 'r':  case 's':  case 't':
			middle = "P-T";
			break;
		case 'u':  case 'v':  case 'w':  case 'x':  case 'y':  case 'z':
			middle = "U-Z";
			break;
		default:
			middle = "ZZZ";
			break;
		}

		filename.setLength(0);
		filename.append(strlcpyCopy(Printf.format("%s%s" + Db.SLASH + "%s.%s", prefix, middle, name, suffix), fbufsize));
		return 1;
	}

	public static int numPcInRoom(RoomData room) {
		int i = 0;
		CharData ch;

		for (ch = room.people; ch != null; ch = ch.nextInRoom)
			if (!IS_NPC(ch))
				i++;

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
	public static final int OFF	= 0;
	public static final int BRF	= 1;
	public static final int NRM	= 2;
	public static final int CMP	= 3;

/* get_filename() */
	public static final int CRASH_FILE	= 0;
	public static final int ETEXT_FILE	= 1;
	public static final int ALIAS_FILE	= 2;

/* breadth-first searching */
	public static final int BFS_ERROR		= (-1);
	public static final int BFS_ALREADY_THERE	= (-2);
	public static final int BFS_NO_PATH		= (-3);

/*
 * XXX: These constants should be configurable. See act.informative.c
 *	and utils.c for other places to change.
 */
/* mud-life time */
	public static final int SECS_PER_MUD_HOUR	= 75;
	public static final int SECS_PER_MUD_DAY	= (24*SECS_PER_MUD_HOUR);
	public static final int SECS_PER_MUD_MONTH	= (35*SECS_PER_MUD_DAY);
	public static final int SECS_PER_MUD_YEAR	= (17*SECS_PER_MUD_MONTH);

/* real-life time (remember Real Life?) */
	public static final int SECS_PER_REAL_MIN	= 60;
	public static final int SECS_PER_REAL_HOUR	= (60*SECS_PER_REAL_MIN);
	public static final int SECS_PER_REAL_DAY	= (24*SECS_PER_REAL_HOUR);
	public static final int SECS_PER_REAL_YEAR	= (365*SECS_PER_REAL_DAY);

/* string utils **********************************************************/

	public static String YESNO(boolean a) { return a ? "YES" : "NO"; }
	public static String YESNO(long a) { return a != 0 ? "YES" : "NO"; }
	public static String ONOFF(boolean a) { return a ? "ON" : "OFF"; }
	public static String ONOFF(long a) { return a != 0 ? "ON" : "OFF"; }

	public static char LOWER(char c) { return (c >= 'A' && c <= 'Z') ? (char) (c + ('a' - 'A')) : c; }
	public static char UPPER(char c) { return (c >= 'a' && c <= 'z') ? (char) (c + ('A' - 'a')) : c; }

	public static boolean ISNEWL(char ch) { return ch == '\n' || ch == '\r'; }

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

	public static boolean IS_SET(long flag, long bit) { return (flag & bit) != 0; }
	public static int SET_BIT(int var, int bit) { return var | bit; }
	public static long SET_BIT(long var, long bit) { return var | bit; }
	public static int REMOVE_BIT(int var, int bit) { return var & ~bit; }
	public static long REMOVE_BIT(long var, long bit) { return var & ~bit; }
	public static int TOGGLE_BIT(int var, int bit) { return var ^ bit; }
	public static long TOGGLE_BIT(long var, long bit) { return var ^ bit; }

/*
 * Accessing player specific data structures on a mobile is a very bad thing
 * to do.  Consider that changing these variables for a single mob will change
 * it for every other single mob in the game.  If we didn't specifically check
 * for it, 'wimpy' would be an extremely bad thing for a mob to do, as an
 * example.  If you really couldn't care less, change CHECK_PLAYER_SPECIAL.
 */
	/* CHECK_PLAYER_SPECIAL(ch, var): logs (with the caller's file:line) if ch is a mob. */
	private static PlayerSpecialData CHECK_PLAYER_SPECIAL(CharData ch, String var) {
		if (ch.playerSpecials == Db.dummyMob) {
			StackTraceElement e = new Throwable().getStackTrace()[2];
			log("SYSERR: Mob using '" + var + "' at " + e.getFileName() + ":" + e.getLineNumber() + ".");
		}
		return ch.playerSpecials;
	}

	public static long MOB_FLAGS(CharData ch) { return ch.charSpecials.saved.act; }
	public static void MOB_FLAGS(CharData ch, long value) { ch.charSpecials.saved.act = value; }
	public static long PLR_FLAGS(CharData ch) { return ch.charSpecials.saved.act; }
	public static void PLR_FLAGS(CharData ch, long value) { ch.charSpecials.saved.act = value; }
	public static long PRF_FLAGS(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "ch.player_specials.saved.pref").saved.pref; }
	public static void PRF_FLAGS(CharData ch, long value) { CHECK_PLAYER_SPECIAL(ch, "ch.player_specials.saved.pref").saved.pref = value; }
	public static long AFF_FLAGS(CharData ch) { return ch.charSpecials.saved.affectedBy; }
	public static void AFF_FLAGS(CharData ch, long value) { ch.charSpecials.saved.affectedBy = value; }
	public static int ROOM_FLAGS(int loc) { return Db.world[loc].roomFlags; }
	public static void ROOM_FLAGS(int loc, int value) { Db.world[loc].roomFlags = value; }
	/* SPELL_ROUTINES(spl) -- (spell_info[spl].routines) is added with spell_parser.c */

/*
 * See http://www.circlemud.org/~greerga/todo/todo.009 to eliminate MOB_ISNPC.
 * IS_MOB() acts as a VALID_MOB_RNUM()-like function.
 */
	public static boolean IS_NPC(CharData ch) { return IS_SET(MOB_FLAGS(ch), MOB_ISNPC); }
	public static boolean IS_MOB(CharData ch) {
		return IS_NPC(ch) && GET_MOB_RNUM(ch) <= Db.topOfMobt && GET_MOB_RNUM(ch) != NOBODY;
	}

	public static boolean MOB_FLAGGED(CharData ch, long flag) { return IS_NPC(ch) && IS_SET(MOB_FLAGS(ch), flag); }
	public static boolean PLR_FLAGGED(CharData ch, long flag) { return !IS_NPC(ch) && IS_SET(PLR_FLAGS(ch), flag); }
	public static boolean AFF_FLAGGED(CharData ch, long flag) { return IS_SET(AFF_FLAGS(ch), flag); }
	public static boolean PRF_FLAGGED(CharData ch, long flag) { return IS_SET(PRF_FLAGS(ch), flag); }
	public static boolean ROOM_FLAGGED(int loc, long flag) { return IS_SET(ROOM_FLAGS(loc), flag); }
	public static boolean EXIT_FLAGGED(RoomDirectionData exit, long flag) { return IS_SET(exit.exitInfo, flag); }
	public static boolean OBJAFF_FLAGGED(ObjData obj, long flag) { return IS_SET(GET_OBJ_AFFECT(obj), flag); }
	public static boolean OBJVAL_FLAGGED(ObjData obj, long flag) { return IS_SET(GET_OBJ_VAL(obj, 1), flag); }
	public static boolean OBJWEAR_FLAGGED(ObjData obj, long flag) { return IS_SET(GET_OBJ_WEAR(obj), flag); }
	public static boolean OBJ_FLAGGED(ObjData obj, long flag) { return IS_SET(GET_OBJ_EXTRA(obj), flag); }
	/* HAS_SPELL_ROUTINE(spl, flag) is added with spell_parser.c */

	/* IS_AFFECTED for backwards compatibility */
	public static boolean IS_AFFECTED(CharData ch, long skill) { return AFF_FLAGGED(ch, skill); }

	/* PLR_TOG_CHK/PRF_TOG_CHK: toggle the flag and return (new flags & flag) */
	public static long PLR_TOG_CHK(CharData ch, long flag) {
		PLR_FLAGS(ch, TOGGLE_BIT(PLR_FLAGS(ch), flag));
		return PLR_FLAGS(ch) & flag;
	}
	public static long PRF_TOG_CHK(CharData ch, long flag) {
		PRF_FLAGS(ch, TOGGLE_BIT(PRF_FLAGS(ch), flag));
		return PRF_FLAGS(ch) & flag;
	}

/* room utils ************************************************************/

	public static SectorType SECT(int room) { return VALID_ROOM_RNUM(room) ? Db.world[room].sectorType : SectorType.INSIDE; }

	public static boolean IS_DARK(int room) { return roomIsDark(room); }
	public static boolean IS_LIGHT(int room) { return !IS_DARK(room); }

	public static boolean VALID_ROOM_RNUM(int rnum) { return rnum != NOWHERE && rnum <= Db.topOfWorld; }
	public static int GET_ROOM_VNUM(int rnum) { return VALID_ROOM_RNUM(rnum) ? Db.world[rnum].number : NOWHERE; }
	public static Special GET_ROOM_SPEC(int room) { return VALID_ROOM_RNUM(room) ? Db.world[room].func : null; }

	/* utils.c: room_is_dark() */
	public static boolean roomIsDark(int room) {
		if (!VALID_ROOM_RNUM(room)) {
			log("room_is_dark: Invalid room rnum %d. (0-%d)", room, Db.topOfWorld);
			return false;
		}

		if (Db.world[room].light != 0)
			return false;

		if (ROOM_FLAGGED(room, ROOM_DARK))
			return true;

		if (SECT(room) == SectorType.INSIDE || SECT(room) == SectorType.CITY)
			return false;

		if (Db.weatherInfo.sunlight == SUN_SET || Db.weatherInfo.sunlight == SUN_DARK)
			return true;

		return false;
	}

/* char utils ************************************************************/

	public static int IN_ROOM(CharData ch) { return ch.inRoom; }
	public static void IN_ROOM(CharData ch, int value) { ch.inRoom = value; }
	public static int GET_WAS_IN(CharData ch) { return ch.wasInRoom; }
	public static void GET_WAS_IN(CharData ch, int value) { ch.wasInRoom = value; }
	public static int GET_AGE(CharData ch) { return age(ch).year; }

	public static String GET_PC_NAME(CharData ch) { return ch.player.name; }
	public static void GET_PC_NAME(CharData ch, String value) { ch.player.name = value; }
	public static String GET_NAME(CharData ch) { return IS_NPC(ch) ? ch.player.shortDescr : GET_PC_NAME(ch); }
	public static String GET_TITLE(CharData ch) { return ch.player.title; }
	public static void GET_TITLE(CharData ch, String value) { ch.player.title = value; }
	public static int GET_LEVEL(CharData ch) { return ch.player.level; }
	public static void GET_LEVEL(CharData ch, int value) { ch.player.level = value; }
	public static String GET_PASSWD(CharData ch) { return ch.player.passwd; }
	public static void GET_PASSWD(CharData ch, String value) { ch.player.passwd = value; }
	public static int GET_PFILEPOS(CharData ch) { return ch.pfilepos; }
	public static void GET_PFILEPOS(CharData ch, int value) { ch.pfilepos = value; }

/*
 * I wonder if this definition of GET_REAL_LEVEL should be the definition
 * of GET_LEVEL?  JE
 */
	public static int GET_REAL_LEVEL(CharData ch) {
		return (ch.desc != null && ch.desc.original != null) ? GET_LEVEL(ch.desc.original) : GET_LEVEL(ch);
	}

	public static CharClass GET_CLASS(CharData ch) { return ch.player.chclass; }
	public static void GET_CLASS(CharData ch, CharClass value) { ch.player.chclass = value; }
	public static int GET_HOME(CharData ch) { return ch.player.hometown; }
	public static void GET_HOME(CharData ch, int value) { ch.player.hometown = value; }
	public static int GET_HEIGHT(CharData ch) { return ch.player.height; }
	public static void GET_HEIGHT(CharData ch, int value) { ch.player.height = value; }
	public static int GET_WEIGHT(CharData ch) { return ch.player.weight; }
	public static void GET_WEIGHT(CharData ch, int value) { ch.player.weight = value; }
	public static Sex GET_SEX(CharData ch) { return ch.player.sex; }
	public static void GET_SEX(CharData ch, Sex value) { ch.player.sex = value; }

	public static int GET_STR(CharData ch) { return ch.affAbils.str; }
	public static void GET_STR(CharData ch, int value) { ch.affAbils.str = value; }
	public static int GET_ADD(CharData ch) { return ch.affAbils.strAdd; }
	public static void GET_ADD(CharData ch, int value) { ch.affAbils.strAdd = value; }
	public static int GET_DEX(CharData ch) { return ch.affAbils.dex; }
	public static void GET_DEX(CharData ch, int value) { ch.affAbils.dex = value; }
	public static int GET_INT(CharData ch) { return ch.affAbils.intel; }
	public static void GET_INT(CharData ch, int value) { ch.affAbils.intel = value; }
	public static int GET_WIS(CharData ch) { return ch.affAbils.wis; }
	public static void GET_WIS(CharData ch, int value) { ch.affAbils.wis = value; }
	public static int GET_CON(CharData ch) { return ch.affAbils.con; }
	public static void GET_CON(CharData ch, int value) { ch.affAbils.con = value; }
	public static int GET_CHA(CharData ch) { return ch.affAbils.cha; }
	public static void GET_CHA(CharData ch, int value) { ch.affAbils.cha = value; }

	public static int GET_EXP(CharData ch) { return ch.points.exp; }
	public static void GET_EXP(CharData ch, int value) { ch.points.exp = value; }
	public static int GET_AC(CharData ch) { return ch.points.armor; }
	public static void GET_AC(CharData ch, int value) { ch.points.armor = value; }
	public static int GET_HIT(CharData ch) { return ch.points.hit; }
	public static void GET_HIT(CharData ch, int value) { ch.points.hit = value; }
	public static int GET_MAX_HIT(CharData ch) { return ch.points.maxHit; }
	public static void GET_MAX_HIT(CharData ch, int value) { ch.points.maxHit = value; }
	public static int GET_MOVE(CharData ch) { return ch.points.move; }
	public static void GET_MOVE(CharData ch, int value) { ch.points.move = value; }
	public static int GET_MAX_MOVE(CharData ch) { return ch.points.maxMove; }
	public static void GET_MAX_MOVE(CharData ch, int value) { ch.points.maxMove = value; }
	public static int GET_MANA(CharData ch) { return ch.points.mana; }
	public static void GET_MANA(CharData ch, int value) { ch.points.mana = value; }
	public static int GET_MAX_MANA(CharData ch) { return ch.points.maxMana; }
	public static void GET_MAX_MANA(CharData ch, int value) { ch.points.maxMana = value; }
	public static int GET_GOLD(CharData ch) { return ch.points.gold; }
	public static void GET_GOLD(CharData ch, int value) { ch.points.gold = value; }
	public static int GET_BANK_GOLD(CharData ch) { return ch.points.bankGold; }
	public static void GET_BANK_GOLD(CharData ch, int value) { ch.points.bankGold = value; }
	public static int GET_HITROLL(CharData ch) { return ch.points.hitroll; }
	public static void GET_HITROLL(CharData ch, int value) { ch.points.hitroll = value; }
	public static int GET_DAMROLL(CharData ch) { return ch.points.damroll; }
	public static void GET_DAMROLL(CharData ch, int value) { ch.points.damroll = value; }

	public static Position GET_POS(CharData ch) { return ch.charSpecials.position; }
	public static void GET_POS(CharData ch, Position value) { ch.charSpecials.position = value; }
	public static long GET_IDNUM(CharData ch) { return ch.charSpecials.saved.idnum; }
	public static void GET_IDNUM(CharData ch, long value) { ch.charSpecials.saved.idnum = value; }
	public static int IS_CARRYING_W(CharData ch) { return ch.charSpecials.carryWeight; }
	public static void IS_CARRYING_W(CharData ch, int value) { ch.charSpecials.carryWeight = value; }
	public static int IS_CARRYING_N(CharData ch) { return ch.charSpecials.carryItems; }
	public static void IS_CARRYING_N(CharData ch, int value) { ch.charSpecials.carryItems = value; }
	public static CharData FIGHTING(CharData ch) { return ch.charSpecials.fighting; }
	public static void FIGHTING(CharData ch, CharData value) { ch.charSpecials.fighting = value; }
	public static CharData HUNTING(CharData ch) { return ch.charSpecials.hunting; }
	public static void HUNTING(CharData ch, CharData value) { ch.charSpecials.hunting = value; }
	public static int GET_SAVE(CharData ch, int i) { return ch.charSpecials.saved.applySavingThrow[i]; }
	public static void GET_SAVE(CharData ch, int i, int value) { ch.charSpecials.saved.applySavingThrow[i] = value; }
	public static int GET_ALIGNMENT(CharData ch) { return ch.charSpecials.saved.alignment; }
	public static void GET_ALIGNMENT(CharData ch, int value) { ch.charSpecials.saved.alignment = value; }

	public static int GET_COND(CharData ch, int i) { return CHECK_PLAYER_SPECIAL(ch, "saved.conditions[i]").saved.conditions[i]; }
	public static void GET_COND(CharData ch, int i, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.conditions[i]").saved.conditions[i] = value; }
	public static int GET_LOADROOM(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.load_room").saved.loadRoom; }
	public static void GET_LOADROOM(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.load_room").saved.loadRoom = value; }
	public static int GET_PRACTICES(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.spells_to_learn").saved.spellsToLearn; }
	public static void GET_PRACTICES(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.spells_to_learn").saved.spellsToLearn = value; }
	public static int GET_INVIS_LEV(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.invis_level").saved.invisLevel; }
	public static void GET_INVIS_LEV(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.invis_level").saved.invisLevel = value; }
	public static int GET_WIMP_LEV(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.wimp_level").saved.wimpLevel; }
	public static void GET_WIMP_LEV(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.wimp_level").saved.wimpLevel = value; }
	public static int GET_FREEZE_LEV(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.freeze_level").saved.freezeLevel; }
	public static void GET_FREEZE_LEV(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.freeze_level").saved.freezeLevel = value; }
	public static int GET_BAD_PWS(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "saved.bad_pws").saved.badPws; }
	public static void GET_BAD_PWS(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "saved.bad_pws").saved.badPws = value; }
	public static boolean GET_TALK(CharData ch, int i) { return CHECK_PLAYER_SPECIAL(ch, "saved.talks[i]").saved.talks[i]; }
	public static void GET_TALK(CharData ch, int i, boolean value) { CHECK_PLAYER_SPECIAL(ch, "saved.talks[i]").saved.talks[i] = value; }
	public static String POOFIN(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "poofin").poofin; }
	public static void POOFIN(CharData ch, String value) { CHECK_PLAYER_SPECIAL(ch, "poofin").poofin = value; }
	public static String POOFOUT(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "poofout").poofout; }
	public static void POOFOUT(CharData ch, String value) { CHECK_PLAYER_SPECIAL(ch, "poofout").poofout = value; }
	public static Object GET_LAST_OLC_TARG(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "last_olc_targ").lastOlcTarg; }
	public static void GET_LAST_OLC_TARG(CharData ch, Object value) { CHECK_PLAYER_SPECIAL(ch, "last_olc_targ").lastOlcTarg = value; }
	public static int GET_LAST_OLC_MODE(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "last_olc_mode").lastOlcMode; }
	public static void GET_LAST_OLC_MODE(CharData ch, int value) { CHECK_PLAYER_SPECIAL(ch, "last_olc_mode").lastOlcMode = value; }
	public static Interpreter.AliasData GET_ALIASES(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "aliases").aliases; }
	public static void GET_ALIASES(CharData ch, Interpreter.AliasData value) { CHECK_PLAYER_SPECIAL(ch, "aliases").aliases = value; }
	public static long GET_LAST_TELL(CharData ch) { return CHECK_PLAYER_SPECIAL(ch, "last_tell").lastTell; }
	public static void GET_LAST_TELL(CharData ch, long value) { CHECK_PLAYER_SPECIAL(ch, "last_tell").lastTell = value; }

	/*
	 * SPELL_IDENTIFY (201) is one past the end of skills[MAX_SKILLS + 1]: in C the access lands on
	 * the next member of the struct, the PADDING0 byte (do_skillset can reach it), so mirror that.
	 */
	public static int GET_SKILL(CharData ch, int i) {
		PlayerSpecialDataSaved sv = CHECK_PLAYER_SPECIAL(ch, "saved.skills[i]").saved;
		return i == MAX_SKILLS + 1 ? sv.PADDING0 : sv.skills[i];
	}
	public static void GET_SKILL(CharData ch, int i, int value) {
		PlayerSpecialDataSaved sv = CHECK_PLAYER_SPECIAL(ch, "saved.skills[i]").saved;
		if (i == MAX_SKILLS + 1) sv.PADDING0 = value; else sv.skills[i] = value;
	}
	public static void SET_SKILL(CharData ch, int i, int pct) { GET_SKILL(ch, i, pct); }

	public static ObjData GET_EQ(CharData ch, int i) { return ch.equipment[i]; }
	public static ObjData GET_EQ(CharData ch, WearPosition i) { return ch.equipment[i.value()]; }
	public static void GET_EQ(CharData ch, int i, ObjData value) { ch.equipment[i] = value; }
	public static void GET_EQ(CharData ch, WearPosition i, ObjData value) { ch.equipment[i.value()] = value; }

	public static Special GET_MOB_SPEC(CharData ch) { return IS_MOB(ch) ? Db.mobIndex[ch.nr].func : null; }
	public static int GET_MOB_RNUM(CharData mob) { return mob.nr; }
	public static int GET_MOB_VNUM(CharData mob) { return IS_MOB(mob) ? Db.mobIndex[GET_MOB_RNUM(mob)].vnum : NOBODY; }

	public static Position GET_DEFAULT_POS(CharData ch) { return ch.mobSpecials.defaultPos; }
	public static void GET_DEFAULT_POS(CharData ch, Position value) { ch.mobSpecials.defaultPos = value; }
	public static MemoryRec MEMORY(CharData ch) { return ch.mobSpecials.memory; }
	public static void MEMORY(CharData ch, MemoryRec value) { ch.mobSpecials.memory = value; }

	public static int STRENGTH_APPLY_INDEX(CharData ch) {
		return ((GET_ADD(ch) == 0) || (GET_STR(ch) != 18)) ? GET_STR(ch) :
			(GET_ADD(ch) <= 50) ? 26 :
			(GET_ADD(ch) <= 75) ? 27 :
			(GET_ADD(ch) <= 90) ? 28 :
			(GET_ADD(ch) <= 99) ? 29 : 30;
	}

	public static int CAN_CARRY_W(CharData ch) { return Constants.strApp[STRENGTH_APPLY_INDEX(ch)].carryW; }
	public static int CAN_CARRY_N(CharData ch) { return 5 + (GET_DEX(ch) >> 1) + (GET_LEVEL(ch) >> 1); }
	public static boolean AWAKE(CharData ch) { return GET_POS(ch).isAbove(Position.SLEEPING); }
	public static boolean CAN_SEE_IN_DARK(CharData ch) {
		return AFF_FLAGGED(ch, AFF_INFRAVISION) || (!IS_NPC(ch) && PRF_FLAGGED(ch, PRF_HOLYLIGHT));
	}

	public static boolean IS_GOOD(CharData ch) { return GET_ALIGNMENT(ch) >= 350; }
	public static boolean IS_EVIL(CharData ch) { return GET_ALIGNMENT(ch) <= -350; }
	public static boolean IS_NEUTRAL(CharData ch) { return !IS_GOOD(ch) && !IS_EVIL(ch); }

/* These three deprecated. */
	public static void WAIT_STATE(CharData ch, int cycle) { GET_WAIT_STATE(ch, cycle); }
	public static boolean CHECK_WAIT(CharData ch) { return ch.wait > 0; }
	public static int GET_MOB_WAIT(CharData ch) { return GET_WAIT_STATE(ch); }
	public static void GET_MOB_WAIT(CharData ch, int value) { GET_WAIT_STATE(ch, value); }
/* New, preferred macro. */

	public static int GET_WAIT_STATE(CharData ch) { return ch.wait; }
	public static void GET_WAIT_STATE(CharData ch, int value) { ch.wait = value; }

/* descriptor-based utils ************************************************/

/* Hrm, not many.  We should make more. -gg 3/4/99 */

	public static ConnectionState STATE(DescriptorData d) { return d.connected; }
	public static void STATE(DescriptorData d, ConnectionState value) { d.connected = value; }

/* object utils **********************************************************/

/*
 * Check for NOWHERE or the top array index?
 * If using unsigned types, the top array index will catch everything.
 * If using signed types, NOTHING will catch the majority of bad accesses.
 */
	public static boolean VALID_OBJ_RNUM(ObjData obj) { return GET_OBJ_RNUM(obj) <= Db.topOfObjt && GET_OBJ_RNUM(obj) != NOTHING; }

	public static ItemType GET_OBJ_TYPE(ObjData obj) { return obj.objFlags.typeFlag; }
	public static void GET_OBJ_TYPE(ObjData obj, ItemType value) { obj.objFlags.typeFlag = value; }
	public static int GET_OBJ_COST(ObjData obj) { return obj.objFlags.cost; }
	public static void GET_OBJ_COST(ObjData obj, int value) { obj.objFlags.cost = value; }
	public static int GET_OBJ_RENT(ObjData obj) { return obj.objFlags.costPerDay; }
	public static void GET_OBJ_RENT(ObjData obj, int value) { obj.objFlags.costPerDay = value; }
	public static long GET_OBJ_AFFECT(ObjData obj) { return obj.objFlags.bitvector; }
	public static void GET_OBJ_AFFECT(ObjData obj, long value) { obj.objFlags.bitvector = value; }
	public static int GET_OBJ_EXTRA(ObjData obj) { return obj.objFlags.extraFlags; }
	public static void GET_OBJ_EXTRA(ObjData obj, int value) { obj.objFlags.extraFlags = value; }
	public static int GET_OBJ_WEAR(ObjData obj) { return obj.objFlags.wearFlags; }
	public static void GET_OBJ_WEAR(ObjData obj, int value) { obj.objFlags.wearFlags = value; }
	public static int GET_OBJ_VAL(ObjData obj, int val) { return obj.objFlags.value[val]; }
	public static void GET_OBJ_VAL(ObjData obj, int val, int value) { obj.objFlags.value[val] = value; }
	public static int GET_OBJ_WEIGHT(ObjData obj) { return obj.objFlags.weight; }
	public static void GET_OBJ_WEIGHT(ObjData obj, int value) { obj.objFlags.weight = value; }
	public static int GET_OBJ_TIMER(ObjData obj) { return obj.objFlags.timer; }
	public static void GET_OBJ_TIMER(ObjData obj, int value) { obj.objFlags.timer = value; }
	public static int GET_OBJ_RNUM(ObjData obj) { return obj.itemNumber; }
	public static void GET_OBJ_RNUM(ObjData obj, int value) { obj.itemNumber = value; }
	public static int GET_OBJ_VNUM(ObjData obj) { return VALID_OBJ_RNUM(obj) ? Db.objIndex[GET_OBJ_RNUM(obj)].vnum : NOTHING; }
	public static Special GET_OBJ_SPEC(ObjData obj) { return VALID_OBJ_RNUM(obj) ? Db.objIndex[GET_OBJ_RNUM(obj)].func : null; }

	public static boolean IS_CORPSE(ObjData obj) { return GET_OBJ_TYPE(obj) == ItemType.CONTAINER && GET_OBJ_VAL(obj, 3) == 1; }

	public static boolean CAN_WEAR(ObjData obj, long part) { return OBJWEAR_FLAGGED(obj, part); }

/* compound utilities and other macros **********************************/

/*
 * Used to compute CircleMUD version. To see if the code running is newer
 * than 3.0pl13, you would use: if (_CIRCLEMUD > CIRCLEMUD_VERSION(3,0,13))
 */
	public static int CIRCLEMUD_VERSION(int major, int minor, int patchlevel) {
		return (major << 16) + (minor << 8) + patchlevel;
	}

	public static String HSHR(CharData ch) { return GET_SEX(ch).hisHer(); }
	public static String HSSH(CharData ch) { return GET_SEX(ch).heShe(); }
	public static String HMHR(CharData ch) { return GET_SEX(ch).himHer(); }

	private static boolean startsWithVowel(String s) {
		return s.isEmpty() || "aeiouAEIOU".indexOf(s.charAt(0)) >= 0;	/* strchr() matches the NUL too */
	}
	public static String ANA(ObjData obj) { return startsWithVowel(obj.name) ? "An" : "A"; }
	public static String SANA(ObjData obj) { return startsWithVowel(obj.name) ? "an" : "a"; }

/* Various macros building up to CAN_SEE */

	public static boolean LIGHT_OK(CharData sub) {
		return !AFF_FLAGGED(sub, AFF_BLIND) && (IS_LIGHT(IN_ROOM(sub)) || AFF_FLAGGED(sub, AFF_INFRAVISION));
	}

	public static boolean INVIS_OK(CharData sub, CharData obj) {
		return (!AFF_FLAGGED(obj, AFF_INVISIBLE) || AFF_FLAGGED(sub, AFF_DETECT_INVIS)) &&
			(!AFF_FLAGGED(obj, AFF_HIDE) || AFF_FLAGGED(sub, AFF_SENSE_LIFE));
	}

	public static boolean MORT_CAN_SEE(CharData sub, CharData obj) { return LIGHT_OK(sub) && INVIS_OK(sub, obj); }

	public static boolean IMM_CAN_SEE(CharData sub, CharData obj) {
		return MORT_CAN_SEE(sub, obj) || (!IS_NPC(sub) && PRF_FLAGGED(sub, PRF_HOLYLIGHT));
	}

	public static boolean SELF(CharData sub, CharData obj) { return sub == obj; }

	/* Can subject see character "obj"? */
	public static boolean CAN_SEE(CharData sub, CharData obj) {
		return SELF(sub, obj) ||
			((GET_REAL_LEVEL(sub) >= (IS_NPC(obj) ? 0 : GET_INVIS_LEV(obj))) && IMM_CAN_SEE(sub, obj));
	}

/* End of CAN_SEE */

	public static boolean INVIS_OK_OBJ(CharData sub, ObjData obj) {
		return !OBJ_FLAGGED(obj, ITEM_INVISIBLE) || AFF_FLAGGED(sub, AFF_DETECT_INVIS);
	}

	/* Is anyone carrying this object and if so, are they visible? */
	public static boolean CAN_SEE_OBJ_CARRIER(CharData sub, ObjData obj) {
		return (obj.carriedBy == null || CAN_SEE(sub, obj.carriedBy)) &&
			(obj.wornBy == null || CAN_SEE(sub, obj.wornBy));
	}

	public static boolean MORT_CAN_SEE_OBJ(CharData sub, ObjData obj) {
		return LIGHT_OK(sub) && INVIS_OK_OBJ(sub, obj) && CAN_SEE_OBJ_CARRIER(sub, obj);
	}

	public static boolean CAN_SEE_OBJ(CharData sub, ObjData obj) {
		return MORT_CAN_SEE_OBJ(sub, obj) || (!IS_NPC(sub) && PRF_FLAGGED(sub, PRF_HOLYLIGHT));
	}

	public static boolean CAN_CARRY_OBJ(CharData ch, ObjData obj) {
		return ((IS_CARRYING_W(ch) + GET_OBJ_WEIGHT(obj)) <= CAN_CARRY_W(ch)) &&
			((IS_CARRYING_N(ch) + 1) <= CAN_CARRY_N(ch));
	}

	public static boolean CAN_GET_OBJ(CharData ch, ObjData obj) {
		return CAN_WEAR(obj, ITEM_WEAR_TAKE) && CAN_CARRY_OBJ(ch, obj) && CAN_SEE_OBJ(ch, obj);
	}

	public static String PERS(CharData ch, CharData vict) { return CAN_SEE(vict, ch) ? GET_NAME(ch) : "someone"; }

	public static String OBJS(ObjData obj, CharData vict) { return CAN_SEE_OBJ(vict, obj) ? obj.shortDescription : "something"; }

	public static String OBJN(ObjData obj, CharData vict) { return CAN_SEE_OBJ(vict, obj) ? Handler.fname(obj.name) : "something"; }

	public static RoomDirectionData EXIT(CharData ch, Direction door) { return Db.world[IN_ROOM(ch)].exit(door); }

	public static boolean CAN_GO(CharData ch, Direction door) {
		return EXIT(ch, door) != null && (EXIT(ch, door).toRoom != NOWHERE) && !IS_SET(EXIT(ch, door).exitInfo, EX_CLOSED);
	}

	public static String CLASS_ABBR(CharData ch) { return IS_NPC(ch) ? "--" : PlayerClass.classAbbrevs[GET_CLASS(ch).value()]; }

	public static boolean IS_MAGIC_USER(CharData ch) { return !IS_NPC(ch) && (GET_CLASS(ch) == CharClass.MAGIC_USER); }
	public static boolean IS_CLERIC(CharData ch) { return !IS_NPC(ch) && (GET_CLASS(ch) == CharClass.CLERIC); }
	public static boolean IS_THIEF(CharData ch) { return !IS_NPC(ch) && (GET_CLASS(ch) == CharClass.THIEF); }
	public static boolean IS_WARRIOR(CharData ch) { return !IS_NPC(ch) && (GET_CLASS(ch) == CharClass.WARRIOR); }

	public static boolean OUTSIDE(CharData ch) { return !ROOM_FLAGGED(IN_ROOM(ch), ROOM_INDOORS); }

/* OS compatibility ******************************************************/

	/*
	 * C's int-valued TRUE/FALSE are kept for the many functions that take
	 * them as int parameters (act(), etc).  Conditions use Java booleans.
	 */
	public static final int FALSE = 0;
	public static final int TRUE = 1;

	/*
	 * CRYPT(a,b): crypt(3).  The JDK has none, so UnixCrypt supplies a DES-based
	 * implementation that is byte-identical to libcrypt.
	 * (CircleMUD uses plain strings when built with NOCRYPT.)
	 */
	public static String CRYPT(String a, String b) {
		return UnixCrypt.crypt(a, b);
	}
}
