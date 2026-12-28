package com.example.course.event;

// "신청을 받았다"는 사실을 담는 이벤트입니다. 이미 일어난 일이므로 이름을 과거형으로 짓습니다.
public record EnrolledEvent(Long enrollmentId, String email, String courseTitle) {
}
