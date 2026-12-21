// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): boards.c, boards.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: boards.c                                      Part of CircleMUD *
// *  Usage: handling of multiple bulletin boards                            *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: boards.h                                      Part of CircleMUD *
// *  Usage: header file for bulletin boards                                 *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Db.LIB_ETC;
import static com.dukemud.Db.atoi;
import static com.dukemud.Db.realObject;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.isname;
import static com.dukemud.Interpreter.deleteDoubledollar;
import static com.dukemud.Interpreter.isNumber;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Modify.pageString;
import static com.dukemud.Modify.stringWrite;
import static com.dukemud.Structs.LVL_FREEZE;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_GRGOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.asctime;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.strlcpyCopy;
import static com.dukemud.Utils.time;

import com.dukemud.Structs.Special;
import com.dukemud.Structs.StrRef;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ObjData;
import com.dukemud.type.ConnectionState;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Port of CircleMUD 3.1 boards.c and boards.h: bulletin boards.
 *
 * <p>Written by Jeremy Elson (jelson@circlemud.org). The board files are written as raw C structs
 * of 64-bit Linux: struct board_msginfo is 32 bytes (slot_num int@0, heading pointer@8, level
 * int@16, heading_len int@20, message_len int@24).
 */
public final class Boards {
  private Boards() {}

  /* ---------------------------------------------------------------- boards.h */

  /* Format:  vnum, read lvl, write lvl, remove lvl, filename, 0 at end */
  public static final int NUM_OF_BOARDS = 4; /* change if needed! */
  public static final int MAX_BOARD_MESSAGES = 60; /* arbitrary -- change if needed */
  public static final int MAX_MESSAGE_LENGTH = 4096; /* arbitrary -- change if needed */

  public static final int INDEX_SIZE = ((NUM_OF_BOARDS * MAX_BOARD_MESSAGES) + 5);

  public static final long BOARD_MAGIC = 1048575; /* arbitrary number - see modify.c */

  public static final class BoardInfoType {
    public int vnum; /* vnum of this board */
    public int readLvl; /* min level to read messages on this board */
    public int writeLvl; /* min level to write messages on this board */
    public int removeLvl; /* min level to remove messages from this board */
    public String filename; /* file to save this board to */
    public int rnum; /* rnum of this board */

    BoardInfoType(int vnum, int readLvl, int writeLvl, int removeLvl, String filename, int rnum) {
      this.vnum = vnum;
      this.readLvl = readLvl;
      this.writeLvl = writeLvl;
      this.removeLvl = removeLvl;
      this.filename = filename;
      this.rnum = rnum;
    }
  }

  public static final class BoardMsginfo {
    public int slotNum; /* pos of message in "master index" */
    public String heading; /* pointer to message's heading */
    public int level; /* level of poster */
    public int headingLen; /* size of header (for file write) */
    public int messageLen; /* size of message text (for file write) */

    void clear() {
      slotNum = 0;
      heading = null;
      level = 0;
      headingLen = 0;
      messageLen = 0;
    }
  }

  public static int BOARD_VNUM(int i) {
    return boardInfo[i].vnum;
  }

  public static int READ_LVL(int i) {
    return boardInfo[i].readLvl;
  }

  public static int WRITE_LVL(int i) {
    return boardInfo[i].writeLvl;
  }

  public static int REMOVE_LVL(int i) {
    return boardInfo[i].removeLvl;
  }

  public static String FILENAME(int i) {
    return boardInfo[i].filename;
  }

  public static int BOARD_RNUM(int i) {
    return boardInfo[i].rnum;
  }

  public static void BOARD_RNUM(int i, int v) {
    boardInfo[i].rnum = v;
  }

  public static BoardMsginfo NEW_MSG_INDEX(int hnum) {
    return msgIndex[hnum][numOfMsgs[hnum]];
  }

  public static String MSG_HEADING(int bnum, int mnum) {
    return msgIndex[bnum][mnum].heading;
  }

  public static int MSG_SLOTNUM(int bnum, int mnum) {
    return msgIndex[bnum][mnum].slotNum;
  }

  public static int MSG_LEVEL(int bnum, int mnum) {
    return msgIndex[bnum][mnum].level;
  }

  /* ---------------------------------------------------------------- boards.c */

