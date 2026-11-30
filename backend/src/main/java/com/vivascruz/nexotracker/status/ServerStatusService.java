package com.vivascruz.nexotracker.status;

import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.riot.dto.RiotPlatformStatus;
import com.vivascruz.nexotracker.status.dto.ServerStatusResponse;
import com.vivascruz.nexotracker.status.dto.StatusIssueResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Maintenances and incidents of a server (lol-status-v4, cached for a couple of minutes). */
@Service
public class ServerStatusService {

    static final String FALLBACK_LOCALE = "en_US";

    private final RiotApiClient riotApiClient;

    public ServerStatusService(RiotApiClient riotApiClient) {
        this.riotApiClient = riotApiClient;
    }

    /** @param locale Riot locale for the texts, e.g. {@code es_MX}; falls back to English. */
    public ServerStatusResponse getStatus(String serverCode, String locale) {
        RiotServer server = RiotServer.fromCode(serverCode);
        RiotPlatformStatus status = riotApiClient.findPlatformStatus(server);
        List<StatusIssueResponse> maintenances = toIssues(status.maintenances(), locale, true);
        List<StatusIssueResponse> incidents = toIssues(status.incidents(), locale, false);
        return new ServerStatusResponse(
                server.name(),
                status.name(),
                maintenances.isEmpty() && incidents.isEmpty(),
                maintenances,
                incidents);
    }

    private static List<StatusIssueResponse> toIssues(
            List<RiotPlatformStatus.Status> statuses, String locale, boolean maintenance) {
        if (statuses == null) {
            return List.of();
        }
        return statuses.stream()
                .map(status -> new StatusIssueResponse(
                        status.id(),
                        maintenance ? status.maintenanceStatus() : status.incidentSeverity(),
                        text(status.titles(), locale),
                        latestUpdate(status, locale),
                        status.createdAt(),
                        status.updatedAt()))
                .toList();
    }

    private static String latestUpdate(RiotPlatformStatus.Status status, String locale) {
        List<RiotPlatformStatus.Update> updates = status.updates();
        if (updates == null || updates.isEmpty()) {
            return null;
        }
        // Riot lists updates oldest first.
        return text(updates.getLast().translations(), locale);
    }

    /** Text in the requested locale, else English, else the first one available. */
    static String text(List<RiotPlatformStatus.Content> contents, String locale) {
        if (contents == null || contents.isEmpty()) {
            return null;
        }
        return find(contents, locale)
                .or(() -> find(contents, FALLBACK_LOCALE))
                .orElse(contents.getFirst().content());
    }

    private static Optional<String> find(List<RiotPlatformStatus.Content> contents, String locale) {
        return contents.stream()
                .filter(content -> locale != null && locale.equalsIgnoreCase(content.locale()))
                .map(RiotPlatformStatus.Content::content)
                .findFirst();
    }
}
