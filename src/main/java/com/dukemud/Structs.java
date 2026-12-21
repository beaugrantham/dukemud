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

import com.dukemud.model.CharData;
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
  public static final int USE_AUTOEQ = 0;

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
    boolean call(CharData ch, Object me, Command cmd, String argument);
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
  public static String getCstr(ByteBuffer b, int off, int len) {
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
  public static void putCstr(ByteBuffer b, int off, int len, String s) {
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

  /* object-related structures ******************************************/

  /* ======================================================================= */

  /* room-related structures ************************************************/

  /* char-related structures ************************************************/

  /* ====================================================================== */

  /* descriptor-related structures ******************************************/

  /* other miscellaneous structures ***************************************/

}
