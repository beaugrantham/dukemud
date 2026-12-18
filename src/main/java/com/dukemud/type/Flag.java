package com.dukemud.type;

/**
 * One bit of a C bitvector. {@code value()} is the C #define (1 &lt;&lt; bit), {@code bit()} the
 * bit number, which is also the index of the flag's name in the enum's NAMES table.
 */
public interface Flag extends CEnum {
  int bit();

  default long mask() {
    return 1L << bit();
  }
}
