// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): comm.c, comm.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: comm.c                                        Part of CircleMUD *
// *  Usage: Communication, socket handling, main(), central game loop       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: comm.h                                        Part of CircleMUD *
// *  Usage: header file: prototypes of public communication functions       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Db.BAN_ALL;
import static com.dukemud.Db.KILLSCRIPT_FILE;
import static com.dukemud.Db.atoi;
import static com.dukemud.Db.bootDb;
import static com.dukemud.Db.bootWorld;
import static com.dukemud.Db.freeChar;
import static com.dukemud.Db.freeHelp;
import static com.dukemud.Db.freePlayerIndex;
import static com.dukemud.Db.freeTextFiles;
import static com.dukemud.Db.rebootWizlists;
import static com.dukemud.Db.saveChar;
import static com.dukemud.Db.saveMudTime;
import static com.dukemud.Db.zoneUpdate;
import static com.dukemud.Game.game;
import static com.dukemud.Structs.HISTORY_SIZE;
import static com.dukemud.Structs.HOST_LENGTH;
import static com.dukemud.Structs.LARGE_BUFSIZE;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_PROMPT_LENGTH;
import static com.dukemud.Structs.MAX_RAW_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.OPT_USEC;
import static com.dukemud.Structs.PASSES_PER_SEC;
import static com.dukemud.Structs.PULSE_AUTOSAVE;
import static com.dukemud.Structs.PULSE_IDLEPWD;
import static com.dukemud.Structs.PULSE_MOBILE;
import static com.dukemud.Structs.PULSE_TIMESAVE;
import static com.dukemud.Structs.PULSE_USAGE;
import static com.dukemud.Structs.PULSE_VIOLENCE;
import static com.dukemud.Structs.PULSE_ZONE;
import static com.dukemud.Structs.SMALL_BUFSIZE;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.CMP;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.SECS_PER_MUD_HOUR;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.exit;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.isspace;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.strlcpyCopy;
import static com.dukemud.Utils.time;
import static com.dukemud.Utils.touch;

import com.dukemud.Structs.IntRef;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ObjData;
import com.dukemud.model.TxtBlock;
import com.dukemud.model.TxtQ;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.PrefFlag;

/** Port of CircleMUD 3.1 comm.h / comm.c. */
public final class Comm {
  private Comm() {}

  public static final int NUM_RESERVED_DESCS = 8;
  public static final int TO_ROOM = 1;
  public static final int TO_VICT = 2;
  public static final int TO_NOTVICT = 3;
  public static final int TO_CHAR = 4;
  public static final int TO_SLEEP = 128; /* to char, even if sleeping */
  public static final int PAGE_LENGTH = 22;
  public static final int PAGE_WIDTH = 80;

  /* comm.c globals that db.c refers to as extern */

  public static final String textOverflow = "**OVERFLOW**\r\n";

  /* telnet bytes used by echo_off()/echo_on() */
  public static final int IAC = 255;
  public static final int WILL = 251;
  public static final int WONT = 252;
  public static final int TELOPT_ECHO = 1;

  /* local globals */

  /*
   * Turn off echoing (specific to telnet client)
   */
  public static void echoOff(DescriptorData d) {
    String offString = "" + (char) IAC + (char) WILL + (char) TELOPT_ECHO;

    writeToOutput(d, "%s", offString);
  }

  /*
   * Turn on echoing (specific to telnet client)
   */
  public static void echoOn(DescriptorData d) {
    String onString = "" + (char) IAC + (char) WONT + (char) TELOPT_ECHO;

    writeToOutput(d, "%s", onString);
  }

  public static String makePrompt(DescriptorData d) {
    StringBuilder prompt = new StringBuilder();

    /* Note, prompt is truncated at MAX_PROMPT_LENGTH chars (structs.h) */

    if (d.getStr() != null) {
      prompt.append("] ");
    } else if (d.getShowstrCount() != 0) {
      prompt.append(
          Printf.format(
              "\r\n[ Return to continue, (q)uit, (r)efresh, (b)ack, or page number (%d/%d) ]",
              d.getShowstrPage(), d.getShowstrCount()));
    } else if (d.getState() == ConnectionState.PLAYING && !d.getCharacter().isNpc()) {
      if (d.getCharacter().getInvisLevel() != 0 && prompt.length() < MAX_PROMPT_LENGTH) {
        prompt.append(Printf.format("i%d ", d.getCharacter().getInvisLevel()));
      }

      if (d.getCharacter().isPrefFlagged(PrefFlag.DISPHP) && prompt.length() < MAX_PROMPT_LENGTH) {
        prompt.append(Printf.format("%dH ", d.getCharacter().getHit()));
      }

      if (d.getCharacter().isPrefFlagged(PrefFlag.DISPMANA)
          && prompt.length() < MAX_PROMPT_LENGTH) {
        prompt.append(Printf.format("%dM ", d.getCharacter().getMana()));
      }

      if (d.getCharacter().isPrefFlagged(PrefFlag.DISPMOVE)
          && prompt.length() < MAX_PROMPT_LENGTH) {
        prompt.append(Printf.format("%dV ", d.getCharacter().getMove()));
      }

      if (prompt.length() < MAX_PROMPT_LENGTH) {
        prompt.append("> ");
      }
    } else if (d.getState() == ConnectionState.PLAYING && d.getCharacter().isNpc()) {
      prompt.append(Printf.format("%s> ", d.getCharacter().getName()));
    }

    /* snprintf into char prompt[MAX_PROMPT_LENGTH] truncates to MAX_PROMPT_LENGTH-1 */
    if (prompt.length() > MAX_PROMPT_LENGTH - 1) {
      prompt.setLength(MAX_PROMPT_LENGTH - 1);
    }
    return prompt.toString();
  }

