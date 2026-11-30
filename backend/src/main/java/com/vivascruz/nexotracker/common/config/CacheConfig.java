package com.vivascruz.nexotracker.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Short-lived copies of Riot data that many visitors request, to protect the rate limit. Spring Boot
 * creates the Caffeine cache manager; each cache gets its own lifetime from {@code app.cache.*}.
 */
@Configuration(proxyBeanMethods = false)
@EnableCaching
@EnableConfigurationProperties(RiotCacheProperties.class)
public class CacheConfig {

    public static final String APEX_LEAGUES = "riot-apex-leagues";
    public static final String LEAGUE_ENTRIES = "riot-league-entries";
    public static final String CHAMPION_ROTATIONS = "riot-champion-rotations";
    public static final String PLATFORM_STATUS = "riot-platform-status";

    private static final long MAXIMUM_ENTRIES = 500;

    @Bean
    CacheManagerCustomizer<CaffeineCacheManager> riotCaches(RiotCacheProperties properties) {
        return manager -> {
            register(manager, APEX_LEAGUES, properties.rankingsTtl());
            register(manager, LEAGUE_ENTRIES, properties.rankingsTtl());
            register(manager, CHAMPION_ROTATIONS, properties.championRotationTtl());
            register(manager, PLATFORM_STATUS, properties.platformStatusTtl());
        };
    }

    private static void register(CaffeineCacheManager manager, String name, Duration ttl) {
        manager.registerCustomCache(
                name,
                Caffeine.newBuilder()
                        .maximumSize(MAXIMUM_ENTRIES)
                        .expireAfterWrite(ttl)
                        .build());
    }
}
