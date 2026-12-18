package com.dukemud;

/**
 * Traditional DES-based crypt(3), as used by CircleMUD's CRYPT() macro on Unix. (The JDK has no
 * crypt.) Not a CircleMUD file: this stands in for libcrypt.
 *
 * <p>Straightforward bit-array implementation for fidelity, not speed. Output is the 2-character
 * salt followed by 11 characters (13 total), identical to glibc's crypt() for DES salts.
 */
public final class UnixCrypt {
  private UnixCrypt() {}

  private static final String ITOA64 =
      "./0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

  private static final int[] IP = {
    58, 50, 42, 34, 26, 18, 10, 2, 60, 52, 44, 36, 28, 20, 12, 4,
    62, 54, 46, 38, 30, 22, 14, 6, 64, 56, 48, 40, 32, 24, 16, 8,
    57, 49, 41, 33, 25, 17, 9, 1, 59, 51, 43, 35, 27, 19, 11, 3,
    61, 53, 45, 37, 29, 21, 13, 5, 63, 55, 47, 39, 31, 23, 15, 7
  };
  private static final int[] FP = {
    40, 8, 48, 16, 56, 24, 64, 32, 39, 7, 47, 15, 55, 23, 63, 31,
    38, 6, 46, 14, 54, 22, 62, 30, 37, 5, 45, 13, 53, 21, 61, 29,
    36, 4, 44, 12, 52, 20, 60, 28, 35, 3, 43, 11, 51, 19, 59, 27,
    34, 2, 42, 10, 50, 18, 58, 26, 33, 1, 41, 9, 49, 17, 57, 25
  };
  private static final int[] E = {
    32, 1, 2, 3, 4, 5, 4, 5, 6, 7, 8, 9, 8, 9, 10, 11,
    12, 13, 12, 13, 14, 15, 16, 17, 16, 17, 18, 19, 20, 21, 20, 21,
    22, 23, 24, 25, 24, 25, 26, 27, 28, 29, 28, 29, 30, 31, 32, 1
  };
  private static final int[] P = {
    16, 7, 20, 21, 29, 12, 28, 17, 1, 15, 23, 26, 5, 18, 31, 10,
    2, 8, 24, 14, 32, 27, 3, 9, 19, 13, 30, 6, 22, 11, 4, 25
  };
  private static final int[] PC1 = {
    57, 49, 41, 33, 25, 17, 9, 1, 58, 50, 42, 34, 26, 18,
    10, 2, 59, 51, 43, 35, 27, 19, 11, 3, 60, 52, 44, 36,
    63, 55, 47, 39, 31, 23, 15, 7, 62, 54, 46, 38, 30, 22,
    14, 6, 61, 53, 45, 37, 29, 21, 13, 5, 28, 20, 12, 4
  };
  private static final int[] PC2 = {
    14, 17, 11, 24, 1, 5, 3, 28, 15, 6, 21, 10,
    23, 19, 12, 4, 26, 8, 16, 7, 27, 20, 13, 2,
    41, 52, 31, 37, 47, 55, 30, 40, 51, 45, 33, 48,
    44, 49, 39, 56, 34, 53, 46, 42, 50, 36, 29, 32
  };
  private static final int[] SHIFTS = {1, 1, 2, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 1};
  private static final int[][] S = {
    {
      14, 4, 13, 1, 2, 15, 11, 8, 3, 10, 6, 12, 5, 9, 0, 7,
      0, 15, 7, 4, 14, 2, 13, 1, 10, 6, 12, 11, 9, 5, 3, 8,
      4, 1, 14, 8, 13, 6, 2, 11, 15, 12, 9, 7, 3, 10, 5, 0,
      15, 12, 8, 2, 4, 9, 1, 7, 5, 11, 3, 14, 10, 0, 6, 13
    },
    {
      15, 1, 8, 14, 6, 11, 3, 4, 9, 7, 2, 13, 12, 0, 5, 10,
      3, 13, 4, 7, 15, 2, 8, 14, 12, 0, 1, 10, 6, 9, 11, 5,
      0, 14, 7, 11, 10, 4, 13, 1, 5, 8, 12, 6, 9, 3, 2, 15,
      13, 8, 10, 1, 3, 15, 4, 2, 11, 6, 7, 12, 0, 5, 14, 9
    },
    {
      10, 0, 9, 14, 6, 3, 15, 5, 1, 13, 12, 7, 11, 4, 2, 8,
      13, 7, 0, 9, 3, 4, 6, 10, 2, 8, 5, 14, 12, 11, 15, 1,
      13, 6, 4, 9, 8, 15, 3, 0, 11, 1, 2, 12, 5, 10, 14, 7,
      1, 10, 13, 0, 6, 9, 8, 7, 4, 15, 14, 3, 11, 5, 2, 12
    },
    {
      7, 13, 14, 3, 0, 6, 9, 10, 1, 2, 8, 5, 11, 12, 4, 15,
      13, 8, 11, 5, 6, 15, 0, 3, 4, 7, 2, 12, 1, 10, 14, 9,
      10, 6, 9, 0, 12, 11, 7, 13, 15, 1, 3, 14, 5, 2, 8, 4,
      3, 15, 0, 6, 10, 1, 13, 8, 9, 4, 5, 11, 12, 7, 2, 14
    },
    {
      2, 12, 4, 1, 7, 10, 11, 6, 8, 5, 3, 15, 13, 0, 14, 9,
      14, 11, 2, 12, 4, 7, 13, 1, 5, 0, 15, 10, 3, 9, 8, 6,
      4, 2, 1, 11, 10, 13, 7, 8, 15, 9, 12, 5, 6, 3, 0, 14,
      11, 8, 12, 7, 1, 14, 2, 13, 6, 15, 0, 9, 10, 4, 5, 3
    },
    {
      12, 1, 10, 15, 9, 2, 6, 8, 0, 13, 3, 4, 14, 7, 5, 11,
      10, 15, 4, 2, 7, 12, 9, 5, 6, 1, 13, 14, 0, 11, 3, 8,
      9, 14, 15, 5, 2, 8, 12, 3, 7, 0, 4, 10, 1, 13, 11, 6,
      4, 3, 2, 12, 9, 5, 15, 10, 11, 14, 1, 7, 6, 0, 8, 13
    },
    {
      4, 11, 2, 14, 15, 0, 8, 13, 3, 12, 9, 7, 5, 10, 6, 1,
      13, 0, 11, 7, 4, 9, 1, 10, 14, 3, 5, 12, 2, 15, 8, 6,
      1, 4, 11, 13, 12, 3, 7, 14, 10, 15, 6, 8, 0, 5, 9, 2,
      6, 11, 13, 8, 1, 4, 10, 7, 9, 5, 0, 15, 14, 2, 3, 12
    },
    {
      13, 2, 8, 4, 6, 15, 11, 1, 10, 9, 3, 14, 5, 0, 12, 7,
      1, 15, 13, 8, 10, 3, 7, 4, 12, 5, 6, 11, 0, 14, 9, 2,
      7, 11, 4, 1, 9, 12, 14, 2, 0, 6, 10, 13, 15, 3, 5, 8,
      2, 1, 14, 7, 4, 10, 8, 13, 15, 12, 9, 0, 3, 5, 6, 11
    }
  };

