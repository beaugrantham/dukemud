// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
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

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.CharClass;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.Position;
import com.dukemud.type.SectorType;
import com.dukemud.type.Sex;
import com.dukemud.type.WearPosition;

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;
import static com.dukemud.Constants.*;
import static com.dukemud.Interpreter.*;

/**
 * Port of CircleMUD 3.1 db.h / db.c.
 *
 * The C free_xxx and destroy_db routines are left to the garbage collector
 * (free_player_index, free_text_files and free_help remain as thin equivalents).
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
	public static final String LIB_WORLD	= "world/";
	public static final String LIB_TEXT	= "text/";
	public static final String LIB_TEXT_HELP	= "text/help/";
	public static final String LIB_MISC	= "misc/";
	public static final String LIB_ETC	= "etc/";
	public static final String LIB_PLRTEXT	= "plrtext/";
	public static final String LIB_PLROBJS	= "plrobjs/";
	public static final String LIB_PLRALIAS	= "plralias/";
	public static final String LIB_HOUSE	= "house/";
	public static final String SLASH	= "/";

	public static final String SUF_OBJS	= "objs";
	public static final String SUF_TEXT	= "text";
	public static final String SUF_ALIAS	= "alias";

	public static final String FASTBOOT_FILE   = "../.fastboot";	/* autorun: boot without sleep  */
	public static final String KILLSCRIPT_FILE = "../.killscript";	/* autorun: shut mud down       */
	public static final String PAUSE_FILE      = "../pause";	/* autorun: don't restart mud   */

	/* names of various files and directories */
	public static final String INDEX_FILE	= "index";		/* index of world files		*/
	public static final String MINDEX_FILE	= "index.mini";	/* ... and for mini-mud-mode	*/
	public static final String WLD_PREFIX	= LIB_WORLD + "wld" + SLASH;	/* room definitions	*/
	public static final String MOB_PREFIX	= LIB_WORLD + "mob" + SLASH;	/* monster prototypes	*/
	public static final String OBJ_PREFIX	= LIB_WORLD + "obj" + SLASH;	/* object prototypes	*/
	public static final String ZON_PREFIX	= LIB_WORLD + "zon" + SLASH;	/* zon defs & command tables */
	public static final String SHP_PREFIX	= LIB_WORLD + "shp" + SLASH;	/* shop definitions	*/
	public static final String HLP_PREFIX	= LIB_TEXT + "help" + SLASH;	/* for HELP <keyword>	*/

	public static final String CREDITS_FILE	= LIB_TEXT + "credits";	/* for the 'credits' command	*/
	public static final String NEWS_FILE	= LIB_TEXT + "news";	/* for the 'news' command	*/
	public static final String MOTD_FILE	= LIB_TEXT + "motd";	/* messages of the day / mortal	*/
	public static final String IMOTD_FILE	= LIB_TEXT + "imotd";	/* messages of the day / immort	*/
	public static final String GREETINGS_FILE	= LIB_TEXT + "greetings";	/* The opening screen.	*/
	public static final String HELP_PAGE_FILE	= LIB_TEXT_HELP + "screen";	/* for HELP <CR>	*/
	public static final String INFO_FILE	= LIB_TEXT + "info";	/* for INFO		*/
	public static final String WIZLIST_FILE	= LIB_TEXT + "wizlist";	/* for WIZLIST		*/
	public static final String IMMLIST_FILE	= LIB_TEXT + "immlist";	/* for IMMLIST		*/
	public static final String BACKGROUND_FILE	= LIB_TEXT + "background";	/* for the background story	*/
	public static final String POLICIES_FILE	= LIB_TEXT + "policies";	/* player policies/rules	*/
	public static final String HANDBOOK_FILE	= LIB_TEXT + "handbook";	/* handbook for new immorts	*/

	public static final String IDEA_FILE	= LIB_MISC + "ideas";	/* for the 'idea'-command	*/
	public static final String TYPO_FILE	= LIB_MISC + "typos";	/*         'typo'		*/
	public static final String BUG_FILE	= LIB_MISC + "bugs";	/*         'bug'		*/
	public static final String MESS_FILE	= LIB_MISC + "messages";	/* damage messages		*/
	public static final String SOCMESS_FILE	= LIB_MISC + "socials";	/* messages for social acts	*/
	public static final String XNAME_FILE	= LIB_MISC + "xnames";	/* invalid name substrings	*/

	public static final String PLAYER_FILE	= LIB_ETC + "players";	/* the player database	*/
	public static final String MAIL_FILE	= LIB_ETC + "plrmail";	/* for the mudmail system	*/
	public static final String BAN_FILE	= LIB_ETC + "badsites";	/* for the siteban system	*/
	public static final String HCONTROL_FILE	= LIB_ETC + "hcontrol";	/* for the house system	*/
	public static final String TIME_FILE	= LIB_ETC + "time";	/* for calendar system	*/

	public static final int REAL = 0;
	public static final int VIRTUAL = 1;

	/* structure for the reset commands */
	public static class ResetCom {
		public char command;	/* current command                      */
		public boolean ifFlag;	/* if TRUE: exe only if preceding exe'd */
		public int arg1;	/*                                      */
		public int arg2;	/* Arguments to the command             */
		public int arg3;	/*                                      */
		public int line;	/* line number this command appears on  */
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
		public String name;		/* name of this zone                  */
		public int lifespan;		/* how long between resets (minutes)  */
		public int age;			/* current age of this zone (minutes) */
		public int bot;			/* starting room number for this zone */
		public int top;			/* upper limit for rooms in this zone */
		public int resetMode;		/* conditions for reset (see below)   */
		public int number;		/* virtual number of this zone	      */
		public ResetCom[] cmd;		/* command table for reset	      */
		/*
		 * Reset mode:
		 *   0: Don't reset, and don't update age.
		 *   1: Reset if no PC's are located in zone.
		 *   2: Just reset.
		 */
	}

	/* for queueing zones for update   */
	public static class ResetQElement {
		public int zoneToReset;	/* ref to zone_data */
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
		public String site;		/* BANNED_SITE_LENGTH+1 in C */
		public int type;
		public long date;		/* time_t */
		public String name;		/* MAX_NAME_LENGTH+1 in C */
		public BanListElement next;
	}

	/*
	 * sizeof() of the C structures on the 64-bit Linux build; only used to print the same
	 * "N rooms, M bytes" lines that the C server logs at boot.
	 */
	public static final int SIZEOF_ROOM_DATA = 112, SIZEOF_INDEX_DATA = 16, SIZEOF_CHAR_DATA = 472,
		SIZEOF_OBJ_DATA = 176, SIZEOF_ZONE_DATA = 40, SIZEOF_HELP_INDEX_ELEMENT = 24;

/**************************************************************************
*  declarations of most of the 'global' variables                         *
**************************************************************************/

	public static RoomData[] world = null;		/* array of rooms		 */
	public static int topOfWorld = 0;		/* ref to top element of world	 */

	public static CharData characterList = null;	/* global linked list of chars	 */

	public static IndexData[] mobIndex;		/* index table for mobile file	 */
	public static CharData[] mobProto;		/* prototypes for mobs		 */
	public static int topOfMobt = 0;		/* top of mobile index table	 */

	public static ObjData objectList = null;	/* global linked list of objs	 */
	public static IndexData[] objIndex;		/* index table for object file	 */
	public static ObjData[] objProto;		/* prototypes for objs		 */
	public static int topOfObjt = 0;		/* top of object index table	 */

	public static ZoneData[] zoneTable;		/* zone table			 */
	public static int topOfZoneTable = 0;	/* top element of zone tab	 */
	public static MessageList[] fightMessages = new MessageList[MAX_MESSAGES];	/* fighting messages	 */

	public static PlayerIndexElement[] playerTable = null;	/* index to plr file	 */
	public static CFile playerFl = null;		/* file desc of player file	 */
	public static int topOfPTable = 0;		/* ref to top of table		 */
	public static long topIdnum = 0;		/* highest idnum in use		 */

	public static int noMail = 0;			/* mail disabled?		 */
	public static int miniMud = 0;			/* mini-mud mode?		 */
	public static int noRentCheck = 0;		/* skip rent check on boot?	 */
	public static long bootTime = 0;		/* time of mud boot		 */
	public static int circleRestrict = 0;		/* level of game restriction	 */
	public static int rMortalStartRoom;		/* rnum of mortal start room	 */
	public static int rImmortStartRoom;		/* rnum of immort start room	 */
	public static int rFrozenStartRoom;		/* rnum of frozen start room	 */

	public static String credits = null;		/* game credits			 */
	public static String news = null;		/* mud news			 */
	public static String motd = null;		/* message of the day - mortals */
	public static String imotd = null;		/* message of the day - immorts */
	public static String GREETINGS = null;		/* opening credits screen	*/
	public static String help = null;		/* help screen			 */
	public static String info = null;		/* info page			 */
	public static String wizlist = null;		/* list of higher gods		 */
	public static String immlist = null;		/* list of peon gods		 */
	public static String background = null;		/* background story		 */
	public static String handbook = null;		/* handbook for new immortals	 */
	public static String policies = null;		/* policies page		 */

	public static HelpIndexElement[] helpTable = null;	/* the help table	 */
	public static int topOfHelpt = 0;		/* top of help index table	 */

	public static TimeInfoData timeInfo = new TimeInfoData();	/* the infomation about the time    */
	public static WeatherData weatherInfo = new WeatherData();	/* the infomation about the weather */
	public static PlayerSpecialData dummyMob = new PlayerSpecialData();	/* dummy spec area for mobs	*/
	public static ResetQType resetQ = new ResetQType();	/* queue of zones to be reset	 */

	public static DescriptorData descriptorList;	/* master desc list (db.h extern; defined in comm.c) */

	/* the C "static" locals of parse_room(), parse_mobile(), parse_object() and load_zones() */
	private static int parseRoomRoomNr = 0, parseRoomZone = 0;
	private static int parseMobileI = 0;
	private static int parseObjectI = 0;
	private static String parseObjectLine = "";
	private static int loadZonesZone = 0;

	/** Allocation helpers standing in for CREATE(x, struct y, n). */
	private static RoomData[] newRooms(int n) { RoomData[] a = new RoomData[n]; for (int k = 0; k < n; k++) a[k] = new RoomData(); return a; }
	private static CharData[] newChars(int n) { CharData[] a = new CharData[n]; for (int k = 0; k < n; k++) a[k] = new CharData(); return a; }
	private static ObjData[] newObjs(int n) { ObjData[] a = new ObjData[n]; for (int k = 0; k < n; k++) a[k] = new ObjData(); return a; }
	private static IndexData[] newIndex(int n) { IndexData[] a = new IndexData[n]; for (int k = 0; k < n; k++) a[k] = new IndexData(); return a; }

	/* char at index of a C string; 0 at the terminator */
	private static char at(String s, int i) { return i < s.length() ? s.charAt(i) : 0; }

	/* strchr(set, c) != NULL, including the quirk that c == '\0' finds the terminator */
	private static boolean strchrIn(String set, char c) { return c == 0 || set.indexOf(c) >= 0; }

	/** atoi()/atol(): leading whitespace, optional sign, digits; 0 if none. */
	public static long atol(String s) {
		int i = 0, n = s.length();
		while (i < n && isspace(s.charAt(i))) i++;
		boolean neg = false;
		if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) { neg = s.charAt(i) == '-'; i++; }
		long v = 0;
		while (i < n && isdigit(s.charAt(i))) { v = v * 10 + (s.charAt(i) - '0'); i++; }
		return neg ? -v : v;
	}
	public static int atoi(String s) { return (int) atol(s); }

