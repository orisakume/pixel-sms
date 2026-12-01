package com.pixelsms.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;

public final class IncomingSmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        boolean deliver = Telephony.Sms.Intents.SMS_DELIVER_ACTION.equals(intent.getAction());
        if (deliver ? !NativeMms.isDefault(context) :
            !Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction()) || NativeMms.isDefault(context)) return;

        SmsMessage[] parts = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (parts == null || parts.length == 0 || parts[0] == null) return;
        String sender = parts[0].getOriginatingAddress();
        if (sender == null || sender.isEmpty()) return;
        StringBuilder body = new StringBuilder();
        for (SmsMessage part : parts) {
            if (part != null && sender.equals(part.getOriginatingAddress()) && part.getMessageBody() != null) {
                body.append(part.getMessageBody());
            }
        }
        long received = System.currentTimeMillis();
        if (deliver) {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put("address", sender);
            values.put("body", body.toString());
            values.put("date", received);
            values.put("date_sent", parts[0].getTimestampMillis());
            values.put("sub_id", NativeSms.subscription(intent));
            values.put("read", 0);
            values.put("seen", 0);
            try {
                if (context.getContentResolver().insert(Telephony.Sms.Inbox.CONTENT_URI, values) == null) {
                    setResultCode(Telephony.Sms.Intents.RESULT_SMS_GENERIC_ERROR);
                    return;
                }
            } catch (RuntimeException failure) {
                setResultCode(Telephony.Sms.Intents.RESULT_SMS_GENERIC_ERROR);
                return;
            }
        }
        if (SmsNotifications.canReceive(context) &&
            context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getBoolean(SmsNotifications.ENABLED, false)) {
            SmsNotifications.post(context, sender, body.toString(), received);
        }
    }
}