  /* Board appearance order. */
  private static final boolean NEWEST_AT_TOP = false;

  /*
  format: vnum, read lvl, write lvl, remove lvl, filename, 0 at end
  Be sure to also change NUM_OF_BOARDS in board.h
  */
  public static final BoardInfoType[] boardInfo = {
    new BoardInfoType(3099, 0, 0, LVL_GOD, LIB_ETC + "board.mort", 0),
    new BoardInfoType(3098, LVL_IMMORT, LVL_IMMORT, LVL_GRGOD, LIB_ETC + "board.immort", 0),
    new BoardInfoType(3097, LVL_IMMORT, LVL_FREEZE, LVL_IMPL, LIB_ETC + "board.freeze", 0),
    new BoardInfoType(3096, 0, 0, LVL_IMMORT, LIB_ETC + "board.social", 0),
  };

  /*
   * char *msg_storage[INDEX_SIZE]: in C, descriptor_data.str is a pointer to one of these
   * array elements (a char **), so each slot is a persistent StrRef; identity of the StrRef
   * stands for pointer equality.
   */
  public static final StrRef[] msgStorage = new StrRef[INDEX_SIZE];
  private static final String[] msgStorageVal = new String[INDEX_SIZE];
  public static final int[] msgStorageTaken = new int[INDEX_SIZE];
  public static final int[] numOfMsgs = new int[NUM_OF_BOARDS];
  public static Command acmdRead;
  public static Command acmdLook;
  public static Command acmdExamine;
  public static Command acmdWrite;
  public static Command acmdRemove;
  public static final BoardMsginfo[][] msgIndex =
      new BoardMsginfo[NUM_OF_BOARDS][MAX_BOARD_MESSAGES];

  static {
    for (int i = 0; i < INDEX_SIZE; i++) {
      final int slot = i;
      msgStorage[i] = StrRef.of(() -> msgStorageVal[slot], v -> msgStorageVal[slot] = v);
    }
    for (int i = 0; i < NUM_OF_BOARDS; i++) {
      for (int j = 0; j < MAX_BOARD_MESSAGES; j++) {
        msgIndex[i][j] = new BoardMsginfo();
      }
    }
  }

  /* local snprintf(buf, size, ...) emulation: truncate to size-1 chars */
  private static String sn(String s, int size) {
    return strlcpyCopy(s, size);
  }

  public static int findSlot() {
    int i;

    for (i = 0; i < INDEX_SIZE; i++) {
      if (msgStorageTaken[i] == 0) {
        msgStorageTaken[i] = 1;
        return (i);
      }
    }
    return (-1);
  }

  /* search the room ch is standing in to find which board he's looking at */
  public static int findBoard(CharData ch) {
    ObjData obj;
    int i;

    for (obj = game.world[ch.getInRoom()].getContents(); obj != null; obj = obj.getNextContent()) {
      for (i = 0; i < NUM_OF_BOARDS; i++) {
        if (BOARD_RNUM(i) == obj.getRnum()) {
          return (i);
        }
      }
    }

    if (ch.getLevel() >= LVL_IMMORT) {
      for (obj = ch.getCarrying(); obj != null; obj = obj.getNextContent()) {
        for (i = 0; i < NUM_OF_BOARDS; i++) {
          if (BOARD_RNUM(i) == obj.getRnum()) {
            return (i);
          }
        }
      }
    }

    return (-1);
  }

  public static void initBoards() {
    int i;
    int j;
    boolean fatalError = false;

    for (i = 0; i < INDEX_SIZE; i++) {
      msgStorage[i].set(null);
      msgStorageTaken[i] = 0;
    }

    for (i = 0; i < NUM_OF_BOARDS; i++) {
      BOARD_RNUM(i, realObject(BOARD_VNUM(i)));
      if (BOARD_RNUM(i) == NOTHING) {
        log("SYSERR: Fatal board error: board vnum %d does not exist!", BOARD_VNUM(i));
        fatalError = true;
      }
      numOfMsgs[i] = 0;
      for (j = 0; j < MAX_BOARD_MESSAGES; j++) {
        msgIndex[i][j].clear();
        msgIndex[i][j].slotNum = -1;
      }
      boardLoadBoard(i);
    }

    acmdRead = CommandRegistry.find("read");
    acmdWrite = CommandRegistry.find("write");
    acmdRemove = CommandRegistry.find("remove");
    acmdLook = CommandRegistry.find("look");
    acmdExamine = CommandRegistry.find("examine");

    if (fatalError) {
      System.exit(1);
    }
  }

