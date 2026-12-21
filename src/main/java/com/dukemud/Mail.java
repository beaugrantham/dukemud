// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): mail.c, mail.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: mail.c                                        Part of CircleMUD *
// *  Usage: Internal funcs and player spec-procs of mud-mail system         *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: mail.h                                        Part of CircleMUD *
// *  Usage: header file for mail system                                     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.TO_VICT;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Db.MAIL_FILE;
import static com.dukemud.Db.clearChar;
import static com.dukemud.Db.createObj;
import static com.dukemud.Db.getIdByName;
import static com.dukemud.Db.getNameById;
import static com.dukemud.Db.loadChar;
import static com.dukemud.Db.storeToChar;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.charToRoom;
import static com.dukemud.Handler.extractCharFinal;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Utils.asctime;
import static com.dukemud.Utils.coreDumpReal;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.strlcpyCopy;
import static com.dukemud.Utils.time;
import static com.dukemud.Utils.touch;

import com.dukemud.Structs.Special;
import com.dukemud.Structs.StrRef;
import com.dukemud.model.CharData;
import com.dukemud.model.CharFileU;
import com.dukemud.model.ObjData;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Port of CircleMUD 3.1 mail.c and mail.h: internal funcs and player spec-procs of the mud-mail
 * system. Written by Jeremy Elson (jelson@circlemud.org).
 *
 * <p>The mail file is read and written as raw C structs of 64-bit Linux: header_block_type and
 * data_block_type are 104 bytes each (the 100 byte blocks are padded up to a multiple of 8 for the
 * long fields) while BLOCK_SIZE is 100, so, exactly as in the real C server on this platform, the
 * sizeof() check at the top of store_mail() fails and no mail is ever stored.
 */
public final class Mail {
  private Mail() {}

  /* ---------------------------------------------------------------- mail.h */

  /* minimum level a player must be to send mail */
  public static final int MIN_MAIL_LEVEL = 2;

  /* # of gold coins required to send mail */
  public static final int STAMP_PRICE = 150;

  /* Maximum size of mail in bytes (arbitrary) */
  public static final int MAX_MAIL_SIZE = 4096;

  /* size of mail file allocation blocks */
  public static final int BLOCK_SIZE = 100;

  public static final int HEADER_BLOCK = (-1);
  public static final int LAST_BLOCK = (-2);
  public static final int DELETED_BLOCK = (-3);

  /* sizeof(struct header_data_type): four 8-byte fields */
  private static final int SIZEOF_HEADER_DATA_TYPE = 32;

  /* size of the data part of a header block */
  public static final int HEADER_BLOCK_DATASIZE = (BLOCK_SIZE - 8 - SIZEOF_HEADER_DATA_TYPE - 1);

  /* size of the data part of a data block */
  public static final int DATA_BLOCK_DATASIZE = (BLOCK_SIZE - 8 - 1);

  /*
   * sizeof(header_block_type) == sizeof(data_block_type): 8 + 32 + (59 + 1) = 100 bytes of members,
   * padded to 104 by the 8-byte alignment of long.
   */
  public static final int SIZEOF_BLOCK_TYPE = 104;

  /*
   * struct header_block_type_d: block_type@0, next_block@8, from@16, to@24, mail_time@32, txt@40
   * [60]
   */
  public static final class HeaderBlockType {
    public long blockType;
    public long nextBlock;
    public long from;
    public long to;
    public long mailTime;
    public byte[] txt = new byte[HEADER_BLOCK_DATASIZE + 1];

    /** C: sizeof(header_block_type). */
    public static int sizeOf() {
      return SIZEOF_BLOCK_TYPE;
    }

    byte[] toBytes() {
      ByteBuffer b = ByteBuffer.allocate(SIZEOF_BLOCK_TYPE).order(ByteOrder.LITTLE_ENDIAN);
      b.putLong(0, blockType);
      b.putLong(8, nextBlock);
      b.putLong(16, from);
      b.putLong(24, to);
      b.putLong(32, mailTime);
      System.arraycopy(txt, 0, b.array(), 40, txt.length);
      return b.array();
    }

