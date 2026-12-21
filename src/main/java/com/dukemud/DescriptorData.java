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
  public int descriptor; /* file descriptor for socket (socket_t) */
  public java.nio.channels.SocketChannel channel; /* Java: the socket behind 'descriptor' */
  public String host; /* hostname */
  public int badPws; /* number of bad pw attemps this login */
  public int idleTics; /* tics idle at password prompt */
  public ConnectionState connected = ConnectionState.PLAYING; /* mode of 'connectedness' */
  public int descNum; /* unique num assigned to desc */
  public long loginTime; /* when the person connected */
  public String showstrHead; /* for keeping track of an internal str */
  public String[] showstrVector; /* for paging through texts */
  public int showstrCount; /* number of pages to page through */
  public int showstrPage; /* which page are we currently showing? */
  public StrRef str; /* for the modify-str system */
  public long maxStr; /* - */
  public long mailTo; /* name for mail system */
  public boolean hasPrompt; /* is the user at a prompt?             */
  public StringBuilder inbuf =
      new StringBuilder(); /* buffer for raw input (C char[MAX_RAW_INPUT_LENGTH]) */
  public String lastInput = ""; /* the last input */
  public StringBuilder output = new StringBuilder(); /* the current output buffer (C char*) */
  public String[] history; /* History of commands, for ! mostly. */
  public int historyPos; /* Circular array position. */
  public int bufptr; /* ptr to end of current output */
  public int bufspace; /* space left in the output buffer */
  public TxtBlock largeOutbuf; /* ptr to large buffer, if we need it */
  public TxtQ input = new TxtQ(); /* q of unprocessed input */
  public CharData character; /* linked to char */
  public CharData original; /* original char if switched */
  public DescriptorData snooping; /* Who is this char snooping */
  public DescriptorData snoopBy; /* And who is snooping this char */
  public DescriptorData next; /* link to next descriptor */

  /** C: STATE */
  public ConnectionState getState() {
    return connected;
  }

  /** C: STATE (assigned) */
  public void setState(ConnectionState value) {
    connected = value;
  }
}
