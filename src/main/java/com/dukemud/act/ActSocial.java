// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.social.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.social.c                                  Part of CircleMUD *
// *  Usage: Functions to handle socials                                     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Game.game;

import com.dukemud.CFile;
import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.CommandRegistry;
import com.dukemud.Db;
import com.dukemud.Handler;
import com.dukemud.Interpreter;
import com.dukemud.Scanf;
import com.dukemud.Structs;
import com.dukemud.Utils;
import com.dukemud.model.CharData;
import com.dukemud.type.Position;
import com.dukemud.type.Sex;

/** Port of act.social.c: functions to handle socials. */
public final class ActSocial {
  private ActSocial() {}

  /* local globals */

  public static class SocialMessg {
    public int actNr;
    public boolean hide;
    public Position minVictimPosition; /* Position of victim */

    /* No argument was supplied */
    public String charNoArg;
    public String othersNoArg;

    /* An argument was there, and a victim was found */
    public String charFound; /* if NULL, read no further, ignore args */
    public String othersFound;
    public String victFound;

    /* An argument was there, but no victim was found */
    public String notFound;

    /* The victim turned out to be the character */
    public String charAuto;
    public String othersAuto;
  }

  public static int findAction(Command command) {
    int cmd =
        command == null
            ? 0
            : command.index(); /* C: the row number; 0 (RESERVED) when not run for a command */
    int bot;
    int top;
    int mid;

    bot = 0;
    top = game.listTop;

    if (top < 0) {
      return (-1);
    }

    for (; ; ) {
      mid = (bot + top) / 2;

      if (game.socMessList[mid].actNr == cmd) {
        return (mid);
      }
      if (bot >= top) {
        return (-1);
      }

      if (game.socMessList[mid].actNr > cmd) {
        top = --mid;
      } else {
        bot = ++mid;
      }
    }
  }

