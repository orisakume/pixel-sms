package com.pixelsms.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.util.LruCache;
import android.widget.ImageView;

/** Semantic action art shared across locale, wallpaper, and appearance modes. */
final class ActionIcons {
    private static final int ART_SIZE = 84;
    private record GlassArt(int resource, int highlight, int color, int shade) {}
    private static final LruCache<GlassArt, Bitmap> GLASS_ART = new LruCache<>(48);

    private ActionIcons() {}

    static int resource(String title) {
        return switch (title) {
            case "Appearance", "System" -> R.drawable.action_appearance;
            case "Light" -> R.drawable.action_light;
            case "Dark" -> R.drawable.action_dark;
            case "AMOLED" -> R.drawable.action_amoled;
            case "Fonts", "Serif", "Mono", "Custom", "Font licenses", "Keyboard languages" -> R.drawable.action_font;
            case "App icon", "Follow theme" -> R.drawable.action_app_icon;
            case "App lock", "PIN, pattern or password", "Lock after leaving the app", "Turn off app lock" -> R.drawable.action_lock;
            case "Pixel Shield" -> R.drawable.action_shield;
            case "SMS Security & TRAI India", "Singapore Sender ID Registry", "Enable Pixel Identity", "Recognize business names", "Understanding TRAI headers", "Official TRAI resources", "TRAI India", "Header Information Portal", "Open Header Information Portal", "Official gov.sg SMS guide", "Learn more about TRAI" -> R.drawable.action_identity;
            case "App language", "Interface language" -> R.drawable.action_language;
            case "Translate messages to", "Translate with Google automatically", "Translation information", "Google Translation documentation" -> R.drawable.action_translate;
            case "Translation packs" -> R.drawable.action_packs;
            case "Customization", "Open Android app settings", "App permissions", "Show message categories" -> R.drawable.action_sliders;
            case "Scheduled SMS", "Scheduled messages", "Snooze notifications", "End snooze" -> R.drawable.action_scheduled;
            case "SMS backup and restore" -> R.drawable.action_backup;
            case "Recently deleted" -> R.drawable.action_trash;
            case "About Pixel SMS", "View sender ID source" -> R.drawable.action_info;
            case "Quick Settings" -> R.drawable.action_quick;
            case "Classic", "App themes" -> R.drawable.action_classic;
            case "App wallpaper", "Custom app wallpaper", "Replace photo", "Choose a photo", "Use theme wallpaper", "Use saved photo", "Full background" -> R.drawable.action_wallpaper;
            case "Colors", "Color palettes", "Custom accent", "Apply color" -> R.drawable.action_palette;
            case "Material You" -> R.drawable.action_material;
            case "Automatic Themes", "Automatic festivals" -> R.drawable.action_calendar;
            case "Community theme" -> R.drawable.action_community;
            case "Automatic seasons" -> R.drawable.action_season;
            case "Animations", "Dock animations", "Animated theme effects" -> R.drawable.action_motion;
            case "Seasonal region" -> R.drawable.action_region;
            case "End festival theme", "Resume automatic themes", "Retry", "Check for database updates" -> R.drawable.action_reset;
            case "Liquid glass dock" -> R.drawable.action_dock;
            case "Haptic feedback" -> R.drawable.action_haptic;
            case "Screen privacy", "Privacy policy", "Privacy and security", "Notification previews" -> R.drawable.action_privacy;
            case "OTP auto-delete after 24 hours", "Regular OTP auto-delete after 24 hours" -> R.drawable.action_otp;
            case "Fingerprint" -> R.drawable.action_fingerprint;
            case "Export SMS", "Export encrypted SMS" -> R.drawable.action_export;
            case "Restore SMS", "Restore encrypted SMS" -> R.drawable.action_import;
            case "Muted keywords", "Save muted keywords" -> R.drawable.action_bell;
            case "Sender identity database", "Registered SMS headers database" -> R.drawable.action_database;
            case "Blocked", "Block unknown numbers", "Sender blocking rules", "Save sender prefixes" -> R.drawable.action_block;
            case "Spam", "Report spam or fraud", "Report spam and unwanted messages", "Open 1930 in Phone", "Sanchar Saathi · Chakshu", "National Cyber Crime Reporting Portal", "Draft spam report to 1909" -> R.drawable.action_warning;
            default -> 0;
        };
    }

    static ImageView create(Context context, String title, int ink, int accent,
                            boolean dark, boolean amoled, boolean selected) {
        int artwork = resource(title);
        if (artwork == 0) throw new IllegalArgumentException("Unknown action icon");
        int surface = selected ? Color.rgb(244, 237, 255) :
            amoled ? Color.rgb(18, 22, 31) :
            dark ? Color.rgb(41, 45, 59) : Color.rgb(237, 240, 250);
        boolean paleSurface = selected || !dark;
        int base = paleSurface ? Color.rgb(31, 43, 76) : ink;
        int foreground = readable(blend(base, accent, .42f), surface, base);
        int highlight = readable(blend(foreground, paleSurface ? accent : Color.WHITE, .44f), surface, base);
        int shade = readable(blend(foreground, paleSurface ? base : accent, .45f), surface, base);
        GlassArt key = new GlassArt(artwork, highlight, foreground, shade);
        Bitmap art = GLASS_ART.get(key);
        if (art == null) {
            art = Bitmap.createBitmap(ART_SIZE, ART_SIZE, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(art);
            var vector = context.getDrawable(artwork);
            vector.setBounds(0, 0, ART_SIZE, ART_SIZE);
            vector.draw(canvas);
            Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG);
            glass.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            glass.setShader(new LinearGradient(8, 6, 71, 79,
                new int[]{highlight, foreground, highlight, shade},
                new float[]{0f, .47f, .59f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, ART_SIZE, ART_SIZE, glass);
            GLASS_ART.put(key, art);
        }
        ImageView image = new ImageView(context);
        image.setImageBitmap(art);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return image;
    }

    private static int readable(int tone, int surface, int base) {
        if (contrast(tone, surface) >= 3.5) return tone;
        int adjusted = blend(tone, base, .58f);
        if (contrast(adjusted, surface) >= 3.5) return adjusted;
        return contrast(Color.WHITE, surface) > contrast(Color.BLACK, surface) ? Color.WHITE : Color.BLACK;
    }

    private static int blend(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),
            Math.round(Color.green(a)*(1-t)+Color.green(b)*t),
            Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));
    }

    private static double contrast(int a, int b) {
        double x = Color.luminance(a), y = Color.luminance(b);
        return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
    }
}
