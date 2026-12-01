package com.vivascruz.nexotracker.summoner.dto;

import java.util.List;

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
 * @param lastUpdatedAt last synchronization with Riot (epoch milliseconds)
 * @param ranked        ranked standing per queue; empty when unranked
 * @param peaks         highest standing recorded by NexoTracker per queue; empty until a ranked queue is seen
 */
public record SummonerProfileResponse(
        String puuid,
        String name,
        String tag,
        String server,
        Integer profileIconId,
        Long revisionDate,
        Long summonerLevel,
        Long lastUpdatedAt,
        List<LeagueEntryResponse> ranked,
        List<LeaguePeakResponse> peaks) {}
