package com.joanmunyi.grading.service;

import com.joanmunyi.grading.model.Grade;
import com.joanmunyi.grading.model.RankedStudent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeBookTest {

    private GradeBook gradeBook;

    @BeforeEach
    void setUp() {
        gradeBook = new GradeBook();
    }

    private void addWithSingleMark(String admission, String name, double mark) {
        gradeBook.addStudent(admission, name);
        gradeBook.recordMark(admission, "Maths", mark);
    }

    @Test
    void addStudent_rejectsDuplicateAdmissionNumbersIgnoringCase() {
        gradeBook.addStudent("S001", "Amina");

        assertThrows(IllegalArgumentException.class, () -> gradeBook.addStudent("s001", "Someone Else"));
    }

    @Test
    void recordMark_forUnknownStudent_throws() {
        assertThrows(IllegalArgumentException.class, () -> gradeBook.recordMark("S999", "Maths", 50));
    }

    @Test
    void recordMark_treatsSubjectNamesAsCaseInsensitive() {
        gradeBook.addStudent("S001", "Amina");
        gradeBook.addStudent("S002", "Brian");
        gradeBook.recordMark("S001", "Mathematics", 70);
        gradeBook.recordMark("S002", "mathematics", 50);

        assertEquals(List.of("Mathematics"), gradeBook.getSubjects());
    }

    @Test
    void ranking_ordersByAverageHighestFirst() {
        addWithSingleMark("S001", "Low", 35);
        addWithSingleMark("S002", "High", 91);
        addWithSingleMark("S003", "Middle", 62);

        List<RankedStudent> ranking = gradeBook.getRanking();

        assertEquals(List.of("High", "Middle", "Low"),
                ranking.stream().map(r -> r.student().getName()).toList());
        assertEquals(List.of(1, 2, 3), ranking.stream().map(RankedStudent::rank).toList());
        assertEquals(List.of(Grade.A, Grade.B, Grade.E), ranking.stream().map(RankedStudent::grade).toList());
    }

    @Test
    void ranking_givesTiedStudentsTheSameRankAndSkipsTheNext() {
        addWithSingleMark("S001", "Alice", 80);
        addWithSingleMark("S002", "Bob", 65);
        addWithSingleMark("S003", "Carol", 65);
        addWithSingleMark("S004", "Dan", 40);

        List<Integer> ranks = gradeBook.getRanking().stream().map(RankedStudent::rank).toList();

        assertEquals(List.of(1, 2, 2, 4), ranks);
    }

    @Test
    void ranking_listsTiedStudentsAlphabetically() {
        addWithSingleMark("S001", "Zane", 65);
        addWithSingleMark("S002", "Abel", 65);

        List<String> names = gradeBook.getRanking().stream().map(r -> r.student().getName()).toList();

        assertEquals(List.of("Abel", "Zane"), names);
    }

    @Test
    void ranking_leavesOutStudentsWithNoMarks() {
        addWithSingleMark("S001", "Has Marks", 70);
        gradeBook.addStudent("S002", "No Marks");

        List<RankedStudent> ranking = gradeBook.getRanking();

        assertEquals(1, ranking.size());
        assertEquals("Has Marks", ranking.get(0).student().getName());
    }

    @Test
    void ranking_onEmptyBook_isEmpty() {
        assertTrue(gradeBook.getRanking().isEmpty());
        assertTrue(gradeBook.getStatistics().isEmpty());
    }

    @Test
    void removeStudent_removesThemFromTheRanking() {
        addWithSingleMark("S001", "Alice", 80);
        addWithSingleMark("S002", "Bob", 60);

        assertTrue(gradeBook.removeStudent("s001"));
        assertFalse(gradeBook.removeStudent("S001"));
        assertEquals(1, gradeBook.getRanking().size());
        assertEquals(1, gradeBook.getRanking().get(0).rank());
    }

    @Test
    void statistics_summariseTheClass() {
        gradeBook.addStudent("S001", "Alice");
        gradeBook.addStudent("S002", "Bob");
        gradeBook.addStudent("S003", "NoMarks");
        gradeBook.recordMark("S001", "Maths", 80);
        gradeBook.recordMark("S001", "English", 60);   // average 70 -> A
        gradeBook.recordMark("S002", "Maths", 30);
        gradeBook.recordMark("S002", "English", 40);   // average 35 -> E

        ClassStatistics stats = gradeBook.getStatistics().orElseThrow();

        assertEquals(3, stats.totalStudents());
        assertEquals(2, stats.studentsWithMarks());
        assertEquals(52.5, stats.classAverage());
        assertEquals(70.0, stats.highestAverage());
        assertEquals(35.0, stats.lowestAverage());
        assertEquals(1, stats.gradeDistribution().get(Grade.A));
        assertEquals(1, stats.gradeDistribution().get(Grade.E));
        assertEquals(0, stats.gradeDistribution().get(Grade.C));
        assertEquals(55.0, stats.subjectAverages().get("Maths"));
        assertEquals(50.0, stats.subjectAverages().get("English"));
    }
}
