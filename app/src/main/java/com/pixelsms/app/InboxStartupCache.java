package com.pixelsms.app;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class InboxStartupCache {
    static final int MAX_ROWS = 24;
    private static final String KEY = "inboxStartupV1";

    record Row(String thread, String sender, String name, String snippet, long date, int unread,
               boolean savedContact) {}

    static List<Row> read(SharedPreferences prefs) {
        String encrypted = prefs.getString(KEY, "");
        if (!LocalEncryption.isEncrypted(encrypted)) return List.of();
        try {
            JSONArray data = new JSONArray(LocalEncryption.open("pixel:" + KEY, encrypted));
            var rows = new ArrayList<Row>();
            for (int i = 0; i < Math.min(data.length(), MAX_ROWS); i++) {
                JSONObject item = data.getJSONObject(i);
                rows.add(new Row(item.getString("thread"), item.getString("sender"), item.getString("name"),
                    item.getString("snippet"), item.getLong("date"), item.getInt("unread"),
                    item.getBoolean("savedContact")));
            }
            return rows;
        } catch (JSONException | IllegalStateException unavailable) {
            return List.of();
        }
    }

    static void write(SharedPreferences prefs, List<Row> rows) {
        if (rows.isEmpty()) {
            prefs.edit().remove(KEY).apply();
            return;
        }
        try {
            JSONArray data = new JSONArray();
            for (Row row : rows.subList(0, Math.min(rows.size(), MAX_ROWS))) {
                data.put(new JSONObject().put("thread", row.thread()).put("sender", row.sender())
                    .put("name", row.name()).put("snippet", row.snippet()).put("date", row.date())
                    .put("unread", row.unread()).put("savedContact", row.savedContact()));
            }
            LocalEncryption.writeState(prefs, KEY, data.toString());
        } catch (JSONException invalid) {
            prefs.edit().remove(KEY).apply();
        }
    }
}
