package com.joanmunyi.grading.model;

/** One row of the class ranking. Students with equal averages share a rank. */
public record RankedStudent(int rank, Student student, double average, Grade grade) {
}
