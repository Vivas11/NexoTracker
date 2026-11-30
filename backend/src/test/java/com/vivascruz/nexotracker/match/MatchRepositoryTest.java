package com.vivascruz.nexotracker.match;

import static com.vivascruz.nexotracker.match.RiotMatchFixtures.riotMatch;
import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

/** Persistence slice: V2 schema + match graph mapping (on H2, MySQL mode). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MatchRepositoryTest {

    private final MatchMapper mapper = new MatchMapper();

    @Autowired
    private MatchRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void storesTheWholeMatchAndReadsParticipantsInOrder() {
        repository.saveAndFlush(mapper.fromRiot(riotMatch("LA1_1")));
        entityManager.clear();

        Match stored = repository.findById("LA1_1").orElseThrow();

        assertThat(stored.getQueueId()).isEqualTo(420);
        assertThat(stored.getParticipants()).extracting(MatchParticipant::getParticipantId).containsExactly(1, 6);
        assertThat(stored.getTeams()).extracting(MatchTeam::getTeamId).containsExactly(100, 200);
        assertThat(stored.getParticipants().getFirst().getItems()).containsExactly(3089, 3020, 0, 0, 0, 0, 3340);
    }

    @Test
    void findsWhichMatchesAreAlreadyStored() {
        repository.saveAndFlush(mapper.fromRiot(riotMatch("LA1_1")));

        assertThat(repository.findStoredIds(List.of("LA1_1", "LA1_2"))).containsExactly("LA1_1");
    }
}
