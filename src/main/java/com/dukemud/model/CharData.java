// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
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

package com.dukemud.model;

import static com.dukemud.Game.game;
import static com.dukemud.Structs.MAX_SKILLS;
import static com.dukemud.Structs.NOBODY;
import static com.dukemud.Structs.NOWHERE;
import static com.dukemud.Structs.NUM_WEARS;

import com.dukemud.Constants;
import com.dukemud.Interpreter;
import com.dukemud.PlayerClass;
import com.dukemud.Structs.Special;
import com.dukemud.Utils;
import com.dukemud.type.AffectFlag;
import com.dukemud.type.CharClass;
import com.dukemud.type.Direction;
import com.dukemud.type.ExitFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.MobFlag;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;
import com.dukemud.type.PlayerFlag;
import com.dukemud.type.Position;
import com.dukemud.type.PrefFlag;
import com.dukemud.type.RoomFlag;
import com.dukemud.type.Sex;
import com.dukemud.type.WearPosition;

/* ================== Structure for player/non-player ===================== */
public class CharData {
  private int pfilepos; /* playerfile pos   */
  private int nr; /* Mob's rnum   */
  private int inRoom; /* Location (real room number)   */
  private int wasInRoom; /* location for linkdead people  */
  private int wait; /* wait for how many loops   */

  private CharPlayerData player = new CharPlayerData(); /* Normal data                   */
  private CharAbilityData realAbils = new CharAbilityData(); /* Abilities without modifiers   */
  private CharAbilityData affAbils = new CharAbilityData(); /* Abils with spells/stones/etc  */
  private CharPointData points = new CharPointData(); /* Points                        */
  private CharSpecialData charSpecials = new CharSpecialData(); /* PC/NPC specials   */
  private PlayerSpecialData playerSpecials; /* PC specials   */
  private MobSpecialData mobSpecials = new MobSpecialData(); /* NPC specials   */

  private AffectedType affected; /* affected by what spells       */
  private ObjData[] equipment = new ObjData[NUM_WEARS]; /* Equipment array               */

  private ObjData carrying; /* Head of list                  */
  private DescriptorData desc; /* NULL for mobiles              */

  private CharData nextInRoom; /* For room->people - list         */
  private CharData next; /* For either monster or ppl-list  */
  private CharData nextFighting; /* For fighting list               */

  private FollowType followers; /* List of chars followers       */
  private CharData master; /* Who is char following?        */

  /* The one 64-bit "act" word holds the mob flags for an NPC and the player flags for a PC. */
  /** True if this character is a mob (C IS_NPC: the ISNPC bit of the act word). */
  public boolean isNpc() {
    return (charSpecials.getSaved().getAct() & MobFlag.ISNPC.mask()) != 0;
  }

  public Flags<MobFlag> mobFlags() {
    return Flags.fromBits(charSpecials.getSaved().getAct());
  }

  public void mobFlags(Flags<MobFlag> f) {
    charSpecials.getSaved().setAct(f.bits());
  }

  /** True for a mob with any of the flags set (C MOB_FLAGGED: false for a player). */
  public boolean isMobFlagged(MobFlag... f) {
    return isNpc() && mobFlags().hasAny(f);
  }

  /** Like the C macros, the setters do not check isNpc(). */
  public void setMobFlag(MobFlag... f) {
    mobFlags(mobFlags().with(f));
  }

  public void removeMobFlag(MobFlag... f) {
    mobFlags(mobFlags().without(f));
  }

  public void toggleMobFlag(MobFlag f) {
    mobFlags(mobFlags().toggled(f));
  }

  public Flags<PlayerFlag> playerFlags() {
    return Flags.fromBits(charSpecials.getSaved().getAct());
  }

  public void playerFlags(Flags<PlayerFlag> f) {
    charSpecials.getSaved().setAct(f.bits());
  }

  /** True for a player with any of the flags set (C PLR_FLAGGED: false for a mob). */
  public boolean isPlayerFlagged(PlayerFlag... f) {
    return !isNpc() && playerFlags().hasAny(f);
  }

  public void setPlayerFlag(PlayerFlag... f) {
    playerFlags(playerFlags().with(f));
  }

  public void removePlayerFlag(PlayerFlag... f) {
    playerFlags(playerFlags().without(f));
  }

  public void togglePlayerFlag(PlayerFlag f) {
    playerFlags(playerFlags().toggled(f));
  }

