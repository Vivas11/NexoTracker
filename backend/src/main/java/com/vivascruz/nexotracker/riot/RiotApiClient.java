package com.vivascruz.nexotracker.riot;

import com.vivascruz.nexotracker.common.config.CacheConfig;
import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotActiveGame;
import com.vivascruz.nexotracker.riot.dto.RiotChampionMastery;
import com.vivascruz.nexotracker.riot.dto.RiotChampionRotation;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueList;
import com.vivascruz.nexotracker.riot.dto.RiotMatch;
import com.vivascruz.nexotracker.riot.dto.RiotPlatformStatus;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Thin client for the Riot Games API endpoints used by NexoTracker.
 *
 * <p>Riot errors are translated into the application's exceptions, so callers never see HTTP details:
 * 404 becomes {@link ResourceNotFoundException}, 429 a {@code 503} and any other failure a {@code 502}.
 */
@Component
public class RiotApiClient {

    private static final Logger log = LoggerFactory.getLogger(RiotApiClient.class);

    private static final ParameterizedTypeReference<List<RiotLeagueEntry>> LEAGUE_ENTRIES =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<RiotChampionMastery>> MASTERIES =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<String>> MATCH_IDS = new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public RiotApiClient(RestClient riotRestClient) {
        this.restClient = riotRestClient;
    }

    /** account-v1: resolves a Riot ID ({@code gameName#tagLine}). Uses regional routing. */
    public RiotAccount findAccountByRiotId(String gameName, String tagLine, RiotServer server) {
        URI uri = uri(server.accountHost() + "/riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}")
                .buildAndExpand(gameName, tagLine)
                .toUri();
        return get(
                uri,
                ParameterizedTypeReference.forType(RiotAccount.class),
                "Riot account %s#%s was not found".formatted(gameName, tagLine));
    }

    /** account-v1: current Riot ID of a PUUID (Riot IDs can change). Uses regional routing. */
    public RiotAccount findAccountByPuuid(String puuid, RiotServer server) {
        URI uri = uri(server.accountHost() + "/riot/account/v1/accounts/by-puuid/{puuid}")
                .buildAndExpand(puuid)
                .toUri();
        return get(uri, ParameterizedTypeReference.forType(RiotAccount.class), "Riot account was not found");
    }

    /**
     * account-v1 by PUUID, cached ({@code app.cache.riot-ids-ttl}): names players of a ranking without
     * spending a Riot call per visit. Profile synchronization uses the uncached {@link #findAccountByPuuid}.
     */
    @Cacheable(CacheConfig.RIOT_IDS)
    public RiotAccount findCachedAccountByPuuid(String puuid, RiotServer server) {
        return findAccountByPuuid(puuid, server);
    }

    /** summoner-v4: summoner data of an account on a server. Uses platform routing. */
    public RiotSummoner findSummonerByPuuid(String puuid, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/summoner/v4/summoners/by-puuid/{puuid}")
                .buildAndExpand(puuid)
                .toUri();
        return get(
                uri,
                ParameterizedTypeReference.forType(RiotSummoner.class),
                "Summoner was not found on server %s".formatted(server));
    }

    /** league-v4: ranked entries of every queue (empty when unranked). Uses platform routing. */
    public List<RiotLeagueEntry> findLeagueEntries(String puuid, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/league/v4/entries/by-puuid/{puuid}")
                .buildAndExpand(puuid)
                .toUri();
        return get(uri, LEAGUE_ENTRIES, "Ranked entries were not found on server %s".formatted(server));
    }

    /** champion-mastery-v4: every champion mastery, sorted by points descending. Uses platform routing. */
    public List<RiotChampionMastery> findChampionMasteries(String puuid, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/champion-mastery/v4/champion-masteries/by-puuid/{puuid}")
                .buildAndExpand(puuid)
                .toUri();
        return get(uri, MASTERIES, "Champion masteries were not found on server %s".formatted(server));
    }

    /**
     * match-v5: ids of the most recent matches, newest first. Uses regional routing.
     *
     * @param queue optional queue id filter (e.g. 420 ranked solo/duo), {@code null} for every queue
     */
    public List<String> findMatchIds(String puuid, RiotServer server, int start, int count, Integer queue) {
        UriComponentsBuilder builder = uri(server.matchHost() + "/lol/match/v5/matches/by-puuid/{puuid}/ids")
                .queryParam("start", start)
                .queryParam("count", count);
        if (queue != null) {
            builder.queryParam("queue", queue);
        }
        return get(builder.buildAndExpand(puuid).toUri(), MATCH_IDS, "Match history was not found");
    }

