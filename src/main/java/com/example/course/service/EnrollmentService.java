package com.example.course.service;

import com.example.course.domain.Course;
import com.example.course.domain.Enrollment;
import com.example.course.dto.EnrollRequest;
import com.example.course.dto.EnrollResponse;
import com.example.course.event.EnrolledEvent;
import com.example.course.exception.NotFoundException;
import com.example.course.repository.CourseRepository;
import com.example.course.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ApplicationEventPublisher eventPublisher;

    // 신청 인원이 바뀌므로 기억해 둔 상세를 지웁니다.
    @Transactional
    @CacheEvict(value = "course", key = "#courseId")
    public EnrollResponse enroll(Long courseId, EnrollRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("강좌를 찾을 수 없습니다: " + courseId));
        Enrollment enrollment = enrollmentRepository.save(new Enrollment(course, request.email()));
        // 신청을 받았다고 알리기만 합니다. 누가 듣고 무엇을 하는지는 이 서비스가 모릅니다.
        eventPublisher.publishEvent(new EnrolledEvent(enrollment.getId(), request.email(), course.getTitle()));
        // 정원이 찼으면 여기서 예외가 나고, 위에서 저장한 신청도 함께 취소(롤백)됩니다.
        course.addStudent();
        return new EnrollResponse(enrollment.getId(), courseId, enrollment.getEmail());
    }
}
