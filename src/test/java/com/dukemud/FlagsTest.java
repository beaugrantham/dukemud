package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.Flags;
import com.dukemud.type.RoomFlag;
import org.junit.jupiter.api.Test;

class FlagsTest {
  @Test
  void emptySetHasNothing() {
    Flags<RoomFlag> none = Flags.none();
    assertTrue(none.isEmpty());
    assertEquals(0, none.bits());
    assertFalse(none.has(RoomFlag.DARK));
  }

  @Test
  void bitsAreTheCBitvector() {
    Flags<RoomFlag> f = Flags.of(RoomFlag.DARK, RoomFlag.INDOORS);
    assertEquals((1L << 0) | (1L << 3), f.bits());
    assertEquals(f, Flags.<RoomFlag>fromBits(f.bits()));
  }

  @Test
  void withAndWithoutDoNotChangeTheOriginal() {
    Flags<RoomFlag> a = Flags.of(RoomFlag.DEATH);
    Flags<RoomFlag> b = a.with(RoomFlag.NOMOB);
    assertFalse(a.has(RoomFlag.NOMOB));
    assertTrue(b.has(RoomFlag.DEATH) && b.has(RoomFlag.NOMOB));
    Flags<RoomFlag> c = b.without(RoomFlag.DEATH);
    assertFalse(c.has(RoomFlag.DEATH));
    assertTrue(c.has(RoomFlag.NOMOB));
    assertTrue(b.has(RoomFlag.DEATH));
  }

  @Test
  void hasAnyIsTheCIsSetOfAnOrdMask() {
    Flags<RoomFlag> f = Flags.of(RoomFlag.PRIVATE);
    assertTrue(f.hasAny(RoomFlag.DARK, RoomFlag.PRIVATE));
    assertFalse(f.hasAny(RoomFlag.DARK, RoomFlag.DEATH));
  }

  @Test
  void toggleFlipsOneFlag() {
    Flags<RoomFlag> f = Flags.of(RoomFlag.TUNNEL);
    assertTrue(f.toggled(RoomFlag.DARK).has(RoomFlag.DARK));
    assertFalse(f.toggled(RoomFlag.TUNNEL).has(RoomFlag.TUNNEL));
    assertEquals(f, f.toggled(RoomFlag.DARK).toggled(RoomFlag.DARK));
  }

  @Test
  void unionDifferenceAndIntersection() {
    Flags<RoomFlag> a = Flags.of(RoomFlag.DARK, RoomFlag.DEATH);
    Flags<RoomFlag> b = Flags.of(RoomFlag.DEATH, RoomFlag.NOMOB);
    assertEquals(Flags.of(RoomFlag.DARK, RoomFlag.DEATH, RoomFlag.NOMOB), a.with(b));
    assertEquals(Flags.of(RoomFlag.DARK), a.without(b));
    assertTrue(a.intersects(b));
    assertFalse(Flags.of(RoomFlag.DARK).intersects(Flags.of(RoomFlag.NOMOB)));
  }

  @Test
  void noneIsShared() {
    assertSame(Flags.<RoomFlag>none(), Flags.<RoomFlag>none());
  }
}
