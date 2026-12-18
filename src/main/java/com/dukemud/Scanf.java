package com.dukemud;

import java.util.ArrayList;
import java.util.List;

/**
 * C scanf-family parsing for Java: sscanf(line, " %d %s %d ", ...) ports as
 *
 * <p>Scanf.Result r = Scanf.sscanf(line, " %d %s %d "); // r.count == sscanf()'s return value
 * r.i(0), r.s(1), r.i(2) // the assigned values, in order
 *
 * <p>Conversions: %d %i %hd %ld %lld %s %c %f %lf %%, literal characters, and whitespace (any run
 * of whitespace in the format matches any run, including none, in the input). %hd stores a
 * (short)-truncated value, as C does. The return count is -1 (EOF) when the input ends before the
 * first conversion, exactly like C.
 */
public final class Scanf {
  private Scanf() {}

  /** Source of characters with one-char pushback (a String or a CFile). */
  public interface Source {
    int get(); /* next char or -1 */

    void unget(int c);
  }

  public static final class Result {
    public int count; /* what scanf returns: items assigned, or -1 for EOF */
    public final List<Object> v = new ArrayList<>();

    public int i(int n) {
      return ((Number) v.get(n)).intValue();
    }

    public long l(int n) {
      return ((Number) v.get(n)).longValue();
    }

    public String s(int n) {
      return (String) v.get(n);
    }

    public char c(int n) {
      return (Character) v.get(n);
    }

    public double f(int n) {
      return ((Number) v.get(n)).doubleValue();
    }
  }

  public static Result sscanf(String str, String fmt) {
    final int[] pos = {0};
    return scan(
        new Source() {
          public int get() {
            return pos[0] < str.length() ? str.charAt(pos[0]++) : -1;
          }

          public void unget(int c) {
            if (c != -1) {
              pos[0]--;
            }
          }
        },
        fmt);
  }

  static boolean isspace(int c) {
    return c == ' ' || (c >= 9 && c <= 13);
  }

  public static Result scan(Source in, String fmt) {
    Result r = new Result();
    int n = fmt.length();
    for (int fi = 0; fi < n; fi++) {
      char f = fmt.charAt(fi);
      if (isspace(f)) {
        int c;
        while ((c = in.get()) != -1 && isspace(c)) {}
        in.unget(c);
        continue;
      }
      if (f != '%') {
        int c = in.get();
        if (c == -1) {
          r.count = r.v.isEmpty() ? -1 : r.v.size();
          return r;
        }
        if (c != f) {
          in.unget(c);
          r.count = r.v.size();
          return r;
        }
        continue;
      }
      fi++;
      if (fi >= n) {
        break;
      }
      while (fi < n && "hlLzjt".indexOf(fmt.charAt(fi)) >= 0 && fmt.charAt(fi) != 'z') {
        fi++;
      }
      /* collect length modifiers for %hd */
      int mstart = fi;
      while (mstart > 0 && "hlLzjt".indexOf(fmt.charAt(mstart - 1)) >= 0) {
        mstart--;
      }
      String mods = fmt.substring(mstart, fi);
      char conv = fmt.charAt(fi);
      switch (conv) {
        case '%':
          {
            int c;
            while ((c = in.get()) != -1 && isspace(c)) {}
            if (c != '%') {
              in.unget(c);
              r.count = c == -1 && r.v.isEmpty() ? -1 : r.v.size();
              return r;
            }
            break;
          }
        case 'd':
        case 'i':
          {
            int c;
            while ((c = in.get()) != -1 && isspace(c)) {}
            if (c == -1) {
              r.count = r.v.isEmpty() ? -1 : r.v.size();
              return r;
            }
            StringBuilder sb = new StringBuilder();
            if (c == '+' || c == '-') {
              sb.append((char) c);
              c = in.get();
            }
            int digits = 0;
            while (c >= '0' && c <= '9') {
              sb.append((char) c);
              digits++;
              c = in.get();
            }
            in.unget(c);
            if (digits == 0) {
              r.count = r.v.size();
              return r;
            }
            long val;
            try {
              val = Long.parseLong(sb.toString().startsWith("+") ? sb.substring(1) : sb.toString());
            } catch (NumberFormatException e) {
              val = sb.charAt(0) == '-' ? Long.MIN_VALUE : Long.MAX_VALUE;
            }
            if (mods.equals("h")) {
              r.v.add((int) (short) val);
            } else if (mods.equals("hh")) {
              r.v.add((int) (byte) val);
            } else if (mods.startsWith("l")) {
              r.v.add(val);
            } else {
              r.v.add((int) val);
            } /* glibc stores the low 32 bits of the strtol result */
            break;
          }
        case 's':
          {
            int c;
            while ((c = in.get()) != -1 && isspace(c)) {}
            if (c == -1) {
              r.count = r.v.isEmpty() ? -1 : r.v.size();
              return r;
            }
            StringBuilder sb = new StringBuilder();
            while (c != -1 && !isspace(c)) {
              sb.append((char) c);
              c = in.get();
            }
            in.unget(c);
            r.v.add(sb.toString());
            break;
          }
        case 'c':
          {
            int c = in.get();
            if (c == -1) {
              r.count = r.v.isEmpty() ? -1 : r.v.size();
              return r;
            }
            r.v.add((char) c);
            break;
          }
        case 'f':
        case 'e':
        case 'g':
          {
            int c;
            while ((c = in.get()) != -1 && isspace(c)) {}
            if (c == -1) {
              r.count = r.v.isEmpty() ? -1 : r.v.size();
              return r;
            }
            StringBuilder sb = new StringBuilder();
            while (c != -1 && ("+-.0123456789eE".indexOf(c) >= 0)) {
              sb.append((char) c);
              c = in.get();
            }
            in.unget(c);
            try {
              r.v.add(Double.parseDouble(sb.toString()));
            } catch (NumberFormatException e) {
              r.count = r.v.size();
              return r;
            }
            break;
          }
        default:
          throw new IllegalArgumentException("Scanf: unsupported conversion %" + conv);
      }
    }
    r.count = r.v.size();
    return r;
  }
}
