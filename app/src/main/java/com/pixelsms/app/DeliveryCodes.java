package com.pixelsms.app;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

final class DeliveryCodes {
    private static final Pattern REFERENCE = Pattern.compile(
        "(?i)\\b(booking|order|ref(?:erence)?)(?:\\s+(?:no\\.?|number|id|ref(?:erence)?\\.?))?"
            + "\\s*[:#=–-]?\\s*([a-z0-9-]{4,32})(?![a-z0-9-])");
    private static final Pattern DELIVERED = Pattern.compile(
        "(?i)\\b(?:successfully delivered|delivered successfully|"
            + "(?:has been|was|is)\\s+delivered|delivered\\s+(?:on|at|to|against))\\b");
    private static final Pattern UNCERTAIN = Pattern.compile(
        "(?i)\\b(?:not|never|failed|unable|undelivered|pending|cancel(?:led|ed)|"
            + "if|when|will|scheduled|expected|out for delivery|attempt(?:ed)?|re-?deliver\\w*)\\b");
    private static final long MAX_GAP = 30L * 24 * 60 * 60 * 1000;

    private record Key(String thread, String sender, String reference) {}
    private final Map<Key, Long> confirmations = new HashMap<>();

    void recordConfirmation(String thread, String sender, String body, long date) {
        if (date <= 0 || body == null || !DELIVERED.matcher(body).find() ||
            UNCERTAIN.matcher(body).find() || !OtpCodes.find(body).isEmpty()) return;
        Key key = key(thread, sender, body);
        if (key != null) confirmations.merge(key, date, Math::max);
    }

    boolean wasDelivered(String thread, String sender, String body, long date) {
        if (date <= 0 || !OtpCodes.isDeliveryCode(body)) return false;
        Long confirmation = confirmations.get(key(thread, sender, body));
        return confirmation != null && confirmation > date && confirmation - date <= MAX_GAP;
    }

    private static Key key(String thread, String sender, String body) {
        if (thread == null || thread.isBlank() || sender == null || sender.isBlank()) return null;
        var match = REFERENCE.matcher(body);
        String reference = null;
        while (match.find()) {
            String value = match.group(2);
            if (value.chars().noneMatch(Character::isDigit)) continue;
            String kind = match.group(1).toLowerCase(Locale.ROOT);
            String candidate = (kind.startsWith("ref") ? "ref" : kind) + ":" + value.toUpperCase(Locale.ROOT);
            if (reference != null && !reference.equals(candidate)) return null;
            reference = candidate;
        }
        return reference == null ? null : new Key(thread, sender.trim().toUpperCase(Locale.ROOT), reference);
    }
}
