package com.vivascruz.nexotracker.champion.dto;

import java.util.List;

/**
 * Statistics of a champion across every stored match. The sample is NexoTracker's database (the
 * matches its users have looked up), not the whole server.
 *
 * @param queueId       queue filter, {@code null} for every queue
 * @param sampleMatches stored matches considered (remakes excluded)
 * @param pickRate      percentage of those matches where the champion was played (0-100, one decimal)
 * @param overall       performance in every position
 * @param positions     breakdown by position, most played first
 */
public record ChampionStatsResponse(
        Integer queueId,
        long sampleMatches,
        double pickRate,
        ChampionPerformanceResponse overall,
        List<PositionStatsResponse> positions) {}
