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

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.RentCode;
import com.dukemud.type.Sky;
import com.dukemud.type.Sunlight;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Port of CircleMUD 3.1 structs.h.
 *
 * <p>Constants are public static final ints with the original names. Most C structs are nested
 * static classes with the original field names; CharData, ObjData, RoomData and DescriptorData are
 * top-level classes in this package.
 */
public final class Structs {
  private Structs() {}

  /*
   * Intended use of this macro is to allow external packages to work with
   * a variety of CircleMUD versions without modifications.  For instance,
   * an IS_CORPSE() macro was introduced in pl13.  Any future code add-ons
   * could take into account the CircleMUD version and supply their own
   * definition for the macro if used on an older version of CircleMUD.
   * You are supposed to compare this with the macro CIRCLEMUD_VERSION()
   * in utils.h.  See there for usage.
   */
  public static final int _CIRCLEMUD = 0x030100; /* Major/Minor/Patchlevel - MMmmPP */

  /*
   * If you want equipment to be automatically equipped to the same place
   * it was when players rented, set the define below to 1.  Please note
   * that this will require erasing or converting all of your rent files.
   * And of course, you have to recompile everything.  We need this feature
   * for CircleMUD to be complete but we refuse to break binary file
   * compatibility.
   */
  public static final int USE_AUTOEQ = 0; /* TRUE/FALSE aren't defined yet. */

  /* preamble *************************************************************/

  /*
   * As of bpl20, it should be safe to use unsigned data types for the
   * various virtual and real number data types.  There really isn't a
   * reason to use signed anymore so use the unsigned types and get
   * 65,535 objects instead of 32,768.
   *
   * NOTE: This will likely be unconditionally unsigned later.
   */
  public static final int CIRCLE_UNSIGNED_INDEX = 0; /* 0 = signed, 1 = unsigned */

  /* char and mob-related defines *****************************************/

  /* PC classes */
  public static final int NUM_CLASSES = 4; /* This must be the number of classes!! */

  /* NPC classes (currently unused - feel free to implement!) */
  public static final int CLASS_OTHER = 0;
  public static final int CLASS_UNDEAD = 1;
  public static final int CLASS_HUMANOID = 2;
  public static final int CLASS_ANIMAL = 3;
  public static final int CLASS_DRAGON = 4;
  public static final int CLASS_GIANT = 5;

  /* Character equipment positions: used as index for char_data.equipment[] */
  public static final int NUM_WEARS = 18; /* This must be the # of eq positions!! */

  /* object-related defines ********************************************/

  /* other miscellaneous defines *******************************************/

  /* Player conditions */
  public static final int DRUNK = 0;
  public static final int FULL = 1;
  public static final int THIRST = 2;

  /* other #defined constants **********************************************/

  /*
   * **DO**NOT** blindly change the number of levels in your MUD merely by
   * changing these numbers and without changing the rest of the code to match.
   * Other changes throughout the code are required.  See coding.doc for
   * details.
   *
   * LVL_IMPL should always be the HIGHEST possible immortal level, and
   * LVL_IMMORT should always be the LOWEST immortal level.  The number of
   * mortal levels will always be LVL_IMMORT - 1.
   */
  public static final int LVL_IMPL = 34;
  public static final int LVL_GRGOD = 33;
  public static final int LVL_GOD = 32;
  public static final int LVL_IMMORT = 31;

  /* Level of the 'freeze' command */
  public static final int LVL_FREEZE = LVL_GRGOD;

  public static final int NUM_OF_DIRS = 6; /* number of directions in a room (nsewud) */
  public static final int MAGIC_NUMBER = (0x06); /* Arbitrary number that won't be in a string */

