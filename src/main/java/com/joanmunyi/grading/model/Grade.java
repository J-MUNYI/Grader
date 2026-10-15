package com.joanmunyi.grading.model;

/**
 * Letter grades and the average each one starts at.
 * Declared from highest to lowest so {@link #fromAverage(double)} can return the first match.
 *
 * <pre>
 *   A : 70 and above
 *   B : 60 to below 70
 *   C : 50 to below 60
 *   D : 40 to below 50
 *   E : 0 to below 40
 * </pre>
 */
public enum Grade {
    A(70.0, "70 and above"),
    B(60.0, "60 to below 70"),
    C(50.0, "50 to below 60"),
    D(40.0, "40 to below 50"),
    E(0.0, "0 to below 40");

    private final double minimumAverage;
    private final String rangeDescription;

    Grade(double minimumAverage, String rangeDescription) {
        this.minimumAverage = minimumAverage;
        this.rangeDescription = rangeDescription;
    }

    public double getMinimumAverage() {
        return minimumAverage;
    }

    public String getRangeDescription() {
        return rangeDescription;
    }

    /** Maps an average between 0 and 100 to its letter grade. */
    public static Grade fromAverage(double average) {
        Validation.requireValidMark(average);
        for (Grade grade : values()) {
            if (average >= grade.minimumAverage) {
                return grade;
            }
        }
        throw new IllegalStateException("No grade matched average " + average);
    }
}
