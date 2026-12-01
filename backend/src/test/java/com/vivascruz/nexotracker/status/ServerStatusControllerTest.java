package com.vivascruz.nexotracker.status;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vivascruz.nexotracker.security.SecurityConfig;
import com.vivascruz.nexotracker.status.dto.ServerStatusResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ServerStatusController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class ServerStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServerStatusService service;

    @Test
    void defaultsToEnglishTexts() throws Exception {
        when(service.getStatus("LAN", "en_US"))
                .thenReturn(new ServerStatusResponse("LAN", "Latin America North", true, List.of(), List.of()));

        mockMvc.perform(get("/api/servers/LAN/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthy").value(true));
    }

    @Test
    void invalidLocaleIsRejected() throws Exception {
        mockMvc.perform(get("/api/servers/LAN/status").param("locale", "spanish"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("locale"));
        verifyNoInteractions(service);
    }
}
