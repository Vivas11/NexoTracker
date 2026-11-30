package com.vivascruz.nexotracker.summoner;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.security.SecurityConfig;
import com.vivascruz.nexotracker.summoner.dto.ChampionMasteryResponse;
import com.vivascruz.nexotracker.summoner.dto.LeagueEntryResponse;
import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Web layer slice: routing, validation, JSON contract and error responses (service mocked). */
@WebMvcTest({SummonerController.class, LegacySummonerController.class})
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SummonerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SummonerService service;

    @Test
    void returnsTheProfileWithRankedStanding() throws Exception {
        when(service.getProfile("Hide on bush", "LAN1", "LAN")).thenReturn(profile());

        mockMvc.perform(get("/summoners/LAN/Hide on bush/LAN1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puuid").value("p-1"))
                .andExpect(jsonPath("$.lastUpdatedAt").value(1_764_504_000_000L))
                .andExpect(jsonPath("$.ranked[0].queueType").value("RANKED_SOLO_5x5"))
                .andExpect(jsonPath("$.ranked[0].division").value("II"));
    }

    @Test
    void legacyEndpointKeepsTheFieldsUsedByTheFrontend() throws Exception {
        when(service.getProfile("Nexo", "LAN1", "LAN")).thenReturn(profile());

        mockMvc.perform(get("/summoner/getSummonerByTag")
                        .param("name", "Nexo")
                        .param("tag", "LAN1")
                        .param("server", "LAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puuid").value("p-1"))
                .andExpect(jsonPath("$.name").value("Nexo"))
                .andExpect(jsonPath("$.tag").value("LAN1"))
                .andExpect(jsonPath("$.server").value("LAN"))
                .andExpect(jsonPath("$.profileIconId").value(29))
                .andExpect(jsonPath("$.revisionDate").value(1_700_000_000_000L))
                .andExpect(jsonPath("$.summonerLevel").value(150));
    }

    @Test
    void blankLegacyParameterIsRejectedBeforeReachingTheService() throws Exception {
        mockMvc.perform(get("/summoner/getSummonerByTag")
                        .param("name", " ")
                        .param("tag", "LAN1")
                        .param("server", "LAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:problem-type:validation"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
        verifyNoInteractions(service);
    }

    @Test
    void missingLegacyParameterIsRejected() throws Exception {
        mockMvc.perform(get("/summoner/getSummonerByTag").param("name", "Nexo").param("tag", "LAN1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(service);
    }

    @Test
    void profileByPuuidPassesTheOptionalServer() throws Exception {
        when(service.getProfileByPuuid("p-1", "LAN")).thenReturn(profile());

        mockMvc.perform(get("/summoners/p-1").param("server", "LAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nexo"));
    }

    @Test
    void refreshReturnsTheProfile() throws Exception {
        when(service.refresh("p-1")).thenReturn(profile());

        mockMvc.perform(post("/summoners/p-1/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puuid").value("p-1"));
        verify(service).refresh("p-1");
    }

    @Test
    void masteriesUseTheRequestedLimit() throws Exception {
        when(service.getMasteries("p-1", 3))
                .thenReturn(List.of(new ChampionMasteryResponse(157, 12, 150_000, 1_700_000_000_000L)));

        mockMvc.perform(get("/summoners/p-1/masteries").param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].championId").value(157))
                .andExpect(jsonPath("$[0].championPoints").value(150_000));
    }

    @Test
    void masteryLimitIsValidated() throws Exception {
        mockMvc.perform(get("/summoners/p-1/masteries").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
        verifyNoInteractions(service);
    }

    @Test
    void invalidPuuidIsRejected() throws Exception {
        mockMvc.perform(post("/summoners/not a puuid!/refresh")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void unknownRiotIdIsNotFound() throws Exception {
        when(service.getProfile("Nobody", "0000", "LAN"))
                .thenThrow(new ResourceNotFoundException("Riot account Nobody#0000 was not found"));

        mockMvc.perform(get("/summoners/LAN/Nobody/0000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:problem-type:not-found"))
                .andExpect(jsonPath("$.detail").value("Riot account Nobody#0000 was not found"));
    }

    @Test
    void riotFailureIsBadGateway() throws Exception {
        when(service.getProfile("Nexo", "LAN1", "LAN"))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API request failed."));

        mockMvc.perform(get("/summoners/LAN/Nexo/LAN1"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.type").value("urn:problem-type:external-service"));
    }

    private static SummonerProfileResponse profile() {
        return new SummonerProfileResponse(
                "p-1",
                "Nexo",
                "LAN1",
                "LAN",
                29,
                1_700_000_000_000L,
                150L,
                1_764_504_000_000L,
                List.of(new LeagueEntryResponse("RANKED_SOLO_5x5", "GOLD", "II", 57, 30, 25, false)));
    }
}
