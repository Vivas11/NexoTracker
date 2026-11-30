package com.vivascruz.nexotracker.status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotPlatformStatus;
import com.vivascruz.nexotracker.status.dto.ServerStatusResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServerStatusServiceTest {

    @Mock
    private RiotApiClient riotApiClient;

    private ServerStatusService service;

    @BeforeEach
    void setUp() {
        service = new ServerStatusService(riotApiClient);
    }

    @Test
    void healthyWhenThereAreNoMaintenancesOrIncidents() {
        when(riotApiClient.findPlatformStatus(RiotServer.LAN))
                .thenReturn(new RiotPlatformStatus("LA1", "Latin America North", List.of(), null));

        ServerStatusResponse status = service.getStatus("LAN", "es_MX");

        assertThat(status.healthy()).isTrue();
        assertThat(status.name()).isEqualTo("Latin America North");
        assertThat(status.incidents()).isEmpty();
    }

    @Test
    void textsUseTheRequestedLocaleThenEnglish() {
        RiotPlatformStatus.Status incident = new RiotPlatformStatus.Status(
                7,
                null,
                "warning",
                List.of(content("en_US", "Login issues"), content("es_MX", "Problemas de inicio de sesión")),
                List.of(
                        new RiotPlatformStatus.Update(1, List.of(content("en_US", "Investigating")), "t1"),
                        new RiotPlatformStatus.Update(2, List.of(content("en_US", "Fixed soon")), "t2")),
                "2026-11-30T10:00:00Z",
                "2026-11-30T11:00:00Z");
        when(riotApiClient.findPlatformStatus(RiotServer.LAN))
                .thenReturn(new RiotPlatformStatus("LA1", "LAN", null, List.of(incident)));

        ServerStatusResponse status = service.getStatus("LAN", "es_MX");

        assertThat(status.healthy()).isFalse();
        assertThat(status.incidents()).singleElement().satisfies(issue -> {
            assertThat(issue.status()).isEqualTo("warning");
            assertThat(issue.title()).isEqualTo("Problemas de inicio de sesión");
            assertThat(issue.message()).isEqualTo("Fixed soon"); // latest update, no es_MX text: English
        });
    }

    @Test
    void firstTextWhenNeitherLocaleExists() {
        assertThat(ServerStatusService.text(List.of(content("ko_KR", "점검")), "es_MX")).isEqualTo("점검");
        assertThat(ServerStatusService.text(List.of(), "es_MX")).isNull();
    }

    private static RiotPlatformStatus.Content content(String locale, String text) {
        return new RiotPlatformStatus.Content(locale, text);
    }
}
