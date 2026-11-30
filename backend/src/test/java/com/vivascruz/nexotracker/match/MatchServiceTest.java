package com.vivascruz.nexotracker.match;

import static com.vivascruz.nexotracker.match.RiotMatchFixtures.PLAYER;
import static com.vivascruz.nexotracker.match.RiotMatchFixtures.riotMatch;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.match.dto.MatchDetailResponse;
import com.vivascruz.nexotracker.match.dto.MatchSummaryResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

/** Pure unit tests: repository, Riot client and summoner service mocked, real mapper. */
@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    private final MatchMapper mapper = new MatchMapper();

    @Mock
    private MatchRepository repository;

    @Mock
    private RiotApiClient riotApiClient;

    @Mock
    private SummonerService summonerService;

    private MatchService service;

    @BeforeEach
    void setUp() {
        service = new MatchService(
                repository, riotApiClient, summonerService, mapper, mock(PlatformTransactionManager.class));
    }

    @Test
    void historyDownloadsOnlyTheMatchesThatAreNotStored() {
        when(summonerService.getServerOf(PLAYER)).thenReturn(RiotServer.LAN);
        when(riotApiClient.findMatchIds(PLAYER, RiotServer.LAN, 0, 2, null)).thenReturn(List.of("LA1_2", "LA1_1"));
        when(repository.findStoredIds(List.of("LA1_2", "LA1_1"))).thenReturn(List.of("LA1_1"));
        when(riotApiClient.findMatch("LA1_2", RiotServer.LAN)).thenReturn(riotMatch("LA1_2"));
        when(repository.findAllById(List.of("LA1_2", "LA1_1")))
                .thenReturn(List.of(mapper.fromRiot(riotMatch("LA1_1")), mapper.fromRiot(riotMatch("LA1_2"))));

        List<MatchSummaryResponse> history = service.getHistory(PLAYER, 0, 2, null);

        assertThat(history).extracting(MatchSummaryResponse::matchId).containsExactly("LA1_2", "LA1_1");
        assertThat(history.getFirst().player().championName()).isEqualTo("Ahri");
        verify(riotApiClient, never()).findMatch("LA1_1", RiotServer.LAN);
        ArgumentCaptor<Match> saved = ArgumentCaptor.forClass(Match.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getMatchId()).isEqualTo("LA1_2");
    }

    @Test
    void emptyHistoryDoesNotTouchTheDatabase() {
        when(summonerService.getServerOf(PLAYER)).thenReturn(RiotServer.LAN);
        when(riotApiClient.findMatchIds(PLAYER, RiotServer.LAN, 100, 10, 420)).thenReturn(List.of());

        assertThat(service.getHistory(PLAYER, 100, 10, 420)).isEmpty();
        verifyNoInteractions(repository);
    }

    @Test
    void storedMatchIsServedWithoutCallingRiot() {
        when(repository.existsById("LA1_1")).thenReturn(true);
        when(repository.findById("LA1_1")).thenReturn(Optional.of(mapper.fromRiot(riotMatch("LA1_1"))));

        MatchDetailResponse detail = service.getMatch("la1_1");

        assertThat(detail.matchId()).isEqualTo("LA1_1");
        assertThat(detail.teams()).hasSize(2);
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void unknownMatchIsDownloadedThroughTheRegionOfItsPlatform() {
        when(repository.existsById("LA1_3")).thenReturn(false);
        when(riotApiClient.findMatch("LA1_3", RiotServer.LAN)).thenReturn(riotMatch("LA1_3"));
        when(repository.findById("LA1_3")).thenReturn(Optional.of(mapper.fromRiot(riotMatch("LA1_3"))));

        assertThat(service.getMatch("LA1_3").matchId()).isEqualTo("LA1_3");
        verify(repository).save(any(Match.class));
    }

    @Test
    void malformedMatchIdIsRejected() {
        assertThatThrownBy(() -> service.getMatch("not-a-match")).isInstanceOf(BadRequestException.class);
        verifyNoInteractions(repository, riotApiClient);
        verify(riotApiClient, never()).findMatch(anyString(), any());
    }
}
