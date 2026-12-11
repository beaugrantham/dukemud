// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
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

import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.Position;
import com.dukemud.type.Sex;

import static com.dukemud.Utils.*;

/**
 * Port of CircleMUD 3.1 interpreter.h / interpreter.c.
 */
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
	 * ACMD(name): void name(struct char_data *ch, char *argument, int cmd, int subcmd).
	 * An ACMD in Java is a static method matching this interface.
	 */
	public interface Acmd {
		void call(Structs.CharData ch, String argument, int cmd, int subcmd);
	}

	/* ACMD(do_move) is declared here in C; its body is in act.movement.c */

	public static class CommandInfo {
		public String command;
		public Position minimumPosition;
		public Acmd commandPointer;
		public int minimumLevel;
		public int subcmd;
		public CommandInfo() {}
		public CommandInfo(String command, Position minimumPosition, Acmd commandPointer, int minimumLevel, int subcmd) {
			this.command = command; this.minimumPosition = minimumPosition;
			this.commandPointer = commandPointer; this.minimumLevel = minimumLevel; this.subcmd = subcmd;
		}
	}

	/* extern const struct command_info cmd_info[]; -- defined by the interpreter.c port */

	public static String CMD_NAME(int cmd) { return cmdInfo[cmd].command; }
	public static boolean CMD_IS(String cmdName, int cmd) { return cmdName.equals(cmdInfo[cmd].command); }
	public static boolean IS_MOVE(int cmdnum) { return cmdInfo[cmdnum].commandPointer == ActMovement.ACMD_do_move; }

	/*
	 * SUBCOMMANDS
	 *   You can define these however you want to, and the definitions of the
	 *   subcommands are independent from function to function.
	 */

	public static final String[] fill = {
		"in",
		"from",
		"with",
		"the",
		"on",
		"at",
		"to",
		"\n"
	};

	public static final String[] reserved = {
		"a",
		"an",
		"self",
		"me",
		"all",
		"room",
		"someone",
		"something",
		"\n"
	};

	/*
	 * String-pointer convention: C functions that return "a pointer into argument"
	 * return the remaining String here; "char *first_arg" outputs are StringBuilders
	 * (cleared, then filled).  skip_spaces(&p) becomes p = skip_spaces(p).
	 */

	private static char at(String s, int i) { return i < s.length() ? s.charAt(i) : 0; }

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
	public static int searchBlock(String arg, String[] list, int exact) {
		int i, l;

		/*  We used to have \r as the first character on certain array items to
		 *  prevent the explicit choice of that point.  It seems a bit silly to
		 *  dump control characters into arrays to prevent that, so we'll just
		 *  check in here to see if the first character of the argument is '!',
		 *  and if so, just blindly return a '-1' for not found. - ae.
		 */
		if (at(arg, 0) == '!')
			return -1;

		/* Make into lower case, and get length of string */
		StringBuilder lc = new StringBuilder();
		for (l = 0; l < arg.length(); l++)
			lc.append(LOWER(arg.charAt(l)));
		String a = lc.toString();

		if (exact != 0) {
			for (i = 0; at(list[i], 0) != '\n'; i++)
				if (a.equals(list[i]))
					return i;
		} else {
			if (l == 0)
				l = 1;			/* Avoid "" to match the first available string */
			for (i = 0; at(list[i], 0) != '\n'; i++)
				if (strncmp(a, list[i], l) == 0)
					return i;
		}

		return -1;
	}

	/** search_block() that lower-cases the caller's buffer in place, as the C version does. */
	public static int searchBlock(StringBuilder arg, String[] list, int exact) {
		int r = searchBlock(arg.toString(), list, exact);
		for (int k = 0; k < arg.length(); k++)
			arg.setCharAt(k, LOWER(arg.charAt(k)));
		return r;
	}

	/* strncmp() on C strings */
	private static int strncmp(String a, String b, int n) {
		for (int i = 0; i < n; i++) {
			char x = at(a, i), y = at(b, i);
			if (x != y) return x - y;
			if (x == 0) return 0;
		}
		return 0;
	}

	public static int isNumber(String str) {
		for (int i = 0; i < str.length(); i++)
			if (!isdigit(str.charAt(i)))
				return 0;
		return 1;
	}

	/* Function to skip over the leading spaces of a string. */
	public static String skipSpaces(String string) {
		int i = 0;
		while (i < string.length() && isspace(string.charAt(i)))
			i++;
		return string.substring(i);
	}

	/*
	 * Given a string, change all instances of double dollar signs ($$) to
	 * single dollar signs ($).  (C modifies in place; Java returns the result.)
	 */
	public static String deleteDoubledollar(String string) {
		int first = string.indexOf('$');
		if (first < 0)
			return string;

		StringBuilder out = new StringBuilder(string.substring(0, first));
		int ddread = first;
		while (ddread < string.length()) {
			char c = string.charAt(ddread++);
			out.append(c);
			if (c == '$' && ddread < string.length() && string.charAt(ddread) == '$')
				ddread++;	/* skip if we saw 2 $'s in a row */
		}
		return out.toString();
	}

	public static int fillWord(String argument) {
		return searchBlock(argument, fill, TRUE) >= 0 ? 1 : 0;
	}

	public static int reservedWord(String argument) {
		return searchBlock(argument, reserved, TRUE) >= 0 ? 1 : 0;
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
				p++;	/* C steps past the closing quote (or the NUL) */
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
	public static String twoArguments(String argument, StringBuilder firstArg, StringBuilder secondArg) {
		return oneArgument(oneArgument(argument, firstArg), secondArg); /* :-) */
	}

	/*
	 * determine if a given string is an abbreviation of another
	 * returns 1 if arg1 is an abbreviation of arg2
	 */
	public static int isAbbrev(String arg1, String arg2) {
		if (arg1.isEmpty())
			return 0;

		int i = 0;
		for (; i < arg1.length() && i < arg2.length(); i++)
			if (LOWER(arg1.charAt(i)) != LOWER(arg2.charAt(i)))
				return 0;

		return i >= arg1.length() ? 1 : 0;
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

	public static final int ALIAS_SIMPLE	= 0;
	public static final int ALIAS_COMPLEX	= 1;

	public static final char ALIAS_SEP_CHAR	= ';';
	public static final char ALIAS_VAR_CHAR	= '$';
	public static final char ALIAS_GLOB_CHAR	= '*';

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
	public static void commandInterpreter(Structs.CharData ch, String argument) {
		int cmd, length;
		String line;
		StringBuilder arg = new StringBuilder();

		AFF_FLAGS(ch, REMOVE_BIT(AFF_FLAGS(ch), Structs.AFF_HIDE));

		/* just drop to next line for hitting CR */
		argument = skipSpaces(argument);
		if (argument.isEmpty())
			return;

		/*
		 * special case to handle one-character, non-alphanumeric commands;
		 * requested by many people so "'hi" or ";godnet test" is possible.
		 * Patch sent by Eric Green and Stefan Wasilewski.
		 */
		if (!isalpha(argument.charAt(0))) {
			arg.append(argument.charAt(0));
			line = argument.substring(1);
		} else
			line = anyOneArg(argument, arg);

		/* otherwise, find the command */
		String a = arg.toString();
		for (length = a.length(), cmd = 0; cmdInfo[cmd].command.charAt(0) != '\n'; cmd++)
			if (cmdInfo[cmd].command.startsWith(a))
				if (GET_LEVEL(ch) >= cmdInfo[cmd].minimumLevel)
					break;

		if (cmdInfo[cmd].command.charAt(0) == '\n')
			Comm.sendToChar(ch, "Huh?!?\r\n");
		else if (!IS_NPC(ch) && PLR_FLAGGED(ch, Structs.PLR_FROZEN) && GET_LEVEL(ch) < Structs.LVL_IMPL)
			Comm.sendToChar(ch, "You try, but the mind-numbing cold prevents you...\r\n");
		else if (cmdInfo[cmd].commandPointer == null)
			Comm.sendToChar(ch, "Sorry, that command hasn't been implemented yet.\r\n");
		else if (IS_NPC(ch) && cmdInfo[cmd].minimumLevel >= Structs.LVL_IMMORT)
			Comm.sendToChar(ch, "You can't use immortal commands while switched.\r\n");
		else if (GET_POS(ch).isBelow(cmdInfo[cmd].minimumPosition))
			switch (GET_POS(ch)) {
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
		} else if (Comm.noSpecials != 0 || special(ch, cmd, line) == 0)
			cmdInfo[cmd].commandPointer.call(ch, line, cmd, cmdInfo[cmd].subcmd);
	}

	/**************************************************************************
	 * Routines to handle aliasing                                             *
	 **************************************************************************/

	public static AliasData findAlias(AliasData aliasList, String str) {
		while (aliasList != null) {
			if (str.charAt(0) == aliasList.alias.charAt(0))	/* hey, every little bit counts :-) */
				if (str.equals(aliasList.alias))
					return (aliasList);

			aliasList = aliasList.next;
		}

		return (null);
	}

	public static void freeAlias(AliasData a) {
		a.alias = null;
		a.replacement = null;
	}

	/* The interface to the outside world: do_alias */
	public static void doAlias(Structs.CharData ch, String argument, int cmd, int subcmd) {
		StringBuilder arg = new StringBuilder();
		String repl;
		AliasData a, temp;

		if (IS_NPC(ch))
			return;

		repl = anyOneArg(argument, arg);

		if (arg.length() == 0) {	/* no argument specified -- list currently defined aliases */
			Comm.sendToChar(ch, "Currently defined aliases:\r\n");
			if ((a = GET_ALIASES(ch)) == null)
				Comm.sendToChar(ch, " None.\r\n");
			else {
				while (a != null) {
					Comm.sendToChar(ch, "%-15s %s\r\n", a.alias, a.replacement);
					a = a.next;
				}
			}
		} else {			/* otherwise, add or remove aliases */
			/* is this an alias we've already defined? */
			if ((a = findAlias(GET_ALIASES(ch), arg.toString())) != null) {
				/* REMOVE_FROM_LIST(a, GET_ALIASES(ch), next) */
				if (a == GET_ALIASES(ch))
					GET_ALIASES(ch, a.next);
				else {
					temp = GET_ALIASES(ch);
					while (temp != null && temp.next != a)
						temp = temp.next;
					if (temp != null)
						temp.next = a.next;
				}
				freeAlias(a);
			}
			/* if no replacement string is specified, assume we want to delete */
			if (repl.isEmpty()) {
				if (a == null)
					Comm.sendToChar(ch, "No such alias.\r\n");
				else
					Comm.sendToChar(ch, "Alias deleted.\r\n");
			} else {			/* otherwise, either add or redefine an alias */
				if (strCmp(arg.toString(), "alias") == 0) {
					Comm.sendToChar(ch, "You can't alias 'alias'.\r\n");
					return;
				}
				a = new AliasData();
				a.alias = arg.toString();
				repl = deleteDoubledollar(repl);
				a.replacement = repl;
				if (repl.indexOf(ALIAS_SEP_CHAR) >= 0 || repl.indexOf(ALIAS_VAR_CHAR) >= 0)
					a.type = ALIAS_COMPLEX;
				else
					a.type = ALIAS_SIMPLE;
				a.next = GET_ALIASES(ch);
				GET_ALIASES(ch, a);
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

	public static void performComplexAlias(Structs.TxtQ inputQ, String orig, AliasData a) {
		Structs.TxtQ tempQueue = new Structs.TxtQ();
		String[] tokens = new String[NUM_TOKENS];
		StringBuilder buf = new StringBuilder();
		int numOfTokens = 0, num;

		/* First, parse the original string (strtok on " ") */
		for (String tk : orig.split(" ")) {
			if (tk.isEmpty()) continue;
			if (numOfTokens >= NUM_TOKENS) break;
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
				if (p >= repl.length())		/* C reads the terminating NUL here */
					break;
				temp = repl.charAt(p);
				if ((num = temp - '1') < numOfTokens && num >= 0) {
					buf.append(tokens[num]);
				} else if (temp == ALIAS_GLOB_CHAR) {
					buf.append(orig);
				} else {
					buf.append(temp);
					if (temp == '$')	/* redouble $ for act safety */
						buf.append('$');
				}
			} else
				buf.append(temp);
		}

		Comm.writeToQ(trunc(buf), tempQueue, 1);

		/* push our temp_queue on to the _front_ of the input queue */
		if (inputQ.head == null) {
			inputQ.head = tempQueue.head;
			inputQ.tail = tempQueue.tail;
		} else {
			tempQueue.tail.next = inputQ.head;
			inputQ.head = tempQueue.head;
		}
	}

	/* buf[MAX_INPUT_LENGTH - 1] = '\0' */
	private static String trunc(StringBuilder buf) {
		return buf.length() > Structs.MAX_INPUT_LENGTH - 1 ? buf.substring(0, Structs.MAX_INPUT_LENGTH - 1) : buf.toString();
	}

	/*
	 * Given a character and a string, perform alias replacement on it.
	 *
	 * Return values:
	 *   false (0): String was modified in place; call command_interpreter immediately.
	 *   true  (1): String was _not_ modified in place; rather, the expanded aliases
	 *      have been placed at the front of the character's input queue.
	 */
	public static boolean performAlias(Structs.DescriptorData d, StringBuilder orig) {
		StringBuilder firstArg = new StringBuilder();
		String ptr;
		AliasData a, tmp;

		/* Mobs don't have alaises. */
		if (IS_NPC(d.character))
			return false;

		/* bail out immediately if the guy doesn't have any aliases */
		if ((tmp = GET_ALIASES(d.character)) == null)
			return false;

		/* find the alias we're supposed to match */
		ptr = anyOneArg(orig.toString(), firstArg);

		/* bail out if it's null */
		if (firstArg.length() == 0)
			return false;

		/* if the first arg is not an alias, return without doing anything */
		if ((a = findAlias(tmp, firstArg.toString())) == null)
			return false;

		if (a.type == ALIAS_SIMPLE) {
			String r = a.replacement;	/* strlcpy(orig, a->replacement, maxlen) */
			orig.setLength(0);
			orig.append(r.length() > Structs.MAX_INPUT_LENGTH - 1 ? r.substring(0, Structs.MAX_INPUT_LENGTH - 1) : r);
			return false;
		} else {
			performComplexAlias(d.input, ptr, a);
			return true;
		}
	}

	/* Used in specprocs, mostly.  (Exactly) matches "command" to cmd number */
	public static int findCommand(String command) {
		int cmd;

		for (cmd = 0; cmdInfo[cmd].command.charAt(0) != '\n'; cmd++)
			if (cmdInfo[cmd].command.equals(command))
				return (cmd);

		return (-1);
	}

	public static int special(Structs.CharData ch, int cmd, String arg) {
		Structs.ObjData i;
		Structs.CharData k;
		int j;

		/* special in room? */
		if (GET_ROOM_SPEC(IN_ROOM(ch)) != null)
			if (GET_ROOM_SPEC(IN_ROOM(ch)).call(ch, Db.world[IN_ROOM(ch)], cmd, arg) != 0)
				return (1);

		/* special in equipment list? */
		for (j = 0; j < Structs.NUM_WEARS; j++)
			if (GET_EQ(ch, j) != null && GET_OBJ_SPEC(GET_EQ(ch, j)) != null)
				if (GET_OBJ_SPEC(GET_EQ(ch, j)).call(ch, GET_EQ(ch, j), cmd, arg) != 0)
					return (1);

		/* special in inventory? */
		for (i = ch.carrying; i != null; i = i.nextContent)
			if (GET_OBJ_SPEC(i) != null)
				if (GET_OBJ_SPEC(i).call(ch, i, cmd, arg) != 0)
					return (1);

		/* special in mobile present? */
		for (k = Db.world[IN_ROOM(ch)].people; k != null; k = k.nextInRoom)
			if (!MOB_FLAGGED(k, Structs.MOB_NOTDEADYET))
				if (GET_MOB_SPEC(k) != null && GET_MOB_SPEC(k).call(ch, k, cmd, arg) != 0)
					return (1);

		/* special in object present? */
		for (i = Db.world[IN_ROOM(ch)].contents; i != null; i = i.nextContent)
			if (GET_OBJ_SPEC(i) != null)
				if (GET_OBJ_SPEC(i).call(ch, i, cmd, arg) != 0)
					return (1);

		return (0);
	}

	/* *************************************************************************
	*  Stuff for controlling the non-playing sockets (get name, pwd etc)       *
	************************************************************************* */

	/* This function needs to die. */
	public static int _parse_name(String arg, StringBuilder name) {
		int i;

		arg = skipSpaces(arg);
		name.setLength(0);
		for (i = 0; i < arg.length(); i++) {
			if (!isalpha(arg.charAt(i)))
				return (1);
			name.append(arg.charAt(i));
		}

		if (i == 0)
			return (1);

		return (0);
	}

	public static final int RECON	= 1;
	public static final int USURP	= 2;
	public static final int UNSWITCH	= 3;

	/* This function seems a bit over-extended. */
	public static int performDupeCheck(Structs.DescriptorData d) {
		Structs.DescriptorData k, nextK;
		Structs.CharData target = null, ch, nextCh;
		int mode = 0;

		long id = GET_IDNUM(d.character);

		/*
		 * Now that this descriptor has successfully logged in, disconnect all
		 * other descriptors controlling a character with the same ID number.
		 */

		for (k = Db.descriptorList; k != null; k = nextK) {
			nextK = k.next;

			if (k == d)
				continue;

			if (k.original != null && (GET_IDNUM(k.original) == id)) {
				/* Original descriptor was switched, booting it and restoring normal body control. */

				Comm.writeToOutput(d, "\r\nMultiple login detected -- disconnecting.\r\n");
				STATE(k, ConnectionState.CLOSE);
				if (target == null) {
					target = k.original;
					mode = UNSWITCH;
				}
				if (k.character != null)
					k.character.desc = null;
				k.character = null;
				k.original = null;
			} else if (k.character != null && GET_IDNUM(k.character) == id && k.original != null) {
				/* Character taking over their own body, while an immortal was switched to it. */

				ActWizard.doReturn(k.character, null, 0, 0);
			} else if (k.character != null && GET_IDNUM(k.character) == id) {
				/* Character taking over their own body. */

				if (target == null && STATE(k) == ConnectionState.PLAYING) {
					Comm.writeToOutput(k, "\r\nThis body has been usurped!\r\n");
					target = k.character;
					mode = USURP;
				}
				k.character.desc = null;
				k.character = null;
				k.original = null;
				Comm.writeToOutput(k, "\r\nMultiple login detected -- disconnecting.\r\n");
				STATE(k, ConnectionState.CLOSE);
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

		for (ch = Db.characterList; ch != null; ch = nextCh) {
			nextCh = ch.next;

			if (IS_NPC(ch))
				continue;
			if (GET_IDNUM(ch) != id)
				continue;

			/* ignore chars with descriptors (already handled by above step) */
			if (ch.desc != null)
				continue;

			/* don't extract the target char we've found one already */
			if (ch == target)
				continue;

			/* we don't already have a target and found a candidate for switching */
			if (target == null) {
				target = ch;
				mode = RECON;
				continue;
			}

			/* we've found a duplicate - blow him away, dumping his eq in limbo. */
			if (IN_ROOM(ch) != Structs.NOWHERE)
				Handler.charFromRoom(ch);
			Handler.charToRoom(ch, 1);
			Handler.extractChar(ch);
		}

		/* no target for switching into was found - allow login to continue */
		if (target == null)
			return (0);

		/* Okay, we've found a target.  Connect d to target. */
		Db.freeChar(d.character); /* get rid of the old char */
		d.character = target;
		d.character.desc = d;
		d.original = null;
		d.character.charSpecials.timer = 0;
		PLR_FLAGS(d.character, REMOVE_BIT(PLR_FLAGS(d.character), Structs.PLR_MAILING | Structs.PLR_WRITING));
		AFF_FLAGS(d.character, REMOVE_BIT(AFF_FLAGS(d.character), Structs.AFF_GROUP));
		STATE(d, ConnectionState.PLAYING);

		switch (mode) {
		case RECON:
			Comm.writeToOutput(d, "Reconnecting.\r\n");
			Comm.act("$n has reconnected.", TRUE, d.character, null, null, Comm.TO_ROOM);
			mudlog(NRM, MAX(Structs.LVL_IMMORT, GET_INVIS_LEV(d.character)), TRUE, "%s [%s] has reconnected.", GET_NAME(d.character), d.host);
			break;
		case USURP:
			Comm.writeToOutput(d, "You take over your own body, already in use!\r\n");
			Comm.act("$n suddenly keels over in pain, surrounded by a white aura...\r\n"
				+ "$n's body has been taken over by a new spirit!",
				TRUE, d.character, null, null, Comm.TO_ROOM);
			mudlog(NRM, MAX(Structs.LVL_IMMORT, GET_INVIS_LEV(d.character)), TRUE,
				"%s has re-logged in ... disconnecting old socket.", GET_NAME(d.character));
			break;
		case UNSWITCH:
			Comm.writeToOutput(d, "Reconnecting to unswitched char.");
			mudlog(NRM, MAX(Structs.LVL_IMMORT, GET_INVIS_LEV(d.character)), TRUE, "%s [%s] has reconnected.", GET_NAME(d.character), d.host);
			break;
		}

		return (1);
	}

	/* deal with newcomers and other non-playing sockets */
	public static void nanny(Structs.DescriptorData d, String arg) {
		int loadResult;	/* Overloaded variable */

		arg = skipSpaces(arg);

		switch (STATE(d)) {
		case GET_NAME:		/* wait for input of name */
			if (d.character == null) {
				d.character = new Structs.CharData();
				Db.clearChar(d.character);
				d.character.playerSpecials = new Structs.PlayerSpecialData();
				d.character.desc = d;
			}
			if (arg.isEmpty())
				STATE(d, ConnectionState.CLOSE);
			else {
				StringBuilder tmpName = new StringBuilder();
				String buf;
				Structs.CharFileU tmpStore = new Structs.CharFileU();
				int playerI;

				if ((_parse_name(arg, tmpName)) != 0 || tmpName.length() < 2 ||
						tmpName.length() > Structs.MAX_NAME_LENGTH || Ban.validName(tmpName.toString()) == 0 ||
						fillWord(buf = tmpName.toString()) != 0 || reservedWord(buf) != 0) {
					Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
					return;
				}
				String tn = tmpName.toString();
				if ((playerI = Db.loadChar(tn, tmpStore)) > -1) {
					Db.storeToChar(tmpStore, d.character);
					GET_PFILEPOS(d.character, playerI);

					if (PLR_FLAGGED(d.character, Structs.PLR_DELETED)) {
						/* We get a false positive from the original deleted character. */
						Db.freeChar(d.character);
						/* Check for multiple creations... */
						if (Ban.validName(tn) == 0) {
							Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
							return;
						}
						d.character = new Structs.CharData();
						Db.clearChar(d.character);
						d.character.playerSpecials = new Structs.PlayerSpecialData();
						d.character.desc = d;
						tn = CAP(tn);	/* CAP() capitalizes tmp_name in place in C */
						d.character.player.name = tn;
						GET_PFILEPOS(d.character, playerI);
						Comm.writeToOutput(d, "Did I get that right, %s (Y/N)? ", tn);
						STATE(d, ConnectionState.NAME_CNFRM);
					} else {
						/* undo it just in case they are set */
						PLR_FLAGS(d.character, REMOVE_BIT(PLR_FLAGS(d.character),
								Structs.PLR_WRITING | Structs.PLR_MAILING | Structs.PLR_CRYO));
						AFF_FLAGS(d.character, REMOVE_BIT(AFF_FLAGS(d.character), Structs.AFF_GROUP));
						Comm.writeToOutput(d, "Password: ");
						Comm.echoOff(d);
						d.idleTics = 0;
						STATE(d, ConnectionState.PASSWORD);
					}
				} else {
					/* player unknown -- make new character */

					/* Check for multiple creations of a character. */
					if (Ban.validName(tn) == 0) {
						Comm.writeToOutput(d, "Invalid name, please try another.\r\nName: ");
						return;
					}
					tn = CAP(tn);	/* CAP() capitalizes tmp_name in place in C */
					d.character.player.name = tn;

					Comm.writeToOutput(d, "Did I get that right, %s (Y/N)? ", tn);
					STATE(d, ConnectionState.NAME_CNFRM);
				}
			}
			break;

		case NAME_CNFRM:		/* wait for conf. of new name    */
			if (!arg.isEmpty() && UPPER(arg.charAt(0)) == 'Y') {
				if (Ban.isbanned(d) >= Db.BAN_NEW) {
					mudlog(NRM, Structs.LVL_GOD, TRUE, "Request for new char %s denied from [%s] (siteban)", GET_PC_NAME(d.character), d.host);
					Comm.writeToOutput(d, "Sorry, new characters are not allowed from your site!\r\n");
					STATE(d, ConnectionState.CLOSE);
					return;
				}
				if (Db.circleRestrict != 0) {
					Comm.writeToOutput(d, "Sorry, new players can't be created at the moment.\r\n");
					mudlog(NRM, Structs.LVL_GOD, TRUE, "Request for new char %s denied from [%s] (wizlock)", GET_PC_NAME(d.character), d.host);
					STATE(d, ConnectionState.CLOSE);
					return;
				}
				Comm.writeToOutput(d, "New character.\r\nGive me a password for %s: ", GET_PC_NAME(d.character));
				Comm.echoOff(d);
				STATE(d, ConnectionState.NEWPASSWD);
			} else if (!arg.isEmpty() && (arg.charAt(0) == 'n' || arg.charAt(0) == 'N')) {
				Comm.writeToOutput(d, "Okay, what IS it, then? ");
				Db.freeChar(d.character);
				STATE(d, ConnectionState.GET_NAME);
			} else
				Comm.writeToOutput(d, "Please type Yes or No: ");
			break;

		case PASSWORD:		/* get pwd for known player      */
			/*
			 * To really prevent duping correctly, the player's record should
			 * be reloaded from disk at this point (after the password has been
			 * typed).  However I'm afraid that trying to load a character over
			 * an already loaded character is going to cause some problem down the
			 * road that I can't see at the moment.  So to compensate, I'm going to
			 * (1) add a 15 or 20-second time limit for entering a password, and (2)
			 * re-add the code to cut off duplicates when a player quits.  JE 6 Feb 96
			 */

			Comm.echoOn(d);    /* turn echo back on */

			/* New echo_on() eats the return on telnet. Extra space better than none. */
			Comm.writeToOutput(d, "\r\n");

			if (arg.isEmpty())
				STATE(d, ConnectionState.CLOSE);
			else {
				if (strncmp(CRYPT(arg, GET_PASSWD(d.character)), GET_PASSWD(d.character), Structs.MAX_PWD_LENGTH) != 0) {
					mudlog(BRF, Structs.LVL_GOD, TRUE, "Bad PW: %s [%s]", GET_NAME(d.character), d.host);
					GET_BAD_PWS(d.character, GET_BAD_PWS(d.character) + 1);
					Db.saveChar(d.character);
					if (++d.badPws >= Config.maxBadPws) {	/* 3 strikes and you're out. */
						Comm.writeToOutput(d, "Wrong password... disconnecting.\r\n");
						STATE(d, ConnectionState.CLOSE);
					} else {
						Comm.writeToOutput(d, "Wrong password.\r\nPassword: ");
						Comm.echoOff(d);
					}
					return;
				}

				/* Password was correct. */
				loadResult = GET_BAD_PWS(d.character);
				GET_BAD_PWS(d.character, 0);
				d.badPws = 0;

				if (Ban.isbanned(d) == Db.BAN_SELECT &&
						!PLR_FLAGGED(d.character, Structs.PLR_SITEOK)) {
					Comm.writeToOutput(d, "Sorry, this char has not been cleared for login from your site!\r\n");
					STATE(d, ConnectionState.CLOSE);
					mudlog(NRM, Structs.LVL_GOD, TRUE, "Connection attempt for %s denied from %s", GET_NAME(d.character), d.host);
					return;
				}
				if (GET_LEVEL(d.character) < Db.circleRestrict) {
					Comm.writeToOutput(d, "The game is temporarily restricted.. try again later.\r\n");
					STATE(d, ConnectionState.CLOSE);
					mudlog(NRM, Structs.LVL_GOD, TRUE, "Request for login denied for %s [%s] (wizlock)", GET_NAME(d.character), d.host);
					return;
				}
				/* check and make sure no other copies of this player are logged in */
				if (performDupeCheck(d) != 0)
					return;

				if (GET_LEVEL(d.character) >= Structs.LVL_IMMORT)
					Comm.writeToOutput(d, "%s", Db.imotd);
				else
					Comm.writeToOutput(d, "%s", Db.motd);

				mudlog(BRF, MAX(Structs.LVL_IMMORT, GET_INVIS_LEV(d.character)), TRUE, "%s [%s] has connected.", GET_NAME(d.character), d.host);

				if (loadResult != 0) {
					Comm.writeToOutput(d, "\r\n\r\n\007\007\007"
							+ "%s%d LOGIN FAILURE%s SINCE LAST SUCCESSFUL LOGIN.%s\r\n",
							Screen.CCRED(d.character, Screen.cSPR), loadResult,
							(loadResult > 1) ? "S" : "", Screen.CCNRM(d.character, Screen.cSPR));
					GET_BAD_PWS(d.character, 0);
				}
				Comm.writeToOutput(d, "\r\n*** PRESS RETURN: ");
				STATE(d, ConnectionState.RMOTD);
			}
			break;

		case NEWPASSWD:
		case CHPWD_GETNEW:
			if (arg.isEmpty() || arg.length() > Structs.MAX_PWD_LENGTH || arg.length() < 3 ||
					strCmp(arg, GET_PC_NAME(d.character)) == 0) {
				Comm.writeToOutput(d, "\r\nIllegal password.\r\nPassword: ");
				return;
			}
			{
				String crypted = CRYPT(arg, GET_PC_NAME(d.character));
				GET_PASSWD(d.character, crypted.length() > Structs.MAX_PWD_LENGTH ? crypted.substring(0, Structs.MAX_PWD_LENGTH) : crypted);
			}

			Comm.writeToOutput(d, "\r\nPlease retype password: ");
			if (STATE(d) == ConnectionState.NEWPASSWD)
				STATE(d, ConnectionState.CNFPASSWD);
			else
				STATE(d, ConnectionState.CHPWD_VRFY);
			break;

		case CNFPASSWD:
		case CHPWD_VRFY:
			if (strncmp(CRYPT(arg, GET_PASSWD(d.character)), GET_PASSWD(d.character),
					Structs.MAX_PWD_LENGTH) != 0) {
				Comm.writeToOutput(d, "\r\nPasswords don't match... start over.\r\nPassword: ");
				if (STATE(d) == ConnectionState.CNFPASSWD)
					STATE(d, ConnectionState.NEWPASSWD);
				else
					STATE(d, ConnectionState.CHPWD_GETNEW);
				return;
			}
			Comm.echoOn(d);

			if (STATE(d) == ConnectionState.CNFPASSWD) {
				Comm.writeToOutput(d, "\r\nWhat is your sex (M/F)? ");
				STATE(d, ConnectionState.QSEX);
			} else {
				Db.saveChar(d.character);
				Comm.writeToOutput(d, "\r\nDone.\r\n%s", Config.MENU);
				STATE(d, ConnectionState.MENU);
			}
			break;

		case QSEX:		/* query sex of new user         */
			switch (arg.isEmpty() ? '\0' : arg.charAt(0)) {
			case 'm':
			case 'M':
				d.character.player.sex = Sex.MALE;
				break;
			case 'f':
			case 'F':
				d.character.player.sex = Sex.FEMALE;
				break;
			default:
				Comm.writeToOutput(d, "That is not a sex..\r\n"
						+ "What IS your sex? ");
				return;
			}

			Comm.writeToOutput(d, "%s\r\nClass: ", PlayerClass.classMenu);
			STATE(d, ConnectionState.QCLASS);
			break;

		case QCLASS:
			CharClass chosenClass = PlayerClass.parseClass(arg.isEmpty() ? '\0' : arg.charAt(0));
			if (chosenClass == CharClass.UNDEFINED) {
				Comm.writeToOutput(d, "\r\nThat's not a class.\r\nClass: ");
				return;
			} else
				GET_CLASS(d.character, chosenClass);

			if (GET_PFILEPOS(d.character) < 0)
				GET_PFILEPOS(d.character, Db.createEntry(GET_PC_NAME(d.character)));
			/* Now GET_NAME() will work properly. */
			Db.initChar(d.character);
			Db.saveChar(d.character);
			Comm.writeToOutput(d, "%s\r\n*** PRESS RETURN: ", Db.motd);
			STATE(d, ConnectionState.RMOTD);

			mudlog(NRM, Structs.LVL_IMMORT, TRUE, "%s [%s] new player.", GET_NAME(d.character), d.host);
			break;

		case RMOTD:		/* read CR after printing motd   */
			Comm.writeToOutput(d, "%s", Config.MENU);
			STATE(d, ConnectionState.MENU);
			break;

		case MENU: {		/* get selection from main menu  */
			int loadRoom;

			switch (arg.isEmpty() ? '\0' : arg.charAt(0)) {
			case '0':
				Comm.writeToOutput(d, "Goodbye.\r\n");
				STATE(d, ConnectionState.CLOSE);
				break;

			case '1':
				Db.resetChar(d.character);
				Alias.readAliases(d.character);

				if (PLR_FLAGGED(d.character, Structs.PLR_INVSTART))
					GET_INVIS_LEV(d.character, GET_LEVEL(d.character));

				/*
				 * We have to place the character in a room before equipping them
				 * or equip_char() will gripe about the person in NOWHERE.
				 */
				if ((loadRoom = GET_LOADROOM(d.character)) != Structs.NOWHERE)
					loadRoom = Db.realRoom(loadRoom);

				/* If char was saved with NOWHERE, or real_room above failed... */
				if (loadRoom == Structs.NOWHERE) {
					if (GET_LEVEL(d.character) >= Structs.LVL_IMMORT)
						loadRoom = Db.rImmortStartRoom;
					else
						loadRoom = Db.rMortalStartRoom;
				}

				if (PLR_FLAGGED(d.character, Structs.PLR_FROZEN))
					loadRoom = Db.rFrozenStartRoom;

				Comm.sendToChar(d.character, "%s", Config.WELC_MESSG);
				d.character.next = Db.characterList;
				Db.characterList = d.character;
				Handler.charToRoom(d.character, loadRoom);
				loadResult = ObjSave.crashLoad(d.character);

				/* Clear their load room if it's not persistant. */
				if (!PLR_FLAGGED(d.character, Structs.PLR_LOADROOM))
					GET_LOADROOM(d.character, Structs.NOWHERE);
				Db.saveChar(d.character);

				Comm.act("$n has entered the game.", TRUE, d.character, null, null, Comm.TO_ROOM);

				STATE(d, ConnectionState.PLAYING);
				if (GET_LEVEL(d.character) == 0) {
					PlayerClass.doStart(d.character);
					Comm.sendToChar(d.character, "%s", Config.START_MESSG);
				}
				ActInformative.lookAtRoom(d.character, 0);
				if (Mail.hasMail(GET_IDNUM(d.character)) != 0)
					Comm.sendToChar(d.character, "You have mail waiting.\r\n");
				if (loadResult == 2) {	/* rented items lost */
					Comm.sendToChar(d.character, "\r\n\007You could not afford your rent!\r\n"
							+ "Your possesions have been donated to the Salvation Army!\r\n");
				}
				d.hasPrompt = 0;
				break;

			case '2':
				if (d.character.player.description != null) {
					Comm.writeToOutput(d, "Old description:\r\n%s", d.character.player.description);
					d.character.player.description = null;
				}
				Comm.writeToOutput(d, "Enter the new text you'd like others to see when they look at you.\r\n"
						+ "Terminate with a '@' on a new line.\r\n");
				final Structs.CharData fch = d.character;
				d.str = Structs.StrRef.of(() -> fch.player.description, v -> fch.player.description = v);
				d.maxStr = Structs.EXDSCR_LENGTH;
				STATE(d, ConnectionState.EXDESC);
				break;

			case '3':
				Modify.pageString(d, Db.background, 0);
				STATE(d, ConnectionState.RMOTD);
				break;

			case '4':
				Comm.writeToOutput(d, "\r\nEnter your old password: ");
				Comm.echoOff(d);
				STATE(d, ConnectionState.CHPWD_GETOLD);
				break;

			case '5':
				Comm.writeToOutput(d, "\r\nEnter your password for verification: ");
				Comm.echoOff(d);
				STATE(d, ConnectionState.DELCNF1);
				break;

			default:
				Comm.writeToOutput(d, "\r\nThat's not a menu choice!\r\n%s", Config.MENU);
				break;
			}
			break;
		}

		case CHPWD_GETOLD:
			if (strncmp(CRYPT(arg, GET_PASSWD(d.character)), GET_PASSWD(d.character), Structs.MAX_PWD_LENGTH) != 0) {
				Comm.echoOn(d);
				Comm.writeToOutput(d, "\r\nIncorrect password.\r\n%s", Config.MENU);
				STATE(d, ConnectionState.MENU);
			} else {
				Comm.writeToOutput(d, "\r\nEnter a new password: ");
				STATE(d, ConnectionState.CHPWD_GETNEW);
			}
			return;

		case DELCNF1:
			Comm.echoOn(d);
			if (strncmp(CRYPT(arg, GET_PASSWD(d.character)), GET_PASSWD(d.character), Structs.MAX_PWD_LENGTH) != 0) {
				Comm.writeToOutput(d, "\r\nIncorrect password.\r\n%s", Config.MENU);
				STATE(d, ConnectionState.MENU);
			} else {
				Comm.writeToOutput(d, "\r\nYOU ARE ABOUT TO DELETE THIS CHARACTER PERMANENTLY.\r\n"
						+ "ARE YOU ABSOLUTELY SURE?\r\n\r\n"
						+ "Please type \"yes\" to confirm: ");
				STATE(d, ConnectionState.DELCNF2);
			}
			break;

		case DELCNF2:
			if (arg.equals("yes") || arg.equals("YES")) {
				if (PLR_FLAGGED(d.character, Structs.PLR_FROZEN)) {
					Comm.writeToOutput(d, "You try to kill yourself, but the ice stops you.\r\n"
							+ "Character not deleted.\r\n\r\n");
					STATE(d, ConnectionState.CLOSE);
					return;
				}
				if (GET_LEVEL(d.character) < Structs.LVL_GRGOD)
					PLR_FLAGS(d.character, SET_BIT(PLR_FLAGS(d.character), Structs.PLR_DELETED));
				Db.saveChar(d.character);
				ObjSave.crashDeleteFile(GET_NAME(d.character));
				Alias.deleteAliases(GET_NAME(d.character));
				Comm.writeToOutput(d, "Character '%s' deleted!\r\n"
						+ "Goodbye.\r\n", GET_NAME(d.character));
				mudlog(NRM, Structs.LVL_GOD, TRUE, "%s (lev %d) has self-deleted.", GET_NAME(d.character), GET_LEVEL(d.character));
				STATE(d, ConnectionState.CLOSE);
				return;
			} else {
				Comm.writeToOutput(d, "\r\nCharacter not deleted.\r\n%s", Config.MENU);
				STATE(d, ConnectionState.MENU);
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
			log("SYSERR: Nanny: illegal state of con'ness (%d) for '%s'; closing connection.",
					STATE(d), d.character != null ? GET_NAME(d.character) : "<unknown>");
			STATE(d, ConnectionState.DISCONNECT);	/* Safest to do. */
			break;
		}
	}

	public static CommandInfo[] cmdInfo = {
		/* the Master Command List(tm): order matters; see interpreter.c */
		new CommandInfo("RESERVED", Position.DEAD, null, 0, 0),
		new CommandInfo("north", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_NORTH),
		new CommandInfo("east", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_EAST),
		new CommandInfo("south", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_SOUTH),
		new CommandInfo("west", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_WEST),
		new CommandInfo("up", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_UP),
		new CommandInfo("down", Position.STANDING, ActMovement.ACMD_do_move, 0, SCMD_DOWN),
		new CommandInfo("at", Position.DEAD, ActWizard::doAt, Structs.LVL_IMMORT, 0),
		new CommandInfo("advance", Position.DEAD, ActWizard::doAdvance, Structs.LVL_IMPL, 0),
		new CommandInfo("alias", Position.DEAD, Interpreter::doAlias, 0, 0),
		new CommandInfo("accuse", Position.SITTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("applaud", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("assist", Position.FIGHTING, ActOffensive::doAssist, 1, 0),
		new CommandInfo("ask", Position.RESTING, ActComm::doSpecComm, 0, SCMD_ASK),
		new CommandInfo("auction", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_AUCTION),
		new CommandInfo("autoexit", Position.DEAD, ActOther::doGenTog, 0, SCMD_AUTOEXIT),
		new CommandInfo("bounce", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("backstab", Position.STANDING, ActOffensive::doBackstab, 1, 0),
		new CommandInfo("ban", Position.DEAD, Ban::doBan, Structs.LVL_GRGOD, 0),
		new CommandInfo("balance", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("bash", Position.FIGHTING, ActOffensive::doBash, 1, 0),
		new CommandInfo("beg", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("bleed", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("blush", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("bow", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("brb", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("brief", Position.DEAD, ActOther::doGenTog, 0, SCMD_BRIEF),
		new CommandInfo("burp", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("buy", Position.STANDING, ActOther::doNotHere, 0, 0),
		new CommandInfo("bug", Position.DEAD, ActOther::doGenWrite, 0, SCMD_BUG),
		new CommandInfo("cast", Position.SITTING, SpellParser::doCast, 1, 0),
		new CommandInfo("cackle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("check", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("chuckle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("clap", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("clear", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CLEAR),
		new CommandInfo("close", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_CLOSE),
		new CommandInfo("cls", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CLEAR),
		new CommandInfo("consider", Position.RESTING, ActInformative::doConsider, 0, 0),
		new CommandInfo("color", Position.DEAD, ActInformative::doColor, 0, 0),
		new CommandInfo("comfort", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("comb", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("commands", Position.DEAD, ActInformative::doCommands, 0, SCMD_COMMANDS),
		new CommandInfo("compact", Position.DEAD, ActOther::doGenTog, 0, SCMD_COMPACT),
		new CommandInfo("cough", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("credits", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CREDITS),
		new CommandInfo("cringe", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("cry", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("cuddle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("curse", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("curtsey", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("dance", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("date", Position.DEAD, ActWizard::doDate, Structs.LVL_IMMORT, SCMD_DATE),
		new CommandInfo("daydream", Position.SLEEPING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("dc", Position.DEAD, ActWizard::doDc, Structs.LVL_GOD, 0),
		new CommandInfo("deposit", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("diagnose", Position.RESTING, ActInformative::doDiagnose, 0, 0),
		new CommandInfo("display", Position.DEAD, ActOther::doDisplay, 0, 0),
		new CommandInfo("donate", Position.RESTING, ActItem::doDrop, 0, SCMD_DONATE),
		new CommandInfo("drink", Position.RESTING, ActItem::doDrink, 0, SCMD_DRINK),
		new CommandInfo("drop", Position.RESTING, ActItem::doDrop, 0, SCMD_DROP),
		new CommandInfo("drool", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("eat", Position.RESTING, ActItem::doEat, 0, SCMD_EAT),
		new CommandInfo("echo", Position.SLEEPING, ActWizard::doEcho, Structs.LVL_IMMORT, SCMD_ECHO),
		new CommandInfo("emote", Position.RESTING, ActWizard::doEcho, 1, SCMD_EMOTE),
		new CommandInfo(":", Position.RESTING, ActWizard::doEcho, 1, SCMD_EMOTE),
		new CommandInfo("embrace", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("enter", Position.STANDING, ActMovement::doEnter, 0, 0),
		new CommandInfo("equipment", Position.SLEEPING, ActInformative::doEquipment, 0, 0),
		new CommandInfo("exits", Position.RESTING, ActInformative::doExits, 0, 0),
		new CommandInfo("examine", Position.SITTING, ActInformative::doExamine, 0, 0),
		new CommandInfo("force", Position.SLEEPING, ActWizard::doForce, Structs.LVL_GOD, 0),
		new CommandInfo("fart", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("fill", Position.STANDING, ActItem::doPour, 0, SCMD_FILL),
		new CommandInfo("flee", Position.FIGHTING, ActOffensive::doFlee, 1, 0),
		new CommandInfo("flip", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("flirt", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("follow", Position.RESTING, ActMovement::doFollow, 0, 0),
		new CommandInfo("fondle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("freeze", Position.DEAD, ActWizard::doWizutil, Structs.LVL_FREEZE, SCMD_FREEZE),
		new CommandInfo("french", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("frown", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("fume", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("get", Position.RESTING, ActItem::doGet, 0, 0),
		new CommandInfo("gasp", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("gecho", Position.DEAD, ActWizard::doGecho, Structs.LVL_GOD, 0),
		new CommandInfo("give", Position.RESTING, ActItem::doGive, 0, 0),
		new CommandInfo("giggle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("glare", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("goto", Position.SLEEPING, ActWizard::doGoto, Structs.LVL_IMMORT, 0),
		new CommandInfo("gold", Position.RESTING, ActInformative::doGold, 0, 0),
		new CommandInfo("gossip", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_GOSSIP),
		new CommandInfo("group", Position.RESTING, ActOther::doGroup, 1, 0),
		new CommandInfo("grab", Position.RESTING, ActItem::doGrab, 0, 0),
		new CommandInfo("grats", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_GRATZ),
		new CommandInfo("greet", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("grin", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("groan", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("grope", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("grovel", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("growl", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("gsay", Position.SLEEPING, ActComm::doGsay, 0, 0),
		new CommandInfo("gtell", Position.SLEEPING, ActComm::doGsay, 0, 0),
		new CommandInfo("help", Position.DEAD, ActInformative::doHelp, 0, 0),
		new CommandInfo("handbook", Position.DEAD, ActInformative::doGenPs, Structs.LVL_IMMORT, SCMD_HANDBOOK),
		new CommandInfo("hcontrol", Position.DEAD, House::doHcontrol, Structs.LVL_GRGOD, 0),
		new CommandInfo("hiccup", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("hide", Position.RESTING, ActOther::doHide, 1, 0),
		new CommandInfo("hit", Position.FIGHTING, ActOffensive::doHit, 0, SCMD_HIT),
		new CommandInfo("hold", Position.RESTING, ActItem::doGrab, 1, 0),
		new CommandInfo("holler", Position.RESTING, ActComm::doGenComm, 1, SCMD_HOLLER),
		new CommandInfo("holylight", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_HOLYLIGHT),
		new CommandInfo("hop", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("house", Position.RESTING, House::doHouse, 0, 0),
		new CommandInfo("hug", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("inventory", Position.DEAD, ActInformative::doInventory, 0, 0),
		new CommandInfo("idea", Position.DEAD, ActOther::doGenWrite, 0, SCMD_IDEA),
		new CommandInfo("imotd", Position.DEAD, ActInformative::doGenPs, Structs.LVL_IMMORT, SCMD_IMOTD),
		new CommandInfo("immlist", Position.DEAD, ActInformative::doGenPs, 0, SCMD_IMMLIST),
		new CommandInfo("info", Position.SLEEPING, ActInformative::doGenPs, 0, SCMD_INFO),
		new CommandInfo("insult", Position.RESTING, ActSocial.ACMD_do_insult, 0, 0),
		new CommandInfo("invis", Position.DEAD, ActWizard::doInvis, Structs.LVL_IMMORT, 0),
		new CommandInfo("junk", Position.RESTING, ActItem::doDrop, 0, SCMD_JUNK),
		new CommandInfo("kill", Position.FIGHTING, ActOffensive::doKill, 0, 0),
		new CommandInfo("kick", Position.FIGHTING, ActOffensive::doKick, 1, 0),
		new CommandInfo("kiss", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("look", Position.RESTING, ActInformative::doLook, 0, SCMD_LOOK),
		new CommandInfo("laugh", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("last", Position.DEAD, ActWizard::doLast, Structs.LVL_GOD, 0),
		new CommandInfo("leave", Position.STANDING, ActMovement::doLeave, 0, 0),
		new CommandInfo("levels", Position.DEAD, ActInformative::doLevels, 0, 0),
		new CommandInfo("list", Position.STANDING, ActOther::doNotHere, 0, 0),
		new CommandInfo("lick", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("lock", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_LOCK),
		new CommandInfo("load", Position.DEAD, ActWizard::doLoad, Structs.LVL_GOD, 0),
		new CommandInfo("love", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("moan", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("motd", Position.DEAD, ActInformative::doGenPs, 0, SCMD_MOTD),
		new CommandInfo("mail", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("massage", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("mute", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_SQUELCH),
		new CommandInfo("murder", Position.FIGHTING, ActOffensive::doHit, 0, SCMD_MURDER),
		new CommandInfo("news", Position.SLEEPING, ActInformative::doGenPs, 0, SCMD_NEWS),
		new CommandInfo("nibble", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("nod", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("noauction", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOAUCTION),
		new CommandInfo("nogossip", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOGOSSIP),
		new CommandInfo("nograts", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOGRATZ),
		new CommandInfo("nohassle", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_NOHASSLE),
		new CommandInfo("norepeat", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOREPEAT),
		new CommandInfo("noshout", Position.SLEEPING, ActOther::doGenTog, 1, SCMD_DEAF),
		new CommandInfo("nosummon", Position.DEAD, ActOther::doGenTog, 1, SCMD_NOSUMMON),
		new CommandInfo("notell", Position.DEAD, ActOther::doGenTog, 1, SCMD_NOTELL),
		new CommandInfo("notitle", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_NOTITLE),
		new CommandInfo("nowiz", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_NOWIZ),
		new CommandInfo("nudge", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("nuzzle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("olc", Position.DEAD, Olc::doOlc, Structs.LVL_IMPL, 0),
		new CommandInfo("order", Position.RESTING, ActOffensive::doOrder, 1, 0),
		new CommandInfo("offer", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("open", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_OPEN),
		new CommandInfo("put", Position.RESTING, ActItem::doPut, 0, 0),
		new CommandInfo("pat", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("page", Position.DEAD, ActComm::doPage, Structs.LVL_GOD, 0),
		new CommandInfo("pardon", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_PARDON),
		new CommandInfo("peer", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("pick", Position.STANDING, ActMovement::doGenDoor, 1, SCMD_PICK),
		new CommandInfo("point", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("poke", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("policy", Position.DEAD, ActInformative::doGenPs, 0, SCMD_POLICIES),
		new CommandInfo("ponder", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("poofin", Position.DEAD, ActWizard::doPoofset, Structs.LVL_IMMORT, SCMD_POOFIN),
		new CommandInfo("poofout", Position.DEAD, ActWizard::doPoofset, Structs.LVL_IMMORT, SCMD_POOFOUT),
		new CommandInfo("pour", Position.STANDING, ActItem::doPour, 0, SCMD_POUR),
		new CommandInfo("pout", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("prompt", Position.DEAD, ActOther::doDisplay, 0, 0),
		new CommandInfo("practice", Position.RESTING, ActOther::doPractice, 1, 0),
		new CommandInfo("pray", Position.SITTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("puke", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("punch", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("purr", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("purge", Position.DEAD, ActWizard::doPurge, Structs.LVL_GOD, 0),
		new CommandInfo("quaff", Position.RESTING, ActOther::doUse, 0, SCMD_QUAFF),
		new CommandInfo("qecho", Position.DEAD, ActComm::doQcomm, Structs.LVL_IMMORT, SCMD_QECHO),
		new CommandInfo("quest", Position.DEAD, ActOther::doGenTog, 0, SCMD_QUEST),
		new CommandInfo("qui", Position.DEAD, ActOther::doQuit, 0, 0),
		new CommandInfo("quit", Position.DEAD, ActOther::doQuit, 0, SCMD_QUIT),
		new CommandInfo("qsay", Position.RESTING, ActComm::doQcomm, 0, SCMD_QSAY),
		new CommandInfo("reply", Position.SLEEPING, ActComm::doReply, 0, 0),
		new CommandInfo("rest", Position.RESTING, ActMovement::doRest, 0, 0),
		new CommandInfo("read", Position.RESTING, ActInformative::doLook, 0, SCMD_READ),
		new CommandInfo("reload", Position.DEAD, Db::doReboot, Structs.LVL_IMPL, 0),
		new CommandInfo("recite", Position.RESTING, ActOther::doUse, 0, SCMD_RECITE),
		new CommandInfo("receive", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("remove", Position.RESTING, ActItem::doRemove, 0, 0),
		new CommandInfo("rent", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("report", Position.RESTING, ActOther::doReport, 0, 0),
		new CommandInfo("reroll", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GRGOD, SCMD_REROLL),
		new CommandInfo("rescue", Position.FIGHTING, ActOffensive::doRescue, 1, 0),
		new CommandInfo("restore", Position.DEAD, ActWizard::doRestore, Structs.LVL_GOD, 0),
		new CommandInfo("return", Position.DEAD, ActWizard::doReturn, 0, 0),
		new CommandInfo("roll", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("roomflags", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_ROOMFLAGS),
		new CommandInfo("ruffle", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("say", Position.RESTING, ActComm::doSay, 0, 0),
		new CommandInfo("'", Position.RESTING, ActComm::doSay, 0, 0),
		new CommandInfo("save", Position.SLEEPING, ActOther::doSave, 0, 0),
		new CommandInfo("score", Position.DEAD, ActInformative::doScore, 0, 0),
		new CommandInfo("scream", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sell", Position.STANDING, ActOther::doNotHere, 0, 0),
		new CommandInfo("send", Position.SLEEPING, ActWizard::doSend, Structs.LVL_GOD, 0),
		new CommandInfo("set", Position.DEAD, ActWizard::doSet, Structs.LVL_GOD, 0),
		new CommandInfo("shout", Position.RESTING, ActComm::doGenComm, 0, SCMD_SHOUT),
		new CommandInfo("shake", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("shiver", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("show", Position.DEAD, ActWizard::doShow, Structs.LVL_IMMORT, 0),
		new CommandInfo("shrug", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("shutdow", Position.DEAD, ActWizard::doShutdown, Structs.LVL_IMPL, 0),
		new CommandInfo("shutdown", Position.DEAD, ActWizard::doShutdown, Structs.LVL_IMPL, SCMD_SHUTDOWN),
		new CommandInfo("sigh", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sing", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sip", Position.RESTING, ActItem::doDrink, 0, SCMD_SIP),
		new CommandInfo("sit", Position.RESTING, ActMovement::doSit, 0, 0),
		new CommandInfo("skillset", Position.SLEEPING, Modify::doSkillset, Structs.LVL_GRGOD, 0),
		new CommandInfo("sleep", Position.SLEEPING, ActMovement::doSleep, 0, 0),
		new CommandInfo("slap", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("slowns", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMPL, SCMD_SLOWNS),
		new CommandInfo("smile", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("smirk", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("snicker", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("snap", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("snarl", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sneeze", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sneak", Position.STANDING, ActOther::doSneak, 1, 0),
		new CommandInfo("sniff", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("snore", Position.SLEEPING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("snowball", Position.STANDING, ActSocial.ACMD_do_action, Structs.LVL_IMMORT, 0),
		new CommandInfo("snoop", Position.DEAD, ActWizard::doSnoop, Structs.LVL_GOD, 0),
		new CommandInfo("snuggle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("socials", Position.DEAD, ActInformative::doCommands, 0, SCMD_SOCIALS),
		new CommandInfo("split", Position.SITTING, ActOther::doSplit, 1, 0),
		new CommandInfo("spank", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("spit", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("squeeze", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("stand", Position.RESTING, ActMovement::doStand, 0, 0),
		new CommandInfo("stare", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("stat", Position.DEAD, ActWizard::doStat, Structs.LVL_IMMORT, 0),
		new CommandInfo("steal", Position.STANDING, ActOther::doSteal, 1, 0),
		new CommandInfo("steam", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("stroke", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("strut", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("sulk", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("switch", Position.DEAD, ActWizard::doSwitch, Structs.LVL_GRGOD, 0),
		new CommandInfo("syslog", Position.DEAD, ActWizard::doSyslog, Structs.LVL_IMMORT, 0),
		new CommandInfo("tell", Position.DEAD, ActComm::doTell, 0, 0),
		new CommandInfo("tackle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("take", Position.RESTING, ActItem::doGet, 0, 0),
		new CommandInfo("tango", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("taunt", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("taste", Position.RESTING, ActItem::doEat, 0, SCMD_TASTE),
		new CommandInfo("teleport", Position.DEAD, ActWizard::doTeleport, Structs.LVL_GOD, 0),
		new CommandInfo("thank", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("think", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("thaw", Position.DEAD, ActWizard::doWizutil, Structs.LVL_FREEZE, SCMD_THAW),
		new CommandInfo("title", Position.DEAD, ActOther::doTitle, 0, 0),
		new CommandInfo("tickle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("time", Position.DEAD, ActInformative::doTime, 0, 0),
		new CommandInfo("toggle", Position.DEAD, ActInformative::doToggle, 0, 0),
		new CommandInfo("track", Position.STANDING, Graph::doTrack, 0, 0),
		new CommandInfo("trackthru", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMPL, SCMD_TRACK),
		new CommandInfo("transfer", Position.SLEEPING, ActWizard::doTrans, Structs.LVL_GOD, 0),
		new CommandInfo("twiddle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("typo", Position.DEAD, ActOther::doGenWrite, 0, SCMD_TYPO),
		new CommandInfo("unlock", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_UNLOCK),
		new CommandInfo("ungroup", Position.DEAD, ActOther::doUngroup, 0, 0),
		new CommandInfo("unban", Position.DEAD, Ban::doUnban, Structs.LVL_GRGOD, 0),
		new CommandInfo("unaffect", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_UNAFFECT),
		new CommandInfo("uptime", Position.DEAD, ActWizard::doDate, Structs.LVL_IMMORT, SCMD_UPTIME),
		new CommandInfo("use", Position.SITTING, ActOther::doUse, 1, SCMD_USE),
		new CommandInfo("users", Position.DEAD, ActInformative::doUsers, Structs.LVL_IMMORT, 0),
		new CommandInfo("value", Position.STANDING, ActOther::doNotHere, 0, 0),
		new CommandInfo("version", Position.DEAD, ActInformative::doGenPs, 0, SCMD_VERSION),
		new CommandInfo("visible", Position.RESTING, ActOther::doVisible, 1, 0),
		new CommandInfo("vnum", Position.DEAD, ActWizard::doVnum, Structs.LVL_IMMORT, 0),
		new CommandInfo("vstat", Position.DEAD, ActWizard::doVstat, Structs.LVL_IMMORT, 0),
		new CommandInfo("wake", Position.SLEEPING, ActMovement::doWake, 0, 0),
		new CommandInfo("wave", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("wear", Position.RESTING, ActItem::doWear, 0, 0),
		new CommandInfo("weather", Position.RESTING, ActInformative::doWeather, 0, 0),
		new CommandInfo("who", Position.DEAD, ActInformative::doWho, 0, 0),
		new CommandInfo("whoami", Position.DEAD, ActInformative::doGenPs, 0, SCMD_WHOAMI),
		new CommandInfo("where", Position.RESTING, ActInformative::doWhere, 1, 0),
		new CommandInfo("whisper", Position.RESTING, ActComm::doSpecComm, 0, SCMD_WHISPER),
		new CommandInfo("whine", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("whistle", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("wield", Position.RESTING, ActItem::doWield, 0, 0),
		new CommandInfo("wiggle", Position.STANDING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("wimpy", Position.DEAD, ActOther::doWimpy, 0, 0),
		new CommandInfo("wink", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("withdraw", Position.STANDING, ActOther::doNotHere, 1, 0),
		new CommandInfo("wiznet", Position.DEAD, ActWizard::doWiznet, Structs.LVL_IMMORT, 0),
		new CommandInfo(";", Position.DEAD, ActWizard::doWiznet, Structs.LVL_IMMORT, 0),
		new CommandInfo("wizhelp", Position.SLEEPING, ActInformative::doCommands, Structs.LVL_IMMORT, SCMD_WIZHELP),
		new CommandInfo("wizlist", Position.DEAD, ActInformative::doGenPs, 0, SCMD_WIZLIST),
		new CommandInfo("wizlock", Position.DEAD, ActWizard::doWizlock, Structs.LVL_IMPL, 0),
		new CommandInfo("worship", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("write", Position.STANDING, ActComm::doWrite, 1, 0),
		new CommandInfo("yawn", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("yodel", Position.RESTING, ActSocial.ACMD_do_action, 0, 0),
		new CommandInfo("zreset", Position.DEAD, ActWizard::doZreset, Structs.LVL_GRGOD, 0),
		new CommandInfo("\n", Position.DEAD, null, 0, 0) };
}
