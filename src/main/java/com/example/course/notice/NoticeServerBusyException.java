package com.example.course.notice;

// 메일 서버가 잠깐 바빠서 받지 못했다는 예외입니다.
public class NoticeServerBusyException extends RuntimeException {

    public NoticeServerBusyException(String message) {
        super(message);
    }
}
