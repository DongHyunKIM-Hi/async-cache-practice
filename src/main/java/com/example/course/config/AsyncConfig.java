package com.example.course.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Arrays;
import java.util.concurrent.ThreadPoolExecutor;

// @EnableAsync 는 @Async 를, @EnableResilientMethods 는 @Retryable 을 켜는 스위치입니다.
@Slf4j
@Configuration
@EnableAsync
@EnableResilientMethods
public class AsyncConfig implements AsyncConfigurer {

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

    // 바깥 서버에 묻는 일만 맡는 실행기입니다. 알림이 밀려도 조회가 기다리지 않게 따로 둡니다.
    @Bean
    public ThreadPoolTaskExecutor clientExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("client-");
        return executor;
    }

    // 반환 타입이 void 인 @Async 메서드에서 예외가 나면 스프링이 이 처리기를 부릅니다.
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> log.error("[알림 실패] {}{} 이유: {}",
                method.getName(), Arrays.toString(params), ex.getMessage());
    }
}
