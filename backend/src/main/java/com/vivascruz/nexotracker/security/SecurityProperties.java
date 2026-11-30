package com.vivascruz.nexotracker.security;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Security settings ({@code app.security.*}), validated at startup.
 *
 * @param cors cross-origin settings
 */
@Validated
@ConfigurationProperties("app.security")
public record SecurityProperties(@Valid @DefaultValue Cors cors) {

    /**
     * @param allowedOrigins origin patterns allowed to call the API from a browser, e.g.
     *                       {@code http://localhost:4200}. Empty means same-origin only.
     */
    public record Cors(@DefaultValue List<String> allowedOrigins) {}
}
