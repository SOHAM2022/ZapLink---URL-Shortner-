package com.urlshortener.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Utility class for generating short codes using Base62 encoding.
 * Base62 uses [0-9, a-z, A-Z] for URL-safe short codes.
 */
@Component
public class Base62Encoder {

    private static final String BASE62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = 62;
    private static final int DEFAULT_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generate a random short code of default length (7 characters).
     * 7 characters provides 62^7 = ~3.5 trillion unique combinations.
     *
     * @return a random Base62 encoded string
     */
    public String generateShortCode() {
        return generateShortCode(DEFAULT_LENGTH);
    }

    /**
     * Generate a random short code of specified length.
     *
     * @param length the desired length of the short code
     * @return a random Base62 encoded string
     */
    public String generateShortCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(BASE62_CHARS.charAt(RANDOM.nextInt(BASE)));
        }
        return sb.toString();
    }

    /**
     * Encode a number to Base62 string.
     *
     * @param num the number to encode
     * @return Base62 encoded string
     */
    public String encode(long num) {
        if (num == 0) {
            return String.valueOf(BASE62_CHARS.charAt(0));
        }

        StringBuilder sb = new StringBuilder();
        while (num > 0) {
            sb.insert(0, BASE62_CHARS.charAt((int) (num % BASE)));
            num /= BASE;
        }
        return sb.toString();
    }

    /**
     * Decode a Base62 string to number.
     *
     * @param str the Base62 string to decode
     * @return the decoded number
     */
    public long decode(String str) {
        long num = 0;
        for (char c : str.toCharArray()) {
            num = num * BASE + BASE62_CHARS.indexOf(c);
        }
        return num;
    }
}