    void fromBytes(byte[] raw, int n) {
      byte[] full = new byte[SIZEOF_BLOCK_TYPE];
      System.arraycopy(raw, 0, full, 0, Math.min(n, SIZEOF_BLOCK_TYPE));
      ByteBuffer b = ByteBuffer.wrap(full).order(ByteOrder.LITTLE_ENDIAN);
      blockType = b.getLong(0);
      nextBlock = b.getLong(8);
      from = b.getLong(16);
      to = b.getLong(24);
      mailTime = b.getLong(32);
      System.arraycopy(full, 40, txt, 0, txt.length);
    }
  }

  /* struct data_block_type_d: block_type@0, txt@8 [92] */
  public static final class DataBlockType {
    public long blockType;
    public byte[] txt = new byte[DATA_BLOCK_DATASIZE + 1];

    /** C: sizeof(data_block_type). */
    public static int sizeOf() {
      return SIZEOF_BLOCK_TYPE;
    }

    byte[] toBytes() {
      ByteBuffer b = ByteBuffer.allocate(SIZEOF_BLOCK_TYPE).order(ByteOrder.LITTLE_ENDIAN);
      b.putLong(0, blockType);
      System.arraycopy(txt, 0, b.array(), 8, txt.length);
      return b.array();
    }

    void fromBytes(byte[] raw, int n) {
      byte[] full = new byte[SIZEOF_BLOCK_TYPE];
      System.arraycopy(raw, 0, full, 0, Math.min(n, SIZEOF_BLOCK_TYPE));
      ByteBuffer b = ByteBuffer.wrap(full).order(ByteOrder.LITTLE_ENDIAN);
      blockType = b.getLong(0);
      System.arraycopy(full, 8, txt, 0, txt.length);
    }
  }

  public static final class PositionListType {
    public long position;
    public PositionListType next;
  }

  public static final class MailIndexType {
    public long recipient; /* who is this mail for? */
    public PositionListType listStart; /* list of mail positions */
    public MailIndexType next; /* link to next one */
  }

  /* strlen() of a NUL-terminated byte array */
  private static int strlen(byte[] b) {
    int i = 0;
    while (i < b.length && b[i] != 0) {
      i++;
    }
    return i;
  }

  private static String cstr(byte[] b) {
    return new String(b, 0, strlen(b), StandardCharsets.ISO_8859_1);
  }

  /* ---------------------------------------------------------------- mail.c */

  /* local globals */

  private static String plural(int n) {
    return n == 1 ? "" : "s";
  }

  public static boolean mailRecipOk(String name) {
    CharFileU tmpStore = new CharFileU();
    CharData victim;
    boolean ret = false;

    victim = new CharData();
    clearChar(victim);
    if (loadChar(name, tmpStore) >= 0) {
      storeToChar(tmpStore, victim);
      charToRoom(victim, 0);
      if (!victim.isPlayerFlagged(PlayerFlag.DELETED)) {
        ret = true;
      }
      extractCharFinal(victim);
    }
    return ret;
  }

  /*
   * void push_free_list(long #1)
   * #1 - What byte offset into the file the block resides.
   *
   * Net effect is to store a list of free blocks in the mail file in a linked
   * list.  This is called when people receive their messages and at startup
   * when the list is created.
   */
  public static void pushFreeList(long pos) {
    PositionListType newPos = new PositionListType();
    newPos.position = pos;
    newPos.next = game.freeList;
    game.freeList = newPos;
  }

