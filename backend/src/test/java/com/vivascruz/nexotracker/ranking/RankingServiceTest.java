package com.vivascruz.nexotracker.ranking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.ranking.dto.RankingEntryResponse;
import com.vivascruz.nexotracker.ranking.dto.RankingPageResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueList;
import com.vivascruz.nexotracker.summoner.SummonerService;
import com.vivascruz.nexotracker.summoner.dto.RiotIdResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {

    @Mock
    private RiotApiClient riotApiClient;

    @Mock
    private SummonerService summonerService;

    private RankingService service;

    @BeforeEach
    void setUp() {
        // Name lookups disabled by default: each test that needs them builds its own service.
        service = new RankingService(riotApiClient, summonerService, new RankingProperties(0, 4));
    }

    @Test
    void apexLadderIsSortedByLpPagedAndNamedWithTrackedSummoners() {
        // 60 players with LP 0..59 in random-ish order: page 1 holds LP 59..10, page 2 LP 9..0.
        List<RiotLeagueList.Item> items = IntStream.range(0, 60)
                .map(i -> (i * 37) % 60)
                .mapToObj(lp -> new RiotLeagueList.Item("p-" + lp, lp, "I", 100, 90, false))
                .toList();
        when(riotApiClient.findApexLeague("CHALLENGER", "RANKED_SOLO_5x5", RiotServer.LAN))
                .thenReturn(new RiotLeagueList("CHALLENGER", "RANKED_SOLO_5x5", items));
        when(summonerService.findRiotIds(anyList()))
                .thenReturn(Map.of("p-59", new RiotIdResponse("p-59", "Top", "LAN")));

        RankingPageResponse first = service.getRanking("lan", "solo", "challenger", "I", 1);

        assertThat(first.totalEntries()).isEqualTo(60);
        assertThat(first.division()).isNull();
        assertThat(first.entries()).hasSize(RankingService.APEX_PAGE_SIZE);
        RankingEntryResponse top = first.entries().getFirst();
        assertThat(top.position()).isEqualTo(1);
        assertThat(top.leaguePoints()).isEqualTo(59);
        assertThat(top.gameName()).isEqualTo("Top");
        assertThat(first.entries().get(1).gameName()).isNull();

        RankingPageResponse second = service.getRanking("LAN", "RANKED_SOLO_5x5", "CHALLENGER", "I", 2);
        assertThat(second.entries()).hasSize(10);
        assertThat(second.entries().getFirst().position()).isEqualTo(51);
        assertThat(second.entries().getLast().leaguePoints()).isZero();
    }

    @Test
    void pagePastTheEndOfTheLadderIsEmpty() {
        when(riotApiClient.findApexLeague("MASTER", "RANKED_FLEX_SR", RiotServer.EUW))
                .thenReturn(new RiotLeagueList(
                        "MASTER", "RANKED_FLEX_SR", List.of(new RiotLeagueList.Item("p-1", 10, "I", 1, 1, false))));
        when(summonerService.findRiotIds(anyList())).thenReturn(Map.of());

        assertThat(service.getRanking("EUW", "flex", "MASTER", "I", 3).entries())
                .isEmpty();
    }

    @Test
    void lowerTiersUseRiotPagesOfOneDivision() {
        when(riotApiClient.findLeagueEntriesPage("RANKED_SOLO_5x5", "GOLD", "II", 4, RiotServer.LAN))
                .thenReturn(List.of(
                        new RiotLeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 20, 10, 10, false),
                        new RiotLeagueEntry("p-2", "RANKED_SOLO_5x5", "GOLD", "II", 80, 12, 9, true)));
        when(summonerService.findRiotIds(anyList())).thenReturn(Map.of());

        RankingPageResponse page = service.getRanking("LAN", "solo", "gold", "ii", 4);

        assertThat(page.division()).isEqualTo("II");
        assertThat(page.totalEntries()).isNull();
        assertThat(page.entries()).extracting(RankingEntryResponse::puuid).containsExactly("p-2", "p-1");
        assertThat(page.entries())
                .allSatisfy(entry -> assertThat(entry.position()).isNull());
    }

    @Test
    void untrackedPlayersAreNamedThroughAccountV1UpToTheLookupLimit() {
        service = new RankingService(riotApiClient, summonerService, new RankingProperties(2, 2));
        when(riotApiClient.findLeagueEntriesPage("RANKED_SOLO_5x5", "GOLD", "I", 1, RiotServer.LAN))
                .thenReturn(List.of(
                        new RiotLeagueEntry("tracked", "RANKED_SOLO_5x5", "GOLD", "I", 90, 1, 1, false),
                        new RiotLeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "I", 80, 1, 1, false),
                        new RiotLeagueEntry("p-2", "RANKED_SOLO_5x5", "GOLD", "I", 70, 1, 1, false),
                        new RiotLeagueEntry("p-3", "RANKED_SOLO_5x5", "GOLD", "I", 60, 1, 1, false)));
        when(summonerService.findRiotIds(anyList()))
                .thenReturn(Map.of("tracked", new RiotIdResponse("tracked", "Known", "LAN")));
        when(riotApiClient.findCachedAccountByPuuid(anyString(), any()))
                .thenAnswer(call -> new RiotAccount(call.getArgument(0), "Name-" + call.getArgument(0), "TAG"));

        RankingPageResponse page = service.getRanking("LAN", "solo", "GOLD", "I", 1);

        assertThat(page.entries())
                .extracting(RankingEntryResponse::gameName)
                .containsExactly("Known", "Name-p-1", "Name-p-2", null);
        verify(riotApiClient, never()).findCachedAccountByPuuid("tracked", RiotServer.LAN);
        verify(riotApiClient, never()).findCachedAccountByPuuid("p-3", RiotServer.LAN);
    }

    @Test
    void nameLookupsStopWhenRiotRateLimitIsReached() {
        service = new RankingService(riotApiClient, summonerService, new RankingProperties(50, 1));
        List<RiotLeagueList.Item> items = IntStream.range(0, 10)
                .mapToObj(i -> new RiotLeagueList.Item("p-" + i, 100 - i, "I", 1, 1, false))
                .toList();
        when(riotApiClient.findApexLeague("CHALLENGER", "RANKED_SOLO_5x5", RiotServer.LAN))
                .thenReturn(new RiotLeagueList("CHALLENGER", "RANKED_SOLO_5x5", items));
        when(summonerService.findRiotIds(anyList())).thenReturn(Map.of());
        when(riotApiClient.findCachedAccountByPuuid(anyString(), any()))
                .thenThrow(new ExternalServiceException(HttpStatus.SERVICE_UNAVAILABLE, "rate limit"));

        RankingPageResponse page = service.getRanking("LAN", "solo", "CHALLENGER", "I", 1);

        assertThat(page.entries())
                .hasSize(10)
                .allSatisfy(entry -> assertThat(entry.gameName()).isNull());
        // One lookup at a time: the first 503 stops the rest.
        verify(riotApiClient, atMost(1)).findCachedAccountByPuuid(anyString(), any());
    }

    @Test
    void invalidQueueTierOrDivisionIsRejectedBeforeCallingRiot() {
        assertThatThrownBy(() -> service.getRanking("LAN", "aram", "GOLD", "I", 1))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.getRanking("LAN", "solo", "WOOD", "I", 1))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.getRanking("LAN", "solo", "GOLD", "V", 1))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(riotApiClient);
    }
}
