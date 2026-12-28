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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final RatingClient ratingClient;
    private final ReviewClient reviewClient;
    private final ThreadPoolTaskExecutor clientExecutor;

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getCourses() {
        return courseRepository.findAllByOrderByIdAsc().stream()
                .map(CourseSummaryResponse::from)
                .toList();
    }

    // 바깥 서버를 기다리는 동안 DB 연결을 붙잡지 않으려고 @Transactional 을 붙이지 않았습니다.
    // 한 번 만든 상세를 강좌 번호로 기억해 둡니다.
    @Cacheable(value = "course", key = "#courseId")
    public CourseResponse getCourse(Long courseId) {
        Course course = findCourse(courseId);
        // 두 서버에 함께 묻습니다. 평점이 실패하면 null 로 채웁니다.
        CompletableFuture<Double> rating = CompletableFuture
                .supplyAsync(() -> ratingClient.getRating(courseId), clientExecutor)
                .exceptionally(e -> null);
        // 후기는 1.5초까지만 기다리고, 늦거나 실패하면 null 로 채웁니다.
        CompletableFuture<String> reviewSummary = CompletableFuture
                .supplyAsync(() -> reviewClient.getSummary(courseId), clientExecutor)
                .completeOnTimeout(null, 1500, TimeUnit.MILLISECONDS)
                .exceptionally(e -> null);
        return rating.thenCombine(reviewSummary, (r, s) -> CourseResponse.of(course, r, s)).join();
    }

    // 제목이 바뀌므로 기억해 둔 상세를 지웁니다.
    @Transactional
    @CacheEvict(value = "course", key = "#courseId")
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
