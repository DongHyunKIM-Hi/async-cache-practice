package com.example.course.dto;

import com.example.course.domain.Course;

// rating 은 평점 서버가, reviewSummary 는 후기 서버가 준 값입니다.
public record CourseResponse(
        Long id, String title, String teacher, int capacity, int enrolledCount,
        Double rating, String reviewSummary) {

    public static CourseResponse of(Course course, Double rating, String reviewSummary) {
        return new CourseResponse(
                course.getId(), course.getTitle(), course.getTeacher(),
                course.getCapacity(), course.getEnrolledCount(), rating, reviewSummary);
    }
}
