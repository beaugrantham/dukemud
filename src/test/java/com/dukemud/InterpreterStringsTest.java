package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    assertTrue(Interpreter.isAbbrev("n", "north"));
    assertTrue(Interpreter.isAbbrev("NOR", "north"));
    assertFalse(Interpreter.isAbbrev("", "north"));
    assertFalse(Interpreter.isAbbrev("nx", "north"));
  }

  @Test
  void isNumberAcceptsDigitsOnly() {
    assertTrue(Interpreter.isNumber("123"));
    assertFalse(Interpreter.isNumber("12a"));
    assertTrue(Interpreter.isNumber("")); /* as in C: no character is a non-digit */
  }
}
