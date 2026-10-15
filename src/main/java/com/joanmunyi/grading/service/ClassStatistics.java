package com.joanmunyi.grading.service;

import com.joanmunyi.grading.model.Grade;

import java.util.Map;

/** Summary figures for the whole class. */
public record ClassStatistics(
        int totalStudents,
        int studentsWithMarks,
        double classAverage,
        double highestAverage,
        double lowestAverage,
        Map<Grade, Integer> gradeDistribution,
        Map<String, Double> subjectAverages) {
}
