package com.example.course.controller;

import com.example.course.dto.ApiResponse;
import com.example.course.dto.CourseResponse;
import com.example.course.dto.CourseSummaryResponse;
import com.example.course.dto.CourseUpdateRequest;
import com.example.course.dto.EnrollRequest;
import com.example.course.dto.EnrollResponse;
import com.example.course.service.CourseService;
import com.example.course.service.EnrollmentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    public ApiResponse<List<CourseSummaryResponse>> getCourses() {
        return ApiResponse.ok(courseService.getCourses());
    }

    @GetMapping("/{id}")
    public ApiResponse<CourseResponse> getCourse(@PathVariable Long id) {
        return ApiResponse.ok(courseService.getCourse(id));
    }

    @PatchMapping("/{id}")
    public ApiResponse<CourseSummaryResponse> updateCourse(
            @PathVariable Long id, @Valid @RequestBody CourseUpdateRequest request) {
        return ApiResponse.ok(courseService.update(id, request));
    }

    @PostMapping("/{id}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnrollResponse> enroll(
            @PathVariable Long id, @Valid @RequestBody EnrollRequest request) {
        return ApiResponse.ok(enrollmentService.enroll(id, request));
    }
}
