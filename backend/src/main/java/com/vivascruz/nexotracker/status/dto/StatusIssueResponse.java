package com.vivascruz.nexotracker.status.dto;

/**
 * A maintenance or incident, with texts in the requested locale when Riot provides them.
 *
 * @param id        Riot status id
 * @param status    maintenance status (scheduled, in_progress, complete) or incident severity (info, warning, critical)
 * @param title     title
 * @param message   latest update, if any
 * @param createdAt creation time (ISO-8601)
 * @param updatedAt last update time (ISO-8601)
 */
public record StatusIssueResponse(
        Integer id, String status, String title, String message, String createdAt, String updatedAt) {}
