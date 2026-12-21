// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): structs.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: structs.h                                     Part of CircleMUD *
// *  Usage: header file for central structures and contstants               *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.Structs.StrRef;
import com.dukemud.Structs.TxtBlock;
import com.dukemud.Structs.TxtQ;
import com.dukemud.type.ConnectionState;

public class DescriptorData {
  private int descriptor; /* file descriptor for socket (socket_t) */
  private java.nio.channels.SocketChannel channel; /* Java: the socket behind 'descriptor' */
  private String host; /* hostname */
  private int badPws; /* number of bad pw attemps this login */
  private int idleTics; /* tics idle at password prompt */
  private ConnectionState connected = ConnectionState.PLAYING; /* mode of 'connectedness' */
  private int descNum; /* unique num assigned to desc */
  private long loginTime; /* when the person connected */
  private String showstrHead; /* for keeping track of an internal str */
  private String[] showstrVector; /* for paging through texts */
  private int showstrCount; /* number of pages to page through */
  private int showstrPage; /* which page are we currently showing? */
  private StrRef str; /* for the modify-str system */
  private long maxStr; /* - */
  private long mailTo; /* name for mail system */
  private boolean hasPrompt; /* is the user at a prompt?             */
  private StringBuilder inbuf =
      new StringBuilder(); /* buffer for raw input (C char[MAX_RAW_INPUT_LENGTH]) */
  private String lastInput = ""; /* the last input */
  private StringBuilder output = new StringBuilder(); /* the current output buffer (C char*) */
  private String[] history; /* History of commands, for ! mostly. */
  private int historyPos; /* Circular array position. */
  private int bufptr; /* ptr to end of current output */
  private int bufspace; /* space left in the output buffer */
  private TxtBlock largeOutbuf; /* ptr to large buffer, if we need it */
  private TxtQ input = new TxtQ(); /* q of unprocessed input */
  private CharData character; /* linked to char */
  private CharData original; /* original char if switched */
  private DescriptorData snooping; /* Who is this char snooping */
  private DescriptorData snoopBy; /* And who is snooping this char */
  private DescriptorData next; /* link to next descriptor */

  public int getDescriptor() {
    return descriptor;
  }

  public void setDescriptor(int value) {
    descriptor = value;
  }

  public java.nio.channels.SocketChannel getChannel() {
    return channel;
  }

  public void setChannel(java.nio.channels.SocketChannel value) {
    channel = value;
  }

  public String getHost() {
    return host;
  }

  public void setHost(String value) {
    host = value;
  }

  public int getBadPws() {
    return badPws;
  }

  public void setBadPws(int value) {
    badPws = value;
  }

  public int getIdleTics() {
    return idleTics;
  }

  public void setIdleTics(int value) {
    idleTics = value;
  }

  public int getDescNum() {
    return descNum;
  }

  public void setDescNum(int value) {
    descNum = value;
  }

  public long getLoginTime() {
    return loginTime;
  }

  public void setLoginTime(long value) {
    loginTime = value;
  }

  public String getShowstrHead() {
    return showstrHead;
  }

  public void setShowstrHead(String value) {
    showstrHead = value;
  }

  public String[] getShowstrVector() {
    return showstrVector;
  }

  public void setShowstrVector(String[] value) {
    showstrVector = value;
  }

  public int getShowstrCount() {
    return showstrCount;
  }

  public void setShowstrCount(int value) {
    showstrCount = value;
  }

  public int getShowstrPage() {
    return showstrPage;
  }

  public void setShowstrPage(int value) {
    showstrPage = value;
  }

  public StrRef getStr() {
    return str;
  }

  public void setStr(StrRef value) {
    str = value;
  }

  public long getMaxStr() {
    return maxStr;
  }

  public void setMaxStr(long value) {
    maxStr = value;
  }

  public long getMailTo() {
    return mailTo;
  }

  public void setMailTo(long value) {
    mailTo = value;
  }

  public boolean getHasPrompt() {
    return hasPrompt;
  }

  public void setHasPrompt(boolean value) {
    hasPrompt = value;
  }

  public StringBuilder getInbuf() {
    return inbuf;
  }

  public void setInbuf(StringBuilder value) {
    inbuf = value;
  }

  public String getLastInput() {
    return lastInput;
  }

  public void setLastInput(String value) {
    lastInput = value;
  }

  public StringBuilder getOutput() {
    return output;
  }

  public void setOutput(StringBuilder value) {
    output = value;
  }

  public String[] getHistory() {
    return history;
  }

  public void setHistory(String[] value) {
    history = value;
  }

  public int getHistoryPos() {
    return historyPos;
  }

  public void setHistoryPos(int value) {
    historyPos = value;
  }

  public int getBufptr() {
    return bufptr;
  }

  public void setBufptr(int value) {
    bufptr = value;
  }

  public int getBufspace() {
    return bufspace;
  }

  public void setBufspace(int value) {
    bufspace = value;
  }

  public TxtBlock getLargeOutbuf() {
    return largeOutbuf;
  }

  public void setLargeOutbuf(TxtBlock value) {
    largeOutbuf = value;
  }

  public TxtQ getInput() {
    return input;
  }

  public void setInput(TxtQ value) {
    input = value;
  }

  /** C: d->character (the character linked to this connection) */
  public CharData getCharacter() {
    return character;
  }

  public void setCharacter(CharData value) {
    character = value;
  }

  /** C: d->original (the original character when switched) */
  public CharData getOriginal() {
    return original;
  }

  public void setOriginal(CharData value) {
    original = value;
  }

  /** C: d->snooping */
  public DescriptorData getSnooping() {
    return snooping;
  }

  public void setSnooping(DescriptorData value) {
    snooping = value;
  }

  /** C: d->snoop_by */
  public DescriptorData getSnoopBy() {
    return snoopBy;
  }

  public void setSnoopBy(DescriptorData value) {
    snoopBy = value;
  }

  /** C: d->next (global descriptor list) */
  public DescriptorData getNext() {
    return next;
  }

  public void setNext(DescriptorData value) {
    next = value;
  }

  /** C: STATE */
  public ConnectionState getState() {
    return connected;
  }

  /** C: STATE (assigned) */
  public void setState(ConnectionState value) {
    connected = value;
  }
}