    /** match-v5: full match. Uses regional routing. */
    public RiotMatch findMatch(String matchId, RiotServer server) {
        URI uri = uri(server.matchHost() + "/lol/match/v5/matches/{matchId}")
                .buildAndExpand(matchId)
                .toUri();
        return get(
                uri, ParameterizedTypeReference.forType(RiotMatch.class), "Match %s was not found".formatted(matchId));
    }

    /**
     * league-v4: whole apex league (CHALLENGER, GRANDMASTER or MASTER) of a queue, unsorted. Cached for a
     * few minutes ({@code spring.cache.caffeine.spec}): it changes slowly and many visitors request it.
     */
    @Cacheable(CacheConfig.APEX_LEAGUES)
    public RiotLeagueList findApexLeague(String tier, String queue, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/league/v4/" + tier.toLowerCase(Locale.ROOT)
                        + "leagues/by-queue/{queue}")
                .buildAndExpand(queue)
                .toUri();
        return get(
                uri,
                ParameterizedTypeReference.forType(RiotLeagueList.class),
                "League %s %s was not found".formatted(tier, queue));
    }

    /** league-v4: one page (1-based) of a tier and division below MASTER. Cached like apex leagues. */
    @Cacheable(CacheConfig.LEAGUE_ENTRIES)
    public List<RiotLeagueEntry> findLeagueEntriesPage(
            String queue, String tier, String division, int page, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/league/v4/entries/{queue}/{tier}/{division}")
                .queryParam("page", page)
                .buildAndExpand(queue, tier, division)
                .toUri();
        return get(uri, LEAGUE_ENTRIES, "League %s %s %s was not found".formatted(queue, tier, division));
    }

    /** spectator-v5: the game the player is in right now; empty when not in a game. Uses platform routing. */
    public Optional<RiotActiveGame> findActiveGame(String puuid, RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/spectator/v5/active-games/by-summoner/{puuid}")
                .buildAndExpand(puuid)
                .toUri();
        try {
            return Optional.of(get(uri, ParameterizedTypeReference.forType(RiotActiveGame.class), "Not in a game"));
        } catch (ResourceNotFoundException notInGame) {
            return Optional.empty();
        }
    }

    /** champion-v3: free champion rotation. Uses platform routing; cached (changes weekly). */
    @Cacheable(CacheConfig.CHAMPION_ROTATIONS)
    public RiotChampionRotation findChampionRotation(RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/platform/v3/champion-rotations")
                .build()
                .toUri();
        return get(
                uri, ParameterizedTypeReference.forType(RiotChampionRotation.class), "Champion rotation was not found");
    }

    /** lol-status-v4: maintenances and incidents. Uses platform routing; cached for a couple of minutes. */
    @Cacheable(CacheConfig.PLATFORM_STATUS)
    public RiotPlatformStatus findPlatformStatus(RiotServer server) {
        URI uri = uri(server.platformHost() + "/lol/status/v4/platform-data")
                .build()
                .toUri();
        return get(uri, ParameterizedTypeReference.forType(RiotPlatformStatus.class), "Server status was not found");
    }

    /** Template encoded at build time; URI variables (Riot IDs with spaces or accents) encoded separately. */
    private static UriComponentsBuilder uri(String template) {
        return UriComponentsBuilder.fromUriString(template).encode();
    }

    private <T> T get(URI uri, ParameterizedTypeReference<T> type, String notFoundMessage) {
        T body;
        try {
            body = restClient
                    .get()
                    .uri(uri)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw translateError(response.getStatusCode(), notFoundMessage);
                    })
                    .body(type);
        } catch (RestClientException ex) {
            log.warn("Riot API call failed: {}", ex.getMessage());
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API could not be reached.", ex);
        }
        if (body == null) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API returned an empty response.");
        }
        return body;
    }

    private static RuntimeException translateError(HttpStatusCode status, String notFoundMessage) {
        return switch (status.value()) {
            case 400 -> new BadRequestException("The Riot API rejected the request parameters.");
            case 404 -> new ResourceNotFoundException(notFoundMessage);
            case 429 ->
                new ExternalServiceException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Riot API rate limit reached. Try again later.");
            case 401, 403 -> {
                log.error("Riot API rejected the API key (HTTP {}). Check RIOT_API_KEY.", status.value());
                yield new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API rejected the request.");
            }
            default -> {
                log.warn("Riot API answered HTTP {}", status.value());
                yield new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API request failed.");
            }
        };
    }
}
