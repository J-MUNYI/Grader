package com.joanmunyi.grading.storage;

import com.joanmunyi.grading.model.RankedStudent;
import com.joanmunyi.grading.service.GradeBook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvGradeBookRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void load_whenFileDoesNotExist_returnsEmptyGradeBook() throws IOException {
        CsvGradeBookRepository repository = new CsvGradeBookRepository(tempDir.resolve("missing.csv"));

        assertTrue(repository.load().getStudents().isEmpty());
    }

    @Test
    void saveThenLoad_roundTripsStudentsAndMarks() throws IOException {
        CsvGradeBookRepository repository = new CsvGradeBookRepository(tempDir.resolve("nested/book.csv"));
        GradeBook original = new GradeBook();
        original.addStudent("S001", "Amina Wanjiru");
        original.addStudent("S002", "Brian Otieno");
        original.recordMark("S001", "Maths", 78.5);
        original.recordMark("S001", "English", 90);
        original.recordMark("S002", "Maths", 42);

        repository.save(original);
        GradeBook loaded = repository.load();

        assertEquals(2, loaded.getStudents().size());
        assertEquals(78.5, loaded.findStudent("S001").orElseThrow().getMarks().get("Maths"));
        assertEquals(90.0, loaded.findStudent("S001").orElseThrow().getMarks().get("English"));
        List<RankedStudent> ranking = loaded.getRanking();
        assertEquals("Amina Wanjiru", ranking.get(0).student().getName());
        assertEquals(84.25, ranking.get(0).average());
    }

    @Test
    void load_withMalformedLine_failsWithALineNumber() throws IOException {
        Path file = tempDir.resolve("bad.csv");
        Files.writeString(file, "STUDENT,S001,Amina\nMARK,S001,Maths\n");

        IOException error = assertThrows(IOException.class, () -> new CsvGradeBookRepository(file).load());

        assertTrue(error.getMessage().contains("line 2"));
    }

    @Test
    void load_withOutOfRangeMark_failsClearly() throws IOException {
        Path file = tempDir.resolve("bad-mark.csv");
        Files.writeString(file, "STUDENT,S001,Amina\nMARK,S001,Maths,150\n");

        IOException error = assertThrows(IOException.class, () -> new CsvGradeBookRepository(file).load());

        assertTrue(error.getMessage().contains("line 2"));
    }

    @Test
    void rankingExport_writesHeaderAndOneRowPerRankedStudent() throws IOException {
        GradeBook gradeBook = new GradeBook();
        gradeBook.addStudent("S001", "Amina");
        gradeBook.recordMark("S001", "Maths", 75);
        Path target = tempDir.resolve("exports/ranking.csv");

        RankingCsvExporter.export(gradeBook.getRanking(), target);

        assertEquals(List.of("Rank,Admission Number,Name,Average,Grade", "1,S001,Amina,75.00,A"),
                Files.readAllLines(target));
    }
}