/*************************************************************************
*  routines for booting the system                                       *
*************************************************************************/

	/* this is necessary for the autowiz system */
	public static void rebootWizlists() {
		fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> wizlist, v -> wizlist = v));
		fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> immlist, v -> immlist = v));
	}

	/* Wipe out all the loaded text files, for shutting down. */
	public static void freeTextFiles() {
		wizlist = immlist = news = credits = motd = imotd = help = info = policies = handbook = background = GREETINGS = null;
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

		if (Comm.noSpecials == 0) {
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
		fileToStringAlloc(NEWS_FILE, StrRef.of(() -> news, v -> news = v));
		fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> credits, v -> credits = v));
		fileToStringAlloc(MOTD_FILE, StrRef.of(() -> motd, v -> motd = v));
		fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> imotd, v -> imotd = v));
		fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> help, v -> help = v));
		fileToStringAlloc(INFO_FILE, StrRef.of(() -> info, v -> info = v));
		fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> wizlist, v -> wizlist = v));
		fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> immlist, v -> immlist = v));
		fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> policies, v -> policies = v));
		fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> handbook, v -> handbook = v));
		fileToStringAlloc(BACKGROUND_FILE, StrRef.of(() -> background, v -> background = v));
		if (fileToStringAlloc(GREETINGS_FILE, StrRef.of(() -> GREETINGS, v -> GREETINGS = v)) == 0)
			GREETINGS = pruneCrlf(GREETINGS);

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

		if (Comm.noSpecials == 0) {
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
		if (Mail.scanFile() == 0) {
			log("    Mail boot failed -- Mail system disabled");
			noMail = 1;
		}
		log("Reading banned site and invalid-name list.");
		Ban.loadBanned();
		Ban.readInvalidList();

		if (noRentCheck == 0) {
			log("Deleting timed-out crash and rent files:");
			ObjSave.updateObjFile();
			log("   Done.");
		}

		/* Moved here so the object limit code works. -gg 6/24/98 */
		if (miniMud == 0) {
			log("Booting houses.");
			House.houseBoot();
		}

		for (i = 0; i <= topOfZoneTable; i++) {
			log("Resetting #%d: %s (rooms %d-%d).", zoneTable[i].number,
				zoneTable[i].name, zoneTable[i].bot, zoneTable[i].top);
			resetZone(i);
		}

		resetQ.head = resetQ.tail = null;

		bootTime = time(0);

		log("Boot db -- DONE.");
	}

	/* reset the time in the game from file */
	public static void resetTime() {
		long beginningOfTime = 0;
		CFile bgtime;

		if ((bgtime = CFile.fopen(TIME_FILE, "r")) == null)
			log("SYSERR: Can't read from '%s' time file.", TIME_FILE);
		else {
			Scanf.Result r = bgtime.fscanf("%ld\n");
			if (r.count >= 1)
				beginningOfTime = r.l(0);
			bgtime.fclose();
		}
		if (beginningOfTime == 0)
			beginningOfTime = 650336715L;

		timeInfo = mudTimePassed(time(0), beginningOfTime);

		if (timeInfo.hours <= 4)
			weatherInfo.sunlight = SUN_DARK;
		else if (timeInfo.hours == 5)
			weatherInfo.sunlight = SUN_RISE;
		else if (timeInfo.hours <= 20)
			weatherInfo.sunlight = SUN_LIGHT;
		else if (timeInfo.hours == 21)
			weatherInfo.sunlight = SUN_SET;
		else
			weatherInfo.sunlight = SUN_DARK;

		log("   Current Gametime: %dH %dD %dM %dY.", timeInfo.hours,
			timeInfo.day, timeInfo.month, timeInfo.year);

		weatherInfo.pressure = 960;
		if ((timeInfo.month >= 7) && (timeInfo.month <= 12))
			weatherInfo.pressure += dice(1, 50);
		else
			weatherInfo.pressure += dice(1, 80);

		weatherInfo.change = 0;

		if (weatherInfo.pressure <= 980)
			weatherInfo.sky = SKY_LIGHTNING;
		else if (weatherInfo.pressure <= 1000)
			weatherInfo.sky = SKY_RAINING;
		else if (weatherInfo.pressure <= 1020)
			weatherInfo.sky = SKY_CLOUDY;
		else
			weatherInfo.sky = SKY_CLOUDLESS;
	}

	/* Write the time in 'when' to the MUD-time file. */
	public static void saveMudTime(TimeInfoData when) {
		CFile bgtime;

		if ((bgtime = CFile.fopen(TIME_FILE, "w")) == null)
			log("SYSERR: Can't write to '%s' time file.", TIME_FILE);
		else {
			bgtime.fprintf("%ld\n", mudTimeToSecs(when));
			bgtime.fclose();
		}
	}

	public static void freePlayerIndex() {
		if (playerTable == null)
			return;

		playerTable = null;
		topOfPTable = 0;
	}

	/* generate index table for the player file */
	public static void buildPlayerIndex() {
		int nr = -1;
		long size, recs;

		if ((playerFl = CFile.fopen(PLAYER_FILE, "r+b")) == null) {
			if (!CFile.strerrorLast.equals("No such file or directory")) {
				System.err.println("SYSERR: fatal error opening playerfile: " + CFile.strerrorLast);
				exit(1);
			} else {
				log("No playerfile.  Creating a new one.");
				touch(PLAYER_FILE);
				if ((playerFl = CFile.fopen(PLAYER_FILE, "r+b")) == null) {
					System.err.println("SYSERR: fatal error opening playerfile: " + CFile.strerrorLast);
					exit(1);
				}
			}
		}

		playerFl.fseek(0L, CFile.SEEK_END);
		size = playerFl.ftell();
		playerFl.rewind();
		if (size % CharFileU.SIZE != 0)
			log("\007WARNING:  PLAYERFILE IS PROBABLY CORRUPT!");
		recs = size / CharFileU.SIZE;
		if (recs != 0) {
			log("   %ld players in database.", recs);
			playerTable = new PlayerIndexElement[(int) recs];
		} else {
			playerTable = null;
			topOfPTable = -1;
			return;
		}

		byte[] raw = new byte[CharFileU.SIZE];
		for (;;) {
			int got = playerFl.fread(raw, 0, CharFileU.SIZE);
			if (got < CharFileU.SIZE)	/* feof(player_fl) */
				break;
			CharFileU dummy = CharFileU.read(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0);

			/* new record */
			nr++;
			playerTable[nr] = new PlayerIndexElement();
			StringBuilder lc = new StringBuilder();
			for (int i = 0; i < dummy.name.length(); i++)
				lc.append(LOWER(dummy.name.charAt(i)));
			playerTable[nr].name = lc.toString();
			playerTable[nr].id = dummy.charSpecialsSaved.idnum;
			topIdnum = MAX((int) topIdnum, (int) dummy.charSpecialsSaved.idnum);
		}

		topOfPTable = nr;
	}

	/*
	 * Thanks to Andrey (andrey@alex-ua.com) for this bit of code, although I
	 * did add the 'goto' and changed some "while()" into "do { } while()".
	 *	-gg 6/24/98 (technically 6/25/98, but I care not.)
	 */
	public static int countAliasRecords(CFile fl) {
		StringBuilder key = new StringBuilder(), nextKey = new StringBuilder(), line = new StringBuilder();
		String scan;
		int totalKeywords = 0;

		/* get the first keyword line */
		getOneLine(fl, key);

		while (at(key.toString(), 0) != '$') {
			/* skip the text */
			do {
				getOneLine(fl, line);
				if (fl.feof())
					return ackeof();
			} while (at(line.toString(), 0) != '#');

			/* now count keywords */
			scan = key.toString();
			do {
				scan = oneWord(scan, nextKey);
				if (nextKey.length() != 0)
					++totalKeywords;
			} while (nextKey.length() != 0);

			/* get next keyword line (or $) */
			getOneLine(fl, key);

			if (fl.feof())
				return ackeof();
		}

		return totalKeywords;
	}

	/* No, they are not evil. -gg 6/24/98 */
	private static int ackeof() {
		log("SYSERR: Unexpected end of help file.");
		exit(1);	/* Some day we hope to handle these things better... */
		return 0;
	}

	/* function to count how many hash-mark delimited records exist in a file */
	public static int countHashRecords(CFile fl) {
		String buf;
		int count = 0;

		while ((buf = fl.fgets(128)) != null)
			if (buf.charAt(0) == '#')
				count++;

		return count;
	}

	public static void indexBoot(int mode) {
		String indexFilename, prefix = null;
		CFile dbIndex, dbFile;
		int recCount = 0;
		int[] size = new int[2];
		String buf2, buf1 = "";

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

		if (miniMud != 0)
			indexFilename = MINDEX_FILE;
		else
			indexFilename = INDEX_FILE;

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
				log("SYSERR: File '%s' listed in '%s/%s': %s", buf2, prefix,
					indexFilename, CFile.strerrorLast);
				buf1 = fscanfS(dbIndex, buf1);
				continue;
			} else {
				if (mode == DB_BOOT_ZON)
					recCount++;
				else if (mode == DB_BOOT_HLP)
					recCount += countAliasRecords(dbFile);
				else
					recCount += countHashRecords(dbFile);
			}

			dbFile.fclose();
			buf1 = fscanfS(dbIndex, buf1);
		}

		/* Exit if 0 records, unless this is shops */
		if (recCount == 0) {
			if (mode == DB_BOOT_SHP)
				return;
			log("SYSERR: boot error - 0 records counted in %s/%s.", prefix,
				indexFilename);
			exit(1);
		}

		/*
		 * NOTE: "bytes" does _not_ include strings or other later malloc'd things.
		 */
		switch (mode) {
		case DB_BOOT_WLD:
			world = newRooms(recCount);
			size[0] = SIZEOF_ROOM_DATA * recCount;
			log("   %d rooms, %d bytes.", recCount, size[0]);
			break;
		case DB_BOOT_MOB:
			mobProto = newChars(recCount);
			mobIndex = newIndex(recCount);
			size[0] = SIZEOF_INDEX_DATA * recCount;
			size[1] = SIZEOF_CHAR_DATA * recCount;
			log("   %d mobs, %d bytes in index, %d bytes in prototypes.", recCount, size[0], size[1]);
			break;
		case DB_BOOT_OBJ:
			objProto = newObjs(recCount);
			objIndex = newIndex(recCount);
			size[0] = SIZEOF_INDEX_DATA * recCount;
			size[1] = SIZEOF_OBJ_DATA * recCount;
			log("   %d objs, %d bytes in index, %d bytes in prototypes.", recCount, size[0], size[1]);
			break;
		case DB_BOOT_ZON:
			zoneTable = new ZoneData[recCount];
			for (int k = 0; k < recCount; k++) zoneTable[k] = new ZoneData();
			size[0] = SIZEOF_ZONE_DATA * recCount;
			log("   %d zones, %d bytes.", recCount, size[0]);
			break;
		case DB_BOOT_HLP:
			helpTable = new HelpIndexElement[recCount];
			for (int k = 0; k < recCount; k++) helpTable[k] = new HelpIndexElement();
			size[0] = SIZEOF_HELP_INDEX_ELEMENT * recCount;
			log("   %d entries, %d bytes.", recCount, size[0]);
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
			}

			dbFile.fclose();
			buf1 = fscanfS(dbIndex, buf1);
		}
		dbIndex.fclose();

		/* sort the help index */
		if (mode == DB_BOOT_HLP) {
			/* qsort(help_table, top_of_helpt, sizeof(struct help_index_element), hsort);
			 * (C's qsort is not stable; this one is.  Duplicated keywords keep file order.) */
			java.util.Arrays.sort(helpTable, 0, topOfHelpt, (x, y) -> hsort(x, y));
			topOfHelpt--;
		}
	}

	/* fscanf(db_index, "%s\n", buf1): on failure (EOF) buf1 keeps its old value, as in C */
	private static String fscanfS(CFile f, String old) {
		Scanf.Result r = f.fscanf("%s\n");
		return r.count >= 1 ? r.s(0) : old;
	}

	public static void discreteLoad(CFile fl, int mode, String filename) {
		int nr = -1, last;
		StringBuilder line = new StringBuilder();

		String[] modes = {"world", "mob", "obj"};

		for (;;) {
			/*
			 * we have to do special processing with the obj files because they have
			 * no end-of-record marker :(
			 */
			if (mode != DB_BOOT_OBJ || nr < 0)
				if (getLine(fl, line) == 0) {
					if (nr == -1) {
						log("SYSERR: %s file %s is empty!", modes[mode], filename);
					} else {
						log("SYSERR: Format error in %s after %s #%d\n"
							+ "...expecting a new %s, but file ended!\n"
							+ "(maybe the file is not terminated with '$'?)", filename,
							modes[mode], nr, modes[mode]);
					}
					exit(1);
				}
			if (at(line.toString(), 0) == '$')
				return;

			if (at(line.toString(), 0) == '#') {
				last = nr;
				Scanf.Result r = Scanf.sscanf(line.toString(), "#%d");
				if (r.count != 1) {
					log("SYSERR: Format error after %s #%d", modes[mode], last);
					exit(1);
				}
				nr = r.i(0);
				if (nr >= 99999)
					return;
				else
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
					}
			} else {
				log("SYSERR: Format error in %s file %s near %s #%d", modes[mode],
					filename, modes[mode], nr);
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
			if (islower(c))
				flags |= 1 << (c - 'a');
			else if (isupper(c))
				flags |= 1 << (26 + (c - 'A'));	/* int shift, exactly as in C (count masked to 5 bits) */

			if (!isdigit(c))
				isNum = false;
		}

		if (isNum)
			flags = atol(flag);

		return flags;
	}

	/* load the rooms */
	public static void parseRoom(CFile fl, int virtualNr) {
		int[] t = new int[10];
		int i;
		StringBuilder line = new StringBuilder();
		String flags, buf2, buf;
		ExtraDescrData newDescr;

		/* This really had better fit or there are other problems. */
		buf2 = Printf.format("room #%d", virtualNr);

		if (virtualNr < zoneTable[parseRoomZone].bot) {
			log("SYSERR: Room #%d is below zone %d.", virtualNr, parseRoomZone);
			exit(1);
		}
		while (virtualNr > zoneTable[parseRoomZone].top)
			if (++parseRoomZone > topOfZoneTable) {
				log("SYSERR: Room %d is outside of any zone.", virtualNr);
				exit(1);
			}
		RoomData room = world[parseRoomRoomNr];
		room.zone = parseRoomZone;
		room.number = virtualNr;
		room.name = freadString(fl, buf2);
		room.description = freadString(fl, buf2);

		if (getLine(fl, line) == 0) {
			log("SYSERR: Expecting roomflags/sector type of room #%d but file ended!",
				virtualNr);
			exit(1);
		}

		Scanf.Result r = Scanf.sscanf(line.toString(), " %d %s %d ");
		if (r.count != 3) {
			log("SYSERR: Format error in roomflags/sector type of room #%d",
				virtualNr);
			exit(1);
		}
		t[0] = r.i(0); flags = r.s(1); t[2] = r.i(2);
		/* t[0] is the zone number; ignored with the zone-file system */

		room.roomFlags = (int) asciiflagConv(flags);
		flags = Printf.format("object #%d", virtualNr);	/* sic: the C code says "object" here */
		checkBitvectorNames(room.roomFlags, roomBitsCount, flags, "room");

		room.sectorType = SectorType.fromValue(t[2]);

		room.func = null;
		room.contents = null;
		room.people = null;
		room.light = 0;	/* Zero light sources */

		for (i = 0; i < NUM_OF_DIRS; i++)
			room.dirOption[i] = null;

		room.exDescription = null;

		buf = Printf.format("SYSERR: Format error in room #%d (expecting D/E/S)", virtualNr);

		for (;;) {
			if (getLine(fl, line) == 0) {
				log("%s", buf);
				exit(1);
			}
			switch (at(line.toString(), 0)) {
			case 'D':
				setupDir(fl, parseRoomRoomNr, atoi(line.substring(1)));
				break;
			case 'E':
				newDescr = new ExtraDescrData();
				newDescr.keyword = freadString(fl, buf2);
				newDescr.description = freadString(fl, buf2);
				newDescr.next = room.exDescription;
				room.exDescription = newDescr;
				break;
			case 'S':			/* end of room */
				topOfWorld = parseRoomRoomNr++;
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

		world[room].dirOption[dir] = new RoomDirectionData();
		world[room].dirOption[dir].generalDescription = freadString(fl, buf2);
		world[room].dirOption[dir].keyword = freadString(fl, buf2);

		if (getLine(fl, line) == 0) {
			log("SYSERR: Format error, %s", buf2);
			exit(1);
		}
		Scanf.Result r = Scanf.sscanf(line.toString(), " %d %d %d ");
		if (r.count != 3) {
			log("SYSERR: Format error, %s", buf2);
			exit(1);
		}
		t[0] = r.i(0); t[1] = r.i(1); t[2] = r.i(2);
		if (t[0] == 1)
			world[room].dirOption[dir].flags(Flags.of(ExitFlag.ISDOOR));
		else if (t[0] == 2)
			world[room].dirOption[dir].flags(Flags.of(ExitFlag.ISDOOR, ExitFlag.PICKPROOF));
		else
			world[room].dirOption[dir].flags(Flags.none());

		world[room].dirOption[dir].key = t[1];
		world[room].dirOption[dir].toRoom = t[2];
	}

	/* make sure the start rooms exist & resolve their vnums to rnums */
	public static void checkStartRooms() {
		if ((rMortalStartRoom = realRoom(Config.mortalStartRoom)) == NOWHERE) {
			log("SYSERR:  Mortal start room does not exist.  Change in config.c.");
			exit(1);
		}
		if ((rImmortStartRoom = realRoom(Config.immortStartRoom)) == NOWHERE) {
			if (miniMud == 0)
				log("SYSERR:  Warning: Immort start room does not exist.  Change in config.c.");
			rImmortStartRoom = rMortalStartRoom;
		}
		if ((rFrozenStartRoom = realRoom(Config.frozenStartRoom)) == NOWHERE) {
			if (miniMud == 0)
				log("SYSERR:  Warning: Frozen start room does not exist.  Change in config.c.");
			rFrozenStartRoom = rMortalStartRoom;
		}
	}

	/* resolve all vnums into rnums in the world */
	public static void renumWorld() {
		int room, door;

		for (room = 0; room <= topOfWorld; room++)
			for (door = 0; door < NUM_OF_DIRS; door++)
				if (world[room].dirOption[door] != null)
					if (world[room].dirOption[door].toRoom != NOWHERE)
						world[room].dirOption[door].toRoom =
							realRoom(world[room].dirOption[door].toRoom);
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
		int a, b, c, olda, oldb, oldc;
		int zone;
		String buf;

		for (zone = 0; zone <= topOfZoneTable; zone++)
			for (cmdNo = 0; zoneTable[zone].cmd[cmdNo].command != 'S'; cmdNo++) {
				ResetCom ZCMD = zoneTable[zone].cmd[cmdNo];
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
					if (ZCMD.arg3 != NOWHERE)
						c = ZCMD.arg3 = realRoom(ZCMD.arg3);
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
				}
				if (a == NOWHERE || b == NOWHERE || c == NOWHERE) {
					if (miniMud == 0) {
						buf = Printf.format("Invalid vnum %d, cmd disabled",
							a == NOWHERE ? olda : b == NOWHERE ? oldb : oldc);
						logZoneError(zone, cmdNo, buf);
					}
					ZCMD.command = '*';
				}
			}
	}

	public static void parseSimpleMob(CFile mobF, int i, int nr) {
		int j;
		int[] t = new int[10];
		StringBuilder line = new StringBuilder();
		CharData mp = mobProto[i];

		mp.realAbils.str = 11;
		mp.realAbils.intel = 11;
		mp.realAbils.wis = 11;
		mp.realAbils.dex = 11;
		mp.realAbils.con = 11;
		mp.realAbils.cha = 11;

		if (getLine(mobF, line) == 0) {
			log("SYSERR: Format error in mob #%d, file ended after S flag!", nr);
			exit(1);
		}

		Scanf.Result r = Scanf.sscanf(line.toString(), " %d %d %d %dd%d+%d %dd%d+%d ");
		if (r.count != 9) {
			log("SYSERR: Format error in mob #%d, first line after S flag\n"
				+ "...expecting line of form '# # # #d#+# #d#+#'", nr);
			exit(1);
		}
		for (j = 0; j < 9; j++) t[j] = r.i(j);

		GET_LEVEL(mp, t[0]);
		GET_HITROLL(mp, 20 - t[1]);
		GET_AC(mp, 10 * t[2]);

		/* max hit = 0 is a flag that H, M, V is xdy+z */
		GET_MAX_HIT(mp, 0);
		GET_HIT(mp, t[3]);
		GET_MANA(mp, t[4]);
		GET_MOVE(mp, t[5]);

		GET_MAX_MANA(mp, 10);
		GET_MAX_MOVE(mp, 50);

		mp.mobSpecials.damnodice = t[6];
		mp.mobSpecials.damsizedice = t[7];
		GET_DAMROLL(mp, t[8]);

		if (getLine(mobF, line) == 0) {
			log("SYSERR: Format error in mob #%d, second line after S flag\n"
				+ "...expecting line of form '# #', but file ended!", nr);
			exit(1);
		}

		r = Scanf.sscanf(line.toString(), " %d %d ");
		if (r.count != 2) {
			log("SYSERR: Format error in mob #%d, second line after S flag\n"
				+ "...expecting line of form '# #'", nr);
			exit(1);
		}
		t[0] = r.i(0); t[1] = r.i(1);

		GET_GOLD(mp, t[0]);
		GET_EXP(mp, t[1]);

		if (getLine(mobF, line) == 0) {
			log("SYSERR: Format error in last line of mob #%d\n"
				+ "...expecting line of form '# # #', but file ended!", nr);
			exit(1);
		}

		r = Scanf.sscanf(line.toString(), " %d %d %d ");
		if (r.count != 3) {
			log("SYSERR: Format error in last line of mob #%d\n"
				+ "...expecting line of form '# # #'", nr);
			exit(1);
		}
		t[0] = r.i(0); t[1] = r.i(1); t[2] = r.i(2);

		GET_POS(mp, Position.fromValue(t[0]));
		GET_DEFAULT_POS(mp, Position.fromValue(t[1]));
		GET_SEX(mp, Sex.fromValue(t[2]));

		GET_CLASS(mp, CharClass.MAGIC_USER);
		GET_WEIGHT(mp, 200);
		GET_HEIGHT(mp, 198);

		/*
		 * these are now save applies; base save numbers for MOBs are now from
		 * the warrior save table.
		 */
		for (j = 0; j < 5; j++)
			GET_SAVE(mp, j, 0);
	}

	/*
	 * interpret_espec is the function that takes espec keywords and values
	 * and assigns the correct value to the mob as appropriate.  Adding new
	 * e-specs is absurdly easy -- just add a new CASE statement to this
	 * function!  No other changes need to be made anywhere in the code.
	 *
	 * CASE		: Requires a parameter through 'value'.
	 * BOOL_CASE	: Being specified at all is its value.
	 */
	private static int RANGE(int low, int high, int numArg) { return MAX(low, MIN(high, numArg)); }

	public static void interpretEspec(String keyword, String value, int i, int nr) {
		int numArg = 0;
		boolean matched = false;

		/*
		 * If there isn't a colon, there is no value.  While Boolean options are
		 * possible, we don't actually have any.  Feel free to make some.
		 */
		if (value != null)
			numArg = atoi(value);

		/* CASE(test): if (value && !matched && !str_cmp(keyword, test) && (matched = TRUE)) */
		if (value != null && !matched && strCmp(keyword, "BareHandAttack") == 0 && (matched = true)) {
			numArg = RANGE(0, 99, numArg);
			mobProto[i].mobSpecials.attackType = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Str") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.str = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "StrAdd") == 0 && (matched = true)) {
			numArg = RANGE(0, 100, numArg);
			mobProto[i].realAbils.strAdd = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Int") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.intel = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Wis") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.wis = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Dex") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.dex = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Con") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.con = numArg;
		}

		if (value != null && !matched && strCmp(keyword, "Cha") == 0 && (matched = true)) {
			numArg = RANGE(3, 25, numArg);
			mobProto[i].realAbils.cha = numArg;
		}

		if (!matched) {
			log("SYSERR: Warning: unrecognized espec keyword %s in mob #%d",
				keyword, nr);
		}
	}

	public static void parseEspec(String buf, int i, int nr) {
		String ptr = null;
		int colon = buf.indexOf(':');

		if (colon >= 0) {
			ptr = buf.substring(colon + 1);
			buf = buf.substring(0, colon);
			int k = 0;
			while (k < ptr.length() && isspace(ptr.charAt(k)))
				k++;
			ptr = ptr.substring(k);
		}
		interpretEspec(buf, ptr, i, nr);
	}

	public static void parseEnhancedMob(CFile mobF, int i, int nr) {
		StringBuilder line = new StringBuilder();

		parseSimpleMob(mobF, i, nr);

		while (getLine(mobF, line) != 0) {
			if (line.toString().equals("E"))	/* end of the enhanced section */
				return;
			else if (at(line.toString(), 0) == '#') {	/* we've hit the next mob, maybe? */
				log("SYSERR: Unterminated E section in mob #%d", nr);
				exit(1);
			} else
				parseEspec(line.toString(), i, nr);
		}

		log("SYSERR: Unexpected end of file reached after mob #%d", nr);
		exit(1);
	}

	public static void parseMobile(CFile mobF, int nr) {
		int i = parseMobileI;
		int j;
		StringBuilder line = new StringBuilder();
		String tmpptr;
		char letter;
		String f1, f2, buf2;
		int[] t = new int[10];
		CharData mp = mobProto[i];

		mobIndex[i].vnum = nr;
		mobIndex[i].number = 0;
		mobIndex[i].func = null;

		clearChar(mp);

		/*
		 * Mobiles should NEVER use anything in the 'player_specials' structure.
		 * The only reason we have every mob in the game share this copy of the
		 * structure is to save newbie coders from themselves. -gg 2/25/98
		 */
		mp.playerSpecials = dummyMob;
		buf2 = Printf.format("mob vnum %d", nr);

		/***** String data *****/
		mp.player.name = freadString(mobF, buf2);
		tmpptr = mp.player.shortDescr = freadString(mobF, buf2);
		if (tmpptr != null && !tmpptr.isEmpty())
			if (strCmp(Handler.fname(tmpptr), "a") == 0 || strCmp(Handler.fname(tmpptr), "an") == 0 ||
				strCmp(Handler.fname(tmpptr), "the") == 0)
				mp.player.shortDescr = LOWER(tmpptr.charAt(0)) + tmpptr.substring(1);
		mp.player.longDescr = freadString(mobF, buf2);
		mp.player.description = freadString(mobF, buf2);
		GET_TITLE(mp, null);

		/* *** Numeric data *** */
		if (getLine(mobF, line) == 0) {
			log("SYSERR: Format error after string section of mob #%d\n"
				+ "...expecting line of form '# # # {S | E}', but file ended!", nr);
			exit(1);
		}

		Scanf.Result r = Scanf.sscanf(line.toString(), "%s %s %d %c");
		if (r.count != 4) {
			log("SYSERR: Format error after string section of mob #%d\n"
				+ "...expecting line of form '# # # {S | E}'", nr);
			exit(1);
		}
		f1 = r.s(0); f2 = r.s(1); t[2] = r.i(2); letter = r.c(3);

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

		GET_ALIGNMENT(mp, t[2]);

		/* AGGR_TO_ALIGN is ignored if the mob is AGGRESSIVE. */
		if (mp.isMobFlagged(MobFlag.AGGRESSIVE) && mp.isMobFlagged(MobFlag.AGGR_GOOD, MobFlag.AGGR_EVIL, MobFlag.AGGR_NEUTRAL))
			log("SYSERR: Mob #%d both Aggressive and Aggressive_to_Alignment.", nr);

		switch (UPPER(letter)) {
		case 'S':	/* Simple monsters */
			parseSimpleMob(mobF, i, nr);
			break;
		case 'E':	/* Circle3 Enhanced monsters */
			parseEnhancedMob(mobF, i, nr);
			break;
		/* add new mob types here.. */
		default:
			log("SYSERR: Unsupported mob type '%c' in mob #%d", letter, nr);
			exit(1);
		}

		mp.affAbils = copyAbils(mp.realAbils);

		for (j = 0; j < NUM_WEARS; j++)
			mp.equipment[j] = null;

		mp.nr = i;
		mp.desc = null;

		topOfMobt = i++;
		parseMobileI = i;
	}

	/* struct assignment: mob_proto[i].aff_abils = mob_proto[i].real_abils; */
	public static CharAbilityData copyAbils(CharAbilityData s) {
		CharAbilityData d = new CharAbilityData();
		d.str = s.str; d.strAdd = s.strAdd; d.intel = s.intel; d.wis = s.wis; d.dex = s.dex; d.con = s.con; d.cha = s.cha;
		return d;
	}

	/* read all objects from obj file; generate index and prototypes */
	public static String parseObject(CFile objF, int nr) {
		int i = parseObjectI;
		StringBuilder line = new StringBuilder(parseObjectLine);
		int[] t = new int[10];
		int j, retval;
		String tmpptr;
		String f1, f2, buf2;
		ExtraDescrData newDescr;
		ObjData op = objProto[i];

		objIndex[i].vnum = nr;
		objIndex[i].number = 0;
		objIndex[i].func = null;

		clearObject(op);
		op.itemNumber = i;

		buf2 = Printf.format("object #%d", nr);

		/* *** string data *** */
		if ((op.name = freadString(objF, buf2)) == null) {
			log("SYSERR: Null obj name or format error at or near %s", buf2);
			exit(1);
		}
		tmpptr = op.shortDescription = freadString(objF, buf2);
		if (tmpptr != null && !tmpptr.isEmpty())
			if (strCmp(Handler.fname(tmpptr), "a") == 0 || strCmp(Handler.fname(tmpptr), "an") == 0 ||
				strCmp(Handler.fname(tmpptr), "the") == 0)
				op.shortDescription = LOWER(tmpptr.charAt(0)) + tmpptr.substring(1);

		tmpptr = op.description = freadString(objF, buf2);
		if (tmpptr != null && !tmpptr.isEmpty())
			op.description = CAP(tmpptr);
		op.actionDescription = freadString(objF, buf2);

		/* *** numeric data *** */
		if (getLine(objF, line) == 0) {
			log("SYSERR: Expecting first numeric line of %s, but file ended!", buf2);
			exit(1);
		}
		Scanf.Result r = Scanf.sscanf(line.toString(), " %d %s %s");
		if ((retval = r.count) != 3) {
			log("SYSERR: Format error in first numeric line (expecting 3 args, got %d), %s", retval, buf2);
			exit(1);
		}
		t[0] = r.i(0); f1 = r.s(1); f2 = r.s(2);

		/* Object flags checked in check_object(). */
		GET_OBJ_TYPE(op, ItemType.fromValue(t[0]));
		op.extraFlags(Flags.fromBits((int) asciiflagConv(f1)));
		op.wearFlags(Flags.fromBits((int) asciiflagConv(f2)));

		if (getLine(objF, line) == 0) {
			log("SYSERR: Expecting second numeric line of %s, but file ended!", buf2);
			exit(1);
		}
		r = Scanf.sscanf(line.toString(), "%d %d %d %d");
		if ((retval = r.count) != 4) {
			log("SYSERR: Format error in second numeric line (expecting 4 args, got %d), %s", retval, buf2);
			exit(1);
		}
		GET_OBJ_VAL(op, 0, r.i(0));
		GET_OBJ_VAL(op, 1, r.i(1));
		GET_OBJ_VAL(op, 2, r.i(2));
		GET_OBJ_VAL(op, 3, r.i(3));

		if (getLine(objF, line) == 0) {
			log("SYSERR: Expecting third numeric line of %s, but file ended!", buf2);
			exit(1);
		}
		r = Scanf.sscanf(line.toString(), "%d %d %d");
		if ((retval = r.count) != 3) {
			log("SYSERR: Format error in third numeric line (expecting 3 args, got %d), %s", retval, buf2);
			exit(1);
		}
		GET_OBJ_WEIGHT(op, r.i(0));
		GET_OBJ_COST(op, r.i(1));
		GET_OBJ_RENT(op, r.i(2));

		/* check to make sure that weight of containers exceeds curr. quantity */
		if (GET_OBJ_TYPE(op) == ItemType.DRINKCON || GET_OBJ_TYPE(op) == ItemType.FOUNTAIN) {
			if (GET_OBJ_WEIGHT(op) < GET_OBJ_VAL(op, 1))
				GET_OBJ_WEIGHT(op, GET_OBJ_VAL(op, 1) + 5);
		}

		/* *** extra descriptions and affect fields *** */

		for (j = 0; j < MAX_OBJ_AFFECT; j++) {
			op.affected[j].location = ApplyType.NONE;
			op.affected[j].modifier = 0;
		}

		buf2 = buf2 + ", after numeric constants\n"
			+ "...expecting 'E', 'A', '$', or next object number";
		j = 0;

		for (;;) {
			if (getLine(objF, line) == 0) {
				log("SYSERR: Format error in %s", buf2);
				exit(1);
			}
			switch (at(line.toString(), 0)) {
			case 'E':
				newDescr = new ExtraDescrData();
				newDescr.keyword = freadString(objF, buf2);
				newDescr.description = freadString(objF, buf2);
				newDescr.next = op.exDescription;
				op.exDescription = newDescr;
				break;
			case 'A':
				if (j >= MAX_OBJ_AFFECT) {
					log("SYSERR: Too many A fields (%d max), %s", MAX_OBJ_AFFECT, buf2);
					exit(1);
				}
				if (getLine(objF, line) == 0) {
					log("SYSERR: Format error in 'A' field, %s\n"
						+ "...expecting 2 numeric constants but file ended!", buf2);
					exit(1);
				}

				r = Scanf.sscanf(line.toString(), " %d %d ");
				if ((retval = r.count) != 2) {
					log("SYSERR: Format error in 'A' field, %s\n"
						+ "...expecting 2 numeric arguments, got %d\n"
						+ "...offending line: '%s'", buf2, retval, line);
					exit(1);
				}
				op.affected[j].location = ApplyType.fromValue(r.i(0));
				op.affected[j].modifier = r.i(1);
				j++;
				break;
			case '$':
			case '#':
				checkObject(op);
				topOfObjt = i++;
				parseObjectI = i;
				parseObjectLine = line.toString();
				return line.toString();
			default:
				log("SYSERR: Format error in (%c): %s", at(line.toString(), 0), buf2);
				exit(1);
			}
		}
	}

	/* load the zone table and command tables */
	public static void loadZones(CFile fl, String zonename) {
		int zone = loadZonesZone;
		int cmdNo, numOfCmds = 0, lineNum = 0, tmp, error;
		StringBuilder buf = new StringBuilder();
		String ptr, zname, buf2;
		ZoneData Z = zoneTable[zone];

		zname = strlcpyCopy(zonename, READ_SIZE);

		/* Skip first 3 lines lest we mistake the zone name for a command. */
		for (tmp = 0; tmp < 3; tmp++)
			getLine(fl, buf);

		/*  More accurate count. Previous was always 4 or 5 too high. -gg 2001/1/17
		 *  Note that if a new zone command is added to reset_zone(), this string
		 *  will need to be updated to suit. - ae.
		 */
		while (getLine(fl, buf) != 0)
			if ((strchrIn("MOPGERD", at(buf.toString(), 0)) && at(buf.toString(), 1) == ' ')
				|| (at(buf.toString(), 0) == 'S' && at(buf.toString(), 1) == 0))
				numOfCmds++;

		fl.rewind();

		if (numOfCmds == 0) {
			log("SYSERR: %s is empty!", zname);
			exit(1);
		} else {
			Z.cmd = new ResetCom[numOfCmds];
			for (int k = 0; k < numOfCmds; k++) Z.cmd[k] = new ResetCom();
		}

		lineNum += getLine(fl, buf);

		Scanf.Result r = Scanf.sscanf(buf.toString(), "#%hd");
		if (r.count != 1) {
			log("SYSERR: Format error in %s, line %d", zname, lineNum);
			exit(1);
		}
		Z.number = r.i(0);
		buf2 = Printf.format("beginning of zone #%d", Z.number);

		lineNum += getLine(fl, buf);
		String nm = buf.toString();
		int tilde = nm.indexOf('~');
		if (tilde >= 0)	/* take off the '~' if it's there */
			nm = nm.substring(0, tilde);
		Z.name = nm;

		lineNum += getLine(fl, buf);
		r = Scanf.sscanf(buf.toString(), " %hd %hd %d %d ");
		if (r.count != 4) {
			log("SYSERR: Format error in numeric constant line of %s", zname);
			exit(1);
		}
		Z.bot = r.i(0); Z.top = r.i(1); Z.lifespan = r.i(2); Z.resetMode = r.i(3);
		if (Z.bot > Z.top) {
			log("SYSERR: Zone %d bottom (%d) > top (%d).", Z.number, Z.bot, Z.top);
			exit(1);
		}

		cmdNo = 0;

		for (;;) {
			if ((tmp = getLine(fl, buf)) == 0) {
				log("SYSERR: Format error in %s - premature end of file", zname);
				exit(1);
			}
			lineNum += tmp;
			ptr = skipSpaces(buf.toString());
			ResetCom ZCMD = Z.cmd[cmdNo];

			if ((ZCMD.command = at(ptr, 0)) == '*')
				continue;

			ptr = ptr.isEmpty() ? ptr : ptr.substring(1);

			if (ZCMD.command == 'S' || ZCMD.command == '$') {
				ZCMD.command = 'S';
				break;
			}
			error = 0;
			tmp = 0;
			if (!strchrIn("MOEPD", ZCMD.command) || ZCMD.command == 0 && false) {	/* a 3-arg command */
				r = Scanf.sscanf(ptr, " %d %d %d ");
				if (r.v.size() > 0) tmp = r.i(0);
				if (r.v.size() > 1) ZCMD.arg1 = r.i(1);
				if (r.v.size() > 2) ZCMD.arg2 = r.i(2);
				if (r.count != 3)
					error = 1;
			} else {
				r = Scanf.sscanf(ptr, " %d %d %d %d ");
				if (r.v.size() > 0) tmp = r.i(0);
				if (r.v.size() > 1) ZCMD.arg1 = r.i(1);
				if (r.v.size() > 2) ZCMD.arg2 = r.i(2);
				if (r.v.size() > 3) ZCMD.arg3 = r.i(3);
				if (r.count != 4)
					error = 1;
			}

			ZCMD.ifFlag = tmp != 0;

			if (error != 0) {
				log("SYSERR: Format error in %s, line %d: '%s'", zname, lineNum, buf);
				exit(1);
			}
			ZCMD.line = lineNum;
			cmdNo++;
		}

		if (numOfCmds != cmdNo + 1) {
			log("SYSERR: Zone command count mismatch for %s. Estimated: %d, Actual: %d", zname, numOfCmds, cmdNo + 1);
			exit(1);
		}

		topOfZoneTable = zone++;
		loadZonesZone = zone;
	}

	public static void getOneLine(CFile fl, StringBuilder buf) {
		String s = fl.fgets(READ_SIZE);
		if (s == null) {
			log("SYSERR: error reading help file: not terminated with $?");
			exit(1);
		}

		buf.setLength(0);
		buf.append(s, 0, s.length() - 1);	/* take off the trailing \n */
	}

	public static void freeHelp() {
		if (helpTable == null)
			return;

		helpTable = null;
		topOfHelpt = 0;
	}

	public static void loadHelp(CFile fl) {
		final int ENTRY_SIZE = 32384;	/* char entry[32384] */
		StringBuilder key = new StringBuilder(), nextKey = new StringBuilder(), line = new StringBuilder();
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
				int room = ENTRY_SIZE - entry.length();	/* strlcpy(entry + entrylen, line, sizeof(entry) - entrylen) */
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

				String cut = entry.length() > ENTRY_SIZE - truncmsg.length() - 1
					? entry.substring(0, ENTRY_SIZE - truncmsg.length() - 1) : entry.toString();
				entry.setLength(0);
				entry.append(cut).append(truncmsg);

				keysize = key.length() - 2;
				log("SYSERR: Help entry exceeded buffer space: %.*s", keysize, key);

				/* If we ran out of buffer space, eat the rest of the entry. */
				while (at(line.toString(), 0) != '#')
					getOneLine(fl, line);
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
				helpTable[topOfHelpt++] = el;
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

		for (i = 0; i < NUM_WEARS; i++)
			GET_EQ(ch, i, null);

		ch.followers = null;
		ch.master = null;
		IN_ROOM(ch, NOWHERE);
		ch.carrying = null;
		ch.next = null;
		ch.nextFighting = null;
		ch.nextInRoom = null;
		FIGHTING(ch, null);
		ch.charSpecials.position = Position.STANDING;
		ch.mobSpecials.defaultPos = Position.STANDING;
		ch.charSpecials.carryWeight = 0;
		ch.charSpecials.carryItems = 0;

		if (GET_HIT(ch) <= 0)
			GET_HIT(ch, 1);
		if (GET_MOVE(ch) <= 0)
			GET_MOVE(ch, 1);
		if (GET_MANA(ch) <= 0)
			GET_MANA(ch, 1);

		GET_LAST_TELL(ch, NOBODY);
	}

	/* memset(x, 0, sizeof(*x)): copy every field from a freshly constructed instance */
	private static void memset0(Object dst, Object fresh) {
		try {
			for (java.lang.reflect.Field f : dst.getClass().getDeclaredFields()) {
				if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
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

		IN_ROOM(ch, NOWHERE);
		GET_PFILEPOS(ch, -1);
		ch.nr = NOBODY;	/* GET_MOB_RNUM(ch) = NOBODY */
		GET_WAS_IN(ch, NOWHERE);
		GET_POS(ch, Position.STANDING);
		ch.mobSpecials.defaultPos = Position.STANDING;

		GET_AC(ch, 100);		/* Basic Armor */
		if (ch.points.maxMana < 100)
			ch.points.maxMana = 100;
	}

	public static void clearObject(ObjData obj) {
		memset0(obj, new ObjData());

		obj.itemNumber = NOTHING;
		obj.inRoom = NOWHERE;
		obj.wornOn = NOWHERE;
	}

	/* returns the real number of the room with given virtual number */
	public static int realRoom(int vnum) {
		int bot, top, mid;

		bot = 0;
		top = topOfWorld;

		/* perform binary search on world-table */
		for (;;) {
			mid = (bot + top) / 2;

			if (world[mid].number == vnum)
				return mid;
			if (bot >= top)
				return NOWHERE;
			if (world[mid].number > vnum)
				top = mid - 1;
			else
				bot = mid + 1;
		}
	}

	/* returns the real number of the monster with given virtual number */
	public static int realMobile(int vnum) {
		int bot, top, mid;

		bot = 0;
		top = topOfMobt;

		/* perform binary search on mob-table */
		for (;;) {
			mid = (bot + top) / 2;

			if (mobIndex[mid].vnum == vnum)
				return mid;
			if (bot >= top)
				return NOBODY;
			if (mobIndex[mid].vnum > vnum)
				top = mid - 1;
			else
				bot = mid + 1;
		}
	}

	/* returns the real number of the object with given virtual number */
	public static int realObject(int vnum) {
		int bot, top, mid;

		bot = 0;
		top = topOfObjt;

		/* perform binary search on obj-table */
		for (;;) {
			mid = (bot + top) / 2;

			if (objIndex[mid].vnum == vnum)
				return mid;
			if (bot >= top)
				return NOTHING;
			if (objIndex[mid].vnum > vnum)
				top = mid - 1;
			else
				bot = mid + 1;
		}
	}

	/* returns the real number of the zone with given virtual number */
	public static int realZone(int vnum) {
		int bot, top, mid;

		bot = 0;
		top = topOfZoneTable;

		/* perform binary search on zone-table */
		for (;;) {
			mid = (bot + top) / 2;

			if (zoneTable[mid].number == vnum)
				return mid;
			if (bot >= top)
				return NOWHERE;
			if (zoneTable[mid].number > vnum)
				top = mid - 1;
			else
				bot = mid + 1;
		}
	}

	public static void logZoneError(int zone, int cmdNo, String message) {
		ResetCom ZCMD = zoneTable[zone].cmd[cmdNo];
		mudlog(NRM, LVL_GOD, TRUE, "SYSERR: zone file: %s", message);
		mudlog(NRM, LVL_GOD, TRUE, "SYSERR: ...offending cmd: '%c' cmd in zone #%d, line %d",
			ZCMD.command, zoneTable[zone].number, ZCMD.line);
	}

	/*
	 * Extend later to include more checks.
	 *
	 * TODO: Add checks for unknown bitvectors.
	 */
	public static int checkObject(ObjData obj) {
		String objname;
		boolean error = false;

		if (GET_OBJ_WEIGHT(obj) < 0 && (error = true))
			log("SYSERR: Object #%d (%s) has negative weight (%d).",
				GET_OBJ_VNUM(obj), obj.shortDescription, GET_OBJ_WEIGHT(obj));

		if (GET_OBJ_RENT(obj) < 0 && (error = true))
			log("SYSERR: Object #%d (%s) has negative cost/day (%d).",
				GET_OBJ_VNUM(obj), obj.shortDescription, GET_OBJ_RENT(obj));

		objname = Printf.format("Object #%d (%s)", GET_OBJ_VNUM(obj), obj.shortDescription);
		error |= checkBitvectorNames(obj.wearFlags().bits(), wearBitsCount, objname, "object wear") != 0;
		error |= checkBitvectorNames(obj.extraFlags().bits(), extraBitsCount, objname, "object extra") != 0;
		error |= checkBitvectorNames(obj.affectFlags().bits(), affectedBitsCount, objname, "object affect") != 0;

		switch (GET_OBJ_TYPE(obj)) {
		case DRINKCON:
		{
			int space = obj.name.lastIndexOf(' ');
			String onealias = strlcpyCopy(space >= 0 ? obj.name.substring(space + 1) : obj.name, MAX_INPUT_LENGTH);

			if (searchBlock(onealias, drinknames, TRUE) < 0 && (error = true))
				log("SYSERR: Object #%d (%s) doesn't have drink type as last alias. (%s)",
					GET_OBJ_VNUM(obj), obj.shortDescription, obj.name);
		}
		/* Fall through. */
		case FOUNTAIN:
			if (GET_OBJ_VAL(obj, 1) > GET_OBJ_VAL(obj, 0) && (error = true))
				log("SYSERR: Object #%d (%s) contains (%d) more than maximum (%d).",
					GET_OBJ_VNUM(obj), obj.shortDescription,
					GET_OBJ_VAL(obj, 1), GET_OBJ_VAL(obj, 0));
			break;
		case SCROLL:
		case POTION:
			error |= checkObjectLevel(obj, 0) != 0;
			error |= checkObjectSpellNumber(obj, 1) != 0;
			error |= checkObjectSpellNumber(obj, 2) != 0;
			error |= checkObjectSpellNumber(obj, 3) != 0;
			break;
		case WAND:
		case STAFF:
			error |= checkObjectLevel(obj, 0) != 0;
			error |= checkObjectSpellNumber(obj, 3) != 0;
			if (GET_OBJ_VAL(obj, 2) > GET_OBJ_VAL(obj, 1) && (error = true))
				log("SYSERR: Object #%d (%s) has more charges (%d) than maximum (%d).",
					GET_OBJ_VNUM(obj), obj.shortDescription,
					GET_OBJ_VAL(obj, 2), GET_OBJ_VAL(obj, 1));
			break;
		}

		return error ? 1 : 0;
	}

	public static int checkObjectSpellNumber(ObjData obj, int val) {
		boolean error = false;
		String spellname;

		if (GET_OBJ_VAL(obj, val) == -1)	/* i.e.: no spell */
			return 0;

		/*
		 * Check for negative spells, spells beyond the top define, and any
		 * spell which is actually a skill.
		 */
		if (GET_OBJ_VAL(obj, val) < 0)
			error = true;
		if (GET_OBJ_VAL(obj, val) > Spells.TOP_SPELL_DEFINE)
			error = true;
		if (GET_OBJ_VAL(obj, val) > Spells.MAX_SPELLS && GET_OBJ_VAL(obj, val) <= MAX_SKILLS)
			error = true;
		if (error)
			log("SYSERR: Object #%d (%s) has out of range spell #%d.",
				GET_OBJ_VNUM(obj), obj.shortDescription, GET_OBJ_VAL(obj, val));

		if (Comm.scheck != 0)		/* Spell names don't exist in syntax check mode. */
			return error ? 1 : 0;

		/* Now check for unnamed spells. */
		spellname = SpellParser.skillName(GET_OBJ_VAL(obj, val));

		if ((spellname == SpellParser.unusedSpellname || strCmp("UNDEFINED", spellname) == 0) && (error = true))
			log("SYSERR: Object #%d (%s) uses '%s' spell #%d.",
				GET_OBJ_VNUM(obj), obj.shortDescription, spellname,
				GET_OBJ_VAL(obj, val));

		return error ? 1 : 0;
	}

	public static int checkObjectLevel(ObjData obj, int val) {
		boolean error = false;

		if ((GET_OBJ_VAL(obj, val) < 0 || GET_OBJ_VAL(obj, val) > LVL_IMPL) && (error = true))
			log("SYSERR: Object #%d (%s) has out of range level #%d.",
				GET_OBJ_VNUM(obj), obj.shortDescription, GET_OBJ_VAL(obj, val));

		return error ? 1 : 0;
	}

	public static int checkBitvectorNames(long bits, int namecount, String whatami, String whatbits) {
		int flagnum;
		boolean error = false;

		/* See if any bits are set above the ones we know about. */
		if (Long.compareUnsigned(bits, (~0L >>> (64 - namecount))) <= 0)
			return 0;

		for (flagnum = namecount; flagnum < 64; flagnum++)
			if (((1 << flagnum) & bits) != 0) {	/* int shift, as in C */
				log("SYSERR: %s has unknown %s flag, bit %d (0 through %d known).", whatami, whatbits, flagnum, namecount - 1);
				error = true;
			}

		return error ? 1 : 0;
	}

	/*
	 * read a string (terminated by '~') from the file; returns null for an empty string.
	 */
	public static String freadString(CFile fl, String error) {
		StringBuilder buf = new StringBuilder();
		String tmp;
		int done = 0, length = 0, templength;

		do {
			if ((tmp = fl.fgets(512)) == null) {
				log("SYSERR: fread_string: format error at or near %s", error);
				exit(1);
			}
			/* If there is a '~', end the string; else put an "\r\n" over the '\n'. */
			int point = tmp.indexOf('~');
			if (point >= 0) {
				tmp = tmp.substring(0, point);
				done = 1;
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
		} while (done == 0);

		/* allocate space for the new string and copy it */
		return buf.length() != 0 ? buf.toString() : null;
	}

	public static int fileToStringAlloc(String name, StrRef buf) {
		int temppage;
		StringBuilder temp = new StringBuilder();
		DescriptorData inUse;

		for (inUse = descriptorList; inUse != null; inUse = inUse.next)
			if (inUse.showstrVector != null && inUse.showstrVector[0] == buf.get())
				return -1;

		/* Lets not free() what used to be there unless we succeeded. */
		if (fileToString(name, temp) < 0)
			return -1;

		for (inUse = descriptorList; inUse != null; inUse = inUse.next) {
			if (inUse.showstrCount == 0 || inUse.showstrVector[0] != buf.get())
				continue;

			/* Let's be nice and leave them at the page they were on. */
			temppage = inUse.showstrPage;
			Modify.paginateString((inUse.showstrHead = inUse.showstrVector[0]), inUse);
			inUse.showstrPage = temppage;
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

		for (;;) {
			if ((tmp = fl.fgets(READ_SIZE)) == null)	/* EOF check */
				break;
			if ((len = tmp.length()) > 0)
				tmp = tmp.substring(0, len - 1); /* take off the trailing \n */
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
*  procedures for resetting, both play-time and boot-time	 	 *
*************************************************************************/

	public static int vnumMobile(String searchname, CharData ch) {
		int nr, found = 0;

		for (nr = 0; nr <= topOfMobt; nr++)
			if (Handler.isname(searchname, mobProto[nr].player.name) != 0)
				Comm.sendToChar(ch, "%3d. [%5d] %s\r\n", ++found, mobIndex[nr].vnum, mobProto[nr].player.shortDescr);

		return found;
	}

	public static int vnumObject(String searchname, CharData ch) {
		int nr, found = 0;

		for (nr = 0; nr <= topOfObjt; nr++)
			if (Handler.isname(searchname, objProto[nr].name) != 0)
				Comm.sendToChar(ch, "%3d. [%5d] %s\r\n", ++found, objIndex[nr].vnum, objProto[nr].shortDescription);

		return found;
	}

	/* create a character, and add it to the char list */
	public static CharData createChar() {
		CharData ch = new CharData();
		clearChar(ch);
		ch.next = characterList;
		characterList = ch;

		return ch;
	}

	/* struct assignment *dst = *src for CharData (shallow, like C) */
	private static void structAssign(Object dst, Object src) {
		try {
			for (java.lang.reflect.Field f : dst.getClass().getDeclaredFields()) {
				if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
				f.setAccessible(true);
				f.set(dst, f.get(src));
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	/* create a new mobile from a prototype */
	public static CharData readMobile(int nr, int type) { /* and mob_rnum */
		int i;
		CharData mob;

		if (type == VIRTUAL) {
			if ((i = realMobile(nr)) == NOBODY) {
				log("WARNING: Mobile vnum %d does not exist in database.", nr);
				return null;
			}
		} else
			i = nr;

		mob = new CharData();
		clearChar(mob);
		/*
		 * *mob = mob_proto[i]: C copies the whole struct, so nested structs
		 * (player, points, abilities, specials) are copied by value.
		 */
		copyChar(mob, mobProto[i]);
		mob.next = characterList;
		characterList = mob;

		if (mob.points.maxHit == 0) {
			mob.points.maxHit = dice(mob.points.hit, mob.points.mana) +
				mob.points.move;
		} else
			mob.points.maxHit = randNumber(mob.points.hit, mob.points.mana);

		mob.points.hit = mob.points.maxHit;
		mob.points.mana = mob.points.maxMana;
		mob.points.move = mob.points.maxMove;

		mob.player.time.birth = time(0);
		mob.player.time.played = 0;
		mob.player.time.logon = time(0);

		mobIndex[i].number++;

		return mob;
	}

	/* *dst = *src for a char_data: nested structs are value-copied, pointers shared */
	private static void copyChar(CharData dst, CharData src) {
		structAssign(dst, src);
		dst.player = new CharPlayerData();
		structAssign(dst.player, src.player);
		dst.player.time = new TimeData();
		structAssign(dst.player.time, src.player.time);
		dst.realAbils = copyAbils(src.realAbils);
		dst.affAbils = copyAbils(src.affAbils);
		dst.points = new CharPointData();
		structAssign(dst.points, src.points);
		dst.charSpecials = new CharSpecialData();
		structAssign(dst.charSpecials, src.charSpecials);
		dst.charSpecials.saved = new CharSpecialDataSaved();
		structAssign(dst.charSpecials.saved, src.charSpecials.saved);
		dst.charSpecials.saved.applySavingThrow = src.charSpecials.saved.applySavingThrow.clone();
		dst.mobSpecials = new MobSpecialData();
		structAssign(dst.mobSpecials, src.mobSpecials);
		dst.equipment = src.equipment.clone();
	}

	/* create an object, and add it to the object list */
	public static ObjData createObj() {
		ObjData obj = new ObjData();
		clearObject(obj);
		obj.next = objectList;
		objectList = obj;

		return obj;
	}

	/* create a new object from a prototype */
	public static ObjData readObject(int nr, int type) { /* and obj_rnum */
		ObjData obj;
		int i = type == VIRTUAL ? realObject(nr) : nr;

		if (i == NOTHING || i > topOfObjt) {
			log("Object (%c) %d does not exist in database.", type == VIRTUAL ? 'V' : 'R', nr);
			return null;
		}

		obj = new ObjData();
		clearObject(obj);
		/* *obj = obj_proto[i]: value copy of obj_flags and affected[] */
		structAssign(obj, objProto[i]);
		obj.objFlags = new ObjFlagData();
		structAssign(obj.objFlags, objProto[i].objFlags);
		obj.objFlags.value = objProto[i].objFlags.value.clone();
		obj.affected = new ObjAffectedType[MAX_OBJ_AFFECT];
		for (int k = 0; k < MAX_OBJ_AFFECT; k++) {
			obj.affected[k] = new ObjAffectedType();
			obj.affected[k].location = objProto[i].affected[k].location;
			obj.affected[k].modifier = objProto[i].affected[k].modifier;
		}
		obj.next = objectList;
		objectList = obj;

		objIndex[i].number++;

		return obj;
	}

	public static final int ZO_DEAD = 999;
	private static int zoneUpdateTimer = 0;	/* static int timer */

	/* update zone ages, queue for reset if necessary, and dequeue when possible */
	public static void zoneUpdate() {
		int i;
		ResetQElement updateU, temp;

		/* jelson 10/22/92 */
		if (((++zoneUpdateTimer * PULSE_ZONE) / PASSES_PER_SEC) >= 60) {
			/* one minute has passed */
			/*
			 * NOT accurate unless PULSE_ZONE is a multiple of PASSES_PER_SEC or a
			 * factor of 60
			 */

			zoneUpdateTimer = 0;

			/* since one minute has passed, increment zone ages */
			for (i = 0; i <= topOfZoneTable; i++) {
				if (zoneTable[i].age < zoneTable[i].lifespan &&
					zoneTable[i].resetMode != 0)
					zoneTable[i].age++;

				if (zoneTable[i].age >= zoneTable[i].lifespan &&
					zoneTable[i].age < ZO_DEAD && zoneTable[i].resetMode != 0) {
					/* enqueue zone */

					updateU = new ResetQElement();

					updateU.zoneToReset = i;
					updateU.next = null;

					if (resetQ.head == null)
						resetQ.head = resetQ.tail = updateU;
					else {
						resetQ.tail.next = updateU;
						resetQ.tail = updateU;
					}

					zoneTable[i].age = ZO_DEAD;
				}
			}
		}	/* end - one minute has passed */

		/* dequeue zones (if possible) and reset */
		/* this code is executed every 10 seconds (i.e. PULSE_ZONE) */
		for (updateU = resetQ.head; updateU != null; updateU = updateU.next)
			if (zoneTable[updateU.zoneToReset].resetMode == 2 ||
				isEmpty(updateU.zoneToReset) != 0) {
				resetZone(updateU.zoneToReset);
				mudlog(CMP, LVL_GOD, FALSE, "Auto zone reset: %s", zoneTable[updateU.zoneToReset].name);
				/* dequeue */
				if (updateU == resetQ.head)
					resetQ.head = resetQ.head.next;
				else {
					for (temp = resetQ.head; temp.next != updateU;
						temp = temp.next)
						;

					if (updateU.next == null)
						resetQ.tail = temp;

					temp.next = updateU.next;
				}

				break;
			}
	}

	/* execute the reset command table of a given zone */
	public static void resetZone(int zone) {
		int cmdNo, lastCmd = 0;
		CharData mob = null;
		ObjData obj, objTo;
		ResetCom ZCMD;

		for (cmdNo = 0; (ZCMD = zoneTable[zone].cmd[cmdNo]).command != 'S'; cmdNo++) {

			if (ZCMD.ifFlag && lastCmd == 0)
				continue;

			/*  This is the list of actual zone commands.  If any new
			 *  zone commands are added to the game, be certain to update
			 *  the list of commands in load_zone() so that the counting
			 *  will still be correct. - ae.
			 */
			switch (ZCMD.command) {
			case '*':			/* ignore command */
				lastCmd = 0;
				break;

			case 'M':			/* read a mobile */
				if (mobIndex[ZCMD.arg1].number < ZCMD.arg2) {
					mob = readMobile(ZCMD.arg1, REAL);
					Handler.charToRoom(mob, ZCMD.arg3);
					lastCmd = 1;
				} else
					lastCmd = 0;
				break;

			case 'O':			/* read an object */
				if (objIndex[ZCMD.arg1].number < ZCMD.arg2) {
					if (ZCMD.arg3 != NOWHERE) {
						obj = readObject(ZCMD.arg1, REAL);
						Handler.objToRoom(obj, ZCMD.arg3);
						lastCmd = 1;
					} else {
						obj = readObject(ZCMD.arg1, REAL);
						obj.inRoom = NOWHERE;
						lastCmd = 1;
					}
				} else
					lastCmd = 0;
				break;

			case 'P':			/* object to object */
				if (objIndex[ZCMD.arg1].number < ZCMD.arg2) {
					obj = readObject(ZCMD.arg1, REAL);
					if ((objTo = Handler.getObjNum(ZCMD.arg3)) == null) {
						logZoneError(zone, cmdNo, "target obj not found, command disabled");
						lastCmd = 0;
						ZCMD.command = '*';
						break;
					}
					Handler.objToObj(obj, objTo);
					lastCmd = 1;
				} else
					lastCmd = 0;
				break;

			case 'G':			/* obj_to_char */
				if (mob == null) {
					logZoneError(zone, cmdNo, "attempt to give obj to non-existant mob, command disabled");
					lastCmd = 0;
					ZCMD.command = '*';
					break;
				}
				if (objIndex[ZCMD.arg1].number < ZCMD.arg2) {
					obj = readObject(ZCMD.arg1, REAL);
					Handler.objToChar(obj, mob);
					lastCmd = 1;
				} else
					lastCmd = 0;
				break;

			case 'E':			/* object to equipment list */
				if (mob == null) {
					logZoneError(zone, cmdNo, "trying to equip non-existant mob, command disabled");
					lastCmd = 0;
					ZCMD.command = '*';
					break;
				}
				if (objIndex[ZCMD.arg1].number < ZCMD.arg2) {
					if (ZCMD.arg3 < 0 || ZCMD.arg3 >= NUM_WEARS) {
						logZoneError(zone, cmdNo, "invalid equipment pos number");
						lastCmd = 0;
					} else {
						obj = readObject(ZCMD.arg1, REAL);
						Handler.equipChar(mob, obj, WearPosition.fromValue(ZCMD.arg3));
						lastCmd = 1;
					}
				} else
					lastCmd = 0;
				break;

			case 'R': /* rem obj from room */
				if ((obj = Handler.getObjInListNum(ZCMD.arg2, world[ZCMD.arg1].contents)) != null)
					Handler.extractObj(obj);
				lastCmd = 1;
				break;

			case 'D':			/* set state of door */
				if (ZCMD.arg2 < 0 || ZCMD.arg2 >= NUM_OF_DIRS ||
					(world[ZCMD.arg1].dirOption[ZCMD.arg2] == null)) {
					logZoneError(zone, cmdNo, "door does not exist, command disabled");
					lastCmd = 0;
					ZCMD.command = '*';
				} else {
					RoomDirectionData dd = world[ZCMD.arg1].dirOption[ZCMD.arg2];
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
					}
				}
				lastCmd = 1;
				break;

			default:
				logZoneError(zone, cmdNo, "unknown cmd in reset table; cmd disabled");
				lastCmd = 0;
				ZCMD.command = '*';
				break;
			}
		}

		zoneTable[zone].age = 0;
	}

	/* for use in reset_zone; return TRUE if zone 'nr' is free of PC's  */
	public static int isEmpty(int zoneNr) {
		DescriptorData i;

		for (i = descriptorList; i != null; i = i.next) {
			if (STATE(i) != ConnectionState.PLAYING)
				continue;
			if (IN_ROOM(i.character) == NOWHERE)
				continue;
			if (GET_LEVEL(i.character) >= LVL_IMMORT)
				continue;
			if (world[IN_ROOM(i.character)].zone != zoneNr)
				continue;

			return 0;
		}

		return 1;
	}

	/* release memory allocated for a char struct (Java: only the side effects remain) */
	public static void freeChar(CharData ch) {
		/* player_specials, strings and the struct itself are garbage collected */
		while (ch.affected != null)
			Handler.affectRemove(ch, ch.affected);

		if (ch.desc != null)
			ch.desc.character = null;
	}

	/* release memory allocated for an obj struct (Java: garbage collected) */
	public static void freeObj(ObjData obj) {
	}

	/*************************************************************************
	*  stuff related to the save/load player system				 *
	*************************************************************************/

	public static long getPtableByName(String name) {
		int i;

		for (i = 0; i <= topOfPTable; i++)
			if (strCmp(playerTable[i].name, name) == 0)
				return i;

		return -1;
	}

	public static long getIdByName(String name) {
		int i;

		for (i = 0; i <= topOfPTable; i++)
			if (strCmp(playerTable[i].name, name) == 0)
				return playerTable[i].id;

		return -1;
	}

	public static String getNameById(long id) {
		int i;

		for (i = 0; i <= topOfPTable; i++)
			if (playerTable[i].id == id)
				return playerTable[i].name;

		return null;
	}

	/* Load a char, TRUE if loaded, FALSE if not */
	public static int loadChar(String name, CharFileU charElement) {
		int playerI;

		if ((playerI = (int) getPtableByName(name)) >= 0) {
			playerFl.fseek((long) playerI * CharFileU.SIZE, CFile.SEEK_SET);
			byte[] raw = new byte[CharFileU.SIZE];
			playerFl.fread(raw, 0, CharFileU.SIZE);
			copyCharFileU(charElement, CharFileU.read(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0));
			return playerI;
		} else
			return -1;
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

		if (IS_NPC(ch) || ch.desc == null || GET_PFILEPOS(ch) < 0)
			return;

		charToStore(ch, st);

		st.host = strlcpyCopy(ch.desc.host, HOST_LENGTH + 1);	/* strncpy(st.host, ..., HOST_LENGTH) + NUL */

		byte[] raw = new byte[CharFileU.SIZE];
		st.write(java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN), 0);
		playerFl.fseek((long) GET_PFILEPOS(ch) * CharFileU.SIZE, CFile.SEEK_SET);
		playerFl.fwrite(raw, 0, CharFileU.SIZE);
	}

	/* a value copy of a flat struct (arrays cloned) -- C struct assignment */
	@SuppressWarnings("unchecked")
	private static <T> T structCopy(T src) {
		try {
			T d = (T) src.getClass().getDeclaredConstructor().newInstance();
			for (java.lang.reflect.Field f : src.getClass().getDeclaredFields()) {
				if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
				f.setAccessible(true);
				Object v = f.get(src);
				if (v != null && v.getClass().isArray()) {
					if (v instanceof int[]) v = ((int[]) v).clone();
					else if (v instanceof boolean[]) v = ((boolean[]) v).clone();
					else if (v instanceof byte[]) v = ((byte[]) v).clone();
					else if (v instanceof long[]) v = ((long[]) v).clone();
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
		if (ch.playerSpecials == null)
			ch.playerSpecials = new PlayerSpecialData();

		GET_SEX(ch, Sex.fromValue(st.sex));
		GET_CLASS(ch, CharClass.fromValue(st.chclass));
		GET_LEVEL(ch, st.level);

		ch.player.shortDescr = null;
		ch.player.longDescr = null;
		ch.player.title = st.title;
		ch.player.description = st.description;

		ch.player.hometown = st.hometown;
		ch.player.time.birth = st.birth;
		ch.player.time.played = st.played;
		ch.player.time.logon = time(0);

		ch.player.weight = st.weight;
		ch.player.height = st.height;

		ch.realAbils = structCopy(st.abilities);
		ch.affAbils = structCopy(st.abilities);
		ch.points = structCopy(st.points);
		ch.charSpecials.saved = structCopy(st.charSpecialsSaved);
		ch.playerSpecials.saved = structCopy(st.playerSpecialsSaved);
		POOFIN(ch, null);
		POOFOUT(ch, null);
		GET_LAST_TELL(ch, NOBODY);

		if (ch.points.maxMana < 100)
			ch.points.maxMana = 100;

		ch.charSpecials.carryWeight = 0;
		ch.charSpecials.carryItems = 0;
		ch.points.armor = 100;
		ch.points.hitroll = 0;
		ch.points.damroll = 0;

		ch.player.name = st.name;
		ch.player.passwd = strlcpyCopy(st.pwd, chPasswdSize());

		/* Add all spell effects */
		for (i = 0; i < MAX_AFFECT; i++) {
			if (st.affected[i].type != 0)
				Handler.affectToChar(ch, st.affected[i]);
		}

		/*
		 * If you're not poisioned and you've been away for more than an hour of
		 * real time, we'll set your HMV back to full
		 */

		if (!ch.isAffectFlagged(AffectFlag.POISON) &&
			time(0) - st.lastLogon >= SECS_PER_REAL_HOUR) {
			GET_HIT(ch, GET_MAX_HIT(ch));
			GET_MOVE(ch, GET_MAX_MOVE(ch));
			GET_MANA(ch, GET_MAX_MANA(ch));
		}
	}				/* store_to_char */

	/* sizeof(ch->player.passwd): char passwd[MAX_PWD_LENGTH + 1] */
	private static int chPasswdSize() { return MAX_PWD_LENGTH + 1; }

	/* copy vital data from a players char-structure to the file structure */
	public static void charToStore(CharData ch, CharFileU st) {
		int i;
		AffectedType af;
		ObjData[] charEq = new ObjData[NUM_WEARS];

		/* Unaffect everything a character can be affected by */

		for (i = 0; i < NUM_WEARS; i++) {
			if (GET_EQ(ch, i) != null)
				charEq[i] = Handler.unequipChar(ch, WearPosition.fromValue(i));
			else
				charEq[i] = null;
		}

		for (af = ch.affected, i = 0; i < MAX_AFFECT; i++) {
			if (af != null) {
				st.affected[i] = structCopy(af);
				st.affected[i].next = null;
				af = af.next;
			} else {
				st.affected[i] = new AffectedType();	/* Zero signifies not used */
			}
		}

		/*
		 * remove the affections so that the raw values are stored; otherwise the
		 * effects are doubled when the char logs back in.
		 */

		while (ch.affected != null)
			Handler.affectRemove(ch, ch.affected);

		if ((i >= MAX_AFFECT) && af != null && af.next != null)
			log("SYSERR: WARNING: OUT OF STORE ROOM FOR AFFECTED TYPES!!!");

		ch.affAbils = structCopy(ch.realAbils);

		st.birth = ch.player.time.birth;
		st.played = ch.player.time.played;
		st.played += (int) (time(0) - ch.player.time.logon);
		st.lastLogon = time(0);

		ch.player.time.played = st.played;
		ch.player.time.logon = time(0);

		st.hometown = ch.player.hometown;
		st.weight = GET_WEIGHT(ch);
		st.height = GET_HEIGHT(ch);
		st.sex = GET_SEX(ch).value();
		st.chclass = GET_CLASS(ch).value();
		st.level = GET_LEVEL(ch);
		st.abilities = structCopy(ch.realAbils);
		st.points = structCopy(ch.points);
		st.charSpecialsSaved = structCopy(ch.charSpecials.saved);
		st.playerSpecialsSaved = structCopy(ch.playerSpecials.saved);

		st.points.armor = 100;
		st.points.hitroll = 0;
		st.points.damroll = 0;

		if (GET_TITLE(ch) != null)
			st.title = strlcpyCopy(GET_TITLE(ch), MAX_TITLE_LENGTH);
		else
			st.title = "";

		if (ch.player.description != null) {
			if (ch.player.description.length() >= EXDSCR_LENGTH) {
				log("SYSERR: char_to_store: %s's description length: %d, max: %d! "
					+ "Truncated.", GET_PC_NAME(ch), ch.player.description.length(),
					EXDSCR_LENGTH);
				ch.player.description = ch.player.description.substring(0, EXDSCR_LENGTH - 3) + "\r\n";
			}
			st.description = ch.player.description;
		} else
			st.description = "";

		st.name = GET_NAME(ch);
		st.pwd = GET_PASSWD(ch);

		/* add spell and eq affections back in now */
		for (i = 0; i < MAX_AFFECT; i++) {
			if (st.affected[i].type != 0)
				Handler.affectToChar(ch, st.affected[i]);
		}

		for (i = 0; i < NUM_WEARS; i++) {
			if (charEq[i] != null)
				Handler.equipChar(ch, charEq[i], WearPosition.fromValue(i));
		}
	}				/* Char to store */

	public static void saveEtext(CharData ch) {
		/* this will be really cool soon */
	}

	/*
	 * Create a new entry in the in-memory index table for the player file.
	 * If the name already exists, by overwriting a deleted character, then
	 * we re-use the old position.
	 */
	public static int createEntry(String name) {
		int i, pos;

		if (topOfPTable == -1) {	/* no table */
			playerTable = new PlayerIndexElement[1];
			playerTable[0] = new PlayerIndexElement();
			pos = topOfPTable = 0;
		} else if ((pos = (int) getPtableByName(name)) == -1) {	/* new name */
			i = ++topOfPTable + 1;

			playerTable = java.util.Arrays.copyOf(playerTable, i);
			playerTable[i - 1] = new PlayerIndexElement();
			pos = topOfPTable;
		}

		/* copy lowercase equivalent of name to table field */
		StringBuilder lc = new StringBuilder();
		for (i = 0; i < name.length(); i++)
			lc.append(LOWER(name.charAt(i)));
		playerTable[pos].name = lc.toString();

		return pos;
	}

	/* initialize a new character only if class is set */
	public static void initChar(CharData ch) {
		int i;

		/* create a player_special structure */
		if (ch.playerSpecials == null)
			ch.playerSpecials = new PlayerSpecialData();

		/* *** if this is our first player --- he be God *** */
		if (topOfPTable == 0) {
			GET_LEVEL(ch, LVL_IMPL);
			GET_EXP(ch, 7000000);

			/* The implementor never goes through do_start(). */
			GET_MAX_HIT(ch, 500);
			GET_MAX_MANA(ch, 100);
			GET_MAX_MOVE(ch, 82);
			GET_HIT(ch, GET_MAX_HIT(ch));
			GET_MANA(ch, GET_MAX_MANA(ch));
			GET_MOVE(ch, GET_MAX_MOVE(ch));
		}

		Limits.setTitle(ch, null);
		ch.player.shortDescr = null;
		ch.player.longDescr = null;
		ch.player.description = null;

		ch.player.time.birth = time(0);
		ch.player.time.logon = time(0);
		ch.player.time.played = 0;

		GET_HOME(ch, 1);
		GET_AC(ch, 100);

		for (i = 0; i < MAX_TONGUE; i++)
			GET_TALK(ch, i, false);

		/*
		 * make favors for sex -- or in English, we bias the height and weight of the
		 * character depending on what gender they've chosen for themselves. While it
		 * is possible to have a tall, heavy female it's not as likely as a male.
		 *
		 * Height is in centimeters. Weight is in pounds.  The only place they're
		 * ever printed (in stock code) is SPELL_IDENTIFY.
		 */
		if (GET_SEX(ch) == Sex.MALE) {
			GET_WEIGHT(ch, randNumber(120, 180));
			GET_HEIGHT(ch, randNumber(160, 200)); /* 5'4" - 6'8" */
		} else {
			GET_WEIGHT(ch, randNumber(100, 160));
			GET_HEIGHT(ch, randNumber(150, 180)); /* 5'0" - 6'0" */
		}

		if ((i = (int) getPtableByName(GET_NAME(ch))) != -1) {
			GET_IDNUM(ch, ++topIdnum);
			playerTable[i].id = GET_IDNUM(ch);
		} else
			log("SYSERR: init_char: Character '%s' not found in player table.", GET_NAME(ch));

		for (i = 1; i <= MAX_SKILLS; i++) {
			if (GET_LEVEL(ch) < LVL_IMPL)
				SET_SKILL(ch, i, 0);
			else
				SET_SKILL(ch, i, 100);
		}

		ch.affectFlags(Flags.fromBits(0));

		for (i = 0; i < 5; i++)
			GET_SAVE(ch, i, 0);

		ch.realAbils.intel = 25;
		ch.realAbils.wis = 25;
		ch.realAbils.dex = 25;
		ch.realAbils.str = 25;
		ch.realAbils.strAdd = 100;
		ch.realAbils.con = 25;
		ch.realAbils.cha = 25;

		for (i = 0; i < 3; i++)
			GET_COND(ch, i, (GET_LEVEL(ch) == LVL_IMPL ? -1 : 24));

		GET_LOADROOM(ch, NOWHERE);
	}

	public static void doReboot(CharData ch, String argument, int cmd, int subcmd) {
		StringBuilder arg = new StringBuilder();

		oneArgument(argument, arg);
		String a = arg.toString();

		if (strCmp(a, "all") == 0 || (a.length() > 0 && a.charAt(0) == '*')) {
			if (fileToStringAlloc(GREETINGS_FILE, StrRef.of(() -> GREETINGS, v -> GREETINGS = v)) == 0)
				GREETINGS = pruneCrlf(GREETINGS);
			fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> wizlist, v -> wizlist = v));
			fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> immlist, v -> immlist = v));
			fileToStringAlloc(NEWS_FILE, StrRef.of(() -> news, v -> news = v));
			fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> credits, v -> credits = v));
			fileToStringAlloc(MOTD_FILE, StrRef.of(() -> motd, v -> motd = v));
			fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> imotd, v -> imotd = v));
			fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> help, v -> help = v));
			fileToStringAlloc(INFO_FILE, StrRef.of(() -> info, v -> info = v));
			fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> policies, v -> policies = v));
			fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> handbook, v -> handbook = v));
			fileToStringAlloc(BACKGROUND_FILE, StrRef.of(() -> background, v -> background = v));
		} else if (strCmp(a, "wizlist") == 0)
			fileToStringAlloc(WIZLIST_FILE, StrRef.of(() -> wizlist, v -> wizlist = v));
		else if (strCmp(a, "immlist") == 0)
			fileToStringAlloc(IMMLIST_FILE, StrRef.of(() -> immlist, v -> immlist = v));
		else if (strCmp(a, "news") == 0)
			fileToStringAlloc(NEWS_FILE, StrRef.of(() -> news, v -> news = v));
		else if (strCmp(a, "credits") == 0)
			fileToStringAlloc(CREDITS_FILE, StrRef.of(() -> credits, v -> credits = v));
		else if (strCmp(a, "motd") == 0)
			fileToStringAlloc(MOTD_FILE, StrRef.of(() -> motd, v -> motd = v));
		else if (strCmp(a, "imotd") == 0)
			fileToStringAlloc(IMOTD_FILE, StrRef.of(() -> imotd, v -> imotd = v));
		else if (strCmp(a, "help") == 0)
			fileToStringAlloc(HELP_PAGE_FILE, StrRef.of(() -> help, v -> help = v));
		else if (strCmp(a, "info") == 0)
			fileToStringAlloc(INFO_FILE, StrRef.of(() -> info, v -> info = v));
		else if (strCmp(a, "policy") == 0)
			fileToStringAlloc(POLICIES_FILE, StrRef.of(() -> policies, v -> policies = v));
		else if (strCmp(a, "handbook") == 0)
			fileToStringAlloc(HANDBOOK_FILE, StrRef.of(() -> handbook, v -> handbook = v));
		else if (strCmp(a, "background") == 0)
			fileToStringAlloc(BACKGROUND_FILE, StrRef.of(() -> background, v -> background = v));
		else if (strCmp(a, "greetings") == 0) {
			if (fileToStringAlloc(GREETINGS_FILE, StrRef.of(() -> GREETINGS, v -> GREETINGS = v)) == 0)
				GREETINGS = pruneCrlf(GREETINGS);
		} else if (strCmp(a, "xhelp") == 0) {
			if (helpTable != null)
				freeHelp();
			indexBoot(DB_BOOT_HLP);
		} else {
			Comm.sendToChar(ch, "Unknown reload option.\r\n");
			return;
		}

		Comm.sendToChar(ch, "%s", Config.OK);
	}
}
