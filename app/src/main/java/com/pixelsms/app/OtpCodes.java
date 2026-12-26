package com.pixelsms.app;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OtpCodes {
    private static final Pattern OTP_CONTEXT = Pattern.compile(
        "(?i)\\b(?:otp|one[- ]time (?:password|code|passcode)|verification code|security code)\\b");
    private static final Pattern OTP_DIGITS = Pattern.compile("(?<![0-9])[0-9]{4,8}(?![0-9])");
    // Keep DAC's established four/six-digit rule; other handover formats may use 4–8 digits.
    private static final Pattern DAC = Pattern.compile(
        "(?i)\\bDAC\\)?(?:\\s+is\\b)?[\\s_:=–—-]*([0-9]{6}|[0-9]{4})(?![0-9\\p{L}])");
    private static final String TOKEN = "(?:otp|pin|passcode|(?:access |authentication |verification |security |confirmation )?code)";
    private static final String HANDOVER = "(?:delivery|pick[- ]?up|collection|hand[- ]?over)";
    private static final String NUMBER = "([0-9]{4,8})(?![0-9\\p{L}])";
    private static final String SEP = "(?:\\s+(?:is|will be)\\b)?[\\s_:=–—#-]*";
    private static final Pattern DIRECT_HANDOVER = Pattern.compile(
        "(?i)\\b" + HANDOVER + "\\s+" + TOKEN + SEP + NUMBER);
    private static final Pattern PURPOSE_FIRST = Pattern.compile(
        "(?i)\\b" + TOKEN + "\\s+(?:for|to confirm)\\s+(?:(?:your|the|this|order|parcel|package|cylinder)\\s+){0,3}"
            + HANDOVER + SEP + NUMBER);
    private static final Pattern PURPOSE_AFTER = Pattern.compile(
        "(?i)\\b" + TOKEN + SEP + NUMBER + "\\s+(?:for|to confirm|to complete)\\s+"
            + "(?:(?:your|the|this|order|parcel|package|cylinder)\\s+){0,3}" + HANDOVER + "\\b");
    private static final Pattern PHYSICAL_RECEIPT = Pattern.compile(
        "(?i)\\b" + TOKEN + SEP + NUMBER + "\\s+to\\s+(?:receive|collect|accept)\\s+"
            + "(?:(?:your|the|this)\\s+)?(?:parcel|package|order|cylinder)\\b");
    // Couriers often give a regular OTP, then say to share it with their delivery executive.
    private static final Pattern HANDOVER_INSTRUCTION = Pattern.compile(
        "(?i)\\b(?:share|tell|give|provide|show|enter|use)\\b[^.!?\\n]{0,70}?"
            + "\\b(?:delivery\\s+(?:agent|partner|executive|associate|person|personnel|driver|rider|boy)|courier|at\\s+pick[- ]?up|"
            + "upon\\s+delivery|on\\s+delivery|at\\s+delivery|at\\s+handover)\\b");
    private static final Pattern NON_HANDOVER = Pattern.compile(
        "(?i)\\b(?:login|log[- ]?in|sign[- ]?in|transaction|payment|banking|password reset|account recovery|"
            + "card verification|upi|authentication request)\\b");
    private static final Pattern EXTRA_CONTEXT = Pattern.compile(
        "(?i)\\b(?:passcode|authentication code|login code|confirmation code|verification pin)\\b");

    static String find(String text) {
        if (text == null || text.isEmpty()) return "";
        String handover = deliveryCode(text);
        if (!handover.isEmpty()) return handover;
        String established = findForExpiry(text);
        return established.isEmpty() ? findNear(text, EXTRA_CONTEXT) : established;
    }

    static String findForExpiry(String text) {
        return isDeliveryCode(text) ? "" : findNear(text, OTP_CONTEXT);
    }

    static boolean isDeliveryCode(String text) {
        return !deliveryCode(text).isEmpty();
    }

    private static String deliveryCode(String text) {
        if (text == null || text.isEmpty()) return "";
        for (Pattern p : new Pattern[]{DAC, DIRECT_HANDOVER, PURPOSE_FIRST, PURPOSE_AFTER, PHYSICAL_RECEIPT}) {
            Matcher m = p.matcher(text);
            if (m.find()) return m.group(1);
        }
        // A generic OTP and "delivery" by themselves aren't enough: require a handover instruction,
        // and never use this fallback if the message is clearly about an account/payment.
        if (NON_HANDOVER.matcher(text).find() || !HANDOVER_INSTRUCTION.matcher(text).find()) return "";
        String code = findNear(text, OTP_CONTEXT);
        return code.isEmpty() ? findNear(text, EXTRA_CONTEXT) : code;
    }

    private static String findNear(String text, Pattern pattern) {
        if (text == null || text.isEmpty()) return "";
        Matcher context = pattern.matcher(text);
        if (!context.find()) return "";
        Matcher digits = OTP_DIGITS.matcher(text);
        String best = "";
        int nearest = Integer.MAX_VALUE;
        while (digits.find()) {
            int gap = Math.min(Math.abs(digits.end() - context.start()), Math.abs(digits.start() - context.end()));
            if (gap < nearest) {
                nearest = gap;
                best = digits.group();
            }
        }
        return best;
    }
}
