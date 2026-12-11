// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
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

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Port of CircleMUD 3.1 structs.h.
 *
 * Constants are public static final ints with the original names.  C structs
 * are nested static classes (so that "structs.h" is still one file), with the
 * original field names.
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
	public static final int _CIRCLEMUD = 0x030100;	/* Major/Minor/Patchlevel - MMmmPP */

/*
 * If you want equipment to be automatically equipped to the same place
 * it was when players rented, set the define below to 1.  Please note
 * that this will require erasing or converting all of your rent files.
 * And of course, you have to recompile everything.  We need this feature
 * for CircleMUD to be complete but we refuse to break binary file
 * compatibility.
 */
	public static final int USE_AUTOEQ = 0;	/* TRUE/FALSE aren't defined yet. */

/* preamble *************************************************************/

/*
 * As of bpl20, it should be safe to use unsigned data types for the
 * various virtual and real number data types.  There really isn't a
 * reason to use signed anymore so use the unsigned types and get
 * 65,535 objects instead of 32,768.
 *
 * NOTE: This will likely be unconditionally unsigned later.
 */
	public static final int CIRCLE_UNSIGNED_INDEX = 0;	/* 0 = signed, 1 = unsigned */

/* room-related defines *************************************************/

/* The cardinal directions: used as index to room_data.dir_option[] */
	public static final int NORTH = 0;	
	public static final int EAST = 1;	
	public static final int SOUTH = 2;	
	public static final int WEST = 3;	
	public static final int UP = 4;	
	public static final int DOWN = 5;	

/* Room flags: used in room_data.room_flags */
/* WARNING: In the world files, NEVER set the bits marked "R" ("Reserved") */
	public static final int ROOM_DARK = (1 << 0);	/* Dark			*/
	public static final int ROOM_DEATH = (1 << 1);	/* Death trap		*/
	public static final int ROOM_NOMOB = (1 << 2);	/* MOBs not allowed		*/
	public static final int ROOM_INDOORS = (1 << 3);	/* Indoors			*/
	public static final int ROOM_PEACEFUL = (1 << 4);	/* Violence not allowed	*/
	public static final int ROOM_SOUNDPROOF = (1 << 5);	/* Shouts, gossip blocked	*/
	public static final int ROOM_NOTRACK = (1 << 6);	/* Track won't go through	*/
	public static final int ROOM_NOMAGIC = (1 << 7);	/* Magic not allowed		*/
	public static final int ROOM_TUNNEL = (1 << 8);	/* room for only 1 pers	*/
	public static final int ROOM_PRIVATE = (1 << 9);	/* Can't teleport in		*/
	public static final int ROOM_GODROOM = (1 << 10);	/* LVL_GOD+ only allowed	*/
	public static final int ROOM_HOUSE = (1 << 11);	/* (R) Room is a house	*/
	public static final int ROOM_HOUSE_CRASH = (1 << 12);	/* (R) House needs saving	*/
	public static final int ROOM_ATRIUM = (1 << 13);	/* (R) The door to a house	*/
	public static final int ROOM_OLC = (1 << 14);	/* (R) Modifyable/!compress	*/
	public static final int ROOM_BFS_MARK = (1 << 15);	/* (R) breath-first srch mrk	*/

/* Exit info: used in room_data.dir_option.exit_info */
	public static final int EX_ISDOOR = (1 << 0);	/* Exit is a door		*/
	public static final int EX_CLOSED = (1 << 1);	/* The door is closed	*/
	public static final int EX_LOCKED = (1 << 2);	/* The door is locked	*/
	public static final int EX_PICKPROOF = (1 << 3);	/* Lock can't be picked	*/

/* Sector types: used in room_data.sector_type */
	public static final int SECT_INSIDE = 0;	/* Indoors			*/
	public static final int SECT_CITY = 1;	/* In a city			*/
	public static final int SECT_FIELD = 2;	/* In a field		*/
	public static final int SECT_FOREST = 3;	/* In a forest		*/
	public static final int SECT_HILLS = 4;	/* In the hills		*/
	public static final int SECT_MOUNTAIN = 5;	/* On a mountain		*/
	public static final int SECT_WATER_SWIM = 6;	/* Swimmable water		*/
	public static final int SECT_WATER_NOSWIM = 7;	/* Water - need a boat	*/
	public static final int SECT_FLYING = 8;	/* Wheee!			*/
	public static final int SECT_UNDERWATER = 9;	/* Underwater		*/

/* char and mob-related defines *****************************************/

/* PC classes */
	public static final int CLASS_UNDEFINED = (-1);	
	public static final int CLASS_MAGIC_USER = 0;	
	public static final int CLASS_CLERIC = 1;	
	public static final int CLASS_THIEF = 2;	
	public static final int CLASS_WARRIOR = 3;	

	public static final int NUM_CLASSES = 4;	/* This must be the number of classes!! */

/* NPC classes (currently unused - feel free to implement!) */
	public static final int CLASS_OTHER = 0;	
	public static final int CLASS_UNDEAD = 1;	
	public static final int CLASS_HUMANOID = 2;	
	public static final int CLASS_ANIMAL = 3;	
	public static final int CLASS_DRAGON = 4;	
	public static final int CLASS_GIANT = 5;	

/* Sex */
	public static final int SEX_NEUTRAL = 0;	
	public static final int SEX_MALE = 1;	
	public static final int SEX_FEMALE = 2;	

/* Positions */
	public static final int POS_DEAD = 0;	/* dead			*/
	public static final int POS_MORTALLYW = 1;	/* mortally wounded	*/
	public static final int POS_INCAP = 2;	/* incapacitated	*/
	public static final int POS_STUNNED = 3;	/* stunned		*/
	public static final int POS_SLEEPING = 4;	/* sleeping		*/
	public static final int POS_RESTING = 5;	/* resting		*/
	public static final int POS_SITTING = 6;	/* sitting		*/
	public static final int POS_FIGHTING = 7;	/* fighting		*/
	public static final int POS_STANDING = 8;	/* standing		*/

/* Player flags: used by char_data.char_specials.act */
	public static final int PLR_KILLER = (1 << 0);	/* Player is a player-killer		*/
	public static final int PLR_THIEF = (1 << 1);	/* Player is a player-thief		*/
	public static final int PLR_FROZEN = (1 << 2);	/* Player is frozen			*/
	public static final int PLR_DONTSET = (1 << 3);	/* Don't EVER set (ISNPC bit)	*/
	public static final int PLR_WRITING = (1 << 4);	/* Player writing (board/mail/olc)	*/
	public static final int PLR_MAILING = (1 << 5);	/* Player is writing mail		*/
	public static final int PLR_CRASH = (1 << 6);	/* Player needs to be crash-saved	*/
	public static final int PLR_SITEOK = (1 << 7);	/* Player has been site-cleared	*/
	public static final int PLR_NOSHOUT = (1 << 8);	/* Player not allowed to shout/goss	*/
	public static final int PLR_NOTITLE = (1 << 9);	/* Player not allowed to set title	*/
	public static final int PLR_DELETED = (1 << 10);	/* Player deleted - space reusable	*/
	public static final int PLR_LOADROOM = (1 << 11);	/* Player uses nonstandard loadroom	*/
	public static final int PLR_NOWIZLIST = (1 << 12);	/* Player shouldn't be on wizlist	*/
	public static final int PLR_NODELETE = (1 << 13);	/* Player shouldn't be deleted	*/
	public static final int PLR_INVSTART = (1 << 14);	/* Player should enter game wizinvis	*/
	public static final int PLR_CRYO = (1 << 15);	/* Player is cryo-saved (purge prog)	*/
	public static final int PLR_NOTDEADYET = (1 << 16);	/* (R) Player being extracted.	*/