  /*
   * OPT_USEC determines how many commands will be processed by the MUD per
   * second and how frequently it does socket I/O.  A low setting will cause
   * actions to be executed more frequently but will increase overhead due to
   * more cycling to check.  A high setting (e.g. 1 Hz) may upset your players
   * as actions (such as large speedwalking chains) take longer to be executed.
   * You shouldn't need to adjust this.
   */
  public static final int OPT_USEC = 100000; /* 10 passes per second */
  public static final int PASSES_PER_SEC = (1000000 / OPT_USEC);

  public static final int PULSE_ZONE = (10 * PASSES_PER_SEC);
  public static final int PULSE_MOBILE = (10 * PASSES_PER_SEC);
  public static final int PULSE_VIOLENCE = (2 * PASSES_PER_SEC);
  public static final int PULSE_AUTOSAVE = (60 * PASSES_PER_SEC);
  public static final int PULSE_IDLEPWD = (15 * PASSES_PER_SEC);
  public static final int PULSE_SANITY = (30 * PASSES_PER_SEC);
  public static final int PULSE_USAGE = (5 * 60 * PASSES_PER_SEC); /* 5 mins */
  public static final int PULSE_TIMESAVE =
      (30 * 60 * PASSES_PER_SEC); /* should be >= SECS_PER_MUD_HOUR */

  /* Variables for the output buffering system */
  public static final int MAX_SOCK_BUF = (12 * 1024); /* Size of kernel's sock buf   */
  public static final int MAX_PROMPT_LENGTH = 96; /* Max length of prompt        */
  public static final int GARBAGE_SPACE = 32; /* Space for **OVERFLOW** etc  */
  public static final int SMALL_BUFSIZE = 1024; /* Static output buffer size   */
  /* Max amount of output that can be buffered */
  public static final int LARGE_BUFSIZE = (MAX_SOCK_BUF - GARBAGE_SPACE - MAX_PROMPT_LENGTH);

  public static final int HISTORY_SIZE = 5; /* Keep last 5 commands. */
  public static final int MAX_STRING_LENGTH = 8192;
  public static final int MAX_INPUT_LENGTH = 256; /* Max length per *line* of input */
  public static final int MAX_RAW_INPUT_LENGTH = 512; /* Max size of *raw* input */
  public static final int MAX_MESSAGES = 60;
  public static final int MAX_NAME_LENGTH = 20; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_PWD_LENGTH = 10; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_TITLE_LENGTH = 80; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int HOST_LENGTH = 30; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int EXDSCR_LENGTH = 240; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_TONGUE = 3; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_SKILLS = 200; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_AFFECT = 32; /* Used in char_file_u *DO*NOT*CHANGE* */
  public static final int MAX_OBJ_AFFECT = 6; /* Used in obj_file_elem *DO*NOT*CHANGE* */
  public static final int MAX_NOTE_LENGTH = 1000; /* arbitrary */

  /*
   * A MAX_PWD_LENGTH of 10 will cause BSD-derived systems with MD5 passwords
   * and GNU libc 2 passwords to be truncated.  On BSD this will enable anyone
   * with a name longer than 5 character to log in with any password.  If you
   * have such a system, it is suggested you change the limit to 20.
   *
   * Please note that this will erase your player files.  If you are not
   * prepared to do so, simply erase these lines but heed the above warning.
   */

  /**********************************************************************
   *
   * /* ====================================================================== */
  /* Java-only helpers (no C counterpart)                                    */
  /* ====================================================================== */

  /*
   * IDXTYPE (room_vnum, obj_rnum, ...) is a signed short in the C code
   * (CIRCLE_UNSIGNED_INDEX == 0).  In memory the Java port uses int for all
   * of the small integer types so that C code such as "GET_LEVEL(ch) += 1"
   * ports without casts.  Widths only matter in the binary file records
   * (CharFileU, ObjFileElem, RentInfo), whose read()/write() methods use
   * the exact widths and offsets of CircleMUD built for 64-bit Linux.
   */
  public static final int NOWHERE = -1; /* nil reference for rooms */