  private static int asciiToBin(char c) {
    if (c >= 'a') {
      return c - 'a' + 38;
    }
    if (c >= 'A') {
      return c - 'A' + 12;
    }
    if (c >= '.') {
      return c - '.';
    }
    return 0;
  }

  /** crypt(3): key is the password (first 8 chars used); setting supplies the 2-char salt. */
  public static String crypt(String key, String setting) {
    /*
     * 64 key bits, 1-based bit n of byte i = bit (i*8+n); low bit of each byte is parity (unused)
     */
    int[] kbits = new int[64];
    for (int i = 0; i < 8 && i < key.length(); i++) {
      int c = (key.charAt(i) & 0x7f) << 1;
      for (int j = 0; j < 8; j++) {
        kbits[i * 8 + j] = (c >> (7 - j)) & 1;
      }
    }
    /* key schedule */
    int[] cd = new int[56];
    for (int i = 0; i < 56; i++) {
      cd[i] = kbits[PC1[i] - 1];
    }
    int[][] ks = new int[16][48];
    for (int r = 0; r < 16; r++) {
      for (int s = 0; s < SHIFTS[r]; s++) {
        int c0 = cd[0];
        int d0 = cd[28];
        for (int i = 0; i < 27; i++) {
          cd[i] = cd[i + 1];
          cd[28 + i] = cd[29 + i];
        }
        cd[27] = c0;
        cd[55] = d0;
      }
      for (int i = 0; i < 48; i++) {
        ks[r][i] = cd[PC2[i] - 1];
      }
    }
    /* salt */
    int salt = 0;
    char s0 = setting.length() > 0 ? setting.charAt(0) : '.';
    char s1 = setting.length() > 1 ? setting.charAt(1) : '.';
    salt = asciiToBin(s0) | (asciiToBin(s1) << 6);
    int[] esel = new int[48];
    System.arraycopy(E, 0, esel, 0, 48);
    for (int i = 0; i < 12; i++) {
      if (((salt >> i) & 1) != 0) {
        int t = esel[i];
        esel[i] = esel[i + 24];
        esel[i + 24] = t;
      }
    }
    /* 25 DES encryptions of the zero block */
    int[] block = new int[64];
    for (int iter = 0; iter < 25; iter++) {
      int[] ip = new int[64];
      for (int i = 0; i < 64; i++) {
        ip[i] = block[IP[i] - 1];
      }
      int[] l = new int[32];
      int[] r = new int[32];
      System.arraycopy(ip, 0, l, 0, 32);
      System.arraycopy(ip, 32, r, 0, 32);
      for (int round = 0; round < 16; round++) {
        int[] f = new int[32];
        int[] x = new int[48];
        for (int i = 0; i < 48; i++) {
          x[i] = r[esel[i] - 1] ^ ks[round][i];
        }
        int[] sout = new int[32];
        for (int b = 0; b < 8; b++) {
          int o = b * 6;
          int row = (x[o] << 1) | x[o + 5];
          int col = (x[o + 1] << 3) | (x[o + 2] << 2) | (x[o + 3] << 1) | x[o + 4];
          int v = S[b][row * 16 + col];
          for (int j = 0; j < 4; j++) {
            sout[b * 4 + j] = (v >> (3 - j)) & 1;
          }
        }
        for (int i = 0; i < 32; i++) {
          f[i] = sout[P[i] - 1];
        }
        int[] nr = new int[32];
        for (int i = 0; i < 32; i++) {
          nr[i] = l[i] ^ f[i];
        }
        l = r;
        r = nr;
      }
      int[] pre = new int[64]; /* R16 L16 */
      System.arraycopy(r, 0, pre, 0, 32);
      System.arraycopy(l, 0, pre, 32, 32);
      for (int i = 0; i < 64; i++) {
        block[i] = pre[FP[i] - 1];
      }
    }
    /* 64 bits + 2 pad zero bits -> 11 six-bit groups */
    StringBuilder out = new StringBuilder();
    out.append(s0).append(s1);
    for (int g = 0; g < 11; g++) {
      int v = 0;
      for (int j = 0; j < 6; j++) {
        int bit = g * 6 + j;
        v = (v << 1) | (bit < 64 ? block[bit] : 0);
      }
      out.append(ITOA64.charAt(v));
    }
    return out.toString();
  }
}
