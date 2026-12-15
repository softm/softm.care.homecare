package net.softm.care.homecare;

/** Normalizes decoded institution phone numbers without guessing missing digits. */
final class DialNumber {
    private DialNumber() {}

    static String normalize(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.startsWith("//")) value = value.substring(2);
        StringBuilder number = new StringBuilder();
        int digits = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int digit = Character.digit(c, 10);
            if (digit >= 0) { number.append((char) ('0' + digit)); digits++; }
            else if (c == '+' && number.length() == 0) number.append(c);
            else if (Character.isWhitespace(c) || Character.isSpaceChar(c)
                    || c == '-' || c == '(' || c == ')' || c == '.') { /* visual separators */ }
            else return null; // Reject labels, multiple numbers, extensions and service codes.
        }
        return digits >= 7 && digits <= 15 ? number.toString() : null;
    }
}
