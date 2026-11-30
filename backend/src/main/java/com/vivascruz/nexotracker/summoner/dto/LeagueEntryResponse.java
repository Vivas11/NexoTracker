package com.vivascruz.nexotracker.summoner.dto;

/**
 * Ranked standing in one queue.
 *
 * @param queueType    RANKED_SOLO_5x5 or RANKED_FLEX_SR
 * @param tier         IRON ... CHALLENGER
 * @param division     I, II, III or IV
 * @param leaguePoints LP
 * @param wins         ranked wins this split
 * @param losses       ranked losses this split
 * @param hotStreak    three or more wins in a row
 */
public record LeagueEntryResponse(
        String queueType,
        String tier,
        String division,
        Integer leaguePoints,
        Integer wins,
        Integer losses,
        Boolean hotStreak) {}
