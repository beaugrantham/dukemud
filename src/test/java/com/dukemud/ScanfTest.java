package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ScanfTest {
  @Test
  void matchesCLibrarySscanf() {
    Golden.assertMatchesC("scanf.txt", () -> ScanfCheck.main(new String[0]));
  }

  @Test
  void readsNumbersAndWords() {
    Scanf.Result r = Scanf.sscanf("12 abc", "%d %s");
    assertEquals(2, r.count);
    assertEquals(12, r.i(0));
    assertEquals("abc", r.s(1));
  }
}