/* Mobile flags: used by char_data.char_specials.act */
	public static final int MOB_SPEC = (1 << 0);	/* Mob has a callable spec-proc	*/
	public static final int MOB_SENTINEL = (1 << 1);	/* Mob should not move		*/
	public static final int MOB_SCAVENGER = (1 << 2);	/* Mob picks up stuff on the ground	*/
	public static final int MOB_ISNPC = (1 << 3);	/* (R) Automatically set on all Mobs	*/
	public static final int MOB_AWARE = (1 << 4);	/* Mob can't be backstabbed		*/
	public static final int MOB_AGGRESSIVE = (1 << 5);	/* Mob auto-attacks everybody nearby	*/
	public static final int MOB_STAY_ZONE = (1 << 6);	/* Mob shouldn't wander out of zone	*/
	public static final int MOB_WIMPY = (1 << 7);	/* Mob flees if severely injured	*/
	public static final int MOB_AGGR_EVIL = (1 << 8);	/* Auto-attack any evil PC's		*/
	public static final int MOB_AGGR_GOOD = (1 << 9);	/* Auto-attack any good PC's		*/
	public static final int MOB_AGGR_NEUTRAL = (1 << 10);	/* Auto-attack any neutral PC's	*/
	public static final int MOB_MEMORY = (1 << 11);	/* remember attackers if attacked	*/
	public static final int MOB_HELPER = (1 << 12);	/* attack PCs fighting other NPCs	*/
	public static final int MOB_NOCHARM = (1 << 13);	/* Mob can't be charmed		*/
	public static final int MOB_NOSUMMON = (1 << 14);	/* Mob can't be summoned		*/
	public static final int MOB_NOSLEEP = (1 << 15);	/* Mob can't be slept		*/
	public static final int MOB_NOBASH = (1 << 16);	/* Mob can't be bashed (e.g. trees)	*/
	public static final int MOB_NOBLIND = (1 << 17);	/* Mob can't be blinded		*/
	public static final int MOB_NOTDEADYET = (1 << 18);	/* (R) Mob being extracted.		*/

/* Preference flags: used by char_data.player_specials.pref */
	public static final int PRF_BRIEF = (1 << 0);	/* Room descs won't normally be shown	*/
	public static final int PRF_COMPACT = (1 << 1);	/* No extra CRLF pair before prompts	*/
	public static final int PRF_DEAF = (1 << 2);	/* Can't hear shouts			*/
	public static final int PRF_NOTELL = (1 << 3);	/* Can't receive tells		*/
	public static final int PRF_DISPHP = (1 << 4);	/* Display hit points in prompt	*/
	public static final int PRF_DISPMANA = (1 << 5);	/* Display mana points in prompt	*/
	public static final int PRF_DISPMOVE = (1 << 6);	/* Display move points in prompt	*/
	public static final int PRF_AUTOEXIT = (1 << 7);	/* Display exits in a room		*/
	public static final int PRF_NOHASSLE = (1 << 8);	/* Aggr mobs won't attack		*/
	public static final int PRF_QUEST = (1 << 9);	/* On quest				*/
	public static final int PRF_SUMMONABLE = (1 << 10);	/* Can be summoned			*/
	public static final int PRF_NOREPEAT = (1 << 11);	/* No repetition of comm commands	*/
	public static final int PRF_HOLYLIGHT = (1 << 12);	/* Can see in dark			*/
	public static final int PRF_COLOR_1 = (1 << 13);	/* Color (low bit)			*/
	public static final int PRF_COLOR_2 = (1 << 14);	/* Color (high bit)			*/
	public static final int PRF_NOWIZ = (1 << 15);	/* Can't hear wizline			*/
	public static final int PRF_LOG1 = (1 << 16);	/* On-line System Log (low bit)	*/
	public static final int PRF_LOG2 = (1 << 17);	/* On-line System Log (high bit)	*/
	public static final int PRF_NOAUCT = (1 << 18);	/* Can't hear auction channel		*/
	public static final int PRF_NOGOSS = (1 << 19);	/* Can't hear gossip channel		*/
	public static final int PRF_NOGRATZ = (1 << 20);	/* Can't hear grats channel		*/
	public static final int PRF_ROOMFLAGS = (1 << 21);	/* Can see room flags (ROOM_x)	*/
	public static final int PRF_DISPAUTO = (1 << 22);	/* Show prompt HP, MP, MV when < 30%.	*/

/* Affect bits: used in char_data.char_specials.saved.affected_by */
/* WARNING: In the world files, NEVER set the bits marked "R" ("Reserved") */
	public static final int AFF_BLIND = (1 << 0);	/* (R) Char is blind		*/
	public static final int AFF_INVISIBLE = (1 << 1);	/* Char is invisible		*/
	public static final int AFF_DETECT_ALIGN = (1 << 2);	/* Char is sensitive to align*/
	public static final int AFF_DETECT_INVIS = (1 << 3);	/* Char can see invis chars  */
	public static final int AFF_DETECT_MAGIC = (1 << 4);	/* Char is sensitive to magic*/
	public static final int AFF_SENSE_LIFE = (1 << 5);	/* Char can sense hidden life*/
	public static final int AFF_WATERWALK = (1 << 6);	/* Char can walk on water	*/
	public static final int AFF_SANCTUARY = (1 << 7);	/* Char protected by sanct.	*/
	public static final int AFF_GROUP = (1 << 8);	/* (R) Char is grouped	*/
	public static final int AFF_CURSE = (1 << 9);	/* Char is cursed		*/
	public static final int AFF_INFRAVISION = (1 << 10);	/* Char can see in dark	*/
	public static final int AFF_POISON = (1 << 11);	/* (R) Char is poisoned	*/
	public static final int AFF_PROTECT_EVIL = (1 << 12);	/* Char protected from evil  */
	public static final int AFF_PROTECT_GOOD = (1 << 13);	/* Char protected from good  */
	public static final int AFF_SLEEP = (1 << 14);	/* (R) Char magically asleep	*/
	public static final int AFF_NOTRACK = (1 << 15);	/* Char can't be tracked	*/
	public static final int AFF_UNUSED16 = (1 << 16);	/* Room for future expansion	*/
	public static final int AFF_UNUSED17 = (1 << 17);	/* Room for future expansion	*/
	public static final int AFF_SNEAK = (1 << 18);	/* Char can move quietly	*/
	public static final int AFF_HIDE = (1 << 19);	/* Char is hidden		*/
	public static final int AFF_UNUSED20 = (1 << 20);	/* Room for future expansion	*/
	public static final int AFF_CHARM = (1 << 21);	/* Char is charmed		*/

