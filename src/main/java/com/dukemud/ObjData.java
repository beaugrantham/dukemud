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

import com.dukemud.type.AffectFlag;
import com.dukemud.type.ContainerFlag;
import com.dukemud.type.Flags;
import com.dukemud.type.ObjExtraFlag;
import com.dukemud.type.ObjWearFlag;

import static com.dukemud.Structs.*;

/* ================== Memory Structure for Objects ================== */
public class ObjData {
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

	/* container flags: kept in value[1] of a container (CONT_*) */
	public Flags<ContainerFlag> containerFlags() { return Flags.fromBits(objFlags.value[1]); }
	public void containerFlags(Flags<ContainerFlag> f) { objFlags.value[1] = (int) f.bits(); }
	/** True if any of the flags is set. */
	public boolean isContainerFlagged(ContainerFlag... f) { return containerFlags().hasAny(f); }
	public void setContainerFlag(ContainerFlag... f) { containerFlags(containerFlags().with(f)); }
	public void removeContainerFlag(ContainerFlag... f) { containerFlags(containerFlags().without(f)); }
	public void toggleContainerFlag(ContainerFlag f) { containerFlags(containerFlags().toggled(f)); }

	/* extra flags: obj_flags.extra_flags (ITEM_GLOW ...) */
	public Flags<ObjExtraFlag> extraFlags() { return Flags.fromBits(objFlags.extraFlags); }
	public void extraFlags(Flags<ObjExtraFlag> f) { objFlags.extraFlags = (int) f.bits(); }
	/** True if any of the flags is set. */
	public boolean isExtraFlagged(ObjExtraFlag... f) { return extraFlags().hasAny(f); }
	public void setExtraFlag(ObjExtraFlag... f) { extraFlags(extraFlags().with(f)); }
	public void removeExtraFlag(ObjExtraFlag... f) { extraFlags(extraFlags().without(f)); }
	public void toggleExtraFlag(ObjExtraFlag f) { extraFlags(extraFlags().toggled(f)); }

	/* wear flags: obj_flags.wear_flags (ITEM_WEAR_TAKE ...) */
	public Flags<ObjWearFlag> wearFlags() { return Flags.fromBits(objFlags.wearFlags); }
	public void wearFlags(Flags<ObjWearFlag> f) { objFlags.wearFlags = (int) f.bits(); }
	/** True if the object can be worn in any of the given ways (C CAN_WEAR). */
	public boolean canWear(ObjWearFlag... f) { return wearFlags().hasAny(f); }
	public void setWearFlag(ObjWearFlag... f) { wearFlags(wearFlags().with(f)); }
	public void removeWearFlag(ObjWearFlag... f) { wearFlags(wearFlags().without(f)); }
	public void toggleWearFlag(ObjWearFlag f) { wearFlags(wearFlags().toggled(f)); }

	/* affect flags: obj_flags.bitvector (AFF_*), applied to the wearer */
	public Flags<AffectFlag> affectFlags() { return Flags.fromBits(objFlags.bitvector); }
	public void affectFlags(Flags<AffectFlag> f) { objFlags.bitvector = f.bits(); }
	public boolean isAffectFlagged(AffectFlag... f) { return affectFlags().hasAny(f); }
}
