package com.dukemud.model;

import static com.dukemud.Structs.NUM_WEARS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.Flags;
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.WearPosition;
import org.junit.jupiter.api.Test;

class CharDataTest {
  @Test
  void listPointersAreLinkedThroughAccessors() {
    CharData a = new CharData();
    CharData b = new CharData();
    CharData c = new CharData();
    a.setNext(b);
    a.setNextInRoom(c);
    a.setNextFighting(b);
    a.setMaster(c);
    assertSame(b, a.getNext());
    assertSame(c, a.getNextInRoom());
    assertSame(b, a.getNextFighting());
    assertSame(c, a.getMaster());
    assertNull(b.getNext());
    assertNull(a.getDesc());
    assertNull(a.getFollowers());
    assertNull(a.getCarrying());
    assertNull(a.getAffected());
  }

  @Test
  void inventoryDescriptorFollowersAndAffectsAreStored() {
    CharData ch = new CharData();
    ObjData sword = new ObjData();
    DescriptorData d = new DescriptorData();
    FollowType f = new FollowType();
    AffectedType af = new AffectedType();
    ch.setCarrying(sword);
    ch.setDesc(d);
    ch.setFollowers(f);
    ch.setAffected(af);
    assertSame(sword, ch.getCarrying());
    assertSame(d, ch.getDesc());
    assertSame(f, ch.getFollowers());
    assertSame(af, ch.getAffected());
  }

  @Test
  void roomNumberAndMobRnumAndPlayerFilePosition() {
    CharData ch = new CharData();
    ch.setInRoom(3014);
    ch.setMobRnum(17);
    ch.setPfilepos(4);
    assertEquals(3014, ch.getInRoom());
    assertEquals(17, ch.getMobRnum());
    assertEquals(4, ch.getPfilepos());
  }

  @Test
  void subStructsExistAndAreReplaceable() {
    CharData ch = new CharData();
    assertNotNull(ch.getPlayer());
    assertNotNull(ch.getRealAbils());
    assertNotNull(ch.getAffAbils());
    assertNotNull(ch.getPoints());
    assertNotNull(ch.getCharSpecials());
    assertNotNull(ch.getMobSpecials());
    CharPointData p = new CharPointData();
    ch.setPoints(p);
    assertSame(p, ch.getPoints());
  }

  @Test
  void shortcutAccessorsReadAndWriteTheSubStructs() {
    CharData ch = new CharData();
    ch.setHit(42);
    ch.setGold(1000);
    ch.setLevel(30);
    ch.setPcName("Tester");
    ch.setPos(Position.SITTING);
    assertEquals(42, ch.getHit());
    assertEquals(42, ch.getPoints().getHit());
    assertEquals(1000, ch.getPoints().getGold());
    assertEquals(30, ch.getLevel());
    assertEquals("Tester", ch.getPlayer().getName());
    assertEquals("Tester", ch.getPcName());
    assertEquals(Position.SITTING, ch.getPos());
  }

  @Test
  void equipmentBySlotNumberAndByPosition() {
    CharData ch = new CharData();
    ObjData ring = new ObjData();
    ObjData torch = new ObjData();
    assertEquals(NUM_WEARS, ch.getEquipment().length);
    ch.setEq(1, ring);
    ch.setEq(WearPosition.LIGHT, torch);
    assertSame(ring, ch.getEq(1));
    assertSame(ring, ch.getEq(WearPosition.FINGER_R));
    assertSame(torch, ch.getEq(0));
    assertSame(torch, ch.getEquipment()[0]);
    assertNull(ch.getEq(2));
  }

  @Test
  void wholeEquipmentArrayCanBeReplaced() {
    CharData ch = new CharData();
    ObjData[] eq = new ObjData[NUM_WEARS];
    eq[5] = new ObjData();
    ch.setEquipment(eq);
    assertSame(eq[5], ch.getEq(5));
  }

  @Test
  void mobAndPlayerAreToldApartByTheActWord() {
    CharData ch = new CharData();
    assertFalse(ch.isNpc());
    ch.mobFlags(Flags.of(MobFlag.ISNPC));
    assertTrue(ch.isNpc());
  }
}
