package com.example.course.service;

import com.example.course.domain.Course;
import com.example.course.domain.Enrollment;
import com.example.course.dto.EnrollRequest;
import com.example.course.dto.EnrollResponse;
import com.example.course.exception.NotFoundException;
import com.example.course.notice.NoticeSender;
import com.example.course.repository.CourseRepository;
import com.example.course.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NoticeSender noticeSender;

    @Transactional
    public EnrollResponse enroll(Long courseId, EnrollRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("강좌를 찾을 수 없습니다: " + courseId));
        Enrollment enrollment = enrollmentRepository.save(new Enrollment(course, request.email()));
        noticeSender.send(request.email(), course.getTitle() + " 신청을 받았습니다");
        // 정원이 찼으면 여기서 예외가 나고, 위에서 저장한 신청도 함께 취소(롤백)됩니다.
        course.addStudent();
        return new EnrollResponse(enrollment.getId(), courseId, enrollment.getEmail());
    }
}
