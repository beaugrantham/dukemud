// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): act.item.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: act.item.c                                    Part of CircleMUD *
// *  Usage: object handling routines -- get/drop and container handling     *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud.act;

import static com.dukemud.Game.game;
import static com.dukemud.Handler.FIND_ALL;
import static com.dukemud.Handler.FIND_ALLDOT;
import static com.dukemud.Handler.FIND_CHAR_ROOM;
import static com.dukemud.Handler.FIND_INDIV;
import static com.dukemud.Handler.FIND_OBJ_INV;
import static com.dukemud.Handler.FIND_OBJ_ROOM;
import static com.dukemud.Handler.affectJoin;
import static com.dukemud.Handler.createMoney;
import static com.dukemud.Handler.equipChar;
import static com.dukemud.Handler.extractObj;
import static com.dukemud.Handler.findAllDots;
import static com.dukemud.Handler.genericFind;
import static com.dukemud.Handler.getCharVis;
import static com.dukemud.Handler.getObjInListVis;
import static com.dukemud.Handler.getObjPosInEquipVis;
import static com.dukemud.Handler.isname;
import static com.dukemud.Handler.moneyDesc;
import static com.dukemud.Handler.objFromChar;
import static com.dukemud.Handler.objFromObj;
import static com.dukemud.Handler.objFromRoom;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Handler.objToObj;
import static com.dukemud.Handler.objToRoom;
import static com.dukemud.Handler.unequipChar;
import static com.dukemud.Spells.SPELL_POISON;
import static com.dukemud.Structs.DRUNK;
import static com.dukemud.Structs.FULL;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.PULSE_VIOLENCE;
import static com.dukemud.Structs.THIRST;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strnCmp;

import com.dukemud.Comm;
import com.dukemud.Command;
import com.dukemud.Config;
import com.dukemud.Constants;
import com.dukemud.Db;
import com.dukemud.Interpreter;
import com.dukemud.Limits;
import com.dukemud.Structs.StrRef;
import com.dukemud.model.AffectedType;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ApplyType;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.Liquid;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.WearPosition;

/** Port of act.item.c: object handling routines -- get/drop and container handling. */
public final class ActItem {
  private ActItem() {}

  /* C's find_all_dots() edits the argument in place; here a one-element holder carries it. */
  private static final class Arg {
    String v;

    Arg(String s) {
      v = s;
    }

    int dots() {
      return findAllDots(StrRef.of(() -> v, x -> v = x));
    }
  }

  private static String threeArguments(
      String argument, StringBuilder a1, StringBuilder a2, StringBuilder a3) {
    return Interpreter.oneArgument(Interpreter.twoArguments(argument, a1, a2), a3);
  }

  public static void performPut(CharData ch, ObjData obj, ObjData cont) {
    if (cont.getWeight() + obj.getWeight() > cont.getVal(0)) {
      Comm.act("$p won't fit in $P.", false, ch, obj, cont, Comm.TO_CHAR);
    } else if (obj.isExtraFlagged(ObjExtraFlag.NODROP) && cont.getInRoom() != NOWHERE) {
      Comm.act("You can't get $p out of your hand.", false, ch, obj, null, Comm.TO_CHAR);
    } else {
      objFromChar(obj);
      objToObj(obj, cont);

      Comm.act("$n puts $p in $P.", true, ch, obj, cont, Comm.TO_ROOM);

      /* Yes, I realize this is strange until we have auto-equip on rent. -gg */
      if (obj.isExtraFlagged(ObjExtraFlag.NODROP) && !cont.isExtraFlagged(ObjExtraFlag.NODROP)) {
        cont.setExtraFlag(ObjExtraFlag.NODROP);
        Comm.act(
            "You get a strange feeling as you put $p in $P.", false, ch, obj, cont, Comm.TO_CHAR);
      } else {
        Comm.act("You put $p in $P.", false, ch, obj, cont, Comm.TO_CHAR);
      }
    }
  }

  /* The following put modes are supported by the code below:

   1) put <object> <container>
   2) put all.<object> <container>
   3) put all <container>

   <container> must be in inventory or on ground.
   all objects to be put into container must be in inventory.
  */
  public static void doPut(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder arg1 = new StringBuilder();
    StringBuilder arg2 = new StringBuilder();
    StringBuilder arg3 = new StringBuilder();
    ObjData obj;
    ObjData nextObj;
    ObjData cont;
    CharData[] tmpChar = new CharData[1];
    ObjData[] tmpObj = new ObjData[1];
    int objDotmode;
    int contDotmode;
    boolean found = false;
    int howmany = 1;
    Arg theobj;
    Arg thecont;

    threeArguments(argument, arg1, arg2, arg3);

    if (arg3.length() != 0 && Interpreter.isNumber(arg1.toString())) {
      howmany = Db.atoi(arg1.toString());
      theobj = new Arg(arg2.toString());
      thecont = new Arg(arg3.toString());
    } else {
      theobj = new Arg(arg1.toString());
      thecont = new Arg(arg2.toString());
    }
    objDotmode = theobj.dots();
    contDotmode = thecont.dots();

    if (theobj.v.isEmpty()) {
      Comm.sendToChar(ch, "Put what in what?\r\n");
    } else if (contDotmode != FIND_INDIV) {
      Comm.sendToChar(ch, "You can only put things into one container at a time.\r\n");
    } else if (thecont.v.isEmpty()) {
      Comm.sendToChar(
          ch, "What do you want to put %s in?\r\n", objDotmode == FIND_INDIV ? "it" : "them");
    } else {
      genericFind(thecont.v, FIND_OBJ_INV | FIND_OBJ_ROOM, ch, tmpChar, tmpObj);
      cont = tmpObj[0];
      if (cont == null) {
        Comm.sendToChar(ch, "You don't see %s %s here.\r\n", AN(thecont.v), thecont.v);
      } else if (cont.getType() != ItemType.CONTAINER) {
        Comm.act("$p is not a container.", false, ch, cont, null, Comm.TO_CHAR);
      } else if (cont.isContainerFlagged(ContainerFlag.CLOSED)) {
        Comm.sendToChar(ch, "You'd better open it first!\r\n");
      } else {
        if (objDotmode == FIND_INDIV) {
          /* put <obj> <container> */
          if ((obj = getObjInListVis(ch, theobj.v, null, ch.getCarrying())) == null) {
            Comm.sendToChar(ch, "You aren't carrying %s %s.\r\n", AN(theobj.v), theobj.v);
          } else if (obj == cont && howmany == 1) {
            Comm.sendToChar(ch, "You attempt to fold it into itself, but fail.\r\n");
          } else {
            while (obj != null && howmany != 0) {
              nextObj = obj.getNextContent();
              if (obj != cont) {
                howmany--;
                performPut(ch, obj, cont);
              }
              obj = getObjInListVis(ch, theobj.v, null, nextObj);
            }
          }
        } else {
          for (obj = ch.getCarrying(); obj != null; obj = nextObj) {
            nextObj = obj.getNextContent();
            if (obj != cont
                && ch.canSeeObj(obj)
                && (objDotmode == FIND_ALL || isname(theobj.v, obj.getName()) != 0)) {
              found = true;
              performPut(ch, obj, cont);
            }
          }
          if (!found) {
            if (objDotmode == FIND_ALL) {
              Comm.sendToChar(ch, "You don't seem to have anything to put in it.\r\n");
            } else {
              Comm.sendToChar(ch, "You don't seem to have any %ss.\r\n", theobj.v);
            }
          }
        }
      }
    }
  }

