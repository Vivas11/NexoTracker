package com.vivascruz.nexotracker.livegame.dto;

import java.util.List;

/**
 * The game a player is in right now.
 *
 * @param gameId        Riot game id (the match id once finished is {@code platformId_gameId})
 * @param platformId    platform, e.g. {@code LA1}
 * @param queueId       queue id
 * @param gameMode      CLASSIC, ARAM...
 * @param mapId         map id
 * @param gameStartTime start time (epoch milliseconds; 0 while loading)
 * @param gameLength    seconds since the start, at the time of the request
 * @param participants  the ten players
 * @param bans          bans of both teams (empty in blind modes)
 */
public record LiveGameResponse(
        Long gameId,
        String platformId,
        Integer queueId,
        String gameMode,
        Integer mapId,
        Long gameStartTime,
        Long gameLength,
        List<LiveParticipantResponse> participants,
        List<LiveBanResponse> bans) {}
