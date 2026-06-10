package util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public final class TextUtils {
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private TextUtils() {
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static String trimToNull(String value) {
        String trimmed = trimToEmpty(value);
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String removeAccents(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized).replaceAll("").replace('đ', 'd').replace('Đ', 'D');
    }

    public static String normalizeSearch(String value) {
        return removeAccents(trimToEmpty(value).toLowerCase());
    }

    public static String extractCodePrefix(String value) {
        String raw = trimToEmpty(value);
        if (raw.contains(" - ")) {
            return raw.split(" - ", 2)[0].trim();
        }
        return raw;
    }

    public static String getGivenName(String fullName) {
        String trimmed = trimToEmpty(fullName);
        if (trimmed.isEmpty()) {
            return "";
        }
        int lastSpace = trimmed.lastIndexOf(' ');
        return lastSpace >= 0 ? trimmed.substring(lastSpace + 1) : trimmed;
    }
}
