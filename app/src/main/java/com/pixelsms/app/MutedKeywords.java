package com.pixelsms.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

final class MutedKeywords {
    private static final String KEY = "mutedKeywords";
    static final int MAX_LENGTH = 4_000;

    static String get(Context context) {
        return LocalEncryption.readState(prefs(context), KEY, "");
    }

    static boolean set(Context context, String raw) {
        return raw.length() <= MAX_LENGTH && LocalEncryption.writeState(prefs(context), KEY, raw.trim());
    }

    static boolean silences(Context context, String message) {
        try {
            String rules = get(context);
            if (rules.isEmpty()) return false;
            String text = message.toLowerCase(Locale.ROOT);
            for (String line : rules.split("\\R")) {
                String keyword = line.trim();
                if (!keyword.isEmpty() && text.contains(keyword.toLowerCase(Locale.ROOT))) return true;
            }
        } catch (IllegalStateException unavailable) {
            // Preserve ordinary notification delivery if custom preferences are unavailable.
        }
        return false;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("pixel", Context.MODE_PRIVATE);
    }
}
