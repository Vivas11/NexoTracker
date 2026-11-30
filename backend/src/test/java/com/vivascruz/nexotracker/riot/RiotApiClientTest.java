package com.vivascruz.nexotracker.riot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.riot.dto.RiotAccount;
import com.vivascruz.nexotracker.riot.dto.RiotSummoner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** Riot API client against a mocked HTTP server: routing, JSON mapping and error translation. */
class RiotApiClientTest {

    private MockRestServiceServer riot;
    private RiotApiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        riot = MockRestServiceServer.bindTo(builder).build();
        client = new RiotApiClient(builder.build());
    }

    @Test
    void resolvesRiotIdThroughRegionalRoutingAndEncodesSpaces() {
        riot.expect(requestTo("https://americas.api.riotgames.com/riot/account/v1/accounts/by-riot-id/Hide%20on%20bush/LAN"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {"puuid":"p-1","gameName":"Hide on bush","tagLine":"LAN","extra":"ignored"}
                        """,
                        MediaType.APPLICATION_JSON));

        RiotAccount account = client.findAccountByRiotId("Hide on bush", "LAN", RiotServer.LAN);

        assertThat(account).isEqualTo(new RiotAccount("p-1", "Hide on bush", "LAN"));
        riot.verify();
    }

    @Test
    void fetchesSummonerThroughPlatformRouting() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/summoner/v4/summoners/by-puuid/p-1"))
                .andRespond(withSuccess(
                        """
                        {"puuid":"p-1","profileIconId":4568,"revisionDate":1700000000000,"summonerLevel":312}
                        """,
                        MediaType.APPLICATION_JSON));

        RiotSummoner summoner = client.findSummonerByPuuid("p-1", RiotServer.LAN);

        assertThat(summoner).isEqualTo(new RiotSummoner("p-1", 4568, 1_700_000_000_000L, 312L));
    }

    @Test
    void notFoundBecomesResourceNotFound() {
        riot.expect(requestTo("https://asia.api.riotgames.com/riot/account/v1/accounts/by-riot-id/Nobody/0000"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.findAccountByRiotId("Nobody", "0000", RiotServer.OC))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Nobody#0000");
    }

    @Test
    void rateLimitBecomesServiceUnavailable() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/summoner/v4/summoners/by-puuid/p-1"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.findSummonerByPuuid("p-1", RiotServer.LAN))
                .isInstanceOfSatisfying(
                        ExternalServiceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }

    @Test
    void rejectedApiKeyBecomesBadGateway() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/summoner/v4/summoners/by-puuid/p-1"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThatThrownBy(() -> client.findSummonerByPuuid("p-1", RiotServer.LAN))
                .isInstanceOfSatisfying(
                        ExternalServiceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY));
    }
}
