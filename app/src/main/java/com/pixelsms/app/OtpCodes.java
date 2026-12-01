package com.pixelsms.app;

final class OtpCodes {
    private static final java.util.regex.Pattern OTP_CONTEXT = java.util.regex.Pattern.compile(
        "(?i)\\b(?:otp|one[- ]time (?:password|code|passcode)|verification code|security code)\\b");
    private static final java.util.regex.Pattern OTP_DIGITS = java.util.regex.Pattern.compile("(?<![0-9])[0-9]{4,8}(?![0-9])");

    static String find(String text) {
        if (text == null || text.isEmpty()) return "";
        java.util.regex.Matcher context = OTP_CONTEXT.matcher(text);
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
