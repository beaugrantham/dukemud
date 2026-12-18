// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see
// LICENSE).
// This file is a Java port of the CircleMUD 3.1 source file(s): weather.c
// and remains subject to the CircleMUD and DikuMUD licenses.
//
// /* ************************************************************************
// *   File: weather.c                                     Part of CircleMUD *
// *  Usage: functions handling time and the weather                         *
// *                                                                         *
// *  All rights reserved.  See license.doc for complete information.        *
// *                                                                         *
// *  Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University *
// *  CircleMUD is based on DikuMUD, Copyright (C) 1990, 1991.               *
// ************************************************************************ */
//

package com.dukemud;

import static com.dukemud.Game.game;
import static com.dukemud.Utils.dice;

import com.dukemud.Structs.TimeInfoData;
import com.dukemud.type.Sky;
import com.dukemud.type.Sunlight;

/** Port of CircleMUD 3.1 weather.c. */
public final class Weather {
  private Weather() {}

  /* weather_info is defined in weather.c in C; here it is GameState.weatherInfo (db.c boots it) */

  public static void weatherAndTime(int mode) {
    anotherHour(mode);
    if (mode != 0) {
      weatherChange();
    }
  }

  public static void anotherHour(int mode) {
    TimeInfoData timeInfo = game.timeInfo;

    timeInfo.hours++;

    if (mode != 0) {
      switch (timeInfo.hours) {
        case 5:
          game.weatherInfo.sunlight = Sunlight.RISE;
          Comm.sendToOutdoor("The sun rises in the east.\r\n");
          break;
        case 6:
          game.weatherInfo.sunlight = Sunlight.LIGHT;
          Comm.sendToOutdoor("The day has begun.\r\n");
          break;
        case 21:
          game.weatherInfo.sunlight = Sunlight.SET;
          Comm.sendToOutdoor("The sun slowly disappears in the west.\r\n");
          break;
        case 22:
          game.weatherInfo.sunlight = Sunlight.DARK;
          Comm.sendToOutdoor("The night has begun.\r\n");
          break;
        default:
          break;
      }
    }
    if (timeInfo.hours > 23) {
      /* Changed by HHS due to bug ??? */
      timeInfo.hours -= 24;
      timeInfo.day++;

      if (timeInfo.day > 34) {
        timeInfo.day = 0;
        timeInfo.month++;

        if (timeInfo.month > 16) {
          timeInfo.month = 0;
          timeInfo.year++;
        }
      }
    }
  }

  public static void weatherChange() {
    int diff;
    int change;
    TimeInfoData timeInfo = game.timeInfo;

    if ((timeInfo.month >= 9) && (timeInfo.month <= 16)) {
      diff = (game.weatherInfo.pressure > 985 ? -2 : 2);
    } else {
      diff = (game.weatherInfo.pressure > 1015 ? -2 : 2);
    }

    game.weatherInfo.change += (dice(1, 4) * diff + dice(2, 6) - dice(2, 6));

    game.weatherInfo.change = Math.min(game.weatherInfo.change, 12);
    game.weatherInfo.change = Math.max(game.weatherInfo.change, -12);

    game.weatherInfo.pressure += game.weatherInfo.change;

    game.weatherInfo.pressure = Math.min(game.weatherInfo.pressure, 1040);
    game.weatherInfo.pressure = Math.max(game.weatherInfo.pressure, 960);

    change = 0;

    switch (game.weatherInfo.sky) {
      case CLOUDLESS:
        if (game.weatherInfo.pressure < 990) {
          change = 1;
        } else if (game.weatherInfo.pressure < 1010) {
          if (dice(1, 4) == 1) {
            change = 1;
          }
        }
        break;
      case CLOUDY:
        if (game.weatherInfo.pressure < 970) {
          change = 2;
        } else if (game.weatherInfo.pressure < 990) {
          if (dice(1, 4) == 1) {
            change = 2;
          } else {
            change = 0;
          }
        } else if (game.weatherInfo.pressure > 1030) {
          if (dice(1, 4) == 1) {
            change = 3;
          }
        }

        break;
      case RAINING:
        if (game.weatherInfo.pressure < 970) {
          if (dice(1, 4) == 1) {
            change = 4;
          } else {
            change = 0;
          }
        } else if (game.weatherInfo.pressure > 1030) {
          change = 5;
        } else if (game.weatherInfo.pressure > 1010) {
          if (dice(1, 4) == 1) {
            change = 5;
          }
        }

        break;
      case LIGHTNING:
        if (game.weatherInfo.pressure > 1010) {
          change = 6;
        } else if (game.weatherInfo.pressure > 990) {
          if (dice(1, 4) == 1) {
            change = 6;
          }
        }

        break;
      default:
        change = 0;
        game.weatherInfo.sky = Sky.CLOUDLESS;
        break;
    }

    switch (change) {
      case 0:
        break;
      case 1:
        Comm.sendToOutdoor("The sky starts to get cloudy.\r\n");
        game.weatherInfo.sky = Sky.CLOUDY;
        break;
      case 2:
        Comm.sendToOutdoor("It starts to rain.\r\n");
        game.weatherInfo.sky = Sky.RAINING;
        break;
      case 3:
        Comm.sendToOutdoor("The clouds disappear.\r\n");
        game.weatherInfo.sky = Sky.CLOUDLESS;
        break;
      case 4:
        Comm.sendToOutdoor("Lightning starts to show in the sky.\r\n");
        game.weatherInfo.sky = Sky.LIGHTNING;
        break;
      case 5:
        Comm.sendToOutdoor("The rain stops.\r\n");
        game.weatherInfo.sky = Sky.CLOUDY;
        break;
      case 6:
        Comm.sendToOutdoor("The lightning stops.\r\n");
        game.weatherInfo.sky = Sky.RAINING;
        break;
      default:
        break;
    }
  }
}
