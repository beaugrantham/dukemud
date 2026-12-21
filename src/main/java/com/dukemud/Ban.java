// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): ban.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: ban.c                                         Part of CircleMUD *
// *  Usage: banning/unbanning/checking sites and player names               *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Interpreter.oneArgument;
import static com.dukemud.Interpreter.twoArguments;
import static com.dukemud.Structs.LVL_GOD;
import static com.dukemud.Structs.MAX_INPUT_LENGTH;
import static com.dukemud.Structs.MAX_NAME_LENGTH;
import static com.dukemud.Utils.LOWER;
import static com.dukemud.Utils.MAX;
import static com.dukemud.Utils.NRM;
import static com.dukemud.Utils.asctime;
import static com.dukemud.Utils.getLine;
import static com.dukemud.Utils.log;
import static com.dukemud.Utils.mudlog;
import static com.dukemud.Utils.strCmp;
import static com.dukemud.Utils.strlcpyCopy;

import com.dukemud.model.CharData;
import com.dukemud.model.DescriptorData;
import com.dukemud.type.ConnectionState;

/** Port of CircleMUD 3.1 ban.c. */
public final class Ban {
  private Ban() {}

  /* local globals */

  public static final String[] banTypes = {"no", "new", "select", "all", "ERROR"};

  public static void loadBanned() {
    CFile fl;
    int i;
    long date;
    String siteName;
    String banType;
    String name;
    Db.BanListElement nextNode;
    Scanf.Result r;

    game.banList = null;

    if ((fl = CFile.fopen(Db.BAN_FILE, "r")) == null) {
      if (!CFile.strerrorLast.equals("No such file or directory")) {
        log("SYSERR: Unable to open banfile '%s': %s", Db.BAN_FILE, CFile.strerrorLast);
      } else {
        log("   Ban file '%s' doesn't exist.", Db.BAN_FILE);
      }
      return;
    }
    while ((r = fl.fscanf(" %s %s %d %s ")).count == 4) {
      banType = r.s(0);
      siteName = r.s(1);
      date = r.i(2);
      name = r.s(3);
      nextNode = new Db.BanListElement();
      nextNode.site =
          siteName.length() > Db.BANNED_SITE_LENGTH
              ? siteName.substring(0, Db.BANNED_SITE_LENGTH)
              : siteName;
      nextNode.name = name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
      nextNode.date = date;

      for (i = Db.BAN_NOT; i <= Db.BAN_ALL; i++) {
        if (banType.equals(banTypes[i])) {
          nextNode.type = i;
        }
      }

      nextNode.next = game.banList;
      game.banList = nextNode;
    }

    fl.fclose();
  }

  /**
   * C lowercases the caller's hostname buffer in place; use isbanned(DescriptorData) to keep that
   * side effect.
   */
  public static int isbanned(String hostname) {
    int i;
    Db.BanListElement bannedNode;

    if (hostname == null || hostname.isEmpty()) {
      return (0);
    }

    i = 0;
    StringBuilder lower = new StringBuilder();
    for (int k = 0; k < hostname.length(); k++) {
      lower.append(LOWER(hostname.charAt(k)));
    }
    hostname = lower.toString();

    for (bannedNode = game.banList; bannedNode != null; bannedNode = bannedNode.next) {
      if (hostname.contains(bannedNode.site)) /* if hostname is a substring */ {
        i = MAX(i, bannedNode.type);
      }
    }

    return (i);
  }

  /** isbanned(d->host): also leaves d.host lowercased, as the C does. */
  public static int isbanned(DescriptorData d) {
    int r = isbanned(d.getHost());
    if (d.getHost() != null && !d.getHost().isEmpty()) {
      StringBuilder lower = new StringBuilder();
      for (int k = 0; k < d.getHost().length(); k++) {
        lower.append(LOWER(d.getHost().charAt(k)));
      }
      d.setHost(lower.toString());
    }
    return r;
  }

  public static void _write_one_node(CFile fp, Db.BanListElement node) {
    if (node != null) {
      _write_one_node(fp, node.next);
      fp.fprintf("%s %s %ld %s\n", banTypes[node.type], node.site, node.date, node.name);
    }
  }

  public static void writeBanList() {
    CFile fl;

    if ((fl = CFile.fopen(Db.BAN_FILE, "w")) == null) {
      log(
          "SYSERR: Unable to open '%s' for writing: %s",
          Db.BAN_FILE, CFile.strerrorLast); /* perror */
      return;
    }
    _write_one_node(fl, game.banList); /* recursively write from end to start */
    fl.fclose();
    return;
  }

  public static final String BAN_LIST_FORMAT = "%-25.25s  %-8.8s  %-10.10s  %-16.16s\r\n";

