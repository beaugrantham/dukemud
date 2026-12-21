package com.dukemud;

import static com.dukemud.Interpreter.anyOneArg;
import static com.dukemud.Interpreter.deleteDoubledollar;
import static com.dukemud.Interpreter.fillWord;
import static com.dukemud.Interpreter.halfChop;
import static com.dukemud.Interpreter.isAbbrev;
import static com.dukemud.Interpreter.isNumber;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.oneWord;
import static com.dukemud.Interpreter.reservedWord;
import static com.dukemud.Interpreter.searchBlock;
import static com.dukemud.Interpreter.twoArguments;
import static com.dukemud.Printf.format;

/** Reference cases; the C equivalent printed golden/interp.txt. */
public class InterpCheck {
  static void p(String f, Object... a) {
    System.out.println(format(f, a));
  }

  static void show(String tag, Object a, Object b, Object c) {
    p("%s [%s] [%s] [%s]", tag, a, b, c);
  }

  public static void main(String[] x) {
    String[] args = {
      "  The  quick brown",
      "in the \"x y\" z",
      "",
      "   ",
      "from",
      "with fox",
      "A",
      "\"quoted words\" rest",
      "  all   me",
      "To  TO to",
      "x\ty\nz",
      "a\"b c\""
    };
    for (String a : args) {
      StringBuilder b1 = new StringBuilder();
      StringBuilder b2 = new StringBuilder();
      String r;
      r = oneArgument(a, b1);
      show("one_argument", b1, r, "");
      r = oneWord(a, b1);
      show("one_word", b1, r, "");
      r = anyOneArg(a, b1);
      show("any_one_arg", b1, r, "");
      r = twoArguments(a, b1, b2);
      show("two_arguments", b1, b2, r);
      halfChop(a, b1, b2);
      show("half_chop", b1, b2, "");
      p("fill %d reserved %d number %d", fillWord(a), reservedWord(a), isNumber(a) ? 1 : 0);
    }
    String[][] ab = {
      {"n", "north"},
      {"", "north"},
      {"north", "n"},
      {"NOR", "north"},
      {"x", ""},
      {"north", "north"},
      {"nx", "north"}
    };
    for (String[] t : ab) {
      p("is_abbrev %s %s %d", t[0], t[1], isAbbrev(t[0], t[1]) ? 1 : 0);
    }
    String[] list = {"north", "east", "south", "west", "up", "down", "\n"};
    String[] t = {"north", "NORTH", "no", "n", "e", "", "!north", "dow", "downx", "w", "zzz"};
    for (String s : t) {
      p(
          "search_block %s exact=%d inexact=%d",
          s, searchBlock(s, list, true), searchBlock(s, list, false));
    }
    String[] d = {"no dollars", "a$$b", "$$$", "$$$$", "x$y$$z", "", "$", "end$$"};
    for (String s : d) {
      p("dd [%s]", deleteDoubledollar(s));
    }
  }
}
