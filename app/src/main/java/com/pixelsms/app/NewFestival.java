package com.pixelsms.app;

final class NewFestival {
    static final int HOLI = 9, UGADI = 10, GANESH = 11, ONAM = 12, NAVARATRI = 13;
    static final int FIRST_ICON = 17;

    record Art(String name, String accent, String paper, String ink, String mark, int icon) {}

    private static final Art[] ART = {
        new Art("Holi", "#EF508E", "#FFF0F7", "#572042", "🎨", R.drawable.festival_holi),
        new Art("Ugadi", "#77A94C", "#F4FAE7", "#344621", "🌿", R.drawable.festival_ugadi),
        new Art("Ganesh Chaturthi", "#E89549", "#FFF2E5", "#573319", "🪷", R.drawable.festival_ganesh),
        new Art("Onam", "#159C88", "#EAF9F1", "#164A40", "🌼", R.drawable.festival_onam),
        new Art("Shailaputri", "#D5A233", "#FFF7D9", "#523A13", "🐂", R.drawable.festival_shailaputri),
        new Art("Brahmacharini", "#70AA66", "#ECF9E8", "#264B29", "📿", R.drawable.festival_brahmacharini),
        new Art("Chandraghanta", "#8192AE", "#EFF4FB", "#293A56", "🐅", R.drawable.festival_chandraghanta),
        new Art("Kushmanda", "#E98042", "#FFF1E6", "#5A3020", "🦁", R.drawable.festival_kushmanda),
        new Art("Skandamata", "#B2A0D9", "#F6F2FC", "#43345C", "🦁", R.drawable.festival_skandamata),
        new Art("Katyayani", "#DC5169", "#FDEDF1", "#622534", "🦁", R.drawable.festival_katyayani),
        new Art("Kalaratri", "#6979D7", "#EEF0FF", "#2D3363", "🐴", R.drawable.festival_kalaratri),
        new Art("Mahagauri", "#DB73AC", "#FCECF6", "#5E2D4B", "🐂", R.drawable.festival_mahagauri),
        new Art("Siddhidatri", "#57AFA1", "#EAF9F5", "#254D48", "🪷", R.drawable.festival_siddhidatri)
    };

    private static final String[] NAVARATRI_MEANINGS = {"Steadfastness", "Devotion and discipline",
        "Courage", "Creativity", "Care and protection", "Justice", "Fearlessness", "Peace", "Wisdom"};

    static String navaratriCaption(int scene) {
        int day = scene - NAVARATRI;
        return "Navaratri day " + (day + 1) + " · " + NAVARATRI_MEANINGS[day];
    }

    static boolean includes(int scene) { return scene >= HOLI && scene < HOLI + ART.length; }
    static boolean customArt(int scene) {
        return includes(scene) || SeasonalThemes.hasArt(scene) || scene == LunarNewYear.SCENE || WorldThemes.includes(scene);
    }

    static int count() { return ART.length; }
    static Art art(int scene) {
        if (scene == LunarNewYear.SCENE) return LunarNewYear.ART;
        if (WorldThemes.includes(scene)) return WorldThemes.art(scene);
        return SeasonalThemes.hasArt(scene) ? SeasonalThemes.art(scene) : ART[scene - HOLI];
    }
}
