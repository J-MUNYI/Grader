package com.joanmunyi.grading.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeTest {

    @ParameterizedTest(name = "average {0} gives grade {1}")
    @CsvSource({
            "0,E", "39.99,E",
            "40,D", "49.99,D",
            "50,C", "59.99,C",
            "60,B", "69.99,B",
            "70,A", "85,A", "100,A"
    })
    void fromAverage_respectsEveryBoundary(double average, Grade expected) {
        assertEquals(expected, Grade.fromAverage(average));
    }

    @Test
    void fromAverage_rejectsValuesOutsideZeroToHundred() {
        assertThrows(IllegalArgumentException.class, () -> Grade.fromAverage(-0.01));
        assertThrows(IllegalArgumentException.class, () -> Grade.fromAverage(100.01));
        assertThrows(IllegalArgumentException.class, () -> Grade.fromAverage(Double.NaN));
    }
}
