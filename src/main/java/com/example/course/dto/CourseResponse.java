package com.example.course.dto;

import com.example.course.domain.Course;

import java.io.Serializable;

// 캐시가 이 객체를 Redis 에 담을 수 있도록 Serializable 을 붙입니다.
// rating 은 평점 서버가, reviewSummary 는 후기 서버가 준 값입니다.
public record CourseResponse(
        Long id, String title, String teacher, int capacity, int enrolledCount,
        Double rating, String reviewSummary) implements Serializable {

    public static CourseResponse of(Course course, Double rating, String reviewSummary) {
        return new CourseResponse(
                course.getId(), course.getTitle(), course.getTeacher(),
                course.getCapacity(), course.getEnrolledCount(), rating, reviewSummary);
    }
}
