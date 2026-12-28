package com.example.course.notice;

import com.example.course.event.EnrolledEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// 신청 이벤트를 듣고 알림을 보냅니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class EnrollmentNoticeListener {

    private final NoticeSender noticeSender;

    // 신청 트랜잭션이 커밋된 뒤에 부릅니다. 정원이 차서 롤백되면 부르지 않으므로 알림도 나가지 않습니다.
    @TransactionalEventListener
    public void sendNotice(EnrolledEvent event) {
        log.info("[신청 이벤트] 받았습니다 enrollmentId={}", event.enrollmentId());
        noticeSender.send(event.email(), event.courseTitle() + " 신청을 받았습니다");
    }
}
