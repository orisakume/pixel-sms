package com.pixelsms.app;

import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;

final class UnlockAttempts {
    private static final String KEY = "appUnlockAttempts";
    private static final long MAX_DELAY_MS = 900_000;

    static long remaining(SharedPreferences prefs, long now) {
        return Math.max(0, Math.min(MAX_DELAY_MS, read(prefs).optLong("until") - now));
    }

    static long failure(SharedPreferences prefs, long now) {
        JSONObject state = read(prefs);
        int previous = Math.max(0, Math.min(25, state.optInt("failures")));
        int failures = previous + 1;
        long delay = failures < 5 ? 0 : Math.min(MAX_DELAY_MS, 30_000L << Math.min(5, failures - 5));
        try {
            state.put("failures", failures).put("until", now + delay);
            LocalEncryption.writeState(prefs, KEY, state.toString());
        } catch (JSONException invalid) {
            throw new IllegalStateException("Unlock attempt state could not be encoded", invalid);
        }
        return delay;
    }

    static void reset(SharedPreferences prefs) {
        prefs.edit().remove(KEY).apply();
    }

    private static JSONObject read(SharedPreferences prefs) {
        try {
            return new JSONObject(LocalEncryption.readState(prefs, KEY, "{}"));
        } catch (JSONException | IllegalStateException unavailable) {
            // Android's credential verification and OS throttling remain active.
            return new JSONObject();
        }
    }
}