  /*
   * NOTE: 'txt' must be at most MAX_INPUT_LENGTH big.
   */
  public static void writeToQ(String txt, TxtQ queue, int aliased) {
    TxtBlock newt = new TxtBlock();

    newt.setText(txt.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
    newt.setAliased(aliased);

    /* queue empty? */
    if (queue.getHead() == null) {
      newt.setNext(null);
      queue.setTail(newt);
      queue.setHead(newt);
    } else {
      queue.getTail().setNext(newt);
      queue.setTail(newt);
      newt.setNext(null);
    }
  }

  /*
   * NOTE: 'dest' must be at least MAX_INPUT_LENGTH big.
   * Java: the dequeued text is placed in 'dest' (cleared first); 'aliased' receives the flag.
   */
  public static boolean getFromQ(TxtQ queue, StringBuilder dest, IntRef aliased) {
    /* queue empty? */
    if (queue.getHead() == null) {
      return false;
    }

    dest.setLength(0);
    dest.append(
        new String(queue.getHead().getText(), java.nio.charset.StandardCharsets.ISO_8859_1));
    aliased.value = queue.getHead().getAliased();

    queue.setHead(queue.getHead().getNext());

    return true;
  }

  /* Empty the queues before closing connection */
  public static void flushQueues(DescriptorData d) {
    d.setLargeOutbuf(null);
    while (d.getInput().getHead() != null) {
      d.getInput().setHead(d.getInput().getHead().getNext());
    }
  }

  /* Add a new string to a player's output queue. For outside use. */
  public static int writeToOutput(DescriptorData t, String txt, Object... args) {
    return vwriteToOutput(t, txt, args);
  }

  /* Add a new string to a player's output queue. */
  public static int vwriteToOutput(DescriptorData t, String format, Object... args) {
    String txt;
    int wantsize;
    int size;

    /* if we're in the overflow state already, ignore this new output */
    if (t.getBufspace() == 0) {
      return 0;
    }

    txt = Printf.format(format, args);
    wantsize = size = txt.length();
    /* If exceeding the size of the buffer, truncate it for the overflow message */
    if (wantsize >= MAX_STRING_LENGTH) {
      size = MAX_STRING_LENGTH - 1;
      txt = txt.substring(0, size - textOverflow.length()) + textOverflow;
    }

    /*
     * If the text is too big to fit into even a large buffer, truncate
     * the new text to make it fit.  (This will switch to the overflow
     * state automatically because t->bufspace will end up 0.)
     */
    if (size + t.getBufptr() + 1 > LARGE_BUFSIZE) {
      size = LARGE_BUFSIZE - t.getBufptr() - 1;
      txt = txt.substring(0, size);
      game.bufOverflows++;
    }

    /*
     * If we have enough space, just write to buffer and that's it! If the
     * text just barely fits, then it's switched to a large buffer instead.
     */
    if (t.getBufspace() > size) {
      t.getOutput().append(txt);
      t.setBufspace(t.getBufspace() - size);
      t.setBufptr(t.getBufptr() + size);
      return t.getBufspace();
    }

    game.bufSwitches++;

    /* Java: no buffer pool; a TxtBlock just marks "large buffer in use" */
    t.setLargeOutbuf(new TxtBlock());
    game.bufLargecount++;

    t.getOutput().append(txt);

    /* set the pointer for the next write */
    t.setBufptr(t.getOutput().length());

    /* calculate how much space is left in the buffer */
    t.setBufspace(LARGE_BUFSIZE - 1 - t.getBufptr());

    return t.getBufspace();
  }

  /*
   * Send all of the output that we've accumulated for a player out to
   * the player's descriptor.
   *
   * 32 byte GARBAGE_SPACE in MAX_SOCK_BUF used for:
   *  2 bytes: prepended \r\n
   * 14 bytes: overflow message
   *  2 bytes: extra \r\n for non-comapct
   *      14 bytes: unused
   */
  public static int processOutput(DescriptorData t) {
    int result;

    /* the 'real' output */
    StringBuilder osbb = new StringBuilder(t.getOutput());

    /* if we're in the overflow state, notify the user */
    if (t.getBufspace() == 0) {
      osbb.append("**OVERFLOW**\r\n");
    }

    /* add the extra CRLF if the person isn't in compact mode */
    if (t.getState() == ConnectionState.PLAYING
        && t.getCharacter() != null
        && !t.getCharacter().isNpc()
        && !t.getCharacter().isPrefFlagged(PrefFlag.COMPACT)) {
      osbb.append("\r\n");
    }

    /* add a prompt (C: strcat(i, ...) also extends osb, which aliases i + 2) */
    osbb.append(makePrompt(t));
    String osb = osbb.toString();
    String i = "\r\n" + osb;

    /*
     * now, send the output.  If this is an 'interruption', use the prepended
     * CRLF, otherwise send the straight output sans CRLF.
     */
    if (t.getHasPrompt()) {
      t.setHasPrompt(false);
      result = writeToDescriptor(t, i);
      if (result >= 2) {
        result -= 2;
      }
    } else {
      result = writeToDescriptor(t, osb);
    }

    if (result < 0) {
      /* Oops, fatal error. Bye! */
      closeSocket(t);
      return -1;
    } else if (result == 0) /* Socket buffer full. Try later. */ {
      return 0;
    }

    /* Handle snooping: prepend "% " and send to snooper. */
    if (t.getSnoopBy() != null) {
      StringBuilder padded = new StringBuilder();
      for (int k = t.getOutput().length(); k < result; k++) {
        padded.append(' ');
      }
      padded.append(t.getOutput());
      writeToOutput(t.getSnoopBy(), "%% %s%%%%", padded.toString());
    }

    /* The common case: all saved output was handed off to the kernel buffer. */
    if (result >= t.getBufptr()) {
      /*
       * if we were using a large buffer, put the large buffer on the buffer pool
       * and switch back to the small one
       */
      if (t.getLargeOutbuf() != null) {
        t.setLargeOutbuf(null);
      }
      /* reset total bufspace back to that of a small buffer */
      t.setBufspace(SMALL_BUFSIZE - 1);
      t.setBufptr(0);
      t.getOutput().setLength(0);

      /*
       * If the overflow message or prompt were partially written, try to save
       * them. There will be enough space for them if this is true.  'result'
       * is effectively unsigned here anyway.
       */
      if (result < osb.length()) {
        int savetextlen = osb.length() - result;

        t.getOutput().append(osb, result, osb.length());
        t.setBufptr(t.getBufptr() - savetextlen);
        t.setBufspace(t.getBufspace() + savetextlen);
      }

    } else {
      /* Not all data in buffer sent.  result < output buffersize. */

      t.getOutput().delete(0, result);
      t.setBufptr(t.getBufptr() - result);
      t.setBufspace(t.getBufspace() + result);
    }

    return result;
  }

  /*
   * perform_socket_write: takes a descriptor and text, and tries once to send
   * that text to the OS.
   *
   * -1  If a fatal error was encountered in writing to the descriptor.
   *  0  If a transient failure was encountered (e.g. socket buffer full).
   * >0  To indicate the number of bytes successfully written, possibly
   *     fewer than the number the caller requested be written.
   */
  public static int performSocketWrite(DescriptorData t, byte[] txt, int off, int length) {
    int result;

    try {
      result = t.getChannel().write(java.nio.ByteBuffer.wrap(txt, off, length));
    } catch (java.io.IOException e) {
      return -1;
    }

    if (result > 0) {
      return result;
    } /* Write was successful. */

    /* Java: a non-blocking write returning 0 is the EAGAIN case */
    return 0;
  }

  /*
   * write_to_descriptor keeps calling the system-level write() until all
   * the text has been delivered to the OS, or until an error is
   * encountered.
   *
   * Returns:
   * >=0  If all is well and good.
   *  -1  If an error was encountered, so that the player should be cut off.
   */
  public static int writeToDescriptor(DescriptorData t, String txt) {
    byte[] b = txt.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
    int total = b.length;
    int writeTotal = 0;
    int bytesWritten;

    while (total > 0) {
      bytesWritten = performSocketWrite(t, b, writeTotal, total);

      if (bytesWritten < 0) {
        /* Fatal error.  Disconnect the player. */
        System.err.println("SYSERR: Write to socket");
        return -1;
      } else if (bytesWritten == 0) {
        /* Temporary failure -- socket buffer full. */
        return writeTotal;
      } else {
        total -= bytesWritten;
        writeTotal += bytesWritten;
      }
    }

    return writeTotal;
  }

  /* Same information about perform_socket_write applies here.  Appends to t.inbuf. */
  public static int performSocketRead(DescriptorData t, int spaceLeft) {
    int ret;
    java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocate(spaceLeft);

    try {
      ret = t.getChannel().read(bb);
    } catch (java.io.IOException e) {
      return -1; /* ECONNRESET and everything else: cut them off */
    }

    /* Read was successful. */
    if (ret > 0) {
      t.getInbuf()
          .append(new String(bb.array(), 0, ret, java.nio.charset.StandardCharsets.ISO_8859_1));
      return ret;
    }

    /* read() returned -1 (Java), meaning we got an EOF. */
    if (ret < 0) {
      log("WARNING: EOF on socket read (connection broken by peer)");
      return -1;
    }

    /* 0: just blocking (EAGAIN) */
    return 0;
  }

  private static boolean ISNEWL(char ch) {
    return ch == '\n' || ch == '\r';
  }

  /*
   * ASSUMPTION: There will be no newlines in the raw input buffer when this
   * function is called.  We must maintain that before returning.
   */
  public static int processInput(DescriptorData t) {
    int bufLength;
    int failedSubst;
    int bytesRead;
    int spaceLeft;
    int ptr;
    int readPoint;
    int nlPos = -1;
    StringBuilder tmp = new StringBuilder();

    /* first, find the point where we left off reading data */
    bufLength = t.getInbuf().length();
    readPoint = bufLength;
    spaceLeft = MAX_RAW_INPUT_LENGTH - bufLength - 1;

    do {
      if (spaceLeft <= 0) {
        log("WARNING: process_input: about to close connection: input overflow");
        return -1;
      }

      bytesRead = performSocketRead(t, spaceLeft);

      if (bytesRead < 0) /* Error, disconnect them. */ {
        return -1;
      } else if (bytesRead == 0) /* Just blocking, no problems. */ {
        return 0;
      }

      /* at this point, we know we got some data from the read */

      /* search for a newline in the data we just read (stops at a NUL, like C) */
      for (ptr = readPoint;
          ptr < t.getInbuf().length() && t.getInbuf().charAt(ptr) != 0 && nlPos < 0;
          ptr++) {
        if (ISNEWL(t.getInbuf().charAt(ptr))) {
          nlPos = ptr;
        }
      }

      readPoint += bytesRead;
      spaceLeft -= bytesRead;
    } while (nlPos < 0);

    /*
     * okay, at this point we have at least one newline in the string; now we
     * can copy the formatted data to a new array for further processing.
     */

    String in = t.getInbuf().toString();
    readPoint = 0;

    while (nlPos >= 0) {
      tmp.setLength(0);
      spaceLeft = MAX_INPUT_LENGTH - 1;

      /* The '> 1' reserves room for a '$ => $$' expansion. */
      for (ptr = readPoint; (spaceLeft > 1) && (ptr < nlPos); ptr++) {
        char ch = in.charAt(ptr);
        if (ch == '\b' || ch == 127) {
          /* handle backspacing or delete key */
          if (tmp.length() > 0) {
            char last = tmp.charAt(tmp.length() - 1);
            tmp.setLength(tmp.length() - 1);
            if (last == '$') {
              tmp.setLength(tmp.length() - 1);
              spaceLeft += 2;
            } else {
              spaceLeft++;
            }
          }
        } else if (ch >= 32 && ch < 127) {
          /* isascii && isprint */
          tmp.append(ch); /* copy one character */
          if (ch == '$') {
            tmp.append('$'); /* if it's a $, double it */
            spaceLeft -= 2;
          } else {
            spaceLeft--;
          }
        }
      }

      if ((spaceLeft <= 0) && (ptr < nlPos)) {
        String buffer = Printf.format("Line too long.  Truncated to:\r\n%s\r\n", tmp.toString());
        if (writeToDescriptor(t, buffer) < 0) {
          return -1;
        }
      }
      if (t.getSnoopBy() != null) {
        writeToOutput(t.getSnoopBy(), "%% %s\r\n", tmp.toString());
      }
      failedSubst = 0;

      if (tmp.length() > 0 && tmp.charAt(0) == '!' && tmp.length() == 1) {
        /* Redo last command. */
        tmp.setLength(0);
        tmp.append(t.getLastInput());
      } else if (tmp.length() > 1 && tmp.charAt(0) == '!') {
        String commandln = tmp.substring(1);
        int startingPos = t.getHistoryPos();
        int cnt = (t.getHistoryPos() == 0 ? HISTORY_SIZE - 1 : t.getHistoryPos() - 1);

        commandln = Interpreter.skipSpaces(commandln);
        for (; cnt != startingPos; cnt--) {
          if (t.getHistory()[cnt] != null && Interpreter.isAbbrev(commandln, t.getHistory()[cnt])) {
            tmp.setLength(0);
            tmp.append(t.getHistory()[cnt]);
            t.setLastInput(tmp.toString());
            writeToOutput(t, "%s\r\n", tmp.toString());
            break;
          }
          if (cnt == 0) /* At top, loop to bottom. */ {
            cnt = HISTORY_SIZE;
          }
        }
      } else if (tmp.length() > 0 && tmp.charAt(0) == '^') {
        if ((failedSubst = performSubst(t, t.getLastInput(), tmp)) == 0) {
          t.setLastInput(tmp.toString());
        }
      } else {
        t.setLastInput(tmp.toString());
        t.getHistory()[t.getHistoryPos()] = tmp.toString(); /* Save the new. */
        t.setHistoryPos(t.getHistoryPos() + 1);
        if (t.getHistoryPos() >= HISTORY_SIZE) /* Wrap to top. */ {
          t.setHistoryPos(0);
        }
      }

      if (failedSubst == 0) {
        writeToQ(tmp.toString(), t.getInput(), 0);
      }

      /* find the end of this line */
      while (nlPos < in.length() && ISNEWL(in.charAt(nlPos))) {
        nlPos++;
      }

      /* see if there's another newline in the input buffer */
      readPoint = ptr = nlPos;
      nlPos = -1;
      for (; ptr < in.length() && in.charAt(ptr) != 0 && nlPos < 0; ptr++) {
        if (ISNEWL(in.charAt(ptr))) {
          nlPos = ptr;
        }
      }
    }

    /* now move the rest of the buffer up to the beginning for the next pass */
    t.getInbuf().setLength(0);
    t.getInbuf().append(in, readPoint, in.length());

    return 1;
  }

  /* perform substitution for the '^..^' csh-esque syntax orig is the
   * orig string, i.e. the one being modified.  subst contains the
   * substition string, i.e. "^telm^tell"
   */
  public static int performSubst(DescriptorData t, String orig, StringBuilder subst) {
    StringBuilder newsub = new StringBuilder();
    String s = subst.toString();
    int second;
    int strpos;

    /*
     * first is the position of the beginning of the first string (the one
     * to be replaced
     */
    /* now find the second '^' */
    if ((second = s.indexOf('^', 1)) < 0) {
      writeToOutput(t, "Invalid substitution.\r\n");
      return 1;
    }
    String first = s.substring(1, second);
    String sec = s.substring(second + 1);

    /* now, see if the contents of the first string appear in the original */
    if ((strpos = orig.indexOf(first)) < 0) {
      writeToOutput(t, "Invalid substitution.\r\n");
      return 1;
    }
    /* now, we construct the new string for output. */

    /* first, everything in the original, up to the string to be replaced */
    newsub.append(orig, 0, strpos);

    /* now, the replacement string */
    newsub.append(
        sec, 0, Math.min(sec.length(), Math.max(0, MAX_INPUT_LENGTH - newsub.length() - 1)));

    /* now, if there's anything left in the original after the string to
     * replaced, copy that too. */
    if ((strpos + first.length()) < orig.length()) {
      String rest = orig.substring(strpos + first.length());
      newsub.append(
          rest, 0, Math.min(rest.length(), Math.max(0, MAX_INPUT_LENGTH - newsub.length() - 1)));
    }

    /* terminate the string in case of an overflow from strncat */
    if (newsub.length() > MAX_INPUT_LENGTH - 1) {
      newsub.setLength(MAX_INPUT_LENGTH - 1);
    }
    subst.setLength(0);
    subst.append(newsub);

    return 0;
  }

  public static void closeSocket(DescriptorData d) {
    DescriptorData temp;

    /* REMOVE_FROM_LIST(d, descriptor_list, next); */
    if (d == game.descriptorList) {
      game.descriptorList = d.getNext();
    } else {
      temp = game.descriptorList;
      while (temp != null && temp.getNext() != d) {
        temp = temp.getNext();
      }
      if (temp != null) {
        temp.setNext(d.getNext());
      }
    }
    try {
      if (d.getChannel() != null) {
        d.getChannel().close();
      }
    } catch (java.io.IOException e) {
      /* CLOSE_SOCKET ignores errors */
    }
    flushQueues(d);

    /* Forget snooping */
    if (d.getSnooping() != null) {
      d.getSnooping().setSnoopBy(null);
    }

    if (d.getSnoopBy() != null) {
      writeToOutput(d.getSnoopBy(), "Your victim is no longer among us.\r\n");
      d.getSnoopBy().setSnooping(null);
    }

    if (d.getCharacter() != null) {
      /* If we're switched, this resets the mobile taken. */
      d.getCharacter().setDesc(null);

      if (d.getState() == ConnectionState.PLAYING || d.getState() == ConnectionState.DISCONNECT) {
        CharData linkChallenged = d.getOriginal() != null ? d.getOriginal() : d.getCharacter();

        /* We are guaranteed to have a person. */
        act("$n has lost $s link.", true, linkChallenged, null, null, TO_ROOM);
        saveChar(linkChallenged);
        mudlog(
            NRM,
            MAX(LVL_IMMORT, linkChallenged.getInvisLevel()),
            true,
            "Closing link to: %s.",
            linkChallenged.getName());
      } else {
        mudlog(
            CMP,
            LVL_IMMORT,
            true,
            "Losing player: %s.",
            d.getCharacter().getName() != null ? d.getCharacter().getName() : "<null>");
        freeChar(d.getCharacter());
      }
    } else {
      mudlog(CMP, LVL_IMMORT, true, "Losing descriptor without char.");
    }

    /* JE 2/22/95 -- part of my unending quest to make switch stable */
    if (d.getOriginal() != null && d.getOriginal().getDesc() != null) {
      d.getOriginal().setDesc(null);
    }
  }

  public static void checkIdlePasswords() {
    DescriptorData d;
    DescriptorData nextD;

    for (d = game.descriptorList; d != null; d = nextD) {
      nextD = d.getNext();
      if (d.getState() != ConnectionState.PASSWORD && d.getState() != ConnectionState.GET_NAME) {
        continue;
      }
      if (d.getIdleTics() == 0) {
        d.setIdleTics(d.getIdleTics() + 1);
        continue;
      } else {
        echoOn(d);
        writeToOutput(d, "\r\nTimed out... goodbye.\r\n");
        d.setState(ConnectionState.CLOSE);
      }
    }
  }

  public static int sendToChar(CharData ch, String messg, Object... args) {
    if (ch.getDesc() != null && messg != null && !messg.isEmpty()) {
      return vwriteToOutput(ch.getDesc(), messg, args);
    }
    return 0;
  }

  public static void sendToAll(String messg, Object... args) {
    DescriptorData i;

    if (messg == null) {
      return;
    }

    for (i = game.descriptorList; i != null; i = i.getNext()) {
      if (i.getState() != ConnectionState.PLAYING) {
        continue;
      }

      vwriteToOutput(i, messg, args);
    }
  }

  public static void sendToOutdoor(String messg, Object... args) {
    DescriptorData i;

    if (messg == null || messg.isEmpty()) {
      return;
    }

    for (i = game.descriptorList; i != null; i = i.getNext()) {
      if (i.getState() != ConnectionState.PLAYING || i.getCharacter() == null) {
        continue;
      }
      if (!i.getCharacter().isAwake() || !i.getCharacter().outside()) {
        continue;
      }

      vwriteToOutput(i, messg, args);
    }
  }

  public static void sendToRoom(int room, String messg, Object... args) {
    CharData i;

    if (messg == null) {
      return;
    }

    for (i = game.world[room].getPeople(); i != null; i = i.getNextInRoom()) {
      if (i.getDesc() == null) {
        continue;
      }

      vwriteToOutput(i.getDesc(), messg, args);
    }
  }

  public static final String ACTNULL = "<NULL>";

  /* higher-level communication: the act() function */
  public static void performAct(
      String orig, CharData ch, ObjData obj, Object victObj, CharData to) {
    String i = null;
    StringBuilder buf = new StringBuilder();
    boolean uppercasenext = false;
    int o = 0;

    for (; ; ) {
      char cur = o < orig.length() ? orig.charAt(o) : 0;
      if (cur == '$') {
        o++;
        char code = o < orig.length() ? orig.charAt(o) : 0;
        switch (code) {
          case 'n':
            i = ch.pers(to);
            break;
          case 'N':
            i = victObj == null ? ACTNULL : ((CharData) victObj).pers(to);
            break;
          case 'm':
            i = ch.himHer();
            break;
          case 'M':
            i = victObj == null ? ACTNULL : ((CharData) victObj).himHer();
            break;
          case 's':
            i = ch.hisHer();
            break;
          case 'S':
            i = victObj == null ? ACTNULL : ((CharData) victObj).hisHer();
            break;
          case 'e':
            i = ch.heShe();
            break;
          case 'E':
            i = victObj == null ? ACTNULL : ((CharData) victObj).heShe();
            break;
          case 'o':
            i = obj == null ? ACTNULL : obj.nameFor(to);
            break;
          case 'O':
            i = victObj == null ? ACTNULL : ((ObjData) victObj).nameFor(to);
            break;
          case 'p':
            i = obj == null ? ACTNULL : obj.shortDescFor(to);
            break;
          case 'P':
            i = victObj == null ? ACTNULL : ((ObjData) victObj).shortDescFor(to);
            break;
          case 'a':
            i = obj == null ? ACTNULL : obj.sana();
            break;
          case 'A':
            i = victObj == null ? ACTNULL : ((ObjData) victObj).sana();
            break;
          case 'T':
            i = victObj == null ? ACTNULL : (String) victObj;
            break;
          case 'F':
            i = victObj == null ? ACTNULL : Handler.fname((String) victObj);
            break;
          /* uppercase previous word */
          case 'u':
            {
              int j;
              for (j = buf.length(); j > 0 && !isspace(buf.charAt(j - 1)); j--) {}
              if (j != buf.length()) {
                buf.setCharAt(j, UPPER(buf.charAt(j)));
              }
              i = "";
              break;
            }
          /* uppercase next word */
          case 'U':
            uppercasenext = true;
            i = "";
            break;
          case '$':
            i = "$";
            break;
          default:
            log("SYSERR: Illegal $-code to act(): %c", code);
            log("SYSERR: %s", orig.substring(Math.min(o, orig.length())));
            i = "";
            break;
        }
        for (int k = 0; k < i.length(); k++) {
          char c = i.charAt(k);
          if (uppercasenext && !isspace(c)) {
            c = UPPER(c);
            uppercasenext = false;
          }
          buf.append(c);
        }
        o++;
      } else if (cur == 0) {
        break;
      } else {
        o++;
        buf.append(cur);
        if (uppercasenext && !isspace(cur)) {
          buf.setCharAt(buf.length() - 1, UPPER(cur));
          uppercasenext = false;
        }
      }
    }

    buf.append("\r\n");

    writeToOutput(to.getDesc(), "%s", CAP(buf.toString()));
  }

  private static boolean SENDOK(CharData ch, int toSleeping) {
    return ch.getDesc() != null
        && (toSleeping != 0 || ch.isAwake())
        && (ch.isNpc() || !ch.isPlayerFlagged(PlayerFlag.WRITING));
  }

  public static void act(
      String str, boolean hideInvisible, CharData ch, ObjData obj, Object victObj, int type) {
    CharData to;
    int toSleeping;

    if (str == null || str.isEmpty()) {
      return;
    }

    /*
     * Warning: the following TO_SLEEP code is a hack.
     *
     * I wanted to be able to tell act to deliver a message regardless of sleep
     * without adding an additional argument.  TO_SLEEP is 128 (a single bit
     * high up).  It's ONLY legal to combine TO_SLEEP with one other TO_x
     * command.  It's not legal to combine TO_x's with each other otherwise.
     * TO_SLEEP only works because its value "happens to be" a single bit;
     * do not change it to something else.  In short, it is a hack.
     */

    /* check if TO_SLEEP is there, and remove it if it is. */
    if ((toSleeping = (type & TO_SLEEP)) != 0) {
      type &= ~TO_SLEEP;
    }

    if (type == TO_CHAR) {
      if (ch != null && SENDOK(ch, toSleeping)) {
        performAct(str, ch, obj, victObj, ch);
      }
      return;
    }

    if (type == TO_VICT) {
      if ((to = (CharData) victObj) != null && SENDOK(to, toSleeping)) {
        performAct(str, ch, obj, victObj, to);
      }
      return;
    }
    /* ASSUMPTION: at this point we know type must be TO_NOTVICT or TO_ROOM */

    if (ch != null && ch.getInRoom() != NOWHERE) {
      to = game.world[ch.getInRoom()].getPeople();
    } else if (obj != null && obj.getInRoom() != NOWHERE) {
      to = game.world[obj.getInRoom()].getPeople();
    } else {
      log("SYSERR: no valid target to act()!");
      return;
    }

    for (; to != null; to = to.getNextInRoom()) {
      if (!SENDOK(to, toSleeping) || (to == ch)) {
        continue;
      }
      if (hideInvisible && ch != null && !to.canSee(ch)) {
        continue;
      }
      if (type != TO_ROOM && to == victObj) {
        continue;
      }
      performAct(str, ch, obj, victObj, to);
    }
  }

  /* ******************************************************************
   *  main, init_game, init_socket and the game loop                    *
   ****************************************************************** */

  /* globals defined in comm.c */

  /* Java: the "mother" socket and a selector used only to sleep when idle */
  private static java.nio.channels.ServerSocketChannel motherDesc;
  private static volatile java.nio.channels.Selector motherSelector;

  public static void main(String[] argv) {
    int port;
    int pos = 0;
    String dir;

    port = Config.DFLT_PORT;
    dir = Config.DFLT_DIR;

    while ((pos < argv.length) && argv[pos].startsWith("-")) {
      String a = argv[pos];
      switch (a.length() > 1 ? a.charAt(1) : 0) {
        case 'o':
          if (a.length() > 2) {
            Config.logname = a.substring(2);
          } else if (++pos < argv.length) {
            Config.logname = argv[pos];
          } else {
            System.out.println("SYSERR: File name to log to expected after option -o.");
            exit(1);
          }
          break;
        case 'd':
          if (a.length() > 2) {
            dir = a.substring(2);
          } else if (++pos < argv.length) {
            dir = argv[pos];
          } else {
            System.out.println("SYSERR: Directory arg expected after option -d.");
            exit(1);
          }
          break;
        case 'm':
          game.miniMud = true;
          game.noRentCheck = true;
          System.out.println("Running in minimized mode & with no rent check.");
          break;
        case 'c':
          game.scheck = true;
          System.out.println("Syntax check mode enabled.");
          break;
        case 'q':
          game.noRentCheck = true;
          System.out.println("Quick boot mode -- rent check supressed.");
          break;
        case 'r':
          game.circleRestrict = 1;
          System.out.println("Restricting game -- no new players allowed.");
          break;
        case 's':
          game.noSpecials = true;
          System.out.println("Suppressing assignment of special routines.");
          break;
        case 'h':
          System.out.print(
              "Usage: dukemud [-c] [-m] [-q] [-r] [-s] [-d pathname] [port #]\n"
                  + "  -c             Enable syntax check mode.\n"
                  + "  -d <directory> Specify library directory (defaults to 'lib').\n"
                  + "  -h             Print this command line argument help.\n"
                  + "  -m             Start in mini-MUD mode.\n"
                  + "  -o <file>      Write log to <file> instead of stderr.\n"
                  + "  -q             Quick boot (doesn't scan rent for object limits)\n"
                  + "  -r             Restrict MUD -- no new players allowed.\n"
                  + "  -s             Suppress special procedure assignments.\n");
          exit(0);
          break;
        default:
          System.out.printf(
              "SYSERR: Unknown option -%c in argument string.\n",
              a.length() > 1 ? a.charAt(1) : '?');
          break;
      }
      pos++;
    }

    if (pos < argv.length) {
      if (!isdigit(argv[pos].isEmpty() ? 0 : argv[pos].charAt(0))) {
        System.out.println("Usage: dukemud [-c] [-m] [-q] [-r] [-s] [-d pathname] [port #]");
        exit(1);
      } else if ((port = atoi(argv[pos])) <= 1024) {
        System.out.printf("SYSERR: Illegal port number %d.\n", port);
        exit(1);
      }
    }

    /* All arguments have been parsed, try to open log file. */
    setupLog(Config.logname);

    /*
     * Moved here to distinguish command line options and to show up
     * in the log if stderr is redirected to a file.
     */
    log("%s", Constants.circlemudVersion);

    /* chdir(dir) */
    if (!new java.io.File(dir).isDirectory()) {
      System.err.println(
          "SYSERR: Fatal error changing to data directory: No such file or directory");
      exit(1);
    }
    CFile.cwd = dir;
    log("Using %s as data directory.", dir);

    if (game.scheck) {
      bootWorld();
    } else {
      log("Running game on port %d.", port);
      initGame(port);
    }

    log("Clearing game world.");
    /* destroy_db(): garbage collected */

    if (!game.scheck) {
      log("Clearing other memory.");
      freePlayerIndex(); /* db.c */
      freeTextFiles(); /* db.c */
      freeHelp(); /* db.c */
      /*
       * free_messages, clear_free_list, Board_clear_all, free_social_messages, Free_Invalid_List:
       * garbage collected
       */
    }

    log("Done.");
    exit(0);
  }

  public static void recordUsage() {
    int socketsConnected = 0;
    int socketsPlaying = 0;
    DescriptorData d;

    for (d = game.descriptorList; d != null; d = d.getNext()) {
      socketsConnected++;
      if (d.getState() == ConnectionState.PLAYING) {
        socketsPlaying++;
      }
    }

    log("nusage: %-3d sockets connected, %-3d sockets playing", socketsConnected, socketsPlaying);

    /* rusage line (getrusage) has no portable Java equivalent; omitted */
  }

  /* ****************************************************************
   *       signal handlers (comm.c signal_setup)                      *
   **************************************************************** */

  public static void rereadWizlists() {
    game.rereadWizlist = true;
  }

  public static void unrestrictGame() {
    game.emergencyUnban = true;
  }

  /* Dying anyway... */
  public static void checkpointing() {
    if (game.tics == 0) {
      log("SYSERR: CHECKPOINT shutdown: tics not updated. (Infinite loop suspected)");
      Runtime.getRuntime().halt(134); /* abort() */
    } else {
      game.tics = 0;
    }
    /*
     * In C the SIGALRM interrupts the blocking select() of the no-connections
     * sleep, the loop runs once and tics is updated.  Do the same here.
     */
    if (motherSelector != null) {
      motherSelector.wakeup();
    }
  }

  /* Dying anyway... */
  public static void hupsig() {
    log("SYSERR: Received SIGHUP, SIGINT, or SIGTERM.  Shutting down...");
    Runtime.getRuntime().halt(1); /* exit(1) */
  }

  private static void mySignal(String name, Runnable handler) {
    try {
      sun.misc.Signal.handle(new sun.misc.Signal(name), sig -> handler.run());
    } catch (Throwable e) {
      /* signal not supported on this platform: ignore like a failed sigaction() */
    }
  }

  public static void signalSetup() {
    /* user signal 1: reread wizlists.  Used by autowiz system. */
    mySignal("USR1", Comm::rereadWizlists);

    /*
     * user signal 2: unrestrict game.  Used for emergencies if you lock
     * yourself out of the MUD somehow.  (Duh...)
     */
    mySignal("USR2", Comm::unrestrictGame);

    /*
     * set up the deadlock-protection so that the MUD aborts itself if it gets
     * caught in an infinite loop for more than 3 minutes.
     */
    java.util.concurrent.ScheduledExecutorService t =
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
          Thread th = new Thread(r, "checkpointing");
          th.setDaemon(true);
          return th;
        });
    t.scheduleAtFixedRate(Comm::checkpointing, 180, 180, java.util.concurrent.TimeUnit.SECONDS);