  public static boolean canTakeObj(CharData ch, ObjData obj) {
    if (ch.getCarryItems() >= ch.canCarryN()) {
      Comm.act("$p: you can't carry that many items.", false, ch, obj, null, Comm.TO_CHAR);
      return false;
    } else if ((ch.getCarryWeight() + obj.getWeight()) > ch.canCarryW()) {
      Comm.act("$p: you can't carry that much weight.", false, ch, obj, null, Comm.TO_CHAR);
      return false;
    } else if (!(obj.canWear(ObjWearFlag.TAKE))) {
      Comm.act("$p: you can't take that!", false, ch, obj, null, Comm.TO_CHAR);
      return false;
    }
    return true;
  }

  public static void getCheckMoney(CharData ch, ObjData obj) {
    int value = obj.getVal(0);

    if (obj.getType() != ItemType.MONEY || value <= 0) {
      return;
    }

    extractObj(obj);

    ch.setGold(ch.getGold() + value);

    if (value == 1) {
      Comm.sendToChar(ch, "There was 1 coin.\r\n");
    } else {
      Comm.sendToChar(ch, "There were %d coins.\r\n", value);
    }
  }

  public static void performGetFromContainer(CharData ch, ObjData obj, ObjData cont, int mode) {
    if (mode == FIND_OBJ_INV || canTakeObj(ch, obj)) {
      if (ch.getCarryItems() >= ch.canCarryN()) {
        Comm.act("$p: you can't hold any more items.", false, ch, obj, null, Comm.TO_CHAR);
      } else {
        objFromObj(obj);
        objToChar(obj, ch);
        Comm.act("You get $p from $P.", false, ch, obj, cont, Comm.TO_CHAR);
        Comm.act("$n gets $p from $P.", true, ch, obj, cont, Comm.TO_ROOM);
        getCheckMoney(ch, obj);
      }
    }
  }

  public static void getFromContainer(
      CharData ch, ObjData cont, String argp, int mode, int howmany) {
    getFromContainer(ch, cont, new Arg(argp), mode, howmany);
  }

  /*
   * C's find_all_dots() strips "all." from the caller's buffer, and do_get() hands the same arg1
   * to get_from_container() once per container, so after the first container "all.sword" has
   * become "sword".  Passing the holder keeps that behaviour.
   */
  private static void getFromContainer(CharData ch, ObjData cont, Arg a, int mode, int howmany) {
    ObjData obj;
    ObjData nextObj;
    int objDotmode;
    boolean found = false;

    objDotmode = a.dots();
    String arg = a.v;

    if (cont.isContainerFlagged(ContainerFlag.CLOSED)) {
      Comm.act("$p is closed.", false, ch, cont, null, Comm.TO_CHAR);
    } else if (objDotmode == FIND_INDIV) {
      if ((obj = getObjInListVis(ch, arg, null, cont.getContains())) == null) {
        String buf = "There doesn't seem to be " + AN(arg) + " " + arg + " in $p.";
        Comm.act(buf, false, ch, cont, null, Comm.TO_CHAR);
      } else {
        ObjData objNext;
        while (obj != null && howmany-- != 0) {
          objNext = obj.getNextContent();
          performGetFromContainer(ch, obj, cont, mode);
          obj = getObjInListVis(ch, arg, null, objNext);
        }
      }
    } else {
      if (objDotmode == FIND_ALLDOT && arg.isEmpty()) {
        Comm.sendToChar(ch, "Get all of what?\r\n");
        return;
      }
      for (obj = cont.getContains(); obj != null; obj = nextObj) {
        nextObj = obj.getNextContent();
        if (ch.canSeeObj(obj) && (objDotmode == FIND_ALL || isname(arg, obj.getName()) != 0)) {
          found = true;
          performGetFromContainer(ch, obj, cont, mode);
        }
      }
      if (!found) {
        if (objDotmode == FIND_ALL) {
          Comm.act("$p seems to be empty.", false, ch, cont, null, Comm.TO_CHAR);
        } else {
          String buf = "You can't seem to find any " + arg + "s in $p.";
          Comm.act(buf, false, ch, cont, null, Comm.TO_CHAR);
        }
      }
    }
  }

  public static boolean performGetFromRoom(CharData ch, ObjData obj) {
    if (canTakeObj(ch, obj)) {
      objFromRoom(obj);
      objToChar(obj, ch);
      Comm.act("You get $p.", false, ch, obj, null, Comm.TO_CHAR);
      Comm.act("$n gets $p.", true, ch, obj, null, Comm.TO_ROOM);
      getCheckMoney(ch, obj);
      return true;
    }
    return false;
  }

  public static void getFromRoom(CharData ch, String argp, int howmany) {
    ObjData obj;
    ObjData nextObj;
    int dotmode;
    boolean found = false;
    Arg a = new Arg(argp);

    dotmode = a.dots();
    String arg = a.v;

    if (dotmode == FIND_INDIV) {
      if ((obj = getObjInListVis(ch, arg, null, game.world[ch.getInRoom()].getContents()))
          == null) {
        Comm.sendToChar(ch, "You don't see %s %s here.\r\n", AN(arg), arg);
      } else {
        ObjData objNext;
        while (obj != null && howmany-- != 0) {
          objNext = obj.getNextContent();
          performGetFromRoom(ch, obj);
          obj = getObjInListVis(ch, arg, null, objNext);
        }
      }
    } else {
      if (dotmode == FIND_ALLDOT && arg.isEmpty()) {
        Comm.sendToChar(ch, "Get all of what?\r\n");
        return;
      }
      for (obj = game.world[ch.getInRoom()].getContents(); obj != null; obj = nextObj) {
        nextObj = obj.getNextContent();
        if (ch.canSeeObj(obj) && (dotmode == FIND_ALL || isname(arg, obj.getName()) != 0)) {
          found = true;
          performGetFromRoom(ch, obj);
        }
      }
      if (!found) {
        if (dotmode == FIND_ALL) {
          Comm.sendToChar(ch, "There doesn't seem to be anything here.\r\n");
        } else {
          Comm.sendToChar(ch, "You don't see any %ss here.\r\n", arg);
        }
      }
    }
  }

