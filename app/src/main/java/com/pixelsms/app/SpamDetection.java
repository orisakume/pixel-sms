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
    private static final Pattern APK = Pattern.compile("(?i)\\b(?:https?://|www\\.)[^\\s]+\\.apk(?=$|[?#\\s.,;)])");
    private static final Pattern JOB_OFFER = Pattern.compile("(?i)\\b(?:job offer|part.time job|earn daily|work from home)\\b");
    private static final Pattern UPFRONT_FEE = Pattern.compile("(?i)\\b(?:registration fee|deposit|upfront fee|activation fee|processing fee)\\b");
    private static final Pattern KYC = Pattern.compile("(?i)\\b(?:update|verify|complete|renew)\\s+(?:your\\s+)?kyc\\b");
    private static final Pattern ELECTRICITY = Pattern.compile(
        "(?is)\\b(?:electricity|power)\\b.{0,100}\\b(?:disconnect\\w*|cut off)\\b");
    private static final Pattern COURIER = Pattern.compile(
        "(?is)\\b(?:courier|parcel|package|shipment)\\b.{0,100}\\b(?:held|detained|seized)\\b");
    private static final Pattern LOTTERY = Pattern.compile(
        "(?i)\\b(?:won (?:an? |the )?(?:lottery|prize)|claim (?:your |the )?(?:lottery|winnings))\\b");
    private static final Pattern UPI = Pattern.compile(
        "(?is)\\b(?:upi|collect request)\\b.{0,100}\\b(?:enter (?:your )?(?:upi )?pin|approve|accept)\\b");
    private static final String BANK = "(?:sbi|state bank of india|hdfc(?: bank)?|icici(?: bank)?|axis bank|punjab national bank)";
    private static final Pattern BANK_CLAIM = Pattern.compile(
        "(?i)(?:^\\s*" + BANK + "\\s*[:–-]|\\b(?:this is|message from|on behalf of)\\s+" + BANK + "\\b)");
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
        return matches("", body);
    }

    static boolean matches(String sender, String body) {
        if (!OtpCodes.find(body).isEmpty()) return false;
        String reason = reason(sender, body);
        return !reason.isEmpty() &&
            (!APK.matcher(body).find() || PRESSURE.matcher(body).find());
    }

    static String reason(String body) {
        return reason("", body);
    }

    static String reason(String sender, String body) {
        String number = BlockedSenders.key(sender);
        if (number.matches("(?:91)?[0-9]{10}") && BANK_CLAIM.matcher(body).find()) {
            return "Bank claim from a phone number instead of a sender header";
        }
        if (!WEB_LINK.matcher(body).find()) return "";
        if (APK.matcher(body).find()) return "Link to an Android installer";
        if (!OtpCodes.find(body).isEmpty()) return "";
        if (JOB_OFFER.matcher(body).find() && UPFRONT_FEE.matcher(body).find()) return "Job offer asks for an upfront payment";
        if (KYC.matcher(body).find() && PRESSURE.matcher(body).find()) return "Urgent KYC update link";
        if (ELECTRICITY.matcher(body).find()) return "Disconnection notice contains a link";
        if (COURIER.matcher(body).find()) return "Held parcel notice contains a link";
        if (LOTTERY.matcher(body).find()) return "Lottery or prize claim link";
        if (UPI.matcher(body).find()) return "UPI approval or PIN request contains a link";
        if (PRESSURE.matcher(body).find() && RISK.matcher(body).find()) return "Urgent request involving money or account access";
        return "";
    }

    static boolean maySilence(Context context, String sender) {
        // Leave an alert visible if previous replies cannot be checked safely.
        if (!NativeMms.isDefault(context) ||
            context.checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return false;
        try (var sent = context.getContentResolver().query(android.provider.Telephony.Sms.Sent.CONTENT_URI,
                new String[]{"_id"}, "address=?", new String[]{sender}, null)) {
            return sent != null && !sent.moveToFirst();
        } catch (RuntimeException error) {
            return false;
        }
    }
}