  /* SPECIAL(gen_board) */
  public static final Special genBoard =
      (ch, me, cmd, argument) -> {
        int boardType;
        ObjData board = (ObjData) me;

        if (!game.genBoardLoaded) {
          initBoards();
          game.genBoardLoaded = true;
        }
        if (ch.getDesc() == null) {
          return false;
        }

        if (cmd != acmdWrite
            && cmd != acmdLook
            && cmd != acmdExamine
            && cmd != acmdRead
            && cmd != acmdRemove) {
          return false;
        }

        if ((boardType = findBoard(ch)) == -1) {
          log("SYSERR:  degenerate board!  (what the hell...)");
          return false;
        }
        if (cmd == acmdWrite) {
          return (boardWriteMessage(boardType, ch, argument, board));
        } else if (cmd == acmdLook || cmd == acmdExamine) {
          return (boardShowBoard(boardType, ch, argument, board));
        } else if (cmd == acmdRead) {
          return (boardDisplayMsg(boardType, ch, argument, board));
        } else if (cmd == acmdRemove) {
          return (boardRemoveMsg(boardType, ch, argument, board));
        } else {
          return false;
        }
      };

  public static boolean boardWriteMessage(int boardType, CharData ch, String arg, ObjData board) {
    String tmstr;
    long ct;
    String buf;
    String buf2;

    if (ch.getLevel() < WRITE_LVL(boardType)) {
      sendToChar(ch, "You are not holy enough to write on this board.\r\n");
      return true;
    }
    if (numOfMsgs[boardType] >= MAX_BOARD_MESSAGES) {
      sendToChar(ch, "The board is full.\r\n");
      return true;
    }
    if ((NEW_MSG_INDEX(boardType).slotNum = findSlot()) == -1) {
      sendToChar(ch, "The board is malfunctioning - sorry.\r\n");
      log("SYSERR: Board: failed to find empty slot on write.");
      return true;
    }
    /* skip blanks */
    arg = skipSpaces(arg);
    arg = deleteDoubledollar(arg);

    /* JE 27 Oct 95 - Truncate headline at 80 chars if it's longer than that */
    if (arg.length() > 80) {
      arg = arg.substring(0, 80);
    }

    if (arg.isEmpty()) {
      sendToChar(ch, "We must have a headline!\r\n");
      return true;
    }
    ct = time(0);
    tmstr = asctime(ct);
    tmstr = tmstr.substring(0, tmstr.length() - 1);

    buf2 = sn("(" + ch.getName() + ")", MAX_NAME_LENGTH + 3);
    buf = sn(Printf.format("%6.10s %-12s :: %s", tmstr, buf2, arg), MAX_INPUT_LENGTH);
    NEW_MSG_INDEX(boardType).heading = buf;
    NEW_MSG_INDEX(boardType).level = ch.getLevel();

    sendToChar(ch, "Write your message.  Terminate with a @ on a new line.\r\n\r\n");
    act("$n starts to write a message.", true, ch, null, null, TO_ROOM);

    stringWrite(
        ch.getDesc(),
        msgStorage[NEW_MSG_INDEX(boardType).slotNum],
        MAX_MESSAGE_LENGTH,
        boardType + BOARD_MAGIC,
        null);

    numOfMsgs[boardType]++;
    return true;
  }

