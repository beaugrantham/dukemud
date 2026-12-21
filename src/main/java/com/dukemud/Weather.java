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

  public static void weatherAndTime(boolean mode) {
    anotherHour(mode);
    if (mode) {
      weatherChange();
    }
  }

  public static void anotherHour(boolean mode) {
    TimeInfoData timeInfo = game.timeInfo;

    timeInfo.setHours(timeInfo.getHours() + 1);

    if (mode) {
      switch (timeInfo.getHours()) {
        case 5:
          game.weatherInfo.setSunlight(Sunlight.RISE);
          Comm.sendToOutdoor("The sun rises in the east.\r\n");
          break;
        case 6:
          game.weatherInfo.setSunlight(Sunlight.LIGHT);
          Comm.sendToOutdoor("The day has begun.\r\n");
          break;
        case 21:
          game.weatherInfo.setSunlight(Sunlight.SET);
          Comm.sendToOutdoor("The sun slowly disappears in the west.\r\n");
          break;
        case 22:
          game.weatherInfo.setSunlight(Sunlight.DARK);
          Comm.sendToOutdoor("The night has begun.\r\n");
          break;
        default:
          break;
      }
    }
    if (timeInfo.getHours() > 23) {
      /* Changed by HHS due to bug ??? */
      timeInfo.setHours(timeInfo.getHours() - 24);
      timeInfo.setDay(timeInfo.getDay() + 1);

      if (timeInfo.getDay() > 34) {
        timeInfo.setDay(0);
        timeInfo.setMonth(timeInfo.getMonth() + 1);

        if (timeInfo.getMonth() > 16) {
          timeInfo.setMonth(0);
          timeInfo.setYear(timeInfo.getYear() + 1);
        }
      }
    }
  }

  public static void weatherChange() {
    int diff;
    int change;
    TimeInfoData timeInfo = game.timeInfo;

    if ((timeInfo.getMonth() >= 9) && (timeInfo.getMonth() <= 16)) {
      diff = (game.weatherInfo.getPressure() > 985 ? -2 : 2);
    } else {
      diff = (game.weatherInfo.getPressure() > 1015 ? -2 : 2);
    }

    game.weatherInfo.setChange(
        game.weatherInfo.getChange() + (dice(1, 4) * diff + dice(2, 6) - dice(2, 6)));

    game.weatherInfo.setChange(Math.min(game.weatherInfo.getChange(), 12));
    game.weatherInfo.setChange(Math.max(game.weatherInfo.getChange(), -12));

    game.weatherInfo.setPressure(game.weatherInfo.getPressure() + game.weatherInfo.getChange());

    game.weatherInfo.setPressure(Math.min(game.weatherInfo.getPressure(), 1040));
    game.weatherInfo.setPressure(Math.max(game.weatherInfo.getPressure(), 960));

    change = 0;

    switch (game.weatherInfo.getSky()) {
      case CLOUDLESS:
        if (game.weatherInfo.getPressure() < 990) {
          change = 1;
        } else if (game.weatherInfo.getPressure() < 1010) {
          if (dice(1, 4) == 1) {
            change = 1;
          }
        }
        break;
      case CLOUDY:
        if (game.weatherInfo.getPressure() < 970) {
          change = 2;
        } else if (game.weatherInfo.getPressure() < 990) {
          if (dice(1, 4) == 1) {
            change = 2;
          } else {
            change = 0;
          }
        } else if (game.weatherInfo.getPressure() > 1030) {
          if (dice(1, 4) == 1) {
            change = 3;
          }
        }

        break;
      case RAINING:
        if (game.weatherInfo.getPressure() < 970) {
          if (dice(1, 4) == 1) {
            change = 4;
          } else {
            change = 0;
          }
        } else if (game.weatherInfo.getPressure() > 1030) {
          change = 5;
        } else if (game.weatherInfo.getPressure() > 1010) {
          if (dice(1, 4) == 1) {
            change = 5;
          }
        }

        break;
      case LIGHTNING:
        if (game.weatherInfo.getPressure() > 1010) {
          change = 6;
        } else if (game.weatherInfo.getPressure() > 990) {
          if (dice(1, 4) == 1) {
            change = 6;
          }
        }

        break;
      default:
        change = 0;
        game.weatherInfo.setSky(Sky.CLOUDLESS);
        break;
    }

    switch (change) {
      case 0:
        break;
      case 1:
        Comm.sendToOutdoor("The sky starts to get cloudy.\r\n");
        game.weatherInfo.setSky(Sky.CLOUDY);
        break;
      case 2:
        Comm.sendToOutdoor("It starts to rain.\r\n");
        game.weatherInfo.setSky(Sky.RAINING);
        break;
      case 3:
        Comm.sendToOutdoor("The clouds disappear.\r\n");
        game.weatherInfo.setSky(Sky.CLOUDLESS);
        break;
      case 4:
        Comm.sendToOutdoor("Lightning starts to show in the sky.\r\n");
        game.weatherInfo.setSky(Sky.LIGHTNING);
        break;
      case 5:
        Comm.sendToOutdoor("The rain stops.\r\n");
        game.weatherInfo.setSky(Sky.CLOUDY);
        break;
      case 6:
        Comm.sendToOutdoor("The lightning stops.\r\n");
        game.weatherInfo.setSky(Sky.RAINING);
        break;
      default:
        break;
    }
  }
}
