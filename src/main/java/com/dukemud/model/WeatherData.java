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

import com.dukemud.type.Sky;
import com.dukemud.type.Sunlight;

public class WeatherData {
  private int pressure; /* How is the pressure ( Mb ) */
  private int change; /* How fast and what way does it change. */
  private Sky sky = Sky.CLOUDLESS; /* How is the sky. */
  private Sunlight sunlight = Sunlight.DARK; /* And how much sun. */

  public int getPressure() {
    return pressure;
  }

  public void setPressure(int value) {
    pressure = value;
  }

  public int getChange() {
    return change;
  }

  public void setChange(int value) {
    change = value;
  }

  public Sky getSky() {
    return sky;
  }

  public void setSky(Sky value) {
    sky = value;
  }

  public Sunlight getSunlight() {
    return sunlight;
  }

  public void setSunlight(Sunlight value) {
    sunlight = value;
  }
}
