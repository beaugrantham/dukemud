package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class GameTest {
  @AfterEach
  void startOver() {
    Game.reset();
  }

  @Test
  void aNewGameIsEmpty() {
    assertNull(Game.game.world);
    assertNull(Game.game.characterList);
    assertEquals(0, Game.game.topOfWorld);
  }

  @Test
  void resetReplacesTheState() {
    GameState before = Game.game;
    Game.game.topOfWorld = 42;
    Game.reset();
    assertNotSame(before, Game.game);
    assertEquals(0, Game.game.topOfWorld);
  }
}
