package com.dukemud.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.dukemud.Constants;
import org.junit.jupiter.api.Test;

class NodeAndTableTest {
  @Test
  void textQueueKeepsHeadAndTail() {
    TxtQ q = new TxtQ();
    TxtBlock first = new TxtBlock();
    TxtBlock second = new TxtBlock();
    first.setText(new byte[] {1, 2});
    first.setAliased(1);
    first.setNext(second);
    q.setHead(first);
    q.setTail(second);
    assertSame(first, q.getHead());
    assertSame(second, q.getHead().getNext());
    assertSame(second, q.getTail());
    assertEquals(2, q.getHead().getText().length);
    assertEquals(1, q.getHead().getAliased());
    assertNull(second.getNext());
  }

  @Test
  void followAndMemoryListsAreChained() {
    CharData leader = new CharData();
    FollowType f1 = new FollowType();
    FollowType f2 = new FollowType();
    f1.setFollower(leader);
    f1.setNext(f2);
    assertSame(leader, f1.getFollower());
    assertSame(f2, f1.getNext());
    MemoryRec m = new MemoryRec();
    m.setId(77L);
    assertEquals(77L, m.getId());
    assertNull(m.getNext());
  }

  @Test
  void messageListsAreChainedAndHoldTheirMessages() {
    MessageList list = new MessageList();
    MessageType one = new MessageType();
    MessageType two = new MessageType();
    one.setNext(two);
    one.getHitMsg().setAttackerMsg("You hit.");
    list.setAType(3);
    list.setNumberOfAttacks(2);
    list.setMsg(one);
    assertSame(two, list.getMsg().getNext());
    assertEquals("You hit.", list.getMsg().getHitMsg().getAttackerMsg());
    assertNull(two.getHitMsg().getVictimMsg());
    assertEquals(3, list.getAType());
    assertEquals(2, list.getNumberOfAttacks());
  }

  @Test
  void indexDataCountsExistingUnits() {
    IndexData idx = new IndexData();
    idx.setVnum(3001);
    idx.setNumber(2);
    idx.setNumber(idx.getNumber() + 1);
    assertEquals(3001, idx.getVnum());
    assertEquals(3, idx.getNumber());
    assertNull(idx.getFunc());
  }

  @Test
  void timeStructsHoldTheirValues() {
    TimeData t = new TimeData();
    t.setBirth(10L);
    t.setLogon(20L);
    t.setPlayed(30);
    assertEquals(10L, t.getBirth());
    assertEquals(20L, t.getLogon());
    assertEquals(30, t.getPlayed());
    TimeInfoData ti = new TimeInfoData();
    ti.setHours(5);
    ti.setYear(1990);
    assertEquals(5, ti.getHours());
    assertEquals(1990, ti.getYear());
  }

  @Test
  void abilityTablesHaveTheCircleMudSizesAndFirstRows() {
    assertEquals(31, Constants.strApp.length);
    assertEquals(26, Constants.dexApp.length);
    assertEquals(26, Constants.dexAppSkill.length);
    assertEquals(26, Constants.conApp.length);
    assertEquals(26, Constants.intApp.length);
    assertEquals(26, Constants.wisApp.length);
    assertEquals(-5, Constants.strApp[0].tohit);
    assertEquals(-4, Constants.strApp[0].todam);
    assertEquals(480, Constants.strApp[30].carryW);
    assertEquals(30, Constants.strApp[30].wieldW);
    assertEquals(-7, Constants.dexApp[0].reaction);
    assertEquals(6, Constants.dexApp[0].defensive);
    assertEquals(5, Constants.dexApp[25].reaction);
    assertEquals(-6, Constants.dexApp[25].defensive);
    assertEquals(-4, Constants.conApp[0].hitp);
    assertEquals(20, Constants.conApp[0].shock);
    assertEquals(99, Constants.conApp[25].shock);
    assertEquals(3, Constants.intApp[0].learn);
    assertEquals(60, Constants.intApp[25].learn);
    assertEquals(7, Constants.wisApp[25].bonus);
    assertEquals(-99, Constants.dexAppSkill[0].pPocket);
    assertEquals(-60, Constants.dexAppSkill[0].hide);
    assertEquals(25, Constants.dexAppSkill[25].pPocket);
  }
}
