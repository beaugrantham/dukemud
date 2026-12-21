package com.dukemud;

import static com.dukemud.Printf.format;
import static com.dukemud.Utils.ALIAS_FILE;
import static com.dukemud.Utils.CRASH_FILE;
import static com.dukemud.Utils.ETEXT_FILE;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.dice;
import static com.dukemud.Utils.getFilename;
import static com.dukemud.Utils.getLine;
import static com.dukemud.Utils.mudTimePassed;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.realTimePassed;
import static com.dukemud.Utils.sprintbit;
import static com.dukemud.Utils.sprinttype;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strnCmp;

import com.dukemud.model.TimeInfoData;
import com.dukemud.type.Direction;
import com.dukemud.type.MobFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;

/** Reference cases; the C equivalent printed golden/utils.txt. */
public class UtilsCheck {
  static void p(String f, Object... a) {
    System.out.println(format(f, a));
  }

  public static void main(String[] args) {
    StringBuilder buf = new StringBuilder();
    String[] a = {"", "abc", "ABC", "abd", "abcd", "Hello", "hello", "hellp", "z", "A"};
    for (String x : a) {
      for (String y : a) {
        p("cmp [%s][%s] %d %d %d", x, y, strCmp(x, y), strnCmp(x, y, 3), strnCmp(x, y, 0));
      }
    }

    CircleRandom.circleSrandom(4242);
    for (int i = 0; i < 10; i++) {
      int r1 = randNumber(1, 6);
      int r2 = randNumber(-5, 5);
      int r3 = randNumber(0, 0); /* C evaluates args in an unspecified order; see ref */
      p("rand %d %d %d", r1, r2, r3);
    }
    for (int i = 0; i < 10; i++) {
      int d1 = dice(3, 6);
      int d2 = dice(0, 6);
      int d3 = dice(2, 0);
      p("dice %d %d %d", d1, d2, d3);
    }
    p("minmax %d %d", MIN(3, -4), MAX(3, -4));

    long[] bits = {0, 1, 2, 5, 0xFFL, 0x80000000L, 1L << 40, 0xFFFFFFFFL, 0x3FFFFFFFL};
    for (long b : bits) {
      int len = sprintbit(b, MobFlag.NAMES, buf, 256);
      p("bit %x %d [%s]", b, len, buf);
      len = sprintbit(b, RoomFlag.NAMES, buf, 20);
      p("bit20 %x %d [%s]", b, len, buf);
      len = sprintbit(b, RoomFlag.NAMES, buf, 1);
      p("bit1 %x %d [%s]", b, len, buf);
    }
    for (int i = 0; i < 12; i++) {
      int len = sprinttype(i, SectorType.NAMES, buf, 256);
      p("type %d %d [%s]", i, len, buf);
      len = sprinttype(i, Direction.NAMES, buf, 4);
      p("type4 %d %d [%s]", i, len, buf);
    }

    long[][] ts = {
      {100000, 0},
      {5000000, 1234},
      {1796854227L, 1700000000L},
      {86400, 86399},
      {123456789, 3},
      {0, 0},
      {3000, 4000}
    };
    for (long[] t : ts) {
      TimeInfoData r = realTimePassed(t[0], t[1]);
      p(
          "real %ld %ld %d %d %d %d",
          t[0], t[1], r.getHours(), r.getDay(), r.getMonth(), r.getYear());
      r = mudTimePassed(t[0], t[1]);
      p("mud %ld %ld %d %d %d %d", t[0], t[1], r.getHours(), r.getDay(), r.getMonth(), r.getYear());
    }
    String[] names = {
      "Duskmoor",
      "zed",
      "Aaron",
      "Eve",
      "Frank",
      "Jim",
      "Kate",
      "Oz",
      "Pam",
      "Tom",
      "Una",
      "Zoe",
      "9lives",
      "_x",
      "BOB"
    };
    int[] modes = {CRASH_FILE, ALIAS_FILE, ETEXT_FILE, 99};
    for (String nm : names) {
      for (int m : modes) {
        int ok = getFilename(buf, 256, m, nm) ? 1 : 0;
        p("fn %s %d %d [%s]", nm, m, ok, ok != 0 ? buf.toString() : "");
      }
      getFilename(buf, 12, CRASH_FILE, nm);
      p("fn12 %s [%s]", nm, buf);
    }
    CFile fl = CFile.fopen(System.getProperty("java.io.tmpdir") + "/utils_getline.txt", "r");
    int lines;
    while ((lines = getLine(fl, buf)) > 0) {
      p("line %d [%s]", lines, buf);
    }
    fl.fclose();
  }
}
