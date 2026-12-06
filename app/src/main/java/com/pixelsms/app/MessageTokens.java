package com.pixelsms.app;

import android.util.Patterns;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

final class MessageTokens {
    record Token(int start, int end, String value, boolean sensitive) {}

    static List<Token> extract(String text, String otp) {
        List<Token> tokens = new ArrayList<>();
        Matcher links = Patterns.WEB_URL.matcher(text);
        while (links.find()) {
            int end = links.end();
            while (end > links.start() && ".,!?;:".indexOf(text.charAt(end - 1)) >= 0) end--;
            if (end > links.start()) {
                tokens.add(new Token(links.start(), end, text.substring(links.start(), end), false));
            }
        }
        if (!otp.isEmpty()) {
            Matcher code = java.util.regex.Pattern.compile("(?<![0-9])" + otp + "(?![0-9])").matcher(text);
            while (code.find()) {
                if (available(tokens, code.start(), code.end())) {
                    tokens.add(new Token(code.start(), code.end(), otp, true));
                }
            }
        }
        Matcher phones = Patterns.PHONE.matcher(text);
        while (phones.find()) {
            String number = phones.group();
            long digits = number.chars().filter(Character::isDigit).count();
            if (digits >= 10 && digits <= 15 && available(tokens, phones.start(), phones.end())) {
                tokens.add(new Token(phones.start(), phones.end(), number, false));
            }
        }
        tokens.sort(java.util.Comparator.comparingInt(Token::start));
        return tokens;
    }

    private static boolean available(List<Token> tokens, int start, int end) {
        for (Token token : tokens) {
            if (start < token.end() && end > token.start()) return false;
        }
        return true;
    }
}