  public static void doGet(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder sb1 = new StringBuilder();
    StringBuilder sb2 = new StringBuilder();
    StringBuilder sb3 = new StringBuilder();
    String arg1;
    String arg2;
    String arg3;

    int contDotmode;
    boolean found = false;
    int mode;
    ObjData cont;
    CharData[] tmpChar = new CharData[1];
    ObjData[] tmpObj = new ObjData[1];

    threeArguments(argument, sb1, sb2, sb3);
    arg1 = sb1.toString();
    arg2 = sb2.toString();
    arg3 = sb3.toString();

    if (arg1.isEmpty()) {
      Comm.sendToChar(ch, "Get what?\r\n");
    } else if (arg2.isEmpty()) {
      getFromRoom(ch, arg1, 1);
    } else if (Interpreter.isNumber(arg1) && arg3.isEmpty()) {
      getFromRoom(ch, arg2, Db.atoi(arg1));
    } else {
      int amount = 1;
      if (Interpreter.isNumber(arg1)) {
        amount = Db.atoi(arg1);
        arg1 = arg2;
        arg2 = arg3;
      }
      Arg a1 = new Arg(arg1);
      Arg a2 = new Arg(arg2);
      contDotmode = a2.dots();
      arg2 = a2.v;
      if (contDotmode == FIND_INDIV) {
        mode = genericFind(arg2, FIND_OBJ_INV | FIND_OBJ_ROOM, ch, tmpChar, tmpObj);
        cont = tmpObj[0];
        if (cont == null) {
          Comm.sendToChar(ch, "You don't have %s %s.\r\n", AN(arg2), arg2);
        } else if (cont.getType() != ItemType.CONTAINER) {
          Comm.act("$p is not a container.", false, ch, cont, null, Comm.TO_CHAR);
        } else {
          getFromContainer(ch, cont, a1, mode, amount);
        }
      } else {
        if (contDotmode == FIND_ALLDOT && arg2.isEmpty()) {
          Comm.sendToChar(ch, "Get from all of what?\r\n");
          return;
        }
        for (cont = ch.getCarrying(); cont != null; cont = cont.getNextContent()) {
          if (ch.canSeeObj(cont)
              && (contDotmode == FIND_ALL || isname(arg2, cont.getName()) != 0)) {
            if (cont.getType() == ItemType.CONTAINER) {
              found = true;
              getFromContainer(ch, cont, a1, FIND_OBJ_INV, amount);
            } else if (contDotmode == FIND_ALLDOT) {
              found = true;
              Comm.act("$p is not a container.", false, ch, cont, null, Comm.TO_CHAR);
            }
          }
        }
        for (cont = game.world[ch.getInRoom()].getContents();
            cont != null;
            cont = cont.getNextContent()) {
          if (ch.canSeeObj(cont)
              && (contDotmode == FIND_ALL || isname(arg2, cont.getName()) != 0)) {
            if (cont.getType() == ItemType.CONTAINER) {
              getFromContainer(ch, cont, a1, FIND_OBJ_ROOM, amount);
              found = true;
            } else if (contDotmode == FIND_ALLDOT) {
              Comm.act("$p is not a container.", false, ch, cont, null, Comm.TO_CHAR);
              found = true;
            }
          }
        }
        if (!found) {
          if (contDotmode == FIND_ALL) {
            Comm.sendToChar(ch, "You can't seem to find any containers.\r\n");
          } else {
            Comm.sendToChar(ch, "You can't seem to find any %ss here.\r\n", arg2);
          }
        }
      }
    }
  }

  public static void performDropGold(CharData ch, int amount, int mode, int RDR) {
    ObjData obj;

    if (amount <= 0) {
      Comm.sendToChar(ch, "Heh heh heh.. we are jolly funny today, eh?\r\n");
    } else if (ch.getGold() < amount) {
      Comm.sendToChar(ch, "You don't have that many coins!\r\n");
    } else {
      if (mode != Interpreter.SCMD_JUNK) {
        ch.setWaitState(PULSE_VIOLENCE); /* to prevent coin-bombing */
        obj = createMoney(amount);
        if (mode == Interpreter.SCMD_DONATE) {
          Comm.sendToChar(
              ch, "You throw some gold into the air where it disappears in a puff of smoke!\r\n");
          Comm.act(
              "$n throws some gold into the air where it disappears in a puff of smoke!",
              false,
              ch,
              null,
              null,
              Comm.TO_ROOM);
          objToRoom(obj, RDR);
          Comm.act(
              "$p suddenly appears in a puff of orange smoke!",
              false,
              null,
              obj,
              null,
              Comm.TO_ROOM);
        } else {
          String buf = "$n drops " + moneyDesc(amount) + ".";
          Comm.act(buf, true, ch, null, null, Comm.TO_ROOM);

          Comm.sendToChar(ch, "You drop some gold.\r\n");
          objToRoom(obj, ch.getInRoom());
        }
      } else {
        String buf = "$n drops " + moneyDesc(amount) + " which disappears in a puff of smoke!";
        Comm.act(buf, false, ch, null, null, Comm.TO_ROOM);

        Comm.sendToChar(ch, "You drop some gold which disappears in a puff of smoke!\r\n");
      }
      ch.setGold(ch.getGold() - amount);
    }
  }

  private static String VANISH(int mode) {
    return (mode == Interpreter.SCMD_DONATE || mode == Interpreter.SCMD_JUNK)
        ? "  It vanishes in a puff of smoke!"
        : "";
  }

  public static int performDrop(CharData ch, ObjData obj, int mode, String sname, int RDR) {
    String buf;
    int value;

    if (obj.isExtraFlagged(ObjExtraFlag.NODROP)) {
      buf = "You can't " + sname + " $p, it must be CURSED!";
      Comm.act(buf, false, ch, obj, null, Comm.TO_CHAR);
      return (0);
    }

    buf = "You " + sname + " $p." + VANISH(mode);
    Comm.act(buf, false, ch, obj, null, Comm.TO_CHAR);

    buf = "$n " + sname + "s $p." + VANISH(mode);
    Comm.act(buf, true, ch, obj, null, Comm.TO_ROOM);

    objFromChar(obj);

    if ((mode == Interpreter.SCMD_DONATE) && obj.isExtraFlagged(ObjExtraFlag.NODONATE)) {
      mode = Interpreter.SCMD_JUNK;
    }

    switch (mode) {
      case Interpreter.SCMD_DROP:
        objToRoom(obj, ch.getInRoom());
        return (0);
      case Interpreter.SCMD_DONATE:
        objToRoom(obj, RDR);
        Comm.act("$p suddenly appears in a puff a smoke!", false, null, obj, null, Comm.TO_ROOM);
        return (0);
      case Interpreter.SCMD_JUNK:
        value = Math.max(1, Math.min(200, obj.getCost() / 16));
        extractObj(obj);
        return (value);
      default:
        log("SYSERR: Incorrect argument %d passed to perform_drop.", mode);
        break;
    }

    return (0);
  }