/* Modes of connectedness: used by descriptor_data.state */
	public static final int CON_PLAYING = 0;	/* Playing - Nominal state		*/
	public static final int CON_CLOSE = 1;	/* User disconnect, remove character.	*/
	public static final int CON_GET_NAME = 2;	/* By what name ..?			*/
	public static final int CON_NAME_CNFRM = 3;	/* Did I get that right, x?		*/
	public static final int CON_PASSWORD = 4;	/* Password:				*/
	public static final int CON_NEWPASSWD = 5;	/* Give me a password for x		*/
	public static final int CON_CNFPASSWD = 6;	/* Please retype password:		*/
	public static final int CON_QSEX = 7;	/* Sex?					*/
	public static final int CON_QCLASS = 8;	/* Class?				*/
	public static final int CON_RMOTD = 9;	/* PRESS RETURN after MOTD		*/
	public static final int CON_MENU = 10;	/* Your choice: (main menu)		*/
	public static final int CON_EXDESC = 11;	/* Enter a new description:		*/
	public static final int CON_CHPWD_GETOLD = 12;	/* Changing passwd: get old		*/
	public static final int CON_CHPWD_GETNEW = 13;	/* Changing passwd: get new		*/
	public static final int CON_CHPWD_VRFY = 14;	/* Verify new password			*/
	public static final int CON_DELCNF1 = 15;	/* Delete confirmation 1		*/
	public static final int CON_DELCNF2 = 16;	/* Delete confirmation 2		*/
	public static final int CON_DISCONNECT = 17;	/* In-game link loss (leave character)	*/

/* Character equipment positions: used as index for char_data.equipment[] */
/* NOTE: Don't confuse these constants with the ITEM_ bitvectors
   which control the valid places you can wear a piece of equipment */
	public static final int WEAR_LIGHT = 0;	
	public static final int WEAR_FINGER_R = 1;	
	public static final int WEAR_FINGER_L = 2;	
	public static final int WEAR_NECK_1 = 3;	
	public static final int WEAR_NECK_2 = 4;	
	public static final int WEAR_BODY = 5;	
	public static final int WEAR_HEAD = 6;	
	public static final int WEAR_LEGS = 7;	
	public static final int WEAR_FEET = 8;	
	public static final int WEAR_HANDS = 9;	
	public static final int WEAR_ARMS = 10;	
	public static final int WEAR_SHIELD = 11;	
	public static final int WEAR_ABOUT = 12;	
	public static final int WEAR_WAIST = 13;	
	public static final int WEAR_WRIST_R = 14;	
	public static final int WEAR_WRIST_L = 15;	
	public static final int WEAR_WIELD = 16;	
	public static final int WEAR_HOLD = 17;	

	public static final int NUM_WEARS = 18;	/* This must be the # of eq positions!! */

/* object-related defines ********************************************/

/* Item types: used by obj_data.obj_flags.type_flag */
	public static final int ITEM_LIGHT = 1;	/* Item is a light source	*/
	public static final int ITEM_SCROLL = 2;	/* Item is a scroll		*/
	public static final int ITEM_WAND = 3;	/* Item is a wand		*/
	public static final int ITEM_STAFF = 4;	/* Item is a staff		*/
	public static final int ITEM_WEAPON = 5;	/* Item is a weapon		*/
	public static final int ITEM_FIREWEAPON = 6;	/* Unimplemented		*/
	public static final int ITEM_MISSILE = 7;	/* Unimplemented		*/
	public static final int ITEM_TREASURE = 8;	/* Item is a treasure, not gold	*/
	public static final int ITEM_ARMOR = 9;	/* Item is armor		*/
	public static final int ITEM_POTION = 10;	/* Item is a potion		*/
	public static final int ITEM_WORN = 11;	/* Unimplemented		*/
	public static final int ITEM_OTHER = 12;	/* Misc object			*/
	public static final int ITEM_TRASH = 13;	/* Trash - shopkeeps won't buy	*/
	public static final int ITEM_TRAP = 14;	/* Unimplemented		*/
	public static final int ITEM_CONTAINER = 15;	/* Item is a container		*/
	public static final int ITEM_NOTE = 16;	/* Item is note 		*/
	public static final int ITEM_DRINKCON = 17;	/* Item is a drink container	*/
	public static final int ITEM_KEY = 18;	/* Item is a key		*/
	public static final int ITEM_FOOD = 19;	/* Item is food			*/
	public static final int ITEM_MONEY = 20;	/* Item is money (gold)		*/
	public static final int ITEM_PEN = 21;	/* Item is a pen		*/
	public static final int ITEM_BOAT = 22;	/* Item is a boat		*/
	public static final int ITEM_FOUNTAIN = 23;	/* Item is a fountain		*/

/* Take/Wear flags: used by obj_data.obj_flags.wear_flags */
	public static final int ITEM_WEAR_TAKE = (1 << 0);	/* Item can be takes		*/
	public static final int ITEM_WEAR_FINGER = (1 << 1);	/* Can be worn on finger	*/
	public static final int ITEM_WEAR_NECK = (1 << 2);	/* Can be worn around neck 	*/
	public static final int ITEM_WEAR_BODY = (1 << 3);	/* Can be worn on body 	*/
	public static final int ITEM_WEAR_HEAD = (1 << 4);	/* Can be worn on head 	*/
	public static final int ITEM_WEAR_LEGS = (1 << 5);	/* Can be worn on legs	*/
	public static final int ITEM_WEAR_FEET = (1 << 6);	/* Can be worn on feet	*/
	public static final int ITEM_WEAR_HANDS = (1 << 7);	/* Can be worn on hands	*/
	public static final int ITEM_WEAR_ARMS = (1 << 8);	/* Can be worn on arms	*/
	public static final int ITEM_WEAR_SHIELD = (1 << 9);	/* Can be used as a shield	*/
	public static final int ITEM_WEAR_ABOUT = (1 << 10);	/* Can be worn about body 	*/
	public static final int ITEM_WEAR_WAIST = (1 << 11);	/* Can be worn around waist 	*/
	public static final int ITEM_WEAR_WRIST = (1 << 12);	/* Can be worn on wrist 	*/
	public static final int ITEM_WEAR_WIELD = (1 << 13);	/* Can be wielded		*/
	public static final int ITEM_WEAR_HOLD = (1 << 14);	/* Can be held		*/

