package com.vivascruz.nexotracker.common.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * General API settings ({@code app.api.*}).
 *
 * @param basePath    prefix applied to every application REST controller (default {@code /api})
 * @param title       title shown in the OpenAPI document
 * @param description description shown in the OpenAPI document
 */
@Validated
@ConfigurationProperties("app.api")
public record ApiProperties(
        @DefaultValue("/api") @NotBlank @Pattern(regexp = "^/[a-zA-Z0-9/_-]*[a-zA-Z0-9]$") String basePath,
        @DefaultValue("NexoTracker API") String title,
        @DefaultValue("League of Legends statistics backed by the Riot Games API") String description) {}