  public static boolean boardShowBoard(int boardType, CharData ch, String arg, ObjData board) {
    int i;
    StringBuilder tmp = new StringBuilder();
    StringBuilder buf = new StringBuilder();

    if (ch.getDesc() == null) {
      return false;
    }

    oneArgument(arg, tmp);

    if (tmp.length() == 0 || isname(tmp.toString(), board.getName()) == 0) {
      return false;
    }

    if (ch.getLevel() < READ_LVL(boardType)) {
      sendToChar(ch, "You try but fail to understand the holy words.\r\n");
      return true;
    }
    act("$n studies the board.", true, ch, null, null, TO_ROOM);

    if (numOfMsgs[boardType] == 0) {
      sendToChar(
          ch,
          "This is a bulletin board.  Usage: READ/REMOVE <messg #>, WRITE <header>.\r\n"
              + "The board is empty.\r\n");
    } else {
      final int sizeofBuf = MAX_STRING_LENGTH;
      int len = 0;
      int nlen;

      buf.append(
          Printf.format(
              "This is a bulletin board.  Usage: READ/REMOVE <messg #>, WRITE <header>.\r\n"
                  + "You will need to look at the board to save your message.\r\n"
                  + "There are %d messages on the board.\r\n",
              numOfMsgs[boardType]));
      len = buf.length();
      if (NEWEST_AT_TOP) {
        for (i = numOfMsgs[boardType] - 1; i >= 0; i--) {
          if (MSG_HEADING(boardType, i) == null) {
            log("SYSERR: Board %d is fubar'd.", boardType);
            sendToChar(ch, "Sorry, the board isn't working.\r\n");
            return true;
          }

          String line =
              Printf.format("%-2d : %s\r\n", numOfMsgs[boardType] - i, MSG_HEADING(boardType, i));
          nlen = line.length();
          if (len + nlen >= sizeofBuf) {
            break;
          }
          buf.append(line);
          len += nlen;
        }
      } else {
        for (i = 0; i < numOfMsgs[boardType]; i++) {
          if (MSG_HEADING(boardType, i) == null) {
            log("SYSERR: Board %d is fubar'd.", boardType);
            sendToChar(ch, "Sorry, the board isn't working.\r\n");
            return true;
          }

          String line = Printf.format("%-2d : %s\r\n", i + 1, MSG_HEADING(boardType, i));
          nlen = line.length();
          if (len + nlen >= sizeofBuf) {
            break;
          }
          buf.append(line);
          len += nlen;
        }
      }
      pageString(ch.getDesc(), buf.toString(), true);
    }
    return true;
  }

  public static boolean boardDisplayMsg(int boardType, CharData ch, String arg, ObjData board) {
    StringBuilder number = new StringBuilder();
    String buffer;
    int msg;
    int ind;

    oneArgument(arg, number);
    if (number.length() == 0) {
      return false;
    }
    if (isname(number.toString(), board.getName()) != 0) /* so "read board" works */ {
      return boardShowBoard(boardType, ch, arg, board);
    }
    if (!isNumber(number.toString())) /* read 2.mail, look 2.sword */ {
      return false;
    }
    if ((msg = atoi(number.toString())) == 0) {
      return false;
    }

    if (ch.getLevel() < READ_LVL(boardType)) {
      sendToChar(ch, "You try but fail to understand the holy words.\r\n");
      return true;
    }
    if (numOfMsgs[boardType] == 0) {
      sendToChar(ch, "The board is empty!\r\n");
      return true;
    }
    if (msg < 1 || msg > numOfMsgs[boardType]) {
      sendToChar(ch, "That message exists only in your imagination.\r\n");
      return true;
    }
    if (NEWEST_AT_TOP) {
      ind = numOfMsgs[boardType] - msg;
    } else {
      ind = msg - 1;
    }
    if (MSG_SLOTNUM(boardType, ind) < 0 || MSG_SLOTNUM(boardType, ind) >= INDEX_SIZE) {
      sendToChar(ch, "Sorry, the board is not working.\r\n");
      log("SYSERR: Board is screwed up. (Room #%d)", GET_ROOM_VNUM(ch.getInRoom()));
      return true;
    }
    if (MSG_HEADING(boardType, ind) == null) {
      sendToChar(ch, "That message appears to be screwed up.\r\n");
      return true;
    }
    if (msgStorage[MSG_SLOTNUM(boardType, ind)].get() == null) {
      sendToChar(ch, "That message seems to be empty.\r\n");
      return true;
    }
    buffer =
        sn(
            Printf.format(
                "Message %d : %s\r\n\r\n%s\r\n",
                msg, MSG_HEADING(boardType, ind), msgStorage[MSG_SLOTNUM(boardType, ind)].get()),
            MAX_STRING_LENGTH);

    pageString(ch.getDesc(), buffer, true);

    return true;
  }