  public static void doAction(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    int actNr;
    SocialMessg action;
    CharData vict;

    if ((actNr = findAction(cmd)) < 0) {
      Comm.sendToChar(ch, "That action is not supported.\r\n");
      return;
    }
    action = game.socMessList[actNr];

    if (action.charFound != null && argument != null) {
      Interpreter.oneArgument(argument, buf);
    } else {
      buf.setLength(0);
    }

    if (buf.length() == 0) {
      Comm.sendToChar(ch, "%s\r\n", action.charNoArg);
      Comm.act(action.othersNoArg, action.hide, ch, null, null, Comm.TO_ROOM);
      return;
    }
    if ((vict = Handler.getCharVis(ch, buf.toString(), null, Handler.FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "%s\r\n", action.notFound);
    } else if (vict == ch) {
      Comm.sendToChar(ch, "%s\r\n", action.charAuto);
      Comm.act(action.othersAuto, action.hide, ch, null, null, Comm.TO_ROOM);
    } else {
      if (vict.getPos().isBelow(action.minVictimPosition)) {
        Comm.act(
            "$N is not in a proper position for that.",
            false,
            ch,
            null,
            vict,
            Comm.TO_CHAR | Comm.TO_SLEEP);
      } else {
        Comm.act(action.charFound, false, ch, null, vict, Comm.TO_CHAR | Comm.TO_SLEEP);
        Comm.act(action.othersFound, action.hide, ch, null, vict, Comm.TO_NOTVICT);
        Comm.act(action.victFound, action.hide, ch, null, vict, Comm.TO_VICT);
      }
    }
  }

  public static void doInsult(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg = new StringBuilder();
    CharData victim;

    Interpreter.oneArgument(argument, arg);

    if (arg.length() > 0) {
      if ((victim = Handler.getCharVis(ch, arg.toString(), null, Handler.FIND_CHAR_ROOM)) == null) {
        Comm.sendToChar(ch, "Can't hear you!\r\n");
      } else {
        if (victim != ch) {
          Comm.sendToChar(ch, "You insult %s.\r\n", victim.getName());

          switch (Utils.randNumber(0, 2)) {
            case 0:
              if (ch.getSex() == Sex.MALE) {
                if (victim.getSex() == Sex.MALE) {
                  Comm.act(
                      "$n accuses you of fighting like a woman!",
                      false,
                      ch,
                      null,
                      victim,
                      Comm.TO_VICT);
                } else {
                  Comm.act(
                      "$n says that women can't fight.", false, ch, null, victim, Comm.TO_VICT);
                }
              } else {
                /* Ch == Woman */
                if (victim.getSex() == Sex.MALE) {
                  Comm.act(
                      "$n accuses you of having the smallest... (brain?)",
                      false,
                      ch,
                      null,
                      victim,
                      Comm.TO_VICT);
                } else {
                  Comm.act(
                      "$n tells you that you'd lose a beauty contest against a troll.",
                      false,
                      ch,
                      null,
                      victim,
                      Comm.TO_VICT);
                }
              }
              break;
            case 1:
              Comm.act("$n calls your mother a bitch!", false, ch, null, victim, Comm.TO_VICT);
              break;
            default:
              Comm.act("$n tells you to get lost!", false, ch, null, victim, Comm.TO_VICT);
              break;
          } /* end switch */

          Comm.act("$n insults $N.", true, ch, null, victim, Comm.TO_NOTVICT);
        } else {
          /* ch == victim */
          Comm.sendToChar(ch, "You feel insulted.\r\n");
        }
      }
    } else {
      Comm.sendToChar(ch, "I'm sure you don't want to insult *everybody*...\r\n");
    }
  }

  public static String freadAction(CFile fl, int nr) {
    String buf;

    buf = fl.fgets(Structs.MAX_STRING_LENGTH);
    if (fl.feof()) {
      Utils.log("SYSERR: fread_action: unexpected EOF near action #%d", nr);
      Utils.exit(1);
    }
    if (buf != null && !buf.isEmpty() && buf.charAt(0) == '#') {
      return null;
    }

    /* buf[strlen(buf) - 1] = '\0'; */
    return buf.substring(0, buf.length() - 1);
  }

  public static void freeSocialMessages() {
    game.socMessList = null; /* garbage collected */
  }

  public static void bootSocialMessages() {
    CFile fl;
    int nr;
    int i;
    int hide;
    int minPos;
    int currSoc = -1;
    String nextSoc = "";
    SocialMessg temp;
    Scanf.Result r;

    /* open social file */
    if ((fl = CFile.fopen(Db.SOCMESS_FILE, "r")) == null) {
      Utils.log("SYSERR: can't open socials file '%s': %s", Db.SOCMESS_FILE, CFile.strerrorLast);
      Utils.exit(1);
    }
    /* count socials & allocate space */
    for (Command c : CommandRegistry.ALL) {
      if (c.handler() == ACMD_DO_ACTION) {
        game.listTop++;
      }
    }

    game.socMessList = new SocialMessg[game.listTop + 1];
    for (i = 0; i <= game.listTop; i++) {
      game.socMessList[i] = new SocialMessg();
    }

    /* now read 'em */
    for (; ; ) {
      r = fl.fscanf(" %s ");
      if (r.count == 1) {
        nextSoc = r.s(0);
      }
      if (!nextSoc.isEmpty() && nextSoc.charAt(0) == '$') {
        break;
      }
      if (r.count != 1 && fl.feof()) /* C would loop on the stale buffer forever */ {
        break;
      }
      r = fl.fscanf(" %d %d \n");
      if (r.count != 2) {
        Utils.log("SYSERR: format error in social file near social '%s'", nextSoc);
        Utils.exit(1);
      }
      hide = r.i(0);
      minPos = r.i(1);
      if (++currSoc > game.listTop) {
        Utils.log("SYSERR: Ran out of slots in social array. (%d > %d)", currSoc, game.listTop);
        break;
      }

      /* read the stuff */
      Command found = CommandRegistry.find(nextSoc);
      game.socMessList[currSoc].actNr = nr = found == null ? -1 : found.index();
      game.socMessList[currSoc].hide = hide != 0;
      game.socMessList[currSoc].minVictimPosition = Position.fromValue(minPos);

      game.socMessList[currSoc].charNoArg = freadAction(fl, nr);
      game.socMessList[currSoc].othersNoArg = freadAction(fl, nr);
      game.socMessList[currSoc].charFound = freadAction(fl, nr);

      /* if no char_found, the rest is to be ignored */
      if (game.socMessList[currSoc].charFound == null) {
        continue;
      }

      game.socMessList[currSoc].othersFound = freadAction(fl, nr);
      game.socMessList[currSoc].victFound = freadAction(fl, nr);
      game.socMessList[currSoc].notFound = freadAction(fl, nr);
      game.socMessList[currSoc].charAuto = freadAction(fl, nr);
      game.socMessList[currSoc].othersAuto = freadAction(fl, nr);

      /* If social not found, re-use this slot.  'curr_soc' will be reincremented. */
      if (nr < 0) {
        Utils.log("SYSERR: Unknown social '%s' in social file.", nextSoc);
        game.socMessList[currSoc--] = new SocialMessg(); /* memset(..., 0, sizeof) */
        continue;
      }

      /* If the command we found isn't do_action, we didn't count it for the CREATE(). */
      if (found.handler() != ACMD_DO_ACTION) {
        Utils.log("SYSERR: Social '%s' already assigned to a command.", nextSoc);
        game.socMessList[currSoc--] = new SocialMessg();
      }
    }

    /* close file & set top */
    fl.fclose();
    game.listTop = currSoc;

    /* now, sort 'em */
    for (currSoc = 0; currSoc < game.listTop; currSoc++) {
      minPos = currSoc;
      for (i = currSoc + 1; i <= game.listTop; i++) {
        if (game.socMessList[i].actNr < game.socMessList[minPos].actNr) {
          minPos = i;
        }
      }
      if (currSoc != minPos) {
        temp = game.socMessList[currSoc];
        game.socMessList[currSoc] = game.socMessList[minPos];
        game.socMessList[minPos] = temp;
      }
    }
  }

  /*
   * Identity handles so do_commands can tell socials from other commands (C compares function
   * pointers).
   */
  public static final Interpreter.Acmd ACMD_DO_ACTION = ActSocial::doAction;
  public static final Interpreter.Acmd ACMD_DO_INSULT = ActSocial::doInsult;
}
