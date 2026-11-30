package com.vivascruz.nexotracker.summoner;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Summoner settings ({@code app.summoner.*}).
 *
 * @param refreshCooldown minimum time between two refreshes of the same profile; protects the Riot API
 *                        rate limit (a refresh costs four Riot calls)
 */
@Validated
@ConfigurationProperties("app.summoner")
public record SummonerProperties(@DefaultValue("2m") @NotNull Duration refreshCooldown) {}
