package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandRegistryTest {
  @Test
  void hasTheCommandsOfTheCTable() {
    assertEquals(310, CommandRegistry.ALL.size());
  }

  @Test
  void rowsKnowTheirIndex() {
    for (int i = 0; i < CommandRegistry.ALL.size(); i++) {
      assertEquals(i, CommandRegistry.get(i).index());
    }
  }

  @Test
  void findMatchesTheWholeName() {
    Command north = CommandRegistry.find("north");
    assertNotNull(north);
    assertEquals("north", north.name());
    assertTrue(north.isMove());
    assertNull(CommandRegistry.find("nort"));
  }

  @Test
  void lookupTakesTheFirstRowThatStartsWithWhatWasTyped() {
    assertEquals("north", CommandRegistry.lookup("n", 1).name());
    assertEquals("east", CommandRegistry.lookup("e", 1).name());
    assertEquals("kill", CommandRegistry.lookup("kil", 1).name());
    assertSame(CommandRegistry.find("look"), CommandRegistry.lookup("look", 1));
  }

  @Test
  void lookupHidesCommandsAboveTheCharactersLevel() {
    assertNull(CommandRegistry.lookup("shutdown", 1));
    assertNull(CommandRegistry.lookup("shutdown", Structs.LVL_IMPL - 1));
    assertEquals("shutdown", CommandRegistry.lookup("shutdown", Structs.LVL_IMPL).name());
    assertNull(CommandRegistry.lookup("nosuchcommand", Structs.LVL_IMPL));
  }
}
