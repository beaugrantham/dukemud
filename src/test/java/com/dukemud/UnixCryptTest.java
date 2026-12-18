package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UnixCryptTest {
  /** {password, salt, hash}: the hashes are what libcrypt's crypt(3) returns. */
  private static final String[][] LIBCRYPT = {
    {"password", "ab", "abJnggxhB/yWI"},
    {"password", "Xy", "Xy2PtsPf0839Y"},
    {"password", "./", "./xZjzHv5vzVE"},
    {"password", "12", "12CsGd8FRcMSM"},
    {"letmein", "ab", "abN/qM.L/H8EQ"},
    {"letmein", "Xy", "Xyogirzfs9m4."},
    {"letmein", "./", "./2ENiGTIs0s."},
    {"letmein", "12", "12ucs96yk8OMA"},
    {"a", "ab", "abxxB7HlIeckU"},
    {"a", "Xy", "XyZeki8/Nfg.E"},
    {"a", "./", "./xT2u5QYaHcU"},
    {"a", "12", "121PRpnQMYV3k"},
    {"longerthaneight", "ab", "abNyxOnyxSgjw"},
    {"longerthaneight", "Xy", "Xy85q7XZycXzE"},
    {"longerthaneight", "./", "./haKoGjqSo/Y"},
    {"longerthaneight", "12", "12ppW47VUnYL."},
    {"12345678", "ab", "ab1iBa.N.U2C6"},
    {"12345678", "Xy", "XyI8/B3TjQqJg"},
    {"12345678", "./", "./qw5JW./79Vg"},
    {"12345678", "12", "12yJ.Of/NQ.Pk"},
    {"tiny pw", "ab", "abyR3CIjdkKQY"},
    {"tiny pw", "Xy", "Xya0SSnneP4RQ"},
    {"tiny pw", "./", "./A/HsQrbIHFo"},
    {"tiny pw", "12", "12fv/AgdT.6Pk"},
    {"", "ab", "abmF1QH4PEr.E"},
    {"", "Xy", "Xy6BRO1hsVwb."},
    {"", "./", "./Una9Fi.seRo"},
    {"", "12", "12UFlHxel6uMM"},
  };

  @Test
  void matchesLibcrypt() {
    for (String[] c : LIBCRYPT) {
      assertEquals(c[2], UnixCrypt.crypt(c[0], c[1]), "crypt(\"" + c[0] + "\", \"" + c[1] + "\")");
    }
  }

  @Test
  void onlyTheFirstEightCharactersCount() {
    assertEquals(UnixCrypt.crypt("12345678", "ab"), UnixCrypt.crypt("123456789xyz", "ab"));
  }
}
