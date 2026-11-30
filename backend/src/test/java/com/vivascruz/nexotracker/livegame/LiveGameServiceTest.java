package com.vivascruz.nexotracker.livegame;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.livegame.dto.LiveGameResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotActiveGame;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LiveGameServiceTest {

    @Mock
    private RiotApiClient riotApiClient;

    @Mock
    private SummonerService summonerService;

    private LiveGameService service;

    @BeforeEach
    void setUp() {
        service = new LiveGameService(riotApiClient, summonerService, new LiveGameMapper());
        when(summonerService.getServerOf("p-1")).thenReturn(RiotServer.LAN);
    }

    @Test
    void mapsTheGameInProgress() {
        when(riotApiClient.findActiveGame("p-1", RiotServer.LAN)).thenReturn(Optional.of(new RiotActiveGame(
                123L,
                11L,
                "CLASSIC",
                420L,
                1_764_500_000_000L,
                600L,
                "LA1",
                List.of(new RiotActiveGame.Participant(
                        "p-1",
                        "Hide on bush#LAN",
                        100L,
                        103L,
                        4L,
                        14L,
                        false,
                        new RiotActiveGame.Perks(List.of(8112L, 8126L), 8100L, 8300L))),
                List.of(new RiotActiveGame.BannedChampion(238L, 200L, 1)))));

        LiveGameResponse game = service.getLiveGame("p-1").orElseThrow();

        assertThat(game.queueId()).isEqualTo(420);
        assertThat(game.participants()).singleElement().satisfies(player -> {
            assertThat(player.gameName()).isEqualTo("Hide on bush");
            assertThat(player.tagLine()).isEqualTo("LAN");
            assertThat(player.championId()).isEqualTo(103);
            assertThat(player.keystone()).isEqualTo(8112);
            assertThat(player.subStyle()).isEqualTo(8300);
        });
        assertThat(game.bans()).singleElement().satisfies(ban -> assertThat(ban.championId()).isEqualTo(238));
    }

    @Test
    void emptyWhenNotInAGame() {
        when(riotApiClient.findActiveGame("p-1", RiotServer.LAN)).thenReturn(Optional.empty());

        assertThat(service.getLiveGame("p-1")).isEmpty();
    }
}
