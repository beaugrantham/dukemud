// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): random.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: random.c                                      Part of CircleMUD *
// *  Usage: pseudo-random number generator                                  *
// ************************************************************************ */
//

package com.dukemud;

/**
 * Port of CircleMUD 3.1 random.c (Park-Miller "minimal standard" generator). Named CircleRandom to
 * avoid any confusion with java.util.Random. Bit-for-bit compatible with the C version, including
 * its int wrap-around: the same seed yields the same sequence.
 */
public final class CircleRandom {
  private CircleRandom() {}

  private static final long m = 2147483647L; /* (unsigned long)2147483647 */
  private static final long q = 127773L; /* (unsigned long)127773 */
  private static final long a = 16807L; /* (unsigned int)16807 */
  private static final long r = 2836L; /* (unsigned int)2836 */

  /* static unsigned long seed; */
  private static long seed;

  public static void circleSrandom(long initialSeed) {
    seed = initialSeed;
  }

  /* unsigned long circle_random(void) */
  public static long circleRandom() {
    int lo;
    int hi;
    int test;

    hi = (int) (seed / q);
    lo = (int) (seed % q);
    test = (int) (a * lo - r * hi); /* unsigned int arithmetic, stored in an int */
    if (test > 0) {
      seed = test;
    } else {
      seed = test + m;
    }
    return seed;
  }
}
