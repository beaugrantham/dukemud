package com.dukemud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.CEnum;
import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flag;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RentCode;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sex;
import com.dukemud.type.Sky;
import com.dukemud.type.Sunlight;
import com.dukemud.type.WearPosition;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** The enums that replace the integer constants of the C headers. */
class TypeEnumsTest {
  private static final Class<?>[] ALL = {
    AffectFlag.class,
    ApplyType.class,
    CharClass.class,
    ConnectionState.class,
    ContainerFlag.class,
    Direction.class,
    ExitFlag.class,
    ItemType.class,
    Liquid.class,
    MobFlag.class,
    ObjExtraFlag.class,
    ObjWearFlag.class,
    PlayerFlag.class,
    Position.class,
    PrefFlag.class,
    RentCode.class,
    RoomFlag.class,
    SectorType.class,
    Sex.class,
    Sky.class,
    Sunlight.class,
    WearPosition.class
  };

  @Test
  void everyConstantHasAUniqueValueAndAnOriginalCName() {
    for (Class<?> c : ALL) {
      Set<Integer> values = new HashSet<>();
      Set<String> names = new HashSet<>();
      for (Object o : c.getEnumConstants()) {
        CEnum e = (CEnum) o;
        assertNotNull(e.cName(), c.getSimpleName());
        assertTrue(values.add(e.value()), c.getSimpleName() + " repeats value " + e.value());
        assertTrue(names.add(e.cName()), c.getSimpleName() + " repeats " + e.cName());
      }
    }
  }

  @Test
  void flagBitsAreConsecutiveAndTheMaskIsOneBit() {
    for (Class<?> c : ALL) {
      if (!Flag.class.isAssignableFrom(c)) {
        continue;
      }
      int expected = 0;
      for (Object o : c.getEnumConstants()) {
        Flag f = (Flag) o;
        assertEquals(expected++, f.bit(), c.getSimpleName() + " " + f);
        assertEquals(1L << f.bit(), f.mask());
      }
    }
  }

  /**
   * NAMES tables end in "\n" and have one entry per flag, as sprintbit() needs. The one exception
   * is the C table itself: preference_bits[] has no name for PRF_DISPAUTO, and the port keeps that.
   */
  @Test
  void flagNameTablesEndWithANewline() throws ReflectiveOperationException {
    for (Class<?> c : ALL) {
      if (!Flag.class.isAssignableFrom(c)) {
        continue;
      }
      Field f = c.getField("NAMES");
      String[] names = (String[]) f.get(null);
      int expected = c.getEnumConstants().length + 1 - (c == PrefFlag.class ? 1 : 0);
      assertEquals(expected, names.length, c.getSimpleName());
      assertEquals("\n", names[names.length - 1], c.getSimpleName());
    }
  }

  @Test
  void directionsAndTheirOpposites() {
    assertEquals(Direction.SOUTH, Direction.NORTH.opposite());
    assertEquals(Direction.NORTH, Direction.SOUTH.opposite());
    assertEquals(Direction.WEST, Direction.EAST.opposite());
    assertEquals(Direction.DOWN, Direction.UP.opposite());
    for (Direction d : Direction.values()) {
      assertSame(d, d.opposite().opposite());
    }
    assertNull(Direction.fromValue(6));
    assertNull(Direction.fromValue(-1));
    assertSame(Direction.WEST, Direction.fromValue(3));
  }

  @Test
  void liquidsKeepTheCTables() {
    assertEquals(16, Liquid.values().length);
    assertEquals(0, Liquid.WATER.value());
    assertSame(Liquid.BEER, Liquid.fromValue(1));
    assertEquals("water", Liquid.WATER.displayName());
    assertEquals("\n", Liquid.NAMES[Liquid.NAMES.length - 1]);
  }

  @Test
  void aNumberThatIsNotALiquidReadsAsWater() {
    assertSame(Liquid.WATER, Liquid.fromValue(99));
    assertSame(Liquid.WATER, Liquid.fromValue(-1));
  }

  @Test
  void aNumberThatIsNotARentCodeReadsAsUndef() {
    assertSame(RentCode.RENTED, RentCode.fromValue(2));
    assertSame(RentCode.UNDEF, RentCode.fromValue(77));
  }

  @Test
  void numbersRoundTripThroughFromValue() {
    for (Sex s : Sex.values()) {
      assertSame(s, Sex.fromValue(s.value()));
    }
    for (Position p : Position.values()) {
      assertSame(p, Position.fromValue(p.value()));
    }
    for (ItemType t : ItemType.values()) {
      assertSame(t, ItemType.fromValue(t.value()));
    }
    for (SectorType t : SectorType.values()) {
      assertSame(t, SectorType.fromValue(t.value()));
    }
  }

  @Test
  void wearPositionLabelsArePaddedLikeTheEquipmentList() {
    assertEquals("<used as light>      ", WearPosition.LIGHT.wornLabel());
    assertEquals("<worn on finger>     ", WearPosition.FINGER_R.wornLabel());
    assertEquals("<worn on finger>     ", WearPosition.FINGER_L.wornLabel());
    assertEquals("<worn around wrist>  ", WearPosition.WRIST_L.wornLabel());
    assertEquals("<held>               ", WearPosition.HOLD.wornLabel());
    for (WearPosition w : WearPosition.values()) {
      assertEquals(21, w.wornLabel().length());
    }
  }
}