  /*
   * long pop_free_list(none)
   * Returns the offset of a free block in the mail file.
   *
   * Typically used whenever a person mails a message.  The blocks are not
   * guaranteed to be sequential or in any order at all.
   */
  public static long popFreeList() {
    PositionListType oldPos;
    long returnValue;

    /*
     * If we don't have any free blocks, we append to the file.
     */
    if ((oldPos = game.freeList) == null) {
      return (game.fileEndPos);
    }

    /* Save the offset of the free block. */
    returnValue = game.freeList.position;
    /* Remove this block from the free list. */
    game.freeList = oldPos.next;
    /* Give back the free offset. */
    return (returnValue);
  }

  public static void clearFreeList() {
    while (game.freeList != null) {
      popFreeList();
    }
  }

  /*
   * main_index_type *find_char_in_index(long #1)
   * #1 - The idnum of the person to look for.
   * Returns the mail block found.
   *
   * Finds the first mail block for a specific person based on id number.
   */
  public static MailIndexType findCharInIndex(long searchee) {
    MailIndexType tmp;

    if (searchee < 0) {
      log("SYSERR: Mail system -- non fatal error #1 (searchee == %d).", searchee);
      return (null);
    }
    for (tmp = game.mailIndex; (tmp != null && tmp.recipient != searchee); tmp = tmp.next) {}

    return (tmp);
  }

  /*
   * void write_to_file(void * #1, int #2, long #3)
   * #1 - The data to write, usually the 'block' record.
   * #2 - How much to write (because we'll write NUL terminated strings.)
   * #3 - What offset (block position) in the file to write to.
   *
   * Writes a mail block back into the database at the given location.
   */
  public static void writeToFile(byte[] buf, int size, long filepos) {
    CFile mailFile;

    if ((filepos % BLOCK_SIZE) != 0) {
      log("SYSERR: Mail system -- fatal error #2!!! (invalid file position %d)", filepos);
      game.noMail = true;
      return;
    }
    if ((mailFile = CFile.fopen(MAIL_FILE, "r+b")) == null) {
      log("SYSERR: Unable to open mail file '%s'.", MAIL_FILE);
      game.noMail = true;
      return;
    }
    mailFile.fseek(filepos, CFile.SEEK_SET);
    mailFile.fwrite(buf, 0, size);

    /* find end of file */
    mailFile.fseek(0L, CFile.SEEK_END);
    game.fileEndPos = mailFile.ftell();
    mailFile.fclose();
    return;
  }

  /*
   * void read_from_file(void * #1, int #2, long #3)
   * #1 - Where we should store the data read.
   * #2 - How large the block we're reading is.
   * #3 - What position in the file to read.
   *
   * This reads a block from the mail database file.  Returns the number of bytes read.
   */
  public static int readFromFile(byte[] buf, int size, long filepos) {
    CFile mailFile;

    if ((filepos % BLOCK_SIZE) != 0) {
      log("SYSERR: Mail system -- fatal error #3!!! (invalid filepos read %d)", filepos);
      game.noMail = true;
      return 0;
    }
    if ((mailFile = CFile.fopen(MAIL_FILE, "r+b")) == null) {
      log("SYSERR: Unable to open mail file '%s'.", MAIL_FILE);
      game.noMail = true;
      return 0;
    }

    mailFile.fseek(filepos, CFile.SEEK_SET);
    int n = mailFile.fread(buf, 0, size);
    mailFile.fclose();
    return n;
  }

  public static void indexMail(long idToIndex, long pos) {
    MailIndexType newIndex;
    PositionListType newPosition;

    if (idToIndex < 0) {
      log("SYSERR: Mail system -- non-fatal error #4. (id_to_index == %d)", idToIndex);
      return;
    }
    if ((newIndex = findCharInIndex(idToIndex)) == null) {
      /* name not already in index.. add it */
      newIndex = new MailIndexType();
      newIndex.recipient = idToIndex;
      newIndex.listStart = null;

      /* add to front of list */
      newIndex.next = game.mailIndex;
      game.mailIndex = newIndex;
    }
    /* now, add this position to front of position list */
    newPosition = new PositionListType();
    newPosition.position = pos;
    newPosition.next = newIndex.listStart;
    newIndex.listStart = newPosition;
  }