  /*
   * Preference flags live in player_specials.saved.pref; like the C macro, using them on a mob is
   * logged.
   * Each method reads the storage through prefSaved() directly so the log names the real call site.
   */
  private PlayerSpecialDataSaved prefSaved() {
    return Utils.checkPlayerSpecial(this, "ch.player_specials.saved.pref", 3).getSaved();
  }

  public Flags<PrefFlag> prefFlags() {
    return Flags.fromBits(prefSaved().getPref());
  }

  public void prefFlags(Flags<PrefFlag> f) {
    prefSaved().setPref(f.bits());
  }

  /** True if any of the flags is set (C PRF_FLAGGED). */
  public boolean isPrefFlagged(PrefFlag... f) {
    return Flags.<PrefFlag>fromBits(prefSaved().getPref()).hasAny(f);
  }

  public void setPrefFlag(PrefFlag... f) {
    PlayerSpecialDataSaved s = prefSaved();
    s.setPref(Flags.<PrefFlag>fromBits(s.getPref()).with(f).bits());
  }

  public void removePrefFlag(PrefFlag... f) {
    PlayerSpecialDataSaved s = prefSaved();
    s.setPref(Flags.<PrefFlag>fromBits(s.getPref()).without(f).bits());
  }

  public void togglePrefFlag(PrefFlag f) {
    PlayerSpecialDataSaved s = prefSaved();
    s.setPref(Flags.<PrefFlag>fromBits(s.getPref()).toggled(f).bits());
  }

  /* Affect flags: charSpecials.saved.affectedBy */
  public Flags<AffectFlag> affectFlags() {
    return Flags.fromBits(charSpecials.getSaved().getAffectedBy());
  }

  public void affectFlags(Flags<AffectFlag> f) {
    charSpecials.getSaved().setAffectedBy(f.bits());
  }

  /** True if any of the flags is set (C AFF_FLAGGED / IS_AFFECTED). */
  public boolean isAffectFlagged(AffectFlag... f) {
    return affectFlags().hasAny(f);
  }

  public void setAffectFlag(AffectFlag... f) {
    affectFlags(affectFlags().with(f));
  }

  public void removeAffectFlag(AffectFlag... f) {
    affectFlags(affectFlags().without(f));
  }

  public void toggleAffectFlag(AffectFlag f) {
    affectFlags(affectFlags().toggled(f));
  }

  /* Vitals */
  /** C: GET_HIT */
  public int getHit() {
    return points.getHit();
  }

  /** C: GET_HIT (assigned) */
  public void setHit(int value) {
    points.setHit(value);
  }

  /** C: GET_MAX_HIT */
  public int getMaxHit() {
    return points.getMaxHit();
  }

  /** C: GET_MAX_HIT (assigned) */
  public void setMaxHit(int value) {
    points.setMaxHit(value);
  }

  /** C: GET_MANA */
  public int getMana() {
    return points.getMana();
  }

  /** C: GET_MANA (assigned) */
  public void setMana(int value) {
    points.setMana(value);
  }

  /** C: GET_MAX_MANA */
  public int getMaxMana() {
    return points.getMaxMana();
  }

  /** C: GET_MAX_MANA (assigned) */
  public void setMaxMana(int value) {
    points.setMaxMana(value);
  }

  /** C: GET_MOVE */
  public int getMove() {
    return points.getMove();
  }

  /** C: GET_MOVE (assigned) */
  public void setMove(int value) {
    points.setMove(value);
  }

  /** C: GET_MAX_MOVE */
  public int getMaxMove() {
    return points.getMaxMove();
  }

  /** C: GET_MAX_MOVE (assigned) */
  public void setMaxMove(int value) {
    points.setMaxMove(value);
  }

  /** C: AWAKE (position above sleeping) */
  public boolean isAwake() {
    return charSpecials.getPosition().isAbove(Position.SLEEPING);
  }

  /*
   * Invisibility level lives in player_specials.saved.invis_level; like the C macro, using it on a
   * mob is logged.
   * Each method reads the storage through invisSaved() directly so the log names the real call
   * site.
   */
  private PlayerSpecialDataSaved invisSaved() {
    return Utils.checkPlayerSpecial(this, "saved.invis_level", 3).getSaved();
  }

