package com.joanmunyi.grading;

import com.joanmunyi.grading.service.GradeBook;
import com.joanmunyi.grading.storage.CsvGradeBookRepository;
import com.joanmunyi.grading.ui.ConsoleUi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Entry point. Optional argument: path of the data file (default: data/gradebook.csv).
 */
public class Main {

    public static void main(String[] args) {
        Path dataFile = Path.of(args.length > 0 ? args[0] : "data/gradebook.csv");
        CsvGradeBookRepository repository = new CsvGradeBookRepository(dataFile);

        GradeBook gradeBook;
        try {
            gradeBook = repository.load();
        } catch (IOException e) {
            System.err.println("Could not read " + dataFile + ": " + e.getMessage());
            System.err.println("Fix or remove the file and run again.");
            System.exit(1);
            return;
        }

        BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new ConsoleUi(gradeBook, repository, input, System.out, Path.of("exports/class-ranking.csv")).run();
    }
}
