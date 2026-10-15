package com.joanmunyi.grading.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentTest {

    @Test
    void average_isMeanOfAllMarks() {
        Student student = new Student("S001", "Amina");
        student.setMark("Maths", 80);
        student.setMark("English", 70);
        student.setMark("Science", 60);

        assertEquals(70.0, student.getAverage());
        assertEquals(Grade.A, student.getGrade());
    }

    @Test
    void average_isRoundedToTwoDecimalsAndGradeUsesTheRoundedValue() {
        Student student = new Student("S001", "Amina");
        student.setMark("Maths", 59.99);
        student.setMark("English", 60.00);
        student.setMark("Science", 60.00);
        // true mean is 59.9966..., which displays and grades as 60.00 (B)
        assertEquals(60.0, student.getAverage());
        assertEquals(Grade.B, student.getGrade());
    }

    @Test
    void setMark_replacesAnExistingMarkForTheSameSubject() {
        Student student = new Student("S001", "Amina");
        student.setMark("Maths", 40);
        student.setMark("Maths", 90);

        assertEquals(1, student.getMarks().size());
        assertEquals(90.0, student.getAverage());
    }

    @Test
    void average_withNoMarks_throws() {
        Student student = new Student("S001", "Amina");

        assertFalse(student.hasMarks());
        assertThrows(IllegalStateException.class, student::getAverage);
    }

    @Test
    void setMark_rejectsMarksOutsideZeroToHundred() {
        Student student = new Student("S001", "Amina");

        assertThrows(IllegalArgumentException.class, () -> student.setMark("Maths", -1));
        assertThrows(IllegalArgumentException.class, () -> student.setMark("Maths", 100.5));
        assertFalse(student.hasMarks());
    }

    @Test
    void marks_ofZeroAndOneHundredAreAccepted() {
        Student student = new Student("S001", "Amina");
        student.setMark("Maths", 0);
        student.setMark("English", 100);

        assertTrue(student.hasMarks());
        assertEquals(50.0, student.getAverage());
    }

    @Test
    void admissionNumber_isNormalisedToUpperCaseAndTrimmed() {
        assertEquals("S001", new Student("  s001 ", "Amina").getAdmissionNumber());
    }

    @Test
    void constructor_rejectsBlankNamesAndCommas() {
        assertThrows(IllegalArgumentException.class, () -> new Student("S001", "  "));
        assertThrows(IllegalArgumentException.class, () -> new Student("S001", "Doe, Jane"));
        assertThrows(IllegalArgumentException.class, () -> new Student("", "Amina"));
    }
}
