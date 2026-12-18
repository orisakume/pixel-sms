package com.pixelsms.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.provider.Telephony;

public final class NotificationReadReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String address = intent.getStringExtra(SmsNotifications.ADDRESS);
        if (address == null || address.isEmpty() || PrivateSenders.contains(context, address)) return;
        long arrival = intent.getLongExtra(SmsNotifications.ARRIVAL, 0);
        SmsNotifications.cancel(context, address);
        PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                if (NativeMms.isDefault(context)) {
                    long thread = Telephony.Threads.getOrCreateThreadId(context, address);
                    MmsHistory.markRead(context.getContentResolver(), Long.toString(thread), arrival);
                    android.content.ContentValues read = new android.content.ContentValues();
                    read.put("read", 1);
                    read.put("seen", 1);
                    context.getContentResolver().update(Telephony.Sms.Inbox.CONTENT_URI, read,
                        "thread_id=? AND date<=? AND read=0", new String[]{Long.toString(thread), Long.toString(arrival)});
                }
            } catch (RuntimeException error) {
                android.util.Log.w("PixelSms", "Could not update carrier read state", error);
            }
            try {
                if (NativeMms.isDefault(context)) rememberReadMessage(context, address, arrival);
            } finally {
                pending.finish();
            }
        }, "pixel-sms-notification-read").start();
    }

    private static void rememberReadMessage(Context context, String address, long arrival) {
        try (Cursor rows = context.getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,
            new String[]{"thread_id", "_id"}, "address=? AND date<=?",
            new String[]{address, Long.toString(arrival)}, "_id DESC")) {
            if (rows != null && rows.moveToFirst()) {
                String key = SmsNotifications.readKey(rows.getString(0));
                SharedPreferences prefs = context.getSharedPreferences("pixel", Context.MODE_PRIVATE);
                prefs.edit().putLong(key, Math.max(prefs.getLong(key, 0), rows.getLong(1))).apply();
            }
        } catch (SecurityException ignored) {
            // The alert can still be dismissed when SMS history access has been revoked.
        }
    }
}
