package com.joanmunyi.grading.storage;

import com.joanmunyi.grading.model.RankedStudent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Writes a class ranking to a CSV file that opens in Excel or Google Sheets. */
public final class RankingCsvExporter {

    private RankingCsvExporter() {
    }

    public static void export(List<RankedStudent> ranking, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Rank,Admission Number,Name,Average,Grade");
        for (RankedStudent ranked : ranking) {
            lines.add(String.format(Locale.ROOT, "%d,%s,%s,%.2f,%s",
                    ranked.rank(),
                    ranked.student().getAdmissionNumber(),
                    ranked.student().getName(),
                    ranked.average(),
                    ranked.grade()));
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
