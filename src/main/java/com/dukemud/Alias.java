// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): alias.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ***********************************************************************
// *  File: alias.c A utility to CircleMUD  *
// * Usage: writing/reading player's aliases.  *
// *  *
// * Code done by Jeremy Hess and Chad Thompson  *
// * Modifed by George Greer for inclusion into CircleMUD bpl15.  *
// *  *
// * Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// * CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.  *
// *********************************************************************** */
//

package com.dukemud;

import static com.dukemud.Structs.MAX_STRING_LENGTH;
import static com.dukemud.Utils.ALIAS_FILE;
import static com.dukemud.Utils.getFilename;
import static com.dukemud.Utils.log;

import com.dukemud.model.CharData;

/** Port of CircleMUD 3.1 alias.c: writing/reading player's aliases. */
public final class Alias {
  private Alias() {}

  public static void writeAliases(CharData ch) {
    CFile file;
    StringBuilder fn = new StringBuilder();
    Interpreter.AliasData temp;

    getFilename(fn, MAX_STRING_LENGTH, ALIAS_FILE, ch.getName());
    CFile.remove(fn.toString());

    if (ch.getAliases() == null) {
      return;
    }

    if ((file = CFile.fopen(fn.toString(), "w")) == null) {
      log("SYSERR: Couldn't save aliases for %s in '%s'.", ch.getName(), fn);
      return;
    }

    for (temp = ch.getAliases(); temp != null; temp = temp.next) {
      int aliaslen = temp.alias.length();
      int repllen = temp.replacement.length() - 1;

      file.fprintf(
          "%d\n%s\n" /* Alias */ + "%d\n%s\n" /* Replacement */ + "%d\n", /* Type */
          aliaslen, temp.alias, repllen, temp.replacement.substring(1), temp.type);
    }

    file.fclose();
  }

  public static void readAliases(CharData ch) {
    CFile file;
    StringBuilder xbuf = new StringBuilder();
    Interpreter.AliasData t2;
    Interpreter.AliasData prev = null;
    int length;
    boolean error = false;

    getFilename(xbuf, MAX_STRING_LENGTH, ALIAS_FILE, ch.getName());

    if ((file = CFile.fopen(xbuf.toString(), "r")) == null) {
      if (CFile.exists(xbuf.toString())) {
        log("SYSERR: Couldn't open alias file '%s' for %s.", xbuf, ch.getName());
      }
      return;
    }

    ch.setAliases(new Interpreter.AliasData());
    t2 = ch.getAliases();

    for (; ; ) {
      String s;
      Scanf.Result r;

      /* Read the aliased command. */
      if ((r = file.fscanf("%d\n")).count != 1) {
        error = true;
        break;
      }
      length = r.i(0);

      s = file.fgets(length + 1);
      t2.alias = s == null ? "" : s;

      /* Build the replacement. */
      if ((r = file.fscanf("%d\n")).count != 1) {
        error = true;
        break;
      }
      length = r.i(0);

      s = file.fgets(length + 1);
      t2.replacement = " " + (s == null ? "" : s);

      /* Figure out the alias type. */
      if ((r = file.fscanf("%d\n")).count != 1) {
        error = true;
        break;
      }
      t2.type = r.i(0);

      if (file.feof()) {
        break;
      }

      t2.next = new Interpreter.AliasData();
      prev = t2;
      t2 = t2.next;
    }

    if (error) {
      /* read_alias_error: */
      if (prev != null) {
        prev.next = null;
      } else {
        ch.setAliases(null);
      } /* C leaves a dangling pointer here; it can't be used safely */
    }
    file.fclose();
  }

  public static void deleteAliases(String charname) {
    StringBuilder filename = new StringBuilder();

    if (!getFilename(filename, 4096, ALIAS_FILE, charname)) {
      return;
    }

    if (CFile.remove(filename.toString()) < 0 && CFile.exists(filename.toString())) {
      log("SYSERR: deleting alias file %s", filename);
    }
  }
}
