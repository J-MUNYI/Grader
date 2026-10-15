package com.joanmunyi.grading.ui;

import com.joanmunyi.grading.model.Grade;
import com.joanmunyi.grading.model.RankedStudent;
import com.joanmunyi.grading.model.Student;
import com.joanmunyi.grading.model.Validation;
import com.joanmunyi.grading.service.ClassStatistics;
import com.joanmunyi.grading.service.GradeBook;
import com.joanmunyi.grading.storage.CsvGradeBookRepository;
import com.joanmunyi.grading.storage.RankingCsvExporter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Text menu for teachers. Reads from and writes to the streams it is given, which keeps it testable.
 * Every change is saved to disk straight away.
 */
public class ConsoleUi {

    /** Thrown when the input stream ends (Ctrl+D / Ctrl+Z), so the program can exit cleanly. */
    private static class InputEnded extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final GradeBook gradeBook;
    private final CsvGradeBookRepository repository;
    private final BufferedReader in;
    private final PrintStream out;
    private final Path exportFile;

    public ConsoleUi(GradeBook gradeBook, CsvGradeBookRepository repository,
                     BufferedReader in, PrintStream out, Path exportFile) {
        this.gradeBook = gradeBook;
        this.repository = repository;
        this.in = in;
        this.out = out;
        this.exportFile = exportFile;
    }

