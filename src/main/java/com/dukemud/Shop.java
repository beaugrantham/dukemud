// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): shop.c, shop.h
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: shop.c                                        Part of CircleMUD *
// *  Usage: shopkeepers: loading config files, spec procs.                  *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//
// /* ************************************************************************
// *   File: shop.h                                        Part of CircleMUD *
// *  Usage: shop file definitions, structures, constants                    *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Comm.TO_CHAR;
import static com.dukemud.Comm.TO_ROOM;
import static com.dukemud.Comm.act;
import static com.dukemud.Comm.sendToChar;
import static com.dukemud.Db.REAL;
import static com.dukemud.Db.atoi;
import static com.dukemud.Db.freadString;
import static com.dukemud.Db.readObject;
import static com.dukemud.Db.realMobile;
import static com.dukemud.Db.realObject;
import static com.dukemud.Db.realRoom;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.extractObj;
import static com.dukemud.Handler.fname;
import static com.dukemud.Handler.getCharNum;
import static com.dukemud.Handler.getNumber;
import static com.dukemud.Handler.getObjInListNum;
import static com.dukemud.Handler.getObjInListVis;
import static com.dukemud.Handler.isname;
import static com.dukemud.Handler.objFromChar;
import static com.dukemud.Handler.objToChar;
import static com.dukemud.Interpreter.isNumber;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_OBJ_AFFECT;
import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Utils.AN;
import static com.dukemud.Utils.CAP;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.IS_SET;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.YESNO;
import static com.dukemud.Utils.getLine;
import static com.dukemud.Utils.isdigit;
import static com.dukemud.Utils.isspace;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.sprintbit;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strnCmp;

import com.dukemud.Structs.Special;
import com.dukemud.Structs.StrRef;
import com.dukemud.act.ActComm;
import com.dukemud.act.ActSocial;
import com.dukemud.act.ActWizard;
import com.dukemud.model.CharData;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.ItemType;
import com.dukemud.type.ObjExtraFlag;

/**
 * Port of CircleMUD 3.1 shop.c and shop.h: shopkeepers: loading config files, spec procs.
 *
 * <p>The entire shop rewrite for Circle 3.0 was done by Jeff Fink. Thanks Jeff!
 *
 * <p>Java notes: C "char *arg" parameters that the callee rewrites in place (transaction_amt) are
 * StrRef here; C snprintf() truncation into fixed buffers is kept by sn().
 */
public final class Shop {
  private Shop() {}

  /* ---------------------------------------------------------------- shop.h */

  public static class ShopBuyData {
    public int type;
    public String keywords;
  }

  public static int BUY_TYPE(ShopBuyData i) {
    return i.type;
  }

  public static String BUY_WORD(ShopBuyData i) {
    return i.keywords;
  }

  public static class ShopData {
    public int vnum; /* Virtual number of this shop */
    public int[] producing; /* Which item to produce (virtual) */
    public float profitBuy; /* Factor to multiply cost with */
    public float profitSell; /* Factor to multiply cost with */
    public ShopBuyData[] type; /* Which items to trade */
    public String noSuchItem1; /* Message if keeper hasn't got an item */
    public String noSuchItem2; /* Message if player hasn't got an item */
    public String missingCash1; /* Message if keeper hasn't got cash */
    public String missingCash2; /* Message if player hasn't got cash */
    public String doNotBuy; /* If keeper dosn't buy such things */
    public String messageBuy; /* Message when player buys item */
    public String messageSell; /* Message when player sells item */
    public int temper1; /* How does keeper react if no money */
    public long bitvector; /* Can attack? Use bank? Cast here? */
    public int keeper; /* The mobile who owns the shop (rnum) */
    public int withWho; /* Who does the shop trade with? */
    public int[] inRoom; /* Where is the shop? */
    public int open1;
    public int open2; /* When does the shop open? */
    public int close1;
    public int close2; /* When does the shop close? */
    public int bankAccount; /* Store all gold over 15000 (disabled) */
    public int lastsort; /* How many items are sorted in inven? */
    public Special func; /* Secondary spec_proc for shopkeeper */
  }

  public static final int MAX_TRADE = 5; /* List maximums for compatibility */
  public static final int MAX_PROD = 5; /* with shops before v3.0 */
  public static final String VERSION3_TAG = "v3.0"; /* The file has v3.0 shops in it! */
  public static final int MAX_SHOP_OBJ = 100; /* "Soft" maximum for list maximums */

  /* Pretty general macros that could be used elsewhere */
  public static boolean IS_GOD(CharData ch) {
    return !ch.isNpc() && (ch.getLevel() >= LVL_GOD);
  }

  /* Possible states for objects trying to be sold */
  public static final int OBJECT_DEAD = 0;
  public static final int OBJECT_NOTOK = 1;
  public static final int OBJECT_OK = 2;
  public static final int OBJECT_NOVAL = 3;

  /* Types of lists to read */
  public static final int LIST_PRODUCE = 0;
  public static final int LIST_TRADE = 1;
  public static final int LIST_ROOM = 2;

  /* Whom will we not trade with (bitvector for SHOP_TRADE_WITH()) */
  public static final int TRADE_NOGOOD = (1 << 0);
  public static final int TRADE_NOEVIL = (1 << 1);
  public static final int TRADE_NONEUTRAL = (1 << 2);
  public static final int TRADE_NOMAGIC_USER = (1 << 3);
  public static final int TRADE_NOCLERIC = (1 << 4);
  public static final int TRADE_NOTHIEF = (1 << 5);
  public static final int TRADE_NOWARRIOR = (1 << 6);

  public static class StackData {
    public int[] data = new int[100];
    public int len;
  }

  /* Which expression type we are now parsing */
  public static final int OPER_OPEN_PAREN = 0;
  public static final int OPER_CLOSE_PAREN = 1;
  public static final int OPER_OR = 2;
  public static final int OPER_AND = 3;
  public static final int OPER_NOT = 4;
  public static final int MAX_OPER = 4;

  public static int SHOP_NUM(int i) {
    return game.shopIndex[i].vnum;
  }

  public static int SHOP_KEEPER(int i) {
    return game.shopIndex[i].keeper;
  }

  public static int SHOP_OPEN1(int i) {
    return game.shopIndex[i].open1;
  }

  public static int SHOP_CLOSE1(int i) {
    return game.shopIndex[i].close1;
  }

  public static int SHOP_OPEN2(int i) {
    return game.shopIndex[i].open2;
  }

  public static int SHOP_CLOSE2(int i) {
    return game.shopIndex[i].close2;
  }

  public static int SHOP_ROOM(int i, int num) {
    return game.shopIndex[i].inRoom[num];
  }

  public static int SHOP_BUYTYPE(int i, int num) {
    return BUY_TYPE(game.shopIndex[i].type[num]);
  }

  public static String SHOP_BUYWORD(int i, int num) {
    return BUY_WORD(game.shopIndex[i].type[num]);
  }

  public static int SHOP_PRODUCT(int i, int num) {
    return game.shopIndex[i].producing[num];
  }

  public static int SHOP_BANK(int i) {
    return game.shopIndex[i].bankAccount;
  }

  public static void SHOP_BANK(int i, int v) {
    game.shopIndex[i].bankAccount = v;
  }

  public static int SHOP_BROKE_TEMPER(int i) {
    return game.shopIndex[i].temper1;
  }

  public static long SHOP_BITVECTOR(int i) {
    return game.shopIndex[i].bitvector;
  }

  public static int SHOP_TRADE_WITH(int i) {
    return game.shopIndex[i].withWho;
  }

  public static int SHOP_SORT(int i) {
    return game.shopIndex[i].lastsort;
  }

  public static void SHOP_SORT(int i, int v) {
    game.shopIndex[i].lastsort = v;
  }

  public static float SHOP_BUYPROFIT(int i) {
    return game.shopIndex[i].profitBuy;
  }

  public static float SHOP_SELLPROFIT(int i) {
    return game.shopIndex[i].profitSell;
  }

  public static Special SHOP_FUNC(int i) {
    return game.shopIndex[i].func;
  }

