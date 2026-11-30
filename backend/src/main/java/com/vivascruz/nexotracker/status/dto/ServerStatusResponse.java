package com.vivascruz.nexotracker.status.dto;

import java.util.List;

/**
 * Health of a League of Legends server.
 *
 * @param server       server code
 * @param name         Riot's server name
 * @param healthy      no maintenance or incident is active
 * @param maintenances scheduled or ongoing maintenances
 * @param incidents    ongoing incidents
 */
public record ServerStatusResponse(
        String server,
        String name,
        boolean healthy,
        List<StatusIssueResponse> maintenances,
        List<StatusIssueResponse> incidents) {}
