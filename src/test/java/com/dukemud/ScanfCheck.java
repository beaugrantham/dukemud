package com.dukemud;

import static com.dukemud.Printf.format;
import static com.dukemud.Scanf.sscanf;

/** Reference cases; the C equivalent printed golden/scanf.txt. */
public class ScanfCheck {
  static void p(String f, Object... a) {
    System.out.println(format(f, a));
  }

  static String g(Scanf.Result r, int n, boolean isStr) {
    return r.v.size() > n ? String.valueOf(r.v.get(n)) : null;
  }

  static int iv(Scanf.Result r, int n, int dflt) {
    return r.v.size() > n ? r.i(n) : dflt;
  }

  static String sv(Scanf.Result r, int n) {
    return r.v.size() > n ? r.s(n) : "";
  }

  public static void main(String[] args) {
    String[] in = {
      " 3 2 1 ",
      "#5",
      "#12 junk",
      "  12 -3 +4",
      "abc",
      "",
      "  ",
      "7",
      "#",
      "# 9",
      "1d6+2 3d4+5",
      "x"
    };
    for (int k = 0; k < 12; k++) {
      String t = in[k];
      Scanf.Result r = sscanf(t, "#%d");
      p("%d [#%%d] %d", k, r.count);
      if (r.count > 0) {
        p("  %d", r.i(0));
      }
      r = sscanf(t, " %d %d %d ");
      p("%d [3d] %d %d %d %d", k, r.count, iv(r, 0, -77), iv(r, 1, -77), iv(r, 2, -77));
      r = sscanf(t, "%d %d");
      p("%d [2d] %d %d %d", k, r.count, iv(r, 0, -77), iv(r, 1, -77));
      r = sscanf(t, " %d %s %s");
      p("%d [d s s] %d %d [%s][%s]", k, r.count, iv(r, 0, -77), sv(r, 1), sv(r, 2));
      r = sscanf(t, "%s %s %d %c");
      p(
          "%d [s s d c] %d [%s][%s] %d %c",
          k, r.count, sv(r, 0), sv(r, 1), iv(r, 2, -77), r.v.size() > 3 ? r.c(3) : '?');
      r = sscanf(t, " %d %dd%d+%d %dd%d+%d ");
      p(
          "%d [dice] %d %d %d %d %d %d %d %d",
          k,
          r.count,
          iv(r, 0, -77),
          iv(r, 1, -77),
          iv(r, 2, -77),
          iv(r, 3, -77),
          iv(r, 4, -77),
          iv(r, 5, -77),
          iv(r, 6, -77));
      r = sscanf(t, " %hd %hd %d %d ");
      p("%d [hd] %d %d %d", k, r.count, iv(r, 0, -7), iv(r, 1, -7));
      r = sscanf(t, "%ld");
      p("%d [ld] %d %ld", k, r.count, r.v.size() > 0 ? r.l(0) : -7L);
      r = sscanf(t, "%d-%d");
      p("%d [d-d] %d", k, r.count);
    }
    Scanf.Result r = sscanf("99999999999", "%d");
    p("big %d %d", r.count, r.i(0));
    r = sscanf("70000", "%hd");
    p("hd %d %d", r.count, r.i(0));
  }
}
