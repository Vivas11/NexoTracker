package com.vivascruz.nexotracker.champion.dto;

/**
 * Performance with one champion over stored matches (remakes excluded).
 *
 * @param championId           champion key
 * @param championName         champion id in Data Dragon, e.g. {@code MonkeyKing}
 * @param games                games played
 * @param wins                 wins
 * @param losses               losses
 * @param winRate              win percentage (0-100, one decimal)
 * @param avgKills             average kills
 * @param avgDeaths            average deaths
 * @param avgAssists           average assists
 * @param kda                  (kills + assists) / deaths, deaths counted as at least one
 * @param avgCreepScore        average minions + monsters
 * @param avgDamageToChampions average damage to champions
 * @param avgGoldEarned        average gold
 */
public record ChampionPerformanceResponse(
        Integer championId,
        String championName,
        long games,
        long wins,
        long losses,
        double winRate,
        Double avgKills,
        Double avgDeaths,
        Double avgAssists,
        Double kda,
        Double avgCreepScore,
        Double avgDamageToChampions,
        Double avgGoldEarned) {}