  /*
   * int scan_file(none)
   * Returns false if mail file is corrupted or true if everything correct.
   *
   * This is called once during boot-up.  It scans through the mail file
   * and indexes all entries currently in the mail file.
   */
  public static boolean scanFile() {
    CFile mailFile;
    HeaderBlockType nextBlock = new HeaderBlockType();
    int totalMessages = 0;
    int blockNum = 0;
    byte[] raw = new byte[SIZEOF_BLOCK_TYPE];

    if ((mailFile = CFile.fopen(MAIL_FILE, "rb")) == null) {
      log("   Mail file non-existant... creating new file.");
      touch(MAIL_FILE);
      return true;
    }
    /* fread(&next_block, sizeof(header_block_type), 1, mail_file) is 1 only for a whole block */
    while (true) {
      int n = mailFile.fread(raw, 0, SIZEOF_BLOCK_TYPE);
      if (n != SIZEOF_BLOCK_TYPE) {
        break;
      }
      nextBlock.fromBytes(raw, n);
      if (nextBlock.blockType == HEADER_BLOCK) {
        indexMail(nextBlock.to, (long) blockNum * BLOCK_SIZE);
        totalMessages++;
      } else if (nextBlock.blockType == DELETED_BLOCK) {
        pushFreeList((long) blockNum * BLOCK_SIZE);
      }
      blockNum++;
    }

    game.fileEndPos = mailFile.ftell();
    mailFile.fclose();
    log("   %d bytes read.", game.fileEndPos);
    if ((game.fileEndPos % BLOCK_SIZE) != 0) {
      log("SYSERR: Error booting mail system -- Mail file corrupt!");
      log("SYSERR: Mail disabled!");
      return false;
    }
    log("   Mail file read -- %d messages.", totalMessages);
    return true;
  } /* end of scan_file */

  /*
   * int has_mail(long #1)
   * #1 - id number of the person to check for mail.
   * Returns true or false.
   *
   * A simple little function which tells you if the guy has mail or not.
   */
  public static int hasMail(long recipient) {
    return (findCharInIndex(recipient) != null ? 1 : 0);
  }

