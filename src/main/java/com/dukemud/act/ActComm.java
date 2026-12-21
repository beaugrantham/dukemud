// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.comm.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.comm.c                                    Part of CircleMUD *
// *  Usage: Player-level communication commands                             *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.FIND_CHAR_WORLD;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.getObjInListVis;
import static com.dukemud.Handler.getPlayerVis;
import static com.dukemud.Screen.CCNRM;
import static com.dukemud.Screen.CCRED;
import static com.dukemud.Screen.COLOR_LEV;
import static com.dukemud.Screen.KGRN;
import static com.dukemud.Screen.KMAG;
import static com.dukemud.Screen.KNRM;
import static com.dukemud.Screen.KYEL;
import static com.dukemud.Screen.cCMP;
import static com.dukemud.Screen.cNRM;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_NOTE_LENGTH;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.UPPER;

import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.Config;
import com.dukemud.Interpreter;
import com.dukemud.Modify;
import com.dukemud.Structs.StrRef;
import com.dukemud.Utils;
import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.model.FollowType;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ConnectionState;
import com.dukemud.type.ItemType;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/** Port of act.comm.c: player-level communication commands. */
public final class ActComm {
  private ActComm() {}

  public static void doSay(CharData ch, String argument, Command cmd, int subcmd) {
    argument = Interpreter.skipSpaces(argument);

    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "Yes, but WHAT do you want to say?\r\n");
    } else {
      String buf = "$n says, '" + argument + "'";
      Comm.act(buf, false, ch, null, null, Comm.TO_ROOM);

      if (!ch.isNpc() && ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        Comm.sendToChar(ch, "%s", Config.OK);
      } else {
        argument = Interpreter.deleteDoubledollar(argument);
        Comm.sendToChar(ch, "You say, '%s'\r\n", argument);
      }
    }
  }

  public static void doGsay(CharData ch, String argument, Command cmd, int subcmd) {
    CharData k;
    FollowType f;

    argument = Interpreter.skipSpaces(argument);

    if (!ch.isAffectFlagged(AffectFlag.GROUP)) {
      Comm.sendToChar(ch, "But you are not the member of a group!\r\n");
      return;
    }
    if (argument.isEmpty()) {
      Comm.sendToChar(ch, "Yes, but WHAT do you want to group-say?\r\n");
    } else {
      if (ch.getMaster() != null) {
        k = ch.getMaster();
      } else {
        k = ch;
      }

      String buf = "$n tells the group, '" + argument + "'";

      if (k.isAffectFlagged(AffectFlag.GROUP) && (k != ch)) {
        Comm.act(buf, false, ch, null, k, Comm.TO_VICT | Comm.TO_SLEEP);
      }
      for (f = k.getFollowers(); f != null; f = f.getNext()) {
        if (f.getFollower().isAffectFlagged(AffectFlag.GROUP) && (f.getFollower() != ch)) {
          Comm.act(buf, false, ch, null, f.getFollower(), Comm.TO_VICT | Comm.TO_SLEEP);
        }
      }

      if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        Comm.sendToChar(ch, "%s", Config.OK);
      } else {
        Comm.sendToChar(ch, "You tell the group, '%s'\r\n", argument);
      }
    }
  }

  public static void performTell(CharData ch, CharData vict, String arg) {
    Comm.sendToChar(vict, "%s", CCRED(vict, cNRM));
    String buf = "$n tells you, '" + arg + "'";
    Comm.act(buf, false, ch, null, vict, Comm.TO_VICT | Comm.TO_SLEEP);
    Comm.sendToChar(vict, "%s", CCNRM(vict, cNRM));

    if (!ch.isNpc() && ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
      Comm.sendToChar(ch, "%s", Config.OK);
    } else {
      Comm.sendToChar(ch, "%s", CCRED(ch, cCMP));
      buf = "You tell $N, '" + arg + "'";
      Comm.act(buf, false, ch, null, vict, Comm.TO_CHAR | Comm.TO_SLEEP);
      Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
    }

    if (!vict.isNpc() && !ch.isNpc()) {
      vict.setLastTell(ch.getIdnum());
    }
  }

  public static boolean isTellOk(CharData ch, CharData vict) {
    if (ch == vict) {
      Comm.sendToChar(ch, "You try to tell yourself something.\r\n");
    } else if (!ch.isNpc() && ch.isPrefFlagged(PrefFlag.NOTELL)) {
      Comm.sendToChar(ch, "You can't tell other people while you have notell on.\r\n");
    } else if (game.world[ch.getInRoom()].isFlagged(RoomFlag.SOUNDPROOF)) {
      Comm.sendToChar(ch, "The walls seem to absorb your words.\r\n");
    } else if (!vict.isNpc() && vict.getDesc() == null) /* linkless */ {
      Comm.act("$E's linkless at the moment.", false, ch, null, vict, Comm.TO_CHAR | Comm.TO_SLEEP);
    } else if (vict.isPlayerFlagged(PlayerFlag.WRITING)) {
      Comm.act(
          "$E's writing a message right now; try again later.",
          false,
          ch,
          null,
          vict,
          Comm.TO_CHAR | Comm.TO_SLEEP);
    } else if ((!vict.isNpc() && vict.isPrefFlagged(PrefFlag.NOTELL))
        || game.world[vict.getInRoom()].isFlagged(RoomFlag.SOUNDPROOF)) {
      Comm.act("$E can't hear you.", false, ch, null, vict, Comm.TO_CHAR | Comm.TO_SLEEP);
    } else {
      return true;
    }

    return false;
  }

  /*
   * Yes, do_tell probably could be combined with whisper and ask, but
   * called frequently, and should IMHO be kept as tight as possible.
   */
  public static void doTell(CharData ch, String argument, Command cmd, int subcmd) {
    CharData vict = null;
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();

    Interpreter.halfChop(argument, buf, buf2);

    if (buf.length() == 0 || buf2.length() == 0) {
      Comm.sendToChar(ch, "Who do you wish to tell what??\r\n");
    } else if (ch.getLevel() < LVL_IMMORT
        && (vict = getPlayerVis(ch, buf.toString(), null, FIND_CHAR_WORLD)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if (ch.getLevel() >= LVL_IMMORT
        && (vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_WORLD)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if (isTellOk(ch, vict)) {
      performTell(ch, vict, buf2.toString());
    }
  }

  public static void doReply(CharData ch, String argument, Command cmd, int subcmd) {
    CharData tch = game.characterList;

    if (ch.isNpc()) {
      return;
    }

    argument = Interpreter.skipSpaces(argument);

    if (ch.getLastTell() == NOBODY) {
      Comm.sendToChar(ch, "You have nobody to reply to!\r\n");
    } else if (argument.isEmpty()) {
      Comm.sendToChar(ch, "What is your reply?\r\n");
    } else {
      /*
       * Make sure the person you're replying to is still playing by searching
       * for them.  Note, now last tell is stored as player IDnum instead of
       * a pointer, which is much better because it's safer, plus will still
       * work if someone logs out and back in again.
       */
      while (tch != null && (tch.isNpc() || tch.getIdnum() != ch.getLastTell())) {
        tch = tch.getNext();
      }

      if (tch == null) {
        Comm.sendToChar(ch, "They are no longer playing.\r\n");
      } else if (isTellOk(ch, tch)) {
        performTell(ch, tch, argument);
      }
    }
  }

  public static void doSpecComm(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder buf = new StringBuilder();
    StringBuilder buf2 = new StringBuilder();
    CharData vict;
    String actionSing;
    String actionPlur;
    String actionOthers;

    switch (subcmd) {
      case Interpreter.SCMD_WHISPER:
        actionSing = "whisper to";
        actionPlur = "whispers to";
        actionOthers = "$n whispers something to $N.";
        break;

      case Interpreter.SCMD_ASK:
        actionSing = "ask";
        actionPlur = "asks";
        actionOthers = "$n asks $N a question.";
        break;

      default:
        actionSing = "oops";
        actionPlur = "oopses";
        actionOthers = "$n is tongue-tied trying to speak with $N.";
        break;
    }

    Interpreter.halfChop(argument, buf, buf2);

    if (buf.length() == 0 || buf2.length() == 0) {
      Comm.sendToChar(ch, "Whom do you want to %s.. and what??\r\n", actionSing);
    } else if ((vict = getCharVis(ch, buf.toString(), null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if (vict == ch) {
      Comm.sendToChar(ch, "You can't get your mouth close enough to your ear...\r\n");
    } else {
      String buf1 = "$n " + actionPlur + " you, '" + buf2 + "'";
      Comm.act(buf1, false, ch, null, vict, Comm.TO_VICT);

      if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        Comm.sendToChar(ch, "%s", Config.OK);
      } else {
        Comm.sendToChar(ch, "You %s %s, '%s'\r\n", actionSing, vict.getName(), buf2.toString());
      }
      Comm.act(actionOthers, false, ch, null, vict, Comm.TO_NOTVICT);
    }
  }

  /*
   * buf1, buf2 = MAX_OBJECT_NAME_LENGTH
   * (if it existed)
   */
  public static void doWrite(CharData ch, String argument, Command cmd, int subcmd) {
    ObjData paper;
    ObjData pen = null;
    StringBuilder papername = new StringBuilder();
    StringBuilder penname = new StringBuilder();

    Interpreter.twoArguments(argument, papername, penname);

    if (ch.getDesc() == null) {
      return;
    }

    if (papername.length() == 0) {
      /* nothing was delivered */
      Comm.sendToChar(ch, "Write?  With what?  ON what?  What are you trying to do?!?\r\n");
      return;
    }
    if (penname.length() != 0) {
      /* there were two arguments */
      if ((paper = getObjInListVis(ch, papername.toString(), null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You have no %s.\r\n", papername.toString());
        return;
      }
      if ((pen = getObjInListVis(ch, penname.toString(), null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You have no %s.\r\n", penname.toString());
        return;
      }
    } else {
      /* there was one arg.. let's see what we can find */
      if ((paper = getObjInListVis(ch, papername.toString(), null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "There is no %s in your inventory.\r\n", papername.toString());
        return;
      }
      if (paper.getType() == ItemType.PEN) {
        /* oops, a pen.. */
        pen = paper;
        paper = null;
      } else if (paper.getType() != ItemType.NOTE) {
        Comm.sendToChar(ch, "That thing has nothing to do with writing.\r\n");
        return;
      }
      /* One object was found.. now for the other one. */
      if (ch.getEq(WearPosition.HOLD) == null) {
        Comm.sendToChar(
            ch,
            "You can't write with %s %s alone.\r\n",
            AN(papername.toString()),
            papername.toString());
        return;
      }
      if (!ch.canSeeObj(ch.getEq(WearPosition.HOLD))) {
        Comm.sendToChar(ch, "The stuff in your hand is invisible!  Yeech!!\r\n");
        return;
      }
      if (pen != null) {
        paper = ch.getEq(WearPosition.HOLD);
      } else {
        pen = ch.getEq(WearPosition.HOLD);
      }
    }

    /* ok.. now let's see what kind of stuff we've found */
    if (pen.getType() != ItemType.PEN) {
      Comm.act("$p is no good for writing with.", false, ch, pen, null, Comm.TO_CHAR);
    } else if (paper.getType() != ItemType.NOTE) {
      Comm.act("You can't write on $p.", false, ch, paper, null, Comm.TO_CHAR);
    } else if (paper.getActionDescription() != null) {
      Comm.sendToChar(ch, "There's something written on it already.\r\n");
    } else {
      /* we can write - hooray! */
      final ObjData p = paper;
      Comm.sendToChar(ch, "Write your note.  End with '@' on a new line.\r\n");
      Comm.act("$n begins to jot down a note.", true, ch, null, null, Comm.TO_ROOM);
      Modify.stringWrite(
          ch.getDesc(),
          StrRef.of(() -> p.getActionDescription(), v -> p.setActionDescription(v)),
          MAX_NOTE_LENGTH,
          0,
          null);
    }
  }

  public static void doPage(CharData ch, String argument, Command cmd, int subcmd) {
    DescriptorData d;
    CharData vict;
    StringBuilder buf2 = new StringBuilder();
    StringBuilder arg = new StringBuilder();

    Interpreter.halfChop(argument, arg, buf2);

    if (ch.isNpc()) {
      Comm.sendToChar(ch, "Monsters can't page.. go away.\r\n");
    } else if (arg.length() == 0) {
      Comm.sendToChar(ch, "Whom do you wish to page?\r\n");
    } else {
      String buf = "\007\007*$n* " + buf2;
      if (Utils.strCmp(arg.toString(), "all") == 0) {
        if (ch.getLevel() > LVL_GOD) {
          for (d = game.descriptorList; d != null; d = d.getNext()) {
            if (d.getState() == ConnectionState.PLAYING && d.getCharacter() != null) {
              Comm.act(buf, false, ch, null, d.getCharacter(), Comm.TO_VICT);
            }
          }
        } else {
          Comm.sendToChar(ch, "You will never be godly enough to do that!\r\n");
        }
        return;
      }
      if ((vict = getCharVis(ch, arg.toString(), null, FIND_CHAR_WORLD)) != null) {
        Comm.act(buf, false, ch, null, vict, Comm.TO_VICT);
        if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
          Comm.sendToChar(ch, "%s", Config.OK);
        } else {
          Comm.act(buf, false, ch, null, vict, Comm.TO_CHAR);
        }
      } else {
        Comm.sendToChar(ch, "There is no such person in the game!\r\n");
      }
    }
  }

  /**********************************************************************
   * generalized communication func, originally by Fred C. Merkel (Torg) *
   *********************************************************************/

  public static void doGenComm(CharData ch, String argument, Command cmd, int subcmd) {
    DescriptorData i;
    String colorOn;

    /* Array of flags which must _not_ be set in order for comm to be heard */
    final PrefFlag[] channels = {
      null, PrefFlag.DEAF, PrefFlag.NOGOSS, PrefFlag.NOAUCT, PrefFlag.NOGRATZ, null
    };

    /*
     * com_msgs: [0] Message if you can't perform the action because of noshout
     *           [1] name of the action
     *           [2] message if you're not on the channel
     *           [3] a color string.
     */
    final String[][] comMsgs = {
      {"You cannot holler!!\r\n", "holler", "", KYEL},
      {"You cannot shout!!\r\n", "shout", "Turn off your noshout flag first!\r\n", KYEL},
      {"You cannot gossip!!\r\n", "gossip", "You aren't even on the channel!\r\n", KYEL},
      {"You cannot auction!!\r\n", "auction", "You aren't even on the channel!\r\n", KMAG},
      {"You cannot congratulate!\r\n", "congrat", "You aren't even on the channel!\r\n", KGRN}
    };

    /* to keep pets, etc from being ordered to shout */
    if (ch.getDesc() == null) {
      return;
    }

    if (ch.isPlayerFlagged(PlayerFlag.NOSHOUT)) {
      Comm.sendToChar(ch, "%s", comMsgs[subcmd][0]);
      return;
    }
    if (game.world[ch.getInRoom()].isFlagged(RoomFlag.SOUNDPROOF)) {
      Comm.sendToChar(ch, "The walls seem to absorb your words.\r\n");
      return;
    }
    /* level_can_shout defined in config.c */
    if (ch.getLevel() < Config.levelCanShout) {
      Comm.sendToChar(
          ch,
          "You must be at least level %d before you can %s.\r\n",
          Config.levelCanShout,
          comMsgs[subcmd][1]);
      return;
    }
    /* make sure the char is on the channel */
    if (channels[subcmd] != null && ch.isPrefFlagged(channels[subcmd])) {
      Comm.sendToChar(ch, "%s", comMsgs[subcmd][2]);
      return;
    }
    /* skip leading spaces */
    argument = Interpreter.skipSpaces(argument);

    /* make sure that there is something there to say! */
    if (argument.isEmpty()) {
      Comm.sendToChar(
          ch, "Yes, %s, fine, %s we must, but WHAT???\r\n", comMsgs[subcmd][1], comMsgs[subcmd][1]);
      return;
    }
    if (subcmd == Interpreter.SCMD_HOLLER) {
      if (ch.getMove() < Config.hollerMoveCost) {
        Comm.sendToChar(ch, "You're too exhausted to holler.\r\n");
        return;
      } else {
        ch.setMove(ch.getMove() - Config.hollerMoveCost);
      }
    }
    /* set up the color on code */
    colorOn = comMsgs[subcmd][3];

    /* first, set up strings to be given to the communicator */
    if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
      Comm.sendToChar(ch, "%s", Config.OK);
    } else {
      Comm.sendToChar(
          ch,
          "%sYou %s, '%s'%s\r\n",
          COLOR_LEV(ch) >= cCMP ? colorOn : "",
          comMsgs[subcmd][1],
          argument,
          CCNRM(ch, cCMP));
    }

    String buf1 = "$n " + comMsgs[subcmd][1] + "s, '" + argument + "'";

    /* now send all the strings out */
    for (i = game.descriptorList; i != null; i = i.getNext()) {
      if (i.getState() == ConnectionState.PLAYING
          && i != ch.getDesc()
          && i.getCharacter() != null
          && !(channels[subcmd] != null && i.getCharacter().isPrefFlagged(channels[subcmd]))
          && !i.getCharacter().isPlayerFlagged(PlayerFlag.WRITING)
          && !game.world[i.getCharacter().getInRoom()].isFlagged(RoomFlag.SOUNDPROOF)) {

        if (subcmd == Interpreter.SCMD_SHOUT
            && ((game.world[ch.getInRoom()].getZone()
                    != game.world[i.getCharacter().getInRoom()].getZone())
                || !i.getCharacter().isAwake())) {
          continue;
        }

        if (COLOR_LEV(i.getCharacter()) >= cNRM) {
          Comm.sendToChar(i.getCharacter(), "%s", colorOn);
        }
        Comm.act(buf1, false, ch, null, i.getCharacter(), Comm.TO_VICT | Comm.TO_SLEEP);
        if (COLOR_LEV(i.getCharacter()) >= cNRM) {
          Comm.sendToChar(i.getCharacter(), "%s", KNRM);
        }
      }
    }
  }

  public static void doQcomm(CharData ch, String argument, Command cmd, int subcmd) {
    if (!ch.isPrefFlagged(PrefFlag.QUEST)) {
      Comm.sendToChar(ch, "You aren't even part of the quest!\r\n");
      return;
    }
    argument = Interpreter.skipSpaces(argument);

    if (argument.isEmpty()) {
      String name = cmd.name();
      Comm.sendToChar(
          ch,
          "%c%s?  Yes, fine, %s we must, but WHAT??\r\n",
          UPPER(name.charAt(0)),
          name.substring(1),
          name);
    } else {
      String buf;
      DescriptorData i;

      if (ch.isPrefFlagged(PrefFlag.NOREPEAT)) {
        Comm.sendToChar(ch, "%s", Config.OK);
      } else if (subcmd == Interpreter.SCMD_QSAY) {
        buf = "You quest-say, '" + argument + "'";
        Comm.act(buf, false, ch, null, argument, Comm.TO_CHAR);
      } else {
        Comm.act(argument, false, ch, null, argument, Comm.TO_CHAR);
      }

      if (subcmd == Interpreter.SCMD_QSAY) {
        buf = "$n quest-says, '" + argument + "'";
      } else {
        buf = argument;
      }

      for (i = game.descriptorList; i != null; i = i.getNext()) {
        if (i.getState() == ConnectionState.PLAYING
            && i != ch.getDesc()
            && i.getCharacter().isPrefFlagged(PrefFlag.QUEST)) {
          Comm.act(buf, false, ch, null, i.getCharacter(), Comm.TO_VICT | Comm.TO_SLEEP);
        }
      }
    }
  }
}
