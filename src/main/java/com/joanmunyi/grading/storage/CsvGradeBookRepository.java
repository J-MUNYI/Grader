package com.joanmunyi.grading.storage;

import com.joanmunyi.grading.model.Student;
import com.joanmunyi.grading.service.GradeBook;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads a {@link GradeBook} as a plain CSV file so records survive between runs.
 *
 * <pre>
 *   STUDENT,admissionNumber,name
 *   MARK,admissionNumber,subject,mark
 * </pre>
 */
public class CsvGradeBookRepository {

    private static final String HEADER = "# Grading system data file. Lines: STUDENT,admission,name | MARK,admission,subject,mark";

    private final Path file;

    public CsvGradeBookRepository(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /** Loads the register, or returns an empty one if the file does not exist yet. */
    public GradeBook load() throws IOException {
        GradeBook gradeBook = new GradeBook();
        if (!Files.exists(file)) {
            return gradeBook;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int lineNumber = i + 1;
            String[] parts = line.split(",", -1);
            try {
                switch (parts[0]) {
                    case "STUDENT" -> {
                        requireParts(parts, 3, lineNumber);
                        gradeBook.addStudent(parts[1], parts[2]);
                    }
                    case "MARK" -> {
                        requireParts(parts, 4, lineNumber);
                        gradeBook.recordMark(parts[1], parts[2], Double.parseDouble(parts[3].trim()));
                    }
                    default -> throw new IOException(
                            "Unrecognised record type '" + parts[0] + "' at line " + lineNumber + " of " + file);
                }
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid data at line " + lineNumber + " of " + file + ": " + e.getMessage(), e);
            }
        }
        return gradeBook;
    }

    /** Writes the register to a temporary file first, then moves it into place, so a crash cannot corrupt it. */
    public void save(GradeBook gradeBook) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Student student : gradeBook.getStudents()) {
            lines.add("STUDENT," + student.getAdmissionNumber() + "," + student.getName());
        }
        for (Student student : gradeBook.getStudents()) {
            student.getMarks().forEach((subject, mark) ->
                    lines.add("MARK," + student.getAdmissionNumber() + "," + subject + "," + formatMark(mark)));
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Path.of(file.toAbsolutePath() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private void requireParts(String[] parts, int expected, int lineNumber) throws IOException {
        if (parts.length != expected) {
            throw new IOException("Invalid data at line " + lineNumber + " of " + file
                    + ": expected " + expected + " fields but found " + parts.length);
        }
    }

    private static String formatMark(double mark) {
        return BigDecimal.valueOf(mark).stripTrailingZeros().toPlainString();
    }
}
