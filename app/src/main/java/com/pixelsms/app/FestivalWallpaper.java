package com.pixelsms.app;

import android.graphics.ColorMatrixColorFilter;

/** Original festival illustrations, shared between previews and conversation backgrounds.
 *  One compressed image per festival keeps all three appearance modes lightweight. */
final class FestivalWallpaper {
    private FestivalWallpaper() {}

    static int resource(int scene) {
        return switch (scene) {
            case 2 -> R.drawable.wallpaper_fest_hanami;
            case FestivalCalendar.DIWALI -> R.drawable.wallpaper_fest_diwali;
            case FestivalCalendar.CHRISTMAS -> R.drawable.wallpaper_fest_christmas;
            case FestivalCalendar.SANKRANTHI -> R.drawable.wallpaper_fest_sankranthi;
            case FestivalCalendar.BHOGI -> R.drawable.wallpaper_fest_bhogi;
            case FestivalCalendar.KANUMA -> R.drawable.wallpaper_fest_kanuma;
            case FestivalCalendar.HALLOWEEN -> R.drawable.wallpaper_fest_halloween;
            case NewFestival.HOLI -> R.drawable.wallpaper_fest_holi;
            case NewFestival.UGADI -> R.drawable.wallpaper_fest_ugadi;
            case NewFestival.GANESH -> R.drawable.wallpaper_fest_ganesh;
            case NewFestival.ONAM -> R.drawable.wallpaper_fest_onam;
            case NewFestival.NAVARATRI -> R.drawable.wallpaper_fest_nav01;
            case NewFestival.NAVARATRI + 1 -> R.drawable.wallpaper_fest_nav02;
            case NewFestival.NAVARATRI + 2 -> R.drawable.wallpaper_fest_nav03;
            case NewFestival.NAVARATRI + 3 -> R.drawable.wallpaper_fest_nav04;
            case NewFestival.NAVARATRI + 4 -> R.drawable.wallpaper_fest_nav05;
            case NewFestival.NAVARATRI + 5 -> R.drawable.wallpaper_fest_nav06;
            case NewFestival.NAVARATRI + 6 -> R.drawable.wallpaper_fest_nav07;
            case NewFestival.NAVARATRI + 7 -> R.drawable.wallpaper_fest_nav08;
            case NewFestival.NAVARATRI + 8 -> R.drawable.wallpaper_fest_nav09;
            case LunarNewYear.SCENE -> R.drawable.wallpaper_fest_lunar;
            case WorldThemes.YI_PENG -> R.drawable.wallpaper_fest_yipeng;
            case WorldThemes.MID_AUTUMN -> R.drawable.wallpaper_fest_midautumn;
            default -> 0;
        };
    }

    static ColorMatrixColorFilter modeFilter(boolean light, boolean amoled) {
        float scale = light ? .94f : amoled ? .80f : .90f;
        float lift = light ? 12 : 0;
        return new ColorMatrixColorFilter(new float[]{
            scale, 0, 0, 0, lift,
            0, scale, 0, 0, lift,
            0, 0, scale, 0, lift,
            0, 0, 0, 1, 0});
    }

    static int marginColor(boolean light, boolean amoled) {
        return light ? 0xffe4dfe5 : amoled ? 0xff000000 : 0xff14131a;
    }

}
