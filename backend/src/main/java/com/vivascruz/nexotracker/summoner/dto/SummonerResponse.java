package com.vivascruz.nexotracker.summoner.dto;

/**
 * Summoner profile returned to the frontend.
 *
 * @param puuid         Riot PUUID
 * @param name          Riot ID game name
 * @param tag           Riot ID tag line
 * @param server        server code, e.g. {@code LAN}
 * @param profileIconId Data Dragon profile icon id
 * @param revisionDate  last profile change (epoch milliseconds)
 * @param summonerLevel summoner level
 */
public record SummonerResponse(
        String puuid,
        String name,
        String tag,
        String server,
        Integer profileIconId,
        Long revisionDate,
        Long summonerLevel) {}
