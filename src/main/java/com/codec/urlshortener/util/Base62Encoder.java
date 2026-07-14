package com.codec.urlshortener.util;

/**
 * Encodes numeric IDs into short, URL-safe Base62 strings (0-9, a-z, A-Z).
 * e.g. id 125 -> "21"
 */
public final class Base62Encoder {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    private Base62Encoder() {}

    public static String encode(long value) {
        if (value == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        long v = value;
        while (v > 0) {
            int remainder = (int) (v % BASE);
            sb.append(ALPHABET.charAt(remainder));
            v /= BASE;
        }
        return sb.reverse().toString();
    }
}
