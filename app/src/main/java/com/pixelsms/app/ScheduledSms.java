package com.pixelsms.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import org.json.JSONObject;

public final class ScheduledSms extends BroadcastReceiver {
    record Entry(String id, String number, String body, int sim, long when, boolean failed) {}
    record QueueSnapshot(java.util.List<Entry> entries, boolean unavailable) {}

    private static SharedPreferences queue(Context context) {
        return context.getSharedPreferences("scheduled_sms", Context.MODE_PRIVATE);
    }

    private static PendingIntent alarm(Context context, String id) {
        Intent intent = new Intent(context, ScheduledSms.class)
            .setData(new Uri.Builder().scheme("pixelsms").authority("scheduled").appendPath(id).build());
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    static synchronized boolean add(Context context, String number, String body, int sim, long when) {
        String id = java.util.UUID.randomUUID().toString();
        try {
            JSONObject entry = new JSONObject().put("number", number).put("body", body)
                .put("sim", sim).put("when", when);
            if (!queue(context).edit().putString(id, seal(id, entry)).commit()) return false;
            arm(context, id, when);
            return true;
        } catch (RuntimeException | org.json.JSONException error) {
            cancel(context, id);
            return false;
        }
    }

    private static void arm(Context context, String id, long when) {
        context.getSystemService(AlarmManager.class).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, Math.max(when, System.currentTimeMillis()), alarm(context, id));
    }

    static synchronized boolean update(Context context, String id, String number, String body, long when) {
        SharedPreferences queue = queue(context);
        String old = queue.getString(id, null);
        if (old == null || when <= System.currentTimeMillis()) return false;
        try {
            JSONObject entry = new JSONObject(LocalEncryption.open("scheduled:" + id, old));
            entry.put("number", number).put("body", body).put("when", when).put("failed", false);
            if (!queue.edit().putString(id, seal(id, entry)).commit()) return false;
            try {
                arm(context, id, when);
                return true;
            } catch (RuntimeException failure) {
                queue.edit().putString(id, old).commit();
                return false;
            }
        } catch (org.json.JSONException | IllegalStateException invalid) {
            return false;
        }
    }

    static synchronized void cancel(Context context, String id) {
        queue(context).edit().remove(id).commit();
        context.getSystemService(AlarmManager.class).cancel(alarm(context, id));
    }

    static java.util.List<Entry> entries(Context context) {
        return snapshot(context).entries();
    }

    static synchronized QueueSnapshot snapshot(Context context) {
        var rows = new java.util.ArrayList<Entry>();
        SharedPreferences queue = queue(context);
        SharedPreferences.Editor migration = queue.edit();
        boolean migrate = false;
        boolean unavailable = false;
        for (var item : queue.getAll().entrySet()) {
            if (!(item.getValue() instanceof String raw)) continue;
            try {
                JSONObject json = new JSONObject(LocalEncryption.open("scheduled:" + item.getKey(), raw));
                rows.add(new Entry(item.getKey(), json.getString("number"), json.getString("body"),
                    json.getInt("sim"), json.getLong("when"), json.optBoolean("failed")));
                if (!LocalEncryption.isEncrypted(raw)) {
                    migration.putString(item.getKey(), seal(item.getKey(), json));
                    migrate = true;
                }
            } catch (org.json.JSONException | IllegalStateException invalid) {
                unavailable = true;
            }
        }
        if (migrate) migration.apply();
        rows.sort(java.util.Comparator.comparingLong(Entry::when));
        return new QueueSnapshot(rows, unavailable);
    }

    static void rearm(Context context) {
        for (Entry entry : entries(context)) {
            if (!entry.failed()) arm(context, entry.id(), entry.when());
        }
    }

    static synchronized void migrateLegacy(Context context) {
        boolean needsMigration = queue(context).getAll().values().stream()
            .anyMatch(value -> value instanceof String raw && !LocalEncryption.isEncrypted(raw));
        if (needsMigration) entries(context);
    }

    private static String seal(String id, JSONObject entry) {
        return LocalEncryption.seal("scheduled:" + id, entry.toString());
    }

    @Override public void onReceive(Context context, Intent intent) {
        synchronized (ScheduledSms.class) {
            receive(context, intent);
        }
    }

    private void receive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            rearm(context);
            return;
        }
        Uri data = intent.getData();
        if (data == null || !"scheduled".equals(data.getAuthority())) return;
        String id = data.getLastPathSegment();
        if (id == null) return;
        SharedPreferences queue = queue(context);
        String raw = queue.getString(id, null);
        if (raw == null) return;
        try {
            JSONObject entry = new JSONObject(LocalEncryption.open("scheduled:" + id, raw));
            if (entry.optBoolean("failed")) return;
            long when = entry.getLong("when");
            if (when > System.currentTimeMillis()) {
                arm(context, id, when);
                return;
            }
            // Prepare the encrypted failure record before claiming the send.
            String failed = seal(id, entry.put("failed", true));
            // Claim the send durably before handing it to the carrier to avoid duplicate sends.
            if (!queue.edit().remove(id).commit()) return;
            try {
                if (!NativeSms.allowed(context) || !NativeMms.isDefault(context)) {
                    throw new IllegalStateException("SMS access unavailable");
                }
                NativeSms.send(context, entry.getString("number"), entry.getString("body"), entry.getInt("sim"));
            } catch (RuntimeException | org.json.JSONException failure) {
                queue.edit().putString(id, failed).apply();
                android.util.Log.w("PixelSms", "Scheduled SMS could not be sent");
            }
        } catch (org.json.JSONException invalid) {
            cancel(context, id);
        } catch (IllegalStateException unavailable) {
            android.util.Log.w("PixelSms", "Scheduled SMS data unavailable");
        }
    }
}
