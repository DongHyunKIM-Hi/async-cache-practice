package com.example.course.service;

import com.example.course.dto.EnrollRequest;
import com.example.course.dto.EnrollResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentWriter enrollmentWriter;

    // 한 번에 한 요청만 들어옵니다. write 가 돌아오면 커밋까지 끝난 뒤이므로, 다음 요청은 늘어난 인원을 봅니다.
    @CacheEvict(value = "course", key = "#courseId")
    public synchronized EnrollResponse enroll(Long courseId, EnrollRequest request) {
        return enrollmentWriter.write(courseId, request);
    }
}
