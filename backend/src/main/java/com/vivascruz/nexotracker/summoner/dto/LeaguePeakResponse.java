package com.vivascruz.nexotracker.summoner.dto;

/**
 * Highest ranked standing NexoTracker has recorded in one queue, since the profile was first tracked.
 *
 * @param queueType    RANKED_SOLO_5x5 or RANKED_FLEX_SR
 * @param tier         IRON ... CHALLENGER
 * @param division     I, II, III or IV
 * @param leaguePoints LP
 * @param reachedAt    when it was recorded (epoch milliseconds)
 */
public record LeaguePeakResponse(
        String queueType, String tier, String division, Integer leaguePoints, Long reachedAt) {}
