package com.vivascruz.nexotracker.summoner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

/** Persistence slice: Flyway schema + JPA mapping (on H2, MySQL mode). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SummonerRepositoryTest {

    @Autowired
    private SummonerRepository repository;

    @Test
    void savesAndFindsBySummonerPuuid() {
        repository.saveAndFlush(new Summoner("p-1", "Nexo", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L));

        assertThat(repository.findById("p-1"))
                .hasValueSatisfying(summoner -> {
                    assertThat(summoner.getName()).isEqualTo("Nexo");
                    assertThat(summoner.getTag()).isEqualTo("LAN1");
                    assertThat(summoner.getServer()).isEqualTo("LAN");
                    assertThat(summoner.getProfileIconId()).isEqualTo(29);
                    assertThat(summoner.getRevisionDate()).isEqualTo(1_700_000_000_000L);
                    assertThat(summoner.getSummonerLevel()).isEqualTo(150L);
                });
        assertThat(repository.findById("unknown")).isEmpty();
    }
}