  public static final int NOTHING = -1; /* nil reference for objects */
  public static final int NOBODY = -1; /* nil reference for mobiles */

  /* SPECIAL(name): int name(struct char_data *ch, void *me, int cmd, char *argument) */
  @FunctionalInterface
  public interface Special {
    int call(CharData ch, Object me, Command cmd, String argument);
  }

  /*
   * A C "char **" that points at a string field somewhere in a structure
   * (used by the modify-string system: descriptor_data.str).
   */
  /** C "int *" out/in parameter. */
  public static final class IntRef {
    public int value;

    public IntRef() {}

    public IntRef(int v) {
      value = v;
    }
  }

  public interface StrRef {
    String get();

    void set(String s);

    /** Builds a StrRef for a variable: StrRef.of(() -> news, v -> news = v). */
    static StrRef of(java.util.function.Supplier<String> g, java.util.function.Consumer<String> s) {
      return new StrRef() {
        public String get() {
          return g.get();
        }

        public void set(String v) {
          s.accept(v);
        }
      };
    }
  }

  /* Read a NUL-terminated C string out of a fixed size char array. */
  static String getCstr(ByteBuffer b, int off, int len) {
    int n = 0;
    while (n < len && b.get(off + n) != 0) {
      n++;
    }
    byte[] raw = new byte[n];
    for (int i = 0; i < n; i++) {
      raw[i] = b.get(off + i);
    }
    return new String(raw, StandardCharsets.ISO_8859_1);
  }

  /*
   * Write a String into a fixed size char array, NUL padded, truncating like strncpy(.., len - 1).
   */
  static void putCstr(ByteBuffer b, int off, int len, String s) {
    byte[] raw = (s == null ? "" : s).getBytes(StandardCharsets.ISO_8859_1);
    int n = Math.min(raw.length, len - 1);
    for (int i = 0; i < len; i++) {
      b.put(off + i, i < n ? raw[i] : (byte) 0);
    }
  }

  /* Allocate a little-endian buffer for the binary files (x86-64 Linux). */
  public static ByteBuffer newFileBuffer(int size) {
    return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
  }

  /**********************************************************************
   * Structures                                                          *
   **********************************************************************/

  /*
   * C typedefs -> Java:
   *   sbyte/byte/ubyte/sh_int/ush_int/IDXTYPE and all the *_vnum, *_rnum
   *   types -> int;   int -> int;   long/time_t/bitvector_t -> long;
   *   bool -> boolean;   char * -> String
   */

  /* Extra description: used in objects, mobiles, and rooms */
  public static class ExtraDescrData {
    public String keyword; /* Keyword in look/examine          */
    public String description; /* What to see                      */
    public ExtraDescrData next; /* Next in list                     */
  }

  /* object-related structures ******************************************/

  /* object flags; used in obj_data */
  public static class ObjFlagData {
    public int[] value = new int[4]; /* Values of the item (see list)    */
    public ItemType typeFlag = ItemType.UNDEFINED; /* Type of item     */
    public int wearFlags; /* Where you can wear it     */
    public int extraFlags; /* If it hums, glows, etc.     */
    public int weight; /* Weigt what else                  */
    public int cost; /* Value when sold (gp.)            */
    public int costPerDay; /* Cost to keep pr. real day        */
    public int timer; /* Timer for object                 */
    public long bitvector; /* To set chars bits                */
  }

  /* Used in obj_file_elem *DO*NOT*CHANGE* */
  public static class ObjAffectedType {
    public ApplyType location = ApplyType.NONE; /* Which ability to change (APPLY_XXX) */
    public int modifier; /* How much it changes by              */
  }

  /* ====================== File Element for Objects ======================= */
  /*                 BEWARE: Changing it will ruin rent files    */
  /* 64-bit Linux layout: 56 bytes                                            */
  public static class ObjFileElem {
    public static final int SIZE = 56;

