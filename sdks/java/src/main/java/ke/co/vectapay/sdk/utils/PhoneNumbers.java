package ke.co.vectapay.sdk.utils;

import java.util.regex.Pattern;

/** Normalizes Kenyan phone numbers to the {@code 254XXXXXXXXX} shape the API expects. */
public final class PhoneNumbers {
    private static final Pattern KENYAN_PHONE_REGEX = Pattern.compile("^254[17]\\d{8}$");
    private static final Pattern LOCAL_WITH_LEADING_ZERO = Pattern.compile("^0[17]\\d{8}$");
    private static final Pattern LOCAL_WITHOUT_LEADING_ZERO = Pattern.compile("^[17]\\d{8}$");
    private static final Pattern STRIP_CHARS = Pattern.compile("[\\s\\-()+]");

    private PhoneNumbers() {
    }

    /**
     * Normalizes a Kenyan phone number to {@code 254XXXXXXXXX}. Accepts {@code 0712345678},
     * {@code +254712345678}, {@code 712345678}, or {@code 254712345678}. Throws if the number
     * cannot be normalized into that shape.
     */
    public static String formatPhoneNumber(String phone) {
        String normalized = normalize(phone);
        if (normalized == null) {
            throw new IllegalArgumentException(
                "Invalid phone number: \"" + phone + "\". Expected a Kenyan number in any of these formats: "
                    + "0712345678, +254712345678, 254712345678.");
        }
        return normalized;
    }

    /** Returns the normalized number, or {@code null} if {@code phone} isn't a recognizable Kenyan number. */
    public static String normalize(String phone) {
        String cleaned = STRIP_CHARS.matcher(phone).replaceAll("").trim();
        if (cleaned.isEmpty()) return null;

        if (KENYAN_PHONE_REGEX.matcher(cleaned).matches()) {
            return cleaned;
        }
        if (LOCAL_WITH_LEADING_ZERO.matcher(cleaned).matches()) {
            return "254" + cleaned.substring(1);
        }
        if (LOCAL_WITHOUT_LEADING_ZERO.matcher(cleaned).matches()) {
            return "254" + cleaned;
        }
        return null;
    }

    public static boolean isValid(String phone) {
        return normalize(phone) != null;
    }
}