  public static boolean NOTRADE_GOOD(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOGOOD);
  }

  public static boolean NOTRADE_EVIL(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOEVIL);
  }

  public static boolean NOTRADE_NEUTRAL(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NONEUTRAL);
  }

  public static boolean NOTRADE_MAGIC_USER(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOMAGIC_USER);
  }

  public static boolean NOTRADE_CLERIC(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOCLERIC);
  }

  public static boolean NOTRADE_THIEF(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOTHIEF);
  }

  public static boolean NOTRADE_WARRIOR(int i) {
    return IS_SET(SHOP_TRADE_WITH(i), TRADE_NOWARRIOR);
  }

  public static final int WILL_START_FIGHT = (1 << 0);
  public static final int WILL_BANK_MONEY = (1 << 1);

  public static boolean SHOP_KILL_CHARS(int i) {
    return IS_SET(SHOP_BITVECTOR(i), WILL_START_FIGHT);
  }

  public static boolean SHOP_USES_BANK(int i) {
    return IS_SET(SHOP_BITVECTOR(i), WILL_BANK_MONEY);
  }

  public static final int MIN_OUTSIDE_BANK = 5000;
  public static final int MAX_OUTSIDE_BANK = 15000;

  public static final String MSG_NOT_OPEN_YET = "Come back later!";
  public static final String MSG_NOT_REOPEN_YET = "Sorry, we have closed, but come back later.";
  public static final String MSG_CLOSED_FOR_DAY = "Sorry, come back tomorrow.";
  public static final String MSG_NO_STEAL_HERE = "$n is a bloody thief!";
  public static final String MSG_NO_SEE_CHAR = "I don't trade with someone I can't see!";
  public static final String MSG_NO_SELL_ALIGN = "Get out of here before I call the guards!";
  public static final String MSG_NO_SELL_CLASS = "We don't serve your kind here!";
  public static final String MSG_NO_USED_WANDSTAFF = "I don't buy used up wands or staves!";
  public static final String MSG_CANT_KILL_KEEPER = "Get out of here before I call the guards!";

  /* ---------------------------------------------------------------- shop.c */

  /* Local variables */
  public static Command cmdSay;
  public static Command cmdTell;
  public static Command cmdEmote;
  public static Command cmdSlap;
  public static Command cmdPuke;

  /* C snprintf(buf, size, ...) leaves at most size-1 characters in buf. */
  private static String sn(String s, int size) {
    return s.length() > size - 1 ? s.substring(0, size - 1) : s;
  }

  /* a StrRef over a local String, for the "get_number(&tmp)" and in-place argument idioms */
  private static StrRef box(String s) {
    final String[] h = {s};
    return StrRef.of(() -> h[0], v -> h[0] = v);
  }

  /* char at index i of a C string, '\0' at or past the terminator */
  private static char at(CharSequence s, int i) {
    return i >= 0 && i < s.length() ? s.charAt(i) : '\0';
  }

  /* config arrays */
  public static final String[] operatorStr = {"[({", "])}", "|+", "&*", "^'"};

  /* Constant list for printing out who we sell to */
  public static final String[] tradeLetters = {
    "Good", /* First, the alignment based ones */
    "Evil",
    "Neutral",
    "Magic User", /* Then the class based ones */
    "Cleric",
    "Thief",
    "Warrior",
    "\n"
  };

  public static final String[] shopBits = {"WILL_FIGHT", "USES_BANK", "\n"};

  public static boolean isOkChar(CharData keeper, CharData ch, int shopNr) {
    String buf;

    if (!keeper.canSee(ch)) {
      String actbuf = MSG_NO_SEE_CHAR;
      ActComm.doSay(keeper, actbuf, cmdSay, 0);
      return false;
    }
    if (IS_GOD(ch)) {
      return true;
    }

    if ((ch.isGood() && NOTRADE_GOOD(shopNr))
        || (ch.isEvil() && NOTRADE_EVIL(shopNr))
        || (ch.isNeutral() && NOTRADE_NEUTRAL(shopNr))) {
      buf = sn(Printf.format("%s %s", ch.getName(), MSG_NO_SELL_ALIGN), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return false;
    }
    if (ch.isNpc()) {
      return true;
    }

    if ((ch.isMagicUser() && NOTRADE_MAGIC_USER(shopNr))
        || (ch.isCleric() && NOTRADE_CLERIC(shopNr))
        || (ch.isThief() && NOTRADE_THIEF(shopNr))
        || (ch.isWarrior() && NOTRADE_WARRIOR(shopNr))) {
      buf = sn(Printf.format("%s %s", ch.getName(), MSG_NO_SELL_CLASS), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return false;
    }
    return true;
  }

  public static boolean isOpen(CharData keeper, int shopNr, boolean msg) {
    String buf = "";

    if (SHOP_OPEN1(shopNr) > game.timeInfo.getHours()) {
      buf = MSG_NOT_OPEN_YET;
    } else if (SHOP_CLOSE1(shopNr) < game.timeInfo.getHours()) {
      if (SHOP_OPEN2(shopNr) > game.timeInfo.getHours()) {
        buf = MSG_NOT_REOPEN_YET;
      } else if (SHOP_CLOSE2(shopNr) < game.timeInfo.getHours()) {
        buf = MSG_CLOSED_FOR_DAY;
      }
    }
    if (buf.isEmpty()) {
      return true;
    }
    if (msg) {
      ActComm.doSay(keeper, buf, cmdTell, 0);
    }
    return false;
  }

  public static boolean isOk(CharData keeper, CharData ch, int shopNr) {
    if (isOpen(keeper, shopNr, true)) {
      return (isOkChar(keeper, ch, shopNr));
    } else {
      return false;
    }
  }

  public static void push(StackData stack, int pushval) {
    stack.data[stack.len++] = pushval;
  }

  public static int top(StackData stack) {
    if (stack.len > 0) {
      return (stack.data[stack.len - 1]);
    } else {
      return (NOTHING);
    }
  }

  public static int pop(StackData stack) {
    if (stack.len > 0) {
      return (stack.data[--stack.len]);
    } else {
      log("SYSERR: Illegal expression %d in shop keyword list.", stack.len);
      return (0);
    }
  }

  public static void evaluateOperation(StackData ops, StackData vals) {
    int oper;

    if ((oper = pop(ops)) == OPER_NOT) {
      push(vals, pop(vals) == 0 ? 1 : 0);
    } else {
      int val1 = pop(vals);
      int val2 = pop(vals);

      /* Compiler would previously short-circuit these. */
      if (oper == OPER_AND) {
        push(vals, (val1 != 0 && val2 != 0) ? 1 : 0);
      } else if (oper == OPER_OR) {
        push(vals, (val1 != 0 || val2 != 0) ? 1 : 0);
      }
    }
  }

  public static int findOperNum(char token) {
    int oindex;

    for (oindex = 0; oindex <= MAX_OPER; oindex++) {
      if (operatorStr[oindex].indexOf(token) >= 0) {
        return (oindex);
      }
    }
    return (NOTHING);
  }

  public static int evaluateExpression(ObjData obj, String expr) {
    StackData ops = new StackData();
    StackData vals = new StackData();
    int ptr;
    int end;
    String name;
    int temp;
    int eindex;

    if (expr == null || expr.isEmpty()) /* Allows opening ( first. */ {
      return (1);
    }

    ops.len = vals.len = 0;
    ptr = 0;
    while (at(expr, ptr) != '\0') {
      if (isspace(at(expr, ptr))) {
        ptr++;
      } else {
        if ((temp = findOperNum(at(expr, ptr))) == NOTHING) {
          end = ptr;
          while (at(expr, ptr) != '\0'
              && !isspace(at(expr, ptr))
              && findOperNum(at(expr, ptr)) == NOTHING) {
            ptr++;
          }
          name = expr.substring(end, ptr);
          for (eindex = 0; ObjExtraFlag.NAMES[eindex].charAt(0) != '\n'; eindex++) {
            if (strCmp(name, ObjExtraFlag.NAMES[eindex]) == 0) {
              push(vals, obj.extraFlags().has(ObjExtraFlag.values()[eindex]) ? 1 : 0);
              break;
            }
          }
          if (ObjExtraFlag.NAMES[eindex].charAt(0) == '\n') {
            push(vals, isname(name, obj.getName()));
          }
        } else {
          if (temp != OPER_OPEN_PAREN) {
            while (top(ops) > temp) {
              evaluateOperation(ops, vals);
            }
          }

          if (temp == OPER_CLOSE_PAREN) {
            if ((temp = pop(ops)) != OPER_OPEN_PAREN) {
              log("SYSERR: Illegal parenthesis in shop keyword expression.");
              return (0);
            }
          } else {
            push(ops, temp);
          }
          ptr++;
        }
      }
    }
    while (top(ops) != NOTHING) {
      evaluateOperation(ops, vals);
    }
    temp = pop(vals);
    if (top(vals) != NOTHING) {
      log("SYSERR: Extra operands left on shop keyword expression stack.");
      return (0);
    }
    return (temp);
  }

  public static int tradeWith(ObjData item, int shopNr) {
    int counter;

    if (item.getCost() < 1) {
      return (OBJECT_NOVAL);
    }

    if (item.isExtraFlagged(ObjExtraFlag.NOSELL)) {
      return (OBJECT_NOTOK);
    }

    for (counter = 0; SHOP_BUYTYPE(shopNr, counter) != NOTHING; counter++) {
      if (SHOP_BUYTYPE(shopNr, counter) == item.getType().value()) {
        if (item.getVal(2) == 0
            && (item.getType() == ItemType.WAND || item.getType() == ItemType.STAFF)) {
          return (OBJECT_DEAD);
        } else if (evaluateExpression(item, SHOP_BUYWORD(shopNr, counter)) != 0) {
          return (OBJECT_OK);
        }
      }
    }
    return (OBJECT_NOTOK);
  }

  public static boolean sameObj(ObjData obj1, ObjData obj2) {
    int aindex;

    if (obj1 == null || obj2 == null) {
      return obj1 == obj2;
    }

    if (obj1.getRnum() != obj2.getRnum()) {
      return false;
    }

    if (obj1.getCost() != obj2.getCost()) {
      return false;
    }

    if (obj1.extraFlags().bits() != obj2.extraFlags().bits()) {
      return false;
    }

    for (aindex = 0; aindex < MAX_OBJ_AFFECT; aindex++) {
      if ((obj1.getAffected(aindex).getLocation() != obj2.getAffected(aindex).getLocation())
          || (obj1.getAffected(aindex).getModifier() != obj2.getAffected(aindex).getModifier())) {
        return false;
      }
    }

    return true;
  }

  public static boolean shopProducing(ObjData item, int shopNr) {
    int counter;

    if (item.getRnum() == NOTHING) {
      return false;
    }

    for (counter = 0; SHOP_PRODUCT(shopNr, counter) != NOTHING; counter++) {
      if (sameObj(item, game.objProto[SHOP_PRODUCT(shopNr, counter)])) {
        return true;
      }
    }
    return false;
  }

  public static int transactionAmt(StrRef arg) {
    StringBuilder buf = new StringBuilder();

    String buywhat;

    /*
     * If we have two arguments, it means 'buy 5 3', or buy 5 of #3.
     * We don't do that if we only have one argument, like 'buy 5', buy #5.
     * Code from Andrey Fidrya <andrey@ALEX-UA.COM>
     */
    buywhat = oneArgument(arg.get(), buf);
    if (!buywhat.isEmpty() && buf.length() > 0 && isNumber(buf.toString())) {
      arg.set(arg.get().substring(buf.length() + 1)); /* strcpy(arg, arg + strlen(buf) + 1) */
      return (atoi(buf.toString()));
    }
    return (1);
  }

  public static String timesMessage(ObjData obj, String name, int num) {
    String buf;
    int len;
    String ptr;

    if (obj != null) {
      len = obj.getShortDescription().length(); /* strlcpy returns strlen(src) */
      buf = sn(obj.getShortDescription(), 256);
    } else {
      int dot = name.indexOf('.');
      if (dot < 0) {
        ptr = name;
      } else {
        ptr = name.substring(dot + 1);
      }
      String full = Printf.format("%s %s", AN(ptr), ptr);
      len = full.length(); /* snprintf returns the untruncated length */
      buf = sn(full, 256);
    }

    if (num > 1 && len < 256) {
      buf = buf + sn(Printf.format(" (x %d)", num), 256 - len);
    }

    return (buf);
  }

  public static ObjData getSlideObjVis(CharData ch, String name, ObjData list) {
    ObjData i;
    ObjData lastMatch = null;
    int j;
    int number;
    StrRef tmp = box(sn(name, MAX_INPUT_LENGTH));

    if ((number = getNumber(tmp)) == 0) {
      return (null);
    }

    for (i = list, j = 1; i != null && (j <= number); i = i.getNextContent()) {
      if (isname(tmp.get(), i.getName()) != 0) {
        if (ch.canSeeObj(i) && !sameObj(lastMatch, i)) {
          if (j == number) {
            return (i);
          }
          lastMatch = i;
          j++;
        }
      }
    }
    return (null);
  }

  public static ObjData getHashObjVis(CharData ch, String name, ObjData list) {
    ObjData loop;
    ObjData lastObj = null;
    int qindex;

    if (isNumber(name)) {
      qindex = atoi(name);
    } else if (isNumber(name.substring(1))) {
      qindex = atoi(name.substring(1));
    } else {
      return (null);
    }

    for (loop = list; loop != null; loop = loop.getNextContent()) {
      if (ch.canSeeObj(loop) && loop.getCost() > 0) {
        if (!sameObj(lastObj, loop)) {
          if (--qindex == 0) {
            return (loop);
          }
          lastObj = loop;
        }
      }
    }
    return (null);
  }

  public static ObjData getPurchaseObj(
      CharData ch, String arg, CharData keeper, int shopNr, boolean msg) {
    StringBuilder nameb = new StringBuilder();
    String name;
    ObjData obj;

    oneArgument(arg, nameb);
    name = nameb.toString();
    do {
      if (at(name, 0) == '#' || isNumber(name)) {
        obj = getHashObjVis(ch, name, keeper.getCarrying());
      } else {
        obj = getSlideObjVis(ch, name, keeper.getCarrying());
      }
      if (obj == null) {
        if (msg) {
          String buf;

          buf =
              sn(Printf.format(game.shopIndex[shopNr].noSuchItem1, ch.getName()), MAX_INPUT_LENGTH);
          ActComm.doTell(keeper, buf, cmdTell, 0);
        }
        return (null);
      }
      if (obj.getCost() <= 0) {
        extractObj(obj);
        obj = null;
      }
    } while (obj == null);
    return (obj);
  }

  /*
   * Shop purchase adjustment, based on charisma-difference from buyer to keeper.
   * (See the table in shop.c: 1 + diff/70.)  Computed in single precision, as in C.
   */
  public static int buyPrice(ObjData obj, int shopNr, CharData keeper, CharData buyer) {
    return (int)
        (obj.getCost()
            * SHOP_BUYPROFIT(shopNr)
            * (1 + (keeper.getCha() - buyer.getCha()) / (float) 70));
  }

  /*
   * When the shopkeeper is buying, we reverse the discount. Also make sure
   * we don't buy for more than we sell for, to prevent infinite money-making.
   */
  public static int sellPrice(ObjData obj, int shopNr, CharData keeper, CharData seller) {
    float sellCostModifier =
        SHOP_SELLPROFIT(shopNr) * (1 - (keeper.getCha() - seller.getCha()) / (float) 70);
    float buyCostModifier =
        SHOP_BUYPROFIT(shopNr) * (1 + (keeper.getCha() - seller.getCha()) / (float) 70);

    if (sellCostModifier > buyCostModifier) {
      sellCostModifier = buyCostModifier;
    }

    return (int) (obj.getCost() * sellCostModifier);
  }

  public static void shoppingBuy(StrRef arg, CharData ch, CharData keeper, int shopNr) {
    String tempstr;
    String tempbuf;
    ObjData obj;
    ObjData lastObj = null;
    int goldamt = 0;
    int buynum;
    int bought = 0;

    if (!isOk(keeper, ch, shopNr)) {
      return;
    }

    if (SHOP_SORT(shopNr) < keeper.getCarryItems()) {
      sortKeeperObjs(keeper, shopNr);
    }

    if ((buynum = transactionAmt(arg)) < 0) {
      String buf;

      buf =
          sn(
              Printf.format("%s A negative amount?  Try selling me something.", ch.getName()),
              MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    if (arg.get().isEmpty() || buynum == 0) {
      String buf;

      buf = sn(Printf.format("%s What do you want to buy??", ch.getName()), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    if ((obj = getPurchaseObj(ch, arg.get(), keeper, shopNr, true)) == null) {
      return;
    }

    if (buyPrice(obj, shopNr, keeper, ch) > ch.getGold() && !IS_GOD(ch)) {
      String actbuf;

      actbuf =
          sn(Printf.format(game.shopIndex[shopNr].missingCash2, ch.getName()), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, actbuf, cmdTell, 0);

      switch (SHOP_BROKE_TEMPER(shopNr)) {
        case 0:
          ActSocial.doAction(keeper, ch.getName(), cmdPuke, 0);
          return;
        case 1:
          ActWizard.doEcho(keeper, "smokes on his joint.", cmdEmote, Interpreter.SCMD_EMOTE);
          return;
        default:
          return;
      }
    }
    if (ch.getCarryItems() + 1 > ch.canCarryN()) {
      sendToChar(ch, "%s: You can't carry any more items.\r\n", fname(obj.getName()));
      return;
    }
    if (ch.getCarryWeight() + obj.getWeight() > ch.canCarryW()) {
      sendToChar(ch, "%s: You can't carry that much weight.\r\n", fname(obj.getName()));
      return;
    }
    while (obj != null
        && (ch.getGold() >= buyPrice(obj, shopNr, keeper, ch) || IS_GOD(ch))
        && ch.getCarryItems() < ch.canCarryN()
        && bought < buynum
        && ch.getCarryWeight() + obj.getWeight() <= ch.canCarryW()) {
      int charged;

      bought++;
      /* Test if producing shop ! */
      if (shopProducing(obj, shopNr)) {
        obj = readObject(obj.getRnum(), REAL);
      } else {
        objFromChar(obj);
        SHOP_SORT(shopNr, SHOP_SORT(shopNr) - 1);
      }
      objToChar(obj, ch);

      charged = buyPrice(obj, shopNr, keeper, ch);
      goldamt += charged;
      if (!IS_GOD(ch)) {
        ch.setGold(ch.getGold() - charged);
      }

      lastObj = obj;
      obj = getPurchaseObj(ch, arg.get(), keeper, shopNr, false);
      if (!sameObj(obj, lastObj)) {
        break;
      }
    }

    if (bought < buynum) {
      String buf;

      if (obj == null || !sameObj(lastObj, obj)) {
        buf =
            sn(
                Printf.format("%s I only have %d to sell you.", ch.getName(), bought),
                MAX_INPUT_LENGTH);
      } else if (ch.getGold() < buyPrice(obj, shopNr, keeper, ch)) {
        buf =
            sn(Printf.format("%s You can only afford %d.", ch.getName(), bought), MAX_INPUT_LENGTH);
      } else if (ch.getCarryItems() >= ch.canCarryN()) {
        buf = sn(Printf.format("%s You can only hold %d.", ch.getName(), bought), MAX_INPUT_LENGTH);
      } else if (ch.getCarryWeight() + obj.getWeight() > ch.canCarryW()) {
        buf =
            sn(Printf.format("%s You can only carry %d.", ch.getName(), bought), MAX_INPUT_LENGTH);
      } else {
        buf =
            sn(
                Printf.format("%s Something screwy only gave you %d.", ch.getName(), bought),
                MAX_INPUT_LENGTH);
      }
      ActComm.doTell(keeper, buf, cmdTell, 0);
    }
    if (!IS_GOD(ch)) {
      keeper.setGold(keeper.getGold() + goldamt);
    }

    tempstr = sn(timesMessage(ch.getCarrying(), null, bought), MAX_INPUT_LENGTH);

    tempbuf = sn(Printf.format("$n buys %s.", tempstr), MAX_INPUT_LENGTH);
    act(tempbuf, false, ch, obj, null, TO_ROOM);

    tempbuf =
        sn(
            Printf.format(game.shopIndex[shopNr].messageBuy, ch.getName(), goldamt),
            MAX_INPUT_LENGTH);
    ActComm.doTell(keeper, tempbuf, cmdTell, 0);

    sendToChar(ch, "You now have %s.\r\n", tempstr);

    if (SHOP_USES_BANK(shopNr)) {
      if (keeper.getGold() > MAX_OUTSIDE_BANK) {
        SHOP_BANK(shopNr, SHOP_BANK(shopNr) + (keeper.getGold() - MAX_OUTSIDE_BANK));
        keeper.setGold(MAX_OUTSIDE_BANK);
      }
    }
  }

  public static ObjData getSellingObj(
      CharData ch, String name, CharData keeper, int shopNr, boolean msg) {
    String buf;
    ObjData obj;
    int result;

    if ((obj = getObjInListVis(ch, name, null, ch.getCarrying())) == null) {
      if (msg) {
        String tbuf;

        tbuf =
            sn(Printf.format(game.shopIndex[shopNr].noSuchItem2, ch.getName()), MAX_INPUT_LENGTH);
        ActComm.doTell(keeper, tbuf, cmdTell, 0);
      }
      return (null);
    }
    if ((result = tradeWith(obj, shopNr)) == OBJECT_OK) {
      return (obj);
    }

    if (!msg) {
      return (null);
    }

    switch (result) {
      case OBJECT_NOVAL:
        buf =
            sn(
                Printf.format(
                    "%s You've got to be kidding, that thing is worthless!", ch.getName()),
                MAX_INPUT_LENGTH);
        break;
      case OBJECT_NOTOK:
        buf = sn(Printf.format(game.shopIndex[shopNr].doNotBuy, ch.getName()), MAX_INPUT_LENGTH);
        break;
      case OBJECT_DEAD:
        buf = sn(Printf.format("%s %s", ch.getName(), MSG_NO_USED_WANDSTAFF), MAX_INPUT_LENGTH);
        break;
      default:
        log(
            "SYSERR: Illegal return value of %d from trade_with() (%s)",
            result, "shop.c"); /* Someone might rename it... */
        buf = sn(Printf.format("%s An error has occurred.", ch.getName()), MAX_INPUT_LENGTH);
        break;
    }
    ActComm.doTell(keeper, buf, cmdTell, 0);
    return (null);
  }

  /*
   * This function is a slight hack!  To make sure that duplicate items are
   * only listed once on the "list", this function groups "identical"
   * objects together on the shopkeeper's inventory list.  The hack involves
   * knowing how the list is put together, and manipulating the order of
   * the objects on the list.  (But since most of DIKU is not encapsulated,
   * and information hiding is almost never used, it isn't that big a deal) -JF
   */
  public static ObjData slideObj(ObjData obj, CharData keeper, int shopNr) {
    ObjData loop;
    int temp;

    if (SHOP_SORT(shopNr) < keeper.getCarryItems()) {
      sortKeeperObjs(keeper, shopNr);
    }

    /* Extract the object if it is identical to one produced */
    if (shopProducing(obj, shopNr)) {
      temp = obj.getRnum();
      extractObj(obj);
      return (game.objProto[temp]);
    }
    SHOP_SORT(shopNr, SHOP_SORT(shopNr) + 1);
    loop = keeper.getCarrying();
    objToChar(obj, keeper);
    keeper.setCarrying(loop);
    while (loop != null) {
      if (sameObj(obj, loop)) {
        obj.setNextContent(loop.getNextContent());
        loop.setNextContent(obj);
        return (obj);
      }
      loop = loop.getNextContent();
    }
    keeper.setCarrying(obj);
    return (obj);
  }

  public static void sortKeeperObjs(CharData keeper, int shopNr) {
    ObjData list = null;
    ObjData temp;

    while (SHOP_SORT(shopNr) < keeper.getCarryItems()) {
      temp = keeper.getCarrying();
      objFromChar(temp);
      temp.setNextContent(list);
      list = temp;
    }

    while (list != null) {
      temp = list;
      list = list.getNextContent();
      if (shopProducing(temp, shopNr)
          && getObjInListNum(temp.getRnum(), keeper.getCarrying()) == null) {
        objToChar(temp, keeper);
        SHOP_SORT(shopNr, SHOP_SORT(shopNr) + 1);
      } else {
        slideObj(temp, keeper, shopNr);
      }
    }
  }

  public static void shoppingSell(StrRef arg, CharData ch, CharData keeper, int shopNr) {
    String tempstr;
    String tempbuf;
    StringBuilder nameb = new StringBuilder();
    String name;
    ObjData obj;
    int sellnum;
    int sold = 0;
    int goldamt = 0;

    if (!isOk(keeper, ch, shopNr)) {
      return;
    }

    if ((sellnum = transactionAmt(arg)) < 0) {
      String buf;

      buf =
          sn(
              Printf.format("%s A negative amount?  Try buying something.", ch.getName()),
              MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    if (arg.get().isEmpty() || sellnum == 0) {
      String buf;

      buf = sn(Printf.format("%s What do you want to sell??", ch.getName()), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    oneArgument(arg.get(), nameb);
    name = nameb.toString();
    if ((obj = getSellingObj(ch, name, keeper, shopNr, true)) == null) {
      return;
    }

    if (keeper.getGold() + SHOP_BANK(shopNr) < sellPrice(obj, shopNr, keeper, ch)) {
      String buf;

      buf = sn(Printf.format(game.shopIndex[shopNr].missingCash1, ch.getName()), MAX_INPUT_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    while (obj != null
        && keeper.getGold() + SHOP_BANK(shopNr) >= sellPrice(obj, shopNr, keeper, ch)
        && sold < sellnum) {
      int charged = sellPrice(obj, shopNr, keeper, ch);

      goldamt += charged;
      keeper.setGold(keeper.getGold() - charged);

      sold++;
      objFromChar(obj);
      slideObj(obj, keeper, shopNr); /* Seems we don't use return value. */
      obj = getSellingObj(ch, name, keeper, shopNr, false);
    }

    if (sold < sellnum) {
      String buf;

      if (obj == null) {
        buf =
            sn(
                Printf.format("%s You only have %d of those.", ch.getName(), sold),
                MAX_INPUT_LENGTH);
      } else if (keeper.getGold() + SHOP_BANK(shopNr) < sellPrice(obj, shopNr, keeper, ch)) {
        buf =
            sn(
                Printf.format("%s I can only afford to buy %d of those.", ch.getName(), sold),
                MAX_INPUT_LENGTH);
      } else {
        buf =
            sn(
                Printf.format("%s Something really screwy made me buy %d.", ch.getName(), sold),
                MAX_INPUT_LENGTH);
      }

      ActComm.doTell(keeper, buf, cmdTell, 0);
    }
    ch.setGold(ch.getGold() + goldamt);

    tempstr = sn(timesMessage(null, name, sold), MAX_INPUT_LENGTH);
    tempbuf = sn(Printf.format("$n sells %s.", tempstr), MAX_INPUT_LENGTH);
    act(tempbuf, false, ch, obj, null, TO_ROOM);

    tempbuf =
        sn(
            Printf.format(game.shopIndex[shopNr].messageSell, ch.getName(), goldamt),
            MAX_INPUT_LENGTH);
    ActComm.doTell(keeper, tempbuf, cmdTell, 0);

    sendToChar(ch, "The shopkeeper now has %s.\r\n", tempstr);

    if (keeper.getGold() < MIN_OUTSIDE_BANK) {
      goldamt = MIN(MAX_OUTSIDE_BANK - keeper.getGold(), SHOP_BANK(shopNr));
      SHOP_BANK(shopNr, SHOP_BANK(shopNr) - goldamt);
      keeper.setGold(keeper.getGold() + goldamt);
    }
  }

  public static void shoppingValue(String arg, CharData ch, CharData keeper, int shopNr) {
    String buf;
    StringBuilder nameb = new StringBuilder();
    ObjData obj;

    if (!isOk(keeper, ch, shopNr)) {
      return;
    }

    if (arg.isEmpty()) {
      buf =
          sn(
              Printf.format("%s What do you want me to evaluate??", ch.getName()),
              MAX_STRING_LENGTH);
      ActComm.doTell(keeper, buf, cmdTell, 0);
      return;
    }
    oneArgument(arg, nameb);
    if ((obj = getSellingObj(ch, nameb.toString(), keeper, shopNr, true)) == null) {
      return;
    }

    buf =
        sn(
            Printf.format(
                "%s I'll give you %d gold coins for that!",
                ch.getName(), sellPrice(obj, shopNr, keeper, ch)),
            MAX_STRING_LENGTH);
    ActComm.doTell(keeper, buf, cmdTell, 0);
  }

  public static String listObject(
      ObjData obj, int cnt, int aindex, int shopNr, CharData keeper, CharData ch) {
    String result;
    String itemname;
    String quantity; /* "Unlimited" or "%d" */

    if (shopProducing(obj, shopNr)) {
      quantity = "Unlimited";
    } else {
      quantity = Printf.format("%d", cnt);
    }

    switch (obj.getType()) {
      case DRINKCON:
        if (obj.getVal(1) != 0) {
          itemname =
              sn(
                  Printf.format(
                      "%s of %s", obj.getShortDescription(), obj.getLiquid().displayName()),
                  128);
        } else {
          itemname = sn(obj.getShortDescription(), 128);
        }
        break;

      case WAND:
      case STAFF:
        itemname =
            sn(
                Printf.format(
                    "%s%s",
                    obj.getShortDescription(),
                    obj.getVal(2) < obj.getVal(1) ? " (partially used)" : ""),
                128);
        break;

      default:
        itemname = sn(obj.getShortDescription(), 128);
        break;
    }
    itemname = CAP(itemname);

    result =
        sn(
            Printf.format(
                " %2d)  %9s   %-48s %6d\r\n",
                aindex, quantity, itemname, buyPrice(obj, shopNr, keeper, ch)),
            256);
    return (result);
  }

  /* strncat(buf, s, size - len - 1) */
  private static void strncat(StringBuilder buf, String s, int n) {
    if (n < 0) {
      n = 0;
    }
    buf.append(s, 0, Math.min(n, s.length()));
  }

  public static void shoppingList(String arg, CharData ch, CharData keeper, int shopNr) {
    final int SIZEOF_BUF = MAX_STRING_LENGTH;
    StringBuilder buf = new StringBuilder();
    StringBuilder nameb = new StringBuilder();
    String name;
    ObjData obj;
    ObjData lastObj = null;
    int cnt = 0;
    int lindex = 0;
    boolean found = false;
    int len;
    /* cnt is the number of that particular object available */

    if (!isOk(keeper, ch, shopNr)) {
      return;
    }

    if (SHOP_SORT(shopNr) < keeper.getCarryItems()) {
      sortKeeperObjs(keeper, shopNr);
    }

    oneArgument(arg, nameb);
    name = nameb.toString();

    buf.append(
        " ##   Available   Item                                               Cost\r\n"
            + "-------------------------------------------------------------------------\r\n");
    len = buf.length();
    if (keeper.getCarrying() != null) {
      for (obj = keeper.getCarrying(); obj != null; obj = obj.getNextContent()) {
        if (ch.canSeeObj(obj) && obj.getCost() > 0) {
          if (lastObj == null) {
            lastObj = obj;
            cnt = 1;
          } else if (sameObj(lastObj, obj)) {
            cnt++;
          } else {
            lindex++;
            if (name.isEmpty() || isname(name, lastObj.getName()) != 0) {
              strncat(
                  buf,
                  listObject(lastObj, cnt, lindex, shopNr, keeper, ch),
                  SIZEOF_BUF - len - 1); /* strncat: OK */
              len = buf.length();
              if (len + 1 >= SIZEOF_BUF) {
                break;
              }
              found = true;
            }
            cnt = 1;
            lastObj = obj;
          }
        }
      }
    }
    lindex++;
    if (lastObj == null) /* we actually have nothing in our list for sale, period */ {
      sendToChar(ch, "Currently, there is nothing for sale.\r\n");
    } else if (!name.isEmpty() && !found) /* nothing the char was looking for was found */ {
      sendToChar(ch, "Presently, none of those are for sale.\r\n");
    } else {
      if (name.isEmpty() || isname(name, lastObj.getName()) != 0) /* show last obj */ {
        if (len < SIZEOF_BUF) {
          strncat(buf, listObject(lastObj, cnt, lindex, shopNr, keeper, ch), SIZEOF_BUF - len - 1);
        }
      } /* strncat: OK */
      Modify.pageString(ch.getDesc(), buf.toString(), true);
    }
  }

  public static boolean okShopRoom(int shopNr, int room) {
    int mindex;

    for (mindex = 0; SHOP_ROOM(shopNr, mindex) != NOWHERE; mindex++) {
      if (SHOP_ROOM(shopNr, mindex) == room) {
        return true;
      }
    }
    return false;
  }

  /* SPECIAL(shop_keeper) */
  public static final Special shopKeeper =
      (ch, me, cmd, argument) -> {
        CharData keeper = (CharData) me;
        int shopNr;

        for (shopNr = 0; shopNr <= game.topShop; shopNr++) {
          if (SHOP_KEEPER(shopNr) == keeper.getMobRnum()) {
            break;
          }
        }

        if (shopNr > game.topShop) {
          return false;
        }

        if (SHOP_FUNC(shopNr) != null) /* Check secondary function */ {
          if ((SHOP_FUNC(shopNr)).call(ch, me, cmd, argument)) {
            return true;
          }
        }

        if (keeper == ch) {
          if (cmd != null) {
            SHOP_SORT(shopNr, 0);
          } /* Safety in case "drop all" */
          return false;
        }
        if (!okShopRoom(shopNr, GET_ROOM_VNUM(ch.getInRoom()))) {
          return false;
        }

        if (!keeper.isAwake()) {
          return false;
        }

        if (Command.is(cmd, "steal")) {
          String argm;

          argm = sn(Printf.format("$N shouts '%s'", MSG_NO_STEAL_HERE), MAX_INPUT_LENGTH);
          act(argm, false, ch, null, keeper, TO_CHAR);

          ActSocial.doAction(keeper, ch.getName(), cmdSlap, 0);
          return true;
        }

        if (Command.is(cmd, "buy")) {
          shoppingBuy(box(argument), ch, keeper, shopNr);
          return true;
        } else if (Command.is(cmd, "sell")) {
          shoppingSell(box(argument), ch, keeper, shopNr);
          return true;
        } else if (Command.is(cmd, "value")) {
          shoppingValue(argument, ch, keeper, shopNr);
          return true;
        } else if (Command.is(cmd, "list")) {
          shoppingList(argument, ch, keeper, shopNr);
          return true;
        }
        return false;
      };

  public static boolean okDamageShopkeeper(CharData ch, CharData victim) {
    int sindex;

    if (!victim.isMob() || game.mobIndex[victim.getMobRnum()].getFunc() != shopKeeper) {
      return (true);
    }

    /* Prevent "invincible" shopkeepers if they're charmed. */
    if (victim.isAffectFlagged(AffectFlag.CHARM)) {
      return (true);
    }

    for (sindex = 0; sindex <= game.topShop; sindex++) {
      if (victim.getMobRnum() == SHOP_KEEPER(sindex) && !SHOP_KILL_CHARS(sindex)) {
        String buf;

        buf = sn(Printf.format("%s %s", ch.getName(), MSG_CANT_KILL_KEEPER), MAX_INPUT_LENGTH);
        ActComm.doTell(victim, buf, cmdTell, 0);

        ActSocial.doAction(victim, ch.getName(), cmdSlap, 0);
        return (false);
      }
    }

    return (true);
  }

  /* val == obj_vnum and obj_rnum (?) */
  public static int addToList(ShopBuyData[] list, int type, int[] len, int[] val) {
    if (val[0] != NOTHING) {
      if (len[0] < MAX_SHOP_OBJ) {
        if (type == LIST_PRODUCE) {
          val[0] = realObject(val[0]);
        }
        if (val[0] != NOTHING) {
          list[len[0]].type = val[0];
          list[len[0]++].keywords = null;
        } else {
          val[0] = NOTHING;
        }
        return 0;
      } else {
        return 1;
      }
    }
    return 0;
  }

  public static int endReadList(ShopBuyData[] list, int len, int error) {
    if (error != 0) {
      log("SYSERR: Raise MAX_SHOP_OBJ constant in shop.h to %d", len + error);
    }
    list[len].keywords = null;
    list[len++].type = NOTHING;
    return (len);
  }

  /* The "%d"/"%hd"/"%f" targets of read_line(); C passes a void * to the destination. */
  private static Scanf.Result readLine(CFile shopF, String string) {
    StringBuilder buf = new StringBuilder();
    Scanf.Result r = null;

    if (getLine(shopF, buf) == 0 || (r = Scanf.sscanf(buf.toString(), string)).count == 0) {
      log(
          "SYSERR: Error in shop #%d, near '%s' with '%s'",
          SHOP_NUM(game.topShop), buf.toString(), string);
      Utils.exit(1);
    }
    return r;
  }

  public static int readList(
      CFile shopF, ShopBuyData[] list, boolean newFormat, int max, int type) {
    int count;
    int len = 0;
    int error = 0;
    int[] temp = new int[1];
    int[] lenp = new int[1];

    if (newFormat) {
      for (; ; ) {
        temp[0] = readLine(shopF, "%d").i(0);
        if (temp[0] < 0) /* Always "-1" the string. */ {
          break;
        }
        lenp[0] = len;
        error += addToList(list, type, lenp, temp);
        len = lenp[0];
      }
    } else {
      for (count = 0; count < max; count++) {
        temp[0] = readLine(shopF, "%d").i(0);
        lenp[0] = len;
        error += addToList(list, type, lenp, temp);
        len = lenp[0];
      }
    }
    return (endReadList(list, len, error));
  }

  /* END_OF inefficient. */
  public static int readTypeList(CFile shopF, ShopBuyData[] list, boolean newFormat, int max) {
    int tindex;
    int len = 0;
    int error = 0;
    int[] num = new int[1];
    int[] lenp = new int[1];
    int ptr;
    StringBuilder buf;

    if (!newFormat) {
      return (readList(shopF, list, false, max, LIST_TRADE));
    }

    do {
      String line = shopF.fgets(MAX_STRING_LENGTH);
      if (line == null) /* C would reuse the stale buffer; treat EOF as the "-1" terminator */ {
        line = "-1\n";
      }
      buf = new StringBuilder(line);
      if ((ptr = buf.indexOf(";")) >= 0) {
        buf.setLength(ptr);
      } else if (buf.length() > 0) {
        buf.setLength(buf.length() - 1);
      } /* *(END_OF(buf) - 1) = '\0' */

      num[0] = NOTHING;

      if (!buf.toString().equals("-1")) /* strncmp(buf, "-1", 4) != 0 */ {
        for (tindex = 0; ItemType.NAMES[tindex].charAt(0) != '\n'; tindex++) {
          if (strnCmp(ItemType.NAMES[tindex], buf.toString(), ItemType.NAMES[tindex].length())
              == 0) {
            num[0] = tindex;
            buf.delete(0, ItemType.NAMES[tindex].length()); /* strcpy(buf, buf + strlen(...)) */
            break;
          }
        }
      }

      ptr = 0;
      if (num[0] == NOTHING) {
        Scanf.Result r = Scanf.sscanf(buf.toString(), "%d");
        if (r.count == 1) {
          num[0] = r.i(0);
        }
        while (ptr < buf.length() && !isdigit(at(buf, ptr))) {
          ptr++;
        }
        while (isdigit(at(buf, ptr))) {
          ptr++;
        }
      }
      while (isspace(at(buf, ptr))) {
        ptr++;
      }
      /* while (isspace(*(END_OF(ptr) - 1))) *(END_OF(ptr) - 1) = '\0'; */
      for (; ; ) {
        int e = ptr + Math.max(0, buf.length() - ptr) - 1;
        if (!isspace(at(buf, e))) {
          break;
        }
        if (e < buf.length()) {
          buf.setLength(e);
        } else {
          break;
        }
      }
      lenp[0] = len;
      error += addToList(list, LIST_TRADE, lenp, num);
      len = lenp[0];
      if (at(buf, ptr) != '\0' && len > 0) {
        list[len - 1].keywords = buf.substring(ptr);
      }
    } while (num[0] >= 0);
    return (endReadList(list, len, error));
  }

  public static String readShopMessage(int mnum, int shr, CFile shopF, String why) {
    int cht;
    int ss = 0;
    int ds = 0;
    int err = 0;
    String tbuf;

    if ((tbuf = freadString(shopF, why)) == null) {
      return (null);
    }

    for (cht = 0; cht < tbuf.length(); cht++) {
      if (tbuf.charAt(cht) != '%') {
        continue;
      }

      if (at(tbuf, cht + 1) == 's') {
        ss++;
      } else if (at(tbuf, cht + 1) == 'd' && (mnum == 5 || mnum == 6)) {
        if (ss == 0) {
          log("SYSERR: Shop #%d has %%d before %%s, message #%d.", shr, mnum);
          err++;
        }
        ds++;
      } else if (at(tbuf, cht + 1) != '%') {
        log(
            "SYSERR: Shop #%d has invalid format '%%%c' in message #%d.",
            shr, at(tbuf, cht + 1), mnum);
        err++;
      }
    }

    if (ss > 1 || ds > 1) {
      log(
          "SYSERR: Shop #%d has too many specifiers for message #%d. %%s=%d %%d=%d",
          shr, mnum, ss, ds);
      err++;
    }

    if (err != 0) {
      return (null);
    }
    return (tbuf);
  }

  public static void bootTheShops(CFile shopF, String filename, int recCount) {
    String buf;
    String buf2;
    int temp;
    int count;
    boolean newFormat = false;
    ShopBuyData[] list = new ShopBuyData[MAX_SHOP_OBJ + 1];
    boolean done = false;

    for (int k = 0; k < list.length; k++) {
      list[k] = new ShopBuyData();
    }

    buf2 = sn(Printf.format("beginning of shop file %s", filename), 256);

    while (!done) {
      buf = freadString(shopF, buf2);
      if (at(buf, 0) == '#') {
        /* New shop */
        temp = Scanf.sscanf(buf, "#%d\n").i(0);
        buf2 = sn(Printf.format("shop #%d in shop file %s", temp, filename), 256);
        game.topShop++;
        if (game.topShop == 0) {
          game.shopIndex = new ShopData[recCount];
          for (int k = 0; k < recCount; k++) {
            game.shopIndex[k] = new ShopData();
          }
        }
        game.shopIndex[game.topShop].vnum = temp;
        temp = readList(shopF, list, newFormat, MAX_PROD, LIST_PRODUCE);
        game.shopIndex[game.topShop].producing = new int[temp];
        for (count = 0; count < temp; count++) {
          game.shopIndex[game.topShop].producing[count] = BUY_TYPE(list[count]);
        }

        game.shopIndex[game.topShop].profitBuy = (float) readLine(shopF, "%f").f(0);
        game.shopIndex[game.topShop].profitSell = (float) readLine(shopF, "%f").f(0);

        temp = readTypeList(shopF, list, newFormat, MAX_TRADE);
        game.shopIndex[game.topShop].type = new ShopBuyData[temp];
        for (count = 0; count < temp; count++) {
          game.shopIndex[game.topShop].type[count] = new ShopBuyData();
          game.shopIndex[game.topShop].type[count].type = BUY_TYPE(list[count]);
          game.shopIndex[game.topShop].type[count].keywords = BUY_WORD(list[count]);
        }

        game.shopIndex[game.topShop].noSuchItem1 =
            readShopMessage(0, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].noSuchItem2 =
            readShopMessage(1, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].doNotBuy =
            readShopMessage(2, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].missingCash1 =
            readShopMessage(3, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].missingCash2 =
            readShopMessage(4, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].messageBuy =
            readShopMessage(5, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].messageSell =
            readShopMessage(6, SHOP_NUM(game.topShop), shopF, buf2);
        game.shopIndex[game.topShop].temper1 = readLine(shopF, "%d").i(0);
        game.shopIndex[game.topShop].bitvector =
            readLine(shopF, "%d").i(0)
                & 0xffffffffL; /* %d into a 64-bit bitvector_t fills the low half */
        game.shopIndex[game.topShop].keeper = (short) readLine(shopF, "%hd").i(0);

        game.shopIndex[game.topShop].keeper = realMobile(game.shopIndex[game.topShop].keeper);
        game.shopIndex[game.topShop].withWho = readLine(shopF, "%d").i(0);

        temp = readList(shopF, list, newFormat, 1, LIST_ROOM);
        game.shopIndex[game.topShop].inRoom = new int[temp];
        for (count = 0; count < temp; count++) {
          game.shopIndex[game.topShop].inRoom[count] = BUY_TYPE(list[count]);
        }

        game.shopIndex[game.topShop].open1 = readLine(shopF, "%d").i(0);
        game.shopIndex[game.topShop].close1 = readLine(shopF, "%d").i(0);
        game.shopIndex[game.topShop].open2 = readLine(shopF, "%d").i(0);
        game.shopIndex[game.topShop].close2 = readLine(shopF, "%d").i(0);

        game.shopIndex[game.topShop].bankAccount = 0;
        game.shopIndex[game.topShop].lastsort = 0;
        game.shopIndex[game.topShop].func = null;
      } else {
        if (at(buf, 0) == '$') /* EOF */ {
          done = true;
        } else if (buf.contains(VERSION3_TAG)) /* New format marker */ {
          newFormat = true;
        }
      }
    }
  }

  public static void assignTheShopkeepers() {
    int cindex;

    cmdSay = CommandRegistry.find("say");
    cmdTell = CommandRegistry.find("tell");
    cmdEmote = CommandRegistry.find("emote");
    cmdSlap = CommandRegistry.find("slap");
    cmdPuke = CommandRegistry.find("puke");

    for (cindex = 0; cindex <= game.topShop; cindex++) {
      if (SHOP_KEEPER(cindex) == NOBODY) {
        continue;
      }

      /* Having SHOP_FUNC() as 'shop_keeper' will cause infinite recursion. */
      if (game.mobIndex[SHOP_KEEPER(cindex)].getFunc() != null
          && game.mobIndex[SHOP_KEEPER(cindex)].getFunc() != shopKeeper) {
        game.shopIndex[cindex].func = game.mobIndex[SHOP_KEEPER(cindex)].getFunc();
      }

      game.mobIndex[SHOP_KEEPER(cindex)].setFunc(shopKeeper);
    }
  }

  public static String customerString(int shopNr, boolean detailed) {
    int sindex = 0;
    int flag = 1;
    int nlen;
    int len = 0;
    StringBuilder buf = new StringBuilder();

    while (tradeLetters[sindex].charAt(0) != '\n' && len + 1 < 256) {
      if (detailed) {
        if (!IS_SET(flag, SHOP_TRADE_WITH(shopNr))) {
          String piece = Printf.format(", %s", tradeLetters[sindex]);
          nlen = piece.length();

          if (len + nlen >= 256 || nlen < 0) {
            break;
          }

          buf.append(piece);
          len += nlen;
        }
      } else {
        buf.append(IS_SET(flag, SHOP_TRADE_WITH(shopNr)) ? '_' : tradeLetters[sindex].charAt(0));
        len++;

        if (len >= 256) {
          break;
        }
      }

      sindex++;
      flag <<= 1;
    }

    return (buf.toString());
  }

  /* END_OF inefficient */
  public static void listAllShops(CharData ch) {
    final String listAllShopsHeader =
        " ##   Virtual   Where    Keeper    Buy   Sell   Customers\r\n"
            + "---------------------------------------------------------\r\n";
    int shopNr;
    int headerlen = listAllShopsHeader.length();
    int len = 0;
    StringBuilder buf = new StringBuilder();
    String buf1;

    for (shopNr = 0; shopNr <= game.topShop && len < MAX_STRING_LENGTH; shopNr++) {
      /* New page in page_string() mechanism, print the header again. */
      if ((shopNr % (Comm.PAGE_LENGTH - 2)) == 0) {
        /*
         * If we don't have enough room for the header, or all we have room left
         * for is the header, then don't add it and just quit now.
         */
        if (len + headerlen + 1 >= MAX_STRING_LENGTH) {
          break;
        }
        buf.append(listAllShopsHeader);
        len += headerlen;
      }

      if (SHOP_KEEPER(shopNr) == NOBODY) {
        buf1 = "<NONE>";
      } else {
        buf1 = Printf.format("%6d", game.mobIndex[SHOP_KEEPER(shopNr)].getVnum());
      }

      String line =
          sn(
              Printf.format(
                  "%3d   %6d   %6d    %s   %3.2f   %3.2f    %s\r\n",
                  shopNr + 1,
                  SHOP_NUM(shopNr),
                  SHOP_ROOM(shopNr, 0),
                  buf1,
                  (double) SHOP_SELLPROFIT(shopNr),
                  (double) SHOP_BUYPROFIT(shopNr),
                  customerString(shopNr, false)),
              MAX_STRING_LENGTH - len);
      buf.append(line);
      len +=
          Printf.format(
                  "%3d   %6d   %6d    %s   %3.2f   %3.2f    %s\r\n",
                  shopNr + 1,
                  SHOP_NUM(shopNr),
                  SHOP_ROOM(shopNr, 0),
                  buf1,
                  (double) SHOP_SELLPROFIT(shopNr),
                  (double) SHOP_BUYPROFIT(shopNr),
                  customerString(shopNr, false))
              .length(); /* snprintf returns the untruncated length */
    }

    Modify.pageString(ch.getDesc(), buf.toString(), true);
  }

  public static void listDetailedShop(CharData ch, int shopNr) {
    CharData k;
    int sindex;
    int column;
    String ptrsave;

    sendToChar(ch, "Vnum:       [%5d], Rnum: [%5d]\r\n", SHOP_NUM(shopNr), shopNr + 1);

    sendToChar(ch, "Rooms:      ");
    column = 12; /* ^^^ strlen ^^^ */
    for (sindex = 0; SHOP_ROOM(shopNr, sindex) != NOWHERE; sindex++) {
      String buf1;
      int linelen;
      int temp;

      if (sindex != 0) {
        sendToChar(ch, ", ");
        column += 2;
      }

      if ((temp = realRoom(SHOP_ROOM(shopNr, sindex))) != NOWHERE) {
        buf1 = Printf.format("%s (#%d)", game.world[temp].getName(), GET_ROOM_VNUM(temp));
      } else {
        buf1 = Printf.format("<UNKNOWN> (#%d)", SHOP_ROOM(shopNr, sindex));
      }
      linelen = buf1.length();
      buf1 = sn(buf1, 128);

      /* Implementing word-wrapping: assumes screen-size == 80 */
      if (linelen + column >= 78 && column >= 20) {
        sendToChar(ch, "\r\n            ");
        /* 12 is to line up with "Rooms:" printed first, and spaces above. */
        column = 12;
      }

      if (sendToChar(ch, "%s", buf1) == 0) {
        return;
      }
      column += linelen;
    }
    if (sindex == 0) {
      sendToChar(ch, "Rooms:      None!");
    }

    sendToChar(ch, "\r\nShopkeeper: ");
    if (SHOP_KEEPER(shopNr) != NOBODY) {
      sendToChar(
          ch,
          "%s (#%d), Special Function: %s\r\n",
          (game.mobProto[SHOP_KEEPER(shopNr)]).getName(),
          game.mobIndex[SHOP_KEEPER(shopNr)].getVnum(),
          YESNO(SHOP_FUNC(shopNr) != null));

      if ((k = getCharNum(SHOP_KEEPER(shopNr))) != null) {
        sendToChar(
            ch,
            "Coins:      [%9d], Bank: [%9d] (Total: %d)\r\n",
            k.getGold(),
            SHOP_BANK(shopNr),
            k.getGold() + SHOP_BANK(shopNr));
      }
    } else {
      sendToChar(ch, "<NONE>\r\n");
    }

    sendToChar(
        ch,
        "Customers:  %s\r\n",
        (ptrsave = customerString(shopNr, true)) != null ? ptrsave : "None");

    sendToChar(ch, "Produces:   ");
    column = 12; /* ^^^ strlen ^^^ */
    for (sindex = 0; SHOP_PRODUCT(shopNr, sindex) != NOTHING; sindex++) {
      String buf1;
      int linelen;

      if (sindex != 0) {
        sendToChar(ch, ", ");
        column += 2;
      }
      buf1 =
          Printf.format(
              "%s (#%d)",
              game.objProto[SHOP_PRODUCT(shopNr, sindex)].getShortDescription(),
              game.objIndex[SHOP_PRODUCT(shopNr, sindex)].getVnum());
      linelen = buf1.length();
      buf1 = sn(buf1, 128);

      /* Implementing word-wrapping: assumes screen-size == 80 */
      if (linelen + column >= 78 && column >= 20) {
        sendToChar(ch, "\r\n            ");
        /* 12 is to line up with "Produces:" printed first, and spaces above. */
        column = 12;
      }

      if (sendToChar(ch, "%s", buf1) == 0) {
        return;
      }
      column += linelen;
    }
    if (sindex == 0) {
      sendToChar(ch, "Produces:   Nothing!");
    }

    sendToChar(ch, "\r\nBuys:       ");
    column = 12; /* ^^^ strlen ^^^ */
    for (sindex = 0; SHOP_BUYTYPE(shopNr, sindex) != NOTHING; sindex++) {
      String buf1;
      int linelen;

      if (sindex != 0) {
        sendToChar(ch, ", ");
        column += 2;
      }

      buf1 =
          Printf.format(
              "%s (#%d) [%s]",
              ItemType.NAMES[SHOP_BUYTYPE(shopNr, sindex)],
              SHOP_BUYTYPE(shopNr, sindex),
              SHOP_BUYWORD(shopNr, sindex) != null ? SHOP_BUYWORD(shopNr, sindex) : "all");
      linelen = buf1.length();
      buf1 = sn(buf1, 128);

      /* Implementing word-wrapping: assumes screen-size == 80 */
      if (linelen + column >= 78 && column >= 20) {
        sendToChar(ch, "\r\n            ");
        /* 12 is to line up with "Buys:" printed first, and spaces above. */
        column = 12;
      }

      if (sendToChar(ch, "%s", buf1) == 0) {
        return;
      }
      column += linelen;
    }
    if (sindex == 0) {
      sendToChar(ch, "Buys:       Nothing!");
    }

    sendToChar(
        ch,
        "\r\nBuy at:     [%4.2f], Sell at: [%4.2f], Open: [%d-%d, %d-%d]\r\n",
        (double) SHOP_SELLPROFIT(shopNr),
        (double) SHOP_BUYPROFIT(shopNr),
        SHOP_OPEN1(shopNr),
        SHOP_CLOSE1(shopNr),
        SHOP_OPEN2(shopNr),
        SHOP_CLOSE2(shopNr));

    /* Need a local buffer. */
    {
      StringBuilder buf1 = new StringBuilder();
      sprintbit(SHOP_BITVECTOR(shopNr), shopBits, buf1, 128);
      sendToChar(ch, "Bits:       %s\r\n", buf1.toString());
    }
  }

  public static void showShops(CharData ch, String arg) {
    int shopNr;

    if (arg.isEmpty()) {
      listAllShops(ch);
    } else {
      if (strCmp(arg, ".") == 0) {
        for (shopNr = 0; shopNr <= game.topShop; shopNr++) {
          if (okShopRoom(shopNr, GET_ROOM_VNUM(ch.getInRoom()))) {
            break;
          }
        }

        if (shopNr > game.topShop) {
          sendToChar(ch, "This isn't a shop!\r\n");
          return;
        }
      } else if (isNumber(arg)) {
        shopNr = atoi(arg) - 1;
      } else {
        shopNr = -1;
      }

      if (shopNr < 0 || shopNr > game.topShop) {
        sendToChar(ch, "Illegal shop number.\r\n");
        return;
      }
      listDetailedShop(ch, shopNr);
    }
  }

  public static void destroyShops() {
    if (game.shopIndex == null) {
      return;
    }

    /* the strings, lists and the table itself are garbage collected */
    game.shopIndex = null;
    game.topShop = -1;
  }
}
