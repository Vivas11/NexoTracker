package com.vivascruz.nexotracker.match;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.security.SecurityConfig;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Web layer slice: routing, paging validation and JSON contract (service mocked). */
@WebMvcTest(MatchController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class MatchControllerTest {

    private final MatchMapper mapper = new MatchMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchService service;

    @Test
    void historyUsesDefaultPaging() throws Exception {
        when(service.getHistory(RiotMatchFixtures.PLAYER, 0, 10, null))
                .thenReturn(List.of(mapper.toSummary(
                        mapper.fromRiot(RiotMatchFixtures.riotMatch("LA1_1")), RiotMatchFixtures.PLAYER)));

        mockMvc.perform(get("/api/summoners/p-1/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matchId").value("LA1_1"))
                .andExpect(jsonPath("$[0].player.championName").value("Ahri"))
                .andExpect(jsonPath("$[0].player.items.length()").value(7))
                .andExpect(jsonPath("$[0].players.length()").value(2));
    }

    @Test
    void historyPageSizeIsLimited() throws Exception {
        mockMvc.perform(get("/api/summoners/p-1/matches").param("count", "21"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("count"));
        verifyNoInteractions(service);
    }

    @Test
    void detailReturnsBothTeams() throws Exception {
        when(service.getMatch("LA1_1"))
                .thenReturn(mapper.toDetail(mapper.fromRiot(RiotMatchFixtures.riotMatch("LA1_1"))));

        mockMvc.perform(get("/api/matches/LA1_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teams.length()").value(2))
                .andExpect(jsonPath("$.teams[0].participants").isArray());
    }

    @Test
    void unknownMatchIsNotFound() throws Exception {
        when(service.getMatch("LA1_9")).thenThrow(new ResourceNotFoundException("Match LA1_9 was not found"));

        mockMvc.perform(get("/api/matches/LA1_9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("urn:problem-type:not-found"));
    }
}
