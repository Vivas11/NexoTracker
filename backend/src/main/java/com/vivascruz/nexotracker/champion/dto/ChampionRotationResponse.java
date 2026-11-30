package com.vivascruz.nexotracker.champion.dto;

import java.util.List;

/**
 * Free champion rotation of a server.
 *
 * @param server                       server code
 * @param freeChampionIds              champion keys free for everyone this week
 * @param freeChampionIdsForNewPlayers champion keys free for new players
 * @param maxNewPlayerLevel            highest summoner level that still counts as a new player
 */
public record ChampionRotationResponse(
        String server,
        List<Integer> freeChampionIds,
        List<Integer> freeChampionIdsForNewPlayers,
        Integer maxNewPlayerLevel) {}
