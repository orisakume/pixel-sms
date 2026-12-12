package com.pixelsms.app;

import java.util.Locale;
import java.util.regex.Pattern;

final class PixelIdentity {
    static boolean availableInRegion(android.content.Context context) {
        return availableInRegion(context, "IN");
    }

    static boolean availableInRegion(android.content.Context context, String region) {
        var phone = context.getSystemService(android.telephony.TelephonyManager.class);
        String network = phone == null ? "" : phone.getNetworkCountryIso();
        String sim = phone == null ? "" : phone.getSimCountryIso();
        if (region.equalsIgnoreCase(network) || region.equalsIgnoreCase(sim)) return true;
        if (!android.text.TextUtils.isEmpty(network) || !android.text.TextUtils.isEmpty(sim)) return false;
        return region.equalsIgnoreCase(android.os.LocaleList.getDefault().get(0).getCountry());
    }

    static final String SINGAPORE_GUIDE = "https://www.sms.gov.sg/";

    static boolean singaporeGovernmentSender(String sender) {
        return "gov.sg".equals(sender);
    }

    static final String ENABLED = "pixelIdentity";
    static final String CATEGORIES = "pixelIdentityCategories";
    static final String BUSINESS_NAMES = "pixelIdentityBusinessNames";
    static final String TRAI = "https://www.trai.gov.in/";
    static final String PORTAL = "https://smsheader.trai.gov.in/";
    static final String DIRECTORY = TRAI + "node/7411";
    static final String REPORT = TRAI + "complain-or-report-against-ucc";

    private static final Pattern HEADER = Pattern.compile("([ABDEJMQRTVC])([ASBDGHIJXLKYZMNOPRTEWV])-([A-Z0-9]{6})(?:-([TSGP]))?");

    enum Category {
        TRANSACTIONAL("T", "Transactional", "Banking authentication and qualifying transaction-related messages.", 0xff6553c6),
        SERVICE("S", "Service", "Order updates, delivery notices, account alerts and service-related OTPs.", 0xff087c8b),
        GOVERNMENT("G", "Government", "Government communications and public awareness messages.", 0xff38824e),
        PROMOTIONAL("P", "Promotional", "Advertisements, marketing campaigns and promotional offers.", 0xffa24c19);

        final String suffix, label, description;
        final int color;

        Category(String suffix, String label, String description, int color) {
            this.suffix = suffix;
            this.label = label;
            this.description = description;
            this.color = color;
        }
    }

    record Header(String original, String id, String operator, String area, Category category) {}

    record Business(String name, String source) {}

    static Business business(Header header) {
        if (header == null) return null;
        return switch (header.id()) {
            case "HDFCBK", "HDFCBN" -> new Business("HDFC Bank", "https://www.hdfc.bank.in/h-security");
            case "KOTAKB" -> new Business("Kotak Mahindra Bank", TRAI + "what-spam-or-ucc");
            case "IPAYTM" -> new Business("Paytm", TRAI + "hi/node/10419");
            case "TRAIND" -> new Business("TRAI", TRAI + "sites/default/files/rti/RTI_Mar_16042021.pdf#page=95");
            default -> null;
        };
    }

    static Header parse(String original) {
        if (original == null || original.length() > 32) return null;
        var match = HEADER.matcher(original.trim().toUpperCase(Locale.ROOT));
        if (!match.matches()) return null;
        Category category = null;
        for (Category value : Category.values()) {
            if (value.suffix.equals(match.group(4))) category = value;
        }
        String operator = switch (match.group(1)) {
            case "A" -> "Airtel";
            case "B" -> "BSNL";
            case "J" -> "Jio";
            case "M" -> "MTNL";
            case "V" -> "Vodafone Idea";
            default -> "Code " + match.group(1);
        };
        String area = switch (match.group(2)) {
            case "A" -> "Andhra Pradesh";
            case "S" -> "Assam";
            case "B" -> "Bihar";
            case "D" -> "Delhi";
            case "G" -> "Gujarat";
            case "H" -> "Haryana";
            case "I" -> "Himachal Pradesh";
            case "J" -> "Jammu & Kashmir";
            case "X" -> "Karnataka";
            case "L" -> "Kerala";
            case "K" -> "Kolkata";
            case "Y" -> "Madhya Pradesh";
            case "Z" -> "Maharashtra";
            case "M" -> "Mumbai";
            case "N" -> "North East";
            case "O" -> "Odisha";
            case "P" -> "Punjab";
            case "R" -> "Rajasthan";
            case "T" -> "Tamil Nadu including Chennai";
            case "E" -> "Uttar Pradesh East";
            case "W" -> "Uttar Pradesh West";
            case "V" -> "West Bengal";
            default -> throw new IllegalStateException("Unexpected area code");
        };
        return new Header(original, match.group(3), operator, area, category);
    }
}
