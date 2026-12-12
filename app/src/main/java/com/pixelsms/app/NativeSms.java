package com.pixelsms.app;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.telephony.SmsManager;
import android.telephony.SubscriptionManager;
import java.util.ArrayList;
import java.util.UUID;

final class NativeSms {
    static final String RESULTS = "pixel_sms_send_results";

    static boolean allowed(Context context) {
        return NativeMms.isDefault(context) &&
            context.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    static int subscription(Intent intent) {
        Object subscription = intent.getExtras() == null ? null : intent.getExtras().get("subscription");
        return intent.getIntExtra(SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX,
            subscription instanceof Number value ? value.intValue() : SubscriptionManager.INVALID_SUBSCRIPTION_ID);
    }

    static SmsManager manager(Context context, int subscription) {
        SmsManager manager = Build.VERSION.SDK_INT >= 31 ? context.getSystemService(SmsManager.class) : SmsManager.getDefault();
        if (manager == null) throw new IllegalStateException("SMS sending is unavailable");
        if (SubscriptionManager.isValidSubscriptionId(subscription)) {
            manager = Build.VERSION.SDK_INT >= 31 ? manager.createForSubscriptionId(subscription)
                : SmsManager.getSmsManagerForSubscriptionId(subscription);
        }
        return manager;
    }

    static void updateStored(Context context, Uri uri, boolean sent) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("type", sent ? android.provider.Telephony.Sms.MESSAGE_TYPE_SENT :
            android.provider.Telephony.Sms.MESSAGE_TYPE_FAILED);
        if (context.getContentResolver().update(uri, values, null, null) != 1) {
            throw new IllegalStateException("Could not update outgoing SMS");
        }
    }

    record Queued(String id, long rowId, long timestamp) {}

    static Queued send(Context context, String address, String body, int subscription) {
        if (!allowed(context)) throw new SecurityException("Default SMS access is required");
        String id = UUID.randomUUID().toString();
        SmsManager manager = manager(context, subscription);
        ArrayList<String> parts = manager.divideMessage(body);
        if (parts.isEmpty()) throw new IllegalArgumentException("Empty message");
        Uri stored = null;
        long timestamp = System.currentTimeMillis();
        if (NativeMms.isDefault(context)) {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put("thread_id", android.provider.Telephony.Threads.getOrCreateThreadId(context, address));
            values.put("address", address);
            values.put("body", body);
            values.put("sub_id", subscription);
            values.put("date", timestamp);
            values.put("read", 1);
            values.put("seen", 1);
            values.put("type", android.provider.Telephony.Sms.MESSAGE_TYPE_OUTBOX);
            stored = context.getContentResolver().insert(android.provider.Telephony.Sms.Outbox.CONTENT_URI, values);
            if (stored == null) throw new IllegalStateException("Could not store outgoing SMS");
        }
        ArrayList<PendingIntent> results = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            Intent callback = new Intent(context, SmsSendResultReceiver.class)
                .setData(new Uri.Builder().scheme("pixelsms").authority("sent").appendPath(id).appendPath(Integer.toString(i)).build())
                .putExtra("sendId", id).putExtra("partCount", parts.size());
            if (stored != null) callback.putExtra("stored", stored.toString());
            results.add(PendingIntent.getBroadcast(context, 0, callback,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT));
        }
        try {
            if (parts.size() == 1) manager.sendTextMessage(address, null, parts.get(0), results.get(0), null);
            else manager.sendMultipartTextMessage(address, null, parts, results, null);
        } catch (RuntimeException failure) {
            if (stored != null) {
                try {
                    updateStored(context, stored, false);
                } catch (RuntimeException updateError) {
                    failure.addSuppressed(updateError);
                }
            }
            throw failure;
        }
        return new Queued(id, stored == null ? 0 : android.content.ContentUris.parseId(stored), timestamp);
    }
}