/* Extra object flags: used by obj_data.obj_flags.extra_flags */
	public static final int ITEM_GLOW = (1 << 0);	/* Item is glowing		*/
	public static final int ITEM_HUM = (1 << 1);	/* Item is humming		*/
	public static final int ITEM_NORENT = (1 << 2);	/* Item cannot be rented	*/
	public static final int ITEM_NODONATE = (1 << 3);	/* Item cannot be donated	*/
	public static final int ITEM_NOINVIS = (1 << 4);	/* Item cannot be made invis	*/
	public static final int ITEM_INVISIBLE = (1 << 5);	/* Item is invisible		*/
	public static final int ITEM_MAGIC = (1 << 6);	/* Item is magical		*/
	public static final int ITEM_NODROP = (1 << 7);	/* Item is cursed: can't drop	*/
	public static final int ITEM_BLESS = (1 << 8);	/* Item is blessed		*/
	public static final int ITEM_ANTI_GOOD = (1 << 9);	/* Not usable by good people	*/
	public static final int ITEM_ANTI_EVIL = (1 << 10);	/* Not usable by evil people	*/
	public static final int ITEM_ANTI_NEUTRAL = (1 << 11);	/* Not usable by neutral people	*/
	public static final int ITEM_ANTI_MAGIC_USER = (1 << 12);	/* Not usable by mages		*/
	public static final int ITEM_ANTI_CLERIC = (1 << 13);	/* Not usable by clerics	*/
	public static final int ITEM_ANTI_THIEF = (1 << 14);	/* Not usable by thieves	*/
	public static final int ITEM_ANTI_WARRIOR = (1 << 15);	/* Not usable by warriors	*/
	public static final int ITEM_NOSELL = (1 << 16);	/* Shopkeepers won't touch it	*/

/* Modifier constants used with obj affects ('A' fields) */
	public static final int APPLY_NONE = 0;	/* No effect			*/
	public static final int APPLY_STR = 1;	/* Apply to strength		*/
	public static final int APPLY_DEX = 2;	/* Apply to dexterity		*/
	public static final int APPLY_INT = 3;	/* Apply to intelligence	*/
	public static final int APPLY_WIS = 4;	/* Apply to wisdom		*/
	public static final int APPLY_CON = 5;	/* Apply to constitution	*/
	public static final int APPLY_CHA = 6;	/* Apply to charisma		*/
	public static final int APPLY_CLASS = 7;	/* Reserved			*/
	public static final int APPLY_LEVEL = 8;	/* Reserved			*/
	public static final int APPLY_AGE = 9;	/* Apply to age			*/
	public static final int APPLY_CHAR_WEIGHT = 10;	/* Apply to weight		*/
	public static final int APPLY_CHAR_HEIGHT = 11;	/* Apply to height		*/
	public static final int APPLY_MANA = 12;	/* Apply to max mana		*/
	public static final int APPLY_HIT = 13;	/* Apply to max hit points	*/
	public static final int APPLY_MOVE = 14;	/* Apply to max move points	*/
	public static final int APPLY_GOLD = 15;	/* Reserved			*/
	public static final int APPLY_EXP = 16;	/* Reserved			*/
	public static final int APPLY_AC = 17;	/* Apply to Armor Class		*/
	public static final int APPLY_HITROLL = 18;	/* Apply to hitroll		*/
	public static final int APPLY_DAMROLL = 19;	/* Apply to damage roll		*/
	public static final int APPLY_SAVING_PARA = 20;	/* Apply to save throw: paralz	*/
	public static final int APPLY_SAVING_ROD = 21;	/* Apply to save throw: rods	*/
	public static final int APPLY_SAVING_PETRI = 22;	/* Apply to save throw: petrif	*/
	public static final int APPLY_SAVING_BREATH = 23;	/* Apply to save throw: breath	*/
	public static final int APPLY_SAVING_SPELL = 24;	/* Apply to save throw: spells	*/

/* Container flags - value[1] */
	public static final int CONT_CLOSEABLE = (1 << 0);	/* Container can be closed	*/
	public static final int CONT_PICKPROOF = (1 << 1);	/* Container is pickproof	*/
	public static final int CONT_CLOSED = (1 << 2);	/* Container is closed		*/
	public static final int CONT_LOCKED = (1 << 3);	/* Container is locked		*/

/* Some different kind of liquids for use in values of drink containers */
	public static final int LIQ_WATER = 0;	
	public static final int LIQ_BEER = 1;	
	public static final int LIQ_WINE = 2;	
	public static final int LIQ_ALE = 3;	
	public static final int LIQ_DARKALE = 4;	
	public static final int LIQ_WHISKY = 5;	
	public static final int LIQ_LEMONADE = 6;	
	public static final int LIQ_FIREBRT = 7;	
	public static final int LIQ_LOCALSPC = 8;	
	public static final int LIQ_SLIME = 9;	
	public static final int LIQ_MILK = 10;	
	public static final int LIQ_TEA = 11;	
	public static final int LIQ_COFFE = 12;	
	public static final int LIQ_BLOOD = 13;	
	public static final int LIQ_SALTWATER = 14;	
	public static final int LIQ_CLEARWATER = 15;	

/* other miscellaneous defines *******************************************/

/* Player conditions */
	public static final int DRUNK = 0;	
	public static final int FULL = 1;	
	public static final int THIRST = 2;	

/* Sun state for weather_data */
	public static final int SUN_DARK = 0;	
	public static final int SUN_RISE = 1;	
	public static final int SUN_LIGHT = 2;	
	public static final int SUN_SET = 3;	

/* Sky conditions for weather_data */
	public static final int SKY_CLOUDLESS = 0;	
	public static final int SKY_CLOUDY = 1;	
	public static final int SKY_RAINING = 2;	
	public static final int SKY_LIGHTNING = 3;	

/* Rent codes */
	public static final int RENT_UNDEF = 0;	
	public static final int RENT_CRASH = 1;	
	public static final int RENT_RENTED = 2;	
	public static final int RENT_CRYO = 3;	
	public static final int RENT_FORCED = 4;	
	public static final int RENT_TIMEDOUT = 5;	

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

	public static final int NUM_OF_DIRS = 6;	/* number of directions in a room (nsewud) */
	public static final int MAGIC_NUMBER = (0x06);	/* Arbitrary number that won't be in a string */

/*
 * OPT_USEC determines how many commands will be processed by the MUD per
 * second and how frequently it does socket I/O.  A low setting will cause
 * actions to be executed more frequently but will increase overhead due to
 * more cycling to check.  A high setting (e.g. 1 Hz) may upset your players
 * as actions (such as large speedwalking chains) take longer to be executed.
 * You shouldn't need to adjust this.
 */
	public static final int OPT_USEC = 100000;	/* 10 passes per second */
	public static final int PASSES_PER_SEC = (1000000 / OPT_USEC);	

	public static final int PULSE_ZONE = (10 * PASSES_PER_SEC);	
	public static final int PULSE_MOBILE = (10 * PASSES_PER_SEC);	
	public static final int PULSE_VIOLENCE = ( 2 * PASSES_PER_SEC);	
	public static final int PULSE_AUTOSAVE = (60 * PASSES_PER_SEC);	
	public static final int PULSE_IDLEPWD = (15 * PASSES_PER_SEC);	
	public static final int PULSE_SANITY = (30 * PASSES_PER_SEC);	
	public static final int PULSE_USAGE = (5 * 60 * PASSES_PER_SEC);	/* 5 mins */
	public static final int PULSE_TIMESAVE = (30 * 60 * PASSES_PER_SEC);	/* should be >= SECS_PER_MUD_HOUR */