  /** C: GET_INVIS_LEV */
  public int getInvisLevel() {
    return invisSaved().getInvisLevel();
  }

  /** C: GET_INVIS_LEV (assigned) */
  public void setInvisLevel(int value) {
    invisSaved().setInvisLevel(value);
  }

  /** C: GET_STR */
  public int getStr() {
    return affAbils.getStr();
  }

  /** C: GET_STR (assigned) */
  public void setStr(int value) {
    affAbils.setStr(value);
  }

  /** C: GET_ADD */
  public int getAdd() {
    return affAbils.getStrAdd();
  }

  /** C: GET_ADD (assigned) */
  public void setAdd(int value) {
    affAbils.setStrAdd(value);
  }

  /** C: GET_DEX */
  public int getDex() {
    return affAbils.getDex();
  }

  /** C: GET_DEX (assigned) */
  public void setDex(int value) {
    affAbils.setDex(value);
  }

  /** C: GET_INT */
  public int getInt() {
    return affAbils.getIntel();
  }

  /** C: GET_INT (assigned) */
  public void setInt(int value) {
    affAbils.setIntel(value);
  }

  /** C: GET_WIS */
  public int getWis() {
    return affAbils.getWis();
  }

  /** C: GET_WIS (assigned) */
  public void setWis(int value) {
    affAbils.setWis(value);
  }

  /** C: GET_CON */
  public int getCon() {
    return affAbils.getCon();
  }

  /** C: GET_CON (assigned) */
  public void setCon(int value) {
    affAbils.setCon(value);
  }

  /** C: GET_CHA */
  public int getCha() {
    return affAbils.getCha();
  }

  /** C: GET_CHA (assigned) */
  public void setCha(int value) {
    affAbils.setCha(value);
  }

  /** C: GET_EXP */
  public int getExp() {
    return points.getExp();
  }

  /** C: GET_EXP (assigned) */
  public void setExp(int value) {
    points.setExp(value);
  }

  /** C: GET_AC */
  public int getAc() {
    return points.getArmor();
  }

  /** C: GET_AC (assigned) */
  public void setAc(int value) {
    points.setArmor(value);
  }

  /** C: GET_GOLD */
  public int getGold() {
    return points.getGold();
  }

  /** C: GET_GOLD (assigned) */
  public void setGold(int value) {
    points.setGold(value);
  }

  /** C: GET_BANK_GOLD */
  public int getBankGold() {
    return points.getBankGold();
  }

  /** C: GET_BANK_GOLD (assigned) */
  public void setBankGold(int value) {
    points.setBankGold(value);
  }

  /** C: GET_HITROLL */
  public int getHitroll() {
    return points.getHitroll();
  }

  /** C: GET_HITROLL (assigned) */
  public void setHitroll(int value) {
    points.setHitroll(value);
  }

  /** C: GET_DAMROLL */
  public int getDamroll() {
    return points.getDamroll();
  }

  /** C: GET_DAMROLL (assigned) */
  public void setDamroll(int value) {
    points.setDamroll(value);
  }

  /** C: GET_ALIGNMENT */
  public int getAlignment() {
    return charSpecials.getSaved().getAlignment();
  }

  /** C: GET_ALIGNMENT (assigned) */
  public void setAlignment(int value) {
    charSpecials.getSaved().setAlignment(value);
  }

  /** C: IS_GOOD */
  public boolean isGood() {
    return getAlignment() >= 350;
  }

  /** C: IS_EVIL */
  public boolean isEvil() {
    return getAlignment() <= -350;
  }

  /** C: IS_NEUTRAL */
  public boolean isNeutral() {
    return !isGood() && !isEvil();
  }

  /** C: ch->next_in_room (room->people list) */
  public CharData getNextInRoom() {
    return nextInRoom;
  }

  public void setNextInRoom(CharData value) {
    nextInRoom = value;
  }

  /** C: ch->next (global character list) */
  public CharData getNext() {
    return next;
  }

  public void setNext(CharData value) {
    next = value;
  }

  /** C: ch->next_fighting (combat list) */
  public CharData getNextFighting() {
    return nextFighting;
  }

  public void setNextFighting(CharData value) {
    nextFighting = value;
  }

  /** C: ch->carrying (head of the inventory list) */
  public ObjData getCarrying() {
    return carrying;
  }

  public void setCarrying(ObjData value) {
    carrying = value;
  }

