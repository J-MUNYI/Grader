package com.joanmunyi.grading.model;

/** Shared input checks, so bad data is rejected the same way wherever it enters the system. */
public final class Validation {

    public static final double MIN_MARK = 0.0;
    public static final double MAX_MARK = 100.0;
    private static final int MAX_TEXT_LENGTH = 60;

    private Validation() {
    }

    /**
     * Returns the trimmed text, or throws if it is blank, too long, or contains a comma or line break
     * (those characters would corrupt the CSV data file).
     */
    public static String requireSafeText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(fieldName + " must be at most " + MAX_TEXT_LENGTH + " characters.");
        }
        if (trimmed.contains(",") || trimmed.contains("\n") || trimmed.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " cannot contain commas or line breaks.");
        }
        return trimmed;
    }

    public static double requireValidMark(double mark) {
        if (Double.isNaN(mark) || mark < MIN_MARK || mark > MAX_MARK) {
            throw new IllegalArgumentException(
                    "A mark must be between " + (int) MIN_MARK + " and " + (int) MAX_MARK + ".");
        }
        return mark;
    }
}
