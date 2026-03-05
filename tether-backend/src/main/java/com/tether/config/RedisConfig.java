package com.tether.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class RedisConfig {
    // Basic setup, Spring Boot auto-configuration handles RedisConnectionFactory
}