  /** C: ch->desc (null for mobiles) */
  public DescriptorData getDesc() {
    return desc;
  }

  public void setDesc(DescriptorData value) {
    desc = value;
  }

  /** C: ch->master (who this character follows) */
  public CharData getMaster() {
    return master;
  }

  public void setMaster(CharData value) {
    master = value;
  }

  /** C: ch->followers */
  public FollowType getFollowers() {
    return followers;
  }

  public void setFollowers(FollowType value) {
    followers = value;
  }

  /** C: ch->affected (head of the affect list) */
  public AffectedType getAffected() {
    return affected;
  }

  public void setAffected(AffectedType value) {
    affected = value;
  }

  /** C: IN_ROOM */
  public int getInRoom() {
    return inRoom;
  }

  /** C: IN_ROOM (assigned) */
  public void setInRoom(int value) {
    inRoom = value;
  }

  /** C: GET_WAS_IN */
  public int getWasIn() {
    return wasInRoom;
  }

  /** C: GET_WAS_IN (assigned) */
  public void setWasIn(int value) {
    wasInRoom = value;
  }

  /** C: GET_PC_NAME */
  public String getPcName() {
    return player.getName();
  }

  /** C: GET_PC_NAME (assigned) */
  public void setPcName(String value) {
    player.setName(value);
  }

  /** C: GET_TITLE */
  public String getTitle() {
    return player.getTitle();
  }

  /** C: GET_TITLE (assigned) */
  public void setTitle(String value) {
    player.setTitle(value);
  }

  /** C: GET_LEVEL */
  public int getLevel() {
    return player.getLevel();
  }

  /** C: GET_LEVEL (assigned) */
  public void setLevel(int value) {
    player.setLevel(value);
  }

  /** C: GET_PASSWD */
  public String getPasswd() {
    return player.getPasswd();
  }

  /** C: GET_PASSWD (assigned) */
  public void setPasswd(String value) {
    player.setPasswd(value);
  }

  /** C: ch->player (name, description, class, sex ...) */
  public CharPlayerData getPlayer() {
    return player;
  }

  public void setPlayer(CharPlayerData value) {
    this.player = value;
  }

  /** C: ch->real_abils (abilities without modifiers) */
  public CharAbilityData getRealAbils() {
    return realAbils;
  }

  public void setRealAbils(CharAbilityData value) {
    this.realAbils = value;
  }

  /** C: ch->aff_abils (abilities with spells and items) */
  public CharAbilityData getAffAbils() {
    return affAbils;
  }

  public void setAffAbils(CharAbilityData value) {
    this.affAbils = value;
  }

  /** C: ch->points (hit, mana, move, gold, exp ...) */
  public CharPointData getPoints() {
    return points;
  }

  public void setPoints(CharPointData value) {
    this.points = value;
  }

  /** C: ch->char_specials (PC and NPC specials) */
  public CharSpecialData getCharSpecials() {
    return charSpecials;
  }

  public void setCharSpecials(CharSpecialData value) {
    this.charSpecials = value;
  }

  /** C: ch->player_specials (PC only) */
  public PlayerSpecialData getPlayerSpecials() {
    return playerSpecials;
  }

  public void setPlayerSpecials(PlayerSpecialData value) {
    this.playerSpecials = value;
  }

  /** C: ch->mob_specials (NPC only) */
  public MobSpecialData getMobSpecials() {
    return mobSpecials;
  }

  public void setMobSpecials(MobSpecialData value) {
    this.mobSpecials = value;
  }

  /** C: ch->equipment, the whole NUM_WEARS array (most callers use getEquipment(slot)). */
  public ObjData[] getEquipment() {
    return equipment;
  }

  public void setEquipment(ObjData[] value) {
    this.equipment = value;
  }

  /** C: ch->nr (set when a mobile is created). */
  public void setMobRnum(int value) {
    nr = value;
  }

  /** C: GET_PFILEPOS */
  public int getPfilepos() {
    return pfilepos;
  }

  /** C: GET_PFILEPOS (assigned) */
  public void setPfilepos(int value) {
    pfilepos = value;
  }

  /** C: GET_CLASS */
  public CharClass getCharClass() {
    return player.getChclass();
  }

  /** C: GET_CLASS (assigned) */
  public void setCharClass(CharClass value) {
    player.setChclass(value);
  }

  /** C: GET_HOME */
  public int getHome() {
    return player.getHometown();
  }

