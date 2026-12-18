package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class UtilsTest {
  @Test
  void matchesCUtils() throws IOException {
    // UtilsCheck reads this file through get_line(); the C reference read the same bytes.
    Path file = Path.of(System.getProperty("java.io.tmpdir"), "utils_getline.txt");
    Files.write(
        file,
        "* comment\n\nfirst line\r\n*another\n  indented\nlast no newline"
            .getBytes(StandardCharsets.ISO_8859_1));
    Golden.assertMatchesC("utils.txt", () -> UtilsCheck.main(new String[0]));
  }

  @Test
  void caseInsensitiveComparisons() {
    assertEquals(0, Utils.strCmp("Hello", "hELLO"));
    assertTrue(Utils.strCmp("apple", "Banana") < 0);
    assertEquals(0, Utils.strnCmp("Hello world", "hELLO there", 5));
  }

  @Test
  void capitalizesTheFirstLetter() {
    assertEquals("Sword", Utils.CAP("sword"));
  }

  @Test
  void bitHelpers() {
    assertEquals(0b101, Utils.SET_BIT(0b001, 0b100));
    assertEquals(0b001, Utils.REMOVE_BIT(0b101, 0b100));
    assertEquals(0b100, Utils.TOGGLE_BIT(0b000, 0b100));
    assertTrue(Utils.IS_SET(0b110, 0b100));
  }

  @Test
  void aAndAn() {
    assertEquals("an", Utils.AN("orc"));
    assertEquals("a", Utils.AN("dog"));
  }
}
