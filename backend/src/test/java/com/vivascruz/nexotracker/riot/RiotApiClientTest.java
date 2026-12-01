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
import com.vivascruz.nexotracker.riot.dto.RiotActiveGame;
import com.vivascruz.nexotracker.riot.dto.RiotChampionMastery;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueEntry;
import com.vivascruz.nexotracker.riot.dto.RiotLeagueList;
import com.vivascruz.nexotracker.riot.dto.RiotMatch;
import com.vivascruz.nexotracker.riot.dto.RiotPlatformStatus;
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
        riot.expect(requestTo(
                        "https://americas.api.riotgames.com/riot/account/v1/accounts/by-riot-id/Hide%20on%20bush/LAN"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"puuid":"p-1","gameName":"Hide on bush","tagLine":"LAN","extra":"ignored"}
                        """, MediaType.APPLICATION_JSON));

        RiotAccount account = client.findAccountByRiotId("Hide on bush", "LAN", RiotServer.LAN);

        assertThat(account).isEqualTo(new RiotAccount("p-1", "Hide on bush", "LAN"));
        riot.verify();
    }

    @Test
    void resolvesAccountByPuuid() {
        riot.expect(requestTo("https://asia.api.riotgames.com/riot/account/v1/accounts/by-puuid/p-1"))
                .andRespond(withSuccess("""
                        {"puuid":"p-1","gameName":"Nexo","tagLine":"OCE"}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.findAccountByPuuid("p-1", RiotServer.OC)).isEqualTo(new RiotAccount("p-1", "Nexo", "OCE"));
    }

    @Test
    void fetchesSummonerThroughPlatformRouting() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/summoner/v4/summoners/by-puuid/p-1"))
                .andRespond(withSuccess("""
                        {"puuid":"p-1","profileIconId":4568,"revisionDate":1700000000000,"summonerLevel":312}
                        """, MediaType.APPLICATION_JSON));

        RiotSummoner summoner = client.findSummonerByPuuid("p-1", RiotServer.LAN);

        assertThat(summoner).isEqualTo(new RiotSummoner("p-1", 4568, 1_700_000_000_000L, 312L));
    }

    @Test
    void fetchesLeagueEntriesAndMasteries() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/league/v4/entries/by-puuid/p-1"))
                .andRespond(withSuccess("""
                        [{"leagueId":"x","puuid":"p-1","queueType":"RANKED_SOLO_5x5","tier":"GOLD","rank":"II","leaguePoints":57,
                          "wins":30,"losses":25,"hotStreak":true,"veteran":false}]
                        """, MediaType.APPLICATION_JSON));
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/champion-mastery/v4/champion-masteries/by-puuid/p-1"))
                .andRespond(withSuccess("""
                        [{"puuid":"p-1","championId":157,"championLevel":12,"championPoints":150000,"lastPlayTime":1700000000000}]
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.findLeagueEntries("p-1", RiotServer.LAN))
                .containsExactly(new RiotLeagueEntry("p-1", "RANKED_SOLO_5x5", "GOLD", "II", 57, 30, 25, true));
        assertThat(client.findChampionMasteries("p-1", RiotServer.LAN))
                .containsExactly(new RiotChampionMastery(157L, 12, 150000, 1_700_000_000_000L));
    }

    @Test
    void fetchesMatchIdsWithPagingAndQueueFilterThroughSeaRouting() {
        riot.expect(
                        requestTo(
                                "https://sea.api.riotgames.com/lol/match/v5/matches/by-puuid/p-1/ids?start=10&count=5&queue=420"))
                .andRespond(withSuccess("""
                        ["OC1_2","OC1_1"]
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.findMatchIds("p-1", RiotServer.OC, 10, 5, 420)).containsExactly("OC1_2", "OC1_1");
    }

    @Test
    void fetchesMatch() {
        riot.expect(requestTo("https://americas.api.riotgames.com/lol/match/v5/matches/LA1_1"))
                .andRespond(withSuccess("""
                        {"metadata":{"matchId":"LA1_1","participants":["p-1"]},
                         "info":{"platformId":"LA1","queueId":420,"gameMode":"CLASSIC","gameDuration":1800,
                                 "participants":[{"participantId":1,"puuid":"p-1","teamId":100,"win":true,"kills":7,
                                                  "perks":{"styles":[{"style":8000,"selections":[{"perk":8005}]}]}}],
                                 "teams":[{"teamId":100,"win":true,"objectives":{"baron":{"first":true,"kills":1}}}]}}
                        """, MediaType.APPLICATION_JSON));

        RiotMatch match = client.findMatch("LA1_1", RiotServer.LAN);

        assertThat(match.metadata().matchId()).isEqualTo("LA1_1");
        assertThat(match.info().gameDuration()).isEqualTo(1800L);
        assertThat(match.info().participants().getFirst().kills()).isEqualTo(7);
        assertThat(match.info()
                        .participants()
                        .getFirst()
                        .perks()
                        .styles()
                        .getFirst()
                        .selections()
                        .getFirst()
                        .perk())
                .isEqualTo(8005);
        assertThat(match.info().teams().getFirst().objectives().baron().kills()).isEqualTo(1);
    }

    @Test
    void fetchesApexLeaguesAndDivisionPages() {
        riot.expect(requestTo("https://kr.api.riotgames.com/lol/league/v4/challengerleagues/by-queue/RANKED_SOLO_5x5"))
                .andRespond(withSuccess("""
                        {"tier":"CHALLENGER","queue":"RANKED_SOLO_5x5","entries":[
                          {"puuid":"p-1","leaguePoints":1500,"rank":"I","wins":300,"losses":200,"hotStreak":true}]}
                        """, MediaType.APPLICATION_JSON));
        riot.expect(requestTo("https://kr.api.riotgames.com/lol/league/v4/entries/RANKED_FLEX_SR/GOLD/III?page=2"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        RiotLeagueList league = client.findApexLeague("CHALLENGER", "RANKED_SOLO_5x5", RiotServer.KR);
        assertThat(league.entries()).containsExactly(new RiotLeagueList.Item("p-1", 1500, "I", 300, 200, true));
        assertThat(client.findLeagueEntriesPage("RANKED_FLEX_SR", "GOLD", "III", 2, RiotServer.KR))
                .isEmpty();
        riot.verify();
    }

    @Test
    void activeGameIsEmptyWhenThePlayerIsNotInAGame() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/spectator/v5/active-games/by-summoner/p-1"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/spectator/v5/active-games/by-summoner/p-1"))
                .andRespond(withSuccess("""
                        {"gameId":123,"gameQueueConfigId":420,"platformId":"LA1",
                         "participants":[{"puuid":"p-1","riotId":"Nexo#LAN1","teamId":100,"championId":103}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.findActiveGame("p-1", RiotServer.LAN)).isEmpty();
        assertThat(client.findActiveGame("p-1", RiotServer.LAN))
                .map(RiotActiveGame::gameId)
                .contains(123L);
    }

    @Test
    void fetchesChampionRotationAndSnakeCasePlatformStatus() {
        riot.expect(requestTo("https://euw1.api.riotgames.com/lol/platform/v3/champion-rotations"))
                .andRespond(withSuccess("""
                        {"freeChampionIds":[1,2],"freeChampionIdsForNewPlayers":[18],"maxNewPlayerLevel":10}
                        """, MediaType.APPLICATION_JSON));
        riot.expect(requestTo("https://euw1.api.riotgames.com/lol/status/v4/platform-data"))
                .andRespond(withSuccess("""
                        {"id":"EUW1","name":"EU West","maintenances":[],
                         "incidents":[{"id":7,"incident_severity":"warning","created_at":"2026-11-30T10:00:00Z",
                                       "titles":[{"locale":"en_US","content":"Login issues"}],"updates":[]}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.findChampionRotation(RiotServer.EUW).freeChampionIds())
                .containsExactly(1, 2);
        RiotPlatformStatus status = client.findPlatformStatus(RiotServer.EUW);
        assertThat(status.incidents()).singleElement().satisfies(incident -> {
            assertThat(incident.incidentSeverity()).isEqualTo("warning");
            assertThat(incident.createdAt()).isEqualTo("2026-11-30T10:00:00Z");
            assertThat(incident.titles().getFirst().content()).isEqualTo("Login issues");
        });
    }

    @Test
    void readsTheCurrentShortChampionRotationFormat() {
        riot.expect(requestTo("https://la1.api.riotgames.com/lol/platform/v3/champion-rotations"))
                .andRespond(withSuccess("""
                        {"sr":[29,30,902],"newplayer":[17,18]}
                        """, MediaType.APPLICATION_JSON));

        var rotation = client.findChampionRotation(RiotServer.LAN);

        assertThat(rotation.freeChampionIds()).containsExactly(29, 30, 902);
        assertThat(rotation.freeChampionIdsForNewPlayers()).containsExactly(17, 18);
        assertThat(rotation.maxNewPlayerLevel()).isNull();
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
