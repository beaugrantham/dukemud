// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): interpreter.c, interpreter.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: interpreter.c                                 Part of CircleMUD *
// *  Usage: parse user commands, search for specials, call ACMD functions   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: interpreter.h                                 Part of CircleMUD *
// *  Usage: header file: public procs, macro defs, subcommand defines       *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Interpreter.SCMD_ASK;
import static com.dukemud.Interpreter.SCMD_AUCTION;
import static com.dukemud.Interpreter.SCMD_AUTOEXIT;
import static com.dukemud.Interpreter.SCMD_BRIEF;
import static com.dukemud.Interpreter.SCMD_BUG;
import static com.dukemud.Interpreter.SCMD_CLEAR;
import static com.dukemud.Interpreter.SCMD_CLOSE;
import static com.dukemud.Interpreter.SCMD_COMMANDS;
import static com.dukemud.Interpreter.SCMD_COMPACT;
import static com.dukemud.Interpreter.SCMD_CREDITS;
import static com.dukemud.Interpreter.SCMD_DATE;
import static com.dukemud.Interpreter.SCMD_DEAF;
import static com.dukemud.Interpreter.SCMD_DONATE;
import static com.dukemud.Interpreter.SCMD_DOWN;
import static com.dukemud.Interpreter.SCMD_DRINK;
import static com.dukemud.Interpreter.SCMD_DROP;
import static com.dukemud.Interpreter.SCMD_EAST;
import static com.dukemud.Interpreter.SCMD_EAT;
import static com.dukemud.Interpreter.SCMD_ECHO;
import static com.dukemud.Interpreter.SCMD_EMOTE;
import static com.dukemud.Interpreter.SCMD_FILL;
import static com.dukemud.Interpreter.SCMD_FREEZE;
import static com.dukemud.Interpreter.SCMD_GOSSIP;
import static com.dukemud.Interpreter.SCMD_GRATZ;
import static com.dukemud.Interpreter.SCMD_HANDBOOK;
import static com.dukemud.Interpreter.SCMD_HIT;
import static com.dukemud.Interpreter.SCMD_HOLLER;
import static com.dukemud.Interpreter.SCMD_HOLYLIGHT;
import static com.dukemud.Interpreter.SCMD_IDEA;
import static com.dukemud.Interpreter.SCMD_IMMLIST;
import static com.dukemud.Interpreter.SCMD_IMOTD;
import static com.dukemud.Interpreter.SCMD_INFO;
import static com.dukemud.Interpreter.SCMD_JUNK;
import static com.dukemud.Interpreter.SCMD_LOCK;
import static com.dukemud.Interpreter.SCMD_LOOK;
import static com.dukemud.Interpreter.SCMD_MOTD;
import static com.dukemud.Interpreter.SCMD_MURDER;
import static com.dukemud.Interpreter.SCMD_NEWS;
import static com.dukemud.Interpreter.SCMD_NOAUCTION;
import static com.dukemud.Interpreter.SCMD_NOGOSSIP;
import static com.dukemud.Interpreter.SCMD_NOGRATZ;
import static com.dukemud.Interpreter.SCMD_NOHASSLE;
import static com.dukemud.Interpreter.SCMD_NOREPEAT;
import static com.dukemud.Interpreter.SCMD_NORTH;
import static com.dukemud.Interpreter.SCMD_NOSUMMON;
import static com.dukemud.Interpreter.SCMD_NOTELL;
import static com.dukemud.Interpreter.SCMD_NOTITLE;
import static com.dukemud.Interpreter.SCMD_NOWIZ;
import static com.dukemud.Interpreter.SCMD_OPEN;
import static com.dukemud.Interpreter.SCMD_PARDON;
import static com.dukemud.Interpreter.SCMD_PICK;
import static com.dukemud.Interpreter.SCMD_POLICIES;
import static com.dukemud.Interpreter.SCMD_POOFIN;
import static com.dukemud.Interpreter.SCMD_POOFOUT;
import static com.dukemud.Interpreter.SCMD_POUR;
import static com.dukemud.Interpreter.SCMD_QECHO;
import static com.dukemud.Interpreter.SCMD_QSAY;
import static com.dukemud.Interpreter.SCMD_QUAFF;
import static com.dukemud.Interpreter.SCMD_QUEST;
import static com.dukemud.Interpreter.SCMD_QUIT;
import static com.dukemud.Interpreter.SCMD_READ;
import static com.dukemud.Interpreter.SCMD_RECITE;
import static com.dukemud.Interpreter.SCMD_REROLL;
import static com.dukemud.Interpreter.SCMD_ROOMFLAGS;
import static com.dukemud.Interpreter.SCMD_SHOUT;
import static com.dukemud.Interpreter.SCMD_SHUTDOWN;
import static com.dukemud.Interpreter.SCMD_SIP;
import static com.dukemud.Interpreter.SCMD_SLOWNS;
import static com.dukemud.Interpreter.SCMD_SOCIALS;
import static com.dukemud.Interpreter.SCMD_SOUTH;
import static com.dukemud.Interpreter.SCMD_SQUELCH;
import static com.dukemud.Interpreter.SCMD_TASTE;
import static com.dukemud.Interpreter.SCMD_THAW;
import static com.dukemud.Interpreter.SCMD_TRACK;
import static com.dukemud.Interpreter.SCMD_TYPO;
import static com.dukemud.Interpreter.SCMD_UNAFFECT;
import static com.dukemud.Interpreter.SCMD_UNLOCK;
import static com.dukemud.Interpreter.SCMD_UP;
import static com.dukemud.Interpreter.SCMD_UPTIME;
import static com.dukemud.Interpreter.SCMD_USE;
import static com.dukemud.Interpreter.SCMD_VERSION;
import static com.dukemud.Interpreter.SCMD_WEST;
import static com.dukemud.Interpreter.SCMD_WHISPER;
import static com.dukemud.Interpreter.SCMD_WHOAMI;
import static com.dukemud.Interpreter.SCMD_WIZHELP;
import static com.dukemud.Interpreter.SCMD_WIZLIST;

