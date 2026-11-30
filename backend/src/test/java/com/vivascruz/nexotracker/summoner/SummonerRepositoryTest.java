package com.vivascruz.nexotracker.summoner;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

/** Persistence slice: Flyway schema + JPA mappings (on H2, MySQL mode). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SummonerRepositoryTest {

    @Autowired
    private SummonerRepository summoners;

    @Autowired
    private LeagueEntryRepository leagueEntries;

    @Autowired
    private ChampionMasteryRepository masteries;

    @Test
    void savesAndFindsSummonersByPuuidAndRiotIdIgnoringCase() {
        summoners.saveAndFlush(summoner());

        assertThat(summoners.findById("p-1")).hasValueSatisfying(summoner -> {
            assertThat(summoner.getName()).isEqualTo("Hide on bush");
            assertThat(summoner.getProfileIconId()).isEqualTo(29);
            assertThat(summoner.getLastUpdatedAt()).isEqualTo(1_764_504_000_000L);
        });
        assertThat(summoners.findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase("LAN", "HIDE ON BUSH", "lan1"))
                .isPresent();
        assertThat(summoners.findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase("NA", "Hide on bush", "LAN1"))
                .isEmpty();
    }

    @Test
    void leagueEntriesCanBeReplacedInTheSameTransaction() {
        summoners.saveAndFlush(summoner());
        leagueEntries.saveAll(List.of(
                new LeagueEntry("p-1", "RANKED_FLEX_SR", "SILVER", "I", 10, 5, 5, false),
                new LeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 57, 30, 25, true)));
        leagueEntries.flush();

        leagueEntries.deleteByPuuid("p-1");
        leagueEntries.saveAllAndFlush(
                List.of(new LeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "I", 12, 31, 25, false)));

        assertThat(leagueEntries.findByPuuidOrderByQueueTypeDesc("p-1"))
                .singleElement()
                .satisfies(entry -> assertThat(entry.getDivision()).isEqualTo("I"));
    }

    @Test
    void masteriesAreReturnedByPointsWithALimit() {
        summoners.saveAndFlush(summoner());
        masteries.saveAllAndFlush(List.of(
                new ChampionMastery("p-1", 1, 5, 10_000, 1L),
                new ChampionMastery("p-1", 157, 12, 150_000, 2L),
                new ChampionMastery("p-1", 64, 8, 60_000, 3L)));

        assertThat(masteries.findByPuuidOrderByChampionPointsDesc("p-1", PageRequest.of(0, 2)))
                .extracting(ChampionMastery::getChampionId)
                .containsExactly(157, 64);
    }

    private static Summoner summoner() {
        return new Summoner("p-1", "Hide on bush", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L, 1_764_504_000_000L);
    }
}
