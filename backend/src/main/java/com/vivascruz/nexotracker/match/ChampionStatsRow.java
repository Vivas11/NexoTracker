package com.vivascruz.nexotracker.match;

/**
 * Aggregated performance with one champion over stored matches (JPQL projection). Averages are
 * {@code null} when there are no games.
 */
public record ChampionStatsRow(
        Integer championId,
        String championName,
        Long games,
        Long wins,
        Double avgKills,
        Double avgDeaths,
        Double avgAssists,
        Double avgCreepScore,
        Double avgDamageToChampions,
        Double avgGoldEarned) {}
