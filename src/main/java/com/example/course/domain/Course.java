package com.example.course.domain;

import com.example.course.exception.CourseFullException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String teacher;
    private int capacity;
    private int enrolledCount;

    public Course(String title, String teacher, int capacity, int enrolledCount) {
        this.title = title;
        this.teacher = teacher;
        this.capacity = capacity;
        this.enrolledCount = enrolledCount;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    // 신청 인원을 한 명 늘립니다. 정원이 찼으면 예외를 던집니다.
    public void addStudent() {
        if (enrolledCount >= capacity) {
            throw new CourseFullException("정원이 찼습니다: " + title);
        }
        enrolledCount++;
    }
}