    public int itemNumber; /* obj_vnum, short @0 */
    public int[] value = new int[4]; /* int[4]    @4  */
    public int extraFlags; /* int       @20 */
    public int weight; /* int       @24 */
    public int timer; /* int       @28 */
    public long bitvector; /* long      @32 */
    public ObjAffectedType[] affected = new ObjAffectedType[MAX_OBJ_AFFECT]; /* @40 */

    public ObjFileElem() {
      for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
        affected[i] = new ObjAffectedType();
      }
    }

    public static ObjFileElem read(ByteBuffer b, int o) {
      ObjFileElem e = new ObjFileElem();
      e.itemNumber = b.getShort(o);
      for (int i = 0; i < 4; i++) {
        e.value[i] = b.getInt(o + 4 + 4 * i);
      }
      e.extraFlags = b.getInt(o + 20);
      e.weight = b.getInt(o + 24);
      e.timer = b.getInt(o + 28);
      e.bitvector = b.getLong(o + 32);
      for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
        e.affected[i].location = ApplyType.fromValue(b.get(o + 40 + 2 * i));
        e.affected[i].modifier = b.get(o + 41 + 2 * i);
      }
      return e;
    }

    public void write(ByteBuffer b, int o) {
      for (int i = 0; i < SIZE; i++) {
        b.put(o + i, (byte) 0);
      }
      b.putShort(o, (short) itemNumber);
      for (int i = 0; i < 4; i++) {
        b.putInt(o + 4 + 4 * i, value[i]);
      }
      b.putInt(o + 20, extraFlags);
      b.putInt(o + 24, weight);
      b.putInt(o + 28, timer);
      b.putLong(o + 32, bitvector);
      for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
        b.put(o + 40 + 2 * i, (byte) affected[i].location.value());
        b.put(o + 41 + 2 * i, (byte) affected[i].modifier);
      }
    }
  }

  /* header block for rent files.  BEWARE: Changing it will ruin rent files  */
  /* 14 ints = 56 bytes                                                       */
  public static class RentInfo {
    public static final int SIZE = 56;

    public int time;
    public int rentcode; /* the number as stored in the file; see code() */
    public int netCostPerDiem;
    public int gold;
    public int account;
    public int nitems;
    public int spare0;
    public int spare1;
    public int spare2;
    public int spare3;
    public int spare4;
    public int spare5;
    public int spare6;
    public int spare7;

    /** The rent code; a number in the file that is not a rent code reads as UNDEF (C: rentcode). */
    public RentCode code() {
      return RentCode.fromValue(rentcode);
    }

    public void setCode(RentCode c) {
      rentcode = c.value();
    }

    public static RentInfo read(ByteBuffer b, int o) {
      RentInfo r = new RentInfo();
      r.time = b.getInt(o);
      r.rentcode = b.getInt(o + 4);
      r.netCostPerDiem = b.getInt(o + 8);
      r.gold = b.getInt(o + 12);
      r.account = b.getInt(o + 16);
      r.nitems = b.getInt(o + 20);
      r.spare0 = b.getInt(o + 24);
      r.spare1 = b.getInt(o + 28);
      r.spare2 = b.getInt(o + 32);
      r.spare3 = b.getInt(o + 36);
      r.spare4 = b.getInt(o + 40);
      r.spare5 = b.getInt(o + 44);
      r.spare6 = b.getInt(o + 48);
      r.spare7 = b.getInt(o + 52);
      return r;
    }

    public void write(ByteBuffer b, int o) {
      b.putInt(o, time);
      b.putInt(o + 4, rentcode);
      b.putInt(o + 8, netCostPerDiem);
      b.putInt(o + 12, gold);
      b.putInt(o + 16, account);
      b.putInt(o + 20, nitems);
      b.putInt(o + 24, spare0);
      b.putInt(o + 28, spare1);
      b.putInt(o + 32, spare2);
      b.putInt(o + 36, spare3);
      b.putInt(o + 40, spare4);
      b.putInt(o + 44, spare5);
      b.putInt(o + 48, spare6);
      b.putInt(o + 52, spare7);
    }
  }

  /* ======================================================================= */

  /* room-related structures ************************************************/

  public static class RoomDirectionData {
    public String generalDescription; /* When look DIR. */

    public String keyword; /* for open/close */

    public int exitInfo; /* Exit info (raw bitvector, see flags()) */
    public int key; /* Key's number (-1 for no key) */
    public int toRoom; /* Where direction leads (NOWHERE) */

    public Flags<ExitFlag> flags() {
      return Flags.fromBits(exitInfo);
    }

    public void flags(Flags<ExitFlag> f) {
      exitInfo = (int) f.bits();
    }

    /** True if any of the flags is set. */
    public boolean isFlagged(ExitFlag... f) {
      return flags().hasAny(f);
    }

    public void setFlag(ExitFlag... f) {
      flags(flags().with(f));
    }

    public void removeFlag(ExitFlag... f) {
      flags(flags().without(f));
    }

    public void toggleFlag(ExitFlag f) {
      flags(flags().toggled(f));
    }
  }

  /* char-related structures ************************************************/

  /* memory structure for characters */
  public static class MemoryRec {
    /* struct memory_rec_struct / memory_rec */
    public long id;
    public MemoryRec next;
  }

  /* This structure is purely intended to be an easy way to transfer */
  /* and return information about time (real or mudwise).            */
  public static class TimeInfoData {
    public int hours;
    public int day;
    public int month;
    public int year;
  }

  /* These data contain information about a players time data */
  public static class TimeData {
    public long birth; /* This represents the characters age                */
    public long logon; /* Time of the last logon (used to calculate played) */
    public int played; /* This is the total accumulated time played in secs */
  }

  /* An affect structure.  Used in char_file_u *DO*NOT*CHANGE* */
  /* File form is 24 bytes (the trailing "next" pointer is not meaningful on disk). */
  public static class AffectedType {
    public static final int SIZE = 24;

    public int type; /* The type of spell that caused this      */
    public int duration; /* For how long its effects will last      */
    public int modifier; /* This is added to apropriate ability     */
    public ApplyType location = ApplyType.NONE; /* Tells which ability to change(APPLY_XXX)*/
    public long bitvector; /* Tells which bits to set (AFF_XXX) */

    public Flags<AffectFlag> flags() {
      return Flags.fromBits(bitvector);
    }

    public void flags(Flags<AffectFlag> f) {
      bitvector = f.bits();
    }

    public AffectedType next;

    static AffectedType read(ByteBuffer b, int o) {
      AffectedType a = new AffectedType();
      a.type = b.getShort(o);
      a.duration = b.getShort(o + 2);
      a.modifier = b.get(o + 4);
      a.location = ApplyType.fromValue(b.get(o + 5));
      a.bitvector = b.getLong(o + 8);
      return a;
    }

    void write(ByteBuffer b, int o) {
      b.putShort(o, (short) type);
      b.putShort(o + 2, (short) duration);
      b.put(o + 4, (byte) modifier);
      b.put(o + 5, (byte) location.value());
      b.putLong(o + 8, bitvector);
    }
  }

  /* Structure used for chars following other chars */
  public static class FollowType {
    public CharData follower;
    public FollowType next;
  }

  /* ==================== File Structure for Player ======================= */
  /*             BEWARE: Changing it will ruin the playerfile   */
  /* 64-bit Linux layout: 1608 bytes per record                                */
  public static class CharFileU {
    public static final int SIZE = 1608;

    /* char_player_data */
    public String name; /* char[MAX_NAME_LENGTH+1]  @0   */
    public String description; /* char[EXDSCR_LENGTH]      @21  */
    public String title; /* char[MAX_TITLE_LENGTH+1] @261 */
    public int sex; /* @342 */
    public int chclass; /* @343 */
    public int level; /* @344 */
    public int hometown; /* sh_int @346 */
    public long birth; /* Time of birth of character     @352 */
    public int played; /* Number of secs played in total @360 */
    public int weight; /* ubyte @364 */
    public int height; /* ubyte @365 */

    public String pwd; /* character's password char[MAX_PWD_LENGTH+1] @366 */

    public CharSpecialDataSaved charSpecialsSaved = new CharSpecialDataSaved(); /* @384 */
    public PlayerSpecialDataSaved playerSpecialsSaved = new PlayerSpecialDataSaved(); /* @432 */
    public CharAbilityData abilities = new CharAbilityData(); /* @760 */
    public CharPointData points = new CharPointData(); /* @768 */
    public AffectedType[] affected = new AffectedType[MAX_AFFECT]; /* @800 */

    public long lastLogon; /* Time (in secs) of last logon @1568 */
    public String host; /* host of last logon char[HOST_LENGTH+1] @1576 */

    public CharFileU() {
      for (int i = 0; i < MAX_AFFECT; i++) {
        affected[i] = new AffectedType();
      }
    }

    /* Read one record located at byte offset 'o' of 'b' (little-endian). */
    public static CharFileU read(ByteBuffer b, int o) {
      CharFileU c = new CharFileU();
      c.name = getCstr(b, o, MAX_NAME_LENGTH + 1);
      c.description = getCstr(b, o + 21, EXDSCR_LENGTH);
      c.title = getCstr(b, o + 261, MAX_TITLE_LENGTH + 1);
      c.sex = b.get(o + 342);
      c.chclass = b.get(o + 343);
      c.level = b.get(o + 344);
      c.hometown = b.getShort(o + 346);
      c.birth = b.getLong(o + 352);
      c.played = b.getInt(o + 360);
      c.weight = b.get(o + 364) & 0xFF;
      c.height = b.get(o + 365) & 0xFF;
      c.pwd = getCstr(b, o + 366, MAX_PWD_LENGTH + 1);
      c.charSpecialsSaved = CharSpecialDataSaved.read(b, o + 384);
      c.playerSpecialsSaved = PlayerSpecialDataSaved.read(b, o + 432);
      c.abilities = CharAbilityData.read(b, o + 760);
      c.points = CharPointData.read(b, o + 768);
      for (int i = 0; i < MAX_AFFECT; i++) {
        c.affected[i] = AffectedType.read(b, o + 800 + AffectedType.SIZE * i);
      }
      c.lastLogon = b.getLong(o + 1568);
      c.host = getCstr(b, o + 1576, HOST_LENGTH + 1);
      return c;
    }

    /* Write one record at byte offset 'o' (padding bytes are zeroed). */
    public void write(ByteBuffer b, int o) {
      for (int i = 0; i < SIZE; i++) {
        b.put(o + i, (byte) 0);
      }
      putCstr(b, o, MAX_NAME_LENGTH + 1, name);
      putCstr(b, o + 21, EXDSCR_LENGTH, description);
      putCstr(b, o + 261, MAX_TITLE_LENGTH + 1, title);
      b.put(o + 342, (byte) sex);
      b.put(o + 343, (byte) chclass);
      b.put(o + 344, (byte) level);
      b.putShort(o + 346, (short) hometown);
      b.putLong(o + 352, birth);
      b.putInt(o + 360, played);
      b.put(o + 364, (byte) weight);
      b.put(o + 365, (byte) height);
      putCstr(b, o + 366, MAX_PWD_LENGTH + 1, pwd);
      charSpecialsSaved.write(b, o + 384);
      playerSpecialsSaved.write(b, o + 432);
      abilities.write(b, o + 760);
      points.write(b, o + 768);
      for (int i = 0; i < MAX_AFFECT; i++) {
        affected[i].write(b, o + 800 + AffectedType.SIZE * i);
      }
      b.putLong(o + 1568, lastLogon);
      putCstr(b, o + 1576, HOST_LENGTH + 1, host);
    }
  }

  /* ====================================================================== */

  /* descriptor-related structures ******************************************/

  public static class TxtBlock {
    public byte[] text;
    public int aliased;
    public TxtBlock next;
  }

  public static class TxtQ {
    public TxtBlock head;
    public TxtBlock tail;
  }

  /* other miscellaneous structures ***************************************/

  public static class MsgType {
    public String attackerMsg; /* message to attacker */
    public String victimMsg; /* message to victim   */
    public String roomMsg; /* message to room     */
  }

  public static class MessageType {
    public MsgType dieMsg = new MsgType(); /* messages when death */
    public MsgType missMsg = new MsgType(); /* messages when miss */
    public MsgType hitMsg = new MsgType(); /* messages when hit */
    public MsgType godMsg = new MsgType(); /* messages when hit on god */
    public MessageType next; /* to next messages of this kind. */
  }

  public static class MessageList {
    public int aType; /* Attack type */
    public int numberOfAttacks; /* How many attack messages to chose from. */
    public MessageType msg; /* List of messages. */
  }

  public static class DexSkillType {
    public int pPocket;
    public int pLocks;
    public int traps;
    public int sneak;
    public int hide;

    public DexSkillType() {}

    public DexSkillType(int pPocket, int pLocks, int traps, int sneak, int hide) {
      this.pPocket = pPocket;
      this.pLocks = pLocks;
      this.traps = traps;
      this.sneak = sneak;
      this.hide = hide;
    }
  }

  public static class DexAppType {
    public int reaction;
    public int missAtt;
    public int defensive;

    public DexAppType() {}

    public DexAppType(int reaction, int missAtt, int defensive) {
      this.reaction = reaction;
      this.missAtt = missAtt;
      this.defensive = defensive;
    }
  }

  public static class StrAppType {
    public int tohit; /* To Hit (THAC0) Bonus/Penalty        */
    public int todam; /* Damage Bonus/Penalty                */
    public int carryW; /* Maximum weight that can be carrried */
    public int wieldW; /* Maximum weight that can be wielded  */

    public StrAppType() {}

    public StrAppType(int tohit, int todam, int carryW, int wieldW) {
      this.tohit = tohit;
      this.todam = todam;
      this.carryW = carryW;
      this.wieldW = wieldW;
    }
  }

  public static class WisAppType {
    public int bonus; /* how many practices player gains per lev */

    public WisAppType() {}

    public WisAppType(int bonus) {
      this.bonus = bonus;
    }
  }

  public static class IntAppType {
    public int learn; /* how many % a player learns a spell/skill */

    public IntAppType() {}

    public IntAppType(int learn) {
      this.learn = learn;
    }
  }

  public static class ConAppType {
    public int hitp;
    public int shock;

    public ConAppType() {}

    public ConAppType(int hitp, int shock) {
      this.hitp = hitp;
      this.shock = shock;
    }
  }

  public static class WeatherData {
    public int pressure; /* How is the pressure ( Mb ) */
    public int change; /* How fast and what way does it change. */
    public Sky sky = Sky.CLOUDLESS; /* How is the sky. */
    public Sunlight sunlight = Sunlight.DARK; /* And how much sun. */
  }

  /*
   * Element in monster and object index-tables.
   *
   * NOTE: Assumes sizeof(mob_vnum) >= sizeof(obj_vnum)
   */
  public static class IndexData {
    public int vnum; /* virtual number of this mob/obj */
    public int number; /* number of existing units of this mob/obj */
    public Special func;
  }

  public static class GuildInfoType {
    public int pcClass;
    public int guildRoom;
    public int direction;

    public GuildInfoType() {}

    public GuildInfoType(int pcClass, int guildRoom, int direction) {
      this.pcClass = pcClass;
      this.guildRoom = guildRoom;
      this.direction = direction;
    }
  }
}
