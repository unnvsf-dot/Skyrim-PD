package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

public class SurvivalSystem implements Bundlable {

    public int day = 1;
    public int hour = 8;
    public int minute = 0;

    public float hunger = 0f;
    public float thirst = 0f;
    public float fatigue = 0f;
    public float warmth = 100f;

    public boolean isNight() {
        return hour >= 21 || hour < 6;
    }

    public void onTurnsPassed(int turns, int biomeBaseTemp) {
        minute += turns;
        while (minute >= 60) {
            minute -= 60;
            hour++;
            if (hour >= 24) {
                hour = 0;
                day++;
            }
        }
        hunger = Math.min(100f, hunger + turns * 0.04f);
        thirst = Math.min(100f, thirst + turns * 0.06f);
        fatigue = Math.min(100f, fatigue + turns * 0.03f);

        int effectiveTemp = biomeBaseTemp + (isNight() ? -10 : 0);
        if (effectiveTemp < 0) {
            warmth = Math.max(0f, warmth - turns * 0.08f);
        } else {
            warmth = Math.min(100f, warmth + turns * 0.05f);
        }
    }

    public void advanceHours(int hours, int biomeBaseTemp) {
        onTurnsPassed(hours * 60, biomeBaseTemp);
    }

    public void sleep(int hours, boolean nearFireOrBed, int biomeBaseTemp) {
        advanceHours(hours, biomeBaseTemp);
        fatigue = Math.max(0f, fatigue - hours * 14f);
        if (nearFireOrBed) warmth = 100f;
    }

    public String getFormattedTime() {
        return String.format("День %d, %02d:%02d%s", day, hour, minute, isNight() ? " (Ночь)" : "");
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("day", day);
        bundle.put("hour", hour);
        bundle.put("minute", minute);
        bundle.put("hunger", hunger);
        bundle.put("thirst", thirst);
        bundle.put("fatigue", fatigue);
        bundle.put("warmth", warmth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        day = bundle.getInt("day");
        hour = bundle.getInt("hour");
        minute = bundle.getInt("minute");
        hunger = bundle.getFloat("hunger");
        thirst = bundle.getFloat("thirst");
        fatigue = bundle.getFloat("fatigue");
        warmth = bundle.getFloat("warmth");
    }
}
