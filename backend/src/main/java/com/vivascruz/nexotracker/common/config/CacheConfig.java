package com.vivascruz.nexotracker.common.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Enables {@code @Cacheable}. Spring Boot creates a Caffeine cache manager from {@code spring.cache.*}:
 * short-lived copies of Riot data that many visitors request (rankings), to protect the rate limit.
 */
@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CacheConfig {

    public static final String APEX_LEAGUES = "riot-apex-leagues";
    public static final String LEAGUE_ENTRIES = "riot-league-entries";
}