/* Variables for the output buffering system */
	public static final int MAX_SOCK_BUF = (12 * 1024);	/* Size of kernel's sock buf   */
	public static final int MAX_PROMPT_LENGTH = 96;	/* Max length of prompt        */
	public static final int GARBAGE_SPACE = 32;	/* Space for **OVERFLOW** etc  */
	public static final int SMALL_BUFSIZE = 1024;	/* Static output buffer size   */
/* Max amount of output that can be buffered */
	public static final int LARGE_BUFSIZE = (MAX_SOCK_BUF - GARBAGE_SPACE - MAX_PROMPT_LENGTH);	

	public static final int HISTORY_SIZE = 5;	/* Keep last 5 commands. */
	public static final int MAX_STRING_LENGTH = 8192;	
	public static final int MAX_INPUT_LENGTH = 256;	/* Max length per *line* of input */
	public static final int MAX_RAW_INPUT_LENGTH = 512;	/* Max size of *raw* input */
	public static final int MAX_MESSAGES = 60;	
	public static final int MAX_NAME_LENGTH = 20;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_PWD_LENGTH = 10;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_TITLE_LENGTH = 80;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int HOST_LENGTH = 30;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int EXDSCR_LENGTH = 240;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_TONGUE = 3;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_SKILLS = 200;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_AFFECT = 32;	/* Used in char_file_u *DO*NOT*CHANGE* */
	public static final int MAX_OBJ_AFFECT = 6;	/* Used in obj_file_elem *DO*NOT*CHANGE* */
	public static final int MAX_NOTE_LENGTH = 1000;	/* arbitrary */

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

/* ====================================================================== */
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
	public static final int NOWHERE = -1;	/* nil reference for rooms	*/
	public static final int NOTHING = -1;	/* nil reference for objects	*/
	public static final int NOBODY  = -1;	/* nil reference for mobiles	*/

	/* SPECIAL(name): int name(struct char_data *ch, void *me, int cmd, char *argument) */
	@FunctionalInterface
	public interface Special {
		int call(CharData ch, Object me, int cmd, String argument);
	}

	/*
	 * A C "char **" that points at a string field somewhere in a structure
	 * (used by the modify-string system: descriptor_data.str).
	 */
	/** C "int *" out/in parameter. */
	public static final class IntRef {
		public int value;
		public IntRef() {}
		public IntRef(int v) { value = v; }
	}

	public interface StrRef {
		String get();
		void set(String s);

		/** Builds a StrRef for a variable: StrRef.of(() -> news, v -> news = v). */
		static StrRef of(java.util.function.Supplier<String> g, java.util.function.Consumer<String> s) {
			return new StrRef() {
				public String get() { return g.get(); }
				public void set(String v) { s.accept(v); }
			};
		}
	}

	/* Read a NUL-terminated C string out of a fixed size char array. */
	static String getCstr(ByteBuffer b, int off, int len) {
		int n = 0;
		while (n < len && b.get(off + n) != 0)
			n++;
		byte[] raw = new byte[n];
		for (int i = 0; i < n; i++)
			raw[i] = b.get(off + i);
		return new String(raw, StandardCharsets.ISO_8859_1);
	}

	/* Write a String into a fixed size char array, NUL padded, truncating like strncpy(.., len - 1). */
	static void putCstr(ByteBuffer b, int off, int len, String s) {
		byte[] raw = (s == null ? "" : s).getBytes(StandardCharsets.ISO_8859_1);
		int n = Math.min(raw.length, len - 1);
		for (int i = 0; i < len; i++)
			b.put(off + i, i < n ? raw[i] : (byte) 0);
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
		public String keyword;			/* Keyword in look/examine          */
		public String description;		/* What to see                      */
		public ExtraDescrData next;		/* Next in list                     */
	}

/* object-related structures ******************************************/

/* object flags; used in obj_data */
	public static class ObjFlagData {
		public int[] value = new int[4];	/* Values of the item (see list)    */
		public int typeFlag;			/* Type of item			    */
		public int wearFlags;			/* Where you can wear it	    */
		public int extraFlags;			/* If it hums, glows, etc.	    */
		public int weight;			/* Weigt what else                  */
		public int cost;			/* Value when sold (gp.)            */
		public int costPerDay;		/* Cost to keep pr. real day        */
		public int timer;			/* Timer for object                 */
		public long bitvector;			/* To set chars bits                */
	}

/* Used in obj_file_elem *DO*NOT*CHANGE* */
	public static class ObjAffectedType {
		public int location;			/* Which ability to change (APPLY_XXX) */
		public int modifier;			/* How much it changes by              */
	}

/* ================== Memory Structure for Objects ================== */
	public static class ObjData {
		public int itemNumber;			/* Where in data-base			*/
		public int inRoom;			/* In what room -1 when conta/carr	*/

		public ObjFlagData objFlags = new ObjFlagData();	/* Object information               */
		public ObjAffectedType[] affected = new ObjAffectedType[MAX_OBJ_AFFECT];	/* affects */

		public String name;			/* Title of object :get etc.        */
		public String description;		/* When in room                     */
		public String shortDescription;	/* when worn/carry/in cont.         */
		public String actionDescription;	/* What to write when used          */
		public ExtraDescrData exDescription;	/* extra descriptions     */
		public CharData carriedBy;		/* Carried by :NULL in room/conta   */
		public CharData wornBy;		/* Worn by?			      */
		public int wornOn;			/* Worn where?			      */

		public ObjData inObj;			/* In what object NULL when none    */
		public ObjData contains;		/* Contains objects                 */

		public ObjData nextContent;		/* For 'contains' lists             */
		public ObjData next;			/* For the object list              */

		public ObjData() {
			for (int i = 0; i < MAX_OBJ_AFFECT; i++)
				affected[i] = new ObjAffectedType();
		}
	}
/* ======================================================================= */

