package com.example.course.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

// @Cacheable 과 @CacheEvict 를 켜는 스위치입니다.
@Configuration
@EnableCaching
public class CacheConfig {
}
