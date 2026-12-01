package com.vivascruz.nexotracker.champion;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.champion.dto.ChampionPerformanceResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionRotationResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionStatsResponse;
import com.vivascruz.nexotracker.champion.dto.PositionStatsResponse;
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

@WebMvcTest(ChampionController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class ChampionControllerTest {

    private static final ChampionPerformanceResponse AHRI = new ChampionPerformanceResponse(
            103, "Ahri", 4, 3, 1, 75.0, 7.25, 2.0, 9.5, 8.38, 191.8, 25_123.0, 12_481.0);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChampionService service;

    @Test
    void returnsTheRotation() throws Exception {
        when(service.getRotation("LAN")).thenReturn(new ChampionRotationResponse("LAN", List.of(1, 2), List.of(3), 10));

        mockMvc.perform(get("/api/champions/rotation/LAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.freeChampionIds.length()").value(2));
    }

    @Test
    void returnsChampionStats() throws Exception {
        when(service.getChampionStats("Ahri", 420))
                .thenReturn(new ChampionStatsResponse(
                        420, 40, 10.0, AHRI, List.of(new PositionStatsResponse("MIDDLE", 3, 2, 66.7, 75.0))));

        mockMvc.perform(get("/api/champions/Ahri/stats").param("queue", "420"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pickRate").value(10.0))
                .andExpect(jsonPath("$.overall.kda").value(8.38))
                .andExpect(jsonPath("$.positions[0].position").value("MIDDLE"));
    }

    @Test
    void invalidChampionNameIsRejected() throws Exception {
        mockMvc.perform(get("/api/champions/not a champ!/stats")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void championWithoutGamesIsNotFound() throws Exception {
        when(service.getChampionStats("Zeri", null)).thenThrow(new ResourceNotFoundException("No matches"));

        mockMvc.perform(get("/api/champions/Zeri/stats")).andExpect(status().isNotFound());
    }

    @Test
    void returnsTheChampionsOfAPlayer() throws Exception {
        when(service.getPlayerChampionStats("p-1", null)).thenReturn(List.of(AHRI));

        mockMvc.perform(get("/api/summoners/p-1/champion-stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].championName").value("Ahri"))
                .andExpect(jsonPath("$[0].winRate").value(75.0));
    }
}