  /*
   * void store_mail(long #1, long #2, char * #3)
   * #1 - id number of the person to mail to.
   * #2 - id number of the person the mail is from.
   * #3 - The actual message to send.
   *
   * call store_mail to store mail.  (hard, huh? :-) )  Pass 3 arguments:
   * who the mail is to (long), who it's from (long), and the
   * actual message text.
   */
  public static void storeMail(long to, long from, String messagePointer) {
    HeaderBlockType header = new HeaderBlockType();
    DataBlockType data = new DataBlockType();
    long lastAddress;
    long targetAddress;
    byte[] msg = messagePointer.getBytes(StandardCharsets.ISO_8859_1);
    int msgOff = 0;
    int bytesWritten;
    int totalLength = msg.length;

    if ((HeaderBlockType.sizeOf() != DataBlockType.sizeOf())
        || (HeaderBlockType.sizeOf() != BLOCK_SIZE)) {
      coreDumpReal("mail.c", 313);
      return;
    }

    if (from < 0 || to < 0 || messagePointer.isEmpty()) {
      log("SYSERR: Mail system -- non-fatal error #5. (from == %d, to == %d)", from, to);
      return;
    }
    header.blockType = HEADER_BLOCK;
    header.nextBlock = LAST_BLOCK;
    header.from = from;
    header.to = to;
    header.mailTime = time(0);
    System.arraycopy(
        msg, 0, header.txt, 0, Math.min(HEADER_BLOCK_DATASIZE, msg.length)); /* strncpy */
    header.txt[HEADER_BLOCK_DATASIZE] = 0;

    targetAddress = popFreeList(); /* find next free block */
    indexMail(to, targetAddress); /* add it to mail index in memory */
    writeToFile(header.toBytes(), BLOCK_SIZE, targetAddress);

    if (totalLength <= HEADER_BLOCK_DATASIZE) {
      return;
    } /* that was the whole message */

    bytesWritten = HEADER_BLOCK_DATASIZE;
    msgOff += HEADER_BLOCK_DATASIZE; /* move pointer to next bit of text */

    /*
     * find the next block address, then rewrite the header to reflect where
     * the next block is.
     */
    lastAddress = targetAddress;
    targetAddress = popFreeList();
    header.nextBlock = targetAddress;
    writeToFile(header.toBytes(), BLOCK_SIZE, lastAddress);

    /* now write the current data block */
    data = new DataBlockType(); /* clear the record */
    data.blockType = LAST_BLOCK;
    java.util.Arrays.fill(data.txt, (byte) 0);
    System.arraycopy(msg, msgOff, data.txt, 0, Math.min(DATA_BLOCK_DATASIZE, msg.length - msgOff));
    data.txt[DATA_BLOCK_DATASIZE] = 0;
    writeToFile(data.toBytes(), BLOCK_SIZE, targetAddress);
    bytesWritten += strlen(data.txt);
    msgOff += strlen(data.txt);

    /*
     * if, after 1 header block and 1 data block there is STILL part of the
     * message left to write to the file, keep writing the new data blocks and
     * rewriting the old data blocks to reflect where the next block is.  Yes,
     * this is kind of a hack, but if the block size is big enough it won't
     * matter anyway.  Hopefully, MUD players won't pour their life stories out
     * into the Mud Mail System anyway.
     *
     * Note that the block_type data field in data blocks is either a number >=0,
     * meaning a link to the next block, or LAST_BLOCK flag (-2) meaning the
     * last block in the current message.  This works much like DOS' FAT.
     */
    while (bytesWritten < totalLength) {
      lastAddress = targetAddress;
      targetAddress = popFreeList();

      /* rewrite the previous block to link it to the next */
      data.blockType = targetAddress;
      writeToFile(data.toBytes(), BLOCK_SIZE, lastAddress);

      /* now write the next block, assuming it's the last.  */
      data.blockType = LAST_BLOCK;
      java.util.Arrays.fill(data.txt, (byte) 0);
      System.arraycopy(
          msg, msgOff, data.txt, 0, Math.min(DATA_BLOCK_DATASIZE, msg.length - msgOff));
      data.txt[DATA_BLOCK_DATASIZE] = 0;
      writeToFile(data.toBytes(), BLOCK_SIZE, targetAddress);

      bytesWritten += strlen(data.txt);
      msgOff += strlen(data.txt);
    }
  } /* store mail */

