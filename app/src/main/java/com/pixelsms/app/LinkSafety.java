package com.pixelsms.app;

import java.net.IDN;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class LinkSafety {
    private static final Set<String> SHORTENERS = Set.of(
        "bit.ly", "tinyurl.com", "t.co", "is.gd", "cutt.ly", "rebrand.ly", "ow.ly", "shorturl.at");
    private static final Set<String> CAUTION_TLDS = Set.of("xyz", "top", "click", "zip", "mov");
    private static final Set<String> IMPERSONATION_TERMS = Set.of("sbi", "hdfc", "icici", "paytm", "upi");
    private static final Set<String> OFFICIAL_DOMAINS = Set.of(
        "sbi.co.in", "bank.sbi", "onlinesbi.sbi", "onlinesbi.com", "hdfcbank.com",
        "icicibank.com", "paytm.com", "npci.org.in");

    record Result(URI destination, String domain, List<String> warnings) {}

    static Result inspect(String value) {
        try {
            if (value.indexOf('\\') >= 0) return null;
            URI uri = URI.create(value.contains("://") ? value : "https://" + value);
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            String authority = uri.getRawAuthority();
            if ((!scheme.equals("https") && !scheme.equals("http")) || authority == null ||
                authority.contains("@") || authority.contains("%")) return null;
            String[] parts = authority.split(":", -1);
            if (parts.length > 2 || (parts.length == 2 && !parts[1].matches("[0-9]{1,5}"))) return null;
            int port = parts.length == 2 ? Integer.parseInt(parts[1]) : -1;
            if (port == 0 || port > 65535) return null;
            String domain = IDN.toASCII(parts[0], IDN.USE_STD3_ASCII_RULES).toLowerCase(Locale.ROOT);
            if (domain.endsWith(".")) domain = domain.substring(0, domain.length() - 1);
            if (domain.isBlank() || !domain.contains(".")) return null;
            URI destination = URI.create(scheme + "://" + domain + (port < 0 ? "" : ":" + port) +
                uri.getRawPath() + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()) +
                (uri.getRawFragment() == null ? "" : "#" + uri.getRawFragment()));
            List<String> warnings = new ArrayList<>();
            if (scheme.equals("http")) warnings.add("This link uses an unencrypted connection.");
            if (domain.contains("xn--")) warnings.add("This internationalized domain may contain look-alike characters.");
            if (SHORTENERS.stream().anyMatch(host -> under(domainOf(destination), host))) {
                warnings.add("This short link hides the real destination.");
            }
            if (CAUTION_TLDS.contains(domain.substring(domain.lastIndexOf('.') + 1))) {
                warnings.add("Check this domain ending carefully.");
            }
            if (IMPERSONATION_TERMS.stream().anyMatch(term -> domainOf(destination).matches(".*[.-]?" + term + "[.-].*")) &&
                OFFICIAL_DOMAINS.stream().noneMatch(host -> under(domainOf(destination), host))) {
                warnings.add("This domain may be impersonating a bank or payment service.");
            }
            if (destination.getPath().toLowerCase(Locale.ROOT).endsWith(".apk")) {
                warnings.add("This link points to an Android installer.");
            }
            return new Result(destination, domain, List.copyOf(warnings));
        } catch (IllegalArgumentException malformed) {
            return null;
        }
    }

    private static String domainOf(URI uri) {
        String host = uri.getHost();
        return host == null ? "" : host;
    }

    private static boolean under(String domain, String parent) {
        return domain.equals(parent) || domain.endsWith("." + parent);
    }
}
