package com.vivascruz.nexotracker.champion;

import com.vivascruz.nexotracker.champion.dto.ChampionPerformanceResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionRotationResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionStatsResponse;
import com.vivascruz.nexotracker.champion.dto.PositionStatsResponse;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.match.ChampionStatsRow;
import com.vivascruz.nexotracker.match.MatchParticipantRepository;
import com.vivascruz.nexotracker.match.MatchRepository;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotChampionRotation;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Champion use cases: the weekly free rotation (Riot, cached) and statistics computed from the matches
 * stored by NexoTracker. Riot has no endpoint for champion statistics, so the sample grows as users
 * look up match histories.
 */
@Service
@Transactional(readOnly = true)
public class ChampionService {

    private final RiotApiClient riotApiClient;
    private final MatchParticipantRepository participants;
    private final MatchRepository matches;
    private final SummonerService summonerService;
    private final ChampionStatsMapper mapper;

    public ChampionService(
            RiotApiClient riotApiClient,
            MatchParticipantRepository participants,
            MatchRepository matches,
            SummonerService summonerService,
            ChampionStatsMapper mapper) {
        this.riotApiClient = riotApiClient;
        this.participants = participants;
        this.matches = matches;
        this.summonerService = summonerService;
        this.mapper = mapper;
    }

    /** Riot data only: no database access, so it runs outside any transaction. */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ChampionRotationResponse getRotation(String serverCode) {
        RiotServer server = RiotServer.fromCode(serverCode);
        RiotChampionRotation rotation = riotApiClient.findChampionRotation(server);
        return new ChampionRotationResponse(
                server.name(),
                nullSafe(rotation.freeChampionIds()),
                nullSafe(rotation.freeChampionIdsForNewPlayers()),
                rotation.maxNewPlayerLevel());
    }

    /** Every stored game with the champion, overall and by position. */
    public ChampionStatsResponse getChampionStats(String championName, Integer queue) {
        ChampionStatsRow row = participants.summarizeChampion(championName, queue);
        if (row == null || row.games() == null || row.games() == 0) {
            throw new ResourceNotFoundException(
                    "There are no stored matches with champion %s yet.".formatted(championName));
        }
        ChampionPerformanceResponse overall = mapper.toPerformance(row);
        List<PositionStatsResponse> positions = participants.summarizeChampionPositions(championName, queue).stream()
                .map(position -> mapper.toPosition(position, overall.games()))
                .toList();
        long sampleMatches = matches.countStoredMatches(queue);
        return new ChampionStatsResponse(
                queue,
                sampleMatches,
                ChampionStatsMapper.percentage(overall.games(), sampleMatches),
                overall,
                positions);
    }

    /** Champions played by a tracked summoner in their stored matches, most played first. */
    public List<ChampionPerformanceResponse> getPlayerChampionStats(String puuid, Integer queue) {
        summonerService.getServerOf(puuid); // 404 for untracked summoners
        return participants.summarizePlayerChampions(puuid, queue).stream()
                .map(mapper::toPerformance)
                .toList();
    }

    private static List<Integer> nullSafe(List<Integer> list) {
        return list == null ? List.of() : list;
    }
}
