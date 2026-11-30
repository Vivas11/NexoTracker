package com.vivascruz.nexotracker.champion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.champion.dto.ChampionPerformanceResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionStatsResponse;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.match.ChampionStatsRow;
import com.vivascruz.nexotracker.match.MatchParticipantRepository;
import com.vivascruz.nexotracker.match.MatchRepository;
import com.vivascruz.nexotracker.match.PositionStatsRow;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotChampionRotation;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChampionServiceTest {

    private static final ChampionStatsRow AHRI =
            new ChampionStatsRow(103, "Ahri", 4L, 3L, 7.25, 2.0, 9.5, 191.75, 25_123.4, 12_480.6);

    @Mock
    private RiotApiClient riotApiClient;

    @Mock
    private MatchParticipantRepository participants;

    @Mock
    private MatchRepository matches;

    @Mock
    private SummonerService summonerService;

    private ChampionService service;

    @BeforeEach
    void setUp() {
        service = new ChampionService(riotApiClient, participants, matches, summonerService, new ChampionStatsMapper());
    }

    @Test
    void rotationComesFromTheServerOfTheRequest() {
        when(riotApiClient.findChampionRotation(RiotServer.KR))
                .thenReturn(new RiotChampionRotation(List.of(1, 2, 3), null, 10));

        var rotation = service.getRotation("kr");

        assertThat(rotation.server()).isEqualTo("KR");
        assertThat(rotation.freeChampionIds()).containsExactly(1, 2, 3);
        assertThat(rotation.freeChampionIdsForNewPlayers()).isEmpty();
    }

    @Test
    void championStatsDeriveRatesAndKda() {
        when(participants.summarizeChampion("ahri", 420)).thenReturn(AHRI);
        when(participants.summarizeChampionPositions("ahri", 420))
                .thenReturn(List.of(new PositionStatsRow("MIDDLE", 3L, 2L), new PositionStatsRow(null, 1L, 1L)));
        when(matches.countStoredMatches(420)).thenReturn(40L);

        ChampionStatsResponse stats = service.getChampionStats("ahri", 420);

        assertThat(stats.sampleMatches()).isEqualTo(40);
        assertThat(stats.pickRate()).isEqualTo(10.0);
        ChampionPerformanceResponse overall = stats.overall();
        assertThat(overall.losses()).isEqualTo(1);
        assertThat(overall.winRate()).isEqualTo(75.0);
        assertThat(overall.kda()).isEqualTo(8.38); // (7.25 + 9.5) / 2
        assertThat(overall.avgCreepScore()).isEqualTo(191.8);
        assertThat(overall.avgDamageToChampions()).isEqualTo(25_123.0);
        assertThat(stats.positions()).satisfiesExactly(
                middle -> {
                    assertThat(middle.position()).isEqualTo("MIDDLE");
                    assertThat(middle.winRate()).isEqualTo(66.7);
                    assertThat(middle.playRate()).isEqualTo(75.0);
                },
                none -> assertThat(none.position()).isEmpty());
    }

    @Test
    void championWithoutStoredGamesIsNotFound() {
        when(participants.summarizeChampion("Zeri", null))
                .thenReturn(new ChampionStatsRow(null, null, 0L, null, null, null, null, null, null, null));

        assertThatThrownBy(() -> service.getChampionStats("Zeri", null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Zeri");
    }

    @Test
    void playerChampionStatsRequireATrackedSummoner() {
        when(summonerService.getServerOf("p-9")).thenThrow(new ResourceNotFoundException("not tracked"));

        assertThatThrownBy(() -> service.getPlayerChampionStats("p-9", null))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(participants);
    }

    @Test
    void playerChampionStatsAreMostPlayedFirst() {
        when(summonerService.getServerOf("p-1")).thenReturn(RiotServer.LAN);
        when(participants.summarizePlayerChampions("p-1", null))
                .thenReturn(List.of(AHRI, new ChampionStatsRow(238, "Zed", 1L, 0L, 1.0, 0.0, 2.0, 100.0, 9_000.0, 7_000.0)));

        List<ChampionPerformanceResponse> champions = service.getPlayerChampionStats("p-1", null);

        assertThat(champions).extracting(ChampionPerformanceResponse::championName).containsExactly("Ahri", "Zed");
        assertThat(champions.get(1).kda()).isEqualTo(3.0); // zero deaths counted as one
    }
}