/* ====================== File Element for Objects ======================= */
/*                 BEWARE: Changing it will ruin rent files		   */
/* 64-bit Linux layout: 56 bytes                                            */
	public static class ObjFileElem {
		public static final int SIZE = 56;

		public int itemNumber;			/* obj_vnum, short @0 */
		public int[] value = new int[4];	/* int[4]    @4  */
		public int extraFlags;			/* int       @20 */
		public int weight;			/* int       @24 */
		public int timer;			/* int       @28 */
		public long bitvector;			/* long      @32 */
		public ObjAffectedType[] affected = new ObjAffectedType[MAX_OBJ_AFFECT];	/* @40 */

		public ObjFileElem() {
			for (int i = 0; i < MAX_OBJ_AFFECT; i++)
				affected[i] = new ObjAffectedType();
		}

		public static ObjFileElem read(ByteBuffer b, int o) {
			ObjFileElem e = new ObjFileElem();
			e.itemNumber = b.getShort(o);
			for (int i = 0; i < 4; i++)
				e.value[i] = b.getInt(o + 4 + 4 * i);
			e.extraFlags = b.getInt(o + 20);
			e.weight = b.getInt(o + 24);
			e.timer = b.getInt(o + 28);
			e.bitvector = b.getLong(o + 32);
			for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
				e.affected[i].location = b.get(o + 40 + 2 * i);
				e.affected[i].modifier = b.get(o + 41 + 2 * i);
			}
			return e;
		}

		public void write(ByteBuffer b, int o) {
			for (int i = 0; i < SIZE; i++)
				b.put(o + i, (byte) 0);
			b.putShort(o, (short) itemNumber);
			for (int i = 0; i < 4; i++)
				b.putInt(o + 4 + 4 * i, value[i]);
			b.putInt(o + 20, extraFlags);
			b.putInt(o + 24, weight);
			b.putInt(o + 28, timer);
			b.putLong(o + 32, bitvector);
			for (int i = 0; i < MAX_OBJ_AFFECT; i++) {
				b.put(o + 40 + 2 * i, (byte) affected[i].location);
				b.put(o + 41 + 2 * i, (byte) affected[i].modifier);
			}
		}
	}

/* header block for rent files.  BEWARE: Changing it will ruin rent files  */
/* 14 ints = 56 bytes                                                       */
	public static class RentInfo {
		public static final int SIZE = 56;

		public int time;
		public int rentcode;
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
		public String generalDescription;	/* When look DIR.			*/

		public String keyword;			/* for open/close			*/

		public int exitInfo;			/* Exit info			*/
		public int key;				/* Key's number (-1 for no key)		*/
		public int toRoom;			/* Where direction leads (NOWHERE)	*/
	}

/* ================== Memory Structure for room ======================= */
	public static class RoomData {
		public int number;			/* Rooms number	(vnum)		      */
		public int zone;			/* Room zone (for resetting)          */
		public int sectorType;			/* sector type (move/hide)            */
		public String name;			/* Rooms name 'You are ...'           */
		public String description;		/* Shown when entered                 */
		public ExtraDescrData exDescription;	/* for examine/look       */
		public RoomDirectionData[] dirOption = new RoomDirectionData[NUM_OF_DIRS]; /* Directions */
		public int roomFlags;			/* DEATH,DARK ... etc */

		public int light;			/* Number of lightsources in room     */
		public Special func;

		public ObjData contents;		/* List of items in room              */
		public CharData people;			/* List of NPC / PC in room           */
	}
/* ====================================================================== */

/* char-related structures ************************************************/

/* memory structure for characters */
	public static class MemoryRec {			/* struct memory_rec_struct / memory_rec */
		public long id;
		public MemoryRec next;
	}

/* This structure is purely intended to be an easy way to transfer */
/* and return information about time (real or mudwise).            */
	public static class TimeInfoData {
		public int hours, day, month;
		public int year;
	}

/* These data contain information about a players time data */
	public static class TimeData {
		public long birth;	/* This represents the characters age                */
		public long logon;	/* Time of the last logon (used to calculate played) */
		public int played;	/* This is the total accumulated time played in secs */
	}

/* general player-related info, usually PC's and NPC's */
	public static class CharPlayerData {
		public String passwd;		/* character's password      */
		public String name;		/* PC / NPC s name (kill ...  )         */
		public String shortDescr;	/* for NPC 'actions'                    */
		public String longDescr;	/* for 'look'			       */
		public String description;	/* Extra descriptions                   */
		public String title;		/* PC / NPC's title                     */
		public int sex;			/* PC / NPC's sex                       */
		public int chclass;		/* PC / NPC's class		       */
		public int level;		/* PC / NPC's level                     */
		public int hometown;		/* PC s Hometown (zone)                 */
		public TimeData time = new TimeData();	/* PC's AGE in days                 */
		public int weight;		/* PC / NPC's weight                    */
		public int height;		/* PC / NPC's height                    */
	}

/* Char's abilities.  Used in char_file_u *DO*NOT*CHANGE* */
	public static class CharAbilityData {
		public static final int SIZE = 7;

		public int str;
		public int strAdd;		/* 000 - 100 if strength 18             */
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
			str = s.str; strAdd = s.strAdd; intel = s.intel; wis = s.wis;
			dex = s.dex; con = s.con; cha = s.cha;
		}
	}

/* Char's points.  Used in char_file_u *DO*NOT*CHANGE* */
	public static class CharPointData {
		public static final int SIZE = 32;

		public int mana;
		public int maxMana;		/* Max mana for PC/NPC			   */
		public int hit;
		public int maxHit;		/* Max hit for PC/NPC                      */
		public int move;
		public int maxMove;		/* Max move for PC/NPC                     */

		public int armor;		/* Internal -100..100, external -10..10 AC */
		public int gold;		/* Money carried                           */
		public int bankGold;		/* Gold the char has in a bank account	   */
		public int exp;			/* The experience of the player            */

		public int hitroll;		/* Any bonus or penalty to the hit roll    */
		public int damroll;		/* Any bonus or penalty to the damage roll */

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
			mana = s.mana; maxMana = s.maxMana; hit = s.hit; maxHit = s.maxHit;
			move = s.move; maxMove = s.maxMove; armor = s.armor; gold = s.gold;
			bankGold = s.bankGold; exp = s.exp; hitroll = s.hitroll; damroll = s.damroll;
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

		public int alignment;		/* +-1000 for alignments                */
		public long idnum;		/* player's idnum; -1 for mobiles	*/
		public long act;		/* act flag for NPC's; player flag for PC's */

		public long affectedBy;	/* Bitvector for spells/skills affected by */
		public int[] applySavingThrow = new int[5]; /* Saving throw (Bonuses)		*/

		static CharSpecialDataSaved read(ByteBuffer b, int o) {
			CharSpecialDataSaved s = new CharSpecialDataSaved();
			s.alignment = b.getInt(o);
			s.idnum = b.getLong(o + 8);
			s.act = b.getLong(o + 16);
			s.affectedBy = b.getLong(o + 24);
			for (int i = 0; i < 5; i++)
				s.applySavingThrow[i] = b.getShort(o + 32 + 2 * i);
			return s;
		}

		void write(ByteBuffer b, int o) {
			b.putInt(o, alignment);
			b.putLong(o + 8, idnum);
			b.putLong(o + 16, act);
			b.putLong(o + 24, affectedBy);
			for (int i = 0; i < 5; i++)
				b.putShort(o + 32 + 2 * i, (short) applySavingThrow[i]);
		}
	}

