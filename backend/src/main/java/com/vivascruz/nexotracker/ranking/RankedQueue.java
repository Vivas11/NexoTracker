package com.vivascruz.nexotracker.ranking;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import java.util.Arrays;

/** Ranked queues with a ladder. Accepts the Riot name or a short alias in URLs ({@code solo}, {@code flex}). */
public enum RankedQueue {
    RANKED_SOLO_5x5("solo"),
    RANKED_FLEX_SR("flex");

    private final String alias;

    RankedQueue(String alias) {
        this.alias = alias;
    }

    public static RankedQueue fromCode(String code) {
        String normalized = code == null ? "" : code.trim();
        return Arrays.stream(values())
                .filter(queue -> queue.name().equalsIgnoreCase(normalized) || queue.alias.equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        "Unsupported queue '%s'. Supported: solo, flex, RANKED_SOLO_5x5, RANKED_FLEX_SR."
                                .formatted(normalized)));
    }
}
