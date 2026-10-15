package com.joanmunyi.grading.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Rounding {

    private Rounding() {
    }

    /** Rounds to two decimal places, halves rounding up (59.995 becomes 60.00). */
    public static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
