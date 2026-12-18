package com.pixelsms.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;

final class PrivateSenders {
    private static final String RECORD = "encrypted_senders";
    private static String cachedRecord;
    private static JSONObject cachedSenders;

    static synchronized boolean contains(Context context, String sender) {
        if (sender.isBlank()) return false;
        try {
            return read(preferences(context)).optBoolean(BlockedSenders.key(sender));
        } catch (IllegalStateException | JSONException unavailable) {
            // A failed read must not reveal a private sender in search or notifications.
            return true;
        }
    }

    static synchronized boolean available(Context context) {
        try {
            read(preferences(context));
            return true;
        } catch (IllegalStateException | JSONException unavailable) {
            return false;
        }
    }

    static synchronized boolean set(Context context, String sender, boolean enabled) {
        SharedPreferences prefs = preferences(context);
        try {
            JSONObject next = new JSONObject(read(prefs).toString());
            String key = BlockedSenders.key(sender);
            if (enabled) next.put(key, true);
            else next.remove(key);
            return store(prefs, next);
        } catch (IllegalStateException | JSONException unavailable) {
            return false;
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("private_sms", Context.MODE_PRIVATE);
    }

    private static JSONObject read(SharedPreferences prefs) throws JSONException {
        String raw = prefs.getString(RECORD, null);
        if (raw != null) {
            if (raw.equals(cachedRecord)) return cachedSenders;
            JSONObject senders = new JSONObject(LocalEncryption.open(RECORD, raw));
            cachedRecord = raw;
            cachedSenders = senders;
            return senders;
        }
        JSONObject legacy = new JSONObject();
        for (var item : prefs.getAll().entrySet()) {
            if (Boolean.TRUE.equals(item.getValue())) legacy.put(item.getKey(), true);
        }
        if (legacy.length() > 0) {
            try {
                store(prefs, legacy);
            } catch (IllegalStateException unavailable) {
                // Existing flags remain effective if migration cannot encrypt them yet.
            }
        }
        return legacy;
    }

    private static boolean store(SharedPreferences prefs, JSONObject senders) {
        String sealed = LocalEncryption.seal(RECORD, senders.toString());
        boolean saved = prefs.edit().clear().putString(RECORD, sealed).commit();
        if (saved) {
            cachedRecord = sealed;
            cachedSenders = senders;
        }
        return saved;
    }
}
