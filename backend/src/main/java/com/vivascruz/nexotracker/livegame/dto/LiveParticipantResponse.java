package com.vivascruz.nexotracker.livegame.dto;

/**
 * A player of a game in progress. Ids are resolved with Data Dragon.
 *
 * @param puuid        Riot PUUID ({@code null} for bots)
 * @param gameName     Riot ID game name
 * @param tagLine      Riot ID tag line
 * @param teamId       100 (blue) or 200 (red)
 * @param championId   champion key
 * @param spell1Id     first summoner spell
 * @param spell2Id     second summoner spell
 * @param keystone     keystone rune id
 * @param primaryStyle primary rune tree id
 * @param subStyle     secondary rune tree id
 * @param bot          whether the player is a bot
 */
public record LiveParticipantResponse(
        String puuid,
        String gameName,
        String tagLine,
        Integer teamId,
        Integer championId,
        Integer spell1Id,
        Integer spell2Id,
        Integer keystone,
        Integer primaryStyle,
        Integer subStyle,
        boolean bot) {}