  /** C: GET_HOME (assigned) */
  public void setHome(int value) {
    player.setHometown(value);
  }

  /** C: GET_HEIGHT */
  public int getHeight() {
    return player.getHeight();
  }

  /** C: GET_HEIGHT (assigned) */
  public void setHeight(int value) {
    player.setHeight(value);
  }

  /** C: GET_WEIGHT */
  public int getWeight() {
    return player.getWeight();
  }

  /** C: GET_WEIGHT (assigned) */
  public void setWeight(int value) {
    player.setWeight(value);
  }

  /** C: GET_SEX */
  public Sex getSex() {
    return player.getSex();
  }

  /** C: GET_SEX (assigned) */
  public void setSex(Sex value) {
    player.setSex(value);
  }

  /** C: GET_POS */
  public Position getPos() {
    return charSpecials.getPosition();
  }

  /** C: GET_POS (assigned) */
  public void setPos(Position value) {
    charSpecials.setPosition(value);
  }

  /** C: GET_IDNUM */
  public long getIdnum() {
    return charSpecials.getSaved().getIdnum();
  }

  /** C: GET_IDNUM (assigned) */
  public void setIdnum(long value) {
    charSpecials.getSaved().setIdnum(value);
  }

  /** C: IS_CARRYING_W */
  public int getCarryWeight() {
    return charSpecials.getCarryWeight();
  }

  /** C: IS_CARRYING_W (assigned) */
  public void setCarryWeight(int value) {
    charSpecials.setCarryWeight(value);
  }

  /** C: IS_CARRYING_N */
  public int getCarryItems() {
    return charSpecials.getCarryItems();
  }

  /** C: IS_CARRYING_N (assigned) */
  public void setCarryItems(int value) {
    charSpecials.setCarryItems(value);
  }

  /** C: FIGHTING */
  public CharData getFighting() {
    return charSpecials.getFighting();
  }

  /** C: FIGHTING (assigned) */
  public void setFighting(CharData value) {
    charSpecials.setFighting(value);
  }

  /** C: HUNTING */
  public CharData getHunting() {
    return charSpecials.getHunting();
  }

  /** C: HUNTING (assigned) */
  public void setHunting(CharData value) {
    charSpecials.setHunting(value);
  }

  /** C: GET_WAIT_STATE */
  public int getWaitState() {
    return wait;
  }

  /** C: GET_WAIT_STATE (assigned) */
  public void setWaitState(int value) {
    wait = value;
  }

  /** C: GET_NAME (a mob's short description, a player's name) */
  public String getName() {
    return isNpc() ? player.getShortDescr() : getPcName();
  }

  /** C: GET_EQ */
  public ObjData getEq(int i) {
    return equipment[i];
  }

  /** C: GET_EQ */
  public ObjData getEq(WearPosition i) {
    return equipment[i.value()];
  }

  /** C: GET_EQ (assigned) */
  public void setEq(int i, ObjData value) {
    equipment[i] = value;
  }

  /** C: GET_EQ (assigned) */
  public void setEq(WearPosition i, ObjData value) {
    equipment[i.value()] = value;
  }

  /*
   * Player-only data: using it on a mob logs like the C CHECK_PLAYER_SPECIAL (depth 2 = the caller
   * of the accessor).
   */
  /** C: GET_COND (player only; using it on a mob is logged) */
  public int getCond(int i) {
    return Utils.checkPlayerSpecial(this, "saved.conditions[i]", 2).getSaved().getConditions(i);
  }

  /** C: GET_COND (assigned) */
  public void setCond(int i, int value) {
    Utils.checkPlayerSpecial(this, "saved.conditions[i]", 2).getSaved().setConditions(i, value);
  }

  /** C: GET_LOADROOM (player only; using it on a mob is logged) */
  public int getLoadRoom() {
    return Utils.checkPlayerSpecial(this, "saved.load_room", 2).getSaved().getLoadRoom();
  }

  /** C: GET_LOADROOM (assigned) */
  public void setLoadRoom(int value) {
    Utils.checkPlayerSpecial(this, "saved.load_room", 2).getSaved().setLoadRoom(value);
  }

  /** C: GET_PRACTICES (player only; using it on a mob is logged) */
  public int getPractices() {
    return Utils.checkPlayerSpecial(this, "saved.spells_to_learn", 2).getSaved().getSpellsToLearn();
  }

