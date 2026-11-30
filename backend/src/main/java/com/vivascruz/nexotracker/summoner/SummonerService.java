package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import com.vivascruz.nexotracker.summoner.dto.SummonerResponse;
import org.springframework.stereotype.Service;

/**
 * Summoner use cases.
 *
 * <p>A Riot ID is always resolved against account-v1 (Riot IDs can change); the summoner profile is
 * then served from the database when it is already stored, or fetched from summoner-v4 and saved.
 *
 * <p>No method-level transaction on purpose: it would hold a database connection while waiting for
 * the Riot API. Each repository call runs in its own short transaction.
 */
@Service
public class SummonerService {

    private final SummonerRepository repository;
    private final RiotApiClient riotApiClient;
    private final SummonerMapper mapper;

    public SummonerService(SummonerRepository repository, RiotApiClient riotApiClient, SummonerMapper mapper) {
        this.repository = repository;
        this.riotApiClient = riotApiClient;
        this.mapper = mapper;
    }

    public SummonerResponse getByRiotId(String gameName, String tagLine, String serverCode) {
        RiotServer server = RiotServer.fromCode(serverCode);
        RiotAccount account = riotApiClient.findAccountByRiotId(gameName.trim(), tagLine.trim(), server);

        Summoner summoner = repository
                .findById(account.puuid())
                .orElseGet(() -> repository.save(fetchSummoner(account, server)));
        return mapper.toResponse(summoner);
    }

    private Summoner fetchSummoner(RiotAccount account, RiotServer server) {
        RiotSummoner riotSummoner = riotApiClient.findSummonerByPuuid(account.puuid(), server);
        return new Summoner(
                account.puuid(),
                account.gameName(),
                account.tagLine(),
                server.name(),
                riotSummoner.profileIconId(),
                riotSummoner.revisionDate(),
                riotSummoner.summonerLevel());
    }
}
