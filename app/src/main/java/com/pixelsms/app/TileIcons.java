package com.pixelsms.app;

final class TileIcons {
    // Keep the individual hues while darkening the pale strokes for light surfaces.
    static final android.graphics.ColorMatrixColorFilter LIGHT_CONTRAST =
        new android.graphics.ColorMatrixColorFilter(new float[]{
            .48f, 0, 0, 0, 0,
            0, .48f, 0, 0, 0,
            0, 0, .52f, 0, 0,
            0, 0, 0, 1, 0
        });

    private TileIcons() {}

    static int forTitle(String title) {
        return switch (title) {
            case "Private conversations" -> R.drawable.tile_private;
            case "Mark all as read" -> R.drawable.tile_read_all;
            case "Select conversations" -> R.drawable.tile_select;
            case "Archived" -> R.drawable.tile_archive;
            case "Starred messages" -> R.drawable.tile_star;
            case "Spam & blocked" -> R.drawable.tile_spam_block;
            case "Scheduled messages", "Scheduled SMS", "Schedule SMS" -> R.drawable.tile_schedule;
            case "Recently deleted", "Move to recently deleted", "Delete permanently", "Delete selected", "Delete message" -> R.drawable.tile_trash;
            case "Mark as read" -> R.drawable.tile_read;
            case "Archive", "Unarchive" -> R.drawable.tile_archive_action;
            case "Pin", "Unpin", "Pin conversation", "Unpin conversation" -> R.drawable.tile_pin;
            case "Add to favorites", "Remove from favorites" -> R.drawable.tile_favorite;
            case "Full background" -> R.drawable.tile_background;
            case "Liquid glass dock" -> R.drawable.tile_glass;
            case "Animations", "Dock animations", "Animated theme effects" -> R.drawable.tile_motion;
            case "Haptic feedback" -> R.drawable.tile_haptic;
            case "Screen privacy", "App permissions" -> R.drawable.tile_privacy;
            case "OTP auto-delete after 24 hours" -> R.drawable.tile_otp;
            case "App icon" -> R.drawable.tile_app_icon;
            case "App lock" -> R.drawable.tile_lock;
            case "Pixel Shield" -> R.drawable.tile_shield;
            case "SMS Security & TRAI India" -> R.drawable.tile_trai;
            case "App language" -> R.drawable.tile_language;
            case "Customization", "Quick Settings" -> R.drawable.tile_customization;
            case "SMS backup and restore" -> R.drawable.tile_backup;
            case "Export encrypted SMS" -> R.drawable.tile_export_secure;
            case "Export SMS" -> R.drawable.tile_export;
            case "Restore encrypted SMS" -> R.drawable.tile_restore_secure;
            case "Restore SMS", "Restore selected", "Restore" -> R.drawable.tile_restore;
            case "Automatic spam detection" -> R.drawable.tile_detect;
            case "Spam" -> R.drawable.tile_spam;
            case "Muted keywords", "Save muted keywords" -> R.drawable.tile_keywords;
            case "Sender blocking rules", "Block unknown numbers", "Save sender prefixes", "Block sender", "Unblock sender" -> R.drawable.tile_sender_rules;
            case "Report spam or fraud", "Sanchar Saathi · Chakshu", "National Cyber Crime Reporting Portal", "Open 1930 in Phone", "Draft spam report to 1909" -> R.drawable.tile_report;
            case "Blocked" -> R.drawable.tile_blocked;
            case "Enable Pixel Identity" -> R.drawable.tile_fingerprint;
            case "Show message categories", "Category" -> R.drawable.tile_categories;
            case "Recognize business names" -> R.drawable.tile_business;
            case "Understanding TRAI headers", "Learn more about TRAI" -> R.drawable.tile_headers;
            case "Sender identity database", "Registered SMS headers database" -> R.drawable.tile_database;
            case "Check for database updates" -> R.drawable.tile_update;
            case "Privacy and security", "Privacy policy" -> R.drawable.tile_protect;
            case "Official TRAI resources", "TRAI India", "Header Information Portal", "Open Header Information Portal", "Official gov.sg SMS guide", "View sender ID source" -> R.drawable.tile_external;
            case "Colors", "Custom accent", "Apply color" -> R.drawable.tile_colors;
            case "Material You" -> R.drawable.tile_material;
            case "Automatic Themes", "Automatic seasons", "Automatic festivals", "Resume automatic themes", "Seasonal region" -> R.drawable.tile_auto_themes;
            case "Community theme" -> R.drawable.tile_community;
            case "Classic", "App themes" -> R.drawable.tile_classic;
            case "App wallpaper", "Custom app wallpaper", "Choose a photo", "Replace photo", "Use theme wallpaper", "Conversation wallpaper", "Follow app theme" -> R.drawable.tile_wallpaper;
            case "System", "Appearance", "Open Android app settings" -> R.drawable.tile_system;
            case "Light" -> R.drawable.tile_light;
            case "Dark" -> R.drawable.tile_dark;
            case "AMOLED" -> R.drawable.tile_amoled;
            case "PIN, pattern or password" -> R.drawable.tile_pin_lock;
            case "Fingerprint" -> R.drawable.tile_bio;
            case "Interface language", "Keyboard languages" -> R.drawable.tile_interface;
            case "Translate messages to", "Translate message", "Translate with Google", "Use device translator" -> R.drawable.tile_translate;
            case "Translation packs" -> R.drawable.tile_packs;
            case "Translate with Google automatically" -> R.drawable.tile_auto_translate;
            case "Translation information", "About Pixel SMS", "Font licenses", "Singapore Sender ID Registry" -> R.drawable.tile_info;
            default -> 0;
        };
    }
}
