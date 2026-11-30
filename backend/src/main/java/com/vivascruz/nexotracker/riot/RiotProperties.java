package com.vivascruz.nexotracker.riot;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Riot Games API settings ({@code app.riot.*}), validated at startup.
 *
 * @param apiKey         developer or production key ({@code RIOT_API_KEY}); never commit it
 * @param connectTimeout maximum time to open a connection to the Riot API
 * @param readTimeout    maximum time to wait for a Riot API response
 */
@Validated
@ConfigurationProperties("app.riot")
public record RiotProperties(
        @NotBlank(message = "must be set through the RIOT_API_KEY environment variable") String apiKey,
        @DefaultValue("5s") @NotNull Duration connectTimeout,
        @DefaultValue("10s") @NotNull Duration readTimeout) {}
