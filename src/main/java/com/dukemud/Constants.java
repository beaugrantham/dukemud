// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): constants.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: constants.c                                   Part of CircleMUD *
// *  Usage: Numeric and string contants used by the MUD                     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import com.dukemud.Structs.*;

/**
 * Port of CircleMUD 3.1 constants.h / constants.c.
 * (Tables generated mechanically from constants.c.)
 */
public final class Constants {
	private Constants() {}

	public static final String circlemudVersion = "DukeMUD, version 1.0";

	/* strings corresponding to ordinals/bitvectors in structs.h ***********/

	public static final String[] dirs = {
		"north",
		"east",
		"south",
		"west",
		"up",
		"down",
		"\n"
	};

	public static final String[] roomBits = {
		"DARK",
		"DEATH",
		"NO_MOB",
		"INDOORS",
		"PEACEFUL",
		"SOUNDPROOF",
		"NO_TRACK",
		"NO_MAGIC",
		"TUNNEL",
		"PRIVATE",
		"GODROOM",
		"HOUSE",
		"HCRSH",
		"ATRIUM",
		"OLC",
		"*",
		"\n"
	};

	public static final String[] exitBits = {
		"DOOR",
		"CLOSED",
		"LOCKED",
		"PICKPROOF",
		"\n"
	};

	public static final String[] sectorTypes = {
		"Inside",
		"City",
		"Field",
		"Forest",
		"Hills",
		"Mountains",
		"Water (Swim)",
		"Water (No Swim)",
		"In Flight",
		"Underwater",
		"\n"
	};

	public static final String[] genders = {
		"neutral",
		"male",
		"female",
		"\n"
	};

	public static final String[] positionTypes = {
		"Dead",
		"Mortally wounded",
		"Incapacitated",
		"Stunned",
		"Sleeping",
		"Resting",
		"Sitting",
		"Fighting",
		"Standing",
		"\n"
	};

	public static final String[] playerBits = {
		"KILLER",
		"THIEF",
		"FROZEN",
		"DONTSET",
		"WRITING",
		"MAILING",
		"CSH",
		"SITEOK",
		"NOSHOUT",
		"NOTITLE",
		"DELETED",
		"LOADRM",
		"NO_WIZL",
		"NO_DEL",
		"INVST",
		"CRYO",
		"DEAD",
		"\n"
	};

	public static final String[] actionBits = {
		"SPEC",
		"SENTINEL",
		"SCAVENGER",
		"ISNPC",
		"AWARE",
		"AGGR",
		"STAY-ZONE",
		"WIMPY",
		"AGGR_EVIL",
		"AGGR_GOOD",
		"AGGR_NEUTRAL",
		"MEMORY",
		"HELPER",
		"NO_CHARM",
		"NO_SUMMN",
		"NO_SLEEP",
		"NO_BASH",
		"NO_BLIND",
		"DEAD",
		"\n"
	};

	public static final String[] preferenceBits = {
		"BRIEF",
		"COMPACT",
		"DEAF",
		"NO_TELL",
		"D_HP",
		"D_MANA",
		"D_MOVE",
		"AUTOEX",
		"NO_HASS",
		"QUEST",
		"SUMN",
		"NO_REP",
		"LIGHT",
		"C1",
		"C2",
		"NO_WIZ",
		"L1",
		"L2",
		"NO_AUC",
		"NO_GOS",
		"NO_GTZ",
		"RMFLG",
		"\n"
	};

	public static final String[] affectedBits = {
		"BLIND",
		"INVIS",
		"DET-ALIGN",
		"DET-INVIS",
		"DET-MAGIC",
		"SENSE-LIFE",
		"WATWALK",
		"SANCT",
		"GROUP",
		"CURSE",
		"INFRA",
		"POISON",
		"PROT-EVIL",
		"PROT-GOOD",
		"SLEEP",
		"NO_TRACK",
		"UNUSED",
		"UNUSED",
		"SNEAK",
		"HIDE",
		"UNUSED",
		"CHARM",
		"\n"
	};

	public static final String[] connectedTypes = {
		"Playing",
		"Disconnecting",
		"Get name",
		"Confirm name",
		"Get password",
		"Get new PW",
		"Confirm new PW",
		"Select sex",
		"Select class",
		"Reading MOTD",
		"Main Menu",
		"Get descript.",
		"Changing PW 1",
		"Changing PW 2",
		"Changing PW 3",
		"Self-Delete 1",
		"Self-Delete 2",
		"Disconnecting",
		"\n"
	};

