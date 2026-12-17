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

import static com.dukemud.Db.*;
import static com.dukemud.Structs.*;

/**
 * All the mutable state of one running game: the global variables of db.c/db.h (the world, the
 * lists of characters and objects, the index tables and prototypes, the zone table, the player
 * table, the boot options, the text files, the time and weather, the descriptor list).
 * The one running game is {@link Game#game}.
 */
public final class GameState {
	public RoomData[] world = null;		/* array of rooms		 */
	public int topOfWorld = 0;		/* ref to top element of world	 */

	public CharData characterList = null;	/* global linked list of chars	 */

	public IndexData[] mobIndex;		/* index table for mobile file	 */
	public CharData[] mobProto;		/* prototypes for mobs		 */
	public int topOfMobt = 0;		/* top of mobile index table	 */

	public ObjData objectList = null;	/* global linked list of objs	 */
	public IndexData[] objIndex;		/* index table for object file	 */
	public ObjData[] objProto;		/* prototypes for objs		 */
	public int topOfObjt = 0;		/* top of object index table	 */

	public ZoneData[] zoneTable;		/* zone table			 */
	public int topOfZoneTable = 0;	/* top element of zone tab	 */
	public MessageList[] fightMessages = new MessageList[MAX_MESSAGES];	/* fighting messages	 */

	public PlayerIndexElement[] playerTable = null;	/* index to plr file	 */
	public CFile playerFl = null;		/* file desc of player file	 */
	public int topOfPTable = 0;		/* ref to top of table		 */
	public long topIdnum = 0;		/* highest idnum in use		 */

	public int noMail = 0;			/* mail disabled?		 */
	public int miniMud = 0;			/* mini-mud mode?		 */
	public int noRentCheck = 0;		/* skip rent check on boot?	 */
	public long bootTime = 0;		/* time of mud boot		 */
	public int circleRestrict = 0;		/* level of game restriction	 */
	public int rMortalStartRoom;		/* rnum of mortal start room	 */
	public int rImmortStartRoom;		/* rnum of immort start room	 */
	public int rFrozenStartRoom;		/* rnum of frozen start room	 */

	public String credits = null;		/* game credits			 */
	public String news = null;		/* mud news			 */
	public String motd = null;		/* message of the day - mortals */
	public String imotd = null;		/* message of the day - immorts */
	public String GREETINGS = null;		/* opening credits screen	*/
	public String help = null;		/* help screen			 */
	public String info = null;		/* info page			 */
	public String wizlist = null;		/* list of higher gods		 */
	public String immlist = null;		/* list of peon gods		 */
	public String background = null;		/* background story		 */
	public String handbook = null;		/* handbook for new immortals	 */
	public String policies = null;		/* policies page		 */

	public HelpIndexElement[] helpTable = null;	/* the help table	 */
	public int topOfHelpt = 0;		/* top of help index table	 */

	public TimeInfoData timeInfo = new TimeInfoData();	/* the infomation about the time    */
	public WeatherData weatherInfo = new WeatherData();	/* the infomation about the weather */
	public PlayerSpecialData dummyMob = new PlayerSpecialData();	/* dummy spec area for mobs	*/
	public ResetQType resetQ = new ResetQType();	/* queue of zones to be reset	 */

	public DescriptorData descriptorList;	/* master desc list (db.h extern; defined in comm.c) */
}
