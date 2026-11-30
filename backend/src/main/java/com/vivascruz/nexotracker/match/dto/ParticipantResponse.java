package com.vivascruz.nexotracker.match.dto;

import java.util.List;

/**
 * Performance of one player in a match. Ids are resolved with Data Dragon.
 *
 * @param puuid              Riot PUUID ({@code BOT} for bots)
 * @param riotIdGameName     Riot ID game name at the time of the match
 * @param riotIdTagline      Riot ID tag line at the time of the match
 * @param teamId             100 (blue) or 200 (red)
 * @param championId         champion key
 * @param championName       champion id in Data Dragon, e.g. {@code MonkeyKing}
 * @param champLevel         final champion level
 * @param teamPosition       TOP, JUNGLE, MIDDLE, BOTTOM, UTILITY or empty
 * @param win                whether the player's team won
 * @param kills              kills
 * @param deaths             deaths
 * @param assists            assists
 * @param creepScore         minions + neutral monsters killed
 * @param goldEarned         gold earned
 * @param damageToChampions  damage dealt to champions
 * @param damageTaken        damage taken
 * @param visionScore        vision score
 * @param items              item ids of slots 0-6 (0 = empty; slot 6 is the trinket)
 * @param summonerSpells     the two summoner spell ids
 * @param keystone           keystone rune id
 * @param primaryStyle       primary rune tree id
 * @param subStyle           secondary rune tree id
 */
public record ParticipantResponse(
        String puuid,
        String riotIdGameName,
        String riotIdTagline,
        Integer teamId,
        Integer championId,
        String championName,
        Integer champLevel,
        String teamPosition,
        boolean win,
        Integer kills,
        Integer deaths,
        Integer assists,
        Integer creepScore,
        Integer goldEarned,
        Integer damageToChampions,
        Integer damageTaken,
        Integer visionScore,
        List<Integer> items,
        List<Integer> summonerSpells,
        Integer keystone,
        Integer primaryStyle,
        Integer subStyle) {}