  /*
   * char *read_delete(long #1)
   * #1 - The id number of the person we're checking mail for.
   * Returns the message text of the mail received.
   *
   * Retrieves one messsage for a player. The mail is then discarded from
   * the file and the mail index.
   */
  public static String readDelete(long recipient) {
    HeaderBlockType header = new HeaderBlockType();
    DataBlockType data = new DataBlockType();
    MailIndexType mailPointer;
    MailIndexType prevMail;
    PositionListType positionPointer;
    long mailAddress;
    long followingBlock;
    String tmstr;
    StringBuilder buf;
    String from;
    String to;
    byte[] raw = new byte[SIZEOF_BLOCK_TYPE];

    if (recipient < 0) {
      log("SYSERR: Mail system -- non-fatal error #6. (recipient: %d)", recipient);
      return (null);
    }
    if ((mailPointer = findCharInIndex(recipient)) == null) {
      log(
          "SYSERR: Mail system -- post office spec_proc error?  Error #7. (invalid character in"
              + " index)");
      return (null);
    }
    if ((positionPointer = mailPointer.listStart) == null) {
      log("SYSERR: Mail system -- non-fatal error #8. (invalid position pointer %s)", "(nil)");
      return (null);
    }
    if (positionPointer.next == null) {
      /* just 1 entry in list. */
      mailAddress = positionPointer.position;

      /* now free up the actual name entry */
      if (game.mailIndex == mailPointer) {
        /* name is 1st in list */
        game.mailIndex = mailPointer.next;
      } else {
        /* find entry before the one we're going to del */
        for (prevMail = game.mailIndex; prevMail.next != mailPointer; prevMail = prevMail.next) {}
        prevMail.next = mailPointer.next;
      }
    } else {
      /* move to next-to-last record */
      while (positionPointer.next.next != null) {
        positionPointer = positionPointer.next;
      }
      mailAddress = positionPointer.next.position;
      positionPointer.next = null;
    }

    /* ok, now lets do some readin'! */
    int n = readFromFile(raw, BLOCK_SIZE, mailAddress);
    header.fromBytes(raw, n);

    if (header.blockType != HEADER_BLOCK) {
      log("SYSERR: Oh dear. (Header block %d != %d)", header.blockType, HEADER_BLOCK);
      game.noMail = true;
      log("SYSERR: Mail system disabled!  -- Error #9. (Invalid header block.)");
      return (null);
    }
    tmstr = asctime(header.mailTime);
    tmstr = tmstr.substring(0, tmstr.length() - 1);

    from = getNameById(header.from);
    to = getNameById(recipient);

    buf =
        new StringBuilder(
            strlcpyCopy(
                Printf.format(
                    " * * * * Midgaard Mail System * * * *\r\n"
                        + "Date: %s\r\n"
                        + "  To: %s\r\n"
                        + "From: %s\r\n"
                        + "\r\n"
                        + "%s",
                    tmstr,
                    to != null ? to : "Unknown",
                    from != null ? from : "Unknown",
                    cstr(header.txt)),
                MAX_MAIL_SIZE + 256));
    followingBlock = header.nextBlock;

    /* mark the block as deleted */
    header.blockType = DELETED_BLOCK;
    writeToFile(header.toBytes(), BLOCK_SIZE, mailAddress);
    pushFreeList(mailAddress);

    while (followingBlock != LAST_BLOCK) {
      n = readFromFile(raw, BLOCK_SIZE, followingBlock);
      data.fromBytes(raw, n);

      buf.append(cstr(data.txt));
      mailAddress = followingBlock;
      followingBlock = data.blockType;
      data.blockType = DELETED_BLOCK;
      writeToFile(data.toBytes(), BLOCK_SIZE, mailAddress);
      pushFreeList(mailAddress);
    }

    return buf.toString();
  }

  /****************************************************************
   * Below is the spec_proc for a postmaster using the above       *
   * routines.  Written by Jeremy Elson (jelson@circlemud.org)     *
   ****************************************************************/

  /* SPECIAL(postmaster) */
  public static final Special postmaster =
      (ch, me, cmd, argument) -> {
        if (ch.getDesc() == null || ch.isNpc()) {
          return false;
        } /* so mobs don't get caught here */

        if (!(Command.is(cmd, "mail") || Command.is(cmd, "check") || Command.is(cmd, "receive"))) {
          return false;
        }

        if (game.noMail) {
          sendToChar(ch, "Sorry, the mail system is having technical difficulties.\r\n");
          return false;
        }

        if (Command.is(cmd, "mail")) {
          postmasterSendMail(ch, (CharData) me, cmd, argument);
          return true;
        } else if (Command.is(cmd, "check")) {
          postmasterCheckMail(ch, (CharData) me, cmd, argument);
          return true;
        } else if (Command.is(cmd, "receive")) {
          postmasterReceiveMail(ch, (CharData) me, cmd, argument);
          return true;
        } else {
          return false;
        }
      };

