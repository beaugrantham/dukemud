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

import static com.dukemud.Ban.MAX_INVALID_NAMES;
import static com.dukemud.House.MAX_HOUSES;
import static com.dukemud.Structs.MAX_MESSAGES;

import com.dukemud.Db.HelpIndexElement;
import com.dukemud.Db.PlayerIndexElement;
import com.dukemud.Db.ResetQType;
import com.dukemud.Db.ZoneData;
import com.dukemud.House.HouseControlRec;
import com.dukemud.act.ActSocial;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.IndexData;
import com.dukemud.model.MessageList;
import com.dukemud.model.ObjData;
import com.dukemud.model.PlayerSpecialData;
import com.dukemud.model.RoomData;
import com.dukemud.model.TimeInfoData;
import com.dukemud.model.WeatherData;

/**
 * All the mutable state of one running game: the global variables of db.c/db.h (the world, the
 * lists of characters and objects, the index tables and prototypes, the zone table, the player
 * table, the boot options, the text files, the time and weather, the descriptor list). The one
 * running game is {@link Game#game}.
 */
public final class GameState {
  public RoomData[] world = null; /* array of rooms  */
  public int topOfWorld = 0; /* ref to top element of world  */

  public CharData characterList = null; /* global linked list of chars  */

  public IndexData[] mobIndex; /* index table for mobile file  */
  public CharData[] mobProto; /* prototypes for mobs  */
  public int topOfMobt = 0; /* top of mobile index table  */

  public ObjData objectList = null; /* global linked list of objs  */
  public IndexData[] objIndex; /* index table for object file  */
  public ObjData[] objProto; /* prototypes for objs  */
  public int topOfObjt = 0; /* top of object index table  */

  public ZoneData[] zoneTable; /* zone table  */
  public int topOfZoneTable = 0; /* top element of zone tab  */
  public MessageList[] fightMessages = new MessageList[MAX_MESSAGES]; /* fighting messages  */

  public PlayerIndexElement[] playerTable = null; /* index to plr file  */
  public CFile playerFl = null; /* file desc of player file  */
  public int topOfPTable = 0; /* ref to top of table  */
  public long topIdnum = 0; /* highest idnum in use  */

  public boolean noMail = false; /* mail disabled?  */
  public boolean miniMud = false; /* mini-mud mode?  */
  public boolean noRentCheck = false; /* skip rent check on boot?  */
  public long bootTime = 0; /* time of mud boot  */
  public int circleRestrict = 0; /* level of game restriction  */
  public int rMortalStartRoom; /* rnum of mortal start room  */
  public int rImmortStartRoom; /* rnum of immort start room  */
  public int rFrozenStartRoom; /* rnum of frozen start room  */

  public String credits = null; /* game credits  */
  public String news = null; /* mud news  */
  public String motd = null; /* message of the day - mortals */
  public String imotd = null; /* message of the day - immorts */
  public String GREETINGS = null; /* opening credits screen */
  public String help = null; /* help screen  */
  public String info = null; /* info page  */
  public String wizlist = null; /* list of higher gods  */
  public String immlist = null; /* list of peon gods  */
  public String background = null; /* background story  */
  public String handbook = null; /* handbook for new immortals  */
  public String policies = null; /* policies page  */

  public HelpIndexElement[] helpTable = null; /* the help table  */
  public int topOfHelpt = 0; /* top of help index table  */

  public TimeInfoData timeInfo = new TimeInfoData(); /* the infomation about the time    */
  public WeatherData weatherInfo = new WeatherData(); /* the infomation about the weather */
  public PlayerSpecialData dummyMob = new PlayerSpecialData(); /* dummy spec area for mobs */
  public ResetQType resetQ = new ResetQType(); /* queue of zones to be reset  */

  public DescriptorData descriptorList; /* master desc list (db.h extern; defined in comm.c) */

  /*
   * ---- state of the other files (comm.c, fight.c, handler.c, shop.c, mail.c, house.c, ban.c,
   * act.social.c, olc.c, utils.c) ----
   */
  public boolean noSpecials = false; /* Suppress ass. of special routines */
  public boolean scheck = false; /* for syntax checking mode */
  public int bufLargecount = 0; /* # of large buffers which exist */
  public int bufOverflows = 0; /* # of overflows of output */
  public int bufSwitches = 0; /* # of switches from small to large buf */
  public int circleShutdown = 0; /* clean shutdown */
  public int circleReboot = 0; /* reboot the game after a shutdown */
  public int maxPlayers = 0; /* max descriptors available */
  public volatile int tics = 0; /* for extern checkpointing */
  public boolean rereadWizlist = false; /* signal: SIGUSR1 */
  public boolean emergencyUnban = false; /* signal: SIGUSR2 */
  public CharData combatList = null; /* head of l-list of fighting chars */
  public CharData nextCombatList = null;
  public int extractionsPending = 0;
  public Shop.ShopData[] shopIndex;
  public int topShop = -1;
  public Mail.MailIndexType mailIndex = null; /* list of recs in the mail file  */
  public Mail.PositionListType freeList = null; /* list of free positions in file */
  public long fileEndPos = 0; /* length of file */
  public House.HouseControlRec[] houseControl = new HouseControlRec[MAX_HOUSES];
  public int numOfHouses = 0;
  public Db.BanListElement banList = null;
  public String[] invalidList = new String[MAX_INVALID_NAMES];
  public int numInvalid = 0;
  public ActSocial.SocialMessg[] socMessList;
  public CharData olcCh;
  public java.io.PrintStream logfile = System.err;

  /* ---- the C "static" locals (of functions and files) that keep their value between calls ---- */
  public int listTop = -1;
  public boolean genBoardLoaded = false; /* static int loaded */
  public String kingPath;
  public int kingPathIndex;
  public boolean kingMove = false;
  public int lastDesc = 0; /* static int last_desc in new_descriptor() */
  public int minsSinceCrashsave = 0; /* static in heartbeat() */
  public int parseRoomRoomNr = 0;
  public int parseRoomZone = 0;
  public int parseMobileI = 0;
  public int parseObjectI = 0;
  public String parseObjectLine = "";
  public int loadZonesZone = 0;
  public int zoneUpdateTimer = 0; /* static int timer */
  public Command snarlCmd; /* static local in aggressive_mob_on_a_leash */
  public String mayorPath = null;
  public int mayorPathIndex;
  public boolean mayorMove = false;
  public Command cityguardSpitSocial; /* static int spit_social */
  public Graph.BfsQueueStruct queueHead = null;
  public Graph.BfsQueueStruct queueTail = null;
}
