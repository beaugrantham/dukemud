package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** The argument-parsing helpers of interpreter.c. */
class InterpreterStringsTest {
  @Test
  void matchesCInterpreterHelpers() {
    Golden.assertMatchesC("interp.txt", () -> InterpCheck.main(new String[0]));
  }

  @Test
  void oneArgumentSplitsOffTheFirstWord() {
    StringBuilder first = new StringBuilder();
    String rest = Interpreter.oneArgument("  get all  from chest", first);
    assertEquals("get", first.toString());
    assertEquals("all  from chest", Interpreter.skipSpaces(rest));
  }

  @Test
  void isAbbrevNeedsANonEmptyPrefix() {
    assertEquals(1, Interpreter.isAbbrev("n", "north"));
    assertEquals(1, Interpreter.isAbbrev("NOR", "north"));
    assertEquals(0, Interpreter.isAbbrev("", "north"));
    assertEquals(0, Interpreter.isAbbrev("nx", "north"));
  }

  @Test
  void isNumberAcceptsDigitsOnly() {
    assertEquals(1, Interpreter.isNumber("123"));
    assertEquals(0, Interpreter.isNumber("12a"));
    assertEquals(1, Interpreter.isNumber("")); /* as in C: no character is a non-digit */
  }
}
