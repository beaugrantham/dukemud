// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): fight.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: fight.c                                       Part of CircleMUD *
// *  Usage: Combat system                                                   *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Constants.dexApp;
import static com.dukemud.Constants.strApp;
import static com.dukemud.Game.game;
import static com.dukemud.Handler.affectFromChar;
import static com.dukemud.Handler.affectRemove;
import static com.dukemud.Handler.affectedBySpell;
import static com.dukemud.Handler.charFromRoom;
import static com.dukemud.Handler.charToRoom;
import static com.dukemud.Handler.createMoney;
import static com.dukemud.Handler.extractChar;
import static com.dukemud.Handler.objToObj;
import static com.dukemud.Handler.objToRoom;
import static com.dukemud.Handler.objectListNewOwner;
import static com.dukemud.Handler.unequipChar;
import static com.dukemud.Screen.CCNRM;
import static com.dukemud.Screen.CCRED;
import static com.dukemud.Screen.CCYEL;
import static com.dukemud.Screen.cCMP;
import static com.dukemud.Screen.cSPR;
import static com.dukemud.Spells.SKILL_BACKSTAB;
import static com.dukemud.Spells.SPELL_INVISIBLE;
import static com.dukemud.Spells.SPELL_SLEEP;
import static com.dukemud.Spells.TYPE_HIT;
import static com.dukemud.Spells.TYPE_SUFFERING;
import static com.dukemud.Spells.TYPE_UNDEFINED;
import static com.dukemud.Structs.LVL_IMMORT;
import static com.dukemud.Structs.MAX_MESSAGES;
import static com.dukemud.Structs.NOTHING;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;
import static com.dukemud.Structs.PULSE_VIOLENCE;
import static com.dukemud.Utils.BRF;
import static com.dukemud.Utils.GET_ROOM_VNUM;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.MIN;
import static com.dukemud.Utils.coreDump;
import static com.dukemud.Utils.dice;
import static com.dukemud.Utils.exit;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.randNumber;
import static com.dukemud.Utils.stopFollower;

import com.dukemud.Spells.AttackHitType;
import com.dukemud.act.ActOffensive;
import com.dukemud.act.ActSocial;
import com.dukemud.model.CharData;
import com.dukemud.model.FollowType;
import com.dukemud.model.MessageList;
import com.dukemud.model.MessageType;
import com.dukemud.model.MsgType;
import com.dukemud.model.ObjData;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.Direction;
import com.dukemud.type.Flags;
import com.dukemud.type.ItemType;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.WearPosition;

/** Port of fight.c: combat system. */
public final class Fight {
  private Fight() {}

  /* Structures */

  /* Weapon attack texts */
  public static final AttackHitType[] attackHitText = {
    new AttackHitType("hit", "hits"), /* 0 */
    new AttackHitType("sting", "stings"),
    new AttackHitType("whip", "whips"),
    new AttackHitType("slash", "slashes"),
    new AttackHitType("bite", "bites"),
    new AttackHitType("bludgeon", "bludgeons"), /* 5 */
    new AttackHitType("crush", "crushes"),
    new AttackHitType("pound", "pounds"),
    new AttackHitType("claw", "claws"),
    new AttackHitType("maul", "mauls"),
    new AttackHitType("thrash", "thrashes"), /* 10 */
    new AttackHitType("pierce", "pierces"),
    new AttackHitType("blast", "blasts"),
    new AttackHitType("punch", "punches"),
    new AttackHitType("stab", "stabs")
  };

  private static boolean IS_WEAPON(int type) {
    return ((type) >= TYPE_HIT) && ((type) < TYPE_SUFFERING);
  }

  /* The Fight related routines */

  public static void appear(CharData ch) {
    if (affectedBySpell(ch, SPELL_INVISIBLE)) {
      affectFromChar(ch, SPELL_INVISIBLE);
    }

    ch.removeAffectFlag(AffectFlag.INVISIBLE, AffectFlag.HIDE);

    if (ch.getLevel() < LVL_IMMORT) {
      Comm.act("$n slowly fades into existence.", false, ch, null, null, Comm.TO_ROOM);
    } else {
      Comm.act(
          "You feel a strange presence as $n appears, seemingly from nowhere.",
          false,
          ch,
          null,
          null,
          Comm.TO_ROOM);
    }
  }

  public static int computeArmorClass(CharData ch) {
    int armorclass = ch.getAc();

    if (ch.isAwake()) {
      armorclass += dexApp[ch.getDex()].defensive * 10;
    }

    return MAX(-100, armorclass); /* -100 is lowest */
  }

  public static void freeMessagesType(MsgType msg) {
    /* Garbage collected. */
    msg.setAttackerMsg(null);
    msg.setVictimMsg(null);
    msg.setRoomMsg(null);
  }

