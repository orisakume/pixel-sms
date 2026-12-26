package com.pixelsms.app;

/** Plain Java regression runner: compile with OtpCodes.java, run com.pixelsms.app.OtpRetentionTest. */
public final class OtpRetentionTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private static void retain(String text, String code) {
        check(OtpCodes.find(text).equals(code), "Wrong code: " + text);
        check(OtpCodes.isDeliveryCode(text), "Not a handover code: " + text);
        check(OtpCodes.findForExpiry(text).isEmpty(), "Would archive: " + text);
    }
    private static void normal(String text, String code) {
        check(OtpCodes.find(text).equals(code), "Wrong regular code: " + text);
        check(!OtpCodes.isDeliveryCode(text), "False handover: " + text);
        check(OtpCodes.findForExpiry(text).equals(code), "Regular expiry changed: " + text);
    }
    public static void main(String[] args) {
        retain("Indane DAC 0042", "0042");
        retain("Indane delivery OTP (DAC): ___045678", "045678");
        retain("Invoice 91827364. Order AB-4521. Delivery code: 789012.", "789012");
        retain("Your pickup PIN is 0042", "0042");
        retain("Your handover verification code is 000123", "000123");
        retain("OTP for your parcel delivery: 012345", "012345");
        retain("OTP 123456 for your order delivery.", "123456");
        retain("Your OTP is 393939. Share with your delivery executive on arrival.", "393939");
        retain("Package pickup OTP 00001234", "00001234");
        retain("Collection code: 003456", "003456");
        retain("OTP 431209 to collect your parcel", "431209");
        retain("Your OTP is 001134. Provide it to the delivery associate.", "001134");
        normal("Your login OTP is 045678. Track delivery of your statement online.", "045678");
        normal("Your transaction OTP is 123456. Do not share with a delivery agent.", "123456");
        normal("OTP: 1234. Your order has been placed.", "1234");
        normal("Bank security code 000123", "000123");
        normal("Your one-time password is 12345678", "12345678");
        check(OtpCodes.find("Order 612345 was delivered").isEmpty(), "Order ref seen as OTP");
        check(OtpCodes.find("Indane DAC 12345").isEmpty(), "Invalid DAC length accepted");
        check(!OtpCodes.isDeliveryCode("Order AB-4521 was delivered successfully"), "Confirmation seen as code");
        check(!OtpCodes.isDeliveryCode(null), "Null seen as code");
        System.out.println(checks + " OTP retention checks passed.");
    }
}
