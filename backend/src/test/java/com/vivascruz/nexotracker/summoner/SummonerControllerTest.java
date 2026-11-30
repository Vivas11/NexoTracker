package com.vivascruz.nexotracker.summoner;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.exception.ExternalServiceException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.security.SecurityConfig;
import com.vivascruz.nexotracker.summoner.dto.SummonerResponse;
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
@WebMvcTest(SummonerController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SummonerControllerTest {

    private static final String URL = "/summoner/getSummonerByTag";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SummonerService service;

    @Test
    void returnsTheSummonerWithTheContractUsedByTheFrontend() throws Exception {
        when(service.getByRiotId("Nexo", "LAN1", "LAN"))
                .thenReturn(new SummonerResponse("p-1", "Nexo", "LAN1", "LAN", 29, 1_700_000_000_000L, 150L));

        mockMvc.perform(get(URL).param("name", "Nexo").param("tag", "LAN1").param("server", "LAN"))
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
    void blankParameterIsRejectedBeforeReachingTheService() throws Exception {
        mockMvc.perform(get(URL).param("name", " ").param("tag", "LAN1").param("server", "LAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:problem-type:validation"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
        verifyNoInteractions(service);
    }

    @Test
    void missingParameterIsRejected() throws Exception {
        mockMvc.perform(get(URL).param("name", "Nexo").param("tag", "LAN1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(service);
    }

    @Test
    void unknownRiotIdIsNotFound() throws Exception {
        when(service.getByRiotId("Nobody", "0000", "LAN"))
                .thenThrow(new ResourceNotFoundException("Riot account Nobody#0000 was not found"));

        mockMvc.perform(get(URL).param("name", "Nobody").param("tag", "0000").param("server", "LAN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:problem-type:not-found"))
                .andExpect(jsonPath("$.detail").value("Riot account Nobody#0000 was not found"));
    }

    @Test
    void riotFailureIsBadGateway() throws Exception {
        when(service.getByRiotId("Nexo", "LAN1", "LAN"))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, "The Riot API request failed."));

        mockMvc.perform(get(URL).param("name", "Nexo").param("tag", "LAN1").param("server", "LAN"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.type").value("urn:problem-type:external-service"));
    }
}
