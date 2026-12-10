package com.pixelsms.app;

import android.content.Context;

final class PrivateSenders {
    static boolean contains(Context context, String sender) {
        return !sender.isBlank() && context.getSharedPreferences("private_sms", Context.MODE_PRIVATE)
            .getBoolean(BlockedSenders.key(sender), false);
    }

    static void set(Context context, String sender, boolean enabled) {
        var editor = context.getSharedPreferences("private_sms", Context.MODE_PRIVATE).edit();
        String key = BlockedSenders.key(sender);
        if (enabled) editor.putBoolean(key, true);
        else editor.remove(key);
        editor.apply();
    }
}
