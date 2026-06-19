package com.idcardmaker.service;

import java.util.Locale;
import java.util.regex.Pattern;

public final class LicenseService {

    private static final Pattern KEY_PATTERN = Pattern.compile("IDCMK-[A-Z0-9]{5}-[A-Z0-9]{5}-[A-Z0-9]{5}-[A-Z0-9]{2}");
    private static final String DEMO_DATA = "BULKIDCARD2026";
    private static final int PRODUCT_SALT = 0x5A17;

    public boolean isValidLicenseKey(String rawKey) {
        if (rawKey == null) return false;
        String key = rawKey.trim().toUpperCase(Locale.ROOT);
        if (!KEY_PATTERN.matcher(key).matches()) return false;

        String compact = key.replace("-", "");
        String payload = compact.substring(5, compact.length() - 2);
        String expected = checksum(payload);
        return compact.endsWith(expected);
    }

    public String getDemoLicenseKey() {
        return formatKey(DEMO_DATA);
    }

    public String generateLicenseKey(String seed) {
        return formatKey(seed == null || seed.isBlank() ? DEMO_DATA : seed.trim().toUpperCase(Locale.ROOT));
    }

    private String formatKey(String seed) {
        String normalized = seed.replaceAll("[^A-Z0-9]", "");
        StringBuilder payload = new StringBuilder(normalized);
        while (payload.length() < 15) {
            payload.append('X');
        }
        payload.setLength(15);
        String checksum = checksum(payload.toString());
        return "IDCMK-"
                + payload.substring(0, 5)
                + "-" + payload.substring(5, 10)
                + "-" + payload.substring(10, 15)
                + "-" + checksum;
    }

    private String checksum(String payload) {
        long acc = PRODUCT_SALT;
        for (int i = 0; i < payload.length(); i++) {
            acc = (acc * 131 + payload.charAt(i) * (i + 7)) % 1296;
        }
        int value = (int) acc;
        return String.valueOf(toBase36(value / 36)) + toBase36(value % 36);
    }

    private char toBase36(int value) {
        if (value < 10) {
            return (char) ('0' + value);
        }
        return (char) ('A' + (value - 10));
    }
}
