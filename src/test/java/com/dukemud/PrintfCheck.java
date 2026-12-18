package com.dukemud;

import static com.dukemud.Printf.format;

/** Reference cases; the C equivalent printed golden/printf.txt. */
public class PrintfCheck {
  static void p(String s) {
    System.out.println(s);
  }

  public static void main(String[] a) {
    p(format("[%s]", "abc"));
    p(format("[%5s][%-5s][%.2s][%5.1s][%-8.3s]", "abcdef", "ab", "abcdef", "xyz", "abcdef"));
    p(format("[%d][%5d][%-5d][%05d][%+d][% d][%+5d][%-+5d]", 42, 42, 42, 42, 42, 42, 42, 42));
    p(format("[%d][%5d][%-5d][%05d][%+d][% d]", -42, -42, -42, -42, -42, -42));
    p(format("[%i][%ld][%lld][%hd]", 7, 1234567890123L, 123456789012345L, (short) 70000));
    p(format("[%.3d][%5.3d][%-6.2d][%.0d][%5.0d]", 5, 5, 5, 0, 0));
    p(format("[%c][%3c][%-3c]", 'x', 'y', 'z'));
    p(format("[%%][%5%]"));
    p(format("[%u][%x][%X][%o][%#x][%#o][%08x]", 42, 255, 255, 8, 255, 8, 255));
    p(format("[%u][%x]", -1, -1));
    p(
        format(
            "[%f][%.2f][%8.3f][%-8.1f][%+.1f][%08.2f][%.0f]",
            3.14159, 3.14159, 3.14159, 3.14159, 3.14159, -3.14159, 2.5));
    p(format("[%.1f][%.1f][%.1f]", 0.25, 0.35, 99.95));
    p(format("[%*d][%-*d][%.*s][%*s]", 6, 42, 6, 42, 2, "abcdef", 5, "ab"));
    p(format("[%-15.15s :: ]", "Dec  9 21:55:12"));
    p(format("[%3d%%]", 50));
    p(format("[%s][%10s]", null, "x"));
    p(format("[%-20s%s]", "name", "rest"));
    p(format("[%2d][%-3d][%03d]", 123, 1234, 7));
  }
}
