package com.vivascruz.nexotracker.match.dto;

import java.util.List;

/**
 * A match history row: the searched player's performance plus the ten champions.
 *
 * @param matchId      match id, e.g. {@code LA1_1584213563}
 * @param queueId      queue id (420 ranked solo/duo, 440 flex, 450 ARAM...)
 * @param gameMode     CLASSIC, ARAM...
 * @param gameCreation start time (epoch milliseconds)
 * @param gameDuration duration in seconds
 * @param remake       ended by an early surrender
 * @param player       the searched player's performance
 * @param players      all ten players in participant order
 */
public record MatchSummaryResponse(
        String matchId,
        Integer queueId,
        String gameMode,
        Long gameCreation,
        Integer gameDuration,
        boolean remake,
        ParticipantResponse player,
        List<MatchPlayerResponse> players) {}
