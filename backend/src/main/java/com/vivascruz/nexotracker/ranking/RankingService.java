package com.vivascruz.nexotracker.ranking;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.ranking.dto.RankingEntryResponse;
import com.vivascruz.nexotracker.ranking.dto.RankingPageResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueList;
import com.vivascruz.nexotracker.summoner.SummonerService;
import com.vivascruz.nexotracker.summoner.dto.RiotIdResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

/**
 * Ranked ladders of a server.
 *
 * <p>Riot returns PUUIDs only. Resolving every Riot ID would cost one call per player, so names are
 * filled in from tracked summoners and left empty for the rest (the frontend opens them by PUUID).
 * Riot responses are cached for a few minutes by {@link RiotApiClient}.
 */
@Service
public class RankingService {

    /** Apex ladders come whole from Riot and are paged here. */
    static final int APEX_PAGE_SIZE = 50;

    private static final Comparator<RiotLeagueList.Item> APEX_ORDER = Comparator.comparing(
                    (RiotLeagueList.Item item) -> nullToZero(item.leaguePoints()))
            .thenComparing(item -> nullToZero(item.wins()))
            .reversed();

    private final RiotApiClient riotApiClient;
    private final SummonerService summonerService;

    public RankingService(RiotApiClient riotApiClient, SummonerService summonerService) {
        this.riotApiClient = riotApiClient;
        this.summonerService = summonerService;
    }

    public RankingPageResponse getRanking(
            String serverCode, String queueCode, String tierCode, String divisionCode, int page) {
        RiotServer server = RiotServer.fromCode(serverCode);
        RankedQueue queue = RankedQueue.fromCode(queueCode);
        RankedTier tier = RankedTier.fromCode(tierCode);
        return tier.isApex() ? apexPage(server, queue, tier, page) : divisionPage(server, queue, tier, divisionCode, page);
    }

    private RankingPageResponse apexPage(RiotServer server, RankedQueue queue, RankedTier tier, int page) {
        RiotLeagueList league = riotApiClient.findApexLeague(tier.name(), queue.name(), server);
        List<RiotLeagueList.Item> ladder = league.entries() == null
                ? List.of()
                : league.entries().stream().sorted(APEX_ORDER).toList();

        int from = Math.min((page - 1) * APEX_PAGE_SIZE, ladder.size());
        int to = Math.min(from + APEX_PAGE_SIZE, ladder.size());
        List<RiotLeagueList.Item> pageItems = ladder.subList(from, to);
        Map<String, RiotIdResponse> riotIds = riotIdsOf(pageItems.stream().map(RiotLeagueList.Item::puuid).toList());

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
        return new RankingPageResponse(
                server.name(), queue.name(), tier.name(), null, page, ladder.size(), entries);
    }

    private RankingPageResponse divisionPage(
            RiotServer server, RankedQueue queue, RankedTier tier, String divisionCode, int page) {
        String division = divisionCode == null ? "I" : divisionCode.trim().toUpperCase(Locale.ROOT);
        if (!RankedTier.DIVISIONS.contains(division)) {
            throw new BadRequestException("Unsupported division '%s'. Supported: I, II, III, IV.".formatted(divisionCode));
        }
        List<RiotLeagueEntry> riotEntries =
                riotApiClient.findLeagueEntriesPage(queue.name(), tier.name(), division, page, server);
        List<RiotLeagueEntry> sorted = riotEntries.stream()
                .sorted(Comparator.comparing((RiotLeagueEntry entry) -> nullToZero(entry.leaguePoints()))
                        .reversed())
                .toList();
        Map<String, RiotIdResponse> riotIds = riotIdsOf(sorted.stream().map(RiotLeagueEntry::puuid).toList());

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

    private Map<String, RiotIdResponse> riotIdsOf(List<String> puuids) {
        return summonerService.findRiotIds(puuids.stream().filter(Objects::nonNull).toList());
    }

    private static int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }
}
