package com.dukemud;

/** Reference cases; the C equivalent printed golden/random.txt. */
public class RandomCheck {
  public static void main(String[] a) {
    long[] seeds = {1, 12345, 1796854227L, 2147483646L, 127773, 0};
    for (long sd : seeds) {
      CircleRandom.circleSrandom(sd);
      for (int i = 0; i < 20; i++) {
        System.out.println(sd + " " + CircleRandom.circleRandom());
      }
    }
    CircleRandom.circleSrandom(1796854227L);
    for (int i = 0; i < 100000; i++) {
      CircleRandom.circleRandom();
    }
    System.out.println("after100k " + CircleRandom.circleRandom());
  }
}
