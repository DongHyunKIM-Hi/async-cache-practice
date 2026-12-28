package com.example.course.config;

import com.example.course.domain.Course;
import com.example.course.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 켤 때마다 비워지는 테이블에 실습용 강좌를 넣습니다. 번호가 문제의 예시와 같아야 하므로 순서를 바꾸지 않습니다.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;

    @Override
    public void run(String... args) {
        // 강좌 1: 자리가 넉넉합니다
        courseRepository.save(new Course("스프링 입문", "김코드", 30, 0));
        // 강좌 2: 정원이 찼고, 후기 서버가 느립니다
        courseRepository.save(new Course("JPA 실전", "이쿼리", 10, 10));
        // 강좌 3: 평점 서버가 처음 한 번 실패합니다
        courseRepository.save(new Course("배포 자동화", "박배포", 20, 5));
    }
}
