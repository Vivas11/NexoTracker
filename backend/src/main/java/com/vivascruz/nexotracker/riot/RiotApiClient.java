package com.vivascruz.nexotracker.riot;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Thin client for the Riot Games API endpoints used by NexoTracker.
 *
 * <p>Riot errors are translated into the application's exceptions, so callers never see HTTP details:
 * 404 becomes {@link ResourceNotFoundException}, 429 a {@code 503} and any other failure a {@code 502}.
 */
@Component
public class RiotApiClient {

    private static final Logger log = LoggerFactory.getLogger(RiotApiClient.class);

    private final RestClient restClient;

    public RiotApiClient(RestClient riotRestClient) {
        this.restClient = riotRestClient;
    }

    /** account-v1: resolves a Riot ID ({@code gameName#tagLine}). Uses regional routing. */
    public RiotAccount findAccountByRiotId(String gameName, String tagLine, RiotServer server) {
        return get(
                server.accountHost() + "/riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}",
                RiotAccount.class,
                "Riot account %s#%s was not found".formatted(gameName, tagLine),
                gameName,
                tagLine);
    }

    /** summoner-v4: summoner data of an account on a server. Uses platform routing. */
    public RiotSummoner findSummonerByPuuid(String puuid, RiotServer server) {
        return get(
                server.platformHost() + "/lol/summoner/v4/summoners/by-puuid/{puuid}",
                RiotSummoner.class,
                "Summoner was not found on server %s".formatted(server),
                puuid);
    }

    private <T> T get(String uriTemplate, Class<T> type, String notFoundMessage, Object... uriVariables) {
        T body;
        try {
            body = restClient
                    .get()
                    .uri(uriTemplate, uriVariables)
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
            case 429 -> new ExternalServiceException(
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
