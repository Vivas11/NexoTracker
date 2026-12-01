package com.vivascruz.nexotracker.livegame;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.livegame.dto.LiveGameResponse;
import com.vivascruz.nexotracker.security.SecurityConfig;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LiveGameController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class LiveGameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LiveGameService service;

    @Test
    void returnsTheGameInProgress() throws Exception {
        when(service.getLiveGame("p-1"))
                .thenReturn(Optional.of(new LiveGameResponse(
                        123L, "LA1", 420, "CLASSIC", 11, 1_764_500_000_000L, 600L, List.of(), List.of())));

        mockMvc.perform(get("/api/summoners/p-1/live-game"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value(123))
                .andExpect(jsonPath("$.queueId").value(420));
    }

    @Test
    void noContentWhenNotInAGame() throws Exception {
        when(service.getLiveGame("p-1")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/summoners/p-1/live-game"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void untrackedProfileIsNotFound() throws Exception {
        when(service.getLiveGame("p-9")).thenThrow(new ResourceNotFoundException("Summoner p-9 is not tracked yet."));

        mockMvc.perform(get("/api/summoners/p-9/live-game")).andExpect(status().isNotFound());
    }
}
