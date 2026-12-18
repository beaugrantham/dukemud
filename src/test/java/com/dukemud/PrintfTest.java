package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PrintfTest {
  @Test
  void matchesCLibraryPrintf() {
    Golden.assertMatchesC("printf.txt", () -> PrintfCheck.main(new String[0]));
  }

  @Test
  void commonConversions() {
    assertEquals("[  42][42   ][00042]", Printf.format("[%4d][%-5d][%05d]", 42, 42, 42));
    assertEquals("abc  |  abc", Printf.format("%-5s|%5s", "abc", "abc"));
    assertEquals("100%", Printf.format("%d%%", 100));
  }

  @Test
  void nullStringPrintsNull() {
    assertEquals("[(null)]", Printf.format("[%s]", (Object) null));
  }
}
