package com.vivascruz.nexotracker.ranking;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Ranked tiers. Apex tiers (MASTER and above) are one ladder per server; the others are split into
 * divisions I-IV and paged by Riot.
 */
public enum RankedTier {
    IRON,
    BRONZE,
    SILVER,
    GOLD,
    PLATINUM,
    EMERALD,
    DIAMOND,
    MASTER,
    GRANDMASTER,
    CHALLENGER;

    static final Set<String> DIVISIONS = Set.of("I", "II", "III", "IV");

    public boolean isApex() {
        return this == MASTER || this == GRANDMASTER || this == CHALLENGER;
    }

    public static RankedTier fromCode(String code) {
        String normalized = code == null ? "" : code.trim();
        return Arrays.stream(values())
                .filter(tier -> tier.name().equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unsupported tier '%s'. Supported: %s"
                        .formatted(
                                normalized,
                                Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", ")))));
    }
}
