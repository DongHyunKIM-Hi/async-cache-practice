package com.example.course.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

// @Async 를 켜는 스위치입니다.
@Configuration
@EnableAsync
public class AsyncConfig {

    // 알림만 맡는 실행기입니다. @Async("noticeExecutor") 로 이 이름을 가리킵니다.
    @Bean
    public ThreadPoolTaskExecutor noticeExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);     // 평소에는 스레드 2개가 알림을 보냅니다
        executor.setQueueCapacity(100);  // 둘 다 바쁘면 100건까지 줄을 세웁니다
        executor.setMaxPoolSize(4);      // 줄까지 가득 차면 스레드를 4개까지 늘립니다
        executor.setThreadNamePrefix("notice-");
        // 그래도 넘치면 거절하지 않고, 맡긴 스레드가 직접 보냅니다.
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }
}