  public static void postmasterSendMail(CharData ch, CharData mailman, Command cmd, String arg) {
    long recipient;
    StringBuilder buf = new StringBuilder();
    String msg;
    final String[] mailwrite;

    if (ch.getLevel() < MIN_MAIL_LEVEL) {
      msg =
          Printf.format(
              "$n tells you, 'Sorry, you have to be level %d to send mail!'", MIN_MAIL_LEVEL);
      act(msg, false, mailman, null, ch, TO_VICT);
      return;
    }
    oneArgument(arg, buf);

    if (buf.length() == 0) {
      /* you'll get no argument from me! */
      act("$n tells you, 'You need to specify an addressee!'", false, mailman, null, ch, TO_VICT);
      return;
    }
    if (ch.getGold() < STAMP_PRICE) {
      msg =
          Printf.format(
              "$n tells you, 'A stamp costs %d coin%s.'\r\n"
                  + "$n tells you, '...which I see you can't afford.'",
              STAMP_PRICE, plural(STAMP_PRICE));
      act(msg, false, mailman, null, ch, TO_VICT);
      return;
    }
    if ((recipient = getIdByName(buf.toString())) < 0 || !mailRecipOk(buf.toString())) {
      act(
          "$n tells you, 'No one by that name is registered here!'",
          false,
          mailman,
          null,
          ch,
          TO_VICT);
      return;
    }
    act("$n starts to write some mail.", true, ch, null, null, TO_ROOM);
    msg =
        Printf.format(
            "$n tells you, 'I'll take %d coins for the stamp.'\r\n"
                + "$n tells you, 'Write your message, use @ on a new line when done.'",
            STAMP_PRICE);

    act(msg, false, mailman, null, ch, TO_VICT);
    ch.setGold(ch.getGold() - STAMP_PRICE);
    ch.setPlayerFlag(PlayerFlag.MAILING); /* string_write() sets writing. */

    /* Start writing! */
    mailwrite = new String[1];
    Modify.stringWrite(
        ch.getDesc(),
        StrRef.of(() -> mailwrite[0], v -> mailwrite[0] = v),
        MAX_MAIL_SIZE,
        recipient,
        null);
  }

  public static void postmasterCheckMail(CharData ch, CharData mailman, Command cmd, String arg) {
    if (hasMail(ch.getIdnum()) != 0) {
      act("$n tells you, 'You have mail waiting.'", false, mailman, null, ch, TO_VICT);
    } else {
      act(
          "$n tells you, 'Sorry, you don't have any mail waiting.'",
          false,
          mailman,
          null,
          ch,
          TO_VICT);
    }
  }

  public static void postmasterReceiveMail(CharData ch, CharData mailman, Command cmd, String arg) {
    String buf;
    ObjData obj;

    if (hasMail(ch.getIdnum()) == 0) {
      buf = "$n tells you, 'Sorry, you don't have any mail waiting.'";
      act(buf, false, mailman, null, ch, TO_VICT);
      return;
    }
    while (hasMail(ch.getIdnum()) != 0) {
      obj = createObj();
      obj.setRnum(NOTHING);
      obj.setName("mail paper letter");
      obj.setShortDescription("a piece of mail");
      obj.setDescription("Someone has left a piece of mail here.");

      obj.setType(ItemType.NOTE);
      obj.wearFlags(Flags.of(ObjWearFlag.TAKE, ObjWearFlag.HOLD));
      obj.setWeight(1);
      obj.setCost(30);
      obj.setRent(10);
      obj.setActionDescription(readDelete(ch.getIdnum()));

      if (obj.getActionDescription() == null) {
        obj.setActionDescription("Mail system error - please report.  Error #11.\r\n");
      }

      objToChar(obj, ch);

      act("$n gives you a piece of mail.", false, mailman, null, ch, TO_VICT);
      act("$N gives $n a piece of mail.", false, ch, null, mailman, TO_ROOM);
    }
  }
}