import com.dukemud.act.ActComm;
import com.dukemud.act.ActInformative;
import com.dukemud.act.ActItem;
import com.dukemud.act.ActMovement;
import com.dukemud.act.ActOffensive;
import com.dukemud.act.ActOther;
import com.dukemud.act.ActSocial;
import com.dukemud.act.ActWizard;
import com.dukemud.type.Position;
import java.util.List;

/**
 * The Master Command List(tm): C cmd_info[] of interpreter.c, as an ordered, immutable list
 * (without the C "\n" sentinel row). The order matters; see commandInterpreter().
 */
public final class CommandRegistry {
  private CommandRegistry() {}

  /** C: cmd_info[] (row 0 is RESERVED, as in C) */
  public static final List<Command> ALL =
      List.of(
          new Command("RESERVED", Position.DEAD, null, 0, 0),
          new Command("north", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_NORTH),
          new Command("east", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_EAST),
          new Command("south", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_SOUTH),
          new Command("west", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_WEST),
          new Command("up", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_UP),
          new Command("down", Position.STANDING, ActMovement.ACMD_DO_MOVE, 0, SCMD_DOWN),
          new Command("at", Position.DEAD, ActWizard::doAt, Structs.LVL_IMMORT, 0),
          new Command("advance", Position.DEAD, ActWizard::doAdvance, Structs.LVL_IMPL, 0),
          new Command("alias", Position.DEAD, Interpreter::doAlias, 0, 0),
          new Command("accuse", Position.SITTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("applaud", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("assist", Position.FIGHTING, ActOffensive::doAssist, 1, 0),
          new Command("ask", Position.RESTING, ActComm::doSpecComm, 0, SCMD_ASK),
          new Command("auction", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_AUCTION),
          new Command("autoexit", Position.DEAD, ActOther::doGenTog, 0, SCMD_AUTOEXIT),
          new Command("bounce", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("backstab", Position.STANDING, ActOffensive::doBackstab, 1, 0),
          new Command("ban", Position.DEAD, Ban::doBan, Structs.LVL_GRGOD, 0),
          new Command("balance", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("bash", Position.FIGHTING, ActOffensive::doBash, 1, 0),
          new Command("beg", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("bleed", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("blush", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("bow", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("brb", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("brief", Position.DEAD, ActOther::doGenTog, 0, SCMD_BRIEF),
          new Command("burp", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("buy", Position.STANDING, ActOther::doNotHere, 0, 0),
          new Command("bug", Position.DEAD, ActOther::doGenWrite, 0, SCMD_BUG),
          new Command("cast", Position.SITTING, SpellParser::doCast, 1, 0),
          new Command("cackle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("check", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("chuckle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("clap", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("clear", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CLEAR),
          new Command("close", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_CLOSE),
          new Command("cls", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CLEAR),
          new Command("consider", Position.RESTING, ActInformative::doConsider, 0, 0),
          new Command("color", Position.DEAD, ActInformative::doColor, 0, 0),
          new Command("comfort", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("comb", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("commands", Position.DEAD, ActInformative::doCommands, 0, SCMD_COMMANDS),
          new Command("compact", Position.DEAD, ActOther::doGenTog, 0, SCMD_COMPACT),
          new Command("cough", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("credits", Position.DEAD, ActInformative::doGenPs, 0, SCMD_CREDITS),
          new Command("cringe", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("cry", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("cuddle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("curse", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("curtsey", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("dance", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("date", Position.DEAD, ActWizard::doDate, Structs.LVL_IMMORT, SCMD_DATE),
          new Command("daydream", Position.SLEEPING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("dc", Position.DEAD, ActWizard::doDc, Structs.LVL_GOD, 0),
          new Command("deposit", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("diagnose", Position.RESTING, ActInformative::doDiagnose, 0, 0),
          new Command("display", Position.DEAD, ActOther::doDisplay, 0, 0),
          new Command("donate", Position.RESTING, ActItem::doDrop, 0, SCMD_DONATE),
          new Command("drink", Position.RESTING, ActItem::doDrink, 0, SCMD_DRINK),
          new Command("drop", Position.RESTING, ActItem::doDrop, 0, SCMD_DROP),
          new Command("drool", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("eat", Position.RESTING, ActItem::doEat, 0, SCMD_EAT),
          new Command("echo", Position.SLEEPING, ActWizard::doEcho, Structs.LVL_IMMORT, SCMD_ECHO),
          new Command("emote", Position.RESTING, ActWizard::doEcho, 1, SCMD_EMOTE),
          new Command(":", Position.RESTING, ActWizard::doEcho, 1, SCMD_EMOTE),
          new Command("embrace", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("enter", Position.STANDING, ActMovement::doEnter, 0, 0),
          new Command("equipment", Position.SLEEPING, ActInformative::doEquipment, 0, 0),
          new Command("exits", Position.RESTING, ActInformative::doExits, 0, 0),
          new Command("examine", Position.SITTING, ActInformative::doExamine, 0, 0),
          new Command("force", Position.SLEEPING, ActWizard::doForce, Structs.LVL_GOD, 0),
          new Command("fart", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("fill", Position.STANDING, ActItem::doPour, 0, SCMD_FILL),
          new Command("flee", Position.FIGHTING, ActOffensive::doFlee, 1, 0),
          new Command("flip", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("flirt", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("follow", Position.RESTING, ActMovement::doFollow, 0, 0),
          new Command("fondle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command(
              "freeze", Position.DEAD, ActWizard::doWizutil, Structs.LVL_FREEZE, SCMD_FREEZE),
          new Command("french", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("frown", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("fume", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("get", Position.RESTING, ActItem::doGet, 0, 0),
          new Command("gasp", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("gecho", Position.DEAD, ActWizard::doGecho, Structs.LVL_GOD, 0),
          new Command("give", Position.RESTING, ActItem::doGive, 0, 0),
          new Command("giggle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("glare", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("goto", Position.SLEEPING, ActWizard::doGoto, Structs.LVL_IMMORT, 0),
          new Command("gold", Position.RESTING, ActInformative::doGold, 0, 0),
          new Command("gossip", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_GOSSIP),
          new Command("group", Position.RESTING, ActOther::doGroup, 1, 0),
          new Command("grab", Position.RESTING, ActItem::doGrab, 0, 0),
          new Command("grats", Position.SLEEPING, ActComm::doGenComm, 0, SCMD_GRATZ),
          new Command("greet", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("grin", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("groan", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("grope", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("grovel", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("growl", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("gsay", Position.SLEEPING, ActComm::doGsay, 0, 0),
          new Command("gtell", Position.SLEEPING, ActComm::doGsay, 0, 0),
          new Command("help", Position.DEAD, ActInformative::doHelp, 0, 0),
          new Command(
              "handbook",
              Position.DEAD,
              ActInformative::doGenPs,
              Structs.LVL_IMMORT,
              SCMD_HANDBOOK),
          new Command("hcontrol", Position.DEAD, House::doHcontrol, Structs.LVL_GRGOD, 0),
          new Command("hiccup", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("hide", Position.RESTING, ActOther::doHide, 1, 0),
          new Command("hit", Position.FIGHTING, ActOffensive::doHit, 0, SCMD_HIT),
          new Command("hold", Position.RESTING, ActItem::doGrab, 1, 0),
          new Command("holler", Position.RESTING, ActComm::doGenComm, 1, SCMD_HOLLER),
          new Command(
              "holylight", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_HOLYLIGHT),
          new Command("hop", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("house", Position.RESTING, House::doHouse, 0, 0),
          new Command("hug", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("inventory", Position.DEAD, ActInformative::doInventory, 0, 0),
          new Command("idea", Position.DEAD, ActOther::doGenWrite, 0, SCMD_IDEA),
          new Command(
              "imotd", Position.DEAD, ActInformative::doGenPs, Structs.LVL_IMMORT, SCMD_IMOTD),
          new Command("immlist", Position.DEAD, ActInformative::doGenPs, 0, SCMD_IMMLIST),
          new Command("info", Position.SLEEPING, ActInformative::doGenPs, 0, SCMD_INFO),
          new Command("insult", Position.RESTING, ActSocial.ACMD_DO_INSULT, 0, 0),
          new Command("invis", Position.DEAD, ActWizard::doInvis, Structs.LVL_IMMORT, 0),
          new Command("junk", Position.RESTING, ActItem::doDrop, 0, SCMD_JUNK),
          new Command("kill", Position.FIGHTING, ActOffensive::doKill, 0, 0),
          new Command("kick", Position.FIGHTING, ActOffensive::doKick, 1, 0),
          new Command("kiss", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("look", Position.RESTING, ActInformative::doLook, 0, SCMD_LOOK),
          new Command("laugh", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("last", Position.DEAD, ActWizard::doLast, Structs.LVL_GOD, 0),
          new Command("leave", Position.STANDING, ActMovement::doLeave, 0, 0),
          new Command("levels", Position.DEAD, ActInformative::doLevels, 0, 0),
          new Command("list", Position.STANDING, ActOther::doNotHere, 0, 0),
          new Command("lick", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("lock", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_LOCK),
          new Command("load", Position.DEAD, ActWizard::doLoad, Structs.LVL_GOD, 0),
          new Command("love", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("moan", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("motd", Position.DEAD, ActInformative::doGenPs, 0, SCMD_MOTD),
          new Command("mail", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("massage", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("mute", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_SQUELCH),
          new Command("murder", Position.FIGHTING, ActOffensive::doHit, 0, SCMD_MURDER),
          new Command("news", Position.SLEEPING, ActInformative::doGenPs, 0, SCMD_NEWS),
          new Command("nibble", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("nod", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("noauction", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOAUCTION),
          new Command("nogossip", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOGOSSIP),
          new Command("nograts", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOGRATZ),
          new Command(
              "nohassle", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_NOHASSLE),
          new Command("norepeat", Position.DEAD, ActOther::doGenTog, 0, SCMD_NOREPEAT),
          new Command("noshout", Position.SLEEPING, ActOther::doGenTog, 1, SCMD_DEAF),
          new Command("nosummon", Position.DEAD, ActOther::doGenTog, 1, SCMD_NOSUMMON),
          new Command("notell", Position.DEAD, ActOther::doGenTog, 1, SCMD_NOTELL),
          new Command(
              "notitle", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_NOTITLE),
          new Command("nowiz", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_NOWIZ),
          new Command("nudge", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("nuzzle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("olc", Position.DEAD, Olc::doOlc, Structs.LVL_IMPL, 0),
          new Command("order", Position.RESTING, ActOffensive::doOrder, 1, 0),
          new Command("offer", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("open", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_OPEN),
          new Command("put", Position.RESTING, ActItem::doPut, 0, 0),
          new Command("pat", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("page", Position.DEAD, ActComm::doPage, Structs.LVL_GOD, 0),
          new Command("pardon", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_PARDON),
          new Command("peer", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("pick", Position.STANDING, ActMovement::doGenDoor, 1, SCMD_PICK),
          new Command("point", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("poke", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("policy", Position.DEAD, ActInformative::doGenPs, 0, SCMD_POLICIES),
          new Command("ponder", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command(
              "poofin", Position.DEAD, ActWizard::doPoofset, Structs.LVL_IMMORT, SCMD_POOFIN),
          new Command(
              "poofout", Position.DEAD, ActWizard::doPoofset, Structs.LVL_IMMORT, SCMD_POOFOUT),
          new Command("pour", Position.STANDING, ActItem::doPour, 0, SCMD_POUR),
          new Command("pout", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("prompt", Position.DEAD, ActOther::doDisplay, 0, 0),
          new Command("practice", Position.RESTING, ActOther::doPractice, 1, 0),
          new Command("pray", Position.SITTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("puke", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("punch", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("purr", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("purge", Position.DEAD, ActWizard::doPurge, Structs.LVL_GOD, 0),
          new Command("quaff", Position.RESTING, ActOther::doUse, 0, SCMD_QUAFF),
          new Command("qecho", Position.DEAD, ActComm::doQcomm, Structs.LVL_IMMORT, SCMD_QECHO),
          new Command("quest", Position.DEAD, ActOther::doGenTog, 0, SCMD_QUEST),
          new Command("qui", Position.DEAD, ActOther::doQuit, 0, 0),
          new Command("quit", Position.DEAD, ActOther::doQuit, 0, SCMD_QUIT),
          new Command("qsay", Position.RESTING, ActComm::doQcomm, 0, SCMD_QSAY),
          new Command("reply", Position.SLEEPING, ActComm::doReply, 0, 0),
          new Command("rest", Position.RESTING, ActMovement::doRest, 0, 0),
          new Command("read", Position.RESTING, ActInformative::doLook, 0, SCMD_READ),
          new Command("reload", Position.DEAD, Db::doReboot, Structs.LVL_IMPL, 0),
          new Command("recite", Position.RESTING, ActOther::doUse, 0, SCMD_RECITE),
          new Command("receive", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("remove", Position.RESTING, ActItem::doRemove, 0, 0),
          new Command("rent", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("report", Position.RESTING, ActOther::doReport, 0, 0),
          new Command(
              "reroll", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GRGOD, SCMD_REROLL),
          new Command("rescue", Position.FIGHTING, ActOffensive::doRescue, 1, 0),
          new Command("restore", Position.DEAD, ActWizard::doRestore, Structs.LVL_GOD, 0),
          new Command("return", Position.DEAD, ActWizard::doReturn, 0, 0),
          new Command("roll", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command(
              "roomflags", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMMORT, SCMD_ROOMFLAGS),
          new Command("ruffle", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("say", Position.RESTING, ActComm::doSay, 0, 0),
          new Command("'", Position.RESTING, ActComm::doSay, 0, 0),
          new Command("save", Position.SLEEPING, ActOther::doSave, 0, 0),
          new Command("score", Position.DEAD, ActInformative::doScore, 0, 0),
          new Command("scream", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sell", Position.STANDING, ActOther::doNotHere, 0, 0),
          new Command("send", Position.SLEEPING, ActWizard::doSend, Structs.LVL_GOD, 0),
          new Command("set", Position.DEAD, ActWizard::doSet, Structs.LVL_GOD, 0),
          new Command("shout", Position.RESTING, ActComm::doGenComm, 0, SCMD_SHOUT),
          new Command("shake", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("shiver", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("show", Position.DEAD, ActWizard::doShow, Structs.LVL_IMMORT, 0),
          new Command("shrug", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("shutdow", Position.DEAD, ActWizard::doShutdown, Structs.LVL_IMPL, 0),
          new Command(
              "shutdown", Position.DEAD, ActWizard::doShutdown, Structs.LVL_IMPL, SCMD_SHUTDOWN),
          new Command("sigh", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sing", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sip", Position.RESTING, ActItem::doDrink, 0, SCMD_SIP),
          new Command("sit", Position.RESTING, ActMovement::doSit, 0, 0),
          new Command("skillset", Position.SLEEPING, Modify::doSkillset, Structs.LVL_GRGOD, 0),
          new Command("sleep", Position.SLEEPING, ActMovement::doSleep, 0, 0),
          new Command("slap", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("slowns", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMPL, SCMD_SLOWNS),
          new Command("smile", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("smirk", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("snicker", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("snap", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("snarl", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sneeze", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sneak", Position.STANDING, ActOther::doSneak, 1, 0),
          new Command("sniff", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("snore", Position.SLEEPING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command(
              "snowball", Position.STANDING, ActSocial.ACMD_DO_ACTION, Structs.LVL_IMMORT, 0),
          new Command("snoop", Position.DEAD, ActWizard::doSnoop, Structs.LVL_GOD, 0),
          new Command("snuggle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("socials", Position.DEAD, ActInformative::doCommands, 0, SCMD_SOCIALS),
          new Command("split", Position.SITTING, ActOther::doSplit, 1, 0),
          new Command("spank", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("spit", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("squeeze", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("stand", Position.RESTING, ActMovement::doStand, 0, 0),
          new Command("stare", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("stat", Position.DEAD, ActWizard::doStat, Structs.LVL_IMMORT, 0),
          new Command("steal", Position.STANDING, ActOther::doSteal, 1, 0),
          new Command("steam", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("stroke", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("strut", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("sulk", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("switch", Position.DEAD, ActWizard::doSwitch, Structs.LVL_GRGOD, 0),
          new Command("syslog", Position.DEAD, ActWizard::doSyslog, Structs.LVL_IMMORT, 0),
          new Command("tell", Position.DEAD, ActComm::doTell, 0, 0),
          new Command("tackle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("take", Position.RESTING, ActItem::doGet, 0, 0),
          new Command("tango", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("taunt", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("taste", Position.RESTING, ActItem::doEat, 0, SCMD_TASTE),
          new Command("teleport", Position.DEAD, ActWizard::doTeleport, Structs.LVL_GOD, 0),
          new Command("thank", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("think", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("thaw", Position.DEAD, ActWizard::doWizutil, Structs.LVL_FREEZE, SCMD_THAW),
          new Command("title", Position.DEAD, ActOther::doTitle, 0, 0),
          new Command("tickle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("time", Position.DEAD, ActInformative::doTime, 0, 0),
          new Command("toggle", Position.DEAD, ActInformative::doToggle, 0, 0),
          new Command("track", Position.STANDING, Graph::doTrack, 0, 0),
          new Command("trackthru", Position.DEAD, ActOther::doGenTog, Structs.LVL_IMPL, SCMD_TRACK),
          new Command("transfer", Position.SLEEPING, ActWizard::doTrans, Structs.LVL_GOD, 0),
          new Command("twiddle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("typo", Position.DEAD, ActOther::doGenWrite, 0, SCMD_TYPO),
          new Command("unlock", Position.SITTING, ActMovement::doGenDoor, 0, SCMD_UNLOCK),
          new Command("ungroup", Position.DEAD, ActOther::doUngroup, 0, 0),
          new Command("unban", Position.DEAD, Ban::doUnban, Structs.LVL_GRGOD, 0),
          new Command(
              "unaffect", Position.DEAD, ActWizard::doWizutil, Structs.LVL_GOD, SCMD_UNAFFECT),
          new Command("uptime", Position.DEAD, ActWizard::doDate, Structs.LVL_IMMORT, SCMD_UPTIME),
          new Command("use", Position.SITTING, ActOther::doUse, 1, SCMD_USE),
          new Command("users", Position.DEAD, ActInformative::doUsers, Structs.LVL_IMMORT, 0),
          new Command("value", Position.STANDING, ActOther::doNotHere, 0, 0),
          new Command("version", Position.DEAD, ActInformative::doGenPs, 0, SCMD_VERSION),
          new Command("visible", Position.RESTING, ActOther::doVisible, 1, 0),
          new Command("vnum", Position.DEAD, ActWizard::doVnum, Structs.LVL_IMMORT, 0),
          new Command("vstat", Position.DEAD, ActWizard::doVstat, Structs.LVL_IMMORT, 0),
          new Command("wake", Position.SLEEPING, ActMovement::doWake, 0, 0),
          new Command("wave", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("wear", Position.RESTING, ActItem::doWear, 0, 0),
          new Command("weather", Position.RESTING, ActInformative::doWeather, 0, 0),
          new Command("who", Position.DEAD, ActInformative::doWho, 0, 0),
          new Command("whoami", Position.DEAD, ActInformative::doGenPs, 0, SCMD_WHOAMI),
          new Command("where", Position.RESTING, ActInformative::doWhere, 1, 0),
          new Command("whisper", Position.RESTING, ActComm::doSpecComm, 0, SCMD_WHISPER),
          new Command("whine", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("whistle", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("wield", Position.RESTING, ActItem::doWield, 0, 0),
          new Command("wiggle", Position.STANDING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("wimpy", Position.DEAD, ActOther::doWimpy, 0, 0),
          new Command("wink", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("withdraw", Position.STANDING, ActOther::doNotHere, 1, 0),
          new Command("wiznet", Position.DEAD, ActWizard::doWiznet, Structs.LVL_IMMORT, 0),
          new Command(";", Position.DEAD, ActWizard::doWiznet, Structs.LVL_IMMORT, 0),
          new Command(
              "wizhelp",
              Position.SLEEPING,
              ActInformative::doCommands,
              Structs.LVL_IMMORT,
              SCMD_WIZHELP),
          new Command("wizlist", Position.DEAD, ActInformative::doGenPs, 0, SCMD_WIZLIST),
          new Command("wizlock", Position.DEAD, ActWizard::doWizlock, Structs.LVL_IMPL, 0),
          new Command("worship", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("write", Position.STANDING, ActComm::doWrite, 1, 0),
          new Command("yawn", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("yodel", Position.RESTING, ActSocial.ACMD_DO_ACTION, 0, 0),
          new Command("zreset", Position.DEAD, ActWizard::doZreset, Structs.LVL_GRGOD, 0));

  static {
    for (int i = 0; i < ALL.size(); i++) {
      ALL.get(i).index(i);
    }
  }

  /** The command in table row i (C: cmd_info[i]). */
  public static Command get(int i) {
    return ALL.get(i);
  }

  /**
   * First row whose name starts with what the player typed and that a character of this level may
   * use; null if there is none (C: the search loop of command_interpreter()).
   */
  public static Command lookup(String typed, int level) {
    for (Command c : ALL) {
      if (c.name().startsWith(typed)) {
        if (level >= c.minimumLevel()) {
          return c;
        }
      }
    }
    return null;
  }

  /**
   * C: find_command: used in specprocs, mostly. (Exactly) matches "command" to a command; null if
   * none.
   */
  public static Command find(String command) {
    for (Command c : ALL) {
      if (c.name().equals(command)) {
        return c;
      }
    }
    return null;
  }
}
