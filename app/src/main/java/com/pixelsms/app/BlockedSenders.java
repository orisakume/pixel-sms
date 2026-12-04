package com.pixelsms.app;

import android.content.Context;
import android.telephony.PhoneNumberUtils;
import java.util.Locale;

final class BlockedSenders {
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

    static String key(String sender) {
        return sender.matches("[+0-9() .-]+") ? PhoneNumberUtils.normalizeNumber(sender).replaceFirst("^\\+", "") :
            sender.trim().toUpperCase(Locale.ROOT);
    }
}
