package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** lol-status-v4 {@code /lol/status/v4/platform-data}. Riot uses snake_case in this API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotPlatformStatus(String id, String name, List<Status> maintenances, List<Status> incidents) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Status(
            Integer id,
            @JsonProperty("maintenance_status") String maintenanceStatus,
            @JsonProperty("incident_severity") String incidentSeverity,
            List<Content> titles,
            List<Update> updates,
            @JsonProperty("created_at") String createdAt,
            @JsonProperty("updated_at") String updatedAt) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Update(Integer id, List<Content> translations, @JsonProperty("updated_at") String updatedAt) {}

    /** Text in one locale, e.g. {@code es_MX}. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(String locale, String content) {}
}