  /** C: GET_PRACTICES (assigned) */
  public void setPractices(int value) {
    Utils.checkPlayerSpecial(this, "saved.spells_to_learn", 2).getSaved().setSpellsToLearn(value);
  }

  /** C: GET_WIMP_LEV (player only; using it on a mob is logged) */
  public int getWimpLevel() {
    return Utils.checkPlayerSpecial(this, "saved.wimp_level", 2).getSaved().getWimpLevel();
  }

  /** C: GET_WIMP_LEV (assigned) */
  public void setWimpLevel(int value) {
    Utils.checkPlayerSpecial(this, "saved.wimp_level", 2).getSaved().setWimpLevel(value);
  }

  /** C: GET_FREEZE_LEV (player only; using it on a mob is logged) */
  public int getFreezeLevel() {
    return Utils.checkPlayerSpecial(this, "saved.freeze_level", 2).getSaved().getFreezeLevel();
  }

  /** C: GET_FREEZE_LEV (assigned) */
  public void setFreezeLevel(int value) {
    Utils.checkPlayerSpecial(this, "saved.freeze_level", 2).getSaved().setFreezeLevel(value);
  }

  /** C: GET_BAD_PWS (player only; using it on a mob is logged) */
  public int getBadPws() {
    return Utils.checkPlayerSpecial(this, "saved.bad_pws", 2).getSaved().getBadPws();
  }

  /** C: GET_BAD_PWS (assigned) */
  public void setBadPws(int value) {
    Utils.checkPlayerSpecial(this, "saved.bad_pws", 2).getSaved().setBadPws(value);
  }

  /** C: GET_TALK (player only; using it on a mob is logged) */
  public boolean getTalk(int i) {
    return Utils.checkPlayerSpecial(this, "saved.talks[i]", 2).getSaved().getTalks(i);
  }

  /** C: GET_TALK (assigned) */
  public void setTalk(int i, boolean value) {
    Utils.checkPlayerSpecial(this, "saved.talks[i]", 2).getSaved().setTalks(i, value);
  }

  /** C: POOFIN (player only; using it on a mob is logged) */
  public String getPoofin() {
    return Utils.checkPlayerSpecial(this, "poofin", 2).getPoofin();
  }

  /** C: POOFIN (assigned) */
  public void setPoofin(String value) {
    Utils.checkPlayerSpecial(this, "poofin", 2).setPoofin(value);
  }

  /** C: POOFOUT (player only; using it on a mob is logged) */
  public String getPoofout() {
    return Utils.checkPlayerSpecial(this, "poofout", 2).getPoofout();
  }

  /** C: POOFOUT (assigned) */
  public void setPoofout(String value) {
    Utils.checkPlayerSpecial(this, "poofout", 2).setPoofout(value);
  }

  /** C: GET_LAST_OLC_TARG (player only; using it on a mob is logged) */
  public Object getLastOlcTarg() {
    return Utils.checkPlayerSpecial(this, "last_olc_targ", 2).getLastOlcTarg();
  }

  /** C: GET_LAST_OLC_TARG (assigned) */
  public void setLastOlcTarg(Object value) {
    Utils.checkPlayerSpecial(this, "last_olc_targ", 2).setLastOlcTarg(value);
  }

  /** C: GET_LAST_OLC_MODE (player only; using it on a mob is logged) */
  public int getLastOlcMode() {
    return Utils.checkPlayerSpecial(this, "last_olc_mode", 2).getLastOlcMode();
  }

  /** C: GET_LAST_OLC_MODE (assigned) */
  public void setLastOlcMode(int value) {
    Utils.checkPlayerSpecial(this, "last_olc_mode", 2).setLastOlcMode(value);
  }

  /** C: GET_ALIASES (player only; using it on a mob is logged) */
  public Interpreter.AliasData getAliases() {
    return Utils.checkPlayerSpecial(this, "aliases", 2).getAliases();
  }

  /** C: GET_ALIASES (assigned) */
  public void setAliases(Interpreter.AliasData value) {
    Utils.checkPlayerSpecial(this, "aliases", 2).setAliases(value);
  }

  /** C: GET_LAST_TELL (player only; using it on a mob is logged) */
  public long getLastTell() {
    return Utils.checkPlayerSpecial(this, "last_tell", 2).getLastTell();
  }