  public static void freeMessages() {
    int i;

    for (i = 0; i < MAX_MESSAGES; i++) {
      while (game.fightMessages[i] != null && game.fightMessages[i].getMsg() != null) {
        MessageType former = game.fightMessages[i].getMsg();

        freeMessagesType(former.getDieMsg());
        freeMessagesType(former.getMissMsg());
        freeMessagesType(former.getHitMsg());
        freeMessagesType(former.getGodMsg());

        game.fightMessages[i].setMsg(game.fightMessages[i].getMsg().getNext());
      }
    }
  }

  public static void loadMessages() {
    CFile fl;
    int i;
    int type;
    MessageType messages;
    String chk;

    if ((fl = CFile.fopen(Db.MESS_FILE, "r")) == null) {
      log(
          "SYSERR: Error reading combat message file %s: %s",
          Db.MESS_FILE, "No such file or directory");
      exit(1);
    }

    for (i = 0; i < MAX_MESSAGES; i++) {
      game.fightMessages[i] = new MessageList();
      game.fightMessages[i].setAType(0);
      game.fightMessages[i].setNumberOfAttacks(0);
      game.fightMessages[i].setMsg(null);
    }

    /* fgets leaves chk unchanged at EOF; model that by keeping the previous value */
    chk = fgetsKeep(fl, "");
    while (!fl.feof() && (chk.charAt(0) == '\n' || chk.charAt(0) == '*')) {
      chk = fgetsKeep(fl, chk);
    }

    while (chk.length() > 0 && chk.charAt(0) == 'M') {
      chk = fgetsKeep(fl, chk);
      type = Scanf.sscanf(chk, " %d\n").i(0);
      for (i = 0;
          (i < MAX_MESSAGES)
              && (game.fightMessages[i].getAType() != type)
              && (game.fightMessages[i].getAType() != 0);
          i++) {}
      if (i >= MAX_MESSAGES) {
        log("SYSERR: Too many combat messages.  Increase MAX_MESSAGES and recompile.");
        exit(1);
      }
      messages = new MessageType();
      game.fightMessages[i].setNumberOfAttacks(game.fightMessages[i].getNumberOfAttacks() + 1);
      game.fightMessages[i].setAType(type);
      messages.setNext(game.fightMessages[i].getMsg());
      game.fightMessages[i].setMsg(messages);

      messages.getDieMsg().setAttackerMsg(ActSocial.freadAction(fl, i));
      messages.getDieMsg().setVictimMsg(ActSocial.freadAction(fl, i));
      messages.getDieMsg().setRoomMsg(ActSocial.freadAction(fl, i));
      messages.getMissMsg().setAttackerMsg(ActSocial.freadAction(fl, i));
      messages.getMissMsg().setVictimMsg(ActSocial.freadAction(fl, i));
      messages.getMissMsg().setRoomMsg(ActSocial.freadAction(fl, i));
      messages.getHitMsg().setAttackerMsg(ActSocial.freadAction(fl, i));
      messages.getHitMsg().setVictimMsg(ActSocial.freadAction(fl, i));
      messages.getHitMsg().setRoomMsg(ActSocial.freadAction(fl, i));
      messages.getGodMsg().setAttackerMsg(ActSocial.freadAction(fl, i));
      messages.getGodMsg().setVictimMsg(ActSocial.freadAction(fl, i));
      messages.getGodMsg().setRoomMsg(ActSocial.freadAction(fl, i));
      chk = fgetsKeep(fl, chk);
      while (!fl.feof() && (chk.charAt(0) == '\n' || chk.charAt(0) == '*')) {
        chk = fgetsKeep(fl, chk);
      }
    }

    fl.fclose();
  }

  /** fgets(chk, 128, fl): at EOF with nothing read the buffer keeps its old contents. */
  private static String fgetsKeep(CFile fl, String old) {
    String s = fl.fgets(128);
    return s != null ? s : old;
  }

  public static void updatePos(CharData victim) {
    if ((victim.getHit() > 0) && (victim.getPos().isAbove(Position.STUNNED))) {
      return;
    } else if (victim.getHit() > 0) {
      victim.setPos(Position.STANDING);
    } else if (victim.getHit() <= -11) {
      victim.setPos(Position.DEAD);
    } else if (victim.getHit() <= -6) {
      victim.setPos(Position.MORTALLYW);
    } else if (victim.getHit() <= -3) {
      victim.setPos(Position.INCAP);
    } else {
      victim.setPos(Position.STUNNED);
    }
  }

  public static void checkKiller(CharData ch, CharData vict) {
    if (vict.isPlayerFlagged(PlayerFlag.KILLER) || vict.isPlayerFlagged(PlayerFlag.THIEF)) {
      return;
    }
    if (ch.isPlayerFlagged(PlayerFlag.KILLER) || ch.isNpc() || vict.isNpc() || ch == vict) {
      return;
    }

    ch.setPlayerFlag(PlayerFlag.KILLER);
    Comm.sendToChar(ch, "If you want to be a PLAYER KILLER, so be it...\r\n");
    mudlog(
        BRF,
        LVL_IMMORT,
        true,
        "PC Killer bit set on %s for initiating attack on %s at %s.",
        ch.getName(),
        vict.getName(),
        game.world[vict.getInRoom()].getName());
  }