/* Special playing constants shared by PCs and NPCs which aren't in pfile */
	public static class CharSpecialData {
		public CharData fighting;	/* Opponent				*/
		public CharData hunting;	/* Char hunted by this char		*/

		public int position;		/* Standing, fighting, sleeping, etc.	*/

		public int carryWeight;	/* Carried weight			*/
		public int carryItems;		/* Number of items carried		*/
		public int timer;		/* Timer for update			*/

		public CharSpecialDataSaved saved = new CharSpecialDataSaved(); /* constants saved in plrfile	*/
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

		public int[] skills = new int[MAX_SKILLS + 1];	/* array of skills plus skill 0		*/
		public int PADDING0;				/* used to be spells_to_learn		*/
		public boolean[] talks = new boolean[MAX_TONGUE];	/* PC s Tongues 0 for NPC		*/
		public int wimpLevel;				/* Below this # of hit points, flee!	*/
		public int freezeLevel;			/* Level of god who froze char, if any	*/
		public int invisLevel;				/* level of invisibility		*/
		public int loadRoom;				/* Which room to place char in		*/
		public long pref;				/* preference flags for PC's.		*/
		public int badPws;				/* number of bad password attemps	*/
		public int[] conditions = new int[3];		/* Drunk, full, thirsty			*/

		/* spares below for future expansion.  You can change the names from
		   'sparen' to something meaningful, but don't change the order.  */

	public int spare0;
	public int spare1;
	public int spare2;
	public int spare3;
	public int spare4;
	public int spare5;
	public int spellsToLearn;		/* How many can you learn yet this level*/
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
			for (int i = 0; i <= MAX_SKILLS; i++)
				skills[i] = b.get(o + i);
			PADDING0 = b.get(o + 201);
			for (int i = 0; i < MAX_TONGUE; i++)
				talks[i] = b.get(o + 202 + i) != 0;
			wimpLevel = b.getInt(o + 208);
			freezeLevel = b.get(o + 212);
			invisLevel = b.getShort(o + 214);
			loadRoom = b.getShort(o + 216);
			pref = b.getLong(o + 224);
			badPws = b.get(o + 232) & 0xFF;
			for (int i = 0; i < 3; i++)
				conditions[i] = b.get(o + 233 + i);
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
			for (int i = 0; i <= MAX_SKILLS; i++)
				b.put(o + i, (byte) skills[i]);
			b.put(o + 201, (byte) PADDING0);
			for (int i = 0; i < MAX_TONGUE; i++)
				b.put(o + 202 + i, (byte) (talks[i] ? 1 : 0));
			b.putInt(o + 208, wimpLevel);
			b.put(o + 212, (byte) freezeLevel);
			b.putShort(o + 214, (short) invisLevel);
			b.putShort(o + 216, (short) loadRoom);
			b.putLong(o + 224, pref);
			b.put(o + 232, (byte) badPws);
			for (int i = 0; i < 3; i++)
				b.put(o + 233 + i, (byte) conditions[i]);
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

		public String poofin;			/* Description on arrival of a god.     */
		public String poofout;			/* Description upon a god's exit.       */
		public Interpreter.AliasData aliases;	/* Character's aliases			*/
		public long lastTell;			/* idnum of last tell from		*/
		public Object lastOlcTarg;		/* olc control				*/
		public int lastOlcMode;		/* olc control				*/
	}

/* Specials used by NPCs, not PCs */
	public static class MobSpecialData {
		public MemoryRec memory;	/* List of attackers to remember	       */
		public int attackType;		/* The Attack Type Bitvector for NPC's     */
		public int defaultPos;		/* Default position for NPC                */
		public int damnodice;		/* The number of damage dice's		       */
		public int damsizedice;		/* The size of the damage dice's           */
	}

/* An affect structure.  Used in char_file_u *DO*NOT*CHANGE* */
/* File form is 24 bytes (the trailing "next" pointer is not meaningful on disk). */
	public static class AffectedType {
		public static final int SIZE = 24;

		public int type;		/* The type of spell that caused this      */
		public int duration;		/* For how long its effects will last      */
		public int modifier;		/* This is added to apropriate ability     */
		public int location;		/* Tells which ability to change(APPLY_XXX)*/
		public long bitvector;		/* Tells which bits to set (AFF_XXX) */

		public AffectedType next;

		static AffectedType read(ByteBuffer b, int o) {
			AffectedType a = new AffectedType();
			a.type = b.getShort(o);
			a.duration = b.getShort(o + 2);
			a.modifier = b.get(o + 4);
			a.location = b.get(o + 5);
			a.bitvector = b.getLong(o + 8);
			return a;
		}

		void write(ByteBuffer b, int o) {
			b.putShort(o, (short) type);
			b.putShort(o + 2, (short) duration);
			b.put(o + 4, (byte) modifier);
			b.put(o + 5, (byte) location);
			b.putLong(o + 8, bitvector);
		}
	}

/* Structure used for chars following other chars */
	public static class FollowType {
		public CharData follower;
		public FollowType next;
	}

/* ================== Structure for player/non-player ===================== */
	public static class CharData {
		public int pfilepos;			/* playerfile pos		  */
		public int nr;				/* Mob's rnum			  */
		public int inRoom;			/* Location (real room number)	  */
		public int wasInRoom;			/* location for linkdead people  */
		public int wait;			/* wait for how many loops	  */

		public CharPlayerData player = new CharPlayerData();	/* Normal data                   */
		public CharAbilityData realAbils = new CharAbilityData();	/* Abilities without modifiers   */
		public CharAbilityData affAbils = new CharAbilityData();	/* Abils with spells/stones/etc  */
		public CharPointData points = new CharPointData();	/* Points                        */
		public CharSpecialData charSpecials = new CharSpecialData();	/* PC/NPC specials	  */
		public PlayerSpecialData playerSpecials;	/* PC specials		  */
		public MobSpecialData mobSpecials = new MobSpecialData();	/* NPC specials		  */

		public AffectedType affected;		/* affected by what spells       */
		public ObjData[] equipment = new ObjData[NUM_WEARS];	/* Equipment array               */

		public ObjData carrying;		/* Head of list                  */
		public DescriptorData desc;		/* NULL for mobiles              */

		public CharData nextInRoom;		/* For room->people - list         */
		public CharData next;			/* For either monster or ppl-list  */
		public CharData nextFighting;		/* For fighting list               */

		public FollowType followers;		/* List of chars followers       */
		public CharData master;			/* Who is char following?        */
	}
/* ====================================================================== */

