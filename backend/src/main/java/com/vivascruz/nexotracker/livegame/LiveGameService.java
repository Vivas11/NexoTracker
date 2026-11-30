package com.vivascruz.nexotracker.livegame;

import com.vivascruz.nexotracker.livegame.dto.LiveGameResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Game in progress of a tracked summoner (spectator-v5). Never cached: it changes every second. */
@Service
public class LiveGameService {

    private final RiotApiClient riotApiClient;
    private final SummonerService summonerService;
    private final LiveGameMapper mapper;

    public LiveGameService(RiotApiClient riotApiClient, SummonerService summonerService, LiveGameMapper mapper) {
        this.riotApiClient = riotApiClient;
        this.summonerService = summonerService;
        this.mapper = mapper;
    }

    /** Empty when the summoner is not in a game. */
    public Optional<LiveGameResponse> getLiveGame(String puuid) {
        return riotApiClient
                .findActiveGame(puuid, summonerService.getServerOf(puuid))
                .map(mapper::toResponse);
    }
}
