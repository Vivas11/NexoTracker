package com.vivascruz.nexotracker.match;

import static com.vivascruz.nexotracker.match.RiotMatchFixtures.OPPONENT;
import static com.vivascruz.nexotracker.match.RiotMatchFixtures.PLAYER;
import static com.vivascruz.nexotracker.match.RiotMatchFixtures.riotMatch;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

/** Statistics queries over stored matches (on H2, MySQL mode). Fixture: Ahri (win) vs Zed (loss), queue 420. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MatchParticipantRepositoryTest {

    private final MatchMapper mapper = new MatchMapper();

    @Autowired
    private MatchRepository matches;

    @Autowired
    private MatchParticipantRepository participants;

    @BeforeEach
    void setUp() {
        matches.saveAndFlush(mapper.fromRiot(riotMatch("LA1_1")));
        matches.saveAndFlush(mapper.fromRiot(riotMatch("LA1_2")));
    }

    @Test
    void summarizesTheChampionsOfAPlayer() {
        assertThat(participants.summarizePlayerChampions(PLAYER, null)).singleElement().satisfies(row -> {
            assertThat(row.championName()).isEqualTo("Ahri");
            assertThat(row.games()).isEqualTo(2L);
            assertThat(row.wins()).isEqualTo(2L);
            assertThat(row.avgKills()).isEqualTo(7.0);
            assertThat(row.avgCreepScore()).isEqualTo(192.0);
        });
        assertThat(participants.summarizePlayerChampions(OPPONENT, 450)).isEmpty();
    }

    @Test
    void summarizesAChampionIgnoringCaseAndByQueue() {
        ChampionStatsRow zed = participants.summarizeChampion("zed", 420);
        assertThat(zed.championId()).isEqualTo(238);
        assertThat(zed.games()).isEqualTo(2L);
        assertThat(zed.wins()).isZero();

        ChampionStatsRow none = participants.summarizeChampion("zed", 450);
        assertThat(none.games()).isZero();
    }

    @Test
    void breaksAChampionDownByPosition() {
        assertThat(participants.summarizeChampionPositions("Ahri", null)).singleElement().satisfies(row -> {
            assertThat(row.position()).isEqualTo("MIDDLE");
            assertThat(row.games()).isEqualTo(2L);
            assertThat(row.wins()).isEqualTo(2L);
        });
    }

    @Test
    void countsStoredMatchesByQueue() {
        assertThat(matches.countStoredMatches(null)).isEqualTo(2);
        assertThat(matches.countStoredMatches(420)).isEqualTo(2);
        assertThat(matches.countStoredMatches(450)).isZero();
    }
}