/* ==================== File Structure for Player ======================= */
/*             BEWARE: Changing it will ruin the playerfile		  */
/* 64-bit Linux layout: 1608 bytes per record                                */
	public static class CharFileU {
		public static final int SIZE = 1608;

		/* char_player_data */
		public String name;			/* char[MAX_NAME_LENGTH+1]  @0   */
		public String description;		/* char[EXDSCR_LENGTH]      @21  */
		public String title;			/* char[MAX_TITLE_LENGTH+1] @261 */
		public int sex;				/* @342 */
		public int chclass;			/* @343 */
		public int level;			/* @344 */
		public int hometown;			/* sh_int @346 */
		public long birth;			/* Time of birth of character     @352 */
		public int played;			/* Number of secs played in total @360 */
		public int weight;			/* ubyte @364 */
		public int height;			/* ubyte @365 */

		public String pwd;			/* character's password char[MAX_PWD_LENGTH+1] @366 */

		public CharSpecialDataSaved charSpecialsSaved = new CharSpecialDataSaved();		/* @384 */
		public PlayerSpecialDataSaved playerSpecialsSaved = new PlayerSpecialDataSaved();	/* @432 */
		public CharAbilityData abilities = new CharAbilityData();				/* @760 */
		public CharPointData points = new CharPointData();					/* @768 */
		public AffectedType[] affected = new AffectedType[MAX_AFFECT];				/* @800 */

		public long lastLogon;			/* Time (in secs) of last logon @1568 */
		public String host;			/* host of last logon char[HOST_LENGTH+1] @1576 */

		public CharFileU() {
			for (int i = 0; i < MAX_AFFECT; i++)
				affected[i] = new AffectedType();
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
			for (int i = 0; i < MAX_AFFECT; i++)
				c.affected[i] = AffectedType.read(b, o + 800 + AffectedType.SIZE * i);
			c.lastLogon = b.getLong(o + 1568);
			c.host = getCstr(b, o + 1576, HOST_LENGTH + 1);
			return c;
		}

		/* Write one record at byte offset 'o' (padding bytes are zeroed). */
		public void write(ByteBuffer b, int o) {
			for (int i = 0; i < SIZE; i++)
				b.put(o + i, (byte) 0);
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
			for (int i = 0; i < MAX_AFFECT; i++)
				affected[i].write(b, o + 800 + AffectedType.SIZE * i);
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

	public static class DescriptorData {
		public int descriptor;			/* file descriptor for socket (socket_t)	*/
		public java.nio.channels.SocketChannel channel;	/* Java: the socket behind 'descriptor'	*/
		public String host;			/* hostname				*/
		public int badPws;			/* number of bad pw attemps this login	*/
		public int idleTics;			/* tics idle at password prompt		*/
		public int connected;			/* mode of 'connectedness'		*/
		public int descNum;			/* unique num assigned to desc		*/
		public long loginTime;			/* when the person connected		*/
		public String showstrHead;		/* for keeping track of an internal str	*/
		public String[] showstrVector;		/* for paging through texts		*/
		public int showstrCount;		/* number of pages to page through	*/
		public int showstrPage;		/* which page are we currently showing?	*/
		public StrRef str;			/* for the modify-str system		*/
		public long maxStr;			/*		-			*/
		public long mailTo;			/* name for mail system			*/
		public int hasPrompt;			/* is the user at a prompt?             */
		public StringBuilder inbuf = new StringBuilder();	/* buffer for raw input (C char[MAX_RAW_INPUT_LENGTH])	*/
		public String lastInput = "";	/* the last input		*/
				public StringBuilder output = new StringBuilder();	/* the current output buffer (C char*)	*/
		public String[] history;		/* History of commands, for ! mostly.	*/
		public int historyPos;			/* Circular array position.		*/
		public int bufptr;			/* ptr to end of current output		*/
		public int bufspace;			/* space left in the output buffer	*/
		public TxtBlock largeOutbuf;		/* ptr to large buffer, if we need it */
		public TxtQ input = new TxtQ();		/* q of unprocessed input		*/
		public CharData character;		/* linked to char			*/
		public CharData original;		/* original char if switched		*/
		public DescriptorData snooping;		/* Who is this char snooping		*/
		public DescriptorData snoopBy;		/* And who is snooping this char	*/
		public DescriptorData next;		/* link to next descriptor		*/
	}

/* other miscellaneous structures ***************************************/

	public static class MsgType {
		public String attackerMsg;	/* message to attacker */
		public String victimMsg;	/* message to victim   */
		public String roomMsg;		/* message to room     */
	}

	public static class MessageType {
		public MsgType dieMsg = new MsgType();		/* messages when death			*/
		public MsgType missMsg = new MsgType();	/* messages when miss			*/
		public MsgType hitMsg = new MsgType();		/* messages when hit			*/
		public MsgType godMsg = new MsgType();		/* messages when hit on god		*/
		public MessageType next;			/* to next messages of this kind.	*/
	}

	public static class MessageList {
		public int aType;			/* Attack type				*/
		public int numberOfAttacks;		/* How many attack messages to chose from. */
		public MessageType msg;			/* List of messages.			*/
	}

	public static class DexSkillType {
		public int pPocket;
		public int pLocks;
		public int traps;
		public int sneak;
		public int hide;
		public DexSkillType() {}
		public DexSkillType(int pPocket, int pLocks, int traps, int sneak, int hide) {
			this.pPocket = pPocket; this.pLocks = pLocks; this.traps = traps;
			this.sneak = sneak; this.hide = hide;
		}
	}

	public static class DexAppType {
		public int reaction;
		public int missAtt;
		public int defensive;
		public DexAppType() {}
		public DexAppType(int reaction, int missAtt, int defensive) {
			this.reaction = reaction; this.missAtt = missAtt; this.defensive = defensive;
		}
	}

	public static class StrAppType {
		public int tohit;	/* To Hit (THAC0) Bonus/Penalty        */
		public int todam;	/* Damage Bonus/Penalty                */
		public int carryW;	/* Maximum weight that can be carrried */
		public int wieldW;	/* Maximum weight that can be wielded  */
		public StrAppType() {}
		public StrAppType(int tohit, int todam, int carryW, int wieldW) {
			this.tohit = tohit; this.todam = todam; this.carryW = carryW; this.wieldW = wieldW;
		}
	}

	public static class WisAppType {
		public int bonus;	/* how many practices player gains per lev */
		public WisAppType() {}
		public WisAppType(int bonus) { this.bonus = bonus; }
	}

	public static class IntAppType {
		public int learn;	/* how many % a player learns a spell/skill */
		public IntAppType() {}
		public IntAppType(int learn) { this.learn = learn; }
	}

	public static class ConAppType {
		public int hitp;
		public int shock;
		public ConAppType() {}
		public ConAppType(int hitp, int shock) { this.hitp = hitp; this.shock = shock; }
	}

	public static class WeatherData {
		public int pressure;	/* How is the pressure ( Mb ) */
		public int change;	/* How fast and what way does it change. */
		public int sky;		/* How is the sky. */
		public int sunlight;	/* And how much sun. */
	}

/*
 * Element in monster and object index-tables.
 *
 * NOTE: Assumes sizeof(mob_vnum) >= sizeof(obj_vnum)
 */
	public static class IndexData {
		public int vnum;	/* virtual number of this mob/obj		*/
		public int number;	/* number of existing units of this mob/obj	*/
		public Special func;
	}

	public static class GuildInfoType {
		public int pcClass;
		public int guildRoom;
		public int direction;
		public GuildInfoType() {}
		public GuildInfoType(int pcClass, int guildRoom, int direction) {
			this.pcClass = pcClass; this.guildRoom = guildRoom; this.direction = direction;
		}
	}
}
