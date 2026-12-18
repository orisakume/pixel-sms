package com.pixelsms.app;

import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.PhoneNumberUtils;
import java.util.Locale;

final class BlockedSenders {
    static final String PREFIXES = "blockedPrefixes";
    static final String UNKNOWN = "blockUnknownSenders";

    static boolean contains(Context context, String sender) {
        return !sender.isBlank() && context.getSharedPreferences("blocked_sms", Context.MODE_PRIVATE)
            .getBoolean(key(sender), false);
    }

    static void set(Context context, String sender, boolean blocked) {
        var editor = context.getSharedPreferences("blocked_sms", Context.MODE_PRIVATE).edit();
        if (blocked) editor.putBoolean(key(sender), true);
        else editor.remove(key(sender));
        editor.apply();
    }

    static java.util.Set<String> entries(Context context) {
        return new java.util.TreeSet<>(context.getSharedPreferences("blocked_sms", Context.MODE_PRIVATE)
            .getAll().keySet());
    }

    static boolean matchesPrefix(Context context, String sender) {
        String candidate = key(sender);
        String prefixes = context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getString(PREFIXES, "");
        for (String prefix : prefixes.split("\\R")) {
            String normalized = key(prefix);
            if (!normalized.isEmpty() && candidate.startsWith(normalized)) return true;
        }
        return false;
    }

    static boolean blocksUnknown(Context context, String sender) {
        return key(sender).matches("[0-9]{3,20}") &&
            context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED &&
            context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getBoolean(UNKNOWN, false);
    }

    static String key(String sender) {
        return sender.matches("[+0-9() .-]+") ? PhoneNumberUtils.normalizeNumber(sender).replaceFirst("^\\+", "") :
            sender.trim().toUpperCase(Locale.ROOT);
    }
}