  public static boolean boardRemoveMsg(int boardType, CharData ch, String arg, ObjData board) {
    int ind;
    int msg;
    int slotNum;
    StringBuilder number = new StringBuilder();
    String buf;
    DescriptorData d;

    oneArgument(arg, number);

    if (number.length() == 0 || !isNumber(number.toString())) {
      return false;
    }
    if ((msg = atoi(number.toString())) == 0) {
      return false;
    }

    if (numOfMsgs[boardType] == 0) {
      sendToChar(ch, "The board is empty!\r\n");
      return true;
    }
    if (msg < 1 || msg > numOfMsgs[boardType]) {
      sendToChar(ch, "That message exists only in your imagination.\r\n");
      return true;
    }
    if (NEWEST_AT_TOP) {
      ind = numOfMsgs[boardType] - msg;
    } else {
      ind = msg - 1;
    }
    if (MSG_HEADING(boardType, ind) == null) {
      sendToChar(ch, "That message appears to be screwed up.\r\n");
      return true;
    }
    buf = sn("(" + ch.getName() + ")", MAX_INPUT_LENGTH);
    if (ch.getLevel() < REMOVE_LVL(boardType) && !(MSG_HEADING(boardType, ind).contains(buf))) {
      sendToChar(ch, "You are not holy enough to remove other people's messages.\r\n");
      return true;
    }
    if (ch.getLevel() < MSG_LEVEL(boardType, ind)) {
      sendToChar(ch, "You can't remove a message holier than yourself.\r\n");
      return true;
    }
    slotNum = MSG_SLOTNUM(boardType, ind);
    if (slotNum < 0 || slotNum >= INDEX_SIZE) {
      sendToChar(ch, "That message is majorly screwed up.\r\n");
      log("SYSERR: The board is seriously screwed up. (Room #%d)", GET_ROOM_VNUM(ch.getInRoom()));
      return true;
    }
    for (d = game.descriptorList; d != null; d = d.getNext()) {
      if (d.getState() == ConnectionState.PLAYING && d.getStr() == msgStorage[slotNum]) {
        sendToChar(ch, "At least wait until the author is finished before removing it!\r\n");
        return true;
      }
    }
    msgStorage[slotNum].set(null);
    msgStorageTaken[slotNum] = 0;

    for (; ind < numOfMsgs[boardType] - 1; ind++) {
      msgIndex[boardType][ind].heading = msgIndex[boardType][ind + 1].heading;
      msgIndex[boardType][ind].slotNum = msgIndex[boardType][ind + 1].slotNum;
      msgIndex[boardType][ind].level = msgIndex[boardType][ind + 1].level;
    }
    msgIndex[boardType][numOfMsgs[boardType] - 1].heading = null;
    msgIndex[boardType][numOfMsgs[boardType] - 1].slotNum = 0;
    msgIndex[boardType][numOfMsgs[boardType] - 1].level = 0;
    numOfMsgs[boardType]--;

    sendToChar(ch, "Message removed.\r\n");
    buf = Printf.format("$n just removed message %d.", msg);
    act(buf, false, ch, null, null, TO_ROOM);
    boardSaveBoard(boardType);

    return true;
  }

  private static byte[] cbytes(String s) {
    return s.getBytes(StandardCharsets.ISO_8859_1);
  }

  public static void boardSaveBoard(int boardType) {
    CFile fl;
    int i;
    String tmp1;
    String tmp2 = null;

    if (numOfMsgs[boardType] == 0) {
      CFile.remove(FILENAME(boardType));
      return;
    }
    if ((fl = CFile.fopen(FILENAME(boardType), "wb")) == null) {
      log("SYSERR: Error writing board: %s", CFile.strerrorLast); /* perror */
      return;
    }
    ByteBuffer ib = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
    ib.putInt(0, numOfMsgs[boardType]);
    fl.fwrite(ib.array(), 0, 4);

    for (i = 0; i < numOfMsgs[boardType]; i++) {
      BoardMsginfo mi = msgIndex[boardType][i];
      if ((tmp1 = MSG_HEADING(boardType, i)) != null) {
        mi.headingLen = tmp1.length() + 1;
      } else {
        mi.headingLen = 0;
      }

      if (MSG_SLOTNUM(boardType, i) < 0
          || MSG_SLOTNUM(boardType, i) >= INDEX_SIZE
          || ((tmp2 = msgStorage[MSG_SLOTNUM(boardType, i)].get()) == null)) {
        mi.messageLen = 0;
      } else {
        mi.messageLen = tmp2.length() + 1;
      }

      /*
       * struct board_msginfo: slot_num@0, heading pointer@8, level@16, heading_len@20,
       * message_len@24
       */
      ByteBuffer b = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);
      b.putInt(0, mi.slotNum);
      b.putInt(16, mi.level);
      b.putInt(20, mi.headingLen);
      b.putInt(24, mi.messageLen);
      fl.fwrite(b.array(), 0, 32);
      if (tmp1 != null) {
        byte[] h = new byte[mi.headingLen];
        System.arraycopy(cbytes(tmp1), 0, h, 0, mi.headingLen - 1);
        fl.fwrite(h, 0, mi.headingLen);
      }
      if (tmp2 != null) {
        byte[] m = new byte[mi.messageLen];
        System.arraycopy(cbytes(tmp2), 0, m, 0, mi.messageLen - 1);
        fl.fwrite(m, 0, mi.messageLen);
      }
    }

