package com.pixelsms.app;

final class OtpCodes {
    private static final java.util.regex.Pattern OTP_CONTEXT = java.util.regex.Pattern.compile(
        "(?i)\\b(?:otp|one[- ]time (?:password|code|passcode)|verification code|security code)\\b");
    private static final java.util.regex.Pattern OTP_DIGITS = java.util.regex.Pattern.compile("(?<![0-9])[0-9]{4,8}(?![0-9])");
    private static final java.util.regex.Pattern DAC = java.util.regex.Pattern.compile(
        "(?i)\\b(?:DAC\\)?|delivery\\s+(?:access\\s+code|code|OTP))"
            + "(?:\\s+is\\b)?[\\s_:=–—-]*([0-9]{6}|[0-9]{4})(?![0-9\\p{L}])");
    private static final java.util.regex.Pattern EXTRA_CONTEXT = java.util.regex.Pattern.compile(
        "(?i)\\b(?:passcode|authentication code|login code|confirmation code|verification pin)\\b");

    static String find(String text) {
        if (text == null || text.isEmpty()) return "";
        java.util.regex.Matcher dac = DAC.matcher(text);
        if (dac.find()) return dac.group(1);
        String established = findForExpiry(text);
        return established.isEmpty() ? findNear(text, EXTRA_CONTEXT) : established;
    }

    static String findForExpiry(String text) {
        return isDeliveryCode(text) ? "" : findNear(text, OTP_CONTEXT);
    }

    static boolean isDeliveryCode(String text) {
        return text != null && DAC.matcher(text).find();
    }

    private static String findNear(String text, java.util.regex.Pattern pattern) {
        if (text == null || text.isEmpty()) return "";
        java.util.regex.Matcher context = pattern.matcher(text);
        if (!context.find()) return "";
        java.util.regex.Matcher digits = OTP_DIGITS.matcher(text);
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
