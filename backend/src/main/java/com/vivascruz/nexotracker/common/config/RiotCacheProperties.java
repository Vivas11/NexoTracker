package com.vivascruz.nexotracker.common.config;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Lifetime of the cached Riot data ({@code app.cache.*}).
 *
 * @param rankingsTtl         ranked ladders (league-v4)
 * @param championRotationTtl free champion rotation (champion-v3), changes weekly
 * @param platformStatusTtl   server maintenances and incidents (lol-status-v4)
 * @param riotIdsTtl          Riot IDs of ranking players (account-v1); they rarely change
 */
@Validated
@ConfigurationProperties("app.cache")
public record RiotCacheProperties(
        @DefaultValue("10m") @NotNull Duration rankingsTtl,
        @DefaultValue("1h") @NotNull Duration championRotationTtl,
        @DefaultValue("2m") @NotNull Duration platformStatusTtl,
        @DefaultValue("24h") @NotNull Duration riotIdsTtl) {}
