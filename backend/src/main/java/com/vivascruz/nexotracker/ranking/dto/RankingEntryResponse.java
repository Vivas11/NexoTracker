package com.vivascruz.nexotracker.ranking.dto;

/**
 * One player of a ranking.
 *
 * @param position     position in the server ladder; only for apex tiers ({@code null} otherwise)
 * @param puuid        Riot PUUID: open the profile with {@code GET /summoners/{puuid}?server=}
 * @param gameName     Riot ID game name when the player is tracked, otherwise {@code null}
 * @param tagLine      Riot ID tag line when the player is tracked, otherwise {@code null}
 * @param tier         tier
 * @param division     division (always I in apex tiers)
 * @param leaguePoints LP
 * @param wins         ranked wins
 * @param losses       ranked losses
 * @param hotStreak    three or more wins in a row
 */
public record RankingEntryResponse(
        Integer position,
        String puuid,
        String gameName,
        String tagLine,
        String tier,
        String division,
        Integer leaguePoints,
        Integer wins,
        Integer losses,
        Boolean hotStreak) {}
