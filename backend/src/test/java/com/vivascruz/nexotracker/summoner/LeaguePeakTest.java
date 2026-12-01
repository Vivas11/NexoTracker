package com.vivascruz.nexotracker.summoner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LeaguePeakTest {

    @Test
    void standingsAreOrderedByTierThenDivisionThenLp() {
        assertThat(LeaguePeak.compare("PLATINUM", "IV", 0, "GOLD", "I", 99)).isPositive();
        assertThat(LeaguePeak.compare("GOLD", "I", 0, "GOLD", "II", 99)).isPositive();
        assertThat(LeaguePeak.compare("GOLD", "II", 40, "GOLD", "II", 57)).isNegative();
        assertThat(LeaguePeak.compare("challenger", "I", 500, "GRANDMASTER", "I", 900))
                .isPositive();
        assertThat(LeaguePeak.compare("MASTER", "I", 120, "MASTER", "I", 120)).isZero();
    }

    @Test
    void peakOnlyGoesUp() {
        LeaguePeak peak = new LeaguePeak("p-1", "RANKED_SOLO_5x5", "EMERALD", "III", 20, 1L);

        assertThat(peak.raiseTo("EMERALD", "IV", 99, 2L)).isFalse();
        assertThat(peak.getDivision()).isEqualTo("III");
        assertThat(peak.getReachedAt()).isEqualTo(1L);

        assertThat(peak.raiseTo("DIAMOND", "IV", null, 3L)).isTrue();
        assertThat(peak.getTier()).isEqualTo("DIAMOND");
        assertThat(peak.getLeaguePoints()).isZero();
        assertThat(peak.getReachedAt()).isEqualTo(3L);
    }
}
