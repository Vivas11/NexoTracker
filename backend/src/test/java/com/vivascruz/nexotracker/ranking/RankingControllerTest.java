package com.vivascruz.nexotracker.ranking;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.ranking.dto.RankingEntryResponse;
import com.vivascruz.nexotracker.ranking.dto.RankingPageResponse;
import com.vivascruz.nexotracker.security.SecurityConfig;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RankingController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class RankingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RankingService service;

    @Test
    void defaultsToTheFirstChallengerPage() throws Exception {
        when(service.getRanking("LAN", "solo", "CHALLENGER", "I", 1))
                .thenReturn(new RankingPageResponse(
                        "LAN",
                        "RANKED_SOLO_5x5",
                        "CHALLENGER",
                        null,
                        1,
                        1,
                        List.of(new RankingEntryResponse(
                                1, "p-1", "Top", "LAN", "CHALLENGER", "I", 1500, 300, 200, true))));

        mockMvc.perform(get("/api/rankings/LAN/solo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(1))
                .andExpect(jsonPath("$.entries[0].position").value(1))
                .andExpect(jsonPath("$.entries[0].gameName").value("Top"));
    }

    @Test
    void pageIsValidated() throws Exception {
        mockMvc.perform(get("/api/rankings/LAN/solo").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("page"));
        verifyNoInteractions(service);
    }

    @Test
    void unsupportedTierIsBadRequest() throws Exception {
        when(service.getRanking("LAN", "solo", "WOOD", "I", 1))
                .thenThrow(new BadRequestException("Unsupported tier 'WOOD'."));

        mockMvc.perform(get("/api/rankings/LAN/solo").param("tier", "WOOD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:problem-type:bad-request"));
    }
}