  /* start one char fighting another (yes, it is horrible, I know... )  */
  public static void setFighting(CharData ch, CharData vict) {
    if (ch == vict) {
      return;
    }

    if (ch.getFighting() != null) {
      coreDump();
      return;
    }

    ch.setNextFighting(game.combatList);
    game.combatList = ch;

    if (ch.isAffectFlagged(AffectFlag.SLEEP)) {
      affectFromChar(ch, SPELL_SLEEP);
    }

    ch.setFighting(vict);
    ch.setPos(Position.FIGHTING);

    if (!Config.pkAllowed) {
      checkKiller(ch, vict);
    }
  }

  /* remove a char from the list of fighting chars */
  public static void stopFighting(CharData ch) {
    CharData temp;

    if (ch == game.nextCombatList) {
      game.nextCombatList = ch.getNextFighting();
    }

    /* REMOVE_FROM_LIST(ch, combat_list, next_fighting) */
    if (ch == game.combatList) {
      game.combatList = game.combatList.getNextFighting();
    } else {
      temp = game.combatList;
      while (temp != null && temp.getNextFighting() != ch) {
        temp = temp.getNextFighting();
      }
      if (temp != null) {
        temp.setNextFighting(ch.getNextFighting());
      }
    }
    ch.setNextFighting(null);
    ch.setFighting(null);
    ch.setPos(Position.STANDING);
    updatePos(ch);
  }

  public static void makeCorpse(CharData ch) {
    String buf2;
    ObjData corpse;
    ObjData o;
    ObjData money;
    int i;

    corpse = Db.createObj();

    corpse.setRnum(NOTHING);
    corpse.setInRoom(NOWHERE);
    corpse.setName("corpse");

    buf2 = Printf.format("The corpse of %s is lying here.", ch.getName());
    corpse.setDescription(buf2);

    buf2 = Printf.format("the corpse of %s", ch.getName());
    corpse.setShortDescription(buf2);

    corpse.setType(ItemType.CONTAINER);
    corpse.wearFlags(Flags.of(ObjWearFlag.TAKE));
    corpse.extraFlags(Flags.of(ObjExtraFlag.NODONATE));
    corpse.setVal(0, 0); /* You can't store stuff in a corpse */
    corpse.setVal(3, 1); /* corpse identifier */
    corpse.setWeight(ch.getWeight() + ch.getCarryWeight());
    corpse.setRent(100000);
    if (ch.isNpc()) {
      corpse.setTimer(Config.maxNpcCorpseTime);
    } else {
      corpse.setTimer(Config.maxPcCorpseTime);
    }

    /* transfer character's inventory to the corpse */
    corpse.setContains(ch.getCarrying());
    for (o = corpse.getContains(); o != null; o = o.getNextContent()) {
      o.setInObj(corpse);
    }
    objectListNewOwner(corpse, null);

    /* transfer character's equipment to the corpse */
    for (i = 0; i < NUM_WEARS; i++) {
      if (ch.getEq(i) != null) {
        objToObj(unequipChar(ch, WearPosition.fromValue(i)), corpse);
      }
    }

    /* transfer gold */
    if (ch.getGold() > 0) {
      /*
       * following 'if' clause added to fix gold duplication loophole
       * The above line apparently refers to the old "partially log in,
       * kill the game character, then finish login sequence" duping
       * bug. The duplication has been fixed (knock on wood) but the
       * test below shall live on, for a while. -gg 3/3/2002
       */
      if (ch.isNpc() || ch.getDesc() != null) {
        money = createMoney(ch.getGold());
        objToObj(money, corpse);
      }
      ch.setGold(0);
    }
    ch.setCarrying(null);
    ch.setCarryItems(0);
    ch.setCarryWeight(0);

    objToRoom(corpse, ch.getInRoom());
  }

  /* When ch kills victim */
  public static void changeAlignment(CharData ch, CharData victim) {
    /*
     * new alignment change algorithm: if you kill a monster with alignment A,
     * you move 1/16th of the way to having alignment -A.  Simple and fast.
     */
    ch.setAlignment(ch.getAlignment() + (-victim.getAlignment() - ch.getAlignment()) / 16);
  }

  public static void deathCry(CharData ch) {
    Comm.act("Your blood freezes as you hear $n's death cry.", false, ch, null, null, Comm.TO_ROOM);

    for (Direction door : Direction.values()) {
      if (ch.canGo(door)) {
        Comm.sendToRoom(
            game.world[ch.getInRoom()].exit(door).getToRoom(),
            "Your blood freezes as you hear someone's death cry.\r\n");
      }
    }
  }

