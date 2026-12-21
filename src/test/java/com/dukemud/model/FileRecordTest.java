package com.dukemud.model;

import static com.dukemud.Structs.newFileBuffer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.RentCode;
import java.nio.ByteBuffer;
import org.junit.jupiter.api.Test;

/** The binary records are read and written at fixed offsets (64-bit Linux layout). */
class FileRecordTest {
  @Test
  void affectedTypeUsesTwentyFourBytes() {
    AffectedType a = new AffectedType();
    a.setType(36);
    a.setDuration(12);
    a.setModifier(-3);
    a.setLocation(ApplyType.STR);
    a.flags(com.dukemud.type.Flags.of(AffectFlag.BLIND));
    ByteBuffer b = newFileBuffer(2 * AffectedType.SIZE);
    a.write(b, AffectedType.SIZE);
    assertEquals(24, AffectedType.SIZE);
    assertEquals(36, b.getShort(AffectedType.SIZE));
    assertEquals(12, b.getShort(AffectedType.SIZE + 2));
    assertEquals(-3, b.get(AffectedType.SIZE + 4));
    assertEquals(ApplyType.STR.value(), b.get(AffectedType.SIZE + 5));
    assertEquals(AffectFlag.BLIND.mask(), b.getLong(AffectedType.SIZE + 8));
    AffectedType r = AffectedType.read(b, AffectedType.SIZE);
    assertEquals(36, r.getType());
    assertEquals(12, r.getDuration());
    assertEquals(-3, r.getModifier());
    assertEquals(ApplyType.STR, r.getLocation());
    assertEquals(AffectFlag.BLIND.mask(), r.getBitvector());
  }

  @Test
  void objFileElemRoundTripsAtItsOffsets() {
    ObjFileElem e = new ObjFileElem();
    e.setItemNumber(3010);
    e.setValue(0, 1);
    e.setValue(3, 4);
    e.setExtraFlags(0x20);
    e.setWeight(7);
    e.setTimer(-1);
    e.setBitvector(5L);
    e.getAffected(1).setLocation(ApplyType.DEX);
    e.getAffected(1).setModifier(2);
    ByteBuffer b = newFileBuffer(ObjFileElem.SIZE);
    e.write(b, 0);
    assertEquals(56, ObjFileElem.SIZE);
    assertEquals(3010, b.getShort(0));
    assertEquals(1, b.getInt(4));
    assertEquals(4, b.getInt(16));
    assertEquals(0x20, b.getInt(20));
    assertEquals(7, b.getInt(24));
    assertEquals(-1, b.getInt(28));
    assertEquals(5L, b.getLong(32));
    ObjFileElem r = ObjFileElem.read(b, 0);
    assertEquals(3010, r.getItemNumber());
    assertEquals(4, r.getValue(3));
    assertEquals(7, r.getWeight());
    assertEquals(-1, r.getTimer());
    assertEquals(ApplyType.DEX, r.getAffected(1).getLocation());
    assertEquals(2, r.getAffected(1).getModifier());
  }

  @Test
  void rentInfoRoundTripsAndKeepsUnknownCodes() {
    RentInfo r = new RentInfo();
    r.setTime(1234567);
    r.setCode(RentCode.RENTED);
    r.setNetCostPerDiem(50);
    r.setGold(900);
    r.setAccount(10);
    r.setNitems(3);
    r.setSpare7(8);
    ByteBuffer b = newFileBuffer(RentInfo.SIZE);
    r.write(b, 0);
    assertEquals(56, RentInfo.SIZE);
    assertEquals(1234567, b.getInt(0));
    assertEquals(RentCode.RENTED.value(), b.getInt(4));
    assertEquals(900, b.getInt(12));
    assertEquals(3, b.getInt(20));
    assertEquals(8, b.getInt(52));
    RentInfo back = RentInfo.read(b, 0);
    assertEquals(RentCode.RENTED, back.code());
    assertEquals(50, back.getNetCostPerDiem());
    assertEquals(10, back.getAccount());
    b.putInt(4, 99);
    assertEquals(RentCode.UNDEF, RentInfo.read(b, 0).code());
    assertEquals(99, RentInfo.read(b, 0).getRentcode());
  }

  @Test
  void charFileURoundTripsAtItsOffsets() {
    CharFileU c = new CharFileU();
    c.setName("Tester");
    c.setDescription("A test character.");
    c.setTitle("the Tester");
    c.setSex(1);
    c.setChclass(3);
    c.setLevel(30);
    c.setHometown(3001);
    c.setBirth(1000L);
    c.setPlayed(7200);
    c.setWeight(200);
    c.setHeight(180);
    c.setPwd("secret");
    c.setLastLogon(2000L);
    c.setHost("localhost");
    ByteBuffer b = newFileBuffer(CharFileU.SIZE);
    c.write(b, 0);
    assertEquals(1608, CharFileU.SIZE);
    assertEquals('T', b.get(0));
    assertEquals(0, b.get(6));
    assertEquals('A', b.get(21));
    assertEquals('t', b.get(261));
    assertEquals(1, b.get(342));
    assertEquals(3, b.get(343));
    assertEquals(30, b.get(344));
    assertEquals(3001, b.getShort(346));
    assertEquals(1000L, b.getLong(352));
    assertEquals(7200, b.getInt(360));
    assertEquals(200, b.get(364) & 0xFF);
    assertEquals(180, b.get(365) & 0xFF);
    assertEquals('s', b.get(366));
    assertEquals(2000L, b.getLong(1568));
    assertEquals('l', b.get(1576));
    CharFileU r = CharFileU.read(b, 0);
    assertEquals("Tester", r.getName());
    assertEquals("A test character.", r.getDescription());
    assertEquals("the Tester", r.getTitle());
    assertEquals(30, r.getLevel());
    assertEquals(200, r.getWeight());
    assertEquals("secret", r.getPwd());
    assertEquals("localhost", r.getHost());
    assertEquals(32, r.getAffected().length);
    assertTrue(r.getAffected(0) != null);
  }
}
