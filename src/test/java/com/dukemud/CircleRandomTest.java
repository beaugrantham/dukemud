package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CircleRandomTest {
  @Test
  void sameSequenceAsTheCGenerator() {
    Golden.assertMatchesC("random.txt", () -> RandomCheck.main(new String[0]));
  }

  @Test
  void sameSeedSameSequence() {
    CircleRandom.circleSrandom(4242);
    long a = CircleRandom.circleRandom();
    long b = CircleRandom.circleRandom();
    CircleRandom.circleSrandom(4242);
    assertEquals(a, CircleRandom.circleRandom());
    assertEquals(b, CircleRandom.circleRandom());
  }

  @Test
  void randNumberStaysInRange() {
    CircleRandom.circleSrandom(7);
    for (int i = 0; i < 1000; i++) {
      int n = Utils.randNumber(3, 9);
      assertTrue(n >= 3 && n <= 9, "randNumber(3, 9) gave " + n);
    }
    assertEquals(5, Utils.randNumber(5, 5));
  }

  @Test
  void diceSumsStayInRange() {
    CircleRandom.circleSrandom(11);
    for (int i = 0; i < 1000; i++) {
      int n = Utils.dice(3, 6);
      assertTrue(n >= 3 && n <= 18, "dice(3, 6) gave " + n);
    }
  }
}
