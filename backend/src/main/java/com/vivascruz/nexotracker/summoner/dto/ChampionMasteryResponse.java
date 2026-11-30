package com.vivascruz.nexotracker.summoner.dto;

/**
 * Mastery with one champion.
 *
 * @param championId     Data Dragon champion key
 * @param championLevel  mastery level
 * @param championPoints mastery points
 * @param lastPlayTime   last game with the champion (epoch milliseconds)
 */
public record ChampionMasteryResponse(
        Integer championId, Integer championLevel, Integer championPoints, Long lastPlayTime) {}
