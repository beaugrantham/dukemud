package com.dukemud;

/**
 * C printf-family formatting for Java, so that CircleMUD's format strings can be ported unchanged:
 * send_to_char(ch, "%s has %d hp\r\n", ...) etc.
 *
 * <p>Supported: flags "-+ #0", width and precision (including '*'), length modifiers hh h l ll z j
 * t L (accepted and ignored), conversions d i u o x X c s p f F %. (%e/%g are not used by CircleMUD
 * and throw.) Integer arguments may be Integer/Long/Short/Byte/Character; Strings may be null
 * ("(null)"). "%u/%x/%o" of a negative Integer treat it as a 32-bit unsigned value, of a Long as
 * 64-bit.
 */
public final class Printf {
  private Printf() {}

  public static String format(String fmt, Object... args) {
    StringBuilder out = new StringBuilder();
    int ai = 0;
    int n = fmt.length();
    for (int i = 0; i < n; i++) {
      char c = fmt.charAt(i);
      if (c != '%') {
        out.append(c);
        continue;
      }
      i++;
      if (i >= n) {
        out.append('%');
        break;
      }
      boolean left = false;
      boolean plus = false;
      boolean space = false;
      boolean alt = false;
      boolean zero = false;
      for (; i < n; i++) {
        char f = fmt.charAt(i);
        if (f == '-') {
          left = true;
        } else if (f == '+') {
          plus = true;
        } else if (f == ' ') {
          space = true;
        } else if (f == '#') {
          alt = true;
        } else if (f == '0') {
          zero = true;
        } else {
          break;
        }
      }
      int width = 0;
      if (i < n && fmt.charAt(i) == '*') {
        width = ((Number) args[ai++]).intValue();
        if (width < 0) {
          left = true;
          width = -width;
        }
        i++;
      } else {
        while (i < n && Character.isDigit(fmt.charAt(i))) {
          width = width * 10 + (fmt.charAt(i++) - '0');
        }
      }
      int prec = -1;
      if (i < n && fmt.charAt(i) == '.') {
        i++;
        prec = 0;
        if (i < n && fmt.charAt(i) == '*') {
          prec = ((Number) args[ai++]).intValue();
          i++;
        } else {
          while (i < n && Character.isDigit(fmt.charAt(i))) {
            prec = prec * 10 + (fmt.charAt(i++) - '0');
          }
        }
      }
      while (i < n && "hlLzjt".indexOf(fmt.charAt(i)) >= 0) {
        i++;
      }
      if (i >= n) {
        break;
      }
      char conv = fmt.charAt(i);
      String body;
      String prefix = "";
      boolean numeric = false;
      switch (conv) {
        case '%':
          out.append('%');
          continue;
        case 'd':
        case 'i':
          {
            long v = toLong(args[ai++]);
            numeric = true;
            String digits =
                v == Long.MIN_VALUE ? "9223372036854775808" : Long.toString(Math.abs(v));
            if (prec == 0 && v == 0) {
              digits = "";
            }
            while (prec > digits.length()) {
              digits = "0" + digits;
            }
            prefix = v < 0 ? "-" : plus ? "+" : space ? " " : "";
            body = digits;
            break;
          }
        case 'u':
        case 'o':
        case 'x':
        case 'X':
          {
            Object o = args[ai++];
            long v = toLong(o);
            boolean wide = o instanceof Long;
            if (!wide) {
              v &= 0xFFFFFFFFL;
            }
            numeric = true;
            String digits =
                conv == 'u'
                    ? Long.toUnsignedString(v)
                    : conv == 'o' ? Long.toOctalString(v) : Long.toHexString(v);
            if (conv == 'X') {
              digits = digits.toUpperCase();
            }
            if (prec == 0 && v == 0) {
              digits = "";
            }
            while (prec > digits.length()) {
              digits = "0" + digits;
            }
            if (alt && v != 0) {
              if (conv == 'o' && !digits.startsWith("0")) {
                digits = "0" + digits;
              } else if (conv == 'x') {
                prefix = "0x";
              } else if (conv == 'X') {
                prefix = "0X";
              }
            }
            body = digits;
            break;
          }
        case 'c':
          {
            Object o = args[ai++];
            body =
                String.valueOf(
                    o instanceof Character ? (char) (Character) o : (char) ((Number) o).intValue());
            break;
          }
        case 's':
          {
            Object o = args[ai++];
            String s = o == null ? "(null)" : o.toString();
            if (prec >= 0 && prec < s.length()) {
              s = s.substring(0, prec);
            }
            body = s;
            break;
          }
        case 'p':
          {
            Object o = args[ai++];
            body = o == null ? "(nil)" : "0x" + Integer.toHexString(System.identityHashCode(o));
            break;
          }
        case 'f':
        case 'F':
          {
            double v = ((Number) args[ai++]).doubleValue();
            numeric = true;
            /* C rounds the exact binary value (ties-to-even); BigDecimal(double) is exact. */
            String s;
            if (Double.isNaN(v) || Double.isInfinite(v)) {
              s = Double.isNaN(v) ? "nan" : "inf";
            } else {
              s =
                  new java.math.BigDecimal(Math.abs(v))
                      .setScale(prec < 0 ? 6 : prec, java.math.RoundingMode.HALF_EVEN)
                      .toPlainString();
              if (alt && prec == 0) {
                s += ".";
              }
            }
            prefix = (v < 0 || (v == 0 && 1 / v < 0)) ? "-" : plus ? "+" : space ? " " : "";
            body = s;
            break;
          }
        case 'e':
        case 'E':
        case 'g':
        case 'G':
          throw new IllegalArgumentException(
              "Printf: %" + conv + " is not used by CircleMUD and not supported");
        default:
          out.append('%').append(conv);
          continue;
      }
      int len = prefix.length() + body.length();
      if (len >= width) {
        out.append(prefix).append(body);
      } else if (left) {
        out.append(prefix).append(body);
        pad(out, ' ', width - len);
      } else if (zero
          && numeric
          && !(prec >= 0
              && conv != 'f'
              && conv != 'F'
              && conv != 'e'
              && conv != 'E'
              && conv != 'g'
              && conv != 'G')) {
        out.append(prefix);
        pad(out, '0', width - len);
        out.append(body);
      } else {
        pad(out, ' ', width - len);
        out.append(prefix).append(body);
      }
    }
    return out.toString();
  }

  private static void pad(StringBuilder sb, char c, int n) {
    for (int i = 0; i < n; i++) {
      sb.append(c);
    }
  }

  private static long toLong(Object o) {
    if (o instanceof Character) {
      return (Character) o;
    }
    return ((Number) o).longValue();
  }
}
