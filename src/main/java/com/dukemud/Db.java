// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): db.c, db.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: db.c                                          Part of CircleMUD *
// *  Usage: Loading/saving chars, booting/resetting world, internal funcs   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: db.h                                          Part of CircleMUD *
// *  Usage: header file for database handling                               *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Constants.actionBitsCount;
import static com.dukemud.Constants.affectedBitsCount;
import static com.dukemud.Constants.extraBitsCount;
import static com.dukemud.Constants.roomBitsCount;
import static com.dukemud.Constants.wearBitsCount;
import static com.dukemud.Game.game;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.oneWord;
import static com.dukemud.Interpreter.searchBlock;
import static com.dukemud.Interpreter.skipSpaces;
import static com.dukemud.Structs.EXDSCR_LENGTH;
import static com.dukemud.Structs.HOST_LENGTH;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.LVL_IMPL;
import static com.dukemud.Structs.MAX_AFFECT;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.MAX_PWD_LENGTH;
import static com.dukemud.Structs.MAX_SKILLS;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.MAX_TITLE_LENGTH;
import static com.dukemud.Structs.MAX_TONGUE;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_OF_DIRS;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.PASSES_PER_SEC;
import static com.dukemud.Structs.PULSE_ZONE;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.CMP;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.READ_SIZE;
import static com.dukemud.Utils.SECS_PER_REAL_HOUR;
import static com.dukemud.Utils.UPPER;
import static com.dukemud.Utils.dice;
import static com.dukemud.Utils.exit;
import static com.dukemud.Utils.getLine;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.islower;
import static com.dukemud.Utils.isspace;
import static com.dukemud.Utils.isupper;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudTimePassed;
import static com.dukemud.Utils.mudTimeToSecs;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.pruneCrlf;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strlcpyCopy;
import static com.dukemud.Utils.time;
import static com.dukemud.Utils.touch;

import com.dukemud.Structs.StrRef;
import com.dukemud.act.ActInformative;
import com.dukemud.act.ActSocial;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharAbilityData;
import com.dukemud.model.CharData;
import com.dukemud.model.CharFileU;
import com.dukemud.model.CharPlayerData;
import com.dukemud.model.CharPointData;
import com.dukemud.model.CharSpecialData;
import com.dukemud.model.CharSpecialDataSaved;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.ExtraDescrData;
import com.dukemud.model.IndexData;
import com.dukemud.model.MobSpecialData;
import com.dukemud.model.ObjAffectedType;
import com.dukemud.model.ObjData;
import com.dukemud.model.ObjFlagData;
import com.dukemud.model.PlayerSpecialData;
import com.dukemud.model.RoomData;
import com.dukemud.model.RoomDirectionData;
import com.dukemud.model.TimeData;
import com.dukemud.model.TimeInfoData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sex;
import com.dukemud.type.Sky;
import com.dukemud.type.Sunlight;
import com.dukemud.type.WearPosition;

/**
 * Port of CircleMUD 3.1 db.h / db.c.
 *
 * <p>The C free_xxx and destroy_db routines are left to the garbage collector (free_player_index,
 * free_text_files and free_help remain as thin equivalents).
 */
public final class Db {
  private Db() {}

  /* arbitrary constants used by index_boot() (must be unique) */
  public static final int DB_BOOT_WLD = 0;
  public static final int DB_BOOT_MOB = 1;
  public static final int DB_BOOT_OBJ = 2;
  public static final int DB_BOOT_ZON = 3;
  public static final int DB_BOOT_SHP = 4;
  public static final int DB_BOOT_HLP = 5;

  /* Target: CIRCLE_UNIX path components (the only platform DukeMUD supports) */
  public static final String LIB_WORLD = "world/";
  public static final String LIB_TEXT = "text/";
  public static final String LIB_TEXT_HELP = "text/help/";
  public static final String LIB_MISC = "misc/";
  public static final String LIB_ETC = "etc/";
  public static final String LIB_PLRTEXT = "plrtext/";
  public static final String LIB_PLROBJS = "plrobjs/";
  public static final String LIB_PLRALIAS = "plralias/";
  public static final String LIB_HOUSE = "house/";
  public static final String SLASH = "/";

  public static final String SUF_OBJS = "objs";
  public static final String SUF_TEXT = "text";
  public static final String SUF_ALIAS = "alias";

  public static final String FASTBOOT_FILE = "../.fastboot"; /* autorun: boot without sleep  */
  public static final String KILLSCRIPT_FILE = "../.killscript"; /* autorun: shut mud down       */
  public static final String PAUSE_FILE = "../pause"; /* autorun: don't restart mud   */

  /* names of various files and directories */
  public static final String INDEX_FILE = "index"; /* index of world files */
  public static final String MINDEX_FILE = "index.mini"; /* ... and for mini-mud-mode */
  public static final String WLD_PREFIX = LIB_WORLD + "wld" + SLASH; /* room definitions */
  public static final String MOB_PREFIX = LIB_WORLD + "mob" + SLASH; /* monster prototypes */
  public static final String OBJ_PREFIX = LIB_WORLD + "obj" + SLASH; /* object prototypes */
  public static final String ZON_PREFIX = LIB_WORLD + "zon" + SLASH; /* zon defs & command tables */
  public static final String SHP_PREFIX = LIB_WORLD + "shp" + SLASH; /* shop definitions */
  public static final String HLP_PREFIX = LIB_TEXT + "help" + SLASH; /* for HELP <keyword> */

  public static final String CREDITS_FILE = LIB_TEXT + "credits"; /* for the 'credits' command */
  public static final String NEWS_FILE = LIB_TEXT + "news"; /* for the 'news' command */
  public static final String MOTD_FILE = LIB_TEXT + "motd"; /* messages of the day / mortal */
  public static final String IMOTD_FILE = LIB_TEXT + "imotd"; /* messages of the day / immort */
  public static final String GREETINGS_FILE = LIB_TEXT + "greetings"; /* The opening screen. */
  public static final String HELP_PAGE_FILE = LIB_TEXT_HELP + "screen"; /* for HELP <CR> */
  public static final String INFO_FILE = LIB_TEXT + "info"; /* for INFO */
  public static final String WIZLIST_FILE = LIB_TEXT + "wizlist"; /* for WIZLIST */
  public static final String IMMLIST_FILE = LIB_TEXT + "immlist"; /* for IMMLIST */
  public static final String BACKGROUND_FILE =
      LIB_TEXT + "background"; /* for the background story */
  public static final String POLICIES_FILE = LIB_TEXT + "policies"; /* player policies/rules */
  public static final String HANDBOOK_FILE = LIB_TEXT + "handbook"; /* handbook for new immorts */

  public static final String IDEA_FILE = LIB_MISC + "ideas"; /* for the 'idea'-command */
  public static final String TYPO_FILE = LIB_MISC + "typos"; /*         'typo' */
  public static final String BUG_FILE = LIB_MISC + "bugs"; /*         'bug' */
  public static final String MESS_FILE = LIB_MISC + "messages"; /* damage messages */
  public static final String SOCMESS_FILE = LIB_MISC + "socials"; /* messages for social acts */
  public static final String XNAME_FILE = LIB_MISC + "xnames"; /* invalid name substrings */

  public static final String PLAYER_FILE = LIB_ETC + "players"; /* the player database */
  public static final String MAIL_FILE = LIB_ETC + "plrmail"; /* for the mudmail system */
  public static final String BAN_FILE = LIB_ETC + "badsites"; /* for the siteban system */
  public static final String HCONTROL_FILE = LIB_ETC + "hcontrol"; /* for the house system */
  public static final String TIME_FILE = LIB_ETC + "time"; /* for calendar system */

  public static final int REAL = 0;
  public static final int VIRTUAL = 1;

  /* structure for the reset commands */
  public static class ResetCom {
    public char command; /* current command                      */
    public boolean ifFlag; /* if TRUE: exe only if preceding exe'd */
    public int arg1; /*                                      */
    public int arg2; /* Arguments to the command             */
    public int arg3; /*                                      */
    public int line; /* line number this command appears on  */
    /*
     *  Commands:              *
     *  'M': Read a mobile     *
     *  'O': Read an object    *
     *  'G': Give obj to mob   *
     *  'P': Put obj in obj    *
     *  'G': Obj to char       *
     *  'E': Obj to char equip *
     *  'D': Set state of door *
     */
  }

  /* zone definition structure. for the 'zone-table'   */
  public static class ZoneData {
    public String name; /* name of this zone                  */
    public int lifespan; /* how long between resets (minutes)  */
    public int age; /* current age of this zone (minutes) */
    public int bot; /* starting room number for this zone */
    public int top; /* upper limit for rooms in this zone */
    public int resetMode; /* conditions for reset (see below)   */
    public int number; /* virtual number of this zone       */
    public ResetCom[] cmd; /* command table for reset       */
    /*
     * Reset mode:
     *   0: Don't reset, and don't update age.
     *   1: Reset if no PC's are located in zone.
     *   2: Just reset.
     */
  }

  /* for queueing zones for update   */
  public static class ResetQElement {
    public int zoneToReset; /* ref to zone_data */
    public ResetQElement next;
  }

  /* structure for the update queue     */
  public static class ResetQType {
    public ResetQElement head;
    public ResetQElement tail;
  }

  public static class PlayerIndexElement {
    public String name;
    public long id;
  }

  public static class HelpIndexElement {
    public String keyword;
    public String entry;
    public int duplicate;
  }

  /* don't change these */
  public static final int BAN_NOT = 0;
  public static final int BAN_NEW = 1;
  public static final int BAN_SELECT = 2;
  public static final int BAN_ALL = 3;
  public static final int BANNED_SITE_LENGTH = 50;

  public static class BanListElement {
    public String site; /* BANNED_SITE_LENGTH+1 in C */
    public int type;
    public long date; /* time_t */
    public String name; /* MAX_NAME_LENGTH+1 in C */
    public BanListElement next;
  }

  /*
   * sizeof() of the C structures on the 64-bit Linux build; only used to print the same
   * "N rooms, M bytes" lines that the C server logs at boot.
   */
  public static final int SIZEOF_ROOM_DATA = 112;
  public static final int SIZEOF_INDEX_DATA = 16;
  public static final int SIZEOF_CHAR_DATA = 472;
  public static final int SIZEOF_OBJ_DATA = 176;
  public static final int SIZEOF_ZONE_DATA = 40;
  public static final int SIZEOF_HELP_INDEX_ELEMENT = 24;

  /**************************************************************************
   *  declarations of most of the 'global' variables                         *
   **************************************************************************/

  /* The global variables declared here in C are the fields of GameState (see Game.game). */

  /* the C "static" locals of parse_room(), parse_mobile(), parse_object() and load_zones() */

  /** Allocation helpers standing in for CREATE(x, struct y, n). */
  private static RoomData[] newRooms(int n) {
    RoomData[] a = new RoomData[n];
    for (int k = 0; k < n; k++) {
      a[k] = new RoomData();
    }
    return a;
  }

  private static CharData[] newChars(int n) {
    CharData[] a = new CharData[n];
    for (int k = 0; k < n; k++) {
      a[k] = new CharData();
    }
    return a;
  }

  private static ObjData[] newObjs(int n) {
    ObjData[] a = new ObjData[n];
    for (int k = 0; k < n; k++) {
      a[k] = new ObjData();
    }
    return a;
  }

  private static IndexData[] newIndex(int n) {
    IndexData[] a = new IndexData[n];
    for (int k = 0; k < n; k++) {
      a[k] = new IndexData();
    }
    return a;
  }

  /* char at index of a C string; 0 at the terminator */
  private static char at(String s, int i) {
    return i < s.length() ? s.charAt(i) : 0;
  }

  /* strchr(set, c) != NULL, including the quirk that c == '\0' finds the terminator */
  private static boolean strchrIn(String set, char c) {
    return c == 0 || set.indexOf(c) >= 0;
  }