  public static void doBan(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder flag = new StringBuilder();
    StringBuilder site = new StringBuilder();
    String timestr;
    int i;
    Db.BanListElement banNode;

    if (argument.isEmpty()) {
      if (game.banList == null) {
        Comm.sendToChar(ch, "No sites are banned.\r\n");
        return;
      }
      Comm.sendToChar(
          ch, BAN_LIST_FORMAT, "Banned Site Name", "Ban Type", "Banned On", "Banned By");
      Comm.sendToChar(
          ch,
          BAN_LIST_FORMAT,
          "---------------------------------",
          "---------------------------------",
          "---------------------------------",
          "---------------------------------");

      for (banNode = game.banList; banNode != null; banNode = banNode.next) {
        if (banNode.date != 0) {
          timestr = strlcpyCopy(asctime(banNode.date), 10);
        } else {
          timestr = "Unknown";
        }

        Comm.sendToChar(
            ch, BAN_LIST_FORMAT, banNode.site, banTypes[banNode.type], timestr, banNode.name);
      }
      return;
    }

    twoArguments(argument, flag, site);
    if (site.length() == 0 || flag.length() == 0) {
      Comm.sendToChar(ch, "Usage: ban {all | select | new} site_name\r\n");
      return;
    }
    String sflag = flag.toString();
    String ssite = site.toString();
    if (!(strCmp(sflag, "select") == 0 || strCmp(sflag, "all") == 0 || strCmp(sflag, "new") == 0)) {
      Comm.sendToChar(ch, "Flag must be ALL, SELECT, or NEW.\r\n");
      return;
    }
    for (banNode = game.banList; banNode != null; banNode = banNode.next) {
      if (strCmp(banNode.site, ssite) == 0) {
        Comm.sendToChar(
            ch, "That site has already been banned -- unban it to change the ban type.\r\n");
        return;
      }
    }

    banNode = new Db.BanListElement();
    String st =
        ssite.length() > Db.BANNED_SITE_LENGTH ? ssite.substring(0, Db.BANNED_SITE_LENGTH) : ssite;
    StringBuilder lower = new StringBuilder();
    for (int k = 0; k < st.length(); k++) {
      lower.append(LOWER(st.charAt(k)));
    }
    banNode.site = lower.toString();
    String nm = ch.getName();
    banNode.name = nm.length() > MAX_NAME_LENGTH ? nm.substring(0, MAX_NAME_LENGTH) : nm;
    banNode.date = System.currentTimeMillis() / 1000L;

    for (i = Db.BAN_NEW; i <= Db.BAN_ALL; i++) {
      if (strCmp(sflag, banTypes[i]) == 0) {
        banNode.type = i;
      }
    }

    banNode.next = game.banList;
    game.banList = banNode;

    mudlog(
        NRM,
        MAX(LVL_GOD, ch.getInvisLevel()),
        true,
        "%s has banned %s for %s players.",
        ch.getName(),
        ssite,
        banTypes[banNode.type]);
    Comm.sendToChar(ch, "Site banned.\r\n");
    writeBanList();
  }

  public static void doUnban(CharData ch, String argument, Command cmd, int subcmd) {
    StringBuilder site = new StringBuilder();
    Db.BanListElement banNode;
    Db.BanListElement temp;
    boolean found = false;

    oneArgument(argument, site);
    if (site.length() == 0) {
      Comm.sendToChar(ch, "A site to unban might help.\r\n");
      return;
    }
    banNode = game.banList;
    while (banNode != null && !found) {
      if (strCmp(banNode.site, site.toString()) == 0) {
        found = true;
      } else {
        banNode = banNode.next;
      }
    }

    if (!found) {
      Comm.sendToChar(ch, "That site is not currently banned.\r\n");
      return;
    }
    /* REMOVE_FROM_LIST(ban_node, ban_list, next); */
    if (game.banList == banNode) {
      game.banList = banNode.next;
    } else {
      temp = game.banList;
      while (temp != null && temp.next != banNode) {
        temp = temp.next;
      }
      if (temp != null) {
        temp.next = banNode.next;
      }
    }
    Comm.sendToChar(ch, "Site unbanned.\r\n");
    mudlog(
        NRM,
        MAX(LVL_GOD, ch.getInvisLevel()),
        true,
        "%s removed the %s-player ban on %s.",
        ch.getName(),
        banTypes[banNode.type],
        banNode.site);

    writeBanList();
  }

  public static final int MAX_INVALID_NAMES = 200;

  public static boolean validName(String newname) {
    int i;
    DescriptorData dt;
    StringBuilder tempname;

    /*
     * Make sure someone isn't trying to create this same name.  We want to
     * do a 'str_cmp' so people can't do 'Bob' and 'BoB'.  The creating login
     * will not have a character name yet and other people sitting at the
     * prompt won't have characters yet.
     */
    for (dt = game.descriptorList; dt != null; dt = dt.getNext()) {
      if (dt.getCharacter() != null
          && dt.getCharacter().getName() != null
          && strCmp(dt.getCharacter().getName(), newname) == 0) {
        return dt.getState() == ConnectionState.PLAYING;
      }
    }

    /* return valid if list doesn't exist */
    if (game.invalidList == null || game.numInvalid < 1) {
      return true;
    }

    /* change to lowercase */
    tempname = new StringBuilder();
    for (i = 0; i < newname.length() && i < MAX_INPUT_LENGTH - 1; i++) {
      tempname.append(LOWER(newname.charAt(i)));
    }

    /* Does the desired name contain a string in the invalid list? */
    for (i = 0; i < game.numInvalid; i++) {
      if (tempname.indexOf(game.invalidList[i]) >= 0) {
        return false;
      }
    }

    return true;
  }

  /* What's with the wacky capitalization in here? */
  public static void freeInvalidList() {
    game.numInvalid = 0;
  }

  public static void readInvalidList() {
    CFile fp;
    StringBuilder temp = new StringBuilder();

    if ((fp = CFile.fopen(Db.XNAME_FILE, "r")) == null) {
      log("SYSERR: Unable to open '%s' for reading", Db.XNAME_FILE);
      return;
    }

    game.numInvalid = 0;
    while (getLine(fp, temp) != 0 && game.numInvalid < MAX_INVALID_NAMES) {
      game.invalidList[game.numInvalid++] = temp.toString();
    }

    if (game.numInvalid >= MAX_INVALID_NAMES) {
      log("SYSERR: Too many invalid names; change MAX_INVALID_NAMES in ban.c");
      System.exit(1);
    }

    fp.fclose();
  }
}