  /** C: GET_LAST_TELL (assigned) */
  public void setLastTell(long value) {
    Utils.checkPlayerSpecial(this, "last_tell", 2).setLastTell(value);
  }

  /* ---- Computed helpers ---- */

  /** C: IS_MOB (an NPC with a valid rnum) */
  public boolean isMob() {
    return isNpc() && getMobRnum() <= game.topOfMobt && getMobRnum() != NOBODY;
  }

  /** C: GET_AGE */
  public int getAge() {
    return Utils.age(this).getYear();
  }

  /** C: GET_REAL_LEVEL (the original's level while switched) */
  public int getRealLevel() {
    return (desc != null && desc.getOriginal() != null)
        ? desc.getOriginal().getLevel()
        : getLevel();
  }

  /** C: GET_SAVE */
  public int getSave(int i) {
    return charSpecials.getSaved().getApplySavingThrow(i);
  }

  /** C: GET_SAVE (assigned) */
  public void setSave(int i, int value) {
    charSpecials.getSaved().setApplySavingThrow(i, value);
  }

  /*
   * SPELL_IDENTIFY (201) is one past the end of skills[MAX_SKILLS + 1]: in C the access lands on
   * the next member of the struct, the PADDING0 byte (do_skillset can reach it), so mirror that.
   */
  /** C: GET_SKILL (player only; using it on a mob is logged) */
  public int getSkill(int i) {
    PlayerSpecialDataSaved sv = Utils.checkPlayerSpecial(this, "saved.skills[i]", 2).getSaved();
    return i == MAX_SKILLS + 1 ? sv.getPadding0() : sv.getSkills(i);
  }

  /** C: GET_SKILL (assigned) / SET_SKILL */
  public void setSkill(int i, int value) {
    PlayerSpecialDataSaved sv = Utils.checkPlayerSpecial(this, "saved.skills[i]", 2).getSaved();
    if (i == MAX_SKILLS + 1) {
      sv.setPadding0(value);
    } else {
      sv.setSkills(i, value);
    }
  }

  /** C: GET_MOB_SPEC */
  public Special getMobSpec() {
    return isMob() ? game.mobIndex[nr].getFunc() : null;
  }

  /** C: GET_MOB_RNUM */
  public int getMobRnum() {
    return nr;
  }

  /** C: GET_MOB_VNUM */
  public int getMobVnum() {
    return isMob() ? game.mobIndex[getMobRnum()].getVnum() : NOBODY;
  }

  /** C: GET_DEFAULT_POS */
  public Position getDefaultPos() {
    return mobSpecials.getDefaultPos();
  }

  /** C: GET_DEFAULT_POS (assigned) */
  public void setDefaultPos(Position value) {
    mobSpecials.setDefaultPos(value);
  }

  /** C: MEMORY */
  public MemoryRec getMemory() {
    return mobSpecials.getMemory();
  }

  /** C: MEMORY (assigned) */
  public void setMemory(MemoryRec value) {
    mobSpecials.setMemory(value);
  }

  /** C: STRENGTH_APPLY_INDEX */
  public int strengthApplyIndex() {
    return ((getAdd() == 0) || (getStr() != 18))
        ? getStr()
        : (getAdd() <= 50)
            ? 26
            : (getAdd() <= 75) ? 27 : (getAdd() <= 90) ? 28 : (getAdd() <= 99) ? 29 : 30;
  }

  /** C: CAN_CARRY_W */
  public int canCarryW() {
    return Constants.strApp[strengthApplyIndex()].carryW;
  }

  /** C: CAN_CARRY_N */
  public int canCarryN() {
    return 5 + (getDex() >> 1) + (getLevel() >> 1);
  }

  /** C: CAN_SEE_IN_DARK */
  public boolean canSeeInDark() {
    return isAffectFlagged(AffectFlag.INFRAVISION)
        || (!isNpc() && isPrefFlagged(PrefFlag.HOLYLIGHT));
  }

  /** C: CHECK_WAIT (deprecated in C: WAIT_STATE / GET_MOB_WAIT are setWaitState / getWaitState) */
  public boolean isWaiting() {
    return wait > 0;
  }

  /** C: HSHR */
  public String hisHer() {
    return getSex().hisHer();
  }

  /** C: HSSH */
  public String heShe() {
    return getSex().heShe();
  }

