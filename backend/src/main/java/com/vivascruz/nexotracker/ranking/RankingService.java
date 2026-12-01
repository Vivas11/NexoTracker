package com.vivascruz.nexotracker.ranking;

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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Ranked ladders of a server.
 *
 * <p>Riot returns PUUIDs only. Names come from tracked summoners first and from account-v1 for the
 * rest, cached for a day and bounded per request by {@link RankingProperties}; players that could not
 * be named are opened by PUUID in the frontend. Ladders are cached for a few minutes by {@link RiotApiClient}.
 */
@Service
public class RankingService {

    private static final Logger log = LoggerFactory.getLogger(RankingService.class);

    /** Apex ladders come whole from Riot and are paged here. */
    static final int APEX_PAGE_SIZE = 50;

    private static final Comparator<RiotLeagueList.Item> APEX_ORDER = Comparator.comparing(
                    (RiotLeagueList.Item item) -> nullToZero(item.leaguePoints()))
            .thenComparing(item -> nullToZero(item.wins()))
            .reversed();

    private final RiotApiClient riotApiClient;
    private final SummonerService summonerService;
    private final RankingProperties properties;

    public RankingService(RiotApiClient riotApiClient, SummonerService summonerService, RankingProperties properties) {
        this.riotApiClient = riotApiClient;
        this.summonerService = summonerService;
        this.properties = properties;
    }

    public RankingPageResponse getRanking(
            String serverCode, String queueCode, String tierCode, String divisionCode, int page) {
        RiotServer server = RiotServer.fromCode(serverCode);
        RankedQueue queue = RankedQueue.fromCode(queueCode);
        RankedTier tier = RankedTier.fromCode(tierCode);
        return tier.isApex()
                ? apexPage(server, queue, tier, page)
                : divisionPage(server, queue, tier, divisionCode, page);
    }

    private RankingPageResponse apexPage(RiotServer server, RankedQueue queue, RankedTier tier, int page) {
        RiotLeagueList league = riotApiClient.findApexLeague(tier.name(), queue.name(), server);
        List<RiotLeagueList.Item> ladder = league.entries() == null
                ? List.of()
                : league.entries().stream().sorted(APEX_ORDER).toList();

        int from = Math.min((page - 1) * APEX_PAGE_SIZE, ladder.size());
        int to = Math.min(from + APEX_PAGE_SIZE, ladder.size());
        List<RiotLeagueList.Item> pageItems = ladder.subList(from, to);
        Map<String, RiotIdResponse> riotIds =
                riotIdsOf(pageItems.stream().map(RiotLeagueList.Item::puuid).toList(), server);

        List<RankingEntryResponse> entries = IntStream.range(0, pageItems.size())
                .mapToObj(index -> {
                    RiotLeagueList.Item item = pageItems.get(index);
                    RiotIdResponse riotId = riotIds.get(item.puuid());
                    return new RankingEntryResponse(
                            from + index + 1,
                            item.puuid(),
                            riotId == null ? null : riotId.gameName(),
                            riotId == null ? null : riotId.tagLine(),
                            tier.name(),
                            item.rank(),
                            item.leaguePoints(),
                            item.wins(),
                            item.losses(),
                            item.hotStreak());
                })
                .toList();
        return new RankingPageResponse(server.name(), queue.name(), tier.name(), null, page, ladder.size(), entries);
    }

    private RankingPageResponse divisionPage(
            RiotServer server, RankedQueue queue, RankedTier tier, String divisionCode, int page) {
        String division = divisionCode == null ? "I" : divisionCode.trim().toUpperCase(Locale.ROOT);
        if (!RankedTier.DIVISIONS.contains(division)) {
            throw new BadRequestException(
                    "Unsupported division '%s'. Supported: I, II, III, IV.".formatted(divisionCode));
        }
        List<RiotLeagueEntry> riotEntries =
                riotApiClient.findLeagueEntriesPage(queue.name(), tier.name(), division, page, server);
        List<RiotLeagueEntry> sorted = riotEntries.stream()
                .sorted(Comparator.comparing((RiotLeagueEntry entry) -> nullToZero(entry.leaguePoints()))
                        .reversed())
                .toList();
        Map<String, RiotIdResponse> riotIds =
                riotIdsOf(sorted.stream().map(RiotLeagueEntry::puuid).toList(), server);

        List<RankingEntryResponse> entries = sorted.stream()
                .map(entry -> {
                    RiotIdResponse riotId = riotIds.get(entry.puuid());
                    return new RankingEntryResponse(
                            null,
                            entry.puuid(),
                            riotId == null ? null : riotId.gameName(),
                            riotId == null ? null : riotId.tagLine(),
                            tier.name(),
                            entry.rank(),
                            entry.leaguePoints(),
                            entry.wins(),
                            entry.losses(),
                            entry.hotStreak());
                })
                .toList();
        return new RankingPageResponse(server.name(), queue.name(), tier.name(), division, page, null, entries);
    }

    /**
     * Riot IDs of a page: tracked summoners from the database, the rest from account-v1 (cached), up to
     * {@code app.ranking.name-lookups} new lookups. Players that could not be named stay absent.
     */
    private Map<String, RiotIdResponse> riotIdsOf(List<String> puuids, RiotServer server) {
        List<String> known = puuids.stream().filter(Objects::nonNull).distinct().toList();
        Map<String, RiotIdResponse> riotIds = new HashMap<>(summonerService.findRiotIds(known));
        List<String> missing = known.stream()
                .filter(puuid -> !riotIds.containsKey(puuid))
                .limit(properties.nameLookups())
                .toList();
        if (missing.isEmpty()) {
            return riotIds;
        }

        Semaphore permits = new Semaphore(properties.nameLookupConcurrency());
        AtomicBoolean rateLimited = new AtomicBoolean(false);
        Map<String, RiotIdResponse> resolved = new ConcurrentHashMap<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String puuid : missing) {
                executor.submit(() -> {
                    permits.acquireUninterruptibly();
                    try {
                        if (!rateLimited.get()) {
                            RiotAccount account = riotApiClient.findCachedAccountByPuuid(puuid, server);
                            if (account != null && account.gameName() != null) {
                                resolved.put(puuid, new RiotIdResponse(puuid, account.gameName(), account.tagLine()));
                            }
                        }
                    } catch (ExternalServiceException ex) {
                        // Rate limit or Riot outage: stop asking for this page; the rest open by PUUID.
                        rateLimited.set(true);
                    } catch (RuntimeException ex) {
                        log.debug("Riot ID of {} could not be resolved: {}", puuid, ex.getMessage());
                    } finally {
                        permits.release();
                    }
                });
            }
        }
        if (rateLimited.get()) {
            log.info(
                    "Ranking names were partially resolved ({} of {}): Riot API limit reached.",
                    resolved.size(),
                    missing.size());
        }
        riotIds.putAll(resolved);
        return riotIds;
    }

    private static int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }
}
