package com.pixelsms.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;

public final class FestivalReceiver extends BroadcastReceiver {
    private static final String[] ALIASES = {".Pixel", ".Midnight", ".Diwali", ".Christmas", ".Sankranthi",
        ".Opal", ".Bhogi", ".Kanuma", ".Sakura", ".DiwaliDiyas", ".SankranthiHarvest",
        ".KanumaCattle", ".SankranthiKites", ".ChristmasSnowman", ".SakuraCollection", ".Holi", ".Halloween",
        ".Festival_holi", ".Festival_ugadi", ".Festival_ganesh", ".Festival_onam", ".Festival_shailaputri", ".Festival_brahmacharini", ".Festival_chandraghanta", ".Festival_kushmanda", ".Festival_skandamata", ".Festival_katyayani", ".Festival_kalaratri", ".Festival_mahagauri", ".Festival_siddhidatri",
        ".Season_spring", ".Season_summer", ".Season_monsoon", ".Season_autumn", ".Season_dew", ".Season_winter",
        ".JapaneseShrine", ".TimelineBridge", ".Manga" };

    @Override public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("pixel", Context.MODE_PRIVATE);
        refresh(context, prefs);
    }

    static int scene(SharedPreferences prefs, LocalDate day) {
        int manual = prefs.getInt("scene", 1);
        if (manual != LunarNewYear.SCENE && !WorldThemes.includes(manual) &&
                (manual < 0 || manual > SeasonalThemes.WINTER)) manual = featuredScene(prefs);
        if (day.toString().equals(prefs.getString("festivalOverrideDay", ""))) return manual;
        int festival = prefs.getBoolean("autoFestival", true) ? FestivalCalendar.festivalOn(day) : -1;
        if (festival >= 0) return festival;
        if (prefs.getBoolean("autoSeason", false)) {
            return SeasonalThemes.current(day, prefs.getInt("seasonRegion", 0));
        }
        return manual;
    }

    static int featuredScene(SharedPreferences prefs) {
        int scene = prefs.getInt("featuredScene", 1);
        return scene >= 0 && scene < 3 ? scene : 1;
    }

    static int icon(SharedPreferences prefs, int scene) {
        int override = prefs.getInt("iconOverride", -1);
        if (override >= 0 && override < ALIASES.length) return override;
        if (SeasonalThemes.includes(scene)) return SeasonalThemes.FIRST_ICON + scene - SeasonalThemes.FIRST;
        if (NewFestival.includes(scene)) return NewFestival.FIRST_ICON + scene - NewFestival.HOLI;
        return switch (scene) {
            case 2 -> 8;
            case FestivalCalendar.DIWALI -> 2;
            case FestivalCalendar.CHRISTMAS -> 3;
            case FestivalCalendar.SANKRANTHI -> 4;
            case FestivalCalendar.BHOGI -> 6;
            case FestivalCalendar.KANUMA -> 7;
            case FestivalCalendar.HALLOWEEN -> 16;
            case WorldThemes.JAPANESE_SHRINE -> ShrineScene.LAUNCHER_ICON;
            case WorldThemes.OLD_LONDON -> ShrineScene.LAUNCHER_ICON + 1;
            case WorldThemes.MANGA -> ShrineScene.LAUNCHER_ICON + 2;
            default -> prefs.getInt("baseIcon", prefs.getBoolean("midnight", false) ? 1 : 0);
        };
    }

    static synchronized void refresh(Context context, SharedPreferences prefs) {
        LocalDate today = LocalDate.now();
        updateIcon(context, icon(prefs, scene(prefs, today)));
        AlarmManager manager = context.getSystemService(AlarmManager.class);
        if (manager == null) return;
        PendingIntent operation = PendingIntent.getBroadcast(context, 0, new Intent(context, FestivalReceiver.class),
            PendingIntent.FLAG_IMMUTABLE);
        if (!prefs.getBoolean("autoFestival", true) && !prefs.getBoolean("autoSeason", false)) {
            manager.cancel(operation);
            return;
        }
        LocalDate change = prefs.getBoolean("autoSeason", false) || today.toString().equals(prefs.getString("festivalOverrideDay", ""))
            ? today.plusDays(1) : FestivalCalendar.nextChange(today);
        long next = change.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        manager.set(AlarmManager.RTC, next, operation);
    }

    static void updateIcon(Context context, int keep) {
        PackageManager manager = context.getPackageManager();
        int flags = PackageManager.DONT_KILL_APP;
        if (Build.VERSION.SDK_INT >= 33) {
            var updates = new ArrayList<PackageManager.ComponentEnabledSetting>();
            for (int i = 0; i < ALIASES.length; i++) {
                ComponentName component = new ComponentName(context, FestivalReceiver.class.getPackage().getName() + ALIASES[i]);
                int state = enabledState(i == keep);
                if (manager.getComponentEnabledSetting(component) != state) {
                    updates.add(new PackageManager.ComponentEnabledSetting(component, state, flags));
                }
            }
            if (!updates.isEmpty()) manager.setComponentEnabledSettings(updates);
        } else {
            for (int i = 0; i < ALIASES.length; i++) {
                int index = (keep + i) % ALIASES.length;
                ComponentName component = new ComponentName(context, FestivalReceiver.class.getPackage().getName() + ALIASES[index]);
                int state = enabledState(index == keep);
                if (manager.getComponentEnabledSetting(component) != state) manager.setComponentEnabledSetting(component, state, flags);
            }
        }
    }

    private static int enabledState(boolean enabled) {
        return enabled ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
    }
}
