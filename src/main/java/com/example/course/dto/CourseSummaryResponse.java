package com.example.course.dto;

import com.example.course.domain.Course;

public record CourseSummaryResponse(Long id, String title, int capacity, int enrolledCount) {

    public static CourseSummaryResponse from(Course course) {
        return new CourseSummaryResponse(
                course.getId(), course.getTitle(), course.getCapacity(), course.getEnrolledCount());
    }
}
