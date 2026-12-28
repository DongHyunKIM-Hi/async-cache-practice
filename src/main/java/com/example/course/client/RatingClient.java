package com.example.course.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// 바깥 평점 서버에 묻는 척만 합니다. 답을 받는 데 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class RatingClient {

    private final Map<Long, Integer> calls = new ConcurrentHashMap<>();

    public Double getRating(Long courseId) {
        int call = calls.merge(courseId, 1, Integer::sum);
        log.info("[평점 서버] 묻기 시작 courseId={}", courseId);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        // 실습용 규칙: 3번 강좌는 앱을 켠 뒤 처음 물었을 때만 실패합니다.
        if (courseId == 3 && call == 1) {
            throw new IllegalStateException("평점 서버가 응답하지 않습니다");
        }
        log.info("[평점 서버] 묻기 끝 courseId={}", courseId);
        return 4.5;
    }
}