    /* just to be on the safe side: */
    mySignal("HUP", Comm::hupsig);
    mySignal("INT", Comm::hupsig);
    mySignal("TERM", Comm::hupsig);
    mySignal("PIPE", () -> {});
    mySignal("ALRM", () -> {});
  }

  /* Init sockets, run game, and cleanup sockets */
  public static void initGame(int port) {
    /* We don't want to restart if we crash before we get up. */
    touch(KILLSCRIPT_FILE);

    CircleRandom.circleSrandom(time(0));

    log("Finding player limit.");
    game.maxPlayers = getMaxPlayers();

    log("Opening mother connection.");
    initSocket(port);

    bootDb();

    log("Signal trapping.");
    signalSetup();

    /* If we made it this far, we will be able to restart without problem. */
    new java.io.File(CFile.cwd.isEmpty() ? KILLSCRIPT_FILE : CFile.cwd + "/" + KILLSCRIPT_FILE)
        .delete(); /* remove() */

    log("Entering game loop.");

    gameLoop();

    ObjSave.crashSaveAll();

    log("Closing all sockets.");
    while (game.descriptorList != null) {
      closeSocket(game.descriptorList);
    }

    try {
      motherDesc.close();
    } catch (java.io.IOException e) {
      /* CLOSE_SOCKET */
    }
    game.playerFl.fclose();

    log("Saving current MUD time.");
    saveMudTime(game.timeInfo);

    if (game.circleReboot != 0) {
      log("Rebooting.");
      exit(52); /* what's so great about HHGTTG, anyhow? */
    }
    log("Normal termination of game.");
  }

  /*
   * init_socket sets up the mother descriptor - creates the socket, sets
   * its options up, binds it, and listens.
   */
  public static void initSocket(int port) {
    try {
      java.nio.channels.ServerSocketChannel s = java.nio.channels.ServerSocketChannel.open();
      s.setOption(java.net.StandardSocketOptions.SO_REUSEADDR, true);
      s.bind(new java.net.InetSocketAddress(port), 5);
      s.configureBlocking(false); /* nonblock(s) */
      motherSelector = java.nio.channels.Selector.open();
      s.register(motherSelector, java.nio.channels.SelectionKey.OP_ACCEPT);
      motherDesc = s;
    } catch (java.io.IOException e) {
      System.err.println("SYSERR: bind: " + e.getMessage());
      exit(1);
    }
  }

  public static int getMaxPlayers() {
    int maxDescs;
    String method = "rlimit";

    /*
     * Java: there is no getrlimit(); report the same figure the C code gets with an unlimited
     * rlimit
     */
    maxDescs = Config.maxPlaying + NUM_RESERVED_DESCS;
    /* now calculate max _players_ based on max descs */
    maxDescs = MIN(Config.maxPlaying, maxDescs - NUM_RESERVED_DESCS);
    if (maxDescs <= 0) {
      log("SYSERR: Non-positive max player limit!  (Set at %d using %s).", maxDescs, method);
      exit(1);
    }
    log("   Setting player limit to %d using %s.", maxDescs, method);
    return maxDescs;
  }

  /*
   * game_loop contains the main loop which drives the entire MUD.  It
   * cycles once every 0.10 seconds and is responsible for accepting new
   * new connections, polling existing connections for input, dequeueing
   * output and sending it out to players, and calling "heartbeat" functions
   * such as mobile_activity().
   *
   * Java: select() is replaced by polling every non-blocking channel; a
   * read that returns nothing is the same as "not in the input set".
   */
  public static void gameLoop() {
    long lastTime;
    long optTime = OPT_USEC * 1000L;
    long processTime;
    long tempTime;
    long beforeSleep;
    long now;
    long timeout;
    StringBuilder comm = new StringBuilder();
    DescriptorData d;
    DescriptorData nextD;
    int pulse = 0;
    int missedPulses;
    IntRef aliased = new IntRef();

    lastTime = System.nanoTime();

    /* The Main Loop.  The Big Cheese.  The Top Dog.  The Head Honcho.  The.. */
    while (game.circleShutdown == 0) {

      /* Sleep if we don't have any connections */
      if (game.descriptorList == null) {
        log("No connections.  Going to sleep.");
        /* not in C: sleeping is not a stall (C's idle-from-boot watchdog would abort) */
        game.tics++;
        try {
          motherSelector.select();
          if (motherSelector.selectedKeys().isEmpty()) {
            log("Waking up to process signal.");
          } /* C: select() returned EINTR */ else {
            log("New connection.  Waking up.");
          }
          motherSelector.selectedKeys().clear();
        } catch (java.io.IOException e) {
          System.err.println("SYSERR: Select coma: " + e.getMessage());
        }
        lastTime = System.nanoTime();
      }

      /*
       * At this point, we have completed all input, output and heartbeat
       * activity from the previous iteration, so we have to put ourselves
       * to sleep until the next 0.1 second tick.  The first step is to
       * calculate how long we took processing the previous iteration.
       */
      beforeSleep = System.nanoTime();
      processTime = Math.max(0, beforeSleep - lastTime);

      /*
       * If we were asleep for more than one pass, count missed pulses and sleep
       * until we're resynchronized with the next upcoming pulse.
       */
      if (processTime < optTime) {
        missedPulses = 0;
      } else {
        missedPulses = (int) (processTime / optTime);
        processTime = processTime % optTime;
      }

      /* Calculate the time we should wake up */
      tempTime = Math.max(0, optTime - processTime);
      lastTime = beforeSleep + tempTime;

      /* Now keep sleeping until that time has come */
      now = System.nanoTime();
      timeout = Math.max(0, lastTime - now);

      /* Go to sleep */
      do {
        circleSleep(timeout);
        now = System.nanoTime();
        timeout = Math.max(0, lastTime - now);
      } while (timeout != 0);

      /* If there are new connections waiting, accept them. */
      newDescriptorIfPending();

      /* Process descriptors with input pending */
      for (d = game.descriptorList; d != null; d = nextD) {
        nextD = d.getNext();
        if (processInput(d) < 0) {
          closeSocket(d);
        }
      }

      /* Process commands we just read from process_input */
      for (d = game.descriptorList; d != null; d = nextD) {
        nextD = d.getNext();

        /*
         * Not combined to retain --(d->wait) behavior. -gg 2/20/98
         * If no wait state, no subtraction.  If there is a wait
         * state then 1 is subtracted. Therefore we don't go less
         * than 0 ever and don't require an 'if' bracket. -gg 2/27/99
         */
        if (d.getCharacter() != null) {
          d.getCharacter()
              .setWaitState(
                  d.getCharacter().getWaitState() - (d.getCharacter().getWaitState() > 0 ? 1 : 0));

          if (d.getCharacter().getWaitState() != 0) {
            continue;
          }
        }

        if (!getFromQ(d.getInput(), comm, aliased)) {
          continue;
        }

        if (d.getCharacter() != null) {
          /* Reset the idle timer & pull char back from void if necessary */
          d.getCharacter().getCharSpecials().setTimer(0);
          if (d.getState() == ConnectionState.PLAYING && d.getCharacter().getWasIn() != NOWHERE) {
            if (d.getCharacter().getInRoom() != NOWHERE) {
              Handler.charFromRoom(d.getCharacter());
            }
            Handler.charToRoom(d.getCharacter(), d.getCharacter().getWasIn());
            d.getCharacter().setWasIn(NOWHERE);
            act("$n has returned.", true, d.getCharacter(), null, null, TO_ROOM);
          }
          d.getCharacter().setWaitState(1);
        }
        d.setHasPrompt(false);

        if (d.getStr() != null) /* Writing boards, mail, etc. */ {
          Modify.stringAdd(d, comm.toString());
        } else if (d.getShowstrCount() != 0) /* Reading something w/ pager */ {
          Modify.showString(d, comm.toString());
        } else if (d.getState() != ConnectionState.PLAYING) /* In menus, etc. */ {
          Interpreter.nanny(d, comm.toString());
        } else {
          /* else: we're playing normally. */
          if (aliased.value != 0) /* To prevent recursive aliases. */ {
            d.setHasPrompt(true);
          } /* To get newline before next cmd output. */ else if (Interpreter.performAlias(
              d, comm)) /* Run it through aliasing system */ {
            getFromQ(d.getInput(), comm, aliased);
          }
          Interpreter.commandInterpreter(
              d.getCharacter(), comm.toString()); /* Send it to interpreter */
        }
      }

      /* Send queued output out to the operating system (ultimately to user). */
      for (d = game.descriptorList; d != null; d = nextD) {
        nextD = d.getNext();
        if (d.getOutput().length() != 0) {
          /* Output for this player is ready. */

          processOutput(d);
          if (d.getBufptr() == 0) /* All output sent. */ {
            d.setHasPrompt(true);
          }
        }
      }

      /* Print prompts for other descriptors who had no other output */
      for (d = game.descriptorList; d != null; d = d.getNext()) {
        if (!d.getHasPrompt() && d.getBufptr() == 0) {
          writeToDescriptor(d, makePrompt(d));
          d.setHasPrompt(true);
        }
      }

      /* Kick out folks in the ConnectionState.CLOSE or ConnectionState.DISCONNECT state */
      for (d = game.descriptorList; d != null; d = nextD) {
        nextD = d.getNext();
        if (d.getState() == ConnectionState.CLOSE || d.getState() == ConnectionState.DISCONNECT) {
          closeSocket(d);
        }
      }

      /*
       * Now, we execute as many pulses as necessary--just one if we haven't
       * missed any pulses, or make up for lost time if we missed a few
       * pulses by sleeping for too long.
       */
      missedPulses++;

      if (missedPulses <= 0) {
        log("SYSERR: **BAD** MISSED_PULSES NONPOSITIVE (%d), TIME GOING BACKWARDS!!", missedPulses);
        missedPulses = 1;
      }

      /* If we missed more than 30 seconds worth of pulses, just do 30 secs */
      if (missedPulses > 30 * PASSES_PER_SEC) {
        log("SYSERR: Missed %d seconds worth of pulses.", missedPulses / PASSES_PER_SEC);
        missedPulses = 30 * PASSES_PER_SEC;
      }

      /* Now execute the heartbeat functions */
      while (missedPulses-- != 0) {
        heartbeat(++pulse);
      }

      /* Check for any signals we may have received. */
      if (game.rereadWizlist) {
        game.rereadWizlist = false;
        mudlog(CMP, LVL_IMMORT, true, "Signal received - rereading wizlists.");
        rebootWizlists();
      }
      if (game.emergencyUnban) {
        game.emergencyUnban = false;
        mudlog(
            BRF, LVL_IMMORT, true, "Received SIGUSR2 - completely unrestricting game (emergent)");
        game.banList = null;
        game.numInvalid = 0;
        game.circleRestrict = 0;
      }

      /* Roll pulse over after 10 hours */
      if (pulse >= (10 * 60 * 60 * PASSES_PER_SEC)) {
        pulse = 0;
      }

      /* Update tics for deadlock protection (UNIX only) */
      game.tics++;
    }
  }

  public static void heartbeat(int pulse) {
    if ((pulse % PULSE_ZONE) == 0) {
      zoneUpdate();
    }

    if ((pulse % PULSE_IDLEPWD) == 0) /* 15 seconds */ {
      checkIdlePasswords();
    }

    if ((pulse % PULSE_MOBILE) == 0) {
      MobAct.mobileActivity();
    }
    if ((pulse % PULSE_VIOLENCE) == 0) {
      Fight.performViolence();
    }

    if ((pulse % (SECS_PER_MUD_HOUR * PASSES_PER_SEC)) == 0) {
      Weather.weatherAndTime(true);
      Magic.affectUpdate();
      Limits.pointUpdate();
      game.playerFl.fflush();
    }

    if (Config.autoSave && (pulse % PULSE_AUTOSAVE) == 0) {
      /* 1 minute */
      if (++game.minsSinceCrashsave >= Config.autosaveTime) {
        game.minsSinceCrashsave = 0;
        ObjSave.crashSaveAll();
        House.houseSaveAll();
      }
    }

    if ((pulse % PULSE_USAGE) == 0) {
      recordUsage();
    }

    if ((pulse % PULSE_TIMESAVE) == 0) {
      saveMudTime(game.timeInfo);
    }

    /* Every pulse! Don't want them to stink the place up... */
    Handler.extractPendingChars();
  }

  /* circle_sleep: timeout in nanoseconds */
  public static void circleSleep(long timeoutNs) {
    try {
      Thread.sleep(timeoutNs / 1000000L, (int) (timeoutNs % 1000000L));
    } catch (InterruptedException e) {
      /* EINTR is not an error */
    }
  }

  /* If there are new connections waiting, accept them (the FD_ISSET(mother_desc) test). */
  private static void newDescriptorIfPending() {
    /* non-blocking accept(): null (-1) means nothing is waiting */
    while (newDescriptor() >= 0) {}
  }

  public static int newDescriptor() {
    java.nio.channels.SocketChannel desc;
    int socketsConnected = 0;
    DescriptorData newd;

    /* accept the new connection */
    try {
      desc = motherDesc.accept();
      if (desc == null) {
        return -1;
      }
      /* keep it from blocking */
      desc.configureBlocking(false);
    } catch (java.io.IOException e) {
      System.err.println("SYSERR: accept: " + e.getMessage());
      return -1;
    }

    /* make sure we have room for it */
    for (newd = game.descriptorList; newd != null; newd = newd.getNext()) {
      socketsConnected++;
    }

    newd = new DescriptorData();
    newd.setChannel(desc);

    if (socketsConnected >= game.maxPlayers) {
      writeToDescriptor(newd, "Sorry, CircleMUD is full right now... please try again later!\r\n");
      try {
        desc.close();
      } catch (java.io.IOException e) {
        /* CLOSE_SOCKET */
      }
      return 0;
    }

    /* find the sitename */
    java.net.InetAddress peer = ((java.net.InetSocketAddress) safeRemote(desc)).getAddress();
    String host;
    if (Config.nameserverIsSlow) {
      host = peer.getHostAddress();
    } else {
      host = peer.getHostName();
    } /* gethostbyaddr(); falls back to the numeric address */
    newd.setHost(strlcpyCopy(host, HOST_LENGTH + 1));

    /* determine if the site is banned */
    if (Ban.isbanned(newd) == BAN_ALL) {
      try {
        desc.close();
      } catch (java.io.IOException e) {
        /* CLOSE_SOCKET */
      }
      mudlog(CMP, LVL_GOD, true, "Connection attempt denied from [%s]", newd.getHost());
      return 0;
    }

    /* initialize descriptor data */
    newd.setDescriptor(desc.hashCode());
    newd.setIdleTics(0);
    newd.setOutput(new StringBuilder());
    newd.setBufspace(SMALL_BUFSIZE - 1);
    newd.setLoginTime(time(0));
    newd.setBufptr(0);
    newd.setHasPrompt(true); /* prompt is part of greetings */
    newd.setState(ConnectionState.GET_NAME);

    /*
     * This isn't exactly optimal but allows us to make a design choice.
     * Do we embed the history in descriptor_data or keep it dynamically
     * allocated and allow a user defined history size?
     */
    newd.setHistory(new String[HISTORY_SIZE]);

    if (++game.lastDesc == 1000) {
      game.lastDesc = 1;
    }
    newd.setDescNum(game.lastDesc);

    /* prepend to list */
    newd.setNext(game.descriptorList);
    game.descriptorList = newd;

    writeToOutput(newd, "%s", game.GREETINGS);

    return 0;
  }

  private static java.net.SocketAddress safeRemote(java.nio.channels.SocketChannel c) {
    try {
      return c.getRemoteAddress();
    } catch (java.io.IOException e) {
      return new java.net.InetSocketAddress(0);
    }
  }

  /* setup_log: -o <file> redirects the log (stderr) to a file, like freopen() */
  public static void setupLog(String filename) {
    if (filename == null || filename.isEmpty()) {
      System.out.println("Using file descriptor for logging.");
      return;
    }
    try {
      System.setErr(
          new java.io.PrintStream(new java.io.FileOutputStream(filename), true, "ISO-8859-1"));
      System.out.printf("Using log file '%s'%s.\n", filename, " with redirection");
    } catch (java.io.IOException e) {
      System.out.printf("SYSERR: Error opening file '%s': %s\n", filename, e.getMessage());
      System.out.println("SYSERR: Couldn't open anything to log to, giving up.");
      exit(1);
    }
  }
}
