// Original CircleMUD notices, preserved as required by the CircleMUD and DikuMUD licenses (see LICENSE).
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

import static com.dukemud.Structs.*;
import static com.dukemud.Utils.*;

/** Port of CircleMUD 3.1 weather.c. */
public final class Weather {
	private Weather() {}

	/* weather_info is defined in weather.c in C; here it is the same object db.c boots (Db.weather_info) */
	public static WeatherData weatherInfo = Db.weatherInfo;

	public static void weatherAndTime(int mode) {
		anotherHour(mode);
		if (mode != 0)
			weatherChange();
	}

	public static void anotherHour(int mode) {
		TimeInfoData timeInfo = Db.timeInfo;

		timeInfo.hours++;

		if (mode != 0) {
			switch (timeInfo.hours) {
			case 5:
				weatherInfo.sunlight = SUN_RISE;
				Comm.sendToOutdoor("The sun rises in the east.\r\n");
				break;
			case 6:
				weatherInfo.sunlight = SUN_LIGHT;
				Comm.sendToOutdoor("The day has begun.\r\n");
				break;
			case 21:
				weatherInfo.sunlight = SUN_SET;
				Comm.sendToOutdoor("The sun slowly disappears in the west.\r\n");
				break;
			case 22:
				weatherInfo.sunlight = SUN_DARK;
				Comm.sendToOutdoor("The night has begun.\r\n");
				break;
			default:
				break;
			}
		}
		if (timeInfo.hours > 23) {	/* Changed by HHS due to bug ??? */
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
		int diff, change;
		TimeInfoData timeInfo = Db.timeInfo;

		if ((timeInfo.month >= 9) && (timeInfo.month <= 16))
			diff = (weatherInfo.pressure > 985 ? -2 : 2);
		else
			diff = (weatherInfo.pressure > 1015 ? -2 : 2);

		weatherInfo.change += (dice(1, 4) * diff + dice(2, 6) - dice(2, 6));

		weatherInfo.change = Math.min(weatherInfo.change, 12);
		weatherInfo.change = Math.max(weatherInfo.change, -12);

		weatherInfo.pressure += weatherInfo.change;

		weatherInfo.pressure = Math.min(weatherInfo.pressure, 1040);
		weatherInfo.pressure = Math.max(weatherInfo.pressure, 960);

		change = 0;

		switch (weatherInfo.sky) {
		case SKY_CLOUDLESS:
			if (weatherInfo.pressure < 990)
				change = 1;
			else if (weatherInfo.pressure < 1010)
				if (dice(1, 4) == 1)
					change = 1;
			break;
		case SKY_CLOUDY:
			if (weatherInfo.pressure < 970)
				change = 2;
			else if (weatherInfo.pressure < 990) {
				if (dice(1, 4) == 1)
					change = 2;
				else
					change = 0;
			} else if (weatherInfo.pressure > 1030)
				if (dice(1, 4) == 1)
					change = 3;

			break;
		case SKY_RAINING:
			if (weatherInfo.pressure < 970) {
				if (dice(1, 4) == 1)
					change = 4;
				else
					change = 0;
			} else if (weatherInfo.pressure > 1030)
				change = 5;
			else if (weatherInfo.pressure > 1010)
				if (dice(1, 4) == 1)
					change = 5;

			break;
		case SKY_LIGHTNING:
			if (weatherInfo.pressure > 1010)
				change = 6;
			else if (weatherInfo.pressure > 990)
				if (dice(1, 4) == 1)
					change = 6;

			break;
		default:
			change = 0;
			weatherInfo.sky = SKY_CLOUDLESS;
			break;
		}

		switch (change) {
		case 0:
			break;
		case 1:
			Comm.sendToOutdoor("The sky starts to get cloudy.\r\n");
			weatherInfo.sky = SKY_CLOUDY;
			break;
		case 2:
			Comm.sendToOutdoor("It starts to rain.\r\n");
			weatherInfo.sky = SKY_RAINING;
			break;
		case 3:
			Comm.sendToOutdoor("The clouds disappear.\r\n");
			weatherInfo.sky = SKY_CLOUDLESS;
			break;
		case 4:
			Comm.sendToOutdoor("Lightning starts to show in the sky.\r\n");
			weatherInfo.sky = SKY_LIGHTNING;
			break;
		case 5:
			Comm.sendToOutdoor("The rain stops.\r\n");
			weatherInfo.sky = SKY_CLOUDY;
			break;
		case 6:
			Comm.sendToOutdoor("The lightning stops.\r\n");
			weatherInfo.sky = SKY_RAINING;
			break;
		default:
			break;
		}
	}
}
