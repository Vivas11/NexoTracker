package com.vivascruz.nexotracker.summoner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotChampionMastery;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

/** Pure unit tests: repositories and Riot client mocked, real (generated) mapper, fixed clock. */
@ExtendWith(MockitoExtension.class)
class SummonerServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");
    private static final RiotAccount ACCOUNT = new RiotAccount("p-1", "Nexo", "LAN1");

    @Mock
    private SummonerRepository summoners;

    @Mock
    private LeagueEntryRepository leagueEntries;

    @Mock
    private LeaguePeakRepository leaguePeaks;

    @Mock
    private ChampionMasteryRepository masteries;

    @Mock
    private RiotApiClient riotApiClient;

    private SummonerService service;

    @BeforeEach
    void setUp() {
        service = new SummonerService(
                summoners,
                leagueEntries,
                leaguePeaks,
                masteries,
                riotApiClient,
                new SummonerMapperImpl(),
                new SummonerProperties(Duration.ofMinutes(2)),
                Clock.fixed(NOW, ZoneOffset.UTC),
                mock(PlatformTransactionManager.class));
    }

    @Test
    void storedProfileIsServedWithoutCallingRiot() {
        when(summoners.findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase("LAN", "Nexo", "LAN1"))
                .thenReturn(Optional.of(stored(NOW.minus(Duration.ofHours(1)))));
        when(leagueEntries.findByPuuidOrderByQueueTypeDesc("p-1"))
                .thenReturn(List.of(new LeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 57, 30, 25, false)));

        SummonerProfileResponse profile = service.getProfile(" Nexo ", "LAN1", "lan");

        assertThat(profile.puuid()).isEqualTo("p-1");
        assertThat(profile.ranked()).singleElement().satisfies(entry -> {
            assertThat(entry.tier()).isEqualTo("GOLD");
            assertThat(entry.division()).isEqualTo("II");
            assertThat(entry.leaguePoints()).isEqualTo(57);
        });
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void newProfileIsSynchronizedAndStoredWithRankedAndMasteries() {
        when(summoners.findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase("LAN", "Nexo", "LAN1"))
                .thenReturn(Optional.empty());
        when(riotApiClient.findAccountByRiotId("Nexo", "LAN1", RiotServer.LAN)).thenReturn(ACCOUNT);
        when(summoners.findById("p-1")).thenReturn(Optional.empty());
        stubRiotProfile();
        when(summoners.save(any(Summoner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SummonerProfileResponse profile = service.getProfile("Nexo", "LAN1", "LAN");

        assertThat(profile.server()).isEqualTo("LAN");
        assertThat(profile.summonerLevel()).isEqualTo(150L);
        assertThat(profile.lastUpdatedAt()).isEqualTo(NOW.toEpochMilli());

        verify(leagueEntries).deleteByPuuid("p-1");
        ArgumentCaptor<List<LeagueEntry>> savedEntries = listCaptor();
        verify(leagueEntries).saveAll(savedEntries.capture());
        assertThat(savedEntries.getValue()).singleElement().satisfies(entry -> {
            assertThat(entry.getQueueType()).isEqualTo("RANKED_SOLO_5x5");
            assertThat(entry.getDivision()).isEqualTo("II");
        });

        ArgumentCaptor<List<LeaguePeak>> savedPeaks = listCaptor();
        verify(leaguePeaks).saveAll(savedPeaks.capture());
        assertThat(savedPeaks.getValue()).singleElement().satisfies(peak -> {
            assertThat(peak.getTier()).isEqualTo("GOLD");
            assertThat(peak.getDivision()).isEqualTo("II");
            assertThat(peak.getLeaguePoints()).isEqualTo(57);
            assertThat(peak.getReachedAt()).isEqualTo(NOW.toEpochMilli());
        });

        verify(masteries).deleteByPuuid("p-1");
        ArgumentCaptor<List<ChampionMastery>> savedMasteries = listCaptor();
        verify(masteries).saveAll(savedMasteries.capture());
        assertThat(savedMasteries.getValue())
                .singleElement()
                .satisfies(mastery -> assertThat(mastery.getChampionId()).isEqualTo(157));
    }

    @Test
    void refreshWithinTheCooldownDoesNotCallRiot() {
        when(summoners.findById("p-1")).thenReturn(Optional.of(stored(NOW.minus(Duration.ofSeconds(30)))));
        when(leagueEntries.findByPuuidOrderByQueueTypeDesc("p-1")).thenReturn(List.of());

        SummonerProfileResponse profile = service.refresh("p-1");

        assertThat(profile.name()).isEqualTo("Nexo");
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void refreshAfterTheCooldownPicksUpRiotIdChanges() {
        when(summoners.findById("p-1")).thenReturn(Optional.of(stored(NOW.minus(Duration.ofMinutes(10)))));
        when(riotApiClient.findAccountByPuuid("p-1", RiotServer.LAN))
                .thenReturn(new RiotAccount("p-1", "Renamed", "NEW"));
        stubRiotProfile();
        when(summoners.save(any(Summoner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SummonerProfileResponse profile = service.refresh("p-1");

        assertThat(profile.name()).isEqualTo("Renamed");
        assertThat(profile.tag()).isEqualTo("NEW");
        assertThat(profile.lastUpdatedAt()).isEqualTo(NOW.toEpochMilli());
    }

    @Test
    void trackedProfileByPuuidIsServedWithoutCallingRiot() {
        when(summoners.findById("p-1")).thenReturn(Optional.of(stored(NOW.minus(Duration.ofDays(1)))));
        when(leagueEntries.findByPuuidOrderByQueueTypeDesc("p-1")).thenReturn(List.of());

        assertThat(service.getProfileByPuuid("p-1", null).name()).isEqualTo("Nexo");
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void untrackedProfileByPuuidIsImportedFromItsServer() {
        when(summoners.findById("p-1")).thenReturn(Optional.empty());
        when(riotApiClient.findAccountByPuuid("p-1", RiotServer.LAN)).thenReturn(ACCOUNT);
        stubRiotProfile();
        when(summoners.save(any(Summoner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.getProfileByPuuid("p-1", "LAN").lastUpdatedAt()).isEqualTo(NOW.toEpochMilli());
    }

    @Test
    void untrackedProfileByPuuidNeedsTheServer() {
        when(summoners.findById("p-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProfileByPuuid("p-1", " ")).isInstanceOf(BadRequestException.class);
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void riotIdsAreResolvedOnlyForTrackedSummoners() {
        when(summoners.findAllById(List.of("p-1", "p-2"))).thenReturn(List.of(stored(NOW)));

        assertThat(service.findRiotIds(List.of("p-1", "p-2")))
                .containsOnlyKeys("p-1")
                .hasEntrySatisfying(
                        "p-1", riotId -> assertThat(riotId.tagLine()).isEqualTo("LAN1"));
        assertThat(service.findRiotIds(List.of())).isEmpty();
    }

    @Test
    void untrackedPuuidIsNotFound() {
        when(summoners.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refresh("unknown")).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.getMasteries("unknown", 5)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.getServerOf("unknown")).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(riotApiClient);
    }

    @Test
    void unsupportedServerIsRejectedBeforeAnyLookup() {
        assertThatThrownBy(() -> service.getProfile("Nexo", "LAN1", "XX")).isInstanceOf(BadRequestException.class);
        verifyNoInteractions(riotApiClient, summoners);
    }

    @Test
    void synchronizationKeepsAHigherPeakAndRaisesALowerOne() {
        // Current standing: GOLD II 57 LP in solo/duo (see stubRiotProfile).
        LeaguePeak higher = new LeaguePeak("p-1", "RANKED_SOLO_5x5", "PLATINUM", "IV", 0, 1L);
        when(summoners.findById("p-1")).thenReturn(Optional.of(stored(NOW.minus(Duration.ofMinutes(10)))));
        when(riotApiClient.findAccountByPuuid("p-1", RiotServer.LAN)).thenReturn(ACCOUNT);
        stubRiotProfile();
        when(summoners.save(any(Summoner.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(leaguePeaks.findByPuuid("p-1")).thenReturn(List.of(higher));

        service.refresh("p-1");

        ArgumentCaptor<List<LeaguePeak>> saved = listCaptor();
        verify(leaguePeaks).saveAll(saved.capture());
        assertThat(saved.getValue()).isEmpty();
        assertThat(higher.getTier()).isEqualTo("PLATINUM");

        LeaguePeak lower = new LeaguePeak("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 40, 1L);
        assertThat(lower.raiseTo("GOLD", "II", 57, NOW.toEpochMilli())).isTrue();
        assertThat(lower.getLeaguePoints()).isEqualTo(57);
        assertThat(lower.getReachedAt()).isEqualTo(NOW.toEpochMilli());
    }

    private void stubRiotProfile() {
        when(riotApiClient.findSummonerByPuuid("p-1", RiotServer.LAN))
                .thenReturn(new RiotSummoner("p-1", 29, 1_700_000_000_000L, 150L));
        when(riotApiClient.findLeagueEntries("p-1", RiotServer.LAN))
                .thenReturn(List.of(new RiotLeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 57, 30, 25, false)));
        when(riotApiClient.findChampionMasteries("p-1", RiotServer.LAN))
                .thenReturn(List.of(new RiotChampionMastery(157L, 12, 150_000, 1_700_000_000_000L)));
        when(leagueEntries.findByPuuidOrderByQueueTypeDesc("p-1")).thenReturn(List.of());
    }

    private static Summoner stored(Instant lastUpdatedAt) {
        return new Summoner("p-1", "Nexo", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L, lastUpdatedAt.toEpochMilli());
    }

    @SuppressWarnings("unchecked")
    private static <T> ArgumentCaptor<List<T>> listCaptor() {
        return ArgumentCaptor.forClass((Class<List<T>>) (Class<?>) List.class);
    }
}