  /** C: HMHR */
  public String himHer() {
    return getSex().himHer();
  }

  /* Various macros building up to CAN_SEE */
  /** C: LIGHT_OK */
  public boolean lightOk() {
    return !isAffectFlagged(AffectFlag.BLIND)
        && (Utils.IS_LIGHT(getInRoom()) || isAffectFlagged(AffectFlag.INFRAVISION));
  }

  /** C: INVIS_OK (this = subject, target = the character looked at) */
  public boolean invisOk(CharData target) {
    return (!target.isAffectFlagged(AffectFlag.INVISIBLE)
            || isAffectFlagged(AffectFlag.DETECT_INVIS))
        && (!target.isAffectFlagged(AffectFlag.HIDE) || isAffectFlagged(AffectFlag.SENSE_LIFE));
  }

  /** C: MORT_CAN_SEE */
  public boolean mortCanSee(CharData target) {
    return lightOk() && invisOk(target);
  }

  /** C: IMM_CAN_SEE */
  public boolean immCanSee(CharData target) {
    return mortCanSee(target) || (!isNpc() && isPrefFlagged(PrefFlag.HOLYLIGHT));
  }

  /** C: CAN_SEE: can this character see "target"? */
  public boolean canSee(CharData target) {
    return this == target
        || ((getRealLevel() >= (target.isNpc() ? 0 : target.getInvisLevel())) && immCanSee(target));
  }

  /** C: INVIS_OK_OBJ */
  public boolean invisOkObj(ObjData obj) {
    return !obj.isExtraFlagged(ObjExtraFlag.INVISIBLE) || isAffectFlagged(AffectFlag.DETECT_INVIS);
  }

  /** C: CAN_SEE_OBJ_CARRIER: is anyone carrying this object and if so, are they visible? */
  public boolean canSeeObjCarrier(ObjData obj) {
    return (obj.getCarriedBy() == null || canSee(obj.getCarriedBy()))
        && (obj.getWornBy() == null || canSee(obj.getWornBy()));
  }

  /** C: MORT_CAN_SEE_OBJ */
  public boolean mortCanSeeObj(ObjData obj) {
    return lightOk() && invisOkObj(obj) && canSeeObjCarrier(obj);
  }

  /** C: CAN_SEE_OBJ */
  public boolean canSeeObj(ObjData obj) {
    return mortCanSeeObj(obj) || (!isNpc() && isPrefFlagged(PrefFlag.HOLYLIGHT));
  }

  /** C: CAN_CARRY_OBJ */
  public boolean canCarryObj(ObjData obj) {
    return ((getCarryWeight() + obj.getWeight()) <= canCarryW())
        && ((getCarryItems() + 1) <= canCarryN());
  }

  /** C: CAN_GET_OBJ */
  public boolean canGetObj(ObjData obj) {
    return obj.canWear(ObjWearFlag.TAKE) && canCarryObj(obj) && canSeeObj(obj);
  }

  /** C: PERS: this character's name as seen by viewer */
  public String pers(CharData viewer) {
    return viewer.canSee(this) ? getName() : "someone";
  }

  /** C: EXIT */
  public RoomDirectionData exit(Direction door) {
    return game.world[getInRoom()].exit(door);
  }

  /** C: CAN_GO */
  public boolean canGo(Direction door) {
    return exit(door) != null
        && (exit(door).getToRoom() != NOWHERE)
        && !exit(door).isFlagged(ExitFlag.CLOSED);
  }

  /** C: CLASS_ABBR */
  public String classAbbr() {
    return isNpc() ? "--" : PlayerClass.classAbbrevs[getCharClass().value()];
  }

  /** C: IS_MAGIC_USER */
  public boolean isMagicUser() {
    return !isNpc() && getCharClass() == CharClass.MAGIC_USER;
  }

  /** C: IS_CLERIC */
  public boolean isCleric() {
    return !isNpc() && getCharClass() == CharClass.CLERIC;
  }

  /** C: IS_THIEF */
  public boolean isThief() {
    return !isNpc() && getCharClass() == CharClass.THIEF;
  }

  /** C: IS_WARRIOR */
  public boolean isWarrior() {
    return !isNpc() && getCharClass() == CharClass.WARRIOR;
  }

  /** C: OUTSIDE */
  public boolean outside() {
    return !game.world[getInRoom()].isFlagged(RoomFlag.INDOORS);
  }
}
