package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Compares the output of a reference program (a *Check class here) with the output the real
 * CircleMUD 3.1 C code printed for the same cases. The golden files in src/test/resources/golden
 * were produced by small C programs built against the original CircleMUD sources (or, for printf
 * and sscanf, the C library), so the expected values come from C and not from this port.
 */
final class Golden {
  private Golden() {}

  /** Everything the runnable prints to System.out, as lines. */
  static List<String> capture(Runnable main) {
    PrintStream saved = System.out;
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.ISO_8859_1)) {
      System.setOut(out);
      main.run();
    } finally {
      System.setOut(saved);
    }
    return lines(bytes.toString(StandardCharsets.ISO_8859_1));
  }

  static List<String> golden(String name) {
    try (InputStream in = Golden.class.getResourceAsStream("/golden/" + name)) {
      if (in == null) {
        throw new IllegalStateException("missing golden file " + name);
      }
      return lines(new String(in.readAllBytes(), StandardCharsets.ISO_8859_1));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /** Fails with the first differing line, then the whole output, if the two differ. */
  static void assertMatchesC(String goldenName, Runnable main) {
    List<String> expected = golden(goldenName);
    List<String> actual = capture(main);
    for (int i = 0; i < Math.min(expected.size(), actual.size()); i++) {
      assertEquals(expected.get(i), actual.get(i), goldenName + " line " + (i + 1));
    }
    assertEquals(expected.size(), actual.size(), goldenName + " number of lines");
  }

  private static List<String> lines(String text) {
    String t = text.endsWith("\n") ? text.substring(0, text.length() - 1) : text;
    return t.isEmpty() ? List.of() : Arrays.asList(t.split("\n", -1));
  }
}