  /** atoi()/atol(): leading whitespace, optional sign, digits; 0 if none. */
  public static long atol(String s) {
    int i = 0;
    int n = s.length();
    while (i < n && isspace(s.charAt(i))) {
      i++;
    }
    boolean neg = false;
    if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
      neg = s.charAt(i) == '-';
      i++;
    }
    long v = 0;
    while (i < n && isdigit(s.charAt(i))) {
      v = v * 10 + (s.charAt(i) - '0');
      i++;
    }
    return neg ? -v : v;
  }

  public static int atoi(String s) {
    return (int) atol(s);
  }

  /*************************************************************************
   *  routines for booting the system                                       *
   *************************************************************************/

  /* this is necessary for the autowiz system */
  public static void rebootWizlists() {
    fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> game.wizlist, v -> game.wizlist = v));
    fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> game.immlist, v -> game.immlist = v));
  }

  /* Wipe out all the loaded text files, for shutting down. */
  public static void freeTextFiles() {
    game.wizlist =
        game.immlist =
            game.news =
                game.credits =
                    game.motd =
                        game.imotd =
                            game.help =
                                game.info =
                                    game.policies =
                                        game.handbook = game.background = game.GREETINGS = null;
  }

  public static void bootWorld() {
    log("Loading zone table.");
    indexBoot(DB_BOOT_ZON);

    log("Loading rooms.");
    indexBoot(DB_BOOT_WLD);

    log("Renumbering rooms.");
    renumWorld();

    log("Checking start rooms.");
    checkStartRooms();

    log("Loading mobs and generating index.");
    indexBoot(DB_BOOT_MOB);

    log("Loading objs and generating index.");
    indexBoot(DB_BOOT_OBJ);

    log("Renumbering zone table.");
    renumZoneTable();

    if (!game.noSpecials) {
      log("Loading shops.");
      indexBoot(DB_BOOT_SHP);
    }
  }

  public static void freeExtraDescriptions(ExtraDescrData edesc) {
    /* garbage collected */
  }

  /* body of the C boot_db() */
  public static void bootDb() {
    int i;

    log("Boot db -- BEGIN.");

    log("Resetting the game time:");
    resetTime();

    log("Reading news, credits, help, bground, info & motds.");
    fileToStringAlloc(NEWS_FILE, StrRef.of(() -> game.news, v -> game.news = v));
    fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> game.credits, v -> game.credits = v));
    fileToStringAlloc(MOTD_FILE, StrRef.of(() -> game.motd, v -> game.motd = v));
    fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> game.imotd, v -> game.imotd = v));
    fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> game.help, v -> game.help = v));
    fileToStringAlloc(INFO_FILE, StrRef.of(() -> game.info, v -> game.info = v));
    fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> game.wizlist, v -> game.wizlist = v));
    fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> game.immlist, v -> game.immlist = v));
    fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> game.policies, v -> game.policies = v));
    fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> game.handbook, v -> game.handbook = v));
    fileToStringAlloc(BACKGROUND_FILE, StrRef.of(() -> game.background, v -> game.background = v));
    if (fileToStringAlloc(GREETINGS_FILE, StrRef.of(() -> game.GREETINGS, v -> game.GREETINGS = v))
        == 0) {
      game.GREETINGS = pruneCrlf(game.GREETINGS);
    }

    log("Loading spell definitions.");
    SpellParser.magAssignSpells();

    bootWorld();

    log("Loading help entries.");
    indexBoot(DB_BOOT_HLP);

    log("Generating player index.");
    buildPlayerIndex();

    log("Loading fight messages.");
    Fight.loadMessages();
    log("Loading social messages.");
    ActSocial.bootSocialMessages();

    log("Assigning function pointers:");

    if (!game.noSpecials) {
      log("   Mobiles.");
      SpecAssign.assignMobiles();
      log("   Shopkeepers.");
      Shop.assignTheShopkeepers();
      log("   Objects.");
      SpecAssign.assignObjects();
      log("   Rooms.");
      SpecAssign.assignRooms();
    }

    log("Assigning spell and skill levels.");
    PlayerClass.initSpellLevels();

    ActInformative.sortCommands();
    SpecProcs.sortSpells();
    log("Booting mail system.");
    if (!Mail.scanFile()) {
      log("    Mail boot failed -- Mail system disabled");
      game.noMail = true;
    }
    log("Reading banned site and invalid-name list.");
    Ban.loadBanned();
    Ban.readInvalidList();

    if (!game.noRentCheck) {
      log("Deleting timed-out crash and rent files:");
      ObjSave.updateObjFile();
      log("   Done.");
    }

    /* Moved here so the object limit code works. -gg 6/24/98 */
    if (!game.miniMud) {
      log("Booting houses.");
      House.houseBoot();
    }

    for (i = 0; i <= game.topOfZoneTable; i++) {
      log(
          "Resetting #%d: %s (rooms %d-%d).",
          game.zoneTable[i].number,
          game.zoneTable[i].name,
          game.zoneTable[i].bot,
          game.zoneTable[i].top);
      resetZone(i);
    }

    game.resetQ.head = game.resetQ.tail = null;

    game.bootTime = time(0);

    log("Boot db -- DONE.");
  }

  /* reset the time in the game from file */
  public static void resetTime() {
    long beginningOfTime = 0;
    CFile bgtime;

    if ((bgtime = CFile.fopen(TIME_FILE, "r")) == null) {
      log("SYSERR: Can't read from '%s' time file.", TIME_FILE);
    } else {
      Scanf.Result r = bgtime.fscanf("%ld\n");
      if (r.count >= 1) {
        beginningOfTime = r.l(0);
      }
      bgtime.fclose();
    }
    if (beginningOfTime == 0) {
      beginningOfTime = 650336715L;
    }

    game.timeInfo = mudTimePassed(time(0), beginningOfTime);

    if (game.timeInfo.getHours() <= 4) {
      game.weatherInfo.setSunlight(Sunlight.DARK);
    } else if (game.timeInfo.getHours() == 5) {
      game.weatherInfo.setSunlight(Sunlight.RISE);
    } else if (game.timeInfo.getHours() <= 20) {
      game.weatherInfo.setSunlight(Sunlight.LIGHT);
    } else if (game.timeInfo.getHours() == 21) {
      game.weatherInfo.setSunlight(Sunlight.SET);
    } else {
      game.weatherInfo.setSunlight(Sunlight.DARK);
    }

    log(
        "   Current Gametime: %dH %dD %dM %dY.",
        game.timeInfo.getHours(),
        game.timeInfo.getDay(),
        game.timeInfo.getMonth(),
        game.timeInfo.getYear());

    game.weatherInfo.setPressure(960);
    if ((game.timeInfo.getMonth() >= 7) && (game.timeInfo.getMonth() <= 12)) {
      game.weatherInfo.setPressure(game.weatherInfo.getPressure() + dice(1, 50));
    } else {
      game.weatherInfo.setPressure(game.weatherInfo.getPressure() + dice(1, 80));
    }

    game.weatherInfo.setChange(0);

    if (game.weatherInfo.getPressure() <= 980) {
      game.weatherInfo.setSky(Sky.LIGHTNING);
    } else if (game.weatherInfo.getPressure() <= 1000) {
      game.weatherInfo.setSky(Sky.RAINING);
    } else if (game.weatherInfo.getPressure() <= 1020) {
      game.weatherInfo.setSky(Sky.CLOUDY);
    } else {
      game.weatherInfo.setSky(Sky.CLOUDLESS);
    }
  }

  /* Write the time in 'when' to the MUD-time file. */
  public static void saveMudTime(TimeInfoData when) {
    CFile bgtime;

    if ((bgtime = CFile.fopen(TIME_FILE, "w")) == null) {
      log("SYSERR: Can't write to '%s' time file.", TIME_FILE);
    } else {
      bgtime.fprintf("%ld\n", mudTimeToSecs(when));
      bgtime.fclose();
    }
  }

  public static void freePlayerIndex() {
    if (game.playerTable == null) {
      return;
    }

    game.playerTable = null;
    game.topOfPTable = 0;
  }

  /* generate index table for the player file */
  public static void buildPlayerIndex() {
    int nr = -1;
    long size;
    long recs;

    if ((game.playerFl = CFile.fopen(PLAYER_FILE, "r+b")) == null) {
      if (!CFile.strerrorLast.equals("No such file or directory")) {
        System.err.println("SYSERR: fatal error opening playerfile: " + CFile.strerrorLast);
        exit(1);
      } else {
        log("No playerfile.  Creating a new one.");
        touch(PLAYER_FILE);
        if ((game.playerFl = CFile.fopen(PLAYER_FILE, "r+b")) == null) {
          System.err.println("SYSERR: fatal error opening playerfile: " + CFile.strerrorLast);
          exit(1);
        }
      }
    }

    game.playerFl.fseek(0L, CFile.SEEK_END);
    size = game.playerFl.ftell();
    game.playerFl.rewind();
    if (size % CharFileU.SIZE != 0) {
      log("\007WARNING:  PLAYERFILE IS PROBABLY CORRUPT!");
    }
    recs = size / CharFileU.SIZE;
    if (recs != 0) {
      log("   %ld players in database.", recs);
      game.playerTable = new PlayerIndexElement[(int) recs];
    } else {
      game.playerTable = null;
      game.topOfPTable = -1;
      return;
    }

    byte[] raw = new byte[CharFileU.SIZE];
    for (; ; ) {
      int got = game.playerFl.fread(raw, 0, CharFileU.SIZE);
      if (got < CharFileU.SIZE) /* feof(player_fl) */ {
        break;
      }
      CharFileU dummy =
          CharFileU.read(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0);

      /* new record */
      nr++;
      game.playerTable[nr] = new PlayerIndexElement();
      StringBuilder lc = new StringBuilder();
      for (int i = 0; i < dummy.getName().length(); i++) {
        lc.append(LOWER(dummy.getName().charAt(i)));
      }
      game.playerTable[nr].name = lc.toString();
      game.playerTable[nr].id = dummy.getCharSpecialsSaved().getIdnum();
      game.topIdnum = MAX((int) game.topIdnum, (int) dummy.getCharSpecialsSaved().getIdnum());
    }

    game.topOfPTable = nr;
  }

  /*
   * Thanks to Andrey (andrey@alex-ua.com) for this bit of code, although I
   * did add the 'goto' and changed some "while()" into "do { } while()".
   * -gg 6/24/98 (technically 6/25/98, but I care not.)
   */
  public static int countAliasRecords(CFile fl) {
    StringBuilder key = new StringBuilder();
    StringBuilder nextKey = new StringBuilder();
    StringBuilder line = new StringBuilder();
    String scan;
    int totalKeywords = 0;

    /* get the first keyword line */
    getOneLine(fl, key);

    while (at(key.toString(), 0) != '$') {
      /* skip the text */
      do {
        getOneLine(fl, line);
        if (fl.feof()) {
          return ackeof();
        }
      } while (at(line.toString(), 0) != '#');

      /* now count keywords */
      scan = key.toString();
      do {
        scan = oneWord(scan, nextKey);
        if (nextKey.length() != 0) {
          ++totalKeywords;
        }
      } while (nextKey.length() != 0);

      /* get next keyword line (or $) */
      getOneLine(fl, key);

      if (fl.feof()) {
        return ackeof();
      }
    }

    return totalKeywords;
  }

  /* No, they are not evil. -gg 6/24/98 */
  private static int ackeof() {
    log("SYSERR: Unexpected end of help file.");
    exit(1); /* Some day we hope to handle these things better... */
    return 0;
  }

  /* function to count how many hash-mark delimited records exist in a file */
  public static int countHashRecords(CFile fl) {
    String buf;
    int count = 0;

    while ((buf = fl.fgets(128)) != null) {
      if (buf.charAt(0) == '#') {
        count++;
      }
    }

    return count;
  }

  public static void indexBoot(int mode) {
    String indexFilename;
    String prefix = null;
    CFile dbIndex;
    CFile dbFile;
    int recCount = 0;
    int[] size = new int[2];
    String buf2;
    String buf1 = "";

    switch (mode) {
      case DB_BOOT_WLD:
        prefix = WLD_PREFIX;
        break;
      case DB_BOOT_MOB:
        prefix = MOB_PREFIX;
        break;
      case DB_BOOT_OBJ:
        prefix = OBJ_PREFIX;
        break;
      case DB_BOOT_ZON:
        prefix = ZON_PREFIX;
        break;
      case DB_BOOT_SHP:
        prefix = SHP_PREFIX;
        break;
      case DB_BOOT_HLP:
        prefix = HLP_PREFIX;
        break;
      default:
        log("SYSERR: Unknown subcommand %d to index_boot!", mode);
        exit(1);
    }

    if (game.miniMud) {
      indexFilename = MINDEX_FILE;
    } else {
      indexFilename = INDEX_FILE;
    }

    buf2 = Printf.format("%s%s", prefix, indexFilename);
    if ((dbIndex = CFile.fopen(buf2, "r")) == null) {
      log("SYSERR: opening index file '%s': %s", buf2, CFile.strerrorLast);
      exit(1);
    }

    /* first, count the number of records in the file so we can malloc */
    buf1 = fscanfS(dbIndex, buf1);
    while (at(buf1, 0) != '$') {
      buf2 = Printf.format("%s%s", prefix, buf1);
      if ((dbFile = CFile.fopen(buf2, "r")) == null) {
        log(
            "SYSERR: File '%s' listed in '%s/%s': %s",
            buf2, prefix, indexFilename, CFile.strerrorLast);
        buf1 = fscanfS(dbIndex, buf1);
        continue;
      } else {
        if (mode == DB_BOOT_ZON) {
          recCount++;
        } else if (mode == DB_BOOT_HLP) {
          recCount += countAliasRecords(dbFile);
        } else {
          recCount += countHashRecords(dbFile);
        }
      }

      dbFile.fclose();
      buf1 = fscanfS(dbIndex, buf1);
    }

    /* Exit if 0 records, unless this is shops */
    if (recCount == 0) {
      if (mode == DB_BOOT_SHP) {
        return;
      }
      log("SYSERR: boot error - 0 records counted in %s/%s.", prefix, indexFilename);
      exit(1);
    }

    /*
     * NOTE: "bytes" does _not_ include strings or other later malloc'd things.
     */
    switch (mode) {
      case DB_BOOT_WLD:
        game.world = newRooms(recCount);
        size[0] = SIZEOF_ROOM_DATA * recCount;
        log("   %d rooms, %d bytes.", recCount, size[0]);
        break;
      case DB_BOOT_MOB:
        game.mobProto = newChars(recCount);
        game.mobIndex = newIndex(recCount);
        size[0] = SIZEOF_INDEX_DATA * recCount;
        size[1] = SIZEOF_CHAR_DATA * recCount;
        log("   %d mobs, %d bytes in index, %d bytes in prototypes.", recCount, size[0], size[1]);
        break;
      case DB_BOOT_OBJ:
        game.objProto = newObjs(recCount);
        game.objIndex = newIndex(recCount);
        size[0] = SIZEOF_INDEX_DATA * recCount;
        size[1] = SIZEOF_OBJ_DATA * recCount;
        log("   %d objs, %d bytes in index, %d bytes in prototypes.", recCount, size[0], size[1]);
        break;
      case DB_BOOT_ZON:
        game.zoneTable = new ZoneData[recCount];
        for (int k = 0; k < recCount; k++) {
          game.zoneTable[k] = new ZoneData();
        }
        size[0] = SIZEOF_ZONE_DATA * recCount;
        log("   %d zones, %d bytes.", recCount, size[0]);
        break;
      case DB_BOOT_HLP:
        game.helpTable = new HelpIndexElement[recCount];
        for (int k = 0; k < recCount; k++) {
          game.helpTable[k] = new HelpIndexElement();
        }
        size[0] = SIZEOF_HELP_INDEX_ELEMENT * recCount;
        log("   %d entries, %d bytes.", recCount, size[0]);
        break;
      default:
        break;
    }

    dbIndex.rewind();
    buf1 = fscanfS(dbIndex, buf1);
    while (at(buf1, 0) != '$') {
      buf2 = Printf.format("%s%s", prefix, buf1);
      if ((dbFile = CFile.fopen(buf2, "r")) == null) {
        log("SYSERR: %s: %s", buf2, CFile.strerrorLast);
        exit(1);
      }
      switch (mode) {
        case DB_BOOT_WLD:
        case DB_BOOT_OBJ:
        case DB_BOOT_MOB:
          discreteLoad(dbFile, mode, buf2);
          break;
        case DB_BOOT_ZON:
          loadZones(dbFile, buf2);
          break;
        case DB_BOOT_HLP:
          /*
           * If you think about it, we have a race here.  Although, this is the
           * "point-the-gun-at-your-own-foot" type of race.
           */
          loadHelp(dbFile);
          break;
        case DB_BOOT_SHP:
          Shop.bootTheShops(dbFile, buf2, recCount);
          break;
        default:
          break;
      }

      dbFile.fclose();
      buf1 = fscanfS(dbIndex, buf1);
    }
    dbIndex.fclose();

    /* sort the help index */
    if (mode == DB_BOOT_HLP) {
      /* qsort(help_table, top_of_helpt, sizeof(struct help_index_element), hsort);
       * (C's qsort is not stable; this one is.  Duplicated keywords keep file order.) */
      java.util.Arrays.sort(game.helpTable, 0, game.topOfHelpt, (x, y) -> hsort(x, y));
      game.topOfHelpt--;
    }
  }

  /* fscanf(db_index, "%s\n", buf1): on failure (EOF) buf1 keeps its old value, as in C */
  private static String fscanfS(CFile f, String old) {
    Scanf.Result r = f.fscanf("%s\n");
    return r.count >= 1 ? r.s(0) : old;
  }

  public static void discreteLoad(CFile fl, int mode, String filename) {
    int nr = -1;
    int last;
    StringBuilder line = new StringBuilder();

    String[] modes = {"world", "mob", "obj"};

    for (; ; ) {
      /*
       * we have to do special processing with the obj files because they have
       * no end-of-record marker :(
       */
      if (mode != DB_BOOT_OBJ || nr < 0) {
        if (getLine(fl, line) == 0) {
          if (nr == -1) {
            log("SYSERR: %s file %s is empty!", modes[mode], filename);
          } else {
            log(
                "SYSERR: Format error in %s after %s #%d\n"
                    + "...expecting a new %s, but file ended!\n"
                    + "(maybe the file is not terminated with '$'?)",
                filename, modes[mode], nr, modes[mode]);
          }
          exit(1);
        }
      }
      if (at(line.toString(), 0) == '$') {
        return;
      }

      if (at(line.toString(), 0) == '#') {
        last = nr;
        Scanf.Result r = Scanf.sscanf(line.toString(), "#%d");
        if (r.count != 1) {
          log("SYSERR: Format error after %s #%d", modes[mode], last);
          exit(1);
        }
        nr = r.i(0);
        if (nr >= 99999) {
          return;
        } else {
          switch (mode) {
            case DB_BOOT_WLD:
              parseRoom(fl, nr);
              break;
            case DB_BOOT_MOB:
              parseMobile(fl, nr);
              break;
            case DB_BOOT_OBJ:
              line.setLength(0);
              line.append(strlcpyCopy(parseObject(fl, nr), READ_SIZE));
              break;
            default:
              break;
          }
        }
      } else {
        log(
            "SYSERR: Format error in %s file %s near %s #%d",
            modes[mode], filename, modes[mode], nr);
        log("SYSERR: ... offending line: '%s'", line);
        exit(1);
      }
    }
  }

  public static long asciiflagConv(String flag) {
    long flags = 0;
    boolean isNum = true;

    for (int p = 0; p < flag.length(); p++) {
      char c = flag.charAt(p);
      if (islower(c)) {
        flags |= 1 << (c - 'a');
      } else if (isupper(c)) {
        flags |= 1 << (26 + (c - 'A'));
      } /* int shift, exactly as in C (count masked to 5 bits) */

      if (!isdigit(c)) {
        isNum = false;
      }
    }

    if (isNum) {
      flags = atol(flag);
    }

    return flags;
  }

  /* load the rooms */
  public static void parseRoom(CFile fl, int virtualNr) {
    int[] t = new int[10];
    int i;
    StringBuilder line = new StringBuilder();
    String flags;
    String buf2;
    String buf;
    ExtraDescrData newDescr;

    /* This really had better fit or there are other problems. */
    buf2 = Printf.format("room #%d", virtualNr);

    if (virtualNr < game.zoneTable[game.parseRoomZone].bot) {
      log("SYSERR: Room #%d is below zone %d.", virtualNr, game.parseRoomZone);
      exit(1);
    }
    while (virtualNr > game.zoneTable[game.parseRoomZone].top) {
      if (++game.parseRoomZone > game.topOfZoneTable) {
        log("SYSERR: Room %d is outside of any zone.", virtualNr);
        exit(1);
      }
    }
    RoomData room = game.world[game.parseRoomRoomNr];
    room.setZone(game.parseRoomZone);
    room.setNumber(virtualNr);
    room.setName(freadString(fl, buf2));
    room.setDescription(freadString(fl, buf2));

    if (getLine(fl, line) == 0) {
      log("SYSERR: Expecting roomflags/sector type of room #%d but file ended!", virtualNr);
      exit(1);
    }

    Scanf.Result r = Scanf.sscanf(line.toString(), " %d %s %d ");
    if (r.count != 3) {
      log("SYSERR: Format error in roomflags/sector type of room #%d", virtualNr);
      exit(1);
    }
    t[0] = r.i(0);
    flags = r.s(1);
    t[2] = r.i(2);
    /* t[0] is the zone number; ignored with the zone-file system */

    room.setRoomFlags((int) asciiflagConv(flags));
    flags = Printf.format("object #%d", virtualNr); /* sic: the C code says "object" here */
    checkBitvectorNames(room.getRoomFlags(), roomBitsCount, flags, "room");

    room.setSectorType(SectorType.fromValue(t[2]));

    room.setFunc(null);
    room.setContents(null);
    room.setPeople(null);
    room.setLight(0); /* Zero light sources */

    for (i = 0; i < NUM_OF_DIRS; i++) {
      room.setDirOption(i, null);
    }

    room.setExDescription(null);

    buf = Printf.format("SYSERR: Format error in room #%d (expecting D/E/S)", virtualNr);

    for (; ; ) {
      if (getLine(fl, line) == 0) {
        log("%s", buf);
        exit(1);
      }
      switch (at(line.toString(), 0)) {
        case 'D':
          setupDir(fl, game.parseRoomRoomNr, atoi(line.substring(1)));
          break;
        case 'E':
          newDescr = new ExtraDescrData();
          newDescr.setKeyword(freadString(fl, buf2));
          newDescr.setDescription(freadString(fl, buf2));
          newDescr.setNext(room.getExDescription());
          room.setExDescription(newDescr);
          break;
        case 'S': /* end of room */
          game.topOfWorld = game.parseRoomRoomNr++;
          return;
        default:
          log("%s", buf);
          exit(1);
      }
    }
  }

  /* read direction data */
  public static void setupDir(CFile fl, int room, int dir) {
    int[] t = new int[5];
    StringBuilder line = new StringBuilder();
    String buf2;

    buf2 = Printf.format("room #%d, direction D%d", GET_ROOM_VNUM(room), dir);

    game.world[room].setDirOption(dir, new RoomDirectionData());
    game.world[room].getDirOption(dir).setGeneralDescription(freadString(fl, buf2));
    game.world[room].getDirOption(dir).setKeyword(freadString(fl, buf2));

    if (getLine(fl, line) == 0) {
      log("SYSERR: Format error, %s", buf2);
      exit(1);
    }
    Scanf.Result r = Scanf.sscanf(line.toString(), " %d %d %d ");
    if (r.count != 3) {
      log("SYSERR: Format error, %s", buf2);
      exit(1);
    }
    t[0] = r.i(0);
    t[1] = r.i(1);
    t[2] = r.i(2);
    if (t[0] == 1) {
      game.world[room].getDirOption(dir).flags(Flags.of(ExitFlag.ISDOOR));
    } else if (t[0] == 2) {
      game.world[room].getDirOption(dir).flags(Flags.of(ExitFlag.ISDOOR, ExitFlag.PICKPROOF));
    } else {
      game.world[room].getDirOption(dir).flags(Flags.none());
    }

    game.world[room].getDirOption(dir).setKey(t[1]);
    game.world[room].getDirOption(dir).setToRoom(t[2]);
  }

  /* make sure the start rooms exist & resolve their vnums to rnums */
  public static void checkStartRooms() {
    if ((game.rMortalStartRoom = realRoom(Config.mortalStartRoom)) == NOWHERE) {
      log("SYSERR:  Mortal start room does not exist.  Change in config.c.");
      exit(1);
    }
    if ((game.rImmortStartRoom = realRoom(Config.immortStartRoom)) == NOWHERE) {
      if (!game.miniMud) {
        log("SYSERR:  Warning: Immort start room does not exist.  Change in config.c.");
      }
      game.rImmortStartRoom = game.rMortalStartRoom;
    }
    if ((game.rFrozenStartRoom = realRoom(Config.frozenStartRoom)) == NOWHERE) {
      if (!game.miniMud) {
        log("SYSERR:  Warning: Frozen start room does not exist.  Change in config.c.");
      }
      game.rFrozenStartRoom = game.rMortalStartRoom;
    }
  }

  /* resolve all vnums into rnums in the world */
  public static void renumWorld() {
    int room;
    int door;

    for (room = 0; room <= game.topOfWorld; room++) {
      for (door = 0; door < NUM_OF_DIRS; door++) {
        if (game.world[room].getDirOption(door) != null) {
          if (game.world[room].getDirOption(door).getToRoom() != NOWHERE) {
            game.world[room]
                .getDirOption(door)
                .setToRoom(realRoom(game.world[room].getDirOption(door).getToRoom()));
          }
        }
      }
    }
  }

  /*
   * "resulve vnums into rnums in the zone reset tables"
   *
   * Or in English: Once all of the zone reset tables have been loaded, we
   * resolve the virtual numbers into real numbers all at once so we don't have
   * to do it repeatedly while the game is running.  This does make adding any
   * room, mobile, or object a little more difficult while the game is running.
   *
   * NOTE 1: Assumes NOWHERE == NOBODY == NOTHING.
   * NOTE 2: Assumes sizeof(room_rnum) >= (sizeof(mob_rnum) and sizeof(obj_rnum))
   */
  public static void renumZoneTable() {
    int cmdNo;
    int a;
    int b;
    int c;
    int olda;
    int oldb;
    int oldc;
    int zone;
    String buf;

    for (zone = 0; zone <= game.topOfZoneTable; zone++) {
      for (cmdNo = 0; game.zoneTable[zone].cmd[cmdNo].command != 'S'; cmdNo++) {
        ResetCom ZCMD = game.zoneTable[zone].cmd[cmdNo];
        a = b = c = 0;
        olda = ZCMD.arg1;
        oldb = ZCMD.arg2;
        oldc = ZCMD.arg3;
        switch (ZCMD.command) {
          case 'M':
            a = ZCMD.arg1 = realMobile(ZCMD.arg1);
            c = ZCMD.arg3 = realRoom(ZCMD.arg3);
            break;
          case 'O':
            a = ZCMD.arg1 = realObject(ZCMD.arg1);
            if (ZCMD.arg3 != NOWHERE) {
              c = ZCMD.arg3 = realRoom(ZCMD.arg3);
            }
            break;
          case 'G':
            a = ZCMD.arg1 = realObject(ZCMD.arg1);
            break;
          case 'E':
            a = ZCMD.arg1 = realObject(ZCMD.arg1);
            break;
          case 'P':
            a = ZCMD.arg1 = realObject(ZCMD.arg1);
            c = ZCMD.arg3 = realObject(ZCMD.arg3);
            break;
          case 'D':
            a = ZCMD.arg1 = realRoom(ZCMD.arg1);
            break;
          case 'R': /* rem obj from room */
            a = ZCMD.arg1 = realRoom(ZCMD.arg1);
            b = ZCMD.arg2 = realObject(ZCMD.arg2);
            break;
          default:
            break;
        }
        if (a == NOWHERE || b == NOWHERE || c == NOWHERE) {
          if (!game.miniMud) {
            buf =
                Printf.format(
                    "Invalid vnum %d, cmd disabled",
                    a == NOWHERE ? olda : b == NOWHERE ? oldb : oldc);
            logZoneError(zone, cmdNo, buf);
          }
          ZCMD.command = '*';
        }
      }
    }
  }

  public static void parseSimpleMob(CFile mobF, int i, int nr) {
    int j;
    int[] t = new int[10];
    StringBuilder line = new StringBuilder();
    CharData mp = game.mobProto[i];

    mp.getRealAbils().setStr(11);
    mp.getRealAbils().setIntel(11);
    mp.getRealAbils().setWis(11);
    mp.getRealAbils().setDex(11);
    mp.getRealAbils().setCon(11);
    mp.getRealAbils().setCha(11);

    if (getLine(mobF, line) == 0) {
      log("SYSERR: Format error in mob #%d, file ended after S flag!", nr);
      exit(1);
    }

    Scanf.Result r = Scanf.sscanf(line.toString(), " %d %d %d %dd%d+%d %dd%d+%d ");
    if (r.count != 9) {
      log(
          "SYSERR: Format error in mob #%d, first line after S flag\n"
              + "...expecting line of form '# # # #d#+# #d#+#'",
          nr);
      exit(1);
    }
    for (j = 0; j < 9; j++) {
      t[j] = r.i(j);
    }

    mp.setLevel(t[0]);
    mp.setHitroll(20 - t[1]);
    mp.setAc(10 * t[2]);

    /* max hit = 0 is a flag that H, M, V is xdy+z */
    mp.setMaxHit(0);
    mp.setHit(t[3]);
    mp.setMana(t[4]);
    mp.setMove(t[5]);

    mp.setMaxMana(10);
    mp.setMaxMove(50);

    mp.getMobSpecials().setDamnodice(t[6]);
    mp.getMobSpecials().setDamsizedice(t[7]);
    mp.setDamroll(t[8]);

    if (getLine(mobF, line) == 0) {
      log(
          "SYSERR: Format error in mob #%d, second line after S flag\n"
              + "...expecting line of form '# #', but file ended!",
          nr);
      exit(1);
    }

    r = Scanf.sscanf(line.toString(), " %d %d ");
    if (r.count != 2) {
      log(
          "SYSERR: Format error in mob #%d, second line after S flag\n"
              + "...expecting line of form '# #'",
          nr);
      exit(1);
    }
    t[0] = r.i(0);
    t[1] = r.i(1);

    mp.setGold(t[0]);
    mp.setExp(t[1]);

    if (getLine(mobF, line) == 0) {
      log(
          "SYSERR: Format error in last line of mob #%d\n"
              + "...expecting line of form '# # #', but file ended!",
          nr);
      exit(1);
    }

    r = Scanf.sscanf(line.toString(), " %d %d %d ");
    if (r.count != 3) {
      log(
          "SYSERR: Format error in last line of mob #%d\n" + "...expecting line of form '# # #'",
          nr);
      exit(1);
    }
    t[0] = r.i(0);
    t[1] = r.i(1);
    t[2] = r.i(2);

    mp.setPos(Position.fromValue(t[0]));
    mp.setDefaultPos(Position.fromValue(t[1]));
    mp.setSex(Sex.fromValue(t[2]));

    mp.setCharClass(CharClass.MAGIC_USER);
    mp.setWeight(200);
    mp.setHeight(198);

    /*
     * these are now save applies; base save numbers for MOBs are now from
     * the warrior save table.
     */
    for (j = 0; j < 5; j++) {
      mp.setSave(j, 0);
    }
  }

  /*
   * interpret_espec is the function that takes espec keywords and values
   * and assigns the correct value to the mob as appropriate.  Adding new
   * e-specs is absurdly easy -- just add a new CASE statement to this
   * function!  No other changes need to be made anywhere in the code.
   *
   * CASE : Requires a parameter through 'value'.
   * BOOL_CASE : Being specified at all is its value.
   */
  private static int RANGE(int low, int high, int numArg) {
    return MAX(low, MIN(high, numArg));
  }

  public static void interpretEspec(String keyword, String value, int i, int nr) {
    int numArg = 0;
    boolean matched = false;

    /*
     * If there isn't a colon, there is no value.  While Boolean options are
     * possible, we don't actually have any.  Feel free to make some.
     */
    if (value != null) {
      numArg = atoi(value);
    }

    /* CASE(test): if (value && !matched && !str_cmp(keyword, test) && (matched = TRUE)) */
    if (value != null && !matched && strCmp(keyword, "BareHandAttack") == 0 && (matched = true)) {
      numArg = RANGE(0, 99, numArg);
      game.mobProto[i].getMobSpecials().setAttackType(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Str") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setStr(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "StrAdd") == 0 && (matched = true)) {
      numArg = RANGE(0, 100, numArg);
      game.mobProto[i].getRealAbils().setStrAdd(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Int") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setIntel(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Wis") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setWis(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Dex") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setDex(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Con") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setCon(numArg);
    }

    if (value != null && !matched && strCmp(keyword, "Cha") == 0 && (matched = true)) {
      numArg = RANGE(3, 25, numArg);
      game.mobProto[i].getRealAbils().setCha(numArg);
    }

    if (!matched) {
      log("SYSERR: Warning: unrecognized espec keyword %s in mob #%d", keyword, nr);
    }
  }

  public static void parseEspec(String buf, int i, int nr) {
    String ptr = null;
    int colon = buf.indexOf(':');

    if (colon >= 0) {
      ptr = buf.substring(colon + 1);
      buf = buf.substring(0, colon);
      int k = 0;
      while (k < ptr.length() && isspace(ptr.charAt(k))) {
        k++;
      }
      ptr = ptr.substring(k);
    }
    interpretEspec(buf, ptr, i, nr);
  }

  public static void parseEnhancedMob(CFile mobF, int i, int nr) {
    StringBuilder line = new StringBuilder();

    parseSimpleMob(mobF, i, nr);

    while (getLine(mobF, line) != 0) {
      if (line.toString().equals("E")) /* end of the enhanced section */ {
        return;
      } else if (at(line.toString(), 0) == '#') {
        /* we've hit the next mob, maybe? */
        log("SYSERR: Unterminated E section in mob #%d", nr);
        exit(1);
      } else {
        parseEspec(line.toString(), i, nr);
      }
    }

    log("SYSERR: Unexpected end of file reached after mob #%d", nr);
    exit(1);
  }

  public static void parseMobile(CFile mobF, int nr) {
    int i = game.parseMobileI;
    int j;
    StringBuilder line = new StringBuilder();
    String tmpptr;
    char letter;
    String f1;
    String f2;
    String buf2;
    int[] t = new int[10];
    CharData mp = game.mobProto[i];

    game.mobIndex[i].setVnum(nr);
    game.mobIndex[i].setNumber(0);
    game.mobIndex[i].setFunc(null);

    clearChar(mp);

    /*
     * Mobiles should NEVER use anything in the 'player_specials' structure.
     * The only reason we have every mob in the game share this copy of the
     * structure is to save newbie coders from themselves. -gg 2/25/98
     */
    mp.setPlayerSpecials(game.dummyMob);
    buf2 = Printf.format("mob vnum %d", nr);

    /***** String data *****/
    mp.setPcName(freadString(mobF, buf2));
    tmpptr = freadString(mobF, buf2);
    mp.getPlayer().setShortDescr(tmpptr);
    if (tmpptr != null && !tmpptr.isEmpty()) {
      if (strCmp(Handler.fname(tmpptr), "a") == 0
          || strCmp(Handler.fname(tmpptr), "an") == 0
          || strCmp(Handler.fname(tmpptr), "the") == 0) {
        mp.getPlayer().setShortDescr(LOWER(tmpptr.charAt(0)) + tmpptr.substring(1));
      }
    }
    mp.getPlayer().setLongDescr(freadString(mobF, buf2));
    mp.getPlayer().setDescription(freadString(mobF, buf2));
    mp.setTitle(null);

    /* *** Numeric data *** */
    if (getLine(mobF, line) == 0) {
      log(
          "SYSERR: Format error after string section of mob #%d\n"
              + "...expecting line of form '# # # {S | E}', but file ended!",
          nr);
      exit(1);
    }

    Scanf.Result r = Scanf.sscanf(line.toString(), "%s %s %d %c");
    if (r.count != 4) {
      log(
          "SYSERR: Format error after string section of mob #%d\n"
              + "...expecting line of form '# # # {S | E}'",
          nr);
      exit(1);
    }
    f1 = r.s(0);
    f2 = r.s(1);
    t[2] = r.i(2);
    letter = r.c(3);

    mp.mobFlags(Flags.fromBits(asciiflagConv(f1)));
    mp.setMobFlag(MobFlag.ISNPC);
    if (mp.isMobFlagged(MobFlag.NOTDEADYET)) {
      /* Rather bad to load mobiles with this bit already set. */
      log("SYSERR: Mob #%d has reserved bit MOB_NOTDEADYET set.", nr);
      mp.removeMobFlag(MobFlag.NOTDEADYET);
    }
    checkBitvectorNames(mp.mobFlags().bits(), actionBitsCount, buf2, "mobile");

    mp.affectFlags(Flags.fromBits(asciiflagConv(f2)));
    checkBitvectorNames(mp.affectFlags().bits(), affectedBitsCount, buf2, "mobile affect");

    mp.setAlignment(t[2]);

    /* AGGR_TO_ALIGN is ignored if the mob is AGGRESSIVE. */
    if (mp.isMobFlagged(MobFlag.AGGRESSIVE)
        && mp.isMobFlagged(MobFlag.AGGR_GOOD, MobFlag.AGGR_EVIL, MobFlag.AGGR_NEUTRAL)) {
      log("SYSERR: Mob #%d both Aggressive and Aggressive_to_Alignment.", nr);
    }

    switch (UPPER(letter)) {
      case 'S': /* Simple monsters */
        parseSimpleMob(mobF, i, nr);
        break;
      case 'E': /* Circle3 Enhanced monsters */
        parseEnhancedMob(mobF, i, nr);
        break;
      /* add new mob types here.. */
      default:
        log("SYSERR: Unsupported mob type '%c' in mob #%d", letter, nr);
        exit(1);
    }

    mp.setAffAbils(copyAbils(mp.getRealAbils()));

    for (j = 0; j < NUM_WEARS; j++) {
      mp.setEq(j, null);
    }

    mp.setMobRnum(i);
    mp.setDesc(null);

    game.topOfMobt = i++;
    game.parseMobileI = i;
  }

  /* struct assignment: mob_proto[i].aff_abils = mob_proto[i].real_abils; */
  public static CharAbilityData copyAbils(CharAbilityData s) {
    CharAbilityData d = new CharAbilityData();
    d.setStr(s.getStr());
    d.setStrAdd(s.getStrAdd());
    d.setIntel(s.getIntel());
    d.setWis(s.getWis());
    d.setDex(s.getDex());
    d.setCon(s.getCon());
    d.setCha(s.getCha());
    return d;
  }

  /* read all objects from obj file; generate index and prototypes */
  public static String parseObject(CFile objF, int nr) {
    int i = game.parseObjectI;
    StringBuilder line = new StringBuilder(game.parseObjectLine);
    int[] t = new int[10];
    int j;
    int retval;
    String tmpptr;
    String f1;
    String f2;
    String buf2;
    ExtraDescrData newDescr;
    ObjData op = game.objProto[i];

    game.objIndex[i].setVnum(nr);
    game.objIndex[i].setNumber(0);
    game.objIndex[i].setFunc(null);

    clearObject(op);
    op.setRnum(i);

    buf2 = Printf.format("object #%d", nr);

    /* *** string data *** */
    op.setName(freadString(objF, buf2));
    if (op.getName() == null) {
      log("SYSERR: Null obj name or format error at or near %s", buf2);
      exit(1);
    }
    tmpptr = freadString(objF, buf2);
    op.setShortDescription(tmpptr);
    if (tmpptr != null && !tmpptr.isEmpty()) {
      if (strCmp(Handler.fname(tmpptr), "a") == 0
          || strCmp(Handler.fname(tmpptr), "an") == 0
          || strCmp(Handler.fname(tmpptr), "the") == 0) {
        op.setShortDescription(LOWER(tmpptr.charAt(0)) + tmpptr.substring(1));
      }
    }

    tmpptr = freadString(objF, buf2);
    op.setDescription(tmpptr);
    if (tmpptr != null && !tmpptr.isEmpty()) {
      op.setDescription(CAP(tmpptr));
    }
    op.setActionDescription(freadString(objF, buf2));

    /* *** numeric data *** */
    if (getLine(objF, line) == 0) {
      log("SYSERR: Expecting first numeric line of %s, but file ended!", buf2);
      exit(1);
    }
    Scanf.Result r = Scanf.sscanf(line.toString(), " %d %s %s");
    if ((retval = r.count) != 3) {
      log(
          "SYSERR: Format error in first numeric line (expecting 3 args, got %d), %s",
          retval, buf2);
      exit(1);
    }
    t[0] = r.i(0);
    f1 = r.s(1);
    f2 = r.s(2);

    /* Object flags checked in check_object(). */
    op.setType(ItemType.fromValue(t[0]));
    op.extraFlags(Flags.fromBits((int) asciiflagConv(f1)));
    op.wearFlags(Flags.fromBits((int) asciiflagConv(f2)));

    if (getLine(objF, line) == 0) {
      log("SYSERR: Expecting second numeric line of %s, but file ended!", buf2);
      exit(1);
    }
    r = Scanf.sscanf(line.toString(), "%d %d %d %d");
    if ((retval = r.count) != 4) {
      log(
          "SYSERR: Format error in second numeric line (expecting 4 args, got %d), %s",
          retval, buf2);
      exit(1);
    }
    op.setVal(0, r.i(0));
    op.setVal(1, r.i(1));
    op.setVal(2, r.i(2));
    op.setVal(3, r.i(3));

    if (getLine(objF, line) == 0) {
      log("SYSERR: Expecting third numeric line of %s, but file ended!", buf2);
      exit(1);
    }
    r = Scanf.sscanf(line.toString(), "%d %d %d");
    if ((retval = r.count) != 3) {
      log(
          "SYSERR: Format error in third numeric line (expecting 3 args, got %d), %s",
          retval, buf2);
      exit(1);
    }
    op.setWeight(r.i(0));
    op.setCost(r.i(1));
    op.setRent(r.i(2));

    /* check to make sure that weight of containers exceeds curr. quantity */
    if (op.getType() == ItemType.DRINKCON || op.getType() == ItemType.FOUNTAIN) {
      if (op.getWeight() < op.getVal(1)) {
        op.setWeight(op.getVal(1) + 5);
      }
    }

    /* *** extra descriptions and affect fields *** */

    for (j = 0; j < MAX_OBJ_AFFECT; j++) {
      op.getAffected(j).setLocation(ApplyType.NONE);
      op.getAffected(j).setModifier(0);
    }

    buf2 =
        buf2 + ", after numeric constants\n" + "...expecting 'E', 'A', '$', or next object number";
    j = 0;

    for (; ; ) {
      if (getLine(objF, line) == 0) {
        log("SYSERR: Format error in %s", buf2);
        exit(1);
      }
      switch (at(line.toString(), 0)) {
        case 'E':
          newDescr = new ExtraDescrData();
          newDescr.setKeyword(freadString(objF, buf2));
          newDescr.setDescription(freadString(objF, buf2));
          newDescr.setNext(op.getExDescription());
          op.setExDescription(newDescr);
          break;
        case 'A':
          if (j >= MAX_OBJ_AFFECT) {
            log("SYSERR: Too many A fields (%d max), %s", MAX_OBJ_AFFECT, buf2);
            exit(1);
          }
          if (getLine(objF, line) == 0) {
            log(
                "SYSERR: Format error in 'A' field, %s\n"
                    + "...expecting 2 numeric constants but file ended!",
                buf2);
            exit(1);
          }

          r = Scanf.sscanf(line.toString(), " %d %d ");
          if ((retval = r.count) != 2) {
            log(
                "SYSERR: Format error in 'A' field, %s\n"
                    + "...expecting 2 numeric arguments, got %d\n"
                    + "...offending line: '%s'",
                buf2, retval, line);
            exit(1);
          }
          op.getAffected(j).setLocation(ApplyType.fromValue(r.i(0)));
          op.getAffected(j).setModifier(r.i(1));
          j++;
          break;
        case '$':
        case '#':
          checkObject(op);
          game.topOfObjt = i++;
          game.parseObjectI = i;
          game.parseObjectLine = line.toString();
          return line.toString();
        default:
          log("SYSERR: Format error in (%c): %s", at(line.toString(), 0), buf2);
          exit(1);
      }
    }
  }

  /* load the zone table and command tables */
  public static void loadZones(CFile fl, String zonename) {
    int zone = game.loadZonesZone;
    int cmdNo;
    int numOfCmds = 0;
    int lineNum = 0;
    int tmp;
    boolean error;
    StringBuilder buf = new StringBuilder();
    String ptr;
    String zname;
    ZoneData Z = game.zoneTable[zone];

    zname = strlcpyCopy(zonename, READ_SIZE);

    /* Skip first 3 lines lest we mistake the zone name for a command. */
    for (tmp = 0; tmp < 3; tmp++) {
      getLine(fl, buf);
    }

    /*  More accurate count. Previous was always 4 or 5 too high. -gg 2001/1/17
     *  Note that if a new zone command is added to reset_zone(), this string
     *  will need to be updated to suit. - ae.
     */
    while (getLine(fl, buf) != 0) {
      if ((strchrIn("MOPGERD", at(buf.toString(), 0)) && at(buf.toString(), 1) == ' ')
          || (at(buf.toString(), 0) == 'S' && at(buf.toString(), 1) == 0)) {
        numOfCmds++;
      }
    }

    fl.rewind();

    if (numOfCmds == 0) {
      log("SYSERR: %s is empty!", zname);
      exit(1);
    } else {
      Z.cmd = new ResetCom[numOfCmds];
      for (int k = 0; k < numOfCmds; k++) {
        Z.cmd[k] = new ResetCom();
      }
    }

    lineNum += getLine(fl, buf);

    Scanf.Result r = Scanf.sscanf(buf.toString(), "#%hd");
    if (r.count != 1) {
      log("SYSERR: Format error in %s, line %d", zname, lineNum);
      exit(1);
    }
    Z.number = r.i(0);

    lineNum += getLine(fl, buf);
    String nm = buf.toString();
    int tilde = nm.indexOf('~');
    if (tilde >= 0) /* take off the '~' if it's there */ {
      nm = nm.substring(0, tilde);
    }
    Z.name = nm;

    lineNum += getLine(fl, buf);
    r = Scanf.sscanf(buf.toString(), " %hd %hd %d %d ");
    if (r.count != 4) {
      log("SYSERR: Format error in numeric constant line of %s", zname);
      exit(1);
    }
    Z.bot = r.i(0);
    Z.top = r.i(1);
    Z.lifespan = r.i(2);
    Z.resetMode = r.i(3);
    if (Z.bot > Z.top) {
      log("SYSERR: Zone %d bottom (%d) > top (%d).", Z.number, Z.bot, Z.top);
      exit(1);
    }

    cmdNo = 0;

    for (; ; ) {
      if ((tmp = getLine(fl, buf)) == 0) {
        log("SYSERR: Format error in %s - premature end of file", zname);
        exit(1);
      }
      lineNum += tmp;
      ptr = skipSpaces(buf.toString());
      ResetCom ZCMD = Z.cmd[cmdNo];

      if ((ZCMD.command = at(ptr, 0)) == '*') {
        continue;
      }

      ptr = ptr.isEmpty() ? ptr : ptr.substring(1);

      if (ZCMD.command == 'S' || ZCMD.command == '$') {
        ZCMD.command = 'S';
        break;
      }
      error = false;
      tmp = 0;
      if (!strchrIn("MOEPD", ZCMD.command) || ZCMD.command == 0 && false) {
        /* a 3-arg command */
        r = Scanf.sscanf(ptr, " %d %d %d ");
        if (r.v.size() > 0) {
          tmp = r.i(0);
        }
        if (r.v.size() > 1) {
          ZCMD.arg1 = r.i(1);
        }
        if (r.v.size() > 2) {
          ZCMD.arg2 = r.i(2);
        }
        if (r.count != 3) {
          error = true;
        }
      } else {
        r = Scanf.sscanf(ptr, " %d %d %d %d ");
        if (r.v.size() > 0) {
          tmp = r.i(0);
        }
        if (r.v.size() > 1) {
          ZCMD.arg1 = r.i(1);
        }
        if (r.v.size() > 2) {
          ZCMD.arg2 = r.i(2);
        }
        if (r.v.size() > 3) {
          ZCMD.arg3 = r.i(3);
        }
        if (r.count != 4) {
          error = true;
        }
      }

      ZCMD.ifFlag = tmp != 0;

      if (error) {
        log("SYSERR: Format error in %s, line %d: '%s'", zname, lineNum, buf);
        exit(1);
      }
      ZCMD.line = lineNum;
      cmdNo++;
    }

    if (numOfCmds != cmdNo + 1) {
      log(
          "SYSERR: Zone command count mismatch for %s. Estimated: %d, Actual: %d",
          zname, numOfCmds, cmdNo + 1);
      exit(1);
    }

    game.topOfZoneTable = zone++;
    game.loadZonesZone = zone;
  }

  public static void getOneLine(CFile fl, StringBuilder buf) {
    String s = fl.fgets(READ_SIZE);
    if (s == null) {
      log("SYSERR: error reading help file: not terminated with $?");
      exit(1);
    }

    buf.setLength(0);
    buf.append(s, 0, s.length() - 1); /* take off the trailing \n */
  }

  public static void freeHelp() {
    if (game.helpTable == null) {
      return;
    }

    game.helpTable = null;
    game.topOfHelpt = 0;
  }

  public static void loadHelp(CFile fl) {
    final int ENTRY_SIZE = 32384; /* char entry[32384] */
    StringBuilder key = new StringBuilder();
    StringBuilder nextKey = new StringBuilder();
    StringBuilder line = new StringBuilder();
    StringBuilder entry = new StringBuilder();
    int entrylen;
    String scan;

    /* get the first keyword line */
    getOneLine(fl, key);
    while (at(key.toString(), 0) != '$') {
      key.append("\r\n");
      entry.setLength(0);
      entry.append(strlcpyCopy(key.toString(), ENTRY_SIZE));
      entrylen = key.length();

      /* read in the corresponding help entry */
      getOneLine(fl, line);
      while (at(line.toString(), 0) != '#' && entrylen < ENTRY_SIZE - 1) {
        int room =
            ENTRY_SIZE
                - entry.length(); /* strlcpy(entry + entrylen, line, sizeof(entry) - entrylen) */
        entry.append(strlcpyCopy(line.toString(), Math.max(room, 0)));
        entrylen += line.length();

        if (entrylen + 2 < ENTRY_SIZE - 1) {
          entry.append("\r\n");
          entrylen += 2;
        }
        getOneLine(fl, line);
      }

      if (entrylen >= ENTRY_SIZE - 1) {
        int keysize;
        String truncmsg = "\r\n*TRUNCATED*\r\n";

        String cut =
            entry.length() > ENTRY_SIZE - truncmsg.length() - 1
                ? entry.substring(0, ENTRY_SIZE - truncmsg.length() - 1)
                : entry.toString();
        entry.setLength(0);
        entry.append(cut).append(truncmsg);

        keysize = key.length() - 2;
        log("SYSERR: Help entry exceeded buffer space: %.*s", keysize, key);

        /* If we ran out of buffer space, eat the rest of the entry. */
        while (at(line.toString(), 0) != '#') {
          getOneLine(fl, line);
        }
      }

      /* now, add the entry to the index with each keyword on the keyword line */
      int duplicate = 0;
      String elEntry = entry.toString();
      scan = oneWord(key.toString(), nextKey);
      while (nextKey.length() != 0) {
        HelpIndexElement el = new HelpIndexElement();
        el.duplicate = duplicate;
        el.entry = elEntry;
        el.keyword = nextKey.toString();
        game.helpTable[game.topOfHelpt++] = el;
        duplicate++;
        scan = oneWord(scan, nextKey);
      }

      /* get next keyword line (or $) */
      getOneLine(fl, key);
    }
  }

  public static int hsort(HelpIndexElement a1, HelpIndexElement b1) {
    return strCmp(a1.keyword, b1.keyword);
  }

  /* clear some of the the working variables of a char */
  public static void resetChar(CharData ch) {
    int i;

    for (i = 0; i < NUM_WEARS; i++) {
      ch.setEq(i, null);
    }

    ch.setFollowers(null);
    ch.setMaster(null);
    ch.setInRoom(NOWHERE);
    ch.setCarrying(null);
    ch.setNext(null);
    ch.setNextFighting(null);
    ch.setNextInRoom(null);
    ch.setFighting(null);
    ch.setPos(Position.STANDING);
    ch.setDefaultPos(Position.STANDING);
    ch.setCarryWeight(0);
    ch.setCarryItems(0);

    if (ch.getHit() <= 0) {
      ch.setHit(1);
    }
    if (ch.getMove() <= 0) {
      ch.setMove(1);
    }
    if (ch.getMana() <= 0) {
      ch.setMana(1);
    }

    ch.setLastTell(NOBODY);
  }

  /* memset(x, 0, sizeof(*x)): copy every field from a freshly constructed instance */
  private static void memset0(Object dst, Object fresh) {
    try {
      for (java.lang.reflect.Field f : dst.getClass().getDeclaredFields()) {
        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
          continue;
        }
        f.setAccessible(true);
        f.set(dst, f.get(fresh));
      }
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }

  /* clear ALL the working variables of a char; do NOT free any space alloc'ed */
  public static void clearChar(CharData ch) {
    memset0(ch, new CharData());

    ch.setInRoom(NOWHERE);
    ch.setPfilepos(-1);
    ch.setMobRnum(NOBODY); /* GET_MOB_RNUM(ch) = NOBODY */
    ch.setWasIn(NOWHERE);
    ch.setPos(Position.STANDING);
    ch.setDefaultPos(Position.STANDING);

    ch.setAc(100); /* Basic Armor */
    if (ch.getMaxMana() < 100) {
      ch.setMaxMana(100);
    }
  }

  public static void clearObject(ObjData obj) {
    memset0(obj, new ObjData());

    obj.setRnum(NOTHING);
    obj.setInRoom(NOWHERE);
    obj.setWornOn(NOWHERE);
  }

  /* returns the real number of the room with given virtual number */
  public static int realRoom(int vnum) {
    int bot;
    int top;
    int mid;

    bot = 0;
    top = game.topOfWorld;

    /* perform binary search on world-table */
    for (; ; ) {
      mid = (bot + top) / 2;

      if (game.world[mid].getNumber() == vnum) {
        return mid;
      }
      if (bot >= top) {
        return NOWHERE;
      }
      if (game.world[mid].getNumber() > vnum) {
        top = mid - 1;
      } else {
        bot = mid + 1;
      }
    }
  }

  /* returns the real number of the monster with given virtual number */
  public static int realMobile(int vnum) {
    int bot;
    int top;
    int mid;

    bot = 0;
    top = game.topOfMobt;

    /* perform binary search on mob-table */
    for (; ; ) {
      mid = (bot + top) / 2;

      if (game.mobIndex[mid].getVnum() == vnum) {
        return mid;
      }
      if (bot >= top) {
        return NOBODY;
      }
      if (game.mobIndex[mid].getVnum() > vnum) {
        top = mid - 1;
      } else {
        bot = mid + 1;
      }
    }
  }

  /* returns the real number of the object with given virtual number */
  public static int realObject(int vnum) {
    int bot;
    int top;
    int mid;

    bot = 0;
    top = game.topOfObjt;

    /* perform binary search on obj-table */
    for (; ; ) {
      mid = (bot + top) / 2;

      if (game.objIndex[mid].getVnum() == vnum) {
        return mid;
      }
      if (bot >= top) {
        return NOTHING;
      }
      if (game.objIndex[mid].getVnum() > vnum) {
        top = mid - 1;
      } else {
        bot = mid + 1;
      }
    }
  }

  /* returns the real number of the zone with given virtual number */
  public static int realZone(int vnum) {
    int bot;
    int top;
    int mid;

    bot = 0;
    top = game.topOfZoneTable;

    /* perform binary search on zone-table */
    for (; ; ) {
      mid = (bot + top) / 2;

      if (game.zoneTable[mid].number == vnum) {
        return mid;
      }
      if (bot >= top) {
        return NOWHERE;
      }
      if (game.zoneTable[mid].number > vnum) {
        top = mid - 1;
      } else {
        bot = mid + 1;
      }
    }
  }

  public static void logZoneError(int zone, int cmdNo, String message) {
    ResetCom ZCMD = game.zoneTable[zone].cmd[cmdNo];
    mudlog(NRM, LVL_GOD, true, "SYSERR: zone file: %s", message);
    mudlog(
        NRM,
        LVL_GOD,
        true,
        "SYSERR: ...offending cmd: '%c' cmd in zone #%d, line %d",
        ZCMD.command,
        game.zoneTable[zone].number,
        ZCMD.line);
  }

  /*
   * Extend later to include more checks.
   *
   * TODO: Add checks for unknown bitvectors.
   */
  public static int checkObject(ObjData obj) {
    String objname;
    boolean error = false;

    if (obj.getWeight() < 0 && (error = true)) {
      log(
          "SYSERR: Object #%d (%s) has negative weight (%d).",
          obj.getVnum(), obj.getShortDescription(), obj.getWeight());
    }

    if (obj.getRent() < 0 && (error = true)) {
      log(
          "SYSERR: Object #%d (%s) has negative cost/day (%d).",
          obj.getVnum(), obj.getShortDescription(), obj.getRent());
    }

    objname = Printf.format("Object #%d (%s)", obj.getVnum(), obj.getShortDescription());
    error |= checkBitvectorNames(obj.wearFlags().bits(), wearBitsCount, objname, "object wear");
    error |= checkBitvectorNames(obj.extraFlags().bits(), extraBitsCount, objname, "object extra");
    error |=
        checkBitvectorNames(obj.affectFlags().bits(), affectedBitsCount, objname, "object affect");

    switch (obj.getType()) {
      case DRINKCON:
        {
          int space = obj.getName().lastIndexOf(' ');
          String onealias =
              strlcpyCopy(
                  space >= 0 ? obj.getName().substring(space + 1) : obj.getName(),
                  MAX_INPUT_LENGTH);

          if (searchBlock(onealias, Liquid.KEYWORDS, true) < 0 && (error = true)) {
            log(
                "SYSERR: Object #%d (%s) doesn't have drink type as last alias. (%s)",
                obj.getVnum(), obj.getShortDescription(), obj.getName());
          }
        }
      /* Fall through. */
      case FOUNTAIN:
        if (obj.getVal(1) > obj.getVal(0) && (error = true)) {
          log(
              "SYSERR: Object #%d (%s) contains (%d) more than maximum (%d).",
              obj.getVnum(), obj.getShortDescription(), obj.getVal(1), obj.getVal(0));
        }
        break;
      case SCROLL:
      case POTION:
        error |= checkObjectLevel(obj, 0) != 0;
        error |= checkObjectSpellNumber(obj, 1);
        error |= checkObjectSpellNumber(obj, 2);
        error |= checkObjectSpellNumber(obj, 3);
        break;
      case WAND:
      case STAFF:
        error |= checkObjectLevel(obj, 0) != 0;
        error |= checkObjectSpellNumber(obj, 3);
        if (obj.getVal(2) > obj.getVal(1) && (error = true)) {
          log(
              "SYSERR: Object #%d (%s) has more charges (%d) than maximum (%d).",
              obj.getVnum(), obj.getShortDescription(), obj.getVal(2), obj.getVal(1));
        }
        break;
      default:
        break;
    }

    return error ? 1 : 0;
  }

  public static boolean checkObjectSpellNumber(ObjData obj, int val) {
    boolean error = false;
    String spellname;

    if (obj.getVal(val) == -1) /* i.e.: no spell */ {
      return false;
    }

    /*
     * Check for negative spells, spells beyond the top define, and any
     * spell which is actually a skill.
     */
    if (obj.getVal(val) < 0) {
      error = true;
    }
    if (obj.getVal(val) > Spells.TOP_SPELL_DEFINE) {
      error = true;
    }
    if (obj.getVal(val) > Spells.MAX_SPELLS && obj.getVal(val) <= MAX_SKILLS) {
      error = true;
    }
    if (error) {
      log(
          "SYSERR: Object #%d (%s) has out of range spell #%d.",
          obj.getVnum(), obj.getShortDescription(), obj.getVal(val));
    }

    if (game.scheck) /* Spell names don't exist in syntax check mode. */ {
      return error;
    }

    /* Now check for unnamed spells. */
    spellname = SpellParser.skillName(obj.getVal(val));

    if ((spellname == SpellParser.unusedSpellname || strCmp("UNDEFINED", spellname) == 0)
        && (error = true)) {
      log(
          "SYSERR: Object #%d (%s) uses '%s' spell #%d.",
          obj.getVnum(), obj.getShortDescription(), spellname, obj.getVal(val));
    }

    return error;
  }

  public static int checkObjectLevel(ObjData obj, int val) {
    boolean error = false;

    if ((obj.getVal(val) < 0 || obj.getVal(val) > LVL_IMPL) && (error = true)) {
      log(
          "SYSERR: Object #%d (%s) has out of range level #%d.",
          obj.getVnum(), obj.getShortDescription(), obj.getVal(val));
    }

    return error ? 1 : 0;
  }

  public static boolean checkBitvectorNames(
      long bits, int namecount, String whatami, String whatbits) {
    int flagnum;
    boolean error = false;

    /* See if any bits are set above the ones we know about. */
    if (Long.compareUnsigned(bits, (~0L >>> (64 - namecount))) <= 0) {
      return false;
    }

    for (flagnum = namecount; flagnum < 64; flagnum++) {
      if (((1 << flagnum) & bits) != 0) {
        /* int shift, as in C */
        log(
            "SYSERR: %s has unknown %s flag, bit %d (0 through %d known).",
            whatami, whatbits, flagnum, namecount - 1);
        error = true;
      }
    }

    return error;
  }

  /*
   * read a string (terminated by '~') from the file; returns null for an empty string.
   */
  public static String freadString(CFile fl, String error) {
    StringBuilder buf = new StringBuilder();
    String tmp;
    boolean done = false;
    int length = 0;
    int templength;

    do {
      if ((tmp = fl.fgets(512)) == null) {
        log("SYSERR: fread_string: format error at or near %s", error);
        exit(1);
      }
      /* If there is a '~', end the string; else put an "\r\n" over the '\n'. */
      int point = tmp.indexOf('~');
      if (point >= 0) {
        tmp = tmp.substring(0, point);
        done = true;
      } else {
        tmp = tmp.substring(0, tmp.length() - 1) + "\r\n";
      }

      templength = tmp.length();

      if (length + templength >= MAX_STRING_LENGTH) {
        log("SYSERR: fread_string: string too large (db.c)");
        log("%s", error);
        exit(1);
      } else {
        buf.append(tmp);
        length += templength;
      }
    } while (!done);

    /* allocate space for the new string and copy it */
    return buf.length() != 0 ? buf.toString() : null;
  }

  public static int fileToStringAlloc(String name, StrRef buf) {
    int temppage;
    StringBuilder temp = new StringBuilder();
    DescriptorData inUse;

    for (inUse = game.descriptorList; inUse != null; inUse = inUse.getNext()) {
      if (inUse.getShowstrVector() != null && inUse.getShowstrVector()[0] == buf.get()) {
        return -1;
      }
    }

    /* Lets not free() what used to be there unless we succeeded. */
    if (fileToString(name, temp) < 0) {
      return -1;
    }

    for (inUse = game.descriptorList; inUse != null; inUse = inUse.getNext()) {
      if (inUse.getShowstrCount() == 0 || inUse.getShowstrVector()[0] != buf.get()) {
        continue;
      }

      /* Let's be nice and leave them at the page they were on. */
      temppage = inUse.getShowstrPage();
      inUse.setShowstrHead(inUse.getShowstrVector()[0]);
      Modify.paginateString(inUse.getShowstrHead(), inUse);
      inUse.setShowstrPage(temppage);
    }

    buf.set(temp.toString());
    return 0;
  }

  /* read contents of a text file, and place in buf */
  public static int fileToString(String name, StringBuilder buf) {
    CFile fl;
    String tmp;
    int len;

    buf.setLength(0);

    if ((fl = CFile.fopen(name, "r")) == null) {
      log("SYSERR: reading %s: %s", name, CFile.strerrorLast);
      return -1;
    }

    for (; ; ) {
      if ((tmp = fl.fgets(READ_SIZE)) == null) /* EOF check */ {
        break;
      }
      if ((len = tmp.length()) > 0) {
        tmp = tmp.substring(0, len - 1);
      } /* take off the trailing \n */
      tmp = tmp + "\r\n";

      if (buf.length() + tmp.length() + 1 > MAX_STRING_LENGTH) {
        log("SYSERR: %s: string too big (%d max)", name, MAX_STRING_LENGTH);
        buf.setLength(0);
        fl.fclose();
        return -1;
      }
      buf.append(tmp);
    }

    fl.fclose();

    return 0;
  }

  /*************************************************************************
   *  procedures for resetting, both play-time and boot-time    *
   *************************************************************************/

  public static int vnumMobile(String searchname, CharData ch) {
    int nr;
    int found = 0;

    for (nr = 0; nr <= game.topOfMobt; nr++) {
      if (Handler.isname(searchname, game.mobProto[nr].getPcName()) != 0) {
        Comm.sendToChar(
            ch,
            "%3d. [%5d] %s\r\n",
            ++found,
            game.mobIndex[nr].getVnum(),
            game.mobProto[nr].getPlayer().getShortDescr());
      }
    }

    return found;
  }

  public static int vnumObject(String searchname, CharData ch) {
    int nr;
    int found = 0;

    for (nr = 0; nr <= game.topOfObjt; nr++) {
      if (Handler.isname(searchname, game.objProto[nr].getName()) != 0) {
        Comm.sendToChar(
            ch,
            "%3d. [%5d] %s\r\n",
            ++found,
            game.objIndex[nr].getVnum(),
            game.objProto[nr].getShortDescription());
      }
    }

    return found;
  }

  /* create a character, and add it to the char list */
  public static CharData createChar() {
    CharData ch = new CharData();
    clearChar(ch);
    ch.setNext(game.characterList);
    game.characterList = ch;

    return ch;
  }

  /* struct assignment *dst = *src for CharData (shallow, like C) */
  private static void structAssign(Object dst, Object src) {
    try {
      for (java.lang.reflect.Field f : dst.getClass().getDeclaredFields()) {
        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
          continue;
        }
        f.setAccessible(true);
        f.set(dst, f.get(src));
      }
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }

  /* create a new mobile from a prototype */
  public static CharData readMobile(int nr, int type) {
    /* and mob_rnum */
    int i;
    CharData mob;

    if (type == VIRTUAL) {
      if ((i = realMobile(nr)) == NOBODY) {
        log("WARNING: Mobile vnum %d does not exist in database.", nr);
        return null;
      }
    } else {
      i = nr;
    }

    mob = new CharData();
    clearChar(mob);
    /*
     * *mob = mob_proto[i]: C copies the whole struct, so nested structs
     * (player, points, abilities, specials) are copied by value.
     */
    copyChar(mob, game.mobProto[i]);
    mob.setNext(game.characterList);
    game.characterList = mob;

    if (mob.getMaxHit() == 0) {
      mob.setMaxHit(dice(mob.getHit(), mob.getMana()) + mob.getMove());
    } else {
      mob.setMaxHit(randNumber(mob.getHit(), mob.getMana()));
    }

    mob.setHit(mob.getMaxHit());
    mob.setMana(mob.getMaxMana());
    mob.setMove(mob.getMaxMove());

    mob.getPlayer().getTime().setBirth(time(0));
    mob.getPlayer().getTime().setPlayed(0);
    mob.getPlayer().getTime().setLogon(time(0));

    game.mobIndex[i].setNumber(game.mobIndex[i].getNumber() + 1);

    return mob;
  }

  /* *dst = *src for a char_data: nested structs are value-copied, pointers shared */
  private static void copyChar(CharData dst, CharData src) {
    structAssign(dst, src);
    dst.setPlayer(new CharPlayerData());
    structAssign(dst.getPlayer(), src.getPlayer());
    dst.getPlayer().setTime(new TimeData());
    structAssign(dst.getPlayer().getTime(), src.getPlayer().getTime());
    dst.setRealAbils(copyAbils(src.getRealAbils()));
    dst.setAffAbils(copyAbils(src.getAffAbils()));
    dst.setPoints(new CharPointData());
    structAssign(dst.getPoints(), src.getPoints());
    dst.setCharSpecials(new CharSpecialData());
    structAssign(dst.getCharSpecials(), src.getCharSpecials());
    dst.getCharSpecials().setSaved(new CharSpecialDataSaved());
    structAssign(dst.getCharSpecials().getSaved(), src.getCharSpecials().getSaved());
    dst.getCharSpecials()
        .getSaved()
        .setApplySavingThrow(src.getCharSpecials().getSaved().getApplySavingThrow().clone());
    dst.setMobSpecials(new MobSpecialData());
    structAssign(dst.getMobSpecials(), src.getMobSpecials());
    dst.setEquipment(src.getEquipment().clone());
  }

  /* create an object, and add it to the object list */
  public static ObjData createObj() {
    ObjData obj = new ObjData();
    clearObject(obj);
    obj.setNext(game.objectList);
    game.objectList = obj;

    return obj;
  }

  /* create a new object from a prototype */
  public static ObjData readObject(int nr, int type) {
    /* and obj_rnum */
    ObjData obj;
    int i = type == VIRTUAL ? realObject(nr) : nr;

    if (i == NOTHING || i > game.topOfObjt) {
      log("Object (%c) %d does not exist in database.", type == VIRTUAL ? 'V' : 'R', nr);
      return null;
    }

    obj = new ObjData();
    clearObject(obj);
    /* *obj = obj_proto[i]: value copy of obj_flags and affected[] */
    structAssign(obj, game.objProto[i]);
    obj.setObjFlags(new ObjFlagData());
    structAssign(obj.getObjFlags(), game.objProto[i].getObjFlags());
    obj.getObjFlags().setValue(game.objProto[i].getObjFlags().getValue().clone());
    obj.setAffected(new ObjAffectedType[MAX_OBJ_AFFECT]);
    for (int k = 0; k < MAX_OBJ_AFFECT; k++) {
      obj.setAffected(k, new ObjAffectedType());
      obj.getAffected(k).setLocation(game.objProto[i].getAffected(k).getLocation());
      obj.getAffected(k).setModifier(game.objProto[i].getAffected(k).getModifier());
    }
    obj.setNext(game.objectList);
    game.objectList = obj;

    game.objIndex[i].setNumber(game.objIndex[i].getNumber() + 1);

    return obj;
  }

  public static final int ZO_DEAD = 999;

  /* update zone ages, queue for reset if necessary, and dequeue when possible */
  public static void zoneUpdate() {
    int i;
    ResetQElement updateU;
    ResetQElement temp;

    /* jelson 10/22/92 */
    if (((++game.zoneUpdateTimer * PULSE_ZONE) / PASSES_PER_SEC) >= 60) {
      /* one minute has passed */
      /*
       * NOT accurate unless PULSE_ZONE is a multiple of PASSES_PER_SEC or a
       * factor of 60
       */

      game.zoneUpdateTimer = 0;

      /* since one minute has passed, increment zone ages */
      for (i = 0; i <= game.topOfZoneTable; i++) {
        if (game.zoneTable[i].age < game.zoneTable[i].lifespan
            && game.zoneTable[i].resetMode != 0) {
          game.zoneTable[i].age++;
        }

        if (game.zoneTable[i].age >= game.zoneTable[i].lifespan
            && game.zoneTable[i].age < ZO_DEAD
            && game.zoneTable[i].resetMode != 0) {
          /* enqueue zone */

          updateU = new ResetQElement();

          updateU.zoneToReset = i;
          updateU.next = null;

          if (game.resetQ.head == null) {
            game.resetQ.head = game.resetQ.tail = updateU;
          } else {
            game.resetQ.tail.next = updateU;
            game.resetQ.tail = updateU;
          }

          game.zoneTable[i].age = ZO_DEAD;
        }
      }
    } /* end - one minute has passed */

    /* dequeue zones (if possible) and reset */
    /* this code is executed every 10 seconds (i.e. PULSE_ZONE) */
    for (updateU = game.resetQ.head; updateU != null; updateU = updateU.next) {
      if (game.zoneTable[updateU.zoneToReset].resetMode == 2 || isEmpty(updateU.zoneToReset)) {
        resetZone(updateU.zoneToReset);
        mudlog(
            CMP, LVL_GOD, false, "Auto zone reset: %s", game.zoneTable[updateU.zoneToReset].name);
        /* dequeue */
        if (updateU == game.resetQ.head) {
          game.resetQ.head = game.resetQ.head.next;
        } else {
          for (temp = game.resetQ.head; temp.next != updateU; temp = temp.next) {}

          if (updateU.next == null) {
            game.resetQ.tail = temp;
          }

          temp.next = updateU.next;
        }

        break;
      }
    }
  }

  /* execute the reset command table of a given zone */
  public static void resetZone(int zone) {
    int cmdNo;
    boolean lastCmd = false;
    CharData mob = null;
    ObjData obj;
    ObjData objTo;
    ResetCom ZCMD;

    for (cmdNo = 0; (ZCMD = game.zoneTable[zone].cmd[cmdNo]).command != 'S'; cmdNo++) {

      if (ZCMD.ifFlag && !lastCmd) {
        continue;
      }

      /*  This is the list of actual zone commands.  If any new
       *  zone commands are added to the game, be certain to update
       *  the list of commands in load_zone() so that the counting
       *  will still be correct. - ae.
       */
      switch (ZCMD.command) {
        case '*': /* ignore command */
          lastCmd = false;
          break;

        case 'M': /* read a mobile */
          if (game.mobIndex[ZCMD.arg1].getNumber() < ZCMD.arg2) {
            mob = readMobile(ZCMD.arg1, REAL);
            Handler.charToRoom(mob, ZCMD.arg3);
            lastCmd = true;
          } else {
            lastCmd = false;
          }
          break;

        case 'O': /* read an object */
          if (game.objIndex[ZCMD.arg1].getNumber() < ZCMD.arg2) {
            if (ZCMD.arg3 != NOWHERE) {
              obj = readObject(ZCMD.arg1, REAL);
              Handler.objToRoom(obj, ZCMD.arg3);
              lastCmd = true;
            } else {
              obj = readObject(ZCMD.arg1, REAL);
              obj.setInRoom(NOWHERE);
              lastCmd = true;
            }
          } else {
            lastCmd = false;
          }
          break;

        case 'P': /* object to object */
          if (game.objIndex[ZCMD.arg1].getNumber() < ZCMD.arg2) {
            obj = readObject(ZCMD.arg1, REAL);
            if ((objTo = Handler.getObjNum(ZCMD.arg3)) == null) {
              logZoneError(zone, cmdNo, "target obj not found, command disabled");
              lastCmd = false;
              ZCMD.command = '*';
              break;
            }
            Handler.objToObj(obj, objTo);
            lastCmd = true;
          } else {
            lastCmd = false;
          }
          break;

        case 'G': /* obj_to_char */
          if (mob == null) {
            logZoneError(zone, cmdNo, "attempt to give obj to non-existant mob, command disabled");
            lastCmd = false;
            ZCMD.command = '*';
            break;
          }
          if (game.objIndex[ZCMD.arg1].getNumber() < ZCMD.arg2) {
            obj = readObject(ZCMD.arg1, REAL);
            Handler.objToChar(obj, mob);
            lastCmd = true;
          } else {
            lastCmd = false;
          }
          break;

        case 'E': /* object to equipment list */
          if (mob == null) {
            logZoneError(zone, cmdNo, "trying to equip non-existant mob, command disabled");
            lastCmd = false;
            ZCMD.command = '*';
            break;
          }
          if (game.objIndex[ZCMD.arg1].getNumber() < ZCMD.arg2) {
            if (ZCMD.arg3 < 0 || ZCMD.arg3 >= NUM_WEARS) {
              logZoneError(zone, cmdNo, "invalid equipment pos number");
              lastCmd = false;
            } else {
              obj = readObject(ZCMD.arg1, REAL);
              Handler.equipChar(mob, obj, WearPosition.fromValue(ZCMD.arg3));
              lastCmd = true;
            }
          } else {
            lastCmd = false;
          }
          break;

        case 'R': /* rem obj from room */
          if ((obj = Handler.getObjInListNum(ZCMD.arg2, game.world[ZCMD.arg1].getContents()))
              != null) {
            Handler.extractObj(obj);
          }
          lastCmd = true;
          break;

        case 'D': /* set state of door */
          if (ZCMD.arg2 < 0
              || ZCMD.arg2 >= NUM_OF_DIRS
              || (game.world[ZCMD.arg1].getDirOption(ZCMD.arg2) == null)) {
            logZoneError(zone, cmdNo, "door does not exist, command disabled");
            lastCmd = false;
            ZCMD.command = '*';
          } else {
            RoomDirectionData dd = game.world[ZCMD.arg1].getDirOption(ZCMD.arg2);
            switch (ZCMD.arg3) {
              case 0:
                dd.removeFlag(ExitFlag.LOCKED);
                dd.removeFlag(ExitFlag.CLOSED);
                break;
              case 1:
                dd.setFlag(ExitFlag.CLOSED);
                dd.removeFlag(ExitFlag.LOCKED);
                break;
              case 2:
                dd.setFlag(ExitFlag.LOCKED);
                dd.setFlag(ExitFlag.CLOSED);
                break;
              default:
                break;
            }
          }
          lastCmd = true;
          break;

        default:
          logZoneError(zone, cmdNo, "unknown cmd in reset table; cmd disabled");
          lastCmd = false;
          ZCMD.command = '*';
          break;
      }
    }

    game.zoneTable[zone].age = 0;
  }

  /* for use in reset_zone; return TRUE if zone 'nr' is free of PC's  */
  public static boolean isEmpty(int zoneNr) {
    DescriptorData i;

    for (i = game.descriptorList; i != null; i = i.getNext()) {
      if (i.getState() != ConnectionState.PLAYING) {
        continue;
      }
      if (i.getCharacter().getInRoom() == NOWHERE) {
        continue;
      }
      if (i.getCharacter().getLevel() >= LVL_IMMORT) {
        continue;
      }
      if (game.world[i.getCharacter().getInRoom()].getZone() != zoneNr) {
        continue;
      }

      return false;
    }

    return true;
  }

  /* release memory allocated for a char struct (Java: only the side effects remain) */
  public static void freeChar(CharData ch) {
    /* player_specials, strings and the struct itself are garbage collected */
    while (ch.getAffected() != null) {
      Handler.affectRemove(ch, ch.getAffected());
    }

    if (ch.getDesc() != null) {
      ch.getDesc().setCharacter(null);
    }
  }

  /* release memory allocated for an obj struct (Java: garbage collected) */
  public static void freeObj(ObjData obj) {}

  /*************************************************************************
   *  stuff related to the save/load player system  *
   *************************************************************************/

  public static long getPtableByName(String name) {
    int i;

    for (i = 0; i <= game.topOfPTable; i++) {
      if (strCmp(game.playerTable[i].name, name) == 0) {
        return i;
      }
    }

    return -1;
  }

  public static long getIdByName(String name) {
    int i;

    for (i = 0; i <= game.topOfPTable; i++) {
      if (strCmp(game.playerTable[i].name, name) == 0) {
        return game.playerTable[i].id;
      }
    }

    return -1;
  }

  public static String getNameById(long id) {
    int i;

    for (i = 0; i <= game.topOfPTable; i++) {
      if (game.playerTable[i].id == id) {
        return game.playerTable[i].name;
      }
    }

    return null;
  }

  /* Load a char, TRUE if loaded, FALSE if not */
  public static int loadChar(String name, CharFileU charElement) {
    int playerI;

    if ((playerI = (int) getPtableByName(name)) >= 0) {
      game.playerFl.fseek((long) playerI * CharFileU.SIZE, CFile.SEEK_SET);
      byte[] raw = new byte[CharFileU.SIZE];
      game.playerFl.fread(raw, 0, CharFileU.SIZE);
      copyCharFileU(
          charElement,
          CharFileU.read(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0));
      return playerI;
    } else {
      return -1;
    }
  }

  /* *dst = *src for a char_file_u (fread into the caller's struct) */
  private static void copyCharFileU(CharFileU dst, CharFileU src) {
    structAssign(dst, src);
  }

  /*
   * write the vital data of a player to the player file
   *
   * And that's it! No more fudging around with the load room.
   * Unfortunately, 'host' modifying is still here due to lack
   * of that variable in the char_data structure.
   */
  public static void saveChar(CharData ch) {
    CharFileU st = new CharFileU();

    if (ch.isNpc() || ch.getDesc() == null || ch.getPfilepos() < 0) {
      return;
    }

    charToStore(ch, st);

    st.setHost(
        strlcpyCopy(
            ch.getDesc().getHost(),
            HOST_LENGTH + 1)); /* strncpy(st.host, ..., HOST_LENGTH) + NUL */

    byte[] raw = new byte[CharFileU.SIZE];
    st.write(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0);
    game.playerFl.fseek((long) ch.getPfilepos() * CharFileU.SIZE, CFile.SEEK_SET);
    game.playerFl.fwrite(raw, 0, CharFileU.SIZE);
  }

  /* a value copy of a flat struct (arrays cloned) -- C struct assignment */
  @SuppressWarnings("unchecked")
  private static <T> T structCopy(T src) {
    try {
      T d = (T) src.getClass().getDeclaredConstructor().newInstance();
      for (java.lang.reflect.Field f : src.getClass().getDeclaredFields()) {
        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
          continue;
        }
        f.setAccessible(true);
        Object v = f.get(src);
        if (v != null && v.getClass().isArray()) {
          if (v instanceof int[]) {
            v = ((int[]) v).clone();
          } else if (v instanceof boolean[]) {
            v = ((boolean[]) v).clone();
          } else if (v instanceof byte[]) {
            v = ((byte[]) v).clone();
          } else if (v instanceof long[]) {
            v = ((long[]) v).clone();
          }
        }
        f.set(d, v);
      }
      return d;
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  /* copy data from the file structure to a char struct */
  public static void storeToChar(CharFileU st, CharData ch) {
    int i;

    /* to save memory, only PC's -- not MOB's -- have player_specials */
    if (ch.getPlayerSpecials() == null) {
      ch.setPlayerSpecials(new PlayerSpecialData());
    }

    ch.setSex(Sex.fromValue(st.getSex()));
    ch.setCharClass(CharClass.fromValue(st.getChclass()));
    ch.setLevel(st.getLevel());

    ch.getPlayer().setShortDescr(null);
    ch.getPlayer().setLongDescr(null);
    ch.setTitle(st.getTitle());
    ch.getPlayer().setDescription(st.getDescription());

    ch.setHome(st.getHometown());
    ch.getPlayer().getTime().setBirth(st.getBirth());
    ch.getPlayer().getTime().setPlayed(st.getPlayed());
    ch.getPlayer().getTime().setLogon(time(0));

    ch.setWeight(st.getWeight());
    ch.setHeight(st.getHeight());

    ch.setRealAbils(structCopy(st.getAbilities()));
    ch.setAffAbils(structCopy(st.getAbilities()));
    ch.setPoints(structCopy(st.getPoints()));
    ch.getCharSpecials().setSaved(structCopy(st.getCharSpecialsSaved()));
    ch.getPlayerSpecials().setSaved(structCopy(st.getPlayerSpecialsSaved()));
    ch.setPoofin(null);
    ch.setPoofout(null);
    ch.setLastTell(NOBODY);

    if (ch.getMaxMana() < 100) {
      ch.setMaxMana(100);
    }

    ch.setCarryWeight(0);
    ch.setCarryItems(0);
    ch.setAc(100);
    ch.setHitroll(0);
    ch.setDamroll(0);

    ch.setPcName(st.getName());
    ch.setPasswd(strlcpyCopy(st.getPwd(), chPasswdSize()));

    /* Add all spell effects */
    for (i = 0; i < MAX_AFFECT; i++) {
      if (st.getAffected(i).getType() != 0) {
        Handler.affectToChar(ch, st.getAffected(i));
      }
    }

    /*
     * If you're not poisioned and you've been away for more than an hour of
     * real time, we'll set your HMV back to full
     */

    if (!ch.isAffectFlagged(AffectFlag.POISON)
        && time(0) - st.getLastLogon() >= SECS_PER_REAL_HOUR) {
      ch.setHit(ch.getMaxHit());
      ch.setMove(ch.getMaxMove());
      ch.setMana(ch.getMaxMana());
    }
  } /* store_to_char */

  /* sizeof(ch->player.passwd): char passwd[MAX_PWD_LENGTH + 1] */
  private static int chPasswdSize() {
    return MAX_PWD_LENGTH + 1;
  }

  /* copy vital data from a players char-structure to the file structure */
  public static void charToStore(CharData ch, CharFileU st) {
    int i;
    AffectedType af;
    ObjData[] charEq = new ObjData[NUM_WEARS];

    /* Unaffect everything a character can be affected by */

    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        charEq[i] = Handler.unequipChar(ch, WearPosition.fromValue(i));
      } else {
        charEq[i] = null;
      }
    }

    for (af = ch.getAffected(), i = 0; i < MAX_AFFECT; i++) {
      if (af != null) {
        st.setAffected(i, structCopy(af));
        st.getAffected(i).setNext(null);
        af = af.getNext();
      } else {
        st.setAffected(i, new AffectedType()); /* Zero signifies not used */
      }
    }

    /*
     * remove the affections so that the raw values are stored; otherwise the
     * effects are doubled when the char logs back in.
     */

    while (ch.getAffected() != null) {
      Handler.affectRemove(ch, ch.getAffected());
    }

    if ((i >= MAX_AFFECT) && af != null && af.getNext() != null) {
      log("SYSERR: WARNING: OUT OF STORE ROOM FOR AFFECTED TYPES!!!");
    }

    ch.setAffAbils(structCopy(ch.getRealAbils()));

    st.setBirth(ch.getPlayer().getTime().getBirth());
    st.setPlayed(ch.getPlayer().getTime().getPlayed());
    st.setPlayed(st.getPlayed() + ((int) (time(0) - ch.getPlayer().getTime().getLogon())));
    st.setLastLogon(time(0));

    ch.getPlayer().getTime().setPlayed(st.getPlayed());
    ch.getPlayer().getTime().setLogon(time(0));

    st.setHometown(ch.getHome());
    st.setWeight(ch.getWeight());
    st.setHeight(ch.getHeight());
    st.setSex(ch.getSex().value());
    st.setChclass(ch.getCharClass().value());
    st.setLevel(ch.getLevel());
    st.setAbilities(structCopy(ch.getRealAbils()));
    st.setPoints(structCopy(ch.getPoints()));
    st.setCharSpecialsSaved(structCopy(ch.getCharSpecials().getSaved()));
    st.setPlayerSpecialsSaved(structCopy(ch.getPlayerSpecials().getSaved()));

    st.getPoints().setArmor(100);
    st.getPoints().setHitroll(0);
    st.getPoints().setDamroll(0);

    if (ch.getTitle() != null) {
      st.setTitle(strlcpyCopy(ch.getTitle(), MAX_TITLE_LENGTH));
    } else {
      st.setTitle("");
    }

    if (ch.getPlayer().getDescription() != null) {
      if (ch.getPlayer().getDescription().length() >= EXDSCR_LENGTH) {
        log(
            "SYSERR: char_to_store: %s's description length: %d, max: %d! " + "Truncated.",
            ch.getPcName(), ch.getPlayer().getDescription().length(), EXDSCR_LENGTH);
        ch.getPlayer()
            .setDescription(
                ch.getPlayer().getDescription().substring(0, EXDSCR_LENGTH - 3) + "\r\n");
      }
      st.setDescription(ch.getPlayer().getDescription());
    } else {
      st.setDescription("");
    }

    st.setName(ch.getName());
    st.setPwd(ch.getPasswd());

    /* add spell and eq affections back in now */
    for (i = 0; i < MAX_AFFECT; i++) {
      if (st.getAffected(i).getType() != 0) {
        Handler.affectToChar(ch, st.getAffected(i));
      }
    }

    for (i = 0; i < NUM_WEARS; i++) {
      if (charEq[i] != null) {
        Handler.equipChar(ch, charEq[i], WearPosition.fromValue(i));
      }
    }
  } /* Char to store */

  public static void saveEtext(CharData ch) {
    /* this will be really cool soon */
  }

  /*
   * Create a new entry in the in-memory index table for the player file.
   * If the name already exists, by overwriting a deleted character, then
   * we re-use the old position.
   */
  public static int createEntry(String name) {
    int i;
    int pos;

    if (game.topOfPTable == -1) {
      /* no table */
      game.playerTable = new PlayerIndexElement[1];
      game.playerTable[0] = new PlayerIndexElement();
      pos = game.topOfPTable = 0;
    } else if ((pos = (int) getPtableByName(name)) == -1) {
      /* new name */
      i = ++game.topOfPTable + 1;

      game.playerTable = java.util.Arrays.copyOf(game.playerTable, i);
      game.playerTable[i - 1] = new PlayerIndexElement();
      pos = game.topOfPTable;
    }

    /* copy lowercase equivalent of name to table field */
    StringBuilder lc = new StringBuilder();
    for (i = 0; i < name.length(); i++) {
      lc.append(LOWER(name.charAt(i)));
    }
    game.playerTable[pos].name = lc.toString();

    return pos;
  }

  /* initialize a new character only if class is set */
  public static void initChar(CharData ch) {
    int i;

    /* create a player_special structure */
    if (ch.getPlayerSpecials() == null) {
      ch.setPlayerSpecials(new PlayerSpecialData());
    }

    /* *** if this is our first player --- he be God *** */
    if (game.topOfPTable == 0) {
      ch.setLevel(LVL_IMPL);
      ch.setExp(7000000);

      /* The implementor never goes through do_start(). */
      ch.setMaxHit(500);
      ch.setMaxMana(100);
      ch.setMaxMove(82);
      ch.setHit(ch.getMaxHit());
      ch.setMana(ch.getMaxMana());
      ch.setMove(ch.getMaxMove());
    }

    Limits.setTitle(ch, null);
    ch.getPlayer().setShortDescr(null);
    ch.getPlayer().setLongDescr(null);
    ch.getPlayer().setDescription(null);

    ch.getPlayer().getTime().setBirth(time(0));
    ch.getPlayer().getTime().setLogon(time(0));
    ch.getPlayer().getTime().setPlayed(0);

    ch.setHome(1);
    ch.setAc(100);

    for (i = 0; i < MAX_TONGUE; i++) {
      ch.setTalk(i, false);
    }

    /*
     * make favors for sex -- or in English, we bias the height and weight of the
     * character depending on what gender they've chosen for themselves. While it
     * is possible to have a tall, heavy female it's not as likely as a male.
     *
     * Height is in centimeters. Weight is in pounds.  The only place they're
     * ever printed (in stock code) is SPELL_IDENTIFY.
     */
    if (ch.getSex() == Sex.MALE) {
      ch.setWeight(randNumber(120, 180));
      ch.setHeight(randNumber(160, 200)); /* 5'4" - 6'8" */
    } else {
      ch.setWeight(randNumber(100, 160));
      ch.setHeight(randNumber(150, 180)); /* 5'0" - 6'0" */
    }

    if ((i = (int) getPtableByName(ch.getName())) != -1) {
      ch.setIdnum(++game.topIdnum);
      game.playerTable[i].id = ch.getIdnum();
    } else {
      log("SYSERR: init_char: Character '%s' not found in player table.", ch.getName());
    }

    for (i = 1; i <= MAX_SKILLS; i++) {
      if (ch.getLevel() < LVL_IMPL) {
        ch.setSkill(i, 0);
      } else {
        ch.setSkill(i, 100);
      }
    }

    ch.affectFlags(Flags.fromBits(0));

    for (i = 0; i < 5; i++) {
      ch.setSave(i, 0);
    }

    ch.getRealAbils().setIntel(25);
    ch.getRealAbils().setWis(25);
    ch.getRealAbils().setDex(25);
    ch.getRealAbils().setStr(25);
    ch.getRealAbils().setStrAdd(100);
    ch.getRealAbils().setCon(25);
    ch.getRealAbils().setCha(25);

    for (i = 0; i < 3; i++) {
      ch.setCond(i, (ch.getLevel() == LVL_IMPL ? -1 : 24));
    }

    ch.setLoadRoom(NOWHERE);
  }

  public static void doReboot(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();

    oneArgument(argument, arg);
    String a = arg.toString();

    if (strCmp(a, "all") == 0 || (a.length() > 0 && a.charAt(0) == '*')) {
      if (fileToStringAlloc(
              GREETINGS_FILE, StrRef.of(() -> game.GREETINGS, v -> game.GREETINGS = v))
          == 0) {
        game.GREETINGS = pruneCrlf(game.GREETINGS);
      }
      fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> game.wizlist, v -> game.wizlist = v));
      fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> game.immlist, v -> game.immlist = v));
      fileToStringAlloc(NEWS_FILE, StrRef.of(() -> game.news, v -> game.news = v));
      fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> game.credits, v -> game.credits = v));
      fileToStringAlloc(MOTD_FILE, StrRef.of(() -> game.motd, v -> game.motd = v));
      fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> game.imotd, v -> game.imotd = v));
      fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> game.help, v -> game.help = v));
      fileToStringAlloc(INFO_FILE, StrRef.of(() -> game.info, v -> game.info = v));
      fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> game.policies, v -> game.policies = v));
      fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> game.handbook, v -> game.handbook = v));
      fileToStringAlloc(
          BACKGROUND_FILE, StrRef.of(() -> game.background, v -> game.background = v));
    } else if (strCmp(a, "wizlist") == 0) {
      fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> game.wizlist, v -> game.wizlist = v));
    } else if (strCmp(a, "immlist") == 0) {
      fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> game.immlist, v -> game.immlist = v));
    } else if (strCmp(a, "news") == 0) {
      fileToStringAlloc(NEWS_FILE, StrRef.of(() -> game.news, v -> game.news = v));
    } else if (strCmp(a, "credits") == 0) {
      fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> game.credits, v -> game.credits = v));
    } else if (strCmp(a, "motd") == 0) {
      fileToStringAlloc(MOTD_FILE, StrRef.of(() -> game.motd, v -> game.motd = v));
    } else if (strCmp(a, "imotd") == 0) {
      fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> game.imotd, v -> game.imotd = v));
    } else if (strCmp(a, "help") == 0) {
      fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> game.help, v -> game.help = v));
    } else if (strCmp(a, "info") == 0) {
      fileToStringAlloc(INFO_FILE, StrRef.of(() -> game.info, v -> game.info = v));
    } else if (strCmp(a, "policy") == 0) {
      fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> game.policies, v -> game.policies = v));
    } else if (strCmp(a, "handbook") == 0) {
      fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> game.handbook, v -> game.handbook = v));
    } else if (strCmp(a, "background") == 0) {
      fileToStringAlloc(
          BACKGROUND_FILE, StrRef.of(() -> game.background, v -> game.background = v));
    } else if (strCmp(a, "greetings") == 0) {
      if (fileToStringAlloc(
              GREETINGS_FILE, StrRef.of(() -> game.GREETINGS, v -> game.GREETINGS = v))
          == 0) {
        game.GREETINGS = pruneCrlf(game.GREETINGS);
      }
    } else if (strCmp(a, "xhelp") == 0) {
      if (game.helpTable != null) {
        freeHelp();
      }
      indexBoot(DB_BOOT_HLP);
    } else {
      Comm.sendToChar(ch, "Unknown reload option.\r\n");
      return;
    }

    Comm.sendToChar(ch, "%s", Config.OK);
  }
}
