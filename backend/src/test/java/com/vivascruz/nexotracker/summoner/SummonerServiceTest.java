package com.vivascruz.nexotracker.summoner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import com.vivascruz.nexotracker.summoner.dto.SummonerResponse;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pure unit tests: repository and Riot client mocked, real (generated) mapper. */
@ExtendWith(MockitoExtension.class)
class SummonerServiceTest {

    private static final RiotAccount ACCOUNT = new RiotAccount("p-1", "Nexo", "LAN1");

    @Mock
    private SummonerRepository repository;

    @Mock
    private RiotApiClient riotApiClient;

    private SummonerService service;

    @BeforeEach
    void setUp() {
        service = new SummonerService(repository, riotApiClient, new SummonerMapperImpl());
    }

    @Test
    void storedSummonerIsServedFromTheDatabase() {
        when(riotApiClient.findAccountByRiotId("Nexo", "LAN1", RiotServer.LAN)).thenReturn(ACCOUNT);
        when(repository.findById("p-1"))
                .thenReturn(Optional.of(new Summoner("p-1", "Nexo", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L)));

        SummonerResponse response = service.getByRiotId(" Nexo ", "LAN1", "lan");

        assertThat(response)
                .isEqualTo(new SummonerResponse("p-1", "Nexo", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L));
        verify(riotApiClient, never()).findSummonerByPuuid(anyString(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void newSummonerIsFetchedFromRiotAndStored() {
        when(riotApiClient.findAccountByRiotId("Nexo", "LAN1", RiotServer.LAN)).thenReturn(ACCOUNT);
        when(repository.findById("p-1")).thenReturn(Optional.empty());
        when(riotApiClient.findSummonerByPuuid("p-1", RiotServer.LAN))
                .thenReturn(new RiotSummoner("p-1", 29, 1_700_000_000_000L, 150L));
        when(repository.save(any(Summoner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SummonerResponse response = service.getByRiotId("Nexo", "LAN1", "LAN");

        ArgumentCaptor<Summoner> saved = ArgumentCaptor.forClass(Summoner.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getPuuid()).isEqualTo("p-1");
        assertThat(saved.getValue().getServer()).isEqualTo("LAN");
        assertThat(response.summonerLevel()).isEqualTo(150L);
        assertThat(response.profileIconId()).isEqualTo(29);
    }

    @Test
    void unsupportedServerIsRejectedBeforeCallingRiot() {
        assertThatThrownBy(() -> service.getByRiotId("Nexo", "LAN1", "XX")).isInstanceOf(BadRequestException.class);
        verifyNoInteractions(riotApiClient, repository);
    }
}
