package com.dukemud.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.dukemud.type.ItemType;
import org.junit.jupiter.api.Test;

class ObjDataTest {
  @Test
  void ownerAndListPointersAreStoredThroughAccessors() {
    ObjData bag = new ObjData();
    ObjData coin = new ObjData();
    ObjData gem = new ObjData();
    CharData ch = new CharData();
    bag.setContains(coin);
    coin.setInObj(bag);
    coin.setNextContent(gem);
    gem.setInObj(bag);
    bag.setNext(gem);
    bag.setCarriedBy(ch);
    bag.setWornBy(ch);
    bag.setInRoom(3001);
    assertSame(coin, bag.getContains());
    assertSame(bag, coin.getInObj());
    assertSame(gem, coin.getNextContent());
    assertSame(gem, bag.getNext());
    assertSame(ch, bag.getCarriedBy());
    assertSame(ch, bag.getWornBy());
    assertEquals(3001, bag.getInRoom());
    assertNull(gem.getNextContent());
    assertNull(gem.getContains());
  }

  @Test
  void dataFieldsReadBackWhatWasWritten() {
    ObjData o = new ObjData();
    o.setName("sword long");
    o.setType(ItemType.WEAPON);
    o.setWeight(12);
    o.setCost(500);
    o.setTimer(3);
    assertEquals("sword long", o.getName());
    assertEquals(ItemType.WEAPON, o.getType());
    assertEquals(12, o.getWeight());
    assertEquals(500, o.getCost());
    assertEquals(3, o.getTimer());
  }

  @Test
  void valuesAreIndexedAndShareTheFlagStruct() {
    ObjData o = new ObjData();
    o.setVal(0, 7);
    o.setVal(3, 9);
    assertEquals(7, o.getVal(0));
    assertEquals(9, o.getVal(3));
    assertEquals(7, o.getObjFlags().getValue(0));
    assertEquals(4, o.getObjFlags().getValue().length);
  }

  @Test
  void everyObjectStartsWithEmptyAffectSlots() {
    ObjData o = new ObjData();
    assertEquals(6, o.getAffected().length);
    assertEquals(0, o.getAffected(5).getModifier());
  }
}
