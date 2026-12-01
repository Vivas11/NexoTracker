package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotChampionMastery;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import com.vivascruz.nexotracker.summoner.dto.ChampionMasteryResponse;
import com.vivascruz.nexotracker.summoner.dto.RiotIdResponse;
import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Summoner use cases.
 *
 * <p>Profiles are served from the database whenever possible to protect the Riot API rate limit:
 *
 * <ul>
 *   <li>Lookup by Riot ID: database first; otherwise account-v1 + a full synchronization.
 *   <li>Synchronization: summoner-v4, league-v4 and champion-mastery-v4, stored together.
 *   <li>Refresh: a new synchronization, at most once per {@code app.summoner.refresh-cooldown}.
 * </ul>
 *
 * <p>No method-level transaction on purpose: it would hold a database connection while waiting for the
 * Riot API. Riot data is fetched first and then written in one short transaction.
 */
@Service
public class SummonerService {

    private final SummonerRepository summoners;
    private final LeagueEntryRepository leagueEntries;
    private final LeaguePeakRepository leaguePeaks;
    private final ChampionMasteryRepository masteries;
    private final RiotApiClient riotApiClient;
    private final SummonerMapper mapper;
    private final SummonerProperties properties;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public SummonerService(
            SummonerRepository summoners,
            LeagueEntryRepository leagueEntries,
            LeaguePeakRepository leaguePeaks,
            ChampionMasteryRepository masteries,
            RiotApiClient riotApiClient,
            SummonerMapper mapper,
            SummonerProperties properties,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.summoners = summoners;
        this.leagueEntries = leagueEntries;
        this.leaguePeaks = leaguePeaks;
        this.masteries = masteries;
        this.riotApiClient = riotApiClient;
        this.mapper = mapper;
        this.properties = properties;
        this.clock = clock;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    /** Profile by Riot ID on a server. Stored profiles of another server are returned as they are. */
    public SummonerProfileResponse getProfile(String gameName, String tagLine, String serverCode) {
        RiotServer server = RiotServer.fromCode(serverCode);
        String name = gameName.trim();
        String tag = tagLine.trim();

        Summoner summoner = summoners
                .findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase(server.name(), name, tag)
                .orElseGet(() -> {
                    RiotAccount account = riotApiClient.findAccountByRiotId(name, tag, server);
                    return summoners.findById(account.puuid()).orElseGet(() -> synchronize(account, server, null));
                });
        if (summoner.getLastUpdatedAt() == null) {
            // Stored before ranked data existed: complete it once.
            summoner = resynchronize(summoner);
        }
        return toProfile(summoner);
    }

    /**
     * Profile by PUUID, e.g. a player listed in a ranking. Untracked players are imported, which needs
     * their server; tracked ones are returned from the database.
     */
    public SummonerProfileResponse getProfileByPuuid(String puuid, String serverCode) {
        Summoner summoner = summoners.findById(puuid).orElse(null);
        if (summoner == null) {
            if (serverCode == null || serverCode.isBlank()) {
                throw new BadRequestException("The server is required for a summoner that is not tracked yet.");
            }
            RiotServer server = RiotServer.fromCode(serverCode);
            summoner = synchronize(riotApiClient.findAccountByPuuid(puuid, server), server, null);
        } else if (summoner.getLastUpdatedAt() == null) {
            summoner = resynchronize(summoner);
        }
        return toProfile(summoner);
    }

    /** Riot IDs of the given PUUIDs that are tracked; untracked ones are absent from the map. */
    public Map<String, RiotIdResponse> findRiotIds(Collection<String> puuids) {
        if (puuids.isEmpty()) {
            return Map.of();
        }
        return summoners.findAllById(puuids).stream()
                .map(summoner -> new RiotIdResponse(summoner.getPuuid(), summoner.getName(), summoner.getTag()))
                .collect(Collectors.toMap(RiotIdResponse::puuid, Function.identity()));
    }

    /** Synchronizes a stored profile with Riot, unless it was synchronized within the cooldown. */
    public SummonerProfileResponse refresh(String puuid) {
        Summoner summoner = getStored(puuid);
        if (!isInCooldown(summoner)) {
            summoner = resynchronize(summoner);
        }
        return toProfile(summoner);
    }

    /** Champion masteries of a stored profile, highest points first. */
    public List<ChampionMasteryResponse> getMasteries(String puuid, int limit) {
        getStored(puuid);
        return masteries.findByPuuidOrderByChampionPointsDesc(puuid, PageRequest.of(0, limit)).stream()
                .map(mapper::toMasteryResponse)
                .toList();
    }

    /** Server of a stored profile: match-v5 calls need its regional routing. */
    public RiotServer getServerOf(String puuid) {
        return RiotServer.fromCode(getStored(puuid).getServer());
    }

    private Summoner getStored(String puuid) {
        return summoners
                .findById(puuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Summoner %s is not tracked yet. Look it up by Riot ID first.".formatted(puuid)));
    }

    private boolean isInCooldown(Summoner summoner) {
        Long lastUpdatedAt = summoner.getLastUpdatedAt();
        return lastUpdatedAt != null
                && clock.millis() - lastUpdatedAt < properties.refreshCooldown().toMillis();
    }

    private Summoner resynchronize(Summoner summoner) {
        RiotServer server = RiotServer.fromCode(summoner.getServer());
        RiotAccount account = riotApiClient.findAccountByPuuid(summoner.getPuuid(), server);
        return synchronize(account, server, summoner);
    }

    private Summoner synchronize(RiotAccount account, RiotServer server, Summoner existing) {
        String puuid = account.puuid();
        RiotSummoner riotSummoner = riotApiClient.findSummonerByPuuid(puuid, server);
        List<RiotLeagueEntry> riotEntries = riotApiClient.findLeagueEntries(puuid, server);
        List<RiotChampionMastery> riotMasteries = riotApiClient.findChampionMasteries(puuid, server);
        long now = clock.millis();

        Summoner summoner;
        if (existing == null) {
            summoner = new Summoner(
                    puuid,
                    account.gameName(),
                    account.tagLine(),
                    server.name(),
                    riotSummoner.profileIconId(),
                    riotSummoner.revisionDate(),
                    riotSummoner.summonerLevel(),
                    now);
        } else {
            summoner = existing;
            summoner.update(
                    account.gameName(),
                    account.tagLine(),
                    server.name(),
                    riotSummoner.profileIconId(),
                    riotSummoner.revisionDate(),
                    riotSummoner.summonerLevel(),
                    now);
        }

        List<LeagueEntry> entries = riotEntries.stream()
                .map(entry -> new LeagueEntry(
                        puuid,
                        entry.queueType(),
                        entry.tier(),
                        entry.rank(),
                        entry.leaguePoints(),
                        entry.wins(),
                        entry.losses(),
                        entry.hotStreak()))
                .toList();
        List<ChampionMastery> championMasteries = riotMasteries.stream()
                .map(mastery -> new ChampionMastery(
                        puuid,
                        Math.toIntExact(mastery.championId()),
                        mastery.championLevel(),
                        mastery.championPoints(),
                        mastery.lastPlayTime()))
                .toList();

        Summoner toSave = summoner;
        return transaction.execute(status -> {
            Summoner saved = summoners.save(toSave);
            leagueEntries.deleteByPuuid(puuid);
            leagueEntries.saveAll(entries);
            recordPeaks(puuid, entries, now);
            masteries.deleteByPuuid(puuid);
            masteries.saveAll(championMasteries);
            return saved;
        });
    }

    /** Keeps the highest standing per queue: creates the peak of a new queue, raises a lower one. */
    private void recordPeaks(String puuid, List<LeagueEntry> entries, long now) {
        Map<String, LeaguePeak> peaks = leaguePeaks.findByPuuid(puuid).stream()
                .collect(Collectors.toMap(LeaguePeak::getQueueType, Function.identity()));
        List<LeaguePeak> changed = new ArrayList<>();
        for (LeagueEntry entry : entries) {
            if (entry.getTier() == null) {
                continue;
            }
            LeaguePeak peak = peaks.get(entry.getQueueType());
            if (peak == null) {
                changed.add(new LeaguePeak(
                        puuid,
                        entry.getQueueType(),
                        entry.getTier(),
                        entry.getDivision(),
                        entry.getLeaguePoints() == null ? 0 : entry.getLeaguePoints(),
                        now));
            } else if (peak.raiseTo(entry.getTier(), entry.getDivision(), entry.getLeaguePoints(), now)) {
                changed.add(peak);
            }
        }
        leaguePeaks.saveAll(changed);
    }

    private SummonerProfileResponse toProfile(Summoner summoner) {
        String puuid = summoner.getPuuid();
        return mapper.toProfile(
                summoner, leagueEntries.findByPuuidOrderByQueueTypeDesc(puuid), leaguePeaks.findByPuuid(puuid));
    }
}
