package com.dukemud.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.ExitFlag;
import com.dukemud.type.RoomFlag;
import org.junit.jupiter.api.Test;

class RoomDataTest {
  @Test
  void contentsAndPeopleAreStoredThroughAccessors() {
    RoomData room = new RoomData();
    ObjData o = new ObjData();
    CharData ch = new CharData();
    assertNull(room.getContents());
    assertNull(room.getPeople());
    room.setContents(o);
    room.setPeople(ch);
    assertSame(o, room.getContents());
    assertSame(ch, room.getPeople());
  }

  @Test
  void roomFlagsCanBeSetAndRemoved() {
    RoomData room = new RoomData();
    assertFalse(room.isFlagged(RoomFlag.DARK));
    room.setFlag(RoomFlag.DARK, RoomFlag.DEATH);
    assertTrue(room.isFlagged(RoomFlag.DARK));
    assertTrue(room.isFlagged(RoomFlag.DEATH));
    room.removeFlag(RoomFlag.DARK);
    assertFalse(room.isFlagged(RoomFlag.DARK));
    assertTrue(room.isFlagged(RoomFlag.DEATH));
  }

  @Test
  void exitFlagsLiveInTheExitInfoWord() {
    RoomDirectionData exit = new RoomDirectionData();
    exit.setToRoom(3005);
    exit.setFlag(ExitFlag.ISDOOR, ExitFlag.CLOSED);
    assertTrue(exit.isFlagged(ExitFlag.CLOSED));
    assertFalse(exit.isFlagged(ExitFlag.LOCKED));
    exit.toggleFlag(ExitFlag.LOCKED);
    exit.removeFlag(ExitFlag.CLOSED);
    assertTrue(exit.isFlagged(ExitFlag.LOCKED));
    assertFalse(exit.isFlagged(ExitFlag.CLOSED));
    assertEquals(3005, exit.getToRoom());
    assertEquals(ExitFlag.ISDOOR.mask() | ExitFlag.LOCKED.mask(), exit.getExitInfo());
  }
}
