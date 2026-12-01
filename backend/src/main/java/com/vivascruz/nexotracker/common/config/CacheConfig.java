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
    /** Riot IDs (account-v1 by PUUID) of ranking players: one small entry per player. */
    public static final String RIOT_IDS = "riot-ids";

    private static final long MAXIMUM_ENTRIES = 500;
    private static final long MAXIMUM_RIOT_IDS = 20_000;

    @Bean
    CacheManagerCustomizer<CaffeineCacheManager> riotCaches(RiotCacheProperties properties) {
        return manager -> {
            register(manager, APEX_LEAGUES, properties.rankingsTtl(), MAXIMUM_ENTRIES);
            register(manager, LEAGUE_ENTRIES, properties.rankingsTtl(), MAXIMUM_ENTRIES);
            register(manager, CHAMPION_ROTATIONS, properties.championRotationTtl(), MAXIMUM_ENTRIES);
            register(manager, PLATFORM_STATUS, properties.platformStatusTtl(), MAXIMUM_ENTRIES);
            register(manager, RIOT_IDS, properties.riotIdsTtl(), MAXIMUM_RIOT_IDS);
        };
    }

    private static void register(CaffeineCacheManager manager, String name, Duration ttl, long maximumSize) {
        manager.registerCustomCache(
                name,
                Caffeine.newBuilder()
                        .maximumSize(maximumSize)
                        .expireAfterWrite(ttl)
                        .build());
    }
}