  public static void rawKill(CharData ch) {
    if (ch.getFighting() != null) {
      stopFighting(ch);
    }

    while (ch.getAffected() != null) {
      affectRemove(ch, ch.getAffected());
    }

    deathCry(ch);

    makeCorpse(ch);
    extractChar(ch);
  }

  public static void die(CharData ch) {
    Limits.gainExp(ch, -(ch.getExp() / 2));
    if (!ch.isNpc()) {
      ch.removePlayerFlag(PlayerFlag.KILLER, PlayerFlag.THIEF);
    }
    rawKill(ch);
  }

  public static void performGroupGain(CharData ch, int base, CharData victim) {
    int share;

    share = MIN(Config.maxExpGain, MAX(1, base));

    if (share > 1) {
      Comm.sendToChar(ch, "You receive your share of experience -- %d points.\r\n", share);
    } else {
      Comm.sendToChar(ch, "You receive your share of experience -- one measly little point!\r\n");
    }

    Limits.gainExp(ch, share);
    changeAlignment(ch, victim);
  }

  public static void groupGain(CharData ch, CharData victim) {
    int totMembers;
    int base;
    int totGain;
    CharData k;
    FollowType f;

    if ((k = ch.getMaster()) == null) {
      k = ch;
    }

    if (k.isAffectFlagged(AffectFlag.GROUP) && (k.getInRoom() == ch.getInRoom())) {
      totMembers = 1;
    } else {
      totMembers = 0;
    }

    for (f = k.getFollowers(); f != null; f = f.getNext()) {
      if (f.getFollower().isAffectFlagged(AffectFlag.GROUP)
          && f.getFollower().getInRoom() == ch.getInRoom()) {
        totMembers++;
      }
    }

    /* round up to the next highest tot_members */
    totGain = (victim.getExp() / 3) + totMembers - 1;

    /* prevent illegal xp creation when killing players */
    if (!victim.isNpc()) {
      totGain = MIN(Config.maxExpLoss * 2 / 3, totGain);
    }

    if (totMembers >= 1) {
      base = MAX(1, totGain / totMembers);
    } else {
      base = 0;
    }

    if (k.isAffectFlagged(AffectFlag.GROUP) && k.getInRoom() == ch.getInRoom()) {
      performGroupGain(k, base, victim);
    }

    for (f = k.getFollowers(); f != null; f = f.getNext()) {
      if (f.getFollower().isAffectFlagged(AffectFlag.GROUP)
          && f.getFollower().getInRoom() == ch.getInRoom()) {
        performGroupGain(f.getFollower(), base, victim);
      }
    }
  }

  public static void soloGain(CharData ch, CharData victim) {
    int exp;

    exp = MIN(Config.maxExpGain, victim.getExp() / 3);

    /* Calculate level-difference bonus */
    if (ch.isNpc()) {
      exp += MAX(0, (exp * MIN(4, (victim.getLevel() - ch.getLevel()))) / 8);
    } else {
      exp += MAX(0, (exp * MIN(8, (victim.getLevel() - ch.getLevel()))) / 8);
    }

    exp = MAX(exp, 1);

    if (exp > 1) {
      Comm.sendToChar(ch, "You receive %d experience points.\r\n", exp);
    } else {
      Comm.sendToChar(ch, "You receive one lousy experience point.\r\n");
    }

    Limits.gainExp(ch, exp);
    changeAlignment(ch, victim);
  }

  public static String replaceString(String str, String weaponSingular, String weaponPlural) {
    StringBuilder buf = new StringBuilder();

    for (int i = 0; i < str.length(); i++) {
      char c = str.charAt(i);
      if (c == '#') {
        char n = ++i < str.length() ? str.charAt(i) : '\0';
        switch (n) {
          case 'W':
            buf.append(weaponPlural);
            break;
          case 'w':
            buf.append(weaponSingular);
            break;
          default:
            buf.append('#');
            break;
        }
        if (n == '\0') {
          break;
        }
      } else {
        buf.append(c);
      }
    } /* For */

    return buf.toString();
  }

  private static final String[][] damWeapons = {
    /* use #w for singular (i.e. "slash") and #W for plural (i.e. "slashes") */
    {
      "$n tries to #w $N, but misses.", /* 0: 0     */
      "You try to #w $N, but miss.",
      "$n tries to #w you, but misses."
    },
    {
      "$n tickles $N as $e #W $M.", /* 1: 1..2  */
      "You tickle $N as you #w $M.",
      "$n tickles you as $e #W you."
    },
    {"$n barely #W $N.", /* 2: 3..4  */ "You barely #w $N.", "$n barely #W you."},
    {"$n #W $N.", /* 3: 5..6  */ "You #w $N.", "$n #W you."},
    {"$n #W $N hard.", /* 4: 7..10  */ "You #w $N hard.", "$n #W you hard."},
    {"$n #W $N very hard.", /* 5: 11..14  */ "You #w $N very hard.", "$n #W you very hard."},
    {
      "$n #W $N extremely hard.", /* 6: 15..19  */
      "You #w $N extremely hard.",
      "$n #W you extremely hard."
    },
    {
      "$n massacres $N to small fragments with $s #w.", /* 7: 19..23 */
      "You massacre $N to small fragments with your #w.",
      "$n massacres you to small fragments with $s #w."
    },
    {
      "$n OBLITERATES $N with $s deadly #w!!", /* 8: > 23   */
      "You OBLITERATE $N with your deadly #w!!",
      "$n OBLITERATES you with $s deadly #w!!"
    }
  };

