package com.pixelsms.app;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import java.util.regex.Pattern;

final class SpamDetection {
    static final String ENABLED = "automaticSpamDetection";
    static final boolean DEFAULT_ENABLED = true;

    private static final Pattern WEB_LINK = Pattern.compile("(?i)\\b(?:https?://|www\\.)\\S+");
    private static final Pattern PRESSURE = Pattern.compile(
        "(?i)\\b(?:urgent|immediately|final (?:notice|warning)|act now|within \\d+ (?:hours?|minutes?)|today only)\\b");
    private static final Pattern RISK = Pattern.compile(
        "(?i)\\b(?:account (?:will be |has been )?(?:blocked|suspended|locked)|verify (?:your )?(?:bank|account|kyc)|"
            + "share (?:your )?(?:password|card details|pin)|claim (?:your |the )?(?:prize|reward|winnings)|"
            + "pay (?:a |the )?(?:release fee|redelivery fee|customs fee))\\b");

    static boolean enabled(Context context) {
        return context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getBoolean(ENABLED, DEFAULT_ENABLED);
    }

    static boolean available(Context context, String sender) {
        return enabled(context) && !sender.isBlank()
            && context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
            && !context.getSharedPreferences("trusted_sms", Context.MODE_PRIVATE)
                .getBoolean(BlockedSenders.key(sender), false);
    }

    static void trust(Context context, String sender) {
        context.getSharedPreferences("trusted_sms", Context.MODE_PRIVATE).edit()
            .putBoolean(BlockedSenders.key(sender), true).apply();
    }

    static boolean matches(String body) {
        return OtpCodes.find(body).isEmpty() && WEB_LINK.matcher(body).find()
            && PRESSURE.matcher(body).find() && RISK.matcher(body).find();
    }

    static boolean maySilence(Context context, String sender) {
        // Leave an alert visible if previous replies cannot be checked safely.
        if (context.checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return false;
        try (var sent = context.getContentResolver().query(android.provider.Telephony.Sms.Sent.CONTENT_URI,
                new String[]{"_id"}, "address=?", new String[]{sender}, null)) {
            return sent != null && !sent.moveToFirst();
        } catch (RuntimeException error) {
            return false;
        }
    }
}
