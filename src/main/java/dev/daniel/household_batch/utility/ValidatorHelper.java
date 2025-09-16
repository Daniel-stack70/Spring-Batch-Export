package dev.daniel.household_batch.utility;

public class ValidatorHelper {
    public static void notEmpty(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }

    public static void requireDecimal(String value, String field) {
        try {
            new java.math.BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a decimal, got: " + value);
        }
    }

    public static void requireDouble(String value, String field) {
        try {
            Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a double, got: " + value);
        }
    }

    public static void requireDecimalOrNA(String value, String field) {
        if ("NA".equalsIgnoreCase(value)) {
            return;
        }
        requireDecimal(value, field);
    }
}