	public static final String[] wearWhere = {
		"<used as light>      ",
		"<worn on finger>     ",
		"<worn on finger>     ",
		"<worn around neck>   ",
		"<worn around neck>   ",
		"<worn on body>       ",
		"<worn on head>       ",
		"<worn on legs>       ",
		"<worn on feet>       ",
		"<worn on hands>      ",
		"<worn on arms>       ",
		"<worn as shield>     ",
		"<worn about body>    ",
		"<worn about waist>   ",
		"<worn around wrist>  ",
		"<worn around wrist>  ",
		"<wielded>            ",
		"<held>               "
	};

	public static final String[] equipmentTypes = {
		"Used as light",
		"Worn on right finger",
		"Worn on left finger",
		"First worn around Neck",
		"Second worn around Neck",
		"Worn on body",
		"Worn on head",
		"Worn on legs",
		"Worn on feet",
		"Worn on hands",
		"Worn on arms",
		"Worn as shield",
		"Worn about body",
		"Worn around waist",
		"Worn around right wrist",
		"Worn around left wrist",
		"Wielded",
		"Held",
		"\n"
	};

	public static final String[] itemTypes = {
		"UNDEFINED",
		"LIGHT",
		"SCROLL",
		"WAND",
		"STAFF",
		"WEAPON",
		"FIRE WEAPON",
		"MISSILE",
		"TREASURE",
		"ARMOR",
		"POTION",
		"WORN",
		"OTHER",
		"TRASH",
		"TRAP",
		"CONTAINER",
		"NOTE",
		"LIQ CONTAINER",
		"KEY",
		"FOOD",
		"MONEY",
		"PEN",
		"BOAT",
		"FOUNTAIN",
		"\n"
	};

	public static final String[] wearBits = {
		"TAKE",
		"FINGER",
		"NECK",
		"BODY",
		"HEAD",
		"LEGS",
		"FEET",
		"HANDS",
		"ARMS",
		"SHIELD",
		"ABOUT",
		"WAIST",
		"WRIST",
		"WIELD",
		"HOLD",
		"\n"
	};

	public static final String[] extraBits = {
		"GLOW",
		"HUM",
		"NO_RENT",
		"NO_DONATE",
		"NO_INVIS",
		"INVISIBLE",
		"MAGIC",
		"NO_DROP",
		"BLESS",
		"ANTI_GOOD",
		"ANTI_EVIL",
		"ANTI_NEUTRAL",
		"ANTI_MAGE",
		"ANTI_CLERIC",
		"ANTI_THIEF",
		"ANTI_WARRIOR",
		"NO_SELL",
		"\n"
	};

	public static final String[] applyTypes = {
		"NONE",
		"STR",
		"DEX",
		"INT",
		"WIS",
		"CON",
		"CHA",
		"CLASS",
		"LEVEL",
		"AGE",
		"CHAR_WEIGHT",
		"CHAR_HEIGHT",
		"MAXMANA",
		"MAXHIT",
		"MAXMOVE",
		"GOLD",
		"EXP",
		"ARMOR",
		"HITROLL",
		"DAMROLL",
		"SAVING_PARA",
		"SAVING_ROD",
		"SAVING_PETRI",
		"SAVING_BREATH",
		"SAVING_SPELL",
		"\n"
	};

	public static final String[] containerBits = {
		"CLOSEABLE",
		"PICKPROOF",
		"CLOSED",
		"LOCKED",
		"\n"
	};

	public static final String[] drinks = {
		"water",
		"beer",
		"wine",
		"ale",
		"dark ale",
		"whisky",
		"lemonade",
		"firebreather",
		"local speciality",
		"slime mold juice",
		"milk",
		"tea",
		"coffee",
		"blood",
		"salt water",
		"clear water",
		"\n"
	};

	public static final String[] drinknames = {
		"water",
		"beer",
		"wine",
		"ale",
		"ale",
		"whisky",
		"lemonade",
		"firebreather",
		"local",
		"juice",
		"milk",
		"tea",
		"coffee",
		"blood",
		"salt",
		"water",
		"\n"
	};

