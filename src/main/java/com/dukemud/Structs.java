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
import com.dukemud.type.CharClass;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.Position;
import com.dukemud.type.RentCode;
import com.dukemud.type.Sex;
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

  /* general player-related info, usually PC's and NPC's */
  public static class CharPlayerData {
    public String passwd; /* character's password      */
    public String name; /* PC / NPC s name (kill ...  )         */
    public String shortDescr; /* for NPC 'actions'                    */
    public String longDescr; /* for 'look'        */
    public String description; /* Extra descriptions                   */
    public String title; /* PC / NPC's title                     */
    public Sex sex = Sex.NEUTRAL; /* PC / NPC's sex                       */
    public CharClass chclass = CharClass.MAGIC_USER; /* PC / NPC's class (NPCs are 0, as in C)  */
    public int level; /* PC / NPC's level                     */
    public int hometown; /* PC s Hometown (zone)                 */
    public TimeData time = new TimeData(); /* PC's AGE in days                 */
    public int weight; /* PC / NPC's weight                    */
    public int height; /* PC / NPC's height                    */
  }

  /* Char's abilities.  Used in char_file_u *DO*NOT*CHANGE* */
  public static class CharAbilityData {
    public static final int SIZE = 7;

    public int str;
    public int strAdd; /* 000 - 100 if strength 18             */
    public int intel;
    public int wis;
    public int dex;
    public int con;
    public int cha;

    static CharAbilityData read(ByteBuffer b, int o) {
      CharAbilityData a = new CharAbilityData();
      a.str = b.get(o);
      a.strAdd = b.get(o + 1);
      a.intel = b.get(o + 2);
      a.wis = b.get(o + 3);
      a.dex = b.get(o + 4);
      a.con = b.get(o + 5);
      a.cha = b.get(o + 6);
      return a;
    }

    void write(ByteBuffer b, int o) {
      b.put(o, (byte) str);
      b.put(o + 1, (byte) strAdd);
      b.put(o + 2, (byte) intel);
      b.put(o + 3, (byte) wis);
      b.put(o + 4, (byte) dex);
      b.put(o + 5, (byte) con);
      b.put(o + 6, (byte) cha);
    }

    /* struct assignment: *dst = *src */
    public void copyFrom(CharAbilityData s) {
      str = s.str;
      strAdd = s.strAdd;
      intel = s.intel;
      wis = s.wis;
      dex = s.dex;
      con = s.con;
      cha = s.cha;
    }
  }

  /* Char's points.  Used in char_file_u *DO*NOT*CHANGE* */
  public static class CharPointData {
    public static final int SIZE = 32;

    public int mana;
    public int maxMana; /* Max mana for PC/NPC    */
    public int hit;
    public int maxHit; /* Max hit for PC/NPC                      */
    public int move;
    public int maxMove; /* Max move for PC/NPC                     */

    public int armor; /* Internal -100..100, external -10..10 AC */
    public int gold; /* Money carried                           */
    public int bankGold; /* Gold the char has in a bank account    */
    public int exp; /* The experience of the player            */

    public int hitroll; /* Any bonus or penalty to the hit roll    */
    public int damroll; /* Any bonus or penalty to the damage roll */

    static CharPointData read(ByteBuffer b, int o) {
      CharPointData p = new CharPointData();
      p.mana = b.getShort(o);
      p.maxMana = b.getShort(o + 2);
      p.hit = b.getShort(o + 4);
      p.maxHit = b.getShort(o + 6);
      p.move = b.getShort(o + 8);
      p.maxMove = b.getShort(o + 10);
      p.armor = b.getShort(o + 12);
      p.gold = b.getInt(o + 16);
      p.bankGold = b.getInt(o + 20);
      p.exp = b.getInt(o + 24);
      p.hitroll = b.get(o + 28);
      p.damroll = b.get(o + 29);
      return p;
    }

    void write(ByteBuffer b, int o) {
      b.putShort(o, (short) mana);
      b.putShort(o + 2, (short) maxMana);
      b.putShort(o + 4, (short) hit);
      b.putShort(o + 6, (short) maxHit);
      b.putShort(o + 8, (short) move);
      b.putShort(o + 10, (short) maxMove);
      b.putShort(o + 12, (short) armor);
      b.putInt(o + 16, gold);
      b.putInt(o + 20, bankGold);
      b.putInt(o + 24, exp);
      b.put(o + 28, (byte) hitroll);
      b.put(o + 29, (byte) damroll);
    }

    /* struct assignment: *dst = *src */
    public void copyFrom(CharPointData s) {
      mana = s.mana;
      maxMana = s.maxMana;
      hit = s.hit;
      maxHit = s.maxHit;
      move = s.move;
      maxMove = s.maxMove;
      armor = s.armor;
      gold = s.gold;
      bankGold = s.bankGold;
      exp = s.exp;
      hitroll = s.hitroll;
      damroll = s.damroll;
    }
  }

  /*
   * char_special_data_saved: specials which both a PC and an NPC have in
   * common, but which must be saved to the playerfile for PC's.
   *
   * WARNING:  Do not change this structure.  Doing so will ruin the
   * playerfile.  If you want to add to the playerfile, use the spares
   * in player_special_data.
   */
  public static class CharSpecialDataSaved {
    public static final int SIZE = 48;

    public int alignment; /* +-1000 for alignments                */
    public long idnum; /* player's idnum; -1 for mobiles */
    public long act; /* act flag for NPC's; player flag for PC's */

    public long affectedBy; /* Bitvector for spells/skills affected by */
    public int[] applySavingThrow = new int[5]; /* Saving throw (Bonuses) */

    static CharSpecialDataSaved read(ByteBuffer b, int o) {
      CharSpecialDataSaved s = new CharSpecialDataSaved();
      s.alignment = b.getInt(o);
      s.idnum = b.getLong(o + 8);
      s.act = b.getLong(o + 16);
      s.affectedBy = b.getLong(o + 24);
      for (int i = 0; i < 5; i++) {
        s.applySavingThrow[i] = b.getShort(o + 32 + 2 * i);
      }
      return s;
    }

    void write(ByteBuffer b, int o) {
      b.putInt(o, alignment);
      b.putLong(o + 8, idnum);
      b.putLong(o + 16, act);
      b.putLong(o + 24, affectedBy);
      for (int i = 0; i < 5; i++) {
        b.putShort(o + 32 + 2 * i, (short) applySavingThrow[i]);
      }
    }
  }

  /* Special playing constants shared by PCs and NPCs which aren't in pfile */
  public static class CharSpecialData {
    public CharData fighting; /* Opponent */
    public CharData hunting; /* Char hunted by this char */

    public Position position = Position.DEAD; /* Standing, fighting, sleeping, etc. */

    public int carryWeight; /* Carried weight */
    public int carryItems; /* Number of items carried */
    public int timer; /* Timer for update */

    public CharSpecialDataSaved saved = new CharSpecialDataSaved(); /* constants saved in plrfile */
  }

  /*
   *  If you want to add new values to the playerfile, do it here.  DO NOT
   * ADD, DELETE OR MOVE ANY OF THE VARIABLES - doing so will change the
   * size of the structure and ruin the playerfile.  However, you can change
   * the names of the spares to something more meaningful, and then use them
   * in your new code.  They will automatically be transferred from the
   * playerfile into memory when players log in.
   */
  public static class PlayerSpecialDataSaved {
    public static final int SIZE = 328;

    public int[] skills = new int[MAX_SKILLS + 1]; /* array of skills plus skill 0 */
    public int PADDING0; /* used to be spells_to_learn */
    public boolean[] talks = new boolean[MAX_TONGUE]; /* PC s Tongues 0 for NPC */
    public int wimpLevel; /* Below this # of hit points, flee! */
    public int freezeLevel; /* Level of god who froze char, if any */
    public int invisLevel; /* level of invisibility */
    public int loadRoom; /* Which room to place char in */
    public long pref; /* preference flags for PC's. */
    public int badPws; /* number of bad password attemps */
    public int[] conditions = new int[3]; /* Drunk, full, thirsty */

    /* spares below for future expansion.  You can change the names from
    'sparen' to something meaningful, but don't change the order.  */

    public int spare0;
    public int spare1;
    public int spare2;
    public int spare3;
    public int spare4;
    public int spare5;
    public int spellsToLearn; /* How many can you learn yet this level*/
    public int spare7;
    public int spare8;
    public int spare9;
    public int spare10;
    public int spare11;
    public int spare12;
    public int spare13;
    public int spare14;
    public int spare15;
    public int spare16;
    public long spare17;
    public long spare18;
    public long spare19;
    public long spare20;
    public long spare21;

    static PlayerSpecialDataSaved read(ByteBuffer b, int o0) {
      PlayerSpecialDataSaved s = new PlayerSpecialDataSaved();
      s.readFields(b, o0);
      return s;
    }

    private void readFields(ByteBuffer b, int o) {
      for (int i = 0; i <= MAX_SKILLS; i++) {
        skills[i] = b.get(o + i);
      }
      PADDING0 = b.get(o + 201);
      for (int i = 0; i < MAX_TONGUE; i++) {
        talks[i] = b.get(o + 202 + i) != 0;
      }
      wimpLevel = b.getInt(o + 208);
      freezeLevel = b.get(o + 212);
      invisLevel = b.getShort(o + 214);
      loadRoom = b.getShort(o + 216);
      pref = b.getLong(o + 224);
      badPws = b.get(o + 232) & 0xFF;
      for (int i = 0; i < 3; i++) {
        conditions[i] = b.get(o + 233 + i);
      }
      spare0 = b.get(o + 236) & 0xFF;
      spare1 = b.get(o + 237) & 0xFF;
      spare2 = b.get(o + 238) & 0xFF;
      spare3 = b.get(o + 239) & 0xFF;
      spare4 = b.get(o + 240) & 0xFF;
      spare5 = b.get(o + 241) & 0xFF;
      spellsToLearn = b.getInt(o + 244);
      spare7 = b.getInt(o + 248);
      spare8 = b.getInt(o + 252);
      spare9 = b.getInt(o + 256);
      spare10 = b.getInt(o + 260);
      spare11 = b.getInt(o + 264);
      spare12 = b.getInt(o + 268);
      spare13 = b.getInt(o + 272);
      spare14 = b.getInt(o + 276);
      spare15 = b.getInt(o + 280);
      spare16 = b.getInt(o + 284);
      spare17 = b.getLong(o + 288);
      spare18 = b.getLong(o + 296);
      spare19 = b.getLong(o + 304);
      spare20 = b.getLong(o + 312);
      spare21 = b.getLong(o + 320);
    }

    void write(ByteBuffer b, int o) {
      for (int i = 0; i <= MAX_SKILLS; i++) {
        b.put(o + i, (byte) skills[i]);
      }
      b.put(o + 201, (byte) PADDING0);
      for (int i = 0; i < MAX_TONGUE; i++) {
        b.put(o + 202 + i, (byte) (talks[i] ? 1 : 0));
      }
      b.putInt(o + 208, wimpLevel);
      b.put(o + 212, (byte) freezeLevel);
      b.putShort(o + 214, (short) invisLevel);
      b.putShort(o + 216, (short) loadRoom);
      b.putLong(o + 224, pref);
      b.put(o + 232, (byte) badPws);
      for (int i = 0; i < 3; i++) {
        b.put(o + 233 + i, (byte) conditions[i]);
      }
      b.put(o + 236, (byte) spare0);
      b.put(o + 237, (byte) spare1);
      b.put(o + 238, (byte) spare2);
      b.put(o + 239, (byte) spare3);
      b.put(o + 240, (byte) spare4);
      b.put(o + 241, (byte) spare5);
      b.putInt(o + 244, spellsToLearn);
      b.putInt(o + 248, spare7);
      b.putInt(o + 252, spare8);
      b.putInt(o + 256, spare9);
      b.putInt(o + 260, spare10);
      b.putInt(o + 264, spare11);
      b.putInt(o + 268, spare12);
      b.putInt(o + 272, spare13);
      b.putInt(o + 276, spare14);
      b.putInt(o + 280, spare15);
      b.putInt(o + 284, spare16);
      b.putLong(o + 288, spare17);
      b.putLong(o + 296, spare18);
      b.putLong(o + 304, spare19);
      b.putLong(o + 312, spare20);
      b.putLong(o + 320, spare21);
    }
  }

  /*
   * Specials needed only by PCs, not NPCs.  Space for this structure is
   * not allocated in memory for NPCs, but it is for PCs and the portion
   * of it labelled 'saved' is saved in the playerfile.  This structure can
   * be changed freely; beware, though, that changing the contents of
   * player_special_data_saved will corrupt the playerfile.
   */
  public static class PlayerSpecialData {
    public PlayerSpecialDataSaved saved = new PlayerSpecialDataSaved();

    public String poofin; /* Description on arrival of a god.     */
    public String poofout; /* Description upon a god's exit.       */
    public Interpreter.AliasData aliases; /* Character's aliases */
    public long lastTell; /* idnum of last tell from */
    public Object lastOlcTarg; /* olc control */
    public int lastOlcMode; /* olc control */
  }

  /* Specials used by NPCs, not PCs */
  public static class MobSpecialData {
    public MemoryRec memory; /* List of attackers to remember        */
    public int attackType; /* The Attack Type Bitvector for NPC's     */
    public Position defaultPos = Position.DEAD; /* Default position for NPC                */
    public int damnodice; /* The number of damage dice's        */
    public int damsizedice; /* The size of the damage dice's           */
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
