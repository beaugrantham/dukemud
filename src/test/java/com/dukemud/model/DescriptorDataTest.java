package com.dukemud.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dukemud.type.ConnectionState;
import org.junit.jupiter.api.Test;

class DescriptorDataTest {
  @Test
  void linksBetweenDescriptorsAndCharactersAreStored() {
    DescriptorData d = new DescriptorData();
    DescriptorData watcher = new DescriptorData();
    DescriptorData later = new DescriptorData();
    CharData ch = new CharData();
    CharData orig = new CharData();
    d.setCharacter(ch);
    d.setOriginal(orig);
    d.setSnoopBy(watcher);
    watcher.setSnooping(d);
    d.setNext(later);
    assertSame(ch, d.getCharacter());
    assertSame(orig, d.getOriginal());
    assertSame(watcher, d.getSnoopBy());
    assertSame(d, watcher.getSnooping());
    assertSame(later, d.getNext());
    assertNull(later.getNext());
    assertNull(d.getSnooping());
  }

  @Test
  void aNewDescriptorIsPlayingWithEmptyBuffers() {
    DescriptorData d = new DescriptorData();
    assertEquals(ConnectionState.PLAYING, d.getState());
    assertEquals(0, d.getInbuf().length());
    assertEquals(0, d.getOutput().length());
    assertEquals("", d.getLastInput());
    assertNotNull(d.getInput());
    assertNull(d.getInput().getHead());
    assertFalse(d.getHasPrompt());
  }

  @Test
  void connectionStateAndLoginCountersAreWritable() {
    DescriptorData d = new DescriptorData();
    d.setState(ConnectionState.CLOSE);
    d.setBadPws(2);
    d.setIdleTics(9);
    d.setHost("localhost");
    d.setHasPrompt(true);
    d.setDescNum(5);
    assertEquals(ConnectionState.CLOSE, d.getState());
    assertEquals(2, d.getBadPws());
    assertEquals(9, d.getIdleTics());
    assertEquals("localhost", d.getHost());
    assertTrue(d.getHasPrompt());
    assertEquals(5, d.getDescNum());
  }

  @Test
  void outputAndInputBuffersAreShared() {
    DescriptorData d = new DescriptorData();
    d.getOutput().append("hello");
    d.getInbuf().append("look");
    assertEquals("hello", d.getOutput().toString());
    assertEquals("look", d.getInbuf().toString());
  }
}
