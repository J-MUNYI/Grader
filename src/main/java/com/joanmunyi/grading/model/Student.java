package com.joanmunyi.grading.model;

import com.joanmunyi.grading.util.Rounding;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A student and the marks recorded for them, one mark per subject. */
public class Student {

    private final String admissionNumber;
    private final String name;
    private final Map<String, Double> marks = new LinkedHashMap<>();

    public Student(String admissionNumber, String name) {
        this.admissionNumber = normalizeAdmissionNumber(admissionNumber);
        this.name = Validation.requireSafeText(name, "Name");
    }

    /** Admission numbers are stored trimmed and upper-case, so "s001" and "S001" are the same student. */
    public static String normalizeAdmissionNumber(String admissionNumber) {
        return Validation.requireSafeText(admissionNumber, "Admission number").toUpperCase();
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public String getName() {
        return name;
    }

    /** Adds the mark for a subject, or replaces it if one already exists. */
    public void setMark(String subject, double mark) {
        marks.put(Validation.requireSafeText(subject, "Subject"), Validation.requireValidMark(mark));
    }

    public Map<String, Double> getMarks() {
        return Collections.unmodifiableMap(marks);
    }

    public boolean hasMarks() {
        return !marks.isEmpty();
    }

    /** Mean of all recorded marks, rounded to two decimals. Throws if no marks exist yet. */
    public double getAverage() {
        if (marks.isEmpty()) {
            throw new IllegalStateException(name + " has no marks recorded yet.");
        }
        double total = 0;
        for (double mark : marks.values()) {
            total += mark;
        }
        return Rounding.round2(total / marks.size());
    }

    /** Grade for the rounded average, so the grade always agrees with the average that is displayed. */
    public Grade getGrade() {
        return Grade.fromAverage(getAverage());
    }
}
