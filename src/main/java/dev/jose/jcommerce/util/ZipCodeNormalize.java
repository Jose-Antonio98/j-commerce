package dev.jose.jcommerce.util;

public class ZipCodeNormalize {

    public static String normalizeZipCode(String zipCode) {
        if (zipCode == null) {
            return null;
        }

        String normalized = zipCode.strip();
        return normalized.matches("\\d{5}-\\d{3}")
                ? normalized.replace("-", "")
                : normalized;
    }
}
