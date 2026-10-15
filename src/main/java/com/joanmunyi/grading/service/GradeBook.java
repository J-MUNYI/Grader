package com.joanmunyi.grading.service;

import com.joanmunyi.grading.model.Grade;
import com.joanmunyi.grading.model.RankedStudent;
import com.joanmunyi.grading.model.Student;
import com.joanmunyi.grading.model.Validation;
import com.joanmunyi.grading.util.Rounding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The class register: holds every student, records marks and works out averages and rankings.
 * This class contains the business rules and has no input or output of its own.
 */
public class GradeBook {

    private final Map<String, Student> students = new LinkedHashMap<>();

    public Student addStudent(String admissionNumber, String name) {
        Student student = new Student(admissionNumber, name);
        if (students.containsKey(student.getAdmissionNumber())) {
            throw new IllegalArgumentException(
                    "A student with admission number " + student.getAdmissionNumber() + " already exists.");
        }
        students.put(student.getAdmissionNumber(), student);
        return student;
    }

    public boolean removeStudent(String admissionNumber) {
        return students.remove(Student.normalizeAdmissionNumber(admissionNumber)) != null;
    }

    public Optional<Student> findStudent(String admissionNumber) {
        return Optional.ofNullable(students.get(Student.normalizeAdmissionNumber(admissionNumber)));
    }

    /** All students in the order they were added. */
    public List<Student> getStudents() {
        return List.copyOf(students.values());
    }

    /**
     * Records a mark for a student. Subject names are matched ignoring case, so "maths" and "Maths"
     * are treated as one subject (the first spelling used is kept).
     */
    public void recordMark(String admissionNumber, String subject, double mark) {
        Student student = findStudent(admissionNumber).orElseThrow(() -> new IllegalArgumentException(
                "No student with admission number " + Student.normalizeAdmissionNumber(admissionNumber) + "."));
        Validation.requireValidMark(mark);
        student.setMark(canonicalSubject(subject), mark);
    }

    /** Every subject that has at least one mark, in the order first used. */
    public List<String> getSubjects() {
        Map<String, String> byLowerCase = new LinkedHashMap<>();
        for (Student student : students.values()) {
            for (String subject : student.getMarks().keySet()) {
                byLowerCase.putIfAbsent(subject.toLowerCase(Locale.ROOT), subject);
            }
        }
        return List.copyOf(byLowerCase.values());
    }

    /**
     * Ranks students by average, highest first. Students with identical averages share a rank and the
     * next rank is skipped (1, 2, 2, 4). Students with no marks are left out. Ties are listed by name.
     */
    public List<RankedStudent> getRanking() {
        List<Student> sorted = students.values().stream()
                .filter(Student::hasMarks)
                .sorted(Comparator.comparingDouble(Student::getAverage).reversed()
                        .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Student::getAdmissionNumber))
                .toList();

        List<RankedStudent> ranking = new ArrayList<>();
        int position = 0;
        int rank = 0;
        Double previousAverage = null;
        for (Student student : sorted) {
            position++;
            double average = student.getAverage();
            if (previousAverage == null || Double.compare(average, previousAverage) != 0) {
                rank = position;
            }
            ranking.add(new RankedStudent(rank, student, average, Grade.fromAverage(average)));
            previousAverage = average;
        }
        return List.copyOf(ranking);
    }

    public Optional<RankedStudent> findRanking(String admissionNumber) {
        String normalized = Student.normalizeAdmissionNumber(admissionNumber);
        return getRanking().stream()
                .filter(r -> r.student().getAdmissionNumber().equals(normalized))
                .findFirst();
    }

    /** Class-wide figures, or empty when no student has any marks yet. */
    public Optional<ClassStatistics> getStatistics() {
        List<RankedStudent> ranking = getRanking();
        if (ranking.isEmpty()) {
            return Optional.empty();
        }

        double total = 0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        Map<Grade, Integer> distribution = new EnumMap<>(Grade.class);
        for (Grade grade : Grade.values()) {
            distribution.put(grade, 0);
        }
        for (RankedStudent ranked : ranking) {
            total += ranked.average();
            highest = Math.max(highest, ranked.average());
            lowest = Math.min(lowest, ranked.average());
            distribution.merge(ranked.grade(), 1, Integer::sum);
        }

        Map<String, Double> subjectAverages = new LinkedHashMap<>();
        for (String subject : getSubjects()) {
            double subjectTotal = 0;
            int count = 0;
            for (Student student : students.values()) {
                Double mark = student.getMarks().get(subject);
                if (mark != null) {
                    subjectTotal += mark;
                    count++;
                }
            }
            subjectAverages.put(subject, Rounding.round2(subjectTotal / count));
        }

        return Optional.of(new ClassStatistics(
                students.size(),
                ranking.size(),
                Rounding.round2(total / ranking.size()),
                highest,
                lowest,
                distribution,
                subjectAverages));
    }

    private String canonicalSubject(String subject) {
        String trimmed = Validation.requireSafeText(subject, "Subject");
        for (String existing : getSubjects()) {
            if (existing.equalsIgnoreCase(trimmed)) {
                return existing;
            }
        }
        return trimmed;
    }
}
