package com.vivascruz.nexotracker.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * General API settings ({@code app.api.*}).
 *
 * @param title       title shown in the OpenAPI document
 * @param description description shown in the OpenAPI document
 */
@ConfigurationProperties("app.api")
public record ApiProperties(
        @DefaultValue("NexoTracker API") String title,
        @DefaultValue("League of Legends statistics backed by the Riot Games API") String description) {}
