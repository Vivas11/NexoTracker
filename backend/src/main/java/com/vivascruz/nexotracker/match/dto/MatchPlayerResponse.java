package com.vivascruz.nexotracker.match.dto;

/**
 * One of the ten players, as shown in a match history row.
 *
 * @param puuid          Riot PUUID ({@code BOT} for bots)
 * @param riotIdGameName Riot ID game name at the time of the match
 * @param riotIdTagline  Riot ID tag line at the time of the match
 * @param teamId         100 (blue) or 200 (red)
 * @param championId     champion key
 * @param championName   champion id in Data Dragon
 */
public record MatchPlayerResponse(
        String puuid,
        String riotIdGameName,
        String riotIdTagline,
        Integer teamId,
        Integer championId,
        String championName) {}