	public static final int[][] drinkAff = {
		{0, 1, 10},
		{3, 2, 5},
		{5, 2, 5},
		{2, 2, 5},
		{1, 2, 5},
		{6, 1, 4},
		{0, 1, 8},
		{10, 0, 0},
		{3, 3, 3},
		{0, 4, -8},
		{0, 3, 6},
		{0, 1, 6},
		{0, 1, 6},
		{0, 2, -1},
		{0, 1, -2},
		{0, 0, 13}
	};

	public static final String[] colorLiquid = {
		"clear",
		"brown",
		"clear",
		"brown",
		"dark",
		"golden",
		"red",
		"green",
		"clear",
		"light green",
		"white",
		"brown",
		"black",
		"red",
		"clear",
		"crystal clear",
		"\n"
	};

	public static final String[] fullness = {
		"less than half ",
		"about half ",
		"more than half ",
		""
	};

	public static final StrAppType[] strApp = {
		new StrAppType(-5, -4, 0, 0),
		new StrAppType(-5, -4, 3, 1),
		new StrAppType(-3, -2, 3, 2),
		new StrAppType(-3, -1, 10, 3),
		new StrAppType(-2, -1, 25, 4),
		new StrAppType(-2, -1, 55, 5),
		new StrAppType(-1, 0, 80, 6),
		new StrAppType(-1, 0, 90, 7),
		new StrAppType(0, 0, 100, 8),
		new StrAppType(0, 0, 100, 9),
		new StrAppType(0, 0, 115, 10),
		new StrAppType(0, 0, 115, 11),
		new StrAppType(0, 0, 140, 12),
		new StrAppType(0, 0, 140, 13),
		new StrAppType(0, 0, 170, 14),
		new StrAppType(0, 0, 170, 15),
		new StrAppType(0, 1, 195, 16),
		new StrAppType(1, 1, 220, 18),
		new StrAppType(1, 2, 255, 20),
		new StrAppType(3, 7, 640, 40),
		new StrAppType(3, 8, 700, 40),
		new StrAppType(4, 9, 810, 40),
		new StrAppType(4, 10, 970, 40),
		new StrAppType(5, 11, 1130, 40),
		new StrAppType(6, 12, 1440, 40),
		new StrAppType(7, 14, 1750, 40),
		new StrAppType(1, 3, 280, 22),
		new StrAppType(2, 3, 305, 24),
		new StrAppType(2, 4, 330, 26),
		new StrAppType(2, 5, 380, 28),
		new StrAppType(3, 6, 480, 30)
	};

	public static final DexSkillType[] dexAppSkill = {
		new DexSkillType(-99, -99, -90, -99, -60),
		new DexSkillType(-90, -90, -60, -90, -50),
		new DexSkillType(-80, -80, -40, -80, -45),
		new DexSkillType(-70, -70, -30, -70, -40),
		new DexSkillType(-60, -60, -30, -60, -35),
		new DexSkillType(-50, -50, -20, -50, -30),
		new DexSkillType(-40, -40, -20, -40, -25),
		new DexSkillType(-30, -30, -15, -30, -20),
		new DexSkillType(-20, -20, -15, -20, -15),
		new DexSkillType(-15, -10, -10, -20, -10),
		new DexSkillType(-10, -5, -10, -15, -5),
		new DexSkillType(-5, 0, -5, -10, 0),
		new DexSkillType(0, 0, 0, -5, 0),
		new DexSkillType(0, 0, 0, 0, 0),
		new DexSkillType(0, 0, 0, 0, 0),
		new DexSkillType(0, 0, 0, 0, 0),
		new DexSkillType(0, 5, 0, 0, 0),
		new DexSkillType(5, 10, 0, 5, 5),
		new DexSkillType(10, 15, 5, 10, 10),
		new DexSkillType(15, 20, 10, 15, 15),
		new DexSkillType(15, 20, 10, 15, 15),
		new DexSkillType(20, 25, 10, 15, 20),
		new DexSkillType(20, 25, 15, 20, 20),
		new DexSkillType(25, 25, 15, 20, 20),
		new DexSkillType(25, 30, 15, 25, 25),
		new DexSkillType(25, 30, 15, 25, 25)
	};

