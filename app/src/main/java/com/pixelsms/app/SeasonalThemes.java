package com.pixelsms.app;

import java.time.LocalDate;

final class SeasonalThemes {
    static final int FIRST = 22, SPRING = 22, SUMMER = 23, MONSOON = 24, AUTUMN = 25, DEW = 26, WINTER = 27;
    static final int FIRST_ICON = 30;

    private static final NewFestival.Art[] ART = {
        new NewFestival.Art("Spring Bloom", "#DE7997", "#FAEDF0", "#452437", "🌸", R.drawable.season_spring),
        new NewFestival.Art("Summer Breeze", "#E89C49", "#FFF2DB", "#4D321D", "☀️", R.drawable.season_summer),
        new NewFestival.Art("Monsoon Mist", "#76B6C4", "#E8F3F4", "#18383F", "💧", R.drawable.season_monsoon),
        new NewFestival.Art("Autumn Leaves", "#DB8752", "#FAEEE1", "#492B22", "🍁", R.drawable.season_autumn),
        new NewFestival.Art("Morning Dew", "#91AB67", "#F0F4DF", "#304028", "🌿", R.drawable.season_dew),
        new NewFestival.Art("Winter Frost", "#8EB9EB", "#EDF5FF", "#253D60", "❄️", R.drawable.season_winter)
    };

    static final String[] REGIONS = {"India · Six seasons", "Northern Hemisphere", "Southern Hemisphere"};
    static final String[] INDIC_NAMES = {"Vasanta", "Grishma", "Varsha", "Sharad", "Hemanta", "Shishira"};

    static boolean includes(int scene) { return scene >= FIRST && scene <= WINTER; }
    static boolean hasArt(int scene) { return includes(scene); }
    static NewFestival.Art art(int scene) { return ART[scene - FIRST]; }

    static int current(LocalDate date, int region) {
        int month = date.getMonthValue();
        if (region == 0) return switch (month) {
            case 1, 2 -> WINTER;
            case 3, 4 -> SPRING;
            case 5, 6 -> SUMMER;
            case 7, 8 -> MONSOON;
            case 9, 10 -> AUTUMN;
            default -> DEW;
        };
        if (region == 2) month = (month + 5) % 12 + 1;
        return switch (month) {
            case 3, 4, 5 -> SPRING;
            case 6, 7, 8 -> SUMMER;
            case 9, 10, 11 -> AUTUMN;
            default -> WINTER;
        };
    }
}
