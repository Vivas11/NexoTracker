package com.vivascruz.nexotracker.ranking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Ranking settings ({@code app.ranking.*}).
 *
 * <p>Riot ladders only carry PUUIDs, so each untracked player costs one account-v1 call to be named.
 * Names are cached ({@code app.cache.riot-ids-ttl}); these limits bound the calls of a single request so
 * a development key (20 calls/s, 100 calls/2 min) is not exhausted by one page.
 *
 * @param nameLookups           maximum uncached Riot ID lookups per ranking request (0 disables them)
 * @param nameLookupConcurrency lookups running at the same time
 */
@Validated
@ConfigurationProperties("app.ranking")
public record RankingProperties(
        @DefaultValue("50") @Min(0) @Max(300) int nameLookups,
        @DefaultValue("4") @Min(1) @Max(20) int nameLookupConcurrency) {}