    fl.fclose();
  }

  private static String cstring(byte[] b, int len) {
    int n = 0;
    while (n < len && b[n] != 0) {
      n++;
    }
    return new String(b, 0, n, StandardCharsets.ISO_8859_1);
  }

  public static void boardLoadBoard(int boardType) {
    CFile fl;
    int i;
    int len1;
    int len2;
    String tmp1;
    String tmp2;

    if ((fl = CFile.fopen(FILENAME(boardType), "rb")) == null) {
      return;
    } /* ENOENT (or an unreadable file, which C reports with perror) */
    byte[] ib = new byte[4];
    fl.fread(ib, 0, 4);
    numOfMsgs[boardType] = ByteBuffer.wrap(ib).order(ByteOrder.LITTLE_ENDIAN).getInt(0);
    if (numOfMsgs[boardType] < 1 || numOfMsgs[boardType] > MAX_BOARD_MESSAGES) {
      log("SYSERR: Board file %d corrupt.  Resetting.", boardType);
      boardResetBoard(boardType);
      return;
    }
    for (i = 0; i < numOfMsgs[boardType]; i++) {
      byte[] raw = new byte[32];
      fl.fread(raw, 0, 32);
      ByteBuffer b = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
      BoardMsginfo mi = msgIndex[boardType][i];
      mi.slotNum = b.getInt(0);
      mi.level = b.getInt(16);
      mi.headingLen = b.getInt(20);
      mi.messageLen = b.getInt(24);
      if ((len1 = mi.headingLen) <= 0) {
        log("SYSERR: Board file %d corrupt!  Resetting.", boardType);
        boardResetBoard(boardType);
        return;
      }
      byte[] h = new byte[len1];
      fl.fread(h, 0, len1);
      tmp1 = cstring(h, len1);
      mi.heading = tmp1;

      if ((mi.slotNum = findSlot()) == -1) {
        log("SYSERR: Out of slots booting board %d!  Resetting...", boardType);
        boardResetBoard(boardType);
        return;
      }
      if ((len2 = mi.messageLen) > 0) {
        byte[] m = new byte[len2];
        fl.fread(m, 0, len2);
        tmp2 = cstring(m, len2);
        msgStorage[mi.slotNum].set(tmp2);
      } else {
        msgStorage[mi.slotNum].set(null);
      }
    }

    fl.fclose();
  }

  /* When shutting down, clear all boards. */
  public static void boardClearAll() {
    int i;

    for (i = 0; i < NUM_OF_BOARDS; i++) {
      boardClearBoard(i);
    }
  }

  /* Clear the in-memory structures. */
  public static void boardClearBoard(int boardType) {
    int i;

    for (i = 0; i < MAX_BOARD_MESSAGES; i++) {
      BoardMsginfo mi = msgIndex[boardType][i];
      /* msg_storage[slot_num] is read for every entry, including ones whose slot_num is -1 */
      if (mi.slotNum >= 0 && mi.slotNum < INDEX_SIZE) {
        msgStorage[mi.slotNum].set(null);
        msgStorageTaken[mi.slotNum] = 0;
      }
      mi.clear();
      mi.slotNum = -1;
    }
    numOfMsgs[boardType] = 0;
  }

  /* Destroy the on-disk and in-memory board. */
  public static void boardResetBoard(int boardType) {
    boardClearBoard(boardType);
    CFile.remove(FILENAME(boardType));
  }
}
