package com.example.course.notice;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

// 알림 메일을 보내는 척만 합니다. 메일 서버가 느려서 한 통에 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class NoticeSender {

    // 실습용: 주소마다 몇 번째로 보내는지 셉니다.
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();

    // 부른 쪽은 기다리지 않습니다. 알림은 noticeExecutor 의 스레드가 보냅니다.
    // 메일 서버가 바쁘다는 예외가 나면 0.5초, 1초를 기다렸다가 최대 두 번 더 보냅니다.
    @Async("noticeExecutor")
    @Retryable(includes = NoticeServerBusyException.class, maxRetries = 2, delay = 500, multiplier = 2)
    public void send(String to, String title) {
        int attempt = attempts.merge(to, 1, Integer::sum);
        log.info("[알림] 보내기 시작 to={} ({}번째 시도)", to, attempt);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        // 실습용 규칙 1: nobody 로 시작하는 주소는 없는 주소라서 늘 실패합니다.
        if (to.startsWith("nobody")) {
            throw new IllegalArgumentException("없는 주소입니다: " + to);
        }
        // 실습용 규칙 2: busy 로 시작하는 주소는 메일 서버가 바빠서 처음 두 번 실패합니다.
        if (to.startsWith("busy") && attempt <= 2) {
            throw new NoticeServerBusyException("메일 서버가 바쁩니다");
        }
        log.info("[알림] 보내기 끝 to={} title={}", to, title);
    }
}
