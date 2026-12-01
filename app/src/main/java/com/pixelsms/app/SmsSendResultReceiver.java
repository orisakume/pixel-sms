package com.pixelsms.app;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

public final class SmsSendResultReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String id = intent.getStringExtra("sendId");
        int total = intent.getIntExtra("partCount", 0);
        if (id == null || total <= 0) return;
        SharedPreferences results = context.getSharedPreferences(NativeSms.RESULTS, Context.MODE_PRIVATE);
        int received = results.getInt("parts:" + id, 0) + 1;
        boolean failed = results.getBoolean("failed:" + id, false) || getResultCode() != Activity.RESULT_OK;
        if (received < total) {
            results.edit().putInt("parts:" + id, received).putBoolean("failed:" + id, failed).apply();
            return;
        }
        String stored = intent.getStringExtra("stored");
        if (stored != null) {
            try {
                NativeSms.updateStored(context, android.net.Uri.parse(stored), !failed);
            } catch (RuntimeException error) {
                android.util.Log.w("PixelSms", "Could not update outgoing SMS status", error);
            }
        }
        results.edit().remove("parts:" + id).remove("failed:" + id).putString(id, failed ? "failed" : "sent").apply();
        if (failed) Toast.makeText(context, "SMS could not be sent in full", Toast.LENGTH_LONG).show();
    }
}
