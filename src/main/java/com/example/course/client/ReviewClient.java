package com.example.course.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// 바깥 후기 서버에 묻는 척만 합니다. 답을 받는 데 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class ReviewClient {

    public String getSummary(Long courseId) {
        log.info("[후기 서버] 묻기 시작 courseId={}", courseId);
        // 실습용 규칙: 2번 강좌는 후기가 많아서 답을 받는 데 3초가 걸립니다.
        long millis = courseId == 2 ? 3000 : 1000;
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        log.info("[후기 서버] 묻기 끝 courseId={}", courseId);
        return "예제가 많아서 따라가기 좋습니다";
    }
}
