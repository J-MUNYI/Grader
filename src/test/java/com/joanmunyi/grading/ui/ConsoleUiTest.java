package com.joanmunyi.grading.ui;

import com.joanmunyi.grading.service.GradeBook;
import com.joanmunyi.grading.storage.CsvGradeBookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Drives the whole menu with scripted input, the way a teacher would type it. */
class ConsoleUiTest {

    @TempDir
    Path tempDir;

    private String runSession(String... lines) throws IOException {
        CsvGradeBookRepository repository = new CsvGradeBookRepository(tempDir.resolve("book.csv"));
        GradeBook gradeBook = repository.load();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(String.join("\n", lines) + "\n"));

        new ConsoleUi(gradeBook, repository, in, out, tempDir.resolve("ranking.csv")).run();

        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void teacherCanAddStudentsEnterMarksAndSeeTheRanking() throws IOException {
        String output = runSession(
                "1", "S001", "Amina Wanjiru",
                "1", "S002", "Brian Otieno",
                "3", "S001", "Maths", "82", "English", "76", "",
                "3", "S002", "Maths", "38", "English", "41", "",
                "6",
                "0");

        assertTrue(output.contains("Added S001 - Amina Wanjiru."));
        assertTrue(output.contains("79.00"));
        assertTrue(output.contains("39.50"));
        // Amina (A) ranks first, Brian (E) second
        assertTrue(output.indexOf("Amina Wanjiru", output.indexOf("Class ranking"))
                < output.indexOf("Brian Otieno", output.indexOf("Class ranking")));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void invalidMarksAreRejectedAndAskedAgain() throws IOException {
        String output = runSession(
                "1", "S001", "Amina",
                "3", "S001", "Maths", "abc", "150", "-5", "64", "",
                "4", "S001",
                "0");

        assertTrue(output.contains("Please enter a number"));
        assertTrue(output.contains("A mark must be between 0 and 100."));
        assertTrue(output.contains("Average: 64.00   Grade: B"));
    }

    @Test
    void dataIsSavedAndReloadedBetweenSessions() throws IOException {
        runSession("1", "S001", "Amina", "3", "S001", "Maths", "55", "", "0");

        String secondSession = runSession("5", "0");

        assertTrue(secondSession.contains("S001"));
        assertTrue(secondSession.contains("55.00"));
    }

    @Test
    void endOfInputExitsCleanlyWithoutAnError() throws IOException {
        String output = runSession("1", "S001");   // input ends halfway through adding a student

        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void gradingKeyListsEveryBand() throws IOException {
        String output = runSession("9", "0");

        assertTrue(output.contains("A : 70 and above"));
        assertTrue(output.contains("B : 60 to below 70"));
        assertTrue(output.contains("C : 50 to below 60"));
        assertTrue(output.contains("D : 40 to below 50"));
        assertTrue(output.contains("E : 0 to below 40"));
        assertEquals(1, output.split("Goodbye\\.", -1).length - 1);
    }
}
