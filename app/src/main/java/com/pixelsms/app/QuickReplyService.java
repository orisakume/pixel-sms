package com.pixelsms.app;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public final class QuickReplyService extends Service {
    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && NativeMms.isDefault(this) && NativeSms.allowed(this)) {
            String address = intent.getData() == null ? "" : intent.getData().getSchemeSpecificPart();
            String body = intent.getStringExtra(Intent.EXTRA_TEXT);
            address = address == null ? "" : address.split("[?]", 2)[0];
            address = address.matches("\\+?[0-9() .-]+") ?
                android.telephony.PhoneNumberUtils.normalizeNumber(address) : "";
            try {
                if (address.matches("\\+?[0-9]{3,20}") && body != null && !body.isBlank()) {
                    NativeSms.send(this, address, body, android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId());
                }
            } catch (RuntimeException error) {
                android.util.Log.w("PixelSms", "Quick reply could not be sent", error);
            }
        }
        stopSelf(startId);
        return START_NOT_STICKY;
    }
}
