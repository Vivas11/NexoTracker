package com.vivascruz.nexotracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.web.RequestIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Boots the full application (Flyway + JPA validation on H2) and checks the infrastructure endpoints. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthAndProbesAreUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }

    @Test
    void openApiDocumentIsPublished() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("NexoTracker API"))
                .andExpect(jsonPath("$.paths['/summoners/{server}/{gameName}/{tagLine}']").exists())
                .andExpect(jsonPath("$.paths['/summoners/{puuid}/matches']").exists())
                .andExpect(jsonPath("$.paths['/matches/{matchId}']").exists())
                .andExpect(jsonPath("$.paths['/rankings/{server}/{queue}']").exists())
                .andExpect(jsonPath("$.paths['/summoners/{puuid}/live-game']").exists())
                .andExpect(jsonPath("$.paths['/champions/rotation/{server}']").exists())
                .andExpect(jsonPath("$.paths['/champions/{championName}/stats']").exists())
                .andExpect(jsonPath("$.paths['/summoners/{puuid}/champion-stats']").exists())
                .andExpect(jsonPath("$.paths['/servers/{server}/status']").exists())
                .andExpect(jsonPath("$.paths['/summoner/getSummonerByTag']").exists());
    }

    @Test
    void unknownRouteReturnsProblemDetailWithRequestId() throws Exception {
        mockMvc.perform(get("/does-not-exist").header(RequestIdFilter.HEADER, "it-test-1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(RequestIdFilter.HEADER, "it-test-1"));
    }
}