	public static final DexAppType[] dexApp = {
		new DexAppType(-7, -7, 6),
		new DexAppType(-6, -6, 5),
		new DexAppType(-4, -4, 5),
		new DexAppType(-3, -3, 4),
		new DexAppType(-2, -2, 3),
		new DexAppType(-1, -1, 2),
		new DexAppType(0, 0, 1),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, 0),
		new DexAppType(0, 0, -1),
		new DexAppType(1, 1, -2),
		new DexAppType(2, 2, -3),
		new DexAppType(2, 2, -4),
		new DexAppType(3, 3, -4),
		new DexAppType(3, 3, -4),
		new DexAppType(4, 4, -5),
		new DexAppType(4, 4, -5),
		new DexAppType(4, 4, -5),
		new DexAppType(5, 5, -6),
		new DexAppType(5, 5, -6)
	};

	public static final ConAppType[] conApp = {
		new ConAppType(-4, 20),
		new ConAppType(-3, 25),
		new ConAppType(-2, 30),
		new ConAppType(-2, 35),
		new ConAppType(-1, 40),
		new ConAppType(-1, 45),
		new ConAppType(-1, 50),
		new ConAppType(0, 55),
		new ConAppType(0, 60),
		new ConAppType(0, 65),
		new ConAppType(0, 70),
		new ConAppType(0, 75),
		new ConAppType(0, 80),
		new ConAppType(0, 85),
		new ConAppType(0, 88),
		new ConAppType(1, 90),
		new ConAppType(2, 95),
		new ConAppType(2, 97),
		new ConAppType(3, 99),
		new ConAppType(3, 99),
		new ConAppType(4, 99),
		new ConAppType(5, 99),
		new ConAppType(5, 99),
		new ConAppType(5, 99),
		new ConAppType(6, 99),
		new ConAppType(6, 99)
	};

	public static final IntAppType[] intApp = {
		new IntAppType(3),
		new IntAppType(5),
		new IntAppType(7),
		new IntAppType(8),
		new IntAppType(9),
		new IntAppType(10),
		new IntAppType(11),
		new IntAppType(12),
		new IntAppType(13),
		new IntAppType(15),
		new IntAppType(17),
		new IntAppType(19),
		new IntAppType(22),
		new IntAppType(25),
		new IntAppType(30),
		new IntAppType(35),
		new IntAppType(40),
		new IntAppType(45),
		new IntAppType(50),
		new IntAppType(53),
		new IntAppType(55),
		new IntAppType(56),
		new IntAppType(57),
		new IntAppType(58),
		new IntAppType(59),
		new IntAppType(60)
	};

	public static final WisAppType[] wisApp = {
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(0),
		new WisAppType(2),
		new WisAppType(2),
		new WisAppType(3),
		new WisAppType(3),
		new WisAppType(3),
		new WisAppType(4),
		new WisAppType(5),
		new WisAppType(6),
		new WisAppType(6),
		new WisAppType(6),
		new WisAppType(6),
		new WisAppType(7),
		new WisAppType(7),
		new WisAppType(7)
	};

	public static final String[] npcClassTypes = {
		"Normal",
		"Undead",
		"\n"
	};

	public static final int[] revDir = { 2, 3, 0, 1, 5, 4 };

	public static final int[] movementLoss = { 1, 1, 2, 3, 4, 6, 4, 1, 1, 5 };

	public static final String[] weekdays = {
		"the Day of the Moon",
		"the Day of the Bull",
		"the Day of the Deception",
		"the Day of Thunder",
		"the Day of Freedom",
		"the Day of the Great Gods",
		"the Day of the Sun"
	};

	public static final String[] monthName = {
		"Month of Winter",
		"Month of the Winter Wolf",
		"Month of the Frost Giant",
		"Month of the Old Forces",
		"Month of the Grand Struggle",
		"Month of the Spring",
		"Month of Nature",
		"Month of Futility",
		"Month of the Dragon",
		"Month of the Sun",
		"Month of the Heat",
		"Month of the Battle",
		"Month of the Dark Shades",
		"Month of the Shadows",
		"Month of the Long Shadows",
		"Month of the Ancient Darkness",
		"Month of the Great Evil"
	};

	/* --- End of constants arrays. --- */

	/*
	 * Various arrays we count so we can check the world files.
	 * (C: sizeof(x)/sizeof(x[0]) - 1, i.e. excluding the "\n" terminator.)
	 */
	public static final int roomBitsCount = roomBits.length - 1,
		actionBitsCount = actionBits.length - 1,
		affectedBitsCount = affectedBits.length - 1,
		extraBitsCount = extraBits.length - 1,
		wearBitsCount = wearBits.length - 1;
}