  public static void doDrop(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    String arg;
    ObjData obj;
    ObjData nextObj;
    int RDR = 0;
    int mode = Interpreter.SCMD_DROP;
    int dotmode;
    int amount = 0;
    int multi;
    String sname;

    switch (subcmd) {
      case Interpreter.SCMD_JUNK:
        sname = "junk";
        mode = Interpreter.SCMD_JUNK;
        break;
      case Interpreter.SCMD_DONATE:
        sname = "donate";
        mode = Interpreter.SCMD_DONATE;
        switch (randNumber(0, 2)) {
          case 0:
            mode = Interpreter.SCMD_JUNK;
            break;
          case 1:
          case 2:
            RDR = Db.realRoom(Config.donationRoom1);
            break;
          default:
            break;
        }
        if (RDR == NOWHERE) {
          Comm.sendToChar(ch, "Sorry, you can't donate anything right now.\r\n");
          return;
        }
        break;
      default:
        sname = "drop";
        break;
    }

    argument = Interpreter.oneArgument(argument, argsb);
    arg = argsb.toString();

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "What do you want to %s?\r\n", sname);
      return;
    } else if (Interpreter.isNumber(arg)) {
      multi = Db.atoi(arg);
      argsb.setLength(0);
      Interpreter.oneArgument(argument, argsb);
      arg = argsb.toString();
      if (strCmp("coins", arg) == 0 || strCmp("coin", arg) == 0) {
        performDropGold(ch, multi, mode, RDR);
      } else if (multi <= 0) {
        Comm.sendToChar(ch, "Yeah, that makes sense.\r\n");
      } else if (arg.isEmpty()) {
        Comm.sendToChar(ch, "What do you want to %s %d of?\r\n", sname, multi);
      } else if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You don't seem to have any %ss.\r\n", arg);
      } else {
        do {
          nextObj = getObjInListVis(ch, arg, null, obj.getNextContent());
          amount += performDrop(ch, obj, mode, sname, RDR);
          obj = nextObj;
        } while (obj != null && --multi != 0);
      }
    } else {
      Arg a = new Arg(arg);
      dotmode = a.dots();
      arg = a.v;

      /* Can't junk or donate all */
      if ((dotmode == FIND_ALL)
          && (subcmd == Interpreter.SCMD_JUNK || subcmd == Interpreter.SCMD_DONATE)) {
        if (subcmd == Interpreter.SCMD_JUNK) {
          Comm.sendToChar(ch, "Go to the dump if you want to junk EVERYTHING!\r\n");
        } else {
          Comm.sendToChar(ch, "Go do the donation room if you want to donate EVERYTHING!\r\n");
        }
        return;
      }
      if (dotmode == FIND_ALL) {
        if (ch.getCarrying() == null) {
          Comm.sendToChar(ch, "You don't seem to be carrying anything.\r\n");
        } else {
          for (obj = ch.getCarrying(); obj != null; obj = nextObj) {
            nextObj = obj.getNextContent();
            amount += performDrop(ch, obj, mode, sname, RDR);
          }
        }
      } else if (dotmode == FIND_ALLDOT) {
        if (arg.isEmpty()) {
          Comm.sendToChar(ch, "What do you want to %s all of?\r\n", sname);
          return;
        }
        if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
          Comm.sendToChar(ch, "You don't seem to have any %ss.\r\n", arg);
        }

        while (obj != null) {
          nextObj = getObjInListVis(ch, arg, null, obj.getNextContent());
          amount += performDrop(ch, obj, mode, sname, RDR);
          obj = nextObj;
        }
      } else {
        if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
          Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg), arg);
        } else {
          amount += performDrop(ch, obj, mode, sname, RDR);
        }
      }
    }

    if (amount != 0 && (subcmd == Interpreter.SCMD_JUNK)) {
      Comm.sendToChar(ch, "You have been rewarded by the gods!\r\n");
      Comm.act("$n has been rewarded by the gods!", true, ch, null, null, Comm.TO_ROOM);
      ch.setGold(ch.getGold() + amount);
    }
  }

  public static void performGive(CharData ch, CharData vict, ObjData obj) {
    if (obj.isExtraFlagged(ObjExtraFlag.NODROP)) {
      Comm.act("You can't let go of $p!!  Yeech!", false, ch, obj, null, Comm.TO_CHAR);
      return;
    }
    if (vict.getCarryItems() >= vict.canCarryN()) {
      Comm.act("$N seems to have $S hands full.", false, ch, null, vict, Comm.TO_CHAR);
      return;
    }
    if (obj.getWeight() + vict.getCarryWeight() > vict.canCarryW()) {
      Comm.act("$E can't carry that much weight.", false, ch, null, vict, Comm.TO_CHAR);
      return;
    }
    objFromChar(obj);
    objToChar(obj, vict);
    Comm.act("You give $p to $N.", false, ch, obj, vict, Comm.TO_CHAR);
    Comm.act("$n gives you $p.", false, ch, obj, vict, Comm.TO_VICT);
    Comm.act("$n gives $p to $N.", true, ch, obj, vict, Comm.TO_NOTVICT);
  }

  /* utility function for give */
  public static CharData giveFindVict(CharData ch, String arg) {
    CharData vict;

    arg = Interpreter.skipSpaces(arg);
    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "To who?\r\n");
    } else if ((vict = getCharVis(ch, arg, null, FIND_CHAR_ROOM)) == null) {
      Comm.sendToChar(ch, "%s", Config.NOPERSON);
    } else if (vict == ch) {
      Comm.sendToChar(ch, "What's the point of that?\r\n");
    } else {
      return (vict);
    }

    return (null);
  }

  public static void performGiveGold(CharData ch, CharData vict, int amount) {
    String buf;

    if (amount <= 0) {
      Comm.sendToChar(ch, "Heh heh heh ... we are jolly funny today, eh?\r\n");
      return;
    }
    if ((ch.getGold() < amount) && (ch.isNpc() || (ch.getLevel() < LVL_GOD))) {
      Comm.sendToChar(ch, "You don't have that many coins!\r\n");
      return;
    }
    Comm.sendToChar(ch, "%s", Config.OK);

    buf = "$n gives you " + amount + " gold coin" + (amount == 1 ? "" : "s") + ".";
    Comm.act(buf, false, ch, null, vict, Comm.TO_VICT);

    buf = "$n gives " + moneyDesc(amount) + " to $N.";
    Comm.act(buf, true, ch, null, vict, Comm.TO_NOTVICT);

    if (ch.isNpc() || (ch.getLevel() < LVL_GOD)) {
      ch.setGold(ch.getGold() - amount);
    }
    vict.setGold(vict.getGold() + amount);
  }

  public static void doGive(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    String arg;
    int amount;
    int dotmode;
    CharData vict;
    ObjData obj;
    ObjData nextObj;

    argument = Interpreter.oneArgument(argument, argsb);
    arg = argsb.toString();

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Give what to who?\r\n");
    } else if (Interpreter.isNumber(arg)) {
      amount = Db.atoi(arg);
      argsb.setLength(0);
      argument = Interpreter.oneArgument(argument, argsb);
      arg = argsb.toString();
      if (strCmp("coins", arg) == 0 || strCmp("coin", arg) == 0) {
        argsb.setLength(0);
        Interpreter.oneArgument(argument, argsb);
        arg = argsb.toString();
        if ((vict = giveFindVict(ch, arg)) != null) {
          performGiveGold(ch, vict, amount);
        }
        return;
      } else if (arg.isEmpty()) /* Give multiple code. */ {
        Comm.sendToChar(ch, "What do you want to give %d of?\r\n", amount);
      } else if ((vict = giveFindVict(ch, argument)) == null) {
        return;
      } else if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You don't seem to have any %ss.\r\n", arg);
      } else {
        while (obj != null && amount-- != 0) {
          nextObj = getObjInListVis(ch, arg, null, obj.getNextContent());
          performGive(ch, vict, obj);
          obj = nextObj;
        }
      }
    } else {
      StringBuilder buf1 = new StringBuilder();

      Interpreter.oneArgument(argument, buf1);
      if ((vict = giveFindVict(ch, buf1.toString())) == null) {
        return;
      }
      Arg a = new Arg(arg);
      dotmode = a.dots();
      arg = a.v;
      if (dotmode == FIND_INDIV) {
        if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
          Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg), arg);
        } else {
          performGive(ch, vict, obj);
        }
      } else {
        if (dotmode == FIND_ALLDOT && arg.isEmpty()) {
          Comm.sendToChar(ch, "All of what?\r\n");
          return;
        }
        if (ch.getCarrying() == null) {
          Comm.sendToChar(ch, "You don't seem to be holding anything.\r\n");
        } else {
          for (obj = ch.getCarrying(); obj != null; obj = nextObj) {
            nextObj = obj.getNextContent();
            if (ch.canSeeObj(obj) && ((dotmode == FIND_ALL || isname(arg, obj.getName()) != 0))) {
              performGive(ch, vict, obj);
            }
          }
        }
      }
    }
  }

  public static void weightChangeObject(ObjData obj, int weight) {
    ObjData tmpObj;
    CharData tmpCh;

    if (obj.getInRoom() != NOWHERE) {
      obj.setWeight(obj.getWeight() + weight);
    } else if ((tmpCh = obj.getCarriedBy()) != null) {
      objFromChar(obj);
      obj.setWeight(obj.getWeight() + weight);
      objToChar(obj, tmpCh);
    } else if ((tmpObj = obj.getInObj()) != null) {
      objFromObj(obj);
      obj.setWeight(obj.getWeight() + weight);
      objToObj(obj, tmpObj);
    } else {
      log("SYSERR: Unknown attempt to subtract weight from an object.");
    }
  }

  public static void nameFromDrinkcon(ObjData obj) {
    String liqname;
    int liqlen;
    int cpylen;

    if (obj == null || (obj.getType() != ItemType.DRINKCON && obj.getType() != ItemType.FOUNTAIN)) {
      return;
    }

    liqname = obj.getLiquid().keyword();
    if (isname(liqname, obj.getName()) == 0) {
      log(
          "SYSERR: Can't remove liquid '%s' from '%s' (%d) item.",
          liqname, obj.getName(), obj.getRnum());
      return;
    }

    liqlen = liqname.length();
    StringBuilder newName = new StringBuilder();

    int cur = 0;
    int next;
    String name = obj.getName();
    for (; cur >= 0; cur = next) {
      if (cur < name.length() && name.charAt(cur) == ' ') {
        cur++;
      }

      if ((next = name.indexOf(' ', cur)) >= 0) {
        cpylen = next - cur;
      } else {
        cpylen = name.length() - cur;
      }

      if (strnCmp(name.substring(cur), liqname, liqlen) == 0) {
        continue;
      }

      if (newName.length() != 0) {
        newName.append(' ');
      }
      newName.append(name, cur, cur + cpylen);
    }

    obj.setName(newName.toString());
  }

  public static void nameToDrinkcon(ObjData obj, Liquid type) {
    if (obj == null || (obj.getType() != ItemType.DRINKCON && obj.getType() != ItemType.FOUNTAIN)) {
      return;
    }

    obj.setName(obj.getName() + " " + type.keyword());
  }

  public static void doDrink(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    String arg;
    ObjData temp;
    AffectedType af = new AffectedType();
    int amount;
    int weight;
    boolean onGround = false;

    Interpreter.oneArgument(argument, argsb);
    arg = argsb.toString();

    if (ch.isNpc()) /* Cannot use GET_COND() on mobs. */ {
      return;
    }

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Drink from what?\r\n");
      return;
    }
    if ((temp = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
      if ((temp = getObjInListVis(ch, arg, null, game.world[ch.getInRoom()].getContents()))
          == null) {
        Comm.sendToChar(ch, "You can't find it!\r\n");
        return;
      } else {
        onGround = true;
      }
    }
    if ((temp.getType() != ItemType.DRINKCON) && (temp.getType() != ItemType.FOUNTAIN)) {
      Comm.sendToChar(ch, "You can't drink from that!\r\n");
      return;
    }
    if (onGround && (temp.getType() == ItemType.DRINKCON)) {
      Comm.sendToChar(ch, "You have to be holding that to drink from it.\r\n");
      return;
    }
    if ((ch.getCond(DRUNK) > 10) && (ch.getCond(THIRST) > 0)) {
      /* The pig is drunk */
      Comm.sendToChar(ch, "You can't seem to get close enough to your mouth.\r\n");
      Comm.act("$n tries to drink but misses $s mouth!", true, ch, null, null, Comm.TO_ROOM);
      return;
    }
    if ((ch.getCond(FULL) > 20) && (ch.getCond(THIRST) > 0)) {
      Comm.sendToChar(ch, "Your stomach can't contain anymore!\r\n");
      return;
    }
    if (temp.getVal(1) == 0) {
      Comm.sendToChar(ch, "It's empty.\r\n");
      return;
    }
    if (subcmd == Interpreter.SCMD_DRINK) {
      String buf = "$n drinks " + temp.getLiquid().displayName() + " from $p.";
      Comm.act(buf, true, ch, temp, null, Comm.TO_ROOM);

      Comm.sendToChar(ch, "You drink the %s.\r\n", temp.getLiquid().displayName());

      if (temp.getLiquid().drunk() > 0) {
        amount = (25 - ch.getCond(THIRST)) / temp.getLiquid().drunk();
      } else {
        amount = randNumber(3, 10);
      }

    } else {
      Comm.act("$n sips from $p.", true, ch, temp, null, Comm.TO_ROOM);
      Comm.sendToChar(ch, "It tastes like %s.\r\n", temp.getLiquid().displayName());
      amount = 1;
    }

    amount = Math.min(amount, temp.getVal(1));

    /* You can't subtract more than the object weighs */
    weight = Math.min(amount, temp.getWeight());

    weightChangeObject(temp, -weight); /* Subtract amount */

    Limits.gainCondition(ch, DRUNK, temp.getLiquid().drunk() * amount / 4);
    Limits.gainCondition(ch, FULL, temp.getLiquid().full() * amount / 4);
    Limits.gainCondition(ch, THIRST, temp.getLiquid().thirst() * amount / 4);

    if (ch.getCond(DRUNK) > 10) {
      Comm.sendToChar(ch, "You feel drunk.\r\n");
    }

    if (ch.getCond(THIRST) > 20) {
      Comm.sendToChar(ch, "You don't feel thirsty any more.\r\n");
    }

    if (ch.getCond(FULL) > 20) {
      Comm.sendToChar(ch, "You are full.\r\n");
    }

    if (temp.getVal(3) != 0) {
      /* The crap was poisoned ! */
      Comm.sendToChar(ch, "Oops, it tasted rather strange!\r\n");
      Comm.act("$n chokes and utters some strange sounds.", true, ch, null, null, Comm.TO_ROOM);

      af.setType(SPELL_POISON);
      af.setDuration(amount * 3);
      af.setModifier(0);
      af.setLocation(ApplyType.NONE);
      af.flags(Flags.of(AffectFlag.POISON));
      affectJoin(ch, af, false, false, false, false);
    }
    /* empty the container, and no longer poison. */
    temp.setVal(1, temp.getVal(1) - amount);
    if (temp.getVal(1) == 0) {
      /* The last bit */
      nameFromDrinkcon(temp);
      temp.setVal(2, 0);
      temp.setVal(3, 0);
    }
  }

  public static void doEat(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    String arg;
    ObjData food;
    AffectedType af = new AffectedType();
    int amount;

    Interpreter.oneArgument(argument, argsb);
    arg = argsb.toString();

    if (ch.isNpc()) /* Cannot use GET_COND() on mobs. */ {
      return;
    }

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Eat what?\r\n");
      return;
    }
    if ((food = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
      Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg), arg);
      return;
    }
    if (subcmd == Interpreter.SCMD_TASTE
        && ((food.getType() == ItemType.DRINKCON) || (food.getType() == ItemType.FOUNTAIN))) {
      doDrink(ch, argument, null, Interpreter.SCMD_SIP);
      return;
    }
    if ((food.getType() != ItemType.FOOD) && (ch.getLevel() < LVL_GOD)) {
      Comm.sendToChar(ch, "You can't eat THAT!\r\n");
      return;
    }
    if (ch.getCond(FULL) > 20) {
      /* Stomach full */
      Comm.sendToChar(ch, "You are too full to eat more!\r\n");
      return;
    }
    if (subcmd == Interpreter.SCMD_EAT) {
      Comm.act("You eat $p.", false, ch, food, null, Comm.TO_CHAR);
      Comm.act("$n eats $p.", true, ch, food, null, Comm.TO_ROOM);
    } else {
      Comm.act("You nibble a little bit of $p.", false, ch, food, null, Comm.TO_CHAR);
      Comm.act("$n tastes a little bit of $p.", true, ch, food, null, Comm.TO_ROOM);
    }

    amount = (subcmd == Interpreter.SCMD_EAT ? food.getVal(0) : 1);

    Limits.gainCondition(ch, FULL, amount);

    if (ch.getCond(FULL) > 20) {
      Comm.sendToChar(ch, "You are full.\r\n");
    }

    if (food.getVal(3) != 0 && (ch.getLevel() < LVL_IMMORT)) {
      /* The crap was poisoned ! */
      Comm.sendToChar(ch, "Oops, that tasted rather strange!\r\n");
      Comm.act("$n coughs and utters some strange sounds.", false, ch, null, null, Comm.TO_ROOM);

      af.setType(SPELL_POISON);
      af.setDuration(amount * 2);
      af.setModifier(0);
      af.setLocation(ApplyType.NONE);
      af.flags(Flags.of(AffectFlag.POISON));
      affectJoin(ch, af, false, false, false, false);
    }
    if (subcmd == Interpreter.SCMD_EAT) {
      extractObj(food);
    } else {
      food.setVal(0, food.getVal(0) - 1);
      if (food.getVal(0) == 0) {
        Comm.sendToChar(ch, "There's nothing left now.\r\n");
        extractObj(food);
      }
    }
  }

  public static void doPour(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder sb1 = new StringBuilder();
    StringBuilder sb2 = new StringBuilder();
    String arg1;
    String arg2;
    ObjData fromObj = null;
    ObjData toObj = null;
    int amount;

    Interpreter.twoArguments(argument, sb1, sb2);
    arg1 = sb1.toString();
    arg2 = sb2.toString();

    if (subcmd == Interpreter.SCMD_POUR) {
      if (arg1.isEmpty()) {
        /* No arguments */
        Comm.sendToChar(ch, "From what do you want to pour?\r\n");
        return;
      }
      if ((fromObj = getObjInListVis(ch, arg1, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You can't find it!\r\n");
        return;
      }
      if (fromObj.getType() != ItemType.DRINKCON) {
        Comm.sendToChar(ch, "You can't pour from that!\r\n");
        return;
      }
    }
    if (subcmd == Interpreter.SCMD_FILL) {
      if (arg1.isEmpty()) {
        /* no arguments */
        Comm.sendToChar(ch, "What do you want to fill?  And what are you filling it from?\r\n");
        return;
      }
      if ((toObj = getObjInListVis(ch, arg1, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You can't find it!\r\n");
        return;
      }
      if (toObj.getType() != ItemType.DRINKCON) {
        Comm.act("You can't fill $p!", false, ch, toObj, null, Comm.TO_CHAR);
        return;
      }
      if (arg2.isEmpty()) {
        /* no 2nd argument */
        Comm.act("What do you want to fill $p from?", false, ch, toObj, null, Comm.TO_CHAR);
        return;
      }
      if ((fromObj = getObjInListVis(ch, arg2, null, game.world[ch.getInRoom()].getContents()))
          == null) {
        Comm.sendToChar(ch, "There doesn't seem to be %s %s here.\r\n", AN(arg2), arg2);
        return;
      }
      if (fromObj.getType() != ItemType.FOUNTAIN) {
        Comm.act("You can't fill something from $p.", false, ch, fromObj, null, Comm.TO_CHAR);
        return;
      }
    }
    if (fromObj.getVal(1) == 0) {
      Comm.act("The $p is empty.", false, ch, fromObj, null, Comm.TO_CHAR);
      return;
    }
    if (subcmd == Interpreter.SCMD_POUR) {
      /* pour */
      if (arg2.isEmpty()) {
        Comm.sendToChar(ch, "Where do you want it?  Out or in what?\r\n");
        return;
      }
      if (strCmp(arg2, "out") == 0) {
        Comm.act("$n empties $p.", true, ch, fromObj, null, Comm.TO_ROOM);
        Comm.act("You empty $p.", false, ch, fromObj, null, Comm.TO_CHAR);

        weightChangeObject(fromObj, -fromObj.getVal(1)); /* Empty */

        nameFromDrinkcon(fromObj);
        fromObj.setVal(1, 0);
        fromObj.setVal(2, 0);
        fromObj.setVal(3, 0);

        return;
      }
      if ((toObj = getObjInListVis(ch, arg2, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You can't find it!\r\n");
        return;
      }
      if ((toObj.getType() != ItemType.DRINKCON) && (toObj.getType() != ItemType.FOUNTAIN)) {
        Comm.sendToChar(ch, "You can't pour anything into that.\r\n");
        return;
      }
    }
    if (toObj == fromObj) {
      Comm.sendToChar(ch, "A most unproductive effort.\r\n");
      return;
    }
    if ((toObj.getVal(1) != 0) && (toObj.getVal(2) != fromObj.getVal(2))) {
      Comm.sendToChar(ch, "There is already another liquid in it!\r\n");
      return;
    }
    if (!(toObj.getVal(1) < toObj.getVal(0))) {
      Comm.sendToChar(ch, "There is no room for more.\r\n");
      return;
    }
    if (subcmd == Interpreter.SCMD_POUR) {
      Comm.sendToChar(ch, "You pour the %s into the %s.", fromObj.getLiquid().displayName(), arg2);
    }

    if (subcmd == Interpreter.SCMD_FILL) {
      Comm.act("You gently fill $p from $P.", false, ch, toObj, fromObj, Comm.TO_CHAR);
      Comm.act("$n gently fills $p from $P.", true, ch, toObj, fromObj, Comm.TO_ROOM);
    }
    /* New alias */
    if (toObj.getVal(1) == 0) {
      nameToDrinkcon(toObj, fromObj.getLiquid());
    }

    /* First same type liq. */
    toObj.setVal(2, fromObj.getVal(2));

    /* Then how much to pour */
    amount = toObj.getVal(0) - toObj.getVal(1);
    fromObj.setVal(1, fromObj.getVal(1) - amount);

    toObj.setVal(1, toObj.getVal(0));

    if (fromObj.getVal(1) < 0) {
      /* There was too little */
      toObj.setVal(1, toObj.getVal(1) + fromObj.getVal(1));
      amount += fromObj.getVal(1);
      nameFromDrinkcon(fromObj);
      fromObj.setVal(1, 0);
      fromObj.setVal(2, 0);
      fromObj.setVal(3, 0);
    }
    /* Then the poison boogie */
    toObj.setVal(3, (toObj.getVal(3) != 0 || fromObj.getVal(3) != 0) ? 1 : 0);

    /* And the weight boogie */
    weightChangeObject(fromObj, -amount);
    weightChangeObject(toObj, amount); /* Add weight */
  }

  public static void wearMessage(CharData ch, ObjData obj, WearPosition where) {
    final String[][] wearMessages = {
      {"$n lights $p and holds it.", "You light $p and hold it."},
      {"$n slides $p on to $s right ring finger.", "You slide $p on to your right ring finger."},
      {"$n slides $p on to $s left ring finger.", "You slide $p on to your left ring finger."},
      {"$n wears $p around $s neck.", "You wear $p around your neck."},
      {"$n wears $p around $s neck.", "You wear $p around your neck."},
      {"$n wears $p on $s body.", "You wear $p on your body."},
      {"$n wears $p on $s head.", "You wear $p on your head."},
      {"$n puts $p on $s legs.", "You put $p on your legs."},
      {"$n wears $p on $s feet.", "You wear $p on your feet."},
      {"$n puts $p on $s hands.", "You put $p on your hands."},
      {"$n wears $p on $s arms.", "You wear $p on your arms."},
      {"$n straps $p around $s arm as a shield.", "You start to use $p as a shield."},
      {"$n wears $p about $s body.", "You wear $p around your body."},
      {"$n wears $p around $s waist.", "You wear $p around your waist."},
      {"$n puts $p on around $s right wrist.", "You put $p on around your right wrist."},
      {"$n puts $p on around $s left wrist.", "You put $p on around your left wrist."},
      {"$n wields $p.", "You wield $p."},
      {"$n grabs $p.", "You grab $p."}
    };

    Comm.act(wearMessages[where.value()][0], true, ch, obj, null, Comm.TO_ROOM);
    Comm.act(wearMessages[where.value()][1], false, ch, obj, null, Comm.TO_CHAR);
  }

  public static void performWear(CharData ch, ObjData obj, WearPosition where) {
    /*
     * ITEM_WEAR_TAKE is used for objects that do not require special bits
     * to be put into that position (e.g. you can hold any object, not just
     * an object with a HOLD bit.)
     */

    final ObjWearFlag[] wearBitvectors = {
      ObjWearFlag.TAKE, ObjWearFlag.FINGER, ObjWearFlag.FINGER, ObjWearFlag.NECK,
      ObjWearFlag.NECK, ObjWearFlag.BODY, ObjWearFlag.HEAD, ObjWearFlag.LEGS,
      ObjWearFlag.FEET, ObjWearFlag.HANDS, ObjWearFlag.ARMS, ObjWearFlag.SHIELD,
      ObjWearFlag.ABOUT, ObjWearFlag.WAIST, ObjWearFlag.WRIST, ObjWearFlag.WRIST,
      ObjWearFlag.WIELD, ObjWearFlag.TAKE
    };

    final String[] alreadyWearing = {
      "You're already using a light.\r\n",
      "YOU SHOULD NEVER SEE THIS MESSAGE.  PLEASE REPORT.\r\n",
      "You're already wearing something on both of your ring fingers.\r\n",
      "YOU SHOULD NEVER SEE THIS MESSAGE.  PLEASE REPORT.\r\n",
      "You can't wear anything else around your neck.\r\n",
      "You're already wearing something on your body.\r\n",
      "You're already wearing something on your head.\r\n",
      "You're already wearing something on your legs.\r\n",
      "You're already wearing something on your feet.\r\n",
      "You're already wearing something on your hands.\r\n",
      "You're already wearing something on your arms.\r\n",
      "You're already using a shield.\r\n",
      "You're already wearing something about your body.\r\n",
      "You already have something around your waist.\r\n",
      "YOU SHOULD NEVER SEE THIS MESSAGE.  PLEASE REPORT.\r\n",
      "You're already wearing something around both of your wrists.\r\n",
      "You're already wielding a weapon.\r\n",
      "You're already holding something.\r\n"
    };

    /* first, make sure that the wear position is valid. */
    if (!obj.canWear(wearBitvectors[where.value()])) {
      Comm.act("You can't wear $p there.", false, ch, obj, null, Comm.TO_CHAR);
      return;
    }
    /* for neck, finger, and wrist, try pos 2 if pos 1 is already full */
    if ((where == WearPosition.FINGER_R)
        || (where == WearPosition.NECK_1)
        || (where == WearPosition.WRIST_R)) {
      if (ch.getEq(where) != null) {
        where = where.next();
      }
    }

    if (ch.getEq(where) != null) {
      Comm.sendToChar(ch, "%s", alreadyWearing[where.value()]);
      return;
    }
    wearMessage(ch, obj, where);
    objFromChar(obj);
    equipChar(ch, obj, where);
  }

  public static WearPosition findEqPos(CharData ch, ObjData obj, String arg) {
    WearPosition where = null;
    int keywordIndex;

    final String[] keywords = {
      "!RESERVED!",
      "finger",
      "!RESERVED!",
      "neck",
      "!RESERVED!",
      "body",
      "head",
      "legs",
      "feet",
      "hands",
      "arms",
      "shield",
      "about",
      "waist",
      "wrist",
      "!RESERVED!",
      "!RESERVED!",
      "!RESERVED!",
      "\n"
    };

    if (arg == null || arg.isEmpty()) {
      if (obj.canWear(ObjWearFlag.FINGER)) {
        where = WearPosition.FINGER_R;
      }
      if (obj.canWear(ObjWearFlag.NECK)) {
        where = WearPosition.NECK_1;
      }
      if (obj.canWear(ObjWearFlag.BODY)) {
        where = WearPosition.BODY;
      }
      if (obj.canWear(ObjWearFlag.HEAD)) {
        where = WearPosition.HEAD;
      }
      if (obj.canWear(ObjWearFlag.LEGS)) {
        where = WearPosition.LEGS;
      }
      if (obj.canWear(ObjWearFlag.FEET)) {
        where = WearPosition.FEET;
      }
      if (obj.canWear(ObjWearFlag.HANDS)) {
        where = WearPosition.HANDS;
      }
      if (obj.canWear(ObjWearFlag.ARMS)) {
        where = WearPosition.ARMS;
      }
      if (obj.canWear(ObjWearFlag.SHIELD)) {
        where = WearPosition.SHIELD;
      }
      if (obj.canWear(ObjWearFlag.ABOUT)) {
        where = WearPosition.ABOUT;
      }
      if (obj.canWear(ObjWearFlag.WAIST)) {
        where = WearPosition.WAIST;
      }
      if (obj.canWear(ObjWearFlag.WRIST)) {
        where = WearPosition.WRIST_R;
      }
    } else if ((keywordIndex = Interpreter.searchBlock(arg, keywords, false)) < 0) {
      Comm.sendToChar(ch, "'%s'?  What part of your body is THAT?\r\n", arg);
    } else {
      where = WearPosition.fromValue(keywordIndex);
    }

    return where;
  }

  public static void doWear(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder sb1 = new StringBuilder();
    StringBuilder sb2 = new StringBuilder();
    String arg1;
    String arg2;
    ObjData obj;
    ObjData nextObj;
    WearPosition where;
    int dotmode;
    int itemsWorn = 0;

    Interpreter.twoArguments(argument, sb1, sb2);
    arg1 = sb1.toString();
    arg2 = sb2.toString();

    if (arg1.isEmpty()) {
      Comm.sendToChar(ch, "Wear what?\r\n");
      return;
    }
    Arg a = new Arg(arg1);
    dotmode = a.dots();
    arg1 = a.v;

    if (!arg2.isEmpty() && (dotmode != FIND_INDIV)) {
      Comm.sendToChar(ch, "You can't specify the same body location for more than one item!\r\n");
      return;
    }
    if (dotmode == FIND_ALL) {
      for (obj = ch.getCarrying(); obj != null; obj = nextObj) {
        nextObj = obj.getNextContent();
        if (ch.canSeeObj(obj) && (where = findEqPos(ch, obj, null)) != null) {
          itemsWorn++;
          performWear(ch, obj, where);
        }
      }
      if (itemsWorn == 0) {
        Comm.sendToChar(ch, "You don't seem to have anything wearable.\r\n");
      }
    } else if (dotmode == FIND_ALLDOT) {
      if (arg1.isEmpty()) {
        Comm.sendToChar(ch, "Wear all of what?\r\n");
        return;
      }
      if ((obj = getObjInListVis(ch, arg1, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You don't seem to have any %ss.\r\n", arg1);
      } else {
        while (obj != null) {
          nextObj = getObjInListVis(ch, arg1, null, obj.getNextContent());
          if ((where = findEqPos(ch, obj, null)) != null) {
            performWear(ch, obj, where);
          } else {
            Comm.act("You can't wear $p.", false, ch, obj, null, Comm.TO_CHAR);
          }
          obj = nextObj;
        }
      }
    } else {
      if ((obj = getObjInListVis(ch, arg1, null, ch.getCarrying())) == null) {
        Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg1), arg1);
      } else {
        if ((where = findEqPos(ch, obj, arg2)) != null) {
          performWear(ch, obj, where);
        } else if (arg2.isEmpty()) {
          Comm.act("You can't wear $p.", false, ch, obj, null, Comm.TO_CHAR);
        }
      }
    }
  }

  public static void doWield(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    ObjData obj;

    Interpreter.oneArgument(argument, argsb);
    String arg = argsb.toString();

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Wield what?\r\n");
    } else if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
      Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg), arg);
    } else {
      if (!obj.canWear(ObjWearFlag.WIELD)) {
        Comm.sendToChar(ch, "You can't wield that.\r\n");
      } else if (obj.getWeight() > Constants.strApp[ch.strengthApplyIndex()].wieldW) {
        Comm.sendToChar(ch, "It's too heavy for you to use.\r\n");
      } else {
        performWear(ch, obj, WearPosition.WIELD);
      }
    }
  }

  public static void doGrab(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    ObjData obj;

    Interpreter.oneArgument(argument, argsb);
    String arg = argsb.toString();

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Hold what?\r\n");
    } else if ((obj = getObjInListVis(ch, arg, null, ch.getCarrying())) == null) {
      Comm.sendToChar(ch, "You don't seem to have %s %s.\r\n", AN(arg), arg);
    } else {
      if (obj.getType() == ItemType.LIGHT) {
        performWear(ch, obj, WearPosition.LIGHT);
      } else {
        if (!obj.canWear(ObjWearFlag.HOLD)
            && obj.getType() != ItemType.WAND
            && obj.getType() != ItemType.STAFF
            && obj.getType() != ItemType.SCROLL
            && obj.getType() != ItemType.POTION) {
          Comm.sendToChar(ch, "You can't hold that.\r\n");
        } else {
          performWear(ch, obj, WearPosition.HOLD);
        }
      }
    }
  }

  public static void performRemove(CharData ch, WearPosition pos) {
    ObjData obj;

    if ((obj = ch.getEq(pos)) == null) {
      log("SYSERR: perform_remove: bad pos %d passed.", pos.value());
    } else if (obj.isExtraFlagged(ObjExtraFlag.NODROP)) {
      Comm.act("You can't remove $p, it must be CURSED!", false, ch, obj, null, Comm.TO_CHAR);
    } else if (ch.getCarryItems() >= ch.canCarryN()) {
      Comm.act("$p: you can't carry that many items!", false, ch, obj, null, Comm.TO_CHAR);
    } else {
      objToChar(unequipChar(ch, pos), ch);
      Comm.act("You stop using $p.", false, ch, obj, null, Comm.TO_CHAR);
      Comm.act("$n stops using $p.", true, ch, obj, null, Comm.TO_ROOM);
    }
  }

  public static void doRemove(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder argsb = new StringBuilder();
    int i;
    int dotmode;
    boolean found;

    Interpreter.oneArgument(argument, argsb);
    String arg = argsb.toString();

    if (arg.isEmpty()) {
      Comm.sendToChar(ch, "Remove what?\r\n");
      return;
    }
    Arg a = new Arg(arg);
    dotmode = a.dots();
    arg = a.v;

    if (dotmode == FIND_ALL) {
      found = false;
      for (i = 0; i < NUM_WEARS; i++) {
        if (ch.getEq(i) != null) {
          performRemove(ch, WearPosition.fromValue(i));
          found = true;
        }
      }
      if (!found) {
        Comm.sendToChar(ch, "You're not using anything.\r\n");
      }
    } else if (dotmode == FIND_ALLDOT) {
      if (arg.isEmpty()) {
        Comm.sendToChar(ch, "Remove all of what?\r\n");
      } else {
        found = false;
        for (i = 0; i < NUM_WEARS; i++) {
          if (ch.getEq(i) != null
              && ch.canSeeObj(ch.getEq(i))
              && isname(arg, ch.getEq(i).getName()) != 0) {
            performRemove(ch, WearPosition.fromValue(i));
            found = true;
          }
        }
        if (!found) {
          Comm.sendToChar(ch, "You don't seem to be using any %ss.\r\n", arg);
        }
      }
    } else {
      if ((i = getObjPosInEquipVis(ch, arg, null, ch.getEquipment())) < 0) {
        Comm.sendToChar(ch, "You don't seem to be using %s %s.\r\n", AN(arg), arg);
      } else {
        performRemove(ch, WearPosition.fromValue(i));
      }
    }
  }
}