    public void run() {
        out.println();
        out.println("=== Student Grading System ===");
        out.println("Data file: " + repository.getFile());
        try {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = prompt("Choose an option: ").trim();
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> removeStudent();
                    case "3" -> enterMarks();
                    case "4" -> viewStudentReport();
                    case "5" -> listStudents();
                    case "6" -> showRanking();
                    case "7" -> showStatistics();
                    case "8" -> exportRanking();
                    case "9" -> showGradingKey();
                    case "0" -> running = false;
                    default -> out.println("Please enter a number from the menu.");
                }
            }
        } catch (InputEnded e) {
            out.println();
        }
        out.println("Goodbye.");
    }

    // ---------------------------------------------------------------- menu actions

    private void addStudent() {
        String admissionNumber = prompt("Admission number: ");
        String name = prompt("Student name: ");
        try {
            Student student = gradeBook.addStudent(admissionNumber, name);
            persist();
            out.println("Added " + student.getAdmissionNumber() + " - " + student.getName() + ".");
        } catch (IllegalArgumentException e) {
            out.println("Could not add student: " + e.getMessage());
        }
    }

    private void removeStudent() {
        String admissionNumber = prompt("Admission number to remove: ");
        try {
            Optional<Student> student = gradeBook.findStudent(admissionNumber);
            if (student.isEmpty()) {
                out.println("No student with that admission number.");
                return;
            }
            String confirm = prompt("Remove " + student.get().getName() + " and all their marks? (y/n): ");
            if (confirm.trim().equalsIgnoreCase("y")) {
                gradeBook.removeStudent(admissionNumber);
                persist();
                out.println("Student removed.");
            } else {
                out.println("Cancelled.");
            }
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private void enterMarks() {
        String admissionNumber = prompt("Admission number: ");
        Optional<Student> student;
        try {
            student = gradeBook.findStudent(admissionNumber);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return;
        }
        if (student.isEmpty()) {
            out.println("No student with that admission number. Add them first (option 1).");
            return;
        }

        out.println("Entering marks for " + student.get().getName()
                + ". Entering a subject that already has a mark replaces it.");
        while (true) {
            String subject = prompt("Subject (leave blank to finish): ").trim();
            if (subject.isEmpty()) {
                return;
            }
            double mark = promptMark("Mark for " + subject + " (0-100): ");
            try {
                gradeBook.recordMark(admissionNumber, subject, mark);
                persist();
                out.printf(Locale.ROOT, "Saved: %s = %s%n", subject, formatNumber(mark));
            } catch (IllegalArgumentException e) {
                out.println("Could not save mark: " + e.getMessage());
            }
        }
    }

    private void viewStudentReport() {
        String admissionNumber = prompt("Admission number: ");
        try {
            Optional<Student> found = gradeBook.findStudent(admissionNumber);
            if (found.isEmpty()) {
                out.println("No student with that admission number.");
                return;
            }
            Student student = found.get();
            out.println();
            out.println("Report: " + student.getAdmissionNumber() + " - " + student.getName());
            if (!student.hasMarks()) {
                out.println("  No marks recorded yet.");
                return;
            }
            for (Map.Entry<String, Double> entry : student.getMarks().entrySet()) {
                out.printf(Locale.ROOT, "  %-24s %6.2f%n", entry.getKey(), entry.getValue());
            }
            RankedStudent ranked = gradeBook.findRanking(admissionNumber).orElseThrow();
            out.printf(Locale.ROOT, "  Average: %.2f   Grade: %s   Class rank: %d of %d%n",
                    ranked.average(), ranked.grade(), ranked.rank(), gradeBook.getRanking().size());
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private void listStudents() {
        List<Student> students = gradeBook.getStudents();
        if (students.isEmpty()) {
            out.println("No students yet. Use option 1 to add one.");
            return;
        }
        int nameWidth = Math.max(4, students.stream().mapToInt(s -> s.getName().length()).max().orElse(4));
        String rowFormat = "%-12s %-" + nameWidth + "s %8s %9s %6s%n";
        out.println();
        out.printf(Locale.ROOT, rowFormat, "Adm No", "Name", "Subjects", "Average", "Grade");
        for (Student student : students) {
            String average = student.hasMarks() ? String.format(Locale.ROOT, "%.2f", student.getAverage()) : "-";
            String grade = student.hasMarks() ? student.getGrade().name() : "-";
            out.printf(Locale.ROOT, rowFormat, student.getAdmissionNumber(), student.getName(),
                    student.getMarks().size(), average, grade);
        }
        out.println();
        out.println(students.size() + " student(s).");
    }

    private void showRanking() {
        List<RankedStudent> ranking = gradeBook.getRanking();
        if (ranking.isEmpty()) {
            out.println("No marks recorded yet, so there is no ranking to show.");
            return;
        }
        int nameWidth = Math.max(4, ranking.stream().mapToInt(r -> r.student().getName().length()).max().orElse(4));
        String rowFormat = "%-6s %-12s %-" + nameWidth + "s %9s %6s%n";
        out.println();
        out.println("Class ranking");
        out.printf(Locale.ROOT, rowFormat, "Rank", "Adm No", "Name", "Average", "Grade");
        for (RankedStudent ranked : ranking) {
            out.printf(Locale.ROOT, rowFormat, ranked.rank(), ranked.student().getAdmissionNumber(),
                    ranked.student().getName(), String.format(Locale.ROOT, "%.2f", ranked.average()), ranked.grade());
        }
        long unranked = gradeBook.getStudents().stream().filter(s -> !s.hasMarks()).count();
        if (unranked > 0) {
            out.println();
            out.println(unranked + " student(s) with no marks are not ranked.");
        }
    }

    private void showStatistics() {
        Optional<ClassStatistics> maybeStats = gradeBook.getStatistics();
        if (maybeStats.isEmpty()) {
            out.println("No marks recorded yet, so there are no statistics to show.");
            return;
        }
        ClassStatistics stats = maybeStats.get();
        out.println();
        out.println("Class statistics");
        out.println("  Students:        " + stats.totalStudents() + " (" + stats.studentsWithMarks() + " with marks)");
        out.printf(Locale.ROOT, "  Class average:   %.2f%n", stats.classAverage());
        out.printf(Locale.ROOT, "  Highest average: %.2f%n", stats.highestAverage());
        out.printf(Locale.ROOT, "  Lowest average:  %.2f%n", stats.lowestAverage());
        out.println();
        out.println("  Grade distribution");
        for (Grade grade : Grade.values()) {
            out.printf(Locale.ROOT, "    %s (%s): %d%n", grade, grade.getRangeDescription(),
                    stats.gradeDistribution().get(grade));
        }
        out.println();
        out.println("  Subject averages");
        stats.subjectAverages().forEach((subject, average) ->
                out.printf(Locale.ROOT, "    %-24s %6.2f%n", subject, average));
    }

    private void exportRanking() {
        List<RankedStudent> ranking = gradeBook.getRanking();
        if (ranking.isEmpty()) {
            out.println("No marks recorded yet, so there is nothing to export.");
            return;
        }
        try {
            RankingCsvExporter.export(ranking, exportFile);
            out.println("Ranking exported to " + exportFile.toAbsolutePath());
        } catch (IOException e) {
            out.println("Could not export ranking: " + e.getMessage());
        }
    }

    private void showGradingKey() {
        out.println();
        out.println("Grading key (based on a student's average mark)");
        for (Grade grade : Grade.values()) {
            out.println("  " + grade + " : " + grade.getRangeDescription());
        }
    }

    // ---------------------------------------------------------------- helpers

    private void printMenu() {
        out.println();
        out.println("1. Add student");
        out.println("2. Remove student");
        out.println("3. Enter or update marks");
        out.println("4. View a student's report");
        out.println("5. List all students");
        out.println("6. Class ranking");
        out.println("7. Class statistics");
        out.println("8. Export ranking to CSV");
        out.println("9. Show grading key");
        out.println("0. Exit");
    }

    private String prompt(String message) {
        out.print(message);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputEnded();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Keeps asking until the teacher types a number between 0 and 100. */
    private double promptMark(String message) {
        while (true) {
            String text = prompt(message).trim();
            try {
                return Validation.requireValidMark(Double.parseDouble(text));
            } catch (NumberFormatException e) {
                out.println("Please enter a number, for example 72.5");
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void persist() {
        try {
            repository.save(gradeBook);
        } catch (IOException e) {
            out.println("Warning: could not save data: " + e.getMessage());
        }
    }

    private static String formatNumber(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
