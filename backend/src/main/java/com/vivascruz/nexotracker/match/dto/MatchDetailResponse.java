package com.vivascruz.nexotracker.match.dto;

import java.util.List;

/**
 * Full match: both teams with their objectives and players.
 *
 * @param matchId      match id, e.g. {@code LA1_1584213563}
 * @param platformId   platform, e.g. {@code LA1}
 * @param queueId      queue id
 * @param gameMode     CLASSIC, ARAM...
 * @param gameVersion  patch, e.g. {@code 15.23.1.1234}
 * @param gameCreation start time (epoch milliseconds)
 * @param gameDuration duration in seconds
 * @param mapId        map id (11 Summoner's Rift, 12 Howling Abyss)
 * @param remake       ended by an early surrender
 * @param teams        blue team (100) first
 */
public record MatchDetailResponse(
        String matchId,
        String platformId,
        Integer queueId,
        String gameMode,
        String gameVersion,
        Long gameCreation,
        Integer gameDuration,
        Integer mapId,
        boolean remake,
        List<TeamResponse> teams) {}