  /* message for doing damage with a weapon */
  public static void damMessage(int dam, CharData ch, CharData victim, int wType) {
    String buf;
    int msgnum;

    wType -= TYPE_HIT; /* Change to base of table with text */

    if (dam == 0) {
      msgnum = 0;
    } else if (dam <= 2) {
      msgnum = 1;
    } else if (dam <= 4) {
      msgnum = 2;
    } else if (dam <= 6) {
      msgnum = 3;
    } else if (dam <= 10) {
      msgnum = 4;
    } else if (dam <= 14) {
      msgnum = 5;
    } else if (dam <= 19) {
      msgnum = 6;
    } else if (dam <= 23) {
      msgnum = 7;
    } else {
      msgnum = 8;
    }

    /* damage message to onlookers */
    buf =
        replaceString(
            damWeapons[msgnum][0], attackHitText[wType].singular, attackHitText[wType].plural);
    Comm.act(buf, false, ch, null, victim, Comm.TO_NOTVICT);

    /* damage message to damager */
    Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
    buf =
        replaceString(
            damWeapons[msgnum][1], attackHitText[wType].singular, attackHitText[wType].plural);
    Comm.act(buf, false, ch, null, victim, Comm.TO_CHAR);
    Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));

    /* damage message to damagee */
    Comm.sendToChar(victim, "%s", CCRED(victim, cCMP));
    buf =
        replaceString(
            damWeapons[msgnum][2], attackHitText[wType].singular, attackHitText[wType].plural);
    Comm.act(buf, false, ch, null, victim, Comm.TO_VICT | Comm.TO_SLEEP);
    Comm.sendToChar(victim, "%s", CCNRM(victim, cCMP));
  }

  /*
   *  message for doing damage with a spell or skill
   *  C3.0: Also used for weapon damage on miss and death blows
   */
  public static boolean skillMessage(int dam, CharData ch, CharData vict, int attacktype) {
    int i;
    int j;
    int nr;
    MessageType msg;

    ObjData weap = ch.getEq(WearPosition.WIELD);

    for (i = 0; i < MAX_MESSAGES; i++) {
      if (game.fightMessages[i] != null && game.fightMessages[i].getAType() == attacktype) {
        nr = dice(1, game.fightMessages[i].getNumberOfAttacks());
        for (j = 1, msg = game.fightMessages[i].getMsg(); (j < nr) && msg != null; j++) {
          msg = msg.getNext();
        }

        if (!vict.isNpc() && (vict.getLevel() >= LVL_IMMORT)) {
          Comm.act(msg.getGodMsg().getAttackerMsg(), false, ch, weap, vict, Comm.TO_CHAR);
          Comm.act(msg.getGodMsg().getVictimMsg(), false, ch, weap, vict, Comm.TO_VICT);
          Comm.act(msg.getGodMsg().getRoomMsg(), false, ch, weap, vict, Comm.TO_NOTVICT);
        } else if (dam != 0) {
          /*
           * Don't send redundant color codes for TYPE_SUFFERING & other types
           * of damage without attacker_msg.
           */
          if (vict.getPos() == Position.DEAD) {
            if (msg.getDieMsg().getAttackerMsg() != null) {
              Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
              Comm.act(msg.getDieMsg().getAttackerMsg(), false, ch, weap, vict, Comm.TO_CHAR);
              Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
            }

            Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
            Comm.act(
                msg.getDieMsg().getVictimMsg(),
                false,
                ch,
                weap,
                vict,
                Comm.TO_VICT | Comm.TO_SLEEP);
            Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

            Comm.act(msg.getDieMsg().getRoomMsg(), false, ch, weap, vict, Comm.TO_NOTVICT);
          } else {
            if (msg.getHitMsg().getAttackerMsg() != null) {
              Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
              Comm.act(msg.getHitMsg().getAttackerMsg(), false, ch, weap, vict, Comm.TO_CHAR);
              Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
            }

            Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
            Comm.act(
                msg.getHitMsg().getVictimMsg(),
                false,
                ch,
                weap,
                vict,
                Comm.TO_VICT | Comm.TO_SLEEP);
            Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

            Comm.act(msg.getHitMsg().getRoomMsg(), false, ch, weap, vict, Comm.TO_NOTVICT);
          }
        } else if (ch != vict) {
          /* Dam == 0 */
          if (msg.getMissMsg().getAttackerMsg() != null) {
            Comm.sendToChar(ch, "%s", CCYEL(ch, cCMP));
            Comm.act(msg.getMissMsg().getAttackerMsg(), false, ch, weap, vict, Comm.TO_CHAR);
            Comm.sendToChar(ch, "%s", CCNRM(ch, cCMP));
          }

          Comm.sendToChar(vict, "%s", CCRED(vict, cCMP));
          Comm.act(
              msg.getMissMsg().getVictimMsg(), false, ch, weap, vict, Comm.TO_VICT | Comm.TO_SLEEP);
          Comm.sendToChar(vict, "%s", CCNRM(vict, cCMP));

          Comm.act(msg.getMissMsg().getRoomMsg(), false, ch, weap, vict, Comm.TO_NOTVICT);
        }
        return true;
      }
    }
    return false;
  }

  /*
   * Alert: As of bpl14, this function returns the following codes:
   * < 0 Victim died.
   * = 0 No damage.
   * > 0 How much damage done.
   */
  public static int damage(CharData ch, CharData victim, int dam, int attacktype) {
    if (victim.getPos().isAtMost(Position.DEAD)) {
      /* This is "normal"-ish now with delayed extraction. -gg 3/15/2001 */
      if (victim.isPlayerFlagged(PlayerFlag.NOTDEADYET)
          || victim.isMobFlagged(MobFlag.NOTDEADYET)) {
        return -1;
      }

      log(
          "SYSERR: Attempt to damage corpse '%s' in room #%d by '%s'.",
          victim.getName(), GET_ROOM_VNUM(victim.getInRoom()), ch.getName());
      die(victim);
      return -1; /* -je, 7/7/92 */
    }

    /* peaceful rooms */
    if (ch != victim && game.world[ch.getInRoom()].isFlagged(RoomFlag.PEACEFUL)) {
      Comm.sendToChar(ch, "This room just has such a peaceful, easy feeling...\r\n");
      return 0;
    }

    /* shopkeeper protection */
    if (!Shop.okDamageShopkeeper(ch, victim)) {
      return 0;
    }

    /* You can't damage an immortal! */
    if (!victim.isNpc() && (victim.getLevel() >= LVL_IMMORT)) {
      dam = 0;
    }

    if (victim != ch) {
      /* Start the attacker fighting the victim */
      if (ch.getPos().isAbove(Position.STUNNED) && (ch.getFighting() == null)) {
        setFighting(ch, victim);
      }

      /* Start the victim fighting the attacker */
      if (victim.getPos().isAbove(Position.STUNNED) && (victim.getFighting() == null)) {
        setFighting(victim, ch);
        if (victim.isMobFlagged(MobFlag.MEMORY) && !ch.isNpc()) {
          MobAct.remember(victim, ch);
        }
      }
    }

    /* If you attack a pet, it hates your guts */
    if (victim.getMaster() == ch) {
      stopFollower(victim);
    }

    /* If the attacker is invisible, he becomes visible */
    if (ch.isAffectFlagged(AffectFlag.INVISIBLE, AffectFlag.HIDE)) {
      appear(ch);
    }

    /* Cut damage in half if victim has sanct, to a minimum 1 */
    if (victim.isAffectFlagged(AffectFlag.SANCTUARY) && dam >= 2) {
      dam /= 2;
    }

    /* Check for PK if this is not a PK MUD */
    if (!Config.pkAllowed) {
      checkKiller(ch, victim);
      if (ch.isPlayerFlagged(PlayerFlag.KILLER) && (ch != victim)) {
        dam = 0;
      }
    }

    /* Set the maximum damage per round and subtract the hit points */
    dam = MAX(MIN(dam, 100), 0);
    victim.setHit(victim.getHit() - dam);

    /* Gain exp for the hit */
    if (ch != victim) {
      Limits.gainExp(ch, victim.getLevel() * dam);
    }

    updatePos(victim);

    /*
     * skill_message sends a message from the messages file in lib/misc.
     * dam_message just sends a generic "You hit $n extremely hard.".
     * skill_message is preferable to dam_message because it is more
     * descriptive.
     *
     * If we are _not_ attacking with a weapon (i.e. a spell), always use
     * skill_message. If we are attacking with a weapon: If this is a miss or a
     * death blow, send a skill_message if one exists; if not, default to a
     * dam_message. Otherwise, always send a dam_message.
     */
    if (!IS_WEAPON(attacktype)) {
      skillMessage(dam, ch, victim, attacktype);
    } else {
      if (victim.getPos() == Position.DEAD || dam == 0) {
        if (!skillMessage(dam, ch, victim, attacktype)) {
          damMessage(dam, ch, victim, attacktype);
        }
      } else {
        damMessage(dam, ch, victim, attacktype);
      }
    }

    /* Use send_to_char -- act() doesn't send message if you are DEAD. */
    switch (victim.getPos()) {
      case MORTALLYW:
        Comm.act(
            "$n is mortally wounded, and will die soon, if not aided.",
            true,
            victim,
            null,
            null,
            Comm.TO_ROOM);
        Comm.sendToChar(victim, "You are mortally wounded, and will die soon, if not aided.\r\n");
        break;
      case INCAP:
        Comm.act(
            "$n is incapacitated and will slowly die, if not aided.",
            true,
            victim,
            null,
            null,
            Comm.TO_ROOM);
        Comm.sendToChar(victim, "You are incapacitated an will slowly die, if not aided.\r\n");
        break;
      case STUNNED:
        Comm.act(
            "$n is stunned, but will probably regain consciousness again.",
            true,
            victim,
            null,
            null,
            Comm.TO_ROOM);
        Comm.sendToChar(
            victim, "You're stunned, but will probably regain consciousness again.\r\n");
        break;
      case DEAD:
        Comm.act("$n is dead!  R.I.P.", false, victim, null, null, Comm.TO_ROOM);
        Comm.sendToChar(victim, "You are dead!  Sorry...\r\n");
        break;

      default: /* >= POSITION SLEEPING */
        if (dam > (victim.getMaxHit() / 4)) {
          Comm.sendToChar(victim, "That really did HURT!\r\n");
        }

        if (victim.getHit() < (victim.getMaxHit() / 4)) {
          Comm.sendToChar(
              victim,
              "%sYou wish that your wounds would stop BLEEDING so much!%s\r\n",
              CCRED(victim, cSPR),
              CCNRM(victim, cSPR));
          if (ch != victim && victim.isMobFlagged(MobFlag.WIMPY)) {
            ActOffensive.doFlee(victim, null, null, 0);
          }
        }
        if (!victim.isNpc()
            && victim.getWimpLevel() != 0
            && (victim != ch)
            && victim.getHit() < victim.getWimpLevel()
            && victim.getHit() > 0) {
          Comm.sendToChar(victim, "You wimp out, and attempt to flee!\r\n");
          ActOffensive.doFlee(victim, null, null, 0);
        }
        break;
    }

    /* Help out poor linkless people who are attacked */
    if (!victim.isNpc() && victim.getDesc() == null && victim.getPos().isAbove(Position.STUNNED)) {
      ActOffensive.doFlee(victim, null, null, 0);
      if (victim.getFighting() == null) {
        Comm.act("$n is rescued by divine forces.", false, victim, null, null, Comm.TO_ROOM);
        victim.setWasIn(victim.getInRoom());
        charFromRoom(victim);
        charToRoom(victim, 0);
      }
    }

    /* stop someone from fighting if they're stunned or worse */
    if (victim.getPos().isAtMost(Position.STUNNED) && victim.getFighting() != null) {
      stopFighting(victim);
    }

    /* Uh oh.  Victim died. */
    if (victim.getPos() == Position.DEAD) {
      if (ch != victim && (victim.isNpc() || victim.getDesc() != null)) {
        if (ch.isAffectFlagged(AffectFlag.GROUP)) {
          groupGain(ch, victim);
        } else {
          soloGain(ch, victim);
        }
      }

      if (!victim.isNpc()) {
        mudlog(
            BRF,
            LVL_IMMORT,
            true,
            "%s killed by %s at %s",
            victim.getName(),
            ch.getName(),
            game.world[victim.getInRoom()].getName());
        if (ch.isMobFlagged(MobFlag.MEMORY)) {
          MobAct.forget(ch, victim);
        }
      }
      die(victim);
      return -1;
    }
    return dam;
  }

  /*
   * Calculate the THAC0 of the attacker.
   *
   * 'victim' currently isn't used but you could use it for special cases like
   * weapons that hit evil creatures easier or a weapon that always misses
   * attacking an animal.
   */
  public static int computeThaco(CharData ch, CharData victim) {
    int calcThaco;

    if (!ch.isNpc()) {
      calcThaco = PlayerClass.thaco(ch.getCharClass(), ch.getLevel());
    } else /* THAC0 for monsters is set in the HitRoll */ {
      calcThaco = 20;
    }
    calcThaco -= strApp[ch.strengthApplyIndex()].tohit;
    calcThaco -= ch.getHitroll();
    calcThaco -= (int) ((ch.getInt() - 13) / 1.5); /* Intelligence helps! */
    calcThaco -= (int) ((ch.getWis() - 13) / 1.5); /* So does wisdom */

    return calcThaco;
  }

  public static void hit(CharData ch, CharData victim, int type) {
    ObjData wielded = ch.getEq(WearPosition.WIELD);
    int wType;
    int victimAc;
    int calcThaco;
    int dam;
    int diceroll;

    /* Do some sanity checking, in case someone flees, etc. */
    if (ch.getInRoom() != victim.getInRoom()) {
      if (ch.getFighting() != null && ch.getFighting() == victim) {
        stopFighting(ch);
      }
      return;
    }

    /* Find the weapon type (for display purposes only) */
    if (wielded != null && wielded.getType() == ItemType.WEAPON) {
      wType = wielded.getVal(3) + TYPE_HIT;
    } else {
      if (ch.isNpc() && ch.getMobSpecials().getAttackType() != 0) {
        wType = ch.getMobSpecials().getAttackType() + TYPE_HIT;
      } else {
        wType = TYPE_HIT;
      }
    }

    /* Calculate chance of hit. Lower THAC0 is better for attacker. */
    calcThaco = computeThaco(ch, victim);

    /* Calculate the raw armor including magic armor.  Lower AC is better for defender. */
    victimAc = computeArmorClass(victim) / 10;

    /* roll the die and take your chances... */
    diceroll = randNumber(1, 20);

    /*
     * Decide whether this is a hit or a miss.
     *
     *  Victim asleep = hit, otherwise:
     *     1   = Automatic miss.
     *   2..19 = Checked vs. AC.
     *    20   = Automatic hit.
     */
    boolean hitp;
    if (diceroll == 20 || !victim.isAwake()) {
      hitp = true;
    } else if (diceroll == 1) {
      hitp = false;
    } else {
      hitp = (calcThaco - diceroll <= victimAc);
    }

    if (!hitp)
    /* the attacker missed the victim */
    {
      damage(ch, victim, 0, type == SKILL_BACKSTAB ? SKILL_BACKSTAB : wType);
    } else {
      /* okay, we know the guy has been hit.  now calculate damage. */

      /* Start with the damage bonuses: the damroll and strength apply */
      dam = strApp[ch.strengthApplyIndex()].todam;
      dam += ch.getDamroll();

      /* Maybe holding arrow? */
      if (wielded != null && wielded.getType() == ItemType.WEAPON) {
        /* Add weapon-based damage if a weapon is being wielded */
        dam += dice(wielded.getVal(1), wielded.getVal(2));
      } else {
        /* If no weapon, add bare hand damage instead */
        if (ch.isNpc()) {
          dam += dice(ch.getMobSpecials().getDamnodice(), ch.getMobSpecials().getDamsizedice());
        } else {
          dam += randNumber(0, 2);
        } /* Max 2 bare hand damage for players */
      }

      /*
       * Include a damage multiplier if victim isn't ready to fight:
       *
       * Position sitting  1.33 x normal
       * Position resting  1.66 x normal
       * Position sleeping 2.00 x normal
       * Position stunned  2.33 x normal
       * Position incap    2.66 x normal
       * Position mortally 3.00 x normal
       *
       * Note, this is a hack because it depends on the particular
       * values of the POSITION_XXX constants.
       */
      if (victim.getPos().isBelow(Position.FIGHTING)) {
        dam *= 1 + (Position.FIGHTING.value() - victim.getPos().value()) / 3;
      }

      /* at least 1 hp damage min per hit */
      dam = MAX(1, dam);

      if (type == SKILL_BACKSTAB) {
        damage(ch, victim, dam * PlayerClass.backstabMult(ch.getLevel()), SKILL_BACKSTAB);
      } else {
        damage(ch, victim, dam, wType);
      }
    }
  }

  /* control the fights going on.  Called every 2 seconds from comm.c. */
  public static void performViolence() {
    CharData ch;

    for (ch = game.combatList; ch != null; ch = game.nextCombatList) {
      game.nextCombatList = ch.getNextFighting();

      if (ch.getFighting() == null || ch.getInRoom() != (ch.getFighting()).getInRoom()) {
        stopFighting(ch);
        continue;
      }

      if (ch.isNpc()) {
        if (ch.getWaitState() > 0) {
          ch.setWaitState(ch.getWaitState() - PULSE_VIOLENCE);
          continue;
        }
        ch.setWaitState(0);
        if (ch.getPos().isBelow(Position.FIGHTING)) {
          ch.setPos(Position.FIGHTING);
          Comm.act("$n scrambles to $s feet!", true, ch, null, null, Comm.TO_ROOM);
        }
      }

      if (ch.getPos().isBelow(Position.FIGHTING)) {
        Comm.sendToChar(ch, "You can't fight while sitting!!\r\n");
        continue;
      }

      hit(ch, ch.getFighting(), TYPE_UNDEFINED);
      if (ch.isMobFlagged(MobFlag.SPEC)
          && ch.getMobSpec() != null
          && !ch.isMobFlagged(MobFlag.NOTDEADYET)) {
        String actbuf = "";
        ch.getMobSpec().call(ch, ch, null, actbuf);
      }
    }
  }
}
