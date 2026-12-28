package com.example.course.service;

import com.example.course.client.RatingClient;
import com.example.course.client.ReviewClient;
import com.example.course.domain.Course;
import com.example.course.dto.CourseResponse;
import com.example.course.dto.CourseSummaryResponse;
import com.example.course.dto.CourseUpdateRequest;
import com.example.course.exception.NotFoundException;
import com.example.course.repository.CourseRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final RatingClient ratingClient;
    private final ReviewClient reviewClient;

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getCourses() {
        return courseRepository.findAllByOrderByIdAsc().stream()
                .map(CourseSummaryResponse::from)
                .toList();
    }

    // 바깥 서버를 기다리는 동안 DB 연결을 붙잡지 않으려고 @Transactional 을 붙이지 않았습니다.
    public CourseResponse getCourse(Long courseId) {
        Course course = findCourse(courseId);
        Double rating = ratingClient.getRating(courseId);
        String reviewSummary = reviewClient.getSummary(courseId);
        return CourseResponse.of(course, rating, reviewSummary);
    }

    @Transactional
    public CourseSummaryResponse update(Long courseId, CourseUpdateRequest request) {
        Course course = findCourse(courseId);
        course.changeTitle(request.title());
        return CourseSummaryResponse.from(course);
    }

    private Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("강좌를 찾을 수 없습니다: " + courseId));
    }
}
